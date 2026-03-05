package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.ReceiveModeController;

public class UsiMoneyRateDaemon {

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
			delQry.append("	AND	recvMode			= ?			");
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
	
			//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
			updQry		= new StringBuffer();
	
			updQry.append(" UPDATE  GroupCurrencyRate SET		");
			updQry.append("		conversionRate		= ?,		");
			updQry.append("		PROCESSINGPARTNER	= 'USIMONEY',		");
			updQry.append("		updatedDate		= GETDATE(),	");
			updQry.append("		updatedBy		= '-7'			");
			updQry.append("	WHERE 								");
			updQry.append("		groupId 			= ?			");
			updQry.append("	AND	sendCountryCode 	= ?			");
			updQry.append("	AND	sendCurrencyCode	= ?			");
			updQry.append("	AND	recvCountryCode		= ?			");
			updQry.append("	AND	recvCurrencyCode	= ?			");
			updQry.append("	AND	recvMode			= ?			");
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
				
				//Logger.log("quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "GroupCurrencyRate.java", "UsiMoneyRateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRate", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRate", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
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
	
	public int updateUsiMoneyRateCountryWise(ArrayList procData)
	{
		UsiMoneyIntegration usiIntegrations = new UsiMoneyIntegration();
		String groupId = "",sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "",paymentModeId = "",sendAmount = "";
		String procPartner="USIMONEY";
		int rateUpdateResult	= -1;
		
		if (null !=procData && procData.size()>0)
		{
			groupId 			= (String)procData.get(0);
			sendCountryCode		= (String)procData.get(1);
			sendCurrencyCode	= (String)procData.get(2);
			recvCountryCode		= (String)procData.get(3);
			recvCurrencyCode	= (String)procData.get(4);
			recvMode 			= (String)procData.get(5);
		}
		else
		{
			Logger.log("updateUsiMoneyRateCountryWise Input Data Blank", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);

		}
		
		String usiMoneySourceCurrency = EnvProperties.getPropertyValue("USIMONEY_SEND_CURRENCY") == null ? "" : EnvProperties.getPropertyValue("USIMONEY_SEND_CURRENCY");
		String bhdToUsd = EnvProperties.getPropertyValue("USIMONEY_USD_TO_BHD") == null ? "2.65" : EnvProperties.getPropertyValue("USIMONEY_USD_TO_BHD");
		double conversionRate = Double.parseDouble(bhdToUsd);
		
		
		HashMap<String, String> rateResponse = new HashMap<>();
		ArrayList<String> mgRateData = new ArrayList<String>();
		String apiStatus="", mgExRate="", rate="";
		
		mgRateData.add(groupId);
		mgRateData.add("-7");
		mgRateData.add(sendCountryCode);
		mgRateData.add(usiMoneySourceCurrency); //usimoney set source currency
		mgRateData.add(recvCountryCode);
		mgRateData.add(recvCurrencyCode);
		
		try
		{
			rateResponse = usiIntegrations.usiMoneyGetRate(mgRateData);
		}
		catch(Throwable t)
		{	
			Logger.log("updateUsiMoneyRateCountryWise: ERROR  in calling usiMoneyGetRate " , "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("updateUsiMoneyRateCountryWise: usiMoneyGetRate Integration rateResponse : "+rateResponse, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
		
		if(null != rateResponse && rateResponse.size() > 0)
		{
			apiStatus 	= rateResponse.get("apiStatus") == null ? ""  : rateResponse.get("apiStatus");
			Logger.log("updateUsiMoneyRateCountryWise: usiMoneyGetRate Integration ApiStatus : "+apiStatus, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);

			if ("SUCCESS".equalsIgnoreCase(apiStatus))
			{
				if("DC".equalsIgnoreCase(recvMode))
				{
					rate 	= rateResponse.get("account") == null ? ""  : rateResponse.get("account");
				}
				else if("MW".equalsIgnoreCase(recvMode))
				{
					rate 	= rateResponse.get("mobile_transfer") == null ? ""  : rateResponse.get("mobile_transfer");
				}
				else if("CP".equalsIgnoreCase(recvMode))
				{
					rate 	= rateResponse.get("cash_collection") == null ? ""  : rateResponse.get("cash_collection");
				}
				
				double dbFxRate = Double.parseDouble(rate) * conversionRate ;
				DecimalFormat format = new DecimalFormat("0.00####");
				mgExRate = format.format(dbFxRate);
				
				Logger.log("updateUsiMoneyRateCountryWise: usiMoneyGetRate Integration Final rate in BHD for mode-"+recvMode+",rate-"+mgExRate, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
			
				if(null != mgExRate && !"".equals(mgExRate))
				{		
					ArrayList groupCurrencyData = new ArrayList();
					
					groupCurrencyData.add(groupId);
					groupCurrencyData.add(sendCountryCode);
					groupCurrencyData.add(sendCurrencyCode);
					groupCurrencyData.add(recvCountryCode);
					groupCurrencyData.add(recvCurrencyCode);
					groupCurrencyData.add(recvMode);
					groupCurrencyData.add(mgExRate);
					
					try
					{					
						rateUpdateResult = modifyCurrencyRateChecker(groupCurrencyData); 
					}
					catch(Throwable t)
					{	
						Logger.log("updateUsiMoneyRateCountryWise: ERROR  in calling terrapay modifyCurrencyRateChecker " , "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("updateUsiMoneyRateCountryWise: Rate updated for :"+recvCountryCode+"-"+recvCurrencyCode+":"+mgExRate+":"+recvMode+"="+rateUpdateResult, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("updateUsiMoneyRateCountryWise: UsiMoneyRateDaemon Integration rateResponse SUCCESS but rate blank-" +recvCountryCode+":"+recvCurrencyCode+":"+recvMode, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
				}
			}
			else
			{
				Logger.log("updateUsiMoneyRateCountryWise: usiMoneyGetRate Integration Response Received but failed : recvcountry-"+recvCountryCode+",recvcurrency-"+recvCurrencyCode+",mode-"+recvMode+",response-"+rateResponse, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
			}
		}
		
		return rateUpdateResult;
	}
	
	public ArrayList getCntCurModeDtlsFromProcessingPartner(ArrayList cntCurDtls)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result  = new ArrayList();		
		/*
		query.append(" SELECT									");
		query.append(" 		groupId,							");//0
		query.append(" 		countryCode,						");//1		
		query.append(" 		currencyCode,						");//2
		query.append(" 		recvMode,							");//3
		query.append(" 		procPartner, 						");//4
		query.append("		isActive							");//5
		query.append(" FROM 									");
		query.append(" 		GrpCntCurProcPartner  				");
		query.append(" WHERE 									");
		query.append("  	 groupId = ?						");
		query.append(" AND	isActive	= 'Y'					");
		query.append(" AND	procPartner	= ?						");
		*/
		
		query.append(" SELECT DISTINCT									");					
		query.append(" 				a.groupId,							");
		query.append(" 				a.recvcountryCode,					");
		query.append(" 				a.recvcurrencyCode,					");
		query.append(" 				e.recvMode,							");
		query.append(" 		 		b.groupName,						");						
		query.append(" 		 		c.country, 							");						
		query.append(" 		 		d.currency, 						");						
		query.append(" 				a.isActive,							");						
		query.append(" 				c.displayOrder						");
		query.append(" 		 FROM 										");						
		query.append(" 		 		GrpCntCurRecvCntCur a,				"); 				
		query.append(" 		 		GroupMaster b,						"); 						
		query.append(" 		 		Country c,							");						
		query.append(" 		 		Currency d,							");
		query.append(" 				GrpCntCurProcPartner e				");			
		query.append(" 		 WHERE 										");		
		query.append(" 		 		a.groupId = b.groupId 				");
		query.append(" 		 AND	a.groupId = e.groupId				");				
		query.append(" 		 AND	a.recvcountryCode = c.countryCode	");	
		query.append(" 		 AND	a.recvcurrencyCode = d.currencyCode	");
		query.append(" 		 AND	a.recvcountryCode = e.countryCode	");	
		query.append(" 		 AND	a.recvcurrencyCode = e.currencyCode	");			 
		query.append(" 		 AND	a.isActive = 'Y'					");				
		query.append(" 		 AND	c.isActive = 'Y'					");
		query.append(" 		 AND	e.isActive = 'Y'					");		 
		query.append(" 		 AND	a.groupId = ?						");					
		query.append(" 		 AND	a.sendCountryCode = ?				");
		query.append(" 		 AND	e.procPartner	= ?					");			 
		query.append(" 		 ORDER BY c.displayOrder 					");
		
		params.add((String)cntCurDtls.get(0)); //groupid
		paramTypes.add(0);
		params.add((String)cntCurDtls.get(1)); //countrycode
		paramTypes.add(0);
		params.add((String)cntCurDtls.get(2)); //procPartner
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)cntCurDtls.get(0));
			
			//Logger.log(" getCntCurProcessingPartnerDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurProcessingPartnerDtls", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public void callUsiMoneyRateIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "USIMONEY_RATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("USIMONEY_RATE_DAEMON() >> Exception in checking Daemon Status groupId : "+groupId, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("USIMONEY_RATE_DAEMON () >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			ReceiveModeController recModeCntrl = new ReceiveModeController();
			UsiMoneyIntegration mgIntegrations = new UsiMoneyIntegration();

			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "";
			String procPartner="USIMONEY",usiMoneySourceCurrency="";
				
			ArrayList sendCountryData = new ArrayList();
			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL);
				}
			}
			
			usiMoneySourceCurrency = EnvProperties.getPropertyValue("USIMONEY_SEND_CURRENCY") == null ? "" : EnvProperties.getPropertyValue("USIMONEY_SEND_CURRENCY");
			String bhdToUsd = EnvProperties.getPropertyValue("USIMONEY_USD_TO_BHD") == null ? "2.65" : EnvProperties.getPropertyValue("USIMONEY_USD_TO_BHD");
			BigDecimal conversionRate = new BigDecimal(bhdToUsd).setScale(4, 1);
			//double conversionRate = Double.parseDouble(bhdToUsd);
					
			ArrayList activeRecvCntResponse= new ArrayList();
			ArrayList activeRecvCntRequest = new ArrayList();
			activeRecvCntRequest.add(groupId);
			activeRecvCntRequest.add(sendCountryCode);
			activeRecvCntRequest.add(procPartner);
			
			try
			{
				activeRecvCntResponse  = getCntCurModeDtlsFromProcessingPartner(activeRecvCntRequest);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL);
			}
			Logger.log("USIMONEY Active Recv Countries Response : "+activeRecvCntResponse, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);

