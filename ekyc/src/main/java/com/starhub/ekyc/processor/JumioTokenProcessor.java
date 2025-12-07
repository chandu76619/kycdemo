package com.starhub.ekyc.processor;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.codehaus.jettison.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.nimbusds.jose.util.StandardCharset;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.utils.SignatureUtils;

import lombok.extern.slf4j.Slf4j;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Slf4j
@Component
public class JumioTokenProcessor implements Processor {

	@Autowired
	private Environment env;

	String authToken;

	Date expiresAt;

	@Autowired
	RestTemplate restTemplate;

	@Override
	public void process(Exchange exchange) throws Exception {

		if (ObjectUtils.isEmpty(authToken)) {
			authToken = fetchToken();
		} else {
			// DecodedJWT jwt = JWT.decode(authToken);
			if (expiresAt.before(new Date())) {
				log.info("Token Expired!! Fetching new Token Value");
				authToken = fetchToken();

			}
		}
		exchange.setProperty(ApplicationConstants.JUMIO_TOKEN, authToken);
	}

	public String fetchToken() throws Exception {

		String token = null;
		Date dt = new Date();

		try {

			String clientId = env.getProperty("JUMIO.CLIENTID").trim();
			String clientSecret = env.getProperty("JUMIO.CLIENTSECRET").trim();
			String tokenUrl = env.getProperty("JUMIOTOKEN_URL").trim();

			String auth = clientId + ":" + clientSecret;
			String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
			String result = null;

			
			HttpPost post = new HttpPost(URI.create(tokenUrl));
			post.setHeader("Authorization", "Basic " + encodedAuth);
			post.setHeader("Accept", "application/json");
			post.setHeader("Content-Type", "application/x-www-form-urlencoded");


			List<NameValuePair> params = new ArrayList<>();
			params.add(new BasicNameValuePair("grant_type", "client_credentials"));
			post.setEntity(new UrlEncodedFormEntity(params, StandardCharsets.UTF_8));

			try (CloseableHttpClient client = HttpClients.createDefault();
					CloseableHttpResponse response = client.execute(post)) {

				result = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
				log.info("Token Response: " + result);
			}

			if (result != null) {

				JSONObject dataObject = new JSONObject(result);
				if (dataObject.getString("access_token") != null) {
					token = dataObject.getString("access_token");
					expiresAt = new Date(dt.getTime() + (dataObject.getLong("expires_in") * 1000L));
				} else
					throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR,
							"token not found in jumio authorisation api response");

			}

		} catch (Exception ex) {
			throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR,
					"Getting error while fetching JUMIO token -" + ex.getMessage());
		}
		return token;

	}

}
