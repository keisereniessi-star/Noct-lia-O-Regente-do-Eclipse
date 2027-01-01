package io.github.keisereniessi.noctelia.entity;

import io.github.keisereniessi.noctelia.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** The body a player leaves behind when dying. Holds every dropped item and the experience. */
public class CorpseEntity extends Entity {
    private static final EntityDataAccessor<String> OWNER =
            SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> OWNER_NAME =
            SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.STRING);

    private final List<ItemStack> items = new ArrayList<>();
    private int experience;

    public CorpseEntity(EntityType<? extends CorpseEntity> type, Level level) {
        super(type, level);
    }

    public void fill(Player player, List<ItemStack> drops) {
        entityData.set(OWNER, player.getUUID().toString());
        entityData.set(OWNER_NAME, player.getName().getString());
        items.addAll(drops);
        setYRot(player.getYRot());
        setCustomName(Component.translatable("noctelia.corpse.name", player.getName()));
        setCustomNameVisible(true);
    }

    public void addExperience(int amount) {
        experience += amount;
    }

    public UUID ownerId() {
        String id = entityData.get(OWNER);
        return id.isEmpty() ? null : UUID.fromString(id);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, "");
        builder.define(OWNER_NAME, "");
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (random.nextInt(8) == 0) {
                level().addParticle(ParticleTypes.END_ROD, getX() + random.nextDouble() - 0.5, getY() + 0.6,
                        getZ() + random.nextDouble() - 0.5, 0, 0.03, 0);
            }
            return;
        }
        // rest on the ground, float on liquids, never fall out of the world
        Vec3 motion = getDeltaMovement();
        if (!level().getFluidState(blockPosition()).isEmpty()) {
            motion = new Vec3(0, 0.04, 0);
        } else if (getY() <= level().getMinY() + 2) {
            motion = Vec3.ZERO;
            setPos(getX(), level().getMinY() + 3, getZ());
        } else if (!onGround() && hasGroundBelow()) {
            motion = new Vec3(0, Math.max(motion.y - 0.04, -0.8), 0);
        } else {
            motion = Vec3.ZERO;
        }
        setDeltaMovement(motion);
        move(MoverType.SELF, motion);
    }

    private boolean hasGroundBelow() {
        for (int y = blockPosition().getY() - 1; y >= level().getMinY(); y--) {
            if (!level().getBlockState(blockPosition().atY(y)).isAir()) {
                return true;
            }
        }
        return false;
    }

    private void recover(Player player) {
        boolean owner = ownerId() == null || player.getUUID().equals(ownerId());
        if (!owner && !player.hasInfiniteMaterials()) {
            player.sendOverlayMessage(Component.translatable("noctelia.corpse.not_yours", entityData.get(OWNER_NAME)));
            return;
        }
        for (ItemStack stack : items) {
            Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.slot().isArmor() && player.getItemBySlot(equippable.slot()).isEmpty()) {
                player.setItemSlot(equippable.slot(), stack.copy());
                continue;
            }
            ItemStack rest = stack.copy();
            if (!player.getInventory().add(rest)) {
                spawnAtLocation((ServerLevel) level(), rest);
            }
        }
        items.clear();
        player.giveExperiencePoints(experience);
        level().playSound(null, blockPosition(), ModSounds.get("corpse.recover"), SoundSource.PLAYERS, 1.0F, 1.0F);
        ((ServerLevel) level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.5, getZ(), 30, 0.8, 0.3, 0.8, 0);
        discard();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 at) {
        if (!level().isClientSide()) {
            recover(player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player) {
            recover(player);
        }
        return false;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putString("Owner", entityData.get(OWNER));
        output.putString("OwnerName", entityData.get(OWNER_NAME));
        output.putInt("Xp", experience);
        output.store("Items", ItemStack.CODEC.listOf(), items);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        entityData.set(OWNER, input.getStringOr("Owner", ""));
        entityData.set(OWNER_NAME, input.getStringOr("OwnerName", ""));
        experience = input.getIntOr("Xp", 0);
        items.clear();
        items.addAll(input.read("Items", ItemStack.CODEC.listOf()).orElse(List.of()));
    }
}
