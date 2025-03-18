package dev.matswuuu.beeswarm.structure;

import dev.matswuuu.beeswarm.security.BeeProtected;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public abstract class Structure implements BeeProtected {

    String name;
    String id;
    String answer;
    Location location;
    long cooldown;

    @Override
    public int getBeesRequired() {
        return 0;
    }

}
