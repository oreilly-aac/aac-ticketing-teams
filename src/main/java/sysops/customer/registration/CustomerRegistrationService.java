package sysops.customer.registration;

import java.util.UUID;
import org.springframework.stereotype.Service;

/** Registers new customers. Generates a short customer id and stores the record. */
@Service
public class CustomerRegistrationService {

    private final CustomerRegistrationRepository repository;

    public CustomerRegistrationService(CustomerRegistrationRepository repository) {
        this.repository = repository;
    }

    public String register(RegisterCustomerRequest request) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        repository.insert(id, request.name(), request.city(), request.state(), request.email());
        return id;
    }
}
