package com.stickynotes.service;

import javax.swing.SwingUtilities;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 管理桌面端正文自动同步轮询。
 * 该服务在后台线程请求远程接口，请求完成后再切回 Swing 线程更新 UI。
 */
public class NoteSyncService {
    private final RemoteNoteService remoteNoteService;
    private final AtomicBoolean syncRunning = new AtomicBoolean(false);
    private ScheduledExecutorService scheduler;

    public NoteSyncService(RemoteNoteService remoteNoteService) {
        this.remoteNoteService = remoteNoteService;
    }

    /**
     * 启动远程正文轮询。
     *
     * @param intervalMs 轮询间隔，单位毫秒
     * @param shouldSkip 返回 true 时跳过本轮同步，例如用户正在输入时
     * @param onRemoteContentChanged 读取到远程内容后如何应用到界面
     */
    public void startPolling(int intervalMs, Supplier<Boolean> shouldSkip, Consumer<String> onRemoteContentChanged) {
        stopPolling();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "note-sync-poller");
            thread.setDaemon(true);
            return thread;
        });

        scheduler.scheduleAtFixedRate(() -> pollRemote(shouldSkip, onRemoteContentChanged), intervalMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    /**
     * 停止后台轮询任务。
     */
    public void stopPolling() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    /**
     * 执行一次远程轮询。
     *
     * @param shouldSkip 是否跳过当前轮询
     * @param onRemoteContentChanged 远程正文回调
     */
    private void pollRemote(Supplier<Boolean> shouldSkip, Consumer<String> onRemoteContentChanged) {
        if (shouldSkip.get() || !syncRunning.compareAndSet(false, true)) {
            return;
        }

        try {
            String remoteContent = remoteNoteService.fetchContent();
            SwingUtilities.invokeLater(() -> onRemoteContentChanged.accept(remoteContent));
        } catch (Exception e) {
            System.err.println("自动刷新远程便签失败: " + e.getMessage());
        } finally {
            syncRunning.set(false);
        }
    }
}
