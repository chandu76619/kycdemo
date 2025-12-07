package com.starhub.ekyc.utils;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.constants.ApplicationConstants;

@Component
public class SignatureUtils {
	
	public static String generateSign(String appCode, String appSecret, String timestamp, String privateKey) throws Exception {
        String signData = genSignData(appCode, appSecret, timestamp);
        return sign(signData.getBytes("utf-8"), privateKey);
    }
	
	
	private static String genSignData(String appCode, String appSecret, String timestamp) {
        String responseType = "token";
        return appCode + ApplicationConstants.AND + appSecret + ApplicationConstants.AND + responseType + ApplicationConstants.AND + timestamp;
    }
	
	
	private static String sign(byte[] data, String privateKey) throws Exception {
        if (StringUtils.isBlank(privateKey)) {
            return StringUtils.EMPTY;
        }

        return sign(data, Base64.decodeBase64(privateKey), ApplicationConstants.ENCODING_BASE64, ApplicationConstants.SIGNATURE_ALGORITHM_MD5);
    }
	
	
	 private static String sign(byte[] data, byte[] privateKeyByte, String encodingType, String signatureAlgorithm)
	            throws Exception {
	        if (data == null || privateKeyByte == null) {
	            return StringUtils.EMPTY;
	        }

	        // generate private key
	        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(privateKeyByte);
	        KeyFactory keyFactory = KeyFactory.getInstance(ApplicationConstants.KEY_ALGORITHM);
	        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);

	        Signature signature = Signature.getInstance(signatureAlgorithm);
	        signature.initSign(privateKey);
	        signature.update(data);
	        if (ApplicationConstants.ENCODING_HEX.equals(encodingType)) {
	            return encodeByte2HexStr(signature.sign());
	        }

	        return Base64.encodeBase64String(signature.sign());
	    }
	 
	 
	 private static String encodeByte2HexStr(byte[] bytes) {
	        if (bytes == null) {
	            return null;
	        }

	        StringBuffer sb = new StringBuffer();
	        for (int i = 0; i < bytes.length; i++) {
	            String hex = Integer.toHexString(bytes[i] & 0xFF);
	            if (hex.length() == 1) {
	                hex = '0' + hex;
	            }
	            sb.append(hex.toUpperCase());
	        }

	        return sb.toString();
	    }

}
