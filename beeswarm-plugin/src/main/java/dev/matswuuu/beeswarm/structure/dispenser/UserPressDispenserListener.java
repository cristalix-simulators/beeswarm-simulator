package dev.matswuuu.beeswarm.structure.dispenser;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.structure.StructureManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ConfigurationProperties("structure")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserPressDispenserListener implements Listener {

    StructureManager structureManager;
    UserRepository userRepository;

    @NonFinal
    List<Dispenser> dispensers;

    @PostConstruct
    public void init() {
        for (var dispenser : dispensers)
            structureManager.createStructure(dispenser);
    }

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<Dispenser> event) {
        var user = event.getGamePlayer();

        var itemComponents = new ArrayList<BaseComponent>();
        for (var e : event.getStructure().getItems().entrySet()) {
            var amount = e.getValue();
            var item = userRepository.changeItemAmount(user, e.getKey(), amount);

            itemComponents.add(new TranslatableComponent(
                    I18n.of("beeswarm.structure.dispenser.item", item.getLocalizedName(), amount))
            );
        }

        var components = new ComponentBuilder(new TranslatableComponent("beeswarm.structure.dispenser.got-items"))
                .append(itemComponents.toArray(BaseComponent[]::new))
                .create();
        user.getPlayer().sendMessage(components);
    }

}
