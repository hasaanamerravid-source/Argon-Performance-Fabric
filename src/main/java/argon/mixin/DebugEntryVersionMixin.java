package argon.mixin;

import argon.ArgonOptions;
import argon.FrameCadence;
import argon.debug.ArgonDebugLines;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Writes Argon's line next to the game version on 26.4's debug screen.
 *
 * <p>26.4 replaced the per-batch {@code extractLines} path with debug entries that each render
 * once per frame, and the version entry is the one that owns the priority line. Injecting there
 * keeps the line in the priority block without touching the column layout, and there is no
 * second batch to de-duplicate against any more.
 */
@Mixin(targets = "net.minecraft.client.gui.components.debug.DebugEntryVersion", remap = false)
public class DebugEntryVersionMixin {
    @Inject(
        method = "display(Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/chunk/LevelChunk;)V",
        at = @At("TAIL"),
        require = 1,
        remap = false
    )
    private void argon$debugLine(
        DebugScreenDisplayer displayer,
        Level level,
        LevelChunk clientChunk,
        LevelChunk serverChunk,
        CallbackInfo callbackInfo
    ) {
        displayer.addPriorityLine(ArgonDebugLines.current(argon$pacing()));
    }

    /**
     * Whether Argon is the one pacing frames.
     *
     * <p>Vanilla only calls the frame limiter while the limit is below the unlimited cut-off, so
     * the limiter mixin never sees an unlimited frame rate and the pacing state it keeps would
     * stay set from the last limited frame. The live limit is read here so the line reports the
     * frame rate that is actually being applied.
     */
    private static boolean argon$pacing() {
        if (!ArgonOptions.FRAME_CADENCE) {
            return false;
        }
        int limit = Minecraft.getInstance().getFramerateLimitTracker().getFramerateLimit();
        return limit > 0 && limit < Options.UNLIMITED_FRAMERATE_CUTOFF && FrameCadence.isPacing();
    }
}
