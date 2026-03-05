package com.api.remitGuru.component.util;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class RiskProcessingFircoIndia {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	com.api.remitGuru.web.controller.TransactionQueriesController txnQuriesCntrl = new com.api.remitGuru.web.controller.TransactionQueriesController();
	com.api.remitGuru.web.controller.TransactionReconciliationController txnReconCntrl = new com.api.remitGuru.web.controller.TransactionReconciliationController();
	com.api.remitGuru.web.controller.EODController eodCntrl = new com.api.remitGuru.web.controller.EODController();
	
	private boolean errFlag = false;
	private Map promoBenefitsMap = new HashMap();
	private ArrayList serviceTaxData = new ArrayList();
	private boolean errFlag1 = false;
	java.security.SecureRandom r = new java.security.SecureRandom();

	public String transactionRiskProcess(String groupId, String rgtn, String fiercoResponse)
	{	
		String message = "", roleId = "", sendUserId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendModeCode = "", programCode = "", mandateType = "", recvMicr = "", destinationAmount = "0", interimSendAmount = "", payModeType = "";

		String agencyId = "", branchId = "", agentId = "", intCountryCode = "", intCurrencyCode = "", txnRefNo = "", convRate = "", intAmount = "", intConvRate = "", subStatusCode = "", closeReason = "Risk Evaluation Failed", riskCloseSubStatus = "30103", p_txnType = "RF", p_noopDay = "";
		ArrayList txnData			= new ArrayList();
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
		//String blackListMatchStatus = "N";
		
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
			
			Logger.log("FircoSoft for txnrefNo :"+txnRefNo+": fiercoStatus :" + fiercoStatus + " groupId : " + groupId + " Response :"+fircoRespData , "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);

			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			ArrayList rgtnData = new ArrayList<>();
			
			try
			{
				rgtnData = txnQueryCntrl.getRGTN(txnRefNo, groupId);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: TRANSACTIONLIST Could Not Get Records By getRGTN() for rgtn : " + txnRefNo, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL,groupId);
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
				Logger.log("Error while calling updateFircoSoftKYCData", "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL, groupId);
			}
				
			// update Ferco Integration data end
			
			Logger.log("fircoRespUpdateResult :" + fircoRespUpdateResult + " rgtn : " + rgtn + " Response :"+fircoRespData , "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);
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
				Logger.log("Error in getTransactionDtl for rgtn " + rgtn, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL, groupId);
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
				
				if(nextStep.equals("Transaction Verification") && !errFlag && ("160".equals(statusCode) || "161".equals(statusCode)))
				{
					try 
					{
						int intervalThread = Integer.parseInt(EnvProperties.getPropertyValue("THREAD_SLEEP_TIME") == null ? "500" : EnvProperties.getPropertyValue("THREAD_SLEEP_TIME"));
						
						Thread.sleep(intervalThread);
					} 
					catch(Throwable t) 
					{
						Logger.log("Error in thread sleep",  "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("Inside Ferco Check fiercoStatus : " + fiercoStatus + " : " + groupId + " : " +  rgtn, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);

					if(fiercoStatus.equals("000") || fiercoStatus.equals("002") || fiercoStatus.equals("007") || fiercoStatus.equals("008") || fiercoStatus.equals("010")) 
					{
						fiercoStatus = "S";
						message = "Fercosoft Successful";
						nextStep = "TXN_DISB";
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
							statusTo = "162";
							riskComments = "Risk Cleared by FercoSoft India";
						}
						else if("H".equals(fiercoStatus))
						{
							statusTo = "161";
							riskComments = "Risk Hold by FercoSoft India";
						}
						else if("R".equals(fiercoStatus)) 
						{
							statusTo = "310"; //Risk Txn Closed
							riskComments = "Risk Failed by FercoSoft India";
						}

						if("S".equals(fiercoStatus) || "H".equals(fiercoStatus))
						{
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							Logger.log("Started Risk process : groupId : " + groupId + "  sendUserId: " + sendUserId + "  rgtn : " + rgtn + " sendAmount : " + sendAmount, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO,groupId);

							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");						

							if("S".equals(fiercoStatus)) //Risk  Cleared
							{
								updQry.append("		statusCode			= '162',	");
								updQry.append("		statusRemarks		= '',		");	
								updQry.append("		authorizedBy		= ? ,		");
								updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
								updQry.append("		updatedBy			= '-7' ,			");
								updQry.append("		updatedDate			= " + currentdatetime + ", ");
							}
							else if("H".equals(fiercoStatus)) //Risk  Hold
							{
								updQry.append("		statusCode			= '161',	");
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


					/*		insQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();

							insQry.append(" INSERT INTO TransactionRiskDecision	"); 
							insQry.append("    (groupId,			"); 
							insQry.append("    userId,				"); 
							insQry.append("    loginId,				"); 
							insQry.append("    rgtn,				"); 
							insQry.append("    recordStatus,		"); 
							insQry.append("    statusCode,			"); 
							insQry.append("    comments,			"); 
							insQry.append("    updatedBy,			"); 
							insQry.append("    updatedDate)			"); 
							insQry.append(" VALUES					"); 
							insQry.append("    (					"); 
							insQry.append(" 	?,  				"); 
							insQry.append(" 	?,  				"); 
							insQry.append(" 	?,  				"); 
							insQry.append(" 	?,  				"); 
							insQry.append(" 	'A',  				"); 
							insQry.append(" 	?,  				"); 
							insQry.append(" 	?,  				"); 
							insQry.append(" 	?,  				"); 
							insQry.append(" 	" + currentdatetime + "	"); 
							insQry.append("     )					"); 

							params.add(groupId);//groupId
							paramTypes.add(0);
							params.add(sendUserId);//sendUserId
							paramTypes.add(0);
							params.add(sendUserId);//loginId
							paramTypes.add(0);
							params.add(rgtn);//rgtn
							paramTypes.add(0);

							if("S".equals(fiercoStatus))
							{
								params.add("162");//statusCode
								paramTypes.add(0);
								params.add("Instant Auto Risk Clear");//comments
								paramTypes.add(0);
							}
							else if("H".equals(fiercoStatus))
							{
								params.add("161");//statusCode
								paramTypes.add(0);
								params.add("Risk Hold");//comments
								paramTypes.add(0);
							}
							params.add("-7");//updatedBy
							paramTypes.add(0);

							quries.add(insQry.toString());

							paramsList.add(params);
							paramTypesList.add(paramTypes);		
							
							//check for blacklist name match 
							GroupCustomerRiskLimitController  groupcustlimitCtrl = new GroupCustomerRiskLimitController();
							ArrayList blacklistedData = new ArrayList();
							ArrayList blacklistedMatch = new ArrayList();
							blacklistedData.add(groupId);
							blacklistedData.add(rgtn);//"" + sendUserId);
							
							try
							{
								blacklistedMatch = groupcustlimitCtrl.getBlackListDtls(blacklistedData);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getBlackListDtls()",  "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL,groupId);
							}

							if(blacklistedMatch != null && blacklistedMatch.size() > 1)	
							{
								blackListMatchStatus = "Y";
								
								if("S".equals(fiercoStatus))
								{
									if(!"IUS".equals(groupId))
									{	
										updQry		= new StringBuffer();
										params		= new ArrayList<Object>();
										paramTypes	= new ArrayList<Integer>();
		
										updQry.append(" UPDATE  TransactionStatusDetails SET	");						
										updQry.append("		statusCode			= '901',	");
										updQry.append("		authorizedBy		= ? ,		");
										updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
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
									}
								}
							}*/
							//check for blacklist name match

							try 
							{
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										if("S".equals(fiercoStatus))
										{
												nextStep = "TXN_DISB";	
											
												EventHandler eh = new EventHandler();
												eh.setGroupId(groupId); //Group Id
												eh.setUserId(sendUserId);											
												eh.setRgtn(rgtn);
												
												if("FERINST".equals(programModeCode))
												{
													eh.setEventName("MAIL_TXN_STATUS_162_FERINST");
													eh.raiseEvent();
		
													eh.setEventName("SMS_TXN_STATUS_162_FERINST");
													eh.raiseEvent();
												}
												else if(!"FEROB".equals(programModeCode))
												{
													eh.setEventName("MAIL_TXN_STATUS_162");
													eh.raiseEvent();
		
													eh.setEventName("SMS_TXN_STATUS_162");
													eh.raiseEvent();
												}
												else
												{
													eh.setEventName("MAIL_TXN_STATUS_162");
													eh.raiseEvent();
		
													eh.setEventName("SMS_TXN_STATUS_162");
													eh.raiseEvent();
												}
												
												if("IUK".equals(groupId))
												{
													RGUserController  rgUserCntrl = new RGUserController();
													ArrayList userData   = new ArrayList();
													
													try
													{
														userData = rgUserCntrl.getSenderKYCDetails(groupId,sendUserId);
													}
													catch(Throwable t)
													{
														Logger.log(" Error in getSenderDetails " ,  "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL,groupId);
													}
													
													if(userData != null && userData.size() > 0)	
													{
														String[] temp1 = (String[]) userData.get(0);
														
														String verificationStatus = temp1[23] == null ? "" : temp1[23];
														String fircoTrustStatus = temp1[20] == null ? "" : temp1[20];
														
														String verifyStatus = "S";
														
														quries	        = new ArrayList();
														paramsList      = new ArrayList<ArrayList<Object>>();
														paramTypesList  = new ArrayList<ArrayList<Integer>>();
														
														Logger.log("verificationStatus :"+verificationStatus+": fircoTrustStatus :"+fircoTrustStatus+": for rgtn :"+rgtn , "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);
														
														if("FAIL".equals(verificationStatus))
														{
															verifyStatus = "R";
															message = "KYC Reject";
															nextStep = "Transaction Verification Failed";
															
															updQry		= new StringBuffer();
															params		= new ArrayList<Object>();
															paramTypes	= new ArrayList<Integer>();
							
															updQry.append(" UPDATE  TransactionStatusDetails SET	");						
															updQry.append("		statusCode			= '306',	");
															updQry.append("		authorizedBy		= ? ,		");
															updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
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
														}
														else if("PEP".equals(verificationStatus))
														{
															verifyStatus = "R";
															message = "KYC Reject";
															nextStep = "Transaction Verification Failed";
															
															updQry		= new StringBuffer();
															params		= new ArrayList<Object>();
															paramTypes	= new ArrayList<Integer>();
							
															updQry.append(" UPDATE  TransactionStatusDetails SET	");						
															updQry.append("		statusCode			= '908',	");
															updQry.append("		authorizedBy		= ? ,		");
															updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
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
														}
														else if(("PENDING".equals(verificationStatus) || "SUCCESS".equals(verificationStatus)) && ("U".equals(fircoTrustStatus) || "H".equals(fircoTrustStatus)))
														{
															verifyStatus = "R";
															message = "KYC PENDING";
															nextStep = "Transaction Verification PENDING";
															
															updQry		= new StringBuffer();
															params		= new ArrayList<Object>();
															paramTypes	= new ArrayList<Integer>();
							
															updQry.append(" UPDATE  TransactionStatusDetails SET	");						
															updQry.append("		statusCode			= '908',	");
															updQry.append("		authorizedBy		= ? ,		");
															updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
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
														}
														
														if("R".equals(verifyStatus)) 
														{
															insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);
														}
														
														if("R".equals(verifyStatus))
															nextStep = "Transaction Verification PENDING";
														else
															nextStep = "TXN_DISB";	
															
														Logger.log("nextStep :" + nextStep +": verifyStatus :" + verifyStatus + ": message :"+ message+ ": Queries :"+ quries +": paramsList :"  + paramsList +": insertResult :"  + insertResult , "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO,groupId);
													}
												}
											
										}
										else if("H".equals(fiercoStatus))
										{
											nextStep = "Risk Hold Queue";
											
											EventHandler eh = new EventHandler();
											eh.setGroupId(groupId); //Group Id
											eh.setUserId(sendUserId);											
											eh.setRgtn(rgtn);

											eh.setEventName("MAIL_TXN_KYC_STATUS_161");
											eh.raiseEvent();
											
											eh.setEventName("SMS_TXN_KYC_STATUS_161");
											eh.raiseEvent();
										}
										else if("R".equals(fiercoStatus))
										{
											EventHandler eh = new EventHandler();
											eh.setGroupId(groupId); //Group Id
											eh.setUserId(sendUserId);											
											eh.setRgtn(rgtn);

											eh.setEventName("MAIL_TXN_KYC_STATUS_310");
											eh.raiseEvent();
											
											eh.setEventName("SMS_TXN_KYC_STATUS_310");
											eh.raiseEvent();
										}
										
										statusUpdated = statusTo;
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords" + " : " + groupId + " : " +  rgtn, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL,groupId);
								insertResult = -1;
							}
						}
						else if("R".equals(fiercoStatus))
						{
							/*ArrayList<String> transactionData = new ArrayList<String>();

							transactionData.add(rgtn);//0
							transactionData.add(groupId);
							transactionData.add(sendUserId);//2
							transactionData.add("-7");//3		updated By "SYSTEM"
							transactionData.add(roleId);//4
							transactionData.add(sendCountryCode);//5
							transactionData.add(sendCurrencyCode);//6
							transactionData.add(recvCountryCode);//7
							transactionData.add(recvCurrencyCode);//8
							transactionData.add(sendAmount);//9
							transactionData.add("");//10
							transactionData.add("30101");//11
							transactionData.add("Y");//12
							*/
							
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
							transactionData.add(statusTo);//28
							
							try
							{
								insertResult  = txnReconCntrl.updateTransactionCancelStatus(transactionData);
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling updateTransactionCancelStatus", "RiskProcessingFircoIndia.java","RiskProcessingFircoIndia", t, Logger.CRITICAL, groupId);
							}
							
							Logger.log( "Transaction Risk Closed :  " + insertResult + "  rgtn : " + rgtn, "RiskProcessingFircoIndia.java","RiskProcessingFircoIndia", null, Logger.INFO,groupId);

							if(insertResult < 1)
								message = "Error while Tranaction Closed";
							else
							{
								message = "Risk Tranaction Closed";
								nextStep = "Tranaction Closed";
								statusUpdated = "301";
							}

							//call refund api if it is from GlobalPay
							if(false) //"PG".equals(payModeType) && insertResult > 0)
							{
								ArrayList<String> refundData = new ArrayList<String>();

								refundData.add(groupId);//0
								refundData.add(sendUserId);//1
								refundData.add(sendUserId);//2 ///being passed empty
								refundData.add(roleId);//3
								refundData.add(rgtn);//4
								refundData.add(txnRefNo);//5
								refundData.add(sendAmount.replaceAll("\\.",""));//6
								refundData.add(sendCurrencyCode);//7

								String refundResponse = "";

								refundResponse = refundGlobalPayTxn(refundData);
								
								Logger.log("refundResponse : " + refundResponse + " groupId : " + groupId + "  sendUserId: " + sendUserId + "  rgtn : " + rgtn + " sendAmount : " + sendAmount, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);

								if("S".equals(refundResponse))
								{
									quries		= new ArrayList();
									paramsList  = new ArrayList<ArrayList<Object>>();
									paramTypesList = new ArrayList<ArrayList<Integer>>();

									Logger.log("Started Refund process : groupId : " + groupId + "  sendUserId: " + sendUserId + "  rgtn : " + rgtn + " sendAmount : " + sendAmount, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);

									updQry		= new StringBuffer();
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();

									updQry.append(" UPDATE  TransactionStatusDetails SET	");
									updQry.append("		statusCode			= '307',	");  //refund
									updQry.append("		authorizedBy		= ? ,		");
									updQry.append("		authorizedDate		= " + currentdatetime + ",  ");	
									updQry.append("		recordStatus		= 'A' 		");
									updQry.append("	WHERE 								");
									updQry.append("		rgtn				= ?			");

									params.add("-7");
									paramTypes.add(0);
									params.add(rgtn);
									paramTypes.add(0);
									
									quries.add(updQry);
									paramsList.add(params);
									paramTypesList.add(paramTypes);								

									try 
									{
										Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);
										
										if(!errFlag)
										{
											insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);
										}
									}
									catch (Throwable t) 
									{
										errFlag = true;
										Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords" + " : " + groupId + " : " +  rgtn, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL, groupId);
										insertResult = -1;
									}	
								}
							}
							//call refund api if it is from GlobalPay

						}

						Logger.log("Inside Ferco Check insertResult : " + insertResult + " : " + nextStep + " : " + groupId + " : " +  rgtn , "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);
						
						if("TXN_DISB".equals(nextStep))
						{
							DisbUtil2 disb2 = new DisbUtil2();
							ArrayList<String> fileData = new ArrayList<String>();
							fileData.add(rgtn);
							disb2.txnDisbursementProcess(groupId, fileData);
						}
					}

					// if Fercosoft success
						//next Step = "Deal Booking"
						//riskClear = "Y";
					// if Fercosoft fail 						
						//close transaction 
					// if Fercosoft Hold
						//nextStep  = "Verification Exception Queue";
				}
				else
				{
					message = "Can not process this transaction"; 
					
					Logger.log("Can not process this transaction : rgtn " + rgtn + " : " + nextStep + " : " + statusCode + " : " +  groupId + " : " +  errFlag , "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);
				}
				
				Logger.log("after RiskCheck nextStep : " + nextStep + " : " + groupId + " : " +  rgtn, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);


			}
			else
			{
				message = "No record found";
				Logger.log("No record found for rgtn " + rgtn + "  errFlag : " + errFlag, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			message = "rgtn Missing"; 
			Logger.log("rgtn Missing for rgtn " + rgtn + " fiercoStatus : " + fiercoStatus + " fircoRespUpdateResult : " + fircoRespUpdateResult, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.CRITICAL, groupId);	
		}
		
		Logger.log("after lifecycle nextStep : " + nextStep + " : " + errFlag + " : " + groupId + " : " +  rgtn, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);

		String mailContent = "";
		if(!errFlag)
		{
			mailContent = mailContent + "\n" +  rgtn + "	-   " +  sendCurrencyCode + " " +  sendAmount + "    -    " + statusUpdated + "    -     "  + "SUCCESS ";
		}
		else
		{
			mailContent = mailContent + "\n" + rgtn + "	-   " +  sendCurrencyCode + " " +  sendAmount + "      -    " + statusUpdated + "    -     " + "FAIL   ";
		}

		Logger.log("Final Status nextStep : " + nextStep + " : " + errFlag + " : " + groupId + " : " +  rgtn + " : " + mailContent, "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, groupId);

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
					Logger.log("updateFircoSoftKYCData updQry :"+updQry+": param :"+params+":", "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", null, Logger.INFO, (String)fircoData.get(0));
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)fircoData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFircoSoftKYCData", "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL, (String)fircoData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFircoSoftKYCData", "RiskProcessingFircoIndia.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL, (String)fircoData.get(0));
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

	
	public String refundGlobalPayTxn(ArrayList refundData)
	{  
		String refundResponse = "F";

		IntegrationsController intgCntrl = new IntegrationsController();
		Integrations intg = new Integrations();

		HashMap<String,String> propMap = new HashMap<String,String>();

		String readTimeOut = "",connectionTimeOut = "", merchantId = "", sharedSecret = "", rebatePassword = "";
		String groupId = (String)refundData.get(0);			
		String amount = (String)refundData.get(6);			
		String currency = (String)refundData.get(7);
		
		try
		{
			propMap = intgCntrl.getApiPropDetails((String)refundData.get(0),  "GLOBALPAY_REFUND");
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in RiskProcessingFircoIndia getApiPropDetails()", "API_Integrations.java","RiskProcessingFircoIndia", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("GLOBALPAY_REFUND propMap : " + propMap , "API_Integrations.java", "RiskProcessingFircoIndia", null, Logger.DEBUG,groupId);
	
		ArrayList gpData = new ArrayList();
		try
		{
			gpData = getGlobalPayRespData(refundData);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in getGlobalPayRespData", "API_Integrations.java","RiskProcessingFircoIndia", t, Logger.CRITICAL, groupId);
		}
	
		if((null != gpData && gpData.size() > 0) && (null != propMap && propMap.size() > 0))
		{	
			try
			{
				com.api.remitGuru.component.util.Base64Coder base64 = new com.api.remitGuru.component.util.Base64Coder();
				String [] temp	= (String [])gpData.get(0);
	
				merchantId = propMap.get("merchantId");
				sharedSecret = propMap.get("sharedSecret");
				rebatePassword = propMap.get("rebatePassword");			
				
				String orderId = temp[3]; //base64.decodeString(temp[3]);
	
				String strSHA1Val = generateSHA1String(merchantId, orderId, amount, currency, sharedSecret, rebatePassword, groupId);
	
				String strRefundSHA1Hash = generateSHA1HashValue(rebatePassword);
	
				refundData.add(merchantId);//8
				refundData.add(sharedSecret);//9
				refundData.add(rebatePassword);//10
				refundData.add(strSHA1Val.split("\\|")[0]);//11
				refundData.add(strRefundSHA1Hash);//12
	
				
		
				refundData.add(temp[0]);//13 gpid
				refundData.add(temp[1]);//14 pasRef
				refundData.add(temp[2]);//15 authCode
				refundData.add(orderId);//16 order id
				refundData.add(strSHA1Val.split("\\|")[1]);//17 formattedTimeStamp			
	
				Logger.log("GLOBALPAY_REFUND refundData : " + refundData , "API_Integrations.java", "RiskProcessingFircoIndia", null, Logger.DEBUG,groupId);
	
				refundResponse = intg.GlobalPayRefundIntegration(refundData); //intgCntrl.
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in getGlobalPayRespData refund refundData : " + refundData, "API_Integrations.java","RiskProcessingFircoIndia", t, Logger.CRITICAL, groupId);
			}
		}		
	
		return refundResponse;
	}

	public static String generateSHA1String(String merchantId, String orderId, String amount, String currency, String sharedSecret, String rebatePassword, String groupId)
	{
		String strSHA1Value = "";
		StringBuffer sb = new StringBuffer();

		String formattedTimeStamp = "";		
		
		GroupController grpCntrl = new GroupController();
		
		String sDate = "";
		
		try
		{
			sDate  = grpCntrl.getSqlDate(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getSqlDate  : ", "API_Transactions.java", "RiskProcessingFircoIndia", t, Logger.CRITICAL,groupId);
		}
		
		//LocalDateTime now = LocalDateTime.now(); 
		//DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
		//formattedTimeStamp = now.format(format); 
		formattedTimeStamp =  RGUtil.getStringFomattedDate("yyyyMMddHHmmss", sDate);
		
		Logger.log("formattedTimeStamp : " + formattedTimeStamp + " orderId : " +orderId, "API_Transactions.java", "RiskProcessingFircoIndia", null, Logger.INFO,groupId);
		
		try {
			//Step 1 Concatenate the string 			
			String step1Hash = formattedTimeStamp + "." + merchantId + "." + orderId + "." +  amount + "." + currency + ".";
			
			// Step 2: Generate Hash Value
			step1Hash = generateSHA1HashValue(step1Hash);
			
		    // Step 3: Append shared secret value in the generated hash
			sb.append(step1Hash);
			sb.append(".");
			sb.append(sharedSecret);
			
		    //Step 4 : Again Generate the new Hash Value
			strSHA1Value = generateSHA1HashValue(sb.toString());
			
			
		} catch (Exception e) {
			// TODO: handle exception
			Logger.log("Error in generateSHA1String() : ", "RiskProcessingFircoIndia.java","RiskProcessingFircoIndia", e, Logger.CRITICAL, groupId);
		}
		return strSHA1Value + "|" + formattedTimeStamp;
	}

	public static String generateSHA1HashValue(String inputValue)
	{
		String sha1 = "";
		
		// With the java libraries
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-1");
			digest.reset();
			digest.update(inputValue.getBytes("utf8"));
			sha1 = String.format("%040x", new BigInteger(1, digest.digest()));
		} catch (Exception e){
			Logger.log("Error in generateSHA1HashValue() : ", "RiskProcessingFircoIndia.java","RiskProcessingFircoIndia", e, Logger.CRITICAL);
		}

		// With Apache commons
		sha1 = org.apache.commons.codec.digest.DigestUtils.sha1Hex( inputValue );
		
		//return sha1.toUpperCase();
		return sha1;
	} 

	public ArrayList getGlobalPayRespData(ArrayList refundData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    ");
		query.append("	 		a.gpid,							    ");//0
		query.append("	 		a.pasRef,						    ");//1
		query.append("	 		a.authCode,                         ");//2
		query.append("	 		a.order_id                          ");//3
		query.append(" FROM 									    ");
		query.append("		 	GlobalPayReqResDtls a			    ");
		query.append("	WHERE 									    ");
		//query.append("		a.status		= 'S'                   ");
		query.append("		a.respResult	= '00'                  ");		
		query.append("  AND a.groupId 		= ?                     ");
		query.append("  AND a.rgtn	 		= ?                     ");

		params.add((String)refundData.get(0)); // groupId
		paramTypes.add(0);
		params.add((String)refundData.get(4)); // rgtn
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String) refundData.get(0));
			Logger.log(" getGlobalPayRespData selQry: " + query + "\n params : " + params + "\n result : " + result.size(), "RiskProcessingFircoIndia.jsp", "RiskProcessingFircoIndia", null, Logger.INFO,(String) refundData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGlobalPayRespData", "RiskProcessingFircoIndia.jsp", "RiskProcessingFircoIndia", t, Logger.CRITICAL,(String) refundData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	

}
