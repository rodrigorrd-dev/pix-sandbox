package br.com.pixmanager.dictgateway.shared;

import br.com.pixmanager.dictgateway.shared.constant.ErrorCodes;
import br.com.pixmanager.dictgateway.shared.exception.BusinessException;
import br.com.pixmanager.dictgateway.shared.exception.ClassifiedError;
import br.com.pixmanager.dictgateway.shared.exception.ConflictException;
import br.com.pixmanager.dictgateway.shared.exception.DependencyUnavailableException;
import br.com.pixmanager.dictgateway.shared.exception.ErrorCategory;
import br.com.pixmanager.dictgateway.shared.exception.ExceptionClassifier;
import br.com.pixmanager.dictgateway.shared.exception.IntegrationException;
import br.com.pixmanager.dictgateway.shared.exception.InvalidDocumentException;
import br.com.pixmanager.dictgateway.shared.exception.NotFoundException;
import br.com.pixmanager.dictgateway.shared.logging.PiiMasker;
import br.com.pixmanager.dictgateway.shared.logging.PiiMaskingConverter;
import br.com.pixmanager.dictgateway.shared.logging.PiiValueMasker;
import br.com.pixmanager.dictgateway.shared.model.document.Cnpj;
import br.com.pixmanager.dictgateway.shared.model.document.Cpf;
import br.com.pixmanager.dictgateway.shared.model.document.Document;
import br.com.pixmanager.dictgateway.shared.config.SimulatorGuard;
import ch.qos.logback.classic.spi.LoggingEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.StaticMessageSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SharedKernelTest {

    @Test
    @DisplayName("NFR-07 CPF e CNPJ válidos saem mascarados do log; o resto do texto fica igual")
    void masksDocuments() {
        assertThat(PiiMasker.maskText("cpf 529.982.247-25 e cnpj 11222333000181, conta 100002"))
                .isEqualTo("cpf ***.982.247-** e cnpj **.222.333/0001-**, conta 100002");
        assertThat(PiiMasker.maskText("12345678901")).isEqualTo("12345678901");
        assertThat(PiiMasker.maskText(null)).isNull();
        assertThat(new PiiValueMasker().mask(null, "52998224725")).isEqualTo("***.982.247-**");
        assertThat(new PiiValueMasker().mask(null, "nada a mascarar")).isNull();
        assertThat(new PiiValueMasker().mask(null, 52998224725L)).isNull();
        LoggingEvent event = new LoggingEvent();
        event.setMessage("doc 52998224725");
        assertThat(new PiiMaskingConverter().convert(event)).isEqualTo("doc ***.982.247-**");
    }

    @Test
    @DisplayName("NFR-07 documento só se constrói válido e nunca se imprime em claro")
    void documents() {
        assertThat(Document.of("529.982.247-25")).isEqualTo(Cpf.of("52998224725"));
        assertThat(Document.of("11.222.333/0001-81")).isEqualTo(Cnpj.of("11222333000181"));
        assertThat(Cpf.of("52998224725").type()).isEqualTo("CPF");
        assertThat(Cpf.of("52998224725").isIndividual()).isTrue();
        assertThat(Cpf.of("52998224725")).hasToString("***.982.247-**");
        assertThat(Cnpj.of("11222333000181").type()).isEqualTo("CNPJ");
        assertThat(Cnpj.of("11222333000181")).hasToString("**.222.333/0001-**");
        assertThat(Document.maskedOrNull(null)).isNull();
        assertThat(Document.maskedOrNull(Cpf.of("52998224725"))).isEqualTo("***.982.247-**");
        assertThat(Cpf.isValid("11111111111")).isFalse();
        assertThat(Cnpj.isValid("00000000000000")).isFalse();
        for (Runnable invalid : new Runnable[]{() -> Cpf.of("123"), () -> Cnpj.of("123"), () -> Document.of("123")}) {
            assertThatThrownBy(invalid::run).isInstanceOf(InvalidDocumentException.class).hasMessageNotContaining("123");
        }
    }

    @Test
    @DisplayName("NFR-03 cada exceção vira a categoria certa: 4xx é recusa de negócio, 502/503 é falha técnica")
    void classifiesErrors() {
        StaticMessageSource messages = new StaticMessageSource();
        messages.setUseCodeAsDefaultMessage(true);
        ExceptionClassifier classifier = new ExceptionClassifier(messages);
        assertCategory(classifier, new NotFoundException(ErrorCodes.NOT_FOUND, "x"), ErrorCategory.NOT_FOUND);
        assertCategory(classifier, new ConflictException(ErrorCodes.CONFLICT, "x"), ErrorCategory.CONFLICT);
        assertCategory(classifier, new BusinessException(ErrorCodes.INVALID_PAYLOAD, "x"), ErrorCategory.UNPROCESSABLE_ENTITY);
        assertCategory(classifier, new DependencyUnavailableException("x", null), ErrorCategory.SERVICE_UNAVAILABLE);
        assertCategory(classifier, new IntegrationException(ErrorCodes.DEPENDENCY_FAILURE, "x", null), ErrorCategory.BAD_GATEWAY);
        assertCategory(classifier, new IllegalArgumentException("x"), ErrorCategory.BAD_REQUEST);
        assertCategory(classifier, new IllegalStateException("x"), ErrorCategory.INTERNAL_ERROR);
    }

    private static void assertCategory(ExceptionClassifier classifier, Exception exception, ErrorCategory expected) {
        ClassifiedError error = classifier.classify(exception);
        assertThat(error.category()).isEqualTo(expected);
        error.logTo(LoggerFactory.getLogger(SharedKernelTest.class), null);
        error.logTo(LoggerFactory.getLogger(SharedKernelTest.class), "contexto");
    }

    @Test
    @DisplayName("NFR-07 o simulador se recusa a subir em hml/prd")
    void refusesProductionProfiles() {
        assertThatThrownBy(SimulatorGuard::new).isInstanceOf(IllegalStateException.class).hasMessageContaining("hml/prd");
    }
}
