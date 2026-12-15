package sysops.ticketing.ticket_queue;

/**
 * Work-queue message carrying the customer's location and contact details from Ticket Creation.
 * Owned by the Ticket Queue component; Ticket Creation builds one to place work on the queue.
 */
public record EnqueueRequest(
    String ticketId,
    String customerName,
    String customerEmail,
    String city,
    String state,
    String description) {
}
