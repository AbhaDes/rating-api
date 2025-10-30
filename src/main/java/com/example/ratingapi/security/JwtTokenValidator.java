package com.example.ratingapi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Collections;

@Component
public class JwtTokenValidator {

    private final PublicKey publicKey;

    public JwtTokenValidator(ResourceLoader resourceLoader) throws Exception {
        
        InputStream inputStream = resourceLoader.getResource("classpath:public.pem").getInputStream();
        
        String keyContent = new String(inputStream.readAllBytes())
        .replaceAll("-----BEGIN PUBLIC KEY-----","")
        .replaceAll("-----END PUBLIC KEY-----", "")
        .replaceAll("\\s", "");
        
        //
        byte[] decoded = Base64.getDecoder().decode(keyContent);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
        this.publicKey = KeyFactory.getInstance("RSA").generatePublic(keySpec);

    }

    public Authentication getAuthentication(String token) {
        Claims claims = Jwts.parserBuilder()
        .setSigningKey(publicKey)
        .build()
        .parseClaimsJws(token)
        .getBody();

        String userId = claims.getSubject();

        return new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
    }
}
