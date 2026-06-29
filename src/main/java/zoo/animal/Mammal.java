package zoo.animal;

/**
 * Säugetiere als Zwischen-Interface der Hierarchie.
 *
 * <p>{@code Mammal} ist selbst {@code sealed} und erlaubt als Untertypen nur die
 * drei Säugetier-Familien {@link Primate}, {@link Rodent} und {@link Cat}.
 * Dadurch hat jedes Tier mit einer Subtyp-Beziehung zu {@code Mammal}
 * automatisch auch eine zu {@link Animal}.
 */
public sealed interface Mammal extends Animal permits Primate, Rodent, Cat {}
