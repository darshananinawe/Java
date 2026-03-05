package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class RexDeamon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	public ArrayList getRexTxnStatusDetailsList(String groupId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT				");
		query.append(" id,					");
		query.append(" groupId,				");
		query.append(" userId,				");
		query.append(" txnRefNo,			");
		query.append(" rgtn,				");
		query.append(" mtRefNo,				");
		query.append(" txnStatus,			");
		query.append(" authorizeTxnStatus 	");
		query.append(" FROM					");
		query.append(" RexTxnStatusDetails 	");
		query.append(" WHERE				");
		query.append(" groupId = ?			");
		query.append(" AND txnStatus NOT IN ('P') "); // TODO put value here, after Saurabh's confirmation
		query.append(" AND txnStatus is not null  ");

		params.add(groupId);
		paramTypes.add(0);

//		N -Not Authorised
//		A -Authorised / Accepted at REX
//		P-Payout done
//		C-Remittance Cancelled upon Agent Integrators request
//		H-Transaction Hold
//		K-Invalid Transaction PIN number
//		B-Transaction Accepted at REX & started processing for the next level

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getTransactionStatusDetailsLists", "RexDaemon.java", "RexDaemon", t, Logger.CRITICAL, groupId);
		}
		return result;
	}

	public int updateTransactionStatusDetails(String groupid, String id, String txnStatus) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE RexTxnStatusDetails 		");
			updQry.append("		SET  						");
			updQry.append("		txnStatus 	=	?,			");
			updQry.append("		updatedDate	=	GETDATE(),	");
			updQry.append("		updatedBy	=	'-7'	");
			updQry.append("		WHERE  						");
			updQry.append("		id 			= ?				");

			params.add(txnStatus);
			paramTypes.add(0);
			params.add(id);
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "RexDaemon.java", "RexDaemon", null, Logger.INFO, groupid);
			} catch (Throwable t) {
				Logger.log("Error in updateTransactionStatusDetails Inner : ", "RexDaemon.java", "RexDaemon", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTransactionStatusDetails : ", "RexDaemon.java", "RexDaemon", t, Logger.CRITICAL, groupid);
			updateResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}

	public ArrayList checkDaemonStatus(String groupId, String daemonName) {
		ArrayList daemonResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");

		if (!"ORACLE".equals(repository.getDatabaseType(groupId)))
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
			Logger.log("Error in checkDaemonStatus", "RexDaemon.java", "RexDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

	public void callRexStatusAPI(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "REX_TXN_STATUS_UPDATE_DAEMON");
		} catch (Exception e) {
			Logger.log("REX_TXN_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, "RexDaemon.java", "RexDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("REX_TXN_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Daemon Active " + daemonIsActive, "RexDaemon.java", "RexDaemon", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {
			RexIntegration rexIntegration = new RexIntegration();

			HashMap<String, String> resMap = new HashMap<String, String>();
			HashMap<String, String> resGenAccToken = new HashMap<String, String>();

			String id = "", txnRefNo = "", rgtn = "", userId = "", statusCode = "", txnStatus = "", mtRefNo = "", authorizeTxnStatus = "";

			ArrayList txnData = new ArrayList();
			try {
				txnData = getRexTxnStatusDetailsList(groupId);
			} catch (Throwable t) {
				Logger.log("ERROR: Could Not Get Records By getRexTxnStatusDetailsList  : ", "RexDaemon.java", "RexDaemon", t, Logger.CRITICAL);
			}

			if (txnData != null && txnData.size() > 0) {

				Logger.log("txnData size :" + txnData.size(), "RexDaemon.java", "RexDaemon", null, Logger.INFO, groupId);

				for (int x = 0; x < txnData.size(); x++) {
					String[] temp = (String[]) txnData.get(x);
					try {
						id = temp[0] == null ? "" : temp[0];
						groupId = temp[1] == null ? "" : temp[1];
						userId = temp[2] == null ? "" : temp[2];
						txnRefNo = temp[3] == null ? "" : temp[3];
						rgtn = temp[4] == null ? "" : temp[4];
						mtRefNo = temp[5] == null ? "" : temp[5];
						txnStatus = temp[6] == null ? "" : temp[6];
						authorizeTxnStatus = temp[7] == null ? "" : temp[7];
					} catch (Throwable t) {
						Logger.log("ERROR: error in getting  getRexTxnStatusDetailsList temp  : ", "RexDaemon.java", "RexDaemon", t, Logger.CRITICAL);
					}

					Logger.log("rgtn :" + rgtn + " txnRefNo :" + txnRefNo + " userId :" + userId + " mtRefNo : " + mtRefNo + " txnStatus :" + txnStatus + " authorizeTxnStatus :" + authorizeTxnStatus, "RexDaemon.java", "RexDaemon", null, Logger.INFO, groupId);

					ArrayList<String> requestData = new ArrayList<String>();
					requestData.add(groupId);
					requestData.add(userId);
					requestData.add(rgtn); // PartnerTransactionNo - sending RGTN
					requestData.add("5"); // ProductId = 1 Cash, 5 Bank, 7 Card, 8 Wallet
					Map<String, Object> statusCheck = rexIntegration.statusCheck(requestData);

					if (statusCheck != null && statusCheck.isEmpty() && statusCheck.containsKey("Status") && statusCheck.get("Status") != null) {
						String newTxnStatus = (String) statusCheck.get("Status");

						Logger.log("updateTransactionStatusDetails : oldTxnStatus :" + txnStatus + " newTxnStatus : " + newTxnStatus, "RexDaemon.java", "RexDaemon", null, Logger.INFO, groupId.toUpperCase());

						if (!txnStatus.equals(newTxnStatus)) {
							updateTransactionStatusDetails(groupId, id, newTxnStatus);
						} else {
							Logger.log("statusCheck returned same status, not updating " + newTxnStatus, "RexDaemon.java", "RexDaemon", null, Logger.INFO, groupId.toUpperCase());
						}

					} else {
						Logger.log("Access Token is Blank :", "RexDaemon.java", "RexDaemon", null, Logger.INFO, groupId.toUpperCase());
					}
				}
			}
		} else {
			Logger.log("updateTransactionStatusDetails Daemon Status :" + daemonStatus + ": Is Daemon Active :" + daemonIsActive, "RexDaemon.java", "RexDaemon", null, Logger.INFO, groupId);
		}
	}

}
