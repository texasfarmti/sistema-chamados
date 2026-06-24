package com.bitrx.sistemachamados.service;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.code.CodeVerifier;
import org.springframework.stereotype.Service;
import java.util.Base64;

@Service
public class TwoFactorService {

    public String gerarSecret() {
        return new DefaultSecretGenerator().generate();
    }

    public boolean validarCodigo(String secret, String codigo) {

        if (secret == null || codigo == null) {
            return false;
        }

        codigo = codigo.replaceAll("\\s+", "");

        DefaultCodeVerifier verifier = new DefaultCodeVerifier(
                new DefaultCodeGenerator(),
                new SystemTimeProvider()
        );

        verifier.setAllowedTimePeriodDiscrepancy(1);

        return verifier.isValidCode(secret, codigo);
    }

    public String gerarQrCode(String username, String secret) {
        try {
            QrData data = new QrData.Builder()
                    .label(username)
                    .secret(secret)
                    .issuer("TexasFarm")
                    .algorithm(HashingAlgorithm.SHA1)
                    .digits(6)
                    .period(30)
                    .build();

            ZxingPngQrGenerator generator = new ZxingPngQrGenerator();
            byte[] image = generator.generate(data);

            return Base64.getEncoder().encodeToString(image);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar QR Code", e);
        }
    }
}