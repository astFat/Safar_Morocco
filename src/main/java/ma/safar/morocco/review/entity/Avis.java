package ma.safar.morocco.review.entity;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "avis")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Avis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "destination_id")
    private Long destinationId;
    
    private Integer note;
    
    @Column(columnDefinition = "TEXT")
    private String commentaire;
    
    @Column(name = "created_at")
    private Long createdAt = System.currentTimeMillis();
    
    @Column(name = "updated_at")
    private Long updatedAt;
}