package com.api.remitGuru.component.domain;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.DailyUniqueRandomNo;
import com.api.remitGuru.component.util.DisbursementPartnerProcessingDaemon;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Integrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MatchKeywordForCompliance;
import com.api.remitGuru.component.util.ProcessTransactionSBDaemon;
import com.api.remitGuru.component.util.PromoDataObj;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RecoProcessing;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon;
import com.api.remitGuru.webapi.service.DisbPartnerService;


public class TransactionProcessor {	
	
	private String  rgtn = "0";
	
	// TXNERR1001 = "Error in RGTN Generation."
	private String  txnErrCode = "";   //Tranasction Error Code starts from 1001 eg : TXNERR1001
	private String  txnErrMsg = "";
	private HashMap txnErrParam = new HashMap();

	ArrayList txnQuries							 = new ArrayList();
	ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
	ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();

	String [] receiverDtl = null; // holds receiver details
	
	SQLRepository repository;
	
	public TransactionProcessor(){

		repository = new SQLRepository();
	}

	public TransactionDataObj processTransaction(TransactionDataObj txnObj) {
		
		RGSequence rgSeq = new RGSequence();
		rgtn = rgSeq.generateRGTN(txnObj.getSendGroupId(), txnObj.getSendUserId(), txnObj.getSendLoginId());
		
		
		
		rgSeq = null;

		txnObj.setTxnRefNumber(null);
		txnObj.setRgtn(rgtn);
		
		if(rgtn != null && !rgtn.equals("0"))
		{	
			int insertResult= -1;		
			
			ArrayList recvDtl  = new ArrayList();
			ArrayList recvInfo = new ArrayList();
			
			try
			{
				recvInfo.add(txnObj.getRecvGroupId());
				recvInfo.add(txnObj.getRecvUserId());
				recvInfo.add(txnObj.getRecvLoginId());
				recvInfo.add(txnObj.getRecvNickName());
				
				Receiver receiver = new Receiver();
				
				recvDtl = receiver.getReceiverOrMerchantDetails(recvInfo);
			
				if(recvDtl != null && recvDtl.size() > 0)
				{
					receiverDtl = (String [])recvDtl.get(0);
				}
				
				receiver = null;
				recvInfo = null;
			}
			catch(Throwable t)
			{
				txnErrCode = "TXNERR1002";
				txnErrMsg = "Receiver Details Not Found.";

				Logger.log("Error in processTransaction getReceiverDetails for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvGroupId() + ", " + txnObj.getRecvLoginId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, txnObj.getSendGroupId());
			}
			
			Logger.log("getExpiredCorporateDocument txnObj.getSendUserId() : " + txnObj.getSendGroupId() + "\ntxnObj.getSendRoleType() : " + txnObj.getSendRoleType()
			+"\ntxnObj.getSendLoginId() :" +txnObj.getSendLoginId() +"\ntxnObj.getSendUserId() : " + txnObj.getSendUserId(),
			"TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
			
			
			
			TransactionQueries txnQueryObj = new TransactionQueries();
			RGUser rgUserObj = new RGUser();
			boolean isTransactionAllowed = true;
			
			String sendCustomerType = "";
			
			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
			{
				boolean CORP_CUST_FLAG = false, CORP_OWNER_FLAG = false, CORP_AUTHORIZE_FLAG = false, CORP_REPRESENTATIVE_FLAG = false;
				

				try
				{
					ArrayList<String[]> senderData = new ArrayList<String[]>();
					
					senderData  = rgUserObj.getSenderDetails(txnObj.getSendGroupId(), txnObj.getSendLoginId(),txnObj.getSendUserId());
					Logger.log("senderData size : " + senderData.size(), "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					
					if(senderData != null && senderData.size() > 0)
					{
						String [] temp	= (String [])senderData.get(0);	
						sendCustomerType = temp[110] == null ? "" : temp[110];
						Logger.log("sendCustomerType : " + sendCustomerType, "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					}
				}
				catch(Throwable t)
				{	
					Logger.log("Error in getSenderDetails()", "TransactionProcessor.java","Transaction", t, Logger.CRITICAL, txnObj.getSendGroupId());
				}
				
				if("CORPORATE".equals(sendCustomerType)) {
					ArrayList<String[]> getExpiredCorporateDocument = new ArrayList<String[]>();
				
					getExpiredCorporateDocument = txnQueryObj.expiredCorporateDocument(txnObj.getSendUserId(), txnObj.getSendGroupId());
				
					for(int expiredCount = 0; expiredCount < getExpiredCorporateDocument.size(); expiredCount++) {
					
						String[] tempExpiredDoc = (String[])getExpiredCorporateDocument.get(expiredCount);
					
						if("CORP_CUST".equalsIgnoreCase(tempExpiredDoc[0])) {
							CORP_CUST_FLAG = true;
						} else if("CORP_OWNER".equalsIgnoreCase(tempExpiredDoc[0])) {
							CORP_OWNER_FLAG = true;
						} else if("CORP_AUTHORIZE".equalsIgnoreCase(tempExpiredDoc[0])) {
							CORP_AUTHORIZE_FLAG = true;
						} else if("CORP_REPRESENTATIVE".equalsIgnoreCase(tempExpiredDoc[0])) {
							CORP_REPRESENTATIVE_FLAG = true;
						}						
					}
					
					try
					{
						CORP_CUST_FLAG = txnQueryObj.isTradeLiscnseSenderDocAvailable(txnObj.getSendUserId(), txnObj.getSendGroupId());
					}
					catch (Exception e)
					{
						CORP_CUST_FLAG = false;
						Logger.log("Error while getting trade document for CORP_CUST_FLAG : "+CORP_CUST_FLAG+" :: userid : "+txnObj.getSendUserId(), "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					}
					
					if("ALN".equals(txnObj.getSendGroupId())){
				    Logger.log("160 agencyId :"+txnObj.getRecvAgencyId()+"\n processingPartner :"+txnObj.getProcessingPartner()+
							"\n InterimConversionRate :"+txnObj.getInterimConversionRate()+"\n BackendChargeOn :"+txnObj.getBackendChargesOn(), 
							"TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					}
					
					Logger.log("\n 172 getExpiredCorporateDocument txnObj.getSendUserId() : " + txnObj.getSendGroupId() + "\ntxnObj.getSendRoleType() : " + txnObj.getSendRoleType()
					+ "\ngetExpiredCorporateDocument size : " + getExpiredCorporateDocument.size() + "\nCORP_CUST_FLAG : " + CORP_CUST_FLAG
					+ "\nCORP_OWNER_FLAG : " + CORP_OWNER_FLAG + "\nCORP_AUTHORIZE_FLAG : " + CORP_AUTHORIZE_FLAG + "\nCORP_REPRESENTATIVE_FLAG : " + CORP_REPRESENTATIVE_FLAG
					+ "\nisTransactionAllowed : " + isTransactionAllowed + " TxnType: " + txnObj.getTxnType() , "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
				
					if("OneTxnPage".equalsIgnoreCase(txnObj.getTxnType()) && CORP_CUST_FLAG) {
						isTransactionAllowed = true;
						Logger.log("\n 179 Inside If of Expired Corporate Document : generateTransactionQueries() method Called", "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					}else if(CORP_CUST_FLAG && CORP_OWNER_FLAG && CORP_AUTHORIZE_FLAG && CORP_REPRESENTATIVE_FLAG) {
						isTransactionAllowed = true;
						Logger.log("Inside If of Expired Corporate Document : generateTransactionQueries() method Called", "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					} else {
						isTransactionAllowed = false;
						Logger.log("Inside Else of Expired Corporate Document : isTransactionAllowed : " + isTransactionAllowed,
								"TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					}
				}/* else {
					if("ALN".equals(txnObj.getSendGroupId())){
					Logger.log("179 agencyId :"+txnObj.getRecvAgencyId()+"\n processingPartner :"+txnObj.getProcessingPartner()+
							"\n InterimConversionRate :"+txnObj.getInterimConversionRate()+"\n BackendChargeOn :"+txnObj.getBackendChargesOn(), 
							"TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					}*/
				//To fetch User Role Details
				RGUserController usrCntrl = new RGUserController();
				ArrayList getRoleId = new ArrayList<>();		
				try
				{
					getRoleId = usrCntrl.getUserRoleDetails(txnObj.getSendGroupId(), txnObj.getSendUserId());
					Logger.log("\n 8278  exRateReqDto.getUserId() : " + txnObj.getSendUserId() + " getRoleId.size(): "+ getRoleId.size() , "Transactions.java", "Transactions", null, Logger.INFO, txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log( "4003 Error in getUserRoleDetails()  ", "API_Transactions.java","Transactions", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}
				String roleName = "";
				if(getRoleId!=null && getRoleId.size()>0)
				{
					String [] temp	= (String [])getRoleId.get(0);
					roleName	= temp[2]==null?"":temp[2];
				}
				Logger.log("isTransactionAllowed :"+isTransactionAllowed+" :: before null check txnObj.getInterimConversionRate() : "+ txnObj.getInterimConversionRate() , "Transactions.java", "Transactions_ALN_"+txnObj.getChannelId(), null, Logger.INFO, txnObj.getSendGroupId());

				//txnObj.setInterimConversionRate(""); //for testing purpose making it null
				
					if(isTransactionAllowed)
					{
						if(txnObj.getProcessingPartner() == null || "".equals(txnObj.getProcessingPartner()) || "null".equals(txnObj.getProcessingPartner()))
						{
							txnObj.setProcessingPartner(txnObj.getRecvAgencyId());
						}

						if(txnObj.getInterimConversionRate() == null || "".equals(txnObj.getInterimConversionRate()) || "null".equals(txnObj.getInterimConversionRate()))
						{							
							/*String usdConversionSendAmt="",usdConversionRate="",res="";
							ArrayList<String> getExchangeRateData = new ArrayList<>();
							getExchangeRateData.add(txnObj.getSendGroupId());
							getExchangeRateData.add(txnObj.getSendUserId());
							getExchangeRateData.add(txnObj.getSendCurrencyCode()); // getSourceCurrency
							getExchangeRateData.add(txnObj.getRecvCurrencyCode()); // getDestinationCurrency
							getExchangeRateData.add(txnObj.getConvSendAmount()); // getDestinationCurrency*/
							
							String usdConversionSendAmt="",usdConversionRate="",res="";
							ArrayList<String> getExchangeRateData = new ArrayList<>();
							getExchangeRateData.add((txnObj.getSendGroupId() == null) ? "" : txnObj.getSendGroupId());
							getExchangeRateData.add((txnObj.getSendUserId() == null) ? "" : txnObj.getSendUserId());
							getExchangeRateData.add((txnObj.getSendCurrencyCode() == null || txnObj.getSendCurrencyCode().trim().isEmpty()) ? "" : txnObj.getSendCurrencyCode().trim());
							getExchangeRateData.add((txnObj.getRecvCurrencyCode() == null || txnObj.getRecvCurrencyCode().trim().isEmpty()) ? "" : txnObj.getRecvCurrencyCode().trim());
							getExchangeRateData.add((txnObj.getConvSendAmount() == null) ? "" : txnObj.getConvSendAmount());
							getExchangeRateData.add((txnObj.getTxnAmtPayable() == null) ? "" : txnObj.getTxnAmtPayable());
							getExchangeRateData.add((txnObj.getEnteredAmtCurrency() == null || txnObj.getEnteredAmtCurrency().trim().isEmpty()) ? "" : txnObj.getEnteredAmtCurrency().trim());
							getExchangeRateData.add((txnObj.getSendCountryCode() == null || txnObj.getSendCountryCode().trim().isEmpty()) ? "" : txnObj.getSendCountryCode().trim());
							getExchangeRateData.add((txnObj.getRecvCountryCode() == null || txnObj.getRecvCountryCode().trim().isEmpty()) ? "" : txnObj.getRecvCountryCode().trim());
							getExchangeRateData.add((txnObj.getSenderType() == null || txnObj.getSenderType().trim().isEmpty()) ? roleName : txnObj.getSenderType().trim());
							getExchangeRateData.add((txnObj.getReceiveModeCode() == null || txnObj.getReceiveModeCode().trim().isEmpty()) ? "" : txnObj.getReceiveModeCode().trim());
							getExchangeRateData.add((txnObj.getProcessingPartner() == null || txnObj.getProcessingPartner().trim().isEmpty()) ? "" : txnObj.getProcessingPartner().trim());

							try {
								Logger.log("\n 208 getUSDCurrencyRate() ::getExchangeRateData:  " + getExchangeRateData, "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());

								GroupCurrencyRate grpCurrRt = new GroupCurrencyRate();
								ArrayList alResultLst = new ArrayList();

								//res = exchRat.getUSDCurrencyRate(getExchangeRateData);
								alResultLst = grpCurrRt.getCustomerRateInUSD(getExchangeRateData);
															
								if(alResultLst != null && alResultLst.size() > 0)
								{
									String [] temp	= (String [])alResultLst.get(0);	
									res = ((temp[1]==null && temp[1].trim().isEmpty()) ? "0" : temp[1]);
									Logger.log("recv currency rate : "+ res, "Api_Transactions.java", "Transactions", null, Logger.INFO, txnObj.getSendGroupId());								
								}
								
								txnObj.setInterimConversionRate(res); 
								
							} catch (Throwable t) {
								Logger.log("\n 217 4003 Error in getUSDCurrencyRate()  ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, txnObj.getSendGroupId());
							}
							
							
						}

						Logger.log("*txnCntrl : limitSendAmount :"+txnObj.getLimitSendAmount()+"::  getLimitConversionRate :"+txnObj.getLimitConversionRate()+" intrmConvrRate : "+txnObj.getInterimConversionRate()+" limitcountrycode :"+txnObj.getLimitCountryCode(), "API_Transactions.java", "Transactions_ALN_"+txnObj.getChannelId(), null, Logger.INFO,txnObj.getSendGroupId());

						generateTransactionQueries(txnObj);
					}
				
			} else {				
				generateTransactionQueries(txnObj);
			}
			
			try 
			{
				if(txnQuries != null)
				{
					Logger.log("Before executeBatch in  processTransaction : " + txnQuries + "\nparamsList : " + paramsList + "\nparamTypesList : " + paramTypesList, "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
	
					if ("ALN".equals(txnObj.getSendGroupId())) {
						try {
							
							insertResult = repository.executeBatch(txnQuries, paramsList, paramTypesList, txnObj.getSendGroupId());
							
						} catch (SQLException sqle) {
							txnErrCode = "TXNERR1006";
							txnErrMsg = "Technical issue, please retry sending the transaction.";
							Logger.log("Exception occured in Fianal executeBatch. ", "TransactionProcessor.java", "Transaction", sqle, Logger.CRITICAL, txnObj.getSendGroupId());
							insertResult = -1;
						}
						catch (Exception e) {
							txnErrCode = "TXNERR1003";
							txnErrMsg = "Error in executeBatch.";

							Logger.log("Error in processTransaction for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getAchAccId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + "]", "TransactionProcessor.java", "Transaction", e, Logger.CRITICAL, txnObj.getSendGroupId());
							insertResult = -1;	
						} 

					} else {
						
						insertResult = repository.executeBatch(txnQuries, paramsList, paramTypesList, txnObj.getSendGroupId());
						
					}
					
				}
			}
			catch (Throwable t) 
			{
				txnErrCode = "TXNERR1003";
				txnErrMsg = "Error in executeBatch.";

				Logger.log("Error in processTransaction for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getAchAccId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, txnObj.getSendGroupId());
				insertResult = -1;				
			}
			finally
			{
				txnQuries = null;
				paramsList = null;
				paramTypesList = null;
			}
			
			Logger.log("After executeBatch in processTransaction : " + insertResult + " isTransactionAllowed :"+isTransactionAllowed, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
			
			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()) && !isTransactionAllowed) {
				txnErrCode = "TXNERR4005";
				//txnErrMsg = "Sender Corporate Document is Expired";
				txnErrMsg = "Corporate Trade License not available. Please provide a valid Trade License."; //asked by suraj AC-1738
				txnObj.setRgtn("0");
				txnObj.setTxnRefNumber("0");
			}else if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()) && !txnErrCode.equals("")) {
				txnObj.setTxnErrCode(txnErrCode);
				txnObj.setTxnErrMsg(txnErrMsg);
				txnObj.setTxnErrParam(txnErrParam);	
				txnObj.setRgtn("0");
				txnObj.setTxnRefNumber("0");
			} else if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()) && insertResult < 0) {
				txnErrCode = "TXNERR1006";
				txnErrMsg = "Technical issue, please retry sending the transaction.";
				txnObj.setRgtn("0");
				txnObj.setTxnRefNumber("0");
			} else if(insertResult < 0) {
				txnErrCode = "TXNERR1003";
				txnErrMsg = "Error in executeBatch.";
				txnObj.setRgtn("0");
				txnObj.setTxnRefNumber("0");
			}
			else 
			{
				
				if("OB".equals(txnObj.getSendGroupId()))
				{
					try
					{
						Logger.log("Before calling processTxnForDisbursement : for RGTN - " + rgtn, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());

						DisbPartnerService disbPartSrv = new DisbPartnerService();
						boolean isDisbPoc = false;
						ArrayList alData = new ArrayList();
						alData.add(txnObj.getSendGroupId());
						alData.add(rgtn);
						isDisbPoc = disbPartSrv.processTxnForDisbursement(alData);
						
						if(!isDisbPoc)
						{
							txnErrCode = "TXNERR4007";
							txnErrMsg = "Error in transaction processing at disbursement.";
							txnErrParam.put("rgtn", rgtn);
						}
					}
					catch(Throwable e)
					{
						txnErrCode = "TXNERR4008";
						txnErrMsg = "Error in transaction processing.";
						txnErrParam.put("rgtn", rgtn);
					}
				}
				
				if("FERSB".equals(txnObj.getProgramCode()) && !("SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId())))
				{
					ProcessTransactionSBDaemon ptSB =  new ProcessTransactionSBDaemon ();
					//call CDCI_INT_TRANSACTION api
					//accounting entry
					ArrayList accEntryStatusData = new ArrayList();
					accEntryStatusData.add(txnObj.getSendGroupId()); //groupId
					accEntryStatusData.add(rgtn);	//rgtn
					accEntryStatusData.add(txnObj.getTransactionAmount());	//rgtn
					accEntryStatusData.add("-7");	//rgtn
					accEntryStatusData.add("A");	//rgtn
					accEntryStatusData.add("");	//rgtn
					
					String accEntryStatus = "N";
					String cdciInterationalStatus = "";
					ArrayList accTransferData = new ArrayList();
					String collStatus = "FAIL";
					int updTxn = -1;
					
					accEntryStatus = ptSB.checkTxnCollAccountingStatus(accEntryStatusData);
					
					Logger.log("accounting entry status : " + accEntryStatus + " : " + txnObj.getSendGroupId() + " : " +  rgtn, "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
					
					if(accEntryStatus.equals("N"))
					{		
						try
						{	
							TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
							ArrayList purposeData = new ArrayList();
							String purposeCode = "";
							
							try
							{
								purposeData = txnQueryCntrl.getTransactionPurpose(txnObj.getSendGroupId(), rgtn);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: getTransactionPurpose Could Not Get Records for rgtn : " + txnObj.getSendGroupId(), "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", t, Logger.CRITICAL,txnObj.getSendGroupId());
							}
				
							if(purposeData != null && purposeData.size() > 0)
							{
								String [] temp	= (String []) purposeData.get(0);
								purposeCode  = temp[0] == null ? "" :  temp[0];
							}
							
							accTransferData.add(txnObj.getSendUserId()); //sendUserId
							accTransferData.add(rgtn);	//rgtn
							accTransferData.add(txnObj.getTransactionAmount());//txnAmt
							accTransferData.add(txnObj.getTransactionAmount());//authNum
							accTransferData.add(txnObj.getSendCurrencyCode());//currency
							accTransferData.add(txnObj.getTxnRefNumber());//txnRefNo
							accTransferData.add(txnObj.getTotalFee());//feeTxnAmt
							accTransferData.add(txnObj.getConvSendAmount());//convSendAmount
							accTransferData.add(txnObj.getSendModeCode());//sendModeCode
							accTransferData.add(txnObj.getProgramCode());//programCode
							accTransferData.add(purposeCode);//purposeCode
							
							String achAccNo =  RGUtil.decryptRowData(txnObj.getAchAccountNo());
															
							cdciInterationalStatus =  callCDCIIntegrationTransaction(txnObj.getSendGroupId(), accTransferData,  achAccNo,  "");
							
							Logger.log(" 1st cdciInterationalStatus : "+ cdciInterationalStatus +" for groupid :"+ txnObj.getSendGroupId() + " : " + accTransferData, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
						}
						catch(Throwable t)
						{	
							Logger.log("Error while calling callCDCIIntegrationTransaction", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL, txnObj.getSendGroupId());
						}
						
						collStatus = cdciInterationalStatus.split("~")[0];
						
						Logger.log(" 1st collStatus : "+ collStatus +" for groupid :"+ txnObj.getSendGroupId() + " :rgtn: " + rgtn+"-"+txnObj.getTxnRefNumber(), "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
						
						if("INQUIRY".equals(collStatus))
						{
							try
							{
								String achAccNo =  RGUtil.decryptRowData(txnObj.getAchAccountNo());
																
								cdciInterationalStatus =  callCDCIIntegrationTransaction(txnObj.getSendGroupId(), accTransferData,  achAccNo,  "");
								
								Logger.log(" 2nd cdciInterationalStatus : "+ cdciInterationalStatus +" for groupid :"+ txnObj.getSendGroupId() + " : " + accTransferData, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling callCDCIIntegrationTransaction", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL, txnObj.getSendGroupId());
							}
						}
						
						collStatus = cdciInterationalStatus.split("~")[0];
						
						Logger.log("final collStatus : "+ collStatus +":cdciInterationalStatus:"+cdciInterationalStatus+" for groupid :"+ txnObj.getSendGroupId() + " :rgtn: " + rgtn+"-"+txnObj.getTxnRefNumber(), "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
						
						//update txnCollstatus
						int accountingResult = -1;
						try
						{
							accTransferData = new ArrayList();
							accTransferData.add(txnObj.getSendGroupId());
							accTransferData.add(rgtn);	//rgtn
							accTransferData.add(collStatus);
							accTransferData.add("");
							
							accountingResult = ptSB.updateTxnCollStatus(accTransferData);
						}
						catch(Throwable t)
						{	
							Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL, txnObj.getSendGroupId());
						}
						
						Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + txnObj.getSendGroupId() + " : " +  rgtn, "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
					}
					else
						collStatus = "SUCCESS";
					
					if("SUCCESS".equals(collStatus))
					{
						//com.api.remitGuru.web.controller.ProcessTransactionSTPController ptstp = new com.api.remitGuru.web.controller.ProcessTransactionSTPController();
						//ptstp.processTransactionSTP(rgtn, "101", "", "AMT_ARRIVED_SB", groupId);
						
						HashMap<String,String> recoProcMap = new HashMap<String,String>();
						RecoProcessing rcProcess = new RecoProcessing();
						recoProcMap = rcProcess.adminProcessing(txnObj.getSendGroupId(), rgtn, "SUCCESS", null, "AMT_ARRIVED_SB", "N");
						
						Logger.log( " adminProcessing recoProcMap : "+ recoProcMap +" for groupid :"+ txnObj.getSendGroupId() + " : " + rgtn, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
					}
					else if("INQUIRY".equals(collStatus))
					{
						updTxn = updateTransactionStatus(rgtn,txnObj.getSendGroupId());
					}
					else
					{
						HashMap<String,String> recoProcMap = new HashMap<String,String>();
						RecoProcessing rcProcess = new RecoProcessing();
						recoProcMap = rcProcess.adminProcessing(txnObj.getSendGroupId(), rgtn, "FAIL", null, "AMT_ARRIVED_SB", "N");
						
						Logger.log( "FAIL adminProcessing recoProcMap : "+ recoProcMap +" for groupid :"+ txnObj.getSendGroupId() + " : " + rgtn, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
		
						
						Logger.log( " collStatus : "+ collStatus +" for groupid :"+ txnObj.getSendGroupId() + " : " + accTransferData, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, txnObj.getSendGroupId());
					}
					
				}
				//Send Transaction Booked Mail and SMS
				EventHandler eh = new EventHandler();
				eh.setGroupId(txnObj.getSendGroupId());
				eh.setUserId(txnObj.getSendUserId());
				//eh.setLoginId(txnObj.getSendLoginId());
				eh.setRgtn(rgtn);
				
				
				if("ALN".equals(txnObj.getSendGroupId())) {
					try
					{
						DisbursementPartnerProcessingDaemon disbPartProcDaemonObj = new DisbursementPartnerProcessingDaemon();
						String recvAgencyBookingDtRate = disbPartProcDaemonObj.getRecvAgencyLiveRate(txnObj.getSendGroupId(), txnObj.getRecvCountryCode(), txnObj.getRecvCurrencyCode(), txnObj.getProcessingPartner());
						if ("".equals(recvAgencyBookingDtRate)) {
						    recvAgencyBookingDtRate = "0";  
						}
						
						AutoDisbFileTransmissionDaemon autoDisbFileTransDaemonObj = new AutoDisbFileTransmissionDaemon();								
						Logger.log(" *** 436 getting All result : txnObj.getSendGroupId() : "+ txnObj.getSendGroupId() +
								"\ntxnObj.getRecvNickName() : " + txnObj.getRecvNickName() + "\ntxnObj.getSendUserId() : " + txnObj.getSendUserId() +
								"\ntxnObj.getRgtn() : "+ txnObj.getRgtn() +"\ntxnObj.getCashPickupPin() : "+ txnObj.getCashPickupPin()+"\nrecvAgencyBookingDtRate : "+recvAgencyBookingDtRate + "\nSenderRiskLimit Flag:-" + txnObj.getSenderRiskLimit() +
								"\n txnObj.getSenderRiskReason:-" + txnObj.getSenderRiskLimitReason()+ "\n txnObj.getReceiverRiskLimitReason : " + txnObj.getReceiverRiskLimitReason(), 
								"TransactionProcessor.java","Transactions", null, Logger.INFO, txnObj.getSendGroupId());
						
						String insertResultForReqData = autoDisbFileTransDaemonObj.insertReqTransactionData(txnObj.getSendGroupId(), txnObj.getRecvNickName(), txnObj.getSendUserId(), txnObj.getRgtn(), txnObj.getProcessingPartner(), txnObj.getCashPickupPin(), recvAgencyBookingDtRate, txnObj.getSenderRiskLimit(), txnObj.getReceiverRiskLimit(), txnObj.getSenderRiskLimitReason(), txnObj.getReceiverRiskLimitReason());
						txnObj.setCashPickupPin(insertResultForReqData);
						
						Logger.log("10455 insertResultForReqData : "+ insertResultForReqData, "TransactionProcessor.java","Transactions", null, Logger.INFO, txnObj.getSendGroupId());
					} catch(Throwable t) {
						Logger.log("10455 Error while calling autoDisbFileTransDaemonObj.insertReqTransactionData() : ", "ProcessTransactionSBDaemon.java","Transactions", t, Logger.CRITICAL, txnObj.getSendGroupId());
					}
					
					try {
						MatchKeywordForCompliance sactionKeywordObj = new MatchKeywordForCompliance();
						//String finalMatchRslt = sactionKeywordObj.updateFinalMatchPercentage(txnObj.getSendGroupId(), txnObj.getRgtn());
						Logger.log("10456 txnObj.getRgtn() : " + txnObj.getRgtn(), "TransactionProcessor.java","Transactions", null, Logger.INFO, txnObj.getSendGroupId());
						
						new Thread(() -> {
							sactionKeywordObj.updateFinalMatchPercentage(txnObj.getSendGroupId(), txnObj.getRgtn());
						}).start();
					}
					 catch(Throwable t) {
							Logger.log("Error while calling autoDisbFileTransDaemonObj.insertReqTransactionData() : ", "ProcessTransactionSBDaemon.java","Transactions", t, Logger.CRITICAL, txnObj.getSendGroupId());
					}
				}

				try
				{					
					if("OB".equals(txnObj.getSendGroupId()))
					{
						Logger.log("Before calling insertReqTransactionData: rate -"+(txnObj.getRateFromToken()), "ProcessTransactionSBDaemon.java","Transactions", null, Logger.INFO, txnObj.getSendGroupId());

						AutoDisbFileTransmissionDaemon autoDisbFileTransDaemonObj = new AutoDisbFileTransmissionDaemon();	
						String insertResultForReqData = autoDisbFileTransDaemonObj.insertReqTransactionData(txnObj.getSendGroupId(), txnObj.getRecvNickName(), txnObj.getSendUserId(), txnObj.getRgtn(), txnObj.getProcessingPartner(), txnObj.getCashPickupPin(), txnObj.getRateFromToken(), txnObj.getSenderRiskLimit(), txnObj.getReceiverRiskLimit(), txnObj.getSenderRiskLimitReason(), txnObj.getReceiverRiskLimitReason());					
					}
				}
				 catch(Throwable t) {
						Logger.log("Error while calling autoDisbFileTransDaemonObj.insertReqTransactionData() for OB: ", "ProcessTransactionSBDaemon.java","Transactions", t, Logger.CRITICAL, txnObj.getSendGroupId());
				}

				
				RGUtil rgutil = new RGUtil();
				String txnSrNo = rgutil.getSrNoFromRGTN(txnObj.getRgtn(),txnObj.getSendCountryCode());
				
				Boolean sendMailFlag = true;
				
				if("IFR".equals(txnObj.getSendGroupId()) || "RRR".equals(txnObj.getSendGroupId()))
					sendMailFlag = false;
				if("C2R".equals(txnObj.getSendGroupId()))
					sendMailFlag = false;
				if("VIAMERICAS".equalsIgnoreCase(txnObj.getProcessingPartner()))
					sendMailFlag = false;
				if("WISE".equalsIgnoreCase(txnObj.getProcessingPartner()))
					sendMailFlag = false;
				if("SINGX".equalsIgnoreCase(txnObj.getProcessingPartner()))
					sendMailFlag = false;
				if("RXM".equals(txnObj.getSendGroupId()) && !"".equals(txnObj.getSendCountryCode()) && !"US".equals(txnObj.getSendCountryCode()))
					sendMailFlag = true;
				
				//if(!("IFR".equals(txnObj.getSendGroupId()) || "C2R".equals(txnObj.getSendGroupId()) || "VIAMERICAS".equalsIgnoreCase(txnObj.getProcessingPartner()) || "WISE".equalsIgnoreCase(txnObj.getProcessingPartner()) || "SINGX".equalsIgnoreCase(txnObj.getProcessingPartner())))
				if(sendMailFlag)
				{
					if(!("AU".equals(txnObj.getSendGroupId()) && "Y".equalsIgnoreCase(EnvProperties.getPropertyValue("ACTIVE_AU_LIENMARK") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_AU_LIENMARK"))))
					{
						if(txnSrNo.equals("0001"))
						{	
							eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+txnObj.getRecvCountryCode()+"_" : "")+Constants.FIRST_MAIL_TXN_STATUS_101);
							eh.raiseEvent();
						}
						else
						{
							if((!"FERINST".equals(txnObj.getProgramCode()) && !"FEROB".equals(txnObj.getProgramCode()) && ("IUK".equals(txnObj.getSendGroupId()) || "ICA".equals(txnObj.getSendGroupId())))) //condition for debit card
							{	
								eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+txnObj.getRecvCountryCode()+"_" : "")+Constants.MAIL_TXN_STATUS_101);
								eh.raiseEvent();	
							}
							else if("RXM".equals(txnObj.getSendGroupId()) && !"".equals(txnObj.getSendCountryCode()) && !"US".equals(txnObj.getSendCountryCode()))
							{
								eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+txnObj.getRecvCountryCode()+"_" : "")+Constants.MAIL_TXN_STATUS_101);
								eh.raiseEvent();
							}
						}
						
						if((!"FERINST".equals(txnObj.getProgramCode()) && !"FEROB".equals(txnObj.getProgramCode()) && ("IUK".equals(txnObj.getSendGroupId()) || "ICA".equals(txnObj.getSendGroupId())))) //condition for debit card
						{
							eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+txnObj.getRecvCountryCode()+"_" : "")+Constants.SMS_TXN_STATUS_101);
							eh.raiseEvent();
						}
						else if("RXM".equals(txnObj.getSendGroupId()) && !"".equals(txnObj.getSendCountryCode()) && !"US".equals(txnObj.getSendCountryCode()))
						{
							eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+txnObj.getRecvCountryCode()+"_" : "")+Constants.SMS_TXN_STATUS_101);
							eh.raiseEvent();
						}
					}
				}
				
				if(("HDFC".equals(txnObj.getSendGroupId())))
				{
					eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+txnObj.getRecvCountryCode()+"_" : "")+Constants.SMS_TXN_TRACENO_UPDATE);
					eh.raiseEvent();
				}
				
				if("BRANCH".equals(txnObj.getChannelId()))
				{
					if(!("AU".equals(txnObj.getSendGroupId()) && "Y".equalsIgnoreCase(EnvProperties.getPropertyValue("ACTIVE_AU_LIENMARK") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_AU_LIENMARK"))))
					{
						eh.setEventName("BRANCH_TXN_STATUS_101");
						eh.raiseEvent();
					}
				}
				
				if("CALLCENTER".equals(txnObj.getChannelId()))
				{
					eh.setEventName("CALLCENTER_TXN_STATUS_101");
					eh.raiseEvent();
				}
				
				/*Check Black Listed Data*/
				boolean isValid = false;			
				
				try
				{
					GroupCustomerRiskLimit groupCustRiskLimitCntrl = new GroupCustomerRiskLimit();
					isValid = groupCustRiskLimitCntrl.checkWithBlackListData(txnObj.getSendGroupId(), rgtn, "");
					
					if(isValid)
					{
						eh = new EventHandler();

						eh.setGroupId(txnObj.getSendGroupId());
						eh.setSubject("ICU Transaction - Alert");
						eh.setMailBody("ICU Customer Transaction Data\n\nLoginId : " + txnObj.getSendLoginId() +"\nRGTN : " + rgtn +  "\n\n");
						eh.setEventName("BLACKLISTALERT");
						eh.raiseEvent();
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in checkWithBlackListData()", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}				
				/*Check Black Listed Data*/
			}
		}
		else
		{
			txnErrCode = "TXNERR1001";
			txnErrMsg = "Error in RGTN Generation.";
			txnErrParam.put("rgtn", rgtn);
			Logger.log("RGTN Generation Error for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getAchAccId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + "]", "TransactionProcessor.java", "Transaction", null, Logger.WARNING,txnObj.getSendGroupId());
		}

		if(!txnErrCode.equals(""))
		{
			txnObj.setTxnErrCode(txnErrCode);
			txnObj.setTxnErrMsg(txnErrMsg);
			txnObj.setTxnErrParam(txnErrParam);
		}

		return txnObj;
	}
	
	public void generateTransactionQueries(TransactionDataObj txnObj) {
		
		StringBuffer insQry				= null;
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		String limitApplicableFlag 		= "P";
		boolean isTransactionReferenceNumberGenrated = true;

		txnQuries		= new ArrayList();
		paramsList		= new ArrayList<ArrayList<Object>>();
		paramTypesList	= new ArrayList<ArrayList<Integer>>();
		String currentdatetime = SQLRepository.getCurrentDatetime(txnObj.getSendGroupId());

		try
		{
			GroupRiskLimit grl = new GroupRiskLimit();
			limitApplicableFlag = grl.checkLimitApplicableFlag(txnObj.getSendGroupId());
			
			String limitWithFeeFlag =  "N";
			limitWithFeeFlag = grl.getLimitWithFeeFlag(txnObj.getSendGroupId());
			
			/*
			Insert in Trasaction Ref Number
			*/
			try
			{
				//Logger.log("In try:" + EnvProperties.getValue("GENERATE_TXN_REF_NO_FOR_COUNTRY"), "TransactionProcessor.java", "Transaction", null, Logger.INFO);
				
				String genTxnRef = "", shortRefNo = "";
				boolean shortRefFlag = false;
				
				try
				{
					shortRefNo = (null == EnvProperties.getValue("SHORT_REFNO_GROUP")) ? "" : EnvProperties.getValue("SHORT_REFNO_GROUP");
					Logger.log("SHORT_REFNO_GROUP :" + shortRefNo+": and sendGroupId :"+txnObj.getSendGroupId()+": sendCountryCode :"+txnObj.getSendCountryCode()+":", "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					shortRefNo = "";
					Logger.log("Error in generating shortRefNo", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}
				
				if(!"".equals(shortRefNo))
				{
					String preFix = "", preFix2 = "Z", preFix3 = "9", channelType = "";
					
					if(shortRefNo.contains(","+txnObj.getSendGroupId()+","))
					{
						shortRefFlag = true;
						preFix = EnvProperties.getValue("PREFIX_TXNREF", txnObj.getSendGroupId()) == null ? "" : EnvProperties.getValue("PREFIX_TXNREF", txnObj.getSendGroupId());
						
						try{
							preFix2 = EnvProperties.getValue("PREFIX_"+ txnObj.getSendModeCode()+"_"+txnObj.getProgramCode(), txnObj.getSendGroupId()) == null ? "" : EnvProperties.getValue("PREFIX_"+ txnObj.getSendModeCode()+"_"+txnObj.getProgramCode(), txnObj.getSendGroupId());
						}
						catch(Throwable t1){
							Logger.log("Error in getting value for SendModeCode_ProgramCode :"+txnObj.getSendModeCode()+"_"+txnObj.getProgramCode()+": for groupId :"+txnObj.getSendGroupId()+":", "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL,txnObj.getSendGroupId());
						}
						
						try{
							channelType = new Group().getChannelName(txnObj.getSendGroupId(), txnObj.getChannelId());
							preFix3 = EnvProperties.getValue("PREFIX_CHANNEL_"+channelType, txnObj.getSendGroupId()) == null ? "Z" : EnvProperties.getValue("PREFIX_CHANNEL_"+channelType, txnObj.getSendGroupId());
						}
						catch(Throwable t1){
							Logger.log("Error in getting value for channelId :"+txnObj.getChannelId()+": for groupId :"+txnObj.getSendGroupId()+":", "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL,txnObj.getSendGroupId());
						}
						
						Logger.log("SHORT_REFNO_GROUP for groupId :"+txnObj.getSendGroupId()+": preFix :" +preFix+": preFix2 :"+preFix2+": preFix3 :"+preFix3+":", "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
						
						if(null != preFix && !"".equals(preFix))
						{
							String randomId = new RGSequence().getRandomGenIdGroupWise(txnObj.getSendCountryCode(), txnObj.getSendGroupId());
							if(randomId!=null && !randomId.equals(""))
							{
								txnObj.setTxnRefNumber(preFix + preFix2 + preFix3 + randomId);
							}
						}
						else
						{
							Logger.log("Refno not found for: "+txnObj.getSendCountryCode()+":", "TransactionProcessor.java", "Transaction", null, Logger.CRITICAL,txnObj.getSendGroupId());
						}
					}
					else
					{
						//Logger.log("GroupId not found : Groupid :"+txnObj.getSendGroupId()+": and shortRefNo :"+shortRefNo+":", "TransactionProcessor.java", "Transaction", null, Logger.CRITICAL);
					}
				}
				
				//Logger.log("shortRefFlag :"+shortRefFlag+":", "TransactionProcessor.java", "Transaction", null, Logger.INFO);
				if(!shortRefFlag)
				{
					try{
						genTxnRef = EnvProperties.getValue("GENERATE_TXN_REF_NO_FOR_COUNTRY") == null ? "" : EnvProperties.getValue("GENERATE_TXN_REF_NO_FOR_COUNTRY");
					}
					catch(Throwable t1){
						Logger.log("Error in getting value for GENERATE_TXN_REF_NO_FOR_COUNTRY", "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL,txnObj.getSendGroupId());
					}
					//Logger.log("Before if:" + genTxnRef, "TransactionProcessor.java", "Transaction", null, Logger.INFO);
					if(!genTxnRef.equals(""))
					{
						String [] txnRefCntry = genTxnRef.split(",");
						//Logger.log("In if:" + txnRefCntry.length, "TransactionProcessor.java", "Transaction", null, Logger.INFO);
						boolean isCntry = false;
						String bsbNo = "";
						
						for(int t=0; t<txnRefCntry.length; t++)
						{
							if(txnObj.getSendCountryCode().equals(txnRefCntry[t]))
							{
								String txnRefNo = "";
								try{
									bsbNo = EnvProperties.getValue("BSB_NO_"+ txnObj.getSendCountryCode(), txnObj.getSendGroupId()) == null ? "" : EnvProperties.getValue("BSB_NO_"+ txnObj.getSendCountryCode(), txnObj.getSendGroupId());
								}
								catch(Throwable t1){
									Logger.log("Error in getting value for bsbno" , "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL,txnObj.getSendGroupId());
								}
								
								Logger.log("bsbNo :" +bsbNo , "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
								
								if(bsbNo!=null && !bsbNo.equals(""))
								{
									if(txnObj.getSendCountryCode().equals("SG") && txnObj.getSendGroupId().equals("RXM"))
									{
										String randomId = new RGSequence().getRandomGenId(txnRefCntry[t], txnObj.getSendGroupId());
										if(randomId!=null && !randomId.equals(""))
										{
											txnObj.setTxnRefNumber(bsbNo + randomId);
										}								
									}
									else if(txnObj.getSendCountryCode().equals("SG"))
									{
										String txnSrNo = "";
										RGUtil rgUtil = new RGUtil();
										try
										{
											txnSrNo = rgUtil.getSrNoFromRGTN(txnObj.getRgtn(),txnObj.getSendCountryCode());
										}
										catch(Throwable t1)
										{
											Logger.log("Error in getSrNoFromRGTN" , "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL,txnObj.getSendGroupId());
										}						
										
										if (txnSrNo.equals("0001"))
										{
											String randomId = new RGSequence().getRandomGenId(txnRefCntry[t], txnObj.getSendGroupId());
											if(randomId!=null && !randomId.equals(""))
											{
												txnObj.setTxnRefNumber(bsbNo + randomId + txnSrNo);
											}
										}
										else
										{
											ArrayList txnCorridorData	= new ArrayList();
											ArrayList resultLastTxn 	= new ArrayList();
											TransactionQueries objTxnQueries = new TransactionQueries();
											
											txnCorridorData.add(txnObj.getSendGroupId());
											txnCorridorData.add(txnObj.getSendUserId());
											txnCorridorData.add(txnObj.getSendCountryCode());
											txnCorridorData.add(txnObj.getSendCurrencyCode());
											txnCorridorData.add(txnObj.getRecvCountryCode());
											txnCorridorData.add(txnObj.getRecvCurrencyCode());
											
											try
											{
												resultLastTxn = objTxnQueries.getSenderLastTxnDetail(txnCorridorData);
											}
											catch(Throwable t1)
											{
												Logger.log("Error in getSenderLastTxnDetail." , "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL,txnObj.getSendGroupId());
											}
											finally
											{
												objTxnQueries = null;
												txnCorridorData = null;
											}
											if(resultLastTxn!=null && resultLastTxn.size() >0)
											{
												String [] temp = (String [])resultLastTxn.get(0);
												//txnObj.setTxnRefNumber(temp[18].substring(0,9) + txnSrNo);	
												txnObj.setTxnRefNumber(temp[18].substring(0, (7+txnObj.getSendGroupId().length())) + txnSrNo);
											}	
											else
											{
												String randomId = new RGSequence().getRandomGenId(txnRefCntry[t], txnObj.getSendGroupId());
												if(randomId!=null && !randomId.equals(""))
												{
													txnObj.setTxnRefNumber(bsbNo + randomId + txnSrNo);
												}
											}										
										}															
									}
									else if(txnObj.getSendCountryCode().equals("AU"))
									{
										DailyUniqueRandomNo dm = DailyUniqueRandomNo.getDailyUniqueRandomNoObject();
										String randomId = dm.getRandomNumber(txnObj.getSendGroupId());
										if(randomId!=null && !randomId.equals(""))
										{
											txnObj.setTxnRefNumber(bsbNo + randomId);
										}																		
									}
									else
									{
										String randomId = new RGSequence().getRandomGenId(txnRefCntry[t], txnObj.getSendGroupId());
										if(randomId!=null && !randomId.equals(""))
										{
											txnObj.setTxnRefNumber(bsbNo + randomId);
										}
									}								
								}
								else
								{
									Logger.log("BSB No Match not found for: "+txnObj.getSendCountryCode(), "TransactionProcessor.java", "Transaction", null, Logger.CRITICAL,txnObj.getSendGroupId());
								}								
	
								isCntry = true;
							}
							
							if(isCntry)
								break;
						}				
						
					}
					else
					{
						Logger.log("genTxnRef Value not found", "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
					}
				}
	
				if("XR".equals(txnObj.getSendGroupId()))
				{
					txnObj.setTxnRefNumber(txnObj.getSendGroupId() + txnObj.getRgtn());							
				}
				
				if(txnObj.getSendGroupId().equals("CGPN"))
				{
					txnObj.setTxnRefNumber("URCG" + txnObj.getRgtn());							
				}
				
				if(txnObj.getSendGroupId().equals("ALN"))
				{
					Logger.log("599 ALN call for Reference No sendCountryCode: "+txnObj.getSendGroupId() + " sendCountryCode : " +txnObj.getSendCountryCode() + " getEntityId: "+txnObj.getEntityId(), "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					
					//txnObj.setTxnRefNumber("" + genrateReferenceNo(txnObj.getSendGroupId(), txnObj.getSendCountryCode(), txnObj.getEntityId()));	
					try {
						String finalTxnRefNumber = genrateReferenceNo(txnObj.getSendGroupId(), txnObj.getSendCountryCode(), txnObj.getEntityId());
						
						finalTxnRefNumber = finalTxnRefNumber == null ? "" : finalTxnRefNumber;
						if (finalTxnRefNumber.equalsIgnoreCase("") || finalTxnRefNumber.equalsIgnoreCase("-1")) {
							isTransactionReferenceNumberGenrated = false;
						} else {
							txnObj.setTxnRefNumber("" + finalTxnRefNumber);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error at inner generating txnRefNo", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());
						txnObj.setTxnRefNumber("");
						isTransactionReferenceNumberGenrated = false;
					}
					
					Logger.log("603 ALN call for Reference No sendCotxnObj.getTxnRefNumber() : "+txnObj.getTxnRefNumber(), "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
				}
				
				if(!txnObj.getSendGroupId().equals("ALN")  && (txnObj.getTxnRefNumber()==null || txnObj.equals("")))
				{	
					txnObj.setTxnRefNumber(txnObj.getSendGroupId() + txnObj.getRgtn());
				}
				
				Logger.log("TxnRefNumber() :" +txnObj.getTxnRefNumber() , "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in generating txnRefNo", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());
				txnObj.setTxnRefNumber("");
			}
			
			if(txnObj.getSendGroupId().equals("ALN"))
				Logger.log("\n 730 Txnrefno " +txnObj.getTxnRefNumber() + "\n txnObj.getInterimConversionRate(): " + txnObj.getInterimConversionRate() , "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
			
			/* Insert in Trasaction Ref Number End */
			
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			if(isTransactionReferenceNumberGenrated) {	
				
			//Transaction Table Query
			insQry = new StringBuffer();
			
			insQry.append(" INSERT INTO Transactions (		");
			insQry.append("		rgtn,						");			
			insQry.append("		sendGroupId,				");
			insQry.append("		sendUserId,					");
			insQry.append("		sendLoginId,				");
			insQry.append("		sendRoleId,	  				");
			insQry.append("		sendCountryCode,			");
			insQry.append("		sendCurrencyCode,			");
			insQry.append("		recvCountryCode,			");
			insQry.append("		recvCurrencyCode,			");
			insQry.append("		sendModeCode,				");
			insQry.append("		programCode,				");
			insQry.append("		bookingDate,				");
			insQry.append("		sendAmount,					");
			insQry.append("		txnAmtPayable,				");
			insQry.append("		recvAmount,					");
			insQry.append("		conversionRate,				");
			insQry.append("		groupTxnSpread,				");
			insQry.append("		rgTxnSpread,				");
			insQry.append("		merchTxnSpread,				");
			insQry.append("		totalspread,				");
			insQry.append("		spreadflatPercFlag,			");
			
			insQry.append("		txnSpread1,					");
			insQry.append("		txnSpread2,					");
			
			insQry.append("		groupTxnFee,   				");
			insQry.append("		custTxnFee,   				");
			insQry.append("		feeFlatPercFlag,         	");
			insQry.append("		groupServiceCharge,			");
			insQry.append("		custServiceCharge,			");
			insQry.append("		serviceChargeFlatPercFlag,	");
			insQry.append("		fircFlag,					");
			insQry.append("		fircFee,					");
			insQry.append("		fircPurpose,				");
			insQry.append("		purposeDesc,				");
			insQry.append("		fircSubPurpose,				");
			insQry.append("		subPurposeDesc,				");
			insQry.append("		personalMsg,				");
			insQry.append("		recvGroupId,     			");
			insQry.append("		recvUserId,					");
			insQry.append("		recvLoginId,				");
			insQry.append("		recvRoleId,	  				");
			insQry.append("		recvNickName,         		");
			insQry.append("		recvFirstName,        		");
			insQry.append("		recvMiddleName,        		");
			insQry.append("		recvLastName,        		");
			insQry.append("		recvGender,           		");
			insQry.append("		recvDob,              		");
			insQry.append("		recvAddress,         		");
			insQry.append("		recvCountry,        		");
			insQry.append("		recvState,            		");
			insQry.append("		recvCity,             		");
			insQry.append("		recvPinCode,          		");
			insQry.append("		recvEmailId,            	");
			insQry.append("		recvResPhone,         		");
			insQry.append("		recvOffPhone,         		");
			insQry.append("		recvMobileNo,         		");
			insQry.append("		recvFax,              		");
			insQry.append("		receiveModeCode,			");
			insQry.append("		recvAccHolderName,       	");
			insQry.append("		recvAccNumber,        		");
			insQry.append("		recvAccType, 	 			");
			insQry.append("		recvMicr, 					");
			insQry.append("		recvBankName, 	 			");
			insQry.append("		recvBankBranch, 	 		");
			insQry.append("		recvBankCity, 	 			");
			insQry.append("		recvBankState, 	 			");
			insQry.append("		recvIsSameBank,				");
			insQry.append("		recvNearestLogisticCity,	");
			insQry.append("		receiverType,				");
			insQry.append("		isRiskLimitApplicable, 		");
			insQry.append("		outwardTransactionFlag, 	");
			insQry.append("		groupTransactionId,			");
			insQry.append("		isVerificationRequired,		");
			insQry.append("		expDeliveryDate,			");
			insQry.append("		txnRefNo,					");
			
			insQry.append("		limitCountryCode,			");
			insQry.append("		limitCurrencyCode,			");
			insQry.append("		limitSendAmount,			");
			insQry.append("		limitConversionRate,		");
			
			insQry.append("		conversionRateApplied,		");
			insQry.append("		netRateApplied,				");
			
			insQry.append("		corrBankId,					");
			insQry.append("		corrBankLabelCode,			");
			insQry.append("		corrBankValueCode,			");			
			
			insQry.append("		interimCountryCode,			");	
			insQry.append("		interimCurrencyCode,		");	
			insQry.append("		interimSendAmount,			");	
			insQry.append("		interimConversionRate,		");	
			
			if(!"ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
			{
				insQry.append("		bookingDate_tz,				");
				insQry.append("		expDeliveryDate_tz,			");
			}
			else if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
			{
				insQry.append("		bookingDate_tz,				");
				insQry.append("		expDeliveryDate_tz,			");
			}			
						
			insQry.append("		agencyId,					");
			insQry.append("		branchid,					");
			insQry.append("		agentId,					");
			insQry.append("		merchantTxnFee,				");
			insQry.append("		merchFeeFlatPercFlag,		");
			insQry.append("		fixedAmountFlag,			");
			insQry.append("		feeType,					");
			insQry.append("		totalFee,					");
			insQry.append("		pepStatus,					");
			
			insQry.append("		enteredAmount,				");
			insQry.append("		convSendAmount,				");
			insQry.append("		payModeType1,				");
			insQry.append("		payModeTypeCharges1,		");
			insQry.append("		payModeType2,				");
			insQry.append("		payModeTypeCharges2,		");
			
			insQry.append("		liveRateS,					");
			insQry.append("		liveRateI,					");
			insQry.append("		dealRateS,					");
			insQry.append("		dealRateI,					");
			insQry.append("		feeTax,						");
			insQry.append("		feeTaxPercentage,			");
			insQry.append("		sendAmtBenefit,				");
			insQry.append("		recvAmtBenefit,				");
			insQry.append("		feeBenefit,					");
			insQry.append("		payModeType3,				");
			insQry.append("		payModeTypeCharges3,		");
			insQry.append("		payModeType4,				");
			insQry.append("		payModeTypeCharges4,		");
			insQry.append("		payModeType5,				");
			insQry.append("		payModeTypeCharges5,		");
			insQry.append("		payModeTypeAmount1,			");
			insQry.append("		payModeTypeAmount2,			");
			insQry.append("		payModeTypeAmount3,			");
			insQry.append("		payModeTypeAmount4,			");
			insQry.append("		payModeTypeAmount5,			");
			insQry.append("		payModeTypeFee1,			");
			insQry.append("		payModeTypeFee2,			");
			insQry.append("		payModeTypeFee3,			");
			insQry.append("		payModeTypeFee4,			");
			insQry.append("		payModeTypeFee5,			");
			insQry.append("		quoteId,					");
			insQry.append("		rateExpirationTime,			");
			insQry.append("		PROCESSINGPARTNER,			");
			insQry.append("		recvAddress2,				");
			insQry.append("		recvUniqueIdentifierType,	");
			insQry.append("		recvUniqueIdentifierValue,	");
			insQry.append("		recvRelationship,			");
			insQry.append("		recvComments,				");
			insQry.append("		recvCurrency,				");
			insQry.append("		sourceOfFundsName	,		");
			insQry.append("		recvAgencyId,				");
			insQry.append("		recvBranchId,				");
			insQry.append("		isComplianceApp,			");
			insQry.append("		complianceRuleApplied,		");
			
			insQry.append("		backendChargesOn,			");
			insQry.append("		backendCharges,				");
			insQry.append("		backendChargesFlag,			");
			insQry.append("		backendChargesTax,			");
			insQry.append("		backendChargesCalculated,	");
			insQry.append("		rbiPurposeCode				");
			
			if("IN".equals(txnObj.getSendCountryCode()))
			{
				insQry.append("		,tcsAmount,					");
				insQry.append("		isTCSApplied,				");
				insQry.append("		TCSTaxableAmt,				");
				insQry.append("		gstAmount					");				
			}
		
			insQry.append("		,swiftChargeType,			");
			insQry.append("		paymentDetails				");
			insQry.append("		, transactionType				");
			
			if(null != txnObj.getQryMap() && txnObj.getQryMap().size() > 0)
			{
				if(txnObj.getQryMap().containsKey("Transactions"))
				{
					ArrayList<Object> tbData = txnObj.getQryMap().get("Transactions");
					if(null != tbData && tbData.size() > 0)
					{
						ArrayList<String> columns = (ArrayList<String>)tbData.get(0);
						
						for(int i=0; i < columns.size(); i++)
						{
							insQry.append("		,"+columns.get(i)+"		");
						}
					}
				}
			}
			
			insQry.append("   ) VALUES (      ");
			insQry.append(" ? ,	? , ? , ? , ? ,         ");
			insQry.append(" ? ,	? , ? , ? , ? , ? ,     ");
			insQry.append(" " + currentdatetime + ", ?,	? , ? , ? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ?, ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? , ? , ? , ? , ?, ?, ");
			insQry.append(" ? , 	 		");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
				insQry.append(" TO_DATE(?, 'YYYY-MM-DD HH24:MI'), 	");
			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) 
				insQry.append(" TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI'), ");	//72		
			else
				insQry.append(" ? ,				");
			
			insQry.append(" ? , 	 	 		");
			insQry.append(" ? ,					");
			
			insQry.append(" ? , ? ,				");
			insQry.append(" ? , ? , ? , ? ,		");
			insQry.append(" ? , ? , ? , ?, ? , ?,    ");
			
			if(!"ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())) && !"POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
			{
				if("ALN".equals(txnObj.getSendGroupId()) || "BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()))
				{
					insQry.append(" GETDATE() AT TIME ZONE 'UTC' AT TIME ZONE ?  , 		");
					//insQry.append(" CONVERT(DATETIME2(0), ?, 126) AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? ,	");
					insQry.append("  ? ,				");
				}else {
						insQry.append(" GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? , 	");
						//insQry.append(" CONVERT(DATETIME2(0), ?, 126) AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? ,	");
						insQry.append("  ? ,				");
				}
			}
			else if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
			{
				String timeZone_tz = "India Standard Time";
				
				ArrayList countryInfo = new ArrayList();
				Country countryCntrl = new Country();
				
				try
				{
					countryInfo = countryCntrl.getCountryDetails(txnObj.getSendCountryCode(),txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, txnObj.getSendGroupId());
				}
				
				if(countryInfo != null && countryInfo.size() > 0)
				{
					String [] temp	= (String [])countryInfo.get(0);			 
					timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
					String timeZone_tz_temp = timeZone_tz;
					
					CurrentThreadRequest.set(attributes -> { 
						attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
					});
					
					//Logger.log("Debug timeZone_tz : " + timeZone_tz + " expDelDateReqDto.getSendCountryCode()  : " + expDelDateReqDto.getSendCountryCode(), "API_Transactions.jsp", "Transactions", null , Logger.INFO,  expDelDateReqDto.getGroupId());
				}
				
				if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
					timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
				
				insQry.append(" CAST(systimestamp AT TIME ZONE '"+timeZone_tz+"' AS TIMESTAMP), 	");
				insQry.append(" TO_TIMESTAMP('"+txnObj.getExpDeliveryDateTZ()+"', 'YYYY-MM-DD HH24:MI:SS:FF'), 		");
			}
			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
			{
			    String timeZone_tz = "Asia/Kolkata"; // default to India Standard Time

			    ArrayList countryInfo = new ArrayList();
			    Country countryCntrl = new Country();

			    try {
			        countryInfo = countryCntrl.getCountryDetails(txnObj.getSendCountryCode(), txnObj.getSendGroupId());
			    } catch(Throwable t) {
			        Logger.log("Error fetching country details: ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, txnObj.getSendGroupId());
			    }

			    if(countryInfo != null && countryInfo.size() > 0) {
			        String[] temp = (String[]) countryInfo.get(0);
			        timeZone_tz = (temp[9] == null) ? "Asia/Kolkata" : temp[9];
			    }

			    // inline PostgreSQL timestamps
			    insQry.append("CURRENT_TIMESTAMP AT TIME ZONE '" + timeZone_tz + "', ");
			    insQry.append("CURRENT_TIMESTAMP AT TIME ZONE '" + timeZone_tz + "', ");
			}
			
			insQry.append("  ? , ? , ? , ? , ? , ?	, ?	, ? , ? , ? , ? , ? , ?, ? , ?, ? , ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?");

			insQry.append("  , ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? "); // quoteId & rateExpirationTime & PROCESSINGPARTNER & iscomplianceApplicable & complianceRules

			if("IN".equals(txnObj.getSendCountryCode()))
				insQry.append("  ,? ,? ,? , ? ");
				
			insQry.append("  , ?, ?, ?, ?, ?, ? ,? ,? ,? ");	//for backend charges
							
			if(null != txnObj.getQryMap() && txnObj.getQryMap().size() > 0)
			{
				if(txnObj.getQryMap().containsKey("Transactions"))
				{
					ArrayList<Object> tbData = txnObj.getQryMap().get("Transactions");
					if(null != tbData && tbData.size() >0)
					{
						ArrayList<String> columns = (ArrayList<String>)tbData.get(0);
						
						for(int i=0; i < columns.size(); i++)
						{
							insQry.append("		, ?	      ");
						}
					}
				}
			}
			
			insQry.append("    )	");
			

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
		
			params.add(txnObj.getRgtn());
			paramTypes.add(0);
			params.add(txnObj.getSendGroupId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendModeCode());
			paramTypes.add(0);
			params.add(txnObj.getProgramCode());
			paramTypes.add(0);
			params.add(txnObj.getTransactionAmount());
			paramTypes.add(0);
			
			if("IN".equals(txnObj.getSendCountryCode()))
				params.add(txnObj.getTxnAmtPayable());
			else
				params.add(txnObj.getTransactionAmount());
			
			paramTypes.add(0);
			params.add(txnObj.getTransactionDestinationAmount());
			paramTypes.add(0);
			params.add(txnObj.getConversionRate());
			paramTypes.add(0);
			params.add(txnObj.getGroupTxnSpread());
			paramTypes.add(0);
			params.add(txnObj.getRgTxnSpread());
			paramTypes.add(0);
			params.add(txnObj.getMerchTxnSpread());
			paramTypes.add(0);
			params.add(txnObj.getTotalSpread());
			paramTypes.add(0);
			params.add(txnObj.getCurrRateFlatPercFlag());
			paramTypes.add(0);
			
			params.add(txnObj.getTxnSpread1());
			paramTypes.add(0);
			params.add(txnObj.getTxnSpread2());
			paramTypes.add(0);
			
			params.add(txnObj.getGroupTxnFee());
			paramTypes.add(0);
			params.add(txnObj.getCustTxnFee());
			paramTypes.add(0);
			params.add(txnObj.getFeeFlatPercFlag());
			paramTypes.add(0);
			params.add(txnObj.getGroupServiceCharge());
			paramTypes.add(0);
			params.add(txnObj.getCustServiceCharge());
			paramTypes.add(0);
			params.add(txnObj.isServiceChargeDefine() ? txnObj.getServiceChargeFlatPercFlag() : "F");
			paramTypes.add(0);
			params.add(txnObj.getFircFlag());
			paramTypes.add(0);
			params.add(txnObj.getFircFee());
			paramTypes.add(0);
			params.add(txnObj.getTransactionPurpose());
			paramTypes.add(0);
			params.add(txnObj.getTransactionPurposeDesc());
			paramTypes.add(0);
			params.add(txnObj.getTransactionSubPurpose());
			paramTypes.add(0);
			params.add(txnObj.getTransactionSubPurposeDesc());
			paramTypes.add(0);
			params.add(txnObj.getTransactionPersonalMessage());
			paramTypes.add(0);
			params.add(txnObj.getRecvGroupId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getRecvUserId());
			paramTypes.add(0);
			params.add(txnObj.getRecvUserId()); //getRecvLoginId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getRecvRoleId());
			paramTypes.add(0);
			params.add(txnObj.getRecvNickName().toUpperCase());
			paramTypes.add(0);
			
			params.add(encDec.encryptE(receiverDtl[6].toUpperCase()));
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDtl[7].toUpperCase()));
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDtl[8].toUpperCase()));
			paramTypes.add(0);
			params.add((receiverDtl[9] == null ? "" : receiverDtl[9]).trim());
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDtl[10]));
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDtl[11]));
			paramTypes.add(0);
			
			if("FDB".equals(txnObj.getSendGroupId()) && "EU".equals(txnObj.getRecvCountryCode()))
			{
				params.add(receiverDtl[46]);
				paramTypes.add(0);
			}
			else if("ICA".equals(txnObj.getSendGroupId()))
			{
				params.add(receiverDtl[46]);
				paramTypes.add(0);
			}
			else
			{
				params.add(receiverDtl[12]);
				paramTypes.add(0);
			}
			
			params.add(receiverDtl[13]);
			paramTypes.add(0);
			params.add(receiverDtl[14]);
			paramTypes.add(0);
			params.add(receiverDtl[15]);
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDtl[16].toUpperCase()));
			paramTypes.add(0);
			params.add(receiverDtl[17]);
			paramTypes.add(0);
			params.add(receiverDtl[18]);
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDtl[19]));
			paramTypes.add(0);
			params.add(receiverDtl[20]);
			paramTypes.add(0);
			params.add(receiverDtl[21]);
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDtl[22]));
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDtl[23]));
			paramTypes.add(0);
			params.add(receiverDtl[24]);
			paramTypes.add(0);
			params.add(receiverDtl[25]);
			paramTypes.add(0);
			params.add(receiverDtl[26]);
			paramTypes.add(0);
			params.add(receiverDtl[27]);
			paramTypes.add(0);
			params.add(receiverDtl[28]);
			paramTypes.add(0);
			params.add(receiverDtl[29]);
			paramTypes.add(0);
			params.add(receiverDtl[30]);
			paramTypes.add(0);
			params.add(receiverDtl[31]);
			paramTypes.add(0);
			params.add(receiverDtl[38]);
			paramTypes.add(0);
			params.add((txnObj.isRiskLimitApplicable()) ? "Y" : "N");
			paramTypes.add(0);
			params.add(txnObj.getOutwardTransactionFlag());
			paramTypes.add(0);
			params.add((txnObj.getGroupTransactionId() == null) ? "NA" : txnObj.getGroupTransactionId());
			paramTypes.add(0);
			params.add((txnObj.isVerificationRequired()) ? "Y" : "N");
			paramTypes.add(0);
			params.add((txnObj.getExpDeliveryDate()));
			paramTypes.add(0);
			params.add((txnObj.getTxnRefNumber()));
			paramTypes.add(0);
			
			params.add((txnObj.getLimitCountryCode()));
			paramTypes.add(0);
			params.add((txnObj.getLimitCurrencyCode()));
			paramTypes.add(0);

			if ("ALN".equals(txnObj.getSendGroupId())) {
				params.add((txnObj.getLimitSendAmount()));
				paramTypes.add(0);
				params.add((txnObj.getLimitConversionRate()));
				paramTypes.add(0);
			}
			else {
				if (txnObj.getLimitCountryCode().equals(txnObj.getSendCountryCode())
						&& txnObj.getLimitCurrencyCode().equals(txnObj.getSendCurrencyCode())) {
					params.add((txnObj.getTransactionAmount()));
					paramTypes.add(0);
					params.add((txnObj.getNetConversionRate()));
					paramTypes.add(0);
				} else {
					params.add((txnObj.getLimitSendAmount()));
					paramTypes.add(0);
					params.add((txnObj.getLimitConversionRate()));
					paramTypes.add(0);
				}
			}

			params.add((txnObj.getConversionRateApplied()));
			paramTypes.add(0);
			params.add((txnObj.getNetConversionRate()));
			paramTypes.add(0);
			
			params.add((txnObj.getCorrBankId()));
			paramTypes.add(0);
			params.add((txnObj.getCorrBankLabelCode()));
			paramTypes.add(0);
			params.add((txnObj.getCorrBankValueCode()));
			paramTypes.add(0);
			
			params.add((txnObj.getInterimCountryCode()));
			paramTypes.add(0);
			params.add((txnObj.getInterimCurrencyCode()));
			paramTypes.add(0);
			params.add((txnObj.getInterimSendAmount()));
			paramTypes.add(0);
			params.add((txnObj.getInterimConversionRate()));
			paramTypes.add(0);
						
			if(!"ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())) && !"POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
			{
				String timeZone_tz = "India Standard Time";
				
				ArrayList countryInfo = new ArrayList();
				Country countryCntrl = new Country();
				
				try
				{
					countryInfo = countryCntrl.getCountryDetails(txnObj.getSendCountryCode(),txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, txnObj.getSendGroupId());
				}
				
				if(countryInfo != null && countryInfo.size() > 0)
				{
					String [] temp	= (String [])countryInfo.get(0);			 
					timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
					String timeZone_tz_temp = timeZone_tz;
					
					CurrentThreadRequest.set(attributes -> { 
						attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
					});
					
					//Logger.log("Debug timeZone_tz : " + timeZone_tz + " expDelDateReqDto.getSendCountryCode()  : " + expDelDateReqDto.getSendCountryCode(), "API_Transactions.jsp", "Transactions", null , Logger.INFO,  expDelDateReqDto.getGroupId());
				}
				
				if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
					timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
				
				params.add(timeZone_tz);
				paramTypes.add(0);
				//params.add((txnObj.getExpDeliveryDate()));
				//paramTypes.add(0);
				params.add(txnObj.getExpDeliveryDateTZ());
				paramTypes.add(0);
			}
			
			params.add((txnObj.getEntityId()));
			paramTypes.add(0);
			params.add((txnObj.getBranchId()));
			paramTypes.add(0);
			params.add((txnObj.getAgentId()));
			paramTypes.add(0);
			params.add((txnObj.getMerchantTxnFee()));
			paramTypes.add(0);
			params.add((txnObj.getMerchFeeFlatPercFlag()));
			paramTypes.add(0);
			params.add((txnObj.getFixedAmountFlag()));
			paramTypes.add(0);
			params.add((txnObj.getFeeType()));
			paramTypes.add(0);
			params.add((txnObj.getTotalFee()));
			paramTypes.add(0);
			params.add((txnObj.getPepStatus() == null ? "N" : txnObj.getPepStatus()));
			paramTypes.add(0);
			
			params.add((txnObj.getEnteredAmount()));
			paramTypes.add(0);
			params.add((txnObj.getConvSendAmount()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeType1()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeCharges1()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeType2()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeCharges2()));
			paramTypes.add(0);
			
			params.add((txnObj.getLiveRateS()));
			paramTypes.add(0);
			params.add((txnObj.getLiveRateI()));
			paramTypes.add(0);
			params.add((txnObj.getDealRateS()));
			paramTypes.add(0);
			params.add((txnObj.getDealRateI()));
			paramTypes.add(0);
			params.add(txnObj.getFeeTax()== null ? "0.0" : txnObj.getFeeTax());
			paramTypes.add(0);
			params.add((txnObj.getFeeTaxPercentage()));
			paramTypes.add(0);
			params.add((txnObj.getSendAmtBenefit()));
			paramTypes.add(0);
			params.add((txnObj.getRecvAmtBenefit()));
			paramTypes.add(0);
			params.add((txnObj.getFeeBenefit()));
			paramTypes.add(0);
			
			params.add((txnObj.getPayModeType3()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeCharges3()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeType4()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeCharges4()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeType5()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeCharges5()));
			paramTypes.add(0);
			
			params.add((txnObj.getPayModeTypeAmount1()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeAmount2()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeAmount3()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeAmount4()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeAmount5()));
			paramTypes.add(0);
			
			params.add((txnObj.getPayModeTypeFee1()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeFee2()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeFee3()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeFee4()));
			paramTypes.add(0);
			params.add((txnObj.getPayModeTypeFee5()));
			paramTypes.add(0);
			
			params.add((txnObj.getQuoteId())); //quoteId
			paramTypes.add(0);
			params.add((txnObj.getRateExpirationTime())); //rateExpirationTime
			paramTypes.add(0);
			params.add((txnObj.getProcessingPartner())); //processingPartner
			paramTypes.add(0);
			
			params.add(encDec.encryptE(receiverDtl[43]));
			paramTypes.add(0);
			params.add(receiverDtl[32]);
			paramTypes.add(0);
			params.add(receiverDtl[33]);
			paramTypes.add(0);
			params.add(receiverDtl[34]);
			paramTypes.add(0);
			params.add(receiverDtl[59]);
			paramTypes.add(0);
			params.add(receiverDtl[51]);
			paramTypes.add(0);
			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()) )
			{
				params.add((txnObj.getSourceOfFund())); //source of fund ID
				paramTypes.add(0);				
			}else {
				params.add((txnObj.getSourceOfFundName())); //source of fund name
				paramTypes.add(0);
			}
			params.add((txnObj.getRecvAgencyId()));
			paramTypes.add(0);
			params.add((txnObj.getRecvBranchId()));
			paramTypes.add(0);
			params.add((txnObj.getIsComplianceApplicable()));
			paramTypes.add(0);
			params.add((txnObj.getComplianceRulesApplied()));
			paramTypes.add(0);
			params.add((txnObj.getBackendChargesOn()));	// backend charges
			paramTypes.add(0);
			params.add((txnObj.getBackendChargesCharge()));	
			paramTypes.add(0);
			params.add((txnObj.getBackendChargesFlag()));	
			paramTypes.add(0);
			params.add((txnObj.getBackendChargesTax()));	
			paramTypes.add(0);
			params.add((txnObj.getCalBackendCharges()));	
			paramTypes.add(0);
			params.add((txnObj.getTransactionRbiPurpose()));	
			paramTypes.add(0);
			
			if("IN".equals(txnObj.getSendCountryCode()))
			{
				params.add(txnObj.getTcsAmount() == null ? "" : txnObj.getTcsAmount());	
				paramTypes.add(0);
				params.add(txnObj.getIsTCSApplied() == null ? "" : txnObj.getIsTCSApplied());	
				paramTypes.add(0);
				params.add(txnObj.getTCSTaxableAmt() == null ? "" : txnObj.getTCSTaxableAmt());	
				paramTypes.add(0);
				params.add(txnObj.getGstAmount() == null ? "" : txnObj.getGstAmount());	
				paramTypes.add(0);
			}
			
			params.add(txnObj.getSwiftChargeType() == null ? "" : txnObj.getSwiftChargeType());	
			paramTypes.add(0);
			params.add(txnObj.getPaymentDetails() == null ? "" : txnObj.getPaymentDetails());	
			paramTypes.add(0);
			params.add(txnObj.getTxnType() == null ? "" : txnObj.getTxnType());	
			paramTypes.add(0);
						
			if(null != txnObj.getQryMap() && txnObj.getQryMap().size() > 0)
			{
				if(txnObj.getQryMap().containsKey("Transactions"))
				{
					ArrayList<Object> tbData = txnObj.getQryMap().get("Transactions");
					if(null != tbData && tbData.size() >0)
					{
						ArrayList<String> dParams = (ArrayList<String>)tbData.get(1);
						ArrayList<Integer> dParamTypes = (ArrayList<Integer>)tbData.get(2);
						
						for(int i=0; i < dParams.size(); i++)
						{
							params.add(dParams.get(i));
							paramTypes.add(dParamTypes.get(i));
						}
					}
				}
			}
		
			Logger.log("generateTransactionQueries : " + insQry.toString() + "\nparams : " + params + "\ntxnObj.getQryMap() : " + txnObj.getQryMap(), "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//Transaction Table Query
			
			//Transaction KYC Calling Detail Query
			if(txnObj.isKycTimePresent())
			{
				insQry = new StringBuffer();
				
				insQry.append(" INSERT INTO TransactionKYCCallingDetails (	");
				insQry.append("		groupId,		");			
				insQry.append("		rgtn,			");
				insQry.append("		userId,			");
				insQry.append("		loginId,		");
				insQry.append("		createdDate,	");
				insQry.append("		callingDate,	");
				insQry.append("		timeFrom,		");
				insQry.append("		timeTo,			");
				insQry.append("		timeFrom1,		");
				insQry.append("		timeTo1,		");
				
				insQry.append("		senderCallingDate,	");
				insQry.append("		senderTimeFrom,		");
				insQry.append("		senderTimeFrom1,	");
				insQry.append("		senderTimeZone)		");
				
				insQry.append(" VALUES (	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? , ");
				insQry.append(" ? ,	");
				insQry.append(" " + currentdatetime + " ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");				
				insQry.append(" ? ,	");
				
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");				
				insQry.append(" ? )	");
	
				txnQuries.add(insQry.toString());
	
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				params.add(txnObj.getKycCallingDate());
				paramTypes.add(2);
				params.add(txnObj.getKycFromTime());
				paramTypes.add(0);
				params.add(txnObj.getKycToTime());
				paramTypes.add(0);
				params.add(txnObj.getKycFromTime1());
				paramTypes.add(0);
				params.add(txnObj.getKycToTime1());
				paramTypes.add(0);
				
				params.add(txnObj.getKycSenderCallingDate());
				paramTypes.add(0);
				params.add(txnObj.getKycSenderTimeFrom());
				paramTypes.add(0);
				params.add(txnObj.getKycSenderTimeFrom1());
				paramTypes.add(0);
				params.add(txnObj.getKycSenderTimeZone());
				paramTypes.add(0);
				
				Logger.log("generateTransactionQueries : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
	
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}			
			//Transaction KYC Calling Detail Query
			
			//Customer Risk Limit
			if(!txnObj.isGlobalRiskLimitApplicable())
			{				
				insQry = new StringBuffer();
				
				insQry.append(" UPDATE GroupCustomerRiskLimitRules	"); 
				insQry.append("	SET isActive = 'N'				"); 
				insQry.append(" WHERE							"); 
				insQry.append("		groupId				= ?		"); 
				insQry.append(" AND	userId				= ?		");
				insQry.append(" AND	sendCountryCode		= ?		");
				insQry.append(" AND	sendCurrencyCode	= ?		");
				insQry.append(" AND	recvCountryCode		= ?		");
				insQry.append(" AND	recvCurrencyCode	= ?		");
				insQry.append(" AND	sendModeCode		= ?		");
				insQry.append(" AND	programCode			= ?		");
				insQry.append(" AND	roleId				= ?		");
				insQry.append(" AND	isActive			= 'Y'	");
				insQry.append(" AND	allowResetFlag		= 'Y'	");
				
				txnQuries.add(insQry.toString());
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
				paramTypes.add(0);				
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);				
				params.add(txnObj.getSendRoleId());
				paramTypes.add(0);
				
				Logger.log("GroupCustomerRiskLimitRules : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			
			//Customer Risk Limit
			
			//Check for SSN
			if(txnObj.getSsn() != null && !txnObj.getSsn().equals(""))
			{
				insQry		= new StringBuffer();
				
				insQry.append(" UPDATE Sender	SET		");
				insQry.append("		ssn			= ? 	");   
				insQry.append("	WHERE					");   
				insQry.append("		groupId		= ?		");   
				insQry.append("	AND	userId		= ?		");   
				//insQry.append("	AND	loginId		= ?		");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getSsn());
				paramTypes.add(0);
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				//params.add(txnObj.getSendLoginId());
				//paramTypes.add(0);
				
				Logger.log("generateTransactionQueries SSN : " + insQry.toString() + "\nparams : " + params, "RGTransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			//Check for SSN
			
			//Send Mode ACH/PAD Table Query
			if(txnObj.getSendModeCode().equals("ACH") || txnObj.getSendModeCode().equals("PAD"))
			{
				insQry = new StringBuffer();
			
				insQry.append(" INSERT INTO TxnAchDtls (	");
				insQry.append("		rgtn,					");			
				insQry.append("		achAccId,				");
				insQry.append("		routingNumber,			");
				insQry.append("		accountNo,				");
				insQry.append("		accountType,	  		");
				insQry.append("		bankName,				");
				insQry.append("		accountHolder,			");
				insQry.append("		isAccountVerified)		");
				insQry.append(" VALUES (					");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? , ");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? )	");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getAchAccId());
				paramTypes.add(0);
				params.add(txnObj.getRoutingNo());
				paramTypes.add(0);
				params.add(txnObj.getAchAccountNo()); //encDec.encryptE(txnObj.getAchAccountNo()));
				paramTypes.add(0);
				params.add(txnObj.getAchAccountType());
				paramTypes.add(0);
				params.add(txnObj.getAchBankName());
				paramTypes.add(0);
				params.add(txnObj.getAchAccountHolder()); //encDec.encryptE(txnObj.getAchAccountHolder()));
				paramTypes.add(0);
				params.add(txnObj.getIsAccountVerified());
				paramTypes.add(0);
				
				//Logger.log("generateTransactionQueries ACH : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			//Send Mode ACH/PAD Table Query
			
			//Send Mode WIRE Table Query
			//Removed  wire block as all modes except ach/pad will be stored in txnCipDetails
			//Send Mode WIRE Table Query

			//Send Mode IBTR Table Query
			//Removed  ibtr block as all modes except ach/pad will be stored in txnCipDetails
			//Send Mode IBTR Table Query
			
			//Send Mode CIP Table Query
			if(txnObj.getSendModeCode().equals("CIP") || txnObj.getSendModeCode().equals("IBTR") || txnObj.getSendModeCode().equals("WIRE"))
			{
				insQry = new StringBuffer();
			
				insQry.append(" INSERT INTO TxnCipDtls (	");
				insQry.append("		rgtn,					");
				insQry.append("		sendAccId,				");
				insQry.append("		bankName,				");
				insQry.append("		accountNo,				");
				insQry.append("		bankBranch,				");
				insQry.append("		traceNo,				");
				insQry.append("		swiftCode,				");
				insQry.append("		bsbCode,				");
				insQry.append("		countryCode,			");
				insQry.append("		accHolderName,			");	
				insQry.append("		sortCode				");	
				
				if(null != txnObj.getQryMap() && txnObj.getQryMap().size() > 0)
				{
					if(txnObj.getQryMap().containsKey("TxnCipDtls"))
					{
						ArrayList<Object> tbData = txnObj.getQryMap().get("TxnCipDtls");
						if(null != tbData && tbData.size() > 0)
						{
							ArrayList<String> columns = (ArrayList<String>)tbData.get(0);
							
							for(int i=0; i < columns.size(); i++)
							{
								insQry.append("		,"+columns.get(i)+"		");
							}
						}
					}
				}
				
				insQry.append(" )VALUES ( ");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? 	");
				
				if(null != txnObj.getQryMap() && txnObj.getQryMap().size() > 0)
				{
					if(txnObj.getQryMap().containsKey("TxnCipDtls"))
					{
						ArrayList<Object> tbData = txnObj.getQryMap().get("TxnCipDtls");
						if(null != tbData && tbData.size() >0)
						{
							ArrayList<String> columns = (ArrayList<String>)tbData.get(0);
							
							for(int i=0; i < columns.size(); i++)
							{
								insQry.append("		, ?	      ");
							}
						}
					}
				}
				
				insQry.append("    )	");
				
				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getSendAccId());
				paramTypes.add(0);
				params.add(txnObj.getSenderBankName());
				paramTypes.add(0);
				params.add(txnObj.getSenderAccountNo() == null ? "" : encDec.encryptE(txnObj.getSenderAccountNo()));
				paramTypes.add(0);
				params.add(txnObj.getSenderBankBranch());
				paramTypes.add(0);
				params.add(txnObj.getTraceNo());
				paramTypes.add(0);
				//added two fields for australia 
				params.add(txnObj.getSwiftCode());
				paramTypes.add(0);
				params.add(txnObj.getBsbCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSenderAccountHolder() == null ? "" :  encDec.encryptE(txnObj.getSenderAccountHolder()));
				paramTypes.add(0);	
				params.add(txnObj.getSortCode());
				paramTypes.add(0);
			
				if(null != txnObj.getQryMap() && txnObj.getQryMap().size() > 0)
				{
					if(txnObj.getQryMap().containsKey("TxnCipDtls"))
					{
						ArrayList<Object> tbData = txnObj.getQryMap().get("TxnCipDtls");
						if(null != tbData && tbData.size() >0)
						{
							ArrayList<String> dParams = (ArrayList<String>)tbData.get(1);
							ArrayList<Integer> dParamTypes = (ArrayList<Integer>)tbData.get(2);
							
							for(int i=0; i < dParams.size(); i++)
							{
								params.add(dParams.get(i));
								paramTypes.add(dParamTypes.get(i));
							}
						}
					}
				}
				
				Logger.log("generateTransactionQueries CIP : " + insQry.toString() + "\nparams : " + params, "RGTransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			//Send Mode CIP Table Query
			
			//Transaction Status Details Query
			insQry = new StringBuffer();
			
			insQry.append(" INSERT INTO TransactionStatusDetails (	");
			insQry.append("		rgtn,					");	
			insQry.append("		mandateType,			");
			insQry.append("		recordStatus,			");
			insQry.append("		updatedDate,			");
			insQry.append("		statusCode,				");
			
			if("AU".equalsIgnoreCase(txnObj.getSendGroupId()))
				insQry.append("		subStatusCode,		");
				
			insQry.append("		serviceTaxAmt,			");
			insQry.append("		eduCessTaxAmt,			");
			insQry.append("		highEduCessTaxAmt		");
			
			if(txnObj.getSendGroupId().equals("ALN"))
			{
				insQry.append("		,payAmount			");
				insQry.append("		,updatedBy			");
			}
			insQry.append("	)							");
			insQry.append(" VALUES (					");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" 'A',						");			
			insQry.append(" " + currentdatetime + " ,	");
			
			if(txnObj.getSendModeCode().equals("ACH") || txnObj.getSendModeCode().equals("PAD"))
			{
				if((txnObj.getIsAccountVerified()).equals("Y"))
					insQry.append(" '101',	"); //Transaction Booked
				else
					insQry.append(" '102',	"); //ACH Transit Active
			}
			else
			{
				insQry.append(" '101', 	"); //Transaction Booked
			}
			
			if("AU".equalsIgnoreCase(txnObj.getSendGroupId()))
				insQry.append(" '10101', 	"); 
			
			insQry.append(" ? ,		");
			insQry.append(" ? ,		");
			insQry.append(" ? 		");
			if(txnObj.getSendGroupId().equals("ALN"))
			{
				insQry.append("		,?				");
				insQry.append("		,?				");
			}
			insQry.append(" )						");

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
		
			params.add(txnObj.getRgtn());
			paramTypes.add(0);
			
			if("HDFC".equals(txnObj.getSendGroupId()) || "KCB".equals(txnObj.getSendGroupId()))
			{
				params.add("ANY");
				paramTypes.add(0);
			} 
			else 
			{
				params.add(txnObj.getMandateType());
				paramTypes.add(0);
			}			
			
			params.add(txnObj.getServTax());
			paramTypes.add(0);
			params.add(txnObj.getEduCessTax());
			paramTypes.add(0);
			params.add(txnObj.getHighEduCessTax());
			paramTypes.add(0);
			if(txnObj.getSendGroupId().equals("ALN"))
			{
				try {
					if(txnObj.getBackendChargesOn() != null && "RECV".equalsIgnoreCase(txnObj.getBackendChargesOn())) {
						Logger.log("\n 1624 TransactionProcessor.java : \n txnObj.getTransactionDestinationAmount() " + txnObj.getTransactionDestinationAmount() + " \n txnObj.getCalBackendCharges() :" + txnObj.getCalBackendCharges() + "\n txnObj.getSendAmtDecimals(): " + txnObj.getSendAmtDecimals() + "\n txnObj.getSendAmtRoundingOption(): " + txnObj.getSendAmtRoundingOption() , "TransactionProcessor.java", "backendCharges", null, Logger.INFO,txnObj.getSendGroupId());	
						
						BigDecimal transactionDestinationAmount =  new BigDecimal(txnObj.getTransactionDestinationAmount()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
						BigDecimal CalBackendCharges =  new BigDecimal(txnObj.getCalBackendCharges()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
						
						Logger.log("\n 1629 in payAmount: TxnDestAmt: "+ transactionDestinationAmount + " CBE: " + CalBackendCharges , "TransactionProcessor.java", "backendCharges", null, Logger.INFO,txnObj.getSendGroupId());
					
						params.add("" + transactionDestinationAmount.subtract(CalBackendCharges));
						paramTypes.add(0);
					}else {
						params.add(txnObj.getTransactionDestinationAmount());
						paramTypes.add(0);
					}
				}catch(Throwable t)
				{
					Logger.log(" 1639 Error in payAmount: " + "[" + txnObj.getTransactionDestinationAmount() + " - " + txnObj.getCalBackendCharges() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());
					params.add(txnObj.getTransactionDestinationAmount());
					paramTypes.add(0);
				}
				Logger.log("\n 1643 in pend else" , "TransactionProcessor.java", "backendCharges", null, Logger.INFO,txnObj.getSendGroupId());
				
				params.add(txnObj.getAgentId());
				paramTypes.add(0);
			}
						
			Logger.log("generateTransactionQueries : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//Transaction Status Details Query
	
			//Transaction KYC Details Query
			insQry = new StringBuffer();
			
			insQry.append(" INSERT INTO TxnKYCDtls(				");			
			insQry.append("		rgtn,							"); //0 
			insQry.append("		groupId,						"); //1     
			insQry.append("		userId,							"); //2    
			insQry.append("		loginId,						"); //3    
			insQry.append("		sendCountry,					"); //4   
			insQry.append("		recvCountry,					"); //5   
			insQry.append("		sourceOFFunds,			 		"); //6   
			insQry.append("		createdBy,						"); //7
			insQry.append("		createdDate						"); 
			insQry.append("		) VALUES (						"); 
			insQry.append("     ? ,? , ? , ? , ? ,?, ? ,?, " + currentdatetime + ") ");
			
			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(txnObj.getRgtn());
			paramTypes.add(0);
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSourceOfFund());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			Logger.log("generateTransactionQueries TxnKycDtls : " + insQry.toString() + " params : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
			
			//Transaction Technical Details Query
			
			ArrayList ipData = new ArrayList();
			ipData.add(txnObj.getIpAddress());
			ipData.add(txnObj.getSendGroupId());
			ipData.add(txnObj.getUserIPData());
			
			ArrayList ipResult = new ArrayList();
			RGUser rgUser      = new RGUser();
			
			try
			{
				ipResult = rgUser.getIPCountryStateCityZipData(ipData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in processTransaction getIPCountryStateCityZipData for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvGroupId() + ", " + txnObj.getRecvLoginId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + ", " + txnObj.getIpAddress() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				ipData = null;
			}

			insQry = new StringBuffer();
			
			insQry.append(" INSERT INTO TransactionTechnicalDetails (	");
			insQry.append("		rgtn,			");			
			insQry.append("		groupId,		");
			insQry.append("		webName,		");
			insQry.append("		txnType,		");
			insQry.append("		deviceDetails,	");
			insQry.append("		deviceModel,	");
			
			if(ipResult != null && ipResult.size() > 0)
			{
				insQry.append("		country_code,	");
				insQry.append("		country_name,	");
				insQry.append("		region,			");
				insQry.append("		city,			");
				insQry.append("		latitude,		");
				insQry.append("		longitude,		");
				insQry.append("		zipcode,		");				
				insQry.append("		time_zone,		");
				insQry.append("		isp_name,		");
				insQry.append("		domain_name,	");
				insQry.append("		netspeed,		");
				insQry.append("		idd_code,		");
				insQry.append("		area_code,		");
			}

			insQry.append("		ipAddress, sessionId, ulId, channelId)		");
			insQry.append(" VALUES (			");
			insQry.append(" ? ,	");
			insQry.append(" ? ,	");
			insQry.append(" ? ,	");
			insQry.append(" ? ,	");
			insQry.append(" ? ,	");
			insQry.append(" ? ,	");

			if(ipResult != null && ipResult.size() > 0)
			{
				insQry.append(" ? ,	 ? ,  ? ,  ? ,	 ? ,  ? , ");
				insQry.append(" ? ,	 ? ,  ? ,  ? ,	 ? ,  ? , ? , ");
			}

			insQry.append(" ? , ?, ?, ?)	");

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
		
			params.add(txnObj.getRgtn());
			paramTypes.add(0);
			params.add(txnObj.getSendGroupId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getWebName());
			paramTypes.add(0);
			params.add(txnObj.getTxnType());
			paramTypes.add(0);
			params.add(txnObj.getDeviceDetails());
			paramTypes.add(0);
			params.add(txnObj.getDeviceModel());
			paramTypes.add(0);

			if(ipResult != null && ipResult.size() > 0)
			{				
				String ipCountryCode = ((String[]) ipResult.get(0))[2];
				
				if(ipCountryCode != null && ipCountryCode.equals("UK"))
					ipCountryCode = "GB";
				
				params.add(ipCountryCode);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[3]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[4]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[5]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[6]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[7]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[8]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[9]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[10]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[11]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[12]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[13]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[14]);
				paramTypes.add(0);
			}

			params.add(txnObj.getIpAddress());
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.SESSIONID)); //		txnObj.getSessionId());
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add(txnObj.getChannelId());
			paramTypes.add(0);

			ipResult = null;
			rgUser	 = null;
			
			Logger.log("generateTransactionQueries : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//Transaction Technical Details Query

			//Transaction Limit Details Query
			if(txnObj.getSendGroupId().equals("ALN")) 
			{
				insQry = new StringBuffer();
				
				insQry.append(" UPDATE SenderTransactionDetails 	");
				insQry.append("	SET									");	
								
				insQry.append("		pendingAmt = pendingAmt + ? ,	");			
				insQry.append("		pendingTxns  = pendingTxns + 1	");
				insQry.append(" WHERE 							"); 
				insQry.append("		groupId				= ?		"); 
				insQry.append(" AND	userId				= ?		");
				//insQry.append(" AND	loginId				= ?		");
				insQry.append(" AND	sendCountryCode		= ?		");
				insQry.append(" AND	sendCurrencyCode	= ?		");
				insQry.append(" AND	recvCountryCode		= ?		");
				insQry.append(" AND	recvCurrencyCode	= ?		");
				insQry.append(" AND	roleId				= ?		");
				insQry.append(" AND	sendModeCode		= ?		");
				insQry.append(" AND	programCode			= ?		");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				if(null != txnObj.getLimitSendAmount() && !"".equals(txnObj.getLimitSendAmount()))
				{
					if("N".equals(limitWithFeeFlag))
					{
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
					}
					else
					{
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
					}
				}
				else
				{
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
				}
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				//params.add(txnObj.getSendLoginId());
				//paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getSendRoleId());
				paramTypes.add(0);
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);
				
				Logger.log("generateTransactionQueries Transaction Limit Details Query : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				//Transaction Limit Details Query
			} else {
				
			
			insQry = new StringBuffer();
			
			insQry.append(" UPDATE SenderTransactionDetails 	");
			insQry.append("	SET									");	
			
			if(limitApplicableFlag.equals("B"))
			{
				insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ ? ,	");
				insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,	");
				insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ ? ,	");
				insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,	");
				insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ ? ,	");
				insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,	");
				insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ ? ,	");
				insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,	");
				insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + ? ,	");
				insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,	");
				insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ ? ,	");
				insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1,	");				
			}
			
			insQry.append("		pendingAmt = pendingAmt + ? ,	");			
			insQry.append("		pendingTxns  = pendingTxns + 1	");
			insQry.append(" WHERE 							"); 
			insQry.append("		groupId				= ?		"); 
			insQry.append(" AND	userId				= ?		");
			//insQry.append(" AND	loginId				= ?		");
			insQry.append(" AND	sendCountryCode		= ?		");
			insQry.append(" AND	sendCurrencyCode	= ?		");
			insQry.append(" AND	recvCountryCode		= ?		");
			insQry.append(" AND	recvCurrencyCode	= ?		");
			insQry.append(" AND	roleId				= ?		");
			insQry.append(" AND	sendModeCode		= ?		");
			insQry.append(" AND	programCode			= ?		");

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			if(null != txnObj.getLimitSendAmount() && !"".equals(txnObj.getLimitSendAmount()))
			{
				if(limitApplicableFlag.equals("B"))
				{
					if("N".equals(limitWithFeeFlag))
					{
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
					}
					else
					{
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
					}
				}
				
				if("N".equals(limitWithFeeFlag))
				{
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
				}
				else
				{
					params.add(txnObj.getLimitSendAmount());
					paramTypes.add(0);
				}
			}
			else
			{
				if(limitApplicableFlag.equals("B"))
				{
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
				}
				
				params.add(txnObj.getConvSendAmount());
				paramTypes.add(0);
			}
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			//params.add(txnObj.getSendLoginId());
			//paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
			params.add(txnObj.getSendModeCode());
			paramTypes.add(0);
			params.add(txnObj.getProgramCode());
			paramTypes.add(0);
			
			Logger.log("generateTransactionQueries Transaction Limit Details Query : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			//Transaction Limit Details Query
			}
			
			if(txnObj.getSendGroupId().equals("ALN")) 
			{
				
			//Start Transaction Receiver Limit Details Query
			insQry = new StringBuffer();
			
			insQry.append(" UPDATE ReceiverTransactionDetails 	");
			insQry.append("	SET									");	
			/*
			if(limitApplicableFlag.equals("B"))
			{
				insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ ? ,	");
				insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,	");
				insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ ? ,	");
				insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,	");
				insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ ? ,	");
				insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,	");
				insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ ? ,	");
				insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,	");
				insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + ? ,	");
				insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,	");
				insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ ? ,	");
				insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1,	");				
			}
			*/
			insQry.append("		pendingAmt = pendingAmt + ? ,	");			
			insQry.append("		pendingTxns  = pendingTxns + 1	");
			insQry.append(" WHERE 							"); 
			insQry.append("		groupId				= ?		"); 
			insQry.append(" AND	sendUserId			= ?		");
			insQry.append(" AND	recvNickName		= ?		");
			insQry.append(" AND	sendCountryCode		= ?		");
			insQry.append(" AND	sendCurrencyCode	= ?		");
			insQry.append(" AND	recvCountryCode		= ?		");
			insQry.append(" AND	recvCurrencyCode	= ?		");
			insQry.append(" AND	roleId				= ?		");
			insQry.append(" AND	sendModeCode		= ?		");
			insQry.append(" AND	programCode			= ?		");

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			/*if(null != txnObj.getLimitSendAmount() && !"".equals(txnObj.getLimitSendAmount()))
			{
				if(limitApplicableFlag.equals("B"))
				{
					if("N".equals(limitWithFeeFlag))
					{
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getConvSendAmount());
						paramTypes.add(0);
					}
					else
					{
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
						params.add(txnObj.getLimitSendAmount());
						paramTypes.add(0);
					}
				}
				
				if("N".equals(limitWithFeeFlag))
				{
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
				}
				else
				{
					params.add(txnObj.getLimitSendAmount());
					paramTypes.add(0);
				}
			}
			else
			{
				if(limitApplicableFlag.equals("B"))
				{
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
					params.add(txnObj.getConvSendAmount());
					paramTypes.add(0);
				}
				
				params.add(txnObj.getInterimRecvconvRate());
				paramTypes.add(0);
			}*/
			params.add(txnObj.getInterimRecvconvRate());
			paramTypes.add(0);
			
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getRecvNickName());
			paramTypes.add(0);
			//params.add(txnObj.getSendLoginId());
			//paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvRoleId());
			paramTypes.add(0);
			params.add(txnObj.getSendModeCode());
			paramTypes.add(0);
			params.add(txnObj.getProgramCode());
			paramTypes.add(0);
			
			Logger.log("\n 2546 generateTransactionQueries Transaction Receiver Limit Details Query : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//Transaction Limit Details Query
			}
			RGUtil rgutil = new RGUtil();
			String txnSrNo = rgutil.getSrNoFromRGTN(txnObj.getRgtn(),txnObj.getSendCountryCode());
			
			if (txnSrNo.equals("0001"))
			{
				//User Verification Details 0001 Insert Query
				insQry 		= new StringBuffer();					
				
				insQry.append("	INSERT INTO UserVerificationDetails	    "); 
				insQry.append("           (groupId,			      		"); 
				insQry.append("           userId,			      		"); 
				insQry.append("           loginId,			      		"); 
				insQry.append("           firstName,			      	"); 
				insQry.append("           lastName,			      		"); 
				insQry.append("           dob,				      		"); 
				insQry.append("           subPremise,			      	"); 
				insQry.append("           premise,			      		"); 
				insQry.append("           subStreet,			      	"); 
				insQry.append("           street,			      		"); 
				insQry.append("           subLocality,			      	"); 
				insQry.append("           locality,			      		"); 
				insQry.append("           postTown,			      		"); 
				insQry.append("           region,			      		"); 
				insQry.append("           pinCode,			      		"); 
				insQry.append("           state,			      		"); 
				insQry.append("           emailId,			      		"); 
				insQry.append("           passportNo,			      	"); 
				insQry.append("           passportIssuePlace,		    "); 
				insQry.append("           passportExpiryDt,		      	"); 
				insQry.append("           nationality,			      	"); 
				insQry.append("           mrzLine2,			      		"); 
				insQry.append("           PassportPersonalNo,		    "); 
				insQry.append("           drivingLicenseNo,		      	"); 
				insQry.append("           income,			      		"); 
				insQry.append("           martialStatus,		      	"); 
				insQry.append("           ssn,				      		"); 
				insQry.append("           dayTimePhone,			      	"); 
				insQry.append("           workTimePhone,		      	"); 
				insQry.append("           mobile,			      		"); 
				insQry.append("           profession,			      	"); 
				insQry.append("           nameOfOrganisation,		    "); 
				insQry.append("           designation,			      	"); 
				insQry.append("           otherSourceOfIncome,		    "); 
				insQry.append("           yearsInCurrentProfession,	    "); 
				insQry.append("           houseHoldIncome,		      	"); 
				insQry.append("		  	  amountOfOtherIncome,	      	"); 
				insQry.append("           otherDetailsType,		      	"); 
				insQry.append("           otherDetailsValue,		    "); 
				insQry.append("           countryCode,			      	"); 
				insQry.append("           createdBy,			      	"); 
				insQry.append("           createdDate,			      	"); 
				insQry.append("           updatedBy,			      	"); 
				insQry.append("           updatedDate,			      	"); 
				insQry.append("           nin,				      		"); 
				insQry.append("           sin,				      		"); 
				insQry.append("           middleName,		      		"); 
				insQry.append("           callingDate,		      		"); 
				insQry.append("           callingTime,		      		"); 
				insQry.append("           callingTime1,		      		"); 
				insQry.append("           senderCallingDate,		    "); 
				insQry.append("           senderTimeFrom,		      	"); 
				insQry.append("           senderTimeFrom1,		      	"); 				
				insQry.append("           senderTimeZone,	      		"); 
				insQry.append("           uniqueIdentifierType,	      	"); 
				insQry.append("           uniqueIdentifierValue)	    "); 
				insQry.append("	  (SELECT 			      				"); 
				insQry.append("			a.groupId,		      			"); 
				insQry.append("			a.userId,		      			"); 
				insQry.append("			a.loginId,		      			"); 
				insQry.append("			a.firstName,		      		"); 
				insQry.append("			a.lastName,		      			"); 
				insQry.append("			b.dob,			      			"); 
				insQry.append("			a.address1 subPremise,			"); 
				insQry.append("			a.address2 premise,				"); 
				insQry.append("			a.address3 subStreet,		   	"); 
				insQry.append("			a.street,		      			"); 
				insQry.append("			a.address4 subLocality,			"); 
				insQry.append("			a.address5 locality,			"); 
				insQry.append("			a.city postTown,	      		"); 
				insQry.append("			'' region,		      			"); 
				insQry.append("			a.zip pinCode,		   			"); 
				insQry.append("			a.state,		      			"); 
				insQry.append("			a.emailId,		      			"); 
				insQry.append("			a.passportNo,		      		"); 
				insQry.append("			a.passportIssuePlace,	      	"); 
				insQry.append("			a.passportExpiryDt,	      		"); 
				insQry.append("			a.nationality,		      		"); 
				insQry.append("			a.mrzLine2,		      			"); 
				insQry.append("			a.PassportPersonalNo,	      	"); 
				insQry.append("			a.drivingLicenseNo,	      		"); 
				insQry.append("			a.income,		      			"); 
				insQry.append("			'' martialStatus,	      		"); 
				insQry.append("			a.ssn,			      			"); 
				insQry.append("			a.telno dayTimePhone,	   		"); 
				insQry.append("			'' workTimePhone,	      		"); 
				insQry.append("			a.mobile,		     			"); 
				insQry.append("			'' profession,		      		"); 
				insQry.append("			'' nameOfOrganisation,	      	"); 
				insQry.append("			'' designation,		      		"); 
				insQry.append("			'' otherSourceOfIncome,	      	"); 
				insQry.append("			'' yearsInCurrentProfession,  	"); 
				insQry.append("			'' houseHoldIncome,	      		"); 
				insQry.append("			'' amountOfOtherIncome,	      	"); 
				insQry.append("			'' otherDetailsType,	      	"); 
				insQry.append("			'' otherDetailsValue,	      	"); 
				insQry.append("			a.countryCode,		      		"); 
				insQry.append("			'-7' createdBy,	      			"); 
				insQry.append("			" + currentdatetime + " createdDate,	      	"); 
				insQry.append("			'-7' updatedBy,	      			"); 
				insQry.append("			" + currentdatetime + " updatedDate,	      	"); 
				insQry.append("			a.nin,			      			"); 
				insQry.append("			a.sin,			      			"); 
				insQry.append("			a.middlename,	      			"); 
				insQry.append("			c.callingDate,	      			"); 
				insQry.append("			c.timeFrom,	      				"); 
				insQry.append("			c.timeFrom1,	      			"); 
				insQry.append("			c.senderCallingDate,	      	"); 
				insQry.append("			c.senderTimeFrom,	      		"); 
				insQry.append("			c.senderTimeFrom1,	      		"); 
				insQry.append("			c.senderTimeZone,	      		"); 
				insQry.append("			a.uniqueIdentifierType,    		"); 
				insQry.append("			a.uniqueIdentifierValue   		"); 
				insQry.append("	   FROM			      					"); 
				insQry.append("			SENDER a, UserMaster b,	      	"); 
				insQry.append("			TransactionKYCCallingDetails c	");	
				insQry.append("	   WHERE 			      				"); 
				insQry.append("			a.groupId 	= b.groupId	      	"); 
				insQry.append("	   AND	a.userId 	= b.userId	   		"); 
				//insQry.append("	   AND	a.loginId 	= b.loginId	      	"); 
				insQry.append("	   AND	a.groupId 	= c.groupId	      	"); 
				insQry.append("	   AND	a.userId 	= c.userId	      	"); 
				insQry.append("	   AND	a.loginId 	= c.loginId	      	"); 
				insQry.append("	   AND	a.groupId = ?		      		"); 
				insQry.append("	   AND	a.userId  = ? 					");
				//insQry.append("	   AND	a.loginId = ?	     			");
				insQry.append("	   AND	c.rgtn = ? )	    			");
								
				txnQuries.add(insQry.toString());
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				//params.add(txnObj.getSendLoginId());
				//paramTypes.add(0);
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				Logger.log("generateTransactionQueries UserVerificationDetails Details Query : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
				
				//Update First Txn Date
				insQry		= new StringBuffer();
				
				insQry.append(" UPDATE Sender	SET		");
				insQry.append("		fistTxnDate	= " + currentdatetime + "");   
				insQry.append("	WHERE					");   
				insQry.append("		groupId		= ?		");   
				insQry.append("	AND	userId		= ?		");   
				//insQry.append("	AND	loginId		= ?		");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();				
			
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				//params.add(txnObj.getSendLoginId());
				//paramTypes.add(0);
				
				Logger.log("Update First Txn Date : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			
			Boolean isNewTxn = false;
			
			if(!txnSrNo.equals("0001"))
			{
				try
				{
					isNewTxn = new GroupCustomerRiskLimit().isCustNewTxn(txnObj.getSendGroupId(), txnObj.getSendLoginId(), txnObj.getSendCountryCode());
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling isCustNewTxn()", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());				
				}
			}
						
			if(txnSrNo.equals("0001") || isNewTxn || txnObj.isVerificationRequired())
			{
				insQry 		= new StringBuffer();					
				
				insQry.append("	INSERT INTO UserVerificationRequest		"); 
				insQry.append("		   (groupId,						"); 
				insQry.append("		   userId,							"); 
				insQry.append("		   loginId,							"); 
				insQry.append("		   rgtn,							"); 
				insQry.append("		   mobileNumber,					"); 
				insQry.append("		   gender,							"); 
				insQry.append("		   forename,						"); 
				insQry.append("		   middlename,						"); 
				insQry.append("		   surname,							"); 
				insQry.append("		   emailAddress,					"); 
				insQry.append("		   ipAddress,						"); 
				insQry.append("		   dlNumber,						"); 
				insQry.append("		   dlMailSort,						"); 
				insQry.append("		   dateOfBirth,						"); 
				insQry.append("		   buildingName,					"); 
				insQry.append("		   buildingNumber,					"); 
				insQry.append("		   flatNumber,						"); 
				insQry.append("		   street,							"); 
				insQry.append("		   city,							"); 
				insQry.append("		   county,							"); 
				insQry.append("		   postCode,						"); 
				insQry.append("		   country,							"); 
				insQry.append("		   homePhone,						"); 
				insQry.append("		   nin,								"); 
				insQry.append("		   mrzLine2,						");//passportMRZ
				insQry.append("		   accNumber,						");
				insQry.append("		   accType,							");
				insQry.append("		   sortCode,						");
				insQry.append("		   bankName,						");				
				insQry.append("		   postedFlag,						"); 
				insQry.append("		   createdDate,						"); 
				insQry.append("		   sin,								"); 
				insQry.append("		   uniqueIdentifierType,			"); 
				insQry.append("		   uniqueIdentifierValue)			"); 
				insQry.append("		 (SELECT							"); 
				insQry.append("			a.groupId,						"); 
				insQry.append("			a.userId,						"); 
				insQry.append("			a.loginId,						"); 
				insQry.append("			? rgtn,							"); 
				insQry.append("			a.mobile,						"); 
				insQry.append("			b.gender,						"); 
				insQry.append("			a.firstName forename,			"); 
				insQry.append("			a.middlename,					"); 
				insQry.append("			a.lastName surname,				"); 
				insQry.append("			a.emailId emailAddress,			"); 
				insQry.append("			?,								"); //ipAddress
				insQry.append("			a.drivingLicenseNo dlNumber,	"); 
				insQry.append("			'false' dlMailSort,				"); 
				insQry.append("			b.dob dateOfBirth,				"); 
				insQry.append("			a.address2 buildingName,		"); 
				insQry.append("			a.address1 buildingNumber,		"); 
				insQry.append("			a.address3 flatNumber,			"); 
				insQry.append("			a.street street,				"); 
				insQry.append("			a.city,							"); 
				insQry.append("			a.state county,					"); 
				insQry.append("			a.zip postCode,					"); 
				insQry.append("			? ,								"); //country
				insQry.append("			a.telno homePhone,				"); 
				insQry.append("			a.nin,							"); 
				insQry.append("			a.mrzLine2 mrzLine2,			"); //passportMRZ
				insQry.append("			? ,								"); //accNumber
				insQry.append("			? ,								"); //accType
				insQry.append("			? ,								"); //sortCode
				insQry.append("			? ,								"); //bankName
				insQry.append("			'P' postedFlag,					"); 
				insQry.append("			" + currentdatetime + ",						"); 
				insQry.append("			a.sin,							"); 
				insQry.append("			a.uniqueIdentifierType,			"); 
				insQry.append("			a.uniqueIdentifierValue			"); 
				insQry.append("	   FROM									"); 
				insQry.append("			SENDER a, UserMaster b			"); 
				insQry.append("		WHERE								"); 
				insQry.append("			a.groupId = b.groupId			"); 
				//insQry.append("		AND a.loginId = b.loginId			"); 
				insQry.append("		AND a.userId  = b.userId			"); 
				insQry.append("		AND	a.groupId = ?					"); 
				//insQry.append("		AND	a.loginId = ?					"); 
				insQry.append("		AND	a.userId  = ?	)				");
								
				txnQuries.add(insQry.toString());
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getIpAddress());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				
				if (txnObj.getSendModeCode().equalsIgnoreCase("CIP") || txnObj.getSendModeCode().equalsIgnoreCase("IBTR")) {
					
					params.add(txnObj.getSenderAccountNo());//accNumber
					paramTypes.add(0);				
					params.add("");//accType
					paramTypes.add(0);				
					params.add("");//sortCode
					paramTypes.add(0);				
					params.add(txnObj.getSenderBankName());//bankName
					paramTypes.add(0);				
				}
				else if (txnObj.getSendModeCode().equalsIgnoreCase("ACH") || txnObj.getSendModeCode().equals("PAD")) {
					
					params.add(txnObj.getAchAccountNo());//accNumber
					paramTypes.add(0);				
					params.add(txnObj.getAchAccountType());//accType
					paramTypes.add(0);
					params.add(txnObj.getRoutingNo());//sortCode
					paramTypes.add(0);			
					params.add(txnObj.getAchBankName());//bankName
					paramTypes.add(0);				
				}
				else {
					
					params.add("");//accNumber
					paramTypes.add(0);				
					params.add("");//accType
					paramTypes.add(0);				
					params.add("");//sortCode
					paramTypes.add(0);				
					params.add("");//bankName
					paramTypes.add(0);				
				}
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);				
				//params.add(txnObj.getSendLoginId());
				//paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				Logger.log("generateTransactionQueries UserVerificationRequest Details Query : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());				
			}	
			
			//Promo Details Check
			
			//if promo code is set then only you will get promo benefits - here promo code is mandetory
			if(null != txnObj.getPromoCode() && !("").equals(txnObj.getPromoCode()))
			{
				PromoDataObj promoObj = new PromoDataObj();
	
				promoObj.setSendGroupId(txnObj.getSendGroupId());
				promoObj.setSendUserId(txnObj.getSendUserId());
				promoObj.setSendLoginId(txnObj.getSendLoginId());
				promoObj.setPromoEvent("B");
	
				promoObj.setRgtn(txnObj.getRgtn());
				
				if("XR".equals(txnObj.getSendGroupId()))
				{
					promoObj.setTransactionAmount(txnObj.getEnteredAmount());
				}
				else
				{
					promoObj.setTransactionAmount(txnObj.getTransactionAmount());
				}
				promoObj.setPromoCode(txnObj.getPromoCode() == null ? "" : txnObj.getPromoCode());
	
				promoObj.setSendCountryCode(txnObj.getSendCountryCode());
				promoObj.setSendCurrencyCode(txnObj.getSendCurrencyCode());
				promoObj.setRecvCountryCode(txnObj.getRecvCountryCode());
				promoObj.setRecvCurrencyCode(txnObj.getRecvCurrencyCode());
				promoObj.setSendModeCode(txnObj.getSendModeCode());
				promoObj.setProgramCode(txnObj.getProgramCode());
				promoObj.setReceiveModeCode(txnObj.getReceiveModeCode());
				promoObj.setSendRoleId(txnObj.getSendRoleId());
				promoObj.setSendCategoryId(txnObj.getSendCategoryId());
				promoObj.setSendChannelId(txnObj.getChannelId());
				
				promoObj.setRecvBankId(receiverDtl[26]);
				
				PromoCode pc = new PromoCode();
				ArrayList promoResult = new ArrayList();
	
				try
				{
					promoObj = pc.computePromo(promoObj);
					promoResult = promoObj.getPromoResult();
					
					if(promoResult != null && promoResult.size() > 0)
					{	
						for (int i = 0; i < promoResult.size(); i++) 
						{
							String [] temp	= (String [])promoResult.get(i);
	
							insQry = new StringBuffer();
								
							insQry.append(" INSERT INTO PromoBenefits (	");
							insQry.append(" rgtn,						");			
							insQry.append(" promoId,					");		
							insQry.append(" promoEvent,					");		
							insQry.append(" promoType,					");		
							insQry.append(" value,						");			
							insQry.append(" flatPercFlag,				");		
							insQry.append(" eligibilityCode,			");		
							insQry.append(" eligibilityPromoValue,		");	
							insQry.append(" eligibilityValue,			");	
							insQry.append(" promoPriority,				");		
							insQry.append(" createdDate,				");
							insQry.append(" isActive) VALUES (			");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" ? ,							");
							insQry.append(" " + currentdatetime + ",					");
							insQry.append(" 'Y')						");
	
							txnQuries.add(insQry.toString());
							
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
	
							params.add(temp[0]);//rgtn
							paramTypes.add(0);
							params.add(temp[1]);//promoId
							paramTypes.add(0);
							params.add(temp[2]);//promoEvent
							paramTypes.add(0);
							params.add(temp[3]);//promoType
							paramTypes.add(0);
							params.add(temp[4]);//value
							paramTypes.add(0);
							params.add(temp[5]);//flatPercFlag
							paramTypes.add(0);
							params.add(temp[6]);//eligibilityCode
							paramTypes.add(0);
							params.add(temp[7]);//eligibilityPromoValue
							paramTypes.add(0);
							params.add(temp[8]);//eligibilityValue
							paramTypes.add(0);
							params.add(temp[9]);//promoPriority
							paramTypes.add(0);
	
							paramsList.add(params);
							paramTypesList.add(paramTypes);
						} 
					}
					
					promoResult = null;
				}
				catch(Throwable t)
				{
					Logger.log("Error in computePromo for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvGroupId() + ", " + txnObj.getRecvLoginId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + ", " + txnObj.getPromoCode() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}	
				finally
				{
					promoResult = null;
					promoObj = null;
					pc = null;
				}
			}
			//Promo Details Check
			
			//Agent Module starts
			if(txnObj.isAgentTranFlag())
			{
				Logger.log("Calling addTransactionAgentDtls", "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
				addTransactionAgentDtls(txnObj);
			}
			//Agent Module ends
			
			//Logger.log("txnObj one txn check :"+txnObj.toString(), "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
			
			if(("ALN".equalsIgnoreCase(txnObj.getSendGroupId()) || "OB".equalsIgnoreCase(txnObj.getSendGroupId())) && (!"".equalsIgnoreCase(txnObj.getSenderDocUpdId()) || !"".equalsIgnoreCase(txnObj.getReceiverDocUpdId())))
			{
				if(txnObj.getReceiverDocUpdId()==null)
					txnObj.setReceiverDocUpdId("");

				Logger.log("Before split :txnObj.getSenderDocUpdId() :"+txnObj.getSenderDocUpdId(), "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
				
				int txnRiskDocUploadCnt = 0;
				String[] senderDocIdList = txnObj.getSenderDocUpdId().split(",");
				String[] receiverDocIdList = txnObj.getReceiverDocUpdId().split(",");
				if(senderDocIdList.length <= 0) {
					Logger.log("No data found in sender document upload parameter", "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
				}
				
				if(receiverDocIdList.length <= 0) {
					Logger.log("No data found in receiver document upload parameter", "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
				}
				
				if(senderDocIdList.length > receiverDocIdList.length)
					txnRiskDocUploadCnt = senderDocIdList.length;
				else
					txnRiskDocUploadCnt = receiverDocIdList.length;
				
				if(txnRiskDocUploadCnt >= 1)
				{
					for (int i = 0; i < txnRiskDocUploadCnt; i++)
					{
						insQry = new StringBuffer();
					
						insQry.append(" INSERT INTO TxnRiskDocUploadDetails (	");
						insQry.append(" groupId,								");	
						insQry.append(" RGTN,									");	
						insQry.append(" sendUserId,								");	
						insQry.append(" recvNickName,							");	
						insQry.append(" srduId,									");	
						insQry.append(" rrduId,									");	
						insQry.append(" createdBy ,								");		
						insQry.append(" createdUlId ,							");		
						insQry.append(" createdDate,							");	
						insQry.append(" isActive) VALUES (			");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" " + currentdatetime + ",	");
						insQry.append(" 'Y')						");

						txnQuries.add(insQry.toString());
					
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
	
						params.add(txnObj.getSendGroupId());//groupId
						paramTypes.add(0);
						params.add(txnObj.getRgtn());//rgtn
						paramTypes.add(0);
						params.add(txnObj.getSendUserId());//sendUserId
						paramTypes.add(0);
						params.add(txnObj.getRecvNickName().toUpperCase());//recvNickname
						paramTypes.add(0);
						if(i<senderDocIdList.length)
						{
							params.add(senderDocIdList[i]);//senderDocIdList
							paramTypes.add(0);
						}
						else
						{
							params.add("");//senderDocIdList
							paramTypes.add(0);
						}
						
						if(i<receiverDocIdList.length)
						{
							params.add(receiverDocIdList[i]);//receiverDocIdList
							paramTypes.add(0);
						}
						else
						{
							params.add("");//receiverDocIdList
							paramTypes.add(0);
						}
						params.add(txnObj.getAgentId());//value
						paramTypes.add(0);
						params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
						paramTypes.add(0);
	
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						Logger.log("after split :txnObj.getSenderDocUpdId() :"+txnObj.getSenderDocUpdId()+" query :"+insQry.toString()+":: paramsList :"+paramsList, "TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
					}
				}

				
			}
			
			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
			{
				if(!"".equalsIgnoreCase(txnObj.getAuthSignId()))
				{
					 
					insQry = new StringBuffer();
					
					insQry.append(" INSERT INTO TxnCorporateDetails  (	");
					insQry.append(" groupId,								");	
					insQry.append(" RGTN,									");	
					insQry.append(" authSignId    ,							");	
	 				insQry.append(" createdBy ,								");		
	 				insQry.append(" createdDate							");	
					insQry.append(" ) VALUES (					");
					insQry.append(" ? ,							");
					insQry.append(" ? ,							");
					insQry.append(" ? ,							");
					insQry.append(" ? ,							"); 				 
					insQry.append(" " + currentdatetime + "		");
					insQry.append(" )							");
					
					txnQuries.add(insQry.toString());
				
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add(txnObj.getSendGroupId());//groupId
					paramTypes.add(0);
					params.add(txnObj.getRgtn());//rgtn
					paramTypes.add(0);
					params.add(txnObj.getAuthSignId());//sendUserId
					paramTypes.add(0);
					 
					params.add(txnObj.getSendLoginId());//value
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
				}
				
				if (null!=txnObj.getExRateToken() && !"".equals(txnObj.getExRateToken()))
				{				
					insQry = new StringBuffer();
					
					insQry.append(" UPDATE TxnIneterimParam		"); 
					insQry.append("	SET isQuoteUsed = 'Y'		"); 
					insQry.append(" WHERE						"); 
					insQry.append("	groupId		 = ?			"); 
					insQry.append(" AND	txnToken = ?			");
					
					txnQuries.add(insQry.toString());
					
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add(txnObj.getSendGroupId());
					paramTypes.add(0);
					params.add(txnObj.getExRateToken());
					paramTypes.add(0);
					
					Logger.log(" *** UPDATE TxnIneterimParam Query for Flag	: " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO,txnObj.getSendGroupId());
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
			}
			
			}else {
				Logger.log("Error in generateTransactionQueries : txnQuries : " , "TransactionProcessor.java", "Transaction", null, Logger.CRITICAL,txnObj.getSendGroupId());
				txnErrCode = "TXNERR1005";
				txnErrMsg = "Failed to generate Transaction reference number, please retry sending the transaction.";
			}
		}
		catch(Throwable t)
		{
			txnErrCode = "TXNERR1004";
			txnErrMsg  = "Error in generateTransactionQueries.";
			
			Logger.log("Error in generateTransactionQueries : txnQuries : " + txnQuries + "\nparamsList : " + paramsList + "\nparamTypesList : " + paramTypesList, "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,txnObj.getSendGroupId());

			txnQuries		= null;
			paramsList		= null;
			paramTypesList	= null;			
		}
		finally
		{
			insQry     = null;
			params 	   = null;
			paramTypes = null;		
		}
	}
	
	private String genrateReferenceNo(String sendGroupId, String sendCountryCode, String entityId) {
		// TODO Auto-generated method stub
		
		String l_txnRefNo = "";	
		Logger.log("2625 ALN call for Reference No sendCountryCode: "+sendCountryCode, "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);
		try {
			
			if(sendCountryCode!=null && !sendCountryCode.equals(""))
			{
			/*
				Country countryCntrl = new Country();
				ArrayList countryInformation = new ArrayList();
			
				try
				{
					countryInformation = countryCntrl.getCountryDetails(sendCountryCode,sendGroupId);
				}
				catch(Throwable t)
				{
					Logger.log("2636-1 ERROR: getCountryDetails() webAPI: ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, sendGroupId);
				}
			
				Logger.log("2641 countryInformation.size : "+countryInformation.size(), "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);
				if(countryInformation != null && countryInformation.size() > 0)
				{
					String [] temp	= (String [])countryInformation.get(0);			 
					l_txnRefNo		= "A" + ((temp[2] == null) ? "" : temp[2]);				
				}
			*/	
				l_txnRefNo		= "A" + ((sendCountryCode == null) ? "" : sendCountryCode);	
				Logger.log("2647 l_txnRefNo : "+l_txnRefNo, "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);
			}
		
			Logger.log("2650 l_txnRefNo : "+l_txnRefNo + " entityId: " + entityId, "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);
		
			if(entityId!=null && !entityId.equals(""))
			{
				
				ArrayList agencyInformation = new ArrayList();
				String agencyUniqueIdentifierValue = "";
				
				try
				{
					agencyInformation = getAgencyDetails(entityId,sendGroupId);
				}
				catch(Throwable t)
				{
					Logger.log("2669-1 ERROR: getCountryDetails() webAPI: ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, sendGroupId);
				}
			
				if(agencyInformation != null && agencyInformation.size() > 0)
				{
					String [] temp	= (String [])agencyInformation.get(0);			 
					agencyUniqueIdentifierValue		= (temp[0] == null) ? "" : temp[0];				
				}
				
				if ("ALN".equalsIgnoreCase(sendGroupId)) {

				    // Append YEAR last 2 digit (YY)
				    String year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR)).substring(2);
				    l_txnRefNo += year;

				    // Extract agencyUniqueIdentifierValue
				    if (agencyInformation != null && agencyInformation.size() > 0) {
				        String[] temp = (String[]) agencyInformation.get(0);
				        agencyUniqueIdentifierValue = (temp[0] == null) ? "" : temp[0];
				    }

				    // Taking Last 2 Chars from agncyUniqIdVal
				    if (agencyUniqueIdentifierValue.length() == 2) {
						agencyUniqueIdentifierValue = agencyUniqueIdentifierValue;
						} else if (agencyUniqueIdentifierValue.length() > 2) {
							agencyUniqueIdentifierValue =  agencyUniqueIdentifierValue.substring(agencyUniqueIdentifierValue.length() - 2);
						}

				    // Pad left with zeros to make it 2 digits if less then 2
				    int len = -1;
				    if (agencyUniqueIdentifierValue.length() < 2) {
				        len = 1 - agencyUniqueIdentifierValue.length();
				    }

				    for (int i = 0; i <= len; i++) {
				        agencyUniqueIdentifierValue = "0" + agencyUniqueIdentifierValue;
				    }

				    l_txnRefNo += agencyUniqueIdentifierValue;

				}
				
			else {
				if (agencyUniqueIdentifierValue.length() == 4) {
					agencyUniqueIdentifierValue = agencyUniqueIdentifierValue;
					} else if (agencyUniqueIdentifierValue.length() > 4) {
						agencyUniqueIdentifierValue =  agencyUniqueIdentifierValue.substring(agencyUniqueIdentifierValue.length() - 4);
					}
				
				Logger.log("2688 l_txnRefNo : "+l_txnRefNo + " agencyUniqueIdentifierValue: " + agencyUniqueIdentifierValue, "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);
				
				int len = -1;
				if(agencyUniqueIdentifierValue.length() < 4)
					len = 3 - agencyUniqueIdentifierValue.length();
			
				Logger.log("2658 l_txnRefNo : "+l_txnRefNo + " agencyUniqueIdentifierValue: " + agencyUniqueIdentifierValue, "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);

				for(int x=0; x <= len; x++)
				{
					agencyUniqueIdentifierValue = "0" + agencyUniqueIdentifierValue;
				}

				l_txnRefNo +=  agencyUniqueIdentifierValue;	
			
				Logger.log("2667 l_txnRefNo : "+l_txnRefNo, "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);
				}
			}
			
			int newRandomLen7 = 0;			
			/*
			 * do { newRandomLen7 = new SecureRandom().nextInt(10000000); } while
			 * (String.valueOf(newRandomLen7).length() < 7);
			 * 
			 * //l_txnRefNo += new SecureRandom().nextInt(10000000);
			 */
			
			try
			{
				newRandomLen7	= repository.GetRandomGenId_Transactions_txnRefNo_ALN(sendGroupId); 
				Logger.log("3422 newRandomLen7 : "+ newRandomLen7, "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);	
			}
			catch(Throwable t)
			{
			   Logger.log("Error in getRandomGenId", "RGSequence.java", "Transaction", t, Logger.CRITICAL, sendGroupId);		   
			}
			
			if(newRandomLen7 == -1) {
				l_txnRefNo = "" + newRandomLen7;	
			}else {
				l_txnRefNo += newRandomLen7;	
			} 	
		
			Logger.log("2671 l_txnRefNo : "+l_txnRefNo, "TransactionProcessor.java", "Transaction", null, Logger.INFO, sendGroupId);		
		}
		catch(Throwable t)
		{
			Logger.log("2678-1 ERROR: get ref no() : ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, sendGroupId);			
		}
		
		return l_txnRefNo;
	}

	private ArrayList getAgencyDetails(String entityId, String sendGroupId) {
		// TODO Auto-generated method stub
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT UNIQUEIDENTIFIERVALUE FROM AGENCYMASTER where AGENCYID = ? ");  
				
			params.add(entityId); 
			paramTypes.add(0);	
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, sendGroupId);
				Logger.log(" 2728 getAgencyDetails() selectQry : "+ selectQry + " params: " + params + " result size :" + result.size() , "TransactionProcessor.java", "Transaction", null, Logger.INFO,sendGroupId);	
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getAgencyDetails() ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,sendGroupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgencyDetails() ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,sendGroupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}

	public ArrayList getRgtnStatus(String rgtn, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT statusCode FROM TransactionStatusDetails where rgtn = ? ");  
				
			params.add(rgtn); 
			paramTypes.add(0);	
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getRgtnStatus() ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnStatus() ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	

	public ArrayList getPartnerTransactionIdDtls(String groupId, String partnerTransactionId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT rgtn,txnrefno FROM Transactions where sendGroupId = ? AND partnerTransactionId = ? ");  
			
			params.add(groupId); 
			paramTypes.add(0);	
			
			params.add(partnerTransactionId); 
			paramTypes.add(0);	
			
			try 
			{
				Logger.log("\n 2943TP43 in getPartnerTransactionIdDtls() selectQry: " + selectQry + " params: " + params , "TransactionProcessor.java", "Transactions", null, Logger.DEBUG,groupId);	
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getPartnerTransactionIdDtls() ", "TransactionProcessor.java", "Transactions", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getPartnerTransactionIdDtls() ", "TransactionProcessor.java", "Transactions", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getSuccessfulTxn(ArrayList showUserDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT 								");
		query.append("		a.rgtn,			              	");//0
		query.append("		b.statusCode				    ");//1
		query.append("		from						    ");		
		query.append("		TransactionS a,					");
		query.append("		TransactionStatusDetails b		");
		query.append("		where					        ");	//where 
		query.append("		a.sendLoginId		 = ?	   	");
		query.append(" AND	a.sendCountryCode	 = ?     	");
		query.append(" AND	a.sendGroupId 		 = ?	   	");
		query.append(" AND	a.rgtn = b.rgtn				   	");
		query.append(" AND b.statusCode NOT IN ('301', '105')  	");
	 
		params.add((String)showUserDetails.get(1));
		paramTypes.add(0);
		params.add((String)showUserDetails.get(2));
		paramTypes.add(0);
		params.add((String)showUserDetails.get(0));
		paramTypes.add(0);

			try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)showUserDetails.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in addUserDetails", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,((String)showUserDetails.get(0)));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" select isnull(sum(a.sendAmount),0)					");					
		query.append("		from transactions a,TransactionStatusDetails b 	");// 0   
		query.append("		where 											");// 1  
		query.append("		a.rgtn = b.rgtn 								");// 2
		query.append("		and a.sendGroupId = ? 							");// 3 
		query.append("		and b.recordstatus ='A'							");// 4 
		query.append("		and b.statusCode <= '152' 						");// 5
		query.append("		and a.sendCountryCode = ? 						");// 6   
		query.append("		and a.programCode like 'FER%'					");// 7  
														
		params.add((String)ferLimit.get(0));
		paramTypes.add(0);																			

		params.add((String)ferLimit.get(1));
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)ferLimit.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFERStatusLimit", "TransactionProcessor.java", "TransactionProcessor", t, Logger.CRITICAL, (String)ferLimit.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getFgdId(ArrayList showUserDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		String groupId = (String)showUserDetails.get(0);
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRES".equals(SQLRepository.getDatabaseType(groupId)))
		    query.append("SELECT ");
		else
		    query.append("SELECT TOP 1 ");

		query.append("a.senderIdInFGD, a.beneficiaryIdInFGD ");
		query.append("FROM TxnFGMDtls a ");
		query.append("WHERE a.userId = ? ");
		query.append("AND a.groupId = ? ");
		query.append("AND a.senderIdInFGD IS NOT NULL ");
		query.append("ORDER BY updateDate DESC ");

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		    query.append("FETCH FIRST 1 ROWS ONLY ");
		else if("POSTGRES".equals(SQLRepository.getDatabaseType(groupId)))
		    query.append("LIMIT 1 ");
	 
		//params.add((String)showUserDetails.get(1));
		//paramTypes.add(0);
		params.add((String)showUserDetails.get(2));
		paramTypes.add(0);
		params.add((String)showUserDetails.get(0));
		paramTypes.add(0);

			try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)showUserDetails.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getFgdId", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)showUserDetails.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}

	public int updateTxnFeeDtls(ArrayList feeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	Transactions  SET		");
			updQry.append("		groupTxnFee		= ?,		");
			updQry.append("		custTxnFee		= '0.00',	");
			updQry.append("		feeFlatPercFlag = 'F'		");
			updQry.append(" WHERE	sendGroupId = ?			");
			updQry.append(" AND		rgtn = ?				");

			params.add((String)feeData.get(2));
			paramTypes.add(0);
			params.add((String)feeData.get(0));
			paramTypes.add(0);
			params.add((String)feeData.get(1));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)feeData.get(0));	
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnFeeDtls", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)feeData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}
	
	public int updatePayModeTypeDtls(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	Transactions  SET		");
			updQry.append("		payModeType1		= ?,	");
			updQry.append("		payModeTypeCharges1	= ?		");
			updQry.append(" WHERE	sendGroupId 	= ?		");
			updQry.append(" AND		rgtn 			= ?		");

			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)txnData.get(0));	
		}
		catch(Throwable t)
		{
			Logger.log("Error in updatePayModeTypeDtls", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)txnData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}
	
	
	public int updatePartnerTransactionIdOfTxn(String groupId, String rgtn, String txnRefno, String extRefno)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	Transactions  SET		");
			updQry.append("		partnerTransactionId	= ?	");
			updQry.append(" WHERE	sendGroupId 		= ?	");
			updQry.append(" AND		rgtn 				= ?	");
			updQry.append(" AND		txnRefNo 			= ?	");

			params.add(extRefno);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			params.add(txnRefno);
			paramTypes.add(0);

			Logger.log("\n 3207TP07 updatePartnerTransactionIdOfTxn updQry : " + updQry + " params: " + params , "TransactionProcessor.java", "Transactions", null, Logger.DEBUG,groupId);
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);	
		}
		catch(Throwable t)
		{
			Logger.log("Error in updatePayModeTypeDtls", "TransactionProcessor.java", "Transactions", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}
	
	public int updateSenderRiskDocRGTN(String groupId, String rgtn, String docType, String docIdNumber, String expiryDate, String idIssueDate, String placeOfIssue)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	SenderRiskDocUploadDetails  SET		");
			updQry.append("		RGTN	= ?	");
			updQry.append(" WHERE	docType 		= ?	");
			updQry.append(" AND		docIdNumber 				= ?	");
			updQry.append(" AND		expiryDate 				= ?	");
			updQry.append(" AND		issueDate 			= ?	");
			updQry.append(" AND		idDocOrigin 			= ?	");
			updQry.append(" AND (rgtn is null OR rgtn=0)    ");

			params.add(rgtn);
			paramTypes.add(0);
			params.add(docType);
			paramTypes.add(0);
			params.add(docIdNumber);
			paramTypes.add(0);
			params.add(expiryDate);
			paramTypes.add(0);
			params.add(idIssueDate);
			paramTypes.add(0);
			params.add(placeOfIssue);
			paramTypes.add(0);

			Logger.log("\n 3453TP07 updateSenderRiskDocUpload RGTN updQry : " + updQry + " params: " + params , "TransactionProcessor.java", "Transactions", null, Logger.DEBUG,groupId);
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);	
		}
		catch(Throwable t)
		{
			Logger.log("Error in updatePayModeTypeDtls", "TransactionProcessor.java", "Transactions", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}

	public String getValidityDate(String txnCountryCode, String groupId)
	{
		RGUtil rgutil = new RGUtil();
		 
		String strBookingDate = "";

		SimpleDateFormat sdf12 = new SimpleDateFormat("yyyy-MM-dd");
		Date today = new java.util.Date();
		strBookingDate = sdf12.format(today);
		
		ArrayList holidayList = new ArrayList();
		ArrayList holidayListIN = new ArrayList();
		try
		{
			com.api.remitGuru.web.controller.RGUserController rgUserCntrl1 = new com.api.remitGuru.web.controller.RGUserController();
			holidayList = rgUserCntrl1.getHolidays(txnCountryCode, groupId);
			holidayListIN = rgUserCntrl1.getHolidays("IN", groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling getHolidays", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, groupId);
		}
		holidayList.addAll(holidayListIN);
		
		try 
		{
			strBookingDate = rgutil.calculateProcessingDate(strBookingDate,1,false,false,holidayList,groupId);
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");

			Date d2 = sdf1.parse(strBookingDate);
			sdf1.applyPattern("dd MMM yyyy");	
			strBookingDate = sdf1.format(d2);
		}
		catch (Throwable t)
		{
			Logger.log("Error in calculating strBookingDate", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, groupId);
			
		}
		return strBookingDate;
	}
	
	public int  addRecordToTxnGSTDtls(ArrayList requestData)
	{
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer insQry		                     = new StringBuffer();

		int insertResult		                     = -1;

		insQry.append(" INSERT INTO TxnGSTDtls (			");
		insQry.append("		rgtn,							");//0
		insQry.append("		taxableFee,						");//1
		insQry.append("		totalFeeTax,					");//2
		insQry.append("		taxPerc1,						");//3
		insQry.append("		taxPerc2,						");//4
		insQry.append("		taxPerc3,						");//5
		insQry.append("		taxPerc4,						");//6
		insQry.append("		taxPerc5,						");//7
		insQry.append("		finalFee	)					");//8
		insQry.append("	VALUES (?,?,?,?,?,?,?,?,?) 	        ");
		
		
		params.add((String)requestData.get(1));;
		paramTypes.add(0);
		params.add((String)requestData.get(2));
		paramTypes.add(0);
		params.add((String)requestData.get(3));
		paramTypes.add(0);
		params.add((String)requestData.get(4));
		paramTypes.add(0);
		params.add((String)requestData.get(5));
		paramTypes.add(0);
		params.add((String)requestData.get(6));
		paramTypes.add(0);
		params.add((String)requestData.get(7));
		paramTypes.add(0);
		params.add((String)requestData.get(8));
		paramTypes.add(0);
		params.add((String)requestData.get(9));
		paramTypes.add(0);

		try 
		{			
			insertResult = repository.executeQuery(insQry, params, paramTypes, (String)requestData.get(0));
		}
		catch (Throwable t) 
		{
			insertResult = -1;
			Logger.log("Error in updateUserTransactionStatus inner catch", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)requestData.get(0));
		}
		return insertResult;	
	}
	
	public int addTxnKycDtls(ArrayList insertInfo)
	{   
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)insertInfo.get(1));

		try
		{
			insQry.append(" INSERT INTO TxnKycDtls(				");			
			insQry.append("		rgtn,							"); //0 
			insQry.append("		groupId,						"); //1     
			insQry.append("		userId,							"); //2    
			insQry.append("		loginId,						"); //3    
			insQry.append("		sendCountry,					"); //4   
			insQry.append("		recvCountry,					"); //5   
			insQry.append("		occupation,						"); //6   
			insQry.append("		sourceOFFunds,			 		"); //7   
			insQry.append("		createdBy,						"); //8
			insQry.append("		createdDate,					"); //9
			insQry.append("		incomeDetails					"); //10
			insQry.append("		) VALUES (						"); 
			insQry.append("     ? ,? , ? , ? , ? ,?, ? ,?, ?, " + currentdatetime + ", ?) ");

			params.add((String)insertInfo.get(0));
			paramTypes.add(0);
			params.add((String)insertInfo.get(1));
			paramTypes.add(0);
			params.add((String)insertInfo.get(2));
			paramTypes.add(0);
			params.add((String)insertInfo.get(2));
			paramTypes.add(0);
			params.add((String)insertInfo.get(4));
			paramTypes.add(0);
			params.add((String)insertInfo.get(5));
			paramTypes.add(0);
			params.add((String)insertInfo.get(6));
			paramTypes.add(0);
			params.add((String)insertInfo.get(7));
			paramTypes.add(0);
			params.add((String)insertInfo.get(3));
			paramTypes.add(0);
			params.add((String)insertInfo.get(8));
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insertInfo.get(1));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in addTxnKycDtls catch execute query : "+t, "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)insertInfo.get(1));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in addTxnKycDtls Outer catch execute query : "+t, "TransactionProcessor.jsp", "Transaction", t, Logger.CRITICAL, (String)insertInfo.get(1));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public int insertTxnKycDtlsSbm(ArrayList insertInfo)
	{   
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)insertInfo.get(1));

		try
		{
			insQry.append(" INSERT INTO TxnKycDtls(				");
			insQry.append("		rgtn,							"); //0
			insQry.append("		groupId,						"); //1
			insQry.append("		userId,							"); //2
			insQry.append("		loginId,						"); //3
			insQry.append("		sendCountry,					"); //4
			insQry.append("		recvCountry,					"); //5
			insQry.append("		sourceOFFunds,			 		"); //6
			insQry.append("		createdBy,						"); //7
			insQry.append("		createdDate						"); //8
			insQry.append("		) VALUES (						"); 
			insQry.append("     ? , ? , ? , ? , ? , ?, ? , ?, " + currentdatetime + ") ");

			params.add((String)insertInfo.get(0));
			paramTypes.add(0);
			params.add((String)insertInfo.get(1));
			paramTypes.add(0);
			params.add((String)insertInfo.get(2));
			paramTypes.add(0);
			params.add((String)insertInfo.get(2));
			paramTypes.add(0);
			params.add((String)insertInfo.get(4));
			paramTypes.add(0);
			params.add((String)insertInfo.get(5));
			paramTypes.add(0);
			params.add((String)insertInfo.get(6));
			paramTypes.add(0);
			params.add((String)insertInfo.get(3));
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insertInfo.get(1));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTxnKycDtlsSbm catch execute query : "+t, "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)insertInfo.get(1));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in insertTxnKycDtlsSbm Outer catch execute query : "+t, "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)insertInfo.get(1));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public void addTransactionAgentDtls(TransactionDataObj txnObj) 
	{
		ArrayList<Object> params 		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes 	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		//int insertResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(txnObj.getSendGroupId());
		
		try 
		{
			insQry.append(" INSERT INTO TransactionAgentDetails(  	 ");	
			insQry.append("		groupId,							 ");
			insQry.append("	    rgtn,								 ");	 	
			insQry.append("	    agencyId,                            "); 	
			insQry.append("	    branchId,                            "); 	
			insQry.append("	    agentId,                             "); 	
			insQry.append("	    bankSendAmount,	                    ");		
			insQry.append("	    bankGroupTxnFee,                     ");
			insQry.append("	    bankIsGroupFeeApplicable,			 ");	
			insQry.append("	    bankCustTxnFee,                      ");
			insQry.append("	    bankIsCustFeeApplicable,             ");	
			insQry.append("	    bankFlatPercFlag,                    "); 	
			insQry.append("	    ancGroupTxnFee,                      "); 	
			insQry.append("     ancIsGroupFeeApplicable,             "); 	
			insQry.append("     ancCustTxnFee,                       ");	
			insQry.append("     ancIsCustFeeApplicable,              ");
			insQry.append("     ancFlatPercFlag,                     ");
			insQry.append("     bncGroupTxnFee,						 ");	
			insQry.append("     bncIsGroupFeeApplicable,             ");
			insQry.append("     bncCustTxnFee,                       ");	 	
			insQry.append("     bncIsCustFeeApplicable,              "); 	
			insQry.append("     bncFlatPercFlag,                     "); 	
			insQry.append("     bankConversionRate,                  ");
			insQry.append("     bankGroupTxnSpread,                  ");
			insQry.append("     bankIsGroupSpreadApplicable,         ");	
			insQry.append("     bankRgTxnSpread,                     ");
			insQry.append("	    bankIsRGSpreadApplicable,            ");	
			insQry.append("	    bankTotalspread,                     "); 	
			insQry.append("	    bankRateFlatPercFlag,                "); 	
			insQry.append("	    bankgroupConvSpread,                 "); 	
			insQry.append("	    bankIsGroupConvSpreadApplicabl,	     ");	
			insQry.append("	    bankRgConvSpread,                    ");
			insQry.append("     bankIsRGConvSpreadApplicable,        ");
			insQry.append("	    bankTotalConvSpread,				 ");	
			insQry.append("	    bankOutwardFlag,                     ");
			insQry.append("	    ancConversionRate,                   ");	 	
			insQry.append("	    ancGroupTxnSpread,                   "); 	
			insQry.append("	    ancIsGroupSpreadApplicable,          "); 	
			insQry.append("	    ancRgTxnSpread,                      "); 	
			insQry.append("     ancIsRGSpreadApplicable,             ");		
			insQry.append("     ancTotalspread,                      ");
			insQry.append("     ancRateFlatPercFlag,                 ");
			insQry.append("     ancgroupConvSpread,                  ");	
			insQry.append("     ancIsGroupConvSpreadApplicable,      ");
			insQry.append("     ancRgConvSpread,                     ");	
			insQry.append("     ancIsRGConvSpreadApplicable,         "); 	
			insQry.append("     ancTotalConvSpread,                  "); 	
			insQry.append("     bncConversionRate,                   "); 	
			insQry.append("     bncGroupTxnSpread,                   ");	
			insQry.append("     bncIsGroupSpreadApplicable,          ");
			insQry.append("     bncRgTxnSpread,                      ");
			insQry.append("     bncIsRGSpreadApplicable,             ");	
			insQry.append("     bncTotalspread,                      ");
			insQry.append("     bncRateFlatPercFlag,                 ");	 
			insQry.append("     bncgroupConvSpread,                  "); 	
			insQry.append("     bncIsGroupConvSpreadApplicable,      "); 	
			insQry.append("     bncRgConvSpread,                     "); 	
			insQry.append("     bncIsRGConvSpreadApplicable,         ");		
			insQry.append("     bncTotalConvSpread,                  ");
			
			insQry.append("     tlrGroupTxnFee,						 ");	
			insQry.append("     tlrIsGroupFeeApplicable,             ");
			insQry.append("     tlrCustTxnFee,                       ");	 	
			insQry.append("     tlrIsCustFeeApplicable,              "); 	
			insQry.append("     tlrFlatPercFlag,                     ");
			insQry.append("     tlrConversionRate,                   "); 	
			insQry.append("     tlrGroupTxnSpread,                   ");	
			insQry.append("     tlrIsGroupSpreadApplicable,          ");
			insQry.append("     tlrRgTxnSpread,                      ");
			insQry.append("     tlrIsRGSpreadApplicable,             ");	
			insQry.append("     tlrTotalspread,                      ");
			insQry.append("     tlrRateFlatPercFlag,                 ");	 
			insQry.append("     tlrgroupConvSpread,                  "); 	
			insQry.append("     tlrIsGroupConvSpreadApplicable,      "); 	
			insQry.append("     tlrRgConvSpread,                     "); 	
			insQry.append("     tlrIsRGConvSpreadApplicable,         ");		
			insQry.append("     tlrTotalConvSpread,                  ");
			
			insQry.append("     bankRangeType,		                  ");
			insQry.append("     bankMinRangeType,		              ");
			insQry.append("     bankMaxRangeType,		              ");
			insQry.append("     ancRangeType,		                  ");
			insQry.append("     ancMinRangeType,		              ");
			insQry.append("     ancMaxRangeType,		              ");
			insQry.append("     bncRangeType,		                  ");
			insQry.append("     bncMinRangeType,		              ");
			insQry.append("     bncMaxRangeType,		              ");
			insQry.append("     tlrRangeType,		                  ");
			insQry.append("     tlrMinRangeType,		              ");
			insQry.append("     tlrMaxRangeType,		              ");
			
			insQry.append("     createdBy,                           ");
			insQry.append("     createdDate,                         ");	
			insQry.append("     authorizedBy,                        ");
			insQry.append("     authorizedDate) VALUES               ");	
			insQry.append("      (	 ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");
			insQry.append("          ?,							     ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              ");		
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              ");		
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              ");
			insQry.append("          ?,                              ");	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              "); 	
			insQry.append("          ?,                              ");	
			insQry.append("          ? ,		                     ");
			
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			insQry.append("          ? ,		                     ");
			
			insQry.append("          ? ,		                     ");
			insQry.append("		"+currentdatetime+",	     ");
			insQry.append("		   	 ? ,	                         "); 
			insQry.append("		"+currentdatetime+")	     "); 
			
			
			
			params.add(txnObj.getSendGroupId()); //groupId					 
			paramTypes.add(0);
			params.add(txnObj.getRgtn()); //rgtn					 
			paramTypes.add(0);
			params.add(txnObj.getEntityId()); //agencyId					 
			paramTypes.add(0);
			params.add(txnObj.getBranchId()); //branchId					 
			paramTypes.add(0);
			params.add(txnObj.getAgentId()); //agentId					 
			paramTypes.add(0);
			params.add(txnObj.getTransactionAmount()); //bankSendAmount					 
			paramTypes.add(0);
			
			params.add(txnObj.getBankGroupTxnFee()); //bankGroupTxnFee					 
			paramTypes.add(0);
			params.add(txnObj.getBankIsGroupFeeApplicable()); //bankIsGroupFeeApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBankCustTxnFee()); //bankCustTxnFee					 
			paramTypes.add(0);
			params.add(txnObj.getBankIsCustFeeApplicable()); //bankIsCustFeeApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBankFlatPercFlag()); //bankFlatPercFlag					 
			paramTypes.add(0);
			params.add(txnObj.getAncGroupTxnFee()); //ancGroupTxnFee					 
			paramTypes.add(0);
			params.add(txnObj.getAncIsGroupFeeApplicable()); //ancIsGroupFeeApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getAncCustTxnFee()); //ancCustTxnFee					 
			paramTypes.add(0);
			params.add(txnObj.getAncIsCustFeeApplicable()); //ancIsCustFeeApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getAncFlatPercFlag()); //ancFlatPercFlag					 
			paramTypes.add(0);
			params.add(txnObj.getBncGroupTxnFee()); //bncGroupTxnFee					 
			paramTypes.add(0);
			params.add(txnObj.getBncIsGroupFeeApplicable()); //bncIsGroupFeeApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBncCustTxnFee()); //bncCustTxnFee					 
			paramTypes.add(0);
			params.add(txnObj.getBncIsCustFeeApplicable()); //bncIsCustFeeApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBncFlatPercFlag()); //bncFlatPercFlag					 
			paramTypes.add(0);
			params.add(txnObj.getBankConversionRate()); //bankConversionRate					 
			paramTypes.add(0);
			params.add(txnObj.getBankGroupTxnSpread()); //bankGroupTxnSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBankIsGroupSpreadApplicable()); //bankIsGroupSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBankRgTxnSpread()); //bankRgTxnSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBankIsRGSpreadApplicable()); //bankIsRGSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBankTotalspread()); //bankTotalspread					 
			paramTypes.add(0);
			params.add(txnObj.getBankRateFlatPercFlag()); //bankRateFlatPercFlag					 
			paramTypes.add(0);
			params.add(txnObj.getBankGroupConvSpread()); //bankgroupConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBankIsGroupConvSpreadApplicable()); //bankIsGroupConvSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBankRgConvSpread()); //bankRgConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBankIsRGConvSpreadApplicable()); //bankIsRGConvSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBankTotalConvSpread()); //bankTotalConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBankOutwardFlag()); //bankOutwardFlag					 
			paramTypes.add(0);
			params.add(txnObj.getAncConversionRate()); //ancConversionRate					 
			paramTypes.add(0);
			params.add(txnObj.getAncGroupTxnSpread()); //ancGroupTxnSpread					 
			paramTypes.add(0);
			params.add(txnObj.getAncIsGroupSpreadApplicable()); //ancIsGroupSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getAncRgTxnSpread()); //ancRgTxnSpread					 
			paramTypes.add(0);
			params.add(txnObj.getAncIsRGSpreadApplicable()); //ancIsRGSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getAncTotalspread()); //ancTotalspread					 
			paramTypes.add(0);
			params.add(txnObj.getAncRateFlatPercFlag()); //ancRateFlatPercFlag					 
			paramTypes.add(0);
			params.add(txnObj.getAncGroupConvSpread()); //ancgroupConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getAncIsGroupConvSpreadApplicable()); //ancIsGroupConvSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getAncRgConvSpread()); //ancRgConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getAncIsRGConvSpreadApplicable()); //ancIsRGConvSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getAncTotalConvSpread()); //ancTotalConvSpread					 
			paramTypes.add(0);
			
			params.add(txnObj.getBncConversionRate()); //bncConversionRate					 
			paramTypes.add(0);
			params.add(txnObj.getBncGroupTxnSpread()); //bncGroupTxnSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBncIsGroupSpreadApplicable()); //bncIsGroupSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBncRgTxnSpread()); //bncRgTxnSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBncIsRGConvSpreadApplicable()); //bncIsRGSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBncTotalspread()); //bncTotalspread					 
			paramTypes.add(0);
			params.add(txnObj.getBncRateFlatPercFlag()); //bncRateFlatPercFlag					 
			paramTypes.add(0);
			params.add(txnObj.getBncGroupConvSpread()); //bncgroupConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBncIsGroupConvSpreadApplicable()); //bncIsGroupConvSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBncRgConvSpread()); //bncRgConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getBncIsRGSpreadApplicable()); //bncIsRGConvSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getBncTotalConvSpread()); //bncTotalConvSpread					 
			paramTypes.add(0);
			
			params.add(txnObj.getTlrGroupTxnFee()); //tlrGroupTxnFee					 
			paramTypes.add(0);
			params.add(txnObj.getTlrIsGroupFeeApplicable()); //tlrIsGroupFeeApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getTlrCustTxnFee()); //tlrCustTxnFee					 
			paramTypes.add(0);
			params.add(txnObj.getTlrIsCustFeeApplicable()); //tlrIsCustFeeApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getTlrFlatPercFlag()); //tlrFlatPercFlag					 
			paramTypes.add(0);

			params.add(txnObj.getTlrConversionRate()); //tlrConversionRate					 
			paramTypes.add(0);
			params.add(txnObj.getTlrGroupTxnSpread()); //tlrGroupTxnSpread					 
			paramTypes.add(0);
			params.add(txnObj.getTlrIsGroupSpreadApplicable()); //tlrIsGroupSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getTlrRgTxnSpread()); //tlrRgTxnSpread					 
			paramTypes.add(0);
			params.add(txnObj.getTlrIsRGSpreadApplicable()); //tlrIsRGSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getTlrTotalspread()); //tlrTotalspread					 
			paramTypes.add(0);
			params.add(txnObj.getTlrRateFlatPercFlag()); //tlrRateFlatPercFlag					 
			paramTypes.add(0);
			params.add(txnObj.getTlrGroupConvSpread()); //tlrgroupConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getTlrIsGroupConvSpreadApplicable()); //tlrIsGroupConvSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getTlrRgConvSpread()); //tlrRgConvSpread					 
			paramTypes.add(0);
			params.add(txnObj.getTlrIsRGConvSpreadApplicable()); //tlrIsRGConvSpreadApplicable					 
			paramTypes.add(0);
			params.add(txnObj.getTlrTotalConvSpread()); //tlrTotalConvSpread					 
			paramTypes.add(0);
			
			
			params.add(txnObj.getBankRangeType()); //bankRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getBankMinRangeType()); //bankMinRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getBankMaxRangeType()); //bankMaxRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getAncRangeType()); //ancRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getAncMinRangeType()); //ancMinRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getAncMaxRangeType()); //ancMaxRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getBncRangeType()); //bncRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getBncMinRangeType()); //bncMinRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getBncMaxRangeType()); //bncMaxRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getTlrRangeType()); //tlrRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getTlrMinRangeType()); //tlrMinRangeType					 
			paramTypes.add(0);
			params.add(txnObj.getTlrMaxRangeType()); //tlrMaxRangeType					 
			paramTypes.add(0);
			
			params.add(txnObj.getSendUserId()); //createdBy					 
			paramTypes.add(0);
			params.add(txnObj.getAgentId()); //authorizedBy					 
			paramTypes.add(0);
			
			//Logger.log("Inside addTransactionAgentDtls insert query ::" + insQry + "\n param :: " + params + "\n paramTypes :: " + paramTypes,"TransactionProcessor.java", "Transaction", null, Logger.INFO, txnObj.getSendGroupId());
			
			
			txnQuries.add(insQry.toString());  //added in batch processing for Agent transaction audit trail
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			/*try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, txnObj.getSendGroupId());
				Logger.log("Inside addTransactionAgentDtls insert query ::" + insQry + "\n param :: " + params + "\n paramTypes :: " + paramTypes,"TransactionProcessor.java", "Transaction", null, Logger.INFO);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in addTransactionAgentDtls", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL);
				insertResult = -1;
			} 
			finally 
			{
				insQry = null;
				params = null;
				paramTypes = null;
			}*/
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in addTransactionAgentDtls", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, txnObj.getSendGroupId());
			//insertResult = -1;
			throw(t);
		}
		finally
		{
			insQry = null;
			params = null;
			paramTypes = null;
		}
	}	
	
	public int modifyFavourite(ArrayList<String> favouriteFlagData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)favouriteFlagData.get(0));

		updQry.append(" UPDATE 						");
		updQry.append(" 	Transactions 			");
		updQry.append(" SET							");
		updQry.append(" 	favoriteFlag   		= ?,");	
		updQry.append("		favouriteUpdatedDate = " + currentdatetime + " ");
		updQry.append(" WHERE 			 			");
		updQry.append(" 	sendgroupId	    = ? 	");
		updQry.append(" AND 			 			");
		updQry.append(" 	senduserId  	= ? 	");
		//updQry.append(" AND 			 			");
		//updQry.append(" 	sendloginId  	= ? 	");
		updQry.append(" AND 			 			");
		updQry.append(" 	rgtn  			= ? 	");		
		
		param.add((String)favouriteFlagData.get(3));
		paramTypes.add(0);
		param.add((String)favouriteFlagData.get(0));
		paramTypes.add(0);
		param.add((String)favouriteFlagData.get(2));
		paramTypes.add(0);
		//param.add((String)favouriteFlagData.get(1));
		//paramTypes.add(0);		
		param.add((String)favouriteFlagData.get(4));	
		paramTypes.add(0);
	
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)favouriteFlagData.get(0));
			Logger.log(" AddFavouriteFlag updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Transaction.java", "Transaction", null, Logger.INFO, (String)favouriteFlagData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is AddFavouriteFlag", "Transaction.java", "Transaction", t, Logger.CRITICAL, (String)favouriteFlagData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public int addPurposeDeclaration(ArrayList reqData)
	{
		StringBuffer insQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int insResult 								= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		insQry.append(" INSERT INTO PurposeDeclaration (	");
		insQry.append("		groupId,				");			
		insQry.append("		userId,					");
		insQry.append("		rgtn,					");
		insQry.append("		purposeId,				");
		insQry.append("		declaredDate,	  		");
		insQry.append("		isNRIAccount,			");
		insQry.append("		immovableProperty,		");
		insQry.append("		isImmovablePropertyChk,	");
		insQry.append("		isDeclarationChk,		");
		insQry.append("		isLoanConfirm,			");
		insQry.append("		borrower,				");
		insQry.append("		isActive,				");
		insQry.append("		createdBy,				");
		insQry.append("		createdUlId,			");
		insQry.append("		createdDate)			");
		insQry.append("		 VALUES (				");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? , 				");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		'Y' ,				");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" " + currentdatetime + "	)	");

		param.add((String)reqData.get(0));
		paramTypes.add(0);
		param.add((String)reqData.get(1));
		paramTypes.add(0);
		param.add((String)reqData.get(2));
		paramTypes.add(0);
		param.add((String)reqData.get(3));
		paramTypes.add(0);
		param.add((String)reqData.get(4));
		paramTypes.add(0);
		param.add((String)reqData.get(5));
		paramTypes.add(0);
		param.add((String)reqData.get(6));
		paramTypes.add(0);
		param.add((String)reqData.get(7));
		paramTypes.add(0);
		param.add((String)reqData.get(8));
		paramTypes.add(0);
		param.add((String)reqData.get(9));
		paramTypes.add(0);
		param.add((String)reqData.get(10));
		paramTypes.add(0);
		param.add((String)reqData.get(1));//createdBy
		paramTypes.add(0);
		param.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
		paramTypes.add(0);
		
		try
		{
			insResult = repository.executeQuery(insQry,param,paramTypes,(String)reqData.get(0));
			
			Logger.log(" addPurposeDeclaration insQry : " + insQry + "\n params " + param + "\n updateResult  : " + insResult  ,"Transaction.java", "Transaction", null, Logger.INFO, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is addPurposeDeclaration", "Transaction.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
			insResult =-1;
		}
		finally
		{
			insQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return insResult;
	}
	
	public ArrayList getGlobalPayData(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		query.append(" SELECT 									");
		query.append("		MERCHANT_ID,              			");//0
		query.append("		TIMESTAMP,					    	");//1
		query.append("		ORDER_ID,					    	");//2
		query.append("		ACCOUNT,					   		");//3
		query.append("		amount,					    		");//4
		query.append("		CURRENCY,					   		");//5
		query.append("		AUTO_SETTLE_FLAG,					");//6
		query.append("		COMMENT1,					   		");//7
		query.append("		HPP_VERSION,					    ");//8
		query.append("		HPP_CHANNEL,					    ");//9
		query.append("		HPP_LANG,					   		");//10
		query.append("		HPP_CUSTOMER_EMAIL,					");//11
		query.append("		HPP_CUSTOMER_PHONENUMBER_MOBILE,   	");//12
		query.append("		HPP_BILLING_STREET1,				");//13
		query.append("		HPP_BILLING_STREET2,				");//14
		query.append("		HPP_BILLING_STREET3,				");//15
		query.append("		HPP_BILLING_CITY,					");//16
		query.append("		HPP_BILLING_POSTALCODE,				");//17
		query.append("		HPP_BILLING_COUNTRY,				");//18
		query.append("		HPP_SHIPPING_STREET1,				");//19
		query.append("		HPP_SHIPPING_STREET2,				");//20
		query.append("		HPP_SHIPPING_STREET3,				");//21
		query.append("		HPP_SHIPPING_CITY,					");//22
		query.append("		HPP_SHIPPING_STATE,					");//23
		query.append("		HPP_SHIPPING_STATE,					");//24
		query.append("		HPP_SHIPPING_COUNTRY,				");//25
		query.append("		HPP_ADDRESS_MATCH_INDICATOR,		");//26
		query.append("		HPP_CHALLENGE_REQUEST_INDICATOR,	");//27
		query.append("		BILLING_CODE,					    ");//28
		query.append("		BILLING_CO,					   		");//29
		query.append("		SHIPPING_CODE,					    ");//30
		query.append("		SHIPPING_CO,					    ");//31
		query.append("		CUST_NUM,					    	");//32
		query.append("		VAR_REF,					   	 	");//33
		query.append("		PROD_ID,					   	 	");//34
		query.append("		MERCHANT_RESPONSE_URL,				");//35
		query.append("		CUSTOM_FIELD_NAME					");//36
		query.append("	FROM							    	");		
		query.append("		GlobalPayDetails 					");
		query.append("	WHERE					        		");	
		query.append(" 		groupId 		 = ?	     		");
		query.append(" AND	userId			 = ?	    		");
		query.append(" AND ORDER_ID 		 = ?    			");
	 
		params.add((String)reqData.get(0));
		paramTypes.add(0);
		params.add((String)reqData.get(1));
		paramTypes.add(0);
		params.add((String)reqData.get(2));
		paramTypes.add(0);

			try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getGlobalPayData ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getSenderOneToManyTxn(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		/*
		query.append(" SELECT Distinct 													");
		query.append("		a.recvCountryCode,              							");//0
		query.append("		a.recvCurrencyCode					    					");//1
		query.append("		FROM 	Transactions a,										"); 
		query.append("				TransactionStatusDetails b							"); 
		query.append("		WHERE 	a.sendGroupId IN ("+(String)reqData.get(5)+") 		"); 
		query.append("		AND 	a.sendUserId IN  ("+(String)reqData.get(6)+")		");
		query.append("		AND 	b.statusCode IN ('152','203','101','151')		 	");
		query.append("		AND 	a.bookingDate >= DATEADD(day, -"+(String)reqData.get(2)+", GETDATE())	");
		query.append("		AND 	a.rgtn = b.rgtn									 	");
		query.append("		AND 	a.sendCountryCode=?	 								");
		query.append("		AND 	a.sendCurrencyCode= ?							 	");
		
		params.add((String)reqData.get(3));
		paramTypes.add(0);
		params.add((String)reqData.get(4));
		paramTypes.add(0);
		*/
		
		query.append(" SELECT Distinct 												");
		query.append(" 			a.recvCountry,										");
		query.append(" 			a.recvCurrencyCode,									");
		query.append(" 			a.recvBankName,										");
		query.append(" 			a.recvAccNumber 									");
		query.append(" FROM 														");
		query.append(" 			Transactions a,TransactionStatusDetails b 			");
		query.append(" WHERE  														");
		query.append(" 			a.receiveModeCode='DC' 								");
		if ("BT".equalsIgnoreCase((String)reqData.get(0)) || "BPI".equalsIgnoreCase((String)reqData.get(0)) || "SDD".equalsIgnoreCase((String)reqData.get(0)) || "MBME".equalsIgnoreCase((String)reqData.get(0)))
		{
			query.append("		AND	a.sendGroupId IN ("+(String)reqData.get(4)+") 			");
			query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")			");
		}
		else
		{
			query.append("		AND	a.sendGroupId IN ('"+(String)reqData.get(4)+"') 		");
			query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")			");
		}
		//query.append("		AND a.sendGroupId IN ("+(String)reqData.get(4)+") 		"); 
		//query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")		");
		query.append("		AND	b.statusCode IN ('152','203','101','151')		 	");
		query.append("		AND b.recordStatus = 'A'								");
		query.append("		AND a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("		AND a.rgtn = b.rgtn									 	");
		query.append("		AND a.sendCountryCode=?	 								");
		query.append("		AND a.sendCurrencyCode= ?							 	");
		
		query.append("UNION														 	");
		
		query.append(" SELECT Distinct 												");
		query.append(" 			a.recvCountry,										");
		query.append(" 			a.recvCurrencyCode,									");
		query.append(" 			a.recvMobileNo,										");
		query.append(" 			a.recvUniqueIdentifierValue							");
		query.append(" FROM 														");
		query.append(" 			Transactions a,TransactionStatusDetails b 			");
		query.append(" WHERE  														");
		query.append(" 			a.receiveModeCode='MW' 								");
		if ("BT".equalsIgnoreCase((String)reqData.get(0)) || "BPI".equalsIgnoreCase((String)reqData.get(0)) || "SDD".equalsIgnoreCase((String)reqData.get(0)) || "MBME".equalsIgnoreCase((String)reqData.get(0)))
		{
			query.append("		AND	a.sendGroupId IN ("+(String)reqData.get(4)+") 			");
			query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")			");
		}
		else
		{
			query.append("		AND	a.sendGroupId IN ('"+(String)reqData.get(4)+"') 		");
			query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")			");
		}
		//query.append("		AND a.sendGroupId IN ("+(String)reqData.get(4)+") 		"); 
		//query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")		");
		query.append("		AND	b.statusCode IN ('152','203','101','151')		 	");
		query.append("		AND b.recordStatus = 'A'								");
		query.append("		AND a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("		AND a.rgtn = b.rgtn									 	");
		query.append("		AND a.sendCountryCode=?	 								");
		query.append("		AND a.sendCurrencyCode= ?							 	");
		
		query.append("UNION														 	");
		
		query.append(" SELECT Distinct 												");
		query.append(" 			a.recvCountry,										");
		query.append(" 			a.recvCurrencyCode,									");
		query.append(" 			a.recvMobileNo,										");
		query.append(" 			a.receiveModeCode									");
		query.append(" FROM 														");
		query.append(" 			Transactions a,TransactionStatusDetails b 			");
		query.append(" WHERE  														");
		query.append(" 			a.receiveModeCode='CP' 								");
		if ("BT".equalsIgnoreCase((String)reqData.get(0)) || "BPI".equalsIgnoreCase((String)reqData.get(0)) || "SDD".equalsIgnoreCase((String)reqData.get(0)) || "MBME".equalsIgnoreCase((String)reqData.get(0)))
		{
			query.append("		AND	a.sendGroupId IN ("+(String)reqData.get(4)+") 			");
			query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")			");
		}
		else
		{
			query.append("		AND	a.sendGroupId IN ('"+(String)reqData.get(4)+"') 		");
			query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")			");
		}
		//query.append("		AND a.sendGroupId IN ("+(String)reqData.get(4)+") 		"); 
		//query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")		");
		query.append("		AND	b.statusCode IN ('152','203','101','151')		 	");
		query.append("		AND b.recordStatus = 'A'								");
		query.append("		AND a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("		AND a.rgtn = b.rgtn									 	");
		query.append("		AND a.sendCountryCode=?	 								");
		query.append("		AND a.sendCurrencyCode= ?							 	");
		
		params.add((String)reqData.get(5)); 
		paramTypes.add(0);
		params.add((String)reqData.get(5)); 
		paramTypes.add(0);
		params.add((String)reqData.get(2)); 
		paramTypes.add(0);
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);
		
		params.add((String)reqData.get(5)); 
		paramTypes.add(0);
		params.add((String)reqData.get(5)); 
		paramTypes.add(0);
		params.add((String)reqData.get(2)); 
		paramTypes.add(0);
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);
		
		params.add((String)reqData.get(5)); 
		paramTypes.add(0);
		params.add((String)reqData.get(5)); 
		paramTypes.add(0);
		params.add((String)reqData.get(2)); 
		paramTypes.add(0);
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);
		

			try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in one to many ", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getManySenderToOneReceiverList(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		EncryptionDecryption2 encDec = null;
		
		try
		{
			encDec = EncryptionDecryption2.getEncryptionDecryption();
		}	
		catch(Throwable t)
		{
			Logger.log("Error in getEncryptionDecryption-getManySenderToOneReceiverList", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}

		query.append(" SELECT Distinct 														");
		query.append("		c.loginId	    		          								");//0
		query.append("		FROM 	Transactions a,											"); 
		query.append("				TransactionStatusDetails b,								"); 
		query.append("				UserMaster c											"); 
		query.append("		WHERE 													 		"); 
		
		if ("BT".equalsIgnoreCase((String)reqData.get(0)) || "BPI".equalsIgnoreCase((String)reqData.get(0)) || "SDD".equalsIgnoreCase((String)reqData.get(0)) || "MBME".equalsIgnoreCase((String)reqData.get(0)))
		{
			query.append("			 	a.sendGroupId IN ("+(String)reqData.get(12)+") 		");
		}
		else
		{
			query.append("			 	a.sendGroupId IN ('"+(String)reqData.get(12)+"') 	");
		}
		
		query.append("		AND 	b.statusCode IN ('152','203','101','151')			 	");
		query.append("		AND 	b.recordStatus = 'A'									");
		query.append("		AND 	a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("		AND 	a.rgtn = b.rgtn 										");
		query.append("		AND 	a.sendUserId=c.userId 									");
		query.append("		AND 	a.sendCountryCode=?	 									");
		query.append("		AND 	a.sendCurrencyCode= ?								 	");
		query.append("		AND 	a.receiveModeCode= ?								 	");
							
		params.add((String)reqData.get(13)); 
		paramTypes.add(0);
		params.add((String)reqData.get(13)); 
		paramTypes.add(0);		
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);
		params.add((String)reqData.get(4)); 
		paramTypes.add(0);
		params.add((String)reqData.get(7)); 
		paramTypes.add(0);
		
		if (((String)reqData.get(7)).equals("DC")) 
		{
			query.append("	AND a.recvBankName = ? 					");
			query.append("	AND a.recvAccNumber = ? 				");
			
			params.add((String)reqData.get(8)); 
			paramTypes.add(0);
			params.add(encDec.encryptDE(((String)reqData.get(9)).toUpperCase())); 
			paramTypes.add(0);
		}
		else if (((String)reqData.get(7)).equals("MW")) 
		{
			query.append("	AND a.recvMobileNo = ? 					");
			query.append("	AND a.recvUniqueIdentifierValue = ? 	");
			
			params.add(encDec.encryptDE(((String)reqData.get(10)).toUpperCase())); 
			paramTypes.add(0);
			params.add((String)reqData.get(11)); 
			paramTypes.add(0);
		}
		else if (((String)reqData.get(7)).equals("CP")) 
		{
			query.append("	AND a.recvMobileNo = ? 					");
			
			params.add(encDec.encryptDE(((String)reqData.get(10)).toUpperCase())); 
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManySenderToOneReceiverList", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	
	public ArrayList getSenderOneToManyTxnSameRecevier(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		EncryptionDecryption2 encDec = null;
		
		try
		{
			encDec = EncryptionDecryption2.getEncryptionDecryption();
		}	
		catch(Throwable t)
		{
			Logger.log("Error in getEncryptionDecryption-getSenderOneToManyTxnSameRecevier", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}

		query.append(" SELECT  																");
		query.append("		a.rgtn	    		          									");//0
		query.append("		FROM 	Transactions a,											"); 
		query.append("				TransactionStatusDetails b,								"); 
		query.append("				UserMaster c											"); 
		query.append("		WHERE 													 		"); 
		
		if ("BT".equalsIgnoreCase((String)reqData.get(0)) || "BPI".equalsIgnoreCase((String)reqData.get(0)) || "SDD".equalsIgnoreCase((String)reqData.get(0)) || "MBME".equalsIgnoreCase((String)reqData.get(0)))
		{
			query.append("			a.sendGroupId IN ("+(String)reqData.get(12)+") 			");
			query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")			");
		}
		else
		{
			query.append("			a.sendGroupId IN ('"+(String)reqData.get(12)+"') 		");
			query.append("		AND a.sendUserId IN  ("+(String)reqData.get(1)+")			");
		}
		
		
		query.append("		AND 	b.statusCode IN ('152','203','101','151')			 	");
		query.append("		AND 	b.recordStatus = 'A'									");
		query.append("		AND 	a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("		AND 	a.rgtn = b.rgtn 										");
		query.append("		AND 	a.sendUserId=c.userId 									");
		query.append("		AND 	a.sendCountryCode=?	 									");
		query.append("		AND 	a.sendCurrencyCode= ?								 	");
		query.append("		AND 	a.receiveModeCode= ?								 	");
							
		params.add((String)reqData.get(13)); 
		paramTypes.add(0);
		params.add((String)reqData.get(13)); 
		paramTypes.add(0);		
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);
		params.add((String)reqData.get(4)); 
		paramTypes.add(0);
		params.add((String)reqData.get(7)); 
		paramTypes.add(0);
		
		if (((String)reqData.get(7)).equals("DC")) 
		{
			query.append("	AND a.recvBankName = ? 					");
			query.append("	AND a.recvAccNumber = ? 				");
			
			params.add((String)reqData.get(8)); 
			paramTypes.add(0);
			params.add(encDec.encryptDE(((String)reqData.get(9)).toUpperCase())); 
			paramTypes.add(0);
		}
		else if (((String)reqData.get(7)).equals("MW")) 
		{
			query.append("	AND a.recvMobileNo = ? 					");
			query.append("	AND a.recvUniqueIdentifierValue = ? 	");
			
			params.add(encDec.encryptDE(((String)reqData.get(10)).toUpperCase())); 
			paramTypes.add(0);
			params.add((String)reqData.get(11)); 
			paramTypes.add(0);
		}
		else if (((String)reqData.get(7)).equals("CP")) 
		{
			query.append("	AND a.recvMobileNo = ? 					");
			
			params.add(encDec.encryptDE(((String)reqData.get(10)).toUpperCase())); 
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderOneToManyTxnSameRecevier", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public String callCDCIIntegrationTransaction(String groupId, ArrayList temp, String sourceAccNo, String recvAccNo)
	{
		String result = "", apiResult = "", apiErrCode = "", actCode = "";
		Integrations integration = new Integrations();
		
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
			
			Logger.log("Sending data to CDCI_INT fundtransfer :"+accTransferData+":", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
			
			apiRespMap = integration.CDCIInternationalTransaction(accTransferData, "Forward");
			
			Logger.log("Forward for CDCI_INT fundtransfer apiRespMap:"+apiRespMap, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
			
			if(null != apiRespMap && apiRespMap.size() >0)
			{
				String apiStatus = apiRespMap.get("apiStatus");
				if("S".equals(apiStatus)) {
					apiResult = "SUCCESS";
					apiErrCode = "SUFFICIENT";
				} 
				else 
				{
					actCode =  apiRespMap.get("actCode");
					String failActCodes = apiRespMap.get("failActCodes");
					
					if(failActCodes.contains(actCode)) {
						
						String apiErrMsg = apiRespMap.get("apiErrorCode");
						
						//might need to right logic to check insufficient
						
						apiResult = "FAIL";
						apiErrCode = "INSUFFICIENT";
					}
					else
					{
						apiResult = "INQUIRY";
						apiStatus = "H";
						apiErrCode = "INQUIRY"+actCode;
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in callCDCIIntegrationTransaction CDCI_INT", "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", t, Logger.CRITICAL, groupId);
		}
		
		result = apiResult+"~"+apiErrCode;
		
		return result;
	}	
	
	public int updateTransactionStatus(String rgtn,String groupId)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			updQry		= new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	"); 
			updQry.append(" WHERE						");
			updQry.append(" 	rgtn		  =		?	");
			updQry.append(" AND	recordStatus  = 'U'		");

			quries.add(updQry.toString());
			
			params.add(rgtn);//statusCode
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
			updQry.append("		   statusCode 	= '309',		"); 
			updQry.append("		   updatedBy	= '-7' ,		");
			updQry.append("		   updatedUlId	= '-33' ,		");
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	   rgtn 		=  ?		");

			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(rgtn);//statusCode
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			Logger.log("updateTransactionStatus :"+quries+": paramsList :"+paramsList+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO,groupId);

			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionStatus", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO,groupId);
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL,groupId);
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
	
	public int addTransactionAdditionalDtls(ArrayList reqData)
	{
		StringBuffer insQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int insResult 								= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		insQry.append(" INSERT INTO TxnAdditionalDtls (	");
		insQry.append("		groupId,				");	//0		
		insQry.append("		userId,					");//1
		insQry.append("		rgtn,					");//2
		insQry.append("		sofId,					");//3
		insQry.append("		sofName,	  			");//4
		insQry.append("		sofFirstName,			");//5
		insQry.append("		sofMiddleName,			");//6
		insQry.append("		sofLastName,			");//7
		insQry.append("		sofFullName,			");//8
		insQry.append("		sofaccountNo,			");//9
		insQry.append("		policyNo,				");//10
		insQry.append("		sofIdentifNo,			");//11
		insQry.append("		purposeId,	  			");//12
		insQry.append("		purposeName,			");//13
		insQry.append("		purposeFirstName,		");//14
		insQry.append("		purposeMiddleName,		");//15
		insQry.append("		purposeLastName,		");//16
		insQry.append("		purposeFullName,		");//17
		insQry.append("		purposeaccountNo,		");//18
		insQry.append("		purposepolicyNo,		");//19
		insQry.append("		purposeIdentifNo,		");//20
		insQry.append("		rpId,					");//21
		insQry.append("		createdBy,				");//22
		insQry.append("		createdUlId,			");//23
		insQry.append("		createdDate)			");//24
		insQry.append("		 VALUES (				");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? , 				");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" 		? ,					");
		insQry.append(" " + currentdatetime + "	)	");

		param.add((String)reqData.get(0));
		paramTypes.add(0);
		param.add((String)reqData.get(1));
		paramTypes.add(0);
		param.add((String)reqData.get(2));
		paramTypes.add(0);
		param.add((String)reqData.get(3));
		paramTypes.add(0);
		param.add((String)reqData.get(4));
		paramTypes.add(0);
		param.add((String)reqData.get(5));
		paramTypes.add(0);
		param.add((String)reqData.get(6));
		paramTypes.add(0);
		param.add((String)reqData.get(7));
		paramTypes.add(0);
		param.add((String)reqData.get(8));
		paramTypes.add(0);
		param.add((String)reqData.get(9));
		paramTypes.add(0);
		param.add((String)reqData.get(10));
		paramTypes.add(0);
		param.add((String)reqData.get(11));
		paramTypes.add(0);
		param.add((String)reqData.get(12));
		paramTypes.add(0);
		param.add((String)reqData.get(13));
		paramTypes.add(0);
		param.add((String)reqData.get(14));
		paramTypes.add(0);
		param.add((String)reqData.get(15));
		paramTypes.add(0);
		param.add((String)reqData.get(16));
		paramTypes.add(0);
		param.add((String)reqData.get(17));
		paramTypes.add(0);
		param.add((String)reqData.get(18));
		paramTypes.add(0);
		param.add((String)reqData.get(19));
		paramTypes.add(0);
		param.add((String)reqData.get(20));
		paramTypes.add(0);
		param.add((String)reqData.get(21));
		paramTypes.add(0);
		param.add((String)reqData.get(1));//createdBy
		paramTypes.add(0);
		param.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
		paramTypes.add(0);
		
		try
		{
			insResult = repository.executeQuery(insQry,param,paramTypes,(String)reqData.get(0));
			
			Logger.log("addTransactionAdditionalDtls insQry : " + insQry + "\n params " + param + "\n updateResult  : " + insResult  ,"Transaction.java", "Transaction", null, Logger.INFO, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is addTransactionAdditionalDtls", "Transaction.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
			insResult =-1;
		}
		finally
		{
			insQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return insResult;
	}

	public int addExttransactionDtls(ArrayList reqData) 
	{
		StringBuffer insQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int insResult 								= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append(" INSERT INTO ExtTxnCardTransactionDetails (	");
			insQry.append("		groupId,				");//0		
			insQry.append("		userId,					");//1
			insQry.append("		rgtn,					");//2
			insQry.append("		pan,					");//3
			insQry.append("		cardHolderName,	  		");//4
			insQry.append("		serviceCode,			");//5
			insQry.append("		expirationDate,			");//6
			insQry.append("		createdDate)			");//7
			insQry.append("		 VALUES (				");
			insQry.append(" 		? ,					");
			insQry.append(" 		? ,					");
			insQry.append(" 		? , 				");
			insQry.append(" 		? ,					");
			insQry.append(" 		? ,					");
			insQry.append(" 		? ,					");
			insQry.append(" 		? ,					");
			insQry.append(" " + currentdatetime + "	)	");
			
			param.add((String)reqData.get(0));
			paramTypes.add(0);
			param.add((String)reqData.get(1));
			paramTypes.add(0);
			param.add((String)reqData.get(2));
			paramTypes.add(0);
			param.add(((String)reqData.get(3)).replaceAll(".","*"));
			paramTypes.add(0);
			param.add(((String)reqData.get(4)).replaceAll(".","*"));
			paramTypes.add(0);
			param.add(((String)reqData.get(5)).replaceAll(".","*"));
			paramTypes.add(0);
			param.add(((String)reqData.get(6)).replaceAll(".","*"));
			paramTypes.add(0);
		}
		catch(Throwable t)
		{
			Logger.log("Error is inner addExttransactionDtls", "TransactionProcessor.java", "TransactionProcessor", t, Logger.CRITICAL, (String)reqData.get(0));
			insResult =-1;
		}
		
		try
		{
			insResult = repository.executeQuery(insQry,param,paramTypes,(String)reqData.get(0));
			
			Logger.log("addExttransactionDtls insQry : " + insQry + "\n params " + param + "\n updateResult  : " + insResult  ,"TransactionProcessor.java", "TransactionProcessor", null, Logger.INFO, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is addExttransactionDtls", "TransactionProcessor.java", "TransactionProcessor", t, Logger.CRITICAL, (String)reqData.get(0));
			insResult =-1;
		}
		finally
		{
			insQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return insResult;
	}
	
	public ArrayList getAmountDateSpecTransactionDetails(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		query.append(" SELECT  																");
		query.append("		a.rgtn	    		          									");//0
		query.append("		FROM 	Transactions a,											"); 
		query.append("				TransactionStatusDetails b								"); 
		query.append("		WHERE 													 		"); 
		query.append("			 	a.sendGroupId =?			 							");
		query.append("		AND	 	a.sendUserId =?			 								");
		query.append("		AND	 	a.sendCountryCode = ?			 						");
		query.append("		AND	 	a.sendCurrencyCode = ?			 						");
		//query.append("		AND 	a.convSendAmount > ?									");
		query.append("		AND 	a.rgtn = b.rgtn 										");
		query.append("		AND 	b.statusCode IN ('152','203','101','151','123')			");
		query.append("		AND 	b.recordStatus = 'A'									");
		query.append("		AND 	a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
							
		params.add((String)reqData.get(0)); 
		paramTypes.add(0);
		params.add((String)reqData.get(1)); 
		paramTypes.add(0);		
		params.add((String)reqData.get(2)); 
		paramTypes.add(0);
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);
		params.add((String)reqData.get(4)); 
		paramTypes.add(0);
		params.add((String)reqData.get(5)); 
		paramTypes.add(0);
				
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAmountDateSpecTransactionDetails", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getSenderRecevierSameTransactionList(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		EncryptionDecryption2 encDec = null;
		
		try
		{
			encDec = EncryptionDecryption2.getEncryptionDecryption();
		}	
		catch(Throwable t)
		{
			Logger.log("Error in getEncryptionDecryption-getSenderOneToManyTxnSameRecevier", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}

		query.append(" SELECT  																");
		query.append("		a.rgtn	    		          									");//0
		query.append("		FROM 	Transactions a,											"); 
		query.append("				TransactionStatusDetails b,								"); 
		query.append("				UserMaster c											"); 
		query.append("		WHERE 													 		"); 
		query.append("				a.sendGroupId =? 										");
		query.append("		AND 	a.sendUserId =?											");
		query.append("		AND 	b.statusCode IN ('152','203','101','151','123')			");
		query.append("		AND 	b.recordStatus = 'A'									");
		query.append("		AND 	a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("		AND 	a.rgtn = b.rgtn 										");
		query.append("		AND 	a.sendUserId=c.userId 									");
		query.append("		AND 	a.sendCountryCode=?	 									");
		query.append("		AND 	a.sendCurrencyCode= ?								 	");
		query.append("		AND 	a.receiveModeCode= ?								 	");
			
		params.add((String)reqData.get(0)); 
		paramTypes.add(0);
		params.add((String)reqData.get(1)); 
		paramTypes.add(0);
		params.add((String)reqData.get(12)); 
		paramTypes.add(0);
		params.add((String)reqData.get(13)); 
		paramTypes.add(0);		
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);
		params.add((String)reqData.get(4)); 
		paramTypes.add(0);
		params.add((String)reqData.get(7)); 
		paramTypes.add(0);
		
		if (((String)reqData.get(7)).equals("DC")) 
		{
			query.append("	AND a.recvBankName = ? 					");
			query.append("	AND a.recvAccNumber = ? 				");
			
			params.add((String)reqData.get(8)); 
			paramTypes.add(0);
			params.add(encDec.encryptDE(((String)reqData.get(9)).toUpperCase())); 
			paramTypes.add(0);
		}
		else if (((String)reqData.get(7)).equals("MW")) 
		{
			query.append("	AND a.recvMobileNo = ? 					");
			query.append("	AND a.recvUniqueIdentifierValue = ? 	");
			
			params.add(encDec.encryptDE(((String)reqData.get(10)).toUpperCase())); 
			paramTypes.add(0);
			params.add((String)reqData.get(11)); 
			paramTypes.add(0);
		}
		else if (((String)reqData.get(7)).equals("CP")) 
		{
			query.append("	AND a.recvMobileNo = ? 					");
			
			params.add(encDec.encryptDE(((String)reqData.get(10)).toUpperCase())); 
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderRecevierSameTransactionList", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getAmountDateSpecInboundTxnDtls(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT  													");
		query.append("		a.tfpin	    		          						");//0
		query.append("		FROM 	transfastReceiveInvoiceTransactions a,		"); 
		query.append("				SenderAccount b								"); 
		query.append("		WHERE 												"); 
		query.append("				a.groupId = ? 								");
		query.append("		AND 	b.userid =	?									");
		query.append("		AND 	a.Status IN ('T','P','H')					");
		query.append("		AND 	b.authStatus = 'A'							");
		query.append("		AND 	a.createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("		AND 	a.groupId = b.groupId 						");
		//query.append("		AND 	a.userId = b.userId 						");
		query.append("		AND 	a.AccountNumber = b.accountNo 				");
		
		params.add((String)reqData.get(0)); 
		paramTypes.add(0);
		params.add((String)reqData.get(1)); 
		paramTypes.add(0);
		params.add((String)reqData.get(2)); 
		paramTypes.add(0);
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);	
		
		if (!"".equalsIgnoreCase(((String)reqData.get(4)))) 
		{
			query.append("		AND a.ReceiveAmount > 	?			"); 
			params.add((String)reqData.get(4)); 
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderRecevierSameTransactionList", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getSameReceiverFromDiffSenderInboundTxnDtls(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT  													");
		query.append("		a.senderId, COUNT(*) AS txn_count					");//0
		query.append("		FROM 	transfastReceiveInvoiceTransactions a,		"); 
		query.append("				SenderAccount b								"); 
		query.append("		WHERE 												"); 
		query.append("				a.groupId = ? 								");
		query.append("		AND 	b.userid =	?								");
		query.append("		AND 	a.Status IN ('T','P','H')					");
		query.append("		AND 	b.authStatus = 'A'							");
		query.append("		AND 	a.createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("		AND 	a.groupId = b.groupId 						");
		//query.append("		AND 	a.userId = b.userId 						");
		query.append("		AND 	a.AccountNumber = b.accountNo 				");
		query.append("		GROUP BY a.senderId									");
		query.append("		HAVING COUNT(*) > ? 								");

		params.add((String)reqData.get(0)); 
		paramTypes.add(0);
		params.add((String)reqData.get(1)); 
		paramTypes.add(0);
		params.add((String)reqData.get(2)); 
		paramTypes.add(0);
		params.add((String)reqData.get(3)); 
		paramTypes.add(0);	
		params.add((String)reqData.get(4)); 
		paramTypes.add(0);	
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderRecevierSameTransactionList", "GroupCustomerRiskLimit.java", "Transaction", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public String getExternalTransacvtionData(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result 				= new ArrayList();
		String tcsExternalAmount = "";
		
		RGUtil rgUtil = new RGUtil();
		LocalDate currentDate = LocalDate.now(); // Get current date
		int year = currentDate.getYear();

        LocalDate fromDate;
        LocalDate toDate;

        if (currentDate.getMonthValue() >= 4) {
            // If current month is April or later, we're in the FY that started this year
            fromDate = LocalDate.of(year, Month.APRIL, 1);
            toDate = LocalDate.of(year + 1, Month.MARCH, 31);
        } else {
            // If current month is Jan-Mar, we're in the FY that started last year
            fromDate = LocalDate.of(year - 1, Month.APRIL, 1);
            toDate = LocalDate.of(year, Month.MARCH, 31);
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        String fromDateStr = fromDate.format(formatter);
        String toDateStr = toDate.format(formatter);
		
		query.append(" SELECT						");
		query.append("		SUM(sendAmtINR)			");//0
		query.append("	FROM 						");
		query.append("		TransactionLimitDetails ");
		query.append("	WHERE 						");
		query.append("		groupId = ? 			");
		query.append("	AND	userId = ?				");
		query.append("	AND	sendCountryCode = 'IN'	 ");
		query.append("	AND sendCurrencyCode = 'INR' ");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	AND bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		else
			query.append("	AND bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",groupId) + " ");
		query.append("	AND (rgtn IS NULL OR rgtn = '') ");
		query.append("	ORDER BY bookingDate DESC ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(fromDateStr);
		paramTypes.add(0);
		params.add(toDateStr);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
				tcsExternalAmount = temp[0] == null ? "" : temp[0];
			}
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in lrsTransactionList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return tcsExternalAmount;
	}

	public int addTxnStamentEntry(ArrayList txnData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer insQry             = new StringBuffer();
		int insertResult                = -1;

		try
		{
			insQry.append("     INSERT INTO GroupAgentStatement (   ");
			insQry.append("             groupId,                    ");
			insQry.append("             agencyId,                   ");
			insQry.append("             sendcountryCode,            ");
			insQry.append("             sendcurrencyCode,           ");
			insQry.append("             agentFundId,                ");
			insQry.append("             userId,                     ");
			insQry.append("             loginId,                    ");
			insQry.append("             eventType,                  ");
			insQry.append("             claimFlag,                  ");
			insQry.append("             amount,                     ");
			insQry.append("             canRedeem,                  ");
			insQry.append("             referenceId,                ");
			insQry.append("             particulars,                ");
			insQry.append("             createdBy,                  ");
			insQry.append("             deductedFlag,               ");
			insQry.append("             corrSendCountryCode,        ");
			insQry.append("             corrRecvCountryCode,        ");
			insQry.append("             recvCountryCode,            ");
			insQry.append("             recvCurrencyCode,           ");
			insQry.append("             createdUlId                 ");
			insQry.append("         ) VALUES (                      ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?,                           ");
			insQry.append("            ?   )                        ");

			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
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
			params.add((String)txnData.get(9));
			paramTypes.add(0);
			params.add((String)txnData.get(10));
			paramTypes.add(0);
			params.add((String)txnData.get(11));
			paramTypes.add(0);
			params.add((String)txnData.get(12));
			paramTypes.add(0);
			params.add((String)txnData.get(13));
			paramTypes.add(0);
			params.add((String)txnData.get(14));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(15));
			paramTypes.add(0);
			params.add((String)txnData.get(15));
			paramTypes.add(0);
			params.add((String)txnData.get(16));
			paramTypes.add(0);
			params.add((String)txnData.get(13));
			paramTypes.add(0);

			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)txnData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in addTxnStamentEntry inner catch", "TransactionProcessor.java", "TransactionProcessor", t, Logger.CRITICAL, (String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTxnStamentEntry", "TransactionProcessor.java", "TransactionProcessor", t, Logger.CRITICAL, (String)txnData.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	}

}
