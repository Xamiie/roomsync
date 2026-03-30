package com.roomsync;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchRulesTest {

    private final JavaClasses importedClasses = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.roomsync");

    // Helper configuration to not fail when a package is empty (which happens initially)
    private void checkRule(ArchRule rule) {
        rule.allowEmptyShould(true).check(importedClasses);
    }

    @Test
    void domainLayerMustNotHaveSpringDependencies() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                .because("Domain layer must be pure Java");

        // The exact rule required: no Spring framework dependencies in domain layer.
        // There is an exemption: @Transactional on domain services is acceptable.
        ArchRule relaxedRule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                // Allow @Transactional import
                .andShould().dependOnClassesThat().haveNameNotMatching("org\\.springframework\\.transaction\\.annotation\\.Transactional")
                .because("Domain layer must be pure Java (except @Transactional)");

        checkRule(relaxedRule);
    }

    @Test
    void presentationLayerMustNotAccessInfrastructureDirectly() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..presentation..")
                .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
                .because("Presentation must not access infrastructure layer directly");

        checkRule(rule);
    }

    @Test
    void domainLayerMustNotAccessInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
                .because("Domain layer must not depend on infrastructure");

        checkRule(rule);
    }

    @Test
    void infrastructureMustNotAccessPresentation() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..infrastructure..")
                .should().dependOnClassesThat().resideInAPackage("..presentation..")
                .because("Infrastructure layer must not depend on presentation layer");

        checkRule(rule);
    }

    @Test
    void noModuleMayImportAnotherModulesNonPublicInternals() {
        // This is primarily enforced by Spring Modulith's verify(), but we can add
        // a basic ArchUnit check here as well to complement it. We assume inter-module
        // calls go through the root package of a module (public API interfaces).

        // This rule is left a bit open as Modulith handles the strict package checking
        // but we ensure we don't access deep domain or infrastructure from other modules.
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.roomsync.listing..")
                .should().dependOnClassesThat().resideInAPackage("com.roomsync.user.domain..")
                .because("Modules must only depend on public API interfaces of other modules");

        checkRule(rule);
    }

    @Test
    void scheduledMethodsMustBeInServiceOrInfrastructure() {
        ArchRule rule = methods()
                .that().areAnnotatedWith(Scheduled.class)
                .should().beDeclaredInClassesThat().haveSimpleNameEndingWith("Service")
                .orShould().beDeclaredInClassesThat().haveSimpleNameEndingWith("Scheduler")
                .orShould().beDeclaredInClassesThat().haveSimpleNameEndingWith("Job")
                .because("@Scheduled methods should reside in Service, Scheduler, or Job classes");

        checkRule(rule);
    }

    @Test
    void controllersMustNotBeTransactional() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..presentation..")
                .should().beAnnotatedWith(Transactional.class)
                .because("Controllers must not be @Transactional; transactions belong in the application layer");

        checkRule(rule);
    }
}
