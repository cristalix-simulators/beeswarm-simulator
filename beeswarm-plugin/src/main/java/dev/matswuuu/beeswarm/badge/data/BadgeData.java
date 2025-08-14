package dev.matswuuu.beeswarm.badge.data;

import dev.matswuuu.beeswarm.data.badge.BadgeRank;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class BadgeData {

    String name;
    BadgeRank type;
    double completed;
    QuestState state = QuestState.IN_PROGRESS;

    public BadgeData(String name, BadgeRank type) {
        this.name = name;
        this.type = type;
    }

}
