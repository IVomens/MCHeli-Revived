package com.ivomens.mcheli.core.math;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListsTest {

    @Test
    void endsOfAList() {
        List<String> list = new ArrayList<>(List.of("a", "b", "c"));
        assertEquals("a", Lists.first(list));
        assertEquals("c", Lists.last(list));
        assertEquals("c", Lists.removeLast(list));
        assertEquals(List.of("a", "b"), list);
    }

    @Test
    void anEmptyListHasNoEnds() {
        List<String> empty = new ArrayList<>();
        assertThrows(NoSuchElementException.class, () -> Lists.first(empty));
        assertThrows(NoSuchElementException.class, () -> Lists.last(empty));
        assertThrows(NoSuchElementException.class, () -> Lists.removeLast(empty));
    }
}
