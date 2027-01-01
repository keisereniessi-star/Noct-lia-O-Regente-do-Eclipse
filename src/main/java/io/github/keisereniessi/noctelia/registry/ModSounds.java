package io.github.keisereniessi.noctelia.registry;

import io.github.keisereniessi.noctelia.Noctelia;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Noctelia.MODID);
    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> ALL = new HashMap<>();
    private static final String[] MOBS = {"lumen_stag", "glimmerling", "mycelid", "geode_golem", "abyss_weaver",
            "mist_stalker", "eclipse_herald", "vaelgar"};
    private static final String[] EFFECTS = {"vaelgar.slam", "vaelgar.beam", "vaelgar.meteor", "portal.open", "portal.travel",
            "waystone.activate", "waystone.teleport", "scepter.cast", "house.build", "compass.ping", "corpse.recover",
            "altar.call"};

    static {
        for (String mob : MOBS) {
            for (String kind : new String[] {"ambient", "hurt", "death"}) {
                add("mob." + mob + "." + kind);
            }
        }
        for (String effect : EFFECTS) {
            add(effect);
        }
    }

    private static void add(String name) {
        ALL.put(name, SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Noctelia.id(name))));
    }

    public static SoundEvent get(String name) {
        return ALL.get(name).get();
    }

    private ModSounds() {}
}
