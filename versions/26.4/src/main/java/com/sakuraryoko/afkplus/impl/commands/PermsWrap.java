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

package com.sakuraryoko.afkplus.impl.commands;

import java.util.function.Predicate;
import javax.annotation.Nonnull;
import org.jetbrains.annotations.NotNull;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.world.entity.Entity;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.impl.permission.FabricPermissionCommandCheck;

import com.sakuraryoko.afkplus.impl.Reference;

/**
 * (Lucko) Fabric Permissions API support only begins with MC 1.16.4+
 */
public class PermsWrap
{
    public static final String REGEX_ALLOWED = "[^a-z0-9:_./\\-]+";        // Identifier Safe

    // To be used while Permissions API is broken
    public static <T extends PermissionSetSupplier> PermissionProviderCheck<T> owner()
    {
        return Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS);
    }

    public static <T extends PermissionSetSupplier> PermissionProviderCheck<T> admin()
    {
        return Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS);
    }

    public static <T extends PermissionContextOwner> Predicate<T> check(@NotNull String node, int level)
    {
        PermissionLevel pl = PermissionLevel.byId(Math.clamp(level, 0, PermissionLevel.OWNERS.id()));
        return check(node, pl);
    }

    public static <T extends PermissionContextOwner> Predicate<T> check(@NotNull String node, PermissionLevel pl)
    {
        // See 'PermissionPredicates'
        var fallbackPermission = new Permission.HasCommandLevel(pl);
        Identifier id = Identifier.parse(sanitizeNode(node));

        return new FabricPermissionCommandCheck<>(x ->
                                                          x.checkPermission(id, pl),
                                                  x ->
                                                          x instanceof PermissionSetSupplier supplier && supplier.permissions().hasPermission(fallbackPermission)
        );
    }

    public static boolean check(@Nonnull Entity entity, @Nonnull String node, int pl)
    {
        return check(entity, node, PermissionLevel.byId(Math.clamp(pl, 0, PermissionLevel.OWNERS.id())));
    }

    public static boolean check(@Nonnull Entity entity, @Nonnull String node, @Nonnull PermissionLevel pl)
    {
        final String prefixed = Reference.MOD_ID + ":" + node;
        Identifier id = Identifier.tryParse(sanitizeNode(prefixed));

        if (id != null)
        {
            return entity.checkPermission(id, pl);
        }

        return false;
    }

    public static String sanitizeNode(@Nonnull final String node)
    {
        return node.toLowerCase().replaceAll(REGEX_ALLOWED, "");
    }
}
