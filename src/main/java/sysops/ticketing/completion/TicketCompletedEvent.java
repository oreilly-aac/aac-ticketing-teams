package sysops.ticketing.completion;

/**
 * Published when a ticket is completed. Other domains (for example the satisfaction survey) can react
 * to this without Ticket Completion depending on them.
 */
public record TicketCompletedEvent(String ticketId) {
}
