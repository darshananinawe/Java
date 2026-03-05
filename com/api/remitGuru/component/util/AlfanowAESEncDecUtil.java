package com.api.remitGuru.component.util;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import java.security.SecureRandom;
import java.util.Base64;

public class AlfanowAESEncDecUtil {
	

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String SECRET_KEY_FACTORY = "PBKDF2WithHmacSHA1";
    private static final String SECRET_KEY_ALGO = "AES";
    private static final int KEY_SIZE = 256;
    private static final int ITERATION_COUNT = 65536;
    private static final int IV_SIZE = 16;
    private static final byte[] SALT = "SALT1234".getBytes(); // can make this dynamic if needed.

    private static SecretKeySpec getSecretKeySpec(String groupId) throws Exception {
    	Logger.log("\n 23 getSecretKeySpec START." , "AESEncDecUtil.java", "AESEncDecUtil", null, Logger.INFO, groupId);
        String secretKey = EnvProperties.getPropertyValue("ALN_AES256_ENC_DEC_KEY");
    	//String secretKey = "Alfanow2025!StrongMasterKy";

        PBEKeySpec keySpec = new PBEKeySpec(secretKey.toCharArray(), SALT, ITERATION_COUNT, KEY_SIZE);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(SECRET_KEY_FACTORY);
        byte[] keyBytes = factory.generateSecret(keySpec).getEncoded();
        Logger.log("\n 29 getSecretKeySpec END." , "AESEncDecUtil.java", "AESEncDecUtil", null, Logger.INFO, groupId);
        return new SecretKeySpec(keyBytes, SECRET_KEY_ALGO);
    }

    public static String encrypt(String plainText, String groupId) throws Exception {
    	
    	Logger.log("\n 34 plainText : "+ plainText , "AESEncDecUtil.java", "AESEncDecUtil", null, Logger.INFO, groupId);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        SecretKeySpec secretKeySpec = getSecretKeySpec(groupId);

        byte[] iv = new byte[IV_SIZE];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivParams = new IvParameterSpec(iv);

        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParams);
        byte[] encrypted = cipher.doFinal(plainText.getBytes("UTF-8"));

        byte[] encryptedIvAndText = new byte[IV_SIZE + encrypted.length];
        System.arraycopy(iv, 0, encryptedIvAndText, 0, IV_SIZE);
        System.arraycopy(encrypted, 0, encryptedIvAndText, IV_SIZE, encrypted.length);

        Logger.log("\n 50 ENC DONE " , "AESEncDecUtil.java", "AESEncDecUtil", null, Logger.INFO, groupId);
        return Base64.getEncoder().encodeToString(encryptedIvAndText);
    }

    public static String decrypt(String encryptedData, String groupId) throws Exception {
    	Logger.log("\n 55 DEC encryptedData : " + encryptedData , "AESEncDecUtil.java", "AESEncDecUtil", null, Logger.INFO, groupId);
        byte[] encryptedIvTextBytes = Base64.getDecoder().decode(encryptedData);

        byte[] iv = new byte[IV_SIZE];
        System.arraycopy(encryptedIvTextBytes, 0, iv, 0, IV_SIZE);

        int encryptedSize = encryptedIvTextBytes.length - IV_SIZE;
        byte[] encryptedBytes = new byte[encryptedSize];
        System.arraycopy(encryptedIvTextBytes, IV_SIZE, encryptedBytes, 0, encryptedSize);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        SecretKeySpec secretKeySpec = getSecretKeySpec(groupId);
        IvParameterSpec ivParams = new IvParameterSpec(iv);

        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParams);
        byte[] decrypted = cipher.doFinal(encryptedBytes);

        Logger.log("\n 72 DEC decrypted : " + decrypted , "AESEncDecUtil.java", "AESEncDecUtil", null, Logger.INFO, groupId);
        return new String(decrypted, "UTF-8");
    }

	public static void main(String[] args) {
		try {
            String groupId = "ALN";  
            
            String[] testStrings = {
                "12345678", //8
                "98765432101234567890", //20
                "987654321012345678901234567890" //30
            };

            for (String testString : testStrings) {
                System.out.println("====================================");
                System.out.println("Original Text: " + testString);

                String encrypted = encrypt(testString, groupId);
                System.out.println("Encrypted: " + encrypted);
                System.out.println("Encrypted Length: " + encrypted.length());

                String decrypted = decrypt(encrypted, groupId);
                System.out.println("Decrypted: " + decrypted);

                if (testString.equals(decrypted)) {
                    System.out.println("Passed: Decryption matches original.");
                } else {
                    System.out.println("Failed: Decryption does not match original!");
                }
            }

        } catch (Exception e) {
            Logger.log("Error in encryption" + e , "AESEncDecUtil.java", "AESEncDecUtil", null, Logger.CRITICAL);
        }

	}

}
