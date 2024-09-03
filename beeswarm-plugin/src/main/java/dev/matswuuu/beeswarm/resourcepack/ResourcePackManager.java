package dev.matswuuu.beeswarm.resourcepack;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FileUtils;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.net.URI;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ResourcePackManager {

    @Value("${resourcePack.url}")
    @Setter
    String url;
    String hash;

    @SneakyThrows
    @PostConstruct
    public void loadResourcePack() {
        var file = new File("resource-pack");
        FileUtils.copyURLToFile(
                new URI(url).toURL(),
                file,
                5_000,
                5_000
        );
        hash = DigestUtils.sha1Hex(new FileInputStream(file));
        log.info("Resource pack hash: {}", hash);
    }

    public void setResourcePack(Player player) {
        player.setResourcePack(url, hash);
    }

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        setResourcePack(event.getPlayer());
    }

}
