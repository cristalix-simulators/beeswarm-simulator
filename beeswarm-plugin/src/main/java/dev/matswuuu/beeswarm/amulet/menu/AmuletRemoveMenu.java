package dev.matswuuu.beeswarm.amulet.menu;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletConfiguration;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.payload.amulet.remove.OpenAmuletRemoveMenuPayload;
import dev.matswuuu.beeswarm.payload.item.change.OpenModifierChangeMenuPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletRemoveMenu {

    AmuletConfiguration amuletConfiguration;
    ItemService itemService;
    MessageService messageService;

    public void open(User gamePlayer) {
        var equipment = gamePlayer.getEquipment();
        var amulets = List.copyOf(gamePlayer.<Amulet>getItems(item ->
                item instanceof Amulet && !equipment.containsValue(item.getName())).values());
        var changeReward = new HashMap<String, Collection<AbstractItem>>();
        for (var e : amuletConfiguration.getChangeReward().entrySet()) {
            var amuletName = e.getKey();
            var items = e.getValue().entrySet().stream()
                    .map(v -> itemService.deserializeItem(v.getKey()).setAmount(v.getValue()))
                    .collect(Collectors.toSet());
            changeReward.put(amuletName, items);
        }

        var payload = new OpenAmuletRemoveMenuPayload(amulets, changeReward);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.AMULET_REMOVE_MENU_OPEN,
                payload, JsonMessageSerializer.class);
    }

}
