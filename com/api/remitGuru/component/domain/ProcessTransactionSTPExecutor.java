package com.api.remitGuru.component.domain;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.DealBookingUtil;
import com.api.remitGuru.component.util.DisbUtil2;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RecoProcessing;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupController;


class ProcessTransactionSTPExecutor implements Runnable {

	private String rgtnList;
	private String fromStatus;
	private String toStatus;
	private String processName;
	private String groupId;

	private TransactionQueries txnQuriesCntrl = new TransactionQueries();
	private SQLRepository repository = new SQLRepository();
	private TransactionQueries txnReconCntrl = new TransactionQueries();
	private EODDaemon eodCntrl = new EODDaemon();
	
	private ArrayList serviceTaxData = new ArrayList();
	private boolean errFlag1 = false;


	public ProcessTransactionSTPExecutor(String rgtnList, String fromStatus, String toStatus, String processName, String groupId) {
		
		this.rgtnList = rgtnList;
		this.fromStatus = fromStatus;
		this.toStatus = toStatus;
		this.processName = processName;
		this.groupId = groupId;
	}

	@Override
	public void run() {
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, this.groupId); //this.groupId);				//TO DO	
		});
		
		Logger.log("Started ProcessTransactionSTPExecutor thread \n processName : " + this.processName + "\n rgtnList : " + rgtnList, "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", null, Logger.INFO, this.groupId);
		
		String result = "";
		
		if("ALN".equals(this.groupId))
		{
			
			
		}
		else
		{
			if("TXN_DISB".equals(processName))
			{
				DisbUtil2 disb2 = new DisbUtil2();
				ArrayList<String> fileData = new ArrayList<String>();
				fileData.add(this.rgtnList);
				disb2.txnDisbursementProcess(groupId, fileData);
				
				result = groupId + " " + this.rgtnList;
			}
			else
			{
				String[] rgtnArray = this.rgtnList.split(",");
				
				
				for(String rgtn : rgtnArray) {		
					
					ArrayList txnData = new ArrayList();
					try
					{
						txnData = getTransactionDtl(groupId, rgtn);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtn+":", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
					}
					
					String curStatus = "";
					
					if(null != txnData && txnData.size() > 0)
					{
						curStatus = ((String[])txnData.get(0))[1];
					}
					
					if(fromStatus.equals(curStatus))
					{
						//String message = processSTPTransaction(this.groupId, rgtn, "success");
						String message = "";
						HashMap<String,String> recoProcMap = new HashMap<String,String>();
						//need to send nextStep from reco
						RecoProcessing rcProcess = new RecoProcessing();
						recoProcMap = rcProcess.adminProcessing(groupId, rgtn, "SUCCESS", null, processName, "N");
						
						result = result + rgtn + "- " + recoProcMap + "\n";
						
						Logger.log("ProcessTransactionSTPExecutor for  rgtn: " + rgtn, "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", null, Logger.INFO, this.groupId);
					}
					else
					{
						Logger.log("skiping admin processing since fromStatus and curStatus not matched for rgtn :" + rgtn, "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", null, Logger.INFO, this.groupId);
					}
				}
			}
		}
		
		try 
		{		
			updateTransactionStatus(rgtnList, groupId);
		}
		catch (Exception e)
		{
			Logger.log("Error updating updateTransactionStatus ", "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", e, Logger.CRITICAL, groupId);
		}
		
		Logger.log("End ProcessTransactionSTPExecutor thread \n result : " + result, "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", null, Logger.INFO, this.groupId);
	}
	
	public String processSTPTransaction(String groupId, String rgtn, String amtArrivedstatus)
	{	
		String message = "", roleId = "", userId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendModeCode = "", programCode = "", mandateType = "", recvMicr = "", destinationAmount = "0", interimSendAmount = "";
		
		String p_agencyId = "", p_branchId = "", p_agentId = "", p_intCntCode = "", p_intCurCode = "", recvAcctype = "";
		
		ArrayList txnData			= new ArrayList();
		boolean errFlag = false;
		String nextStep = ""; //"Amount Arrived";
		String statusCode = "", statusUpdated = "101", sendAmount = "", convSendAmount = "";

		String amtArrived = "";
		String dealCheck = "";
		String dealBooking = "";
		String txnConverted = "";
		String riskClear = "";
		String disbStatus = "";
		
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer updQry		        = new StringBuffer();
		int insertResult		        = -1;
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();

		int resultAmtArrived	= -1;

		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		if(!"".equals(rgtn))
		{
			//get data for rgtn
			try
			{
				txnData = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtn);
			}
			catch(Throwable t)
			{
				errFlag = true;
				Logger.log("Error in getTransactionDtl for rgtn " + rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL, groupId);
			}			

			if(txnData != null && txnData.size() > 0 && !errFlag)
			{
				String [] temp = (String[])txnData.get(0);
				statusCode			= temp[1];
				sendAmount			= temp[7];
				userId				= temp[53];
				roleId				= "2";
				sendCountryCode		= temp[5];
				sendCurrencyCode	= temp[6];	
				recvCountryCode		= temp[24];
				recvCurrencyCode	= temp[25];
				sendModeCode		= temp[8];
				programCode			= temp[9];
				mandateType			= temp[54];
				recvMicr			= temp[23];
				interimSendAmount	= temp[56];
				convSendAmount 		= temp[87] == null ? "" : temp[87];//only for Deal calculation

				statusUpdated		= temp[1];
				
				p_agencyId			= temp[60];
				p_branchId			= temp[61];
				p_agentId			= temp[62]; 
				p_intCntCode		= temp[63];
				p_intCurCode		= temp[64];
				recvAcctype			= temp[17];
					
				if((this.processName.equals("Amount Arrived") || nextStep.equals("Amount Arrived")) && !errFlag)
				{
					//if payment gateway amtArrivedstatus is success
					if(amtArrivedstatus.equals("success"))
					{
						Logger.log("STP started for rgtn : " + rgtn + " : " + groupId + " : " +  amtArrivedstatus, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
	
						if(statusCode.equals("101"))
						{
							ArrayList txnAAData = new ArrayList();
	
							txnAAData.add("-7");//0
							txnAAData.add(groupId);//1
							
							txnAAData.add(rgtn);//2		
							txnAAData.add(sendAmount);//3
	
							txnAAData.add("A");//4
							txnAAData.add("");//5
	
							try
							{
								resultAmtArrived = updateTxnAmtCollectionStatusSTP(txnAAData); //txnReconciliationCntrl
								Logger.log("after AmtArrived updateTxnReconMaker resultAmtArrived : " + resultAmtArrived + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								if(resultAmtArrived == -1)
								{
									errFlag = true;
									message = "Duplicate Amount Arrived";
									nextStep = "Amount Arrived";
								}
								else
								{
									message = "Amount Arrived Successful";
									nextStep = "Transaction Verification";
									amtArrived = "Y";
									statusUpdated = "121";
								}
							}
							catch(Throwable t)
							{
								message = "Amount Arrived failed";
								errFlag = true;
								Logger.log("Error: AmtArrived Record Not Added. "+ " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.jsp", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
							}
						}
						else
						{
							errFlag = true;
							message = "Can not process this transaction. This transation is already in process.";
							Logger.log("Can not process this transaction for rgtn " + rgtn + " with status code : " + statusCode, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.CRITICAL, groupId);
						}
					}
					//if payment gateway sttaus is failed
					else if(amtArrivedstatus.equals("fail"))
					{
						int result	= -1;
						ArrayList<String> transactionData = new ArrayList<String>();
	
						transactionData.add(rgtn);//0
						transactionData.add(groupId);
						transactionData.add(userId);//2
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
						
						try
						{
							result  = txnReconCntrl.updateTransactionCancelStatus(transactionData);
						}
						catch(Throwable t)
						{	
							message = "Error while Tranaction Closed";
							Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log( "Transaction Closed result :  " + result + "  amtArrivedstatus : " + amtArrivedstatus + " rgtn : " + rgtn, "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", null, Logger.INFO,groupId);
	
						if(result < 1)
						{
							message = "Error while Tranaction Closed";
							errFlag = true;
						}
						else
						{
							message = "Tranaction Closed";
							nextStep = "Tranaction Closed";
							statusUpdated = "301";
						}
					}
					//if payment gateway status is hold
					else if(amtArrivedstatus.equals("hold"))
					{
						
						nextStep = "Tranaction Hold";
					}
					else
					{
						message = "Invalid Status";
						Logger.log("Invalid Status while Amount Arrived for rgtn " + rgtn + " amtArrivedstatus : "+ amtArrivedstatus, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.CRITICAL, groupId);
					}
				}

				Logger.log("after AmtArrived nextStep : " + nextStep + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
							
				
				if((this.processName.equals("Risk Check") || nextStep.equals("Transaction Verification")) && !errFlag)
				{
					//call Fercosoft integration

					String fercoStatus = "000";

					Logger.log("Inside Ferco Check fercoStatus : " + fercoStatus + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

					if(fercoStatus.equals("000") || fercoStatus.equals("002") || fercoStatus.equals("007") || fercoStatus.equals("008") || fercoStatus.equals("010")) 
					{
						fercoStatus = "S";
						message = "Fercosoft Successful";
						nextStep = "Deal Booking";
						riskClear = "Y";
					}
					else if(fercoStatus.equals("005") || fercoStatus.equals("001") || fercoStatus.equals("012") || fercoStatus.equals("013") || fercoStatus.equals("014")) 
					{
						fercoStatus = "H";
						message = "Fercosoft Hold";
						nextStep = "Transaction Verification Hold";
						riskClear = "H";
					}
					else if(fercoStatus.equals("003") || fercoStatus.equals("009") || fercoStatus.equals("011") || fercoStatus.equals("100") || fercoStatus.equals("101")) 
					{
						fercoStatus = "R";
						message = "Fercosoft Reject";
						nextStep = "Transaction Verification Failed";
						riskClear = "F";
					}
					else
					{
						fercoStatus = "P";
						message = "Fercosoft Pending";
						nextStep = "Transaction Verification";
					}
					
					if(!fercoStatus.equals("P"))
					{
						String statusTo = "", riskComments = "";
						insertResult = -1;

						if("S".equals(fercoStatus))
						{
							statusTo = "152";
							riskComments = "Risk Cleared by FercoSoft";
						}
						else if("H".equals(fercoStatus))
						{
							statusTo = "151";
							riskComments = "Risk Hold by FercoSoft";
						}
						else if("R".equals(fercoStatus)) 
						{
							statusTo = "303"; //Risk Txn Closed
							riskComments = "Risk Failed by FercoSoft";
						}

						if("S".equals(fercoStatus) || "H".equals(fercoStatus))
						{
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							Logger.log("Started Risk process : groupId : " + groupId + "  userId: " + userId + "  rgtn : " + rgtn + " sendAmount : " + sendAmount, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");						

							if("S".equals(fercoStatus)) //Risk  Cleared
							{
								updQry.append("		riskClearDate		= " + currentdatetime + ", ");
								updQry.append("		riskClearBy			= '-7',		");
								updQry.append("		riskClearUlId		= '-33',	");
								updQry.append("		statusCode			= '152',	");
								updQry.append("		authorizedBy		= ? ,		");
								updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
							}
							else if("H".equals(fercoStatus)) //Risk  Hold
							{
								updQry.append("		statusCode			= '151',	");
								updQry.append("		updatedBy			= ? ,			");
								updQry.append("		updatedDate			= " + currentdatetime + ", ");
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


							insQry		= new StringBuffer();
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
							params.add(userId);//userId
							paramTypes.add(0);
							params.add(userId);//loginId
							paramTypes.add(0);
							params.add(rgtn);//rgtn
							paramTypes.add(0);

							if("S".equals(fercoStatus))
							{
								params.add("152");//statusCode
								paramTypes.add(0);
								params.add("Instant Auto Risk Clear");//comments
								paramTypes.add(0);
							}
							else if("H".equals(fercoStatus))
							{
								params.add("151");//statusCode
								paramTypes.add(0);
								params.add("Risk Hold");//comments
								paramTypes.add(0);
							}
							params.add("-7");//updatedBy
							paramTypes.add(0);

							quries.add(insQry.toString());

							paramsList.add(params);
							paramTypesList.add(paramTypes);
						

							try 
							{
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										if("S".equals(fercoStatus))
											nextStep = "Deal Booking";	
										else if("H".equals(fercoStatus))
											nextStep = "Risk Hold Queue";	

										statusUpdated = statusTo;
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords" + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
								insertResult = -1;
							}
						}
						else if("R".equals(fercoStatus))
						{
							ArrayList<String> transactionData = new ArrayList<String>();

							transactionData.add(rgtn);//0
							transactionData.add(groupId);
							transactionData.add(userId);//2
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
							
							try
							{
								insertResult  = txnReconCntrl.updateTransactionCancelStatus(transactionData);
							}
							catch(Throwable t)
							{	
								message = "Error while Tranaction Closed";
								Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log( "Transaction Risk Closed :  " + insertResult + "  rgtn : " + rgtn, "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", null, Logger.INFO,groupId);

							if(insertResult < 1)
								message = "Error while Tranaction Closed";
							else
							{
								message = "Risk Tranaction Closed";
								nextStep = "Tranaction Closed";
								statusUpdated = "301";
							}
						}

						Logger.log("Inside Ferco Check insertResult : " + insertResult + " : " + nextStep + " : " + groupId + " : " +  rgtn , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					}
					


					// if Fercosoft success
						//next Step = "Deal Booking"
						//riskClear = "Y";
					// if Fercosoft fail 						
						//close transaction 
					// if Fercosoft Hold
						//nextStep  = "Verification Exception Queue";
				}
				
				Logger.log("after RiskCheck nextStep : " + nextStep + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

				//Deal Booking
				if((this.processName.equals("Deal Booking") || nextStep.equals("Deal Booking"))  && !errFlag)
				{
					DealBookingUtil dbl = new DealBookingUtil();

					String p_txnType = "TB", p_credDealId = "0", p_claimType = "D", p_remarks = "Amount Arrived", p_credenceRate_S = "0", p_credenceRate_I = "0", p_sendInterimCreditFlag = "", noopDay = "", interimFlag="Y";
					
					com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
					noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, groupId);

					ArrayList resultData = new ArrayList();
					ArrayList<String> bookingData = new ArrayList<String>();
					
					dbl.setGroupId(groupId);
					dbl.setAgencyId(p_agencyId);
					dbl.setBranchId(p_branchId);
					dbl.setAgentId(p_agentId);
					dbl.setUpdatedBy("-7");	//p_updatedBy);
					dbl.setUpdatedByUlid("-33"); //p_updBy_Ulid);
					dbl.setSendCountryCode(sendCountryCode);
					dbl.setSendCurrencyCode(sendCurrencyCode);
					dbl.setInterimCountryCode(p_intCntCode);
					dbl.setInterimCurrencyCode(p_intCurCode);
					dbl.setRecvCountryCode(recvCountryCode);
					dbl.setRecvCurrencyCode(recvCurrencyCode);
					dbl.setTxnType(p_txnType);
					dbl.setClaimType(p_claimType);
					dbl.setRemarks(p_remarks);
					dbl.setSendAmount(convSendAmount);  //  only for deal booking   sendAmount);
					dbl.setCredenceRate_S(p_credenceRate_S);
					dbl.setCredenceRate_I(p_credenceRate_I);
					dbl.setSendInterimCreditFlag(p_sendInterimCreditFlag);
					dbl.setNoopDay(noopDay);
					dbl.setUniqueRefNo(rgtn);
					dbl.setCredDealId(p_credDealId); //credDealId);
					dbl.setIntAmount(interimSendAmount);
					dbl.setInterimFlag(interimFlag);
					
					boolean flag = dbl.bookDeal();
	
					/*bookingData.add(groupId);
					bookingData.add(p_agencyId);
					bookingData.add(p_branchId);
					bookingData.add(p_agentId);
					bookingData.add(sendCountryCode);
					bookingData.add(sendCurrencyCode);
					bookingData.add(recvCountryCode);
					bookingData.add(recvCurrencyCode);
					bookingData.add(p_intCntCode);
					bookingData.add(p_intCurCode);
					bookingData.add(p_txnType);
					bookingData.add(rgtn);
					bookingData.add(p_credDealId);
					bookingData.add(p_claimType);
					bookingData.add(p_remarks);
					bookingData.add("-7"); //p_updatedBy);
					bookingData.add("-33"); //p_updBy_Ulid);
					bookingData.add(sendAmount);
					bookingData.add(p_credenceRate_S);
					bookingData.add(p_credenceRate_I);
					bookingData.add(p_sendInterimCreditFlag);
					bookingData.add(noopDay);//p_noopDay
					bookingData.add(interimSendAmount);
					bookingData.add("A");
					bookingData.add(p_statementId);
					
					Logger.log("Inside Deal Booking bookingData : " + bookingData + " : " + nextStep + " : " + groupId + " : " +  rgtn , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

					try
					{
						resultData = repository.checkAndUpdateBalance(bookingData, groupId);
						
						Logger.log("Inside Deal Booking main : " + bookingData + " : \nresultData  : " + resultData + " : " + groupId + " : " +  rgtn , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

						if(null != resultData && resultData.size() > 0)
						{
							String nextLotAmountS = "",  weightedBaseRate_S_I = "", weightedBaseRate_I_R = "", nextLotAmountI = "";
							String threshold_limit_exceed_S_I = (String) resultData.get(5);
							String threshold_limit_exceed_I_R = (String) resultData.get(10);
							ArrayList resultData3 = new ArrayList();
							ArrayList resultData4 = new ArrayList();

							if("Y".equals(threshold_limit_exceed_S_I))
							{
								nextLotAmountS = (String) resultData.get(6);
								//booking cover fund for GB-USD
								bookingData.set(10, "CF");
								bookingData.set(11, (""+ r.nextInt()));
								bookingData.set(12, (""+ r.nextInt()));
								bookingData.set(13, "C");
								bookingData.set(14, "Cover Fund Added");
								bookingData.set(17, nextLotAmountS);
								bookingData.set(18, weightedBaseRate_S_I);
								bookingData.set(20, "S");
								
								//out.println("<br>auto Cf S:"+bookingData);
								resultData3 = repository.checkAndUpdateBalance(bookingData, groupId);

								Logger.log("Inside Deal Booking bookingData3 : " + bookingData + " : \nresultData3  : " + resultData3 + " : " + groupId + " : " +  rgtn , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
							}
							if("Y".equals(threshold_limit_exceed_I_R))
							{
								nextLotAmountI = (String) resultData.get(11);
								//booking cover fund for GB-USD
								bookingData.set(10, "CF");
								bookingData.set(11, (""+ r.nextInt()));
								bookingData.set(12, (""+ r.nextInt()));
								bookingData.set(13, "C");
								bookingData.set(14, "Cover Fund Added");
								bookingData.set(19, weightedBaseRate_I_R);
								bookingData.set(20, "I");
								bookingData.set(22, nextLotAmountI);
								
								//out.println("<br>auto Cf I:"+bookingData);
								resultData4 = repository.checkAndUpdateBalance(bookingData, groupId);

								Logger.log("Inside Deal Booking bookingData3 : " + bookingData + " : \nresultData4  : " + resultData4 + " : " + groupId + " : " +  rgtn , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling proc", "ProcessTransactionSTPExecutor.jsp", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
					}*/
					
					Logger.log("After Deal Booking flag : " + flag + " : " + nextStep + " : " + groupId + " : " +  rgtn + " : " + dbl.toString(), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

					if(flag) //if(null != resultData && resultData.size() > 0)
					{
						//update deal booking status
						insertResult = -1;
						updQry		= new StringBuffer();
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						quries		= new ArrayList();
						paramsList  = new ArrayList<ArrayList<Object>>();
						paramTypesList = new ArrayList<ArrayList<Integer>>();

						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		statusCode			= '181',	");
						updQry.append("		updatedBy			= ? ,			");
						updQry.append("		updatedDate			= " + currentdatetime + ", ");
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
							Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
							
							if(!errFlag)
							{
								insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

								if(insertResult > 0)
								{
									errFlag = false;
									message = "Deal Booking Successful";
									nextStep = "Transaction Conversion";
									statusUpdated = "181";
								}
								else
								{
									errFlag = true;
									message = "Deal Booking Status Update Failed";
									nextStep = "Deal Booking Status Update Failed";
								}
							}
						}
						catch (Throwable t) 
						{
							errFlag = true;
							Logger.log("Error in update Deal status " + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
							insertResult = -1;
						}
					}
					else
					{
						errFlag = true;
						message = "Deal Booking Failed";
						nextStep = "Deal Booking";	
					}
						
					/*
					if(deal success)
						dealCheck  = "Y";
						dealBooking = "Y";
						
						if(dealBooking.equals("Y"))
						{
							int result	= -1;
							ArrayList<String> transactionData = new ArrayList<String>();

							transactionData.add(rgtn);//0
							transactionData.add(groupId);
							transactionData.add(userId);//2
							transactionData.add("-7");//3		updated By "SYSTEM"
							transactionData.add(roleId);//4
							transactionData.add(sendCountryCode);//5
							transactionData.add(sendCurrencyCode);//6
							transactionData.add(recvCountryCode);//7
							transactionData.add(recvCurrencyCode);//8
							transactionData.add(sendAmount);//9
							transactionData.add("127");//10			new status
							transactionData.add("30101");//11
							transactionData.add("121");//12			current status
							
							try
							{
								result  = txnReconCntrl.updateTransactionStatus(transactionData);
							}
							catch(Throwable t)
							{	
								message = "Error while Tranaction Closed";
								Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log( "Deleted result :  " + result + "  rgtn : " + rgtn, "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", null, Logger.INFO,groupId);

							if(result < 1)
								message = "Error while Tranaction Status Update";
							else
							{
								message = "Tranaction Deal Booked";
								nextStep = "Tranaction Deal Booked";
							}
						}

						update status 201
						//Fercosoft

						success
							deisbursemnet
					else

					*/
					
					int result201	= -1;
					int srNo	= -1;

					if(!errFlag)
					{
						ArrayList txnReconData = new ArrayList();

						txnReconData.add("-7");//0				updated By SYSTEM
						txnReconData.add(groupId);//1
						
						txnReconData.add(sendCountryCode);//2
						txnReconData.add(sendCurrencyCode);//3
						txnReconData.add(sendModeCode);//4
						txnReconData.add(recvCountryCode);//5
						txnReconData.add(recvCurrencyCode);//6
						txnReconData.add("101");//7				from status 152
						txnReconData.add(rgtn);//8		
						txnReconData.add("A");//9		
						txnReconData.add("201");//10			to status
						txnReconData.add(sendAmount);//11
						txnReconData.add(userId);//12	
						txnReconData.add("-7");//13	
						txnReconData.add("2");//14
						txnReconData.add(mandateType);//15
						txnReconData.add(recvMicr);//16
						txnReconData.add(recvAcctype);//17
						txnReconData.add(programCode);//18
						txnReconData.add(convSendAmount);//19

						try
						{
							result201 = updateTxnReconSTP(txnReconData); //txnReconciliationCntrls
							Logger.log("after 152 updateTxnReconMaker result201 : " + result201 + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
							
							if(result201 != -1)
							{
								message = "Transaction Recon Successful";
								nextStep = "Disbursement";
								txnConverted = "Y";
							}
						}
						catch(Throwable t)
						{
							message = "Transaction Recon Failed";
							errFlag = true;
							Logger.log("Error: Record Not Added. "+ " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.jsp", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
						}
					}
				}
					
				Logger.log("After Transaction Recon : " + nextStep + " : " + mandateType + " : " + groupId + " : " +  rgtn , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
				//Disbursement
				if((this.processName.equals("Disbursement") || nextStep.equals("Disbursement")) && !errFlag)
				{
					// check mandateType 

					if(mandateType.equals("IFT"))
					{
						String iftStatus = "S";

						//call imps integartion

						if("S".equals(iftStatus))
						{
							//update disbursemnet status
							insertResult = -1;
							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");
							updQry.append("		statusCode			= '203',		");
							updQry.append("		payDate				= " + currentdatetime + " ,	");	//	      payDate,
							updQry.append("		updatedBy			= ? ,			");
							updQry.append("		updatedDate			= " + currentdatetime + ",	");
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
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										errFlag = false;
										message = "Disbursement Successful";
										nextStep = "";
										disbStatus = "Success";
										statusUpdated = "203";
									}
									else
									{
										errFlag = true;
										message = "Disbursement Failed";
										nextStep = "IFT Exception Queue";
										disbStatus = "Failed";
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in update Deal status " + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
								insertResult = -1;
							}
						}						
						else
						{
							errFlag = true;
							message = "IFT Disbursement Failed";
							nextStep = "IFT Exception Queue";
						}
					}

					// if IMPS 
						// call IMPS integartion
							// if success
								// update status to success
							//else if in selected failed status 
								// update mandateType to NEFT
							// else failed
								// amount deliver failed - update txn status
					
					if(mandateType.equals("IMPS"))
					{
						String impsStatus = "R";
						String impsStatusCode = "09";

						//call imps integartion

						if("S".equals(impsStatus))  //success
						{
							//update disbursemnet status
							insertResult = -1;
							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");
							updQry.append("		statusCode			= '203',		");
							updQry.append("		payDate				= " + currentdatetime + " ,	");	//	      payDate,
							updQry.append("		updatedBy			= ? ,			");
							updQry.append("		updatedDate			= " + currentdatetime + ",	");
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
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										errFlag = false;
										message = "Disbursement Successful";
										nextStep = "";
										disbStatus = "Success";
										statusUpdated = "203";
									}
									else
									{
										errFlag = true;
										message = "Disbursement Failed";
										nextStep = "Disbursement Exception Queue";
										disbStatus = "Failed";
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in update Deal status " + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
								insertResult = -1;
							}
						}
						else if("R".equals(impsStatus))  //ORP to attempt NEFT
						{
							message = "IMPS Disbursement Failed";
							nextStep = "NEFT Disbursement";	
							mandateType = "NEFT";

							//update disbursement mandate
							insertResult = -1;
							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");
							updQry.append("		mandateType			= 'NEFT',		");
							updQry.append("		updatedBy			= ? ,			");
							updQry.append("		updatedDate			= " + currentdatetime + ", ");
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
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										errFlag = false;
										message = "IMPS Disbursement Failed";
										nextStep = "NEFT Disbursement";	
										mandateType = "NEFT";
									}
									else
									{
										errFlag = true;
										message = "Disbursement Failed";
										nextStep = "IMPS Exception Queue";
										disbStatus = "Failed";
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in update Deal status " + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
								insertResult = -1;
							}
						}
						else if("F".equals(impsStatus))  //OPS Exception Queue
						{
							//update status to 204 amount not delivered and sub status to 
							insertResult = -1;
							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");
							updQry.append("		statusCode			= '204',		");	
							updQry.append("		subStatusCode		= ?,			");		
							updQry.append("		updatedBy			= ? ,			");
							updQry.append("		updatedDate			= " + currentdatetime + ", ");
							updQry.append("		recordStatus		= 'A' 		");
							updQry.append("	WHERE 								");
							updQry.append("		rgtn				= ?			");
							
							params.add(impsStatusCode);
							paramTypes.add(0);
							params.add("-7");
							paramTypes.add(0);
							params.add(rgtn);
							paramTypes.add(0);
							
							paramsList.add(params);
							paramTypesList.add(paramTypes);

							quries.add(updQry.toString());						

							try 
							{
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										errFlag = false;
										message = "Disbursement Failed";
										nextStep = "Amount Not Delivered";
										disbStatus = "Success";
										statusUpdated = "204";
									}
									else
									{
										errFlag = true;
										message = "Disbursement Failed";
										nextStep = "Disbursement Exception Queue";
										disbStatus = "Failed";
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in update Deal status " + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
								insertResult = -1;
							}

						}
						else if("P".equals(impsStatus))  //ORP to run Enquiry Daemon
						{
							//update status to 202 send for disbursement
							insertResult = -1;
							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");
							updQry.append("		statusCode			= '202',		");							
							updQry.append("		updatedBy			= ? ,			");
							updQry.append("		updatedDate			= " + currentdatetime + ", ");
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
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										errFlag = false;
										message = "Disbursement Failed";
										nextStep = "Disbursement Exception Queue";
										disbStatus = "Success";
										statusUpdated = "202";
									}
									else
									{
										errFlag = true;
										message = "Disbursement Failed";
										nextStep = "Disbursement Exception Queue";
										disbStatus = "Failed";
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in update Deal status " + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
								insertResult = -1;
							}

						}
						else	// Transaction in Exception queue 
						{
							errFlag = true;
							message = "IMPS Disbursement Failed";
							nextStep = "IMPS Exception Queue";
						}
					}
					
					//if NEFT 
						//call NEFT integration
							//if success
								//update status to success
							//else if fail
								//update status to amount deliverd failed

							//disbStatus = "Y";
					if(mandateType.equals("NEFT"))
					{
						String neftStatus = "S";

						//call NEFT integartion

						if("S".equals(neftStatus))
						{
							//update disbursemnet status
							insertResult = -1;
							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							quries		= new ArrayList();
							paramsList  = new ArrayList<ArrayList<Object>>();
							paramTypesList = new ArrayList<ArrayList<Integer>>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");
							updQry.append("		statusCode			= '203',		");
							updQry.append("		payDate				= " + currentdatetime + ", ");	//	      payDate,
							updQry.append("		updatedBy			= ? ,			");
							updQry.append("		updatedDate			= " + currentdatetime + ", ");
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
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

									if(insertResult > 0)
									{
										errFlag = false;
										message = "Disbursement Successful";
										nextStep = "";
										disbStatus = "Success";
										statusUpdated = "203";
									}
									else
									{
										errFlag = true;
										message = "Disbursement Failed";
										nextStep = "Disbursement Exception Queue";
										disbStatus = "Failed";
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in update Deal status " + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
								insertResult = -1;
							}
						}
						else
						{
							errFlag = true;
							message = "NEFT Disbursement Failed";
							nextStep = "NEFT Exception Queue";	
						}
					}
				}

				Logger.log("after Disbursement nextStep : " + nextStep + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

			}
			else
			{
				message = "No record found";
				Logger.log("No record found for rgtn " + rgtn + "  errFlag : " + errFlag, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			message = "rgtn Missing"; 
			Logger.log("rgtn Missing : " + rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.CRITICAL, groupId);
		}
		
		Logger.log("after lifecycle nextStep : " + nextStep + " : " + errFlag + " : " + groupId + " : " +  rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

		String mailContent = "";
		if(!errFlag)
		{
			mailContent = mailContent + "\n" +  rgtn + "	-   " +  sendCurrencyCode + " " +  sendAmount + "    -    " + statusUpdated + "    -     "  + "SUCCESS ";
		}
		else
		{
			mailContent = mailContent + "\n" + rgtn + "	-   " +  sendCurrencyCode + " " +  sendAmount + "      -    " + statusUpdated + "    -     " + "FAIL   ";
		}

		Logger.log("Final Status nextStep : " + nextStep + " : " + errFlag + " : " + groupId + " : " +  rgtn + " : " + mailContent, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

		return message;
	}



	public int updateTxnAmtCollectionStatusSTP(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 2;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+4)
			{
				insQry		= new StringBuffer();

				insQry.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
				insQry.append("		rgtn,					");		
				insQry.append("		amount,					");		
				insQry.append("		status,					");		
				insQry.append("		createdBy,				");	
				insQry.append("		createdDate,			");
				insQry.append("		authorizedBy,			");
				insQry.append("		authorizedDate,			");
				insQry.append("		amtArrivedDate,			");
				insQry.append("		refNo,					");
				insQry.append("		payModeType)			");
				insQry.append("	VALUES	(					");
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			");
				insQry.append("	" + currentdatetime + ",  ");
				insQry.append("	?,			");
				insQry.append("	" + currentdatetime + ",  ");
				insQry.append("	" + currentdatetime + ",  ");
				insQry.append("	?,			");
				insQry.append("	'PG')		");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				params.add((String)txnData.get(x+1));
				paramTypes.add(0);
				params.add((String)txnData.get(x+2));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x+3));
				paramTypes.add(0);
					
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		statusCode			= '121',	");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + ", ");
				updQry.append("		authorizedBy		= ? ,		");
				updQry.append("		authorizedDate		= " + currentdatetime + "	 ");
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	recordStatus		= 'A'		");
				updQry.append("	AND	statusCode			= '101'		");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnAmtCollectionStatusSTP", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmtCollectionStatusSTP", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	
	public int updateTxnReconSTP(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		StringBuffer rgtnList		                 = new StringBuffer();
		String [] calRecvAmtData					 = null;
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;
		Map promoBenefitsMap 						 = new HashMap();	
		String programCode							 = "";
		String mandateType							 = (String)txnData.get(15);
		String recvMicr								 = (String)txnData.get(16);
		String recvAccType							 = (String)txnData.get(17);
	
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));

		try
		{	
			int updateResult = eodCntrl.FERProgramCodeUpdate_hourly((String)txnData.get(1), (String)txnData.get(8));
			
			if(updateResult > 0)
				programCode = "NORMAL";
			
			if(programCode.equals("NORMAL"))
			{
				Logger.log("Converted to NORMAL rgtn :" + (String)txnData.get(8), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);	

				/* PROMO CODE GET DATA*/
				try
				{
					for(int x=dataArrayStart; x < txnData.size(); x = x+12)
					{
						rgtnList.append((String)txnData.get(x) + ",");
					}

					promoBenefitsMap = getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1),(String)txnData.get(1));//promoCodeObj #2
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling getPromoBenefitsData.", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);	
				}
				/* PROMO CODE GET DATA END*/
			
				//Get the Service Tax Details
				try
				{
					serviceTaxData = getGroupServiceTaxBreakUpDetails((String)txnData.get(1), (String)txnData.get(2), (String)txnData.get(3), (String)txnData.get(5), (String)txnData.get(6)); //Group Id, Send Country Code, Send Currency Code, Recv Country Code, Recv Currency Code
				}
				catch (Throwable t) 
				{
					errFlag1 = true;
					Logger.log("Error in serviceTaxData :: Service Tax Group Id : " + (String)txnData.get(1) + "   Send Country Code : " + (String)txnData.get(2) + "  Send Currency Code : " +  (String)txnData.get(3) + "  Recv Country Code : " +  (String)txnData.get(5) + " Recv Currency Code : " + (String)txnData.get(6), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
				}
				//End Get the Service Tax Details
			}

			for(int x=dataArrayStart; x < txnData.size(); x = x+12)
			{
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);	
				
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					Logger.log("inside Status Code 201 for RGTN : " + (String)txnData.get(x), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);				
					
					try
					{
						calRecvAmtData = calculateReceivingAmount((String)txnData.get(0), (String)txnData.get(1), (String)txnData.get(x), (String)txnData.get(x+2), (String)txnData.get(x+3), promoBenefitsMap); //Admin Login Id, Group Id, rgtn, Status Code, Amount, promoBenefitsMap
					}
					catch (Throwable t) 
					{
						errFlag1 = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
					}
				}
				
				if(programCode.equals("NORMAL"))
				{
					/*try
					{							
						if(mandateType.equals("IMPS") &&  Double.parseDouble("" + calRecvAmtData[10]) > 200000)
						{
							mandateType = "NEFT";
						}

						if(mandateType.equals("NEFT") &&  Double.parseDouble("" + calRecvAmtData[10]) <= 200000)
						{
							ArrayList ifscFileData = new ArrayList();
							ifscFileData.add(recvMicr);

							HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
							ifscCodeMap = getIFSCCodeList((String)txnData.get(1), ifscFileData);
			
							Logger.log("ifscCodeMap : " + ifscCodeMap, "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", null, Logger.CRITICAL,(String)txnData.get(1));

							String isIMPSBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[1];
							
							if(isIMPSBankFlagA.equals("Y"))
								mandateType = "IMPS";
						}					

						Logger.log("mandateType : " + mandateType + " : " + (String)txnData.get(1) + " : " +  (String)txnData.get(x), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					}
					catch(Throwable t)
					{
						Logger.log("Error while checking Mandate Type", "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", t, Logger.CRITICAL,(String)txnData.get(1));
					}*/
					
					try
					{
						String  splitIMPSFlag = "N", isSameBankFlagA = "", isIMPSBankFlagA = "", txnRefNumber = (String)txnData.get(x) ,splitTxnAmt =""; 
						ArrayList txnArray = new ArrayList();	
						Double transferAmountD =  Double.parseDouble("" + calRecvAmtData[10]);
						
						String mandatesActive = getActiveMandates((String)txnData.get(1));
						Logger.log("mandatesActive : " + mandatesActive, "RecoProcessing.java","RecoProcessing", null, Logger.INFO,(String)txnData.get(1));
						
						
						// check the priorities here 
						if(mandatesActive == null || mandatesActive.isEmpty())
						{
							mandateType = "";							
						}
						else
						{
							ArrayList ifscFileData 					= new ArrayList();
							ifscFileData.add(recvMicr);
							
							HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
							ifscCodeMap = getIFSCCodeList((String)txnData.get(1), ifscFileData, (String)txnData.get(5));
			
							Logger.log("ifscCodeMap : " + ifscCodeMap, "RecoProcessing.java","RecoProcessing", null, Logger.INFO,(String)txnData.get(1));
		
							isSameBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[0];
							isIMPSBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[1];
							
							Logger.log("Final mandatesActive  : " + mandatesActive + " transferAmountD : " +  transferAmountD + " isSameBankFlagA : "+isSameBankFlagA +  " isIMPSBankFlagA : " + isIMPSBankFlagA + " splitIMPSFlag : " + splitIMPSFlag + " txnRefNumber : " + txnRefNumber, "RecoProcessing.java","RecoProcessing", null, Logger.INFO,(String)txnData.get(1));
							
							if("Y".equals(isSameBankFlagA) && mandatesActive.contains("IFT"))
								mandatesActive = "IFT";
							else
								mandatesActive = mandatesActive.replace("IFT","");
							
							Logger.log("Final mandatesActive2  : " + mandatesActive + " transferAmountD : " +  transferAmountD, "RecoProcessing.java","RecoProcessing", null, Logger.INFO,(String)txnData.get(1));
														
							String[] activeMandatesList =  mandatesActive.split(",");
							
							for(String selectedMandate : activeMandatesList){
								
								if(!"".equals(selectedMandate))
								{
									txnArray = classifyPaymentType(mandatesActive, selectedMandate, transferAmountD, isSameBankFlagA, isIMPSBankFlagA, splitIMPSFlag, txnRefNumber, recvAccType,splitTxnAmt,(String)txnData.get(1));
									
									if(txnArray != null && txnArray.size() > 0 ) 
									{
										String splitAmt[] = (String [])txnArray.get(0);
										Logger.log("TxnRefno : "+splitAmt[1]+" and txnAmount : "+ splitAmt[0] + " mandateType : "+splitAmt[2], "RecoProcessing.java","RecoProcessing", null, Logger.INFO,(String)txnData.get(1));
										mandateType = splitAmt[2];
										break; // transaction was successful to no need to try the next mandate
									} 									
								}
				
								// remove the first mandate from comma seperated list 
								mandatesActive = mandatesActive.substring(mandatesActive.indexOf(",") + 1);						
							}
							
							/*txnArray = classifyPaymentType(mandatesActive, transferAmountD, isSameBankFlagA, isIMPSBankFlagA, splitIMPSFlag, txnRefNumber);
							
							if(txnArray != null && txnArray.size() > 0 )
							{		
								String splitAmt[] = (String [])txnArray.get(0);
								Logger.log("TxnRefno : "+splitAmt[1]+" and txnAmount : "+ splitAmt[0] + " mandateType : "+splitAmt[2], "RecoProcessing.java","RecoProcessing", null, Logger.INFO,(String)txnData.get(1));
								mandateType = splitAmt[2];
							}*/
						} 
					}
					catch(Throwable t)
					{
						Logger.log("Error while checking Mandate Type", "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL,(String)txnData.get(1));
					}
					
					Logger.log("mandateType : " + mandateType + " : " + (String)txnData.get(1) + " : " +  (String)txnData.get(x), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

				}
				/*if(((String)txnData.get(x+1)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  TransactionStatusDetails	");
					insQry.append("		(rgtn,							");
					insQry.append("		recordStatus,					");
					insQry.append("		statusCode,						");
					insQry.append("		subStatusCode,					");
					insQry.append("		amtArrived,						");
					insQry.append("		amtArrivedDate,					");
					insQry.append("		amtCalculated,					");
					insQry.append("		payAmount,						");
					insQry.append("		payDate,						");
					insQry.append("		conversionRate,					");
					insQry.append("		groupTxnSpread,					");
					insQry.append("		rgTxnSpread,					");
					insQry.append("		merchTxnSpread,					");
					insQry.append("		totalspread,					");
					insQry.append("		spreadFlatPercFlag,				");
					insQry.append("		conversionRateApplied,			");
					insQry.append("		serviceTaxAmt,					");
					insQry.append("		eduCessTaxAmt,					");
					insQry.append("		highEduCessTaxAmt,				");
					insQry.append("		statusRemarks,					");
					insQry.append("		updatedBy,						");
					insQry.append("		updatedDate,					");
					insQry.append("		authorizedBy,					");
					insQry.append("		authorizedDate)					");
					insQry.append("		SELECT 							");
					insQry.append("			  rgtn, 					");
					insQry.append("		      'U',						");
					insQry.append("		      ? ,						"); //status
					insQry.append("		      subStatusCode,			");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						insQry.append("	?,  "); //	      amtArrived,				
						insQry.append("	" + currentdatetime + ",  "); //	      amtArrivedDate,			
						insQry.append("	?,  "); //	      amtCalculated,			
						insQry.append("	?,  "); //	      payAmount,				
						insQry.append("	" + currentdatetime + ",  "); //	      payDate,					
						insQry.append("	?,  "); //	      conversionRate,			
						insQry.append("	?,  "); //	      groupTxnSpread,			
						insQry.append("	?,  "); //	      rgTxnSpread,				
						insQry.append("	?,  "); //	      merchTxnSpread,				
						insQry.append("	?,  "); //	      totalspread,				
						insQry.append("	?,  "); //	      spreadFlatPercFlag,	
						insQry.append("	?,  "); //	      conversionRateApplied,	
						insQry.append("	?,  "); //	      serviceTaxAmt,	
						insQry.append("	?,  "); //	      eduCessTaxAmt,	
						insQry.append("	?,  "); //	      highEduCessTaxAmt,	
					}
					else
					{
						insQry.append("		      amtArrived,				");
						insQry.append("		      amtArrivedDate,			");
						insQry.append("		      amtCalculated,			");
						insQry.append("		      payAmount,				");
						insQry.append("		      payDate,					");
						insQry.append("		      conversionRate,			");
						insQry.append("		      groupTxnSpread,			");
						insQry.append("		      rgTxnSpread,				");
						insQry.append("		      merchTxnSpread,			");
						insQry.append("		      totalspread,				");
						insQry.append("		      spreadflatPercFlag,		");
						insQry.append("		      conversionRateApplied,	");
						insQry.append("		      serviceTaxAmt,			");
						insQry.append("		      eduCessTaxAmt,			");
						insQry.append("		      highEduCessTaxAmt,		");
					}

					insQry.append("		      statusRemarks,			");
					insQry.append("		      ? ,						"); //updatedBy
					insQry.append("		      " + currentdatetime + ",				");	
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  TransactionStatusDetails	");
					insQry.append("		WHERE							");		
					insQry.append("			  rgtn			= ?			");
					insQry.append("		AND	  recordStatus	= 'A'		");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);

					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						params.add((String)txnData.get(x+3));
						paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);						
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("updateTxnReconMaker : "+ insQry.toString() +  "  \n  params : "  + params , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				}
				else
				{*/
					
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,		");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						//updQry.append("	amtArrived			= ? ,  ");			//	      amtArrived,				
						//updQry.append("	amtArrivedDate		= " + currentdatetime + ",  ");	//	      amtArrivedDate,			
						updQry.append("	amtCalculated		= ? ,  ");			//	      amtCalculated,			
						updQry.append("	payAmount			= ? ,  ");			//	      payAmount,				
						updQry.append("	payDate				= " + currentdatetime + ",  ");	//	      payDate,					
						updQry.append("	conversionRate		= ? ,  ");			//	      conversionRate,			
						updQry.append("	groupTxnSpread		= ? ,  ");			//	      groupTxnSpread,			
						updQry.append("	rgTxnSpread			= ? ,  ");			//	      rgTxnSpread,				
						updQry.append("	merchTxnSpread		= ? ,  ");			//	      merchTxnSpread,				
						updQry.append("	totalspread			= ? ,  ");			//	      totalspread,						
						updQry.append("	spreadFlatPercFlag	= ? ,  ");			//	      spreadFlatPercFlag,	
						updQry.append("	conversionRateApplied= ? , ");			 //	      conversionRateApplied,	
						
						updQry.append("	txnSpread1			= ? ,  ");			//	      txnSpread1,	
						updQry.append("	txnSpread2			= ? ,  ");			//	      txnSpread2,	
						
						updQry.append("	serviceTaxAmt		= ? ,  ");			//	      serviceTaxAmt,	
						updQry.append("	eduCessTaxAmt		= ? ,  ");			//	      eduCessTaxAmt,	
						updQry.append("	highEduCessTaxAmt	= ? ,  ");			//	      highEduCessTaxAmt,	
						updQry.append("	mandateType			= ? ,  ");			//	      mandateType,	
					}

					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= " + currentdatetime + ", ");	
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= " + currentdatetime + "	");	
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'A'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						//params.add((String)txnData.get(x+3));
						//paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[12]);
						paramTypes.add(0);
						params.add(calRecvAmtData[13]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
						params.add(mandateType);
						paramTypes.add(0);						
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);

					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("updateTxnReconMaker : "+ updQry.toString() +  "  \n  params : "  + params , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				//}


				//Checker Part
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					String limitApplicableFlag 		= "P";
					GroupRiskLimit grl = new GroupRiskLimit();
					limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(1));
					
					String limitWithFeeFlag =  "N";
					limitWithFeeFlag = grl.getLimitWithFeeFlag((String)txnData.get(1));
					
					String txnAmount = "";
					
					if("N".equals(limitWithFeeFlag))
						txnAmount = ((String)txnData.get(x+11));
					else
						txnAmount = ((String)txnData.get(x+3));
					
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					
					if(limitApplicableFlag.equals("P"))
					{
						updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ "+ txnAmount +",	");
						updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ "+ txnAmount +",	");
						updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ "+ txnAmount +",	");
						updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ "+ txnAmount +",	");
						updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,								");
						updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + "+ txnAmount +",	");
						updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,								");
						updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ "+ txnAmount +",	");
						updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1,								");
					}
					
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ txnAmount +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					//updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					updQry.append(" AND	pendingTxns > 0				");
					updQry.append(" AND	sendModeCode	= ?			");
					updQry.append(" AND	programCode		= ?			");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					//params.add((String)txnData.get(x+5));  //sendLoginId
					//paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					params.add((String)txnData.get(4));
					paramTypes.add(0);
					params.add((String)txnData.get(18));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					/* Refer a Friend Check
					Step 1: check if txn of the logged in user is the first txn
					Step 2: if yes check if he is a referral
					Step 3: if yes then insert record in statement table
					*/			
					
					RGUtil rgutil = new RGUtil();
					String txnSrNo = rgutil.getSrNoFromRGTN((String)txnData.get(x),(String)txnData.get(2));

					if(txnSrNo.equals("0001"))
					{
						Logger.log("inside refer friend for RGTN : " + ((String)txnData.get(x)), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
						insQry = new StringBuffer();
						String amount = "0.00";
						String redeemFlag = "N";
						boolean ispromoActive = false;
						com.api.remitGuru.web.controller.PromoCodeController promoCodeCntl = new com.api.remitGuru.web.controller.PromoCodeController();

						com.api.remitGuru.web.controller.ReferralController referCntl = new com.api.remitGuru.web.controller.ReferralController();

						//Step 1  : Get if promo is defined or active for following form RAF~GB~GBP~IN~INR
						ArrayList promoDtls = promoCodeCntl.getPromoMasterDetails("RAF~" + (String)txnData.get(2) + "~" +(String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" +(String)txnData.get(6) ,(String)txnData.get(1));
						
						//Step 2 : If promo is defined then check if entry is made in PromoBenefits table, else make redeemable flag as Y and amount as defined.
						if(promoDtls != null && promoDtls.size() > 0)
						{
							Logger.log("inside 1 : " +((String[])promoDtls.get(0))[0]+ "\t"+((String)txnData.get(x)), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
							
							ArrayList value = (ArrayList) promoBenefitsMap.get((String)txnData.get(x));
							if(value != null && value.size() > 0)
							{
								for(int j=0;j<value.size();j++)
								{
									String [] temp = (String [])value.get(j);
									Logger.log("in map:"+(String)txnData.get(x) + " = " + temp[1] + "\t" + ((String[])promoDtls.get(0))[0], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
									if(temp[1].equals(((String[])promoDtls.get(0))[0]))
									{
										ispromoActive = true;
										break;
									}
								}
							}						  
							
							//Step 3 : If entry made in PromoBenefits table then make redeemable flag as Y and amount as defined, else set amount to  0 and redeemable flag as N
							if(ispromoActive)
							{
								Logger.log("inside 2 "  , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								ArrayList referralData = new ArrayList();
								ArrayList referPointsDtls = new ArrayList();
								
								referralData.add((String)txnData.get(1));
								referralData.add("T");// For Transaction
								referralData.add((String)txnData.get(2));
								referralData.add((String)txnData.get(3));
								referralData.add((String)txnData.get(5));
								referralData.add((String)txnData.get(6));
								
								try{
									referPointsDtls  = referCntl.getCreditPoints(referralData);		
								}
								catch(Throwable t)
								{
									Logger.log("Error in getCreditPoints", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
								}
								if(referPointsDtls != null && referPointsDtls.size() > 0)
								{
									Logger.log("inside 3 : " + ((String[])referPointsDtls.get(0))[1], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
									amount = ((String[])referPointsDtls.get(0))[1];
									redeemFlag = "Y";
								}
							}
							else
							{
								amount = "0.00";
								redeemFlag = "N";
							}
						}
						else
						{
							ArrayList referralData = new ArrayList();
							ArrayList referPointsDtls = new ArrayList();
							
							referralData.add((String)txnData.get(1));
							referralData.add("T");// For Transaction
							referralData.add((String)txnData.get(2));
							referralData.add((String)txnData.get(3));
							referralData.add((String)txnData.get(5));
							referralData.add((String)txnData.get(6));
							
							try{
								referPointsDtls  = referCntl.getCreditPoints(referralData);		
							}
							catch(Throwable t)
							{
								Logger.log("Error in getCreditPoints", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
							}

							if(referPointsDtls != null && referPointsDtls.size() > 0)
							{
								amount = ((String[])referPointsDtls.get(0))[1];
								redeemFlag = "Y";
							}
						}

						insQry.append(" INSERT INTO referrerstatement (					");
						insQry.append("		groupId,									");
						insQry.append("		userId,										");
						insQry.append("		loginId,									");
						insQry.append("		referralId,									");
						insQry.append("		eventDate,									");
						insQry.append("		eventType,									");
						insQry.append("		eventNo,									");
						insQry.append("		particulars,								");
						insQry.append("		claimType,									");
						insQry.append("		currencycode,								");
						insQry.append("		amount,										");
						insQry.append("		canRedeem,									");
						insQry.append("     createdBy,									");
						insQry.append("     createdDate,								");
						insQry.append("     updatedBy,									");
						insQry.append("     updatedDate)			                    ");
						insQry.append("     SELECT 										");
						insQry.append("     	referrerGroupId, 						");
						insQry.append("     	referrerUserId, 						");
						insQry.append("     	referrerLoginId, 						");
						insQry.append("     	referralId, 							");
						insQry.append("     	" + currentdatetime + ", 								");
						insQry.append("     	'T', 									");
						insQry.append("     	?, 										");
						insQry.append("     	'', 									");
						insQry.append("     	'C',									");
						insQry.append("     	?,	 									");
						insQry.append("      	?,										");
						insQry.append("     	?,										");
						insQry.append("     	?,										");
						insQry.append("     	" + currentdatetime + ",								");
						insQry.append("     	?,										");
						insQry.append("     	" + currentdatetime + "  								");
						insQry.append("     FROM 										");
						insQry.append("     	ReferralDetails 						");
						insQry.append("     WHERE 										");
						insQry.append("     	referrerGroupid			= ? 			");
						insQry.append("     AND UPPER(referralEmailId)	= ? 			");
						insQry.append("     AND status					= 'R'			"); 	
						
						quries.add(insQry.toString());
						
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);				
						params.add((String)txnData.get(6));//recv currency code
						paramTypes.add(0);
						
						params.add(amount);//amount
						paramTypes.add(0);
						params.add(redeemFlag);//redeemFlag
						paramTypes.add(0);
						
						params.add((String)txnData.get(x+5));// created by
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));// updatedBy
						paramTypes.add(0);
						params.add((String)txnData.get(1));
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));// login id
						paramTypes.add(0);
						
						Logger.log("generateTransactionQueries Refer a Friend : " + insQry.toString() + "\nparams : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Update status as transacted in referralDetails table
						updQry		= new StringBuffer();

						updQry.append(" UPDATE ReferralDetails SET					");
						updQry.append("		status			= 'T', 					");
						updQry.append("		updatedDate		= " + currentdatetime + "				");
						updQry.append("	WHERE 										");
						updQry.append("		referralId			IN					");
						updQry.append("		(SELECT referralId FROM ReferrerStatement");
						updQry.append("		WHERE									");
						updQry.append("			eventNo			= 	? )				");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	

						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Update redeem flag for registration also
						updQry		= new StringBuffer();

						updQry.append(" UPDATE referrerstatement SET					");
						updQry.append("		canRedeem			= ?,					");
						updQry.append("		updatedDate		= " + currentdatetime + "					");
						updQry.append("	WHERE 											");
						updQry.append("		referralId			IN						");
						updQry.append("		(SELECT referralId FROM ReferrerStatement	");
						updQry.append("		WHERE										");
						updQry.append("			eventNo			= 	? )					");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(redeemFlag);//redeemFlag
						paramTypes.add(0);
						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	

						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					//Code to redeem the refer friend points
					
					ArrayList promoBenefitsAL = new ArrayList();
					
					try
					{
						promoBenefitsAL = (ArrayList)promoBenefitsMap.get(((String)txnData.get(x)));
						
						if(null != promoBenefitsAL)
							Logger.log(" promoBenefitsAL : " + promoBenefitsAL.size() + "  ---  rgtn : " + ((String)txnData.get(x)), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					}
					catch(Throwable t)
					{
						Logger.log("Error in promoBenefitsMap", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
					}
					
					if(promoBenefitsAL != null && promoBenefitsAL.size() > 0)
					{
						for(int i=0; i < promoBenefitsAL.size(); i++)
						{	
							String [] temp	= (String [])promoBenefitsAL.get(i);	
							String lpPromoName = "LP~" + (String)txnData.get(2) + "~" + (String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" + (String)txnData.get(6) ;

							Logger.log(" lpPromoName : " + lpPromoName + " ----- temp[7] : " + temp[7] + "  -----   ((String)txnData.get(1)) : " + ((String)txnData.get(1)) + "   -----  temp[8] : " + temp[8] + "   -----   temp[3] : " + temp[3] , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

							if(temp[7].contains("RAF-"))//promo code
							{		
								Logger.log("in if>>>"+temp[7], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

								insQry = new StringBuffer();
								insQry.append(" INSERT INTO ReferrerStatement (					");
								insQry.append("		groupId,									");   
								insQry.append("		userId,										");   
								insQry.append("		loginId,									");  
								insQry.append("		referralId,									");   
								insQry.append("		eventDate,									"); 
								insQry.append("		eventType,									");  
								insQry.append("		eventNo,									");				    
								insQry.append("		particulars,								");  
								insQry.append("		claimType,									");
								insQry.append("		currencycode,								");				
								insQry.append("		amount,										");
								insQry.append("		canRedeem,									");
								insQry.append("     createdBy,									");                
								insQry.append("     createdDate,								");   
								insQry.append("     updatedBy,									");    
								insQry.append("     updatedDate)			                    ");
								
								if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
									insQry.append("     SELECT								    ");
								else
								insQry.append("     SELECT TOP 1								");
								
								insQry.append("     	referrerGroupId, 						");
								insQry.append("     	referrerUserId, 						");
								insQry.append("     	referrerLoginId, 						");
								insQry.append("     	referralId, 							");
								insQry.append("     	" + currentdatetime + ", 								");
								insQry.append("     	'T', 									");
								insQry.append("     	?, 										");
								insQry.append("     	'', 									");
								insQry.append("     	'D',									");
								insQry.append("     	?,	 									");
								insQry.append("     	?,										");
								insQry.append("     	'Y',									");
								insQry.append("     	?,										");
								insQry.append("     	" + currentdatetime + ",								");
								insQry.append("     	?,										");
								insQry.append("     	" + currentdatetime + "  								");
								insQry.append("     FROM 										");
								insQry.append("     	ReferralDetails 						");
								insQry.append("     WHERE 										");
								insQry.append("     	referrerGroupid			= ? 			");
								insQry.append("     AND UPPER(referrerLoginId)	= ? 			");
								insQry.append("     AND status					= 'T'			"); 	
								
								if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
									insQry.append("  FETCH FIRST 1 rows only   	");
								else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
									insQry.append("  LIMIT 1  	");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //rgtn
								paramTypes.add(0);				
								params.add((String)txnData.get(6));//recv currency code
								paramTypes.add(0);	
								params.add(temp[4]);//amount
								paramTypes.add(0);

								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								params.add((String)txnData.get(1));//referrerGroupid
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// login id
								paramTypes.add(0);
								
								Logger.log(" ReferrerStatement Refer a Friend Q : " + insQry.toString() + "\n params : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

								paramsList.add(params);
								paramTypesList.add(paramTypes);	
							}
							else if(temp[7].contains("LP-"))
							{				
								int lpFactor = 1;
								double lpPoints = 0;// Take from property file
								if(Double.parseDouble(temp[4])== 2500)
										lpFactor = 1;
								else if(Double.parseDouble(temp[4])== 6000)
										lpFactor = 2;
								else if(Double.parseDouble(temp[4])== 10000)
									lpFactor = 3;								
									
								lpPoints = 2500 * lpFactor;

								insQry = new StringBuffer();

								insQry.append(" INSERT INTO LoyaltyPointStatement (				");
								insQry.append("		groupId,									");//0   
								insQry.append("		userId,										");//1
								insQry.append("		loginId,									");//2
								insQry.append("		eventDate,									");//3
								insQry.append("		eventType,									");//4
								insQry.append("		eventNo,									");//5
								insQry.append("		particulars,								");//6
								insQry.append("		claimType,									");//7
								insQry.append("		currencycode,								");//8
								insQry.append("		points,										");//9
								insQry.append("		amount,										");//10
								insQry.append("		canRedeem,									");//11
								insQry.append("     createdBy,									");//12
								insQry.append("     createdDate,								");//13
								insQry.append("     updatedBy,									");//14
								insQry.append("     updatedDate) VALUES (	                    ");//15
								insQry.append("     ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?," + currentdatetime + ",?," + currentdatetime + ")  "); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId sendLoginId
								paramTypes.add(0);
								params.add("T");  //eventType
								paramTypes.add(0);
								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add(""); //particulars
								paramTypes.add(0);	
								params.add("D");  //claimType
								paramTypes.add(0);
								params.add((String)txnData.get(6));//currency code
								paramTypes.add(0);
								params.add(lpPoints);  //points
								paramTypes.add(4);
								params.add(temp[4]);//amount
								paramTypes.add(0);
								params.add("Y");  //canRedeem
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								Logger.log(" LoyaltyPointStatement Loyalty Payment Q INSERT : " + insQry.toString() + "\nparams : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							else if(temp[7].equalsIgnoreCase("LPREEDEM"))
							{
								// reedem points update
								insQry = new StringBuffer();

								insQry.append(" update TxnLoyaltyDtls 		");
								insQry.append(" SET canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND sendUserId = ?          ");
								//insQry.append(" AND sendLoginId = ?         ");
								insQry.append(" AND claimType = 'D'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'RED'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								//params.add((String)txnData.get(x+5));  //sendLoginId
								//paramTypes.add(0);
								
								Logger.log(" LPREEDEM Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
								
								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							
							if(temp[8].equalsIgnoreCase(lpPromoName) && temp[3].equalsIgnoreCase("LP"))
							{
								insQry = new StringBuffer();

								insQry.append(" INSERT INTO LoyaltyPointStatement (				");
								insQry.append("		groupId,									");//0   
								insQry.append("		userId,										");//1
								insQry.append("		loginId,									");//2
								insQry.append("		eventDate,									");//3
								insQry.append("		eventType,									");//4
								insQry.append("		eventNo,									");//5
								insQry.append("		particulars,								");//6
								insQry.append("		claimType,									");//7
								insQry.append("		currencycode,								");//8
								insQry.append("		points,										");//9
								insQry.append("		amount,										");//10
								insQry.append("		canRedeem,									");//11
								insQry.append("     createdBy,									");//12
								insQry.append("     createdDate,								");//13
								insQry.append("     updatedBy,									");//14
								insQry.append("     updatedDate) VALUES (	                    ");//15
								insQry.append("     ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?," + currentdatetime + ",?," + currentdatetime + ")  "); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId sendLoginId
								paramTypes.add(0);
								params.add("T");  //eventType
								paramTypes.add(0);
								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add(""); //particulars
								paramTypes.add(0);	
								params.add("C");  //claimType
								paramTypes.add(0);
								params.add((String)txnData.get(6));//currency code
								paramTypes.add(0);
								params.add(temp[4]);  //points
								paramTypes.add(0);
								params.add((String)txnData.get(x+3));//txn amount
								paramTypes.add(0);
								params.add("Y");  //canRedeem
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								Logger.log(" LoyaltyPointStatement Loyalty Payment Q :: " + insQry.toString() + "\n params : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}

							if(temp[8].equalsIgnoreCase("LP_All_Loyalty_Points") && temp[3].equalsIgnoreCase("LP"))
							{
								// earn points update
								insQry = new StringBuffer();

								insQry.append(" UPDATE TxnLoyaltyDtls 		");
								insQry.append(" SET canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND sendUserId = ?          ");
								//insQry.append(" AND sendLoginId = ?         ");
								insQry.append(" AND claimType = 'C'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'ERN'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								//params.add((String)txnData.get(x+5));  //sendLoginId
								//paramTypes.add(0);
								
								Logger.log("LP_All_Loyalty_Points Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							
							if(temp[8].equalsIgnoreCase("Reward_On_Referral") && temp[3].equalsIgnoreCase("LP"))
							{
								// Referral earn points update
								insQry = new StringBuffer();

								insQry.append(" update TxnLoyaltyDtls 		");
								insQry.append(" set canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND claimType = 'C'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'REF'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								
								Logger.log(" Reward on Referral Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
						}
					}					

					/* MAILER ON AMT ARRIVED*/
				}
				//Checker Part
			}	

			try 
			{
				Logger.log("ProcessTransactionSTPExecutor Maker errFlag1 : " + errFlag1 + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
				if(!errFlag1)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag1 = true;
				Logger.log("Error in updateTxnReconMaker", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			errFlag1 = true;
			Logger.log("Error in updateTxnReconMaker", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			calRecvAmtData = null;
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
			serviceTaxData = null;
		}

		return insertResult;
	}

	public HashMap getPromoBenefitsData(String rgtnList,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		HashMap promo					= new HashMap();
		String prevRgtn					= "";
		
		if(rgtnList!=null && !rgtnList.equals(""))
		{
			String [] rgtnListArr = rgtnList.split(",");

			query.append(" SELECT									");
			query.append("		a.rgtn,								");//0
			query.append("		a.promoId,							");//1
			query.append("		a.promoEvent,						");//2
			query.append("		a.promoType,						");//3
			query.append("		a.value,							");//4
			query.append("		a.flatPercFlag,						");//5
			query.append("		a.promoPriority,					");//6
			query.append("		b.promoCode,						");//7
			query.append("		b.promoName							");//8
			query.append(" FROM										");
			query.append("		PromoBenefits a, PromoMaster b		");
			query.append(" WHERE									");
			query.append("		a.promoId = b. promoId AND			");
			query.append("		a.isActive in ('Y','P','R')		 	");
						
			if(rgtnListArr.length > 0)
			{
				query.append(" AND ( rgtn IN	( ");

				for(int count = 0 ; count < rgtnListArr.length ; count++)
				{
					if(count == (rgtnListArr.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	rgtn	IN ( ");
					else
						query.append("?, ");
			
					params.add(rgtnListArr[count]);
					paramTypes.add(0);
				}
				
				query.append("  	)								");
			}
			
			query.append(" ORDER BY rgtn, promoPriority	");
			
			try
			{				
				result = repository.getRepositoryItems(query,params, paramTypes,groupId);
				
				ArrayList promos = new ArrayList();

				if(result != null && result.size() > 0)
				{
					for(int x=0; x < result.size(); x++)
					{	
						String [] temp	= (String [])result.get(x);			
						
						if(!prevRgtn.equals(temp[0]))
						{
							if(!prevRgtn.equals(""))
							{
								promo.put(prevRgtn,promos);
								promos = new ArrayList();																		
							}
							prevRgtn = temp[0];
							promos.add(temp);
						}
						else
						{
							promos.add(temp);
						}
					}					
					promo.put(prevRgtn,promos);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getPromoBenefitsData", "ProcessTransactionSTPExecutor.jsp", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		return promo;
	}
	
	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode) 
	{
	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	
		ArrayList<String []> serviceTaxInfo = new ArrayList<String []>();
		
		query.append(" SELECT								");  
		query.append("		roleId,							"); //0   
		query.append("		rangeFrom,						");       
		query.append("		rangeTo,						");       
		query.append("		compoundType,					");       
		query.append("		defaultServTaxFlat,				");       
		query.append("		servTax,						"); //5   
		query.append("		servTaxFlatPercFlag,			");       
		query.append("		eduCessTax,						");       
		query.append("		eduCessFlatPercFlag,			");       
		query.append("		highEduCessTax,					");       
		query.append("		highEduCessFlatPercFlag,		"); //10  
		query.append("		maxServTaxAllowed,				"); //11  
		query.append("		maxServTaxAllowedApplicable		");       
		query.append(" FROM 								"); 
		query.append(" 		GroupServiceTaxBreakUp			"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	isActive			= 'Y'	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);

		try
		{			
			//Logger.log("getGroupServiceTaxBreakUpDetails query : " + query +  "  \n params:  " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				for(int x=0; x < result.size(); x++)
				{
					String [] temp	= (String [])result.get(x);
					Logger.log("getGroupServiceTaxBreakUpDetails temp : " + temp, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					
					serviceTaxInfo.add(temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceTaxBreakUpDetails", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
			result = null;
		}		

		return serviceTaxInfo;
	}
	

	public String [] calculateReceivingAmount(String loginId, String groupId, String rgtn, String statusCode, String amount, Map promoBenefitsMap) throws Throwable
	{
		Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
		
		String [] calRecvAmtData = new String [14];
		ArrayList txnData = new ArrayList();
		String [] conversionRateInfo = null;

		double totalSpread			= 0.0d;
		double totalFee				= 0.0d;
		double totalServiceCharge 	= 0.0d;
		double conversionRate 		= 0.0d;
		float epPromo 				= 0.0f;
		float erPromo 				= 0.0f;
		float fcPromo 				= 0.0f;
		float faPromo				= 0.0f;
		float fdPromo				= 0.0f;

		boolean roundUpFlag			= true;

		try
		{
			txnData = getTransactionDetails(groupId, rgtn);
		}
		catch (Throwable t) 
		{
			errFlag1 = true;
			Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : getTransactionDetails for rgtn : " + rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
			txnData = null;
		}

		try
		{
			if(txnData != null && txnData.size() > 0)
			{
			//Logger.log("inside if", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

				String [] txnInfo	= (String [])txnData.get(0);

				//if(txnInfo[34].equals("FER") || txnInfo[34].equals("PAYMENTFER") || txnInfo[34].equals("FERSB") || txnInfo[34].equals("FERINST") || txnInfo[34].equals("FERPG"))
				if(txnInfo[34].startsWith("FER"))	
				{
					conversionRateInfo =  new String [9];
					conversionRateInfo[0]	= txnInfo[13]; 	//conversionRate				
					conversionRateInfo[1]	= txnInfo[17]; 	//flatPercFlag
					conversionRateInfo[2]	= txnInfo[14]; 	//groupConvSpread			
					conversionRateInfo[3]	= "N"; 			//isGroupConvSpreadApplicable
					conversionRateInfo[4]	= txnInfo[15]; 	//rgConvSpread						
					conversionRateInfo[5]	= "Y"; 			//isRGConvSpreadApplicable					
					conversionRateInfo[6]	= txnInfo[16]; 	//totalspread	
					
					conversionRateInfo[7]	= txnInfo[42]; 	//txnSpread1	
					conversionRateInfo[8]	= txnInfo[43]; 	//txnSpread2	
				}
				else
				{
					try
					{
						conversionRateInfo = getConversionRateDetails(groupId, rgtn, amount, txnInfo[5], txnInfo[6], txnInfo[7], txnInfo[8], txnInfo[9], txnInfo[34], txnInfo[4]); //Amount, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, sendRoleId
					}
					catch (Throwable t) 
					{
						errFlag1 = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : getConversionRateDetails for rgtn : " + rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
					}	
					
					if(null != txnInfo[36] && !"".equals(txnInfo[36]))
						conversionRateInfo[0]	= txnInfo[36]; 	//conversionRate   coverRate from TransactionDealRate in case manual deal
				}			
				
				Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + " programCode : " + txnInfo[34] + "  Merchant Spread : " + txnInfo[33], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

				//if(txnInfo[34].equals("FER") || txnInfo[34].equals("PAYMENTFER") || txnInfo[34].equals("FERSB") || txnInfo[34].equals("FERINST") || txnInfo[34].equals("FERPG"))
				if(txnInfo[34].startsWith("FER"))
				{
					totalSpread = Double.parseDouble(conversionRateInfo[6]);
					
					Logger.log("totalSpread : "+totalSpread, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.DEBUG);
				}
				else
				{
					if(conversionRateInfo[3].equals("Y")) {
						totalSpread = totalSpread + Double.parseDouble(conversionRateInfo[2]);
						Logger.log("totalSpread : "+totalSpread, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.DEBUG);
					}

					if(conversionRateInfo[5].equals("Y")) {
						totalSpread = totalSpread + Double.parseDouble(conversionRateInfo[4]);
						Logger.log("totalSpread : "+totalSpread, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.DEBUG);
					}
				}
				
				totalSpread = totalSpread + Double.parseDouble(txnInfo[33]); //Merch Spread	
				Logger.log("totalSpread : "+totalSpread, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.DEBUG);
				
				if(txnInfo[20].equals("F"))
				{
					totalFee = totalFee + (Double.parseDouble("" + txnInfo[18]) + Double.parseDouble("" +txnInfo[19]));
				}
				else
				{
					totalFee = totalFee + ((Double.parseDouble("" +txnInfo[11])) * (Double.parseDouble("" + txnInfo[18]) + Double.parseDouble("" +txnInfo[19])) * 0.01);
				}

				Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
				if(!( txnInfo[21].equals("0"))) {
					totalServiceCharge = totalServiceCharge + Double.parseDouble(txnInfo[21]);
				}

				if(!(txnInfo[22].equals("0"))) {
					totalServiceCharge = totalServiceCharge + Double.parseDouble(txnInfo[22]);
				}

				Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalServiceCharge : " + totalServiceCharge, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

				BigDecimal bigTotalSpread = new BigDecimal("" + totalSpread);
				Logger.log("bigTotalSpread : "+bigTotalSpread, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.DEBUG);

				Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalSpread : " + totalSpread, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

				DecimalFormat dfExRate = new DecimalFormat("#.00###");
					
				if(conversionRateInfo[1].equalsIgnoreCase("F"))
				{					
					conversionRate	= Double.parseDouble("" + (dfExRate.format(Double.parseDouble(conversionRateInfo[0]) - totalSpread)));
				}
				else
				{
					conversionRate = Double.parseDouble(conversionRateInfo[0]) - (Double.parseDouble(conversionRateInfo[0]) * totalSpread);
				}

				Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate = " + conversionRate  + " = " + conversionRateInfo[0] + " - ( " + conversionRateInfo[0] + " * " + totalSpread + " ) ", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

				String tempNetConversionRate = conversionRate + "";

				if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > 2){

					tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+3);
				}
				
				conversionRate = Double.parseDouble(tempNetConversionRate);

				Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
				Group grpCntrl 	= new Group();
				ArrayList groupServiceData = new ArrayList<>();
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(groupId);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getGroupServiceList()  ", "ProcessTransactionSTPExecutor.java","ProcessTransactionSTPExecutor", t, Logger.CRITICAL,groupId);
				}
				
				int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0,ferExpiryDays = 0, exRateRoundingOption = 0;
				String liveRate = "N"; 
				
				if(groupServiceData != null && groupServiceData.size() > 0)
				{
					String[] temp1 = (String[])groupServiceData.get(0);
					
					exchnageRateDecimals = Integer.parseInt(temp1[26] == null ? "2" : temp1[26]);
					destAmtDecimals		 = Integer.parseInt(temp1[27] == null ? "0" : temp1[27]);
					sendAmtRoundingOption= Integer.parseInt(temp1[28] == null ? "0" : temp1[28]);
					sendAmtDecimals		 = Integer.parseInt(temp1[29] == null ? "0" : temp1[29]);
					roundingOption  	 = Integer.parseInt(temp1[8] == null ? "0" : temp1[8]);
					liveRate			 = temp1[17] == null ? "N" : temp1[17];
					ferExpiryDays  		 = Integer.parseInt(temp1[6] == null ? "0" : temp1[6]);
					exRateRoundingOption= Integer.parseInt(temp1[38] == null ? "0" : temp1[38]);
				}
				
				boolean isEPpromoActive = false, isERpromoActive = false, isFCpromoActive = false, isFApromoActive = false, isSWpromoActive = false, isFWpromoActive = false, isFDpromoActive = false;
				ArrayList value = (ArrayList) promoBenefitsMap.get(rgtn);
				String EPflatPercFalg = "F", fcflatPercFalg = "F", faflatPercFalg = "F", fdflatPercFalg = "F";
				
				if(value != null && value.size() > 0)
				{
					epPromo = 0.0f; erPromo = 0.0f; fcPromo = 0.0f; faPromo = 0.0f; fdPromo = 0.0f;					
					for(int j=0;j<value.size();j++)
					{
						String [] temp = (String [])value.get(j);
						Logger.log("in map:"+rgtn + " = " + temp[1] + "\t", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
						if(temp[0].equals(rgtn))
						{
							if((temp[3]).equals("EP"))
							{
								isEPpromoActive = true;
								epPromo = epPromo + Float.parseFloat(temp[4]);
								EPflatPercFalg = temp[5];
								Logger.log("in map EP:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4]  + " - " +  temp[5], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("ER"))
							{
								isERpromoActive = true;
								erPromo = erPromo + Float.parseFloat(temp[4]);
								Logger.log("in map ER:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FC"))
							{
								isFCpromoActive = true;
								fcPromo = fcPromo + Float.parseFloat(temp[4]);
								fcflatPercFalg = temp[5];
								Logger.log("in map FC:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4]  + " - " +  temp[5], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FW"))
							{
								isFWpromoActive = true;
								Logger.log("in map FW:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FA"))
							{
								isFApromoActive = true;
								faPromo = faPromo + Float.parseFloat(temp[4]);
								faflatPercFalg = temp[5];
								Logger.log("in map FA:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4]  + " - " +  temp[5], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
							}
							
							if((temp[3]).equals("FD"))
							{
								isFDpromoActive = true;
								fdPromo = fdPromo + Float.parseFloat(temp[4]);
								fdflatPercFalg = temp[5];
								Logger.log("in map FD:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] + " - " +  temp[5] , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("SW"))
							{
								isSWpromoActive = true;
								Logger.log("in map SW:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
							}
						}
					}
				}	

				if(isEPpromoActive)
				{
					if("P".equals(EPflatPercFalg))
						conversionRate = Double.parseDouble(""+conversionRate) +  (Double.parseDouble(""+conversionRate) * epPromo);
					else
						conversionRate = conversionRate + epPromo;					
					

					BigDecimal tempNetConversionRate1 = new BigDecimal(""+conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);
				
					conversionRate = Double.parseDouble("" +tempNetConversionRate1);				

					Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount for epPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate + " epPromo : "+ epPromo, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
				}

				if(isFCpromoActive)
				{
					if("P".equals(fcflatPercFalg))
						totalFee = Double.parseDouble(amount) * Double.parseDouble("" + fcPromo);
					else
						totalFee = fcPromo;

					Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount for fcPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " fcPromo : "+ fcPromo, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
				}

				if(isFWpromoActive)
				{
					totalFee = 0.0d;

					Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount for fwPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
				}

				if(isFApromoActive)
				{
					if("P".equals(faflatPercFalg))
						totalFee = totalFee + (Double.parseDouble(amount)  * Double.parseDouble("" +faPromo));
					else
						totalFee = totalFee + faPromo;

					Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount for faPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
				}
				
				if(isFDpromoActive)
				{
					if("P".equals(fdflatPercFalg))
						totalFee = totalFee - (Double.parseDouble("" +totalFee)  * Double.parseDouble("" +fdPromo));
					else
						totalFee = totalFee - fdPromo;
					
					if(totalFee <= 0)
					{
						totalFee = 0.0d;
					}

					Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount for fdPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
				}
				
				if(isSWpromoActive)
				{
					totalSpread = 0.0d;

					Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount for faPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
				}
				
				

				long amtCalculated = 0;
				double  amtCalculatedYR = 0;

			if(!roundUpFlag)
			{			
				//amtCalculated = Long.parseLong(String.valueOf((Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate)));
				amtCalculatedYR = (Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate);
			}
			else
			{
				amtCalculated = Math.round((Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate)); 
			}	
			
			//Logger.log("amtCalculated 0 : "+ amtCalculatedYR + "totalServiceCharge :"+totalServiceCharge, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
				//Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated = " + amtCalculated + " = (" + amount + " - " + totalFee + " - " + txnInfo[25] + " ) * " + conversionRate, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
				//Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  txnInfo[23] : " + txnInfo[23] + " totalServiceCharge : " + totalServiceCharge, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

			if(txnInfo[23].equals("F")) {
				if(!roundUpFlag)
				{
					//amtCalculated = Long.parseLong(String.valueOf((amtCalculated - totalServiceCharge)));
					amtCalculatedYR = (amtCalculatedYR - totalServiceCharge);
				}
				else
				{
					amtCalculated = Math.round(amtCalculated - totalServiceCharge);
				}
					//Logger.log("amtCalculated 1 : "+ amtCalculatedYR, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);				
			}
				else if(txnInfo[23].equals("P")) {
				if(!roundUpFlag)
				{
					//amtCalculated = Long.parseLong(String.valueOf(amtCalculated - (amtCalculated * totalServiceCharge)));
					amtCalculatedYR = Double.parseDouble(String.valueOf(amtCalculatedYR - (amtCalculatedYR * totalServiceCharge)));
				}
				else
				{
					amtCalculated = Math.round(amtCalculated - (amtCalculated * totalServiceCharge));
				}

				//Logger.log("ProcessTransactionSTPExecutor Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  txnInfo[24] : " + txnInfo[24] + " FIRC : txnInfo[25] : " + txnInfo[25], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
						//Logger.log("amtCalculated 2 : "+ amtCalculatedYR, "payAmountTest.java", "payAmountTest", null, Logger.INFO);				
			}
				if(txnInfo[24].equals("Y"))
				{
					double fircFee = 0.0d;
					fircFee = fircFee + Double.parseDouble(""+txnInfo[25]);
				if(!roundUpFlag)
				{
					//amtCalculated =  Long.parseLong(String.valueOf(amtCalculated - fircFee)); //txnInfo(25)-FIRC Fee
					amtCalculatedYR =  Double.parseDouble(String.valueOf(amtCalculatedYR - fircFee)); //txnInfo(25)-FIRC Fee
				}
				else
				{
					amtCalculated =  Math.round(amtCalculated - fircFee); //txnInfo(25)-FIRC Fee
				}
						//Logger.log("amtCalculated 3 : "+ amtCalculatedYR, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
			}
			
			//Logger.log("amtCalculated 4 : "+ amtCalculatedYR, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
			//Logger.log("payAmountTest Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				//Compute Service Tax
				String servTaxAmt		= "0";
				String eduCessTaxAmt	= "0";
				String highEduCessTaxAmt= "0";
				
				long payAmount = 0;
			Double payAmountYR = 0.0d;
			Double tempPayAmountYR = 0.0d;

				if(txnInfo[34].equals("PAYMENTFDA") || txnInfo[34].equals("FDA"))
				{
				payAmount = (long)(Double.parseDouble(""+txnInfo[12]));
			}
			else
			{
				if(!roundUpFlag)
				{
					tempPayAmountYR = amtCalculatedYR;
				}
				else
				{
					
					payAmount = amtCalculated;
				}
			}

			//Logger.log("payAmountTest Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated + "  payAmount : " + payAmount + " tempPayAmountYR :"+tempPayAmountYR, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

				if(serviceTaxData != null && serviceTaxData.size() > 0)
				{
				//Logger.log("inside serviceTaxData fro rgtn : " + rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

					String [] serviceTaxInfo;
					
					//serviceTaxInfo = getGroupServiceTaxBreakUp(""+amtCalculated);
				
				if(!roundUpFlag)
				{				
					serviceTaxInfo = getGroupServiceTaxBreakUp(""+tempPayAmountYR);
				}
				else
				{
					serviceTaxInfo = getGroupServiceTaxBreakUp(""+payAmount);
				}
					
				//Logger.log("serviceTaxInfo 1 : "+ serviceTaxInfo.length, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					if(serviceTaxInfo != null)
					{
						String servTax = "", eduCess = "", higherEduCess = "", totalEduCess = "",  computedServTax = "", defaultFlatServTax = "", payAmtMinusLowerLimit = "", maxServTaxAllowed = "", lowerLimt = "" ;
						double servTaxD = 0.0d, eduCessD = 0.0d, higherEduCessD = 0.0d, computedServTaxD = 0.0d, defaultFlatServTaxD = 0.0d, payAmtMinusLowerLimitD = 0.0d, maxServTaxAllowedD = 0.0d, lowerLimtD = 0.0d;
						double servTaxAmtD = 0.0d, eduCessAmtD = 0.0d, higherEduCessAmtD = 0.0d, payAmountBeforeTaxD = 0.0d, payAmountD = 0.0d;
						String destPayAmtStr = "", servTaxFlatPercFlag = "", eduCessFlatPercFlag = "", highEduCessFlatPercFlag = "", maxServTaxAllowedApplicable = "", compoundType = "";
						
						if(!roundUpFlag)
						{
							payAmountBeforeTaxD		= Double.parseDouble("" + tempPayAmountYR);
						}
						else
						{
							payAmountBeforeTaxD		= Double.parseDouble("" + payAmount);
						}
						lowerLimt				= serviceTaxInfo[1] == null ? "" :	serviceTaxInfo[1];
						compoundType			= serviceTaxInfo[3] == null ? "" :	serviceTaxInfo[3];
						defaultFlatServTax		= serviceTaxInfo[4] == null ? "" :	serviceTaxInfo[4];
						servTax					= serviceTaxInfo[5] == null ? "" :	serviceTaxInfo[5];
						servTaxFlatPercFlag		= serviceTaxInfo[6] == null ? "" :	serviceTaxInfo[6];
						eduCess					= serviceTaxInfo[7] == null ? "" :	serviceTaxInfo[7];
						eduCessFlatPercFlag		= serviceTaxInfo[8] == null ? "" :	serviceTaxInfo[8];
						higherEduCess			= serviceTaxInfo[9] == null ? "" :	serviceTaxInfo[9];
						highEduCessFlatPercFlag	= serviceTaxInfo[10] == null ? "" :	serviceTaxInfo[10];
						maxServTaxAllowed		= serviceTaxInfo[11] == null ? "" :	serviceTaxInfo[11];
						maxServTaxAllowedApplicable = serviceTaxInfo[12] == null ? "" : serviceTaxInfo[12];

						//Logger.log("inside serviceTaxData fro rgtn : " + rgtn + "\nlowerLimt : "+lowerLimt + "\ncompoundType : "+compoundType + "\ndefaultFlatServTax : "+defaultFlatServTax + "\nservTax : "+servTax + "\nservTaxFlatPercFlag : "+servTaxFlatPercFlag + "\neduCess : "+eduCess + "\neduCessFlatPercFlag : "+eduCessFlatPercFlag + "\nhigherEduCess : "+higherEduCess + "\nhighEduCessFlatPercFlag : "+highEduCessFlatPercFlag + "\nmaxServTaxAllowed : "+maxServTaxAllowed + "\nmaxServTaxAllowedApplicable : "+maxServTaxAllowedApplicable, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);

						defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
						servTaxD			= Double.parseDouble(servTax);
						eduCessD			= Double.parseDouble(eduCess);
						higherEduCessD		= Double.parseDouble(higherEduCess);
						defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
						lowerLimtD			= Double.parseDouble(lowerLimt);

						if(maxServTaxAllowedApplicable.equals("Y"))
							maxServTaxAllowedD = Double.parseDouble(maxServTaxAllowed);

						if(servTaxFlatPercFlag.equals("P") && compoundType.equals("OR"))
						{
							payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
							computedServTaxD		= servTaxD * payAmtMinusLowerLimitD;
							servTaxAmtD				= defaultFlatServTaxD > computedServTaxD ? defaultFlatServTaxD : computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("P") && compoundType.equals("AND"))
						{
							payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
							computedServTaxD		= servTaxD * payAmtMinusLowerLimitD;
							servTaxAmtD				= defaultFlatServTaxD + computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("F") && compoundType.equals("OR"))
						{
							//payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
							computedServTaxD		= servTaxD;
							servTaxAmtD				= defaultFlatServTaxD > computedServTaxD ? defaultFlatServTaxD : computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("F") && compoundType.equals("AND"))
						{
							//payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
							computedServTaxD		= servTaxD;
							servTaxAmtD				= defaultFlatServTaxD + computedServTaxD;
						}

						DecimalFormat df = new DecimalFormat("0.00");

						if(maxServTaxAllowedApplicable.equals("Y"))
							servTaxAmtD = servTaxAmtD > maxServTaxAllowedD ? maxServTaxAllowedD : servTaxAmtD;

						servTaxAmt	= df.format(servTaxAmtD);
						servTaxAmtD	= Double.parseDouble(servTaxAmt);

						if(eduCessFlatPercFlag.equals("P"))
							eduCessAmtD = eduCessD * servTaxAmtD;
						else if(eduCessFlatPercFlag.equals("F"))
							eduCessAmtD = eduCessD;

						eduCessTaxAmt = df.format(eduCessAmtD);
						eduCessAmtD = Double.parseDouble(eduCessTaxAmt);

						if(highEduCessFlatPercFlag.equals("P"))
							higherEduCessAmtD = higherEduCessD * servTaxAmtD;
						else if(highEduCessFlatPercFlag.equals("F"))
							higherEduCessAmtD = higherEduCessD;

						highEduCessTaxAmt = df.format(higherEduCessAmtD);
						higherEduCessAmtD = Double.parseDouble(highEduCessTaxAmt);

						totalEduCess = "" + Math.round(eduCessAmtD + higherEduCessAmtD);
						
					if(!roundUpFlag)
					{	
						payAmountD = payAmountBeforeTaxD - (Double.parseDouble("" + servTaxAmtD) + Double.parseDouble("" + totalEduCess));
						//Logger.log("payAmountD : "+payAmountD, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
						//Logger.log("amtCalculated w4234 : "+ amtCalculatedYR, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
						//payAmount = Long.parseLong(String.valueOf(payAmountD));	
						payAmountYR = payAmountD;	
						//Logger.log("payAmount : "+ payAmountYR, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					}
					else
					{
						payAmountD = payAmountBeforeTaxD - (Double.parseDouble("" + Math.round(servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
						payAmount = Math.round(payAmountD);	
						
					}
					//Logger.log("payAmountTest Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated + " higherEduCessAmtD : " + higherEduCessAmtD + " eduCessAmtD : " + eduCessAmtD +  " totalEduCess : " + totalEduCess + " servTaxAmtD : " + servTaxAmtD + "  payAmount : " + payAmount + " programCode : " + txnInfo[34], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);	
					}
					else
					{
						Logger.log("inside serviceTaxData Slab Range not found for rgtn : " + rgtn +  "  amtCalculated : " + amtCalculated, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					}					
				}
				else
				{
					Logger.log("serviceTaxData not defined for rgtn : " + rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				}
				//End Compute Service Tax
				
				if(isERpromoActive)		// uncomment for ER promo
				{
					payAmountYR += (long) erPromo;

					Logger.log("payAmountTest Maker inside calculateReceivingAmount for erPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate + " erPromo : "+ erPromo + " payAmountYR : "+ payAmountYR, "payAmountTest.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				}
				
				if(!roundUpFlag)
				{
					BigDecimal bigDestAmtCalYR = new BigDecimal("" + amtCalculatedYR);
					//bigDestAmtCalYR = bigDestAmtCalYR.setScale(2,BigDecimal.ROUND_UP);	
					bigDestAmtCalYR = bigDestAmtCalYR.setScale(2,BigDecimal.ROUND_DOWN);	
					//Logger.log("bigDestAmtCalYR((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestAmtCalYR, "ProcessTransactionSTPExecutor.jsp", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					
					calRecvAmtData[0] = bigDestAmtCalYR + "";
				}
				else
				{
					BigDecimal bigDestAmtCalculated = new BigDecimal("" + amtCalculated);
					bigDestAmtCalculated = bigDestAmtCalculated.setScale(2,BigDecimal.ROUND_UP);	
					//Logger.log("bigDestAmtCalculated((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestAmtCalculated, "ProcessTransactionSTPExecutor.jsp", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					
					calRecvAmtData[0] = bigDestAmtCalculated + "";
				}
				calRecvAmtData[1] = conversionRateInfo[0];
				calRecvAmtData[2] = conversionRateInfo[2];
				calRecvAmtData[3] = conversionRateInfo[4];
				//calRecvAmtData[4] = (Double.parseDouble(""+ totalSpread)) + "";
				calRecvAmtData[4] = bigTotalSpread + "";
				calRecvAmtData[5] = conversionRateInfo[1];
				calRecvAmtData[6] = conversionRate + "";			
				calRecvAmtData[7] = servTaxAmt;			
				calRecvAmtData[8] = eduCessTaxAmt;			
				calRecvAmtData[9] = highEduCessTaxAmt;
				
				calRecvAmtData[12] = conversionRateInfo[7];
				calRecvAmtData[13] = conversionRateInfo[8];
				//Logger.log("payAmountYR  pull: "+ payAmountYR, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				if(!roundUpFlag)
				{
					BigDecimal bigDestPayAmtYR = new BigDecimal("" + payAmountYR);
					//bigDestPayAmtYR = bigDestPayAmtYR.setScale(2,BigDecimal.ROUND_UP);	
					bigDestPayAmtYR = bigDestPayAmtYR.setScale(2,BigDecimal.ROUND_DOWN);
					//Logger.log("bigDestPayAmtYR((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestPayAmtYR, "ProcessTransactionSTPExecutor.jsp", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					calRecvAmtData[10] = bigDestPayAmtYR + "";
				}
				else
				{
					BigDecimal bigDestPayAmount = new BigDecimal("" + payAmount);
					bigDestPayAmount = bigDestPayAmount.setScale(2,BigDecimal.ROUND_UP);	
					//Logger.log("bigDestPayAmount((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestPayAmount, "ProcessTransactionSTPExecutor.jsp", "ProcessTransactionSTPExecutor", null, Logger.INFO);
					
					calRecvAmtData[10] = bigDestPayAmount + "";	
				}
				//Logger.log("calRecvAmtData[10] : "+ calRecvAmtData[10], "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				calRecvAmtData[11] = txnInfo[33]; //Merch Spread

				if(txnInfo[34].equals("PAYMENTFDA")  || txnInfo[34].equals("FDA"))
				{
					calRecvAmtData[0]	= txnInfo[12];
					calRecvAmtData[10]	= txnInfo[12];
				}

				txnInfo = null;
			}
		}
		catch (Throwable t) 
		{
			errFlag1 = true;
			Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : compute receiving amount for rgtn : " + rgtn, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
		}
		finally
		{			
			conversionRateInfo = null;
			txnData = null;
		}

		return calRecvAmtData;
	}


	public HashMap<String, String> getIFSCCodeList(String groupId, ArrayList ifscCodeMapTemp, String countryCode)
	{
		HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
		ArrayList result   					= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		if(ifscCodeMapTemp != null && ifscCodeMapTemp.size() > 0)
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
			
			if(null != countryCode && !"".equals(countryCode))
				query.append("	AND	b.countryCode = ?	");
		
			params.add(groupId);
			paramTypes.add(0);
			
			if(null != countryCode && !"".equals(countryCode))
			{
				params.add(countryCode);
				paramTypes.add(0);
			}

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

			try
			{
				Logger.log("query " + query + "\n params : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO, groupId);
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("query " + query + "\n params : " + params + " : " +"Error in getIFSCCodeList", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL, groupId);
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
	


	public ArrayList getTransactionDetails(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		RGUtil rgUtil = new RGUtil();
		
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();	

		query.append(" SELECT							");		
		query.append("		a.rgtn,						"); //0
		query.append("		a.sendGroupId,				");
		query.append("		a.sendUserId,				");	
		query.append("		a.sendLoginId,				");
		query.append("		a.sendRoleId,				");
		query.append("		a.sendCountryCode,			"); //5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		a.sendModeCode,				");

		// query.append("		CONVERT(VARCHAR, a.bookingDate, 106),	"); //10
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,a.bookingDate,106)",groupId) + ", 	");//10
		query.append("		a.sendAmount,				"); 
		query.append("		a.recvAmount,				");

		query.append("		a.conversionRate,			");
		query.append("		a.groupTxnSpread,			");
		query.append("		a.rgTxnSpread,				"); //15
		query.append("		a.totalspread,				");
		query.append("		a.spreadflatPercFlag,		");

		query.append("		a.groupTxnFee,				");
		query.append("		a.custTxnFee,				");
		query.append("		a.feeFlatPercFlag,			"); //20

		query.append("		a.groupServiceCharge,		");
		query.append("		a.custServiceCharge,		");
		query.append("		a.serviceChargeFlatPercFlag,");
		query.append("		a.fircFlag,					");
		query.append("		a.fircFee,					"); //25

		query.append("		a.recvGroupId,				");
		query.append("		a.recvUserId,				");
		query.append("		a.recvLoginId,				");
		query.append("		a.recvRoleId,				");
		query.append("		a.recvNickName,				"); //30

		query.append("		a.recvCountry,				");
		query.append("		a.receiveModeCode,			"); //32
		query.append("		a.merchTxnSpread,			"); //33
		query.append("		a.programCode,				"); //34
		query.append("		a.txnRefNo,					"); //35
		query.append("		b.coverRate,				"); //36

		query.append("		a.agencyId,					"); //37
		query.append("		a.branchid,					"); //38
		query.append("		a.agentId,					"); //39
		query.append("		a.interimCountryCode,		"); //40
		query.append("		a.interimCurrencyCode,		"); //41
		
		query.append("		a.txnSpread1,				"); //42
		query.append("		a.txnSpread2				"); //43

		query.append(" FROM								");
		query.append("		Transactions a LEFT JOIN TransactionDealRate b ON a.rgtn = b.rgtn and a.sendGroupId = b.sendGroupId	");
		query.append(" WHERE							");
		query.append("		a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDetails"+query + " \n  params : " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public String [] getConversionRateDetails(String groupId, String rgtn, String amount, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String sendRoleId) 
	{
	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	
		String [] conversionRateInfo = new String [9];

		double roundAmount	= Math.ceil(Double.parseDouble(""+amount));	
		
		query.append(" SELECT								");  		
		query.append("		conversionRate,					"); //0
		query.append("		groupTxnSpread,					"); 
		query.append("		isGroupSpreadApplicable,		"); 
		query.append("		rgTxnSpread,					"); 
		query.append("		isRGSpreadApplicable,			"); 
		query.append("		totalSpread,					"); //5
		query.append("		flatPercFlag,					"); 
		query.append("		groupConvSpread,				"); 
		query.append("		isGroupConvSpreadApplicable,	");  
		query.append("		rgConvSpread,					"); 
		query.append("		isRGConvSpreadApplicable,		"); //10
		query.append("		totalConvSpread	,				"); //11
		query.append("		txnSpread1,						"); //12
		query.append("		txnSpread2						"); //13
		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate				"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);
		params.add(sendRoleId);
		paramTypes.add(0);

		try
		{			
			//Logger.log("getConversionRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);				

				conversionRateInfo[0]	= temp[0]; //conversionRate				
				conversionRateInfo[1]	= temp[6]; //flatPercFlag
				conversionRateInfo[2]	= temp[7]; //groupConvSpread			
				conversionRateInfo[3]	= temp[8]; //isGroupConvSpreadApplicable
				conversionRateInfo[4]	= temp[9]; //rgConvSpread						
				conversionRateInfo[5]	= temp[10]; //isRGConvSpreadApplicable
				//totalConvSpread			= Float.parseFloat(temp[11]);		
				conversionRateInfo[6]	= temp[11]; //totalConvSpread
				conversionRateInfo[7]	= temp[12]; //txnSpread1
				conversionRateInfo[8]	= temp[13]; //txnSpread2
				
				Logger.log("getConversionRateDetails conversionRateInfo : " + conversionRateInfo, "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getConversionRateDetails GroupCurrencyRate", "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
			result = null;
		}		

		return conversionRateInfo;
	}
	
	public String [] getGroupServiceTaxBreakUp(String amtCalculated) {
		
		double roundAmount	= Math.ceil(Double.parseDouble(""+amtCalculated));	
		String [] serviceTaxInfo = null;
		
		if(serviceTaxData != null && serviceTaxData.size() > 0)
		{
			for(int x=0; x < serviceTaxData.size(); x++)
			{
				String [] temp	= (String [])serviceTaxData.get(x);
				Logger.log("getGroupServiceTaxBreakUp roundAmount : " + roundAmount +  "rangeFrom : " + Double.parseDouble(""+temp[1]) + " range To : " + Double.parseDouble(""+temp[2]), "ProcessTransactionSTPExecutor.java", "ProcessTransactionSTPExecutor", null, Logger.INFO);
				
				if(roundAmount >= Double.parseDouble(""+temp[1]) && roundAmount <=Double.parseDouble(""+temp[2]))
				{
					serviceTaxInfo = new String [13];
					serviceTaxInfo = temp;
					break;
				}
			}
		}

		return serviceTaxInfo;
	}
	
	private int updateTransactionStatus(String rgtnList, String groupId) throws Exception {

		if (rgtnList.split(",").length < 1) {
			throw new IllegalArgumentException("Invalid rgtn List");
		}

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE	Transactions  SET		");
			updQry.append("		processingFlag 	= 'N'		");
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn IN (					");
			updQry.append(" " + rgtnList + "				");
			updQry.append(" 	)							");
			updQry.append("	AND	sendGroupId = ?				");

			params.add(groupId);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

		} catch (Throwable t) {
			Logger.log("Error updating transaction processing flag", "ProcessTransactionSTP.java","ProcessTransactionSTP", t, Logger.CRITICAL, groupId);
			throw new RuntimeException(t);
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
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
			Logger.log("erorr occured at getGroupServiceList() for splitTxnAmt : "+splitTxnAmt, "ProcessTransactionSTP.java","ProcessTransactionSTP", t, Logger.CRITICAL);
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
			Logger.log("lastChar : "+lastChar, "disbRouter.jsp", "disbRouter", null, Logger.INFO);
			if(!Character.isDigit(lastChar))
			{
				//increment the ascii value of char and update it in RGTN value
				int asciiVal = (int)lastChar + 1;
				//Logger.log("ASCII value : "+asciiVal, "disbRouter.jsp", "disbRouter", null, Logger.INFO);
				char toAppend = (char)asciiVal;
				String val = rgtn.substring(0,rgtn.length()-1);
				//Logger.log("value after removing lastChar char : "+val, "disbRouter.jsp", "disbRouter", null, Logger.INFO);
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
			Logger.log("erorr occured at createMessageID() for rgtn : "+rgtn, "disbRouter.jsp", "disbRouter", t, Logger.CRITICAL);
		}
		return result;
	}
	
	public String getActiveMandates(String groupId)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer qry 				= new StringBuffer();
		String mandates					= "";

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

		try
		{
			recordData = repository.getRepositoryItems(qry, params, paramTypes, groupId);

			if(recordData != null && recordData.size() > 0)
			{
				String [] mandateArray = (String[])recordData.get(0);
				mandates = mandateArray[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveMandates", "disbRouter.java", "disbRouter", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getTransactionDtl(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode 				");
		query.append(" FROM								");
		query.append("		Transactions a,				");
		query.append("		TransactionStatusDetails b	");
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND  a.rgtn = ?					");		

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDtl", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
}
