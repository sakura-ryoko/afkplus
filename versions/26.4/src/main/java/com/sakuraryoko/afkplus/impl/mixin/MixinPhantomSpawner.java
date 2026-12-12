/*
 * This file is part of the AfkPlus project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  Sakura Ryoko and contributors
 *
 * AfkPlus is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * AfkPlus is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with AfkPlus.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.sakuraryoko.afkplus.impl.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import org.jetbrains.annotations.ApiStatus;

import net.minecraft.server.level.ServerLevel;
//#if MC >= 12001
import net.minecraft.server.level.ServerPlayer;
//#else
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.world.entity.player.Player;
//#endif
import net.minecraft.world.level.levelgen.PhantomSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//#if MC >= 12105
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#else
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif

import com.sakuraryoko.afkplus.impl.events.PlayerEventsHandler;

@Mixin(PhantomSpawner.class)
@ApiStatus.Internal
public class MixinPhantomSpawner
{
    @Unique private ServerPlayer afkPlayer;

	@Inject(method = "tick(Lnet/minecraft/server/level/ServerLevel;Z)V",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/server/level/ServerPlayer;blockPosition()Lnet/minecraft/core/BlockPos;")
    )
    private void capturePlayerForMath(ServerLevel level, boolean spawnEnemies, CallbackInfo ci,
                                      @Local(name = "player") ServerPlayer serverPlayer)
    {
        this.afkPlayer = serverPlayer;
    }

	@ModifyArg(method = "tick(Lnet/minecraft/server/level/ServerLevel;Z)V",
               at = @At(value = "INVOKE",
                        target = "Ljava/lang/Math;clamp(JII)I"),
               index = 0)
    private long checkForAfkPlayer(long value)
    {
        return PlayerEventsHandler.getInstance().onCheckBypassInsomnia(this.afkPlayer, Long.valueOf(value).intValue());
    }
}
