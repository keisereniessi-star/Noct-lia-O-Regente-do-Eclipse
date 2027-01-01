package io.github.keisereniessi.noctelia.registry;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.entity.AbyssWeaver;
import io.github.keisereniessi.noctelia.entity.CorpseEntity;
import io.github.keisereniessi.noctelia.entity.EclipseBolt;
import io.github.keisereniessi.noctelia.entity.EclipseHerald;
import io.github.keisereniessi.noctelia.entity.GeodeGolem;
import io.github.keisereniessi.noctelia.entity.Glimmerling;
import io.github.keisereniessi.noctelia.entity.LumenStag;
import io.github.keisereniessi.noctelia.entity.MistStalker;
import io.github.keisereniessi.noctelia.entity.Mycelid;
import io.github.keisereniessi.noctelia.entity.SingularityEntity;
import io.github.keisereniessi.noctelia.entity.Vaelgar;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(Noctelia.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<LumenStag>> LUMEN_STAG = ENTITIES.registerEntityType(
            "lumen_stag", LumenStag::new, MobCategory.CREATURE, b -> b.sized(1.0F, 1.6F).eyeHeight(1.45F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<Glimmerling>> GLIMMERLING = ENTITIES.registerEntityType(
            "glimmerling", Glimmerling::new, MobCategory.AMBIENT, b -> b.sized(0.6F, 0.8F).eyeHeight(0.5F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<Mycelid>> MYCELID = ENTITIES.registerEntityType(
            "mycelid", Mycelid::new, MobCategory.MONSTER, b -> b.sized(0.8F, 1.6F).eyeHeight(1.2F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<GeodeGolem>> GEODE_GOLEM = ENTITIES.registerEntityType(
            "geode_golem", GeodeGolem::new, MobCategory.MONSTER, b -> b.sized(1.6F, 2.5F).eyeHeight(2.1F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssWeaver>> ABYSS_WEAVER = ENTITIES.registerEntityType(
            "abyss_weaver", AbyssWeaver::new, MobCategory.MONSTER, b -> b.sized(1.4F, 0.9F).eyeHeight(0.65F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<MistStalker>> MIST_STALKER = ENTITIES.registerEntityType(
            "mist_stalker", MistStalker::new, MobCategory.MONSTER, b -> b.sized(0.7F, 2.3F).eyeHeight(2.0F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<EclipseHerald>> ECLIPSE_HERALD = ENTITIES.registerEntityType(
            "eclipse_herald", EclipseHerald::new, MobCategory.MONSTER, b -> b.sized(1.0F, 2.7F).eyeHeight(2.3F).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<Vaelgar>> VAELGAR = ENTITIES.registerEntityType(
            "vaelgar", Vaelgar::new, MobCategory.MONSTER, b -> b.sized(1.8F, 5.0F).eyeHeight(4.3F).clientTrackingRange(16).fireImmune());

    public static final DeferredHolder<EntityType<?>, EntityType<EclipseBolt>> ECLIPSE_BOLT = ENTITIES.registerEntityType(
            "eclipse_bolt", EclipseBolt::new, MobCategory.MISC, b -> b.sized(0.45F, 0.45F).clientTrackingRange(8).updateInterval(2).noLootTable());
    public static final DeferredHolder<EntityType<?>, EntityType<CorpseEntity>> CORPSE = ENTITIES.registerEntityType(
            "corpse", CorpseEntity::new, MobCategory.MISC, b -> b.sized(1.8F, 0.45F).clientTrackingRange(10).fireImmune().noLootTable());
    public static final DeferredHolder<EntityType<?>, EntityType<SingularityEntity>> SINGULARITY = ENTITIES.registerEntityType(
            "singularity", SingularityEntity::new, MobCategory.MISC, b -> b.sized(0.5F, 0.5F).clientTrackingRange(8).noLootTable().noSave());

    private ModEntities() {}
}
