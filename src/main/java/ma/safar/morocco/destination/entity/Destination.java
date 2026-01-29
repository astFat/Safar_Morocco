package ma.safar.morocco.destination.entity;

import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "destinations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String region;
    
    private Double latitude;
    
    private Double longitude;
    
    @Column(name = "created_at")
    private Long createdAt = System.currentTimeMillis();
}