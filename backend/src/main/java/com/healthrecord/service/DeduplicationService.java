package com.healthrecord.service;

import com.healthrecord.model.HashIndex;
import com.healthrecord.repository.HashIndexRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.security.MessageDigest;
import java.util.Optional;

@Service
public class DeduplicationService {

    @Autowired
    private HashIndexRepository hashIndexRepository;

    public String calculateSHA256(InputStream inputStream) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[8192];
        int bytesRead;

        while ((bytesRead = inputStream.read(buffer)) != -1) {
            digest.update(buffer, 0, bytesRead);
        }

        byte[] hashBytes = digest.digest();
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public String calculateSHA256(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(data);
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    @Transactional
    public Optional<HashIndex> findDuplicate(String fileHash) {
        return hashIndexRepository.findByFileHash(fileHash);
    }

    @Transactional
    public HashIndex createHashIndex(String fileHash, Long fileSize, String storagePath) {
        HashIndex hashIndex = new HashIndex();
        hashIndex.setFileHash(fileHash);
        hashIndex.setFileSize(fileSize);
        hashIndex.setStoragePath(storagePath);
        hashIndex.setReferenceCount(1);
        return hashIndexRepository.save(hashIndex);
    }

    @Transactional
    public HashIndex incrementReferenceCount(HashIndex hashIndex) {
        hashIndex.setReferenceCount(hashIndex.getReferenceCount() + 1);
        return hashIndexRepository.save(hashIndex);
    }

    @Transactional
    public void decrementReferenceCount(HashIndex hashIndex) {
        if (hashIndex.getReferenceCount() > 1) {
            hashIndex.setReferenceCount(hashIndex.getReferenceCount() - 1);
            hashIndexRepository.save(hashIndex);
        } else {
            // If no more references, delete the file and hash index
            hashIndexRepository.delete(hashIndex);
        }
    }
}

