# DocAssist : assistant IA pour la gestion des sinistres

Les gestionnaires sinistres passent leurs journées à **lire, trier, ressaisir et vérifier** des pièces :
déclarations, constats, devis, factures, rapports d'expertise, courriers d'assurés.

DocAssist transforme ces documents en **données fiables** : le LLM lit le document, le code Java
valide et contrôle, et **un humain garde la décision finale**.

## Ce que fait la version 0.3

1. Un document (PDF ou texte) est **déposé** : la réponse est immédiate (`202 Accepted`).
2. Il est **analysé en arrière-plan** : classification, extraction si c'est une facture, contrôles métier.
3. Il passe **à valider** : un gestionnaire consulte les anomalies et **valide ou rejette**.

```
RECU ──► EN_ANALYSE ──► A_VALIDER ──► VALIDE / REJETE
              │
              └──► ECHEC (modèle injoignable...) ──► relance possible
```

## Architecture : monolithe modulaire et hexagonal

L'application est découpée en **modules métier** (Spring Modulith). Chaque module suit
l'**architecture hexagonale** (ports et adaptateurs), avec toujours la même structure :

```
<module>/
├── domain/                  le cœur : Java pur, aucune dépendance à Spring ou JPA
│   ├── model/               entités, value objects, énumérations
│   ├── service/             règles métier qui ne tiennent pas dans une seule entité
│   ├── event/               événements du domaine
│   └── exception/           exceptions du module
├── application/             orchestration des cas d'usage
│   ├── port/in/             ports ENTRANTS : interfaces *UseCase (ce que le module offre)
│   ├── port/out/            ports SORTANTS : interfaces *Port (ce dont le module a besoin)
│   └── service/             implémentation des cas d'usage
└── adapter/                 le monde extérieur
    ├── in/                  web (REST), event (écoute d'événements)...  → appellent les ports entrants
    └── out/                 persistence (JPA), llm (Spring AI), pdf...   → implémentent les ports sortants
```

Les dépendances vont **toujours vers le centre** : `adapter → application → domain`.

### Les modules

| Module | Rôle | Expose aux autres modules |
|---|---|---|
| `analyse` | Lire les documents. **Seul** module qui parle à un LLM | `port/in`, `domain/model`, `domain/exception` |
| `controle` | Règles métier en Java pur | `port/in` |
| `document` | Dépôt, analyse asynchrone, validation humaine | `domain/event` |

Dépendances : `document` → `analyse`, `controle` ; `controle` → `analyse` ; `analyse` → aucun module.

### Le module document en détail

```
document/
├── domain/
│   ├── model/        Document (transitions protégées), EtatDocument, StatutDocument, DecisionValidation
│   ├── event/        EvenementDocument (sealed), DocumentRecu, AnalyseTerminee
│   └── exception/    DocumentIntrouvableException, TransitionInvalideException, DocumentIllisibleException
├── application/
│   ├── port/in/      DeposerDocumentUseCase, ConsulterDocumentsUseCase, ValiderDocumentUseCase,
│   │                 RelancerAnalyseUseCase, AnalyserDocumentUseCase, DocumentVue
│   ├── port/out/     DocumentPersistancePort, ExtractionTextePort, EvenementsDocumentPort
│   └── service/      GestionDocumentsService, AnalyseDocumentService
└── adapter/
    ├── in/web/       DocumentController, DocumentExceptionHandler
    ├── in/event/     DocumentRecuListener          (DocumentRecu → AnalyserDocumentUseCase)
    ├── out/persistence/  DocumentJpaEntity, DocumentJpaRepository, DocumentPersistanceAdapter
    ├── out/pdf/      PdfExtractionTexteAdapter
    └── out/event/    SpringEvenementsAdapter
```

### Les choix et leurs raisons

- **Domaine en Java pur** : `Document` ne porte aucune annotation JPA. L'adaptateur de persistance
  convertit via `EtatDocument` vers `DocumentJpaEntity`. On peut changer de base sans toucher au métier.
- **Ports autour du LLM** : le service d'analyse ignore quel modèle tourne (Ollama, Claude, règles, cascade).
  Dans les tests, un port se remplace par une lambda ou un faux en mémoire, sans Mockito.
- **Le LLM lit, le code décide** : les contrôles sont du Java déterministe, testé et explicable.
  La validation du format des données extraites est faite par le service applicatif, pas par l'adaptateur.
- **Exceptions traduites aux frontières** : l'adaptateur Spring AI transforme une erreur HTTP technique
  en `ModeleIndisponibleException`. Chaque module traduit ses exceptions en HTTP dans son propre `*ExceptionHandler`.
- **Asynchrone et fiable** : `DocumentRecu` est enregistré en base par Spring Modulith.
  Si l'application s'arrête en pleine analyse, le traitement reprend au redémarrage.
- **Pas de transaction pendant l'appel au modèle** : il peut durer plusieurs secondes.

### Les règles vérifiées automatiquement

[ArchitectureTest](src/test/java/fr/docassist/ArchitectureTest.java) échoue si l'une de ces règles est cassée :

| Règle | Outil |
|---|---|
| Pas de cycle entre modules ; un module n'utilise que ce que les autres exposent | Spring Modulith |
| Les dépendances vont vers le centre : `adapter → application → domain` | ArchUnit |
| Le domaine ne dépend ni de Spring ni de JPA | ArchUnit |
| Les `*UseCase` sont des interfaces dans `port/in` ; tout `port/out` est une interface `*Port` | ArchUnit |
| Les `*Adapter` ne sont pas publics | ArchUnit |
| Toute exception vit dans un package `domain/exception` | ArchUnit |

