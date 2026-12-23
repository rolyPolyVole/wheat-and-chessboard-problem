package dev.rolypolyvole.wheatandchessboard.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import dev.rolypolyvole.wheatandchessboard.game.Challenge
import dev.rolypolyvole.wheatandchessboard.util.Messages
import net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.hasPermission
import net.minecraft.commands.Commands.literal
import net.minecraft.network.chat.Component

class EndCommand {
    fun build(): LiteralArgumentBuilder<CommandSourceStack> {
        return literal("end")
            .requires(hasPermission(LEVEL_GAMEMASTERS))
            .executes { end(it.source, false) }
            .then(
                literal("abort")
                    .executes { end(it.source, true) }
            )
    }

    private fun end(source: CommandSourceStack, abort: Boolean): Int {
        val challenge = Challenge.current ?: return 0

        if (!challenge.end(abort)) {
            source.sendFailure(Component.literal("No challenge is running."))
            return 0
        }

        val reply = if (abort) "<gray>Aborted the challenge.</gray>" else "<gray>Ended the challenge.</gray>"
        val message = Messages.component(reply)

        source.sendSuccess({ message }, true)
        return Command.SINGLE_SUCCESS
    }
}
