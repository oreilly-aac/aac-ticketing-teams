package sysops.ticketing.assignment.expert_status;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for listing experts and updating an expert's status. */
@RestController
@RequestMapping("/api/experts")
public class ExpertStatusController {

    private final ExpertStatusService service;

    public ExpertStatusController(ExpertStatusService service) {
        this.service = service;
    }

    @GetMapping
    public List<Expert> list() {
        return service.list();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return service.updateStatus(id, status) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
