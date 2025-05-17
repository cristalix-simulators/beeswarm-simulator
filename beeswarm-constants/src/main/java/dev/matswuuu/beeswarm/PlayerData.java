package dev.matswuuu.beeswarm;

import lombok.experimental.UtilityClass;
import lombok.val;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class PlayerData {

    private static byte[] IDS = new byte[0];

    public final byte VIP = register(1);
    public final byte PERKS = register(2);

    public byte register(int id) {
        val newArray = new byte[IDS.length + 1];
        System.arraycopy(IDS, 0, newArray, 0, IDS.length);
        newArray[IDS.length] = (byte) id;
        IDS = newArray;
        return (byte) id;
    }

    public byte[] getIDs() {
        return IDS;
    }

}
