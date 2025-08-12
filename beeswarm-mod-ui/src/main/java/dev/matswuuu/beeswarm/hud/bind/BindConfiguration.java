package dev.matswuuu.beeswarm.hud.bind;

import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.Binds;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hud.bind.element.BottomRightBindElement;
import dev.matswuuu.beeswarm.hud.bind.element.HotBarBindElement;
import dev.matswuuu.beeswarm.hud.bind.element.OverlayBindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightManager;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarManager;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.settings.KeyBinding;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Arrays;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BindConfiguration implements Manager {

    @Getter(AccessLevel.NONE)
    BindManager bindManager;
    @Getter(AccessLevel.NONE)
    HotBarManager hotBarManager;
    @Getter(AccessLevel.NONE)
    BottomRightManager bottomRightManager;

    // bottom right
    BottomRightBind tutorialBind = buildTutorialBind();
    BottomRightBind glossaryBind = buildGlossaryBind();
    BottomRightBind donateBind = buildDonateBind();
    BottomRightBind battlePassBind = buildBattlePassBind();

    // hotbar
    HotBarBind inventoryBind = buildInventoryBind();
    HotBarBind worldsBind = buildWorldsBind();
    HotBarBind questsBind = buildQuestsBind();
    HotBarBind badgesBind = buildBadgesBind();
    HotBarBind sprinklerBind = buildSprinklerBind();

    // not overlay
    Bind fullNumberBind = buildFullNumberBind();

    private BottomRightBind buildTutorialBind() {
        val element = new BottomRightBindElement(0, Bind.TUTORIAL_BIND);
        return new BottomRightBind() {
            @Override
            public String getId() {
                return Binds.OPEN_TUTORIAL;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("tutorial");
            }

            @Override
            public OverlayBindElement getElement() {
                return element;
            }
        };
    }

    private BottomRightBind buildGlossaryBind() {
        val element = new BottomRightBindElement(1, Bind.GLOSSARY_BIND);
        return new BottomRightBind() {
            @Override
            public String getId() {
                return Binds.OPEN_GLOSSARY;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("glossary");
            }

            @Override
            public OverlayBindElement getElement() {
                return element;
            }
        };
    }

    private BottomRightBind buildDonateBind() {
        val element = new BottomRightBindElement(2, Bind.DONATE_BIND);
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

    private BottomRightBind buildBattlePassBind() {
        val element = new BottomRightBindElement(3, Bind.BATTLE_PASS_BIND);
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

    private HotBarBind buildInventoryBind() {
        val element = new HotBarBindElement(0, Bind.INVENTORY_BIND, "inventory");
        return new HotBarBind() {
            @Override
            public String getId() {
                return Binds.OPEN_INVENTORY;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("inventory");
            }

            @Override
            public OverlayBindElement getElement() {
                return element;
            }
        };
    }

    private HotBarBind buildWorldsBind() {
        val element = new HotBarBindElement(1, Bind.WORLDS_BIND, "worlds");
        return new HotBarBind() {
            @Override
            public String getId() {
                return Binds.OPEN_WORLDS;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("world-menu");
            }

            @Override
            public OverlayBindElement getElement() {
                return element;
            }
        };
    }

    private HotBarBind buildQuestsBind() {
        val element = new HotBarBindElement(2, Bind.QUESTS_BIND, "quests");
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

    private HotBarBind buildBadgesBind() {
        val element = new HotBarBindElement(3, Bind.BADGES_BIND, "badges");
        return new HotBarBind() {
            @Override
            public String getId() {
                return Binds.OPEN_BADGES;
            }

            @Override
            public void onPress() {
                CommandUtils.sendCommand("badges");
            }

            @Override
            public OverlayBindElement getElement() {
                return element;
            }
        };
    }

    private HotBarBind buildSprinklerBind() {
        val sprinklerElement = new HotBarBindElement(4, Bind.SPRINKLER_BIND, "sprinkler");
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

    private Bind buildFullNumberBind() {
        return new Bind() {
            @Override
            public String getId() {
                return Settings.SHOW_FULL_NUMBERS;
            }

            @Override
            public KeyBinding buildKeyBinding() {
                return FULL_NUMBER_BIND;
            }

            @Override
            public void onPress() {

            }
        };
    }

    @Override
    public void syncInitialize() {
        bindManager.register(Arrays.asList(
                tutorialBind, glossaryBind, donateBind, battlePassBind,
                inventoryBind, worldsBind, questsBind, badgesBind, sprinklerBind,
                fullNumberBind
        ));
        hotBarManager.register(Arrays.asList(
                inventoryBind, worldsBind, questsBind, badgesBind, sprinklerBind
        ));
        bottomRightManager.register(Arrays.asList(
                tutorialBind, glossaryBind, donateBind, battlePassBind
        ));
    }

}
