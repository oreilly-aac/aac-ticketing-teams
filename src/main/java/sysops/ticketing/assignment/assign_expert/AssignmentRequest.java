package sysops.ticketing.assignment.assign_expert;

/**
 * The message the Assignment subdomain works from. It carries the customer's location and contact
 * details captured upstream, so Assignment never reaches into the Customer domain's data directly.
 * Owned by the Assignment component; the Ticket Queue builds one to hand work into Assignment.
 */
public record AssignmentRequest(
    String ticketId,
    String customerName,
    String customerEmail,
    String city,
    String state,
    String description) {
}
