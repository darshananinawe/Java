package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class XeoparTxnStatusDeamon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getTransactionStatusDetailsLists(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT				");
		query.append(" d.groupId,			");
		query.append(" a.sendUserId,		");
		query.append(" d.loginId,			");
		query.append(" a.txnRefNo,			");				
		query.append(" a.rgtn,				");			
		query.append(" a.wisetransactiondid	");
		query.append(" FROM					");				
		query.append(" Transactions a,		");		
		query.append(" TransactionStatusDetails b,	");		
		query.append(" status c,			");
		query.append(" usermaster d			");
		query.append(" WHERE				");						
		query.append(" a.rgtn = b.rgtn		");
		query.append(" and a.sendUserId=d.userId	 ");
		query.append(" AND b.statusCode = c.statusCode 	 ");
		query.append(" AND a.sendGroupId = ?	");			
		query.append(" AND b.statusCode = ?	");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateTransactionStatusDetails(String rgtn,String groupid,String statusCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult		        = -1;

		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				");	//0
			updQry.append("		updatedDate=GETDATE(),			");	//1
			updQry.append("		updatedBy='-7'					");	//2
			updQry.append("		where rgtn=?					");	//3
			

			params.add(statusCode);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", null, Logger.INFO, groupid);
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateTransactionStatusDetails Inner : ", "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatusDetails : ", "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", t, Logger.CRITICAL, groupid);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}

		return updateResult;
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
			Logger.log("Error in checkDaemonStatus",  "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public int xrTransactionStatusUpdate(String groupId,String txnStatusCode,String txnUpdatedStatus)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		int retrun=0;
		try
		{
			daemonResult = checkDaemonStatus(groupId, "XR_TXN_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("XR_TXN_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", e, Logger.CRITICAL, groupId);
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

		Logger.log("XR_TXN_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			WiseIntegrations wiseIntegrations=new WiseIntegrations();
						
			HashMap<String, String> resMap = new HashMap<String, String>();
			HashMap<String, String> resGenAccToken=new HashMap<String, String>();
			
			String txnRefNo ="", rgtn = "", sendUserId = "", statusCode = "",loginId = "",wisetransactiondid="";
			
				
			ArrayList txnData = new ArrayList();
			ArrayList txnUpData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			userData.add(txnStatusCode);
			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", t, Logger.CRITICAL);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("txnData size :"+txnData.size(), "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						groupId		= temp[0] == null ? "" : temp[0];
						sendUserId	= temp[1] == null ? "" : temp[1];
						loginId		= temp[2] == null ? "" : temp[2];
						txnRefNo	= temp[3] == null ? "" : temp[3];
						rgtn		= temp[4] == null ? "" : temp[4];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", t, Logger.CRITICAL);
					}
					
					Logger.log("rgtn :"+rgtn+" txnRefNo :"+txnRefNo+  " sendUserId :"+sendUserId  +" loginId : "+loginId + " wisetransactiondid :"+wisetransactiondid, "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", null, Logger.INFO,groupId);	
					
					
					// update status responses in transfast transaction details
					int updResult = -1;
					try
					{
						updResult = updateTransactionStatusDetails(rgtn,groupId,txnUpdatedStatus);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", t, Logger.CRITICAL,groupId);
					}
							
					Logger.log("updateTransactionStatusDetails : updResult :"+updResult , "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", null, Logger.INFO,groupId.toUpperCase());
				}
			}
			
			retrun=1;
		}
		else
		{
			retrun=0;
			Logger.log("updateTransactionStatusDetails Daemon Status :" + daemonStatus+": Is Daemon Active :" + daemonIsActive,  "XeoparTxnStatusDeamon.java", "XeoparTxnStatusDeamon", null, Logger.INFO, groupId);
		}
		return retrun;
	}
	
}
