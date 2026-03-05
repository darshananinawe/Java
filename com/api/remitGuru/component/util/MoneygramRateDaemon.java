package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.ReceiveModeController;

public class MoneygramRateDaemon {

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
	
			//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "MoneygramRateDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
			updQry		= new StringBuffer();
	
			updQry.append(" UPDATE  GroupCurrencyRate SET		");
			updQry.append("		conversionRate		= ?,		");
			updQry.append("		PROCESSINGPARTNER	= 'MONEYGRAM',		");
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
				
				//Logger.log("quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "GroupCurrencyRate.java", "MoneygramRateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRate", "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRate", "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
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
			
			//Logger.log(" getCntCurProcessingPartnerDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurProcessingPartnerDtls", "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public void callMoneygramRateIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "MONEYGRAM_RATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("Transfast_Rate() >> Exception in checking Daemon Status groupId : "+groupId, "MoneygramRateDaemon.java", "MoneygramRateDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("Transfast_Rate Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			ReceiveModeController recModeCntrl = new ReceiveModeController();
			MoneygramIntegration mgIntegrations = new MoneygramIntegration();

			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "";
			String procPartner="MONEYGRAM";
				
			ArrayList sendCountryData = new ArrayList();
			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL);
				}
			}
			
			ArrayList mgRecvCounrtyDataReq = new ArrayList();
			
			mgRecvCounrtyDataReq.add(groupId);
			mgRecvCounrtyDataReq.add(sendCountryCode);
			mgRecvCounrtyDataReq.add(procPartner);
			
			ArrayList tpRecvCounrtyData = new ArrayList();
			
			try
			{
				tpRecvCounrtyData  = getCntCurModeDtlsFromProcessingPartner(mgRecvCounrtyDataReq);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL);
			}
			Logger.log("Moneygram Active Recv Countries Response : "+tpRecvCounrtyData, "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO,groupId);

			if(null!=tpRecvCounrtyData && tpRecvCounrtyData.size()>0)
			{
				for(int x = 0; x < tpRecvCounrtyData.size(); x++)
				{
					String [] temp		= (String [])tpRecvCounrtyData.get(x);
					try
					{
						recvCountryCode		= temp[1]  == null ? "" : temp[1];
						recvCurrencyCode	= temp[2]  == null ? "" : temp[2];
						recvMode 			= temp[3]  == null ? "" : temp[3];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL);
					}
					
					//call fee-lookup Integration
					HashMap<String, String> rateResponse = new HashMap<>();
					ArrayList<String> mgRateData = new ArrayList<String>();
					String mgExRate="";
					
					mgRateData.add(groupId);
					mgRateData.add("1234567890");//userId_onlyfor daemon
					mgRateData.add("Daemon");//nickName
					mgRateData.add("1");
					mgRateData.add(recvCountryCode);
					mgRateData.add(recvCurrencyCode);
					mgRateData.add(recvMode);//DC,MW,CP
					mgRateData.add("false");
					mgRateData.add("");//timestamp
					mgRateData.add(sendCurrencyCode);//enteredAmtCurrency
					mgRateData.add(sendCurrencyCode);//sendCountryCurrency both same for daemon
					
					try
					{
						rateResponse = mgIntegrations.moneygramFeeLookupDaemon(mgRateData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling moneygramFeeLookup " , "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("moneygramFeeLookup Integration rateResponse : "+rateResponse, "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO,groupId);
					
					if(null != rateResponse && rateResponse.size() > 0)
					{
						mgExRate 	= rateResponse.get("exRate") == null ? ""  : rateResponse.get("exRate");
					}
					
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
							Logger.log("ERROR  in calling terrapay modifyCurrencyRateChecker " , "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL,groupId);
						}
						Logger.log("modifyCurrencyRateChecker updateResult for :"+recvCountryCode+"-"+recvCurrencyCode+":"+mgExRate+":"+recvMode+"="+result, "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO,groupId);
					}
					else
					{
						//alert System
						Logger.log("moneygramFeeLookup Integration rateResponse BLANK:" +recvCountryCode+":"+recvCurrencyCode+":"+recvMode, "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO,groupId);
					}
					
				}
				
			}
		}
		else
		{
			Logger.log("MoneygramRateDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL, groupId);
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
		MoneygramRateDaemon daemon = new MoneygramRateDaemon();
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
					if("BT".equals(((String)grpArr[i])) || "BPI".equals(((String)grpArr[i])) || "SDD".equals(((String)grpArr[i])) || "MBME".equals(((String)grpArr[i]))||  "MAPP".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "MoneygramRateDaemon.java","MoneygramRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						MoneygramRateDaemon mgRateDaemon = new MoneygramRateDaemon();
					
						mgRateDaemon.callMoneygramRateIntegration((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "MoneygramRateDaemon.java","MoneygramRateDaemon", t, Logger.CRITICAL);
		}
	}
	
	
	public int updateMoneygramRateCountryWise(ArrayList procData)
	{
		GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
		ReceiveModeController recModeCntrl = new ReceiveModeController();
		MoneygramIntegration mgIntegrations = new MoneygramIntegration();
		
		String groupId = "", sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "";
		String procPartner="MONEYGRAM";
		
		groupId 			= (String)procData.get(0);
		sendCountryCode		= (String)procData.get(1);
		sendCurrencyCode	= (String)procData.get(2);
		recvCountryCode		= (String)procData.get(3);
		recvCurrencyCode	= (String)procData.get(4);
		recvMode 			= (String)procData.get(5);
		
		//call fee-lookup Integration
		HashMap<String, String> rateResponse = new HashMap<>();
		ArrayList<String> mgRateData = new ArrayList<String>();
		String mgExRate="";
		
		mgRateData.add(groupId);
		mgRateData.add("1234567890");//userId_onlyfor daemon
		mgRateData.add("Daemon");//nickName
		mgRateData.add("1");
		mgRateData.add(recvCountryCode);
		mgRateData.add(recvCurrencyCode);
		mgRateData.add(recvMode);//DC,MW,CP
		mgRateData.add("false");
		mgRateData.add("");//timestamp
		mgRateData.add(sendCurrencyCode);//enteredAmtCurrency
		mgRateData.add(sendCurrencyCode);//sendCountryCurrency both same for daemon
		
		try
		{
			rateResponse = mgIntegrations.moneygramFeeLookup(mgRateData);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling moneygramFeeLookup " , "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("moneygramFeeLookup Integration rateResponse : "+rateResponse, "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO,groupId);
		
		if(null != rateResponse && rateResponse.size() > 0)
		{
			mgExRate 	= rateResponse.get("exRate") == null ? ""  : rateResponse.get("exRate");
		}
		
		int result	= -1;
		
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
				result = modifyCurrencyRateChecker(groupCurrencyData); 
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling terrapay modifyCurrencyRateChecker " , "MoneygramRateDaemon.java", "MoneygramRateDaemon", t, Logger.CRITICAL,groupId);
			}
			Logger.log("modifyCurrencyRateChecker updateResult for :"+recvCountryCode+"-"+recvCurrencyCode+":"+mgExRate+":"+recvMode+"="+result, "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.INFO,groupId);
		}
		else
		{
			//alert System
			Logger.log("ERROR : updating MG exRate" , "MoneygramRateDaemon.java", "MoneygramRateDaemon", null, Logger.CRITICAL,groupId);
		}
		
		return result;
	}
}
