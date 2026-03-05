package com.api.remitGuru.component.util;

import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESEncryptionUtilRXM 
{
	private static String clientSecretPayLoad = EnvProperties.getPropertyValue("RXM_AES_CLIENTSECRET_PAYLOAD") == null ? "" : EnvProperties.getPropertyValue("RXM_AES_CLIENTSECRET_PAYLOAD");
	private static String clientSecretToken = EnvProperties.getPropertyValue("RXM_AES_CLIENTSECRET_TOKEN") == null ? "" : EnvProperties.getPropertyValue("RXM_AES_CLIENTSECRET_TOKEN");

    public static String encrypt(String msg, String reqType) throws UnsupportedEncodingException, NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException 
    {		
    	String key = "";
    	
    	if("PAYLOAD".equalsIgnoreCase(reqType))
    		key=clientSecretPayLoad;
    	else if("TOKEN".equalsIgnoreCase(reqType))
    		key=clientSecretToken;
    	
    	if(msg==null || key==null) {
    		Logger.log("Either msg or key is null! \n msg : " + msg + "\n key : " + key, "AESEncryptionUtilRXM.java", "AESEncryptionUtilRXM", null, Logger.INFO);
    		return null;
    	}
		
    	byte[] initvar = new byte[16];
    	IvParameterSpec iv=new IvParameterSpec(initvar);
        SecretKeySpec keySpec=new SecretKeySpec(key.getBytes("UTF-8"),"AES");
        Cipher cipher=Cipher.getInstance("AES/CBC/PKCS5PADDING");
        cipher.init(Cipher.ENCRYPT_MODE,keySpec,iv);
        byte[] encrypted = cipher.doFinal(msg.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    public static String decrypt(String encryptedString, String reqType) throws UnsupportedEncodingException, NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
		
    	String key = "";
    	
    	if("PAYLOAD".equalsIgnoreCase(reqType))
    		key = clientSecretPayLoad;
    	else if("TOKEN".equalsIgnoreCase(reqType))
    		key = clientSecretToken;
    	
    	byte[] initvar = new byte[16];
    	
    	if(encryptedString==null || key==null) {
    		Logger.log("Either encryptedString or key is null! \n encryptedString : " + encryptedString + "\n key : " + key, "AESEncryptionUtilRXM.java", "AESEncryptionUtilRXM", null, Logger.INFO);
    		return null;
    	}
		
    	IvParameterSpec iv= new IvParameterSpec(initvar);
        SecretKeySpec keySpec=new SecretKeySpec(key.getBytes("UTF-8"),"AES");
        Cipher cipher=Cipher.getInstance("AES/CBC/PKCS5PADDING");
        cipher.init(Cipher.DECRYPT_MODE,keySpec,iv);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedString));
        String decryptedStr=new String(decrypted);
        return decryptedStr;
    }
}
