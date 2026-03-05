package com.api.remitGuru.component.util;

import java.util.ArrayList;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class PreFircoCnt {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	com.api.remitGuru.web.controller.TransactionQueriesController txnQuriesCntrl = new com.api.remitGuru.web.controller.TransactionQueriesController();
	com.api.remitGuru.web.controller.TransactionReconciliationController txnReconCntrl = new com.api.remitGuru.web.controller.TransactionReconciliationController();

	java.security.SecureRandom r = new java.security.SecureRandom();

	public String transactionRiskProcess(String groupId, String rgtn, String fiercoResponse)
	{	
		String message = "", roleId = "", sendUserId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendModeCode = "", programCode = "", mandateType = "", recvMicr = "", destinationAmount = "0", interimSendAmount = "", payModeType = "";

		String agencyId = "", branchId = "", agentId = "", intCountryCode = "", intCurrencyCode = "", txnRefNo = "", convRate = "", intAmount = "", intConvRate = "", subStatusCode = "", closeReason = "Risk Evaluation Failed", riskCloseSubStatus = "30103", p_txnType = "RF", p_noopDay = "";
		ArrayList txnData = new ArrayList();
		boolean errFlag = false;
		String nextStep = "Transaction Verification";
		String statusCode = "", statusUpdated = "101", sendAmount = "", convSendAmount = "",programModeCode = "";

		String amtArrived = "";
		String dealCheck = "";
		String dealBooking = "";
		String txnConverted = "";
		String riskClear = "";
		String disbStatus = "";
		String fiercoStatus = "";
		String fiercoStatusOrig = "";
		
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer updQry		        = new StringBuffer();
		int insertResult		        = -1;
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();

		int resultAmtArrived	= -1;
		int fircoRespUpdateResult = -1;
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		if(!"".equals(fiercoResponse))
		{
			//call Fercosoft integration
			String versiontag = "", business_unit = "", messageid = "", entity = "", appcode = "", bypassreview = "", bypassrecovery = "", ostatus = "", odecision = "", ocomments = "", oowner = "", checksum = "", systemid = "", detailalert = "", resp_message = "", extraData = "", frcsId = "", respStatus = "";
			
			ArrayList fircoRespData			= new ArrayList();

			if(fiercoResponse.length() > 401)
			{
				versiontag		= fiercoResponse.substring(0, 4);
				business_unit	= fiercoResponse.substring(4, 260);
				messageid		= fiercoResponse.substring(260, 324);
				entity			= fiercoResponse.substring(324, 356);
	
				appcode			= fiercoResponse.substring(356, 364);
				bypassreview	= fiercoResponse.substring(364, 365);
				bypassrecovery	= fiercoResponse.substring(365, 366);


				ostatus			= fiercoResponse.substring(366, 369);
				odecision		= fiercoResponse.substring(369, 401);
				
				if(fiercoResponse.length() > 1521)
				{
					ocomments		= fiercoResponse.substring(401, 1425);
					oowner			= fiercoResponse.substring(1425, 1489);
					checksum		= fiercoResponse.substring(1489, 1521);
				}

				fiercoStatus = ostatus.trim();
				fiercoStatusOrig = fiercoStatus;
				
				groupId = messageid.trim().split("~",-1)[0];
				txnRefNo = messageid.trim().split("~",-1)[1];
				frcsId =  messageid.trim().split("~",-1)[2];
				
				String wName = EnvProperties.getValue("WEB_NAME");
				String gId = groupId;
				CurrentThreadRequest.set(attributes -> {
					attributes.put(RequestAttributeTypes.GROUPID, gId)
					.put(RequestAttributeTypes.WEBNAME,wName);
				});
				
			}
			
			Logger.log("FircoSoft for txnrefNo :"+txnRefNo+": fiercoStatus :" + fiercoStatus + " groupId : " + groupId + " Response :"+fircoRespData , "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);

			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			ArrayList rgtnData = new ArrayList<>();
			
			try
			{
				rgtnData = txnQueryCntrl.getRGTN(txnRefNo, groupId);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: TRANSACTIONLIST Could Not Get Records By getRGTN() for rgtn : " + txnRefNo, "PreFircoCnt.java", "PreFircoCnt", t, Logger.CRITICAL,groupId);
			}

			if(rgtnData != null && rgtnData.size() > 0)
			{
				String [] temp	= (String []) rgtnData.get(0);
				rgtn = temp[0];
			}
			
			if(fiercoResponse.length() > 1584)
				systemid = fiercoResponse.substring(1521, 1585);
			else 
				systemid = fiercoResponse.substring(1521, fiercoResponse.length());

			if(fiercoResponse.length() > 1585)
				detailalert = fiercoResponse.substring(1585, 67121);

			if(fiercoResponse.length() > 67121)
				resp_message = fiercoResponse.substring(67121, 198193);

			if(fiercoStatus.equals("000") || fiercoStatus.equals("002") || fiercoStatus.equals("007") || fiercoStatus.equals("008") || fiercoStatus.equals("010")) 
			{
				respStatus = "S";
			}
			else if(fiercoStatus.equals("005") || fiercoStatus.equals("001") || fiercoStatus.equals("012") || fiercoStatus.equals("013") || fiercoStatus.equals("014")) 
			{
				respStatus = "H";
			}
			else if(fiercoStatus.equals("003") || fiercoStatus.equals("009") || fiercoStatus.equals("011") || fiercoStatus.equals("100") || fiercoStatus.equals("101")) 
			{
				respStatus = "R";
			}
			else
			{
				respStatus = "P";
			}
			
			fircoRespData.add(groupId);
			fircoRespData.add(rgtn);
			fircoRespData.add(frcsId);
			fircoRespData.add(fiercoStatus);
			fircoRespData.add(fiercoResponse);
			fircoRespData.add(versiontag);
			fircoRespData.add(business_unit);
			fircoRespData.add(messageid);
			fircoRespData.add(entity);
			fircoRespData.add(appcode);
			fircoRespData.add(bypassreview);
			fircoRespData.add(bypassrecovery);
			fircoRespData.add(extraData);
			fircoRespData.add(ostatus);
			fircoRespData.add(odecision);
			fircoRespData.add(ocomments);
			fircoRespData.add(oowner);
			fircoRespData.add(checksum);
			fircoRespData.add(systemid);
			fircoRespData.add(detailalert);
			fircoRespData.add(resp_message);					
			fircoRespData.add(respStatus);					
			
			try
			{
				fircoRespUpdateResult = updateFircoSoftKYCData(fircoRespData); //integContrl
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateFircoSoftKYCData", "PreFircoCnt.java", "PreFircoCnt", t, Logger.CRITICAL, groupId);
			}
				
			// update Ferco Integration data end
			
			Logger.log("fircoRespUpdateResult :" + fircoRespUpdateResult + " rgtn : " + rgtn + " Response :"+fircoRespData , "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);
			//call Fercosoft integration
		}

		if(!"".equals(rgtn) && !"".equals(fiercoStatus) && fircoRespUpdateResult > 0)
		{
			//get data for rgtn
			try
			{
				txnData = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtn);
			}
			catch(Throwable t)
			{
				errFlag = true;
				Logger.log("Error in getTransactionDtl for rgtn " + rgtn, "PreFircoCnt.java", "PreFircoCnt", t, Logger.CRITICAL, groupId);
			}			

			if(txnData != null && txnData.size() > 0 && !errFlag)
			{
				String [] temp = (String[])txnData.get(0);
				statusCode			= temp[1];
				sendAmount			= temp[7];
				convSendAmount		= temp[87];
				sendUserId			= temp[53];
				txnRefNo			= temp[35] == null ? "" : temp[35];

				roleId				= "2";
				sendCountryCode		= temp[5];
				sendCurrencyCode	= temp[6];	
				recvCountryCode		= temp[24];
				recvCurrencyCode	= temp[25];
				sendModeCode		= temp[8];
				convRate			= temp[57] == null ? "" : temp[57];
				programCode			= temp[9];
				mandateType			= temp[54];
				recvMicr			= temp[23];
				interimSendAmount	= temp[56];

				statusUpdated		= temp[1];
				
				intCountryCode 		= temp[63] == null ? "" : temp[63];
				intCurrencyCode		= temp[64] == null ? "" : temp[64];
				intAmount	 		= temp[56] == null ? "" : temp[56];
				intConvRate 		= temp[96] == null ? "" : temp[96];
				
				agencyId 			= temp[60] == null ? "" : temp[60];
				branchId 			= temp[61] == null ? "" : temp[61];
				agentId 			= temp[62] == null ? "" : temp[62];

				payModeType			= temp[66] == null ? "" : temp[66];

				subStatusCode		= temp[22] == null ? "" : temp[22];
				programModeCode		= temp[26] == null ? "" : temp[26];
				
				if(nextStep.equals("Transaction Verification") && !errFlag && ("150".equals(statusCode) || "151".equals(statusCode)))
				{
					try 
					{
						int intervalThread = Integer.parseInt(EnvProperties.getPropertyValue("THREAD_SLEEP_TIME") == null ? "500" : EnvProperties.getPropertyValue("THREAD_SLEEP_TIME"));
						
						Thread.sleep(intervalThread);
					} 
					catch(Throwable t) 
					{
						Logger.log("Error in thread sleep",  "PreFircoCnt.java", "PreFircoCnt", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("Inside Ferco Check fiercoStatus : " + fiercoStatus + " : " + groupId + " : " +  rgtn, "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);

					if(fiercoStatus.equals("000") || fiercoStatus.equals("002") || fiercoStatus.equals("007") || fiercoStatus.equals("008") || fiercoStatus.equals("010")) 
					{
						fiercoStatus = "S";
						message = "Fercosoft Successful";
						nextStep = "TXN_COLL";
						riskClear = "Y";
					}
					else if(fiercoStatus.equals("005") || fiercoStatus.equals("001") || fiercoStatus.equals("012") || fiercoStatus.equals("013") || fiercoStatus.equals("014")) 
					{
						fiercoStatus = "H";
						message = "Fercosoft Hold";
						nextStep = "Transaction Verification Hold";
						riskClear = "H";
					}
					else if(fiercoStatus.equals("003") || fiercoStatus.equals("009") || fiercoStatus.equals("011") || fiercoStatus.equals("100") || fiercoStatus.equals("101")) 
					{
						fiercoStatus = "R";
						message = "Fercosoft Reject";
						nextStep = "Transaction Verification Failed";
						riskClear = "F";
					}
					else
					{
						fiercoStatus = "P";
						message = "Fercosoft Pending";
						nextStep = "Transaction Verification";
					}
					
					if(!fiercoStatus.equals("P"))
					{
						String statusTo = "", riskComments = "";
						insertResult = -1;

						if("S".equals(fiercoStatus))
						{
							statusTo = "142";
							riskComments = "Risk Cleared by FercoSoft";
						}
						else if("H".equals(fiercoStatus))
						{
							statusTo = "141";
							riskComments = "Risk Hold by FercoSoft";
						}
						else if("R".equals(fiercoStatus)) 
						{
							statusTo = "143"; //Risk Txn Closed
							riskComments = "Risk Failed by FercoSoft";
						}

						if("S".equals(fiercoStatus) || "H".equals(fiercoStatus))
						{
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							Logger.log("Started Risk process : groupId : " + groupId + "  sendUserId: " + sendUserId + "  rgtn : " + rgtn + " sendAmount : " + sendAmount, "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO,groupId);

							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");						

							if("S".equals(fiercoStatus)) //Risk  Cleared
							{
								updQry.append("		statusCode			= '142',	");
								updQry.append("		statusRemarks		= '',		");	
								updQry.append("		authorizedBy		= ? ,		");
								updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
								updQry.append("		updatedBy			= '-7' ,			");
								updQry.append("		updatedDate			= " + currentdatetime + ", ");
							}
							else if("H".equals(fiercoStatus)) //Risk  Hold
							{
								updQry.append("		statusCode			= '141',	");
								updQry.append("		statusRemarks		= 'Firco Status :" + fiercoStatusOrig +"',	");								
								updQry.append("		updatedBy			= ? ,			");
								updQry.append("		updatedDate			= " + currentdatetime + ", ");
								updQry.append("		authorizedBy		= '-7' ,		");
								updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
							}
							updQry.append("		recordStatus		= 'A' 		");
							updQry.append("	WHERE 								");
							updQry.append("		rgtn				= ?			");

							params.add("-7");
							paramTypes.add(0);
							params.add(rgtn);
							paramTypes.add(0);
							
							paramsList.add(params);
							paramTypesList.add(paramTypes);

							quries.add(updQry.toString());

							try 
							{
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										if("S".equals(fiercoStatus))
										{
											nextStep = "TXN_COLL";	
											
											EventHandler eh = new EventHandler();
											eh.setGroupId(groupId); //Group Id
											eh.setUserId(sendUserId);											
											eh.setRgtn(rgtn);
											
											eh.setEventName("MAIL_TXN_STATUS_142");
											eh.raiseEvent();

											eh.setEventName("SMS_TXN_STATUS_142");
											eh.raiseEvent();
										}
										else if("H".equals(fiercoStatus))
										{
											nextStep = "Risk Hold Queue";
											
											EventHandler eh = new EventHandler();
											eh.setGroupId(groupId); //Group Id
											eh.setUserId(sendUserId);											
											eh.setRgtn(rgtn);

											eh.setEventName("MAIL_TXN_KYC_STATUS_141");
											eh.raiseEvent();
											
											eh.setEventName("SMS_TXN_KYC_STATUS_141");
											eh.raiseEvent();
										}
										else if("R".equals(fiercoStatus))
										{
											EventHandler eh = new EventHandler();
											eh.setGroupId(groupId); //Group Id
											eh.setUserId(sendUserId);											
											eh.setRgtn(rgtn);

											eh.setEventName("MAIL_TXN_KYC_STATUS_143");
											eh.raiseEvent();
											
											eh.setEventName("SMS_TXN_KYC_STATUS_143");
											eh.raiseEvent();
										}
										
										statusUpdated = statusTo;
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords" + " : " + groupId + " : " +  rgtn, "PreFircoCnt.java", "PreFircoCnt", t, Logger.CRITICAL,groupId);
								insertResult = -1;
							}
						}
						else if("R".equals(fiercoStatus))
						{
							com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
							p_noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, groupId);
							
							ArrayList<String> transactionData = new ArrayList<String>();

							transactionData.add(groupId);//0
							transactionData.add(sendUserId);//1
							transactionData.add(sendUserId);//2 ///being passed empty
							transactionData.add(roleId);//3
							transactionData.add(rgtn);//4
							transactionData.add(txnRefNo);//5
							transactionData.add(closeReason);//6
							transactionData.add(agencyId);//7
							transactionData.add(branchId);//8
							transactionData.add(agentId);//9
							transactionData.add(sendCountryCode);//10
							transactionData.add(sendCurrencyCode);//11
							transactionData.add(recvCountryCode);//12
							transactionData.add(recvCurrencyCode);//13
							transactionData.add(intCountryCode);//14
							transactionData.add(intCurrencyCode);//15
							transactionData.add(convSendAmount);//16
							transactionData.add(convRate);//17
							transactionData.add(intAmount);//18
							transactionData.add(intConvRate);//19
							transactionData.add(statusCode);//20
							transactionData.add(subStatusCode);//21
							transactionData.add("");//22
							transactionData.add(riskCloseSubStatus);//23 subStatusCode
							transactionData.add("Y");//24 sendMail
							transactionData.add(sendUserId);//25
							transactionData.add(p_txnType);//26
							transactionData.add(p_noopDay);//27
							transactionData.add("301");//28
							
							try
							{
								insertResult  = txnReconCntrl.updateTransactionCancelStatus(transactionData);
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling updateTransactionCancelStatus", "PreFircoCnt.java","PreFircoCnt", t, Logger.CRITICAL, groupId);
							}
							
							Logger.log( "Transaction Risk Closed :  " + insertResult + "  rgtn : " + rgtn, "PreFircoCnt.java","PreFircoCnt", null, Logger.INFO,groupId);

							if(insertResult < 1)
								message = "Error while Tranaction Closed";
							else
							{
								message = "Risk Tranaction Closed";
								nextStep = "Tranaction Closed";
								statusUpdated = "301";
							}

						Logger.log("Inside Ferco Check insertResult : " + insertResult + " : " + nextStep + " : " + groupId + " : " +  rgtn , "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);
					}	
				}
				else
				{
					message = "Can not process this transaction"; 
					
					Logger.log("Can not process this transaction : rgtn " + rgtn + " : " + nextStep + " : " + statusCode + " : " +  groupId + " : " +  errFlag , "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);
				}
				
				Logger.log("after RiskCheck nextStep : " + nextStep + " : " + groupId + " : " +  rgtn, "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);
			  }
			}
			else
			{
				message = "No record found";
				Logger.log("No record found for rgtn " + rgtn + "  errFlag : " + errFlag, "PreFircoCnt.java", "PreFircoCnt", null, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			message = "rgtn Missing"; 
			Logger.log("rgtn Missing for rgtn " + rgtn + " fiercoStatus : " + fiercoStatus + " fircoRespUpdateResult : " + fircoRespUpdateResult, "PreFircoCnt.java", "PreFircoCnt", null, Logger.CRITICAL, groupId);	
		}
		
		Logger.log("after lifecycle nextStep : " + nextStep + " : " + errFlag + " : " + groupId + " : " +  rgtn, "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);

		String mailContent = "";
		if(!errFlag)
		{
			mailContent = mailContent + "\n" +  rgtn + "	-   " +  sendCurrencyCode + " " +  sendAmount + "    -    " + statusUpdated + "    -     "  + "SUCCESS ";
		}
		else
		{
			mailContent = mailContent + "\n" + rgtn + "	-   " +  sendCurrencyCode + " " +  sendAmount + "      -    " + statusUpdated + "    -     " + "FAIL   ";
		}

		Logger.log("Final Status nextStep : " + nextStep + " : " + errFlag + " : " + groupId + " : " +  rgtn + " : " + mailContent, "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, groupId);

		return message;
	}

	public int updateFircoSoftKYCData(ArrayList fircoData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnFircoReqRespDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//3
				updQry.append("			status				= ? ,		");//4

				updQry.append("			versionTag			= ? ,		");//4	
				updQry.append("			businessUnit		= ? ,		");//4	
				updQry.append("			messageId			= ? ,		");//4	
				updQry.append("			entity				= ? ,		");//4		
				updQry.append("			appCode				= ? ,		");//4		
				updQry.append("			byPassReview		= ? ,		");//4	
				updQry.append("			byPassRecovery		= ? ,		");//4
				updQry.append("			extraData			= ? ,		");//4
				updQry.append("			oStatus				= ? ,		");//4	
				updQry.append("			oDecision			= ? ,		");//4	
				updQry.append("			oComments			= ? ,		");//4	
				updQry.append("			oOwner				= ? ,		");//4		
				updQry.append("			checksum			= ? ,		");//4	
				updQry.append("			systemId			= ? ,		");//4	
				updQry.append("			detailAlert			= ? ,		");//4	
				updQry.append("			message				= ? ,		");//4	
				

				updQry.append("			isActive			= ? ,		");//5
				updQry.append("			updatedBy			= ? ,		");//6
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//7
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" AND		rgtn				= ? 	    ");//1
				updQry.append(" AND		frcsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)fircoData.get(4));
				paramTypes.add(0);
				params.add((String)fircoData.get(21));
				paramTypes.add(0);
				
				params.add((String)fircoData.get(5));
				paramTypes.add(0);
				params.add((String)fircoData.get(6));
				paramTypes.add(0);
				params.add((String)fircoData.get(7));
				paramTypes.add(0);
				params.add((String)fircoData.get(8));
				paramTypes.add(0);
				params.add((String)fircoData.get(9));
				paramTypes.add(0);
				params.add((String)fircoData.get(10));
				paramTypes.add(0);
				
				params.add((String)fircoData.get(11));
				paramTypes.add(0);
				params.add((String)fircoData.get(12));
				paramTypes.add(0);
				params.add((String)fircoData.get(13));
				paramTypes.add(0);
				params.add((String)fircoData.get(14));
				paramTypes.add(0);
				params.add((String)fircoData.get(15));
				paramTypes.add(0);
				params.add((String)fircoData.get(16));
				paramTypes.add(0);
				params.add((String)fircoData.get(17));
				paramTypes.add(0);
				params.add((String)fircoData.get(18));
				paramTypes.add(0);
				params.add((String)fircoData.get(19));
				paramTypes.add(0);
				params.add((String)fircoData.get(20));
				paramTypes.add(0);

				params.add("Y");
				paramTypes.add(0);
				params.add("-7");
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);

				params.add((String)fircoData.get(0));
				paramTypes.add(0);
				params.add((String)fircoData.get(1));
				paramTypes.add(0);
				params.add((String)fircoData.get(2));
				paramTypes.add(0);
				
				try 
				{
					Logger.log("updateFircoSoftKYCData updQry :"+updQry+": param :"+params+":", "PreFircoCnt.java", "PreFircoCnt", null, Logger.INFO, (String)fircoData.get(0));
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)fircoData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFircoSoftKYCData", "PreFircoCnt.java", "PreFircoCnt", t, Logger.CRITICAL, (String)fircoData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFircoSoftKYCData", "PreFircoCnt.java", "PreFircoCnt", t, Logger.CRITICAL, (String)fircoData.get(0));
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
}
