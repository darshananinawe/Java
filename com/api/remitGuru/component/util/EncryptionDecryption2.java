package com.api.remitGuru.component.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;

public class EncryptionDecryption2 {
	private String key;
	private String ivVal;
	private SecretKey secKey;
	private static EncryptionDecryption2 encryptionDecryption = null;
	private static IvParameterSpec iv = null;
	private static String disableDbEncryption;

	private EncryptionDecryption2() {
		disableDbEncryption = EnvProperties.getValue("DISABLE_DB_ENCRYPTION");
	}

	public static synchronized EncryptionDecryption2 getEncryptionDecryption(String groupId) throws Throwable {
//		if (encryptionDecryption == null) {
		if (encryptionDecryption == null || encryptionDecryption.secKey==null || encryptionDecryption.iv==null) {
			encryptionDecryption = new EncryptionDecryption2();
			AttributeManager am = new AttributeManager();
			encryptionDecryption.key = am.getDecryptedKey("DataEncKey2", groupId);
			encryptionDecryption.ivVal = am.getDecryptedKey("DataEncIV2", groupId);
			Logger.log("got key : " + groupId, "EncryptionDecryption2.java", "ED", null, Logger.INFO, groupId);
			encryptionDecryption.secKey = new SecretKeySpec(encryptionDecryption.key.getBytes(), "AES");
			encryptionDecryption.iv = new IvParameterSpec(encryptionDecryption.ivVal.getBytes("UTF-8"));
		}
		return encryptionDecryption;
	}

	public static synchronized EncryptionDecryption2 getEncryptionDecryption() throws Throwable {
//		if (encryptionDecryption == null) {
		if (encryptionDecryption == null || encryptionDecryption.secKey==null || encryptionDecryption.iv==null) {
			encryptionDecryption = new EncryptionDecryption2();
			// if (disableDbEncryption != null && disableDbEncryption.equals("YES")) return encryptionDecryption;
			AttributeManager am = new AttributeManager();
			encryptionDecryption.key = am.getDecryptedKey("DataEncKey2", "RG");
			encryptionDecryption.ivVal = am.getDecryptedKey("DataEncIV2", "RG");
			Logger.log("Method without param ,got key RG", "EncryptionDecryption2.java", "ED", null, Logger.INFO, "RG");
			encryptionDecryption.secKey = new SecretKeySpec(encryptionDecryption.key.getBytes(), "AES");
			encryptionDecryption.iv = new IvParameterSpec(encryptionDecryption.ivVal.getBytes("UTF-8"));
		}
		return encryptionDecryption;
	}

	public String encryptString(String plainText) throws Throwable {
		
		if (disableDbEncryption != null && disableDbEncryption.equals("YES") && !plainText.contains("~")) return plainText;
		
		String val = "";

		if (null !=  plainText &&  !"".equals(plainText)) {
			byte[] cipherText = encryptText(plainText, secKey, iv);
			val = bytesToHex(cipherText);
		} else {
			val = "";
		}

		return val;
	}

	public String decryptString(String encodedText) throws Throwable {
		
		String val = "";
		try {
			if (null != encodedText && !"".equals(encodedText)) {
				byte[] encByte = hexToBYte(encodedText);
				val = decryptText(encByte, secKey, iv);
			} else {
				val = "";
			}
		} catch (Exception e) {
			//val = encodedText;
			try
			{
				EncryptionDecryption encDec = EncryptionDecryption.getEncryptionDecryption();
				val = encDec.decryptString(encodedText.trim());
			}
			catch(Throwable t)
			{
				val = encodedText;
				//Logger.log("Error while decrypting data : "+encodedText, "ACHAccount_ENC_DNC_RXM.jsp", "ACHAccount_ENC_DNC_RXM", t, Logger.CRITICAL);
			}
		}
		
		if (disableDbEncryption != null && disableDbEncryption.equals("YES") && !val.contains("~")) return encodedText;

		return val;
	}

	private static byte[] encryptText(String plainText, SecretKey secKey, IvParameterSpec iv) throws Throwable {
		Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
		aesCipher.init(Cipher.ENCRYPT_MODE, secKey, iv);
		byte[] byteCipherText = aesCipher.doFinal(plainText.getBytes());
		return byteCipherText;
	}

	private static String decryptText(byte[] byteCipherText, SecretKey secKey, IvParameterSpec iv) throws Throwable {
		Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
		aesCipher.init(Cipher.DECRYPT_MODE, secKey, iv);
		byte[] bytePlainText = aesCipher.doFinal(byteCipherText);
		return new String(bytePlainText);
	}

	private static String bytesToHex(byte[] hash) throws Throwable {
		return DatatypeConverter.printHexBinary(hash);
	}

	private static byte[] hexToBYte(String hash) throws Throwable {
		return DatatypeConverter.parseHexBinary(hash);
	}
	
	public String encryptE(String data) {
	
		String encData = "";
		try
		{
			encData = encryptString(data);
		}
		catch(Throwable t)
		{
			encData = data;
			Logger.log("Error while encrypting data : "+data, "EncryptionDecryption2.java", "ED", t, Logger.CRITICAL);
		}
		
		return encData;
	}
	
	public String encryptDE(String data) {
		
		String decData = "";
		try
		{
			decData = decryptString(data);
		}
		catch(Throwable t)
		{
			decData = data;
			//Logger.log("Error while decrypting data : "+data, "EncryptionDecryption2.java", "ED", t, Logger.CRITICAL);
		}

		String encData = "";
		try
		{
			encData = encryptString(decData);
		}
		catch(Throwable t)
		{
			encData = decData;
			Logger.log("Error while encrypting encFirstName : "+data, "EncryptionDecryption2.java", "ED", t, Logger.CRITICAL);
		}
		
		return encData;
	}
	
	public String decryptD(String data) {
		
		String decData = "";
		try
		{
			decData = decryptString(data);
		}
		catch(Throwable t)
		{
			decData = data;
			Logger.log("Error while decrypting data : "+data, "EncryptionDecryption2.java", "ED", t, Logger.CRITICAL);
		}
		
		return decData;
	}
	
}
