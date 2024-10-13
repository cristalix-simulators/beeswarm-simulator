package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import com.mojang.authlib.properties.Property;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.bootstarter.plugin.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.CraftServer;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.ping.BukkitPingService;
import ru.cristalix.core.tinyprotocol.ProtocolInjector;
import ru.cristalix.core.util.ProfileUtil;
import ru.cristalix.core.util.UtilLang;
import ru.cristalix.core.util.UtilLegacy;
import ru.cristalix.core.util.UtilPlayer;
import ru.cristalix.wada.util.PlayerProfileUtil;

import java.util.*;

@Component
@SuppressWarnings("deprecation")
public class PlayerCollectBearMorphTokenListener {

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BearMorphAbility> event) {
        var user = event.getGamePlayer();
        var container = (MorphingBearEffectContainer) event.getToken().getContainer();
        var effectStartEvent = new UserEffectStartEvent<>(user, container);
        effectStartEvent.callEvent();

        if (!effectStartEvent.isCancelled()) {
            var player = event.getPlayer();
            var profile = PlayerUtil.setSkin(player,
                    Utils.getPngStorageUrl("entity/bear/" + container.getBear().skin()));
            PlayerUtil.getEntity(player).setProfile(profile.getGameProfile());
            player.updateProfile();
        }
    }

    @GenericEventHandler
    public void onUserEffectEnd(UserEffectEndEvent<MorphingBearEffectContainer> event) {
        var player = event.getPlayer();
        var profile = PlayerUtil.setOriginalSkin(player);
        PlayerUtil.getEntity(player).setProfile(profile.getGameProfile());
        player.updateProfile();
    }

}
