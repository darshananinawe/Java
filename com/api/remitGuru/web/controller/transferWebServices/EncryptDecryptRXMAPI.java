package com.api.remitGuru.web.controller.transferWebServices;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.PBEParameterSpec;

import com.api.remitGuru.component.util.Logger;

public class EncryptDecryptRXMAPI 
{
	Cipher ecipher;
	Cipher dcipher;
	// 8-byte Salt
	byte[] salt =
		{ (byte) 0xA9, (byte) 0x9B, (byte) 0xC8, (byte) 0x32, (byte) 0x56, (byte) 0x35, (byte) 0xE3, (byte) 0x03 };
	int iterationCount = 19;
	
	public byte[] doEncyptWithKey(String asKey, String asPlainValue,String groupId)
	{
		byte[] out = null;
		try
		{
			KeySpec keySpec = new PBEKeySpec(asKey.toCharArray(), salt, iterationCount);
			SecretKey key 	= SecretKeyFactory.getInstance("PBEWithMD5AndDES").generateSecret(keySpec);
			AlgorithmParameterSpec paramSpec = new PBEParameterSpec(salt, iterationCount);
			ecipher 		= Cipher.getInstance(key.getAlgorithm());
			ecipher.init(Cipher.ENCRYPT_MODE, key, paramSpec);
			String charSet 	= "UTF-8";
			byte[] in 		= asPlainValue.getBytes(charSet);
			 out 			= ecipher.doFinal(in);
		}
		catch (Exception e)
		{
			Logger.log(" Error in doEncyptWithKey : ", "EncryptDecryptRXMAPI.java", "EncryptDecryptRXMAPI", e, Logger.CRITICAL, groupId);
		}
		return out;
	}
	
	//1. File could be .der, .pem accordingly we will need to get public key
	public  byte[] doEncyptWithPubKey(byte[] asEncByteArray,String groupId ) 
	{
	    byte[] cipherText = null;
	    try {
	      final Cipher cipher = Cipher.getInstance("RSA");
	      cipher.init(Cipher.ENCRYPT_MODE, getPublicKey());
	      cipherText = cipher.doFinal(asEncByteArray);
	    }
		catch (Exception e)
		{
			Logger.log(" Error in doEncyptWithPubKey : ", "EncryptDecryptRXMAPI.java", "EncryptDecryptRXMAPI", e, Logger.CRITICAL, groupId);
	    }

		Logger.log(" cipherText : " + cipherText, "EncryptDecryptRXMAPI.java", "EncryptDecryptRXMAPI", null, Logger.INFO, groupId);
		
	    return cipherText;
	}
	

	public byte[] doDecryptWithPrvtKey(byte[] ciphertext) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, InvalidKeySpecException, IOException
	{
	    Cipher cipher = Cipher.getInstance("RSA");   
	    cipher.init(Cipher.DECRYPT_MODE, getPrivateKey());  
	    return cipher.doFinal(ciphertext);
	}
	public String doDecryptWithKey(String asKey, byte[] asRawBytes) throws Exception
	{
		KeySpec keySpec = new PBEKeySpec(asKey.toCharArray(), salt, iterationCount);
		SecretKey key = SecretKeyFactory.getInstance("PBEWithMD5AndDES").generateSecret(keySpec);
		AlgorithmParameterSpec paramSpec = new PBEParameterSpec(salt, iterationCount);
		dcipher = Cipher.getInstance(key.getAlgorithm());
		dcipher.init(Cipher.DECRYPT_MODE, key, paramSpec);
		byte[] enc = asRawBytes;
		byte[] utf8 = dcipher.doFinal(enc);
		String charSet = "UTF-8";
		String plainStr = new String(utf8, charSet);

		Logger.log(" plainStr : " + plainStr, "EncryptDecryptRXMAPI.java", "EncryptDecryptRXMAPI", null, Logger.INFO);
		
		return plainStr;
	}
	public static PublicKey getPublicKey() throws Exception 
	{
		String filename = "/remitapp/jboss-eap-7.1/remitapp/app-config-remitapp/remittance/der/axispublickey.der";
		byte[] keyBytes = Files.readAllBytes(Paths.get(filename));
		X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
		KeyFactory kf = KeyFactory.getInstance("RSA");
		return kf.generatePublic(spec);
	}
	
	public static PrivateKey getPrivateKey() throws IOException, NoSuchAlgorithmException, InvalidKeySpecException 
	{
		String priv = "/remitapp/jboss-eap-7.1/remitapp/app-config-remitapp/remittance/der/axisprivate.der";
		
		byte[] keyBytes = Files.readAllBytes(Paths.get(priv));
		PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
		KeyFactory kf = KeyFactory.getInstance("RSA");
		return kf.generatePrivate(spec);
	}
}