package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupPurposeController;
import com.api.remitGuru.webapi.entity.BranchPaymentModeReqDTO;
import com.api.remitGuru.webapi.entity.BranchPaymentModeRespDTO;
import com.api.remitGuru.webapi.service.Transactions;

public class TxnBulkUploadUtils {

	private SQLRepository repository = new SQLRepository();

	private static final String CHARGES_SPLITTER = "--";
	private static final String CALLER_FILE_NAME = "TxnBulkUploadDaemon";
	private static final String LOG_FILE_NAME = "TxnBulkUploadDaemon";

	@SuppressWarnings("rawtypes")
	public ArrayList checkDaemonStatus(String groupId, String daemonName) {
		ArrayList daemonResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");

		if (!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");

		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try {
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in checkDaemonStatus", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

	public int insertTxnFileErrorDetails(List<String> fileInfo) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		String groupId = fileInfo.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		int insertResult = -1;

		try {
			insQry.append(" INSERT INTO TransactionFilesErrors (	");
			insQry.append(" groupId,								");
			insQry.append(" txnFileId,								");
			insQry.append(" recordNumber,							");
			insQry.append(" recordId,								");
			insQry.append(" recordStatus,							");
			insQry.append(" error,									");
			insQry.append(" uploadDate,								");
			insQry.append(" uploadedBy,								");
			insQry.append(" updatedDate,							");
			insQry.append(" updatedBy,								");
			insQry.append(" corpRefNumber )	VALUES	(				");
			insQry.append("				?,							");// groupId
			insQry.append("				?,							");// txnFileId
			insQry.append("				?,							");// recordNumber
			insQry.append("				?,							");// recordId
			insQry.append("				?,							");// recordStatus
			insQry.append("				?,							");// error
			insQry.append("				" + currentdatetime + ",	");// uploadDate
			insQry.append("				?,							");// uploadedBy
			insQry.append("				" + currentdatetime + ",	");// updatedDate
			insQry.append("				?,							");// updatedBy
			insQry.append("				?)							");// corpRefNumber

			params.add(groupId); // groupId
			paramTypes.add(0);
			params.add(fileInfo.get(1)); // txnFileId
			paramTypes.add(0);
			params.add(fileInfo.get(2)); // recordNumber
			paramTypes.add(0);
			params.add(fileInfo.get(3)); // recordId
			paramTypes.add(0);
			params.add(fileInfo.get(4)); // recordStatus
			paramTypes.add(0);
			params.add(fileInfo.get(5)); // error
			paramTypes.add(0);
			params.add(fileInfo.get(6)); // uploadedBy
			paramTypes.add(0);
			params.add(fileInfo.get(7)); // updatedBy
			paramTypes.add(0);
			params.add(fileInfo.get(8)); // corpRefNumber
			paramTypes.add(0);

			try {
				Logger.log("insQry " + insQry + "\n params : " + params, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.CRITICAL, groupId);

				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "txnErrId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertTxnFileErrorDetails inner catch", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertTxnFileErrorDetails", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		return insertResult;
	}

	public String getAgencyIdOfAgent(String groupId, String agentId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<>();
		String agencyId = null;
		try {
			selQry.append(" SELECT 				");
			selQry.append(" 	agencyid,		");
			selQry.append(" 	branchid,		");
			selQry.append(" 	userid			");
			selQry.append(" FROM 				");
			selQry.append(" 	agencyuser		");
			selQry.append(" WHERE 				");
			selQry.append(" 	 groupId = ?	");
			selQry.append(" AND	 userId = ?		");
			// selQry.append(" AND isActive = 'Y' ");

			params.add(groupId);
			paramTypes.add(0);
			params.add(agentId);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
				if (result != null && !result.isEmpty()) {
					String[] data = result.get(0);
					agencyId = data[0];
				}

			} catch (Throwable t) {
				Logger.log("Exception in getAgencyIdOfAgent inner ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Exception in getAgencyIdOfAgent outer ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL);
		}
		return agencyId;
	}

	@SuppressWarnings("unchecked")
	public Map<String, String> getPaymentModes(String groupId, String branchId, String agencyId) {
		Map<String, String> paymentModesMap = new HashMap<>();
		try {

			// Get payment mode list and their value
			Transactions txn = new Transactions();
			BranchPaymentModeReqDTO paymodeListReq = new BranchPaymentModeReqDTO();
			paymodeListReq.setGroupId(groupId);
			paymodeListReq.setBranchId(branchId);
			paymodeListReq.setAgencyId(agencyId);
			BranchPaymentModeRespDTO branchPaymentModeRespDTO = txn.getBranchPaymentModeList(paymodeListReq);
			ArrayList<Map<String, String>> branchPaymentModes = (ArrayList<Map<String, String>>) branchPaymentModeRespDTO.getResponseData();

			for (Map<String, String> map : branchPaymentModes) {
				paymentModesMap.put(map.get("payModeName"), map.get("flatPerFlag") + "--" + map.get("payModeCharges"));
			}
		} catch (Throwable t) {
			Logger.log("Exception in getPaymentModes ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL);
		}
		return paymentModesMap;
	}

	@SuppressWarnings("unchecked")
	public Map<String, String> getPurpose(String groupId, String searchItem) {
		Map<String, String> purposeMap = new HashMap<>();
		try {
			// Get transaction purpose list
			GroupPurposeController purposeCntrl = new GroupPurposeController();
			ArrayList<String> purposeReq = new ArrayList<>();
			purposeReq.add(groupId);
			purposeReq.add(searchItem == null ? "" : searchItem);

			ArrayList<String[]> result = purposeCntrl.getPurposeListForGroup(purposeReq);
			if (result != null && !result.isEmpty()) {
				for (String[] purpose : result) {
					purposeMap.put(purpose[0], purpose[2]);
				}
			}
		} catch (Throwable t) {
			Logger.log("Exception in getPurpose ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL);
		}
		return purposeMap;
	}

	public List<String> getTotalPayableAmountAfterFeeForPaymentMode(Map<String, String> paymentModesMap, String payModeType, String amount, String totalFeesFromExchangeRate) {
		List<String> data = new ArrayList<>(4);
		String[] chargesTypeAndCharges = paymentModesMap.get(payModeType).split(CHARGES_SPLITTER);
		String feeModeType = chargesTypeAndCharges[0]; // Fixed / Percent
		String paymentModeFee = chargesTypeAndCharges[1]; // fees applied to payment Mode
		String totalPaymentModeFee = ""; // calculated based on feeModeType
		String totalPayableAmountAfterFee = ""; // amount + totalPaymentModeFee
		if (chargesTypeAndCharges[0] != null && !chargesTypeAndCharges[0].isEmpty() && chargesTypeAndCharges[0].equals("F")) {
			// Flat Rates
			if (totalFeesFromExchangeRate != null && !totalFeesFromExchangeRate.isEmpty()) {
				totalPaymentModeFee = Float.parseFloat(chargesTypeAndCharges[1]) + Float.parseFloat(totalFeesFromExchangeRate) + "";
			} else {
				totalPaymentModeFee = chargesTypeAndCharges[1];
			}
			totalPayableAmountAfterFee = (Float.parseFloat(amount) + Float.parseFloat(chargesTypeAndCharges[1])) + "";
		} else if (chargesTypeAndCharges[0] != null && !chargesTypeAndCharges[0].isEmpty() && chargesTypeAndCharges[0].equals("P")) {
			// % Rates
			float percentCharges = (Float.parseFloat(amount) * Float.parseFloat(chargesTypeAndCharges[1])) / 100;
			if (totalFeesFromExchangeRate != null && !totalFeesFromExchangeRate.isEmpty()) {
				totalPaymentModeFee = percentCharges + Float.parseFloat(totalFeesFromExchangeRate) + "";
			} else {
				totalPaymentModeFee = percentCharges + "";
			}
			totalPayableAmountAfterFee = (Float.parseFloat(amount) + percentCharges) + "";
		}

		data.add(feeModeType);
		data.add(paymentModeFee);
		data.add(totalPaymentModeFee);
		data.add(totalPayableAmountAfterFee);

		return data;
	}

	public int updateTxnRecordStatus(List<String> fileInfo) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();

		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = fileInfo.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try {
			updQry.append(" Update TxnBulkUploadRecords 	");
			updQry.append(" SET 							");
			updQry.append("		recordStatus  = ?,			");
			updQry.append("		updatedDate = " + currentdatetime + ",	");
			updQry.append("		updatedBy = ?				");
			if (fileInfo.size() >= 6) { // only when transaction is successfully booked
				updQry.append("	,	txnRefno = ?				");
			}
			updQry.append("	WHERE							");
			updQry.append("		groupId = ? 				");
			updQry.append(" AND txnFileId = ? 				");
			updQry.append(" AND txnRecordId = ? 			");

			params.add(fileInfo.get(3)); // recordStatus
			paramTypes.add(0);
			params.add(fileInfo.get(4)); // updatedBy
			paramTypes.add(0);
			if (fileInfo.size() >= 6) {
				params.add(fileInfo.get(5)); // txnRefno
				paramTypes.add(0);
			}
			params.add(fileInfo.get(0)); // groupId
			paramTypes.add(0);
			params.add(fileInfo.get(1)); // txnFileId
			paramTypes.add(0);
			params.add(fileInfo.get(2)); // txnRecordId
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				updateResult = -1;
				Logger.log("Error in updateTxnRecordStatus inner catch", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTxnRecordStatus", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		return updateResult;
	}

}
