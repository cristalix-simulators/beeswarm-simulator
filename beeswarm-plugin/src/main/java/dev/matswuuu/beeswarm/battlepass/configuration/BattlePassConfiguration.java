package dev.matswuuu.beeswarm.battlepass.configuration;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.reward.configuration.AbstractReward;
import dev.matswuuu.beeswarm.reward.configuration.P13nReward;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.core.donate.configuration.DonateConfiguration;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.wada.menu.battlepass.BattlePassDataProvider;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassLevel;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.format.annotation.DateTimeFormat;
import ru.cristalix.wada.util.Color;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@ConfigurationProperties("beeswarm.battle-pass")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassConfiguration {

    public static final String FREE_TIER = "free";
    public static final String DONATE_TIER = "donate";

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date endDate;
    int requiredExperience;
    Set<BattlePassMissionProperties> missions;
    List<Map<String, AbstractReward>> levels;

    private BattlePassItem getItem(String tier, AbstractReward reward) {
        var name = reward.getName().toLowerCase();

        var itemStack = new ItemStack(Material.CLAY_BALL, 1);
        var meta = itemStack.getItemMeta();
        meta.setDisplayName(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name));
        itemStack.setItemMeta(meta);

        if (reward instanceof Reward defaultReward) {
            itemStack = NBTUtils.setString(itemStack, "beeswarm", name);
            itemStack = NBTUtils.setInt(itemStack, "amount", (int) defaultReward.getMin());
        } else if (reward instanceof P13nReward p13nReward) {
            itemStack = NBTUtils.setString(itemStack, "p13nModelId", p13nReward.getModelId().toString());
        }

        return new BattlePassItem()
                .setItem(itemStack)
                .setColor(tier.equals(DONATE_TIER) ? new Color(224, 118, 20, 0.62) : null);
    }

    @Primary
    @Bean
    public BattlePassSettings battlePassSettings(DonateService donateService) {
        var levels = new ArrayList<BattlePassLevel>();
        for (var levelProperties : this.levels) {
            var level = new BattlePassLevel()
                    .setRequiredExperience(requiredExperience);

            level.addItem(FREE_TIER, getItem(FREE_TIER, levelProperties.get(FREE_TIER)));
            level.addItem(DONATE_TIER, getItem(DONATE_TIER, levelProperties.get(DONATE_TIER)));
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
