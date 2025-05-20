package com.fanap.restApi.restCall;

import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

// TODO: 20/05/2025 this class need to be revised
public class EvictionPolicy implements Runnable {
	private Logger logger = LogManager.getLogger(EvictionPolicy.class);
	private PoolingHttpClientConnectionManager connectionManager;
	private boolean shutdown = false;

	public EvictionPolicy(PoolingHttpClientConnectionManager connectionManager) {
		this.connectionManager = connectionManager;
	}

	@Override
	public void run() {

		while (!shutdown) {
			synchronized (this) {
				try {
					Thread.sleep(10000);
					logger.info("close expired connection");
					connectionManager.closeExpiredConnections();
					connectionManager.closeIdleConnections(30, TimeUnit.SECONDS);
				} catch (InterruptedException e) {
					logger.info("thread interruption failed ", e);
					Thread.currentThread().interrupt();
				}
			}
		}
	}

	public void setShutdown(boolean shutdown) {
		this.shutdown = shutdown;
		synchronized (this) {
			notifyAll();
		}
	}
}
