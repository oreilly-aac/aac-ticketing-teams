package sysops.ticketing.creation;

/**
 * Input for creating a ticket. The customer's location and contact details accompany the request so
 * they can travel on the queue message; Ticket Creation therefore never reads the Customer domain.
 */
public record CreateTicketRequest(
    String customerId,
    String description,
    String customerName,
    String customerEmail,
    String city,
    String state) {
}
