package io.github.amirHFF.restCall;

import org.apache.http.ConnectionReuseStrategy;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

public interface RestApi {

	RestApi setPool(PoolingHttpClientConnectionManager poolingHttpClientConnectionManager);

	RestApi setRequestConfig(RequestConfig requestConfig);

	RestApi setFactory(HttpComponentsClientHttpRequestFactory factory);

	RestApi setKeepAlive(int keepAlive);

	RestApi setConnectionReuse(ConnectionReuseStrategy connectionReuse);

	RestApi buildHttpClient();

	RestTemplate buildRestTemplate();

	void startConnectionEvictionThread(int intervalTime);

	void stopConnectionEvictionThread(int intervalTime);

}
