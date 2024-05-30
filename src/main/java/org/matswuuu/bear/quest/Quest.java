package org.matswuuu.bear.quest;

import com.google.gson.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.structures.blender.BlenderItem;
import org.matswuuu.utils.annotations.GsonSerializer;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Quest extends AbstractQuest {

    String start;
    String during;
    String completion;
    long honeyReward;
    Map<String, Integer> itemReward;

    public Quest(String name, String localizedName, Map<Requirement, Map<String, Double>> allRequirements,
                 String start, String during, String completion, long honeyReward, Map<String, Integer> itemReward) {
        super(name, localizedName, allRequirements);
        this.start = start;
        this.during = during;
        this.completion = completion;
        this.honeyReward = honeyReward;
        this.itemReward = itemReward;
    }

    public Quest(String name, String localizedName, Map<Requirement, Map<String, Double>> allRequirements,
                 Map<Requirement, Map<String, Double>> allCompleted, String start, String during,
                 String completion, long honeyReward, Map<String, Integer> itemReward) {
        super(name, localizedName, allRequirements, allCompleted);
        this.start = start;
        this.during = during;
        this.completion = completion;
        this.honeyReward = honeyReward;
        this.itemReward = itemReward;
    }

    public enum State {
        IN_PROGRESS,
        COMPLETED,
        FINISHED
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    public enum Requirement {
        COLLECT_ANY_POLLEN_FROM_FIELD("beeswarm.quest.requirement.collectanypollenfromfield.template"),
        COLLECT_RED_POLLEN_FROM_FIELD("beeswarm.quest.requirement.collectredpollenfromfield.template"),
        COLLECT_BLUE_POLLEN_FROM_FIELD("beeswarm.quest.requirement.collectbluepollenfromfield.template"),
        COLLECT_WHITE_POLLEN_FROM_FIELD("beeswarm.quest.requirement.collectwhitepollenfromfield.template"),
        COLLECT_GOO_FROM_FIELD("beeswarm.quest.requirement.collectgoofromfield.template"),
        COLLECT_ANY_POLLEN("beeswarm.quest.requirement.collectanypollen.template"),
        COLLECT_RED_POLLEN("beeswarm.quest.requirement.collectredpollen.template"),
        COLLECT_BLUE_POLLEN("beeswarm.quest.requirement.collectbluepollen.template"),
        COLLECT_WHITE_POLLEN("beeswarm.quest.requirement.collectwhitepollen.template"),
        COLLECT_GOO("beeswarm.quest.requirement.collectgoo.template"),

        MAKE_HONEY("beeswarm.quest.requirement.makehoney.template"),

        ADD_BATTLEPOINT("beeswarm.quest.requirement.addbattlepoint.template"),
        COMPLETE_QUEST("beeswarm.quest.requirement.completequest.template"),
        COLLECT_ABILITY("beeswarm.quest.requirement.collectability.template"),
        PLAYTIME("beeswarm.quest.requirement.playtime.template"),

        RAISE_BEE_LEVEL("beeswarm.quest.requirement.raisebeelevel.template"),
        FEED_TREAT_TO_BEE("beeswarm.quest.requirement.feedtreattobee.template"),

        KILL_MOB("beeswarm.quest.requirement.killmob.template");

        String template;
    }

}
