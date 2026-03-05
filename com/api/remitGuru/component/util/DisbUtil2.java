package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.GroupCustomerRiskLimitController;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class DisbUtil2 
{
	SQLRepositoryController repository = new SQLRepositoryController();
	Integrations intgUtil = new Integrations();
	
	//global variables to be accessed in all threads
	HashMap<String, String> grpCntMandateAccNoMap = new HashMap<String, String>();
	HashMap<String, String> grpCntMandateVostroAccMap = new HashMap<String, String>();
	HashSet<String> mandateAccNoList = new HashSet<String>();
	HashSet<String> mandateVostroAccNoList = new HashSet<String>();
	HashSet<String> mandateAccNoSkipList = new HashSet<String>();
	HashMap<String, BigDecimal> mandateAccNoBalanceMap = new HashMap<String, BigDecimal>();
	boolean multiThreadFlag = true; //need to get via groupService
	RGUtil rgUtil = new RGUtil();
	String mandateBlock = "" ,fircoResult = "";
	
	
	public void txnDisbursementProcess(String groupId, ArrayList<String> fileData)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		mandateBlock = "";
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "DISBURSEMENT_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("DISBURSEMENT_DAEMON() >> Exception in checking Daemon Status groupId : "+groupId, "DisbProcessing.java", "DisbProcessing", e, Logger.CRITICAL, groupId);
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

		Logger.log("Disb Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);


		if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
		{
			if(null != fileData && fileData.size() > 0)
			{
				try
				{
					TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
					String rgtnList = "";
					
					rgtnList = (String)fileData.get(0);
					
					ArrayList txnData = new ArrayList();
					try
					{
						//txnData = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtnList);
						txnData = getTranDisbursementDtl(groupId, rgtnList);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
					}
					
					if(null != txnData && txnData.size() > 0)
					{
						getGroupCountryWiseMandte(groupId);
						
						try
						{
							getDistinctMandate(txnData, groupId);
							
							getBalanceMandatewise(groupId, mandateVostroAccNoList, "", "");
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("Unique Mandate list mandateVostroAccNoList :"+mandateVostroAccNoList+":"+
								" Balance Map mandateAccNoBalanceMap :"+mandateAccNoBalanceMap+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
						
						if(null != mandateAccNoBalanceMap  && mandateAccNoBalanceMap.size() > 0)
						{
							String mandatesActiveRes = getActiveMandates(groupId);	
							
							ArrayList ifscFileData = new ArrayList();
							
							for(int i=0; i < txnData.size(); i++)
							{
								ifscFileData.add(""+((String[])txnData.get(i))[73]);
							}
							
							HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
							ifscCodeMap = getIFSCCodeList(groupId, ifscFileData);
			
							Logger.log("ifscCodeMap : " + ifscCodeMap, "DisbProcessing.java","DisbProcessing", null, Logger.INFO,groupId);

							for(int i=0; i < txnData.size(); i++)
							{
								String temp[] = (String[])txnData.get(i);
								
								int updDisbStatusResult = -1, insDisbStatusResult = -1;
								String userId = "", rgtn = "", mandateType = "", txnRefno = "", recvAmt = "", recvCountryCode = "", currentStatus = "", recvMicr = "", recvAccType = "";
								String colResult ="", disbResult = "",responeCodeDesc="",disbActCode ="",disbRespText ="", disbStatus = "", disbErrCode = "", toStatusCode = "", updatedBy = "", updatedUlid = "", cdciDisbResult = "", cdciDisbStatus = "";
								String sendModeCode = "", programCode = "", amtArrivedDate = "", sendAmount ="", sendCurrencyCode = "", convSendAmount = "", feeTxnAmt = "";
								int attemptCnt = 0;
								String resaon204Remark = "", purposeCode ="", sendCountryCode = "", recvNickName = "";
								//need to add other data or we can pass the temp directly
								
								updatedBy = "-7"; updatedUlid = "-33"; disbStatus = "P"; cdciDisbStatus = "P";
								
								rgtn 		= temp[0] == null ? "" : temp[0];
								currentStatus= temp[1] == null ? "" : temp[1];
								//mandateType = temp[54] == null ? "" : temp[54];
								txnRefno	= temp[35] == null ? "" : temp[35];
								recvAmt		= temp[23] == null ? "" : temp[23];
								recvCountryCode = temp[24] == null ? "" : temp[24];
								recvMicr	= temp[73] == null ? "" : temp[73];
								userId	= temp[53] == null ? "" : temp[53];
								attemptCnt = temp[75] == null ? 0 : Integer.parseInt("" + temp[75]);
								sendModeCode = temp[8] == null ? "" : temp[8];
								programCode = temp[26] == null ? "" : temp[26];
								amtArrivedDate = temp[76] == null ? "" : temp[76];
								sendAmount = temp[7] == null ? "" : temp[7];
								sendCurrencyCode = temp[6] == null ? "" : temp[6];
								sendCountryCode = temp[5] == null ? "" : temp[5];
								convSendAmount = temp[78] == null ? "" : temp[78];
								feeTxnAmt = temp[79] == null ? "" : temp[79]; 
								purposeCode = temp[80] == null ? "" : temp[80]; 
								recvAccType = temp[19] == null ? "" : temp[19]; 
								recvNickName = temp[10] == null ? "" : temp[10]; 
								
								//need to add status and flag check in cases of initial disbursement attempt failed
								if(!("152".equals(currentStatus) || ("162".equals(currentStatus) || "202".equals(currentStatus) || "904".equals(currentStatus) || "211".equals(currentStatus) || "212".equals(currentStatus) || "213".equals(currentStatus) || "111".equals(currentStatus))))
								{
									Logger.log("Current Status id " + currentStatus + " : for rgtn :"+rgtn+": with mandateType :"+mandateType, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);

									continue;
								}
								
								Logger.log("above if currentStatus >>:" + currentStatus+": for groupId : "+groupId + " rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
								
								if("152".equals(currentStatus))
								{
									Logger.log("Under If currentStatus >>:" + currentStatus+": for groupId : "+groupId + " rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
									if(!"IUS".equals(groupId))
									{
										Logger.log(" for groupId : "+groupId + " rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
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
											Logger.log("Error in DisbProcessing getBlackListDtls()", "DisbProcessing.jsp", "DisbProcessing", t, Logger.CRITICAL);
										}
	
										if(blacklistedMatch != null && blacklistedMatch.size() > 1)	
										{
											ArrayList quriesb	                         = new ArrayList();
											ArrayList<ArrayList<Object>> paramsListb      = new ArrayList<ArrayList<Object>>();
											ArrayList<ArrayList<Integer>> paramTypesListb = new ArrayList<ArrayList<Integer>>();
											ArrayList<Object> paramsb		             = new ArrayList<Object>();
											ArrayList<Integer> paramTypesb	             = new ArrayList<Integer>();
											StringBuffer updQryb		                 = new StringBuffer();
											int insertResult		                     = -1;
											
											updQryb.append(" UPDATE  TransactionStatusDetails SET	");						
											updQryb.append("		statusCode			= '901',	");
											updQryb.append("		updatedBy			= ? ,		");
											updQryb.append("		updateddate			= " + currentdatetime + ",  ");
											updQryb.append("		authorizedBy		= ? ,		");
											updQryb.append("		authorizedDate		= " + currentdatetime + ",  ");
											updQryb.append("		recordStatus		= 'A' 		");
											updQryb.append(" WHERE 									");
											updQryb.append("		rgtn				= ?			");
			
											paramsb.add("-7");
											paramTypesb.add(0);
											paramsb.add("-7");
											paramTypesb.add(0);
											paramsb.add(rgtn);
											paramTypesb.add(0);
											
											paramsListb.add(paramsb);
											paramTypesListb.add(paramTypesb);
			
											quriesb.add(updQryb.toString());
											
											try 
											{
												//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
												insertResult = repository.executeBatch(quriesb, paramsListb, paramTypesListb, groupId);
											}
											catch(Throwable t)
											{
												Logger.log("Error in updateTransactionStatus", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
											}
											
											Logger.log("Black List Found Current Status id " + currentStatus + " : for rgtn :"+rgtn+": insertResult : "  + insertResult + " with mandateType :"+mandateType, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
	
											continue;									
										}
									}
									//check for blacklist name match
								}
								//firco india call
								Logger.log("before execution of firco India currentStatus >>:" + currentStatus+": for groupId : "+groupId + " rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
								
								if(!"162".equals(currentStatus))
								{
									Logger.log(" Firco India Continuty currentStatus under if block :" + currentStatus+": for groupId : "+groupId + " rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
									//if(!("ICA".equals(groupId) || "IUK".equals(groupId)))
									if("ICA".equals(groupId)|| "IUK".equals(groupId))
									{
										Logger.log(" for groupId : "+groupId + " rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
										try
										{
											HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
											FircosoftIndiaContinuityWrite fircINCntWrite = new FircosoftIndiaContinuityWrite();
											rgtnKycStatusMap = fircINCntWrite.sendToFircosoftIndia_KYC(groupId, rgtn,"POST");
											Logger.log("Send to Firco India Continuty Result :" + rgtnKycStatusMap+": for groupId : "+groupId + " rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
											
											fircoResult = "Sent";
										}
										catch(Throwable t)
										{
											fircoResult = "Sent Fail";
											Logger.log("Error in Send to Firco India Continuty  groupId :"+groupId+" rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
										}
										Logger.log("Firco India Continuty Process fircoResult :"+fircoResult+": for groupId : "+groupId + " rgtn : " + rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
										continue;
									}
								}
								
								if(attemptCnt > 0)
								{
									mandateType = temp[54] == null ? "" : temp[54];
								}
								else
								{
									//=================== Check mandate type ===========================									
									String  splitIMPSFlag = "N", isSameBankFlagA = "", isIMPSBankFlagA = "", txnRefNumber = rgtn ,splitTxnAmt =""; 
									ArrayList txnArray = new ArrayList();	
									Double transferAmountD =  Double.parseDouble("" + recvAmt);
									mandateType = "";
	
									String mandatesActive = mandatesActiveRes;
	
									Logger.log("mandatesActive : " + mandatesActive, "DisbProcessing.java","DisbProcessing", null, Logger.DEBUG, groupId);
									
									// check the priorities here 
									if(mandatesActive == null || mandatesActive.isEmpty())
									{
										mandateType = "";							
									}
									else
									{			
										mandatesActive = mandatesActive.replace(mandateBlock,"");
										
										isSameBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[0];
										isIMPSBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[1];
										
										Logger.log("Final mandatesActive  : " + mandatesActive + " transferAmountD : " +  transferAmountD + " isSameBankFlagA : "+isSameBankFlagA +  " isIMPSBankFlagA : " + isIMPSBankFlagA + " splitIMPSFlag : " + splitIMPSFlag + " txnRefNumber : " + txnRefNumber, "DisbProcessing.java","DisbProcessing", null, Logger.INFO,groupId);
										
										if("Y".equals(isSameBankFlagA) && mandatesActive.contains("IFT")) {
											mandatesActive = "IFT";
											mandateType = "IFT";
										} else {
											mandatesActive = mandatesActive.replace("IFT","");
											
											Logger.log("Final mandatesActive2 for non SB  : " + mandatesActive + " transferAmountD : " +  transferAmountD, "DisbProcessing.java","DisbProcessing", null, Logger.INFO,groupId);
																						
											String[] activeMandatesList =  mandatesActive.split(",");
											
											for(String selectedMandate : activeMandatesList){
																	
												if(!"".equals(selectedMandate))
												{
													txnArray = classifyPaymentType(mandatesActive, selectedMandate, transferAmountD, isSameBankFlagA, isIMPSBankFlagA, splitIMPSFlag, txnRefNumber,recvAccType,splitTxnAmt,groupId);
																		
													if(txnArray != null && txnArray.size() > 0 ) 
													{
														String splitAmt[] = (String [])txnArray.get(0);
														Logger.log("TxnRefno : "+splitAmt[1]+" and txnAmount : "+ splitAmt[0] + " mandateType : "+splitAmt[2], "DisbProcessing.java","DisbProcessing", null, Logger.INFO,groupId);
														mandateType = splitAmt[2];
														break; // transaction was successful to no need to try the next mandate
													} 									
												}
													
												// remove the first mandate from comma seperated list 
												mandatesActive = mandatesActive.substring(mandatesActive.indexOf(",") + 1);						
											}
										}
										Logger.log("Final mandatesActive2  : " + mandatesActive + " transferAmountD : " +  transferAmountD, "DisbProcessing.java","DisbProcessing", null, Logger.INFO,groupId);
									}
									//=================== Check mandate type ===========================
								}
								
								String key = "", keyAccNo = "", vostroAccNo = "";
								key = groupId +"~"+ recvCountryCode +"~"+ mandateType;
								keyAccNo = grpCntMandateAccNoMap.get(key) == null ? "" : grpCntMandateAccNoMap.get(key);
								
								vostroAccNo = grpCntMandateVostroAccMap.get(key)   == null ? "" : grpCntMandateVostroAccMap.get(key);
								
								Logger.log("Started disbursement for rgtn :"+rgtn+": with mandateType :"+mandateType+": key :"+key+": mandateAccNoBalanceMap :"+mandateAccNoBalanceMap+
										": recvAmt :"+recvAmt+": keyAccNo :"+keyAccNo.replaceAll("\\w(?=\\w{4})","*")+" vostroAccNo :" + vostroAccNo.replaceAll("\\w(?=\\w{4})","*") + ": mandateAccNoSkipList :"+mandateAccNoSkipList+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
								
								if(mandateAccNoSkipList.contains(vostroAccNo)) {
									continue;
								}
								
								boolean procFlg = checkBalance(key, recvAmt, "D");
								
								Logger.log("Balance check for rgtn :"+rgtn+": with mandateType :"+mandateType+": key :"+key+": procFlg :"+procFlg+": mandateAccNoBalanceMap :"+mandateAccNoBalanceMap+": recvAmt :"+recvAmt+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
								
								if(!procFlg) {
									
									Logger.logEvent(groupId,userId,"","211",currentStatus,"Processing","Insufficient Nostro Balance");
									
									//update txn status as insufficient balance
									ArrayList disbStatusData = new ArrayList();
									disbStatusData.add(groupId);
									disbStatusData.add(rgtn);
									disbStatusData.add("211"); //insufficient balance
									disbStatusData.add(updatedBy);
									disbStatusData.add(updatedUlid);
									disbStatusData.add("");
									disbStatusData.add("");
									disbStatusData.add("");
									
									updDisbStatusResult = updateTransactionInsufficientBalance(disbStatusData);
									
									Logger.log("Balance check for rgtn :"+rgtn+": updated updDisbStatusResult : " + updDisbStatusResult, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																		
									//do not process
									//check for minimum
									//chkBalGreaterThanMinAmt(ArrayList txnData, String mandateType, String mandateTypeKey, int startIndex)
									boolean minAmtGreaterThanBalFlag = chkBalGreaterThanMinAmt(txnData, mandateType, key, i);
									
									if(minAmtGreaterThanBalFlag)
									{
										//need to move to next record or
										continue;
										//if needed we can do a balance inquiry and then again call chkBalGreaterThanMinAmt --> if false turn off mandate
										//if independent thread for mandate then direct break with proper log
									}
									else
									{
										mandateAccNoSkipList.add(vostroAccNo);
										//set a turn off event for the current mandate
									}
								}
								
								if(procFlg)
								{
									try
									{
										ArrayList disbStatData = new ArrayList();
										disbStatData.add(groupId);
										disbStatData.add(rgtn);
										disbStatData.add(toStatusCode);
										disbStatData.add(updatedBy);
										disbStatData.add(updatedUlid);
										disbStatData.add(disbStatus);
										disbStatData.add(mandateType);
										disbStatData.add(txnRefno);
										
										insDisbStatusResult = addTxnDisbursementData(disbStatData);
									}
									catch(Throwable t)
									{
										Logger.log("Error while disbursement process for rgtn :"+fileData+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
									}
									Logger.log("Disbursement status add for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
									
									
									if(insDisbStatusResult == 1 || insDisbStatusResult == -10)
									{
										//accounting Entry
										
										ArrayList accEntryStatusData = new ArrayList();
										accEntryStatusData.add(groupId); //groupId
										accEntryStatusData.add(rgtn);	//rgtn
										
										String accEntryStatus = "N";
										
										accEntryStatus = checkTxnCollAccountingStatus(accEntryStatusData);
										
										Logger.log("accounting entry status : " + accEntryStatus + " : " + groupId + " : " +  rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
										
										if(accEntryStatus.equals("N"))
										{
											String cdciInterationalStatus = "";
											ArrayList accTransferData = new ArrayList();
											String sourceAccNo = "1111111";  //dummy acc no overwrite in integation
											String recvAccNo = "222222";  //dummy acc no overwrite in integation
												
											try
											{	
												accTransferData.add(userId); //sendUserId
												accTransferData.add(rgtn);	//rgtn
												accTransferData.add(sendAmount);//txnAmt
												accTransferData.add(sendAmount);//authNum
												accTransferData.add(sendCurrencyCode);//currency
												accTransferData.add(txnRefno);// txnRefno
												accTransferData.add(feeTxnAmt);//feeTxnAmt
												accTransferData.add(convSendAmount);//feeTxnAmt
												accTransferData.add(sendModeCode);//sendModeCode
												accTransferData.add(programCode);//programCode
												accTransferData.add(purposeCode);//purposeCode
																				
												cdciInterationalStatus =  callCDCIIntegrationTransaction(groupId, accTransferData,  sourceAccNo,  recvAccNo);
											}
											catch(Throwable t)
											{	
												Logger.log("Error while calling callCDCIIntegrationTransaction", "DisbProcessing.java","DisbProcessing", t, Logger.CRITICAL, groupId);
											}
											
											Logger.log("after AmtArrived callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + groupId + " : " +  rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
											
											String collStatus = cdciInterationalStatus.split("~")[0];
											
											//update txnCollstatus
											int accountingResult = -1;
											try
											{
												accTransferData = new ArrayList();
												accTransferData.add(groupId);
												accTransferData.add(rgtn);	//rgtn
												accTransferData.add(collStatus);
												accTransferData.add("");
												
												accountingResult = updateTxnCollStatus(accTransferData);
												
												if("SUCCESS".equals(collStatus))
													colResult = "SUCCESS~SUCCESS";
												else
												{
													colResult = "FAIL~COLLECTION_FAIL";
													resaon204Remark = "Amount collection failed";													
												}
											}
											catch(Throwable t)
											{	
												Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "DisbProcessing.java","DisbProcessing", t, Logger.CRITICAL, groupId);
											}
											
											Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + groupId + " : " +  rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
										}
										else if(accEntryStatus.equals("Y"))
											colResult = "SUCCESS~SUCCESS";
										
										//accounting Entry
										Logger.log("after accounting entry callCDCIIntegrationTransaction colResult : " + colResult + " : " + groupId + " : " +  rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);

										if("SUCCESS~SUCCESS".equals(colResult))
										{
											if("IFT".equals(mandateType))
											{
												String cdciActCode = "", addnDataPvt127 = "";
												
												if(insDisbStatusResult == -10)// check inquiry
												{
													disbResult = checkInquiry(groupId, rgtn, txnRefno, mandateType, ""+attemptCnt);
													
													String inqStatus = disbResult.split("~")[0];
													
													if("NODATAFOUND".equals(inqStatus))
													{
														disbResult = callCDCIIntegrationDisb(groupId, temp, vostroAccNo, (temp[18] == null ? "" : temp[18]), "IFT");
													}
												}
												else
												{	
													//call ift integration
													
													disbResult = callCDCIIntegrationDisb(groupId, temp, vostroAccNo, (temp[18] == null ? "" : temp[18]), "IFT");
												}
												
												Logger.log("IFT disbResult:"+disbResult, "DisbProcessing.java","DisbProcessing", null, Logger.INFO, groupId);
												
												cdciDisbStatus = disbResult.split("~")[0];
		
												if("SUCCESS".equals(cdciDisbStatus)) {
													cdciDisbStatus = "S";
												}
												else if("HOLD".equals(cdciDisbStatus)) 
												{
													cdciDisbStatus = "H";
													try
													{
														cdciActCode = disbResult.split("~")[1];
													}
													catch(Throwable t)
													{	
														Logger.log("Error while splitting disbResult for index 1 :", "DisbProcessing.java","DisbProcessing", t, Logger.CRITICAL, groupId);
													}
													
													resaon204Remark = "CDCI Fund Transfer Hold Act Code :"+cdciActCode;
												}
												else 
												{	
													cdciDisbStatus = "F";
														
													try
													{
														cdciActCode = disbResult.split("~")[1];
													}
													catch(Throwable t)
													{	
														Logger.log("Error while splitting disbResult for index 1 :", "DisbProcessing.java","DisbProcessing", t, Logger.CRITICAL, groupId);
													}
														
													if("119".equals(cdciActCode))
													{
														String isWTRBene = isWTRBene(userId,recvNickName,groupId);
														
														if("Y".equals(isWTRBene))
														{
															resaon204Remark = "Account frozen due to WTR";
															disbResult = "WTRFREEZE~FAIL";
														}
														else
														{
															resaon204Remark = "CDCI Fund Transfer Failed:"+cdciActCode;
														}
													}
													else
													{	
														resaon204Remark = "CDCI Fund Transfer Failed:"+cdciActCode;
													}
												}
												
											}
											else if("IMPS".equals(mandateType))
											{
												if(!vostroAccNo.equals(keyAccNo))
													cdciDisbResult = callCDCIIntegrationDisb(groupId, temp, vostroAccNo, keyAccNo, "IMPS");
												else
												{
													cdciDisbResult = "SUCCESS~NA";
													Logger.log("IMPS DISB Accounting entry BYPASS for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
												}	
													
												cdciDisbStatus = cdciDisbResult.split("~")[0];											
												
												if("SUCCESS".equals(cdciDisbStatus))
												{
													if("NA".equals(cdciDisbResult.split("~")[1]))												
														cdciDisbStatus = "NA";
													else
														cdciDisbStatus = "S";
													
													if(insDisbStatusResult == -10)
													{
														disbResult = checkInquiry(groupId, rgtn, txnRefno, mandateType, ""+attemptCnt);
														
														disbStatus = disbResult.split("~")[0];
														
														if ("REPUSH".equals(disbStatus))
														{
															disbResult = callImpsIntegration(temp, groupId, keyAccNo);
														}
														
														Logger.log("IMPS disbResult :"+disbResult+" for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
														
													}
													else
													{
														disbResult = callImpsIntegration(temp, groupId, keyAccNo);
													}
														
													disbStatus = disbResult.split("~")[0];
														
													disbActCode = disbResult.split("~",-1)[2];
													disbRespText = disbResult.split("~",-1)[3];
														
													if("FAIL".equals(disbStatus))
														resaon204Remark = "IMPS Fund Transfer Failed";
														
													/*if("FAIL".equals(disbStatus) || "ERROR".equals(disbStatus))
													{
														cdciDisbResult = callCDCIIntegrationDisb(groupId, temp, keyAccNo, vostroAccNo);
															
														cdciDisbStatus = cdciDisbResult.split("~")[0];
		
														if("SUCCESS".equals(cdciDisbStatus))
															cdciDisbStatus = "R";
													}*/
													responeCodeDesc = disbActCode +"~"+disbRespText;
													
													Logger.log("IMPS disbResult :"+disbResult+" for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
													
												}											
												else
												{
													cdciDisbStatus = "F";
													disbResult = "ERROR~NOTExecuted";	
												}
											}
											else if("NEFT".equals(mandateType))
											{
												ArrayList holdTxnData = new ArrayList();
												try
												{
													holdTxnData = checkTxnHoldTime(groupId, sendCountryCode, recvCountryCode);
												}
												catch(Throwable t)
												{
													Logger.log("Error while calling checkTxnHoldTime for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
												}
												
												Logger.log("holdTxnData :"+holdTxnData.size(), "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
												
												if(null == holdTxnData || holdTxnData.size() <=  0)
												{
													Boolean Neft24Enabled = checkNEFT24Enabled(groupId);
													
													Logger.log("Neft24Enabled :"+Neft24Enabled+": rgtn :"+rgtn+": with mandateType :"+mandateType, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
													
													if(Neft24Enabled)
													{
														boolean includeSunday = true, includeSaturday = false;
														RGUtil rgUtil = new RGUtil();
														boolean holidayFlag = rgUtil.holidayCheck(recvCountryCode, includeSunday, includeSaturday, groupId);
														
														Logger.log("Neft24Enabled :"+Neft24Enabled+" holiday :"+holidayFlag, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
														
														if(holidayFlag)
														{
															Logger.log("inside holiday :"+holidayFlag, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
															
															ArrayList nonOPSHrslimit = new ArrayList();
															try
															{
																nonOPSHrslimit = getNonOpsLimits(groupId, sendCountryCode, recvCountryCode);
															}
															catch(Throwable t)
															{
																Logger.log("Error while calling getNonOperationHrs for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
															}
															
															Logger.log("nonOPSHrslimit :"+nonOPSHrslimit.size()+":for rgtn :"+rgtn+": with mandateType :"+mandateType, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
															
															if(null != nonOPSHrslimit && nonOPSHrslimit.size() >  0)
															{
																String [] temp1	= (String [])nonOPSHrslimit.get(0);
																
																BigDecimal WDHDHrslim =  new BigDecimal(temp1[1] == null ? "0" : temp1[1]);
																BigDecimal payAmount =  new BigDecimal(temp[31] == null ? "0" : temp[31]);
																
																Logger.log("WDHDHrslim :"+WDHDHrslim+": payAmount :"+payAmount+": holidayFlag :"+holidayFlag+" WDHDHrslim.compareTo(payAmount) :"+ WDHDHrslim.compareTo(payAmount), "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																
																if(WDHDHrslim.compareTo(payAmount) > 0)
																{
																	Logger.log("inside weekend limit :"+WDHDHrslim, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	
																	if(!vostroAccNo.equals(keyAccNo))
																		cdciDisbResult = callCDCIIntegrationDisb(groupId, temp, vostroAccNo, keyAccNo, "NEFT");
																	else
																	{
																		cdciDisbResult = "SUCCESS~SUFFICIENT";
																		Logger.log("NEFT DISB Accounting entry BYPASS for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	}
																	
																	cdciDisbStatus = cdciDisbResult.split("~")[0];											
																	
																	if("SUCCESS".equals(cdciDisbStatus))
																	{
																		if("NA".equals(cdciDisbResult.split("~")[1]))												
																			cdciDisbStatus = "NA";
																		else
																			cdciDisbStatus = "S";
							
																		disbResult = callNEFTIntegrationDisb(temp, groupId);
																	}
																	else
																	{
																		cdciDisbStatus = "F";
																		disbResult = "ERROR~NOTExecuted";	
																		resaon204Remark = "NEFT Fund Transfer Failed";
																	}
																	
																	Logger.log("weekend limit disbResult :"+disbResult, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	
																	disbStatus = disbResult.split("~")[0];
																	disbErrCode = disbResult.split("~")[1];
																	
																	if("SUCCESS".equals(disbStatus))
																	{
																		int updateResult = -1;
																		ArrayList limitData = new ArrayList();
																		
																		try
																		{
																			limitData = new ArrayList();
																			limitData.add(groupId);
																			limitData.add(sendCountryCode);	//rgtn
																			limitData.add(recvCountryCode);
																			limitData.add(""+payAmount);
																			limitData.add("WD_HD");
																			
																			updateResult = updateTxnDisbLimitMaster(limitData);
																		}
																		catch(Throwable t)
																		{	
																			Logger.log("Error while calling updateTxnDisbLimitMaster limitData : " + limitData, "DisbProcessing.java","DisbProcessing", t, Logger.CRITICAL, groupId);
																		}
																	}
																}
																else
																{
																	disbResult = "NONOPSHOLD~HOLD";
																	
																	Logger.log("payamount is  greater than weekend limit"+payAmount, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																}
															}
															else
															{
																disbResult = "NONOPSHOLD~HOLD";
																
																Logger.log("limit not defined", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
															}	
														}
														else
														{
															Logger.log("inside else of holidayFlag :"+holidayFlag, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
														
															ArrayList OPSHrsData = new ArrayList();
															
															try
															{
																OPSHrsData = getOperationHrs(groupId, sendCountryCode, recvCountryCode);
															}
															catch(Throwable t)
															{
																Logger.log("Error while calling getNonOperationHrs for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
															}
															
															Logger.log("OPSHrsData :"+OPSHrsData.size()+":for rgtn :"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
															
															if(null != OPSHrsData && OPSHrsData.size() > 0)
															{
																if(!vostroAccNo.equals(keyAccNo))
																	cdciDisbResult = callCDCIIntegrationDisb(groupId, temp, vostroAccNo, keyAccNo, "NEFT");
																else
																{
																	cdciDisbResult = "SUCCESS~SUFFICIENT";
																	Logger.log("NEFT DISB Accounting entry BYPASS for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																}
																
																cdciDisbStatus = cdciDisbResult.split("~")[0];											
																
																if("SUCCESS".equals(cdciDisbStatus))
																{
																	if("NA".equals(cdciDisbResult.split("~")[1]))												
																		cdciDisbStatus = "NA";
																	else
																		cdciDisbStatus = "S";
						
																	disbResult = callNEFTIntegrationDisb(temp, groupId);
																}
																else
																{
																	cdciDisbStatus = "F";
																	disbResult = "ERROR~NOTExecuted";	
																	resaon204Remark = "NEFT Fund Transfer Failed";
																}
															}
															else
															{
																Logger.log("in non OPS Hrs for false holiday for rgtn :"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																
																ArrayList NONOPSHrsData = new ArrayList();
																
																try
																{
																	NONOPSHrsData = getNonOperationHrs(groupId, sendCountryCode, recvCountryCode);
																}
																catch(Throwable t)
																{
																	Logger.log("Error while calling getNonOperationHrs for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
																}
																
																Logger.log("NONOPSHrsData :"+NONOPSHrsData.size()+":for rgtn :"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																
																if(null != NONOPSHrsData && NONOPSHrsData.size() > 0)
																{
																	ArrayList nonOPSHrslimit = new ArrayList();
																	try
																	{
																		nonOPSHrslimit = getNonOpsLimits(groupId, sendCountryCode, recvCountryCode);
																	}
																	catch(Throwable t)
																	{
																		Logger.log("Error while calling getNonOpsLimits for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
																	}
																	
																	Logger.log("nonOPSHrslimit :"+nonOPSHrslimit.size()+":for rgtn :"+rgtn+": with mandateType :"+mandateType, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	
																	if(null != nonOPSHrslimit && nonOPSHrslimit.size() >  0)
																	{
																		String [] temp1	= (String [])nonOPSHrslimit.get(0);
																		
																		BigDecimal NonOPSHrslim =  new BigDecimal(temp1[0] == null ? "0" : temp1[0]);
																		BigDecimal payAmount =  new BigDecimal(temp[31] == null ? "0" : temp[31]);
																		
																		Logger.log("NonOPSHrslim :"+NonOPSHrslim+": payAmount :"+payAmount+": NonOPSHrslim.compareTo(payAmount) :"+NonOPSHrslim.compareTo(payAmount), "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																		
																		if(NonOPSHrslim.compareTo(payAmount) > 0)
																		{
																			Logger.log("inside nonops limit :"+NonOPSHrslim, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																			
																			if(!vostroAccNo.equals(keyAccNo))
																				cdciDisbResult = callCDCIIntegrationDisb(groupId, temp, vostroAccNo, keyAccNo, "NEFT");
																			else
																			{
																				cdciDisbResult = "SUCCESS~SUFFICIENT";
																				Logger.log("NEFT DISB Accounting entry BYPASS for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																			}
																			
																			cdciDisbStatus = cdciDisbResult.split("~")[0];											
																			
																			if("SUCCESS".equals(cdciDisbStatus))
																			{
																				if("NA".equals(cdciDisbResult.split("~")[1]))												
																					cdciDisbStatus = "NA";
																				else
																					cdciDisbStatus = "S";

																				disbResult = callNEFTIntegrationDisb(temp, groupId);
																			}
																			else
																			{
																				cdciDisbStatus = "F";
																				disbResult = "ERROR~NOTExecuted";	
																				resaon204Remark = "NEFT Fund Transfer Failed";
																			}
																			
																			Logger.log("nonops limit disbResult :"+disbResult, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																			
																			disbStatus = disbResult.split("~")[0];
																			disbErrCode = disbResult.split("~")[1];
																			
																			if("SUCCESS".equals(disbStatus))
																			{
																				int updateResult = -1;
																				ArrayList limitData = new ArrayList();
																				
																				try
																				{
																					limitData = new ArrayList();
																					limitData.add(groupId);
																					limitData.add(sendCountryCode);	//rgtn
																					limitData.add(recvCountryCode);
																					limitData.add(""+payAmount);
																					limitData.add("NONOPS");
																					
																					updateResult = updateTxnDisbLimitMaster(limitData);
																				}
																				catch(Throwable t)
																				{	
																					Logger.log("Error while calling updateTxnDisbLimitMaster limitData : " + limitData, "DisbProcessing.java","DisbProcessing", t, Logger.CRITICAL, groupId);
																				}
																			}
																		}
																		else
																		{
																			disbResult = "NONOPSHOLD~HOLD";
																			
																			Logger.log("payamount is  greater than weekend limit"+payAmount, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																		}
																	}
																	else
																	{
																		disbResult = "NONOPSHOLD~HOLD";
																		Logger.log("limit not defined for non ops hours", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	}
																}
																else
																{	
																	Logger.log("NONOPSHrsData not found:"+NONOPSHrsData.size()+":for rgtn :"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	
																	disbResult = "NONOPSHOLD~HOLD";
																}
															}
														}	
													}
													else
													{
														boolean includeSunday = true, includeSaturday = false;
														RGUtil rgUtil = new RGUtil();
														boolean holidayFlag = rgUtil.holidayCheck(recvCountryCode, includeSunday, includeSaturday, groupId);
														
														Logger.log("Neft24Enabled :"+Neft24Enabled+" holiday :"+holidayFlag, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
														
														if(holidayFlag)
														{
															Logger.log("inside holiday :"+holidayFlag, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
															
															disbResult = "NONOPSHOLD~HOLD";
															
															Logger.log("holiay and weekend transaction will be hold"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
														}
														else
														{
															Logger.log("else holiday :"+holidayFlag, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
															
															ArrayList OPSHrsData = new ArrayList();
															
															try
															{
																OPSHrsData = getOperationHrs(groupId, sendCountryCode, recvCountryCode);
															}
															catch(Throwable t)
															{
																Logger.log("Error while calling getOperationHrs for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
															}
															
															Logger.log("OPSHrsData :"+OPSHrsData.size()+":for rgtn :"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
															
															if(null != OPSHrsData && OPSHrsData.size() > 0)
															{
																if(!vostroAccNo.equals(keyAccNo))
																	cdciDisbResult = callCDCIIntegrationDisb(groupId, temp, vostroAccNo, keyAccNo, "NEFT");
																else
																{
																	cdciDisbResult = "SUCCESS~SUFFICIENT";
																	Logger.log("NEFT DISB Accounting entry BYPASS for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																}
																
																cdciDisbStatus = cdciDisbResult.split("~")[0];											
																
																if("SUCCESS".equals(cdciDisbStatus))
																{
																	if("NA".equals(cdciDisbResult.split("~")[1]))												
																		cdciDisbStatus = "NA";
																	else
																		cdciDisbStatus = "S";
						
																	disbResult = callNEFTIntegrationDisb(temp, groupId);
																}
																else
																{
																	cdciDisbStatus = "F";
																	disbResult = "ERROR~NOTExecuted";	
																	resaon204Remark = "NEFT Fund Transfer Failed";
																}
															}
															else
															{
																Logger.log("in non OPS Hrs for false holiday for rgtn :"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																
																ArrayList NONOPSHrsData = new ArrayList();
																
																try
																{
																	NONOPSHrsData = getNonOperationHrs(groupId, sendCountryCode, recvCountryCode);
																}
																catch(Throwable t)
																{
																	Logger.log("Error while calling getNonOperationHrs for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
																}
																
																Logger.log("NONOPSHrsData :"+NONOPSHrsData.size()+":for rgtn :"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																
																if(null != NONOPSHrsData && NONOPSHrsData.size() > 0)
																{
																	ArrayList nonOPSHrslimit = new ArrayList();
																	try
																	{
																		nonOPSHrslimit = getNonOpsLimits(groupId, sendCountryCode, recvCountryCode);
																	}
																	catch(Throwable t)
																	{
																		Logger.log("Error while calling getNonOperationHrs for rgtn :"+rgtnList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
																	}
																	
																	Logger.log("nonOPSHrslimit :"+nonOPSHrslimit.size()+":for rgtn :"+rgtn+": with mandateType :"+mandateType, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	
																	if(null != nonOPSHrslimit && nonOPSHrslimit.size() >  0)
																	{
																		String [] temp1	= (String [])nonOPSHrslimit.get(0);
																		
																		BigDecimal NonOPSHrslim =  new BigDecimal(temp1[0] == null ? "0" : temp1[0]);
																		BigDecimal payAmount =  new BigDecimal(temp[31] == null ? "0" : temp[31]);
																		
																		Logger.log("NonOPSHrslim :"+NonOPSHrslim+": payAmount :"+payAmount+": NonOPSHrslim.compareTo(payAmount) :"+NonOPSHrslim.compareTo(payAmount)+" WDHDHrslim.compareTo(payAmount) :", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																		
																		if(NonOPSHrslim.compareTo(payAmount) > 0)
																		{
																			Logger.log("inside nonops limit :"+NonOPSHrslim, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																			
																			if(!vostroAccNo.equals(keyAccNo))
																				cdciDisbResult = callCDCIIntegrationDisb(groupId, temp, vostroAccNo, keyAccNo, "NEFT");
																			else
																			{
																				cdciDisbResult = "SUCCESS~SUFFICIENT";
																				Logger.log("NEFT DISB Accounting entry BYPASS for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																			}
																			
																			cdciDisbStatus = cdciDisbResult.split("~")[0];											
																			
																			if("SUCCESS".equals(cdciDisbStatus))
																			{
																				if("NA".equals(cdciDisbResult.split("~")[1]))												
																					cdciDisbStatus = "NA";
																				else
																					cdciDisbStatus = "S";

																				disbResult = callNEFTIntegrationDisb(temp, groupId);
																			}
																			else
																			{
																				cdciDisbStatus = "F";
																				disbResult = "ERROR~NOTExecuted";	
																				resaon204Remark = "NEFT Fund Transfer Failed";
																			}
																			
																			Logger.log("weekend limit disbResult :"+disbResult, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																			
																			disbStatus = disbResult.split("~")[0];
																			disbErrCode = disbResult.split("~")[1];
																			
																			if("SUCCESS".equals(disbStatus))
																			{
																				int updateResult = -1;
																				ArrayList limitData = new ArrayList();
																				
																				try
																				{
																					limitData = new ArrayList();
																					limitData.add(groupId);
																					limitData.add(sendCountryCode);	//rgtn
																					limitData.add(recvCountryCode);
																					limitData.add(""+payAmount);
																					limitData.add("NONOPS");
																					
																					updateResult = updateTxnDisbLimitMaster(limitData);
																				}
																				catch(Throwable t)
																				{	
																					Logger.log("Error while calling updateTxnDisbLimitMaster limitData : " + limitData, "DisbProcessing.java","DisbProcessing", t, Logger.CRITICAL, groupId);
																				}
																			}
																		}
																		else
																		{
																			disbResult = "NONOPSHOLD~HOLD";
																			
																			Logger.log("payamount is  greater than weekend limit"+payAmount, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																		}
																	}
																	else
																	{
																		disbResult = "NONOPSHOLD~HOLD";
																		Logger.log("limit not defined for non ops hours", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	}
																}
																else
																{	
																	Logger.log("NONOPSHrsData not found:"+NONOPSHrsData.size()+":for rgtn :"+rgtn, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
																	
																	disbResult = "NONOPSHOLD~HOLD";
																}
															}
														}	
													}	
												}
												else
												{
													disbResult = "HOLDTIME~HOLD";
												}	
											}
											else if("RTGS".equals(mandateType))
											{
												disbResult = callRTGSIntegrationDisb(temp);
											}
											else
											{
												Logger.log("Invalid mandateType :"+mandateType+": for rgtn :"+rgtn+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
											}
										}
										else
										{
											disbResult = "FAIL~FAIL";
											Logger.log("Amount Collection Failed for rgtn :"+rgtn+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
										}	
										
										Logger.log("Ended disbursement for rgtn :"+rgtn+": with mandateType :"+mandateType+": disbResult :"+disbResult+": cdciDisbStatus:" + cdciDisbStatus, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
										
										disbStatus = disbResult.split("~")[0];
										disbErrCode = disbResult.split("~")[1];
										
										if("SUCCESS".equals(disbStatus))
										{
											if("NEFT".equals(mandateType))
												toStatusCode = "216";//NEFT DEEMED SUCCESS
											else
											{
												toStatusCode = "203";				
												
												if("ICA".equals(groupId) && "ACH".equals(sendModeCode) && "FERINST".equals(programCode))
												{
													if("".equals(amtArrivedDate))
														toStatusCode = "215";
												}
											}
											
											disbStatus = "S";	
										} 
										else if("HOLD".equals(disbStatus))
										{
											toStatusCode = "205"; //need to check
											disbStatus = "H";
											Logger.logEvent(groupId,userId,"",rgtn,"205","Processing","Original transaction has been Timeout ? NRI to perform Query transaction to check final status");
										}
										else if("RETRY".equals(disbStatus))
										{
											toStatusCode = "205"; //need to check
											disbStatus = "H";
											Logger.logEvent(groupId,userId,"",rgtn,"205","Processing","Transaction on retry");
										}
										else if("FAIL".equals(disbStatus))
										{
											if(resaon204Remark.equals("Amount collection failed"))
											{
												toStatusCode = "202"; //need to check
												disbStatus = "E";
												Logger.logEvent(groupId,userId,"",rgtn,"202","Processing",resaon204Remark);												
											}
											else
											{
												toStatusCode = "204"; //need to check
												disbStatus = "F";
												
												if("".equals(resaon204Remark))
													resaon204Remark ="Disbursement Fail";
												
												Logger.logEvent(groupId,userId,"",rgtn,"204","Processing",resaon204Remark);
											}
										}
										else if("ERROR".equals(disbStatus))
										{
											toStatusCode = "205"; //need to check
											disbStatus = "E";
											Logger.logEvent(groupId,userId,"",rgtn,"205","Processing","Error in connectivity");
											
											//this block for connectivity error or java error
											//might need to bifurgate as per error msg
											//call enquiry if there
											//or manually check status and take decision
										}
										else if("NONOPSHOLD".equals(disbStatus))
										{
											toStatusCode = "213";
											resaon204Remark = "NEFT Transaction hold due to Non OPS hours";
											disbStatus = "NI";//not initiated
											Logger.logEvent(groupId,userId,"",rgtn,"213","Processing","NEFT Transaction hold due to Non OPS hours");
										}
										else if("HOLDTIME".equals(disbStatus))
										{
											toStatusCode = "212";
											resaon204Remark = "NEFT Transaction hold due to holding hours";
											disbStatus = "NI";//not initiated
											Logger.logEvent(groupId,userId,"",rgtn,"212","Processing","NEFT Transaction hold due to holding hours");
										}
										else if("WTRFREEZE".equals(disbStatus))
										{
											toStatusCode = "214"; //need to check
											disbStatus = "F";
												
											Logger.logEvent(groupId,userId,"",rgtn,"214","Processing",resaon204Remark);
										}
										else 
										{
											toStatusCode = "205";
											disbStatus = "E";
											Logger.logEvent(groupId,userId,"",rgtn,"205","Processing","Unknown Error");
											//no clarity hence pushed to hold queue
											//manual action required
										}
										
										try
										{
											ArrayList disbStatusData = new ArrayList();
											disbStatusData.add(groupId);
											disbStatusData.add(rgtn);
											disbStatusData.add(toStatusCode);
											disbStatusData.add(updatedBy);
											disbStatusData.add(updatedUlid);
											disbStatusData.add(disbStatus);
											disbStatusData.add(cdciDisbStatus);
											disbStatusData.add(mandateType);
											disbStatusData.add(responeCodeDesc);
											
											updDisbStatusResult = updateTransactionStatus(disbStatusData);
											
											if(updDisbStatusResult != -1)
											{
												//Send Transaction Booked Mail and SMS
												EventHandler eh = new EventHandler();
												eh.setGroupId(groupId); //Group Id
												eh.setUserId(userId);
												eh.setRgtn(rgtn);
	
												eh.setEventName("MAIL_TXN_STATUS_"+toStatusCode);
												eh.raiseEvent();
	
												eh.setEventName("SMS_TXN_STATUS_"+toStatusCode);
												eh.raiseEvent();
											}
										}
										catch(Throwable t)
										{
											Logger.log("Error while updating disbursement status for rgtn :"+rgtn+": mandateType :"+mandateType+": toStatusCode :"+toStatusCode+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
										}

										//Check if insufficient fund
										//getBalanceMandatewise(mandateAccNoList);
										if("INSUFFICIENT".equalsIgnoreCase(disbErrCode)) {
											if((i+1) < txnData.size())
											{
												//call balance check api to reset manadate balance
												getBalanceMandatewise(groupId, mandateVostroAccNoList, mandateType, key);
											}
										}
									}
									else
									{
										Logger.log("Insert/Update failed for rgtn :"+rgtn+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
									}
									Logger.log("Final disbursement status for rgtn :"+rgtn+": with mandateType :"+mandateType+": status :"+disbStatus+": updDisbStatusResult :"+updDisbStatusResult+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
									
								}
							}
						}
						
					}
					else
					{
						Logger.log("No data found for disbursement process for fileData :"+fileData+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while disbursement process for fileData :"+fileData+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
				}
			}
		}
		else
		{
			Logger.log("Check Disb Daemon Status ....................:: " + daemonStatus+" Payment Daemon Active ....................:: " + daemonIsActive, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
		}
	}
	
	public void getGroupCountryWiseMandte(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		grpCntMandateAccNoMap			= new HashMap<String, String>();
		grpCntMandateVostroAccMap		= new HashMap<String, String>();
		String vostroAcc				= "";
		
		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		countryCode,	    ");
		query.append("		mandateCode,		");
		query.append("		accountNo			");
		query.append(" FROM						");
		query.append("		GroupCountryMandate ");
		query.append(" WHERE 					");
		query.append("	   groupId = ?	    	");
		query.append(" AND isActive = 'Y'	    ");

		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryWiseMandte", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		if(null != result && result.size() >0)
		{
			for(int i=0; i<result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
				String grpId 	= temp[0];
				String cntCode 	= temp[1];
				String mandate	= temp[2];
				String accNo	= temp[3];
				
				if("IFT".equals(mandate))
				{
					vostroAcc = accNo;
					mandateAccNoBalanceMap.put(accNo, new BigDecimal("0.0"));
					mandateVostroAccNoList.add(vostroAcc);
					break;
				}
			}

			for(int i=0; i<result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
				String grpId 	= temp[0];
				String cntCode 	= temp[1];
				String mandate	= temp[2];
				String accNo	= temp[3];
				
				String key = grpId +"~"+ cntCode +"~"+ mandate;
				grpCntMandateAccNoMap.put(key, accNo);

				grpCntMandateVostroAccMap.put(key, vostroAcc);

				mandateAccNoList.add(accNo);			//comment this to get unique account list
				//mandateAccNoBalanceMap.put(accNo, new BigDecimal("0.0"));	//
			}
		}
		
		Logger.log("Mandate Accno map :"+grpCntMandateAccNoMap+": grpCntMandateVostroAccMap : " + grpCntMandateVostroAccMap + ": mandateAccNoList :"+mandateAccNoList+": mandateVostroAccNoList :" +  mandateVostroAccNoList + ": mandateAccNoBalanceMap :"+mandateAccNoBalanceMap+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
	}

	public boolean getDistinctMandate(ArrayList txnData, String grpId)
	{
		boolean errFlag = false;
		try
		{
			if(null != txnData && txnData.size() >0)
			{
				//for(String[] strMandArr : txnData)
				for(int i=0; i<txnData.size(); i++)
				{
					String[] temp = (String[]) txnData.get(i);
					//String grpId 	= "IUK";
					String cntCode 	= temp[24];
					String mandate	= temp[54];
					
					String key = grpId +"~"+ cntCode +"~"+ mandate;
					
					if(grpCntMandateVostroAccMap.containsKey(key))
					{
						//mandateTypeSet.add(key);
						mandateVostroAccNoList.add(grpCntMandateVostroAccMap.get(key));
						mandateAccNoBalanceMap.put(grpCntMandateVostroAccMap.get(key), new BigDecimal("0.0"));
					}
				}
			}
		}
		catch(Throwable t)
		{
			errFlag= true;
			Logger.log("Error while getting getDistinctMandate for txnData :"+txnData+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
		}
		
		Logger.log("MandateType unique list :"+mandateVostroAccNoList+": mandateAccNoBalanceMap :"+mandateAccNoBalanceMap+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
		return errFlag;
	}
	
	public boolean getBalanceMandatewise(String groupId, HashSet<String> mandateVostroAccNoList, String mandateType, String mandateTypeKey)
	{
		boolean errFlag = false;
		
		if("".equals(mandateType))
		{
			try
			{
				for(String mandateAccNo : mandateVostroAccNoList)
				{
					BigDecimal accNoBal = getAccountNumberBalance(groupId, mandateType, mandateAccNo);
					mandateAccNoBalanceMap.put(mandateAccNo, accNoBal);
				}
			}
			catch(Throwable t)
			{
				errFlag= true;
				Logger.log("Error while getting getBalanceMandatewise for txnData :"+mandateVostroAccNoList+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
			}
		}
		else
		{
			try
			{
				String mandateAccNo = grpCntMandateVostroAccMap.get(mandateTypeKey);
				BigDecimal accNoBal = getAccountNumberBalance(groupId, mandateType, mandateAccNo);
				mandateAccNoBalanceMap.put(mandateAccNo, accNoBal);
			}
			catch(Throwable t)
			{
				errFlag= true;
				Logger.log("Error while getting balance for mandateTypeKey :"+mandateTypeKey+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
			}
		}
		
		Logger.log("MandateType wise balance list :"+mandateAccNoBalanceMap+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
		
		return errFlag;
	}
	
	public BigDecimal getAccountNumberBalance(String groupId, String mandateType, String mandateAccNo) 
	{
		//double accBal = 1000000;
		BigDecimal accBalBD = new BigDecimal("0");
		try
		{
			HashMap<String,String> balApiResMap = new HashMap<String,String>();
			ArrayList<String> mandateAccData = new ArrayList<String>();
			mandateAccData.add(groupId);
			mandateAccData.add("-7"); //userId 
			mandateAccData.add(mandateAccNo);//custId
			mandateAccData.add("INR");//currencyDef --- need to add in table
			mandateAccData.add(mandateType);//accType
			
			balApiResMap = intgUtil.getAccBalanceCDCI(mandateAccData);
			
			Logger.log("Balance apiResponse for mandate :"+mandateType+": accNo :"+mandateAccNo+": balApiRespMap :"+balApiResMap+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
			
			if(null != balApiResMap && balApiResMap.size() > 0)
			{
				String apiStatus = balApiResMap.get("apiStatus");
				if("S".equals(apiStatus)) {
					String accBalApi = balApiResMap.get("accBal");
					//accBal = Double.parseDouble(accBalApi);
					accBalBD = parseBalAmt(accBalApi);
				}
			}

			Logger.log("Balance for mandate :"+mandateType+": accNo :"+mandateAccNo+": accBalBD :"+accBalBD+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error while getting balance for mandate :"+mandateType+": accNo :"+mandateAccNo+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
		}
		
		return accBalBD;
	}
	
	public BigDecimal parseBalAmt(String accBalApi)
	{
		BigDecimal accBal = new BigDecimal("0");
		BigDecimal dividend = new BigDecimal("100");
		
		try
		{
			if(null != accBalApi && !"".equals(accBalApi))
			{
				accBal = new BigDecimal(accBalApi);
				
				accBal = accBal.divide(dividend,2,0);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while parsing amount :"+accBalApi+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
		}
		return accBal;
	}
	
	
	//need to put domain
	public ArrayList getTranDisbursementDtl(String groupId, String rgtnList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");
		query.append("		c.description, 				");
		query.append("		c.userDescription,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//4
		query.append("		a.sendCountryCode,			");//5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.sendAmount,				");//7
		query.append("		a.sendModeCode,				");
		query.append("		d.programName,				");
		query.append("		a.recvNickName,				");//10
		query.append("		a.recvFirstName,			");
		query.append("		a.recvMiddleName,			");
		query.append("		a.recvLastName,				");
		query.append("		a.recvAddress,				");
		query.append("		a.recvMobileNo,				");//15
		query.append("		a.receiveModeCode,			");
		query.append("		e.receiveModeDesc,			");
		query.append("		a.recvAccNumber,			");
		query.append("		a.recvAccType,				");
		query.append("		a.recvBankName,				");//20
		query.append("		a.recvBankBranch,			");
		query.append("		b.subStatusCode,			");
		query.append("		a.recvAmount,				");//23
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");//25
		query.append("		a.programCode,				");//26
		query.append("		a.groupTransactionId,		");//27
		query.append("		a.recvEmailId,				");//28
		query.append("		a.recvBankState,			");//29
		query.append("		a.recvNearestLogisticCity,	");//30	
		query.append("		b.payAmount,				");//31
		query.append("		b.serviceTaxAmt,			");//32
		query.append("		b.eduCessTaxAmt,			");//33
		query.append("		b.highEduCessTaxAmt,		");//34
		query.append("		a.txnRefNo,					");//35
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm			
		}
		else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm
		}
		
		query.append("		a.groupTxnFee + a.custTxnFee fee,		");//38
		query.append("		a.groupTxnFee, 				");//39
		query.append("		a.custTxnFee,				");//40
		query.append("		a.conversionRate, 			");//41
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	//42
		query.append("		a.fircPurpose,				");//43
		
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode = 'CIP' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode = 'IBTR' THEN f.bankName	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankName		");
		query.append("			ELSE ''											");
		query.append("		END bankName,										");//44
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//45
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bankBranch		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bankBranch	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankBranch	");
		query.append("			ELSE ''											");
		query.append("		END bankBranch,										");//46
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.traceNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.traceNo		");
		query.append("			ELSE ''											");
		query.append("		END traceNo,										");//47
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.swiftCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.swiftCode		");
		query.append("			ELSE ''											");
		query.append("		END swiftCode,										");//48
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bsbCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bsbCode		");
		query.append("			ELSE ''											");
		query.append("		END bsbCode,										");//49
		query.append("		i.achAccId,					");//50
		query.append("		a.personalMsg,				");//51
		query.append("		a.expDeliveryDate,			");//52
		query.append("		a.sendUserId,				");//53
		query.append("		b.mandateType,				");//54
		query.append("		a.purposeDesc,				");//55
		query.append("		a.interimSendAmount,		");//56
		query.append("		a.interimConversionRate,	");//57
		query.append("		j.loyaltyPts	,			");//58
		query.append("		a.sendRoleId,				");//59
		query.append("		a.agencyId,					");//60
		query.append("		a.branchId,					");//61
		query.append("		a.agentId,					");//62
		query.append("		a.interimCountryCode,		");//63
		query.append("		a.interimCurrencyCode,		");//64
		query.append("		a.conversionRate,			");//65
		query.append("		a.payModeType1	,			");//66
		query.append("		a.txnAmtPayable	,			");//67
		query.append("		a.recvState	,				");//68
		query.append("		a.recvCity	,				");//69
		query.append("		a.recvPinCode,				");//70
		query.append("		a.CONVERSIONRATEAPPLIED,	");//71
		query.append("		a.feeType,					");//72
		query.append("		a.recvMicr,					");//73
		query.append("		a.sendGroupId,				");//74
		query.append("		k.attemptCnt,				");//75
		query.append("		b.amtArrivedDate,			");//76
		query.append("		a.recvAccHolderName,		");//77
		query.append("		a.convSendAmount,			");//78
		query.append("		a.totalFee,					");//79
		query.append("		gp.purposeCode	,			");//80
		query.append("		a.NETRATEAPPLIED, 			");//81
		query.append("		a.spreadflatPercFlag ,		");//82
		query.append("		a.outwardTransactionFlag ,	");//83
		query.append("		a.totalspread,			 	");//84
		query.append("		b.conversionRateApplied		");//85
		query.append(" FROM								");
		query.append("		Transactions a				");
		query.append("			LEFT JOIN TxnCipDtls f ON a.rgtn = f.rgtn			");
		//query.append("			LEFT JOIN TxnIbtrDtls g ON a.rgtn = g.rgtn			");
		//query.append("			LEFT JOIN TxnWireDtls h ON a.rgtn = h.rgtn			");
		query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn			");
		query.append("			LEFT JOIN TxnDisbursmentStatus k ON a.rgtn = k.rgtn	 AND a.sendGroupId = k.groupId	");
		query.append("			LEFT JOIN GroupPurpose gp ON a.fircPurpose = gp.purposeId 							");
		query.append("			LEFT JOIN TxnLoyaltyDtls j ON a.rgtn = j.rgtn,		");
		
		query.append("		TransactionStatusDetails b,	");
		query.append("		Status c,					");
		query.append("		GrpCntCurSendModeProgram d,	");
		query.append("		ReceiveMode e				");
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND	b.statusCode = c.statusCode	");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.sendGroupId = ?			");
		//query.append(" AND  a.rgtn IN ("+rgtnList+")	");	
		
		params.add(groupId);
		paramTypes.add(0);

		String [] rgtnListArr = rgtnList.split(",");
		
		if(rgtnListArr.length > 0)
		{
			query.append(" AND ( a.rgtn IN	( ");

			for(int count = 0 ; count < rgtnListArr.length ; count++)
			{
				if(count == (rgtnListArr.length-1))	
					query.append("? )	");
				else if((count+1) % 999 == 0)
					query.append("? ) OR	a.rgtn	IN ( ");
				else
					query.append("?, ");
		
				params.add(rgtnListArr[count]);
				paramTypes.add(0);
			}
			
			query.append("  	)								");
		}

		query.append(" ORDER BY  a.bookingDate ASC	");		
		
		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTranDisbursementDtl", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		RGUtil.decryptRowData(result, 18,11,13,14,77);

		return result;
	}
	
	public synchronized boolean checkBalance(String mandateTypeKey, String recvAmt, String deductFlag)
	{
		boolean availBalFlag = false;
		
		try
		{
			Logger.log("checkBalance mandateTypeKey :"+mandateTypeKey+": recvAmt :"+recvAmt+": grpCntMandateVostroAccMap :"+grpCntMandateVostroAccMap+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
			String mandateAccNo = grpCntMandateVostroAccMap.get(mandateTypeKey);
			
			//double recvAmount = Double.parseDouble(recvAmt);
			BigDecimal recvAmount = new BigDecimal("" + recvAmt);
			BigDecimal curBal = mandateAccNoBalanceMap.get(mandateAccNo);
			
			Logger.log("checkBalance mandateTypeKey :"+mandateTypeKey+": mandateAccNo :"+mandateAccNo.replaceAll("\\w(?=\\w{4})","*")+": recvAmount :"+recvAmount+": curBal :"+curBal+
					": mandateAccNoBalanceMap :"+mandateAccNoBalanceMap+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
			
			//if(curBal >= recvAmount)
			if(curBal.compareTo(recvAmount) >= 0)
			{
				if(deductFlag.equals("D"))
					mandateAccNoBalanceMap.put(mandateAccNo, (curBal.subtract(recvAmount)));

				availBalFlag = true;
			}
			
			Logger.log("checkBalance mandateTypeKey :"+mandateTypeKey+": mandateAccNo :"+mandateAccNo.replaceAll("\\w(?=\\w{4})","*")+": recvAmount :"+recvAmount+": curBal :"+curBal+
					": mandateAccNoBalanceMap :"+mandateAccNoBalanceMap+": availBalFlag :"+availBalFlag+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error while checkBalance for mandateType :"+mandateTypeKey+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
		}
		
		return availBalFlag;
	}

	public int addTxnDisbursementData(ArrayList disbStatData)
	{
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer insQry		                    = new StringBuffer();	
		int inserResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)disbStatData.get(0));
		
		try
		{
			int result = checkTxnDisbDataExists((String)disbStatData.get(1),(String)disbStatData.get(0));
			if(result == -8)
			{
				insQry.append(" INSERT INTO TxnDisbursmentStatus (	");
				insQry.append(" 	groupId,						");
				insQry.append(" 	rgtn,							");
				insQry.append(" 	mandateType,					");
				insQry.append(" 	disbStatus,						");
				insQry.append(" 	txnRefno,						");
				//insQry.append(" 	remark,							");
				insQry.append(" 	sysRemark,						");
				insQry.append(" 	createdBy,						");
				insQry.append(" 	createdUlId,					");
				insQry.append(" 	createdDate, 					");
				
				insQry.append(" 	updatedBy,						");
				insQry.append(" 	updatedUlid,					");
				insQry.append(" 	updatedDate 					");
				
				insQry.append(" 	) VALUES  (                     ");
				insQry.append(" 		?,							");//groupId
				insQry.append(" 		?,							");//rgtn
				insQry.append(" 		?,							");//mandateType
				insQry.append(" 		?,							");//disbStatus
				insQry.append(" 		?,							");//txnRefno
				//insQry.append(" 		?,							");//remark
				insQry.append(" 		?,							");//sysRemark
				insQry.append(" 		?,							");//createdBy
				insQry.append(" 		?,							");//createdUlId
				insQry.append("	"+currentdatetime+",		");//createdDate				
				insQry.append(" 		?,							");//updatedBy
				insQry.append(" 		?,							");//updatedUlid
				insQry.append("	"+currentdatetime+"		");//updatedDate
				insQry.append(" 		)						    ");
			
				params.add((String)disbStatData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)disbStatData.get(1));//rgtn
				paramTypes.add(0);
				params.add((String)disbStatData.get(6));//mandateType
				paramTypes.add(0);
				params.add((String)disbStatData.get(5));//disbStatus
				paramTypes.add(0);
				params.add((String)disbStatData.get(7));//txnRefno
				paramTypes.add(0);
				/*params.add((String)disbStatData.get(9));//remark
				paramTypes.add(0);*/
				params.add("Started processing attempt 1");//sysRemark
				paramTypes.add(0);
				params.add((String)disbStatData.get(3));//createdBy
				paramTypes.add(0);
				params.add((String)disbStatData.get(4));//createdUlId
				paramTypes.add(0);
				params.add((String)disbStatData.get(3));//updatedBy
				paramTypes.add(0);
				params.add((String)disbStatData.get(4));//updatedUlid
				paramTypes.add(0);
				
				inserResult = repository.executeQuery(insQry, params, paramTypes, (String)disbStatData.get(0));
				Logger.log("Insert query   params:"+params+"\n inserResult : "+inserResult, "DisbProcessing.jsp", "DisbProcessing", null, Logger.INFO, (String)disbStatData.get(0));
			}
			else if(result == -5 || result == -3) // -7 and -9 excluded and added in new block
			{
				insQry.append(" UPDATE TxnDisbursmentStatus SET		");
				insQry.append(" 	disbStatus = ?,                 ");
				insQry.append(" 	mandateType = ?,				");
				insQry.append(" 	attemptCnt = attemptCnt+1,      ");
				insQry.append(" 	sysRemark = 'Reattempt Started',");
				insQry.append("		updatedBy = ?,                 	");
				insQry.append("		updatedUlId = ?,                ");
				insQry.append(" 	updateddate = "+currentdatetime+"  ");
				insQry.append(" WHERE						     	");
				insQry.append(" 	groupId = ?				       	");
				insQry.append(" AND	rgtn = ?				       	");
				
				if(result == -9) 
				{
					insQry.append(" AND disbStatus = 'P' 		        ");
					//insQry.append(" AND updatedDate < DateADD(mi, -30, CURRENT_TIMESTAMP)     ");
					insQry.append(" AND updatedDate < DateADD(mi, -(select ISNULL((select txnRetryInterval from GroupServices where groupId = ?),120)), CURRENT_TIMESTAMP)     ");
				}
				else if(result == -7) 
				{
					insQry.append(" AND disbStatus = 'E' 		        ");
				}
				else if(result == -5)
				{
					insQry.append(" AND disbStatus = 'R' 		        ");
				}
				else if(result == -3)
				{
					insQry.append(" AND disbStatus = 'NI' 		        ");
				}
				else if(result == -10) 
				{
					insQry.append(" AND disbStatus = 'P' 		        ");
				}
				
				//params.add((String)disbStatData.get(0));//groupId
				//paramTypes.add(0);
				
				if(result == -10) 
				{
					params.add("H");//disbStatus
					paramTypes.add(0);
				}
				else
				{
					params.add((String)disbStatData.get(5));//disbStatus
					paramTypes.add(0);
				}
					
				params.add((String)disbStatData.get(6));//mandateType
				paramTypes.add(0);
				params.add((String)disbStatData.get(3));//updatedBy
				paramTypes.add(0);
				params.add((String)disbStatData.get(4));//updatedUlId
				paramTypes.add(0);
				params.add((String)disbStatData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)disbStatData.get(1));//rgtn
				paramTypes.add(0);
				
				if(result == -9) 
				{
					params.add((String)disbStatData.get(0));//groupId
					paramTypes.add(0);
				}
						
				inserResult = repository.executeQuery(insQry, params, paramTypes, (String)disbStatData.get(0));
				Logger.log("Update query params:"+params+"\n inserResult : "+inserResult, "DisbProcessing.jsp", "DisbProcessing", null, Logger.INFO, (String)disbStatData.get(0));
			}
			else if(result == -7 || result == -9)
			{
				inserResult = -10;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTxnDisbursementData", "DisbProcessing.jsp", "DisbProcessing", t, Logger.CRITICAL);
			inserResult = -1;
		}
		finally
		{
			insQry 	   = null;
			params     = null;
			paramTypes = null;
		}		
		return inserResult;
	}
	
	public int checkTxnDisbDataExists(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = -1;
	
		//add time check query
		StringBuffer selectRecordQry = new StringBuffer();
	
		selectRecordQry.append(" SELECT						");
		selectRecordQry.append("	a.rgtn,					");//0
		selectRecordQry.append("	a.txnRefNo,	        	");//1
		selectRecordQry.append("	a.disbStatus,			");//2
		selectRecordQry.append("	a.createdDate,			");//3
		selectRecordQry.append("	a.updatedDate,			");//4
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			selectRecordQry.append("	CASE WHEN a.updatedDate < (CURRENT_TIMESTAMP - interval '30' minute )	");
		}
		else
		{
			selectRecordQry.append("	CASE WHEN a.updatedDate < DateADD(mi, -30, CURRENT_TIMESTAMP)			");
		}
		
		selectRecordQry.append("		THEN 'Y' ELSE 'N' END upDate30,											");//5
		selectRecordQry.append("	a.attemptCnt,			");//6
		selectRecordQry.append("	a.mandateType			");//7
		
		selectRecordQry.append(" FROM						");
		selectRecordQry.append("	TxnDisbursmentStatus a	");
		selectRecordQry.append(" WHERE 	a.rgtn = ?		    ");
		selectRecordQry.append(" AND 	a.groupId = ?		");
		
		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
	
		ArrayList recordData  = new ArrayList();
		try
		{
			Logger.log("checkTxnDisbDataExists selectRecordQry :"+selectRecordQry+": params:"+params+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			if(recordData != null && recordData.size() > 0)
			{	
				//result = -9;
				String temp[] = (String[]) recordData.get(0);
				String txnRefNo = temp[1] == null ? "" : temp[1];
				String attemptCnt = temp[6] == null ? "" : temp[6];
				String disbStatus = temp[2] == null ? "" : temp[2];
				String mandateType = temp[7] == null ? "" : temp[7];
				String updDateChkWaitFlag = temp[5] == null ? "" : temp[5];
				
				Logger.log("Disb Status rgtn:"+temp[0]+": txnRefNo:"+temp[1]+": status :"+disbStatus+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
				
				if("S".equals(disbStatus)) {//successful
					result = -1;
				} else if("H".equals(disbStatus)) {//hold
					//hold will be process in exception queue
					//check status if inquiry available
					result = -1;
				} else if("E".equals(disbStatus)) {//system error
					//System or Any other reason hence manual intervention needed
					//check status if inquiry available
					result = -7;
				} else if("F".equals(disbStatus)) {
					//check status if inquiry available
					//write logic
					//might need to change refno as per individual apis
					result = -1;
				} else if("P".equals(disbStatus)) {
					if("Y".equals(updDateChkWaitFlag)) {
						//check inquiry api
						result = -9;
					} else {
						result = -1;
					}
				} else if("R".equals(disbStatus)) {//retry attempt done by ops/manuallly after checking with respective team 
					result = -5;
				} else if("NI".equals(disbStatus)) {//disb not initiated 
					result = -3;
				}
				
				if(result == -7 || result == -9)
				{
					/*//write code for inquiry
					String inqResult = checkInquiry(groupId, rgtn, txnRefNo, mandateType, attemptCnt);
					if("SUCCESS".equals(inqResult)) {
						result = -10;
					}
					else if("".equals(inqResult)) {
						result = -1;
					}
					else if("NA".equals(inqResult)) {
						result = result;
					}*/
				}
			}
			else
			{
				result = -8;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkTxnDisbDataExists", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	
	
		return result;
	}
	
	public String checkInquiry(String groupId, String rgtn, String txnRefno, String mandateType, String attemptCnt)
	{
		ArrayList<String> inquiryData = new ArrayList<>();
		inquiryData.add(groupId);
		inquiryData.add(rgtn);
		inquiryData.add(txnRefno);
		inquiryData.add(mandateType);
		inquiryData.add(attemptCnt);
		inquiryData.add("0"); //TODO userId required
		 
		String inqStaus = "FAIL";
		//call inquiry as per api
		switch (mandateType) {
		case "IFT": // internal fund transfer, ICICI call it CDCI
			inqStaus = intgUtil.cdciFundTransferStatusInquiry(inquiryData);
			break;
		case "IMPS":
			inqStaus = intgUtil.impsFundTransferStatusInquiry2(inquiryData);
			break;
		case "NEFT":
			 // TODO implement it later
			inqStaus = "NA";
			break;
		case "RTGS":
			// TODO implement it later
			inqStaus = "NA";
			break;
		default:
			// use it if we have any one of these in default 
			inqStaus = "FAIL";
			break;
		}
		return inqStaus;
	}
	
	int tmpCnt = 1;
	public String callCDCIIntegrationDisb(String groupId, String[] temp, String vostroAccNo, String recvAccNo, String callFlag)
	{
		String result = "", apiResult = "", apiErrCode = "", addnDataPvt127 = "";
		try
		{
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			
			String todayDate = sdf.format(new Date());
			
			HashMap<String,String> apiRespMap = new HashMap<String,String>();
			ArrayList<String> accTransferData = new ArrayList<String>();
			accTransferData.add(groupId);
			accTransferData.add(temp[53] == null ? "" : temp[53]);
			accTransferData.add(temp[0] == null ? "" : temp[0]);
			accTransferData.add(temp[31] == null ? "" : temp[31]);//txnAmt
			accTransferData.add(temp[23] == null ? "" : temp[23]);//authNum
			accTransferData.add(temp[25] == null ? "" : temp[25]);//currency
			accTransferData.add(vostroAccNo);//sendAccNo
			accTransferData.add(recvAccNo);//recvAccNo
			
			//M2I/CADW17823597/$00000099.00@57.45,Fee$600.00
			//accTransferData.add("INFT/" + todayDate + "000001/Exp/Self");//addnDataPvt125 remar5ks need to decide
			DecimalFormat df = new DecimalFormat("0.00");
			DecimalFormat dfExRate = new DecimalFormat("#.00###");
			
			String formatedfeeAmt = df.format(Double.parseDouble(temp[79]));
			String formatedSendAmt = df.format(Double.parseDouble(temp[41]));
			
			String txnconversionRate = "0.0",conversionRate= df.format(Double.parseDouble(temp[41])) ,totalSpread = df.format(Double.parseDouble(temp[84])); 
			
			if(temp[83].equals("Y"))
			{						
				if(temp[82].equalsIgnoreCase("F"))
				{
					txnconversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) + Double.parseDouble("" +totalSpread));
				}
				else 
				{			
					txnconversionRate = String.valueOf(Double.parseDouble(""+conversionRate) + (Double.parseDouble(""+conversionRate) * Double.parseDouble(""+totalSpread)));
				}
			}
			else
			{
				if(temp[82].equalsIgnoreCase("F"))
				{
					txnconversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) - Double.parseDouble("" +totalSpread));
				}
				else 
				{			
					txnconversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));
				}		
			}

			if(txnconversionRate.substring(txnconversionRate.indexOf('.')+1,txnconversionRate.length()).length() > 2)
			{
				txnconversionRate = txnconversionRate.substring(0,txnconversionRate.indexOf('.')+3);
			}
			
			GroupController grpCntrl 	= new GroupController();
			ArrayList groupServiceData = new ArrayList<>();
			try
			{
				groupServiceData = grpCntrl.getGroupServiceList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getGroupServiceList()  ", "API_Receiver.java","ReceiverEP", t, Logger.CRITICAL,groupId);
			}
			
			int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0,exRateRoundingOption=0, sendAmtDecimals = 0,roundingOption = 0,ferExpiryDays = 0;
			String liveRate = "N"; 
			
			if(groupServiceData != null && groupServiceData.size() > 0)
			{
				String[] temp1 = (String[])groupServiceData.get(0);
				
				exchnageRateDecimals = Integer.parseInt(temp1[26] == null ? "2" : temp1[26]);
				exRateRoundingOption= Integer.parseInt(temp1[38] == null ? "0" : temp1[38]);
			}	
			
			BigDecimal finalConversionRate = new BigDecimal("" + temp[85]).setScale(exchnageRateDecimals,exRateRoundingOption);
			
			txnconversionRate = temp[81] ==null ? "" : temp[81];

			if("NEFT".equals(temp[54]))
				accTransferData.add("M2I/" + temp[35] + "/" + temp[6] + temp[7] + "@" + finalConversionRate + ",Fee" + temp[6] + formatedfeeAmt+"#NEFT:"+ temp[35] +"/"+temp[73]+"/"+temp[11]+" "+temp[13]);//addnDataPvt125 remar5ks need to decide
			else
				accTransferData.add("M2I/" + temp[35] + "/" + temp[6] + temp[7] + "@" + finalConversionRate + ",Fee" + temp[6] + formatedfeeAmt);//addnDataPvt125 remar5ks need to decide
			
			accTransferData.add(temp[35] == null ? "" : temp[35]);//txnrefno
			
			Logger.log("Sending data to CDCI fundtransfer callCDCIIntegrationDisb :"+accTransferData+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
			apiRespMap = intgUtil.CDCIIntegrationDisb(accTransferData,callFlag);
			
			if(null != apiRespMap && apiRespMap.size() >0)
			{
				String apiStatus = apiRespMap.get("apiStatus");
				if("S".equals(apiStatus)) 
				{
					apiResult = "SUCCESS";
					apiErrCode = apiRespMap.get("actCode");
				}
				else if("H".equals(apiStatus))
				{
					apiResult = "HOLD";
					apiErrCode = apiRespMap.get("actCode");
				}
				else
				{
					apiResult = "FAIL";
					apiErrCode = apiRespMap.get("actCode");
					addnDataPvt127 = apiRespMap.get("AddnDataPvt127") == null ? "" : apiRespMap.get("AddnDataPvt127");
				}
			}
			else
			{
				apiResult = "HOLD";
				apiErrCode = "NA";
				addnDataPvt127 = "";
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in callCDCIIntegrationDisb", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		
		if(null == apiErrCode || "".equals(apiErrCode))
			apiErrCode = "NA";
		
		result = apiResult+"~"+apiErrCode+"~"+addnDataPvt127;
		
		Logger.log("final callCDCIIntegrationDisb result :"+result, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
		
		return result;
	}
	
	public String callCDCIIntegrationDisbNEFTR(String groupId, String[] temp, String vostroAccNo, String recvAccNo, String callFlag)
	{
		String result = "", apiResult = "", apiErrCode = "";
		try
		{
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			
			String todayDate = sdf.format(new Date());
			
			HashMap<String,String> apiRespMap = new HashMap<String,String>();
			ArrayList<String> accTransferData = new ArrayList<String>();
			accTransferData.add(groupId);
			accTransferData.add(temp[53] == null ? "" : temp[53]);
			accTransferData.add(temp[0] == null ? "" : temp[0]);
			accTransferData.add(temp[31] == null ? "" : temp[31]);//txnAmt
			accTransferData.add(temp[23] == null ? "" : temp[23]);//authNum
			accTransferData.add(temp[25] == null ? "" : temp[25]);//currency
			accTransferData.add(vostroAccNo);//sendAccNo
			accTransferData.add(recvAccNo);//recvAccNo
			
			//M2I/CADW17823597/$00000099.00@57.45,Fee$600.00
			//accTransferData.add("INFT/" + todayDate + "000001/Exp/Self");//addnDataPvt125 remar5ks need to decide
			DecimalFormat df = new DecimalFormat("0.00");
			DecimalFormat dfExRate = new DecimalFormat("#.00###");
			
			String formatedfeeAmt = df.format(Double.parseDouble(temp[79]));
			String formatedSendAmt = df.format(Double.parseDouble(temp[41]));
			
			String txnconversionRate = "0.0",conversionRate= df.format(Double.parseDouble(temp[41])) ,totalSpread = df.format(Double.parseDouble(temp[84])); 
			
			if(temp[83].equals("Y"))
			{						
				if(temp[82].equalsIgnoreCase("F"))
				{
					txnconversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) + Double.parseDouble("" +totalSpread));
				}
				else 
				{			
					txnconversionRate = String.valueOf(Double.parseDouble(""+conversionRate) + (Double.parseDouble(""+conversionRate) * Double.parseDouble(""+totalSpread)));
				}
			}
			else
			{
				if(temp[82].equalsIgnoreCase("F"))
				{
					txnconversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) - Double.parseDouble("" +totalSpread));
				}
				else 
				{			
					txnconversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));
				}		
			}

			if(txnconversionRate.substring(txnconversionRate.indexOf('.')+1,txnconversionRate.length()).length() > 2)
			{
				txnconversionRate = txnconversionRate.substring(0,txnconversionRate.indexOf('.')+3);
			}
			
			GroupController grpCntrl 	= new GroupController();
			ArrayList groupServiceData = new ArrayList<>();
			try
			{
				groupServiceData = grpCntrl.getGroupServiceList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getGroupServiceList()  ", "API_Receiver.java","ReceiverEP", t, Logger.CRITICAL,groupId);
			}
			
			int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0,exRateRoundingOption=0, sendAmtDecimals = 0,roundingOption = 0,ferExpiryDays = 0;
			String liveRate = "N"; 
			
			if(groupServiceData != null && groupServiceData.size() > 0)
			{
				String[] temp1 = (String[])groupServiceData.get(0);
				
				exchnageRateDecimals = Integer.parseInt(temp1[26] == null ? "2" : temp1[26]);
				exRateRoundingOption= Integer.parseInt(temp1[38] == null ? "0" : temp1[38]);
			}	
			
			String exRate  = temp[85] == null ? "0" : temp[85];
			BigDecimal finalConversionRate = new BigDecimal("" +exRate).setScale(exchnageRateDecimals,exRateRoundingOption);
			
			txnconversionRate = temp[81] ==null ? "" : temp[81];

			accTransferData.add("M2I/" + temp[35] + "/" + temp[6] + temp[7] + "@" + finalConversionRate + ",Fee" + temp[6] + formatedfeeAmt);//addnDataPvt125 remar5ks need to decide
			accTransferData.add(temp[35] == null ? "" : temp[35]);//txnrefno
			
			Logger.log("Sending data to CDCI fundtransfer CDCIIntegrationDisbNEFTR :"+accTransferData+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
			apiRespMap = intgUtil.CDCIIntegrationDisbNEFTR(accTransferData,callFlag);
			
			if(null != apiRespMap && apiRespMap.size() >0)
			{
				String apiStatus = apiRespMap.get("apiStatus");
				if("S".equals(apiStatus)) {
					apiResult = "SUCCESS";
					apiErrCode = "SUFFICIENT";
				} else {
					String apiErrMsg = apiRespMap.get("apiErrorCode");
					
					//might need to right logic to check insufficient
					
					apiResult = "FAIL";
					apiErrCode = "INSUFFICIENT";
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in callCDCIIntegrationDisb", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		
		result = apiResult+"~"+apiErrCode;
		
		Logger.log("final CDCIIntegrationDisbNEFTR result:"+result+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
		
		return result;
	}
		
	public String callCDCIIntegrationTransaction(String groupId, ArrayList temp, String sourceAccNo, String recvAccNo)
	{
		String result = "", apiResult = "", apiErrCode = "";
		try
		{
			HashMap<String,String> apiRespMap = new HashMap<String,String>();
			ArrayList<String> accTransferData = new ArrayList<String>();
			accTransferData.add(groupId);
			accTransferData.add((String)temp.get(0));
			accTransferData.add((String)temp.get(1));
			accTransferData.add((String)temp.get(2));//txnAmt
			accTransferData.add((String)temp.get(3));//authNum
			accTransferData.add((String)temp.get(4));//currency
			accTransferData.add(sourceAccNo);//sendAccNo
			accTransferData.add(recvAccNo);//recvAccNo
			//accTransferData.add("INFT/20191216000001/Exp/Self");//addnDataPvt125 remar5ks need to decide
			accTransferData.add((String)temp.get(5));//ref no
			accTransferData.add((String)temp.get(6));//feeamt
			accTransferData.add((String)temp.get(7));//convSendAmount
			accTransferData.add((String)temp.get(8));//sendModeCode
			accTransferData.add((String)temp.get(9));//programCode
			accTransferData.add((String)temp.get(10));//purposeCode
			
			Logger.log("Sending data to CDCI_INT fundtransfer :"+accTransferData+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
			apiRespMap = intgUtil.CDCIInternationalTransaction(accTransferData, "Forward");
			
			if(null != apiRespMap && apiRespMap.size() >0)
			{
				String apiStatus = apiRespMap.get("apiStatus");
				if("S".equals(apiStatus)) {
					apiResult = "SUCCESS";
					apiErrCode = "SUFFICIENT";
				} else {
					String apiErrMsg = apiRespMap.get("apiErrorCode");
					
					//might need to right logic to check insufficient
					
					apiResult = "FAIL";
					apiErrCode = "INSUFFICIENT";
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in callCDCIIntegrationTransaction CDCI_INT", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		
		result = apiResult+"~"+apiErrCode;
		
		return result;
	}
	
	public String callImpsIntegration(String temp[], String groupId, String poolAccNo)
	{
		String result = "", apiResult = "", apiErrCode = "",actCode="", apiDesc="";
		
		try
		{
			HashMap<String,String> apiRespMap = new HashMap<String,String>();
			apiRespMap = intgUtil.IMPSIntegrationDisb2(temp, poolAccNo);
			
			if(null != apiRespMap && apiRespMap.size() >0)
			{
				String apiStatus = apiRespMap.get("apiStatus");
				String intgCallFlag = apiRespMap.get("intgCallFlag");
				actCode = apiRespMap.get("actCode");
				apiDesc = apiRespMap.get("Response");
				
				if("S".equals(apiStatus)) {
					apiResult = "SUCCESS";
					apiErrCode = "SUFFICIENT";
				} else if("H".equals(apiStatus)) {
					apiResult = "HOLD";
					apiErrCode = "SUFFICIENT";
				}
				else if("R".equals(apiStatus)) {
					apiResult = "RETRY";
					apiErrCode = "SUFFICIENT";
				} 
				else{
					String apiErrMsg = apiRespMap.get("apiErrorCode");
					
					//might need to right logic to check insufficient
					
					apiResult = "FAIL";
					apiErrCode = "INSUFFICIENT";
				}
				
				if("Y".equals(intgCallFlag))
					mandateBlock = "IMPS";
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in callImpsIntegration", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
		}
		
		result = apiResult+"~"+apiErrCode+"~"+actCode+"~"+apiDesc;
		
		return result;
	}
	
	public String callNEFTIntegrationDisb(String[] temp, String groupId)
	{
		String result = "", apiResult = "", apiErrCode = "";		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			HashMap<String,String> apiRespMap = new HashMap<>();
			ArrayList<String> accTransferData = new ArrayList<>();
			
			String transRefNumber = temp[35] == null ? "" : temp[35]; //transRefNumber
			String strCurrentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
			String beneFullName = (temp[11] == null ? "" : temp[11]) +" "+(temp[13] == null ? "" : temp[13]); // first name and last name
			
			accTransferData.add(groupId);//0
			accTransferData.add(temp[53] == null ? "" : temp[53]); // TODO userId requir//1
			accTransferData.add(temp[0] == null ? "" : temp[0]); // rgtn//2
			accTransferData.add(temp[54] == null ? "" : temp[54]); //mandateType//3
			accTransferData.add(transRefNumber);//4
			accTransferData.add(strCurrentDate); // strCurrentDate//5
			accTransferData.add(transRefNumber); //  TransRefNo -calculated later //6
			accTransferData.add("1"); // numberOfTrans//7h
			accTransferData.add(temp[31] == null ? "" : temp[31]); // txnAmt / sumOfAmt//8
			accTransferData.add(temp[31] == null ? "" : temp[31]); // valueOfRemt//9
			accTransferData.add(""); // senderBranchIFSC//10
			accTransferData.add(""); // senderAccountType//11
			accTransferData.add(""); // senderAccountNumber//12
			accTransferData.add(""); // senderCustActName//13
			accTransferData.add(""); // senderMobileNumber//14
			accTransferData.add(beneFullName); // remitterName//15
			accTransferData.add(temp[73] == null ? "" : temp[73]); // beneIFSC / recvMicr//16
			accTransferData.add(temp[19] == null ? "" : temp[19]); // beneAccountType//17
			accTransferData.add(temp[18] == null ? "" : temp[18]); // beneAccountNumber//18
			accTransferData.add(temp[77] == null ? "" : temp[77]); // beneAccountName//19
			accTransferData.add(temp[14] == null ? "" : temp[14]); // beneAddress//20
			accTransferData.add("M2ITXN"); // remittanceInfo//21		
			accTransferData.add(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"))); // currentDateTime//22
			
			Logger.log("Sending data to NEFT Integration :" + accTransferData + ":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
			
			apiRespMap = intgUtil.NEFTIntegrationDisb(accTransferData);
			
			if(null != apiRespMap && apiRespMap.size() >0)
			{
				String apiStatus = apiRespMap.get("apiStatus");
				if("S".equals(apiStatus) || "P".equals(apiStatus)) {
					apiResult = "SUCCESS";
					apiErrCode = "SUFFICIENT";
				} else {
					String apiErrMsg = apiRespMap.get("apiErrorCode");
					//might need to write logic to check insufficient
					apiResult = "FAIL";
					apiErrCode = "INSUFFICIENT";
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in callCDCIIntegrationDisb", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		
		result = apiResult+"~"+apiErrCode;
		
		return result;
	}
	
	public String callRTGSIntegrationDisb(String[] temp)
	{
		String result = "", apiResult = "", apiErrCode = "";
		
		if(tmpCnt % 10 == 0) {
			apiResult = "FAIL";
			apiErrCode = "INSUFFICIENT";
		} else {
			apiResult = "SUCCESS";
			apiErrCode = "SUFFICIENT";
		}
		result = apiResult+"~"+apiErrCode;
		
		return result;
	}
	
	
	public int updateTransactionStatus(ArrayList txnInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnInfo.get(0));
		
		try
		{
			updQry		= new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn	IN	("+ ((String)txnInfo.get(1)) +")	");
			updQry.append(" AND	recordStatus  = 'U'				");

			quries.add(updQry.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
			updQry.append("		   statusCode = ?,			"); 
			updQry.append("		   mandateType = ?,			"); 
			updQry.append("		   ResponeCodeDesc = ?,		"); 
			updQry.append("		   updatedBy	= ? ,		");
			updQry.append("		   updatedUlId	= ? ,		");
			
			if("203".equals((String)txnInfo.get(2)))
				updQry.append("		   payDate		= " + currentdatetime + ",	"); 
			
			updQry.append("		   updatedDate	= " + currentdatetime + ",	"); 
			updQry.append("		   authorizedBy		= ? ,	");
			updQry.append("		   authorizedDate	= " + currentdatetime + "  ");
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	"); 


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));//statusCode
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));//mandateType
			paramTypes.add(0);
			params.add((String)txnInfo.get(8));//ResponseCodeDesc
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TxnDisbursmentStatus	SET	"); 
			updQry.append("		   disbLeg1Status = ?,			"); 
			updQry.append("		   disbStatus	= ?,			"); 
			if("S".equals((String)txnInfo.get(6)))
				updQry.append("		   vostroDebitDate	= " + currentdatetime + ",	"); 
			updQry.append("		   updatedBy	= ? ,			"); 
			updQry.append("		   updatedUlId	= ? ,			");
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE								");
			updQry.append(" 	rgtn IN	("+ (((String)txnInfo.get(1))) +")	");
			
			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(6));//cdciDisbStatus
			paramTypes.add(0);
			params.add((String)txnInfo.get(5));//disbStatus
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			
			Logger.log("updateTransactionStatus :"+quries+": paramsList :"+paramsList+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, (String)txnInfo.get(0));

			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionStatus", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, (String)txnInfo.get(0));
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, (String)txnInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	
	public int updateTransactionInsufficientBalance(ArrayList txnInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnInfo.get(0));
		try
		{
			updQry		= new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn	IN	("+ ((String)txnInfo.get(1)) +")	");
			updQry.append(" AND	recordStatus  = 'U'				");

			quries.add(updQry.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
			updQry.append("		   statusCode   = ?,		"); 
			updQry.append("		   updatedBy	= ? ,		");
			updQry.append("		   updatedUlId	= ? ,		");
			updQry.append("		   updatedDate	= " + currentdatetime + ",	");
			updQry.append("		   authorizedBy		= ? ,	");
			updQry.append("		   authorizedDate	= " + currentdatetime + "  ");
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	"); 


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));//statusCode
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//authorizedBy
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);		
			
			Logger.log("updateTransactionInsufficientBalance :"+quries+": paramsList :"+paramsList+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, (String)txnInfo.get(0));

			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionInsufficientBalance", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, (String)txnInfo.get(0));
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionInsufficientBalance", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, (String)txnInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public boolean chkBalGreaterThanMinAmt(ArrayList txnData, String mandateType, String mandateTypeKey, int startIndex)
	{
		boolean allowFlag = true;
		
		try
		{
			BigDecimal minTxnAmt = getMinTxnAmt(txnData, mandateType, startIndex);
			String mandateAccNo = grpCntMandateVostroAccMap.get(mandateTypeKey);
			BigDecimal curBal = mandateAccNoBalanceMap.get(mandateAccNo);
			
			//if(minTxnAmt > curBal) {
			if(minTxnAmt.compareTo(curBal) > 0) {
				allowFlag = false;
			}
		}
		catch(Throwable t)
		{
			allowFlag= false;
			Logger.log("Error while chkBalGreaterThanMinAmt for mandateType :"+mandateType+":", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
		}
		
		return allowFlag;
	}
	
	public BigDecimal getMinTxnAmt(ArrayList txnData, String mandateType, int startIndex)
	{
		BigDecimal minAmt = new BigDecimal(0);
		
		int j=0;
		for(int i=startIndex; i<txnData.size(); i++)
		{
			String[] temp = (String[]) txnData.get(i);
			BigDecimal recvAmt = new BigDecimal(temp[23]); //Double.parseDouble(temp[23]);
			String mandate = temp[54] == null ? "" : temp[54];
			
			if(mandateType.equals(mandate))
			{
				if(j == 0)
				{
					minAmt = recvAmt;
				}
				else 
				{
					{
						//if(minAmt > recvAmt) {
						if(minAmt.compareTo(recvAmt) > 0) {
							minAmt = recvAmt;
						}
					}
				}
				j++;
			}
		}
		
		return minAmt;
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
			Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public String getActiveMandates(String groupId)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer qry 				= new StringBuffer();
		String mandates					= "";

		try
		{
			if ("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
				qry.append(" SELECT STUFF((						");
				qry.append(" SELECT								");
				qry.append("	',' + mandateCode				");
				qry.append(" FROM								");
				qry.append("	GroupCountryMandate				");
				qry.append(" WHERE								");
				qry.append(" 	groupId = ?						");
				qry.append(" AND isActive = 'Y'		ORDER BY orderPriority ASC	");
				qry.append(" FOR XML PATH(''))					");
				qry.append(" ,1,1,'') AS mandateType			");
			} else  { // for oracle
				qry.append("select listagg(mandateCode, ',') within group (order by orderPriority) as mandateType from GroupCountryMandate WHERE groupId = ? AND isActive = 'Y'");
			}
			
			params.add(groupId);
			paramTypes.add(0);
			
			recordData = repository.getRepositoryItems(qry, params, paramTypes, groupId);

			if(recordData != null && recordData.size() > 0)
			{
				String [] mandateArray = (String[])recordData.get(0);
				mandates = mandateArray[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveMandates", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
			recordData = null;
		}
		
		return mandates;
	}
	
	public HashMap<String, String> getIFSCCodeList(String groupId, ArrayList ifscCodeMapTemp)
	{
		HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
		ArrayList result   					= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		if(ifscCodeMapTemp != null && ifscCodeMapTemp.size() > 0)
		{
			try
			{
				query.append("	SELECT					");		  
				query.append("		a.ifscCode,		    ");      
				query.append("		b.isSameBank,	    ");  
				query.append("		a.bankName,		    ");      
				query.append("		a.branchName,		");
				query.append("		b.isIMPSReady		");	  
				query.append("	FROM					");		  
				query.append("		BankBranch a,	    ");      
				query.append("		GroupBanks b	    ");  
				query.append("	WHERE					");	  
				query.append("		b.groupId = ?		");	      
				query.append("	AND	a.bankId = b.bankId	");
				
				if("IUS".equals(groupId))
					query.append("	AND	b.bankType <> 'C'	");
			
				params.add(groupId);
				paramTypes.add(0);

				query.append("AND (a.ifscCode IN	( ");
				for(int count = 0 ; count < ifscCodeMapTemp.size() ; count++)
				{
					if(count == (ifscCodeMapTemp.size()-1))
						query.append("? ))	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	a.ifscCode	IN ( ");
					else
						query.append("?, ");

					params.add(ifscCodeMapTemp.get(count));
					paramTypes.add(0);
				}
				
				Logger.log("query " + query + "\n params : " + params, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, groupId);
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("query " + query + "\n params : " + params + " : " +"Error in getIFSCCodeList", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				query 		= null;
				params      = null;
				paramTypes  = null;
			}
		}

		if(result != null && result.size() > 0)
		{
			for(int i=0; i < result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
				ifscCodeMap.put((temp[0] == null ? "" : temp[0]), (temp[1] == null ? "" : temp[1]) + "~" + (temp[4] == null ? "" : temp[4]) + "~" + (temp[2] == null ? "" : temp[2]) + "~" + (temp[3] == null ? "" : temp[3]));	
			}
		}

		return ifscCodeMap;
	}
	
	public ArrayList classifyPaymentType(String mandatesActive, String selectedMandate, Double transferAmountD, String isSameBankFlagA, String isIMPSBankFlagA, String splitIMPSFlag, String txnRefNumber,String recvAccType ,String splitTxnAmt ,String groupId) {
		
		// String mandatesActive = "NEFT,IMPS,RTGS";
		double IMPSLimit = 200000;
		try
		{
			 if ("ICA".equals(groupId))
			 {
				 GroupController grpCntrl 	= new GroupController();
				 ArrayList groupServiceList = grpCntrl.getGroupServiceList(groupId);
				 
				 if (null != groupServiceList && groupServiceList.size() > 0) 
				 {
					String[] temp = (String[])groupServiceList.get(0);
					
					IMPSLimit = Double.parseDouble(temp[45] == null ? "" : temp[45]);
				  }
			 }
		}
		catch(Throwable t) {
			Logger.log("erorr occured at getGroupServiceList() for splitTxnAmt : "+splitTxnAmt, "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL);
		}
		ArrayList txnArray = new ArrayList();
		String paymentType = "";

		if (isSameBankFlagA.equals("Y")) {
			// IFT used for internal bank transfer
			processTransactionMode("IFT", transferAmountD, txnRefNumber, txnArray);
		}
		else if ("N".equals(recvAccType))
		{
			processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
		}
		else {
			if (transferAmountD <= IMPSLimit) {
				switch (selectedMandate) {
				case "IMPS":
					if(isIMPSBankFlagA.equals("Y"))	processTransactionMode("IMPS", transferAmountD, txnRefNumber, txnArray);
					break;
				case "NEFT":
					//if(isValidNEFTTime.equals("Y")) 
					processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
					break;
				case "RTGS":
					//if(isValidRTGSTime.equals("Y")) 
					processTransactionMode("RTGS", transferAmountD, txnRefNumber, txnArray);
					break;
				}
			} else if (transferAmountD > IMPSLimit) {
				switch (selectedMandate) {
				case "IMPS":
					if (transferAmountD > IMPSLimit && isIMPSBankFlagA.equals("Y") && splitIMPSFlag.contains("Y")
							&& mandatesActive.contains("IMPS") && mandatesActive.contains("IMPS")) {
						// split logic
						double co = transferAmountD / IMPSLimit;
						for (int ii = 0; ii <= co; ii++) {
							if ((transferAmountD - IMPSLimit) > 0) {
								if (ii != 0) {
									txnRefNumber = createMessageID(txnRefNumber);
								}
								processTransactionMode("IMPS", IMPSLimit, txnRefNumber, txnArray);
								transferAmountD = transferAmountD - IMPSLimit;
							} else {
								if (ii != 0) {
									txnRefNumber = createMessageID(txnRefNumber);
								}
								processTransactionMode("IMPS", transferAmountD, txnRefNumber, txnArray);
							}
						}
					}
					break;
				case "NEFT":
					//if(isValidNEFTTime.equals("Y") && transferAmountD <= 1000000)
					processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
					break;
				case "RTGS":
					//if(isValidRTGSTime.equals("Y") && transferAmountD <= 1000000) 
					if(transferAmountD <= 1000000)
						processTransactionMode("RTGS", transferAmountD, txnRefNumber, txnArray);					
					break;
				}
			}
		}

		return txnArray;
	}

	private void processTransactionMode(String paymentType, Double transferAmountD, String txnRefNumber,
			ArrayList txnArray) {
		String splitAmt[] = new String[3];
		splitAmt[0] = String.valueOf(transferAmountD);
		splitAmt[1] = txnRefNumber;
		splitAmt[2] = paymentType;
		txnArray.add(splitAmt);
	}
	
	public String createMessageID(String rgtn)
	{
		String result = "";
		try
		{
			char lastChar = rgtn.charAt(rgtn.length()-1);
			Logger.log("lastChar : "+lastChar, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
			if(!Character.isDigit(lastChar))
			{
				//increment the ascii value of char and update it in RGTN value
				int asciiVal = (int)lastChar + 1;
				//Logger.log("ASCII value : "+asciiVal, "DisbProcessing.jsp", "DisbProcessing", null, Logger.INFO);
				char toAppend = (char)asciiVal;
				String val = rgtn.substring(0,rgtn.length()-1);
				//Logger.log("value after removing lastChar char : "+val, "DisbProcessing.jsp", "DisbProcessing", null, Logger.INFO);
				result = val+toAppend;
			}
			else
			{
				//add A to the start of the RGTN ....
				result = rgtn+"A";
			}
		}
		catch(Throwable t)
		{
			Logger.log("erorr occured at createMessageID() for rgtn : "+rgtn, "DisbProcessing.jsp", "DisbProcessing", t, Logger.CRITICAL);
		}
		return result;
	}
	
	public String checkTxnCollAccountingStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		String collectionLeg1Status	= "N";
		
		query		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		query.append(" SELECT 	collectionLeg1Status			");
		query.append(" FROM TxnAmtCollectionStatusDetails 		");
		query.append(" WHERE	rgtn	= ?						");		
		
		params.add((String)statusData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query,params, paramTypes,(String)statusData.get(0));

			if(result != null && result.size() > 0)
			{
				collectionLeg1Status	= ((String [])result.get(0))[0];
				
				if(null == collectionLeg1Status)
					collectionLeg1Status = "N";
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, (String)statusData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return collectionLeg1Status;
	}
	
	public int updateTxnCollStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		int result 						= -1;	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();

		query		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		query.append(" UPDATE	TxnAmtCollectionStatusDetails SET		");
		query.append("			collectionLeg1Status	= ?				");
		
		if(!"".equals((String)statusData.get(3)))
		{
			query.append("			, payModeType	= ?						");
		}
		
		query.append(" WHERE	rgtn	= ?								");
		
		if("SUCCESS".equals((String)statusData.get(2)))
			params.add("Y");
		else
			params.add("N");
		
		paramTypes.add(0);	
		
		if(!"".equals((String)statusData.get(3)))
		{
			params.add((String)statusData.get(3));
			paramTypes.add(0);
		}
		
		params.add((String)statusData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.executeQuery(query, params, paramTypes, (String)statusData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, (String)statusData.get(0));
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return result;
	}
	
	public boolean checkNEFT24Enabled(String groupId) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		boolean NEFT24Enabled 			= true;

		query.append(" SELECT							");  
		query.append("		TxnHoldCheck				"); 
		query.append(" FROM 							"); 
		query.append(" 		GroupServices				"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		");
			
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{			
			//Logger.log("getSenderLimitData checkLimitApplicableFlag query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkNEFTEnabled", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result != null && result.size() > 0)
		{
			String temp = ((String [])result.get(0))[0];
			
			if("N".equals(temp))
				NEFT24Enabled = false;
		}
		
		return NEFT24Enabled;
	}
	
	public ArrayList checkTxnHoldTime(String groupId,String sendCountry,String recvCountry) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT							");  
		query.append("		startTime	,				"); 
		query.append("		endTime						"); 
		query.append(" FROM 							"); 
		query.append(" 		TxnHoldTimeMaster			"); 
		query.append(" WHERE 							");
		query.append("		CAST(GETDATE() as time)  >= CAST(startTime as time)  ");
		query.append(" AND sendcountrycode = ? 			");
		query.append(" AND recvcountrycode = ? 			");
		query.append(" AND isActive 	   = 'Y' 		");
		query.append(" AND groupId 		   = ? 			");
		query.append(" UNION ALL 						");
		query.append(" SELECT							");  
		query.append("		startTime	,				"); 
		query.append("		endTime						"); 
		query.append(" FROM 							"); 
		query.append(" 		TxnHoldTimeMaster			"); 
		query.append(" WHERE 							"); 
		query.append("		CAST(GETDATE() as time) <=CAST(endTime as time)");
		query.append(" AND sendcountrycode = ? 			");
		query.append(" AND recvcountrycode = ? 			");
		query.append(" AND isActive 	   = 'Y' 		");
		query.append(" AND groupId 		   = ? 			");
		
		params.add(sendCountry);
		paramTypes.add(0);
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountry);
		paramTypes.add(0);
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{			
			//Logger.log("getSenderLimitData checkLimitApplicableFlag query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkTxnHoldTime", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		
		return result;
	}
	
	public ArrayList getOperationHrs(String groupId,String sendCountry,String recvCountry) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 		 		= new ArrayList();
		
		query.append(" SELECT							");  
		query.append("		OPSStartHrs	,				"); 
		query.append("		OPSEndHrs					"); 
		query.append(" FROM 							"); 
		query.append(" 		TxnDisbOPSHoursMaster		"); 
		query.append(" WHERE 							"); 
		query.append("		CAST(GETDATE() as time)	BETWEEN	OPSStartHrs AND OPSEndHrs");
		query.append(" AND sendcountrycode = ? 			");
		query.append(" AND recvcountrycode = ? 			");
		query.append(" AND isActive 	   = 'Y' 		");
		query.append(" AND groupId 		   = ? 			");
			
		params.add(sendCountry);
		paramTypes.add(0);
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{	
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getOperationHrs", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		
		return result;
	}
	
	public ArrayList getNonOperationHrs(String groupId,String sendCountry,String recvCountry) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 		 		= new ArrayList();
		
		query.append(" SELECT							");  
		query.append("		NonOPSStartHrs	,			"); 
		query.append("		NonOPSEndHrs				"); 
		query.append(" FROM 							"); 
		query.append(" 		TxnDisbOPSHoursMaster		"); 
		query.append(" WHERE 							"); 
		query.append("		CAST(GETDATE() as time)	BETWEEN	NonOPSStartHrs AND NonOPSEndHrs");
		query.append(" AND sendcountrycode = ? 			");
		query.append(" AND recvcountrycode = ? 			");
		query.append(" AND isActive 	   = 'Y' 		");
		query.append(" AND groupId 		   = ? 			");
			
		params.add(sendCountry);
		paramTypes.add(0);
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{			
			//Logger.log("getSenderLimitData checkLimitApplicableFlag query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getOperationHrs", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		
		return result;
	}
	
	public ArrayList getNonOpsLimits(String groupId,String sendCountry,String recvCountry) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 		 		= new ArrayList();
		
		query.append(" SELECT							");  
		query.append("		nonopsHrslim	,			"); 
		query.append("		WE_HDHrslim					"); 
		query.append(" FROM 							"); 
		query.append(" 		TxnDisbLimitMaster			"); 
		query.append(" WHERE 							");
		query.append(" 	   sendcountrycode = ? 			");
		query.append(" AND recvcountrycode = ? 			");
		query.append(" AND isActive 	   = 'Y' 		");
		query.append(" AND groupId 		   = ? 			");
			
		params.add(sendCountry);
		paramTypes.add(0);
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{			
			//Logger.log("getSenderLimitData checkLimitApplicableFlag query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNonOpsLimits", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		
		return result;
	}
	
	public int updateTxnDisbLimitMaster(ArrayList limData)
	{
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		int result 						= -1;
		
		String payAmount = (String)limData.get(3);
		String limitType = (String)limData.get(4);
		
		query.append(" UPDATE	TxnDisbLimitMaster SET		");
		query.append("			updatedBy = '-7',			");
		query.append("			updatedDate = GETDATE(),	");
		query.append("			updatedUlId = '-33'			");
		
		if("NONOPS".equals(limitType))
		{
			query.append("			,nonopsHrslim     = nonopsHrslim - "+payAmount+"		");
			query.append("			,nonopsHrslimUsed = nonopsHrslimUsed + "+payAmount+"	");
		}
		
		if("WD_HD".equals(limitType))
		{
			query.append("			,WE_HDHrslim	  = WE_HDHrslim - "+payAmount+"			");
			query.append("			,WE_HDHrslimUsed  = WE_HDHrslimUsed + "+payAmount+"		");
		}
		
		query.append(" WHERE 							");
		query.append(" 	   sendcountrycode = ? 			");
		query.append(" AND recvcountrycode = ? 			");
		query.append(" AND groupId 		   = ? 			");
		
		params.add((String)limData.get(1));
		paramTypes.add(0);
		params.add((String)limData.get(2));
		paramTypes.add(0);
		params.add((String)limData.get(0));
		paramTypes.add(0);
		
		try 
		{
			result = repository.executeQuery(query, params, paramTypes, (String)limData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnDisbLimitMaster", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, (String)limData.get(0));
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		if(result != -1)
		{
			///mail to be  triggered on 80% consumption of limit.
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 				= new StringBuffer();
			ArrayList resultData 		 		= new ArrayList();
			
			query.append(" SELECT							");  
			query.append("		nonopsHrslimDefined	,		"); 
			query.append("		nonopsHrslimUsed,			"); 
			query.append("		WE_HDHrslimDefined	,		"); 
			query.append("		WE_HDHrslimUsed				"); 
			query.append(" FROM 							"); 
			query.append(" 		TxnDisbLimitMaster			"); 
			query.append(" WHERE 							");
			query.append(" 	   sendcountrycode = ? 			");
			query.append(" AND recvcountrycode = ? 			");
			query.append(" AND isActive 	   = 'Y' 		");
			query.append(" AND groupId 		   = ? 			");
			
			params.add((String)limData.get(1));
			paramTypes.add(0);
			params.add((String)limData.get(2));
			paramTypes.add(0);
			params.add((String)limData.get(0));
			paramTypes.add(0);
			
			try
			{
				resultData = repository.getRepositoryItems(query, params, paramTypes,(String)limData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getNonOpsLimits", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL,(String)limData.get(0));
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
			
			if(null != resultData && resultData.size() >  0)
			{
				String [] temp	= (String [])resultData.get(0);
				
				BigDecimal nonopsHrslimDefined  =  new BigDecimal(temp[0] == null ? "0" : temp[0]);
				BigDecimal nonopsHrslimUsed 	=  new BigDecimal(temp[1] == null ? "0" : temp[1]);
				BigDecimal WE_HDHrslimDefined 	=  new BigDecimal(temp[2] == null ? "0" : temp[2]);
				BigDecimal WE_HDHrslimUsed 		=  new BigDecimal(temp[3] == null ? "0" : temp[3]);
				
				int mailSent = 0;
				
				Logger.log("limitType:"+limitType+":nonopsHrslimDefined:"+nonopsHrslimDefined+":nonopsHrslimUsed:"+nonopsHrslimUsed+":WE_HDHrslimDefined:"+WE_HDHrslimDefined+":WE_HDHrslimUsed:"+WE_HDHrslimUsed, "NEFTLimitDailyMISDaemon.java", "NEFTLimitDailyMISDaemon", null, Logger.INFO,(String)limData.get(0));	
				
				if("NONOPS".equals(limitType))
				{
					BigDecimal usedPercentage = nonopsHrslimUsed.divide(nonopsHrslimDefined,2,0).multiply(new BigDecimal("100"));
					
					if(usedPercentage.doubleValue() >= 80)
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)limData.get(0));	
						eh.setEventName("NEFT_LIMIT_EXCEED_MAIL");
						eh.setMailBody("Non Operational Hours");
						mailSent = eh.raiseEvent();
					}
					Logger.log("in WD_HD mailSent:"+mailSent+":limitType:"+limitType+":usedPercentage:"+usedPercentage, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO,(String)limData.get(0));	
				}
				
				if("WD_HD".equals(limitType))
				{
					BigDecimal usedPercentage = WE_HDHrslimUsed.divide(WE_HDHrslimDefined,2,0).multiply(new BigDecimal("100"));
					
					if(usedPercentage.doubleValue() >= 80)
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)limData.get(0));	
						eh.setEventName("NEFT_LIMIT_EXCEED_MAIL");
						eh.setMailBody("Weekend/Holiday");
						mailSent = eh.raiseEvent();
					}
					
					Logger.log("in WD_HD mailSent:"+mailSent+":limitType:"+limitType+":usedPercentage:"+usedPercentage, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO,(String)limData.get(0));	
				}
			}
		}
		
		return result;
	}
	
	public int updateTxnDisbStatus(ArrayList txnInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnInfo.get(0));
		
		try
		{
			updQry		= new StringBuffer();
			
			updQry.append(" UPDATE	 TxnDisbursmentStatus	SET	");
			updQry.append("		   disbStatus	= ?,			");
			updQry.append("		   updatedBy	= ? ,			"); 
			updQry.append("		   updatedUlId	= ? ,			");
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE								");
			updQry.append(" 	rgtn IN	("+ (((String)txnInfo.get(1))) +")	");
			
			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(4));//disbStatus
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			
			Logger.log("updateTxnDisbStatus :"+quries+": paramsList :"+paramsList+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, (String)txnInfo.get(0));

			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTxnDisbStatus", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, (String)txnInfo.get(0));
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTxnDisbStatus", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, (String)txnInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public String isWTRBene(String userId,String nickName,String groupId)
	{   
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		String isWTRBene				= "N";
		
		query.append(" SELECT 	isWTRBene				");
		query.append(" 	 FROM 	ReceiverKYCDetails 		");
		query.append(" WHERE  userid		= ?			");		
		query.append("   AND  nickName		= ?			");		
		query.append("   AND  groupId		= ?			");		
		 
		params.add(userId);
		paramTypes.add(0);
		params.add(nickName);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query,params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				isWTRBene	= ((String [])result.get(0))[0];
				
				if(null == isWTRBene)
					isWTRBene = "N";
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in isWTRBene", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return isWTRBene;
	}
}