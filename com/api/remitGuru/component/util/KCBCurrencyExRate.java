package com.api.remitGuru.component.util;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import com.api.remitGuru.web.controller.IntegrationsController;

public class KCBCurrencyExRate {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

	public int insertKCBXERateData(ArrayList<String> RFXList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			
			insQry.append(" INSERT INTO TxnKCBXERateDtls( 			");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		request,							");	//2
			insQry.append("		response,							");	//3
			insQry.append("		marketDescription,					");	//4
			insQry.append("		invertedFlag,						");	//5
			insQry.append("		sellRate,							");	//6
			insQry.append("		marketCode,							");	//7
			insQry.append("		buyRate,							");	//8
			insQry.append("		midrevalRate,						");	//9
			insQry.append("		method,								");	//10
			insQry.append("		createdDate, createdBy ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , GETDATE(), '-7') ");

			params.add((String)RFXList.get(0));
			paramTypes.add(0);
			params.add((String)RFXList.get(1));
			paramTypes.add(0);
			params.add((String)RFXList.get(2));
			paramTypes.add(0);
			params.add((String)RFXList.get(3));
			paramTypes.add(0);
			params.add((String)RFXList.get(4));
			paramTypes.add(0);
			params.add((String)RFXList.get(5));
			paramTypes.add(0);
			params.add((String)RFXList.get(6));
			paramTypes.add(0);
			params.add((String)RFXList.get(7));
			paramTypes.add(0);
			params.add((String)RFXList.get(8));
			paramTypes.add(0);
			params.add((String)RFXList.get(9));
			paramTypes.add(0);
			params.add((String)RFXList.get(10));
			paramTypes.add(0);
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)RFXList.get(0));

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in insertKCBXERateData Inner : ", "KCBCurrencyExRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertKCBXERateData : ", "KCBCurrencyExRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}

	public int modifyGroupCurrencyRateMaker(ArrayList<String> grpCtryCurrencyInfo, ArrayList<String> listData)
	{
		ArrayList<String> quries	                         = new ArrayList<String>();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer insQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;

		try
		{
			for(int x = 1; x < grpCtryCurrencyInfo.size(); x=x+3)
			{
				Logger.log("\n method x : "+ x + "\n grpCtryCurrencyInfo.size() : " + grpCtryCurrencyInfo.size(), "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);

				updQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updQry.append(" UPDATE  GroupCurrencyRate SET					");
				updQry.append("		conversionRate			= ? ,				"); //conversionRate
				updQry.append("		updatedBy				= ? ,				"); //updatedBy
				updQry.append("		updatedDate				= GETDATE()			");
				updQry.append("	WHERE 											");
				updQry.append("		sendCurrencyCode		= ?					"); //sendCurrencyCode
				updQry.append("	AND	recvCurrencyCode		= ?					"); //recvCurrencyCode
				updQry.append("	AND	groupId					= ?					"); //groupId
				updQry.append("	AND	recordstatus = 'A'							");

				quries.add(updQry.toString());

				Logger.log(" conversionRate   : "+ ((String)grpCtryCurrencyInfo.get(x+1)) + "\n updatedBy        : "+ ((String)listData.get(1)) + "\n sendCurrencyCode : " + ((String)grpCtryCurrencyInfo.get(x-1)) + "\n recvCurrencyCode : " + ((String)grpCtryCurrencyInfo.get(x)) + "\n groupId          : " + ((String)listData.get(0)), "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);

				params.add((String)grpCtryCurrencyInfo.get(x+1));   //conversionRate
				paramTypes.add(0);
				params.add((String)listData.get(1));   				//updatedBy
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x-1));   //sendCurrencyCode
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x));   //recvCurrencyCode
				paramTypes.add(0);
				params.add((String)listData.get(0));   				//groupId
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);

				insQry		= new StringBuffer();

				insQry.append(" INSERT INTO  GroupCurrencyRate 			");
				insQry.append("			  (currRateId, 					");
				insQry.append("		      groupId,						");
				insQry.append("		      recordStatus,					");
				insQry.append("		      sendCountryCode,				");
				insQry.append("		      sendCurrencyCode,				");
				insQry.append("		      recvCountryCode,				");
				insQry.append("		      recvCurrencyCode,				");
				insQry.append("		      sendModeCode,					");
				insQry.append("		      programCode,					");
				insQry.append("		      roleId,						");
				insQry.append("		      rangeFrom,					");
				insQry.append("		      rangeTo,						");
				insQry.append("		      conversionRate,				");
				insQry.append("		      groupTxnSpread,				");
				insQry.append("		      isGroupSpreadApplicable,		");
				insQry.append("		      rgTxnSpread,					");
				insQry.append("		      isRGSpreadApplicable,			");
				insQry.append("		      totalspread,					");
				insQry.append("		      flatPercFlag,					");
				insQry.append("		      groupConvSpread,				");
				insQry.append("		      isGroupConvSpreadApplicable,	");
				insQry.append("		      rgConvSpread,					");
				insQry.append("		      isRGConvSpreadApplicable,		");
				insQry.append("		      totalConvSpread,				");
				
				insQry.append("		      txnSpread1,					");
				insQry.append("		      txnSpread2,					");
				
				insQry.append("		      isActive,						");
				insQry.append("		      updatedBy,					");
				insQry.append("		      updatedDate,					");
				insQry.append("		      authorizedBy,					");
				insQry.append("		      authorizedDate,				");
				insQry.append("		      outwardFlag)					");
				insQry.append("		      (								");
				insQry.append("		SELECT 								");
				insQry.append("			  currRateId, 					");
				insQry.append("		      groupId,						");
				insQry.append("		      'U',							");
				insQry.append("		      sendCountryCode,				");
				insQry.append("		      sendCurrencyCode,				");
				insQry.append("		      recvCountryCode,				");
				insQry.append("		      recvCurrencyCode,				");
				insQry.append("		      sendModeCode,					");
				insQry.append("		      programCode,					");
				insQry.append("		      roleId,						");
				insQry.append("		      rangeFrom,					");
				insQry.append("		      rangeTo,						");
				insQry.append("		      ?,							"); //conversionRate
				insQry.append("		      groupTxnSpread,				");
				insQry.append("		      isGroupSpreadApplicable,		");
				insQry.append("		      rgTxnSpread,					");
				insQry.append("		      isRGSpreadApplicable,			");
				insQry.append("		      totalspread,					");
				insQry.append("		      flatPercFlag,					");
				insQry.append("		      groupConvSpread,				");
				insQry.append("		      isGroupConvSpreadApplicable,	");
				insQry.append("		      rgConvSpread,					");
				insQry.append("		      isRGConvSpreadApplicable,		");
				insQry.append("		      totalConvSpread,				");
				
				insQry.append("		      txnSpread1,					");
				insQry.append("		      txnSpread2,					");
				
				insQry.append("		      isActive,						");
				insQry.append("		      ?,							"); //updatedBy
				insQry.append("		      GETDATE(),					");
				insQry.append("		      authorizedBy,					");
				insQry.append("		      authorizedDate,				");
				insQry.append("		      outwardFlag					");
				insQry.append("		FROM								");
				insQry.append("			  GroupCurrencyRate				");
				insQry.append("		WHERE								");
				insQry.append("			  sendCurrencyCode		= ?		"); //sendCurrencyCode
				insQry.append("		AND	  recvCurrencyCode		= ?		"); //recvCurrencyCode
				insQry.append("		AND	  groupId				= ?		"); //groupId
				insQry.append("		AND	  currRateId NOT IN(			");
				insQry.append("				SELECT						");
				insQry.append("				 currRateId					");
				insQry.append("				FROM GroupCurrencyRate		");
				insQry.append("		WHERE								");
				insQry.append("			  sendCurrencyCode		= ?		"); //sendCurrencyCode
				insQry.append("		AND	  recvCurrencyCode		= ?		"); //recvCurrencyCode
				insQry.append("		AND	  groupId				= ?		"); //groupId
				insQry.append("				GROUP BY currRateId			");
				insQry.append("				HAVING (COUNT(currRateId) > 1)))	");

				//quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)grpCtryCurrencyInfo.get(x+1)); //conversionRate
				paramTypes.add(0);
				params.add((String)listData.get(1));   //updatedBy
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x-1)); //sendCurrencyCode
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x)); //recvCurrencyCode
				paramTypes.add(0);
				params.add((String)listData.get(0));   //groupId
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x-1)); //sendCurrencyCode
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x)); //recvCurrencyCode
				paramTypes.add(0);
				params.add((String)listData.get(0));   //groupId
				paramTypes.add(0);

				//paramsList.add(params);
				//paramTypesList.add(paramTypes);
			}

			try
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)listData.get(0));

				Logger.log(" modifyGroupCurrencyRate Update quries : "+ quries.toString() + "\n paramsList : "+ paramsList + "\n insertResult : " + insertResult, "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in modifyGroupCurrencyRate Inner", "KCBCurrencyExRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCurrencyRate Outer", "KCBCurrencyExRate.java", " KCBCurrencyExRate", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}
		return insertResult;
	}


	
	public ArrayList<String[]> getGroupActiveSlabDetails(String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList<String[]> result 	= new ArrayList<String[]>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.currRateId,				");
		query.append("		a.groupId,					");
		query.append("		a.sendCountryCode,			");
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		a.sendModeCode,				");
		query.append("		a.programCode,				");
		query.append("		a.roleId,					");
		query.append("		a.rangeFrom,				");
		query.append("		a.rangeTo,					");
		query.append("		a.conversionRate,			");
		query.append("		a.groupTxnSpread,			");
		query.append("		a.isGroupSpreadApplicable,	");
		query.append("		a.rgTxnSpread,				");
		query.append("		a.isRGSpreadApplicable,		");
		query.append("		a.totalSpread,				");
		query.append("		a.flatPercFlag,				");
		query.append("		b.roleName,					");
		query.append("		b.roleType,					");
		query.append("		a.outwardFlag,				");
		query.append("		d.country,					");
		query.append("		a.txnSpread1,				");
		query.append("		a.txnSpread2				");
		query.append(" FROM								");
		query.append("		GroupCurrencyRate a,		");
		query.append("		role_mst b,					");
		query.append("		GroupCountryCurrency c,		");
		query.append("		Country d,					");
		query.append("		GroupCountryCurrencySendModeProgram e	");
		query.append(" WHERE									");
		query.append("		a.roleId = b.roleId					");
		query.append(" AND	a.sendCountryCode = c.countryCode	");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.groupId = c.groupId 				");
		query.append(" AND a.sendCountryCode = e.countryCode 	");
		query.append(" AND a.groupId  = e.groupId				");
		query.append(" AND a.sendCurrencyCode = e.currencyCode	");
		query.append(" AND a.sendModeCode = e.sendModeCode		");
		query.append(" AND a.programCode = e.programCode		");
		query.append(" AND e.isActive = 'Y'						");
		query.append(" AND  c.isActive = 'Y'					");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	d.isActive = 'Y'					");
		query.append(" AND	a.groupId  = ?						");
		query.append(" AND	a.sendmodecode = 'ACH'				");
		query.append(" AND	a.programcode = 'FER'				");
		query.append(" AND	a.rangeFrom = '1.00'				");
		query.append(" AND	a.recordStatus = 'A'				");
		query.append(" ORDER BY a.updatedDate desc	   			");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getGroupActiveSlabDetails :: query : " + query + "\n params : " + params + "\n result : " + result.size(), "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupActiveSlabDetails", "KCBCurrencyExRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList<String []> getExchangeRate(String groupId,String sendModeCode,String programCode)
	{
		StringBuffer query				= new  StringBuffer();
		ArrayList<String []> result		= new  ArrayList<String []>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT                      	  							 ");
		query.append("     	sendCountryCode,      								 "); //0
		query.append("     	sendCurrencyCode,     								 "); //1
		query.append("     	recvCountryCode,      								 "); //2
		query.append("     	recvCurrencyCode,     								 "); //3
		query.append("     	conversionRate,       								 "); //4
		query.append("     	totalspread,           								 "); //5
		query.append("     	CONVERT(VARCHAR(20), updatedDate, 113),           	 "); //6
		query.append("     	programCode,       							  	 	 "); //7
		query.append("     	flatPercFlag,	           							 "); //8
		query.append("     	outwardFlag								           	 "); //9
		query.append(" FROM                    		  							 ");
		query.append("		(SELECT                       						 ");
		query.append("			a.*,											 ");
		query.append("          ROW_NUMBER()   		  							 ");
		query.append("				OVER (PARTITION BY                       	 ");
		query.append("					sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode			 			 ");
		query.append("					ORDER BY CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) DESC ");
		query.append("		) As RN												 ");
		query.append("		FROM                      					 		 ");
		query.append("			GroupCurrencyRate a,Country b, GroupCountryCurrencySendModeProgram c	 ");
		query.append("		WHERE							  					 ");
		query.append("			a.sendCountryCode = b.countryCode				 ");

		query.append("	AND a.sendCountryCode = c.countryCode 					 ");	
		query.append("	AND a.groupId  = c.groupId								 ");
		query.append("	AND a.sendCurrencyCode = c.currencyCode					 ");		
		query.append("	AND a.sendModeCode = c.sendModeCode						 ");
		query.append("	AND a.programCode = c.programCode						 ");
		query.append("	AND c.isActive = 'Y'									 ");

		query.append("		AND a.groupId = ?                  					 ");
		
		if(!sendModeCode.equals(""))
			query.append("		AND a.sendModeCode = ?							 ");
		
		query.append("		AND a.programCode = ?								 ");
		query.append("		AND a.isActive ='Y' 								 ");
		query.append("		AND b.isActive ='Y' 								 ");
		query.append("		AND recordStatus = 'A'      						 ");
		query.append("		) As currRate						 		 		 ");
		query.append(" WHERE							  						 ");
		query.append("		RN=1							  					 ");
		query.append("		ORDER BY sendModeCode							  	 ");

		params.add(groupId);
		paramTypes.add(0);
		if(!sendModeCode.equals(""))
		{
			params.add(sendModeCode);
			paramTypes.add(0);
		}
		
		params.add(programCode);
		paramTypes.add(0);

		try	
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getExchangeRate :: query : " + query + "\n params : " + params + "\n result : " + result.size(), "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("ERROR IN getExchangeRate :: ", "KCBCurrencyExRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL);
		}

		return result;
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
			Logger.log("Error in checkDaemonStatus", "KCBCurrencyExRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
		
	public String  getAuthToken(String groupid) 
	{
	
				HashMap<String, String> resultHM = new HashMap<String, String>();
				String respResult="";
				APIHandler api = new APIHandler(groupid, "KCB_AUTHTOKEN");
				api.getIntegrationDetails(api.getGroupId(), api.getApiName());
			
				
				if("Y".equals(api.getIntgCallFlag()))
				{
					Logger.log("Inside getIntgCallFlag: "+  api.getIntgCallFlag(), "API_Integrations.java", "KCB_AUTH_TOKEN_Integrations", null, Logger.INFO, groupid);
					
					api.setReqMethod("POST");	
			
					IntegrationsController intgCntrl = new IntegrationsController();
			
					HashMap<String,String> propMap = new HashMap<String,String>();
			
					String readTimeOut = "",connectionTimeOut = "",userName="",password="";			
					
					try
					{
						propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in TU_Integration getApiPropDetails()  ", "API_Integrations.java","RIBSESSION_Integrations", t, Logger.CRITICAL, api.getGroupId());
					}
					
					Logger.log("Inside propMap not null : " + propMap , "API_Integrations.java", "RIBSESSION_Integrations", null, Logger.INFO, groupid);
				
					if(null != propMap && propMap.size() > 0)
					{
						readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
						connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
						userName = propMap.get("userName") == null ? "" : propMap.get("userName");
						password = propMap.get("password") == null ? "" : propMap.get("password");
					}
					else
					{
						Logger.log("FIBENEIntegration  Api  properties not found  ", "API_Integrations.java", "RIBSESSION_Integrations", null, Logger.INFO, groupid);
					}
					
					Logger.log("\n  readTimeOut "+ readTimeOut + "\n connectionTimeOut"+ connectionTimeOut, "API_Integrations.java", "RIBSESSION_Integrations", null, Logger.INFO,api.getGroupId());
					
					api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
					api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
					
					com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
					String userCredentials = userName + ":" + password;
					String basicAuth = new String(base64.encodeString(userCredentials));
					
					HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
					reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
					reqPropertyMap.put("Authorization", "Basic "+ basicAuth);
					api.setReqPropertyMap(reqPropertyMap);	
					
					
					HashMap<String, String> parsedResponse = new HashMap<String, String>();
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					int insertResult = 1;
					String res="";
					if(insertResult > 0)
					{
						if("N".equals(api.getStopFlag()))
						{
							Logger.log("After api.getStopFlag() :"+api.getStopFlag(), "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO, groupid);
							
							res = api.executeApi();
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO, groupid);	
						}
						
						if(res!=null &&  !"".equals(res))
						{
							try 
							{
								reqData.add(res);
								parsedResponse = trjsonp.readJSONRequestData(reqData);
								
								respResult=(String)parsedResponse.get("access_token");
							} 
							catch (Exception e) 
							{
								Logger.log("Error in reading response " + res + "\n api : " + api.toString(), "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.CRITICAL,groupid);	
							}
						}
						Logger.log("KCB_AUTHTOKENIntegration convertXMLToHashMap resultHM : " + resultHM , "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO, groupid);	
								
					}
					else
					{
						Logger.log("KCB_AUTHTOKENIntegration Error in insert rib session data : "  + reqData , "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO, groupid);
					}
				}
				else
				{
					Logger.log("KCB_AUTHTOKENIntegration  is stopped due to issues " + api.toString() , "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO, groupid);
				}		
				
				
				return respResult;
			}
		
		private ArrayList<String> getCurrencyRate(String authtoken,String country)
		{
			// execution from here
			String groupId="KCB";
			String formattedSOAPResponse = "";
			String requestXML = "";
			
			Date date = new Date(); 
			Timestamp ts1=new Timestamp(date.getTime());
			Long timestampVal=ts1.getTime();
			Logger.log("timestampVal :"+timestampVal, "KCBCurrencyExRate.java","KCBCurrencyExRate", null, Logger.INFO);
			String messageTimeStamp=timestampVal.toString().substring(0,12);

			ArrayList<String> reqResp=new ArrayList<String>();
			
			APIHandler api = new APIHandler(groupId, "KCB_CURRENCRY_EXRATE");
			api.getIntegrationDetails(api.getGroupId(), api.getApiName());
			
			if("Y".equals(api.getIntgCallFlag()))
			{
				api.setReqMethod("POST");
				
				//specific for IMPS
				api.setPostQueryParamFlag(false);
				
				HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
				//reqPropertyMap.put("Accept", "application/json");
				
				HashMap<String,String> propMap = new HashMap<String,String>();
				
				IntegrationsController intgCntrl = new IntegrationsController();
				
				try
				{
					propMap = intgCntrl.getApiPropDetails(groupId,"KCB_CURRENCRY_EXRATE");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in GMTAddDocument   ", "KCBCurrencyExRate.java","KCBCurrencyExRate", t, Logger.CRITICAL, groupId);
				}
				
				String readTimeOut = "", connectionTimeOut = "",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",channelCode="",channelName="",routeCode="",serviceMode="",subscribeEvents="",callBackURL="",multiCurrency="",companyCode="";
				if(null != propMap && propMap.size() > 0)
				{
					featureCode =  propMap.get("featureCode") == null ? "" :  propMap.get("featureCode");
					featureName =  propMap.get("featureName") == null ? "" :  propMap.get("featureName");
					serviceCode =  propMap.get("serviceCode") == null ? "" :  propMap.get("serviceCode");
					serviceName = propMap.get("serviceName") == null ? "" :  propMap.get("serviceName");
					serviceSubCategory = propMap.get("serviceSubCategory") == null ? "" :  propMap.get("serviceSubCategory");
					minorServiceVersion = propMap.get("minorServiceVersion") == null ? "" :  propMap.get("minorServiceVersion");
					channelCode = propMap.get("channelCode") == null ? "" :  propMap.get("channelCode");
					channelName = propMap.get("channelName") == null ? "" :  propMap.get("channelName");
					routeCode = propMap.get("routeCode") == null ? "" :  propMap.get("routeCode");
					serviceMode = propMap.get("serviceMode") == null ? "" :  propMap.get("serviceMode");
					subscribeEvents = propMap.get("subscribeEvents") == null ? "" :  propMap.get("subscribeEvents");
					callBackURL = propMap.get("callBackURL") == null ? "" :  propMap.get("callBackURL"); 
					multiCurrency = propMap.get("multiCurrency") == null ? "" :  propMap.get("multiCurrency");
					companyCode = propMap.get("companyCode") == null ? "" :  propMap.get("companyCode"); 
					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api  properties not found  GMTAddDocument : " , "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO,groupId);
				}
				
				
				reqPropertyMap.put("Content-Type", "application/json");
				reqPropertyMap.put("accept", "application/json");
				reqPropertyMap.put("Authorization", "Bearer "+authtoken);
				api.setReqPropertyMap(reqPropertyMap);
				
				api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
				api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
				
						ArrayList<String> reqValueList = new ArrayList<String>();	
						
						reqValueList.add(messageTimeStamp); // messageID 0
						reqValueList.add(featureCode); //featureCode  1
						reqValueList.add(featureName); //featureName 2
						reqValueList.add(serviceCode); //serviceCode 3
						reqValueList.add(serviceName); //serviceName 4
						reqValueList.add(serviceSubCategory); //serviceSubCategory 5
						reqValueList.add(minorServiceVersion); //minorServiceVersion 6
						reqValueList.add(channelCode); //channelCode 7
						reqValueList.add(channelName); //channelName 8
						reqValueList.add(routeCode); //routeCode 9
						reqValueList.add(messageTimeStamp); //timeStamp 10
						reqValueList.add(serviceMode); //serviceMode 11
						reqValueList.add(subscribeEvents); //subscribeEvents 12
						reqValueList.add(callBackURL); //callBackURL 13
						reqValueList.add(multiCurrency); //multiCurrency 14
						reqValueList.add(country); //currencyCode 15
						reqValueList.add(companyCode); //companyCode 16
						
						api.setReqValueList(reqValueList);	
						
						
						String res = "";

						api.setRequestBodyData();
						
						requestXML=api.getRequestBody();
						
						Logger.log("requestXML :" + requestXML+":", "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO,groupId);
						
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
							
							Logger.log("res : " + res , "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO,groupId);
							
							
							formattedSOAPResponse = res;
							Logger.log("Output String :"+formattedSOAPResponse, "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO,groupId);
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO,groupId);	
						}
				
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO,groupId);
			}
			
			
			reqResp.add(requestXML);
			reqResp.add(formattedSOAPResponse);
			return reqResp;
		}
		
		public void processGetCurrencryExRateDaemon()
		{
			String toCountryArray[] = {"USD"};
			String quotecurrency = "KES", toCountry = "", msg = "";
			String groupId="KCB";
			String method="POST";
			String marketDescription = "",invertedFlag="",sellRate = "",marketCode = "",midrevalRate = "",buyRate = "";
			ArrayList<String> rationalFXResponse= new ArrayList<String>();
			ArrayList daemonResult = new ArrayList();
			String daemonStatus = "0", daemonIsActive = "N";
			try
			{
				daemonResult = checkDaemonStatus(groupId, "KCB_CURRENCY_EXRATE_DAEMON");
			}
			catch(Exception e)
			{
				Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "KCBCurrencyExRate.java", "KCBCurrencyExRate", e, Logger.CRITICAL, groupId);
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
			
			Logger.log("KCB_CURRENCY_EXRATE_DAEMON Daemon() >> Status " + daemonStatus + " KCB_CURRENCY_EXRATE_DAEMON Daemon Active " + daemonIsActive, "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO, groupId);
			if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
			{
				for(int i=0; i < toCountryArray.length; i++)
				{
					
					toCountry = toCountryArray[i];
	
					try
					{
						String getTokenValue=getAuthToken(groupId);
	
						rationalFXResponse=(ArrayList<String>)getCurrencyRate(getTokenValue,toCountry);
						Logger.log(" KCB XE Response : " + rationalFXResponse, "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
					}
					catch (Exception e)
					{
						Logger.log(" Error Inner : " + e, "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.CRITICAL);
					}
					
					if(rationalFXResponse.size()>0)
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						String responseValue=(String)rationalFXResponse.get(1);
						if(responseValue.contains("T.T."))
						{
							try
							{
								ArrayList<String> ReqData = new ArrayList<String>();
								ReqData.add(responseValue);
								Map responseHm = trjsonp.readJSONRequestData(ReqData);
								
								String responsePayload		= (String)responseHm.get("responsePayload");
								Logger.log("responsePayload :"+responsePayload, "secure/getKCBEXRate.jsp", "KCBCurrencyExRate", null, Logger.INFO);
								
								ArrayList<String> ReqData1 = new ArrayList<String>();
								ReqData1.add(responsePayload);
								Map responseHm1 = trjsonp.readJSONRequestData(ReqData1);
								String currencyRate = (String)responseHm1.get("currencyDetails");
								Logger.log("currencyRate :"+currencyRate, "secure/getKCBEXRate.jsp", "KCBCurrencyExRate", null, Logger.INFO);
								
								String currencyRateValue=currencyRate.substring(1,currencyRate.length()-1).replace("},{","}#{");
								
								String[] currencyRateObj=currencyRateValue.split("#");
								
								for(int j=0;j<currencyRateObj.length;j++)
								{
									Logger.log("currencyRateObj"+j+" :"+currencyRateObj[j], "secure/getKCBEXRate.jsp", "KCBCurrencyExRate", null, Logger.INFO);
									if(currencyRateObj[j]!=null && currencyRateObj[j].contains("T.T."))
									{
										ArrayList<String> ReqData2 = new ArrayList<String>();
										ReqData2.add(currencyRateObj[j]);
										Map responseHm2 = trjsonp.readJSONRequestData(ReqData2);
										marketDescription = (String)responseHm2.get("marketDescription");
										invertedFlag = (String)responseHm2.get("invertedFlag");
										sellRate = (String)responseHm2.get("sellRate");
										marketCode = (String)responseHm2.get("marketCode");
										midrevalRate = (String)responseHm2.get("midrevalRate");
										buyRate = (String)responseHm2.get("buyRate");
										Logger.log("marketDescription  :"+marketDescription+" invertedFlag  :"+invertedFlag+" sellRate  :"+sellRate+" marketCode  :"+marketCode+" midrevalRate  :"+midrevalRate+" buyRate  :"+buyRate, "secure/getKCBEXRate.jsp", "KCBCurrencyExRate", null, Logger.INFO);
									}
									
								}
							}
							catch (Exception e)
							{
								Logger.log("Error in parsing getXExchangeRate Response : ", "KCBCurrencyExRate.java", "KCBCurrencyExRate", e, Logger.CRITICAL);
							}
						}
	
						ArrayList<String> KcbXERateData 				= new ArrayList<String>();
						int XERateDataInsertId				= -1;
	
						KcbXERateData.add("KCB");						//0
						KcbXERateData.add("SYSTEM");					//1
						KcbXERateData.add(rationalFXResponse.get(0));	//2
						KcbXERateData.add(rationalFXResponse.get(1));	//3
						KcbXERateData.add(marketDescription);	//4
						KcbXERateData.add(invertedFlag);		//5
						KcbXERateData.add(sellRate);			//6
						KcbXERateData.add(marketCode);			//7
						KcbXERateData.add(buyRate);				//8
						KcbXERateData.add(midrevalRate);        //9
						KcbXERateData.add(method);				//10
						
	
						try
						{
							XERateDataInsertId = insertKCBXERateData(KcbXERateData);
						}
						catch(Throwable t)
						{
							XERateDataInsertId = -1;
							Logger.log(" Error in calling insertXERateData : ", "KCBCurrencyExRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL);
						}
	
						if(XERateDataInsertId != -1 )
						{
							Logger.log(" XExchange Rate Record inserted Successfully ", "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
						}
						else
						{
							Logger.log(" Fail to insert XExchange Rate Record ", "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
						}
	
						if(!(midrevalRate.equals("") || toCountry.equals("")))
						{
							/*if(midrevalRate.substring(midrevalRate.indexOf('.')+1,midrevalRate.length()).length() > 2)
							{
								midrevalRate = midrevalRate.substring(0,midrevalRate.indexOf('.')+3);
							}*/
							
							ArrayList<String> listData			= new ArrayList<String>();
							ArrayList<String> selectedCorridor 	= new ArrayList<String>();
							int result					= -1;
							
							listData.add("KCB"); 	//0 groupId
							listData.add("SYSTEM"); //1 updatedBy
	
							selectedCorridor.add(toCountry); 	 //0 sendCurrencyCode
							selectedCorridor.add(quotecurrency); //1 recvCurrencyCode
							selectedCorridor.add(midrevalRate);	 //2 conversionRate
	
							try
							{
								result = modifyGroupCurrencyRateMaker(selectedCorridor, listData);
							}
							catch(Throwable t)
							{
								Logger.log("Error in modifyGroupCurrencyRateMaker" , "KCBCurrencyExRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL);
							}
	
							if(result == -9)
							{
								msg = "duplicate";
							}
							else
							{
								if(result == -1)
								{
									msg = "fail";
								}
								else
								{
									msg = "success";
								}
							}
	
							Logger.log(" selectedCorridor : " + selectedCorridor.size() + "\n msg : " + msg + "\n listData : " + listData.size() + "\n result : " + result, "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
						}
						else
						{
							Logger.log(" mid or to is blank : " , "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
						}
					}
					else
					{
						Logger.log(" No response from XE : " , "KCBCurrencyExRate.java", "KCBCurrencyExRate", null, Logger.INFO);
					}
				}//for end here
			
			}//If end here
			
		}
		
	

}
