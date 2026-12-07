# ExamArchive / Klausurarchiv

## English Version

### Architecture
ExamArchive is built using Java and the Javalin web framework. It uses the Java Template Engine (JTE) for server-side HTML rendering. Data is stored in a PostgreSQL database, managed through a HikariCP connection pool and Flyway database migrations. File storage is handled via an S3-compatible service, such as MinIO.

ExamAI uses an OpenAI-compatible API to analyse existing exams and generate new practice exams. Generated documents are rendered as PDFs through Quarto in a restricted Docker container and stored separately from the public exam archive.

### Features
* **Authentication (OIDC)**: The application uses Keycloak for OpenID Connect authentication. It supports two login paths using Identity Provider hints: `unims` for regular users and `microsoft` for administrators. Access roles (`USER`, `ADMIN`, or `BLOCKED`) are assigned dynamically by validating specific `affiliation` claims returned by Keycloak.
* **Internationalization**: The interface supports English and German. The language is selected automatically based on the HTTP `Accept-Language` header sent by the user's browser and can be changed manually through the language menu.
* **Search Functionality**: Users can search for modules and exams using a text query. The search relies on PostgreSQL trigram similarity (`pg_trgm`) to perform fuzzy matching across module names, module keywords, and professor names. Users can also filter results by degree programs. If the search field is empty or contains fewer than three characters, the system defaults to displaying the top 10 most downloaded modules from the last two years.
* **Exam Upload**: Users can submit new exams as PDF documents. The upload form requires selecting an existing module, entering the year and semester, and providing the professor's first and last name. The interface provides auto-suggestions for professors based on the selected module. Uploaded exams receive a `PENDING` status and remain hidden from standard users until approved.
* **PDF Sanitization**: Upon upload, the PDF is processed using Apache PDFBox to mitigate security risks. The sanitization process strips the file of embedded JavaScript, embedded files, open actions, and interactive widget actions.
* **Exam Download**: Archive exams are served securely via temporary S3 pre-signed URLs that expire after 10 minutes. Every archive exam download is recorded in the database to generate usage statistics.
* **ExamAI**: Users can generate a new practice exam based on up to three accepted exams from a selected module. Existing exams are scanned when necessary, analysed by an AI model and used to plan and generate new tasks. The generated document is rendered as a PDF and stored in a separate, user-specific area.
* **Bring Your Own API Key**: ExamAI uses the user's own UniGPT API key. The key is validated before use, stored encrypted using AES-GCM and can be removed by the user at any time.
* **Generated Exam Management**: Users can access and download their generated exams through the “My Exams” page. Generated documents are only available to their owner. If requested, the user receives an email once a longer generation has finished.
* **Account Cleanup**: Accounts which have not logged in for two years are deleted automatically together with their generated exams and stored user content.
* **Administration**:
    * **Exam Review**: Administrators can review `PENDING` exams, approve them (`ACCEPTED`), modify metadata (module, year, semester, professor), or delete them entirely.
    * **Module & Degree Management**: Modules and academic degrees can be created or deleted. Degrees can be mapped to specific modules to aid filtering. Admins can also attach search keywords to modules to improve discoverability.
    * **User Management**: The admin panel allows searching for users based on name or email. Admins can manually block or unblock users by altering their account roles.
    * **Dashboard & Statistics**: The admin index displays system metrics, including the number of accounts per role and download statistics broken down by week, month, year, and all-time.
    * **ExamAI Statistics**: Administrators can view the number of generated exams and the consumed AI tokens for the current week and semester.
    * **System Settings**: Administrators can configure a Message of the Day (MOTD) with a specific expiration timestamp.

