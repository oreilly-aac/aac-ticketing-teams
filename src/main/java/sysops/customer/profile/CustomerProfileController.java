// Reviewed by Agent Andy (agent-andy@sysops.com)
package sysops.customer.profile;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for listing, reading, and updating customer profiles. */
@RestController
@RequestMapping("/api/customers")
public class CustomerProfileController {

    private final CustomerProfileService service;

    public CustomerProfileController(CustomerProfileService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerView> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerView> get(@PathVariable String id) {
        return service.get(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable String id, @RequestBody UpdateCustomerRequest request) {
        return service.update(id, request) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
