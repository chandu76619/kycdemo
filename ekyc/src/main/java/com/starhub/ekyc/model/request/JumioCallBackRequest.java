package com.starhub.ekyc.model.request;

import lombok.Data;

@Data
public class JumioCallBackRequest {

	private String callbackSentAt;
	private String userReference;
	private WorkFlowExecution workflowExecution;
	private CallBackAccount account;
	
	
}
