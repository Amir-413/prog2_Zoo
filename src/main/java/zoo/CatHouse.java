package zoo;

import zoo.animal.Cat;

/**
 * Katzenhaus (Aufgabe 1.3): ein Gehege, das nur Objekte <em>einer konkreten</em>,
 * von {@link Cat} abgeleiteten Klasse zulässt.
 *
 * <p>Dies wird über eine eigene Typvariable {@code T extends Cat} modelliert: Ein
 * {@code CatHouse<Lion>} kann ausschließlich {@code Lion}-Objekte aufnehmen, ein
 * {@code CatHouse<Tiger>} ausschließlich {@code Tiger}-Objekte. Der Versuch, einen
 * {@code Tiger} in ein {@code CatHouse<Lion>} zu setzen, scheitert bereits beim
 * Kompilieren.
 *
 * @param <T> die konkrete, von {@link Cat} abgeleitete Katzenart.
 */
public final class CatHouse<T extends Cat> extends Enclosure<T> {

    public CatHouse(String name) {
        super(name);
    }
}
