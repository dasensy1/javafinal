package com.university.blog.adapter.llm;

import com.university.blog.exception.LlmException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class LlmAdapterFactory {

    private final Map<String, LlmAdapter> adapters;

    public LlmAdapterFactory(List<LlmAdapter> adapterList) {
        this.adapters = adapterList.stream()
                .collect(Collectors.toMap(LlmAdapter::getProvider, Function.identity()));
    }

    public LlmAdapter getAdapter(String provider) {
        LlmAdapter adapter = adapters.get(provider.toLowerCase());
        if (adapter == null) {
            throw new LlmException("Unknown LLM provider: " + provider);
        }
        return adapter;
    }
}
