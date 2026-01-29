package ma.safar.morocco.itinerary.service;

import lombok.RequiredArgsConstructor;
import ma.safar.morocco.destination.entity.Destination;
import ma.safar.morocco.destination.repository.DestinationRepository;
import ma.safar.morocco.itinerary.entity.Itineraire;
import ma.safar.morocco.itinerary.entity.ItineraireDestination;
import ma.safar.morocco.itinerary.repository.ItineraireRepository;
import ma.safar.morocco.user.entity.Utilisateur;
import ma.safar.morocco.user.repository.UtilisateurRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ItineraireService {

    private final ItineraireRepository itineraireRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final DestinationRepository destinationRepository;

    public Itineraire createItinerary(Itineraire itinerary) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        itinerary.setProprietaire(user);
        return itineraireRepository.save(itinerary);
    }

    public Optional<Itineraire> findById(Long id) {
        return itineraireRepository.findById(id);
    }

    public List<Itineraire> findAll() {
        return itineraireRepository.findAll();
    }

    public List<Itineraire> findByUserId(Long userId) {
        return itineraireRepository.findByProprietaireId(userId);
    }

    public Itineraire updateItinerary(Long id, Itineraire updatedItinerary) {
        Itineraire itinerary = itineraireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Itinerary not found"));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur currentUser = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!itinerary.getProprietaire().getId().equals(currentUser.getId()) &&
            !currentUser.getRole().equals("ADMIN")) {
            throw new RuntimeException("You don't have permission to modify this itinerary");
        }

        if (updatedItinerary.getNom() != null) {
            itinerary.setNom(updatedItinerary.getNom());
        }
        if (updatedItinerary.getDureeEstimee() != null) {
            itinerary.setDureeEstimee(updatedItinerary.getDureeEstimee());
        }

        return itineraireRepository.save(itinerary);
    }

    public ItineraireDestination addDestinationToItinerary(Long itineraryId, Long destinationId, Integer positionIndex) {
        Itineraire itinerary = itineraireRepository.findById(itineraryId)
                .orElseThrow(() -> new RuntimeException("Itinerary not found"));

        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new RuntimeException("Destination not found"));

        ItineraireDestination itineraryDestination = ItineraireDestination.builder()
                .itineraire(itinerary)
                .destination(destination)
                .positionIndex(positionIndex != null ? positionIndex : itinerary.getDestinations().size() + 1)
                .build();

        itinerary.getDestinations().add(itineraryDestination);
        itineraireRepository.save(itinerary);

        return itineraryDestination;
    }

    public List<ItineraireDestination> getItineraryDestinations(Long itineraryId) {
        Itineraire itinerary = itineraireRepository.findById(itineraryId)
                .orElseThrow(() -> new RuntimeException("Itinerary not found"));
        return itinerary.getDestinations();
    }

    public void removeDestinationFromItinerary(Long itineraryId, Integer positionIndex) {
        Itineraire itinerary = itineraireRepository.findById(itineraryId)
                .orElseThrow(() -> new RuntimeException("Itinerary not found"));

        itinerary.getDestinations().removeIf(d -> d.getPositionIndex().equals(positionIndex));
        itineraireRepository.save(itinerary);
    }

    public void deleteItinerary(Long id) {
        Itineraire itinerary = itineraireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Itinerary not found"));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur currentUser = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!itinerary.getProprietaire().getId().equals(currentUser.getId()) &&
            !currentUser.getRole().equals("ADMIN")) {
            throw new RuntimeException("You don't have permission to delete this itinerary");
        }

        itineraireRepository.deleteById(id);
    }

    public long countByUserId(Long userId) {
        return itineraireRepository.findByProprietaireId(userId).size();    }
}