package net.easecation.spigot.chunker.command;

import net.easecation.spigot.chunker.core.ConversionResult;
import net.easecation.spigot.chunker.core.ConversionTask;
import net.easecation.spigot.chunker.core.SpigotChunkerConverter;
import net.easecation.spigot.chunker.core.VersionDetector;
import net.easecation.spigot.chunker.util.MessageUtils;
import net.easecation.spigot.chunker.util.WorldUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * /chunker export [targetVersion]
 * <p>
 * 导出当前世界到指定格式
 */
public class ExportSubCommand {

    private final Plugin plugin;
    private static final String DEFAULT_EXPORT_FORMAT = "BEDROCK_1_21_130";

    public ExportSubCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 执行导出命令
     *
     * @param sender 命令发送者
     * @param args   参数 [targetVersion?]
     * @return 是否成功
     */
    public boolean execute(CommandSender sender, String[] args) {
        // 检查权限
        if (!sender.hasPermission("chunker.export")) {
            MessageUtils.sendError(sender, "你没有权限执行此命令");
            return true;
        }

        // 获取世界
        World world;
        if (sender instanceof Player) {
            world = ((Player) sender).getWorld();
        } else {
            // 控制台使用主世界
            world = Bukkit.getWorlds().get(0);
            MessageUtils.sendInfo(sender, "控制台执行，使用主世界: " + world.getName());
        }

        String targetVersion = args.length > 0 ? args[0] : DEFAULT_EXPORT_FORMAT;

        // 保存世界
        MessageUtils.sendMessage(sender, "正在保存世界...");
        world.save();

        File worldDir = WorldUtils.getWorldDirectory(world);
        File outputDir = WorldUtils.createExportDirectory(world.getName());

        // 显示导出信息
        MessageUtils.sendMessage(sender, "开始导出世界...");
        MessageUtils.sendInfo(sender, "源: " + worldDir.getAbsolutePath());
        MessageUtils.sendInfo(sender, "目标: " + outputDir.getAbsolutePath());
        MessageUtils.sendInfo(sender, "目标版本: " + targetVersion);

        // 异步执行转换
        final String finalTargetVersion = VersionDetector.parseVersionFormat(targetVersion);

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            SpigotChunkerConverter converter = new SpigotChunkerConverter.Builder()
                    .inputDirectory(worldDir)
                    .outputDirectory(outputDir)
                    .targetFormat(finalTargetVersion)
                    .preserveUnknownEntities(true)
                    .preserveUnknownBlockEntities(true)
                    .build();

            ConversionResult result = converter.convert();

            if (!result.isSuccess()) {
                Bukkit.getScheduler().runTask(plugin, () ->
                        MessageUtils.sendError(sender, "导出失败: " + result.getErrorMessage()));
                return;
            }

            Bukkit.getScheduler().runTask(plugin, () -> {
                MessageUtils.sendMessage(sender, "转换中: " + result.getInputInfo() + " -> " + result.getOutputInfo());
            });

            // 启动进度监控
            new ConversionTask(plugin, result.getTask().get(), sender, success -> {
                if (success) {
                    MessageUtils.sendSuccess(sender, "导出目录: " + outputDir.getAbsolutePath());
                }
            }).startMonitoring();
        });

        return true;
    }

    /**
     * Tab 补全
     */
    public List<String> tabComplete(String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // 目标版本
            String prefix = args[0].toUpperCase();
            // 默认显示 Bedrock 版本
            for (String version : VersionDetector.getSupportedBedrockVersions()) {
                if (version.startsWith(prefix)) {
                    completions.add(version);
                }
            }
            // 也支持 Java 版本
            for (String version : VersionDetector.getSupportedJavaVersions()) {
                if (version.startsWith(prefix)) {
                    completions.add(version);
                }
            }
        }

        return completions;
    }
}
