package com.healthrecord.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class EncryptionService {

    @Value("${file.storage.encryption.algorithm}")
    private String algorithm;

    @Value("${file.storage.encryption.key-size}")
    private int keySize;

    private static final String TRANSFORMATION = "AES";

    public SecretKey generateKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(algorithm);
        keyGenerator.init(keySize, new SecureRandom());
        return keyGenerator.generateKey();
    }

    public String encryptFile(String inputFilePath, String outputFilePath) throws Exception {
        SecretKey secretKey = generateKey();
        
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);

        try (FileInputStream inputStream = new FileInputStream(inputFilePath);
             FileOutputStream outputStream = new FileOutputStream(outputFilePath)) {
            
            byte[] inputBytes = inputStream.readAllBytes();
            byte[] encryptedBytes = cipher.doFinal(inputBytes);
            outputStream.write(encryptedBytes);
        }

        // Store the key as Base64 string (in production, use a key management system)
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    public void decryptFile(String encryptedFilePath, String outputFilePath, String encodedKey) throws Exception {
        byte[] decodedKey = Base64.getDecoder().decode(encodedKey);
        SecretKey secretKey = new SecretKeySpec(decodedKey, algorithm);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);

        try (FileInputStream inputStream = new FileInputStream(encryptedFilePath);
             FileOutputStream outputStream = new FileOutputStream(outputFilePath)) {
            
            byte[] encryptedBytes = inputStream.readAllBytes();
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            outputStream.write(decryptedBytes);
        }
    }

    public byte[] encryptBytes(byte[] data, SecretKey secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return cipher.doFinal(data);
    }

    public byte[] decryptBytes(byte[] encryptedData, SecretKey secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        return cipher.doFinal(encryptedData);
    }
}

