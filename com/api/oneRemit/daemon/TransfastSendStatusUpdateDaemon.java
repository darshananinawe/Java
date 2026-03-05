package com.api.oneRemit.daemon;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.TransFastIntegrations;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AccessApiIntegrationsController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;

public class TransfastSendStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public int updateTransfastStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			transfastStatus			= ? ,			");//3
			updQry.append("			transfastStatusDesc			= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);			
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastStatusAndStatusCode", "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastStatusAndStatusCode", "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int updateTransfastStatusAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			transfastStatus			= ? ,			");//3
			updQry.append("			transfastStatusDesc			= ? ,		");//4
			updQry.append("			statusCode					= ? ,		");//5
			updQry.append("			substatusCode				= ? ,		");//6
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//7
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);			
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastStatusAndStatusCode", "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastStatusAndStatusCode", "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
		
	
	public ArrayList getTransfastSendTxnDetails(ArrayList txnData) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		SQLRepository repository	= new SQLRepository();

		try
		{
			selectQry.append("SELECT tfPin,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode,sendCountry,recvMode,recvType,custType FROM  ExtBankReqTxnDetails where extTxnId=? AND groupId= ? ");
			
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
									
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTransfastSendTxnDetails execute query", "TransfastIntegrations.java", "TransfastIntegrations", t, Logger.CRITICAL,(String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastSendTxnDetails ", "TransfastIntegrations.java", "TransfastIntegrations", t, Logger.CRITICAL,(String)txnData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getTransactionSendStatusDetailsLists(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("		extTxnId,					");
		query.append("		tfPin,					");
		query.append("		sendCountryCode,		");
		query.append("		sendCurrencyCode,		");
		query.append("		recvCountryCode,		");
		query.append("		recvCurrencyCode,		");
		query.append("		sendCountry,			");
		query.append("		recvMode,				");
		query.append("		recvType,				");
		query.append("		custType,				");
		query.append("		isReleased,				");
		query.append("		isCancelled,			");
		query.append("		statusid				");
		query.append(" FROM							");
		query.append("		ExtBankReqTxnDetails	");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append("	AND	statusid NOT IN ('P','C') ");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionSendStatusDetailsLists", "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void callTransfastSendStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "TRANSFAST_SEND_STATUS");
		}
		catch(Exception e)
		{
			Logger.log("TRANSFAST_SEND_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("TRANSFAST_SEND_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransFastIntegrations tfIntegrations = new TransFastIntegrations();
						
			AccessApiIntegrationsController accApiCntrl = new AccessApiIntegrationsController();
			
			String txnRefNo ="",rgtn = "", tfPin = "", statusCode = "",isreleased = "",txnStatusId = "",isCancelled= "",sendCountryCode = "",tfcustType = "";
				
			ArrayList txnData = new ArrayList();
			ArrayList txnUpData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransactionSendStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionSendStatusDetailsLists  : ", "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				Logger.log("txnData size :"+txnData.size(), "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo		= temp[0] == null ? "" : temp[0];
						tfPin			= temp[1] == null ? "" : temp[1];
						sendCountryCode = temp[2] == null ? "" : temp[2];
						tfcustType		= temp[9] == null ? "" : temp[9];
						isreleased		= temp[10] == null ? "" : temp[10];
						isCancelled		= temp[11] == null ? "" : temp[11];
						txnStatusId 	= temp[12] == null ? "" : temp[12];
						
						HashMap<String, String> resMap1 = new HashMap<String, String>();
						
						try
						{
							resMap1 = tfIntegrations.transfastSendStatusApi(groupId, tfPin, sendCountryCode,tfcustType);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling getInvoiceStatus for ref no : " , "API_Transactions.java", "Transactions", t, Logger.CRITICAL,groupId);
						}
						
						String statusName = "",statusId = "";
								
						if(null != resMap1 && resMap1.size() > 0)
						{	
							statusName = resMap1.get("StatusName") == null ? "" : resMap1.get("StatusName");
							statusId =  resMap1.get("Status") == null ? "" : resMap1.get("Status");	
						
							Logger.log("ExtRefNo : "+txnRefNo+ "tfPin :"+tfPin+  " statusId :"+statusId  +" statusName : "+statusName , "API_Transactions.java", "Transactions", null, Logger.INFO,groupId);
							
							if("R".equalsIgnoreCase(statusId))
							{
								String txnRelease = "";
								try
								{
									txnRelease = tfIntegrations.releaseTransfastTxnIntegration(groupId,"-7",tfPin,sendCountryCode,tfcustType == null ? "" : tfcustType);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: invoiceBusinessTxnIntegration-  " + txnRefNo, "API_Transactions.java", "Transaction", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("txnRelease :"+txnRelease+":", "API_Transaction.java","Transaction", null, Logger.INFO,groupId.toUpperCase());
								
								
								if("SUCCESS".equals(txnRelease))
								{
									int updResult = -1;
									
									try
									{
										updResult = accApiCntrl.updateTfpinRelease(groupId,tfPin);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateExtTxnId : " + tfPin, "API_Transactions.java", "Transactions", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("updResult :"+updResult+":", "API_Transaction.java","Transaction", null, Logger.INFO,groupId);
								}
							}	
							
							int updResult = -1;
							
							if(!"".equals(statusId) && !"".equals(statusName))
							{
								ArrayList txnUpData1 = new ArrayList<>();
								
								txnUpData1.add(groupId);//0
								txnUpData1.add("-7");//1
								txnUpData1.add(tfPin);//2
								txnUpData1.add(txnRefNo);//3
								txnUpData1.add(statusId);//4
								txnUpData1.add(statusName);//5
								txnUpData1.add("-7");//6
								
								try
								{
									updResult = tfcntrl.updateTransfastSendStatus(txnUpData1);//tfcntrl.
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransfastSendStatus for tfPin : " +tfPin, "API_Transactions.java", "Transactions", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("updateTransfastSendStatus : updResult :"+updResult , "API_Transactions.java", "Transactions", null, Logger.INFO,groupId.toUpperCase());
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("txnRefNo :"+txnRefNo+  " tfPin :"+tfPin  +" statusCode : "+statusCode + " isreleased :"+isreleased, "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", null, Logger.INFO,groupId);	
				}	
			}
		}
		else
		{
			Logger.log("TransfastSendStatusUpdateDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public static void main(String[] args) 
	{
		TransfastSendStatusUpdateDaemon daemon = new TransfastSendStatusUpdateDaemon();	
		daemon.processDeamon();
	}
	
	public void processDeamon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{	
					if("FOL".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastSendStatusUpdateDaemon transDeamon = new TransfastSendStatusUpdateDaemon();
					
						transDeamon.callTransfastSendStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastSendStatusUpdateDaemon.java", "TransfastSendStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
