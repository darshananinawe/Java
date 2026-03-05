package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCustomerRiskLimitController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;

public class ProcessTransactionDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	

	public ArrayList getTransactionDtls(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT							");					
		query.append("		a.rgtn,						");
		query.append("		a.sendGroupId				");
		query.append(" FROM								");  
		query.append("		transactions a, 			");  
		query.append("		transactionstatusdetails b ");  
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		//query.append("	and a.sendModeCode = 'ACH'  	");		
		query.append("	and ((a.sendModeCode = 'ACH' AND a.programCode = 'FERINST') OR ( a.sendModeCode = 'CIP' AND a.programCode in ('FERCHQ_BR','FERCSH_BR','FERINST_BR')) ) 	");		
		query.append("	and a.sendCountryCode = 'CA'  	");		
		query.append("	and a.sendCurrencyCode = 'CAD'  ");		
		query.append("	and b.statusCode = '107'  		");		
		query.append("	and a.sendGroupId = ? 			");
										 			
		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			Logger.log("getTransactionDtls query : "+query + "\n params : "+params, "ProcessTransactionDaemon.java","ProcessTransactionDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFircoPendingList", "ProcessTransactionDaemon.java","ProcessTransactionDaemon", t, Logger.CRITICAL,groupId);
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
			daemonResult = checkDaemonStatus(groupId, "PROCESS_INST_TRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("PROCESS_TRANSACTION() >> Exception in checking Daemon Status groupId : "+groupId, "ProcessTransactionDaemon.java","ProcessTransactionDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("PROCESS_INST_TRANSACTION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ProcessTransactionDaemon.java","ProcessTransactionDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
			ReceiverController receiverCntrl = new ReceiverController();
			RGUserController   userCntrl 	 = new RGUserController();
			
			try
			{
				txnData  = getTransactionDtls(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionDtls()  ", "ProcessTransactionDaemon.java","ProcessTransactionDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( " getTransactionDtls txnData size : "+txnData.size() +" for groupid :"+ groupId, "ProcessTransactionDaemon.java","ProcessTransactionDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "";
						
						rgtn 			= temp[0] == null ? "" : temp[0];
						
						try 
						{
							com.api.remitGuru.web.controller.ProcessTransactionSTPController ptstp = new com.api.remitGuru.web.controller.ProcessTransactionSTPController();
							ptstp.processTransactionSTP(rgtn, "107", "", "TXN_RECON", groupId);
						} 
						catch (Throwable e) 
						{
							// TODO Auto-generated catch block
							Logger.log( "4003 Error in firco daemon()  ", "ProcessTransactionDaemon.java","ProcessTransactionDaemon", e, Logger.CRITICAL, groupId);
						}
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in firco daemon()  ", "ProcessTransactionDaemon.java","ProcessTransactionDaemon", e, Logger.CRITICAL, groupId);
				}
						
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "ProcessTransactionDaemon.java","ProcessTransactionDaemon", null, Logger.INFO, groupId);
			}
			Logger.log("End Of Deamon  : "+txnData.size(), "ProcessTransactionDaemon.java","ProcessTransactionDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check FircoDeamon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "ProcessTransactionDaemon.java","ProcessTransactionDaemon", null, Logger.INFO, groupId);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "ProcessTransactionDaemon.java", "ProcessTransactionDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "ProcessTransactionDaemon.java","ProcessTransactionDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "ProcessTransactionDaemon.java","ProcessTransactionDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					ProcessTransactionDaemon prTxnDaemon = new ProcessTransactionDaemon();
					
					prTxnDaemon.callProcessTransaction((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "ProcessTransactionDaemon.java","ProcessTransactionDaemon", t, Logger.CRITICAL);
		}
	}
	
}
