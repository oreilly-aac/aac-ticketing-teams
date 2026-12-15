package sysops.survey.invitation;

/** A survey invitation emailed to a customer after their ticket is completed. */
public record SurveyInvitation(String token, String ticketId, String customerEmail, String link, String sentAt) {
}
