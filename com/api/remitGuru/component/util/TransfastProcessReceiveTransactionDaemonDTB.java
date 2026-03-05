package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.TransactionQueriesController;


public class TransfastProcessReceiveTransactionDaemonDTB {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	String logname="ProcessReceiveTransactionDaemonDTB";
	DTBIntegration dtbIntg=new DTBIntegration();
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getTransfastRecvProcessTxnList(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("a.TfPin 						,");//0
		query.append("a.AgentBranchId 				,");
		query.append("a.Status	 					,");
		query.append("a.StatusName					,");
		query.append("a.TransactionDate				,");
		query.append("a.ReceiveCurrencyIsoCode 		,");//5
		query.append("a.ReceiveAmount				,");
		query.append("a.SendAmount 					,");
		query.append("a.PayoutBranchId 				,");
		query.append("a.ExchangeRate 				,");
		query.append("a.PaymentModeId 				,");//10
		query.append("a.PaymentModeName				,");	 
		query.append("a.AccountNumber 				,");
		query.append("a.BankName  					,");
		query.append("a.BankBranch 					,");
		query.append("a.SenderFullName				,");//15
		query.append("a.SenderId 					,");
		query.append("a.SenderIDNumber 				,");
		query.append("a.SenderIDType	 			,");
		query.append("a.SenderAddress 				,");
		query.append("a.SenderIDDateExpiry 			,");//20
		query.append("a.SenderDateofBirth 			,");
		query.append("a.SenderCityId 				,");
		query.append("a.SenderCityName				,"); 
		query.append("a.SenderStateId 				,");
		query.append("a.SenderStateName 			,");//25
		query.append("a.SenderCountryIsoCode		,"); 
		query.append("a.SenderCountryName 			,");
		query.append("a.SenderPhoneMobile 			,");
		query.append("a.ReceiverFullName 			,");
		query.append("a.ReceiverCountryIsoCode		,");//30 
		query.append("a.ReceiverCountryName 		,");
		query.append("a.ReceiverStateId 			,");
		query.append("a.ReceiverStateName 			,");
		query.append("a.ReceiverCityId 				,");
		query.append("a.ReceiverCityName			,");//35
		query.append("a.ReceiverAddress				,");
		query.append("a.ReceiverPhoneMobile 		,");
		query.append("a.ReceiverPhoneHome	 		,");
		query.append("a.PurposeOfRemittanceId 		,");
		query.append("a.PurposeOfRemittanceDesc 	,");//40
		query.append("a.SourceOfFunds,				");
		query.append("a.isAcknowledged,		 		");//42
		query.append("a.credentialMode,				");//43
		query.append("a.isAddPayment,				");//44
		query.append("a.isAComplaintRaised,			");//45
		query.append("a.payeeBankId,			 	");//46
		query.append("b.action,			 			");//47
		query.append("b.sendCurrencyCode,			 ");//48
		query.append("a.fee          			 	");//49
		query.append(" FROM							 	");
		query.append("		transfastReceiveInvoiceTransactions	a,			");
		query.append("		transfastRecvTxnRiskDtls	b					");
		query.append(" WHERE												");
		query.append("			a.Status IN ('T','NP')						");
		query.append("		AND	a.PaymentModeId in ('C','G')					");
		query.append("		AND	(a.isAddPayment is null OR a.isAddPayment='')	");
		query.append("		AND	a.tfpin=b.tfpin 							");
		query.append("		AND	a.groupid=b.groupid 						");
		query.append("		AND	a.PaymentModeId=b.paymentMode 				");
		query.append("		AND	a.SenderCountryIsoCode=b.sendCountryCode 	");
		query.append("		AND	b.recordstatus='A' 							");
		query.append("		AND	a.groupId = ?								");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
			
			RGUtil.decryptRowData(result, 12,15,17,19,20,21,28,29,36,37,38);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getMastercardErrorCodeMap(String groupId,String errorCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append(" SELECT									");
		query.append("mcErrorCode,								");//0
		query.append("mcErrorDesc,								");//1
		query.append("aaErrorCode,	 							");//2
		query.append("aaErrorDesc								");//3
		query.append(" FROM										");
		query.append("		TransfastAccessErrorCodeMap			");
		query.append(" WHERE									");
		query.append("			groupId = ?						");
		query.append("	AND aaErrorCode = ? 					");
		query.append("	AND	isActive = 'Y'						");
	
		params.add(groupId);
		paramTypes.add(0);
		params.add(errorCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMastercardErrorCodeMap", "TransfastProcessReceiveTransactionDaemonDTB.java", logname, t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateAddPaymentFlagAndStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET	");
			updQry.append("			isAddPayment				= ? ,		");//2
			updQry.append("			accessRefNum				= ? ,		");//3
			updQry.append("			addpaymentStatus			= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//5
			updQry.append("			updatedDate					= GETDATE()	");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND tfpin						= ? 		");//1
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(2));
			paramTypes.add(0);			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);	
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateAddPaymentResponse"+updateResult, "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateAddPaymentResponse"+updateResult, "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
		return updateResult;
	}
	
