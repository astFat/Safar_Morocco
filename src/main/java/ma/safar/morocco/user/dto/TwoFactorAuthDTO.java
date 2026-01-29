package ma.safar.morocco.user.dto;

import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TwoFactorAuthDTO {

    private Long id;
    private String secretKey;
    private String qrCodeUrl;
    private Boolean enabled;
    private Boolean confirmed;
    private Integer failedAttempts;
    private Boolean locked;
}


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TwoFactorVerifyDTO {
    private String code;
}


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TwoFactorSetupDTO {
    private String qrCodeUrl;
    private String secretKey;
    private String message;
}
