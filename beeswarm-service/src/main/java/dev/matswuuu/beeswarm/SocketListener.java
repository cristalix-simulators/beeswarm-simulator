package dev.matswuuu.beeswarm;

import ru.cristalix.core.network.CorePackage;

public @interface SocketListener {

    Class<? extends CorePackage> value();

    // parameters: RealmId, Packet

}
