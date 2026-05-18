package com.scriptrunner.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;

public class ThreadPoolUtils {

    private static final Logger logger = LoggerFactory.getLogger(ThreadPoolUtils.class);

    private static volatile ThreadPoolUtils instance;
    private ThreadPoolExecutor executor;
    private int corePoolSize = 5;
    private int maximumPoolSize = 10;
    private long keepAliveTime = 60L;
    private TimeUnit timeUnit = TimeUnit.SECONDS;
    private int queueCapacity = 100;

    private ThreadPoolUtils() {
        initExecutor();
    }

    public static ThreadPoolUtils getInstance() {
        if (instance == null) {
            synchronized (ThreadPoolUtils.class) {
                if (instance == null) {
                    instance = new ThreadPoolUtils();
                }
            }
        }
        return instance;
    }

    private void initExecutor() {
        LinkedBlockingQueue<Runnable> workQueue = new LinkedBlockingQueue<>(queueCapacity);
        executor = new ThreadPoolExecutor(
                corePoolSize,
                maximumPoolSize,
                keepAliveTime,
                timeUnit,
                workQueue,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        logger.info("线程池初始化完成: corePoolSize={}, maximumPoolSize={}, queueCapacity={}",
                    corePoolSize, maximumPoolSize, queueCapacity);
    }

    public void execute(Runnable task) {
        if (task == null) {
            throw new IllegalArgumentException("任务不能为空");
        }
        executor.execute(task);
        logger.debug("任务已提交到线程池");
    }

    public <T> Future<T> submit(Callable<T> task) {
        if (task == null) {
            throw new IllegalArgumentException("任务不能为空");
        }
        Future<T> future = executor.submit(task);
        logger.debug("任务已提交到线程池");
        return future;
    }

    public <T> Future<T> submit(Runnable task, T result) {
        if (task == null) {
            throw new IllegalArgumentException("任务不能为空");
        }
        Future<T> future = executor.submit(task, result);
        logger.debug("任务已提交到线程池");
        return future;
    }

    public Future<?> submit(Runnable task) {
        if (task == null) {
            throw new IllegalArgumentException("任务不能为空");
        }
        Future<?> future = executor.submit(task);
        logger.debug("任务已提交到线程池");
        return future;
    }

    public void shutdown() {
        logger.info("关闭线程池...");
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                logger.warn("线程池未能在规定时间内关闭，强制关闭");
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            logger.warn("线程池关闭被中断");
        }
        logger.info("线程池已关闭");
    }

    public boolean isShutdown() {
        return executor.isShutdown();
    }

    public boolean isTerminated() {
        return executor.isTerminated();
    }

    public int getActiveCount() {
        return executor.getActiveCount();
    }

    public int getPoolSize() {
        return executor.getPoolSize();
    }

    public long getCompletedTaskCount() {
        return executor.getCompletedTaskCount();
    }

    public long getTaskCount() {
        return executor.getTaskCount();
    }

    public void setCorePoolSize(int corePoolSize) {
        if (corePoolSize > 0 && corePoolSize < maximumPoolSize) {
            this.corePoolSize = corePoolSize;
            executor.setCorePoolSize(corePoolSize);
            logger.info("线程池核心大小已设置为: {}", corePoolSize);
        }
    }

    public void setMaximumPoolSize(int maximumPoolSize) {
        if (maximumPoolSize > 0 && maximumPoolSize > corePoolSize) {
            this.maximumPoolSize = maximumPoolSize;
            executor.setMaximumPoolSize(maximumPoolSize);
            logger.info("线程池最大大小已设置为: {}", maximumPoolSize);
        }
    }

}