package net.easecation.spigot.chunker;

import net.easecation.spigot.chunker.command.ChunkerCommand;
import net.easecation.spigot.chunker.core.VersionDetector;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * ChunkerSpigot 插件主类
 * <p>
 * 使用 Chunker 转换 Minecraft 地图格式
 */
public class ChunkerSpigot extends JavaPlugin {

    private static ChunkerSpigot instance;

    @Override
    public void onEnable() {
        instance = this;

        getLogger().info("ChunkerSpigot 正在启动...");

        // 注册命令
        ChunkerCommand chunkerCommand = new ChunkerCommand(this);
        PluginCommand command = getCommand("chunker");
        if (command != null) {
            command.setExecutor(chunkerCommand);
            command.setTabCompleter(chunkerCommand);
        } else {
            getLogger().severe("无法注册 chunker 命令!");
        }

        // 检测 Multiverse
        if (getServer().getPluginManager().getPlugin("Multiverse-Core") != null) {
            getLogger().info("检测到 Multiverse-Core，导入完成后将自动加载世界");
        }

        getLogger().info("ChunkerSpigot 已启用!");
        getLogger().info("当前服务器版本: " + VersionDetector.getCurrentJavaFormat());
        getLogger().info("使用 /chunker help 查看帮助");
    }

    @Override
    public void onDisable() {
        getLogger().info("ChunkerSpigot 已禁用!");
        instance = null;
    }

    /**
     * 获取插件实例
     */
    public static ChunkerSpigot getInstance() {
        return instance;
    }
}
