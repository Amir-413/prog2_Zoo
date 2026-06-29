package zoo.animal;

/** Familie der Primaten (Säugetier). {@code sealed} mit genau zwei konkreten Arten. */
public sealed interface Primate extends Mammal permits Gorilla, Chimpanzee {}
