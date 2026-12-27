# URL Shortener

A backend project built with Spring Boot that turns long URLs into short links.

## What it can do
- Create a short link from a long URL
- Redirect to the original URL when the short link is opened
- Make sure every short code is unique
- Expire links after a set number of days
- Show an error for invalid or expired links
- Count how many times a link was opened
- Delete links

## Running it
```bash
./mvnw spring-boot:run
```
Then open `http://localhost:8080`.
