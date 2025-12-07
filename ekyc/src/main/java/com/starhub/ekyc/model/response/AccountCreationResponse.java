package com.starhub.ekyc.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties
public class AccountCreationResponse {
	
	private AccountGeneration account;
	private WorkFlowGeneration workflowExecution;

}
