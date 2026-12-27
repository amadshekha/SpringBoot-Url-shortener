package com.example.urlshortener;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ShortUrlServiceTests {

	@Autowired
	private ShortUrlService service;

	@Autowired
	private ShortUrlRepository repository;

	@BeforeEach
	void clearDatabase() {
		repository.deleteAll();
	}

	@Test
	void shortenCreatesSixCharacterCode() {
		ShortUrl shortUrl = service.shorten("https://github.com", null);

		assertThat(shortUrl.getShortCode()).hasSize(6).matches("[a-zA-Z0-9]+");
		assertThat(shortUrl.getExpiresAt()).isAfter(LocalDateTime.now().plusDays(29));
	}

	@Test
	void sameUrlGetsDifferentCodes() {
		ShortUrl first = service.shorten("https://github.com", null);
		ShortUrl second = service.shorten("https://github.com", null);

		assertThat(first.getShortCode()).isNotEqualTo(second.getShortCode());
	}

	@Test
	void resolveIncreasesClickCount() {
		ShortUrl shortUrl = service.shorten("https://spring.io", 7);

		service.resolve(shortUrl.getShortCode());
		service.resolve(shortUrl.getShortCode());

		assertThat(service.getByCode(shortUrl.getShortCode()).getClickCount()).isEqualTo(2);
	}

	@Test
	void resolveUnknownCodeThrows() {
		assertThatThrownBy(() -> service.resolve("nope12"))
				.isInstanceOf(UrlNotFoundException.class);
	}

	@Test
	void resolveExpiredCodeThrows() {
		ShortUrl shortUrl = service.shorten("https://spring.io", 1);
		shortUrl.setExpiresAt(LocalDateTime.now().minusMinutes(1));
		repository.save(shortUrl);

		assertThatThrownBy(() -> service.resolve(shortUrl.getShortCode()))
				.isInstanceOf(UrlExpiredException.class);
	}

	@Test
	void removeExpiredDeletesOnlyOldLinks() {
		ShortUrl expired = service.shorten("https://old.com", 1);
		expired.setExpiresAt(LocalDateTime.now().minusDays(1));
		repository.save(expired);
		service.shorten("https://new.com", 1);

		assertThat(service.removeExpired()).isEqualTo(1);
		assertThat(repository.count()).isEqualTo(1);
	}
}
