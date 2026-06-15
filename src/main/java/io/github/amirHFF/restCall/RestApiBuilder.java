package io.github.amirHFF.restCall;

import org.apache.http.HttpHost;

public interface RestApiBuilder {
	RestClientSeed build(HttpHost httpHost);
}
