package com.example.urlshortener.service;

import com.example.urlshortener.dto.UrlRequest;
import com.example.urlshortener.dto.UrlResponse;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.repository.UrlMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.Optional;

@Service
public class UrlShortenerService {

    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SHORT_CODE_LENGTH = 6;
    private static final String BASE_URL = "http://localhost:8080/";

    @Autowired
    private UrlMappingRepository repository;

    public UrlResponse shortenUrl(UrlRequest request) {
        String originalUrl = request.getOriginalUrl();

        Optional<UrlMapping> existing = repository.findByOriginalUrl(originalUrl);
        if (existing.isPresent()) {
            UrlMapping mapping = existing.get();
            return new UrlResponse(mapping.getOriginalUrl(),
                    BASE_URL + mapping.getShortCode(),
                    mapping.getShortCode());
        }

        String shortCode = generateUniqueShortCode();
        UrlMapping mapping = new UrlMapping(originalUrl, shortCode);
        repository.save(mapping);

        return new UrlResponse(originalUrl, BASE_URL + shortCode, shortCode);
    }

    public String getOriginalUrl(String shortCode) {
        return repository.findByShortCode(shortCode)
                .map(UrlMapping::getOriginalUrl)
                .orElseThrow(() -> new RuntimeException("Short URL not found: " + shortCode));
    }

    private String generateUniqueShortCode() {
        SecureRandom random = new SecureRandom();
        String shortCode;
        do {
            StringBuilder sb = new StringBuilder(SHORT_CODE_LENGTH);
            for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
                sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
            }
            shortCode = sb.toString();
        } while (repository.findByShortCode(shortCode).isPresent());
        return shortCode;
    }
}