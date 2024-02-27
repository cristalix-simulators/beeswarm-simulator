package org.matswuuu.field;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.val;
import net.minecraft.server.v1_12_R1.BlockPosition;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Thread;
import org.matswuuu.utils.Utils;
import org.matswuuu.structures.Worlds;

import java.util.*;

@Getter
public enum Field {
    SUNFLOWER(
            "Подсолнечное",
            FieldColor.OTHER,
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
            FieldColor.OTHER,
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
            FieldColor.RED,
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
    private final FieldColor fieldColor;
    private final Worlds worlds;
    private final int[] pos1;
    private final int[] pos2;
    private final int value;
    private final HashMap<FlowerColor, Integer> colors;
    private ArrayList<Integer> mobs;

    private final Set<FlowerBlock> area = new HashSet<>();

    Field(String name, FieldColor fieldColor, Worlds worlds, int[] pos1, int[] pos2, int flowerValue,
          HashMap<FlowerColor, Integer> colors) {
        this.name = name;
        this.fieldColor = fieldColor;
        this.worlds = worlds;
        this.pos1 = pos1;
        this.pos2 = pos2;
        this.value = flowerValue;
        this.colors = colors;
        this.mobs = new ArrayList<>();

        val world = worlds.getWorld();
        val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
        val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);

        val list = new ArrayList<>(colors.entrySet());
        list.sort(Comparator.comparingInt(Map.Entry::getValue));

        val random = new Random();

        Utils.getVolume(loc1, loc2).forEach( l -> {
            FlowerColor color = null;

            while (color == null) {
                for (val entry : list) {
                    int value = entry.getValue();
                    int chance = random.nextInt(100);

                    if (chance <= value) {
                        color = entry.getKey();
                        break;
                    }
                }
            }

            area.add(new FlowerBlock(world, l.getBlockX(), l.getBlockY(), l.getBlockZ(), color, value, this));

            val nmsWorld = ((CraftWorld) world).getHandle();
            val bp = new BlockPosition(l.getBlockX(), l.getBlockY(), l.getBlockZ());
            val ibd = net.minecraft.server.v1_12_R1.Block.getByCombinedId(35 + (color.ids[flowerValue] << 12));

            nmsWorld.setTypeAndData(bp, ibd, 2);
        });
    }

    Field(String name, FieldColor fieldColor, Worlds worlds, int[] pos1, int[] pos2, int flowerValue,
          HashMap<FlowerColor, Integer> colors, ArrayList<Integer> mobs) {
        this(name, fieldColor, worlds, pos1, pos2, flowerValue, colors);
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

    public static Location getMid(Block block) {
        val field = getField(block);
        if (field == null) return null;

        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        val x = (pos1[0] + pos2[0]) / 2;
        val z = (pos1[2] + pos2[2]) / 2;

        return new Location(field.getWorlds().getWorld(), x, pos1[1], z);
    }

    public static Location getMid(Location loc) {
        return getMid(loc.getBlock());
    }

    @Getter
    public enum FieldColor {
        RED,
        BLUE,
        OTHER
    }

    @Getter
    @AllArgsConstructor
    public enum FlowerColor {
        RED(new int[]{0, 1, 2}),
        BLUE(new int[]{3, 4, 5}),
        WHITE(new int[]{6, 7, 8});

        private final int[] ids;
    }

    @Thread(period = 20 * 3)
    public static class Updater extends BukkitRunnable {
        @Override
        public void run() {
            for (val field : Field.values()) {
                field.getArea().forEach(FlowerBlock::increase);
            }
        }
    }
}
