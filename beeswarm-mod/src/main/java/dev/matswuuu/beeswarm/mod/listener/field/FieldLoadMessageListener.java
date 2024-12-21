package dev.matswuuu.beeswarm.mod.listener.field;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.field.Field;
import dev.matswuuu.beeswarm.mod.service.field.FieldService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldLoadMessageListener implements MessageListener<Field> {

    @AutowiredBean
    FieldService fieldService;

    @Override
    public Class<Field> getObjectType() {
        return Field.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.FIELDS_LOAD;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context, Collection<Field> object) {
        for (val field : object)
            fieldService.addField(field);
    }

}
