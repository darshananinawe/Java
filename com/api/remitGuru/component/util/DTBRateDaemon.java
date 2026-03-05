package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;

public class DTBRateDaemon {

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
	
			Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
			updQry		= new StringBuffer();
	
			updQry.append(" UPDATE  GroupCurrencyRate SET		");
			updQry.append("		conversionRate		= ?,		");
			updQry.append("		PROCESSINGPARTNER	= ?,		");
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
				
				Logger.log("quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRate", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRate", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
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
			
			Logger.log(" getCntCurProcessingPartnerDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurProcessingPartnerDtls", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public  HashMap<String, String> parseTransfastRateResponse(String res,String recvCountryCode,String recvCurrencyCode)
	{
		HashMap<String, String> requestDataHm	= new HashMap<String, String>();
		
		try
		{
			if(null != res && !"".equals(res))
			{
				JSONObject jsonobject1 =  new JSONObject(res);
				
				JSONArray ary = jsonobject1.getJSONArray("Rates");
				
				for (int i = 0; i < ary.length(); i++) 
				{
					JSONObject jsonobject = ary.getJSONObject(i);
				   
					if(recvCountryCode.equals(jsonobject.getString("ReceiveCountryIsoCode")) && recvCurrencyCode.equals(jsonobject.getString("ReceiveCurrencyIsoCode")))
					{
						requestDataHm.put("ModeOfPaymentId", jsonobject.getString("ModeOfPaymentId"));
						requestDataHm.put("StartRate_"+jsonobject.getString("ModeOfPaymentId"), ""+jsonobject.getDouble("StartRate"));
						requestDataHm.put("EndRate_"+jsonobject.getString("ModeOfPaymentId"), ""+jsonobject.getDouble("EndRate"));
					}
				}
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in parseTransfastRateResponse response  :" + res, "DTBRateDaemon.java", "DTBRateDaemon", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
	
	public void callTransfastRateIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "TRANSFAST_RATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("Transfast_Rate() >> Exception in checking Daemon Status groupId : "+groupId, "DTBRateDaemon.java", "DTBRateDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("Transfast_Rate Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			TransFastIntegrations tfIntegrations = new TransFastIntegrations();
			DTBIntegration dtbInt	= new DTBIntegration();
			 
			HashMap<String, String> resMap = new HashMap<String, String>();
			HashMap<String, String> dtbRateRes = new HashMap<String, String>();

			String baseCurrency= "USD";
			String procPartner="";
			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "",paymentModeId = "",sendAmount = "";
			String receiveModeCode = "";
			
			if("DTBK".equals(groupId) || "DTBU".equals(groupId)  ||"DTBT".equals(groupId))
				procPartner="MASTERCARD";
			
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL);
				}
			}
			
			Logger.log("sendCountryCode : "+sendCountryCode+",sendCurrencyCode"+sendCurrencyCode, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
			
			//Get exchnage Rate Decimals
			
			GroupController grpCntrl 	= new GroupController();
			ArrayList groupServiceData = new ArrayList<>();
			int exchnageRateDecimals = 2;
			
			try
			{
				groupServiceData = grpCntrl.getGroupServiceList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getGroupServiceList()  ", "DTBRateDaemon.java","DTBRateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(groupServiceData != null && groupServiceData.size() > 0)
			{
				String[] temp = (String[])groupServiceData.get(0);
				exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "4" : temp[26]);
			}
			Logger.log("exchnageRateDecimals : "+exchnageRateDecimals, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);

			//DTB Currency Exchange Int
			ArrayList<String> dtbRateIntReq = new ArrayList<String>();
			
			dtbRateIntReq.add(groupId);
			dtbRateIntReq.add("-7");
			dtbRateIntReq.add(baseCurrency); //from Currency
			dtbRateIntReq.add(sendCurrencyCode); //to currency
			
			try
			{
				dtbRateRes = dtbInt.DtbCurrencyExchange(dtbRateIntReq);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("dtbRateRes : "+dtbRateRes, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
			
			String dtbRate="";
			BigDecimal dtbRateBD= new BigDecimal("0.0");
			
			if (null != dtbRateRes && dtbRateRes.size()>0)
			{
				dtbRate = dtbRateRes.get("saleRate") == null ? "" : dtbRateRes.get("saleRate");
				
				if (null!=dtbRate && !"".equalsIgnoreCase(dtbRate))
				{
					dtbRateBD= new BigDecimal(dtbRate);
				}
			}
			
			Logger.log("dtbRateBD : "+dtbRateBD, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);

			//check wheather rate is valid 
			if (dtbRateBD.compareTo(BigDecimal.ZERO) > 0.0) 
			{
				//Get Active Receiving Country Details			
				ArrayList tpRecvCounrtyData = new ArrayList();
				ArrayList receivingCounrtyData = new ArrayList();
				
				tpRecvCounrtyData.add(groupId);
				tpRecvCounrtyData.add(sendCountryCode);
				tpRecvCounrtyData.add(procPartner);
				
				try
				{
					receivingCounrtyData  = getCntCurModeDtlsFromProcessingPartner(tpRecvCounrtyData);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not Get Records By getCntCurModeDtlsFromProcessingPartner() : ", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL);
				}
				
				Logger.log("Active Recv Countries Response : "+receivingCounrtyData.size(), "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
				
				if(receivingCounrtyData != null && receivingCounrtyData.size() > 0)
				{
					for(int x = 0; x < receivingCounrtyData.size(); x++)
					{
						String [] temp		= (String [])receivingCounrtyData.get(x);
						
						try
						{
							recvCountryCode		= temp[1]  == null ? "" : temp[1];
							recvCurrencyCode	= temp[2]  == null ? "" : temp[2];
							receiveModeCode 	= temp[3]  == null ? "" : temp[3];
						}
						catch(Throwable t)
						{
							Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL);
						}
					
						ArrayList<String> transfastRateData = new ArrayList<String>();
						
						String rateResponse = "";
						
						transfastRateData.add(groupId);
						transfastRateData.add("");
						transfastRateData.add(sendCountryCode);
						transfastRateData.add(baseCurrency);
						transfastRateData.add(recvCountryCode);
						transfastRateData.add(recvCurrencyCode);
						
						try
						{
							rateResponse = tfIntegrations.transFastCountryRateIntegration(transfastRateData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("rateResponse : "+rateResponse+  " recvCurrencyCode :"+recvCurrencyCode, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
						
						resMap = new HashMap<String, String>();
						
						if(null != rateResponse && !"".equals(rateResponse))
						{
							try
							{
								resMap = parseTransfastRateResponse(rateResponse,recvCountryCode,recvCurrencyCode);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in parseTransfastRateResponse for ref no : " , "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,groupId);
							}
						}
							
						if(!"".equals(receiveModeCode))
						{
							if("DC".equals(receiveModeCode))
								paymentModeId ="C";
							else if("CP".equals(receiveModeCode))
								paymentModeId ="2";
							else if("MW".equals(receiveModeCode))
								paymentModeId ="G";
						}
						
						String startRate = "";
						
						if(null != resMap && resMap.size() > 0)
						{	
							startRate = resMap.get("StartRate_"+paymentModeId) == null ? "" : resMap.get("StartRate_"+paymentModeId);
						}
					
						Logger.log("receiveModeCode :"+receiveModeCode+" recvCountryCode :"+recvCountryCode+  "recvCurrencyCode :"+recvCurrencyCode  +" startRate : "+startRate, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
						
						if(null != startRate && !"".equals(startRate))
						{	
							///calculations
							BigDecimal msRateBD = new BigDecimal(startRate);
							
							if (msRateBD.compareTo(BigDecimal.ZERO) > 0.0)
							{
								BigDecimal finalRate = msRateBD.divide(dtbRateBD, exchnageRateDecimals, RoundingMode.HALF_UP);
								
								Logger.log("receiveModeCode :"+receiveModeCode+" recvCountryCode :"+recvCountryCode+  "recvCurrencyCode :"+recvCurrencyCode  +" startRate : "+startRate + " finalRate :"+finalRate, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);

								ArrayList groupCurrencyData = new ArrayList();
								
								groupCurrencyData.add(groupId);
								groupCurrencyData.add(sendCountryCode);
								groupCurrencyData.add(sendCurrencyCode);
								groupCurrencyData.add(recvCountryCode);
								groupCurrencyData.add(recvCurrencyCode);
								groupCurrencyData.add(receiveModeCode);
								groupCurrencyData.add(""+finalRate);
								groupCurrencyData.add(procPartner);
								
								int result	= -1;

								try
								{					
									result = modifyCurrencyRateChecker(groupCurrencyData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("rate updated : sendCurrencyCode :"+sendCurrencyCode+  " recvCurrencyCode :"+recvCurrencyCode  +  " receiveModeCode :"+receiveModeCode  +" finalRate : "+finalRate + "rate updateResult : "+result, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
							}
							else
							{
								Logger.log("MasterCard Rate not greter than Zero -"+msRateBD, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.CRITICAL,groupId);
							}
						}
					}
				}
			}
			else
			{
				Logger.log("Received In Valid Rate from DTB-"+dtbRateBD, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.CRITICAL,groupId);
			}
		}
		else
		{
			Logger.log("TransfastRate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO, groupId);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public String getRecvCurrencyRate(String groupId,String sendCurrencyCode,String recvCountryCode,String recvCurrencyCode,String receiveModeCode)
	{

		GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
		TransFastIntegrations tfIntegrations = new TransFastIntegrations();
		DTBIntegration dtbInt	= new DTBIntegration();
		 
		HashMap<String, String> resMap = new HashMap<String, String>();
		HashMap<String, String> dtbRateRes = new HashMap<String, String>();

		String baseCurrency= "USD";
		String updatedFinalRate="";
		String procPartner="";
		String sendCountryCode = "",paymentModeId = "",sendAmount = "";
		
		if("DTBK".equals(groupId) || "DTBU".equals(groupId)  ||"DTBT".equals(groupId))
			procPartner="MASTERCARD";
		
		ArrayList sendCountryData = new ArrayList();

		try
		{
			sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL);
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
				Logger.log("ERROR: error in getting  sendCountryData temp  : ", "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL);
			}
		}
		
		Logger.log("sendCountryCode : "+sendCountryCode+",sendCurrencyCode"+sendCurrencyCode, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
		
		//Get exchnage Rate Decimals
		
		GroupController grpCntrl 	= new GroupController();
		ArrayList groupServiceData = new ArrayList<>();
		int exchnageRateDecimals = 2;
		
		try
		{
			groupServiceData = grpCntrl.getGroupServiceList(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupServiceList()  ", "DTBRateDaemon.java","DTBRateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] temp = (String[])groupServiceData.get(0);
			exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "4" : temp[26]);
		}
		Logger.log("exchnageRateDecimals : "+exchnageRateDecimals, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);

		//DTB Currency Exchange Int
		ArrayList<String> dtbRateIntReq = new ArrayList<String>();
		
		dtbRateIntReq.add(groupId);
		dtbRateIntReq.add("-7");
		dtbRateIntReq.add(baseCurrency); //from Currency
		dtbRateIntReq.add(sendCurrencyCode); //to currency
		
		try
		{
			dtbRateRes = dtbInt.DtbCurrencyExchange(dtbRateIntReq);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("dtbRateRes : "+dtbRateRes, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
		
		String dtbRate="";
		BigDecimal dtbRateBD= new BigDecimal("0.0");
		
		if (null != dtbRateRes && dtbRateRes.size()>0)
		{
			dtbRate = dtbRateRes.get("saleRate") == null ? "" : dtbRateRes.get("saleRate");
			
			if (null!=dtbRate && !"".equalsIgnoreCase(dtbRate))
			{
				dtbRateBD= new BigDecimal(dtbRate);
			}
		}
		
		Logger.log("dtbRateBD : "+dtbRateBD, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);

		//check wheather rate is valid 
		if (dtbRateBD.compareTo(BigDecimal.ZERO) > 0.0) 
		{
		
			ArrayList<String> transfastRateData = new ArrayList<String>();
			String rateResponse = "";
			
			transfastRateData.add(groupId);
			transfastRateData.add("");
			transfastRateData.add(sendCountryCode);
			transfastRateData.add(baseCurrency);
			transfastRateData.add(recvCountryCode);
			transfastRateData.add(recvCurrencyCode);
			
			try
			{
				rateResponse = tfIntegrations.transFastCountryRateIntegration(transfastRateData);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("rateResponse : "+rateResponse+  " recvCurrencyCode :"+recvCurrencyCode, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
			
			resMap = new HashMap<String, String>();
			
			if(null != rateResponse && !"".equals(rateResponse))
			{
				try
				{
					resMap = parseTransfastRateResponse(rateResponse,recvCountryCode,recvCurrencyCode);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR  in parseTransfastRateResponse for ref no : " , "DTBRateDaemon.java", "DTBRateDaemon", t, Logger.CRITICAL,groupId);
				}
			}
				
			if(!"".equals(receiveModeCode))
			{
				if("DC".equals(receiveModeCode))
					paymentModeId ="C";
				else if("CP".equals(receiveModeCode))
					paymentModeId ="2";
				else if("MW".equals(receiveModeCode))
					paymentModeId ="G";
			}
			
			String startRate = "";
			
			if(null != resMap && resMap.size() > 0)
			{	
				startRate = resMap.get("StartRate_"+paymentModeId) == null ? "" : resMap.get("StartRate_"+paymentModeId);
			}
		
			Logger.log("receiveModeCode :"+receiveModeCode+" recvCountryCode :"+recvCountryCode+  "recvCurrencyCode :"+recvCurrencyCode  +" startRate : "+startRate, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
			
			if(null != startRate && !"".equals(startRate))
			{	
				///calculations
				BigDecimal msRateBD = new BigDecimal(startRate);
				
				if (msRateBD.compareTo(BigDecimal.ZERO) > 0.0)
				{
					BigDecimal finalRate = msRateBD.divide(dtbRateBD, exchnageRateDecimals, RoundingMode.HALF_UP);
					
					updatedFinalRate= ""+finalRate;
					Logger.log("receiveModeCode :"+receiveModeCode+" recvCountryCode :"+recvCountryCode+  "recvCurrencyCode :"+recvCurrencyCode  +" startRate : "+startRate + " finalRate :"+finalRate, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.INFO,groupId);
				}
				else
				{
					
					Logger.log("MasterCard Rate not greter than Zero -"+msRateBD, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.CRITICAL,groupId);
				
				}
			}
		
		}
		else
		{
			Logger.log("Received In Valid Rate from DTB-"+dtbRateBD, "DTBRateDaemon.java", "DTBRateDaemon", null, Logger.CRITICAL,groupId);
		}
	
		return updatedFinalRate;
	}
	
	public static void main(String[] args) 
	{
		DTBRateDaemon daemon = new DTBRateDaemon();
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
					if("DTBK".equals(((String)grpArr[i])) || "DTBU".equals(((String)grpArr[i])) || "DTBT".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "DTBRateDaemon.java","DTBRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						DTBRateDaemon DTBRateDaemon = new DTBRateDaemon();
					
						DTBRateDaemon.callTransfastRateIntegration((String)grpArr[i]);
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "DTBRateDaemon.java","DTBRateDaemon", t, Logger.CRITICAL);
		}
	}
}
