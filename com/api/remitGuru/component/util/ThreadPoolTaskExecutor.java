package com.api.remitGuru.component.util;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/*-
 * @author arfat.chaus
 * 
 *         Usage:
 * 
 *         ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor(); 
 *         
 *         OR Build the configuration :
 *         
 *         ThreadPoolTaskExecutor executor = ThreadPoolTaskExecutor 
 *         .builder() 
 *         .setCorePoolSize(1) 
 *         .setMaxPoolSize(3)
 *         .setKeepAliveSeconds(60) 
 *         .setQueueCapacity(20) 
 *         .build();
 * 
 *         executor.execute(new VeryLongTask()); 
 *         ... 
 *         class VeryLongTask implements Runnable {
 *
 * 				@Override 
 * 				public void run() { 
 * 					// Processing ... 
 * 				} 
 * 			}
 *
 */
public class ThreadPoolTaskExecutor implements Executor {

	private int corePoolSize = 1;
	private int maxPoolSize = Integer.MAX_VALUE;
	private int keepAliveSeconds = 60;
	private int queueCapacity = Integer.MAX_VALUE;

	private ThreadPoolExecutor threadPoolExecutor;

	public ThreadPoolTaskExecutor() {
	}

	public ThreadPoolTaskExecutor(int corePoolSize) {
		this.corePoolSize = corePoolSize;
	}

	public ThreadPoolTaskExecutor(int corePoolSize, int maxPoolSize, int keepAliveSeconds, int queueCapacity) {
		this.corePoolSize = corePoolSize;
		this.maxPoolSize = maxPoolSize;
		this.keepAliveSeconds = keepAliveSeconds;
		this.queueCapacity = queueCapacity;
	}

	@Override
	public void execute(Runnable task) {
		Executor executor = getThreadPoolExecutor();
		try {
			executor.execute(task);
		} catch (RejectedExecutionException e) {
			Logger.log("Executor [" + executor + "] did not accept task: " + task, "ThreadPoolTaskExecutor.java", "ThreadPoolTaskExecutor", e, Logger.CRITICAL);
			throw new RuntimeException("Executor [" + executor + "] did not accept task: " + task, e);
		}
	}

	public int getCorePoolSize() {
		return corePoolSize;
	}

	public int getMaxPoolSize() {
		return maxPoolSize;
	}

	public int getKeepAliveSeconds() {
		return keepAliveSeconds;
	}

	public int getQueueCapacity() {
		return queueCapacity;
	}

	private ThreadPoolExecutor getThreadPoolExecutor() {
		if (null == this.threadPoolExecutor) {
			BlockingQueue<Runnable> queue = createQueue(this.queueCapacity);
			this.threadPoolExecutor = new ThreadPoolExecutor(this.corePoolSize, this.maxPoolSize, this.keepAliveSeconds,
					TimeUnit.SECONDS, queue);
		}
		return threadPoolExecutor;
	}

	private BlockingQueue<Runnable> createQueue(int queueCapacity) {
		if (queueCapacity > 0) {
			return new LinkedBlockingQueue<>(queueCapacity);
		} else {
			return new SynchronousQueue<>();
		}
	}

	public void setCorePoolSize(int corePoolSize) {
		this.corePoolSize = corePoolSize;
	}

	public void setMaxPoolSize(int maxPoolSize) {
		this.maxPoolSize = maxPoolSize;
	}

	public void setKeepAliveSeconds(int keepAliveSeconds) {
		this.keepAliveSeconds = keepAliveSeconds;
	}

	public void setQueueCapacity(int queueCapacity) {
		this.queueCapacity = queueCapacity;
	}

	public static ThreadPoolTaskExecutorBuilder builder() {
		ThreadPoolTaskExecutorBuilder builder = new ThreadPoolTaskExecutorBuilder();
		return builder;
	}

	public static class ThreadPoolTaskExecutorBuilder {

		private ThreadPoolTaskExecutor executor;

		public ThreadPoolTaskExecutorBuilder() {
			this.executor = new ThreadPoolTaskExecutor(1, Integer.MAX_VALUE, 60, Integer.MAX_VALUE);
		}

		public ThreadPoolTaskExecutorBuilder setCorePoolSize(int corePoolSize) {
			this.executor.setCorePoolSize(corePoolSize);
			return this;
		}

		public ThreadPoolTaskExecutorBuilder setMaxPoolSize(int maxPoolSize) {
			this.executor.setMaxPoolSize(maxPoolSize);
			return this;
		}

		public ThreadPoolTaskExecutorBuilder setKeepAliveSeconds(int keepAliveSeconds) {
			this.executor.setKeepAliveSeconds(keepAliveSeconds);
			return this;
		}

		public ThreadPoolTaskExecutorBuilder setQueueCapacity(int queueCapacity) {
			this.executor.setQueueCapacity(queueCapacity);
			return this;
		}

		public ThreadPoolTaskExecutor build() {
			return this.executor;
		}
	}

}
