package zoo.animal;

/** Familie der Nagetiere (Säugetier). {@code sealed} mit genau zwei konkreten Arten. */
public sealed interface Rodent extends Mammal permits Mouse, Hamster {}
