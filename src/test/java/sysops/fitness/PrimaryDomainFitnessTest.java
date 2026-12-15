package sysops.fitness;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Fitness function for sysops_domains_primary.adl.
 * ASSERT(CLASSES are only CONTAINED within SUBDOMAINS within DOMAINS)
 */
class PrimaryDomainFitnessTest {

    private final JavaClasses classes = AdlPackages.production();

    @Test
    @DisplayName("ASSERT: classes are only contained within subdomains/components within domains")
    void classesOnlyWithinDomainComponents() {
        ArchRule rule = classes()
            .should().resideInAnyPackage(AdlPackages.ALL_COMPONENTS)
            .as("every class must live in a leaf component package defined in the ADL, "
                + "never directly in the system root or a bare domain/subdomain package");
        rule.check(classes);
    }
}
