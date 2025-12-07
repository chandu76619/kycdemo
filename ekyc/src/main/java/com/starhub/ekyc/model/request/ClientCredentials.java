package com.starhub.ekyc.model.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude
public class ClientCredentials {
	
	@JsonProperty(value = "clientid")
	private String clientId;
	@JsonProperty("docallback")
	private String doCallback;
	@JsonProperty(value = "endpoint")
	private String endpoint;
	

}
