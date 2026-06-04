package demo.ss18_1.security.jwt;

import demo.ss18_1.entity.User;
import demo.ss18_1.exception.CustomException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtProvider {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration}")
    private int expiration;

    public String generateToken(User user) {
        SecretKey secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        return Jwts.builder().setSubject(user.getUsername()).claim("role", user.getRole().getName())
            .setExpiration(new Date(new Date().getTime() + expiration)).setIssuedAt(new Date()).signWith(secretKey)
            .compact();
    }

    public boolean validateToken(String token) {
        try {
            SecretKey secretKey = Keys.hmacShaKeyFor(secret.getBytes());
            return Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody()
                .getExpiration().after(new Date());
        } catch (ExpiredJwtException e) {
            throw new CustomException("Token expired");
        } catch (SignatureException e) {
            throw new CustomException("Invalid token signature");
        } catch (MalformedJwtException e) {
            throw new CustomException("Malformed token");
        } catch (Exception e) {
            throw new CustomException("Invalid token: " + e.getMessage());
        }
    }

    public String getUsernameFromToken(String token) {
        SecretKey secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        Claims claims = Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody();
        return claims.getSubject();
    }
}
