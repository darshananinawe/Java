package com.api.remitGuru.component.util;

import java.io.ByteArrayInputStream;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import com.api.remitGuru.component.environment.CERTCONST;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEEncrypter;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.AESDecrypter;
import com.nimbusds.jose.crypto.AESEncrypter;
import com.nimbusds.jose.crypto.ECDHEncrypter;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jose.crypto.RSAEncrypter;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.util.Base64URL;
import com.nimbusds.jose.util.JSONObjectUtils;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

public class IIBEncrypter {
	public static String getAESEncrypted(String decstring, String lo_key) {
		try {
			EncryptionDecryptionIFR vbpe = new EncryptionDecryptionIFR();
			vbpe.initEncrypt(lo_key);
			return vbpe.getEncryptedString(decstring);
		} catch (Throwable t) {
			Logger.log("Error while encryption", "IIBEncrypter.java", "IIBEncrypter", t, Logger.CRITICAL);
		}

		return decstring;
	}

	public static String getAESDecrypted(String encstring, String lo_key) {
		try {
			EncryptionDecryptionIFR vbpe = new EncryptionDecryptionIFR();
			vbpe.initDecrypt(lo_key);
			return vbpe.getDecryptedString(encstring);
		} catch (Throwable t) {
			Logger.log("Error while decryption", "IIBEncrypter.java", "IIBEncrypter", t, Logger.CRITICAL);
		}
		return encstring;
	}

	SecretKey key = null;
	IBLAPIRequest iblRequest;
	String env;
	String encodedKey = null;

	public String getIBLPayload(String payload, String env) throws Exception {
		KeyGenerator keyGen;
		String json = null;
		IBLAPIRequest iblRequest = new IBLAPIRequest();

		try {
			keyGen = KeyGenerator.getInstance("AES");

			keyGen.init(256);
			key = keyGen.generateKey();
			// WRITE THE KEY TO BASE64 STRING
			byte[] rawData = key.getEncoded();
			String encodedKey = hex(rawData);

			// ENCRYPT BASE64 SYMMETRIC KEY STRING WITH RSA PUBLIC KEY

			String encKey = encryptSymmKey(encodedKey, env);
			iblRequest.setKey(encKey);
			iblRequest.setBit(0);

			// ENCRYPT THE PAYLOAD WITH AES KEY GENERATED

			// byte[] key=secretKey.getEncoded();
			Payload pl = new Payload(payload);
			JWEHeader jweHeader = new JWEHeader.Builder(JWEAlgorithm.A256KW, EncryptionMethod.A256GCM).build();
			JWEObject jweObject = new JWEObject(jweHeader, pl);
			jweObject.encrypt(new AESEncrypter(key));
			String encryptedPayload = jweObject.serialize();

			iblRequest.setData(encryptedPayload);

			ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
			json = ow.writeValueAsString(iblRequest);
		} catch (Throwable t) {
			Logger.log("Error while getIBLPayload", "IIBEncrypter.java", "IIBEncrypter", t, Logger.CRITICAL);
		}

		return json;
	}

	public  String decrypt(String encryptedResponse) throws Exception 
	{
		// DECRYPT THE PAYLOAD
		Payload pl = null;
		
		try 
		{
			JWEObject decJweObject = JWEObject.parse(encryptedResponse);
			decJweObject.decrypt(new AESDecrypter(key));

			// Get the plain text
			pl = decJweObject.getPayload();
		}
		catch (Throwable t) 
		{
			Logger.log("Error while encryptSymmKey", "IIBEncrypter.java", "IIBEncrypter", t, Logger.CRITICAL);
		}
   		
		return pl.toString();
	}
	
	private String encryptSymmKey(String symmkey, String env) 
	{
		String encryptedPayload = "";

		try 
		{
			RSAPublicKey publicKey = (RSAPublicKey) getPublicKey(env);

			Payload pl = new Payload(symmkey);
			JWEHeader jweHeader = new JWEHeader.Builder(JWEAlgorithm.RSA_OAEP_256, EncryptionMethod.A256GCM).build();
			JWEObject jweObject = new JWEObject(jweHeader, pl);
			jweObject.encrypt(new RSAEncrypter(publicKey));

			encryptedPayload = jweObject.serialize();
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while encryptSymmKey", "IIBEncrypter.java", "IIBEncrypter", t, Logger.CRITICAL);
		}

		return encryptedPayload;
	}

