package dev.matswuuu.beeswarm.quest.data;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum QuestRequirement {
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

    DISCOVER_BEE_TYPE("beeswarm.quest.requirement.discoverbeetype.template"),
    COLLECT_ABILITY("beeswarm.quest.requirement.collectability.template"),
    MAKE_HONEY("beeswarm.quest.requirement.makehoney.template"),
    ADD_BATTLEPOINT("beeswarm.quest.requirement.addbattlepoint.template"),
    COMPLETE_QUEST("beeswarm.quest.requirement.completequest.template"),
    PLAYTIME("beeswarm.quest.requirement.playtime.template"),

    RAISE_BEE_LEVEL("beeswarm.quest.requirement.raisebeelevel.template"),
    FEED_TREAT_TO_BEE("beeswarm.quest.requirement.feedtreattobee.template"),

    KILL_MOB("beeswarm.quest.requirement.killmob.template");

    String template;
}
