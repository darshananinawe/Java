package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AlfaNowIntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.webapi.entity.TransactionDataResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;
import com.api.remitGuru.webapi.service.Transactions;

public class AlfaNowDisbursementProcessingDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void startDisbursementProcessingDaemon(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "DISBURSEMENT_PROCESSING_DEAMON");
		} catch (Exception e) {
			Logger.log("DISBURSEMENT_PROCESSING_DEAMON () >> Exception in checking Daemon Status groupId : " + groupId, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult == null || daemonResult.isEmpty()) {
			Logger.log("DISBURSEMENT_PROCESSING_DEAMON Daemon Not Found :" + daemonResult, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);
			return;
		}

		for (int i = 0; i < daemonResult.size(); i++) {
			String temp[] = (String[]) daemonResult.get(i);
			daemonStatus = temp[1];
			daemonIsActive = temp[2];
		}

		if (!daemonStatus.equals("1") && !daemonIsActive.equals("Y")) {
			Logger.log("DISBURSEMENT_PROCESSING_DEAMON Daemon Status :" + daemonStatus + ": Payment Daemon Active :" + daemonIsActive, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);
			return;
		}

		Logger.log("DISBURSEMENT_PROCESSING_DEAMON >> Processing Started", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

		try {
			
			String postingDisbPart = EnvProperties.getValue("ALN_DISBURSEMENT_POSTING_PARTNER", groupId);
			String recvAgentList = "";
			
			if(postingDisbPart != null && !postingDisbPart.equals(""))
			{
				if(postingDisbPart.indexOf(",") > 0)
				{
					String tmpList[] = postingDisbPart.split(",");
					
					for(int j=0; j< tmpList.length; j++)
					{
						if(j == 0)
							recvAgentList = "'" + tmpList[j] + "'";
						else
							recvAgentList = recvAgentList +",'"+ tmpList[j]+"'";
					}
				}
				else
					recvAgentList = postingDisbPart;
			}
				

			// get records for processing
			List<String> data = new ArrayList<>(2);
			data.add(groupId);
			data.add("P");
			data.add(recvAgentList);
			
			ArrayList recordsForProcessing = getRecordsForProcessing(data);

			// get records of R status
			data.set(1, "R");
			ArrayList recordsForConfirmation = getRecordsForConfirmation(data);

			recordsForProcessing.addAll(recordsForConfirmation);

			startDisbursementProcessing(groupId, recordsForProcessing);

		} catch (Throwable t) {
			Logger.log("4003 Error in calling rateFetchIntegration()  ", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, groupId);
		}

	}

	@SuppressWarnings("rawtypes")
	private ArrayList checkDaemonStatus(String groupId, String daemonName) {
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
			Logger.log("Error in checkDaemonStatus", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

	@SuppressWarnings("rawtypes")
	private ArrayList getRecordsForProcessing(List<String> data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

//		query.append("SELECT dpq.sendUserId, dpq.rgtn, dpq.disbPartner, dpq.processingPtatus, gbdpsc.bankId, dpq.disbProcId, dpq.sendUserId FROM DISBPARTNERPROCESSINGQUEUE dpq LEFT JOIN  GrpCntCurProcPartner gccpp ON gccpp.procPartner = dpq.disbPartner LEFT JOIN GrpBankDisbProcScheduleConfig gbdpsc ON gbdpsc.bankId = gccpp.procPartner WHERE ");
//		query.append(" dpq.groupId = ? ");
//		query.append(" AND ");
//		query.append(" dpq.processingPtatus = ? ");
//		query.append(" AND gbdpsc.ISACTIVE='Y' AND gbdpsc.bankId = gccpp.bankId ");
//		query.append(" AND gbdpsc.transmissionType IN ('IMMEDIATE_PROCESSING','SCHEDULED') AND CAST(GETDATE() as time) BETWEEN CAST(txnStartTime as time) AND CAST(txnEndTime as time) ");

		/*query.append(" SELECT distinct dpq.disbProcId, dpq.sendUserId, dpq.rgtn, dpq.disbPartner, dpq.processingPtatus, dpq.disbRefNo, gbdpsc.bankId ");
		query.append(" FROM DISBPARTNERPROCESSINGQUEUE dpq, GrpCntCurProcPartner gccpp, GrpBankDisbProcScheduleConfig gbdpsc	 ");
		query.append(" WHERE gbdpsc.bankId = gccpp.bankId 	");
		query.append(" AND dpq.groupId = gccpp.groupId 		");
		query.append(" AND dpq.groupid = gbdpsc.groupId		");
		query.append(" AND dpq.groupId = ?					");
		query.append(" AND dpq.processingPtatus = ? 		");
		query.append(" AND dpq.disbPartner = gccpp.procPartner ");
		query.append(" AND gbdpsc.transmissionType IN ('IMMEDIATE_PROCESSING','SCHEDULED') ");
		query.append(" AND gbdpsc.ISACTIVE='Y' ");
		query.append(" AND CAST(GETDATE() as time) BETWEEN CAST(txnStartTime as time) AND CAST(txnEndTime as time) ");*/
		
		query.append(" SELECT distinct 											");
		query.append("  dpq.disbProcId, dpq.sendUserId, dpq.rgtn, dpq.disbPartner, dpq.processingPtatus, dpq.disbRefNo, gbdpsc.bankId, t.txnRefNo	");
		query.append("  FROM DISBPARTNERPROCESSINGQUEUE dpq,								");
		query.append("  GrpBankDisbProcScheduleConfig gbdpsc, transactions t, TransactionStatusDetails t1			");
		query.append("  WHERE												");
		query.append("  dpq.groupid = gbdpsc.groupId									");
		query.append("  AND dpq.groupId = ?										");
		query.append("  AND dpq.processingPtatus = ?								");
		query.append("  AND dpq.rgtn = t.rgtn								");
		query.append("  AND t.rgtn = t1.rgtn								");
		query.append("  AND t.rgtn NOT IN (select rgtn from RefundTransactionDetails)						");
		query.append("  AND (CAST(statuscode as varchar))+'-'+(CAST(subStatusCode as varchar)) not in('202-3089','202-50101','202-50102','202-50103')						");
		query.append("  AND dpq.groupid = t.sendgroupId									");
		query.append("  AND dpq.disbPartner = gbdpsc.bankcode								");
		
		if(data.get(2) != null && !data.get(2).equals(""))
			query.append("  AND dpq.disbPartner IN ("+data.get(2)+")								");
		
		query.append("  AND (gbdpsc.transmissionType ='IMMEDIATE_PROCESSING' or ( gbdpsc.transmissionType ='SCHEDULED' and   CAST(GETDATE() as time) BETWEEN CAST(txnStartTime as time) AND CAST(txnEndTime as time)))	");
		query.append(" AND gbdpsc.ISACTIVE='Y'	");

		params.add(data.get(0)); // groupid
		paramTypes.add(0);
		params.add(data.get(1)); // processingStatus
		paramTypes.add(0);
		
		if(data.get(2) != null && !data.get(2).equals(""))
		{
			//params.add(data.get(2)); // recvAgency
			//paramTypes.add(0);
		}

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, (String) data.get(0));

			Logger.log(" getRecordsForProcessing query :" + query + "\n params :" + params + "\n result :" + result.size(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in getRecordsForProcessing", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
		}

		return result;
	}

	@SuppressWarnings("rawtypes")
	private ArrayList getRecordsForConfirmation(List<String> data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT distinct dpq.disbProcId, dpq.sendUserId, dpq.rgtn, dpq.disbPartner, dpq.processingPtatus, dpq.disbRefNo, '' ");
		query.append(" FROM DISBPARTNERPROCESSINGQUEUE dpq WHERE ");
		query.append(" dpq.groupId = ? ");
		query.append(" AND ");
		query.append(" dpq.processingPtatus = ? ");
		
		if(data.get(2) != null && !data.get(2).equals(""))
			query.append("  AND dpq.disbPartner IN ("+data.get(2)+")	");

		params.add(data.get(0)); // groupid
		paramTypes.add(0);
		params.add(data.get(1)); // processingStatus
		paramTypes.add(0);
		
		if(data.get(2) != null && !data.get(2).equals(""))
		{
			//params.add(data.get(2)); // recvAgency
			//paramTypes.add(0);
		}

		try {
			Logger.log(" getRecordsForConfirmation data :" + data , "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, data.get(0));

			Logger.log(" getRecordsForConfirmation query :" + query + "\n params :" + params + "\n result :" + result.size(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in getRecordsForConfirmation", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
		}

		return result;
	}
	
	@SuppressWarnings("rawtypes")
	private String getCorrespondentPurposeCode(String groupId, String rgtn) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		String ccPurposeCode = "";
		
		query.append(" select g.correspondentPurCode,	");
		query.append(" g.correspondentPurDescription, 	");
		query.append(" g.correspondentSubPurCode,	");
		query.append(" g.correspondentSubPurDescription	");
		query.append(" from GroupUserPurposeMap g,transactions t where g.groupId = ?	");
		query.append(" and g.purposeid=t.fircPurpose 	");
		query.append(" and g.countryCode = t.recvCountryCode 	");
		query.append(" and g.CurrencyCode = t.recvCurrencyCode	");
		query.append(" and g.bankId = t.PROCESSINGPARTNER	");
		query.append(" and g.isActive='Y' 	");
		query.append(" and t.rgtn = ?	");

		//query.append("select payout_agent_id, payout_agent_branch_id from PayoutAgentBranches where authority_identifier = ?  ");
		params.add(groupId); // groupId
		paramTypes.add(0);
		
		params.add(rgtn); // purposeid
		paramTypes.add(0);
		

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log(" getCorrespondentPurposeCode query :" + query + "\n params :" + params + "\n result :" + result.size(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);

			if(result != null && result.size() > 0)
			{		
				String [] temp	= (String [])result.get(0);
				ccPurposeCode = temp[0];
			}
			
		} catch (Throwable t) {
			Logger.log("Error in getCorrespondentPurposeCode", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
		}

		return ccPurposeCode;
	}

	@SuppressWarnings("rawtypes")
	private ArrayList getPayoutAgentDetails(String groupId, String ifsc) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append("select payout_agent_id, payout_agent_branch_id from PayoutAgentBranches where authority_identifier = ?  ");
		params.add(ifsc); // ifsc
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log(" getPayoutAgentDetails query :" + query + "\n params :" + params + "\n result :" + result.size(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in getPayoutAgentDetails", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
		}

		return result;
	}

	@SuppressWarnings("rawtypes")
	private ArrayList getPayoutAgentBranchDtlsFrmDisbBank(String groupId, String bankName, String branchName, String recvCountryCode) {

		Logger.log("In getPayoutAgentBranchDtlsFrmDisbBank() bankName :" + bankName+" branchName :"+branchName+" recvCountryCode :"+recvCountryCode, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append("select d.payoutAgentId, d.payoutAgentBranchId from DisbBankPayoutAgentBranchMap d where groupId = ? and countryCode = ? and UPPER(bankName) = ? and UPPER(bankBranchName) = ? ");
		
		params.add(groupId); // groupId
		paramTypes.add(0);
		
		params.add(recvCountryCode); // countryCode
		paramTypes.add(0);

		params.add(bankName.trim().toUpperCase()); // bankName
		paramTypes.add(0);

		params.add(branchName.trim().toUpperCase()); // bankBranchName
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log("getPayoutAgentBranchDtlsFrmDisbBank() query :" + query + "\n params :" + params + "\n result :" + result.size(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in getPayoutAgentBranchDtlsFrmDisbBank() ", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
		}

		return result;
	}

	@SuppressWarnings("rawtypes")
	private void startDisbursementProcessing(String groupId, ArrayList recordsForProcessing) {
		try {
			if (null != recordsForProcessing && !recordsForProcessing.isEmpty()) {
				for (int x = 0; x < recordsForProcessing.size(); x++) {
					String[] temp = (String[]) recordsForProcessing.get(x);

					String disbProcId = temp[0] == null ? "" : temp[0];
					String sendUserId = temp[1] == null ? "" : temp[1];
					String rgtn = temp[2] == null ? "" : temp[2];
					String disbPartner = temp[3] == null ? "" : temp[3];
					String processingStatus = temp[4] == null ? "" : temp[4];
					String disbRefNo = temp[5] == null ? "" : temp[5];
					String bankId = temp[6] == null ? "" : temp[6];
					String txnRefNo = temp[7] == null ? "" : temp[7];

					// if status is R then call confirmation API on this record
					if (processingStatus.equals("R")) {

						confirmTransaction(groupId, rgtn, processingStatus, disbProcId, disbRefNo,disbPartner);

					} else {
						List<String> data = new ArrayList<>(2);
						data.add(groupId);
						data.add(bankId);
						data.add(rgtn);
						data.add(disbProcId);
						data.add(txnRefNo);
						//ArrayList transactionToWIP = checkIfTransactionStatusCanBeChangedToWIP(data);

						//if (null != transactionToWIP && !transactionToWIP.isEmpty()) {
							// record found then we can update status to WIP i.e W
							// String[] temp = (String[]) result.get(0);
							int updateStatus = setTxnStatus(data.get(0), data.get(2), "W", data.get(3));
							if (updateStatus < 0) {
								Logger.log("updateStatusOfTransactionToWIP() - record not updated", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);
							}

							// call transaction validate API
							if (!validateTransaction(groupId, sendUserId, rgtn, processingStatus, disbProcId, txnRefNo)) {
								Logger.log("failed to validateTransaction", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);
								setTxnStatus(data.get(0), data.get(2), "P", data.get(3)); // reset the status to processing i.e P
							}
						//}
					}
				}
			}
		} catch (Exception e) {
			Logger.log("4003 Error in calling startDisbursementProcessing()  ", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", e, Logger.CRITICAL, groupId);
		}
	}

	@SuppressWarnings("rawtypes")
	private ArrayList checkIfTransactionStatusCanBeChangedToWIP(List<String> data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append("SELECT * FROM GroupBankDealDetails gbdd WHERE gbdd.dealType = 'Buy' AND gbdd.recordStatus = 'A' AND gbdd.ISACTIVE = 'Y' AND gbdd.amountUtilizationFlag IN ('P','W') ");
		query.append("AND gbdd.groupId = ? ");
		query.append("AND gbdd.bankId = ? ");
		query.append("AND gbdd.dealAmount >= (SELECT t.recvAmount FROM Transactions t WHERE t.rgtn= ?)");

		params.add(data.get(0)); // groupid
		paramTypes.add(0);
		params.add(data.get(1)); // bankId
		paramTypes.add(0);
		params.add(data.get(2)); // rgtn
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, data.get(0));

			Logger.log(" checkIfTransactionStatusCanBeChangedToWIP query :" + query + "\n params :" + params + "\n result :" + result.size(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in checkIfTransactionStatusCanBeChangedToWIP", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
		}

		return result;
	}

	private int setTxnStatus(String groupId, String rgtn, String processingStatus, String disbProcId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE DISBPARTNERPROCESSINGQUEUE 	");
			updQry.append("		SET processingPtatus = ?,		");
			updQry.append("		updatedDate=GETDATE(),			");
			updQry.append("		updatedBy='-7'					");
			updQry.append("		WHERE groupId=?					");
			updQry.append("		AND rgtn=?					");
			updQry.append("		AND disbProcId=?				");

			params.add(processingStatus);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			params.add(disbProcId);
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);
			} catch (Throwable t) {
				Logger.log("Error in setTxnStatusToWIP Inner : ", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in setTxnStatusToWIP : ", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}

		return updateResult;
	}

	private void confirmTransaction(String groupId, String rgtn, String processingStatus, String disbProcId, String disbRefNo,String disbPartner) {
		try {
			// call the API transaction confirmation by sending "disRefNo" as "transactiontokeno" in request.
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(groupId);
			userData.add("1234567890");
			userData.add(disbRefNo); // = transactionTokenNo

			Map<String, Object> resultData = controller.transactionConfirmation(userData);

			if (!resultData.isEmpty() && resultData.containsKey("responsecode") && resultData.get("responsecode") != null) {
				// If we get the responsecode as "000" or "001" in the response update the transaction status to "203-Amount Delivered".
				// Also update the processingStatus to "C" in DISBPARTNERPROCESSINGQUEUE table.
				String responsecode = ((String) resultData.get("responsecode"));
				if (!responsecode.isEmpty() && (responsecode.equals("0000") || responsecode.equals("0001"))) {
					// update transaction completed status
					List<String> data = new ArrayList<>();
					data.add(groupId);
					data.add("C"); // processingStatus
					data.add(rgtn);
					data.add(disbProcId);
					data.add("203"); // 4 = 203-Amount Delivered
					data.add((String) resultData.get("responsedata") + "-" + (String) resultData.get("tranasctionreferenceno")); // remarks
					data.add(disbPartner);
					int status = updateTransactionCompletedStatus(data);
					
					com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution commissionMgmtExecution = new com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution();
					
					if(status>0)
					{
						
						try{
							com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO commissionDetailsRequestDTO = new com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO();
							com.api.remitGuru.webapi.entity.CommissionDetailsResponseDTO remitAPIResponseDTO = new com.api.remitGuru.webapi.entity.CommissionDetailsResponseDTO();
							commissionDetailsRequestDTO.setRgtn(rgtn);
							commissionDetailsRequestDTO.setRemitType("RECV");
							commissionDetailsRequestDTO.setGroupId(groupId);
														
							String commissionCalResponse = commissionMgmtExecution.AllModesOfCommissionCalculation(commissionDetailsRequestDTO);
							
							Logger.log("commission recv:"+commissionCalResponse, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling recv:"+t, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
						}
						
						try{
							com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
							autoDisbFileTransmissionDaemon.receiveTransactionApi(groupId,rgtn);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling receiveTransactionApi:"+t, "DisbusementProcessingDaemon.jsp", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
						}
						
						ArrayList getTxnCommData = new ArrayList();
						try
						{
							getTxnCommData = new ArrayList();
							getTxnCommData = commissionMgmtExecution.getCommissionDtls(groupId,rgtn);
							Logger.log("getTxnCommData recv :  " + getTxnCommData.size(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);
							
							
							 if(getTxnCommData.size() > 0){
								 
									String calSendShareAmnt="",calSendShareAmntInShareCurncy="",sendSareCurrencyCode="",sendTreasuryRate="",calRecvShareAmnt="",recvTreasuryRate="",fxRateRecvAgent="",fxRateRecvAgentRecvAmount="",recvfeeTax="",recvAmountTaxInRecvCurrency="",recvAmountTaxInRecvInUSD="";
									for(int z=0;z<getTxnCommData.size();z++)
									{
										String [] temp8			= (String [])getTxnCommData.get(z);
										calSendShareAmnt						= (temp8[0]  == null) ? "0"  :temp8[0];
										calSendShareAmntInShareCurncy			= (temp8[1]  == null) ? "0"  :temp8[1];
										sendSareCurrencyCode					= (temp8[2]  == null) ? ""  :temp8[2];
										sendTreasuryRate						= (temp8[3]  == null) ? "0"  :temp8[3];
										calRecvShareAmnt						= (temp8[4]  == null) ? "0"  :temp8[4];
										recvTreasuryRate						= (temp8[5]  == null) ? "0"  :temp8[5];
										fxRateRecvAgent   						= (temp8[6]  == null) ? "0"  :temp8[6];
										fxRateRecvAgentRecvAmount   			= (temp8[7]  == null) ? "0"  :temp8[7];
										recvfeeTax   							= (temp8[8]  == null) ? "0"  :temp8[8];
										recvAmountTaxInRecvCurrency 			= (temp8[9]  == null) ? "0"  :temp8[9];
										recvAmountTaxInRecvInUSD  				= (temp8[10]  == null) ? "0"  :temp8[10];
									Logger.log("calRecvShareAmnt recv :  " + calRecvShareAmnt + "\nfxRateRecvAgent:"+fxRateRecvAgent+"\nfxRateRecvAgentRecvAmount:"+fxRateRecvAgentRecvAmount+"\nrecvfeeTax:"+recvfeeTax+"\nrecvAmountTaxInRecvCurrency:"+recvAmountTaxInRecvCurrency+"\nrecvAmountTaxInRecvInUSD:"+recvAmountTaxInRecvInUSD, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);
									}
									
								 int resultTax = commissionMgmtExecution.updateTxnTaxCommData(groupId,rgtn,"RECV",calRecvShareAmnt,calSendShareAmntInShareCurncy,"0","0","","",recvTreasuryRate,recvAmountTaxInRecvCurrency,recvAmountTaxInRecvInUSD);
								 
								 Logger.log(" recv getTxnCommData "+resultTax, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);
								 
							 }
						}
						catch(Throwable t)
						{
							Logger.log("Error in recv getTxnCommData ", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
						}
					}
					
					try
					{
						if("ALN".equals(groupId)) {
							if(status>0){
								int insResult = -1;
								insResult = insertTxnAccStatementDtls(groupId,rgtn,"Receive");	//groupId RGTN event
						
								Logger.log("\n 483 rgtn : "+rgtn+" :: insResult : "+insResult,"DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO,groupId);
							}
						}
						
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling insertTxnAccStatementDtls for rgtn : " + rgtn, "TransactionQueries.java", "TransactionQueryCheck", t, Logger.CRITICAL,groupId);
					}

					Logger.log("updateTransactionCompletedStatus = " + status + " | " + data, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);

				} else {

					Logger.log("confirmTransaction = " + resultData, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);

					List<String> data = new ArrayList<>();
					data.add(groupId);
					data.add(rgtn);
					data.add(disbProcId);
					data.add(""); // processingStatus
					data.add(responsecode + "-" + (String) resultData.get("responsedata")); // remakrs
					data.add("");

					int status = updateProcessingQueueStatus(data);
					Logger.log("updateProcessingQueueStatus = " + status + " | " + data, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);
				}
			} else {
				// no action here, this will remain as unprocessed transaction
				Logger.log("confirmTransaction = " + resultData, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in confirmTransaction", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, groupId);
		}
	}
	
	public int insertTxnAccStatementDtls(String groupId, String RGTN, String t_event)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		ArrayList insertTxnAccStatementDtlsLst            = new ArrayList();
		StringBuffer selQry		        = new StringBuffer();
		int insResult	= -1;
		try
		{
			selQry.append(" SELECT																					");	
			selQry.append(" 	t.rgtn ,																			");	//0
			selQry.append(" 	am.settlementCurrency ,																");	//1
			selQry.append(" 	t.groupTxnFee ,																		");	//2
			selQry.append(" 	t.custTxnFee ,																		"); //3
			selQry.append(" 	t.LIMITCONVERSIONRATE,																"); //4
			selQry.append(" 	am.settlementCurrency																"); //5
			selQry.append(" 	,t.sendAmount																		"); //6
			selQry.append(" 	,?																					"); //7
			selQry.append(" FROM																					");
			selQry.append(" 	 Transactions t																		");
			selQry.append(" 	 LEFT JOIN AGENCYMASTER am ON am.AGENCYID = t.agencyId								");
			selQry.append(" 	WHERE 																				");
			selQry.append(" 	t.sendGroupId = ?																	");
			selQry.append(" 	AND t.rgtn = ?																		");
			selQry.append(" 	order by t.bookingDate desc															");
			
			params.add(t_event);
			paramTypes.add(0);		
			params.add(groupId);
			paramTypes.add(0);
			params.add(RGTN);
			paramTypes.add(0);
			
			try
			{
				
				recordData = repository.getRepositoryItems(selQry, params, paramTypes, groupId);	
				Logger.log("\n\n 12639 getTxnDetailsLst : "+selQry.toString() + "\n params : " + params + "\n recordData : " + recordData.size(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);			
			}catch(Throwable t) {
				Logger.log("Error in getTxnDetailsLst", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL,groupId);
				recordData = null;
			}
			
			if (recordData != null && recordData.size() > 0)
			{
				for(int x = 0; x < recordData.size(); x++)
				{
						String t_sendAmount = "", t_rgtn = "", agnSettlementCurr = "", t_groupTxnFee = "", t_custTxnFee = "", t_LIMITCONVERSIONRATE = "";
						Double D_sendAmount = 0.0, D_agnSettlementCurr = 0.0, D_groupTxnFee = 0.0, D_custTxnFee = 0.0, D_LIMITCONVERSIONRATE = 0.0;
						String t_Event = "";
						
					try 
					{	
						String [] temp	= (String [])recordData.get(x);
						
						t_rgtn 				= temp[0] == null ? "" : temp[0];
						agnSettlementCurr 	= temp[1] == null ? "" : temp[1];
						t_groupTxnFee 		= temp[2] == null ? "" : temp[2];
						t_custTxnFee 		= temp[3] == null ? "" : temp[3];
						t_LIMITCONVERSIONRATE 	= temp[4] == null ? "" : temp[4];
						t_sendAmount 		= temp[6] == null ? "" : temp[6];
						t_Event 			= temp[7] == null ? "" : temp[7];
						
						if(!"".equals(t_groupTxnFee))
							D_groupTxnFee = Double.parseDouble(t_groupTxnFee);

						if(!"".equals(t_custTxnFee))
						D_custTxnFee = Double.parseDouble(t_custTxnFee);
					
						if(!"".equals(t_LIMITCONVERSIONRATE))
						D_LIMITCONVERSIONRATE = Double.parseDouble(t_LIMITCONVERSIONRATE);
					
						if(!"".equals(t_sendAmount))
						D_sendAmount = Double.parseDouble(t_sendAmount);
											
						try 
						{	
							D_groupTxnFee = ((D_groupTxnFee * D_LIMITCONVERSIONRATE));
							D_custTxnFee = ((D_custTxnFee * D_LIMITCONVERSIONRATE));
						}
						catch (Throwable t) 
						{
							Logger.log("\n\n 12685 Error in singleTxnRbt cal inner", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
						}
						
								
						insertTxnAccStatementDtlsLst = new ArrayList();
						insertTxnAccStatementDtlsLst.add("SYSTEM");  					//0 SYSTEM         				
						insertTxnAccStatementDtlsLst.add(""+groupId);					//1 groupId       
						insertTxnAccStatementDtlsLst.add(""+t_rgtn);					//2 RGTN       
						insertTxnAccStatementDtlsLst.add(""+D_groupTxnFee);				//3        
						insertTxnAccStatementDtlsLst.add(""+D_custTxnFee);				//4        
						insertTxnAccStatementDtlsLst.add(""+agnSettlementCurr);			//5        
						insertTxnAccStatementDtlsLst.add(""+D_sendAmount);				//6     
						insertTxnAccStatementDtlsLst.add(""+t_Event);					//7     Event
						
						insResult = insertGroupTxnAccStatementDtls(insertTxnAccStatementDtlsLst, groupId); 
						
					}
					catch (Throwable t) 
					{
						Logger.log("\n\n 12704 Error in iteration.", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
					}
								
				}

			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in method.", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			selQry      = null;
			params      = null;
			paramTypes  = null;
		}

		return insResult;
	}

		
	public int insertGroupTxnAccStatementDtls(ArrayList grpCtryCurrencyInfo, String strGroupId)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insUpdQry		                 = new StringBuffer();
		int insertResult		                     = -1;		

		try
		{
					insUpdQry	= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

						insUpdQry.append(" INSERT INTO  txnAccountStatementDtls 	(						");			//0 SYSTEM         				
						insUpdQry.append("   	groupId       		,										");	//1		//1 strGroupId       
						insUpdQry.append("   	RGTN  				,										");	//2     //2 RGTN       
						insUpdQry.append("   	groupTxnFee_USD 	,										");	//3     //        
						insUpdQry.append("   	custTxnFee_USD 		,										");	//4     //         
						insUpdQry.append("   	Settlement_Currency ,										");	//5     //         
						insUpdQry.append("   	SendAmount_USD 		,										");	//6     //         
						insUpdQry.append("   	Event 				,										");	//7     //         
						insUpdQry.append("   	createdBy       			,								");	//8
						insUpdQry.append("   	createdDate       			,								");	//9
						insUpdQry.append("   	updatedBy        			,								");	//10
						insUpdQry.append("   	updatedDate ) VALUES(      									");	//11
						
						insUpdQry.append("   	?, 															");	//1
						insUpdQry.append("   	?, 															");	//2
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	GETDATE(),													");	
						insUpdQry.append("   	?,															");	//10
						insUpdQry.append("   	GETDATE() )													");	//11	
				
						params.add((String)grpCtryCurrencyInfo.get(1));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(2));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(3));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(4));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(5));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(6));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(7));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(0));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(0));
						paramTypes.add(0);	
					
					try 
					{
						insertResult = repository.executeQuery(insUpdQry, params, paramTypes, strGroupId);
						Logger.log("\n\n 1287 insertGroupTxnAccStatementDtls QRY :"+ insUpdQry +  "  \n  params : "  + params +"\n insertResult "+insertResult, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO);
					
					}
					catch (Throwable t) 
					{
						Logger.log("Error in insertGroupTxnAccStatementDtls inner", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
					}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGroupTxnAccStatementDtls outer", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			insUpdQry	   = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	}

	private int updateTransactionCompletedStatus(List<String> updData) {

		ArrayList<String> quries = new ArrayList<>();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		ArrayList result 				= new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime((String) updData.get(0));	
		String recvCountryCode="";
		Date date1 = new Date();         
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");        
        String formattedDateTz = sdf.format(date1);  

		
		StringBuffer selQry		= new StringBuffer();

		selQry.append("select  recvCountryCode from Transactions where rgtn=? 		");
		
		params.add(updData.get(2));
		paramTypes.add(0); 
		try
		{
			result = repository.getRepositoryItems(selQry, params, paramTypes, updData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionCompletedStatus select ","WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,updData.get(0));
		}
		finally
		{
			selQry = null;
			params = null;
			paramTypes = null;
		}
		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);
			
			recvCountryCode = temp[0] == null ? "" : temp[0];
		}
		String PayDate_tz =  RGUtil.getTzFormatedDatetime(recvCountryCode, formattedDateTz, updData.get(0)) ;	

		try {
			// update the processingStatus to "C" in DISBPARTNERPROCESSINGQUEUE table.
			updQry.append(" UPDATE	DISBPARTNERPROCESSINGQUEUE  SET					");
			updQry.append("			processingPtatus 	= ? ,						");// 1
			updQry.append("			updatedBy			= '-7'		 ,				");
			updQry.append("			updatedDate			=" + currentdatetime + " 	");
			updQry.append(" WHERE	groupId				= ? 						");// 0
			updQry.append(" AND		rgtn				= ? 	    				");// 2
			updQry.append(" AND		disbProcId			= ? 	    				");// 3
			if ("203".equals(updData.get(4))) {
				updQry.append(" AND processingPtatus = 'R' 	    						");// IFAST Multiple Status Call ISsue Yash/Rob
				}

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(updData.get(1));
			paramTypes.add(0);// processingStatus

			params.add(updData.get(0)); // groupId
			paramTypes.add(0);
			params.add(updData.get(2)); // rgtn
			paramTypes.add(0);

			params.add(updData.get(3)); // disbProcId
			paramTypes.add(0);

			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			// update the transaction status to 203-Amount Delivered

			updQry = new StringBuffer();
			updQry.append(" UPDATE	transactionstatusdetails  SET			");
			updQry.append("			statusCode 		= ? ,					");// 4
			updQry.append("			statusRemarks	= ? ,					");// 5
			updQry.append("			updatedBy		= '-7',					");
			updQry.append("			updatedUlId		= ?,					");
			updQry.append("			subStatusCode = '',						");
			updQry.append("			updatedDate	= " + currentdatetime + ",	");
			updQry.append("			payoutprocessingpartner	= ?	,			");
			updQry.append("			payDate = getdate(),					");
			updQry.append("			PayDate_tz = ?						 	");
			updQry.append(" WHERE											");
			updQry.append(" 		rgtn	= ?								");  
			if ("203".equals(updData.get(4))) {
				updQry.append("  AND statusCode <> '203' 	    			");// IFAST Multiple Status Call ISsue Yash/Rob
				}

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(updData.get(4));
			paramTypes.add(0);// statusCode
			params.add(updData.get(5)); // statusRemarks
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add(updData.get(6)); // payoutprocessingpartner
			paramTypes.add(0);
			params.add(PayDate_tz); // PayDate_tz
			paramTypes.add(0);
			params.add(updData.get(2)); // rgtn
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			quries.add(updQry.toString());

			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, updData.get(0));

		} catch (Throwable t) {
			Logger.log("Error in updateTransactionCompletedStatus", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, updData.get(0));
			updateResult = -1;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private boolean validateTransaction(String groupId, String userId, String rgtn, String processingStatus, String disbProcId, String txnRefNo) {
		boolean transactionValidStatus = false;
		boolean isIbanRecv = false;
		try {
			// call the transaction validation API

			TransactionRefNoRequestDTO dto = new TransactionRefNoRequestDTO();
			dto.setGroupId(groupId);
			dto.setUserId(userId);
			dto.setRequestId("123456");
			dto.setRequestId("123456");
			dto.setTxnRefNo(txnRefNo);
			//dto.setRgtn(rgtn);
			dto.setNeedAD("Y");
			
			if(groupId.equals("ALN"))
				Logger.log("For rgtn : " + rgtn+" :: txBefore calling the API getTransactionDtl"+" :: dto -"+dto, "API_Transactions.java", "DisbusementProcessingDaemon", null, Logger.INFO,groupId);

			// get transaction details
			TransactionDataResponseDTO transactionDtl = new Transactions().getTransactionDtl(dto);
			
			if(groupId.equals("ALN"))
				Logger.log("For rgtn : " + rgtn+" :: transactionDtl.getRgtn() :"+transactionDtl.getRgtn()+" :: txnDtlData :"+transactionDtl.getRecvIFSCCode(), "API_Transactions.java", "DisbusementProcessingDaemon", null, Logger.INFO,groupId);
		
			
			//Logger.log("transactionDtl : "+transactionDtl+" For dto :"+dto, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);

			 
			if (transactionDtl != null && transactionDtl.getRgtn() != null && !transactionDtl.getRgtn().isEmpty()) {
				AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

				String payoutAgentId = "";
				String payoutAgentBranchId = "";
				String ccPurposeCode = "";

				
				ArrayList payoutAgentDetails = getPayoutAgentDetails(groupId, transactionDtl.getRecvIFSCCode());

				Logger.log("Data payoutAgentDetails - payoutAgentDetails :"+payoutAgentDetails+":: isempty :"+payoutAgentDetails.isEmpty()+" :: RGTN - "+transactionDtl.getRgtn(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

				if (payoutAgentDetails.isEmpty()) {

					payoutAgentDetails = null;

					Logger.log("before caling getPayoutAgentBranchDtlsFrmDisbBank() for rgtn - "+transactionDtl.getRgtn()+ " ::  recvbankname :"+transactionDtl.getRecvBankName()+" - recvbankbranch :"+transactionDtl.getRecvBankBranchName()+" ifsc-micr code :"+transactionDtl.getRecvIFSCCode(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

					payoutAgentDetails = getPayoutAgentBranchDtlsFrmDisbBank(groupId, transactionDtl.getRecvBankName(), transactionDtl.getRecvBankBranchName(), transactionDtl.getRecvCountryCode());

					if (payoutAgentDetails.isEmpty()) {
						Logger.log("getPayoutAgentBranchDtlsFrmDisbBank not found for rgtn - "+transactionDtl.getRgtn(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);
						return transactionValidStatus;
					}
					else
						isIbanRecv = true;
				}

				Logger.log("getPayoutAgentDetails for rgtn - "+transactionDtl.getRgtn()+" :: payoutAgentDetails :"+payoutAgentDetails, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

				try
				{
					String[] payoutAgentDetail = (String[]) payoutAgentDetails.get(0);
					payoutAgentId = payoutAgentDetail[0];
					payoutAgentBranchId = payoutAgentDetail[1];					
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getting payoutAgentDetails() rgtn - "+transactionDtl.getRgtn(), "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, groupId);
				}

				if (payoutAgentId == null || payoutAgentBranchId == null || payoutAgentId.isEmpty() || payoutAgentBranchId.isEmpty()) {
					Logger.log("payoutAgentId & payoutAgentBranchId not found - " + payoutAgentId + "|" + payoutAgentBranchId, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);
					return transactionValidStatus;
				}

				Logger.log("RGTN :"+transactionDtl.getRgtn()+" :payoutAgentId - " + payoutAgentId + "| payoutAgentBranchId -" + payoutAgentBranchId, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

				ArrayList senderData = new RGUserController().getSenderDetails(groupId, "", userId);
				if (senderData == null || senderData.isEmpty()) {
					Logger.log("getSenderDetails not found", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);
					return transactionValidStatus;
				}

				Logger.log("RGTN :"+transactionDtl.getRgtn()+" :After getting senderdata", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);


				ArrayList<String> recvData = new ArrayList();
				recvData.add(groupId);
				recvData.add(userId);
				recvData.add("");
				recvData.add(transactionDtl.getReceiverNickName());
				ArrayList recvDtl = new ReceiverController().getReceiverDetails(recvData);
				if (recvDtl == null || recvDtl.isEmpty()) {
					Logger.log("getReceiverDetails not found", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);
					return transactionValidStatus;
				}

				Logger.log("RGTN :"+transactionDtl.getRgtn()+" :After getting getReceiverDetails : recvDtl - "+recvDtl, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

				SimpleDateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd");
				SimpleDateFormat outputDateFormat = new SimpleDateFormat("dd/MMM/yyyy"); // 10/AUG/1992

				String[] senderDetils = (String[]) senderData.get(0);
				String SenEnglishName = senderDetils[0] + " " + senderDetils[2];
				String SenGender = senderDetils[3];
				String senderDOB = senderDetils[4];
				String SenDateOfBirth = (senderDOB != null && !senderDOB.isEmpty()) ? outputDateFormat.format(inputDateFormat.parse(senderDOB)) : "";
				String SenEmailId = senderDetils[5];
				String SenMobilePhone = senderDetils[7];
				String SenEngAddress = senderDetils[8] + " " + senderDetils[20];
				String SenEngCity = senderDetils[9];
				String SenEmployerName = senderDetils[36];
				String SenNationality = senderDetils[111];
				String SenOccupation = senderDetils[87];

				Logger.log("RGTN :"+transactionDtl.getRgtn()+" :After getting senderdetails", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

				String[] receiverDetils = (String[]) recvDtl.get(0);
				String BenGender = (receiverDetils[9] != null && !receiverDetils[9].isEmpty()) ? receiverDetils[9] : "";
				String receiverDob = (receiverDetils[10] != null && !receiverDetils[10].isEmpty()) ? receiverDetils[10] : "";
				String BenDob = (receiverDob != null && !receiverDob.isEmpty()) ? outputDateFormat.format(inputDateFormat.parse(receiverDob)) : "";
				String BenEmail = receiverDetils[16];
				String BenRelation = receiverDetils[34];

				Logger.log("RGTN :"+transactionDtl.getRgtn()+" :After getting benedetails", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

				ArrayList<String> userData = new ArrayList<>();
				userData.add(transactionDtl.getGroupId()); // 0
				userData.add(userId); // 1
				userData.add(SenEnglishName);// SenEnglishName -M
				userData.add("");// SenArabicName
				userData.add("");// SenCountryOfBirth
				userData.add(SenDateOfBirth);// SenDateOfBirth // 5
				userData.add("");// SenIdDateOfExpiry
				userData.add("");// SenIdDateOfIssue
				userData.add(SenEmailId);// SenEmailId -M
				userData.add(SenEmployerName.trim());// SenEmployerName
				userData.add(SenEngAddress.trim());// SenEngAddress // 10 -M
				userData.add(SenEngCity == null ? "" : SenEngCity.trim());// SenEngCity
				userData.add("");// SenEngPoBox
				userData.add(SenGender.trim());// SenGender
				userData.add("");// SenIddCode
				userData.add("");// SenIdNo // 15
				userData.add("");// SenIdType
				userData.add(SenMobilePhone.replace("-", ""));// SenMobilePhone-M
				userData.add(SenNationality != null && !SenNationality.isEmpty() ? SenNationality : "");// SenNationality-M
				userData.add(SenOccupation);// SenOccupation
				userData.add("");// SenPlaceOfIssue // 20

				if(isIbanRecv)
				{
					userData.add(transactionDtl.getRecvIFSCCode()==null?"":transactionDtl.getRecvIFSCCode());//beneiban
				}
				else
				{
					userData.add(transactionDtl.getRecvAccNumber());// BenAccountNo-M
				}
				userData.add(transactionDtl.getRecvAddress());// BenAddress-M
				userData.add("");// BenArabicName
				userData.add(transactionDtl.getRecvCity());// BenCity
				userData.add(transactionDtl.getRecvMobileNo() != null && !transactionDtl.getRecvMobileNo().isEmpty() ? transactionDtl.getRecvMobileNo().split("-")[1] : "");// BenContactNo // 25
				userData.add(BenDob);// BenDob
				userData.add(BenEmail);// BenEmail
				userData.add(transactionDtl.getReceiverFirstName() + " " + transactionDtl.getReceiverLastName());// BenEnglishName-M
				userData.add(BenGender.trim());// BenGender
				userData.add("");// BenIdno // 30
				userData.add("");// BenIdType
				userData.add("");// BenNationality
				userData.add(BenRelation.trim());// BenRelation-M
				userData.add("");// Bentype
				userData.add("SA");// AccType // 35-M
				userData.add(transactionDtl.getRecvModeCode());// DeliveryMode-M
				userData.add(payoutAgentId);// PayoutAgentId-M
				userData.add(payoutAgentBranchId);// PayoutAgentBranchId-M
				userData.add(transactionDtl.getExRate());// Rate-M
				userData.add(transactionDtl.getSendAmount());// SourceAmount // 40-M
				userData.add(transactionDtl.getRecvAmount());// DestinationAmount // 41-M
				userData.add(transactionDtl.getTransferAmount());// TotalPayinAmount // 42-M

				Logger.log("RGTN :"+transactionDtl.getRgtn()+" :userData : "+userData, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);
				
				ccPurposeCode = getCorrespondentPurposeCode(transactionDtl.getGroupId(),transactionDtl.getRgtn());
				
				userData.add(ccPurposeCode);// TransactionPurpose-M // transactionDtl.getPurpose()
				userData.add(transactionDtl.getSourceOfFundId());// FundSource-M
				userData.add("");// TrxownerType // 45

				Logger.log("1049 rgtn : "+transactionDtl.getRgtn()+" :: userData :"+userData, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

				Map<String, Object> resultData = null;
				try
				{
					resultData = controller.transactionValidation(userData);
				}
				catch (Exception e)
				{
					Logger.log("1058 rgtn : "+transactionDtl.getRgtn()+" Error while calling transactionValidation :"+e, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);
				}

				if (resultData != null && !resultData.isEmpty() && resultData.containsKey("responsecode") && resultData.get("responsecode") != null) {
					// if responsecode is 0000/1 then save transactiontokenno in column disbRefNo and processingStatus to R i.e. Response Received.
					// If we receive responsecode other than 0000 or 0001 then mark the processingStatus to F and update the remakrs column with "responsecode-responsedata".
					String responsecode = ((String) resultData.get("responsecode"));
					String responsedata = ((String) resultData.get("responsedata"));
					// String tokenexpiry = ((String) resultData.get("tokenexpiry"));
					String transactionTokenNo = ((String) resultData.get("transactiontokenno")); // disbRefNo

					String processingStatusBasedOnApiResponse = "";
					if (!responsecode.isEmpty() && (responsecode.equals("0000") || responsecode.equals("0001"))) {
						processingStatusBasedOnApiResponse = "R";
					} else {
						processingStatusBasedOnApiResponse = "F";
					}

					// update transaction completed status
					List<String> data = new ArrayList<>();
					data.add(groupId);
					data.add(rgtn);
					data.add(disbProcId);
					data.add(processingStatusBasedOnApiResponse); // processingStatus
					data.add(responsecode + "-" + responsedata); // remakrs
					data.add(transactionTokenNo);

					int status = updateProcessingQueueStatus(data);
					
					if(processingStatusBasedOnApiResponse.equals("F"))
					{
						List<String> data1 = new ArrayList<>();
						
						data1.add(groupId);
						data1.add(rgtn); //rgtn
						data1.add("20203"); // substatuscode
						data1.add("API Failure Reason - "+responsecode + "-" + responsedata); // remakrs						
						
						int updateTxnStatus =  updateTransactionSubStatus(data1);
						
						Logger.log("aFTER updateTransactionSubStatus updateTxnStatus :  " + updateTxnStatus + " FOR  " + data1, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

					}

					Logger.log("updateProcessingQueueStatus = " + status + " | " + data, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, groupId);

					transactionValidStatus = true; // process complete

				} else {
					Logger.log("updateProcessingQueueStatus no response from API = " + resultData + " | Data = " + userData, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);
				}
			} else {
				Logger.log("validateTransaction - transaction details not availabe = " + transactionDtl, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, groupId);

			}
		} catch (Throwable t) {
			Logger.log("Error in validateTransaction", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, groupId);
		}
		return transactionValidStatus;
	}

	private int updateProcessingQueueStatus(List<String> updData) {

		ArrayList<String> quries = new ArrayList<>();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) updData.get(0));

		if (updData.get(3).isEmpty() && updData.get(4).isEmpty() && updData.get(5).isEmpty()) {
			Logger.log("updateProcessingQueueStatus - data is empty " + updData, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.CRITICAL, updData.get(0));
			return updateResult;
		}

		try {
			updQry.append(" UPDATE	DISBPARTNERPROCESSINGQUEUE  SET					");

			if (!updData.get(3).isEmpty()) {
				updQry.append("			processingPtatus 	= ? ,					");// 3
			}

			if (!updData.get(4).isEmpty()) {
				updQry.append("			remarks			 	= ? ,					");// 4
			}

			if (!updData.get(5).isEmpty()) {
				updQry.append("			disbRefNo		 	= ? ,					");// 5
			}

			updQry.append("			updatedBy			= '-7'	 ,					");
			updQry.append("			updatedDate			=" + currentdatetime + " 	");
			updQry.append(" WHERE	groupId				= ? 						");// 0
			updQry.append(" AND		rgtn				= ? 	    				");// 1
			updQry.append(" AND		disbProcId			= ? 	    				");// 2

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			if (!updData.get(3).isEmpty()) {
				params.add(updData.get(3));
				paramTypes.add(0);// processingStatus
			}

			if (!updData.get(4).isEmpty()) {
				params.add(updData.get(4));
				paramTypes.add(0);// remakrs
			}

			if (!updData.get(5).isEmpty()) {
				params.add(updData.get(5));
				paramTypes.add(0);// disbRefNo
			}

			params.add(updData.get(0)); // groupId
			paramTypes.add(0);
			params.add(updData.get(1)); // rgtn
			paramTypes.add(0);
			params.add(updData.get(2)); // disbProcId
			paramTypes.add(0);

			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, updData.get(0));

		} catch (Throwable t) {
			Logger.log("Error in updateProcessingQueueStatus", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, updData.get(0));
			updateResult = -1;
		}

		return updateResult;
	}
	
	private int updateTransactionSubStatus(List<String> updData) {

		ArrayList<String> quries = new ArrayList<>();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) updData.get(0));
		

		try {
			updQry.append("UPDATE TransactionStatusDetails SET subStatusCode=?, statusRemarks=?, updatedBy='-7', updatedDate=GETDATE() WHERE rgtn=? 	");// 2

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			if (!updData.get(2).isEmpty()) {
				params.add(updData.get(2));
				paramTypes.add(0);// subStatusCode
			}

			if (!updData.get(3).isEmpty()) {
				params.add(updData.get(3));
				paramTypes.add(0);// remakrs
			}

			if (!updData.get(1).isEmpty()) {
				params.add(updData.get(1));
				paramTypes.add(0);// rgtn
			}


			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			Logger.log("in updateTransactionSubStatus quries :"+quries + " :: paramsList :"+paramsList, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, updData.get(0));

			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, updData.get(0));

		} catch (Throwable t) {
			Logger.log("Error in updateTransactionSubStatus", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, updData.get(0));
			updateResult = -1;
		}

		return updateResult;
	}

}
