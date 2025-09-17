package com.kpi360.util;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import javax.crypto.SecretKey;
import java.util.Base64;

public class JwtKeyGenerator {
    public static void main(String[] args) {
        // Generate a secure key for HS256
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        // Encode the key to Base64 for use
        String base64Key = Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.println("New HS256 Key: " + base64Key);
    }
}