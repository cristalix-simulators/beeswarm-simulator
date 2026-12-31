package dev.matswuuu.simulator.beeswarm.instantconverter;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import lombok.Getter;

/**
 * Opens the {@link InstantConverterMenu} whenever the server sends a conversion preview.
 */
public class InstantConverterMenuManager implements Bean {

    @Getter
    private final InstantConverterMenu menu = new InstantConverterMenu();

    @Override
    public void init() {
        MessageService.registerListener(
                OpenInstantConverterMenuPayload.class, OpenInstantConverterMenuPayload.CHANNEL,
                payload -> {
                    menu.setConversion(payload);
                    menu.open();
                }
        );
    }

}
