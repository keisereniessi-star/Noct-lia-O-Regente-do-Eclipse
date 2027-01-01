package io.github.keisereniessi.noctelia.registry;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.item.BlueprintItem;
import io.github.keisereniessi.noctelia.item.CodexItem;
import io.github.keisereniessi.noctelia.item.DuskKeyItem;
import io.github.keisereniessi.noctelia.item.EclipseChaliceItem;
import io.github.keisereniessi.noctelia.item.EclipseScepterItem;
import io.github.keisereniessi.noctelia.item.MoonBladeItem;
import io.github.keisereniessi.noctelia.item.NocCompassItem;
import io.github.keisereniessi.noctelia.item.StarBowItem;
import io.github.keisereniessi.noctelia.item.UmbriteHammerItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Noctelia.MODID);

    /** Everything that shows up in the mod's creative tab, in order. */
    public static final List<DeferredItem<?>> TAB_ITEMS = new ArrayList<>();

    // ------------------------------------------------------------ armour and tool materials
    private static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Noctelia.id(name));
    }

    private static TagKey<Item> repairTag(String set) {
        return TagKey.create(Registries.ITEM, Noctelia.id("repairs_" + set));
    }

    private static ArmorMaterial armor(String set, int durability, int helmet, int chest, int legs, int boots,
                                       int enchant, float toughness, float knockback) {
        return new ArmorMaterial(durability, Map.of(ArmorType.HELMET, helmet, ArmorType.CHESTPLATE, chest,
                ArmorType.LEGGINGS, legs, ArmorType.BOOTS, boots, ArmorType.BODY, chest), enchant,
                SoundEvents.ARMOR_EQUIP_DIAMOND, toughness, knockback, repairTag(set), asset(set));
    }

    public static final ArmorMaterial LUNITA_ARMOR = armor("lunita", 30, 3, 7, 6, 3, 18, 1.0F, 0.0F);
    public static final ArmorMaterial UMBRIO_ARMOR = armor("umbrio", 40, 4, 8, 7, 4, 16, 3.0F, 0.05F);
    public static final ArmorMaterial ASTRALITA_ARMOR = armor("astralita", 55, 4, 9, 7, 4, 22, 4.0F, 0.15F);

    private static final ToolMaterial LUNAR =
            new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1800, 9.0F, 4.0F, 18, repairTag("lunita"));
    private static final ToolMaterial UMBRAL =
            new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2000, 9.0F, 4.0F, 15, repairTag("umbrio"));
    private static final ToolMaterial ASTRAL =
            new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4000, 14.0F, 5.0F, 22, repairTag("astralita"));

    // ------------------------------------------------------------ materials
    public static final DeferredItem<Item> LUMEN_SHARD = simple("lumen_shard", Rarity.COMMON);
    public static final DeferredItem<Item> LUNITA = simple("lunita", Rarity.COMMON);
    public static final DeferredItem<Item> UMBRIO = simple("umbrio", Rarity.UNCOMMON);
    public static final DeferredItem<Item> ASTRALITA = simple("astralita", Rarity.RARE);
    public static final DeferredItem<Item> ANTLER = simple("antler", Rarity.COMMON);
    public static final DeferredItem<Item> GLIMMER_DUST = simple("glimmer_dust", Rarity.COMMON);
    public static final DeferredItem<Item> RADIANT_SPORE = simple("radiant_spore", Rarity.COMMON);
    public static final DeferredItem<Item> GEODE_CORE = simple("geode_core", Rarity.UNCOMMON);
    public static final DeferredItem<Item> ABYSS_SILK = simple("abyss_silk", Rarity.COMMON);
    public static final DeferredItem<Item> SHADE_FRAGMENT = simple("shade_fragment", Rarity.UNCOMMON);
    public static final DeferredItem<Item> HERALD_SEAL = simple("herald_seal", Rarity.RARE);
    public static final DeferredItem<Item> ECLIPSE_HEART = add(ITEMS.registerSimpleItem("eclipse_heart",
            p -> p.rarity(Rarity.EPIC).fireResistant()));

    // ------------------------------------------------------------ food
    public static final DeferredItem<Item> STAG_MEAT = food("stag_meat", 3, 0.3F, false, 64, List.of());
    public static final DeferredItem<Item> STAG_ROAST = food("stag_roast", 10, 0.8F, true, 64,
            List.of(effect(MobEffects.REGENERATION, 8, 1)));
    public static final DeferredItem<Item> LUMEN_BERRY = food("lumen_berry", 4, 0.4F, true, 64,
            List.of(effect(MobEffects.NIGHT_VISION, 30, 0)));
    public static final DeferredItem<Item> TWILIGHT_PIE = food("twilight_pie", 11, 0.7F, true, 64,
            List.of(effect(MobEffects.ABSORPTION, 120, 1), effect(MobEffects.LUCK, 300, 1)));
    public static final DeferredItem<Item> SPORE_STEW = add(ITEMS.registerSimpleItem("spore_stew",
            p -> p.stacksTo(16).usingConvertsTo(Items.BOWL).food(
                    new FoodProperties.Builder().nutrition(9).saturationModifier(0.7F).alwaysEdible().build(),
                    consumable(List.of(effect(MobEffects.FIRE_RESISTANCE, 120, 0), effect(MobEffects.HASTE, 90, 1))))));
    public static final DeferredItem<Item> ECLIPSE_NECTAR = add(ITEMS.registerSimpleItem("eclipse_nectar",
            p -> p.stacksTo(16).rarity(Rarity.RARE).usingConvertsTo(Items.GLASS_BOTTLE).food(
                    new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).alwaysEdible().build(),
                    consumable(List.of(effect(MobEffects.STRENGTH, 90, 1), effect(MobEffects.RESISTANCE, 90, 0),
                            effect(MobEffects.ABSORPTION, 90, 3), effect(MobEffects.REGENERATION, 15, 1))))));
    public static final DeferredItem<Item> STAR_BREAD = food("star_bread", 7, 0.6F, true, 64,
            List.of(effect(MobEffects.SPEED, 45, 0), effect(MobEffects.JUMP_BOOST, 45, 0)));

    // ------------------------------------------------------------ armour
    public static final DeferredItem<Item> LUNITA_HELMET = piece("lunita_helmet", LUNITA_ARMOR, ArmorType.HELMET, Rarity.UNCOMMON);
    public static final DeferredItem<Item> LUNITA_CHESTPLATE = piece("lunita_chestplate", LUNITA_ARMOR, ArmorType.CHESTPLATE, Rarity.UNCOMMON);
    public static final DeferredItem<Item> LUNITA_LEGGINGS = piece("lunita_leggings", LUNITA_ARMOR, ArmorType.LEGGINGS, Rarity.UNCOMMON);
    public static final DeferredItem<Item> LUNITA_BOOTS = piece("lunita_boots", LUNITA_ARMOR, ArmorType.BOOTS, Rarity.UNCOMMON);
    public static final DeferredItem<Item> UMBRIO_HELMET = piece("umbrio_helmet", UMBRIO_ARMOR, ArmorType.HELMET, Rarity.RARE);
    public static final DeferredItem<Item> UMBRIO_CHESTPLATE = piece("umbrio_chestplate", UMBRIO_ARMOR, ArmorType.CHESTPLATE, Rarity.RARE);
    public static final DeferredItem<Item> UMBRIO_LEGGINGS = piece("umbrio_leggings", UMBRIO_ARMOR, ArmorType.LEGGINGS, Rarity.RARE);
    public static final DeferredItem<Item> UMBRIO_BOOTS = piece("umbrio_boots", UMBRIO_ARMOR, ArmorType.BOOTS, Rarity.RARE);
    public static final DeferredItem<Item> ASTRALITA_HELMET = piece("astralita_helmet", ASTRALITA_ARMOR, ArmorType.HELMET, Rarity.EPIC);
    public static final DeferredItem<Item> ASTRALITA_CHESTPLATE = piece("astralita_chestplate", ASTRALITA_ARMOR, ArmorType.CHESTPLATE, Rarity.EPIC);
    public static final DeferredItem<Item> ASTRALITA_LEGGINGS = piece("astralita_leggings", ASTRALITA_ARMOR, ArmorType.LEGGINGS, Rarity.EPIC);
    public static final DeferredItem<Item> ASTRALITA_BOOTS = piece("astralita_boots", ASTRALITA_ARMOR, ArmorType.BOOTS, Rarity.EPIC);

    // ------------------------------------------------------------ weapons and relics
    public static final DeferredItem<MoonBladeItem> MOON_BLADE = add(ITEMS.registerItem("moon_blade", MoonBladeItem::new,
            p -> p.sword(LUNAR, 5.0F, -2.0F).rarity(Rarity.RARE)));
    public static final DeferredItem<UmbriteHammerItem> UMBRITE_HAMMER = add(ITEMS.registerItem("umbrite_hammer",
            UmbriteHammerItem::new, p -> p.sword(UMBRAL, 6.0F, -3.1F).rarity(Rarity.RARE)));
    public static final DeferredItem<StarBowItem> STAR_BOW = add(ITEMS.registerItem("star_bow", StarBowItem::new,
            p -> p.durability(1200).rarity(Rarity.RARE).enchantable(22)));
    public static final DeferredItem<Item> ASTRAL_PICKAXE = add(ITEMS.registerSimpleItem("astral_pickaxe",
            p -> p.pickaxe(ASTRAL, 1.0F, -2.8F).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<EclipseScepterItem> ECLIPSE_SCEPTER = add(ITEMS.registerItem("eclipse_scepter",
            EclipseScepterItem::new, p -> p.sword(ASTRAL, 8.0F, -2.0F).rarity(Rarity.EPIC).fireResistant()
                    .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final DeferredItem<EclipseChaliceItem> ECLIPSE_CHALICE = add(ITEMS.registerItem("eclipse_chalice",
            EclipseChaliceItem::new, p -> p.stacksTo(1).rarity(Rarity.EPIC)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final DeferredItem<Item> ECLIPSE_WINGS = add(ITEMS.registerSimpleItem("eclipse_wings",
            p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant()
                    .component(DataComponents.GLIDER, Unit.INSTANCE)
                    .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
                            .setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE).setAsset(asset("eclipse"))
                            .setDamageOnHurt(false).build())
                    .attributes(wingAttributes())));

    // ------------------------------------------------------------ utilities
    public static final DeferredItem<CodexItem> CODEX = add(ITEMS.registerItem("codex", CodexItem::new, p -> p.stacksTo(1)));
    public static final DeferredItem<BlueprintItem> BLUEPRINT = add(ITEMS.registerItem("blueprint", BlueprintItem::new,
            p -> p.stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<DuskKeyItem> DUSK_KEY = add(ITEMS.registerItem("dusk_key", DuskKeyItem::new,
            p -> p.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<NocCompassItem> STRUCTURE_COMPASS = add(ITEMS.registerItem("structure_compass",
            p -> new NocCompassItem(p, false), p -> p.stacksTo(1)));
    public static final DeferredItem<NocCompassItem> BIOME_COMPASS = add(ITEMS.registerItem("biome_compass",
            p -> new NocCompassItem(p, true), p -> p.stacksTo(1)));

    // ------------------------------------------------------------ blocks
    static {
        add(ITEMS.registerSimpleBlockItem(ModBlocks.LUMEN_ORE));
        add(ITEMS.registerSimpleBlockItem(ModBlocks.LUNITA_ORE));
        add(ITEMS.registerSimpleBlockItem(ModBlocks.UMBRIO_ORE));
        add(ITEMS.registerSimpleBlockItem(ModBlocks.ASTRALITA_ORE));
        add(ITEMS.registerSimpleBlockItem(ModBlocks.LUNITA_BLOCK));
        add(ITEMS.registerSimpleBlockItem(ModBlocks.UMBRIO_BLOCK));
        add(ITEMS.registerSimpleBlockItem(ModBlocks.ASTRALITA_BLOCK));
        add(ITEMS.registerSimpleBlockItem(ModBlocks.WAYSTONE));
        add(ITEMS.registerSimpleBlockItem(ModBlocks.SORTER));
    }

    // ------------------------------------------------------------ spawn eggs
    static {
        egg("lumen_stag", () -> ModEntities.LUMEN_STAG.get());
        egg("glimmerling", () -> ModEntities.GLIMMERLING.get());
        egg("mycelid", () -> ModEntities.MYCELID.get());
        egg("geode_golem", () -> ModEntities.GEODE_GOLEM.get());
        egg("abyss_weaver", () -> ModEntities.ABYSS_WEAVER.get());
        egg("mist_stalker", () -> ModEntities.MIST_STALKER.get());
        egg("eclipse_herald", () -> ModEntities.ECLIPSE_HERALD.get());
        egg("vaelgar", () -> ModEntities.VAELGAR.get());
    }

    /** Projectile sprite only: not in the tab. */
    public static final DeferredItem<Item> ECLIPSE_BOLT = ITEMS.registerSimpleItem("eclipse_bolt");

    // ------------------------------------------------------------ helpers
    private static <T extends Item> DeferredItem<T> add(DeferredItem<T> item) {
        TAB_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> simple(String name, Rarity rarity) {
        return add(ITEMS.registerSimpleItem(name, p -> p.rarity(rarity)));
    }

    private static MobEffectInstance effect(Holder<MobEffect> effect, int seconds, int amplifier) {
        return new MobEffectInstance(effect, seconds * 20, amplifier);
    }

    private static Consumable consumable(List<MobEffectInstance> effects) {
        Consumable.Builder builder = Consumables.defaultFood();
        if (!effects.isEmpty()) {
            builder.onConsume(new ApplyStatusEffectsConsumeEffect(effects));
        }
        return builder.build();
    }

    private static DeferredItem<Item> food(String name, int nutrition, float saturation, boolean always, int stack,
                                           List<MobEffectInstance> effects) {
        return add(ITEMS.registerSimpleItem(name, p -> {
            FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
            if (always) {
                food.alwaysEdible();
            }
            return p.stacksTo(stack).food(food.build(), consumable(effects));
        }));
    }

    private static DeferredItem<Item> piece(String name, ArmorMaterial material, ArmorType type, Rarity rarity) {
        return add(ITEMS.registerSimpleItem(name, p -> {
            p.humanoidArmor(material, type).rarity(rarity);
            return material == ASTRALITA_ARMOR ? p.fireResistant() : p;
        }));
    }

    private static ItemAttributeModifiers wingAttributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(Noctelia.id("wings_armor"), 8.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(Noctelia.id("wings_toughness"), 3.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
                .add(Attributes.SAFE_FALL_DISTANCE, new AttributeModifier(Noctelia.id("wings_fall"), 12.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
                .build();
    }

    private static void egg(String mob, java.util.function.Supplier<EntityType<?>> type) {
        add(ITEMS.registerItem(mob + "_spawn_egg", SpawnEggItem::new, p -> p.spawns(type.get())));
    }

    private ModItems() {}
}
