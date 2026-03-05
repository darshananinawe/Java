package com.api.remitGuru.component.util;

import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class SymmetricEncryptionDecryption {
	
	public String encrypt(byte[] plainText, byte[] key, byte[] iv) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] thedigest = md.digest(key);
			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(Cipher.ENCRYPT_MODE, skey, new IvParameterSpec(iv));
			byte[] cipherText = new byte[cipher.getOutputSize(plainText.length)];
			int ctLength = cipher.update(plainText, 0, plainText.length, cipherText, 0);
			cipher.doFinal(cipherText, ctLength);

			return Base64.getEncoder().encodeToString(cipherText);

		} catch (Exception e) {
			throw new RuntimeException("Error encrypting text");
		}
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
			Logger.log("Error in decrypt() : ", "SymmetricEncryptionDecryption.java", "SymmetricEncryptionDecryption", e, Logger.CRITICAL);
			throw new RuntimeException("Error decrypting text");
		}
	}
	
	public String encryptGCM(byte[] plainText, byte[] key, byte[] iv) 
	{
		try 
		{
			
			/*MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] thedigest = md.digest(key);
		
			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
			Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
			cipher.init(Cipher.ENCRYPT_MODE, skey, new GCMParameterSpec(128, iv));
			byte[] cipherText = new byte[cipher.getOutputSize(plainText.length)];
			int ctLength = cipher.update(plainText, 0, plainText.length, cipherText, 0);
			cipher.doFinal(cipherText, ctLength);
			return Base64.getEncoder().encodeToString(cipherText);*/
			
			byte[] finalPlainText = Base64.getEncoder().encode(plainText);
			
			byte[] cipherText = null;
			Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
			
			GCMParameterSpec gcmP = new GCMParameterSpec(128, iv);
			
			cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), gcmP);
			cipherText = cipher.doFinal(finalPlainText);
			
			return Base64.getEncoder().encodeToString(cipherText);

		} 
		catch (Exception e) 
		{
			Logger.log("Error in encryptGCM() : "+e, "SymmetricEncryptionDecryption.java", "SymmetricEncryptionDecryption", e, Logger.CRITICAL);

			throw new RuntimeException("Error encrypting text");
		}
	}

	public String decryptGCM(byte[] encryptedText, byte[] key, byte[] iv) 
	{
		try 
		{
			
			/*MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] thedigest = md.digest(key);
			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
			
			Cipher dcipher = Cipher.getInstance("AES/GCM/NoPadding");
			dcipher.init(Cipher.DECRYPT_MODE, skey, new GCMParameterSpec(128, iv));
		   
			byte[] clearbyte = dcipher.doFinal(Base64.getDecoder().decode(encryptedText));
			
			return new String(clearbyte);*/
			
			byte[] cipherText = null;
			
			Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
			
			GCMParameterSpec gcmP = new GCMParameterSpec(128, iv);
			
			cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), gcmP);
			cipherText = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
			
			return new String(Base64.getDecoder().decode(cipherText));
			
		} 
		catch (Exception e) 
		{
			Logger.log("Error in decryptGCM() : "+e, "SymmetricEncryptionDecryption.java", "SymmetricEncryptionDecryption", e, Logger.CRITICAL);
			throw new RuntimeException("Error decrypting text");
		}
	}
	
	public String encrypt1GCM(byte[] plainText, byte[] key, byte[] iv) 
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
			Logger.log("Error in decrypt() : ", "SymmetricEncryptionDecryption.java", "SymmetricEncryptionDecryption", e, Logger.CRITICAL);
			throw new RuntimeException("Error encrypting text");
		}
	}
	
	public String decrypt1GCM(byte[] encryptedText, byte[] key, byte[] iv) 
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
			Logger.log("Error in decrypt() : ", "SymmetricEncryptionDecryption.java", "SymmetricEncryptionDecryption", e, Logger.CRITICAL);
			throw new RuntimeException("Error decrypting text");
		}
	}
}
