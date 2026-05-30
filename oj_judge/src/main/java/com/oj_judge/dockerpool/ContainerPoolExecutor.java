package com.oj_judge.dockerpool;

import com.oj_judge.common.exception.SystemException;
import com.oj_judge.dockerpool.DockerContainer;
import com.oj_judge.dockerpool.DockerContainerFactory;
import lombok.Getter;

import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 容器池执行器
 * @param <T>
 */
public class ContainerPoolExecutor<T extends DockerContainer> {

    // 最大容器数量
    private final int maximumPoolSize;

    // 空闲容器保持时间
    private final long keepStartTime;

    // 容器工厂
    private final DockerContainerFactory<T> dockerContainerFactory;

    // 空闲容器队列
    private final LinkedBlockingQueue<T> containerQueue = new LinkedBlockingQueue<>();

    // 所有容器
    @Getter
    private final Set<T> allContainers = ConcurrentHashMap.newKeySet();

//    private final AtomicInteger containerCount;

    public ContainerPoolExecutor(int maximumPoolSize,
                                 long keepStartTime,
                                 TimeUnit unit,
                                 DockerContainerFactory<T> dockerContainerFactory) {
        this.maximumPoolSize = maximumPoolSize;
        this.keepStartTime = unit.toMillis(keepStartTime);
        this.dockerContainerFactory = dockerContainerFactory;
//        this.containerCount = new AtomicInteger(0);

        // 启动定时任务停止空闲容器
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::cleanIdleContainers,
                1, 1, TimeUnit.SECONDS);
    }

    /**
     * 获取一个容器
     * @return
     */
    public T acquireContainer(){
        T container = containerQueue.poll();
        // 如果没有可用的容器，尝试创建新的容器
        if (container == null) {
            if (allContainers.size() < maximumPoolSize) {
                // 创建新的容器
                container = dockerContainerFactory.createDockerContainer();
//                containerCount.incrementAndGet();
                allContainers.add(container);
            } else {
                // 等待直到有可用的容器
                try {
                    container = containerQueue.take();
                } catch (InterruptedException e) {
                    throw new SystemException("没有获取到容器");
                }
            }
        }
        if(container == null){
            throw new SystemException("没有可用的容器");
        }
        if(!container.isRunning()){
            container.start();
        }
        container.setLastUsedTime(System.currentTimeMillis());
        return container;
    }

    /**
     * 释放一个容器
     * @param container
     */
    public void releaseContainer(T container) {
        if (container != null) {
            containerQueue.offer(container);
        }
    }

    /**
     * 定时清理空闲容器
     */
    private void cleanIdleContainers(){
        long currentTime = System.currentTimeMillis();
        containerQueue.forEach(container -> {
            if (currentTime - container.getLastUsedTime() > keepStartTime) {
                container.stop();
            }
        });
    }

}
