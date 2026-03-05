package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.LuluIntegrationController;

public class LuluDeamon {

	private final String logFileName = "LuluDeamon";
	private final String callerFileName = "LuluDeamonStatusCheck";

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	@SuppressWarnings("rawtypes")
	public ArrayList getTransactionStatusDetailsLists(ArrayList txnData) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT				");
		query.append(" d.groupId,			");
		query.append(" a.sendUserId,		");
		query.append(" d.loginId,			");
		query.append(" a.txnRefNo,			");
		query.append(" a.rgtn,				");
		query.append(" a.luluTransactionId,	");
		query.append(" b.statusCode			");
		query.append(" FROM					");
		query.append(" Transactions a,		");
		query.append(" TransactionStatusDetails b,	");
		query.append(" status c,			");
		query.append(" usermaster d			");
		query.append(" WHERE				");
		query.append(" a.rgtn = b.rgtn		");
		query.append(" and a.sendUserId=d.userId	 ");
		query.append(" AND b.statusCode = c.statusCode 	 ");
		query.append(" AND a.sendGroupId = ?	");
		query.append(" AND b.statusCode = ?	");
		query.append(" and a.luluTransactionId is not null ");

		params.add((String) txnData.get(0));
		paramTypes.add(0);
		params.add((String) txnData.get(1));
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, (String) txnData.get(0));
		} catch (Throwable t) {
			Logger.log("Error in getTransactionStatusDetailsLists", callerFileName, logFileName, t, Logger.CRITICAL, (String) txnData.get(0));
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}

	public int updateTransactionStatusDetails(String rgtn, String groupid, String statusCode) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				"); // 0
			updQry.append("		updatedDate=GETDATE(),			"); // 1
			updQry.append("		updatedBy='-7'				"); // 2
			updQry.append("		where rgtn=?					"); // 3
			updQry.append("		and statuscode != '203'			");

			params.add(statusCode);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, callerFileName, logFileName, null, Logger.INFO, groupid);
			} catch (Throwable t) {
				Logger.log("Error in updateTransactionStatusDetails Inner : ", callerFileName, logFileName, t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTransactionStatusDetails : ", callerFileName, logFileName, t, Logger.CRITICAL, groupid);
			updateResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}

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
			Logger.log("Error in checkDaemonStatus", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

	@SuppressWarnings({ "unchecked", "rawtypes", "unused" })
	public void callLuluStatusAPI(String groupId, String txnStatusCode) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "LULU_STATUS_UPDATE_DAEMON");
		} catch (Exception e) {
			Logger.log("LULU_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, callerFileName, logFileName, e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("TRANSFAST_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, callerFileName, logFileName, null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {

			String txnRefNo = "", rgtn = "", sendUserId = "", statusCode = "", subStatusCode = "", currStatusCode = "", loginId = "", luluTransactionId = "";

			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();

			userData.add(groupId);
			userData.add(txnStatusCode);

			try {
				txnData = getTransactionStatusDetailsLists(userData);
			} catch (Throwable t) {
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (txnData != null && txnData.size() > 0) {

				Logger.log("txnData size :" + txnData.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

				for (int x = 0; x < txnData.size(); x++) {
					String[] temp = (String[]) txnData.get(x);
					try {
						groupId = temp[0] == null ? "" : temp[0];
						sendUserId = temp[1] == null ? "" : temp[1];
						loginId = temp[2] == null ? "" : temp[2];
						txnRefNo = temp[3] == null ? "" : temp[3];
						rgtn = temp[4] == null ? "" : temp[4];
						luluTransactionId = temp[5] == null ? "" : temp[5];
						currStatusCode = temp[6] == null ? "" : temp[6];
					} catch (Throwable t) {
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}

					Logger.log("rgtn :" + rgtn + " txnRefNo :" + txnRefNo + " sendUserId :" + sendUserId + " loginId : " + loginId + " luluTransactionId :" + luluTransactionId, callerFileName, logFileName, null, Logger.INFO, groupId);

					String apiStatus = "F", txnState = "", subState = "";

					try {

						LuluIntegrationController controller = new LuluIntegrationController();

						// get the access token
						String accessToken = "";
						ArrayList<String> luluApiData = new ArrayList<>();
						luluApiData.add(groupId);
						luluApiData.add(sendUserId);
						Map<String, Object> resultData = controller.getAccessToken(luluApiData);

						if (resultData.isEmpty() || !resultData.containsKey("access_token") || resultData.get("access_token") == null || ((String) resultData.get("access_token")).isEmpty()) {
							Logger.log("Error in getting access token", callerFileName, logFileName, null, Logger.INFO, groupId);
							return;
						} else {
							accessToken = (String) resultData.get("access_token");
						}

						luluApiData.add(accessToken);
						luluApiData.add(luluTransactionId);

						Map<String, Object> enquiryData = controller.enquireTransaction(luluApiData);
						if (enquiryData.isEmpty() || !enquiryData.containsKey("status") || enquiryData.get("status") == null || ((String) enquiryData.get("status")).isEmpty()) {
							Logger.log("Error in enquire-transaction", callerFileName, logFileName, null, Logger.INFO, groupId);
							return;
						}

						apiStatus = enquiryData.containsKey("apiStatus") ? (String) enquiryData.get("apiStatus") : "F";
						txnState = enquiryData.containsKey("state") ? (String) enquiryData.get("state") : "";
						subState = enquiryData.containsKey("sub_state") ? (String) enquiryData.get("sub_state") : "";

					} catch (Throwable t) {
						Logger.log("Error in enquire-transaction", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						return;
					}

					if ("S".equalsIgnoreCase(apiStatus) && !"".equals(txnState) && !"".equals(txnState)) {
						// update status responses in transaction details
						int updResult = -1;
						/*if ("INITIATED".equals(txnState)) // accepted, verified,
							statusCode = "101";
						else if ("IN PROGRESS".equals(txnState)) // PAYMENT SETTLED, AML COMPLETED
							statusCode = "152";
						else if ("IN PROGRESS".equals(txnState)) // TXN PREPARED, RELEASED
							statusCode = "202";
						else if ("COMPLETED".equals(txnState)) // CREDITED, RECONCILED
							statusCode = "203";
						else if ("REJECTED".equals(txnState)) // ORDER REJECTED
							statusCode = "302";
						else if ("FAILED".equals(txnState)) // FAILED
							statusCode = "301";
//						else if ("funds_refunded".equals(txnState))
//							statusCode = "307";
						else
							statusCode = "101";*/
						
						
						if ("ACCEPTED".equals(txnState) || "INITIATED".equals(txnState))
							statusCode = "101";
						else if ("REJECTED".equals(txnState) || "FAILED".equals(txnState))
							statusCode = "302";
						else if ("IN_PROGRESS".equals(txnState))
						{
							statusCode = "152";
							
							if ("PAYMENT_PENDING".equals(subState))
								subStatusCode = "15201";
							else if ("PAYMENT_AWAIT_CLEARANCE".equals(subState))
								subStatusCode = "15202";
							else if ("PAYMENT_FAILED".equals(subState))
								subStatusCode = "15203";
							else if ("PAYMENT_APPROVED".equals(subState))
								subStatusCode = "15204";
							else if ("PAYMENT_PENDING".equals(subState))
								statusCode 	  = "101";
							else if ("TXN_PREPARED".equals(subState))
								subStatusCode = "15205";
							else if ("BALANCE_IN_SUFFICIENT".equals(subState))
								subStatusCode = "15206";
							else if ("PAYMENT_SETTLED".equals(subState))
								subStatusCode = "15207";
							else if ("PAYMENT_REJECTED".equals(subState))
								statusCode 	  = "302";
							else if ("AML_PENDING".equals(subState))
								subStatusCode = "15208";
							else if ("AML_COMPLETED".equals(subState))
								subStatusCode = "15209";
							else if ("AML_MARKED_FOR_EDD".equals(subState))
								subStatusCode = "15210";
							else if ("AML_EDD_COLLECTED".equals(subState))
								subStatusCode = "15211";
							else if ("AWAITING_CLEARANCE".equals(subState))
								subStatusCode = "15212";
							else if ("CLEARANCE_ACCEPTED".equals(subState))
								subStatusCode = "15213";
							else if ("TXN_VERIFIED".equals(subState))
								subStatusCode = "15214";
							else if ("STOP_PAYMENT_REQUESTED".equals(subState))
								subStatusCode = "301";
							else if ("STOP_PAYMENT_CONFIRMED".equals(subState))
								subStatusCode = "301";
						}
						else if ("EXECUTED".equals(txnState))
							statusCode = "202";
						else if ("COMPLETED".equals(txnState))
						{
							statusCode = "203";
							
							if ("RECONCILED".equals(subState))
								subStatusCode = "20301";
						}
						else
							statusCode = "101";
						
						if(!(currStatusCode.equals(statusCode)))
						{
							try 
							{
								updResult = updateTransactionStatusDetails(rgtn, groupId, statusCode);
							}
							catch (Throwable t) 
							{
								Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
							}

							if (updResult != -1 && !"101".equals(statusCode)) { // && "203".equals(statusCode)) {  added 101 condition to avoid duplicate mail
								// Send Transaction Booked Mail and SMS
								EventHandler eh = new EventHandler();
								eh.setGroupId(groupId); // Group Id
								eh.setUserId(sendUserId); // User Id
								eh.setRgtn(rgtn); // RGTN

								eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
								eh.raiseEvent();

								eh.setEventName("SMS_TXN_STATUS_" + statusCode);
								eh.raiseEvent();

								eh.setEventName("MAIL_TXN_STATUS_RECV_" + statusCode);
								eh.raiseEvent();

								eh.setEventName("SMS_TXN_STATUS_RECV_" + statusCode);
								eh.raiseEvent();
							}
						}
						else
						{
							Logger.log("current status is not equal to statusCode:"+statusCode+ ": currStatusCode :" + currStatusCode, callerFileName, logFileName, null, Logger.INFO, groupId.toUpperCase());
						}	

						Logger.log("updateTransactionStatusDetails : updResult :" + updResult, callerFileName, logFileName, null, Logger.INFO, groupId.toUpperCase());
					}

				}
			}
		} else {
			Logger.log("updateTransactionStatusDetails Daemon Status :" + daemonStatus + ": Is Daemon Active :" + daemonIsActive, callerFileName, logFileName, null, Logger.INFO, groupId);
		}
	}

}
