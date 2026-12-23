package com.example.catatanmeeting.data;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ConvertersTest {

    @Test
    public void actionItems_roundTripPreservesValues() {
        List<ActionItem> items = new ArrayList<>();
        items.add(new ActionItem("A-1", "Siapkan laporan", true));
        items.add(new ActionItem("A-2", "Kirim notulen", false));

        List<ActionItem> converted = Converters.toActionItemList(
                Converters.fromActionItemList(items));

        assertEquals(2, converted.size());
        assertEquals("Siapkan laporan", converted.get(0).getText());
        assertTrue(converted.get(0).isDone());
        assertEquals("A-2", converted.get(1).getId());
    }

    @Test
    public void actionItems_emptyOrNullInputReturnsEmptyList() {
        assertTrue(Converters.toActionItemList(null).isEmpty());
        assertTrue(Converters.toActionItemList("").isEmpty());
        assertEquals("[]", Converters.fromActionItemList(null));
    }
}
