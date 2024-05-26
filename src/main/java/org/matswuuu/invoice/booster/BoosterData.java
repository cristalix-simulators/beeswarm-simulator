package org.matswuuu.invoice.booster;

import org.matswuuu.user.Stats;

public record BoosterData(String name,
                          boolean global,
                          Stats buff,
                          String emoji,
                          int hours) {
}
