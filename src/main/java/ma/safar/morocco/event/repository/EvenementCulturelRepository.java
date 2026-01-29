package ma.safar.morocco.event.repository;

import ma.safar.morocco.event.entity.EvenementCulturel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface EvenementCulturelRepository extends JpaRepository<EvenementCulturel, Long> {

    
    List<EvenementCulturel> findByDestinationId(Long destinationId);

    
    @Query("SELECT e FROM EvenementCulturel e WHERE e.dateDebut > CURRENT_TIMESTAMP ORDER BY e.dateDebut ASC")
    List<EvenementCulturel> findUpcomingEvents();

    
    @Query("SELECT e FROM EvenementCulturel e WHERE e.dateDebut <= CURRENT_TIMESTAMP AND e.dateFin >= CURRENT_TIMESTAMP ORDER BY e.dateDebut ASC")
    List<EvenementCulturel> findOngoingEvents();

    
    @Query("SELECT e FROM EvenementCulturel e WHERE e.dateFin < CURRENT_TIMESTAMP ORDER BY e.dateDebut DESC")
    List<EvenementCulturel> findPastEvents();

    
    List<EvenementCulturel> findByTypeEvenement(String typeEvenement);

    
    List<EvenementCulturel> findByLieu(String lieu);

    
    @Query("SELECT e FROM EvenementCulturel e WHERE e.dateDebut BETWEEN :dateDebut AND :dateFin ORDER BY e.dateDebut ASC")
    List<EvenementCulturel> findByDateRange(@Param("dateDebut") LocalDateTime dateDebut, @Param("dateFin") LocalDateTime dateFin);

    
    Long countByDestinationId(Long destinationId);

    
    Long countByTypeEvenement(String typeEvenement);

}
