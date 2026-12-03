package org.example.client.command;

import org.example.client.dto.CharacterInformation;
import org.example.client.dto.MovieInformation;
import org.example.client.gateway.GatewayException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FindMovieInformationCommandTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private String run(FindMovieInformationCommand command, String input) {
        command.execute(new Scanner(input), new PrintStream(output, true));
        return output.toString();
    }

    @Test
    void printsCombinedInformation() {
        MovieInformation matrix = new MovieInformation("The Matrix", 1999, "2024-03-12", 9,
                List.of("Action", "Science Fiction"), "https://img/p.jpg",
                List.of(new CharacterInformation("Neo", "https://img/k.jpg", "Keanu Reeves",
                        "1964-09-02", null, "Beirut, Lebanon")));

        String out = run(new FindMovieInformationCommand(title -> matrix), "The Matrix\n");

        assertTrue(out.contains("The Matrix (1999)"));
        assertTrue(out.contains("Action, Science Fiction"));
        assertTrue(out.contains("points: 9/10"));
        assertTrue(out.contains("Neo played by Keanu Reeves (born 1964-09-02 in Beirut, Lebanon)"));
    }

    @Test
    void gatewayError_isPrinted() {
        String out = run(new FindMovieInformationCommand(title -> {
            throw new GatewayException("HTTP 404: Walter has not seen the movie: X");
        }), "X\n");

        assertTrue(out.contains("Error: HTTP 404: Walter has not seen the movie: X"));
    }
}
