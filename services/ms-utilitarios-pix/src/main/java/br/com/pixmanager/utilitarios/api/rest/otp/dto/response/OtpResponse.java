package br.com.pixmanager.utilitarios.api.rest.otp.dto.response;

public record OtpResponse(String channel, String destination, String code, long validForSeconds) {}
