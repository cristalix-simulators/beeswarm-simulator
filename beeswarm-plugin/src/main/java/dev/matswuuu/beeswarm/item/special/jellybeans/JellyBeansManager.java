package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.event.user.token.UserTokenSpawnEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class JellyBeansManager {

    FieldService fieldService;

    @NonFinal
    Bean bonusBean;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<JellyBeans> event) {
        var item = event.getItem();
        if (bonusBean == null) bonusBean = item.getSharingBonusBean();

        var user = event.getGamePlayer();
        if (fieldService.verifyOnField(user) == null) {
            event.setAmount(0);
            return;
        }

        var field = fieldService.getField(user);
        var amount = item.getBeansAmount();
        var beans = item.getBeans();

        for (int i = 0; i < amount; i++) {
            var bean = RandomUtil.getRandomElement(beans);
            var beanEffect = BeanEffect.builder()
                    .name(bean.getName())
                    .buffs(bean.getBuffs())
                    .ownerUuid(user.getId())
                    .build();

            var loc = field.getRandomFlowerBlock().getBlock().getLocation();
            beanEffect.createEntity(loc);
            beanEffect.spawnEntity(loc);
            new UserTokenSpawnEvent<>(user, beanEffect).callEvent();
        }
    }

    @GenericEventHandler
    public void onUserCollectsToken(UserCollectTokenEvent<BeanEffect> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var player = user.getPlayer();

        var ownerUuid = token.getOwnerUuid();
        var ownerPlayer = Bukkit.getPlayer(ownerUuid);
        if (ownerPlayer.isOnline() && !ownerPlayer.equals(player)) {
            var ownerUser = UserUtil.getUser(ownerUuid);

            var beanEffect = BeanEffect.builder()
                    .name(bonusBean.getName())
                    .buffs(bonusBean.getBuffs())
                    .build();
            new UserEffectStartEvent<>(ownerUser, beanEffect).callEvent();
        }

        new UserEffectStartEvent<>(user, token).callEvent();
    }

}
