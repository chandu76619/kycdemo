package com.starhub.ekyc.model.request;

import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class WorkFlowExecutionStatusRequest {
	
	@NotNull(message = "accountId should not be null")
	private String accountId;
	
	@NotNull(message = "workflowExecutionId should not be null")
	private String workflowExecutionId;

	@NotNull(message = "Source should not be null")
	private String source;
	
}
