package io.github.amirHFF.restCall;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClientResponseException;

public class RequestErrorHandler implements ResponseErrorHandler {
	private final Logger logger = LogManager.getLogger(RequestErrorHandler.class);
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
			logger.error(body);
		} catch (Exception ex) {
			body = ex.getMessage();
		}
		throw new RestClientResponseException(
			body,
			response.getRawStatusCode(),
			response.getStatusText(),
			response.getHeaders(),
			body.getBytes(StandardCharsets.UTF_8),
			StandardCharsets.UTF_8
		);
	}
}
