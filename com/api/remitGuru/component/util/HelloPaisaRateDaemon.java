package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;

public class HelloPaisaRateDaemon {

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
	
			Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
			updQry		= new StringBuffer();
	
			updQry.append(" UPDATE  GroupCurrencyRate SET					");
			updQry.append("		conversionRate		= ?,					");
			updQry.append("		PROCESSINGPARTNER		= 'HELLOPAISA',		");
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
				
				Logger.log("quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("4000 Error in modifyCurrencyRate", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("4001 Error in modifyCurrencyRate", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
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

	public void callHelloPaisaRateIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "HELLOPAISA_RATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("HELLOPAISA_RATE_DAEMON() >> Exception in checking Daemon Status groupId : "+groupId, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("helloPaisaRateDaemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			HelloPaisaIntegration mgCnt = new HelloPaisaIntegration();
			 
			String procPartner="HELLOPAISA";
			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "";
			String sendCurrencyRate="";
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL);
			}

			if(sendCountryData != null &&  sendCountryData.size() > 0)
			{
				String [] temp		= (String [])sendCountryData.get(0);
				try
				{
					sendCountryCode		= temp[2] == null ? "" : temp[2];
					sendCurrencyCode	= temp[4] == null ? "" : temp[4].trim();
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL);
				}
			}
			
			ArrayList<String> helloPaisaRateReq = new ArrayList<String>();
			HashMap<String, String> rateResponse = new HashMap<>();
			
			helloPaisaRateReq.add(groupId);
			helloPaisaRateReq.add("-7");
			
			try
			{
				rateResponse = mgCnt.helloPaisaGetRate(helloPaisaRateReq);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling helloPaisaGetRate " , "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("HelloPaisaGetRate Integration rateResponse : "+rateResponse, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
			
			if(null != rateResponse && rateResponse.size() > 0)
			{	
				sendCurrencyRate = rateResponse.get(sendCurrencyCode) == null ? "" : rateResponse.get(sendCurrencyCode);
			}
			
			String conversionFactor = EnvProperties.getPropertyValue(sendCurrencyCode+"_TO_USD") == null ? "" : EnvProperties.getPropertyValue(sendCurrencyCode+"_TO_USD");
			BigDecimal bdConversionFactor= new BigDecimal("0.0");
			if (null != conversionFactor && !"".equalsIgnoreCase(conversionFactor))
			{
				bdConversionFactor = new BigDecimal(conversionFactor).setScale(6);
			}
			Logger.log("Send Currency to USD Fixed bdConversionFactor: "+conversionFactor+":"+bdConversionFactor, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

			Logger.log("HelloPaisa Source Currency Base Rate : "+sendCurrencyCode+":"+sendCurrencyRate, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

			if (null != sendCurrencyRate && !"".equals(sendCurrencyRate) && !"0.0".equalsIgnoreCase(sendCurrencyRate) && ("".equals(conversionFactor) || null == conversionFactor))
			{
				
				BigDecimal divideFactor = new BigDecimal("1");
				BigDecimal baseRate 	= new BigDecimal(sendCurrencyRate).setScale(6, 1);
				BigDecimal finalSourceCurrencyRate =  divideFactor.divide(((baseRate).setScale(6, 1)),6, RoundingMode.HALF_EVEN) ;
				
				Logger.log("HelloPaisa Source Currency Final Rate : "+sendCurrencyCode+":"+finalSourceCurrencyRate, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
				
				//get active corridor (country-currency-mode) for the HelloPaisa
				ArrayList tpRecvCounrtyDataRes = new ArrayList();
				ArrayList tpRecvCounrtyDataReq = new ArrayList();
				
				tpRecvCounrtyDataReq.add(groupId);
				tpRecvCounrtyDataReq.add(sendCountryCode);
				tpRecvCounrtyDataReq.add(procPartner);
				
				try
				{
					tpRecvCounrtyDataRes  = getCntCurModeDtlsFromProcessingPartner(tpRecvCounrtyDataReq);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not Get Records By getCntCurModeDtlsFromProcessingPartner() : ", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL);
				}
				Logger.log("helloPaisa Active Recv Countries Response : "+tpRecvCounrtyDataRes, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

				if(null!=tpRecvCounrtyDataRes && tpRecvCounrtyDataRes.size()>0)
				{
					for(int x = 0; x < tpRecvCounrtyDataRes.size(); x++)
					{
						String recvCurrecyRateBase="";
						String [] temp		= (String [])tpRecvCounrtyDataRes.get(x);
						try
						{
							recvCountryCode		= temp[1]  == null ? "" : temp[1];
							recvCurrencyCode	= temp[2]  == null ? "" : temp[2];
							recvMode 			= temp[3]  == null ? "" : temp[3];
						}
						catch(Throwable t)
						{
							Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL);
						}
						
						if(null != rateResponse && rateResponse.size() > 0)
						{	
							recvCurrecyRateBase = rateResponse.get(recvCurrencyCode) == null ? "" : rateResponse.get(recvCurrencyCode);
						}
						Logger.log("Recv Currency Base Rate  :"+recvCountryCode+"-"+recvCurrencyCode+":"+recvCurrecyRateBase, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

						
						if(null != recvCurrecyRateBase && !"".equals(recvCurrecyRateBase) && !"0.0".equalsIgnoreCase(recvCurrecyRateBase))
						{		
							BigDecimal recvRate = new BigDecimal(recvCurrecyRateBase).setScale(6, 1);
							BigDecimal finalRecvRate = finalSourceCurrencyRate.multiply(recvRate).setScale(6, 1);
							Logger.log("Recv Currency Final Rate  :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
							
							ArrayList groupCurrencyData = new ArrayList();
							groupCurrencyData.add(groupId);
							groupCurrencyData.add(sendCountryCode);
							groupCurrencyData.add(sendCurrencyCode);
							groupCurrencyData.add(recvCountryCode);
							groupCurrencyData.add(recvCurrencyCode);
							groupCurrencyData.add(recvMode);
							groupCurrencyData.add(""+finalRecvRate);
							
							int result	= -1;

							try
							{					
								result = modifyCurrencyRateChecker(groupCurrencyData); 
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling HelloPaisa modifyCurrencyRateChecker " , "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL,groupId);
							}
							Logger.log("modifyCurrencyRateChecker updateResult for :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate+"="+result, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
						}
					}
				}
			}
			else if (null != bdConversionFactor && !"".equals(""+bdConversionFactor))
			{
				Logger.log("HelloPaisa bdConversionFactor : "+sendCurrencyCode+":"+bdConversionFactor, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

				//get active corridor (country-currency-mode) for the HelloPaisa
				ArrayList tpRecvCounrtyDataRes = new ArrayList();
				ArrayList tpRecvCounrtyDataReq = new ArrayList();
				
				tpRecvCounrtyDataReq.add(groupId);
				tpRecvCounrtyDataReq.add(sendCountryCode);
				tpRecvCounrtyDataReq.add(procPartner);
				
				try
				{
					tpRecvCounrtyDataRes  = getCntCurModeDtlsFromProcessingPartner(tpRecvCounrtyDataReq);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not Get Records By getCntCurModeDtlsFromProcessingPartner() : ", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL);
				}
				Logger.log("helloPaisa Active Recv Countries Response : "+tpRecvCounrtyDataRes, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

				if(null!=tpRecvCounrtyDataRes && tpRecvCounrtyDataRes.size()>0)
				{
					for(int x = 0; x < tpRecvCounrtyDataRes.size(); x++)
					{
						String recvCurrecyRateBase="";
						String [] temp		= (String [])tpRecvCounrtyDataRes.get(x);
						try
						{
							recvCountryCode		= temp[1]  == null ? "" : temp[1];
							recvCurrencyCode	= temp[2]  == null ? "" : temp[2];
							recvMode 			= temp[3]  == null ? "" : temp[3];
						}
						catch(Throwable t)
						{
							Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL);
						}
						
						if(null != rateResponse && rateResponse.size() > 0)
						{	
							recvCurrecyRateBase = rateResponse.get(recvCurrencyCode) == null ? "" : rateResponse.get(recvCurrencyCode);
						}
						Logger.log("Recv Currency Base Rate  :"+recvCountryCode+"-"+recvCurrencyCode+":"+recvCurrecyRateBase, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

						
						if(null != recvCurrecyRateBase && !"".equals(recvCurrecyRateBase) && !"0.0".equalsIgnoreCase(recvCurrecyRateBase))
						{		
							BigDecimal recvRate = new BigDecimal(recvCurrecyRateBase).setScale(6, 1);
							BigDecimal finalRecvRate = bdConversionFactor.multiply(recvRate).setScale(6, 1);
							Logger.log("Recv Currency Final Rate  :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
							
							ArrayList groupCurrencyData = new ArrayList();
							groupCurrencyData.add(groupId);
							groupCurrencyData.add(sendCountryCode);
							groupCurrencyData.add(sendCurrencyCode);
							groupCurrencyData.add(recvCountryCode);
							groupCurrencyData.add(recvCurrencyCode);
							groupCurrencyData.add(recvMode);
							groupCurrencyData.add(""+finalRecvRate);
							
							int result	= -1;

							try
							{					
								result = modifyCurrencyRateChecker(groupCurrencyData); 
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling HelloPaisa modifyCurrencyRateChecker " , "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL,groupId);
							}
							Logger.log("modifyCurrencyRateChecker updateResult for :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate+"="+result, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
						}
					}
				}
			
			}
		}
		else
		{
			Logger.log("helloPaisaRateDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL, groupId);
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
		HelloPaisaRateDaemon daemon = new HelloPaisaRateDaemon();
		daemon.processDaemon();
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
			
			Logger.log(" getCntCurProcessingPartnerDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurProcessingPartnerDtls", "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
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
					if("BT".equals(((String)grpArr[i])) || "BPI".equals(((String)grpArr[i])) || "SDD".equals(((String)grpArr[i])) || "MBME".equals(((String)grpArr[i])) || "PRB".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "helloPaisaRateDaemon.java","helloPaisaRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						HelloPaisaRateDaemon helloPaisaRateDaemon = new HelloPaisaRateDaemon();
					
						helloPaisaRateDaemon.callHelloPaisaRateIntegration((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "helloPaisaRateDaemon.java","helloPaisaRateDaemon", t, Logger.CRITICAL);
		}
	}
	
	public int updateHelloPaisaRateCountryWise(ArrayList procData)
	{
		HelloPaisaIntegration mgCnt = new HelloPaisaIntegration();
		 
		String groupId = "",sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "";
		String sendCurrencyRate="";
		String procPartner="HELLOPAISA";
		int rateUpdateResult	= -1;
		
		groupId 			= (String)procData.get(0);
		sendCountryCode		= (String)procData.get(1);
		sendCurrencyCode	= (String)procData.get(2);
		recvCountryCode		= (String)procData.get(3);
		recvCurrencyCode	= (String)procData.get(4);
		recvMode 			= (String)procData.get(5);
		
		ArrayList<String> helloPaisaRateReq = new ArrayList<String>();
		HashMap<String, String> rateResponse = new HashMap<>();
		
		helloPaisaRateReq.add(groupId);
		helloPaisaRateReq.add("-7");
		
		try
		{
			rateResponse = mgCnt.helloPaisaGetRate(helloPaisaRateReq);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling helloPaisaGetRate " , "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("D-HelloPaisaGetRate Integration rateResponse : "+rateResponse, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
		
		String conversionFactor = EnvProperties.getPropertyValue(sendCurrencyCode+"_TO_USD") == null ? "" : EnvProperties.getPropertyValue(sendCurrencyCode+"_TO_USD");
		BigDecimal bdConversionFactor=new BigDecimal("0.0");
		if (null != conversionFactor && !"".equalsIgnoreCase(conversionFactor))
		{
			bdConversionFactor = new BigDecimal(conversionFactor).setScale(6);
		}
		
		Logger.log("Send Currency to USD Fixed bdConversionFactor: "+conversionFactor+":"+bdConversionFactor, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
		
		if(null != rateResponse && rateResponse.size() > 0)
		{	
			sendCurrencyRate = rateResponse.get(sendCurrencyCode) == null ? "" : rateResponse.get(sendCurrencyCode);
		}
		Logger.log("D-HelloPaisa Source Currency Rate : "+sendCurrencyCode+":"+sendCurrencyRate, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

		if (null != sendCurrencyRate && !"".equals(sendCurrencyRate) && !"0.0".equalsIgnoreCase(sendCurrencyRate) && ("".equals(conversionFactor) || null == conversionFactor))
		{
			BigDecimal divideFactor = new BigDecimal("1");
			BigDecimal baseRate 	= new BigDecimal(sendCurrencyRate).setScale(6, 1);
			BigDecimal finalSourceCurrencyRate =  divideFactor.divide(((baseRate).setScale(6, 1)),6, RoundingMode.HALF_EVEN) ;
			
			Logger.log("D-HelloPaisa Source Currency Final Rate : "+sendCurrencyCode+":"+finalSourceCurrencyRate, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

			String recvCurrecyRateBase="";
			
			if(null != rateResponse && rateResponse.size() > 0)
			{	
				recvCurrecyRateBase = rateResponse.get(recvCurrencyCode) == null ? "" : rateResponse.get(recvCurrencyCode);
			}
			Logger.log("D-recvCurrecyBaseRate :"+recvCountryCode+"-"+recvCurrencyCode+":"+recvCurrecyRateBase, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

			if(null != recvCurrecyRateBase && !"".equals(recvCurrecyRateBase) && !"0.0".equalsIgnoreCase(recvCurrecyRateBase))
			{		
				BigDecimal recvRate = new BigDecimal(recvCurrecyRateBase).setScale(6, 1);
				BigDecimal finalRecvRate = finalSourceCurrencyRate.multiply(recvRate).setScale(6, 1);
				
				Logger.log("D-final recv rate :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
						
				ArrayList groupCurrencyData = new ArrayList();
				groupCurrencyData.add(groupId);
				groupCurrencyData.add(sendCountryCode);
				groupCurrencyData.add(sendCurrencyCode);
				groupCurrencyData.add(recvCountryCode);
				groupCurrencyData.add(recvCurrencyCode);
				groupCurrencyData.add(recvMode);
				groupCurrencyData.add(""+finalRecvRate);
				
				try
				{					
					rateUpdateResult = modifyCurrencyRateChecker(groupCurrencyData); 
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR  in calling HelloPaisa Direct-modifyCurrencyRateChecker " , "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL,groupId);
				}
				Logger.log("Direct-modifyCurrencyRateChecker rateUpdateResult for :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate+"="+rateUpdateResult, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
			}
		}
		else if (null != conversionFactor && !"".equals(conversionFactor))
		{
			Logger.log("D-HelloPaisa bdConversionFactor : "+sendCurrencyCode+":"+bdConversionFactor, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
			
			String recvCurrecyRateBase="";
			
			if(null != rateResponse && rateResponse.size() > 0)
			{	
				recvCurrecyRateBase = rateResponse.get(recvCurrencyCode) == null ? "" : rateResponse.get(recvCurrencyCode);
			}
			Logger.log("D-recvCurrecyBaseRate :"+recvCountryCode+"-"+recvCurrencyCode+":"+recvCurrecyRateBase, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);

			if(null != recvCurrecyRateBase && !"".equals(recvCurrecyRateBase) && !"0.0".equalsIgnoreCase(recvCurrecyRateBase))
			{		
				BigDecimal recvRate = new BigDecimal(recvCurrecyRateBase).setScale(6, 1);
				BigDecimal finalRecvRate = bdConversionFactor.multiply(recvRate).setScale(6, 1);
				
				Logger.log("D-final recv rate :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
						
				ArrayList groupCurrencyData = new ArrayList();
				groupCurrencyData.add(groupId);
				groupCurrencyData.add(sendCountryCode);
				groupCurrencyData.add(sendCurrencyCode);
				groupCurrencyData.add(recvCountryCode);
				groupCurrencyData.add(recvCurrencyCode);
				groupCurrencyData.add(recvMode);
				groupCurrencyData.add(""+finalRecvRate);
				
				try
				{					
					rateUpdateResult = modifyCurrencyRateChecker(groupCurrencyData); 
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR  in calling HelloPaisa Direct-modifyCurrencyRateChecker " , "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", t, Logger.CRITICAL,groupId);
				}
				Logger.log("Direct-modifyCurrencyRateChecker rateUpdateResult for :"+recvCountryCode+"-"+recvCurrencyCode+":"+finalRecvRate+"="+rateUpdateResult, "helloPaisaRateDaemon.java", "helloPaisaRateDaemon", null, Logger.INFO,groupId);
			}
		}
		return rateUpdateResult;
	}
}

