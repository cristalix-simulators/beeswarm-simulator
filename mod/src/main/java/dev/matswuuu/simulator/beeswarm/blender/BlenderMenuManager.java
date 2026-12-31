package dev.matswuuu.simulator.beeswarm.blender;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import lombok.Getter;

/**
 * Opens the {@link BlenderMenu}, or refreshes it, whenever the server sends the blender state.
 */
public class BlenderMenuManager implements Bean {

    @Getter
    private final BlenderMenu menu = new BlenderMenu();

    @Override
    public void init() {
        MessageService.registerListener(
                OpenBlenderMenuPayload.class, OpenBlenderMenuPayload.CHANNEL,
                payload -> {
                    menu.setData(payload);
                    menu.open();
                }
        );
    }

}
