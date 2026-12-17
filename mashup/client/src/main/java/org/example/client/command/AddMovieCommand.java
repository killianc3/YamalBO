package org.example.client.command;

import org.example.client.dto.NewMovie;
import org.example.client.gateway.GatewayException;
import org.example.client.gateway.MovieCollectionGateway;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class AddMovieCommand implements Command {

    private static final int FIRST_MOVIE_YEAR = 1888;

    private final MovieCollectionGateway gateway;

    public AddMovieCommand(MovieCollectionGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public String description() {
        return "Add a movie";
    }

    @Override
    public void execute(Scanner in, PrintStream out) {
        NewMovie movie;
        try {
            movie = readMovie(in, out);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            out.println("Invalid input: " + e.getMessage());
            return;
        }

        try {
            gateway.addMovie(movie);
            out.println("Added: " + movie.title() + " (" + movie.year() + "), seen on "
                    + movie.visualisationDate() + ", points " + movie.points() + "/10");
        } catch (GatewayException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    private static NewMovie readMovie(Scanner in, PrintStream out) {
        String title = prompt(in, out, "Title: ");
        if (title.isEmpty()) {
            throw new IllegalArgumentException("title is empty");
        }
        int year = Integer.parseInt(prompt(in, out, "Release year: "));
        int currentYear = Year.now().getValue();
        if (year < FIRST_MOVIE_YEAR || year > currentYear) {
            throw new IllegalArgumentException("release year must be between " + FIRST_MOVIE_YEAR + " and " + currentYear);
        }
        LocalDate visualisationDate = LocalDate.parse(prompt(in, out, "Viewing date (yyyy-MM-dd): "));
        int points = Integer.parseInt(prompt(in, out, "Points (0-10): "));
        if (points < 0 || points > 10) {
            throw new IllegalArgumentException("points must be between 0 and 10");
        }
        return new NewMovie(title, year, visualisationDate, points);
    }

    private static String prompt(Scanner in, PrintStream out, String label) {
        out.print(label);
        return in.nextLine().trim();
    }
}
