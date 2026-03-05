package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class TxnInquiryDaemon {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	com.api.remitGuru.component.util.Integrations intgUtil = new com.api.remitGuru.component.util.Integrations();
	com.api.remitGuru.web.controller.TransactionReconciliationController txnReconCntrl = new com.api.remitGuru.web.controller.TransactionReconciliationController();

	public int checkTxnDisbDataExists(String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		int result = -1;

		// add time check query
		StringBuffer selectRecordQry = new StringBuffer();

		selectRecordQry.append(" SELECT						");
		selectRecordQry.append("	a.rgtn,					");// 0
		selectRecordQry.append("	a.txnRefNo,	        	");// 1
		selectRecordQry.append("	a.disbStatus,			");// 2
		selectRecordQry.append("	a.createdDate,			");// 3
		selectRecordQry.append("	a.updatedDate,			");// 4

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{	
			selectRecordQry.append("	CASE WHEN a.updatedDate < (CURRENT_TIMESTAMP - interval '30' minute)	");
		}
		else
		{
			selectRecordQry.append("	CASE WHEN a.updatedDate < DateADD(mi, -30, CURRENT_TIMESTAMP)	");
		}
		
		selectRecordQry.append("		THEN 'Y' ELSE 'N' END upDate30,								");// 5
		selectRecordQry.append("	a.attemptCnt,			");// 6
		selectRecordQry.append("	a.mandateType,			");// 7
		selectRecordQry.append("	b.sendGroupId,			");// 8
		selectRecordQry.append("	b.sendUserId,			");// 9
		selectRecordQry.append("	b.sendModeCode,			");// 10
		selectRecordQry.append("	b.programCode,			");// 11
		selectRecordQry.append("	c.amtArrivedDate		");// 12

		selectRecordQry.append(" FROM						");
		selectRecordQry.append("	TxnDisbursmentStatus a,	");
		selectRecordQry.append("	Transactions b,			");
		selectRecordQry.append("	TransactionStatusDetails c ");
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append("	 a.rgtn = b.rgtn		");
		selectRecordQry.append(" AND b.rgtn = c.rgtn		");
		selectRecordQry.append(" AND c.recordStatus = 'A'	");
		selectRecordQry.append(" AND a.disbStatus = 'H'		");
		selectRecordQry.append(" AND a.groupId = ?			");
		selectRecordQry.append(" AND a.mandateType IN ('IMPS','IFT')		");

		params.add(groupId);
		paramTypes.add(0);

		ArrayList recordData = new ArrayList();
		try {
			Logger.log("checkTxnDisbDataExists selectRecordQry :" + selectRecordQry + ": params:" + params + ":","TxnInquiryDaemon.java", "InquiryDaemon", null, Logger.INFO, groupId);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			if (recordData != null && recordData.size() > 0) {
				// result = -9;
				for (int i = 0; i < recordData.size(); i++) {

					String temp[] = (String[]) recordData.get(i);
					String rgtn = temp[0] == null ? "" : temp[0];
					String txnRefNo = temp[1] == null ? "" : temp[1];
					String attemptCnt = temp[6] == null ? "" : temp[6];
					String disbStatus = temp[2] == null ? "" : temp[2];
					String mandateType = temp[7] == null ? "" : temp[7];
					String updDateChkWaitFlag = temp[5] == null ? "" : temp[5];
					String sendModeCode = temp[10] == null ? "" : temp[10];
					String programCode = temp[11] == null ? "" : temp[11];
					String userId = temp[9] == null ? "" : temp[9];
					String amtArrivedDate = temp[12] == null ? "" : temp[12];

					String toStatusCode = "";

					Logger.log("Disb Status rgtn:" + rgtn + ": txnRefNo:" + temp[1] + ": status :" + disbStatus + ":","TxnInquiryDaemon.java", "InquiryDaemon", null, Logger.INFO,groupId);

					// write code for inquiry
					String disbResult = checkInquiry(groupId, rgtn, txnRefNo, mandateType, attemptCnt);

					Logger.log("Disb Status rgtn:" + rgtn + ": txnRefNo:" + temp[1] + ": disbResult :" + disbResult + ":","TxnInquiryDaemon.java", "InquiryDaemon", null, Logger.INFO,groupId);

					String inqResult = disbResult.split("~")[0];
					String disbErrCode = disbResult.split("~")[1];
					
					if ("SUCCESS".equals(inqResult)) {
						toStatusCode = "203";
						disbStatus = "S";

						if ("ICA".equals(groupId) && "ACH".equals(sendModeCode) && "FERINST".equals(programCode)) {
							if ("".equals(amtArrivedDate))
								toStatusCode = "215";
						}
					}
					else if ("HOLD".equals(inqResult)) {
						toStatusCode = "205"; // need to check
						disbStatus = "H";
						Logger.logEvent(groupId, userId, "", rgtn, "205", "Processing", mandateType+" Transaction on hold");
					}
					else if ("RETRY".equals(inqResult)) {
						toStatusCode = "205"; // need to check
						disbStatus = "H";
						Logger.logEvent(groupId, userId, "", rgtn, "205", "Processing",mandateType+" Transaction on retry");
					}
					else if ("REPUSH".equals(inqResult)) {
						// retrigger to api integration
						int updDisbStatusResult = -1;

						updDisbStatusResult = updateTxnStatus(groupId,rgtn);
						
						Logger.log("inq Status rgtn:" + rgtn + ": inqResult :" + inqResult + ":updDisbStatusResult:"+updDisbStatusResult,"TxnInquiryDaemon.java", "InquiryDaemon", null, Logger.INFO,groupId);

						Logger.logEvent(groupId, userId, "", rgtn, "202", "Processing", "IMPS Fund Transfer Repushed.");
					}
					else if ("FAIL".equals(inqResult)) {
						toStatusCode = "204"; //need to check
						disbStatus = "F";
						
						Logger.logEvent(groupId, userId, "", rgtn, "204", "Processing", "Disbursement Fail");
					}
					else
					{
						toStatusCode = "205";
						disbStatus = "E";
						Logger.logEvent(groupId,userId,"",rgtn,"205","Processing","Unknown Error");
					}

					if (!"".equals(toStatusCode)) {
						try {
							int updDisbStatusResult = -1;

							ArrayList disbStatusData = new ArrayList();
							disbStatusData.add(groupId);
							disbStatusData.add(rgtn);
							disbStatusData.add(toStatusCode);
							disbStatusData.add("-7");
							disbStatusData.add("-33"); // updatedUlid);
							disbStatusData.add(disbStatus);
							disbStatusData.add("Y");
							disbStatusData.add(mandateType);

							updDisbStatusResult = updateTransactionStatus(disbStatusData);

							if (updDisbStatusResult != -1) {
								// Send Transaction Booked Mail and SMS
								EventHandler eh = new EventHandler();
								eh.setGroupId(groupId); // Group Id
								eh.setUserId(userId);
								eh.setRgtn(rgtn);

								eh.setEventName("MAIL_TXN_STATUS_" + toStatusCode);
								eh.raiseEvent();

								eh.setEventName("SMS_TXN_STATUS_" + toStatusCode);
								eh.raiseEvent();
							}
						} catch (Throwable t) {
							Logger.log("Error while updating disbursement status for rgtn :" + rgtn + ": mandateType :"+ mandateType + ": toStatusCode :" + toStatusCode + ":","TxnInquiryDaemon.java", "InquiryDaemon", t, Logger.CRITICAL,groupId);
						}
					}
				}
			} else {
				result = -8;
			}
		} catch (Throwable t) {
			Logger.log("Error in checkTxnDisbDataExists1", "TxnInquiryDaemon.java", "InquiryDaemon", t, Logger.CRITICAL,groupId);
			recordData = null;
		} finally {
			params = null;
			paramTypes = null;
			recordData = null;
			selectRecordQry = null;
		}

		return result;
	}

	public String checkInquiry(String groupId, String rgtn, String txnRefno, String mandateType, String attemptCnt) {
		ArrayList<String> inquiryData = new ArrayList<>();
		inquiryData.add(groupId);
		inquiryData.add(rgtn);
		inquiryData.add(txnRefno);
		inquiryData.add(mandateType);
		inquiryData.add(attemptCnt);
		inquiryData.add("0"); // TODO userId required

		Logger.log("inquiryData:" + inquiryData, "TxnInquiryDaemon.java", "InquiryDaemon", null, Logger.INFO, groupId);

		String inqStaus = "FAIL";

		try {
			// call inquiry as per api
			switch (mandateType) {
			case "IFT": // internal fund transfer, ICICI call it CDCI
				inqStaus = txnReconCntrl.cdciFundTransferStatusInquiry(inquiryData);
				break;
			case "IMPS":
				inqStaus = txnReconCntrl.impsFundTransferStatusInquiry2(inquiryData);
				break;
			case "NEFT":
				// TODO implement it later
				inqStaus = "HOLD";
				break;
			case "RTGS":
				// TODO implement it later
				inqStaus = "HOLD";
				break;
			default:
				// use it if we have any one of these in default
				inqStaus = "HOLD";
				break;
			}
		} catch (Throwable t) {
			Logger.log("Error in checkTxnDisbDataExists in case block", "TxnInquiryDaemon.java", "InquiryDaemon", t,Logger.CRITICAL, groupId);
		}

		return inqStaus;
	}

	public int updateTransactionStatus(ArrayList txnInfo) {
		ArrayList quries = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int dataArrayStart = 4;
		int insertResult = -1;
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String) txnInfo.get(0));

		try {
			updQry = new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	");
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn	IN	(" + ((String) txnInfo.get(1)) + ")	");
			updQry.append(" AND	recordStatus  = 'U'				");

			quries.add(updQry.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			updQry = new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	");
			updQry.append("		   statusCode = ?,			");
			updQry.append("		   mandateType = ?,			");
			updQry.append("		   updatedBy	= ? ,		");
			updQry.append("		   updatedUlId	= ? ,		");
			
			if("203".equals((String)txnInfo.get(2)))
				updQry.append("		   payDate		= " + currentdatetime + ",	"); 
			
			updQry.append("		   updatedDate	= " + currentdatetime + "	");
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	(" + (((String) txnInfo.get(1))) + ")	");

			quries.add(updQry.toString());

			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();

			params.add((String) txnInfo.get(2));// statusCode
			paramTypes.add(0);
			params.add((String) txnInfo.get(7));// mandateType
			paramTypes.add(0);
			params.add((String) txnInfo.get(3));// updatedBy
			paramTypes.add(0);
			params.add((String) txnInfo.get(4));// updatedUlId
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			updQry = new StringBuffer();

			updQry.append(" UPDATE	 TxnDisbursmentStatus	SET	");
			updQry.append("		   disbLeg1Status = ?,			");
			updQry.append("		   disbStatus	= ?,			");
			if("S".equals((String)txnInfo.get(6)))
				updQry.append("		   vostroDebitDate	= " + currentdatetime + ",	"); 
			updQry.append("		   updatedBy	= ? ,			");
			updQry.append("		   updatedUlId	= ? ,			");
			updQry.append("		   updatedDate	= " + currentdatetime + "	");
			updQry.append(" WHERE								");
			updQry.append(" 	rgtn IN	(" + (((String) txnInfo.get(1))) + ")	");

			quries.add(updQry.toString());

			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();

			params.add((String) txnInfo.get(6));// cdciDisbStatus
			paramTypes.add(0);
			params.add((String) txnInfo.get(5));// disbStatus
			paramTypes.add(0);
			params.add((String) txnInfo.get(3));// updatedBy
			paramTypes.add(0);
			params.add((String) txnInfo.get(4));// updatedUlId
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			Logger.log("updateTransactionStatus :" + quries + ": paramsList :" + paramsList + ":", "TxnInquiryDaemon.java","InquiryDaemon", null, Logger.INFO, (String) txnInfo.get(0));

			try {
				Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList,"TxnInquiryDaemon.java", "InquiryDaemon", null, Logger.INFO, (String) txnInfo.get(0));
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String) txnInfo.get(0));
			} catch (Throwable t) {
				Logger.log("Error in updateTransactionStatus", "TxnInquiryDaemon.java", "InquiryDaemon", null, Logger.INFO,(String) txnInfo.get(0));
			}
		}

		catch (Throwable t) {
			Logger.log("Error in updateTransactionStatus", "TxnInquiryDaemon.java", "InquiryDaemon", t, Logger.CRITICAL,(String) txnInfo.get(0));
			insertResult = -1;
		} finally {
			updQry = null;
			quries = null;
			params = null;
			paramTypes = null;
			paramsList = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public int updateTxnStatus(String groupId, String rgtn)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		StringBuffer updQry				= new StringBuffer();
		int result 						= -1;	
		
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		updQry		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		updQry.append(" UPDATE  TransactionStatusDetails SET ");						
		updQry.append("		statusCode			= '202',	");
		updQry.append("		authorizedBy		= ? ,		");
		updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
		updQry.append("		updatedBy			= ? ,		");
		updQry.append("		updatedDate			= " + currentdatetime + ",");
		updQry.append("		recordStatus		= 'A' 		");
		updQry.append("	WHERE 								");
		updQry.append("		rgtn				= ?			");
		
		params.add("-7");
		paramTypes.add(0);
		params.add("-7");
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		quries.add(updQry.toString());

		paramsList.add(params);
		paramTypesList.add(paramTypes);
		
		updQry		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		updQry.append(" Update TxnDisbursmentStatus set disbStatus = 'P' where rgtn = ? ");	
		
		params.add(rgtn);
		paramTypes.add(0);
		
		quries.add(updQry.toString());

		paramsList.add(params);
		paramTypesList.add(paramTypes);

		try 
		{
			result = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnStatus", "TxnInquiryDaemon.java", "InquiryDaemon", t, Logger.CRITICAL,groupId);
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry          = null;
		}
		
		return result;
	}
}
