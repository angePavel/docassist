package fr.docassist.document.application.port.in;

import java.util.UUID;

/** Cas d'usage : relancer l'analyse d'un document en échec (par exemple après avoir démarré Ollama). */
@FunctionalInterface
public interface RelancerAnalyseUseCase {

	DocumentVue relancer(UUID id);

}
