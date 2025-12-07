package com.starhub.ekyc.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;

@Data
//@JsonPropertyOrder
@JsonInclude(JsonInclude.Include.ALWAYS)

public class AccountResponse {
	private Integer id;
	private Long accountId;
	 private String href;
	private String status;
	private String code;
	private String desc;
	private String timestamp;
	
}
