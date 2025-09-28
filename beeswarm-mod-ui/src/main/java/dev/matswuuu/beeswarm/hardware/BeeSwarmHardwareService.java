package dev.matswuuu.beeswarm.hardware;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hardware.payload.ClientHardwarePayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.twindetector.HardwareService;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class BeeSwarmHardwareService extends HardwareService implements Manager {

    public BeeSwarmHardwareService() {
        super(Enginex.getClientApi());
    }

    @Override
    public void initialize() {
        Enginex.getTimerManager().after(60, self -> sendClientData());
    }

    private void sendClientData() {
        val hardware = getHardware();
        val payload = new ClientHardwarePayload(hardware);
        MessageService.get().sendJson(MessageChannel.CLIENT_INFO, payload);
    }

}