	private static String hex(byte[] bytes) 
	{
		StringBuilder result = new StringBuilder();
		for (byte b : bytes) {
			result.append(String.format("%02x", b));
		}

		return result.toString();
	}

	private static byte[] parseHexStr2Byte(String hexStr) 
	{
		if (hexStr.length() < 1)
			return null;
		byte[] result = new byte[hexStr.length() / 2];

		for (int i = 0; i < hexStr.length() / 2; i++) {
			int high = Integer.parseInt(hexStr.substring(i * 2, i * 2 + 1), 16);
			int low = Integer.parseInt(hexStr.substring(i * 2 + 1, i * 2 + 2), 16);
			result[i] = (byte) (high * 16 + low);
		}

		return result;
	}

	private static PublicKey publicKey;

	protected static PublicKey getPublicKey(String env) 
	{
		try 
		{
			if(publicKey == null) 
			{
				synchronized ("1") 
				{
					if (publicKey == null)
						// publicKey = setPublicKey();
						initEncryption(CERTCONST.getCert(env));
					
					Logger.log("got into init encryption", "IIBEncrypter.java", "IIBEncrypter", null, Logger.INFO);
				}
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while getPublicKey", "IIBEncrypter.java", "IIBEncrypter", t, Logger.CRITICAL);
		}

		return publicKey;
	}
	
	public static void initEncryption(String keyString) throws CertificateException 
	{	 	   
    	byte[] decodedCertificate = Base64.getDecoder().decode(keyString.getBytes());
	    CertificateFactory certificateFactory;
	    X509Certificate  certificate = null;

	    try 
	    {
	         certificateFactory = CertificateFactory.getInstance("X.509");
	         certificate = (X509Certificate) certificateFactory.generateCertificate(new  ByteArrayInputStream(decodedCertificate));
	    } 
	    catch (CertificateException e) 
	    {
	    	Logger.log("Error while initEncryption", "IIBEncrypter.java", "IIBEncrypter", e, Logger.CRITICAL);
    	}
	    
    	publicKey = certificate.getPublicKey();
    }
	
	// generateEncryptedJWT - EncriptedBody For Voo Partner 
	public static String generateEncryptedJWT(String jsonPayload, String signingJwkJson, String encX, String encY, String encKid,
			String subject, String issuer) throws Exception {

		// ===== 1. Your Signing Private JWK =====
		ECKey signingJwk = ECKey.parse(signingJwkJson);

		// ===== 2. VoooConnect Public Encryption Key =====
		Base64URL xCoord = new Base64URL(encX);
		Base64URL yCoord = new Base64URL(encY);

		ECKey encryptionJwk = new ECKey.Builder(Curve.P_256, xCoord, yCoord).keyUse(KeyUse.ENCRYPTION).keyID(encKid)
				.algorithm(JWEAlgorithm.ECDH_ES_A128KW).build();

		// ===== 3. Convert Payload =====
		Map<String, Object> payloadObject = JSONObjectUtils.parse(jsonPayload);

		// ===== 4. Create Claims =====
		JWTClaimsSet claimsSet = new JWTClaimsSet.Builder().subject(subject).issuer(issuer).claim("payload", payloadObject)
				.issueTime(new Date()).expirationTime(new Date(new Date().getTime() + 5 * 60 * 1000)).build();

		// ===== 5. Sign JWT =====
		SignedJWT signedJWT = new SignedJWT(
				new JWSHeader.Builder(JWSAlgorithm.ES256).keyID(signingJwk.getKeyID()).type(JOSEObjectType.JWT).build(),
				claimsSet);

		JWSSigner signer = new ECDSASigner(signingJwk);
		signedJWT.sign(signer);

		String signedToken = signedJWT.serialize();

		// ===== 6. Encrypt JWT =====
		JWEHeader jweHeader = new JWEHeader.Builder(JWEAlgorithm.ECDH_ES_A128KW, EncryptionMethod.A256GCM)
				.contentType("JWT").keyID(encryptionJwk.getKeyID()).build();

		JWEObject jweObject = new JWEObject(jweHeader, new Payload(signedToken));

		JWEEncrypter encrypter = new ECDHEncrypter(encryptionJwk.toECPublicKey());
		jweObject.encrypt(encrypter);

		return jweObject.serialize();
	}
}
