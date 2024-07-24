package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BearQuestMenuManager {

    ItemService itemService;
    FieldService fieldService;
//    EnemyMobManager enemyMobManager;

    private String getLocalizationKey(String key) {
        var item = itemService.getItem(key);
        if (item != null) key = item.getLocalizedName();

        var field = fieldService.getField(key);
        if (field != null) key = field.getLocalizedName();

//        var mobLocalizedName = enemyMobManager.getMobLocalizedName(key);
//        if (mobLocalizedName != null) key = mobLocalizedName;

        return key.toLowerCase();
    }

    public void sendQuests(User user) {
//        for (var questData : user.getQuests().getCurrentQuests().values()) {
//            if (questData.getState() == QuestState.FINISHED) continue;
//
//            var outData = new AdvancedModTransfer()
//                    .writeString(questData.getName())
//                    .writeString(questData.getLocalizedName());
//
//            for (var e : questData.getRequirements().entrySet()) {
//                for (var e1 : e.getValue().entrySet()) {
//                    var key = getLocalizationKey(e1.getKey());
//                    var value = e1.getValue();
//                    var formatted = Utils.formatNumber(value);
//                    var args = key.isEmpty() ? new Object[]{formatted} : new Object[]{formatted, key};
//
//                    outData.writeString(I18n.of(e.getKey().getTemplate(), args))
//                            .writeString(e.getKey().toString() + key)
//                            .writeDouble(value);
//                }
//            }
//
//            outData.send("bss:add_quest", user);
//        }
//
//        updateQuests(user);
    }

    public void updateQuests(User user) {
//        var outData = new AdvancedModTransfer();
//
//        for (var quest : user.getQuests().getCurrentQuests().values()) {
//            var size = quest.getCompletedRequirements().values().stream()
//                    .mapToInt(Map::size)
//                    .sum();
//
//            outData.writeString(quest.getName()).writeInt(size);
//
//            for (var e : quest.getCompletedRequirements().entrySet()) {
//                for (var e1 : e.getValue().entrySet()) {
//                    var key = getLocalizationKey(e1.getKey());
//
//                    outData.writeString(e.getKey().toString() + key)
//                            .writeDouble(e1.getValue());
//                }
//            }
//        }
//
//        outData.send("bss:update_quests", user);
    }

}
