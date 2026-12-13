package com.shipovskijkorp.ic2modernadapter.reactor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Random;

/** Fingerprint of seeded scenarios captured from the pre-refactor IC2MA simulation. */
public final class ReactorLayoutSnapshotChecks {
    private static final String EXPECTED = "27aaa711a0f934dc0a45ca3c01935088cc63559fd7af64df3196c94b76743c16";
    private static void add(MessageDigest digest, String value) {
        digest.update(value.getBytes(StandardCharsets.UTF_8));
        digest.update((byte) 0);
    }
    public static void main(String[] args) throws NoSuchAlgorithmException {
        Random random = new Random(0x52454143544F52L);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String[] paths = ReactorComponent.paths().stream().sorted().toArray(String[]::new);
        for (int i = 0; i < 2000; i++) {
            ReactorCycle.Cell[] grid = new ReactorCycle.Cell[ReactorCycle.SLOTS];
            int width = 3 + random.nextInt(7), heat = random.nextInt(15001);
            boolean fluid = random.nextBoolean();
            for (int j = 0; j < grid.length; j++) if (random.nextInt(3) != 0) {
                String path = paths[random.nextInt(paths.length)];
                ReactorComponent spec = ReactorComponent.find(path);
                int damage = spec.capacity() <= 0 ? 0 : random.nextInt(spec.capacity());
                int count = spec.kind() == ReactorComponent.Kind.HEATPACK ? 1 + random.nextInt(64) : 1;
                grid[j] = new ReactorCycle.Cell(path, damage, count);
            }
            for (int step = 0; step < 8; step++) {
                ReactorCycle.Result result = new ReactorCycle(grid, width, heat, random.nextBoolean(), fluid).run();
                heat = result.heat();
                add(digest, result.heat() + ":" + result.maxHeat() + ":" + Float.floatToIntBits(result.effectModifier()) + ":"
                        + Float.floatToIntBits(result.euPerTick()) + ":" + result.emittedHeat() + ":" + result.generating());
                for (ReactorCycle.Cell cell : grid) add(digest, cell == null ? "-" : cell.path() + ":" + cell.damage() + ":" + cell.count());
                add(digest, Integer.toString(Float.floatToIntBits(ReactorCycle.explosionPower(grid, result.effectModifier()))));
            }
        }
        String actual = HexFormat.of().formatHex(digest.digest());
        System.out.println("Reactor layout snapshot: " + actual);
        if (!EXPECTED.equals(actual)) throw new AssertionError("Reactor behavior differs from the pre-refactor IC2MA snapshot");
        System.out.println("Reactor layout snapshot checks passed: 2,000 layouts, 16,000 cycles");
    }
}
