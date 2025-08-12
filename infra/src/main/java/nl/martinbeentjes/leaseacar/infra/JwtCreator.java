package nl.martinbeentjes.leaseacar.infra;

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

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

public class JwtCreator {
    public static void main(String[] args) throws Exception {
        // Load private key PEM (PKCS#8) into RSA PrivateKey.

        URI uri = Objects.requireNonNull(JwtCreator.class.getClassLoader().getResource("lac.pem")).toURI();
        String pkPem = Files.readString(Path.of(uri));
        
        // Remove PEM headers and decode base64
        String privateKeyPEM = pkPem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        
        byte[] decoded = Base64.getDecoder().decode(privateKeyPEM);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(keySpec);

        // Build JWT claims
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer("https://idp.leaseacar.com")  // iss
                .subject("user123")                      // sub
                .audience(Collections.singletonList("my-backend-client-id")) // aud
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(60 * 60))) // 1 hour
                .claim("email", "broker@leaseacar.com")
                .claim("roles", Arrays.asList("ROLE_USER","ROLE_BROKER")) // your roles claim
                .build();

        // Create RSA-signer with private key
        JWSSigner signer = new RSASSASigner(privateKey);

        // JWS header (include a kid if you want key rotation)
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID("key-1")
                .type(JOSEObjectType.JWT)
                .build();

        SignedJWT signedJWT = new SignedJWT(header, claims);
        signedJWT.sign(signer);

        String token = signedJWT.serialize();
        System.out.println("JWT:\n" + token);
    }
}
