package io.github.amirHFF.log;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LogDto {
	private String endpoint;
	private String responseTitle;
	private String description;
	private String referenceNumber;
	private String curl;
	private long timeStamp;
	private Long executionTime;

	public String getEndpoint() {
		return endpoint;
	}

	public LogDto setEndpoint(String endpoint) {
		this.endpoint = endpoint;
		return this;
	}

	public String getResponseTitle() {
		return responseTitle;
	}

	public LogDto setResponseTitle(String responseTitle) {
		this.responseTitle = responseTitle;
		return this;
	}

	public String getReferenceNumber() {
		return referenceNumber;
	}

	public LogDto setReferenceNumber(String referenceNumber) {
		this.referenceNumber = referenceNumber;
		return this;
	}

	public long getTimeStamp() {
		return timeStamp;
	}

	public LogDto setTimeStamp(long timeStamp) {
		this.timeStamp = timeStamp;
		return this;
	}

	public Long getExecutionTime() {
		return executionTime;
	}

	public LogDto setExecutionTime(Long executionTime) {
		this.executionTime = executionTime;
		return this;
	}

	public String getCurl() {
		return curl;
	}

	public LogDto setCurl(String curl) {
		this.curl = curl;
		return this;
	}

	public String getDescription() {
		return description;
	}

	public LogDto setDescription(String description) {
		this.description = description;
		return this;
	}

	@Override
	public String toString() {
		String logJson = null;
		try {
			logJson= new ObjectMapper().writeValueAsString(this);
		} catch (JsonProcessingException exception) {
			System.out.println("ERROR OCCURRED DURING JSON CONVERSION IN REST API");
		}
		return logJson;
	}
}
