package com.duplicate.service;

import com.duplicate.model.UploadedFile;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@Service
public class DuplicateService {

    public Map<String, List<String>> findDuplicates(List<UploadedFile> files) {
        Map<String, List<String>> hashMap = new HashMap<>();

        try {
            for (UploadedFile file : files) {
                // Normalize content: trim, unify line endings
                String content = new String(file.getContent(), StandardCharsets.UTF_8)
                        .replace("\r\n", "\n")
                        .replace("\r", "\n")
                        .trim();

                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] hashBytes = digest.digest(content.getBytes(StandardCharsets.UTF_8));

                StringBuilder sb = new StringBuilder();
                for (byte b : hashBytes) {
                    sb.append(String.format("%02x", b));
                }
                String hash = sb.toString();

                hashMap.computeIfAbsent(hash, k -> new ArrayList<>()).add(file.getFileName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Only keep duplicates
        Map<String, List<String>> duplicates = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : hashMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                duplicates.put(entry.getKey(), entry.getValue());
            }
        }
        return duplicates;
    }
}
