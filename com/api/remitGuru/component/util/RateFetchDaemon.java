package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;

public class RateFetchDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callFetchRateDaemon(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "RATE_FETCH_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("RATE_FETCH_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "RateFetchDaemon.java", "RateFetchDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("RATE_FETCH_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "RateFetchDaemon.java", "RateFetchDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			TransFastIntegrations transFIntg = new TransFastIntegrations();	
			
			Map<String,String> resultHM = null;
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
			String todayDate = sdf1.format(new Date());
			
			try
			{		
				resultHM  = transFIntg.rateFetchIntegration(groupId,"0",todayDate);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in calling rateFetchIntegration()  ", "RateFetchDaemon.java", "RateFetchDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("rateFetchIntegration response :" + resultHM.get("response") +"on date :"+todayDate,  "RateFetchDaemon.java", "RateFetchDaemon", null, Logger.INFO, groupId);
			
			if(null != resultHM && resultHM.size() > 0)
			{	
			
				GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
				
				TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
				
				String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "",paymentModeId = "",sendAmount = "";
				String resultUrl ="", error = "", status = "",errorText = "";
				
				String receiveModeCode = "";
					
				ArrayList sendCountryData = new ArrayList();
	
				try
				{
					sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "RateFetchDaemon.jsp", "RateFetchDaemon", t, Logger.CRITICAL);
				}
	
				if(sendCountryData != null &&  sendCountryData.size() > 0)
				{
					String [] temp		= (String [])sendCountryData.get(0);
					try
					{
						sendCountryCode		= temp[2] == null ? "" : temp[2];
						sendCurrencyCode	= temp[4] == null ? "" : temp[4];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "RateFetchDaemon.jsp", "RateFetchDaemon", t, Logger.CRITICAL);
					}
				}
							
				ArrayList receivingCounrtyData = new ArrayList();
				try
				{
					receivingCounrtyData  = cntCntrl.getActiveGroupRecvCountryCurrency(groupId,sendCountryCode);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "RateFetchDaemon.java", "RateFetchDaemon", t, Logger.CRITICAL);
				}
				
				if(receivingCounrtyData != null && receivingCounrtyData.size() > 0)
				{
					for(int x = 0; x < receivingCounrtyData.size(); x++)
					{
						String [] temp		= (String [])receivingCounrtyData.get(x);
						
						try
						{
							recvCountryCode		= temp[2]  == null ? "" : temp[2];
							recvCurrencyCode	= temp[4]  == null ? "" : temp[4];
						}
						catch(Throwable t)
						{
							Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "RateFetchDaemon.java", "RateFetchDaemon", t, Logger.CRITICAL);
						}
					
						ArrayList<Double> finalList = new ArrayList<Double>();
						String source = "";
						
						if(resultHM != null && resultHM.size() > 0)
						{
							for(int i=0;i<resultHM.size();i++)
							{
										/*	String forex = map.get("forex"+i);
								
								if(null != forex && !"".equals(forex))
								{	
									if(searchforex.equals(forex))
									{
										String value = map.get("sell"+i);
										
										if(null != value && !"".equals(value))
											finalList.add(Double.parseDouble(""+map.get("sell"+i)));
									}
								}*/
								
								String currencyFrom = resultHM.get("currencyFrom"+i);
								String currencyTo =  resultHM.get("currencyTo"+i);
								
								
								if(null != currencyFrom && !"".equals(currencyFrom) && null != currencyTo && !"".equals(currencyTo))
								{
									if(currencyFrom.equals(sendCurrencyCode) && currencyTo.equals(recvCurrencyCode))
									{
										String value = resultHM.get("exchangeRate"+i);
										source = resultHM.get("source"+i);
										
										if(null != value && !"".equals(value))
											finalList.add(Double.parseDouble(""+value));
									}
								}
							}
							
							if(null != finalList && finalList.size() > 0)
							{	
								Double max = Collections.max(finalList);
								
								ArrayList rateData = new ArrayList<>();
								
								rateData.add(groupId);
								rateData.add(sendCountryCode);
								rateData.add(sendCurrencyCode);
								rateData.add(recvCountryCode);
								rateData.add(recvCurrencyCode);
								rateData.add(source);
								rateData.add(""+max);
								rateData.add(""+max);
								rateData.add("Y");
								rateData.add("-7");
								rateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
								
								int insertResult	= -1;

								try
								{
									insertResult = transIntCntrl.insertPremonioRate(rateData);
								}
								catch(Throwable t)
								{
									Logger.log("Error in calling insertPremonioRate()", "RateFetchDaemon.java", "RateFetchDaemon", t, Logger.CRITICAL, groupId);
								}
								
								Logger.log("insertResult : "+insertResult+ " recvCountryCode :"+recvCountryCode, "RateFetchDaemon.java", "RateFetchDaemon", null, Logger.INFO, groupId);
							}
						}
					}	
				}
			}	
						
		}
		else
		{
			Logger.log("rateFetchIntegration Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "RateFetchDaemon.java", "RateFetchDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "RateFetchDaemon.java", "RateFetchDaemon", t, Logger.CRITICAL, groupId);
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
		RateFetchDaemon daemon = new RateFetchDaemon();
		daemon.processDaemon();
	}
	
	public void processDaemon()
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "RateFetchDaemon.java", "RateFetchDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						RateFetchDaemon rateFetchDaemon = new RateFetchDaemon();
					
						rateFetchDaemon.callFetchRateDaemon((String)grpArr[i]);
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "RateFetchDaemon.java", "RateFetchDaemon", t, Logger.CRITICAL);
		}
	}
}
