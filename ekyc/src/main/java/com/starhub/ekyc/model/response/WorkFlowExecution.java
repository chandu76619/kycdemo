package com.starhub.ekyc.model.response;

import lombok.Data;

@Data
public class WorkFlowExecution {
	
	private String id;
	private String href;
	private String definitionKey;
	private String status;

}
