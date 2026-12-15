package sysops.fitness;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.junit.jupiter.api.Assertions.fail;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.library.dependencies.SliceAssignment;
import com.tngtech.archunit.library.dependencies.SliceIdentifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Fitness functions for circular-dependencies.adl. One test per ASSERT.
 *
 * <p>Classes are mapped to the ADL components that contain them, and the resulting component
 * dependency graph is checked for cycles. Cycles are found as strongly connected components, so
 * both direct (A -> B -> A) and transitive (A -> B -> C -> A) cycles are detected.
 */
class CircularDependencyFitnessTest {

    /** A component from the ADL: its logical name, owning domain, and physical package. */
    private static final class Component {
        final String name;
        final String domain;
        final String pkg;

        Component(String name, String domain, String packagePattern) {
            this.name = name;
            this.domain = domain;
            this.pkg = packagePattern.endsWith("..")
                ? packagePattern.substring(0, packagePattern.length() - 2)
                : packagePattern;
        }

        boolean contains(JavaClass javaClass) {
            String p = javaClass.getPackageName();
            return p.equals(pkg) || p.startsWith(pkg + ".");
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /** Every component defined in circular-dependencies.adl. */
    private static final List<Component> COMPONENTS = Arrays.asList(
        new Component("Ticket Creation", "Ticketing", AdlPackages.CREATION),
        new Component("Ticket Completion", "Ticketing", AdlPackages.COMPLETION),
        new Component("Ticket Queue", "Ticketing", AdlPackages.TICKET_QUEUE),
        new Component("Ticket Assignment", "Ticketing", AdlPackages.ASSIGN_EXPERT),
        new Component("Expert Status", "Ticketing", AdlPackages.EXPERT_STATUS),
        new Component("Ticket Routing", "Ticketing", AdlPackages.ROUTING),
        new Component("Customer Notification", "Ticketing", AdlPackages.CUSTOMER_NOTIFICATION),
        new Component("Profile", "Customer", AdlPackages.PROFILE),
        new Component("Registration", "Customer", AdlPackages.REGISTRATION),
        new Component("Send Survey", "Survey", AdlPackages.SEND_SURVEY),
        new Component("Receive Survey", "Survey", AdlPackages.RECEIVE_SURVEY),
        new Component("Survey Templates", "Survey", AdlPackages.SURVEY_TEMPLATES),
        new Component("Admin Login", "Infrastructure", AdlPackages.ADMIN_LOGIN),
        new Component("Customer Login", "Infrastructure", AdlPackages.CUSTOMER_LOGIN),
        new Component("Metrics Gathering", "Infrastructure", AdlPackages.METRICS_GATHERING));

    private final JavaClasses classes = AdlPackages.production();

    @Test
    @DisplayName("ASSERT: No CIRCULAR DEPENDENCIES exist between COMPONENTS")
    void componentsAreFreeOfCycles() {
        slices()
            .assignedFrom(new ComponentSliceAssignment())
            .should().beFreeOfCycles()
            .as("ADL components must not form circular dependencies")
            .check(classes);
    }

    @Test
    @DisplayName("ASSERT: No CIRCULAR DEPENDENCIES exist between COMPONENTS within the same DOMAIN or SUBDOMAIN")
    void noCyclesWithinADomain() {
        List<String> violations = new ArrayList<>();
        for (Set<Component> cycle : cycles()) {
            if (domainsOf(cycle).size() == 1) {
                violations.add(domainsOf(cycle).iterator().next() + " domain: " + describe(cycle));
            }
        }
        assertNoViolations("Circular dependencies within a domain", violations);
    }

    @Test
    @DisplayName("ASSERT: No CIRCULAR DEPENDENCIES exist between COMPONENTS in different DOMAINS")
    void noCyclesAcrossDomains() {
        List<String> violations = new ArrayList<>();
        for (Set<Component> cycle : cycles()) {
            if (domainsOf(cycle).size() > 1) {
                violations.add("Domains " + domainsOf(cycle) + ": " + describe(cycle));
            }
        }
        assertNoViolations("Circular dependencies across domains", violations);
    }

    @Test
    @DisplayName("ASSERT: CIRCULAR DEPENDENCIES include both direct and transitive cycles")
    void noDirectOrTransitiveCycles() {
        Map<Component, Set<Component>> graph = componentGraph();
        List<String> violations = new ArrayList<>();
        for (Set<Component> cycle : cycles()) {
            String kind = cycle.size() == 2 ? "Direct cycle" : "Transitive cycle";
            violations.add(kind + ": " + describe(cycle) + " (edges " + edgesWithin(cycle, graph) + ")");
        }
        assertNoViolations("Direct or transitive circular dependencies", violations);
    }

    // ---------------------------------------------------------------------------------------
    // Component graph and cycle detection
    // ---------------------------------------------------------------------------------------

    /** Maps each class to the ADL component containing it; classes outside components are ignored. */
    private static final class ComponentSliceAssignment implements SliceAssignment {
        @Override
        public SliceIdentifier getIdentifierOf(JavaClass javaClass) {
            return componentOf(javaClass)
                .map(c -> SliceIdentifier.of(c.name))
                .orElse(SliceIdentifier.ignore());
        }

        @Override
        public String getDescription() {
            return "ADL components";
        }
    }

    private static Optional<Component> componentOf(JavaClass javaClass) {
        return COMPONENTS.stream().filter(c -> c.contains(javaClass)).findFirst();
    }

    /** Component-to-component dependencies derived from class-level dependencies. */
    private Map<Component, Set<Component>> componentGraph() {
        Map<Component, Set<Component>> graph = new LinkedHashMap<>();
        COMPONENTS.forEach(c -> graph.put(c, new LinkedHashSet<>()));
        for (JavaClass javaClass : classes) {
            Optional<Component> from = componentOf(javaClass);
            if (!from.isPresent()) {
                continue;
            }
            for (Dependency dependency : javaClass.getDirectDependenciesFromSelf()) {
                componentOf(dependency.getTargetClass())
                    .filter(to -> to != from.get())
                    .ifPresent(to -> graph.get(from.get()).add(to));
            }
        }
        return graph;
    }

    /** Strongly connected components with more than one member (Tarjan's algorithm). */
    private List<Set<Component>> cycles() {
        Map<Component, Set<Component>> graph = componentGraph();
        Map<Component, Integer> index = new HashMap<>();
        Map<Component, Integer> lowLink = new HashMap<>();
        Deque<Component> stack = new ArrayDeque<>();
        Set<Component> onStack = new LinkedHashSet<>();
        List<Set<Component>> result = new ArrayList<>();
        int[] counter = {0};
        for (Component component : graph.keySet()) {
            if (!index.containsKey(component)) {
                strongConnect(component, graph, index, lowLink, stack, onStack, result, counter);
            }
        }
        return result;
    }

    private void strongConnect(Component v, Map<Component, Set<Component>> graph,
                               Map<Component, Integer> index, Map<Component, Integer> lowLink,
                               Deque<Component> stack, Set<Component> onStack,
                               List<Set<Component>> result, int[] counter) {
        index.put(v, counter[0]);
        lowLink.put(v, counter[0]);
        counter[0]++;
        stack.push(v);
        onStack.add(v);
        for (Component w : graph.get(v)) {
            if (!index.containsKey(w)) {
                strongConnect(w, graph, index, lowLink, stack, onStack, result, counter);
                lowLink.put(v, Math.min(lowLink.get(v), lowLink.get(w)));
            } else if (onStack.contains(w)) {
                lowLink.put(v, Math.min(lowLink.get(v), index.get(w)));
            }
        }
        if (lowLink.get(v).equals(index.get(v))) {
            Set<Component> scc = new LinkedHashSet<>();
            Component w;
            do {
                w = stack.pop();
                onStack.remove(w);
                scc.add(w);
            } while (w != v);
            if (scc.size() > 1) {
                result.add(scc);
            }
        }
    }

    private static Set<String> domainsOf(Set<Component> cycle) {
        return cycle.stream().map(c -> c.domain).collect(Collectors.toCollection(TreeSet::new));
    }

    private static String describe(Set<Component> cycle) {
        return cycle.stream().map(c -> c.name).collect(Collectors.joining(", ", "[", "]"));
    }

    private static String edgesWithin(Set<Component> cycle, Map<Component, Set<Component>> graph) {
        List<String> edges = new ArrayList<>();
        for (Component from : cycle) {
            for (Component to : graph.get(from)) {
                if (cycle.contains(to)) {
                    edges.add(from.name + " -> " + to.name);
                }
            }
        }
        return String.join("; ", edges);
    }

    private static void assertNoViolations(String title, List<String> violations) {
        if (!violations.isEmpty()) {
            fail(title + " (" + violations.size() + "):\n  " + String.join("\n  ", violations));
        }
    }
}
