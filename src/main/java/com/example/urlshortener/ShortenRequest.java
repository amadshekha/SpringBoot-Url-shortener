package com.example.urlshortener;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ShortenRequest(
        @NotBlank(message = "URL is required")
        @Size(max = 2048, message = "URL is too long")
        @Pattern(regexp = "^https?://\\S+$", message = "URL must start with http:// or https://")
        String url,

        @Min(value = 1, message = "Expiration must be at least 1 day")
        @Max(value = 365, message = "Expiration can't be more than 365 days")
        Integer expiresInDays
) {
}
