package org.example.client.command;

import org.example.client.dto.CharacterInformation;
import org.example.client.dto.MovieInformation;
import org.example.client.gateway.GatewayException;
import org.example.client.gateway.MovieInformationGateway;

import java.io.PrintStream;
import java.util.Scanner;

public class FindMovieInformationCommand implements Command {

    private final MovieInformationGateway gateway;

    public FindMovieInformationCommand(MovieInformationGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public String description() {
        return "Find movie information";
    }

    @Override
    public void execute(Scanner in, PrintStream out) {
        out.print("Title: ");
        String title = in.nextLine().trim();

        try {
            print(gateway.findMovieInformation(title), out);
        } catch (GatewayException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    private static void print(MovieInformation movie, PrintStream out) {
        out.println();
        out.println(movie.title() + " (" + movie.year() + ")");
        out.println("  Genres:  " + String.join(", ", movie.genre()));
        out.println("  Poster:  " + movie.posterPath());
        out.println("  Seen on: " + movie.visualisationDate() + ", points: " + movie.points() + "/10");
        out.println("  Characters (" + movie.characters().size() + "):");
        for (CharacterInformation c : movie.characters()) {
            out.println("    - " + c.characterName() + " played by " + c.actorName()
                    + " (born " + orUnknown(c.birthday()) + " in " + orUnknown(c.placeOfBirth())
                    + (c.deathday() != null ? ", died " + c.deathday() : "") + ")");
            out.println("      " + orUnknown(c.imgUrl()));
        }
    }

    private static String orUnknown(String value) {
        return value != null ? value : "?";
    }
}
