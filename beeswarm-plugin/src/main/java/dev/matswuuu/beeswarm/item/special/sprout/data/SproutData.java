package dev.matswuuu.beeswarm.item.special.sprout.data;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.Block;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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
