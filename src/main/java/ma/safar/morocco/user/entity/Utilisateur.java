package ma.safar.morocco.user.entity;

import jakarta.persistence.*;
import lombok.*;
import ma.safar.morocco.security.entity.AuditLog;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "utilisateurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String motDePasseHache;

    @Column
    private String telephone;

    @Column(nullable = false)
    private String role;

    @Column(columnDefinition = "TEXT")
    private String photoUrl;

    @Column
    private String langue;

    @Column
    private Boolean deuxFacteurActive;

    @Column
    private Boolean actif;

    @Column
    private Boolean compteBloquer;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private String provider;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column
    private LocalDateTime dateModification;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TwoFactorAuth> twoFactorAuths = new ArrayList<>();

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AuditLog> auditLogs = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) dateCreation = LocalDateTime.now();
        if (role == null) role = "USER";
    }

    @PreUpdate
    public void preUpdate() {
        dateModification = LocalDateTime.now();
    }
}
