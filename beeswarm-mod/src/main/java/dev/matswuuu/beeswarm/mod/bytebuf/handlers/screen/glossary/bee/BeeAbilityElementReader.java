package dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.glossary.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeAbilityElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.json.JsonContext;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeAbilityElementReader implements ByteBufReader<GlossaryBeeAbilityElement> {

    JsonContext jsonContext;

    public BeeAbilityElementReader(GlossaryBeeManager glossaryBeeManager) {
        jsonContext = glossaryBeeManager.getContext();
    }

    @Override
    public Class<?> getType() {
        return GlossaryBeeAbilityElement.class;
    }

    @Override
    public GlossaryBeeAbilityElement read(ByteBufReadContext context, AdvancedByteBuf data) {
        val name = data.readString();
        val abilityElement = (GlossaryBeeAbilityElement) Enginex.getJsonSerializer()
                .fromJson("ui/glossary/bee/glossary-bee-element-ability.json", jsonContext);
        abilityElement.getElementById("ability-name-text", Text.class)
                .setValue(String.format(I18NPattern.BEE_ABILITY_LOCALIZED_NAME_PATTERN, name));
        abilityElement.getElementById("description-text", Text.class)
                .setValue(String.format(I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN, name));
        abilityElement.setGifted(data.readBoolean());

        return abilityElement;
    }

}
