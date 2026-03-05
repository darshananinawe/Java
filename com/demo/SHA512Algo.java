package com.demo;

import java.math.BigInteger;
import java.security.MessageDigest;

public class SHA512Algo {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String jsonString = "{{\"transaction_ref_number\" : \"353445454776767\", \"STATE\" : \"COMPLETED\", \"SUB_STATE\": \"CREDITED\"}123456}";

	       String strSHAValue =  generateSHA1HashValue(jsonString);
	       System.out.println("strSHAValue:"+strSHAValue);

	}
	
	public static String generateSHA1HashValue(String inputValue)
    {
        String sha1 = "";

        // With the java libraries
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            digest.reset();
            digest.update(inputValue.getBytes("utf8"));
            sha1 = String.format("%040x", new BigInteger(1, digest.digest()));
        } catch (Exception e){
            e.printStackTrace();
        }

        // With Apache commons
        sha1 = org.apache.commons.codec.digest.DigestUtils.sha1Hex( inputValue );

        //return sha1.toUpperCase();
        return sha1;
    }

}
