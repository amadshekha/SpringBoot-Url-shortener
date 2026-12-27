package com.example.urlshortener;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ShortUrlService {
    private static final int MAX_ATTEMPTS = 10;

    private final ShortUrlRepository repository;
    private final ShortCodeGenerator generator;
    private final int codeLength;
    private final int defaultExpirationDays;

    public ShortUrlService(ShortUrlRepository repository,
                           ShortCodeGenerator generator,
                           @Value("${app.short-code-length}") int codeLength,
                           @Value("${app.default-expiration-days}") int defaultExpirationDays) {
        this.repository = repository;
        this.generator = generator;
        this.codeLength = codeLength;
        this.defaultExpirationDays = defaultExpirationDays;
    }

    public ShortUrl shorten(String originalUrl, Integer expiresInDays) {
        int days = expiresInDays != null ? expiresInDays : defaultExpirationDays;
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(days);
        return repository.save(new ShortUrl(originalUrl, generateUniqueCode(), expiresAt));
    }

    public ShortUrl getByCode(String shortCode) {
        return repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
    }

    @Transactional
    public String resolve(String shortCode) {
        ShortUrl shortUrl = getByCode(shortCode);
        if (shortUrl.isExpired()) {
            throw new UrlExpiredException(shortCode);
        }
        repository.incrementClickCount(shortUrl.getId());
        return shortUrl.getOriginalUrl();
    }

    @Transactional
    public void delete(String shortCode) {
        repository.delete(getByCode(shortCode));
    }

    @Transactional
    public int removeExpired() {
        return repository.deleteExpired(LocalDateTime.now());
    }

    private String generateUniqueCode() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            String code = generator.generate(codeLength);
            if (!repository.existsByShortCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Could not generate a unique short code");
    }
}
