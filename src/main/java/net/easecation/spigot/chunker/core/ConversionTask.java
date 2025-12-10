package net.easecation.spigot.chunker.core;

import com.hivemc.chunker.scheduling.TaskMonitorThread;
import com.hivemc.chunker.scheduling.task.TrackedTask;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.function.Consumer;

/**
 * 异步转换任务管理器
 */
public class ConversionTask {

    private final Plugin plugin;
    private final TrackedTask<Void> task;
    private final CommandSender sender;
    private final Consumer<Boolean> completionCallback;
    private volatile long lastProgressReport = 0;

    /**
     * 创建转换任务
     *
     * @param plugin             插件实例
     * @param task               Chunker 转换任务
     * @param sender             命令发送者
     * @param completionCallback 完成回调，参数为是否成功
     */
    public ConversionTask(Plugin plugin, TrackedTask<Void> task, CommandSender sender,
                          Consumer<Boolean> completionCallback) {
        this.plugin = plugin;
        this.task = task;
        this.sender = sender;
        this.completionCallback = completionCallback;
    }

    /**
     * 创建转换任务（无完成回调）
     */
    public ConversionTask(Plugin plugin, TrackedTask<Void> task, CommandSender sender) {
        this(plugin, task, sender, null);
    }

    /**
     * 开始监控转换任务
     */
    public void startMonitoring() {
        TaskMonitorThread monitor = new TaskMonitorThread(
                task,
                this::onProgress,
                this::onComplete
        );
        monitor.start();
    }

    /**
     * 进度回调
     */
    private void onProgress(double progress) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastProgressReport > 500) {
            lastProgressReport = currentTime;
            // 切换到主线程发送消息
            new BukkitRunnable() {
                @Override
                public void run() {
                    sender.sendMessage(String.format("§e转换进度: §f%.2f%%", progress * 100.0));
                }
            }.runTask(plugin);
        }
    }

    /**
     * 完成回调
     */
    private void onComplete(java.util.Optional<Throwable> exception) {
        // 切换到主线程发送消息
        new BukkitRunnable() {
            @Override
            public void run() {
                if (exception.isPresent()) {
                    sender.sendMessage("§c转换失败: " + exception.get().getMessage());
                    exception.get().printStackTrace();
                    if (completionCallback != null) {
                        completionCallback.accept(false);
                    }
                } else {
                    sender.sendMessage("§a转换完成!");
                    if (completionCallback != null) {
                        completionCallback.accept(true);
                    }
                }
            }
        }.runTask(plugin);
    }
}
