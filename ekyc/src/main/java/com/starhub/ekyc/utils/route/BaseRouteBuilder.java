package com.starhub.ekyc.utils.route;

import java.util.ArrayList;
import java.util.List;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.model.rest.RestOperationParamDefinition;
import org.apache.camel.model.rest.RestParamType;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.exception.CustomExceptionRouteBuilder;





@Component
public class BaseRouteBuilder extends CustomExceptionRouteBuilder {

    private List<RestOperationParamDefinition> paramDefinitions = new ArrayList<>();
    private RestOperationParamDefinition headerTransactionId = new RestOperationParamDefinition();
 

    /**
     * Base configure. Should run (using super.configure) before any routing logic.
     *
     * @throws Exception
     */
    @Override
    public void configure() throws Exception {
        super.configure();



        // attempt 1 - interception
        intercept()
                .when(exchangeProperty(ApplicationConstants.CAMEL_PROPERTY_APINAME).isNotNull())
                .process(requestIn())
                .process(exchange -> {
                    exchange.setProperty(ApplicationConstants.CAMEL_PROPERTY_APINAME, null);
                }); // set to null

      
		/*
		 * onCompletion() .process(exchange -> {log.info("" +
		 * exchange.getProperties());log.info("" + exchange.getIn().getHeaders());})
		 * .process(requestOut()) .log(LoggingLevel.INFO,
		 * "Response Body: [${in.body}]");
		 */
		 
		 
    }

    /**
     * Set API Name for api code. Mandatory in all restful routes. Not implementing this will result in incorrect logging!
     *
     * @param apiName
     * @return Processor
     */
    protected Processor setApiNameViaProcess(String apiName) {
        Processor processor = new Processor() {
            @Override
            public void process(Exchange exchange) throws Exception {
                exchange.setProperty(ApplicationConstants.CAMEL_PROPERTY_APINAME, apiName);
            }
        };

        return processor;
    }
    
    /**
     * Start Request here. Calls the parent implementation in ExceptionRouteBuilder
     *
     * @return Processor
     */
    @Override
    protected Processor requestIn() {
        return super.requestIn();
    }

    /**
     * End Request here. Calls the parent implementation in ExceptionRouteBuilder
     *
     * @return Processor
     */
    @Override
    protected Processor requestOut() {
        return super.requestOut();
    }




    /**
     * Get all param definitions
     *
     * @return
     */
    public List<RestOperationParamDefinition> getParamDefinitions() {
        return paramDefinitions;
    }

    /**
     * Initialise definitions for all params, which typically should only be headers.
     */
    private void initializeAllParams() {

        headerTransactionId.name("TransactionId");
        headerTransactionId.setType(RestParamType.header);
        headerTransactionId.setRequired(true);

        paramDefinitions.add(headerTransactionId);
    }
 


}
