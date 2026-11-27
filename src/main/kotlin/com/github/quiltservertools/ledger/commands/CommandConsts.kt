package com.github.quiltservertools.ledger.commands

import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.server.permissions.Permission
import net.minecraft.server.permissions.PermissionCheck
import net.minecraft.server.permissions.PermissionLevel
import net.minecraft.server.permissions.PermissionProviderCheck

object CommandConsts {
    const val PARAMS = "params"
    const val PERMISSION_LEVEL = 3

    /**
     * Command node requirement. Since 26.4 every node must use a vanilla [PermissionProviderCheck],
     * so this checks the vanilla command permission level only (no permission nodes).
     */
    fun requirement(level: Int = PERMISSION_LEVEL): PermissionProviderCheck<CommandSourceStack> =
        Commands.hasPermission(PermissionCheck.Require(Permission.HasCommandLevel(PermissionLevel.byId(level))))
}
