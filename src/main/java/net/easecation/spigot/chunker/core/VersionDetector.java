package net.easecation.spigot.chunker.core;

import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务器版本检测和版本格式解析工具
 *
 * 基于 Chunker 1.14.0 支持的版本列表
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
     * 获取支持的 Java 版本列表
     * 基于 Chunker 1.14.0 的 JavaDataVersion
     */
    public static List<String> getSupportedJavaVersions() {
        List<String> versions = new ArrayList<>();

        // 1.8
        versions.add("JAVA_1_8_8");

        // 1.9
        versions.add("JAVA_1_9");
        versions.add("JAVA_1_9_1");
        versions.add("JAVA_1_9_2");
        versions.add("JAVA_1_9_3");
        versions.add("JAVA_1_9_4");

        // 1.10
        versions.add("JAVA_1_10");
        versions.add("JAVA_1_10_1");
        versions.add("JAVA_1_10_2");

        // 1.11
        versions.add("JAVA_1_11");
        versions.add("JAVA_1_11_1");
        versions.add("JAVA_1_11_2");

        // 1.12
        versions.add("JAVA_1_12");
        versions.add("JAVA_1_12_1");
        versions.add("JAVA_1_12_2");

        // 1.13
        versions.add("JAVA_1_13");
        versions.add("JAVA_1_13_1");
        versions.add("JAVA_1_13_2");

        // 1.14
        versions.add("JAVA_1_14");
        versions.add("JAVA_1_14_1");
        versions.add("JAVA_1_14_2");
        versions.add("JAVA_1_14_3");
        versions.add("JAVA_1_14_4");

        // 1.15
        versions.add("JAVA_1_15");
        versions.add("JAVA_1_15_1");
        versions.add("JAVA_1_15_2");

        // 1.16
        versions.add("JAVA_1_16");
        versions.add("JAVA_1_16_1");
        versions.add("JAVA_1_16_2");
        versions.add("JAVA_1_16_3");
        versions.add("JAVA_1_16_4");
        versions.add("JAVA_1_16_5");

        // 1.17
        versions.add("JAVA_1_17");
        versions.add("JAVA_1_17_1");

        // 1.18
        versions.add("JAVA_1_18");
        versions.add("JAVA_1_18_1");
        versions.add("JAVA_1_18_2");

        // 1.19
        versions.add("JAVA_1_19");
        versions.add("JAVA_1_19_1");
        versions.add("JAVA_1_19_2");
        versions.add("JAVA_1_19_3");
        versions.add("JAVA_1_19_4");

        // 1.20
        versions.add("JAVA_1_20");
        versions.add("JAVA_1_20_1");
        versions.add("JAVA_1_20_2");
        versions.add("JAVA_1_20_3");
        versions.add("JAVA_1_20_4");
        versions.add("JAVA_1_20_5");
        versions.add("JAVA_1_20_6");

        // 1.21
        versions.add("JAVA_1_21");
        versions.add("JAVA_1_21_1");
        versions.add("JAVA_1_21_2");
        versions.add("JAVA_1_21_3");
        versions.add("JAVA_1_21_4");
        versions.add("JAVA_1_21_5");
        versions.add("JAVA_1_21_6");
        versions.add("JAVA_1_21_7");
        versions.add("JAVA_1_21_8");
        versions.add("JAVA_1_21_9");
        versions.add("JAVA_1_21_10");
        versions.add("JAVA_1_21_11");

        return versions;
    }

    /**
     * 获取支持的 Bedrock 版本列表
     * 基于 Chunker 1.14.0 的 BedrockDataVersion
     */
    public static List<String> getSupportedBedrockVersions() {
        List<String> versions = new ArrayList<>();

        // 1.12
        versions.add("BEDROCK_1_12_0");

        // 1.13
        versions.add("BEDROCK_1_13_0");

        // 1.14
        versions.add("BEDROCK_1_14_0");
        versions.add("BEDROCK_1_14_20");
        versions.add("BEDROCK_1_14_30");
        versions.add("BEDROCK_1_14_60");

        // 1.16
        versions.add("BEDROCK_1_16_0");
        versions.add("BEDROCK_1_16_20");
        versions.add("BEDROCK_1_16_40");
        versions.add("BEDROCK_1_16_100");
        versions.add("BEDROCK_1_16_200");
        versions.add("BEDROCK_1_16_210");
        versions.add("BEDROCK_1_16_220");

        // 1.17
        versions.add("BEDROCK_1_17_0");
        versions.add("BEDROCK_1_17_10");
        versions.add("BEDROCK_1_17_30");
        versions.add("BEDROCK_1_17_40");

        // 1.18
        versions.add("BEDROCK_1_18_0");
        versions.add("BEDROCK_1_18_10");
        versions.add("BEDROCK_1_18_30");

        // 1.19
        versions.add("BEDROCK_1_19_0");
        versions.add("BEDROCK_1_19_10");
        versions.add("BEDROCK_1_19_20");
        versions.add("BEDROCK_1_19_30");
        versions.add("BEDROCK_1_19_40");
        versions.add("BEDROCK_1_19_50");
        versions.add("BEDROCK_1_19_60");
        versions.add("BEDROCK_1_19_70");
        versions.add("BEDROCK_1_19_80");

        // 1.20
        versions.add("BEDROCK_1_20_0");
        versions.add("BEDROCK_1_20_10");
        versions.add("BEDROCK_1_20_30");
        versions.add("BEDROCK_1_20_40");
        versions.add("BEDROCK_1_20_50");
        versions.add("BEDROCK_1_20_60");
        versions.add("BEDROCK_1_20_70");
        versions.add("BEDROCK_1_20_80");

        // 1.21
        versions.add("BEDROCK_1_21_0");
        versions.add("BEDROCK_1_21_20");
        versions.add("BEDROCK_1_21_30");
        versions.add("BEDROCK_1_21_40");
        versions.add("BEDROCK_1_21_50");
        versions.add("BEDROCK_1_21_60");
        versions.add("BEDROCK_1_21_70");
        versions.add("BEDROCK_1_21_80");
        versions.add("BEDROCK_1_21_90");
        versions.add("BEDROCK_1_21_93");
        versions.add("BEDROCK_1_21_100");
        versions.add("BEDROCK_1_21_110");
        versions.add("BEDROCK_1_21_120");
        versions.add("BEDROCK_1_21_130");

        return versions;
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
        return "JAVA_1_21_11";
    }

    /**
     * 获取最新的 Bedrock 版本
     */
    public static String getLatestBedrockVersion() {
        return "BEDROCK_1_21_130";
    }
}
