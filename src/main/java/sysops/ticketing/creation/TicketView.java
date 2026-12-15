package sysops.ticketing.creation;

/** Read model of a ticket for listing. */
public record TicketView(
    String id,
    String customerId,
    String description,
    String city,
    String state,
    String status,
    String expertId) {
}
