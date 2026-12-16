package br.com.pixmanager.spigateway.core.domain.entity;

import java.math.BigDecimal;

/** Pix que chega a uma conta da instituição. {@code payer} pode ser nulo (pagador desconhecido). */
public record SettledPix(String messageId, String endToEndId, String txid, BigDecimal amount, String receiverIspb,
                         String receiverBranch, String receiverAccount, String receiverAccountType, HolderAccount payer) {}
