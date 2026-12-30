package io.tokira.optimizations;

import io.tokira.optimizations.config.OptimizationSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/** Paper entry point and diagnostics for the early mixin optimizations. */
public final class TokiraOptimizationsPlugin extends JavaPlugin implements CommandExecutor {
    @Override
    public void onEnable() {
        OptimizationSettings.installDefault();
        OptimizationSettings.load();

        if (getServer().getPluginManager().getPlugin("MixinLoader") == null) {
            getLogger().warning(
                    "MixinLoader was not found. The memory mixins cannot be applied; "
                            + "install MixinLoader 2.1.0 in plugins/ and restart; mixins may not be active."
                    );
                } else {
                    getLogger().info("Tokira Optimizations plugin enabled; verify MixinLoader applied the mixins before relying on savings.");
        }

        var command = getCommand("tokira");
        if (command != null) {
            command.setExecutor(this::onCommand);
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            OptimizationSettings.load();
            sender.sendMessage("Tokira settings reloaded from " + OptimizationSettings.CONFIG_PATH
                    + ". Restart the server for mixin changes to take effect.");
            return true;
        }

        OptimizationSettings settings = OptimizationSettings.get();
        Runtime runtime = Runtime.getRuntime();
        long usedMiB = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
        long maxMiB = runtime.maxMemory() / 1024 / 1024;

        sender.sendMessage("Tokira Optimizations 1.0.0 (Paper 26.3)");
        sender.sendMessage("Server: " + getServer().getVersion() + " | Java: " + System.getProperty("java.version"));
        sender.sendMessage("Heap: " + usedMiB + " MiB used / " + maxMiB + " MiB maximum");
        sender.sendMessage("MixinLoader: " + (getServer().getPluginManager().getPlugin("MixinLoader") != null ? "detected" : "MISSING"));
        sender.sendMessage("neighbor-lookup=" + settings.neighborLookup()
                + " | property-storage=" + settings.propertyStorage()
                + " | compact-fast-map=" + settings.compactFastMap());
        sender.sendMessage("blockstate-cache-dedup=" + settings.blockstateCacheDedup()
                + " | data-component-empty-map=" + settings.dataComponentEmptyMap());
        sender.sendMessage("Configuration: " + OptimizationSettings.CONFIG_PATH
                + " (restart required after editing mixin settings)");
        return true;
    }
}
