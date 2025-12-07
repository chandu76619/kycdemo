package com.starhub.ekyc.model.request;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class WorkFlowResultsRequest {

	@NotNull(message = "accountId should not be null")
	private String accountId;
	@NotNull(message = "workflowExecutionId should not be null")
	private String workflowExecutionId;
	@NotNull(message = "source should not be null")
	private String source;
	private @Valid Category category;
	
	
	
}
