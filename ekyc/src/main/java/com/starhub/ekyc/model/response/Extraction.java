package com.starhub.ekyc.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@lombok.Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Extraction {
	
    private Data data;


}
