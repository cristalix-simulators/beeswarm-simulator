package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OpenBeeGlossaryScreenCommand {

//    BeeGlossaryManager beeGlossaryManager;

    @Cooldown(value = 3, id = "glossary-bee-screen")
    public void execute(@Sender Player sender) {
//        beeGlossaryManager.loadGlossary(sender);
    }

}
