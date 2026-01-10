package dev.matswuuu.beeswarm.booster.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.cristalix.core.network.CorePackage;

public abstract class BoosterPayload extends CorePackage {

}
