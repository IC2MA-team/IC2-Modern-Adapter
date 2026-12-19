package com.shipovskijkorp.ic2modernadapter.storage;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class StorageSpecTest {
    @Test void originalSizesAndPortableBehavior() {
        assertArrayEquals(new int[]{27,45,45,63,126,0,0,0,0,4,54},
                java.util.Arrays.stream(StorageSpec.values()).mapToInt(s -> s.slots).toArray());
        assertArrayEquals(new int[]{0,0,0,0,0,32000,32000,128000,1024000,24000,0},
                java.util.Arrays.stream(StorageSpec.values()).mapToInt(s -> s.capacity).toArray());
        for (StorageSpec s : StorageSpec.values()) assertEquals(s != StorageSpec.TANK && s != StorageSpec.PERSONAL_SAFE, s.portable());
    }
    @Test void originalGuiDimensionsAndPlayerInventoryPositions() {
        for (StorageSpec s : StorageSpec.values()) {
            assertSame(s,StorageSpec.find(s.id));
            if (s.box()) assertEquals(s.slots,s.rows()*s.columns());
            assertTrue(s.playerY()+58+16 <= s.height());
            assertTrue(s.columns()*18+14 <= s.width());
        }
        assertEquals(338,StorageSpec.IRIDIUM_BOX.width());
        assertEquals(238,StorageSpec.IRIDIUM_BOX.height());
        assertEquals(155+1,StorageSpec.IRIDIUM_BOX.playerY());
        assertEquals(166,StorageSpec.WOOD_BOX.height());
        assertEquals(202,StorageSpec.IRON_BOX.height());
        assertEquals(176,StorageSpec.PERSONAL_SAFE.width());
        assertEquals(222,StorageSpec.PERSONAL_SAFE.height());
        assertEquals(140,StorageSpec.PERSONAL_SAFE.playerY());
    }
    @Test void fillAndDrainRespectCapacityAndDoNotLoseFluid() {
        var random = new java.util.Random(222);
        for (StorageSpec s : StorageSpec.values()) {
            for (int i=0;i<10000;i++) {
                int stored=random.nextInt(s.capacity+1), requested=random.nextInt(2048001);
                int filled=s.fillAmount(stored,requested), drained=s.drainAmount(stored+filled,requested);
                assertEquals(Math.min(requested,s.capacity-stored),filled);
                assertEquals(Math.min(requested,stored+filled),drained);
                assertTrue(stored+filled-drained>=0 && stored+filled-drained<=s.capacity);
            }
            assertEquals(0,s.fillAmount(s.capacity,Integer.MAX_VALUE));
            assertEquals(0,s.fillAmount(0,-1));
            assertEquals(0,s.drainAmount(0,Integer.MAX_VALUE));
            assertEquals(0,s.drainAmount(s.capacity,-1));
        }
    }
    @Test void standardTankComparatorMatchesOriginalRange() {
        var s=StorageSpec.TANK;
        assertEquals(0,s.comparator(0));
        assertEquals(1,s.comparator(1));
        assertEquals(8,s.comparator(12000));
        assertEquals(15,s.comparator(24000));
        for(int i=1;i<=s.capacity;i++) {
            assertTrue(s.comparator(i)>=s.comparator(i-1));
            assertTrue(s.comparator(i)<=15);
        }
        assertEquals(0,StorageSpec.IRIDIUM_TANK.comparator(1024000));
    }
}
