package com.demo;

import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class EncDecD2d {
	
    private static final String key = "53a7672d6ebd8ec6";
    private static final String initVector = "encryptionIntVec";
    
    private static String iv =  "ABC123456789qwer";//  "ABC123456789qwer";
	
	public static void main(String[] args) {
		String secretKey = "1836204826394167";
		String res = "{\r\n" + 
				"    \"MessageType\": \"1200\",\r\n" + 
				"    \"ProcCode\": \"ORP001\",\r\n" + 
				"    \"requestId\": \"3453\",\r\n" + 
				"    \"requestType\": \"DWHQUERY\",\r\n" + 
				"    \"channelId\": \"WEB\",\r\n" + 
				"    \"clientId\": \"IUK\",\r\n" + 
				"    \"groupId\": \"IUK\",\r\n" + 
				"    \"sessionId\": \"5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk\",\r\n" + 
				"    \"ipAddress\": \"127.0.0.1\",\r\n" + 
				"    \"queryName\": \"DWH_M2I_CUSTCATEGORYMASTER\",\r\n" + 
				"    \"fromDate\": \"20-04-2022\",\r\n" + 
				"    \"toDate\": \"25-04-2022\"\r\n" + 
				"}";
		// TODO Auto-generated method stub
		try {
			//System.out.println(decrypt_data("xbZ71niDS60HFtdGZS2U0g==",secretKey));
			
			//System.out.println("decrypt ribtoken : "+decrypt("B1UiHW3HH1O956FY7ifexQ=="));
			//System.out.println("decrypt ribuser : "+decrypt("tAQQpckupZvBE5zaZS33dQ=="));
			
				//System.out.println("encrypted value :"+encrypt("ABCD","123","abc"));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		
	}
	
	public String encrypt(byte[] plainText, byte[] key, byte[] iv) 
	{
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] thedigest = md.digest(key);
			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
			GCMParameterSpec paramSpec = new GCMParameterSpec(16 * 8, iv);
			//Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
			//cipher.init(Cipher.ENCRYPT_MODE, skey, new IvParameterSpec(iv));
			cipher.init(Cipher.ENCRYPT_MODE, skey, paramSpec);
			byte[] cipherText = new byte[cipher.getOutputSize(plainText.length)];
			int ctLength = cipher.update(plainText, 0, plainText.length, cipherText, 0);
			cipher.doFinal(cipherText, ctLength);

			return Base64.getEncoder().encodeToString(cipherText);

		} catch (Exception e) {
			throw new RuntimeException("Error encrypting text");
		}
	}
	
	public String decrypt(byte[] encryptedText, byte[] key, byte[] iv) 
	{
		try {
			
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] thedigest = md.digest(key);
            SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
            
            GCMParameterSpec paramSpec = new GCMParameterSpec(16 * 8, iv);
            //Cipher dcipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            Cipher dcipher = Cipher.getInstance("AES/GCM/NoPadding");
            //dcipher.init(Cipher.DECRYPT_MODE, skey, new IvParameterSpec(iv));
            dcipher.init(Cipher.DECRYPT_MODE, skey, paramSpec);
            byte[] clearbyte = dcipher.doFinal(Base64.getDecoder().decode(encryptedText));
            
            return new String(clearbyte);
		} catch (Exception e) {
			//Logger.log("Error in decrypt() : ", "SymmetricEncryptionDecryption.java", "SymmetricEncryptionDecryption", e, Logger.CRITICAL);
			throw new RuntimeException("Error decrypting text");
		}
	}

}
