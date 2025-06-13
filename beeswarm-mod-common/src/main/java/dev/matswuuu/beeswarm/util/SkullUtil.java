package dev.matswuuu.beeswarm.util;

import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagList;
import dev.xdark.clientapi.nbt.NBTTagString;
import lombok.experimental.UtilityClass;
import lombok.val;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@UtilityClass
public class SkullUtil {

    private static String sha1Hex(String input) {
        try {
            val md = MessageDigest.getInstance("SHA-1");
            val digest = md.digest(input.getBytes());
            val hexString = new StringBuilder();
            for (val b : digest) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-1 algorithm not available", e);
        }
    }

    public ItemStack createSkullWithSkin(String skinUrl) {
        val skinURLList = NBTTagList.of();
        skinURLList.add(NBTTagCompound.of(
                CollectionUtils.mapOf("Value", NBTTagString.of(skinUrl)))
        );

        val skinDigestList = NBTTagList.of();
        skinDigestList.add(NBTTagCompound.of(
                CollectionUtils.mapOf("Value", NBTTagString.of(sha1Hex(skinUrl))))
        );

        val properties = NBTTagCompound.of();
        properties.put("skinURL", skinURLList);
        properties.put("skinDigest", skinDigestList);

        val skullOwner = NBTTagCompound.of();
        skullOwner.put("Id", UUID.randomUUID().toString());
        skullOwner.put("Properties", properties);

        val itemStack = ItemStack.of(Item.of("minecraft:skull"), 1, 3);
        val nbt = NBTTagCompound.of();
        nbt.put("SkullOwner", skullOwner);
        itemStack.setTagCompound(nbt);

        return itemStack;
    }

}
