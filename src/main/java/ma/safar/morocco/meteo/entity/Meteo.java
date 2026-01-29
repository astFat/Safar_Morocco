package ma.safar.morocco.meteo.entity;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "meteos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Meteo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String region;
    private Double temperature;
    private String condition;
    private Long timestamp = System.currentTimeMillis();
}