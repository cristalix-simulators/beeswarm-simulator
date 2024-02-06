package org.matswuuu.events;

import kotlin.Unit;
import me.func.mod.Anime;
import me.func.mod.events.VisualModLoadEvent;
import me.func.mod.ui.Glow;
import me.func.mod.ui.token.Token;
import me.func.mod.ui.token.TokenGroup;
import me.func.protocol.data.color.GlowColor;
import me.func.protocol.data.emoji.Emoji;
import me.func.protocol.world.GlowingPlace;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.matswuuu.Main;
import org.matswuuu.utils.Utils;
import org.matswuuu.hive.Hive;
import org.matswuuu.field.Field;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.item.shopItem.tool.Tool;
import org.matswuuu.user.User;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.event.PlayerWadaLoaded;
import ru.cristalix.wada.module.skills.ISkillsOverlay;
import ru.cristalix.wada.module.skills.SkillElement;

import static org.matswuuu.hive.Hive.convert;

public class PlayerListener implements Listener {
    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        World playerWorld = player.getWorld();
        World startWorld = Worlds.START.getWorld();

        if (playerWorld.equals(startWorld)) SlotManager.showAll();
        else SlotManager.hideAll();
    }

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        final Player player = event.getPlayer();

        User user = new User(player.getUniqueId());

        for (Treat treat : Treat.values()) {
            user.getItems().put(treat, 999_999);
        }

        event.allow();
    }

    @EventHandler
    public void onPlayerWadaLoaded(PlayerWadaLoaded event) {
        Player player = event.getPlayer();

        event.getPlayer().setGameMode(GameMode.ADVENTURE);
        event.getPlayer().setAllowFlight(true);

        ISkillsOverlay skillsOverlay = Wada.get().getSkillsOverlay();
        SkillElement skill = skillsOverlay.createSkill("textures/blocks/stone.png", "M");
        skill.show(player);
    }

    @EventHandler
    public void onVisualModLoad(VisualModLoadEvent event) {
        final Player player = event.getPlayer();
        final User user = User.getUser(player);

        Anime.tooltipRender(player, true);

        GlowingPlace place = Glow.addPlace(
                GlowColor.GREEN_LIGHT,
                -10.5,
                102,
                17.5,
                (p -> {
                    convert(p);
                    return null;
                })
        );

        Glow.showPlace(player, place);
    }

    @EventHandler
    public void onBeeSwarmLoaded(PlayerBeeSwarmLoaded event) {
        Player player = event.getPlayer();;

        World world = Worlds.START.getWorld();
        Location loc1 = new Location(world, -9, 101, 14);
        Location loc2 = new Location(world, -13, 109, 14);

        Utils.getVolume(loc1, loc2).forEach(b ->
                SlotManager.createSlot(b.getX(), b.getY(), b.getZ(), player)
        );
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        event.setCancelled(true);

        Player player = event.getPlayer();
        Block block = event.getBlock();
        User user = User.getUser(player);

        FlowerBlock fb = Field.getBlock(block);
        if (fb != null) fb.decrease();

        Tool tool = (Tool) user.getEquipment().get(User.Equipment.TOOL);
        player.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, 100, 1, true, false));
        tool.dig(user, block);
    }
}
