package dev.matswuuu.beeswarm;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.*;
import net.minecraft.server.v1_12_R1.Chunk;
import net.minecraft.server.v1_12_R1.WorldNBTStorage;
import net.minecraft.server.v1_12_R1.WorldServer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.realm.RealmStatus;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TestRe {

    IRealmService realmService;

    @PostConstruct
    public void a() {
        PaperConfig.enableWorldSave = false;
        Bukkit.getWorlds().forEach(world -> ((CraftWorld) world).getHandle().fullSavingDisabled = true);

        var info = realmService.getCurrentRealmInfo();
        info.setGroupName("BeeSwarm");
        info.setReadableName("BeeSwarm #%s".formatted(info.getRealmId().getId()));
        info.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        info.setMaxPlayers(100);
        info.setExtraSlots(15);
        info.setLobbyFallback(RealmId.of("BSSQ", 1));
        info.setSaveRealm(RealmId.of("BSSQ", 1));
    }

    private BaseComponent createLinkComponent(String text, String url) {
        var message = new TextComponent(text);
        message.setClickEvent(
                new ClickEvent(ClickEvent.Action.OPEN_URL, url));
        message.setHoverEvent(
                new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Кликните, чтобы перейти").create()));
        return message;
    }

    private void send(Player player) {
        var comp = new ComponentBuilder("")
                .append(new TextComponent("\n   \uE33B §7Следите за новостями в:"))
                .append(createLinkComponent("\n   \uE0E2 §7TG §6https://t.me/cristalixbeeswarm", "https://t.me/cristalixbeeswarm"))
                .append(createLinkComponent("\n   \uE0E4 §7Discord §6https://discord.gg/7MWRVKXbRY", "https://discord.gg/7MWRVKXbRY"))
                .append(new TextComponent("\n"))
                .create();
        player.sendMessage(comp);
    }

    @GenericEventHandler
    public void msg(PlayerJoinEvent event) {
        send(event.getPlayer());
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    public void b() {
        for (var p : Bukkit.getOnlinePlayers())
            send(p);
    }

}
