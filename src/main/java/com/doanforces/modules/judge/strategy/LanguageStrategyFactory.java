package com.doanforces.modules.judge.strategy;

import com.doanforces.common.enums.Language;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class LanguageStrategyFactory {

    private final Map<Language, LanguageStrategy> strategies = new EnumMap<>(Language.class);

    public LanguageStrategyFactory(List<LanguageStrategy> strategyList) {
        for (LanguageStrategy strategy : strategyList) {
            strategies.put(strategy.getLanguage(), strategy);
        }
    }

    public LanguageStrategy getStrategy(Language language) {
        LanguageStrategy strategy = strategies.get(language);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported language: " + language);
        }
        return strategy;
    }
}
