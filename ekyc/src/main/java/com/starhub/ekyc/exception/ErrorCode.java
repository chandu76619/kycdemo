package com.starhub.ekyc.exception;


import java.util.HashMap;
import java.util.Map;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.model.response.ErrorResponse;



public enum ErrorCode {
	
	BAD_REQUEST(400) {
		@Override
		public ErrorResponse getErrorResponse(String errorId) {
			return new ErrorResponse(errorId, ApplicationConstants.ERROR_CODE_8005, ApplicationConstants.REQUEST_VALIDATION_FAILURE);
		}
	},
	UNAUTHORIZED(401) {
		@Override
		public ErrorResponse getErrorResponse(String errorId) {
			return new ErrorResponse(errorId, ApplicationConstants.ERROR_CODE_8002, ApplicationConstants.UNAUTHORIZED);
		}
	},
	FORBIDDEN(403) {
		@Override
		public ErrorResponse getErrorResponse(String errorId) {
			return new ErrorResponse(errorId, ApplicationConstants.ERROR_CODE_8003, ApplicationConstants.FORBIDDEN);
		}
	},
	PAGE_NOT_FOUND(404) {
		@Override
		public ErrorResponse getErrorResponse(String errorId) {
			return new ErrorResponse(errorId, ApplicationConstants.ERROR_CODE_8160, ApplicationConstants.NO_RECORD_FOUND);
		}
	},
	INTERNAL_SERVER_ERROR(500) {
		@Override
		public ErrorResponse getErrorResponse(String errorId) {
			return new ErrorResponse(errorId, ApplicationConstants.ERROR_CODE_8006, ApplicationConstants.BACKEND_TECHNICAL_ERROR);
		}
	},
	BAD_GATEWAY(502) {
		@Override
		public ErrorResponse getErrorResponse(String errorId) {
			return new ErrorResponse(errorId, ApplicationConstants.ERROR_CODE_8001, ApplicationConstants.BACKEND_NOT_AVAILABLE);
		}
	},
	SERVICE_UNAVAILABLE(503) {
		@Override
		public ErrorResponse getErrorResponse(String errorId) {
			return new ErrorResponse(errorId, ApplicationConstants.ERROR_CODE_8004, ApplicationConstants.BACKEND_TIMEOUT);
		}
	};



	private final int code;

	public int getCode() {
		return code;
	}
	
	private static Map<Integer, Object> map = new HashMap<>();

	private ErrorCode(int code) {
		this.code = code;
	}
	
	static {
		for (ErrorCode errCode : ErrorCode.values()) {
			map.put(errCode.code, errCode);
		}
	}
	
	public static ErrorCode valueOf(int code) {
		return (ErrorCode) map.get(code);	
	}
	
	public abstract ErrorResponse getErrorResponse(String errorId);

}