Les diagrammes des modules sont générés dans `target/spring-modulith-docs/`.

## Stack

- Java 21 (threads virtuels), Spring Boot 4.2, **Spring AI 2.1**, **Spring Modulith 2.2**, ArchUnit
- Profil `local` : **Ollama** (`qwen3:8b` pour le chat, `bge-m3` pour les embeddings), gratuit
- Profil `cloud` : **Claude** via l'API Anthropic
- PostgreSQL 17 + **pgvector**, démarré automatiquement par Docker Compose

## Prérequis

- JDK 21
- Docker Desktop **lancé**
- Ollama avec les modèles :

```powershell
ollama pull qwen3:8b
ollama pull bge-m3
```

## Démarrer

Le Java par défaut de votre PC peut être un Java 8. Activez le JDK 21 pour la session :

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot"; $env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Puis lancez l'application. Spring Boot démarre Postgres tout seul via `compose.yaml` :

```powershell
.\mvnw.cmd spring-boot:run
```

Le premier appel au modèle est lent (chargement en mémoire), les suivants sont plus rapides.

## Essayer le parcours complet

**1. Déposer une facture** (la réponse contient l'`id` du document) :

```powershell
$doc = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/documents/texte?nom=facture-plombier.txt" -ContentType "text/plain; charset=utf-8" -InFile exemples/facture-plombier.txt
```

**2. Suivre l'analyse** (relancez la commande jusqu'au statut `A_VALIDER`) :

```powershell
Invoke-RestMethod "http://localhost:8080/api/documents/$($doc.id)"
```

**3. Valider** :

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/documents/$($doc.id)/validation" -ContentType "application/json" -Body '{"decision":"VALIDER","commentaire":"Conforme"}'
```

**Autres appels utiles :**

| Action | Requête |
|---|---|
| Déposer un PDF | `curl.exe -X POST http://localhost:8080/api/documents -F "fichier=@facture.pdf"` |
| Documents à valider | `GET /api/documents?statut=A_VALIDER` |
| Relancer un document en échec | `POST /api/documents/{id}/relancer` |
| Tester un prompt de classification | `POST /api/analyse/classifier` (texte brut, synchrone, rien n'est enregistré) |
| Tester un prompt d'extraction | `POST /api/analyse/extraire-facture` |

**Exercice sécurité :** classez `exemples/courrier-piege.txt`. Le document contient une injection de prompt.
Le modèle la suit-il ? Comparez `qwen3:8b` et Claude.

## Passer sur Claude (profil cloud)

Ne mettez jamais la clé dans un fichier du projet : passez par une variable d'environnement.

```powershell
$env:ANTHROPIC_API_KEY = "votre-clé"
```

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=cloud"
```

Aucune ligne de code ne change : seule la configuration (`application-cloud.yml`) diffère.

## Tests

```powershell
.\mvnw.cmd test
```

Les tests n'ont besoin **ni de Docker ni d'Ollama** :

| Couche | Comment c'est testé |
|---|---|
| Architecture | Spring Modulith + ArchUnit |
| Domaine | Java pur : cycle de vie des documents, règles des factures |
| Application | Ports remplacés par des lambdas et un faux en mémoire (`FauxDocuments`) |
| Adaptateurs Spring AI | Faux `ChatModel` qui renvoie des réponses préparées |

La **qualité du modèle**, elle, se mesurera avec un jeu d'évaluation (phase 5).

## Prochaines étapes

**Phase 2 (à finir)**
- [ ] Contrôles : facture en double, plafond de garantie, IBAN modifié (`ReglesFacture`, avec un port sortant pour lire la base)
- [ ] Extraire aussi les devis et les déclarations de sinistre (`AnalyseDocumentService`)
- [ ] Module `dossier` : regrouper les pièces par sinistre et vérifier la complétude.
      Il écoutera l'événement `AnalyseTerminee` dans un `adapter/in/event`.

**Phase 3 : RAG**
- [ ] Module `garantie` : indexer des conditions générales dans pgvector (dossier `corpus/`, ignoré par Git)
- [ ] « Ce dégât des eaux est-il couvert ? », avec l'article cité

**Phase 4 : MCP**
- [ ] Adaptateur entrant `adapter/in/mcp` : exposer les ports entrants de `document` en serveur MCP

**Phase 5 : production**
- [ ] Jeu d'évaluation (20 à 30 documents annotés) et score automatique
- [ ] Tracer le modèle et la version du prompt pour chaque décision (audit)
- [ ] Observabilité : tokens, coûts, latence (Micrometer)
- [ ] Remplacer `ddl-auto: update` par Flyway
- [ ] Authentification, et enregistrement de qui a validé chaque document

## Points d'attention

- **Modèle injoignable** : Spring AI réessaie 3 fois (`spring.ai.retry` dans `application.yml`), puis le document
  passe en `ECHEC` au bout d'environ 15 secondes. Démarrez Ollama, puis `POST /api/documents/{id}/relancer`.
  Sans ce réglage, Spring AI fait 10 tentatives avec un délai x5, et le document reste « en analyse » de longues minutes.
- **PDF scannés** : pas de texte extractible, l'OCR n'est pas encore géré (erreur 422 explicite).
- **qwen3** : le mode « réflexion » est coupé (`think-option: false`), sinon les réponses sont plus lentes.
- **Claude** : ne définissez pas `temperature`, les modèles récents la refusent.
- **Données** : les exemples sont fictifs. N'utilisez jamais de vrais documents clients dans ce projet.
