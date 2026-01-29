package ma.safar.morocco.user.service;

import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.safar.morocco.user.entity.TwoFactorAuth;
import ma.safar.morocco.user.entity.Utilisateur;
import ma.safar.morocco.user.repository.TwoFactorAuthRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Base64;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TwoFactorAuthService {

    private final TwoFactorAuthRepository twoFactorAuthRepository;
    private final CodeVerifier codeVerifier = new DefaultCodeVerifier(
            new DefaultCodeGenerator(),
            new SystemTimeProvider()
    );

    
    public TwoFactorAuth generateSecretAndQrCode(Utilisateur utilisateur) throws QrGenerationException {
        
        String secret = new DefaultSecretGenerator().generate();

        
        QrData data = new QrData.Builder()
                .label(utilisateur.getEmail())
                .secret(secret)
                .issuer("Safar Morocco")
                .digits(6)
                .period(30)
                .build();

        
        String otpauthUri = data.getUri();
        log.info("OTP Auth URI: {}", otpauthUri);
        log.info("Secret: {}", secret);
        log.info("User: {}", utilisateur.getEmail());

        
        QrGenerator generator = new ZxingPngQrGenerator();
        byte[] imageData = generator.generate(data);
        
        String base64Png = Base64.getEncoder().encodeToString(imageData);
        String qrCodeUrl = "data:image/png;base64," + base64Png;

        
        Optional<TwoFactorAuth> existing = twoFactorAuthRepository.findByUtilisateur(utilisateur);
        TwoFactorAuth twoFA;

        if (existing.isPresent()) {
            twoFA = existing.get();
            twoFA.setSecretKey(secret);
            twoFA.setQrCodeUrl(qrCodeUrl);
            twoFA.setConfirmed(false);
            twoFA.setEnabled(false);
        } else {
            twoFA = TwoFactorAuth.builder()
                    .utilisateur(utilisateur)
                    .secretKey(secret)
                    .qrCodeUrl(qrCodeUrl)
                    .enabled(false)
                    .confirmed(false)
                    .failedAttempts(0)
                    .locked(false)
                    .build();
        }

        twoFactorAuthRepository.save(twoFA);
        log.info("Generated 2FA secret and QR code for user: {}", utilisateur.getEmail());

        return twoFA;
    }

    
    public boolean verifyCode(Utilisateur utilisateur, String code) {
        Optional<TwoFactorAuth> twoFA = twoFactorAuthRepository.findByUtilisateur(utilisateur);

        if (twoFA.isEmpty()) {
            log.warn("No 2FA configuration found for user: {}", utilisateur.getEmail());
            return false;
        }

        TwoFactorAuth twoFactorAuth = twoFA.get();

        
        if (twoFactorAuth.getLocked()) {
            log.warn("2FA account locked for user: {}", utilisateur.getEmail());
            return false;
        }

        
        boolean isValid = codeVerifier.isValidCode(twoFactorAuth.getSecretKey(), code);

        if (isValid) {
            
            twoFactorAuth.setFailedAttempts(0);
            twoFactorAuth.setLastUsedAt(java.time.LocalDateTime.now());
            twoFactorAuthRepository.save(twoFactorAuth);
            log.info("Valid 2FA code for user: {}", utilisateur.getEmail());
        } else {
            
            int newFailedAttempts = twoFactorAuth.getFailedAttempts() + 1;
            twoFactorAuth.setFailedAttempts(newFailedAttempts);

            
            if (newFailedAttempts >= 5) {
                twoFactorAuth.setLocked(true);
                log.warn("2FA account locked after 5 failed attempts for user: {}", utilisateur.getEmail());
            }

            twoFactorAuthRepository.save(twoFactorAuth);
            log.warn("Invalid 2FA code for user: {} (attempt {})", utilisateur.getEmail(), newFailedAttempts);
        }

        return isValid;
    }

    
    public void enableTwoFactorAuth(Utilisateur utilisateur, String code) throws Exception {
        if (!verifyCode(utilisateur, code)) {
            throw new Exception("Code 2FA invalide");
        }

        Optional<TwoFactorAuth> twoFA = twoFactorAuthRepository.findByUtilisateur(utilisateur);
        if (twoFA.isPresent()) {
            TwoFactorAuth twoFactorAuth = twoFA.get();
            twoFactorAuth.setEnabled(true);
            twoFactorAuth.setConfirmed(true);
            twoFactorAuthRepository.save(twoFactorAuth);
            log.info("2FA enabled for user: {}", utilisateur.getEmail());
        }
    }

    
    public void disableTwoFactorAuth(Utilisateur utilisateur) {
        Optional<TwoFactorAuth> twoFA = twoFactorAuthRepository.findByUtilisateur(utilisateur);
        if (twoFA.isPresent()) {
            TwoFactorAuth twoFactorAuth = twoFA.get();
            twoFactorAuth.setEnabled(false);
            twoFactorAuth.setConfirmed(false);
            twoFactorAuth.setFailedAttempts(0);
            twoFactorAuth.setLocked(false);
            twoFactorAuthRepository.save(twoFactorAuth);
            log.info("2FA disabled for user: {}", utilisateur.getEmail());
        }
    }

    
    public boolean isTwoFactorEnabled(Utilisateur utilisateur) {
        return twoFactorAuthRepository.findByUtilisateur(utilisateur)
                .map(TwoFactorAuth::getEnabled)
                .orElse(false);
    }

    
    public Optional<TwoFactorAuth> getTwoFactorAuth(Utilisateur utilisateur) {
        return twoFactorAuthRepository.findByUtilisateur(utilisateur);
    }
}
