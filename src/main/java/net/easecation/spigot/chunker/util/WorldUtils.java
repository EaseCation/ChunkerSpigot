package net.easecation.spigot.chunker.util;

import org.bukkit.Bukkit;
import org.bukkit.World;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 世界路径工具类
 */
public class WorldUtils {

    /**
     * 获取世界的存档目录
     * Spigot/Multiverse 使用标准目录结构
     *
     * @param world 世界对象
     * @return 世界存档目录
     */
    public static File getWorldDirectory(World world) {
        return world.getWorldFolder();
    }

    /**
     * 获取服务器的世界容器目录
     *
     * @return 世界容器目录
     */
    public static File getWorldContainer() {
        return Bukkit.getWorldContainer();
    }

    /**
     * 检查世界目录是否存在
     *
     * @param worldName 世界名称
     * @return 是否存在
     */
    public static boolean worldExists(String worldName) {
        File worldDir = new File(getWorldContainer(), worldName);
        return worldDir.exists() && worldDir.isDirectory() &&
                new File(worldDir, "level.dat").exists();
    }

    /**
     * 检查世界是否已加载
     *
     * @param worldName 世界名称
     * @return 是否已加载
     */
    public static boolean isWorldLoaded(String worldName) {
        return Bukkit.getWorld(worldName) != null;
    }

    /**
     * 为导入创建新世界目录
     *
     * @param worldName 世界名称
     * @return 世界目录
     */
    public static File createImportDirectory(String worldName) {
        return new File(getWorldContainer(), worldName);
    }

    /**
     * 创建导出目录（带时间戳）
     *
     * @param worldName 世界名称
     * @return 导出目录
     */
    public static File createExportDirectory(String worldName) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss").format(new Date());
        String subPath = worldName + "-" + timestamp;
        File exportDir = new File("chunker_export", subPath);
        exportDir.mkdirs();
        return exportDir;
    }

    /**
     * 检查输入目录是否为有效的 Minecraft 世界
     *
     * @param directory 目录
     * @return 是否有效
     */
    public static boolean isValidWorldDirectory(File directory) {
        if (!directory.exists() || !directory.isDirectory()) {
            return false;
        }
        // 检查是否有 level.dat（Java 版）或 level.dat_old 或 db 目录（基岩版）
        return new File(directory, "level.dat").exists() ||
                new File(directory, "level.dat_old").exists() ||
                new File(directory, "db").isDirectory();
    }
}
