package ma.safar.morocco.itinerary.repository;

import ma.safar.morocco.itinerary.entity.Itineraire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ItineraireRepository extends JpaRepository<Itineraire, Long> {
    List<Itineraire> findByProprietaireId(Long proprietaireId);
}
