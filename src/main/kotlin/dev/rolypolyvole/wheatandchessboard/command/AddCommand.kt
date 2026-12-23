package dev.rolypolyvole.wheatandchessboard.command

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import dev.rolypolyvole.wheatandchessboard.game.Challenge
import dev.rolypolyvole.wheatandchessboard.util.Messages
import net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.hasPermission
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.server.level.ServerPlayer

class AddCommand {
    fun build(): LiteralArgumentBuilder<CommandSourceStack> {
        return literal("add")
            .requires(hasPermission(LEVEL_GAMEMASTERS))
            .then(
                literal("all")
                    .executes { add(it.source, it.source.server.playerList.players) }
            )
            .then(
                argument("players", EntityArgument.players())
                    .executes { add(it.source, EntityArgument.getPlayers(it, "players")) }
            )
    }

    private fun add(source: CommandSourceStack, players: Collection<ServerPlayer>): Int {
        val challenge = Challenge.current ?: return 0
        val added = players.count { challenge.add(it) }
        val message = Messages.component(
            "<gray>Added <aqua><count></aqua> <players> to the challenge.</gray>",
            mapOf("count" to added, "players" to Messages.plural(added, "player"))
        )

        source.sendSuccess({ message }, true)
        return added
    }
}
