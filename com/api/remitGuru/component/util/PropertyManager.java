package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Properties;
import java.util.UUID;

import org.apache.commons.codec.binary.Base64;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SQLRepositoryController;

public class PropertyManager {
	private SQLRepositoryController repository;
	private String dbKey = "";
	private String fileKey = "";
	private String propFileName = Constants.configFilePath + "AvenuesSecKey.properties";
	private static String logLevel = "";

	public PropertyManager() {
		repository = new SQLRepositoryController();
	}

	public static String getLogLevel() {
		if (logLevel == null || logLevel.equals(""))
			logLevel = EnvProperties.getValue("loglevel");

		return logLevel;
	}

	public String addProperty(String groupId, String prpName, String prpDesc, String prpValue, String secureFlag, String remarks, String isActive, String createdBy, String type, String isEditable, String isUAM) {
		
		return addProperty(groupId, prpName, prpDesc, prpValue, secureFlag, remarks, isActive, createdBy, type, "", "", isEditable, isUAM);
	}

	public String addProperty(String groupId, String prpName, String prpDesc, String prpValue, String secureFlag, String remarks, String isActive, String createdBy, String type, String lastPropValue, String action, String isEditable, String isUAM) {
		
		return encrypt(groupId, prpName, prpDesc, prpValue, secureFlag, remarks, isActive, createdBy, type, lastPropValue, action, isEditable, isUAM);
	}

	public String getPropertyValue(String prpName, String groupId) {
		
		boolean isActive = false;
		return getPropertyValue(prpName, groupId, isActive);
	}

	public String getPropertyValue(String prpName, String groupId, boolean isActive) {
		
		return decrypt(prpName, groupId, isActive);
	}

	private ArrayList<String> getEncryptionKeys() {
		dbKey = getDatabaseKeyPart();
		fileKey = getFileKeyPart();

		ArrayList<String> keys = new ArrayList<String>();
		keys.add(dbKey + fileKey); // Password
		keys.add(fileKey + dbKey); // IV Vector

		dbKey = Base64.encodeBase64String(dbKey.getBytes());
		fileKey = Base64.encodeBase64String(fileKey.getBytes());

		return keys;
	}

	private ArrayList<String> getDecryptionKeys(String prpName, String groupId, boolean isActive) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<?> selResult = new ArrayList<>();
		ArrayList<String> keys = new ArrayList<String>();

