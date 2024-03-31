package org.matswuuu.item.special.jellybeans;

import org.matswuuu.user.Stats;

import java.util.Map;

public record Bean(String name, Map<Stats, Double> buffs) {}
