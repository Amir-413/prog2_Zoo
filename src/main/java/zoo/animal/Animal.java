package zoo.animal;

/**
 * Wurzel der Tier-Hierarchie.
 *
 * <p>{@code Animal} ist ein {@code sealed interface}: Über die {@code permits}-Klausel
 * wird festgelegt, dass ausschließlich die vier Tier-Klassen {@link Mammal},
 * {@link Fish}, {@link Reptile} und {@link Bird} direkte Untertypen sein dürfen.
 * Konkrete Tierarten (Records) hängen jeweils an den Blatt-Interfaces dieser
 * Hierarchie.
 *
 * <p>Da hier keine Java-Module verwendet werden, liegen alle über {@code permits}
 * verbundenen Typen im selben Package {@code zoo.animal}.
 */
public sealed interface Animal permits Mammal, Fish, Reptile, Bird {

    /** Jeder konkrete Tier-Record liefert über die Record-Komponente {@code name} diesen Namen. */
    String name();
}
