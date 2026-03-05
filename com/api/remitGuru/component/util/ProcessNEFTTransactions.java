package com.api.remitGuru.component.util;

import java.util.ArrayList;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class ProcessNEFTTransactions {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public ArrayList getTransactionList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		String neftCoolingDay =  EnvProperties.getPropertyValue("NEFT_COOLING_DAY") == null ? "7" : EnvProperties.getPropertyValue("NEFT_COOLING_DAY");
		
		query.append(" SELECT							");					
		query.append("		a.rgtn,						");
		query.append("		a.sendUserId				");
		query.append(" FROM								");  
		query.append("		transactions a  ,			");  
		query.append("		transactionstatusdetails b  "); 
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		query.append(" AND a.sendGroupId = ? 			");	
		query.append(" AND b.statuscode = '218' 		");	
		query.append(" AND b.mandateType = 'NEFT' 		");	
		query.append(" AND b.updatedDate < DateADD(day, -"+neftCoolingDay+", CURRENT_TIMESTAMP) 		");	
		
		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "ProcessNEFTTransactions.java","ProcessNEFTTransactions", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "ProcessNEFTTransactions.java","ProcessNEFTTransactions", t, Logger.CRITICAL,groupId);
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
			daemonResult = checkDaemonStatus(groupId, "PROCESS_NEFT_TRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("PROCESS_NEFT_TRANSACTION() >> Exception in checking Daemon Status groupId : "+groupId, "ProcessNEFTTransactions.java","ProcessNEFTTransactions", e, Logger.CRITICAL, groupId);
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

		Logger.log("PROCESS_NEFT_TRANSACTION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ProcessNEFTTransactions.java","ProcessNEFTTransactions", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
		
			try
			{
				txnData  = getTransactionList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionDtls()  ", "ProcessNEFTTransactions.java","ProcessNEFTTransactions", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionDtls txnData size : "+txnData.size() +" for groupid :"+ groupId, "ProcessNEFTTransactions.java","ProcessNEFTTransactions", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendUserId ="", updatedBy = "-7", updatedUlid = "-33", disbStatus = "S", cdciDisbStatus = "P";
						String toStatusCode = "203";
						
						rgtn 				= temp[0] == null ? "" : temp[0];
						sendUserId 			= temp[1] == null ? "" : temp[1];
						
						try
						{
							ArrayList disbStatusData = new ArrayList();
							disbStatusData.add(groupId);
							disbStatusData.add(rgtn);
							disbStatusData.add(toStatusCode);
							disbStatusData.add(updatedBy);
							disbStatusData.add(updatedUlid);
							disbStatusData.add(disbStatus);
							//disbStatusData.add(cdciDisbStatus);
							
							int updDisbStatusResult = updateTransactionStatus(disbStatusData);
							
							Logger.log("updateTransactionStatus - updDisbStatusResult :"+updDisbStatusResult+":disbStatusData:"+disbStatusData, "ProcessNEFTTransactions.java","ProcessNEFTTransactions", null, Logger.INFO, groupId);
							
							if(updDisbStatusResult != -1)
							{
								EventHandler eh = new EventHandler();
								eh.setGroupId(groupId);
								eh.setUserId(sendUserId);
								eh.setRgtn(rgtn);

								eh.setEventName("MAIL_TXN_STATUS_"+toStatusCode);
								eh.raiseEvent();

								eh.setEventName("SMS_TXN_STATUS_"+toStatusCode);
								eh.raiseEvent();
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error while updating disbursement status for rgtn :"+rgtn+": mandateType NEFT : toStatusCode :"+toStatusCode+":", "ProcessNEFTTransactions.java", "ProcessNEFTTransactions", t, Logger.CRITICAL);
						}
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in ProcessNEFTTransactions()  ", "ProcessNEFTTransactions.java","ProcessNEFTTransactions", e, Logger.CRITICAL, groupId);
				}
						
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "ProcessNEFTTransactions.java","ProcessNEFTTransactions", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "ProcessNEFTTransactions.java","ProcessNEFTTransactions", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check ProcessNEFTTransactions Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "ProcessNEFTTransactions.java","ProcessNEFTTransactions", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "ProcessNEFTTransactions.java","ProcessNEFTTransactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public int updateTransactionStatus(ArrayList txnInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnInfo.get(0));
		
		try
		{
			updQry		= new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn	IN	("+ ((String)txnInfo.get(1)) +")	");
			updQry.append(" AND	recordStatus  = 'U'				");

			quries.add(updQry.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
			updQry.append("		   statusCode = ?,			");
			updQry.append("		   updatedBy	= ? ,		");
			updQry.append("		   updatedUlId	= ? ,		");
			
			if("203".equals((String)txnInfo.get(2)))
				updQry.append("		   payDate		= " + currentdatetime + ",	"); 
			
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	"); 


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));//statusCode
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TxnDisbursmentStatus	SET	"); 
			updQry.append("		   disbStatus	= ?,			"); 
			updQry.append("		   updatedBy	= ? ,			"); 
			updQry.append("		   updatedUlId	= ? ,			");
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE								");
			updQry.append(" 	rgtn IN	("+ (((String)txnInfo.get(1))) +")	");
			
			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(5));//disbStatus
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			
			Logger.log("updateTransactionStatus :"+quries+": paramsList :"+paramsList+":", "ProcessNEFTTransactions.java", "ProcessNEFTTransactions", null, Logger.INFO, (String)txnInfo.get(0));

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionStatus", "ProcessNEFTTransactions.java", "ProcessNEFTTransactions", null, Logger.INFO, (String)txnInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "ProcessNEFTTransactions.java", "ProcessNEFTTransactions", t, Logger.CRITICAL, (String)txnInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
}
