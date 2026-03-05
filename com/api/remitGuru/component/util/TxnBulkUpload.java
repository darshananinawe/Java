package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.List;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class TxnBulkUpload {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private static final String logFileName = "TxnBulkUpload";
	private static final String callerFileName = "TxnBulkUpload";

	public TxnBulkUpload() {
		repository = new SQLRepository();
	}

	@SuppressWarnings("rawtypes")
	public int insertTxnBulkUploadData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {
			insQry.append(" INSERT INTO TxnBulkUploadReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			systemTraceAuditNumber,			");// 2
			insQry.append("			apiRequest,						");// 3
			insQry.append("			status,							");// 4
			insQry.append("			operation,						");// 5
			insQry.append("			requestUrl,						");// 6
			insQry.append("			createdBy,						");// 7
			insQry.append("			createdUlId,					");// 8
			insQry.append("			createdDate  )	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		      ?,							");// 8
			insQry.append("		 " + currentdatetime + " )	");// createdDate

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // systemTraceAuditNumber
			paramTypes.add(0);
			params.add(data.get(3)); // apiRequest
			paramTypes.add(0);
			params.add(data.get(4)); // status
			paramTypes.add(0);
			params.add(data.get(5)); // operation
			paramTypes.add(0);
			params.add(data.get(6)); // requestUrl
			paramTypes.add(0);
			params.add(data.get(7)); // createdBy
			paramTypes.add(0);
			params.add(data.get(8)); // createdUlId
			paramTypes.add(0);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertTxnBulkUploadData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertTxnBulkUploadData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	@SuppressWarnings("rawtypes")
	public int updateTxnBulkUploadData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {
			updQry.append(" UPDATE	TxnBulkUploadReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");// 3
			updQry.append("			status				= ? ,		");// 4
			updQry.append("			updatedBy			= ? ,		");// 5
			updQry.append("			updatedUlId			= ?	,		");// 6
			updQry.append("			updatedDate			=" + currentdatetime);
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" 	AND	userId				= ? 	    ");// 1
			updQry.append(" 	AND	id					= ? 	    ");// 2

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(data.get(3));// apiResponse
			paramTypes.add(0);
			params.add(data.get(4));// status
			paramTypes.add(0);
			params.add(data.get(5));// updatedBy
			paramTypes.add(0);
			params.add(data.get(6));// updatedUlId
			paramTypes.add(0);
			params.add(data.get(0));// groupId
			paramTypes.add(0);
			params.add(data.get(1));// userId
			paramTypes.add(0);
			params.add(data.get(2));// table id
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateTxnBulkUploadData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTxnBulkUploadData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unused" })
	public int insertDocumentData(ArrayList uploadData) {
		ArrayList result = new ArrayList();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insResult = -1;
		int docInsResult = -1;
		String groupId = (String) uploadData.get(0);
		String userId = (String) uploadData.get(1);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {

			insQry = new StringBuffer();
			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			insQry.append(" INSERT INTO TransactionFiles (		");
			insQry.append("			groupId,					");// 0
			insQry.append("			entityId,					");// 1 = corporateId
			insQry.append("			countryCode,				");// 2
			insQry.append("			userId,						");// 3
			insQry.append("			roleId,						");// 4
			insQry.append("			loginId,					");// 5
			insQry.append("			fileName,					");// 6
			insQry.append("			docType,					");// 7
			insQry.append("			filePath,					");// 8
			insQry.append("			recordCount,				");// 9
			insQry.append("			customerFileName,			");// 10
			insQry.append("			recordStatus,				");// 11
			insQry.append("			daemonId,					");// 12
			insQry.append("			agentId,					");// 13
			insQry.append("			branchId,					");// 14
			insQry.append("			updatedDate,				");// 15
			insQry.append("			uploadedDate,				");// 16
			insQry.append("			uploadedBy,					");// 17
			insQry.append("			updatedBy					");// 18
			insQry.append("			 )	VALUES	(		");
			insQry.append("		      ?,						");// groupId
			insQry.append("		      ?,						");// entityId
			insQry.append("		      ?,						");// countryCode
			insQry.append("		      ?,						");// userId
			insQry.append("		      ?,						");// roleId
			insQry.append("		      ?,						");// loginId
			insQry.append("		      ?,						");// fileName
			insQry.append("		      ?,						");// docType
			insQry.append("		      ?,						");// filePath
			insQry.append("		      ?,						");// recordCount
			insQry.append("		      ?,						");// customerFileName
			insQry.append("		      ?,						");// recordStatus
			insQry.append("		      ?,						");// daemonId
			insQry.append("		      ?,						");// agentId
			insQry.append("		      ?,						");// branchId
			insQry.append("	" + currentdatetime + ",			");// updatedDate
			insQry.append("	" + currentdatetime + ",			");// uploadedDate
			insQry.append("		      ?,						");// uploadedBy
			insQry.append("		      ?)						");// updatedBy

			params.add(groupId); // groupId
			paramTypes.add(0);
			params.add((String) uploadData.get(17)); // entityId = corporateId
			paramTypes.add(0);
			params.add((String) uploadData.get(16)); // countryCode
			paramTypes.add(0);
			params.add(userId); // userId
			paramTypes.add(0);
			params.add(""); // roleId
			paramTypes.add(0);
			params.add(""); // loginId
			paramTypes.add(0);
			params.add((String) uploadData.get(13)); // fileName
			paramTypes.add(0);
			params.add((String) uploadData.get(7)); // docType
			paramTypes.add(0);
			params.add((String) uploadData.get(14)); // filePath
			paramTypes.add(0);
			params.add((String) uploadData.get(15)); // recordCount
			paramTypes.add(0);
			params.add((String) uploadData.get(9)); // customerFileName
			paramTypes.add(0);
			params.add((String) uploadData.get(2)); // recordStatus
			paramTypes.add(0);
			params.add((String) uploadData.get(20)); // daemonId
			paramTypes.add(0);
			params.add((String) uploadData.get(18)); // agentId
			paramTypes.add(0);
			params.add((String) uploadData.get(19)); // branchId
			paramTypes.add(0);
			params.add(userId); // uploadedBy
			paramTypes.add(0);
			params.add(userId); // updatedBy
			paramTypes.add(0);

			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				insResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "SRDUID" });
			else
				insResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);

		} catch (Throwable t) {
			Logger.log("Error in insertDocumentData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insResult = -1;
		}

		Logger.log("Result of Add document data insertDocumentData :" + insResult + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

		try {
			if (insResult >= 0) {
//				EventHandler eh = new EventHandler();
//				eh.setGroupId(groupId);
//				eh.setUserId(userId);
//				eh.setMailBody((String) uploadData.get(7));
//
//				if (((String) uploadData.get(5)).equals("Y")) {
//					eh.setEventName(Constants.SENDER_KYCDOC_UPLOAD_MAIL);
//					eh.raiseEvent();
//				}
//
//				if (((String) uploadData.get(6)).equals("Y")) {
//					eh.setSubject("KYC Document - " + ((String) uploadData.get(2)).toUpperCase());
//					eh.setEventName(Constants.ADMIN_KYCDOC_UPLOAD_MAIL);
//					eh.raiseEvent();
//				}

				String docSaveType = uploadData.get(6) == null ? "" : (String) uploadData.get(6);
				if ("F".equals(docSaveType)) {
					// save doc in folder
				} else if ("D".equals(docSaveType)) {
					// save doc in DataBase
					try {

						// String fileDate = (String) uploadData.get(11);
						String mimeType = (String) uploadData.get(12);
						String fileName = (String) uploadData.get(13);

						if (null != uploadData.get(11)) {
							insQry = new StringBuffer();

							insQry.append(" INSERT INTO FileUploadDetails ( ");
							insQry.append("            srduId,    			");// 0
							insQry.append("            fileName,    		");// 1
							insQry.append("            fileData,    		");// 1
							insQry.append("            createdBy, 			");// 2
							insQry.append("            mimeType,   			");// 14
							insQry.append("            createdDate   		");// 17
							insQry.append("           ) VALUES (   			");// 17
							insQry.append("              ?, 				");// srduId
							insQry.append("              ?, 				");// fileName
							insQry.append("              ?, 				");// fileData
							insQry.append("              ?,    				");// createdBy
							insQry.append("              ?,    				");// mimeType
							insQry.append(" " + currentdatetime + "");// createdDate
							insQry.append("              )    				");

							params = new ArrayList<>();
							paramTypes = new ArrayList<>();

							params.add("" + insResult); // srduId
							paramTypes.add(0);
							params.add(fileName); // fileName
							paramTypes.add(0);
							params.add(uploadData.get(11)); // fileData
							paramTypes.add(5);
							params.add(userId); // createdBy
							paramTypes.add(0);
							params.add(mimeType); // mimeType
							paramTypes.add(0);

							if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
								docInsResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "FUDID" });
							else
								docInsResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
						}
					} catch (Throwable t) {
						Logger.log("Error while adding document data in DB", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						docInsResult = -1;
					}
				}
			}
		} catch (Throwable t) {
			Logger.log("Error while raising event or adding doc to file/db", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insResult = -1;
		}

		return insResult;
	}

	// used to set the record counts & status of the uploaded file after parsing it
	@SuppressWarnings("rawtypes")
	public int updateTxnFileStatus(ArrayList fileInfo) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updateQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) fileInfo.get(2);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {
			updateQry.append(" Update TransactionFiles set 	");
			updateQry.append("		recordStatus  = ?,			");
			updateQry.append("		updatedDate = " + currentdatetime + ",");
			updateQry.append("		updatedBy = ?,				");
			updateQry.append("		recordCount = ?,			");
			updateQry.append("		sameBankCnt = ?				");
			updateQry.append("	WHERE							");
			updateQry.append("		groupId = ? 				");
			updateQry.append(" AND txnFileId = ? 				");
			updateQry.append(" AND recordStatus = ? 			");

			params.add((String) fileInfo.get(4)); // recordStatus
			paramTypes.add(0);
			params.add((String) fileInfo.get(0)); // updatedBy
			paramTypes.add(0);
			params.add((String) fileInfo.get(1)); // recordCount
			paramTypes.add(0);
			params.add((String) fileInfo.get(6)); // sameBankCnt
			paramTypes.add(0);
			params.add((String) fileInfo.get(2)); // groupId
			paramTypes.add(0);
			params.add((String) fileInfo.get(3)); // txnFileId
			paramTypes.add(0);
			params.add((String) fileInfo.get(5)); // PrevRecordStatus
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updateQry, params, paramTypes, (String) fileInfo.get(2));
			} catch (Throwable t) {
				updateResult = -1;
				Logger.log("Error in updateTxnFileStatus inner catch", callerFileName, logFileName, t, Logger.CRITICAL, (String) fileInfo.get(2));
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTxnFileStatus", callerFileName, logFileName, t, Logger.CRITICAL, (String) fileInfo.get(2));
			updateResult = -1;
		}
		return updateResult;
	}

	public String getFileFromDB(String groupId, String txnFileId, String filePath) {

		String fileData = null;
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer(" SELECT fileName, fileData FROM FileUploadDetails where txnFileId = ? ");

		params.add(txnFileId);
		paramTypes.add(0);

		try {
			ArrayList<String[]> result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			if (result != null && !result.isEmpty()) {
				fileData = result.get(0)[1];
			}
		} catch (Throwable t) {
			Logger.log("Error in getFileFromDB", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		}
		return fileData;
	}

	public ArrayList<String[]> checkIfFileExists(List<String> data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		String groupId = data.get(0);

		query.append(" SELECT				");
		query.append(" a.groupId,			");
		query.append(" a.entityId,			");
		query.append(" a.agentId,			");
		query.append(" a.branchId,			");
		query.append(" a.uploadedDate,		");
		query.append(" a.customerFileName,	");
		query.append(" a.sendCountryCode,	");
		query.append(" a.recvAmount			");
		query.append(" FROM					");
		query.append(" TransactionFiles a 	");
		query.append(" WHERE				");
		query.append(" a.groupId = ?	");
		query.append(" AND a.customerFileName = ?	 ");
		query.append(" AND a.countryCode = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(data.get(1)); // customerFileName
		paramTypes.add(0);
//		params.add(data.get(2)); // countryCode
//		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in checkIfFileExists", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}

}
