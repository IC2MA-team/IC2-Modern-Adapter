package com.shipovskijkorp.ic2modernadapter.resource;

import com.google.gson.JsonObject;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import javax.imageio.ImageIO;

/** Runtime-only bucket models. No original IC2 or Minecraft texture is bundled. */
public final class FluidBucketModels {
    private final String nativeNamespace;
    private final BufferedImage empty, water, lava;

    private FluidBucketModels(String nativeNamespace, BufferedImage empty, BufferedImage water, BufferedImage lava) {
        this.nativeNamespace = nativeNamespace;
        this.empty = empty;
        this.water = water;
        this.lava = lava;
    }

    public static FluidBucketModels forge() { return new FluidBucketModels("forge", null, null, null); }
    public static FluidBucketModels neoForge() { return new FluidBucketModels("neoforge", null, null, null); }
    /** Dedicated servers never bake client item models. */
    public static FluidBucketModels serverOnly() { return new FluidBucketModels(null, null, null, null); }

    public static FluidBucketModels vanilla(byte[] empty, byte[] water, byte[] lava) throws IOException {
        BufferedImage e = decode(empty), w = decode(water), l = decode(lava);
        if (e.getWidth() != w.getWidth() || e.getHeight() != w.getHeight()
                || e.getWidth() != l.getWidth() || e.getHeight() != l.getHeight()) {
            throw new IOException("Vanilla bucket textures have inconsistent dimensions");
        }
        return new FluidBucketModels(null, e, w, l);
    }

    private static BufferedImage decode(byte[] bytes) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
        if (image == null) throw new IOException("Invalid bucket/fluid PNG");
        return image;
    }

    void compile(Ic2FluidSpec spec, Map<String, byte[]> resources) throws IOException {
        JsonObject model = new JsonObject();
        if (nativeNamespace != null) {
            model.addProperty("loader", nativeNamespace + ":fluid_container");
            model.addProperty("parent", nativeNamespace + ":item/bucket");
            model.addProperty("fluid", "ic2:" + spec.path());
            model.addProperty("flip_gas", true);
        } else {
            model.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            if (empty == null) {
                // No client assets exist on dedicated Fabric servers.
                textures.addProperty("layer0", "minecraft:item/bucket");
            } else {
                String sprite = "item/ic2ma_generated/fluid_bucket/" + spec.path();
                String fluidPath = IC2RuntimeResourceCompiler.textureResourcePath(spec.stillTexture());
                BufferedImage fluid = decode(resources.get(fluidPath));
                BufferedImage result = FluidBucketSprite.fill(empty, water, lava, fluid, spec.rises());
                ByteArrayOutputStream png = new ByteArrayOutputStream();
                ImageIO.write(result, "png", png);
                resources.put("textures/" + sprite + ".png", png.toByteArray());
                textures.addProperty("layer0", "ic2:" + sprite);
            }
            model.add("textures", textures);
        }
        resources.put("models/item/" + spec.bucketPath() + ".json", model.toString().getBytes(StandardCharsets.UTF_8));
    }

}
