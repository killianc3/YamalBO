package org.example.virtual.controller;

import org.example.virtual.dto.VirtualServiceMovieDTO;
import org.example.virtual.service.VirtualMoviesInformationService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

// needs the real Tomcat, MockMvc does not check the encoded slash
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SlashInTitleTest {

    @LocalServerPort
    private int port;

    @MockitoBean
    private VirtualMoviesInformationService service;

    @Test
    void encodedSlash_isPartOfTheTitle() throws Exception {
        when(service.findMovieInformation("Face/Off")).thenReturn(new VirtualServiceMovieDTO(
                "Face/Off", 1997, "2024-03-12", 8, List.of("Action"), null, List.of()));

        HttpRequest request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/movies/Face%2FOff")).build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
    }
}
