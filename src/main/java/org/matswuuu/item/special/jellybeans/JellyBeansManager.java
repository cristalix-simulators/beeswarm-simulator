package org.matswuuu.item.special.jellybeans;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemService;
import org.matswuuu.token.TokenService;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public final class JellyBeansManager implements Listener {

    UserDataService userDataService;
    UserRepository userRepository;
    FieldService fieldService;
    TokenService tokenService;
    BoostItemService boostItemService;

    @NonFinal
    BeanEffect sharingBonusBeanEffect;

    @PostConstruct
    public void init() {
        var sharingBonusBeanBuffs = new EnumMap<Stats, Double>(Stats.class){{
            put(Stats.CONVERT_RATE, 1.0);
            put(Stats.WHITE_POLLEN, 0.1);
            put(Stats.RED_POLLEN, 0.1);
            put(Stats.BLUE_POLLEN, 0.1);
        }};

        // todo: move to config
        sharingBonusBeanEffect = new BeanEffect("sharing_bonus_bean", sharingBonusBeanBuffs, ownerUuid);
    }

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof JellyBeans jellyBeans)) return;

        var user = event.getUser();
        if (fieldService.isOnField(user)) return;

        var field = fieldService.getField(user);

        var amount = jellyBeans.getAmount();
        var beans = new ArrayList<>(jellyBeans.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            var beanEffect = new BeanEffect(beans.get(i), user.getId());
            var loc = field.getRandomFlowerBlock().getBlock().getLocation();
            beanEffect.create(loc);

            tokenService.add(beanEffect, null, loc);
        }

        userRepository.changeItemAmount(user, jellyBeans, -1);
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof BeanEffect beanEffect)) return;

        var user = event.getUser();
        var player = user.getPlayer();

        var ownerPlayer = Bukkit.getPlayer(beanEffect.getOwnerUuid());
        if (ownerPlayer.isOnline() && !player.equals(ownerPlayer)) {
            User ownerUser = ownerPlayer.getBungeePlayer();
            boostItemService.execute(ownerUser, sharingBonusBeanEffect);
        }

        boostItemService.execute(user, beanEffect);
    }

}
