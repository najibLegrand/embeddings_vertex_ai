package com.example.rag.core;

import org.springframework.stereotype.Service;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.document.Document;
import org.springframework.ai.chat.client.ChatClient;
import com.example.rag.util.TextChunker;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chat;
    private final TextChunker chunker;

    public RagService(VectorStore vectorStore, ChatClient chat, TextChunker chunker) {
        this.vectorStore = vectorStore;
        this.chat = chat;
        this.chunker = chunker;
    }

    public void ingest(String docId, String text) {
        List<Document> docs = chunker.chunk(text).stream()
                .map(c -> new Document(c, Map.of("docId", docId)))
                .toList();
        vectorStore.add(docs);
    }

    public List<Document> retrieve(String query, int k) {
        return vectorStore.similaritySearch(
                SearchRequest.builder().query(query).topK(k).build()
        );
    }

    public String answer(String question) {
        List<Document> ctx = retrieve(question, 5);
        String context = ctx.stream().map(Document::getText)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n---\n"));

        return chat.prompt()
                .system("""
        Tu es un assistant factuel. Réponds uniquement à partir du CONTEXTE fourni.
        Si le contexte est insuffisant, dis-le explicitement et propose une reformulation.
        """)
                .user("QUESTION:\n" + question + "\n\nCONTEXTE:\n" + context)
                .call()
                .content();
    }
}
