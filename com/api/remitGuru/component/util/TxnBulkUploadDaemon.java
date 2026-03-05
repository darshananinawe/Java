package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.webapi.entity.TransactionRequestDTO;
import com.api.remitGuru.webapi.entity.TxnBulkUploadRecordDTO;
import com.api.remitGuru.webapi.service.ExchangeRate2;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class TxnBulkUploadDaemon {

	private SQLRepository repository = new SQLRepository();

	// RGUtil rgUtil = new RGUtil();

	private TxnBulkUploadUtils txnBulkUploadUtils = new TxnBulkUploadUtils();
	private static final String CALLER_FILE_NAME = "TxnBulkUploadDaemon";
	private static final String LOG_FILE_NAME = "TxnBulkUploadDaemon";

	@SuppressWarnings({ "rawtypes" })
	public void startTxnBulkUploadDaemon(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = txnBulkUploadUtils.checkDaemonStatus(groupId, "TXN_BULK_UPLOAD_DEAMON");
		} catch (Exception e) {
			Logger.log("TXN_BULK_UPLOAD_DEAMON () >> Exception in checking Daemon Status groupId : " + groupId, CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
		}

		if (daemonResult == null || daemonResult.isEmpty()) {
			Logger.log("TXN_BULK_UPLOAD_DEAMON Not Found :" + daemonResult, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);
			return;
		}

		for (int i = 0; i < daemonResult.size(); i++) {
			String temp[] = (String[]) daemonResult.get(i);
			daemonStatus = temp[1];
			daemonIsActive = temp[2];
		}

		if (!daemonStatus.equals("1") && !daemonIsActive.equals("Y")) {
			Logger.log("TXN_BULK_UPLOAD_DEAMON Status :" + daemonStatus + ": Daemon Active :" + daemonIsActive, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);
			return;
		}

		Logger.log("TXN_BULK_UPLOAD_DEAMON >> Processing Started", CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);

		try {
			// get records for processing with uploaded status
			List<String[]> recordsForProcessing = getRecordsForProcessing(groupId, "U");
			if (recordsForProcessing != null && !recordsForProcessing.isEmpty()) {
				startProcessingFiles(groupId, recordsForProcessing);
			} else {
				Logger.log("No records found for processing  ", CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("4003 Error in calling getRecordsForProcessing()  ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		}
	}

	private void startProcessingFiles(String groupId, List<String[]> recordsForProcessing) {
		try {
			if (null != recordsForProcessing && !recordsForProcessing.isEmpty()) {
				for (int x = 0; x < recordsForProcessing.size(); x++) {
					String[] temp = recordsForProcessing.get(x);

//					String fileName = temp[0] == null ? "" : temp[0];
					String txnFileId = temp[1] == null ? "" : temp[1];
//					String docType = temp[2] == null ? "" : temp[2];
					String filePath = temp[3] == null ? "" : temp[3];
//					String recordStatus = temp[4] == null ? "" : temp[4];
					String corporateId = temp[5] == null ? "" : temp[5]; // entityId == corporateId
					String countryCode = temp[6] == null ? "" : temp[6];
					String agentId = temp[7] == null ? "" : temp[7];
					String branchId = temp[8] == null ? "" : temp[8];
					String userId = temp[9] == null ? "" : temp[9];
//					String uploadedBy = temp[10] == null ? "" : temp[10];
//					String updatedBy = temp[11] == null ? "" : temp[11];

					// Base64 file data
					String inputFilePath = getFileFromDB(groupId, txnFileId, filePath);
					List<TxnBulkUploadRecordDTO> records = readFileData(groupId, inputFilePath, txnFileId);
					insertRecordsFromFileToDB(groupId, userId, txnFileId, corporateId, countryCode, agentId, branchId, records);
				}
			}
		} catch (Exception e) {
			Logger.log("4003 Error in calling startDisbursementProcessing()  ", CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
		}
	}

	private List<String[]> getRecordsForProcessing(String groupId, String recordStatus) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<>();
		try {
			selQry.append(" SELECT							");
			selQry.append("		fileName, 					");// 0
			selQry.append("		txnFileId,					");// 1
			selQry.append("		docType,					");// 2
			selQry.append("		filePath,					");// 3
			selQry.append("		recordStatus,				");// 4
			selQry.append("		entityId,					");// 5 = corporateId
			selQry.append("		countryCode,				");// 6
			selQry.append("		agentId,					");// 7
			selQry.append("		branchId,					");// 8
			selQry.append("		userId,						");// 9
			selQry.append("		uploadedBy, 				");// 10
			selQry.append("		updatedBy					");// 11
			selQry.append(" FROM							");
			selQry.append(" 		TransactionFiles 		");
			selQry.append(" WHERE 							");
			selQry.append("			groupId		= ?			");
			selQry.append(" AND 	recordStatus = ? 		");

			params.add(groupId); // groupId
			paramTypes.add(0);
			params.add(recordStatus); // recordStatus
			paramTypes.add(0);

			Logger.log("selQry : " + selQry + "\nparams : " + params, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);

			try {
				result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in getRecordsForProcessing inner ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
			}

		} catch (Throwable t) {
			Logger.log("Error in getRecordsForProcessing outer ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		}
		return result;
	}

	private String getFileFromDB(String groupId, String txnFileId, String filePath) {

		String fileWithPath = null;
		boolean errorOccurred = false;
		StringBuilder error = new StringBuilder();

		String selQry = " SELECT fileName, fileData, mimeType FROM FileUploadDetails WHERE srduId = ? ";

		try (Connection con = repository.setRepositoryConnection(groupId); PreparedStatement pstmt = con.prepareStatement(selQry);) {

			byte[] fileData = null;

			pstmt.setString(1, txnFileId);

			ResultSet resultSet = pstmt.executeQuery();

			if (resultSet.next()) {
				// fileName = resultSet.getString("fileName");
				// mimeType = resultSet.getString("mimeType");
				fileData = resultSet.getBytes("fileData");
			}

			// file in base 64 encoded format
			// byte[] byteStr = org.apache.commons.codec.binary.Base64.encodeBase64(fileData);

			if (fileData != null) {
				// create file from DB to directory
				Path destinationFile = Paths.get(filePath);
				Files.write(destinationFile, fileData);

				fileWithPath = filePath;
			} else {
				errorOccurred = true;
				error.append("File not found in DB for fileId - " + txnFileId);
				Logger.log("File not found in DB for txnFileId: " + txnFileId, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			errorOccurred = true;
			error.append("Error occurred whiele reading file from DB");
			Logger.log("Error in getRecordsForProcessing outer ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		} finally {
			if (errorOccurred) {
				try {
					List<String> errorData = new ArrayList<>();
					errorData.add(groupId); // 0 groupId
					errorData.add(txnFileId); // 1 txnFileId
					errorData.add("NA"); // 2 recordNumber
					errorData.add("NA"); // 3 recordId
					errorData.add("E"); // 4 recordStatus
					errorData.add(error.toString());// 5 error
					errorData.add("SYSTEM-DAEMON");// 6 uploadedBy
					errorData.add("SYSTEM-DAEMON");// 7 updatedBy
					errorData.add("NA");// 8 corpRefNumber
					txnBulkUploadUtils.insertTxnFileErrorDetails(errorData);
				} catch (Throwable t) {
					Logger.log("Error in insertTxnFileErrorDetails", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, "RGEX");
				}
			}
		}

		return fileWithPath;
	}

	private List<TxnBulkUploadRecordDTO> readFileData(String groupId, String inputFilePath, String txnFileId) {
		// we can update the logic to read file row by row if required
		List<TxnBulkUploadRecordDTO> inputList = new ArrayList<>();
		try (InputStream inputStream = new FileInputStream(new File(inputFilePath)); BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
			// skip the header of the csv
			int headerLength = 23;// reader.readLine().split(",").length;
			inputList = reader.lines().skip(1).map(x -> mapToItem.apply(headerLength, x)).collect(Collectors.toList());
			// br.close();
		} catch (Exception e) {
			Logger.log("Error occurrd while calling readFileData()  ", CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);

			String error = "Error occurrd while reading file data";
			try {
				List<String> errorData = new ArrayList<>();
				errorData.add(groupId); // 0 groupId
				errorData.add(txnFileId); // 1 txnFileId
				errorData.add("NA"); // 2 recordNumber
				errorData.add("NA"); // 3 recordId
				errorData.add("E"); // 4 recordStatus
				errorData.add(error);// 5 error
				errorData.add("SYSTEM-DAEMON");// 6 uploadedBy
				errorData.add("SYSTEM-DAEMON");// 7 updatedBy
				errorData.add("NA");// 8 corpRefNumber
				txnBulkUploadUtils.insertTxnFileErrorDetails(errorData);
			} catch (Throwable t) {
				Logger.log("Error in insertTxnFileErrorDetails ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
			}
		} finally {
			try {
				Files.deleteIfExists(Paths.get(inputFilePath));
			} catch (Exception e) {
				Logger.log("Error occurred while deliting read file.", CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
			}
		}
		return inputList;
	}

	private BiFunction<Integer, String, TxnBulkUploadRecordDTO> mapToItem = (headerLength, line) -> {

		String[] data = line.split(","); // a CSV has comma separated lines

		TxnBulkUploadRecordDTO dto = new TxnBulkUploadRecordDTO();

		dto.setSendCountryCode(data[0]);
		dto.setSendCurrencyCode(data[1]);

		dto.setRecvCountryCode(data[2]);
		dto.setRecvCurrencyCode(data[3]);

		dto.setSendAmount(data[4]);
		dto.setRecvAmount(data[5]);

		dto.setRecvUserId(data[6]);

		dto.setProgramCode(data[7]);
		dto.setReceiveModeCode(data[8]);

		dto.setPurpose(data[9]); // Purpose ID
		dto.setSourceOfFunds(data[10]); // SOF ID
		dto.setPersonalMsg(data[11]);

		dto.setProcessingPartner(data[12]);

		dto.setBackendChargeAppliedTo(data[13]); // "Sender" or "Receiver"

		dto.setPayModeType1(data[14]);
		dto.setPayModeTypeAmount1(data[15]);

		dto.setPayModeType2(data[16]);
		dto.setPayModeTypeAmount2(data[17]);

		dto.setPayModeType3(data[18]);
		dto.setPayModeTypeAmount3(data[19]);

		dto.setPayModeType4(data[20]);
		dto.setPayModeTypeAmount4(data[21]);

		dto.setPayModeType5(data[22]);
		dto.setPayModeTypeAmount5(data[23]);

		return dto;
	};

	private void insertRecordsFromFileToDB(String groupId, String userId, String txnFileId, String corporateId, String countryCode, String agentId, String branchId, List<TxnBulkUploadRecordDTO> records) {
		if (records == null || records.isEmpty()) {
			Logger.log("processRecordsFromFile() - no records", CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.CRITICAL, groupId);
			return;
		}

		boolean errorOccurred = false;
		String error = "";
		int currentRecordNumber = 0;
		try {

			ArrayList<String> quries = new ArrayList<>();
			ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
			ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

			for (int i = 0; i < records.size(); i++) {

				currentRecordNumber = i;

				TxnBulkUploadRecordDTO txnRecord = records.get(i);

				// save the record to [TxnBulkUploadRecords] table
				List<String> fileInfo = new ArrayList<>();
				fileInfo.add(groupId);// groupId
				fileInfo.add(txnFileId);// txnFileId
				fileInfo.add(userId);// userId
				fileInfo.add("");// roleId
				fileInfo.add("");// loginId
				fileInfo.add(corporateId);// corporateId
				fileInfo.add(countryCode);// countryCode
				fileInfo.add(agentId);// agentId
				fileInfo.add(branchId);// branchId
				fileInfo.add(txnRecord.getSendCountryCode());// sendCountryCode
				fileInfo.add(txnRecord.getSendCurrencyCode());// sendCurrencyCode
				fileInfo.add(txnRecord.getRecvCountryCode());// recvCountryCode
				fileInfo.add(txnRecord.getRecvCurrencyCode());// recvCurrencyCode
				fileInfo.add(txnRecord.getSendAmount());// sendAmount
				fileInfo.add(txnRecord.getRecvAmount());// recvAmount
				fileInfo.add(txnRecord.getRecvUserId());// recvUserId
				fileInfo.add(txnRecord.getProgramCode());// programCode
				fileInfo.add(txnRecord.getReceiveModeCode());// receiveModeCode
				fileInfo.add(txnRecord.getPurpose());// purpose
				fileInfo.add(txnRecord.getSourceOfFunds());// sourceOfFunds
				fileInfo.add(txnRecord.getPersonalMsg());// personalMsg
				fileInfo.add(txnRecord.getProcessingPartner());// processingPartner
				fileInfo.add(txnRecord.getBackendChargeAppliedTo());// backendChargeAppliedTo
				fileInfo.add(txnRecord.getPayModeType1());// payModeType1
				fileInfo.add(txnRecord.getPayModeTypeAmount1());// payModeTypeAmount1
				fileInfo.add(txnRecord.getPayModeType2());// payModeType2
				fileInfo.add(txnRecord.getPayModeTypeAmount2());// payModeTypeAmount2
				fileInfo.add(txnRecord.getPayModeType3());// payModeType3
				fileInfo.add(txnRecord.getPayModeTypeAmount3());// payModeTypeAmount3
				fileInfo.add(txnRecord.getPayModeType4());// payModeType4
				fileInfo.add(txnRecord.getPayModeTypeAmount4());// payModeTypeAmount4
				fileInfo.add(txnRecord.getPayModeType5());// payModeType5
				fileInfo.add(txnRecord.getPayModeTypeAmount5());// payModeTypeAmount5
				fileInfo.add("U");// recordStatus
				fileInfo.add(userId);// uploadedBy
				fileInfo.add("-7");// createdBy

				generateInsertTxnBulkFileRecordQuery(groupId, quries, paramsList, paramTypesList, fileInfo);

			}

			int insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);

			if (insertResult > 0) {

				// start validation of inserted records
				validateInsertedRecords(groupId, userId, txnFileId, corporateId, countryCode, agentId, branchId);

				Logger.log("insertRecordsFromFileToDB - success", CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.CRITICAL, groupId);
			} else {
				Logger.log("insertRecordsFromFileToDB - " + insertResult, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.CRITICAL, groupId);
				errorOccurred = true;
				error = "Records o the file are not inserted in database";
			}
		} catch (Throwable t) {
			errorOccurred = true;
			error = "Error occurred while inserting records in database";
			Logger.log("Error in insertRecordsFromFileToDB", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		} finally {
			if (errorOccurred) {
				try {
					List<String> errorData = new ArrayList<>();
					errorData.add(groupId); // 0 groupId
					errorData.add(txnFileId); // 1 txnFileId
					errorData.add("" + currentRecordNumber + 1); // 2 recordNumber
					errorData.add("NA"); // 3 recordId
					errorData.add("E"); // 4 recordStatus
					errorData.add(error);// 5 error
					errorData.add("SYSTEM-DAEMON");// 6 uploadedBy
					errorData.add("SYSTEM-DAEMON");// 7 updatedBy
					errorData.add("NA");// 8 corpRefNumber
					txnBulkUploadUtils.insertTxnFileErrorDetails(errorData);
				} catch (Throwable t) {
					Logger.log("Error in insertTxnFileErrorDetails ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, "RGEX");
				}
			}
		}
	}

	private void generateInsertTxnBulkFileRecordQuery(String groupId, ArrayList<String> quries, ArrayList<ArrayList<Object>> paramsList, ArrayList<ArrayList<Integer>> paramTypesList, List<String> fileInfo) {

		ArrayList<Object> params = null;
		ArrayList<Integer> paramTypes = null;

		StringBuffer insQry = new StringBuffer();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try {
			insQry.append(" INSERT INTO TxnBulkUploadRecords (	    ");
			insQry.append(" groupId					,");
			insQry.append(" txnFileId				,");
			insQry.append(" userId					,");
			insQry.append(" roleId					,");
			insQry.append(" loginId					,");
			insQry.append(" corporateId				,");
			insQry.append(" countryCode				,");
			insQry.append(" agentId					,");
			insQry.append(" branchId  				,");
			insQry.append(" sendCountryCode			,");
			insQry.append(" sendCurrencyCode		,");
			insQry.append(" recvCountryCode			,");
			insQry.append(" recvCurrencyCode		,");
			insQry.append(" sendAmount				,");
			insQry.append(" recvAmount				,");
			insQry.append(" recvUserId				,");
			insQry.append(" programCode				,");
			insQry.append(" receiveModeCode			,");
			insQry.append(" purpose  				,");
			insQry.append(" sourceOfFunds			,");
			insQry.append(" personalMsg				,");
			insQry.append(" processingPartner		,");
			insQry.append(" backendChargeAppliedTo  ,");
			insQry.append(" payModeType1			,");
			insQry.append(" payModeTypeAmount1  	,");
			insQry.append(" payModeType2			,");
			insQry.append(" payModeTypeAmount2		,");
			insQry.append(" payModeType3			,");
			insQry.append(" payModeTypeAmount3		,");
			insQry.append(" payModeType4			,");
			insQry.append(" payModeTypeAmount4		,");
			insQry.append(" payModeType5			,");
			insQry.append(" payModeTypeAmount5 		,");
			insQry.append(" recordStatus			,");
			insQry.append(" uploadedBy				,");
			insQry.append(" uploadDate				,");
			insQry.append(" createdBy				,");
			insQry.append(" createdDate				 ");
			insQry.append(" )	VALUES	(			 ");
			insQry.append("?, ");// groupId
			insQry.append("?, ");// txnFileId
			insQry.append("?, ");// userId
			insQry.append("?, ");// roleId
			insQry.append("?, ");// loginId
			insQry.append("?, ");// corporateId
			insQry.append("?, ");// countryCode
			insQry.append("?, ");// agentId
			insQry.append("?, ");// branchId
			insQry.append("?, ");// sendCountryCode
			insQry.append("?, ");// sendCurrencyCode
			insQry.append("?, ");// recvCountryCode
			insQry.append("?, ");// recvCurrencyCode
			insQry.append("?, ");// sendAmount
			insQry.append("?, ");// recvAmount
			insQry.append("?, ");// recvUserId
			insQry.append("?, ");// programCode
			insQry.append("?, ");// receiveModeCode
			insQry.append("?, ");// purpose
			insQry.append("?, ");// sourceOfFunds
			insQry.append("?, ");// personalMsg
			insQry.append("?, ");// processingPartner
			insQry.append("?, ");// backendChargeAppliedTo
			insQry.append("?, ");// payModeType1
			insQry.append("?, ");// payModeTypeAmount1
			insQry.append("?, ");// payModeType2
			insQry.append("?, ");// payModeTypeAmount2
			insQry.append("?, ");// payModeType3
			insQry.append("?, ");// payModeTypeAmount3
			insQry.append("?, ");// payModeType4
			insQry.append("?, ");// payModeTypeAmount4
			insQry.append("?, ");// payModeType5
			insQry.append("?, ");// payModeTypeAmount5
			insQry.append("?, ");// recordStatus
			insQry.append("?, ");// uploadedBy
			insQry.append("" + currentdatetime + ", ");// uploadDate
			insQry.append("?, ");// createdBy
			insQry.append("" + currentdatetime + " ");// createdDate
			insQry.append(")  ");

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(fileInfo.get(0)); // groupId
			paramTypes.add(0);
			params.add(fileInfo.get(1)); // txnFileId
			paramTypes.add(0);
			params.add(fileInfo.get(2)); // userId
			paramTypes.add(0);
			params.add(fileInfo.get(3)); // roleId
			paramTypes.add(0);
			params.add(fileInfo.get(4)); // loginId
			paramTypes.add(0);
			params.add(fileInfo.get(5)); // corporateId
			paramTypes.add(0);
			params.add(fileInfo.get(6)); // countryCode
			paramTypes.add(0);
			params.add(fileInfo.get(7)); // agentId
			paramTypes.add(0);
			params.add(fileInfo.get(8)); // branchId
			paramTypes.add(0);
			params.add(fileInfo.get(9)); // sendCountryCode
			paramTypes.add(0);
			params.add(fileInfo.get(10)); // sendCurrencyCode
			paramTypes.add(0);
			params.add(fileInfo.get(11)); // recvCountryCode
			paramTypes.add(0);
			params.add(fileInfo.get(12)); // recvCurrencyCode
			paramTypes.add(0);
			params.add(fileInfo.get(13)); // sendAmount
			paramTypes.add(0);
			params.add(fileInfo.get(14)); // recvAmount
			paramTypes.add(0);
			params.add(fileInfo.get(15)); // recvUserId
			paramTypes.add(0);
			params.add(fileInfo.get(16)); // programCode
			paramTypes.add(0);
			params.add(fileInfo.get(17)); // receiveModeCode
			paramTypes.add(0);
			params.add(fileInfo.get(18)); // purpose
			paramTypes.add(0);
			params.add(fileInfo.get(19)); // sourceOfFunds
			paramTypes.add(0);
			params.add(fileInfo.get(20)); // personalMsg
			paramTypes.add(0);
			params.add(fileInfo.get(21)); // processingPartner
			paramTypes.add(0);
			params.add(fileInfo.get(22)); // backendChargeAppliedTo
			paramTypes.add(0);
			params.add(fileInfo.get(23)); // payModeType1
			paramTypes.add(0);
			params.add(fileInfo.get(24)); // payModeTypeAmount1
			paramTypes.add(0);
			params.add(fileInfo.get(25)); // payModeType2
			paramTypes.add(0);
			params.add(fileInfo.get(26)); // payModeTypeAmount2
			paramTypes.add(0);
			params.add(fileInfo.get(27)); // payModeType3
			paramTypes.add(0);
			params.add(fileInfo.get(28)); // payModeTypeAmount3
			paramTypes.add(0);
			params.add(fileInfo.get(29)); // payModeType4
			paramTypes.add(0);
			params.add(fileInfo.get(30)); // payModeTypeAmount4
			paramTypes.add(0);
			params.add(fileInfo.get(31)); // payModeType5
			paramTypes.add(0);
			params.add(fileInfo.get(32)); // payModeTypeAmount5
			paramTypes.add(0);
			params.add(fileInfo.get(33)); // recordStatus
			paramTypes.add(0);
			params.add(fileInfo.get(34)); // uploadedBy
			paramTypes.add(0);
			params.add(fileInfo.get(35)); // createdBy
			paramTypes.add(0);

			quries.add(insQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

		} catch (Throwable t) {
			Logger.log("Error in insertRxmTxnBulkFileData | data = " + fileInfo, CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		}
	}

	private List<String[]> getUploadedRecords(String groupId, String txnFileId, String recordStatus) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<>();
		try {

			selQry.append(" SELECT							");
			selQry.append(" groupId					,		"); // 0
			selQry.append(" txnFileId				,		"); // 1
			selQry.append(" userId					,		"); // 2
			selQry.append(" roleId					,		"); // 3
			selQry.append(" loginId					,		"); // 4
			selQry.append(" corporateId				,		"); // 5
			selQry.append(" countryCode				,		"); // 6
			selQry.append(" agentId					,		"); // 7
			selQry.append(" branchId  				,		"); // 8
			selQry.append(" sendCountryCode			,		"); // 9
			selQry.append(" sendCurrencyCode		,		"); // 10
			selQry.append(" recvCountryCode			,		"); // 11
			selQry.append(" recvCurrencyCode		,		"); // 12
			selQry.append(" sendAmount				,		"); // 13
			selQry.append(" recvAmount				,		"); // 14
			selQry.append(" recvUserId				,		"); // 15
			selQry.append(" programCode				,		"); // 16
			selQry.append(" receiveModeCode			,		"); // 17
			selQry.append(" purpose  				,		"); // 18
			selQry.append(" sourceOfFunds			,		"); // 19
			selQry.append(" personalMsg				,		"); // 20
			selQry.append(" backendChargeAppliedTo  ,		"); //
			selQry.append(" payModeType1			,		"); //
			selQry.append(" payModeTypeAmount1  	,		"); //
			selQry.append(" payModeType2			,		"); //
			selQry.append(" payModeTypeAmount2		,		"); // 25
			selQry.append(" payModeType3			,		"); //
			selQry.append(" payModeTypeAmount3		,		"); //
			selQry.append(" payModeType4			,		"); //
			selQry.append(" payModeTypeAmount4		,		"); //
			selQry.append(" payModeType5			,		"); // 30
			selQry.append(" payModeTypeAmount5 		,		"); //
			selQry.append(" recordStatus			,		"); //
			selQry.append(" uploadedBy				,		"); //
			selQry.append(" uploadDate				,		"); //
			selQry.append(" createdBy				,		"); // 35
			selQry.append(" createdDate				,		"); // 36
			selQry.append("	uploadedBy				, 		"); // 37
			selQry.append("	updatedBy				,		"); // 38
			selQry.append("	processingPartner		,		"); // 39
			selQry.append("	txnRecordId						"); // 40
			selQry.append(" FROM							");
			selQry.append(" 		TxnBulkUploadRecords 	");
			selQry.append(" WHERE 							");
			selQry.append("			groupId		 = ?		");
			selQry.append(" AND 	txnFileId	 = ? 		");

			if (recordStatus != null && !recordStatus.isEmpty()) {
				selQry.append(" AND 	recordStatus = ? 		");
			}

			params.add(groupId); // groupId
			paramTypes.add(0);
			params.add(txnFileId); // txnFileId
			paramTypes.add(0);

			if (recordStatus != null && !recordStatus.isEmpty()) {
				params.add(recordStatus); // recordStatus
				paramTypes.add(0);
			}
			Logger.log("selQry : " + selQry + "\nparams : " + params, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);

			try {
				result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in getUploadedRecords inner ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
			}

		} catch (Throwable t) {
			Logger.log("Error in getUploadedRecords outer ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		}
		return result;
	}

	private void validateInsertedRecords(String groupId, String userId, String txnFileId, String corporateId, String countryCode, String agentId, String branchId) {

		List<String[]> uploadedRecords = getUploadedRecords(groupId, txnFileId, "U"); // get all uploaded records
		if (uploadedRecords != null && !uploadedRecords.isEmpty()) {

			String agencyId = txnBulkUploadUtils.getAgencyIdOfAgent(groupId, agentId);
			Map<String, String> purposeMap = txnBulkUploadUtils.getPurpose(groupId, "");
			Map<String, String> paymentModesMap = txnBulkUploadUtils.getPaymentModes(groupId, branchId, agencyId);

			ExchangeRate2 exchangeRate2 = new ExchangeRate2();
			SecureRandom random = new SecureRandom();
			for (String[] txnRecord : uploadedRecords) {
				boolean errorOccurred = false;
				String error = "";
				String txnRecordId = "NA";

				try {
					txnRecordId = txnRecord[40];
					TransactionRequestDTO txnReqDto = new TransactionRequestDTO();
					txnReqDto.setRequestId(random.nextLong() + "");
					txnReqDto.setChannelId("BRANCH");
					txnReqDto.setClientId(txnRecord[0]);
					txnReqDto.setGroupId(txnRecord[0]);
					txnReqDto.setSessionId(random.nextLong() + "");
					txnReqDto.setIpAddress("0.0.0.0");
					txnReqDto.setRequestType("BOOKTRANSACTION");
					txnReqDto.setTxnType("TxnPage");
					txnReqDto.setPageName("TXNREVIEW");

					txnReqDto.setExRateToken(random.nextLong() + ""); // temp value, to avoid validation error
					txnReqDto.setUserId(txnRecord[5]); // corporateId/sendUserId 5
//					txnReqDto.setCountryCode(txnRecord[6]); // 6 - not required
					txnReqDto.setAgentId(txnRecord[7]); // 7 agentId
					txnReqDto.setBranchId(txnRecord[8]); // 8 branchId
					txnReqDto.setEntityId(agencyId); // agencyId

					txnReqDto.setSendCountryCode(txnRecord[9]); // 9
					txnReqDto.setSendCurrencyCode(txnRecord[10]);// 10
					txnReqDto.setSendModeCode("CIP");
					txnReqDto.setEnteredAmtCurrency(txnRecord[10]);
					txnReqDto.setRecvCountryCode(txnRecord[11]); // 11
					txnReqDto.setRecvCurrencyCode(txnRecord[12]); // 12
					txnReqDto.setAmount(txnRecord[13]); // 13
					txnReqDto.setProgramCode(txnRecord[16]); // 16
					txnReqDto.setRecvModeCode(txnRecord[17]); // 17
					txnReqDto.setTxnPurposeId(txnRecord[18]); // 18
					txnReqDto.setTxnPurposeDesc(purposeMap.get(txnRecord[18]));// "txnPurposeDesc"
					txnReqDto.setSourceOfFunds(txnRecord[19]);// 19
					txnReqDto.setPersonalMessage(txnRecord[20]); // 20

//					txnReqDto.setRecvAmount(txnRecord[14]); // 14 - not required 
					txnReqDto.setRecvNickName(txnRecord[15]); // 15 setRecvUserId

//					txnReqDto.setBackendChargeAppliedTo(txnRecord[21]); // 21

					// below fields are not validated

					txnReqDto.setPaymentMode1(txnRecord[22]); // 22 PayModeType1 | paymentMode1 - CASH COLLECTION - from file , match against master
					txnReqDto.setPayModeTypeAmount1(txnRecord[23]); // 23 payModeTypeAmount1 - amount" - from file
					if (txnRecord[22] != null && !txnRecord[22].isEmpty() && txnRecord[23] != null && !txnRecord[23].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[22], txnRecord[23], null);
						txnReqDto.setPayModeTypeCharges1(totalPayableAmountAfterFee.get(2)); // payModeTypeCharges1 - get from master after calculation - send amount and get the charges
						txnReqDto.setPayModeTypeFee1(totalPayableAmountAfterFee.get(3)); // payModeTypeFee1 - calculate this based on amount
					}

					txnReqDto.setPaymentMode2(txnRecord[24]); // 24 PayModeType2
					txnReqDto.setPayModeTypeAmount2(txnRecord[25]); // 25
					if (txnRecord[24] != null && !txnRecord[24].isEmpty() && !txnRecord[24].equals("NA") && txnRecord[25] != null && !txnRecord[25].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[24], txnRecord[25], null);
						txnReqDto.setPayModeTypeCharges2(totalPayableAmountAfterFee.get(2));
						txnReqDto.setPayModeTypeFee2(totalPayableAmountAfterFee.get(3));
					}

					txnReqDto.setPaymentMode3(txnRecord[26]); // 26
					txnReqDto.setPayModeTypeAmount3(txnRecord[27]);// 27
					if (txnRecord[26] != null && !txnRecord[26].isEmpty() && !txnRecord[26].equals("NA") && txnRecord[27] != null && !txnRecord[27].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[26], txnRecord[27], null);
						txnReqDto.setPayModeTypeCharges3(totalPayableAmountAfterFee.get(2));
						txnReqDto.setPayModeTypeFee3(totalPayableAmountAfterFee.get(3));
					}

					txnReqDto.setPaymentMode4(txnRecord[28]);// 28
					txnReqDto.setPayModeTypeAmount4(txnRecord[29]); // 29
					if (txnRecord[28] != null && !txnRecord[28].isEmpty() && !txnRecord[28].equals("NA") && txnRecord[29] != null && !txnRecord[29].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[28], txnRecord[29], null);
						txnReqDto.setPayModeTypeCharges4(totalPayableAmountAfterFee.get(2));
						txnReqDto.setPayModeTypeFee4(totalPayableAmountAfterFee.get(3));
					}

					txnReqDto.setPaymentMode5(txnRecord[30]); // 30
					txnReqDto.setPayModeTypeAmount5(txnRecord[31]); // 31
					if (txnRecord[30] != null && !txnRecord[30].isEmpty() && !txnRecord[30].equals("NA") && txnRecord[31] != null && !txnRecord[31].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[30], txnRecord[31], null);
						txnReqDto.setPayModeTypeCharges5(totalPayableAmountAfterFee.get(2));
						txnReqDto.setPayModeTypeFee5(totalPayableAmountAfterFee.get(3));
					}

					txnReqDto.setProcessingPartner(txnRecord[39]);

					txnReqDto.setOutwardFlag("N");
					txnReqDto.setPromoCode("");
					txnReqDto.setSendAccId("");
					txnReqDto.setAchAccId("");
					txnReqDto.setTwofa("N");
					txnReqDto.setExtraPaisa("0");
					txnReqDto.setFee("");
					txnReqDto.setExRate("");
					txnReqDto.setCorrBankId("ICIC"); // "corrBankId"

					// validate transaction
					exchangeRate2.validateBookTxnFields(txnReqDto);

					// update the record status as valid V
					List<String> statusData = new ArrayList<>();
					statusData.add(groupId);// groupId
					statusData.add(txnFileId); // txnFileId
					statusData.add(txnRecordId); // txnRecordId
					statusData.add("V");// recordStatus
					statusData.add("SYSTEM-DAEMON");// updatedBy
					txnBulkUploadUtils.updateTxnRecordStatus(statusData);

				} catch (Exception e) {
					errorOccurred = true;
					error = e.toString();
					Logger.log("Error occurred while validating txn fields", CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
				} catch (SiteValidationException e) {
					errorOccurred = true;
					error = e.getData().toString();
					Logger.log("Error occurred while validating txn fields", CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
				} finally {
					if (errorOccurred) {
						try {
							List<String> errorData = new ArrayList<>();
							errorData.add(groupId); // 0 groupId
							errorData.add(txnFileId); // 1 txnFileId
							errorData.add("NA"); // 2 recordNumber
							errorData.add(txnRecordId); // 3 recordId
							errorData.add("E"); // 4 recordStatus
							errorData.add(error.toString());// 5 error
							errorData.add("SYSTEM-DAEMON");// 6 uploadedBy
							errorData.add("SYSTEM-DAEMON");// 7 updatedBy
							errorData.add("NA");// 8 corpRefNumber
							txnBulkUploadUtils.insertTxnFileErrorDetails(errorData);
						} catch (Throwable t) {
							Logger.log("Error in insertTxnFileErrorDetails", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, "RGEX");
						}

						try {
							// update the record status as E
							List<String> statusData = new ArrayList<>();
							statusData.add(groupId);// groupId
							statusData.add(txnFileId); // txnFileId
							statusData.add(txnRecordId); // txnRecordId
							statusData.add("E");// recordStatus
							statusData.add("SYSTEM-DAEMON");// updatedBy

							txnBulkUploadUtils.updateTxnRecordStatus(statusData);
						} catch (Throwable t) {
							Logger.log("Error in updateTxnRecordStatus", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, "RGEX");
						}
					}
				}
			}
		} else {
			Logger.log("Records not found for txnFileId : " + txnFileId, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);
		}
	}

}
