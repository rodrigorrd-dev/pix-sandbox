package br.com.pixmanager.utilitarios.core.application.service.otp;

import br.com.pixmanager.utilitarios.core.domain.entity.OtpMessage;
import br.com.pixmanager.utilitarios.core.port.in.otp.OtpInboxUseCase;
import br.com.pixmanager.utilitarios.core.port.out.store.MessageStorePortOut;
import br.com.pixmanager.utilitarios.shared.constant.ErrorCodes;
import br.com.pixmanager.utilitarios.shared.exception.NotFoundException;

/** BR-UTL-04. */
public class OtpInboxService implements OtpInboxUseCase {

    private final MessageStorePortOut store;

    public OtpInboxService(MessageStorePortOut store) {
        this.store = store;
    }

    @Override
    public void accept(OtpMessage message) {
        store.save(message);
    }

    @Override
    public OtpMessage last(String destination) {
        return store.lastOtp(destination)
                .orElseThrow(() -> new NotFoundException(ErrorCodes.NOT_FOUND, "nenhum código enviado a esse destino"));
    }
}
