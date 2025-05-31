package dev.matswuuu.beeswarm.mod.input.bind;

import dev.matswuuu.beeswarm.Binds;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.bind.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright.BottomRightManager;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar.HotBarManager;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.Arrays;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BindConfiguration implements Manager {

    BindManager bindManager;
    HotBarManager hotBarManager;
    BottomRightManager bottomRightManager;

    private BottomRightBind getBattlePassBind() {
        val element = new BottomRightBindElement(2, Keyboard.KEY_B, I18N.BEESWARM_HUD_BATTLE_PASS);
        return new BottomRightBind() {
            @Override
            public String getId() {
                return Binds.OPEN_BATTLE_PASS;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("bp");
            }

            @Override
            public OverlayBindElement getElement() {
                return element;
            }
        };
    }

    private BottomRightBind getDonateBind() {
        val element = new BottomRightBindElement(1, Keyboard.KEY_I, I18N.BEESWARM_HUD_DONATE);
        return new BottomRightBind() {
            @Override
            public String getId() {
                return Binds.OPEN_DONATE;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("donate");
            }

            @Override
            public OverlayBindElement getElement() {
                return element;
            }
        };
    }

    private HotBarBind getQuestsBind() {
        val element = new HotBarBindElement(2, Keyboard.KEY_2, I18N.BEESWARM_BIND_QUESTS_SCREEN, "quests");
        return new HotBarBind() {
            @Override
            public String getId() {
                return Binds.OPEN_QUESTS;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("quests");
            }

            @Override
            public OverlayBindElement getElement() {
                return element;
            }
        };
    }

    private HotBarBind getSprinklerBind() {
        val sprinklerElement = new HotBarBindElement(4, Keyboard.KEY_4, I18N.BEESWARM_BIND_PLACE_SPRINKLER, "sprinkler");
        return new HotBarBind() {
            @Override
            public String getId() {
                return Binds.PLACE_SPRINKLER;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("placesprinkler");
            }

            @Override
            public OverlayBindElement getElement() {
                return sprinklerElement;
            }
        };
    }

    @Override
    public void syncInitialize() {
        val battlePassBind = getBattlePassBind();
        val donateBind = getDonateBind();
        val questsBind = getQuestsBind();
        val sprinklerBind = getSprinklerBind();

        bindManager.register(Arrays.asList(battlePassBind, donateBind, questsBind, sprinklerBind));
        hotBarManager.register(Arrays.asList(questsBind, sprinklerBind));
        bottomRightManager.register(Arrays.asList(battlePassBind, donateBind));
    }

}
