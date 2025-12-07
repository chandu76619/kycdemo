package com.starhub.ekyc.constants;

public class ApplicationConstants {

	public static final String PROPERTY_NAME_TOKEN = "OCPToken";
	public static final String TOKEN_EXPIRY_TIME = "TokenExpiryTime";

	public static final String EXCEPTION_LOG = "Exception occurred: ${exception}";
	
	public static final String POST="POST";
	public static final String GET="GET";
	public static final String AUTHORIZATION="Authorization"; 
	public static final String SUCCESSFUL ="Successful";
	public static final String SUCCESSFUL_CODE ="200";
	public static final String SUCCESSFUL_desc ="saved successfully";

	// logging constants
	public static final String LOG_ACTION_COMMON_API_REQUEST = "COM_REQUEST  ";
	public static final String LOG_ACTION_COMMON_API_RESPONSE = "COM_RESPONSE ";
	public static final String LOG_ACTION_COMMON_API_PROCESS = "COM_PROCESS  ";
	public static final String LOG_ACTION_COMMON_API_EXCEPTION = "COM_EXCEPTION";

	public static final String CAMEL_HEADER_STARTTIME = "startTime";
	public static final String CORRELATION_ID_LOG_VAR_NAME = "correlationId";
	public static final String CAMEL_REST_HEADER_TRX_ID = "TransactionId";
	public static final String CAMEL_PROPERTY_APINAME = "apiName";
	public static final String ERROR_LOG_CODE_PREFIX = "CMN";
	public static final String EKYC_EXCEPTION_LOG="Exception Occured | Exception Message: ";


	public static final String ERROR_CODE_8001="OCP8001";
	public static final String ERROR_CODE_8002="OCP8002";
	public static final String ERROR_CODE_8003="OCP8003";
	public static final String ERROR_CODE_8004="OCP8004";
	public static final String ERROR_CODE_8005="OCP8005";
	public static final String ERROR_CODE_8006="OCP8006";
	public static final String ERROR_CODE_8160="OCP8160";

	public static final String UNAUTHORIZED="Unauthorized ";
	public static final String REQUEST_VALIDATION_FAILURE="Request Validation Failure";
	public static final String BACKEND_TIMEOUT="Backend Timeout";
	public static final String FORBIDDEN="Forbidden";
	public static final String NO_RECORD_FOUND="No Record Found";
	public static final String BACKEND_TECHNICAL_ERROR="Backend Technical Error";
	public static final String BACKEND_NOT_AVAILABLE="Backend Not Available";
	public static final String ERR_RES_JUMIO="Error response from the JUMIO";
	
	public static final String ENCODING_BASE64 = "BASE64";
	public static final String AND = "&";
	public static final String SIGNATURE_ALGORITHM_MD5 = "MD5withRSA";
	public static final String ENCODING_HEX = "HEX";
	public static final String KEY_ALGORITHM = "RSA";
	
	public static final String NEW_ORDER_TYPE="new order";
	public static final String REVISE_NEW_ORDER_TYPE="new order";
	public static final String UPDATE_ORDER_TYPE="order update";
	public static final String TECH_PARAM_ORDER_TYPE = "tech param";
    public static final String ORDER_STATUS_NEW="NEW";
	public static final String SUBSCRIBER_STATUS_ACTIVE="active";
    public static final String ORDER_STATUS_SUBMITTED="submitted";
    public static final String ORDER_STATUS_RECEIVED="received";
    public static final String REQUEST_SOURCE="IS_Source";
    public static final String SOURCE_DSE="dse";
    public static final String REQUEST_PLAN="IS_Plan";
    public static final String ORDER_STATUS_SENT="sent";
    public static final String DSE_NEWORDER_REQUEST="DSE_NEWORDER_REQUEST";
	public static final String COMPLETED_ORDER_TYPE="completed";
    
    public static final String APPCODE="DSE_APPCODE";
    public static final String APPSECRET="DSE_APPSECRET";
    public static final String RESPONSETYPE="DSE_RESPONSETYPE";
    public static final String PRIVATEKEY="DSE_PRIVATEKEY";
    public static final String DSE_TOKEN_URL="DSE_TOKEN_URL";
    
    public static final String GRANTTYPE="ISOTON_GRANTTYPE";
    public static final String CLIENTID="ISOTON_CLIENTID";
    public static final String CLIENTSECRET="ISOTON_CLIENTSECRET";
    public static final String ISOTON_TOKEN_URL="ISOTON_TOKEN_URL";
    
