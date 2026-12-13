package com.shipovskijkorp.ic2modernadapter.boat;

import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoatMixinWiringTest {
    @Test
    void vanillaFluidRedirectIsRegisteredOnlyOnFabric() throws Exception {
        int loaded = 0;
        ClassLoader loader = getClass().getClassLoader();
        for (String platform : List.of("fabric", "forge", "neoforge")) {
            try (InputStream stream = loader.getResourceAsStream("ic2ma." + platform + ".mixins.json")) {
                if (stream == null) continue;
                loaded++;
                var config = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                Set<String> mixins = new HashSet<>();
                config.getAsJsonArray("mixins").forEach(element -> mixins.add(element.getAsString()));
                assertTrue(mixins.contains("IndustrialBoatMixin"), platform);
                assertEquals(platform.equals("fabric"), mixins.contains("IndustrialBoatFluidMixin"), platform);
                assertEquals(platform.equals("fabric"), loader.getResource(
                        "com/shipovskijkorp/ic2modernadapter/mixin/IndustrialBoatFluidMixin.class") != null, platform);
            }
        }
        assertEquals(1, loaded, "Each target must contain exactly one loader mixin configuration");
        assertNotNull(loader.getResource("com/shipovskijkorp/ic2modernadapter/boat/PlatformIndustrialBoat.class"));
    }
}
