package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.quest.provider.QuestProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.quest.Quest;

import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class QuestService {

    Set<QuestProvider> questProviders;

    private QuestProvider getQuestProvider(String providerKey) {
        return questProviders.stream()
                .filter(questProvider -> questProvider.getKey().equals(providerKey))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown quest provider key: " + providerKey));
    }

    public void startQuest() {

    }

    public void endQuest() {

    }

}
