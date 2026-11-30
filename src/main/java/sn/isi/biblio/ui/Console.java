package sn.isi.biblio.ui;

import java.util.Scanner;

public final class Console {

    private static final Scanner SC = new Scanner(System.in);

    private Console() { }

    public static String ask(String label) {
        System.out.print(label + " : ");
        return SC.nextLine().trim();
    }

    public static String askOptional(String label) {
        System.out.print(label + " (facultatif) : ");
        String s = SC.nextLine().trim();
        return s.isEmpty() ? null : s;
    }

    public static int askInt(String label) {
        while (true) {
            String s = ask(label);
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException ex) {
                System.out.println("  Saisissez un nombre entier.");
            }
        }
    }

    public static Integer askIntOptional(String label) {
        String s = askOptional(label);
        if (s == null) return null;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static void title(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }

    public static void info(String text)  { System.out.println(text); }

    public static void error(String text) { System.out.println("  /!\\ " + text); }

    public static void pause() {
        System.out.print("\n(Entree pour continuer) ");
        SC.nextLine();
    }
}
