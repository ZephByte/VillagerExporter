package org.zephbyte.villagerExporter

import org.bukkit.plugin.java.JavaPlugin

class VillagerExporter : JavaPlugin() {

    override fun onEnable() {
        getCommand("exportvillager")?.setExecutor(VillagerExporterCommand())
        logger.info("VillagerExporter has been enabled!")
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }
}
