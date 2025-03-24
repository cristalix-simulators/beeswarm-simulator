package dev.matswuuu.beeswarm.mod.listener.amulet.upgrade;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.amulet.element.upgrade.UpgradeAmuletScreen;
import dev.matswuuu.beeswarm.mod.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.event.element.GuiScreenCloseEvent;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletUpgradeScreenUpdateMessageListener
        implements MessageListener<AdvancedByteBuf> {

    AmuletService amuletService;
    ItemService itemService;
    DynamicElementService dynamicElementService;

    private Map<String, Long> getItems() {
        return itemService.getItemMap().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getAmount()));
    }

    private void openScreen(Amulet amulet) {
        val amulets = amuletService.getAmulets().values();
        val screen = new UpgradeAmuletScreen(getItems(), amulets);
        screen.registerEvent(GuiScreenCloseEvent.class, event ->
                dynamicElementService.removeUpdatingElement(screen)
        );
        dynamicElementService.addUpdatingElement(screen);
        screen.onUpdate(amulet);
        screen.open();
    }

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.AMULET_UPGRADE_SCREEN_UPDATE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf source) {
        val amuletType = source.readString();
        val amulet = amuletService.getAmulet(amuletType);
        val upgradeItems = source.readMap(String.class, Long.class);
        amulet.setUpgradeItems(upgradeItems);

        if (Enginex.getCurrentScreen() == null) {
            openScreen(amulet);
        } else {
            dynamicElementService.onUpdate(UpgradeAmuletScreen.ID, amulet);
        }
    }

}
