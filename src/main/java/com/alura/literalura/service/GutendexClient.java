package com.alura.literalura.service;

import com.alura.literalura.dto.GutendexResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@Service
public class GutendexClient {

    private final String BASE_URL = "https://gutendex.com/books/";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GutendexResponse searchBooksByTitle(String title) {
        try {
            String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8.toString());
            URI uri = URI.create(BASE_URL + "?search=" + encodedTitle);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), GutendexResponse.class);
            } else {
                throw new RuntimeException("Failed to fetch data from API. HTTP Status: " + response.statusCode());
            }

        } catch (Exception e) {
            throw new RuntimeException("Error communicating with Gutendex API", e);
        }
    }
}
