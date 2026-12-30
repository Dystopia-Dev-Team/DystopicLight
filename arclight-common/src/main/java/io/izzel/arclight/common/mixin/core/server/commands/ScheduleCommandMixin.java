package io.izzel.arclight.common.mixin.core.server.commands;

import net.minecraft.server.commands.ScheduleCommand;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ScheduleCommand.class)
public class ScheduleCommandMixin {

    /**
     * Vanilla stores every scheduled function in the overworld's {@code ScheduledEvents} queue and
     * advances that queue with the overworld's game time. Bukkit/Multiverse worlds use independent
     * {@code PrimaryLevelData} clocks, so computing the trigger time from the source world's clock
     * makes events from a world behind the overworld fire immediately and events from a world ahead
     * of it wait for hundreds of millions of ticks. Always use the queue owner's clock.
     */
    @Redirect(method = "schedule", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getGameTime()J"))
    private static long arclight$scheduleOnOverworldClock(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld != null ? overworld.getGameTime() : level.getGameTime();
    }
}
