package com.demo;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class HybridEncryption {
	
	private static final String ALGORITHMRSA = "RSA";
	private static final String ALGORITHMAES = "AES";

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		// Generate RSA key pair
        KeyPairGenerator keyPairGenerator = null;
		try {
			keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHMRSA);
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        // Generate AES key and IV
        KeyGenerator keyGenerator = null;
		try {
			keyGenerator = KeyGenerator.getInstance(ALGORITHMAES);
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        keyGenerator.init(256);
        SecretKey aesKey = keyGenerator.generateKey();
        byte[] ivBytes = new byte[16]; // Generate random IV
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(ivBytes);
        IvParameterSpec iv = new IvParameterSpec(ivBytes);

        // Encrypt large payload using AES
        String req = "{\r\n" + 
        		"    \"STATUS\": \"Success\",\r\n" + 
        		"    \"SERVICE\": \"LGIN\",\r\n" + 
        		"    \"ERRORCODE\": \"000\",\r\n" + 
        		"    \"ERRORDESC\": {},\r\n" + 
        		"    \"CUST_ID\": \"960108731\",\r\n" + 
        		"    \"BAYUSERID\": \"7F18\",\r\n" + 
        		"    \"FIRSTNAME\": \"ABCD7F18\",\r\n" + 
        		"    \"MIDDLENAME\": \"PQRS7F18\",\r\n" + 
        		"    \"LASTNAME\": \"WXZY7F18\",\r\n" + 
        		"    \"MOBILENUMBER\": {},\r\n" + 
        		"    \"PRIMARYACCOUNT\": {},\r\n" + 
        		"    \"LASTLOGIN\": \"2022-06-02 07:23:48.407\",\r\n" + 
        		"    \"TIMESTAMP\": \"2022-06-02 07:34:27:34\"\r\n" + 
        		"}";
        
        byte[] payload = req.getBytes();
        byte[] encryptedPayload;
		try {
			encryptedPayload = encryptPayload(payload, aesKey, iv);
			
			System.out.println("encryptedPayload :"+encryptedPayload);
			
			byte[] encryptedAESKey = encryptRSA(aesKey.getEncoded(), keyPair.getPublic());

	        // Encrypt IV with RSA public key
	        byte[] encryptedIV = encryptRSA(ivBytes, keyPair.getPublic());

	        // Transmit or store encryptedAESKey, encryptedIV, and encryptedPayload

	        // Decrypt AES key with RSA private key
	        byte[] decryptedAESKey = decryptRSA(encryptedAESKey, keyPair.getPrivate());
	        SecretKey decryptedAES = new SecretKeySpec(decryptedAESKey, 0, decryptedAESKey.length, "AES");

	        // Decrypt IV with RSA private key
	        byte[] decryptedIV = decryptRSA(encryptedIV, keyPair.getPrivate());

	        // Decrypt payload with AES
	        byte[] decryptedPayload = decryptPayload(encryptedPayload, decryptedAES, new IvParameterSpec(decryptedIV));
	        System.out.println("Decrypted Payload: " + new String(decryptedPayload));
	        
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

        // Encrypt AES key with RSA public key
        
	}

	public static byte[] encryptPayload(byte[] payload, SecretKey key, IvParameterSpec iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        return cipher.doFinal(payload);
    }

    public static byte[] decryptPayload(byte[] encryptedPayload, SecretKey key, IvParameterSpec iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, iv);
        return cipher.doFinal(encryptedPayload);
    }

    public static byte[] encryptRSA(byte[] input, PublicKey key) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        return cipher.doFinal(input);
    }

    public static byte[] decryptRSA(byte[] input, PrivateKey key) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, key);
        return cipher.doFinal(input);
    }
}
