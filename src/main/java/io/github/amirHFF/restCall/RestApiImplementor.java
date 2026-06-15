package io.github.amirHFF.restCall;

import io.github.amirHFF.util.JsonUtil;
import java.util.Arrays;
import org.apache.http.ConnectionReuseStrategy;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

public class RestApiImplementor implements RestApi {

	private PoolingHttpClientConnectionManager poolingHttpClientConnectionManager;
	private HttpComponentsClientHttpRequestFactory factory;
	private CloseableHttpClient httpClient;
	private RequestConfig requestConfig;
	private HttpClientBuilder httpClientBuilder;
	private RestTemplate restTemplate;
	
	private EvictionPolicy evictionPolicy;
	private Thread evictionThread;

	@Override
	public RestApi setPool(PoolingHttpClientConnectionManager poolingHttpClientConnectionManager) {
		this.poolingHttpClientConnectionManager = poolingHttpClientConnectionManager;
		return this;
	}

	@Override
	public RestApi setRequestConfig(RequestConfig requestConfig) {
		this.requestConfig = requestConfig;
		return this;
	}

	@Override
	public RestApi setFactory(HttpComponentsClientHttpRequestFactory factory) {
		this.factory = factory;
		return this;
	}

	@Override
	public RestApi setKeepAlive(int keepAlive) {
		if (httpClientBuilder == null) {
			httpClientBuilder = HttpClients.custom().setKeepAliveStrategy((request, response) -> keepAlive);
		} else
			httpClientBuilder.setKeepAliveStrategy((request, response) -> keepAlive);
		return this;
	}

	@Override
	public RestApi setConnectionReuse(ConnectionReuseStrategy connectionReuse) {
		if (httpClientBuilder == null) {
			httpClientBuilder = HttpClients.custom().setConnectionReuseStrategy(connectionReuse);
		} else
			httpClientBuilder.setConnectionReuseStrategy(connectionReuse);
		return this;
	}

	@Override
	public RestApi buildHttpClient() {
		if (poolingHttpClientConnectionManager == null) {
			throw new IllegalStateException("PoolingHttpClientConnectionManager is not set");
		}
		if (factory == null) {
			throw new IllegalStateException("factory is empty");

		}
		if (httpClientBuilder == null) {
			throw new IllegalStateException("httpClientBuilder is empty");
		}
		httpClient = httpClientBuilder.setConnectionManager(poolingHttpClientConnectionManager)
				.setDefaultRequestConfig(requestConfig).build();

		factory.setHttpClient(httpClient);
		return this;
	}

	@Override
	public RestTemplate buildRestTemplate() {
		if (poolingHttpClientConnectionManager == null) {
			throw new IllegalStateException("PoolingHttpClientConnectionManager is not set");
		}
		if (factory == null) {
			throw new IllegalStateException("factory is empty");

		}
		if (httpClient == null) {
			throw new IllegalStateException("httpClient is empty");
		}
		 restTemplate = new RestTemplate(factory);
		restTemplate.setErrorHandler(new RequestErrorHandler());

		MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter = new MappingJackson2HttpMessageConverter();
		mappingJackson2HttpMessageConverter.setSupportedMediaTypes(Arrays.asList(MediaType.APPLICATION_JSON, MediaType.APPLICATION_OCTET_STREAM));
		mappingJackson2HttpMessageConverter.setObjectMapper(JsonUtil.getInstance());
		restTemplate.getMessageConverters().add(mappingJackson2HttpMessageConverter);

		return restTemplate;
	}

	@Override
	public void startConnectionEvictionThread(int intervalTime) {
		evictionPolicy = new EvictionPolicy(poolingHttpClientConnectionManager);
		// TODO: 20/05/2025  this method implemented but need to discussion
		evictionThread = new Thread(evictionPolicy);
		evictionThread.start();
	}

	@Override
	public void stopConnectionEvictionThread(int intervalTime) {
		// TODO: 20/05/2025 need to refactor
		evictionPolicy.setShutdown(true);
	}

}
