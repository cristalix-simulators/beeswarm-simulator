package dev.matswuuu.beeswarm.guide.glossary.bee;

import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeeGlossaryManager {

//    List<BeeType> beeTypes;
//
//    public void loadGlossary(Player player) {
////        var outData = new AdvancedModTransfer();
////
////        var comparator = Comparator.comparing(type -> ((BeeType) type).getRarity());
////        var types = new ArrayList<>(beeTypes);
////        types.sort(comparator);
////
////        for (var type : types) {
////            var giftedBonus = type.getGiftedBonus().entrySet().stream()
////                    .collect(Collectors.toMap(e -> e.getKey().getName(), Map.Entry::getValue));
////
////            outData.writeString(type.getName())
////                    .writeString(type.getLocalizedName())
////                    .writeString(type.getColor().getName())
////                    .writeString(type.getRarity().getName())
////                    .writeInt(type.getGatherAmount())
////                    .writeInt(type.getProductionAmount())
////                    .writeInt(type.getDamage())
////                    .writeMap(giftedBonus)
////                    .writeStringCollection(type.getAbilities());
////        }
////
////        outData.send("bss:load_bee_glossary", player);
//    }
//
//    @MessageHandler("bss:request_ability")
//    private void loadAbility(Player player, AdvancedModTransfer data) {
//        var abilities = data.readStringList();
//        var outData = new AdvancedModTransfer();
//
////        for (var abilityName : abilities) {
////            var pair = gsonManager.getCacheJson(abilityName);
////            var ability = (AbstractAbility) gsonManager.getGson(pair.getFirst(), pair.getSecond());
////
////            outData.writeString(ability.getName())
////                    .writeString(ability.getLocalizedName())
////                    .writeString(ability.getDescription());
////        }
//
//        outData.send("bss:load_bee_ability", player);
//    }

}
