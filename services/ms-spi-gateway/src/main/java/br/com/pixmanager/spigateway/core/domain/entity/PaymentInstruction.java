package br.com.pixmanager.spigateway.core.domain.entity;

import java.math.BigDecimal;
import java.util.UUID;

/** O que um pacs.008 leva: de qual conta sai e para onde vai. */
public record PaymentInstruction(String endToEndId, UUID payerAccountId, BigDecimal amount, String destinationIspb,
                                 String destinationBranch, String destinationAccount, String destinationAccountType, String txid) {}
