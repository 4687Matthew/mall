package com.mall.canal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 全局 Canal 异步线程池
 */
@Configuration
public class CanalThreadPoolConfig {

    /**
     * 核心线程数 = CPU 核心数，最大 Integer.MAX，空闲 60s 回收
     * 线程名统一前缀，方便排查
     */
    @Bean("canalExecutor")
    public ThreadPoolExecutor canalExecutor() {
        int core = Runtime.getRuntime().availableProcessors();
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                core,
                Integer.MAX_VALUE,
                60L, TimeUnit.SECONDS,
                new SynchronousQueue<>(),
                new CanalThreadFactory(),
                new ThreadPoolExecutor.CallerRunsPolicy()); // 拒绝策略：回退到调用线程执行，避免丢任务
        executor.allowCoreThreadTimeOut(true);
        return executor;
    }

    /**
     * 自定义线程工厂：统一命名、可配置守护线程
     */
    private static class CanalThreadFactory implements ThreadFactory {
        private static final String PREFIX = "canal-async-";
        private int counter = 0;

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, PREFIX + counter++);
            t.setDaemon(true);      // 根据运维规范决定是否守护
            return t;
        }
    }
}
