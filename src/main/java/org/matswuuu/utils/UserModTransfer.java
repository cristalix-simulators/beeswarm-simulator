package org.matswuuu.utils;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import dev.xdark.feder.NetUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.user.User;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.wada.Wada;

import java.lang.reflect.Method;
import java.util.*;
import java.util.function.BiConsumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserModTransfer {

    private static Map<UUID, List<PacketPlayOutCustomPayload>> playersState = new HashMap<>();
    private static Method writeItem;
    private static Method readItem;

    static {
        try {
            writeItem = PacketDataSerializer.class.getDeclaredMethod("writeItem", net.minecraft.server.v1_12_R1.ItemStack.class);
        } catch (NoSuchMethodException e) {
            try {
                writeItem = PacketDataSerializer.class.getDeclaredMethod("a", net.minecraft.server.v1_12_R1.ItemStack.class);
            } catch (NoSuchMethodException ex) {
                throw new RuntimeException(ex);
            }
        }
        try {
            readItem = PacketDataSerializer.class.getDeclaredMethod("readItem");
        } catch (NoSuchMethodException e) {
            try {
                readItem = PacketDataSerializer.class.getDeclaredMethod("k");
            } catch (NoSuchMethodException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    ByteBuf buffer;
    PacketDataSerializer serializer;

    public UserModTransfer() {
        this(Unpooled.buffer());
    }

    public UserModTransfer(ByteBuf buffer) {
        this.buffer = buffer;
        serializer = new PacketDataSerializer(buffer);
    }

    public static void registerPlayerChannel(String channel, BiConsumer<Player, UserModTransfer> consumer) {
        Bukkit.getMessenger().registerIncomingPluginChannel(Wada.get().getBukkitPlugin(), channel, (s, player, data) ->
                consumer.accept(player, new UserModTransfer(Unpooled.wrappedBuffer(data))));
    }

    public static void registerUserChannel(String channel, BiConsumer<User, UserModTransfer> consumer) {
        Bukkit.getMessenger().registerIncomingPluginChannel(Wada.get().getBukkitPlugin(), channel, (s, player, data) -> {
            User user = player.getBungeePlayer();
            consumer.accept(user, new UserModTransfer(Unpooled.wrappedBuffer(data)));
        });
    }

    public static void addPlayerToQueue(Player player) {
        playersState.put(player.getUniqueId(), new ArrayList<>());
    }

    public static void removePlayerFromQueue(Player player) {
        val packets = playersState.remove(player.getUniqueId());
        val entityPlayer = ((CraftPlayer) player).getHandle();

        for (val packet : packets)
            send(packet, entityPlayer);
    }

    public UserModTransfer copy() {
        return new UserModTransfer(buffer.copy());
    }

    private static void send(PacketPlayOutCustomPayload packet, EntityPlayer entityPlayer) {
        entityPlayer.playerConnection.sendPacket(packet);
    }

    public void send(String channel, EntityPlayer entityPlayer) {
        val packet = new PacketPlayOutCustomPayload(channel, new PacketDataSerializer(serializer.copy()));

        val uuid = entityPlayer.getUniqueID();
        if (playersState.containsKey(uuid))
            playersState.get(uuid).add(packet);
        else
            send(packet, entityPlayer);
    }

    public void send(String channel, Player player) {
        send(channel, ((CraftPlayer) player).getHandle());
    }

    public void send(String channel, User user) {
        send(channel, user.getPlayer());
    }

    public void sendToPlayers(String channel, Collection<? extends Player> players) {
        for (val player : players)
            send(channel, player);
    }

    public void sendToUsers(String channel, Collection<User> users) {
        for (val player : users)
            send(channel, player);
    }

    public void send(String channel, Player... players) {
        for (val player : players)
            send(channel, player);
    }

    public void send(String channel) {
        sendToPlayers(channel, Bukkit.getOnlinePlayers());
    }

    public UserModTransfer writeItem(ItemStack item) {
        try {
            val nmsItem = CraftItemStack.asNMSCopy(item);
            writeItem.invoke(serializer, nmsItem);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return this;
    }

    public ItemStack readItem() {
        try {
            val craftItemStack = (net.minecraft.server.v1_12_R1.ItemStack) readItem.invoke(serializer);
            return craftItemStack.asBukkitCopy();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public UserModTransfer writeInt(int i) {
        buffer.writeInt(i);
        return this;
    }

    public int readInt() {
        return buffer.readInt();
    }

    public UserModTransfer writeLong(long l) {
        buffer.writeLong(l);
        return this;
    }

    public long readLong() {
        return buffer.readLong();
    }

    public UserModTransfer writeFloat(float f) {
        buffer.writeFloat(f);
        return this;
    }

    public float readFloat() {
        return buffer.readFloat();
    }

    public UserModTransfer writeDouble(double d) {
        buffer.writeDouble(d);
        return this;
    }

    public double readDouble() {
        return buffer.readDouble();
    }

    public UserModTransfer writeBoolean(boolean b) {
        buffer.writeBoolean(b);
        return this;
    }

    public boolean readBoolean() {
        return buffer.readBoolean();
    }

    public UserModTransfer writeByte(int i) {
        buffer.writeByte(i);
        return this;
    }

    public byte readByte() {
        return buffer.readByte();
    }

    public UserModTransfer writeChar(int c) {
        buffer.writeChar(c);
        return this;
    }

    public char readChar() {
        return buffer.readChar();
    }

    public UserModTransfer writeShort(int i) {
        buffer.writeShort(i);
        return this;
    }

    public short readShort() {
        return buffer.readShort();
    }

    public UserModTransfer writeString(String s) {
        NetUtil.writeUtf8(s, buffer);
        return this;
    }

    public String readString() {
        return NetUtil.readUtf8(buffer);
    }

    public UserModTransfer writeUUID(UUID uuid) {
        buffer.writeLong(uuid.getMostSignificantBits());
        buffer.writeLong(uuid.getLeastSignificantBits());
        return this;
    }

    public UUID readUUID() {
        return new UUID(buffer.readLong(), buffer.readLong());
    }

    public boolean isReadable() {
        return buffer.isReadable();
    }

}
