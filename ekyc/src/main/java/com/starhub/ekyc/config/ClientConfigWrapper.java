package com.starhub.ekyc.config;

import java.util.List;

import com.starhub.ekyc.model.request.ClientCredentials;


public class ClientConfigWrapper {

	 private List<ClientCredentials> clientList;

	    public List<ClientCredentials> getClientList() {
	        return clientList;
	    }

	    public void setClientList(List<ClientCredentials> clientList) {
	        this.clientList = clientList;
	    }
}
