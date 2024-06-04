package org.matswuuu.guide;

import ru.cristalix.wada.module.flexiblenpc.IFlexibleNPC;
import ru.cristalix.wada.module.patharrows.PathArrow;

public record GuideNPC(IFlexibleNPC npc,
                       PathArrow path) {
}
