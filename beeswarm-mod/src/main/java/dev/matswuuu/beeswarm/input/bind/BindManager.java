package dev.matswuuu.beeswarm.input.bind;

import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import dev.matswuuu.sprukkit.badge.BadgeScreen;
import dev.matswuuu.sprukkit.hud.world.WorldSelection;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.inventory.InventoryManager;
import dev.matswuuu.sprukkit.badge.BadgeManager;
import dev.matswuuu.sprukkit.inventory.InventoryScreen;
import dev.matswuuu.sprukkit.particle.sprinkler.SprinklerManager;
import dev.matswuuu.sprukkit.quest.QuestManager;
import dev.matswuuu.sprukkit.quest.QuestScreen;
import dev.matswuuu.sprukkit.shop.singleshop.SingleShopManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.Utils;
import dev.matswuuu.sprukkit.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BindManager implements InitializableManager {

    Set<AbstractBind> binds = new HashSet<>();
    HorizontalLayout layout = new HorizontalLayout(10)
            .setPos(new V3(0, -10))
            .setOriginAndAlign(Relative.BOTTOM);
    InventoryManager inventoryManager;
    SingleShopManager singleShopManager;
    BadgeManager badgeManager;
    QuestManager questManager;

    @NonFinal
    long last;

    @Override
    public void initialize() {
        Overlay.add(layout);

        createBind("E", InventoryScreen.key, "inventory",
                (e) -> inventoryManager.openInventory());
        createBind("1", WorldSelection.key, "worlds",
                (e) -> new AdvancedModTransfer().send("bss:update_worlds"));
        createBind("2", QuestScreen.key, "quests",
                (e) -> questManager.open());
        createBind("3", BadgeScreen.key, "badges",
                (e) -> badgeManager.open());
        createBind("4", SprinklerManager.key, "sprinkler",
                (e) -> Utils.sendCommand("placesprinkler"));

        Enginex.registerEvent(KeyPress.class, event -> {
            val key = event.getKey();

            if (key == Keyboard.KEY_B) {
                singleShopManager.open();
                return;
            }

            for (val bind : binds) {
                if (bind.getKey() == key) {
                    val current = System.currentTimeMillis();
                    if (current - last < 1_500) return;
                    last = current;

                    bind.getConsumer().accept(bind);
                }
            }
        });

        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (!(event.getScreen() instanceof InventorySurvivalScreen) ||
                    Enginex.getPlayer().isCreative()) return;

            event.setCancelled(true);
            inventoryManager.openInventory();
        });
    }

    private void createBind(String keyName, int key, String imagePath,
                            Consumer<AbstractElement<?>> consumer) {
        val bind = new Bind(keyName, consumer, key, imagePath);
        add(bind);
        layout.addChild(bind);
    }

    public void add(AbstractBind bind) {
        binds.add(bind);
    }
    
}
