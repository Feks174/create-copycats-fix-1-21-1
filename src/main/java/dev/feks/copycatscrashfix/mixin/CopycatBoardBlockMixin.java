package dev.feks.copycatscrashfix.mixin;

import com.copycatsplus.copycats.content.copycat.board.CopycatBoardBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.copycatsplus.copycats.utility.BlockUtils;
import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(value = CopycatBoardBlock.class, remap = false)
public abstract class CopycatBoardBlockMixin {

    @Inject(method = "transformStorage", at = @At("HEAD"), cancellable = true, remap = false)
    private void crashfix$safeTransformStorage(BlockState state, IMultiStateCopycatBlockEntity be,
                                               StructureTransform transform, CallbackInfo ci) {
        be.getMaterialItemStorage().remapStorage(key -> {
            Direction direction = crashfix$toDirection(key);
            return direction == null
                    ? key
                    : BlockUtils.transformFacing(transform, direction).getName().toLowerCase(Locale.ROOT);
        });
        ci.cancel();
    }

    private static Direction crashfix$toDirection(String property) {
        return switch (property) {
            case "up" -> Direction.UP;
            case "down" -> Direction.DOWN;
            case "north" -> Direction.NORTH;
            case "south" -> Direction.SOUTH;
            case "east" -> Direction.EAST;
            case "west" -> Direction.WEST;
            default -> null;
        };
    }
}
