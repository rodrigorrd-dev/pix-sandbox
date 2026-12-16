package br.com.pixmanager.utilitarios.api.rest.webhook.dto.response;

import com.fasterxml.jackson.databind.JsonNode;

public record WebhookDeliveryResponse(String mode, boolean signatureValid, boolean timestampFresh, JsonNode body) {}
