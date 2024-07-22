package dev.matswuuu.beeswarm.structures;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class StructureConfiguration {

    @Bean
    public Map<Class<? extends Structure>, StructureExecutor<Structure>> structureExecutors(
            Set<StructureExecutor<Structure>> executors) {
        return executors.stream()
                .collect(Collectors.toMap(StructureExecutor::getStructureClass, e -> e));
    }

}
