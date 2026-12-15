package sysops.ticketing.assignment.assign_expert;

/** Outcome of an assignment attempt. */
public record AssignmentResult(boolean assigned, String expertId, String expertName) {

    public static AssignmentResult none() {
        return new AssignmentResult(false, null, null);
    }
}
