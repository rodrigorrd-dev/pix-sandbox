package br.com.pixmanager.ledger.api.rest.account.dto.response;

import br.com.pixmanager.ledger.core.domain.entity.Posting;

import java.math.BigDecimal;
import java.time.Instant;

public record PostingResponse(BigDecimal amount, String direction, String reference, Instant createdAt) {

    public static PostingResponse of(Posting posting) {
        return new PostingResponse(posting.amount(), posting.direction().name(), posting.reference(), posting.createdAt());
    }
}
