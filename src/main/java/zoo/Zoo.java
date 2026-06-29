package zoo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import zoo.animal.Animal;
import zoo.animal.Bird;
import zoo.animal.Fish;
import zoo.animal.Mammal;
import zoo.animal.Reptile;

/**
 * Zoo-Verwaltung (Aufgabe 1.4) inklusive Logging (Aufgabe 2).
 *
 * <p>Ein {@code Zoo} verwaltet eine Liste von Gehegen. Da die einzelnen Gehege
 * unterschiedlich parametrisiert sind (z.B. {@code Aquarium} = {@code Enclosure<Fish>},
 * {@code MammalHouse} = {@code Enclosure<Mammal>}), wird als gemeinsamer Listentyp
 * {@code Enclosure<? extends Animal>} gewählt. Der Wildcard {@code ? extends Animal}
 * erlaubt es, beliebige Tier-Gehege in einer Liste zu halten und ihre Bewohner als
 * {@link Animal} auszulesen.
 *
 * <p>Sämtliche Abfragen sind mit der <b>Stream-API</b> umgesetzt
 * ({@code filter}, {@code map}, {@code flatMap}, {@code collect}, diverse Collectors).
 */
public class Zoo {

    /** Ein klassenbezogener Logger ("zoo.Zoo") für alle Zoo-Aktionen. */
    private static final Logger LOGGER = Logger.getLogger(Zoo.class.getName());

    private final List<Enclosure<? extends Animal>> enclosures = new ArrayList<>();

    // ------------------------------------------------------------------
    // Aufgabe 1.4 / Aufgabe 2
    // ------------------------------------------------------------------

    /**
     * (1) Fügt ein neues Gehege hinzu.
     *
     * <p>Der Name eines Geheges soll eindeutig sein. Existiert bereits ein Gehege mit
     * gleichem Namen, wird dies auf {@link Level#SEVERE} als Inkonsistenz gemeldet und
     * das Gehege nicht aufgenommen.
     *
     * @param enclosure das hinzuzufügende Gehege (nicht {@code null}).
     * @return {@code true}, wenn das Gehege aufgenommen wurde.
     */
    public boolean addEnclosure(Enclosure<? extends Animal> enclosure) {
        Objects.requireNonNull(enclosure, "enclosure darf nicht null sein");
        LOGGER.log(Level.INFO, "addEnclosure aufgerufen mit Gehege ''{0}''", enclosure.getName());

        boolean nameAlreadyUsed = enclosures.stream()
                .anyMatch(e -> e.getName().equals(enclosure.getName()));
        if (nameAlreadyUsed) {
            LOGGER.log(Level.SEVERE,
                    "Inkonsistenz: Es existiert bereits ein Gehege mit dem Namen ''{0}'' "
                            + "– Gehege wird nicht hinzugefügt.", enclosure.getName());
            return false;
        }

        enclosures.add(enclosure);
        LOGGER.log(Level.FINE, "Gehege hinzugefügt. Zoo hat nun {0} Gehege und {1} Tiere.",
                new Object[] {enclosures.size(), getAllAnimals().size()});
        return true;
    }

    /**
     * (2) Liefert alle Gehege des Zoos.
     *
     * @return eine (defensive) Kopie der Gehegeliste.
     */
    public List<Enclosure<? extends Animal>> getEnclosures() {
        LOGGER.log(Level.INFO, "getEnclosures aufgerufen");
        List<Enclosure<? extends Animal>> result = List.copyOf(enclosures);
        LOGGER.log(Level.FINE, "getEnclosures liefert {0} Gehege.", result.size());
        return result;
    }

    /**
     * (3) Sucht das erste Gehege mit dem gegebenen Namen.
     *
     * @param name gesuchter Gehegename.
     * @return das erste passende Gehege oder {@code null}, falls keines existiert.
     */
    public Enclosure<? extends Animal> findEnclosureByName(String name) {
        LOGGER.log(Level.INFO, "findEnclosureByName aufgerufen mit name=''{0}''", name);
        Enclosure<? extends Animal> found = enclosures.stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElse(null);

        if (found == null) {
            LOGGER.log(Level.WARNING, "Kein Gehege mit dem Namen ''{0}'' gefunden.", name);
        } else {
            LOGGER.log(Level.FINE, "Gehege ''{0}'' gefunden ({1} Tiere).",
                    new Object[] {name, found.size()});
        }
        return found;
    }

    /**
     * (4) Liefert alle Tiere aus allen Gehegen.
     *
     * <p>Per {@code flatMap} werden die Bewohner-Listen aller Gehege zu einem einzigen
     * Stream verschmolzen.
     *
     * @return Liste aller Tiere im Zoo.
     */
    public List<Animal> getAllAnimals() {
        LOGGER.log(Level.INFO, "getAllAnimals aufgerufen");
        List<Animal> all = enclosures.stream()
                .flatMap(e -> e.getInhabitants().stream())
                .collect(Collectors.toList());
        LOGGER.log(Level.FINE, "getAllAnimals liefert {0} Tiere.", all.size());
        return all;
    }

    /**
     * (5) Liefert alle Tiere, deren Typ eine Subtyp-Beziehung zu {@link Mammal} hat.
     *
     * @return Liste aller Säugetiere im Zoo.
     */
    public List<Mammal> getAllMammals() {
        LOGGER.log(Level.INFO, "getAllMammals aufgerufen");
        List<Mammal> mammals = getAllAnimalsOfType(Mammal.class);
        LOGGER.log(Level.FINE, "getAllMammals liefert {0} Säugetiere.", mammals.size());
        return mammals;
    }

