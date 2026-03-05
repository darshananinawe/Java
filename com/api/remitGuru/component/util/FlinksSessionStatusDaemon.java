package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class FlinksSessionStatusDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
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
			Logger.log("Error in checkDaemonStatus", "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public ArrayList getTransactionList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");					
		query.append("		a.rgtn,						");
		query.append("		a.sendUserId,				");
		query.append("		a.txnRefNo					");
		query.append(" FROM								");  
		query.append("		transactions a  ,			");  
		query.append("		transactionstatusdetails b  "); 
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		query.append(" AND a.sendGroupId = ? 			");	
		query.append(" AND b.statuscode IN ('101','105')");	
		query.append(" AND a.sendModeCode = 'CIP'		");	
		query.append(" AND a.programCode = 'FERGEFT'	");	
		query.append(" AND	a.bookingDate BETWEEN DateADD(minute,-45, CONVERT(datetime, GETDATE() ,104)) AND DateADD(minute,-30, CONVERT(datetime, GETDATE() ,104)) ");

		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public void flinksGetSessionStatusIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "FLINKS_SESSION_STATUS");
		}
		catch(Exception e)
		{
			Logger.log("FLINKS_SESSION_STATUS() >> Exception in checking Daemon Status groupId : "+groupId, "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("FLINKS_SESSION_STATUS Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
		
			try
			{
				txnData  = getTransactionList(groupId);
				Logger.log("txnData Size is : " + txnData.size(), "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionList()  ", "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionList txnData size : "+txnData.size() +" for groupid :"+ groupId, "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
			
				try
				{
					for(int i = 0; i < txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendUserId = "" ,referenceId = "" ;

						rgtn 		= temp[0] == null ? "" : temp[0];
						sendUserId 	= temp[1] == null ? "" : temp[1];
						referenceId = temp[2] == null ? "" : temp[2];

							try
							{
								Integrations integrations = new Integrations();
								IntegrationsController intgCntrl = new IntegrationsController();
								HashMap<String, String> flinksAuthSessionResp = integrations.flinksAuthorizeApiIntegration(groupId, sendUserId);						
								String accessToken = flinksAuthSessionResp.get("access_token") == null ? "" : flinksAuthSessionResp.get("access_token") ;								
								Logger.log("accessToken : " + accessToken,  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.DEBUG,groupId);
								
								String  sessionId ="" , sessionStatus="",sessionStatusDetails="",flId ="";
								ArrayList<String[]> flinksData = new ArrayList<>();
								try
								{
								    flinksData = intgCntrl.getFlinksSessionData(groupId,referenceId);
								}
								catch (Throwable t)
								{
								    Logger.log("Error fetching sessionId for referenceId: " + referenceId,"FlinksSessionStatusDaemon.java", "FlinksSessionStatusDaemon", t, Logger.CRITICAL, groupId);
								}
								
								if (flinksData != null && flinksData.size() > 0)
								{
									String[] temp1 = flinksData.get(0);
								    flId      = temp1[0] == null ? "" : temp1[0];
								    sessionId = temp1[1] == null ? "" : temp1[1];
								}
								else
								{ 
									Logger.log("No Flinks session data found or insufficient data for referenceId : " + referenceId,"FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null,Logger.INFO,groupId);   
								    continue;
								}
								
								Logger.log("getFlinksSessionFlId referenceId: " + referenceId +"\nsessionId : "+ sessionId +"\nflId : "+ flId +"\n flinksData :"+flinksData.toString(),"API_Integrations.java", "FlinksSessionStatusDaemon", null, Logger.INFO,groupId);
								
								ArrayList<String> globalPayData = new ArrayList<String>();								
								globalPayData.add(groupId);
								globalPayData.add(sendUserId);
								globalPayData.add(accessToken);
								globalPayData.add(rgtn);
								globalPayData.add(referenceId);
								globalPayData.add(sessionId);
															
								HashMap<String,String> resMap = new HashMap<String,String>();
								HashMap<String,String> flinksStatusDtlsRes = new HashMap<String,String>();
								
								try
								{
									resMap = integrations.flinksGetSessionStatus(globalPayData);
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in  flinksGetSessionStatus  ",  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL, groupId);
								}
								
								Logger.log("flinksGetSessionStatus : " + resMap + " : for rgtn  :" + rgtn,  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.DEBUG,groupId);
								
								if(null != resMap && !"".equals(resMap))
								{
									sessionId 				= resMap.get("sessionId") == null ? "" : resMap.get("sessionId");
									referenceId				= resMap.get("referenceId") == null ? "" : resMap.get("referenceId");
									sessionStatus 			= resMap.get("status") == null ? "" : resMap.get("status");
									sessionStatusDetails 	= resMap.get("statusDetails") == null ? "" : resMap.get("statusDetails");	
									
									if("Completed".equalsIgnoreCase(sessionStatus) && "EFT0301".equalsIgnoreCase(sessionStatusDetails))
									{
										HashMap<String,String> recoProcMap = new HashMap<String,String>();
										try
										{			
											flinksStatusDtlsRes = integrations.flinksGetStatusDetailsIntegration(globalPayData);
										}
										catch(Throwable t)
										{
											Logger.log("Error in flinksGetStatusDetailsIntegration while calling for rgtn :"+ rgtn+": with sessionId :"+sessionId+":"+ "referenceId :" +referenceId,  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL, groupId);
										}
										Logger.log("flinksGetStatusDetailsIntegration Ended for rgtn :"+rgtn+": for groupId :"+groupId+": sessionId :"+sessionId+ "referenceId :" +referenceId,  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
										try
										{
											RecoProcessing recoProc = new RecoProcessing();			
											recoProcMap = recoProc.adminProcessing(groupId, rgtn, "SUCCESS", null, "AMT_ARRIVED", "N");
										}
										catch(Throwable t)
										{
											Logger.logEvent(groupId, sendUserId, "", rgtn, "101", "GP Amount Arrived", "Error in proceesing Global Pay Response : " + t.getMessage());
											Logger.log("Error in GlobalPay response while calling adminProcessing for rgtn :"+ rgtn+": with sessionId :"+sessionId+":",  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL, groupId);
										}
										
										Logger.log("RecoProcessing Ended for rgtn :"+rgtn+": for groupId :"+groupId+": sessionId :"+sessionId+": recoProcMap :" + recoProcMap,  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
									}
									else if("EFT0101".equals(sessionStatusDetails) || "EFT0302".equals(sessionStatusDetails))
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
											Logger.log("ERROR in calling updateTransactionStatusDetails for rgtn  :" + rgtn,  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("FlinksSessionStatusDaemon updateTransactionStatusDetails :"+updResult+" for rgtn :"+rgtn+": for groupId :"+groupId+": sessionStatusDetails :"+sessionStatusDetails,  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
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
											Logger.log("Error in GlobalPay response while calling adminProcessing for rgtn :"+ rgtn+": with sessionStatus :"+sessionStatus+":",  "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL, groupId);
										}
										
										Logger.log("RecoProcessing Ended for rgtn :"+rgtn+": for groupId :"+groupId+": sessionStatus :"+sessionStatus+": recoProcMap :" + recoProcMap, "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
									}
								}
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling updateTransactionStatusDetails outer", "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", t, Logger.CRITICAL, groupId);
							}						
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in FlinksSessionStatusDaemon()  ", "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", e, Logger.CRITICAL, groupId);
				}	
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check FlinksSessionStatusDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "FlinksSessionStatusDaemon.java","FlinksSessionStatusDaemon", null, Logger.INFO, groupId);
		}
	}
}
