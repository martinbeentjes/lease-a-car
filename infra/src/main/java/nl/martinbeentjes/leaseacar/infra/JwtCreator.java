package nl.martinbeentjes.leaseacar.infra;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.Objects;

public class JwtCreator {
    public static void main(String[] args) throws Exception {
        // Load private key PEM (PKCS#8) into RSA PrivateKey.

        URI uri =
                Objects.requireNonNull(JwtCreator.class.getClassLoader().getResource("lac.pem")).toURI();
        String pkPem = Files.readString(Path.of(uri));

        // Remove PEM headers and decode base64
        String privateKeyPEM =
                pkPem
                        .replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(privateKeyPEM);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(keySpec);

        // Build JWT using jjwt
        Instant now = Instant.now();

        JwtBuilder tokenBuilder =
                Jwts.builder().issuer("https://idp.leaseacar.com").subject("user123").issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(60 * 60))) // 1 hour
                        .claim("email", "broker@leaseacar.com")
                        .claim("roles", Arrays.asList("ROLE_USER", "ROLE_BROKER")) // your roles claim
                        .signWith(privateKey);
        tokenBuilder.header().add("kid", "key-1");
        tokenBuilder.audience().add("my-backend-client-id");

        String token = tokenBuilder.signWith(privateKey).compact();

        System.out.println("JWT:\n" + token);
    }
}
