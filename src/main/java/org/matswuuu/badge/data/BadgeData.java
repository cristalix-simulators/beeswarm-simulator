package org.matswuuu.badge.data;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bson.codecs.pojo.annotations.BsonCreator;
import org.bson.codecs.pojo.annotations.BsonDiscriminator;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.matswuuu.quest.data.QuestState;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class BadgeData {

    String name;
    BadgeType type;
    long completed;
    QuestState state = QuestState.IN_PROGRESS;

    public BadgeData(String name, BadgeType type) {
        this.name = name;
        this.type = type;
    }

}
