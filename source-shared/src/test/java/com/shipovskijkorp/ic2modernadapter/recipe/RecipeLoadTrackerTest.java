package com.shipovskijkorp.ic2modernadapter.recipe;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecipeLoadTrackerTest {
    @Test void successfulShortAndFailedImportsAreReported() throws IOException {
        RecipeLoadTracker.clear();
        try {
            assertEquals(List.of("a", "b"), RecipeLoadTracker.track("valid", 2, () -> List.of("a", "b"), s -> s));
            assertEquals(2, RecipeLoadTracker.snapshot().get(0).imported());
            assertEquals(null, RecipeLoadTracker.snapshot().get(0).error());
            RecipeLoadTracker.track("short", 2, () -> List.of("a"), s -> s);
            assertTrue(RecipeLoadTracker.snapshot().get(1).error() != null);
            boolean thrown = false;
            try {
                RecipeLoadTracker.track("error", 1, () -> { throw new IOException("bad file"); }, Object::toString);
            } catch (IOException expected) {
                thrown = true;
            }
            assertTrue(thrown);
            assertTrue(RecipeLoadTracker.snapshot().get(2).error().contains("bad file"));
            assertTrue(RecipeLoadTracker.report(true).contains("b"));
            assertTrue(RecipeLoadTracker.report(false).get(0).contains("3 / 5"));
        } finally {
            RecipeLoadTracker.clear();
        }
    }
}
