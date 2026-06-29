package zoo.animal;

/** Klasse der Reptilien. {@code sealed} mit genau zwei konkreten Arten. */
public sealed interface Reptile extends Animal permits Snake, Turtle {}
