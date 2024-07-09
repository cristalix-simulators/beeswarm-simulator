package org.matswuuu.badge.data;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.quest.data.QuestState;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BadgeData {

    String name;
    BadgeType type;

    @NonFinal
    long completed;
    @NonFinal
    QuestState state;

    public BadgeData(String name, BadgeType type, long completed) {
        this.name = name;
        this.type = type;
        this.completed = completed;
    }

}
