package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.TimeZone;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;

import org.bouncycastle.crypto.InvalidCipherTextException;
import org.bouncycastle.crypto.engines.AESEngine;
import org.bouncycastle.crypto.modes.GCMBlockCipher;
import org.bouncycastle.crypto.params.AEADParameters;
import org.bouncycastle.crypto.params.KeyParameter;

public class EncryptionHmacUtil 
{
	private  final String ASYMMETRIC_ALGO = "RSA/ECB/PKCS1Padding";
	private  final int SYMMETRIC_KEY_SIZE = 256;

	/**
	 * Encrypts given data using UIDAI public key
	 * 
	 * @param Certificate
	 *            object corresponding to .cer file representing public key. For
	 *            example, UIDAI public key file
	 * @param data
	 *            Data to encrypt
	 * @return Encrypted data
	 * @throws IOException
	 * @throws GeneralSecurityException
	 */
	public byte[] encryptUsingPublicKey(X509Certificate certificate, byte[] data, String groupId) 
	{
		byte[] key = null;
		
		try
		{
			// encrypt the session key with the public key
			Cipher pkCipher = Cipher.getInstance(ASYMMETRIC_ALGO);
			pkCipher.init(Cipher.ENCRYPT_MODE, certificate.getPublicKey());
			key = pkCipher.doFinal(data);
		}
		catch (Throwable t) 
		{
			Logger.log("Error while calling encryptUsingPublicKey" , "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}
		
		return key;
	}

	/**
	 * Encrypts given data using session key
	 * 
	 * @param skey
	 *            Session key
	 * @param data
	 *            Data to encrypt
	 * @return Encrypted data
	 * @throws InvalidCipherTextException
	 * @throws BadPaddingException
	 * @throws IllegalBlockSizeException
	 * @throws InvalidAlgorithmParameterException
	 * @throws InvalidKeyException
	 * @throws NoSuchPaddingException
	 * @throws NoSuchProviderException
	 * @throws NoSuchAlgorithmException
	 * @throws IllegalStateException 
	 */
	public byte[] encryptUsingSessionKey(byte[] skey, byte[] data, byte[] ts, String groupId) 
	{
		byte[] encMsg = null;
		
		try
		{
			//Last 12-bytes of ts as IV or Nonce
			byte[] iv = new byte[12]; 
			System.arraycopy(ts, ts.length-12, iv, 0,iv.length);
			
			//Last 16-bytes of ts as AAD
			byte[] aad = new byte[16]; 
			System.arraycopy(ts, ts.length-16, aad,0, aad.length);
			
			// Authenticated Encryption with Associated Data (AEAD)
			AEADParameters parameters = new AEADParameters( new KeyParameter(skey), 128, iv, aad); 
			
			GCMBlockCipher gcmEngine = new GCMBlockCipher(new AESEngine()); 
			gcmEngine.init(true, parameters);
			encMsg = new byte[gcmEngine.getOutputSize(data.length)]; 
			int encLen = gcmEngine.processBytes(data, 0, data.length, encMsg, 0);
			encLen += gcmEngine.doFinal(encMsg, encLen);
		}
		catch (Throwable t) 
		{
			Logger.log("Error while calling encryptUsingSessionKey" , "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}
		return encMsg;
	}

	/**
	 * Creates a AES key that can be used as session key (skey)
	 * 
	 * @return
	 * @throws NoSuchAlgorithmException
	 * @throws NoSuchProviderException
	 */
	public byte[] generateSessionKey(String groupId)
	{
		byte[] key = null;
		
		try
		{
			KeyGenerator kgen = KeyGenerator.getInstance("AES");
			kgen.init(SYMMETRIC_KEY_SIZE);
			SecretKey symmetricKey = kgen.generateKey();
			key = symmetricKey.getEncoded();
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while calling generateSessionKey" , "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}
		
		return key;
	}

	/**
	 * Returns UIDAI certificate's expiry date in YYYYMMDD format using GMT time
	 * zone. It can be used as certificate identifier
	 * 
	 * @param Certificate
	 *            object corresponding to .cer file representing public key. For
	 *            example, UIDAI public key file
	 * @return Certificate identifier for UIDAI public certificate
	 */
	public String getCertificateIdentifier(X509Certificate certificate, String groupId) 
	{
		String dateForm = "";
		
		try
		{
			SimpleDateFormat ciDateFormat = new SimpleDateFormat("yyyyMMdd");
			ciDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
			dateForm = ciDateFormat.format(certificate.getNotAfter());
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while calling getCertificateIdentifier" , "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}
		
		return dateForm;
	}
	
	public HashMap<String, String> createHmac(String otp, String environment, String groupId) 
	{
		String pidts = getCurrentFormattedTimestamp(groupId);
		String piddd = "<Pid ts=\"" + pidts + "\" ver=\"2.0\" wadh=\"\">"
				+ "   <Pv otp=\"" + otp + "\" />" + "</Pid>";
		try 
		{
			return createAadhaarAuthData(piddd.getBytes(), pidts, piddd,environment,groupId);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while calling newaadhaar" , "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}
		
		return null;
	}

	private static String getCurrentFormattedTimestamp(String groupId)
	{
		String formattedDate = "";
		
		try
		{
			// (IST only) pidTimestamp Format: "2015-12-31T23:59:59"
			Date date = new Date(System.currentTimeMillis());
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
			formattedDate = dateFormat.format(date);
		}
		catch (Throwable t) 
		{
			Logger.log("Error while calling getCurrentFormattedTimestamp", "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}
		
		return formattedDate;
	}

	public HashMap createAadhaarAuthData(byte[] pidBytes, String pidTimestamp,String piddd, String environment, String groupId)
	{
		HashMap<String, String> hashMap = new HashMap<>();		
		X509Certificate cert = null;
		
		try 
		{
			// Load UIDAI public key based on environment
			cert = getUidaiPublicCertificate(environment, groupId);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while calling getUidaiPublicCertificate", "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}
		
		EncryptionHmacUtil encryptionUtil = new EncryptionHmacUtil();
		
		try 
		{
			byte[] skeydata = encryptionUtil.generateSessionKey(groupId);
			byte[] encryptedSessionKey = encryptionUtil.encryptUsingPublicKey(cert, skeydata,groupId);

			byte[] encryptedPid = encryptionUtil.encryptUsingSessionKey(skeydata, pidBytes, pidTimestamp.getBytes(), groupId);
			// byte[] hmac = HashUtil.generateSha256Hash(plainPid);
			byte[] hmac = getSHA256Hash(pidBytes,groupId);
			byte[] encryptedHmacBytes = encryptionUtil.encryptUsingSessionKey(skeydata, hmac, pidTimestamp.getBytes(), groupId);

			String certificateIdentifier = encryptionUtil.getCertificateIdentifier(cert, groupId);
			// Need to append TimeStamp bytes before the encrypted PID byte
			byte[] c = new byte[pidTimestamp.getBytes().length + encryptedPid.length];
			System.arraycopy(pidTimestamp.getBytes(), 0, c, 0,pidTimestamp.getBytes().length);
			System.arraycopy(encryptedPid, 0, c,pidTimestamp.getBytes().length, encryptedPid.length);

			// pid.format
			String pidFormat = "X";
			// pid.value

			String encryptedPidInBase64 = Base64.getEncoder().encodeToString(c);
			
			String encryptedHmacInBase64 = Base64.getEncoder().encodeToString(encryptedHmacBytes);
			String sessionKey = Base64.getEncoder().encodeToString(encryptedSessionKey);

			// now we need to prepare the hashmap

			hashMap.put("HMAC", encryptedHmacInBase64);
			hashMap.put("PID", encryptedPidInBase64);
			hashMap.put("SKEY", sessionKey);
			hashMap.put("CI", certificateIdentifier);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while calling getUidaiPublicCertificate outer", "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}
		
		return hashMap;
	}

	private static byte[] getSHA256Hash(byte[] data, String groupId) 
	{
		byte[] hash = null;
		
		try 
		{
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			hash = digest.digest(data);
		}
		catch (Throwable t) 
		{
			Logger.log("Error while calling getSHA256Hash", "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		}

		return hash;
	}

	public X509Certificate getUidaiPublicCertificate(String environment, String groupId)
	{
		String httpsecure = EnvProperties.getValue("KYCDOCPATH");
		
		String filePath = httpsecure+environment;
		
		Logger.log("filePath : " + filePath, "EncryptionHmacUtil.java", "EncryptionHmacUtil", null, Logger.INFO, groupId);
		
		File file = new File(filePath);
        
        FileInputStream is = null;
		CertificateFactory certFactory = null;
		
		try
		{
			certFactory = CertificateFactory.getInstance("X509");			
			is = new FileInputStream(file);
			X509Certificate cert = (X509Certificate) certFactory.generateCertificate(is);
			is.close();
			
			return cert;			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while calling generateCertificate", "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
		} 
		finally 
		{
			if(null != is) 
			{
				try 
				{
					is.close();
				} 
				catch (Throwable t) 
				{
					Logger.log("Error while calling generateCertificate outer", "EncryptionHmacUtil.java", "EncryptionHmacUtil", t, Logger.CRITICAL, groupId);
				} 
			}
		}
		return null;
	}
}
