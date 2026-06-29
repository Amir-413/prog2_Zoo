package zoo;

import zoo.animal.Reptile;

/**
 * Terrarium (Aufgabe 1.3): ein Gehege für von {@link Reptile} abgeleitete Tiere.
 */
public final class Terrarium extends Enclosure<Reptile> {

    public Terrarium(String name) {
        super(name);
    }
}
