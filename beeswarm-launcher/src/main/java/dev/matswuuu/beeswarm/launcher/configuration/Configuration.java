package dev.matswuuu.beeswarm.launcher.configuration;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public record Configuration(String directory,
                            Set<Integer> deathlessRealms,
                            Duration restartPeriod,
                            boolean disableServiceWithServer,
                            int jdk,
                            Environment environment) {

    /**
     * @return Абсолютный путь до sh скрипта для запуска jar
     */
    public String getRunJarScriptFile() {
        return "%s/jdk%s.sh".formatted(directory, jdk);
    }

    /**
     * @return Все REALM_TYPE, указанные в конфиге
     */
    public Set<String> getRealmTypes() {
        return getRealms().stream()
                .map(r -> (String) r.get("REALM_TYPE"))
                .collect(Collectors.toSet());
    }

    /**
     * @return Список переменных для сервера и сервиса.
     * Первым будет сервис, если он указан в конфиге
     */
    public List<Map<String, Object>> getRealms() {
        var serviceVariables = environment.getOrDefault("service", List.of());
        var serverVariables = environment.getOrDefault("server", List.of());

        return new ArrayList<>(){{
            addAll(serviceVariables);
            addAll(serverVariables);
        }};
    }

}
