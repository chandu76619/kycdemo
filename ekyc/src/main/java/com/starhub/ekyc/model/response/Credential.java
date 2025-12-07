package com.starhub.ekyc.model.response;

import java.util.List;

import lombok.Data;

@Data
public class Credential {
	
	private String id;
    private String category;
    private String label;
    private List<Part> parts;

}
