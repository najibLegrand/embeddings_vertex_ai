package com.example.rag.api;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.ai.document.Document;
import com.example.rag.core.RagService;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rag")
public class RagController {

  private final RagService rag;

  @PostMapping("/ingest")
  public Map<String, Object> ingest(@RequestParam String id, @RequestBody String text) {
    rag.ingest(id, text);
    return Map.of("ok", true, "docId", id);
  }

  @GetMapping("/search")
  public List<String> search(@RequestParam("q") String q,
                             @RequestParam(value="k", defaultValue="5") int k) {
    return rag.retrieve(q, k).stream().map(Document::getText)
            .filter(Objects::nonNull)
            .toList();
  }

  @GetMapping("/ask")
  public Map<String, String> ask(@RequestParam("q") String q) {
    return Map.of("answer", rag.answer(q));
  }
}