### Environment Variables
* `EXAMARCHIVE_DEV_MODE`: If set to `true`, enables development mode. This turns off secure HTTP-only requirements for session cookies.
* `EXAMARCHIVE_DB_HOSTNAME`: The hostname or IP address of the PostgreSQL database.
* `EXAMARCHIVE_DB_PORT`: The port number of the PostgreSQL database.
* `EXAMARCHIVE_DB_USERNAME`: The username for database access.
* `EXAMARCHIVE_DB_PASSWORD`: The password for database access.
* `EXAMARCHIVE_DB_DATABASE`: The name of the specific database to connect to.
* `KEYCLOAK_ISSUER`: The base URL of the Keycloak realm used for OIDC authentication.
* `KEYCLOAK_CLIENT_ID`: The client identifier registered in Keycloak.
* `KEYCLOAK_CLIENT_SECRET`: The client secret for the Keycloak application.
* `KEYCLOAK_REDIRECT_URI`: The specific callback endpoint where Keycloak returns the user after authentication.
* `KEYCLOAK_USER_AFFILIATION`: The required claim value a user must possess to be granted standard `USER` access.
* `KEYCLOAK_ADMIN_AFFILIATION`: The required claim value a user must possess to be granted `ADMIN` access.
* `EXAMARCHIVE_STORAGE_ENDPOINT`: The URL of the MinIO/S3 object storage instance.
* `EXAMARCHIVE_STORAGE_ACCESS_KEY`: The access key credential for the storage service.
* `EXAMARCHIVE_STORAGE_SECRET_KEY`: The secret key credential for the storage service.
* `EXAMARCHIVE_STORAGE_BUCKET`: The name of the bucket used for archive exams. The application automatically creates this bucket on startup if it does not already exist.
* `EXAMARCHIVE_USER_STORAGE_BUCKET`: The name of the separate bucket used for ExamAI-generated user exams. The application automatically creates this bucket on startup if it does not already exist.
* `EXAMARCHIVE_ADMIN_EMAIL`: The email suffix used for council accounts, for example `@example.com`. Accounts with this suffix must have the configured admin affiliation to log in.
* `EXAMARCHIVE_SMTP_HOST`: The SMTP host to use for sending emails.
* `EXAMARCHIVE_SMTP_PORT`: The SMTP port to use for sending emails.
* `EXAMARCHIVE_SMTP_USERNAME`: The username for SMTP authentication.
* `EXAMARCHIVE_SMTP_PASSWORD`: The password for SMTP authentication.
* `EXAMARCHIVE_SMTP_FROM`: The email address to use as the sender for all outgoing emails.
* `EXAMARCHIVE_AI_ENDPOINT`: The base URL of the OpenAI-compatible API used by ExamAI.
* `EXAMARCHIVE_AI_MODEL_SCAN`: The model used to scan existing exam documents. Defaults to `Qwen3.8-27B`.
* `EXAMARCHIVE_AI_MODEL_PLAN`: The model used to plan a new exam. Defaults to `Qwen3.8-27B`.
* `EXAMARCHIVE_AI_MODEL_GEN`: The model used to generate individual tasks. Defaults to `DeepSeek-V4-Flash`.
* `EXAMARCHIVE_ENCRYPTION_KEY`: A Base64-encoded AES key used to encrypt user API keys. This variable is required.
* `EXAMARCHIVE_DOCKER_SOCK`: The Docker socket or Docker host URL used for the Quarto rendering container. Defaults to `/var/run/docker.sock`.
* `EXAMARCHIVE_DOCKER_RUNTIME`: The Docker runtime used for rendering. Defaults to `runc`.
* `EXAMARCHIVE_ENCRYPTION_KEY` is required even when ExamAI is not used. ExamAI requires access to a Docker daemon because generated documents are rendered in a restricted Quarto container. The Docker socket should only be exposed in trusted deployments.

To generate the encryption key use `openssl rand -base64 32`

***

## Deutsche Version

### Architektur
ExamArchive basiert auf Java und nutzt das Javalin-Webframework. Das serverseitige Rendering der HTML-Oberfläche erfolgt über die Java Template Engine (JTE). Für die Datenspeicherung wird eine PostgreSQL-Datenbank verwendet, deren Verbindung über einen HikariCP-Pool verwaltet wird. Datenbankmigrationen werden durch Flyway automatisiert. Dokumente werden in einem S3-kompatiblen Object Storage, wie beispielsweise MinIO, abgelegt.

ExamAI verwendet eine OpenAI-kompatible API, um bestehende Klausuren zu analysieren und neue Probeklausuren zu generieren. Die erzeugten Dokumente werden über Quarto in einem eingeschränkten Docker-Container als PDF gerendert und getrennt vom öffentlichen Klausurarchiv gespeichert.

