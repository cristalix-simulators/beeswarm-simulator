package dev.matswuuu.beeswarm.mod.bytebuf.readers.entity;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.utils.SkullUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@Component
public class BeeReader implements ByteBufReader<ClientBee> {

    @Override
    public Class<?> getType() {
        return ClientBee.class;
    }

    @Override
    public ClientBee read(ByteBufReadContext context, AdvancedByteBuf source) {
        val name = source.readString();
        val index = source.readInt();
        val url = String.format(I18NPattern.BEE_ITEM_TEXTURE_PATTERN, name);
        val texture = SkullUtil.createSkullWithSkin(url);

        val player = Enginex.getPlayer();
        val playerV3 = new V3(player.getX(), player.getY(), player.getZ());
        return ClientBee.builder()
                .name(name)
                .index(index)
                .texture(texture)
                .target(playerV3)
                .build();
    }

}
