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

import java.util.List;
import org.jetbrains.annotations.ApiStatus;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;

import com.sakuraryoko.afkplus.impl.AfkPlus;
import com.sakuraryoko.afkplus.impl.Reference;
import com.sakuraryoko.afkplus.impl.commands.PermsWrap;
import com.sakuraryoko.afkplus.impl.compat.morecolors.TextHandler;
import com.sakuraryoko.afkplus.impl.compat.vanish.VanishAPICompat;
import com.sakuraryoko.afkplus.impl.config.AfkConfigHandler;
import com.sakuraryoko.afkplus.impl.config.ConfigWrap;
import com.sakuraryoko.afkplus.impl.modinit.AfkPlusInit;
import com.sakuraryoko.afkplus.impl.player.AfkPlayer;
import com.sakuraryoko.afkplus.impl.player.AfkPlayerInfo;
import com.sakuraryoko.afkplus.impl.player.AfkPlayerList;
import com.sakuraryoko.corelib.api.commands.IServerCommand;
import com.sakuraryoko.corelib.api.modinit.ModInitData;
import com.sakuraryoko.corelib.impl.config.ConfigManager;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

@ApiStatus.Internal
public class AfkPlusCommand implements IServerCommand
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment)
    {
        dispatcher.register(
                literal(this.getName())
                        .requires(PermsWrap.check(this.getName(), ConfigWrap.afk().afkPlusCommandPermissions))
                        .executes(ctx ->
                                          this.about(ctx.getSource(), ctx))
                        /*
                        .then(literal("test")
                                      .requires(PermsWrap.check(this.getName()+".test", ConfigWrap.afk().afkPlusCommandPermissions))
                                      .executes(ctx -> this.test(ctx.getSource(), ctx))
                        )
                         */
                        .then(literal("reload")
                                      .requires(PermsWrap.check(this.getName()+".reload", ConfigWrap.afk().afkPlusCommandPermissions))
                                      .executes(ctx ->
                                                        this.reload(ctx.getSource(), ctx))
                        )
                        .then(literal("save")
                                      .requires(PermsWrap.check(this.getName()+".save", ConfigWrap.afk().afkPlusCommandPermissions))
                                      .executes(ctx ->
                                                        this.save(ctx.getSource(), ctx))
                        )
                        .then(literal("defaults")
                                      .requires(PermsWrap.check(this.getName()+".defaults", 4))
                                      .executes(ctx ->
                                                        this.defaults(ctx.getSource(), ctx))
                        )
                        .then(literal("set")
                                      .requires(PermsWrap.check(this.getName()+".set", ConfigWrap.afk().afkPlusCommandPermissions))
                                      .then(argument("player",
                                                     EntityArgument.player())
                                                    .executes((ctx) ->
                                                                      this.setAfk(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "", ctx))
                                                    .then(argument("reason", StringArgument.greedyString())
                                                                  .requires(PermsWrap.check(this.getName()+".set", ConfigWrap.afk().afkPlusCommandPermissions))
                                                                  .executes((ctx) ->
                                                                                    this.setAfk(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), StringArgument.getString(ctx, "reason"), ctx))
                                                    )
                                      )
                        )
                        .then(literal("clear")
                                      .requires(PermsWrap.check(this.getName()+".clear", ConfigWrap.afk().afkPlusCommandPermissions))
                                      .then(argument("player", EntityArgument.player())
                                                    .executes(ctx ->
                                                                      this.clearAfk(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), ctx))
                                      )
                        )
                        .then(literal("info")
                                      .requires(PermsWrap.check(this.getName()+".info", ConfigWrap.afk().afkPlusCommandPermissions))
                                      .then(argument("player", EntityArgument.player())
                                                    .executes(ctx ->
                                                                      this.infoAfkPlayer(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), ctx))
                                      )
                        )
                        .then(literal("damage")
                                      .requires(PermsWrap.check(this.getName()+".damage", ConfigWrap.afk().afkPlusCommandPermissions))
                                      .then(literal("disable")
                                                    .requires(PermsWrap.check(this.getName()+".damage.disable", ConfigWrap.afk().afkPlusCommandPermissions))
                                                    .then(argument("player", EntityArgument.player())
                                                                  .executes(ctx ->
                                                                                    this.disableDamagePlayer(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), ctx))
                                                    )
                                      )
                                      .then(literal("enable")
                                                    .requires(PermsWrap.check(this.getName()+".damage.enable", ConfigWrap.afk().afkPlusCommandPermissions))
                                                    .then(argument("player", EntityArgument.player())
                                                                  .executes(ctx ->
                                                                                    this.enableDamagePlayer(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), ctx))
                                                    )
                                      )
                        )
                        .then(literal("update")
                                      .requires(PermsWrap.check(this.getName()+".update", ConfigWrap.afk().afkPlusCommandPermissions))
                                      .then(argument("player", EntityArgument.player())
                                                    .executes(ctx ->
                                                                      this.updatePlayer(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), ctx)
                                                    )
                                      )
                        )

        );
    }

    @Override
    public String getName()
    {
        return this.getModId();
    }

    @Override
    public String getModId()
    {
        return Reference.MOD_ID;
    }

    private int about(CommandSourceStack src, CommandContext<CommandSourceStack> context)
    {
        List<Component> info = AfkPlusInit.getInstance().getPlaceholderFormatted(ModInitData.ALL_INFO);
        String user = src.getTextName();

        for (Component entry : info)
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> entry, false);
            //#else
            //$$ context.getSource().sendSuccess(entry, false);
            //#endif
        }

        AfkPlus.debugLog("{} has executed /afkplus .", user);
        return 1;
    }

    /*
    private int test(CommandSourceStack src, CommandContext<CommandSourceStack> context)
    {
        String user = src.getTextName();

        //#if MC >= 12001
        context.getSource().sendSuccess(() -> CoreLibAPI.getTimeDurationTest(true), false);
        context.getSource().sendSuccess(() -> CoreLibAPI.getTimeDateTest(true), false);
        //#else
        //$$ context.getSource().sendSuccess(CoreLibAPI.getTimeDurationTest(true), false);
        //$$ context.getSource().sendSuccess(CoreLibAPI.getTimeDateTest(true), false);
        //#endif

        AfkPlus.debugLog("{} has executed /afkplus test .", user);
        return 1;
    }
     */

    private int reload(CommandSourceStack src, CommandContext<CommandSourceStack> context)
    {
        String user = src.getTextName();
        ConfigManager.getInstance().reloadEach(AfkConfigHandler.getInstance());
        //#if MC >= 12001
        context.getSource().sendSuccess(() -> Component.literal("Reloaded config!"), false);
        //#else
        //$$ context.getSource().sendSuccess(Component.literal("Reloaded config!"), false);
        //#endif
        AfkPlus.LOGGER.info("{} has reloaded the configuration.", user);
        return 1;
    }

    private int save(CommandSourceStack src, CommandContext<CommandSourceStack> context)
    {
        String user = src.getTextName();
        ConfigManager.getInstance().saveEach(AfkConfigHandler.getInstance());
        //#if MC >= 12001
        context.getSource().sendSuccess(() -> Component.literal("Saving config!"), false);
        //#else
        //$$ context.getSource().sendSuccess(Component.literal("Saving config!"), false);
        //#endif
        AfkPlus.LOGGER.info("{} has saved the configuration.", user);
        return 1;
    }

    private int defaults(CommandSourceStack src, CommandContext<CommandSourceStack> context)
    {
        String user = src.getTextName();
        ConfigManager.getInstance().defaultEach(AfkConfigHandler.getInstance());
        //#if MC >= 12001
        context.getSource().sendSuccess(() -> Component.literal("Set config defaults!"), false);
        //#else
        //$$ context.getSource().sendSuccess(Component.literal("Set config defaults!"), false);
        //#endif
        AfkPlus.LOGGER.info("{} has set the default configuration.", user);
        return 1;
    }

    private int setAfk(CommandSourceStack src, ServerPlayer player, String reason, CommandContext<CommandSourceStack> context)
    {
        AfkPlayer afkPlayer = AfkPlayerList.getInstance().addOrGetPlayer(player);
        String user = src.getTextName();

        if (VanishAPICompat.hasVanish() && VanishAPICompat.isVanishedByEntity(player))
        {
            String response = afkPlayer.getName() + ConfigWrap.mess().whileVanished;
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> TextHandler.getInstance().formatTextSafe(response), false);
            //#else
            //$$ context.getSource().sendSuccess(TextHandler.getInstance().formatTextSafe(response), false);
            //#endif
            return 1;
        }

        if (afkPlayer.isAfk())
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> Component.literal(afkPlayer.getName() + " is already marked as AFK."), false);
            //#else
            //$$ context.getSource().sendSuccess(Component.literal(afkPlayer.getName() + " is already marked as AFK."), false);
            //#endif
            return 1;
        }
        else if ((Util.getMillis() - afkPlayer.getLastAfkTimeMs()) > (ConfigWrap.afk().afkCommandCooldown * 1000L))
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> Component.literal(afkPlayer.getName() + " was AFK too recently.  Give them a second to catch up."), false);
            //#else
            //$$ context.getSource().sendSuccess(Component.literal(afkPlayer.getName() + " was AFK too recently.  Give them a second to catch up."), false);
            //#endif
            return 1;
        }
        else
        {
            if (afkPlayer.isNoAfkEnabled())
            {
                afkPlayer.setNoAfkEnabled(false);
                //AfkPlusLogger.info(user + " set player " + afkPlayer.getName() + "'s NoAfk status OFF.");
                //#if MC >= 12001
                context.getSource().sendSuccess(() -> Component.literal("Toggled player " + afkPlayer.getName() + "'s NoAFK status OFF."), true);
                //#else
                //$$ context.getSource().sendSuccess(Component.literal("Toggled player " + afkPlayer.getName() + "'s NoAFK status OFF."), true);
                //#endif
            }

            if (reason == null && ConfigWrap.mess().defaultReason == null)
            {
                afkPlayer.getHandler().registerAfk("via /afkplus set");
                AfkPlus.LOGGER.info("{} set player {} as AFK", user, afkPlayer.getName());
            }
            else if (reason == null || reason.isEmpty())
            {
                afkPlayer.getHandler().registerAfk(ConfigWrap.mess().defaultReason);
                AfkPlus.LOGGER.info("{} set player {} as AFK for reason: {}", user, afkPlayer.getName(), ConfigWrap.mess().defaultReason);
            }
            else
            {
                afkPlayer.getHandler().registerAfk(reason);
                AfkPlus.LOGGER.info("{} set player {} as AFK for reason: {}", user, afkPlayer.getName(), reason);
            }
        }

        return 1;
    }

    private int clearAfk(CommandSourceStack src, ServerPlayer player, CommandContext<CommandSourceStack> context)
    {
        AfkPlayer afkPlayer = AfkPlayerList.getInstance().addOrGetPlayer(player);
        String user = src.getTextName();

        if (VanishAPICompat.hasVanish() && VanishAPICompat.isVanishedByEntity(player))
        {
            String response = afkPlayer.getName() + ConfigWrap.mess().whileVanished;
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> TextHandler.getInstance().formatTextSafe(response), false);
            //#else
            //$$ context.getSource().sendSuccess(TextHandler.getInstance().formatTextSafe(response), false);
            //#endif
            return 1;
        }

        if (afkPlayer.isAfk())
        {
            afkPlayer.getHandler().unregisterAfk();
            AfkPlus.LOGGER.info("{} cleared player {} from AFK", user, afkPlayer.getName());
        }
        else
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> Component.literal(afkPlayer.getName() + " is not marked as AFK."), false);
            //#else
            //$$ context.getSource().sendSuccess(Component.literal(afkPlayer.getName() + " is not marked as AFK."), false);
            //#endif
        }
        return 1;
    }

    private int infoAfkPlayer(CommandSourceStack src, ServerPlayer player, CommandContext<CommandSourceStack> context)
    {
        AfkPlayer afkPlayer = AfkPlayerList.getInstance().addOrGetPlayer(player);
        String user = src.getTextName();

        if (afkPlayer.isAfk())
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> TextHandler.getInstance().formatTextSafe(AfkPlayerInfo.getString(afkPlayer)), false);
            context.getSource().sendSuccess(() -> AfkPlayerInfo.getReason(afkPlayer, src), false);
            //#else
            //$$ context.getSource().sendSuccess(TextHandler.getInstance().formatTextSafe(AfkPlayerInfo.getString(afkPlayer)), false);
            //$$ context.getSource().sendSuccess(AfkPlayerInfo.getReason(afkPlayer, src), false);
            //#endif
            AfkPlus.LOGGER.info("{} displayed {}'s AFK info.", user, afkPlayer.getName());
        }
        else
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> Component.literal(afkPlayer.getName() + " is not marked as AFK."), false);
            //#else
            //$$ context.getSource().sendSuccess(Component.literal(afkPlayer.getName() + " is not marked as AFK."), false);
            //#endif
        }
        return 1;
    }

    private int disableDamagePlayer(CommandSourceStack src, ServerPlayer player, CommandContext<CommandSourceStack> context)
    {
        AfkPlayer afkPlayer = AfkPlayerList.getInstance().addOrGetPlayer(player);
        String user = src.getTextName();

        if (VanishAPICompat.hasVanish() && VanishAPICompat.isVanishedByEntity(player))
        {
            String response = afkPlayer.getName() + ConfigWrap.mess().whileVanished;
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> TextHandler.getInstance().formatTextSafe(response), false);
            //#else
            //$$ context.getSource().sendSuccess(TextHandler.getInstance().formatTextSafe(response), false);
            //#endif
            return 1;
        }
        if (afkPlayer.isLockDamageEnabled())
        {
            afkPlayer.getHandler().unlockDamageEnabled();
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> Component.literal("Allowing Damage Disable feature for player " + afkPlayer.getName()), true);
            //#else
            //$$ context.getSource().sendSuccess(Component.literal("Allowing Damage Disable feature for player " + afkPlayer.getName()), true);
            //#endif
            AfkPlus.LOGGER.info("{} Allowing Damage Disable feature for player {}", user, afkPlayer.getName());
        }
        else
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> Component.literal("Damage Disable is already allowed for player " + afkPlayer.getName()), false);
            //#else
            //$$ context.getSource().sendSuccess(Component.literal("Damage Disable is already allowed for player " + afkPlayer.getName()), false);
            //#endif
        }
        return 1;
    }

    private int enableDamagePlayer(CommandSourceStack src, ServerPlayer player, CommandContext<CommandSourceStack> context)
    {
        AfkPlayer afkPlayer = AfkPlayerList.getInstance().addOrGetPlayer(player);
        String user = src.getTextName();

        if (VanishAPICompat.hasVanish() && VanishAPICompat.isVanishedByEntity(player))
        {
            String response = afkPlayer.getName() + ConfigWrap.mess().whileVanished;
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> TextHandler.getInstance().formatTextSafe(response), false);
            //#else
            //$$ context.getSource().sendSuccess(TextHandler.getInstance().formatTextSafe(response), false);
            //#endif
            return 1;
        }
        if (!afkPlayer.isLockDamageEnabled())
        {
            afkPlayer.getHandler().lockDamageEnabled();
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> Component.literal("Force-Enabling Damage for player " + afkPlayer.getName()), true);
            //#else
            //$$ context.getSource().sendSuccess(Component.literal("Force-Enabling Damage for player " + afkPlayer.getName()), true);
            //#endif
            AfkPlus.LOGGER.info("{} Force-Enabling Damage for player {}", user, afkPlayer.getName());
        }
        else
        {
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> Component.literal("Damage Disable is already disallowed for player " + afkPlayer.getName()), false);
            //#else
            //$$ context.getSource().sendSuccess(Component.literal("Damage Disable is already disallowed for player " + afkPlayer.getName()), false);
            //#endif
        }
        return 1;
    }

    private int updatePlayer(CommandSourceStack src, ServerPlayer player, CommandContext<CommandSourceStack> context)
    {
        AfkPlayer afkPlayer = AfkPlayerList.getInstance().addOrGetPlayer(player);
        String user = src.getTextName();

        if (VanishAPICompat.hasVanish() && VanishAPICompat.isVanishedByEntity(player))
        {
            String response = afkPlayer.getName() + ConfigWrap.mess().whileVanished;
            //#if MC >= 12001
            context.getSource().sendSuccess(() -> TextHandler.getInstance().formatTextSafe(response), false);
            //#else
            //$$ context.getSource().sendSuccess(TextHandler.getInstance().formatTextSafe(response), false);
            //#endif
            return 1;
        }

        afkPlayer.getHandler().updatePlayerList();
        //#if MC >= 12001
        context.getSource().sendSuccess(() -> Component.literal("Updating player list entry for " + afkPlayer.getName()), false);
        //#else
        //$$ context.getSource().sendSuccess(Component.literal("Updating player list entry for " + afkPlayer.getName()), false);
        //#endif
        AfkPlus.LOGGER.info("{} updated player list entry for {}", user, afkPlayer.getName());
        return 1;
    }
}
