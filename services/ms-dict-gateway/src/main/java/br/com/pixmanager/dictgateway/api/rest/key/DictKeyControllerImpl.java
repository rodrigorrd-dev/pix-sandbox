package br.com.pixmanager.dictgateway.api.rest.key;

import br.com.pixmanager.dictgateway.api.rest.key.dto.request.KeyRequest;
import br.com.pixmanager.dictgateway.api.rest.key.dto.request.RegisterKeyRequest;
import br.com.pixmanager.dictgateway.api.rest.key.dto.response.LookupKeyResponse;
import br.com.pixmanager.dictgateway.api.rest.key.dto.response.RegisterKeyResponse;
import br.com.pixmanager.dictgateway.core.domain.entity.DictEntry;
import br.com.pixmanager.dictgateway.core.port.in.key.DeleteKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.LookupKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.RegisterKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.RegisterKeyUseCase.RegisterKeyCommand;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DictKeyControllerImpl implements DictKeyController {

    private final RegisterKeyUseCase registerKey;
    private final DeleteKeyUseCase deleteKey;
    private final LookupKeyUseCase lookupKey;

    public DictKeyControllerImpl(RegisterKeyUseCase registerKey, DeleteKeyUseCase deleteKey, LookupKeyUseCase lookupKey) {
        this.registerKey = registerKey;
        this.deleteKey = deleteKey;
        this.lookupKey = lookupKey;
    }

    @Override
    public ResponseEntity<RegisterKeyResponse> register(RegisterKeyRequest r) {
        DictEntry entry = registerKey.register(new RegisterKeyCommand(r.key(), r.keyType(), r.account().ispb(),
                r.account().branch(), r.account().number(), r.account().type(), r.holder().document(), r.holder().name()));
        return ResponseEntity.ok(new RegisterKeyResponse(entry.cid(), entry.registeredAt().toString()));
    }

    @Override
    public ResponseEntity<Void> delete(KeyRequest request) {
        deleteKey.delete(request.key());
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<LookupKeyResponse> lookup(KeyRequest request) {
        return ResponseEntity.ok(LookupKeyResponse.of(lookupKey.lookup(request.keyType(), request.key())));
    }
}
