package com.starhub.ekyc.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
@JsonInclude(Include.NON_NULL)
public class CommonResponse {

	private String status;
	private String code;
	private String desc;
	private String timestamp;
	private String transactionId;
	private Object responseInfo;
}
