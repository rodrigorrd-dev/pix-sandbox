package br.com.pixmanager.dictgateway.shared.exception;

import br.com.pixmanager.dictgateway.shared.constant.ErrorCodes;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import static br.com.pixmanager.dictgateway.shared.exception.ClassifiedError.Severity.ERROR;
import static br.com.pixmanager.dictgateway.shared.exception.ClassifiedError.Severity.WARN;

/** A única tabela "exceção → categoria + código + mensagem segura". Subclasses antes da superclasse. */
public class ExceptionClassifier {

    private final MessageSource messages;

    public ExceptionClassifier(MessageSource messages) {
        this.messages = messages;
    }

    public ClassifiedError classify(Throwable cause) {
        return switch (cause) {
            case NotFoundException notFound ->
                    ClassifiedError.of(ErrorCategory.NOT_FOUND, notFound.getCode(), notFound.getMessage());
            case ConflictException conflict ->
                    ClassifiedError.of(ErrorCategory.CONFLICT, conflict.getCode(), conflict.getMessage());
            case BusinessException business ->
                    ClassifiedError.of(ErrorCategory.UNPROCESSABLE_ENTITY, business.getCode(), business.getMessage());
            case DependencyUnavailableException unavailable ->
                    ClassifiedError.of(ErrorCategory.SERVICE_UNAVAILABLE, unavailable.getCode(), msg("error.unavailable.detail"))
                            .logged(WARN, "Dependência indisponível: " + unavailable.getMessage(), null);
            case IntegrationException integration ->
                    ClassifiedError.of(ErrorCategory.BAD_GATEWAY, integration.getCode(), msg("error.integration.detail"))
                            .logged(ERROR, "Falha de integração: " + integration.getMessage(), integration);
            case IllegalArgumentException illegalArgument ->
                    ClassifiedError.of(ErrorCategory.BAD_REQUEST, ErrorCodes.INVALID_PAYLOAD, msg("error.invalidRequest.detail"))
                            .logged(WARN, "Argumento inválido: " + illegalArgument.getMessage(), null);
            default ->
                    ClassifiedError.of(ErrorCategory.INTERNAL_ERROR, ErrorCodes.INTERNAL_ERROR, msg("error.internal.detail"))
                            .logged(ERROR, "Erro não tratado: " + cause.getClass().getSimpleName(), cause);
        };
    }

    private String msg(String key) {
        return messages.getMessage(key, null, key, LocaleContextHolder.getLocale());
    }
}
