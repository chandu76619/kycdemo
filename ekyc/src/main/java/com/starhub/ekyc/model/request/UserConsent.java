package com.starhub.ekyc.model.request;

import lombok.Data;

@Data
public class UserConsent {

	private String userIp;
	private UserLocation  userLocation;
	private Consent consent;
}
