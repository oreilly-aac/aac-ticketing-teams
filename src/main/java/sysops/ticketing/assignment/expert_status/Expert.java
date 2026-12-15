package sysops.ticketing.assignment.expert_status;

/** A field expert and current availability status ("available" or "assigned"). */
public record Expert(String id, String name, String city, String state, String email, String status) {
}
