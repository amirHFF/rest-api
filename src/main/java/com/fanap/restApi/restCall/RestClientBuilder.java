package com.fanap.restApi.restCall;

import org.apache.http.conn.routing.HttpRoute;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import java.util.List;

public interface RestClientBuilder {
	RestClientBuilder create(String uri);

	RestClientBuilder setBaseUrl(String url);

	RestClientBuilder setMethod(HttpMethod method);

	RestClientBuilder setHeader(String key , String... value);

	RestClientBuilder setHeader(String key , List<String> value);

	RestClientBuilder setQueryParam(String key, Object value);

	RestClientBuilder setPathVariable(String key, Object value);

	RestClientBuilder setFormParam(String key, Object value);

	RestClientBuilder setBearerAuth(String token);

	RestClientBuilder setBasicAuth(String username, String password);

	RestClientBuilder setContentType(MediaType mediaType);

	RestClientBuilder setAccept(MediaType... mediaTypes);

	RestClientBuilder setAcceptLanguage(String language);

	RestClientBuilder setConnectTimeout(int connectTimeout);

	RestClientBuilder setBody(String body);

	RestClientBuilder setJsonBody(Object body);

	<T> T build(Class<T> clazz);

	<T> T build(ParameterizedTypeReference<T> responseType);

	<T> T ExternalBuild(ParameterizedTypeReference<T> responseType);

}
