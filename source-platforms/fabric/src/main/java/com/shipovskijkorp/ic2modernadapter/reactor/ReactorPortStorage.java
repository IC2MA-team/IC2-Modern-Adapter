package com.shipovskijkorp.ic2modernadapter.reactor;
import com.shipovskijkorp.ic2modernadapter.platform.storage.FluidStorage;
import com.shipovskijkorp.ic2modernadapter.platform.storage.PlatformStorage;

/** Internal tank access uses the core's own native adapter. */
final class ReactorPortStorage {
    private ReactorPortStorage() {}
    static FluidStorage own(ReactorPartBlockEntity port, ReactorBlockEntityBase core) { return core instanceof ReactorBlockEntity reactor ? PlatformStorage.wrapFluids(reactor.fluidStorage()) : null; }
}
