package dev.matswuuu.beeswarm.player.vip;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.user.CollectedPollenData;
import dev.matswuuu.beeswarm.user.PollenSource;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.beeswarm.user.CollectedPollenData.MetadataKey;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.tab.ITabService;

import java.util.EnumSet;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class VipService {

    Set<PollenSource> ENABLED_SOURCES = EnumSet.of(
            PollenSource.BEE_ABILITY,
            PollenSource.TOOL
    );

    ITabService tabService;

    public void initVip(User gamePlayer) {
        var tabView = tabService.createConstantTabView();
        tabView.addPrefix(new VipTabPrefix());
        tabService.setTabView(gamePlayer.getId(), tabView);
        tabService.update(gamePlayer.getPlayer());
    }

    public void sendCollectedInfo(User gamePlayer, CollectedPollenData data) {
        if (!gamePlayer.isVip()) return;

        var honey = data.honey();
        var pollen = data.pollen();
        var source = data.source();
        if (!ENABLED_SOURCES.contains(source)) return;

        var text = switch (source) {
            case BEE_ABILITY -> I18n.of(I18N.BEESWARM_VIP_POLLEN_ABILITY,
                    NumberFormatter.formatNumber(honey),
                    NumberFormatter.formatNumber(pollen),
                    data.<AbstractAbility>getMetadata(MetadataKey.BEE_ABILITY).getLocalizedName(),
                    data.<Bee>getMetadata(MetadataKey.BEE).getBeeType().localizedName(),
                    data.<Bee>getMetadata(MetadataKey.BEE).getLevel()
            );
            case null, default -> null;
        };

        if (text != null) {
            MessageUtil.sendSystem(gamePlayer.getPlayer(), text);
        }
    }

}
