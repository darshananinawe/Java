package com.api.remitGuru.component.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.webapi.service.Transactions;



public class AlfaNowPartnerDisbProcessingDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void startPartnerDisbursementProcessing(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "DISBURSEMENT_PARTNER_PROCESSING_DEAMON");
		} catch (Exception e) {
			Logger.log("DISBURSEMENT_PARTNER_PROCESSING_DEAMON () >> Exception in checking Daemon Status groupId : " + groupId, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult == null || daemonResult.isEmpty()) {
			Logger.log("DISBURSEMENT_PARTNER_PROCESSING_DEAMON Daemon Not Found :" + daemonResult, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
			return;
		}

		for (int i = 0; i < daemonResult.size(); i++) {
			String temp[] = (String[]) daemonResult.get(i);
			daemonStatus = temp[1];
			daemonIsActive = temp[2];
		}

		if (!daemonStatus.equals("1") && !daemonIsActive.equals("Y")) {
			Logger.log("DISBURSEMENT_PARTNER_PROCESSING_DEAMON Daemon Status :" + daemonStatus + ": Payment Daemon Active :" + daemonIsActive, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
			return;
		}

		Logger.log("DISBURSEMENT_PARTNER_PROCESSING_DEAMON >> Processing Started", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
		DisbursementPartnerProcessingDaemon dsbPDaem = new DisbursementPartnerProcessingDaemon();
		try {
			
			// get records for processing
			List<String> data = new ArrayList<>(2);
			data.add(groupId);
			data.add("P");
			
			//ArrayList recordsForProcessing = getRecordsForProcessing(data);
			
			ArrayList recordsForProcessing = getDisbRecordsForProcessing(data, "");
			Logger.log("recordsForProcessing Data : "+recordsForProcessing.size(), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

			//dpq.disbProcId, dpq.sendUserId, dpq.rgtn, dpq.disbPartner, dpq.processingPtatus, dpq.disbRefNo, gbdpsc.bankId, t.txnRefNo
			if(recordsForProcessing != null  && recordsForProcessing.size() > 0)
			{
				String disbProcId = "", disbPartner = "", rgtn = "";

				for(int i = 0;i<recordsForProcessing.size(); i++)
				{
					disbProcId = "";
					disbPartner = "";
					rgtn = "";

					String[] temp11 = (String[])recordsForProcessing.get(i);

					disbProcId = temp11[0];
					rgtn = temp11[2];
					disbPartner = temp11[3]; //"839";
					Logger.log("85 Data : "+disbProcId+"\n rgtn"+rgtn+"\n disbPartner "+disbPartner, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

					try
					{
						dsbPDaem.callDisbursementPartnerIntegration(groupId, rgtn, disbPartner, disbProcId);
						//out.println("Processed for the txn : "+rgtn);
					}
					catch(Exception e)
					{
						Logger.log("Error in callDisbursementPartnerIntegration", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", e, Logger.CRITICAL);
					}
				}	
			}

		} catch (Throwable t) {
			Logger.log("4003 Error in calling rateFetchIntegration()  ", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, groupId);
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
			Logger.log("Error in checkDaemonStatus", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

	@SuppressWarnings("rawtypes")
	public ArrayList getDisbRecordsForProcessing(List<String> data, String rgtn) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		
		String postingDisbPart = EnvProperties.getValue("ALN_DISBURSEMENT_POSTING_PARTNER", data.get(0));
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
		query.append("  AND t1.statusCode = '202'														");
		query.append("  AND t.rgtn NOT IN (select rgtn from RefundTransactionDetails)						");
		query.append("  AND (CAST(statuscode as varchar))+'-'+(CAST(subStatusCode as varchar)) 	");
		query.append("  not in('202-3089','202-50101','202-50102','202-50103','202-20204'		");
		query.append("   ,'202-20203','202-20207'	)														");
		query.append("  AND dpq.groupid = t.sendgroupId									");
		query.append("  AND dpq.disbPartner = gbdpsc.bankcode								");

		if(!"".equals(rgtn))
			query.append("  AND t.rgtn = ?										");
		
		if(recvAgentList != null && !recvAgentList.equals(""))
			query.append("  AND dpq.disbPartner NOT IN ("+recvAgentList+")								");
		
		query.append("  AND (gbdpsc.transmissionType ='IMMEDIATE_PROCESSING' or ( gbdpsc.transmissionType ='SCHEDULED' and   CAST(GETDATE() as time) BETWEEN CAST(txnStartTime as time) AND CAST(txnEndTime as time)))	");
		query.append(" AND gbdpsc.ISACTIVE='Y'	");

		params.add((String)data.get(0)); // groupid
		paramTypes.add(0);
		params.add((String)data.get(1)); // processingStatus
		paramTypes.add(0);

		if(!"".equals(rgtn))
		{
			params.add(rgtn); // rgtn
			paramTypes.add(0);
		}
		
		try {
			result = repository.getRepositoryItems(query, params, paramTypes, (String) data.get(0));

			Logger.log(" getRecordsForProcessing query :" + query + "\n params :" + params + "\n result :" + result.size(), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, (String)data.get(0));

		} catch (Throwable t) {
			Logger.log("Error in getRecordsForProcessing", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, (String)data.get(0));
		}

		return result;
	}
	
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

			Logger.log(" getRecordsForProcessing query :" + query + "\n params :" + params + "\n result :" + result.size(), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in getRecordsForProcessing", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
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
			query.append("  AND dpq.disbPartner NOT IN ("+data.get(2)+")	");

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
			Logger.log(" getRecordsForConfirmation data :" + data , "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, data.get(0));

			Logger.log(" getRecordsForConfirmation query :" + query + "\n params :" + params + "\n result :" + result.size(), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in getRecordsForConfirmation", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
		}

		return result;
	}

	public int setTxnStatus(String groupId, String rgtn, String processingStatus, String disbProcId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE DISBPARTNERPROCESSINGQUEUE 	");
			updQry.append("		SET processingPtatus = ?,		");
			updQry.append("		updatedDate=GETDATE(),			");
			updQry.append("		updatedBy='-7'					");

			if("W".equals(processingStatus))
			{
				updQry.append("		,requestSendDate = GETDATE()			");
			}
			updQry.append("		WHERE groupId=?					");
			updQry.append("		AND rgtn=?					");
			updQry.append("		AND disbProcId=?				");
			
			if("W".equals(processingStatus))
			{
				updQry.append("		AND processingPtatus = 'P'					");
			}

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
				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
			} catch (Throwable t) {
				Logger.log("Error in setTxnStatusToWIP Inner : ", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in setTxnStatusToWIP : ", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}

		return updateResult;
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
				Logger.log("\n\n 12639 getTxnDetailsLst : "+selQry.toString() + "\n params : " + params + "\n recordData : " + recordData.size(), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);			
			}catch(Throwable t) {
				Logger.log("Error in getTxnDetailsLst", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL,groupId);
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
							Logger.log("\n\n 12685 Error in singleTxnRbt cal inner", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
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
						Logger.log("\n\n 12704 Error in iteration.", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
					}
								
				}

			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in method.", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL,groupId);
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
						Logger.log("\n\n 1287 insertGroupTxnAccStatementDtls QRY :"+ insUpdQry +  "  \n  params : "  + params +"\n insertResult "+insertResult, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);
					
					}
					catch (Throwable t) 
					{
						Logger.log("Error in insertGroupTxnAccStatementDtls inner", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
					}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGroupTxnAccStatementDtls outer", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			insUpdQry	   = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	}

	public int updateTransactionCompletedStatus(List<String> updData) {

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
			if("ALN".equals(updData.get(0)))
			{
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
			}

			// update the transaction status to 203-Amount Delivered

			updQry = new StringBuffer();
			updQry.append(" UPDATE	transactionstatusdetails  SET			");
			updQry.append("			statusCode 		= ? ,					");// 4
			updQry.append("			statusRemarks	= ? ,					");// 5
			updQry.append("			updatedBy		= '-7',					");
			updQry.append("			updatedUlId		= ?,					");
			updQry.append("			subStatusCode = '',						");
			updQry.append("			updatedDate	= " + currentdatetime + "	");

			if ("203".equals(updData.get(4))) {
			    updQry.append(" , payoutprocessingpartner = ?, ");
			    updQry.append("   payDate = GETDATE(), ");
			    updQry.append("   PayDate_tz = ? ");
			}

			updQry.append(" WHERE rgtn = ? ");  
			
			if ("203".equals(updData.get(4))) {
				updQry.append(" AND statusCode <> '203' "); // run if current statusCode is NOT 203 || IFAST ISsue Multiple Status Call Yash/Rob		
			}
			else if ("204".equals(updData.get(4)))
			{
				updQry.append(" AND statusCode = '202' ");
			}

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(updData.get(4));
			paramTypes.add(0);// statusCode
			params.add(updData.get(5)); // statusRemarks
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);

			if("203".equals(updData.get(4)))
			{
				params.add(updData.get(6)); // payoutprocessingpartner
				paramTypes.add(0);
				params.add(PayDate_tz); // PayDate_tz
				paramTypes.add(0);
			}
			params.add(updData.get(2)); // rgtn
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			quries.add(updQry.toString());

			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, updData.get(0));

		} catch (Throwable t) {
			Logger.log("Error in updateTransactionCompletedStatus", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, updData.get(0));
			updateResult = -1;
		}

		return updateResult;
	}

	public int updateProcessingQueueStatus(List<String> updData) {

		ArrayList<String> quries = new ArrayList<>();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) updData.get(0));

		if (updData.get(3).isEmpty() && updData.get(4).isEmpty() && updData.get(5).isEmpty()) {
			Logger.log("updateProcessingQueueStatus - data is empty " + updData, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.CRITICAL, updData.get(0));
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
			
			if (!updData.get(6).isEmpty()) {
				updQry.append("			partReqRefNo		 	= ? ,				");// 6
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
			
			if (!updData.get(6).isEmpty()) {
				params.add(updData.get(6));
				paramTypes.add(0);// partReqRefNo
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
			Logger.log("Error in updateProcessingQueueStatus", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, updData.get(0));
			updateResult = -1;
		}

		return updateResult;
	}	
	
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void startDisbursementStatusEnquiry(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "DISBURSEMENT_PARTNER_STATUS_ENQUIRY_DEAMON");
		} catch (Exception e) {
			Logger.log("\n 791 DISBURSEMENT_PARTNER_STATUS_ENQUIRY_DEAMON () >> Exception in checking Daemon Status groupId : " + groupId, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult == null || daemonResult.isEmpty()) {
			Logger.log("\n 795 DISBURSEMENT_PARTNER_STATUS_ENQUIRY_DEAMON Daemon Not Found :" + daemonResult, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
			return;
		}

		for (int i = 0; i < daemonResult.size(); i++) {
			String temp[] = (String[]) daemonResult.get(i);
			daemonStatus = temp[1];
			daemonIsActive = temp[2];
		}

		if (!daemonStatus.equals("1") && !daemonIsActive.equals("Y")) {
			Logger.log("\n 806 DISBURSEMENT_PARTNER_STATUS_ENQUIRY_DEAMON Daemon Status :" + daemonStatus + ": Payment Daemon Active :" + daemonIsActive, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
			return;
		}

		Logger.log("\n 810 DISBURSEMENT_PARTNER_STATUS_ENQUIRY_DEAMON >> Processing Started", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
		DisbursementPartnerProcessingDaemon dsbPDaem = new DisbursementPartnerProcessingDaemon();
		try {
			/***START - Code for status enquiry*****/
			
			String recvAgencyId = "", rgtn = "",disbRefNo="";
			String utilityClass = "", utilityMethod = "",disbProcId="",disbPartner="",successCode="", retryAllowedErrorCodes = "", refundAuthCode= "";
			com.api.remitGuru.component.util.AlfaNowDisbursementProcessingDaemon alfaNowDisbursementProcessingDaemon = new com.api.remitGuru.component.util.AlfaNowDisbursementProcessingDaemon();
			String responsedata="",transactionReferenceNo ="" , retryAllowedErrorMsgs = "", successAllowedMsgs = "", 
				cancelledErrMsgs = "", retryDeniedErrorCodes = "";
			String recvBankName = "", recvModeCode = "", recvCustType = "", sendCustType = "" , requestDisbSendDate = "" , recvCountryCode = "";
			String partReqRefNo = "";
						
	  		ArrayList<Object> alMthdResp = null;
			ArrayList txnData = new ArrayList<>(2);
			txnData.add(groupId);
			txnData.add("");
			txnData.add("");

			ArrayList txnStatusData = new ArrayList();
			try {
				txnStatusData = getTxnQueryRecords(txnData);
			} catch (Exception e) {
				Logger.log("\n 832 Error in getTxnQueryRecords", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", e,
						Logger.CRITICAL);
				
			}
			
			Logger.log("\n 837 After : getTxnQueryRecords() txnStatusData - "+txnStatusData, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null,
					Logger.INFO);
				
			/****START***************/
				
			if (txnStatusData != null && txnStatusData.size() > 0) {
				ArrayList<String> txnDataRequestList = null;
				
				for(int i=0; i<txnStatusData.size(); i++)
				{
					txnDataRequestList = new ArrayList();
					String temp[] = (String[]) txnStatusData.get(i);
					rgtn  			= temp[2] == null ? "" : temp[2]; 
					disbRefNo  	    = temp[0] == null ? "" : temp[0]; 
					utilityClass 	= temp[4] == null ? "" : temp[4];
					utilityMethod   = temp[5] == null ? "" : temp[5]; 	
					disbProcId      = temp[8] == null ? "" : temp[8]; 	
					disbPartner     = temp[7] == null ? "" : temp[7]; 	
					successCode     = temp[6] == null ? "" : temp[6];  
					retryAllowedErrorMsgs     = temp[9] == null ? "" : temp[9];  
					successAllowedMsgs		= temp[10] == null ? "" : temp[10];  
					cancelledErrMsgs		 = temp[11] == null ? "" : temp[11];  
					retryAllowedErrorCodes   = temp[12] == null ? "" : temp[12];  
					recvBankName   = temp[13] == null ? "" : temp[13];  
					refundAuthCode= temp[14] == null ? "" : temp[14];  
					recvModeCode= temp[15] == null ? "" : temp[15];  
					recvCustType= temp[16] == null ? "" : temp[16];  
					sendCustType= temp[17] == null ? "" : temp[17]; 
					requestDisbSendDate= temp[19] == null ? "" : temp[19];
					recvCountryCode = temp[20] == null ? "" : temp[20];
					partReqRefNo = temp[21] == null ? "" : temp[21];

					retryDeniedErrorCodes = temp[18] == null ? "" : temp[18];  
					
					txnDataRequestList.add(groupId); // 0. Groupid
					txnDataRequestList.add(rgtn);	 // 1. RGTN
					txnDataRequestList.add(disbRefNo); // 2. disbRefNo  
					txnDataRequestList.add(temp[3]); // 3. txnRefNo  
					txnDataRequestList.add(disbPartner); // 4. payoutprocessingpartner  
					txnDataRequestList.add(recvBankName); // 5. receiver bank name  
					txnDataRequestList.add(recvModeCode); // 6. receive mode code  
					txnDataRequestList.add(sendCustType); // 7. Sender Customer Type
					txnDataRequestList.add(recvCustType); // 8. Receiver Customer Type 
					txnDataRequestList.add(requestDisbSendDate); // 9.requestDisbSendDate
					txnDataRequestList.add(recvCountryCode); // 10.recvCountryCode
					txnDataRequestList.add(partReqRefNo); // 11.partReqRefNo
		  
					try {
						Logger.log("\n 870 txnDataRequestList :" + txnDataRequestList, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

						Object callClsObj = Class.forName(utilityClass).newInstance();

						Logger.log("\n 874 callClsObj :" + callClsObj, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

						Method methodObj = callClsObj.getClass().getDeclaredMethod(utilityMethod, ArrayList.class);

						Logger.log("\n 878 methodObj :" + methodObj, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

						alMthdResp = (ArrayList<Object>) methodObj.invoke(callClsObj, txnDataRequestList);

						Logger.log("\n 882 ###### alMthdResp :" + alMthdResp, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

						//alMthdResp = (ArrayList<Object>) methodObj.invoke(callClsObj, txnDataRequestList);

						//alMthdResp = callQryTxnStatusNeoMoney(txnDataRequestList);

					}
					catch (ClassNotFoundException e1) {
						Logger.log("In ClassNotFoundException Exception :" + e1, "AlfaNowPartnerDisbProcessingDaemon.java",
								"AlfaNowPartnerDisbProcessingDaemon", e1, Logger.ERROR, groupId);
					} catch (NoSuchMethodException e1) {
						Logger.log("In NoSuchMethodException Exception :" + e1, "AlfaNowPartnerDisbProcessingDaemon.java",
								"AlfaNowPartnerDisbProcessingDaemon", e1, Logger.ERROR, groupId);
					} catch (SecurityException e1) {
						Logger.log("In SecurityException Exception :" + e1, "AlfaNowPartnerDisbProcessingDaemon.java",
								"AlfaNowPartnerDisbProcessingDaemon", e1, Logger.ERROR, groupId);
					} catch (IllegalAccessException e1) {
						Logger.log("In IllegalAccessException Exception :" + e1, "AlfaNowPartnerDisbProcessingDaemon.java",
								"AlfaNowPartnerDisbProcessingDaemon", e1, Logger.ERROR, groupId);
					} catch (IllegalArgumentException e1) {
						Logger.log("In IllegalArgumentException Exception :" + e1, "AlfaNowPartnerDisbProcessingDaemon.java",
								"AlfaNowPartnerDisbProcessingDaemon", e1, Logger.ERROR, groupId);
					} catch (InvocationTargetException e1) {
						Logger.log("In InvocationTargetException Exception :" + e1, "AlfaNowPartnerDisbProcessingDaemon.java",
								"AlfaNowPartnerDisbProcessingDaemon", e1, Logger.ERROR, groupId);
					} catch (InstantiationException e1) {
						Logger.log("In InstantiationException Exception :" + e1, "AlfaNowPartnerDisbProcessingDaemon.java",
								"AlfaNowPartnerDisbProcessingDaemon", e1, Logger.ERROR, groupId);
					}
					
				Logger.log("\n 926 ******* OUT After method invocation alMthdResp :"+alMthdResp, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
				//String responsecode = (alMthdResp.get("responsecode"));

				String responsecode = "", responseMsg = "", txnRefNo = "";

				if(alMthdResp != null && alMthdResp.size()>0)
				{
					responsecode = alMthdResp.get(0) == null ? "" : (String) alMthdResp.get(0);  
					responseMsg = alMthdResp.get(1) == null ? "" : (String) alMthdResp.get(1); 
					txnRefNo = alMthdResp.get(2) == null ? "" : (String) alMthdResp.get(2); 
				}
				
				boolean cancelTxn = false;
				boolean isRefundAuthAvailable = false;
				boolean isIntermRefundEnable = false;
				
				retryAllowedErrorMsgs = ","+retryAllowedErrorMsgs.trim()+",";
				successAllowedMsgs = ","+successAllowedMsgs.trim()+",";
				cancelledErrMsgs = ","+cancelledErrMsgs.trim()+",";
				retryAllowedErrorCodes = ","+retryAllowedErrorCodes.trim()+",";
				retryDeniedErrorCodes =  ","+retryDeniedErrorCodes.trim()+",";
				
				if(refundAuthCode != null && !"".equals(refundAuthCode) )
				{
					//responsecode = "6000";
					Logger.log("\n 954 isRefundAuthAvailable Data :"+isRefundAuthAvailable, "AlfaNowPartnerDisbProcessingDaemon.jsp", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
					
				}

				Logger.log("\n 940 *******txnRefNo :"+txnRefNo+"\nsuccessCode :"+successCode+" -- responsecode :"+responsecode+"\nresponseMsg :"+responseMsg+"\n retryAllowedErrorMsgs :"+retryAllowedErrorMsgs+"\nsuccessAllowedMsgs :"+successAllowedMsgs+"\ncancelledErrMsgs :"+cancelledErrMsgs+"\nretryAllowedErrorCodes :"+retryAllowedErrorCodes, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

				if ((responsecode != null && !"".equalsIgnoreCase(responsecode)) && (responseMsg != null && !"".equalsIgnoreCase(responseMsg)) )
				{
					
				if (!responsecode.isEmpty() && ((","+successCode+",").indexOf(","+responsecode+",") >= 0) )
				{
					Logger.log("\n 944 ******* in if", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);


					boolean allowTxnProceed = true;					
					

					Logger.log("\n 950 ******* condition1 :"+(retryAllowedErrorMsgs.toUpperCase().indexOf(","+responseMsg.toUpperCase()+",")), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

					Logger.log("\n 952 ******* condition2 :"+(successAllowedMsgs.toUpperCase().indexOf(","+responseMsg.toUpperCase()+",")), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

					Logger.log("\n 954 ******* condition3 :"+(cancelledErrMsgs.toUpperCase().indexOf(","+responseMsg.toUpperCase()+",")), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

					Logger.log("\n 956 ******* condition4 :"+(retryAllowedErrorCodes.toUpperCase().indexOf(","+responsecode.toUpperCase()+",")), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
					
					//Need to allow txns for status enquiry again
					
					if(retryAllowedErrorCodes != null && !"".equals(retryAllowedErrorCodes) && retryAllowedErrorCodes.toUpperCase().indexOf(","+responsecode.toUpperCase()+",") >= 0)
					{
						allowTxnProceed = false;
					}
					if(retryAllowedErrorMsgs != null && !"".equals(retryAllowedErrorMsgs) && retryAllowedErrorMsgs.toUpperCase().indexOf(","+responseMsg.toUpperCase()+",") >= 0)
					{
						allowTxnProceed = false;
					}
					//Need to move txns to 203-money delivered
					if(successAllowedMsgs != null && !"".equals(successAllowedMsgs) && successAllowedMsgs.toUpperCase().indexOf(","+responseMsg.toUpperCase()+",") >= 0)
					{
						allowTxnProceed = true;
					}

					//Need to move txns to 204-money not delivered
					if(cancelledErrMsgs != null && !"".equals(cancelledErrMsgs) && cancelledErrMsgs.toUpperCase().indexOf(","+responseMsg.toUpperCase()+",") >= 0)
					{
						allowTxnProceed = false;
						cancelTxn = true;
					}			
					
					Logger.log("\n 981 ******* after call condition :txnRefNo :"+txnRefNo+"\nallowTxnProceed - "+allowTxnProceed+" :: cancelTxn :"+cancelTxn, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
					
						if(allowTxnProceed && !cancelTxn)
						{
							// update transaction completed status
							
							List<String> data = new ArrayList<>();
							data.add(groupId);
							data.add("C"); // processingStatus
							data.add(rgtn);
							data.add(disbProcId);
							data.add("203"); // 4 = 203-Amount Delivered
							
							responsedata = (String) alMthdResp.get(1); // Retrieve responsedata from index 1
							transactionReferenceNo = (String) alMthdResp.get(2); // Retrieve transactionreferenceno from index 2
							data.add(responsedata + "-" + transactionReferenceNo); // Add remarks
			
							//data.add(alMthdResp.get("responsedata") + "-" + alMthdResp.get("tranasctionreferenceno")); // remarks
							data.add(disbPartner);

							Logger.log("\n 1001 ******* before update in updateTransactionCompletedStatus data : "+data, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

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
									
									Logger.log("\n 1019 commission recv:"+commissionCalResponse, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("\n 1023 Error while calling recv:"+t, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
								}
								
								try{
									com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
									autoDisbFileTransmissionDaemon.receiveTransactionApi(groupId,rgtn);
								}
								catch(Throwable t)
								{
									Logger.log("\n 1032 Error while calling receiveTransactionApi:"+t, "AlfaNowPartnerDisbProcessingDaemon.jsp", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
								}
								
								ArrayList getTxnCommData = new ArrayList();
								try
								{
									getTxnCommData = new ArrayList();
									getTxnCommData = commissionMgmtExecution.getCommissionDtls(groupId,rgtn);
									Logger.log("\n 1040 getTxnCommData recv :  " + getTxnCommData.size(), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);
									
									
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
											Logger.log("\n 1060 calRecvShareAmnt recv :  " + calRecvShareAmnt + "\nfxRateRecvAgent:"+fxRateRecvAgent+"\nfxRateRecvAgentRecvAmount:"+fxRateRecvAgentRecvAmount+"\nrecvfeeTax:"+recvfeeTax+"\nrecvAmountTaxInRecvCurrency:"+recvAmountTaxInRecvCurrency+"\nrecvAmountTaxInRecvInUSD:"+recvAmountTaxInRecvInUSD, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);
											}
											
										 int resultTax = commissionMgmtExecution.updateTxnTaxCommData(groupId,rgtn,"RECV",calRecvShareAmnt,calSendShareAmntInShareCurncy,"0","0","","",recvTreasuryRate,recvAmountTaxInRecvCurrency,recvAmountTaxInRecvInUSD);
										 
										 Logger.log("\n 1065  recv getTxnCommData "+resultTax, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO,groupId);
										 
									 }
								}
								catch(Throwable t)
								{
									Logger.log("\n 1071 Error in recv getTxnCommData ", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL,groupId);
								}
								
								//START - Added by Yashashree to update the intrm conv rate at payout :: 
								try
								{
									com.api.remitGuru.web.controller.GroupCurrencyRateController grpCnt = new com.api.remitGuru.web.controller.GroupCurrencyRateController();
									int updtRes = grpCnt.getUpdateRecvExchangeRateAtPayout(groupId, rgtn);
								}
								catch(Exception e)
								{
									Logger.log("\n Error while updating getUpdateRecvExchangeRateAtPayout() for RGTN :"+rgtn, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO,groupId);
								}
								//END - Added by Yashashree to update the intrm conv rate at payout ::
							}
							
							try
							{
								if("ALN".equals(groupId)) {
									if(status>0){
										int insResult = -1;
										insResult = insertTxnAccStatementDtls(groupId,rgtn,"Receive");	//groupId RGTN event
								
										Logger.log("\n 1082  After insert in insertTxnAccStatementDtls 483 rgtn : "+rgtn+" :: insResult : "+insResult,"AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO,groupId);
									}
								}
								
							}
							catch(Throwable t)
							{	
								Logger.log("\n 1089 ERROR  in calling insertTxnAccStatementDtls for rgtn : " + rgtn, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL,groupId);
							}

							Logger.log("\n 1092 updateTransactionCompletedStatus = " + status + " | " + data, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.CRITICAL, groupId);
							}

						}else if(refundAuthCode != null && !"".equals(refundAuthCode) && refundAuthCode.indexOf(","+responsecode.toUpperCase()+",") >= 0)
						{
							isRefundAuthAvailable = true;
							Logger.log("\n 1112 isRefundAuthAvailable Data :"+isRefundAuthAvailable, "AlfaNowPartnerDisbProcessingDaemon.jsp", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
							
						}else {
							String refundAuthWithStatusEnqPart = EnvProperties.getPropertyValue("RefundAuthorizationFlowPartnerEnabledForStatusEnq") == null ? "" : EnvProperties.getPropertyValue("RefundAuthorizationFlowPartnerEnabledForStatusEnq");
							refundAuthWithStatusEnqPart = ","+refundAuthWithStatusEnqPart+",";

							if(refundAuthWithStatusEnqPart != null && !"".equals(refundAuthWithStatusEnqPart) && refundAuthCode.indexOf(","+disbPartner.toUpperCase()+",") >= 0 && retryDeniedErrorCodes != null && !"".equals(retryDeniedErrorCodes) && retryDeniedErrorCodes.toUpperCase().indexOf(","+responsecode.toUpperCase()+",") >= 0)
							{
								isIntermRefundEnable = true;
							}
							else if(retryAllowedErrorCodes != null && !"".equals(retryAllowedErrorCodes) && retryAllowedErrorCodes.indexOf(","+responsecode.toUpperCase()+",") >= 0)
							{
								cancelTxn = false;
							}
							else if(cancelledErrMsgs != null && !"".equals(cancelledErrMsgs) && cancelledErrMsgs.indexOf(","+responseMsg.toUpperCase()+",") >= 0)
							{
								cancelTxn = true;
							}
							else
								cancelTxn = true;

							Logger.log("\n 1108  confirmTransaction = " + alMthdResp+" ::cancelTxn :"+cancelTxn, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
						}

							/*List<String> data = new ArrayList<>();
							data.add(groupId);
							data.add(rgtn);
							data.add(disbProcId);
							data.add("F"); // processingStatus
							responsedata = (String) alMthdResp.get(1); // Retrieve responsedata from index 1				 
							
							data.add(responsecode + "-" + responsedata); // remakrs
							data.add("");

							int status = updateProcessingQueueStatus(data);
							Logger.log("updateProcessingQueueStatus = " + status + " | " + data, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.CRITICAL, groupId);*/

						if(isRefundAuthAvailable) {
		
							try {
								Logger.log("\n 1164 txnRefNo  :"+txnRefNo, "AlfaNowPartnerDisbProcessingDaemon.jsp", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
								ArrayList<String> refundAPIData = new ArrayList<String>();
								ArrayList<String> refundAPIDataRes = new ArrayList<String>();
								refundAPIData.add(groupId);//0
								refundAPIData.add(rgtn);//1
								refundAPIData.add(txnRefNo);//2
								refundAPIData.add(responseMsg);//3 reasonFor 
								refundAPIData.add(txnRefNo);//4
								refundAPIData.add("");//5 selectedRecvAgencyId
								refundAPIData.add(disbRefNo);//6 
								refundAPIData.add(recvModeCode);//7 
								
								Logger.log("\n 1175 refundAPIData Data :"+refundAPIData, "AlfaNowPartnerDisbProcessingDaemon.jsp", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
								
								AlfanowDisbursmentRefundProcessor drp = new AlfanowDisbursmentRefundProcessor();
								refundAPIDataRes = drp.processPartnerCancellation(refundAPIData,"REFUND_QUERY");
								Logger.log("\n 1177 refundAPIDataRes Data :"+refundAPIDataRes, "AlfaNowPartnerDisbProcessingDaemon.jsp", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
								
								if(cancelledErrMsgs != null && !"".equals(cancelledErrMsgs) && refundAPIDataRes.get(2).indexOf(","+cancelledErrMsgs.toUpperCase()+",") >= 0)
								{
									cancelTxn = true;
								}
								
							} catch (Throwable t) {
								Logger.log("\n 1162 Error while in response code 6000 ", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
							}
		
						}
						
						if(cancelTxn)
						{
							List<String> data = new ArrayList<>();
							data.add(groupId);
							data.add("F"); // processingStatus
							data.add(rgtn);
							data.add(disbProcId);
							data.add("204"); // 4 = 204-Amount Not Delivered
							
							responsedata = (String) alMthdResp.get(1); // Retrieve responsedata from index 1
							transactionReferenceNo = (String) alMthdResp.get(2); // Retrieve transactionreferenceno from index 2
							data.add(responsedata); // Add remarks

							Logger.log("\n 1137 updateProcessingQueueStatus = Before updating txns to 204 for data :"+data, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);
			
							//data.add(alMthdResp.get("responsedata") + "-" + alMthdResp.get("tranasctionreferenceno")); // remarks
							data.add(disbPartner);
							int status = updateTransactionCompletedStatus(data);
						}
						
						if(isIntermRefundEnable) //For tranglo - Added by Yashashree - AC-1564
						{
							try {
								int resul = modifyTxnSubstatus(groupId, rgtn, "20209");
							}
							catch(Exception e)
							{
								Logger.log("Error while in calling modifyTxnSubstatus for rgtn :"+rgtn, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", e, Logger.CRITICAL);
								
							}
						}						
						
				}
				Logger.log("\n 1153 Out of logic \n txnRefNo :"+txnRefNo+"\nsuccessCode :"+successCode+" -- responsecode :"+responsecode+"\nresponseMsg :"+responseMsg+"\n retryAllowedErrorMsgs :"+retryAllowedErrorMsgs+"\nsuccessAllowedMsgs :"+successAllowedMsgs+"\ncancelledErrMsgs :"+cancelledErrMsgs+"\nretryAllowedErrorCodes :"+retryAllowedErrorCodes, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, groupId);

					}
		 
				}
			/***** END ***************************/
				
		} catch (Throwable t) {
			Logger.log("\n 1149 4003 Error in calling rateFetchIntegration()  ", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, groupId);
		}
	}
	
	public int modifyTxnSubstatus(String groupId, String rgtn, String subStatus)
	{
		
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                 	 = new StringBuffer();
		int updResult		                     	 = -1;		

		
        updQry.append(" UPDATE TRANSACTIONSTATUSDETAILS SET ");
        updQry.append("   subStatusCode = ?				");  
        updQry.append("   ,updatedDate = GETDATE() 			"); 		
		updQry.append("		,updatedBy = ?					"); //3
		updQry.append("		,updatedUlId = ?				"); //4
        updQry.append(" WHERE rgtn = ? ");  
        
		params.add(subStatus);
		paramTypes.add(0);
		params.add("-7");
		paramTypes.add(0);
		params.add("0");
        paramTypes.add(0);
		params.add(rgtn);
        paramTypes.add(0);
        
        try 
		{
			updResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log(	"\n In modifyTxnSubstatus() \nquery : " + updQry + "\n params : " + params + "\n result : "+ updResult, "AlfaNowPartnerDisbProcessingDaemon.jsp","AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyTxnSubstatus", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL);
			updResult = -1;
		}
		finally
		{
			updQry	   	   = null;
			params         = null;
			paramTypes     = null;
		}
        
		return updResult;
	}
	
	public ArrayList getTxnQueryRecords(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		String refundAuthWithStatusEnqPart = EnvProperties.getPropertyValue("RefundAuthorizationFlowPartnerEnabledForStatusEnq") == null ? "" : EnvProperties.getPropertyValue("RefundAuthorizationFlowPartnerEnabledForStatusEnq");

		
		 query.append(" 	SELECT																		");
		 query.append(" 	d.disbRefNo,                                                                "); //0
		 query.append(" 	t.bankRefNo,                                                                "); //1
		 query.append(" 	d.rgtn,                                                                     "); //2
		 query.append(" 	t.txnRefNo	,                                	                            "); //3
		 query.append(" 	int.utilityClass,                                                           "); //4
		 query.append(" 	int.utilityMethod,                                                          "); //5
		 query.append(" 	int.successCode,                                                            "); //6
		 query.append(" 	d.disbPartner,                                                              "); //7
		 query.append(" 	d.disbProcId,                                                       	    "); //8			
		 query.append(" 	int.retryAllowedErrorMsgs,                                         	        "); //9			
		 query.append(" 	int.successAllowedMsgs,                                        				"); //10			
		 query.append(" 	int.cancelledErrMsgs,                                         				"); //11			
		 query.append(" 	int.retryAllowedErrorCodes,                                         		"); //12			
		 query.append(" 	t.recvBankName			                                         			"); //13
		 query.append(" 	,int.refundAuthCode			                                         		"); //14
		 query.append(" 	,t.receiveModeCode			                                         		"); //15
		 query.append(" 	,t.receiverType				                                         		"); //16 - receiver usertype
		 query.append(" 	,s.customerType			                                         			"); //17 - sender user type
		 query.append(" 	,retryDeniedErrorCodes 		                                         		"); //18
		 query.append(" 	,d.requestSendDate			                                         		"); //19
		 query.append(" 	,t.recvCountryCode			                                         		"); //20
		 query.append(" 	,d.partReqRefNo			                                         			"); //21
		 query.append(" 	FROM                                                                        ");
		 query.append(" 	DISBPARTNERPROCESSINGQUEUE d,                                               ");
		 query.append(" 	transactions t,                                                             ");
		 query.append(" 	TransactionStatusDetails st, sender s,	                                    ");
		 query.append(" 	GroupDisbPartIntegrationDtls int                                            ");
		 query.append(" 	where d.processingPtatus='R'                                                ");
		 query.append(" 	AND t.sendgroupid = int.groupid                                             ");
		 query.append(" 	AND int.isEnquiryRequired = 'Y'                                             ");
		 query.append(" 	and d.isEnquiryCallingPending = 'P'                                         ");
		 query.append(" 	AND d.rgtn = t.rgtn                                                         ");
		 query.append(" 	AND t.rgtn = st.rgtn                                                        ");
		 query.append(" 	AND st.statusCode='202'                                                     ");
		 //query.append(" 	AND st.subStatusCode='20204'                                                ");
		 query.append(" 	AND st.subStatusCode IN(select subStatusCode from SubStatusMap where statuscode='202')");
		

		if(refundAuthWithStatusEnqPart != null && !"".equals(refundAuthWithStatusEnqPart))
		{
			query.append(" 	AND ((t.recvAgencyId in (?) AND st.subStatusCode IN('20208','20204'))	");
			query.append(" OR (t.recvAgencyId not in (?) AND st.subStatusCode not IN('20208','20209','20210')))");
		}
		 else
		{
			 query.append(" 	AND st.subStatusCode NOT IN('20208','20209','20210')");
		}

		 query.append(" 	AND DATEDIFF(minute, st.updateddate, getdate()) > int.enquiryDurationInMins           ");
		 query.append(" 	ANd int.isActive='Y'                                                        ");
		 query.append(" 	AND int.recordStatus='A'                                                    ");
		 query.append(" 	ANd int.apiType='STATUS_ENQUIRY'                                            ");
		 query.append(" 	AND t.recvAgencyId = int.payoutProcessingPartner                            ");
		 query.append(" 	AND t.senduserid = s.userid AND t.sendGroupId = s.groupId					");
		 //query.append(" 	AND int.enquiryMethodAttempt > 100;                                         ");

		 if(refundAuthWithStatusEnqPart != null && !"".equals(refundAuthWithStatusEnqPart))
		{
			params.add(refundAuthWithStatusEnqPart);  //refundAuthWithStatusEnqPart
			paramTypes.add(0);
			
			params.add(refundAuthWithStatusEnqPart);  //refundAuthWithStatusEnqPart
			paramTypes.add(0);
		}
		 
		
		try {
			result = repository.getRepositoryItems(query, params, paramTypes, (String) data.get(0));

			Logger.log(" getTxnQueryRecords query :" + query + "\n params :" + params + "\n result :" + result.size(), "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO, (String)data.get(0));

		} catch (Throwable t) {
			Logger.log("Error in getTxnQueryRecords", "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", t, Logger.CRITICAL, (String)data.get(0));
		}

		return result;
	}
}
