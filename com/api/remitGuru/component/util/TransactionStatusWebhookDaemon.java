package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.webapi.service.Transactions;

public class TransactionStatusWebhookDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	String methodName="TransactionStatusWebhookDaemon.java";
	String logname="TransactionStatusWebhookDaemon";
	
	public ArrayList getPendingWebhhokStatusTransaction(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT                                   ");
		query.append("     a.webid,                             "); // 0
		query.append("     a.txnRefNo,                          "); // 1
		query.append("     a.statuscode,                        "); // 2
		query.append("     a.substatuscode,                     "); // 3
		query.append("     a.statusSequence,                    "); // 4
		query.append("     a.payload,                           "); // 5
		query.append("     a.rgtn,                            	"); // 6
		query.append("     a.userId,                            "); // 7
		query.append("     a.retryCount                         "); // 8
		query.append(" FROM groupTransactionWebhookEvent a      ");
		query.append(" WHERE 	a.webhookStatus IN ('P','R')    ");
		query.append(" AND 		a.groupid = ?                 	");
		query.append(" ORDER BY a.createddate                   ");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", methodName, logname, t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateWebhookEventStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	groupTransactionWebhookEvent SET		");
			updQry.append("			webhookStatus				= ? ,		");//3
			updQry.append("			retryCount					= ? ,		");//4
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
				updateResult = -1;
				Logger.log("Error in updateWebhookEventStatus"+updateResult, methodName, logname, t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateWebhookEventStatus"+updateResult, methodName, logname, t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
		
	public void callTransactionStatusWebhook(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "TRANSACTION_STATUS_WEBHOOK");
		}
		catch(Exception e)
		{
			Logger.log("Exception in checking Daemon Status groupId : "+groupId,  methodName, logname, e, Logger.CRITICAL, groupId);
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
		Logger.log("Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  methodName, logname, null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			String statusCode="", subStatusCode="",payload="",txnRefNo="",rgtn="",userId="";
			int retryCount= 0;
			
			//group specfic api integration status , keep S for success and F for Failed. 
			String groupWebhookStatus="";
			
			ArrayList webhookTxnData 	= new ArrayList();
			
			try
			{
				webhookTxnData  = getPendingWebhhokStatusTransaction(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records", methodName, logname, t, Logger.CRITICAL,groupId);
			}
			
			if(webhookTxnData != null &&  webhookTxnData.size() > 0)
			{
				Logger.log("Transaction Size :"+webhookTxnData.size(), methodName, logname, null, Logger.INFO,groupId);	

				for(int x = 0; x < webhookTxnData.size(); x++)
				{	
					String [] temp		= (String [])webhookTxnData.get(x);

					try
					{
						txnRefNo			= temp[1] == null ? "" : temp[1];
						rgtn				= temp[6] == null ? "" : temp[6];
						statusCode			= temp[2] == null ? "" : temp[2];
						subStatusCode		= temp[3] == null ? "" : temp[3];
						payload				= temp[5] == null ? "" : temp[5];
						userId				= temp[7] == null ? "" : temp[7];
						retryCount 			= (temp[8] != null && !temp[8].toString().trim().isEmpty()) ? Integer.parseInt(temp[8].toString().trim()):0;
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading Transactions Records: ", methodName, logname, t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+") rgtn :"+rgtn, methodName, logname, null, Logger.INFO,groupId);	

					if(null !=payload && !"".equalsIgnoreCase(payload))
					{
						//call groupid wise clients endpoint. 
				    	if ("NI".equalsIgnoreCase(groupId))
				    	{
				    		TransFastIntegrations tfInt =new TransFastIntegrations();
				    		HashMap<String,String> respResult = new HashMap<String,String>();
				    		ArrayList reqData = new ArrayList();
				    		
				    		reqData.add(groupId);
				    		reqData.add(userId);
				    		reqData.add(rgtn);
				    		reqData.add(payload);
				    		
				    		try
				    		{
				    			respResult = tfInt.mintStatusUpdate(reqData);		
							}
							catch(Throwable t)
							{	
								Logger.log("mintStatusUpdate" + txnRefNo , "API_Transactions.java", "Transactions", t, Logger.CRITICAL,groupId);
							}
				    		
				    		if (null !=respResult && respResult.size()>0)
				    		{
				    			groupWebhookStatus = respResult.get("status") == null ? "" : respResult.get("status");
				    			Logger.log("groupWebhookStatus:"+groupWebhookStatus , "API_Transactions.java", "Transactions", null, Logger.INFO,groupId);
				    		}
				    	}
				    	
				    	String wehbookEventStatus="";
				    	
				    	if ("S".equalsIgnoreCase(groupWebhookStatus))
				    	{
				    		wehbookEventStatus="S";
				    	}
				    	else 
				    	{
				    		wehbookEventStatus="R"; //retry
				    	}
				    	
				    	// update wehbookEventStatus
				    	
				    	ArrayList txnUpData = new ArrayList();
						int updResult = -1;
						
						txnUpData.add(groupId);				//0
						txnUpData.add(userId);				//1
						txnUpData.add(rgtn);				//2
						txnUpData.add(wehbookEventStatus);	//3
						txnUpData.add(""+retryCount+1);		//4 retry Count
						txnUpData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11

						
						try
						{
							updResult = updateWebhookEventStatus(txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateWebhookEventStatus for rgtn " + rgtn, "HelloPaisaStatusUpdateDaemon.java", "HelloPaisaStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
					}
					else
					{
						Logger.log("Payload Missing " + rgtn, methodName, logname, null, Logger.INFO,groupId);
					}
				}
			}	
		}
		else
		{
			Logger.log(" Daemon Status :" + daemonStatus+":Active :" + daemonIsActive,  methodName, logname, null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  methodName, logname, t, Logger.CRITICAL, groupId);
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
		TransactionStatusWebhookDaemon daemon = new TransactionStatusWebhookDaemon();	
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
					if("NI".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  methodName, logname, null, Logger.INFO,((String)grpArr[i]));
					
						TransactionStatusWebhookDaemon mgDeamon = new TransactionStatusWebhookDaemon();
					
						mgDeamon.callTransactionStatusWebhook((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  methodName, logname, t, Logger.CRITICAL);
		}
	}
}
