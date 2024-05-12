package org.matswuuu.item.special.sprout;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.Block;
import org.matswuuu.field.Field;
import org.matswuuu.user.User;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutData {

    long timeCreated = System.currentTimeMillis();
    Map<UUID, Long> collected = new HashMap<>();
    UUID owner;
    Collection<Block> blocks;
    long required;
    WorldText worldText;

}
