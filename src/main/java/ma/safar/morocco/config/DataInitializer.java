package ma.safar.morocco.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.safar.morocco.user.entity.Utilisateur;
import ma.safar.morocco.user.repository.TwoFactorAuthRepository;
import ma.safar.morocco.user.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UtilisateurRepository utilisateurRepository;
    private final TwoFactorAuthRepository twoFactorAuthRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initializeData() {
        return args -> {
            log.info("Initializing default users...");

            
            createAdminUser();

            
            createDefaultUser();

            log.info("Data initialization completed successfully");
        };
    }

    private void createAdminUser() {
        String adminEmail = "admin@safar-morocco.com";

        
        var existingAdmin = utilisateurRepository.findByEmail(adminEmail);
        if (existingAdmin.isPresent()) {
            
            var twoFA = twoFactorAuthRepository.findByUtilisateur(existingAdmin.get());
            if (twoFA.isPresent()) {
                twoFactorAuthRepository.delete(twoFA.get());
                log.info("Deleted 2FA config for admin user: {}", adminEmail);
            }
            
            utilisateurRepository.delete(existingAdmin.get());
            log.info("Existing admin user deleted for recreation: {}", adminEmail);
        }

        Utilisateur admin = Utilisateur.builder()
                .nom("Administrator")
                .email(adminEmail)
                .motDePasseHache(passwordEncoder.encode("Admin@123456"))
                .role("ADMIN")
                .actif(true)
                .compteBloquer(false)
                .langue("fr")
                .telephone("+212612345678")
                .description("Compte administrateur systÃ¨me")
                .provider("LOCAL")
                .build();

        utilisateurRepository.save(admin);
        log.info("Admin user created successfully: {}", adminEmail);
    }

    private void createDefaultUser() {
        String userEmail = "user@safar-morocco.com";

        
        var existingUser = utilisateurRepository.findByEmail(userEmail);
        if (existingUser.isPresent()) {
            
            var twoFA = twoFactorAuthRepository.findByUtilisateur(existingUser.get());
            if (twoFA.isPresent()) {
                twoFactorAuthRepository.delete(twoFA.get());
                log.info("Deleted 2FA config for user: {}", userEmail);
            }
            
            utilisateurRepository.delete(existingUser.get());
            log.info("Existing default user deleted for recreation: {}", userEmail);
        }

        Utilisateur user = Utilisateur.builder()
                .nom("User Safar")
                .email(userEmail)
                .motDePasseHache(passwordEncoder.encode("User@123456"))
                .role("USER")
                .actif(true)
                .compteBloquer(false)
                .langue("fr")
                .telephone("+212687654321")
                .description("Compte utilisateur par dÃ©faut")
                .provider("LOCAL")
                .build();

        utilisateurRepository.save(user);
        log.info("Default user created successfully: {}", userEmail);
    }
}
