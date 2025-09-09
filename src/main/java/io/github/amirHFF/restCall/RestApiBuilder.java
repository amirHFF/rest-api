package io.github.amirHFF.restCall;

import org.apache.http.HttpHost;
import org.springframework.web.client.RestTemplate;

public interface RestApiBuilder {
	RestTemplate build(HttpHost httpHost);
}
