package org.matswuuu.command.other;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.user.CooldownManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.world.WorldManager;
import ru.cristalix.core.tide.ITideService;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class HidePlayersCommand extends AbstractCommand {

    Map<UUID, Boolean> states = new HashMap<>();
    BeeSwarmPlugin beeSwarm;
    UserRepository userRepository;
    CooldownManager cooldownManager;
    ITideService tideService;

    @Inject
    public HidePlayersCommand(CommandHandler handler, BeeSwarmPlugin beeSwarm,
                              UserRepository userRepository, CooldownManager cooldownManager,
                              ITideService tideService) {
        super("hideplayers", 3, TimeUnit.SECONDS, handler);
        this.beeSwarm = beeSwarm;
        this.userRepository = userRepository;
        this.cooldownManager = cooldownManager;
        this.tideService = tideService;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        User user = player.getBungeePlayer();
        val actionId = "hide";
        if (cooldownManager.isOnCooldown(user, actionId)) return false;

        val uuid = user.getUuid();
        val state = states.containsKey(uuid) && !states.get(uuid);
        states.put(uuid, state);

        player.sendMessage(new TranslatableComponent(state ? "beeswarm.playershiden" : "beeswarm.playersshown"));
        execute(player, state);

        cooldownManager.cooldown(user, actionId, TimeUnit.SECONDS, 3, false);

        return false;
    }

    private void execute(Player player, boolean state) {
        for (val p : userRepository.getOnlinePlayers()) {
            if (state) player.hidePlayer(beeSwarm, p);
            else if (!tideService.isVanished(p.getUniqueId())) player.showPlayer(beeSwarm, p);
        }
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        for (val e : states.entrySet())
            execute(Bukkit.getPlayer(e.getKey()), e.getValue());
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getUuid();

        states.remove(uuid);
    }

}
