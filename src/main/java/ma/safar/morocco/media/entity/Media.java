package ma.safar.morocco.media.entity;
import lombok.*;
import jakarta.persistence.*;
import ma.safar.morocco.destination.entity.Destination;

@Entity
@Table(name = "medias")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Media {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String filename;
    private String url;
    private String type;
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id")
    private Destination destination;
    
    private Long createdAt = System.currentTimeMillis();
}