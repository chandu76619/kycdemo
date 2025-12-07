package com.starhub.ekyc.config;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContextBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;


/**
 *  Rest Template configuration for fetching OCP Token
 */

@Configuration
public class RestConnectionConfig {

	@Bean	
	@Primary
	@Qualifier("restTemplateForToken")
	public RestTemplate restTemplateNoProxy() throws Exception{
		HttpComponentsClientHttpRequestFactory requestFactory = sfdcClientHttpRequestFactory();
		requestFactory.setHttpClient(getHttpNonProxyClient());
		BufferingClientHttpRequestFactory bufferingRequestFactory = new BufferingClientHttpRequestFactory(requestFactory);
		RestTemplate restTemplate = new RestTemplate(bufferingRequestFactory);

		return restTemplate;
	}
	
	@Bean
	@Qualifier("trustRestTemplet")
	public RestTemplate shRestTemplet() {
		BufferingClientHttpRequestFactory requestFactory = clientHttpRequestFactoryTrust();
		RestTemplate restTemplate = new RestTemplate(requestFactory);
		return restTemplate;
	}
	
	public BufferingClientHttpRequestFactory clientHttpRequestFactoryTrust() {
		HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();
		requestFactory.setHttpClient(getHttpClient());
		BufferingClientHttpRequestFactory bufferingRequestFactory = new BufferingClientHttpRequestFactory(
				requestFactory);

		return bufferingRequestFactory;
	}
	
	public HttpClient getHttpClient() { 
		SSLContextBuilder builder = new SSLContextBuilder();
		try {
			builder.loadTrustMaterial(null, new TrustAllStrategy());
		} catch (NoSuchAlgorithmException | KeyStoreException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		builder.useProtocol("TLSv1.2");
		SSLConnectionSocketFactory sslsf= null;
		try {
			sslsf = new SSLConnectionSocketFactory(builder.build(),NoopHostnameVerifier.INSTANCE);
		} catch (KeyManagementException | NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
	            .register("http", new PlainConnectionSocketFactory())
	            .register("https", sslsf)
	            .build();
		
		
		PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(registry);
		
		RequestConfig requestConfig = RequestConfig.custom()
					.setConnectTimeout(30000).setSocketTimeout(30000)
	                .setConnectionRequestTimeout(30000)
	                .build();
	
		
		HttpClientBuilder clientBuilder = HttpClientBuilder.create();
		//clientBuilder.setProxy(new HttpHost("proxy.starhubsg.sh.inc", 8080));
		clientBuilder.setConnectionManager(cm);
		
		clientBuilder.setDefaultRequestConfig(requestConfig);
		
		CloseableHttpClient httpClient = clientBuilder.build();
		
	    return httpClient; 
	}
	
	@Bean
	public HttpComponentsClientHttpRequestFactory sfdcClientHttpRequestFactory() {
		return new HttpComponentsClientHttpRequestFactory();
	}
	
	@Bean
	public HttpClient getHttpNonProxyClient() throws Exception { 
		SSLContextBuilder builder = new SSLContextBuilder();
		//TODO: Trusting all certificates. Remove once the certificate is set to a valid one. 
		builder.loadTrustMaterial(null, new TrustAllStrategy());
		builder.useProtocol("TLSv1.2");
		SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(builder.build());

		Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
				.register("http", new PlainConnectionSocketFactory())
				.register("https", sslsf)
				.build();

		PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(registry);
		cm.setMaxTotal(100);

		RequestConfig config = RequestConfig.custom()				
				.setConnectTimeout(15000).setSocketTimeout(15000)
				.setConnectionRequestTimeout(15000)
				.build();

		CloseableHttpClient httpClient = HttpClients.custom()				
				.setConnectionManager(cm)
				.setDefaultRequestConfig(config).build();


		return httpClient; 
	}
	
}
