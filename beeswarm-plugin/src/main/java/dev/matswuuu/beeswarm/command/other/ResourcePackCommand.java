package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.resourcepack.ResourcePackManager;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = {"resourcepack", "rp"},
        description = ""
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ResourcePackCommand {

    ResourcePackManager resourcePackManager;

    @Cooldown(value = 5, id = "resource-pack-command")
    @CommandHandler
    public void execute(@Sender Player player) {
        resourcePackManager.setResourcePack(player);
    }

}
