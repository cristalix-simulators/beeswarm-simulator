package dev.matswuuu.beeswarm.command;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import net.md_5.bungee.api.chat.*;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(
        aliases = {"links", "discord", "ds", "telegram", "tg", "tgk"}
)
@Component
public class SocialLindCommand {

    private static final String PERMISSION = "beeswarm.admin.send-links";

    private BaseComponent getLinkComponent(String text, String url) {
        var message = new TranslatableComponent(text);
        var openComponent = new TranslatableComponent(I18N.BEESWARM_CHAT_SOCIAL_OPEN_URL);
        message.setClickEvent(
                new ClickEvent(ClickEvent.Action.OPEN_URL, url));
        message.setHoverEvent(
                new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{openComponent}));
        return message;
    }

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @DefaultValue @Completer(PlayerCompleterHandler.class) Player target) {
        var component = new ComponentBuilder(new TranslatableComponent(I18N.BEESWARM_CHAT_SOCIAL_FOLLOW_SOCIALS))
                .append(getLinkComponent(I18N.BEESWARM_CHAT_SOCIAL_DISCORD, "https://discord.gg/7MWRVKXbRY"))
                .append(getLinkComponent(I18N.BEESWARM_CHAT_SOCIAL_TELEGRAM, "https://t.me/cristalixbeeswarm"))
                .append(new TextComponent("\n"))
                .create();

        if (sender.hasPermission(PERMISSION) && target != null) {
            target.sendMessage(component);
        } else {
            sender.sendMessage(component);
        }
    }

}
