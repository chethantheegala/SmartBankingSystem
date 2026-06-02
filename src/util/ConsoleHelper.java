package util;

import java.util.Scanner;

/**
 * Utility class for clean console input/output.
 */
public class ConsoleHelper {

    private static final Scanner sc = new Scanner(System.in);

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  Please enter a valid number."); }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Double.parseDouble(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  Please enter a valid amount."); }
        }
    }

    public static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    public static void printDivider() {
        System.out.println("  " + "─".repeat(48));
    }

    public static void printHeader(String title) {
        System.out.println();
        System.out.println("  ╔" + "═".repeat(46) + "╗");
        System.out.printf ("  ║  %-44s ║%n", title.toUpperCase());
        System.out.println("  ╚" + "═".repeat(46) + "╝");
    }

    public static void pressEnter() {
        System.out.print("\n  Press ENTER to continue...");
        sc.nextLine();
    }

    public static void success(String msg) { System.out.println("  ✓ " + msg); }
    public static void error(String msg)   { System.out.println("  ✗ " + msg); }
    public static void info(String msg)    { System.out.println("  → " + msg); }
}
