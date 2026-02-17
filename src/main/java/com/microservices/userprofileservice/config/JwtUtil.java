package com.microservices.userprofileservice.config;

import com.microservices.userprofileservice.repo.UserProfileRepo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final UserProfileRepo userRepo;
    private final String secretKey = "d43a7fb19ce5026da811c34f9b7e5a2df093b6c147e82a109f55a2d36e44b70c";
    private Key key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    public JwtUtil(UserProfileRepo userRepo) {
        this.userRepo = userRepo;
    }

    public String getUsername(String token){
        return getClaims(token).getSubject();
    }

    public boolean validateJwt(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
