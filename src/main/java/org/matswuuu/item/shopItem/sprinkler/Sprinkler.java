package org.matswuuu.item.shopItem.sprinkler;

import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.Main;
import org.matswuuu.Shop;
import org.matswuuu.field.Field;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.user.Badge;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public enum Sprinkler implements ShopItem {
    BASIC("Обычный", "При посадке в землю близлежащие цветы быстрее отрастают",
            1_111_111, 1, 4, 1, 5,
            Badge.CADET, Material.SPRUCE_FENCE, -14, 101, 16, 180),
    SILVER("Серебряный", "Два разбрызгивателя, которые срабатывают быстрее",
            22_222_222L, 2, 6, 1, 4,
            Badge.HOTSHOT, Material.BIRCH_FENCE, -14, 101, 16, 180),
    GOLDEN("Золотой", "Три великолепных разбрызгивателя с огромным радиусом действия",
            333_333_333L, 3, 8, 2, 4,
            Badge.ACE, Material.JUNGLE_FENCE, -14, 101, 16, 180),
    DIAMOND("Алмазный", "Четыре усовершенствованных разбрызгивателя из прочного искусственного алмаза",
            4_444_444_444L, 4, 10, 2, 3,
            Badge.MASTER, Material.DARK_OAK_FENCE, -14, 101, 16, 180),
    EMERALD("Изумрудный", "Самый лучший разбрызгиватель. Никто не знает, как это работает и откуда оно взялось",
            55_555_555_555L, 1, 14, 3, 1,
            Badge.GRANDMASTER, Material.ACACIA_FENCE, -14, 101, 16, 180)
    ;

    private final String name;
    private final String description;
    private final long price;
    private final int count;
    private final int radius;
    private final int power;
    private final int rate;
    private final Badge badge;
    private final Material material;
    private final Location location; // локация для показа предмета

    private final Shop shop = Shop.SPRINKLER_SHOP;

    private final HashMap<User, CopyOnWriteArrayList<Block>> active = new HashMap<>();

    Sprinkler(String name, String description, long price, int count, int radius, int power, int rate,
              Badge badge, Material material, int x, int y, int z, int yaw) {
        this.name = name + "\n§lразбрызгиватель";
        this.description = description;
        this.price = price;
        this.count = count;
        this.radius = radius;
        this.power = power;
        this.rate = rate;
        this.badge = badge;
        this.material = material;

        location = new Location(shop.getWorlds().getWorld(), x - 0.5, y, z - 0.5, yaw, 0);

        shop.getItems().add(this);
        new Updater().runTaskTimer(Main.getInstance(), 0, rate * 20L);
    }

    public static void use(Player player, ModTransfer data) {
        User user = User.getUser(player);
        Sprinkler sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);

        if (sprinkler == null) {
            Anime.killboardMessage(player, "§cУ Вас нет разбрызгивателя");
            return;
        }

        Location pLoc = player.getLocation();
        Block block = pLoc.getBlock();
        FlowerBlock fb = Field.getBlock(pLoc.clone().add(0, -1, 0).getBlock());

        if (fb == null) {
            Anime.killboardMessage(player, "§cВы должны находиться на полe");
            return;
        }

        if (sprinkler.getActive().containsKey(user)) {
            val sprinklers = sprinkler.getActive().get(user);

            for (Block b : sprinklers) {
                if (b.getLocation().distanceSquared(block.getLocation()) < 49) {
                    Anime.killboardMessage(player, "§cСлишком близко!");
                    return;
                }
            }

            if (sprinklers.size() == sprinkler.getCount()) sprinkler.remove(sprinklers.get(0), user);
            sprinklers.add(block);
        } else {
            sprinkler.getActive().put(user, new CopyOnWriteArrayList<Block>(){{
                add(block);
            }});
        }

        Anime.killboardMessage(player, "§aВы установили разбрызгиватель!");
        block.setType(sprinkler.getMaterial());
    }

    @Override
    public void equip(User user) {
        user.getEquipment().put(User.Equipment.SPRINKLER, this);
    }

    @Override
    public void unequip(User user) {}

    private void remove(Block block, User user) {
        val sprinklers = active.get(user);
        sprinklers.remove(block);
        block.setType(Material.AIR);
    }

    public void removeAll(User user) {
        if (!active.containsKey(user)) return;

        for (Block block : active.get(user)) remove(block, user);

        active.remove(user);
    }

    private class Updater extends BukkitRunnable {
        @Override
        public void run() {
            active.values().forEach(blocks -> blocks.forEach(sprinkler -> {
                Block mid = sprinkler.getLocation().getBlock();
                Location loc1 = mid.getRelative(radius,-1, radius).getLocation();
                Location loc2 = mid.getRelative(-radius,-1, -radius).getLocation();

                Utils.getVolume(loc1, loc2).forEach(l -> {
                    FlowerBlock fb = Field.getBlock(l.getBlock());

                    if (fb != null) {
                        Bukkit.getOnlinePlayers().forEach(p -> {
                            if (l.getWorld().equals(p.getWorld())) {
                                new ModTransfer()
                                        .writeInt(l.getBlockX())
                                        .writeInt(l.getBlockY())
                                        .writeInt(l.getBlockZ())
                                        .send("beeswarm:particle_s");
                            }
                        });

                        fb.increase();
                    }
                });
            }));
        }
    }
}
