package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class ProcessNEFTOPSHoldTransactions {
	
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
		query.append(" AND b.statuscode = '213' 		");	
		query.append(" AND b.mandateType = 'NEFT' 		");	

		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", t, Logger.CRITICAL,groupId);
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
			daemonResult = checkDaemonStatus(groupId, "PROCESS_NEFTOPSHOLD_TRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("PROCESS_NEFTOPSHOLD_TRANSACTION() >> Exception in checking Daemon Status groupId : "+groupId, "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", e, Logger.CRITICAL, groupId);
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

		Logger.log("PROCESS_NEFTOPSHOLD_TRANSACTION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData  = getTransactionList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionDtls()  ", "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionDtls txnData size : "+txnData.size() +" for groupid :"+ groupId, "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendUserId ="", sendCountry ="", recvCountry ="", updatedBy = "-7", updatedUlid = "-33", disbStatus = "S", cdciDisbStatus = "P";
						
						rgtn 				= temp[0] == null ? "" : temp[0];
						sendUserId 			= temp[1] == null ? "" : temp[1];
						sendCountry 		= temp[2] == null ? "" : temp[2];
						recvCountry 		= temp[3] == null ? "" : temp[3];
						
						ArrayList OPSNEFTData =new ArrayList();
						DisbUtil2 disb2 = new DisbUtil2();
						//GetOPSHours
						try
						{
				
							OPSNEFTData = getOperationHrs(groupId, sendCountry, recvCountry);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getOperationHrs()  ", "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", t, Logger.CRITICAL, groupId);
						}
						
						if(null != OPSNEFTData && OPSNEFTData.size() > 0)
						{
							try
							{
								Logger.log("Operations hours for rgtn :"+rgtn, "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO, groupId);
							
								ArrayList<String> fileData = new ArrayList<String>();
								//	fileData.add(this.rgtnList);
								fileData.add(rgtn);
								disb2.txnDisbursementProcess(groupId, fileData);
								
								Logger.log("Transaction sent for proccess rgtn :"+rgtn, "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO, groupId);
							}
							catch(Throwable t)
							{
								Logger.log( "4003 Error in txnDisbursementProcess()  ", "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", t, Logger.CRITICAL, groupId);
							}
						}
						else
						{
							Logger.log("This is Non Oprational Hours cannot process Transaction ", "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO, groupId);
						}
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in ProcessNEFTOPSHoldTransactions()  ", "ProcessNEFTTransactions.java","ProcessNEFTTransactions", e, Logger.CRITICAL, groupId);
				}
						
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check ProcessNEFTOPSHoldTransactions Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "ProcessNEFTOPSHoldTransactions.java","ProcessNEFTOPSHoldTransactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public ArrayList getOperationHrs(String groupId,String sendCountry,String recvCountry) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 		 		= new ArrayList();
		
		query.append(" SELECT							");  
		query.append("		OPSStartHrs	,				"); 
		query.append("		OPSEndHrs					"); 
		query.append(" FROM 							"); 
		query.append(" 		TxnDisbOPSHoursMaster		"); 
		query.append(" WHERE 							"); 
		query.append("		CAST(GETDATE() as time)	BETWEEN	OPSStartHrs AND OPSEndHrs");
		query.append(" AND sendcountrycode = ? 			");
		query.append(" AND recvcountrycode = ? 			");
		query.append(" AND isActive 	   = 'Y' 		");
		query.append(" AND groupId 		   = ? 			");
			
		params.add(sendCountry);
		paramTypes.add(0);
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{	
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getOperationHrs", "ProcessNEFTOPSHoldTransactions.java", "ProcessNEFTOPSHoldTransactions", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		
		return result;
	}
}
