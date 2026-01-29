package ma.safar.morocco.util;

import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import lombok.extern.slf4j.Slf4j;


@Slf4j
public class QrCodeDiagnostic {

    public static void main(String[] args) {
        try {
            log.info("=== QR Code 2FA Diagnostic ===");
            
            
            String secret = new DefaultSecretGenerator().generate();
            log.info("Secret généré: {}", secret);
            log.info("Secret length: {}", secret.length());
            
            
            boolean isBase32 = secret.matches("[A-Z2-7]+");
            log.info("Secret est Base32: {}", isBase32);
            
            
            QrData data = new QrData.Builder()
                    .label("test@safar-morocco.com")
                    .secret(secret)
                    .issuer("Safar Morocco")
                    .digits(6)
                    .period(30)
                    .build();
            
            String otpauthUri = data.getUri();
            log.info("\n=== OTP Auth URI ===");
            log.info("Full URI: {}", otpauthUri);
            
            
            validateUri(otpauthUri);
            
        } catch (Exception e) {
            log.error("Erreur diagnostic", e);
        }
    }
    
    private static void validateUri(String uri) {
        log.info("\n=== Validation URI ===");
        
        boolean startsCorrectly = uri.startsWith("otpauth:");
        log.info("✓ Commence par otpauth: {}", startsCorrectly);
        
        boolean hasSecret = uri.contains("secret=");
        log.info("✓ Contient 'secret=': {}", hasSecret);
        
        
        boolean hasIssuer = uri.contains("issuer=");
        log.info("✓ Contient 'issuer=': {}", hasIssuer);
        
        
        boolean hasDigits = uri.contains("digits=6");
        log.info("✓ Contient 'digits=6': {}", hasDigits);
        
        
        boolean noSpaces = !uri.contains(" ");
        log.info("✓ Pas d'espaces: {}", noSpaces);
        
        
        int secretStart = uri.indexOf("secret=") + 7;
        int secretEnd = uri.indexOf("&", secretStart);
        if (secretEnd == -1) {
            secretEnd = uri.length();
        }
        String extractedSecret = uri.substring(secretStart, secretEnd);
        log.info("\nSecret extrait de l'URI: {}", extractedSecret);
        log.info("Secret est Base32: {}", extractedSecret.matches("[A-Z2-7]+"));
    }
}
