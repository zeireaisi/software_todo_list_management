package todo.service;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public class Pbkdf2Hasher implements PasswordHasher {
    public String hash(String p) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return enc(salt) + ":" + enc(derive(p, salt));
    }
    public boolean matches(String p, String stored) {
        String[] s = stored.split(":");
        return MessageDigest.isEqual(derive(p, Base64.getDecoder().decode(s[0])), Base64.getDecoder().decode(s[1]));
    }
    private static String enc(byte[] b) { return Base64.getEncoder().encodeToString(b); }
    private static byte[] derive(String p, byte[] salt) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(p.toCharArray(), salt, 120_000, 256)).getEncoded();
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
}
