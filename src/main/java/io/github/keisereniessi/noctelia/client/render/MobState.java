package io.github.keisereniessi.noctelia.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Everything the box models need to animate one creature. */
public class MobState extends LivingEntityRenderState {
    /** 0..1 progress of the current arm swing. */
    public float attack;
    /** The mist stalker stands perfectly still while watched. */
    public boolean frozen;
    public boolean casting;
    public int phase = 1;
    /** Ticks left of the boss entrance, 0 when over. */
    public float intro;
    public boolean dying;
}
