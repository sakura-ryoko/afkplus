/*
 * This file is part of the AfkPlus project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2024  Sakura Ryoko and contributors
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

package com.sakuraryoko.afkplus.impl.commands.server;

import org.jetbrains.annotations.ApiStatus;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import com.sakuraryoko.afkplus.impl.Reference;
import com.sakuraryoko.afkplus.impl.commands.PermsWrap;
import com.sakuraryoko.afkplus.impl.compat.morecolors.TextHandler;
import com.sakuraryoko.afkplus.impl.compat.vanish.VanishAPICompat;
import com.sakuraryoko.afkplus.impl.config.ConfigWrap;
import com.sakuraryoko.afkplus.impl.placeholders.PlaceholderUtils;
import com.sakuraryoko.afkplus.impl.player.AfkPlayer;
import com.sakuraryoko.afkplus.impl.player.AfkPlayerList;
import com.sakuraryoko.corelib.api.commands.IServerCommand;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

@ApiStatus.Internal
public class AfkCommand implements IServerCommand
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment)
    {
        dispatcher.register(
                literal(this.getName())
                        .requires(PermsWrap.check(this.getName(), ConfigWrap.afk().afkCommandPermissions))
                        .executes(ctx ->
                                          this.setAfk(ctx.getSource(), "", ctx))
                        .then(argument("reason", StringArgument.greedyString())
                                      .requires(PermsWrap.check(this.getName(), ConfigWrap.afk().afkCommandPermissions))
                                      .executes(ctx ->
                                                        this.setAfk(ctx.getSource(), StringArgument.getString(ctx, "reason"), ctx))
                        )
        );
    }

    @Override
    public String getName()
    {
        return "afk";
    }

    @Override
    public String getModId()
    {
        return Reference.MOD_ID;
    }

    private int setAfk(CommandSourceStack src, String reason, CommandContext<CommandSourceStack> context)
    {
        if (src.getPlayer() == null)
        {
            return 0;
        }

        if (VanishAPICompat.hasVanish() && VanishAPICompat.isVanishedByEntity(src.getPlayer()))
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> TextHandler.getInstance().formatTextSafe(ConfigWrap.mess().whileYourVanished), false);
            //#else
            //$$ context.getSource().sendSuccess(TextHandler.getInstance().formatTextSafe(ConfigWrap.mess().whileYourVanished), false);
            //#endif
            return 1;
        }

        AfkPlayer afkPlayer = AfkPlayerList.getInstance().addOrGetPlayer(src.getPlayer());

        if (afkPlayer.isAfk())
        {
            afkPlayer.getHandler().unregisterAfk();
        }
        else if ((Util.getMillis() - afkPlayer.getLastAfkTimeMs()) < (ConfigWrap.afk().afkCommandCooldown * 1000L))
        {
            Component mess1 = TextHandler.getInstance().formatTextSafe(ConfigWrap.mess().afkCooldownGreeting);
            Component result = PlaceholderUtils.parseText(mess1, PlaceholderUtils.ofPlayer(src.getPlayer()));

            //#if MC >= 12001
            context.getSource().sendSuccess(() -> result, false);
            //#else
            //$$ context.getSource().sendSuccess(result, false);
            //#endif
            return 1;
        }
        else
        {
            if (reason == null && ConfigWrap.mess().defaultReason == null)
            {
                afkPlayer.getHandler().registerAfk(null);
            }
            else if (reason == null || reason.isEmpty())
            {
                afkPlayer.getHandler().registerAfk(ConfigWrap.mess().defaultReason);
            }
            else
            {
                afkPlayer.getHandler().registerAfk(reason);
            }
        }

        return 1;
    }
}
