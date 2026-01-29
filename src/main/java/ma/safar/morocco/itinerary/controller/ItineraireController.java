package ma.safar.morocco.itinerary.controller;

import lombok.RequiredArgsConstructor;
import ma.safar.morocco.itinerary.entity.Itineraire;
import ma.safar.morocco.itinerary.entity.ItineraireDestination;
import ma.safar.morocco.itinerary.service.ItineraireService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/itineraries")
@RequiredArgsConstructor
public class ItineraireController {

    private final ItineraireService itineraireService;

    @GetMapping
    public ResponseEntity<List<Itineraire>> getAllItineraries() {
        List<Itineraire> itineraries = itineraireService.findAll();
        return ResponseEntity.ok(itineraries);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Itineraire> getItineraryById(@PathVariable Long id) {
        return itineraireService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Itineraire>> getItinerariesByUserId(@PathVariable Long userId) {
        List<Itineraire> itineraries = itineraireService.findByUserId(userId);
        return ResponseEntity.ok(itineraries);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Itineraire> createItinerary(@RequestBody Itineraire itinerary) {
        Itineraire created = itineraireService.createItinerary(itinerary);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Itineraire> updateItinerary(
            @PathVariable Long id,
            @RequestBody Itineraire itinerary) {
        Itineraire updated = itineraireService.updateItinerary(id, itinerary);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteItinerary(@PathVariable Long id) {
        itineraireService.deleteItinerary(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/destinations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ItineraireDestination> addDestinationToItinerary(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Long destinationId = ((Number) body.get("destinationId")).longValue();
        Integer positionIndex = body.get("positionIndex") != null ?
                ((Number) body.get("positionIndex")).intValue() : null;

        ItineraireDestination destination = itineraireService.addDestinationToItinerary(id, destinationId, positionIndex);
        return ResponseEntity.status(HttpStatus.CREATED).body(destination);
    }

    @GetMapping("/{id}/destinations")
    public ResponseEntity<List<ItineraireDestination>> getItineraryDestinations(@PathVariable Long id) {
        List<ItineraireDestination> destinations = itineraireService.getItineraryDestinations(id);
        return ResponseEntity.ok(destinations);
    }

    @DeleteMapping("/{id}/destinations/{positionIndex}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> removeDestinationFromItinerary(
            @PathVariable Long id,
            @PathVariable Integer positionIndex) {
        itineraireService.removeDestinationFromItinerary(id, positionIndex);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Long> countItinerariesByUser(@PathVariable Long userId) {
        long count = itineraireService.countByUserId(userId);
        return ResponseEntity.ok(count);
    }
}
