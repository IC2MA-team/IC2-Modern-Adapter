package com.shipovskijkorp.ic2modernadapter.architecture;

import com.shipovskijkorp.ic2modernadapter.client.screen.GuiAtlasGeometry;
import com.shipovskijkorp.ic2modernadapter.menu.PlayerInventoryLayout;
import com.shipovskijkorp.ic2modernadapter.menu.TransferRoutes;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Deterministic compatibility checks against IC2MA's previous grid, atlas and transfer contracts. */
public final class InventoryUiArchitectureChecks {
    private record Point(int index, int x, int y) {}
    private record Blit(int x, int y, int u, int v, int width, int height) {}
    private static void equal(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) throw new AssertionError(label + ": expected " + expected + ", got " + actual);
    }

    public static void main(String[] args) {
        layouts(); routes(); panels(); gauges();
    }

    public static void layouts() {
        Random rng = new Random(0x1C2A810L);
        for (int i = 0; i < 2000; i++) {
            int x = rng.nextInt(1024) - 512, y = rng.nextInt(1024) - 512;
            List<Point> expected = new ArrayList<>(), actual = new ArrayList<>();
            List<Blit> expectedFrames = new ArrayList<>(), actualFrames = new ArrayList<>();
            for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
                expected.add(new Point(9 + row * 9 + col, x + col * 18, y + row * 18));
            for (int col = 0; col < 9; col++) expected.add(new Point(col, x + col * 18, y + 58));
            PlayerInventoryLayout.visit(x, y, (index, sx, sy) -> actual.add(new Point(index, sx, sy)));
            equal(expected, actual, "player layout");
            for (Point p : expected) expectedFrames.add(new Blit(p.x(), p.y(), 103, 7, 18, 18));
            GuiAtlasGeometry.inventoryFrames(recorder(actualFrames), x, y);
            equal(expectedFrames, actualFrames, "inventory frame order");
        }
        System.out.println("Player layout: 2,000 grids / 72,000 slot registrations and frame positions");
    }

    public static void routes() {
        Random rng = new Random(0x1C2A820L);
        for (int i = 0; i < 10000; i++) {
            int count = 1 + rng.nextInt(64);
            boolean[] accepted = new boolean[5];
            int[] capacities = new int[5];
            for (int j = 0; j < 5; j++) { accepted[j] = rng.nextBoolean(); capacities[j] = rng.nextInt(65); }
            for (boolean fallback : new boolean[]{false, true}) {
                List<String> expected = new ArrayList<>(), actual = new ArrayList<>();
                int[] remaining = {count};
                boolean wanted = false;
                int referenceRemaining = count;
                for (int j = 0; j < 5; j++) {
                    expected.add("test:" + j + ":" + referenceRemaining);
                    if (!accepted[j]) continue;
                    expected.add("move:" + j + ":" + (j + 1) + ":false:" + referenceRemaining);
                    int n = Math.min(capacities[j], referenceRemaining);
                    referenceRemaining -= n;
                    wanted = n > 0;
                    if (wanted || !fallback) break;
                }
                @SuppressWarnings("unchecked")
                TransferRoutes.Rule<int[]>[] rules = (TransferRoutes.Rule<int[]>[]) new TransferRoutes.Rule<?>[5];
                for (int j = 0; j < 5; j++) {
                    int k = j;
                    rules[j] = TransferRoutes.into(stack -> {
                        actual.add("test:" + k + ":" + stack[0]); return accepted[k];
                    }, j, j + 1);
                }
                TransferRoutes.Mover<int[]> mover = (stack, first, end, reverse) -> {
                    actual.add("move:" + first + ":" + end + ":" + reverse + ":" + stack[0]);
                    int moved = Math.min(capacities[first], stack[0]); stack[0] -= moved; return moved > 0;
                };
                boolean got = fallback ? TransferRoutes.firstSuccess(remaining, mover, rules)
                        : TransferRoutes.firstMatch(remaining, mover, rules);
                equal(wanted, got, "route result");
                equal(referenceRemaining, remaining[0], "route count");
                equal(expected, actual, "route trace");
            }
            int start = rng.nextInt(129), index = start + rng.nextInt(36), end = start + 36;
            List<Integer> actual = new ArrayList<>();
            TransferRoutes.otherPlayerSection(count, (stack, a, b, reverse) -> { actual.add(a); actual.add(b); return true; }, index, start, end);
            equal(index < start + 27 ? List.of(start + 27, end) : List.of(start, start + 27), actual, "player section fallback");
        }
        System.out.println("Transfer routing: 20,000 priority/fallback cases and 10,000 player-section routes");
    }

    private static GuiAtlasGeometry.Blitter recorder(List<Blit> result) {
        return (x, y, u, v, w, h) -> result.add(new Blit(x, y, u, v, w, h));
    }

    public static void panels() {
        Random rng = new Random(0x1C2A830L);
        for (int i = 0; i < 3000; i++) {
            int x = rng.nextInt(512), y = rng.nextInt(512), width = rng.nextInt(400) + 1, height = rng.nextInt(400) + 1;
            List<Blit> expected = new ArrayList<>(), actual = new ArrayList<>();
            var b = recorder(expected);
            b.blit(x - 16, y - 16, 0, 0, 32, 32);
            b.blit(x + width - 16, y - 16, 64, 0, 32, 32);
            b.blit(x - 16, y + height - 16, 0, 64, 32, 32);
            b.blit(x + width - 16, y + height - 16, 64, 64, 32, 32);
            for (int dx = 16; dx < width - 16; dx += 32) {
                int w = Math.min(32, width - 16 - dx);
                b.blit(x + dx, y - 16, 32, 0, w, 32); b.blit(x + dx, y + height - 16, 32, 64, w, 32);
            }
            for (int dy = 16; dy < height - 16; dy += 32) {
                int h = Math.min(32, height - 16 - dy);
                b.blit(x - 16, y + dy, 0, 32, 32, h); b.blit(x + width - 16, y + dy, 64, 32, 32, h);
                for (int dx = 16; dx < width - 16; dx += 32)
                    b.blit(x + dx, y + dy, 32, 32, Math.min(32, width - 16 - dx), h);
            }
            GuiAtlasGeometry.panel(recorder(actual), x, y, width, height);
            equal(expected, actual, "panel draw order");
        }
        System.out.println("Atlas panels: 3,000 dimensions / exact ordered blit rectangles");
    }

    private static float oldClamp(float r) { return r < 0.0F ? 0.0F : (r > 1.0F ? 1.0F : r); }
    private static void vertical(List<Blit> out, int x, int y, int u, int v, int w, int pixels) {
        if (pixels > 0) out.add(new Blit(x, y + 13 - pixels, u, v + 13 - pixels, w, pixels));
    }
    public static void gauges() {
        Random rng = new Random(0x1C2A840L);
        float[] special = {-0.0F, 0.0F, 1.0F, -1.0F, Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY};
        for (int i = 0; i < 10000; i++) {
            int x = rng.nextInt(512), y = rng.nextInt(512), value = rng.nextInt(), max = rng.nextInt();
            float r = i < special.length ? special[i] : (i % 2 == 0 ? rng.nextFloat() * 2 - 0.5F : Float.intBitsToFloat(rng.nextInt()));
            equal(Float.floatToIntBits(max <= 0 ? 0.0F : value / (float) max), Float.floatToIntBits(GuiAtlasGeometry.ratio(value, max)), "ratio bits");
            List<Blit> expected = new ArrayList<>(), actual = new ArrayList<>();
            for (boolean frame : new boolean[]{false,true}) {
                expected.clear(); actual.clear();
                if (frame) expected.add(new Blit(x - 4, y - 1, 96, 64, 16, 16));
                vertical(expected, x, y, 116, 65, 7, Math.round(13.0F * oldClamp(r)));
                GuiAtlasGeometry.bolt(recorder(actual), x, y, r, frame);
                equal(expected, actual, "bolt");
            }
            expected.clear(); actual.clear();
            expected.add(new Blit(x, y, 96, 80, 16, 16));
            vertical(expected, x, y, 112, 80, 13, Math.round(13.0F * oldClamp(r)));
            GuiAtlasGeometry.fuel(recorder(actual), x, y, r);
            equal(expected, actual, "furnace fuel");
            expected.clear(); actual.clear();
            expected.add(new Blit(x, y, 96, 80, 16, 16));
            if (value > 0 && max > 0) vertical(expected, x, y, 112, 80, 13, Math.max(0, Math.min(13, Math.round(13.0F * value / (float) max))));
            GuiAtlasGeometry.fuel(recorder(actual), x, y, value, max);
            equal(expected, actual, "generator fuel");
            expected.clear(); actual.clear();
            expected.add(new Blit(x - 4, y - 11, 128, 0, 32, 32));
            if (value > 0 && max > 0) {
                int w = Math.max(0, Math.min(24, Math.round(24.0F * value / (float) max)));
                if (w > 0) expected.add(new Blit(x, y, 132, 43, w, 9));
            }
            GuiAtlasGeometry.energyBar(recorder(actual), x, y, value, max);
            equal(expected, actual, "energy bar");
            for (var strip : GuiAtlasGeometry.ProgressStrip.values()) {
                expected.clear(); actual.clear();
                // Atlas coordinates and rounding from the previous IC2MA screens.
                int[] p = switch (strip) {
                    case FURNACE -> new int[]{160,0,165,16,22,15,0,0};
                    case RECYCLER -> new int[]{128,64,133,80,18,15,0,1};
                    case TRIANGLE -> new int[]{160,64,165,80,22,15,0,0};
                    case DROP -> new int[]{160,96,165,112,22,15,0,0};
                    case CRUSH -> new int[]{160,32,165,52,21,11,-3,1};
                };
                expected.add(new Blit(x - 5, y + p[6], p[0], p[1], 32, 16));
                int w = p[7] == 1 ? Math.round(p[4] * oldClamp(r)) : (int)Math.floor(p[4] * oldClamp(r));
                if (w > 0) expected.add(new Blit(x, y, p[2], p[3], w, p[5]));
                strip.draw(recorder(actual), x, y, r);
                equal(expected, actual, "progress strip " + strip);
            }
        }
        System.out.println("Atlas gauges: 10,000 input sets / 100,000 ordered gauge and progress traces");
    }
}
