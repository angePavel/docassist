/**
 * Module CONTRÔLE : les règles métier appliquées aux données extraites. 100 % Java, 0 % IA.
 *
 * <pre>
 * domain/service         ReglesFacture : les règles, en Java pur (aucune dépendance à Spring)
 * application/port/in    ControlerFactureUseCase, offert aux autres modules
 * application/service    implémentation du cas d'usage
 * </pre>
 *
 * Pas encore d'adaptateur : les futurs contrôles qui liront la base (doublons, plafonds)
 * passeront par un port sortant dans application/port/out.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Contrôles métier")
package fr.docassist.controle;
