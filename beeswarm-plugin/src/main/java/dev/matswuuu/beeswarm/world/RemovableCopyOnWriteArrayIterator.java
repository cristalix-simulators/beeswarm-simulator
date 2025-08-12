package dev.matswuuu.beeswarm.world;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.concurrent.CopyOnWriteArrayList;

@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class RemovableCopyOnWriteArrayIterator<E> implements ListIterator<E> {

    final CopyOnWriteArrayList<E> list;

    int cursor = 0;
    int lastRet = -1;

    @Override
    public boolean hasNext() {
        return cursor < list.size();
    }

    @Override
    public E next() {
        if (!hasNext())
            throw new NoSuchElementException();
        lastRet = cursor;
        return list.get(cursor++);
    }

    @Override
    public void remove() {
        if (lastRet < 0)
            throw new IllegalStateException("next() not called or already removed");
        list.remove(lastRet);
        cursor = lastRet;
        lastRet = -1;
    }

    @Override
    public void set(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean hasPrevious() {
        return cursor > 0;
    }

    @Override
    public E previous() {
        if (!hasPrevious())
            throw new NoSuchElementException();
        lastRet = --cursor;
        return list.get(cursor);
    }

    @Override
    public int nextIndex() {
        return cursor;
    }

    @Override
    public int previousIndex() {
        return cursor - 1;
    }

}
