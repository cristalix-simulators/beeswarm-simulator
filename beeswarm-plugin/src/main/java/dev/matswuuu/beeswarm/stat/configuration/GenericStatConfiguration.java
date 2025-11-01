package dev.matswuuu.beeswarm.stat.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationPropertiesBindHandlerAdvisor;
import org.springframework.boot.context.properties.bind.AbstractBindHandler;
import org.springframework.boot.context.properties.bind.BindContext;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.source.ConfigurationPropertyName;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.env.MapPropertySource;

import java.util.*;

@Slf4j
@Configuration
public class GenericStatConfiguration {

    @SuppressWarnings("unchecked")
    public static void putNested(Map<String, Object> map, String key, Object value) {
        String[] parts = key.split("\\.");
        Map<String, Object> current = map;

        for (int i = 0; i < parts.length - 1; i++) {
            String part = parts[i];
            if (part.isBlank()) continue;
            current = (Map<String, Object>) current.computeIfAbsent(part, _ -> new LinkedHashMap<>());
        }
        current.put(parts[parts.length - 1], value);
    }

    private static boolean startsWith(String string1, String string2) {
        var normalized1 = string1.replaceAll("[-_]", "");
        var normalized2 = string2.replaceAll("[-_]", "");
        return normalized1.startsWith(normalized2);
    }

    public static String substring(String str, int beginIndex, int endIndex) {
        StringBuilder cleaned = new StringBuilder();
        for (char c : str.toCharArray()) {
            if (c != '-' && c != '_') {
                cleaned.append(c);
            }
        }

        return cleaned.substring(beginIndex, endIndex);
    }


    public static Map<String, Object> toNestedMap(MapPropertySource mapPropertySource, String prefix) {
        prefix = prefix.toLowerCase();
        Map<String, Object> nested = new LinkedHashMap<>();

        for (var e : mapPropertySource.getSource().entrySet()) {
            var key = e.getKey().toLowerCase().replaceAll("[-_]", "");
            if (!startsWith(key.toLowerCase(), prefix)) continue;
            var value = e.getValue();
            putNested(nested, substring(key, prefix.length(), key.replaceAll("[-_]", "").length()), value);
        }

        return nested;
    }

    @Bean
    public ConfigurationPropertiesBindHandlerAdvisor customBindHandlerAdvisor(@Lazy ObjectMapper objectMapper) {
        return bindHandler -> new AbstractBindHandler(bindHandler) {

            @Override
            public Object onFailure(ConfigurationPropertyName name, Bindable<?> target, BindContext context, Exception error) throws Exception {
                if (Stat.class.isAssignableFrom(target.getType().toClass())) {
                    for (var source : context.getSources()) {
                        if (source.getUnderlyingSource() instanceof MapPropertySource mapPropertySource) {
                            var properties = toNestedMap(mapPropertySource, name.toString());
                            var type = Stat.TYPE_MAP.get((String) properties.get("type"));
                            if (type == null) continue;
                            return objectMapper.convertValue(properties, type);
                        }
                    }
                }

                return super.onFailure(name, target, context, error);
            }
        };
    }

}
