package bookvault.app.service;

import bookvault.app.util.Json;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class TokenService {
    private final byte[] key = new SecureRandom().generateSeed(32);
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private String encode(byte[] bytes) { return ENCODER.encodeToString(bytes); }
    private String encode(String text) { return encode(text.getBytes(StandardCharsets.UTF_8)); }

    private byte[] sign(String message) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key,"HmacSHA256"));
            return mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }

    public String issue(String userId) {
        String header = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = encode(Json.write(Map.of("sub",userId,"exp",Instant.now().getEpochSecond()+3600)));
        String message = header + "." + payload;
        return message + "." + encode(sign(message));
    }

    public Optional<String> verify(String token) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3) return Optional.empty();
            String message = parts[0] + "." + parts[1];
            if (!MessageDigest.isEqual(sign(message), DECODER.decode(parts[2]))) return Optional.empty();
            Map<String,Object> claims = Json.object(Json.parse(new String(DECODER.decode(parts[1]),StandardCharsets.UTF_8)));
            if (((Number)claims.get("exp")).longValue() <= Instant.now().getEpochSecond()) return Optional.empty();
            return Optional.of(Json.string(claims,"sub"));
        } catch (RuntimeException e) { return Optional.empty(); }
    }
}
