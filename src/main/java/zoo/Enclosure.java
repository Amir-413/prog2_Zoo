package zoo;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import zoo.animal.Animal;

/**
 * Generisches Gehege (Aufgabe 1.2).
 *
 * <p>Die Typvariable {@code T} ist über {@code T extends Animal} beschränkt, sodass
 * sich nur Gehege für von {@link Animal} abgeleitete Typen bilden lassen. Damit
 * verhindert bereits der Compiler, dass etwa ein {@code String} oder ein beliebiges
 * Nicht-Tier in ein Gehege gelangt.
 *
 * <p><b>Wahl der Datenstruktur:</b> Als innere Sammlung wird ein {@link LinkedHashSet}
 * verwendet. Ein {@link Set} garantiert, dass <em>kein Tier mehrfach</em> vorkommen
 * kann (Aufgabenstellung). Da die konkreten Tiere {@code record}s sind, besitzen sie
 * automatisch ein wertbasiertes {@code equals()}/{@code hashCode()} – zwei {@code Trout("Nemo")}
 * gelten also als dasselbe Tier und werden nicht doppelt aufgenommen. Die Variante
 * {@code LinkedHashSet} bewahrt zusätzlich die Einfüge-Reihenfolge, was für eine
 * vorhersehbare Ausgabe (Demo/Logging) angenehm ist.
 *
 * @param <T> Typ der Bewohner, beschränkt auf {@link Animal} und seine Untertypen.
 */
public class Enclosure<T extends Animal> {

    private final String name;
    private final Set<T> inhabitants = new LinkedHashSet<>();

    /**
     * Erzeugt ein leeres Gehege mit dem gegebenen (eindeutigen) Namen.
     *
     * @param name nicht-{@code null}; dient als eindeutiger Bezeichner des Geheges.
     */
    public Enclosure(String name) {
        this.name = Objects.requireNonNull(name, "name darf nicht null sein");
    }

    /** @return der eindeutige Name des Geheges. */
    public String getName() {
        return name;
    }

    /**
     * Nimmt ein Tier in das Gehege auf.
     *
     * @param animal das aufzunehmende Tier (nicht {@code null}).
     * @return {@code true}, wenn das Tier neu war und aufgenommen wurde;
     *         {@code false}, wenn es bereits vorhanden war.
     */
    public boolean add(T animal) {
        return inhabitants.add(Objects.requireNonNull(animal, "animal darf nicht null sein"));
    }

    /**
     * Entfernt ein Tier aus dem Gehege.
     *
     * @param animal das zu entfernende Tier.
     * @return {@code true}, wenn das Tier enthalten war und entfernt wurde.
     */
    public boolean remove(T animal) {
        return inhabitants.remove(animal);
    }

    /**
     * @return eine (defensive) Kopie der Bewohner als {@link List}, damit Aufrufer die
     *         interne Sammlung nicht von außen verändern können.
     */
    public List<T> getInhabitants() {
        return List.copyOf(inhabitants);
    }

    /** @return Anzahl der Bewohner in diesem Gehege. */
    public int size() {
        return inhabitants.size();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " '" + name + "' (" + size() + " Tiere)";
    }
}
