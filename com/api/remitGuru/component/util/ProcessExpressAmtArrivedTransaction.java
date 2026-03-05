package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.CountryController;

public class ProcessExpressAmtArrivedTransaction {
	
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
		query.append("		a.sendAmount,				");//3
		query.append("		datediff(hour,b.payDate,GETDATE())	");//4
		query.append(" FROM								");  
		query.append("		transactions a  ,			");  
		query.append("		transactionstatusdetails b  "); 
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		query.append(" AND a.sendGroupId = ? 			");	
		query.append(" AND b.statuscode = '203' 		");	
		query.append(" AND a.sendmodecode = 'ACH' 		");	
		query.append(" AND a.programcode = 'FEREXP' 	");	

		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL,groupId);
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
			daemonResult = checkDaemonStatus(groupId, "PROCESS_EXP_TRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("PROCESS_EXP_TRANSACTION() >> Exception in checking Daemon Status groupId : "+groupId, "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", e, Logger.CRITICAL, groupId);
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

		Logger.log("PROCESS_EXP_TRANSACTION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData  = getTransactionList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionDtls()  ", "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getTransactionDtls txnData size : "+txnData.size() +" for groupid :"+ groupId, "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendAmount = "",  sendCountryCode = ""; int payDateDiff= 0;
						
						rgtn 				= temp[0] == null ? "" : temp[0];
						sendAmount 			= temp[3] == null ? "" : temp[3];
						sendCountryCode 	= temp[2] == null ? "" : temp[2];
						payDateDiff 		= Integer.parseInt(temp[4] == null ? "0" : temp[4]);
						
						ArrayList txnDtls =new ArrayList();
						int achVeriCnt = Integer.parseInt(EnvProperties.getPropertyValue("ACH_VERI_COUNT") == null ? "5" : EnvProperties.getPropertyValue("ACH_VERI_COUNT"));
						
						String txnAmtArrivedStatus = "N"; int amtReceviedDay = 0;
						
						txnDtls = checkTxnAmtArrivedStatus(groupId,rgtn);
						
						if(txnDtls != null && txnDtls.size() > 0)
						{
							String [] temp1 = (String[])txnDtls.get(0);
							
							txnAmtArrivedStatus	= temp1[0] == null ? "" : temp1[0];
							amtReceviedDay = Integer.parseInt(temp1[2] == null ? "0" : temp1[2]);
							
							if(null == txnAmtArrivedStatus)
								txnAmtArrivedStatus = "N";
						}
						
						Logger.log("achVeriCnt :" + achVeriCnt + " txnAmtArrivedStatus : " + txnAmtArrivedStatus +  " amtReceviedDay : " + amtReceviedDay + " rgtn :" +  rgtn, "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", null, Logger.INFO, groupId);
						
						if("Y".equals(txnAmtArrivedStatus) && amtReceviedDay >= achVeriCnt)
						{
							if(null != txnDtls && txnDtls.size() > 0)
							{
								try
								{
									ArrayList txnAAData = new ArrayList<String>();
									int resultAmtArrived = -1;
									
									txnAAData.add("-7");	//0
									txnAAData.add(groupId);	//1
									txnAAData.add(rgtn);//2		
									txnAAData.add(sendAmount);//3
									txnAAData.add("A");//4
									txnAAData.add("");//5
									txnAAData.add(sendCountryCode);//6
							
									try
									{
										resultAmtArrived = updateTxnAmtCollectionStatusSTP(txnAAData); //txnReconciliationCntrl
							
										Logger.log("after AmtArrived updateTxnReconMaker resultAmtArrived : " + resultAmtArrived + " : " + groupId + " : " +  rgtn, "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", null, Logger.INFO, groupId);
									}
									catch(Throwable t)
									{
										Logger.log( "4003 Error in txnDisbursementProcess()  ", "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, groupId);
									}
								}
								catch(Throwable t)
								{
									Logger.log( "4003 Error in txnDisbursementProcess()  ", "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, groupId);
								}
							 }
						}
						else if(payDateDiff > achVeriCnt)
						{
							int updResult = updateTxnStatus(groupId,rgtn,"311");
							
							Logger.log("in payDateDiff > achVeriCnt block updResult :"+updResult, "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", null, Logger.CRITICAL, groupId);
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log( "4003 Error in txnDisbursementProcess()  ", "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, groupId);
				}		
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", null, Logger.INFO, groupId);
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check ProcessExpressAmtArrivedTransaction Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "ProcessExpressAmtArrivedTransaction.java","ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}

	public ArrayList checkTxnAmtArrivedStatus(String groupId, String rgtn)
	{    
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		query.append(" SELECT 	amtArrived	,		");
		query.append(" 			amtArrivedDate,		");
		query.append(" 			datediff(hour,b.bookingDate,a.amtArrivedDate) ");
		query.append(" FROM TransactionHoldDtls a , Transactions b	");
		query.append(" WHERE	a.rgtn = b.rgtn		");		
		query.append(" AND a.rgtn	=	?			");		
		
		params.add(rgtn);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query,params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in checkTxnAmtArrivedStatus", "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction.java", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return result;
	}
	
	//need to update it as per amtArrive jsp page
	public int updateTxnAmtCollectionStatusSTP(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 2;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+5)
			{
				int dupResult = -1;
				
				dupResult = getTxnAmtCollectionExist((String)txnData.get(1),(String)txnData.get(x));
				
				if(dupResult == -1)
				{
					insQry		= new StringBuffer();
	
					insQry.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
					insQry.append("		rgtn,					");		
					insQry.append("		amount,					");		
					insQry.append("		status,					");		
					insQry.append("		createdBy,				");	
					insQry.append("		createdDate,			");
					insQry.append("		authorizedBy,			");
					insQry.append("		authorizedDate,			");
					insQry.append("		amtArrivedDate,			");
					insQry.append("		amtArrivedDate_tz,		");
					insQry.append("		refNo,					");
					insQry.append("		payModeType)			");
					insQry.append("	VALUES	(					");
					insQry.append("	?,			"); 
					insQry.append("	?,			"); 
					insQry.append("	?,			"); 
					insQry.append("	?,			");
					insQry.append("	" + currentdatetime + ",  ");
					insQry.append("	?,			");
					insQry.append("	" + currentdatetime + ",  ");
					insQry.append("	" + currentdatetime + ",  ");
					insQry.append("	GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? ,  ");//amtArrivedDate
					insQry.append("	?,			");
					insQry.append("	'PG')		");
	
					quries.add(insQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
						
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					params.add((String)txnData.get(x+1));
					paramTypes.add(0);
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					
					//time zone wise date update
					ArrayList countryInfo = new ArrayList();
					CountryController countryCntrl = new CountryController();
					String timeZone_tz = "India Standard Time";
					String SendCountryCode = (String)txnData.get(x+4);
					
					try
					{
						countryInfo = countryCntrl.getCountryDetails(SendCountryCode,(String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(countryInfo != null && countryInfo.size() > 0)
					{
						String [] temp	= (String [])countryInfo.get(0);			 
						timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
						String timeZone_tz_temp = timeZone_tz;
						
						CurrentThreadRequest.set(attributes -> { 
							attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
						});
					}
					
					if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
						timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
					
					params.add(timeZone_tz);
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));
					paramTypes.add(0);
						
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else
				{
					insQry		= new StringBuffer();

					insQry.append(" UPDATE  TxnAmtCollectionStatusDetails SET	");
					insQry.append("		authorizedBy		= ? ,		");
					insQry.append("		authorizedDate		= " + currentdatetime + ", ");
					insQry.append("		amtArrivedDate		= " + currentdatetime + ",	");
					insQry.append("		amtArrivedDate_tz	= GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ?	");
					insQry.append("	WHERE 								");
					insQry.append("		rgtn				= ?			");
					
					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					//time zone wise date update
					ArrayList countryInfo = new ArrayList();
					CountryController countryCntrl = new CountryController();
					String timeZone_tz = "India Standard Time";
					String SendCountryCode = (String)txnData.get(x+4);
					
					try
					{
						countryInfo = countryCntrl.getCountryDetails(SendCountryCode,(String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(countryInfo != null && countryInfo.size() > 0)
					{
						String [] temp	= (String [])countryInfo.get(0);			 
						timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
						String timeZone_tz_temp = timeZone_tz;
						
						CurrentThreadRequest.set(attributes -> { 
							attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
						});
					}
					
					if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
						timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
					
					params.add(timeZone_tz);
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
						
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		statusCode			= '206',	");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + ", ");
				updQry.append("		authorizedBy		= ? ,		");
				updQry.append("		authorizedDate		= " + currentdatetime + ", ");
				updQry.append("		amtArrived			= ? ,		");
				updQry.append("		amtArrivedDate		= " + currentdatetime + "	");
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	recordStatus		= 'A'		");
				//updQry.append("	AND	statusCode			in ('101','107','105') ");  // 101 for online and 107 for branch

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x+1));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
				
				insertResult = repository.executeBatch2(quries, paramsList, paramTypesList,(String)txnData.get(1));
				
				if(insertResult > 0 )
				{
					for(int x=dataArrayStart; x < txnData.size(); x = x+5)
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)txnData.get(1)); //Group Id
						eh.setRgtn((String)txnData.get(x));
	
						eh.setEventName("MAIL_TXN_STATUS_123");
						eh.raiseEvent();
	
						eh.setEventName("SMS_TXN_STATUS_123");
						eh.raiseEvent();
					}
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in query updateTxnAmtCollectionStatusSTP", "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmtCollectionStatusSTP", "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public int getTxnAmtCollectionExist(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		int recordResult = -1;
		
		query.append(" SELECT rgtn from TxnAmtCollectionStatusDetails where rgtn = ? ");		
		
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(null != result && result.size() >0)
			{
				recordResult = 1;
			}
			else
			{
				recordResult = -1;
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnAmtCollectionExist", "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return recordResult;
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
			Logger.log("Error in updateTxnStatus", "ProcessExpressAmtArrivedTransaction.java", "ProcessExpressAmtArrivedTransaction", t, Logger.CRITICAL,groupId);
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