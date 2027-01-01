package io.github.keisereniessi.noctelia.client;

import io.github.keisereniessi.noctelia.Noctelia;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/** Client-only half of the mod entry point. */
@Mod(value = Noctelia.MODID, dist = Dist.CLIENT)
public final class NocteliaClient {
    public NocteliaClient(IEventBus modBus) {
        ClientSetup.RENDERERS.register(modBus);
    }
}
