package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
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
            var name = bean.getName();
            var location = field.getRandomFlowerBlock().getBlock().getLocation();
//            var beanEffect = BeanEffect.builder()
//                    .name(name)
//                    .buffs(bean.getBuffs())
//                    .ownerUuid(user.getId())
//                    .location(location)
//                    .build();
//            beanEffect.getAvailablePlayers().add(user.getId());

//            ModTransferManager.get().send(MessageChannel.ITEM_JELLYBEANS_TOKEN_SPAWN, user,
//                    name,
//                    beanEffect.getId(),
//                    location.getX(),
//                    location.getY(),
//                    location.getZ(),
//                    beanEffect.getExpireAfter(),
//                    Set.of()
//            );

//            new TokenSpawnEvent<>(beanEffect).callEvent();
        }
    }

    @GenericEventHandler
    public void onUserCollectsToken(UserCollectTokenEvent<BeanEffect> event) {
//        var user = event.getGamePlayer();
//        var token = event.getToken();
//        var player = user.getPlayer();
//
//        var ownerUuid = token.getOwnerUuid();
//        var ownerPlayer = Bukkit.getPlayer(ownerUuid);
//        if (ownerPlayer.isOnline() && !ownerPlayer.equals(player)) {
//            var ownerUser = GamePlayerUtil.getGamePlayer(ownerUuid);
//
//            var beanEffect = BeanEffect.builder()
//                    .name(bonusBean.getName())
//                    .buffs(bonusBean.getBuffs())
//                    .build();
//            new EffectStartEvent<>(ownerUser, beanEffect).callEvent();
//        }
//
//        new EffectStartEvent<>(user, token).callEvent();
    }

}
