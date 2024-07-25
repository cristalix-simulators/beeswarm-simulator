package dev.matswuuu.beeswarm.utils;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

@Getter
public class IndexedHashMap<K, V> extends HashMap<K, V> {

    ArrayList<K> keyList = new ArrayList<>();
    ArrayList<V> valueList = new ArrayList<>();

    public List<K> keyList() {
        return keyList;
    }

    public List<V> valueList() {
        return valueList;
    }

    @Override
    public V put(K key, V value) {
        keyList.remove(key);
        keyList.add(key);
        valueList.remove(value);
        valueList.add(value);
        return super.put(key, value);
    }

    public int indexOfKey(K key) {
        return keyList.indexOf(key);
    }

    public int indexOfValue(V key) {
        return valueList.indexOf(key);
    }

    public K getKey(int index) {
        return keyList.get(index);
    }

    public V getValue(int index) {
        return valueList.get(index);
    }

}
