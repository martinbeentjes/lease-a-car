package nl.martinbeentjes.leaseacar.infra;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.Objects;

public class JwtCreator {
  enum Role {
    BROKER("b"),
    LEASE_AGENT("la");

    private final String lowercaseName;

    private final String shortValue;

    Role(String shortValue) {
      this.shortValue = shortValue;
      this.lowercaseName = name().toLowerCase();
    }

    public String getShortValue() {
      return shortValue;
    }

    public String getLowercaseName() {
      return lowercaseName;
    }
  }

  public static void main(String[] args) throws Exception {
    if (args.length != 1 || (!args[0].equals("b") && !args[0].equals("la"))) {
      System.out.println("Usage: java JwtCreator <role>");
      System.out.println("  role: b (broker) or la (lease_agent)");
      System.exit(1);
    }

    Role role =
        Arrays.stream(Role.values())
            .filter(
                r ->
                    r.getShortValue().equals(args[0])
                        || Objects.equals(r.lowercaseName, args[0].toLowerCase()))
            .findFirst()
            .orElseThrow();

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
        Jwts.builder()
            .issuer("https://idp.leaseacar.com")
            .subject("user123")
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(60 * 60))) // 1 hour
            .claim("email", role == Role.BROKER ? "broker@leaseacar.com" : "agent@leaseacar.com")
            .claim(
                "roles",
                Arrays.asList(
                    "ROLE_USER", role == Role.BROKER ? "ROLE_BROKER" : "ROLE_LEASE_AGENT"))
            .signWith(privateKey);
    tokenBuilder.header().add("kid", "key-1");
    tokenBuilder.audience().add("my-backend-client-id");

    String token = tokenBuilder.signWith(privateKey).compact();

    System.out.println("JWT:\n" + token);
  }
}
