package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.crypto.Cipher;

import com.api.remitGuru.component.environment.Constants;

public class AsymmetricEncryptionDecryption {

	private static final String ALGORITHM = "RSA";
	private static final int KEYLENGTH = 2048;
	private static final String KEYPATH = Constants.configFilePath +  "ORPkeyring.key";

	private int keyLength = KEYLENGTH;
	private String keyPath = KEYPATH;
	
	private static PublicKey publicKey;
	private static PrivateKey privateKey;
	private static String sharedPublicKey;

	
	public AsymmetricEncryptionDecryption() {
		loadOrCreateKeys();
	}

	public AsymmetricEncryptionDecryption(int keyLength, String keyPath) {
		this();
		this.keyPath = keyPath;
	}

	public String encrypt(String plainTest) {

		//Logger.log("Encryption started","AsymmetricEncryption.java","AsymmetricEncryption",null,Logger.INFO);

		try {
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.PUBLIC_KEY, publicKey);
			byte[] encrypted = cipher.doFinal(plainTest.getBytes());

			return Base64.getEncoder().encodeToString(encrypted);
		} catch (Exception e) {
			Logger.log("Error in calling encrypt()", "AsymmetricEncryptionDecryption.java", "AsymmetricEncryptionDecryption", e, Logger.CRITICAL);
			
			throw new RuntimeException("Error in Encryption");
		}
	}

	public String decrypt(String encryptedText) {
		//Logger.log("Decryption started","AsymmetricEncryption.java","AsymmetricEncryption",null,Logger.INFO);

		try {
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.PRIVATE_KEY, AsymmetricEncryptionDecryption.privateKey);
			byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedText.getBytes()));

			return new String(decrypted);
		} catch (Exception e) {
			Logger.log("Error in calling decrypt()", "AsymmetricEncryptionDecryption.java", "AsymmetricEncryptionDecryption", e, Logger.CRITICAL);
			throw new RuntimeException("Error in Encryption");
		}
	}

	private void loadOrCreateKeys() {
		//Logger.log("check and load keys","AsymmetricEncryption.java","AsymmetricEncryption",null,Logger.INFO);
		if (AsymmetricEncryptionDecryption.publicKey != null && AsymmetricEncryptionDecryption.privateKey != null && AsymmetricEncryptionDecryption.sharedPublicKey != null) {
			return;
		}

		try {
			loadKeyPair();
		} catch (Exception ex) {
			if (ex.getMessage().equals("keys not found")) {
				Logger.log("keys not found","AsymmetricEncryption.java","AsymmetricEncryption",null,Logger.INFO);
				generateKeyPair();
			}
		}

		//Logger.log("keys loaded successfully","AsymmetricEncryption.java","AsymmetricEncryption",null,Logger.INFO);

	}

	private void loadKeyPair() {
		//Logger.log("loading keys","AsymmetricEncryption.java","AsymmetricEncryption",null,Logger.INFO);

		File file = new File(keyPath);

		BufferedReader reader;
		try {
			reader = new BufferedReader(new FileReader(file));
		} catch (FileNotFoundException e) {
			throw new RuntimeException("keys not found");
		}
		try {
			String str = null;

			StringBuilder public_key = new StringBuilder();
			StringBuilder private_key = new StringBuilder();
			boolean private_started = false;

			while ((str = reader.readLine()) != null) {
				if (str.equals("-----BEGIN PRIVATE KEY-----")) {
					private_started = true;
				}
				if (!private_started && !(str.equals("-----BEGIN PUBLIC KEY-----"))
						&& !(str.equals("-----END PUBLIC KEY-----"))) {
					public_key.append(str);
				} else if (private_started && !(str.equals("-----BEGIN PRIVATE KEY-----"))
						&& !(str.equals("-----END PRIVATE KEY-----"))) {
					private_key.append(str);
				}

			}
			reader.close();
			String publicKeyStr = public_key.toString();
			String privateKeyStr = private_key.toString();

			AsymmetricEncryptionDecryption.sharedPublicKey = publicKeyStr;

			KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
			X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyStr));

			PublicKey publicKey = keyFactory.generatePublic(publicKeySpec);

			PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyStr));

			PrivateKey privateKey = keyFactory.generatePrivate(privateKeySpec);

			AsymmetricEncryptionDecryption.privateKey = privateKey;
			AsymmetricEncryptionDecryption.publicKey = publicKey;

		} catch (Exception e) {
			throw new RuntimeException("Error while getting key");
		}

	}

	private void generateKeyPair() {
		//Logger.log("Generating new keys","AsymmetricEncryption.java","AsymmetricEncryption",null,Logger.INFO);

		File file = new File(keyPath);

		try {
			FileOutputStream fos = new FileOutputStream(file);

			KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM);

			keyPairGenerator.initialize(keyLength);
			KeyPair keyPair = keyPairGenerator.generateKeyPair();

			X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(keyPair.getPublic().getEncoded());

			fos.write("-----BEGIN PUBLIC KEY-----\n".getBytes());
			fos.write(Base64.getEncoder().encode(x509EncodedKeySpec.getEncoded()));
			fos.write("\n-----END PUBLIC KEY-----\n".getBytes());

			PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(keyPair.getPrivate().getEncoded());

			fos.write("-----BEGIN PRIVATE KEY-----\n".getBytes());
			fos.write(Base64.getEncoder().encode(pkcs8EncodedKeySpec.getEncoded()));
			fos.write("\n-----END PRIVATE KEY-----\n".getBytes());

			fos.close();

			AsymmetricEncryptionDecryption.privateKey = keyPair.getPrivate();
			AsymmetricEncryptionDecryption.publicKey = keyPair.getPublic();

		} catch (Exception e) {
			throw new RuntimeException("Error while generating keys");
		}
	}
	
	public String encryptRSA(byte[] plainTest,String clientPublicKey) 
	{
		try 
		{
			Cipher cipher = Cipher.getInstance("RSA");
			
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(clientPublicKey));

			PublicKey publicKey = keyFactory.generatePublic(publicKeySpec);
			
			cipher.init(Cipher.PUBLIC_KEY, publicKey);
			
			byte[] encrypted = cipher.doFinal(plainTest);

			return Base64.getEncoder().encodeToString(encrypted);
		} 
		catch (Exception e) 
		{
			Logger.log("Error in calling encrypt() "+e, "AsymmetricEncryptionDecryption.java", "AsymmetricEncryptionDecryption", e, Logger.CRITICAL);
			
			throw new RuntimeException("Error in Encryption");
		}
	}
	
	public byte[] decryptRSAByte(String encryptedText,String myPrivateKey)
	{
		try 
		{
			Cipher cipher = Cipher.getInstance("RSA");
			
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			
			PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(myPrivateKey));

			PrivateKey privateKey = keyFactory.generatePrivate(privateKeySpec);
			
			cipher.init(Cipher.PRIVATE_KEY, privateKey);
			byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedText.getBytes()));

			return decrypted;
		
		} 
		catch (Exception e) 
		{
			Logger.log("Error in calling decryptRSA()"+e, "AsymmetricEncryptionDecryption.java", "AsymmetricEncryptionDecryption", e, Logger.CRITICAL);
			
			throw new RuntimeException("Error in decryptRSA");
		}
	}
	
	public String encryptSignRSA(String plainTest,String privateKeyStr) 
	{
		try 
		{
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			
			PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyStr));

			PrivateKey privateKey = keyFactory.generatePrivate(privateKeySpec);
			
			 Signature   signature = Signature.getInstance("SHA256withRSA");
			 signature.initSign(privateKey);
			 signature.update(plainTest.getBytes());
			 byte[] signatureBytes = signature.sign();

			//RETURN SIGNATURE
			return Base64.getEncoder().encodeToString(signatureBytes);
			
		} 
		catch (Exception e) 
		{
			Logger.log("Error in calling encrypt()", "AsymmetricEncryptionDecryption.java", "AsymmetricEncryptionDecryption", e, Logger.CRITICAL);
			
			throw new RuntimeException("Error in Encryption");
		}
	}

	public String getSharedPublicKey() {
		return sharedPublicKey;
	}

}
