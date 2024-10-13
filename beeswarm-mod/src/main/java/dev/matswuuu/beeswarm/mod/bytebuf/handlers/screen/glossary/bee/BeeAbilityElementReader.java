package dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.glossary.bee;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeAbilityPanel;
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

public class BeeAbilityElementReader implements ByteBufReader<GlossaryBeeAbilityPanel.Element> {

    @Override
    public Class<?> getType() {
        return GlossaryBeeAbilityPanel.Element.class;
    }

    @Override
    public GlossaryBeeAbilityPanel.Element read(ByteBufReadContext context, AdvancedByteBuf data) {
        return new GlossaryBeeAbilityPanel.Element(data.readString(), data.readString(), data.readBoolean());
    }

}
