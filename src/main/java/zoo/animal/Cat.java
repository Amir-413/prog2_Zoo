package zoo.animal;

/**
 * Familie der Katzen (Säugetier). {@code sealed} mit genau zwei konkreten Arten.
 *
 * <p>Das {@code CatHouse} aus Aufgabe 1.3 ist über eine konkrete, von {@code Cat}
 * abgeleitete Klasse parametrisiert (z.B. {@code CatHouse<Lion>}).
 */
public sealed interface Cat extends Mammal permits Lion, Tiger {}
