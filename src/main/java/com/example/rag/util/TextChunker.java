package com.example.rag.util;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class TextChunker {
  private static final int SIZE = 1200;
  private static final int OVERLAP = 200;

  public List<String> chunk(String text) {
    List<String> out = new ArrayList<>();
    for (int i = 0; i < text.length(); i += (SIZE - OVERLAP)) {
      out.add(text.substring(i, Math.min(text.length(), i + SIZE)));
    }
    return out;
  }
}
