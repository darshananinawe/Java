package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class SendToPreFircoDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public ArrayList getTransactionList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT							");					
		query.append("		a.rgtn,						");//0
		query.append("		a.sendUserId,				");//1
		query.append("		a.sendCountryCode,			");//2
		query.append("		a.recvCountryCode			");//3
		query.append(" FROM								");  
		query.append("		transactions a  ,			");  
		query.append("		transactionstatusdetails b  "); 
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		query.append(" AND a.sendGroupId = ? 			");	
		query.append(" AND b.statuscode = '107' 		");
		query.append(" AND a.sendModeCode = 'ACH'		");	
		query.append(" AND a.programCode in ('FER','FEREXP')");	

		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "SendToPreFircoDaemon.java","SendToPreFircoDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "SendToPreFircoDaemon.java","SendToPreFircoDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public void callProcessTransaction(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "SEND_TO_PRE_FIRCO");
		}
		catch(Exception e)
		{
			Logger.log("SEND_TO_PRE_FIRCO () >> Exception in checking Daemon Status groupId : "+groupId, "SendToPreFircoDaemon.java","SendToPreFircoDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("SEND_TO_PRE_FIRCO Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "SendToPreFircoDaemon.java","SendToPreFircoDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData  = getTransactionList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionDtls()  ", "SendToPreFircoDaemon.java","SendToPreFircoDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionDtls txnData size : "+txnData.size() +" for groupid :"+ groupId, "SendToPreFircoDaemon.java","SendToPreFircoDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendUserId ="", sendCountry ="", updatedBy = "-7", updatedUlid = "-33", disbStatus = "S", cdciDisbStatus = "P";
						
						rgtn 				= temp[0] == null ? "" : temp[0];
						String fircoResult = "";
						try
						{
							HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
							FircosoftContinuityWrite fircCntWrite = new FircosoftContinuityWrite();
							rgtnKycStatusMap = fircCntWrite.sendToFircosoft_KYC(groupId, rgtn,"PRE");
							Logger.log("Send to Firco Continuty Result :" + rgtnKycStatusMap+": for groupId : "+groupId + " rgtn : " + rgtn, "SendToPreFircoDaemon.java", "SendToPreFircoDaemon", null, Logger.INFO, groupId);
							
							fircoResult = "Sent";
						}
						catch(Throwable t)
						{
							fircoResult = "Sent Fail";
							Logger.log("Error iSend to Firco Continuty  groupId :"+groupId+" rgtn : " + rgtn, "SendToPreFircoDaemon.java", "SendToPreFircoDaemon", t, Logger.CRITICAL, groupId);
						}
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in SendToPreFircoDaemon()  ", "SendToPreFircoDaemon.java","SendToPreFircoDaemon", e, Logger.CRITICAL, groupId);
				}
						
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "SendToPreFircoDaemon.java","SendToPreFircoDaemon", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "SendToPreFircoDaemon.java","SendToPreFircoDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check SendToPreFircoDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "SendToPreFircoDaemon.java","SendToPreFircoDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "SendToPreFircoDaemon.java","SendToPreFircoDaemon", t, Logger.CRITICAL, groupId);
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