package zoo;

import zoo.animal.Fish;

/**
 * Aquarium (Aufgabe 1.3): ein Gehege, das ausschließlich von {@link Fish}
 * abgeleitete Tiere beherbergen kann.
 *
 * <p>Durch {@code extends Enclosure<Fish>} verhindert der Typchecker zur Compile-Zeit,
 * dass etwa ein {@code Lion} in ein Aquarium gesetzt wird.
 */
public final class Aquarium extends Enclosure<Fish> {

    public Aquarium(String name) {
        super(name);
    }
}
