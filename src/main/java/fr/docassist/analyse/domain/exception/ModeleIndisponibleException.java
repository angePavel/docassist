package fr.docassist.analyse.domain.exception;

/**
 * Le modèle d'IA ne répond pas (Ollama arrêté, réseau coupé...).
 *
 * L'adaptateur traduit l'exception technique (Spring, HTTP) en cette exception du module :
 * le reste de l'application n'a pas à connaître les détails techniques du client HTTP.
 */
public class ModeleIndisponibleException extends RuntimeException {

	public ModeleIndisponibleException(String message, Throwable cause) {
		super(message, cause);
	}

}
