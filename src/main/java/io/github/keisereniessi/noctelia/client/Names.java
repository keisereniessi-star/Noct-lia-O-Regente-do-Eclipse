package io.github.keisereniessi.noctelia.client;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Readable names for structures, biomes and dimensions, including those of other mods. */
public final class Names {
    private Names() {}

    public static String pretty(String path) {
        StringBuilder out = new StringBuilder();
        for (String word : path.substring(path.lastIndexOf('/') + 1).split("[_.]")) {
            if (!word.isEmpty()) {
                out.append(out.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            }
        }
        return out.toString();
    }

    public static String fromKey(String key) {
        return pretty(key.substring(key.lastIndexOf('.') + 1));
    }

    public static Component target(boolean biomes, Identifier id) {
        String key = (biomes ? "biome." : "structure.") + id.getNamespace() + "." + id.getPath().replace('/', '.');
        return Component.translatableWithFallback(key, pretty(id.getPath()));
    }

    public static Component dimension(Identifier id) {
        return switch (id.toString()) {
            case "minecraft:overworld" -> Component.translatable("noctelia.dimension.overworld");
            case "minecraft:the_nether" -> Component.translatable("noctelia.dimension.nether");
            case "minecraft:the_end" -> Component.translatable("noctelia.dimension.end");
            case "noctelia:noctelia" -> Component.translatable("dimension.noctelia.noctelia");
            default -> Component.literal(pretty(id.getPath()));
        };
    }
}
