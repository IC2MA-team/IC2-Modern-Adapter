package com.shipovskijkorp.ic2modernadapter.content;
import com.shipovskijkorp.ic2modernadapter.content.block.SheetRules;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SheetRulesTest {
    @Test void trampolineAndWoolCollisionRules() {
        assertEquals(16,SheetRules.MAX_SPAN_SEARCH);
        assertFalse(SheetRules.canBounce(-0.399)); assertTrue(SheetRules.canBounce(-0.4));
        assertEquals(0.8,SheetRules.bounce(-1,false,false),1e-9);
        assertEquals(1.3,SheetRules.bounce(-1,true,true),1e-9);
        assertEquals(0.1,SheetRules.bounce(-1,false,true),1e-9);
        assertTrue(SheetRules.woolPassThrough(true,1.125,1.125,0.6));
        assertTrue(SheetRules.woolPassThrough(false,0.5,1.125,0.6));
        assertFalse(SheetRules.woolPassThrough(false,1.125,1.125,0.6));
    }
}