    /**
     * (6) Liefert alle Tiere, die dem übergebenen Prädikat genügen.
     *
     * @param predicate Filterbedingung (nicht {@code null}).
     * @return Liste aller passenden Tiere.
     */
    public List<Animal> getAnimalsByPredicate(Predicate<Animal> predicate) {
        Objects.requireNonNull(predicate, "predicate darf nicht null sein");
        LOGGER.log(Level.INFO, "getAnimalsByPredicate aufgerufen");
        List<Animal> result = getAllAnimals().stream()
                .filter(predicate)
                .collect(Collectors.toList());
        LOGGER.log(Level.FINE, "getAnimalsByPredicate liefert {0} Tiere.", result.size());
        return result;
    }

    /**
     * (7) Zählt für jeden konkreten Tiertyp, wieviele Objekte dieser Art im Zoo sind.
     *
     * <p>Schlüssel ist das jeweilige {@code Class}-Objekt der konkreten Art
     * (z.B. {@code Lion.class}), Wert die Anzahl.
     *
     * @return Abbildung Tiertyp -&gt; Anzahl.
     */
    public Map<Class<? extends Animal>, Long> countAnimalsByType() {
        LOGGER.log(Level.INFO, "countAnimalsByType aufgerufen");
        Map<Class<? extends Animal>, Long> counts = getAllAnimals().stream()
                .collect(Collectors.groupingBy(Animal::getClass, Collectors.counting()));
        LOGGER.log(Level.FINE, "countAnimalsByType liefert {0} unterschiedliche Tiertypen.",
                counts.size());
        return counts;
    }

    /**
     * (8) Liefert alle Gehege, die mehr Tiere enthalten, als {@code maxCount} angibt.
     *
     * @param maxCount Schwellwert; gemeldet werden Gehege mit {@code size() > maxCount}.
     * @return Liste der überfüllten Gehege.
     */
    public List<Enclosure<? extends Animal>> getOvercrowdedEnclosures(int maxCount) {
        LOGGER.log(Level.INFO, "getOvercrowdedEnclosures aufgerufen mit maxCount={0}", maxCount);
        List<Enclosure<? extends Animal>> overcrowded = enclosures.stream()
                .filter(e -> e.size() > maxCount)
                .collect(Collectors.toList());
        if (overcrowded.isEmpty()) {
            LOGGER.log(Level.FINE, "Keine überfüllten Gehege (Grenze {0}).", maxCount);
        } else {
            LOGGER.log(Level.WARNING, "{0} überfüllte(s) Gehege gefunden (Grenze {1}).",
                    new Object[] {overcrowded.size(), maxCount});
        }
        return overcrowded;
    }

    /**
     * (9) Erstellt eine kurze textuelle Zusammenfassung des aktuellen Zoo-Zustands,
     * z.B.: {@code "Zoo mit 3 Gehegen und 12 Tieren: 5 Mammals, 4 Birds, 3 Fish"}.
     *
     * @return Zusammenfassungstext.
     */
    public String summary() {
        LOGGER.log(Level.INFO, "summary aufgerufen");
        List<Animal> all = getAllAnimals();

        // Zählung je Oberkategorie (Mammal/Fish/Reptile/Bird), Reihenfolge stabil.
        Map<String, Long> byCategory = all.stream()
                .collect(Collectors.groupingBy(
                        Zoo::category, LinkedHashMap::new, Collectors.counting()));

        String details = byCategory.entrySet().stream()
                .map(entry -> entry.getValue() + " " + entry.getKey())
                .collect(Collectors.joining(", "));

        String text = "Zoo mit " + enclosures.size() + " Gehegen und " + all.size() + " Tieren"
                + (details.isEmpty() ? "" : ": " + details);

        LOGGER.log(Level.FINE, "summary erzeugt: {0}", text);
        return text;
    }

    // ------------------------------------------------------------------
    // Hilfsmethoden
    // ------------------------------------------------------------------

    /**
     * Filtert alle Tiere nach einem Typ und castet sie sicher.
     *
     * <p>Nutzt – wie im Aufgaben-Tipp angeregt – {@code Class#isInstance(Object)} und
     * {@code Class#cast(Object)}, um den Filter zentral und typsicher zu formulieren.
     */
    private <X extends Animal> List<X> getAllAnimalsOfType(Class<X> type) {
        return getAllAnimals().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .collect(Collectors.toList());
    }

    /** Ordnet ein Tier seiner Oberkategorie für die {@link #summary()} zu. */
    private static String category(Animal animal) {
        if (animal instanceof Mammal) {
            return "Mammals";
        } else if (animal instanceof Bird) {
            return "Birds";
        } else if (animal instanceof Fish) {
            return "Fish";
        } else if (animal instanceof Reptile) {
            return "Reptiles";
        }
        return "Animals";
    }

    // ------------------------------------------------------------------
    // Logging-Konfiguration (Aufgabe 2, Demo)
    // ------------------------------------------------------------------

    /**
     * Schaltet das Log-Level des Zoo-Loggers gezielt um. Wird in der Demo genutzt, um
     * zu zeigen, wie sich die Sichtbarkeit der Log-Meldungen zur Laufzeit steuern lässt.
     *
     * @param level neues Level (z.B. {@link Level#FINE}, {@link Level#WARNING}).
     */
    public static void setLogLevel(Level level) {
        LOGGER.setLevel(level);
    }

    /** @return der von {@code Zoo} verwendete Logger (z.B. zum Anhängen von Handlern). */
    public static Logger getLogger() {
        return LOGGER;
    }
}
