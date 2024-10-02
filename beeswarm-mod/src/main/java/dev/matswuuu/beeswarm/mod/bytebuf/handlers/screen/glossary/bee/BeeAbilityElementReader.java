package dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.glossary.bee;

import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeAbilityElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.BeeGlossaryManager;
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

    public BeeAbilityElementReader(BeeGlossaryManager beeGlossaryManager) {
        jsonContext = beeGlossaryManager.getContext();
    }

    @Override
    public Class<?> getType() {
        return GlossaryBeeAbilityElement.class;
    }

    @Override
    public GlossaryBeeAbilityElement read(ByteBufReadContext context, AdvancedByteBuf data) {
        val abilityElement = (GlossaryBeeAbilityElement) Enginex.getJsonSerializer()
                .fromJson("ui/glossary/bee/glossary-bee-element-ability.json", jsonContext);
        abilityElement.getElementById("ability-name-text", Text.class)
                .setValue(data.readString());
        abilityElement.getElementById("ability-name-text", Text.class)
                .setValue(data.readString());
        abilityElement.setGifted(data.readBoolean());

        return abilityElement;
    }

}
