package io.github.keisereniessi.noctelia.client;

import io.github.keisereniessi.noctelia.net.CutscenePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

/** A short film around the boss: a camera circles him while black bars and his name fade in. */
public final class Cutscene {
    private Cutscene() {}

    private static CutscenePayload current;
    private static ArmorStand camera;
    private static int age;

    public static boolean active() {
        return current != null;
    }

    public static void start(CutscenePayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        Entity boss = minecraft.level.getEntity(payload.entityId());
        if (boss == null || boss.distanceToSqr(minecraft.player) > 80 * 80) {
            return;
        }
        stop();
        current = payload;
        age = 0;
        camera = new ArmorStand(EntityTypes.ARMOR_STAND, minecraft.level);
        place(boss, true);
        minecraft.setCameraEntity(camera);
    }

    public static void stop() {
        if (current == null) {
            return;
        }
        current = null;
        camera = null;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.setCameraEntity(minecraft.player);
        }
    }

    public static void tick() {
        if (current == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || !minecraft.player.isAlive()) {
            stop();
            return;
        }
        Entity boss = minecraft.level.getEntity(current.entityId());
        age++;
        // sneaking after the first second skips the scene
        if (age > current.ticks() || boss == null || (age > 20 && minecraft.options.keyShift.isDown())) {
            stop();
            return;
        }
        place(boss, false);
        if (minecraft.getCameraEntity() != camera) {
            minecraft.setCameraEntity(camera);
        }
    }

    private static void place(Entity boss, boolean first) {
        float t = Math.clamp((float) age / current.ticks(), 0.0F, 1.0F);
        boolean intro = current.kind() == 0;
        float ease = t * t * (3.0F - 2.0F * t);
        double angle = Math.toRadians(boss.getYRot()) + (intro ? -1.1 + 2.2 * ease : 0.4 + 2.6 * ease);
        double distance = intro ? 11.0 - 5.0 * ease : 8.0 + 4.0 * ease;
        double height = intro ? 1.0 + 3.5 * ease : 3.0 + 3.0 * ease;
        Vec3 focus = boss.position().add(0.0, boss.getBbHeight() * (intro ? 0.62 : 0.5), 0.0);
        Vec3 eye = boss.position().add(-Math.sin(angle) * distance, height, Math.cos(angle) * distance);
        Vec3 look = focus.subtract(eye);
        float yaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(look.y, Math.sqrt(look.x * look.x + look.z * look.z)) * Mth.RAD_TO_DEG);
        double footY = eye.y - camera.getEyeHeight();
        if (first) {
            camera.snapTo(eye.x, footY, eye.z, yaw, pitch);
            camera.setYHeadRot(yaw);
            camera.yHeadRotO = yaw;
        } else {
            camera.setOldPosAndRot();
            camera.yHeadRotO = camera.getYHeadRot();
            float smoothYaw = camera.getYRot() + Mth.wrapDegrees(yaw - camera.getYRot());
            camera.setPos(eye.x, footY, eye.z);
            camera.setYRot(smoothYaw);
            camera.setXRot(pitch);
            camera.setYHeadRot(smoothYaw);
        }
    }

    public static void render(GuiGraphicsExtractor graphics) {
        if (current == null) {
            return;
        }
        float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float time = age + partial;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float slide = Math.clamp(Math.min(time, current.ticks() - time) / 12.0F, 0.0F, 1.0F);
        int bar = (int) (height * 0.12F * slide);
        graphics.fill(0, 0, width, bar, 0xFF000000);
        graphics.fill(0, height - bar, width, height, 0xFF000000);

        Font font = Minecraft.getInstance().font;
        boolean intro = current.kind() == 0;
        float from = intro ? current.ticks() * 0.55F : 30.0F;
        float fade = Math.clamp((time - from) / 20.0F, 0.0F, 1.0F) * Math.clamp((current.ticks() - time) / 20.0F, 0.0F, 1.0F);
        if (fade > 0.05F) {
            int alpha = (int) (fade * 255.0F) << 24;
            Component title = Component.translatable(intro ? "noctelia.cutscene.title" : "noctelia.cutscene.victory");
            Component subtitle = Component.translatable(intro ? "noctelia.cutscene.subtitle" : "noctelia.cutscene.victory_sub");
            graphics.pose().pushMatrix();
            graphics.pose().translate(width / 2.0F, height * 0.68F);
            graphics.pose().scale(3.0F, 3.0F);
            graphics.text(font, title, -font.width(title) / 2, -font.lineHeight, alpha | 0xF6C85F, true);
            graphics.pose().popMatrix();
            graphics.text(font, subtitle, (width - font.width(subtitle)) / 2, (int) (height * 0.68F) + 6, alpha | 0xD9C8FF, true);
        }
        Component skip = Component.translatable("noctelia.cutscene.skip", Minecraft.getInstance().options.keyShift.getTranslatedKeyMessage());
        graphics.text(font, skip, width - font.width(skip) - 6, height - Math.max(bar, 14) + 3, 0x90FFFFFF, false);
    }
}
