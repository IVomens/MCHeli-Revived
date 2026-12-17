package com.ivomens.mcheli.core.math;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * The ends of a list, as Java 21's {@code List.getFirst()}, {@code getLast()} and {@code removeLast()} give them,
 * for the code that also builds for Minecraft 1.20.1 on Java 17. Same results and the same
 * {@link NoSuchElementException} for an empty list. A {@link java.util.Deque} has these methods since Java 6 and
 * keeps using its own.
 */
public final class Lists {

    private Lists() {
    }

    /** The first element; throws {@link NoSuchElementException} if the list is empty. */
    public static <E> E first(List<E> list) {
        if (list.isEmpty()) {
            throw new NoSuchElementException();
        }
        return list.get(0);
    }

    /** The last element; throws {@link NoSuchElementException} if the list is empty. */
    public static <E> E last(List<E> list) {
        if (list.isEmpty()) {
            throw new NoSuchElementException();
        }
        return list.get(list.size() - 1);
    }

    /** Removes and returns the last element; throws {@link NoSuchElementException} if the list is empty. */
    public static <E> E removeLast(List<E> list) {
        if (list.isEmpty()) {
            throw new NoSuchElementException();
        }
        return list.remove(list.size() - 1);
    }
}