	public String getFormattedMobileNumber (String groupId,String paymentModeType,String countryCode,String fullNumber)
	{
		String formattedMobNo="";
		
		ArrayList countryInfo = new ArrayList();
		CountryController countryCntrl = new CountryController();
		
		try
		{
			countryInfo = countryCntrl.getCountryDetails(countryCode,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "API_Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		
		String countryPhoneCode= "";
		
		if(countryInfo != null && countryInfo.size() > 0)
		{
			String [] temp	= (String [])countryInfo.get(0);
			
			countryPhoneCode	= (temp[3] == null) ? "" : temp[3];
			Logger.log("countryPhoneCode : " + countryCode+",countryPhoneCode-"+countryPhoneCode, "API_Transactions.jsp", "Transactions", null , Logger.INFO,  groupId);
		}
		
		String mobileNumber="";
		
		if (fullNumber.startsWith(countryPhoneCode))
		{
			mobileNumber = fullNumber.substring(countryPhoneCode.length());
		}
		else
		{
			mobileNumber = fullNumber;
		}

		if(paymentModeType.equalsIgnoreCase("PesaLink"))
		{
			formattedMobNo = "+" + countryPhoneCode + "-" + mobileNumber;
		}
		else if(paymentModeType.equalsIgnoreCase("MPESA"))
		{
			formattedMobNo = countryPhoneCode + mobileNumber;
		}
		else if(paymentModeType.equalsIgnoreCase("Airtel Money"))
		{
			formattedMobNo =  mobileNumber;
		}
		
		return formattedMobNo;
	}
	
	public HashMap<String, String> dtbWalletPaymentReceiveFlow (ArrayList <String> exData)
	{
		HashMap<String, String> dtbPaymentResponseMap = new HashMap<String, String>();
		DTBIntegration dtbInt = new DTBIntegration();
		
		String groupId             	= exData.get(0) == null ? "" : exData.get(0);
		String userId              	= exData.get(1) == null ? "" : exData.get(1);
		String tfPin   				= exData.get(2) == null ? "" : exData.get(2);
		String recvMobileNumber     = exData.get(3) == null ? "" : exData.get(3);
		String txnAmount   			= exData.get(4)	== null ? "" : exData.get(4);
		String senderMobileNumber   = exData.get(5) == null ? "" : exData.get(5);
		String senderName    		= exData.get(6) == null ? "" : exData.get(6);
		String recvCurrencyCode    	= exData.get(7) == null ? "" : exData.get(7);
		String walletType    		= exData.get(8) == null ? "" : exData.get(8);
		String recvCountryCode    	= exData.get(9) == null ? "" : exData.get(9);
		String sendCountryCode    	= exData.get(10) == null ? "" : exData.get(10);
		
        String formattedSenderNumber = "";
		try 
        {
			formattedSenderNumber = getFormattedMobileNumber(groupId,walletType,sendCountryCode,senderMobileNumber);
        }
        catch(Throwable t)
        {
        	 Logger.log("ERROR  in calling getReceiveFlowBankMapDtls " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
        }

        String  formattedReceiverNumber = "" ;
        //msisdn formatting required
		
		try 
		{
			formattedReceiverNumber = getFormattedMobileNumber(groupId,walletType,recvCountryCode,recvMobileNumber);
		}
		catch(Throwable t)
		{
		    Logger.log("ERROR  in calling getReceiveFlowBankMapDtls " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
		}
		
		
		ArrayList recvData =new ArrayList();
		HashMap<String, String> walletPaymentRes = new HashMap<String, String>();
		
        recvData.add(groupId);		//0
		recvData.add("-7");		//1
		recvData.add(tfPin);     	//2 benAccountNo
		recvData.add(formattedReceiverNumber);    //3 beneficiaryMsisdn
		recvData.add(txnAmount);    //4 transactionAmount
		recvData.add(formattedSenderNumber);    //5 customerMsisdn
		recvData.add(senderName);    //6 customerName
		recvData.add(recvCurrencyCode);    //7 currency
		recvData.add(walletType);    //walletType
		
		try 
		{
			walletPaymentRes = dtbIntg.dtbMpesaAndAirtelB2c(recvData);
		}
		catch(Throwable t) 
		{
			 Logger.log("ERROR  in calling dtbMpesaAndAirtelB2c for Airtel " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
		}
      
		Logger.log("dtbWalletPaymentReceiveFlow Integration Response : "+tfPin+"-"+walletPaymentRes.size(), "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
		  
		String errorDescription="",errorCode="",status="",responseCode="",cbsReference="";
		  
		if(null != walletPaymentRes && walletPaymentRes.size()>0)
		{
			status           	= walletPaymentRes.get("status") == null ? "" : walletPaymentRes.get("status");
			responseCode     	= walletPaymentRes.get("responseCode") == null ? "" : walletPaymentRes.get("responseCode");
			errorCode 			= walletPaymentRes.get("errorCode") == null ? "" : walletPaymentRes.get("errorCode");
			errorDescription 	= walletPaymentRes.get("errorDescription") == null ? "" : walletPaymentRes.get("errorDescription");
			cbsReference 		= walletPaymentRes.get("cbsReference") == null ? "" : walletPaymentRes.get("cbsReference");

			Logger.log("dtbWalletPaymentReceiveFlow Parse Response : "+tfPin+",responseCode:"+responseCode+",cbsReference:"+cbsReference+",errorCode:"+errorCode+",errorDescription:"+errorDescription, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);

			if("".equalsIgnoreCase(cbsReference) && "".equalsIgnoreCase(errorCode)) 
			{
				ArrayList<String> dtbRateIntReq = new ArrayList<String>();
				HashMap<String, String> statusApiMap = new HashMap<String, String>();

				dtbRateIntReq.add(groupId);			
				dtbRateIntReq.add("-7");
				dtbRateIntReq.add(tfPin); 			//2 rgtn
				dtbRateIntReq.add("KE_MOMO_B2C"); 	//3 type
				dtbRateIntReq.add(tfPin); 
				
				try
				{
					statusApiMap = dtbInt.DtbQueryTransactionAll(dtbRateIntReq);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR  in calling DtbQueryTransactionAll()  " , "Transactions.java", logname, t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("dtbWalletPaymentReceiveFlow DtbQueryTransactionAll : "+statusApiMap.size(), "Transactions.java", logname, null, Logger.INFO,groupId);

				if (null !=statusApiMap && statusApiMap.size()>0)
				{
					responseCode		= statusApiMap.get("responseCode") == null ? "" : statusApiMap.get("responseCode");
					cbsReference	    = statusApiMap.get("cbsReference") == null ? "" : statusApiMap.get("cbsReference");
					errorCode			= statusApiMap.get("errorCode") == null ? "" : statusApiMap.get("errorCode");
					errorDescription	= statusApiMap.get("errorDescription") == null ? "" : statusApiMap.get("errorDescription");
					status 				= statusApiMap.get("status") == null ? "" : statusApiMap.get("status");
				}
				
				Logger.log("dtbWalletPaymentReceiveFlow Status Int Parse Response : "+tfPin+",responseCode:"+responseCode+",cbsReference:"+cbsReference+",errorCode:"+errorCode+",errorDescription:"+errorDescription, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
			}
			dtbPaymentResponseMap.put("dtbRefNo", cbsReference);
			dtbPaymentResponseMap.put("errorCode", errorCode);
			dtbPaymentResponseMap.put("errorDescription", errorDescription);
			dtbPaymentResponseMap.put("status", status);
			dtbPaymentResponseMap.put("responseCode", responseCode);
		}	
        return dtbPaymentResponseMap;
	}
	
	public HashMap<String, String> dtbPesalinkPaymentReceiveFlow (ArrayList <String> exData)
	{
		HashMap<String, String> dtbPaymentResponseMap = new HashMap<String, String>();
		DTBIntegration dtbInt = new DTBIntegration();
		
		String groupId             	= exData.get(0) == null ? "" : exData.get(0);
		String userId              	= exData.get(1) == null ? "" : exData.get(1);
		String tfPin   				= exData.get(2) == null ? "" : exData.get(2);
		String transactionDate     	= exData.get(3) == null ? "" : exData.get(3);
		String recvCreditAccount   	= exData.get(4)	== null ? "" : exData.get(4);
		String recvCreditAmount    	= exData.get(5) == null ? "" : exData.get(5);
		String recvCreditBranch    	= exData.get(6) == null ? "" : exData.get(6);
		String recvMsisdn    		= exData.get(7) == null ? "" : exData.get(7);
		String senderMsisdn    		= exData.get(8) == null ? "" : exData.get(8);
		String senderName    		= exData.get(9) == null ? "" : exData.get(9);
		String recvBank	    		= exData.get(10) == null ? "" : exData.get(10);
		String recvCountryCode	    = exData.get(11) == null ? "" : exData.get(11);
		String recvCurrencyCode	    = exData.get(12) == null ? "" : exData.get(12);
		String sendCountryCode	    = exData.get(13) == null ? "" : exData.get(13);
		String pesalinkBankBranchCode = exData.get(14) == null ? "" : exData.get(14);

		String paymentType          = "PesaLink";
		String endToEndId			= "";
		//msisdn formatting required
		String formattedSenderMsisdn="";
		try 
        {
			formattedSenderMsisdn = getFormattedMobileNumber(groupId,paymentType,sendCountryCode,senderMsisdn);
        }
        catch(Throwable t)
        {
        	 Logger.log("ERROR  in calling getReceiveFlowBankMapDtls " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
        }
		
		//msisdn formatting required
		String formattedReceiverMsisdn="";
		try 
		{
			formattedReceiverMsisdn = getFormattedMobileNumber(groupId,paymentType,recvCountryCode,recvMsisdn);
		}
		catch(Throwable t)
		{
		    Logger.log("ERROR  in calling getReceiveFlowBankMapDtls " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
		}
		
		// 1. need to check Mapping MasterCard <--> Dtb mapping handle by masyercard only
		/*
		String pesalinkBankBranchCode="";
		
		BankController bnkCnt = new BankController();
		
		ArrayList bankReq  = new ArrayList();
		ArrayList bankRes  = new ArrayList();
		
		bankReq.add(groupId);
		bankReq.add(recvCountryCode);
		bankReq.add(recvCurrencyCode);
		bankReq.add(recvBank);
		bankReq.add("");
		
		try 
        {
			bankRes = bnkCnt.getReceiveFlowBankMapDtls(bankReq);
        }
        catch(Throwable t)
        {
        	 Logger.log("ERROR  in calling getReceiveFlowBankMapDtls " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
        }
		
        Logger.log("getReceiveFlowBankMapDtls  :" + bankRes.size(), "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
		
        if(bankRes != null && bankRes.size() > 0)
		{
			String [] temp1		= (String []) bankRes.get(0);
			pesalinkBankBranchCode	= temp1[1]  == null ? "" : temp1[1];
		}	
        
        Logger.log("getReceiveFlowBankMapDtls  :" + recvBank+"<-->"+pesalinkBankBranchCode, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
		*/
		if (null !=pesalinkBankBranchCode && !"".equalsIgnoreCase(pesalinkBankBranchCode))
		{
			ArrayList recvData =new ArrayList();
			HashMap<String, String> pesalinkAcctValRes = new HashMap<String, String>();
			
	        recvData.add(groupId);
			recvData.add(tfPin);
			recvData.add(recvCreditAccount);     //benAccountNo
			recvData.add(pesalinkBankBranchCode);    //branchCode
			
			try 
	        {
				pesalinkAcctValRes = dtbIntg.dtbPesalinkAcctValidate(recvData);
	        }
	        catch(Throwable t)
	        {
	        	 Logger.log("ERROR  in calling dtbPesalinkAcctValidate " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
	        }
			
	        Logger.log("dtbPesalinkPaymentReceiveFlow AcctValidate Response :" + pesalinkAcctValRes.size(), "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
	          
	        String status="",responseCode="";
	        String errorCode="", errorDescription="";
	          
	        if(null != pesalinkAcctValRes && pesalinkAcctValRes.size()>0)
	        {
	        	status 	= pesalinkAcctValRes.get("status") == null ? "" : pesalinkAcctValRes.get("status");
	        	errorCode 	= pesalinkAcctValRes.get("errorCode") == null ? "" : pesalinkAcctValRes.get("errorCode");
	        	 
	        	Logger.log("dtbPesalinkPaymentReceiveFlow Parse Response - tfpin : "+tfPin+",status:"+status+",errorCode:"+errorCode, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);

				// if blank response or timeout
				HashMap<String, String> pesaSingleQryTrRes = new HashMap<String, String>(); 

				if ("SUCCESS".equalsIgnoreCase(status))
				{
					//call status enquiry with DR ref no.
					ArrayList<String> dtbPesaSingleIntReq = new ArrayList<String>();
					dtbPesaSingleIntReq.add(groupId);			
					dtbPesaSingleIntReq.add(tfPin);			
					dtbPesaSingleIntReq.add(recvCreditAmount); 	        //txn_amount	
					dtbPesaSingleIntReq.add(pesalinkBankBranchCode);      //receiverBankCode
					dtbPesaSingleIntReq.add(recvCreditAccount); 			//benAccountNo
					dtbPesaSingleIntReq.add(formattedReceiverMsisdn);
					dtbPesaSingleIntReq.add(formattedSenderMsisdn);		   //sender_msisdn	
					dtbPesaSingleIntReq.add(senderName); 		    //sender_name
					
					try
					{
						pesaSingleQryTrRes = dtbIntg.dtbPesaLinkSingleTransfer(dtbPesaSingleIntReq);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling dtbPesaLinkSingleTransfer()  " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
					}
						
					Logger.log("dtbPesalinkPaymentReceiveFlow - dtbPesaLinkSingleTransfer Response: "+pesaSingleQryTrRes, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
					
					if(null != pesaSingleQryTrRes && pesaSingleQryTrRes.size()>0)
					{
						status 			=  pesaSingleQryTrRes.get("status") == null ? "" : pesaSingleQryTrRes.get("status");
						endToEndId		=  pesaSingleQryTrRes.get("endToEndId") == null ? "" : pesaSingleQryTrRes.get("endToEndId") ;
						errorCode		=  pesaSingleQryTrRes.get("errorCode") == null ? "" : pesaSingleQryTrRes.get("errorCode");
						errorDescription = pesaSingleQryTrRes.get("errorDescription") == null ? "" : pesaSingleQryTrRes.get("errorDescription");
						
						Logger.log("dtbPesalinkPaymentReceiveFlow Query Transfer Parse Response- tfpin : "+tfPin+",errorCode:"+errorCode, "Transactions.java", logname, null, Logger.INFO,groupId);

						if ("".equalsIgnoreCase(endToEndId) && "".equalsIgnoreCase(errorCode))
						{
							//call status enquiry with DR ref no.
							HashMap<String, String> statusApiMap = new HashMap<String, String>(); 
							ArrayList dtbRateIntReq = new ArrayList<String>();
							
							dtbRateIntReq.add(groupId);			//0
							dtbRateIntReq.add(userId);			//1 userId  
							dtbRateIntReq.add(tfPin); 			//2 rgtn
							dtbRateIntReq.add("KE_IPSL"); 		//3 type
							dtbRateIntReq.add(tfPin); //4 externalReference(rgtn)
							
							try
							{
								statusApiMap = dtbInt.DtbQueryTransactionAll(dtbRateIntReq);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling DtbQueryTransactionAll()  " , "Transactions.java", logname, t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("dtbPesalinkPaymentReceiveFlow DtbQueryTransactionAll Response : "+statusApiMap.size(), "Transactions.java", logname, null, Logger.INFO,groupId);

							if (null !=statusApiMap && statusApiMap.size()>0)
							{
								responseCode		= statusApiMap.get("responseCode") == null ? "" : statusApiMap.get("responseCode");
								endToEndId	        = statusApiMap.get("endToEndId") == null ? "" : statusApiMap.get("endToEndId");
								errorCode			= statusApiMap.get("errorCode") == null ? "" : statusApiMap.get("errorCode");
								errorDescription	= statusApiMap.get("errorDescription") == null ? "" : statusApiMap.get("errorDescription");
								status 				= statusApiMap.get("status") == null ? "" : statusApiMap.get("status");
							}
							
							Logger.log("dtbPesalinkPaymentReceiveFlow Status API Parse tfPin : "+tfPin+",endToEndId:"+endToEndId+",errorCode:"+errorCode, "Transactions.java", logname, null, Logger.INFO,groupId);
							
							dtbPaymentResponseMap.put("dtbRefNo", endToEndId);
							dtbPaymentResponseMap.put("status", status);
							dtbPaymentResponseMap.put("responseCode", responseCode);
							dtbPaymentResponseMap.put("errorCode", errorCode);
							dtbPaymentResponseMap.put("errorDescription", errorDescription);
							return dtbPaymentResponseMap;
						}
						else if (!"".equalsIgnoreCase(endToEndId))
						{
							dtbPaymentResponseMap.put("dtbRefNo", endToEndId);
							dtbPaymentResponseMap.put("status", status);
							dtbPaymentResponseMap.put("responseCode", responseCode);
							return dtbPaymentResponseMap;
						}
						else if (!"".equalsIgnoreCase(errorCode))
						{
							dtbPaymentResponseMap.put("errorCode", errorCode);
							dtbPaymentResponseMap.put("errorDescription", errorDescription);
							dtbPaymentResponseMap.put("status", status);
							return dtbPaymentResponseMap;
						}
					}
				}
				else if (!"".equalsIgnoreCase(errorCode) && !"AB05".equalsIgnoreCase(errorCode) && !"AB06".equalsIgnoreCase(errorCode))
				{
					dtbPaymentResponseMap.put("errorCode", errorCode);
					dtbPaymentResponseMap.put("errorDescription", status);
					dtbPaymentResponseMap.put("status", status);
					return dtbPaymentResponseMap;
				}
	        }
		}
		else
		{
			dtbPaymentResponseMap.put("errorCode", "4001");
			dtbPaymentResponseMap.put("errorDescription", "DTB Bank Id not found");
		}
        return dtbPaymentResponseMap;
	}
	
	public HashMap<String, String> dtbIFTDebitPaymentReceiveFlow (ArrayList <String> exData)
	{
		HashMap<String, String> dtbPaymentResponseMap = new HashMap<String, String>();

		DTBIntegration dtbInt	= new DTBIntegration();
		
		String groupId             	= exData.get(0) == null ? "" : exData.get(0);
		String userId              	= exData.get(1) == null ? "" : exData.get(1);
		String tfPin   				= exData.get(2) == null ? "" : exData.get(2);
		String transactionDate     	= exData.get(3) == null ? "" : exData.get(3);
		String recvCreditAccount   	= exData.get(4)	== null ? "" : exData.get(4);
		String recvCreditAmount    	= exData.get(5) == null ? "" : exData.get(5);
		String recvCreditBranch    	= exData.get(6) == null ? "" : exData.get(6);
		String txnChargeAmount    	= exData.get(7) == null ? "" : exData.get(7);
		
		Logger.log("dtbIFTDebitPaymentReceiveFlow tfPin:"+tfPin+"-"+transactionDate+""+recvCreditAmount+""+recvCreditBranch+txnChargeAmount , "API_Transactions.java", logname, null, Logger.INFO,groupId.toUpperCase());
		
		//need to branch id using account number from DTB
		ArrayList branchRequest = new ArrayList();
		String dtbBranchCode="",errorCode="",errorDescription="",dtbApiStatus="";
		HashMap<String, String> branchResponse = new HashMap<String, String>(); 
		
		branchRequest.add(groupId);//0
		branchRequest.add(userId);//1 userId  
		branchRequest.add(recvCreditAccount); //2 externalReference(rgtn) 
		
		try
		{
			branchResponse = dtbInt.DtbQueryAccount(branchRequest);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling CreateTransactionWC() : " , "Transactions.java", logname, t, Logger.CRITICAL,groupId);
		}
		
		if (null !=branchResponse && branchResponse.size()>0)
		{
			errorCode		= branchResponse.get("errorCode") == null ? "" : branchResponse.get("errorCode");
			errorDescription= branchResponse.get("errorDescription") == null ? "" : branchResponse.get("errorDescription");
			dtbBranchCode	= branchResponse.get("branchCode") == null ? "" : branchResponse.get("branchCode");
			dtbApiStatus	= branchResponse.get("status") == null ? "" : branchResponse.get("status");
		}

		if(!"".equals(recvCreditAmount) && !"".equals(dtbBranchCode) && !"".equals(recvCreditAccount))
		{
			
			/*DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		    LocalDateTime dateTime = LocalDateTime.parse(transactionDate, inputFormatter);
		    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		    String formattedTxnDate = dateTime.format(outputFormatter);
			*/

	        OffsetDateTime odt = OffsetDateTime.parse(transactionDate);
	        String formattedTxnDate = odt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
	        
			ArrayList<String> dtbRateIntReq = new ArrayList<String>();
			HashMap<String, String> respResult = new HashMap<String, String>(); 

			dtbRateIntReq.add(groupId);//0
			dtbRateIntReq.add(userId);//1 userId  
			dtbRateIntReq.add(tfPin); //2 externalReference(rgtn) 
			dtbRateIntReq.add(formattedTxnDate); //3 transactionDate
			dtbRateIntReq.add(recvCreditAccount);//4 debittacc
		    dtbRateIntReq.add(recvCreditAmount);//5 debitamount
            dtbRateIntReq.add(dtbBranchCode);	//6 debitbranch	
            dtbRateIntReq.add(txnChargeAmount);	//7 txnChargeAmount	

			try
			{
				respResult = dtbInt.dtbIFTChargeIntegrationReceiveFlowV1(dtbRateIntReq);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling CreateTransactionWC() : " , "Transactions.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log(" dtbIFTDebitPaymentReceiveFlow CreateTransactionWC : "+respResult.size(), "Transactions.java", logname, null, Logger.INFO,groupId);
			
			String externalRef="",cbsRef="",apiStatus="",responseCode="",paymentStatus="",status="";
			
			if(null != respResult && respResult.size()>0)
			{
				responseCode		= respResult.get("responseCode") == null ? "" : respResult.get("responseCode");
				externalRef 		= respResult.get("externalRef") == null ? "" : respResult.get("externalRef");
				cbsRef	        	= respResult.get("cbsRef") == null ? "" : respResult.get("cbsRef");
				apiStatus 			= respResult.get("apiStatus") == null ? "" : respResult.get("apiStatus");
				errorCode			= respResult.get("errorCode") == null ? "" : respResult.get("errorCode");
				errorDescription	= respResult.get("errorDescription") == null ? "" : respResult.get("errorDescription");
				status				= respResult.get("status") == null ? "" : respResult.get("status");

				Logger.log("dtbIFTDebitPaymentReceiveFlow Parse Response "+tfPin+",responseCode:"+responseCode+",errorCode:"+errorCode, "Transactions.java", logname, null, Logger.INFO,groupId);

				// if blank response or timeout
				HashMap<String, String> statusApiMap = new HashMap<String, String>(); 

				if ("".equalsIgnoreCase(responseCode))
				{
					//call status enquiry with DR ref no.
					dtbRateIntReq = new ArrayList<String>();
					dtbRateIntReq.add(groupId);			//0
					dtbRateIntReq.add(userId);			//1 userId  
					dtbRateIntReq.add(tfPin); 			//2 rgtn
					dtbRateIntReq.add("KE_IFT"); 		//3 type
					dtbRateIntReq.add(tfPin); 			//4 externalReference(rgtn)
					
					try
					{
						statusApiMap = dtbInt.DtbQueryTransactionAll(dtbRateIntReq);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling DtbQueryTransactionAll()  " , "Transactions.java", logname, t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("dtbIFTDebitPaymentReceiveFlow DtbQueryTransactionAll : "+statusApiMap.size(), "Transactions.java", logname, null, Logger.INFO,groupId);

					if (null !=statusApiMap && statusApiMap.size()>0)
					{
						responseCode		= statusApiMap.get("responseCode") == null ? "" : statusApiMap.get("responseCode");
						externalRef 		= statusApiMap.get("externalRef") == null ? "" : statusApiMap.get("externalRef");
						cbsRef	        	= statusApiMap.get("cbsReference") == null ? "" : statusApiMap.get("cbsReference");
						apiStatus 			= statusApiMap.get("apiStatus") == null ? "" : statusApiMap.get("apiStatus");
						errorCode			= statusApiMap.get("errorCode") == null ? "" : statusApiMap.get("errorCode");
						errorDescription	= statusApiMap.get("errorDescription") == null ? "" : statusApiMap.get("errorDescription");
						status				= statusApiMap.get("status") == null ? "" : statusApiMap.get("status");
					}
					
					Logger.log("dtbIFTDebitPaymentReceiveFlow status tfPin : "+tfPin+",responseCode:"+responseCode+",errorCode:"+errorCode, "Transactions.java", logname, null, Logger.INFO,groupId);
				}
				
				dtbPaymentResponseMap.put("dtbRefNo", cbsRef);
				dtbPaymentResponseMap.put("errorCode", errorCode);
				dtbPaymentResponseMap.put("errorDescription", errorDescription);
				dtbPaymentResponseMap.put("status", status);
				dtbPaymentResponseMap.put("responseCode", responseCode);
			}
		}
		else if ("FAILURE".equalsIgnoreCase(dtbApiStatus))
		{
			dtbPaymentResponseMap.put("errorCode", "BranchNotFound");
			dtbPaymentResponseMap.put("errorDescription", errorDescription);
		}
		return dtbPaymentResponseMap;
	}
	
	
	public HashMap<String, String> dtbRTGSPaymentReceiveFlow(ArrayList <String> exData)
	{
		TransactionQueriesController txnQueCnt = new TransactionQueriesController();
		HashMap<String, String> dtbPaymentResponseMap = new HashMap<String, String>();
		DTBIntegration dtbInt = new DTBIntegration();
		
		String groupId             	= exData.get(0) == null ? "" : exData.get(0);
		String userId              	= exData.get(1) == null ? "" : exData.get(1);
		String tfPin   				= exData.get(2) == null ? "" : exData.get(2); //2 tfpin
		String recvCurrencyCode     = exData.get(3) == null ? "" : exData.get(3);
		String txnAmount   			= exData.get(4)	== null ? "" : exData.get(4); 
		String recvAccountNumber   	= exData.get(5) == null ? "" : exData.get(5); 
		String senderName    		= exData.get(6) == null ? "" : exData.get(6); 
		String senderAddress    	= exData.get(7) == null ? "" : exData.get(7); 
		String recvName    			= exData.get(8) == null ? "" : exData.get(8); 
		String purposeOfRemmitance  = exData.get(9) == null ? "" : exData.get(9); 
		String sendCountryCode  	= exData.get(10) == null ? "" : exData.get(10); 
		String purposeId 	        = exData.get(11) == null ? "" : exData.get(11);
		
		ArrayList  catalogRes = new ArrayList ();
		
		try
		{
			catalogRes = txnQueCnt.getProcPartnerCatalogMapDetail(groupId, "RTGS","PURPOSE",purposeId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getProcPartnerCatalogMapDetail()  ","TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
		}
		Logger.log("dtbRtgsPurposeMapRes for :"+tfPin +"-"+catalogRes.size(), "TransfastProcessReceiveTransactionDaemonDTB.java", "RTGSTXN", null, Logger.INFO, groupId);
		
		String rtgsPurposeCode="", rtgsPurposeDesc="";
		//check Mapping 
		if(catalogRes != null && catalogRes.size() > 0)
		{
			String [] temp1	= (String []) catalogRes.get(0);
			rtgsPurposeCode	= temp1[0]  == null ? "" : temp1[0];
			rtgsPurposeDesc = temp1[1]  == null ? "" : temp1[1];
		}
		
		if ("".equalsIgnoreCase(rtgsPurposeCode) || "".equalsIgnoreCase(rtgsPurposeDesc))
		{
			rtgsPurposeCode = "61";
		    rtgsPurposeDesc = "Others";
		}
		
		//send RTGS REQUEST
		HashMap<String, String> rtgsQryTrRes = new HashMap<String, String>(); 
		ArrayList<String> dtbRtgsIntReq = new ArrayList<String>();
					
		dtbRtgsIntReq.add(groupId);		        		
		dtbRtgsIntReq.add(userId);			    
		dtbRtgsIntReq.add(tfPin);		        
		dtbRtgsIntReq.add(recvCurrencyCode);	
		dtbRtgsIntReq.add(txnAmount);	
		dtbRtgsIntReq.add(recvName);
		dtbRtgsIntReq.add(recvAccountNumber);	
		dtbRtgsIntReq.add(senderName);			
		dtbRtgsIntReq.add(senderAddress);	
		dtbRtgsIntReq.add(sendCountryCode);	
		dtbRtgsIntReq.add(rtgsPurposeCode);  	
		dtbRtgsIntReq.add(rtgsPurposeDesc);  //11	
					
		try
		{
			rtgsQryTrRes = dtbIntg.dtbSendRtgsRequest(dtbRtgsIntReq);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling dtbSendRtgsRequest()  " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
		}
			
		Logger.log("dtbRTGSPaymentReceiveFlow - dtbSendRtgsRequest Response: "+rtgsQryTrRes, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
					
		String status="",responseCode="",externalRef="";
		String errorCode="", errorDescription="",cbsRef="";
			        
		if(null != rtgsQryTrRes && rtgsQryTrRes.size()>0)
		{
			status 			=  rtgsQryTrRes.get("status") == null ? "" : rtgsQryTrRes.get("status");
			externalRef		=  rtgsQryTrRes.get("externalRef") == null ? "" : rtgsQryTrRes.get("externalRef") ;
			cbsRef          =  rtgsQryTrRes.get("cbsRef") == null ? "" : rtgsQryTrRes.get("cbsRef") ;
			errorCode		=  rtgsQryTrRes.get("errorCode") == null ? "" : rtgsQryTrRes.get("errorCode");
			errorDescription = rtgsQryTrRes.get("errorDescription") == null ? "" : rtgsQryTrRes.get("errorDescription");
						
			Logger.log("dtbRTGSPaymentReceiveFlow Query Transfer Parse Response- tfpin : "+tfPin+",errorCode:"+errorCode, "Transactions.java", logname, null, Logger.INFO,groupId);

			if ("".equalsIgnoreCase(cbsRef) && "".equalsIgnoreCase(errorCode))
			{
				//call status enquiry with DR ref no.
				HashMap<String, String> statusApiMap = new HashMap<String, String>(); 
				ArrayList dtbRateIntReq = new ArrayList<String>();
							
				dtbRateIntReq.add(groupId);			//0
				dtbRateIntReq.add(userId);			//1 userId  
				dtbRateIntReq.add(tfPin); 			//2 rgtn
				dtbRateIntReq.add("KE_RTGS"); 		//3 type
				dtbRateIntReq.add(tfPin);          //4 externalReference(rgtn)
							
				try
				{
					statusApiMap = dtbInt.DtbQueryTransactionAll(dtbRateIntReq);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR  in calling DtbQueryTransactionAll()  " , "Transactions.java", logname, t, Logger.CRITICAL,groupId);
				}
							
				Logger.log("dtbRTGSPaymentReceiveFlow DtbQueryTransactionAll Response : "+statusApiMap.size(), "Transactions.java", logname, null, Logger.INFO,groupId);

				if (null !=statusApiMap && statusApiMap.size()>0)
				{
					responseCode		= statusApiMap.get("responseCode") == null ? "" : statusApiMap.get("responseCode");
					cbsRef	            = statusApiMap.get("cbsReference") == null ? "" : statusApiMap.get("cbsReference");
					errorCode			= statusApiMap.get("errorCode") == null ? "" : statusApiMap.get("errorCode");
					errorDescription	= statusApiMap.get("errorDescription") == null ? "" : statusApiMap.get("errorDescription");
					status 				= statusApiMap.get("status") == null ? "" : statusApiMap.get("status");
				}
							
				Logger.log("dtbRTGSPaymentReceiveFlow Status Int Parse Response : "+tfPin+",responseCode:"+responseCode+",cbsReference:"+cbsRef+",errorCode:"+errorCode+",errorDescription:"+errorDescription, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
			}
					
			dtbPaymentResponseMap.put("dtbRefNo", cbsRef);
			dtbPaymentResponseMap.put("errorCode", errorCode);
			dtbPaymentResponseMap.put("errorDescription", errorDescription);
			dtbPaymentResponseMap.put("status", status);
			dtbPaymentResponseMap.put("responseCode", responseCode);
		}	
		return dtbPaymentResponseMap;			
	}
	
	public ArrayList getTransfastAccessErrorList(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append(" SELECT									");
		query.append("mcErrorCode,								");//0
		query.append("mcErrorDesc,								");//1
		query.append("aaErrorCode,	 							");//2
		query.append("aaErrorDesc								");//3
		query.append(" FROM										");
		query.append("		TransfastAccessErrorCodeMap			");
		query.append(" WHERE									");
		query.append("			groupId = ?						");
		query.append("		AND	isActive = 'Y'					");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastAccessErrorList", "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTransfastRecvProcessTxnDtls(String groupId,String tfpin)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append("SELECT						");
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
		query.append("senderIsIndividual 			,");//41
		query.append("receiverIsIndividual 			,");//42
		query.append("PayeeBankID		 			,");//43
		query.append("SourceOfFunds, 				 ");
		query.append("fee 				 			");//45
		query.append(" FROM							");
		query.append("		transfastReceiveInvoiceTransactions	");
		query.append(" WHERE									");
		query.append("			Status IN ('T','NP')			");
		query.append("		AND	groupId = ?						");
		query.append("		AND	TfPin = ?						");
		query.append("		AND	( isAddPayment is null OR isAddPayment='')		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(tfpin);
		paramTypes.add(0);
		
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastRecvProcessTxnDtls", "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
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
			Logger.log("ERROR  in calling getInvoiceStatus for ref no : " +tfpin, "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
		}
				
		String statusName="",statusId="",outStatus="";
				
		if(null != resMap && resMap.size() > 0)
		{	
			statusName 	= 	resMap.get("StatusName") == null ? "" : resMap.get("StatusName");
			statusId 	=  	resMap.get("Status") == null ? "" : resMap.get("Status");
			outStatus 	=  	resMap.get("OutStatus") == null ? "" : resMap.get("OutStatus");
		}
			
		Logger.log("tfPin :"+tfpin+  " outStatus :"+outStatus , "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
		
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
				Logger.log("ERROR  in calling updateTransfastRecvStatus for tfpin : " + tfpin, "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("updateTransfastRecvStatus: "+tfpin+",updResult:"+updResult+",statusName-"+statusName+",outStatus-"+outStatus , "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId.toUpperCase());
		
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
					Logger.log("ERROR  in calling  updateIsPayInvoiced:"+tfpin , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("updateIsPayInvoiced" +tfpin+",updateResult:"+updResult, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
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
			daemonResult = checkDaemonStatus(groupId, "PROCESS_RECEIVE_TXN_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("PROCESS_RECEIVE_TXN_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "TransfastProcessReceiveTransactionDaemonDTB", logname, e, Logger.CRITICAL, groupId);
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
		Logger.log("PROCESS_RECEIVE_TXN_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			com.api.remitGuru.component.util.TransFastIntegrations transInt = new  com.api.remitGuru.component.util.TransFastIntegrations();
			com.api.remitGuru.web.controller.TransFastIntegrationsController transfastCnt = new com.api.remitGuru.web.controller.TransFastIntegrationsController ();
			
			// get props details DTB
			HashMap<String,String> propMap = new HashMap<String,String>();
			String mpesaPayerBranchId="",airtelPayerBranchId="",thresholdAmount="";
			
			try
			{
				propMap = transfastCnt.getApiPropDetails(groupId,"DTB_INTEGRATIONS");
			}
			catch(Throwable t)
			{	
				Logger.log(" Error in getApiPropDetails() ", "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL, groupId);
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
			
			//get receive transaction list 
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransfastRecvProcessTxnList(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);	
			
			if(txnData != null &&  txnData.size() > 0)
			{
				for(int x = 0; x < txnData.size(); x++)
				{	
					String tfpin="",recvCountryCode="",recvCurrencyCode="",purposeId="",recvName="",recvMode="",recvBankName="",recvAccountNumber="",transferMode="";
					String sendCountryCode="",senderName="",txnAmount="",receiveAmount="",receiveBankBranch="",purposeOfRemmitance="";
					String recvMobileNumber="",payerBranchId="",transactionDate="",senderMobileNumber="",senderAddress="",sendCurrencyCode="";
					String isAcknowleadge="",credentialMode="",isaddPayment = "",isAComplaintRaised = "",complianceAction="",payeeBankId="",txnFeeAmount="";

					String [] temp		= (String [])txnData.get(x);
					try
					{
						tfpin				= temp[0] == null ? "" : temp[0];
						recvCountryCode		= temp[30] == null ? "" : temp[30];
						recvCurrencyCode	= temp[5] == null ? "" : temp[5];
						recvName			= temp[29] == null ? "" : temp[29];
						recvBankName		= temp[13] == null ? "" : temp[13];
						transferMode		= temp[10] == null ? "" : temp[10].trim();
						recvAccountNumber	= temp[12] == null ? "" : temp[12];
						sendCountryCode		= temp[26] == null ? "" : temp[26];
						recvMobileNumber	= temp[37] == null ? "" : temp[37];
						payerBranchId		= temp[8] == null ? "" : temp[8];
						txnAmount           = temp[6]==  null ? "" : temp[6];
						senderName          = temp[15] == null ? "" : temp[15];
						isAcknowleadge		= temp[42] == null ? "" : temp[42];	
						credentialMode		= temp[43] == null ? "" : temp[43];	
						isaddPayment		= temp[44] == null ? "" : temp[44];	
						isAComplaintRaised  = temp[45] == null ? "" : temp[45];	
						receiveAmount		= temp[6] == null ? "" 	: temp[6];
						receiveBankBranch	= temp[14] == null ? "" : temp[14];	
						transactionDate		= temp[4]  == null ? ""	: temp[4];
						senderMobileNumber  = temp[28]  == null ? "": temp[28];
						payeeBankId			= temp[46]  == null ? "": temp[46];
						complianceAction	= temp[47]  == null ? "": temp[47];
						senderAddress       = temp[19]  == null ? "": temp[19];
						purposeOfRemmitance = temp[40]  == null ? "": temp[40];				
						sendCurrencyCode    = temp[48]  == null ? "": temp[48];
						purposeId           = temp[39]  == null ? "": temp[39];
						txnFeeAmount        = temp[49]  == null ? "": temp[49];
					}
					
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+tfpin+",isaddPayment :"+isaddPayment+", isAComplaintRaised :"+isAComplaintRaised, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);	

					Logger.log("Record:("+x+")txnRefNo :"+tfpin+","+recvCountryCode+","+recvCurrencyCode+","+recvName+","+transferMode+","+recvBankName+","+recvAccountNumber, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);	

					if((null != isaddPayment && !"".equals(isaddPayment)) || ("Y".equalsIgnoreCase(isAComplaintRaised)))
					{
						continue;
					}
					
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
					
					Logger.log("Record:("+x+")txnRefNo :"+tfpin+", mode-"+recvMode+",isAcknowleadge-"+isAcknowleadge, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);	

					if (!"Y".equalsIgnoreCase(isAcknowleadge))
					{
						ArrayList<String> tpData = new ArrayList<String>();
						HashMap<String, String> rateResponse = new HashMap<>();
						
						tpData.add(groupId); //0
						tpData.add("-7");//1
						tpData.add(tfpin);//2
						tpData.add("Request in process");//3
						tpData.add("ER051");//4
						tpData.add("RECV");//5
						tpData.add("");//6 sendCountryCode
						tpData.add(recvCountryCode);//7 recvCountryCode,
						tpData.add(credentialMode);//8 credentialMode
						
						try
						{
							rateResponse = transInt.customercareComplaintsIntegration(tpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
						}
						Logger.log("Acknowledge : "+tfpin+""+rateResponse, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
					
						String complaintId= rateResponse.get("Id") == null ? "" : rateResponse.get("Id");
						
						if (null != complaintId && !"".equalsIgnoreCase(complaintId))
						{
							ArrayList ackonwleadgeData = new ArrayList();
							int  IsAcknowledged=-1; 
							ackonwleadgeData.add(groupId);
							ackonwleadgeData.add("-7");
							ackonwleadgeData.add(tfpin);
							ackonwleadgeData.add("Y");
							ackonwleadgeData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
							try
							{
								IsAcknowledged = transfastCnt.updateIsAcknowledged(ackonwleadgeData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
							}
							Logger.log("IsAcknowledged : "+IsAcknowledged, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
							
							if (IsAcknowledged>0)
							{
								isAcknowleadge="Y";
							}
						}
						else
						{
							Logger.log("IsAcknowledged fail in TransfastRecvTxnProcDaemon  : "+tfpin, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
							//break;
						}
					}
				
					if ("Y".equalsIgnoreCase(isAcknowleadge))
					{
						if ("SUCCESS".equalsIgnoreCase(complianceAction))
						{

							ArrayList<String> recvData = new ArrayList<String>();
							HashMap<String, String> recvResponse = new HashMap<>();
							HashMap<String, String> dtbPaymentResponseMap = new HashMap<>();

							if ("C".equalsIgnoreCase(transferMode))
							{
								// Bank Deposit - DTB Only
								//if("DTB".equalsIgnoreCase(recvBankName) || recvBankName.contains("DIAMOND TRUST BANK") || recvBankName.contains("Diamond Trust Bank") || "Diamond Trust Bank".equalsIgnoreCase(recvBankName)) //need to add more condition
								if ("C".equalsIgnoreCase(credentialMode))
								{	
						        	recvData.add(groupId);		//0
						        	recvData.add("-7");			//1 userId  
						        	recvData.add(tfpin);		//2 externalReference(tfpin) 
						        	recvData.add(transactionDate); 		//3 transactionDate
						        	recvData.add(recvAccountNumber);	//4 debittacc
						        	recvData.add(txnAmount);			//5 debitamount
						        	recvData.add(receiveBankBranch);	//6 debitbranch	
						        	recvData.add(txnFeeAmount);	        //7 txnFeeAmount	       
						        	try 
	                                {
						        		dtbPaymentResponseMap=  dtbIFTDebitPaymentReceiveFlow(recvData);
	     							}
	     							catch(Throwable t)
	     							{
	     								Logger.log("ERROR  in calling IFT Payment" , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
	     							}
						        	
						        	Logger.log("IFT Response: "+dtbPaymentResponseMap.size(), "Transactions.java", logname, null, Logger.INFO,groupId);
								}
								else //pesalink
					            {
								   try
								   {
									    double txnAmounts 		= Double.parseDouble(txnAmount);
									    double thresholdAmounts = Double.parseDouble(thresholdAmount);
									    
									    if(txnAmounts <= thresholdAmounts)
										{
											recvData.add(groupId);		//0
								        	recvData.add("-7");			//1 userId  
								        	recvData.add(tfpin);		//2 externalReference(tfpin) 
								        	recvData.add(transactionDate); 		//3 transactionDate
								        	recvData.add(recvAccountNumber);	//4 debittacc
								        	recvData.add(txnAmount);			//5 debitamount
								        	recvData.add(receiveBankBranch);	//6 debitbranch	
								        	recvData.add(recvMobileNumber);		//7 recvMobileNumber
								        	recvData.add(senderMobileNumber);	//8 senderMobileNumber
								        	recvData.add(senderName);			//9 senderName	
								        	recvData.add(recvBankName);			//10 recvBankName
								        	recvData.add(recvCountryCode);			//11 recvCountryCode
								        	recvData.add(recvCurrencyCode);			//12 recvCurrencyCode
								        	recvData.add(sendCountryCode);			//13 sendCountryCode
								        	recvData.add(payeeBankId);			//14 payeeBankId
	
								        	
								        	try 
			                                {
								        		dtbPaymentResponseMap=  dtbPesalinkPaymentReceiveFlow(recvData);
			     							}
			     							catch(Throwable t)
			     							{
			     								Logger.log("ERROR  in calling dtbPesalinkPaymentReceiveFlow" , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
			     							}
								        	
								        	Logger.log("dtbPesalinkPaymentReceiveFlow Response: "+dtbPaymentResponseMap.size(), "Transactions.java", logname, null, Logger.INFO,groupId);
										}
									    else
										{
											recvData.add(groupId);		        //0
								        	recvData.add("-7");			        //1 userId  
								        	recvData.add(tfpin);		        //2 externalReference(tfpin) 
								        	recvData.add(recvCurrencyCode);	    //3 currencyCode
								        	recvData.add(txnAmount);			//4 debitamount
								        	recvData.add(recvAccountNumber);	//5 debittacc    ----
								        	recvData.add(senderName);			//6 senderfullName
								        	recvData.add(senderAddress);		//7 senderAddress -----
								        	recvData.add(recvName);			    //8 recvFullName
								        	recvData.add(purposeOfRemmitance);  //9 purposeOfRemittanceDesc
								        	recvData.add(sendCountryCode);  	//10 sendCountryCode
								        	recvData.add(purposeId);  	//11 purposeId

								        	try 
			                                {
								        		dtbPaymentResponseMap=  dtbRTGSPaymentReceiveFlow(recvData);
			     							}
			     							catch(Throwable t)
			     							{
			     								Logger.log("ERROR  in calling dtbRTGSPaymentReceiveFlow" , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
			     							}
								        	
								        	Logger.log("dtbRTGSPaymentReceiveFlow Response: "+dtbPaymentResponseMap.size(), "Transactions.java", logname, null, Logger.INFO,groupId);
										}
								}
							    catch(Throwable t)
								{	
										Logger.log("ERROR  in NumberFormat  txnAmounts", "TransfastProcessReceiveTransactionDaemonDTB.java", logname, t, Logger.CRITICAL,groupId);
								}
									
					            }
							}
							else if ("G".equalsIgnoreCase(transferMode))
							{
								
								String walletType="",dtbWalletResponse="";
								//Wallet Mapping 
								if (payerBranchId.equalsIgnoreCase(mpesaPayerBranchId))
								{
									walletType="MPESA";
								}
								else if (payerBranchId.equalsIgnoreCase(airtelPayerBranchId))
								{
									walletType="Airtel Money";
								}
								else
								{
						        	Logger.log("PayerBranchId not matched : "+payerBranchId+", walletType: "+walletType, "Transactions.java", logname, null, Logger.ERROR,groupId);
						        	continue;
								}
								
					        	Logger.log("payerBranchId : "+payerBranchId+", walletType: "+walletType, "Transactions.java", logname, null, Logger.INFO,groupId);

					        	recvData =new ArrayList <> ();
					        	
								recvData.add(groupId);
								recvData.add("-7");
								recvData.add(tfpin);
								recvData.add(recvMobileNumber);    //beneficiaryMsisdn
								recvData.add(txnAmount);           //transactionAmount
								recvData.add(senderMobileNumber);  //customerMsisdn
								recvData.add(senderName);            //customerName
								recvData.add(recvCurrencyCode);    //Currency
								recvData.add(walletType);          //walletType (Airtel Or Mpesa)
								recvData.add(recvCountryCode);			// recvCountryCode
								recvData.add(sendCountryCode);			// sendCountryCode
									
								try 
	                            {
									dtbPaymentResponseMap	= dtbWalletPaymentReceiveFlow(recvData);
	 							}
	 							catch(Throwable t)
	 							{
	 								Logger.log("ERROR  in calling IFT Payment" , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
	 							}
					        	
					        	Logger.log("dtbWalletPaymentReceiveFlow Response: "+dtbPaymentResponseMap.size(), "Transactions.java", logname, null, Logger.INFO,groupId);
							}
							
							// Parsing DTB Response and take action for the mastercard (Put/Cancel)
							if (null !=dtbPaymentResponseMap && dtbPaymentResponseMap.size()>0)
							{
								String dtbRefNo="",dtbResCode="",dtbTxnStatus="",dtbErrorCode="",dtbErrorDesc="";
								
								dtbRefNo 		= dtbPaymentResponseMap.get("dtbRefNo") == null ? "" : dtbPaymentResponseMap.get("dtbRefNo");
								dtbResCode 		= dtbPaymentResponseMap.get("responseCode") == null ? "" : dtbPaymentResponseMap.get("responseCode");
								dtbTxnStatus	= dtbPaymentResponseMap.get("status") == null ? "" : dtbPaymentResponseMap.get("status");
								dtbErrorCode 	= dtbPaymentResponseMap.get("errorCode") == null ? "" : dtbPaymentResponseMap.get("errorCode");
								dtbErrorDesc	= dtbPaymentResponseMap.get("errorDescription") == null ? "" : dtbPaymentResponseMap.get("errorDescription");

					        	Logger.log("DTB Final Response: "+tfpin+",dtbRefNo:"+dtbRefNo+",dtbErrorCode:"+dtbErrorCode+",dtbErrorDesc:"+dtbErrorDesc+",dtbTxnStatus:"+dtbTxnStatus+",dtbResCode:"+dtbResCode, "Transactions.java", logname, null, Logger.INFO,groupId);

								if (null != dtbRefNo && !"".equalsIgnoreCase(dtbRefNo))
								{
									//update add payment flag
									ArrayList addPayment = new ArrayList();
									int updateAddPaymentFlag=-1;

									addPayment.add(groupId);		//0
									addPayment.add(tfpin);			//1
									addPayment.add("Y");			//2
									addPayment.add(dtbRefNo);		//4
									addPayment.add(dtbTxnStatus);	//3
									addPayment.add("-7");			//5 updatedBy
										
									int updatePaymentRes=-1;
										
									try
									{
										updateAddPaymentFlag = updateAddPaymentFlagAndStatus(addPayment);
									}
									catch(Exception e)
									{
										Logger.log("checkFetchTransaction- updateAddPaymentResponse failed : "+tfpin,  "TransfastProcessReceiveTransactionDaemonDTB", logname, e, Logger.CRITICAL, groupId);
									}
									
						        	Logger.log("DTB Add Payment Flag Updated: "+tfpin+",updateAddPaymentFlag:"+updateAddPaymentFlag, "Transactions.java", logname, null, Logger.INFO,groupId);
								}
								else if (null != dtbErrorCode && !"".equalsIgnoreCase(dtbErrorCode))
								{
									//Error Code Mapping
									ArrayList errorResData = new ArrayList();
									
									try
									{
										errorResData = getMastercardErrorCodeMap(groupId,dtbErrorCode);
									}
									catch(Throwable t)
									{
										Logger.log("ERROR: Could Not Get Records By getTransfastAccessErrorList  : ", "TransfastRecvTxnProcDaemon.java", logname, t, Logger.CRITICAL,groupId);
									}
									
									String mcErrorCode="",mcErrorDesc="";
									
									if(errorResData != null &&  errorResData.size() > 0)
									{
										Logger.log("processTransaction - getMastercardErrorCodeMap-size :"+errorResData.size(), "TransfastRecvTxnProcDaemon.java", logname, null, Logger.INFO,groupId);	
										
										String [] errorTemp		= (String [])errorResData.get(0);
										try
										{
											mcErrorCode		= errorTemp[0] == null ? "" : errorTemp[0];
											mcErrorDesc		= errorTemp[1] == null ? "" : errorTemp[1];
											
										}
										catch(Throwable t)
										{
												Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "TransfastRecvTxnProcDaemon.java", logname, t, Logger.CRITICAL);
										}
										
										Logger.log("Mapping Found - dtbErrorCode :"+dtbErrorCode+",mcErrorCode:"+mcErrorCode, "TransfastRecvTxnProcDaemon.java", logname, null, Logger.INFO,groupId);	
									}
									
									if ("".contentEquals(mcErrorCode) || mcErrorCode==null || "".contentEquals(mcErrorDesc) || mcErrorDesc==null)
									{
										mcErrorCode="ER080";
										mcErrorDesc="Transaction Failed  or rejected";
									}
									
									if (null !=mcErrorCode && !"".equalsIgnoreCase(mcErrorCode))
									{
										//need to mark cancel to mastercard
										ArrayList<String> tpData = new ArrayList<String>();
										HashMap<String, String> rateResponse = new HashMap<>();
										
										tpData.add(groupId);
										tpData.add("-7");
										tpData.add(tfpin);
										tpData.add(mcErrorDesc);
										tpData.add(mcErrorCode);
										tpData.add("RECV");
										tpData.add("");
										tpData.add(recvCountryCode);
										tpData.add(credentialMode);
										
										try
										{
											rateResponse = transInt.customercareComplaintsIntegration(tpData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("Rejected customercareComplaintsIntegration Response: "+tfpin+":"+rateResponse, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
										
										if (null !=  rateResponse &&  rateResponse.size()>0)
										{
											
											String Id = rateResponse.get("Id") == null ? "":rateResponse.get("Id");
											int updatePayInvoice=-1;
											
											if (null !=Id && !"".equalsIgnoreCase(Id))
											{
												ArrayList invoiceData = new ArrayList();
												invoiceData.add(groupId);
												invoiceData.add("-7");
												invoiceData.add(tfpin);
												invoiceData.add("Y");
												invoiceData.add("ER080");
												invoiceData.add("1234567");
												
												try
												{
													updatePayInvoice = transfastCnt.updateIsComplaintRaised(invoiceData);
												}
												catch(Throwable t)
												{
													Logger.log("ERROR  in calling updateIsComplaintRaised " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("REJECT-updateIsComplaintRaised" +tfpin+":"+ updatePayInvoice, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
												
												int updateStatus = -1;
												
												try
												{
													updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
												}
												catch(Throwable t)
												{
													Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
											}
										}
									}
									
								}
							}
							
							/*
							if ("Success".equalsIgnoreCase(dtbPaymentResponse))
							{
								// call mastercard put transactions 
								ArrayList putRequest = new ArrayList();
								HashMap<String, String> putResponse = new HashMap<>();
								int statusUpdated=-1;
								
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
									Logger.log("ERROR  in calling  putPayInvoiceIntegration API "+tfpin+""+putResponse , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
								}

								Logger.log("processTransaction - putPayInvoiceIntegration Res "+tfpin+",putResponse:"+putResponse , "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);

								try
								{
									statusUpdated = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
								}
								catch(Throwable t)
								{
									Logger.log("PAY-updateTransfastInvoiceStatus" +tfpin+"-"+ statusUpdated, "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
								}
							
								Logger.log("processTransaction - updateTransfastInvoiceStatus:" +tfpin+",updateStatus:"+ statusUpdated, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
							}
							else if ("Failed".equalsIgnoreCase(dtbPaymentResponse))
							{
								ArrayList<String> tpData = new ArrayList<String>();
								
								HashMap<String, String> rateResponse = new HashMap<>();
								
								tpData.add(groupId);
								tpData.add("-7");
								tpData.add(tfpin);
								tpData.add("Transaction Failed  or rejected");
								tpData.add("ER080");
								tpData.add("RECV");
								tpData.add("");
								tpData.add(recvCountryCode);
								tpData.add(transferMode);
								
								try
								{
									rateResponse = transInt.customercareComplaintsIntegration(tpData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("Rejected customercareComplaintsIntegration Response: "+tfpin+":"+rateResponse, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
								
								if (null !=  rateResponse &&  rateResponse.size()>0)
								{
									int updatePayInvoice=-1;
									
									ArrayList invoiceData = new ArrayList();
									invoiceData.add(groupId);
									invoiceData.add("-7");
									invoiceData.add(tfpin);
									invoiceData.add("Y");
									invoiceData.add("ER080");
									invoiceData.add("1234567");
									
									try
									{
										updatePayInvoice = transfastCnt.updateIsComplaintRaised(invoiceData);
									}
									catch(Throwable t)
									{
										Logger.log("ERROR  in calling updateIsComplaintRaised " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("REJECT-updateIsComplaintRaised" +tfpin+":"+ updatePayInvoice, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
									
									
									int updateStatus = -1;
									
									try
									{
										updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
									}
									catch(Throwable t)
									{
										Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
								}
							}*/
						}
						else if ("FAIL".equalsIgnoreCase(complianceAction))
						{
							//need to mark cancel to mastercard
							ArrayList<String> tpData = new ArrayList<String>();
							HashMap<String, String> rateResponse = new HashMap<>();
							
							tpData.add(groupId);
							tpData.add("-7");
							tpData.add(tfpin);
							tpData.add("Declined by compliance");
							tpData.add("ER20");
							tpData.add("RECV");
							tpData.add("");
							tpData.add(recvCountryCode);
							tpData.add(credentialMode);
							
							try
							{
								rateResponse = transInt.customercareComplaintsIntegration(tpData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("Rejected customercareComplaintsIntegration Response: "+tfpin+":"+rateResponse, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
							
							if (null !=  rateResponse &&  rateResponse.size()>0)
							{
								String Id = rateResponse.get("Id") == null ? "":rateResponse.get("Id");
								int updatePayInvoice=-1;
								
								if (null !=Id && !"".equalsIgnoreCase(Id))
								{
									ArrayList invoiceData = new ArrayList();
									invoiceData.add(groupId);
									invoiceData.add("-7");
									invoiceData.add(tfpin);
									invoiceData.add("Y");
									invoiceData.add("ER20");
									invoiceData.add("1234567");
									
									try
									{
										updatePayInvoice = transfastCnt.updateIsComplaintRaised(invoiceData);
									}
									catch(Throwable t)
									{
										Logger.log("ERROR  in calling updateIsComplaintRaised " , "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("REJECT-updateIsComplaintRaised" +tfpin+":"+ updatePayInvoice, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
									
									int updateStatus = -1;
									
									try
									{
										updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
									}
									catch(Throwable t)
									{
										Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,groupId);
								}
							}
						}
					}
				}	
			}
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL, groupId);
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
		TransfastProcessReceiveTransactionDaemonDTB daemon = new TransfastProcessReceiveTransactionDaemonDTB();	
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
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastProcessReceiveTransactionDaemonDTB", logname, null, Logger.INFO,((String)grpArr[i]));
					
						TransfastProcessReceiveTransactionDaemonDTB mgDeamon = new TransfastProcessReceiveTransactionDaemonDTB();

						mgDeamon.callProcessReceiveTransactions((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastProcessReceiveTransactionDaemonDTB", logname, t, Logger.CRITICAL);
		}
	}
}

