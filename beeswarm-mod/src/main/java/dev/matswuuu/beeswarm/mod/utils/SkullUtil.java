package dev.matswuuu.beeswarm.mod.utils;

import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagList;
import dev.xdark.clientapi.nbt.NBTTagString;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.apache.commons.codec.digest.DigestUtils;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Formatter;
import java.util.UUID;

@UtilityClass
public class SkullUtil {

    public ItemStack createSkullWithSkin(String skinUrl) {
        val skinURLList = NBTTagList.of();
        skinURLList.add(NBTTagCompound.of(
                CollectionUtils.mapOf("Value", NBTTagString.of(skinUrl)))
        );

        val skinDigestList = NBTTagList.of();
        skinDigestList.add(NBTTagCompound.of(
                CollectionUtils.mapOf("Value", NBTTagString.of(DigestUtils.sha1Hex(skinUrl))))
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
