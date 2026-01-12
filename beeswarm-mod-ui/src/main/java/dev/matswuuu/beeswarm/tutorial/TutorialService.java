package dev.matswuuu.beeswarm.tutorial;

import com.google.gson.JsonArray;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.service.logger.LoggingService;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.matswuuu.wada.tutorial.TutorialManager;
import dev.matswuuu.wada.tutorial.TutorialModal;
import dev.matswuuu.wada.tutorial.event.ReadTutorialEvent;
import dev.xdark.clientapi.io.ClientPath;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashSet;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TutorialService implements Manager {

    private static final ClientPath CONFIGURATION_PATH = ClientPath.of("beeswarm-tutorial-5.0.0.json");
    private static final TutorialService INSTANCE = new TutorialService();

    Set<String> readTutorials = new HashSet<>();

    private TutorialService() {
        BeanInjector.getInstance().register(this);
    }

    public static TutorialService get() {
        return INSTANCE;
    }

    @Override
    public void initialize() {
        JsonArray json;
        try {
            json = JsonUtils.load(CONFIGURATION_PATH, JsonArray.class, new JsonArray());
        } catch (Exception e) {
            json = new JsonArray();
        }

        for (val jsonElement : json.asList()) {
            readTutorials.add(jsonElement.getAsString());
        }

        CommandUtils.registerCommand("tt-clear", (args) -> readTutorials.clear());
    }

    @Override
    public void disable() {
        try {
            val json = JsonUtils.GSON.toJsonTree(readTutorials);
            JsonUtils.save(CONFIGURATION_PATH, json);
        } catch (Exception e) {
            LoggingService.error("Failed to save configuration", e);
        }
    }

    public TutorialModal tutorialModal(AbstractGuiScreen screen) {
        val modal = new TutorialModal(screen);
        modal.getTutorialElement().registerEvent(ReadTutorialEvent.class, event -> {
            val id = event.getElement().getId();
            readTutorials.add(id);
        });
        return modal;
    }

    public Button infoButton(String topicId, TutorialSequence tutorialSequence) {
        val button = new TutorialButton("?")
                .setSize(new V3(38, 38))
                .setPos(new V3(-14, 14))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .setTooltip(I18N.BEESWARM_TUTORIAL_INFO_TOOLTIP);
        button.registerEvent(ButtonLeftActionEvent.class, event -> {
            open(topicId, true);
            if (tutorialSequence != null) {
                tutorialSequence.next(-1);
            }
        });
        return button;
    }

    public Button infoButton(TutorialSequence tutorialSequence) {
        val button = new TutorialButton("?")
                .setId("tutorial-button")
                .setSize(new V3(38, 38))
                .setPos(new V3(-14, 14))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .setTooltip(I18N.BEESWARM_TUTORIAL_INFO_TOOLTIP);
        button.registerEvent(ButtonLeftActionEvent.class, event -> tutorialSequence.next(-1));
        return button;
    }

    public boolean open(String topicId, boolean force) {
        if (!hasRead(topicId) || force) {
            TutorialManager.open(topicId);
            return true;
        } else {
            return false;
        }
    }

    public void addRead(String topicId) {
        readTutorials.add(topicId);
    }

    public boolean hasRead(String topicId) {
        return readTutorials.contains(topicId);
    }

    private static class TutorialButton extends Button {

        public TutorialButton(String text) {
            super(text);
        }

        @Override
        public V3 getAbsoluteScale() {
            return scale;
        }

    }

}
