package sysops.customer.profile;

/** Read model of a customer profile. */
public record CustomerView(String id, String name, String city, String state, String email) {
}
