# 🏆 Sistema di Votazione Finali OCT (VotazioneV3)

![Version](https://img.shields.io/badge/version-v3.0.0-blue)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?logo=springboot&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-003B57?logo=sqlite&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Container-2496ED?logo=docker&logoColor=white)
![License](https://img.shields.io/badge/license-All_Rights_Reserved-red)

**VotazioneV3 OCT** è l'applicazione web ufficiale, il vero e proprio *core* sviluppato per la gestione e lo svolgimento delle votazioni durante le finali delle **Olimpiadi della Cultura e del Talento (OCT)**.

Questa piattaforma offre un ambiente sicuro e strutturato per la giuria tecnica, la giuria popolare e l'amministrazione, per valutare le molteplici prove del concorso. Il sistema centralizza i voti, calcola le medie ed elabora in tempo reale la **Classifica Finale** dell'evento, garantendo la massima precisione ed affidabilità.

> [!WARNING]
> **Copyright & Licenza:** Questo software è protetto da diritto d'autore (All Rights Reserved). Non è consentita la copia, distribuzione, modifica, o alcun uso commerciale o personale del codice senza esplicita autorizzazione.

> [!IMPORTANT]
> **Stato del Progetto: Completato.** L'applicazione ha gestito con successo l'intera architettura dei punteggi durante le finali OCT. È stata impiegata per elaborare centinaia di votazioni concorrenti, mantenendo lo stato in tempo reale e supportando la direzione nelle fasi cruciali delle premiazioni.

---

#### 🔗 Link Utili
* **Sito Ufficiale OCT:** [olimpiadidellacultura.it](https://www.olimpiadidellacultura.it/)
* **Votazione Fotografica (Modulo Esterno):** [GitHub Repository](https://github.com/roberto-cito/Votazione-Fotografica-OCT)

---

#### 📑 Indice
*   [🎯 Il Ruolo dell'Applicazione](#-il-ruolo-dellapplicazione)
*   [📊 Prove Gestite e Struttura Logica](#-prove-gestite-e-struttura-logica)
*   [👥 Sistema Multi-Ruolo Automatico](#-sistema-multi-ruolo-automatico)
*   [🏆 Focus: Generazione Classifica Finale](#-focus-generazione-classifica-finale)
*   [💻 Architettura e Tech Stack](#-architettura-e-tech-stack)
*   [🔌 Integrazione API (Votazione Fotografica)](#-integrazione-api-votazione-fotografica)
*   [⚙️ Pipeline CI/CD: Deploy e Testing](#️-pipeline-cicd-deploy-e-testing)
*   [☕ Sviluppo Locale e Deploy](#-sviluppo-locale-e-deploy)

---

#### 🎯 Il Ruolo dell'Applicazione

Durante i giorni delle finali, le squadre partecipanti si sfidano in una varietà di prove interdisciplinari e artistiche. Il calcolo della classifica non è più manuale: **VotazioneV3** funge da vero e proprio "cervello" digitale della competizione.

L'applicazione permette di:
1. **Raccogliere Voti Segmentati:** I giudici valutano le squadre direttamente dai propri dispositivi attraverso interfacce dedicate.
2. **Prevenire Errori Umani:** Il sistema gestisce automaticamente i limiti di voto, le validazioni e calcola medie ponderate per decine di squadre contemporaneamente.
3. **Aggregare i Punteggi:** Somma e aggrega i punteggi di prove molto diverse tra loro (da prove accademiche a prove di talento, fino a ricevere dati da piattaforme esterne).

---

#### 📊 Prove Gestite e Struttura Logica

Il database dell'applicazione (`SquadraEntity`) e la logica di calcolo gestiscono parallelamente una molteplicità di eventi:

*   **Parlateci Di (Italiano / Inglese):** Votazioni distinte per la prova argomentativa e per l'interazione in lingua straniera.
*   **Prova Talento:** Esibizione principale valutata dalla giuria tecnica.
*   **Cortometraggi (Giuria e Popolare):** Valutazione sdoppiata. I corti vengono valutati seccamente dalla giuria tecnica (`CortoGiuria`), ma seguono un complesso flusso a tappe per la giuria popolare (`CortoPopolare`).
*   **Battle (Sfide Dirette):** Gestione dinamica dei voti per gli scontri diretti per categorie (Danza, Recitazione, Canto, Musica), supportata da un avanzamento di stato automatico dalle eliminatorie alle finali assolute.
*   **Staffetta:** Inserimento rapido di punteggi secchi in base alla posizione o performance nella prova omonima.
*   **Sistema di Penalità e Bonus:** Le infrazioni al regolamento sono gestite in modo strutturato tramite l'entità `Penalita`. L'Admin può applicare penalità predefinite dal concorso (es. ritardo nella *Prova Talento* comporta un -10, assenza in *Parlateci Di* un -5) o decurtazioni dinamiche (es. sui *Corti*). È inoltre previsto un campo `altro` (sia positivo che negativo) per erogare bonus o malus customizzati, sempre accompagnati da una nota di `motivazione`.

Il totale di una squadra viene calcolato dinamicamente sommando o mediando queste macro-aree ogni volta che viene richiesta la classifica.

---

#### 🎬 Focus: Logica a Giornate dei Cortometraggi Popolari

Uno dei meccanismi più particolari dell'applicazione è la gestione della **Commissione Popolare per i Corti**. Poiché i cortometraggi sono numerosi e vengono proiettati suddivisi su più giorni, il sistema elabora l'evento tramite uno stato temporale (`GiornoCortoPopolare`) controllato dall'Amministrazione:
1. **Fase a Gironi (Giorni 1-3):** Dal pannello Admin, lo staff fa avanzare manualmente il "Giorno Attivo" (1, 2 o 3). I voti espressi in quel momento dalla commissione vengono permanentemente agganciati al giorno corrente.
2. **Generazione Automatica della Finale:** Il sistema non richiede un calcolo o inserimento manuale dei finalisti. Quando l'Admin attiva il **Giorno 4 (La Finale)**, il controller (`CortoPopolareFinaleController`) esegue una query calcolando le medie e individuando il singolo vincitore assoluto del Giorno 1, del Giorno 2 e del Giorno 3. Questi tre vincitori vengono esposti automaticamente nell'interfaccia di voto come i 3 finalisti ufficiali, garantendo un'esperienza priva di attriti per lo staff.

---

#### 🥊 Focus: Sistema di Avanzamento Automatico delle Battle

In modo simile ai corti, anche le sfide dirette possiedono una logica di transizione complessa pensata per velocizzare lo svolgimento dell'evento dal vivo. Le battle si dividono nelle materie di Danza, Recitazione, Canto e Musica e sono gestite da un controller centralizzato (`AdminFinaleBattleController`):
1. **Fase Eliminatoria (Semifinali):** I giudici di categoria esprimono i voti su tutti i singoli partecipanti (entità `RagazzoEntity`) della loro competenza.
2. **Cambio di Stato (Switch Mode):** Dal pannello di controllo, l'Admin preme il pulsante per "Avviare le Finali Battle". Questo interruttore inverte in tempo reale uno stato globale dell'applicazione (`BattleMode.isFinal()`).
3. **Calcolo e Promozione Automatica:** Nel momento esatto dello switch, il backend scansiona simultaneamente tutte le categorie, calcola le classifiche interne della semifinale (ordinando i record in base alla media dei voti) e promuove in automatico i **top 2** partecipanti per ogni singola materia allo status di finalisti (`setFinale(true)`).
4. **Integrazione Manuale (Ripescaggi):** Qualora la giuria decida di ripescare ulteriori partecipanti (es. per ex aequo o merito speciale), l'Admin ha la facoltà di forzare manualmente lo stato di "finalista" per altri ragazzi attraverso l'apposita sezione gestionale.
5. **Interfacce Dinamiche:** I dispositivi dei giudici, intercettando il nuovo stato, ricaricano le interfacce bloccando l'accesso alle vecchie schede di voto e mostrando istantaneamente la sfida conclusiva (solitamente un "1vs1", oppure a più sfidanti in caso di ripescaggio) per decretare i vincitori.

---

#### 📝 Focus: Tracciamento e Auditing (log.txt)

Per garantire la massima trasparenza e avere una storicizzazione a prova d'errore (o per eventuali contestazioni sui punteggi), il sistema implementa un meccanismo di **Auditing testuale continuo**. 
La classe `@Component` `Log` si occupa di intercettare ogni singola transazione sensibile (come l'inserimento o la modifica di un voto da parte di qualsiasi giudice) e registrarla in modo sincrono e thread-safe all'interno di un file fisico `log.txt` generato nella root dell'applicazione.
Questo file funge da "scatola nera" dell'evento: in caso di anomalie sul database o dubbi della direzione, lo staff può consultare il log testuale per ricostruire l'esatta cronologia cronometrata di tutte le operazioni di voto effettuate durante le finali.

---

#### 👥 Sistema Multi-Ruolo Automatico

Uno dei punti di forza del progetto è la gestione capillare dei ruoli tramite **Spring Security**. Non esiste un'unica tipologia di "giudice". Il sistema è altamente frammentato per garantire che ogni membro della commissione abbia accesso *esclusivamente* a ciò che deve valutare.

Le autorizzazioni (`SecurityConfig.java`) instradano gli utenti alle viste corrette:

**1. Ruoli Giudici Specializzati:**
*   `ROLE_PARLATECI_DI` / `ROLE_PARLATECI_DI_INGLESE`: Accesso solo alle interfacce per valutare le esposizioni orali.
*   `ROLE_PROVA_TALENTO` / `ROLE_CORTO_GIURIA` / `ROLE_CORTO_POPOLARE`: Permessi per giudicare le rispettive prove.
*   **Giudici Battle:** Suddivisione per categoria (`BATTLE_DANZA`, `BATTLE_CANTO`, ecc.) per valutare gli scontri diretti senza interferire con altre sfide.
*   Ogni giudice, al login, viene reindirizzato in automatico al proprio pannello di voto.

**2. Ruolo Amministratore (Admin):**
*   **Supervisione Totale:** Può monitorare lo stato d'avanzamento dei voti per tutte le prove, controllando quali giudici hanno già espresso il proprio parere.
*   **Classifica Master:** Accesso alla classifica generale real-time, l'unica vista che interroga e aggrega i dati completi (inclusi quelli fotografici esterni).
*   **Modifica Dati e Penalità:** Potere di intervento per inserire i risultati della "Staffetta" o applicare eventuali "Penalità" ufficiali per scorrettezze.

---

#### 🏆 Focus: Generazione Classifica Finale

L'apice dell'applicazione è raggiunto nel `ClassificaController`, dove il sistema esegue una complessa aggregazione matematica per calcolare in tempo reale la graduatoria conclusiva del concorso. 
La classifica non è un semplice riassunto, ma un vero e proprio motore logico che in una singola richiesta:
1. **Aggrega i punteggi locali:** Somma le medie dei voti di *Parlateci Di* e *Prova Talento*, somma i punteggi secchi della *Staffetta*, decurta automaticamente il totale in caso di *Penalità* e conteggia le vittorie registrate per i singoli ragazzi nelle sfide *Battle*.
2. **Integra le API Esterne:** Consuma le API della Votazione Fotografica ottenendo la media dei voti fotografici in base al numero di giudici popolari attivi.
3. **Calcola Bonus Dinamici:** Valuta condizioni complesse, assegnando in automatico +1 punto Bonus a chi ottiene più votazioni fotografiche (annullando il bonus per tutti in caso di ex aequo) e +1 punto Bonus a chi vince i Corti Giuria.
4. **Ordina ed Esporta:** Riordina tutte le squadre elaborando il `Totale` assoluto. I risultati vengono presentati nella dashboard Admin e resi esportabili con un singolo click in formato **CSV** (con codifica BOM UTF-8 per la compatibilità con Excel), consegnando la lista già pronta per la proclamazione ufficiale sul palco.

---

#### 💻 Architettura e Tech Stack

Il progetto è una solida applicazione monolitica sviluppata nell'ecosistema Java, ottimizzata per affidabilità e velocità di deploy:

*   **[Java 21 & Spring Boot (3.x)](https://spring.io/projects/spring-boot):** L'ossatura dell'infrastruttura backend, scelta per la solidità e il supporto alle moderne API (es. `RestClient` per WebFlux).
*   **Spring Data JPA & Hibernate:** ORM utilizzato per gestire un modello dati relazionale complesso, in cui ogni squadra (`SquadraEntity`) ha relazioni *One-to-Many* con tutte le schede voto delle diverse prove.
*   **Spring Security:** Per la robusta protezione delle rotte, gestione password hashate (BCrypt) e controllo capillare basato sui ruoli.
*   **[Thymeleaf](https://www.thymeleaf.org/):** Motore di templating server-side. Rende la UI reattiva e dinamica in base al ruolo dell'utente loggato.
*   **SQLite:** Scelto come database leggero integrato. Assicura una persistenza sicura senza la necessità di un'infrastruttura RDBMS esterna pesante, rendendo l'app ultra-portatile e perfetta per le necessità on-site dell'evento.
*   **Docker:** L'app è containerizzata con un approccio *multi-stage build* (vedi `Dockerfile`), assicurando che il pacchetto finale contenga solo il JRE necessario e il database preconfigurato nel suo volume isolato.

---

#### 🔌 Integrazione API (Votazione Fotografica)

La prova fotografica è un evento a sé stante con un proprio server indipendente (in quanto coinvolge direttamente le squadre in fase di upload e valutazione tra pari). 

Tuttavia, **VotazioneV3** necessita dei punteggi fotografici per calcolare la classifica generale. Per fare ciò, si comporta da *API Consumer* (`ExternalClassificaService`).

*   **Il Richiamo:** L'app effettua una chiamata sicura `GET /admin/getclassifica` verso l'endpoint della Piattaforma Fotografica.
*   **Sicurezza e Parametri:** La chiamata è protetta da un `apicode` configurato in `application.properties`, un segreto condiviso lungo 255 caratteri che autorizza il server VotazioneV3 a bypassare la sicurezza di sessione dell'altro servizio.
*   **Elaborazione:** Il JSON ricevuto viene deserializzato in una lista di `ControlSquadraDTO`. Il servizio estrae la media dei voti e i dettagli per mapparli ("matchando" i nomi delle squadre) con le entità locali prima di generare la graduatoria generale.

🔗 **Link al Modulo Esterno:** Scopri di più su come funziona l'app per i caricamenti delle foto qui: **[Votazione Fotografica OCT](https://github.com/roberto-cito/Votazione-Fotografica-OCT)**.

---

#### ⚙️ Pipeline CI/CD: Deploy e Testing

> [!NOTE]
> **Scopo Portfolio:** La pipeline CI/CD (`.github/workflows/all-tests.yml`) descritta e configurata in questo repository esegue **esclusivamente la suite di testing automatizzata**. I job responsabili della build (JAR e Docker) e del deploy remoto sono stati disabilitati intenzionalmente, in quanto questo repository funge da vetrina del codice sorgente.

Nel suo ambiente di origine, l'applicazione beneficiava di un flusso DevOps continuo:
1. **Automated Testing:** Ogni commit scatena una batteria di test completa in parallelo su runner isolati. Vengono testate le API, i Controller legacy e nuovi, i Modelli delle singole categorie (es. *Battle* o *Corti*) e l'integrazione logica.
2. **Dockerization (Disabilitato qui):** Generazione dell'immagine sicura tramite Buildx e push automatico su Docker Hub al superamento di tutti i test.
3. **Server Deploy (Disabilitato qui):** Approvvigionamento delle credenziali tramite GitHub Secrets ed esecuzione immediata del rolling update sul nodo di produzione o Kubernetes (tramite SSH e comandi `kubectl`).

---

#### ☕ Sviluppo Locale e Deploy

Il progetto supporta sia l'avvio classico Spring che l'avvio isolato tramite Docker.

**Requisiti Sviluppo:**
*   [Java JDK 21](https://adoptium.net/)
*   Maven

**Avvio Tradizionale:**
Dalla root del progetto, è possibile lanciare:
```bash
./mvnw spring-boot:run
```
L'applicazione utilizzerà automaticamente il database SQLite in locale (`votazione.db`) e risponderà su `http://localhost:8080`.

**Docker Build & Run:**
Per testare il container con la build multi-stage:
```bash
# Crea l'immagine
docker build -t oct-votazionev3 .

# Avvia esponendo la porta 8080
docker run -p 8080:8080 -d --name votazionev3_app oct-votazionev3
```
Il file database SQLite verrà mantenuto all'interno del container (si consiglia di montare un volume su `/app/db` in caso di uso produttivo).
