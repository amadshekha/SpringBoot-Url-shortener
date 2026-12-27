package com.example.urlshortener;

public class UrlExpiredException extends RuntimeException {
    public UrlExpiredException(String shortCode) {
        super("This link has expired: " + shortCode);
    }
}
