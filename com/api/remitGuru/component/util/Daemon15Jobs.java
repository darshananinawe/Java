package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.HashMap;

import com.api.remitGuru.web.controller.DaemonController;
import com.api.remitGuru.web.controller.EODController;

public class Daemon15Jobs {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	StringBuffer logger = new StringBuffer("");
	
	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Daemon15Jobs daemon15 = new Daemon15Jobs();
		
		daemon15.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
					
					if("IUK".equals(((String)grpArr[i])) || "ICA".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
							FircosoftContinuityWrite fircCntWrite = new FircosoftContinuityWrite();
							rgtnKycStatusMap = fircCntWrite.sendToFircosoft_KYC(((String)grpArr[i]), "","POST");
							Logger.log("Send to Firco Result :" + rgtnKycStatusMap+": for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					try
					{
						daemon = "2";
						String result = "false";
						ReceiverDaemon recvDaemon = new ReceiverDaemon();
						result = recvDaemon.verifyAddedReceiver(((String)grpArr[i]));
						Logger.log("verifyAddedReceiver Result :" + result+": for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting verifyAddedReceiver for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
					}
					
					daemon15.logger.append("\n\n\nEnd Time : " + datetime);
					
					if("IUK".equals(((String)grpArr[i])) || "ICA".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "3";
							
							Logger.log("fircDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							FircoDeamon fircDaemon = new FircoDeamon();
							
							fircDaemon.callFircoIntegration(((String)grpArr[i]));
							   
							Logger.log("fircDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting FircoDeamon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if("ICA".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "4";
							
							Logger.log("ProcessTransactionDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							ProcessTransactionDaemon prTxnDaemon = new ProcessTransactionDaemon();
							
							prTxnDaemon.callProcessTransaction(((String)grpArr[i]));
							   
							Logger.log("ProcessTransactionDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting ProcessTransactionDaemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "5";
							
							Logger.log("callProcessTransactionSB call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							ProcessTransactionSBDaemon prTxnSBDaemon = new ProcessTransactionSBDaemon();
							
							prTxnSBDaemon.callProcessTransactionSB(((String)grpArr[i]));
							   
							Logger.log("callProcessTransactionSB call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting callProcessTransactionSB  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					/*if("IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "5";
							
							Logger.log("StatementInquiryDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							StatementInquiryDaemon stmtDaemon = new StatementInquiryDaemon();
							
							stmtDaemon.getStatementInquiry(((String)grpArr[i]));
							   
							Logger.log("StatementInquiryDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting StatementInquiryDaemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}*/
					
					try
					{
						daemon = "6";
						DisbDaemon disbDaemon = new DisbDaemon();
						disbDaemon.process(((String)grpArr[i]));
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting disbDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
					}
					
					try
					{
						daemon = "7";
						TxnInquiryDaemon txnInquiryDaemon =  new TxnInquiryDaemon();
						txnInquiryDaemon.checkTxnDisbDataExists(((String)grpArr[i]));
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
					}
					
					if("IFR".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "8";
							WiseDeamon wiseDeamon =  new WiseDeamon();
							wiseDeamon.callWiseStatusAPI(((String)grpArr[i]),"101"); // This daemone for get book transaction status from wise and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "9";
							WiseDeamon wiseDeamon =  new WiseDeamon();
							wiseDeamon.callWiseStatusAPI(((String)grpArr[i]),"152"); // This daemone for get book transaction status from wise and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "10";
							WiseDeamon wiseDeamon =  new WiseDeamon();
							wiseDeamon.callWiseStatusAPI(((String)grpArr[i]),"202"); // This daemone for get book transaction status from wise and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
					}
										
					if("HDFC".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "8";
							WiseDeamon wiseDeamon =  new WiseDeamon();
							wiseDeamon.callWiseStatusAPI(((String)grpArr[i]),"101"); // This daemon for get book transaction status from wise and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "9";
							WiseDeamon wiseDeamon =  new WiseDeamon();
							wiseDeamon.callWiseStatusAPI(((String)grpArr[i]),"152"); // This daemon for get book transaction status from wise and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "10";
							WiseDeamon wiseDeamon =  new WiseDeamon();
							wiseDeamon.callWiseStatusAPI(((String)grpArr[i]),"202"); // This daemon for get book transaction status from wise and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							// Daemon used to get the bank reference number for a transaction whose status is outgoing_payment_sent = 203
							daemon = "11";
							WiseDeamon wiseDeamon =  new WiseDeamon();
							wiseDeamon.callWiseStatusAPI(((String)grpArr[i]),"203"); 
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					if("XR".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "11";
							//XeoparTxnStatusDeamon xeoparTxnStatusDeamon =  new XeoparTxnStatusDeamon();
							//xeoparTxnStatusDeamon.xrTransactionStatusUpdate(((String)grpArr[i]),"101","152"); 
							DaemonController daemonCtrl=new DaemonController();
							int status=daemonCtrl.xrTransactionStatusUpdate(((String)grpArr[i]),"101","152");
							Logger.log("daemonCtrl status : "+status, "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if("IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "12";
							
							Logger.log("JumioKYCFourHourPendingDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							JumioKYCFourHourPendingDaemon kycDaemon = new JumioKYCFourHourPendingDaemon();
							
							kycDaemon.callMailer(((String)grpArr[i]));
							   
							Logger.log("daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if("ALN".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "14";
							
							Logger.log("TreasuryRateFetchDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							TreasuryRateFetchDaemon treasuryRateFetchDaemon = new TreasuryRateFetchDaemon();
							treasuryRateFetchDaemon.callFetchRateDaemon(((String) grpArr[i]));
							   
							Logger.log("daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}

						/*
						 * try { daemon = "15";
						 * 
						 * Logger.
						 * log("EODDaemon deadTansactionBox_minutesDuration call start for groupId : "+(
						 * (String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO,
						 * ((String)grpArr[i]));
						 * 
						 * EODController eodDaemon = new EODController();
						 * eodDaemon.deadTansactionBox_minutesDuration((String)grpArr[i]);
						 * 
						 * Logger.
						 * log("deadTansactionBox_minutesDuration daemon call ended for groupId : "+((
						 * String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO,
						 * ((String)grpArr[i])); } catch(Throwable t) { Logger.
						 * log("Error in starting deadTansactionBox_minutesDuration daemon  for groupId :"
						 * +((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java",
						 * "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]); }
						 */
					}
					else
					{
						try
						{
							daemon = "15";
							
							Logger.log("EODDaemon deadTansactionBox call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							EODController eodDaemon = new EODController();
							eodDaemon.deadTansactionBox((String)grpArr[i]);
							   
							Logger.log("deadTansactionBox daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting deadTansactionBox daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if("IUK".equals(((String)grpArr[i])))
					{
						try 
						{
							daemon = "16";
							
							JumioKYCTwoDayPendingDaemon mailerDeamon = new JumioKYCTwoDayPendingDaemon();
							mailerDeamon.callMailer((String)grpArr[i]);
							
							Logger.log("JumioKYCTwoDayPendingDaemon daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting JumioKYCTwoDayPendingDaemon daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if("MF".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "17";
							RexDeamon rexDeamon =  new RexDeamon();
							rexDeamon.callRexStatusAPI(((String)grpArr[i]));  
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
					}
					
					if("HDFC".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "18";
							LuluDeamon wiseDeamon =  new LuluDeamon();
							wiseDeamon.callLuluStatusAPI(((String)grpArr[i]),"101"); // This daemon for get book transaction status from LULU and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "19";
							LuluDeamon wiseDeamon =  new LuluDeamon();
							wiseDeamon.callLuluStatusAPI(((String)grpArr[i]),"152"); // This daemon for get book transaction status from LULU and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "20";
							LuluDeamon wiseDeamon =  new LuluDeamon();
							wiseDeamon.callLuluStatusAPI(((String)grpArr[i]),"202"); // This daemon for get book transaction status from LULU and update
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					

					
					
					if("IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "22";
							
							Logger.log("ProcessVerifiedTransactionDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							ProcessVerifiedTransactionDaemon prVrTxDaemon = new ProcessVerifiedTransactionDaemon();
							
							prVrTxDaemon.callProcessTransaction((String)grpArr[i]);
							   
							Logger.log("ProcessVerifiedTransactionDaemon daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if ("ALN".equals(((String) grpArr[i]))) 
					{
						try 
						{
							daemon = "23";
							Logger.log("RebateManagementDaemon call start for groupId : " + ((String) grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String) grpArr[i]));
							
							RebateManagementDaemon callRebateDaemon = new RebateManagementDaemon();
							callRebateDaemon.callRebateMgmtDaemon((String) grpArr[i]);

							Logger.log("daemon call ended for groupId : " + ((String) grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String) grpArr[i]));

						} 
						catch (Throwable t) 
						{
							Logger.log("Error in starting daemon23  for groupId :" + ((String) grpArr[i]) + " at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String) grpArr[i]);
						}
					}
					
					if("ICA".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "24";
							
							Logger.log("KYCThirtyMinPendingMailSendDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							KYCThirtyMinPendingMailSendDaemon kycDaemon = new KYCThirtyMinPendingMailSendDaemon();
							
							kycDaemon.callMailer(((String)grpArr[i]));
							   
							Logger.log("KYCThirtyMinPendingMailSendDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting KYCThirtyMinPendingMailSendDaemon daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "25";
							
							Logger.log("KYCOneDayPendingMailSendDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							KYCOneDayPendingMailSendDaemon kycDaemon = new KYCOneDayPendingMailSendDaemon();
							
							kycDaemon.callMailer(((String)grpArr[i]));
							   
							Logger.log("KYCOneDayPendingMailSendDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting KYCOneDayPendingMailSendDaemon daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "26";
							
							Logger.log("KYCTwoDayPendingMailSendDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							KYCTwoDayPendingMailSendDaemon kycDaemon = new KYCTwoDayPendingMailSendDaemon();
							
							kycDaemon.callMailer(((String)grpArr[i]));
							   
							Logger.log("KYCTwoDayPendingMailSendDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting KYCTwoDayPendingMailSendDaemon daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if("IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "27";
							
							Logger.log("CancelDebitCardTxnDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							CancelDebitCardTxnDaemon cancelDaemon = new CancelDebitCardTxnDaemon();
							
							cancelDaemon.cancelTransaction((String)grpArr[i]);
							   
							Logger.log("CancelDebitCardTxnDaemon daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if("IUK".equals(((String)grpArr[i])) || "ICA".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "28";
							
							Logger.log("ProcessNEFTOPSHoldTransactions call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							ProcessNEFTOPSHoldTransactions prDaemon = new ProcessNEFTOPSHoldTransactions();
							
							prDaemon.callProcessTransaction((String)grpArr[i]);
							   
							Logger.log("ProcessNEFTOPSHoldTransactions daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "29";
							
							Logger.log("ProcessNEFTHoldTransaction call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							ProcessNEFTHoldTransaction prDaemon = new ProcessNEFTHoldTransaction();
							
							prDaemon.callProcessTransaction((String)grpArr[i]);
							   
							Logger.log("ProcessNEFTHoldTransaction daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						if("IUK".equals(((String)grpArr[i])))
						{
							try
							{
								daemon = "30";
								
								Logger.log("OpenBankingStatusDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
								
								OpenBankingStatusDaemon openBankingStatusDaemon = new OpenBankingStatusDaemon();
								
								openBankingStatusDaemon.openBankingStatusTransaction((String)grpArr[i]);
								   
								Logger.log("OpenBankingStatusDaemon daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							}
							catch(Throwable t)
							{
								Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
						
						if("OEQ".equals(((String)grpArr[i])))
						{
							try
							{
								daemon = "31";
								
								Logger.log("ExChangeRateDeamon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
								
								ExChangeRateDeamon exChangeRateDeamon = new ExChangeRateDeamon();
								
								exChangeRateDeamon.getExChangeRateDeamonDetails();
								   
								Logger.log("ExChangeRateDeamon daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							}
							catch(Throwable t)
							{
								Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
					}
					
					/*if("ICA".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "2";
							
							Logger.log("EFTRDailyMISDaemon call start for groupId : "+((String)grpArr[i]),"Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							try 
							{
								EFTRDailyMISDaemon eftrReport = new EFTRDailyMISDaemon();
								eftrReport.callDaemon((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling EFTRDailyMISDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							   
							Logger.log("EFTRDailyMISDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting EFTRDailyMISDaemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "3";
							
							Logger.log("FintrackDailyMISDaemon call start for groupId : "+((String)grpArr[i]),"Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							try 
							{
								FintrackDailyMISDaemon fintrackDaemon = new FintrackDailyMISDaemon();
								fintrackDaemon.callDaemon((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling FintrackDailyMISDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							   
							Logger.log("FintrackDailyMISDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting FintrackDailyMISDaemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}*/
					if("IUS".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "7";
							ProcessExpressAmtArrivedTransaction pAmtArr = new ProcessExpressAmtArrivedTransaction();
							pAmtArr.callProcessTransaction(((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting ProcessExpressAmtArrivedTransaction for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						/*try
						{
							daemon = "8";
							ProcessDFRRTransactions dfrr = new ProcessDFRRTransactions();
							dfrr.callProcessTransaction(((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting ProcessDFRRTransactions for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}*/
					}
					
					if("ICA".equals(((String)grpArr[i])) || "IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "32";
							HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
							FircosoftIndiaContinuityWrite fircCntWrite = new FircosoftIndiaContinuityWrite();
							rgtnKycStatusMap = fircCntWrite.sendToFircosoftIndia_KYC(((String)grpArr[i]), "","POST");
							Logger.log("Send to Firco Result :" + rgtnKycStatusMap+": for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
					}
					
					if("IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "33";
							GenesysRegPending30MinDaemon genesysDaemon = new GenesysRegPending30MinDaemon();
							genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting GenesysRegPending30MinDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						
						try
						{
							daemon = "34";
							GenesysTxnCancelledTimedOut30MinDaemon genesysDaemon = new GenesysTxnCancelledTimedOut30MinDaemon();
							genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting GenesysTxnCancelledTimedOut30MinDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "35";
							GenesysDeliveryPending30MinDaemon genesysDaemon = new GenesysDeliveryPending30MinDaemon();
							genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting GenesysDeliveryPending30MinDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
					}
					if("ICA".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "36";
							
							Logger.log("FlinksSessionStatusDaemon call start for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							FlinksSessionStatusDaemon flinksSessionStatusDaemon = new FlinksSessionStatusDaemon();
							
							flinksSessionStatusDaemon.flinksGetSessionStatusIntegration((String)grpArr[i]);
							   
							Logger.log("FlinksSessionStatusDaemon daemon call ended for groupId : "+((String)grpArr[i]), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+daemon15.logger.toString(), "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, (String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO, (String)grpArr[i]);
				}	
			}
			else
			{
				Logger.log("No active groupId found", "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL);
		}
	}
	
}
