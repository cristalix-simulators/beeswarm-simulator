package dev.matswuuu.beeswarm.mod.listener.hive.screen;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.BeeService;
import dev.matswuuu.beeswarm.mod.hive.element.HiveInfoScreen;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Objects;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveInfoScreenOpenMessageListener
        implements MessageListener<AdvancedByteBuf> {

    BeeService beeService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_INFO_SCREEN_OPEN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val bees = beeService.getBees().stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        val discoveredBees = object.readStringSet();
        new HiveInfoScreen(beeService.getBeeDataMap(), bees, discoveredBees).open();
    }

}
