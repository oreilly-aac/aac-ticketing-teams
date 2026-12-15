package sysops.fitness;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Fitness functions for sysops_customer_domain.adl. One test per ASSERT.
 */
class CustomerDomainFitnessTest {

    private final JavaClasses classes = AdlPackages.production();

    @Test
    @DisplayName("ASSERT: Customer classes are only contained within components")
    void classesOnlyWithinComponents() {
        ArchRule rule = classes()
            .that().resideInAPackage("sysops.customer..")
            .should().resideInAnyPackage(AdlPackages.REGISTRATION, AdlPackages.PROFILE)
            .as("Customer domain classes must live in the registration or profile component");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Customer Registration has NO DEPENDENCY ON other components")
    void registrationHasNoComponentDependencies() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.REGISTRATION)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(AdlPackages.REGISTRATION))
            .as("Customer Registration must not depend on any other ADL component");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Customer Profile has NO DEPENDENCY ON other components")
    void profileHasNoComponentDependencies() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.PROFILE)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(AdlPackages.PROFILE))
            .as("Customer Profile must not depend on any other ADL component");
        rule.check(classes);
    }
}
