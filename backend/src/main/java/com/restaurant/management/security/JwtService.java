package com.restaurant.management.security;

import tools.jackson.databind.ObjectMapper;
import com.restaurant.management.domain.Role;
import com.restaurant.management.domain.UserAccount;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	private final ObjectMapper objectMapper;
	private final byte[] secret;
	private final long ttlSeconds;

	public JwtService(
		ObjectMapper objectMapper,
		@Value("${app.jwt.secret:dev-only-change-me-please-use-32b}") String secret,
		@Value("${app.jwt.ttl-hours:12}") long ttlHours
	) {
		if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalStateException("JWT secret must be at least 32 bytes");
		}
		this.objectMapper = objectMapper;
		this.secret = secret.getBytes(StandardCharsets.UTF_8);
		this.ttlSeconds = ttlHours * 3600;
	}

	public String issue(UserAccount user) {
		try {
			long exp = Instant.now().getEpochSecond() + ttlSeconds;
			Claims claims = new Claims(user.getEmail(), user.getRole().name(), user.getName(), exp);
			String header = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
			String body = encode(objectMapper.writeValueAsBytes(claims));
			return header + "." + body + "." + sign(header + "." + body);
		} catch (Exception exception) {
			throw new IllegalStateException("Could not issue a token", exception);
		}
	}

	public Claims parse(String token) {
		String[] parts = token.split("\\.");
		if (parts.length != 3 || !MessageDigest.isEqual(sign(parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8))) {
			throw new IllegalArgumentException("Invalid token");
		}
		try {
			Claims claims = objectMapper.readValue(Base64.getUrlDecoder().decode(parts[1]), Claims.class);
			if (claims.exp() < Instant.now().getEpochSecond()) {
				throw new IllegalArgumentException("Expired token");
			}
			return claims;
		} catch (IllegalArgumentException exception) {
			throw exception;
		} catch (Exception exception) {
			throw new IllegalArgumentException("Invalid token");
		}
	}

	private String sign(String content) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret, "HmacSHA256"));
			return encode(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
		} catch (Exception exception) {
			throw new IllegalStateException("Could not sign a token", exception);
		}
	}

	private static String encode(byte[] value) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
	}

	public record Claims(String sub, String role, String name, long exp) {

		public Role roleValue() {
			return Role.valueOf(role);
		}
	}
}
