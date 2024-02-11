package org.matswuuu.field;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.val;
import net.minecraft.server.v1_12_R1.BlockPosition;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.Worlds;

import java.util.*;

@Getter
public enum Field {
    SUNFLOWER(
            "Подсолнечное",
            Worlds.START,
            new int[]{-3, 101, 9},
            new int[]{-9, 101, 3},
            0,
            new HashMap<FlowerColor, Integer>() {{
                put(FlowerColor.WHITE, 68);
                put(FlowerColor.RED, 17);
                put(FlowerColor.BLUE, 15);
            }}
    ),
    DANDELION(
            "Одуванчиковое",
            Worlds.START,
            new int[]{-19, 101, 9},
            new int[]{-25, 101, 3},
            0,
            new HashMap<FlowerColor, Integer>() {{
                put(FlowerColor.WHITE, 85);
                put(FlowerColor.RED, 10);
                put(FlowerColor.BLUE, 5);
            }}
    ),
    MUSHROOM(
            "Грибное",
            Worlds.START,
            new int[]{-11, 101, 9},
            new int[]{-17, 101, 3},
            0,
            new HashMap<FlowerColor, Integer>() {{
                put(FlowerColor.WHITE, 31);
                put(FlowerColor.RED, 69);
                put(FlowerColor.BLUE, 0);
            }},
            new ArrayList<Integer>()
    ),
    ;

    private final String name;
    private final int[] pos1;
    private final int[] pos2;
    private final int value;
    private final HashMap<FlowerColor, Integer> colors;
    private ArrayList<Integer> mobs;

    private final Set<FlowerBlock> area = new HashSet<>();

    Field(String name, Worlds worlds, int[] pos1, int[] pos2, int flowerValue,
          HashMap<FlowerColor, Integer> colors) {
        this.name = name;
        this.pos1 = pos1;
        this.pos2 = pos2;
        this.value = flowerValue;
        this.colors = colors;
        this.mobs = new ArrayList<>();

        World world = worlds.getWorld();
        Location loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
        Location loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);

        List<Map.Entry<FlowerColor, Integer>> list = new ArrayList<>(colors.entrySet());
        list.sort(Comparator.comparingInt(Map.Entry::getValue));

        Random random = new Random();

        Utils.getVolume(loc1, loc2).forEach( l -> {
            FlowerColor color = null;

            while (color == null) {
                for (Map.Entry<FlowerColor, Integer> entry : list) {
                    int value = entry.getValue();
                    int chance = random.nextInt(100);

                    if (chance <= value) {
                        color = entry.getKey();
                        break;
                    }
                }
            }

            area.add(new FlowerBlock(l.getBlock(), color, value, this));

            val nmsWorld = ((CraftWorld) world).getHandle();
            val bp = new BlockPosition(l.getBlockX(), l.getBlockY(), l.getBlockZ());
            val ibd = net.minecraft.server.v1_12_R1.Block.getByCombinedId(35 + (color.ids[flowerValue] << 12));

            nmsWorld.setTypeAndData(bp, ibd, 2);
        });
    }

    Field(String name, Worlds worlds, int[] pos1, int[] pos2, int flowerValue,
          HashMap<FlowerColor, Integer> colors, ArrayList<Integer> mobs) {
        this(name, worlds, pos1, pos2, flowerValue, colors);
        this.mobs = mobs;
    }

    public static FlowerBlock getBlock(Block block) {
        for (Field f : values()) {
            for (FlowerBlock fb : f.getArea()) {
                if (fb.getBlock().equals(block)) return fb;
            }
        }
        return null;
    }

    public static Field getField(Block block) {
        for (Field f : values()) {
            for (FlowerBlock fb : f.getArea()) {
                if (fb.getBlock().equals(block)) return f;
            }
        }
        return null;
    }

    @Getter
    @AllArgsConstructor
    public enum FlowerColor {
        RED(new int[]{0, 1, 2}),
        BLUE(new int[]{3, 4, 5}),
        WHITE(new int[]{6, 7, 8});

        private final int[] ids;
    }
    public static class Updater extends BukkitRunnable {
        @Override
        public void run() {
            try {
                for (Field field : Field.values()) {
                    field.getArea().forEach(FlowerBlock::increase);
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        }
    }
}
