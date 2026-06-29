package zoo;

import zoo.animal.Mammal;

/**
 * Säugetierhaus (Aufgabe 1.3): ein Gehege für Säugetiere ({@link Mammal}).
 *
 * <p>Da {@code Mammal} die Familien {@code Primate}, {@code Rodent} und {@code Cat}
 * umfasst, dürfen hier z.B. Gorillas, Mäuse und Löwen gemeinsam wohnen.
 */
public final class MammalHouse extends Enclosure<Mammal> {

    public MammalHouse(String name) {
        super(name);
    }
}
