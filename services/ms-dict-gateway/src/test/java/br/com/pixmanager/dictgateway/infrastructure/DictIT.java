package br.com.pixmanager.dictgateway.infrastructure;

import br.com.pixmanager.dictgateway.core.port.in.key.DeleteKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.LookupKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.RegisterKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.RegisterKeyUseCase.RegisterKeyCommand;
import br.com.pixmanager.dictgateway.core.port.in.recovery.FundsRecoveryUseCase;
import br.com.pixmanager.dictgateway.shared.exception.ConflictException;
import br.com.pixmanager.dictgateway.shared.exception.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "pix.dict.external-fallback=true")
@Testcontainers
class DictIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired RegisterKeyUseCase register;
    @Autowired LookupKeyUseCase lookup;
    @Autowired DeleteKeyUseCase delete;
    @Autowired FundsRecoveryUseCase recoveries;

    private static RegisterKeyCommand command(String key, String account) {
        return new RegisterKeyCommand(key, "EMAIL", "12345678", "0001", account, "CACC", "39053344705", "Teste");
    }

    @Test
    @DisplayName("BR-DICT-01/02 repetir devolve o mesmo cid; outra conta é conflito")
    void registerIsIdempotentAndExclusive() {
        String key = UUID.randomUUID() + "@example.com";
        String cid = register.register(command(key, "100002")).cid();
        assertThat(register.register(command(key, "100002")).cid()).isEqualTo(cid);
        assertThatThrownBy(() -> register.register(command(key, "999999"))).isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("BR-DICT-03/04/05/06 chave da casa, inexistente, de outro banco e removida")
    void lookupAndDelete() {
        String key = UUID.randomUUID() + "@example.com";
        register.register(command(key, "100002"));
        assertThat(lookup.lookup("EMAIL", key).account()).isEqualTo("100002");
        assertThatThrownBy(() -> lookup.lookup("EMAIL", "naoexiste@example.com")).isInstanceOf(NotFoundException.class);
        delete.delete(key);
        assertThat(lookup.lookup("EMAIL", key).ispb()).isEqualTo("60746948");
    }

    @Test
    @DisplayName("BR-DICT-07 recuperação de fundos abre e cancela")
    void fundsRecovery() {
        String id = recoveries.open("E1");
        assertThat(id).startsWith("FR-");
        recoveries.cancel(id);
    }
}
