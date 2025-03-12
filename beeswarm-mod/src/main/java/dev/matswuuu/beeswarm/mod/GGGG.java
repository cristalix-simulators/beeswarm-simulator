package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.screen.amulet.upgrade.UpgradeAmuletScreen;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.item.Item;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.ArrayList;

@Component
public class GGGG implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
            val stats = new ArrayList<Stat>();
            val stat = Stat.builder()
                    .countable(false)
                    .value(13)
                    .name("POLLEN")
                    .build();
            stats.add(stat);
            stats.add(stat);
            stats.add(stat);
            stats.add(stat);
            stats.add(stat);
            val texture = ItemBuilder.builder(Item.of(337))
                    .tagInfo("beeswarm", "moon-amulet")
                    .get();

            val amulet = Amulet.builder()
                    .type("MOON")
                    .name("moon-amulet")
                    .receivedTime(System.currentTimeMillis())
                    .stats(stats)
                    .index(1)
                    .texture(texture)
                    .build();
//            new UpgradeAmuletScreen(amulet).open();
        });
    }

}
