package com.starhub.ekyc.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
@JsonInclude(value = Include.NON_NULL)
public class FetchResultDocumentResponse {
	
	private String documentType;
	private String mimeType;
	private String content;

}
