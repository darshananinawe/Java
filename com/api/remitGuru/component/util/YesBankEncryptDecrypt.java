package com.api.remitGuru.component.util;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class YesBankEncryptDecrypt {
	
	private SecureRandom secureRandom = new SecureRandom();
	byte[] iv; // NEVER REUSE THIS IV WITH SAME KEY
	byte[] key;
	private String TRANSPURE_PUBLIC_KEY;
	private String MY_PRIVATE_KEY;
	

	public YesBankEncryptDecrypt() {
       this.iv =  getIntializationVector();
       this.key = getRandomSecretKey();
       this.TRANSPURE_PUBLIC_KEY =  "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAyRrD3Tsbp38OtjOi3pGPfM4fwO1EKLQIaHDdW6rYTXzC/mVhpuYTEhW4liSaBz2C9KRYXr934IpgijV3kYjYeoHTbx1caRZpnpsxtN39new4YKTIOfWDMT6hlN5wIHBxN0+QZS/cttboT/fGT6jvBMP+/oJWbEoHnKErS6dsydcfzF2FW9bfKfGMdDFRejam69nsIz0IZxVSEEzWS8XE1ndnDkbHouyIiBRSCh26ss9owOEeqGXxif5x7goq6uppUYCXNQWFjPhgLwwY8pUm/1tYMX4HdD1cRpTx8G60z/W+KEH5tKfzcrfyuHWsw6R2VV1qN6V3l6/GnjnQjWWDfQIDAQAB";
       this.MY_PRIVATE_KEY = "MIIEowIBAAKCAQEAtqQ/20Llf+uKp3IOXqwadm6lUrVncC/+RcybekywOqI388LC2pWec5+HkijFleB/ehkOYcLpCRvoYmsMTwAPNwuA1qheRUS4bYSkRpaflUzdJE9gKcbyiQDQmdzaX0CgI13qDpGk0YALni6nHKe8xnzndTwVc6KDrQkbFLlQKydx+x6x22dZCLY5O2N3xLowyRsV2HGhJGZLI3bHfy1Q25QkAXjqPWHAlOKEzPprO67hjqAI7c55PB6HMEFFjMpJ7rGAaybgHJsgDRcL1cJMlByKOMx9RRhAZFyyBgQILuSZxce6lUvYtuJAFKLHOleIPLnamTL6WmKS9EBySqj8gQIDAQABAoIBAHAo0aYeoL07snw9yKFO4zlTnWb7S7hTYL0Qd3JVYeu/7shdFDgTpaivkRuquhveL6qVdIWIon8bikvWHUruaGmPQOGRp8K1/uQSjqdinEGdYDiKHi3JpOuJepDiVaAlGbJeW/vyaNrW3UuYrrskLwNddO5DpZDLfj1m2CCT5K16lAgKsU8ybuAJzU+yiH+k+VZW17BWvv4Y9NoGdx/927E2/2hXtFTqNCyfJ4TPs72VWjfOWiX3ghfK0ZRluVnfDjxaYH7gSpH5vwE2NtiAacxBY0DLd81Irt/4AOBu3uU5D0y/WWkKJCTUg8JzF7cztxa32UT14vQkrMNwD4hbCAECgYEA3zf7mByINeY0anl25xyCG6E4b7AM1rA2kDjY5EureiND86W3dmltRpBSa0xeVBnlBAkFUIuXsVrzvaanh7fp5KHhvs6pBu09nX3Qazv97Utv85djRkZ+2yjXdWuYFP4n4Al6ScdJRO9TUaD6tFH/HQSUJ/0j+4Qw+zshNbXPrSECgYEA0XbARPMLkur8KC6U5e4QnQ3UfVN+Bbgbtnhntf90ycmv0H3OBGtndjIv+RztTXVdEfDe4jx4gEKvtU1azv7rXHZRmhbrutEEyD5OjXmsvvkEA/XNdWCUQT0N4DPIu+nqWuvnOGTa1vT7ya4EwDba4O5XpLZY28m90aHCdqDRA2ECgYAiXrFbo5EJk4+gkWFQhqA19uYEtHvVlr5gCJDE3i3iGYn9+xc7oVIVGmXGZbTkiDQuIeFynHvX8CQ1oHKNQDFAZfinc5StH1xsYpHz4QHhRstPG5FKodIolqpORyncmaG0KmFs+MV8WsleeUYA+9snMaxKV/zxXlJYbKtZZMw8YQKBgHctQaf5QRSObnnORxmrofg57jSAVKucXOgtCZUbi69j+Yx+h8Er+undFD6AnuP7asDSc331Ofp/9skJAinUEMXC7Brn/6eDVV05VihYmljuBcLbD9NA6BlWS5bM3+FK7fRdVGlZuMmlCb1uLXXPwClKcsNcnKIw3rdved1VEpcBAoGBAMCnooODntx3aLx6MdSQDxyKVsnAuv4MtDvh6uhr+4T5IGfUDUprS51phsYv2eK/G3ez2+XJBuyZE8QdtFvQ2Yh5ffoUeiFlRt9kUt2OuEuCeMWc7kHXHY2gKeCXvzU5ETrRWIBSBuNx70doAwRJkWjQEjhpQ7VSPPHGowu0HPRv";
    }
	
	private byte[] getRandomSecretKey() {

		key = new byte[32];
		secureRandom.nextBytes(key);
		return key;
	}

	private byte[] getIntializationVector() {

		iv = new byte[12];
		secureRandom.nextBytes(iv);
		return iv;
	}
	
	public String encryptData(String data)
	{
		String encData = "";
		
		try
		{
			AsymmetricEncryptionDecryption rsa = new AsymmetricEncryptionDecryption();
			SymmetricEncryptionDecryption gcm = new SymmetricEncryptionDecryption();
			
			//String TRANSPURE_PUBLIC_KEY = "";
			//String MY_PRIVATE_KEY = "";
			
			String partnerid=  "MSTRCD";
			
			Logger.log("\nplain data :"+data, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
		
			Logger.log("\nkey : "+key+ " iv :"+iv+" partnerid :"+partnerid, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
			
			String encryptedKey = rsa.encryptRSA(key,TRANSPURE_PUBLIC_KEY); 
			String encryptedIv = rsa.encryptRSA(iv,TRANSPURE_PUBLIC_KEY); 
			String encryptedPartnerId = rsa.encryptRSA(partnerid.getBytes(),TRANSPURE_PUBLIC_KEY);  
	
			Logger.log("\nencryptedKey : "+encryptedKey+ " encryptedIv :"+encryptedIv+ " encryptedPartnerId :"+ encryptedPartnerId, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
			
			String encBody = "";
			
			encBody = gcm.encryptGCM(data.getBytes(), key, iv);
	
			Logger.log("\nenc data :"+encBody, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
			
			String ciperText = "data="+encBody+"&iv="+encryptedIv+"&key="+encryptedKey+"&partnerid="+encryptedPartnerId;
	
			String encryptedSign = rsa.encryptSignRSA(ciperText,MY_PRIVATE_KEY);
	
			Logger.log("\nencryptedSign :"+encryptedSign, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
	
			String finalMessage = "RSA.data="+encBody+"&iv="+encryptedIv+"&key="+encryptedKey+"&partnerid="+encryptedPartnerId+"."+encryptedSign;
			
			Logger.log("\nfinalMessage :"+finalMessage, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
			
			encData = finalMessage;
		}
		catch(Throwable t)
		{
			encData = data;
			Logger.log("Error while decrypting data : "+data, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", t, Logger.CRITICAL);
		}
		return encData;
	}
	
	public String decryptData(String encData)
	{
		String decData = "";
		try
		{
			AsymmetricEncryptionDecryption rsa = new AsymmetricEncryptionDecryption();
			SymmetricEncryptionDecryption gcm = new SymmetricEncryptionDecryption();
			
			//String MY_PRIVATE_KEY = "";
			
			String arr [] = encData.split("\\.");
			
			String algo = arr[0];
			String cipertext = arr[1];
			String signature = arr[2];
			
			Logger.log("algo : "+algo+ " cipertext :"+cipertext+ " signature :"+ signature, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
				
			if(cipertext.indexOf("&") > -1)
			{
				String ciper [] = cipertext.split("&");
				String encPlainData = ciper[0].split("=")[1];
				String encIv = ciper[1].split("=")[1];
				String encKey = ciper[2].split("=")[1];
				String encPartnerId = ciper[3].split("=")[1];
				
				Logger.log("encIv : "+encIv+ " encKey :"+encKey+ " encKey :"+ encKey+ " encPlainData :"+encPlainData, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
				
				byte[] decIV = rsa.decryptRSAByte(encIv,MY_PRIVATE_KEY);
				byte[] decKey = rsa.decryptRSAByte(encKey,MY_PRIVATE_KEY);
				byte[] decPartnerId = rsa.decryptRSAByte(encPartnerId,MY_PRIVATE_KEY);
				
				/*Logger.log("decIV : "+decIV+ " decKey :"+decKey+ " decPartnerId :"+ decPartnerId, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);*/
				
				/*Logger.log("decIV length : "+decIV.length()+ " decKey length  :"+decKey.length()+ " decPartnerIdlength :"+ decPartnerId.length(), "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);*/
				
				byte[] encText =  encPlainData.getBytes(StandardCharsets.UTF_8);
				
				decData = new String(gcm.decryptGCM(encText, decKey, decIV).getBytes(),"UTF-8");
				
				Logger.log("decData : "+decData, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", null, Logger.INFO);
	
			}
		}
		catch(Throwable t)
		{
			decData = encData;
			Logger.log("Error while decrypting encData : "+encData, "YesBankEncryptDecrypt.java", "YesBankEncryptDecrypt", t, Logger.CRITICAL);
		}
		return decData;
	}

}
