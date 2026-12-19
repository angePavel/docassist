package fr.docassist.analyse.adapter.out.llm;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

import fr.docassist.analyse.application.port.out.ClassifieurIaPort;
import fr.docassist.analyse.domain.exception.ModeleIndisponibleException;
import fr.docassist.analyse.domain.model.Classification;

/** Adaptateur sortant : classification par un LLM via Spring AI. */
@Component
class SpringAiClassifieurAdapter implements ClassifieurIaPort {

	private final ChatClient chatClient;
	private final Resource prompt;

	SpringAiClassifieurAdapter(ChatClient.Builder chatClientBuilder,
			@Value("classpath:/prompts/classification.st") Resource prompt) {
		this.chatClient = chatClientBuilder
				.defaultAdvisors(new SimpleLoggerAdvisor()) // logs des échanges en niveau DEBUG
				.build();
		this.prompt = prompt;
	}

	@Override
	public Classification classifier(String texte) {
		try {
			return chatClient.prompt()
					.system(prompt)
					.user(texte)
					.call()
					.entity(Classification.class);
		}
		catch (ResourceAccessException e) {
			throw new ModeleIndisponibleException("Le modèle de classification est injoignable : " + e.getMessage(), e);
		}
	}

}
