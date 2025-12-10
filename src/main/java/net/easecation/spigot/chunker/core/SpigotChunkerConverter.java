package net.easecation.spigot.chunker.core;

import com.hivemc.chunker.cli.messenger.Messenger;
import com.hivemc.chunker.conversion.WorldConverter;
import com.hivemc.chunker.conversion.encoding.EncodingType;
import com.hivemc.chunker.scheduling.task.TrackedTask;

import java.io.File;
import java.util.UUID;

/**
 * Spigot 版 Chunker 转换器封装
 */
public class SpigotChunkerConverter {

    private final boolean keepOriginalNBT;
    private final boolean preserveUnknownEntities;
    private final boolean preserveUnknownBlockEntities;
    private final File inputDirectory;
    private final File outputDirectory;
    private final String targetFormat;

    private SpigotChunkerConverter(Builder builder) {
        this.keepOriginalNBT = builder.keepOriginalNBT;
        this.preserveUnknownEntities = builder.preserveUnknownEntities;
        this.preserveUnknownBlockEntities = builder.preserveUnknownBlockEntities;
        this.inputDirectory = builder.inputDirectory;
        this.outputDirectory = builder.outputDirectory;
        this.targetFormat = builder.targetFormat;
    }

    /**
     * 执行转换
     *
     * @return 转换结果
     */
    public ConversionResult convert() {
        // 创建 WorldConverter
        WorldConverter worldConverter = new WorldConverter(UUID.randomUUID());
        worldConverter.setAllowNBTCopying(keepOriginalNBT);
        worldConverter.setPreserveUnknownEntities(preserveUnknownEntities);
        worldConverter.setPreserveUnknownBlockEntities(preserveUnknownBlockEntities);

        // 查找输入格式读取器
        var readerOpt = EncodingType.findReader(inputDirectory, worldConverter);
        if (readerOpt.isEmpty()) {
            return ConversionResult.failure("无法识别输入世界格式，请确保输入目录包含有效的 Minecraft 世界数据");
        }
        var reader = readerOpt.get();

        // 查找输出格式写入器
        var writerOpt = Messenger.findWriter(targetFormat, worldConverter, outputDirectory);
        if (writerOpt.isEmpty()) {
            return ConversionResult.failure("无法找到输出格式: " + targetFormat + "，请使用 /chunker versions 查看支持的版本");
        }
        var writer = writerOpt.get();

        // 构建版本信息
        String inputInfo = reader.getEncodingType().getName() + " " + reader.getVersion();
        String outputInfo = writer.getEncodingType().getName() + " " + writer.getVersion();

        // 执行转换
        TrackedTask<Void> task = worldConverter.convert(reader, writer);

        return ConversionResult.success(task, worldConverter, inputInfo, outputInfo);
    }

    /**
     * Builder 模式构建器
     */
    public static class Builder {
        private boolean keepOriginalNBT = false;
        private boolean preserveUnknownEntities = true;
        private boolean preserveUnknownBlockEntities = true;
        private File inputDirectory;
        private File outputDirectory;
        private String targetFormat;

        public Builder inputDirectory(File dir) {
            this.inputDirectory = dir;
            return this;
        }

        public Builder outputDirectory(File dir) {
            this.outputDirectory = dir;
            return this;
        }

        public Builder targetFormat(String format) {
            this.targetFormat = format;
            return this;
        }

        public Builder keepOriginalNBT(boolean keep) {
            this.keepOriginalNBT = keep;
            return this;
        }

        public Builder preserveUnknownEntities(boolean preserve) {
            this.preserveUnknownEntities = preserve;
            return this;
        }

        public Builder preserveUnknownBlockEntities(boolean preserve) {
            this.preserveUnknownBlockEntities = preserve;
            return this;
        }

        public SpigotChunkerConverter build() {
            if (inputDirectory == null) {
                throw new IllegalArgumentException("inputDirectory is required");
            }
            if (outputDirectory == null) {
                throw new IllegalArgumentException("outputDirectory is required");
            }
            if (targetFormat == null || targetFormat.isEmpty()) {
                throw new IllegalArgumentException("targetFormat is required");
            }
            return new SpigotChunkerConverter(this);
        }
    }
}
