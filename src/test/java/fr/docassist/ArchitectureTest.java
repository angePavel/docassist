package fr.docassist;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

/**
 * Les garde-fous de l'architecture. Si quelqu'un (vous dans six mois, un collègue, une IA...)
 * casse une règle, ce test échoue.
 */
class ArchitectureTest {

	private static final JavaClasses CLASSES = new ClassFileImporter()
			.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
			.importPackages("fr.docassist");

	private final ApplicationModules modules = ApplicationModules.of(DocAssistApplication.class);

	/** Spring Modulith : pas de cycle, et un module n'utilise que ce que les autres exposent (@NamedInterface). */
	@Test
	void les_frontieres_entre_modules_sont_respectees() {
		modules.verify();
	}

	/** Hexagonal : les dépendances vont toujours vers le centre (adaptateurs → application → domaine). */
	@Test
	void les_dependances_vont_vers_le_domaine() {
		layeredArchitecture().consideringOnlyDependenciesInLayers()
				.layer("Domaine").definedBy("fr.docassist.*.domain..")
				.layer("Application").definedBy("fr.docassist.*.application..")
				.layer("Adaptateurs").definedBy("fr.docassist.*.adapter..")
				.whereLayer("Adaptateurs").mayNotBeAccessedByAnyLayer()
				.whereLayer("Application").mayOnlyBeAccessedByLayers("Adaptateurs")
				.whereLayer("Domaine").mayOnlyBeAccessedByLayers("Application", "Adaptateurs")
				.check(CLASSES);
	}

	/** Le domaine est du Java pur : ni Spring, ni JPA. */
	@Test
	void le_domaine_ne_depend_d_aucun_framework() {
		noClasses().that().resideInAPackage("..domain..").and().doNotHaveSimpleName("package-info")
				.should().dependOnClassesThat().resideInAnyPackage("org.springframework..", "jakarta.persistence..")
				.check(CLASSES);
	}

	/** Les ports sont des interfaces : les ports entrants s'appellent *UseCase, les ports sortants *Port. */
	@Test
	void les_ports_sont_des_interfaces() {
		classes().that().haveSimpleNameEndingWith("UseCase")
				.should().beInterfaces().andShould().resideInAPackage("..application.port.in..")
				.check(CLASSES);
		classes().that().resideInAPackage("..application.port.out..").and().doNotHaveSimpleName("package-info")
				.should().beInterfaces().andShould().haveSimpleNameEndingWith("Port")
				.check(CLASSES);
	}

	/** Les adaptateurs ne sont utilisés par personne : Spring les branche sur les ports. */
	@Test
	void les_adaptateurs_restent_prives() {
		classes().that().resideInAPackage("..adapter..").and().haveSimpleNameEndingWith("Adapter")
				.should().notBePublic()
				.check(CLASSES);
	}

	/** Chaque exception vit dans le package domain/exception de son module. */
	@Test
	void les_exceptions_sont_dans_leur_package() {
		classes().that().areAssignableTo(RuntimeException.class)
				.should().resideInAPackage("..domain.exception..")
				.check(CLASSES);
	}

	/** Génère les diagrammes des modules dans target/spring-modulith-docs. */
	@Test
	void genere_la_documentation_des_modules() {
		new Documenter(modules).writeDocumentation();
	}

}