		try {
			/*
			 * selQry.append(" SELECT am.propertyValue , ");
			 * selQry.append(" km.propKeyValue	, am.secureFlag, am.propId		");
			 * selQry.append("	FROM PropertyMaster am, PropKeyMaster km ");
			 * selQry.append(" WHERE propertyName = ? ");
			 * selQry.append(" and am.propId = km.propId ");
			 * selQry.append(" and am.groupId = ? ");
			 */
			// Use it only when we are using property file concept

			selQry.append(" SELECT							");
			selQry.append(" 	pm.propertyValue, 			");
			selQry.append(" 	pkm.propKeyValue, 			");
			selQry.append(" 	pm.secureFlag,				");
			selQry.append(" 	pm.propId,					");
			selQry.append(" 	pks.propKeyValue 			");
			selQry.append("	FROM 							");
			selQry.append("		PropertyMaster pm,			");
			selQry.append("		PropKeyMaster pkm, 			");
			selQry.append("		PropKeySlave pks			");
			selQry.append(" WHERE 							");
			selQry.append(" 	pm.propertyName = ? 		");
			selQry.append(" AND pm.propId = pkm.propId 		");
			selQry.append(" AND pm.propId = pks.propId 		");
			selQry.append(" AND pkm.propId = pks.propId 	");
			selQry.append(" AND pm.groupId = ? 				");

			if (isActive)
				selQry.append(" AND pm.isActive = 'Y'		");

			params.add(prpName);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			// Logger.log(" getDecryptionKeys -> selQry : " + selQry+"\n params :: "+params, "PropertyManager.java", "PropertyManager", null, Logger.INFO);

			selResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			if (selResult != null && selResult.size() > 0) {
				String[] temp = (String[]) selResult.get(0);
				String prpEncryptedVal = temp[0] == null ? "" : temp[0];
				String dbSecureKey = temp[1] == null ? "" : temp[1];
				String dbSecureFlag = temp[2] == null ? "" : temp[2];
//				String dbAttID = temp[3] == null ? "" : temp[3];
				String fileSecuredKey = temp[4] == null ? "" : temp[4];

				// String fileSecuredKey = getKeyFromProp(dbAttID, groupId); // Use it only when
				// we are using property file concept

				byte[] fileDecodedByte = Base64.decodeBase64(fileSecuredKey);
				fileSecuredKey = new String(fileDecodedByte);

				byte[] dbDecodedByte = Base64.decodeBase64(dbSecureKey);
				dbSecureKey = new String(dbDecodedByte);

				keys.add(dbSecureKey + fileSecuredKey); // Password
				keys.add(fileSecuredKey + dbSecureKey); // IV Vector
				keys.add(prpEncryptedVal);
				keys.add(dbSecureFlag);

				// Logger.log(" getDecryptionKeys -> dbSecureKey : " + dbSecureKey + "\nfileSecuredKey : " + fileSecuredKey + "\n prpEncryptedVal : " + dbSecureKey +"\n dbSecureFlag : " + dbSecureKey, "PropertyManager.java", "PropertyManager", null, Logger.CONF);

				return keys;
			}
		} catch (Throwable t) {
			Logger.log("Error in getDecryptionKeys.. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}

		return keys;
	}

	private String getKeyFromProp(String prpName, String groupId) {
		
		String propVal = "";
		try {
			propVal = EnvProperties.getPropertyValue(propFileName, prpName);

			// Logger.log("propVal : " + propVal, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
		} catch (Exception e) {
			Logger.log("Error getKeyFromProp " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", e, Logger.CRITICAL);
		}
		return propVal;
	}

	private String getDatabaseKeyPart() {
		//String shortDBUUID = RandomStringUtils.random(8, UUID.randomUUID().toString());
		String shortDBUUID = UUID.randomUUID().toString().replace("-","").substring(0, 8);
		return shortDBUUID;
	}

	private String getFileKeyPart() {
		//String shortFileUUID = RandomStringUtils.random(8, UUID.randomUUID().toString());
		String shortFileUUID = UUID.randomUUID().toString().replace("-","").substring(0, 8);
		return shortFileUUID;
	}

	private String encrypt(String groupId, String prpName, String prpDesc, String prpValue, String secureFlag,String remarks, String isActive, String createdBy, String type, String lastPropValue, String action, String isEditable, String isUAM) {
		
		String encryptedVal = "";
		int updtResult = -9;

		try {

			if (secureFlag.equalsIgnoreCase("y") && !prpName.equals("") && !prpValue.equals("")) {
				ArrayList<String> keys = getEncryptionKeys();
//				IvParameterSpec iv = new IvParameterSpec(keys.get(0).getBytes("UTF-8"));
//				SecretKeySpec skeySpec = new SecretKeySpec(keys.get(1).getBytes("UTF-8"), "AES");
//
//				Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
//				cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);
//
//				byte[] encrypted = cipher.doFinal(prpValue.getBytes());
//
//				encryptedVal = Base64.encodeBase64String(encrypted);
				
				encryptedVal = CryptoUtils.encryptData(groupId, keys, prpValue);
				
			} else {
				encryptedVal = prpValue;
			}

			if (type.equals("INSERT")) {
				updtResult = addKeysInMaster(groupId, prpName, prpDesc, encryptedVal, secureFlag, remarks, isActive, createdBy, isEditable, isUAM);
			}

			/*
			 * if(type.equals("UPDATE")) updtResult = upadteKeysInMaster(groupId, prpName,
			 * encryptedVal,secureFlag, remarks, isActive, createdBy);
			 */

			if (type.equals("CHECKERUPDATE") || type.equals("CHECKERUPDATENEW")) {
				updtResult = chekerUpadteKeysInMaster(groupId, prpName, prpDesc, encryptedVal, secureFlag, remarks, isActive, createdBy, lastPropValue, action, isEditable);

				encryptedVal = lastPropValue;

				if (secureFlag.equals("N") && updtResult > 0) {

					int result = updateKeyMst(prpName, createdBy, groupId);

					if (result > 0) {
						updatePropKeyMst(prpName, createdBy, groupId);
					}

				}
			}

			if (updtResult > 0 && !type.equals("CHECKERUPDATENEW")) {
				int result = updateKeyMaster(prpName, createdBy, groupId);

				if (result > 0) {
					updatePropKeyMaster(prpName, createdBy, groupId);
					// updatePropFile(prpName, groupId); // Use it only when we are using property
					// file concept
				}
			}
		} catch (Exception ex) {
			Logger.log("Error in encrypt " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", ex, Logger.CRITICAL);
		} finally {
			dbKey = "";
			fileKey = "";
		}

		// Logger.log("encryptedVal " + prpName + " - " + encryptedVal,
		// "PropertyManager.java", "PropertyManager", null, Logger.INFO, groupId);

		return encryptedVal;
	}

	private void updatePropFile(String prpName, String groupId) {
		try {
			String data = "";
			String dbAttID = "";
			if (!new File(propFileName).exists()) {
				FileOutputStream out1 = new FileOutputStream(propFileName);
				out1.write(data.getBytes());
				out1.flush();
				out1.close();
			}

			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer selQry = new StringBuffer();
			ArrayList<?> selResult = new ArrayList<>();

			try {
				selQry.append(" SELECT  				");
				selQry.append(" propId					");
				selQry.append("	FROM PropertyMaster  	");
				selQry.append(" WHERE propertyName = ? 	");
				selQry.append(" AND groupId = ? 		");

				params.add(prpName);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);

				selResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);

				if (selResult != null && selResult.size() > 0) {
					String[] temp = (String[]) selResult.get(0);
					dbAttID = temp[0];
				}
			} catch (Throwable t) {
				Logger.log("Error updatePropFile " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
			} finally {
				selQry = null;
				params = null;
				paramTypes = null;
			}

			if (!dbAttID.equals("")) {
				FileInputStream in = new FileInputStream(propFileName);
				Properties props = new Properties();
				props.load(in);
				in.close();

				FileOutputStream out = new FileOutputStream(propFileName);
				props.setProperty(dbAttID, fileKey);
				props.store(out, null);
				out.flush();
				out.close();
			}
		} catch (Exception e) {
			Logger.log("Error updatePropFile 2 " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", e, Logger.CRITICAL);
		}
	}

	private int updatePropKeyMaster(String prpName, String createdBy, String groupId) {
		int updtResult = -1;

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<?> selResult = new ArrayList<>();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try {
			selQry.append(" SELECT propId			");
			selQry.append("	FROM PropertyMaster		");
			selQry.append(" WHERE propertyName = ? 	");
			selQry.append(" AND groupId = ? 		");

			params.add(prpName);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			selResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);

			// Logger.log("updatePropKeyMaster : selQry : " + selQry.toString() + "\n params : " + params + " selResult = " + selResult.size(), "PropertyManager.java", "PropertyManager", null, Logger.INFO);
			if (selResult != null && selResult.size() > 0) {
				String[] temp = (String[]) selResult.get(0);
				String tableName = "PropKeySlave";

				boolean isExist = checkRecordExist(temp[0], groupId, tableName);

				if (isExist) {
					ArrayList<Object> updtParams = new ArrayList<Object>();
					ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
					StringBuffer updtQry = new StringBuffer();

					try {
						updtQry.append(" UPDATE PropKeySlave  		");
						updtQry.append(" SET  						");
						updtQry.append(" 	propKeyValue = ?, 		"); // 0
						updtQry.append(" 	updatedBy = ?, 			"); // 1
						updtQry.append(" 	updatedDate = " + currentdatetime +" ");
						updtQry.append(" WHERE  					");
						updtQry.append("   propId = ? 				"); // 2

						updtParams.add(fileKey); // 0
						updtParamTypes.add(0);
						updtParams.add(createdBy); // 1
						updtParamTypes.add(0);
						updtParams.add(temp[0]); // 2
						updtParamTypes.add(0);

						Logger.log("updatePropKeyMaster : updtQuery :  " + updtQry.toString() + "\n updtParams : " + updtParams, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
						updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, groupId);

						// Logger.log("updatePropKeyMaster : updtQuery : " + updtQry.toString() + "\n updtParams : " + updtParams+ "\n updtResult = " + updtResult, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("updatePropKeyMaster : Error while updating Ripple transaction .. ", "PropertyManager.java", "PropertyManager", null, Logger.INFO);
					} finally {
						updtQry = null;
						updtParams = null;
						updtParamTypes = null;
					}
				} else {
					String insertQuery = "insert into PropKeySlave (propId, propKeyValue, isActive, createdBy, createdDate) values (";

					ArrayList<Object> insParams = new ArrayList<Object>();
					ArrayList<Integer> insParamTypes = new ArrayList<Integer>();
					StringBuffer insQry = new StringBuffer();

					try {
						insQry.append(insertQuery);
						insQry.append("?, ?, ?, ?, " + currentdatetime +" ");
						insQry.append(" ) ");

						insParams.add(temp[0]);
						insParamTypes.add(0);
						insParams.add(fileKey);
						insParamTypes.add(0);
						insParams.add("Y");
						insParamTypes.add(0);
						insParams.add(createdBy);
						insParamTypes.add(0);

						updtResult = repository.executeQuery(insQry, insParams, insParamTypes, groupId);
					} catch (Throwable t) {
						Logger.log("updatePropKeyMaster : Error while inserting into PropKeyMaster .. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
					} finally {
						insQry = null;
						insParams = null;
						insParamTypes = null;
					}
				}
			}
		} catch (Throwable t) {
			Logger.log("Error in updatePropKeyMaster .. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}
		return updtResult;
	}

	private int updatePropKeyMst(String prpName, String createdBy, String groupId) {
		int updtResult = -1;

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<?> selResult = new ArrayList<>();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try {
			selQry.append(" SELECT propId			");
			selQry.append("	FROM PropertyMaster		");
			selQry.append(" WHERE propertyName = ? 	");
			selQry.append(" AND groupId = ? 		");

			params.add(prpName);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			selResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);

			// Logger.log("updatePropKeyMaster : selQry : " + selQry.toString() + "\n params : " + params + " selResult = " + selResult.size(), "PropertyManager.java",  "PropertyManager", null, Logger.INFO);
			if (selResult != null && selResult.size() > 0) {
				String[] temp = (String[]) selResult.get(0);
				String tableName = "PropKeySlave";

				boolean isExist = checkRecordExist(temp[0], groupId, tableName);

				if (isExist) {
					ArrayList<Object> updtParams = new ArrayList<Object>();
					ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
					StringBuffer updtQry = new StringBuffer();

					try {
						updtQry.append(" UPDATE PropKeySlave  		");
						updtQry.append(" SET  						");
						updtQry.append(" 	propKeyValue = '', 		"); // 0
						updtQry.append(" 	updatedBy = ?, 			"); // 1
						updtQry.append(" 	updatedDate = " + currentdatetime +" ");
						updtQry.append(" WHERE  					");
						updtQry.append("   propId = ? 				"); // 2

						updtParams.add(createdBy); // 1
						updtParamTypes.add(0);
						updtParams.add(temp[0]); // 2
						updtParamTypes.add(0);

						Logger.log("updatePropKeyMaster : updtQuery :  " + updtQry.toString() + "\n updtParams : " + updtParams, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
						updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, groupId);

						// Logger.log("updatePropKeyMaster : updtQuery : " + updtQry.toString() + "\n updtParams : " + updtParams+ "\n updtResult = " + updtResult, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("updatePropKeyMaster : Error while updating Ripple transaction .. ", "PropertyManager.java", "PropertyManager", null, Logger.INFO);
					} finally {
						updtQry = null;
						updtParams = null;
						updtParamTypes = null;
					}
				}

			}
		} catch (Throwable t) {
			Logger.log("Error in updatePropKeyMaster .. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}
		return updtResult;
	}

	private int updateKeyMst(String prpName, String createdBy, String groupId) {
		int updtResult = -1;

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<?> selResult = new ArrayList<>();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {
			selQry.append(" SELECT propId			");
			selQry.append("	FROM PropertyMaster		");
			selQry.append(" WHERE propertyName = ? 	");
			selQry.append(" AND groupId = ? 		");

			params.add(prpName);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			selResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			if (selResult != null && selResult.size() > 0) {
				String[] temp = (String[]) selResult.get(0);
				String tableName = "PropKeyMaster";

				boolean isExist = checkRecordExist(temp[0], groupId, tableName);

				if (isExist) {
					ArrayList<Object> updtParams = new ArrayList<Object>();
					ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
					StringBuffer updtQry = new StringBuffer();

					try {
						updtQry.append(" UPDATE PropKeyMaster  		");
						updtQry.append(" SET  						");
						updtQry.append(" 	propKeyValue = '', 		"); // 0
						updtQry.append(" 	updatedBy = ?, 			"); // 1
						updtQry.append(" 	updatedDate = " + currentdatetime +" ");
						updtQry.append(" WHERE  					");
						updtQry.append("   propId = ? 				"); // 2

						updtParams.add(createdBy); // 1
						updtParamTypes.add(0);
						updtParams.add(temp[0]); // 2
						updtParamTypes.add(0);

						Logger.log("updateKeyMaster : updtQuery :  " + updtQry.toString() + "\n updtParams = " + updtParams, "PropertyManager.java", "PropertyManager", null, Logger.INFO);

						updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, groupId);

						// Logger.log("updateKeyMaster : updtQuery : " + updtQry.toString() + "\n updtResult = " + updtResult, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("updateKeyMaster : Error while updating Ripple transaction .. ", "PropertyManager.java", "PropertyManager", null, Logger.INFO);
					} finally {
						updtQry = null;
						updtParams = null;
						updtParamTypes = null;
					}
				}

			}
		} catch (Throwable t) {
			Logger.log("Error in updateKeyMaster.. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}
		return updtResult;
	}

	private int updateKeyMaster(String prpName, String createdBy, String groupId) {
		int updtResult = -1;

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<?> selResult = new ArrayList<>();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {
			selQry.append(" SELECT propId			");
			selQry.append("	FROM PropertyMaster		");
			selQry.append(" WHERE propertyName = ? 	");
			selQry.append(" AND groupId = ? 		");

			params.add(prpName);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			selResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			if (selResult != null && selResult.size() > 0) {
				String[] temp = (String[]) selResult.get(0);
				String tableName = "PropKeyMaster";

				boolean isExist = checkRecordExist(temp[0], groupId, tableName);

				if (isExist) {
					ArrayList<Object> updtParams = new ArrayList<Object>();
					ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
					StringBuffer updtQry = new StringBuffer();

					try {
						updtQry.append(" UPDATE PropKeyMaster  		");
						updtQry.append(" SET  						");
						updtQry.append(" 	propKeyValue = ?, 		"); // 0
						updtQry.append(" 	updatedBy = ?, 			"); // 1
						updtQry.append(" 	updatedDate = " + currentdatetime +" ");
						updtQry.append(" WHERE  					");
						updtQry.append("   propId = ? 				"); // 2

						updtParams.add(dbKey); // 0
						updtParamTypes.add(0);
						updtParams.add(createdBy); // 1
						updtParamTypes.add(0);
						updtParams.add(temp[0]); // 2
						updtParamTypes.add(0);

						Logger.log("updateKeyMaster : updtQuery :  " + updtQry.toString() + "\n updtParams = " + updtParams, "PropertyManager.java", "PropertyManager", null, Logger.INFO);

						updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, groupId);

						// Logger.log("updateKeyMaster : updtQuery : " + updtQry.toString() + "\nupdtResult = " + updtResult, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("updateKeyMaster : Error while updating Ripple transaction .. ", "PropertyManager.java", "PropertyManager", null, Logger.INFO);
					} finally {
						updtQry = null;
						updtParams = null;
						updtParamTypes = null;
					}
				} else {
					String insertQuery = "insert into PropKeyMaster (propId, propKeyValue, isActive, createdBy, createdDate) values (";

					ArrayList<Object> insParams = new ArrayList<Object>();
					ArrayList<Integer> insParamTypes = new ArrayList<Integer>();
					StringBuffer insQry = new StringBuffer();

					try {
						insQry.append(insertQuery);
						insQry.append("?, ?, ?, ?, " + currentdatetime +" ");
						insQry.append(" ) ");

						insParams.add(temp[0]);
						insParamTypes.add(0);
						insParams.add(dbKey);
						insParamTypes.add(0);
						insParams.add("Y");
						insParamTypes.add(0);
						insParams.add(createdBy);
						insParamTypes.add(0);

						updtResult = repository.executeQuery(insQry, insParams, insParamTypes, groupId);
					} catch (Throwable t) {
						Logger.log("Error while inserting into PropKeyMaster .. " + prpName + " - " + groupId, "PropertyMaster.java", "PropertyMaster", t, Logger.CRITICAL);
					} finally {
						insQry = null;
						insParams = null;
						insParamTypes = null;
					}
				}
			}
		} catch (Throwable t) {
			Logger.log("Error in updateKeyMaster.. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}
		return updtResult;
	}

	private boolean checkRecordExist(String propId, String groupId, String tableName) {
		boolean isExist = false;

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<?> selResult = new ArrayList<>();

		try {
			selQry.append(" SELECT propId	");
			selQry.append("	FROM  			");
			selQry.append(" " + tableName + "  ");
			selQry.append(" WHERE propId = ? ");

			params.add(propId);
			paramTypes.add(0);

			selResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			if (selResult != null && selResult.size() > 0) {
				isExist = true;
			}

			Logger.log("checkRecordExist : tableName: " + tableName + "  selQry :  " + selQry.toString() + "\n selResult = " + selResult.size() + "\n isExist : " + isExist, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in checkRecordExist .. - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}

		return isExist;
	}

	private int addKeysInMaster(String groupId, String prpName, String prpDesc, String encryptedKey, String secureFlag, String remarks, String isActive, String createdBy, String isEditable, String isUAM) {
		String insertQuery = "insert into PropertyMaster (groupId, propertyName,propertyDesc, propertyValue, secureFlag, remarks, isActive, createdBy, createdDate, status, action, isEditable,ISUAMPROPERTY,updatedDate) values (";

		ArrayList<Object> insParams = new ArrayList<Object>();
		ArrayList<Integer> insParamTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try {
			insQry.append(insertQuery);
			insQry.append("?, ?, ?, ?, ?, ?, ?, ?, " + currentdatetime +",?,?,?,?," + currentdatetime +"");
			insQry.append(" ) ");

			insParams.add(groupId);
			insParamTypes.add(0);
			insParams.add(prpName);
			insParamTypes.add(0);
			insParams.add(prpDesc);
			insParamTypes.add(0);
			insParams.add(encryptedKey);
			insParamTypes.add(0);
			insParams.add(secureFlag);
			insParamTypes.add(0);
			insParams.add(remarks);
			insParamTypes.add(0);
			insParams.add(isActive);
			insParamTypes.add(0);
			insParams.add(createdBy);
			insParamTypes.add(0);
			insParams.add("U");
			insParamTypes.add(0);
			insParams.add("N");
			insParamTypes.add(0);
			insParams.add(isEditable);
			insParamTypes.add(0);
			insParams.add(isUAM);
			insParamTypes.add(0);

			Logger.log("addKeysInMaster insQry :: " + insQry.toString() + " \n params :: " + insParams.toString(), "PropertyManager.java", "PropertyManager", null, Logger.INFO);
			try {
				insertResult = repository.executeQuery(insQry, insParams, insParamTypes, groupId);
			} catch (Exception e) {
				Logger.log("Exception while inserting in addKeysInMaster .. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", e, Logger.CRITICAL);
			}

		} catch (Throwable t) {
			Logger.log("Error while inserting in addKeysInMaster .. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", t, Logger.CRITICAL);
		} finally {
			insQry = null;
			insParams = null;
			insParamTypes = null;
		}

		return insertResult;
	}

	private int upadteKeysInMaster(String groupId, String prpName, String prpDesc, String encryptedValue,String secureFlag, String remarks, String isActive, String createdBy, String isEditable) {
		
		Logger.log("Inside  : upadteKeysInMaster ", "PropertyManager.java", "PropertyManager", null, Logger.INFO);

		ArrayList<Object> updtParams = new ArrayList<Object>();
		ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
		StringBuffer updtQry = new StringBuffer();
		int updtResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {
			updtQry.append(" UPDATE PropertyMaster 				");
			updtQry.append(" SET  								");
			updtQry.append(" 	groupId = ?, 					"); // 0
			updtQry.append(" 	modifiedValue = ?, 				"); // 1
			updtQry.append(" 	secureFlag = ?, 				"); // 2
			updtQry.append(" 	remarks = ?, 					"); // 3
			updtQry.append(" 	isActive = ?, 					"); // 4
			updtQry.append(" 	updatedBy = ?, 					"); // 5
			updtQry.append(" 	modifiedBy = ?, 				"); // 6
			updtQry.append(" 	status = 'M', 					"); // 7
			updtQry.append(" 	updatedDate = " + currentdatetime +", 	");// 8
			updtQry.append(" 	propertyDesc = ?, 				"); // 8
			updtQry.append(" 	isEditable = ?	 				"); // 9
			updtQry.append(" WHERE  							");
			updtQry.append("   propertyName = ? 				"); // 3

			updtParams.add(groupId); // 0
			updtParamTypes.add(0);
			updtParams.add(encryptedValue); // 1
			updtParamTypes.add(0);
			updtParams.add(secureFlag); // 2
			updtParamTypes.add(0);
			updtParams.add(remarks); // 3
			updtParamTypes.add(0);
			updtParams.add(isActive); // 4
			updtParamTypes.add(0);
			updtParams.add(createdBy); // 5
			updtParamTypes.add(0);
			updtParams.add(createdBy); // 6 modifiedBy
			updtParamTypes.add(0);
			updtParams.add(prpDesc); // 6
			updtParamTypes.add(0);
			updtParams.add(isEditable); // 6
			updtParamTypes.add(0);
			updtParams.add(prpName); // 6
			updtParamTypes.add(0);

			Logger.log("updtQuery :  " + updtQry.toString() + "\n updtParams :  " + updtParams, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
			updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, groupId);

			// Logger.log("updtQuery : " + updtQry.toString() + "\n updtResult = " + updtResult, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error while updating Ripple transaction .. ", "PropertyManager.java", "PropertyManager", null, Logger.INFO);
		} finally {
			updtQry = null;
			updtParams = null;
			updtParamTypes = null;
		}

		return updtResult;
	}

	private String decrypt(String prpName, String groupId, boolean isActive) {
		return getDecryptedKey(prpName, groupId, isActive);
	}

	private String getDecryptedKey(String prpName, String groupId, boolean isActive) 
	{
		String decyptedVal = "";
		//Logger.log("getDecryptedKey -> prpName .. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", null, Logger.CRITICAL);
		try 
		{
			ArrayList<String> keys = getDecryptionKeys(prpName, groupId, isActive);
			//Logger.log("keys :  " + keys.toString(), "PropertyManager.java", "PropertyManager", null, Logger.INFO);
			
			
			if(keys != null && keys.size() > 0)
			{
				if(keys.get(3).trim().equalsIgnoreCase("Y"))
				{
//					IvParameterSpec iv 		= new IvParameterSpec(keys.get(0).getBytes("UTF-8"));
//					SecretKeySpec skeySpec 	= new SecretKeySpec(keys.get(1).getBytes(), "AES");
//		
//					Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
//					cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
//		
//					byte[] original = cipher.doFinal(Base64.decodeBase64(keys.get(2)));
//		
//					decyptedVal = new String(original);
					
					decyptedVal = CryptoUtils.decryptData(groupId, keys);
				}
				else
				{
					decyptedVal = keys.get(2);
				}
			}
		} 
		catch (Exception ex) 
		{
			Logger.log("Error in getDecryptedKey .. " + prpName + " - " + groupId, "PropertyManager.java", "PropertyManager", ex, Logger.CRITICAL);
		}
		
		//Logger.log("decyptedVal.. " + prpName + " - " + decyptedVal, "PropertyManager.java", "PropertyManager", null, Logger.INFO);

		return decyptedVal;
	}

	private int chekerUpadteKeysInMaster(String groupId, String prpName, String prpDesc, String encryptedValue, String secureFlag, String remarks, String isActive, String createdBy, String lastPropValue, String action, String isEditable) {
		Logger.log(" chekerUpadteKeysInMaster -> groupId : " + groupId + "\n prpName : " + prpName + " \n encryptedValue : " + encryptedValue + " \n secureFlag : " + secureFlag + "\n remarks : " + remarks + "\n isActive :" + isActive + "\n createdBy :" + createdBy + "\n lastPropValue::" + lastPropValue + "\n action::" + action, "PropertyManager.java", "PropertyManager", null, Logger.INFO);

		ArrayList<Object> updtParams = new ArrayList<Object>();
		ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
		StringBuffer updtQry = new StringBuffer();
		int updtResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		// Logger.log("chekerUpadteKeysInMaster -> propValue : " + lastPropValue+"\n encryptedValue::"+encryptedValue, "PropertyManager.java", "PropertyManager",  null, Logger.INFO);

		try {
			if (action.equalsIgnoreCase("N")) {
				updtQry.append(" UPDATE PropertyMaster 					");
				updtQry.append(" SET  									");
				updtQry.append(" 	status = 'A', 						");
				updtQry.append(" 	updatedBy = ?, 						");
				updtQry.append(" 	updatedDate = " + currentdatetime +" 		");
				updtQry.append(" WHERE  								");
				updtQry.append("   propertyName = ? 					");

				updtParams.add(createdBy); // 0
				updtParamTypes.add(0);
				updtParams.add(prpName); // 1
				updtParamTypes.add(0);
			} else {
				if (lastPropValue != null && lastPropValue != "") {
					updtQry.append(" UPDATE PropertyMaster 					");
					updtQry.append(" SET  									");
					updtQry.append(" 	modifiedValue = '', 				"); // 0
					updtQry.append(" 	modifiedBy = '', 					"); // 1
					updtQry.append(" 	status = 'A', 						"); // 2
					updtQry.append(" 	groupId = ?, 						"); // 3

					if (!encryptedValue.equals(""))
						updtQry.append(" 	propertyValue = ?, 					"); // 4

					if (!secureFlag.equals(""))
						updtQry.append(" 	secureFlag = ?, 				"); // 5

					updtQry.append(" 	checkersRemarks = ?, 				"); // 6

					if (!isActive.equals(""))
						updtQry.append(" 	isActive = ?, 					"); // 7

					updtQry.append(" 	updatedBy = ?, 						"); // 8
					updtQry.append(" 	lastModifiedValue = ?, 				"); // 9
					updtQry.append(" 	lastModifiedBy = ?, 				"); // 10
					updtQry.append(" 	lastModifiedDate = updatedDate	 	"); // 11
					updtQry.append(" 	,updatedDate = " + currentdatetime +" 		");// 12

					if (!prpDesc.equals(""))
						updtQry.append(" 	,propertyDesc = ?	 			"); // 13

					if (!isEditable.equals(""))
						updtQry.append(" 	,isEditable = ? 					"); // 14

					updtQry.append(" WHERE  								");
					updtQry.append("   propertyName = ? 					");//

					updtParams.add(groupId); // 3
					updtParamTypes.add(0);

					if (!encryptedValue.equals("")) {
						updtParams.add(encryptedValue); // 4
						updtParamTypes.add(0);
					}

					if (!secureFlag.equals("")) {
						updtParams.add(secureFlag); // 5
						updtParamTypes.add(0);
					}

					updtParams.add(remarks); // 6
					updtParamTypes.add(0);

					if (!isActive.equals("")) {
						updtParams.add(isActive); // 7
						updtParamTypes.add(0);
					}

					updtParams.add(createdBy); // 8
					updtParamTypes.add(0);
					updtParams.add(lastPropValue); // 9 lastModifiedValue
					updtParamTypes.add(0);
					updtParams.add(createdBy); // 10 lastModifiedBy
					updtParamTypes.add(0);

					if (!prpDesc.equals("")) {
						updtParams.add(prpDesc); // 11
						updtParamTypes.add(0);
					}

					if (!isEditable.equals("")) {
						updtParams.add(isEditable); // 12
						updtParamTypes.add(0);
					}

					updtParams.add(prpName); // 13
					updtParamTypes.add(0);

				} else {
					Logger.log("chekerUpadteKeysInMaster -> could not found propVal :  ", "PropertyManager.java", "PropertyManager", null, Logger.INFO);
				}
			}
			Logger.log( "chekerUpadteKeysInMaster -> updtQuery :  " + updtQry.toString() + "\n updtParams :  " + updtParams, "PropertyManager.java", "PropertyManager", null, Logger.INFO);
			try {
				updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, groupId);
				Logger.log("chekerUpadteKeysInMaster -> updtResult :  " + updtResult, "PropertyManager.java", "PropertyManager", null, Logger.INFO);

			} catch (Exception e) {
				Logger.log("Error while UpadteKeysInMaster .. ", "PropertyManager.java", "PropertyManager", e, Logger.INFO);
			}
		} catch (Throwable t) {
			Logger.log("Exception while UpadteKeysInMaster .. ", "PropertyManager.java", "PropertyManager", t, Logger.INFO);
		} finally {
			updtQry = null;
			updtParams = null;
			updtParamTypes = null;
		}

		return updtResult;
	}
	
	public void writeToFile(ArrayList propData)
	{
		try 
			{
				ArrayList<ArrayList<String>> data = new ArrayList<ArrayList<String>>();
				for (int i = 0; i < propData.size(); i += 6) 
				{
					ArrayList<String> row = new ArrayList<String>();
					
					
					row.add("Property update for property name : "+(String)propData.get(i + 3)); 					// keys
					row.add("value : "+(String)propData.get(i));     				// value
					row.add("Active flag : "+(String)propData.get(i + 1)); 				// isActive
					row.add("Group Id : "+(String)propData.get(i + 5)); 				// groupId1
					row.add("\nDate : "+new java.util.Date()); 				// groupId1
					data.add(row);
				}

				StringBuilder fileData = new StringBuilder();
				for (ArrayList<String> record : data)
				{
					for (int j = 0; j < record.size(); j++)
					{
						fileData.append(record.get(j));
						if (j != record.size() - 1) fileData.append(" , ");
					}
					
					fileData.append("\r\n");
				}

				String path = EnvProperties.getValue("PROPERTY_FILE_PATH");
				String fileName = "PropertyModify.txt";
				String filePath = path + fileName;

				File file = new File(filePath);
				boolean append = file.exists();
				FileOutputStream fw = new FileOutputStream(file, append);

				if (append)
				{
					fw.write("\r\n".getBytes());
				}
				fw.write(fileData.toString().getBytes());
				fw.flush();
				fw.close();

				Logger.log("Updated properties written to file: " + filePath, "modifyPropertyMasterAction.jsp", "modifyPropertyMasterAction", null, Logger.INFO);
			} 
			catch (Exception e)
			{
				Logger.log("Error writing updated properties to file: " + e.getMessage(), "modifyPropertyMasterAction.jsp", "modifyPropertyMasterAction", e, Logger.CRITICAL);
			}
	}
	
	public int updateProperties(ArrayList propData)
	{
		ArrayList quries							 = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList		 = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int updateResult							 = -1;
		int dataArrayStart							 = 0;

		try
		{	
			for(int x=dataArrayStart; x < propData.size(); x = x+6)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  propertyMaster SET	");      
				updQry.append("		propertyvalue	 = ?,	");
				updQry.append("		propertyname	 = ?, 	");
				updQry.append("		isActive = ?, 			");
				updQry.append("		groupId  = ?, 			");
				updQry.append("		updatedBy = '-7', 		");
				updQry.append("		updatedDate = GETDATE() ");
				updQry.append("	WHERE 						");
				updQry.append("		groupId	= ?				");
				updQry.append("	AND	propId 	= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)propData.get(x)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+3)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+1)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+5)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+2)); 
				paramTypes.add(0);
				params.add((String)propData.get(x+4)); 
				paramTypes.add(0);
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				Logger.log("updateProperties query :  "+ updQry.toString() + "\n  params : " + params , "modifyPropertyMasterAction.jsp", "modifyPropertyMasterAction", null, Logger.INFO);
			}
			try 
			{
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)propData.get(2));

				Logger.log(" updateProperties query :  \n  updateResult : "  + updateResult , "modifyPropertyMasterAction.jsp", "modifyPropertyMasterAction", null, Logger.INFO);
				
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in inner updateProperties", "modifyPropertyMasterAction.jsp", "modifyPropertyMasterAction", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in outer updateProperties", "modifyPropertyMasterAction.jsp", "modifyPropertyMasterAction", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}
		return updateResult;
	}
}
