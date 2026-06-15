package io.github.amirHFF.restCall;

import java.util.concurrent.TimeUnit;
import org.apache.http.HttpHost;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.conn.routing.HttpRoute;
import org.apache.http.impl.DefaultConnectionReuseStrategy;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;

public class lowThroughputRestApi implements RestApiBuilder {


	private int connectionTimeToLiveInSecond = 180;
	private int maxTotalConnection = 5;
	private int maxConnectionPerRoute = 5;
	//هر اتصال بعد از پاسخ سرور، تا چند میلی‌ثانیه در حالت idle (بدون استفاده) باز بمونه و در pool نگه داشته بشه.
	private int keepAlive = 50 * 1000;
	private int evictIdleConnectionsTime = 30 * 1000;

	//	Determines how often idle connections in the pool should be validated before being reused
	private int validateAfterInactivityTime = 5 * 1000;

	//	The timeout for establishing a TCP connection to the server.
	private int connectionTimeout = 30 * 1000;

	//	The timeout between when a connection is established and when the client receives the first response byte.
	private int readTimeOut = 5 * 1000;

	//	The timeout for waiting for data between packets during continuous data transfer
	private int socketTimeout = 5 * 1000;
	//waiting time for receiving connection from pool
	private int connectionRequestTimeOut = 2 * 1000;
	private RestApi restApi = new RestApiImplementor();

	public lowThroughputRestApi() {
	}

	public lowThroughputRestApi(int connectionPoolSize , int connectionTimeout , int SocketTimeout ,int readTimeOut) {
		this.maxTotalConnection = connectionPoolSize;
		this.maxConnectionPerRoute = connectionPoolSize;
		this.connectionTimeout = connectionTimeout;
		this.socketTimeout = SocketTimeout;
		this.readTimeOut = readTimeOut;

	}

	public lowThroughputRestApi(int connectionPoolSize , int connectionTimeout , int SocketTimeout  , int connectionRequestTimeOut ,int readTimeOut) {
		this.maxTotalConnection = connectionPoolSize;
		this.maxConnectionPerRoute = connectionPoolSize;
		this.connectionTimeout = connectionTimeout;
		this.socketTimeout = SocketTimeout;
		this.connectionRequestTimeOut = connectionRequestTimeOut;
		this.readTimeOut = readTimeOut;
	}

	@Override
	public RestClientSeed build(HttpHost httpHost) {
		PoolingHttpClientConnectionManager pooling = new PoolingHttpClientConnectionManager(connectionTimeToLiveInSecond, TimeUnit.SECONDS);
		pooling.setMaxTotal(maxTotalConnection);
		pooling.setValidateAfterInactivity(validateAfterInactivityTime);
		pooling.closeExpiredConnections();
		pooling.closeIdleConnections(evictIdleConnectionsTime, TimeUnit.SECONDS);
		pooling.setMaxPerRoute(new HttpRoute(httpHost), maxConnectionPerRoute);
		restApi.setPool(pooling);

		HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
		factory.setReadTimeout(readTimeOut);
		restApi.setFactory(factory);

		restApi.setRequestConfig(RequestConfig.custom()
				.setConnectionRequestTimeout(connectionRequestTimeOut)
				.setConnectTimeout(connectionTimeout)
				.setSocketTimeout(socketTimeout).build());

		restApi.setKeepAlive(keepAlive);
		restApi.setConnectionReuse(DefaultConnectionReuseStrategy.INSTANCE);

		restApi.buildHttpClient();
		RestClientSeed restClientSeed = new RestClientSeed(restApi.buildRestTemplate() , httpHost);
		return restClientSeed;
	}

	public int getConnectionTimeToLiveInSecond() {
		return connectionTimeToLiveInSecond;
	}

	public void setConnectionTimeToLiveInSecond(int connectionTimeToLiveInSecond) {
		this.connectionTimeToLiveInSecond = connectionTimeToLiveInSecond;
	}

	public int getMaxTotalConnection() {
		return maxTotalConnection;
	}

	public void setMaxTotalConnection(int maxTotalConnection) {
		this.maxTotalConnection = maxTotalConnection;
	}

	public int getMaxConnectionPerRoute() {
		return maxConnectionPerRoute;
	}

	public void setMaxConnectionPerRoute(int maxConnectionPerRoute) {
		this.maxConnectionPerRoute = maxConnectionPerRoute;
	}

	public int getKeepAlive() {
		return keepAlive;
	}

	public void setKeepAlive(int keepAlive) {
		this.keepAlive = keepAlive;
	}

	public int getEvictIdleConnectionsTime() {
		return evictIdleConnectionsTime;
	}

	public void setEvictIdleConnectionsTime(int evictIdleConnectionsTime) {
		this.evictIdleConnectionsTime = evictIdleConnectionsTime;
	}

	public int getValidateAfterInactivityTime() {
		return validateAfterInactivityTime;
	}

	public void setValidateAfterInactivityTime(int validateAfterInactivityTime) {
		this.validateAfterInactivityTime = validateAfterInactivityTime;
	}

	public int getConnectionTimeout() {
		return connectionTimeout;
	}

	public void setConnectionTimeout(int connectionTimeout) {
		this.connectionTimeout = connectionTimeout;
	}

	public int getReadTimeOut() {
		return readTimeOut;
	}

	public void setReadTimeOut(int readTimeOut) {
		this.readTimeOut = readTimeOut;
	}

	public int getSocketTimeout() {
		return socketTimeout;
	}

	public void setSocketTimeout(int socketTimeout) {
		this.socketTimeout = socketTimeout;
	}

	public int getConnectionRequestTimeOut() {
		return connectionRequestTimeOut;
	}

	public void setConnectionRequestTimeOut(int connectionRequestTimeOut) {
		this.connectionRequestTimeOut = connectionRequestTimeOut;
	}
}
