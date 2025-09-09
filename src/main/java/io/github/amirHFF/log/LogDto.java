package io.github.amirHFF.log;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LogDto {
	private String title;
	private String description;
	private String referenceId;
	private String curl;
	private long timeStamp;
	private Long executionTime;

	public String getTitle() {
		return title;
	}

	public LogDto setTitle(String title) {
		this.title = title;
		return this;
	}

	public String getReferenceId() {
		return referenceId;
	}

	public LogDto setReferenceId(String referenceId) {
		this.referenceId = referenceId;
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
