package br.com.pixmanager.utilitarios.core.domain.entity;

public record OtpMessage(String channel, String destination, String code, long validForSeconds) {}
