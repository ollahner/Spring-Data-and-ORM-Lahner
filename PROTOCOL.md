# DEZSYS_GK862_DATAWAREHOUSE_ORM - Protokoll

**Datum:** 09. Juni 2026

---

## Theoretische Grundlagen (ORM & JPA)

*   **ORM (Object-Relational Mapping):**
    *   Mapping von Java-Objekten auf Datenbanktabellen.
    *   Standard: JPA (Jakarta Persistence API).
    *   Tool: Hibernate (als JPA-Implementierung).
*   **application.properties:**
    *   Konfiguration von DB-URL, User, Passwort & JPA-Settings.
    *   Speicherort: `src/main/resources/application.properties`.
*   **Wichtige Annotationen:**
    *   `@Entity`: Klasse als DB-Tabelle markieren.
    *   `@Id`: Primärschlüssel festlegen.
    *   `@OneToMany` / `@ManyToOne`: Relationen definieren.
    *   `@JsonIgnore`: Endlosschleifen bei JSON-Ausgabe verhindern.
*   **CRUD-Methoden (CrudRepository):**
    *   `save()`, `findById()`, `findAll()`, `deleteById()`.

---

## Implementierung & Setup

*   **Stack:** Spring Boot 3.2.0, MySQL (Docker), Gradle.
*   **Datenmodell:**
    *   `Warehouse`: Lager-Stammdaten.
    *   `Product`: Produkte (N:1 zu Warehouse).
    *   `Purchase`: Verkaufshistorie (N:1 zu Product & Warehouse).
*   **Endpunkte:**
    *   `POST /api/warehouse/add`: Lager erstellen.
    *   `POST /api/product/add`: Produkte hinzufügen.
    *   `POST /api/purchase/seed-large`: 300 Testdaten generieren.
    *   `GET /api/warehouse/forecast`: KI-Prognose abrufen.

---

## Vertiefung: KI-Anbindung (Ollama)

*   **Setup:**
    *   Lokal: Ollama mit Modell `llama3`.
    *   API: Erreichbar unter `http://localhost:11434`.
*   **Funktionsweise:**
    *   Aggregation: App liest 300 Sales-Records aus MySQL.
    *   **Prompting:**
        *   Anweisung: "Hier sind historische Verkaufsdaten eines Lagers: [Daten]. Basierend auf diesen Daten, erstelle eine kurze Absatzprognose für die nächsten 3 Monate. Antworte kurz und prägnant auf Deutsch."
    *   KI-Leistung: Mustererkennung, Saisonalität (z.B. Sommer, Schulstart).
*   **Ergebnis:**
    *   **Antwort:** "Basierend auf den historischen Verkaufsdaten kann eine Prognose für die nächsten drei Monate wie folgt aussehen: Juni: Anstieg um 10-15% (Hochzeitssaison). Juli: Leichtes Absinken um 5-10%. August: Nachfragezunahme durch Schulbeginn. Prognosewerte: Juni (55-60), Juli (50-55), August (52-58)."

---

## Fehler & Lösungen

*   **MySQL-Error:** Connection refused -> Lösung: DB `example` erstellt & Container gestartet.
*   **Curl-Error (PowerShell):** `-X` unbekannt -> Lösung: `Invoke-RestMethod` genutzt.
*   **JSON-Error:** Infinite Recursion -> Lösung: `@JsonIgnore` hinzugefügt.

---

## Fazit

*   ORM (JPA) ermöglicht saubere Datenhaltung.
*   KI-Integration (Ollama) bietet prädiktiven Mehrwert ohne Cloud-Abhängigkeit.
*   Alle Anforderungen (CRUD, Relationen, Testdaten, LLM) erfüllt.

