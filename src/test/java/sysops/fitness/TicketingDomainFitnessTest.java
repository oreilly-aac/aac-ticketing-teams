package sysops.fitness;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Fitness functions for sysops_ticketing_domain.adl. One test per ASSERT.
 */
class TicketingDomainFitnessTest {

    private final JavaClasses classes = AdlPackages.production();

    @Test
    @DisplayName("ASSERT: Ticketing classes are only contained within components and subdomains")
    void classesOnlyWithinComponentsAndSubdomains() {
        ArchRule rule = classes()
            .that().resideInAPackage("sysops.ticketing..")
            .should().resideInAnyPackage(
                AdlPackages.CREATION, AdlPackages.TICKET_QUEUE, AdlPackages.COMPLETION,
                AdlPackages.ASSIGN_EXPERT, AdlPackages.CUSTOMER_NOTIFICATION,
                AdlPackages.ROUTING, AdlPackages.EXPERT_STATUS)
            .as("Ticketing domain classes must live in a component of the domain or its Assignment subdomain");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Ticket Creation IS ONLY DEPENDENT ON Ticket Queue")
    void ticketCreationOnlyDependsOnTicketQueue() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.CREATION)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(AdlPackages.CREATION, AdlPackages.TICKET_QUEUE))
            .as("Ticket Creation may depend only on Ticket Queue");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Ticket Queue IS ONLY DEPENDENT ON Ticket Assignment")
    void ticketQueueOnlyDependsOnTicketAssignment() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.TICKET_QUEUE)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(AdlPackages.TICKET_QUEUE, AdlPackages.ASSIGN_EXPERT))
            .as("Ticket Queue may depend only on Ticket Assignment");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Ticket Completion IS ONLY DEPENDENT ON Expert Status")
    void ticketCompletionOnlyDependsOnExpertStatus() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.COMPLETION)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(AdlPackages.COMPLETION, AdlPackages.EXPERT_STATUS))
            .as("Ticket Completion may depend only on Expert Status");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Ticket Assignment IS ONLY DEPENDENT ON Customer Notification, Ticket Routing, Expert Status")
    void ticketAssignmentDependsOnlyOnPermittedSiblings() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.ASSIGN_EXPERT)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(
                AdlPackages.ASSIGN_EXPERT, AdlPackages.CUSTOMER_NOTIFICATION,
                AdlPackages.ROUTING, AdlPackages.EXPERT_STATUS))
            .as("Ticket Assignment may depend only on Customer Notification, Ticket Routing, and Expert Status");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Customer Notification has NO DEPENDENCY ON other components")
    void customerNotificationHasNoComponentDependencies() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.CUSTOMER_NOTIFICATION)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(AdlPackages.CUSTOMER_NOTIFICATION))
            .as("Customer Notification must not depend on any other ADL component");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Ticket Routing has NO DEPENDENCY ON other components")
    void ticketRoutingHasNoComponentDependencies() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.ROUTING)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(AdlPackages.ROUTING))
            .as("Ticket Routing must not depend on any other ADL component");
        rule.check(classes);
    }

    @Test
    @DisplayName("ASSERT: Expert Status has NO DEPENDENCY ON other components")
    void expertStatusHasNoComponentDependencies() {
        ArchRule rule = noClasses()
            .that().resideInAPackage(AdlPackages.EXPERT_STATUS)
            .should().dependOnClassesThat()
            .resideInAnyPackage(AdlPackages.otherComponentsThan(AdlPackages.EXPERT_STATUS))
            .as("Expert Status must not depend on any other ADL component");
        rule.check(classes);
    }
}
