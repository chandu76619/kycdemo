package com.starhub.ekyc.exception;

import org.apache.camel.BeanInject;
import org.apache.camel.LoggingLevel;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.exception.processor.EKYCExceptionProcessor;




public class CustomExceptionRouteBuilder  extends com.starhub.ekyc.utils.route.ExceptionRouteBuilder {
	
	@BeanInject
	EKYCExceptionProcessor ekycExceptionProcessor;
	
	 @Override
	    public void configure() throws Exception{
	        super.configure();
	        
	        onException(Exception.class).log(LoggingLevel.ERROR,
	      		  ApplicationConstants.EXCEPTION_LOG).handled(true).process(setExceptionLogging(Exception.class))
	      		  .process(ekycExceptionProcessor::process).log("${body}");
	      		  
	      		  onException(EKYCCommonException.class).log(LoggingLevel.ERROR,
	      		  ApplicationConstants.EXCEPTION_LOG).handled(true).process(setExceptionLogging(EKYCCommonException.class))
	      		  .process(ekycExceptionProcessor::processEKYCOrderException).log("${body}");
	      		  
	      		  
	 }
}
