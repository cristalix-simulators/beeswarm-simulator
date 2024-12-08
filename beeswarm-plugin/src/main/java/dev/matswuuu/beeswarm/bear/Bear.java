package dev.matswuuu.beeswarm.bear;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bear extends AbstractBear {

    List<BearQuest> quests;

    public Bear(String name, String localizedName, List<BearQuest> quests) {
        super(name, localizedName);
        this.quests = quests;
    }

    @Override
    public List<String> getQuestNames() {
        return quests.stream()
                .map(BearQuest::getName)
                .toList();
    }

}
