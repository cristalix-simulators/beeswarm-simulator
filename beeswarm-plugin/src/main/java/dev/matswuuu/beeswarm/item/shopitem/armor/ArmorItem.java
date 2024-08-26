package dev.matswuuu.beeswarm.item.shopitem.armor;

import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.item.shopitem.tool.Tool;
import dev.matswuuu.beeswarm.user.data.Equipment;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ArmorItem extends AbstractShopItem implements PassiveAbility {

    long capacity;

}
