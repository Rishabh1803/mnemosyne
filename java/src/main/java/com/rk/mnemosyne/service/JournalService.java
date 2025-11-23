package com.rk.mnemosyne.service;

import com.rk.mnemosyne.model.JournalEntry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class JournalService {

    private final VectorStore vectorStore;
//    private final ChatModel chatModel; Replacing this with chatClient to store memory
    private final ChatClient chatClient;
    private static final String GROUNDING_PROMPT = "Context: %s\n\nQuestion: %s\n\nAnswer using ONLY the context provided above.";

    public JournalService(VectorStore vectorStore,
                          ChatClient.Builder chatClientBuilder,
                          ChatMemory chatMemory) {
        this.vectorStore = vectorStore;
        // 🏗️ Build the AI Client with Superpowers (Advisors)
        this.chatClient = chatClientBuilder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build(), // 1. Memory Advisor: Remembers the conversation
                        QuestionAnswerAdvisor.builder(vectorStore).build() // 2. RAG Advisor: Automatically searches your Vector Store
                )
                .build();
    }

    public void saveEntry(JournalEntry entry) {
        // 1. Convert our simple Record to a Spring AI Document
        // We pass the content and the metadata map directly
        Document originalDocument = new Document(entry.content(), entry.metadata());

        // 2. The Splitter 🪓
        // We use the default settings (usually ~800 tokens per chunk)
        var splitter = new TokenTextSplitter();

        // The splitter expects a List, and returns a List of chunks
        List<Document> chunks = splitter.apply(List.of(originalDocument));

        // 3. Save to the VectorStore 💾
        // This automatically calls the EmbeddingModel for each chunk!
        vectorStore.add(chunks);
        log.info("Processing entry: {}", entry);
        log.info("Original entry split into {} chunks", chunks.size());
    }

//    public List<Document> search(String query) {
//        // This does the magic:
//        // 1. Converts your 'query' text into a vector
//        // 2. Compares it with all stored vectors
//        // 3. Returns the closest matches
//        return vectorStore.similaritySearch(query);
//    }

//    Method used when all the RAG process was done manually
//    public String chat(String query) {
//        // 1. Retrieve the relevant "Cheat Sheet" 📄
//        var docs = search(query);
//
//        // 2. Combine all retrieved text into one big string
//        String context = docs.stream()
//                .map(Document::getContent)
//                .collect(Collectors.joining("\n"));
//
//        // 3. Construct the Grounded Prompt 🛡️
//        String prompt = String.format(GROUNDING_PROMPT, context, query);
//
//        log.info("Prompt: {}", prompt);
//        // 4. Send to the Brain 🧠
//        return chatModel.call(prompt);
//    }

    public String chat(String chatId, String userMessage) {
        return this.chatClient.prompt()
                .user(userMessage)
                // 🔑 We must pass the chatId so the memory knows WHICH conversation to load
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .content();
    }
}
