package sysops.ticketing.assignment.customer_notification;

/** A record of an email notification sent to a customer (email stub outbox entry). */
public record SentNotification(String to, String subject, String body, String sentAt) {
}
