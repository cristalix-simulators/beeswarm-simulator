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
        return environment.stream()
                .flatMap(realm -> realm.subRealms().stream())
                .map(subRealm -> (String) subRealm.variables().get("REALM_TYPE"))
                .collect(Collectors.toSet());
    }

    /**
     * @return Список переменных для сервера и сервиса.
     * Первым будет сервис, если он указан в конфиге
     */
    public List<SubRealm> getAllSubRealms() {
        return environment.stream()
                .flatMap(realm -> realm.subRealms().stream())
                .toList();
    }

}
