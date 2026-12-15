package sysops.customer.registration;

import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoint for customer registration. */
@RestController
@RequestMapping("/api/customers")
public class CustomerRegistrationController {

    private final CustomerRegistrationService service;

    public CustomerRegistrationController(CustomerRegistrationService service) {
        this.service = service;
    }

    @PostMapping
    public Map<String, String> register(@RequestBody RegisterCustomerRequest request) {
        String id = service.register(request);
        return Map.of("id", id);
    }
}
