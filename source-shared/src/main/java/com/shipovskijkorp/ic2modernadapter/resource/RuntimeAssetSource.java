package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;

/** Read-only bytes supplied to runtime data compilers. No class loading or Minecraft API. */
@FunctionalInterface
public interface RuntimeAssetSource {
    byte[] readAsset(String relativePath) throws IOException;
}
