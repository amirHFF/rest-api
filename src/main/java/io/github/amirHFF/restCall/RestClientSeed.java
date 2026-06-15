package io.github.amirHFF.restCall;
/*
    Project : rest-Api
    Author  : a.FouladiFar
    Created : 03/03/2026
*/

import org.apache.http.HttpHost;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;

public class RestClientSeed {
    private RestTemplate restTemplate;
    private HttpHost httpHost;
    private HttpHeaders defaultRequestHeaders;
    private HttpHeaders defaultResponseHeaders;

    public RestClientSeed(RestTemplate restTemplate, HttpHost httpHost) {
        this.restTemplate = restTemplate;
        this.httpHost = httpHost;
    }

    public RestTemplate getRestTemplate() {
        return restTemplate;
    }

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public HttpHost getHttpHost() {
        return httpHost;
    }

    public void setHttpHost(HttpHost httpHost) {
        this.httpHost = httpHost;
    }

    public HttpHeaders getDefaultRequestHeaders() {
        return defaultRequestHeaders;
    }

    public void setDefaultRequestHeaders(HttpHeaders defaultRequestHeaders) {
        this.defaultRequestHeaders = defaultRequestHeaders;
    }

    public HttpHeaders getDefaultResponseHeaders() {
        return defaultResponseHeaders;
    }

    public void setDefaultResponseHeaders(HttpHeaders defaultResponseHeaders) {
        this.defaultResponseHeaders = defaultResponseHeaders;
    }
}
