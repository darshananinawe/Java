package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;

public class ProcessVerifiedTransactionDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public ArrayList getTransactionList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append("SELECT					");
		query.append("		a.rgtn,				");// 0
		query.append("		a.sendUserId		");// 1
		query.append("FROM						");
		query.append("		Transactions a,				");
		query.append("		TransactionStatusDetails b	");
		query.append("WHERE						");
		query.append("		a.rgtn = b.rgtn		");
		query.append("AND	a.sendGroupId = ?	");
		query.append("AND	b.statusCode in ('908')	");
		query.append("AND	b.recordStatus = 'A' ");
		
		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + ": params : "+params+ ": result : "+result.size(), "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", t, Logger.CRITICAL,groupId);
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
			daemonResult = checkDaemonStatus(groupId, "PROCESS_VERI_TRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("PROCESS_VERI_TRANSACTION () >> Exception in checking Daemon Status groupId : "+groupId, "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("PROCESS_VERI_TRANSACTION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData  = getTransactionList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionList()  ", "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionList txnData size : "+txnData.size() +" for groupid :"+ groupId, "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendUserId ="";
						
						rgtn 				= temp[0] == null ? "" : temp[0];
						sendUserId 			= temp[1] == null ? "" : temp[1];
						
						RGUserController  rgUserCntrl = new RGUserController();
						ArrayList userData   = new ArrayList();
						
						try
						{
							userData = rgUserCntrl.getSenderKYCDetails(groupId,sendUserId);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getSenderKYCDetails " ,  "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", t, Logger.CRITICAL,groupId);
						}
						
						if(userData != null && userData.size() > 0)	
						{
							String[] temp1 = (String[]) userData.get(0);
							
							String verificationStatus = temp1[23] == null ? "" : temp1[23];
							String fircoTrustStatus   = temp1[20] == null ? "" : temp1[20];
							
							Logger.log("verificationStatus :"+verificationStatus+": fircoTrustStatus :"+fircoTrustStatus+": for rgtn :"+rgtn , "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", null, Logger.INFO, groupId);
						
							if("PENDING".equals(verificationStatus) || "SUCCESS".equals(verificationStatus))
							{
								if("Y".equals(fircoTrustStatus))
								{
									StringBuffer updQry		        = new StringBuffer();
									int insertResult		        = -1;
									ArrayList<Object> params        = new ArrayList<Object>();
									ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
									String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
	
									updQry.append(" UPDATE  TransactionStatusDetails SET ");						
									updQry.append("		statusCode			= '202',	");
									updQry.append("		authorizedBy		= ? ,		");
									updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
									updQry.append("		updatedBy			= ? ,		");
									updQry.append("		updatedDate			= " + currentdatetime + ",");
									updQry.append("		recordStatus		= 'A' 		");
									updQry.append("	WHERE 								");
									updQry.append("		rgtn				= ?			");
	
									params.add("SYSTEM");
									paramTypes.add(0);
									params.add("SYSTEM");
									paramTypes.add(0);
									params.add(rgtn);
									paramTypes.add(0);
									
									try 
									{
										insertResult = repository.executeQuery(updQry, params, paramTypes,groupId);
										
										Logger.log(" Update transaction to 202 : " + updQry + ": params : " + params + ": result : " + insertResult, "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", null, Logger.INFO,groupId);			
									}
									catch(Throwable t) 
									{
										Logger.log("Update transaction to 202 ", "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", t, Logger.CRITICAL,groupId);
									}
								}
								else if("R".equals(fircoTrustStatus))
								{
									StringBuffer updQry		        = new StringBuffer();
									int insertResult		        = -1;
									ArrayList<Object> params        = new ArrayList<Object>();
									ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
									String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
	
									updQry.append(" UPDATE  TransactionStatusDetails SET ");						
									updQry.append("		statusCode			= '306',	");
									updQry.append("		authorizedBy		= ? ,		");
									updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
									updQry.append("		updatedBy			= ? ,		");
									updQry.append("		updatedDate			= " + currentdatetime + ",");
									updQry.append("		recordStatus		= 'A' 		");
									updQry.append("	WHERE 								");
									updQry.append("		rgtn				= ?			");
	
									params.add("SYSTEM");
									paramTypes.add(0);
									params.add("SYSTEM");
									paramTypes.add(0);
									params.add(rgtn);
									paramTypes.add(0);
									
									try 
									{
										insertResult = repository.executeQuery(updQry, params, paramTypes,groupId);
										
										Logger.log(" Update transaction to 306 : " + updQry + ": params : " + params + ": result : " + insertResult, "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", null, Logger.INFO,groupId);			
									}
									catch(Throwable t) 
									{
										Logger.log("Update transaction to 306 ", "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", t, Logger.CRITICAL,groupId);
									}
								}	
								else
								{
									Logger.log("Firco trust pending for rgtn :"+rgtn+": fircoTrustStatus :"+fircoTrustStatus+": for rgtn :"+rgtn , "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", null, Logger.INFO, groupId);
								}
							}
							else if("FAIL".equals(verificationStatus))
							{
								StringBuffer updQry		        = new StringBuffer();
								int insertResult		        = -1;
								ArrayList<Object> params        = new ArrayList<Object>();
								ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
								String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

								updQry.append(" UPDATE  TransactionStatusDetails SET ");						
								updQry.append("		statusCode			= '306',	");
								updQry.append("		authorizedBy		= ? ,		");
								updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
								updQry.append("		updatedBy			= ? ,		");
								updQry.append("		updatedDate			= " + currentdatetime + ",");
								updQry.append("		recordStatus		= 'A' 		");
								updQry.append("	WHERE 								");
								updQry.append("		rgtn				= ?			");

								params.add("SYSTEM");
								paramTypes.add(0);
								params.add("SYSTEM");
								paramTypes.add(0);
								params.add(rgtn);
								paramTypes.add(0);
								
								try 
								{
									insertResult = repository.executeQuery(updQry, params, paramTypes,groupId);
									
									Logger.log(" Update transaction to 306 : " + updQry + ": params : " + params + ": result : " + insertResult, "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", null, Logger.INFO,groupId);			
								}
								catch(Throwable t) 
								{
									Logger.log("Update transaction to 306 ", "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", t, Logger.CRITICAL,groupId);
								}
							}
							else
							{
								Logger.log("verification pending rgtn :"+rgtn , "ProcessVerifiedTransactionDaemon.java", "ProcessVerifiedTransactionDaemon", null, Logger.INFO, groupId);
							}
						}
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in ProcessVerifiedTransactionDaemon()  ", "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", e, Logger.CRITICAL, groupId);
				}	
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check ProcessVerifiedTransactionDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "ProcessVerifiedTransactionDaemon.java","ProcessVerifiedTransactionDaemon", t, Logger.CRITICAL, groupId);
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
