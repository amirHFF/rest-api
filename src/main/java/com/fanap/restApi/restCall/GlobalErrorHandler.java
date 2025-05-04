package com.fanap.restApi.restCall;

import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClientResponseException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class GlobalErrorHandler implements ResponseErrorHandler {
	@Override
	public boolean hasError(ClientHttpResponse response) throws IOException {
		return response.getStatusCode().series() == HttpStatus.Series.CLIENT_ERROR ||
				response.getStatusCode().series() == HttpStatus.Series.SERVER_ERROR;
	}

	@Override
	public void handleError(ClientHttpResponse response) throws IOException {
		String body = null;
		try {
			body = new BufferedReader(new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))
					.lines()
					.collect(Collectors.joining("\n"));
		} catch (Exception ignored) {
			body = ignored.getMessage();
		}
		throw new RestClientResponseException(body, response.getStatusCode().value(),
				String.valueOf(response.getStatusCode().value()), null, null, null);
	}
}
