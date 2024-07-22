package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

import java.util.UUID;

public record SprinklerData(UUID uuid, Block block, Entity entity) {
}
