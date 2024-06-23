package org.matswuuu.utils;

import dev.matswuuu.AbstractSpringPlugin;
import dev.xdark.feder.NetUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.units.qual.A;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.math.V3;
import ru.cristalix.wada.Wada;

import java.lang.reflect.Method;
import java.util.*;
import java.util.function.BiConsumer;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdvancedModTransfer {

    private static final Map<UUID, List<PacketPlayOutCustomPayload>> playerPackets = new HashMap<>();
    private static final Map<UUID, Pair<Boolean, Boolean>> playerLoadStateMap = new HashMap<>();

    private static Method writeItem;
    private static Method readItem;
    private static AbstractSpringPlugin PLUGIN;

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

    @NonFinal
    AbstractSpringPlugin plugin;

    public AdvancedModTransfer() {
        this(Unpooled.buffer());
    }

    public AdvancedModTransfer(ByteBuf buffer) {
        this.buffer = buffer;
        serializer = new PacketDataSerializer(buffer);
    }

    public static void registerPlayerChannel(String channel, BiConsumer<Player, AdvancedModTransfer> consumer) {
        Bukkit.getMessenger().registerIncomingPluginChannel(PLUGIN, channel, (_, player, data) ->
                consumer.accept(player, new AdvancedModTransfer(Unpooled.wrappedBuffer(data))));
    }

    public static void registerUserChannel(String channel, BiConsumer<User, AdvancedModTransfer> consumer) {
        Bukkit.getMessenger().registerIncomingPluginChannel(PLUGIN, channel, (_, player, data) -> {
            User user = player.getBungeePlayer();
            consumer.accept(user, new AdvancedModTransfer(Unpooled.wrappedBuffer(data)));
        });
    }

    public static void addPlayerToQueue(Player player) {
        val uuid = player.getUniqueId();
        playerPackets.put(uuid, new ArrayList<>());
        playerLoadStateMap.put(uuid, new Pair<>(false, false));
    }

    public static void changeModState(Player player) {
        val uuid = player.getUniqueId();
        playerLoadStateMap.get(uuid).setFirst(true);

        removePlayerFromQueue(player);
    }

    public static void changeDataState(Player player) {
        val uuid = player.getUniqueId();
        playerLoadStateMap.get(uuid).setSecond(true);

        removePlayerFromQueue(player);
    }

    public static void removePlayerFromQueue(Player player) {
        val uuid = player.getUniqueId();
        val state = playerLoadStateMap.get(uuid);
        if (!state.getFirst() || !state.getSecond()) return;

        playerLoadStateMap.remove(uuid);
        val packets = playerPackets.remove(uuid);
        if (packets == null) return;

        val entityPlayer = ((CraftPlayer) player).getHandle();
        for (val packet : packets)
            send(packet, entityPlayer);
    }

    public AdvancedModTransfer copy() {
        return new AdvancedModTransfer(buffer.copy());
    }

    private static void send(PacketPlayOutCustomPayload packet, EntityPlayer entityPlayer) {
        entityPlayer.playerConnection.sendPacket(packet);
    }

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public void setPlugin(AbstractSpringPlugin plugin) {
        this.plugin = plugin;
        PLUGIN = plugin;
    }

    public void send(String channel, EntityPlayer entityPlayer) {
        val packet = new PacketPlayOutCustomPayload(channel, new PacketDataSerializer(serializer.copy()));

        val uuid = entityPlayer.getUniqueID();
        val list = playerPackets.get(uuid);
        if (list == null) send(packet, entityPlayer);
        else list.add(0, packet);
    }

    public void send(String channel, Player player) {
        val handle = ((CraftPlayer) player).getHandle();
        if (handle != null) send(channel, handle);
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

    public AdvancedModTransfer writeItem(ItemStack item) {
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

    public AdvancedModTransfer writeInt(int i) {
        buffer.writeInt(i);
        return this;
    }

    public int readInt() {
        return buffer.readInt();
    }

    public AdvancedModTransfer writeLong(long l) {
        buffer.writeLong(l);
        return this;
    }

    public long readLong() {
        return buffer.readLong();
    }

    public AdvancedModTransfer writeFloat(float f) {
        buffer.writeFloat(f);
        return this;
    }

    public float readFloat() {
        return buffer.readFloat();
    }

    public AdvancedModTransfer writeDouble(double d) {
        buffer.writeDouble(d);
        return this;
    }

    public double readDouble() {
        return buffer.readDouble();
    }

    public AdvancedModTransfer writeBoolean(boolean b) {
        buffer.writeBoolean(b);
        return this;
    }

    public boolean readBoolean() {
        return buffer.readBoolean();
    }

    public AdvancedModTransfer writeByte(int i) {
        buffer.writeByte(i);
        return this;
    }

    public byte readByte() {
        return buffer.readByte();
    }

    public AdvancedModTransfer writeChar(int c) {
        buffer.writeChar(c);
        return this;
    }

    public char readChar() {
        return buffer.readChar();
    }

    public AdvancedModTransfer writeShort(int i) {
        buffer.writeShort(i);
        return this;
    }

    public short readShort() {
        return buffer.readShort();
    }

    public AdvancedModTransfer writeString(String s) {
        NetUtil.writeUtf8(s, buffer);
        return this;
    }

    public String readString() {
        return NetUtil.readUtf8(buffer);
    }

    public AdvancedModTransfer writeUUID(UUID uuid) {
        buffer.writeLong(uuid.getMostSignificantBits())
                .writeLong(uuid.getLeastSignificantBits());
        return this;
    }

    public UUID readUUID() {
        return new UUID(buffer.readLong(), buffer.readLong());
    }

    public AdvancedModTransfer writeByteArray(byte[] array) {
        writeInt(array.length);
        for (var i : array)
            writeByte(i);

        return this;
    }

    public byte[] readByteArray() {
        var length = readInt();
        var array = new byte[length];

        for (int i = 0; i < length; i++)
            array[i] = readByte();

        return array;
    }

    public AdvancedModTransfer writeShortArray(short[] array) {
        writeInt(array.length);
        for (var i : array)
            writeShort(i);

        return this;
    }

    public short[] readShortArray() {
        var length = readInt();
        var array = new short[length];

        for (int i = 0; i < length; i++)
            array[i] = readShort();

        return array;
    }

    public AdvancedModTransfer writeIntArray(int[] array) {
        writeInt(array.length);
        for (var i : array)
            writeInt(i);

        return this;
    }

    public int[] readIntArray() {
        var length = readInt();
        var array = new int[length];

        for (int i = 0; i < length; i++)
            array[i] = readInt();

        return array;
    }

    public AdvancedModTransfer writeLongArray(long[] array) {
        writeInt(array.length);
        for (var i : array)
            writeLong(i);

        return this;
    }

    public long[] readLongArray() {
        var length = readInt();
        var array = new long[length];

        for (int i = 0; i < length; i++)
            array[i] = readLong();

        return array;
    }

    public AdvancedModTransfer writeFloatArray(float[] array) {
        writeInt(array.length);
        for (var i : array)
            writeFloat(i);

        return this;
    }

    public float[] readFloatArray() {
        var length = readInt();
        var array = new float[length];

        for (int i = 0; i < length; i++)
            array[i] = readFloat();

        return array;
    }

    public AdvancedModTransfer writeDoubleArray(double[] array) {
        writeInt(array.length);
        for (var i : array)
            writeDouble(i);

        return this;
    }

    public double[] readDoubleArray() {
        var length = readInt();
        var array = new double[length];

        for (int i = 0; i < length; i++)
            array[i] = readDouble();

        return array;
    }

    public AdvancedModTransfer writeStringArray(String[] array) {
        writeInt(array.length);
        for (var i : array)
            writeString(i);

        return this;
    }

    public String[] readStringArray() {
        var length = readInt();
        var array = new String[length];

        for (int i = 0; i < length; i++)
            array[i] = readString();

        return array;
    }

    public AdvancedModTransfer writeStringCollection(Collection<String> collection) {
        writeInt(collection.size());
        for (var i : collection)
            writeString(i);

        return this;
    }

    public Collection<String> readStringCollection() {
        var length = readInt();
        var set = new HashSet<String>();

        for (int i = 0; i < length; i++)
            set.add(readString());

        return set;
    }

    public AdvancedModTransfer writeMap(Map<?, ?> map) {
        writeInt(map.size());
        for (var e : map.entrySet())
            writePrimitive(e.getKey()).writePrimitive(e.getValue());

        return this;
    }

    private AdvancedModTransfer writePrimitive(Object object) {
        var clazz = object.getClass();
        if (clazz == Byte.class)
            writeByte((int) object);
        else if (clazz == Short.class)
            writeShort((int) object);
        else if (clazz == Integer.class)
            writeInt((int) object);
        else if (clazz == Long.class)
            writeLong((long) object);
        else if (clazz == Float.class)
            writeFloat((float) object);
        else if (clazz == Double.class)
            writeDouble((double) object);
        else if (clazz == String.class)
            writeString((String) object);
        else if (clazz == UUID.class)
            writeUUID((UUID) object);
        else
            throw new RuntimeException("Unexpected class: " + clazz);

        return this;
    }

    @SuppressWarnings("unchecked")
    public <K, V> Map<K, V> readMap(Class<K> keyClass, Class<V> valueClass) {
        var size = readInt();

        var map = new HashMap<K, V>();
        for (int i = 0; i < size; i++) {
            var key = (K) readPrimitive(keyClass);
            var value = (V) readPrimitive(valueClass);

            map.put(key, value);
        }

        return map;
    }

    private Object readPrimitive(Class<?> clazz) {
        if (clazz == Byte.class || clazz == byte.class)
            return readByte();
        else if (clazz == Short.class || clazz == short.class)
            return readShort();
        else if (clazz == Integer.class || clazz == int.class)
            return readInt();
        else if (clazz == Long.class || clazz == long.class)
            return readLong();
        else if (clazz == Float.class || clazz == float.class)
            return readFloat();
        else if (clazz == Double.class || clazz == double.class)
            return readDouble();
        else if (clazz == String.class)
            return readString();
        else if (clazz == UUID.class)
            return readUUID();
        else
            throw new RuntimeException("Unexpected class: " + clazz);
    }

    public AdvancedModTransfer writeV3(V3 v3) {
        writeDouble(v3.getX());
        writeDouble(v3.getY());
        writeDouble(v3.getZ());

        return this;
    }

    public AdvancedModTransfer writeV3(Location location) {
        writeDouble(location.getX());
        writeDouble(location.getY());
        writeDouble(location.getZ());

        return this;
    }

    public V3 readV3() {
        return new V3(readDouble(), readDouble(), readDouble());
    }

    public AdvancedModTransfer writeData(AdvancedModTransfer modTransfer) {
        getBuffer().writeBytes(modTransfer.getBuffer());
        return this;
    }

    public boolean isReadable() {
        return buffer.isReadable();
    }

}
