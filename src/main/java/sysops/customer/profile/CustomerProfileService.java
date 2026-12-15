package sysops.customer.profile;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Reads customer lists and single profiles, and applies profile updates. */
@Service
public class CustomerProfileService {

    private final CustomerProfileRepository repository;

    public CustomerProfileService(CustomerProfileRepository repository) {
        this.repository = repository;
    }

    public List<CustomerView> list() {
        return repository.findAll();
    }

    public Optional<CustomerView> get(String id) {
        return repository.findById(id);
    }

    public boolean update(String id, UpdateCustomerRequest request) {
        return repository.update(id, request.name(), request.city(), request.state(), request.email()) > 0;
    }
}
