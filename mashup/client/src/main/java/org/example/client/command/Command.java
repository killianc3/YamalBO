package org.example.client.command;

import java.io.PrintStream;
import java.util.Scanner;

public interface Command {
    String description();

    void execute(Scanner in, PrintStream out);
}
