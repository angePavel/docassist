/**
 * Module ANALYSE : lire un document et en tirer des informations (type, données d'une facture).
 * C'est le SEUL module qui parle à un LLM.
 *
 * <pre>
 * domain/model        Classification, FactureReparation, TypeDocument   (Java pur)
 * domain/exception    exceptions du module
 * application/port/in    cas d'usage offerts aux autres modules et aux adaptateurs entrants
 * application/port/out   ce dont le module a besoin (un modèle d'IA), sans savoir lequel
 * application/service    implémentation des cas d'usage
 * adapter/in/web         bac à sable REST pour mettre au point les prompts
 * adapter/out/llm        implémentation des ports sortants avec Spring AI
 * </pre>
 *
 * Exposé aux autres modules (Spring Modulith, @NamedInterface) : port/in, domain/model, domain/exception.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Analyse des documents")
package fr.docassist.analyse;
