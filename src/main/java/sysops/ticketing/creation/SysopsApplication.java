package sysops.ticketing.creation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point. A ticket's life begins at creation, so the composition root lives with the
 * Ticket Creation component. Component scanning is pinned to the whole {@code sysops} tree; this class
 * imports no other component, so it introduces no cross-component dependency.
 */
@SpringBootApplication(scanBasePackages = "sysops")
public class SysopsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SysopsApplication.class, args);
    }
}
