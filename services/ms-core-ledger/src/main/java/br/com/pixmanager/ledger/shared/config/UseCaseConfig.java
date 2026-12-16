package br.com.pixmanager.ledger.shared.config;

import br.com.pixmanager.ledger.core.application.service.account.AccountService;
import br.com.pixmanager.ledger.core.application.service.reservation.DecideReservationService;
import br.com.pixmanager.ledger.core.application.service.reservation.ReserveFundsService;
import br.com.pixmanager.ledger.core.port.in.account.CreditPixUseCase;
import br.com.pixmanager.ledger.core.port.in.account.OpenAccountUseCase;
import br.com.pixmanager.ledger.core.port.in.account.QueryAccountUseCase;
import br.com.pixmanager.ledger.core.port.in.reservation.DecideReservationUseCase;
import br.com.pixmanager.ledger.core.port.in.reservation.ReserveFundsUseCase;
import br.com.pixmanager.ledger.core.port.out.persistence.AccountPersistencePortOut;
import br.com.pixmanager.ledger.core.port.out.persistence.PostingPersistencePortOut;
import br.com.pixmanager.ledger.core.port.out.persistence.ReservationPersistencePortOut;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.Clock;

import static br.com.pixmanager.ledger.shared.config.TransactionalUseCases.wrap;

/** Services do core são classes puras: viram bean aqui, cada caso de uso dentro da própria transação. */
@Configuration
public class UseCaseConfig {

    @Bean
    ReserveFundsUseCase reserveFundsUseCase(AccountPersistencePortOut accounts, ReservationPersistencePortOut reservations,
                                            PlatformTransactionManager tx) {
        return wrap(ReserveFundsUseCase.class, new ReserveFundsService(accounts, reservations), tx);
    }

    @Bean
    DecideReservationUseCase decideReservationUseCase(AccountPersistencePortOut accounts, ReservationPersistencePortOut reservations,
                                                      PostingPersistencePortOut postings, Clock clock, PlatformTransactionManager tx) {
        return wrap(DecideReservationUseCase.class, new DecideReservationService(accounts, reservations, postings, clock), tx);
    }

    @Bean
    OpenAccountUseCase openAccountUseCase(AccountPersistencePortOut accounts, PostingPersistencePortOut postings, Clock clock,
                                          PlatformTransactionManager tx) {
        return wrap(OpenAccountUseCase.class, new AccountService(accounts, postings, clock), tx);
    }

    @Bean
    QueryAccountUseCase queryAccountUseCase(AccountPersistencePortOut accounts, PostingPersistencePortOut postings, Clock clock,
                                            PlatformTransactionManager tx) {
        return wrap(QueryAccountUseCase.class, new AccountService(accounts, postings, clock), tx);
    }

    @Bean
    CreditPixUseCase creditPixUseCase(AccountPersistencePortOut accounts, PostingPersistencePortOut postings, Clock clock,
                                      PlatformTransactionManager tx) {
        return wrap(CreditPixUseCase.class, new AccountService(accounts, postings, clock), tx);
    }
}
