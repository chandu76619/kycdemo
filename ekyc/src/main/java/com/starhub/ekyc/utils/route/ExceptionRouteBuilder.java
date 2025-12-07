package com.starhub.ekyc.utils.route;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.starhub.ekyc.constants.ApplicationConstants;



@Component
public class ExceptionRouteBuilder extends RouteBuilder {

	@Autowired
	private Environment env;

	@Override
	public void configure() throws Exception {
		// TODO Auto-generated method stub

	}

	/**
	 * Start Request here. Has a super implementation in BaseRouteBuilder
	 *
	 * @return Processor
	 */
	protected Processor requestIn() {
		Processor processor = new Processor() {

			@Override
			public void process(Exchange exchange) throws Exception {
				// MDC.put("ACTION", ApplicationConstants.LOG_ACTION_COMMON_API_REQUEST);
				 long startTime = System.currentTimeMillis();
				 exchange.setProperty(ApplicationConstants.CAMEL_HEADER_STARTTIME, startTime);
				
                String trxId = (String) exchange.getIn().getHeader(ApplicationConstants.CAMEL_REST_HEADER_TRX_ID);
                String apiCode = (String) exchange.getProperty(ApplicationConstants.CAMEL_PROPERTY_APINAME);
             
                exchange.setProperty(ApplicationConstants.CAMEL_REST_HEADER_TRX_ID, trxId);
                MDC.put("TRX_ID", StringUtils.isEmpty(trxId) ? constructDefaultUuid(apiCode) : trxId);
                MDC.put("API_CODE", StringUtils.isEmpty(apiCode) ? "" : apiCode);

                // if query params exist
                Object queryParam = exchange.getIn().getHeader(Exchange.HTTP_QUERY);
                if (null != queryParam && !StringUtils.isEmpty(queryParam.toString())) {
                    String queryParamString = queryParam.toString().replace("&", "]["); // split so that it's easier to differentiate
                   
                        log.info("Request Query Params: [{}]", URLDecoder.decode(queryParamString, StandardCharsets.UTF_8.toString()));
                    
                }
                // if path params exist, log the path
                Object pathParam = exchange.getIn().getHeader(Exchange.HTTP_PATH);
                if (null != pathParam && !StringUtils.isEmpty(pathParam.toString())) {
                        log.info("Request Path (Params): [{}]", pathParam); // senders must be aware that paths are UTF_8 encoded
                }
                // regardless of whether it exists, post the body
               
                    log.info("Request Body: [{}]", ((null != exchange.getIn().getBody()) ? exchange.getIn().getBody().toString() : ""));

                MDC.put("ACTION", ApplicationConstants.LOG_ACTION_COMMON_API_PROCESS);
			}

		};

		return processor;
	}

	/**
	 * End Request here. Has a super implementation in BaseRouteBuilder
	 *
	 * @return Processor
	 */
	protected Processor requestOut() {
		Processor processor = new Processor() {
			@Override
			public void process(Exchange exchange) throws Exception {
				RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
				HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
				Object startTimeObj = exchange.getProperty(ApplicationConstants.CAMEL_HEADER_STARTTIME);
				Long startTime = null;
				if (null != startTimeObj) {
					startTime = Long.valueOf((Long) startTimeObj);
				} else {
					log.warn("startTimeObj is null, defaulting to startTime = currentTime");
					startTime = System.currentTimeMillis();
				}

				// calculate responseTime
				Long totalTime = System.currentTimeMillis() - startTime;
				MDC.put("ACTION", ApplicationConstants.LOG_ACTION_COMMON_API_RESPONSE);
				MDC.put("RESPONSE_TIME", totalTime + "");
				
				if(!MDC.get("API_CODE").equalsIgnoreCase(ApplicationConstants.API_EKYC_04))
				 log.info("Response Body: [{}]", exchange.getIn().getBody());
			}
		};

		return processor;
	}

	/**
	 * Set processor for Exception Logging
	 *
	 * @param exception
	 * @return
	 */
	protected Processor setExceptionLogging(Class<? extends Exception> exception) {
		Processor processor = new Processor() {
			@Override
			public void process(Exchange exchange) throws Exception {
				Exception cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, exception);
				MDC.put("EXCEPTION", cause.getClass().getName());
				MDC.put("ACTION", ApplicationConstants.LOG_ACTION_COMMON_API_EXCEPTION);
			}
		};
		return processor;
	}



	/**
	 * Method to construct the default UUID for transaction ID. Best used for system
	 * related calls
	 *
	 * @param apiName
	 * @return
	 */
	protected String constructDefaultUuid(String apiName) {
		return apiName + "-" + UUID.randomUUID();
	}

	/**
	 * Adds API name to header
	 *
	 * @param apiName
	 */
	protected Processor addApiNameToHeader(String apiName) {
		Processor processor = new Processor() {
			@Override
			public void process(Exchange exchange) throws Exception {
				exchange.getIn().setHeader(ApplicationConstants.CAMEL_PROPERTY_APINAME, apiName);
			}
		};

		return processor;
	}

	/**
	 * Method to get the transactionId. Defaults to MDC value if trxId is not
	 * available.
	 *
	 * @param exchange
	 * @return
	 */
	protected String getTransactionId(Exchange exchange) {

		String transactionId = (String) exchange.getIn().getHeader(ApplicationConstants.CAMEL_REST_HEADER_TRX_ID);
		if (StringUtils.isEmpty(transactionId)) {
			// fallback = get the transactionId from the MDC
			transactionId = MDC.get("TRX_ID"); // This is the only surefire way to get TRX_ID without it being cleared
												// by something else
		}
		return transactionId;

	}
}
