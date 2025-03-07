package dev.matswuuu.beeswarm.user.data;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum Equipment {
    HAT(Material.CHAINMAIL_HELMET),
    BAG(Material.CHAINMAIL_CHESTPLATE),
    BELT(Material.CHAINMAIL_LEGGINGS),
    BOOTS(Material.CHAINMAIL_BOOTS),
    TOOL(Material.WOOD_SPADE),
    SPRINKLER(Material.CLAY_BALL);

    Material material;
}