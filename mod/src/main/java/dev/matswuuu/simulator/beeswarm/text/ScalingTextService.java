package dev.matswuuu.simulator.beeswarm.text;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import dev.matswuuu.simulator.util.MessageUtils;

import java.util.HashSet;
import java.util.Set;

/**
 * Shows the texts the server sends ({@link ScalingTextsPayload}) as {@link ScalingText}s.
 */
public class ScalingTextService implements Bean {

    @Override
    public void init() {
        MessageService.registerListener(ScalingTextsPayload.class, ScalingTextsPayload.CHANNEL, this::onTexts);
    }

    private void onTexts(ScalingTextsPayload payload) {
        if (payload.getTexts() == null) return;

        Set<String> tags = new HashSet<>();
        for (ScalingTextData data : payload.getTexts()) {
            if (data != null && data.getTag() != null && tags.add(data.getTag())) {
                ScalingText.removeTagged(data.getTag());
            }
        }

        for (ScalingTextData data : payload.getTexts()) {
            if (data == null || data.getPos() == null || data.getText() == null) continue;
            ScalingText.show(MessageUtils.from(data.getPos()), data.getText(), data.getTag());
        }
    }

}
