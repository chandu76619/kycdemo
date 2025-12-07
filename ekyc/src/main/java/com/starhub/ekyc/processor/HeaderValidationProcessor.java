package com.starhub.ekyc.processor;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;

import lombok.extern.slf4j.Slf4j;


/**
 * This class is explicitly for verifying if the required headers exist. For RESTful APIs only.
 * <br><br>
 * it's not currently in ExceptionRouteBuilder, which is due for a cleanup.
 */

@Slf4j
public class HeaderValidationProcessor implements Processor {

    @Override
    public void process(Exchange exchange) throws Exception {
        // scans all required headers
        if (null == exchange.getIn().getHeader(ApplicationConstants.CAMEL_REST_HEADER_TRX_ID)) {
          throw new EKYCCommonException(ErrorCode.BAD_REQUEST,"TransactionId empty!");
        }
    	}
		}
