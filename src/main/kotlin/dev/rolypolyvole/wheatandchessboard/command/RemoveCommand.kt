package dev.rolypolyvole.wheatandchessboard.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType.getString
import com.mojang.brigadier.arguments.StringArgumentType.word
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import dev.rolypolyvole.wheatandchessboard.game.Challenge
import dev.rolypolyvole.wheatandchessboard.util.Messages
import net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.hasPermission
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.network.chat.Component

class RemoveCommand {
    fun build(): LiteralArgumentBuilder<CommandSourceStack> {
        return literal("remove")
            .requires(hasPermission(LEVEL_GAMEMASTERS))
            .then(
                literal("all")
                    .executes { removeAll(it.source) }
            )
            .then(
                argument("player", word())
                    .suggests { _, builder -> SuggestionContext.suggest(participantNames(), builder) }
                    .executes { remove(it.source, getString(it, "player")) }
            )
    }

    private fun remove(source: CommandSourceStack, name: String): Int {
        val challenge = Challenge.current ?: return 0

        if (!challenge.remove(name)) {
            source.sendFailure(Component.literal("That player is not in the challenge."))
            return 0
        }

        val message = Messages.component("<gray>Removed <aqua><player></aqua> from the challenge.</gray>", mapOf("player" to name))

        source.sendSuccess({ message }, true)
        return Command.SINGLE_SUCCESS
    }

    private fun removeAll(source: CommandSourceStack): Int {
        val challenge = Challenge.current ?: return 0
        val removed = challenge.removeAll()

        if (removed == 0) {
            source.sendFailure(Component.literal("The challenge is currently empty."))
            return 0
        }

        val message = Messages.component(
            "<gray>Removed <aqua><count></aqua> <players> from the challenge.</gray>",
            mapOf("count" to removed, "players" to Messages.plural(removed, "player"))
        )

        source.sendSuccess({ message }, true)
        return Command.SINGLE_SUCCESS
    }

    private fun participantNames(): List<String> {
        return Challenge.current?.state?.players?.values?.map { it.name } ?: listOf()
    }
}
