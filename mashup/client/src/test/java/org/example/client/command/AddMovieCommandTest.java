package org.example.client.command;

import org.example.client.dto.NewMovie;
import org.example.client.gateway.GatewayException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddMovieCommandTest {

    private final List<NewMovie> added = new ArrayList<>();
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private String run(AddMovieCommand command, String input) {
        command.execute(new Scanner(input), new PrintStream(output, true));
        return output.toString();
    }

    @Test
    void validInput_addsMovieThroughGateway() {
        String out = run(new AddMovieCommand(added::add), "Dune\n2021\n2026-02-14\n8\n");

        assertEquals(List.of(new NewMovie("Dune", 2021, LocalDate.of(2026, 2, 14), 8)), added);
        assertTrue(out.contains("Added: Dune (2021)"));
    }

    @Test
    void pointsOutOfRange_doesNotCallGateway() {
        String out = run(new AddMovieCommand(added::add), "Dune\n2021\n2026-02-14\n11\n");

        assertTrue(added.isEmpty());
        assertTrue(out.contains("Invalid input"));
    }

    @Test
    void badDate_doesNotCallGateway() {
        String out = run(new AddMovieCommand(added::add), "Dune\n2021\n14/02/2026\n8\n");

        assertTrue(added.isEmpty());
        assertTrue(out.contains("Invalid input"));
    }

    @Test
    void gatewayFailure_printsError() {
        String out = run(new AddMovieCommand(movie -> {
            throw new GatewayException("Cannot reach the Thrift movie service");
        }), "Dune\n2021\n2026-02-14\n8\n");

        assertTrue(out.contains("Error: Cannot reach the Thrift movie service"));
    }

    @Test
    void yearOutOfRange_doesNotCallGateway() {
        run(new AddMovieCommand(added::add), "Dune\n99999\n2026-02-14\n8\n");
        String out = run(new AddMovieCommand(added::add), "Dune\n-50\n2026-02-14\n8\n");

        assertTrue(added.isEmpty());
        assertEquals(2, out.split("Invalid input: release year", -1).length - 1);
    }
}
