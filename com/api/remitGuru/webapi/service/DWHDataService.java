package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class DWHDataService {

	private SQLRepository repository;
	private EncryptionDecryption2 encDec = null;

//	private static String key = EnvProperties.getPropertyValue("DWH_AES_KEY");
//	private static String iv =  EnvProperties.getPropertyValue("DWH_AES_IV");

	public DWHDataService() {
		repository = new SQLRepository();
	}

	public ArrayList<String[]> executeQuery(String queryName, String toDate, String fromDate, String groupId) {

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<>();

		params.add(groupId);
		paramTypes.add(0);

		params.add(fromDate);
		paramTypes.add(0);
		params.add(toDate);
		paramTypes.add(0);
		
		if(groupId.equals("IUK") && queryName.equals("DWH_M014002_PERS_BENEFICIARY"))
		{
			params.add(groupId);
			paramTypes.add(0);
			params.add(fromDate);
			paramTypes.add(0);
			params.add(toDate);
			paramTypes.add(0);
		}

		try {

			result = this.repository.getRepositoryItemsFromFile(queryName+"_"+groupId, params, paramTypes, groupId);

		} catch (Throwable t) {
			Logger.log("Error in reports", "Reports.java", "Reports", t, Logger.CRITICAL, groupId);
		} finally {
			params = null;
			paramTypes = null;
		}

		return result;

	}

	public ArrayList<Map<String, String>> mapRowsToObject(ArrayList<String[]> data, String groupId) {

		String[] headers = data.get(0);
		ArrayList<Map<String, String>> records = new ArrayList<>();
		try {
			this.encDec = EncryptionDecryption2.getEncryptionDecryption();

			for (int i = 1; i < data.size(); i++) {

				Map<String, String> pairs = new HashMap<>();
				String[] values = data.get(i);
				for (int j = 0; j < headers.length; j++) {
					if (headers[j].indexOf("dataDec#") > -1) {

						String val = values[j];
						if(null != val && !"".equals(val)) {							
							val = encDec.decryptString(val);
							val = val.trim();
							
							if(val.endsWith(","))
							{
								val = val.substring(0,val.length()-1).trim();
							}
							
							if(val.endsWith(","))
							{
								val = val.substring(0,val.length()-1).trim();
							}
						}
						
						String header = headers[j].substring(headers[j].indexOf("#") + 1, headers[j].length());// .replaceAll("_"," ");

						pairs.put(header, val);

					} else {
						
						String val = values[j];
						
						if(null != val && !"".equals(val)) {
							val = val.trim();
							
							if(val.endsWith(","))
							{
								val = val.substring(0,val.length()-1).trim();
							}
							
							if(val.endsWith(","))
							{
								val = val.substring(0,val.length()-1).trim();
							}
						}
						
						pairs.put(headers[j], val);
					}
				}
				records.add(pairs);
			}
		} catch (Throwable t) {
			Logger.log("Error while decyrpting DWH query", "DWHDataService.java", "DWHDataService", t, Logger.CRITICAL, groupId);
		}
		return records;
	}

//	public String encryptResponse(String response) {
//		return this.encrypt(response.getBytes(StandardCharsets.UTF_8));
//	}
//
//	public String decryptRequest(String request) {
//		return this.decrypt(request.getBytes(StandardCharsets.UTF_8));
//	}
//
//	private String encrypt(byte[] plainText) {
//		try {
//			MessageDigest md = MessageDigest.getInstance("SHA-256");
//			byte[] thedigest = md.digest(key.getBytes(StandardCharsets.UTF_8));
//			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
//			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//			cipher.init(Cipher.ENCRYPT_MODE, skey, new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
//			byte[] cipherText = new byte[cipher.getOutputSize(plainText.length)];
//			int ctLength = cipher.update(plainText, 0, plainText.length, cipherText, 0);
//			cipher.doFinal(cipherText, ctLength);
//
//			return Base64.getEncoder().encodeToString(cipherText);
//
//		} catch (Exception e) {
//			throw new RuntimeException("Error encrypting text");
//		}
//	}
//
//	private String decrypt(byte[] encryptedText) {
//
//		try {
//
//			MessageDigest md = MessageDigest.getInstance("SHA-256");
//			byte[] thedigest = md.digest(key.getBytes(StandardCharsets.UTF_8));
//			SecretKeySpec skey = new SecretKeySpec(thedigest, "AES");
//			Cipher dcipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//			dcipher.init(Cipher.DECRYPT_MODE, skey, new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
//			byte[] clearbyte = dcipher.doFinal(Base64.getDecoder().decode(encryptedText));
//
//			return new String(clearbyte);
//		} catch (Exception e) {
//			Logger.log("Error in decrypt() : ", "DWHDataService.java", "DWHDataService", e, Logger.CRITICAL);
//			throw new RuntimeException("Error decrypting text");
//		}
//	}

}