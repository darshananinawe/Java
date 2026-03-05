package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.TransactionReconciliationController;

public class CancelDebitCardTxnDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public ArrayList getTransactionList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		String debitCardCoolingMin =  EnvProperties.getPropertyValue("DEBITCARD_COOLING_MIN") == null ? "15" : EnvProperties.getPropertyValue("DEBITCARD_COOLING_MIN");
		
		query.append(" SELECT							");					
		query.append("		a.rgtn,						");
		query.append("		a.sendUserId				");
		query.append(" FROM								");  
		query.append("		transactions a  ,			");  
		query.append("		transactionstatusdetails b  "); 
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		query.append(" AND a.sendGroupId = ? 			");	
		query.append(" AND b.statuscode = '101' 		");	
		query.append(" AND a.sendModeCode = 'CIP'		");	
		query.append(" AND a.programCode = 'FERINST'	");	
		query.append(" AND a.bookingDate <= DateADD(MINUTE, -"+debitCardCoolingMin+",CURRENT_TIMESTAMP) ");	
		
		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public void cancelTransaction(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "CANCEL_DEBITCARD_TRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("CANCEL_DEBITCARD_TRANSACTION() >> Exception in checking Daemon Status groupId : "+groupId, "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", e, Logger.CRITICAL, groupId);
		}

		if(daemonResult != null && daemonResult.size() > 0)
		{
			for(int i=0; i < daemonResult.size(); i++)
			{
				String temp[] = (String [])daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("CANCEL_DEBITCARD_TRANSACTION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
		
			try
			{
				txnData  = getTransactionList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionDtls()  ", "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionDtls txnData size : "+txnData.size() +" for groupid :"+ groupId, "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
				TransactionReconciliationController txnReconCntrl = new TransactionReconciliationController();
				
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendUserId ="";
						
						rgtn 				= temp[0] == null ? "" : temp[0];
						sendUserId 			= temp[1] == null ? "" : temp[1];
						
						try
						{
							ArrayList txnData1 = new ArrayList();
							try
							{
								txnData1 = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtn);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtn+":", "CancelDebitCardTxnDaemon.java", "CancelDebitCardTxnDaemon", t, Logger.CRITICAL, groupId);
							}
							
							if(null != txnData1 && txnData1.size() >0)
							{
								String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", 
								sendAmount = "", convRate = "",intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
								sendLoginId = "", txnRefNo = "",agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
								statusCode = "", subStatusCode = "", closeReason = "Payment Response not received from globalPay", amtArriveCloseSubStatus = "30101",
								convSendAmount = "";

								int txnCloseResult = -1;
								
								String [] temp1	= (String [])txnData1.get(0);
								
								roleId 				= temp1[59] == null ? "" : temp1[59];
								sendUserId 			= temp1[53] == null ? "" : temp1[53];
								txnRefNo			= temp1[35] == null ? "" : temp1[35];
								sendCountryCode 	= temp1[5] 	== null ? "" : temp1[5];
								sendCurrencyCode 	= temp1[6] 	== null ? "" : temp1[6];
								recvCountryCode 	= temp1[24] == null ? "" : temp1[24];
								recvCurrencyCode 	= temp1[25] == null ? "" : temp1[25];
								sendAmount 			= temp1[7] 	== null ? "" : temp1[7];
								convSendAmount		= temp1[87] == null ? "" : temp1[87];
								convRate			= temp1[57] == null ? "" : temp1[57];
								intCountryCode 		= temp1[63] == null ? "" : temp1[63];
								intCurrencyCode		= temp1[64] == null ? "" : temp1[64];
								intAmount	 		= temp1[56] == null ? "" : temp1[56];
								intConvRate 		= temp1[96] == null ? "" : temp1[96];
								agencyId 			= temp1[60] == null ? "" : temp1[60];
								branchId 			= temp1[61] == null ? "" : temp1[61];
								agentId 			= temp1[62] == null ? "" : temp1[62];
								statusCode 			= temp1[1] 	== null ? "" : temp1[1];
								subStatusCode		= temp1[22] == null ? "" : temp1[22];
							
								try
								{
									com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
									p_noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, groupId);
									ArrayList<String> transactionData = new ArrayList<String>();
									
									transactionData.add(groupId);//0
									transactionData.add(sendUserId);//1
									transactionData.add(sendLoginId);//2 
									transactionData.add(roleId);//3
									transactionData.add(rgtn);//4
									transactionData.add(txnRefNo);//5
									transactionData.add(closeReason);//6
									transactionData.add(agencyId);//7
									transactionData.add(branchId);//8
									transactionData.add(agentId);//9
									transactionData.add(sendCountryCode);//10
									transactionData.add(sendCurrencyCode);//11
									transactionData.add(recvCountryCode);//12
									transactionData.add(recvCurrencyCode);//13
									transactionData.add(intCountryCode);//14
									transactionData.add(intCurrencyCode);//15
									transactionData.add(convSendAmount);//16
									transactionData.add(convRate);//17
									transactionData.add(intAmount);//18
									transactionData.add(intConvRate);//19
									transactionData.add(statusCode);//20
									transactionData.add(subStatusCode);//21
									transactionData.add("");//22
									transactionData.add(amtArriveCloseSubStatus);//23 subStatusCode
									transactionData.add("Y");//24 sendMail
									transactionData.add("-7");//25
									transactionData.add(p_txnType);//26
									transactionData.add(p_noopDay);//27
									
									txnCloseResult  = txnReconCntrl.updateTransactionCancelStatus(transactionData);
									
									Logger.log("txnCloseResult :"+txnCloseResult, "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", null, Logger.INFO, groupId);
								}
								catch(Throwable t)
								{	
									Logger.log("Error while calling updateTransactionCancelStatus inner", "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", t, Logger.CRITICAL, groupId);
								}
							}
						}
						catch(Throwable t)
						{	
							Logger.log("Error while calling updateTransactionCancelStatus outer", "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", t, Logger.CRITICAL, groupId);
						}
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in CancelDebitCardTxnDaemon()  ", "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", e, Logger.CRITICAL, groupId);
				}
						
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check CancelDebitCardTxnDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName)
	{
		ArrayList daemonResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");
		
		if(!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try
		{
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "CancelDebitCardTxnDaemon.java","CancelDebitCardTxnDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
}
