package com.api.remitGuru.component.util;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.ReceiveModeController;

public class EzRemitIndicativeRateDaemon {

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
	
			//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
			updQry		= new StringBuffer();
	
			updQry.append(" UPDATE  GroupCurrencyRate SET		");
			updQry.append("		conversionRate		= ?,		");
			updQry.append("		PROCESSINGPARTNER	= 'EZREMIT',		");
			updQry.append("		updatedDate			= GETDATE(),	");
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
				
				//Logger.log("quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "GroupCurrencyRate.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRate", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRate", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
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
	
	public int updateEzRemitRateCountryWise(ArrayList procData)
	{
		EzRemitIntegration ezrIntegrations = new EzRemitIntegration();
		String groupId = "",sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "",paymentModeId = "",sendAmount = "";
		String procPartner="EZREMIT";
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
			Logger.log("updateEzRemitRateCountryWise Input Data Blank", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);

		}
		
		String ezrSourceCurrency = EnvProperties.getPropertyValue("EZREMIT_SEND_CURRENCY") == null ? "" : EnvProperties.getPropertyValue("EZREMIT_SEND_CURRENCY");
		String bhdToUsd = EnvProperties.getPropertyValue("EZREMIT_USD_TO_BHD") == null ? "2.65" : EnvProperties.getPropertyValue("EZREMIT_USD_TO_BHD");
		double conversionRate = Double.parseDouble(bhdToUsd);
		
		
		HashMap<String, String> rateResponse = new HashMap<>();
		ArrayList<String> ezRateData = new ArrayList<String>();
		String apiStatus="", ezExRate="", rate="",errorCode="",errorMsg="";
		
		ezRateData.add(groupId);
		ezRateData.add("-7");
		ezRateData.add(recvMode);
		ezRateData.add(sendCurrencyCode); 
		ezRateData.add(recvCountryCode);
		ezRateData.add(recvCurrencyCode);
		
