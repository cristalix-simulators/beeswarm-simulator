package dev.matswuuu.beeswarm;

import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.SneakyThrows;
import net.md_5.bungee.api.chat.*;
import net.minecraft.server.v1_12_R1.EntityArmorStand;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@Component
public class TestRe {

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

    @SneakyThrows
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
