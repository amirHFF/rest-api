package io.github.amirHFF.curl;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;

import java.net.URI;
import java.util.List;

public class CurlGenerator {
	public static String generate(HttpEntity httpEntity, HttpMethod httpMethod, URI uri) {
		StringBuilder curl = new StringBuilder("curl ");
		curl.append("-X '").append(httpMethod.name()).append("'");
		curl.append(" '").append(uri).append("' ");
		if (httpEntity !=null && httpEntity.getHeaders() !=null) {
			httpEntity.getHeaders().forEach((headerKey, headerValues) ->
					curl.append("-H '").append(headerKey).append(":").append(getHeaders(headerValues)).append("' "));

			if (httpEntity.getBody() != null) {
				curl.append("-D ").append("'").append(httpEntity.getBody().toString()).append("'");
			}
		}
		return curl.toString();
	}

	private static String getHeaders(List<String> headers) {
		StringBuilder headerBuilder = new StringBuilder(" ");
		for (int i = 0; i < headers.size(); i++) {
			headerBuilder.append(headers.get(i));
			if (i < headers.size() - 1)
				headerBuilder.append(" ");
		}
		return headerBuilder.toString();
	}
}
