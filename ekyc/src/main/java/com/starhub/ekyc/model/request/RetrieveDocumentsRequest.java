package com.starhub.ekyc.model.request;

import lombok.Data;

@Data
public class RetrieveDocumentsRequest {
	
	private String accountId;
	private String workflowExecutionId;
	private String categoryType;

}
