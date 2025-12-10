package net.easecation.spigot.chunker.core;

import com.hivemc.chunker.conversion.WorldConverter;
import com.hivemc.chunker.scheduling.task.TrackedTask;

import java.util.Optional;

/**
 * 转换结果封装类
 */
public class ConversionResult {

    private final boolean success;
    private final String errorMessage;
    private final TrackedTask<Void> task;
    private final WorldConverter converter;
    private final String inputInfo;
    private final String outputInfo;

    private ConversionResult(boolean success, String errorMessage, TrackedTask<Void> task,
                             WorldConverter converter, String inputInfo, String outputInfo) {
        this.success = success;
        this.errorMessage = errorMessage;
        this.task = task;
        this.converter = converter;
        this.inputInfo = inputInfo;
        this.outputInfo = outputInfo;
    }

    /**
     * 创建成功结果
     */
    public static ConversionResult success(TrackedTask<Void> task, WorldConverter converter,
                                           String inputInfo, String outputInfo) {
        return new ConversionResult(true, null, task, converter, inputInfo, outputInfo);
    }

    /**
     * 创建失败结果
     */
    public static ConversionResult failure(String errorMessage) {
        return new ConversionResult(false, errorMessage, null, null, null, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Optional<TrackedTask<Void>> getTask() {
        return Optional.ofNullable(task);
    }

    public Optional<WorldConverter> getConverter() {
        return Optional.ofNullable(converter);
    }

    public String getInputInfo() {
        return inputInfo;
    }

    public String getOutputInfo() {
        return outputInfo;
    }
}
