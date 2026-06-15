package io.github.amirHFF.restCall;

import java.util.concurrent.TimeUnit;
import org.apache.http.HttpHost;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.conn.routing.HttpRoute;
import org.apache.http.impl.DefaultConnectionReuseStrategy;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;

public class CustomRestApi implements RestApiBuilder {

	private int connectionTimeToLiveInSecond;
	private int maxTotalConnection ;
	private int maxConnectionPerRoute ;
	private int keepAlive ;
	private int evictIdleConnectionsTime ;
	private int validateAfterInactivityTime;
	private int connectionTimeout ;
	private int readTimeOut;
	private int socketTimeout;
	private int connectionRequestTimeOut;

	private RestApi restApi = new RestApiImplementor();

	public CustomRestApi() {
		String connectionTimeToLiveInSecond =  System.getenv("restApi.connection.timeToLiveInSecond");
		if (connectionTimeToLiveInSecond !=null ){
			this.connectionTimeToLiveInSecond = Integer.parseInt(connectionTimeToLiveInSecond);
		};

		String maxTotalConnection =  System.getenv("restApi.connection.maxTotal");
		if (maxTotalConnection !=null ){
			this.maxTotalConnection = Integer.parseInt(maxTotalConnection);
		};

		if (System.getenv("restApi.connection.evictIdleConnectionsTime") !=null ){
			this.evictIdleConnectionsTime = Integer.parseInt(System.getenv("restApi.connection.evictIdleConnectionsTime"));
		};

		if (System.getenv("restApi.connection.validateAfterInactivityTime") !=null ){
			this.validateAfterInactivityTime = Integer.parseInt(System.getenv("restApi.connection.validateAfterInactivityTime"));
		};

		if (System.getenv("restApi.connection.maxPerRoute") !=null ){
			this.maxConnectionPerRoute = Integer.parseInt(System.getenv("restApi.connection.maxPerRoute"));
		};

		if (System.getenv("restApi.RequestFactory.readTimeOut") !=null ){
			this.readTimeOut = Integer.parseInt(System.getenv("restApi.RequestFactory.readTimeOut"));
		};

		if (System.getenv("restApi.RequestConfig.connectionRequestTimeOut") !=null ){
			this.connectionRequestTimeOut = Integer.parseInt(System.getenv("restApi.RequestConfig.connectionRequestTimeOut"));
		};

		if (System.getenv("restApi.RequestConfig.connectionTimeout") !=null ){
			this.connectionTimeout = Integer.parseInt(System.getenv("restApi.RequestConfig.connectionTimeout"));
		};

		if (System.getenv("restApi.RequestConfig.socketTimeout") !=null ){
			this.socketTimeout = Integer.parseInt(System.getenv("restApi.RequestConfig.socketTimeout"));
		};

		if (System.getenv("restApi.RequestConfig.keepAlive") !=null ){
			this.keepAlive = Integer.parseInt(System.getenv("restApi.RequestConfig.keepAlive"));
		};
		System.getenv("restApi.RequestConfig.keepAlive");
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

}
