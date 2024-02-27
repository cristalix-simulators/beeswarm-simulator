package org.matswuuu.structure.blender;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BlenderItem {
    private final String name;
    private final String displayName;
    private final String description;
    private final String[] craftItems;
    private final String[] craftValues;
    private final int total;
}
