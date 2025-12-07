package com.starhub.ekyc.model.request;

import lombok.Data;

@Data
public class Web {

	private String successUrl;
	private String errorUrl;
	private String locale;
	
}