### Funktionen
* **Authentifizierung (OIDC)**: Das System verwendet Keycloak für OpenID Connect. Beim Login wird durch Identity-Provider-Hints unterschieden: `unims` leitet reguläre Benutzer weiter, `microsoft` wird für Administratoren genutzt. Die Zuweisung der Rollen (`USER`, `ADMIN` oder `BLOCKED`) erfolgt basierend auf bestimmten `affiliation`-Claims, die im Token des Benutzers enthalten sein müssen.
* **Internationalisierung**: Die Applikation unterstützt die deutsche und englische Sprache. Die Auswahl erfolgt automatisch anhand des `Accept-Language`-Headers des Browsers und kann über das Sprachmenü manuell geändert werden.
* **Suchfunktion**: Die Suche nach Modulen und Klausuren verwendet PostgreSQL-Trigramm-Ähnlichkeit (`pg_trgm`). Dies erlaubt eine unscharfe Suche über Modulnamen, Modul-Schlagwörter (Keywords) und Professorennamen. Die Suchergebnisse lassen sich nach Studiengängen filtern. Wenn kein Suchbegriff eingegeben wird oder dieser kürzer als drei Zeichen ist, zeigt das System standardmäßig die Top 10 der am häufigsten heruntergeladenen Module der letzten zwei Jahre an.
* **Klausur-Upload**: Nutzer können Klausuren als PDF-Dateien hochladen. Der Prozess erfordert die Auswahl eines Moduls, die Angabe von Jahr und Semester sowie Vor- und Nachnamen der Lehrperson. Abhängig vom gewählten Modul schlägt das System bereits hinterlegte Professoren vor. Neue Uploads erhalten den Status `PENDING` und sind für normale Nutzer nicht sichtbar.
* **PDF-Bereinigung (Sanitization)**: Jede hochgeladene PDF-Datei wird mittels Apache PDFBox verarbeitet. Um Sicherheitsrisiken zu minimieren, entfernt das System sämtliches eingebettetes JavaScript, angehängte Dateien, Open-Actions sowie interaktive Widget-Aktionen aus dem Dokument.
* **Download-Verwaltung**: Klausuren aus dem Archiv werden nicht direkt über den Webserver ausgeliefert. Das System generiert signierte S3-URLs (Pre-signed URLs), die exakt 10 Minuten gültig sind. Jeder Download einer Archivklausur wird in der Datenbank erfasst, um Nutzungsstatistiken zu berechnen.
* **ExamAI**: Nutzer können auf Basis von bis zu drei freigegebenen Klausuren eines Moduls eine neue Probeklausur generieren. Bestehende Klausuren werden bei Bedarf zunächst ausgelesen, anschließend von einem KI-Modell analysiert und zur Planung sowie Generierung neuer Aufgaben verwendet. Das erzeugte Dokument wird als PDF gerendert und in einem getrennten, nutzerspezifischen Bereich gespeichert.
* **Eigener API-Key**: ExamAI verwendet den persönlichen UniGPT API-Key des Nutzers. Dieser wird vor der Nutzung geprüft, per AES-GCM verschlüsselt gespeichert und kann jederzeit wieder entfernt werden.
* **Eigene generierte Klausuren**: Über „Meine Klausuren“ können Nutzer ihre generierten Klausuren einsehen und herunterladen. Die Dokumente sind nur für den jeweiligen Nutzer zugänglich. Bei längeren Generierungen kann eine Benachrichtigung per E-Mail angefordert werden.
* **Automatische Bereinigung**: Nutzerkonten ohne Login in den letzten zwei Jahren werden inklusive ihrer generierten Klausuren und gespeicherten Inhalte automatisch gelöscht.
* **Administration**:
    * **Klausuren prüfen**: Administratoren sichten `PENDING`-Klausuren. Sie können diese freigeben (`ACCEPTED`), ablehnen und löschen oder die Metadaten (Modul, Jahr, Semester, Professor) bearbeiten.
    * **Module & Studiengänge**: Neue Module und Studiengänge (Degrees) können angelegt oder gelöscht werden. Module lassen sich mit Studiengängen verknüpfen. Zudem können Suchbegriffe (Keywords) zu Modulen hinzugefügt werden, um die Suchergebnisse zu optimieren.
    * **Benutzerverwaltung**: Im Admin-Bereich kann nach Benutzern gesucht werden. Administratoren haben die Möglichkeit, Konten manuell zu sperren (Block) oder wieder freizugeben.
    * **Dashboard & Statistiken**: Die Admin-Startseite bietet eine Übersicht der aktiven und blockierten Benutzer sowie detaillierte Download-Statistiken (wöchentlich, monatlich, jährlich, gesamt).
    * **ExamAI-Statistiken**: Im Admin-Bereich können die Anzahl generierter Klausuren sowie der verbrauchte Token-Umfang für die aktuelle Woche und das aktuelle Semester eingesehen werden.
    * **Einstellungen**: Administratoren können eine Systemnachricht (Message of the Day - MOTD) konfigurieren, die nach Ablauf eines festgelegten Datums automatisch verschwindet.

