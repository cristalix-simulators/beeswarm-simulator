package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.guide.GuideManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = "guide",
        description = "beeswarm.command.guide.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GuideStartCommand {

    GuideManager guideManager;

    @Cooldown(value = 3, id = "guide")
    @CommandHandler
    public void execute(@Sender User sender) {
        sender.setGuideIndex(0);
        guideManager.start(sender.getPlayer(), 0);
    }

}
