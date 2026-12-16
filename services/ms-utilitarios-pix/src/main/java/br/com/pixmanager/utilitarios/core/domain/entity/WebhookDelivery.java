package br.com.pixmanager.utilitarios.core.domain.entity;

/** O que chegou no receptor fictício. */
public record WebhookDelivery(String mode, boolean signatureValid, boolean timestampFresh, String body) {}
