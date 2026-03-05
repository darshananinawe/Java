package com.demo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.api.remitGuru.component.util.EnvProperties;


public class DWHENCDEC {
	
	private static String key =  "1000245126321457";
	private static String iv =  "ABC123456789qwer";


	public static void main(String[] args) {
		// TODO Auto-generated method stub
		DWHENCDEC dwhobj = new DWHENCDEC();
		String s = "{\r\n" + 
				"    \"requestId\": \"3453\",\r\n" + 
				"    \"requestType\": \"DWHQUERY\",\r\n" + 
				"    \"channelId\": \"WEB\",\r\n" + 
				"    \"clientId\": \"IUK\",\r\n" + 
				"    \"groupId\": \"IUK\",\r\n" + 
				"    \"sessionId\": \"5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk\",\r\n" + 
				"    \"ipAddress\": \"127.0.0.1\",\r\n" + 
				"    \"queryName\": \"DWH_REG_NOT_TXT\"\r\n" + 
				"}";
		byte[] req = s.getBytes();
		String encReq = dwhobj.encrypt(req);
		
		String a = "0VoYtcBaPW98LEE2LCp8LzLGY2gPUt7vaYddRConKotqSJk8D+wUFPl5hpN+zaOk+MsViNScnYITnh6ow8uB8Y6d5WLlJgHUX6Gkxbb2237KsCnzc+EHkTytuw44AdT0jUE2jcHAaaxtCLM1mf8XlifZz4NPoL09ZVhTIXhRs7oNxYA1g3Tr+KzFzCVt5pc0D6udik/QY6UiDDGQknAm5tMjQNKDseMwLX+0DEoPCU9CkKY2jyEliy9fUvuSmCQUX/ff30xzJoBdHYWLxAnAyxgun6/ssCPWJWsZ89nhmERHvJSYk7ocdtAllSUf7e0IMvAgWd4IOZd5b/RLL29EqrwujLIsbOfYVax+EJoUHRZt+4lfjzxuIFnMfXRPBO+vGHmwZoKV2nMh+VJHdjDe0raUCeef3iObmxOR0Q9826qHcUz9VDRCNu7Ln0muIkhRfgGlAyZxSgKtrYjIYAHEOfSgYuboZ5UQvZGBdlNqA1XSKjw8ZzXagfFFHsrIhmc3kC0s5B0XaXB5/CcolwYoVr/qsQ5vMbvHD6DV5M0/5LvmJ8bDQ0D2DGEEXaY3ccMlZRHYOuKXApoeegTtOQmXZkPPMG10+EBrl1ze1YR56u20VTfxGRPX0T6be4U3PRs0j3mayq79FJ+vVwZzY5imL5RzF2H0EeAUgutJ4wW0K0LiLpQ20kux4P7w3+tzQeOC51I4jsPz6Hlz2/qVcxFhgeOyR5x2Fmpjsc/e6FwAPQ9JA5mdaqQQSrSkusakOFem4BhddRebSPlRTbPIrUfNi6KScF/KKhEMysgOm6plGYlZsWBZNZuuHfRa/PBFNVuCtuGChwlHrOkMgDetNFYXnDxH+kovCDb0fZmtJi/LsBazWcOi7oWxVr2RGSaDO+fTSRfb29XUlXQjcyx7OuF1HEsXiiZrYqVp1sKZE7HyRFYXLnTZPqMnR6YeebNRjtGw1lXcZGWA7f5D7ePqYqPWwApJEyU0WdiZU4zaGqjAhvSVeMmutlW1LVLniu5bWErxltprWl3b3qg/V8xJKJxkUsz9VxkRXVMjCm692gBMYnBF1rxvx81C8CSt7QqAHOSlIoMFEe6P5Zvrh9vK38AlsjSJFDT3OC/3zr4K1Cd+pic1CfzRxBihJXZX/f5icL0hQyFmUC2xKAzyTs02G7p2hMiBZAVPBFvM6YHwM2gkAV2hbAI4Jn1mwUB0IgWn5+DKGcdtbT5BQwxcifpDm+XfNtfXY5/Di8P9uP9104WLF8jEoL11k48GS84YrbkRLC1hfB3eUDJoi2v7++wlhr+M6Px/jmWcKHpRBk/D8jTylYZajV/Ax0+Wx6r5lALFSsuU";
		String b = "o3SnNzGunjKQiBWfgLMaYQ";
		String c = "83d5c31d5aafeb52f3275b88b3d345bb";	
		String decReq = dwhobj.decrypt(a.getBytes(),b.getBytes(),c.getBytes());
		System.out.println("encReq :"+encReq);
		
		System.out.println("encReq 1:"+decReq);
	}

	
	public String decrypt(byte[] encryptedText, byte[] key, byte[] iv) {

		try {
			
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] thedigest = md.digest(key);
            SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
            Cipher dcipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            dcipher.init(Cipher.DECRYPT_MODE, skey, new IvParameterSpec(iv));
            byte[] clearbyte = dcipher.doFinal(Base64.getDecoder().decode(encryptedText));
            
            return new String(clearbyte);
		} catch (Exception e) {
			e.printStackTrace();
			//Logger.log("Error in decrypt() : ", "SymmetricEncryptionDecryption.java", "SymmetricEncryptionDecryption", e, Logger.CRITICAL);
			throw new RuntimeException("Error decrypting text");
		}
	}
	private String encrypt(byte[] plainText) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] thedigest = md.digest(key.getBytes(StandardCharsets.UTF_8));
			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(Cipher.ENCRYPT_MODE, skey, new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
			byte[] cipherText = new byte[cipher.getOutputSize(plainText.length)];
			int ctLength = cipher.update(plainText, 0, plainText.length, cipherText, 0);
			cipher.doFinal(cipherText, ctLength);

			return java.util.Base64.getEncoder().encodeToString(cipherText);

		} catch (Exception e) {
			throw new RuntimeException("Error encrypting text");
		}
	}

	private String decrypt(byte[] encryptedText) {

		try {

			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] thedigest = md.digest(key.getBytes(StandardCharsets.UTF_8));
			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
			Cipher dcipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			dcipher.init(Cipher.DECRYPT_MODE, skey, new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
			byte[] clearbyte = dcipher.doFinal(java.util.Base64.getDecoder().decode(encryptedText));

			return new String(clearbyte);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Error decrypting text");
		}
	}
	
	public static String encryptResponse(String groupId, String response) {
		try {
			byte[] plainText = response.getBytes(StandardCharsets.UTF_8);

			String key = EnvProperties.getPropertyValue("DWH_AES_KEY");
			String iv = EnvProperties.getPropertyValue("DWH_AES_IV");

			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] thedigest = md.digest(key.getBytes(StandardCharsets.UTF_8));
			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(Cipher.ENCRYPT_MODE, skey, new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
			byte[] cipherText = new byte[cipher.getOutputSize(plainText.length)];
			int ctLength = cipher.update(plainText, 0, plainText.length, cipherText, 0);
			cipher.doFinal(cipherText, ctLength);

			return Base64.getEncoder().encodeToString(cipherText);

		} catch (Exception e) {
			throw new RuntimeException("Error encrypting text");
		}
	}
}
