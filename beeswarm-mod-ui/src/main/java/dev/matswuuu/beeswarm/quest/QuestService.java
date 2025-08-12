package dev.matswuuu.beeswarm.quest;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.quest.element.hud.QuestHudLayout;
import dev.matswuuu.beeswarm.quest.element.screen.QuestMenu;
import dev.matswuuu.beeswarm.settings.ConfigurationService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.service.logger.LoggingService;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.io.ClientPath;
import gg.cristalix.enginex.render.context.type.Overlay;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestService implements Manager {

    private static final ClientPath CONFIGURATION_PATH = ClientPath.of("beeswarm-settings-quests.json");

    Multimap<String, QuestElementState> questStateMap = HashMultimap.create();
    QuestMenu questMenu;
    QuestHudLayout hudLayout;

    public QuestService() {
        this.questMenu = new QuestMenu(Bind.QUESTS_BIND.getKeyCode(), this);
        this.hudLayout = new QuestHudLayout(this);
        Overlay.add(hudLayout);
    }

    private void load() {

    }

    private void pin(String questKey) {
        questMenu.pin(questKey);
        hudLayout.pin(questKey);
    }

    private void unpin(String questKey) {
        questMenu.unpin(questKey);
        hudLayout.unpin(questKey);
    }

    private void collapse(String questKey) {
        hudLayout.collapse(questKey);
    }

    private void expand(String questKey) {
        hudLayout.expand(questKey);
    }

    @Override
    public void initialize() {
        JsonObject json;
        try {
            json = JsonUtils.load(CONFIGURATION_PATH, JsonObject.class, new JsonObject());
        } catch (Exception e) {
            LoggingService.error("Using default configuration file");
            json = new JsonObject();
        }

        for (val e : json.getAsJsonObject().entrySet()) {
            val key = e.getKey();
            for (val j : e.getValue().getAsJsonArray()) {
                val state = QuestElementState.valueOf(j.getAsString());
                questStateMap.put(key, state);
            }
        }
    }

    @Override
    public void disable() {
        try {
            val json = JsonUtils.GSON.toJsonTree(questStateMap.asMap());
            JsonUtils.save(CONFIGURATION_PATH, json);
        } catch (Exception e) {
            LoggingService.error("Failed to save configuration", e);
        }
    }

    public void addQuest(QuestData questData) {
        val questKey = questData.getKey();
        questMenu.addQuest(questData);
        hudLayout.addQuest(questData);

        val states = questStateMap.get(questKey);
        val pinned = !states.contains(QuestElementState.HIDDEN);
        if (pinned) pin(questKey);
        else unpin(questKey);

        val collapsed = states.contains(QuestElementState.COLLAPSED);
        if (collapsed) collapse(questKey);
        else expand(questKey);

        val progressMap = new HashMap<String, Double>();
        for (val requirementData : questData.getRequirements()) {
            progressMap.put(requirementData.getId(), requirementData.getCompleted());
        }
        updateQuest(questKey, progressMap);
    }

    public void removeQuest(String questKey) {
        questStateMap.removeAll(questKey);
        questMenu.removeQuest(questKey);
        hudLayout.removeQuest(questKey);
    }

    public void updateQuest(String questKey, Map<String, Double> requirementsProgress) {
        questMenu.updateQuest(questKey, requirementsProgress);
        hudLayout.updateQuest(questKey, requirementsProgress);
    }

    public void handlePin(String questKey) {
        val pinned = !questStateMap.get(questKey).contains(QuestElementState.HIDDEN);
        if (pinned) {
            unpin(questKey);
            questStateMap.put(questKey, QuestElementState.HIDDEN);
        } else {
            pin(questKey);
            questStateMap.remove(questKey, QuestElementState.HIDDEN);
        }
    }

    public void handleCollapse(String questKey) {
        val collapsed = questStateMap.get(questKey).contains(QuestElementState.COLLAPSED);
        if (collapsed) {
            expand(questKey);
            questStateMap.remove(questKey, QuestElementState.COLLAPSED);
        } else {
            collapse(questKey);
            questStateMap.put(questKey, QuestElementState.COLLAPSED);
        }
    }

    public void openMenu() {
        questMenu.open();
    }

}
