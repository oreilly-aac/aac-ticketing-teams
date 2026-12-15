package sysops.customer.profile;

/** Input for updating an existing customer profile. */
public record UpdateCustomerRequest(String name, String city, String state, String email) {
}
