package io.github.amirHFF.restCall;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.amirHFF.curl.CurlGenerator;
import io.github.amirHFF.log.LogDto;
import io.github.amirHFF.util.JsonUtil;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import org.apache.http.HttpHost;
import org.apache.http.client.HttpClient;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

public class RestClient {

    private final Logger logger = LogManager.getLogger(RestClient.class);

    private final HttpHeaders headers = new HttpHeaders();
    private final HttpHost httpHost;
    private final MultiValueMap<String, Object> forms;
    private final Map<String, List<Object>> queryParams;
    private final Map<String, Object> pathParams;
    private final HttpMethod method = HttpMethod.GET;
    private final String url;
    private final Object body;
    private final BiConsumer<Integer, HttpHeaders> responseHeadersConsumer;
    private final HttpEntity entity;
    private int connectTimeout = 60;
    private int readTimeout = 60;
    private LogDto logDto = new LogDto();
    private RestTemplate restTemplate;

    protected RestClient(HttpHost httpHost, String baseUrl, Object body, HttpHeaders headers,
        Map<String, List<Object>> queryParams, Map<String, Object> pathParams, HttpMethod method, MultiValueMap<String, Object> forms, HttpEntity entity,
        BiConsumer<Integer, HttpHeaders> responseHeadersConsumer, RestTemplate restTemplate) {
        this.httpHost = httpHost;
        this.url = baseUrl;
        this.body = body;
        this.forms = forms;
        this.pathParams = pathParams;
        this.queryParams = queryParams;
        if (headers != null) {
            this.headers.addAll(headers);
        }
        this.entity = entity;
        this.restTemplate = restTemplate;
        this.responseHeadersConsumer = responseHeadersConsumer;
    }

    private static String getDestinationEndpoint(String baseUrl) throws Exception {
        String[] urlSegments = baseUrl.split("/");
        return urlSegments[urlSegments.length - 1];
    }

    private static boolean isToStringOverridden(Object obj) {
        Class clazz = obj.getClass();
        try {
            if (clazz != null) {
                return clazz.getMethod("toString").getDeclaringClass() != Object.class;
            }
        } catch (NoSuchMethodException e) {
            return false;

        }
        return false;
    }

    private HttpClient getHttpClientFromRestTemplate(RestTemplate restTemplate) {
        if (restTemplate.getRequestFactory() instanceof HttpComponentsClientHttpRequestFactory) {
            HttpComponentsClientHttpRequestFactory requestFactory =
                (HttpComponentsClientHttpRequestFactory) restTemplate.getRequestFactory();
            return requestFactory.getHttpClient();
        }
        throw new IllegalStateException("RestTemplate is not configured with Apache HttpClient");
    }
//    public Object execute(Class type) {
//
//        ResponseEntity responseEntity = null;
//        try {
//            long startDate = System.currentTimeMillis();
//            logDto.setCurl(CurlGenerator.generate(entity, this.method, uri)).setTimeStamp(startDate)
//                .setDescription("output rest call request");
//            System.out.println(logDto.toString());
//            if (type instanceof Class) {
//                responseEntity = restTemplate.exchange(uri, this.method, entity, (Class<? extends Object>) type);
//
//            } else {
//                responseEntity = restTemplate.exchange(uri, this.method, entity, (ParameterizedTypeReference) type);
//            }
//
//            long endDate = System.currentTimeMillis();
//
//            logDto.setCurl(null).setExecutionTime(endDate - startDate).setDescription("response received ").setTimeStamp(endDate)
//                .setTitle(uri.toString());
//            System.out.println(logDto.toString());
//
//            if (this.responseHeadersConsumer != null) {
//                this.responseHeadersConsumer.accept(responseEntity.getStatusCodeValue(), responseEntity.getHeaders());
//            }
//            return responseEntity.getBody();
//        }finally {
//            if (responseEntity !=null && responseEntity.getBody()!=null) {
//                if (isToStringOverridden(responseEntity.getBody())) {
//                    logger.info(responseEntity.getBody().toString());
//                }
//            }
//        }
//    }

