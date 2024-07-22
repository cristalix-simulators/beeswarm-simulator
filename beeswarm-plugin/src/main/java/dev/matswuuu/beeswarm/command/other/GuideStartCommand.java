package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.guide.GuideManager;
import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.guidestart")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GuideStartCommand implements CommandListener {

    GuideManager guideManager;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(Player sender) {
        guideManager.start(sender, 0);
        return true;
    }

}
