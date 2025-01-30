package dev.matswuuu.beeswarm.service.mob;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MobService {

    ObjectMapper objectMapper;

    @SuppressWarnings("unchecked")
    @SneakyThrows
    public <T extends AbstractMob<?>> T createMob(Class<?> type, JsonElement json) {
        return (T) objectMapper.readValue(json.toString(), type);
    }

}
