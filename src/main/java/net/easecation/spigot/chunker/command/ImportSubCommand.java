package net.easecation.spigot.chunker.command;

import net.easecation.spigot.chunker.core.ConversionResult;
import net.easecation.spigot.chunker.core.ConversionTask;
import net.easecation.spigot.chunker.core.SpigotChunkerConverter;
import net.easecation.spigot.chunker.core.VersionDetector;
import net.easecation.spigot.chunker.util.MessageUtils;
import net.easecation.spigot.chunker.util.WorldUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * /chunker import <worldName> <sourcePath> [targetVersion]
 * <p>
 * 从指定路径导入世界
 */
public class ImportSubCommand {

    private final Plugin plugin;

    public ImportSubCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 执行导入命令
     *
     * @param sender 命令发送者
     * @param args   参数 [worldName, sourcePath, targetVersion?]
     * @return 是否成功
     */
    public boolean execute(CommandSender sender, String[] args) {
        // 检查权限
        if (!sender.hasPermission("chunker.import")) {
            MessageUtils.sendError(sender, "你没有权限执行此命令");
            return true;
        }

        // 检查参数
        if (args.length < 2) {
            MessageUtils.sendError(sender, "用法: /chunker import <世界名> <源路径> [目标版本]");
            MessageUtils.sendInfo(sender, "示例: /chunker import myworld /path/to/world");
            MessageUtils.sendInfo(sender, "示例: /chunker import myworld /path/to/world JAVA_1_20_4");
            return true;
        }

        String worldName = args[0];
        String sourcePath = args[1];
        String targetVersion = args.length > 2 ? args[2] : VersionDetector.getCurrentJavaFormat();

        // 验证源目录
        File sourceDir = new File(sourcePath);
        if (!sourceDir.exists()) {
            MessageUtils.sendError(sender, "源目录不存在: " + sourcePath);
            return true;
        }

        if (!WorldUtils.isValidWorldDirectory(sourceDir)) {
            MessageUtils.sendError(sender, "源目录不是有效的 Minecraft 世界");
            return true;
        }

        // 检查目标世界是否已存在
        if (WorldUtils.worldExists(worldName)) {
            MessageUtils.sendError(sender, "世界已存在: " + worldName);
            return true;
        }

        if (WorldUtils.isWorldLoaded(worldName)) {
            MessageUtils.sendError(sender, "世界已加载: " + worldName);
            return true;
        }

        File outputDir = WorldUtils.createImportDirectory(worldName);

        // 显示转换信息
        MessageUtils.sendMessage(sender, "开始导入世界...");
        MessageUtils.sendInfo(sender, "源: " + sourceDir.getAbsolutePath());
        MessageUtils.sendInfo(sender, "目标: " + outputDir.getAbsolutePath());
        MessageUtils.sendInfo(sender, "目标版本: " + targetVersion);

        // 异步执行转换
        final String finalWorldName = worldName;
        final String finalTargetVersion = VersionDetector.parseVersionFormat(targetVersion);

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            SpigotChunkerConverter converter = new SpigotChunkerConverter.Builder()
                    .inputDirectory(sourceDir)
                    .outputDirectory(outputDir)
                    .targetFormat(finalTargetVersion)
                    .preserveUnknownEntities(true)
                    .preserveUnknownBlockEntities(true)
                    .build();

            ConversionResult result = converter.convert();

            if (!result.isSuccess()) {
                Bukkit.getScheduler().runTask(plugin, () ->
                        MessageUtils.sendError(sender, "转换失败: " + result.getErrorMessage()));
                return;
            }

            Bukkit.getScheduler().runTask(plugin, () -> {
                MessageUtils.sendMessage(sender, "转换中: " + result.getInputInfo() + " -> " + result.getOutputInfo());
            });

            // 启动进度监控
            new ConversionTask(plugin, result.getTask().get(), sender, success -> {
                if (success) {
                    // 转换成功后尝试自动加载世界（如果有 Multiverse）
                    tryLoadWithMultiverse(sender, finalWorldName);
                }
            }).startMonitoring();
        });

        return true;
    }

    /**
     * 尝试使用 Multiverse 加载世界
     */
    private void tryLoadWithMultiverse(CommandSender sender, String worldName) {
        if (Bukkit.getPluginManager().getPlugin("Multiverse-Core") != null) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                        "mv import " + worldName + " normal");
                MessageUtils.sendSuccess(sender, "已自动通过 Multiverse 加载世界: " + worldName);
            });
        } else {
            MessageUtils.sendInfo(sender, "请使用 Multiverse 命令加载世界或重启服务器");
            MessageUtils.sendInfo(sender, "命令: /mv import " + worldName + " normal");
        }
    }

    /**
     * Tab 补全
     */
    public List<String> tabComplete(String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // 世界名 - 无补全
        } else if (args.length == 2) {
            // 源路径 - 无补全
        } else if (args.length == 3) {
            // 目标版本
            String prefix = args[2].toUpperCase();
            for (String version : VersionDetector.getSupportedJavaVersions()) {
                if (version.startsWith(prefix)) {
                    completions.add(version);
                }
            }
        }

        return completions;
    }
}
