package io.dev.app.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.function.Function;

@Service
public class JwtService {

    private static final String SECRET_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJtYXJrY29kZSIsIm5hbWUiOiJNYXJjb3MgRGV2ZWxvcGVyIiwiYWRtaW4iOnRydWUsImlhdCI6MTY5MzcwMDAwMH0.3cJvWvZJZJZxgU7jXxZkZKx9vKZzZkZKZzZkZKx9vKZzZkZKZzZkZKx9vKZzZkZK";

    public String getToken(UserDetails user) {
        return getToken(new HashMap<String, Object>(), user);
    }

    public String getToken( HashMap<String, Object> extraClaims, UserDetails user) {
        System.out.println("user -> "+user.toString());
        System.out.println("extraClaims -> "+extraClaims.toString());
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(user.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+1000*60*24))
                .signWith(getKey(),SignatureAlgorithm.ES256)
                .compact();


    }

    private Key getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        System.out.println("keyBytes -> "+keyBytes);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = getUsernameFromToken(token);
        return ( username.equals(userDetails.getUsername()) && !isTokenExpired(token) );
    }

    public String getUsernameFromToken(String token) {
        return getClaim(token, Claims::getSubject);
    }

    private Claims getAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public <T> T getClaim(String token, Function<Claims,T> claimsResolver) {
        final Claims claims = getAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Date getExpiration(String token) {
        return getClaim(token, Claims::getExpiration);
    }

    private boolean isTokenExpired(String token) {
        return  getExpiration(token).before(new Date());
    }

}
