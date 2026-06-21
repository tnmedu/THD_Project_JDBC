package com.crowdfunding.util;

import java.util.Scanner;

public class ConsoleTools {

    public static String ask(Scanner scanner, String param) {
        System.out.print(param + ": ");
        return scanner.nextLine();
    }

    public static String askOptional(Scanner scanner, String param) {
        String input = ask(scanner, param + " (blank if absent)");
        return input.isEmpty() ? null : input;
    }
}
