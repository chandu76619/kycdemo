package com.starhub.ekyc.config;

import java.io.IOException;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.starhub.ekyc.model.request.ClientCredentials;

import lombok.extern.slf4j.Slf4j;

@Configuration
@ConfigurationProperties(prefix = "clients")
@Slf4j
public class ClientCredentialsConfig {
	
	@Autowired
	Environment env;
	
	private String clientListJson;
	private List<ClientCredentials> clientList;

	public List<ClientCredentials> getClientList() {
		return clientList;
	}
	
	
	@PostConstruct
    public void init() {
		log.info("client list from application prop file: "+clientList);
		log.info("json object: "+env.getProperty("clients"));
		
        if (env.getProperty("clients")!=null) {
            try {
            	this.clientListJson = env.getProperty("clients");
                ObjectMapper mapper = new ObjectMapper();
                ClientConfigWrapper configWrapper = mapper.readValue(clientListJson, ClientConfigWrapper.class);
                this.clientList=configWrapper.getClientList();
            } catch (Exception e) {
                log.error("Failed to deserialize clientList JSON string: " + clientListJson, e);
            }
            log.info("clientList object after mapping from json through env: "+clientList);
        }
    }
	
	public void setClientListJson(String clientListJson) {
		 this.clientListJson =clientListJson;
		
    }

	public void setClientList(List<ClientCredentials> clientList) {
		this.clientList = clientList;
	}
	
	
	

}
