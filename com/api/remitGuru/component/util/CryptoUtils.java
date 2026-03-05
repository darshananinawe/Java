package com.api.remitGuru.component.util;

import java.nio.charset.StandardCharsets;
import java.security.DigestException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;
import javax.crypto.SecretKey;
import java.security.spec.KeySpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.SecretKeyFactory;

import com.api.remitGuru.webapi.service.CSRFTokenGenerator;

public class CryptoUtils {

	private CryptoUtils() {

	}

	// CSRFToken Generator
	public static String encrypt(String groupId, String strToEncrypt, String secret) {

		try {
			byte[] key = secret.getBytes("UTF-8");
			MessageDigest sha = MessageDigest.getInstance("SHA-1");
			key = sha.digest(key);
			key = Arrays.copyOf(key, 16);
			SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
			Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
			cipher.init(Cipher.ENCRYPT_MODE, secretKey);
			return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes("UTF-8")));
		} catch (Exception e) {
			return null;
		}
	}

	// DWHDataService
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

	// DWHDataService
	public static String decryptRequest(String groupId, String request) {

		try {

			byte[] encryptedText = request.getBytes(StandardCharsets.UTF_8);

			String key = EnvProperties.getPropertyValue("DWH_AES_KEY");
			String iv = EnvProperties.getPropertyValue("DWH_AES_IV");

			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] thedigest = md.digest(key.getBytes(StandardCharsets.UTF_8));
			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
			Cipher dcipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			dcipher.init(Cipher.DECRYPT_MODE, skey, new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
			byte[] clearbyte = dcipher.doFinal(Base64.getDecoder().decode(encryptedText));

			return new String(clearbyte);
		} catch (Exception e) {
			Logger.log("Error in decrypt() : ", "CryptoUtils.java", "CryptoUtils", e, Logger.CRITICAL);
			throw new RuntimeException("Error decrypting text");
		}
	}

	// CSRFFilter
	public static String decrypt(String strToDecrypt) throws Exception {

		CSRFTokenGenerator tokenGenerator = new CSRFTokenGenerator();
		byte[] key = tokenGenerator.getSecret().getBytes("UTF-8");
		MessageDigest sha = MessageDigest.getInstance("SHA-1");
		key = sha.digest(key);
		key = Arrays.copyOf(key, 16);
		SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5PADDING");
		cipher.init(Cipher.DECRYPT_MODE, secretKey);
		return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)));
	}

	// C2RIntegrations - kotak api encryption method
	public static String encryptData(String message, String key, String groupId) throws GeneralSecurityException {
		byte[] encryptedBytes = null;

		try {
			if (message == null || key == null) {
				throw new IllegalArgumentException("text to be encrypted and key should not be null");
			}

			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			byte[] messageArr = message.getBytes();
			byte[] keyparam = key.getBytes();
			SecretKeySpec keySpec = new SecretKeySpec(keyparam, "AES");
			byte[] ivParams = new byte[16];
			byte[] encoded = new byte[messageArr.length + 16];
			System.arraycopy(ivParams, 0, encoded, 0, 16);
			System.arraycopy(messageArr, 0, encoded, 16, messageArr.length);
			cipher.init(Cipher.ENCRYPT_MODE, keySpec, new IvParameterSpec(ivParams));
			encryptedBytes = cipher.doFinal(encoded);
			encryptedBytes = Base64.getEncoder().encode(encryptedBytes);
		} catch (Throwable t) {
			Logger.log("Error while calling encryptData for message : " + message, "CryptoUtils.java", "CryptoUtils", t, Logger.CRITICAL, groupId);
		}

		return new String(encryptedBytes);
	}

	// C2RIntegrations - kotak api decryption method
	public static String decryptData(String encryptedStr, String key, String groupId) throws GeneralSecurityException {
		byte[] decryptedBytes = null;

		try {
			if (encryptedStr == null || key == null) {
				throw new IllegalArgumentException("text to be decrypted and key should not be null");
			}

			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			byte[] keyparam = key.getBytes();
			SecretKeySpec keySpec = new SecretKeySpec(keyparam, "AES");
			byte[] encoded = encryptedStr.getBytes();
			encoded = Base64.getDecoder().decode(encoded);
			byte[] decodedEncrypted = new byte[encoded.length - 16];
			System.arraycopy(encoded, 16, decodedEncrypted, 0, encoded.length - 16);
			byte[] ivParams = new byte[16];
			System.arraycopy(encoded, 0, ivParams, 0, ivParams.length);
			cipher.init(Cipher.DECRYPT_MODE, keySpec, new IvParameterSpec(ivParams));
			decryptedBytes = cipher.doFinal(decodedEncrypted);
		} catch (Throwable t) {
			Logger.log("Error while calling decryptData : ", "CryptoUtils.java", "CryptoUtils", t, Logger.CRITICAL, groupId);
		}

		return new String(decryptedBytes);
	}

	// Property Manager
	public static String encryptData(String groupId, List<String> keys, String prpValue) throws Exception {

		IvParameterSpec iv = new IvParameterSpec(keys.get(0).getBytes("UTF-8"));
		SecretKeySpec skeySpec = new SecretKeySpec(keys.get(1).getBytes("UTF-8"), "AES");

		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
		cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);

		byte[] encrypted = cipher.doFinal(prpValue.getBytes());

		return org.apache.commons.codec.binary.Base64.encodeBase64String(encrypted);
	}

	public static String decryptData(String groupId, List<String> keys) throws Exception {

		IvParameterSpec iv = new IvParameterSpec(keys.get(0).getBytes("UTF-8"));
		SecretKeySpec skeySpec = new SecretKeySpec(keys.get(1).getBytes(), "AES");

		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
		cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);

		byte[] original = cipher.doFinal(org.apache.commons.codec.binary.Base64.decodeBase64(keys.get(2)));

		return new String(original);
	}

	// RGUtil
	public String encryptAES(String groupId, String value) {

		String key = EnvProperties.getPropertyValue("RGUTIL_KEY");
		String initVector = EnvProperties.getPropertyValue("RGUTIL_INIT_VECTOR");

		try {
			IvParameterSpec iv = new IvParameterSpec(initVector.getBytes("UTF-8"));
			SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");

			Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5PADDING");
			cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
			// cipher.init(Cipher.DECRYPT_MODE,)

			byte[] encrypted = cipher.doFinal(value.getBytes());
			// return Base64.encodeBase64String(encrypted);
			// return Base64.encodeBase64(encrypted);
			return new String(Base64.getEncoder().encodeToString(encrypted));
		} catch (Exception ex) {
			Logger.log("Error in encryptAES() : ", "CryptoUtils.java", "CryptoUtils", ex, Logger.CRITICAL);
		}
		return null;
	}

	// RGUtil
	public static String decryptAES(String groupId, String encrypted) {
		String key = EnvProperties.getPropertyValue("RGUTIL_KEY");
		String initVector = EnvProperties.getPropertyValue("RGUTIL_INIT_VECTOR");
		String decryptedString = "";

		try {
			IvParameterSpec iv = new IvParameterSpec(initVector.getBytes("UTF-8"));
			SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");

			Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5PADDING");
			// cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
			cipher.init(Cipher.DECRYPT_MODE, skeySpec);
			// byte[] original = cipher.doFinal(Base64.decodeBase64(encrypted));
			byte[] original = cipher.doFinal(Base64.getDecoder().decode(encrypted));

			decryptedString = new String(original);
		} catch (Exception ex) {
			Logger.log("Error while executing decryptAES:", "CryptoUtils.java", "CryptoUtils", ex, Logger.CRITICAL);
		}

		return decryptedString;
	}

	// RGUtil
	public static String encryptBenefitAES(String groupId, String key, String encryptString) throws Exception {
		String AES_IV = "PGKEYENCDECIVSPC";

		byte[] encryptedText = null;

		IvParameterSpec ivspec = null;

		SecretKeySpec skeySpec = null;

		Cipher cipher = null;

		byte[] text = null;

		String s = null;

		try {
			ivspec = new IvParameterSpec(AES_IV.getBytes("UTF-8"));

			skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");

			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

			cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ivspec);

			text = encryptString.getBytes("UTF-8");

			encryptedText = cipher.doFinal(text);

			s = ByteArrayToHexString(encryptedText);
		} catch (Exception e) {
			Logger.log("Error in encryptBenefitAES() : ", "CryptoUtils.java", "CryptoUtils", e, Logger.CRITICAL);
		}

		return s.toUpperCase();

	}

	// RGUtil
	public static String decryptBenefitAES(String groupId, String key, String encryptedString) throws Exception {

		String AES_IV = "PGKEYENCDECIVSPC";

		SecretKeySpec skeySpec = null;

		IvParameterSpec ivspec = null;

		Cipher cipher = null;

		byte[] textDecrypted = null;

		try {
			byte[] b = hexStringToByteArray(encryptedString);

			skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");

			ivspec = new IvParameterSpec(AES_IV.getBytes("UTF-8"));

			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

			cipher.init(Cipher.DECRYPT_MODE, skeySpec, ivspec);

			textDecrypted = cipher.doFinal(b);

		} catch (Exception e) {

			Logger.log("Error in decryptBenefitAES() : ", "CryptoUtils.java", "CryptoUtils", e, Logger.CRITICAL);

		}

		return new String(textDecrypted);

	}

	// RGUtil
	public static String ByteArrayToHexString(byte[] bytes) {
		final char[] hexArray = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };
		char[] hexChars = new char[bytes.length * 2]; // Each byte has two hex characters (nibbles)
		int v;
		for (int j = 0; j < bytes.length; j++) {
			v = bytes[j] & 0xFF; // Cast bytes[j] to int, treating as unsigned value
			hexChars[j * 2] = hexArray[v >>> 4]; // Select hex character from upper nibble
			hexChars[j * 2 + 1] = hexArray[v & 0x0F]; // Select hex character from lower nibble
		}
		return new String(hexChars);
	}

	// RGUtil
	public static byte[] hexStringToByteArray(String s) {
		int len = s.length();
		byte[] data = new byte[len / 2];
		for (int i = 0; i < len; i += 2) {
			data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
		}
		return data;
	}

	// Below classes are not modified as they are used specifically
	// EncryptionDecryptionIFR , EncryptionDecryption2, SymmetricEncryptionDecryption
	
	// to decrypt the value of password coming in request data 
	public static String getDecryptedPasswordFromRequest(String groupId, String input, String secret) {

		if (input == null || input.isEmpty()) {
			return input;
		}

		try {
			byte[] cipherData = Base64.getDecoder().decode(input);
			byte[] saltData = Arrays.copyOfRange(cipherData, 8, 16);

			MessageDigest md5 = MessageDigest.getInstance("MD5");
			final byte[][] keyAndIV = generateKeyAndIV(groupId, 32, 16, 1, saltData, secret.getBytes(StandardCharsets.UTF_8), md5);
			SecretKeySpec key = new SecretKeySpec(keyAndIV[0], "AES");
			IvParameterSpec iv = new IvParameterSpec(keyAndIV[1]);

			byte[] encrypted = Arrays.copyOfRange(cipherData, 16, cipherData.length);
			Cipher aesCBC = Cipher.getInstance("AES/CBC/PKCS5Padding");
			aesCBC.init(Cipher.DECRYPT_MODE, key, iv);
			byte[] decryptedData = aesCBC.doFinal(encrypted);
			String decryptedText = new String(decryptedData, StandardCharsets.UTF_8);
			return decryptedText;

		} catch (Exception e) {
			Logger.log("Error in getDecryptedPasswordFromRequest() : " + input, "CryptoUtils.java", "CryptoUtils", e, Logger.CRITICAL, groupId);
		}

		return input;
	}

	public static byte[][] generateKeyAndIV(String groupId, int keyLength, int ivLength, int iterations, byte[] salt, byte[] password, MessageDigest md) {

		int digestLength = md.getDigestLength();
		int requiredLength = (keyLength + ivLength + digestLength - 1) / digestLength * digestLength;
		byte[] generatedData = new byte[requiredLength];
		int generatedLength = 0;

		try {
			md.reset();

			// Repeat process until sufficient data has been generated
			while (generatedLength < keyLength + ivLength) {

				// Digest data (last digest if available, password data, salt if available)
				if (generatedLength > 0)
					md.update(generatedData, generatedLength - digestLength, digestLength);
				md.update(password);
				if (salt != null)
					md.update(salt, 0, 8);
				md.digest(generatedData, generatedLength, digestLength);

				// additional rounds
				for (int i = 1; i < iterations; i++) {
					md.update(generatedData, generatedLength, digestLength);
					md.digest(generatedData, generatedLength, digestLength);
				}

				generatedLength += digestLength;
			}

			// Copy key and IV into separate byte arrays
			byte[][] result = new byte[2][];
			result[0] = Arrays.copyOfRange(generatedData, 0, keyLength);
			if (ivLength > 0)
				result[1] = Arrays.copyOfRange(generatedData, keyLength, keyLength + ivLength);

			return result;

		} catch (DigestException e) {
			Logger.log("Error in generateKeyAndIV() ", "CryptoUtils.java", "CryptoUtils", e, Logger.CRITICAL, groupId);

			return null;
		} finally {
			Arrays.fill(generatedData, (byte) 0);
		}

	}
	
	public static String decryptPswd(String salt, String iv, String ciphertext)
	{
		String res = "";
		try
		{
			int keySize = 128;
			int itterations = 10000;
			
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
			KeySpec spec = new PBEKeySpec("bSR9AyrJ3mATb7rM2".toCharArray(), hex(salt), itterations, keySize);
			SecretKey key = new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
			
			//byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, iv, base64(ciphertext));
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(hex(iv)));
			byte[] decrypted2 = cipher.doFinal(base64(ciphertext));
			res = new String(decrypted2, "UTF-8");
		}
		catch(Throwable t)
		{
			Logger.log("decryptPswd error in CryptoUtils "+t , "CryptoUtils.java", "CryptoUtils", t, Logger.CRITICAL);
			
		}
		return res;
	}

	public static String base64(byte[] bytes) {
	    return DatatypeConverter.printBase64Binary(bytes);
	}
	
	public static byte[] base64(String str) {
	    return DatatypeConverter.parseBase64Binary(str);
	}
	
	public static String hex(byte[] bytes) {
	    return DatatypeConverter.printHexBinary(bytes);
	}
	
	public static byte[] hex(String str) {
	    return DatatypeConverter.parseHexBinary(str);
	}
	
	private IllegalStateException fail(Exception e) {
	    return new IllegalStateException(e);
	}
	
	private  boolean isNumber(String userId) {
		try{
			Double.parseDouble(userId);
			return true;
		}catch (NumberFormatException e) {
			return false;
		}
	}
	
	// FDB Debit
	// RGUtil
	public static String fdbDebitAESEncrypt(String groupId, String request) throws Exception {
		
		String key = EnvProperties.getPropertyValue("FDB_DEBIT_AES_KEY");
		String iv = EnvProperties.getPropertyValue("FDB_DEBIT_AES_IV");
		byte[] encryptedText = null;

		IvParameterSpec ivspec = null;

		SecretKeySpec skeySpec = null;

		Cipher cipher = null;

		byte[] text = null;

		String s = null;

		try {
			ivspec = new IvParameterSpec(iv.getBytes("UTF-8"));

			skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");

			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

			cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ivspec);

			text = request.getBytes("UTF-8");

			encryptedText = cipher.doFinal(text);

			s = ByteArrayToHexString(encryptedText);
		} catch (Exception e) {
			Logger.log("Error in fdbDebitAESEncrypt() : ", "CryptoUtils.java", "CryptoUtils", e, Logger.CRITICAL,groupId);
		}

		return s.toUpperCase();
	}
		
	// RGUtil
	public static String fdbDebitAESDecrypt(String groupId, String response) throws Exception {
		
		String key = EnvProperties.getPropertyValue("FDB_DEBIT_AES_KEY");
		String iv = EnvProperties.getPropertyValue("FDB_DEBIT_AES_IV");
		
		SecretKeySpec skeySpec = null;

		IvParameterSpec ivspec = null;

		Cipher cipher = null;

		byte[] textDecrypted = null;
		
		String finalText = "";

		try {
			byte[] b = hexStringToByteArray(response);

			skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");

			ivspec = new IvParameterSpec(iv.getBytes("UTF-8"));

			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

			cipher.init(Cipher.DECRYPT_MODE, skeySpec, ivspec);

			textDecrypted = cipher.doFinal(b);
			
			finalText = new String(textDecrypted);

		} catch (Exception e) {

			Logger.log("Error in fdbDebitAESDecrypt() : ", "CryptoUtils.java", "CryptoUtils", e, Logger.CRITICAL,groupId);

		}

		return finalText;
	}

//	public static void main(String[] args) {
//		String decrypted = getDecryptedPasswordFromRequest("RG", "U2FsdGVkX1/YYWDTAmdJpev6GYoyod1cL3y4CF8TYEs=", "1184584111");
//	}
}
