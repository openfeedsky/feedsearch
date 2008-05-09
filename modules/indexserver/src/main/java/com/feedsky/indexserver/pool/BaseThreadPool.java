package com.feedsky.indexserver.pool;

import EDU.oswego.cs.dl.util.concurrent.PooledExecutor;
import org.apache.log4j.Logger;

public class BaseThreadPool {
	private static Logger logger = Logger.getLogger(BaseThreadPool.class);
	protected static PooledExecutor pool = null;
	protected int keepAliveTime;
	protected int maxPoolSize;
	protected int miniPoolSize;
	protected int createThreadNum;
	
	public BaseThreadPool(int minSize, int maxSize) {
		keepAliveTime = -1;
		maxPoolSize = 10;
		miniPoolSize = 1;
		createThreadNum = 10;
		if (minSize > 0 && minSize <= maxSize)
			miniPoolSize = minSize;
		if (maxSize > 0 && maxSize >= minSize)
			maxPoolSize = maxSize;
		initPoolExecutor();
	}
	
	
	private void initPoolExecutor() {
		pool = new PooledExecutor(maxPoolSize);
		pool.waitWhenBlocked();
		pool.setMinimumPoolSize(miniPoolSize);
		pool.setKeepAliveTime(-1L);
		pool.createThreads(miniPoolSize);
	}

	public void executor(Runnable command) {
		try {
			pool.execute(command);
		} catch (InterruptedException e) {
			logger.info(e);
		} catch (Throwable e) {
			logger.error(e);
		}
	}

	public void shutdownAfterProcessingCurrentlyQueuedTasks() {
		pool.shutdownAfterProcessingCurrentlyQueuedTasks();
	}

	public void shutdownNow() {
		pool.shutdownNow();
	}
	
	public void setKeepAliveTime(int keepAliveTime) {
		this.keepAliveTime = keepAliveTime;
	}
}
