package com.university.blog.adapter.llm;

public interface LlmAdapter {
    LlmResponse query(String prompt, LlmConfig config);
    String getProvider();
}
