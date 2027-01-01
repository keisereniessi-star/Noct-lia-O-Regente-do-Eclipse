package io.github.keisereniessi.noctelia.server;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.entity.AbyssWeaver;
import io.github.keisereniessi.noctelia.entity.EclipseHerald;
import io.github.keisereniessi.noctelia.entity.GeodeGolem;
import io.github.keisereniessi.noctelia.entity.Glimmerling;
import io.github.keisereniessi.noctelia.entity.LumenStag;
import io.github.keisereniessi.noctelia.entity.MistStalker;
import io.github.keisereniessi.noctelia.entity.Mycelid;
import io.github.keisereniessi.noctelia.entity.Vaelgar;
import io.github.keisereniessi.noctelia.net.CutscenePayload;
import io.github.keisereniessi.noctelia.net.Payloads;
import io.github.keisereniessi.noctelia.registry.ModEntities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Mod-bus registrations: attributes, natural spawning and network messages. */
@EventBusSubscriber(modid = Noctelia.MODID)
public final class ModSetup {
    private ModSetup() {}

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.LUMEN_STAG.get(), LumenStag.createAttributes().build());
        event.put(ModEntities.GLIMMERLING.get(), Glimmerling.createAttributes().build());
        event.put(ModEntities.MYCELID.get(), Mycelid.createAttributes().build());
        event.put(ModEntities.GEODE_GOLEM.get(), GeodeGolem.createAttributes().build());
        event.put(ModEntities.ABYSS_WEAVER.get(), AbyssWeaver.createAttributes().build());
        event.put(ModEntities.MIST_STALKER.get(), MistStalker.createAttributes().build());
        event.put(ModEntities.ECLIPSE_HERALD.get(), EclipseHerald.createAttributes().build());
        event.put(ModEntities.VAELGAR.get(), Vaelgar.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var ground = SpawnPlacementTypes.ON_GROUND;
        var map = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var replace = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(ModEntities.LUMEN_STAG.get(), ground, map,
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).isSolid()
                        && Animal.checkMobSpawnRules(type, level, reason, pos, random), replace);
        event.register(ModEntities.GLIMMERLING.get(), ground, map, Mob::checkMobSpawnRules, replace);
        event.register(ModEntities.MYCELID.get(), ground, map, Mob::checkMobSpawnRules, replace);
        event.register(ModEntities.GEODE_GOLEM.get(), ground, map, Monster::checkMonsterSpawnRules, replace);
        event.register(ModEntities.ABYSS_WEAVER.get(), ground, map, Monster::checkMonsterSpawnRules, replace);
        event.register(ModEntities.MIST_STALKER.get(), ground, map, Monster::checkMonsterSpawnRules, replace);
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToClient(CutscenePayload.TYPE, CutscenePayload.CODEC);
        r.playToClient(Payloads.OpenCodex.TYPE, Payloads.OpenCodex.CODEC);
        r.playToClient(Payloads.OpenCompass.TYPE, Payloads.OpenCompass.CODEC);
        r.playToClient(Payloads.OpenHouses.TYPE, Payloads.OpenHouses.CODEC);
        r.playToClient(Payloads.OpenWaystones.TYPE, Payloads.OpenWaystones.CODEC);
        r.playToServer(Payloads.CompassSearch.TYPE, Payloads.CompassSearch.CODEC,
                (payload, context) -> Locator.search((ServerPlayer) context.player(), payload));
        r.playToServer(Payloads.SelectHouse.TYPE, Payloads.SelectHouse.CODEC,
                (payload, context) -> Houses.select((ServerPlayer) context.player(), payload.id()));
        r.playToServer(Payloads.WaystoneAction.TYPE, Payloads.WaystoneAction.CODEC,
                (payload, context) -> Waystones.handle((ServerPlayer) context.player(), payload));
        r.playToServer(Payloads.VeinMiner.TYPE, Payloads.VeinMiner.CODEC,
                (payload, context) -> ServerEvents.setVeinMiner((ServerPlayer) context.player(), payload.enabled()));
    }
}
