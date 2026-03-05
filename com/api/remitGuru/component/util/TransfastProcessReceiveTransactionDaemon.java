package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class TransfastProcessReceiveTransactionDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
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
		query.append("SourceOfFunds,				 ");
		query.append("isAcknowledged,		 		");//42
		query.append("credentialMode,				");//43
		query.append("isAddPayment,				 	");//44
		query.append("isAComplaintRaised			 ");//45
		query.append(" FROM							 ");
		query.append("		transfastReceiveInvoiceTransactions	");
		query.append(" WHERE									");
		query.append("			Status IN ('T','NP')				");
		//query.append("		AND	StatusName = 'TRANSMIT'			");
		query.append("		AND	PaymentModeId in ('C','G')		");
		//query.append("		AND	isAcknowledged='Y'				");
		query.append("		AND	( isAddPayment is null OR isAddPayment='')	");

		query.append("		AND	groupId = ?						");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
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
			Logger.log("Error in getTransfastAccessErrorList", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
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
		query.append("SourceOfFunds 				 ");
		query.append(" FROM							");
		query.append("		transfastReceiveInvoiceTransactions	");
		query.append(" WHERE									");
		query.append("			Status IN ('T','NP')			");
		//query.append("		AND	StatusName = 'TRANSMIT'			");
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
			Logger.log("Error in getTransfastRecvProcessTxnDtls", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getPreviousAddPaymentDetails(String groupId,String tfpin)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append("SELECT TOP 1							");
		query.append("createdDate 							");//0
		query.append(" FROM									");
		query.append("		AccessApiAddpaymentReqResDtls	");
		query.append(" WHERE								");
		query.append("			groupId = ?					");
		query.append("		AND	TfPin = ?					");
		query.append("		order by createdDate desc		");
		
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
			Logger.log("Error in getTransfastRecvProcessTxnDtls", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	
	public ArrayList getCountrySpecificWaitRuleDtls(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append("SELECT						");
		query.append("releaseType ,					");//0
		query.append("releaseTime ,					");
		query.append("releaseFrequency ,			");
		query.append("releaseUnit ,					");//3
		query.append("startTime ,					");
		query.append("endTime ,						");
		query.append("countryType ,					");//6
		query.append("countryCode 					");//7
		query.append("FROM							");
		query.append("		GrpDaemonTimeMap		");
		query.append("WHERE							");
		query.append("			groupId 		= ?	");
		query.append("		AND	countryType 	= ?	");
		query.append("		AND	countrycode 	= ?	");
		query.append("		AND	isActive = 'Y'		");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountrySpecificWaitRuleDtls", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getBankDtls(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append("SELECT						");
		query.append("countryCode ,					");//0
		query.append("bankCode ,					");
		query.append("bankName ,					");
		query.append("nameEnquiryFlag				");
		query.append(" FROM							");
		query.append("		accessCountryBanks		");
		query.append(" WHERE						");
		query.append("			countryCode = ?		");
		query.append("		AND	mcBankName 	= ?		");
		query.append("		AND	groupId    	= ?		");
		query.append("		AND	recvMode  	= ?		");
		
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateIsWaitToProcessFlag(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET	");
			updQry.append("			isWaitToProcess				= ? ,		");//2
			updQry.append("			updatedBy					= ? ,		");//3
			updQry.append("			updatedDate					= GETDATE()	");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND tfpin						= ? 		");//1
			//updQry.append("     AND ReceiveCurrencyIsoCode		= ? 		");//1
			//updQry.append("     AND ReceiverCountryIsoCode		= ? 		");//1
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(2));
			paramTypes.add(0);			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			//params.add((String)txnData.get(4));
			//paramTypes.add(0);
			//params.add((String)txnData.get(5));
			//paramTypes.add(0);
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
				Logger.log("Error in updateIsWaitToProcessFlag"+updateResult, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateIsWaitToProcessFlag"+updateResult, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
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
				Logger.log("Error in updateAddPaymentResponse"+updateResult, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateAddPaymentResponse"+updateResult, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int getGatewayAttemptCount(String groupId, String tfpin) 
	{
		
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		int count 	= 1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		query.append(" Select count (tfpin) from AccessApipaymentFeeReqResDtls	");
		query.append("	where groupId= ?								");//2
		query.append(" AND	tfpin=?						 		");//0
		query.append(" AND " + rgUtil.convertDateFormat("CONVERT(VARCHAR, createdDate, 106)", groupId) + "  ");
		query.append("	 between  " + currentdatetime + "-7 and " + currentdatetime + " ");
		
		params.add(groupId);//0 groupId
		paramTypes.add(0);
		params.add(tfpin); //1 userId
		paramTypes.add(0);
						
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			if(result != null && result.size()>0)
			{
				String[] userIdData = (String[]) result.get(0);
				count =  Integer.parseInt(userIdData[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserId", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return count;
	}
	
	
	public HashMap<String, String> accessAddPaymentMethod(String groupId,String tfpin)
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String,String> accessAddPaymentRes =new HashMap<String,String>();
		ArrayList recvTxnDtls = new ArrayList();
		int updatePaymentRes=-1;
		
		try
		{
			recvTxnDtls = getTransfastRecvProcessTxnDtls(groupId, tfpin);
		}
		catch(Exception e)
		{
			Logger.log("accessAddPaymentMethod- getTransfastRecvProcessTxnDtls groupId : "+groupId+"-"+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
		}
		
		Logger.log("accessAddPaymentMethod-getTransfastRecvProcessTxnDtls size() :"+recvTxnDtls.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

		
		String  agentBranchId="",status="",statusName="",transactionDate="",
				receiveCurrencyIsoCode="",receiveAmount="",sendAmount="",payoutBranchId="",
				exchangeRate="",paymentModeId="",paymentModeName="",accountNumber="",bankName="",
				bankBranch="",senderFullName="",senderId="",senderIDNumber="",senderIDType="",
				senderAddress="",senderIDDateExpiry="",senderDateofBirth="",senderCityId="",
				senderCityName="",senderStateId="",senderStateName="",senderCountryIsoCode="",
				senderCountryName="",senderPhoneMobile="",receiverFullName="",receiverCountryIsoCode="",
				receiverCountryName="",receiverStateId="",receiverStateName="",receiverCityId="",
				receiverCityName="",receiverAddress="",receiverPhoneMobile="",receiverPhoneHome="",
				purposeOfRemittanceId="",purposeOfRemittanceDesc="",recvMode="";
		String receiverPaymentMode="",senderIsIndividual="",receiverIsIndividual="",payeeBankID="";
		
		if(recvTxnDtls != null &&  recvTxnDtls.size() > 0)
		{
			String [] temp		= (String [])recvTxnDtls.get(0);
			try
			{
				agentBranchId   = temp[1] == null ? "" : temp[1];
				status 			= temp[2] == null ? "" : temp[2];
				statusName 		= temp[3] == null ? "" : temp[3];
				transactionDate = temp[4] == null ? "" : temp[4];
				receiveCurrencyIsoCode  = temp[5] == null ? "" : temp[5];
				receiveAmount 	= temp[6] == null ? "" : temp[6];
				sendAmount  	= temp[7] == null ? "" : temp[7];
				payoutBranchId  = temp[8] == null ? "" : temp[8];
				exchangeRate  	= temp[9] == null ? "" : temp[9];
				paymentModeId  	= temp[10] == null ? "" : temp[10];
				paymentModeName = temp[11] == null ? "" : temp[11];
				accountNumber  	= temp[12] == null ? "" : temp[12];
				bankName   		= temp[13] == null ? "" : temp[13];
				bankBranch  	= temp[14] == null ? "" : temp[14];
				senderFullName 	= temp[15] == null ? "" : temp[15];
				senderId  		= temp[16] == null ? "" : temp[16];
				senderIDNumber  = temp[17] == null ? "" : temp[17];
				senderIDType 	= temp[18] == null ? "" : temp[18];
				senderAddress  	= temp[19] == null ? "" : temp[19];
				senderIDDateExpiry  = temp[20] == null ? "" : temp[20];
				senderDateofBirth  	= temp[21] == null ? "" : temp[21];
				senderCityId  		= temp[22] == null ? "" : temp[22];
				senderCityName 		= temp[23] == null ? "" : temp[23];
				senderStateId  		= temp[24] == null ? "" : temp[24];
				senderStateName  	= temp[25] == null ? "" : temp[25];
				senderCountryIsoCode 	= temp[26] == null ? "" : temp[26];
				senderCountryName  		= temp[27] == null ? "" : temp[27];
				senderPhoneMobile  		= temp[28] == null ? "" : temp[28];
				receiverFullName  		= temp[29] == null ? "" : temp[29];
				receiverCountryIsoCode 	= temp[30] == null ? "" : temp[30];
				receiverCountryName 	= temp[31] == null ? "" : temp[31];
				receiverStateId  		= temp[32] == null ? "" : temp[32];
				receiverStateName  		= temp[33] == null ? "" : temp[33];
				receiverCityId  		= temp[34] == null ? "" : temp[34];
				receiverCityName 		= temp[35] == null ? "" : temp[35];
				receiverAddress 		= temp[36] == null ? "" : temp[36];
				receiverPhoneMobile  	= temp[37] == null ? "" : temp[37];
				receiverPhoneHome 		= temp[38] == null ? "" : temp[38];
				purposeOfRemittanceId  	= temp[39] == null ? "" : temp[39];
				purposeOfRemittanceDesc = temp[40] == null ? "" : temp[40];
				senderIsIndividual 		= temp[41] == null ? "" : temp[41];
				receiverIsIndividual 	= temp[42] == null ? "" : temp[42];
				payeeBankID 			= temp[43] == null ? "" : temp[43];
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: error in reading getTransfastRecvProcessTxnDtls parseing: ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL);
			}
			
			if ("C".equalsIgnoreCase(paymentModeId))
			{
				receiverPaymentMode="A";
			}
			else if("2".equalsIgnoreCase(paymentModeId))
			{
				receiverPaymentMode="C";
			}
			else if ("G".equalsIgnoreCase(paymentModeId))
			{
				receiverPaymentMode="W";
				accountNumber=receiverPhoneMobile;
			}
			
			//check bank_maaping flag
			String bankMappingApplicable = EnvProperties.getPropertyValue("MA_AA_MAPPING_APPLICABLE_DC") == null ? "False" : EnvProperties.getPropertyValue("MA_AA_MAPPING_APPLICABLE_DC");
			String walletMappingApplicable = EnvProperties.getPropertyValue("MA_AA_MAPPING_APPLICABLE_MW") == null ? "False" : EnvProperties.getPropertyValue("MA_AA_MAPPING_APPLICABLE_MW");

			Logger.log("accessAddPaymentMethod- bankMappingApplicable:"+bankMappingApplicable+",walletMappingApplicable:"+walletMappingApplicable, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

			String aaBankCode="",aaBankName="";
			
			if (("C".equalsIgnoreCase(paymentModeId) && "True".equalsIgnoreCase(bankMappingApplicable)) || ("G".equalsIgnoreCase(paymentModeId) && "True".equalsIgnoreCase(walletMappingApplicable)) )
			{
				//check mapping 
				ArrayList bankNameCheck = new ArrayList();
				ArrayList bankNameRes	= new ArrayList();
				
				
				bankNameCheck.add(groupId);
				bankNameCheck.add(receiverCountryIsoCode);
				if ("G".equalsIgnoreCase(paymentModeId))
				{
					bankNameCheck.add(payoutBranchId);
				}
				else
				{
					bankNameCheck.add(bankName);
				}
				bankNameCheck.add(paymentModeId);
				
				try
				{
					bankNameRes  = getBankDtls(bankNameCheck); //txnQueryCntrl. //loginId
				}
				catch(Throwable t)
				{	
					Logger.log("accessAddPaymentMethod- ERROR: Could Not Get getBankDtls for : " + bankName, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
				}
				
				if(bankNameRes != null && bankNameRes.size() > 0)
				{
					Logger.log("accessAddPaymentMethod- bankNameRes-size :"+tfpin+"-"+bankNameRes.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
					
					String [] bankTemp		= (String [])bankNameRes.get(0);
					try
					{
						aaBankCode		= bankTemp[1] == null ? "" : bankTemp[1];
						aaBankName		= bankTemp[2] == null ? "" : bankTemp[2];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading bankNameRes Records: ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL);
					}
					Logger.log("aaccessAddPaymentMethod- aBankCode :"+tfpin+"-"+aaBankCode, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
				}
			}
			else if ("C".equalsIgnoreCase(paymentModeId))
			{
				aaBankCode=payeeBankID;
				aaBankName=bankName;
			}
				
			Logger.log("accessAddPaymentMethod- Final Access Bank / MW Details for  :"+tfpin+"-"+aaBankCode+","+aaBankName, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

			if (null!=aaBankCode && !"".equalsIgnoreCase(aaBankCode) && null!=aaBankName && !"".equalsIgnoreCase(aaBankName))
			{
				//addPaymentIntegration
				
				ArrayList fetchDataRes =new ArrayList();
				
				try
				{
					fetchDataRes  = getPreviousAddPaymentDetails(groupId,tfpin);
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: Could Not Get Records By getPreviousAddPaymentDetails  : ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("checkFetchTransaction()-getPreviousAddPaymentDetails-size :"+fetchDataRes.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
				
				if(fetchDataRes != null &&  fetchDataRes.size() > 0)
				{
					String [] tempf		= (String [])fetchDataRes.get(0);
					try
					{
						transactionDate	= tempf[0] == null ? "" : tempf[0];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL);
					}
					Logger.log("checkFetchTransaction() - lastAddPaymentDate Tfpin-"+tfpin+"transactionDate:"+transactionDate,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);

					if (null !=transactionDate && !"".equalsIgnoreCase(transactionDate))
					{
						String formattedDate = RGUtil.getStringFomattedDate("yyyy-MM-dd HH:mm:ss.sss" , transactionDate,"yyyy-MM-dd");

						if (null !=formattedDate && !"".equalsIgnoreCase(formattedDate))
						{
							try
							{
								accessAddPaymentRes = checkFetchTransaction(groupId, tfpin,formattedDate);
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: Could Not Get Records By checkFetchTransaction  : ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							
							ArrayList addPayment = new ArrayList();
							addPayment.add(groupId);		//0
							addPayment.add(tfpin);			//1
							addPayment.add(accessAddPaymentRes.get("successFlag"));	//2
							addPayment.add(accessAddPaymentRes.get("accTxnReference"));//4
							addPayment.add(accessAddPaymentRes.get("accTxnStatus"));	//3
							addPayment.add("-7");			//5 updatedBy
								
							updatePaymentRes=-1;
								
							try
							{
								updatePaymentRes = updateAddPaymentResponse(addPayment);
							}
							catch(Exception e)
							{
								Logger.log("checkFetchTransaction- updateAddPaymentResponse failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
							}
							
							Logger.log("checkFetchTransaction- updateAddPaymentResponse Result : "+updatePaymentRes+",accTxnStatus-"+accessAddPaymentRes.get("accTxnStatus")+",accTxnReference-"+accessAddPaymentRes.get("accTxnReference"),  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
						}
					}
				}
				else
				{
					ArrayList addPaymentReq =new ArrayList();
					AccessApiIntegration tFIntegrations=  new AccessApiIntegration(); 
					
					addPaymentReq.add(groupId);//0
					addPaymentReq.add("-7");//1
					addPaymentReq.add(tfpin);
					addPaymentReq.add(senderId);//senderID-1662102008
					addPaymentReq.add(senderFullName);
					addPaymentReq.add(senderPhoneMobile);
					addPaymentReq.add("");//senderEmail-test@gmail.com
					addPaymentReq.add(senderAddress);
					addPaymentReq.add(senderStateName);
					addPaymentReq.add(senderCountryIsoCode);
					addPaymentReq.add(senderIDNumber);
					addPaymentReq.add("");//Sender Id Type Need mapping -INTL PASSPORT (OPTIONAL)//11
					addPaymentReq.add("");//senderIdIssueDate - 2020-04-25T17:18:49.385Z
					addPaymentReq.add(senderIDDateExpiry);//senderIdExpireDate - 2025-04-25T17:18:49.385Z
					addPaymentReq.add(accountNumber);// uld - account number
					addPaymentReq.add(receiverFullName);
					addPaymentReq.add(receiverPhoneMobile);
					addPaymentReq.add("");//receiverEmail-test@gmail.com
					addPaymentReq.add(receiverAddress);
					addPaymentReq.add(receiverStateName);
					addPaymentReq.add(receiverCountryIsoCode);
					addPaymentReq.add("");//receiverIdNumber-AO763800378//21
					addPaymentReq.add("");//receivreIdType-INTL PASSPORT
					addPaymentReq.add("");//receiverIdIssueDate-2020-04-25T17:18:49.385Z
					addPaymentReq.add("");//receiverIdExpireDate-2025-04-25T17:18:49.385Z
					addPaymentReq.add("");//bankcode Need mapping
					addPaymentReq.add(purposeOfRemittanceDesc  );//need Mapping
					addPaymentReq.add(tfpin); // system ref Number
					addPaymentReq.add("");//need mapping countrySpecific routingnumber or SwiftCode
					if (bankName.contains("access") || bankName.contains("Access") || bankName.contains("ACCESS"))
					{
						addPaymentReq.add("bank"); //29
					}
					else
					{
						addPaymentReq.add("otherbank");//29
					}
					addPaymentReq.add("sender");//fee typeREQUIRED - sender or receiver 30
					
					if ("True".equalsIgnoreCase(senderIsIndividual))
					{
						addPaymentReq.add("A");// senderType - Hardcoded
					}
					else
					{
						addPaymentReq.add("C");// senderType - Hardcoded
					}
					
					if ("True".equalsIgnoreCase(receiverIsIndividual))
					{
						addPaymentReq.add("A");// senderType - Hardcoded
					}
					else
					{
						addPaymentReq.add("C");// senderType - Hardcoded 32
					}
					
					addPaymentReq.add(senderCountryIsoCode);
					addPaymentReq.add(sendAmount);
					addPaymentReq.add(""); // senderAccountCurrency 
					addPaymentReq.add(""); //senderAccountNumber 
					addPaymentReq.add(""); //senderAccountName 
					addPaymentReq.add("USD"); //sendCurrency 
					addPaymentReq.add(receiverCountryIsoCode);
					addPaymentReq.add(receiveAmount);
					addPaymentReq.add(receiveCurrencyIsoCode);
					addPaymentReq.add(accountNumber);
					addPaymentReq.add(receiverFullName);
					addPaymentReq.add(receiveCurrencyIsoCode); 
					addPaymentReq.add("");//senderBankCode 
					addPaymentReq.add("");//senderBankCodeType
					addPaymentReq.add("");//senderBankName 
					addPaymentReq.add("");//senderBankAddress 
					addPaymentReq.add("");//senderBankState  
					addPaymentReq.add(aaBankCode);//receiverBankCode-mapping
					addPaymentReq.add(bankBranch);// receiverBankCodeType- routingnumber/Swiftcode 51
					addPaymentReq.add(aaBankName);
					addPaymentReq.add("");//receiverBankAddress 
					addPaymentReq.add("");//receiverBankState
					addPaymentReq.add("");//receiverIntermediaryBankCode
					addPaymentReq.add("");//receiverIntermediaryBankCodeType
					addPaymentReq.add("");//receiverIntermediaryBankName
					addPaymentReq.add("");//receiverIntermediaryBankAddress
					addPaymentReq.add("");//receiverIntermediaryBankState
					addPaymentReq.add("");//senderPaymentMode A- Account,C- Cash pickup,W- Wallet
					addPaymentReq.add(receiverPaymentMode);//receiverPaymentMode A- Account,C- Cash pickup,W- Wallet
	
					try
					{
						respResult = tFIntegrations.AccessPaymentFee(addPaymentReq);
					}
					catch(Exception e)
					{
						Logger.log("accessAddPaymentMethod- Integration AccessPaymentFee for tfpin failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
					}
					
					String accGateway = "",accFee="",accSuccessFlag="",errorDesc="",gatewayError="";
					
					if(respResult != null && respResult.size() > 0)
					{
						accGateway=respResult.get("gateway")==null ? "" : respResult.get("gateway");
						accFee=respResult.get("fee")==null ? "" : respResult.get("fee");
						accSuccessFlag =respResult.get("successFlag")==null ? "" : respResult.get("successFlag").trim();
						
						if ("false".equalsIgnoreCase(accSuccessFlag))
						{
							gatewayError=respResult.get("message")==null ? "" : respResult.get("message").trim();
						}
						
						Logger.log("accessAddPaymentMethod- Integration AccessPaymentFee response successFlag : "+accSuccessFlag+",accFee-"+accFee+",accGateway-"+accGateway,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
						
						Logger.log("accessAddPaymentMethod- Integration AccessPaymentFee response gatewayError : "+gatewayError,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
					}
					else
					{
						Logger.log("accessAddPaymentMethod- Integration AccessPaymentFee response blank/timeout : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
					}
					
					if(null != accGateway && !"".equals(accGateway))
					{
						respResult =new HashMap<String,String>();
						try
						{
							addPaymentReq.add(accGateway);//receiverPaymentMode A- Account,C- Cash pickup,W- Wallet
							respResult = tFIntegrations.AccessAddPayment(addPaymentReq);
						}
						catch(Exception e)
						{
							Logger.log("accessAddPaymentMethod- Integration AccessAddPayment for tfpin failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
						}
						
						String accTxnReference="",accTxnStatus="",successFlag="";
						
						if(respResult != null && respResult.size() > 0)
						{
							accTxnReference=respResult.get("txnReference")==null ? "" : respResult.get("txnReference");
							accTxnStatus=respResult.get("txnStatus")==null ? "" : respResult.get("txnStatus");
							successFlag =respResult.get("successFlag")==null ? "" : respResult.get("successFlag").trim();
							
							if ("false".equalsIgnoreCase(successFlag))
							{
								errorDesc=respResult.get("message")==null ? "" : respResult.get("message").trim();
							}
							
							Logger.log("accessAddPaymentMethod- Integration AccessAddPayment response successFlag : "+successFlag+",accTxnStatus-"+accTxnStatus+",accTxnReference-"+accTxnReference,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
						}
						else
						{
							//need to call fetchTransaction Integration
							Logger.log("accessAddPaymentMethod- Integration AccessAddPayment response Blank : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
							
							DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");  
							LocalDateTime now = LocalDateTime.now();
							transactionDate =dtf.format(now);
							
							ArrayList fetchData = new ArrayList();
							String fetchIntRes="";
							fetchData.add(groupId);
							fetchData.add("-7");
							fetchData.add(transactionDate); //need to discuss 
							fetchData.add("0");
							
							//rgUtil.convertDateFormat("CONVERT(VARCHAR(20),GETDATE(), 105)
							
							try
							{
								fetchIntRes = tFIntegrations.AccessFetchTransactionsIntegration(fetchData);
							}
							catch(Exception e)
							{
								Logger.log("AccessFetchTransactionsIntegration Failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
							}
							
							Logger.log("accessAddPaymentMethod- AccessFetchTransactionsIntegration Tfpin-"+tfpin+"Response:"+fetchIntRes,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
		
							if(null != fetchIntRes && !"".equalsIgnoreCase(fetchIntRes))
							{
								boolean restoredTxn=false;
								try 
								{
									JSONArray ary = new JSONArray(fetchIntRes);
															
									for (int i = 0; i < ary.length(); i++) 
									{
										JSONObject jsonobject = ary.getJSONObject(i);
										
										ArrayList<String> reqData = new ArrayList<String>();
										
										String externalRefNum="";
										
										reqData.add(jsonobject.toString());
									
										com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
										Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
													
										Logger.log("accessAddPaymentMethod- AccessFetchTransactionsIntegration parsed map : " + resultHM, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
									
										if (resultHM !=null && resultHM.size()>0)
										{
											externalRefNum = resultHM.get("externalReference")== null ? "" : resultHM.get("externalReference").trim();
										}
										
										if (externalRefNum.equalsIgnoreCase(tfpin))
										{
											
											restoredTxn=true; // transaction restored from fetch transaction response
											accTxnReference	= resultHM.get("reference")==null ? "" : resultHM.get("reference");
											accTxnStatus	= resultHM.get("status")==null ? "" : resultHM.get("status").trim();
											
											if (null != accTxnReference && !"".equalsIgnoreCase(accTxnReference) && ("approved".equalsIgnoreCase(accTxnStatus) || "success".equalsIgnoreCase(accTxnStatus) || "draft".equalsIgnoreCase(accTxnStatus) ))
											{
												successFlag		= "true";
												break;
											}
											else
											{
												successFlag		= "false";
											}
											
											Logger.log("accessAddPaymentMethod- Integration AccessAddPayment response successFlag : "+successFlag+",accTxnStatus-"+accTxnStatus+",accTxnReference-"+accTxnReference,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
										
										}
										//txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
									}
								} 
								catch (JSONException t) 
								{
									Logger.log("Error while calling parse ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, groupId);
								}
								
								//if fetch transaction response received but transaction not found, call add payment again;
								
								if (restoredTxn==false)
								{
									respResult =new HashMap<String,String>();
									try
									{
										respResult = tFIntegrations.AccessAddPayment(addPaymentReq);
									}
									catch(Exception e)
									{
										Logger.log("accessAddPaymentMethod - Integration AccessAddPayment for tfpin failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
									}
									
									if(respResult != null && respResult.size() > 0)
									{
										accTxnReference=respResult.get("txnReference")==null ? "" : respResult.get("txnReference");
										accTxnStatus=respResult.get("txnStatus")==null ? "" : respResult.get("txnStatus");
										successFlag =respResult.get("successFlag")==null ? "" : respResult.get("successFlag").trim();
										
										if ("false".equalsIgnoreCase(successFlag))
										{
											errorDesc=respResult.get("message")==null ? "" : respResult.get("message").trim();
										}
										
										Logger.log("accessAddPaymentMethod- Integration AccessAddPayment response successFlag : "+successFlag+",accTxnStatus-"+accTxnStatus+",accTxnReference-"+accTxnReference,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
									}
								}
								
							}
						}
							
						ArrayList addPayment = new ArrayList();
						addPayment.add(groupId);		//0
						addPayment.add(tfpin);			//1
						addPayment.add(successFlag);	//2
						addPayment.add(accTxnReference);//4
						addPayment.add(accTxnStatus);	//3
						addPayment.add("-7");			//5 updatedBy
							
						updatePaymentRes=-1;
							
						try
						{
							updatePaymentRes = updateAddPaymentResponse(addPayment);
						}
						catch(Exception e)
						{
							Logger.log("accessAddPaymentMethod- updateAddPaymentResponse failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
						}
						
						Logger.log("accessAddPaymentMethod- updateAddPaymentResponse Result : "+updatePaymentRes+",accTxnStatus-"+accTxnStatus+",accTxnReference-"+accTxnReference,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
					
						accessAddPaymentRes.put("successFlag", successFlag);
						accessAddPaymentRes.put("accTxnReference", accTxnReference);
						accessAddPaymentRes.put("accTxnStatus", accTxnStatus);
						accessAddPaymentRes.put("accError", errorDesc);
						accessAddPaymentRes.put("errorOf", "payment");
					}
					else
					{
						accessAddPaymentRes.put("successFlag", "false");
						accessAddPaymentRes.put("accTxnReference", "");
						accessAddPaymentRes.put("accTxnStatus", "");
						accessAddPaymentRes.put("accError", gatewayError);
						accessAddPaymentRes.put("errorOf", "fee");
					}
				}
			}
			else
			{
				Logger.log("accessAddPaymentMethod- Access Africa Bank/Wallet Code & Bank Name not found :", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
			}
		}
		return accessAddPaymentRes;
	}
	
	public HashMap <String,String> checkFetchTransaction(String groupId,String tfpin,String formattedDate)
	{
		HashMap<String, String> checkFetchTxnResponse = new HashMap<>();
		AccessApiIntegration tFIntegrations=  new AccessApiIntegration(); 
		String transactionDate="";
		ArrayList fetchDataRes = new ArrayList();
		
		
		ArrayList fetchData = new ArrayList();
		String fetchIntRes="";
		String successFlag="";
		fetchData.add(groupId);
		fetchData.add("-7");
		fetchData.add(formattedDate); //need to discuss 
		fetchData.add("0");
		//rgUtil.convertDateFormat("CONVERT(VARCHAR(20),GETDATE(), 105)
		
		try
		{
			fetchIntRes = tFIntegrations.AccessFetchTransactionsIntegration(fetchData);
		}
		catch(Exception e)
		{
			Logger.log("checkFetchTransaction()-AccessFetchTransactionsIntegration Failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
		}
		
		Logger.log("checkFetchTransaction() - AccessFetchTransactionsIntegration Tfpin-"+tfpin+"Response:"+fetchIntRes,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
	
		if(null != fetchIntRes && !"".equalsIgnoreCase(fetchIntRes))
		{
			boolean restoredTxn=false;
			try 
			{
				JSONArray ary = new JSONArray(fetchIntRes);
										
				for (int i = 0; i < ary.length(); i++) 
				{
					JSONObject jsonobject = ary.getJSONObject(i);
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					String externalRefNum="";
					
					reqData.add(jsonobject.toString());
				
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
								
					Logger.log("checkFetchTransaction()- AccessFetchTransactionsIntegration parsed map : " + resultHM, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
				
					if (resultHM !=null && resultHM.size()>0)
					{
						externalRefNum = resultHM.get("externalReference")== null ? "" : resultHM.get("externalReference").trim();
					}
					
					if (externalRefNum.equalsIgnoreCase(tfpin))
					{
						 // transaction restored from fetch transaction response
						String accTxnReference	= resultHM.get("reference")	==null ? "" : resultHM.get("reference");
						String accTxnStatus		= resultHM.get("status")	==null ? "" : resultHM.get("status").trim();
						
						if (null != accTxnReference && !"".equalsIgnoreCase(accTxnReference) && ("approved".equalsIgnoreCase(accTxnStatus) || "success".equalsIgnoreCase(accTxnStatus) || "draft".equalsIgnoreCase(accTxnStatus) ))
						{
							checkFetchTxnResponse.put("successFlag", "true");
							checkFetchTxnResponse.put("accTxnReference",accTxnReference);
							checkFetchTxnResponse.put("accTxnStatus",accTxnStatus);
							checkFetchTxnResponse.put("accError", "");
							checkFetchTxnResponse.put("errorOf", "fetchTxn");
							restoredTxn=true;
							break;
						}
						else
						{
							checkFetchTxnResponse.put("successFlag", "false");
							checkFetchTxnResponse.put("accTxnReference","");
							checkFetchTxnResponse.put("accTxnStatus","");
							checkFetchTxnResponse.put("accError", "");
							checkFetchTxnResponse.put("errorOf", "fetchTxn");
						}
					}
				}
				if (restoredTxn==false)
				{
					checkFetchTxnResponse.put("successFlag", "false");
					checkFetchTxnResponse.put("accTxnReference","");
					checkFetchTxnResponse.put("accTxnStatus","");
					checkFetchTxnResponse.put("accError", "");
					checkFetchTxnResponse.put("errorOf", "fetchTxn");
				}
			} 
			catch (JSONException t) 
			{
				Logger.log("Error while calling parse ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, groupId);
			}
			
		}
		else
		{
			checkFetchTxnResponse.put("successFlag", "false");
			checkFetchTxnResponse.put("accTxnReference","");
			checkFetchTxnResponse.put("accTxnStatus","");
			checkFetchTxnResponse.put("accError", "");
			checkFetchTxnResponse.put("errorOf", "fetchTxn");
		}
		
		Logger.log("checkFetchTransaction()- Final "+checkFetchTxnResponse.toString(),  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
		return checkFetchTxnResponse;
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
			Logger.log("ERROR  in calling getInvoiceStatus for ref no : " +tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
		}
				
		String statusName="",statusId="",outStatus="";
				
		if(null != resMap && resMap.size() > 0)
		{	
			statusName 	= 	resMap.get("StatusName") == null ? "" : resMap.get("StatusName");
			statusId 	=  	resMap.get("Status") == null ? "" : resMap.get("Status");
			outStatus 	=  	resMap.get("OutStatus") == null ? "" : resMap.get("OutStatus");
		}
			
		Logger.log("tfPin :"+tfpin+  " outStatus :"+outStatus , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
		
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
				Logger.log("ERROR  in calling updateTransfastRecvStatus for tfpin : " + tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("updateTransfastRecvStatus: "+tfpin+",updResult:"+updResult+",statusName-"+statusName+",outStatus-"+outStatus , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId.toUpperCase());
		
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
					Logger.log("ERROR  in calling  updateIsPayInvoiced:"+tfpin , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("updateIsPayInvoiced" +tfpin+",updateResult:"+updResult, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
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
			Logger.log("PROCESS_RECEIVE_TXN_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("PROCESS_RECEIVE_TXN_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			com.api.remitGuru.component.util.AccessApiIntegration apInt = new  com.api.remitGuru.component.util.AccessApiIntegration();
			com.api.remitGuru.component.util.TransFastIntegrations transInt = new  com.api.remitGuru.component.util.TransFastIntegrations();
			com.api.remitGuru.web.controller.TransFastIntegrationsController transfastCnt = new com.api.remitGuru.web.controller.TransFastIntegrationsController ();
			//HashMap<String, String> resMap = new HashMap<String, String>();
			
			String bankCode="";
			
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransfastRecvProcessTxnList(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
			
			if(txnData != null &&  txnData.size() > 0)
			{
				for(int x = 0; x < txnData.size(); x++)
				{	
					String isBankNameCheck="";
					String isNameApplicable="",responseName="",customerCategory="";
					String tfpin="",recvCountryCode="",recvCurrencyCode="",recvName="",recvMode="",recvBankName="",recvAccountNumber="",transferMode="";
					String sendCountryCode="";
					String accTxnReference="",accTxnStatus="",recvMobileNumber="",payerBranchId="";
					String releaseType="I",isAcknowleadge="",credentialMode="",isaddPayment = "",isAComplaintRaised = "";
					int addpaymentResponse=-1;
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
						isAcknowleadge		= temp[42] == null ? "" : temp[42];	
						credentialMode		= temp[43] == null ? "" : temp[43];	
						isaddPayment		= temp[44] == null ? "" : temp[44];	
						isAComplaintRaised		= temp[45] == null ? "" : temp[45];	
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+tfpin+",isaddPayment :"+isaddPayment+", isAComplaintRaised :"+isAComplaintRaised, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

					Logger.log("Record:("+x+")txnRefNo :"+tfpin+","+recvCountryCode+","+recvCurrencyCode+","+recvName+","+transferMode+","+recvBankName+","+recvAccountNumber, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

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
					
					Logger.log("Record:("+x+")txnRefNo :"+tfpin+", mode-"+recvMode+",isAcknowleadge-"+isAcknowleadge, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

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
							Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
						}
						Logger.log("Acknowledge : "+tfpin+""+rateResponse, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
					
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
								Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							Logger.log("IsAcknowledged : "+IsAcknowledged, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
							
							if (IsAcknowledged>0)
							{
								isAcknowleadge="Y";
							}
						}
						else
						{
							Logger.log("IsAcknowledged fail in TransfastRecvTxnProcDaemon  : "+tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
							//break;
						}
					}
					
					//bankTransfer
					if ("DC".equalsIgnoreCase(recvMode) && "Y".equalsIgnoreCase(isAcknowleadge))
					{
						/*
						ArrayList bankNameCheck = new ArrayList();
						ArrayList bankNameRes	= new ArrayList();
						
						bankNameCheck.add(groupId);
						bankNameCheck.add(recvCountryCode);
						bankNameCheck.add(recvBankName);
						bankNameCheck.add(transferMode);
						
						try
						{
							bankNameRes  = getBankDtls(bankNameCheck); //txnQueryCntrl. //loginId
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR: Could Not Get getBankDtls for : " + recvBankName, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
						}
						
						if(bankNameRes != null && bankNameRes.size() > 0)
						{
							Logger.log("bankNameRes-size :"+tfpin+"-"+bankNameRes.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
							
							String [] bankTemp		= (String [])bankNameRes.get(0);
							try
							{
								isBankNameCheck	= bankTemp[3] == null ? "" : bankTemp[3];
								bankCode		= bankTemp[1] == null ? "" : bankTemp[1];
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: error in reading bankNameRes Records: ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL);
							}
							Logger.log("isBankNameCheck :"+tfpin+"-"+isBankNameCheck, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
						}
						*/
						if("TRUE".equalsIgnoreCase(isBankNameCheck))
						{
							ArrayList nameCheckReq = new ArrayList ();
							String nameCheckRes="";

							nameCheckReq.add(groupId);
							nameCheckReq.add("-7");
							nameCheckReq.add(sendCountryCode);
							
							if(recvBankName.contains("ACCESS BANK"))
							{
								nameCheckReq.add("bank");//paymentMode
							}
							else
							{	
								nameCheckReq.add("otherbank");//paymentMode
							}
							nameCheckReq.add("A");//paymentType
							nameCheckReq.add(bankCode);
							nameCheckReq.add(recvAccountNumber);
							
							try
							{
								nameCheckRes = apInt.AccessNameEnquiryIntegration(nameCheckReq);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling  AccessNameEnquiryIntegration API "+nameCheckRes , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("AccessNameEnquiryIntegration Response: "+tfpin+"-"+nameCheckRes , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
	
							if(null != nameCheckRes && !"".equals(nameCheckRes))
							{	
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
								
								ArrayList<String> reqData = new ArrayList<String>();
								
								reqData.add(nameCheckRes);
							
								Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);
								
								isNameApplicable	=  resultHM.get("success") == null ? "" : resultHM.get("success");
								
								String data = resultHM.get("data") == null ? "" : resultHM.get("data");
								
								Logger.log("AccessNameEnquiryIntegration Response (data)  "+tfpin+"-"+data , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

								if(null != data && !"".equals(data))
								{
									reqData = new ArrayList<String>();
									
									reqData.add(data);
								
									Map<String,String> resultParseHM = trjsonp.readJSONRequestData(reqData);
									
									responseName		= 	resultParseHM.get("name") == null ? "" : resultParseHM.get("name"); 
									customerCategory 	=	resultParseHM.get("customerCategory") == null ? "" : resultParseHM.get("customerCategory"); 
								}
								
								Logger.log("Name Match Response Name "+tfpin+"-"+responseName , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

								if (null != responseName && !"".equals(responseName))
								{
									double matchPercentage  = 0.0;
									double nameMatchPercent = 0.0;
									
									GroupController grpCntrl 	= new GroupController();
									try 
									{
										matchPercentage = grpCntrl.getNameMatchPercentage(groupId);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in getNameMatchPercentage()  ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("Define Match Percentage for "+groupId+"-"+matchPercentage , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

									double matchPercent = 0.0;
			
									if(matchPercentage <= 100)
									{
										matchPercent = NameMatch.getMaxPercentMatch(responseName,recvName);
									
										Logger.log("Name Match Percentage for "+tfpin+",responseName:"+responseName+",recvName:"+recvName+",matchPercent:"+matchPercent , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

										if(matchPercent >= matchPercentage)
									 	{
											/*
											ArrayList waitFlagReq = new ArrayList();
											
											//updateWaitFlag
											waitFlagReq.add(groupId);		//0
											waitFlagReq.add(tfpin);			//1
											waitFlagReq.add("Y");			//2
											waitFlagReq.add("-7");			//3 updatedBy
											
											int updateWaitFlag =-1;
											
											try
											{
												updateWaitFlag = updateIsWaitToProcessFlag(waitFlagReq);
											}
											catch(Exception e)
											{
												Logger.log("updateIsWaitToProcessFlag failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
											}
											
											Logger.log("updateIsWaitToProcessFlag 'Y' for tfpin- "+tfpin+",updated:"+updateWaitFlag, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
											
											//check wait rule , releaseType
											ArrayList waitRuleRequest = new ArrayList();
											ArrayList waitRuleResponse = new ArrayList();
											String releaseType="";
											
											waitRuleRequest.add(groupId);
											waitRuleRequest.add("receive");
											waitRuleRequest.add(recvCountryCode);
											
											try
											{
												waitRuleResponse = getCountrySpecificWaitRuleDtls(waitRuleRequest);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling  getCountrySpecificWaitRuleDtls API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
											}
											
											Logger.log("getCountrySpecificWaitRuleDtls Reponse : "+waitRuleResponse.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

											if (waitRuleResponse != null && waitRuleResponse.size() > 0)
											{
												String [] waitRuleTemp		= (String [])waitRuleResponse.get(0);
												
												releaseType = waitRuleTemp[0] == null ? "" : waitRuleTemp[0];
												
												Logger.log("CountrySpecificWaitRuleDtls : type- receive : "+tfpin+",releaseType:"+releaseType, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
											}
											*/
											// Call addPayment and marked as put 
											if (releaseType .equalsIgnoreCase("I"))
											{
												ArrayList processAfterWaitReq = new ArrayList();
												HashMap<String, String> processAfterWaitRes = new HashMap<>();
												
												processAfterWaitReq.add(groupId);
												processAfterWaitReq.add(tfpin);
												processAfterWaitReq.add(recvCountryCode);
												processAfterWaitReq.add(recvCurrencyCode);
												processAfterWaitReq.add(recvMode);
												processAfterWaitReq.add(releaseType);
												processAfterWaitReq.add(transferMode);
												
												try
												{
													processAfterWaitRes = processTransactionAfterWaitRule(processAfterWaitReq);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling  processTransactionAfterWaitRule API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("processTransactionAfterWaitRule Result :  "+processAfterWaitRes.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

											
												if (processAfterWaitRes != null && processAfterWaitRes.size()>0)
												{
													Logger.log("processTransactionAfterWaitRule Result :  "+processAfterWaitRes.size()+",map:"+processAfterWaitRes.toString(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

													String addPaymentResponse = processAfterWaitRes.get("addPaymentTxnStatus") == null ? "" : processAfterWaitRes.get("addPaymentTxnStatus");
													String putStatus = processAfterWaitRes.get("statusUpdate") == null ? "" : processAfterWaitRes.get("statusUpdate");
												
													Logger.log("addPaymentResponse: "+addPaymentResponse+",putStatus:"+putStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
												}
											}
									 	}
										else
										{
											//if name not matched
																						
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
												Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
											}
											
											Logger.log("Rejected customercareComplaintsIntegration Response: "+tfpin+":"+rateResponse, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
											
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
													Logger.log("ERROR  in calling updateIsComplaintRaised " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("REJECT-updateIsComplaintRaised" +tfpin+":"+ updatePayInvoice, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
												
												
												int updateStatus = -1;
												
												try
												{
													updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
												}
												catch(Throwable t)
												{
													Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
											}
										}
									}
									else
									{
										Logger.log("max percent greater than 100 :" +matchPercentage, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

									}
								}
							}
							else
							{
								Logger.log("AccessNameEnquiryIntegration API Response:blank ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
							}
						}
						else 
						{
							/*
							ArrayList waitFlagReq = new ArrayList();
							
							//updateWaitFlag
							waitFlagReq.add(groupId);		//0
							waitFlagReq.add(tfpin);			//1
							waitFlagReq.add("Y");			//2
							waitFlagReq.add("-7");			//3 updatedBy
							
							int updateWaitFlag =-1;
							
							try
							{
								updateWaitFlag = updateIsWaitToProcessFlag(waitFlagReq);
							}
							catch(Exception e)
							{
								Logger.log("updateIsWaitToProcessFlag failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
							}
							
							Logger.log("updateIsWaitToProcessFlag 'Y' for tfpin- "+tfpin+",updated:"+updateWaitFlag, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
							
							//check wait rule , releaseType
							ArrayList waitRuleRequest = new ArrayList();
							ArrayList waitRuleResponse = new ArrayList();
							String releaseType="";
							
							waitRuleRequest.add(groupId);
							waitRuleRequest.add("receive");
							waitRuleRequest.add(recvCountryCode);
							
							try
							{
								waitRuleResponse = getCountrySpecificWaitRuleDtls(waitRuleRequest);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling  getCountrySpecificWaitRuleDtls API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("getCountrySpecificWaitRuleDtls Reponse : "+waitRuleResponse.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

							if (waitRuleResponse != null && waitRuleResponse.size() > 0)
							{
								String [] waitRuleTemp		= (String [])waitRuleResponse.get(0);
								
								releaseType = waitRuleTemp[0] == null ? "" : waitRuleTemp[0];
								
								Logger.log("CountrySpecificWaitRuleDtls : type- receive : "+tfpin+",releaseType:"+releaseType, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
							}
							*/
							// Call addPayment and marked as put 
							if (releaseType .equalsIgnoreCase("I"))
							{
								ArrayList processAfterWaitReq = new ArrayList();
								HashMap<String, String> processAfterWaitRes = new HashMap<>();
								
								processAfterWaitReq.add(groupId);
								processAfterWaitReq.add(tfpin);
								processAfterWaitReq.add(recvCountryCode);
								processAfterWaitReq.add(recvCurrencyCode);
								processAfterWaitReq.add(recvMode);
								processAfterWaitReq.add(releaseType);
								processAfterWaitReq.add(transferMode);
								processAfterWaitReq.add(credentialMode);
								
								try
								{
									processAfterWaitRes = processTransactionAfterWaitRule(processAfterWaitReq);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling  processTransactionAfterWaitRule API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("processTransactionAfterWaitRule Result :  "+processAfterWaitRes.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

							
								if (processAfterWaitRes != null && processAfterWaitRes.size()>0)
								{
									Logger.log("processTransactionAfterWaitRule Result :  "+processAfterWaitRes.size()+",map:"+processAfterWaitRes.toString(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

									String addPaymentResponse = processAfterWaitRes.get("addPaymentTxnStatus") == null ? "" : processAfterWaitRes.get("addPaymentTxnStatus");
									String putStatus = processAfterWaitRes.get("statusUpdate") == null ? "" : processAfterWaitRes.get("statusUpdate");
								
									Logger.log("addPaymentResponse: "+addPaymentResponse+",putStatus:"+putStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
								}
							}
						}
					}
					else if ("MW".equalsIgnoreCase(recvMode) && "Y".equalsIgnoreCase(isAcknowleadge))
					{
						/*
						ArrayList bankNameCheck = new ArrayList();
						ArrayList bankNameRes	= new ArrayList();
						
						bankNameCheck.add(groupId);
						bankNameCheck.add(recvCountryCode);
						bankNameCheck.add(payerBranchId);
						bankNameCheck.add(transferMode);
						
						try
						{
							bankNameRes  = getBankDtls(bankNameCheck); //txnQueryCntrl. //loginId
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR: Could Not Get getBankDtls for : " + recvBankName, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
						}
						
						if(bankNameRes != null && bankNameRes.size() > 0)
						{
							Logger.log("get AA WalletNameList-size :"+tfpin+"-"+bankNameRes.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
							
							String [] bankTemp		= (String [])bankNameRes.get(0);
							try
							{
								isBankNameCheck	= bankTemp[3] == null ? "" : bankTemp[3];
								bankCode		= bankTemp[1] == null ? "" : bankTemp[1];
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: error in reading bankNameRes Records: ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL);
							}
							Logger.log("isBankNameCheck :"+tfpin+"-"+isBankNameCheck, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
						}
						*/
						if("TRUE".equalsIgnoreCase(isBankNameCheck) && false)
						{
							ArrayList nameCheckReq = new ArrayList ();
							String nameCheckRes="";

							nameCheckReq.add(groupId);
							nameCheckReq.add("-7");
							nameCheckReq.add(sendCountryCode);
							nameCheckReq.add("otherbank");//paymentMode
							nameCheckReq.add("W");//paymentType
							nameCheckReq.add(bankCode);
							nameCheckReq.add(recvMobileNumber);
							
							try
							{
								nameCheckRes = apInt.AccessNameEnquiryIntegration(nameCheckReq);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling  AccessNameEnquiryIntegration API "+nameCheckRes , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("AccessNameEnquiryIntegration Response: "+tfpin+"-"+nameCheckRes , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
	
							if(null != nameCheckRes && !"".equals(nameCheckRes))
							{	
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
								
								ArrayList<String> reqData = new ArrayList<String>();
								
								reqData.add(nameCheckRes);
							
								Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);
								
								isNameApplicable	=  resultHM.get("success") == null ? "" : resultHM.get("success");
								
								String data = resultHM.get("data") == null ? "" : resultHM.get("data");
								
								Logger.log("AccessNameEnquiryIntegration Response (data)  "+tfpin+"-"+data , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

								if(null != data && !"".equals(data))
								{
									reqData = new ArrayList<String>();
									
									reqData.add(data);
								
									Map<String,String> resultParseHM = trjsonp.readJSONRequestData(reqData);
									
									responseName		= 	resultParseHM.get("name") == null ? "" : resultParseHM.get("name"); 
									customerCategory 	=	resultParseHM.get("customerCategory") == null ? "" : resultParseHM.get("customerCategory"); 
								}
								
								Logger.log("Name Match Response Name "+tfpin+"-"+responseName , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

								if (null != responseName && !"".equals(responseName))
								{
									double matchPercentage  = 0.0;
									double nameMatchPercent = 0.0;
									
									GroupController grpCntrl 	= new GroupController();
									try 
									{
										matchPercentage = grpCntrl.getNameMatchPercentage(groupId);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in getNameMatchPercentage()  ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("Define Match Percentage for "+groupId+"-"+matchPercentage , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

									double matchPercent = 0.0;
			
									if(matchPercentage <= 100)
									{
										matchPercent = NameMatch.getMaxPercentMatch(responseName,recvName);
									
										Logger.log("Name Match Percentage for "+tfpin+",responseName:"+responseName+",recvName:"+recvName+",matchPercent:"+matchPercent , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

										if(matchPercent >= matchPercentage)
									 	{
											/*
											ArrayList waitFlagReq = new ArrayList();
											
											//updateWaitFlag
											waitFlagReq.add(groupId);		//0
											waitFlagReq.add(tfpin);			//1
											waitFlagReq.add("Y");			//2
											waitFlagReq.add("-7");			//3 updatedBy
											
											int updateWaitFlag =-1;
											
											try
											{
												updateWaitFlag = updateIsWaitToProcessFlag(waitFlagReq);
											}
											catch(Exception e)
											{
												Logger.log("updateIsWaitToProcessFlag failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
											}
											
											Logger.log("updateIsWaitToProcessFlag 'Y' for tfpin- "+tfpin+",updated:"+updateWaitFlag, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
											
											//check wait rule , releaseType
											ArrayList waitRuleRequest = new ArrayList();
											ArrayList waitRuleResponse = new ArrayList();
											
											waitRuleRequest.add(groupId);
											waitRuleRequest.add("receive");
											waitRuleRequest.add(recvCountryCode);
											
											try
											{
												waitRuleResponse = getCountrySpecificWaitRuleDtls(waitRuleRequest);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling  getCountrySpecificWaitRuleDtls API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
											}
											
											Logger.log("getCountrySpecificWaitRuleDtls Reponse : "+waitRuleResponse.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

											if (waitRuleResponse != null && waitRuleResponse.size() > 0)
											{
												String [] waitRuleTemp		= (String [])waitRuleResponse.get(0);
												
												releaseType = waitRuleTemp[0] == null ? "" : waitRuleTemp[0];
												
												Logger.log("CountrySpecificWaitRuleDtls : type- receive : "+tfpin+",releaseType:"+releaseType, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
											}
											*/
											
											// Call addPayment and marked as put 
											if (releaseType .equalsIgnoreCase("I"))
											{
												ArrayList processAfterWaitReq = new ArrayList();
												HashMap<String, String> processAfterWaitRes = new HashMap<>();
												
												processAfterWaitReq.add(groupId);
												processAfterWaitReq.add(tfpin);
												processAfterWaitReq.add(recvCountryCode);
												processAfterWaitReq.add(recvCurrencyCode);
												processAfterWaitReq.add(recvMode);
												processAfterWaitReq.add(releaseType);
												processAfterWaitReq.add(transferMode);
												
												try
												{
													processAfterWaitRes = processTransactionAfterWaitRule(processAfterWaitReq);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling  processTransactionAfterWaitRule API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("processTransactionAfterWaitRule Result :  "+processAfterWaitRes.size()+",map:"+processAfterWaitRes.toString(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

											
												if (processAfterWaitRes != null && processAfterWaitRes.size()>0)
												{
													String addPaymentResponse = processAfterWaitRes.get("addPaymentTxnStatus") == null ? "" : processAfterWaitRes.get("addPaymentTxnStatus");
													String putStatus = processAfterWaitRes.get("statusUpdate") == null ? "" : processAfterWaitRes.get("statusUpdate");
												
													Logger.log("addPaymentResponse: "+addPaymentResponse+",putStatus:"+putStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
												}
											}
									 	}
										else
										{
											//if name not matched
																						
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
												Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
											}
											
											Logger.log("Rejected customercareComplaintsIntegration Response: "+tfpin+":"+rateResponse, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
											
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
													Logger.log("ERROR  in calling updateIsComplaintRaised " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("REJECT-updateIsComplaintRaised" +tfpin+":"+ updatePayInvoice, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
												
												
												int updateStatus = -1;
												
												try
												{
													updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
												}
												catch(Throwable t)
												{
													Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
											}
										}
									}
									else
									{
										Logger.log("max percent greater than 100 :" +matchPercentage, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

									}
								}
							}
							else
							{
								Logger.log("AccessNameEnquiryIntegration API Response:blank ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
							}
						}
						else if ("False".equalsIgnoreCase(isBankNameCheck) && false)
						{
							/*
							ArrayList waitFlagReq = new ArrayList();
							
							//updateWaitFlag
							waitFlagReq.add(groupId);		//0
							waitFlagReq.add(tfpin);			//1
							waitFlagReq.add("Y");			//2
							waitFlagReq.add("-7");			//3 updatedBy
							
							int updateWaitFlag =-1;
							
							try
							{
								updateWaitFlag = updateIsWaitToProcessFlag(waitFlagReq);
							}
							catch(Exception e)
							{
								Logger.log("updateIsWaitToProcessFlag failed : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
							}
							
							Logger.log("updateIsWaitToProcessFlag 'Y' for tfpin- "+tfpin+",updated:"+updateWaitFlag, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
							
							//check wait rule , releaseType
							ArrayList waitRuleRequest = new ArrayList();
							ArrayList waitRuleResponse = new ArrayList();
							String releaseType="";
							
							waitRuleRequest.add(groupId);
							waitRuleRequest.add("receive");
							waitRuleRequest.add(recvCountryCode);
							
							try
							{
								waitRuleResponse = getCountrySpecificWaitRuleDtls(waitRuleRequest);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling  getCountrySpecificWaitRuleDtls API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("getCountrySpecificWaitRuleDtls Reponse : "+waitRuleResponse.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

							if (waitRuleResponse != null && waitRuleResponse.size() > 0)
							{
								String [] waitRuleTemp		= (String [])waitRuleResponse.get(0);
								
								releaseType = waitRuleTemp[0] == null ? "" : waitRuleTemp[0];
								
								Logger.log("CountrySpecificWaitRuleDtls : type- receive : "+tfpin+",releaseType:"+releaseType, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
							}
							*/
							// Call addPayment and marked as put 
							if (releaseType .equalsIgnoreCase("I"))
							{
								ArrayList processAfterWaitReq = new ArrayList();
								HashMap<String, String> processAfterWaitRes = new HashMap<>();
								
								processAfterWaitReq.add(groupId);
								processAfterWaitReq.add(tfpin);
								processAfterWaitReq.add(recvCountryCode);
								processAfterWaitReq.add(recvCurrencyCode);
								processAfterWaitReq.add(recvMode);
								processAfterWaitReq.add(releaseType);
								
								try
								{
									processAfterWaitRes = processTransactionAfterWaitRule(processAfterWaitReq);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling  processTransactionAfterWaitRule API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("processTransactionAfterWaitRule Result :  "+processAfterWaitRes.size()+",map:"+processAfterWaitRes.toString(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

								if (processAfterWaitRes != null && processAfterWaitRes.size()>0)
								{
									String addPaymentResponse = processAfterWaitRes.get("addPaymentTxnStatus") == null ? "" : processAfterWaitRes.get("addPaymentTxnStatus");
									String putStatus = processAfterWaitRes.get("statusUpdate") == null ? "" : processAfterWaitRes.get("statusUpdate");
								
									Logger.log("addPaymentResponse: "+addPaymentResponse+",putStatus:"+putStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
								}
							}
						}
						
						if (releaseType .equalsIgnoreCase("I"))
						{
							ArrayList processAfterWaitReq = new ArrayList();
							HashMap<String, String> processAfterWaitRes = new HashMap<>();
							
							processAfterWaitReq.add(groupId);
							processAfterWaitReq.add(tfpin);
							processAfterWaitReq.add(recvCountryCode);
							processAfterWaitReq.add(recvCurrencyCode);
							processAfterWaitReq.add(recvMode);
							processAfterWaitReq.add(releaseType);
							processAfterWaitReq.add(transferMode);
							processAfterWaitReq.add(credentialMode);
							
							
							try
							{
								processAfterWaitRes = processTransactionAfterWaitRule(processAfterWaitReq);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling  processTransactionAfterWaitRule API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("processTransactionAfterWaitRule Result :  "+processAfterWaitRes.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

						
							if (processAfterWaitRes != null && processAfterWaitRes.size()>0)
							{
								Logger.log("processTransactionAfterWaitRule Result :  "+processAfterWaitRes.size()+",map:"+processAfterWaitRes.toString(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	

								String addPaymentResponse = processAfterWaitRes.get("addPaymentTxnStatus") == null ? "" : processAfterWaitRes.get("addPaymentTxnStatus");
								String putStatus = processAfterWaitRes.get("statusUpdate") == null ? "" : processAfterWaitRes.get("statusUpdate");
							
								Logger.log("addPaymentResponse: "+addPaymentResponse+",putStatus:"+putStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
							}
						}
					}
				}
			}	
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public HashMap< String, String> processTransactionAfterWaitRule(ArrayList txnData)
	{
		HashMap<String, String> response = new HashMap<>();
		com.api.remitGuru.component.util.TransFastIntegrations transInt = new  com.api.remitGuru.component.util.TransFastIntegrations();
		com.api.remitGuru.web.controller.TransFastIntegrationsController transfastCnt = new com.api.remitGuru.web.controller.TransFastIntegrationsController ();
		
		
		String groupId			= txnData.get(0)   == null ? "" : (String) txnData.get(0);
		String tfpin			= txnData.get(1)   == null ? "" : (String) txnData.get(1);
		String recvCountryCode	= txnData.get(2)   == null ? "" : (String) txnData.get(2);
		String recvCurrencyCode	= txnData.get(3)   == null ? "" : (String) txnData.get(3);
		String recvMode			= txnData.get(4)   == null ? "" : (String) txnData.get(4);
		String releaseType		= txnData.get(5)   == null ? "" : (String) txnData.get(5);
		String transferMode		= txnData.get(6)   == null ? "" : (String) txnData.get(6);
		String credentialMode	= txnData.get(7)   == null ? "" : (String) txnData.get(7);
		
		
		HashMap<String, String> addpaymentResponse = new HashMap<>();
		String addPaymentApiStatus="",addPaymentRefNumber="",addPaymentTxnStatus="",addPaymentError="",errorOf = "";
		int statusUpdated =-1;
		
		try
		{
			addpaymentResponse = accessAddPaymentMethod(groupId,tfpin);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling  accessAddPaymentMethod API "+tfpin+""+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("accessAddPaymentMethod result :"+tfpin+",addpaymentResponse:"+addpaymentResponse, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
 	
		if(null != addpaymentResponse && addpaymentResponse.size() > 0)
		{
			addPaymentApiStatus 	  	= addpaymentResponse.get("successFlag") == null ? "" : addpaymentResponse.get("successFlag");
			addPaymentTxnStatus 	  	= addpaymentResponse.get("accTxnStatus") == null ? "" : addpaymentResponse.get("accTxnStatus");
			addPaymentRefNumber 	  	= addpaymentResponse.get("accTxnReference") == null ? "" : addpaymentResponse.get("accTxnReference");
			addPaymentError 	  		= addpaymentResponse.get("accError") == null ? "" : addpaymentResponse.get("accError").toLowerCase();
			errorOf 	  				= addpaymentResponse.get("errorOf") == null ? "" : addpaymentResponse.get("errorOf").toLowerCase();
		}
		else
		{
			Logger.log("accessAddPaymentMethod/Fetch Transaction Failed  : "+tfpin+", addpaymentResponse:"+addpaymentResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
		}
		
		if("success".equalsIgnoreCase(addPaymentTxnStatus) && !"".equalsIgnoreCase(addPaymentRefNumber))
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
				Logger.log("ERROR  in calling  putPayInvoiceIntegration API "+tfpin+""+putResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
			}

			Logger.log("processTransaction - putPayInvoiceIntegration Res "+tfpin+",putResponse:"+putResponse , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);

			try
			{
				statusUpdated = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
			}
			catch(Throwable t)
			{
				Logger.log("PAY-updateTransfastInvoiceStatus" +tfpin+"-"+ statusUpdated, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
			}
		
			Logger.log("processTransaction - updateTransfastInvoiceStatus:" +tfpin+",updateStatus:"+ statusUpdated, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
		
			response.put("addPaymentTxnStatus",addPaymentTxnStatus);
			response.put("statusUpdate", ""+statusUpdated);
		}
		else if ("fail".equalsIgnoreCase(addPaymentTxnStatus) || "rejected".equalsIgnoreCase(addPaymentTxnStatus) || "false".equalsIgnoreCase(addPaymentApiStatus))
		{
			//if payment failed from AA - complaint Raised to MA
			//get all complaintCodes
			
			ArrayList errorResData = new ArrayList();
			ArrayList errorReqData = new ArrayList();
			String mcErrorCode="",mcErrorDesc="",accErrorCode="",accErrorDesc="";
			boolean complaintRaised=false;
			int updateStatus = -1;

			if(null != addPaymentError && !"".equals(addPaymentError))
			{
				errorReqData.add(groupId);
				
				try
				{
					errorResData  = getTransfastAccessErrorList(errorReqData);
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: Could Not Get Records By getTransfastAccessErrorList  : ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
				}
				
				if(errorResData != null &&  errorResData.size() > 0)
				{
					Logger.log("processTransaction - getTransfastAccessErrorList-size :"+errorResData.size(), "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
					
					for(int y = 0; y < errorResData.size(); y++)
					{
						String [] errorTemp		= (String [])errorResData.get(y);
						
						try
						{
							mcErrorCode		= errorTemp[0] == null ? "" : errorTemp[0];
							mcErrorDesc		= errorTemp[1] == null ? "" : errorTemp[1];
							accErrorCode	= errorTemp[2] == null ? "" : errorTemp[2];
							accErrorDesc	= errorTemp[3] == null ? "" : errorTemp[3];
						}
						catch(Throwable t)
						{
							Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL);
						}
						
						Logger.log("processTransaction - Record:("+y+")txnRefNo :"+accErrorCode, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
	
						if (addPaymentError.contains(accErrorCode))
						{
							Logger.log("processTransaction -- ErrorCode Match "+accErrorCode+",actualError:"+addPaymentError, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);	
	
							ArrayList<String> tpData = new ArrayList<String>();
							HashMap<String, String> custCareResponse = new HashMap<>();
							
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
								custCareResponse = transInt.customercareComplaintsIntegration(tpData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							Logger.log("processTransaction - Complaint Raised "+tfpin+":"+",mcErrorCode"+mcErrorCode+",response:"+custCareResponse, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
						
							if (null !=  custCareResponse &&  custCareResponse.size()>0)
							{
								String complaintId = custCareResponse.get("Id") == null ? "" : custCareResponse.get("Id");
								
								if (null != complaintId && !"".equalsIgnoreCase(complaintId))
								{
									complaintRaised=true;
									int updatePayInvoice=-1;
									
									ArrayList invoiceData = new ArrayList();
									invoiceData.add(groupId);
									invoiceData.add("-7");
									invoiceData.add(tfpin);
									invoiceData.add("Y");
									invoiceData.add(mcErrorCode);
									invoiceData.add("1234567");
									
									try
									{
										updatePayInvoice = transfastCnt.updateIsComplaintRaised(invoiceData);
									}
									catch(Throwable t)
									{
										Logger.log("ERROR  in calling updateIsComplaintRaised " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("processTransaction - REJECT- Update is complaint flag" +tfpin+":"+ updatePayInvoice, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
									
									try
									{
										updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
									}
									catch(Throwable t)
									{
										Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
								}
								else
								{
									Logger.log("processTransaction - Complaint ID not Generated "+tfpin+":"+",mcErrorCode"+mcErrorCode+",response:"+custCareResponse, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
								}
							}
						}
						
						if(complaintRaised == true)
							break;
					}
				}
			}
			
			if (complaintRaised == false) //Default Error Code
			{
				if("fee".equalsIgnoreCase(errorOf))
				{
					//gateway not found 
					int gatewayAttemptCount=-1;
									
					try
					{
						gatewayAttemptCount = getGatewayAttemptCount(groupId,tfpin);
					}
					catch(Exception e)
					{
						Logger.log("accessAddPaymentMethod- getGatewayAttemptCount : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
					}
					
					Logger.log("accessAddPaymentMethod- getGatewayAttemptCount Result : "+gatewayAttemptCount+",tfpin-"+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
					
					if (gatewayAttemptCount>=5)
					{
						ArrayList addPayment = new ArrayList();
						addPayment.add(groupId);		//0
						addPayment.add(tfpin);			//1
						addPayment.add("APFF");			//2
						addPayment.add("");				//4
						addPayment.add("");				//3
						addPayment.add("-7");			//5 updatedBy
							
						int updatePaymentFee=-1;
							
						try
						{
							updatePaymentFee = updateAddPaymentResponse(addPayment);
						}
						catch(Exception e)
						{
							Logger.log("accessAddPaymentMethod- updateAddPaymentFee  : "+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", e, Logger.CRITICAL, groupId);
						}
						
						Logger.log("accessAddPaymentMethod- updateAddPaymentFee Result : "+tfpin+","+updatePaymentFee,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
						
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
						tpData.add(credentialMode);
						
						try
						{
							rateResponse = transInt.customercareComplaintsIntegration(tpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("updateAddPaymentFee - Complaint Raised "+tfpin+":"+rateResponse, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
						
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
								Logger.log("ERROR  in calling updateIsComplaintRaised " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("updateAddPaymentFee -REJECT- Update is complaint flag" +tfpin+":"+ updatePayInvoice, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
							
							try
							{
								updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
							}
							catch(Throwable t)
							{
								Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("updateAddPaymentFee -REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
						}
					}
					else
					{
						Logger.log("updateAddPaymentFee- getGatewayAttemptCount not reached : "+gatewayAttemptCount+",tfpin-"+tfpin,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO, groupId);
					}
				}
				else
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
					tpData.add(credentialMode);
					
					try
					{
						rateResponse = transInt.customercareComplaintsIntegration(tpData);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling customercareComplaintsIntegration " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("REJECT- Update is complaint flag" +tfpin+":"+ rateResponse, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
					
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
							Logger.log("ERROR  in calling updateIsComplaintRaised " , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("REJECT- Update is complaint flag" +tfpin+":"+ updatePayInvoice, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
						
						try
						{
							updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
						}
						catch(Throwable t)
						{
							Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
					}
				}
			}
			
			response.put("accError",addPaymentError);
			response.put("statusUpdate", ""+updateStatus);
		}
		else if ("approved".equalsIgnoreCase(addPaymentTxnStatus))
		{
			response.put("addPaymentTxnStatus",addPaymentTxnStatus);
		}

		return response;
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
			Logger.log("Error in checkDaemonStatus",  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastProcessReceiveTransactionDaemon daemon = new TransfastProcessReceiveTransactionDaemon();	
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
					if("FOL".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastProcessReceiveTransactionDaemon mgDeamon = new TransfastProcessReceiveTransactionDaemon();
					
						mgDeamon.callProcessReceiveTransactions((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL);
		}
	}
}
