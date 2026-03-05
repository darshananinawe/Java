package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.TransactionReconciliationController;

public class RecoProcessing {

	SQLRepositoryController repository = null;
	public RecoProcessing () {
		repository = new SQLRepositoryController();
	}
	
	boolean errFlag = false;
	String nextAction = "", message = "";
	StringBuilder currentStatus = new StringBuilder();
	TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
	TransactionReconciliationController txnReconCntrl = new TransactionReconciliationController();
	com.api.remitGuru.web.controller.EODController eodCntrl = new com.api.remitGuru.web.controller.EODController();
	ArrayList serviceTaxData = new ArrayList();
	Integrations intgUtil = new Integrations();
	
	public static void main(String[] args) 
	{
		
	}
	
	public HashMap<String,String> adminProcessing(String groupId, String rgtn, String amtArrivedStatus, ArrayList<String> extraData, String strNextAction, String refundFlag)
	{
		String amtResult = "", reconResult = "", dealUtilResult = "", fircoResult = "", initAction = strNextAction, dealRate_I = "";
		HashMap<String,String> recoProcMap = new HashMap<String,String>();
		try
		{
			if(null != rgtn && !"".equals(rgtn))
			{
				ArrayList txnData = new ArrayList();
				try
				{
					txnData = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtn);
				}
				catch(Throwable t)
				{
					errFlag = true;
					Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtn+":", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
				}
				
				if(null != txnData && txnData.size() >0)
				{
					String pepStatus = "", prevStatus = "";
					pepStatus = ((String[])txnData.get(0))[83];
					prevStatus = ((String[])txnData.get(0))[1];
					dealRate_I = ((String[])txnData.get(0))[96];
					
					if(!"".equals(strNextAction)) {
						nextAction = strNextAction;
						message = "";
					} else {
						nextAction = "AMT_ARRIVED";
						message = "";
					}
					
					if("Y".equals(pepStatus)) {
						Logger.log("Amount Arrive Process skipped (pepStatus) for rgtn :"+rgtn+": nextActon :"+nextAction+": errFlag :"+errFlag+": setting nextAction as blank", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
						//nextAction = "";
					}
					
					currentStatus = currentStatus.append("Rgtn Data Found");
					
					if("AMT_ARRIVED".equals(nextAction) || "AMT_ARRIVED_SB".equals(nextAction)) 
					{
						String prevAct = nextAction;
						
						if("IUK".equals(groupId))
						{	
							if("101".equals(prevStatus) || "121".equals(prevStatus) || "105".equals(prevStatus))
							{
								amtResult = amountArrivedProcess(groupId, rgtn, amtArrivedStatus, txnData, extraData, refundFlag);
								
								if("AMT_ARRIVED_SB".equals(prevAct))
								{
									//update txnCollstatus
									int accountingResult = -1;
									ArrayList accTransferData = new ArrayList();
									
									try
									{								
										accTransferData.add(groupId);
										accTransferData.add(rgtn);	//rgtn
										accTransferData.add("SUCCESS");
										accTransferData.add("SB");
										
										accountingResult = updateTxnCollStatus(accTransferData);
									}
									catch(Throwable t)
									{	
										Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL, groupId);
									}
								}
							}
							else
							{
								Logger.log("Can not process this transaction : rgtn " + rgtn + ": prevStatus is " + prevStatus , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							}
							
						}
						else
						{
							amtResult = amountArrivedProcess(groupId, rgtn, amtArrivedStatus, txnData, extraData, refundFlag);
							
							if("AMT_ARRIVED_SB".equals(prevAct))
							{
								//update txnCollstatus
								int accountingResult = -1;
								ArrayList accTransferData = new ArrayList();
								
								try
								{								
									accTransferData.add(groupId);
									accTransferData.add(rgtn);	//rgtn
									accTransferData.add("SUCCESS");
									accTransferData.add("SB");
									
									accountingResult = updateTxnCollStatus(accTransferData);
								}
								catch(Throwable t)
								{	
									Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL, groupId);
								}
							}
						}
					}
					
					Logger.log("Amount Arrive Process result :"+amtResult+": nextActon :"+nextAction+": errFlag :"+errFlag+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
					
					if("TXN_RECON".equals(nextAction))
					{
						reconResult = processTxnRecon(groupId, rgtn, txnData, nextAction);
					}

					if("TXN_RECON_COLLECTION".equals(nextAction))  //recon already done only collection is pending
					{
						reconResult = processTxnRecon(groupId, rgtn, txnData, nextAction);
					}
					Logger.log("Recon Process reconResult :"+reconResult+": nextActon :"+nextAction+": errFlag :"+errFlag+": groupId : " + groupId, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
					
					
					if("DEAL_UTILIZATION".equals(nextAction) && ("ICA".equals(groupId))) // tempo || "IUS".equals(groupId)
						nextAction = "FIRCO";
					
					if("IUS".equals(groupId))
					{
						GroupController grpCntrl 	= new GroupController();
						ArrayList groupServiceData = new ArrayList<>();
						try
						{
							groupServiceData = grpCntrl.getGroupServiceList(groupId);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getGroupServiceList()  ", "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL,groupId);
						}
						
						String dealBookingFlag = "N";
								
						if(groupServiceData != null && groupServiceData.size() > 0)
						{
							String[] temp = (String[])groupServiceData.get(0);
							
							
							dealBookingFlag		 = (temp[20] == null ? "N" : temp[20]);
							
							if("N".equals(dealBookingFlag) && "DEAL_UTILIZATION".equals(nextAction))
							{
								nextAction = "FIRCO";
							}
						}
					}
					
					if("DEAL_UTILIZATION".equals(nextAction))
					{
						dealUtilResult = txnDealUtilizationProcess(groupId, rgtn, txnData);
					}
					
					Logger.log("Deal Utilization Process dealUtilResult :"+dealUtilResult+": nextActon :"+nextAction+": errFlag :"+errFlag+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				
					if("FIRCO".equals(nextAction))
					{
						try
						{
							HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
							FircosoftContinuityWrite fircCntWrite = new FircosoftContinuityWrite();
							rgtnKycStatusMap = fircCntWrite.sendToFircosoft_KYC(groupId, rgtn,"POST");
							Logger.log("Send to Firco Continuty Result :" + rgtnKycStatusMap+": for groupId : "+groupId + " rgtn : " + rgtn, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							
							fircoResult = "Sent";
						}
						catch(Throwable t)
						{
							fircoResult = "Sent Fail";
							Logger.log("Error iSend to Firco Continuty  groupId :"+groupId+" rgtn : " + rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
						}
					}
					
					Logger.log("Firco Continuty Process fircoResult :"+fircoResult+": nextActon :"+nextAction+": errFlag :"+errFlag+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
				else
				{
					Logger.log("No data found for rgtn :"+rgtn+": txnData :"+txnData+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
			}
			else
			{
				Logger.log("Rgtn not provided for admin RecoProcessing :"+rgtn+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while admin RecoProcessing for rgtn :"+rgtn+": currentStatus :"+currentStatus+":", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("Process result :"+amtResult+": nextActon :"+nextAction+": errFlag :"+errFlag+": message :"+message+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
	
		recoProcMap.put("nextAction", nextAction);
		recoProcMap.put("errFlag", errFlag ? "Y" : "N");
		recoProcMap.put("message", message);
		recoProcMap.put("amtResult", amtResult);
		recoProcMap.put("reconResult", reconResult);
		recoProcMap.put("dealUtilResult", dealUtilResult);
		recoProcMap.put("initAction", initAction);
		
		Logger.log("RecoProcess result for grpId :"+groupId+": rgtn :"+rgtn+": recoProcMap :"+recoProcMap+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
		
		return recoProcMap;
	}
	
	/******************amt arrived section starts here *************************************/
	public String amountArrivedProcess(String groupId, String rgtn, String amtArrivedStatus, ArrayList txnData, ArrayList<String> extraData, String refundFlag)
	{
		try
		{
			if(null != txnData && txnData.size() >0)
			{
				String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
						intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "", sendUserId = "", sendLoginId = "", txnRefNo = "";
				String agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "";
				
				String statusCode = "", subStatusCode = "", closeReason = "Payment Not Done", amtArriveCloseSubStatus = "30101";
				String updatedById = "-7", updatedByUlid = "-33", convSendAmount = "";

				int txnCloseResult = -1, resultAmtArrived = -1;
				
				String [] temp	= (String [])txnData.get(0);
				
				roleId 				= temp[59] == null ? "" : temp[59];
				sendUserId 			= temp[53] == null ? "" : temp[53];
				txnRefNo			= temp[35] == null ? "" : temp[35];
				sendCountryCode 	= temp[5] == null ? "" : temp[5];
				sendCurrencyCode 	= temp[6] == null ? "" : temp[6];
				recvCountryCode 	= temp[24] == null ? "" : temp[24];
				recvCurrencyCode 	= temp[25] == null ? "" : temp[25];
				sendAmount 			= temp[7] == null ? "" : temp[7];
				convSendAmount		= temp[87] == null ? "" : temp[87];
				convRate			= temp[57] == null ? "" : temp[57]; //temp[65] == null ? "" : temp[65];
				
				intCountryCode 		= temp[63] == null ? "" : temp[63];
				intCurrencyCode		= temp[64] == null ? "" : temp[64];
				intAmount	 		= temp[56] == null ? "" : temp[56];
				intConvRate 		= temp[96] == null ? "" : temp[96]; //temp[57] == null ? "" : temp[57];
				
				agencyId 			= temp[60] == null ? "" : temp[60];
				branchId 			= temp[61] == null ? "" : temp[61];
				agentId 			= temp[62] == null ? "" : temp[62];
				
				statusCode 			= temp[1] == null ? "" : temp[1];
				subStatusCode		= temp[22] == null ? "" : temp[22];
				
				Logger.log("Started AmountArrive process for groupId :"+groupId+": rgtn :"+rgtn+": amtArrivedStatus :"+ amtArrivedStatus +": statusCode :"+statusCode+": subStatusCode :"+subStatusCode+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				
				if("SUCCESS".equals(amtArrivedStatus))
				{
					if("101".equals(statusCode) || "107".equals(statusCode) || "105".equals(statusCode))
					{
						ArrayList txnAAData = new ArrayList();

						txnAAData.add(updatedById);	//0
						txnAAData.add(groupId);	//1
						txnAAData.add(rgtn);//2		
						txnAAData.add(sendAmount);//3
						txnAAData.add("A");//4
						txnAAData.add("");//5
						txnAAData.add(sendCountryCode);//6

						try
						{
							resultAmtArrived = updateTxnAmtCollectionStatusSTP(txnAAData); //txnReconciliationCntrl
							currentStatus.append(",Amt Arrive Done(S) :");
							Logger.log("after AmtArrived updateTxnReconMaker resultAmtArrived : " + resultAmtArrived + " : " + groupId + " : " +  rgtn, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							
							if(resultAmtArrived > 0)
							{
								message = "Amount Arrived Successful";
								nextAction = "TXN_RECON";
								currentStatus.append("Success");
							}
							else
							{
								errFlag = true;
								message = "Amount Arrived Failed";
								nextAction = "Amount Arrived Failed";
								currentStatus.append("Fail");
								
								//amtArrived = "Y";
								//statusUpdated = "121";
							}
						}
						catch(Throwable t)
						{
							message = "Amount Arrived failed";
							errFlag = true;
							currentStatus.append("Fail");
							Logger.log("Error: AmtArrived Record Not Added. "+ " : " + groupId + " : " +  rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
						}
					}
					else
					{
						errFlag = true;
						message = "Can not process this transaction. This transation is already in process.";
						Logger.log("Can not process this transaction for rgtn " + rgtn + " with status code : " + statusCode, "RecoProcessing.java", "RecoProcessing", null, Logger.CRITICAL, groupId);
					}
				}
				else if("FAIL".equals(amtArrivedStatus)) 
				{
					try
					{
						com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
						p_noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, groupId);
						ArrayList<String> transactionData = new ArrayList<String>();

						transactionData.add(groupId);//0
						transactionData.add(sendUserId);//1
						transactionData.add(sendLoginId);//2 ///being passed empty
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
						transactionData.add(amtArriveCloseSubStatus);//23 subStatusCode
						transactionData.add("Y");//24 sendMail
						transactionData.add(sendUserId);//25
						transactionData.add(p_txnType);//26
						transactionData.add(p_noopDay);//27
						
						if("Y".equals(refundFlag))
							transactionData.add("308");//28   check when GP + manual amount arrived
						
						txnCloseResult  = txnReconCntrl.updateTransactionCancelStatus(transactionData);
					}
					catch(Throwable t)
					{	
						Logger.log("Error while calling updateTransactionCancelStatus", "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("AmtArrive Txn Close txnCloseResult :" + txnCloseResult+":", "RecoProcessing.java","RecoProcessing", null, Logger.INFO, groupId);
					
					//call refund api if it is from GlobalPay
					if("Y".equals(refundFlag))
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
						
						RiskProcessing rpp = new RiskProcessing();
						refundResponse = rpp.refundGlobalPayTxn(refundData);
						
						Logger.log("refundResponse : " + refundResponse + " groupId : " + groupId + "  sendUserId: " + sendUserId + "  rgtn : " + rgtn + " sendAmount : " + sendAmount, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);

						if("S".equals(refundResponse))
						{
							ArrayList quries		= new ArrayList();
							ArrayList<ArrayList<Object>> paramsList    = new ArrayList<ArrayList<Object>>();
							ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
							int insertResult = -1;
							String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
							
							Logger.log("Started Refund process : groupId : " + groupId + "  sendUserId: " + sendUserId + "  rgtn : " + rgtn + " sendAmount : " + sendAmount, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);

							StringBuffer updQry		= new StringBuffer();
							ArrayList<Object> params		= new ArrayList<Object>();
							ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

							updQry.append(" UPDATE  TransactionStatusDetails SET	");
							updQry.append("		refundDate			= " + currentdatetime + ", ");
							updQry.append("		refundBy			= '-7',		");
							updQry.append("		refundUlId			= '-33',	");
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
								Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
								
								if(!errFlag)
								{
									insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);
									
									if(insertResult != -1)
									{
										ArrayList gpayData = new ArrayList();

										try
										{			
											gpayData =  getGPayDetails(groupId,rgtn); //txnQueryCntrl
										}
										catch (Throwable t) 
										{
											Logger.log("Error in gpayData for rgtn : " + rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
											gpayData = null;
										}
										
										if(gpayData != null && gpayData.size() > 0)
										{
											String [] tempGPay	= (String [])gpayData.get(0);
											
											String failReason = tempGPay[2] == null ? "" : tempGPay[2];
													
											Logger.logEvent(groupId,"", "",rgtn, "307", "GP Transaction", failReason);
										}
									}
								}
							}
							catch (Throwable t) 
							{
								errFlag = true;
								Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords" + " : " + groupId + " : " +  rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
								insertResult = -1;
							}	
						}
					}
					//call refund api if it is from GlobalPay					
					
					if(txnCloseResult < 1)
					{
						message = "Error while Tranaction Closed";
						errFlag = true;
					}
					else
					{
						message = "Tranaction Closed";
						nextAction = "Tranaction Closed";
						//statusUpdated = "301";
					}
				}
				else if("HOLD".equals(amtArrivedStatus))
				{
					nextAction = "Tranaction Hold";
					//might require to move to 121
				}
				else
				{
					errFlag = true;
					Logger.log("Got Invalid AmtArrive Status while AmountArrive process for rgtn :"+rgtn+": amtArrivestatus :"+amtArrivedStatus+":", "RecoProcessing.java", "RecoProcessing", null, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("No data found for AmtArrive Process for rgtn :"+rgtn+": txnData :"+txnData+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while processing Amountt Arrival for rgtn :"+rgtn+":", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
		}
		return nextAction;
	}
	

	//need to update it as per amtArrive jsp page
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
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+5)
			{
				int dupResult = -1;
				
				dupResult = getTxnAmtCollectionExist((String)txnData.get(1),(String)txnData.get(x));
				
				if(dupResult == -1)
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
					insQry.append("		amtArrivedDate_tz,		");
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
					insQry.append("	GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? ,  ");//amtArrivedDate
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
					
					//time zone wise date update
					ArrayList countryInfo = new ArrayList();
					CountryController countryCntrl = new CountryController();
					String timeZone_tz = "India Standard Time";
					String SendCountryCode = (String)txnData.get(x+4);
					
					try
					{
						countryInfo = countryCntrl.getCountryDetails(SendCountryCode,(String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(countryInfo != null && countryInfo.size() > 0)
					{
						String [] temp	= (String [])countryInfo.get(0);			 
						timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
						String timeZone_tz_temp = timeZone_tz;
						
						CurrentThreadRequest.set(attributes -> { 
							attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
						});
					}
					
					if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
						timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
					
					params.add(timeZone_tz);
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));
					paramTypes.add(0);
						
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else
				{
					insQry		= new StringBuffer();

					insQry.append(" UPDATE  TxnAmtCollectionStatusDetails SET	");
					insQry.append("		authorizedBy		= ? ,		");
					insQry.append("		authorizedDate		= " + currentdatetime + ", ");
					insQry.append("		amtArrivedDate		= " + currentdatetime + ",	");
					insQry.append("		amtArrivedDate_tz	= GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ?	");
					insQry.append("	WHERE 								");
					insQry.append("		rgtn				= ?			");
					
					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					//time zone wise date update
					ArrayList countryInfo = new ArrayList();
					CountryController countryCntrl = new CountryController();
					String timeZone_tz = "India Standard Time";
					String SendCountryCode = (String)txnData.get(x+4);
					
					try
					{
						countryInfo = countryCntrl.getCountryDetails(SendCountryCode,(String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(countryInfo != null && countryInfo.size() > 0)
					{
						String [] temp	= (String [])countryInfo.get(0);			 
						timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
						String timeZone_tz_temp = timeZone_tz;
						
						CurrentThreadRequest.set(attributes -> { 
							attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
						});
					}
					
					if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
						timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
					
					params.add(timeZone_tz);
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
						
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		statusCode			= '123',	");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + ", ");
				updQry.append("		authorizedBy		= ? ,		");
				updQry.append("		authorizedDate		= " + currentdatetime + ", ");
				updQry.append("		amtArrived			= ? ,		");
				updQry.append("		amtArrivedDate		= " + currentdatetime + "	");
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	recordStatus		= 'A'		");
				updQry.append("	AND	statusCode			in ('101','107','105') ");  // 101 for online and 107 for branch

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x+1));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
				
				insertResult = repository.executeBatch2(quries, paramsList, paramTypesList,(String)txnData.get(1));
				
				if(insertResult > 0 )
				{
					for(int x=dataArrayStart; x < txnData.size(); x = x+5)
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)txnData.get(1)); //Group Id
						eh.setRgtn((String)txnData.get(x));
	
						eh.setEventName("MAIL_TXN_STATUS_123");
						eh.raiseEvent();
	
						eh.setEventName("SMS_TXN_STATUS_123");
						eh.raiseEvent();
					}
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in query updateTxnAmtCollectionStatusSTP", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmtCollectionStatusSTP", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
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
			Logger.log("Error in updateTxnCollStatus", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)statusData.get(0));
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
	
	
	public String checkTxnCollAccountingStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		StringBuffer insQry				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		String collectionLeg1Status	= "N";
		String currentdatetime = SQLRepository.getCurrentDatetime((String)statusData.get(0));
		int insertResult		    = -1;	
		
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
			else
			{
				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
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

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
				params.add((String)statusData.get(1));
				paramTypes.add(0);
				params.add((String)statusData.get(2));
				paramTypes.add(0);
				params.add("A");
				paramTypes.add(0);
				params.add("-7");
				paramTypes.add(0);
				params.add("-7");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				
				try 
				{
					Logger.log("TransactionReconciliation Maker Final insQry : "+ insQry +  ": params : "  + params , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)statusData.get(0));
					
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)statusData.get(0));
					
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTxnCollStatus", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)statusData.get(0));
				}
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)statusData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return collectionLeg1Status;
	}

	/******************amt arrived section ends here *************************************/
	
	/************** transaction reconilatio section starts ********************************/
	
	public String processTxnRecon(String groupId, String rgtn, ArrayList txnData, String nextAction1)
	{
		if(null != txnData && txnData.size() > 0)
		{
			try
			{
				String [] temp	= (String [])txnData.get(0);
				int reconResult = -1;
				String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
						intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",convSendAmount = "",purposeCode = "",
						agencyId = "", branchId = "", agentId = "" , p_txnType = "RF",sendmode = "",programCode ="",
						statusCode = "", subStatusCode = "", sendUserId = "", sendLoginId = "", txnRefNo = "", closeReason = "Payment Not Done",
						amtArriveCloseSubStatus = "30101", sendModeCode = "", mandateType = "", recvMicr = "", feeTxnAmt ="", recvAcctype = "";
				
				roleId 				= temp[59] == null ? "" : temp[59];
				sendUserId 			= temp[53] == null ? "" : temp[53];
				txnRefNo			= temp[35] == null ? "" : temp[35];
				sendCountryCode 	= temp[5] == null ? "" : temp[5];
				sendCurrencyCode 	= temp[6] == null ? "" : temp[6];
				recvCountryCode 	= temp[24] == null ? "" : temp[24];
				recvCurrencyCode 	= temp[25] == null ? "" : temp[25];
				sendAmount 			= temp[7] == null ? "" : temp[7];
				convRate			= temp[65] == null ? "" : temp[65];
				
				intCountryCode 		= temp[63] == null ? "" : temp[63];
				intCurrencyCode		= temp[64] == null ? "" : temp[64];
				intAmount	 		= temp[56] == null ? "" : temp[56];
				intConvRate 		= temp[57] == null ? "" : temp[57];
				
				agencyId 			= temp[60] == null ? "" : temp[60];
				branchId 			= temp[61] == null ? "" : temp[61];
				agentId 			= temp[62] == null ? "" : temp[62];
				
				statusCode 			= temp[1] == null ? "" : temp[1];
				subStatusCode		= temp[22] == null ? "" : temp[22];
				
				sendModeCode		= temp[8] == null ? "" : temp[8];
				mandateType			= temp[54] == null ? "" : temp[54];
				recvMicr			= temp[73] == null ? "" : temp[73];
				feeTxnAmt			= temp[80] == null ? "" : temp[80];
				programCode			= temp[26] == null ? "" : temp[26];
				convSendAmount		= temp[87] == null ? "" : temp[87];
				purposeCode			= temp[93] == null ? "" : temp[93];
				recvAcctype			= temp[19] == null ? "" : temp[19];
				
				
				//if accounting entry is not there the do the entry 
				
				//accounting entry
				ArrayList accEntryStatusData = new ArrayList();
				accEntryStatusData.add(groupId); //groupId
				accEntryStatusData.add(rgtn);	//rgtn
				accEntryStatusData.add(sendAmount);	//sendAmount
				
				String accEntryStatus = "N";
				
				accEntryStatus = checkTxnCollAccountingStatus(accEntryStatusData);
				
				Logger.log("accounting entry status : " + accEntryStatus + " : " + groupId + " : " +  rgtn, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				
				if(accEntryStatus.equals("N"))
				{
					String cdciInterationalStatus = "";
					ArrayList accTransferData = new ArrayList();
					String sourceAccNo = "1111111";  //dummy acc no overwrite in integation
					String recvAccNo = "222222";  //dummy acc no overwrite in integation
						
					try
					{	
						accTransferData.add(sendUserId); //sendUserId
						accTransferData.add(rgtn);	//rgtn
						accTransferData.add(sendAmount);//txnAmt
						accTransferData.add(sendAmount);//authNum
						accTransferData.add(sendCurrencyCode);//currency
						accTransferData.add(txnRefNo);//txnRefNo
						accTransferData.add(feeTxnAmt);//feeTxnAmt
						accTransferData.add(convSendAmount);//feeTxnAmt
						accTransferData.add(sendModeCode);//sendModeCode
						accTransferData.add(programCode);//programCode
						accTransferData.add(purposeCode);//purposeCode
														
						cdciInterationalStatus =  callCDCIIntegrationTransaction(groupId, accTransferData,  sourceAccNo,  recvAccNo);
					}
					catch(Throwable t)
					{	
						Logger.log("Error while calling callCDCIIntegrationTransaction", "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("after AmtArrived callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + groupId + " : " +  rgtn, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
					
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
					}
					catch(Throwable t)
					{	
						Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + groupId + " : " +  rgtn, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
				
				ArrayList txnReconData = new ArrayList();

				txnReconData.add("-7");//0				updated By SYSTEM
				txnReconData.add(groupId);//1
				
				txnReconData.add(sendCountryCode);//2
				txnReconData.add(sendCurrencyCode);//3
				txnReconData.add(sendModeCode);//4
				txnReconData.add(recvCountryCode);//5
				txnReconData.add(recvCurrencyCode);//6
				txnReconData.add("123");//7				from status 152
				txnReconData.add(rgtn);//8		
				txnReconData.add("A");//9		
				txnReconData.add("201");//10			to status
				txnReconData.add(sendAmount);//11
				txnReconData.add(sendUserId);//12	
				txnReconData.add("-7");//13	
				txnReconData.add("2");//14
				txnReconData.add(mandateType);//15
				txnReconData.add(recvMicr);//16
				txnReconData.add(recvAcctype);//17
				txnReconData.add(programCode);//18
				txnReconData.add(convSendAmount);//19

				try
				{
					if("TXN_RECON_COLLECTION".equals(nextAction1))
					{
						message = "Transaction Recon Successful";
						nextAction = "DEAL_UTILIZATION";
						//txnConverted = "Y";
					}
					else
					{
						reconResult = updateTxnReconSTP(txnReconData); //txnReconciliationCntrls
						Logger.log("after 123 updateTxnReconMaker result201 :" + reconResult + ":" + groupId + ":" +  rgtn, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
						
						if(reconResult != -1)
						{
							message = "Transaction Recon Successful";
							nextAction = "DEAL_UTILIZATION";
							//txnConverted = "Y";
						}
					}
				}
				catch(Throwable t)
				{
					message = "Transaction Recon Failed";
					errFlag = true;
					Logger.log("Error: Record Not Added. "+ " : " + groupId + " : " +  rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
				}
				
			}
			catch(Throwable t)
			{
				Logger.log("processTxnRecon Error while reconciling not provided for STP :"+rgtn+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
			}
		}
		else
		{
			Logger.log("processTxnRecon Rgtn not provided for STP :"+rgtn+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
		}
		
		return nextAction;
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
		String recvAcctype							 = (String)txnData.get(17);
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{	
			int updateResult = eodCntrl.FERProgramCodeUpdate_hourly((String)txnData.get(1), (String)txnData.get(8)); //FERProgramCodeUpdate_hourly
			
			if(updateResult > 0)
				programCode = "NORMAL";
			
			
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
				Logger.log("Error in calling getPromoBenefitsData.", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));	
			}
			/* PROMO CODE GET DATA END*/
				
			
			if(programCode.equals("NORMAL"))
			{
				Logger.log("Converted to NORMAL rgtn :" + (String)txnData.get(8), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));	

				//Get the Service Tax Details
				try
				{
					serviceTaxData = getGroupServiceTaxBreakUpDetails((String)txnData.get(1), (String)txnData.get(2), (String)txnData.get(3), (String)txnData.get(5), (String)txnData.get(6)); //Group Id, Send Country Code, Send Currency Code, Recv Country Code, Recv Currency Code
				}
				catch (Throwable t) 
				{
					errFlag = true;
					Logger.log("Error in serviceTaxData :: Service Tax Group Id : " + (String)txnData.get(1) + "   Send Country Code : " + (String)txnData.get(2) + "  Send Currency Code : " +  (String)txnData.get(3) + "  Recv Country Code : " +  (String)txnData.get(5) + " Recv Currency Code : " + (String)txnData.get(6), "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
				}
				//End Get the Service Tax Details
			}

			for(int x=dataArrayStart; x < txnData.size(); x = x+12)
			{
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));	
				
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					Logger.log("inside Status Code 201 for RGTN : " + (String)txnData.get(x), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));				
					
					try
					{
						calRecvAmtData = calculateReceivingAmount((String)txnData.get(0), (String)txnData.get(1), (String)txnData.get(x), (String)txnData.get(x+2), (String)txnData.get(x+3), promoBenefitsMap); //Admin Login Id, Group Id, rgtn, Status Code, Amount, promoBenefitsMap
					}
					catch (Throwable t) 
					{
						errFlag = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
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
			
							Logger.log("ifscCodeMap : " + ifscCodeMap, "RecoProcessing.java","RecoProcessing", null, Logger.INFO,(String)txnData.get(1));

							String isIMPSBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[1];
							
							if(isIMPSBankFlagA.equals("Y"))
								mandateType = "IMPS";
						}					

						Logger.log("mandateType : " + mandateType + " : " + (String)txnData.get(1) + " : " +  (String)txnData.get(x), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("Error while checking Mandate Type", "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL,(String)txnData.get(1));
					}*/
					
					try
					{
						String  splitIMPSFlag = "N", isSameBankFlagA = "", isIMPSBankFlagA = "",splitTxnAmt="", txnRefNumber = (String)txnData.get(x); 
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
									txnArray = classifyPaymentType(mandatesActive, selectedMandate, transferAmountD, isSameBankFlagA, isIMPSBankFlagA, splitIMPSFlag, txnRefNumber, recvAcctype ,splitTxnAmt,(String)txnData.get(1));
									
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

					Logger.log("updateTxnReconMaker : "+ insQry.toString() +  "  \n  params : "  + params , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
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

					Logger.log("updateTxnReconMaker : "+ updQry.toString() +  "  \n  params : "  + params , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
				//}


				//Checker Part
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					String limitApplicableFlag 		= "P";
					GroupRiskLimitController grl = new GroupRiskLimitController();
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
						Logger.log("inside refer friend for RGTN : " + ((String)txnData.get(x)), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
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
							Logger.log("inside 1 : " +((String[])promoDtls.get(0))[0]+ "\t"+((String)txnData.get(x)), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
							
							ArrayList value = (ArrayList) promoBenefitsMap.get((String)txnData.get(x));
							if(value != null && value.size() > 0)
							{
								for(int j=0;j<value.size();j++)
								{
									String [] temp = (String [])value.get(j);
									Logger.log("in map:"+(String)txnData.get(x) + " = " + temp[1] + "\t" + ((String[])promoDtls.get(0))[0], "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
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
								Logger.log("inside 2 "  , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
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
									Logger.log("Error in getCreditPoints", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL , (String)txnData.get(1));
								}
								if(referPointsDtls != null && referPointsDtls.size() > 0)
								{
									Logger.log("inside 3 : " + ((String[])referPointsDtls.get(0))[1], "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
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
								Logger.log("Error in getCreditPoints", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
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
						
						Logger.log("generateTransactionQueries Refer a Friend : " + insQry.toString() + "\nparams : " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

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
							Logger.log(" promoBenefitsAL : " + promoBenefitsAL.size() + "  ---  rgtn : " + ((String)txnData.get(x)), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("Error in promoBenefitsMap", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(promoBenefitsAL != null && promoBenefitsAL.size() > 0)
					{
						for(int i=0; i < promoBenefitsAL.size(); i++)
						{	
							String [] temp	= (String [])promoBenefitsAL.get(i);	
							String lpPromoName = "LP~" + (String)txnData.get(2) + "~" + (String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" + (String)txnData.get(6) ;

							Logger.log(" lpPromoName : " + lpPromoName + " ----- temp[7] : " + temp[7] + "  -----   ((String)txnData.get(1)) : " + ((String)txnData.get(1)) + "   -----  temp[8] : " + temp[8] + "   -----   temp[3] : " + temp[3] , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

							if(temp[7].contains("RAF-"))//promo code
							{		
								Logger.log("in if>>>"+temp[7], "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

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
								// insQry.append("     SELECT TOP 1								");
								if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
									insQry.append(" SELECT						");
								else
									insQry.append(" SELECT TOP 1					");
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
								if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
									insQry.append("  FETCH FIRST 1 rows only   	");
								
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
								
								Logger.log(" ReferrerStatement Refer a Friend Q : " + insQry.toString() + "\n params : " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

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
								
								Logger.log(" LoyaltyPointStatement Loyalty Payment Q INSERT : " + insQry.toString() + "\nparams : " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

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
								
								Logger.log(" LPREEDEM Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
								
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
								
								Logger.log(" LoyaltyPointStatement Loyalty Payment Q :: " + insQry.toString() + "\n params : " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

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
								
								Logger.log("LP_All_Loyalty_Points Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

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
								
								Logger.log(" Reward on Referral Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));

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
				Logger.log("stp Maker errFlag1 : " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnData.get(1));
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnReconMaker", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			errFlag = true;
			Logger.log("Error in updateTxnReconMaker", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnData.get(1));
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
				Logger.log("Error in getPromoBenefitsData", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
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
				Logger.log("query " + query + "\n params : " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("query " + query + "\n params : " + params + " : " +"Error in getIFSCCodeList", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode) {
		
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
			//Logger.log("getGroupServiceTaxBreakUpDetails query : " + query +  "  \n params:  " + params, "GroupServiceTaxBreakUp.java", "GroupServiceTaxBreakUp", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				for(int x=0; x < result.size(); x++)
				{
					String [] temp	= (String [])result.get(x);
					Logger.log("getGroupServiceTaxBreakUpDetails temp : " + temp, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
					
					serviceTaxInfo.add(temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceTaxBreakUpDetails", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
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
		Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
		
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
			errFlag = true;
			Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : getTransactionDetails for rgtn : " + rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
			txnData = null;
		}

		try
		{
			if(txnData != null && txnData.size() > 0)
			{
			//Logger.log("inside if", "payAmountTest.java", "payAmountTest", null, Logger.INFO);

				String [] txnInfo	= (String [])txnData.get(0);

				//if(txnInfo[34].equals("FER") || txnInfo[34].equals("PAYMENTFER") || txnInfo[34].equals("FERSB") || txnInfo[34].equals("FERINST"))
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
					
					conversionRateInfo[7]	= txnInfo[43]; 	//txnspread1
					conversionRateInfo[8]	= txnInfo[44]; 	//txnspread2
				}
				else
				{
					try
					{
						conversionRateInfo = getConversionRateDetails(groupId, rgtn, amount, txnInfo[5], txnInfo[6], txnInfo[7], txnInfo[8], txnInfo[9], txnInfo[34], txnInfo[4], txnInfo[42]); //Amount, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, sendRoleId
					}
					catch (Throwable t) 
					{
						errFlag = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : getConversionRateDetails for rgtn : " + rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
					}	
					
					if(null != txnInfo[36] && !"".equals(txnInfo[36]))
						conversionRateInfo[0]	= txnInfo[36]; 	//conversionRate
				}			
				
				Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + " programCode : " + txnInfo[34] + "  Merchant Spread : " + txnInfo[33] + " Conversion Rate : " + conversionRateInfo[0] + " txnInfo[36] : " + txnInfo[36], "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);

				//if(txnInfo[34].equals("FER") || txnInfo[34].equals("PAYMENTFER") || txnInfo[34].equals("FERSB") || txnInfo[34].equals("FERINST"))
				if(txnInfo[34].startsWith("FER"))	
				{
					totalSpread = Double.parseDouble(conversionRateInfo[6]);
					
					Logger.log("totalSpread FER : "+totalSpread, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
				else
				{
					if(conversionRateInfo[3].equals("Y")) {
						totalSpread = totalSpread + Double.parseDouble(conversionRateInfo[2]);
						Logger.log("totalSpread 3 Y : "+totalSpread, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
					}

					if(conversionRateInfo[5].equals("Y")) {
						totalSpread = totalSpread + Double.parseDouble(conversionRateInfo[4]);
						Logger.log("totalSpread 5 Y : "+totalSpread, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
					}
				}
				
				totalSpread = totalSpread + Double.parseDouble(txnInfo[33]); //Merch Spread	
				Logger.log("totalSpread : "+totalSpread, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				
				if(txnInfo[20].equals("F"))
				{
					totalFee = totalFee + (Double.parseDouble("" + txnInfo[18]) + Double.parseDouble("" +txnInfo[19]));
				}
				else
				{
					totalFee = totalFee + ((Double.parseDouble("" +txnInfo[11])) * (Double.parseDouble("" + txnInfo[18]) + Double.parseDouble("" +txnInfo[19])) * 0.01);
				}

				Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				
				if(!( txnInfo[21].equals("0"))) {
					totalServiceCharge = totalServiceCharge + Double.parseDouble(txnInfo[21]);
				}

				if(!(txnInfo[22].equals("0"))) {
					totalServiceCharge = totalServiceCharge + Double.parseDouble(txnInfo[22]);
				}

				Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalServiceCharge : " + totalServiceCharge, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);

				BigDecimal bigTotalSpread = new BigDecimal("" + totalSpread);
				Logger.log("bigTotalSpread : "+bigTotalSpread, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);

				Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalSpread : " + totalSpread, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);

				GroupController grpCntrl 	= new GroupController();
				ArrayList groupServiceData = new ArrayList<>();
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(groupId);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getGroupServiceList()  ", "RecoProcessing.java","RecoProcessing", t, Logger.CRITICAL,groupId);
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
				
				DecimalFormat dfExRate = new DecimalFormat("#.00###");
					
				if(conversionRateInfo[1].equalsIgnoreCase("F"))
				{					
					conversionRate	= Double.parseDouble("" + (dfExRate.format(Double.parseDouble(conversionRateInfo[0]) - totalSpread)));
				}
				else
				{
					//previous logic without big decimal now added same as groupcurrencyrate
					//conversionRate = Double.parseDouble(conversionRateInfo[0]) - (Double.parseDouble(conversionRateInfo[0]) * totalSpread);
					
					BigDecimal netConversionRate_bd =  new BigDecimal("0");
					BigDecimal conversionRate_bd =  new BigDecimal("" + conversionRateInfo[0]);//.setScale(exchnageRateDecimals, exRateRoundingOption);
					BigDecimal totalSpread_bd =  new BigDecimal(""+ totalSpread);
					
					Logger.log("before calculation conversionRate_bd :"+conversionRate_bd+": totalSpread_bd :"+totalSpread_bd, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO,groupId);
					
					netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd));
					
					conversionRate = Double.parseDouble("" +  netConversionRate_bd);
					
					Logger.log("after : conversionRate :"+conversionRate+"netConversionRate_bd :"+netConversionRate_bd, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO,groupId);
					
				}

				Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate = " + conversionRate  + " = " + conversionRateInfo[0] + " - ( " + conversionRateInfo[0] + " * " + totalSpread + " ) ", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);

				/*String tempNetConversionRate = conversionRate + "";

				if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > 2){

					tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+3);
				}*/
				
				BigDecimal tempNetConversionRate = new BigDecimal(""+conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);
				
				conversionRate = Double.parseDouble("" +tempNetConversionRate);

				Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				
				boolean isEPpromoActive = false, isERpromoActive = false, isFCpromoActive = false, isFApromoActive = false, isSWpromoActive = false, isFWpromoActive = false, isFDpromoActive = false;
				ArrayList value = (ArrayList) promoBenefitsMap.get(rgtn);
				String EPflatPercFalg = "F", fcflatPercFalg = "F", faflatPercFalg = "F", fdflatPercFalg = "F";
				
				if(value != null && value.size() > 0)
				{
					epPromo = 0.0f; erPromo = 0.0f; fcPromo = 0.0f; faPromo = 0.0f; fdPromo = 0.0f;					
					for(int j=0;j<value.size();j++)
					{
						String [] temp = (String [])value.get(j);
						Logger.log("in map:"+rgtn + " = " + temp[1] + "\t", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
						if(temp[0].equals(rgtn))
						{
							if((temp[3]).equals("EP"))
							{
								isEPpromoActive = true;
								epPromo = epPromo + Float.parseFloat(temp[4]);
								EPflatPercFalg = temp[5];
								Logger.log("in map EP:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] + " - " +  temp[5], "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("ER"))
							{
								isERpromoActive = true;
								erPromo = erPromo + Float.parseFloat(temp[4]);
								Logger.log("in map ER:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FC"))
							{
								isFCpromoActive = true;
								fcPromo = fcPromo + Float.parseFloat(temp[4]);
								fcflatPercFalg = temp[5];
								Logger.log("in map FC:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] + " - " +  temp[5], "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FW"))
							{
								isFWpromoActive = true;
								Logger.log("in map FW:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FA"))
							{
								isFApromoActive = true;
								faPromo = faPromo + Float.parseFloat(temp[4]);
								faflatPercFalg = temp[5];
								Logger.log("in map FA:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] + " - " +  temp[5] , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							}
							
							if((temp[3]).equals("FD"))
							{
								isFDpromoActive = true;
								fdPromo = fdPromo + Float.parseFloat(temp[4]);
								fdflatPercFalg = temp[5];
								Logger.log("in map FD:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] + " - " +  temp[5] , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("SW"))
							{
								isSWpromoActive = true;
								Logger.log("in map SW:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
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

					Logger.log("stp Maker inside calculateReceivingAmount for epPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate + " epPromo : "+ epPromo, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}

				if(isFCpromoActive)
				{
					if("P".equals(fcflatPercFalg))
						totalFee = Double.parseDouble(amount) * Double.parseDouble("" + fcPromo);
					else
						totalFee = fcPromo;

					Logger.log("stp Maker inside calculateReceivingAmount for fcPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " fcPromo : "+ fcPromo, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}

				if(isFWpromoActive)
				{
					totalFee = 0.0d;

					Logger.log("stp Maker inside calculateReceivingAmount for fwPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}

				if(isFApromoActive)
				{
					if("P".equals(faflatPercFalg))
						totalFee = totalFee + (Double.parseDouble(amount)  * Double.parseDouble("" +faPromo));
					else
						totalFee = totalFee + faPromo;

					Logger.log("stp Maker inside calculateReceivingAmount for faPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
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

					Logger.log("stp Maker inside calculateReceivingAmount for fdPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
				
				if(isSWpromoActive)
				{
					totalSpread = 0.0d;

					Logger.log("stp Maker inside calculateReceivingAmount for faPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
				
				

				double amtCalculated = 0;
				double  amtCalculatedYR = 0;

			if(!roundUpFlag)
			{			
				//amtCalculated = Long.parseLong(String.valueOf((Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate)));
				amtCalculatedYR = (Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate);
			}
			else
			{
				BigDecimal bigTotalFee = new BigDecimal("" + totalFee);
				bigTotalFee = bigTotalFee.setScale(sendAmtDecimals,sendAmtRoundingOption);	
				totalFee = Double.parseDouble(""+bigTotalFee);
				
				amtCalculated = (Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate); 
			}	
			
			Logger.log("amtCalculated 0 : "+ amtCalculated + " amount : " + amount + " totalFee :" + totalFee + " conversionRate : " + conversionRate + " sendAmtDecimals : " +  sendAmtDecimals + " sendAmtRoundingOption : " + sendAmtRoundingOption, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				
				//Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated = " + amtCalculated + " = (" + amount + " - " + totalFee + " - " + txnInfo[25] + " ) * " + conversionRate, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
				
				//Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  txnInfo[23] : " + txnInfo[23] + " totalServiceCharge : " + totalServiceCharge, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);

			if(txnInfo[23].equals("F")) {
				if(!roundUpFlag)
				{
					//amtCalculated = Long.parseLong(String.valueOf((amtCalculated - totalServiceCharge)));
					amtCalculatedYR = (amtCalculatedYR - totalServiceCharge);
				}
				else
				{
					amtCalculated = (amtCalculated - totalServiceCharge);
				}
					//Logger.log("amtCalculated 1 : "+ amtCalculatedYR, "payAmountTest.java", "payAmountTest", null, Logger.INFO);				
			}
				else if(txnInfo[23].equals("P")) {
				if(!roundUpFlag)
				{
					//amtCalculated = Long.parseLong(String.valueOf(amtCalculated - (amtCalculated * totalServiceCharge)));
					amtCalculatedYR = Double.parseDouble(String.valueOf(amtCalculatedYR - (amtCalculatedYR * totalServiceCharge)));
				}
				else
				{
					amtCalculated = (amtCalculated - (amtCalculated * totalServiceCharge));
				}

				//Logger.log("stp Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  txnInfo[24] : " + txnInfo[24] + " FIRC : txnInfo[25] : " + txnInfo[25], "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
				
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
					amtCalculated =  (amtCalculated - fircFee); //txnInfo(25)-FIRC Fee
				}
						//Logger.log("amtCalculated 3 : "+ amtCalculatedYR, "payAmountTest.java", "payAmountTest", null, Logger.INFO);
			}
			
			//Logger.log("amtCalculated 4 : "+ amtCalculatedYR, "payAmountTest.java", "payAmountTest", null, Logger.INFO);
			//Logger.log("payAmountTest Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated, "payAmountTest.java", "payAmountTest", null, Logger.INFO);
				//Compute Service Tax
				String servTaxAmt		= "0";
				String eduCessTaxAmt	= "0";
				String highEduCessTaxAmt= "0";
				
				double payAmount = 0;
			Double payAmountYR = 0.0d;
			Double tempPayAmountYR = 0.0d;

				if(txnInfo[45].equals("PAYMENTFDA") || txnInfo[45].equals("FDA"))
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

			//Logger.log("payAmountTest Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated + "  payAmount : " + payAmount + " tempPayAmountYR :"+tempPayAmountYR, "payAmountTest.java", "payAmountTest", null, Logger.INFO);

				if(serviceTaxData != null && serviceTaxData.size() > 0)
				{
				//Logger.log("inside serviceTaxData fro rgtn : " + rgtn, "payAmountTest.java", "payAmountTest", null, Logger.INFO);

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
					
				//Logger.log("serviceTaxInfo 1 : "+ serviceTaxInfo.length, "payAmountTest.java", "payAmountTest", null, Logger.INFO);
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

						//Logger.log("inside serviceTaxData fro rgtn : " + rgtn + "\nlowerLimt : "+lowerLimt + "\ncompoundType : "+compoundType + "\ndefaultFlatServTax : "+defaultFlatServTax + "\nservTax : "+servTax + "\nservTaxFlatPercFlag : "+servTaxFlatPercFlag + "\neduCess : "+eduCess + "\neduCessFlatPercFlag : "+eduCessFlatPercFlag + "\nhigherEduCess : "+higherEduCess + "\nhighEduCessFlatPercFlag : "+highEduCessFlatPercFlag + "\nmaxServTaxAllowed : "+maxServTaxAllowed + "\nmaxServTaxAllowedApplicable : "+maxServTaxAllowedApplicable, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);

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
						//Logger.log("payAmountD : "+payAmountD, "payAmountTest.java", "payAmountTest", null, Logger.INFO);
						//Logger.log("amtCalculated w4234 : "+ amtCalculatedYR, "payAmountTest.java", "payAmountTest", null, Logger.INFO);
						//payAmount = Long.parseLong(String.valueOf(payAmountD));	
						payAmountYR = payAmountD;	
						//Logger.log("payAmount : "+ payAmountYR, "payAmountTest.java", "payAmountTest", null, Logger.INFO);
					}
					else
					{
						payAmountD = payAmountBeforeTaxD - (Double.parseDouble("" + Math.round(servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
						payAmount = (payAmountD);	
						
					}
					//Logger.log("payAmountTest Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated + " higherEduCessAmtD : " + higherEduCessAmtD + " eduCessAmtD : " + eduCessAmtD +  " totalEduCess : " + totalEduCess + " servTaxAmtD : " + servTaxAmtD + "  payAmount : " + payAmount + " programCode : " + txnInfo[34], "payAmountTest.java", "payAmountTest", null, Logger.INFO);	
					}
					else
					{
						Logger.log("inside serviceTaxData Slab Range not found for rgtn : " + rgtn +  "  amtCalculated : " + amtCalculated, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
					}					
				}
				else
				{
					Logger.log("serviceTaxData not defined for rgtn : " + rgtn, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
				//End Compute Service Tax
				
				if(isERpromoActive)		// uncomment for ER promo
				{
					payAmountYR += (long) erPromo;

					Logger.log("payAmountTest Maker inside calculateReceivingAmount for erPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate + " erPromo : "+ erPromo + " payAmountYR : "+ payAmountYR, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
				
				if(!roundUpFlag)
				{
					BigDecimal bigDestAmtCalYR = new BigDecimal("" + amtCalculatedYR);
					//bigDestAmtCalYR = bigDestAmtCalYR.setScale(2,BigDecimal.ROUND_UP);	
					bigDestAmtCalYR = bigDestAmtCalYR.setScale(destAmtDecimals,roundingOption);	
					//Logger.log("bigDestAmtCalYR((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestAmtCalYR, "payAmountTest.jsp", "payAmountTest", null, Logger.INFO);
					
					calRecvAmtData[0] = bigDestAmtCalYR + "";
				}
				else
				{
					BigDecimal bigDestAmtCalculated = new BigDecimal("" + amtCalculated);
					bigDestAmtCalculated = bigDestAmtCalculated.setScale(destAmtDecimals,roundingOption);	
					//Logger.log("bigDestAmtCalculated((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestAmtCalculated, "payAmountTest.jsp", "payAmountTest", null, Logger.INFO);
					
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
				
				//Logger.log("payAmountYR  pull: "+ payAmountYR, "payAmountTest.java", "payAmountTest", null, Logger.INFO);
				if(!roundUpFlag)
				{
					BigDecimal bigDestPayAmtYR = new BigDecimal("" + payAmountYR);
					//bigDestPayAmtYR = bigDestPayAmtYR.setScale(2,BigDecimal.ROUND_UP);	
					bigDestPayAmtYR = bigDestPayAmtYR.setScale(destAmtDecimals,roundingOption);
					//Logger.log("bigDestPayAmtYR((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestPayAmtYR, "payAmountTest.jsp", "payAmountTest", null, Logger.INFO);
					calRecvAmtData[10] = bigDestPayAmtYR + "";
				}
				else
				{
					BigDecimal bigDestPayAmount = new BigDecimal("" + payAmount);
					bigDestPayAmount = bigDestPayAmount.setScale(destAmtDecimals,roundingOption);	
					//Logger.log("bigDestPayAmount((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestPayAmount, "payAmountTest.jsp", "payAmountTest", null, Logger.INFO);
					
					calRecvAmtData[10] = bigDestPayAmount + "";	
				}
				//Logger.log("calRecvAmtData[10] : "+ calRecvAmtData[10], "payAmountTest.java", "payAmountTest", null, Logger.INFO);
				calRecvAmtData[11] = txnInfo[33]; //Merch Spread

				if(txnInfo[45].equals("PAYMENTFDA")  || txnInfo[45].equals("FDA"))
				{
					calRecvAmtData[0]	= txnInfo[12];
					calRecvAmtData[10]	= txnInfo[12];
				}
				
				if(txnInfo[45].equals("FDA")  && txnInfo[34].equals("FER")) //to do
				{
					calRecvAmtData[0]	= txnInfo[46];
					calRecvAmtData[10]	= txnInfo[46];
				}
				
				txnInfo = null;
			}
		}
		catch (Throwable t) 
		{
			errFlag = true;
			Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : compute receiving amount for rgtn : " + rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
		}
		finally
		{			
			conversionRateInfo = null;
			txnData = null;
		}

		return calRecvAmtData;
	}
	
	public String [] getConversionRateDetails(String groupId, String rgtn, String amount, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String sendRoleId, String agencyId) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	
		String [] conversionRateInfo = new String [9];

		double roundAmount	= Math.ceil(Double.parseDouble(""+amount));	
		
		query.append(" SELECT								");  		
		query.append("		a.conversionRate,				"); //0
		query.append("		a.groupTxnSpread,				"); 
		query.append("		a.isGroupSpreadApplicable,		"); 
		query.append("		a.rgTxnSpread,					"); 
		query.append("		a.isRGSpreadApplicable,			"); 
		query.append("		a.totalSpread,					"); //5
		query.append("		a.flatPercFlag,					"); 
		query.append("		a.groupConvSpread,				"); 
		query.append("		a.isGroupConvSpreadApplicable,	");  
		query.append("		a.rgConvSpread,					"); 
		query.append("		a.isRGConvSpreadApplicable,		"); //10
		query.append("		a.totalConvSpread,				"); 
		query.append("		a.outwardFlag,					"); //12

		query.append("		e.weightedBaseRate_S_I,			"); //13
		query.append("		e.weightedBaseRate_I_R,			"); //14
		query.append("		e.Rate,							"); //15
		query.append("		e.interimCountryCode,			"); //16
		query.append("		e.interimCurrencyCode,			"); //17
		
		query.append("		f.liverate,						"); //18
		query.append("		f.dealBookingFlag,				"); //19
		query.append("		g.intCountryCode,				"); //20
		query.append("		a.interimSendconvRate,			"); //21
		query.append("		a.interimRecvconvRate,			"); //22
		
		query.append("		a.txnSpread1,					"); //23
		query.append("		a.txnSpread2					"); //24

		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate a 																									");
		query.append(" 			LEFT JOIN GroupServices f ON a.groupId = f.groupId																	");
		query.append(" 			LEFT JOIN GrpCntCurRCntCurICntCur g ON a.groupId = g.groupId AND a.sendCountryCode = g.sendCountryCode AND a.sendCurrencyCode = g.sendCurrencyCode	" + 
				"			AND a.recvCountryCode = g.recvCountryCode AND a.recvCurrencyCode = g.recvCurrencyCode AND g.isActive = 'Y'				");
		query.append(" 			LEFT JOIN (SELECT b.groupId,b.sendCountryCode,b.sendCurrencyCode,b.recvCountryCode,b.recvCurrencyCode,				");
		query.append(" 				b.interimCountryCode,b.interimCurrencyCode,b.weightedBaseRate_S_I,b.weightedBaseRate_I_R,						");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"RATE\"												");
		else
			query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as 'Rate'													");
		
		query.append(" 			 FROM lotPosition b, agencyMaster c, GrpCntCurRCntCurICntCur d, GroupServices s										");
		query.append(" 			 	WHERE b.groupId = ?																								");
		query.append("				AND b.groupID = s.groupId			");
		query.append("				AND s.dealBookingFlag  = 'Y'		");
		query.append(" 			 	AND b.agencyId = ?																								");
		query.append(" 			 	AND b.sendCountryCode = ? AND b.sendCurrencyCode = ?															");
		query.append(" 			 	AND b.recvCountryCode = ? AND b.recvCurrencyCode = ?															");
		query.append(" 			 	AND b.agencyId = c.agencyId																						");
		query.append(" 			 	AND c.isActive ='Y'																								");
		query.append(" 			 	AND b.groupId = c.groupId																						");
		query.append(" 			 	AND b.sendCountryCode = d.sendCountryCode																		");
		query.append(" 			 	AND b.interimCountryCode = d.intCountryCode																		");
		query.append(" 			 	AND b.interimCurrencyCode = d.intCurrencyCode																	");
		query.append(" 			 	AND b.recvCountryCode = d.recvCountryCode																		");
		query.append(" 			 	AND b.recvCurrencyCode = d.recvCurrencyCode																		");
		query.append(" 			 	AND d.isActive = 'Y'																							");
		query.append(" 			 )e ON  a.groupId = e.groupId AND a.sendCountryCode = e.sendCountryCode AND a.sendCurrencyCode = e.sendCurrencyCode	");
		query.append(" 			 	AND a.recvCountryCode = e.recvCountryCode AND a.recvCurrencyCode = e.recvCurrencyCode							");
		query.append(" WHERE 								"); 
		query.append("			?							");
		query.append(" BETWEEN a.rangeFrom AND a.rangeTo	");
		query.append(" AND	a.groupId			= ?			"); 
		query.append(" AND	a.recordStatus		= 'A'		");
		query.append(" AND	a.sendCountryCode	= ?			");
		query.append(" AND	a.sendCurrencyCode	= ?			");
		query.append(" AND	a.recvCountryCode	= ?			");
		query.append(" AND	a.recvCurrencyCode	= ?			");
		query.append(" AND	a.sendModeCode		= ?			");
		query.append(" AND	a.programCode		= ?			");
		query.append(" AND	a.roleId			= ?			");
		query.append(" AND	a.isActive			= 'Y'		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);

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
			Logger.log("getConversionRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{		
				String [] temp	= (String [])result.get(0);
				String marketExchangeRate = temp[0];
				double conversionRate	  = 0.0;
				
				
				//use in case of best rate as per deal
				if("IUK".equals(groupId))
				{
					conversionRate = setMinConversionRate(temp, 2);
				}
				else
				{
					if(null != temp[15] && null != marketExchangeRate)
					{
						if(Double.parseDouble(temp[15]) > Double.parseDouble(marketExchangeRate))
							conversionRate		= Double.parseDouble(marketExchangeRate);
						else
							conversionRate		= Double.parseDouble(temp[15]);
					}
					else if(null != temp[15])
						conversionRate			= Double.parseDouble(temp[15]);
					else if(null != marketExchangeRate)
						conversionRate			= Double.parseDouble(marketExchangeRate);
					else
						conversionRate			= Double.parseDouble(temp[0]);	
				}

				conversionRateInfo[0]	= ""+ conversionRate; //temp[0]; //conversionRate				
				conversionRateInfo[1]	= temp[6]; //flatPercFlag
				conversionRateInfo[2]	= temp[7]; //groupConvSpread			
				conversionRateInfo[3]	= temp[8]; //isGroupConvSpreadApplicable
				conversionRateInfo[4]	= temp[9]; //rgConvSpread						
				conversionRateInfo[5]	= temp[10]; //isRGConvSpreadApplicable
				//totalConvSpread			= Float.parseFloat(temp[11]);		
				conversionRateInfo[6]	= temp[11];
				conversionRateInfo[7]	= temp[23];
				conversionRateInfo[8]	= temp[24];
				
				Logger.log("getConversionRateDetails conversionRateInfo : " + conversionRateInfo[0], "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getConversionRateDetails GroupCurrencyRate", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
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
	
	public double setMinConversionRate(String temp[], int getDecimalValue)
	{
		getDecimalValue = 4;
		//conversionRate
		String liveRateS = "", liveRateI = "", dealRateS = "", dealRateI = "";
		String baseRateS = "", baseRateI = "", baseRate = "";
		
		liveRateS = temp[21];
		liveRateI = temp[22];
		dealRateS = temp[13];
		dealRateI = temp[14];
		
		Logger.log("inside setMinConversionRate liveRateS :"+liveRateS+": liveRateI :"+liveRateI+": dealRateS :"+dealRateS+": dealRateI :"+dealRateI+":",  "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, temp[0]);
		
		if(null == liveRateS || "".equals(liveRateS))
			liveRateS = dealRateS;
		
		if(null == liveRateI || "".equals(liveRateI))
			liveRateI = dealRateI;
		
		if(null != dealRateS && !"".equals(dealRateS))
		{
			BigDecimal s1 = new BigDecimal(liveRateS);
			BigDecimal s2 = new BigDecimal(dealRateS);
			if(s1.compareTo(s2) > 0)
				baseRateS = dealRateS;
			else
				baseRateS = liveRateS;
		}
		else
		{
			baseRateS = liveRateS;
		}
		
		if(null != dealRateI && !"".equals(dealRateI))
		{
			BigDecimal r1 = new BigDecimal(liveRateI);
			BigDecimal r2 = new BigDecimal(dealRateI);
			if(r1.compareTo(r2) > 0)
				baseRateI = dealRateI;
			else
				baseRateI = liveRateI;
		}
		else
		{
			baseRateI = liveRateI;
		}
		
		if(baseRateS.substring(baseRateS.indexOf('.')+1,baseRateS.length()).length() > getDecimalValue){

			baseRateS = baseRateS.substring(0,baseRateS.indexOf('.')+(getDecimalValue+1));
		}
		
		if(baseRateI.substring(baseRateI.indexOf('.')+1,baseRateI.length()).length() > getDecimalValue){

			baseRateI = baseRateI.substring(0,baseRateI.indexOf('.')+(getDecimalValue+1));
		}
		
		BigDecimal sr = new BigDecimal(baseRateS);
		BigDecimal rr = new BigDecimal(baseRateI);
		BigDecimal baseRateBD = sr.multiply(rr);
		//conversionRate = Double.parseDouble(baseRateBD.toString());
		
		return Double.parseDouble(baseRateBD.toString());
	}
	
	public ArrayList getTransactionDetails(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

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

		query.append("		CONVERT(VARCHAR, a.bookingDate, 106),	"); //10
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
		query.append("		a.agencyId,					"); //42
		
		query.append("		a.txnSpread1,				"); //43
		query.append("		a.txnSpread2,				"); //44
		
		query.append("		a.fixedAmountFlag,			"); //45
		query.append("		a.enteredAmount,			"); //46
		query.append("		a.feeType					"); //47
		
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
			//Logger.log("getTransactionDetails"+query + " \n  params : " + params, "RGTransactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public String [] getGroupServiceTaxBreakUp(String amtCalculated) {
		
		double roundAmount	= Math.ceil(Double.parseDouble(""+amtCalculated));	
		String [] serviceTaxInfo = null;
		
		if(serviceTaxData != null && serviceTaxData.size() > 0)
		{
			for(int x=0; x < serviceTaxData.size(); x++)
			{
				String [] temp	= (String [])serviceTaxData.get(x);
				Logger.log("getGroupServiceTaxBreakUp roundAmount : " + roundAmount +  "rangeFrom : " + Double.parseDouble(""+temp[1]) + " range To : " + Double.parseDouble(""+temp[2]), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
				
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
	
	
	/************** transaction reconilatio section starts ********************************/
	
	/************** Deal Utilization section starts ********************************/
	public String txnDealUtilizationProcess(String groupId, String rgtn, ArrayList txnData)
	{
		try
		{
			if(null != txnData && txnData.size() > 0)
			{
				String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
						intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
						agencyId = "", branchId = "", agentId = "" , p_txnType = "TB", p_noopDay = "",
						statusCode = "", subStatusCode = "", sendUserId = "", sendLoginId = "", txnRefNo = "", closeReason = "Payment Not Done",
						amtArriveCloseSubStatus = "30101";
				
				String dealToStatusCode = "";
				
				String [] temp	= (String [])txnData.get(0);
				
				roleId 				= temp[59] == null ? "" : temp[59];
				sendUserId 			= temp[53] == null ? "" : temp[53];
				txnRefNo			= temp[35] == null ? "" : temp[35];
				sendCountryCode 	= temp[5] == null ? "" : temp[5];
				sendCurrencyCode 	= temp[6] == null ? "" : temp[6];
				recvCountryCode 	= temp[24] == null ? "" : temp[24];
				recvCurrencyCode 	= temp[25] == null ? "" : temp[25];
				sendAmount 			= temp[87] == null ? "" : temp[87];//only for Deal calculation
				convRate			= temp[65] == null ? "" : temp[65];
				
				intCountryCode 		= temp[63] == null ? "" : temp[63];
				intCurrencyCode		= temp[64] == null ? "" : temp[64];
				intAmount	 		= temp[56] == null ? "" : temp[56];
				intConvRate 		= temp[57] == null ? "" : temp[57];
				
				agencyId 			= temp[60] == null ? "" : temp[60];
				branchId 			= temp[61] == null ? "" : temp[61];
				agentId 			= temp[62] == null ? "" : temp[62];
				
				statusCode 			= temp[1] == null ? "" : temp[1];
				subStatusCode		= temp[22] == null ? "" : temp[22];
				
				DealBookingUtil dbl = new DealBookingUtil();

				String p_credDealId = "0", p_claimType = "D", p_remarks = "Amount Arrived", 
						p_credenceRate_S = "0", p_credenceRate_I = "0", p_sendInterimCreditFlag = "", interimFlag="Y";
				
				com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
				p_noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, groupId);

				ArrayList resultData = new ArrayList();
				ArrayList<String> bookingData = new ArrayList<String>();
				
				dbl.setGroupId(groupId);
				dbl.setAgencyId(agencyId);
				dbl.setBranchId(branchId);
				dbl.setAgentId(agentId);
				dbl.setUpdatedBy("-7");	//p_updatedBy);
				dbl.setUpdatedByUlid("-33"); //p_updBy_Ulid);
				dbl.setSendCountryCode(sendCountryCode);
				dbl.setSendCurrencyCode(sendCurrencyCode);
				dbl.setInterimCountryCode(intCountryCode);
				dbl.setInterimCurrencyCode(intCurrencyCode);
				dbl.setRecvCountryCode(recvCountryCode);
				dbl.setRecvCurrencyCode(recvCurrencyCode);
				dbl.setTxnType(p_txnType);
				dbl.setClaimType(p_claimType);
				dbl.setRemarks(p_remarks);
				dbl.setSendAmount(sendAmount);
				dbl.setCredenceRate_S(p_credenceRate_S);
				dbl.setCredenceRate_I(p_credenceRate_I);
				dbl.setSendInterimCreditFlag(p_sendInterimCreditFlag);
				dbl.setNoopDay(p_noopDay);
				dbl.setUniqueRefNo(rgtn);
				dbl.setCredDealId(p_credDealId); //credDealId);
				dbl.setIntAmount(intAmount);
				dbl.setInterimFlag(interimFlag);

				
				boolean flag = dbl.bookDeal();
				
				if(flag)
				{
					message = "Deal Utilization Successful";
					nextAction = "FIRCO";//"Transaction Verification";
					dealToStatusCode = "181";
				}
				else
				{
					errFlag = true;
					message = "Deal Utilization Failed";
					nextAction = "Deal Exception queue";
					dealToStatusCode = "182";
				}
				
				int dealTxnStatusUpdRes = -1;
				
				try
				{
					ArrayList txnInfo = new ArrayList();
					txnInfo.add(groupId);
					txnInfo.add(rgtn);
					txnInfo.add(dealToStatusCode);
					txnInfo.add("-7");
					txnInfo.add("-33");
					txnInfo.add("201");//from statusCode
					dealTxnStatusUpdRes = updateDealUtilizationTxnStatus(txnInfo);
				}
				catch(Throwable t)
				{
					Logger.log("Error while updating deal utilization txn status for rgtn :"+rgtn+":" , "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
				}
				
				if(dealTxnStatusUpdRes < 1)
				{
					errFlag = true;
					message = "Deal Utilization Txn Status Update Failed";
					nextAction = "Deal Exception queue";
				}
				
				Logger.log("Update deal utilization txn status for rgtn :"+rgtn+": dealTxnStatusUpdRes :"+dealTxnStatusUpdRes+":" , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while deal utilization for rgtn :"+rgtn+":" , "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
		}
		
		return nextAction;
	}
	
	public int updateDealUtilizationTxnStatus(ArrayList txnInfo)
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
			updQry.append("		   updatedBy	= ? ,		"); 
			updQry.append("		   updatedDate	= " + currentdatetime + ",	");
			updQry.append("		   updatedUlId	= ? ,		");
			updQry.append("		   dealUtilzeDate= " + currentdatetime + "	");
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	");
			updQry.append(" AND statusCode = ?				");
			updQry.append(" AND recordStatus = 'A'			");


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));//toStatusCode
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			params.add((String)txnInfo.get(5));//fromStatusCode
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			Logger.log("updateTransactionStatus : "+ updQry.toString() +  "  \n  params : "  + params , "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, (String)txnInfo.get(0));
			
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)txnInfo.get(0));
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
	
	/************** Deal Utilization section ends ********************************/
	
	
	
	/************** Disbursement Section starts**************************************/
	
	public String txnDisbursementProcess(String groupId, String rgtn, ArrayList txnData)
	{
		
		try
		{
			if(null != txnData && txnData.size() > 0)
			{
				String mandateype = "";
				String disbursementStatus = "";
				
				String [] temp	= (String [])txnData.get(0);
				mandateype 				= temp[54] == null ? "" : temp[54];
				
				if("IFT".equals(mandateype))
				{
					//call ift integration
				}
				else if("IMPS".equals(mandateype))
				{
					
				}
				else if("NEFT".equals(mandateype))
				{
					
				}
				else
				{
					Logger.log("Invalid mandateType :"+mandateype+": for rgtn :"+rgtn+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
				}
				
				if("S".equals(disbursementStatus))
				{
					//update disbursement status
				}
						
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while disbursement process for rgtn :"+rgtn+":", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
		}
		
		return nextAction;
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
			
			Logger.log("Sending data to CDCI_INT fundtransfer :"+accTransferData+":", "RecoProcessing.java", "RecoProcessing", null, Logger.INFO, groupId);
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
			Logger.log("Error in callCDCIIntegrationTransaction CDCI_INT", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
		}
		
		result = apiResult+"~"+apiErrCode;
		
		return result;
	}
	
	public ArrayList classifyPaymentType(String mandatesActive, String selectedMandate, Double transferAmountD, String isSameBankFlagA, String isIMPSBankFlagA, String splitIMPSFlag, String txnRefNumber, String recvAccType ,String splitTxnAmt ,String groupId) {
		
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
			Logger.log("erorr occured at getGroupServiceList() for splitTxnAmt : "+splitTxnAmt, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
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
			Logger.log("lastChar : "+lastChar, "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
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
			Logger.log("erorr occured at createMessageID() for rgtn : "+rgtn, "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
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
			Logger.log("Error in getActiveMandates", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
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
	
	public void impsIntegrationProcess()
	{
		
	}
	
	public int getTxnAmtCollectionExist(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		int recordResult = -1;
		
		query.append(" SELECT rgtn from TxnAmtCollectionStatusDetails where rgtn = ? ");		
		
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(null != result && result.size() >0)
			{
				recordResult = 1;
			}
			else
			{
				recordResult = -1;
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnAmtCollectionExist", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return recordResult;
	}
	
	public ArrayList getGPayDetails(String groupId,String rgtn)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append(" SELECT					");
		} else {
			query.append(" SELECT TOP 1				");
		} 
		query.append("		respResult,				");
		query.append("		avsPostcodeResult	,	");
		query.append("		failReason	,			");
		query.append("		cardName				");
		query.append(" FROM							");
		query.append("		GlobalPayReqResDtls		");
		query.append("	WHERE rgtn = ?				");
		query.append("	ORDER BY createdDate DESC 	");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("  FETCH FIRST 1 rows only  ");
		}

		params.add(rgtn); 
		paramTypes.add(0); 
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log(" getGPayDetails query :"+query + "\n params :" +params+ "\n result :" +result.size(), "RecoProcessing.java", "RecoProcessing", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRejectionDetails", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	/************** Disbursement Section ends**************************************/
	
}
