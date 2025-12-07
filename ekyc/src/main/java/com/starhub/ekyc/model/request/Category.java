package com.starhub.ekyc.model.request;

import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class Category {
	
	@NotNull(message = "type should not be null")
	private String type;
	@NotNull(message = "classifier should not be null")
	private String classifier;

}
