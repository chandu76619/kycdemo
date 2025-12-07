package com.starhub.ekyc.model.response;

import java.util.Map;

import lombok.Data;

@Data
public class Decision {
	
		private String type;
	    private Map<String, Object> details;
	    private Map<String, Object> risk;

}
