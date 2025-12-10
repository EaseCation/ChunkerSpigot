package net.easecation.spigot.chunker.command;

import net.easecation.spigot.chunker.core.VersionDetector;
import net.easecation.spigot.chunker.util.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Chunker 命令入口
 */
public class ChunkerCommand implements CommandExecutor, TabCompleter {

    private final Plugin plugin;
    private final ImportSubCommand importCommand;
    private final ExportSubCommand exportCommand;

    public ChunkerCommand(Plugin plugin) {
        this.plugin = plugin;
        this.importCommand = new ImportSubCommand(plugin);
        this.exportCommand = new ExportSubCommand(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // 检查基本权限
        if (!sender.hasPermission("chunker.use")) {
            MessageUtils.sendError(sender, "你没有权限使用此命令");
            return true;
        }

        if (args.length == 0) {
            MessageUtils.sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "import":
                return importCommand.execute(sender, Arrays.copyOfRange(args, 1, args.length));
            case "export":
                return exportCommand.execute(sender, Arrays.copyOfRange(args, 1, args.length));
            case "versions":
                return showVersions(sender);
            case "help":
            default:
                MessageUtils.sendHelp(sender);
                return true;
        }
    }

    /**
     * 显示支持的版本列表
     */
    private boolean showVersions(CommandSender sender) {
        sender.sendMessage("§6=== 支持的版本 ===");
        sender.sendMessage("");

        sender.sendMessage("§e当前服务器版本: §f" + VersionDetector.getCurrentJavaFormat());
        sender.sendMessage("");

        sender.sendMessage("§a--- Java 版本 ---");
        List<String> javaVersions = VersionDetector.getSupportedJavaVersions();
        StringBuilder javaBuilder = new StringBuilder("§7");
        for (int i = 0; i < javaVersions.size(); i++) {
            javaBuilder.append(javaVersions.get(i));
            if (i < javaVersions.size() - 1) {
                javaBuilder.append(", ");
            }
            if ((i + 1) % 5 == 0 && i < javaVersions.size() - 1) {
                sender.sendMessage(javaBuilder.toString());
                javaBuilder = new StringBuilder("§7");
            }
        }
        if (javaBuilder.length() > 2) {
            sender.sendMessage(javaBuilder.toString());
        }

        sender.sendMessage("");
        sender.sendMessage("§b--- Bedrock 版本 ---");
        List<String> bedrockVersions = VersionDetector.getSupportedBedrockVersions();
        StringBuilder bedrockBuilder = new StringBuilder("§7");
        for (int i = 0; i < bedrockVersions.size(); i++) {
            bedrockBuilder.append(bedrockVersions.get(i));
            if (i < bedrockVersions.size() - 1) {
                bedrockBuilder.append(", ");
            }
        }
        sender.sendMessage(bedrockBuilder.toString());

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // 子命令补全
            String prefix = args[0].toLowerCase();
            for (String subCommand : Arrays.asList("import", "export", "versions", "help")) {
                if (subCommand.startsWith(prefix)) {
                    completions.add(subCommand);
                }
            }
        } else if (args.length > 1) {
            // 子命令参数补全
            switch (args[0].toLowerCase()) {
                case "import":
                    completions.addAll(importCommand.tabComplete(Arrays.copyOfRange(args, 1, args.length)));
                    break;
                case "export":
                    completions.addAll(exportCommand.tabComplete(Arrays.copyOfRange(args, 1, args.length)));
                    break;
            }
        }

        return completions;
    }
}