			if(null!=activeRecvCntResponse && activeRecvCntResponse.size()>0)
			{
				for(int x = 0; x < activeRecvCntResponse.size(); x++)
				{
					String [] temp		= (String [])activeRecvCntResponse.get(x);
					try
					{
						recvCountryCode		= temp[1]  == null ? "" : temp[1];
						recvCurrencyCode	= temp[2]  == null ? "" : temp[2];
						recvMode 			= temp[3]  == null ? "" : temp[3];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL);
					}
					
					//call fee-lookup Integration
					HashMap<String, String> rateResponse = new HashMap<>();
					ArrayList<String> mgRateData = new ArrayList<String>();
					String apiStatus="",mgExRate="",rate="";
					
					mgRateData.add(groupId);
					mgRateData.add("-7");
					mgRateData.add(sendCountryCode);
					mgRateData.add(usiMoneySourceCurrency); //usimoney set source currency
					mgRateData.add(recvCountryCode);
					mgRateData.add(recvCurrencyCode);
					
					try
					{
						rateResponse = mgIntegrations.usiMoneyGetRate(mgRateData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling usiMoneyGetRate " , "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("usiMoneyGetRate Integration rateResponse : "+rateResponse, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
					
					if(null != rateResponse && rateResponse.size() > 0)
					{
						apiStatus 	= rateResponse.get("apiStatus") == null ? ""  : rateResponse.get("apiStatus");
						Logger.log("usiMoneyGetRate Integration ApiStatus : "+apiStatus, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);

						if ("SUCCESS".equalsIgnoreCase(apiStatus))
						{
							if("DC".equalsIgnoreCase(recvMode))
							{
								rate 	= rateResponse.get("account") == null ? ""  : rateResponse.get("account");
							}
							else if("MW".equalsIgnoreCase(recvMode))
							{
								rate 	= rateResponse.get("mobile_transfer") == null ? ""  : rateResponse.get("mobile_transfer");
							}
							else if("CP".equalsIgnoreCase(recvMode))
							{
								rate 	= rateResponse.get("cash_collection") == null ? ""  : rateResponse.get("cash_collection");
							}
							
							BigDecimal resRate = new BigDecimal(rate).setScale(6, 1);
							
							BigDecimal dbFxRate = conversionRate.multiply(resRate).setScale(6, 1);

							mgExRate = ""+dbFxRate;
							
							Logger.log("usiMoneyGetRate Integration Final rate in BHD for mode-"+recvMode+",rate-"+mgExRate, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
						
							if(null != mgExRate && !"".equals(mgExRate))
							{		
								ArrayList groupCurrencyData = new ArrayList();
								
								groupCurrencyData.add(groupId);
								groupCurrencyData.add(sendCountryCode);
								groupCurrencyData.add(sendCurrencyCode);
								groupCurrencyData.add(recvCountryCode);
								groupCurrencyData.add(recvCurrencyCode);
								groupCurrencyData.add(recvMode);
								groupCurrencyData.add(mgExRate);
								
								int result	= -1;
								try
								{					
									result = modifyCurrencyRateChecker(groupCurrencyData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling terrapay modifyCurrencyRateChecker " , "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("Rate updated for :"+recvCountryCode+"-"+recvCurrencyCode+":"+mgExRate+":"+recvMode+"="+result, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
							}
							else
							{
								Logger.log("UsiMoneyRateDaemon Integration rateResponse SUCCESS but rate blank-" +recvCountryCode+":"+recvCurrencyCode+":"+recvMode, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
							}
						}
						else
						{
							Logger.log("usiMoneyGetRate Integration Response Received but failed : recvcountry-"+recvCountryCode+",recvcurrency-"+recvCurrencyCode+",mode-"+recvMode+",response-"+rateResponse, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
						}
					}
					else
					{
						Logger.log("UsiMoneyRateDaemon Integration rateResponse BLANK:" +recvCountryCode+":"+recvCurrencyCode+":"+recvMode, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
					}
				}
			}
			else
			{
				Logger.log("UsiMoneyRateDaemon No Active Corridor to " +procPartner, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO,groupId);
			}
		}
		else
		{
			Logger.log("UsiMoneyRateDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO, groupId);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "UsiMoneyRateDaemon.java", "UsiMoneyRateDaemon", t, Logger.CRITICAL, groupId);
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
		UsiMoneyRateDaemon daemon = new UsiMoneyRateDaemon();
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
					if("BT".equals(((String)grpArr[i])) || "BPI".equals(((String)grpArr[i])) || "SDD".equals(((String)grpArr[i])) || "MBME".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "UsiMoneyRateDaemon.java","UsiMoneyRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						UsiMoneyRateDaemon mgRateDaemon = new UsiMoneyRateDaemon();
					
						mgRateDaemon.callUsiMoneyRateIntegration((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "UsiMoneyRateDaemon.java","UsiMoneyRateDaemon", t, Logger.CRITICAL);
		}
	}
}
