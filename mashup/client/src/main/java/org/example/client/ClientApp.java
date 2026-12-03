package org.example.client;

import org.example.client.command.AddMovieCommand;
import org.example.client.command.Command;
import org.example.client.command.FindMovieInformationCommand;
import org.example.client.gateway.GatewayFactory;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

public class ClientApp {

    private final List<Command> commands;

    public ClientApp(List<Command> commands) {
        this.commands = commands;
    }

    public static void main(String[] args) {
        new ClientApp(List.of(
                new FindMovieInformationCommand(GatewayFactory.movieInformationGateway()),
                new AddMovieCommand(GatewayFactory.movieCollectionGateway())))
                .run(new Scanner(System.in), System.out);
    }

    public void run(Scanner in, PrintStream out) {
        while (true) {
            out.println();
            out.println("=== Movie Mashup ===");
            for (int i = 0; i < commands.size(); i++) {
                out.println((i + 1) + ". " + commands.get(i).description());
            }
            out.println("0. Quit");
            out.print("> ");

            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            if (choice.equals("0")) {
                return;
            }
            try {
                commands.get(Integer.parseInt(choice) - 1).execute(in, out);
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                out.println("Unknown choice: " + choice);
            }
        }
    }
}
