package net.easecation.spigot.chunker.core;

import com.hivemc.chunker.conversion.encoding.EncodingType;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 服务器版本检测和版本格式解析工具
 *
 * 支持的版本列表直接从 Chunker 读取
 */
public class VersionDetector {

    /**
     * 获取当前服务器的 Java 版本格式字符串
     *
     * @return 如 "JAVA_1_20_4", "JAVA_1_21"
     */
    public static String getCurrentJavaFormat() {
        String version = Bukkit.getBukkitVersion();  // 如 "1.20.4-R0.1-SNAPSHOT"
        String[] parts = version.split("-")[0].split("\\.");

        int major = Integer.parseInt(parts[0]);
        int minor = Integer.parseInt(parts[1]);
        int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;

        // 构建格式字符串
        if (patch == 0) {
            return String.format("JAVA_%d_%d", major, minor);
        } else {
            return String.format("JAVA_%d_%d_%d", major, minor, patch);
        }
    }

    /**
     * 解析用户指定的版本格式
     * 支持格式: JAVA_1_20, BEDROCK_1_20_50, BEDROCK_R20_50
     *
     * @param input 用户输入
     * @return 标准化的版本格式字符串
     */
    public static String parseVersionFormat(String input) {
        if (input == null || input.isEmpty()) {
            return getCurrentJavaFormat();
        }
        return input.toUpperCase().replace(".", "_");
    }

    /**
     * 获取支持的 Java 版本列表，直接取自 Chunker 的 {@link EncodingType#JAVA}，随 Chunker 升级自动更新。
     */
    public static List<String> getSupportedJavaVersions() {
        return formatIds(EncodingType.JAVA, false);
    }

    /**
     * 获取支持的 Bedrock 版本列表，直接取自 Chunker 的 {@link EncodingType#BEDROCK}，随 Chunker 升级自动更新。
     */
    public static List<String> getSupportedBedrockVersions() {
        return formatIds(EncodingType.BEDROCK, true);
    }

    /**
     * 获取所有支持的版本
     */
    public static List<String> getAllSupportedVersions() {
        List<String> versions = new ArrayList<>();
        versions.addAll(getSupportedJavaVersions());
        versions.addAll(getSupportedBedrockVersions());
        return versions;
    }

    /**
     * 获取最新的 Java 版本
     */
    public static String getLatestJavaVersion() {
        List<String> versions = getSupportedJavaVersions();
        return versions.get(versions.size() - 1);
    }

    /**
     * 获取最新的 Bedrock 版本
     */
    public static String getLatestBedrockVersion() {
        List<String> versions = getSupportedBedrockVersions();
        return versions.get(versions.size() - 1);
    }

    /**
     * 转成 {@code Messenger.findWriter} 接受的 ID，例如 JAVA_1_21、JAVA_1_21_11、BEDROCK_1_21_130。
     * Java 省略为 0 的补丁号，Bedrock 保留，与之前手写列表的写法一致。
     */
    private static List<String> formatIds(EncodingType type, boolean keepZeroPatch) {
        String prefix = type.getName().toUpperCase(Locale.ROOT);
        return type.getSupportedVersions().stream()
                .sorted()
                .map(version -> prefix + "_" + version.getMajor() + "_" + version.getMinor()
                        + (keepZeroPatch || version.getPatch() != 0 ? "_" + version.getPatch() : ""))
                .distinct()
                .collect(Collectors.toList());
    }
}
