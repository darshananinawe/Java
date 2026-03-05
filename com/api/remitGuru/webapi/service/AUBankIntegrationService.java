package com.api.remitGuru.webapi.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.KeySpec;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;
import java.util.regex.Pattern;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.codec.binary.Hex;
import org.json.JSONObject;
import org.json.JSONArray;
import com.api.remitGuru.component.domain.Group;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.AUBankIntegration;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EncryptionHmacUtil;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.NameMatch;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.GroupCurrencyRateController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.PromoCodeController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.AUBankIntegrationGenerateOTPRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankIntegrationNTBRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankIntegrationResponseDTO;
import com.api.remitGuru.webapi.entity.AUBankSSODetailsRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankSSODetailsResponseDTO;
import com.api.remitGuru.webapi.entity.AUBankSinglepayoutReqDTO;
import com.api.remitGuru.webapi.entity.AUBankWebHookIntegrationDTO;
import com.api.remitGuru.webapi.entity.RazorpayIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.RazorpayIntegrationResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.SwiftGPIResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionDebitAdviceResDTO;
import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.VerificationTokenResponseDTO;
import com.api.remitGuru.webapi.entity.BranchLocatorRequestDTO;
import com.api.remitGuru.webapi.entity.BranchLocatorResponseDTO;
import com.api.remitGuru.webapi.entity.MobileVerificationResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;



public class AUBankIntegrationService {

	public static String encrypt(String keyString, String plaintext, String groupId) throws Exception 
	{
		String serialized = "";
		
		try
		{
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
			PBEKeySpec pbeKeySpec = new PBEKeySpec(keyString.toCharArray(), new byte[] { 
					73, 118, 97, 110, 32, 77, 101, 100, 118, 101, 
					100, 101, 118 }, 1000, 384);
			Key secretKey = factory.generateSecret(pbeKeySpec);
			byte[] key = new byte[32];
			byte[] iv = new byte[16];
			System.arraycopy(secretKey.getEncoded(), 0, key, 0, 32);
			System.arraycopy(secretKey.getEncoded(), 32, iv, 0, 16);
			SecretKeySpec secret = new SecretKeySpec(key, "AES");
			AlgorithmParameterSpec ivSpec = new IvParameterSpec(iv);
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(1, secret, ivSpec);
			serialized = Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes("UTF-16LE")));
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR in encryption ", "AUBankIntegrationService.java","AUBankIntegrationService", t, Logger.CRITICAL, groupId);
		}		
		
		return serialized;
	}

	public static String decrypt(String keyString, String encryptedData, String groupId) throws Exception 
	{
		byte[] decryptedBytes = null;
		
		try
		{
			if (encryptedData.startsWith("Bearer "))
				encryptedData = encryptedData.substring(7);
	
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
			PBEKeySpec pbeKeySpec = new PBEKeySpec(keyString.toCharArray(), new byte[]{
					73, 118, 97, 110, 32, 77, 101, 100, 118, 101,
					100, 101, 118}, 1000, 384);
			Key secretKey = factory.generateSecret(pbeKeySpec);
			byte[] key = new byte[32];
			byte[] iv = new byte[16];
			System.arraycopy(secretKey.getEncoded(), 0, key, 0, 32);
			System.arraycopy(secretKey.getEncoded(), 32, iv, 0, 16);
			SecretKeySpec secret = new SecretKeySpec(key, "AES");
			AlgorithmParameterSpec ivSpec = new IvParameterSpec(iv);
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(Cipher.DECRYPT_MODE, secret, ivSpec);
			decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR in encryption ", "AUBankIntegrationService.java","AUBankIntegrationService", t, Logger.CRITICAL, groupId);
		}
		
		return new String(decryptedBytes, "UTF-16LE");
	}
	
	private static final String clientSecret = EnvProperties.getPropertyValue("AU_OTP_SECRET_KEY") == null ? "" : EnvProperties.getPropertyValue("AU_OTP_SECRET_KEY");

	public static String encryptOtp(String msg) throws UnsupportedEncodingException, NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException 
	{
		String key=clientSecret;
    	 if(msg==null || key==null) {
    		 Logger.log("Either msg or key is null! \n msg : "+msg+"\n key : "+key, "AUBankIntegrationService.java", "AUBankIntegrationService", null, Logger.INFO);
    		 return null;
    	 }
    	 byte[] initvar = (EnvProperties.getPropertyValue("AU_OTP_INIT_VAR") == null ? "" : EnvProperties.getPropertyValue("AU_OTP_INIT_VAR")).getBytes();
    	 IvParameterSpec iv=new IvParameterSpec(initvar);
         SecretKeySpec keySpec=new SecretKeySpec(key.getBytes("UTF-8"),"AES");
         Cipher cipher=Cipher.getInstance("AES/CBC/PKCS5PADDING");
         cipher.init(Cipher.ENCRYPT_MODE,keySpec,iv);
         byte[] encrypted = cipher.doFinal(msg.getBytes());
         return Base64.getEncoder().encodeToString(encrypted);		
     }

     public static String decryptOtp(String encryptedString) throws UnsupportedEncodingException, NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
    	 String key=clientSecret;
    	 byte[] initvar = (EnvProperties.getPropertyValue("AU_OTP_INIT_VAR") == null ? "" : EnvProperties.getPropertyValue("AU_OTP_INIT_VAR")).getBytes();;
    	 if(encryptedString==null || key==null) {
    		 Logger.log("Either encryptedString or key is null! \n encryptedString : "+encryptedString+"\n key : "+key, "AUBankIntegrationService.java", "AUBankIntegrationService", null, Logger.INFO);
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
      
     public static String encryptLdap(String plainText, String enckey, String groupId) 
     {
     	String encryptedText = "";
     	try
     	{
     		final Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
     		final byte[] key = enckey.getBytes("UTF-8");
     		final SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
     		final IvParameterSpec ivparameterspec = new IvParameterSpec(key);
     		cipher.init(1, secretKey, ivparameterspec);
     		final byte[] cipherText = cipher.doFinal(plainText.getBytes("UTF8"));
     		final Base64.Encoder encoder = Base64.getEncoder();
     		encryptedText = encoder.encodeToString(cipherText);
     	}
     	catch (Exception E)
     	{
     		Logger.log("Error in encryptLdap", "AUBankIntegrationService.java", "AUBankIntegrationService", E, Logger.CRITICAL, groupId);
     	}
     	return encryptedText;
     }

     public static String decryptLdap(String encryptedText, String deckey, String groupId) 
     {
     	String decryptedText = "";
     	try 
     	{
     		final Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
     		final byte[] dkey = deckey.getBytes("UTF-8");
     		final SecretKeySpec secretKey = new SecretKeySpec(dkey, "AES");
     		final IvParameterSpec ivparameterspec = new IvParameterSpec(dkey);
     		cipher.init(2, secretKey, ivparameterspec);
     		final Base64.Decoder decoder = Base64.getDecoder();
     		final byte[] cipherText = decoder.decode(encryptedText.getBytes("UTF8"));
     		decryptedText = new String(cipher.doFinal(cipherText), "UTF-8");
     	}
     	catch (Exception E) 
     	{
     		Logger.log("Error in decryptLdap", "AUBankIntegrationService.java", "AUBankIntegrationService", E, Logger.CRITICAL, groupId);
     	}
     	return decryptedText;
     }

     /* NTB api encryption decryption logic */
	public static String decryptHandoff(String response, String txnKey, String clientSecret, String groupId)
	{
		String responseString = "";
		
		if(response.indexOf("response") > -1)
		{
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
			
			Map tempRespMap = new HashMap();
			ArrayList reqData = new ArrayList();
			reqData.add(response);
			
			tempRespMap = trjsonp.readJSONRequestData(reqData);
								
			if(tempRespMap != null)
			{
				response = tempRespMap.containsKey("response") ? (String)tempRespMap.get("response") : "";
			}
		}
		
		try
		{
			String randomKey = decryptNTB(txnKey, clientSecret,groupId);
			responseString = decryptNTB(response, randomKey,groupId);
		}
		catch (Throwable E) 
		{
			Logger.log("Error in decryptHandoff", "AUBankIntegrationService.java", "AUBankIntegrationService", E, Logger.CRITICAL, groupId);
	  	}
		
		return responseString;
	}
 	
 	public static HashMap encryptHandoff(String payLoad, String clientSecret, String groupId) 
 	{
 		HashMap<String, String> response = new HashMap();
 		
 		try
 		{
 			java.security.SecureRandom rand = new java.security.SecureRandom();
	 		int randomKey = rand.nextInt(100000000);
	 		String encryptedRequest = encryptNTB(payLoad, String.valueOf(randomKey),groupId);
	 		String txnKey = encryptNTB(String.valueOf(randomKey), clientSecret,groupId);
	 		
	 		response.put("request", encryptedRequest);
	 		response.put("txnKey", txnKey);
 		}
		catch (Throwable E) 
		{
			Logger.log("Error in encryptHandoff", "AUBankIntegrationService.java", "AUBankIntegrationService", E, Logger.CRITICAL, groupId);
	  	}
 		
 		return response;
 	}
 	
 	 private final static byte[] ivs = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
     private final static int keySize = 256;
     private final static int iterationCount = 100;
     private final static String  salt = "00000000000000000000000000000000";
     private final static String ALGO_NAME = "AES";
     private final static String AES_SECRET_KEY_INSTANCE = "PBKDF2WithHmacSHA1";
     private final static String AES_256 = "AES/CBC/PKCS5PADDING";
 	
 	private static SecretKeySpec generateKey(String salt, String passphrase, String groupId)
	{
 		SecretKeySpec key = null;
 		
		try 
		{
			SecretKeyFactory factory = SecretKeyFactory.getInstance(AES_SECRET_KEY_INSTANCE);
			KeySpec spec = new PBEKeySpec(passphrase.toCharArray(), hex(salt), iterationCount, keySize);
			key = new SecretKeySpec(factory.generateSecret(spec).getEncoded(), ALGO_NAME);
		}
		catch (Throwable E) 
		{
			Logger.log("Error in generateKey", "AUBankIntegrationService.java", "AUBankIntegrationService", E, Logger.CRITICAL, groupId);
	  	}

		return key;
	}
 	
	public static String encryptNTB(String value,String key, String groupId) 
	{
		try 
		{
			IvParameterSpec iv = new IvParameterSpec(ivs);
			SecretKeySpec skeySpec = generateKey(salt,key,groupId);
			Cipher cipher = Cipher.getInstance(AES_256);
			cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);

			byte[] encrypted = cipher.doFinal(value.getBytes());

			return org.apache.commons.codec.binary.Base64.encodeBase64String(encrypted);
		} 
		catch (Throwable E) 
		{
			Logger.log("Error in decryptLdap", "AUBankIntegrationService.java", "AUBankIntegrationService", E, Logger.CRITICAL, groupId);
	  	}
		
		return null;
	}

	public static String decryptNTB(String encrypted,String key, String groupId)
	{
		byte[] original = null;
		
		try
		{
			IvParameterSpec iv = new IvParameterSpec(ivs);

			SecretKeySpec skeySpec = generateKey(salt,key,groupId);

			Cipher cipher = Cipher.getInstance(AES_256);
			cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
			original = cipher.doFinal(org.apache.commons.codec.binary.Base64.decodeBase64(encrypted));
		} 
		catch (Throwable E) 
		{
			Logger.log("Error in decryptNTB", "AUBankIntegrationService.java", "AUBankIntegrationService", E, Logger.CRITICAL, groupId);
	  	}

		return new String(original);
	}

	public static String hex(byte[] bytes) 
	{
		return Hex.encodeHexString(bytes);
	}

	public static byte[] hex(String str) throws Throwable
	{
			return Hex.decodeHex(str.toCharArray());
	}
	
	static byte[] getRawBytesFromFile(String path, String groupId) throws FileNotFoundException, IOException 
	{
		byte[] image = null;
		try
		{
			File file = new File(path);
	
			if(file.exists())
			{
				image = new byte[(int)file.length()];
	
				FileInputStream fileInputStream = new FileInputStream(file);
				fileInputStream.read(image);
			}
		} 
		catch (Throwable E) 
		{
			Logger.log("Error in getRawBytesFromFile", "AUBankIntegrationService.java", "AUBankIntegrationService", E, Logger.CRITICAL, groupId);
	  	}
		
		return image;
	}
	 
	public RemitAPIResponseDTO holdMarking(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		String IPOreferenceNo = remitAPIReqDTO.getRgtn();
		
		try
		{
			IPOreferenceNo = remitAPIReqDTO.getRgtn()+UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6);
		}
		catch(Throwable t)
		{	
			IPOreferenceNo = remitAPIReqDTO.getRgtn();
			Logger.log("ERROR: in generating IPOreferenceNo" , "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String accountNumber = "", sendAccId = "";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setTxnRefNo(temp[35] == null ? "" : temp[35]);
			remitAPIReqDTO.setIPOreferenceNo(IPOreferenceNo);
			remitAPIReqDTO.setAuRequestId(temp[35] == null ? "" : temp[35]);
			remitAPIReqDTO.setUserReferenceNumber(temp[35] == null ? "" : temp[35]);			
			remitAPIReqDTO.setTransactionBranch(temp[61] == null ? "" : temp[61]);			
			remitAPIReqDTO.setHoldAmount(temp[67] == null ? "" : temp[67]);	
			remitAPIReqDTO.setCustomerId(temp[150] == null ? "" : temp[150]);

			sendAccId		= (temp[74] == null ? "" : temp[74]).trim();	 //sendAccId
			accountNumber	= (temp[45] == null ? "" : temp[45]).trim();		
		}
				
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
		
		if(!"".equals(accountNumber))
			accountNumber = encDec.decryptString(accountNumber);

		remitAPIReqDTO.setAccountNumber(accountNumber);	
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.holdMarking(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling holdMarking ", "AUBankIntegrationService.java","holdMarking_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		String statusApi = "F";
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{		
				statusApi = "S";
				remitAPIResDTO.setStatus("S");
			}
		}
		
		//for testing
		String CALL_ENQUIRY_FLAG = EnvProperties.getPropertyValue("CALL_ENQUIRY_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("CALL_ENQUIRY_"+remitAPIReqDTO.getGroupId());
		
		if("true".equals(CALL_ENQUIRY_FLAG))
			statusApi = "F";
		
		//to avoid the hold marking api response (for testing)
		if("NA".equals(CALL_ENQUIRY_FLAG))
		{
			statusApi = "S";
			remitAPIResDTO.setStatus("S");
		}
			
		if("F".equalsIgnoreCase(statusApi))
		{
			String status = "F";
			try
			{
				AUBankIntegrationRequestDTO remitAPIReqDTO1 = new AUBankIntegrationRequestDTO();
				
				remitAPIReqDTO1.setGroupId(remitAPIReqDTO.getGroupId());
				remitAPIReqDTO1.setUserId(remitAPIReqDTO.getUserId());
				remitAPIReqDTO1.setRgtn(remitAPIReqDTO.getRgtn());
				
				RemitAPIResponseDTO remitAPIResDTO1 = HoldInquiry(remitAPIReqDTO1);
				
				if(null != remitAPIResDTO1 && "S".equalsIgnoreCase(remitAPIResDTO1.getStatus()))
					status = "S";
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: while calling method HoldInquiry for rgtn : " + remitAPIReqDTO.getTxnRefNo(), "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			//for testing
			String CALL_HOLDMARKING_FLAG = EnvProperties.getPropertyValue("CALL_HOLDMARKING_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("CALL_HOLDMARKING_"+remitAPIReqDTO.getGroupId());
			
			if("true".equals(CALL_HOLDMARKING_FLAG))
				status = "F";
			
			if("S".equalsIgnoreCase(status))
			{
				remitAPIResDTO.setStatus("S");
			}
			else
			{	
				try
				{
					IPOreferenceNo = remitAPIReqDTO.getRgtn()+UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6);
				}
				catch(Throwable t)
				{	
					IPOreferenceNo = remitAPIReqDTO.getRgtn();
					Logger.log("ERROR: in generating IPOreferenceNo 2 " , "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
				
				remitAPIReqDTO.setIPOreferenceNo(IPOreferenceNo);
				
				try
				{
					resultMap = auBankIntg.holdMarking(remitAPIReqDTO);	
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR in calling method holdMarking 2 : " + remitAPIReqDTO.getTxnRefNo(), "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
				
				if(null != resultMap && resultMap.size() > 0)
				{
					if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
					{				
						remitAPIResDTO.setStatus("S");
					}
					else
					{					
						String rgtn = "";
						ArrayList<String> updTxnData = new ArrayList<String>();
						ArrayList rgtnData = new ArrayList();
						WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
						txnQueryCntrl = new TransactionQueriesController();
						
						try
						{
							rgtnData = txnQueryCntrl.getRGTN(remitAPIReqDTO.getTxnRefNo(), remitAPIReqDTO.getGroupId());
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR: TRANSACTIONLIST Could Not Get Records By getRGTN() for rgtn : " + remitAPIReqDTO.getTxnRefNo(), "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
						}
		
						if(rgtnData != null && rgtnData.size() > 0)
						{
							String [] temp	= (String []) rgtnData.get(0);
							rgtn = temp[0];
						}
						
						if(!"".equals(rgtn))
						{
							updTxnData.add(remitAPIReqDTO.getGroupId());//0 groupId
							updTxnData.add("301");//1 Status
							updTxnData.add("30109");//2 SubStatus
							updTxnData.add(rgtn);//3 rgtn
							
							try
							{
								int updateResult = intgCntrl.updateTransactionStatus(updTxnData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
							}
						}
						
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
					}
				}
				else
				{
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
				}
			}
		}
		
		//code to update balance after lien mark
		String UPDATE_BALANCE = EnvProperties.getPropertyValue("UPDATE_BALANCE_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("UPDATE_BALANCE_"+remitAPIReqDTO.getGroupId());
		
		if("S".equalsIgnoreCase(remitAPIResDTO.getStatus() == null ? "" : remitAPIResDTO.getStatus()) && "true".equalsIgnoreCase(UPDATE_BALANCE))
		{
			try
			{
				AUBankIntegrationResponseDTO auBankIntnResponseDTO = new AUBankIntegrationResponseDTO();
				
				auBankIntnResponseDTO = getCustomer360Details(remitAPIReqDTO);
				String AvailableBalance = "", HoldAmount = "";
				
				if(null != auBankIntnResponseDTO && "S".equalsIgnoreCase(auBankIntnResponseDTO.getStatus()))
				{
					String AccountDetails = auBankIntnResponseDTO.getAccountDetails() == null ? "" : auBankIntnResponseDTO.getAccountDetails();

					if(!"".equals(AccountDetails) && AccountDetails.contains("CustomerAccount"))
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(AccountDetails);			
						tempRespMap = trjsonp.readJSONRequestData(reqData);
												
						String CustomerAccount = ((String)tempRespMap.get("CustomerAccount") == null ? "" : (String)tempRespMap.get("CustomerAccount"));
						
						if(!"".equals(CustomerAccount) && CustomerAccount.startsWith("["))
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(CustomerAccount);
																						
							for (int i=0; i<arrJson.length(); i++) //arrJson.length()
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

								if(remitAPIReqDTO.getAccountNumber().trim().equalsIgnoreCase(((String)jsonProductObject.get("AccountId") == null ? "" : (String)jsonProductObject.get("AccountId")).trim()))
								{
									AvailableBalance = jsonProductObject.has("AvailableBalance") ? ((String)jsonProductObject.get("AvailableBalance")).trim() : "0";
									HoldAmount = jsonProductObject.has("HoldAmount") ? ((String)jsonProductObject.get("HoldAmount")).trim() : "0";
									//AvailableBalance = ((String)jsonProductObject.get("BalCombinedAcy") == null ? "" : (String)jsonProductObject.get("BalCombinedAcy"));
								}
							}
						}
					}
				}
				
				try
				{
					BigDecimal avaiBal = new BigDecimal((!"".equals(AvailableBalance == null ? "" : AvailableBalance) ? AvailableBalance : "0"));
					BigDecimal holdAmt = new BigDecimal((!"".equals(HoldAmount == null ? "" : HoldAmount) ? HoldAmount : "0"));				
					
					AvailableBalance = ""+avaiBal.subtract(holdAmt);
				}
				catch(Throwable t)
				{
					Logger.log("Error while subtracting available balance : " + AvailableBalance, "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				if(!"".equals(AvailableBalance) && !"".equals(sendAccId))
				{
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(remitAPIReqDTO.getGroupId());	//0
					reqData.add(remitAPIReqDTO.getUserId());	//1
					reqData.add(remitAPIReqDTO.getUserId());	//loginId 2
					reqData.add("");							//3		
					reqData.add("");							//4
					reqData.add("");		//5
					reqData.add("");		//6
					reqData.add("");	//7
					reqData.add("");	//8	
					reqData.add("");	//9	
					reqData.add("");	//10	
					reqData.add("");	//11
					reqData.add("");	//12
					reqData.add("");	//13
					reqData.add("");	//14
					reqData.add("");	//15
					reqData.add("");	//16
					reqData.add("");	//17 branchCode
					reqData.add("");	//18
					reqData.add("");	//19
					reqData.add("");	//20 branchname
					reqData.add("");	//21
					reqData.add(sendAccId);	//22
					reqData.add(AvailableBalance);	//23 field1
					reqData.add("");		//24 recordstatus
					
					int updResult = -1;
					AccountController accCntrl = new AccountController();
					
					try
					{
						updResult  = accCntrl.modifySenderAccount(reqData);
					}
					catch(Throwable t)
					{
						Logger.log("4003 Error in modifySenderAccount ", "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getCustomer360Details for checkbalance" , "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		return remitAPIResDTO;
	}

	public AUBankIntegrationResponseDTO getCustomer360Details(AUBankIntegrationRequestDTO remitAPIReqDTO)  throws Throwable
	{
		AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("transactionBranch", "transactionBranch", remitAPIReqDTO.getTransactionBranch());
		siteValidation.checkSpaceValueEntered("transactionBranch", "transactionBranch", remitAPIReqDTO.getTransactionBranch());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		String referenceNo = "";
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setReferenceNumber(referenceNo);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: in generating referenceNo" , "AUBankIntegrationService.java", "getCustomer360Details_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.getCustomer360Details(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getCustomer360Details ", "AUBankIntegrationService.java","getCustomer360Details_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				String res = (resultMap.get("resp") == null ? "" : resultMap.get("resp")).trim();
				
				if("360".equalsIgnoreCase(remitAPIReqDTO.getCustDataType()))
				{
					String Country = "",  FirstName = "", LastName = "", address = "", Line1 = "", Line2 = "", Line3 = "", City = "", State = "", Zip = "", Sex = "Male", PAN = "", CustomerId = "", MobileNumber = "", EmailAddress = "", BirthDateText = "", HomeBranch = "", BankShortName = "", CustomerType = "", AccountId = "", AvailableBalance = "", CurrentStatus = "", ModuleCode = "", FlgInoperativePan = "", MidName = "", CustomerFullName = "";

					Boolean ssoSucc = false;
					HashMap<String, Object> respMap = new HashMap<String, Object> ();

					RemitAPIResponseDTO remitAPIResDTO1 = new RemitAPIResponseDTO();
										
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);			
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(null != tempRespMap)
						{
							String isSpecifiedCustomer = (String)tempRespMap.get("isSpecifiedCustomer") == null ? "" : (String)tempRespMap.get("isSpecifiedCustomer");
							String CustomerResponse = (String)tempRespMap.get("CustomerResponse") == null ? "" : (String)tempRespMap.get("CustomerResponse");
							String AccountDetails = (String)tempRespMap.get("AccountDetails") == null ? "" : (String)tempRespMap.get("AccountDetails");
								
							if(CustomerResponse.contains("CustomerBasicInquiry"))
							{						
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(CustomerResponse);			
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String CustomerBasicInquiry = ((String)tempRespMap.get("CustomerBasicInquiry") == null ? "" : (String)tempRespMap.get("CustomerBasicInquiry"));
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(CustomerBasicInquiry);			
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String CustomerAddress = ((String)tempRespMap.get("CustomerAddress") == null ? "" : (String)tempRespMap.get("CustomerAddress"));
								String CustomerName = ((String)tempRespMap.get("CustomerName") == null ? "" : (String)tempRespMap.get("CustomerName"));
								CustomerFullName = (tempRespMap.containsKey("CustomerFullName") ? (String)tempRespMap.get("CustomerFullName") : "").trim();
								
								CustomerId = ((String)tempRespMap.get("CustomerId") == null ? "" : (String)tempRespMap.get("CustomerId"));
								MobileNumber = ((String)tempRespMap.get("MobileNumber") == null ? "" : (String)tempRespMap.get("MobileNumber"));
								EmailAddress = ((String)tempRespMap.get("EmailAddress") == null ? "" : (String)tempRespMap.get("EmailAddress"));
								BirthDateText = ((String)tempRespMap.get("BirthDateText") == null ? "" : (String)tempRespMap.get("BirthDateText"));
								PAN = ((String)tempRespMap.get("PAN") == null ? "" : (String)tempRespMap.get("PAN"));
								FlgInoperativePan = ((String)tempRespMap.get("FlgInoperativePan") == null ? "" : (String)tempRespMap.get("FlgInoperativePan"));
								Sex = ((String)tempRespMap.get("Sex") == null ? "" : (String)tempRespMap.get("Sex"));
								//BankShortName = ((String)tempRespMap.get("BankShortName") == null ? "" : (String)tempRespMap.get("BankShortName"));
								CustomerType = (((String)tempRespMap.get("CategoryType") == null ? "" : (String)tempRespMap.get("CategoryType"))).replaceAll("\\s+", "").trim().toUpperCase();
								
								if(!"".equals(CustomerType) && "INDIVIDUAL-FULLKYC,INDIVIDUALBUSINESS,INDIVIDUALSENIORCITIZEN-FULLKYC,".indexOf(CustomerType+",") > -1)
									CustomerType = "LRS";
								
								if(!"".equals(CustomerType) && "INDIVIDUAL-NRE,".indexOf(CustomerType+",") > -1)
									CustomerType = "NRE";
								
								if(!"".equals(CustomerType) && "INDIVIDUAL-NRI,".indexOf(CustomerType+",") > -1)
									CustomerType = "NRE"; //NRI
								
								if(!"".equals(CustomerType) && "NRONONITR,".indexOf(CustomerType+",") > -1)
									CustomerType = "NRO";
								
								CustomerType = ((String)tempRespMap.get("CustomerType") == null ? "" : (String)tempRespMap.get("CustomerType")).trim();
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(CustomerAddress);
								tempRespMap = trjsonp.readJSONRequestData(reqData);
										
								Line1 = ((String)tempRespMap.get("Line1") == null ? "" : (String)tempRespMap.get("Line1"));			
								Line2 = ((String)tempRespMap.get("Line2") == null ? "" : (String)tempRespMap.get("Line2"));			
								Line3 = ((String)tempRespMap.get("Line3") == null ? "" : (String)tempRespMap.get("Line3"));			
								City = ((String)tempRespMap.get("City") == null ? "" : (String)tempRespMap.get("City"));			
								State = ((String)tempRespMap.get("State") == null ? "" : (String)tempRespMap.get("State"));	
								Country = ((String)tempRespMap.get("Country") == null ? "" : (String)tempRespMap.get("Country"));			
								Zip = ((String)tempRespMap.get("Zip") == null ? "" : (String)tempRespMap.get("Zip"));			
				
								address = (Line1 + " " + Line2 + " " + Line3 + " " + City + " " + State + " " + Country + " " + Zip).trim().replaceAll("\\s+", " ");
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(CustomerName);
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								FirstName = (tempRespMap.containsKey("FirstName") ? (String)tempRespMap.get("FirstName") : "").trim();
								LastName = (tempRespMap.containsKey("LastName") ? (String)tempRespMap.get("LastName") : "").trim();
								MidName = (tempRespMap.containsKey("MidName") ? (String)tempRespMap.get("MidName") : "").trim();
							}	
							
							if("".equals(FirstName == null ? "" : FirstName) && !"".equals(CustomerFullName == null ? "" : CustomerFullName))
							{
								FirstName = CustomerFullName;
								
								try
								{
									FirstName = FirstName.replaceAll("[^A-Za-z']"," ").replaceAll("\\s+", " ");
									
									String[] splitStr = FirstName.split("\\s+");
									
									if(splitStr.length == 2)
									{
										FirstName  = splitStr[0];
										LastName   = splitStr[1];
									}
									else if(splitStr.length == 3)
									{
										FirstName  = splitStr[0];
										MidName = splitStr[1];
										LastName   = splitStr[2];
									}
									else if(splitStr.length == 4)
									{
										FirstName  = splitStr[0] + " " + splitStr[1];
										MidName = splitStr[2];
										LastName   = splitStr[3];
									}
									else if(splitStr.length > 4)
									{
										String fullname = FirstName;
										int start = fullname.indexOf(' ');
										int end = fullname.lastIndexOf(' ');
									  
										if (start >= 0) 
										{
											FirstName = fullname.substring(0, start);
											if (end > start)
												MidName = fullname.substring(start + 1, end).replaceAll("\\s+", " ");
											LastName = fullname.substring(end + 1, fullname.length());
										} 
									}
									else
									{
										FirstName = FirstName;
									}
								}
								catch(Throwable t)
								{
									FirstName = FirstName.replaceAll("[^A-Za-z']"," ").replaceAll("\\s+", " ");
									
									Logger.log("Error : while spliting firstName : " + t + "\n firstName : " + FirstName, "AUBankIntegrationService.java","getCustomer360Details_service", t, Logger.CRITICAL);
								}
							}
							
							String CustomerAccount = "", HoldAmount = "", finalAvailableBalance = "";
							int accCount = 0;
							
							if(!"".equals(AccountDetails) && AccountDetails.contains("CustomerAccount"))
							{
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(AccountDetails);
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								CustomerAccount = ((String)tempRespMap.get("CustomerAccount") == null ? "" : (String)tempRespMap.get("CustomerAccount"));
								
								if(!"".equals(CustomerAccount) && CustomerAccount.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(CustomerAccount);
																								
									for (int i=0; i<arrJson.length(); i++) //arrJson.length()
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

										accCount = accCount+1; 
											
										AccountId += ((String)jsonProductObject.get("AccountId") == null ? "" : (String)jsonProductObject.get("AccountId")).trim()+"|";
										//AvailableBalance += ((String)jsonProductObject.get("BalCombinedAcy") == null ? "" : (String)jsonProductObject.get("BalCombinedAcy")).trim()+"|";
										CurrentStatus += ((String)jsonProductObject.get("CurrentStatus") == null ? "" : (String)jsonProductObject.get("CurrentStatus")).trim()+"|";
										BankShortName += ((String)jsonProductObject.get("BranchName") == null ? "" : (String)jsonProductObject.get("BranchName")).trim()+"|";
										HomeBranch += ((String)jsonProductObject.get("BranchCode") == null ? "" : (String)jsonProductObject.get("BranchCode")).trim()+"|";
										ModuleCode += ((String)jsonProductObject.get("ModuleCode") == null ? "" : (String)jsonProductObject.get("ModuleCode")).trim()+"|";
										
										HoldAmount = (jsonProductObject.has("HoldAmount") ? (String)jsonProductObject.get("HoldAmount") : "0").trim();
										AvailableBalance = (jsonProductObject.has("AvailableBalance") ? (String)jsonProductObject.get("AvailableBalance") : "0").trim();
										
										String availableBal = "";
										
										try
										{
											BigDecimal avaiBal = new BigDecimal((!"".equals(AvailableBalance == null ? "" : AvailableBalance) ? AvailableBalance : "0"));
											BigDecimal holdAmt = new BigDecimal((!"".equals(HoldAmount == null ? "" : HoldAmount) ? HoldAmount : "0"));				
											
											availableBal = ""+avaiBal.subtract(holdAmt);
										}
										catch(Throwable t)
										{
											Logger.log("Error while subtracting available balance : " + AvailableBalance, "AUBankIntegrationService.java", "getCustomer360Details_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
										}	
										
										finalAvailableBalance += (availableBal == null ? "" : availableBal).trim()+"|";
									}
								}
							}
							
							JSONObject json = new JSONObject();
							
							json.put("country", Country);
							json.put("lastName", LastName);
							json.put("address", address);
							json.put("gender", Sex);
							json.put("city", City);
							json.put("permissibleAccountNumber", AccountId);
							json.put("mobileNumber", MobileNumber);
							json.put("emailId", EmailAddress);
							json.put("dateOfBirth", BirthDateText);
							json.put("homeBranchId", HomeBranch);
							json.put("accountStatus", CurrentStatus);
							json.put("firstName", FirstName);
							json.put("middleName", MidName);
							json.put("homeBranchName", BankShortName);
							json.put("customerType", CustomerType);
							json.put("nationality", Country);
							json.put("pinCode", Zip);
							json.put("customerId", CustomerId);
							json.put("state", State);
							json.put("pan", PAN);
							json.put("accountBalance", finalAvailableBalance);
							json.put("accCount", ""+accCount);
							json.put("moduleCode", ModuleCode);
							json.put("isSpecifiedCustomer", isSpecifiedCustomer);
							json.put("flgInoperativePan", FlgInoperativePan);
							
							if(null != json)
							{
								remitAPIReqDTO.setSsoData(json.toString());
								
								try
								{
									 remitAPIResDTO1 = ssoProcessing(remitAPIReqDTO);	
									 
									if("S".equalsIgnoreCase(remitAPIResDTO1.getStatus() == null ? "" : remitAPIResDTO1.getStatus()))
									{		
										ssoSucc = true;
										
										remitAPIResDTO.setStatus("S");
										remitAPIResDTO.setMessage("Data successfully updated.");
										remitAPIResDTO.setToken(remitAPIResDTO1.getToken() == null ? "" : remitAPIResDTO1.getToken());
										remitAPIResDTO.setUserRefIdInfo(remitAPIResDTO1.getUserRefIdInfo() == null ? "" : remitAPIResDTO1.getUserRefIdInfo());
										
										return remitAPIResDTO;
									}								
								}
								catch (Throwable t) 
								{
									Logger.log("4003 Error in calling ssoProcessing ", "AUBankIntegrationService.java","getCustomer360Details_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
								}
							}
						}
					}
					catch (Throwable t) 
					{						
						Logger.log("4003 Error parsing response ", "AUBankIntegrationService.java","getCustomer360Details_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					if(!ssoSucc)
					{
						String errorMsg = remitAPIResDTO1.getErrorMessage() == null ? "Something went wrong. Please try again sometimes." : remitAPIResDTO1.getErrorMessage();
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorMessage(errorMsg);
					}
				}
				else
				{					
					remitAPIResDTO.setStatus("S");
					remitAPIResDTO.setCustomerResponse(resultMap.get("CustomerResponse") == null ? "" : resultMap.get("CustomerResponse"));
					remitAPIResDTO.setAccountDetails(resultMap.get("AccountDetails") == null ? "" : resultMap.get("AccountDetails"));					
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public AUBankIntegrationResponseDTO searchCustomer(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("transactionBranch", "transactionBranch", remitAPIReqDTO.getTransactionBranch());
		siteValidation.checkSpaceValueEntered("transactionBranch", "transactionBranch", remitAPIReqDTO.getTransactionBranch());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		RGUserController rgUserObj = new RGUserController();
				
		String referenceNo = "";
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setReferenceNumber(referenceNo);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: in generating referenceNo" , "AUBankIntegrationService.java", "searchCustomer_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		Map<String, Object> resultMap = new HashMap<String, Object>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		ArrayList<Map<String,String>> customerList = new ArrayList<>();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.searchCustomer(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getCustomer360Details ", "AUBankIntegrationService.java","searchCustomer_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase((String)resultMap.get("status") == null ? "" : (String)resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setCustomerResponse(((String)resultMap.get("CustomerResponse") == null ? "" : (String)resultMap.get("CustomerResponse")));
								
				if(!"".equals((String) resultMap.get("CustomerResponse") == null ? "" : (String) resultMap.get("CustomerResponse")))
				{
					try
					{
						String CustomerResponse = (String) resultMap.get("CustomerResponse");
						
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(CustomerResponse);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						String Customer = ((String)tempRespMap.get("Customer") == null ? "" : (String)tempRespMap.get("Customer"));
						
						if(!"".equals(Customer) && Customer.startsWith("["))
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(Customer);
																						
							for (int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
								
								Map<String, String> custDataMap = new HashMap<String, String>();
								
								String custName = ((jsonProductObject.has("CustomerFullName")) ? String.valueOf(jsonProductObject.get("CustomerFullName")) : "").trim();
								
								Logger.log("custName : " + custName, "AUBankIntegrationService.java","searchCustomer_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
								
								//replace null value to blank
								if(!"".equals(custName == null ? "" : custName) && custName.toUpperCase().indexOf("NULL") > -1)
								{
									custName = custName.replaceAll("\\s+", " ").trim();
									
									Logger.log("in null condition for custName : " + custName, "AUBankIntegrationService.java","searchCustomer_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
									
									String[] custNm = custName.split(" ",-1);
									custName = "";
									
									for (int j = 0; j < custNm.length; j++) 
									{
										Logger.log("splitting customer name : " + (custNm[j] == null ? "" : custNm[j]), "AUBankIntegrationService.java","searchCustomer_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
										
										if(!"null".equalsIgnoreCase(custNm[j] == null ? "" : custNm[j]))
											custName += (custNm[j] == null ? "" : custNm[j])+" ";
									}
								}
								
								custDataMap.put("DateOfBirth", ((jsonProductObject.has("DateOfBirth")) ? String.valueOf(jsonProductObject.get("DateOfBirth")) : "").trim());
								custDataMap.put("MotherMaidenName", ((jsonProductObject.has("MotherMaidenName")) ? String.valueOf(jsonProductObject.get("MotherMaidenName")) : "").trim());
								custDataMap.put("BlockStatus", ((jsonProductObject.has("BlockStatus")) ? String.valueOf(jsonProductObject.get("BlockStatus")) : "").trim());
								custDataMap.put("MobileNumber", ((jsonProductObject.has("MobileNumber")) ? String.valueOf(jsonProductObject.get("MobileNumber")) : "").trim());
								custDataMap.put("AadhaarNumber", ((jsonProductObject.has("AadhaarNumber")) ? String.valueOf(jsonProductObject.get("AadhaarNumber")) : "").trim());
								custDataMap.put("CustomerFullName", ((jsonProductObject.has("CustomerFullName")) ? String.valueOf(jsonProductObject.get("CustomerFullName")) : "").trim());
								custDataMap.put("Address", ((jsonProductObject.has("Address")) ? String.valueOf(jsonProductObject.get("Address")) : "").trim());
								custDataMap.put("LandlineResidenceNumber", ((jsonProductObject.has("LandlineResidenceNumber")) ? String.valueOf(jsonProductObject.get("LandlineResidenceNumber")) : "").trim());
								custDataMap.put("CustomerID", ((jsonProductObject.has("CustomerID")) ? String.valueOf(jsonProductObject.get("CustomerID")) : "").trim());
								custDataMap.put("PAN", ((jsonProductObject.has("PAN")) ? String.valueOf(jsonProductObject.get("PAN")) : "").trim());
								custDataMap.put("DateOfIncorporation", ((jsonProductObject.has("DateOfIncorporation")) ? String.valueOf(jsonProductObject.get("DateOfIncorporation")) : "").trim());
											
								String CustomerID = ((jsonProductObject.has("CustomerID")) ? String.valueOf(jsonProductObject.get("CustomerID")) : "").trim();
								String sourceType = "";
								
								if(!"".equals(CustomerID))
								{
									try
									{
										ArrayList userData = new ArrayList();
										
										userData.add(remitAPIReqDTO.getGroupId());
										userData.add(CustomerID);
										
										ArrayList checkData = rgUserObj.checkCustomerType(userData);
										
										if(null != checkData && checkData.size() > 0)
										{
											for(int j=0; j < checkData.size(); j++)
											{
												String [] temp = (String []) checkData.get(0);
													
												sourceType = (temp[1] == null ? "" : temp[1]).trim();
											}
										}
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: while calling method checkCustomerType" , "AUBankIntegrationService.java", "searchCustomer_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
									}
								}
								
								custDataMap.put("sourceType", sourceType.trim());
								
								customerList.add(custDataMap);
							}
						}
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in parsing CustomerResponse ", "AUBankIntegrationService.java","searchCustomer_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				remitAPIResDTO.setResponseData(customerList);
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode((String)resultMap.get("ResponseCode") == null ? "" : (String)resultMap.get("ResponseCode"));
				remitAPIResDTO.setErrorMessage((String)resultMap.get("error") == null ? "Something went wrong." : (String)resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO auLogin(AUBankIntegrationRequestDTO remitAPIReqDTO)  throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("username", "username", remitAPIReqDTO.getUsername());
		siteValidation.checkSpaceValueEntered("username", "username", remitAPIReqDTO.getUsername());
		
		siteValidation.checkMandatoryTxtbox("auChannel", "auChannel", remitAPIReqDTO.getAuChannel());
		siteValidation.checkSpaceValueEntered("auChannel", "auChannel", remitAPIReqDTO.getAuChannel());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		String encPassword = "";
		String keyString = EnvProperties.getPropertyValue("AU_LDAP_KEY") == null ? "" : EnvProperties.getPropertyValue("AU_LDAP_KEY");
		
		try
		{
			encPassword = encryptLdap(remitAPIReqDTO.getPassword(), keyString, remitAPIReqDTO.getGroupId());

			if(!"".equals(encPassword))
				remitAPIReqDTO.setPassword(encPassword);			
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in encPassword data ", "AUBankIntegrationService.java","aulogin_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}		
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.login(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling login ", "AUBankIntegrationService.java","aulogin_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage("Login success");
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO HoldInquiry(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String accountNumber = "";
		
		String ReferenceNumber = remitAPIReqDTO.getRgtn();
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());	
			ReferenceNumber = timeStamp+UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6);
		}
		catch(Throwable t)
		{	
			ReferenceNumber = remitAPIReqDTO.getRgtn();
			Logger.log("ERROR: in generating IPOreferenceNo" , "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		remitAPIReqDTO.setReferenceNumber(ReferenceNumber);
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setTxnRefNo(temp[35] == null ? "" : temp[35]);
			remitAPIReqDTO.setIPOreferenceNo(temp[163] == null ? "" : temp[163]);
			remitAPIReqDTO.setAuRequestId(temp[163] == null ? "" : temp[163]);
			remitAPIReqDTO.setUserReferenceNumber(temp[35] == null ? "" : temp[35]);			
			remitAPIReqDTO.setTransactionBranch(temp[61] == null ? "" : temp[61]);
			remitAPIReqDTO.setCustomerId(temp[150] == null ? "" : temp[150]);	
			
			accountNumber = temp[45] == null ? "" : temp[45];		
		}
		
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
		
		if(!"".equals(accountNumber))
			accountNumber = encDec.decryptString(accountNumber);

		remitAPIReqDTO.setAccountNumber(accountNumber);	
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.HoldInquiry(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling HoldInquiry ", "AUBankIntegrationService.java","holdInquiry_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
			}
			else
			{	
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO HoldFundsRelease(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		String accountNumber = "";
		
		String ReferenceNumber = remitAPIReqDTO.getRgtn();
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());	
			ReferenceNumber = timeStamp+UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6);
		}
		catch(Throwable t)
		{	
			ReferenceNumber = remitAPIReqDTO.getRgtn();
			Logger.log("ERROR: in generating IPOreferenceNo" , "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		remitAPIReqDTO.setReferenceNumber(ReferenceNumber);
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setTxnRefNo(temp[35] == null ? "" : temp[35]);
			remitAPIReqDTO.setIPOreferenceNo(temp[163] == null ? "" : temp[163]);
			remitAPIReqDTO.setAuRequestId(temp[163] == null ? "" : temp[163]);
			remitAPIReqDTO.setUserReferenceNumber(temp[35] == null ? "" : temp[35]);			
			remitAPIReqDTO.setTransactionBranch(temp[61] == null ? "" : temp[61]);
			remitAPIReqDTO.setCustomerId(temp[150] == null ? "" : temp[150]);	
			
			accountNumber = temp[45] == null ? "" : temp[45];		
		}
		
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
		
		if(!"".equals(accountNumber))
			accountNumber = encDec.decryptString(accountNumber);

		remitAPIReqDTO.setAccountNumber(accountNumber);	
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.HoldFundsRelease(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling HoldFundsRelease ", "AUBankIntegrationService.java","HoldFundsRelease_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
			}
			else
			{				
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO pushNotification(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.pushNotification(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling login ", "AUBankIntegrationService.java","pushNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO generateOTP(AUBankIntegrationGenerateOTPRequestDTO remitAPIReqDTO) throws Throwable 
	{
		VerificationTokenResponseDTO remitAPIResDTO = new VerificationTokenResponseDTO();
		RGUserController rgUserCntrl = new RGUserController();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		if(null != remitAPIReqDTO.getOtpType() && !"".equals(remitAPIReqDTO.getOtpType()))
		{
			siteValidation.checkMandatoryTxtbox("otpType", "otpType", remitAPIReqDTO.getOtpType());
			siteValidation.checkSpaceValueEntered("otpType", "otpType", remitAPIReqDTO.getOtpType());
			siteValidation.validateNickName("otpType", "otpType", remitAPIReqDTO.getOtpType());
			siteValidation.validateLength("otpType", "otpType", remitAPIReqDTO.getOtpType(), 1 ,5);
			
			if(!("FP".equals(remitAPIReqDTO.getOtpType()) || "FL".equals(remitAPIReqDTO.getOtpType()) || "FU".equals(remitAPIReqDTO.getOtpType()) || "SU".equals(remitAPIReqDTO.getOtpType()) || "RA".equals(remitAPIReqDTO.getOtpType())  || "TX".equals(remitAPIReqDTO.getOtpType()) || "MU".equals(remitAPIReqDTO.getOtpType())  || "CU".equals(remitAPIReqDTO.getOtpType()) || "EP".equals(remitAPIReqDTO.getOtpType()) || "MP".equals(remitAPIReqDTO.getOtpType()) || "LG".equals(remitAPIReqDTO.getOtpType()) ||"CP".equals(remitAPIReqDTO.getOtpType()) || "TI".equals(remitAPIReqDTO.getOtpType()) || "FI".equals(remitAPIReqDTO.getOtpType()) || "DR".equals(remitAPIReqDTO.getOtpType()) || "DA".equals(remitAPIReqDTO.getOtpType()) || "DU".equals(remitAPIReqDTO.getOtpType()) || "AA".equals(remitAPIReqDTO.getOtpType()) || "EV".equals(remitAPIReqDTO.getOtpType()) || "D2D".equals(remitAPIReqDTO.getOtpType()) || "UL".equals(remitAPIReqDTO.getOtpType())))
			{
				siteValidation.addErrorMessage("otpType", "Invalid OTP Type",remitAPIReqDTO.getOtpType());
			}
		}
		if(null != remitAPIReqDTO.getOtpService() && !"".equals(remitAPIReqDTO.getOtpService()))
		{
			siteValidation.checkSpaceValueEntered("otpService", "otpService", remitAPIReqDTO.getOtpService());
			siteValidation.checkStringValue("otpService", "otpService", remitAPIReqDTO.getOtpService());
			siteValidation.validateNickName("otpService", "otpService", remitAPIReqDTO.getOtpService());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if(null != remitAPIReqDTO.getOtpType() && !"".equals(remitAPIReqDTO.getOtpType()))
		{
			String otpType = remitAPIReqDTO.getOtpType();
			String otpService = remitAPIReqDTO.getOtpService();
			String eventName = "", userId = (remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()).trim();
			String loginId = (remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId()).trim();
			String mobile = "", emailId = "";
			
			if("".equals(userId) && !"".equals(loginId))
			{
				try
				{
					userId = rgUserCntrl.getUserId(remitAPIReqDTO.getGroupId(), loginId);
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in calling getUserId ", "AUBankIntegrationService.java","generateOTP_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			Logger.log("userId : " + userId, "AUBankIntegrationService.java","generateOTP_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			if(!"".equals(userId))
			{
				remitAPIReqDTO.setUserId(userId);
				
				ArrayList userData = new ArrayList();
				ArrayList userDtls = new ArrayList();
				
				userData.add(remitAPIReqDTO.getGroupId());
				userData.add(userId);
				userData.add("");
				
				userDtls = rgUserCntrl.getRFXUserData(userData);
				
				if(null != userDtls && userDtls.size() > 0)
				{
					String [] temp	= (String [])userDtls.get(0);
					mobile	= (temp[15] == null ? "" : temp[15]).trim().replaceAll("-", "");
					emailId	= (temp[14] == null ? "" : temp[14]).trim();
					
					Logger.log("mobile : " + mobile + " :: emailId :: " + emailId, "AUBankIntegrationService.java","generateOTP_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				}
			}
			else
			{
				emailId = (remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId()).trim();
				mobile = (remitAPIReqDTO.getMobileNumber() == null ? "" : remitAPIReqDTO.getMobileNumber()).trim();
			}
			
			if("ALL".equalsIgnoreCase(otpService) || otpService.contains("ALL"))
			{
				if(!"".equals(userId))
				{
					eventName = otpType+"_"+Constants.INSTANT_OTP_SMS;
					eventName = otpType+"_"+Constants.SEND_OTP_MAIL;
				}
				else
				{
					eventName = otpType+"_"+Constants.PRE_INSTANT_OTP_SMS;
					eventName = otpType+"_"+Constants.PRE_INSTANT_OTP_MAIL;					
				}
			}
			
			if("SMS".equalsIgnoreCase(otpService) || otpService.contains("SMS"))
			{
				emailId = "";
				
				if(!"".equals(userId))
					eventName = otpType+"_"+Constants.INSTANT_OTP_SMS;
				else
					eventName = otpType+"_"+Constants.PRE_INSTANT_OTP_SMS;
			}
			
			if("EMAIL".equalsIgnoreCase(otpService) || otpService.contains("EMAIL"))
			{
				mobile = "";
				
				if(!"".equals(userId))
					eventName = otpType+"_"+Constants.SEND_OTP_MAIL;
				else
					eventName = otpType+"_"+Constants.PRE_INSTANT_OTP_MAIL;
			}
			
			remitAPIReqDTO.setMobileNumber(mobile);
			remitAPIReqDTO.setEmailId(emailId);			

			Logger.log("remitAPIReqDTO.getEmailId() : " + remitAPIReqDTO.getEmailId() + " :: remitAPIReqDTO.getMobileNumber() :: " + remitAPIReqDTO.getMobileNumber(), "AUBankIntegrationService.java","generateOTP_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			if("".equals(remitAPIReqDTO.getEmailId()) && "".equals(remitAPIReqDTO.getMobileNumber()))
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage("Mobile number or emailId cannot be blank.");
				
				return remitAPIResDTO;
			}
			
			Logger.log("eventName : " + eventName, "AUBankIntegrationService.java","generateOTP_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			EventHandler evntHdlr = new EventHandler();
			ArrayList eventDtls = new ArrayList();
			
			if(!"".equals(eventName))
			{
				try
				{
					eventDtls = evntHdlr.getGroupEventDetails(remitAPIReqDTO.getGroupId(), eventName);
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in calling getGroupEventDetails ", "AUBankIntegrationService.java","generateOTP_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				if(null != eventDtls && eventDtls.size() > 0)
				{
					String [] temp	= (String [])eventDtls.get(0);
					
					remitAPIReqDTO.setMsgContent((temp[8] == null ? "" : temp[8]).trim());
					remitAPIReqDTO.setEmailSubject((temp[10] == null ? "" : temp[10]).trim());
				}
				
				ArrayList groupServiceData = new ArrayList<>();
				Group grpCntrl = new Group();
				
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(remitAPIReqDTO.getGroupId());
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getGroupServiceList", "RGUser.java","RGUser", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
				
				int otpExpiryTime = 0; 
				
				if(groupServiceData != null && groupServiceData.size() > 0)
				{
					String[] temp = (String[])groupServiceData.get(0);
					
					otpExpiryTime = Integer.parseInt(temp[16] == null ? "15" : temp[16]);
					
					remitAPIReqDTO.setOtptimeout(""+(otpExpiryTime*60));
				}
			}

			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmssSS").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);			
			String referenceNo = timeStamp+uuid;
			remitAPIReqDTO.setAuRequestId(referenceNo.trim());			
		}
		
		if("".equals(remitAPIReqDTO.getCustRef() == null ? "" : remitAPIReqDTO.getCustRef()))
		{
			RGUtil rgUtil = new RGUtil();
			
			String custRefNo = ""+rgUtil.generateOtp(6);
			remitAPIReqDTO.setCustRef(custRefNo.trim());
		}
		
		if(!"".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.generateOTP(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling login ", "AUBankIntegrationService.java","generateOTP_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{		
				String verificationToken = (remitAPIReqDTO.getAuRequestId()+"~"+(remitAPIReqDTO.getEmailId() == null ? "" : remitAPIReqDTO.getEmailId()).trim() + "~" + (remitAPIReqDTO.getMobileNumber() == null ? "" : remitAPIReqDTO.getMobileNumber()).trim() + "~" + (remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()) + "~" + remitAPIReqDTO.getCustRef()).trim();
					
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				verificationToken = encDec.encryptString(verificationToken.trim());
				int timeout = Integer.valueOf(remitAPIReqDTO.getOtptimeout());
				
				if(timeout > 0)
					timeout = timeout/60;
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
				remitAPIResDTO.setVerificationToken(verificationToken); //requestId~emailId~mobileNumber
				remitAPIResDTO.setOtpExpiryTime(""+timeout);
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO validateOTP(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("otp", "otp", remitAPIReqDTO.getOtp());
		siteValidation.checkSpaceValueEntered("otp", "otp", remitAPIReqDTO.getOtp());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if(!"".equals(remitAPIReqDTO.getAuRequestId() == null ? "" : remitAPIReqDTO.getAuRequestId()))
		{
			String verificationToken = (remitAPIReqDTO.getAuRequestId() == null ? "" : remitAPIReqDTO.getAuRequestId()).trim();
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			verificationToken = encDec.decryptString(verificationToken.trim());
			
			Logger.log("verificationToken : " + verificationToken, "AUBankIntegrationService.java","validateOTP_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			if(!"".equals(verificationToken) && verificationToken.indexOf("~") > -1)
			{
				String auRequestId = verificationToken.split("~",-1)[0];
				String emailId = verificationToken.split("~",-1)[1];
				String mobileNo = verificationToken.split("~",-1)[2];
				String userId = verificationToken.split("~",-1)[3];
				String custRef = verificationToken.split("~",-1)[4];
				
				remitAPIReqDTO.setAuRequestId(auRequestId);
				remitAPIReqDTO.setEmailId(emailId);
				remitAPIReqDTO.setMobileNumber(mobileNo);
				remitAPIReqDTO.setCustRef(custRef);
				
				if(!"".equals(userId == null ? "" : userId))
					remitAPIReqDTO.setUserId(userId);
			}
		}
		
		String encOTP = "", plainOtp = remitAPIReqDTO.getOtp();
		
		try
		{
			encOTP = encryptOtp(remitAPIReqDTO.getOtp());			
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling encryptOtp ", "AUBankIntegrationService.java","validateOTP_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if("".equals(encOTP == null ? "" : encOTP))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("AU101");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
			
			return remitAPIResDTO;
		}
		
		remitAPIReqDTO.setOtp(encOTP);
		
		if(!"".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.validateOTP(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling login ", "AUBankIntegrationService.java","validateOTP_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("AU102");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("AU103");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}

		//OTP validate with default value -- for testing purpose
		String AU_DEFAULT_OTP = EnvProperties.getPropertyValue("AU_DEFAULT_OTP") == null ? "" : EnvProperties.getPropertyValue("AU_DEFAULT_OTP");
		
		if(!"".equals(AU_DEFAULT_OTP) && plainOtp.equalsIgnoreCase(AU_DEFAULT_OTP) && !"S".equalsIgnoreCase(remitAPIResDTO.getStatus()))		
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Otp verified successfully.");
			
			return remitAPIResDTO;
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO resendOTP(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if(!"".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		if(!"".equals(remitAPIReqDTO.getAuRequestId() == null ? "" : remitAPIReqDTO.getAuRequestId()))
		{
			String verificationToken = (remitAPIReqDTO.getAuRequestId() == null ? "" : remitAPIReqDTO.getAuRequestId()).trim();
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			verificationToken = encDec.decryptString(verificationToken.trim());
			
			Logger.log("verificationToken : " + verificationToken, "AUBankIntegrationService.java","validateOTP_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			if(!"".equals(verificationToken) && verificationToken.indexOf("~") > -1)
			{
				String auRequestId = verificationToken.split("~",-1)[0];
				String emailId = verificationToken.split("~",-1)[1];
				String mobileNo = verificationToken.split("~",-1)[2];
				String userId = verificationToken.split("~",-1)[3];
				String custRef = verificationToken.split("~",-1)[4];
				
				remitAPIReqDTO.setAuRequestId(auRequestId);
				remitAPIReqDTO.setEmailId(emailId);
				remitAPIReqDTO.setMobileNumber(mobileNo);
				remitAPIReqDTO.setCustRef(custRef);
				
				if(!"".equals(userId == null ? "" : userId))
					remitAPIReqDTO.setUserId(userId);
			}
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.resendOTP(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling login ", "AUBankIntegrationService.java","pushNotification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO ssoProcessing(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("ssoData", "ssoData", remitAPIReqDTO.getSsoData());
		siteValidation.checkSpaceValueEntered("ssoData", "ssoData", remitAPIReqDTO.getSsoData());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Logger.log("-----------------------START------------------------", "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		Logger.log("sso Data : " + remitAPIReqDTO.getSsoData(), "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());

		String plainRequestData = "", cif = "", country = "", firstName = "", lastName = "", mobileNumber = "", emailId = "", gender = "O", dateOfBirth = "", address = "",
		city = "", state = "", pinCode = "", pan = "", customerType = "", permissibleAccountNumber = "", accountType = "", accountStatus = "", accountBalance = "", homeBranchId = "", homeBranchName = "", nationality = "", existUser = "", countryCode = "IN", mobileCountryCode = "91", customerAccounts = "", flgInoperativePan = "", accCount = "1", moduleCode = "", isSpecifiedCustomer = "", invalidPan = "", middleName = "", userId = "", custIpAddress = "";
		
		if("360".equalsIgnoreCase(remitAPIReqDTO.getCustDataType() == null ? "" : remitAPIReqDTO.getCustDataType()))
		{
			plainRequestData = remitAPIReqDTO.getSsoData();
		}
		else
		{
			String keyString = EnvProperties.getPropertyValue("AU_SSO_KEY") == null ? "" : EnvProperties.getPropertyValue("AU_SSO_KEY");
			
			//decrypt encrypted sso data
			try
			{
				plainRequestData = decrypt(keyString, remitAPIReqDTO.getSsoData(), remitAPIReqDTO.getGroupId());
			} 
			catch(Throwable t)
			{	
				plainRequestData = remitAPIReqDTO.getSsoData();
				Logger.log("4003 Error in decrypting data ", "AUBankIntegrationService.java","ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		Logger.log("plainRequestData : " + plainRequestData, "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		//parse sso data
		if(!"".equals(plainRequestData))
		{			
			try
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				reqData.add(plainRequestData);
				
				tempRespMap = trjsonp.readJSONRequestData(reqData);
									
				if(tempRespMap != null)
				{
					cif				= (tempRespMap.containsKey("cif") ? String.valueOf(tempRespMap.get("cif")) : "").trim();  

					if("".equals(cif == null ? "" : cif) || "null".equals(cif))
						cif			= (tempRespMap.containsKey("customerId") ? String.valueOf(tempRespMap.get("customerId")) : "").trim();

					country 		= (tempRespMap.containsKey("country") ? String.valueOf(tempRespMap.get("country")) : "").trim();
					firstName		= (tempRespMap.containsKey("firstName") ? String.valueOf(tempRespMap.get("firstName")) : "").trim();
					lastName		= (tempRespMap.containsKey("lastName") ? String.valueOf(tempRespMap.get("lastName")) : "").trim();
					mobileNumber	= (tempRespMap.containsKey("mobileNumber") ? String.valueOf(tempRespMap.get("mobileNumber")) : "").trim();
					emailId			= (tempRespMap.containsKey("emailId") ? String.valueOf(tempRespMap.get("emailId")) : "").trim();
					gender 			= (tempRespMap.containsKey("gender") ? String.valueOf(tempRespMap.get("gender")) : "").trim();
					dateOfBirth 	= (tempRespMap.containsKey("dateOfBirth") ? String.valueOf(tempRespMap.get("dateOfBirth")) : "").trim();
					address 		= (tempRespMap.containsKey("address") ? String.valueOf(tempRespMap.get("address")) : "").trim();
					city 			= (tempRespMap.containsKey("city")  ? String.valueOf(tempRespMap.get("city")) : "").trim();
					state 			= (tempRespMap.containsKey("state") ? String.valueOf(tempRespMap.get("state")) : "").trim();
					pinCode 		= (tempRespMap.containsKey("pinCode") ? String.valueOf(tempRespMap.get("pinCode")) : "").trim();
					pan 			= (tempRespMap.containsKey("pan") ? String.valueOf(tempRespMap.get("pan")) : "").trim();
					customerType	= (tempRespMap.containsKey("customerType") ? String.valueOf(tempRespMap.get("customerType")) : "").trim();
					permissibleAccountNumber = (tempRespMap.containsKey("permissibleAccountNumber") ? String.valueOf(tempRespMap.get("permissibleAccountNumber")) : "").trim();
					accountType		= (tempRespMap.containsKey("accountType") ? String.valueOf(tempRespMap.get("accountType")) : "").trim();
					accountStatus	= (tempRespMap.containsKey("accountStatus") ? String.valueOf(tempRespMap.get("accountStatus")) : "").trim();
					accountBalance 	= (tempRespMap.containsKey("accountBalance") ? String.valueOf(tempRespMap.get("accountBalance")) : "").trim();
					homeBranchId	= (tempRespMap.containsKey("homeBranchId") ? String.valueOf(tempRespMap.get("homeBranchId")) : "").trim();
					homeBranchName	= (tempRespMap.containsKey("homeBranchName") ? String.valueOf(tempRespMap.get("homeBranchName")) : "").trim();
					nationality		= (tempRespMap.containsKey("nationality") ? String.valueOf(tempRespMap.get("nationality")) : "").trim();
					moduleCode			= (tempRespMap.containsKey("moduleCode") ? String.valueOf(tempRespMap.get("moduleCode")) : "").trim();
					isSpecifiedCustomer	= (tempRespMap.containsKey("isSpecifiedCustomer") ? String.valueOf(tempRespMap.get("isSpecifiedCustomer")) : "").trim();
					flgInoperativePan	= (tempRespMap.containsKey("flgInoperativePan") ? String.valueOf(tempRespMap.get("flgInoperativePan")) : "").trim();
					customerAccounts	= (tempRespMap.containsKey("customerAccounts") ? String.valueOf(tempRespMap.get("customerAccounts")) : "").trim();
					accCount			= (tempRespMap.containsKey("accCount")	? String.valueOf(tempRespMap.get("accCount")) : "1").trim();
					custIpAddress		= (tempRespMap.containsKey("custIpAddress") ? String.valueOf(tempRespMap.get("custIpAddress")) : ((tempRespMap.containsKey("ipAddress") ? String.valueOf(tempRespMap.get("ipAddress")) : "").trim())).trim();
					
					if("".equals(custIpAddress == null ? "" : custIpAddress))
						custIpAddress	= (tempRespMap.containsKey("ipAddress") ? String.valueOf(tempRespMap.get("ipAddress")) : "").trim();
					
					if("MOBILE".equalsIgnoreCase(remitAPIReqDTO.getChannelId()) && "".equals(custIpAddress == null ? "" : custIpAddress))
						custIpAddress = (remitAPIReqDTO.getIpAddress() == null ? "" : remitAPIReqDTO.getIpAddress()).trim();
					
					try
					{
						middleName = "";
						
						if(null != tempRespMap.get("middleName"))
						{	
							middleName			= (String.valueOf(tempRespMap.get("middleName"))	== null ? "" : String.valueOf(tempRespMap.get("middleName"))).trim();
						}
					}
					catch(Throwable t)
					{
						middleName = "";
						Logger.log("Error in middle name : ", "AUBankIntegrationService.java","ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while parsing plainRequestData : " + plainRequestData, "AUBankIntegrationService.java","ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		String validCustomers = EnvProperties.getPropertyValue("VALID_CUSTOMER_TYPE_"+remitAPIReqDTO.getChannelId()+"_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VALID_CUSTOMER_TYPE_"+remitAPIReqDTO.getChannelId()+"_"+remitAPIReqDTO.getGroupId());
				
		int noOfAcc = 0;
		Boolean checkNTBCust = false;
		
		if(null != customerAccounts && !"".equals(customerAccounts) && customerAccounts.startsWith("["))
		{
			permissibleAccountNumber	= "";
			accountBalance				= "";
			accountStatus				= "";
			homeBranchId				= "";
			moduleCode					= "";
			homeBranchName				= "";
			
			try
			{
				org.json.JSONArray arrJson = new org.json.JSONArray(customerAccounts);
				
				for (int i=0; i<arrJson.length(); i++)
				{
					org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
			        
					noOfAcc = noOfAcc+1;
					
					permissibleAccountNumber	+= ((String)jsonProductObject.get("permissibleAccountNumber") == null ? "" : (String)jsonProductObject.get("permissibleAccountNumber")).trim()+"|";
					accountBalance				+= ((String)jsonProductObject.get("accountBalance") == null ? "" : (String)jsonProductObject.get("accountBalance")).trim()+"|";
					accountStatus				+= ((String)jsonProductObject.get("accountStatus") == null ? "" : (String)jsonProductObject.get("accountStatus")).trim()+"|";
					homeBranchName				+= ((String)jsonProductObject.get("homeBranchName") == null ? "" : (String)jsonProductObject.get("homeBranchName")).trim()+"|";
					homeBranchId				+= ((String)jsonProductObject.get("homeBranchId") == null ? "" : (String)jsonProductObject.get("homeBranchId")).trim()+"|";
					moduleCode					+= ((String)jsonProductObject.get("moduleCode") == null ? "" : (String)jsonProductObject.get("moduleCode")).trim()+"|";
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while parsing customerAccounts : " + customerAccounts, "AUBankIntegrationService.java","ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		else
		{		
			if("null".equalsIgnoreCase(accCount == null ? "" : accCount) || "".equals(accCount == null ? "" : accCount))
				accCount = "1";
			
			noOfAcc = Integer.valueOf(accCount);
		}
		
		if(!"".equals(permissibleAccountNumber) && !(permissibleAccountNumber.lastIndexOf("|") > -1))
			permissibleAccountNumber = permissibleAccountNumber+"|";
		
		if(!"".equals(accountBalance) && !(accountBalance.lastIndexOf("|") > -1))
			accountBalance = accountBalance+"|";
		
		if(!"".equals(accountStatus) && !(accountStatus.lastIndexOf("|") > -1))
			accountStatus = accountStatus+"|";
		
		if(!"".equals(homeBranchId) && !(homeBranchId.lastIndexOf("|") > -1))
			homeBranchId = homeBranchId+"|";
		
		if(!"".equals(moduleCode) && !(moduleCode.lastIndexOf("|") > -1))
			moduleCode = moduleCode+"|";
		
		if(!"".equals(homeBranchName) && !(homeBranchName.lastIndexOf("|") > -1))
			homeBranchName = homeBranchName+"|";
			
		if("".equalsIgnoreCase(permissibleAccountNumber == null ? "" : permissibleAccountNumber) && "".equals(permissibleAccountNumber.split("\\|",-1)[0]))
			remitAPIReqDTO.setChannelId(remitAPIReqDTO.getChannelId().trim()+"_NTB");		
		else if(!"".equals(moduleCode) && !(moduleCode.indexOf("C|") > -1))
			remitAPIReqDTO.setChannelId(remitAPIReqDTO.getChannelId().trim()+"_NTB");
		
		if("100".equalsIgnoreCase(customerType) || "108".equalsIgnoreCase(customerType) || "129".equalsIgnoreCase(customerType) || "111".equalsIgnoreCase(customerType) || "105".equalsIgnoreCase(customerType))
			customerType = "LRS";
		
		if("103".equalsIgnoreCase(customerType))
			customerType = "NRE";
		
		if("102".equalsIgnoreCase(customerType))
			customerType = "NRE"; //NRI
		
		if("161".equalsIgnoreCase(customerType))
			customerType = "NRO";
		
		//check valid pan for branch
		
		if(!"".equals(pan == null ? "" : pan) && pan.length() > 3)
		{
			Object charAt4 = pan.charAt(3);
			
			if("P".equalsIgnoreCase(String.valueOf(charAt4)))
				invalidPan = "N";
			else
				invalidPan = "Y";
		}
		
		if("".equals(pan == null ? "" : pan))
			invalidPan = "Y";
		
		cif				= "null".equalsIgnoreCase(cif == null ? "" : cif) ? "" : cif.trim();
		country			= "null".equalsIgnoreCase(country == null ? "" : country) ? "" : country.trim();
		firstName		= "null".equalsIgnoreCase(firstName == null ? "" : firstName) ? "" : firstName.trim();
		middleName		= "null".equalsIgnoreCase(middleName == null ? "" : middleName) ? "" : middleName.trim();
		lastName		= "null".equalsIgnoreCase(lastName == null ? "" : lastName) ? "" : lastName.trim();
		mobileNumber	= "null".equalsIgnoreCase(mobileNumber == null ? "" : mobileNumber) ? "" : mobileNumber.trim();
		emailId			= "null".equalsIgnoreCase(emailId == null ? "" : emailId) ? "" : emailId.trim();
		gender			= "null".equalsIgnoreCase(gender == null ? "" : gender) ? "" : gender.trim();
		dateOfBirth		= "null".equalsIgnoreCase(dateOfBirth == null ? "" : dateOfBirth) ? "" : dateOfBirth.trim();
		address			= "null".equalsIgnoreCase(address == null ? "" : address) ? "" : address.trim();
		city			= "null".equalsIgnoreCase(city == null ? "" : city) ? "" : city.trim();
		state			= "null".equalsIgnoreCase(state == null ? "" : state) ? "" : state.trim();
		pinCode			= "null".equalsIgnoreCase(pinCode == null ? "" : pinCode) ? "" : pinCode.trim();
		pan				= "null".equalsIgnoreCase(pan == null ? "" : pan) ? "" : pan.trim();
		customerType	= "null".equalsIgnoreCase(customerType == null ? "" : customerType) ? "" : customerType.trim();
		flgInoperativePan = "null".equalsIgnoreCase(flgInoperativePan == null ? "" : flgInoperativePan) ? "" : flgInoperativePan.trim();
		custIpAddress	= "null".equalsIgnoreCase(custIpAddress == null ? "" : custIpAddress) ? "" : custIpAddress.trim();
		
		Logger.log("cif : " + cif + "\n country : " + country + "\n firstName : " + firstName + "\n lastName : " + lastName + "\n mobileNumber : " + mobileNumber + "\n emailId : " + emailId + "\n gender : " + gender + "\n dateOfBirth : " + dateOfBirth + "\n address : " + address + "\n city : " + city + "\n state : " + state + "\n pinCode : " + pinCode + "\n pan : " + pan + "\n customerType : " + customerType + "\n permissibleAccountNumber : " + permissibleAccountNumber + "\n accountType : " + accountType + "\n accountStatus : " + accountStatus + "\n accountBalance : " + accountBalance + "\n homeBranchId : " + homeBranchId + "\n homeBranchName : " + homeBranchName + "\n nationality : " + nationality + ", customerAccounts : " + customerAccounts + ", flgInoperativePan : " + flgInoperativePan + "\n moduleCode : " + moduleCode + "\n invalidPan : " + invalidPan + "\n middleName : " + middleName + "\n custIpAddress : " + custIpAddress, "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		if((remitAPIReqDTO.getChannelId().toUpperCase().trim().indexOf("_NTB") > -1))
		{
			permissibleAccountNumber = ""; //no need to add account details for NTB customer
		}
		
		/*if(!"".equals(address))
		{
			String SWIFT_ALLOWED_REGEX = "[^A-Za-z0-9 /\\-\\?:\\(\\)\\.\\'\\+]";
			address = address.replaceAll(SWIFT_ALLOWED_REGEX, " ").replaceAll("\\s+", " ").trim();
		}*/
		
		 if (!"".equals(address)) {
			 	String SWIFT_ALLOWED_REGEX = "[^A-Za-z0-9 /\\-\\?:\\(\\)\\.\\'\\+,]";
			    address = address.replaceAll(SWIFT_ALLOWED_REGEX, " ").replaceAll("\\s+", " ").trim();
			    // remove special characters from START
			    address = address.replaceAll("^[ /\\-\\?:\\(\\)\\.\\'\\+,]+", "");
			    // remove special characters from END
			    address = address.replaceAll("[ /\\-\\?:\\(\\)\\.\\'\\+,]+$", "");
			}
			
		int insRes = -1;
				
		RGUserController rgUserCntrl = new RGUserController();
		ArrayList ssoData = new ArrayList();
		
		ssoData.add(remitAPIReqDTO.getGroupId());//groupId
		ssoData.add("");//userId
		ssoData.add("0");//loginId
		ssoData.add(cif);//crnNo
		ssoData.add(remitAPIReqDTO.getSsoData());//ssoRegResponse
		ssoData.add(firstName);//firstName
		ssoData.add(lastName);//lastName
		ssoData.add(mobileNumber);//mobile
		ssoData.add(emailId);//emailId
		ssoData.add(pan);//panNumber
		ssoData.add(gender);//Gender
		ssoData.add(dateOfBirth);//dob
		ssoData.add(address);//resAddress1
		ssoData.add(city);//resCity
		ssoData.add(state);//resState
		ssoData.add(pinCode);//resPostCode
		ssoData.add(nationality);//nationality
		ssoData.add(homeBranchId);//future1
		ssoData.add(homeBranchName);//future2
		ssoData.add(""+noOfAcc);//noOfAcc
		ssoData.add(permissibleAccountNumber);//accList
		ssoData.add(accountBalance);//balList
		ssoData.add(customerType);//regType
		ssoData.add(accountType);//ssoLoginRequest
		ssoData.add(accountStatus);//ssoLoginResponse
		ssoData.add(flgInoperativePan);//flgInoperativePan 25
		ssoData.add(isSpecifiedCustomer);//isSpecifiedCustomer 26
		ssoData.add(remitAPIReqDTO.getChannelId());//merchantId 27
		ssoData.add(middleName);//middleName 28
		ssoData.add(custIpAddress);//custIpAddress 29
		
		try
		{
			insRes = rgUserCntrl.insertSSODetails(ssoData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getLoginDetails()  ", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Logger.log("sso insResult : " + insRes, "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		if("".equals(cif == null ? "" : cif) || "null".equals(cif))
		{
			Logger.log("-----------------------END------------------------\n", "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Some mandatory details are missing.");
			
			return remitAPIResDTO;
		}
		
		if(!"".equals(invalidPan) && "Y".equalsIgnoreCase(invalidPan))
		{
			Logger.log("-----------------------END------------------------\n", "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			remitAPIResDTO.setStatus("F");
			//remitAPIResDTO.setErrorMessage("Please check PAN no, entered PAN no is not of individual customer.");
			remitAPIResDTO.setErrorMessage("This feature is only available for individual customers. Kindly visit your nearest branch to know more.");
			
			return remitAPIResDTO;
		}
		
	//	if("".equals(customerType == null ? "" : customerType) || "NRO".equalsIgnoreCase(customerType == null ? "" : customerType) || "161".equalsIgnoreCase(customerType == null ? "" : customerType) || "NRONONITR".equalsIgnoreCase(customerType == null ? "" : customerType))
		
		if(!(validCustomers.toUpperCase().indexOf((","+customerType.toUpperCase()+",")) > -1))
		{
			Logger.log("-----------------------END------------------------\n", "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			remitAPIResDTO.setStatus("F");
			//remitAPIResDTO.setErrorMessage("LRS/NR remittance is allowed to only individual customers.");
			remitAPIResDTO.setErrorMessage("You are not allowed to avail this service. Kindly visit your nearest branch to know more.");
			
			return remitAPIResDTO;
		}
		//check cif already exist or not, if exist then pass userid else signup user
		rgUserCntrl = new RGUserController();
		
		try
		{
			existUser = rgUserCntrl.getUserId(remitAPIReqDTO.getGroupId(), cif); //cif check
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getLoginDetails()  ", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Logger.log("Check login Exist result : " + existUser,"AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		if("".equals(mobileCountryCode) || "".equals(mobileNumber))
			mobileNumber = "0";
		else			
			mobileNumber = mobileCountryCode +"-"+mobileNumber;
		
		if(!"".equals(gender) && ("Female".equalsIgnoreCase(gender.trim()) || "F".equalsIgnoreCase(gender.trim())))
			gender = "F";
		else if(!"".equals(gender) && ("Male".equalsIgnoreCase(gender.trim()) || "M".equalsIgnoreCase(gender.trim())))
			gender = "M";
		else if(gender.length() > 1)
			gender = null;
		
		if (existUser != null && !"".equals(existUser))
		{
			userId = existUser;
			remitAPIReqDTO.setUserId(existUser);
			
			ArrayList userData = new ArrayList();
			
			userData.add(remitAPIReqDTO.getGroupId()); //0
			userData.add(remitAPIReqDTO.getUserId()); //1
			userData.add(gender); //2
			userData.add(dateOfBirth); //3
			userData.add(address); //4
			userData.add(""); //5	
			userData.add(state); //6					
			userData.add(city); //7
			userData.add(pinCode); //8	
			userData.add("U");//9 regRecordStatus	
			userData.add("");//10
			userData.add("");//11
			userData.add("");//12					
			userData.add("");//13
			userData.add("");//14
			userData.add("");//15
			userData.add("");//16
			userData.add("");//17
			userData.add("");//18
			userData.add("");//19
			userData.add("");//20
			userData.add("");//21
			userData.add(nationality);//22
			userData.add(nationality);//23
			userData.add("");//24
			userData.add("");//25
			userData.add("");//26
			userData.add("");//27
			userData.add("");//28
			userData.add("");//29
			userData.add("");//30
			userData.add("");//31
			userData.add("");//32
			userData.add("");//33
			userData.add("");//34
			userData.add("");//35
			userData.add("");//36
			userData.add("");//37
			userData.add("");//38
			userData.add("");//39
			userData.add("");//40
			userData.add("");//41
			userData.add("");//42
			userData.add("");//43
			userData.add("");//44
			userData.add("");//45
			userData.add("");//46
			userData.add("");//47
			userData.add("");//48
			userData.add(emailId); //49
			userData.add(mobileNumber); //50
			userData.add("");//51
			userData.add("");//52
			userData.add("");//53
			userData.add("");//54
			userData.add("");//55
			userData.add("true");//56
			userData.add(firstName);//57
			userData.add(middleName);//58
			userData.add(lastName);//59
			userData.add(customerType);//60
			
			if(!"FALSE".equalsIgnoreCase(EnvProperties.getPropertyValue("AU_UPDATE_SSO_DATA") == null ? "" : EnvProperties.getPropertyValue("AU_UPDATE_SSO_DATA")))
			{
				try
				{
					int result  = rgUserCntrl.updateSenderProfile(userData);
					
					Logger.log("update result : " + result, "AUBankIntegrationService.java","ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in updateSenderProfile method", "AUBankIntegrationService.java","ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
		}
		else
		{
			//register user
			
			if("".equals(emailId))
				emailId = "sample@test.com";
			
			if("".equals(dateOfBirth))
				dateOfBirth = "1900-01-01";
			
			CountryController countryCntrl = new CountryController();
			ArrayList countryInfo = new ArrayList();
			
			try
			{
				countryInfo = countryCntrl.getAllCountryList(remitAPIReqDTO.getGroupId(),country);
			}
			catch(Throwable t)
			{
				Logger.log("4032-1 ERROR: getCountryDetails method webAPI: ", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			} 
			
			if(countryInfo != null && countryInfo.size() > 0)
			{
				String [] temp	= (String [])countryInfo.get(0);

				mobileCountryCode	= (temp[5] == null) ? "91" : temp[5];
				countryCode			= (temp[0] == null) ? "IN" : temp[0];
			}
						
			if(!"".equals(pan))
			{
				try
				{
					EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
					pan = encDec.encryptString(pan.trim().toUpperCase());
				}
				catch(Throwable t)
				{
					Logger.log("Error while encrypting pan : " + pan, "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
			}
						
			//****************** Verify Data in requestHandlerDataObject ******************
			rgUserCntrl.rgUserDataObj.setLoggedInGroupId(remitAPIReqDTO.getGroupId().toUpperCase());
			rgUserCntrl.rgUserDataObj.setLoggedInEmailId(emailId);
			rgUserCntrl.rgUserDataObj.setHostAddress(remitAPIReqDTO.getIpAddress());
			rgUserCntrl.rgUserDataObj.setGroupId(remitAPIReqDTO.getGroupId().toUpperCase());
			rgUserCntrl.rgUserDataObj.setRoleId("2");
			rgUserCntrl.rgUserDataObj.setRoleType("SEND");

			rgUserCntrl.rgUserDataObj.setLoginId(cif);
			rgUserCntrl.rgUserDataObj.setPassword("NA");
			rgUserCntrl.rgUserDataObj.setEmailId(emailId);
			rgUserCntrl.rgUserDataObj.setAlternateEmailId("");
			
			rgUserCntrl.rgUserDataObj.setFirstName(firstName);
			rgUserCntrl.rgUserDataObj.setMiddleName(middleName);
			rgUserCntrl.rgUserDataObj.setLastName(lastName);
			rgUserCntrl.rgUserDataObj.setGender(gender);
			rgUserCntrl.rgUserDataObj.setDob(dateOfBirth);
			
			rgUserCntrl.rgUserDataObj.setTelNo( "");
			rgUserCntrl.rgUserDataObj.setFax("");
			rgUserCntrl.rgUserDataObj.setMobile(mobileNumber);
			rgUserCntrl.rgUserDataObj.setAddress1(address);
			rgUserCntrl.rgUserDataObj.setAddress2("");
			rgUserCntrl.rgUserDataObj.setAddress3("");
			
			rgUserCntrl.rgUserDataObj.setStreet("");
			rgUserCntrl.rgUserDataObj.setCity(city);
			rgUserCntrl.rgUserDataObj.setCountryCode(countryCode);
			rgUserCntrl.rgUserDataObj.setState(state);
			rgUserCntrl.rgUserDataObj.setZip(pinCode);
			
			rgUserCntrl.rgUserDataObj.setPassportNo("");
			rgUserCntrl.rgUserDataObj.setPassportIssuePlace("");
			rgUserCntrl.rgUserDataObj.setPassportExpiryDt("");
			rgUserCntrl.rgUserDataObj.setPassportNationality("");
			rgUserCntrl.rgUserDataObj.setMrzNo("");
			rgUserCntrl.rgUserDataObj.setPassportPersonalNo("");
			rgUserCntrl.rgUserDataObj.setDrivingLicenseNo("");
			rgUserCntrl.rgUserDataObj.setNin("");
			rgUserCntrl.rgUserDataObj.setSin("");
			
			rgUserCntrl.rgUserDataObj.setEducation("");				
			rgUserCntrl.rgUserDataObj.setIndustry("");				
			rgUserCntrl.rgUserDataObj.setIncome("");
			rgUserCntrl.rgUserDataObj.setMarketingRef("");
			rgUserCntrl.rgUserDataObj.setPeriodicUpdates("N");
			rgUserCntrl.rgUserDataObj.setMarketingCommunication("");
			rgUserCntrl.rgUserDataObj.setLeadId("0");
			
			rgUserCntrl.rgUserDataObj.setAddress4("");

			rgUserCntrl.rgUserDataObj.setAddress5("");
			
			rgUserCntrl.rgUserDataObj.setRegRecordStatus("P");
			
			rgUserCntrl.rgUserDataObj.setSendCategoryId("NORMAL");	//TODO set default category Id

			rgUserCntrl.rgUserDataObj.setUniqueIdentifierType("PAN");
			rgUserCntrl.rgUserDataObj.setUniqueIdentifierValue(pan);
			rgUserCntrl.rgUserDataObj.setPageReferer("");
			rgUserCntrl.rgUserDataObj.setRecvCountryCode("US");
			rgUserCntrl.rgUserDataObj.setChannelId(remitAPIReqDTO.getChannelId());
			rgUserCntrl.rgUserDataObj.setCustType(customerType);
			
			countryInfo = new ArrayList();
			String timeZone = "+05:30", timeZone_tz = "India Standard Time";
			
			countryCntrl = new CountryController();
			
			try
			{
				countryInfo = countryCntrl.getCountryDetails(countryCode,remitAPIReqDTO.getGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(countryInfo != null && countryInfo.size() > 0)
			{
				String [] temp	= (String [])countryInfo.get(0);
				timeZone		= (temp[6] == null) ? "+05:30" : temp[6];
				timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
			}
			
			rgUserCntrl.rgUserDataObj.setTimeZone(timeZone);
			rgUserCntrl.rgUserDataObj.setTimeZone_tz(timeZone_tz);
			rgUserCntrl.rgUserDataObj.setCitizenship(nationality == null ? "" : nationality);
			rgUserCntrl.rgUserDataObj.setNationality(nationality == null ? "" : nationality);
			rgUserCntrl.rgUserDataObj.setSourceType("SSO");

			//****************** Verify Data in requestHandlerDataObject ******************
			
			int insResult = -1;
			
			try
			{
				insResult = rgUserCntrl.createUser();			
			}
			catch(Throwable t)
			{
				Logger.log("4032 ERROR: createUser() webAPI: ", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			Logger.log("user registered successfully custId : "+ cif + " insResult : "+insResult, "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			ArrayList result = new ArrayList<>();

			if(insResult > 0)
			{
				//check again with provided custId
				
				try
				{
					result  = rgUserCntrl.getLoginDetails(remitAPIReqDTO.getGroupId(), cif);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getLoginDetails method calling", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				Logger.log("after auto signup Check login Exist result : " + result.size(), "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			}
			
			if (result != null && result.size() > 0)
			{
				String [] temp	= (String []) result.get(0);
				
				userId = rgUserCntrl.getUserId(remitAPIReqDTO.getGroupId(), temp[0]);
			
				remitAPIReqDTO.setUserId(userId);
				
				int updateResult = -1;
				
				try
				{
					updateResult  = rgUserCntrl.updateSenderCustId(remitAPIReqDTO.getGroupId(), userId,cif);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in updateSenderCustId method calling", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				/*EventHandler eh = new EventHandler();
				
				eh.setGroupId((loginReqDto.getGroupId() == null ? "IFR" : loginReqDto.getGroupId()));
				eh.setUserId(userId);
				eh.setEventName("US_IN_REGISTRATION_MAIL");
				eh.raiseEvent();*/
				
				Logger.log("updateSenderCustId updateResult : " + updateResult , "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			}		
		}
		
		if(null != remitAPIReqDTO.getUserId() && !"".equals(remitAPIReqDTO.getUserId()) && !"".equals(userId == null ? "" : userId))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Data successfully updated.");
			remitAPIResDTO.setToken(cif);
			remitAPIResDTO.setUserRefIdInfo(remitAPIReqDTO.getUserId());
			
			Boolean checkValidAcc = false;
			Boolean checkCASaAcc = false;
			
			try
			{
				
				
				if(!"".equals(permissibleAccountNumber) && permissibleAccountNumber.indexOf("|") > -1)
				{
					String permissibleAccountNumber1[]	= permissibleAccountNumber.split("\\|");
					String accountBalance1[]			= accountBalance.split("\\|");
					String accountStatus1[]				= accountStatus.split("\\|");
					String homeBranchName1[]			= homeBranchName.split("\\|");
					String homeBranchId1[]				= homeBranchId.split("\\|");
					String moduleCode1[]				= moduleCode.split("\\|");
					
					for (int i = 0; i < permissibleAccountNumber1.length; i++) 
					{	
						permissibleAccountNumber	= permissibleAccountNumber1[i] == null ? "" : permissibleAccountNumber1[i];
						accountBalance				= accountBalance1[i] == null ? "" : accountBalance1[i];
						accountStatus				= accountStatus1[i] == null ? "" : accountStatus1[i];
						homeBranchName				= homeBranchName1[i] == null ? "" : homeBranchName1[i];
						homeBranchId				= homeBranchId1[i] == null ? "" : homeBranchId1[i];
						moduleCode					= moduleCode1[i] == null ? "" : moduleCode1[i];

						String recordstatus = "D";
						
						if(!"".equals(permissibleAccountNumber))
						{
							if(!"".equals(accountStatus) && remitAPIReqDTO.getChannelId().toUpperCase().trim().indexOf("_NTB") > -1)
							{
								checkValidAcc = true;
								
								if(!"C".equalsIgnoreCase(moduleCode) && "8".equals(accountStatus))
								{
									recordstatus = "R";
									checkCASaAcc = true;
								}
							}
							else if(!"".equals(accountStatus) && "8".equals(accountStatus))
							{
								checkValidAcc = true;
								
								if("C".equalsIgnoreCase(moduleCode) || "".equals(moduleCode))
								{
									recordstatus = "R";
									checkCASaAcc = true;
								}
							}
							
							ArrayList<String> nickNameData = new ArrayList<String>();
							ArrayList result = new ArrayList();	
							
							AccountController accCntrl = new AccountController();
							
							String nickName = cif+permissibleAccountNumber;
							
							Logger.log("Sender account Nickname : " + nickName, "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
							
							nickNameData.add(remitAPIReqDTO.getGroupId());
							nickNameData.add(remitAPIReqDTO.getUserId());
							nickNameData.add(nickName);
							
							if(!"FALSE".equalsIgnoreCase(EnvProperties.getPropertyValue("AU_CHECK_UNIQUE_ACC") == null ? "" : EnvProperties.getPropertyValue("AU_CHECK_UNIQUE_ACC")))
							{
								try
								{
									result  = accCntrl.checkBankAccNickname(nickNameData);
								}
								catch(Throwable t)
								{
									Logger.log("4003 Error in checkBankAccNickname ",  "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
								}
							}
							
							if (result != null && result.size() > 0)
							{
								Logger.log("Nickname already exist for user : " + remitAPIReqDTO.getUserId() , "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
								
								String sendAccId = (String)((String[])result.get(0))[1];
								
								ArrayList<String> reqData = new ArrayList<String>();
																
								reqData.add(remitAPIReqDTO.getGroupId());	//0
								reqData.add(remitAPIReqDTO.getUserId());	//1
								reqData.add(remitAPIReqDTO.getUserId());	//loginId 2
								reqData.add(nickName);						//3		
								reqData.add((firstName + " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim());	//4
								reqData.add("AU Small Finance Bank");		//5
								reqData.add(permissibleAccountNumber);		//6
								reqData.add("");	//7
								reqData.add("");	//8	
								reqData.add("");	//9	
								reqData.add("");	//10	
								reqData.add("");	//11
								reqData.add("");	//12
								reqData.add("");	//13
								reqData.add("");	//14
								reqData.add("");	//15
								reqData.add("");	//16
								reqData.add(homeBranchId);	//17 branchCode
								reqData.add("");	//18
								reqData.add("");	//19
								reqData.add(homeBranchName);	//20 branchname
								reqData.add("");	//21
								reqData.add(sendAccId);	//22
								reqData.add(accountBalance);	//23 field1
								reqData.add(recordstatus);		//24 recordstatus
								
								int updResult = -1;
								try
								{
									updResult  = accCntrl.modifySenderAccount(reqData);
								}
								catch(Throwable t)
								{
									Logger.log("4003 Error in modifySenderAccount ", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
								}								
							}
							else
							{
								ArrayList<String> reqData = new ArrayList<String>();
												
								reqData.add(remitAPIReqDTO.getGroupId());
								reqData.add(remitAPIReqDTO.getUserId());
								reqData.add(remitAPIReqDTO.getUserId()); // loginId
								reqData.add(nickName);
								reqData.add("2"); // roleId
								reqData.add(countryCode);
								reqData.add("INR");
								reqData.add("Y"); // outwardFlag
								reqData.add((firstName + " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim());
								reqData.add("AU Small Finance Bank"); // 10
								reqData.add(permissibleAccountNumber);
								reqData.add("S");
								reqData.add("");
								reqData.add("INR");
								reqData.add("");
								reqData.add("");
								reqData.add("");
								reqData.add("");
								reqData.add("");
								reqData.add(""); // 20 sort code
								reqData.add("AUBL0002029");
								reqData.add("");
								reqData.add(homeBranchId);
								reqData.add(homeBranchName);
								reqData.add("");
								reqData.add("");
								reqData.add(country);
								reqData.add(""); // creditValue
								reqData.add(""); // creditValue2
								reqData.add(""); // creditValue3   // 30
								reqData.add(""); // debitValue
								reqData.add("0"); // noOfAttempts
								reqData.add("");
								reqData.add("N"); // isSameBank
								reqData.add("");
								reqData.add(""); // txnPurpose
								reqData.add("Y");
								reqData.add("A"); // authStatus
								reqData.add(recordstatus); // recordStatus
								reqData.add(""); // 40
								reqData.add("Y"); // isActive
								reqData.add(remitAPIReqDTO.getUserId());
								reqData.add(""); // updatedBy
								reqData.add(""); // authorizedBy
								reqData.add(""); // userRole
								reqData.add("");
								reqData.add("");
								reqData.add(""); // verifiedBy
								reqData.add(accountBalance); // field1
								reqData.add(""); // field2  // 50
								
								int addResult = -1;
								try
								{
									addResult  = accCntrl.addSenderAccount(reqData);
								}
								catch(Throwable t)
								{
									Logger.log("4003 Error in addSenderAccount method ", "AUBankIntegrationService.java", "ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
								}
								
								Logger.log("add bank Result : " + addResult, "AUBankIntegrationService.java", "ssoProcessing_service", null , Logger.INFO, remitAPIReqDTO.getGroupId());
							}
						}
					}
				}
				
				if(!(remitAPIReqDTO.getChannelId().toUpperCase().trim().indexOf("_NTB") > -1))
				{
					if(!checkValidAcc)
					{
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.invalidAccountUser_"+remitAPIReqDTO.getGroupId(),language));
					}
					else if(!checkCASaAcc)
					{
						remitAPIResDTO.setStatus("F");
						remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.invalidCASAAccountUser_"+remitAPIReqDTO.getGroupId(),language));
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while parsing permissibleAccountNumber list : " + permissibleAccountNumber, "AUBankIntegrationService.java","ssoProcessing_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		Logger.log("-----------------------END------------------------\n", "AUBankIntegrationService.java", "ssoProcessing_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		return remitAPIResDTO;
	}
	
	public AUBankSSODetailsResponseDTO ssoDetails(AUBankSSODetailsRequestDTO ssoReqDTO) throws Throwable
	{
		AUBankSSODetailsResponseDTO ssoResDTO = new AUBankSSODetailsResponseDTO();
		RGUserController rgUserCntrl = new RGUserController();
		
		ArrayList result = new ArrayList();
		
		ssoResDTO.setRequestId(ssoReqDTO.getRequestId());
		ssoResDTO.setResponseType(ssoReqDTO.getRequestType());
		ssoResDTO.setGroupId(ssoReqDTO.getGroupId());
		ssoResDTO.setResponseId(ssoReqDTO.getRemitRequestId());
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(ssoReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(ssoReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(ssoReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(ssoReqDTO.getRemitRequestId());	
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", ssoReqDTO.getUserId());
		siteValidation.checkNumberValue("userId", "label.common.userId", ssoReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "label.common.userId", ssoReqDTO.getUserId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(ssoReqDTO.getGroupId()); 
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";	
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java", "SiteValidation", null, Logger.WARNING,ssoReqDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+ssoReqDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		String loginId = "";
		
		if("SCB".equalsIgnoreCase(ssoReqDTO.getGroupId()))
		{	
			try
			{
				ArrayList userData = rgUserCntrl.getUserDetailsFromUserId(ssoReqDTO.getGroupId(), ssoReqDTO.getUserId());
				
				if(null != userData && userData.size() > -1)
				{
					String [] temp	= (String [])userData.get(0);
					
					loginId = temp[25] == null ? "" : temp[25];
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in calling getUserDetailsFromUserId", "AUBankIntegrationService.java", "ssoDetails_service", t, Logger.CRITICAL,ssoReqDTO.getGroupId());
			}
		}
		else
		{
			try
			{
				loginId = rgUserCntrl.getLoginId(ssoReqDTO.getGroupId(), ssoReqDTO.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in calling getLoginId", "AUBankIntegrationService.java", "ssoDetails_service", t, Logger.CRITICAL,ssoReqDTO.getGroupId());
			}
		}
		
		if(null != loginId && !"".equals(loginId))
		{
			try
			{
				result  = rgUserCntrl.ssoDetailsAU(ssoReqDTO.getGroupId(), loginId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in calling method ssoDetailsAU ", "AUBankIntegrationService.java","ssoDetails_service", t, Logger.CRITICAL,ssoReqDTO.getGroupId());
			}
		}

		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
		
		if(null != result && result.size() > 0)
		{	
			String [] temp	= (String [])result.get(0);
			
			String accountNo2 = (temp[19] == null ? "" : temp[19]).trim();
			String accBal = temp[20] == null ? "" : temp[20];
			
			if("SCB".equalsIgnoreCase(ssoReqDTO.getGroupId()))
			{
				String accountNo1 = "", schemeCode = ""; 
				accBal = "";
				String accountNoList = encDec.decryptString(accountNo2);
				accountNo2 = "";
				
		        if(accountNoList.contains("~"))
		        {
		        	String accArrList[] = accountNoList.split("~", Integer.MAX_VALUE);
		           
		        	for(int i = 0; i < accArrList.length; i++) 
		        	{	
		        		accountNo1 = accArrList[i].split(";", Integer.MAX_VALUE)[0];
		        		schemeCode += accArrList[i].split(";", Integer.MAX_VALUE)[1]+"~";
		        		accBal += accArrList[i].split(";", Integer.MAX_VALUE)[3]+"~";
		        		
		        		accountNo2 = accountNo2  + "~" + accountNo1;
		        	}
		        	accountNo2 = accountNo2.substring(1);
		        	schemeCode = schemeCode.substring(0,schemeCode.length()-1);
		        	accBal = accBal.substring(0,accBal.length()-1);
		        }
		        else
		        {
		        	accountNo2 = accountNoList.split(";", Integer.MAX_VALUE)[0];
		        	schemeCode = accountNoList.split(";", Integer.MAX_VALUE)[1];
		        	accBal = accountNoList.split(";", Integer.MAX_VALUE)[3];
		        }
			}
			
			String crnNo 		= temp[0] == null ? "" : temp[0];
			String aadhaarNumber= temp[1] == null ? "" : temp[1];
			String firstName 	= temp[2] == null ? "" : temp[2];
			String middleName 	= temp[3] == null ? "" : temp[3];
			String lastName 	= temp[4] == null ? "" : temp[4];
			String mobile 		= temp[5] == null ? "" : temp[5];
			String emailId 		= temp[6] == null ? "" : temp[6];
			String panNumber 	= temp[7] == null ? "" : temp[7];
			String Gender 		= temp[8] == null ? "" : temp[8];
			String dob 			= temp[9] == null ? "" : temp[9];
			String resAddress1 	= temp[10] == null ? "" : temp[10];
			String resAddress2 	= temp[11] == null ? "" : temp[11];
			String resState 	= temp[12] == null ? "" : temp[12];
			String resCity 		= temp[13] == null ? "" : temp[13];
			String resPostCode 	= temp[14] == null ? "" : temp[14];
			String nationality 	= temp[15] == null ? "" : temp[15];
			String future1 		= temp[16] == null ? "" : temp[16];
			String future2 		= temp[17] == null ? "" : temp[17];
			String noOfAcc 		= temp[18] == null ? "" : temp[18];
			String accList 		= accountNo2;
			String balList 		= accBal;
			String regType 		= temp[21] == null ? "" : temp[21];
			String ssoLoginRequest = temp[22] == null ? "" : temp[22];
			String ssoLoginResponse= temp[23] == null ? "" : temp[23];
			String createdDate 	= temp[24] == null ? "" : temp[24];
			String ssoGroupId 	= temp[25] == null ? "" : temp[25];
			String ssoUserId 	= temp[26] == null ? "" : temp[26];
			String ssoLoginId 	= temp[27] == null ? "" : temp[27];
			String ssoRegResponse = temp[28] == null ? "" : temp[28];
			String isSpecifiedCustomer	= temp[29] == null ? "" : temp[29];
			String flgInoperativePan	= temp[30] == null ? "" : temp[30];
			String custIpAddress	= temp[32] == null ? "" : temp[32];
				
			ssoResDTO.setCrnNo(crnNo);
			ssoResDTO.setAadhaarNumber(aadhaarNumber);
			ssoResDTO.setFirstName(firstName);
			ssoResDTO.setMiddleName(middleName);
			ssoResDTO.setLastName(lastName);
			ssoResDTO.setMobile(mobile);
			ssoResDTO.setEmailid(emailId);
			ssoResDTO.setPanNumber(panNumber);
			ssoResDTO.setGender(Gender);
			ssoResDTO.setDob(dob);
			ssoResDTO.setResAddress1(resAddress1);
			ssoResDTO.setResCity(resCity);
			ssoResDTO.setResState(resState);
			ssoResDTO.setResPostCode(resPostCode);
			ssoResDTO.setNationality(nationality);
			ssoResDTO.setFuture1(future1);
			ssoResDTO.setFuture2(future2);
			ssoResDTO.setNoOfAcc(noOfAcc);
			ssoResDTO.setAccList(accList);
			ssoResDTO.setBalList(balList);
			ssoResDTO.setRegType(regType);
			ssoResDTO.setSSOLoginRequest(ssoLoginRequest);
			ssoResDTO.setSSOLoginResponse(ssoLoginResponse);
			ssoResDTO.setCreatedDate(createdDate);
			ssoResDTO.setGroupId(ssoGroupId);
			ssoResDTO.setUserId(ssoUserId);
			ssoResDTO.setLoginId(ssoLoginId);
			ssoResDTO.setSSORegResponse(ssoRegResponse);
			ssoResDTO.setIsSpecifiedCustomer(isSpecifiedCustomer);
			ssoResDTO.setFlgInoperativePan(flgInoperativePan);
			ssoResDTO.setLoginDevice(temp[31] == null ? "" : temp[31]);
			ssoResDTO.setCustIpAddress(custIpAddress == null ? "" : custIpAddress);
			
			ssoResDTO.setStatus("S");
			ssoResDTO.setMessage("Success");
		}
		else
		{
			ssoResDTO.setErrorCode("4003");
			ssoResDTO.setErrorMessage("No Records Found");
			ssoResDTO.setStatus("F");
		}
		
		return ssoResDTO;
	}

	public RemitAPIResponseDTO amLock(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "amLock_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String beneFName = "", beneMName = "", beneLName = "", senderFName = "", senderMName = "", senderLName = "", recvAmount = "";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setTxnRefNo(temp[35] == null ? "" : temp[35]);	
			
			if("IAU".equals(remitAPIReqDTO.getGroupId()))
				remitAPIReqDTO.setTransactionBranch("2011");
			else
				remitAPIReqDTO.setTransactionBranch(temp[61] == null ? "" : temp[61]);
			
			remitAPIReqDTO.setRecvCurrency(temp[25] == null ? "" : temp[25]);		
			remitAPIReqDTO.setCdDate(temp[4] == null ? "" : temp[4]);
			
			if("IAU".equals(remitAPIReqDTO.getGroupId()))
				remitAPIReqDTO.setCustRef(temp[53] == null ? "" : temp[53]);
			else
				remitAPIReqDTO.setCustRef(temp[150] == null ? "" : temp[150]);
			
			remitAPIReqDTO.setCustomerId(temp[150] == null ? "" : temp[150]);	
			
			remitAPIReqDTO.setBeneficiaryBank((temp[20] == null ? "" : temp[20]).trim());	 	
			remitAPIReqDTO.setIntermediaryBank("");	 
			
			beneFName = (temp[11] == null ? "" : temp[11]).trim();
			beneMName = (temp[12] == null ? "" : temp[12]).trim();
			beneLName = (temp[13] == null ? "" : temp[13]).trim();
			senderFName = (temp[160] == null ? "" : temp[160]).trim();
			senderMName = (temp[161] == null ? "" : temp[161]).trim();
			senderLName = (temp[162] == null ? "" : temp[162]).trim();
			recvAmount	= (temp[23] == null ? "0.00" : temp[23]).trim();
		}
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			
			if(!"".equals(beneFName))
				beneFName = encDec.decryptString(beneFName);
			
			if(!"".equals(beneMName))
				beneMName = encDec.decryptString(beneMName);
			
			if(!"".equals(beneLName))
				beneLName = encDec.decryptString(beneLName);
			
			if(!"".equals(senderFName))
				senderFName = encDec.decryptString(senderFName);
			
			if(!"".equals(senderMName))
				senderMName = encDec.decryptString(senderMName);
			
			if(!"".equals(senderLName))
				senderLName = encDec.decryptString(senderLName);
			
			int twoDecimal = (int) Math.round(Double.valueOf(recvAmount));
						
			remitAPIReqDTO.setHoldAmount(""+twoDecimal);		
			remitAPIReqDTO.setBeneficiaryName(((beneFName == null ? "" : (beneFName+ " "))+(beneMName == null ? "" : (beneMName+ " "))+(beneLName == null ? "" : beneLName)).trim().replaceAll("\\s+", " "));
			remitAPIReqDTO.setApplicantName(((senderFName == null ? "" : (senderFName+ " "))+(senderMName == null ? "" : (senderMName+ " "))+(senderLName == null ? "" : senderLName)).trim().replaceAll("\\s+", " "));
		}
		catch(Throwable t)
		{
			Logger.log("Error while decrypting data", "AUBankIntegrationService.java", "amLock_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.amLock(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling holdMarking ", "AUBankIntegrationService.java","amLock_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
			}
			else
			{				
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong. Please try after sometime." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO commonTxnFetch(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "commonTxnFetch_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String beneFName = "", beneMName = "", beneLName = "", senderFName = "", senderMName = "", senderLName = "", recvAmount = "";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setTxnRefNo(temp[35] == null ? "" : temp[35]);	
			remitAPIReqDTO.setReferenceNumber(temp[129] == null ? "" : temp[129]);	
			remitAPIReqDTO.setCustRef(temp[140] == null ? "" : temp[140]);	 //sourceCode
			remitAPIReqDTO.setCustomerId(temp[150] == null ? "" : temp[150]);	
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.commonTxnFetch(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling commonTxnFetch ", "AUBankIntegrationService.java","commonTxnFetch_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
			}
			else
			{				
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong. Please try after sometime." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO singleTxnFetch(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("referenceNumber", "label.common.referenceNumber", remitAPIReqDTO.getReferenceNumber());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "singleTxnFetch_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String beneFName = "", beneMName = "", beneLName = "", senderFName = "", senderMName = "", senderLName = "", recvAmount = "", obpmRefNo = "";
		
		obpmRefNo = remitAPIReqDTO.getReferenceNumber() == null ? "" : remitAPIReqDTO.getReferenceNumber();
		
		Logger.log(" obpmRefNo : "+obpmRefNo , "AUBankIntegrationService.java", "singleTxnFetch_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setTxnRefNo(temp[35] == null ? "" : temp[35]);	
			remitAPIReqDTO.setReferenceNumber(obpmRefNo); // OBPM REF NO
			remitAPIReqDTO.setCustRef(temp[140] == null ? "" : temp[140]);	 //sourceCode
			remitAPIReqDTO.setCustomerId(temp[150] == null ? "" : temp[150]);	
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.singleTxnFetch(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling singleTxnFetch ", "AUBankIntegrationService.java","singleTxnFetch_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
				remitAPIResDTO.setStatusFlag(resultMap.get("txnStatus") == null ? "" : resultMap.get("txnStatus"));
			}
			else
			{				
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong. Please try after sometime." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public AUBankIntegrationResponseDTO singlepayout(AUBankSinglepayoutReqDTO remitAPIReqDTO) throws Throwable 
	{
		AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String recvAccNumber = "", beneFName = "", beneMName = "", beneLName = "", senderFName = "", senderMName = "", senderLName = "", recvAmount = "", accountNo = "", address1 = "", address2 = "", remitterPAN = "", recvAddress = "", recvAddress2 = "", emailId = "", recvNickName = "", address3 = "", address4 = "", recvAddress3 = "", recvAddress4 = "", intrmyagt1adrline1 = "", intrmyagt1adrline2 = "", intrmyagt1adrline3 = "", intrmyagt1adrline4 = "", remarks = "", studentId = "", studentName = "", recvState = "", recvCity = "", custType = "", euroCountry = "", recvCurrency = "", sendAmount = "", razorpayPaymentId = "", payModeType = "",sortCodeMicr="";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			
			sendAmount = (temp[7] == null ? "" : temp[7]);
			razorpayPaymentId = (temp[129] == null ? "" : temp[129]);
			payModeType = (temp[113] == null ? "" : temp[113]).trim();
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setTxnRefNo(temp[35] == null ? "" : temp[35]);		//txnRefNo
			remitAPIReqDTO.setCredttm(temp[4] == null ? "" : temp[4]);			//bookingDate	
			
			if(null != temp[195] && !"".equals(temp[195] == null ? "" : temp[195]))
				remitAPIReqDTO.setCustomerNo(temp[195] == null ? "" : temp[195]);	//loginId/cif
			else
				remitAPIReqDTO.setCustomerNo(temp[150] == null ? "" : temp[150]);	//loginId/cif
			
			remitAPIReqDTO.setRecvr(temp[179] == null ? "" : temp[179]);			//recvMicr
			remitAPIReqDTO.setInstrid(temp[35] == null ? "" : temp[35]);		//txnRefNo
			remitAPIReqDTO.setInstrid(temp[35] == null ? "" : temp[35]);		//cdtraccothrid
			
			remitAPIReqDTO.setSendCountry(temp[24] == null ? "" : temp[24]);	//recvCountryCode
			sortCodeMicr = (temp[73] == null ? "" : temp[73]);
			recvAccNumber = temp[18] == null ? "" : temp[18]; //recvAccNumber
			beneFName 	= (temp[11] == null ? "" : temp[11]).trim();
			beneMName	= (temp[12] == null ? "" : temp[12]).trim();
			beneLName 	= (temp[13] == null ? "" : temp[13]).trim();
			senderFName = (temp[160] == null ? "" : temp[160]).trim();
			senderMName = (temp[161] == null ? "" : temp[161]).trim();
			senderLName = (temp[162] == null ? "" : temp[162]).trim();
			accountNo 	= (temp[45] == null ? "" : temp[45]).trim();
			address1	= (temp[170] == null ? "" : temp[170]).trim();
			address2	= (temp[171] == null ? "" : temp[171]).trim();
			remitterPAN	= (temp[172] == null ? "" : temp[172]).trim();
			recvAddress	= (temp[14] == null ? "" : temp[14]).trim();
			recvAddress2	= (temp[135] == null ? "" : temp[135]).trim();
			emailId 		= (temp[177] == null ? "" : temp[177]).trim();
			recvNickName	= (temp[10] == null ? "" : temp[10]).trim();
			remarks			= (temp[51] == null ? "" : temp[51]).trim();
			studentId		= (temp[112] == null ? "" : temp[112]).trim();	//payModeType4
			studentName		= (temp[114] == null ? "" : temp[114]).trim();	//payModeType5
			recvState		= (temp[68] == null ? "" : temp[68]).trim();	//recvState
			recvCity		= (temp[69] == null ? "" : temp[69]).trim();	//recvCity
			euroCountry		= temp[24] == null ? "" : temp[24];
				
			recvAddress3 = (recvCity + " " + recvState).trim().replaceAll("\\s+", " ");
			
			recvCurrency = (temp[25] == null ? "" : temp[25]).trim();
			remitAPIReqDTO.setCdtraccccy(temp[25] == null ? "" : temp[25]);			//recvCurrencyCode
			remitAPIReqDTO.setCdtraccccy("");										//recvCurrencyCode
			remitAPIReqDTO.setFieldValueUltimateService(temp[110] == null ? "" : temp[110]);		//payModeType3
			remitAPIReqDTO.setInstdamt(temp[23] == null ? "" : temp[23]);			//recvAmount
			remitAPIReqDTO.setInstdamtccy(temp[25] == null ? "" : temp[25]);		//recvCurrencyCode	
			remitAPIReqDTO.setSndrChgCcy1(temp[25] == null ? "" : temp[25]);		//recvCurrencyCode	
			remitAPIReqDTO.setSndrChgAmt1("000");									//hard coded	
			remitAPIReqDTO.setDbtraccccy(temp[6] == null ? "" : temp[6]);			//sendCurrencyCode
			remitAPIReqDTO.setChrgbr(temp[168] == null ? "" : temp[168]);			//swiftChargeType
			remitAPIReqDTO.setTxnFee(temp[39] == null ? "" : temp[39]);				//groupTxnFee
			remitAPIReqDTO.setGstOnCharges(temp[97] == null ? "" : temp[97]);		//feeTax
			remitAPIReqDTO.setCurrencyConversionTax(temp[167] == null ? "" : temp[167]);		//gstAmount
			remitAPIReqDTO.setTcsAmount(temp[164] == null ? "" : temp[164]);					//gstAmount
			remitAPIReqDTO.setTotalTcsTaxableAmount(temp[166] == null ? "" : temp[166]);		//isTCSApplied
			remitAPIReqDTO.setItDeclaration("YES");									//itDeclaration
			remitAPIReqDTO.setCdtrtwnnm(temp[69] == null ? "" : temp[69]);			//cdtrtwnnm
			remitAPIReqDTO.setCdtrctry(temp[24] == null ? "" : temp[24]);			//cdtrctry
			remitAPIReqDTO.setXchgrate(temp[71] == null ? "" : temp[71]);			//xchgrate CONVERSIONRATEAPPLIED
			//remitAPIReqDTO.setEqvtamt(temp[86] == null ? "" : temp[86]);			//enteredAmount
			remitAPIReqDTO.setEqvtamt("");											//enteredAmount
			remitAPIReqDTO.setCdtragtbicfi(temp[179] == null ? "" : temp[179]);		//recvMicr
			//remitAPIReqDTO.setCdtragtbicfi("");										//recvMicr
			remitAPIReqDTO.setPurpcd(temp[93] == null ? "" : temp[93]);				//purposeCode
			//remitAPIReqDTO.setPurpprtry(temp[55] == null ? "" : temp[55]);			//purposeDesc
			remitAPIReqDTO.setPurpprtry("");										//purposeDesc			
			remitAPIReqDTO.setDbtrtwnnm(temp[175] == null ? "" : temp[175]);		//city
			remitAPIReqDTO.setDbtrctry(temp[5] == null ? "" : temp[5]);				//country
			remitAPIReqDTO.setForeignBankCharges(temp[40] == null ? "" : temp[40]);	//custTxnFee
			remitAPIReqDTO.setPaymentMode((temp[113] == null ? "" : temp[113]).trim());
			remitAPIReqDTO.setProcessingPartner((temp[133] == null ? "" : temp[133]).trim());
			
			/*if(!"".equals((temp[168] == null ? "" : temp[168]).trim()) && "OUR".equalsIgnoreCase((temp[168] == null ? "" : temp[168]).trim()))
				remitAPIReqDTO.setChrgbr("Debt");
			else if(!"".equals((temp[168] == null ? "" : temp[168]).trim()) && "BEN".equalsIgnoreCase((temp[168] == null ? "" : temp[168]).trim()))
				remitAPIReqDTO.setChrgbr("Cred");*/
			
			 if("EU".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()) && recvState.indexOf(",") > -1)
			 {
				 euroCountry = recvState.split(",",-1)[1];

				 if(null != euroCountry && !"".equals(euroCountry))
					 remitAPIReqDTO.setCdtrctry(euroCountry);						//cdtrctry
			}
			 
			if("AE".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()))
			{
				String popCode = (temp[191] == null ? "" : temp[191]).trim();
				
				if(!"".equals(popCode == null ? "" : popCode))
				{
					remitAPIReqDTO.setPurpprtry(":26T:"+popCode);
					remitAPIReqDTO.setRgltryrptginf1("/BENEFRES/AE//"+popCode);
				}
			}
			 			 			 
			address3 = (temp[173] == null ? "" : temp[173]).trim();		//address3
			address4 = (temp[174] == null ? "" : temp[174]).trim();		//address4
			
			remitAPIReqDTO.setAdditionalField1(temp[178] == null ? "" : temp[178]);		//customerType

			String customerType = temp[178] == null ? "" : temp[178];
			custType = temp[178] == null ? "" : temp[178];
			String isLrsApplication = "N";
			
			if("LRS".equalsIgnoreCase(temp[178] == null ? "" : temp[178]))
			{
				customerType = "OTHERS";
				isLrsApplication = "Y";
			}
			
			
			try {
			    String[] utrParts = (temp[203] == null) ? new String[0] : temp[203].split(",");
			    remitAPIReqDTO.setUtrno1(utrParts.length > 0 ? utrParts[0] : "");
			    remitAPIReqDTO.setUtrno2(utrParts.length > 1 ? utrParts[1] : "");
			    remitAPIReqDTO.setUtrno3(utrParts.length > 2 ? utrParts[2] : "");
			} catch (Exception e) {
  				Logger.log("Error setting UTR fields from temp[203]: ", "AUBankIntegrationService.java", "singlepayout_service",e, Logger.CRITICAL,remitAPIReqDTO.getGroupId());

  				remitAPIReqDTO.setUtrno1("");
			    remitAPIReqDTO.setUtrno2("");
			    remitAPIReqDTO.setUtrno3("");
			}

			
			
			remitAPIReqDTO.setFieldValueCUSTOMER_TYPE(customerType);
			remitAPIReqDTO.setLrsApplication(isLrsApplication);
							
			if("S1107LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S0305LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()))
				remitAPIReqDTO.setAdditionalField2("LOAN");		//source of funds
			else
				remitAPIReqDTO.setAdditionalField2((temp[143] == null ? "" : temp[143]).trim());	//source of funds
			
			if("S1107LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S0305LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()))
				remitAPIReqDTO.setPurpcd(temp[187] == null ? "" : temp[187]);		//RbiPurposeCode
			
			String LRSTAXRULE_LRS1	= (EnvProperties.getPropertyValue("LRSTAXRULE_LRS1") == null ? "" : EnvProperties.getPropertyValue("LRSTAXRULE_LRS1")).trim().toUpperCase();
			String LRSTAXRULE_LRS2	= (EnvProperties.getPropertyValue("LRSTAXRULE_LRS2") == null ? "" : EnvProperties.getPropertyValue("LRSTAXRULE_LRS2")).trim().toUpperCase();
			String LRSTAXRULE_LRS3	= (EnvProperties.getPropertyValue("LRSTAXRULE_LRS3") == null ? "" : EnvProperties.getPropertyValue("LRSTAXRULE_LRS3")).trim().toUpperCase();
			String LRSTAXRULE_LRS4	= (EnvProperties.getPropertyValue("LRSTAXRULE_LRS4") == null ? "" : EnvProperties.getPropertyValue("LRSTAXRULE_LRS4")).trim().toUpperCase();
			
			String purpose = (remitAPIReqDTO.getPurpcd() == null ? "" : remitAPIReqDTO.getPurpcd()).trim().toUpperCase();
			
			if(!"".equals(LRSTAXRULE_LRS1 == null ? "" : LRSTAXRULE_LRS1) && !"".equals(purpose) && LRSTAXRULE_LRS1.indexOf(","+(purpose)+",") > -1)
				remitAPIReqDTO.setLrsTaxRule("LRS1");
			
			if(!"".equals(LRSTAXRULE_LRS2 == null ? "" : LRSTAXRULE_LRS2) && !"".equals(purpose) && LRSTAXRULE_LRS2.indexOf(","+(purpose)+",") > -1)
				remitAPIReqDTO.setLrsTaxRule("LRS2");
			
			if(!"".equals(LRSTAXRULE_LRS3 == null ? "" : LRSTAXRULE_LRS3) && !"".equals(purpose) && LRSTAXRULE_LRS3.indexOf(","+(purpose)+",") > -1)
				remitAPIReqDTO.setLrsTaxRule("LRS3");
			
			if(!"".equals(LRSTAXRULE_LRS4 == null ? "" : LRSTAXRULE_LRS4) && !"".equals(purpose) && LRSTAXRULE_LRS4.indexOf(","+(purpose)+",") > -1)
				remitAPIReqDTO.setLrsTaxRule("LRS4");
			
			if("S1107LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S1107WITHOUTLOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S0305WITHOUTLOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S0305LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || ((temp[93] == null ? "" : temp[93]).trim()).length() > 5)
				remitAPIReqDTO.setPurpcd(temp[187] == null ? "" : temp[187]);		//RbiPurposeCode
		}
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			
			if(!"".equals(recvAccNumber))
				recvAccNumber = encDec.decryptString(recvAccNumber);
			
			if(!"".equals(beneFName))
				beneFName = encDec.decryptString(beneFName);
			
			if(!"".equals(beneMName))
				beneMName = encDec.decryptString(beneMName);
			
			if(!"".equals(beneLName))
				beneLName = encDec.decryptString(beneLName);
			
			if(!"".equals(senderFName))
				senderFName = encDec.decryptString(senderFName);
			
			if(!"".equals(senderMName))
				senderMName = encDec.decryptString(senderMName);
			
			if(!"".equals(senderLName))
				senderLName = encDec.decryptString(senderLName);
			
			if(!"".equals(accountNo))
				accountNo = encDec.decryptString(accountNo);
			
			if(!"".equals(address1))
				address1 = encDec.decryptString(address1);
			
			if(!"".equals(address2))
				address2 = encDec.decryptString(address2);
			
			if(!"".equals(address3))
				address3 = encDec.decryptString(address3);
			
			if(!"".equals(address4))
				address4 = encDec.decryptString(address4);
			
			if(!"".equals(remitterPAN))
				remitterPAN = encDec.decryptString(remitterPAN);

			if(!"".equals(recvAddress))
				recvAddress = encDec.decryptString(recvAddress);

			if(!"".equals(recvAddress2))
				recvAddress2 = encDec.decryptString(recvAddress2);
			
			if(!"".equals(emailId))
				emailId = encDec.decryptString(emailId);
			
			if("null".equalsIgnoreCase(senderFName))
				senderFName = "";
			
			if("null".equalsIgnoreCase(senderMName))
				senderMName = "";
			
			if("null".equalsIgnoreCase(senderLName))
				senderLName = "";
			
			String beneName = ((beneFName == null ? "" : (beneFName+ " "))+(beneMName == null ? "" : (beneMName+ " "))+(beneLName == null ? "" : beneLName)).trim().replaceAll("\\s+", " ");
			String senderName = ((senderFName == null ? "" : (senderFName+ " "))+(senderMName == null ? "" : (senderMName+ " "))+(senderLName == null ? "" : senderLName)).trim().replaceAll("\\s+", " ");
			
			String ibanNo = "", recvAccNo = "";
			
			String regex = "^(?=.*[a-zA-Z])(?=.*[0-9])[A-Za-z0-9]+$";
			
			Pattern p = Pattern.compile(regex);
			String alphaNumBank= EnvProperties.getPropertyValue("COUNTRY_WITH_ALPHA_NUMERIC_ACC") == null ? "" : EnvProperties.getPropertyValue("COUNTRY_WITH_ALPHA_NUMERIC_ACC");
						
			if(!"".equals(recvAccNumber))
			{
				if((p.matcher(recvAccNumber)).matches() && !alphaNumBank.equalsIgnoreCase(euroCountry))
				{
					ibanNo = recvAccNumber;
				}
				else
				{
					recvAccNo = recvAccNumber;
				}
			}
						
			remitAPIReqDTO.setDbtraccnm(senderName);			
			remitAPIReqDTO.setCdtraccothrid((recvAccNo).trim()); //recvAccNumber
			remitAPIReqDTO.setDbtracctiban((accountNo).trim()); //accountNo
			remitAPIReqDTO.setDbtraccothrid((accountNo).trim()); //accountNo
			
			String curremtDate = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(Calendar.getInstance().getTime());
			remitAPIReqDTO.setReqdexctndt((curremtDate).trim()); 		//curremtDate
			remitAPIReqDTO.setActivationDate((curremtDate).trim()); 	//curremtDate
			remitAPIReqDTO.setRemitterPAN((remitterPAN).trim()); 		//remitterPAN
			remitAPIReqDTO.setAadharSeedingStatus("NO");				//aadharSeedingStatus
			remitAPIReqDTO.setCdtracctiban((ibanNo).trim());			//ibanNo
			remitAPIReqDTO.setDbtremailadr(emailId);					//emailId
			
			if("LRS".equalsIgnoreCase(custType))
				address3 = "INDIA";
			
			//sender details set 35 char
			/*if(senderName.length() > 35)
			{
				address1 = (senderName.substring(35,senderName.length()) + " " + address1);
				senderName = (senderName.substring(0,35));	
			}
				
			if(address1.length() > 35)
			{
				address2 = (address1.substring(35,address1.length()) + " " + address2);
				address1 = (address1.substring(0,35));
			}
			
			if(address2.length() > 35)
			{
				address3 = (address2.substring(35,address2.length()) + " " + address3);
				address2 = (address2.substring(0,35));
			}
			
			if(address3.length() > 35)
			{
				address4 = (address3.substring(35,address3.length()) + " " + address4);
				address3 = (address3.substring(0,35));
			}
			
			if(address4.length() > 35)
				address4 = (address4.substring(0,35));*/
			
			if(senderName.length() > 140)
			{
				//address1 = (senderName.substring(35,senderName.length()) + " " + address1);
				senderName = (senderName.substring(0,140));	
			}
		    
			//mt mx needs only 35 chars sender address
			/*if(address1.length() > 35)
				address1 = (address1.substring(0,35));
			
			if(address2.length() > 35)
				address2 = (address2.substring(0,35));*/
			
		    address1 = (address1 + " " + address2 + " " + address3).replaceAll("\\s+", " ").trim();
		    
		    Logger.log("address1 concat : "+address1, "AUBankIntegrationService.java", "singlepayout_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		    
		    //if(!"".equals(address1))
		    	//address1 = address1.replaceAll("[^a-zA-Z0-9]+", " ").replaceAll("\\s+", " ").trim();
				
		    Logger.log("address1 after regex replace : "+address1, "AUBankIntegrationService.java", "singlepayout_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		    
		    address2 = "";
		    address3 = "";
		    
			if(address1.length() > 35)
			{
				address2 = (address1.substring(35,address1.length())).trim();
				address1 = (address1.substring(0,35));
			}
			
			if(address2.length() > 35)
			{
				address3 = (address2.substring(35,address2.length())).trim();
				address2 = (address2.substring(0,35));
			}
			
			if(address3.length() > 35)
			{
				address3 = (address3.substring(0,35));
				
				if(!address3.endsWith("INDIA") && "LRS".equalsIgnoreCase(custType))
				{
					address3 = (address3.substring(0,29)) + " INDIA";
				}
			}
			
			Logger.log("address1 : "+address1+ "\n address2 : "+address2, "AUBankIntegrationService.java", "singlepayout_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			remitAPIReqDTO.setDbtrnm(senderName);
			remitAPIReqDTO.setDbtradrline1((address1).trim().toUpperCase()); //address1
			remitAPIReqDTO.setDbtradrline2((address2).trim().toUpperCase()); //address2
			remitAPIReqDTO.setDbtradrline3((address3).trim().toUpperCase()); //address3
			remitAPIReqDTO.setDbtradrline4((address4).trim().toUpperCase()); //address4
			
			//Bene details set 35 char
			/*if(beneName.length() > 35)
			{
				recvAddress = (beneName.substring(35,beneName.length()) + " " + recvAddress);
				beneName = (beneName.substring(0,35));	
			}
				
			recvAddress = recvAddress + " " + recvAddress2 + " " + recvAddress3 + " " + recvAddress4;
			
			if(recvAddress.length() > 35)
			{
				recvAddress2 = (recvAddress.substring(35,recvAddress.length()) + " " + recvAddress2);
				recvAddress = (recvAddress.substring(0,35));
			}
			
			if(recvAddress2.length() > 35)
			{
				recvAddress3 = (recvAddress2.substring(35,recvAddress2.length()) + " " + recvAddress3);
				recvAddress2 = (recvAddress2.substring(0,35));
			}
			
			if(recvAddress3.length() > 35)
			{
				recvAddress4 = (recvAddress3.substring(35,recvAddress3.length()) + " " + recvAddress4);
				recvAddress3 = (recvAddress3.substring(0,35));
			}
			
			if(recvAddress4.length() > 35)
				recvAddress4 = (recvAddress4.substring(0,35));*/
			
			if(beneName.length() > 140)
			{
				//recvAddress = (beneName.substring(35,beneName.length()) + " " + recvAddress);
				beneName = (beneName.substring(0,140));	
			}
			
			if(!"".equals(recvAddress))
				recvAddress = recvAddress.replaceAll("[^a-zA-Z0-9]+", " ").replaceAll("\\s+", " ").trim();
			
			if(!"".equals(recvAddress2))
				recvAddress2 = recvAddress2.replaceAll("[^a-zA-Z0-9]+", " ").replaceAll("\\s+", " ").trim();
			
			//mt mx needs only 35 chars receiver address
			if(recvAddress.length() > 35)
				recvAddress = (recvAddress.substring(0,35));
			
			if(recvAddress2.length() > 35)
				recvAddress2 = (recvAddress2.substring(0,35));
			
		   /* recvAddress = recvAddress.trim()+ " " + recvAddress2.trim() + " " + recvAddress3.trim() + " " + euroCountry.trim();
		    
		    recvAddress2 = "";
		    recvAddress3 = "";
		    
			if(recvAddress.length() > 35)
			{
				recvAddress2 = (recvAddress.substring(35,recvAddress.length()) + " " + recvAddress2).trim();;
				recvAddress = (recvAddress.substring(0,35));
			}
			
			if(recvAddress2.length() > 35)
			{
				recvAddress3 = (recvAddress2.substring(35,recvAddress2.length()) + " " + recvAddress3).trim();;
				recvAddress2 = (recvAddress2.substring(0,35));
			} */
			
			if(!recvAddress3.endsWith(" "+euroCountry))
				recvAddress3 = (recvAddress3 + " " + euroCountry).trim();
			
			if(recvAddress3.length() > 35)
			{
				recvAddress3 = (recvAddress3.substring(0,35));
				
				if(!recvAddress3.endsWith(euroCountry))
					recvAddress3 = (recvAddress3.substring(0,32)) + " " + euroCountry;
			}
			
			remitAPIReqDTO.setCdtrnm(beneName);	
			remitAPIReqDTO.setCdtradrline1((recvAddress).trim().toUpperCase());		//recvAddress2
			remitAPIReqDTO.setCdtradrline2((recvAddress2).trim().toUpperCase());	//recvAddress2
			remitAPIReqDTO.setCdtradrline3((recvAddress3).trim().toUpperCase());	//recvAddress3
			remitAPIReqDTO.setCdtradrline4((recvAddress4).trim().toUpperCase());	//recvAddress4
			
			String checkMtMx = (EnvProperties.getPropertyValue("ENABLE_MT_MX_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("ENABLE_MT_MX_"+remitAPIReqDTO.getGroupId())).trim();
			
			if("Y".equals(checkMtMx == null ? "" : checkMtMx))
			{				
				if(!"".equals((remitAPIReqDTO.getCdtradrline1() == null ? "" : remitAPIReqDTO.getCdtradrline1()).trim()) && !"".equals((remitAPIReqDTO.getDbtradrline1() == null ? "" : remitAPIReqDTO.getDbtradrline1()).trim()))
				{
					remitAPIReqDTO.setCdtrtwnnm("");
					//remitAPIReqDTO.setCdtrctry("");
					remitAPIReqDTO.setDbtrtwnnm("");
					remitAPIReqDTO.setDbtrctry("");
				}
				else if(!"".equals(remitAPIReqDTO.getCdtrtwnnm() == null ? "" : remitAPIReqDTO.getCdtrtwnnm()) && !"".equals(remitAPIReqDTO.getCdtrctry() == null ? "" : remitAPIReqDTO.getCdtrctry()) && !"".equals(remitAPIReqDTO.getDbtrtwnnm() == null ? "" : remitAPIReqDTO.getDbtrtwnnm()) && !"".equals(remitAPIReqDTO.getDbtrctry() == null ? "" : remitAPIReqDTO.getDbtrctry()))
				{
					remitAPIReqDTO.setCdtradrline1("");	//recvAddress2
					remitAPIReqDTO.setCdtradrline2("");	//recvAddress2
					remitAPIReqDTO.setCdtradrline3("");	//recvAddress3
					remitAPIReqDTO.setCdtradrline4("");	//recvAddress4	
					
					remitAPIReqDTO.setDbtradrline1("");	//sendAddress1			
					remitAPIReqDTO.setDbtradrline2("");	//sendAddress2			
					remitAPIReqDTO.setDbtradrline3("");	//sendAddress3			
					remitAPIReqDTO.setDbtradrline4("");	//sendAddress4			
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while decrypting data", "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(null != recvNickName && !"".equals(recvNickName))
		{
			ArrayList<String> userData = new ArrayList<String>();
			userData.add(remitAPIReqDTO.getGroupId());
			userData.add(remitAPIReqDTO.getUserId());
			userData.add(""); //loginid
			userData.add(recvNickName);
			userData.add(""); // search
			
			ArrayList<String[]> result = new ArrayList<String[]>();
			ReceiverController recvCntrl = new ReceiverController();
			try
			{
				result  = recvCntrl.getReceiverDetails(userData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getReceiverDetails method ", "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
	
			if(result != null && result.size() > 0)
			{	
				String [] temp	= (String [])result.get(0);				
				
				String cdtragtaccothridVal = temp[79] == null ? "" : temp[79];
				
				if(!"".equals((cdtragtaccothridVal)))
					cdtragtaccothridVal = cdtragtaccothridVal; //"/"+
				
				remitAPIReqDTO.setIntermidatotry(cdtragtaccothridVal);
				remitAPIReqDTO.setCdtragtaccothrid(cdtragtaccothridVal);
				
				remitAPIReqDTO.setIntrmyagt1bicfi(temp[75] == null ? "" : temp[75]);
				remitAPIReqDTO.setIntrmyagt1ctry(temp[78] == null ? "" : temp[78]);
				
				String recvCountry = temp[12] != null ? temp[12].trim() : "";
				
				
				if("GB".equalsIgnoreCase((temp[12] == null ? "" : temp[12]).trim()) && !"".equals((temp[25] == null ? "" : temp[25]).trim()))
				{
					cdtragtaccothridVal = (temp[25] == null ? "" : temp[25]).trim(); //sort code

					remitAPIReqDTO.setCdtragtclrsysidcd("GBDSC");
					remitAPIReqDTO.setCdtragtclrsysmmbid(cdtragtaccothridVal);
				}
				else if("GB".equalsIgnoreCase((temp[12] == null ? "" : temp[12]).trim()) && "".equals((temp[25] == null ? "" : temp[25]).trim()))
				{
					cdtragtaccothridVal = "";
					remitAPIReqDTO.setCdtragtclrsysidcd("");
					remitAPIReqDTO.setCdtragtclrsysmmbid("");
				}
				if(("US".equalsIgnoreCase(recvCountry) || "USA".equalsIgnoreCase(recvCountry))&& !"".equals(sortCodeMicr))
				{
				    remitAPIReqDTO.setCdtragtclrsysidcd("USABA");
					remitAPIReqDTO.setCdtragtclrsysmmbid(sortCodeMicr); // Sort Code
				}
				intrmyagt1adrline1 = (temp[77] == null ? "" : temp[77]).trim().toUpperCase();
				
				String Rmtinfustrd4 = "", Rmtinfustrd3 = "", Rmtinfustrd2 = "", Rmtinfustrd1 = ""; 
				
				if(null != studentName && !"".equals(studentName))
					studentName = "StdName " + studentName;
				
				if(null != studentId && !"".equals(studentId))
					studentId = "StdId " + studentId;
				
				if("CA".equalsIgnoreCase((temp[12] == null ? "" : temp[12]).trim()))
				{
					String transitNo = (temp[25] == null ? "" : temp[25]).trim();
					String transitNoInfo = "";
					
					if(transitNo.length() == 9)
					{
						String transNo = transitNo.substring(0, 5);
						String instCode = transitNo.substring(5,transitNo.length());
						
						remitAPIReqDTO.setCdtragtclrsysidcd("CACPA");
						remitAPIReqDTO.setCdtragtclrsysmmbid((instCode+transNo).trim());
					}
					else if(!"".equals(transitNo) && transitNo.length() < 9)
					{
						String transNo = transitNo.substring(0, 5);
						String instCode = transitNo.substring(5,transitNo.length());
						
						if(!"".equals(transNo == null ? "" : transNo))
							transNo = "TRASIT " + transNo;

						if(!"".equals(instCode == null ? "" : instCode))
							instCode = "INST " + instCode;
						
						transitNo = (transNo + " " + instCode).trim();
						
						transitNoInfo = (remarks.trim() + " " + studentId.trim() + " " + studentName.trim() + " " + transitNo.trim()).trim().replaceAll("\\s+", " ");
					}
					else
						transitNoInfo = "";
					
					Rmtinfustrd1 = transitNoInfo;
				}				
				else if("AE".equalsIgnoreCase((temp[12] == null ? "" : temp[12]).trim()))
				{		
					IntegrationsController intCntrl = new IntegrationsController();
					String aeCode = "";
					
					try
					{
						/*HashMap<String,String> propMap = intCntrl.getApiPropDetails(remitAPIReqDTO.getGroupId(),"SINGLEPAYOUT");
						
						if(null != propMap && propMap.size() > 0)
						{
							aeCode = propMap.get("Rmtinfustrd1") == null ? "" : propMap.get("Rmtinfustrd1");
						}*/
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in getReceiverDetails method ", "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
					}
					
					Rmtinfustrd1 = ((aeCode == null ? "" : aeCode).trim() + " " + remarks.trim() + " " + studentId.trim() + " " + studentName.trim()).trim().replaceAll("\\s+", " ");
				}
				else if("AU".equalsIgnoreCase((temp[12] == null ? "" : temp[12]).trim()))
				{	
					String bsbCode = (temp[25] == null ? "" : temp[25]).trim(); //micr
					String bsbCodeVal = (temp[25] == null ? "" : temp[25]).trim(); //micr
					
					if(null != bsbCode && !"".equals(bsbCode))
					{
						bsbCode = "AUBSB" + bsbCode;
					}
					
					if(!"AUD".equals(recvCurrency))
						Rmtinfustrd1 = (bsbCode.trim() + " " + remarks.trim() + " " + studentId.trim() + " " + studentName.trim()).trim().replaceAll("\\s+", " ");
					else
					{
						Rmtinfustrd1 = "";	
						remitAPIReqDTO.setCdtragtclrsysidcd("AUBSB");
						remitAPIReqDTO.setCdtragtclrsysmmbid(bsbCodeVal.trim());
					}
				}
				else
				{					
					Rmtinfustrd1 = (remarks.trim() + " " + studentId.trim() + " " + studentName.trim()).trim().replaceAll("\\s+", " ");
				}
					
				if(Rmtinfustrd1.length() > 35)
				{
					Rmtinfustrd2 = (Rmtinfustrd1.substring(35,Rmtinfustrd1.length()) + " " + Rmtinfustrd2);
					Rmtinfustrd1 = (Rmtinfustrd1.substring(0,35));
				}
									
				if(Rmtinfustrd2.length() > 35)
				{
					Rmtinfustrd3 = (Rmtinfustrd2.substring(35,Rmtinfustrd2.length()) + " " + Rmtinfustrd3);
					Rmtinfustrd2 = (Rmtinfustrd2.substring(0, 35));
				}
				
				if(Rmtinfustrd3.length() > 35)
				{
					Rmtinfustrd4 = (Rmtinfustrd3.substring(35,Rmtinfustrd3.length()) + " " + Rmtinfustrd4);
					Rmtinfustrd3 = (Rmtinfustrd3.substring(0, 35));
				}
				
				remitAPIReqDTO.setRmtinfustrd1(Rmtinfustrd1);
				remitAPIReqDTO.setRmtinfustrd2(Rmtinfustrd2);
				remitAPIReqDTO.setRmtinfustrd3(Rmtinfustrd3);
				remitAPIReqDTO.setRmtinfustrd4(Rmtinfustrd4);
			}
			
			if(intrmyagt1adrline1.length() > 35)
			{
				intrmyagt1adrline2 = (intrmyagt1adrline1.substring(35,intrmyagt1adrline1.length()) + " " + intrmyagt1adrline2);
				intrmyagt1adrline1 = (intrmyagt1adrline1.substring(0,35));
			}
			
			if(intrmyagt1adrline2.length() > 35)
			{
				intrmyagt1adrline3 = (intrmyagt1adrline2.substring(35,intrmyagt1adrline2.length()) + " " + intrmyagt1adrline3);
				intrmyagt1adrline2 = (intrmyagt1adrline2.substring(0,35));
			}
			
			if(intrmyagt1adrline3.length() > 35)
			{
				intrmyagt1adrline4 = (intrmyagt1adrline3.substring(35,intrmyagt1adrline3.length()) + " " + intrmyagt1adrline4);
				intrmyagt1adrline3 = (intrmyagt1adrline3.substring(0,35));
			}
			
			if(intrmyagt1adrline4.length() > 35)
				intrmyagt1adrline4 = (intrmyagt1adrline4.substring(0,35));
			
			remitAPIReqDTO.setIntrmyagt1adrline1(intrmyagt1adrline1);
			remitAPIReqDTO.setIntrmyagt1adrline2(intrmyagt1adrline2);
			remitAPIReqDTO.setIntrmyagt1adrline3(intrmyagt1adrline3);
			remitAPIReqDTO.setIntrmyagt1adrline4(intrmyagt1adrline4);
		}
		
		//get financial LRS utilzation amount
		String txnDateRange = "", txnDateFrom = "", txnDateTo = "";		
		BigDecimal totalFinancialAmountUS = new BigDecimal(0.00);
		BigDecimal txnLimitAmountTotal = new BigDecimal(0.00);
		
		try
		{
			txnDateRange = RGUtil.getFinancialYear();
			
			if(!"".equals(txnDateRange) && txnDateRange.indexOf("~") > -1)
			{	
				txnDateFrom = txnDateRange.split("~")[0];
				txnDateTo	= txnDateRange.split("~")[1];
			}
							
		    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
		    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
		    
		    if(!"".equals(txnDateFrom))
		    	txnDateFrom = (sdf2.format(sdf.parse(txnDateFrom)));
		    
		    if(!"".equals(txnDateTo))
		    	txnDateTo = (sdf2.format(sdf.parse(txnDateTo)));
							
			Logger.log(" getLoginId : " + remitAPIReqDTO.getUserId() + "\n txnDateRange : " + txnDateRange + " :: txnDateFrom :: " + txnDateFrom + " :: txnDateTo :: " + txnDateTo, "AUBankIntegrationService.java", "singlepayout_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getFinancialYear method : " + t, "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		String userid = remitAPIReqDTO.getUserId();
		
		String checkDplicatePan = (EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+remitAPIReqDTO.getGroupId())).trim();
		
		if("Y".equalsIgnoreCase(checkDplicatePan))
		{
			//get duplicate pan user
			RGUserController rguser = new RGUserController();
			ArrayList userList = new ArrayList();
			
			try
			{
				userList = rguser.getDuplicatePan(remitAPIReqDTO.getGroupId(),remitAPIReqDTO.getUserId());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getDuplicatePan method : " + t,  "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			if(null != userList && userList.size() > 0)
			{
				userid = "";
				
				for (int i = 0; i < userList.size(); i++)
				{
					String [] temp = (String [])userList.get(i);
					
					userid += (temp[0] == null ? "" : temp[0])+",".trim();
				}
			}
			
			if(null != userid && !"".equals(userid))
			{
				userid = userid.replaceAll(",", "','");
				
				if(userid.endsWith(",'"))
					userid = userid.substring(0, userid.length()-2);
					
				userid = "'"+userid;
				
				if(!userid.endsWith("'"))
					userid = userid+"'";
			}
		}
		
		ArrayList txnLimit = new ArrayList();
		ArrayList txnLimitResultDaily = new ArrayList();
		
		txnLimit.add(remitAPIReqDTO.getGroupId());
		txnLimit.add(userid);
		txnLimit.add(txnDateFrom);
		txnLimit.add(txnDateTo);

		GroupCurrencyRateController grcCntrl = new GroupCurrencyRateController();
		com.api.remitGuru.webapi.service.Transactions txnServ = new com.api.remitGuru.webapi.service.Transactions();
		
		try
		{
			txnLimitResultDaily = grcCntrl.getTransactionStatusLimitDaily(txnLimit);
			
			if(txnLimitResultDaily != null && txnLimitResultDaily.size() > 0)
			{
				totalFinancialAmountUS = new BigDecimal(""+(((String [])txnLimitResultDaily.get(0))[0]));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while txnLimitResultDaily ", "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		remitAPIReqDTO.setLRSUtilizedAmt(""+totalFinancialAmountUS);
		
		GroupController grpCntrl 	= new GroupController();
		ArrayList groupServiceData = new ArrayList<>();
		
		try
		{
			groupServiceData = grpCntrl.getGroupServiceList(remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in calling method getGroupServiceList ", "AUBankIntegrationService.java","singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		int sendAmtDecimals = 0, roundingOption = 0; 
		String NEFTAccNo="",dbtracctiban="";
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] temp = (String[])groupServiceData.get(0);
			
			sendAmtDecimals	= Integer.parseInt(temp[29] == null ? "0" : temp[29]);
			roundingOption  = Integer.parseInt(temp[8] == null ? "0" : temp[8]);
			NEFTAccNo		     = (temp[46] == null ? "" : temp[46]);

		}
		
		if(null != remitAPIReqDTO.getLRSUtilizedAmt() && !"".equals(remitAPIReqDTO.getLRSUtilizedAmt()))
		{
			String LRSUtilizedAmt = ""+new BigDecimal(""+(remitAPIReqDTO.getLRSUtilizedAmt())).setScale(sendAmtDecimals,roundingOption);
			remitAPIReqDTO.setLRSUtilizedAmt(""+LRSUtilizedAmt);
		}
		
		if(null != remitAPIReqDTO.getXchgrate() && !"".equals(remitAPIReqDTO.getXchgrate()))
		{
			String xchgrate = ""+new BigDecimal(""+(remitAPIReqDTO.getXchgrate())).setScale(sendAmtDecimals,roundingOption);
			remitAPIReqDTO.setXchgrate(""+xchgrate);
		}
		
		if (remitAPIReqDTO.getProcessingPartner().contains("_NTB"))
		{
			if("NEFT".equalsIgnoreCase(remitAPIReqDTO.getPaymentMode()))
			{
				 remitAPIReqDTO.setDbtracctiban((NEFTAccNo).trim()); //accountNo
				 
	 		}else
			{
	 		  dbtracctiban = EnvProperties.getPropertyValue("razorpayAcccNoAU") == null ? "" : EnvProperties.getPropertyValue("razorpayAcccNoAU");
			  remitAPIReqDTO.setDbtracctiban((dbtracctiban).trim());  
			}
		}
		
		
		//check mandatory request values
		String ORMMandateValueList = (EnvProperties.getPropertyValue("ORM_MANDATE_VALUE_LIST_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("ORM_MANDATE_VALUE_LIST_"+remitAPIReqDTO.getGroupId())).trim();

		if("".equals(remitAPIReqDTO.getCredttm() == null ? "" : remitAPIReqDTO.getCredttm()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CREDTTM,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CREDTTM Value cannot be blank.");			
			return remitAPIResDTO;
		}	
		
		if("".equals(remitAPIReqDTO.getCustomerNo() == null ? "" : remitAPIReqDTO.getCustomerNo()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CUSTOMERNO,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CUSTOMERNO Value cannot be blank.");
			return remitAPIResDTO;
		}	
		
		if("".equals(remitAPIReqDTO.getRecvr() == null ? "" : remitAPIReqDTO.getRecvr()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",RECVR,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("RECVR Value cannot be blank.");
			return remitAPIResDTO;
		}	
		
		if("".equals(remitAPIReqDTO.getInstrid() == null ? "" : remitAPIReqDTO.getInstrid()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",INSTRID,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("INSTRID Value cannot be blank.");
			return remitAPIResDTO;
		}	
		
		if("".equals(remitAPIReqDTO.getCdtraccothrid() == null ? "" : remitAPIReqDTO.getCdtraccothrid()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRACCOTHRID,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRACCOTHRID Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getCdtraccccy() == null ? "" : remitAPIReqDTO.getCdtraccccy()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRACCCCY,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRACCCCY Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getInstdamt() == null ? "" : remitAPIReqDTO.getInstdamt()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",INSTDAMT,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("INSTDAMT Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getInstdamtccy() == null ? "" : remitAPIReqDTO.getInstdamtccy()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",INSTDAMTCCY,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("INSTDAMTCCY Value cannot be blank.");
			return remitAPIResDTO;
		}
	
		if("".equals(remitAPIReqDTO.getCdtrnm() == null ? "" : remitAPIReqDTO.getCdtrnm()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRNM,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRNM Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getCdtradrline1() == null ? "" : remitAPIReqDTO.getCdtradrline1()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRADRLINE1,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRADRLINE1 Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getReqdexctndt() == null ? "" : remitAPIReqDTO.getReqdexctndt()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",REQDEXCTNDT,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("REQDEXCTNDT Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtraccccy() == null ? "" : remitAPIReqDTO.getDbtraccccy()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRACCCCY,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRACCCCY Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtraccnm() == null ? "" : remitAPIReqDTO.getDbtraccnm()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRACCNM,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRACCNM Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getChrgbr() == null ? "" : remitAPIReqDTO.getChrgbr()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CHRGBR,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CHRGBR Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtracctiban() == null ? "" : remitAPIReqDTO.getDbtracctiban()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRACCTIBAN,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRACCTIBAN Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtrnm() == null ? "" : remitAPIReqDTO.getDbtrnm()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRNM,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRNM Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtradrline1() == null ? "" : remitAPIReqDTO.getDbtradrline1()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRADRLINE1,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRADRLINE1 Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtradrline2() == null ? "" : remitAPIReqDTO.getDbtradrline2()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRADRLINE2,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRADRLINE2 Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getActivationDate() == null ? "" : remitAPIReqDTO.getActivationDate()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",ACTIVATIONDATE,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("ACTIVATIONDATE Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getPurpcd() == null ? "" : remitAPIReqDTO.getPurpcd()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",PURPCD,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("PURPCD Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getLrsTaxRule() == null ? "" : remitAPIReqDTO.getLrsTaxRule()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",LRSTAXRULE,") > -1 && "LRS".equalsIgnoreCase(custType))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("LRSTAXRULE Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getLrsApplication() == null ? "" : remitAPIReqDTO.getLrsApplication()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",LRSAPPLICATION,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("LRSAPPLICATION Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getRemitterPAN() == null ? "" : remitAPIReqDTO.getRemitterPAN()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",REMITTERPAN,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("REMITTERPAN Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getLRSUtilizedAmt() == null ? "" : remitAPIReqDTO.getLRSUtilizedAmt()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",LRSUTILIZEDAMT,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("LRSUTILIZEDAMT Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getCdtragtbicfi() == null ? "" : remitAPIReqDTO.getCdtragtbicfi()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRAGTBICFI,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRAGTBICFI Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getFieldValueUltimateService() == null ? "" : remitAPIReqDTO.getFieldValueUltimateService()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",COUNTRYPROVIDINGULTIMATESERVICE,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("COUNTRYPROVIDINGULTIMATESERVICE Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getAdditionalField1() == null ? "" : remitAPIReqDTO.getAdditionalField1()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CUSTOMERTYPE,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CUSTOMERTYPE Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		AUBankIntegrationRequestDTO aubankAPIReqDTO = new AUBankIntegrationRequestDTO();
		
		aubankAPIReqDTO.setGroupId(remitAPIReqDTO.getGroupId());
		aubankAPIReqDTO.setUserId(remitAPIReqDTO.getUserId());
		aubankAPIReqDTO.setRgtn(remitAPIReqDTO.getRgtn());
		aubankAPIReqDTO.setTxnRefNo(remitAPIReqDTO.getTxnRefNo());
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(aubankAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.singlepayout(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling singlepayout ", "AUBankIntegrationService.java","singlepayout_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		String statusCode = "", subStatus = "";
		
		if(null != resultMap && resultMap.size() > 0)
		{
			ArrayList<Map<String,String>> customerList = new ArrayList<>();

			try
			{
				String MSGSTATUS = (String) resultMap.get("MSGSTATUS") == null ? "" : (String) resultMap.get("MSGSTATUS");
								
				Map<String, String> custDataMap = new HashMap<String, String>();
				
				custDataMap.put("txnrefno", (String) resultMap.get("txnrefno") == null ? "" : (String) resultMap.get("txnrefno"));
				custDataMap.put("endtoendid", (String) resultMap.get("endtoendid") == null ? "" : (String) resultMap.get("endtoendid"));
				custDataMap.put("sourceCode", (String) resultMap.get("sourceCode") == null ? "" : (String) resultMap.get("sourceCode"));
				custDataMap.put("instrid", (String) resultMap.get("instrid") == null ? "" : (String) resultMap.get("instrid"));
				custDataMap.put("TXNID", (String) resultMap.get("TXNID") == null ? "" : (String) resultMap.get("TXNID"));
				
				customerList.add(custDataMap);
				
				if(!"".equals((String) resultMap.get("resp") == null ? "" : (String) resultMap.get("resp")))
				{
					String resp = (String) resultMap.get("resp");
					
					if(!"".equals(resp) && resp.startsWith("["))
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(resp);
																					
						for (int i=0; i<arrJson.length(); i++)
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
							
							custDataMap = new HashMap<String, String>();
							
							custDataMap.put("respCode", (String.valueOf(jsonProductObject.get("respCode")) == null ? "" : String.valueOf(jsonProductObject.get("respCode")).trim()));
							custDataMap.put("respDesc", (String.valueOf(jsonProductObject.get("respDesc")) == null ? "" : String.valueOf(jsonProductObject.get("respDesc")).trim()));
							
							if("PM-SAVE-002".equalsIgnoreCase( (String.valueOf(jsonProductObject.get("respCode")) == null ? "" : String.valueOf(jsonProductObject.get("respCode")).trim())))
							{
								statusCode = "190";
								subStatus = "19001";
							}
							else
							{
								statusCode = "192";
								subStatus = "19201";
							}
							
							customerList.add(custDataMap);
						}
					}				
				}
				
				if(!"".equals(MSGSTATUS == null ? "" : MSGSTATUS) && "FAILURE".equalsIgnoreCase(MSGSTATUS.trim()))
				{
					statusCode = "301";
					subStatus = "30104";
					
					if (remitAPIReqDTO.getProcessingPartner().contains("_NTB") && "NEFT".equalsIgnoreCase(remitAPIReqDTO.getPaymentMode()))
					{
						statusCode = "307";
						subStatus = "30701";
					}
				}
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in parsing response data ", "AUBankIntegrationService.java","singlepayout_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(!"".equals(subStatus) && !"".equals(statusCode))
			{
				if("192".equals(statusCode) && "19201".equals(subStatus))
				{
					String obpmRefund = EnvProperties.getPropertyValue("OBPM_FAILED_REFUND_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("OBPM_FAILED_REFUND_"+remitAPIReqDTO.getGroupId()); 
					
					if("Y".equalsIgnoreCase(obpmRefund) && "RazorPay".equalsIgnoreCase(payModeType))
					{
						RazorpayIntegrationRequestDTO remitAPIDTO = new RazorpayIntegrationRequestDTO();
						
						if(!"".equals(razorpayPaymentId == null ? "" : razorpayPaymentId))
						{
							remitAPIDTO.setGroupId(remitAPIReqDTO.getGroupId());
							remitAPIDTO.setUserId(remitAPIReqDTO.getUserId());
							remitAPIDTO.setRgtn(remitAPIReqDTO.getRgtn());
							remitAPIDTO.setCid(razorpayPaymentId);
							remitAPIDTO.setAmount(sendAmount);
							
							RemitAPIResponseDTO remitResDto = razorPayRefund(remitAPIDTO);
							
							if(null != remitResDto.getToken() && !"".equals(remitResDto.getToken() == null ? "" : remitResDto.getToken()))
							{
								String refundStatus = (remitResDto.getToken() == null ? "" : remitResDto.getToken()).trim();
								
								if(refundStatus.indexOf("~") > -1)
								{
									statusCode = refundStatus.split("~",-1)[0];
									subStatus  = refundStatus.split("~",-1)[1];
								}
							}
						}
					}
				}
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setResponseData(customerList);
				remitAPIResDTO.setMessage(statusCode);
				remitAPIResDTO.setStatusFlag(subStatus);
				
				WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
				ArrayList updTxnData = new ArrayList();
				
				updTxnData.add(remitAPIReqDTO.getGroupId());//0 groupId
				updTxnData.add(statusCode);//1 Status
				updTxnData.add(subStatus);//2 SubStatus
				updTxnData.add(remitAPIReqDTO.getRgtn());//3 rgtn
				updTxnData.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());//4 userId
				
				if("107".equals(statusCode) || "190".equals(statusCode) || "301".equals(statusCode))
				{
					try
					{
						int updateResult1 = intgCntrl.closeDocumentUploadRequest(updTxnData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling closeDocumentUploadRequest : " + updTxnData, "AUBankIntegration.java", "singlepayout_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				try
				{
					//int updateResult = intgCntrl.updateTransactionStatus(updTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransactionStatus tfData : ", "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			else
			{				
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong. Please try after sometime." : resultMap.get("message"));
				remitAPIResDTO.setResponseData(customerList);
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO checkLrsLimit(RemitAPIRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("agencyId", "label.common.agencyId", remitAPIReqDTO.getAgencyId());
		siteValidation.checkSpaceValueEntered("agencyId", "label.common.agencyId", remitAPIReqDTO.getAgencyId());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		String txnDateRange = "", txnDateFrom = "", txnDateTo = "";		
		BigDecimal totalFinancialAmountUS = new BigDecimal(0.0);
		
		try
		{
			txnDateRange = RGUtil.getFinancialYear();
			
			if(!"".equals(txnDateRange) && txnDateRange.indexOf("~") > -1)
			{	
				txnDateFrom = txnDateRange.split("~")[0];
				txnDateTo	= txnDateRange.split("~")[1];
			}
							
		    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
		    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
		    
		    if(!"".equals(txnDateFrom))
		    	txnDateFrom = (sdf2.format(sdf.parse(txnDateFrom)));
		    
		    if(!"".equals(txnDateTo))
		    	txnDateTo = (sdf2.format(sdf.parse(txnDateTo)));
							
			Logger.log(" getLoginId : " + remitAPIReqDTO.getUserId() + "\n txnDateRange : " + txnDateRange + " :: txnDateFrom :: " + txnDateFrom + " :: txnDateTo :: " + txnDateTo, "AUBankIntegrationService.java", "checkLrsLimit_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getFinancialYear method : " + t, "AUBankIntegrationService.java", "checkLrsLimit_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		remitAPIResDTO.setStatus("S");

		String userid = remitAPIReqDTO.getUserId();
		
		String checkDplicatePan = (EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+remitAPIReqDTO.getGroupId())).trim();
		
		if("Y".equalsIgnoreCase(checkDplicatePan))
		{
			RGUserController rguser = new RGUserController();
			ArrayList userList = new ArrayList();
			
			try
			{
				userList = rguser.getDuplicatePan(remitAPIReqDTO.getGroupId(),remitAPIReqDTO.getUserId());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getDuplicatePan method : " + t, "AUBankIntegrationService.java", "checkLrsLimit_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			if(null != userList && userList.size() > 0)
			{
				userid = "";
				
				for (int i = 0; i < userList.size(); i++)
				{
					String [] temp = (String [])userList.get(i);
					
					userid += (temp[0] == null ? "" : temp[0])+",".trim();
				}
			}
			
			if(null != userid && !"".equals(userid))
			{
				userid = userid.replaceAll(",", "','");
				
				if(userid.endsWith(",'"))
					userid = userid.substring(0, userid.length()-2);
					
				userid = "'"+userid;
				
				if(!userid.endsWith("'"))
					userid = userid+"'";
			}
		}
		
		ArrayList txnLimit = new ArrayList();
		
		txnLimit.add(remitAPIReqDTO.getGroupId());
		txnLimit.add(userid);
		txnLimit.add(txnDateFrom);
		txnLimit.add(txnDateTo);
		
		ArrayList txnLimitResultDaily = new ArrayList();
		GroupCurrencyRateController grcCntrl = new GroupCurrencyRateController();
		
		try
		{
			txnLimitResultDaily = grcCntrl.getTransactionStatusLimitDaily(txnLimit);
			
			if(txnLimitResultDaily != null && txnLimitResultDaily.size() > 0)
			{
				totalFinancialAmountUS = new BigDecimal(""+((String [])txnLimitResultDaily.get(0))[0]);
								
				Logger.log(remitAPIReqDTO.getUserId() + " totalFinancialAmountUS : " + totalFinancialAmountUS, "AUBankIntegrationService.java", "checkLrsLimit_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
				
			}
			
			String LRS_FINANCIAL_LIMIT = EnvProperties.getPropertyValue("LRS_FINANCIAL_LIMIT_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("LRS_FINANCIAL_LIMIT_"+remitAPIReqDTO.getGroupId());
			
			String CUST_TYPE_FINANCIAL_LIMIT = (EnvProperties.getPropertyValue("CUST_TYPE_FINANCIAL_LIMIT_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("CUST_TYPE_FINANCIAL_LIMIT_"+remitAPIReqDTO.getGroupId())).trim();
			
			if(!"".equals(remitAPIReqDTO.getAgencyId() == null ? "" : remitAPIReqDTO.getAgencyId()) && !"".equals(CUST_TYPE_FINANCIAL_LIMIT == null ? "" : CUST_TYPE_FINANCIAL_LIMIT) && CUST_TYPE_FINANCIAL_LIMIT.indexOf(","+remitAPIReqDTO.getAgencyId()+",") > -1)
				LRS_FINANCIAL_LIMIT = EnvProperties.getPropertyValue("NR_FINANCIAL_LIMIT_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("NR_FINANCIAL_LIMIT_"+remitAPIReqDTO.getGroupId());
			
			Logger.log(remitAPIReqDTO.getUserId() + " LRS_FINANCIAL_LIMIT : " + LRS_FINANCIAL_LIMIT, "AUBankIntegrationService.java", "checkLrsLimit_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			if(null != LRS_FINANCIAL_LIMIT && !"".equals(LRS_FINANCIAL_LIMIT) && totalFinancialAmountUS.compareTo(new BigDecimal(""+(LRS_FINANCIAL_LIMIT))) > 0)
			{
				DecimalFormat myFormatter = new DecimalFormat("#,###");
								
				GroupController grpCntrl 	= new GroupController();
				ArrayList groupServiceData = new ArrayList<>();
				
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(remitAPIReqDTO.getGroupId());
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in calling method getGroupServiceList ", "AUBankIntegrationService.java","checkLrsLimit_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
				
				int sendAmtDecimals = 0, roundingOption = 0; 
				
				if(groupServiceData != null && groupServiceData.size() > 0)
				{
					String[] temp = (String[])groupServiceData.get(0);
					
					sendAmtDecimals	= Integer.parseInt(temp[29] == null ? "0" : temp[29]);
					roundingOption  = Integer.parseInt(temp[8] == null ? "0" : temp[8]);
				}
				
				String LRS_FINANCIAL_LIMIT_FR = ""+new BigDecimal(""+(LRS_FINANCIAL_LIMIT)).setScale(sendAmtDecimals,roundingOption);
				
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("4707");
				remitAPIResDTO.setErrorMessage(java.text.MessageFormat.format(EnvProperties.getMessage("message.user.lrsYrExceedLimit_"+remitAPIReqDTO.getGroupId(),language), LRS_FINANCIAL_LIMIT_FR));
				return remitAPIResDTO;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while txnLimitResultDaily ", "AUBankIntegrationService.java", "checkLrsLimit_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		return remitAPIResDTO;
	}
	
	public TransactionDebitAdviceResDTO getTransactionDebitAdviceDtls(TransactionRefNoRequestDTO txnRefNoReqDto) throws Throwable 
	{
		TransactionDebitAdviceResDTO txnDataAPIRespDTO = new TransactionDebitAdviceResDTO();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		RGUserController usrCntrl = new RGUserController();
		PromoCodeController promoCntrl = new PromoCodeController();
		ReceiverController recvCntrl = new ReceiverController();
		IntegrationsController intgCntrl = new IntegrationsController();
		ArrayList<String[]> rgtnData = new ArrayList<String[]>();
		ArrayList<String[]> txnDtlData = new ArrayList<String[]>();	
		
		ArrayList txnOBPMDtls = new ArrayList();	
		
		txnDataAPIRespDTO.setRequestId(txnRefNoReqDto.getRequestId());
		txnDataAPIRespDTO.setResponseType(txnRefNoReqDto.getRequestType());
		txnDataAPIRespDTO.setGroupId(txnRefNoReqDto.getGroupId());
		txnDataAPIRespDTO.setResponseId(txnRefNoReqDto.getRemitRequestId());
		
		String loginId = "";
		String rgtn = txnRefNoReqDto.getRgtn() == null ? "" : txnRefNoReqDto.getRgtn();
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(txnRefNoReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(txnRefNoReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(txnRefNoReqDto.getGroupId());
		siteValidationRespDTO.setResponseId(txnRefNoReqDto.getRemitRequestId());		

		siteValidation.checkMandatoryTxtbox("txnRefNo", "txnRefNo", txnRefNoReqDto.getTxnRefNo());
		//siteValidation.validateRGTN("rgtn","label.common.admin.rgtn",txnRefNoReqDto.getRgtn());
		siteValidation.checkTxnRefNo("txnRefNo", "txnRefNo", txnRefNoReqDto.getTxnRefNo());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(txnRefNoReqDto.getGroupId()); 
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Receiver.java", "SiteValidation", null, Logger.WARNING,txnRefNoReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+txnRefNoReqDto.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		//SiteValidation
		
		try
		{
			loginId = usrCntrl.getLoginId(txnRefNoReqDto.getGroupId(), txnRefNoReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getLoginId()  ", "AUBankIntegrationService.java","getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
		}
		
		if(rgtn.equals("") && (txnRefNoReqDto.getTxnRefNo() != null && !txnRefNoReqDto.getTxnRefNo().equals("")))
		{
			ArrayList rgtnDtl = new ArrayList();
			rgtnDtl.add(txnRefNoReqDto.getGroupId());
			rgtnDtl.add(txnRefNoReqDto.getUserId());
			rgtnDtl.add(txnRefNoReqDto.getTxnRefNo());	
			
			try
			{
				rgtnData = txnQueryCntrl.getRGTNfromUserId(rgtnDtl);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: TRANSACTIONLIST Could Not Get Records By getRGTN() for rgtn : " + txnRefNoReqDto.getTxnRefNo(), "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
			}

			if(rgtnData != null && rgtnData.size() > 0)
			{
				String [] temp	= (String []) rgtnData.get(0);
				rgtn = temp[0];
			}
			else 
			{
				txnDataAPIRespDTO.setErrorCode("4003");
				txnDataAPIRespDTO.setErrorMessage("Transaction reference number not found");
				txnDataAPIRespDTO.setStatus("F");
				return txnDataAPIRespDTO;
			}
		}
		
		try
		{
			txnDtlData  = txnQueryCntrl.getTransactionDebitAdviceDtls(txnRefNoReqDto.getGroupId(), txnRefNoReqDto.getUserId(), rgtn);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for rgtn : " + txnRefNoReqDto.getRgtn(), "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
		}
		
		String processingPartner="";
		
		if(txnDtlData != null && txnDtlData.size() > 0)
		{
			String [] temp1	= (String []) txnDtlData.get(0);
			processingPartner = temp1[133];
		}
		
		String tfPin = "",mgTxnRefNum="",terrapayTxnRefNum="";
		
		if("BT".equals(txnRefNoReqDto.getGroupId()) || "BPI".equals(txnRefNoReqDto.getGroupId()) || "SDD".equals(txnRefNoReqDto.getGroupId()) || "MBME".equals(txnRefNoReqDto.getGroupId()) || "MCPP".equals(txnRefNoReqDto.getGroupId()) || "MAPP".equals(txnRefNoReqDto.getGroupId()))
		{
			if ("MONEYGRAM".equalsIgnoreCase(processingPartner))	
			{
				//com.api.remitGuru.web.controller.TransactionQueriesController txnQueryCntrl = new com.api.remitGuru.web.controller.TransactionQueriesController();
				ArrayList mgSesIdData = new ArrayList ();
				
				try
				{
					mgSesIdData  = txnQueryCntrl.getMgSessionIdFromRGTN(txnRefNoReqDto.getGroupId(),rgtn);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not  get mgTxnNo() for refno : " + rgtn, "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
				}

				if(mgSesIdData != null && mgSesIdData.size() > 0)
				{
					String [] temptp	= (String []) mgSesIdData.get(0);
					mgTxnRefNum = temptp[6] == null ? "" : temptp[6];
				}
			}
			else if ("TERRAPAY".equalsIgnoreCase(processingPartner))
			{
				ArrayList tpData = new ArrayList ();
				try
				{
					tpData  = txnQueryCntrl.getTpQuoteIdFromRGTN(txnRefNoReqDto.getGroupId(),rgtn);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not Get terrapayTxnRefNum By getTpQuoteIdFromRGTN() for refno : " + rgtn, "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
				}
				Logger.log("terrapayTxnRefNum From RGTN:"+rgtn+"--"+terrapayTxnRefNum , "AUBankIntegrationService.java", "tpTransactions", null, Logger.INFO,txnRefNoReqDto.getGroupId());

				if(tpData != null && tpData.size() > 0)
				{
					String [] temptp	= (String []) tpData.get(0);
					terrapayTxnRefNum = temptp[1] == null ? "" : temptp[1];
				}
			}
			else 
			{
				TransFastIntegrationsController tfICntrl = new TransFastIntegrationsController();
				
				ArrayList tfData = new ArrayList<>();	
				
				ArrayList txnData = new ArrayList<>();
				
				txnData.add(txnRefNoReqDto.getGroupId());
				txnData.add(rgtn);
				
				try
				{
					tfData  = tfICntrl.getTransfastTransactionDetails(txnData);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not Get Records By getTransfastTransactionDetails() for rgtn : " + txnRefNoReqDto.getRgtn(), "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
				}
				
				if(null != tfData && tfData.size() > 0)
				{
					String [] temp	= (String []) tfData.get(0);
					tfPin = temp[6] == null ? "" : temp[6];
				}
			} 
		}
		
		ArrayList<String[]> senderDtls = new ArrayList<String[]>();
		
		String senderName = "", recptSenderDob="", senderAddress1 = "" ,senderAddress2 = "" ,senderCity = "" ,senderState = "" ,senderZipCode = "", senderMobileNo = "";
		try
		{
			senderDtls  = usrCntrl.getSenderDetails(txnRefNoReqDto.getGroupId(), loginId, txnRefNoReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getSenderDetails()  ", "AUBankIntegrationService.java","getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
		}
		
		if(senderDtls != null && senderDtls.size() > 0)
		{	
			String [] temp	= (String [])senderDtls.get(0);	
			
			if(txnRefNoReqDto.getGroupId().equals("ALN") && !temp[2].equals("") && !temp[2].equalsIgnoreCase("null"))
			{
				senderName  	= temp[0] + " " + temp[1] +" "+temp[2];
			}
			else
			{
				senderName  	= temp[0] +" "+temp[2];
			}
			
			senderAddress1  = temp[8] == null ? "" : temp[8];
			senderAddress2  = temp[20] == null ? "" : temp[20];
			senderCity 	    = temp[101] == null ? "" : temp[101]; //9
			senderState 	= temp[100] == null ? "" : temp[100]; //10
			senderZipCode   = temp[11] == null ? "" : temp[11];
			senderMobileNo  = temp[7] == null ? "" : temp[7];
			recptSenderDob	= temp[4] == null ? "" : temp[4];
		}
		
		String senderCountryName = "" , senderCitizenshipDesc = "" , senderSalutation = "" , senderFirstName = "" , senderLastName = "" , senderCif = "", senderEmailId = "";
		String senderProfessionDesc = "", senderProfession = "", senderIndustry = "", senderIndustryDesc = "", senderTitle = "", senderTitleDesc = "";
		try
		{
			senderDtls  = usrCntrl.getSenderDetailsPartner(txnRefNoReqDto.getGroupId(), loginId, txnRefNoReqDto.getUserId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getSenderDetails()  ", "AUBankIntegrationService.java","getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
		}
		
		if(senderDtls != null && senderDtls.size() > 0)
		{	
			String [] temp	= (String [])senderDtls.get(0);	
			
			if(txnRefNoReqDto.getGroupId().equals("ALN") && !temp[2].equals("") && !temp[2].equalsIgnoreCase("null"))
			{
				senderName  	= temp[0] + " " + temp[1] +" "+temp[2];
			}
			else
			{
				senderName  	= temp[0] +" "+temp[2];
			}
			
			if("ALN".equals(txnRefNoReqDto.getGroupId()))
			{
				senderCountryName  = temp[13] == null ? "" : temp[13];
				senderCitizenshipDesc  = temp[49] == null ? "" : temp[49];
				senderSalutation 	    = temp[33] == null ? "" : temp[33];
				senderFirstName 	= temp[0] == null ? "" : temp[0];
				senderLastName   = temp[2] == null ? "" : temp[2];
				senderCif  = temp[75] == null ? "" : temp[75];
				senderEmailId  = temp[5] == null ? "" : temp[5];
				senderProfessionDesc  = temp[47] == null ? "" : temp[47];
				senderProfession  = temp[24] == null ? "" : temp[24];
				senderIndustry  = temp[14] == null ? "" : temp[14];
				senderIndustryDesc  = temp[44] == null ? "" : temp[44];
				senderTitle  = temp[38] == null ? "" : temp[38];
				senderTitleDesc  = temp[37] == null ? "" : temp[37];
			}
		}
		
		ArrayList promoResult =new ArrayList();
		String promoValue = "0.0" ,promoCode ="", isCategoryPromo = "N", promoType = "", promoValueCurrency = "";
	
		String recvBankPromo = EnvProperties.getPropertyValue("SAME_BANK_PROMO") == null ? "" : EnvProperties.getPropertyValue("SAME_BANK_PROMO");
		
		String sendAmtBenefit = "",recvAmtBenefit = "",feeBenefit = "";
		
		if(null != txnDtlData && txnDtlData.size() > 0)
		{	
			try
			{
				promoResult = promoCntrl.getPromoDtlsFromRGTN(rgtn,txnRefNoReqDto.getGroupId(),recvBankPromo);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getPromoDtlsFromRGTN() for rgtn : " + txnRefNoReqDto.getRgtn(), "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
			}
	
			if(promoResult != null && promoResult.size() > 0)
			{
				String [] temp1	= (String [])promoResult.get(0);	
				
				promoValue = temp1[0] == null ? "0.0" : temp1[0];
				promoCode  = temp1[3] == null ? "" : temp1[3];
				isCategoryPromo = temp1[4] == null ? "" : temp1[4];
				promoType  = temp1[5] == null ? "" : temp1[5];
			}
		}
		
		RGUtil rgutil = new RGUtil();
		if(txnDtlData != null && txnDtlData.size() > 0)
		{
			RGUtil.decryptRowData(txnDtlData, 11 ,12, 13, 14, 15, 18, 45);
			String [] temp	= (String [])txnDtlData.get(0);	
			
			GroupController grpCntrl 	= new GroupController();
			ArrayList groupServiceData = new ArrayList<>();
			try
			{
				groupServiceData = grpCntrl.getGroupServiceList(txnRefNoReqDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getGroupServiceList()  ", "Trransactions.java","getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
			}
			
			int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0,ferExpiryDays = 0,exchangeRateRoundingOption=0;
			String liveRate = "N"; 
			
			if(groupServiceData != null && groupServiceData.size() > 0)
			{
				String[] servTemp = (String[])groupServiceData.get(0);
				
				exchnageRateDecimals = Integer.parseInt(servTemp[26] == null ? "2" : servTemp[26]);
				destAmtDecimals		 = Integer.parseInt(servTemp[27] == null ? "0" : servTemp[27]);
				sendAmtRoundingOption= Integer.parseInt(servTemp[28] == null ? "0" : servTemp[28]);
				sendAmtDecimals		 = Integer.parseInt(servTemp[29] == null ? "0" : servTemp[29]);
				roundingOption  	 = Integer.parseInt(servTemp[8] == null ? "0" : servTemp[8]);
				liveRate			 = servTemp[17] == null ? "N" : servTemp[17];
				ferExpiryDays  		 = Integer.parseInt(servTemp[6] == null ? "0" : servTemp[6]);
				exchangeRateRoundingOption = Integer.parseInt(servTemp[38] == null ? "0" : servTemp[38]);
			}
			
			//DecimalFormat dfExRate = new DecimalFormat("0.00");
			//dfExRate.setRoundingMode(RoundingMode.DOWN);
			
			BigDecimal txnFee = new BigDecimal(temp[80] == null ? "0.0" : temp[80]).setScale(sendAmtDecimals, exchangeRateRoundingOption);

			BigDecimal convRateAppl = new BigDecimal(temp[71] == null ? "0.0" : temp[71]).setScale(exchnageRateDecimals, exchangeRateRoundingOption);

			BigDecimal sendAmount = new BigDecimal(temp[7] == null ? "0.0" : temp[7]).setScale(sendAmtDecimals, sendAmtRoundingOption);
			
			BigDecimal parsePromoValue = new BigDecimal(promoValue).setScale(exchnageRateDecimals, exchangeRateRoundingOption);
			
			Logger.log("SendAMount  : " +sendAmount +" AmountPayable : "+temp[7], "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", null, Logger.INFO,txnRefNoReqDto.getGroupId());
			
			txnDataAPIRespDTO.setAmountPayable(""+sendAmount);  
			
			if("ALN".equals(txnRefNoReqDto.getGroupId())) {
				txnDataAPIRespDTO.setRecvBranchAgencyName(temp[160] == null ? "" : temp[160]);
				txnDataAPIRespDTO.setRecvAgencyAddress1(temp[161] == null ? "" : temp[161]);
				txnDataAPIRespDTO.setRecvAgencyCountry(temp[162] == null ? "" : temp[162]);
				txnDataAPIRespDTO.setRecvAgencyMobile(temp[163] == null ? "" : temp[163]);
				txnDataAPIRespDTO.setRecvAgencyUniqueIdentifierType(temp[164] == null ? "" : temp[164]);
				txnDataAPIRespDTO.setRecvAgencyUniqueIdentifierValue(temp[165] == null ? "" : temp[165]);
				txnDataAPIRespDTO.setRecvAgencyEmailId(temp[166] == null ? "" : temp[166]);
			}
			
			if("T".equals(temp[72]))
				sendAmount = sendAmount.subtract(txnFee).setScale(sendAmtDecimals, sendAmtRoundingOption);
			
			txnDataAPIRespDTO.setTxnRefNumber(temp[35] == null ? "" : temp[35]);
			
			if(("BT".equals(txnRefNoReqDto.getGroupId()) || "BPI".equals(txnRefNoReqDto.getGroupId()) || "SDD".equals(txnRefNoReqDto.getGroupId()) || "MBME".equals(txnRefNoReqDto.getGroupId()) || "MCPP".equals(txnRefNoReqDto.getGroupId())  || "MAPP".equals(txnRefNoReqDto.getGroupId())))
			{
				if ("MONEYGRAM".equalsIgnoreCase(processingPartner))
				{
					if(null != mgTxnRefNum && !"".equals(mgTxnRefNum))
					{
						txnDataAPIRespDTO.setRgtn(mgTxnRefNum);
					}
					else
					{
						txnDataAPIRespDTO.setRgtn(temp[35]);
					}
				}
				else if ("TERRAPAY".equalsIgnoreCase(processingPartner))
				{
					if(null != terrapayTxnRefNum && !"".equals(terrapayTxnRefNum))
					{
						txnDataAPIRespDTO.setRgtn(terrapayTxnRefNum);
					}
					else
					{
						txnDataAPIRespDTO.setRgtn(temp[35]);
					}
				}
				else 
				{
					if(null != tfPin && !"".equals(tfPin))
					{
						txnDataAPIRespDTO.setRgtn(tfPin);
					}
					else
					{
						txnDataAPIRespDTO.setRgtn(temp[35]);
					}
				}
			}
			else
			{
				txnDataAPIRespDTO.setRgtn(temp[0] == null ? "" : temp[0]);
			}
			
			txnDataAPIRespDTO.setSendModeCode(temp[8] == null ? "" : temp[8]);
			txnDataAPIRespDTO.setProgramCode(temp[26] == null ? "" : temp[26]);
			txnDataAPIRespDTO.setProgramName(temp[9] == null ? "" : temp[9]);
			txnDataAPIRespDTO.setPaymodeType(temp[66] == null ? "" : temp[66]);
			txnDataAPIRespDTO.setSendCountry((temp[5] == null ? "" : temp[5]) + "-" + (temp[6] == null ? "" : temp[6]));
			txnDataAPIRespDTO.setSendAmount(""+sendAmount);
			//txnDataAPIRespDTO.setSendAmount(temp[7] == null ? "" : temp[7]);
			txnDataAPIRespDTO.setSendAmountText(rgutil.convertRupeesToWords(((int)Math.round(Double.parseDouble(temp[7] == null ? "0" : temp[7])))).trim());

			BigDecimal exRateWithoutPromo = new BigDecimal(temp[41] == null ? "0.0" : temp[41]).setScale(exchnageRateDecimals, exchangeRateRoundingOption);
			BigDecimal exRate = new BigDecimal(temp[79] == null ? "0.0" : temp[79]).setScale(exchnageRateDecimals, exchangeRateRoundingOption);
			
			txnDataAPIRespDTO.setExRateWithoutPromo(""+exRateWithoutPromo);
			//txnDataAPIRespDTO.setExRate(""+dfExRate.format(Double.parseDouble(""+convRateAppl)));
			txnDataAPIRespDTO.setExRate(""+exRate);
			txnDataAPIRespDTO.setPromoBenefit(""+parsePromoValue);
			
			sendAmtBenefit =  temp[103] == null ? "0.0" : temp[103];
			recvAmtBenefit =   temp[104] == null ? "0.0" : temp[104];
			feeBenefit =   temp[105] == null ? "0.0" : temp[105];
			
			if(!"0".equals(sendAmtBenefit))
			{
				txnDataAPIRespDTO.setPromoBenefit(""+sendAmtBenefit);
				promoValueCurrency = temp[6];
				txnDataAPIRespDTO.setPromoValueCurrency(promoValueCurrency);
			}
			
			if(!"0".equals(recvAmtBenefit))
			{
				txnDataAPIRespDTO.setPromoBenefit(""+recvAmtBenefit);
				promoValueCurrency = temp[25];
				txnDataAPIRespDTO.setPromoValueCurrency(promoValueCurrency);
			}
			
			if(!"0".equals(feeBenefit))
			{
				txnDataAPIRespDTO.setPromoBenefit(""+feeBenefit);
				promoValueCurrency = temp[6];
				txnDataAPIRespDTO.setPromoValueCurrency(promoValueCurrency);
			}

			txnDataAPIRespDTO.setRecvCountry((temp[24] == null ? "" : temp[24]) +"-" + (temp[25] == null ? "" : temp[25]));
			txnDataAPIRespDTO.setRecvAmount(temp[23] == null ? "" : temp[23]);
			txnDataAPIRespDTO.setReceiveAmountText(rgutil.convertRupeesToWords(((int)Math.round(Double.parseDouble(temp[23] == null ? "0" : temp[23])))).trim());
			txnDataAPIRespDTO.setReceiverNickName(temp[10] == null ? "" : temp[10]);
			
			if( "ALN".equals(txnRefNoReqDto.getGroupId()))								
			{
				txnDataAPIRespDTO.setRecvNationality(temp[151] == null ? "" : temp[151]);
				txnDataAPIRespDTO.setRecvRelationship(temp[152] == null ? "" : temp[152]);	
				txnDataAPIRespDTO.setSourceOfFund(temp[78] == null ? "" : temp[78]);
				txnDataAPIRespDTO.setRecvIFSCCode(temp[73] == null ? "" : temp[73]);
				txnDataAPIRespDTO.setSendAgencyName(temp[154] == null ? "" : temp[154]);
				txnDataAPIRespDTO.setSendBranchName(temp[155] == null ? "" : temp[155]);
				txnDataAPIRespDTO.setSendTellerName(temp[156] == null ? "" : temp[156]);
				txnDataAPIRespDTO.setConvSendAmount(temp[87] == null ? "" : temp[87]);
				txnDataAPIRespDTO.setSenderDob(recptSenderDob);
			}
			
			if(null == temp[12] || "".equals(temp[12]))
			{
				txnDataAPIRespDTO.setReceiverName(temp[11]+ " " +temp[13]);
			}
			else
			{
				txnDataAPIRespDTO.setReceiverName(temp[11]+ " " + temp[12] + " " + temp[13]);
			}
			
			txnDataAPIRespDTO.setRecvBankName(temp[20] == null ? "" : temp[20]);
			txnDataAPIRespDTO.setRecvAccNumber(temp[18] == null ? "" : temp[18]);
			
			if(null == temp[14] || "NA".equals(temp[14]) || "".equals(temp[14]))
			{
				temp[14] = "";
			}
			
			txnDataAPIRespDTO.setRecvAddress(temp[14] == null ? "" : temp[14]);
			
			txnDataAPIRespDTO.setRecvMobileNo(temp[15] == null ? "" : temp[15]);
			txnDataAPIRespDTO.setRecvBankBranchName(temp[21] == null ? "" : temp[21]);
			txnDataAPIRespDTO.setRecvModeCodeDesc(temp[17] == null ? "" : temp[17]);
			txnDataAPIRespDTO.setRecvModeCode(temp[16] == null ? "" : temp[16]);
			
			ArrayList<String> userData = new ArrayList<String>();
			ArrayList<String[]> result = new ArrayList<String[]>();
			ArrayList<String[]> RecvBranchResult = new ArrayList<String[]>();
			
			String mobileWalletName = "",receiverType="";
			
			userData.add(txnRefNoReqDto.getGroupId());
			userData.add(txnRefNoReqDto.getUserId());
			userData.add(""); //loginid
			userData.add(temp[10] == null ? "" : temp[10]);
			userData.add(""); // search
			
			try
			{
				result  = recvCntrl.getReceiverDetails(userData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getReceiverDetails()  ", "API_Receiver.java","ReceiverEP", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
			}

			if(result != null && result.size() > 0)
			{	
				String [] temp1	= (String [])result.get(0);
				
				mobileWalletName = temp1[33]== null ? "" : temp1[33];
				receiverType = temp1[38]== null ? "" : temp1[38];
			}
			
			txnDataAPIRespDTO.setMobileWalletName(mobileWalletName);
			txnDataAPIRespDTO.setReceiverType(receiverType);
			if( "ALN".equals(txnRefNoReqDto.getGroupId()) &&  !"".equals(temp[149]) && temp[149] != null)								
			{
				 String recvBranchName="",recvBranchAdd="",recvBranchCity="",recvBranchMob="",recvBranchEmail="",recvBranchAgencyName="",recvBranchZip="",recvBranchCountry="";
				 String recvBranchId = temp[149];
				 String recvGroupId =txnRefNoReqDto.getGroupId();
				try
				{
					RecvBranchResult  = recvCntrl.getReceiverBranchDetails(recvGroupId,recvBranchId);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getReceiverBranchDetails()  ", "API_Receiver.java","ReceiverEP", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
				}
				
				if(RecvBranchResult != null && RecvBranchResult.size() > 0)
				{	
					String [] temp12	= (String [])RecvBranchResult.get(0);
					
					recvBranchName 		= temp12[7]== null ? "" : temp12[7];
					recvBranchAdd 		= temp12[13]== null ? "" : temp12[13];
					recvBranchCity 		= temp12[14]== null ? "" : temp12[14];
 					recvBranchMob 		= temp12[2]== null ? "" : temp12[2];
					recvBranchEmail		 = temp12[1]== null ? "" : temp12[1];
					recvBranchAgencyName = temp12[18]== null ? "" : temp12[18];
					recvBranchZip 		= temp12[15]== null ? "" : temp12[15];
					recvBranchCountry	 = temp12[17]== null ? "" : temp12[17]; 
				}
				
				txnDataAPIRespDTO.setRecvBranchName(recvBranchName);
				txnDataAPIRespDTO.setRecvBranchAdd(recvBranchAdd);
				txnDataAPIRespDTO.setRecvBranchCity(recvBranchCity);
				txnDataAPIRespDTO.setRecvBranchMob(recvBranchMob);
				txnDataAPIRespDTO.setRecvBranchEmail(recvBranchEmail);
				//txnDataAPIRespDTO.setRecvBranchAgencyName(recvBranchAgencyName);
				txnDataAPIRespDTO.setRecvBranchZip(recvBranchZip);
				txnDataAPIRespDTO.setRecvBranchCountry(recvBranchCountry);				
			}	
			
			txnDataAPIRespDTO.setBookingDate(temp[4] == null ? "" : temp[4]);
		
			String bookingDatetz = temp[84] == null ? "" : temp[84];
			
			String UKTimeZone = "GMT";
			
			if("IUK".equals(txnRefNoReqDto.getGroupId()))
				UKTimeZone = rgutil.getUKTimeZone(temp[101] == null ? "" : temp[101],temp[102] == null ? "" : temp[102],  "yyyy-MM-dd HH:mm:ss.SSS",txnRefNoReqDto.getGroupId());
			
			if("IUK".equals(txnRefNoReqDto.getGroupId()))
				txnDataAPIRespDTO.setBookingDateTZ(RGUtil.getStringFomattedDate("dd/MM/yyyy, HH:mm '" + UKTimeZone + "'", bookingDatetz,"yyyy-MM-dd hh:mm:sss"));
			else 
				txnDataAPIRespDTO.setBookingDateTZ(RGUtil.getStringFomattedDate("yyyy-MM-dd hh:mm a", bookingDatetz,"yyyy-MM-dd hh:mm:sss"));
			
			String bookingDateTwoHours = "";
			
			if("HDFC".equals(txnRefNoReqDto.getGroupId()))
				bookingDateTwoHours = RGUtil.addExtraHours(temp[100] == null ? "" : temp[100], "yyyy-MM-dd hh:mm:ss", ferExpiryDays);
			else
				bookingDateTwoHours = RGUtil.addExtraHours(temp[100] == null ? "" : temp[100], "yyyy-MM-dd hh:mm:ss a", ferExpiryDays);
			
			Logger.log("ferExpiryDays :"+ferExpiryDays +" bookingDateTwoHours :"+bookingDateTwoHours+" temp[100]  :"+temp[100] , "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", null, Logger.INFO,txnRefNoReqDto.getGroupId());
			
			txnDataAPIRespDTO.setPaymentCutOffTimeTZ(RGUtil.getStringFomattedDate( "HH:mm '" + UKTimeZone + "' dd MMM, yyyy", bookingDateTwoHours,"yyyy-MM-dd hh:mm:ss a"));
			txnDataAPIRespDTO.setPayDate(temp[42] == null ? "" : temp[42]);
			txnDataAPIRespDTO.setRecvBranchCode(temp[142] == null ? "" : temp[142]);
			
			try {
				txnDataAPIRespDTO.setLuluTransactionId(temp[182] == null ? "" : temp[182]);
				txnDataAPIRespDTO.setLuluCustomerNumber(temp[183] == null ? "" : temp[183]);			
				txnDataAPIRespDTO.setSenderNationality(temp[184] == null ? "" : temp[184]);
				Logger.log("luluTransactionId :" +txnDataAPIRespDTO.getLuluTransactionId()+":"+temp[182] +": luluCustomerNumber :" +txnDataAPIRespDTO.getLuluCustomerNumber()+":"+temp[183]
						+": RecvBranchCode :" +txnDataAPIRespDTO.getRecvBranchCode()+":"+temp[142]+": SenderNationality :" +txnDataAPIRespDTO.getSenderNationality()+":"+temp[184], "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", null, Logger.INFO,txnRefNoReqDto.getGroupId());
				
				
			} catch (Exception e) {
				Logger.log("Error in getTransactionReceiptDetails  : " + e, "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", e,
						Logger.CRITICAL, txnRefNoReqDto.getGroupId());
				 
			}
			
			
			
			if(null != temp[42])
			{
				String timeZoneFrom = "India Standard Time";
				String timeZone_tz = "India Standard Time";
				String payDate_tz = "";
				if("ICA".equals(txnRefNoReqDto.getGroupId()))
				{
					try
					{
						ArrayList countryInfo = new ArrayList();
						CountryController countryCntrl = new CountryController();
						
						try
						{
							countryInfo = countryCntrl.getCountryDetails(temp[5] == null ? "" : temp[5],txnRefNoReqDto.getGroupId());
						}
						catch(Throwable t)
						{
							Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
						}
						
						if(countryInfo != null && countryInfo.size() > 0)
						{
							String [] temp1	= (String [])countryInfo.get(0);			 
							timeZone_tz		= (temp1[9] == null) ? "India Standard Time" : temp1[9];
							String timeZone_tz_temp = timeZone_tz;
							
							/*CurrentThreadRequest.set(attributes -> { 
								attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
							});
							*/
							//Logger.log("Debug timeZone_tz : " + timeZone_tz + " expDelDateReqDto.getSendCountryCode()  : " + expDelDateReqDto.getSendCountryCode(), "API_Transactions.jsp", "getTransactionDebitAdviceDtls_service", null , Logger.INFO,  expDelDateReqDto.getGroupId());
						}
					
					}
					catch (Throwable t)
					{
						Logger.log("Error in calculating timezone strBookingDate", "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
					}
				}

				Logger.log("timeZone_tz : " + timeZone_tz + ":CurrentThreadRequest :  : " +CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ), "API_Transactions.jsp", "Timezone", null , Logger.INFO,  txnRefNoReqDto.getGroupId());
			
				
				try 
				{
					if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
						timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
					
					payDate_tz = rgutil.getTimeZoneWiseTime(timeZoneFrom, timeZone_tz, temp[42], txnRefNoReqDto.getGroupId());
					
					if(!"203".equals(temp[1]) && ("IUK".equals(txnRefNoReqDto.getGroupId()) || "ICA".equals(txnRefNoReqDto.getGroupId())))
						txnDataAPIRespDTO.setPayDateTZ("");
					else
					{
						if("IUK".equals(txnRefNoReqDto.getGroupId()))
							txnDataAPIRespDTO.setPayDateTZ(RGUtil.getStringFomattedDate("dd/MM/yyyy, HH:mm '" + UKTimeZone + "'", payDate_tz == null ? "" : payDate_tz,"yyyy-MM-dd hh:mm:sss"));
						else
							txnDataAPIRespDTO.setPayDateTZ(RGUtil.getStringFomattedDate("yyyy-MM-dd hh:mm a", payDate_tz,"yyyy-MM-dd hh:mm:sss"));
					}
					
				}
				catch (Throwable t)
				{
					Logger.log("Error in calculating timezone strBookingDate", "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL, txnRefNoReqDto.getGroupId());
				}
			}
			
			if("CIP".equals(temp[8]))
			{
				txnDataAPIRespDTO.setValidityDate(RGUtil.addExtraDays(temp[4], "yyyy-MM-dd", 2));
			}

			txnDataAPIRespDTO.setTransactionStatusCode(temp[1] == null ? "" : temp[1]);
			txnDataAPIRespDTO.setTransactionStatus(temp[3] == null ? "" : temp[3]);
			txnDataAPIRespDTO.setTransactionSubStatus(temp[22] == null ? "" : temp[22]);

			txnDataAPIRespDTO.setSenderBankName(temp[44] == null ? "" : temp[44]);
			txnDataAPIRespDTO.setRoutingNumber("");
			txnDataAPIRespDTO.setSenderAccountNo(temp[45] == null ? "" : temp[45]);
			
			txnDataAPIRespDTO.setShowCancelButton("");

			txnDataAPIRespDTO.setPointEarnValue(temp[58] == null ? "" : temp[58]);	
			txnDataAPIRespDTO.setPointsEarn("");

			txnDataAPIRespDTO.setPurpose(temp[43] == null ? "" : temp[43]);
			txnDataAPIRespDTO.setPurposeDesc(temp[55] == null ? "" : temp[55]);

			txnDataAPIRespDTO.setRecordToken("");
			
			txnDataAPIRespDTO.setCustomerName(senderName);		
			txnDataAPIRespDTO.setCustomerAddress1(senderAddress1);		
			txnDataAPIRespDTO.setCustomerAddress2(senderAddress2);		
			txnDataAPIRespDTO.setCustomerState(senderState);		
			txnDataAPIRespDTO.setCustomerCity(senderCity);		
			txnDataAPIRespDTO.setCustomerZipCode(senderZipCode);		
			txnDataAPIRespDTO.setCustomerMobileNo(senderMobileNo);	
			txnDataAPIRespDTO.setSenderDocType(temp[141] == null ? "" : temp[141]);
			txnDataAPIRespDTO.setSenderDocNumber(temp[142] == null ? "" : temp[142]);
			txnDataAPIRespDTO.setSenderDocIssueDate(temp[143] == null ? "" : temp[143]);
			txnDataAPIRespDTO.setSenderDocExpDate(temp[144] == null ? "" : temp[144]);
			txnDataAPIRespDTO.setSenderDocOrigin(temp[145] == null ? "" : temp[145]);
			
			txnDataAPIRespDTO.setRecvAddress2("");		
			txnDataAPIRespDTO.setRecvState(temp[68] == null ? "" : temp[68]);		
			txnDataAPIRespDTO.setRecvCity(temp[69] == null ? "" : temp[69]);		
			txnDataAPIRespDTO.setRecvZipCode(temp[70] == null ? "" : temp[70]);		
			txnDataAPIRespDTO.setTransaferFee(""+Double.parseDouble("" + txnFee));
						
			txnDataAPIRespDTO.setSenderCountryName(senderCountryName);
			txnDataAPIRespDTO.setSenderCitizenshipDesc(senderCitizenshipDesc);
			txnDataAPIRespDTO.setSenderSalutation(senderSalutation);
			txnDataAPIRespDTO.setSenderFirstName(senderFirstName);
			txnDataAPIRespDTO.setSenderLastName(senderLastName);
			txnDataAPIRespDTO.setSenderCif(senderCif);
			txnDataAPIRespDTO.setSenderEmailId(senderEmailId);
			txnDataAPIRespDTO.setSenderProfessionDesc(senderProfessionDesc);
			txnDataAPIRespDTO.setSenderProfession(senderProfession);
			txnDataAPIRespDTO.setSenderIndustry(senderIndustry);
			txnDataAPIRespDTO.setSenderIndustryDesc(senderIndustryDesc);
			txnDataAPIRespDTO.setSenderTitle(senderTitle);
			txnDataAPIRespDTO.setSenderTitleDesc(senderTitleDesc);
			
			
			BigDecimal feeTax =  new BigDecimal("0.000");
			BigDecimal fee =  new BigDecimal("0.000");
			
			fee = new BigDecimal(temp[38] == null ? "0.00" : temp[38]).setScale(sendAmtDecimals, roundingOption);
			
			if(null != temp[97] && !"".equals(temp[97]))
			{
				feeTax = new BigDecimal(temp[97]).setScale(sendAmtDecimals, roundingOption);
				fee = txnFee.subtract(feeTax).setScale(sendAmtDecimals, roundingOption);
			}
			
			txnDataAPIRespDTO.setFee(""+fee);	
			txnDataAPIRespDTO.setTotalFee(""+ txnFee);	
			txnDataAPIRespDTO.setFeeTax(""+feeTax);
			
			DecimalFormat df2 = new DecimalFormat("0");
			txnDataAPIRespDTO.setFeeTaxPercentage(""+df2.format(Double.parseDouble(temp[98] == null ? "0.00" : temp[98])));

			txnDataAPIRespDTO.setConvertedAmount(temp[23] == null ? "" : temp[23]);		
			txnDataAPIRespDTO.setGst(temp[32] == null ? "" : temp[32]);	
			txnDataAPIRespDTO.setProgramName(temp[9] == null ? "" : temp[9]);
			txnDataAPIRespDTO.setIsCategoryPromo(isCategoryPromo);
			txnDataAPIRespDTO.setPromoCode(promoCode);
			
			txnDataAPIRespDTO.setBankCode(temp[94] == null ? "" : temp[94]);
			txnDataAPIRespDTO.setBackendChargesCalculated(temp[146] == null ? "" : temp[146]);
			txnDataAPIRespDTO.setBackendChargesOn(temp[150] == null ? "" : temp[150]);
			txnDataAPIRespDTO.setEnteredAmount(temp[86] == null ? "" : temp[86]);
			
			String payModeType = temp[66] == null ? "" : temp[66];
			
			if("GlobalPay".equalsIgnoreCase(payModeType))
			{
				//to-do need to add all other statuses which mark txn  as closed
				
				ArrayList<String> txnData = new ArrayList<String>();
				ArrayList<String[]> gpResult = new ArrayList<String[]>();
				
				String txnErrMsg = "";
				
				txnData.add(txnRefNoReqDto.getGroupId());
				txnData.add(txnRefNoReqDto.getUserId());
				txnData.add(rgtn); //loginid
				
				try
				{
					gpResult  = intgCntrl.getGlobalPayDetail(txnData);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getGlobalPayDetail()  ", "API_Receiver.java","ReceiverEP", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
				}

				if(gpResult != null && gpResult.size() > 0)
				{	
					String [] temp1	= (String [])gpResult.get(0);
					
					txnErrMsg = temp1[0]== null ? "" : temp1[0];
				}
				
				txnDataAPIRespDTO.setTransferMessage(txnErrMsg);
				
				if("301".equals(temp[1]) || "302".equals(temp[1]) || "303".equals(temp[1]) || "304".equals(temp[1]) || "305".equals(temp[1]) || "307".equals(temp[1]))
				{
					//txnDataAPIRespDTO.setTransferMessage("Transfer Unsuccessful");
					txnDataAPIRespDTO.setExpDeliveryDate("");
					txnDataAPIRespDTO.setExpDeliveryDateTZ("");
				}
				else
				{
					//txnDataAPIRespDTO.setTransferMessage("Transfer Successful");
					txnDataAPIRespDTO.setExpDeliveryDate(temp[52] == null ? "" : temp[52]);
					
					String expDeliveryDateTZ = temp[85] == null ? "" : temp[85];
					
					if("IUK".equals(txnRefNoReqDto.getGroupId()))
						txnDataAPIRespDTO.setExpDeliveryDateTZ(RGUtil.getStringFomattedDate("dd/MM/yyyy, HH:mm '" + UKTimeZone + "'", expDeliveryDateTZ,"yyyy-MM-dd hh:mm:sss"));
					else 
						txnDataAPIRespDTO.setExpDeliveryDateTZ(RGUtil.getStringFomattedDate("yyyy-MM-dd hh:mm a", temp[85] == null ? "" : temp[85],"yyyy-MM-dd hh:mm:sss"));
						//txnDataAPIRespDTO.setExpDeliveryDateTZ(temp[85] == null ? "" : temp[85]);
				}
			}
			else
			{
				String txnRefNo = temp[35] == null ? "" : temp[35];
				String date = RGUtil.getStringFomattedDate( "HH:mm '" + UKTimeZone + "' dd MMM, yyyy", bookingDateTwoHours,"yyyy-MM-dd hh:mm:ss a");
				Map<String, String> map = new HashMap<String, String>();
				map.put("context", txnRefNo);
				map.put("ferExpiryDays", ""+date);
				 
				txnDataAPIRespDTO.setTransferMessage(EnvProperties.getErrorMessage("constraint.bankTxn.Success_"+txnRefNoReqDto.getGroupId(),map,language));
				
				if(!(",208,204,210,301,302,303,304,305,307,").contains(","+temp[1]+","))
				{
					txnDataAPIRespDTO.setExpDeliveryDate(temp[52] == null ? "" : temp[52]);
					//txnDataAPIRespDTO.setExpDeliveryDateTZ(temp[85] == null ? "" : temp[85]);
					
					String expDeliveryDateTZ = temp[85] == null ? "" : temp[85];
					
					if("IUK".equals(txnRefNoReqDto.getGroupId()))
						txnDataAPIRespDTO.setExpDeliveryDateTZ(RGUtil.getStringFomattedDate("dd/MM/yyyy, HH:mm '" + UKTimeZone + "'", expDeliveryDateTZ,"yyyy-MM-dd hh:mm:sss"));
					else 
						txnDataAPIRespDTO.setExpDeliveryDateTZ(RGUtil.getStringFomattedDate("yyyy-MM-dd hh:mm a", expDeliveryDateTZ,"yyyy-MM-dd hh:mm:sss"));
				}
				
				if(!(null != txnDataAPIRespDTO.getExpDeliveryDate() &&  !"".equals(txnDataAPIRespDTO.getExpDeliveryDate())))								
					txnDataAPIRespDTO.setExpDeliveryDate(temp[52] == null ? "" : temp[52]);
				
				if(!(null != txnDataAPIRespDTO.getExpDeliveryDateTZ() &&  !"".equals(txnDataAPIRespDTO.getExpDeliveryDateTZ())))
					txnDataAPIRespDTO.setExpDeliveryDateTZ(temp[85] == null ? "" : temp[85]);
				
			}
			
			txnDataAPIRespDTO.setPayModeTypeFee1(temp[117] == null ? "0" : temp[117]);
			txnDataAPIRespDTO.setPayModeTypeFee2(temp[119] == null ? "0" : temp[119]);
			txnDataAPIRespDTO.setPayModeTypeFee3(temp[121] == null ? "0" : temp[121]);
			txnDataAPIRespDTO.setPayModeTypeFee4(temp[123] == null ? "0" : temp[123]);
			txnDataAPIRespDTO.setPayModeTypeFee5(temp[125] == null ? "0" : temp[125]);
			
			if("ALN".equals(txnRefNoReqDto.getGroupId()))
			{
				//txnDataAPIRespDTO.setPayModeType1(temp[106] == null ? "" : temp[106]);
				txnDataAPIRespDTO.setPayModeTypeCharges1(temp[107] == null ? "" : temp[107]);
				txnDataAPIRespDTO.setPayModeType2(temp[108] == null ? "" : temp[108]);
				txnDataAPIRespDTO.setPayModeTypeCharges2(temp[109] == null ? "" : temp[109]);
				txnDataAPIRespDTO.setPayModeType3(temp[110] == null ? "" : temp[110]);
				txnDataAPIRespDTO.setPayModeTypeCharges3(temp[111] == null ? "" : temp[111]);
				txnDataAPIRespDTO.setPayModeType4(temp[112] == null ? "" : temp[112]);
				txnDataAPIRespDTO.setPayModeTypeCharges4(temp[113] == null ? "" : temp[113]);
				txnDataAPIRespDTO.setPayModeType5(temp[114] == null ? "" : temp[114]);
				txnDataAPIRespDTO.setPayModeTypeCharges5(temp[115] == null ? "" : temp[115]);
				txnDataAPIRespDTO.setPayModeTypeAmount1(temp[116] == null ? "" : temp[116]);
				//txnDataAPIRespDTO.setPayModeTypeFee1(temp[117] == null ? "" : temp[117]);
				txnDataAPIRespDTO.setPayModeTypeAmount2(temp[118] == null ? "" : temp[118]);
				//txnDataAPIRespDTO.setPayModeTypeFee2(temp[119] == null ? "" : temp[119]);
				txnDataAPIRespDTO.setPayModeTypeAmount3(temp[120] == null ? "" : temp[120]);
				//txnDataAPIRespDTO.setPayModeTypeFee3(temp[121] == null ? "" : temp[121]);
				txnDataAPIRespDTO.setPayModeTypeAmount4(temp[122] == null ? "" : temp[122]);
				//txnDataAPIRespDTO.setPayModeTypeFee4(temp[123] == null ? "" : temp[123]);
				txnDataAPIRespDTO.setPayModeTypeAmount5(temp[124] == null ? "" : temp[124]);
				//txnDataAPIRespDTO.setPayModeTypeFee5(temp[125] == null ? "" : temp[125]);
			}
			
			txnDataAPIRespDTO.setViaFolio(temp[139] == null ? "0" : temp[139]);
			txnDataAPIRespDTO.setRefCode(temp[140] == null ? "" : temp[140]);
			txnDataAPIRespDTO.setPersonalMessage(temp[51] == null ? "" : temp[51]);
			
			txnDataAPIRespDTO.setObpmReferenceNoCHR(temp[190] == null ? "" : temp[190]);
			txnDataAPIRespDTO.setObpmBranchCHR(temp[191] == null ? "" : temp[191]);
			txnDataAPIRespDTO.setObpmSourceCodeCHR(temp[192] == null ? "" : temp[192]);
			txnDataAPIRespDTO.setObpmHostCodeCHR(temp[193] == null ? "" : temp[193]);
			txnDataAPIRespDTO.setObpmUserIdCHR(temp[194] == null ? "" : temp[194]);
			txnDataAPIRespDTO.setObpmMakerDtTmCHR(temp[195] == null ? "" : temp[195]);
			txnDataAPIRespDTO.setObpmAuthIdCHR(temp[196] == null ? "" : temp[196]);			
			txnDataAPIRespDTO.setObpmSourceReferenceCHR(temp[197] == null ? "" : temp[197]);
			txnDataAPIRespDTO.setObpmUserReferenceCHR(temp[198] == null ? "" : temp[198]);
			txnDataAPIRespDTO.setObpmNetworkCodeCHR(temp[199] == null ? "" : temp[199]);
			txnDataAPIRespDTO.setObpmPaymentTypeCHR(temp[200] == null ? "" : temp[200]);
			txnDataAPIRespDTO.setObpmPaymentTxnTypeCHR(temp[201] == null ? "" : temp[201]);
			txnDataAPIRespDTO.setObpmTransferTypeCHR(temp[202] == null ? "" : temp[202]);
			txnDataAPIRespDTO.setObpmChannelCHR(temp[203] == null ? "" : temp[203]);
			txnDataAPIRespDTO.setObpmCustomerCHR(temp[204] == null ? "" : temp[204]);
			txnDataAPIRespDTO.setObpmQueueCodeCHR(temp[205] == null ? "" : temp[205]);
			txnDataAPIRespDTO.setObpmStatusCHR(temp[206] == null ? "" : temp[206]);
			txnDataAPIRespDTO.setObpmEndToEndIdCI(temp[207] == null ? "" : temp[207]);
			txnDataAPIRespDTO.setObpmInstructionDtCI(temp[208] == null ? "" : temp[208]);
			txnDataAPIRespDTO.setObpmCrValDtCI(temp[209] == null ? "" : temp[209]);
			txnDataAPIRespDTO.setObpmDrValDtCI(temp[210] == null ? "" : temp[210]);
			txnDataAPIRespDTO.setObpmActvnDtCI(temp[211] == null ? "" : temp[211]);
			txnDataAPIRespDTO.setObpmOrigValDateCI(temp[212] == null ? "" : temp[212]);
			txnDataAPIRespDTO.setObpmServiceLevelCdCI(temp[213] == null ? "" : temp[213]);
			txnDataAPIRespDTO.setObpmBankOperCdCI(temp[214] == null ? "" : temp[214]);
			txnDataAPIRespDTO.setObpmisGPICI(temp[215] == null ? "" : temp[215]);
			txnDataAPIRespDTO.setObpmNm1CI(temp[216] == null ? "" : temp[216]);
			txnDataAPIRespDTO.setObpmAdrLine1CI(temp[217] == null ? "" : temp[217]);
			txnDataAPIRespDTO.setObpmNmDBTRAccCI(temp[218] == null ? "" : temp[218]);
			txnDataAPIRespDTO.setObpmOtherIdCI(temp[219] == null ? "" : temp[219]);
			txnDataAPIRespDTO.setObpmCcyCI(temp[220] == null ? "" : temp[220]);
			txnDataAPIRespDTO.setObpmAccountCtryCI(temp[221] == null ? "" : temp[221]);
			txnDataAPIRespDTO.setObpmOtherId2CI(temp[222] == null ? "" : temp[222]);
			txnDataAPIRespDTO.setObpmCcy2CI(temp[223] == null ? "" : temp[223]);
			txnDataAPIRespDTO.setObpmTrnRefno(temp[224] == null ? "" : temp[224]);
			txnDataAPIRespDTO.setObpmEventSrno(temp[225] == null ? "" : temp[225]);
			txnDataAPIRespDTO.setObpmAmtTag(temp[226] == null ? "" : temp[226]);
			txnDataAPIRespDTO.setObpmAcCcy(temp[227] == null ? "" : temp[227]);
			txnDataAPIRespDTO.setObpmAcAmt(temp[228] == null ? "" : temp[228]);
			txnDataAPIRespDTO.setObpmFcyAmt(temp[229] == null ? "" : temp[229]);
			txnDataAPIRespDTO.setObpmAcBranch(temp[230] == null ? "" : temp[230]);
			txnDataAPIRespDTO.setObpmAcNo(temp[231] == null ? "" : temp[231]);
			txnDataAPIRespDTO.setObpmDrCrIndicator(temp[232] == null ? "" : temp[232]);
			txnDataAPIRespDTO.setObpmLcyAmt(temp[233] == null ? "" : temp[233]);
			txnDataAPIRespDTO.setObpmTrnCode(temp[234] == null ? "" : temp[234]);
			txnDataAPIRespDTO.setObpmIsReversal(temp[235] == null ? "" : temp[235]);
			
			String currencyList = temp[227] == null ? "" : temp[227];
			String amountList = temp[228] == null ? "" : temp[228];
			String inrAmount = "", fcyAmount = "", fcyCurrency = "";
			
			if(!"".equals(currencyList) && currencyList.indexOf("|") > -1)
			{
				String[] CurrencyArr = currencyList.split("\\|");
				String[] CurrencyAmt = amountList.split("\\|");
				
				for (int i = 0, j=0; i < CurrencyArr.length && j < CurrencyAmt.length; i++,j++) 
				{
					if("INR".equals(CurrencyArr[i])) 
					{
						inrAmount = CurrencyAmt[j];
					}
					else
					{
						fcyAmount = CurrencyAmt[j];
						fcyCurrency = CurrencyArr[i];
					}	
				}
			}
			else
			{
				if("INR".equals(currencyList)) 
				{
					inrAmount = amountList;
				}
				else
				{
					fcyCurrency = currencyList;
					fcyAmount = amountList;
				}
			}
			
			txnDataAPIRespDTO.setObpmINRAmount(inrAmount);
			txnDataAPIRespDTO.setObpmINRCurrency("INR");
			txnDataAPIRespDTO.setObpmFCYAmount(fcyAmount);
			txnDataAPIRespDTO.setObpmFCYCurrency(fcyCurrency);
						
			if("ALN".equals(txnRefNoReqDto.getGroupId()))
			{
				double totalAmount=Double.parseDouble("" +sendAmount)+Double.parseDouble(txnDataAPIRespDTO.getPayModeTypeFee1())+Double.parseDouble(txnDataAPIRespDTO.getPayModeTypeFee2())+Double.parseDouble(txnDataAPIRespDTO.getPayModeTypeFee3())+Double.parseDouble(txnDataAPIRespDTO.getPayModeTypeFee4())+Double.parseDouble(txnDataAPIRespDTO.getPayModeTypeFee5());
				txnDataAPIRespDTO.setSendAmountText(rgutil.convertRupeesToWords(((int)Math.round(totalAmount))).trim());
				txnDataAPIRespDTO.setGrpTxnFee(temp[39] == null ? "" : temp[39]);
				txnDataAPIRespDTO.setCustTxnFee(temp[40] == null ? "" : temp[40]);
				txnDataAPIRespDTO.setFeeFlatPercFlag(temp[153] == null ? "" : temp[153]);				
			}
			Logger.log("SendAMount  : " +txnDataAPIRespDTO.getSendAmount() +" AmountPayable : "+txnDataAPIRespDTO.getAmountPayable(), "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", null, Logger.INFO,txnRefNoReqDto.getGroupId());
			
			try
			{
				if("ALN".equals(txnRefNoReqDto.getGroupId()))
				{
					String l_FeeFlatPercFlag = temp[153] == null ? "" : temp[153];
					BigDecimal l_enteredAmount =  new BigDecimal("0.00");
					BigDecimal l_GrpTxnFee =  new BigDecimal("0.00");
					BigDecimal l_CustTxnFee =  new BigDecimal("0.00");
					
					l_enteredAmount = new BigDecimal(temp[86] == null ? "0.00" : temp[86]).setScale(sendAmtDecimals, roundingOption);
					l_GrpTxnFee = new BigDecimal(temp[39] == null ? "0.00" : temp[39]).setScale(sendAmtDecimals, roundingOption);
					l_CustTxnFee = new BigDecimal(temp[40] == null ? "0.00" : temp[40]).setScale(sendAmtDecimals, roundingOption);
					
					if("P".equalsIgnoreCase(l_FeeFlatPercFlag))
					{	
						l_GrpTxnFee =  l_enteredAmount.multiply(l_GrpTxnFee);
						l_GrpTxnFee = l_GrpTxnFee.divide(new BigDecimal(100),sendAmtDecimals, roundingOption);	
						l_GrpTxnFee = l_GrpTxnFee.setScale(sendAmtDecimals, roundingOption);
						
						l_CustTxnFee =  l_enteredAmount.multiply(l_CustTxnFee);
						l_CustTxnFee = l_CustTxnFee.divide(new BigDecimal(100),sendAmtDecimals, roundingOption);
						l_CustTxnFee = l_CustTxnFee.setScale(sendAmtDecimals, roundingOption);
						
					}else{						
						l_GrpTxnFee = l_GrpTxnFee.setScale(sendAmtDecimals, roundingOption);	
						l_CustTxnFee = l_CustTxnFee.setScale(sendAmtDecimals, roundingOption);
					}
					
					txnDataAPIRespDTO.setServiceCharge(""+l_GrpTxnFee);	
					txnDataAPIRespDTO.setOtherCharge(""+l_CustTxnFee);	
					Logger.log("\n 24068 getServiceCharge  : " +txnDataAPIRespDTO.getServiceCharge() +" getOtherCharge : "+txnDataAPIRespDTO.getOtherCharge() + " l_FeeFlatPercFlag : " + l_FeeFlatPercFlag + " l_enteredAmount : " + l_enteredAmount, "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", null, Logger.INFO,txnRefNoReqDto.getGroupId());
				}
				
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: for rgtn : " + rgtn, "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
			}
			
			ArrayList<String[]> traceNoDtls= new ArrayList<String[]>();
			
			if(temp[8].equals("CIP"))
			{
				try
				{
					traceNoDtls = txnQueryCntrl.getCIPTraceNo(rgtn, txnRefNoReqDto.getGroupId());
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not Get Records By getCIPTraceNo() for rgtn : " + rgtn, "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
				}
				
				if(traceNoDtls != null && traceNoDtls.size() > 0)
				{									
					txnDataAPIRespDTO.setTraceNo(((String[])traceNoDtls.get(0))[0]);
				}
				else
				{
					txnDataAPIRespDTO.setTraceNo("");
				}
				
				ArrayList<String[]> corrBankAccDtls = new ArrayList<String[]>();
				String corrBankName = "ICICI";
				try
				{
					BankController bankCntrl = new BankController();
					corrBankAccDtls = bankCntrl.getCorrespondenceBankAccDetails(txnRefNoReqDto.getGroupId(), temp[5], temp[6], temp[8], corrBankName);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not Get transactionConfirmation List for Group Id : " + txnRefNoReqDto.getGroupId()+ " Login Id : " +  txnRefNoReqDto.getUserId() + " By getCorrespondenceBankAccDetails() ", "AUBankIntegrationService.java", "getTransactionDebitAdviceDtls_service", t, Logger.CRITICAL,txnRefNoReqDto.getGroupId());
				}

				if(corrBankAccDtls != null && corrBankAccDtls.size() > 0)
				{
					String [] tempBank = (String []) corrBankAccDtls.get(0);

					txnDataAPIRespDTO.setBankAcc_labelCode(tempBank[0]);
					txnDataAPIRespDTO.setBankAcc_captionCode(tempBank[1]);
					txnDataAPIRespDTO.setBankAcc_valueCode(tempBank[2]);
				}
			}
			
			txnDataAPIRespDTO.setStatus("S");
			txnDataAPIRespDTO.setMessage("Success");
		}
		else
		{
			txnDataAPIRespDTO.setErrorCode("4003");
			txnDataAPIRespDTO.setErrorMessage("No Records Found");
			txnDataAPIRespDTO.setStatus("F");
		}	
		
		return txnDataAPIRespDTO;
	}

	public RemitAPIResponseDTO generateAadharOtp(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("uid", "uid", remitAPIReqDTO.getUid());
		siteValidation.checkSpaceValueEntered("uid", "uid", remitAPIReqDTO.getUid());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6)); //requestId
		remitAPIReqDTO.setChannel_code(remitAPIReqDTO.getChannelId()+"_APP"); //channel
		
		long millisStart = Calendar.getInstance().getTimeInMillis();
		
		remitAPIReqDTO.setTransmission_datetime(""+millisStart);
		remitAPIReqDTO.setStan(UUID.randomUUID().toString());
		remitAPIReqDTO.setClient_ref_number(UUID.randomUUID().toString());
				
		String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
		String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
		
		String referenceNo = timeStamp+uuid;
		
		remitAPIReqDTO.setTransaction_ref_number(referenceNo);
		remitAPIReqDTO.setUser_handle_value(remitAPIReqDTO.getUid());
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.aadharGenerateOTP(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling aadharGenerateOTP ", "AUBankIntegrationService.java","generateAadharOtp_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
				remitAPIResDTO.setUserRefIdInfo(resultMap.get("insertResult") == null ? "" : resultMap.get("insertResult"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO verifyAadharOtp(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("otpInsertId", "otpInsertId", remitAPIReqDTO.getOtpInsertId());
		siteValidation.checkSpaceValueEntered("otpInsertId", "otpInsertId", remitAPIReqDTO.getOtpInsertId());
		
		siteValidation.checkMandatoryTxtbox("otp", "otp", remitAPIReqDTO.getOtp());
		siteValidation.checkSpaceValueEntered("otp", "otp", remitAPIReqDTO.getOtp());
		
		siteValidation.checkMandatoryTxtbox("uid", "uid", remitAPIReqDTO.getUid());
		siteValidation.checkSpaceValueEntered("uid", "uid", remitAPIReqDTO.getUid());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		String encOTP = "";
		
		try
		{
			encOTP = encryptOtp(remitAPIReqDTO.getOtp());			
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling encryptOtp ", "AUBankIntegrationService.java","verifyAadharOtp_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if("".equals(encOTP == null ? "" : encOTP))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("AU101");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
			
			return remitAPIResDTO;
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6)); //requestId
		remitAPIReqDTO.setChannel_code(remitAPIReqDTO.getChannelId()+"_APP"); //channel
		
		long millisStart = Calendar.getInstance().getTimeInMillis();
		
		remitAPIReqDTO.setTransmission_datetime(""+millisStart);
		remitAPIReqDTO.setUser_handle_value(remitAPIReqDTO.getUid());
		
		IntegrationsController intCntrl = new IntegrationsController();
		ArrayList apiData = new ArrayList();
		ArrayList userData = new ArrayList();
		
		userData.add(remitAPIReqDTO.getGroupId());
		userData.add(remitAPIReqDTO.getOtpInsertId());
		userData.add("");
		
		try
		{
			apiData = intCntrl.getNTBIntegrationDtls(userData); 
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling createHmac ", "AUBankIntegrationService.java","verifyAadharOtp_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		String aadharNumber = "";		
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		if(null != apiData && apiData.size() > 0)
		{
			String [] temp = (String []) apiData.get(0);
			
			remitAPIReqDTO.setStan((temp[3] == null ? "" : temp[3]).trim());		
			remitAPIReqDTO.setClient_ref_number((temp[4] == null ? "" : temp[4]).trim());
			remitAPIReqDTO.setTransaction_ref_number((temp[0] == null ? "" : temp[0]).trim());
			aadharNumber = (temp[5] == null ? "" : temp[5]).trim();
			
			if(!"".equals(aadharNumber == null ? "" : aadharNumber))
				aadharNumber = encDec.decryptString(aadharNumber);
		}
		
		Logger.log("aadharNumber : " + aadharNumber + " :: remitAPIReqDTO.getUid() :: " + remitAPIReqDTO.getUid(), "AUBankIntegrationService.java","verifyAadharOtp_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		if(!"".equals(aadharNumber == null ? "" : aadharNumber) && !"".equals(remitAPIReqDTO.getUid() == null ? "" : remitAPIReqDTO.getUid()) && !aadharNumber.trim().equalsIgnoreCase(remitAPIReqDTO.getUid().trim()))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Provided aadhar number is not matching from otp id.");
			return remitAPIResDTO;
		}
		
		EncryptionHmacUtil encUtil = new EncryptionHmacUtil();
		HashMap<String, String> hmacMap = new HashMap<String, String>();
		String UIDI_FILE_NAME = EnvProperties.getPropertyValue("UIDI_FILE_NAME_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("UIDI_FILE_NAME_"+remitAPIReqDTO.getGroupId());
		try
		{
			hmacMap = encUtil.createHmac(remitAPIReqDTO.getOtp(),UIDI_FILE_NAME,remitAPIReqDTO.getGroupId()); 
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling createHmac ", "AUBankIntegrationService.java","verifyAadharOtp_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Logger.log("hmac data : " + hmacMap + "\n encOTP : " + encOTP, "AUBankIntegrationService.java","verifyAadharOtp_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		if(null != hmacMap && hmacMap.size() > 0)
		{
			remitAPIReqDTO.setHmac(hmacMap.containsKey("HMAC") ? (String)hmacMap.get("HMAC") : "");
			remitAPIReqDTO.setSkey_ci(hmacMap.containsKey("CI") ? (String)hmacMap.get("CI") : "");
			remitAPIReqDTO.setPid_value(hmacMap.containsKey("PID") ? (String)hmacMap.get("PID") : "");
			remitAPIReqDTO.setSkey_value(hmacMap.containsKey("SKEY") ? (String)hmacMap.get("SKEY") : "");
		}
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.aadharVerifyOTP(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling aadharVerifyOTP ", "AUBankIntegrationService.java","verifyAadharOtp_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{	
				Map<String, String> resMapData = new HashMap<>();
				
				resMapData.put("name", (resultMap.get("name") == null ? "" : resultMap.get("name")).trim());
				resMapData.put("dob", (resultMap.get("dob") == null ? "" : resultMap.get("dob")).trim());
				resMapData.put("aadharNumber", remitAPIReqDTO.getUid().trim());				
				resMapData.put("gender", (resultMap.get("gender") == null ? "" : resultMap.get("gender")).trim());
				
				String address = (resultMap.get("addressMap") == null ? "" : resultMap.get("addressMap")).trim();
				String encPhoto = (resultMap.get("encPhoto") == null ? "" : resultMap.get("encPhoto")).trim();
				
				if(null != address && !"".equals(address) && address.startsWith("{"))
				{
					try
					{
						String resData[]	= address.split("\\{|}");
						String veriData[]	= resData[1].split(",");
						
						for (String verData : veriData) 
						{
							String str[] = verData.split("=",-1);
							resMapData.put((str[0] == null ? "" : str[0]).trim(),(str[1] == null ? "" : str[1]).trim());
						}
					}
					catch (Throwable t) 
					{
						Logger.log("4003 Error in splitting address : " + address, "AUBankIntegrationService.java","verifyAadharOtp_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
				remitAPIResDTO.setUserRefIdInfo(resultMap.get("insertResult") == null ? "" : resultMap.get("insertResult"));
				remitAPIResDTO.setToken(resMapData.toString());
				
				if(null != remitAPIReqDTO.getTrackerId() && !"".equals(remitAPIReqDTO.getTrackerId()))
				{
					String filePath = "";
					
					//write aadhar image in server
					if(!"".equals(encPhoto == null ? "" : encPhoto))
					{
						byte[] rawData = java.util.Base64.getDecoder().decode(encPhoto);

						String httpsecure = EnvProperties.getValue("KYCDOCPATH")+"aadharDoc/";
						
						filePath = httpsecure+(remitAPIReqDTO.getUid()+(resultMap.get("insertResult") == null ? "" : resultMap.get("insertResult"))+remitAPIReqDTO.getTrackerId()+".png").replaceAll("\\s+", "").trim();
						
				    	FileOutputStream fos = null;
						try
				    	{
					    	fos = new FileOutputStream(filePath);
							fos.write(rawData);
					    }
				    	catch(Throwable t)
						{	
				    		Logger.log("4003 Error in FileOutputStream for filePath : " + filePath, "AUBankIntegrationService.java","verifyAadharOtp_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
						}
						finally 
						{
							if(null != fos)
								fos.close();
						}
					}
					
					try
					{
						RGUserController rgcntrl = new RGUserController();
						
						ArrayList userData1 = new ArrayList();
						
						userData1.add(remitAPIReqDTO.getGroupId());
						userData1.add(remitAPIReqDTO.getTrackerId());
						userData1.add("aadharVerifyStatus");
						userData1.add(encDec.encryptE(remitAPIReqDTO.getUid().trim()));
						userData1.add(resMapData.toString());
						userData1.add(encDec.encryptE(remitAPIReqDTO.getPan().trim()));
						userData1.add(resultMap.get("insertResult") == null ? "" : resultMap.get("insertResult"));
						userData1.add(filePath);
						
						int updRes =  rgcntrl.updateNTBTrackerDtls(userData1);
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java","verifyAadharOtp_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO verifyPan(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		if(!"".equals(remitAPIReqDTO.getName() == null ? "" : remitAPIReqDTO.getName()))
		{
			siteValidation.checkMandatoryTxtbox("name", "name", remitAPIReqDTO.getName());
			siteValidation.checkSpaceValueEntered("name", "name", remitAPIReqDTO.getName());

			siteValidation.checkMandatoryTxtbox("dateOfBirth", "dateOfBirth", remitAPIReqDTO.getDateOfBirth());
			siteValidation.checkSpaceValueEntered("dateOfBirth", "dateOfBirth", remitAPIReqDTO.getDateOfBirth());
		}
		else
		{
			siteValidation.checkMandatoryTxtbox("otpInsertId", "otpInsertId", remitAPIReqDTO.getOtpInsertId());
			siteValidation.checkSpaceValueEntered("otpInsertId", "otpInsertId", remitAPIReqDTO.getOtpInsertId());
		}
		
		siteValidation.checkMandatoryTxtbox("pan", "pan", remitAPIReqDTO.getPan());
		siteValidation.checkSpaceValueEntered("pan", "pan", remitAPIReqDTO.getPan());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6)); //requestId
		
		IntegrationsController intCntrl = new IntegrationsController();
		ArrayList apiData = new ArrayList();
		ArrayList userData = new ArrayList();

		String name = "", dob = "";
		
		if("Y".equalsIgnoreCase(remitAPIReqDTO.getApplyNameMatch() == null ? "" : remitAPIReqDTO.getApplyNameMatch()) || !"".equals(remitAPIReqDTO.getOtpInsertId() == null ? "" : remitAPIReqDTO.getOtpInsertId()))
		{
			userData.add(remitAPIReqDTO.getGroupId());
			userData.add(remitAPIReqDTO.getOtpInsertId());
			userData.add("");
			
			try
			{
				apiData = intCntrl.getNTBIntegrationDtls(userData); 
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","verifyPan_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			if(null != apiData && apiData.size() > 0)
			{
				String [] temp = (String []) apiData.get(0);
				
				name	= encDec.decryptString((temp[8] == null ? "" : temp[8]).trim());
				dob		= encDec.decryptString((temp[7] == null ? "" : temp[7]).trim());
			}
			
			Logger.log("pan number " + remitAPIReqDTO.getPan() + " :: dob : " + dob + " :: name :: " + name, "AUBankIntegrationService.java","verifyPan_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			if(!"".equals(dob == null ? "" : dob) && dob.indexOf("-") > -1)
				dob = dob.replaceAll("-", "/").trim();
		}
		
		//name matching logic starts
		if(null != remitAPIReqDTO.getApplyNameMatch() && "Y".equalsIgnoreCase(remitAPIReqDTO.getApplyNameMatch()))
		{
			String AcctName = (remitAPIReqDTO.getName()).trim().replaceAll("\\s+", " ");
			GroupController grpCntrl = new GroupController();
			
			try
			{						
				double matchPercentage = 0.0;
				
				try 
				{
					matchPercentage = grpCntrl.getNameMatchPercentage(remitAPIReqDTO.getGroupId());
				} 
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getNameMatchPercentage()  ", "AUBankIntegrationService.java","verifyPan_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
				
				Logger.log("AcctName : " + AcctName + "\n Api customer name : " + name.replaceAll("\\s+", " "),  "AUBankIntegrationService.java","verifyPan_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				double matchPercent = 0.0;

				matchPercent = NameMatch.getMaxPercentMatch(AcctName.replaceAll("\\s+", " "), name.trim().replaceAll("\\s+", " "));
					
				Logger.log("matchPercent : " + matchPercent,  "AUBankIntegrationService.java","verifyPan_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(matchPercent < matchPercentage)
			 	{
					remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.nameMismatch_"+remitAPIReqDTO.getGroupId(),language));
					remitAPIResDTO.setStatus("F");
					
					return remitAPIResDTO;
			 	}				
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getCRNDetails calling ",  "AUBankIntegrationService.java","verifyPan_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
		}
		
		if("".equals(remitAPIReqDTO.getName() == null ? "" : remitAPIReqDTO.getName()))
			remitAPIReqDTO.setName(name.replaceAll("\\s+", " ").trim());
		
		if("".equals(remitAPIReqDTO.getDateOfBirth() == null ? "" : remitAPIReqDTO.getDateOfBirth()))
			remitAPIReqDTO.setDateOfBirth(dob.trim());
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			RGUserController rgcntrl = new RGUserController();
			
			ArrayList panReqData = new ArrayList();
			ArrayList panResData = new ArrayList();
			
			panReqData.add(remitAPIReqDTO.getGroupId());
			panReqData.add(encDec.encryptE(remitAPIReqDTO.getPan().trim()));
			
			panResData =  rgcntrl.checkPanDataAvailable(panReqData);
		}
		catch (Exception t) {
			// TODO: handle exception
			Logger.log("4040 Error in calling checkPanDataAvailable ", "AUBankIntegrationService.java","verifyPan_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.verifyPan(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling verifyPan ", "AUBankIntegrationService.java","verifyPan_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{	
				Map<String, String> statusMap = new HashMap<String, String>();	
				
				statusMap.put("panStatus", (resultMap.get("panStatus") == null ? "" : resultMap.get("panStatus")).trim());
				statusMap.put("seedingStatus", (resultMap.get("seedingStatus") == null ? "" : resultMap.get("seedingStatus")).trim());
				statusMap.put("nameStatus", (resultMap.get("nameStatus") == null ? "" : resultMap.get("nameStatus")).trim());
				statusMap.put("dateOfBirthStatus", (resultMap.get("dateofBirthStatus") == null ? "" : resultMap.get("dateofBirthStatus")).trim());
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(statusMap.toString());
				
				String pansuccStatus = "Y";
				
				String nameStatus = (statusMap.get("nameStatus") == null ? "" : statusMap.get("nameStatus")).trim();
				String dateOfBirthStatus = (statusMap.get("dateOfBirthStatus") == null ? "" : statusMap.get("dateOfBirthStatus")).trim();
						
				if(!"Y".equalsIgnoreCase(nameStatus))
					pansuccStatus = "N"; 				
				if(!"Y".equalsIgnoreCase(dateOfBirthStatus))
					pansuccStatus = "N"; 
				
				Logger.log("pansuccStatus : " + pansuccStatus + " : nameStatus : " + nameStatus + " : dateOfBirthStatus : " + dateOfBirthStatus + " : getTrackerId : " + remitAPIReqDTO.getTrackerId() + " : pan : " + remitAPIReqDTO.getPan() + " : statusMap : " + statusMap.toString(), "AUBankIntegrationService.java","verifyPan_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(null != remitAPIReqDTO.getTrackerId() && !"".equals(remitAPIReqDTO.getTrackerId()) && "Y".equals(pansuccStatus))
				{	
					Logger.log("in update query : " , "AUBankIntegrationService.java","verifyPan_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					try
					{
						EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
						RGUserController rgcntrl = new RGUserController();
						
						ArrayList userData1 = new ArrayList();
						
						userData1.add(remitAPIReqDTO.getGroupId());
						userData1.add(remitAPIReqDTO.getTrackerId());
						userData1.add("panVerifyStatus");
						userData1.add(encDec.encryptE(remitAPIReqDTO.getPan().trim()));
						userData1.add((resultMap.get("seedingStatus") == null ? "" : resultMap.get("seedingStatus")).trim());
						userData1.add(encDec.encryptE(remitAPIReqDTO.getName().trim()));
						userData1.add(encDec.encryptE(remitAPIReqDTO.getDateOfBirth().trim()));
						
						int updRes =  rgcntrl.updateNTBTrackerDtls(userData1);
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java","verifyPan_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO aadharInsertToken(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("uid", "uid", remitAPIReqDTO.getUid());
		siteValidation.checkSpaceValueEntered("uid", "uid", remitAPIReqDTO.getUid());
		
		if("Y".equalsIgnoreCase(remitAPIReqDTO.geteKycDone() == null ? "" : remitAPIReqDTO.geteKycDone()))
		{
			siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIReqDTO.getUserId());
			siteValidation.checkSpaceValueEntered("userId", "userId", remitAPIReqDTO.getUserId());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString()); //Guid
		
		IntegrationsController intCntrl = new IntegrationsController();
		ArrayList apiData = new ArrayList();
		ArrayList userData = new ArrayList();
		
		userData.add(remitAPIReqDTO.getGroupId());
		userData.add("");
		userData.add(remitAPIReqDTO.getUid());
		
		try
		{
			apiData = intCntrl.getNTBIntegrationDtls(userData); 
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","aadharInsertToken_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
	
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		String uid = "";
		
		if(null != apiData && apiData.size() > 0)
		{
			String [] temp = (String []) apiData.get(0);
			
			uid = encDec.decryptString((temp[5] == null ? "" : temp[5]).trim());
			remitAPIReqDTO.setTokenProperty((temp[11] == null ? "" : temp[11]).trim());
		}	
		
		if(!"".equals(uid == null ? "" : uid) && !uid.trim().equalsIgnoreCase((remitAPIReqDTO.getUid() == null ? "" : remitAPIReqDTO.getUid()).trim()))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Provided data id is not matching with uid");
			
			return remitAPIResDTO;
		}
				
		if(null != remitAPIReqDTO.getTrackerId() && !"".equals(remitAPIReqDTO.getTrackerId()))
		{
			try
			{
				RGUserController rgcntrl = new RGUserController();
				
				ArrayList userData1 = new ArrayList();
				
				userData1.add(remitAPIReqDTO.getGroupId());
				userData1.add(remitAPIReqDTO.getTrackerId());
				userData1.add("updUserId");
				userData1.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
				
				int updRes =  rgcntrl.updateNTBTrackerDtls(userData1);
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java","aadharInsertToken_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.aadharInsertToken(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling aadharInsertToken ", "AUBankIntegrationService.java","aadharInsertToken_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("token") == null ? "" : resultMap.get("token")).trim());
				
				if("Y".equalsIgnoreCase(remitAPIReqDTO.geteKycDone() == null ? "" : remitAPIReqDTO.geteKycDone()))
				{
					RGUserController rgUser = new RGUserController();
					
					String groupId = "'"+remitAPIReqDTO.getGroupId()+"'";
					String userId = "'"+remitAPIReqDTO.getUserId()+"'";
					
					try
					{
						int updRes = rgUser.updateSenderStatus(remitAPIReqDTO.getGroupId(), (resultMap.get("token") == null ? "" : resultMap.get("token")).trim(), groupId,userId);
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling updateSenderStatus ", "AUBankIntegrationService.java","aadharInsertToken_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					try
					{
						userData = new ArrayList();
						
						userData.add(remitAPIReqDTO.getGroupId());
						userData.add(remitAPIReqDTO.getUserId());
						userData.add("ekyc");
						userData.add("");
						
						int res = rgUser.updateSenderKycDetailsDocUpload(userData);
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling updateSenderKycDetailsDocUpload ", "AUBankIntegrationService.java","aadharInsertToken_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					if(null != remitAPIReqDTO.getTrackerId() && !"".equals(remitAPIReqDTO.getTrackerId()))
					{
						try
						{
							RGUserController rgcntrl = new RGUserController();
							
							ArrayList userData1 = new ArrayList();
							
							userData1.add(remitAPIReqDTO.getGroupId());
							userData1.add(remitAPIReqDTO.getTrackerId());
							userData1.add("eKycStatus");
							userData1.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
							
							int updRes =  rgcntrl.updateNTBTrackerDtls(userData1);
						} 
						catch(Throwable t)
						{	
							Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java","aadharInsertToken_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
						}
					}
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getValue(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("tokenProperty", "tokenProperty", remitAPIReqDTO.getTokenProperty());
		siteValidation.checkSpaceValueEntered("tokenProperty", "tokenProperty", remitAPIReqDTO.getTokenProperty());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString()); //Guid
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.getValue(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getValue ", "AUBankIntegrationService.java","getValue_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("value") == null ? "" : resultMap.get("value")).trim());
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getCustomerDetails(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString()); //Guid
		
		IntegrationsController intCntrl = new IntegrationsController();
		ArrayList apiData = new ArrayList();
		ArrayList userData = new ArrayList();
		
		userData.add(remitAPIReqDTO.getGroupId());
		userData.add(remitAPIReqDTO.getOtpInsertId());
		userData.add(remitAPIReqDTO.getUid());
		
		try
		{
			apiData = intCntrl.getNTBIntegrationDtls(userData); 
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","getCustomerDetails_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
	
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		String uid = "", address = "";
		
		if(null != apiData && apiData.size() > 0)
		{
			String [] temp = (String []) apiData.get(0);
			
			uid 	= encDec.decryptString((temp[5] == null ? "" : temp[5]).trim());
			address = (temp[10] == null ? "" : temp[10]).trim();
		
			resultMap.put("aadharNumber", uid.trim());
			resultMap.put("panNumber", encDec.decryptString((temp[6] == null ? "" : temp[6]).trim()));
			resultMap.put("dob", encDec.decryptString((temp[7] == null ? "" : temp[7]).trim()));
			resultMap.put("gender", (temp[9] == null ? "" : temp[9]).trim());
			resultMap.put("name", (temp[8] == null ? "" : temp[8]).trim());
			
			if(null != address && !"".equals(address) && address.startsWith("{"))
			{
				try
				{
					String resData[]	= address.split("\\{|}");
					String veriData[]	= resData[1].split(",");
					
					for (String verData : veriData) 
					{
						String str[] = verData.split("=",-1);
						resultMap.put((str[0] == null ? "" : str[0]).trim(),(str[1] == null ? "" : str[1]).trim());
					}
				}
				catch (Throwable t) 
				{
					Logger.log("4003 Error in splitting address : " + address, "AUBankIntegrationService.java","getCustomerDetails_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.toString());
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Data not found.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO createUserCif(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
	/*	siteValidation.checkMandatoryTxtbox("uid", "uid", remitAPIReqDTO.getUid());
		siteValidation.checkSpaceValueEntered("uid", "uid", remitAPIReqDTO.getUid());
		
		siteValidation.checkMandatoryTxtbox("pan", "pan", remitAPIReqDTO.getPan());
		siteValidation.checkSpaceValueEntered("pan", "pan", remitAPIReqDTO.getPan());*/
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString().replaceAll("-", "")); //requestId
		
		ArrayList apiData = new ArrayList();
		String emailId = "";
		
		if(null != remitAPIReqDTO.getUserId() && !"".equals(remitAPIReqDTO.getUserId()))
		{
			IntegrationsController intCntrl = new IntegrationsController();
			
			ArrayList userData = new ArrayList();
			
			userData.add(remitAPIReqDTO.getGroupId());
			userData.add("userId");
			userData.add(remitAPIReqDTO.getUserId());
			
			try
			{
				apiData = intCntrl.getNTBIntegrationDtls(userData); 
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","createUserCif_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		Map<String, String> data = new HashMap<String, String>();				
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		if(null != apiData && apiData.size() > 0)
		{
			for(int i=0; i < apiData.size(); i++)
			{
				try
				{
					String [] temp = (String []) apiData.get(0);
					
					String firstName	= (encDec.decryptString(temp[2] == null ? "" : temp[2])).trim();
					String middleName	= (encDec.decryptString(temp[3] == null ? "" : temp[3])).trim();
					String lastName		= (encDec.decryptString(temp[4] == null ? "" : temp[4])).trim();
					String mobileNo		= encDec.decryptString(temp[13] == null ? "" : temp[13]);
					emailId				= encDec.decryptString(temp[14] == null ? "" : temp[14]);
					
					if(!"".equals(mobileNo == null ? "" : mobileNo) && mobileNo.indexOf("-") > -1)
						mobileNo = mobileNo.split("-",-1)[1];
					
					remitAPIReqDTO.setCountryOfResidence((temp[25] == null ? "" : temp[25]).trim());
					remitAPIReqDTO.setDateOfBirth((encDec.decryptString(temp[5] == null ? "" : temp[5])).trim());
					remitAPIReqDTO.setZip((temp[26] == null ? "" : temp[26]).trim());
					remitAPIReqDTO.setState((temp[24] == null ? "" : temp[24]).trim());
					remitAPIReqDTO.setCity((temp[23] == null ? "" : temp[23]).trim());
					remitAPIReqDTO.setLine1((encDec.decryptString(temp[21] == null ? "" : temp[21])).trim());
					remitAPIReqDTO.setCustomerEducation((temp[62] == null ? "" : temp[62]).trim());
					remitAPIReqDTO.setGender((temp[0] == null ? "" : temp[0]).trim());
					remitAPIReqDTO.setIncomeCategory((temp[61] == null ? "" : temp[61]).trim());
					remitAPIReqDTO.setFirstName(firstName);
					remitAPIReqDTO.setMiddleName(middleName);
					remitAPIReqDTO.setLastName(lastName);
					remitAPIReqDTO.setPrefix((temp[1] == null ? "" : temp[1]).trim());
					remitAPIReqDTO.setFormattedFullName((firstName+ " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim());
					remitAPIReqDTO.setShortName((firstName+ " " + lastName).replaceAll("\\s+", " ").trim());
					remitAPIReqDTO.setMaritalStatus((temp[55] == null ? "" : temp[55]).trim());
					remitAPIReqDTO.setMobileNumber(mobileNo.trim());
					remitAPIReqDTO.setEmail(emailId.trim());
					remitAPIReqDTO.setPan((encDec.decryptString(temp[49] == null ? "" : temp[49])).trim());
					remitAPIReqDTO.setUid((encDec.decryptString(temp[64] == null ? "" : temp[64])).trim());
				}
				catch (Throwable t) 
				{
					Logger.log("4003 Error in getting data ", "AUBankIntegrationService.java","createUserCif_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				
				}
			}
		}
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			String address = (remitAPIReqDTO.getLine1() == null ? "" : remitAPIReqDTO.getLine1()).trim();
			String line1 = "", line2 = "", line3 = "";
					    
			if(address.length() > 35)
			{
				line2 = (address.substring(35,address.length())).trim();
				line1 = (address.trim().substring(0,35)).trim();
			}
			
			if(line2.length() > 35)
			{
				line3 = (line2.substring(35,line2.length())).trim();
				line2 = (line2.substring(0,35)).trim();
			}
			
			if(line3.length() > 35)
			{
				line3 = (line3.substring(0,35)).trim();
			}
			
			if("".equals(line1 == null ? "" : line1))
				line1 = address;
			
			remitAPIReqDTO.setLine1(line1);
			remitAPIReqDTO.setLine2(line2);
			remitAPIReqDTO.setLine3(line3);
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
					
				//aadhar insert token to be passed in aadhar no field
				RemitAPIResponseDTO remitAPIResDTO1 = aadharInsertToken(remitAPIReqDTO);
							
				if(null != remitAPIResDTO1 && "S".equalsIgnoreCase((remitAPIResDTO1.getStatus() == null ? "" : remitAPIResDTO1.getStatus()).trim()))
				{
					String uid = (remitAPIResDTO1.getMessage() == null ? "" : remitAPIResDTO1.getMessage()).trim();
					remitAPIReqDTO.setUid(uid.trim());
				}
				
				resultMap = auBankIntg.cifCreation(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling cifCreation ", "AUBankIntegrationService.java","createUserCif_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("message") == null ? "" : resultMap.get("message")).trim());
				remitAPIResDTO.setUserRefIdInfo((resultMap.get("customerId") == null ? "" : resultMap.get("customerId")).trim());
				remitAPIResDTO.setToken((resultMap.get("leadId") == null ? "" : resultMap.get("leadId")).trim());	

				RGUserController rgcntrl = new RGUserController();
				
				if(null != remitAPIReqDTO.getTrackerId() && !"".equals(remitAPIReqDTO.getTrackerId()))
				{
					try
					{
						ArrayList userData1 = new ArrayList();
						
						userData1.add(remitAPIReqDTO.getGroupId());
						userData1.add(remitAPIReqDTO.getTrackerId());
						userData1.add("cifCreationStatus");
						
						int updRes =  rgcntrl.updateNTBTrackerDtls(userData1);
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java","createUserCif_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				if(null != remitAPIReqDTO.getUserId() && !"".equals(remitAPIReqDTO.getUserId()) && !"".equals((resultMap.get("customerId") == null ? "" : resultMap.get("customerId")).trim()))
				{

					int updateResult = -1;
					
					try
					{
						updateResult  = rgcntrl.updateSenderCustId(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getUserId(),(resultMap.get("customerId") == null ? "" : resultMap.get("customerId")).trim());
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in updateSenderCustId method calling", "AUBankIntegrationService.java", "createUserCif_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					updateResult = -1;
					
					ArrayList userDataList = new ArrayList();
					
					userDataList.add(remitAPIReqDTO.getGroupId());
					userDataList.add(remitAPIReqDTO.getUserId());
					userDataList.add("VKYC_COMPLETE");
					
					try
					{
						updateResult  = rgcntrl.updateAdditionalInfo(userDataList);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in updateAdditionalInfo method calling", "AUBankIntegrationService.java", "createUserCif_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
					
				EventHandler eh = new EventHandler();
				
				eh.setGroupId(remitAPIReqDTO.getGroupId());
				eh.setUserId(remitAPIReqDTO.getUserId());
				eh.setLoginId(emailId.trim().toUpperCase());
				eh.setMailBody((resultMap.get("customerId") == null ? "" : resultMap.get("customerId")).trim());
				
				//send mail
				eh.setEventName("CIF_GENERATED_MAIL");
				eh.raiseEvent();
				
				//Send SMS
				eh.setEventName("CIF_GENERATED_SMS");						
				eh.raiseEvent();
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO amlock(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString()); //requestId
		
		Date currDate = new Date();		
		String cuDt = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(currDate);
		
		remitAPIReqDTO.setTransmission_datetime(cuDt);

		ArrayList apiData = new ArrayList();
		
		if(null != remitAPIReqDTO.getUserId() && !"".equals(remitAPIReqDTO.getUserId()))
		{
			IntegrationsController intCntrl = new IntegrationsController();
			
			ArrayList userData = new ArrayList();
			
			userData.add(remitAPIReqDTO.getGroupId());
			userData.add("userId");
			userData.add(remitAPIReqDTO.getUserId());
			
			try
			{
				apiData = intCntrl.getNTBIntegrationDtls(userData); 
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","amlock_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		Map<String, String> data = new HashMap<String, String>();				
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		if(null != apiData && apiData.size() > 0)
		{
			for(int i=0; i < apiData.size(); i++)
			{
				try
				{
					String [] temp = (String []) apiData.get(0);
					
					String firstName	= (encDec.decryptString(temp[2] == null ? "" : temp[2])).trim();
					String middleName	= (encDec.decryptString(temp[3] == null ? "" : temp[3])).trim();
					String lastName		= (encDec.decryptString(temp[4] == null ? "" : temp[4])).trim();
					String mobileNo		= encDec.decryptString(temp[13] == null ? "" : temp[13]);
					
					if(!"".equals(mobileNo == null ? "" : mobileNo) && mobileNo.indexOf("-") > -1)
						mobileNo = mobileNo.split("-",-1)[1];
					
					remitAPIReqDTO.setName((firstName+ " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim());
					remitAPIReqDTO.setPassport("NIL");
					remitAPIReqDTO.setEmail("NIL");
					remitAPIReqDTO.setDriving_license("NIL");
					remitAPIReqDTO.setUid("NIL");
					remitAPIReqDTO.setCkyc("NIL");
					remitAPIReqDTO.setVid("NIL");
					remitAPIReqDTO.setCinno("NIL");
					remitAPIReqDTO.setIdentification_id_1("NIL");
					remitAPIReqDTO.setIdentification_id_2("NIL");
					remitAPIReqDTO.setIdentification_id_3("NIL");
					remitAPIReqDTO.setPan((encDec.decryptString(temp[49] == null ? "" : temp[49])).trim());
					remitAPIReqDTO.setMobileNumber(mobileNo.trim());
					remitAPIReqDTO.setAddress((encDec.decryptString(temp[21] == null ? "" : temp[21])).trim());
					remitAPIReqDTO.setDateOfBirth((encDec.decryptString(temp[5] == null ? "" : temp[5])).trim());
					remitAPIReqDTO.setGender((temp[0] == null ? "" : temp[0]).trim());					
					remitAPIReqDTO.setSendCountry("INDIA");
					remitAPIReqDTO.setNationality("INDIAN");
				}
				catch (Throwable t) 
				{
					Logger.log("4003 Error in getting data ", "AUBankIntegrationService.java","amlock_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				
				}
			}
		}
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.amlock(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling amlock ", "AUBankIntegrationService.java","amlock_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("AML_ACTION") == null ? "" : resultMap.get("AML_ACTION")).trim());			
				remitAPIResDTO.setStatusFlag((resultMap.get("MATCH") == null ? "" : resultMap.get("MATCH")).trim());
				
				if(null != remitAPIReqDTO.getTrackerId() && !"".equals(remitAPIReqDTO.getTrackerId()))
				{
					try
					{
						RGUserController rgcntrl = new RGUserController();
						
						ArrayList userData1 = new ArrayList();
						
						userData1.add(remitAPIReqDTO.getGroupId());
						userData1.add(remitAPIReqDTO.getTrackerId());
						userData1.add("amLockStatus");
						userData1.add((resultMap.get("AML_ACTION") == null ? "" : resultMap.get("AML_ACTION")).trim());
						
						int updRes =  rgcntrl.updateNTBTrackerDtls(userData1);
					} 
					catch(Throwable t)
					{	
						Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java","amlock_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setMessage((resultMap.get("AML_ACTION") == null ? "" : resultMap.get("AML_ACTION")).trim());	
				remitAPIResDTO.setStatusFlag((resultMap.get("MATCH") == null ? "" : resultMap.get("MATCH")).trim());
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO bankAccountVerification(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("accountNo", "accountNo", remitAPIReqDTO.getAccountNo());
		siteValidation.checkSpaceValueEntered("accountNo", "accountNo", remitAPIReqDTO.getAccountNo());
		
		siteValidation.checkMandatoryTxtbox("ifscCode", "ifscCode", remitAPIReqDTO.getIfscCode());
		siteValidation.checkSpaceValueEntered("ifscCode", "ifscCode", remitAPIReqDTO.getIfscCode());
		
		if("Y".equals(remitAPIReqDTO.getApplyNameMatch() == null ? "" : remitAPIReqDTO.getApplyNameMatch()))
		{
			siteValidation.checkMandatoryTxtbox("name", "name", remitAPIReqDTO.getName());
			siteValidation.checkSpaceValueEntered("name", "name", remitAPIReqDTO.getName());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6)); //requestId
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.bankAccountVerification(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling bankAccountVerification ", "AUBankIntegrationService.java","bankAccountVerification_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("bankResponse") == null ? "" : resultMap.get("bankResponse")).trim());		
				
				String name = (resultMap.get("accountName") == null ? "" : resultMap.get("accountName")).trim();
				
				if("Y".equals(remitAPIReqDTO.getApplyNameMatch() == null ? "" : remitAPIReqDTO.getApplyNameMatch()) && !"".equals(name == null ? "" : name))
				{
					String AcctName = (remitAPIReqDTO.getName()).trim().replaceAll("\\s+", " ");
					GroupController grpCntrl = new GroupController();
					
					try
					{						
						double matchPercentage = 0.0;
						
						try 
						{
							matchPercentage = grpCntrl.getNameMatchPercentage(remitAPIReqDTO.getGroupId());
						} 
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getNameMatchPercentage()  ", "AUBankIntegrationService.java","verifyPan_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
						}
						
						Logger.log("AcctName : " + AcctName + "\n Api customer name : " + name.replaceAll("\\s+", " "),  "AUBankIntegrationService.java","bankAccountVerification_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						double matchPercent = 0.0;

						matchPercent = NameMatch.getMaxPercentMatch(AcctName.replaceAll("\\s+", " "), name.trim().replaceAll("\\s+", " "));
							
						Logger.log("matchPercent : " + matchPercent,  "AUBankIntegrationService.java","bankAccountVerification_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
						
						if(matchPercent < matchPercentage)
					 	{
							remitAPIResDTO.setErrorMessage(EnvProperties.getMessage("message.user.accNameMismatch_"+remitAPIReqDTO.getGroupId(),language));
							remitAPIResDTO.setStatus("F");
							
							return remitAPIResDTO;
					 	}				
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in getNameMatchPercentage calling ",  "AUBankIntegrationService.java","bankAccountVerification_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
					}
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("bankResponse") == null ? "Something went wrong." : resultMap.get("bankResponse"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public UserDataListResponseDTO checkEkycStatus(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable 
	{
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("uid", "uid", remitAPIReqDTO.getUid());
		siteValidation.checkSpaceValueEntered("uid", "uid", remitAPIReqDTO.getUid());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString()); //Guid
		
		remitAPIReqDTO.setTokenProperty(remitAPIReqDTO.getUid().trim());

		String uid = "";
		
		try
		{
			RemitAPIResponseDTO remitAPIReqDTO2 = getValue(remitAPIReqDTO);		
			
			if(null != remitAPIReqDTO2 && "S".equalsIgnoreCase(remitAPIReqDTO2.getStatus() == null ? "" : remitAPIReqDTO2.getStatus()))
			{
				uid = remitAPIReqDTO2.getMessage() == null ? "" : remitAPIReqDTO2.getMessage();
			}
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getValue ", "AUBankIntegrationService.java","checkEkycStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		IntegrationsController intCntrl = new IntegrationsController();
		ArrayList apiData = new ArrayList();
		ArrayList userData = new ArrayList();

		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

		//uid = encDec.encryptE(remitAPIReqDTO.getUid().trim());
		
		if(!"".equals(uid))
		{
			userData.add(remitAPIReqDTO.getGroupId());
			userData.add("adharDetail");
			userData.add(uid);
			
			try
			{
				apiData = intCntrl.getNTBIntegrationDtls(userData); 
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","checkEkycStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != apiData && apiData.size() > 0)
		{
			for(int i=0; i < apiData.size(); i++)
			{
				try
				{
					String [] temp = (String []) apiData.get(0);
					
					uid = encDec.decryptString((temp[5] == null ? "" : temp[5]).trim());
					remitAPIReqDTO.setTokenProperty((temp[11] == null ? "" : temp[11]).trim());
					
					Map<String, String> userMap = new HashMap<String, String>();				

					userMap.put("userId", temp[52] == null ? "" : temp[52]);
					userMap.put("loginId", temp[53] == null ? "" : temp[53]);
					userMap.put("gender", temp[0] == null ? "" : temp[0]);			
					userMap.put("salutation", temp[1] == null ? "" : temp[1]);
					userMap.put("firstName", encDec.decryptString(temp[2] == null ? "" : temp[2]));
					userMap.put("middleName", encDec.decryptString(temp[3] == null ? "" : temp[3]));
					userMap.put("lastName", encDec.decryptString(temp[4] == null ? "" : temp[4]));
					userMap.put("dob", encDec.decryptString(temp[5] == null ? "" : temp[5]));
					userMap.put("countryCode", temp[7] == null ? "" : temp[7]);
					userMap.put("occupationCode", temp[10] == null ? "" : temp[10]);
					userMap.put("mobile",encDec.decryptString(temp[13] == null ? "" : temp[13]));
					userMap.put("emailId", encDec.decryptString(temp[14] == null ? "" : temp[14]));
					userMap.put("address1", encDec.decryptString(temp[21] == null ? "" : temp[21]));
					userMap.put("address2", encDec.decryptString(temp[22] == null ? "" : temp[22]));
					userMap.put("city", temp[23] == null ? "" : temp[23]);
					userMap.put("state", temp[24] == null ? "" : temp[24]);
					userMap.put("zip", temp[26] == null ? "" : temp[26]);
					userMap.put("cif", temp[46] == null ? "" : temp[46]);
					userMap.put("aadharInsertToken", temp[47] == null ? "" : temp[47]);
					userMap.put("uniqueIdentifierType", temp[48] == null ? "" : temp[48]);
					userMap.put("uniqueIdentifierValue", encDec.decryptString(temp[49] == null ? "" : temp[49]));
					userMap.put("ekycStatus", temp[50] == null ? "" : temp[50]);
					userMap.put("ekycDate", temp[51] == null ? "" : temp[51]);
					
					long difference_In_Hours = -1;
					
					try
					{
						if(!"".equals(temp[51] == null ? "" : temp[51]))
						{
							SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ENGLISH);
							sdf.setTimeZone(TimeZone.getTimeZone("IST"));
							String kycDate = (temp[51] == null ? "" : temp[51]).trim();
							
							Date currentdate1	= new Date();
							String currentDate	= sdf.format(currentdate1);	
						
							Date date1 = sdf.parse(kycDate);
							Date date2 = sdf.parse(currentDate);
							
							long getDiff = date2.getTime() - date1.getTime();
					
							difference_In_Hours = (getDiff / (60*60*1000));
						}
					}
					catch (Throwable t) 
					{
						Logger.log("4003 Error in getting diff in hours ", "AUBankIntegrationService.java","checkEkycStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					userMap.put("kycDoneInHours", ""+difference_In_Hours);
					
					userList.add(userMap);	
				}
				catch (Throwable t) 
				{
					Logger.log("4003 Error in getting data ", "AUBankIntegrationService.java","checkEkycStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
	       	
			remitAPIResDTO.setHasNext("0");
			remitAPIResDTO.setResponseData(userList);
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Success");
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Data not found.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getVkycSummary(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList userData = new ArrayList();
		ArrayList apiData = new ArrayList();
		RGUserController rgCntrl = new RGUserController();
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();		
		
		userData.add(remitAPIReqDTO.getGroupId());
		userData.add(remitAPIReqDTO.getUserId());
		userData.add("userId");
		
		try
		{
			apiData = rgCntrl.getNTBTrackerDtls(userData); 
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling method getNTBTrackerDtls ", "AUBankIntegrationService.java","getVkycSummary_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		String vKycURL = "";
		
		if(null != apiData && apiData.size() > 0)
		{
			for(int i=0; i < apiData.size(); i++)
			{
				try
				{
					String [] temp = (String []) apiData.get(0);
					
					String mobile = encDec.decryptString(temp[2] == null ? "" : temp[2]).trim();
					
					if(!"".equals(mobile == null ? "" : mobile) && mobile.indexOf("-") > -1)
						mobile = mobile.split("-",-1)[1];
					
					remitAPIReqDTO.setMobileNumber(mobile);
					remitAPIReqDTO.setVt_id((temp[27] == null ? "" : temp[27]).trim());
					remitAPIReqDTO.setChannel_code((temp[28] == null ? "" : temp[28]).trim());	
					remitAPIReqDTO.setClient_ref_number((temp[28] == null ? "" : temp[28]).trim());
					vKycURL = (temp[34] == null ? "" : temp[34]).trim();
				}
				catch (Throwable t) 
				{
					Logger.log("4003 Error in calling getNTBTrackerDtls ", "AUBankIntegrationService.java","getVkycSummary_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
		}
			
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6)); //requestId
		
		try 
		{
			resultMap = auBankIntg.getVkycSummary(remitAPIReqDTO);				
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getVkycSummary ", "AUBankIntegrationService.java","getVkycSummary_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setToken(vKycURL);
				
				String workappsStatus	= (resultMap.get("workappsStatus") == null ? "" : resultMap.get("workappsStatus")).trim();
				String vtStatus			= (resultMap.get("vtStatus") == null ? "" : resultMap.get("vtStatus")).trim();
				String vKycStatus		= (resultMap.get("vKycStatus") == null ? "" : resultMap.get("vKycStatus")).trim();

				remitAPIReqDTO.setVtStatus(vtStatus);
				remitAPIReqDTO.setWorkappsStatus(workappsStatus);
				remitAPIReqDTO.setCallbackType("");
				remitAPIReqDTO.setVkyc_reason("");
				remitAPIReqDTO.setvKycStatus(vKycStatus);			
				
				RemitAPIResponseDTO remitApiDto = updateVkycStatus(remitAPIReqDTO);
				
				if(null != remitApiDto)
				{
					remitAPIResDTO.setMessage(remitApiDto.getMessage() == null ? "" : remitApiDto.getMessage());
					remitAPIResDTO.setUserRefIdInfo(remitApiDto.getUserRefIdInfo() == null ? "" : remitApiDto.getUserRefIdInfo());
					remitAPIResDTO.setStatusFlag(remitApiDto.getStatusFlag() == null ? "" : remitApiDto.getStatusFlag());
					remitAPIResDTO.setErrorMessage(remitApiDto.getErrorMessage() == null ? "" : remitApiDto.getErrorMessage());
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO razorPayOrders(RazorpayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RazorpayIntegrationResponseDTO remitAPIResDTO = new RazorpayIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "razorPayOrders_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setAmount((temp[7] == null ? "" : temp[7]).trim());			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setReceipt(temp[35] == null ? "" : temp[35]);
			remitAPIReqDTO.setCurrency(temp[6] == null ? "" : temp[6]);
			remitAPIReqDTO.setIfsc(temp[192] == null ? "" : temp[192]);
			remitAPIReqDTO.setAccount_number(encDec.decryptString(temp[45] == null ? "" : temp[45]).trim());
			
			String firstName	= encDec.decryptString(temp[160] == null ? "" : temp[160]).trim();
			String middleName	= encDec.decryptString(temp[161] == null ? "" : temp[161]).trim();
			String lastName		= encDec.decryptString(temp[162] == null ? "" : temp[162]).trim();
			
			remitAPIReqDTO.setName((firstName + " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			//Double amount = Double.valueOf(remitAPIReqDTO.getAmount());		
			//amount = amount*100; //convert amount into paisa	
			
			if(null != remitAPIReqDTO.getAmount())
			{
				BigDecimal bigAmount = new BigDecimal(""+(remitAPIReqDTO.getAmount())).setScale(2,0);
				
				if(null != bigAmount)
				{
					BigDecimal amount = bigAmount.multiply(new BigDecimal(100));			
					remitAPIReqDTO.setAmount(""+amount.setScale(0,0));
				}
			}
			
			resultMap = auBankIntg.razorPayOrders(remitAPIReqDTO);				
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling razorPayOrders ", "AUBankIntegrationService.java","razorPayOrders_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("resStatus") == null ? "" : resultMap.get("resStatus")).trim());	
				remitAPIResDTO.setAmount((resultMap.get("amount") == null ? "" : resultMap.get("amount")).trim());	
				remitAPIResDTO.setAmount_due((resultMap.get("amount_due") == null ? "" : resultMap.get("amount_due")).trim());	
				remitAPIResDTO.setAmount_paid((resultMap.get("amount_paid") == null ? "" : resultMap.get("amount_paid")).trim());	
				remitAPIResDTO.setAttempts((resultMap.get("attempts") == null ? "" : resultMap.get("attempts")).trim());	
				remitAPIResDTO.setCreated_at((resultMap.get("created_at") == null ? "" : resultMap.get("created_at")).trim());	
				remitAPIResDTO.setCurrency((resultMap.get("currency") == null ? "" : resultMap.get("currency")).trim());	
				remitAPIResDTO.setEntity((resultMap.get("entity") == null ? "" : resultMap.get("entity")).trim());	
				remitAPIResDTO.setId((resultMap.get("id") == null ? "" : resultMap.get("id")).trim());	
				remitAPIResDTO.setReceipt((resultMap.get("receipt") == null ? "" : resultMap.get("receipt")).trim());
				
				if(!"".equals((resultMap.get("id") == null ? "" : resultMap.get("id")).trim()))
				{
					ArrayList txnData1 = new ArrayList();
					
					txnData1.add(remitAPIReqDTO.getGroupId());
					txnData1.add(remitAPIReqDTO.getRgtn());
					txnData1.add((resultMap.get("id") == null ? "" : resultMap.get("id")).trim());
					txnData1.add("");
					txnData1.add("");
					txnData1.add("");
					
					try
					{
						int updRes = txnQueryCntrl.updateTransactionId(txnData1);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "razorPayOrders_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
					}
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO razorPayGetOrders(RazorpayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RazorpayIntegrationResponseDTO remitAPIResDTO = new RazorpayIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			resultMap = auBankIntg.razorPayGetOrders(remitAPIReqDTO);				
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling razorPayGetOrders ", "AUBankIntegrationService.java","razorPayGetOrders_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("resStatus") == null ? "" : resultMap.get("resStatus")).trim());	
				remitAPIResDTO.setAmount((resultMap.get("amount") == null ? "" : resultMap.get("amount")).trim());	
				remitAPIResDTO.setAmount_due((resultMap.get("amount_due") == null ? "" : resultMap.get("amount_due")).trim());	
				remitAPIResDTO.setAmount_paid((resultMap.get("amount_paid") == null ? "" : resultMap.get("amount_paid")).trim());	
				remitAPIResDTO.setAttempts((resultMap.get("attempts") == null ? "" : resultMap.get("attempts")).trim());	
				remitAPIResDTO.setCreated_at((resultMap.get("created_at") == null ? "" : resultMap.get("created_at")).trim());	
				remitAPIResDTO.setCurrency((resultMap.get("currency") == null ? "" : resultMap.get("currency")).trim());	
				remitAPIResDTO.setEntity((resultMap.get("entity") == null ? "" : resultMap.get("entity")).trim());	
				remitAPIResDTO.setId((resultMap.get("id") == null ? "" : resultMap.get("id")).trim());	
				remitAPIResDTO.setReceipt((resultMap.get("receipt") == null ? "" : resultMap.get("receipt")).trim());
				remitAPIResDTO.setNote((resultMap.get("notes") == null ? "" : resultMap.get("notes")).trim());
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO razorPayRefund(RazorpayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RazorpayIntegrationResponseDTO remitAPIResDTO = new RazorpayIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("amount", "amount", remitAPIReqDTO.getAmount());
		siteValidation.checkSpaceValueEntered("amount", "amount", remitAPIReqDTO.getAmount());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			/*Double amount = Double.valueOf(remitAPIReqDTO.getAmount());		
			amount = amount*100; //convert amount into paisa		
			remitAPIReqDTO.setAmount(""+amount);*/
			
			if(null != remitAPIReqDTO.getAmount())
			{
				BigDecimal bigAmount = new BigDecimal(""+(remitAPIReqDTO.getAmount())).setScale(2,0);
				
				if(null != bigAmount)
				{
					BigDecimal amount = bigAmount.multiply(new BigDecimal(100));			
					remitAPIReqDTO.setAmount(""+amount.setScale(0,0));
				}
			}
			
			String txnStatus = "", txnSubstatus = "";			
			
			TransactionQueriesController txnCntl = new TransactionQueriesController();
			
			try
			{
				ArrayList currstatus = txnCntl.getRgtnStatus(remitAPIReqDTO.getRgtn(), remitAPIReqDTO.getGroupId());
				
				if(null != currstatus && currstatus.size() > -1)
				{
					String [] temp = (String []) currstatus.get(0);
					
					txnStatus = (temp[0] == null ? "" : temp[0]).trim();	
					txnSubstatus = (temp[1] == null ? "" : temp[1]).trim();	
				}			
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getRgtnStatus", "AUBankIntegrationService.java","razorPayRefund_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(!("307".equalsIgnoreCase(txnStatus) && "30701".equalsIgnoreCase(txnSubstatus)))
			{
				ArrayList refundData = new ArrayList();
				 
				refundData.add(remitAPIReqDTO.getRgtn()); //0					
				refundData.add("");				//refundBy	1			
				refundData.add("");				//refundDate 2					
				refundData.add("");	 			//refundUlId 3
				refundData.add("".equals(remitAPIReqDTO.getAmount()) ? "0" : remitAPIReqDTO.getAmount());	 //refundAmt 4
				refundData.add("0");			//totalRefundAmt 5											
				refundData.add("307");			//statusCode 6									
				refundData.add("30701");		//subStatusCode 7											
				refundData.add("1");			//noOfAttempts 8											
				refundData.add(remitAPIReqDTO.getGroupId());	//groupid 9										
				
				try
				{
					int updateResult = txnCntl.updateRefundData(refundData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateRefundData", "AUBankIntegrationService.java","razorPayRefund_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			else
			{
				ArrayList refundData = new ArrayList();
				 
				refundData.add(remitAPIReqDTO.getRgtn()); //0					
				refundData.add("refund");		//refundBy	1			
				refundData.add("");				//refundDate 2					
				refundData.add("");	 			//refundUlId 3
				refundData.add("");				//refundAmt 4
				refundData.add("");				//totalRefundAmt 5											
				refundData.add("");				//statusCode 6									
				refundData.add("");				//subStatusCode 7											
				refundData.add("1");			//noOfAttempts 8											
				refundData.add(remitAPIReqDTO.getGroupId());	//groupid 9	
													
				
				try
				{
					int updateResult = txnCntl.updateRefundData(refundData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateRefundData out", "AUBankIntegrationService.java","razorPayRefund_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			resultMap = auBankIntg.razorPayRefund(remitAPIReqDTO);				
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling razorPayGetOrders ", "AUBankIntegrationService.java","razorPayRefund_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("resStatus") == null ? "" : resultMap.get("resStatus")).trim());	
				remitAPIResDTO.setAmount((resultMap.get("amount") == null ? "" : resultMap.get("amount")).trim());	
				remitAPIResDTO.setAmount_due((resultMap.get("amount_due") == null ? "" : resultMap.get("amount_due")).trim());	
				remitAPIResDTO.setAmount_paid((resultMap.get("amount_paid") == null ? "" : resultMap.get("amount_paid")).trim());	
				remitAPIResDTO.setAttempts((resultMap.get("attempts") == null ? "" : resultMap.get("attempts")).trim());	
				remitAPIResDTO.setCreated_at((resultMap.get("created_at") == null ? "" : resultMap.get("created_at")).trim());	
				remitAPIResDTO.setCurrency((resultMap.get("currency") == null ? "" : resultMap.get("currency")).trim());	
				remitAPIResDTO.setEntity((resultMap.get("entity") == null ? "" : resultMap.get("entity")).trim());	
				remitAPIResDTO.setId((resultMap.get("id") == null ? "" : resultMap.get("id")).trim());	
				remitAPIResDTO.setReceipt((resultMap.get("receipt") == null ? "" : resultMap.get("receipt")).trim());
				remitAPIResDTO.setNote((resultMap.get("notes") == null ? "" : resultMap.get("notes")).trim());
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
			
			if(resultMap.containsKey("refundAuStatus"))
			{
				String refundAuStatus = (resultMap.containsKey("refundAuStatus") ? resultMap.get("refundAuStatus") : "").trim();
				String refundAuSubStatus = (resultMap.containsKey("refundAuSubStatus") ? resultMap.get("refundAuSubStatus") : "").trim();
				
				remitAPIResDTO.setToken((refundAuStatus+"~"+refundAuSubStatus).trim());
			}			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}	
	
	public RemitAPIResponseDTO fetchRazorPayRefundId(RazorpayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RazorpayIntegrationResponseDTO remitAPIResDTO = new RazorpayIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("paymentid", "paymentid", remitAPIReqDTO.getRazorpay_payment_id());
		siteValidation.checkSpaceValueEntered("paymentid", "paymentid", remitAPIReqDTO.getRazorpay_payment_id());
		
		siteValidation.checkMandatoryTxtbox("refundId", "refundId", remitAPIReqDTO.getRazorpay_Refund_id());
		siteValidation.checkSpaceValueEntered("refundId", "refundId", remitAPIReqDTO.getRazorpay_Refund_id());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{			
			resultMap = auBankIntg.fetchRazorPayRefundId(remitAPIReqDTO);				
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling razorPayGetOrders ", "AUBankIntegrationService.java","razorPayRefund_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("recstatus") == null ? "" : resultMap.get("recstatus")).trim());	
				remitAPIResDTO.setAmount((resultMap.get("amount") == null ? "" : resultMap.get("amount")).trim());	
				remitAPIResDTO.setCreated_at((resultMap.get("createdAt") == null ? "" : resultMap.get("createdAt")).trim());	
				remitAPIResDTO.setCurrency((resultMap.get("currency") == null ? "" : resultMap.get("currency")).trim());	
				remitAPIResDTO.setEntity((resultMap.get("entity") == null ? "" : resultMap.get("entity")).trim());	
				remitAPIResDTO.setId((resultMap.get("id") == null ? "" : resultMap.get("id")).trim());	
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("description") == null ? "Something went wrong." : resultMap.get("description"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	
	public RemitAPIResponseDTO razorPayGeneratepaymentLinks(RazorpayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "razorPayOrders_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		Logger.log("remitAPIReqDTO.getAmount()>> "+remitAPIReqDTO.getAmount()+"\n txnData size is: "+txnData.size(), "AUBankIntegrationService.java","razorPayOrders_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			Logger.log("remitAPIReqDTO.getAmount()>> "+remitAPIReqDTO.getAmount()+"\n temp[7] : "+temp[7]+"\n temp[215] : "+temp[215], "AUBankIntegrationService.java","razorPayOrders_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			if("".equals(remitAPIReqDTO.getAmount()))
			{			
			remitAPIReqDTO.setAmount((temp[7] == null ? "" : temp[7]).trim());			
			}
			else
			{
				remitAPIReqDTO.setAmount((temp[215] == null ? "" : temp[215]).trim());						
			}
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setReceipt(temp[35] == null ? "" : temp[35]);
			remitAPIReqDTO.setReference_id(temp[35] == null ? "" : temp[35]);
			remitAPIReqDTO.setCurrency(temp[6] == null ? "" : temp[6]);
			remitAPIReqDTO.setIfsc(temp[192] == null ? "" : temp[192]);
			remitAPIReqDTO.setAccount_number(encDec.decryptString(temp[45] == null ? "" : temp[45]).trim());
			remitAPIReqDTO.setEmail(encDec.decryptString(temp[177] == null ? "" : temp[177]).trim());
			
			String firstName	= encDec.decryptString(temp[160] == null ? "" : temp[160]).trim();
			String middleName	= encDec.decryptString(temp[161] == null ? "" : temp[161]).trim();
			String lastName		= encDec.decryptString(temp[162] == null ? "" : temp[162]).trim();
			String mobile		= encDec.decryptString(temp[193] == null ? "" : temp[193]).trim();
			
			if(!"".equals(mobile) && mobile.indexOf("-") > -1)
				mobile = mobile.replace("-", "");
				
			remitAPIReqDTO.setName((firstName + " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim());
			remitAPIReqDTO.setContact(("+"+mobile).trim());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
				
		try 
		{
		/*	Double amount = Double.valueOf(remitAPIReqDTO.getAmount());		
			amount = amount*100; //convert amount into paisa		
			remitAPIReqDTO.setAmount(""+amount);			
			remitAPIReqDTO.setFirst_min_partial_amount(""+amount);*/
			
			if(null != remitAPIReqDTO.getAmount())
			{
				BigDecimal bigAmount = new BigDecimal(""+(remitAPIReqDTO.getAmount())).setScale(2,0);
				
				if(null != bigAmount)
				{
					BigDecimal amount = bigAmount.multiply(new BigDecimal(100));
					
					remitAPIReqDTO.setAmount(""+amount.setScale(0,0));
					remitAPIReqDTO.setFirst_min_partial_amount(""+amount.setScale(0,0));
				}
			}
			
			resultMap = auBankIntg.razorPayGeneratepaymentLinks(remitAPIReqDTO);				
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling razorPayGetOrders ", "AUBankIntegrationService.java","razorPayGeneratepaymentLinks_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("resStatus") == null ? "" : resultMap.get("resStatus")).trim());	
				remitAPIResDTO.setToken((resultMap.get("short_url") == null ? "" : resultMap.get("short_url")).trim());	
				
				if(!"".equals((resultMap.get("id") == null ? "" : resultMap.get("id")).trim()))
				{
					ArrayList txnData1 = new ArrayList();
					
					txnData1.add(remitAPIReqDTO.getGroupId());
					txnData1.add(remitAPIReqDTO.getRgtn());
					txnData1.add((resultMap.get("id") == null ? "" : resultMap.get("id")).trim());
					txnData1.add("");
					txnData1.add("");
					txnData1.add("");
					
					try
					{
						int updRes = txnQueryCntrl.updateTransactionId(txnData1);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "razorPayGeneratepaymentLinks_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
					}
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO checkCustomerStatus(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		if("BRANCH".equals(remitAPIReqDTO.getChannelId() == null ? "" : remitAPIReqDTO.getChannelId()))
		{
			if("Mobile".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
			{
				siteValidation.checkMandatoryTxtbox("mobileNumber", "mobileNumber", remitAPIReqDTO.getMobileNumber());
				siteValidation.checkSpaceValueEntered("mobileNumber", "mobileNumber", remitAPIReqDTO.getMobileNumber());
			}
			
			if("Pan".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
			{
				siteValidation.checkMandatoryTxtbox("pan", "pan", remitAPIReqDTO.getPan());
				siteValidation.checkSpaceValueEntered("pan", "pan", remitAPIReqDTO.getPan());
			}
			
			if("CIF".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
			{
				siteValidation.checkMandatoryTxtbox("cif", "cif", remitAPIReqDTO.getCustomerId());
				siteValidation.checkSpaceValueEntered("cif", "cif", remitAPIReqDTO.getCustomerId());
			}
		}
		else
		{
			siteValidation.checkMandatoryTxtbox("mobileNumber", "mobileNumber", remitAPIReqDTO.getMobileNumber());
			siteValidation.checkSpaceValueEntered("mobileNumber", "mobileNumber", remitAPIReqDTO.getMobileNumber());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		String ntbId = "", userId = "", mobileNumber = "", aadharVerifyStatus = "", aadharVerifyDate = "", eKycStatus = "", eKycDate = "", vKycStatus = "", vKycDate = "", amLockStatus = "", amLockDate = "", cifCreationStatus = "", cifCreationDate = "", createdBy = "", createdDate = "",updatedBy = "", aadharNumber = "", panNumber = "", addressDetails = "", updatedDate = "", panInoperativeFlag = "", panName = "", panDob = "", panVerifyDate = "", panVerifyStatus = "", eKycExpired = "", vAadharId = "", vt_id = "", channel_ref_no = "", createVkycDate = "", vtStatus = "", workappsStatus = "", callbackType = "", vkyc_reason = "", vkycURL = "", cifCreationFlag = "", assignedBranchJson = "", solId = "", noOfTransactions = "";
				
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

		ArrayList apiData = new ArrayList();
		ArrayList userData = new ArrayList();
		
		RGUserController rgCntrl = new RGUserController();
		
		userData.add(remitAPIReqDTO.getGroupId());
		
		if("BRANCH".equals(remitAPIReqDTO.getChannelId() == null ? "" : remitAPIReqDTO.getChannelId()))
		{
			if("Mobile".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
				userData.add(encDec.encryptE(remitAPIReqDTO.getMobileNumber().trim().toUpperCase()));
			else if("Pan".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
				userData.add(encDec.encryptE(remitAPIReqDTO.getPan().trim().toUpperCase()));
			else if("CIF".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
				userData.add(remitAPIReqDTO.getCustomerId().trim());
			
			userData.add((remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()).trim());
		}
		else
		{
			userData.add(encDec.encryptE(remitAPIReqDTO.getMobileNumber().trim().toUpperCase()));
			userData.add("");
		}
		
		try
		{
			apiData = rgCntrl.getNTBTrackerDtls(userData); 
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling method getNTBTrackerDtls ", "AUBankIntegrationService.java","checkCustomerStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != apiData && apiData.size() > 0)
		{
			try
			{
				String [] temp = (String []) apiData.get(0);
				
				ntbId 				= (temp[0] == null ? "" : temp[0]).trim();
				userId 				= (temp[1] == null ? "" : temp[1]).trim();
				mobileNumber 		= (temp[2] == null ? "" : temp[2]).trim();
				aadharVerifyStatus 	= (temp[3] == null ? "" : temp[3]).trim();
				aadharVerifyDate 	= (temp[4] == null ? "" : temp[4]).trim();
				eKycStatus 			= (temp[5] == null ? "" : temp[5]).trim();
				eKycDate 			= (temp[6] == null ? "" : temp[6]).trim();
				vKycStatus 			= (temp[7] == null ? "" : temp[7]).trim();
				vKycDate 			= (temp[8] == null ? "" : temp[8]).trim();
				amLockStatus 		= (temp[9] == null ? "" : temp[9]).trim();
				amLockDate 			= (temp[10] == null ? "" : temp[10]).trim();
				cifCreationStatus 	= (temp[11] == null ? "" : temp[11]).trim();
				cifCreationDate 	= (temp[12] == null ? "" : temp[12]).trim();
				createdBy 			= (temp[13] == null ? "" : temp[13]).trim();
				createdDate 		= (temp[14] == null ? "" : temp[14]).trim();
				updatedBy 			= (temp[15] == null ? "" : temp[15]).trim();
				updatedDate 		= (temp[16] == null ? "" : temp[16]).trim();
				aadharNumber 		= (temp[17] == null ? "" : temp[17]).trim();
				panNumber 			= (temp[18] == null ? "" : temp[18]).trim();
				addressDetails 		= (temp[19] == null ? "" : temp[19]).trim();
				panInoperativeFlag 	= (temp[20] == null ? "" : temp[20]).trim();
				panName 			= (temp[21] == null ? "" : temp[21]).trim();
				panDob 				= (temp[22] == null ? "" : temp[22]).trim();
				panVerifyStatus 	= (temp[23] == null ? "" : temp[23]).trim();
				panVerifyDate 		= (temp[24] == null ? "" : temp[24]).trim();
				eKycExpired 		= (temp[25] == null ? "" : temp[25]).trim();
				vAadharId 			= (temp[26] == null ? "" : temp[26]).trim();
				vt_id 				= (temp[27] == null ? "" : temp[27]).trim();
				channel_ref_no 		= (temp[28] == null ? "" : temp[28]).trim();
				createVkycDate 		= (temp[29] == null ? "" : temp[29]).trim();
				vtStatus 			= (temp[30] == null ? "" : temp[30]).trim();
				workappsStatus 		= (temp[31] == null ? "" : temp[31]).trim();
				callbackType 		= (temp[32] == null ? "" : temp[32]).trim();
				vkyc_reason 		= (temp[33] == null ? "" : temp[33]).trim();				
				vkycURL 			= (temp[34] == null ? "" : temp[34]).trim();				
				cifCreationFlag		= (temp[35] == null ? "" : temp[35]).trim();
				solId 				= (temp[36] == null ? "" : temp[36]).trim();
		        assignedBranchJson 	= (temp[37] == null ? "" : temp[37]).trim();
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in getNTBIntegrationDtls ", "AUBankIntegrationService.java","checkCustomerStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		else
		{
			int insResult = -1;
			
			try
			{
				insResult = rgCntrl.insertNTBTrackerDtls(userData); 
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in calling insertNTBTrackerDtls ", "AUBankIntegrationService.java","checkCustomerStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(insResult > 0)
			{
				ntbId = ""+insResult;
				mobileNumber = remitAPIReqDTO.getMobileNumber();
			}
		}
		
		String aadharVeriedinHours = "", eKycinHours = "", vKycinHours = "", amLockInHours = "", cifCreationInHours = "", panVerifiedInHours = "", aadharVeriedinMins = "", eKycinMins = "", vKycinMins = "", amLockInMins = "", cifCreationInMins = "", panVerifiedInMins = "", createVkycInHours = "", createVkycInMins = "";
		
		try 
		{
			if(null != aadharVerifyDate && !"".equals(aadharVerifyDate))
				aadharVeriedinHours = getTimeDifferece_hour(remitAPIReqDTO.getGroupId(),aadharVerifyDate);

			if(null != eKycDate && !"".equals(eKycDate))
				eKycinHours = getTimeDifferece_hour(remitAPIReqDTO.getGroupId(),eKycDate);

			if(null != vKycDate && !"".equals(vKycDate))
				vKycinHours = getTimeDifferece_hour(remitAPIReqDTO.getGroupId(),vKycDate);

			if(null != amLockDate && !"".equals(amLockDate))
				amLockInHours = getTimeDifferece_hour(remitAPIReqDTO.getGroupId(),amLockDate);

			if(null != cifCreationDate && !"".equals(cifCreationDate))
				cifCreationInHours = getTimeDifferece_hour(remitAPIReqDTO.getGroupId(),cifCreationDate);
			
			if(null != panVerifyDate && !"".equals(panVerifyDate))
				panVerifiedInHours = getTimeDifferece_hour(remitAPIReqDTO.getGroupId(),panVerifyDate);
			
			if(null != createVkycDate && !"".equals(createVkycDate))
				createVkycInHours = getTimeDifferece_hour(remitAPIReqDTO.getGroupId(),createVkycDate);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getTimeDifferece_hour ", "AUBankIntegrationService.java","checkCustomerStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(!"".equals(aadharVeriedinHours) && aadharVeriedinHours.indexOf("~") > -1)
		{
			aadharVeriedinMins = aadharVeriedinHours.split("~",-1)[1];
			aadharVeriedinHours = aadharVeriedinHours.split("~",-1)[0];
		}
		
		if(!"".equals(eKycinHours) && eKycinHours.indexOf("~") > -1)
		{
			eKycinMins = eKycinHours.split("~",-1)[1];			
			eKycinHours = eKycinHours.split("~",-1)[0];
		}
		
		if(!"".equals(vKycinHours) && vKycinHours.indexOf("~") > -1)
		{
			vKycinMins = vKycinHours.split("~",-1)[1];
			vKycinHours = vKycinHours.split("~",-1)[0];
		}
		
		if(!"".equals(amLockInHours) && amLockInHours.indexOf("~") > -1)
		{
			amLockInMins = amLockInHours.split("~",-1)[1];
			amLockInHours = amLockInHours.split("~",-1)[0];
		}
		
		if(!"".equals(cifCreationInHours) && cifCreationInHours.indexOf("~") > -1)
		{
			cifCreationInMins = cifCreationInHours.split("~",-1)[1];
			cifCreationInHours = cifCreationInHours.split("~",-1)[0];
		}
		
		if(!"".equals(panVerifiedInHours) && panVerifiedInHours.indexOf("~") > -1)
		{
			panVerifiedInMins = panVerifiedInHours.split("~",-1)[1];
			panVerifiedInHours = panVerifiedInHours.split("~",-1)[0];
		}
		
		if(!"".equals(createVkycInHours) && createVkycInHours.indexOf("~") > -1)
		{
			createVkycInMins = createVkycInHours.split("~",-1)[1];
			createVkycInHours = createVkycInHours.split("~",-1)[0];
		}
		
		apiData = new ArrayList();
		
		if(null != ntbId && !"".equals(ntbId))
		{
			IntegrationsController intCntrl = new IntegrationsController();
			
			userData = new ArrayList();
			
			userData.add(remitAPIReqDTO.getGroupId());
			userData.add("customerDetail");
			userData.add(ntbId);
			
			try
			{
				apiData = intCntrl.getNTBIntegrationDtls(userData); 
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","checkCustomerStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		Map<String, String> data = new HashMap<String, String>();				
					
		if(null != apiData && apiData.size() > 0)
		{
			for(int i=0; i < apiData.size(); i++)
			{
				try
				{
					String [] temp = (String []) apiData.get(0);
					
					remitAPIReqDTO.setUserId((temp[52] == null ? "" : temp[52]).trim());
					
					data.put("userId", temp[52] == null ? "" : temp[52]);
					data.put("loginId", temp[53] == null ? "" : temp[53]);
					data.put("gender", temp[0] == null ? "" : temp[0]);			
					data.put("salutation", temp[1] == null ? "" : temp[1]);
					data.put("firstName", encDec.decryptString(temp[2] == null ? "" : temp[2]));
					data.put("middleName", encDec.decryptString(temp[3] == null ? "" : temp[3]));
					data.put("lastName", encDec.decryptString(temp[4] == null ? "" : temp[4]));
					data.put("dob", encDec.decryptString(temp[5] == null ? "" : temp[5]));
					data.put("countryCode", temp[7] == null ? "" : temp[7]);
					data.put("occupationCode", temp[63] == null ? "" : temp[63]);
					data.put("mobile",encDec.decryptString(temp[13] == null ? "" : temp[13]));
					data.put("emailId", encDec.decryptString(temp[14] == null ? "" : temp[14]));
					data.put("address1", encDec.decryptString(temp[21] == null ? "" : temp[21]));
					data.put("address2", encDec.decryptString(temp[22] == null ? "" : temp[22]));
					data.put("city", temp[23] == null ? "" : temp[23]);
					data.put("state", temp[24] == null ? "" : temp[24]);
					data.put("zip", temp[26] == null ? "" : temp[26]);
					data.put("cif", temp[46] == null ? "" : temp[46]);
					data.put("aadharNumber", encDec.decryptString((temp[5] == null ? "" : temp[5]).trim()));
					data.put("aadharInsertToken", temp[47] == null ? "" : temp[47]);
					data.put("uniqueIdentifierType", temp[48] == null ? "" : temp[48]);
					data.put("uniqueIdentifierValue", encDec.decryptString(temp[49] == null ? "" : temp[49]));	
					data.put("fathersName", temp[54] == null ? "" : temp[54]);
					data.put("MartialStatus", temp[55] == null ? "" : temp[55]);
					data.put("mothersName", temp[56] == null ? "" : temp[56]);
					data.put("mothersMiadenName", temp[57] == null ? "" : temp[57]);					
					data.put("employmnetStatus", temp[58] == null ? "" : temp[58]);
					data.put("designation", temp[59] == null ? "" : temp[59]);
					data.put("typeOfCompany", temp[45] == null ? "" : temp[45]);
					data.put("commAddress1", encDec.decryptString(temp[15] == null ? "" : temp[15]));
					data.put("commAddress2", encDec.decryptString(temp[16] == null ? "" : temp[16]));
					data.put("commCity", temp[17] == null ? "" : temp[17]);
					data.put("commState", temp[18] == null ? "" : temp[18]);
					data.put("commZip", temp[20] == null ? "" : temp[20]);
					data.put("sourceOfFund", temp[60] == null ? "" : temp[60]);
					data.put("sourceOfFund_other", temp[66] == null ? "" : temp[66]);
					data.put("income", temp[61] == null ? "" : temp[61]);
					data.put("education", temp[62] == null ? "" : temp[62]);
				}
				catch (Throwable t) 
				{
					Logger.log("4003 Error in getting data ", "AUBankIntegrationService.java", "checkCustomerStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}

			//generate dynamic application id in each request
			String aadharInsertToken = (""+new SecureRandom().nextInt()).replace("-", "")+new SimpleDateFormat("ssSSS").format(new Date()).trim().replaceAll("\\s+", "");			
			RGUserController rgUser = new RGUserController();
			
			String groupId = "'"+remitAPIReqDTO.getGroupId()+"'";
			String userId1 = "'"+remitAPIReqDTO.getUserId()+"'";
			
			try
			{
				int updRes = rgUser.updateSenderStatus(remitAPIReqDTO.getGroupId(), aadharInsertToken.trim(), groupId,userId1);
				
				if(updRes > -1)
					data.put("aadharInsertToken", aadharInsertToken.trim());
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling updateSenderStatus ", "AUBankIntegrationService.java","checkCustomerStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}

		if(null != remitAPIReqDTO.getUserId() && !"".equals(remitAPIReqDTO.getUserId()))
		{
			TransactionQueriesController txnQryCntl = new TransactionQueriesController();
			
			int noOfrgtn = txnQryCntl.getProcessedTransactionCount(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getUserId(),-1,-1);
			noOfTransactions = ""+noOfrgtn;
		}
		
		if("Y".equalsIgnoreCase(eKycStatus) && ("N".equalsIgnoreCase(vKycStatus) || "".equals(vKycStatus)) && !"".equals(eKycinMins == null ? "" : eKycinMins)) 
		{
			if(Double.valueOf(eKycinMins) > 4320) 
			{
				if(null != ntbId && !"".equals(ntbId)) 
				{
					try 
					{
						RGUserController rgcntrl = new RGUserController();

						ArrayList userData1 = new ArrayList();

						userData1.add(remitAPIReqDTO.getGroupId());
						userData1.add(ntbId);
						userData1.add("renewFlags");

						int updRes = rgcntrl.updateNTBTrackerDtls(userData1);
						
						if(updRes > -1)
						{
							eKycStatus = "N";
							vKycStatus = "N";
							aadharVerifyStatus = "N";
							amLockStatus = "N";
							cifCreationStatus = "N";
							panVerifyStatus = "N";
							eKycExpired = "Y";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java", "checkCustomerStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
			}
		}

		data.put("ntbId", ntbId);
		data.put("mobileNumber", encDec.decryptString(mobileNumber));
		data.put("aadharVerifyStatus", aadharVerifyStatus);
		data.put("aadharVerifyDate", aadharVerifyDate);
		data.put("aadharVerifyDiffInHours", aadharVeriedinHours);
		data.put("eKycStatus", eKycStatus);
		data.put("eKycDate", eKycDate);
		data.put("eKycDiffInHours", eKycinHours);
		data.put("vKycStatus", vKycStatus);
		data.put("vKycDate", vKycDate);
		data.put("vKycDiffInHours", vKycinHours);
		data.put("amLockStatus", amLockStatus);
		data.put("amLockDate", amLockDate);
		data.put("amlockDiffInHours", amLockInHours);
		data.put("cifCreationStatus", cifCreationStatus);
		data.put("cifCreationDate", cifCreationDate);
		data.put("cifCreationDiffInHours", cifCreationInHours);
		data.put("createdBy", createdBy);
		data.put("createdDate", createdDate);
		data.put("updatedBy", updatedBy);
		data.put("updatedDate", updatedDate);
		data.put("aadharNumber", encDec.decryptString(aadharNumber));
		data.put("panNumber", encDec.decryptString(panNumber));
		data.put("addressDetails", addressDetails);
		data.put("panVerifyStatus", panVerifyStatus);
		data.put("panVerifyDate", panVerifyDate);
		data.put("panVerifiedInHours", panVerifiedInHours);
		data.put("panInoperativeFlag", panInoperativeFlag);
		data.put("panName", encDec.decryptString(panName));
		data.put("panDob", encDec.decryptString(panDob));
		data.put("aadharVeriedinMins", aadharVeriedinMins);
		data.put("eKycinMins", eKycinMins);
		data.put("vKycinMins", vKycinMins);
		data.put("cifCreationInMins", cifCreationInMins);
		data.put("amLockInMins", amLockInMins);
		data.put("panVerifiedInMins", panVerifiedInMins);
		data.put("eKycExpired", eKycExpired);
		data.put("vAadharId", vAadharId);
		data.put("vt_id", vt_id);
		data.put("channel_ref_no", channel_ref_no);
		data.put("createVkycDate", createVkycDate);
		data.put("vtStatus", vtStatus);
		data.put("workappsStatus", workappsStatus);
		data.put("callbackType", callbackType);
		data.put("vkyc_reason", vkyc_reason);
		data.put("vkycURL", vkycURL);
		data.put("createVkycInHours", createVkycInHours);
		data.put("createVkycInMins", createVkycInMins);
		data.put("cifCreationFlag_popup", cifCreationFlag);
		data.put("noOfTransactions", noOfTransactions);
		data.put("solId", solId);
		data.put("assignedBranch", assignedBranchJson);
		
		ArrayList<Map<String,String>> dataList = new ArrayList<>();
		dataList.add(data);
		
		if(!"".equals(ntbId))
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setResponseData(dataList);
		}
		else
		{
			remitAPIResDTO.setStatus("F");
		}
		
		return remitAPIResDTO;
	}
	
	String getTimeDifferece_hour(String groupId, String kycDate)
	{
		long difference_In_Hours = -1;
		long difference_In_Mins = -1;
		
		try
		{
			if(!"".equals(kycDate))
			{
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ENGLISH);
				sdf.setTimeZone(TimeZone.getTimeZone("IST"));
				
				Date currentdate1	= new Date();
				String currentDate	= sdf.format(currentdate1);	
			
				Date date1 = sdf.parse(kycDate);
				Date date2 = sdf.parse(currentDate);
				
				long getDiff = date2.getTime() - date1.getTime();
		
				difference_In_Hours = (getDiff / (60*60*1000));
				difference_In_Mins = (getDiff / (60*1000));
			}
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in getting diff in hours ", "AUBankIntegrationService.java","AUBankIntegrationService", t, Logger.CRITICAL, groupId);
		}
		
		return ""+difference_In_Hours+"~"+difference_In_Mins;
	}

	public RemitAPIResponseDTO createVkyc(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList userData = new ArrayList();
		ArrayList apiData = new ArrayList();
		IntegrationsController intCntrl = new IntegrationsController();
		String encPhoto = "";
		
		userData.add(remitAPIReqDTO.getGroupId());
		userData.add("userId");
		userData.add(remitAPIReqDTO.getUserId());
		
		try
		{
			apiData = intCntrl.getNTBIntegrationDtls(userData); 
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","createVkyc_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> data = new HashMap<String, String>();				
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();		
		Map<String, String> resultMap = new HashMap<String, String>();	
		
		if(null != apiData && apiData.size() > 0)
		{
			for(int i=0; i < apiData.size(); i++)
			{
				try
				{
					String [] temp = (String []) apiData.get(0);
					
					String mobile = encDec.decryptString(temp[13] == null ? "" : temp[13]).trim();
					
					if(!"".equals(mobile == null ? "" : mobile) && mobile.indexOf("-") > -1)
						mobile = mobile.split("-",-1)[1];
					
					String firstName	= encDec.decryptString(temp[2] == null ? "" : temp[2]).trim();
					String middleName	= encDec.decryptString(temp[3] == null ? "" : temp[3]).trim();
					String lastName		= encDec.decryptString(temp[4] == null ? "" : temp[4]).trim();
					
					remitAPIReqDTO.setName((firstName + " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim());				
					remitAPIReqDTO.setMobileNumber(mobile);
					remitAPIReqDTO.setPan(encDec.decryptString(temp[49] == null ? "" : temp[49]).trim());
					remitAPIReqDTO.setDateOfBirth(encDec.decryptString(temp[5] == null ? "" : temp[5]).trim());
					
					String address = encDec.decryptString(temp[21] == null ? "" : temp[21]).trim();
					address = (address + " " + encDec.decryptString(temp[22] == null ? "" : temp[22]).trim()).replaceAll("\\s+", " ").trim();
					String line1 = "", line2 = "", line3 = "";
							    
					if(address.length() > 35)
					{
						line2 = (address.substring(35,address.length())).trim();
						line1 = (address.trim().substring(0,35)).trim();
					}
					
					if(line2.length() > 35)
					{
						line3 = (line2.substring(35,line2.length())).trim();
						line2 = (line2.substring(0,35)).trim();
					}
					
					if(line3.length() > 35)
					{
						line3 = (line3.substring(0,35)).trim();
					}
					
					if("".equals(line1 == null ? "" : line1))
						line1 = address;
					
					remitAPIReqDTO.setLine1(line1);
					remitAPIReqDTO.setLine2(line2);
					remitAPIReqDTO.setLine3(line3);
					remitAPIReqDTO.setFatherName((temp[54] == null ? "" : temp[54]).trim());
					remitAPIReqDTO.setMiddleName((temp[56] == null ? "" : temp[56]).trim()); //mothers name
					remitAPIReqDTO.setState(encDec.decryptString(temp[24] == null ? "" : temp[24]).trim());
					remitAPIReqDTO.setCity(encDec.decryptString(temp[23] == null ? "" : temp[23]).trim());
					remitAPIReqDTO.setEmail(encDec.decryptString(temp[14] == null ? "" : temp[14]).trim());
					remitAPIReqDTO.setZip((temp[26] == null ? "" : temp[26]).trim());
					
					encPhoto = (temp[65] == null ? "" : temp[65]).trim();
				}
				catch (Throwable t) 
				{
					Logger.log("4003 Error in calling getNTBIntegrationDtls ", "AUBankIntegrationService.java","createVkyc_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			//read aadhar image from server
			if(null != encPhoto && !"".equals(encPhoto))
			{
				byte[] rawData = null;
				
				try 
				{
					rawData = getRawBytesFromFile(encPhoto, remitAPIReqDTO.getGroupId()); 
					
					String encImgstr = java.util.Base64.getEncoder().encodeToString(rawData);
					
					if(null != encImgstr && !"".equals(encImgstr))					
						remitAPIReqDTO.setIdentification_id_1(encImgstr); //encPhoto       
				} 
				catch (Throwable t) 
				{
					Logger.log("4003 Error in calling getRawBytesFromFile ", "AUBankIntegrationService.java","createVkyc_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}				
			}
			
			AUBankIntegration auBankIntg = new AUBankIntegration();
			
			remitAPIReqDTO.setReq_requestId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6)); //requestId
			
			Date newD = new Date();			
			String currD ="FABL_" + (""+new SecureRandom().nextInt()).replace("-", "").substring(0, 4) +"_"+ new SimpleDateFormat("yyyyMMddHHmmssSSS", Locale.ENGLISH).format(newD);
			String transmission_datetime = ""+new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ENGLISH).format(newD);
						
			remitAPIReqDTO.setReq_channel(currD);
			remitAPIReqDTO.setTransmission_datetime(transmission_datetime);
			
			try 
			{
				resultMap = auBankIntg.createVkyc(remitAPIReqDTO);				
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling createVkyc ", "AUBankIntegrationService.java","createVkyc_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("message") == null ? "" : resultMap.get("message")).trim());			
				remitAPIResDTO.setToken((resultMap.get("redirectUrl") == null ? "" : resultMap.get("redirectUrl")).trim());		
				
				String vtId = (resultMap.get("vtId") == null ? "" : resultMap.get("vtId")).trim();
				
				try 
				{
					RGUserController rgcntrl = new RGUserController();

					ArrayList userData1 = new ArrayList();

					userData1.add(remitAPIReqDTO.getGroupId());
					userData1.add(remitAPIReqDTO.getUserId());
					userData1.add("createVKYC");
					userData1.add((vtId == null ? "" : vtId).trim());
					userData1.add((remitAPIReqDTO.getReq_channel() == null ? "" : remitAPIReqDTO.getReq_channel()).trim());
					userData1.add((resultMap.get("redirectUrl") == null ? "" : resultMap.get("redirectUrl")).trim());

					int updRes = rgcntrl.updateNTBTrackerDtls(userData1);
				} 
				catch (Throwable t) 
				{
					Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java", "createVkyc_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO updateVkycStatus(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("client_ref_number", "client_ref_number", remitAPIReqDTO.getClient_ref_number());
		siteValidation.checkSpaceValueEntered("client_ref_number", "client_ref_number", remitAPIReqDTO.getClient_ref_number());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		int updRes = -1;
		ArrayList userData = new ArrayList();		
		RGUserController rgcntrl = new RGUserController();

		String nextAction = "";
		String vtStatus = (remitAPIReqDTO.getVtStatus() == null ? "" : remitAPIReqDTO.getVtStatus()).trim();
		String workappsStatus = (remitAPIReqDTO.getWorkappsStatus() == null ? "" : remitAPIReqDTO.getWorkappsStatus()).trim();
		
		Logger.log("vkycId : " + remitAPIReqDTO.getClient_ref_number() + " : vtStatus :: " + vtStatus + " :: workappsStatus : " + workappsStatus, "AUBankIntegrationService.java","updateVkycStatus_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		if(("CLOSED".equalsIgnoreCase(vtStatus) && ("Approved".equalsIgnoreCase(workappsStatus) || "Suceess".equalsIgnoreCase(workappsStatus))))
		{
			rgcntrl = new RGUserController();
			userData = new ArrayList();
			ArrayList apiData = new ArrayList();
			
			userData.add(remitAPIReqDTO.getGroupId());
			userData.add(remitAPIReqDTO.getClient_ref_number());
			userData.add("vkyc_Data");
		
			try
			{
				apiData = rgcntrl.getNTBTrackerDtls(userData); 
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in calling method getNTBTrackerDtls ", "AUBankIntegrationService.java","updateVkycStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			String amLockStatus = "", cifCreationStatus = "", userId = "";
			
			if(null != apiData && apiData.size() > 0)
			{
				String [] temp = (String []) apiData.get(0);
				
				remitAPIReqDTO.setUserId((temp[1] == null ? "" : temp[1]).trim());
				remitAPIReqDTO.setInoperativePan((temp[20] == null ? "" : temp[20]).trim());
				remitAPIReqDTO.setTrackerId((temp[0] == null ? "" : temp[0]).trim());
				amLockStatus = (temp[9] == null ? "" : temp[9]).trim();
				cifCreationStatus = (temp[11] == null ? "" : temp[11]).trim();
				userId = (temp[1] == null ? "" : temp[1]).trim();
			}
			
			try
			{								
				RemitAPIResponseDTO remitDTO = new RemitAPIResponseDTO();
				Boolean amlockSucc = false;
				
				if(!"".equals(amLockStatus == null ? "" : amLockStatus) && ("Approved".equalsIgnoreCase(amLockStatus) || "No Match".equalsIgnoreCase(amLockStatus)))
				{
					remitDTO.setStatus("S");
					remitDTO.setMessage(amLockStatus);
					amlockSucc = true;
				}
				else
				{
					//call amlock api
					remitDTO = amlock(remitAPIReqDTO);
					
					if(null != remitDTO && "S".equalsIgnoreCase(remitDTO.getStatus() == null ? "" : remitDTO.getStatus()) && "Approved".equalsIgnoreCase(remitDTO.getMessage() == null ? "" : remitDTO.getMessage()))
						amlockSucc = true;
				}
				
				Logger.log("amlockSucc : " + amlockSucc + " : cifCreationStatus :: " + cifCreationStatus + " :: for userid : " + remitAPIReqDTO.getUserId(), "AUBankIntegrationService.java","updateVkycStatus_service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(amlockSucc && !"Y".equalsIgnoreCase(cifCreationStatus == null ? "" : cifCreationStatus))
				{
					//call cif creation					
					RemitAPIResponseDTO remitDTO1 = createUserCif(remitAPIReqDTO);
					
					if(null != remitDTO1 && "S".equalsIgnoreCase(remitDTO1.getStatus() == null ? "" : remitDTO1.getStatus()) && !"".equals(remitDTO1.getUserRefIdInfo() == null ? "" : remitDTO1.getUserRefIdInfo()))
					{
						nextAction = "SUCCESS";
						remitAPIResDTO.setUserRefIdInfo(remitDTO1.getUserRefIdInfo() == null ? "" : remitDTO1.getUserRefIdInfo());
					}
					else
					{
						nextAction = "CIF_CREATION_FAILED";
						remitAPIResDTO.setErrorMessage(remitDTO.getErrorMessage() == null ? "" : remitDTO.getErrorMessage());
					}
				}
				else
				{
					if("Y".equalsIgnoreCase(cifCreationStatus == null ? "" : cifCreationStatus))
					{
						nextAction = "SUCCESS";
						remitAPIResDTO.setUserRefIdInfo("");
					}
					else
					{
						nextAction = "AMLOCK_FAILED";
						remitAPIResDTO.setErrorMessage(remitDTO.getMessage() == null ? "" : remitDTO.getMessage());
						remitAPIResDTO.setStatusFlag(remitDTO.getStatusFlag() == null ? "" : remitDTO.getStatusFlag());
					}
				}				
			}
			catch (Throwable t) 
			{
				Logger.log("4003 Error in calling method amlock cifcreation ", "AUBankIntegrationService.java","updateVkycStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			//This means that VKYC is completed successfully and system will call AML and CIF creation
		}
		
		if(("WIP".equalsIgnoreCase(vtStatus) && "Unable".equalsIgnoreCase(workappsStatus)) || ("Close".equalsIgnoreCase(vtStatus) && "Rejected".equalsIgnoreCase(workappsStatus)) || ("WIP".equalsIgnoreCase(vtStatus) && "Reopen".equalsIgnoreCase(workappsStatus)))
		{
			//Customers vKYC is still in process, and customer has not been redirected on redirect URL. Customer can retry on videobox portal or Fable should give the retry button with same VT_ID and call create VT again.
			nextAction = "RETRY_VKYC";
		}
		
		if(("CLOSED".equalsIgnoreCase(vtStatus) && ("NotApproved".equalsIgnoreCase(workappsStatus) || "Rejected".equalsIgnoreCase(workappsStatus))) || ("Close".equalsIgnoreCase(vtStatus) && "Not Approve".equalsIgnoreCase(workappsStatus)))
		{
			//Customer will land on redirect URL of Fable. System will show message to customer Please visit nearest branch.
			nextAction = "REJECTED_VKYC";
		}

		if(("WIP".equalsIgnoreCase(vtStatus) && "Success".equalsIgnoreCase(workappsStatus)) || ("WIP".equalsIgnoreCase(vtStatus) && "Successful".equalsIgnoreCase(workappsStatus)) || ("WIP".equalsIgnoreCase(vtStatus) && "AuditorAssigned".equalsIgnoreCase(workappsStatus)) || ("WIP".equalsIgnoreCase(vtStatus) && "AuditorReady".equalsIgnoreCase(workappsStatus)))
		 {
			//Customer lands on the Send Money page.
			nextAction = "LANDS_ON_SENDMONEY";
		 }
		 
		userData = new ArrayList();
		
		userData.add(remitAPIReqDTO.getGroupId());
		userData.add(remitAPIReqDTO.getClient_ref_number() == null ? "" : remitAPIReqDTO.getClient_ref_number());
		userData.add("update_vkyc");		
		userData.add(remitAPIReqDTO.getVtStatus() == null ? "" : remitAPIReqDTO.getVtStatus());
		userData.add(remitAPIReqDTO.getWorkappsStatus() == null ? "" : remitAPIReqDTO.getWorkappsStatus());
		userData.add(remitAPIReqDTO.getCallbackType() == null ? "" : remitAPIReqDTO.getCallbackType());
		userData.add(remitAPIReqDTO.getVkyc_reason() == null ? "" : remitAPIReqDTO.getVkyc_reason());
		userData.add(nextAction);
		
		try 
		{
			updRes = rgcntrl.updateNTBTrackerDtls(userData);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java", "updateVkycStatus_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
			
		if(updRes > -1)
		{			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(nextAction);
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Data not updated.");
		}
		
		return remitAPIResDTO;
	}

	public UserDataListResponseDTO searchIfscDetails(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable 
	{
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("ifscCode", "ifscCode", remitAPIReqDTO.getIfscCode());
		siteValidation.checkSpaceValueEntered("ifscCode", "ifscCode", remitAPIReqDTO.getIfscCode());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
		String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
		
		String referenceNo = timeStamp+uuid;
		
		remitAPIReqDTO.setReq_requestId(referenceNo);
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.findIfsc(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling aadharGenerateOTP ", "AUBankIntegrationService.java","searchIfscDetails_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				
				String returnRes = (resultMap.get("returnRes") == null ? "" : resultMap.get("returnRes")).trim();
				
				if(!"".equals(returnRes))
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(returnRes);			
						tempRespMap = trjsonp.readJSONRequestData(reqData);
												
						String AUIFSCSearchDTO = ((String)tempRespMap.get("AUIFSCSearchDTO") == null ? "" : (String)tempRespMap.get("AUIFSCSearchDTO"));
						
						if(!"".equals(AUIFSCSearchDTO) && AUIFSCSearchDTO.startsWith("["))
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(AUIFSCSearchDTO);
																						
							for (int i=0; i<arrJson.length(); i++) //arrJson.length()
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
	
								Map<String, String> userMap = new HashMap<String, String>();				
	
								userMap.put("sneft", jsonProductObject.has("sneft") ? (String)jsonProductObject.get("sneft") : "");
								userMap.put("branchCity", jsonProductObject.has("branchCity") ? (String)jsonProductObject.get("branchCity") : "");
								userMap.put("branchState", jsonProductObject.has("branchState") ? (String)jsonProductObject.get("branchState") : "");
								userMap.put("errorMessage", jsonProductObject.has("errorMessage") ? (String)jsonProductObject.get("errorMessage") : "");
								userMap.put("branchAddress", jsonProductObject.has("branchAddress") ? (String)jsonProductObject.get("branchAddress") : "");
								userMap.put("branchName", jsonProductObject.has("branchName") ? (String)jsonProductObject.get("branchName") : "");
								userMap.put("errorCode", jsonProductObject.has("errorCode") ? (String)jsonProductObject.get("errorCode") : "");
								userMap.put("bankName", jsonProductObject.has("bankName") ? (String)jsonProductObject.get("bankName") : "");
								userMap.put("srtgs", jsonProductObject.has("srtgs") ? (String)jsonProductObject.get("srtgs") : "");
								userMap.put("ifscCode", jsonProductObject.has("ifscCode") ? (String)jsonProductObject.get("ifscCode") : "");
								userMap.put("simps", jsonProductObject.has("simps") ? (String)jsonProductObject.get("simps") : "");
								
								userList.add(userMap);			                	
							}
						}
					}
					catch(Throwable t)
					{	
						Logger.log("4003 Error while parsing returnRes : " + returnRes, "AUBankIntegrationService.java","searchIfscDetails_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				remitAPIResDTO.setResponseData(userList);
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}	

	public RemitAPIResponseDTO updateNtbDetails(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("userId", "userId", remitAPIReqDTO.getUserId());
		siteValidation.checkSpaceValueEntered("userId", "userId", remitAPIReqDTO.getUserId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		int updRes = -1;
		ArrayList userData = new ArrayList();		
		RGUserController rgcntrl = new RGUserController();

		userData.add(remitAPIReqDTO.getGroupId());
		userData.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
		userData.add("update_cif_status");		
		userData.add(remitAPIReqDTO.getCifStatus() == null ? "" : remitAPIReqDTO.getCifStatus());
		
		try 
		{
			updRes = rgcntrl.updateNTBTrackerDtls(userData);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java", "updateNtbDetails_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
			
		if(updRes > -1)
		{			
			remitAPIResDTO.setStatus("S");
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Data not updated.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO updateRazorPayDetails(RazorpayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		
		siteValidation.checkMandatoryTxtbox("razorpay_payment_id", "razorpay_payment_id", remitAPIReqDTO.getRazorpay_payment_id());
		siteValidation.checkSpaceValueEntered("razorpay_payment_id", "razorpay_payment_id", remitAPIReqDTO.getRazorpay_payment_id());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		int updRes = -1;
			
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();

		ArrayList txnData1 = new ArrayList();
		
		txnData1.add(remitAPIReqDTO.getGroupId());	//0
		txnData1.add(remitAPIReqDTO.getRgtn());		//1
		txnData1.add("");							//2
		txnData1.add((remitAPIReqDTO.getRazorpay_payment_id() == null ? "" : remitAPIReqDTO.getRazorpay_payment_id()).trim()); //partnerRefData 3
		txnData1.add(""); //4
		txnData1.add(""); //5
		
		Logger.log("remitAPIReqDTO.getRazorpay_payment_id() : " + remitAPIReqDTO.getRazorpay_payment_id() + ": txnData1 : " + txnData1.size(), "AUBankIntegrationService.java", "updateRazorPayDetails_service", null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		try
		{
			updRes = txnQueryCntrl.updateTransactionId(txnData1);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By updateTransactionId" , "AUBankIntegrationService.java", "updateRazorPayDetails_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
			
		if(updRes > -1)
		{	
			try
			{
				String currStatus = txnQueryCntrl.getTransactionStatusCode(remitAPIReqDTO.getGroupId(),remitAPIReqDTO.getUserId(), remitAPIReqDTO.getRgtn());
				
				if("".equals(currStatus == null ? "" : currStatus))
					currStatus = "101";
				
				ArrayList txnData = new ArrayList();
				
				txnData.add(remitAPIReqDTO.getGroupId());	//0)
				txnData.add(remitAPIReqDTO.getRgtn()); 		//1
				txnData.add(currStatus);	//2
				txnData.add(currStatus);	//3
				txnData.add("10102");		//4
				txnData.add(remitAPIReqDTO.getUserId());	//5
				
				int updResult = txnQueryCntrl.updateTransactionStatusDetails(txnData);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: in calling method updateTransactionStatusDetails" , "AUBankIntegrationService.java", "updateRazorPayDetails_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			remitAPIResDTO.setStatus("S");
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Data not updated.");
		}
		
		return remitAPIResDTO;
	}
	
	public UserDataListResponseDTO cbsKYCStatus(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable 
	{
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
		String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
		
		String referenceNo = timeStamp+uuid;
		
		remitAPIReqDTO.setReq_requestId(referenceNo);
		
		try 
		{
			AUBankIntegrationRequestDTO requestDto1 = new AUBankIntegrationRequestDTO();
			requestDto1.setGroupId(remitAPIReqDTO.getGroupId());
			requestDto1.setUserId(remitAPIReqDTO.getUserId());
			
			Map<String, String> resMap = auBankIntg.getAccessToken(requestDto1);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.getCBSKYCStatus(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling cbsKYCStatus ", "AUBankIntegrationService.java","searchIfscDetails_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{			
				remitAPIResDTO.setStatus("S");
				
				String KYCStatusResponse = (resultMap.get("KYCStatusResponse") == null ? "" : resultMap.get("KYCStatusResponse")).trim();
				
				Logger.log(" KYCStatusResponse : " + KYCStatusResponse, "AUBankIntegrationService.java","cbsKYC_Service", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				if(!"".equals(KYCStatusResponse))
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(KYCStatusResponse);		
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						String RiskKYC ="", CustomerId = "", KYCRequiredFlag = "", ErrorCode = "", RiskCategory = "", LastKYCDate = "", ResponseMessage = "";
						
						Map<String, String> userMap = new HashMap<String, String>();
							
						if(null != tempRespMap)	
						{
								RiskKYC = ((String)tempRespMap.get("RiskKYC") == null ? "" : (String)tempRespMap.get("RiskKYC"));
								CustomerId = ((String)tempRespMap.get("CustomerId") == null ? "" : (String)tempRespMap.get("CustomerId"));
								KYCRequiredFlag = ((String)tempRespMap.get("KYCRequiredFlag") == null ? "" : (String)tempRespMap.get("KYCRequiredFlag"));
								ErrorCode = ((String)tempRespMap.get("ErrorCode") == null ? "" : (String)tempRespMap.get("ErrorCode"));
								RiskCategory = ((String)tempRespMap.get("RiskCategory") == null ? "" : (String)tempRespMap.get("RiskCategory"));
								LastKYCDate = ((String)tempRespMap.get("LastKYCDate") == null ? "" : (String)tempRespMap.get("LastKYCDate"));
								
								String TransactionStatus = ((String)tempRespMap.get("TransactionStatus") == null ? "" : (String)tempRespMap.get("TransactionStatus"));
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(TransactionStatus);		
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								ResponseMessage = ((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage"));
								
								userMap.put("RiskKYC", RiskKYC);
								userMap.put("CustomerId", CustomerId);
								userMap.put("KYCRequiredFlag", KYCRequiredFlag);
								userMap.put("ErrorCode", ErrorCode);
								userMap.put("RiskCategory", RiskCategory);
								userMap.put("LastKYCDate", LastKYCDate);
								userMap.put("ResponseMessage", ResponseMessage);
						}
						userList.add(userMap);	
					}
					catch(Throwable t)
					{	
						Logger.log("4003 Error while parsing KYCStatusResponse : " + KYCStatusResponse, "AUBankIntegrationService.java","cbsKYC_Service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				
				remitAPIResDTO.setResponseData(userList);
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO checkExistingData(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		if("Mobile".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
		{
			siteValidation.checkMandatoryTxtbox("mobileNumber", "mobileNumber", remitAPIReqDTO.getMobileNumber());
			siteValidation.checkSpaceValueEntered("mobileNumber", "mobileNumber", remitAPIReqDTO.getMobileNumber());
		}
		
		if("Pan".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
		{
			siteValidation.checkMandatoryTxtbox("pan", "pan", remitAPIReqDTO.getPan());
			siteValidation.checkSpaceValueEntered("pan", "pan", remitAPIReqDTO.getPan());
		}
		
		if("CIF".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
		{
			siteValidation.checkMandatoryTxtbox("cif", "cif", remitAPIReqDTO.getCustomerId());
			siteValidation.checkSpaceValueEntered("cif", "cif", remitAPIReqDTO.getCustomerId());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
			
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

		ArrayList apiData = new ArrayList();
		ArrayList userData = new ArrayList();
		
		RGUserController rgCntrl = new RGUserController();
		
		userData.add(remitAPIReqDTO.getGroupId());
		
		if("Mobile".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
			userData.add(encDec.encryptE(remitAPIReqDTO.getMobileNumber().trim().toUpperCase()));
		else if("Pan".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
			userData.add(encDec.encryptE(remitAPIReqDTO.getPan().trim().toUpperCase()));
		else if("CIF".equalsIgnoreCase(remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()))
			userData.add(remitAPIReqDTO.getCustomerId().trim());
		
		userData.add((remitAPIReqDTO.getCustomerSearchType() == null ? "" : remitAPIReqDTO.getCustomerSearchType()).trim());
				
		try
		{
			apiData = rgCntrl.getNTBTrackerDtls(userData); 
		}
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling method getNTBTrackerDtls ", "AUBankIntegrationService.java","checkExistingData_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(null != apiData && apiData.size() > 0)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setMessage("Data available");
		}
		else
		{
			try
			{
				ArrayList panResData = new ArrayList();
				
				panResData =  rgCntrl.checkPanDataAvailable(userData);
				
				if(null != panResData && panResData.size() > 0)
				{
					remitAPIResDTO.setStatus("F");
					remitAPIResDTO.setMessage("Data available");
				}
				else
				{
					remitAPIResDTO.setStatus("S");
					remitAPIResDTO.setMessage("Data not available");
				}
			}
			catch (Exception t) {
				// TODO: handle exception
				Logger.log("4040 Error in calling checkPanDataAvailable ", "AUBankIntegrationService.java","verifyPan_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO checkValidEmail(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("emailId", "emailId", remitAPIReqDTO.getEmailId());
		siteValidation.checkSpaceValueEntered("emailId", "emailId", remitAPIReqDTO.getEmailId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<>();
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		remitAPIReqDTO.setAuRequestId(UUID.randomUUID().toString().trim()); //requestId
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
			
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.emailAuthentication(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling emailAuthentication ", "AUBankIntegrationService.java","checkValidEmail_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
				
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage((resultMap.get("result") == null ? "" : resultMap.get("result")).trim());
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("result") == null ? "Something went wrong." : resultMap.get("result"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO updateNtbData(AUBankIntegrationNTBRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("trackerId", "trackerId", remitAPIReqDTO.getTrackerId());
		siteValidation.checkSpaceValueEntered("trackerId", "trackerId", remitAPIReqDTO.getTrackerId());
		
		if(null != remitAPIReqDTO.getMobileNumber() && !"".equals(remitAPIReqDTO.getMobileNumber()))
		{
			siteValidation.checkSpaceValueEntered("mobileNumber", "mobileNumber", remitAPIReqDTO.getMobileNumber());
			siteValidation.checkNumberValue("mobileNumber", "mobileNumber", remitAPIReqDTO.getMobileNumber());
		}
		
		if(null != remitAPIReqDTO.getPan() && !"".equals(remitAPIReqDTO.getPan()))
		{
			siteValidation.checkSpaceValueEntered("pan", "pan", remitAPIReqDTO.getPan());
			siteValidation.checkAlphaNumeric("pan", "pan", remitAPIReqDTO.getPan());
		}
		
		if(null != remitAPIReqDTO.getCustomerId() && !"".equals(remitAPIReqDTO.getCustomerId()))
		{
			siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		}
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		int updRes = -1;
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		if(null != remitAPIReqDTO.getTrackerId() && !"".equals(remitAPIReqDTO.getTrackerId()))
		{
			try
			{
				RGUserController rgcntrl = new RGUserController();
				
				ArrayList userData1 = new ArrayList();
				
				userData1.add(remitAPIReqDTO.getGroupId()); //0
				userData1.add(remitAPIReqDTO.getTrackerId()); //1
				userData1.add("masterData"); //2
				userData1.add(encDec.encryptE(remitAPIReqDTO.getMobileNumber() == null ? "" : remitAPIReqDTO.getMobileNumber())); //3
				userData1.add(encDec.encryptE(remitAPIReqDTO.getPan() == null ? "" : remitAPIReqDTO.getPan())); //4
				userData1.add(remitAPIReqDTO.getCustomerId() == null ? "" : remitAPIReqDTO.getCustomerId()); //5
				
				updRes =  rgcntrl.updateNTBTrackerDtls(userData1);
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling updateNTBTrackerDtls ", "AUBankIntegrationService.java","updateNtbData_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
		}
				
		if(updRes == 1)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Data modified successfully.");
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Data modification failed.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO ifundTransfer(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		String IPOreferenceNo = remitAPIReqDTO.getRgtn();
		
		try
		{
			IPOreferenceNo = remitAPIReqDTO.getRgtn()+UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6);
		}
		catch(Throwable t)
		{	
			IPOreferenceNo = remitAPIReqDTO.getRgtn();
			Logger.log("ERROR: in generating IPOreferenceNo" , "AUBankIntegrationService.java", "ifundTransfer_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "ifundTransfer_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String accountNumber = "", sendAccId = "", txnRefNo = "", sendAmount = "", recvAccountNumber = "", bookingDate = "";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			
			bookingDate				= (temp[4] == null ? "" : temp[4]).trim();
			sendAmount				= (temp[7] == null ? "" : temp[7]).trim();	 //sendAccId
			recvAccountNumber		= (temp[18] == null ? "" : temp[18]).trim();
			txnRefNo				= (temp[35] == null ? "" : temp[35]).trim();
			accountNumber			= (temp[45] == null ? "" : temp[45]).trim();
			sendAccId				= (temp[74] == null ? "" : temp[74]).trim();	 //sendAccId
		}
				
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
		
		if(!"".equals(accountNumber))
			accountNumber = encDec.decryptString(accountNumber);
		
		if(!"".equals(recvAccountNumber))
			recvAccountNumber = encDec.decryptString(recvAccountNumber);
		
		remitAPIReqDTO.setFromAccount(accountNumber);
		remitAPIReqDTO.setToAccount(recvAccountNumber);
		remitAPIReqDTO.setUserReferenceNumber(txnRefNo);
		remitAPIReqDTO.setReferenceNumber(txnRefNo);
		remitAPIReqDTO.setTxnRefNo(txnRefNo);
		remitAPIReqDTO.setPostingDate(bookingDate);
		remitAPIReqDTO.setTransactionAmount(sendAmount);
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(remitAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.ifundTransfer(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling ifundTransfer ", "AUBankIntegrationService.java","holdMarking_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		String statusApi = "F";
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{		
				statusApi = "S";
				remitAPIResDTO.setStatus("S");
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("ResponseMessage") == null ? "Something went wrong." : resultMap.get("ResponseMessage"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong, please try again sometime.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO neFundTransfer(AUBankSinglepayoutReqDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String recvAccNumber = "", beneFName = "", beneMName = "", beneLName = "", senderFName = "", senderMName = "", senderLName = "", recvAmount = "", accountNo = "", address1 = "", address2 = "", remitterPAN = "", recvAddress = "", recvAddress2 = "", emailId = "", recvNickName = "", address3 = "", address4 = "", recvAddress3 = "", recvAddress4 = "", intrmyagt1adrline1 = "", intrmyagt1adrline2 = "", intrmyagt1adrline3 = "", intrmyagt1adrline4 = "", remarks = "", studentId = "", studentName = "", recvState = "", recvCity = "", custType = "", euroCountry = "";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setTxnRefNo("");		//txnRefNo
			
			if(null != temp[195] && !"".equals(temp[195] == null ? "" : temp[195]))
				remitAPIReqDTO.setCustomerNo(temp[195] == null ? "" : temp[195]);	//loginId/cif
			else
				remitAPIReqDTO.setCustomerNo(temp[150] == null ? "" : temp[150]);	//loginId/cif
			
			remitAPIReqDTO.setRecvr(temp[179] == null ? "" : temp[179]);			//recvMicr
			remitAPIReqDTO.setInstrid(temp[35] == null ? "" : temp[35]);		//txnRefNo
			
			recvAccNumber = temp[18] == null ? "" : temp[18]; //recvAccNumber
			beneFName 	= (temp[11] == null ? "" : temp[11]).trim();
			beneMName	= (temp[12] == null ? "" : temp[12]).trim();
			beneLName 	= (temp[13] == null ? "" : temp[13]).trim();
			senderFName = (temp[160] == null ? "" : temp[160]).trim();
			senderMName = (temp[161] == null ? "" : temp[161]).trim();
			senderLName = (temp[162] == null ? "" : temp[162]).trim();
			accountNo 	= (temp[45] == null ? "" : temp[45]).trim();
			address1	= (temp[170] == null ? "" : temp[170]).trim();
			address2	= (temp[171] == null ? "" : temp[171]).trim();
			remitterPAN	= (temp[172] == null ? "" : temp[172]).trim();
			recvAddress	= (temp[14] == null ? "" : temp[14]).trim();
			recvAddress2	= (temp[135] == null ? "" : temp[135]).trim();
			emailId 		= (temp[177] == null ? "" : temp[177]).trim();
			recvNickName	= (temp[10] == null ? "" : temp[10]).trim();
			remarks			= (temp[51] == null ? "" : temp[51]).trim();
			studentId		= (temp[112] == null ? "" : temp[112]).trim();	//payModeType4
			studentName		= (temp[114] == null ? "" : temp[114]).trim();	//payModeType5
			recvState		= (temp[68] == null ? "" : temp[68]).trim();	//recvState
			recvCity		= (temp[69] == null ? "" : temp[69]).trim();	//recvCity
			euroCountry		= temp[24] == null ? "" : temp[24];
			
			remitAPIReqDTO.setInstdamt(temp[23] == null ? "" : temp[23]);			//recvAmount
			remitAPIReqDTO.setInstdamtccy(temp[25] == null ? "" : temp[25]);		//recvCurrencyCode	
			remitAPIReqDTO.setChrgbr(temp[168] == null ? "" : temp[168]);			//swiftChargeType
		
		try {	
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
				
				if(!"".equals(recvAccNumber))
					recvAccNumber = encDec.decryptString(recvAccNumber);
				
				if(!"".equals(beneFName))
					beneFName = encDec.decryptString(beneFName);
				
				if(!"".equals(beneMName))
					beneMName = encDec.decryptString(beneMName);
				
				if(!"".equals(beneLName))
					beneLName = encDec.decryptString(beneLName);
				
				if(!"".equals(senderFName))
					senderFName = encDec.decryptString(senderFName);
				
				if(!"".equals(senderMName))
					senderMName = encDec.decryptString(senderMName);
				
				if(!"".equals(senderLName))
					senderLName = encDec.decryptString(senderLName);
				
				if(!"".equals(accountNo))
					accountNo = encDec.decryptString(accountNo);
				
				if(!"".equals(address1))
					address1 = encDec.decryptString(address1);
				
				if(!"".equals(address2))
					address2 = encDec.decryptString(address2);
				
				if(!"".equals(address3))
					address3 = encDec.decryptString(address3);
				
				if(!"".equals(address4))
					address4 = encDec.decryptString(address4);
				
				if(!"".equals(remitterPAN))
					remitterPAN = encDec.decryptString(remitterPAN);
	
				if(!"".equals(recvAddress))
					recvAddress = encDec.decryptString(recvAddress);
	
				if(!"".equals(recvAddress2))
					recvAddress2 = encDec.decryptString(recvAddress2);
				
				if(!"".equals(emailId))
					emailId = encDec.decryptString(emailId);
				
				if("null".equalsIgnoreCase(senderFName))
					senderFName = "";
				
				if("null".equalsIgnoreCase(senderMName))
					senderMName = "";
				
				if("null".equalsIgnoreCase(senderLName))
					senderLName = "";
				
				String beneName = ((beneFName == null ? "" : (beneFName+ " "))+(beneMName == null ? "" : (beneMName+ " "))+(beneLName == null ? "" : beneLName)).trim().replaceAll("\\s+", " ");
				String senderName = ((senderFName == null ? "" : (senderFName+ " "))+(senderMName == null ? "" : (senderMName+ " "))+(senderLName == null ? "" : senderLName)).trim().replaceAll("\\s+", " ");
				
				String ibanNo = "", recvAccNo = "";
				
				String regex = "^(?=.*[a-zA-Z])(?=.*[0-9])[A-Za-z0-9]+$";
				
				Pattern p = Pattern.compile(regex);
							
				if(!"".equals(recvAccNumber))
				{
					if((p.matcher(recvAccNumber)).matches())
					{
						ibanNo = recvAccNumber;
					}
					else
					{
						recvAccNo = recvAccNumber;
					}
				}
				
				remitAPIReqDTO.setDbtraccnm(senderName);
				remitAPIReqDTO.setCdtraccothrid((recvAccNo).trim()); //recvAccNumber
				remitAPIReqDTO.setDbtraccothrid((accountNo).trim()); //accountNo
				
				String curremtDate = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(Calendar.getInstance().getTime());
				remitAPIReqDTO.setReqdexctndt((curremtDate).trim()); 		//curremtDate
				remitAPIReqDTO.setActivationDate((curremtDate).trim()); 	//curremtDate
				remitAPIReqDTO.setDbtremailadr(emailId);					//emailId
				
				if("LRS".equalsIgnoreCase(custType))
					address3 = "INDIA";
				
				if(senderName.length() > 35)
				{
					address1 = (senderName.substring(35,senderName.length()) + " " + address1);
					senderName = (senderName.substring(0,35));	
				}
			    
			    address1 = (address1 + " " + address2 + " " + address3).replaceAll("\\s+", " ").trim();
			    
			    address2 = "";
			    address3 = "";
			    
				if(address1.length() > 35)
				{
					address2 = (address1.substring(35,address1.length()));
					address1 = (address1.substring(0,35));
				}
				
				if(address2.length() > 35)
				{
					address3 = (address2.substring(35,address2.length()));
					address2 = (address2.substring(0,35));
				}
				
				if(address3.length() > 35)
				{
					address3 = (address3.substring(0,35));
					
					if(!address3.endsWith("INDIA") && "LRS".equalsIgnoreCase(custType))
					{
						address3 = (address3.substring(0,29)) + " INDIA";
					}
				}
				
				remitAPIReqDTO.setDbtrnm(senderName);
				remitAPIReqDTO.setDbtradrline1((address1).trim().toUpperCase()); //address1
				remitAPIReqDTO.setDbtradrline2((address2).trim().toUpperCase()); //address2
				remitAPIReqDTO.setDbtradrline3((address3).trim().toUpperCase()); //address3
				remitAPIReqDTO.setDbtradrline4((address4).trim().toUpperCase()); //address4
				
				if(beneName.length() > 35)
				{
					recvAddress = (beneName.substring(35,beneName.length()) + " " + recvAddress);
					beneName = (beneName.substring(0,35));	
				}
				
			    recvAddress = recvAddress + " " + recvAddress2 + " " + recvAddress3 + " " + euroCountry;
			    
			    recvAddress2 = "";
			    recvAddress3 = "";
			    
				if(recvAddress.length() > 35)
				{
					recvAddress2 = (recvAddress.substring(35,recvAddress.length()) + " " + recvAddress2);
					recvAddress = (recvAddress.substring(0,35));
				}
				
				if(recvAddress2.length() > 35)
				{
					recvAddress3 = (recvAddress2.substring(35,recvAddress2.length()) + " " + recvAddress3);
					recvAddress2 = (recvAddress2.substring(0,35));
				}
				
				if(recvAddress3.length() > 35)
				{
					recvAddress3 = (recvAddress3.substring(0,35));
					
					if(!recvAddress3.endsWith(euroCountry))
						recvAddress3 = (recvAddress3.substring(0,32)) + " " + euroCountry;
				}
				
				remitAPIReqDTO.setCdtrnm(beneName);	
				remitAPIReqDTO.setCdtradrline1((recvAddress).trim().toUpperCase());		//recvAddress2
				remitAPIReqDTO.setCdtradrline2((recvAddress2).trim().toUpperCase());	//recvAddress2
				remitAPIReqDTO.setCdtradrline3((recvAddress3).trim().toUpperCase());	//recvAddress3
				remitAPIReqDTO.setCdtradrline4((recvAddress4).trim().toUpperCase());	//recvAddress4
			}
			catch(Throwable t)
			{
				Logger.log("Error while decrypting data", "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			if(null != recvNickName && !"".equals(recvNickName))
			{
				ArrayList<String> userData = new ArrayList<String>();
				userData.add(remitAPIReqDTO.getGroupId());
				userData.add(remitAPIReqDTO.getUserId());
				userData.add(""); //loginid
				userData.add(recvNickName);
				userData.add(""); // search
				
				ArrayList<String[]> result = new ArrayList<String[]>();
				ReceiverController recvCntrl = new ReceiverController();
				try
				{
					result  = recvCntrl.getReceiverDetails(userData);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getReceiverDetails method ", "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
				
				if(result != null && result.size() > 0)
				{
					
					String [] recvTemp = (String []) result.get(0);
					
					String Rmtinfustrd4 = "", Rmtinfustrd3 = "", Rmtinfustrd2 = "", Rmtinfustrd1 = ""; 
					
					if(null != studentName && !"".equals(studentName))
						studentName = "Student Name " + studentName;
					
					if(null != studentId && !"".equals(studentId))
						studentId = "Student Id " + studentId;
					
					if("CA".equalsIgnoreCase((temp[12] == null ? "" : temp[12]).trim()))
					{
						String transitNo = (temp[25] == null ? "" : temp[25]).trim();
						
						if(transitNo.length() <= 9)
						{
							transitNo = "TRASIT " + transitNo.substring(0, 5) + " INST " + transitNo.substring(5,transitNo.length());
							
							transitNo = (transitNo.trim() + " " + studentName.trim() + " " + studentId.trim() + " " + remarks.trim()).trim().replaceAll("\\s+", " ");
						}
						else
							transitNo = "";
						
						Rmtinfustrd1 = transitNo;
					}				
					else if("AE".equalsIgnoreCase((temp[12] == null ? "" : temp[12]).trim()))
					{		
						IntegrationsController intCntrl = new IntegrationsController();
						String aeCode = "";
						
						try
						{
							HashMap<String,String> propMap = intCntrl.getApiPropDetails(remitAPIReqDTO.getGroupId(),"SINGLEPAYOUT");
							
							if(null != propMap && propMap.size() > 0)
							{
								aeCode = propMap.get("Rmtinfustrd1") == null ? "" : propMap.get("Rmtinfustrd1");
							}
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getReceiverDetails method ", "AUBankIntegrationService.java", "singlepayout_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
						}
						
						Rmtinfustrd1 = ((aeCode == null ? "" : aeCode).trim() + " " + studentName.trim() + " " + studentId.trim() + " " + remarks.trim()).trim().replaceAll("\\s+", " ");
					}
					else if("AU".equalsIgnoreCase((temp[12] == null ? "" : temp[12]).trim()))
					{	
						String bsbCode = (temp[25] == null ? "" : temp[25]).trim(); //micr
						
						if(null != bsbCode && !"".equals(bsbCode))
							bsbCode = "BSB " + bsbCode;
						
						Rmtinfustrd1 = (bsbCode.trim() + " " + studentName.trim() + " " + studentId.trim() + " " + remarks.trim()).trim().replaceAll("\\s+", " ");
					}
					else
					{					
						Rmtinfustrd1 = (studentName.trim() + " " + studentId.trim() + " " + remarks.trim()).trim().replaceAll("\\s+", " ");
					}
						
					if(Rmtinfustrd1.length() > 35)
					{
						Rmtinfustrd2 = (Rmtinfustrd1.substring(35,Rmtinfustrd1.length()) + " " + Rmtinfustrd2);
						Rmtinfustrd1 = (Rmtinfustrd1.substring(0,35));
					}
										
					if(Rmtinfustrd2.length() > 35)
					{
						Rmtinfustrd3 = (Rmtinfustrd2.substring(35,Rmtinfustrd2.length()) + " " + Rmtinfustrd3);
						Rmtinfustrd2 = (Rmtinfustrd2.substring(0, 35));
					}
					
					if(Rmtinfustrd3.length() > 35)
					{
						Rmtinfustrd4 = (Rmtinfustrd3.substring(35,Rmtinfustrd3.length()) + " " + Rmtinfustrd4);
						Rmtinfustrd3 = (Rmtinfustrd3.substring(0, 35));
					}
					
					remitAPIReqDTO.setRmtinfustrd1(Rmtinfustrd1);
					remitAPIReqDTO.setRmtinfustrd2(Rmtinfustrd2);
					remitAPIReqDTO.setRmtinfustrd3(Rmtinfustrd3);
					remitAPIReqDTO.setRmtinfustrd4(Rmtinfustrd4);
					remitAPIReqDTO.setRmtinfustrd5("");
					remitAPIReqDTO.setRmtinfustrd6("");
					remitAPIReqDTO.setCtgypurpcd(temp[93] == null ? "" : temp[93]);				//purposeCode
					remitAPIReqDTO.setCdtragtclrsysmmbid(recvTemp[25] == null ? "" : recvTemp[25]);
					remitAPIReqDTO.setCdtragtnm("");
					remitAPIReqDTO.setCtgypurpprtry("");	
					remitAPIReqDTO.setAuthStat("");
					remitAPIReqDTO.setMakerId("");
					remitAPIReqDTO.setMakerDtStamp("");
					remitAPIReqDTO.setCheckerId("");	//checkerId
					remitAPIReqDTO.setCheckerDtStamp("");
					remitAPIReqDTO.setFileRefNo("");
					remitAPIReqDTO.setSsiLabel("");
					remitAPIReqDTO.setInstrforcdtragtcd("");
					remitAPIReqDTO.setInstrforcdtragtinstrinf("");
					remitAPIReqDTO.setCdtracctpcd("");
					remitAPIReqDTO.setDbtracctpprtry("");
					remitAPIReqDTO.setMsgid("");
					remitAPIReqDTO.setDbtrmobnb("");
					remitAPIReqDTO.setInstrprty("");
					remitAPIReqDTO.setCdtracctpprtry("");
				}
			}
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		AUBankIntegration auBankIntg = new AUBankIntegration();
		AUBankIntegrationRequestDTO aubankAPIReqDTO = new AUBankIntegrationRequestDTO();
		
		aubankAPIReqDTO.setGroupId(remitAPIReqDTO.getGroupId());
		aubankAPIReqDTO.setUserId(remitAPIReqDTO.getUserId());
		aubankAPIReqDTO.setRgtn(remitAPIReqDTO.getRgtn());
		aubankAPIReqDTO.setTxnRefNo(remitAPIReqDTO.getTxnRefNo());
		try 
		{
			Map<String, String> resMap = auBankIntg.getAccessToken(aubankAPIReqDTO);
						
			if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
			{
				remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
				
				resultMap = auBankIntg.singlepayoutNEFT(remitAPIReqDTO);	
			}
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling singlepayout ", "AUBankIntegrationService.java","singlepayout_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		String statusApi = "F";
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{		
				statusApi = "S";
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("respDesc") == null ? "" : resultMap.get("respDesc"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("respDesc") == null ? "" : resultMap.get("respDesc"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong, please try again sometime.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO razorPayPaymentId(RazorpayIntegrationRequestDTO remitAPIReqDTO) throws Throwable
	{
		RazorpayIntegrationResponseDTO remitAPIResDTO = new RazorpayIntegrationResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("razorpay_payment_id", "razorpay_payment_id", remitAPIReqDTO.getRazorpay_payment_id());
		siteValidation.checkMandatoryTxtbox("razorpay_payment_link_id", "razorpay_payment_link_id", remitAPIReqDTO.getRazorpay_payment_link_id());
		siteValidation.checkMandatoryTxtbox("razorpay_payment_link_reference_id", "razorpay_payment_link_reference_id", remitAPIReqDTO.getRazorpay_payment_link_reference_id());
		siteValidation.checkMandatoryTxtbox("razorpay_payment_link_status", "razorpay_payment_link_status", remitAPIReqDTO.getRazorpay_payment_link_status());
		siteValidation.checkMandatoryTxtbox("razorpay_signature", "razorpay_signature", remitAPIReqDTO.getRazorpay_signature());
		
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		IntegrationsController intgCntrl = new IntegrationsController();
		ArrayList<String> razorPayReq = new ArrayList<String>();
		int razorPayUpdateStatus = -1;
		
		razorPayReq.add(remitAPIReqDTO.getGroupId());
		razorPayReq.add(remitAPIReqDTO.getRazorpay_payment_id());
		razorPayReq.add(remitAPIReqDTO.getRazorpay_payment_link_id());
		
		try 
		{
		
			razorPayUpdateStatus = intgCntrl.fetchRazorPayPaymentId(razorPayReq);				
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling razorPayGetOrders ", "AUBankIntegrationService.java","razorPayPaymentId_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if(razorPayUpdateStatus > 0)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Success");	
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO webHookTest(AUBankWebHookIntegrationDTO remitAPIReqDTO) throws Throwable
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		int insResult = -1;
				
		IntegrationsController intgCntrl = new IntegrationsController();
		ArrayList<String> webhookTestReq = new ArrayList<String>();
		int  webhookTestUpdateStatus = -1;
		
		
		webhookTestReq.add("accountId=" + remitAPIReqDTO.getAccountId());
	    webhookTestReq.add("entity=" + remitAPIReqDTO.getEntity());
	    webhookTestReq.add("event=" + remitAPIReqDTO.getEvent());
	    webhookTestReq.add("contains=" + remitAPIReqDTO.getContains());

	
	    if (remitAPIReqDTO.getPayload() != null) {

	        
	        if (remitAPIReqDTO.getPayload().getOrder() != null &&
	            remitAPIReqDTO.getPayload().getOrder().getEntity() != null) {
	            AUBankWebHookIntegrationDTO.OrderEntity order = remitAPIReqDTO.getPayload().getOrder().getEntity();

	            webhookTestReq.add("order.id=" + order.getId());
	            webhookTestReq.add("order.merchantId=" + order.getMerchantId());
	            webhookTestReq.add("order.productId=" + order.getProductId());
	            webhookTestReq.add("order.productType=" + order.getProductType());
	            webhookTestReq.add("order.publicKey=" + order.getPublicKey());
	            webhookTestReq.add("order.receipt=" + order.getReceipt());
	            webhookTestReq.add("order.status=" + order.getStatus());
	            webhookTestReq.add("order.currency=" + order.getCurrency());
	            webhookTestReq.add("order.amount=" + order.getAmount());
	            webhookTestReq.add("order.amountDue=" + order.getAmountDue());
	            webhookTestReq.add("order.amountPaid=" + order.getAmountPaid());
	            webhookTestReq.add("order.authorized=" + order.getAuthorized());
	            webhookTestReq.add("order.paymentCapture=" + order.getPaymentCapture());
	            webhookTestReq.add("order.attempts=" + order.getAttempts());
	            webhookTestReq.add("order.appOffer=" + order.getAppOffer());
	            webhookTestReq.add("order.discount=" + order.getDiscount());
	            webhookTestReq.add("order.partialPayment=" + order.getPartialPayment());
	            webhookTestReq.add("order.updatedAt=" + order.getUpdatedAt());
	            webhookTestReq.add("order.bank=" + order.getBank());
	            webhookTestReq.add("order.bankAccount=" + order.getBankAccount());
	            webhookTestReq.add("order.checkoutConfigId=" + order.getCheckoutConfigId());
	            webhookTestReq.add("order.lateAuthConfigId=" + order.getLateAuthConfigId());
	            webhookTestReq.add("order.customerId=" + order.getCustomerId());
	            webhookTestReq.add("order.payerName=" + order.getPayerName());
	            webhookTestReq.add("order.providerContext=" + order.getProviderContext());
	            webhookTestReq.add("order.publicResponse=" + order.getPublicResponse());
	            webhookTestReq.add("order.reference2=" + order.getReference2());
	            webhookTestReq.add("order.reference3=" + order.getReference3());
	            webhookTestReq.add("order.reference4=" + order.getReference4());
	            webhookTestReq.add("order.reference5=" + order.getReference5());
	            webhookTestReq.add("order.reference6=" + order.getReference6());
	            webhookTestReq.add("order.reference7=" + order.getReference7());
	            webhookTestReq.add("order.reference8=" + order.getReference8());
	            webhookTestReq.add("order.source=" + order.getSource());
	            webhookTestReq.add("order.transfers=" + order.getTransfers());
	        }

	        // ----- Payment -----
	        if (remitAPIReqDTO.getPayload().getPayment() != null &&
	            remitAPIReqDTO.getPayload().getPayment().getEntity() != null) {
	            AUBankWebHookIntegrationDTO.PaymentEntity payment = remitAPIReqDTO.getPayload().getPayment().getEntity();

	            webhookTestReq.add("payment.id=" + payment.getId());
	            webhookTestReq.add("payment.entity=" + payment.getEntity());
	            webhookTestReq.add("payment.amount=" + payment.getAmount());
	            webhookTestReq.add("payment.baseAmount=" + payment.getBaseAmount());
	            webhookTestReq.add("payment.amountRefunded=" + payment.getAmountRefunded());
	            webhookTestReq.add("payment.amountTransferred=" + payment.getAmountTransferred());
	            webhookTestReq.add("payment.currency=" + payment.getCurrency());
	            webhookTestReq.add("payment.status=" + payment.getStatus());
	            webhookTestReq.add("payment.captured=" + payment.getCaptured());
	            webhookTestReq.add("payment.international=" + payment.getInternational());
	            webhookTestReq.add("payment.method=" + payment.getMethod());
	            webhookTestReq.add("payment.orderId=" + payment.getOrderId());
	            webhookTestReq.add("payment.description=" + payment.getDescription());
	            webhookTestReq.add("payment.contact=" + payment.getContact());
	            webhookTestReq.add("payment.email=" + payment.getEmail());
	            webhookTestReq.add("payment.vpa=" + payment.getVpa());
	            webhookTestReq.add("payment.fee=" + payment.getFee());
	            webhookTestReq.add("payment.feeBearer=" + payment.getFeeBearer());
	            webhookTestReq.add("payment.tax=" + payment.getTax());
	            webhookTestReq.add("payment.bank=" + payment.getBank());
	            webhookTestReq.add("payment.cardId=" + payment.getCardId());
	            webhookTestReq.add("payment.card=" + payment.getCard());
	            webhookTestReq.add("payment.invoiceId=" + payment.getInvoiceId());
	            webhookTestReq.add("payment.refundStatus=" + payment.getRefundStatus());
	            webhookTestReq.add("payment.wallet=" + payment.getWallet());
	            webhookTestReq.add("payment.errorCode=" + payment.getErrorCode());
	            webhookTestReq.add("payment.errorDescription=" + payment.getErrorDescription());
	            webhookTestReq.add("payment.errorReason=" + payment.getErrorReason());
	            webhookTestReq.add("payment.errorSource=" + payment.getErrorSource());
	            webhookTestReq.add("payment.errorStep=" + payment.getErrorStep());

	            if (payment.getAcquirerData() != null) {
	                webhookTestReq.add("payment.acquirerData.rrn=" + payment.getAcquirerData().getRrn());
	            }
	            if (payment.getUpi() != null) {
	                webhookTestReq.add("payment.upi.payerAccountType=" + payment.getUpi().getPayerAccountType());
	                webhookTestReq.add("payment.upi.vpa=" + payment.getUpi().getVpa());
	            }
	        }

	        // ----- Payment Link -----
	        if (remitAPIReqDTO.getPayload().getPaymentLink() != null &&
	            remitAPIReqDTO.getPayload().getPaymentLink().getEntity() != null) {
	            AUBankWebHookIntegrationDTO.PaymentLinkEntity paymentLink = remitAPIReqDTO.getPayload().getPaymentLink().getEntity();

	            webhookTestReq.add("paymentLink.id=" + paymentLink.getId());
	            webhookTestReq.add("paymentLink.status=" + paymentLink.getStatus());
	            webhookTestReq.add("paymentLink.description=" + paymentLink.getDescription());
	            webhookTestReq.add("paymentLink.currency=" + paymentLink.getCurrency());
	            webhookTestReq.add("paymentLink.amount=" + paymentLink.getAmount());
	            webhookTestReq.add("paymentLink.amountPaid=" + paymentLink.getAmountPaid());
	            webhookTestReq.add("paymentLink.updatedAt=" + paymentLink.getUpdatedAt());
	            webhookTestReq.add("paymentLink.acceptPartial=" + paymentLink.getAcceptPartial());
	            webhookTestReq.add("paymentLink.firstMinPartialAmount=" + paymentLink.getFirstMinPartialAmount());
	            webhookTestReq.add("paymentLink.reminderEnable=" + paymentLink.getReminderEnable());
	            webhookTestReq.add("paymentLink.orderId=" + paymentLink.getOrderId());
	            webhookTestReq.add("paymentLink.referenceId=" + paymentLink.getReferenceId());
	            webhookTestReq.add("paymentLink.shortUrl=" + paymentLink.getShortUrl());
	            webhookTestReq.add("paymentLink.userId=" + paymentLink.getUserId());
	            webhookTestReq.add("paymentLink.upiLink=" + paymentLink.getUpiLink());
	            webhookTestReq.add("paymentLink.whatsappLink=" + paymentLink.getWhatsappLink());
	            webhookTestReq.add("paymentLink.notes=" + paymentLink.getNotes());
	            webhookTestReq.add("paymentLink.cancelledAt=" + paymentLink.getCancelledAt());
	            webhookTestReq.add("paymentLink.expireBy=" + paymentLink.getExpireBy());
	            webhookTestReq.add("paymentLink.expiredAt=" + paymentLink.getExpiredAt());

	            if (paymentLink.getCustomer() != null) {
	                webhookTestReq.add("paymentLink.customer.contact=" + paymentLink.getCustomer().getContact());
	                webhookTestReq.add("paymentLink.customer.email=" + paymentLink.getCustomer().getEmail());
	            }
	            if (paymentLink.getNotify() != null) {
	                webhookTestReq.add("paymentLink.notify.email=" + paymentLink.getNotify().getEmail());
	                webhookTestReq.add("paymentLink.notify.sms=" + paymentLink.getNotify().getSms());
	                webhookTestReq.add("paymentLink.notify.whatsapp=" + paymentLink.getNotify().getWhatsapp());
	            }
	            if (paymentLink.getReminders() != null) {
	                webhookTestReq.add("paymentLink.reminders.status=" + paymentLink.getReminders().getStatus());
	            }
	        }
	    }
		
	

	    try {
	        Logger.log(
	            "Webhook Test Request Params: " + webhookTestReq.toString(),  
	            "AUBankIntegrationService.java",                             
	            "webHookTest",                                               
	            null,                                                        
	            Logger.INFO,                                                 
	            "AU"                                  
	        );
	    } catch (Exception e) {
	        Logger.log(
	            "Error logging webhook request params",
	            "AUBankIntegrationService.java",
	            "webHookTest",
	            e,
	            Logger.ERROR,
	            "AU"
	        );
	    }

		
		
		webhookTestUpdateStatus=1;

		
		if(webhookTestUpdateStatus > 0)
		{
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage("Success");	
						
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	

	public RemitAPIResponseDTO getSwiftRefreshToken(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("grant_type", "label.common.grant_type", remitAPIReqDTO.getSwift_grant_type());
		//siteValidation.checkMandatoryTxtbox("assertion", "label.common.assertion", remitAPIReqDTO.getSwift_assertion());
		siteValidation.checkMandatoryTxtbox("scope", "label.common.scope", remitAPIReqDTO.getSwift_scope());

				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		try 
		{
			Logger.log("Inside try block" + remitAPIReqDTO.getSwift_grant_type() +  " | " +  remitAPIReqDTO.getSwift_scope(), "AUBankIntegration.java", "AUBankIntegration", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			
			AUBankIntegration auBankIntegration=new AUBankIntegration();
			
			HashMap<String,String> getRefreshToken = null;
	        String access_token = null;
			
				Map<String, String> resMap = auBankIntegration.getAccessToken(remitAPIReqDTO);
							
				if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
				{
					remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
					
					getRefreshToken=(HashMap<String,String>)auBankIntegration.refreshSwiftAccessToken(remitAPIReqDTO);
					
					if(getRefreshToken != null) {
		                access_token = getRefreshToken.get("access_token");
		            }
					
						
				}

			
			if(access_token!=null && !"".equals(access_token))
			{
				remitAPIResDTO.setMessage("Refresh and Access Token Generated Successfully!");
				remitAPIResDTO.setToken(access_token);
				remitAPIResDTO.setStatus("S");
			}
			else
			{
				remitAPIResDTO.setErrorCode("4071");
				remitAPIResDTO.setErrorMessage("Wise API Calling Fail try later!");
				remitAPIResDTO.setStatus("F");
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling SWIFT Refresh Token API", "API_Receiver.java", "ReceiverEP", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			remitAPIResDTO.setErrorCode("4071");
			remitAPIResDTO.setErrorMessage("SWIFT Refresh Token API Calling Failed");
			remitAPIResDTO.setStatus("F");
		}
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO getSwiftGenerateToken(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("grant_type", "label.common.grant_type", remitAPIReqDTO.getSwift_grant_type());
		siteValidation.checkMandatoryTxtbox("assertion", "label.common.assertion", remitAPIReqDTO.getSwift_assertion());
		siteValidation.checkMandatoryTxtbox("scope", "label.common.scope", remitAPIReqDTO.getSwift_scope());

				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		try 
		{
			Logger.log("Inside try block" + remitAPIReqDTO.getSwift_grant_type() + " | " + remitAPIReqDTO.getSwift_assertion() + " | " +  remitAPIReqDTO.getSwift_scope(), "AUBankIntegrationService.java", "AUBankIntegrationService", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			AUBankIntegration auBankIntegration=new AUBankIntegration();
			HashMap<String,String> getExistingUserToken = null;
	        String access_token = null;
			
				Map<String, String> resMap = auBankIntegration.getAccessToken(remitAPIReqDTO);
							
				if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
				{
					remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
					
					getExistingUserToken=(HashMap<String,String>)auBankIntegration.generateSwiftAccessToken(remitAPIReqDTO);
					
					if(getExistingUserToken != null) {
		                access_token = getExistingUserToken.get("access_token");
		            }
					
						
				}
						
			if(access_token!=null && !"".equals(access_token))
			{
				remitAPIResDTO.setMessage("Refresh and Access Token Generated Successfully!");
				remitAPIResDTO.setToken(access_token);
				remitAPIResDTO.setStatus("S");
			}
			else
			{
				remitAPIResDTO.setErrorCode("4071");
				remitAPIResDTO.setErrorMessage("AUBankIntegration API Calling Fail try later!");
				remitAPIResDTO.setStatus("F");
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling AUBankIntegrationService API", "API_Receiver.java", "ReceiverEP", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			remitAPIResDTO.setErrorCode("4071");
			remitAPIResDTO.setErrorMessage("AUBankIntegrationService API Calling Fail try later!");
			remitAPIResDTO.setStatus("F");
		}
		return remitAPIResDTO;
	}
	
	    
	public SwiftGPIResponseDTO getSwiftPaymentStatus(AUBankIntegrationRequestDTO requestDto) {
    
    SwiftGPIResponseDTO responseDTO = new SwiftGPIResponseDTO();  // Using custom DTO
    String groupId = requestDto.getGroupId();
    String userId = requestDto.getUserId();
    String uetr = requestDto.getUetr();
    
    // Set metadata
    responseDTO.setRequestId(requestDto.getRequestId());
    responseDTO.setResponseType("SWIFT_GPI_STATUS");
    responseDTO.setGroupId(groupId);
    responseDTO.setResponseId(requestDto.getRemitRequestId());
    
    Logger.log("Starting getSwiftPaymentStatus for UETR: " + uetr, "AUBankIntegrationService.java", "getSwiftPaymentStatus", null, Logger.INFO, groupId);
    
    
    Map<String, String> result = new HashMap<>();
    
    try {
        // Call Integration Layer
    	AUBankIntegration auBankIntegration = new AUBankIntegration();
    	Map<String, String> resMap = auBankIntegration.getAccessToken(requestDto);
    		
    	if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
    	{
    		requestDto.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));
    		result = auBankIntegration.swiftGPIStatus(requestDto);
    	}
        if (result == null || result.isEmpty()) {
            responseDTO.setStatus("F");
            responseDTO.setErrorCode("5001");
            responseDTO.setErrorMessage("No response from integration layer");
            Logger.log("Integration layer returned null/empty result", "AUBankIntegrationService.java", "getSwiftPaymentStatus", null, Logger.ERROR, groupId);
            return responseDTO;
        }
        
        // Extract results from Map with null safety
        String status = result.get("status") == null ? "F" : result.get("status");
        String errorCode = result.get("errorCode") == null ? "" : result.get("errorCode");
        String errorMessage = result.get("errorMessage") == null ? "" : result.get("errorMessage");
        String paymentStatus = result.get("payment_status");
        String transactionStatus = result.get("transaction_status");
        String transactionStatusReason = result.get("transaction_status_reason");
        String settlementMethod = result.get("settlement_method");
        String chargeBearer = result.get("charge_bearer");
        String forwardedTo = result.get("forwarded_to");
        String instructedAmount = result.get("instructed_amount");
        String instructedAmountCurrency = result.get("instructed_amount_currency");
        String completedTimestamp = result.get("completed_timestamp");
        
        // Set Response DTO
        responseDTO.setStatus(status);
        responseDTO.setErrorCode(errorCode);
        responseDTO.setErrorMessage(errorMessage);
        
        // Build response data - Set individual fields
        if ("S".equals(status)) {
            responseDTO.setUetr(uetr);
            responseDTO.setPaymentStatus(paymentStatus != null ? paymentStatus : "");
            responseDTO.setTransactionStatus(transactionStatus != null ? transactionStatus : "");
            responseDTO.setTransactionStatusReason(transactionStatusReason != null ? transactionStatusReason : "");
            responseDTO.setSettlementMethod(settlementMethod != null ? settlementMethod : "");
            responseDTO.setChargeBearer(chargeBearer != null ? chargeBearer : "");
            responseDTO.setForwardedTo(forwardedTo != null ? forwardedTo : "");
            responseDTO.setInstructedAmount(instructedAmount != null ? instructedAmount : "0");
            responseDTO.setInstructedAmountCurrency(instructedAmountCurrency != null ? instructedAmountCurrency : "");
            responseDTO.setCompletedTimestamp(completedTimestamp != null ? completedTimestamp : "");
            
            Logger.log("Payment status fetched successfully for UETR: " + uetr + ", Status: " + paymentStatus, "AUBankIntegrationService.java", "getSwiftPaymentStatus", null, Logger.INFO, groupId);
        } else {
            Logger.log("Failed to fetch payment status for UETR: " + uetr + " - " + errorMessage, "AUBankIntegrationService.java", "getSwiftPaymentStatus", null, Logger.ERROR, groupId);
        }
        
    } catch (Throwable t) {
        responseDTO.setStatus("F");
        responseDTO.setErrorCode("5000");
        responseDTO.setErrorMessage("Internal server error: " + t.getMessage());
        
        Logger.log("Exception in getSwiftPaymentStatus for UETR: " + uetr, "AUBankIntegrationService.java", "getSwiftPaymentStatus", t, Logger.CRITICAL, groupId);
    }
    
    Logger.log("Final response status: " + responseDTO.getStatus(), "AUBankIntegrationService.java", "getSwiftPaymentStatus", null, Logger.INFO, groupId);
    
    return responseDTO;
}

	
	public BranchLocatorResponseDTO getNearestBranches(BranchLocatorRequestDTO remitAPIReqDTO) throws SiteValidationException {
          
            String logname = "getNearestBranches";
            BranchLocatorResponseDTO remitAPIResDTO = new BranchLocatorResponseDTO();

    		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
    		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
    		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
    		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

    		// SiteValidation
    		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
    		SiteValidations siteValidation = new SiteValidations();
    		siteValidation.initializeValidation();
    		siteValidation.setLocale("en");
    		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
    		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
    		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
    		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
    		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

    		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
    		ArrayList<Map<String, String>> errorList = new ArrayList<>();
    		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());

    		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
    			String validationErrors = "";
    			Iterator it = returnErrorMessageText.entrySet().iterator();
    			while (it.hasNext()) {

    				Map.Entry pairs = (Map.Entry) it.next();
    				validationErrors = validationErrors + pairs.getValue() + "<br>";

    				Map<String, String> errorData = new HashMap<String, String>();
    				errorData.put("field", (String) pairs.getKey());
    				errorData.put("error", (String) pairs.getValue());

    				errorList.add(errorData);
    			}

    			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"AUBankIntegrationService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

    			siteValidationRespDTO.setStatus("F");
    			siteValidationRespDTO.setErrorCode("2072");
    			siteValidationRespDTO.setErrorMessage(
    					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
    			siteValidationRespDTO.setErrorList(errorList);
    			throw new SiteValidationException(siteValidationRespDTO);
    		}
    		// SiteValidation

    		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
    			remitAPIReqDTO.setUserId("0");

    		Map<String, String> resultMap = new HashMap<>();
    		AUBankIntegration auBankIntegration = new AUBankIntegration();

    		try 
    		{
               resultMap = auBankIntegration.branchLocator(remitAPIReqDTO);
    		} 
    		catch (Throwable t) 
    		{
    			Logger.log("4003 Error in calling branchLocator", "AUBankIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
    		}
    		ArrayList<Map<String,String>> branchList = new ArrayList<>();
    		if (resultMap == null || resultMap.isEmpty()) {
    		    remitAPIResDTO.setStatus("F");
    		    remitAPIResDTO.setErrorCode("404");
    		    remitAPIResDTO.setErrorMessage("No Nearest Branches available for given pincode");
    		    return remitAPIResDTO;
    		}

    		
    		branchList.add(resultMap);
    		remitAPIResDTO.setStatus("S");
    		remitAPIResDTO.setResponseData(branchList);
    		
    		return remitAPIResDTO;
    }
	
	public RemitAPIResponseDTO transactionHistory(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		String logname = "transactionHistory";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();

		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());

		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors,"AUBankIntegrationService.java", "SiteValidation", null, Logger.WARNING,remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(
					EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}

		if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");

		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "AUBankIntegrationService.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		ArrayList<String[]> result = new ArrayList<String[]>();
        ArrayList userData = new ArrayList();
        userData.add(remitAPIReqDTO.getRgtn());
		userData.add(remitAPIReqDTO.getGroupId());
		TransactionQueriesController txnCntrl = new TransactionQueriesController();

		try 
		{
			result = txnCntrl.transactionHistory(userData);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in calling transactionHistory", "AUBankIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		ArrayList<Map<String,String>> responseList = new ArrayList<>();
		if (result == null || result.isEmpty()) {
		    remitAPIResDTO.setStatus("F");
		    remitAPIResDTO.setErrorCode("404");
		    remitAPIResDTO.setErrorMessage("No transaction history found for given RGTN");
		    return remitAPIResDTO;
		}
		else
		{
			ArrayList<Map<String,String>> txnDataList = new ArrayList<>();
			
			if(result != null && !result.isEmpty())
			{
				Map<String,String> txnDataMap = new HashMap<>();
				String [] temp = (String[]) result.get(0);
				txnDataMap.put("txnRefNumber",temp[6] == null ? "" : temp[6]);
				txnDataMap.put("UETR",temp[4] == null ? "" : temp[4]);
				txnDataMap.put("txnScheduledFor",temp[5] == null ? "" : temp[5]);
				txnDataMap.put("txnSendAmount",temp[7] == null ? "" : temp[7]);
				responseList.add(txnDataMap);
			}
			
			for (String[] row : result) {

			    Map<String,String> map = new HashMap<>();

			    map.put("rgtn",          row[0] == null ? "" : row[0]);
			    map.put("statusCode", row[1] == null ? "" : row[1]);
			    map.put("statusRemarks", row[3] == null ? "" : row[3]);
			    map.put("UETR", row[4] == null ? "" : row[4]);
			    map.put("statusChangeDate", row[8] == null ? "" : row[8]);
			    
			    if("101".equals(row[1]))
			    {
			    	map.put("description", "Transaction Booked");
			    	map.put("statusDescription", "Transaction Booked by the customer Waiting for the customer to transfer funds into the AU Pool Account.");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    else if("152".equals(row[1]))
			    {
			    	map.put("description", "Transaction Under Review");
			    	map.put("statusDescription", "Your transaction has been successfully reviewed.");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    else if("107".equals(row[1]))
			    {
			    	map.put("description", "Ready for Processing");
			    	map.put("statusDescription", "");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    else if("190".equals(row[1]))
			    {
			    	map.put("description", "Transfer for Swift Generation");
			    	map.put("statusDescription", "Transaction transfer successful for further processing.");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    else if("192".equals(row[1]))
			    {
			    	map.put("description", "Transfer for Swift Generation");
			    	map.put("statusDescription", "Transaction processing failed. Contact the support team.");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    else if("202".equals(row[1]))
			    {
			    	map.put("description", "On Route Via");
			    	map.put("statusDescription", "Your transaction is under process by the intermediary bank.");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    else if("203".equals(row[1]))
			    {
			    	map.put("description", "Payment Credited");
			    	map.put("statusDescription", "Your transaction has been successfully processed by the bank and sent for further settlement.");
			    	map.put("recvBankName", row[9] == null ? "" : row[9]);
			    }
			    else if("301".equals(row[1]))
			    {
			    	map.put("description", "Payment Rejected");
			    	map.put("statusDescription", "There was an issue processing your transaction. Please contact support for assistance.");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    else if("307".equals(row[1]))
			    {
			    	map.put("description", "Refund Amount");
			    	map.put("statusDescription", "");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    else
			    {
			    	map.put("statusDescription", "");
			    	map.put("recvBankName", "AU Small Finance Bank");
			    }
			    

			    responseList.add(map);
			}
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setResponseData(responseList);
			return remitAPIResDTO;
		}
	}
	
	public RemitAPIResponseDTO utrDetailedInquiry(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
	    String logname = "utrDetailedInquiry";
	    AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();

	    remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
	    remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
	    remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
	    remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

	    // SiteValidation
	    RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
	    SiteValidations siteValidation = new SiteValidations();
	    siteValidation.initializeValidation();
	    siteValidation.setLocale("en");
	    siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
	    siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
	    siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
	    siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
	    siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

	    LinkedHashMap < String, String > returnErrorMessageText = siteValidation.returnErrorMessageText();
	    ArrayList < Map < String, String >> errorList = new ArrayList < > ();
	    String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());

	    if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
	        String validationErrors = "";
	        Iterator it = returnErrorMessageText.entrySet().iterator();
	        while (it.hasNext()) {

	            Map.Entry pairs = (Map.Entry) it.next();
	            validationErrors = validationErrors + pairs.getValue() + "<br>";

	            Map < String, String > errorData = new HashMap < String, String > ();
	            errorData.put("field", (String) pairs.getKey());
	            errorData.put("error", (String) pairs.getValue());

	            errorList.add(errorData);
	        }

	        Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

	        siteValidationRespDTO.setStatus("F");
	        siteValidationRespDTO.setErrorCode("2072");
	        siteValidationRespDTO.setErrorMessage(
	            EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
	        siteValidationRespDTO.setErrorList(errorList);
	        throw new SiteValidationException(siteValidationRespDTO);
	    }

	    if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
	        remitAPIReqDTO.setUserId("0");

	    Map < String, String > resultMap = new HashMap < > ();
	    AUBankIntegration auBankIntegration = new AUBankIntegration();

	    try
            {
                Map<String, String> resMap = auBankIntegration.getAccessToken(remitAPIReqDTO);

                if(null != resMap && "S".equals((String)resMap.get("status") == null ? "" : (String)resMap.get("status")))
                {
                    remitAPIReqDTO.setAccessToken((String)resMap.get("access_token") == null ? "" : (String)resMap.get("access_token"));

                    resultMap = auBankIntegration.utrDetailedInquiry(remitAPIReqDTO);
                }
            }
            catch(Throwable t)
            {
                Logger.log("4003 Error in calling utrDetailedInquiry", "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
            }
	    ArrayList < Map < String, String >> responseList = new ArrayList < > ();
	    if (resultMap == null || resultMap.isEmpty()) {
	        remitAPIResDTO.setStatus("F");
	        remitAPIResDTO.setErrorCode("404");
	        remitAPIResDTO.setErrorMessage("No transaction found for the provided UTR number.");
	        return remitAPIResDTO;
	    }

	    responseList.add(resultMap);
	    remitAPIResDTO.setStatus("S");
	    remitAPIResDTO.setResponseData(responseList);

	    return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO getSSOToken(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());
		
		siteValidation.checkMandatoryTxtbox("ssoToken", "label.common.ssoToken", remitAPIReqDTO.getSsoToken());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "AUBankIntegrationService.java","SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		try 
		{
			IntegrationsController intgCntrl = new IntegrationsController();
			
			boolean tokenExists = intgCntrl.ssoTokenExist(remitAPIReqDTO.getGroupId(),remitAPIReqDTO.getUserId(),remitAPIReqDTO.getSsoToken());

			if (tokenExists) 
			{			    
			    try
				{
					int updRes = intgCntrl.updateStatus(remitAPIReqDTO.getGroupId(),remitAPIReqDTO.getUserId());
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not update status of token" , "AUBankIntegrationService.java", "AUBankIntegrationService", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}
			    
			    remitAPIResDTO.setStatus("S");
			    remitAPIResDTO.setMessage("Token Authenticated.");
			} 
			else 
			{
				remitAPIResDTO.setStatus("F");
			    remitAPIResDTO.setErrorCode("4071");
			    remitAPIResDTO.setErrorMessage("Token Not Authenticated");
			}
		}
		catch(Throwable t)
		{
		    Logger.log("Error while calling AUBankIntegrationService API","API_Receiver.java", "ReceiverEP", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());

		    remitAPIResDTO.setStatus("F");
		    remitAPIResDTO.setErrorCode("4071");
		    remitAPIResDTO.setErrorMessage("AUBankIntegrationService API Calling Fail try later!");
		}
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO pennyDrop(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
	    String logname = "pennyDrop";
	    AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();

	    remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
	    remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
	    remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
	    remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

	    // SiteValidation
	    RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
	    SiteValidations siteValidation = new SiteValidations();
	    siteValidation.initializeValidation();
	    siteValidation.setLocale("en");
	    siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
	    siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
	    siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
	    siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
	    siteValidationRespDTO.setResponseId(remitAPIReqDTO.getUserId());

	    LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
	    ArrayList<Map<String, String>> errorList = new ArrayList<>();
	    String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());

	    if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
	        String validationErrors = "";
	        Iterator it = returnErrorMessageText.entrySet().iterator();
	        while (it.hasNext()) {

	            Map.Entry pairs = (Map.Entry) it.next();
	            validationErrors = validationErrors + pairs.getValue() + "<br>";

	            Map<String, String> errorData = new HashMap<String, String>();
	            errorData.put("field", (String) pairs.getKey());
	            errorData.put("error", (String) pairs.getValue());

	            errorList.add(errorData);
	        }

	        Logger.log("Site Validation error for Group ID  Error : : " + validationErrors, "AUBankIntegrationService.java", "SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

	        siteValidationRespDTO.setStatus("F");
	        siteValidationRespDTO.setErrorCode("2072");
	        siteValidationRespDTO.setErrorMessage(
	            EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
	        siteValidationRespDTO.setErrorList(errorList);
	        throw new SiteValidationException(siteValidationRespDTO);
	    }

	    if ("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
	        remitAPIReqDTO.setUserId("0");

	    Map<String, String> resultMap = new HashMap<>();
	    AUBankIntegration auBankIntegration = new AUBankIntegration();

	    try {
	        Map<String, String> resMap = auBankIntegration.getAccessToken(remitAPIReqDTO);

	        if (null != resMap && "S".equals((String) resMap.get("status") == null ? "" : (String) resMap.get("status"))) {
	            remitAPIReqDTO.setAccessToken((String) resMap.get("access_token") == null ? "" : (String) resMap.get("access_token"));

	            resultMap = auBankIntegration.pennyDrop(remitAPIReqDTO);
	        }
	    } catch (Throwable t) {
	        Logger.log("4003 Error in calling pennyDrop", "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	    }
	    
	    ArrayList<Map<String, String>> responseList = new ArrayList<>();
	    if (resultMap == null || resultMap.isEmpty()) {
	        remitAPIResDTO.setStatus("F");
	        remitAPIResDTO.setErrorCode("404");
	        remitAPIResDTO.setErrorMessage("Account verification failed. Please check the provided account details.");
	        return remitAPIResDTO;
	    }

	    responseList.add(resultMap);
	    remitAPIResDTO.setStatus("S");
	    remitAPIResDTO.setResponseData(responseList);

	    return remitAPIResDTO;
	}
	
	public MobileVerificationResponseDTO sendVerificationLink(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
	        String logname = "sendVerificationLink";
	        MobileVerificationResponseDTO remitAPIResDTO = new MobileVerificationResponseDTO();
	        IntegrationsController intCntrl = new IntegrationsController();
	        remitAPIResDTO.setStatus("F");
	        
	        String groupId = remitAPIReqDTO.getGroupId() == null ? "AU" : remitAPIReqDTO.getGroupId();
	        String custName = remitAPIReqDTO.getCustName() == null ? "" : remitAPIReqDTO.getCustName();
	        String mobileNumber = remitAPIReqDTO.getMobileNumber() == null ? "" : remitAPIReqDTO.getMobileNumber();
	        String count = remitAPIReqDTO.getCount() == null ? "1" : remitAPIReqDTO.getCount();
	        String apiname= "MOBILE_VERIFICATION";
	        
	        Logger.log("Inside sendVerificationLink for mobile: " + mobileNumber, "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	        
	        // Validation
	        if ("".equals(custName)) {
	            remitAPIResDTO.setStatus("F");
	            remitAPIResDTO.setErrorCode("4001");
	            remitAPIResDTO.setMessage("Customer name is required");
	            return remitAPIResDTO;
	        }
	        
	        if ("".equals(mobileNumber) || mobileNumber.length() != 10) {
	            remitAPIResDTO.setStatus("F");
	            remitAPIResDTO.setErrorCode("4002");
	            remitAPIResDTO.setMessage("Valid 10-digit mobile number is required");
	            return remitAPIResDTO;
	        }
	        
	        try {
	            // Generate unique token
	        	int    securityCodeInt = new java.util.Random().nextInt(900000) + 100000;
	        	String securityCode    = String.valueOf(securityCodeInt);
	            
	        	Logger.log("Generated securityCode for mobile: " + mobileNumber,"AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	            
	            // Get expiry time from properties (default 10 minutes)
	            String expiryMinutes = "";
	            String baseUrl = "";
				String msgContent="";
	            
	            try
				{	
					HashMap<String,String> propMap = intCntrl.getApiPropDetails(remitAPIReqDTO.getGroupId(),apiname);
					
					if(null != propMap && propMap.size() > 0)
					{
						expiryMinutes	= (propMap.get("expiryMinutes") == null ? "10" : propMap.get("expiryMinutes")).trim();
						baseUrl			= (propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl")).trim();
						msgContent   	= (propMap.get("msgContent") == null ? "" : propMap.get("msgContent"));
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
	            
	            // Prepare data for DB insert
	            ArrayList<String> userData = new ArrayList<String>();
	            userData.add(custName);        // 1
	            userData.add(mobileNumber);    // 2
	            userData.add(groupId);         // 3
	            userData.add(count);           // 4
	            userData.add(expiryMinutes);   // 5
	            userData.add(securityCode);   // 5
	            
	            // Save token to database
	          
	            int insertResult = -1;
	            
	            try {
	                insertResult = intCntrl.saveVerificationToken(userData);
	            } 
	            catch (Throwable t) {
	                Logger.log("4003 Error in saving verification token", "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            }
	            
	            if (insertResult == -1) {
	                remitAPIResDTO.setStatus("F");
	                remitAPIResDTO.setErrorCode("4004");
	                remitAPIResDTO.setMessage("Failed to generate verification link");
	                return remitAPIResDTO;
	            }
	            
	            Logger.log("Verification record saved to DB successfully with ID: " + insertResult,
	                    "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	            
	            
	            Logger.log("Verification link (baseUrl): " + baseUrl, "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	            


	            
	            //String msgContent = "Dear " + custName + ", click the link to verify your mobile number: " + verificationLink;
	            
				msgContent = msgContent.replace("{name}", custName);
				msgContent = msgContent.replace("{link}", baseUrl);
				msgContent = msgContent.replace("{code}", securityCode);

	            AUBankIntegration auIntegration = new AUBankIntegration();
	            ArrayList<String> smsData = new ArrayList<String>();
	       
	            String mobileForSMS = mobileNumber.trim();
	            mobileForSMS = mobileForSMS.replaceAll("\\+", "").replaceAll("\\s+", "");
				
	            if (mobileForSMS.length() == 12 && mobileForSMS.startsWith("91")) {
	                mobileForSMS = mobileForSMS;
	            } else if (mobileForSMS.startsWith("0") && mobileForSMS.length() == 11) {
	                mobileForSMS = "91" + mobileForSMS.substring(1);
	            } else if (mobileForSMS.length() == 10) {
	                mobileForSMS = "91" + mobileForSMS;
	            }
		         
	            smsData.add(groupId);       // 0
	            smsData.add(mobileForSMS);  // 1         
	            smsData.add(msgContent);    // 2
	            String smsStatus = "";
	            try {
	                smsStatus = auIntegration.sendSMS(smsData);
	            } catch (Throwable t) {
	                Logger.log("4005 Error in sending SMS", "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            }
	            
	            Logger.log("SMS send status: " + smsStatus, "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	            
	            if (!"Success".equals(smsStatus)) {
	                remitAPIResDTO.setStatus("F");
	                remitAPIResDTO.setErrorCode("4006");
	                remitAPIResDTO.setMessage("Failed to send verification SMS");
	                return remitAPIResDTO;
	            }
	            
	            // Success response
	            remitAPIResDTO.setStatus("SUCCESS");
	            remitAPIResDTO.setMessage("Verification link sent successfully");
	            remitAPIResDTO.setVerificationLink(baseUrl);
	            remitAPIResDTO.setMobileNumber(mobileNumber);
	            remitAPIResDTO.setVerificationStatus("PENDING");
	            
	            Logger.log("Verification link sent successfully for mobile: " + mobileNumber, 
	                "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	            
	        } catch (Throwable t) {
	            Logger.log("4007 Error in sendVerificationLink", 
	                "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            remitAPIResDTO.setStatus("F");
	            remitAPIResDTO.setErrorCode("4007");
	            remitAPIResDTO.setMessage("Internal error occurred");
	        }
	        
	        return remitAPIResDTO;
	}
	    
	public MobileVerificationResponseDTO verifyMobileCode(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
	    String logname = "verifyMobileCode";
	        MobileVerificationResponseDTO remitAPIResDTO = new MobileVerificationResponseDTO();
	        
	        remitAPIResDTO.setStatus("F");
	        
	        String groupId = remitAPIReqDTO.getGroupId() == null ? "AU" : remitAPIReqDTO.getGroupId();
	    String mobileNumber = remitAPIReqDTO.getMobileNumber() == null ? ""   : remitAPIReqDTO.getMobileNumber();
	    String securityCode = remitAPIReqDTO.getSecurityCode() == null ? ""   : remitAPIReqDTO.getSecurityCode();
	        
	    Logger.log("Inside verifyMobileCode for mobile: " + mobileNumber,
	            "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	        
	        // Validation
	    if ("".equals(mobileNumber) || mobileNumber.length() != 10) {
	        remitAPIResDTO.setStatus("F");
	        remitAPIResDTO.setErrorCode("4002");
	        remitAPIResDTO.setMessage("Valid 10-digit mobile number is required");
	        return remitAPIResDTO;
	    }
	    if ("".equals(securityCode) || securityCode.length() != 6) {
	        remitAPIResDTO.setStatus("F");
	        remitAPIResDTO.setErrorCode("4015");
	        remitAPIResDTO.setMessage("Valid 6-digit security code is required");
	            return remitAPIResDTO;
	        }
	        
	        try {
	            // Get token details from database
	            ArrayList<String> userData = new ArrayList<String>();
	        userData.add(mobileNumber);  // 0
	            userData.add(groupId);  // 1
	            
	            IntegrationsController intCntrl = new IntegrationsController();
	            ArrayList result = new ArrayList();
	            
	            try {
	            result = intCntrl.getLatestTokenByMobile(userData);
	            } catch (Throwable t) {
	            Logger.log("4012 Error in getLatestTokenByMobile",
	                    "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            }
	            
	            // Check 1: Token exists in database?
	            if (result == null || result.isEmpty()) {
	                remitAPIResDTO.setStatus("FAILED");
	            remitAPIResDTO.setErrorCode("INVALID_REQUEST");
	            remitAPIResDTO.setMessage("No verification request found for this mobile number");
	            Logger.log("No record found for mobile: " + mobileNumber,
	                    "AUBankIntegrationService.java", logname, null, Logger.WARNING, groupId);
	                return remitAPIResDTO;
	            }
	            
	            String[] tokenData = (String[]) result.get(0);
	        String   status     = tokenData[3] == null ? "" : tokenData[3];
	        String   expiresAt  = tokenData[5] == null ? "" : tokenData[5];
	        String   verifiedAt = tokenData[6] == null ? "" : tokenData[6];
	        String   dbCode     = tokenData[7] == null ? "" : tokenData[7];
	        String   attempts   = tokenData[8] == null ? "0" : tokenData[8];
	            
	        Logger.log("verifyMobileCode - Status: " + status + ", Attempts: " + attempts,
	                "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	            
	            // Check 2: Token already verified?
	            if ("VERIFIED".equals(status)) {
	                remitAPIResDTO.setStatus("FAILED");
	                remitAPIResDTO.setErrorCode("ALREADY_VERIFIED");
	                remitAPIResDTO.setMessage("This mobile number has already been verified");
	                remitAPIResDTO.setMobileNumber(mobileNumber);
	                remitAPIResDTO.setVerificationStatus("VERIFIED");
	                remitAPIResDTO.setVerifiedAt(verifiedAt);
	                return remitAPIResDTO;
	            }
	            
	            // Check 3: Token expired?
	            Timestamp currentTime = new Timestamp(System.currentTimeMillis());
	            Timestamp expiryTime = Timestamp.valueOf(expiresAt);
	            
	            if (currentTime.after(expiryTime)) {
	                remitAPIResDTO.setStatus("FAILED");
	            remitAPIResDTO.setErrorCode("CODE_EXPIRED");
	            remitAPIResDTO.setMessage("The verification code has expired. Please request a new one");
	            Logger.log("Code expired for mobile: " + mobileNumber,
	                    "AUBankIntegrationService.java", logname, null, Logger.WARNING, groupId);
	                return remitAPIResDTO;
	            }
	            
	            // Check 4: Status is PENDING?
	        if (Integer.parseInt(attempts) >= 3) {
	                remitAPIResDTO.setStatus("FAILED");
	            remitAPIResDTO.setErrorCode("MAX_ATTEMPTS");
	            remitAPIResDTO.setMessage("Maximum verification attempts exceeded. Please request a new link");
	            return remitAPIResDTO;
	        }
	        if (!securityCode.equals(dbCode)) {
	            ArrayList<String> attemptData = new ArrayList<String>();
	            attemptData.add(mobileNumber);  // 0
	            attemptData.add(groupId);       // 1
	            try {
	                intCntrl.updateAttemptCount(attemptData);
	            } catch (Throwable t) {
	                Logger.log("Error in updateAttemptCount","AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            }
	            remitAPIResDTO.setStatus("FAILED");
	            remitAPIResDTO.setErrorCode("INVALID_CODE");
	            remitAPIResDTO.setMessage("Invalid security code. Please try again");
	                return remitAPIResDTO;
	            }
	            
	            // All checks passed - Update status to VERIFIED
	            ArrayList<String> updateData = new ArrayList<String>();
	        updateData.add(mobileNumber);  // 0
	            updateData.add("VERIFIED");  // 1
	            updateData.add(groupId);     // 2
	            
	            int updateResult = -1;
	            try {
	                updateResult = intCntrl.updateTokenStatus(updateData);
	            } catch (Throwable t) {
	            Logger.log("4009 Error in updating verification status","AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            }
	            
	            if (updateResult == -1) {
	                remitAPIResDTO.setStatus("FAILED");
	                remitAPIResDTO.setErrorCode("UPDATE_FAILED");
	                remitAPIResDTO.setMessage("Failed to update verification status");
	                return remitAPIResDTO;
	            }
	            
	            // Success response
	            String verificationTime = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX").format(currentTime);
	            
	            remitAPIResDTO.setStatus("SUCCESS");
	            remitAPIResDTO.setMessage("Mobile number verified successfully");
	            remitAPIResDTO.setMobileNumber(mobileNumber);
	            remitAPIResDTO.setVerificationStatus("VERIFIED");
	            remitAPIResDTO.setVerifiedAt(verificationTime);
	            
	            Logger.log("Mobile verification successful for: " + mobileNumber, "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	            
	        } catch (Throwable t) {
	        Logger.log("4016 Error in verifyMobileCode",
	                "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            remitAPIResDTO.setStatus("FAILED");
	            remitAPIResDTO.setErrorCode("INTERNAL_ERROR");
	            remitAPIResDTO.setMessage("Internal error occurred");
	        }
	        
	        return remitAPIResDTO;
	}

	public MobileVerificationResponseDTO checkVerificationStatus(AUBankIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
	        String logname = "checkVerificationStatus";
	        MobileVerificationResponseDTO remitAPIResDTO = new MobileVerificationResponseDTO();
	        
	        remitAPIResDTO.setStatus("F");
	        
	        String groupId = remitAPIReqDTO.getGroupId() == null ? "AU" : remitAPIReqDTO.getGroupId();
	        String mobileNumber = remitAPIReqDTO.getMobileNumber() == null ? "" : remitAPIReqDTO.getMobileNumber();
	        
	        Logger.log("Inside checkVerificationStatus for mobile: " + mobileNumber, 
	            "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	        
	        // Validation
	        if ("".equals(mobileNumber)) {
	            remitAPIResDTO.setStatus("F");
	            remitAPIResDTO.setErrorCode("4011");
	            remitAPIResDTO.setMessage("Mobile number is required");
	            return remitAPIResDTO;
	        }
	        
	        try {
	            // Get latest token for mobile number
	            ArrayList<String> userData = new ArrayList<String>();
	            userData.add(mobileNumber);  // 0
	            userData.add(groupId);       // 1
	            
	            IntegrationsController intCntrl = new IntegrationsController();
	            ArrayList result = new ArrayList();
	            
	            try {
	                result = intCntrl.getLatestTokenByMobile(userData);
	            } catch (Throwable t) {
	                Logger.log("4012 Error in getting latest token", "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            }
	            
	            if (result == null || result.isEmpty()) {
	                remitAPIResDTO.setStatus("F");
	                remitAPIResDTO.setErrorCode("4013");
	                remitAPIResDTO.setMessage("No verification request found for this mobile number");
	                return remitAPIResDTO;
	            }
	            
	            String[] tokenData = (String[]) result.get(0);
	           	String status    = tokenData[3] == null ? "" : tokenData[3];
	            String expiresAt = tokenData[5] == null ? "" : tokenData[5];
	            String verifiedAt = tokenData[6] == null ? "" : tokenData[6];
	            // Check if expired
	            Timestamp currentTime = new Timestamp(System.currentTimeMillis());
	            Timestamp expiryTime = Timestamp.valueOf(expiresAt);
	            
	            if (currentTime.after(expiryTime) && !"VERIFIED".equals(status)) {
	                remitAPIResDTO.setStatus("SUCCESS");
	                remitAPIResDTO.setMessage("Verification link has expired");
	                remitAPIResDTO.setVerificationStatus("EXPIRED");
	                remitAPIResDTO.setMobileNumber(mobileNumber);
	                return remitAPIResDTO;
	            }
	            
	            // Return current status
	            remitAPIResDTO.setStatus("SUCCESS");
	            remitAPIResDTO.setVerificationStatus(status);
	            remitAPIResDTO.setMobileNumber(mobileNumber);
	            
	            if ("VERIFIED".equals(status)) {
	                remitAPIResDTO.setMessage("Mobile number verified successfully");
	                remitAPIResDTO.setVerifiedAt(verifiedAt);
	            } else if ("PENDING".equals(status)) {
	                remitAPIResDTO.setMessage("Waiting for mobile number verification");
	            }
	            
	            Logger.log("Verification status check - Status: " + status, 
	                "AUBankIntegrationService.java", logname, null, Logger.INFO, groupId);
	            
	        } catch (Throwable t) {
	            Logger.log("4014 Error in checkVerificationStatus", 
	                "AUBankIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
	            remitAPIResDTO.setStatus("F");
	            remitAPIResDTO.setErrorCode("4014");
	            remitAPIResDTO.setMessage("Internal error occurred");
	        }
	        
	        return remitAPIResDTO;
	}

}
