package dev.matswuuu.beeswarm.glossary.provider;

import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.bee.service.BeeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeGlossaryPageProvider implements GlossaryPageProvider {

    BeeService beeService;

    @Override
    public String getPage() {
        return "bee";
    }

    @Override
    public Object[] preload() {
        var args = new ArrayList<>();
        for (var beeType : beeService.getBeeTypes()) {
            Collections.addAll(args,
                    beeType.name(),
                    beeType.rarity()
            );
        }
        return args.toArray();
    }

    @Override
    public Object[] load(String key) {
        var beeType = beeService.getBeeTypes().stream()
                .filter(v -> v.name().equals(key))
                .findFirst()
                .orElse(null);
        return new Object[]{beeType};
    }

}
