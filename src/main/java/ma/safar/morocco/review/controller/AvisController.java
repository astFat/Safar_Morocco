package ma.safar.morocco.review.controller;
import ma.safar.morocco.review.entity.Avis;
import ma.safar.morocco.review.service.AvisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/avis")
@RequiredArgsConstructor
public class AvisController {
    private final AvisService avisService;
    
    @PostMapping
    public ResponseEntity<Avis> createAvis(@RequestBody Avis avis) {
        return ResponseEntity.ok(avisService.createAvis(avis));
    }
    
    @GetMapping
    public ResponseEntity<List<Avis>> getAllAvis() {
        return ResponseEntity.ok(avisService.getAllAvis());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Avis> getAvisById(@PathVariable Long id) {
        Avis avis = avisService.getAvisById(id);
        return avis != null ? ResponseEntity.ok(avis) : ResponseEntity.notFound().build();
    }
    
    @GetMapping("/destination/{destinationId}")
    public ResponseEntity<List<Avis>> getAvisByDestinationId(@PathVariable Long destinationId) {
        return ResponseEntity.ok(avisService.getAvisByDestinationId(destinationId));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Avis> updateAvis(@PathVariable Long id, @RequestBody Avis avis) {
        Avis updated = avisService.updateAvis(id, avis);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAvis(@PathVariable Long id) {
        avisService.deleteAvis(id);
        return ResponseEntity.noContent().build();
    }
}