### Umgebungsvariablen (Environment Variables)
* `EXAMARCHIVE_DEV_MODE`: Bei dem Wert `true` startet die Anwendung im Entwicklungsmodus. Dadurch werden strikte Cookie-Sicherheitsrichtlinien (wie Secure-Flags) deaktiviert.
* `EXAMARCHIVE_DB_HOSTNAME`: Der Hostname der PostgreSQL-Datenbank.
* `EXAMARCHIVE_DB_PORT`: Der Port der PostgreSQL-Datenbank.
* `EXAMARCHIVE_DB_USERNAME`: Der Benutzername zur Datenbankanmeldung.
* `EXAMARCHIVE_DB_PASSWORD`: Das Passwort zur Datenbankanmeldung.
* `EXAMARCHIVE_DB_DATABASE`: Der Name der genutzten Datenbank.
* `KEYCLOAK_ISSUER`: Die URL des Keycloak-Realms für die OIDC-Authentifizierung.
* `KEYCLOAK_CLIENT_ID`: Die Client-ID für die OIDC-Schnittstelle.
* `KEYCLOAK_CLIENT_SECRET`: Das Client-Secret für die OIDC-Schnittstelle.
* `KEYCLOAK_REDIRECT_URI`: Die Callback-URL, auf die der Nutzer nach dem Keycloak-Login weitergeleitet wird.
* `KEYCLOAK_USER_AFFILIATION`: Der zwingend erforderliche Claim-Wert für reguläre Benutzerzugänge (z.B. Kennung für Studierende).
* `KEYCLOAK_ADMIN_AFFILIATION`: Der zwingend erforderliche Claim-Wert für administrative Zugänge.
* `EXAMARCHIVE_STORAGE_ENDPOINT`: Die URL des verwendeten S3/MinIO-Speichers.
* `EXAMARCHIVE_STORAGE_ACCESS_KEY`: Der Zugriffsschlüssel (Access Key) für den S3-Speicher.
* `EXAMARCHIVE_STORAGE_SECRET_KEY`: Der geheime Schlüssel (Secret Key) für den S3-Speicher.
* `EXAMARCHIVE_STORAGE_BUCKET`: Der Name des Buckets für Klausuren aus dem Archiv. Falls der Bucket nicht existiert, erstellt die Anwendung diesen beim Startvorgang automatisch.
* `EXAMARCHIVE_USER_STORAGE_BUCKET`: Der Name des getrennten Buckets für von ExamAI generierte Klausuren. Falls der Bucket nicht existiert, erstellt die Anwendung diesen beim Startvorgang automatisch.
* `EXAMARCHIVE_ADMIN_EMAIL`: Die E-Mail-Endung für Fachschaftsaccounts, beispielsweise `@example.com`. Accounts mit dieser Endung benötigen die konfigurierte Admin-Affiliation, um sich anmelden zu können.
* `EXAMARCHIVE_SMTP_HOST`: Der SMTP-Host für den Versand von E-Mails.
* `EXAMARCHIVE_SMTP_PORT`: Der SMTP-Port für den Versand von E-Mails.
* `EXAMARCHIVE_SMTP_USERNAME`: Der Benutzername für die SMTP-Authentifizierung.
* `EXAMARCHIVE_SMTP_PASSWORD`: Das Passwort für die SMTP-Authentifizierung.
* `EXAMARCHIVE_SMTP_FROM`: Die E-Mail-Adresse, von der aus E-Mails versendet werden.
* `EXAMARCHIVE_AI_ENDPOINT`: Die Basis-URL der von ExamAI verwendeten OpenAI-kompatiblen API.
* `EXAMARCHIVE_AI_MODEL_SCAN`: Das Modell zum Auslesen bestehender Klausurdokumente. Standardmäßig `Qwen3.8-27B`.
* `EXAMARCHIVE_AI_MODEL_PLAN`: Das Modell zur Planung einer neuen Klausur. Standardmäßig `Qwen3.8-27B`.
* `EXAMARCHIVE_AI_MODEL_GEN`: Das Modell zur Generierung einzelner Aufgaben. Standardmäßig `DeepSeek-V4-Flash`.
* `EXAMARCHIVE_ENCRYPTION_KEY`: Ein Base64-kodierter AES-Key zur Verschlüsselung der API-Keys von Nutzern. Diese Variable ist erforderlich.
* `EXAMARCHIVE_DOCKER_SOCK`: Der Docker-Socket oder die Docker-Host-URL für den Quarto-Rendering-Container. Standardmäßig `/var/run/docker.sock`.
* `EXAMARCHIVE_DOCKER_RUNTIME`: Die Docker-Runtime für das Rendering. Standardmäßig `runc`.
* `EXAMARCHIVE_ENCRYPTION_KEY` ist auch erforderlich, wenn ExamAI nicht verwendet wird. ExamAI benötigt Zugriff auf einen Docker-Daemon, da erzeugte Dokumente in einem eingeschränkten Quarto-Container gerendert werden. Der Docker-Socket sollte nur in vertrauenswürdigen Umgebungen eingebunden werden.

Um ein encryption key zu generieren nutze `openssl rand -base64 32`
### Lizenz

Dieses Projekt steht unter der MIT-Lizenz. Weitere Informationen befinden sich in der Datei [LICENSE](LICENSE).

Copyright (c) 2026 Förderverein Fachschaft WiWi e.V.


###### **AI-Info:**
- Diese Readme wurde durch Gemini erstellt, aber sorgsam geprüft und manuell im weiteren Verlauf erweitert.
- Kleinere Teile des Frontends wurden mittels Gemini oder Claude erstellt
- Einige Queries wurden mittels Gemini und Claude optimiert (bspw. Klausursuche)
