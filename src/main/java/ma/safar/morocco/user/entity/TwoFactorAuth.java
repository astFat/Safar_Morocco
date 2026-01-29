package ma.safar.morocco.user.entity;
import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "two_factor_auth")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TwoFactorAuth {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;
    
    private String secretKey;
    private String qrCodeUrl;
    private Boolean enabled;
    private Boolean confirmed;
    private Integer failedAttempts;
    private Boolean locked;
    private LocalDateTime lastUsedAt;
    private Long createdAt = System.currentTimeMillis();
}