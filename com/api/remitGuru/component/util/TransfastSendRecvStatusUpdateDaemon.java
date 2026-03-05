package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;

public class TransfastSendRecvStatusUpdateDaemon {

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
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET			");
			updQry.append("			Status				= ? ,			");//3
			updQry.append("			StatusName			= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tfpin    					= ? 	    ");//2
	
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
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastStatus", "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastStatus", "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getTransfastTransactionRecvLists(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT									");
		query.append("		groupId,							");
		query.append("		tFpin,								");
		query.append("		Status,								");
		query.append("		isAcknowledged,						");
		query.append("		isPayInvoiced,						");
		query.append("		isAComplaintRaised					");
		query.append(" FROM										");
		query.append("		transfastReceiveInvoiceTransactions ");
		query.append(" WHERE									");
		query.append("		groupId = ?						");	
		query.append("		AND isAcknowledged = 'Y'			");
		query.append("		AND (isPayInvoiced = 'Y'	or  isAComplaintRaised = 'Y')	");
		query.append("		AND Status = 'T'			");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		/*params.add((String)txnData.get(1)+" 00:00:00");
		paramTypes.add(0);
		params.add((String)txnData.get(2)+" 23:59:59");
		paramTypes.add(0);*/
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTransactionRecvLists", "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	
	public ArrayList getTransfastTransactionSendLists(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT									");
		query.append("		groupId,							");
		query.append("		tFpin,								");
		query.append("		Status,								");
		query.append("		isAcknowledged,						");
		query.append("		isPayInvoiced,						");
		query.append("		isAComplaintRaised					");
		query.append(" FROM										");
		query.append("		transfastReceiveInvoiceTransactions ");
		query.append(" WHERE									");
		query.append("		AND groupId = ?						");	
		query.append("		AND isAcknowledged = 'Y'			");
		query.append("		AND (isPayInvoiced = 'Y'	or  isAComplaintRaised = 'Y')	");
		query.append("		AND Status = 'T'			");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		/*params.add((String)txnData.get(1)+" 00:00:00");
		paramTypes.add(0);
		params.add((String)txnData.get(2)+" 23:59:59");
		paramTypes.add(0);*/
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTransactionRecvLists", "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void callTransfastStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "TRANSFAST_SENDRECEIVE_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("TRANSFAST_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("TRANSFAST_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		//if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		if(true)
		{
			
			
			String strUserId = "";
			
			String txnStatus ="", tfPin = "", isAcknowledged = "",isPayInvoiced = "",isAComplaintRaised = "";
			
			String benefitResponseCode = "",i2cResponseCode = "",benefitResultStatus = "";
				
			ArrayList txnData = new ArrayList();
			ArrayList txnUpData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			//userData.add("2022-03-10");
			//userData.add("2022-03-10");
			
			try
			{
				txnData  = getTransfastTransactionRecvLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransfastTransactionRecvLists  : ", "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("txnData size :"+txnData.size(), "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						tfPin				= temp[1] == null ? "" : temp[1];
						txnStatus			= temp[2] == null ? "" : temp[2];
						isAcknowledged		= temp[3] == null ? "" : temp[3];
						isPayInvoiced		= temp[4] == null ? "" : temp[4];
						isAComplaintRaised	= temp[5] == null ? "" : temp[5];
						
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log(" tfPin :"+tfPin  +" txnStatus : "+txnStatus + " isAcknowledged :"+isAcknowledged+ " isPayInvoiced : "+isPayInvoiced + " isAComplaintRaised :"+isAComplaintRaised, "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO,groupId);	
					
					
					if("Y".equals(isAcknowledged))
					{
						int updateResult =-1;
						try
						{
							updateResult = updateTransfastInvoiceStatus(groupId, tfPin);
							
						}
						catch(Throwable t)
						{
							Logger.log("ERROR: error in getting  sendCountryData temp  : ", "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL);
						}
						
						Logger.log(" updateResult :"+updateResult , "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO,groupId);	

						//status Paid - success
						
						//if status cancel
					}
				}
			}	
			
			// send transaction status
		/*	userData = new ArrayList();
			
			userData.add(groupId);
			//userData.add("2022-03-10");
			//userData.add("2022-03-10");
			
			try
			{
				txnData  = getTransfastTransactionSendLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransfastTransactionRecvLists  : ", "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL);
			}*/
			
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public int updateTransfastInvoiceStatus(String groupId,String tfPin)
	{
		TransFastIntegrations tfIntegrations = new TransFastIntegrations();
					
		HashMap<String, String> resMap = new HashMap<String, String>();
		
		String statusName = "",statusId = "",apiCallFlag = "";
		ArrayList<String> exrateData = new ArrayList<String>();

		exrateData.add(groupId); //0	
		exrateData.add("-7");//1
		exrateData.add(tfPin);//2
		
		try
		{
			resMap = tfIntegrations.getInvoiceStatus(exrateData);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling getInvoiceStatus for ref no : " , "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
		}
			
		if(null != resMap && resMap.size() > 0)
		{	
			statusName = resMap.get("StatusName") == null ? "" : resMap.get("StatusName");
			statusId =  resMap.get("Status") == null ? "" : resMap.get("Status");	
		}
		
		Logger.log("tfPin :"+tfPin+  " statusId :"+statusId  +" statusName : "+statusName , "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO,groupId);
		
		int updResult = -1;
		
		if(!"".equals(statusId) && !"".equals(statusName))
		{
			// update status responses in transfast transaction details

			ArrayList txnUpData = new ArrayList<>();
			
			txnUpData.add(groupId);//0
			txnUpData.add("-7");//1
			txnUpData.add(tfPin);//2
			txnUpData.add(statusId);//3
			txnUpData.add(statusName);//4
			txnUpData.add("-7");//5
			
			try
			{
				updResult = updateTransfastStatus(txnUpData);//tfcntrl.
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling updateTransfastStatus for tfPin : " + tfPin, "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("updateTransfastStatus : updResult :"+updResult , "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
		}
		
		return updResult;
	}
	
	public int updateTransfastSendStatus(String groupId,String tfPin,String extRefNo,String sendCountryCode)
	{
		TransFastIntegrationsController trfIncntrl = new TransFastIntegrationsController();
		TransFastIntegrations tfIntegrations = new TransFastIntegrations();
					
		String statusName = "",statusId = "",apiCallFlag = "";
		
		HashMap<String, String> resMap1 = new HashMap<String, String>();
		
		try
		{
			resMap1 = tfIntegrations.transfastSendStatusApi(groupId, tfPin, sendCountryCode,"");
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling getInvoiceStatus for ref no : " , "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
		}
			
		if(null != resMap1 && resMap1.size() > 0)
		{	
			statusName = resMap1.get("StatusName") == null ? "" : resMap1.get("StatusName");
			statusId =  resMap1.get("Status") == null ? "" : resMap1.get("Status");	
		}
		
		Logger.log("ExtRefNo : "+ extRefNo+"tfPin :"+tfPin+  " statusId :"+statusId  +" statusName : "+statusName , "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO,groupId);
		
		int updResult = -1;
		
		
		if(!"".equals(statusId) && !"".equals(statusName))
		{
			// update status responses in transfast transaction details
	
			ArrayList txnUpData = new ArrayList<>();
			
			txnUpData.add(groupId);//0
			txnUpData.add("-7");//1
			txnUpData.add(tfPin);//2
			txnUpData.add(extRefNo );//3
			txnUpData.add(statusId);//4
			txnUpData.add(statusName);//5
			txnUpData.add("-7");//6
			
			try
			{
				updResult = trfIncntrl.updateTransfastSendStatus(txnUpData);//tfcntrl.
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling updateTransfastSendStatus for tfPin : " + tfPin, "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("updateTransfastSendStatus : updResult :"+updResult , "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
		}
		
		return updResult;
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
			Logger.log("Error in checkDaemonStatus",  "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastSendRecvStatusUpdateDaemon daemon = new TransfastSendRecvStatusUpdateDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals(((String)grpArr[i]))|| "MAPP".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastSendRecvStatusUpdateDaemon transDeamon = new TransfastSendRecvStatusUpdateDaemon();
					
						transDeamon.callTransfastStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastSendRecvStatusUpdateDaemon.java", "TransfastSendRecvStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
