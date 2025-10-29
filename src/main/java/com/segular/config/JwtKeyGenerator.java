package com.segular.config;

import io.jsonwebtoken.io.Encoders;
import lombok.experimental.UtilityClass;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@UtilityClass
public class JwtKeyGenerator {

    public static String generateSecureKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
            keyGen.init(256); // 256 bits
            SecretKey secretKey = keyGen.generateKey();
            return Encoders.BASE64.encode(secretKey.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating JWT key", e);
        }
    }

    public static void main(String[] args) {
        String secretKey = generateSecureKey();
        System.out.println("Generated JWT Secret Key: " + secretKey);
        System.out.println("Key length: " + secretKey.length() + " characters");
    }
}