package dev.matswuuu.beeswarm.player.vip;

import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.tab.ITabService;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class VipService {

    ITabService tabService;

    public void initVip(User gamePlayer) {
        var tabView = tabService.createConstantTabView();
        tabView.addPrefix(new VipTabPrefix());
        tabService.setTabView(gamePlayer.getId(), tabView);
        tabService.update(gamePlayer.getPlayer());
    }

}
