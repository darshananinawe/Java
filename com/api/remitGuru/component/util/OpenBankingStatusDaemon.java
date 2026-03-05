package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class OpenBankingStatusDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public ArrayList getTransactionList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		String obCoolingMin=  EnvProperties.getPropertyValue("OB_COOLING_MIN") == null ? "15" : EnvProperties.getPropertyValue("OB_COOLING_MIN");
		String obCoolingHour=  EnvProperties.getPropertyValue("OB_COOLING_HOUR") == null ? "24" : EnvProperties.getPropertyValue("OB_COOLING_HOUR");
		
		query.append(" SELECT							");					
		query.append("		a.rgtn,						");
		query.append("		a.sendUserId,				");
		query.append("		a.extTxnId,					");
		query.append("		a.txnRefNo					");
		query.append(" FROM								");  
		query.append("		transactions a  ,			");  
		query.append("		transactionstatusdetails b  "); 
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		query.append(" AND a.sendGroupId = ? 			");	
		query.append(" AND b.statuscode IN ('101','105')");	
		query.append(" AND a.sendModeCode = 'CIP'		");	
		query.append(" AND a.programCode = 'FEROB'		");	
		query.append(" AND a.bookingDate <= DateADD(MINUTE, -"+obCoolingMin+",dbo.getdate2()) ");
		query.append(" AND a.bookingDate between DateADD(HOUR, -"+obCoolingHour+",dbo.getdate2()) and dbo.getdate2() ");
	
		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public void openBankingStatusTransaction(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "OPEN_BANKING_STATUS");
		}
		catch(Exception e)
		{
			Logger.log("OPEN_BANKING_STATUS() >> Exception in checking Daemon Status groupId : "+groupId, "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("OPEN_BANKING_STATUS Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
		
			try
			{
				txnData  = getTransactionList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionList()  ", "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionList txnData size : "+txnData.size() +" for groupid :"+ groupId, "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
			
				try
				{
					for(int i = 0; i < txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendUserId ="" , extTxnId ="", txnRefNo ="";

						rgtn 				= temp[0] == null ? "" : temp[0];
						sendUserId 			= temp[1] == null ? "" : temp[1];
						extTxnId 			= temp[2] == null ? "" : temp[2];
						txnRefNo 			= temp[3] == null ? "" : temp[3];
						
						if(extTxnId != null && !"".equals(extTxnId))
						{
							try
							{
								ArrayList<String> globalPayData = new ArrayList<String>();
								
								globalPayData.add(groupId);
								globalPayData.add(sendUserId);
								globalPayData.add(rgtn);
								globalPayData.add(extTxnId);
								globalPayData.add(txnRefNo);
								
								Integrations integrations = new Integrations();
								HashMap<String,String> resMap = new HashMap<String,String>();
								
								try
								{
									resMap = integrations.getOpenBankingStatusIntegration(globalPayData);
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in  getOpenBankingStatusIntegration  ",  "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL, groupId);
								}
								
								Logger.log("getOpenBankingStatusIntegration : " + resMap + " : for rgtn  :" + rgtn,  "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.DEBUG,groupId);

								if(null != resMap && !"".equals(resMap))
								{
									String ob_trans_id = resMap.get("ob_trans_id") == null ? "" : resMap.get("ob_trans_id");
									String apiStatus   = resMap.get("apiStatus")   == null ? "" : resMap.get("apiStatus");		
									
									if("SUCCESS".equals(apiStatus))
									{
										HashMap<String,String> recoProcMap = new HashMap<String,String>();
										try
										{
											RecoProcessing recoProc = new RecoProcessing();			
											recoProcMap = recoProc.adminProcessing(groupId, rgtn, "SUCCESS", null, "AMT_ARRIVED", "N");
										}
										catch(Throwable t)
										{
											Logger.logEvent(groupId, sendUserId, "", rgtn, "101", "GP Amount Arrived", "Error in proceesing Global Pay Response : " + t.getMessage());
											Logger.log("Error in GlobalPay response while calling adminProcessing for rgtn :"+ rgtn+": with status :"+apiStatus+":",  "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL, groupId);
										}
										
										Logger.log("RecoProcessing Ended for rgtn :"+rgtn+": for groupId :"+groupId+": status :"+apiStatus+": recoProcMap :" + recoProcMap,  "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
									}
									else if("INQUIRY".equals(apiStatus))
									{
										int updResult = -1;
										
										ArrayList txnUpdData = new ArrayList();
										
										txnUpdData.add(groupId);
										txnUpdData.add(rgtn);
										txnUpdData.add("101");
										txnUpdData.add("105");
										txnUpdData.add("");
										txnUpdData.add("-7");

										try
										{
											updResult = txnQuriesCntrl.updateTransactionStatusDetails(txnUpdData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR in calling updateTransactionStatusDetails for rgtn  :" + rgtn,  "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("open banking updateTransactionStatusDetails :"+updResult+" for rgtn :"+rgtn+": for groupId :"+groupId+": apiStatus :"+apiStatus,  "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
								   }
								   else
								   {
										HashMap<String,String> recoProcMap = new HashMap<String,String>();
										try
										{
											RecoProcessing recoProc = new RecoProcessing();			
											recoProcMap = recoProc.adminProcessing(groupId, rgtn, "FAIL", null, "AMT_ARRIVED", "N");
										}
										catch(Throwable t)
										{
											Logger.logEvent(groupId, sendUserId, "", rgtn, "101", "GP Amount Arrived", "Error in proceesing Global Pay Response : " + t.getMessage());
											Logger.log("Error in GlobalPay response while calling adminProcessing for rgtn :"+ rgtn+": with status :"+apiStatus+":",  "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL, groupId);
										}
										
										Logger.log("RecoProcessing Ended for rgtn :"+rgtn+": for groupId :"+groupId+": status :"+apiStatus+": recoProcMap :" + recoProcMap, "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
									}
								}
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling updateTransactionStatusDetails outer", "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL, groupId);
							}
						}
						else
						{
							Logger.log("OpenBankingStatusDaemon obid not found for :"+rgtn+": for groupId :"+groupId, "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
							
							HashMap<String,String> recoProcMap = new HashMap<String,String>();
							try
							{
								RecoProcessing recoProc = new RecoProcessing();			
								recoProcMap = recoProc.adminProcessing(groupId, rgtn, "FAIL", null, "AMT_ARRIVED", "N");
							}
							catch(Throwable t)
							{
								Logger.logEvent(groupId, sendUserId, "", rgtn, "101", "GP Amount Arrived", "Error in proceesing Global Pay Response : " + t.getMessage());
								Logger.log("Error in GlobalPay response while calling adminProcessing for rgtn :"+ rgtn,  "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL, groupId);
							}
							
							Logger.log("RecoProcessing Ended for rgtn :"+rgtn+": for groupId :"+groupId+": recoProcMap :" + recoProcMap, "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
						}
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in OpenBankingStatusDaemon()  ", "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", e, Logger.CRITICAL, groupId);
				}	
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check OpenBankingStatusDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "OpenBankingStatusDaemon.java","OpenBankingStatusDaemon", t, Logger.CRITICAL, groupId);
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
