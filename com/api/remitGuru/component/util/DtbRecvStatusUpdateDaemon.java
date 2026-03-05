package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class DtbRecvStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	String logname = "DtbRecvStatusUpdateDaemon";
	RGUtil rgUtil = new RGUtil();
	DTBIntegration dtbInt = new DTBIntegration();

	
	public ArrayList getTransfastRecvProcessTxnList(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("TfPin 						,");//0
		query.append("AgentBranchId 				,");
		query.append("Status	 					,");
		query.append("StatusName					,");
		query.append("TransactionDate				,");
		query.append("ReceiveCurrencyIsoCode 		,");//5
		query.append("ReceiveAmount					,");
		query.append("SendAmount 					,");
		query.append("PayoutBranchId 				,");
		query.append("ExchangeRate 					,");
		query.append("PaymentModeId 				,");//10
		query.append("PaymentModeName				,");	 
		query.append("AccountNumber 				,");
		query.append("BankName  					,");
		query.append("BankBranch 					,");
		query.append("SenderFullName				,");//15
		query.append("SenderId 						,");
		query.append("SenderIDNumber 				,");
		query.append("SenderIDType	 				,");
		query.append("SenderAddress 				,");
		query.append("SenderIDDateExpiry 			,");//20
		query.append("SenderDateofBirth 			,");
		query.append("SenderCityId 					,");
		query.append("SenderCityName				,"); 
		query.append("SenderStateId 				,");
		query.append("SenderStateName 				,");//25
		query.append("SenderCountryIsoCode			,"); 
		query.append("SenderCountryName 			,");
		query.append("SenderPhoneMobile 			,");
		query.append("ReceiverFullName 				,");
		query.append("ReceiverCountryIsoCode		,");//30 
		query.append("ReceiverCountryName 			,");
		query.append("ReceiverStateId 				,");
		query.append("ReceiverStateName 			,");
		query.append("ReceiverCityId 				,");
		query.append("ReceiverCityName				,");//35
		query.append("ReceiverAddress				,");
		query.append("ReceiverPhoneMobile 			,");
		query.append("ReceiverPhoneHome	 			,");
		query.append("PurposeOfRemittanceId 		,");
		query.append("PurposeOfRemittanceDesc 		,");//40
		query.append("SourceOfFunds, 				");
		query.append("accessRefNum ,				"); //42
		query.append("credentialMode ,				"); //43
		query.append("addPaymentStatus, 			"); //44
		query.append("isPayInvoiced, 				"); //45
		query.append("isAddpayment 					"); //46
		query.append("FROM							");
		query.append("		transfastReceiveInvoiceTransactions	");
		query.append("WHERE									");
		query.append("			PaymentModeId in ('C','G')		");
		//query.append("		AND	isAddpayment='Y' 				");
		query.append("		AND	status not IN ('C','P') 		");
		query.append("		AND	groupId = ?						");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
			
			RGUtil.decryptRowData(result, 12,15,17,19,20,21,28,29,36,37,38);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateAddPaymentResponse(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET	");
			updQry.append("			addpaymentStatus			= ? ,		");//3
			updQry.append("			updatedBy					= ? ,		");//4
			updQry.append("			updatedDate					= GETDATE()	");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND tfpin						= ? 		");//1
			updQry.append("     AND accessRefNum				= ? 		");//2
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
						
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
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
				updateResult = -1;
				Logger.log("Error in updateAddPaymentResponse"+updateResult, "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateAddPaymentResponse"+updateResult, "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
		
	public int updateTransfastInvoiceStatus(String groupId,String tfpin,String recvCountryCode,String paymentMode)
	{
		com.api.remitGuru.component.util.TransFastIntegrations tfCnt= new com.api.remitGuru.component.util.TransFastIntegrations();
		int updResult=-1;
		ArrayList<String> exrateData = new ArrayList<String>();

		exrateData.add(groupId); //0	
		exrateData.add("-7");//1
		exrateData.add(tfpin);//2
		exrateData.add(recvCountryCode);//3
		exrateData.add(paymentMode);//4
				
		HashMap<String, String> resMap = new HashMap<String, String>();
			
		try
		{
			resMap = tfCnt.getInvoiceStatus(exrateData);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling getInvoiceStatus for ref no : " +tfpin, "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
		}
				
		String statusName="",statusId="",outStatus="";
				
		if(null != resMap && resMap.size() > 0)
		{	
			statusName 	= 	resMap.get("StatusName") == null ? "" : resMap.get("StatusName");
			statusId 	=  	resMap.get("Status") == null ? "" : resMap.get("Status");
			outStatus 	=  	resMap.get("OutStatus") == null ? "" : resMap.get("OutStatus");
		}
			
		Logger.log("tfPin :"+tfpin+  " outStatus :"+outStatus , "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);
		
		if(!"".equals(statusName) || (!"".equals(outStatus) && !"UnknownStatus" .equalsIgnoreCase(outStatus)))
		{
			// update status responses in transfast transaction details
			com.api.remitGuru.web.controller.TransFastIntegrationsController transfCntrl = new com.api.remitGuru.web.controller.TransFastIntegrationsController();
			ArrayList txnUpData = new ArrayList<>();
			
			txnUpData.add(groupId);//0
			txnUpData.add("-7");//1
			txnUpData.add(tfpin);//2
			if(!"".equals(outStatus) && "NotPaid".equalsIgnoreCase(outStatus))
			{
				txnUpData.add("NP");//3
				txnUpData.add(outStatus);//4
			}
			else
			{
				txnUpData.add(statusId);//3
				txnUpData.add(statusName);//4
			}	
			txnUpData.add("-7");//5
			
			try
			{
				updResult = transfCntrl.updateTransfastRecvStatus(txnUpData);//tfcntrl.
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling updateTransfastRecvStatus for tfpin : " + tfpin, "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("updateTransfastRecvStatus: "+tfpin+",updResult:"+updResult+",statusName-"+statusName+",outStatus-"+outStatus , "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId.toUpperCase());
		
			if("PAID".equalsIgnoreCase(statusName))
			{
				updResult=-1;
				
				ArrayList invoiceData = new ArrayList();
				
				invoiceData.add(groupId);
				invoiceData.add("-7");
				invoiceData.add(tfpin);
				invoiceData.add("Y");
				invoiceData.add("1234567");
				
				try
				{
					updResult = transfCntrl.updateIsPayInvoiced(invoiceData);
				}
				catch(Throwable t)
				{
					Logger.log("ERROR  in calling  updateIsPayInvoiced:"+tfpin , "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("updateIsPayInvoiced" +tfpin+",updateResult:"+updResult, "AATxnStatusUpdateDaemon.jsp", logname, null, Logger.INFO,groupId);
			}
		
		}
		
		return updResult;
	}
	
	public void callProcessReceiveTransactions(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "AA_TXN_STATUS_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("AA_TXN_STATUS_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "DtbRecvStatusUpdateDaemon.java", logname, e, Logger.CRITICAL, groupId);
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
		Logger.log("AA_TXN_STATUS_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			com.api.remitGuru.component.util.TransFastIntegrations transInt = new  com.api.remitGuru.component.util.TransFastIntegrations();
			com.api.remitGuru.web.controller.TransFastIntegrationsController transfastCnt = new com.api.remitGuru.web.controller.TransFastIntegrationsController ();
			
			// Step 1 : get props details DTB_INTEGRATIONS
			HashMap<String,String> propMap = new HashMap<String,String>();
			String mpesaPayerBranchId="",airtelPayerBranchId="",thresholdAmount="";
			
			try
			{
				propMap = transfastCnt.getApiPropDetails(groupId,"DTB_INTEGRATIONS");
			}
			catch(Throwable t)
			{	
				Logger.log(" Error in getApiPropDetails() ", "DtbRecvStatusUpdateDaemon", logname, t, Logger.CRITICAL, groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				mpesaPayerBranchId 	= propMap.get("mpesaPayerBranchId") == null ? "" : propMap.get("mpesaPayerBranchId");
				airtelPayerBranchId = propMap.get("airtelPayerBranchId") == null ? "" : propMap.get("airtelPayerBranchId");
				thresholdAmount     = propMap.get("thresholdAmount") == null ? "" : propMap.get("thresholdAmount");
			}
			else
			{
				Logger.log(" Api  properties not found  for userId  :", "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.DEBUG, groupId);
			}
			
			//Step 2 Get Transaction Details isaddpayment=Y and status not in (C,P)
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransfastRecvProcessTxnList(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String tfpin="",recvCountryCode="",recvCurrencyCode="",recvName="",recvMode="",transferMode="";
					String recvBankName="",payerBranchId="",dtbTxnStatus="",isPayInvoiced="";
					String aaRefNo="",credentialMode="",isAddPayment="",txnAmount="";
					
					String [] temp		= (String [])txnData.get(x);
					
					try
					{
						tfpin				= temp[0] == null ? "" : temp[0];
						aaRefNo				= temp[42] == null ? "" : temp[42];
						recvCountryCode		= temp[30] == null ? "" : temp[30];
						recvCurrencyCode	= temp[5] == null ? "" : temp[5];
						recvName			= temp[29] == null ? "" : temp[29];
						transferMode		= temp[10] == null ? "" : temp[10].trim();
						credentialMode		= temp[43] == null ? "" : temp[43];
						recvBankName		= temp[13] == null ? "" : temp[13];
						payerBranchId		= temp[8] == null ? "" : temp[8];
						dtbTxnStatus		= temp[44] == null ? "" : temp[44];
						isPayInvoiced		= temp[45] == null ? "" : temp[45];
						isAddPayment		= temp[46] == null ? "" : temp[46];
						txnAmount           = temp[6] == null ? "" : temp[6];

					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+tfpin+","+recvCountryCode+","+recvCurrencyCode+","+recvName+","+transferMode+","+aaRefNo+","+dtbTxnStatus, "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);	

					if (!"Y".equalsIgnoreCase(isPayInvoiced))
					{
						if(null !=transferMode && !"".equals(transferMode) )
						{
							if ("C".equalsIgnoreCase(transferMode))
							{
								recvMode="DC";
							}
							else if ("2".equalsIgnoreCase(transferMode))
							{
								recvMode="CP";
							}
							else if ("G".equalsIgnoreCase(transferMode))
							{
								recvMode="MW";
							}
						}
						
						Logger.log("Record:("+x+")txnRefNo :"+tfpin+", mode-"+recvMode, "DtbRecvStatusUpdateDaemon", logname, null, Logger.INFO,groupId);	

						Logger.log("Record:("+x+")txnRefNo :"+tfpin+", isAddPayment-"+isAddPayment, "DtbRecvStatusUpdateDaemon", logname, null, Logger.INFO,groupId);	

						if ("Y".equalsIgnoreCase(isAddPayment))
						{
							//Step 3 : Get DTB Status by calling DTB APIs
							ArrayList<String> dtbTxnStatusIntReq = new ArrayList<String>();
							HashMap<String, String> statusApiMap = new HashMap<String, String>();
							String errorDescription="",errorCode="",status="",dtbTxnMode="";
							
							if ("C".equalsIgnoreCase(transferMode))
							{
								// Bank Deposit - DTB Only
								//if("DTB".equalsIgnoreCase(recvBankName) || recvBankName.contains("DIAMOND TRUST BANK") || recvBankName.contains("Diamond Trust Bank") || "Diamond Trust Bank".equalsIgnoreCase(recvBankName)) //need to add more condition
								if ("C".equalsIgnoreCase(credentialMode))
								{
									dtbTxnMode="IFT";
									dtbTxnStatusIntReq.add(groupId);			
						        	dtbTxnStatusIntReq.add("-7");
						        	dtbTxnStatusIntReq.add(tfpin); 			//2 rgtn
						        	dtbTxnStatusIntReq.add("KE_IFT"); 	//3 type
						        	dtbTxnStatusIntReq.add(tfpin); 
									
									try
									{
										statusApiMap = dtbInt.DtbQueryTransactionAll(dtbTxnStatusIntReq);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling DtbQueryTransactionAll()  " , "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("DTB IFT DtbQueryTransactionAll : "+statusApiMap.size(), "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);

									if (null !=statusApiMap && statusApiMap.size()>0)
									{
										errorCode			= statusApiMap.get("errorCode") == null ? "" : statusApiMap.get("errorCode");
										errorDescription	= statusApiMap.get("errorDescription") == null ? "" : statusApiMap.get("errorDescription");
										status 				= statusApiMap.get("status") == null ? "" : statusApiMap.get("status");
									}
									Logger.log("DTB IFT Status Int Parse Response : "+tfpin+",status:"+status+",errorCode:"+errorCode+",errorDescription:"+errorDescription, "DtbRecvStatusUpdateDaemon", logname, null, Logger.INFO,groupId);
								}
								else //other Bank
					            {   
									try
									{
									    double txnAmounts = Double.parseDouble(txnAmount);
									    double thresholdAmounts = Double.parseDouble(thresholdAmount);

									    if (txnAmounts <= thresholdAmounts) 
									    {
									    	
									    	dtbTxnMode="PESALINK";
											dtbTxnStatusIntReq.add(groupId);			
								        	dtbTxnStatusIntReq.add(tfpin); 			//2 rgtn
								        	dtbTxnStatusIntReq.add(aaRefNo); 
											
											try
											{
												statusApiMap = dtbInt.dtbPesalinkTxnStatus(dtbTxnStatusIntReq);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling dtbPesalinkTxnStatus()  " , "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
											}
											
											Logger.log("dtbPesalinkTxnStatus  : "+statusApiMap.size(), "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);

											if (null !=statusApiMap && statusApiMap.size()>0)
											{
												errorCode			= statusApiMap.get("errorCode") == null ? "" : statusApiMap.get("errorCode");
												errorDescription	= statusApiMap.get("errorDescription") == null ? "" : statusApiMap.get("errorDescription");
												status 				= statusApiMap.get("txnStatus") == null ? "" : statusApiMap.get("txnStatus");
											}
											
											Logger.log("dtbPesalinkTxnStatus Status Int Parse Response : "+tfpin+",status:"+status+",errorCode:"+errorCode+",errorDescription:"+errorDescription, "DtbRecvStatusUpdateDaemon", logname, null, Logger.INFO,groupId);					           
										
									    } 
									    else
									    {
									    	//FTContract
											dtbTxnMode="RTGS";
											dtbTxnStatusIntReq.add(groupId);			
								        	dtbTxnStatusIntReq.add("-7");
								        	dtbTxnStatusIntReq.add(tfpin); 			//2 rgtn
								        	dtbTxnStatusIntReq.add("KE_RTGS"); 	    //3 type
								        	dtbTxnStatusIntReq.add(tfpin); 
											
											try
											{
												statusApiMap = dtbInt.DtbQueryTransactionAll(dtbTxnStatusIntReq);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling DtbQueryTransactionAll()  " , "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
											}
											
											Logger.log("DTB IFT DtbQueryTransactionAll : "+statusApiMap.size(), "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);

											if (null !=statusApiMap && statusApiMap.size()>0)
											{
												errorCode			= statusApiMap.get("errorCode") == null ? "" : statusApiMap.get("errorCode");
												errorDescription	= statusApiMap.get("errorDescription") == null ? "" : statusApiMap.get("errorDescription");
												status 				= statusApiMap.get("status") == null ? "" : statusApiMap.get("status");
											}
											Logger.log("DTB IFT Status Int Parse Response : "+tfpin+",status:"+status+",errorCode:"+errorCode+",errorDescription:"+errorDescription, "DtbRecvStatusUpdateDaemon", logname, null, Logger.INFO,groupId);
									
									    }

									} 
									catch(Throwable t)
									{	
										Logger.log("ERROR  in NumberFormat  txnAmounts", "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
									}
									
								 }
							}
							else if ("G".equalsIgnoreCase(transferMode))
							{
								
								String walletType="",dtbWalletResponse="";
								//Wallet Mapping 
								if (payerBranchId.equalsIgnoreCase(mpesaPayerBranchId))
								{
									dtbTxnMode="MPESA";
								}
								else if (payerBranchId.equalsIgnoreCase(airtelPayerBranchId))
								{
									dtbTxnMode="Airtel Money";
								}
								else
								{
						        	Logger.log("PayerBranchId not matched : "+payerBranchId+", walletType: "+walletType, "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.ERROR,groupId);
						        	continue;
								}
								
								if (!"".equalsIgnoreCase(dtbTxnMode))
								{
									dtbTxnStatusIntReq.add(groupId);			
						        	dtbTxnStatusIntReq.add("-7");
						        	dtbTxnStatusIntReq.add(tfpin); 			//2 rgtn
						        	dtbTxnStatusIntReq.add("KE_MOMO_B2C"); 	//3 type
						        	dtbTxnStatusIntReq.add(tfpin); 
									
									try
									{
										statusApiMap = dtbInt.DtbQueryTransactionAll(dtbTxnStatusIntReq);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling DtbQueryTransactionAll()  " , "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("dtbWalletPaymentReceiveFlow DtbQueryTransactionAll : "+statusApiMap.size(), "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);

									if (null !=statusApiMap && statusApiMap.size()>0)
									{
										errorCode			= statusApiMap.get("errorCode") == null ? "" : statusApiMap.get("errorCode");
										errorDescription	= statusApiMap.get("errorDescription") == null ? "" : statusApiMap.get("errorDescription");
										status 				= statusApiMap.get("status") == null ? "" : statusApiMap.get("status");
									}
									
									Logger.log("dtbWalletPaymentReceiveFlow Status Int Parse Response : "+tfpin+",status:"+status+",errorCode:"+errorCode+",errorDescription:"+errorDescription, "DtbRecvStatusUpdateDaemon", logname, null, Logger.INFO,groupId);
								}
					        }
							
							if(null!=status && !"".equalsIgnoreCase(status))
							{
								int updateStatus=-1;
								ArrayList addPayment = new ArrayList();
								
								addPayment.add(groupId);		//0
								addPayment.add(tfpin);			//1
								addPayment.add(aaRefNo);		//2
								addPayment.add(status);			//3
								addPayment.add("-7");			//4 updatedBy
									
								try
								{
									updateStatus = updateAddPaymentResponse(addPayment);
								}
								catch(Exception e)
								{
									Logger.log("updateAddPaymentResponse- update AA Status Failed : "+tfpin,  "DtbRecvStatusUpdateDaemon.java", logname, e, Logger.CRITICAL, groupId);
								}
								
								Logger.log("DTB Status- updatedflag:"+updateStatus+",status-"+status+",aaRefNo-"+aaRefNo,  "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO, groupId);
							
								if("success".equalsIgnoreCase(status) || ("ACCP".equalsIgnoreCase(status) && "C2".equalsIgnoreCase(credentialMode)))
								{
									if (!"Y".equalsIgnoreCase(isPayInvoiced))
									{
										ArrayList putRequest = new ArrayList();
										HashMap<String, String> putResponse = new HashMap<>();
										
										putRequest.add(groupId);			//0	
										putRequest.add("-7");				//1
										putRequest.add(tfpin);				//2
										putRequest.add(recvCountryCode);	//3 
										putRequest.add(recvCurrencyCode);	//4 
										putRequest.add(recvMode);			//5
										putRequest.add(credentialMode);		//6
										
										try
										{
											putResponse = transInt.putPayInvoiceIntegration(putRequest);
										}
										catch(Throwable t)
										{
											Logger.log("ERROR  in calling  putPayInvoiceIntegration API "+tfpin+""+putResponse , "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
										}

										Logger.log("processTransaction - putPayInvoiceIntegration Res "+tfpin+",putResponse:"+putResponse , "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);

									}
									
									int statusUpdated=-1;
									
									try
									{
										statusUpdated = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
									}
									catch(Throwable t)
									{
										Logger.log("PAY-updateTransfastInvoiceStatus" +tfpin+"-"+ statusUpdated, "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
									}
								
									Logger.log("processTransaction - updateTransfastInvoiceStatus:" +tfpin+",updateStatus:"+ statusUpdated, "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);
								}
							}
							else
							{
								Logger.log("DTB Status Blank", "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);
							}
						}
						else
						{
							//update mastercard status 
							
							int statusUpdated=-1;
							
							try
							{
								statusUpdated = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
							}
							catch(Throwable t)
							{
								Logger.log("PAY-updateTransfastInvoiceStatus" +tfpin+"-"+ statusUpdated, "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
							}
						
							Logger.log("processTransaction - updateTransfastInvoiceStatus:" +tfpin+",updateStatus:"+ statusUpdated, "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);
						
						}
						
					}
					else
					{
						Logger.log("Already Paid ",  "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO, groupId);
					}
				}
			}	
			else
			{
				Logger.log("No Records Found to update Status ",  "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO, groupId);
			}
		}
		else
		{
			Logger.log("DtbRecvStatusUpdateDaemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO, groupId);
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
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus",  "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL, groupId);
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
		DtbRecvStatusUpdateDaemon daemon = new DtbRecvStatusUpdateDaemon();	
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
					if("DTBK".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "DtbRecvStatusUpdateDaemon.java", logname, null, Logger.INFO,((String)grpArr[i]));
					
						DtbRecvStatusUpdateDaemon mgDeamon = new DtbRecvStatusUpdateDaemon();
					
						mgDeamon.callProcessReceiveTransactions((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "DtbRecvStatusUpdateDaemon.java", logname, t, Logger.CRITICAL);
		}
	}
}
