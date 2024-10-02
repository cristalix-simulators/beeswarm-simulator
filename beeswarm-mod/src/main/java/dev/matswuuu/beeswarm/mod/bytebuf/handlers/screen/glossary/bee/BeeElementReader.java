package dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.glossary.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeAbilityElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeGiftedBonusElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.BeeGlossaryManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.json.JsonContext;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeElementReader implements ByteBufReader<GlossaryBeeElement> {

    JsonContext jsonContext;

    public BeeElementReader(BeeGlossaryManager beeGlossaryManager) {
        jsonContext = beeGlossaryManager.getContext();
    }

    @Override
    public Class<?> getType() {
        return GlossaryBeeElement.class;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public GlossaryBeeElement read(ByteBufReadContext context, AdvancedByteBuf data) {
        val jsonSerializer = Enginex.getJsonSerializer();
        val beeElement = (GlossaryBeeElement) jsonSerializer
                .fromJson("ui/glossary/bee/glossary-bee-element-bee.json", jsonContext);

        val beeName = data.readString();
        beeElement.getElementById("bee-icon-image", Image.class)
                .setTexture(String.format(I18NPattern.BEE_ICON_TEXTURE_PATTERN, beeName));
        beeElement.getElementById("bee-name-text", Text.class)
                .setValue(String.format(I18NPattern.BEE_LOCALIZED_NAME_PATTERN, beeName));
        beeElement.getElementById("color-text", Text.class)
                .setValue(data.readString());
        beeElement.getElementById("rarity-text", Text.class)
                .setValue(data.readString());
        beeElement.getElementById("damage-text", Text.class)
                .setValue(String.valueOf(data.readInt()));
        beeElement.getElementById("gather-amount-text", Text.class)
                .setValue(String.valueOf(data.readInt()));
        beeElement.getElementById("production-text", Text.class)
                .setValue(String.valueOf(data.readInt()));

        val giftedBonusElement = (GlossaryBeeGiftedBonusElement) jsonSerializer
                .fromJson("ui/glossary/bee/glossary-bee-element-gifted-bonus.json", jsonContext);
        giftedBonusElement.setCharacteristics(data.readStringList());
        beeElement.addAbility(giftedBonusElement);

        for (val ability : context.readCollection(data, GlossaryBeeAbilityElement.class))
            beeElement.addAbility(ability);

        beeElement.rescale();

        return beeElement;
    }

}
