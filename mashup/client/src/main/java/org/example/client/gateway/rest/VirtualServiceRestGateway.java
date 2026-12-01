package org.example.client.gateway.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.client.dto.MovieInformation;
import org.example.client.gateway.GatewayException;
import org.example.client.gateway.MovieInformationGateway;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class VirtualServiceRestGateway implements MovieInformationGateway {

    private final String baseUrl;
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public VirtualServiceRestGateway(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public MovieInformation findMovieInformation(String title) {
        // URLEncoder puts '+' for spaces, but a URL path needs %20
        String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8).replace("+", "%20");
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/movies/" + encodedTitle))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new GatewayException("Cannot reach VirtualMoviesInformationService at " + baseUrl, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GatewayException("Interrupted", e);
        }

        try {
            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), MovieInformation.class);
            }
            JsonNode problem = mapper.readTree(response.body());
            throw new GatewayException("HTTP " + response.statusCode() + ": " + problem.path("detail").asText("no detail"));
        } catch (IOException e) {
            throw new GatewayException("Unexpected response (HTTP " + response.statusCode() + ")", e);
        }
    }
}
