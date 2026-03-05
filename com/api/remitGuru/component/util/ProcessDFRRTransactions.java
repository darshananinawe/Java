package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class ProcessDFRRTransactions {
	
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
		query.append("		a.sendAmount	,			");//3
		query.append("		a.sendModeCode,				");//4
		query.append("		a.programCode				");//5
		query.append(" FROM								");  
		query.append("		transactions a  ,			");  
		query.append("		transactionstatusdetails b  "); 
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		query.append(" AND a.sendGroupId = ? 			");	
		query.append(" AND b.statuscode = '111' 		");	
		query.append(" AND a.sendmodecode in ('ACH','CIP') ");	
		query.append(" AND a.programcode in ('FEREXP','FER') 	");	

		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "ProcessDFRRTransactions.java","ProcessDFRRTransactions", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "ProcessDFRRTransactions.java","ProcessDFRRTransactions", t, Logger.CRITICAL,groupId);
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
			daemonResult = checkDaemonStatus(groupId, "PROCESS_DFRR_TRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("PROCESS_DFRR_TRANSACTION() >> Exception in checking Daemon Status groupId : "+groupId, "ProcessDFRRTransactions.java","ProcessDFRRTransactions", e, Logger.CRITICAL, groupId);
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

		Logger.log("PROCESS_DFRR_TRANSACTION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ProcessDFRRTransactions.java","ProcessDFRRTransactions", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData  = getTransactionList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionDtls()  ", "ProcessDFRRTransactions.java","ProcessDFRRTransactions", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionDtls txnData size : "+txnData.size() +" for groupid :"+ groupId, "ProcessDFRRTransactions.java","ProcessDFRRTransactions", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendAmount = "",  sendCountryCode = "", sendModeCode = "", programCode = "", fircoResult = "";
						
						rgtn 				= temp[0] == null ? "" : temp[0];
						sendAmount 			= temp[3] == null ? "" : temp[3];
						sendCountryCode 	= temp[2] == null ? "" : temp[2];
						sendModeCode 		= temp[4] == null ? "" : temp[4];
						programCode 		= temp[5] == null ? "" : temp[5];
						
						if("CIP".equals(sendModeCode) && "FER".equals(programCode))
						{
							int updDisbStatusResult = -1; String toSatatus = "180";

							updDisbStatusResult = updateTxnStatus(groupId,rgtn,toSatatus);
							
							Logger.log("updateTxnStatus updDisbStatusResult :"+updDisbStatusResult, "ProcessDFRRTransactions.java", "ProcessDFRRTransactions", null, Logger.INFO, groupId);
						
						}
						else
						{
							try
							{
								HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
								FircosoftContinuityWrite fircCntWrite = new FircosoftContinuityWrite();
								rgtnKycStatusMap = fircCntWrite.sendToFircosoft_KYC(groupId, rgtn,"POST");
								Logger.log("Send to Firco Continuty Result :" + rgtnKycStatusMap+": for groupId : "+groupId + " rgtn : " + rgtn, "ProcessDFRRTransactions.java", "ProcessDFRRTransactions", null, Logger.INFO, groupId);
								
								fircoResult = "Sent";
							}
							catch(Throwable t)
							{
								fircoResult = "Sent Fail";
								Logger.log("Error in Send to Firco Continuty  groupId :"+groupId+" rgtn : " + rgtn, "ProcessDFRRTransactions.java", "ProcessDFRRTransactions", t, Logger.CRITICAL, groupId);
							}
							
							Logger.log("fircoResult :"+fircoResult+" rgtn : " + rgtn, "ProcessDFRRTransactions.java", "ProcessDFRRTransactions", null, Logger.CRITICAL, groupId);
							}
					}
				}
				catch(Throwable t)
				{
					Logger.log( "4003 Error in ProcessDFRRTransactions  ", "ProcessDFRRTransactions.java","ProcessDFRRTransactions", t, Logger.CRITICAL, groupId);
				}		
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "ProcessDFRRTransactions.java","ProcessDFRRTransactions", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "ProcessDFRRTransactions.java","ProcessDFRRTransactions", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check ProcessDFRRTransactions Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "ProcessDFRRTransactions.java","ProcessDFRRTransactions", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "ProcessDFRRTransactions.java","ProcessDFRRTransactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public int updateTxnStatus(String groupId, String rgtn, String toStatus)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		StringBuffer updQry				= new StringBuffer();
		int result 						= -1;	
		
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		updQry		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		updQry.append(" UPDATE  TransactionStatusDetails SET ");						
		updQry.append("		statusCode			= "+toStatus+",	 ");
		updQry.append("		authorizedBy		= '-7' ,	 ");
		updQry.append("		authorizedDate		= " + currentdatetime + ", ");
		updQry.append("		updatedBy			= '-7'  ,	");
		updQry.append("		updatedDate			= " + currentdatetime + "  ");
		updQry.append("	WHERE 							");
		updQry.append("		rgtn				= ?		");
		updQry.append("	AND	recordStatus		= 'A'	");
		
		params.add(rgtn);
		paramTypes.add(0);
		
		quries.add(updQry.toString());

		paramsList.add(params);
		paramTypesList.add(paramTypes);

		try 
		{
			result = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnStatus", "ProcessDFRRTransactions.java", "ProcessDFRRTransactions", t, Logger.CRITICAL,groupId);
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry          = null;
		}
		
		return result;
	}
}