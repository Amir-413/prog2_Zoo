package zoo.animal;

/** Klasse der Vögel. {@code sealed} mit genau zwei konkreten Arten. */
public sealed interface Bird extends Animal permits Penguin, Eagle {}
