package nl.martinbeentjes.leaseacar.infra.security;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// @Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
  private static final String AUTHORIZATION_HEADER = "Authorization";
  private static final String BEARER_PREFIX = "Bearer ";

  private RSAPublicKey publicKey;

  @PostConstruct
  void initPublicKey() {
    try {
      this.publicKey = loadPublicKey();
      logger.info("JWT public key loaded successfully for verification");
    } catch (Exception e) {
      this.publicKey = null;
      logger.warn(
          "JWT public key could not be loaded; requests will not be authenticated by this filter",
          e);
    }
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    logger.info("Processing JWT authentication");

    // Skip JWT processing if there's already an authenticated user (e.g., from @WithMockUser)
    if (SecurityContextHolder.getContext().getAuthentication() != null && 
        SecurityContextHolder.getContext().getAuthentication().isAuthenticated()) {
      logger.info("User already authenticated, skipping JWT processing");
      filterChain.doFilter(request, response);
      return;
    }

    // Skip JWT processing if public key is not available
    if (publicKey == null) {
      filterChain.doFilter(request, response);
      logger.error("JWT public key not available; skipping JWT processing");
      return;
    }

    try {
      String jwt = extractJwtFromRequest(request);

      logger.info("Extracted JWT: {}", jwt);

      if (StringUtils.hasText(jwt)) {
        Claims claims = validateAndParseJwt(jwt);
        if (claims != null) {
          setupAuthentication(claims);
        }
      }
    } catch (Exception e) {
      logger.error("Error while processing JWT authentication", e);
    }

    filterChain.doFilter(request, response);
  }

  private String extractJwtFromRequest(HttpServletRequest request) {
    String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
    if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
      return bearerToken.substring(BEARER_PREFIX.length());
    }
    return null;
  }

  private Claims validateAndParseJwt(String jwt) {
    try {
      Jws<Claims> jwsClaims = Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(jwt);

      Claims claims = jwsClaims.getPayload();

      // Check if token is not expired - jjwt automatically validates expiration
      // but we can add explicit check for logging
      if (claims.getExpiration() != null && claims.getExpiration().before(new java.util.Date())) {
        logger.warn("JWT token expired");
        return null;
      }

      return claims;
    } catch (Exception e) {
      logger.error("Error while parsing JWT", e);
      return null;
    }
  }

  private void setupAuthentication(Claims claims) {
    try {
      String subject = claims.getSubject();
      @SuppressWarnings("unchecked")
      List<String> roles = (List<String>) claims.get("roles");

      if (roles == null) {
        roles = List.of();
      }

      List<SimpleGrantedAuthority> authorities =
          roles.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());

      UsernamePasswordAuthenticationToken authentication =
          new UsernamePasswordAuthenticationToken(subject, null, authorities);

      SecurityContextHolder.getContext().setAuthentication(authentication);

    } catch (Exception e) {
      logger.error("Error while setting up authentication", e);
    }
  }

  private RSAPublicKey loadPublicKey() throws Exception {
    URI uri =
        Objects.requireNonNull(getClass().getClassLoader().getResource("lac.pub.pem")).toURI();
    String publicKeyPem = Files.readString(Path.of(uri));

    // Remove PEM headers and decode base64
    String keyContent =
        publicKeyPem
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replaceAll("\\s", "");

    byte[] decoded = Base64.getDecoder().decode(keyContent);
    X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
    KeyFactory keyFactory = KeyFactory.getInstance("RSA");
    return (RSAPublicKey) keyFactory.generatePublic(keySpec);
  }
}
