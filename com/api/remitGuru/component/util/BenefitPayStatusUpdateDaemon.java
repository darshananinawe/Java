package com.api.remitGuru.component.util;

import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.EzRemitIntegrationController;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.HblIntegrationController;
import com.api.remitGuru.web.controller.HelloPaisaIntegrationController;
import com.api.remitGuru.web.controller.MoneygramIntegrationController;
import com.api.remitGuru.web.controller.SwiftXIntegrationController;
import com.api.remitGuru.web.controller.IMEIntegrationController;
import com.api.remitGuru.web.controller.ARPIntegrationController;
import com.api.remitGuru.web.controller.TerrapayIntegrationController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.UsiMoneyIntegrationController;
import com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser;
import com.api.remitGuru.webapi.service.ExchangeRate2;
import com.api.remitGuru.webapi.service.Transactions;

public class BenefitPayStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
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
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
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
			Logger.log("Error in checkDaemonStatus",  "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public ArrayList getBenefitPayPendingTxn(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT 									");
		query.append("		b.sendUserId,						");
		query.append("		b.sendAmount,						");
		query.append("		b.txnrefNo,							");
		query.append("		a.rgtn,								");
		query.append("		d.paymentId,						");//4
		query.append("		a.statusCode,						");//5
		query.append("		b.programCode,						");//6
		query.append("		d.callbackResponse,					");//7
		query.append("		d.responseCode,						");//8
		query.append("		d.createdDate						");//9
		query.append(" FROM										");
		query.append("		Transactions b,						");
		query.append("		TransactionStatusDetails a,			");
		query.append("		BenefitPayReqResDtls d				");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND	b.rgtn = d.rgtn					");
		query.append("		AND	a.rgtn = d.rgtn					");
		query.append("	and DATEADD(minute,-15, GETDATE()) > d.createdDate	");
		query.append("		AND b.sendGroupId = ?				");
		query.append("		AND a.statusCode = '101'			");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBenefitPayPendingTxn", "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateTransfastbenefitDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			benefitPaymentId			= ? ,		");//3
			updQry.append("			benefitResponseCode			= ? ,		");//4
			updQry.append("			benefitResultStatus			= ? ,		");//5
			updQry.append("			benefitStatusResponse		= ? ,		");//6
			updQry.append("			statusCode					= ? ,		");//7
			updQry.append("			substatusCode				= ? ,		");//8
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//9
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);			
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(9));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastbenefitDataAndStatusCode", "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastbenefitDataAndStatusCode", "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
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
		
	public HashMap parseBenfitResponse(String res)
	{
		HashMap<String, String> requestDataHm	= new HashMap<String, String>();
		
		try
		{
			org.json.JSONArray ary = new org.json.JSONArray(res);
		
			for (int i = 0; i < ary.length(); i++) 
			{
				JSONObject jsonobject = ary.getJSONObject(i);
			
				TransferRequestJSONParser trjsonp = new TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(jsonobject.toString());
				
				requestDataHm = trjsonp.readJSONRequestData(reqData);	
			}			
		}
		catch(Exception e)
		{
			Logger.log("Error in readJSONRequestData response  :" + res, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", e, Logger.CRITICAL);
		}
	
		return requestDataHm;		
	}
	
	private void callBenefitPayStatusUpdate(String strGroupId)
	{
		TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		String userId = "",txnSendAmount = "",txnrefNo = "",rgtn = "",paymentId = "",isComplianceApplicable="N";
		
		String programCode = "",callbackResponse = "";
		ArrayList benefitData = new ArrayList();
		ArrayList reqData = new ArrayList();
		
		reqData.add(strGroupId);
		
		try
		{
			benefitData = getBenefitPayPendingTxn(reqData);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in getBenefitPayPendingTxn" , "BenefitPayStatusUpdateDaemon.java", "BenefitAPyStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
		}
		
		Logger.log("benefitData size : "+benefitData.size() , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
		
		if(null != benefitData && benefitData.size() > 0)
		{
			for(int x = 0; x < benefitData.size(); x++)
			{
				String [] benTemp	= (String [])benefitData.get(x);
				
				userId 			= benTemp[0] == null ? "" : benTemp[0];
				txnSendAmount 	= benTemp[1] == null ? "" :benTemp[1];
				txnrefNo 		= benTemp[2] == null ? "" :benTemp[2];
				rgtn 			= benTemp[3] == null ? "" :benTemp[3];
				paymentId 		= benTemp[4] == null ? "" :benTemp[4];
				programCode 	= benTemp[6] == null ? "" :benTemp[6];
				callbackResponse = benTemp[7] == null ? "" :benTemp[7];
				
				Logger.log("userId :"+userId + " txnSendAmount :"+txnSendAmount+ " txnrefNo :"+ txnrefNo+ " rgtn :"+rgtn+ " paymentId :"+paymentId , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
			
				HashMap<String, String> resMap = new HashMap<String, String>();
		
				ArrayList txnData = new ArrayList();
		
				TransFastIntegrations tfint = new TransFastIntegrations();
		
				String apiResponse = "";
				
				if(!"".equals(paymentId) && "".equals(callbackResponse) && "FERINST".equals(programCode))
				{
					txnData.add(strGroupId);
					txnData.add(userId);
					txnData.add(txnSendAmount);
					txnData.add(txnrefNo);
					txnData.add("048");//currency COde
					txnData.add(rgtn);
					txnData.add(paymentId);
		
					try
					{
						apiResponse = tfint.benefitStatusIntegration(txnData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling requestDto.getGroupId() for ref no : " , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
					}
				}
		
				Logger.log("response : " + apiResponse, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
		
				if(null != apiResponse && !"".equals(apiResponse))
				{	
					String paymentID = "";
					String result = "";
					String responseCode = "";
					String responseText = "";
					String transactionID = "";
					String referenceID = "";
					String trackID = "";
					String amount = "";
					String UDF1 = "";
					String UDF2 = "";
					String UDF3 = "";
					String UDF4 = "";
					String UDF5 = "";
					String authCode = "";
					String postDate = "";
					String errorCode = "";
					String errorText = "";
					String UDF7 = "";
					String UDF9 = "";
						
					// modify the following to reflect your "Terminal Resourcekey"
					String terminalResourcekey  = "";
					
					TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

					HashMap<String,String> propMap = new HashMap<String,String>();

					String readTimeOut = "", connectionTimeOut = "", id = "", action = "", password = "", responseURL = "", errorURL = "";	

					try
					{
						propMap = transIntCntrl.getApiPropDetails(strGroupId,"BENEFIT_PAY_ENQUIRY");
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in benefit getApiPropDetails()  ", "BenefitPayStatusUpdateDaemon.java","BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL, strGroupId);
					}
					
					Logger.log("propMap : " + propMap , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.DEBUG,strGroupId);
				
					if(null != propMap && propMap.size() > 0)
					{
						readTimeOut 	  = propMap.get("readTimeOut") 		 == null ? "" : propMap.get("readTimeOut");
						connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");   ///These values are comes from UI tool reqResDtls tool.
						id 				  = propMap.get("id") 				 == null ? "" : propMap.get("id"); 
						action 			  = propMap.get("action") 			 == null ? "" : propMap.get("action");
			            password 		  = propMap.get("password") 		 == null ? "" : propMap.get("password");
			            terminalResourcekey = propMap.get("terminalResourcekey") 		 == null ? "" : propMap.get("terminalResourcekey");
			            responseURL 	  = propMap.get("responseURL") 		 == null ? "" : propMap.get("responseURL");
			            errorURL 		  = propMap.get("errorURL") 		 == null ? "" : propMap.get("errorURL");
					}
					else
					{
						Logger.log("BENIFIT_PAY_Integration  Api  properties not found  for userId  :", "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.DEBUG, strGroupId);
					}
						
					HashMap<String,String> plainResponseDataHM = parseBenfitResponse(apiResponse);
			
					String responseId = plainResponseDataHM.get("tranid") == null ? "" : plainResponseDataHM.get("tranid");
					
					String transData = plainResponseDataHM.get("trandata") == null ? "" : plainResponseDataHM.get("trandata");
					
					String status = plainResponseDataHM.get("status") == null ? "" : plainResponseDataHM.get("status");
					
					Logger.log("benfit final plainResponseDataHM  : "+plainResponseDataHM , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO, strGroupId);
						
					String plainTrandata = "";
					if(null != transData && !"".equals(transData))
					{
						try
						{
							plainTrandata = URLDecoder.decode(CryptoUtils.decryptBenefitAES(strGroupId, terminalResourcekey, transData),"UTF-8");
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in decryptBenefitAES  ", "BenefitPayStatusUpdateDaemon.java","BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL, strGroupId);
						}
					}
					
					Logger.log("benfit final plainTrandata  : "+plainTrandata , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO, strGroupId);
					
					if(plainTrandata != null && plainTrandata.length() > 0) 
					{
						if(plainTrandata != "")
						{
							/*Type type = new TypeToken<List<FinalResponseDTO>>() {}.getType();
							List<FinalResponseDTO> responseList = gson.fromJson(plainTrandata, type);
							FinalResponseDTO finalResponse = responseList.get(0);*/
							
							HashMap<String,String> responseDataHM = parseBenfitResponse(plainTrandata);
							
							Logger.log("benfit final hashmap  : "+responseDataHM , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO, strGroupId);
							/*
							[{"date":"23-02-2022","authRespCode":"00","authCode":"164934","transId":202205318887507,"trackId":"BT45821407170064","udf5":"","udf6":"","udf10":"","amt":"4.000","udf3":"","udf4":"","udf1":"","udf2":"","result":"CAPTURED","ref":"205350060118","udf9":"","paymentId":130202205318855369,"udf7":"null","udf8":""}]
							*/
							if(null != responseDataHM && responseDataHM.size() > 0)
							{
								paymentID = responseDataHM.get("paymentId") == null ? "" : responseDataHM.get("paymentId");
								result = responseDataHM.get("result") == null ? "" : responseDataHM.get("result");
								responseCode = responseDataHM.get("authRespCode") == null ? "" : responseDataHM.get("authRespCode");
								transactionID = responseDataHM.get("transId") == null ? "" : responseDataHM.get("transId");
								referenceID = responseDataHM.get("ref") == null ? "" : responseDataHM.get("ref");
								trackID = responseDataHM.get("trackId") == null ? "" : responseDataHM.get("trackId");
								amount = responseDataHM.get("amt") == null ? "" : responseDataHM.get("amt");
								UDF1 = responseDataHM.get("udf1") == null ? "" : responseDataHM.get("udf1");
								UDF2 = responseDataHM.get("udf2") == null ? "" : responseDataHM.get("udf2");
								UDF3 = responseDataHM.get("udf3") == null ? "" : responseDataHM.get("udf3");
								UDF4 = responseDataHM.get("udf4") == null ? "" : responseDataHM.get("udf4");
								UDF5 = responseDataHM.get("udf15") == null ? "" : responseDataHM.get("udf15");
								authCode = responseDataHM.get("authCode") == null ? "" : responseDataHM.get("authCode");
								postDate = responseDataHM.get("date") == null ? "" : responseDataHM.get("date");
								UDF7 = responseDataHM.get("udf7") == null ? "" : responseDataHM.get("udf15");
								UDF9 = responseDataHM.get("udf9") == null ? "" : responseDataHM.get("udf15");
							}
							
							if(null == paymentID || "".equals(paymentID))
							{
								paymentID = paymentId;
							}
					
							Logger.log("benfit final result  : "+result + " paymentID : "+paymentID + " responseCode : "+responseCode+ " trackID :"+trackID , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO, strGroupId);
							Logger.log("benfit token UDF7  : "+UDF7 + " UDF9 : "+UDF9, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO, strGroupId);

						}
						else
						{
							errorText = "Error in decryption";
						}
					} 	
		
					Logger.log("Payment Transaction :  for trackID : " +trackID , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
		
					if(null != trackID && !"".equals(trackID))
					{
						String strUserId = "";
						TransFastIntegrations tfIntegrations = new TransFastIntegrations();
						
						ArrayList txnDtlData = new ArrayList<>();
						
						ArrayList rgtnData = new ArrayList<>();
		
						try
						{
							rgtnData = txnQueryCntrl.getRGTN(trackID, strGroupId);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR: TRANSACTIONLIST Could Not Get Records By getRGTN() for rgtn : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
						}
		
						if(rgtnData != null && rgtnData.size() > 0)
						{
							String [] temp	= (String []) rgtnData.get(0);
							rgtn = temp[0];
							//strUserId = temp[2];
							strUserId = rgtn.substring(0,10);
						}
						

						com.api.remitGuru.web.controller.TransFastIntegrationsController transCnt = new com.api.remitGuru.web.controller.TransFastIntegrationsController ();
						int updTokenResult =-1;
						ArrayList benefitTokenReq = new ArrayList();
						
						if (null !=UDF7 && !"".equals(UDF7) && !"null".equalsIgnoreCase(UDF7))
						{
							Logger.log("Inside BenefitToken for "+strUserId+","+"UDF7 :" +UDF7 , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
							
							benefitTokenReq = new ArrayList();
							updTokenResult =-1;
							benefitTokenReq.add(strGroupId);
							benefitTokenReq.add(strUserId);
							benefitTokenReq.add(UDF7);
							benefitTokenReq.add("-7");
							
							try
							{
								updTokenResult = transCnt.updateBenefitTokenDtls(benefitTokenReq);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: updateBenefitTokenDtls " + strUserId, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
							}
							
							Logger.log("BenefitToken for "+strUserId+","+"Updated :" +updTokenResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
						}
						
						if (null !=UDF9 && !"".equals(UDF9))
						{
							if ("DELETED".equalsIgnoreCase(UDF9))
							{
								Logger.log("Inside DeleteToken for "+strUserId+","+"UDF9 :" +UDF9 , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
								
								benefitTokenReq = new ArrayList();
								updTokenResult =-1;
								benefitTokenReq.add(strGroupId);
								benefitTokenReq.add(strUserId);
								benefitTokenReq.add("");
								benefitTokenReq.add("-7");
								
								try
								{
									updTokenResult = transCnt.updateBenefitTokenDtls(benefitTokenReq);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: updateBenefitTokenDtls " + strUserId, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
								}
								
								Logger.log("DELETE BenefitToken for "+strUserId+","+"Deleted :" +updTokenResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);

							}
							else
							{
								Logger.log("UDF9 not match : " +UDF9 , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
							}
							
						}
						
						if(("CAPTURED".equals(result) || "SUCCESS".equals(result)) && "00".equals(responseCode))
						{		
							String amlCheckApplicable = EnvProperties.getPropertyValue("AML_CHECK_APPLICABLE") == null ? "False" : EnvProperties.getPropertyValue("AML_CHECK_APPLICABLE");
							
							String processingPartner="";
							ArrayList complianceResData = new ArrayList<>();
							String amlApiStatus="",amlTxnStatus="",amlReturn="",amlMessage="";
							String isAmlApplicable="N";
							 
							try
							{
								complianceResData = txnQueryCntrl.checkComplianceTxnFromRGTN(strGroupId,rgtn);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: checkComplianceTxnFromRGTN for rgtn : " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
							}

							if(complianceResData != null && complianceResData.size() > 0)
							{
								String [] temp	= (String []) complianceResData.get(0);
								isComplianceApplicable = temp[0];
								processingPartner = temp[2]==null ?"":temp[2];
							}
							
							if ("True".equalsIgnoreCase(amlCheckApplicable))
							{
								
								ArrayList statusUpdateData = new ArrayList<>();
								int upTpI2CStatus = -1;
								
								statusUpdateData.add(strGroupId);
								statusUpdateData.add(strUserId);
								statusUpdateData.add(rgtn);
								statusUpdateData.add(paymentID);		//3
								statusUpdateData.add(responseCode);	//4
								statusUpdateData.add(result);		//5
								statusUpdateData.add(plainTrandata);	//6
								statusUpdateData.add("101");// txn in progress
								statusUpdateData.add("");// sub status code
								statusUpdateData.add("N");//isreleased
								statusUpdateData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
								
								if ("TERRAPAY".equalsIgnoreCase(processingPartner))
								{
									TerrapayIntegrationController tpCnt= new TerrapayIntegrationController();
									try
									{
										upTpI2CStatus = tpCnt.updateTerrapayBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("MONEYGRAM".equalsIgnoreCase(processingPartner))
								{
									MoneygramIntegrationController mgCnt= new MoneygramIntegrationController();
									try
									{
										upTpI2CStatus = mgCnt.updateMoneygramBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("USIMONEY".equalsIgnoreCase(processingPartner))
								{
									UsiMoneyIntegrationController usiCnt= new UsiMoneyIntegrationController();
									try
									{
										upTpI2CStatus = usiCnt.updateUsiMoneyBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("HELLOPAISA".equalsIgnoreCase(processingPartner))
								{
									HelloPaisaIntegrationController hpCnt= new HelloPaisaIntegrationController();
									try
									{
										upTpI2CStatus = hpCnt.updateHelloPaisaBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("HBL".equalsIgnoreCase(processingPartner))
								{
									HblIntegrationController tpCnt= new HblIntegrationController();
									try
									{
										upTpI2CStatus = tpCnt.updateHblBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("BATELCO".equalsIgnoreCase(processingPartner))
								{
									TransFastIntegrationsController transfCnt = new TransFastIntegrationsController();
									
									ArrayList transfTxnData = new ArrayList<>();
									
									transfTxnData.add(strGroupId);//0
									transfTxnData.add(strUserId);//1
									transfTxnData.add(rgtn);//2
									transfTxnData.add(paymentID);//3
									transfTxnData.add(responseCode);//4
									transfTxnData.add(result);//5
									transfTxnData.add(plainTrandata);//6
									transfTxnData.add("101");// txn in progress //7
									transfTxnData.add("");// sub status code//8
									transfTxnData.add("-7");//9
									
									try
									{
										upTpI2CStatus = transfCnt.updateTransfastbenefitDataAndStatusCode(transfTxnData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("EZREMIT".equalsIgnoreCase(processingPartner))
								{
									EzRemitIntegrationController ezRemitCnt= new EzRemitIntegrationController();
									try
									{
										upTpI2CStatus = ezRemitCnt.updateEzRemitBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("SWIFTX".equalsIgnoreCase(processingPartner))
								{
									SwiftXIntegrationController swCnt= new SwiftXIntegrationController();
									try
									{
										upTpI2CStatus = swCnt.updateSwiftXBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateSwiftXBenefitDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("IME".equalsIgnoreCase(processingPartner))
								{
									IMEIntegrationController imeCnt= new IMEIntegrationController();
									
									try
									{
										upTpI2CStatus = imeCnt.updateImeBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateImeBenefitDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								else if ("ARP".equalsIgnoreCase(processingPartner))
								{
									ARPIntegrationController tpCnt= new ARPIntegrationController();
									try
									{
										upTpI2CStatus = tpCnt.updateArpBenefitDataAndStatusCode(statusUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateArpBenefitDataAndStatusCode for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
								}
								
								Logger.log("AML Update i2c Status rgtn - "+rgtn+",procPartner-"+processingPartner+",update Result:"+upTpI2CStatus , "API_Transactions.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);

								//call easenet integration
								ExchangeRate2 exAmlObj = new ExchangeRate2();
								HashMap<String, String> amlResMap = new HashMap<String, String>();
								try
								{
									amlResMap = exAmlObj.createEastnetTransaction(strGroupId,strUserId,rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling strGroupId for ref no : " + rgtn, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
								}
								if(null != amlResMap && amlResMap.size() > 0)
								{	
									amlApiStatus 	= amlResMap.get("apiStatus") == null ? "" : amlResMap.get("apiStatus") ;
									amlTxnStatus 	= amlResMap.get("action") == null ? "" : amlResMap.get("action").trim() ;
									amlReturn 		= amlResMap.get("return") == null ? "" : amlResMap.get("return") ;
									amlMessage 		= amlResMap.get("message") == null ? "" : amlResMap.get("message") ;
								}
								
								Logger.log("CreateEastnetTransaction response- "+rgtn+",return :"+amlReturn+",amlMessage:"+amlMessage, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO, strGroupId);

								// need to call status enquiry with delay mode
								
								String refNumber=rgtn;
								// Run second call in the background with 5s delay
								
								int intervalThread = Integer.parseInt(EnvProperties.getPropertyValue("THREAD_SLEEP_TIME") == null ? "5000" : EnvProperties.getPropertyValue("THREAD_SLEEP_TIME"));
								
								Logger.log("AML intervalThread- "+refNumber+",return :"+intervalThread, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO, strGroupId);

								HashMap<String, String> amlCheckStatus = new HashMap<String, String>();
								
				             	try
								{
				             		Thread.sleep(intervalThread);
									amlCheckStatus = exAmlObj.eastnetCheckStatus(strGroupId,strUserId,refNumber);
								}
								catch(Throwable t)
								{	
									Logger.log("AML ERROR  in calling eastnetCheckStatus for ref no : " + refNumber, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
								}
								
								Logger.log("AML Eastnet Check Status response- "+refNumber+",return :"+amlCheckStatus, "API_Transactions.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO, strGroupId);
							}
							else
							{
								//old code
								if("Y".equalsIgnoreCase(isComplianceApplicable))
								{
									//update Transaction status to 152 - txn in progress
									int updateCompResult= -1;
									ArrayList txnData1 = new ArrayList();

									txnData1.add(strGroupId);
									txnData1.add(rgtn);
									txnData1.add("151");//txn in Compliance
									txnData1.add(strUserId);

									try
									{
										updateCompResult = txnQueryCntrl.updateTransactionStatus(txnData1);
									}
									catch(Throwable t)
									{	
										Logger.log("Compliance- ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}

									Logger.log("Compliance-Payment Transaction : updateTransactionStatus for rgtn : " +rgtn + " updateCompResult : "+updateCompResult, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
								
									com.api.remitGuru.component.util.EventHandler eh = new com.api.remitGuru.component.util.EventHandler();
									eh.setGroupId(strGroupId);
									eh.setUserId(strUserId);
									eh.setRgtn(rgtn);
									eh.setEventName("ADMIN_MAIL_TXN_STATUS_151");
									eh.raiseEvent();
								}
								else
								{
									//update Transaction status to 152 - txn in progress
									int updateReult= -1;
									txnData = new ArrayList();
				
									txnData.add(strGroupId);
									txnData.add(rgtn);
									txnData.add("152");//txn in progress
									txnData.add(strUserId);
				
									try
									{
										updateReult = txnQueryCntrl.updateTransactionStatus(txnData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
				
									Logger.log("Payment Transaction : updateTransactionStatus for rgtn : " +rgtn + " updateReult : "+updateReult, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
				
									// if payment successful call transfast release api
									if(updateReult > 0)
									{
										ArrayList<String[]> rgtnData1 = new ArrayList<String[]>();
										try
										{
											rgtnData1  = txnQueryCntrl.getTransactionDtl(strGroupId, strUserId, rgtn); //txnQueryCntrl. //loginId
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
										}
										
										String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
												intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
												agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
												 subStatusCode = "", convSendAmount = "",sendModeCode = "",programCode1 = "",procPartner="";
										
										if(rgtnData1 != null && rgtnData1.size() > 0)
										{
											String [] temp1	= (String [])rgtnData1.get(0);			
											
											roleId 				= temp1[59] == null ? "" : temp1[59];
											
											sendCountryCode 	= temp1[5] == null ? "" : temp1[5];
											sendCurrencyCode 	= temp1[6] == null ? "" : temp1[6];
											recvCountryCode 	= temp1[24] == null ? "" : temp1[24];
											recvCurrencyCode 	= temp1[25] == null ? "" : temp1[25];
											sendAmount 			= temp1[7] == null ? "" : temp1[7];
											convSendAmount		= temp1[87] == null ? "" : temp1[87];
											convRate			= temp1[57] == null ? "" : temp1[57]; //temp[65] == null ? "" : temp[65];
											sendModeCode 		= temp1[8] == null ? "" : temp1[8];
											programCode1		= temp1[26] == null ? "" : temp1[26];
											procPartner			= temp1[133] == null ? "" : temp1[133];
										}
										
										if(procPartner!=null && !"".equals(procPartner))
										{
											if("TERRAPAY".equalsIgnoreCase(procPartner))
											{
												// update status Code and benefit responses in terrapay transaction details
												TerrapayIntegrationController terraCnt = new TerrapayIntegrationController();		
												txnData = new ArrayList<>();
												
												String terraTxnStatus="";
												int updResult = -1;
												
												txnData.add(strGroupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);		//3
												txnData.add(responseCode);	//4
												txnData.add(result);		//5
												txnData.add(plainTrandata);	//6
												txnData.add("152");// txn in progress 	//7
												txnData.add("");// sub status code		//8
												txnData.add("Y");// isrealesed		//9
												txnData.add("-7");						//10
												
												try
												{
													updResult = terraCnt.updateTerrapayBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateTerrapayBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
												
												Logger.log("INFO: S-updateTerrapayBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
											
												if(updResult>0)
												{
													Transactions txnObj=new Transactions();
													try
													{
														terraTxnStatus=txnObj.createTerrapayTransaction(strGroupId,strUserId,rgtn);
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR: Failed -createTerrapayTransaction:" + terraTxnStatus, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													Logger.log("INFO: Payment Success-updateTerrapayBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												}
											}
											else if("MONEYGRAM".equalsIgnoreCase(procPartner))
											{
												txnData = new ArrayList<>();
												
												com.api.remitGuru.web.controller.MoneygramIntegrationController mgCnt= new com.api.remitGuru.web.controller.MoneygramIntegrationController ();
												int tpUpBenefitResult=-1;
												String mgCommitStatus="";
												
												txnData.add(strGroupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);		//3
												txnData.add(responseCode);	//4
												txnData.add(result);		//5
												txnData.add(plainTrandata);	//6
												txnData.add("152");// txn in progress 	//7
												txnData.add("");// sub status code		//8
												txnData.add("Y");// isrealeased 9
												txnData.add("-7");						//10
												
												try
												{
													tpUpBenefitResult = mgCnt.updateMoneygramBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateMoneygramBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
												
												Logger.log("updateMoneygramBenefitDataAndStatusCode : tpUpBenefitResult :"+tpUpBenefitResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
													
												if(tpUpBenefitResult>0)
												{
													com.api.remitGuru.webapi.service.Transactions objTxn= new com.api.remitGuru.webapi.service.Transactions();
													try
													{
														mgCommitStatus=objTxn.commitMoneygramTransaction(strGroupId,strUserId,rgtn);
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR: Failed-commitMoneygramTransaction:" + mgCommitStatus, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													Logger.log("INFO:Payment-benefit-commitMoneygramTransaction status for rgtn "+rgtn+" is :"+mgCommitStatus , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
												}
											}
											else if ("HBL".equalsIgnoreCase(procPartner))
											{
												txnData = new ArrayList<>();
												HblIntegrationController hblCnt= new HblIntegrationController ();
												HashMap<String, String> hblCreteTxnMethodRes = new HashMap<String, String>();
												Transactions objTxn=new Transactions();
												int tpUpBenefitResult=-1;
												String mgCommitStatus="";
												
												txnData.add(strGroupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);		//3
												txnData.add(responseCode);	//4
												txnData.add(result);		//5
												txnData.add(plainTrandata);	//6
												txnData.add("152");// txn in progress 	//7
												txnData.add("");// sub status code		//8
												txnData.add("Y");// isrealeased 9
												txnData.add("-7");						//10					//10
												
												try
												{
													tpUpBenefitResult = hblCnt.updateHblBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR: calling updateHBLBenefitDataAndStatusCode rgtn: " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
												Logger.log("INFO: updateHBLBenefitDataAndStatusCode:"+tpUpBenefitResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
											
												if(tpUpBenefitResult>0)		
												{
													try
													{
														hblCreteTxnMethodRes=objTxn.createHblTransaction(strGroupId,strUserId,rgtn);
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR: Failed -createHblTransaction:" + hblCreteTxnMethodRes, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													Logger.log("INFO:Compliance Flow createHblTransaction status for rgtn "+rgtn+" is :"+hblCreteTxnMethodRes , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
												
													if(null !=hblCreteTxnMethodRes && hblCreteTxnMethodRes.size()>0)
													{
														String hblRefNumber= hblCreteTxnMethodRes.get("hblRefNumber") == null ? "": hblCreteTxnMethodRes.get("hblRefNumber");
														String hblResponseMessage= hblCreteTxnMethodRes.get("hblResponseMessage") == null ? "": hblCreteTxnMethodRes.get("hblResponseMessage");
														
														Logger.log("INFO:createHblTransaction for rgtn "+rgtn+", hblRefNumber :"+hblRefNumber +","+hblResponseMessage, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
													}
												}
											}
											else if("USIMONEY".equalsIgnoreCase(procPartner))
											{
												txnData = new ArrayList<>();
												com.api.remitGuru.web.controller.UsiMoneyIntegrationController mgCnt= new com.api.remitGuru.web.controller.UsiMoneyIntegrationController ();
												int usiUpBenefitResult=-1;
												String usiConfirmTxnStatus="";
												
												txnData.add(strGroupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);		//3
												txnData.add(responseCode);	//4
												txnData.add(result);		//5
												txnData.add(plainTrandata);	//6
												txnData.add("152");			// txn in progress 	//7
												txnData.add("");			// sub status code		//8
												txnData.add("Y");			// isrealeased 9
												txnData.add("-7");			//10
												
												try
												{
													usiUpBenefitResult = mgCnt.updateUsiMoneyBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateUsiMoneyBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
												
												Logger.log("updateUsiMoneyBenefitDataAndStatusCode : result- "+usiUpBenefitResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
													
												if(usiUpBenefitResult>0)
												{
													com.api.remitGuru.webapi.service.Transactions objTxn= new com.api.remitGuru.webapi.service.Transactions();
													try
													{
														usiConfirmTxnStatus=objTxn.confirmUsiMoneyTransaction(strGroupId,strUserId,rgtn);
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR: Failed-confirmUsiMoneyTransaction:" + usiConfirmTxnStatus, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													
													Logger.log("INFO:Payment-benefit-confirmUsiMoneyTransaction status for rgtn "+rgtn+" is :"+usiConfirmTxnStatus , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
												}
											}
											else if("HELLOPAISA".equalsIgnoreCase(procPartner))
											{
												txnData = new ArrayList<>();
												com.api.remitGuru.web.controller.HelloPaisaIntegrationController mgCnt= new com.api.remitGuru.web.controller.HelloPaisaIntegrationController ();
												int hpBenefitResult=-1;
												String hpConfirmQuoteRes="";
												
												txnData.add(strGroupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);		//3
												txnData.add(responseCode);	//4
												txnData.add(result);		//5
												txnData.add(plainTrandata);	//6
												txnData.add("152");			// txn in progress 	//7
												txnData.add("");			// sub status code		//8
												txnData.add("Y");			// isrealeased 9
												txnData.add("-7");			//10
												
												try
												{
													hpBenefitResult = mgCnt.updateHelloPaisaBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateHelloPaisaBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
												
												Logger.log("updateHelloPaisaBenefitDataAndStatusCode : result- "+hpBenefitResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
													
												if(hpBenefitResult>0)
												{
													ExchangeRate2 exObj=new ExchangeRate2();
													HashMap<String, String> hpCreateTxnRes = new HashMap<String, String>();

													try
													{
														hpCreateTxnRes=exObj.createAndConfirmHelloPaisaQuote(strGroupId,strUserId,rgtn,"ConfirmQuote");
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR: Failed -confirmHelloPaisaQuote:" + hpConfirmQuoteRes, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													
													Logger.log("INFO:Payment- I2C- confirmHelloPaisaQuote "+rgtn+" is :"+hpConfirmQuoteRes , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
												
													String resStatus="";
													
													if (null != hpCreateTxnRes && hpCreateTxnRes.size()>0)
													{
														resStatus	=	hpCreateTxnRes.get("HelloPaisaTransactionStatus") == null ? "" : hpCreateTxnRes.get("HelloPaisaTransactionStatus");
													}
													Logger.log("INFO ConfirmHelloPaisaQuote "+rgtn+" is :"+resStatus , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);

												}
											}
											else if("BATELCO".equalsIgnoreCase(procPartner))
										 	{
											// update status Code and benefit responses in transfast transaction details
												txnData = new ArrayList<>();
												int updResult = -1;
												
												txnData.add(strGroupId);//0
												txnData.add(strUserId);//1
												txnData.add(rgtn);//2
												txnData.add(paymentID);//3
												txnData.add(responseCode);//4
												txnData.add(result);//5
												txnData.add(plainTrandata);//6
												txnData.add("152");// txn in progress //7
												txnData.add("");// sub status code//8
												txnData.add("-7");//9
												
												try
												{
													updResult = updateTransfastbenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateTransfastbenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
												
												Logger.log("updateTransfastbenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
						
												
												String tfPIN = "";
												
												try
												{
													txnDtlData  = txnQueryCntrl.getTfPinFromRGTN(strGroupId,rgtn);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR: Could Not Get Records By getTfPinFromRGTN() for refno : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
												
												if(txnDtlData != null && txnDtlData.size() > 0)
												{
													String [] temp1	= (String []) txnDtlData.get(0);
													tfPIN = temp1[0] == null ? "" : temp1[0];
												}
												
												String releaseResp = "";
												
												try
												{
													releaseResp = tfIntegrations.releaseTransactionIntegration(strGroupId,strUserId,tfPIN);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
						
												Logger.log("transfast release result :  tfPIN :"+tfPIN +" releaseResp :"+releaseResp , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												
												if("SUCCESS".equals(releaseResp))
												{
													txnData = new ArrayList<>();
													
													updResult = -1;
													
													txnData.add(strGroupId);
													txnData.add(strUserId);
													txnData.add(rgtn);
													txnData.add(tfPIN);
													txnData.add("Y");
													txnData.add("-7");
													
													try
													{
														updResult = tfcntrl.updateTransfastTransactionDetails(txnData);
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR  in calling updateTransfastTransactionDetails for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													
													Logger.log("release : updateTransfastTransactionDetails : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
						
													if(updResult > 0)
													{
														
														GroupRiskLimitController grl = new GroupRiskLimitController();
														String limitApplicableFlag =  "P";
														limitApplicableFlag = grl.checkLimitApplicableFlag(strGroupId);
														
														String limitWithFeeFlag =  "N";
														limitWithFeeFlag = grl.getLimitWithFeeFlag(strGroupId);
														
														ArrayList<String> transactionData = new ArrayList<String>();

														transactionData.add(rgtn);//0
														transactionData.add(strGroupId);//1
														transactionData.add(strUserId);//2
														transactionData.add(strUserId);//3
														transactionData.add(roleId);//4
														transactionData.add(sendCountryCode);//5
														transactionData.add(sendCurrencyCode);//6
														transactionData.add(recvCountryCode);//7
														transactionData.add(recvCurrencyCode);//8
														
														if("N".equals(limitWithFeeFlag))
														{
															transactionData.add(convSendAmount);//9
														}
														else
														{
															transactionData.add(sendAmount);//9
														}
														
														transactionData.add(sendModeCode);//10
														transactionData.add(programCode1);//11
														transactionData.add(limitApplicableFlag);//12
														
														int result1	= -1;
														
														try
														{
															result1  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
														}
														catch(Throwable t)
														{	
															Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "BenefitPayStatusUpdateDaemon.java","BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
														}
												
														Logger.log( "updateSenderTransactionDetails result :  " + result1, "BenefitPayStatusUpdateDaemon.java","BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
														
													}
												}
												else
												{
													Logger.log("failed to release Transfast Transaction for ref no  : "+ trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												}
										 	}
										    else if("SWIFTX".equalsIgnoreCase(procPartner))
											{
												// update status Code and benefit responses in swiftx transaction details
												SwiftXIntegrationController swiftxCnt = new SwiftXIntegrationController();		
												txnData = new ArrayList<>();
													
												String swiftTxnStatus="";
												int updResult = -1;
													
												txnData.add(strGroupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);		//3
												txnData.add(responseCode);	//4
												txnData.add(result);		//5
												txnData.add(plainTrandata);	//6
												txnData.add("152");// txn in progress 	//7
												txnData.add("");// sub status code		//8
												txnData.add("Y");// isrealesed		//9
												txnData.add("-7");						//10
													
												try
												{
													updResult = swiftxCnt.updateSwiftXBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateSwiftXBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
													
												Logger.log("INFO: S-updateSwiftXBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												
												if(updResult>0)
												{
													Transactions txnObj=new Transactions();
													try
													{
														swiftTxnStatus=txnObj.createSwiftxTransaction(strGroupId,strUserId,rgtn);
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR: Failed -createTerrapayTransaction:" + swiftTxnStatus, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													Logger.log("INFO: Payment Success-updateTerrapayBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												}
											}
										    else if("IME".equalsIgnoreCase(procPartner))
										    {

												// update status Code and benefit responses in swiftx transaction details
												IMEIntegrationController imeCnt = new IMEIntegrationController();		
												txnData = new ArrayList<>();
													
												String imeTxnStatus="";
												int updResult = -1;
													
												txnData.add(strGroupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);		//3
												txnData.add(responseCode);	//4
												txnData.add(result);		//5
												txnData.add(plainTrandata);	//6
												txnData.add("152");// txn in progress 	//7
												txnData.add("");// sub status code		//8
												txnData.add("Y");// isrealesed		//9
												txnData.add("-7");						//10
													
												try
												{
													updResult = imeCnt.updateImeBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateImeBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
													
												Logger.log("INFO: S-updateImeBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												
												if(updResult>0)
												{
													Transactions txnObj=new Transactions();
													try
													{
														imeTxnStatus=txnObj.createImeTransaction(strGroupId,strUserId,rgtn);
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR: Failed -createImeTransaction:" + imeTxnStatus, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													Logger.log("INFO: Payment Success-updateImeBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												}
											
										    }
										    else if("ARP".equalsIgnoreCase(procPartner))
										    {
										    	// update status Code and benefit responses in arp transaction details
												ARPIntegrationController arpCnt = new ARPIntegrationController();		
												txnData = new ArrayList<>();
													
												String arpTxnStatus="";
												int updResult = -1;
													
												txnData.add(strGroupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);		//3
												txnData.add(responseCode);	//4
												txnData.add(result);		//5
												txnData.add(plainTrandata);	//6
												txnData.add("152");// txn in progress 	//7
												txnData.add("");// sub status code		//8
												txnData.add("Y");// isrealesed		//9
												txnData.add("-7");						//10
													
												try
												{
													updResult = arpCnt.updateArpBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateArpBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
													
												Logger.log("INFO: S-updateArpBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												
												if(updResult>0)
												{
													Transactions txnObj=new Transactions();
													try
													{
														arpTxnStatus=txnObj.createArpTransaction(strGroupId,strUserId,rgtn);
													}
													catch(Throwable t)
													{	
														Logger.log("ERROR: Failed -createArpTransaction:" + arpTxnStatus, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
													}
													Logger.log("INFO: Payment Success-updateArpBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
												}
										    }
										}
									}
								}
							}
						}
						else
						{
							// close the transaction as payment failed
		
							ArrayList<String[]> rgtnData1 = new ArrayList<String[]>();
							try
							{
								rgtnData1  = txnQueryCntrl.getTransactionDtl(strGroupId, strUserId, rgtn); //txnQueryCntrl. //loginId
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
							}
							
							String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
									intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
									agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
									statusCode = "", subStatusCode = "", convSendAmount = "",txnRefNo = "",sendModeCode = "",procPartner="";
							
							if(rgtnData1 != null && rgtnData1.size() > 0)
							{
								String [] temp	= (String [])rgtnData1.get(0);			
								
								roleId 				= temp[59] == null ? "" : temp[59];
								sendCountryCode 	= temp[5] == null ? "" : temp[5];
								sendCurrencyCode 	= temp[6] == null ? "" : temp[6];
								recvCountryCode 	= temp[24] == null ? "" : temp[24];
								recvCurrencyCode 	= temp[25] == null ? "" : temp[25];
								sendAmount 			= temp[7] == null ? "" : temp[7];
								convSendAmount		= temp[87] == null ? "" : temp[87];
								convRate			= temp[57] == null ? "" : temp[57]; //temp[65] == null ? "" : temp[65];
								sendModeCode 		= temp[8] == null ? "" : temp[8];
								programCode			= temp[26] == null ? "" : temp[26];
								procPartner			= temp [133] == null ? "" : temp[133];
							}
							
							GroupRiskLimitController grl = new GroupRiskLimitController();
							String limitApplicableFlag =  "P";
							limitApplicableFlag = grl.checkLimitApplicableFlag(strGroupId);
							
							String limitWithFeeFlag =  "N";
							limitWithFeeFlag = grl.getLimitWithFeeFlag(strGroupId);
							
							ArrayList<String> transactionData = new ArrayList<String>();
		
							transactionData.add(rgtn);//0
							transactionData.add(strGroupId);//1
							transactionData.add(strUserId);//2
							transactionData.add(strUserId);//3
							transactionData.add(roleId);//4
							transactionData.add(sendCountryCode);//5
							transactionData.add(sendCurrencyCode);//6
							transactionData.add(recvCountryCode);//7
							transactionData.add(recvCurrencyCode);//8
							if("N".equals(limitWithFeeFlag))
							{
								transactionData.add(convSendAmount);//9
							}
							else
							{
								transactionData.add(sendAmount);//9
							}
							transactionData.add(sendModeCode);//10
							transactionData.add(programCode);//11
							
							int result1	= -1;
							
							try
							{
								result1  = txnQueryCntrl.updateTransactionCancelStatus(transactionData);
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "BenefitPayStatusUpdateDaemon.java","BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
							}
							
							Logger.log( "Deleted result1 :  " + result1, "BenefitPayStatusUpdateDaemon.java","BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
							
							if (procPartner!=null & !"".equals(procPartner))
							{
								if("TERRAPAY".equals(procPartner))
								{
									TerrapayIntegrationController terraCnt = new TerrapayIntegrationController();		
									txnData = new ArrayList<>();
									
									String terraTxnStatus="";
									int updResult = -1;
									
									txnData.add(strGroupId);	//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(responseCode);	//4
									txnData.add(result);		//5
									txnData.add(plainTrandata);	//6
									txnData.add("301");// txn in progress 	//7
									txnData.add("30101");// sub status code		//8
									txnData.add("N");// is realeased		//9
									txnData.add("-7");						//10
									
									try
									{
										updResult = terraCnt.updateTerrapayBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTerrapayBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
									
									Logger.log("INFO: Payment Failure-updateTerrapayBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
								
								}
								else if("MONEYGRAM".equals(procPartner))
								{
									MoneygramIntegrationController mgCnt = new MoneygramIntegrationController();		
									txnData = new ArrayList<>();
									
									int updResult = -1;
									
									txnData.add(strGroupId);	//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(responseCode);	//4
									txnData.add(result);		//5
									txnData.add(plainTrandata);	//6
									txnData.add("301");// txn in progress 	//7
									txnData.add("30101");// sub status code		//8
									txnData.add("N");// is realeased		//9
									txnData.add("-7");						//10
									
									try
									{
										updResult = mgCnt.updateMoneygramBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateMoneygramBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
									
									Logger.log("INFO: Payment Failure-updateMoneygramBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
								
								}
								else if ("HBL".equals(procPartner))
								{

									txnData = new ArrayList<>();
									HblIntegrationController hblCnt= new HblIntegrationController ();
									HashMap<String, String> hblCreteTxnMethodRes = new HashMap<String, String>();
									Transactions objTxn=new Transactions();
									int tpUpBenefitResult=-1;
									String mgCommitStatus="";
									
									txnData.add(strGroupId);	//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(responseCode);	//4
									txnData.add(result);		//5
									txnData.add(plainTrandata);	//6
									txnData.add("301");// txn in progress 	//7
									txnData.add("30101");// sub status code		//8
									txnData.add("N");// isrealeased 9
									txnData.add("-7");						//10					//10
									
									try
									{
										tpUpBenefitResult = hblCnt.updateHblBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: calling updateHBLBenefitDataAndStatusCode rgtn: " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
									Logger.log("INFO: updateHBLBenefitDataAndStatusCode:"+tpUpBenefitResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId);
								
								}
								else if ("USIMONEY".equals(procPartner))
								{
									txnData = new ArrayList<>();
									com.api.remitGuru.web.controller.UsiMoneyIntegrationController mgCnt= new com.api.remitGuru.web.controller.UsiMoneyIntegrationController ();
									int usiUpBenefitResult=-1;
									String usiConfirmTxnStatus="";
									
									txnData.add(strGroupId);	//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(responseCode);	//4
									txnData.add(result);		//5
									txnData.add(plainTrandata);	//6
									txnData.add("301");			// txn in progress 	//7
									txnData.add("30101");			// sub status code		//8
									txnData.add("N");			// isrealeased 9
									txnData.add("-7");			//10
									
									try
									{
										usiUpBenefitResult = mgCnt.updateUsiMoneyBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateUsiMoneyBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
									Logger.log("updateUsiMoneyBenefitDataAndStatusCode : result- "+usiUpBenefitResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
								}
								else if ("HELLOPAISA".equals(procPartner))
								{
									txnData = new ArrayList<>();
									com.api.remitGuru.web.controller.HelloPaisaIntegrationController mgCnt= new com.api.remitGuru.web.controller.HelloPaisaIntegrationController ();
									int hpBenefitResult=-1;
									String usiConfirmTxnStatus="";
									
									txnData.add(strGroupId);	//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(responseCode);	//4
									txnData.add(result);		//5
									txnData.add(plainTrandata);	//6
									txnData.add("301");			// txn in progress 	//7
									txnData.add("30101");			// sub status code		//8
									txnData.add("N");			// isrealeased 9
									txnData.add("-7");			//10
									
									try
									{
										hpBenefitResult = mgCnt.updateHelloPaisaBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateHelloPaisaBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
									Logger.log("updateHelloPaisaBenefitDataAndStatusCode for rgtn "+rgtn+",result:"+hpBenefitResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
								}
								else if ("BATELCO".equals(procPartner))
								{
									ArrayList txnTransData = new ArrayList<>();
									
									int updTransResult = -1;
									
									txnTransData.add(strGroupId);//0
									txnTransData.add(strUserId);//1
									txnTransData.add(rgtn);//2
									txnTransData.add(paymentID);//3
									txnTransData.add(responseCode);//4
									txnTransData.add(result);//5
									txnTransData.add(plainTrandata);//6
									txnTransData.add("301");// cancel//7
									txnTransData.add("30101");// sub status code//8
									txnTransData.add("-7");//9
									
									try
									{
										updTransResult = updateTransfastbenefitDataAndStatusCode(txnTransData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfastbenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
									
									Logger.log("updateTransfastbenefitDataAndStatusCode : updResult :"+updTransResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
										
									if("BT".equals(strGroupId) || "BPI".equals(strGroupId))
									{
										ArrayList<String[]> txnDtlData1 = new ArrayList<String[]>();	
										String tfPIN = "";
										
										try
										{
											txnDtlData1  = txnQueryCntrl.getTfPinFromRGTN(strGroupId,rgtn);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: Could Not Get Records By getTfPinFromRGTN() for refno : " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
										}
										
										if(txnDtlData1 != null && txnDtlData1.size() > 0)
										{
											String [] temp	= (String []) txnDtlData1.get(0);
											tfPIN = temp[0] == null ? "" : temp[0];
										}
										
										if(null != tfPIN  &&  !"".equals(tfPIN))
										{	
											String cancelResp = "";
											
											try
											{
												cancelResp = tfIntegrations.cancelTransactionIntegration(strGroupId,strUserId,tfPIN,"156");
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
											}
									
											Logger.log(" tfPIN :"+tfPIN +" cancelResp :"+cancelResp , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
											
											if("SUCCESS".equals(cancelResp))
											{
												Logger.log("Transaction cancelled at transfast." , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
											
												txnData = new ArrayList<>();
												
												int updResult1 = -1;
												
												txnData.add(strGroupId);
												txnData.add(strUserId);
												txnData.add(rgtn);
												txnData.add(tfPIN);
												txnData.add("Y");
												txnData.add("-7");
												
												try
												{
													updResult1 = tfcntrl.updateTransfastCancelTxn(txnData);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateTransfastCancelTxn for ref no : " + rgtn, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
												}
												
												Logger.log("updateTransfastTransactionDetails : updResult1 :"+updResult1 , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
											}
										}
									}
									
								}
								else if("SWIFTX".equals(procPartner))
								{
									SwiftXIntegrationController swiftxCnt = new SwiftXIntegrationController();		
									txnData = new ArrayList<>();
								
									int updResult = -1;
									
									txnData.add(strGroupId);	//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(responseCode);	//4
									txnData.add(result);		//5
									txnData.add(plainTrandata);	//6
									txnData.add("301");// txn in progress 	//7
									txnData.add("30101");// sub status code		//8
									txnData.add("N");// is realeased		//9
									txnData.add("-7");						//10
									
									try
									{
										updResult = swiftxCnt.updateSwiftXBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateSwiftXBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
									
									Logger.log("INFO: Payment Failure-updateSwiftXBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
								
								}
								else if("IME".equals(procPartner))
								{
									IMEIntegrationController imeCnt = new IMEIntegrationController();		
									txnData = new ArrayList<>();
								
									int updResult = -1;
									
									txnData.add(strGroupId);	//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(responseCode);	//4
									txnData.add(result);		//5
									txnData.add(plainTrandata);	//6
									txnData.add("301");// txn in progress 	//7
									txnData.add("30101");// sub status code		//8
									txnData.add("N");// is realeased		//9
									txnData.add("-7");						//10
									
									try
									{
										updResult = imeCnt.updateImeBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateImeBenefitDataAndStatusCode for ref no : " + trackID, "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL,strGroupId);
									}
									
									Logger.log("INFO: Payment Failure-updateImeBenefitDataAndStatusCode : updResult :"+updResult , "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,strGroupId.toUpperCase());
								
								}
							}//procPartner
								
						}
					}
				}
			}
		}	
	}
	
	public static void main(String[] args) 
	{
		BenefitPayStatusUpdateDaemon daemon = new BenefitPayStatusUpdateDaemon();	
		daemon.processDeamon();
	}
	
	public void processDeamon()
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
					if("BT".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						BenefitPayStatusUpdateDaemon transDeamon = new BenefitPayStatusUpdateDaemon();
					
						transDeamon.callBenefitPayStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "BenefitPayStatusUpdateDaemon.java", "BenefitPayStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
