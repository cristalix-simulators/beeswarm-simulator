package dev.matswuuu.beeswarm.mod.player.data;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.lwjgl.Sys;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PlayerData {

    long vipUntil;

    public boolean isVip() {
        return vipUntil > System.currentTimeMillis();
    }

}
