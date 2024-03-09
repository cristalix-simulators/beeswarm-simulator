package org.matswuuu.structures.blender;

import lombok.Getter;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;

@Getter
public class Blender extends Structure {
    public Blender() {
        super("bss:press_blender", new int[]{5, 101, 5}, 1);
    }
}
