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
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Component
public class PlayerCollectBearMorphTokenListener {

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BearMorphAbility> event) {
        var user = event.getGamePlayer();
        var container = (MorphingBearEffectContainer) event.getToken().getContainer();

        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_TOKEN_BEAR_MORPH, user,
                container.getBear().skin(),
                (int) (container.getDuration() / 1_000L)
        );
        new UserEffectStartEvent<>(user, container).callEvent();
    }

}
