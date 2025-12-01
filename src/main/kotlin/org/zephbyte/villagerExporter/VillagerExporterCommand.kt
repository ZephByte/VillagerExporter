package org.zephbyte.villagerExporter

import net.md_5.bungee.api.ChatColor
import net.md_5.bungee.api.chat.ClickEvent
import net.md_5.bungee.api.chat.ComponentBuilder
import net.md_5.bungee.api.chat.HoverEvent
import net.md_5.bungee.api.chat.TextComponent
import org.bukkit.Location
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.entity.Villager
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MerchantRecipe
import java.util.Locale

class VillagerExporterCommand : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("This command can only be run by a player.")
            return true
        }

        val player = sender
        val villager = findFocusedVillager(player, 5.0)
        if (villager == null) {
            player.sendMessage("No villager in sight within 5 blocks.")
            return true
        }

        val commandString = generateSummonCommand(villager)

        player.sendMessage("Generated command for 1.20.1:")
        sendCopyableMessage(player, commandString)

        return true
    }

    private fun findFocusedVillager(player: Player, maxDistance: Double): Villager? {
        val eyeVec = player.eyeLocation.toVector()
        val dir = player.eyeLocation.direction.normalize()
        val step = 0.2
        var distance = 0.0

        while (distance <= maxDistance) {
            val point = eyeVec.clone().add(dir.clone().multiply(distance))
            val world = player.world
            val loc = Location(world, point.x, point.y, point.z)
            val nearby = world.getNearbyEntities(loc, 0.5, 0.5, 0.5)
            for (e in nearby) {
                if (e is Villager) return e
            }
            distance += step
        }

        return null
    }

    // Now generates a summon command with absolute coordinates and rotation so the villager
    // will spawn exactly where the original villager was.
    private fun generateSummonCommand(villager: Villager): String {
        val profession = villager.profession.key.key
        val type = villager.villagerType.key.key
        val level = villager.villagerLevel

        val offers = villager.recipes.joinToString(",") { recipe ->
            recipeToNbt(recipe)
        }

        val loc = villager.location
        val x = String.format(Locale.US, "%.3f", loc.x)
        val y = String.format(Locale.US, "%.3f", loc.y)
        val z = String.format(Locale.US, "%.3f", loc.z)
        val yaw = String.format(Locale.US, "%.1f", loc.yaw) + "f"
        val pitch = String.format(Locale.US, "%.1f", loc.pitch) + "f"

        return "/summon villager $x $y $z {VillagerData:{profession:\"minecraft:$profession\",type:\"minecraft:$type\",level:$level},Offers:{Recipes:[$offers]},Rotation:[$yaw,$pitch]}"
    }

    private fun recipeToNbt(recipe: MerchantRecipe): String {
        val buy = itemStackToNbt(recipe.ingredients[0])
        val buyB = if (recipe.ingredients.size > 1) itemStackToNbt(recipe.ingredients[1]) else null
        val sell = itemStackToNbt(recipe.result)

        var nbt = "{buy:$buy,"
        if (buyB != null) {
            nbt += "buyB:$buyB,"
        }
        nbt += "sell:$sell,uses:${recipe.uses},maxUses:${recipe.maxUses}}"
        return nbt
    }

    private fun itemStackToNbt(item: ItemStack): String {
        return "{id:\"minecraft:${item.type.key.key}\",Count:${item.amount}b}"
    }

    private fun sendCopyableMessage(player: Player, text: String, title: String = "[Click to Copy 1.20 Command]") {
        val message = TextComponent(title)
        message.color = ChatColor.GREEN
        message.clickEvent = ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, text)
        message.hoverEvent = HoverEvent(HoverEvent.Action.SHOW_TEXT, ComponentBuilder("Click to copy command to clipboard").create())
        player.spigot().sendMessage(message)
    }
}
