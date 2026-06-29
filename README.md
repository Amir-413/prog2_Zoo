# Blatt 07 – Generics, Sealed Types, Stream-API, Logging

Lösung zu [b07](https://github.com/Programmiermethoden-CampusMinden/Prog2-Lecture-S26/blob/master/homework/b07.md):
Modellierung eines kleinen **Zoos** in Java mit *sealed types* / *records*, **Generics**,
der **Stream-API** und **Logging** (`java.util.logging`).

## Bauen & Ausführen

Voraussetzung: JDK 21 oder neuer (entwickelt und getestet mit JDK 25).

```bash
# Demo starten (baut das Modell auf und ruft alle Zoo-Methoden auf)
./gradlew run        # Windows: gradlew.bat run

# Kompilieren / Tests / Distribution bauen
./gradlew build
```

Ohne Gradle direkt mit dem JDK:

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out zoo.Main
```

## Projektstruktur

```
src/main/java/
├── zoo/animal/        # Aufgabe 1.1 – sealed Tier-Hierarchie (alles in EINEM Package,
│   │                  #               weil sealed ohne Java-Module dasselbe Package verlangt)
│   ├── Animal.java            sealed interface, permits Mammal, Fish, Reptile, Bird
│   ├── Mammal.java            sealed interface, permits Primate, Rodent, Cat
│   ├── Fish.java / Reptile.java / Bird.java
│   ├── Primate.java / Rodent.java / Cat.java
│   └── <12 Records>           Trout, Salmon, Snake, Turtle, Penguin, Eagle,
│                              Gorilla, Chimpanzee, Mouse, Hamster, Lion, Tiger
└── zoo/               # Gehege + Verwaltung
    ├── Enclosure.java         Aufgabe 1.2 – generisches Gehege Enclosure<T extends Animal>
    ├── Aquarium.java          Aufgabe 1.3 – Enclosure<Fish>
    ├── Terrarium.java         Aufgabe 1.3 – Enclosure<Reptile>
    ├── MammalHouse.java       Aufgabe 1.3 – Enclosure<Mammal>
    ├── CatHouse.java          Aufgabe 1.3 – CatHouse<T extends Cat>
    ├── Zoo.java               Aufgabe 1.4 + Aufgabe 2 – Verwaltung, Stream-API, Logging
    └── Main.java              Demo-Main inkl. Log-Level-Umschaltung
```

Die modellierte Hierarchie (alle Knoten sind `sealed interface`s):

```
                Animal
   ┌──────────┬───┴────┬──────────┐
 Mammal      Fish    Reptile     Bird
 ┌──┼───┐
Primate Rodent Cat
```

## Designentscheidungen (kurz begründet)

- **Datenstruktur im Gehege (Aufgabe 1.2):** `LinkedHashSet<T>`.
  Ein `Set` stellt sicher, dass **kein Tier mehrfach** vorkommt. Da die konkreten Tiere
  `record`s sind, haben sie automatisch ein wertbasiertes `equals()`/`hashCode()` – zwei
  `Trout("Forelle Fritz")` gelten daher als dasselbe Tier. `LinkedHashSet` bewahrt
  zusätzlich die **Einfüge-Reihenfolge**, was eine vorhersehbare Ausgabe in Demo und Log
  ergibt. `getInhabitants()` liefert eine defensive Kopie als `List<T>`.

- **`CatHouse` (Aufgabe 1.3):** als `CatHouse<T extends Cat>` umgesetzt. So lässt ein
  `CatHouse<Lion>` **nur Löwen** zu, ein `CatHouse<Tiger>` nur Tiger – das entspricht der
  Vorgabe „nur Objekte *einer konkreten* von `Cat` abgeleiteten Klasse“. Der Versuch,
  einen `Tiger` in ein `CatHouse<Lion>` zu setzen, scheitert bereits beim Kompilieren.

- **Parameter-/Rückgabetypen im `Zoo` (Aufgabe 1.4):**
  - Die Gehege-Liste hat den Typ `List<Enclosure<? extends Animal>>`, damit
    unterschiedlich parametrisierte Gehege (Fisch-, Säugetier-, Vogel-Gehege …) gemeinsam
    verwaltet und ihre Bewohner einheitlich als `Animal` ausgelesen werden können.
  - `findEnclosureByName` gibt `null` zurück, wenn nichts gefunden wird (wie im Aufgaben-Tipp
    als Einstieg vorgeschlagen).
  - `countAnimalsByType` liefert `Map<Class<? extends Animal>, Long>`: Schlüssel ist das
    konkrete `Class`-Objekt der Art (z.B. `Lion.class`), Wert die Anzahl.
  - `getAllMammals` nutzt `Class#isInstance`/`Class#cast` (Aufgaben-Tipp) für einen
    typsicheren Filter+Cast.

- **Stream-API (Aufgabe 1.4):** u.a. `flatMap` (alle Bewohner aller Gehege zu einem Stream),
  `filter` (Prädikate, überfüllte Gehege), `map`, `collect` mit `Collectors.groupingBy`,
  `Collectors.counting` und `Collectors.joining` (Zusammenfassungstext).

- **Logging (Aufgabe 2):** ein klassenbezogener `Logger` (`zoo.Zoo`) loggt in jeder
  `public`-Methode auf `INFO` (Aufruf + Parameter), `FINE` (Zustandszusammenfassung nach
  Erfolg), `WARNING` (Gehege/Tier nicht gefunden, überfüllte Gehege) und `SEVERE`
  (Inkonsistenz: doppelter Gehegename). `Main` demonstriert das gezielte Umschalten des
  Log-Levels zur Laufzeit (`FINE` → `WARNING` → `OFF`).

---

## Aufgabe 3: Reflektion

### 1. Generics

- **Wo helfen Generics, Fehler schon zur Compile-Zeit zu vermeiden?**
  - `Enclosure<T extends Animal>` lässt überhaupt nur Tier-Typen als Bewohner zu – ein
    `Enclosure<String>` ist nicht bildbar.
  - Die spezialisierten Gehege binden den Typ fest: `Aquarium = Enclosure<Fish>`,
    `Terrarium = Enclosure<Reptile>`, `MammalHouse = Enclosure<Mammal>`. Der Compiler
    verhindert, dass artfremde Tiere eingesetzt werden.
  - `add(T)`/`remove(T)`/`getInhabitants(): List<T>` sind durchgängig typsicher – kein Cast,
    kein `ClassCastException`-Risiko beim Auslesen.
- **Konkretes Beispiel, bei dem der Typchecker falsche Kombinationen verhindert:**
  ```java
  Aquarium aq = new Aquarium("Becken");
  aq.add(new Lion("Leo"));        // COMPILE-FEHLER: Lion ist kein Fish

  CatHouse<Lion> lionHouse = new CatHouse<>("Löwen");
  lionHouse.add(new Tiger("Tom")); // COMPILE-FEHLER: Tiger ist kein Lion
  ```
  Solche Fehler tauchen gar nicht erst zur Laufzeit auf, weil sie der Compiler abfängt.

### 2. Logging

- **Warum systematisches Logging statt `IO.println`?**
  - **Log-Level** erlauben es, Detailgrad zur Laufzeit zu steuern (z.B. im Betrieb nur
    `WARNING`+, bei der Fehlersuche `FINE`) – ohne Code zu ändern. `println` ist „alles oder
    nichts“.
  - **Einheitliche Metadaten** (Zeitstempel, Klasse, Methode, Level) entstehen automatisch
    und machen Aktionen „von außen nachvollziehbar“.
  - **Konfigurierbares Ziel & Format** (Konsole, Datei, Filter, Handler) zentral steuerbar,
    statt überall `println` zu verstreuen.
  - **Trennung der Belange:** Programmausgabe (Ergebnis) bleibt getrennt von
    Diagnose-Ausgabe (Log).
- **Wann welches Level in diesem System?**
  - `INFO`: normaler Ablauf – Methodenaufrufe mit relevanten Parametern (z.B.
    „`addEnclosure('Voliere')`“).
  - `FINE`: detaillierte Zustandsinfos nach Erfolg (z.B. „Zoo hat nun 5 Gehege, 13 Tiere“).
  - `WARNING`: erwartbare, aber problematische Fälle – angefragtes Gehege/Tier nicht
    gefunden, überfülltes Gehege.
  - `SEVERE`: echte Inkonsistenzen, die die Datenhaltung verletzen – hier z.B. der Versuch,
    ein zweites Gehege mit bereits vergebenem (eigentlich eindeutigem) Namen anzulegen.

### 3. Streams

- **Wo haben Streams geholfen?**
  - `getAllAnimals()` per `flatMap` über alle Gehege ist deutlich kürzer und lesbarer als
    geschachtelte Schleifen mit Zwischen-Listen.
  - `countAnimalsByType()` mit `groupingBy(..., counting())` ersetzt eine manuelle
    `Map`-Verwaltung („enthält Schlüssel? → hochzählen, sonst anlegen“).
  - `summary()` kombiniert `groupingBy` + `counting` und `joining` zu einer kompakten,
    deklarativen Formulierung der Auswertung.
  - Filter-Abfragen (`getAnimalsByPredicate`, `getOvercrowdedEnclosures`, `getAllMammals`)
    lesen sich wie ihre fachliche Beschreibung.
- **Wo wurde es eher unübersichtlich?**
  - In Verbindung mit **Wildcards** (`Enclosure<? extends Animal>`) werden Typen bei
    `flatMap` schnell sperrig; man muss die Capture-Typen im Kopf behalten.
  - Beim Mischen von **Typprüfung und Cast** (`instanceof`/`Class#cast`) verliert ein
    Stream etwas an Eleganz gegenüber einer simplen Schleife.
  - Sehr lange Stream-Ketten mit mehreren Collectors können schwerer zu debuggen sein als
    eine Schleife mit Zwischenvariablen, in die man hineinschauen kann.
