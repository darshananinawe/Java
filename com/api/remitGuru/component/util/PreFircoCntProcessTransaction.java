package com.api.remitGuru.component.util;

import java.util.ArrayList;

public class PreFircoCntProcessTransaction {
	
	com.api.remitGuru.web.controller.TransactionReconciliationController txnReconCntrl = new com.api.remitGuru.web.controller.TransactionReconciliationController();
	com.api.remitGuru.web.controller.TransactionQueriesController txnQuriesCntrl = new com.api.remitGuru.web.controller.TransactionQueriesController();
	
	public void processTransaction(String groupId, String rgtnList, String nextAction)
	{
		String[] rgtnArray = rgtnList.split(",");
		
		for(String rgtn : rgtnArray) 
		{		
			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtn);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTransactionDtl for rgtn " + rgtn, "PreFircoCntProcessTransaction,java", "PreFircoCntProcessTransaction", t, Logger.CRITICAL, groupId);
			}	
			
			if(txnData != null && txnData.size() > 0)
			{
				String [] temp = (String[])txnData.get(0);
				
				String statusTo = ""; 
				String sendCountryCode	= temp[5]  == null ? "" : temp[5];
				String sendCurrencyCode	= temp[6]  == null ? "" : temp[6];	
				String recvCountryCode	= temp[24] == null ? "" : temp[24];
				String recvCurrencyCode	= temp[25] == null ? "" : temp[25];
				String sendModeCode		= temp[8]  == null ? "" : temp[8];
				String sendAmount		= temp[7]  == null ? "" : temp[7];
				String sendUserId		= temp[53] == null ? "" : temp[53];
				String programCode		= temp[26]  == null ? "" : temp[26];
				String statusCode		= temp[1]  == null ? "" : temp[1];
				
				Logger.log("rgtn :"+rgtn+" sendModeCode : "+sendModeCode+ " programCode :"+programCode + " StausCode :"+statusCode + " nextAction :"+nextAction, "PreFircoCntProcessTransaction.java","PreFircoCntProcessTransaction", null, Logger.INFO, groupId);

				if("TXN_FILE_SEND".equals(nextAction))
				{	
					int accResult = -1;
					try 
					{
						ArrayList txnData1 = new ArrayList();
						txnData1.add("-7");//0
						txnData1.add(groupId);//1
						txnData1.add(sendCountryCode);//2
						txnData1.add(sendCurrencyCode);//3
						txnData1.add(sendModeCode);//4
						txnData1.add(recvCountryCode);//5
						txnData1.add(recvCurrencyCode);//6
						txnData1.add(statusTo);//7
						txnData1.add(rgtn);        //8  x	
						txnData1.add("A");//9  x+1 		
						txnData1.add("122");	  //10 x+2
						txnData1.add(sendAmount);	  //11 x+3
						txnData1.add(sendUserId);  //12 x+4 	 
						txnData1.add(sendUserId); //13 x+5 	
						txnData1.add("2");  //14 x+6
						txnData1.add(sendModeCode); //15 x+7	
						txnData1.add(programCode); //16 x+8	
						txnData1.add(""); //17 x+9
						
						accResult = txnReconCntrl.updateTxnRecon(txnData1);
						
						try
						{
							if(accResult != -1)
							{
								java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
								String todayDate = sdf.format(new java.util.Date());
								String fileName = "TEST-" + "IUS" + "-" + "-"+"T"+"-" + "D" + "-"+todayDate+".txt";
								
								ArrayList fileGenerateInfo = new ArrayList();
								
								fileGenerateInfo.add(groupId);//0
								fileGenerateInfo.add(sendCountryCode);
								fileGenerateInfo.add(sendCurrencyCode);
								fileGenerateInfo.add(""+accResult);
								fileGenerateInfo.add("T");
								fileGenerateInfo.add("D");//5
								fileGenerateInfo.add(rgtn);
								fileGenerateInfo.add(sendCountryCode);
								fileGenerateInfo.add(sendCurrencyCode);
								fileGenerateInfo.add("ICI");//9
								fileGenerateInfo.add(fileName);//10
								
								FileGenerateUtil fileGenerateUtil = new FileGenerateUtil();
								
								String fileString = fileGenerateUtil.downloadFile(fileGenerateInfo);
								
								Logger.log("fileString "+fileString, "PreFircoCntProcessTransaction.java","PreFircoCntProcessTransaction", null, Logger.INFO, groupId);
								
								if(fileString != null && !"".equals(fileString))
								{
									ProcessPreFicoClearTranscations pfrUtil = new ProcessPreFicoClearTranscations();
									pfrUtil.processTransaction(groupId,rgtn);
								}
							}
						} 
						catch (Throwable e)
						{
							Logger.log("Error while generating file ", "PreFircoCntProcessTransaction.java","PreFircoCntProcessTransaction", e, Logger.CRITICAL, groupId);
						}
					} 
					catch (Throwable e)
					{
						Logger.log("Error while calling updateTxnReconChecker", "PreFircoCntProcessTransaction.java","PreFircoCntProcessTransaction", e, Logger.CRITICAL, groupId);
					}
				}
				else if("FER_AMT_ARRIVED".equals(nextAction))
				{	
					try 
					{
						ProcessPreFicoClearTranscations pfrUtil = new ProcessPreFicoClearTranscations();
						pfrUtil.processTransaction(groupId,rgtn);
					} 
					catch (Throwable e)
					{
						Logger.log("Error while calling updateTxnReconChecker", "PreFircoCntProcessTransaction.java","PreFircoCntProcessTransaction", e, Logger.CRITICAL, groupId);
					}
				}
			}
		}
	}
}
