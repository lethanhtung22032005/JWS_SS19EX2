package re.jwsss19bt2.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class SecureTokenService {

    //  FIX 1: lấy secret từ environment variable
    private static final String SECRET_KEY =
            System.getenv("JWT_SECRET_KEY");

    // fallback an toàn (tránh null crash demo)
    private static final String DEFAULT_SECRET =
            "ChangeThisToAProperLongSecretKeyAtLeast32Bytes!!";

    //  FIX 2: 15 phút thay vì 30 ngày
    private static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;

    private Key getSigningKey() {
        String key = (SECRET_KEY != null) ? SECRET_KEY : DEFAULT_SECRET;
        return Keys.hmacShaKeyFor(key.getBytes());
    }

    // tạo token
    public String generateAccessToken(String username) {

        Instant now = Instant.now();
        Instant expiry = now.plus(
                ACCESS_TOKEN_EXPIRATION_MINUTES,
                ChronoUnit.MINUTES
        );

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // validate token
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);

            return true;

        } catch (Exception e) {
            System.out.println(" Token invalid: " + e.getMessage());
            return false;
        }
    }



    public static class Main {

        public static void main(String[] args) throws Exception {

            SecureTokenService service = new SecureTokenService();

            // =========================
            // 1. TOKEN HỢP LỆ
            // =========================
            String validToken = service.generateAccessToken("userA");

            System.out.println("VALID TOKEN: " + validToken);
            System.out.println("CHECK VALID: " + service.validateToken(validToken));

            // =========================
            // 2. ATTACKER GIẢ MẠO TOKEN
            // =========================
            String fakeKey = "WrongSecretKeyThatDoesNotMatchSystemKey!!";

            Key attackerKey = Keys.hmacShaKeyFor(fakeKey.getBytes());

            String forgedToken = Jwts.builder()
                    .setSubject("admin")
                    .setIssuedAt(new Date())
                    .setExpiration(Date.from(
                            Instant.now().plus(15, ChronoUnit.MINUTES)
                    ))
                    .signWith(attackerKey, SignatureAlgorithm.HS256)
                    .compact();

            System.out.println("\n--- ATTACK TOKEN ---");
            System.out.println("FORGED TOKEN: " + forgedToken);

            //  phải bị reject
            System.out.println("VALIDATION ATTACK TOKEN: "
                    + service.validateToken(forgedToken));

            // =========================
            // 3. TEST EXPIRATION (DEMO)
            // =========================
            System.out.println("\n--- EXPIRATION TEST ---");
            System.out.println("Token mới tạo valid: "
                    + service.validateToken(validToken));

            System.out.println("Sleeping 2s...");
            Thread.sleep(2000);

            System.out.println("Still valid after 2s: "
                    + service.validateToken(validToken));

            System.out.println("\n=> Token sẽ hết hạn sau đúng 15 phút (business requirement)");
        }
    }
}
