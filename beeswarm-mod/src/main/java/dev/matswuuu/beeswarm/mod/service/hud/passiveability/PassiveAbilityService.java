package dev.matswuuu.beeswarm.mod.service.hud.passiveability;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.passiveability.PassiveAbility;
import dev.matswuuu.beeswarm.mod.input.bind.Bind;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.RenderTickPre;
import dev.xdark.clientapi.settings.KeyBinding;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PassiveAbilityService implements Manager, Bind {

    Map<String, PassiveAbility> abilities = new HashMap<>();
    VerticalLayout mainLayout = new VerticalLayout(4);

    @NonFinal
    boolean chatWasOpened;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(RenderTickPre.class, event -> {
            val keyDown = Keyboard.isKeyDown(getKey());
            val screenClosed = Enginex.getScreen() == null;

            if (keyDown && screenClosed)
                Enginex.getMinecraft().setIngameNotInFocus();
            else if (!keyDown && screenClosed)
                Enginex.getMinecraft().setIngameFocus();

            val chatOpened = Enginex.getGameSettings().isChatScreenOpened();
            if (chatWasOpened != chatOpened) {
                val hiddenV3 = new V3(4, Math.ceil(abilities.size() / 6D) * (32 + 4) + 1);
                Animation.play(mainLayout, "open", 0.13, EasingFunc.EASE_OUT_CIRC, (e, progress) -> {
                    if (!chatOpened) progress = 1 - progress;
                    val v3 = hiddenV3.setY(hiddenV3.getY() * progress);
                    mainLayout.setOffset(v3);
                });
            }

            chatWasOpened = chatOpened;
        });
    }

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
        mainLayout.setOriginAndAlign(Relative.BOTTOM_LEFT)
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

        Collections.reverse(layouts);
        mainLayout.clearChilds()
                .addChild(ElementUtil.collectionToArray(layouts));
    }

    private void add(PassiveAbility passiveAbility) {
        abilities.put(passiveAbility.getName(), passiveAbility);
        update();
    }

    private void remove(String name) {
        abilities.remove(name);
        update();
    }

    @Override
    public KeyBinding buildKeyBinding() {
        return KeyBinding.Builder.builder()
                .keyCode(Keyboard.KEY_LMENU)
                .category(Bind.CATEGORY)
                .description(I18N.BEESWARM_BIND_UNGRAB_CURSOR)
                .build();
    }

    @Override
    public void onPress() {
    }

}
