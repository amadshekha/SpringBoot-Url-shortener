package com.example.urlshortener;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ShortUrlControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ShortUrlService service;

	@Autowired
	private ShortUrlRepository repository;

	@Test
	void shortenReturnsCreated() throws Exception {
		mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"url\": \"https://github.com\", \"expiresInDays\": 5}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.shortCode").exists())
				.andExpect(jsonPath("$.originalUrl").value("https://github.com"));
	}

	@Test
	void invalidUrlReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"url\": \"not a url\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").exists());
	}

	@Test
	void shortCodeRedirectsToOriginalUrl() throws Exception {
		ShortUrl shortUrl = service.shorten("https://spring.io", null);

		mockMvc.perform(get("/" + shortUrl.getShortCode()))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", "https://spring.io"));
	}

	@Test
	void unknownCodeReturnsNotFound() throws Exception {
		mockMvc.perform(get("/abc999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void expiredCodeReturnsGone() throws Exception {
		ShortUrl shortUrl = service.shorten("https://spring.io", 1);
		shortUrl.setExpiresAt(LocalDateTime.now().minusMinutes(1));
		repository.save(shortUrl);

		mockMvc.perform(get("/" + shortUrl.getShortCode()))
				.andExpect(status().isGone());
	}
}