    public static final String DSE_AUTHHEADER_USERNAME="DSE_USERNAME";
    public static final String DSE_TOKEN="DSE_Token";
	public static final String JUMIO_TOKEN = "JUMIO_TOKEN";
	public static final String ACCOUNT_STATUS = "ACCOUNT_STATUS";
	public static final String API_STAGE = "API_STAGE";
	public static final String REQUEST_INITIATED = "REQUEST_INITIATED";
	public static final String RESPONSE_RECEIVED = "RESPONSE_RECEIVED";
	public static final String ACCOUNT_RECORD_ID = "ACCOUNT_RECORD_ID";
	public static final String TRANSACTION_ID = "TransactionId";
	public static final String  ACCOUNT_ID="accountId";
	public static final String  WORKFLOWEXECUTION_ID="workflowExecutionId";
	public static final String CALLBACK_RESPONSE = "CALLBACK_RESPONSE";
	public static final String SOURCE_JUMIO = "JUMIO";
	public static final String CALLBACK_REQUEST = "CALLBACK_REQUEST";
	public static final String API_EKYC_01 = "API-REST-EKYC-01";
	public static final String API_EKYC_02 = "API-REST-EKYC-02";
	public static final String API_EKYC_03 = "API-REST-EKYC-03";
	public static final String API_EKYC_04 = "API-REST-EKYC-04";
	public static final String API_EKYC_05 = "API-REST-EKYC-05";
	public static final String API_EKYC_06 = "API-REST-EKYC-06";
	public static final String WF_STATUS_URL = "WF_STATUS_URL";
	public static final String WF_STATUS = "WF_STATUS";
	public static final String WF_RESULTS_URL = "WF_RESULTS_URL";
	public static final String WF_RESULT_STATUS = "WF_RESULT_STATUS";
	public static final String WF_API_NAME = "API-REST-EKYC-";
	public static final String WF_GENERATE_PDF_URL = "WF_GENERATE_PDF_URL";
	public static final String PRE_SIGNED_URL = "PRE_SIGNED_URL";
	public static final String SOURCE_OCP = "OCP";
	public static final String DOCUMENT_ENDPOINT = "DOCUMENT_EP";
	//public static final String DOCUMENT_RESPONSE_MESSAGE = "{0} retrieved successfully";
	public static final String DOCUMENT_RESPONSE_MESSAGE = "{0} document retrieved successfully";
	public static final String WORKFLOWEXECUTION_STATUS = "WORKFLOWEXECUTION_STATUS";
	public static final String WORKFLOWRESULT_REQUEST = "WORKFLOWRESULT_REQUEST";
	public static final String WORKFLOWDOCUMENT_TRANSACTIONID = "WORKFLOWDOCUMENT_TRANSACTIONID";
	public static final String MIME_TYPE_IMAGE = "image/jpeg";
	public static final String MIME_TYPE_PDF = "application/pdf";
	public static final String CLIENT_INFO="CLIENT_INFO";
	public static final String IS_CALLBACK_ENABLED = "IS_CALLBACK_ENABLED";
	public static final String CLIENT_DOCUMENTS = "CLIENT_DOCUMENTS";
	public static final String CLIENT_ENDPOINT = "CLIENT_ENDPOINT";
	public static final String CATEGORY_TYPE_PDF = "PDF";

	public static final String DOCUMENT_DOWNLOAD_URL = "/workflow-document-download/{accountId}/credentials/{workflowExecutionId}/pdf";
	public static final String DOWNLOAD_APP_NAME = "WorkFlow Document Download";
	public static final String DOWNLOAD_DOCUMENT_ENDPOINT = "DOWNLOAD_DOC_URL";
	public static final String INPUT_VALUE_MANDATORY = "Validation Failure at openshift system. Input Value is Mandatory";
	public static final String CATEGORY_TYPE = "categoryType";
public static final String Featch_Details_byid="/account/{accountId}";
	public static final String CREATE_ACCOUNT_="/account";
    public static final String CREATE_ACCOUNT_ROUTE="/account-creation";
    public static final String CREATE_ACCOUNT_ID="Create Account";
	public static final String IS_CALLBACK_DONE = "IS_CALLBACK_DONE";
	public static final String WORKFLOWEXECUTION_RESULT = "WORKFLOWEXECUTION_RESULT";
	public static final String WORKFLOW_CALLBACK_ROUTE="/workflow-callback";
	public static final String WORKFLOW_CALLBACK_ID="jumio call back";
	public static final String WORKFLOW_RESULT_ROUTE="/workflow-results";
	public static final String PROCESS_PENDING_ACCOUNTS = "/processPendingAccounts";
	public static final String PROCESS_PENDING_ACCOUNTS_ID = "Process Pending Accounts";
public static final String workflow="/workflow/status";
	public static final String WORKFLOW_RESULT_ID="Workflow Execution Results";
	
	public static final String JUMIO_TOKEN_NOT_FOUND ="token not found in jumio authorisation api response";
	public static final String JUMIO_TOKEN_EXCEPTION_MESS="Getting error while fetching JUMIO token -";
	public static final String JUMIO_REQUEST="Jumio Request ::  ${body}";
	public static final String JUMIO_HEADER="Jumio Headers :: ${headers}";
	public static final String CLIENT_HEADER="Client Headers :: ${headers}";
	public static final String CLIENT_REQUEST="Client Request ::  ${body}";
	public static final String MDC_SET = "SET";
	public static final String MDC_GET = "GET";
	public static final String WORKFLOWEXECUTION_STATUS_INITIATED = "INITIATED";
	public static final String CALLBACK_EXPIRY_MINS ="ekyc.callback.expiry.mins";
	public static final String AXWAY_REDIRECT_CODE = "x-status-code";
	public static final String SOURCE = "source";
	public static final String CLIENT_CALLBACK_REQUEST = "CLIENT_CALLBACK_REQUEST";

}