    public Object execute(Class type, URI uri) {

        ResponseEntity responseEntity = null;
        try {
            long startDate = System.currentTimeMillis();
            logDto.setCurl(CurlGenerator.generate(entity, this.method, uri)).setTimeStamp(startDate)
                .setDescription("output rest call request");
            System.out.println(logDto.toString());
            responseEntity = restTemplate.exchange(uri, this.method, entity, (Class<? extends Object>) type);

            long endDate = System.currentTimeMillis();

            logDto.setCurl(null).setExecutionTime(endDate - startDate).setDescription("response received ").setTimeStamp(endDate)
                .setEndpoint(uri.toString());
            if (responseEntity != null && responseEntity.getBody() != null) {
                if (isToStringOverridden(responseEntity.getBody())) {
                    logDto.setResponseTitle(responseEntity.getBody().toString());
                    logger.info(responseEntity.getBody().toString());
                }
            }
            System.out.println(logDto.toString());

            if (this.responseHeadersConsumer != null) {
                this.responseHeadersConsumer.accept(responseEntity.getStatusCodeValue(), responseEntity.getHeaders());
            }
            return responseEntity.getBody();
        } finally {
            if (responseEntity != null && responseEntity.getBody() != null) {
                if (isToStringOverridden(responseEntity.getBody())) {
                    logger.info(responseEntity.getBody().toString());
                }
            }
        }
    }

    public static class Builder {
        private final Logger logger = LogManager.getLogger(Builder.class);

        private RestTemplate restTemplate;

        private HttpHeaders headers = new HttpHeaders();
        private HttpHeaders fixedHeaders = new HttpHeaders();
        private HttpHost httpHost;
        private MultiValueMap<String, Object> forms = new LinkedMultiValueMap<>();
        private Map<String, List<Object>> queryParams = new HashMap<>();
        private Map<String, Object> pathParams = new HashMap<>();
        private HttpMethod method = HttpMethod.GET;
        private String endpoint;
        private String baseUrl;
        private Object body;
        private BiConsumer<Integer, HttpHeaders> responseHeadersConsumer;
        private HttpEntity entity;
        private LogDto logDto = new LogDto();

        public Builder using(RestClientSeed restClientSeed) {
            this.restTemplate = restClientSeed.getRestTemplate();
            this.httpHost = restClientSeed.getHttpHost();
            if (httpHost != null) {
                this.baseUrl = httpHost.getHostName();
            }
            if (restClientSeed.getDefaultRequestHeaders() != null) {
                headers = restClientSeed.getDefaultRequestHeaders();
            }
            return this;
        }

        public Builder setHeader(String key, List<String> value) {
            if (value != null) {
                for (String val : value) {
                    if (val != null) {
                        this.headers.set(key, val);
                    }
                }
            }
            return this;
        }

        public Builder setHeaders(HttpHeaders headers) {
            this.headers = headers;
            return this;
        }

        public Builder setEndpoint(String endpoint) {
            this.endpoint = endpoint;
            return this;
        }

        public Builder setHeader(String key, String... value) {
            if (value != null) {
                for (String val : value) {
                    if (val != null) {
                        this.headers.set(key, val);
                    }
                }
            }
            return this;
        }

        public Builder setFixedHeaders(HttpHeaders fixedHeaders) {
            this.fixedHeaders = fixedHeaders;
            return this;
        }

        public Builder setHttpHost(HttpHost httpHost) {
            this.httpHost = httpHost;
            return this;
        }

