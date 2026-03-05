package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.MoneygramIntegrationController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class MoneygramUpdateHoldTransactionDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	
	public int updateIsStatusUpdatedFlag(String groupId, String mgRefNo, String mpnId)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	moneygramPushNotificationReqResDtls SET		");
			updQry.append("			isStatusUpdated					= 'Y',		");
			updQry.append("			updatedDate						= GETDATE()	");
			updQry.append(" WHERE	groupId							= ? 		");
			updQry.append(" AND		moneygramRefNo					= ?  	    ");
			updQry.append(" AND		mpnId							= ?  	    ");
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(mgRefNo);
			paramTypes.add(0);
			params.add(mpnId);
			paramTypes.add(0);
			
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateIsStatusUpdatedFlag"+updateResult, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL, groupId);
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateIsStatusUpdatedFlag"+updateResult, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL, groupId);
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public ArrayList getMgSendReversalDetails(String groupId,String mgSessionId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		query.append(" SELECT	TOP 1							");
		query.append("		entAmtCur,							");//0
		query.append("		sendAmount,							");//1
		query.append("		totalSendFees						");//2
		query.append(" FROM										");
		query.append("		MoneygramSendValidationReqResDtls	");
		query.append(" WHERE									");
		query.append("			groupId= ?						");
		query.append("		AND	mgiTxnSesId= ?					");
		query.append("		AND	userId = ?						");
		query.append("ORDER BY createdDate Desc					");
		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(mgSessionId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMgSendReversalDetails", "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateTransactionCancelFromGatewayStatus (String groupId,String strUserId,String rgtn)
	{
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		ArrayList<String[]> rgtnData = new ArrayList<String[]>();
		int cancelresult=-1;
		try
		{
			rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL,groupId);
		}
		
		String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
				intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
				agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
				 subStatusCode = "", convSendAmount = "",sendModeCode = "",programCode = "";
		
		if(rgtnData != null && rgtnData.size() > 0)
		{
			String [] temp1	= (String [])rgtnData.get(0);			
			
			roleId 				= temp1[59] == null ? "" : temp1[59];
			
			sendCountryCode 	= temp1[5] == null ? "" : temp1[5];
			sendCurrencyCode 	= temp1[6] == null ? "" : temp1[6];
			recvCountryCode 	= temp1[24] == null ? "" : temp1[24];
			recvCurrencyCode 	= temp1[25] == null ? "" : temp1[25];
			sendAmount 			= temp1[7] == null ? "" : temp1[7];
			convSendAmount		= temp1[87] == null ? "" : temp1[87];
			convRate			= temp1[57] == null ? "" : temp1[57]; //temp[65] == null ? "" : temp[65];
			sendModeCode 		= temp1[8] == null ? "" : temp1[8];
			programCode			= temp1[26] == null ? "" : temp1[26];
		}
		
		GroupRiskLimitController grl = new GroupRiskLimitController();
		String limitApplicableFlag =  "P";
		limitApplicableFlag = grl.checkLimitApplicableFlag(groupId);
		
		String limitWithFeeFlag =  "N";
		limitWithFeeFlag = grl.getLimitWithFeeFlag(groupId);
		
		ArrayList<String> transactionData = new ArrayList<String>();

		transactionData.add(rgtn);//0
		transactionData.add(groupId);//1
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
		
		cancelresult	= -1;
		
		try
		{
			cancelresult  = txnQueryCntrl.updateTransactionCancelFromGatewayStatus(transactionData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "MoneygramUpdateHoldTransactionDeamon.java","MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL,groupId);
		}
		return cancelresult;
	}
	
	public int updateMoneygramWebHookStatus(String groupId, String res)
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String eventPayload="",rgtn="";
		int updateResult = -1;
		
		if(null!=res && !"".equals(res))
		{
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			ArrayList<String> reqData = new ArrayList<String>();
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			String partnerTransactionId="",referenceNumber="",transactionSendDate="",transactionStatusDate="",transactionStatus="",transactionSubStatus="";
			
			String recvDataCollection="",senderDataCollection="",recvDocCollection="",senderDocCollection="",isTxnHold="N";
			
			reqData.add(res);
			
			try
			{
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				Logger.log("MoneygramWebHookStatus parsedResponse : " + resultHM , "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);	
				
				eventPayload=resultHM.get("eventPayload") 	== null ? "" : resultHM.get("eventPayload");
				
				if(null != eventPayload && !"".equals(eventPayload))
				{
					reqData = new ArrayList<String>();
					reqData.add(eventPayload);
					resultHM = trjsonp.readJSONRequestData(reqData);	
				}
				
				partnerTransactionId	=resultHM.get("partnerTransactionId") 	== null ? "" : resultHM.get("partnerTransactionId");
				referenceNumber			=resultHM.get("referenceNumber") 		== null ? "" : resultHM.get("referenceNumber");
				transactionSendDate		=resultHM.get("transactionSendDate") 	== null ? "" : resultHM.get("transactionSendDate");
				transactionStatusDate	=resultHM.get("transactionStatusDate") 	== null ? "" : resultHM.get("transactionStatusDate");
				transactionStatus		=resultHM.get("transactionStatus") 		== null ? "" : resultHM.get("transactionStatus");
				transactionSubStatus	=resultHM.get("transactionSubStatus") 	== null ? "" : resultHM.get("transactionSubStatus");
				
				
				if (null != transactionSubStatus && !"".equals(transactionSubStatus))
				{
					JSONArray ary = new JSONArray(transactionSubStatus);
					
					if (transactionSubStatus.contains("HOLD"))
						isTxnHold="Y";
					
					for (int i = 0; i < ary.length(); i++) 
					{
						JSONObject jsonobject = ary.getJSONObject(i);
						
						ArrayList<String> reqDataSubStatus = new ArrayList<String>();
						
						reqDataSubStatus.add(jsonobject.toString());

						Map<String,String> resultHMSubStatus = trjsonp.readJSONRequestData(reqDataSubStatus);	
									
						Logger.log("parsed substatus map : "+i+"-"  + resultHMSubStatus, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDaemon", null, Logger.INFO,groupId);
						
						ArrayList txnData = new ArrayList();
						
						updateResult=-1;
						
						String 	subStatus 		= resultHMSubStatus.get("subStatus")== null ? "" : resultHMSubStatus.get("subStatus");
						String 	targetCustomer 	= resultHMSubStatus.get("targetCustomer")== null ? "" : resultHMSubStatus.get("targetCustomer");
						String 	dataToCollect 	= resultHMSubStatus.get("dataToCollect")== null ? "" : resultHMSubStatus.get("dataToCollect");
						
						String dataCollectionNeeded="";
						
						if (null != dataToCollect && !"".equals(dataToCollect)) 
						{
							JSONArray aryData = new JSONArray(dataToCollect);
							
							for (int j = 0; j < aryData.length(); j++) 
							{
								JSONObject jsonobjectDataToCollect = aryData.getJSONObject(j);
								
								ArrayList<String> reqDataDataToCollect = new ArrayList<String>();
								
								reqDataDataToCollect.add(jsonobjectDataToCollect.toString());

								Map<String,String> resultHMDataToCollect = trjsonp.readJSONRequestData(reqDataDataToCollect);	
											
								Logger.log("parsed resultHMDataToCollect map : "+j+"-" + resultHMDataToCollect, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDaemon", null, Logger.INFO,groupId);
								
								String data = resultHMDataToCollect.get("dataCollection")== null ? "" : resultHMDataToCollect.get("dataCollection");
								
								if (null !=data && !"".equals(data))
								{
									if ("".equals(dataCollectionNeeded))
									{
										dataCollectionNeeded=data;
									}
									else
									{
										dataCollectionNeeded=dataCollectionNeeded+","+data;
									}
								}
							}	
						}
						
						Logger.log("Response : " +":"+targetCustomer+":"+ dataCollectionNeeded, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);

						if("HOLD - DATA COLLECTION NEEDED".equalsIgnoreCase(subStatus))
						{
							if ("RECEIVER".equalsIgnoreCase(targetCustomer))
							{
								recvDataCollection=dataCollectionNeeded;
							}
							else if ("SENDER".equalsIgnoreCase(targetCustomer))
							{
								senderDataCollection=dataCollectionNeeded;
							}
						}
						else if ("HOLD - DOCUMENTATION COLLECTION NEEDED".equalsIgnoreCase(subStatus))
						{
							if ("RECEIVER".equalsIgnoreCase(targetCustomer))
							{
								recvDocCollection=dataCollectionNeeded;
							}
							else if ("SENDER".equalsIgnoreCase(targetCustomer))
							{
								senderDocCollection=dataCollectionNeeded;
							}
						}
						else if ("HOLD - INTERVIEW NEEDED".equalsIgnoreCase(subStatus))
						{
							
						}
						else if ("HOLD - INTERNAL REVIEW".equalsIgnoreCase(subStatus))
						{
							
						}
						else if ("PARTNER HOLD".equalsIgnoreCase(subStatus))
						{
							
						}
						
					}
				}
					
				
			}
			catch (Throwable t)
			{
				Logger.log("MoneygramWebHookStatus- Error in read Response RGTN-"+partnerTransactionId+",referenceNumber"+referenceNumber+",transactionStatus-"+transactionStatus, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("Parsed- RGTN -"+partnerTransactionId+",referenceNumber"+referenceNumber+",transactionStatus-"+transactionStatus, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDaemon", null, Logger.INFO, groupId);

			ArrayList<String> exrateData = new ArrayList<String>();
			
			if(null != res && !"".equals(res))
			{	 
				//get rgtn from referenceNumber
				
				if(null != referenceNumber && !"".equals(referenceNumber) && null !=transactionStatus && !"".equals(transactionStatus))
				{
					ArrayList rgtnData=new ArrayList ();
					
					String strUserId="",recvMode="",statusCode="",benefitResponseCode="",i2cResponseCode="",benefitResultStatus="";
					String mgSessionId="",aedPaymentStatus="";
					try
					{
						rgtnData  = txnQueryCntrl.getMgSessionIdFromRGTN(groupId,referenceNumber);//txnQueryCntrl.
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR: Could Not  getMgSessionIdFromRGTN() for refno : " + referenceNumber, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL,groupId);
					}

					Logger.log("getRGTNFromRefNo Result :" + rgtnData, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);

					if(rgtnData != null && rgtnData.size() > 0)
					{
						String [] temptp	= (String []) rgtnData.get(0);
						
						strUserId			= temptp[2] == null ? "" : temptp[2];
						recvMode			= temptp[3] == null ? "" : temptp[3];
						statusCode			= temptp[4] == null ? "" : temptp[4];
						rgtn 				= temptp[8] == null ? "" : temptp[8];				
						benefitResponseCode	= temptp[9] == null ? "" : temptp[9];
						i2cResponseCode		= temptp[10] == null ? "" : temptp[10];
						benefitResultStatus	= temptp[11] == null ? "" : temptp[11];
						mgSessionId			= temptp[0] == null ? "" : temptp[0];
						aedPaymentStatus	= temptp[12] == null ? "" : temptp[12].trim();
									
						Logger.log("getRGTNFromRefNo Result : rgtn- " + rgtn, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);
					}
					
					updateResult=-1;
					if(null != rgtn && !"".equals(rgtn))
					{
						exrateData = new ArrayList<String>();
						exrateData.add(groupId);
						exrateData.add(rgtn);					//webHookResponse
						exrateData.add(referenceNumber);		//moneygramRefNo
						exrateData.add(transactionStatus);
						exrateData.add(transactionSubStatus);
						exrateData.add(recvDataCollection);
						exrateData.add(recvDocCollection);
						exrateData.add(senderDataCollection);
						exrateData.add(senderDocCollection);
						exrateData.add(isTxnHold);
						exrateData.add("-7");					//createdBy
						exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//05
						
						try
						{
							updateResult = mgCnt.updateMoneygramWebHookStatusDetails(exrateData);
						}
						catch(Throwable t)
						{
							Logger.log("updateMoneygramWebHookStatusDetails- Error" + exrateData, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateMoneygramUpdateHoldTransactionDeamonDetails update Result :" + updateResult, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);
					}
					
					//Update Status in  DR (203 or 301) 
					Logger.log("Update Status in DR strUserId :" + strUserId+",rgtn"+rgtn, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);
					ArrayList txnUpData = new ArrayList();
					int updateReult= -1;
					
					if(("RECEIVED".equalsIgnoreCase(transactionStatus) || "DELIVERED".equalsIgnoreCase(transactionStatus)) && "152".equals(statusCode) && ((("00".equals(benefitResponseCode) && ("CAPTURED".equals(benefitResultStatus) || "SUCCESS".equals(benefitResultStatus))) || "00".equals(i2cResponseCode) || "BPI".equals(groupId) || "SDD".equals(groupId) ||  "MBME".equals(groupId)) || "SUCCESS".equalsIgnoreCase(aedPaymentStatus)))
					{
						statusCode ="203";
						txnUpData.add(groupId);
						txnUpData.add(rgtn);
						txnUpData.add(statusCode); //amount delivered
						txnUpData.add(strUserId);
		
						try
						{
							updateReult = txnQueryCntrl.updateTransactionStatus(txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL,groupId);
						}
		
						Logger.log("Update Txn Status "+statusCode+" in DR: " +rgtn + ",updated result :"+updateReult, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);
						
						if(updateReult > 0)
						{
							EventHandler eh = new EventHandler();
							eh.setGroupId(groupId);
							eh.setUserId(strUserId);
							eh.setRgtn(rgtn);
							eh.setEventName("MAIL_TXN_STATUS_203");
							eh.raiseEvent();
							eh.setEventName("SMS_TXN_STATUS_203");
							eh.raiseEvent();
						}
						
						txnUpData = new ArrayList ();
						updateReult=-1;
						
						txnUpData.add(groupId);				//0
						txnUpData.add(strUserId);			//1
						txnUpData.add(rgtn);				//2
						txnUpData.add(transactionStatus);	//3
						txnUpData.add("203");				//4
						txnUpData.add("");					//5
						txnUpData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06
						
						try
						{
							updateReult = mgCnt.updateMoneygramViewTxnStatus (txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateMoneygramViewTxnStatus for rgtn  : " + rgtn, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("Update Txn Status in MoneygramTransactionDetails "+statusCode+" in MoneygramUpdateHoldTransactionDaemon: " +rgtn + ",update Result :"+updateReult, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);

					}
					else if ("REJECTED".equalsIgnoreCase(transactionStatus))
					{
						if ("DC".equalsIgnoreCase(recvMode) || "MW".equalsIgnoreCase(recvMode) || "CP".equalsIgnoreCase(recvMode))
						{
							ArrayList <String> exData = new ArrayList <String>();
							ArrayList  sendReversalData = new ArrayList ();
							HashMap<String, String> resMap = new HashMap<String, String>();
							MoneygramIntegration mgIntegrations = new MoneygramIntegration();
							String sendCurrency="",mgSendAmount="",mgFee="";
							
							try
							{
								sendReversalData  = getMgSendReversalDetails(groupId,mgSessionId,strUserId);//txnQueryCntrl.
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not  getMgSendReversalDetails() for refno : " + referenceNumber, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL,groupId);
							}

							Logger.log("getMgSendReversalDetails Result :" + sendReversalData, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);

							if(sendReversalData != null && sendReversalData.size() > 0)
							{
								String [] temptp	= (String []) sendReversalData.get(0);
								
								sendCurrency		= temptp[0] == null ? "" : temptp[0];
								mgSendAmount		= temptp[1] == null ? "" : temptp[1];
								mgFee				= temptp[2] == null ? "" : temptp[2];
											
								Logger.log("getMgSendReversalDetails Result : rgtn- " + rgtn, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);
							}
							
							if (!"".equals(mgSendAmount))
							{
								exData.add(groupId);
								exData.add(strUserId);
								exData.add(rgtn);
								exData.add(referenceNumber);
								exData.add(mgSendAmount);
								exData.add(mgFee);
								exData.add(sendCurrency);//sendCurrency
								exData.add("-7");//operatorName
								exData.add("R");
								exData.add("INCORRECT_AMT");
								exData.add(recvMode);
								
								try
								{
									resMap = mgIntegrations.moneygramSendReversal(exData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling MG moneygramSendReversal API for txnRef : "+mgSessionId , "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDaemon", t, Logger.CRITICAL,groupId);
								}
								
								if (null != resMap && resMap.size() > 0)
								{
									String refundTotalAmount="",faultcode="",refundFaceAmount="",refundFeeAmount="";
									faultcode 				= resMap.get("ac:errorString") == null ? ""  : resMap.get("ac:errorString");
									refundTotalAmount 		= resMap.get("ac:refundTotalAmount") == null ? ""  : resMap.get("ac:refundTotalAmount");
									refundFaceAmount 		= resMap.get("ac:refundFaceAmount") == null ? ""  : resMap.get("ac:refundFaceAmount");
									refundFeeAmount 		= resMap.get("ac:refundFeeAmount") == null ? ""  : resMap.get("ac:refundFeeAmount");
									
									if(null != refundTotalAmount &&  !"".equals(refundTotalAmount))
									{
										int limitReset = -1;
									
										try
										{
											limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling cancelUserTransaction for rgtn  : " + rgtn, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDaemon", t, Logger.CRITICAL,groupId);
										}
										
										if (limitReset>0)
										{
											txnUpData = new ArrayList ();
											updateReult=-1;
											
											txnUpData.add(groupId);				//0
											txnUpData.add(strUserId);			//1
											txnUpData.add(rgtn);				//2
											txnUpData.add(transactionStatus);	//3
											txnUpData.add("301");				//4
											txnUpData.add("30101");				//5
											txnUpData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06
											
											try
											{
												updateReult = mgCnt.updateMoneygramViewTxnStatus (txnUpData);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling updateMoneygramViewTxnStatus for rgtn  : " + rgtn, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDaemon", t, Logger.CRITICAL,groupId);
											}
											
											Logger.log("Update Txn Status in MoneygramTransactionDetails "+statusCode+" in moneygramTransactionDetails: " +rgtn + ",updated in TransactionStatus is :"+updateReult, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);
										}
									}
									else 
									{
										Logger.log("Send Reversal Not Success:"+rgtn+",Error:"+faultcode, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDaemon", null, Logger.INFO,groupId.toUpperCase());
									}
								}
								
							}
						}
					}
					else if (("REFUNDED".equalsIgnoreCase(transactionStatus) || "CLOSED".equalsIgnoreCase(transactionStatus)) && "152".equals(statusCode) && ((("00".equals(benefitResponseCode) && ("CAPTURED".equals(benefitResultStatus) || "SUCCESS".equals(benefitResultStatus))) || "00".equals(i2cResponseCode) || "BPI".equals(groupId) || "SDD".equals(groupId)  || "MBME".equals(groupId)) || "SUCCESS".equalsIgnoreCase(aedPaymentStatus) ))
					{
						MoneygramStatusUpdateDaemon mgTxn = new MoneygramStatusUpdateDaemon();
						
						try
						{
							updateReult = mgTxn.updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling cancelUserTransaction for rgtn  : " + rgtn, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("updateTransactionCancelFromGatewayStatus : " + updateReult , "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);
					
						txnUpData = new ArrayList ();
						updateReult=-1;
						
						txnUpData.add(groupId);				//0
						txnUpData.add(strUserId);			//1
						txnUpData.add(rgtn);				//2
						txnUpData.add(transactionStatus);	//3
						txnUpData.add("301");				//4
						txnUpData.add("30101");				//5
						txnUpData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06
						
						try
						{
							updateReult = mgCnt.updateMoneygramViewTxnStatus (txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateMoneygramViewTxnStatus for rgtn  : " + rgtn, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("Update Txn Status in MoneygramTransactionDetails "+statusCode+" in moneygramTransactionDetails: " +rgtn + ",updated in TransactionStatus is :"+updateReult, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDaemon", null, Logger.INFO,groupId);
					}
				}
			}
			else
			{
				Logger.log("MoneygramUpdateHoldTransactionDeamon Response blank :" + res, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,groupId);
			}
		
		}
		return updateResult;
	}
	
	public ArrayList getMoneygramWebhookResponse (ArrayList txnProReportData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		RGUtil rgUtil = new RGUtil();
		
		try
		{			
			selectQry.append(" select 									");
			selectQry.append(" groupId,     							");//0
			selectQry.append(" mpnid,      								");//1
			selectQry.append(" webHookResponse,      					");//2
			selectQry.append(" txnRefNo,       							");//3
			selectQry.append(" moneygramRefNo,       					");//4
			selectQry.append(" transactionSendDate,       				");//5
			selectQry.append(" transactionStatusDate,       			");//6
			selectQry.append(" transactionStatus,       				");//7
			selectQry.append(" transactionSubStatus      				");//8
			selectQry.append(" from 									");
			selectQry.append(" moneygramPushNotificationReqResDtls		");
			selectQry.append(" where 									");
			selectQry.append(" groupId= ? 								");
			selectQry.append(" AND isStatusUpdated='N'					");
			selectQry.append(" ORDER BY transactionStatusDate , moneygramRefNo ");
			
			params.add((String)txnProReportData.get(0));
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnProReportData.get(0));
				
				Logger.log("selectQry:"+selectQry+" params: "+params, "MoneygramUpdateHoldTransactionDaemon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO);	
							
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTransactionReportDetails ", "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionReportDetails ", "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}

		return result;
	}

	public void callTransactionProcessReportDaemon(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "MG_HOLD_TXN_UPDATE_STATUS_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("MoneygramUpdateHoldTransactionDeamon >> Exception in checking Daemon Status groupId : "+groupId, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("MoneygramUpdateHoldTransactionDeamon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			String msg = "", json = "";
			//json = request.getParameter("msg") == null ? "" : request.getParameter("msg");

			ArrayList transactionDetails  = new ArrayList();
			ArrayList<String[]> reportData = new ArrayList<>();

			SimpleDateFormat format1 = new SimpleDateFormat("dd-MM-yyyy");
			
			Date date = new Date();
			Calendar c = Calendar.getInstance(); 
	    	c.setTime(date); 
	    	c.add(Calendar.DATE, 1);
	    	date = c.getTime();
	

			String selectedGroupId		= groupId;

			Logger.log("log 1 : ", "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO);


			ArrayList txnProReportData =new ArrayList();
					
			txnProReportData.add(selectedGroupId);

			Logger.log("selectedSendModeCode ::"+ selectedGroupId , "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.WARNING);

			try
			{
				transactionDetails = getMoneygramWebhookResponse(txnProReportData);
			}
			catch (Throwable t)
			{
				Logger.log(	"Error in getTransactionReportDetails", "MoneygramUpdateHoldTransactionDeamon.java","MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL);
			}

			Logger.log("transactionDetails  size: "+transactionDetails.size(), "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO);


			if(transactionDetails != null && transactionDetails.size() > 0)
			{
				String rgtnsFlag= "";
				for(int x = 0; x < transactionDetails.size(); x++)
				{
					String [] temp	= (String [])transactionDetails.get(x);
					
					String mpnid 					=temp [1] == null ?"" :  temp [1];
					String webHookResponse 			=temp [2] == null ?"" :  temp [2];
					String txnRefNo 				=temp [3] == null ?"" :  temp [3];
					String moneygramRefNo			=temp [4] == null ?"" :  temp [4];
					String transactionSendDate		=temp [5] == null ?"" :  temp [5];
					String transactionStatusDate	=temp [6] == null ?"" :  temp [6];
					String transactionStatus		=temp [7] == null ?"" :  temp [7];
					String transactionSubStatus		=temp [8] == null ?"" :  temp [8];
					
					Logger.log("WebhookResponse for rgtn:" + txnRefNo+",webHookResponse :" + webHookResponse, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO, groupId);

					if(!"".equals(webHookResponse))
					{
						int updateWebhook=-1;
						
						try
						{
							updateWebhook = updateMoneygramWebHookStatus(groupId,webHookResponse);
						}
						catch (Throwable t)
						{
							Logger.log(	"Error in updateMoneygramWebHookStatus", "MoneygramUpdateHoldTransactionDeamon.java","MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL);
						}
						
						Logger.log("updateMoneygramWebHookStatus for rgtn:" + txnRefNo+",moneygramRefNo :" + moneygramRefNo+",updateWebhook:"+updateWebhook,  "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO, groupId);

						if (updateWebhook>0)
						{
							int isStatusUpdatedFlag=-1;
							
							try
							{
								isStatusUpdatedFlag = updateIsStatusUpdatedFlag(groupId,moneygramRefNo,mpnid);
							}
							catch (Throwable t)
							{
								Logger.log(	"Error in updateIsStatusUpdatedFlag", "MoneygramUpdateHoldTransactionDeamon.java","MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL);
							}
							
							Logger.log("updateIsStatusUpdatedFlag for rgtn:" + txnRefNo+",moneygramRefNo :" + moneygramRefNo+",isStatusUpdatedFlag:"+isStatusUpdatedFlag,  "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO, groupId);
						}
						else
						{
							Logger.log("WebhookResponse not parsed/updated in moneygramTRansactionDeatils for" + txnRefNo+",updateWebhook :" + updateWebhook, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO, groupId);

						}
					
					}
					else 
					{
						Logger.log("BLANK WebhookResponse from query for rgtn:" + txnRefNo+",webHookResponse :" + webHookResponse, "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO, groupId);
					}
				}	
			}
		}
		else
		{
			Logger.log("MoneygramUpdateHoldTransactionDeamon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "MoneygramUpdateHoldTransactionDeamon.java", "MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL, groupId);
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
		MoneygramUploadHoldTxnDtls daemon = new MoneygramUploadHoldTxnDtls();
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
					if("BT".equals(((String)grpArr[i]))|| "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "MoneygramUpdateHoldTransactionDeamon.java","MoneygramUpdateHoldTransactionDeamon", null, Logger.INFO,((String)grpArr[i]));
					
						MoneygramUpdateHoldTransactionDaemon reportDaemon = new MoneygramUpdateHoldTransactionDaemon();
					
						reportDaemon.callTransactionProcessReportDaemon((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "MoneygramUpdateHoldTransactionDeamon.java","MoneygramUpdateHoldTransactionDeamon", t, Logger.CRITICAL);
		}
	}
}
