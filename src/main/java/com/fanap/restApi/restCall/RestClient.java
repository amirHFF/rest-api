package com.fanap.restApi.restCall;

import com.fanap.restApi.curl.CurlGenerator;
import com.fanap.restApi.log.LogDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.http.HttpHost;
import org.apache.http.client.HttpClient;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class RestClient implements RestClientBuilder {

	private HttpHeaders headers = new HttpHeaders();
	private HttpHeaders fixedHeaders = new HttpHeaders();
	private final HttpHost httpHost;
	private MultiValueMap<String, Object> forms = new LinkedMultiValueMap<>();
	private Map<String, List<Object>> queryParams = new HashMap<>();
	private Map<String, Object> pathParams = new HashMap<>();
	private final ObjectMapper objectMapper;
	private HttpMethod method = HttpMethod.GET;
	private String url;
	private String baseUrl;
	private int connectTimeout = 60;
	private int readTimeout = 60;
	private Object body;
	private Consumer<Throwable> consumer;
	private BiConsumer<Integer, HttpHeaders> responseHeadersConsumer;

	private LogDto logDto ;
	private final RestTemplate restTemplate;

	public RestClient(RestTemplate restTemplate , HttpHost httpHost) {
		logDto = new LogDto();
		this.httpHost = httpHost;
		this.objectMapper = new ObjectMapper();

		this.restTemplate= restTemplate;
	}

	@Override
	public RestClientBuilder create(String uri) {
		this.url = uri;
		return this;
	}

	public RestClient setBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
		return this;
	}

	public RestClient setMethod(HttpMethod method) {
		if (method == null) {
			return this;
		}
		this.method = method;
		return this;
	}

	public RestClient setQueryParam(String key, Object value) {
		if (value == null) {
			return this;
		}
		List<Object> list = this.queryParams.get(key);
		if (list == null) {
			list = new ArrayList<Object>();
		}

		if (value.getClass().isArray()) {
			for (Object val : (Object[]) value) {
				list.add(val);
			}
		} else if (value instanceof Collection) {
			for (Object node : (Collection) value) {
				if (node != null) {
					list.add(node);
				}
			}
		} else {
			list.add(value);
		}

		this.queryParams.put(key, list);
		return this;
	}

	public RestClient setPathVariable(String key, Object value) {
		this.pathParams.put(key, value);
		return this;
	}

	public RestClient setHeader(Consumer<HttpHeaders> consumer) {
		consumer.accept(this.headers);
		return this;
	}

	public RestClient setHeader(String key, List<String> value) {
		if (value != null) {
			for (String val : value) {
				if (val != null) {
					this.headers.set(key, val);
				}
			}
		}
		return this;
	}

	public RestClient setFormParam(String key, Object value) {
		if (value == null) {
			return this;
		}
		if ((value instanceof Collection || value.getClass().isArray()) && !(value instanceof byte[])) {
			Collection collection = null;
			if (value instanceof Collection) {
				collection = (Collection) value;
			} else {
				collection = Arrays.asList((Object[]) value);
			}
			if (collection.size() > 0) {
				for (Object val : collection) {
					if (val != null) {
						this.forms.add(key, val);
					}
				}
			}
		} else {
			this.forms.add(key, value);
		}
		return this;
	}

	public RestClient setBearerAuth(String token) {
		this.headers.setBearerAuth(token);
		return this;
	}

	public RestClient setContentType(MediaType mediaType) {
		this.headers.setContentType(mediaType);
		return this;
	}

	public RestClient setAccept(MediaType... mediaTypes) {
		if (mediaTypes != null && mediaTypes.length > 0) {
			this.headers.setAccept(Arrays.asList(mediaTypes));
		}
		return this;
	}

	public RestClient setAcceptLanguage(String language) {
		try {
			List<Locale.LanguageRange> list = Arrays.asList(new Locale.LanguageRange(Locale.forLanguageTag(language).toLanguageTag()));
			headers.setAcceptLanguage(list);
		} catch (Exception e) {
		}
		return this;
	}

	public RestClient setBasicAuth(String username, String password) {
		this.headers.setBasicAuth(username, password);
		return this;
	}

	public RestClient setConnectTimeout(int connectTimeout) {
		if (connectTimeout > 0) {
			this.connectTimeout = connectTimeout;
		}
		return this;
	}

	public RestClient setReadTimeout(int readTimeout) {
		if (readTimeout > 0) {
			this.readTimeout = readTimeout;
		}
		return this;
	}

	public RestClient setBody(String body) {
		this.body = body;
		return this;
	}

	public RestClient setJsonBody(Object body) {
		if (body == null) {
			return this;
		}
		boolean isString = body instanceof String;
		boolean isObjectNode = body instanceof ObjectNode;
		if (isObjectNode) {
			this.body = body;
		}
		try {
			if (!isString && !isObjectNode) {
				this.body = objectMapper.writeValueAsString(body);
			}
			if (this.body instanceof String) {
				this.body = objectMapper.readTree(this.body.toString());
			}
		} catch (Throwable e) {
			try {
				this.catchError(e);
			} catch (Throwable throwable) {
			}
		}
		return this;
	}

	private RestClient catchError(Throwable t) {
		if (t == null) {
			return null;
		}
		//todo must be fixed after using of restResponseException
		if (t instanceof RestClientException) {
			throw new RestClientException("", (Exception) t);
		} else if (this.consumer == null) {
			throw new RestClientException(t.getMessage(), t);
		}
		this.consumer.accept(t);
		return this;
	}

	public RestClient setCatchStrategy(Consumer<Throwable> consumer) {
		this.consumer = consumer;
		return this;
	}

	public RestClient getResponseHeader(BiConsumer<Integer, HttpHeaders> consumer) {
		this.responseHeadersConsumer = consumer;
		return this;
	}

	public <T> T build(Class<T> clazz) {
		String referenceNumber = ThreadContext.get("referenceNumber");
		logDto.setReferenceId(referenceNumber);
		if (referenceNumber != null) {
			setHeader("referenceNumber", referenceNumber);
		}
		return (T) caller(clazz);
	}

	public RestClient setHeader(String key, String... value) {
		if (value != null) {
			for (String val : value) {
				if (val != null) {
					this.headers.set(key, val);
				}
			}
		}
		return this;
	}

	public RestClient setFixedHeader(String key, String... value) {
		if (value != null) {
			for (String val : value) {
				if (val != null) {
					this.fixedHeaders.set(key, val);
				}
			}
		}
		return this;
	}

	private HttpClient getHttpClientFromRestTemplate(RestTemplate restTemplate) {
		if (restTemplate.getRequestFactory() instanceof HttpComponentsClientHttpRequestFactory) {
			HttpComponentsClientHttpRequestFactory requestFactory =
					(HttpComponentsClientHttpRequestFactory) restTemplate.getRequestFactory();
			return requestFactory.getHttpClient();
		}
		throw new IllegalStateException("RestTemplate is not configured with Apache HttpClient");
	}
	private Object caller(Object type) {
		responseHeadersConsumer = null;

		HttpEntity entity;
		if (httpHost != null){
			baseUrl = httpHost.getHostName();
		}
		if (this.baseUrl != null) {
			this.url = this.baseUrl + this.url;
		}
		if (fixedHeaders.size() >0) {
			fixedHeaders.forEach(headers::addAll);
		}
		if (this.body != null) {
			entity = new HttpEntity<>(this.body, this.headers);
		} else if (forms.toSingleValueMap().keySet().size() > 0) {
			entity = new HttpEntity<>(this.forms, headers);
		} else {
			entity = new HttpEntity(this.headers);
		}
		for (String key : this.pathParams.keySet()) {
			String value = this.pathParams.get(key) + "";
			key = "\\{" + key + "\\}";
			Throwable throwable = null;
			try {
				this.url = this.url.replaceAll(key, value);
			} catch (Throwable t) {
				throwable = t;
			} finally {
				this.catchError(throwable);
			}
		}
		UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
		for (String key : this.queryParams.keySet()) {
			List<Object> list = this.queryParams.get(key);
			if (list != null && list.size() > 0) {
				builder = builder.queryParam(key, list);
			}
		}
		Object response = null;

		URI uri = builder.build().encode(StandardCharsets.UTF_8).toUri();
		Throwable throwable = null;

		try {
			ResponseEntity responseEntity = null;
			long startDate = System.currentTimeMillis();
			logDto.setCurl(CurlGenerator.generate(entity, this.method, uri)).setTimeStamp(startDate)
					.setDescription("output rest call request");
			System.out.println(logDto.toString());
			if (type instanceof Class) {
				responseEntity = restTemplate.exchange(uri, this.method, entity, (Class<? extends Object>) type);

			} else {
				responseEntity = restTemplate.exchange(uri, this.method, entity, (ParameterizedTypeReference) type);
			}
			long endDate = System.currentTimeMillis();

			logDto.setCurl(null).setExecutionTime(endDate-startDate).setDescription("response received ").setTimeStamp(endDate).setTitle(uri.toString());
			System.out.println(logDto.toString());

			if (this.responseHeadersConsumer != null) {
				this.responseHeadersConsumer.accept(responseEntity.getStatusCodeValue(), responseEntity.getHeaders());
			}
			response = responseEntity.getBody();
		} catch (Throwable t) {
			throwable = t;
		} finally {
			clear();
			this.catchError(throwable);
			return response;
		}
	}

	public <T> T externalBuild(Class<T> clazz) {
		T result =  (T) caller(clazz);
		clear();
		return result;
	}

	public <T> T build(ParameterizedTypeReference<T> responseType) {
		String referenceNumber = ThreadContext.get("referenceNumber");
		logDto.setReferenceId(referenceNumber);
		if (referenceNumber != null) {
			setHeader("referenceNumber", referenceNumber);
		}
		T result =  (T) caller(responseType);
		clear();
		return result;
	}

	public <T> T externalBuild(ParameterizedTypeReference<T> responseType) {
		T result =  (T) caller(responseType);
		clear();
		return result;
	}

	private void clear(){
		this.headers = new HttpHeaders();
		this.queryParams = new HashMap<>();
		this.pathParams = new HashMap<>();
		this.forms = new LinkedMultiValueMap<>();
		this.method = HttpMethod.GET;
		this.url = "";
		this.logDto = new LogDto();

	}
}
