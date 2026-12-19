package fr.docassist.document.application.port.in;

/** Cas d'usage : déposer une pièce. L'analyse démarre ensuite en arrière-plan. */
public interface DeposerDocumentUseCase {

	DocumentVue deposerPdf(String nomFichier, byte[] contenuPdf);

	DocumentVue deposerTexte(String nomFichier, String texte);

}
