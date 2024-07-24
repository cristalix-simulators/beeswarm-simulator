package dev.matswuuu.beeswarm.hud.passiveabilities;

import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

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
        modTransferManager.registerChannel("bss:add_passive", PassiveAbility.class, this::add);
        modTransferManager.registerChannel("bss:remove_passive", String.class, this::remove);
    }

    @Override
    public void initialize() {
        layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 5)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setPos(new V3(5, -5))
                .setEnabled(false);

        Overlay.add(layout);
    }

    private void add(PassiveAbility passiveAbility) {
        if (!layout.isEnabled()) layout.setEnabled(true);
        abilities.put(passiveAbility.getName(), passiveAbility);
        update();
    }

    public void update() {
        val comparator = Comparator.comparingInt(o ->
                ((PassiveAbility) o).getTexture().getItem().getId());
        layout.getChilds().sort(comparator);
    }

    public void remove(String name) {
        val passiveAbility = abilities.remove(name);
        if (passiveAbility != null)
            layout.removeChild(passiveAbility).setEnabled(!layout.getChilds().isEmpty());
    }
    
}
