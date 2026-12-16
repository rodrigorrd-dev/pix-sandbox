package br.com.pixmanager.dictgateway.core.application.service.key;

import br.com.pixmanager.dictgateway.core.domain.entity.DictEntry;
import br.com.pixmanager.dictgateway.core.port.in.key.DeleteKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.LookupKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.RegisterKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.out.persistence.DictEntryPersistencePortOut;
import br.com.pixmanager.dictgateway.shared.constant.ErrorCodes;
import br.com.pixmanager.dictgateway.shared.exception.ConflictException;
import br.com.pixmanager.dictgateway.shared.exception.NotFoundException;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/** BR-DICT-01..06. */
public class DictKeyService implements RegisterKeyUseCase, DeleteKeyUseCase, LookupKeyUseCase {

    /** "Outro banco" fictício (SPEC 04). */
    private static final String EXTERNAL_ISPB = "60746948";

    private final DictEntryPersistencePortOut entries;
    private final boolean externalFallback;
    private final Clock clock;

    public DictKeyService(DictEntryPersistencePortOut entries, boolean externalFallback, Clock clock) {
        this.entries = entries;
        this.externalFallback = externalFallback;
        this.clock = clock;
    }

    @Override
    public DictEntry register(RegisterKeyCommand c) {
        DictEntry candidate = new DictEntry(c.key(), c.keyType(), "cid-" + UUID.randomUUID(), c.ispb(), c.branch(), c.account(),
                c.accountType(), c.ownerDocument(), c.ownerName(), clock.instant());
        if (entries.insertIfAbsent(candidate)) {
            return candidate;
        }
        DictEntry current = entries.findByKey(c.key()).orElseThrow();
        if (!current.sameOwnerAndAccount(candidate)) {
            throw new ConflictException(ErrorCodes.CONFLICT, "Chave já registrada para outra conta.");
        }
        return current;
    }

    @Override
    public void delete(String key) {
        entries.deleteByKey(key);
    }

    @Override
    public DictEntry lookup(String keyType, String key) {
        if (key.contains("naoexiste")) {
            throw notFound();
        }
        return entries.findByKey(key).orElseGet(() -> {
            if (!externalFallback) {
                throw notFound();
            }
            return new DictEntry(key, keyType, "cid-externo", EXTERNAL_ISPB, "0001", "987654", "CACC", "11144477735",
                    "Maria Beneficiária", Instant.parse("2020-01-01T00:00:00Z"));
        });
    }

    private static NotFoundException notFound() {
        return new NotFoundException(ErrorCodes.NOT_FOUND, "Chave não encontrada no DICT");
    }
}
