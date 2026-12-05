package config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import domain.build.BuildScriptRule;
import domain.build.NotEmptyRule;
import domain.build.ReadableArchiveRule;
import domain.build.SourcesRule;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AppConfig — набор правил проверки")
class AppConfigTest {

    @Test
    @DisplayName("правила собраны в порядке показа в отчёте")
    void configuredRules() {
        assertEquals(List.of(NotEmptyRule.class, ReadableArchiveRule.class,
                        SourcesRule.class, BuildScriptRule.class),
                AppConfig.buildRules().stream()
                        .<Class<?>>map(Object::getClass).toList());
    }
}
