package br.com.pixmanager.ledger.infrastructure;

import br.com.pixmanager.ledger.core.port.in.account.CreditPixUseCase;
import br.com.pixmanager.ledger.core.port.in.account.OpenAccountUseCase;
import br.com.pixmanager.ledger.core.port.in.account.QueryAccountUseCase;
import br.com.pixmanager.ledger.core.port.in.reservation.DecideReservationUseCase;
import br.com.pixmanager.ledger.core.port.in.reservation.ReserveFundsUseCase;
import br.com.pixmanager.ledger.core.port.in.reservation.ReserveFundsUseCase.ReserveFundsCommand;
import br.com.pixmanager.ledger.shared.exception.BusinessException;
import br.com.pixmanager.ledger.shared.exception.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "spring.kafka.listener.auto-startup=false")
@Testcontainers
class LedgerIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired OpenAccountUseCase open;
    @Autowired QueryAccountUseCase accounts;
    @Autowired CreditPixUseCase credit;
    @Autowired ReserveFundsUseCase reserve;
    @Autowired DecideReservationUseCase decide;

    private UUID account(String balance) {
        UUID id = UUID.randomUUID();
        open.open(id, "Teste", new BigDecimal(balance));
        return id;
    }

    private String reserve(String key, UUID id, String amount) {
        return reserve.reserve(new ReserveFundsCommand(key, id, new BigDecimal(amount), "PAYMENT"));
    }

    private static void refused(Runnable action, String code) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(code));
    }

    @Test
    @DisplayName("BR-LDG-02/03 reservar e confirmar são idempotentes e debitam uma vez")
    void reserveAndConfirmOnce() {
        UUID id = account("100.00");
        String key = UUID.randomUUID().toString();
        String ref = reserve(key, id, "40.00");
        assertThat(reserve(key, id, "40.00")).isEqualTo(ref);
        assertThat(accounts.find(id).held()).isEqualByComparingTo("40.00");

        decide.confirm(key);
        decide.confirm(key);

        assertThat(accounts.find(id).balance()).isEqualByComparingTo("60.00");
        assertThat(accounts.find(id).held()).isEqualByComparingTo("0.00");
        assertThat(accounts.statement(id)).hasSize(1);
        refused(() -> decide.cancel(key), "RESERVATION_ALREADY_DECIDED");
    }

    @Test
    @DisplayName("BR-LDG-03 cancelar devolve o saldo disponível")
    void cancelReleases() {
        UUID id = account("30.00");
        String key = UUID.randomUUID().toString();
        reserve(key, id, "30.00");
        decide.cancel(key);
        assertThat(accounts.find(id).available()).isEqualByComparingTo("30.00");
    }

    @Test
    @DisplayName("BR-LDG-01 não bloqueia além do disponível e não deixa reserva órfã")
    void refusesWithoutFunds() {
        UUID id = account("10.00");
        String key = UUID.randomUUID().toString();
        refused(() -> reserve(key, id, "10.01"), "INSUFFICIENT_FUNDS");
        refused(() -> decide.confirm(key), "RESERVATION_NOT_FOUND");
        refused(() -> reserve(key, id, "0.00"), "INVALID_AMOUNT");
        refused(() -> reserve(key, UUID.randomUUID(), "1.00"), "ACCOUNT_NOT_FOUND");
    }

    @Test
    @DisplayName("BR-LDG-05 o mesmo Pix recebido credita uma única vez")
    void creditsOnce() {
        UUID id = account("0.00");
        assertThat(credit.credit(id, new BigDecimal("50.00"), "E1")).isTrue();
        assertThat(credit.credit(id, new BigDecimal("50.00"), "E1")).isFalse();
        assertThat(accounts.find(id).balance()).isEqualByComparingTo("50.00");
        assertThatThrownBy(() -> accounts.find(UUID.randomUUID())).isInstanceOf(NotFoundException.class);
    }
}
