package dev.matswuuu.beeswarm.service.bee.ability.goo.glob;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import org.springframework.stereotype.Service;

@Service
public class GlobDescriptionService implements DescriptionService {

    @Override
    public String getDescription(JsonObject jsonObject) {
        return "";
    }

}
