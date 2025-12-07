package com.starhub.ekyc.model.request;

import lombok.Data;

@Data
public class Credentials {

	private String id;
	private String category;
	private Country country;
	private Type type;
}
