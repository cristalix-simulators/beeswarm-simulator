package dev.matswuuu.beeswarm.restart;

import lombok.EqualsAndHashCode;
import lombok.Value;
import ru.cristalix.core.network.CorePackage;

@EqualsAndHashCode(callSuper = true)
@Value
public class RestartScheduledPackage extends CorePackage {

    String reason;
    long restartTime;

}
