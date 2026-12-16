package br.com.pixmanager.dictgateway.shared.exception.handler;

import br.com.pixmanager.dictgateway.shared.constant.ErrorCodes;
import br.com.pixmanager.dictgateway.shared.exception.BusinessException;
import br.com.pixmanager.dictgateway.shared.exception.ClassifiedError;
import br.com.pixmanager.dictgateway.shared.exception.ErrorCategory;
import br.com.pixmanager.dictgateway.shared.exception.ExceptionClassifier;
import br.com.pixmanager.dictgateway.shared.exception.IntegrationException;
import br.com.pixmanager.dictgateway.shared.properties.ErrorProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Traduz exceções em {@code application/problem+json} (RFC 9457); a decisão vem do {@link ExceptionClassifier}. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageSource messages;
    private final ErrorProperties errorProperties;
    private final ExceptionClassifier classifier;

    public GlobalExceptionHandler(MessageSource messages, ErrorProperties errorProperties) {
        this.messages = messages;
        this.errorProperties = errorProperties;
        this.classifier = new ExceptionClassifier(messages);
    }

    @ExceptionHandler({BusinessException.class, IntegrationException.class, IllegalArgumentException.class})
    ProblemDetail handleDomain(Exception exception) {
        ClassifiedError error = classifier.classify(exception);
        error.logTo(log, null);
        return ProblemDetails.of(errorProperties, statusOf(error.category()), title(error.category()), error.message(), error.code());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    ProblemDetail handleBadRequest(Exception exception) {
        log.warn("Requisição malformada: {}", exception.getClass().getSimpleName());
        return ProblemDetails.of(errorProperties, HttpStatus.BAD_REQUEST, msg("error.invalidRequest.title"),
                msg("error.invalidRequest.detail"), ErrorCodes.INVALID_PAYLOAD);
    }

    private static HttpStatus statusOf(ErrorCategory category) {
        return HttpStatus.valueOf(category.httpStatus());
    }

    private String title(ErrorCategory category) {
        return msg("error.title." + category.name());
    }

    private String msg(String key) {
        return messages.getMessage(key, null, key, LocaleContextHolder.getLocale());
    }
}
