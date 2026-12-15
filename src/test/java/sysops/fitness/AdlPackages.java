package sysops.fitness;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Package identifiers derived directly from the ADL. Each component's logical name maps to the
 * physical package segment given after {@code AS}. Shared by the fitness functions so the ADL is
 * the single source of truth for structure and dependency rules.
 */
final class AdlPackages {

    private AdlPackages() {
    }

    static final String ROOT = "sysops";

    // Customer domain components
    static final String REGISTRATION = "sysops.customer.registration..";
    static final String PROFILE = "sysops.customer.profile..";

    // Ticketing domain components
    static final String CREATION = "sysops.ticketing.creation..";
    static final String TICKET_QUEUE = "sysops.ticketing.ticket_queue..";
    static final String COMPLETION = "sysops.ticketing.completion..";

    // Ticketing / Assignment subdomain components
    static final String ASSIGN_EXPERT = "sysops.ticketing.assignment.assign_expert..";
    static final String CUSTOMER_NOTIFICATION = "sysops.ticketing.assignment.customer_notification..";
    static final String ROUTING = "sysops.ticketing.assignment.routing..";
    static final String EXPERT_STATUS = "sysops.ticketing.assignment.expert_status..";

    // Survey domain components
    static final String SEND_SURVEY = "sysops.survey.invitation..";
    static final String RECEIVE_SURVEY = "sysops.survey.response..";
    static final String SURVEY_TEMPLATES = "sysops.survey.template..";

    // Infrastructure domain components
    static final String ADMIN_LOGIN = "sysops.infrastructure.admin-login..";
    static final String CUSTOMER_LOGIN = "sysops.infrastructure.customer-login..";
    static final String METRICS_GATHERING = "sysops.infrastructure.observability..";

    /** Every leaf component package in the ADL. */
    static final String[] ALL_COMPONENTS = {
        REGISTRATION, PROFILE,
        CREATION, TICKET_QUEUE, COMPLETION,
        ASSIGN_EXPERT, CUSTOMER_NOTIFICATION, ROUTING, EXPERT_STATUS
    };

    /** All production classes (tests excluded). */
    static JavaClasses production() {
        return new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(ROOT);
    }

    /** Every component package except the ones listed (the "other components" a rule must forbid). */
    static String[] otherComponentsThan(String... keep) {
        List<String> keepList = Arrays.asList(keep);
        List<String> others = new ArrayList<>();
        for (String component : ALL_COMPONENTS) {
            if (!keepList.contains(component)) {
                others.add(component);
            }
        }
        return others.toArray(new String[0]);
    }
}
