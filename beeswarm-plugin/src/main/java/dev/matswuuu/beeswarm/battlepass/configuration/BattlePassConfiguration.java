package dev.matswuuu.beeswarm.battlepass.configuration;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.reward.Reward;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.wada.menu.battlepass.BattlePassDataProvider;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassLevel;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cglib.core.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.kafka.retrytopic.RetryTopicConfigurationSupport;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.util.Color;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@ConfigurationProperties("beeswarm.battle-pass")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassConfiguration {

    public static final String FREE_KEY = "free";
    public static final String DONATE_KEY = "donate";

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date endDate;
    int requiredExperience;
    Set<BattlePassMissionProperties> missions;
    List<Map<String, Reward>> levels;

    private BattlePassItem getItem(String tier, Reward reward) {
        var name = reward.getName().toLowerCase();

        var itemStack = new ItemStack();
        itemStack.setType(Material.CLAY_BALL);
        itemStack.setAmount(reward.getMin());
        var meta = itemStack.getItemMeta();
        meta.setDisplayName(
                I18n.of(I18N.BEESWARM_BATTLE_PASS_REWARD_ITEM_NAME,
                        I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name),
                        reward.getMin())
        );
        itemStack.setItemMeta(meta);
        itemStack = NBTUtils.setString(itemStack, "beeswarm", name);

        return new BattlePassItem()
                .setItem(itemStack)
                .setColor(tier.equals(DONATE_KEY) ? new Color(224, 118, 20, 0.62) : null);
    }

    @Primary
    @Bean
    public BattlePassSettings battlePassSettings() {
        var levels = new ArrayList<BattlePassLevel>();
        for (var levelProperties : this.levels) {
            var level = new BattlePassLevel()
                    .setRequiredExperience(requiredExperience);

            level.addItem(FREE_KEY, getItem(FREE_KEY, levelProperties.get(FREE_KEY)));
            level.addItem(DONATE_KEY, getItem(DONATE_KEY, levelProperties.get(DONATE_KEY)));
            levels.add(level);
        }

        return new BattlePassSettings()
                .setEndDate(endDate.getTime())
                .setLevels(levels);
    }

    @Bean
    public BattlePassDataProvider dataProvider() {
        return player -> {
            var gamePlayer = GamePlayerUtil.getGamePlayer(player);
            return CompletableFuture.completedFuture(gamePlayer.getBattlePassData());
        };
    }

}
