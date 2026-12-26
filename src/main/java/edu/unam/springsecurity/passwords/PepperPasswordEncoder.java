package edu.unam.springsecurity.passwords;

import org.springframework.security.crypto.password.PasswordEncoder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

/**
 * Un secreto extra que no vive en la base. Quien se lleve solo la tabla no puede ni empezar a probar.
 * Primero HMAC-SHA256 con el pepper y después el encoder lento de siempre.
 */
public class PepperPasswordEncoder implements PasswordEncoder {
    private final PasswordEncoder real;
    private final SecretKeySpec pepper;

    /** @param pepper llega de una variable de entorno o de un almacén de secretos, nunca de la base */
    public PepperPasswordEncoder(PasswordEncoder real, String pepper) {
        this.real = real;
        this.pepper = new SecretKeySpec(pepper.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Override
    public String encode(CharSequence escrita) {
        return real.encode(conPepper(escrita));
    }

    @Override
    public boolean matches(CharSequence escrita, String hash) {
        return real.matches(conPepper(escrita), hash);
    }

    @Override
    public boolean upgradeEncoding(String hash) {
        return real.upgradeEncoding(hash);
    }

    /** Mide siempre 44 caracteres: cabe en los 72 bytes que lee bcrypt. */
    private String conPepper(CharSequence escrita) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(pepper);
            return Base64.getEncoder().encodeToString(mac.doFinal(escrita.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
