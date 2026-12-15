package sysops.customer.registration;

/** Input for registering a new customer. */
public record RegisterCustomerRequest(String name, String city, String state, String email) {
}
