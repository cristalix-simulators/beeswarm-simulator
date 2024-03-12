package org.matswuuu.item.craftable.usable.glitter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.effect.Effect;
import org.matswuuu.effect.EffectManager;
import org.matswuuu.effect.EffectManagerImpl;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.dice.DiceItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlitterManager {
    public static final String EFFECT_NAME = "FIELD_BOOST";
    private static final double duration = 60 * 15;

    UserManager userManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    EffectManager effectManager;

    @Inject
    public GlitterManager(UserManager userManager, ItemManager itemManager,
                          FieldManager fieldManager, EffectManagerImpl effectManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.effectManager = effectManager;

        ModTransfer.registerChannel(DiceItem.CHANNEL, (p, data) ->
                use(itemManager.getItem(data.readString()), p));
    }

    public void use(User user, Field field, Effect effect) {
//        val player = user.getPlayer();
//
//        val buffs = Map.of(Stats.POLLEN, percent);
//
//        val effects = user.getEffects();
//        val container = effects.get(EFFECT_NAME);
//        if (container != null)
//            effectManager.remove(user, container.getEffect());
//
//        effectManager.execute(user, );
//
//        val area = field.getArea();
//        for (val fb : area)
//            fb.setBoostPercent(percent);
//
//        new ModTransfer()
//                .writeString(EFFECT_NAME)
//                .writeString(field.getName() + "_field")
//                .writeInt((int) (percent * 100))
//                .writeDouble(duration)
//                .send("bss:add_effect", player);
    }

    private void use(AbstractItem item, Player player) {
        val glitter = (Glitter) item;
        val user = userManager.getUser(player);
        val location = player.getLocation().clone().subtract(0, 1, 0);

        val field = fieldManager.getField(location.getBlock());
        if (field == null) {
            Anime.killboardMessage(player, "§cВы должны находиться на поле!");
            return;
        }

//        use(user, field, glitter.getPercent());
        userManager.removeItem(user, item, 1);
    }
}
