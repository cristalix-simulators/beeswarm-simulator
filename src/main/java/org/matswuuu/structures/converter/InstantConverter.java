package org.matswuuu.structures.converter;

import lombok.Getter;
import org.matswuuu.structures.Structure;

@Getter
public class InstantConverter extends Structure {
    public InstantConverter(int[] loc, String channel) {
        super(loc, channel, 15 * 60);
    }
}
