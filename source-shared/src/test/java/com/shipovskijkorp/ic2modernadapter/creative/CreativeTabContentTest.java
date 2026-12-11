package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.development.InDevContent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreativeTabContentTest {
    @Test
    void developmentTabIncludesEveryUnfinishedIdentityWithoutDuplicates() {
        List<String> development = CreativeTabContent.paths(true);
        Set<String> ids = development.stream().map(path -> NativeContent.NAMESPACE + ":" + path)
                .collect(Collectors.toSet());
        assertEquals(InDevContent.items(), ids);
        assertEquals(ids.size(), development.size());
    }

    @Test
    void releaseAndDevelopmentAreDisjointAndPreservePreviouslyVisibleContent() {
        List<String> release = CreativeTabContent.paths(false);
        List<String> development = CreativeTabContent.paths(true);
        Set<String> all = new HashSet<>(release);
        assertEquals(all.size(), release.size());
        for (String path : development) assertTrue(all.add(path), "Duplicate across tabs: " + path);
        assertTrue(all.containsAll(NativeContent.CREATIVE_ITEMS));
        assertEquals(NativeContent.CREATIVE_ITEMS.stream()
                .filter(path -> !InDevContent.isItem(NativeContent.NAMESPACE, path)).toList(),
                release.stream().filter(NativeContent.CREATIVE_ITEMS::contains).toList());
    }

    @Test
    void previouslyHiddenLegacyItemsAppearInDevelopmentAndCompletedLaserStaysInRelease() {
        for (String path : List.of("debug_item", "empty_cell", "water_cell", "coffee_mug", "booze_mug")) {
            assertTrue(CreativeTabContent.paths(true).contains(path), path);
            assertFalse(CreativeTabContent.paths(false).contains(path), path);
        }
        assertTrue(CreativeTabContent.paths(false).contains("mining_laser"));
        assertFalse(CreativeTabContent.paths(true).contains("mining_laser"));
        assertTrue(CreativeTabContent.belongsToTab("minecraft", "pump", false));
        assertFalse(CreativeTabContent.belongsToTab("minecraft", "pump", true));
    }
}
