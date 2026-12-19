/**
 * Module DOCUMENT : la vie d'une pièce de sinistre, de son dépôt à sa validation par un humain.
 * Parcours : RECU → EN_ANALYSE → A_VALIDER → VALIDE / REJETE (ou ECHEC en cas d'erreur technique).
 *
 * <pre>
 * domain/model           Document (cycle de vie, transitions protégées), EtatDocument, statuts   (Java pur)
 * domain/event           DocumentRecu, AnalyseTerminee
 * domain/exception       exceptions du module
 * application/port/in    cas d'usage : déposer, consulter, valider, relancer, analyser
 * application/port/out   persistance, extraction du texte des PDF, publication des événements
 * application/service    implémentation des cas d'usage
 * adapter/in/web         API REST
 * adapter/in/event       écoute de DocumentRecu → lance l'analyse en arrière-plan
 * adapter/out/persistence  JPA / PostgreSQL
 * adapter/out/pdf        lecture des PDF
 * adapter/out/event      publication des événements via Spring (enregistrés par Spring Modulith)
 * </pre>
 *
 * Exposé aux autres modules : domain/event (le futur module "dossier" écoutera AnalyseTerminee).
 */
@org.springframework.modulith.ApplicationModule(displayName = "Documents")
package fr.docassist.document;
