package fr.docassist.analyse.adapter.out.llm;

import java.util.List;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

/** Un faux ChatModel qui renvoie une réponse préparée à l'avance et garde le dernier prompt reçu. */
class FauxModele implements ChatModel {

	private final String reponse;
	private Prompt dernierPrompt;

	FauxModele(String reponse) {
		this.reponse = reponse;
	}

	@Override
	public ChatResponse call(Prompt prompt) {
		this.dernierPrompt = prompt;
		return new ChatResponse(List.of(new Generation(new AssistantMessage(reponse))));
	}

	Prompt dernierPrompt() {
		return dernierPrompt;
	}

}
