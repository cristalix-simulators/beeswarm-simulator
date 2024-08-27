package dev.matswuuu.beeswarm.hud.passiveabilities;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PassiveAbilitiesManager implements Manager {

    Map<String, PassiveAbility> abilities = new HashMap<>();

    @NonFinal
    GridLayout layout;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.PASSIVE_ABILITY_ADD,
                PassiveAbility.class, this::add
        );
        modTransferManager.registerChannel(
                ModTransferChannel.PASSIVE_ABILITY_REMOVE,
                String.class, this::remove
        );
    }

    @Override
    public void initialize() {
        layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 5)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setPos(new V3(4, -4));
        Overlay.add(layout);
    }

    private void update() {
        val comparator = Comparator.comparingInt(o ->
                ((PassiveAbility) o).getTexture().getItem().getId());

        val children = new ArrayList<>(abilities.values());
        children.sort(comparator);

        layout.clearChilds();
        for (val child : children)
            layout.addChild(child);
    }

    private void add(PassiveAbility passiveAbility) {
        val tooltip = passiveAbility.getTooltip();
        passiveAbility.registerEvent(PreRenderEvent.class, event -> {
            if (passiveAbility.isHover()) tooltip.render();
        });

        abilities.put(passiveAbility.getName(), passiveAbility);
        update();
    }

    private void remove(String name) {
        val passiveAbility = abilities.remove(name);
        if (passiveAbility != null) layout.removeChild(passiveAbility);
    }
    
}
