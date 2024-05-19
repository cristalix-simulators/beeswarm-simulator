package org.matswuuu.utils;

import dev.xdark.clientapi.event.network.PluginMessage;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.ItemTools;
import dev.xdark.feder.NetUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdvancedModTransfer {

    ByteBuf buffer;

    public AdvancedModTransfer() {
        this(Unpooled.buffer());
    }

    public AdvancedModTransfer(ByteBuf buffer) {
        this.buffer = buffer;
    }

    public static void registerChannel(String channel, Consumer<AdvancedModTransfer> consumer) {
        Enginex.registerEvent(PluginMessage.class, event -> {
            if (event.getChannel().equals(channel))
                consumer.accept(new AdvancedModTransfer(event.getData().retain()));
        });
    }

    public AdvancedModTransfer copy() {
        return new AdvancedModTransfer(buffer.copy());
    }

    public AdvancedModTransfer send(String channel) {
        Enginex.getClientConnection().sendPayload(channel, buffer);
        return this;
    }

    public AdvancedModTransfer writeItem(ItemStack item) {
        ItemTools.write(item, buffer);
        return this;
    }

    public ItemStack readItem() {
        return ItemTools.read(buffer);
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

    public AdvancedModTransfer writeMap(Map<Object, Object> map) {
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

    public V3 readV3() {
        return new V3(readDouble(), readDouble(), readDouble());
    }

    public boolean isReadable() {
        return buffer.isReadable();
    }

}
