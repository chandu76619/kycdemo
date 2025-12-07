package com.starhub.ekyc.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@lombok.Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = Include.NON_EMPTY )
public class Data {
	
	 	private String type;
	    private String subType;
	    private String issuingCountry;
	    private String firstName;
	    private String lastName;
	    private String dateOfBirth;
	    private String issuingDate;
	    private String expiryDate;
	    private String documentNumber;
	    private String nationality;

}
