package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreativeVisibilityTest {
    @Test void catalogueDoesNotRequireDevelopmentStatusOrReferenceManifest() {
        assertEquals(NativeContent.CREATIVE_ITEMS, CreativeVisibility.orderedStaticItems());
        for (String id : CreativeVisibility.orderedStaticItems()) {
            assertTrue(CreativeVisibility.isVisible(NativeContent.NAMESPACE, id), id);
            assertFalse(CreativeVisibility.isVisible("minecraft", id), id);
        }
        assertTrue(CreativeVisibility.isVisible(NativeContent.NAMESPACE, "distilled_water_bucket"));
        assertFalse(CreativeVisibility.isVisible(NativeContent.NAMESPACE, "debug_item"));
        assertFalse(CreativeVisibility.isVisible(NativeContent.NAMESPACE, "near_depleted_uranium_fuel_rod"));
        assertFalse(CreativeVisibility.isVisible(NativeContent.NAMESPACE, "refined_iron_ingot"));
        assertFalse(CreativeVisibility.isVisible(NativeContent.NAMESPACE, "uranium_ingot"));
    }
}
