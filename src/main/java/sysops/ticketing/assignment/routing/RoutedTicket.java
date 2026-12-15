package sysops.ticketing.assignment.routing;

/** A record of a ticket "uploaded" (routed) to an expert's mobile device via the email stub. */
public record RoutedTicket(String to, String subject, String body, String routedAt) {
}