        public Builder setFormParam(String key, Object value) {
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

        public Builder setQueryParam(String key, Object value) {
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

        public Builder setPathVariable(String key, Object value) {
            this.pathParams.put(key, value);
            return this;
        }

        public Builder setMethod(HttpMethod method) {
            if (method == null) {
                return this;
            }
            this.method = method;
            return this;
        }

        public Builder setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder setBearerAuth(String token) {
            this.headers.setBearerAuth(token);
            return this;
        }

        public Builder setContentType(MediaType mediaType) {
            this.headers.setContentType(mediaType);
            return this;
        }

        public Builder setAccept(MediaType... mediaTypes) {
            if (mediaTypes != null && mediaTypes.length > 0) {
                this.headers.setAccept(Arrays.asList(mediaTypes));
            }
            return this;
        }

        public Builder setBasicAuth(String username, String password) {
            this.headers.setBasicAuth(username, password);
            return this;
        }

        public Builder setBody(String body) {
            this.body = body;
            return this;
        }

        public Builder setJsonBody(Object body) {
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
                    this.body = JsonUtil.getInstance().writeValueAsString(body);
                }
                if (this.body instanceof String) {
                    this.body = JsonUtil.getInstance().readTree(this.body.toString());
                }
            } catch (JsonProcessingException e) {
                logger.error(e);
            }
            return this;
        }

        private void prepare() {

            if (httpHost != null) {
                baseUrl = httpHost.getHostName();
            }
            if (this.baseUrl != null) {
                this.baseUrl = this.baseUrl + this.endpoint;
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
                this.endpoint = this.endpoint.replaceAll(key, value);
            }
        }

        private URI buildUri() {
            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl);
            for (String key : this.queryParams.keySet()) {
                List<Object> list = this.queryParams.get(key);
                if (list != null && list.size() > 0) {
                    builder = builder.queryParam(key, list);
                }
            }

            return builder.build().encode(StandardCharsets.UTF_8).toUri();
        }

        private Class getClassFromParameterizedReference(ParameterizedTypeReference reference) {
            Type type = reference.getType();
            if (type instanceof ParameterizedType) {
                ParameterizedType parameterizedType = (ParameterizedType) type;
                return (Class<?>) parameterizedType.getRawType();
            } else {
                return null;
            }
        }

        public <T> T build(Class<T> clazz) {
            String referenceNumber = ThreadContext.get("referenceNumber");
            logDto.setReferenceNumber(referenceNumber);
            if (referenceNumber != null) {
                try {
                    String correlationRequestId = referenceNumber + ":" + getDestinationEndpoint(baseUrl);
                    setHeader("X-Request-ID", correlationRequestId);
                } catch (Exception exception) {
                    logger.error("exception during create x_request_id baseurl " + this.baseUrl + " exception: " + exception);
                }
            }
            prepare();
//            T result = (T) caller(responseType);
            RestClient restClient = new RestClient(httpHost, baseUrl, body, headers, queryParams, pathParams, method,
                forms, entity, responseHeadersConsumer, restTemplate);

            return (T) restClient.execute(clazz, buildUri());
        }

        public <T> T build(ParameterizedTypeReference<T> parameterizedTypeReference) {
            String referenceNumber = ThreadContext.get("referenceNumber");
            logDto.setReferenceNumber(referenceNumber);
            if (referenceNumber != null) {
                try {
                    String correlationRequestId = referenceNumber + ":" + getDestinationEndpoint(baseUrl);
                    setHeader("X-Request-ID", correlationRequestId);
                } catch (Exception exception) {
                    logger.error("exception during create x_request_id baseurl " + this.baseUrl + " exception: " + exception);
                }
            }
            prepare();
//            T result = (T) caller(responseType);
            RestClient restClient = new RestClient(httpHost, baseUrl, body, headers, queryParams, pathParams, method,
                forms, entity, responseHeadersConsumer, restTemplate);

            Class classFromParameterizedReference = getClassFromParameterizedReference(parameterizedTypeReference);
            URI uri = buildUri();
            return (T) restClient.execute(classFromParameterizedReference, uri);
        }
    }
}
