package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.SendModeController;

public class WiseRateDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		int insertResult		                     = -1;		
	
		try
		{
			delQry		= new StringBuffer();
			
			delQry.append(" DELETE FROM  GroupCurrencyRate 		");
			delQry.append("	WHERE 								");
			delQry.append("		groupId 			= ?			");
			delQry.append("	AND	sendCountryCode 	= ?			");
			delQry.append("	AND	sendCurrencyCode	= ?			");
			delQry.append("	AND	recvCountryCode		= ?			");
			delQry.append("	AND	recvCurrencyCode	= ?			");
			delQry.append("	AND	sendModeCode		= ?			");
			delQry.append("	AND	recordStatus		= 'U'		");
	
			quries.add(delQry.toString());
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
	
			params.add((String)grpCtryCurrencyInfo.get(0));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(1));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(2));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(3));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(4));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(5));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
	
			Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
			updQry		= new StringBuffer();
	
			updQry.append(" UPDATE  GroupCurrencyRate SET		");
			updQry.append("		conversionRate		= ?,		");
			updQry.append("		PROCESSINGPARTNER	= 'IFR',	");
			updQry.append("		updatedDate			= GETDATE(),");
			updQry.append("		authorizedDate		= GETDATE()	");
			updQry.append("	WHERE 								");
			updQry.append("		groupId 			= ?			");
			updQry.append("	AND	sendCountryCode 	= ?			");
			updQry.append("	AND	sendCurrencyCode	= ?			");
			updQry.append("	AND	recvCountryCode		= ?			");
			updQry.append("	AND	recvCurrencyCode	= ?			");
			updQry.append("	AND	sendModeCode		= ?			");
			updQry.append("	AND	recordStatus		= 'A'		");
	
			quries.add(updQry.toString());
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
	
			params.add((String)grpCtryCurrencyInfo.get(6));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(0));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(1));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(2));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(3));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(4));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(5));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
	
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(0));
				
				Logger.log("modifyCurrencyRateChecker quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRateChecker", "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRateChecker", "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			delQry          = null;
			updQry          = null;
			quries	        = null;
			params          = null;
			paramTypes      = null;
			paramsList      = null;
			paramTypesList  = null;
		}
	
		return insertResult;
	}
		
	private void callWiseRateIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "WISE_RATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("Transfast_Rate() >> Exception in checking Daemon Status groupId : "+groupId, "WiseRateDaemon.java", "WiseRateDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("Transfast_Rate Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			SendModeController sendModeCntrl = new SendModeController();
			 
			HashMap<String, String> resMap = new HashMap<String, String>();

			String sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "";
						
			sendCountryCode		= "US";
			sendCurrencyCode	= "USD";
			recvCountryCode		= "IN";
			recvCurrencyCode	= "INR";
				
			ArrayList receivingCounrtyData = new ArrayList();
			
			try
			{
				receivingCounrtyData  = cntCntrl.getActiveGroupRecvCountryCurrency(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL);
			}			

			if(receivingCounrtyData != null &&  receivingCounrtyData.size() > 0)
			{
				String [] temp		= (String [])receivingCounrtyData.get(0);
				try
				{
					recvCountryCode		= temp[2]  == null ? "" : temp[2];
					recvCurrencyCode	= temp[4]  == null ? "" : temp[4];					
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: error in getting receivingCounrtyData temp  : ", "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL);
				}
			}						
			
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = sendModeCntrl.getGroupCountryCurrencySendModeList(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL);
			}

			Logger.log("sendCountryData.size() : " + sendCountryData.size(), "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO,groupId);
			
			if(sendCountryData != null && sendCountryData.size() > 0)
			{
				for(int x = 0; x < sendCountryData.size(); x++)
				{
					String [] temp		= (String [])sendCountryData.get(x);
					
					String sendModeCode = "", isActive = "", wiseRate = "";
					
					try
					{
						sendCountryCode		= temp[2] == null ? "" : temp[2];
						sendCurrencyCode	= temp[4] == null ? "" : temp[4];
						sendModeCode		= temp[6] == null ? "" : temp[6];
						isActive			= temp[8] == null ? "" : temp[8];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("sendModeCode : " + sendModeCode + "\n isActive : " + isActive, "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO,groupId);
					
					if("CIP".equalsIgnoreCase(sendModeCode) && "Y".equals(isActive))
					{	
						WiseIntegrations wiseIntegrations = new WiseIntegrations();
						Map<String, String> respMap = new HashMap<String, String>();
												
						ArrayList quoteDetails = new ArrayList();
						
						quoteDetails.add(groupId);
						quoteDetails.add(sendCurrencyCode);
						quoteDetails.add(recvCurrencyCode);
						quoteDetails.add("100");
						
						Logger.log("quoteDetails.size() : " + quoteDetails.size(), "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO,groupId);
						
						try
						{
							respMap = wiseIntegrations.getQuoteDetails(quoteDetails);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling createQuote : " , "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL,groupId);
						}
						
						if(null != respMap && respMap.size() > -1)
						{
							if("S".equals((String)respMap.get("status") == null ? "" : (String)respMap.get("status")))
							{
								wiseRate = (String)respMap.get("conversionRate") == null ? "" : (String)respMap.get("conversionRate");
							}
						}
						
						Logger.log("rateResponse : " + respMap + "\n wiseRate : " + wiseRate, "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO,groupId);						
						
						if(null != wiseRate && !"".equals(wiseRate))
						{
							ArrayList groupCurrencyData = new ArrayList();
							
							groupCurrencyData.add(groupId);
							groupCurrencyData.add(sendCountryCode);
							groupCurrencyData.add(sendCurrencyCode);
							groupCurrencyData.add(recvCountryCode);
							groupCurrencyData.add(recvCurrencyCode);
							groupCurrencyData.add(sendModeCode);
							groupCurrencyData.add(wiseRate);
							
							int result	= -1;

							try
							{					
								result = modifyCurrencyRateChecker(groupCurrencyData); 
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("rate updated : sendCurrencyCode : " + sendCurrencyCode +  " recvCurrencyCode : " + recvCurrencyCode +  " sendModeCode : " + sendModeCode + " wiseRate : " + wiseRate + " rate updateResult : " + result, "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO,groupId);
						}						
					}	
				}
			}
		}
		else
		{
			Logger.log("TransfastRate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "WiseRateDaemon.java", "WiseRateDaemon", null, Logger.INFO, groupId);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "WiseRateDaemon.java", "WiseRateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public void processDeamon() 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					if("IFR".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "WiseRateDaemon.java","WiseRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						WiseRateDaemon wiseRateDaemon = new WiseRateDaemon();
					
						wiseRateDaemon.callWiseRateIntegration((String)grpArr[i]);
					}
				}
			}				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "WiseRateDaemon.java","WiseRateDaemon", t, Logger.CRITICAL);
		}		
	}
}
