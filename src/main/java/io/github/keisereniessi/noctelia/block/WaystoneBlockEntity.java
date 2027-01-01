package io.github.keisereniessi.noctelia.block;

import io.github.keisereniessi.noctelia.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class WaystoneBlockEntity extends BlockEntity {
    private UUID id;
    private String name = "";

    public WaystoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WAYSTONE.get(), pos, state);
    }

    /** Stable identity of this waystone, created the first time it is needed. */
    public UUID waystoneId() {
        if (id == null) {
            id = UUID.randomUUID();
            setChanged();
        }
        return id;
    }

    public String waystoneName() {
        return name;
    }

    public void setWaystoneName(String newName) {
        name = newName;
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (id != null) {
            output.putString("WaystoneId", id.toString());
        }
        output.putString("WaystoneName", name);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        String stored = input.getStringOr("WaystoneId", "");
        id = stored.isEmpty() ? null : UUID.fromString(stored);
        name = input.getStringOr("WaystoneName", "");
    }
}
