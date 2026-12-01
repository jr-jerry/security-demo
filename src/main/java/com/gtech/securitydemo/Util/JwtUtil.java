package com.gtech.securitydemo.Util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

@Component
@Slf4j
public class JwtUtil {

    private String jwt_key ;
    private long access_token_exp;
    private String refresh_token_key ;
    private long refresh_token_exp;

    public JwtUtil(@Value("${JWT_KEY}") String jwt_key,@Value("${REFRESH_TOKEN_KEY}")String refresh_token_key,
                   @Value("${ACCESS_TOKEN_EXP}")long access_token_exp,@Value("${REFRESH_TOKEN_EXP}") long refresh_token_exp) {
        this.jwt_key=jwt_key;
        this.refresh_token_key=refresh_token_key;
        this.access_token_exp=access_token_exp;
        this.refresh_token_exp=refresh_token_exp;

    }

    public String generateToken(String username){
        return Jwts.builder()
                .setSubject(username)
                .addClaims(Map.of("ROLE","USER"))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + access_token_exp))
                .signWith(getKeyImpl())
                .compact();
    }
    //10 day --> 1000*60*60*24*10
    public String generateRefreshToken(String username){
        return Jwts.builder()
                .setSubject(username)
                .addClaims(Map.of("ROLE","USER"))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + refresh_token_exp))
                .signWith(getRefreshKeyImpl())
                .compact();
    }
    public Claims parseToken(String token){
        try{
            return Jwts.parserBuilder()
                    .setSigningKey(getKeyImpl())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }catch(Exception e){
            log.info("Something went wrong when parsing the token");
            throw e;
        }
    }
    public boolean validateToken(String token, UserDetails userDetails){
        try {
            Claims claims = parseToken(token);
            String username = claims.getSubject();
            return username.equals(userDetails.getUsername()) && !isExpired(token);
        }catch (Exception e){
            log.info("Something went wrong when validating the token");
            throw e;
        }
    }
    public boolean isExpired(String token){
        Claims claims=parseToken(token);
        return claims.getExpiration().before(new Date(System.currentTimeMillis()));
    }
    public String getUsername(String token){
        Claims claims=parseToken(token);
        return claims.getSubject();
    }
    public Key getRefreshKeyImpl(){
        byte[] keyBytes = Base64.getDecoder().decode(refresh_token_key);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    public Key getKeyImpl(){
        byte[] keyBytes=jwt_key.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
