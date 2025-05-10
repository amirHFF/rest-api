package com.fanap.restApi.restCall;

import org.apache.http.HttpHost;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.conn.routing.HttpRoute;
import org.apache.http.impl.DefaultConnectionReuseStrategy;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

public class BasicRestApi implements RestApiBuilder {

	private final int maxTotalConnection = 20;
	private final int maxConnectionPerRoute = 20;
	private final int keepAlive = 50 * 1000;
	private final int evictIdleConnectionsTime = 30 * 1000;
	private final int validateInactivityTime = 5 * 1000;
	private final int validateAfterInactivityTime = 5 * 1000;
	private final int connectionTimeout = 30 * 1000;
	private final int readTimeOut = 5 * 1000;
	private final int socketTimeout = 5 * 1000;
	private final int connectionRequestTimeOut = 2 * 1000;

	private RestApi restApi = new RestApiImplementor();

	@Override
	public RestTemplate build(HttpHost httpHost) {
		PoolingHttpClientConnectionManager pooling = new PoolingHttpClientConnectionManager();
		pooling.setMaxTotal(maxTotalConnection);
		pooling.setValidateAfterInactivity(validateAfterInactivityTime);
		pooling.closeIdleConnections(evictIdleConnectionsTime, TimeUnit.SECONDS);
		pooling.setMaxPerRoute(new HttpRoute(httpHost) , maxConnectionPerRoute);
		restApi.setPool(pooling);

		HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
		factory.setReadTimeout(readTimeOut);
		restApi.setFactory(factory);

		restApi.setRequestConfig(RequestConfig.custom()
				.setConnectionRequestTimeout(connectionRequestTimeOut)
				.setConnectTimeout(connectionTimeout)
				.setSocketTimeout(socketTimeout).build());

		restApi.setKeepAlive(keepAlive);
		restApi.setValidateAfterInactivity(validateInactivityTime);
		restApi.setConnectionReuse(DefaultConnectionReuseStrategy.INSTANCE);

		restApi.buildHttpClient();
		return restApi.buildRestTemplate();
	}
}
