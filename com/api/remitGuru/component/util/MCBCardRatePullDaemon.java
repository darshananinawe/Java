package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.SendModeController;

public class MCBCardRatePullDaemon {
	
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
	
			Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
			updQry		= new StringBuffer();
	
			updQry.append(" UPDATE  GroupCurrencyRate SET		");
			updQry.append("		conversionRate		= ?,		");
			updQry.append("		RATECODE			= ?,		");
			updQry.append("		PROCESSINGPARTNER	= 'MASTERCARD',		");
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
			params.add((String)grpCtryCurrencyInfo.get(7));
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
				
				Logger.log("modifyCurrencyRateChecker quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRateChecker", "MCBCardRateDaemon.java", "MCBCardRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRateChecker", "MCBCardRateDaemon.java", "MCBCardRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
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
		
	private void callMCBCardRatePullIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "MCB_CARD_RATE_PULL_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("MCB_Rate() >> Exception in checking Daemon Status groupId : "+groupId, "MCBCardRateDaemon.java", "MCBCardRateDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("mcb_Rate Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			SendModeController sendModeCntrl = new SendModeController();
			 
			HashMap<String, String> resMap = new HashMap<String, String>();

			String sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "";
			String sendModeCode = "", isActive = "", conversionRate = "", resRateId = "";
			
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = sendModeCntrl.getGroupCountryCurrencySendModeList(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "MCBCardRateDaemon.java", "MCBCardRateDaemon", t, Logger.CRITICAL);
			}

			Logger.log("sendCountryData.size() : " + sendCountryData.size(), "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO,groupId);
			
			ArrayList receivingCounrtyData = new ArrayList();
			
			try
			{
				receivingCounrtyData  = cntCntrl.getActiveGroupRecvCountryCurrency(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "MCBCardRateDaemon.java", "MCBCardRateDaemon", t, Logger.CRITICAL);
			}
			
			if(sendCountryData != null && sendCountryData.size() > 0)			
			{
				for(int x = 0; x < sendCountryData.size(); x++)
				{
					String [] temp		= (String [])sendCountryData.get(x);
					
					sendCountryCode		= temp[2] == null ? "" : temp[2];
					sendCurrencyCode	= temp[4] == null ? "" : temp[4];
					sendModeCode		= temp[6] == null ? "" : temp[6];
					isActive			= temp[8] == null ? "" : temp[8];	
								
					if(receivingCounrtyData != null && receivingCounrtyData.size() > 0)
					{
						for(int j = 0; j < receivingCounrtyData.size(); j++)
						{
							String [] temp1		= (String [])receivingCounrtyData.get(j);
							
							try
							{
								recvCountryCode		= temp1[2] == null ? "" : temp1[2];
								recvCurrencyCode	= temp1[4] == null ? "" : temp1[4];
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "MCBCardRateDaemon.java", "MCBCardRateDaemon", t, Logger.CRITICAL);
							}
							
							Logger.log("sendModeCode : " + sendModeCode + "\n isActive : " + isActive, "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO,groupId);
							
							if("CIP".equalsIgnoreCase(sendModeCode) && "Y".equals(isActive))
							{	
								MCBIntegrations mcbIntegrations = new MCBIntegrations();
								Map<String, String> respMap = new HashMap<String, String>();
														
								List cardRateDetails = new ArrayList();
								
								cardRateDetails.add(groupId);
								cardRateDetails.add(sendCurrencyCode);
								cardRateDetails.add(recvCurrencyCode);
								cardRateDetails.add("15");
								
								Logger.log("quoteDetails.size() : " + cardRateDetails.size(), "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO,groupId);
								
								try
								{
									respMap = mcbIntegrations.CardRatePull(cardRateDetails);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling createQuote : " , "MCBCardRateDaemon.java", "MCBCardRateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								if(null != respMap && respMap.size() > -1)
								{
									if("S".equals((String)respMap.get("status") == null ? "" : (String)respMap.get("status")))
									{
										conversionRate 	= (String)respMap.get("conversionRate") == null ? "" : (String)respMap.get("conversionRate");
										resRateId		= (String)respMap.get("resRateId") == null ? "" : (String)respMap.get("resRateId");
									}
								}
								
								Logger.log("rateResponse : " + respMap + "\n conversionRate : " + conversionRate+"resRateId:"+resRateId, "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO,groupId);						
								
								if(null != conversionRate && !"".equals(conversionRate))
								{
									ArrayList groupCurrencyData = new ArrayList();
									
									groupCurrencyData.add(groupId);
									groupCurrencyData.add(sendCountryCode);
									groupCurrencyData.add(sendCurrencyCode);
									groupCurrencyData.add(recvCountryCode);
									groupCurrencyData.add(recvCurrencyCode);
									groupCurrencyData.add(sendModeCode);
									groupCurrencyData.add(conversionRate);
									groupCurrencyData.add(resRateId);
									
									int result	= -1;
		
									try
									{					
										result = modifyCurrencyRateChecker(groupCurrencyData); 
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "MCBCardRateDaemon.java", "MCBCardRateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("rate updated : sendCurrencyCode : " + sendCurrencyCode +  " recvCurrencyCode : " + recvCurrencyCode +  " sendModeCode : " + sendModeCode + " conversionRate : " + conversionRate + " rate updateResult : " + result, "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO,groupId);
								}						
							}	
						}
					}
					else
					{
						Logger.log("No Active data found for receivingCounrtyData for GroupId:" + groupId,  "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO, groupId);
					}
				}
			}
			else
			{
				Logger.log("No Active data found for sendCountryData for GroupId:" + groupId,  "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO, groupId);
			}
		}
		else
		{
			Logger.log("MCB Card Rate Pull Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "MCBCardRateDaemon.java", "MCBCardRateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "MCBCardRateDaemon.java", "MCBCardRateDaemon", t, Logger.CRITICAL, groupId);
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
					if("FDB".equals(((String)grpArr[i])) || "MCPP".equals(((String)grpArr[i])) || "MAPP".equals(((String)grpArr[i]))  || "BCP".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "MCBCardRateDaemon.java","MCBCardRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						MCBCardRatePullDaemon mcbCardRatePullDaemon = new MCBCardRatePullDaemon();
					
						mcbCardRatePullDaemon.callMCBCardRatePullIntegration((String)grpArr[i]);
					}
				}
			}				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "MCBCardRateDaemon.java","MCBCardRateDaemon", t, Logger.CRITICAL);
		}		
	}

}
