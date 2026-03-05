package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.ReceiveModeController;

public class TransfastRateDaemon {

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
	
			Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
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
				
				Logger.log("quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRate", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRate", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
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

	public int updateTrasnfastGetRate(ArrayList tfgData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TransFGetRateReqResDtls 	SET			    ");
			updQry.append("			apiResponse					= ? ,		");//2							
			updQry.append("			status						= ? ,		");//3
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tfrId    					= ? 	    ");//4
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
	
			params.add((String)tfgData.get(3));
			paramTypes.add(0);
			params.add((String)tfgData.get(4));
			paramTypes.add(0);
			params.add((String)tfgData.get(1));
			paramTypes.add(0);
			params.add((String)tfgData.get(5));
			paramTypes.add(0);
			params.add((String)tfgData.get(0));
			paramTypes.add(0);
			params.add((String)tfgData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)tfgData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTrasnfastGetRate", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL, (String)tfgData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTrasnfastGetRate", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL, (String)tfgData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int insertTrasnfastGetRate(ArrayList tfgData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		
		try
		{		
			insQry.append(" INSERT INTO TransFGetRateReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			sendCountryCode,				");//1
			insQry.append("			sendCurrencyCode,				");//2
			insQry.append("			recvCountryCode,				");//3
			insQry.append("			recvCurrencyCode,				");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			status,							");//6
			insQry.append("			isActive,						");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9		
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		GETDATE() ,							");
			insQry.append("		      ?	)							");
		
			
			params.add((String)tfgData.get(0));
			paramTypes.add(0);
			params.add((String)tfgData.get(1));
			paramTypes.add(0);
			params.add((String)tfgData.get(2));
			paramTypes.add(0);
			params.add((String)tfgData.get(3));
			paramTypes.add(0);
			params.add((String)tfgData.get(4));
			paramTypes.add(0);
			params.add((String)tfgData.get(5));
			paramTypes.add(0);
			params.add((String)tfgData.get(6));
			paramTypes.add(0);
			params.add((String)tfgData.get(7));
			paramTypes.add(0);
			params.add((String)tfgData.get(8));
			paramTypes.add(0);
			params.add((String)tfgData.get(9));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)tfgData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)tfgData.get(0), new String [] { "TFRID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)tfgData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTrasnfastGetRate inner catch", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,(String)tfgData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTrasnfastGetRate", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL, (String)tfgData.get(0));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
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
			
			Logger.log(" getCntCurProcessingPartnerDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurProcessingPartnerDtls", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL);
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
			Logger.log("Error in parseTransfastRateResponse response  :" + res, "TransfastRateDaemon.java", "TransfastRateDaemon", e, Logger.CRITICAL);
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
			Logger.log("Transfast_Rate() >> Exception in checking Daemon Status groupId : "+groupId, "TransfastRateDaemon.java", "TransfastRateDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("Transfast_Rate Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			ReceiveModeController recModeCntrl = new ReceiveModeController();
			TransFastIntegrations tfIntegrations = new TransFastIntegrations();
			 
			HashMap<String, String> resMap = new HashMap<String, String>();

			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "",paymentModeId = "",sendAmount = "";
			String resultUrl ="", error = "", status = "",errorText = "";
			
			String receiveModeCode = "";
			String procPartner="BATELCO";
			
			if("DTBK".equals(groupId) || "DTBU".equals(groupId)  ||"DTBT".equals(groupId))
				procPartner="MASTERCARD";
			
			//groupId = "BT";
			sendCountryCode = "BH";
			sendCurrencyCode = "BHD";
			recvCountryCode = "IN";
			recvCurrencyCode = "INR";
			paymentModeId = "2";
			sendAmount = "100";
				
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL);
				}
			}
			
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
				Logger.log("ERROR: Could Not Get Records By getCntCurModeDtlsFromProcessingPartner() : ", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL);
			}
			Logger.log("BATELCO Active Recv Countries Response : "+tpRecvCounrtyData, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO,groupId);
			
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
						Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL);
					}
				
					ArrayList<String> transfastRateData = new ArrayList<String>();
					String rateResponse = "";
					
					transfastRateData.add(groupId);
					transfastRateData.add("");
					transfastRateData.add(sendCountryCode);
					transfastRateData.add(sendCurrencyCode);
					transfastRateData.add(recvCountryCode);
					transfastRateData.add(recvCurrencyCode);
					
					try
					{
						rateResponse = tfIntegrations.transFastCountryRateIntegration(transfastRateData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("rateResponse : "+rateResponse+  " recvCurrencyCode :"+recvCurrencyCode, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO,groupId);
					
					resMap = new HashMap<String, String>();
					
					if(null != rateResponse && !"".equals(rateResponse))
					{
						try
						{
							resMap = parseTransfastRateResponse(rateResponse,recvCountryCode,recvCurrencyCode);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in parseTransfastRateResponse for ref no : " , "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,groupId);
						}
					}
						
					if(!"".equals(receiveModeCode))
					{
						if("DC".equals(receiveModeCode))
						{
							paymentModeId ="C";
						}
						else if("CP".equals(receiveModeCode))
						{
							paymentModeId ="2";
						}
						if("MW".equals(receiveModeCode))
						{
							paymentModeId ="G";
						}
					}
					
					String startRate = "",endRate = "";
					if(null != resMap && resMap.size() > 0)
					{	
						startRate = resMap.get("StartRate_"+paymentModeId) == null ? "" : resMap.get("StartRate_"+paymentModeId);
						endRate =  resMap.get("EndRate_"+paymentModeId) == null ? "" : resMap.get("EndRate_"+paymentModeId);
					}
				
					Logger.log("receiveModeCode :"+receiveModeCode+" recvCountryCode :"+recvCountryCode+  "recvCurrencyCode :"+recvCurrencyCode  +" startRate : "+startRate + " endRate :"+endRate, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO,groupId);
							
					if(null != startRate && !"".equals(startRate))
					{		
						ArrayList groupCurrencyData = new ArrayList();
						
						groupCurrencyData.add(groupId);
						groupCurrencyData.add(sendCountryCode);
						groupCurrencyData.add(sendCurrencyCode);
						groupCurrencyData.add(recvCountryCode);
						groupCurrencyData.add(recvCurrencyCode);
						groupCurrencyData.add(receiveModeCode);
						groupCurrencyData.add(startRate);
						groupCurrencyData.add(procPartner);
						
						int result	= -1;

						try
						{					
							result = modifyCurrencyRateChecker(groupCurrencyData); 
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("rate updated : sendCurrencyCode :"+sendCurrencyCode+  " recvCurrencyCode :"+recvCurrencyCode  +  " receiveModeCode :"+receiveModeCode  +" startRate : "+startRate + " endRate :"+endRate + "rate updateResult : "+result, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO,groupId);
					}
				}
			}
		}
		else
		{
			Logger.log("TransfastRate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO, groupId);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastRateDaemon daemon = new TransfastRateDaemon();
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
					if("BT".equals(((String)grpArr[i])) || "BPI".equals(((String)grpArr[i])) || "SDD".equals(((String)grpArr[i])) || "MBME".equals(((String)grpArr[i]))|| "MAPP".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "TransfastRateDaemon.java","TransfastRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastRateDaemon transfastRateDaemon = new TransfastRateDaemon();
					
						transfastRateDaemon.callTransfastRateIntegration((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "TransfastRateDaemon.java","TransfastRateDaemon", t, Logger.CRITICAL);
		}
	}
	
	public int updateTransfastRateCountryWise(ArrayList procData)
	{
		GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
		ReceiveModeController recModeCntrl = new ReceiveModeController();
		TransFastIntegrations tfIntegrations = new TransFastIntegrations();
		 
		HashMap<String, String> resMap = new HashMap<String, String>();

		String groupId= "",sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "",paymentModeId = "",sendAmount = "";
		String resultUrl ="", error = "", status = "",errorText = "";
		
		String receiveModeCode = "";
		String procPartner="BATELCO";
		
		groupId 			= (String)procData.get(0);
		sendCountryCode		= (String)procData.get(1);
		sendCurrencyCode	= (String)procData.get(2);
		recvCountryCode		= (String)procData.get(3);
		recvCurrencyCode	= (String)procData.get(4);
		receiveModeCode 	= (String)procData.get(5);
		
		if("DTBK".equals(groupId) || "DTBU".equals(groupId)  ||"DTBT".equals(groupId))
			procPartner="MASTERCARD";
		
		ArrayList<String> transfastRateData = new ArrayList<String>();
		String rateResponse = "";
		
		transfastRateData.add(groupId);
		transfastRateData.add("");
		transfastRateData.add(sendCountryCode);
		transfastRateData.add(sendCurrencyCode);
		transfastRateData.add(recvCountryCode);
		transfastRateData.add(recvCurrencyCode);
		
		try
		{
			rateResponse = tfIntegrations.transFastCountryRateIntegration(transfastRateData);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("rateResponse : "+rateResponse+  " recvCurrencyCode :"+recvCurrencyCode, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO,groupId);
		
		resMap = new HashMap<String, String>();
		
		if(null != rateResponse && !"".equals(rateResponse))
		{
			try
			{
				resMap = parseTransfastRateResponse(rateResponse,recvCountryCode,recvCurrencyCode);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in parseTransfastRateResponse for ref no : " , "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,groupId);
			}
		}
			
		if(!"".equals(receiveModeCode))
		{
			if("DC".equals(receiveModeCode))
			{
				paymentModeId ="C";
			}
			else if("CP".equals(receiveModeCode))
			{
				paymentModeId ="2";
			}
			if("MW".equals(receiveModeCode))
			{
				paymentModeId ="G";
			}
		}
		
		String startRate = "",endRate = "";
		if(null != resMap && resMap.size() > 0)
		{	
			startRate = resMap.get("StartRate_"+paymentModeId) == null ? "" : resMap.get("StartRate_"+paymentModeId);
			endRate =  resMap.get("EndRate_"+paymentModeId) == null ? "" : resMap.get("EndRate_"+paymentModeId);
		}
	
		Logger.log("receiveModeCode :"+receiveModeCode+" recvCountryCode :"+recvCountryCode+  "recvCurrencyCode :"+recvCurrencyCode  +" startRate : "+startRate + " endRate :"+endRate, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO,groupId);
			
		int result	= -1;
		
		if(null != startRate && !"".equals(startRate))
		{		
			ArrayList groupCurrencyData = new ArrayList();
			
			groupCurrencyData.add(groupId);
			groupCurrencyData.add(sendCountryCode);
			groupCurrencyData.add(sendCurrencyCode);
			groupCurrencyData.add(recvCountryCode);
			groupCurrencyData.add(recvCurrencyCode);
			groupCurrencyData.add(receiveModeCode);
			groupCurrencyData.add(startRate);
			groupCurrencyData.add(procPartner);

			try
			{					
				result = modifyCurrencyRateChecker(groupCurrencyData); 
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "TransfastRateDaemon.java", "TransfastRateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("rate updated : sendCurrencyCode :"+sendCurrencyCode+  " recvCurrencyCode :"+recvCurrencyCode  +  " receiveModeCode :"+receiveModeCode  +" startRate : "+startRate + " endRate :"+endRate + "rate updateResult : "+result, "TransfastRateDaemon.java", "TransfastRateDaemon", null, Logger.INFO,groupId);
		}
		
		return result;
	}
}
