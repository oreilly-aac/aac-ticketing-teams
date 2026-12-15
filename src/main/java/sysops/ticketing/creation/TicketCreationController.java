package sysops.ticketing.creation;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for creating and listing tickets. */
@RestController
@RequestMapping("/api/tickets")
public class TicketCreationController {

    private final TicketCreationService service;

    public TicketCreationController(TicketCreationService service) {
        this.service = service;
    }

    @PostMapping
    public Map<String, String> create(@RequestBody CreateTicketRequest request) {
        String id = service.create(request);
        return Map.of("id", id);
    }

    @GetMapping
    public List<TicketView> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketView> get(@PathVariable String id) {
        return service.get(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
