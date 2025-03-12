package dev.matswuuu.beeswarm.service.structure.sproutsummoner;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.sprout.SproutName;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSummonerService {

    FieldService fieldService;
    SproutService sproutService;

    public void summon(User gamePlayer) {
        var sproutName = RandomUtil.getRandomElement(List.of(
                SproutName.RARE_SPROUT,
                SproutName.EPIC_SPROUT,
                SproutName.LEGENDARY_SPROUT,
                SproutName.EMERALD_SPROUT,
                SproutName.GUMMY_SPROUT
        ));
        var beesAmount = ObjectUtils.countNotNull(gamePlayer.getBees());
        var field = fieldService.getRandomField(Field.FieldColor.ANY, beesAmount);
        sproutService.spawnSprout(sproutName, gamePlayer, field);
    }

}
