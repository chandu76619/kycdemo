package com.starhub.ekyc.config.route;

import java.security.cert.X509Certificate;

import javax.net.ssl.X509TrustManager;

import org.apache.camel.component.http.HttpClientConfigurer;
import org.apache.camel.component.http.HttpComponent;
import org.apache.camel.support.jsse.SSLContextClientParameters;
import org.apache.camel.support.jsse.SSLContextParameters;
import org.apache.camel.support.jsse.TrustManagersParameters;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContextBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CamelSSLConfig {
    
    @Bean
    public SSLContextParameters sslContextParameters() throws Exception {
        // Create SSL Context Parameters
        SSLContextParameters sslContextParameters = new SSLContextParameters();
        
        // Set Trust Managers
        TrustManagersParameters trustManagers = new TrustManagersParameters();
        trustManagers.setTrustManager(new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) {}
            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) {}
            @Override
            public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
        });
        sslContextParameters.setTrustManagers(trustManagers);
        
        // Set Client Parameters
        SSLContextClientParameters clientParameters = new SSLContextClientParameters();
        sslContextParameters.setClientParameters(clientParameters);
        
        return sslContextParameters;
    }
    
    @Bean
    public HttpComponent httpComponent(SSLContextParameters sslContextParameters) throws Exception {
        HttpComponent httpComponent = new HttpComponent();
        
        // Create SSL Context and Socket Factory
        SSLContextBuilder builder = new SSLContextBuilder();
        builder.loadTrustMaterial(null, (TrustStrategy) (chain, authType) -> true);
        SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(
            builder.build(),
            new String[]{"TLSv1.2"},
            null,
            NoopHostnameVerifier.INSTANCE
        );
        
        // Create Registry
        Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
            .register("http", PlainConnectionSocketFactory.getSocketFactory())
            .register("https", sslsf)
            .build();
        
        // Create HttpClientConfigurer with correct method signature
        httpComponent.setHttpClientConfigurer(new HttpClientConfigurer() {
            @Override
            public void configureHttpClient(HttpClientBuilder builder) {
                // Use Connection Manager with Registry
                PoolingHttpClientConnectionManager connectionManager = 
                    new PoolingHttpClientConnectionManager(registry);
                connectionManager.setMaxTotal(100);
                connectionManager.setDefaultMaxPerRoute(20);
                
                RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(15000)
                    .setSocketTimeout(15000)
                    .setConnectionRequestTimeout(15000)
                    .build();
                
                builder.setConnectionManager(connectionManager)
                       .setDefaultRequestConfig(requestConfig);
            }
        });
        
        httpComponent.setSslContextParameters(sslContextParameters);
        
        return httpComponent;
    }
}