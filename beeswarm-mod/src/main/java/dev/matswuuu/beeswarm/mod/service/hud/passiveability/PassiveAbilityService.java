package dev.matswuuu.beeswarm.mod.service.hud.passiveability;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.passiveability.PassiveAbility;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PassiveAbilityService implements Manager {

    Map<String, PassiveAbility> abilities = new HashMap<>();

    @NonFinal
    VerticalLayout mainLayout;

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
        mainLayout = new VerticalLayout(4)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setPos(new V3(4, -4));
        Overlay.add(mainLayout);
    }

    private void update() {
        val children = new ArrayList<>(abilities.values());
        children.sort(Comparator.comparing(PassiveAbility::getItemId));


        val layouts = new ArrayList<HorizontalLayout>();
        HorizontalLayout layout = null;
        for (int i = 0; i < children.size(); i++) {
            if (i % 6 == 0) {
                layout = new HorizontalLayout(4);
                layouts.add(layout);
            }
            layout.addChild(children.get(i));
        }

        mainLayout.clearChilds()
                .addChild(ElementUtil.collectionToArray(layouts.reversed()));
    }

    private void add(PassiveAbility passiveAbility) {
        abilities.put(passiveAbility.getName(), passiveAbility);
        update();
    }

    private void remove(String name) {
        abilities.remove(name);
        update();
    }
    
}