		try
		{
			rateResponse = ezrIntegrations.EzRemitIndicativeRate(ezRateData);
		}
		catch(Throwable t)
		{	
			Logger.log("updateEzRemitRateCountryWise: ERROR  in calling EzRemitGetRate " , "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("updateEzRemitRateCountryWise: EzRemitGetRate Integration rateResponse : "+rateResponse, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
		
		if(null != rateResponse && rateResponse.size() > 0)
		{
			apiStatus 	= rateResponse.get("apiStatus") == null ? ""  : rateResponse.get("apiStatus");
			Logger.log("updateEzRemitRateCountryWise: EzRemitGetRate Integration ApiStatus : "+apiStatus, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);

			if ("S".equalsIgnoreCase(apiStatus))
			{
				
				rate 	= rateResponse.get("rate") == null ? ""  : rateResponse.get("rate");
				
				double dbFxRate = Double.parseDouble(rate) * conversionRate ;
				DecimalFormat format = new DecimalFormat("0.00####");
				ezExRate = format.format(dbFxRate);
				
				Logger.log("updateEzRemitRateCountryWise: EzRemitGetRate Integration Final rate in BHD for mode-"+recvMode+",rate-"+ezExRate, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
			
				if(null != ezExRate && !"".equals(ezExRate))
				{		
					ArrayList groupCurrencyData = new ArrayList();
					
					groupCurrencyData.add(groupId);
					groupCurrencyData.add(sendCountryCode);
					groupCurrencyData.add(sendCurrencyCode);
					groupCurrencyData.add(recvCountryCode);
					groupCurrencyData.add(recvCurrencyCode);
					groupCurrencyData.add(recvMode);
					groupCurrencyData.add(ezExRate);
					
					try
					{					
						rateUpdateResult = modifyCurrencyRateChecker(groupCurrencyData); 
					}
					catch(Throwable t)
					{	
						Logger.log("updateEzRemitRateCountryWise: ERROR  in calling terrapay modifyCurrencyRateChecker " , "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("updateEzRemitRateCountryWise: Rate updated for :"+recvCountryCode+"-"+recvCurrencyCode+":"+ezExRate+":"+recvMode+"="+rateUpdateResult, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("updateEzRemitRateCountryWise: EzRemitIndicativeRateDaemon Integration rateResponse SUCCESS but rate blank-" +recvCountryCode+":"+recvCurrencyCode+":"+recvMode, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
				}
			}
			else
			{
				errorCode 				= rateResponse.get("errorCode") == null ? "" : rateResponse.get("errorCode");
				errorMsg 				= rateResponse.get("errorMessage") == null ? "" : rateResponse.get("errorMessage");
				Logger.log("updateEzRemitRateCountryWise: EzRemitGetRate Integration Response Received but failed : recvcountry-"+recvCountryCode+",recvcurrency-"+recvCurrencyCode+",mode-"+recvMode+",response-"+rateResponse, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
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
			
			//Logger.log(" getCntCurProcessingPartnerDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurProcessingPartnerDtls", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public void callEzRemitIndicativeRateDaemonIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "EZREMIT_INDICATIVE_RATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("EZREMIT_INDICATIVE_RATE_DAEMON() >> Exception in checking Daemon Status groupId : "+groupId, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("EZREMIT_INDICATIVE_RATE_DAEMON () >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			ReceiveModeController recModeCntrl = new ReceiveModeController();
			EzRemitIntegration ezIntegrations = new EzRemitIntegration();

			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "";
			String procPartner="EZREMIT",ezrSourceCurrency="";
				
			ArrayList sendCountryData = new ArrayList();
			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL);
				}
			}
					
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
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL);
			}
			Logger.log("EZREMIT Active Recv Countries Response : "+activeRecvCntResponse, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);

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
						Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL);
					}
					
					//call fee-lookup Integration
					HashMap<String, String> rateResponse = new HashMap<>();
					ArrayList<String> ezrRateData = new ArrayList<String>();
					String apiStatus="",ezrExRate="",rate="",errorCode="",errorMsg="";
					
					ezrRateData.add(groupId);
					ezrRateData.add("-7");
					ezrRateData.add(recvMode);
					ezrRateData.add(sendCurrencyCode);
					ezrRateData.add(recvCountryCode);
					ezrRateData.add(recvCurrencyCode);
					
					try
					{
						rateResponse = ezIntegrations.EzRemitIndicativeRate(ezrRateData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling EzRemitIndicativeRate " , "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("EzRemitIndicativeRate Integration rateResponse : "+rateResponse, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
					
					if(null != rateResponse && rateResponse.size() > 0)
					{
						apiStatus 	= rateResponse.get("apiStatus") == null ? ""  : rateResponse.get("apiStatus");
						Logger.log("EzRemitGetRate Integration ApiStatus : "+apiStatus, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);

						if ("S".equalsIgnoreCase(apiStatus))
						{
							rate= rateResponse.get("rate") == null ? "" : rateResponse.get("rate");
									
							BigDecimal resRate = new BigDecimal(rate).setScale(6, 1);
							
							ezrExRate = ""+resRate;
							
							Logger.log("EzRemitIndicativeRate Integration Final rate for mode-"+recvMode+",rate-"+ezrExRate, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
						
							if(null != ezrExRate && !"".equals(ezrExRate))
							{		
								ArrayList groupCurrencyData = new ArrayList();
								
								groupCurrencyData.add(groupId);
								groupCurrencyData.add(sendCountryCode);
								groupCurrencyData.add(sendCurrencyCode);
								groupCurrencyData.add(recvCountryCode);
								groupCurrencyData.add(recvCurrencyCode);
								groupCurrencyData.add(recvMode);
								groupCurrencyData.add(ezrExRate);
								
								int result	= -1;
								try
								{					
									result = modifyCurrencyRateChecker(groupCurrencyData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling ezremit modifyCurrencyRateChecker " , "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("Rate updated for :"+recvCountryCode+"-"+recvCurrencyCode+":"+ezrExRate+":"+recvMode+"="+result, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
							}
							else
							{
								Logger.log("EzRemitIndicativeRateDaemon Integration rateResponse SUCCESS but rate blank-" +recvCountryCode+":"+recvCurrencyCode+":"+recvMode, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
							}
						}
						else
						{
							errorCode 				= rateResponse.get("errorCode") == null ? "" : rateResponse.get("errorCode");
							errorMsg 				= rateResponse.get("errorMessage") == null ? "" : rateResponse.get("errorMessage");
							Logger.log("EzRemitIndicativeRate Integration Response Received but failed : recvcountry-"+recvCountryCode+",recvcurrency-"+recvCurrencyCode+",mode-"+recvMode+",errorCode-"+errorCode+",errorMessage-"+errorMsg, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.CRITICAL,groupId);
						}
					}
					else
					{
						Logger.log("EzRemitIndicativeRateDaemon Integration rateResponse BLANK:" +recvCountryCode+":"+recvCurrencyCode+":"+recvMode, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
					}
				}
			}
			else
			{
				Logger.log("EzRemitIndicativeRateDaemon No Active Corridor to " +procPartner, "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO,groupId);
			}
		}
		else
		{
			Logger.log("EzRemitIndicativeRateDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "EzRemitIndicativeRateDaemon.java", "EzRemitIndicativeRateDaemon", t, Logger.CRITICAL, groupId);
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
		EzRemitIndicativeRateDaemon daemon = new EzRemitIndicativeRateDaemon();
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
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "EzRemitIndicativeRateDaemon.java","EzRemitIndicativeRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						EzRemitIndicativeRateDaemon mgRateDaemon = new EzRemitIndicativeRateDaemon();
					
						mgRateDaemon.callEzRemitIndicativeRateDaemonIntegration((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "EzRemitIndicativeRateDaemon.java","EzRemitIndicativeRateDaemon", t, Logger.CRITICAL);
		}
	}
}
