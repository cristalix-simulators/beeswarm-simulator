package dev.matswuuu.beeswarm.badge.data;

import dev.matswuuu.beeswarm.badge.configuration.BadgeType;
import dev.matswuuu.beeswarm.bear.quest.data.QuestState;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class BadgeData {

    String name;
    BadgeType type;
    double completed;
    QuestState state = QuestState.IN_PROGRESS;

    public BadgeData(String name, BadgeType type) {
        this.name = name;
        this.type = type;
    }

}
