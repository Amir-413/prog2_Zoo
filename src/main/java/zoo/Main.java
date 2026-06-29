package zoo;

import java.util.List;
import java.util.Map;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

import zoo.animal.Animal;
import zoo.animal.Chimpanzee;
import zoo.animal.Eagle;
import zoo.animal.Gorilla;
import zoo.animal.Hamster;
import zoo.animal.Lion;
import zoo.animal.Mammal;
import zoo.animal.Mouse;
import zoo.animal.Penguin;
import zoo.animal.Salmon;
import zoo.animal.Snake;
import zoo.animal.Tiger;
import zoo.animal.Trout;
import zoo.animal.Turtle;

/**
 * Demo-Main für den Zoo (Aufgabe 1 + 2).
 *
 * <p>Baut einen kleinen Zoo auf, ruft alle {@code Zoo}-Methoden auf und demonstriert
 * insbesondere das gezielte Umschalten des Log-Levels.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        configureLogging();

        System.out.println("=== Zoo-Demo ===\n");

        // --- Zoo aufbauen -------------------------------------------------
        Zoo zoo = new Zoo();

        Aquarium aquarium = new Aquarium("Großes Aquarium");
        aquarium.add(new Trout("Forelle Fritz"));
        aquarium.add(new Salmon("Lachs Lars"));
        aquarium.add(new Trout("Forelle Frida"));

        Terrarium terrarium = new Terrarium("Reptilienhaus");
        terrarium.add(new Snake("Schlange Sissi"));
        terrarium.add(new Turtle("Schildkröte Tom"));

        MammalHouse mammalHouse = new MammalHouse("Säugetierhaus");
        mammalHouse.add(new Gorilla("Gorilla Gustav"));
        mammalHouse.add(new Chimpanzee("Schimpanse Charlie"));
        mammalHouse.add(new Mouse("Maus Mia"));
        mammalHouse.add(new Hamster("Hamster Heinz"));

        // CatHouse<Lion>: nimmt ausschließlich Löwen auf.
        CatHouse<Lion> lionHouse = new CatHouse<>("Löwengehege");
        lionHouse.add(new Lion("Löwe Leo"));
        lionHouse.add(new Lion("Löwe Lena"));

        // Voliere für Vögel (generisches Enclosure direkt verwendet).
        Enclosure<zoo.animal.Bird> aviary = new Enclosure<>("Voliere");
        aviary.add(new Penguin("Pinguin Pia"));
        aviary.add(new Eagle("Adler Ado"));

        zoo.addEnclosure(aquarium);
        zoo.addEnclosure(terrarium);
        zoo.addEnclosure(mammalHouse);
        zoo.addEnclosure(lionHouse);
        zoo.addEnclosure(aviary);

        // --- Duplikat-Schutz im Gehege demonstrieren ----------------------
        boolean addedAgain = aquarium.add(new Trout("Forelle Fritz")); // wertgleicher Record
        System.out.println("Erneutes Hinzufügen von 'Forelle Fritz' ins Aquarium erfolgreich? "
                + addedAgain + "  (erwartet: false)\n");

        // --- Zoo-Methoden demonstrieren -----------------------------------
        System.out.println("summary(): " + zoo.summary() + "\n");

        System.out.println("Alle Tiere (" + zoo.getAllAnimals().size() + "):");
        zoo.getAllAnimals().forEach(a -> System.out.println("  - " + describe(a)));
        System.out.println();

        System.out.println("Alle Säugetiere (getAllMammals):");
        for (Mammal m : zoo.getAllMammals()) {
            System.out.println("  - " + describe(m));
        }
        System.out.println();

        System.out.println("findEnclosureByName(\"Reptilienhaus\"): "
                + zoo.findEnclosureByName("Reptilienhaus"));
        System.out.println("findEnclosureByName(\"Gibt's nicht\"): "
                + zoo.findEnclosureByName("Gibt's nicht") + "\n");

        System.out.println("getAnimalsByPredicate (Name enthält 'a', case-insensitive):");
        List<Animal> withA = zoo.getAnimalsByPredicate(
                a -> a.name().toLowerCase().contains("a"));
        withA.forEach(a -> System.out.println("  - " + a.name()));
        System.out.println();

        System.out.println("countAnimalsByType:");
        Map<Class<? extends Animal>, Long> counts = zoo.countAnimalsByType();
        counts.forEach((type, count) ->
                System.out.println("  - " + type.getSimpleName() + ": " + count));
        System.out.println();

        System.out.println("getOvercrowdedEnclosures(2)  (mehr als 2 Tiere):");
        zoo.getOvercrowdedEnclosures(2)
                .forEach(e -> System.out.println("  - " + e));
        System.out.println();

        // --- Log-Level gezielt umschalten (Aufgabe 2) ---------------------
        demonstrateLogLevelSwitching(zoo);
    }

    /**
     * Konfiguriert den Zoo-Logger so, dass er unabhängig von der globalen
     * Logging-Konfiguration auch FINE-Meldungen ausgeben kann.
     */
    private static void configureLogging() {
        Logger logger = Zoo.getLogger();
        logger.setUseParentHandlers(false); // doppelte Ausgaben über Root-Logger vermeiden
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL); // der Handler lässt alles durch ...
        logger.addHandler(handler);
        logger.setLevel(Level.INFO);  // ... das Logger-Level entscheidet, was sichtbar ist
    }

    /**
     * Zeigt, wie sich durch Umschalten des Log-Levels die Menge der sichtbaren
     * Log-Meldungen ändert.
     */
    private static void demonstrateLogLevelSwitching(Zoo zoo) {
        System.out.println("=== Log-Level-Umschaltung ===");

        System.out.println("\n--- Level = FINE: INFO- und FINE-Meldungen sind sichtbar ---");
        Zoo.setLogLevel(Level.FINE);
        zoo.summary();

        System.out.println("\n--- Level = WARNING: nur WARNING/SEVERE sind sichtbar ---");
        Zoo.setLogLevel(Level.WARNING);
        zoo.summary();                          // erzeugt nur INFO/FINE -> keine Ausgabe
        zoo.findEnclosureByName("Gibt's nicht"); // erzeugt WARNING -> sichtbar

        System.out.println("\n--- Level = OFF: gar keine Log-Meldungen ---");
        Zoo.setLogLevel(Level.OFF);
        zoo.findEnclosureByName("Gibt's nicht"); // keine Ausgabe

        System.out.println("\nDemo beendet.");
    }

    /** Kleine Hilfsfunktion: Tier mit Art und Namen beschreiben. */
    private static String describe(Animal animal) {
        return animal.getClass().getSimpleName() + " \"" + animal.name() + "\"";
    }
}
