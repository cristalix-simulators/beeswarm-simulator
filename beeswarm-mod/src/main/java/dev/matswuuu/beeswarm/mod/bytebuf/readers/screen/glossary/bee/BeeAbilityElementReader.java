package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen.glossary.bee;

import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeAbilityPanel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

@Component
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
