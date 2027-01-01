package io.github.keisereniessi.noctelia.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.client.model.MobModels;
import io.github.keisereniessi.noctelia.client.render.BoxModel;
import io.github.keisereniessi.noctelia.client.render.CorpseRenderer;
import io.github.keisereniessi.noctelia.client.render.MobRendererNoc;
import io.github.keisereniessi.noctelia.client.screen.CodexScreen;
import io.github.keisereniessi.noctelia.client.screen.CompassScreen;
import io.github.keisereniessi.noctelia.client.screen.HousesScreen;
import io.github.keisereniessi.noctelia.client.screen.WaystoneScreen;
import io.github.keisereniessi.noctelia.net.CutscenePayload;
import io.github.keisereniessi.noctelia.net.Payloads;
import io.github.keisereniessi.noctelia.registry.ModEntities;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Client registrations on the mod bus: renderers, models, keys, HUD and screens. */
@EventBusSubscriber(modid = Noctelia.MODID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Noctelia.id("noctelia"));
    public static final KeyMapping ZOOM = new KeyMapping("key.noctelia.zoom", InputConstants.KEY_X, CATEGORY);
    public static final KeyMapping VEIN_MINER = new KeyMapping("key.noctelia.vein_miner", InputConstants.KEY_GRAVE, CATEGORY);

    private record MobLook(String name, Supplier<LayerDefinition> layer, String[] parts, float shadow, float size,
                           boolean glow, boolean hover, boolean fastWings) {
        ModelLayerLocation location() {
            return new ModelLayerLocation(Noctelia.id(name), "main");
        }
    }

    private static final MobLook STAG = new MobLook("lumen_stag", MobModels::lumen_stag, MobModels.LUMEN_STAG_PARTS,
            0.6F, 0.95F, true, false, false);
    private static final MobLook GLIMMERLING = new MobLook("glimmerling", MobModels::glimmerling,
            MobModels.GLIMMERLING_PARTS, 0.25F, 0.9F, true, true, true);
    private static final MobLook MYCELID = new MobLook("mycelid", MobModels::mycelid, MobModels.MYCELID_PARTS,
            0.5F, 0.9F, true, false, false);
    private static final MobLook GOLEM = new MobLook("geode_golem", MobModels::geode_golem, MobModels.GEODE_GOLEM_PARTS,
            1.0F, 1.3F, true, false, false);
    private static final MobLook WEAVER = new MobLook("abyss_weaver", MobModels::abyss_weaver,
            MobModels.ABYSS_WEAVER_PARTS, 0.8F, 1.1F, false, false, false);
    private static final MobLook STALKER = new MobLook("mist_stalker", MobModels::mist_stalker,
            MobModels.MIST_STALKER_PARTS, 0.4F, 1.05F, true, false, false);
    private static final MobLook HERALD = new MobLook("eclipse_herald", MobModels::eclipse_herald,
            MobModels.ECLIPSE_HERALD_PARTS, 0.6F, 1.25F, true, true, false);
    private static final MobLook VAELGAR = new MobLook("vaelgar", MobModels::vaelgar, MobModels.VAELGAR_PARTS,
            1.6F, 1.9F, true, false, false);

    private static final MobLook[] ALL = {STAG, GLIMMERLING, MYCELID, GOLEM, WEAVER, STALKER, HERALD, VAELGAR};

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (MobLook look : ALL) {
            event.registerLayerDefinition(look.location(), look.layer());
        }
    }

    /** Renderers live in their own registry, keyed by entity type. */
    static final DependentDeferredRegister.EntityRenderers RENDERERS =
            DependentDeferredRegister.createEntityRenderers(Noctelia.MODID);

    static {
        mob(ModEntities.LUMEN_STAG, STAG);
        mob(ModEntities.GLIMMERLING, GLIMMERLING);
        mob(ModEntities.MYCELID, MYCELID);
        mob(ModEntities.GEODE_GOLEM, GOLEM);
        mob(ModEntities.ABYSS_WEAVER, WEAVER);
        mob(ModEntities.MIST_STALKER, STALKER);
        mob(ModEntities.ECLIPSE_HERALD, HERALD);
        mob(ModEntities.VAELGAR, VAELGAR);
        RENDERERS.registerRenderer(ModEntities.ECLIPSE_BOLT, context -> new ThrownItemRenderer<>(context, 1.2F, true));
        RENDERERS.registerRenderer(ModEntities.CORPSE, CorpseRenderer::new);
        RENDERERS.registerRenderer(ModEntities.SINGULARITY, NoopRenderer::new);
    }

    private static <T extends Mob> void mob(DeferredHolder<EntityType<?>, EntityType<T>> type, MobLook look) {
        RENDERERS.registerRenderer(type, context -> new MobRendererNoc<T>(context,
                new BoxModel(context.bakeLayer(look.location()), look.parts(), look.hover(), look.fastWings()),
                look.name(), look.shadow(), look.size(), look.glow()));
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(ZOOM);
        event.register(VEIN_MINER);
    }

    @SubscribeEvent
    public static void hud(RegisterHudLayersEvent event) {
        event.registerAboveAll(Noctelia.id("hud"), Hud::render);
        event.registerAboveAll(Noctelia.id("cutscene"), Cutscene::render);
    }

    @SubscribeEvent
    public static void payloads(RegisterClientPayloadHandlersEvent event) {
        event.register(CutscenePayload.TYPE, (payload, context) -> Cutscene.start(payload));
        event.register(Payloads.OpenCodex.TYPE, (payload, context) ->
                Minecraft.getInstance().gui.setScreen(new CodexScreen(payload.quests())));
        event.register(Payloads.OpenCompass.TYPE, (payload, context) ->
                Minecraft.getInstance().gui.setScreen(new CompassScreen(payload.biomes(), payload.targets())));
        event.register(Payloads.OpenHouses.TYPE, (payload, context) ->
                Minecraft.getInstance().gui.setScreen(new HousesScreen(payload.houses(), payload.selected())));
        event.register(Payloads.OpenWaystones.TYPE, (payload, context) ->
                Minecraft.getInstance().gui.setScreen(new WaystoneScreen(payload.here(), payload.others())));
    }
}
