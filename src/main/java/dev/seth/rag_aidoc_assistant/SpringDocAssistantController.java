package dev.seth.rag_aidoc_assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.ai.vectorstore.SearchRequest.*;

@RestController
public class SpringDocAssistantController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("classpath:/prompts/spring-boot-reference.st")
    private Resource sbPromptTemplate;


    public SpringDocAssistantController(ChatClient.Builder builder, VectorStore vectorStore) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    @GetMapping("/springdoc/assistant")
    public String askAssistant(@RequestParam(value = "question", defaultValue = "What is Spring Boot") String question){
        PromptTemplate promptTemplate = new PromptTemplate(sbPromptTemplate);
        Map<String, Object> promptParameters = new HashMap<>();
        promptParameters.put("input", question);
        promptParameters.put("documents", String.join("\n", findSimilarDocuments(question)));

        return chatClient.prompt(promptTemplate.create(promptParameters))
                .call()
                .content();
    }

    private List<String> findSimilarDocuments(String question) {
        List<Document> similarDocuments = vectorStore.similaritySearch(builder().query(question).topK(3).build());
        return similarDocuments.stream().map(Document::getFormattedContent).toList();
    }
}
