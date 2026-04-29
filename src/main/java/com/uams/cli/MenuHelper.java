package com.uams.cli;

import com.uams.exception.ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Utility class providing shared CLI helpers for menu display and input reading.
 * Not instantiable — all methods are static.
 */
public class MenuHelper {

    private MenuHelper() {}

    /**
     * Prints a numbered menu with a title and the given options, then prompts for input.
     *
     * @param title   the menu title
     * @param options the menu options to display
     */
    public static void printMenu(String title, String... options) {
        System.out.println("\n=== " + title + " ===");
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.print("Enter choice: ");
    }

    /**
     * Reads an integer in [{@code min}, {@code max}] from the scanner, re-prompting on invalid input.
     *
     * @param scanner the input scanner
     * @param min     the minimum accepted value (inclusive)
     * @param max     the maximum accepted value (inclusive)
     * @return a valid integer in [min, max]
     */
    public static int readInt(Scanner scanner, int min, int max) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
                System.out.print("Please enter a number between " + min + " and " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter a number: ");
            }
        }
    }

    /**
     * Reads a non-blank string from the scanner, re-prompting if the input is blank.
     *
     * @param scanner the input scanner
     * @param prompt  the prompt to display before reading
     * @return a non-empty trimmed string
     */
    public static String readNonEmpty(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("This field cannot be empty.");
        }
    }

    /**
     * Parses a date string in {@code yyyy-MM-dd} format.
     *
     * @param input the date string to parse
     * @return the parsed {@link LocalDate}
     * @throws ValidationException if the format is invalid
     */
    public static LocalDate parseDate(String input) {
        try {
            return LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Invalid date format. Use yyyy-MM-dd.");
        }
    }
}
