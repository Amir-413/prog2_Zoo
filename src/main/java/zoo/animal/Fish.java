package zoo.animal;

/** Klasse der Fische. {@code sealed} mit genau zwei konkreten Arten. */
public sealed interface Fish extends Animal permits Trout, Salmon {}
