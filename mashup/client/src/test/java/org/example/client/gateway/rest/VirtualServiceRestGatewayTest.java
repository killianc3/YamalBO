package org.example.client.gateway.rest;

import com.sun.net.httpserver.HttpServer;
import org.example.client.dto.MovieInformation;
import org.example.client.gateway.GatewayException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VirtualServiceRestGatewayTest {

    private HttpServer server;
    private VirtualServiceRestGateway gateway;

    @BeforeEach
    void startStub() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/movies/", exchange -> {
            String rawPath = exchange.getRequestURI().getRawPath();
            boolean known = rawPath.equals("/movies/The%20Matrix");
            String body = known
                    ? "{\"title\":\"The Matrix\",\"year\":1999,\"visualisationDate\":\"2024-03-12\",\"points\":9,"
                    + "\"genre\":[\"Action\"],\"posterPath\":\"https://img/p.jpg\",\"extra\":true,"
                    + "\"characters\":[{\"characterName\":\"Neo\",\"actorName\":\"Keanu Reeves\"}]}"
                    : "{\"status\":404,\"detail\":\"Walter has not seen the movie\"}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(known ? 200 : 404, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        gateway = new VirtualServiceRestGateway("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopStub() {
        server.stop(0);
    }

    @Test
    void parsesResponse_andEncodesSpacesInPath() {
        MovieInformation movie = gateway.findMovieInformation("The Matrix");

        assertEquals("The Matrix", movie.title());
        assertEquals(9, movie.points());
        assertEquals("Neo", movie.characters().get(0).characterName());
    }

    @Test
    void notFound_throwsWithServerDetail() {
        GatewayException e = assertThrows(GatewayException.class, () -> gateway.findMovieInformation("Unknown"));
        assertTrue(e.getMessage().contains("404"));
        assertTrue(e.getMessage().contains("Walter has not seen the movie"));
    }

    @Test
    void serviceDown_throwsReadableError() {
        VirtualServiceRestGateway down = new VirtualServiceRestGateway("http://localhost:1");
        GatewayException e = assertThrows(GatewayException.class, () -> down.findMovieInformation("The Matrix"));
        assertTrue(e.getMessage().startsWith("Cannot reach"));
    }
}
