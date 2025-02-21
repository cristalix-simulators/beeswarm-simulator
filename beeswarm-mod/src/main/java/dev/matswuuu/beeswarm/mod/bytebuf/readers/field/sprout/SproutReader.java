package dev.matswuuu.beeswarm.mod.bytebuf.readers.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.TextInfo;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.beeswarm.mod.element.notice.BlockInfoNotice;
import dev.matswuuu.beeswarm.mod.element.reward.ItemRewardScreen;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.Comparator;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutReader implements ByteBufReader<Sprout> {

    DynamicElementService dynamicElementService;

    private void open() {
        val screen = new ItemRewardScreen();
        dynamicElementService.addLoadingElement(screen);
        screen.open();
    }

    @Override
    public Class<?> getType() {
        return Sprout.class;
    }

    @Override
    public Sprout read(ByteBufReadContext context, AdvancedByteBuf source) {
        val field = source.readString();
        val world = source.readString();
        val id = source.readUUID();
        val title = source.readString();
        val health = source.readInt();
        val timeRemove = source.readLong();
        val textInfo = new TextInfo()
                .setTitle(title)
                .addText(I18N.BEESWARM_FIELD_SPROUT_INFO_DAMAGE, "?", "?")
                .addText(I18N.BEESWARM_FIELD_SPROUT_INFO_TOTAL_DAMAGE, "?")
                .addText(I18N.BEESWARM_FIELD_SPROUT_INFO_HEALTH, "?")
                .addText(I18N.BEESWARM_FIELD_SPROUT_INFO_TIME_LEFT, "?");
        val blocks = source.readV3List();
        blocks.sort(Comparator.comparingDouble(V3::getY));
        val mid = blocks.get(1).clone().add(0.5);
        val notice = new BlockInfoNotice(blocks)
                .setWorldName(world)
                .setMid(mid)
                .setText(I18N.BEESWARM_ELEMENT_NOTICE_PRESS_RMB)
                .setRunnable(this::open);

        return Sprout.builder()
                .textInfo(textInfo)
                .field(field)
                .id(id)
                .health(health)
                .timeRemove(timeRemove)
                .notice(notice)
                .build();
    }

}
