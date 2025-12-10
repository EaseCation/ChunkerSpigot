package net.easecation.spigot.chunker.util;

import org.bukkit.command.CommandSender;

/**
 * 消息发送工具类
 */
public class MessageUtils {

    private static final String PREFIX = "§6[Chunker] §r";

    /**
     * 发送普通消息
     */
    public static void sendMessage(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + message);
    }

    /**
     * 发送成功消息
     */
    public static void sendSuccess(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + "§a" + message);
    }

    /**
     * 发送错误消息
     */
    public static void sendError(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + "§c" + message);
    }

    /**
     * 发送警告消息
     */
    public static void sendWarning(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + "§e" + message);
    }

    /**
     * 发送信息消息
     */
    public static void sendInfo(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + "§7" + message);
    }

    /**
     * 发送帮助信息
     */
    public static void sendHelp(CommandSender sender) {
        sender.sendMessage("§6=== Chunker 地图转换 ===");
        sender.sendMessage("§e/chunker import <世界名> <源路径> [目标版本]");
        sender.sendMessage("§7  - 从指定路径导入世界");
        sender.sendMessage("§e/chunker export [目标版本]");
        sender.sendMessage("§7  - 导出当前世界到指定格式");
        sender.sendMessage("§e/chunker versions");
        sender.sendMessage("§7  - 显示支持的版本列表");
        sender.sendMessage("");
        sender.sendMessage("§7默认导入版本: 当前服务器版本");
        sender.sendMessage("§7默认导出版本: BEDROCK_R21_50");
    }
}
