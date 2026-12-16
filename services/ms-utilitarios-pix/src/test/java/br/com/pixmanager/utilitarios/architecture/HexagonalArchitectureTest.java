package br.com.pixmanager.utilitarios.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@DisplayName("NFR-01 arquitetura hexagonal (ArchUnit)")
class HexagonalArchitectureTest {

    private static final String BASE = "br.com.pixmanager.utilitarios";
    private static JavaClasses imported;

    @BeforeAll
    static void load() {
        imported = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS).importPackages(BASE);
    }

    @Test
    @DisplayName("o core é Java puro")
    void coreIsPureJava() {
        noClasses().that().resideInAPackage(BASE + ".core..").should().dependOnClassesThat()
                .resideInAnyPackage("org.springframework..", "org.apache.kafka..", "org.apache.avro..", "io.confluent..",
                        "com.fasterxml.jackson..", "jakarta..", "java.sql..", "br.com.pixmanager.events..").check(imported);
    }

    @Test
    @DisplayName("a dependência aponta para dentro")
    void dependenciesPointInwards() {
        noClasses().that().resideInAPackage(BASE + ".core..").should().dependOnClassesThat()
                .resideInAnyPackage(BASE + ".api..", BASE + ".infrastructure..").check(imported);
        noClasses().that().resideInAPackage(BASE + ".api..").should().dependOnClassesThat()
                .resideInAPackage(BASE + ".infrastructure..").check(imported);
        noClasses().that().resideInAPackage(BASE + ".infrastructure..").should().dependOnClassesThat()
                .resideInAPackage(BASE + ".api..").check(imported);
    }

    @Test
    @DisplayName("nomes: portas e contrato REST separado do comportamento")
    void naming() {
        classes().that().resideInAPackage(BASE + ".core.port.in..").and().areInterfaces()
                .should().haveSimpleNameEndingWith("UseCase").check(imported);
        classes().that().resideInAPackage(BASE + ".core.port.out..").and().areInterfaces()
                .should().haveSimpleNameEndingWith("PortOut").check(imported);
        classes().that().areAnnotatedWith(RestController.class)
                .should().haveSimpleNameEndingWith("ControllerImpl").check(imported);
    }
}
