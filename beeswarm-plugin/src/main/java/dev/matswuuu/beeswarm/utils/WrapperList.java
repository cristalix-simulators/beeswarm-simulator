package dev.matswuuu.beeswarm.utils;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Stream;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WrapperList<T> implements Iterable<T> {

    List<T> list = new ArrayList<>();

    public int size() {
        return list.size();
    }

    public boolean isEmpty() {
        return list.isEmpty();
    }

    public boolean contains(T o) {
        return list.contains(o);
    }

    public @NotNull Iterator<T> iterator() {
        return list.iterator();
    }

    public @NotNull Object[] toArray() {
        return list.toArray();
    }

    public @NotNull <T1> T1[] toArray(@NotNull T1[] a) {
        return list.toArray(a);
    }

    public boolean add(T t) {
        return list.add(t);
    }

    public boolean remove(T o) {
        return list.remove(o);
    }

    public boolean containsAll(@NotNull Collection<T> c) {
        return new HashSet<>(list).containsAll(c);
    }

    public boolean addAll(@NotNull Collection<? extends T> c) {
        return list.addAll(c);
    }

    public boolean addAll(int index, @NotNull Collection<? extends T> c) {
        return list.addAll(index, c);
    }

    public boolean removeAll(@NotNull Collection<T> c) {
        return list.removeAll(c);
    }

    public boolean retainAll(@NotNull Collection<T> c) {
        return list.retainAll(c);
    }

    public void clear() {
        list.clear();
    }

    public T get(int index) {
        return list.get(index);
    }

    public T set(int index, T element) {
        return list.set(index, element);
    }

    public void add(int index, T element) {
        list.add(index, element);
    }

    public T remove(int index) {
        return list.remove(index);
    }

    public int indexOf(T o) {
        return list.indexOf(o);
    }

    public int lastIndexOf(T o) {
        return list.lastIndexOf(o);
    }

    public @NotNull ListIterator<T> listIterator() {
        return list.listIterator();
    }

    public @NotNull ListIterator<T> listIterator(int index) {
        return list.listIterator(index);
    }

    public @NotNull List<T> subList(int fromIndex, int toIndex) {
        return list.subList(fromIndex, toIndex);
    }

    public Stream<T> stream() {
        return list.stream();
    }

}
