package dev.matswuuu.beeswarm.realm.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.realm.RealmSelectionMenu;
import dev.matswuuu.beeswarm.realm.payload.RealmSelectionMenuOpenPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class RealmSelectionMenuOpenPayloadListener
        implements PayloadListener<RealmSelectionMenuOpenPayload> {

    @Override
    public Class<RealmSelectionMenuOpenPayload> getObjectType() {
        return RealmSelectionMenuOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.REALM_SELECTION_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(RealmSelectionMenuOpenPayload payload) {
        val realms = payload.getRealms();
        new RealmSelectionMenu(realms).open();
    }

}
