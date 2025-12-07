package com.starhub.ekyc.model.response;

import lombok.Data;

@Data
public class Workflow {
	
		private String id;
	    private String status;
	    private String definitionKey;
	    private String userReference;
	    private String customerInternalReference;

}
