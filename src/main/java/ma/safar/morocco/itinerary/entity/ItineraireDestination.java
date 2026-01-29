package ma.safar.morocco.itinerary.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.safar.morocco.destination.entity.Destination;

@Entity
@Table(name = "itineraire_destination")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItineraireDestination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "itineraire_id", nullable = false)
    private Itineraire itineraire;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;
    
    @Column(name = "position_index")
    private Integer positionIndex;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
}
