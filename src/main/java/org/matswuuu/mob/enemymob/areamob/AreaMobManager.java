package org.matswuuu.mob.enemymob.areamob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.j2objc.annotations.Property;
import com.mojang.authlib.GameProfile;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.material.MaterialData;
import org.matswuuu.event.mob.EnemyMobKillUserEvent;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.event.mob.UserEnemyMobDespawnEvent;
import org.matswuuu.event.mob.UserEnemyMobSpawnEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.PlayerProfileUtil;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.UUID;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class AreaMobManager implements Manager {

    UserRepository userRepository;
    ItemManager itemManager;
    EnemyMobManager enemyMobManager;

    @SuppressWarnings("deprecation")
    @EventHandler
    public void onUserEnemyMobSpawn(UserEnemyMobSpawnEvent event) {
        if (!(event.getMob() instanceof AreaMob mob)) return;

        val user = event.getUser();
        val x = event.getX();
        val y = event.getY();
        val z = event.getZ();

        var name = mob.getName();
        name = name.substring(0, name.length() - 2);
        val url = "https://storage.c7x.dev/matswuuu/beeswarm/textures/entity/" + name + ".png";

        val texture = new ItemStack(Material.SKULL_ITEM, 1, (short) 1, (byte) SkullType.PLAYER.ordinal());
        val skullMeta = (SkullMeta) texture.getItemMeta();
        skullMeta.setPlayerProfile(PlayerProfileUtil.makeProfileWithSkin(url));
        texture.setItemMeta(skullMeta);

        enemyMobManager.addTargetMob(user, mob);

        new AdvancedModTransfer()
                .writeUUID(mob.getUuid())
                .writeItem(texture)
                .writeInt(x)
                .writeInt(y)
                .writeInt(z)
                .writeInt(mob.getMaxHealth())
                .writeInt(mob.getDespawnRadius())
                .writeDouble(mob.getSpeed())
                .writeFloat(mob.getWidth())
                .writeFloat(mob.getHeight())
                .send("bss:create_field_mob", user);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        for (val mob : user.getMobs().values())
            if (mob.isAlive() && mob instanceof AreaMob)
                new UserEnemyMobDespawnEvent(user, mob).callEvent();
    }

    @EventHandler
    private void onUserEnemyMobDespawn(UserEnemyMobDespawnEvent event) {
        if (!(event.getMob() instanceof AreaMob fieldMob)) return;
        fieldMob.restore();
    }

    @EventHandler
    private void onEnemyMobKillUserEvent(EnemyMobKillUserEvent event) {
        if (!(event.getMob() instanceof AreaMob fieldMob)) return;
        fieldMob.restore();
    }

    @EventHandler
    private void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof AreaMob fieldMob)) return;

        fieldMob.setAlive(false);
        val user = event.getUser();
        userRepository.changeHoneyAmount(user, fieldMob.getHoneyReward());

        val rewards = new HashSet<EnemyMob.ItemReward>();
        val itemReward = fieldMob.getItemReward();
        val size = itemReward.size();
        for (int i = 0; i < size / 3 * 2; i++)
            rewards.add(itemReward.get());

        val random = new Random();
        val components = new ArrayList<BaseComponent>();
        for (val i : rewards) {
            val min = i.min();
            val max = i.max();
            val amount = min >= max ? max : random.nextInt(min, max);
            val item = itemManager.getItem(i.itemName());

            userRepository.changeItemAmount(user, item, amount);
            components.add(new TranslatableComponent(
                    I18n.of(item.getLocalizedName(), I18n.of("beeswarm.util.amount", amount))));
        }

        val component = new TranslatableComponent("beeswarm.mob.enemy.defeated");
        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                components.toArray(BaseComponent[]::new)));

        user.getPlayer().sendMessage(component);
    }

}
