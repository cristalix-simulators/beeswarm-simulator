package dev.matswuuu.beeswarm.bear;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.BukkitCorePlugin;
import ru.cristalix.core.internal.SharedBukkitInternals;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBear {

    String name;
    String localizedName;

    protected AbstractBear(String name, String localizedName) {
        this.name = name;
        this.localizedName = localizedName == null ?
                I18NPattern.NPC_NAME_PATTERN.formatted(name) : localizedName;
    }

    abstract public List<String> getQuestNames();

}
