package org.matswuuu.utils;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import net.minecraft.server.v1_12_R1.NBTTagList;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

@Getter
@Builder
public class ItemBuilder {
    public Material material;
    public String name;
    public String localizedName;
    public String[] lore;
    public boolean unbreakable;
    public String[] destroyBlocks;
    public HashMap<String, String> stringTags;

    public ItemStack toItemStack() {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta meta = itemStack.getItemMeta();

        meta.setDisplayName(name);
        meta.setLocalizedName(localizedName);
        if (lore != null) meta.setLore(Arrays.asList(lore));
        meta.setUnbreakable(unbreakable);

        itemStack.setItemMeta(meta);

        val nmsItem = CraftItemStack.asNMSCopy(itemStack);

        NBTTagList idsTag = new NBTTagList();
        if (destroyBlocks != null) {
            for (String s : destroyBlocks) {
                idsTag.add(new NBTTagString("minecraft:" + s));
            }
        }

        NBTTagCompound tag = nmsItem.hasTag() ? nmsItem.getTag() : new NBTTagCompound();

        tag.set("CanDestroy", idsTag);
        stringTags.forEach((k, v) -> tag.set(k, new NBTTagString(v)));
        tag.set("AttributeModifiers", new NBTTagList());

        nmsItem.setTag(tag);
        itemStack = CraftItemStack.asBukkitCopy(nmsItem);

        return itemStack;
    }
}
