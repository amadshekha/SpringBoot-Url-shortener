package com.example.urlshortener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class ExpiredUrlCleanup {
    private static final Logger log = LoggerFactory.getLogger(ExpiredUrlCleanup.class);

    private final ShortUrlService service;

    public ExpiredUrlCleanup(ShortUrlService service) {
        this.service = service;
    }

    @Scheduled(fixedRate = 3600000)
    public void cleanup() {
        int removed = service.removeExpired();
        if (removed > 0) {
            log.info("Removed {} expired links", removed);
        }
    }
}
