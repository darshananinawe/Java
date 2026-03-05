package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;

import com.api.remitGuru.component.util.DisbursementPartnerProcessingDaemon;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class DisbPartnerServicesDomain implements Serializable {

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public DisbPartnerServicesDomain(){

		repository = new SQLRepository();
	}
	
	/*	Get Group wise source of funds list
	 * 
	 */

	public ArrayList getQuoteDetails(ArrayList payAgentAl) {
		// TODO Auto-generated method stub
		
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList resultRet			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		String groupId = payAgentAl.get(0) == null ? "" : (String)payAgentAl.get(0);
		String processingPartner = payAgentAl.get(1) == null ? "" : (String)payAgentAl.get(1);
		
		try
		{
			Logger.log("In getQuoteDetails() payAgentAl :"+payAgentAl, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO, groupId);
			result = getProcessingPartnerComponentDtls(groupId, processingPartner, "RATE_FETCH_QUERY");
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPayoutAgents", "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		/** START - Code to call rate / quote component **/
		ArrayList alMthdResp = null, txnDataRequestList = null;
		String utilityClass = "", utilityMethod = "";
		
		Logger.log("In getQuoteDetails() result :"+result, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO, groupId);
		

		if(result != null && result.size() > 0)
		{
			String[] temp = (String[]) result.get(0);

			utilityClass = temp[0] == null ? "" : temp[0];
			utilityMethod = temp[1] == null ? "" : temp[1];
			
			Logger.log("In getQuoteDetails() utilityClass :"+utilityClass + " utilityMethod :"+utilityMethod, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO, groupId);

			try {

				txnDataRequestList = new ArrayList();

				txnDataRequestList.add(groupId); // 0
				txnDataRequestList.add(""); // 1
				txnDataRequestList.add(payAgentAl.get(4) == null ? "" : (String) payAgentAl.get(4)); // 2 - Amount
				txnDataRequestList.add(""); // 3
				txnDataRequestList.add(payAgentAl.get(2) == null ? "" : payAgentAl.get(2)); // 4 - recvCountry
				txnDataRequestList.add(payAgentAl.get(3) == null ? "" : payAgentAl.get(3)); // 5 - recvCurrency
				txnDataRequestList.add(payAgentAl.get(5) == null ? "" : payAgentAl.get(5)); // 6 - receiver type

				/*requestData.set(0, "ALN"); // groupId

				requestData.set(2, "100");
				requestData.set(3, "1");
				requestData.set(4, "IND");
				requestData.set(5, "INR");
				requestData.set(6, "ff5ffd11-04d3-4b94-8423-1b4cda735607");
				requestData.set(7, "REVERSE");*/

				Logger.log("\n 1058 txnDataRequestList :" + txnDataRequestList, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO, groupId);

				// utilityClass =
				// "com.api.remitGuru.component.util.DisbursementPartnerAPIIntegration";
				// utilityMethod = "createNeoMoneyTransaction";

				// Class c = Class.forName("p1.CallingClass");
				Object callClsObj = Class.forName(utilityClass).newInstance();

				// System.out.println("c : "+c);
				Logger.log("callClsObj :" + callClsObj, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO, groupId);

				Method methodObj = callClsObj.getClass().getDeclaredMethod(utilityMethod, ArrayList.class);

				Logger.log("methodObj :" + methodObj, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO, groupId);

				// System.out.println("c : "+m.getReturnType());
				alMthdResp = (ArrayList) methodObj.invoke(callClsObj, txnDataRequestList);

				Logger.log("alMthdResp :" + alMthdResp, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO, groupId);

				// System.out.println("output : "+name);

			} catch (ClassNotFoundException e) {
				// TODO Auto-generated catch block
				Logger.log("In ClassNotFoundException Exception :" + e, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", e, Logger.ERROR, groupId);
			} catch (NoSuchMethodException e) {
				// TODO Auto-generated catch block
				Logger.log("In NoSuchMethodException Exception :" + e, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", e, Logger.ERROR, groupId);
			} catch (SecurityException e) {
				// TODO Auto-generated catch block
				Logger.log("In SecurityException Exception :" + e, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", e, Logger.ERROR, groupId);
			} catch (IllegalAccessException e) {
				// TODO Auto-generated catch block
				Logger.log("In IllegalAccessException Exception :" + e, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", e, Logger.ERROR, groupId);
			} catch (IllegalArgumentException e) {
				// TODO Auto-generated catch block
				Logger.log("In IllegalArgumentException Exception :" + e, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", e, Logger.ERROR, groupId);
			} catch (InvocationTargetException e) {
				// TODO Auto-generated catch block
				Logger.log("In InvocationTargetException Exception :cause - " + e.getCause() + "*** " + e, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", e, Logger.ERROR, groupId);
			} catch (InstantiationException e) {
				// TODO Auto-generated catch block
				Logger.log("In InstantiationException Exception :" + e, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", e, Logger.ERROR, groupId);
			}
			/** END - Code to call rate / quote component **/
			
			
			if(alMthdResp != null && alMthdResp.size() > 0)
			{
				resultRet.add(alMthdResp.get(0)); //status 
				resultRet.add(alMthdResp.get(4)); //unique id

				String rateVar = (String)alMthdResp.get(8);

				if(rateVar != null && rateVar.contains("="))
				{
					rateVar = rateVar.split("=")[1];
					//System.out.println("rate::" + rate+"::");
					rateVar = rateVar.trim();
					//System.out.println("rate::" + rate+"::");
					 
					
					if(rateVar.trim().contains(" "))
					{
						rateVar = rateVar.split(" ")[0];
						//System.out.println("rate1 = " + rate.split(" ")[0]);
					}
				}
				resultRet.add(rateVar); //rate
			}
			else
			{
				resultRet.add("F"); //status 
				resultRet.add(""); //unique id
				resultRet.add("0"); //rate
			}
			
			Logger.log("result :" + resultRet, "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO, groupId);
		}

		return resultRet;
	}
	
	
	public ArrayList getProcessingPartnerComponentDtls(String groupId, String processingPartner, String apiType)
	{
		
		//processingPartner = strBankId;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    	");
		query.append("	 		g.utilityClass,						    ");//0
		query.append("	 		g.utilityMethod,					    ");//1
		query.append("	 		g.successCode,						    ");//2
		query.append("	 		g.successAllowedMsgs,				    ");//3
		query.append("	 		g.retryAllowedErrorCodes,			    ");//4
		query.append("	 		g.retryAllowedErrorMsgs,			    ");//5
		query.append("	 		g.retryDeniedErrorCodes,			    ");//6
		query.append("	 		g.cancelledErrMsgs					    ");//7
		query.append(" FROM 									    	");
		query.append("		 	GroupDisbPartIntegrationDtls g         ");
		query.append("	WHERE 									    	");
		query.append("		  g.groupId = ?                        ");
		query.append("  AND   g.payoutProcessingPartner = ?           ");
		query.append("  AND   g.isActive = 'Y'                         ");
		query.append("  AND   g.apiType = ?           ");

		params.add(groupId); //
		paramTypes.add(0);

		params.add(processingPartner); //
		paramTypes.add(0);
		
		params.add(apiType); //
		paramTypes.add(0);
		
		//if(!"".equals(strBankId)){	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(" ******************** getProcessingPartnerList selQry: " + query + "\n params : " + params + "\n result : " + result.size(), "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in 00 getProcessingPartnerList", "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList processDisbursementAtTxnBooking(String groupId, String rgtn, String apiType)
	{
		try
		{
			Logger.log("In processDisbursementAtTxnBooking() rgtn - "+rgtn, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

			ArrayList compDtls = getTransactionDisbComponentDtls(groupId, rgtn, apiType);

			Logger.log("In processDisbursementAtTxnBooking() compDtls - "+compDtls, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

			TransactionQueries txnQryCntrl = new TransactionQueries();
			Country cntCntrl = new Country();
			RGUser rgUsrCntrl = new RGUser();
			
			DisbursementPartnerProcessingDaemon disbPartProcDaemon = new DisbursementPartnerProcessingDaemon();
			
			ArrayList alMthdResp = null, txnDataRequestList = null, txnDtlData = null, countryDtls41 = null;
			String utilityClass = "", utilityMethod = "";

			String enquiryStatusCode = "", exceptionErrorCodes = "", successAllowedMsgs = "", retryDeniedErrorCodes = "", isEnquiryRequired = "";
			String successCode = "", disbBankMapCode = "", recvAgencyId = "";

			if(compDtls != null && compDtls.size() > 0)
			{
				String[] temp = (String[]) compDtls.get(0);

				utilityClass = temp[0] == null ? "" : temp[0];
				utilityMethod = temp[1] == null ? "" : temp[1];
				successCode  = temp[2] == null ? "" : temp[2];
				successAllowedMsgs  = temp[3] == null ? "" : temp[3];
				retryDeniedErrorCodes = temp[6] == null ? "" : temp[6];
				isEnquiryRequired = temp[9] == null ? "" : temp[9];
				recvAgencyId = temp[10] == null ? "" : temp[10];
				
				try
				{
					Logger.log("****before calling getTransactionDetails() groupId :"+groupId+" :: rgtn - "+rgtn, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					if("OB".equals(groupId))
						txnDtlData  = txnQryCntrl.getTransactionDetailsWithoutSendAgent(groupId, "", rgtn);
					else
						txnDtlData  = txnQryCntrl.getTransactionDetails(groupId, "", rgtn);

					Logger.log("****after calling getTransactionDetails() groupId :"+groupId+" :: rgtn - "+rgtn+" :: txnDtlData - "+txnDtlData, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
				}
				catch(Throwable t)
				{	
					Logger.log("Error in getTransactionDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
				}			
			
				if(txnDtlData != null && txnDtlData.size() > 0)
				{
					String[] temptxn = (String[]) txnDtlData.get(0);

					/** START - Code to call txn component **/
					try {

						txnDataRequestList = new ArrayList();
						ArrayList recvData   = new ArrayList<>();
						ArrayList resultData = new ArrayList<>();
						ArrayList senderDtls = null;
						ArrayList senderCompanyDtls = null;
						String [] tempSndrDtls = null;
						String [] tempSndrCompDtls = null;
						ArrayList countryDtls1 = new ArrayList();
						
						String receiverFirstName = "", receiverMiddleName = "", receiverLastName = "", receiverAddress = "" , senderPlaceOfBirth= "" ;
						String receiverContactNumber = "", receiverCity = "", receiverCountry = "", recvCityName = "";
						String receiverBankCity = "", receiverPincode = "", receiverEmail = "", receiverDOB = "", recvCntryISOCode = "", recvBankId = "";
						String sendCntryISOCode = "", sendNationalityISOCode = "", senderIdIssueCntrISOCode = "", senderIdIssueCountryCode = "", senderIdIssueCountryName = "", sendCntryName = "", recvNationality = "", receiverBankState = "",
								receiverGender = "", senderPlaceOfBirthCntCode = "", recvNationalityCountryName = "" ;
						String recvCustomerType = "", recvState = "", recvMobileNo = "" , senderIdType = "", senderCustomerType = ""; 
						String strCompanyname = "", strCompanyEmail = "", strCompanyMobileCountryCode = "", strCompanyMobileNo = "", strCompanyBusinessAddress = "", strCompanyCountryCode = "", strCompanyBusinesState = "", strCompanyBusinessCity = "", strCompanyBusinessZipcode = "";
						String senderMobileNo = "", senderMobileCountryCode = "";
						String srduId = "", sndDocType = "", proof_doc_filePath = "" , docExpDate = "", supporting_doc_filePath = "" , purposeMapcode = "";

						EncryptionDecryption2 encDec = null;
						DisbursementPartnerProcessingDaemon disbPartProcDaem = new DisbursementPartnerProcessingDaemon();
						
						try
						{
							disbBankMapCode = disbPartProcDaem.getTxnMappingData(groupId, recvAgencyId , "GroupBankNetworkMapping", "bankId", recvBankId, "procPartnerBankCode", temptxn[24], temptxn[25]);
						}
						catch(Exception e)
						{
							
						}
						

						/*if(disbBankMapCode == null || "".equals(disbBankMapCode))
							disbBankMapCode = "c2f01b62-df73-4fdd-a386-d0afff8cb140";*/
						
						ArrayList purposeData = new ArrayList<>();
						purposeData = disbPartProcDaem.getTxnPurposeMappingData(groupId, recvAgencyId, "GroupUserPurposeMap", "purposeid", temptxn[43], "distinct correspondentPurCode", recvCustomerType, temptxn[24], temptxn[25], temptxn[5]);										
						
						if(purposeData != null && purposeData.size() > 0) {
							purposeMapcode = ((String[]) purposeData.get(0))[0];				
						}
						

						if(purposeMapcode == null || "".equals(purposeMapcode))
							purposeMapcode = "FAMA";
						

						try
						{		
							Logger.log("\n 534 Getting sender document details : txnefno :"+temptxn[141]+" payoutProcessingPartner :"+temptxn[218]+ " temptxn[141] : " + temptxn[141], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
							
							senderIdType = disbPartProcDaemon.getTxnDocMasterMappingData(groupId, temptxn[219], temptxn[141],"SEND"); 

							Logger.log("after getting sender document details : txnefno :"+temptxn[141]+" senderIdType :"+senderIdType, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						}
						catch(Exception e)
						{
							senderIdType = temptxn[141];							
						}

						try
						{
							encDec = EncryptionDecryption2.getEncryptionDecryption();
						}
						catch(Throwable t)
						{}	
						
						try
						{
							senderDtls = rgUsrCntrl.getSenderDetails(groupId, "", temptxn[53]);

							countryDtls1 = cntCntrl.getCountryDetails(temptxn[5], groupId);	
						}
						catch(Throwable t)
						{	
							Logger.log("Error in getTransactionDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
						}

						if(senderDtls != null && senderDtls.size() > 0)
						{
							tempSndrDtls	= (String []) senderDtls.get(0);
							senderCustomerType = tempSndrDtls[110] == null ? "" : tempSndrDtls[110];
							sendNationalityISOCode = tempSndrDtls[121] == null ? "" : tempSndrDtls[121];

							try
							{
								if(tempSndrDtls[7] != null && !"".equals(tempSndrDtls[7]))
									senderMobileNo = encDec.decryptString(tempSndrDtls[7]);
							}
							catch(Throwable t)
							{	
								Logger.log("Error in senderMobileNo", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
							}

							if(!"".equals(senderMobileNo) && senderMobileNo.indexOf("-") > -1)
							{
								senderMobileCountryCode = senderMobileNo.split("-")[0];
								senderMobileNo = senderMobileNo.split("-")[1];
							}
						}

						if(countryDtls1 != null && countryDtls1.size() > 0)
						{
							String[] tmpSndCntryDtls	= (String []) countryDtls1.get(0);

							sendCntryISOCode = tmpSndCntryDtls[2];
							//sendCntryName = tmpSndCntryDtls[1];
						}

						try
						{
							senderCompanyDtls = rgUsrCntrl.getCompanyDataDetails(temptxn[53], groupId);
						}
						catch(Throwable t)
						{	
							Logger.log("Error in getTransactionDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
						}

						if(senderCompanyDtls != null && senderCompanyDtls.size() > 0)
						{
							tempSndrCompDtls	= (String []) senderCompanyDtls.get(0);

							Logger.log("tempSndrCompDtls : "+tempSndrCompDtls, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

							strCompanyname = tempSndrCompDtls[8] == null ? "" : tempSndrCompDtls[8];
							strCompanyEmail = tempSndrCompDtls[0] == null ? "" : tempSndrCompDtls[0];
							strCompanyMobileNo = tempSndrCompDtls[10] == null ? "" : tempSndrCompDtls[10];

							if(!"".equals(strCompanyMobileNo) && strCompanyMobileNo.indexOf("-") > -1)
							{
								strCompanyMobileCountryCode = strCompanyMobileNo.split("-")[0];
								strCompanyMobileNo = strCompanyMobileNo.split("-")[1];
							}
							strCompanyBusinessAddress = tempSndrCompDtls[4] == null ? "" : tempSndrCompDtls[4];
							strCompanyCountryCode = tempSndrCompDtls[9] == null ? "" : tempSndrCompDtls[9];
							strCompanyBusinesState = tempSndrCompDtls[5] == null ? "" : tempSndrCompDtls[5];
							strCompanyBusinessCity = tempSndrCompDtls[6] == null ? "" : tempSndrCompDtls[6];
							strCompanyBusinessZipcode = tempSndrCompDtls[7] == null ? "" : tempSndrCompDtls[7];

							countryDtls1 = new ArrayList();

							countryDtls1 = cntCntrl.getCountryDetails(strCompanyCountryCode, groupId);	


							if(countryDtls1 != null && countryDtls1.size() > 0)
							{
								String[] tmpSndCntryDtls	= (String []) countryDtls1.get(0);

								strCompanyCountryCode = tmpSndCntryDtls[2];
								//sendCntryName = tmpSndCntryDtls[1];
							}
						}
						

						for (int j = 0; j < 153; j++) {
							txnDataRequestList.add(""); // 0-152
						}
						
						try
						{
							Receiver receiverCntrl = new Receiver();
						
							recvData.add(groupId);
							recvData.add(temptxn[53]);
							recvData.add("");//loginid
							recvData.add(temptxn[10]);
							
							resultData  = receiverCntrl.getReceiverOrMerchantDetails(recvData);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getReceiverDetails()  ", "API_Receiver.java","ReceiverEP", t, Logger.CRITICAL,groupId);
						}
								
						if(resultData != null && resultData.size() > 0)
						{
							String [] tempr	= (String [])resultData.get(0);
							
							recvBankId 		= tempr[64]== null ? "" : tempr[64];

							receiverFirstName =  tempr[6]== null ? "" : tempr[6];
							receiverMiddleName = tempr[7]== null ? "" : tempr[7];
							receiverLastName = tempr[8]== null ? "" : tempr[8];
							receiverGender = tempr[9]== null ? "" : tempr[9];
							receiverAddress = tempr[11]== null ? "" : tempr[11];
							receiverContactNumber = tempr[19]== null ? "" : tempr[19];
							receiverCity = tempr[14]== null ? "" : tempr[14];
							receiverCountry = tempr[12]== null ? "" : tempr[12];
							receiverBankCity = tempr[28]== null ? "" : tempr[28];
							receiverBankState = tempr[29]== null ? "" : tempr[29];
							receiverPincode = tempr[15]== null ? "" : tempr[15];
							receiverEmail = tempr[16]== null ? "" : tempr[16];
							receiverDOB = tempr[10]== null ? "" : tempr[10];
							recvCustomerType = tempr[38]== null ? "" : tempr[38];
							recvState = tempr[13]== null ? "" : tempr[13];
							recvCityName = tempr[14]== null ? "" : tempr[14];
							recvMobileNo = tempr[19]== null ? "" : tempr[19];
						}
						
						try
						{
							countryDtls41 = cntCntrl.getCountryDetails(receiverCountry, groupId);				
						}
						catch(Throwable t)
						{	
							Logger.log("Error in getCountryDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
						}

						if(countryDtls41 != null && countryDtls41.size() > 0)
						{
							String[] tmpRecvCntryDtls	= (String []) countryDtls41.get(0);

							recvCntryISOCode = tmpRecvCntryDtls[2];
						}

						txnDataRequestList.add(groupId); // 0
						txnDataRequestList.set(0, groupId); // groupId
						txnDataRequestList.set(1, temptxn[0] == null ? "" : temptxn[0]); // RGTN

						txnDataRequestList.set(2, temptxn[216] == null ? "" : temptxn[216]);// txn Qutoe_id
						txnDataRequestList.set(3, temptxn[217] == null ? "" : temptxn[217]); // txn remark
						txnDataRequestList.set(4, receiverFirstName); // beneficiary First Name
						txnDataRequestList.set(5, receiverMiddleName); // beneficiary middle Name
						txnDataRequestList.set(6, receiverLastName); // beneficiary Last Name
						txnDataRequestList.set(7, receiverEmail); // beneficiary email
						txnDataRequestList.set(8, (recvMobileNo.split("-"))[0]); // beneficiary Mobile Country Code
						txnDataRequestList.set(9, (recvMobileNo.split("-"))[1]); // beneficiary Mobile No.
						txnDataRequestList.set(10, receiverAddress); // beneficiary address1
						txnDataRequestList.set(11, ""); // beneficiary address2
						txnDataRequestList.set(12, recvCntryISOCode); // beneficiary Country 3Iso
						txnDataRequestList.set(13, temptxn[68] == null ? "" : temptxn[68]); // beneficiary state (code)
						txnDataRequestList.set(14, receiverPincode); // beneficiary postal Code
						txnDataRequestList.set(15, recvCityName); // beneficiary City
						String account_Name = receiverFirstName;

						if(receiverMiddleName != null && !"".equals(receiverMiddleName.trim()))
							account_Name = account_Name + " "+receiverMiddleName;

						if(receiverLastName != null && !"".equals(receiverLastName.trim()))
							account_Name = account_Name + " "+receiverLastName;


						txnDataRequestList.set(16, account_Name.trim()); // account_Name
						txnDataRequestList.set(17, temptxn[19] == null ? "" : ("S".equals(temptxn[19]) ? "Savings" : "")); // Account Type

						try {	
							txnDataRequestList.set(18, temptxn[18] == null ? "" : encDec.decryptString(temptxn[18])); // Account Number
						}
						catch(Throwable t)
						{
							txnDataRequestList.set(18, ""); // Account Number
						}

						
						txnDataRequestList.set(19, temptxn[73] == null ? "" : temptxn[73]); // IFSC Code						
						txnDataRequestList.set(20, disbBankMapCode); // Service Bank(Code)
						txnDataRequestList.set(21, purposeMapcode); // Purpose Of Txn Code
						txnDataRequestList.set(22, temptxn[24] == null ? "" : temptxn[24]); // beneficiary Country
						txnDataRequestList.set(23, temptxn[25] == null ? "" : temptxn[25]); // beneficiary Currency
						
						
						try {	
							
							if("CORPORATE".equals(senderCustomerType))
							{		
								/*if(strCompanyname.indexOf(" ") > 0)
								{
									txnDataRequestList.set(24,strCompanyname.split(" ")[0]); // 4. senderFirstName firstName = encDec.decryptString(firstName);
									txnDataRequestList.set(25,""); // 5. senderMiddleName
									txnDataRequestList.set(26,strCompanyname.split(" ")[1]); // 6. senderLastName
								}
								else
								{								
									txnDataRequestList.set(24,strCompanyname); // 4. senderFirstName firstName = encDec.decryptString(firstName);
									txnDataRequestList.set(25,""); // 5. senderMiddleName
									txnDataRequestList.set(26,""); // 6. senderLastName
								}*/

								txnDataRequestList.set(24,""); // 4. senderFirstName firstName = encDec.decryptString(firstName);
								txnDataRequestList.set(25,""); // 5. senderMiddleName
								txnDataRequestList.set(26,""); // 6. senderLastName
							}
							else
							{
								txnDataRequestList.set(24,encDec.decryptString(temptxn[185])); // 4. senderFirstName firstName = encDec.decryptString(firstName);
								txnDataRequestList.set(25,encDec.decryptString(temptxn[186])); // 5. senderMiddleName
								txnDataRequestList.set(26,encDec.decryptString(temptxn[187])); // 6. senderLastName
							}

						}
						catch(Throwable t)
						{}
						
						if("CORPORATE".equals(senderCustomerType))
						{ 
							txnDataRequestList.set(27, strCompanyname); // sender Business Name-if recipientType is Business this data required else
																// pass blank
						}
						else
							txnDataRequestList.set(27, "");
												
						try
						{
							
							if("CORPORATE".equals(senderCustomerType))
							{
								txnDataRequestList.set(28,strCompanyEmail); // . senderEmail
							}
							else 
								txnDataRequestList.set(28,encDec.decryptString(tempSndrDtls[5])); // . senderEmail

						}
						catch(Throwable t)
						{
							txnDataRequestList.set(28,""); // . senderEmail
						}

						
						
						if("CORPORATE".equals(senderCustomerType))
						{
							txnDataRequestList.set(29, strCompanyMobileCountryCode); // Sender Mobile Country Code
							txnDataRequestList.set(30, strCompanyMobileNo); // Sender Mobile No.
							txnDataRequestList.set(31, strCompanyBusinessAddress); // Sender Address
							txnDataRequestList.set(32, strCompanyCountryCode); // Sender Country
							txnDataRequestList.set(33, sendNationalityISOCode); // Sender Nationality
							txnDataRequestList.set(34, strCompanyBusinesState); // Sender State (Code)
							txnDataRequestList.set(35, strCompanyBusinessCity); // Sender City
							txnDataRequestList.set(36, strCompanyBusinessZipcode); // Sender Postal Code
						}
						else
						{							
							txnDataRequestList.set(29, senderMobileCountryCode); // Sender Mobile Country Code
							txnDataRequestList.set(30, senderMobileNo); // Sender Mobile No.

							txnDataRequestList.set(31, tempSndrDtls[8]); // Sender Address
							txnDataRequestList.set(32, sendCntryISOCode); // Sender Country
							txnDataRequestList.set(33, sendNationalityISOCode); // Sender Nationality
							txnDataRequestList.set(34, tempSndrDtls[10]); // Sender State (Code)
							txnDataRequestList.set(35, tempSndrDtls[9]); // Sender City
							txnDataRequestList.set(36, tempSndrDtls[11]); // Sender Postal Code
						}
						txnDataRequestList.set(37, temptxn[81] == null ? "" : temptxn[81]); // Source Of Funds
						//txnDataRequestList.set(38, temptxn[218]); // id Type(code)
						//txnDataRequestList.set(39, temptxn[142]); // Id Number
						txnDataRequestList.set(40, temptxn[35]); // Client Reference id


						
						/*** START - Code to get document details starts here ***/
						TransactionQueries txnQry = new TransactionQueries();
						try
						{
							GroupCustomerRiskLimit grpCustRiskLimit = new GroupCustomerRiskLimit();
							ArrayList sendDocDtls = new ArrayList();
							

							//sendDocDtls = grpCustRiskLimit.getUploadDocumentDataDetails(groupId,temptxn[53],"SEND","Y","TXN_INVOICE","");
							sendDocDtls = txnQry.getTxnKycDtls(groupId, rgtn);

							if(sendDocDtls != null && sendDocDtls.size() > 0)
							{
								String [] tmpSrdDoc = (String [])sendDocDtls.get(0);
								srduId = tmpSrdDoc[6] == null ? "" : tmpSrdDoc[6];
								sndDocType = tmpSrdDoc[7] == null ? "" : tmpSrdDoc[7];
								docExpDate = tmpSrdDoc[8] == null ? "" : tmpSrdDoc[8];
								
								Logger.log("getting proof documents srduId -" + srduId+" sndDocType :"+sndDocType+" : docExpDate -"+docExpDate, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
								
								String fileNameWithPath = EnvProperties.getValue("KYCDOCPATH");		
								
								proof_doc_filePath = grpCustRiskLimit.getFileFromDBToBase64ALN(groupId, srduId, fileNameWithPath);								
								
							}
						}
						catch (Exception e)
						{
							Logger.log("Error in reading document details :for -" + temptxn[53], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL, groupId);
						}
						
						
						/*** END - Code to get document details starts here ***/
						
						/*** START - Code to get supporting document details starts here ***/
						try
						{
							GroupCustomerRiskLimit grpCustRiskLimit = new GroupCustomerRiskLimit();
							ArrayList sendDocDtls = new ArrayList();
							

							sendDocDtls = grpCustRiskLimit.getUploadDocumentDataDetailsExcludingTypeDoc(groupId,temptxn[53],"SEND","Y","","","TXN_INVOICE");

							if(sendDocDtls != null && sendDocDtls.size() > 0)
							{
								String [] tmpSrdDoc = (String [])sendDocDtls.get(0);
								srduId = tmpSrdDoc[14] == null ? "" : tmpSrdDoc[14];
								
								String fileNameWithPath = EnvProperties.getValue("KYCDOCPATH");
								
								txnDataRequestList.set(38, tmpSrdDoc[3] == null ? "" : tmpSrdDoc[3]); // id Type(code)
								txnDataRequestList.set(39, tmpSrdDoc[16] == null ? "" : tmpSrdDoc[16]); // Id Number
								
								supporting_doc_filePath = grpCustRiskLimit.getFileFromDBToBase64ALN(groupId, srduId, fileNameWithPath);
							}														
						}
						catch (Exception e)
						{
							Logger.log("Error in reading document details :for -" + temptxn[53], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL, groupId);
						}
						
						
						/*** END - Code to get supporting document details starts here ***/

						if("CORPORATE".equals(senderCustomerType))
						{
							String ownerFirstName = "", ownerLastName = "", ownerEmail ="";
							try {
								ownerFirstName = encDec.decryptString(temptxn[185]);
								ownerLastName = encDec.decryptString(temptxn[187]);
								ownerEmail = encDec.decryptString(tempSndrDtls[5]);
							}
							catch(Throwable t)
							{
								Logger.log("\n 10511 ownerFirstName :" + ownerFirstName + " " + ownerLastName + " " + ownerEmail, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
							}
							
							// if recipientType is Business this data required else pass blank
							txnDataRequestList.set(41, ownerFirstName); // Owners first name
							txnDataRequestList.set(42, ownerLastName); // owner Last Name
							txnDataRequestList.set(43, temptxn[218]); // owner id type
							txnDataRequestList.set(44, temptxn[142]); // Owner id number
							txnDataRequestList.set(45, ownerEmail); // owner email

							if(tempSndrDtls[7] != null && !"".equals(tempSndrDtls[7]))
							{								
								txnDataRequestList.set(46, tempSndrDtls[7].split("-")[0]); // owner mobile country code
								txnDataRequestList.set(47, tempSndrDtls[7].split("-")[1]); // owner mobile no.
							}							
							
							txnDataRequestList.set(48, tempSndrDtls[8]); // owner address1
							txnDataRequestList.set(49, ""); // owner address2
							txnDataRequestList.set(50, sendCntryISOCode); // owner country code
							txnDataRequestList.set(51, sendNationalityISOCode);// owner Nationality
							txnDataRequestList.set(52, tempSndrDtls[10]); // owner state
							txnDataRequestList.set(53, tempSndrDtls[9]); // owner city
							txnDataRequestList.set(54, tempSndrDtls[11]); // owner postal code
							txnDataRequestList.set(55, sndDocType); // proofs document type
							txnDataRequestList.set(56, proof_doc_filePath); // proofs document file
							txnDataRequestList.set(58, docExpDate); // proofs document expiry data
						}
						else
						{
							// if recipientType is Business this data required else pass blank
							txnDataRequestList.set(41, ""); // Owners first name
							txnDataRequestList.set(42, ""); // owner Last Name
							txnDataRequestList.set(43, ""); // owner id type
							txnDataRequestList.set(44, ""); // Owner id number
							txnDataRequestList.set(45, ""); // owner email
							txnDataRequestList.set(46, ""); // owner mobile country code
							txnDataRequestList.set(47, ""); // owner mobile no.
							txnDataRequestList.set(48, ""); // owner address1
							txnDataRequestList.set(49, ""); // owner address2
							txnDataRequestList.set(50, ""); // owner country code
							txnDataRequestList.set(51, "");// owner Nationality
							txnDataRequestList.set(52, ""); // owner state
							txnDataRequestList.set(53, ""); // owner city
							txnDataRequestList.set(54, ""); // owner postal code
							txnDataRequestList.set(55, ""); // proofs document type
							txnDataRequestList.set(56, ""); // proofs document file
							txnDataRequestList.set(58, ""); // proofs document expiry data
						}
                        txnDataRequestList.set(59, temptxn[23]); // receiver Amount
                        txnDataRequestList.set(60, senderCustomerType); // receiver Amount
                        txnDataRequestList.set(61, temptxn[20] == null ? "" : temptxn[20]);// recv bank name
                        txnDataRequestList.set(62, temptxn[219] == null ? "" : temptxn[219]);// recv customer type
                        txnDataRequestList.set(63, supporting_doc_filePath);// supporting_document
                        txnDataRequestList.set(64, temptxn[53] == null ? "" : temptxn[53]);// sender user id


						/*
						 * requestData.set(0, "ALN"); // groupId
						 * 
						 * requestData.set(2, "100"); requestData.set(3, "1"); requestData.set(4,
						 * "IND"); requestData.set(5, "INR"); requestData.set(6,
						 * "ff5ffd11-04d3-4b94-8423-1b4cda735607"); requestData.set(7, "REVERSE");
						 */

						Logger.log("\n 1058 txnDataRequestList :" + txnDataRequestList, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						// utilityClass =
						// "com.api.remitGuru.component.util.DisbursementPartnerAPIIntegration";
						// utilityMethod = "createNeoMoneyTransaction";

						// Class c = Class.forName("p1.CallingClass");
						Object callClsObj = Class.forName(utilityClass).newInstance();

						// System.out.println("c : "+c);
						Logger.log("callClsObj :" + callClsObj, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						Method methodObj = callClsObj.getClass().getDeclaredMethod(utilityMethod, ArrayList.class);

						Logger.log("methodObj :" + methodObj, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						// System.out.println("c : "+m.getReturnType());
						alMthdResp = (ArrayList) methodObj.invoke(callClsObj, txnDataRequestList);

						Logger.log("alMthdResp :" + alMthdResp, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						// System.out.println("output : "+name);

					} catch (ClassNotFoundException e) {
						// TODO Auto-generated catch block
						Logger.log("In ClassNotFoundException Exception :" + e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					} catch (NoSuchMethodException e) {
						// TODO Auto-generated catch block
						Logger.log("In NoSuchMethodException Exception :" + e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					} catch (SecurityException e) {
						// TODO Auto-generated catch block
						Logger.log("In SecurityException Exception :" + e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					} catch (IllegalAccessException e) {
						// TODO Auto-generated catch block
						Logger.log("In IllegalAccessException Exception :" + e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					} catch (IllegalArgumentException e) {
						// TODO Auto-generated catch block
						Logger.log("In IllegalArgumentException Exception :" + e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					} catch (InvocationTargetException e) {
						// TODO Auto-generated catch block
						Logger.log("In InvocationTargetException Exception :" + e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					} catch (InstantiationException e) {
						// TODO Auto-generated catch block
						Logger.log("In InstantiationException Exception :" + e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					}
					/** END - Code to call txn component **/

					if (alMthdResp != null && alMthdResp.size() > 0) {
						Logger.log("****before getting parameters", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						// [S, TXN Successfully Authorized, 0, 629402, TXN Successfully Authorized,
						// AAE00014780458]

						boolean allowTxnProceed = false;

						String responseStatus = alMthdResp.get(0) == null ? "" : (String) alMthdResp.get(0);
						String responseMsg = alMthdResp.get(1) == null ? "" : (String) alMthdResp.get(1);
						String responsecode = alMthdResp.get(2) == null ? "" : (String) alMthdResp.get(2);
						String responsedata = alMthdResp.get(4) == null ? "" : (String) alMthdResp.get(4);
						String transactionTokenNo = alMthdResp.get(5) == null ? "" : (String) alMthdResp.get(5);
						String disbRefNO = alMthdResp.get(6) == null ? "" : (String) alMthdResp.get(6);
						
						
						Logger.log("****responsecode : "+responsecode+" :: responseMsg : "+responseMsg+" :: responseMsg :"+responseMsg, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					

						enquiryStatusCode = "," + enquiryStatusCode + ",";
						exceptionErrorCodes = "," + exceptionErrorCodes + ",";
						successAllowedMsgs = "," + successAllowedMsgs.trim() + ",";
						retryDeniedErrorCodes = "," + retryDeniedErrorCodes + ",";
						
						Logger.log("****successCode : "+successCode+" :: successAllowedMsgs : "+successAllowedMsgs+" :: isEnquiryRequired :"+isEnquiryRequired, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						Logger.log("****Condition1 : "+("N".equals(isEnquiryRequired))+" :: condition2 : "+(("," + successCode + ",").indexOf("," + responsecode + ",") >= 0)+" :: condition3 :"+((successAllowedMsgs != null && !"".equals(successAllowedMsgs) && successAllowedMsgs.toUpperCase().indexOf("," + responseMsg.toUpperCase() + ",") >= 0)), "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						String processingStatusBasedOnApiResponse = "";

						// Need to move txns to 203-money delivered
						if ("S".equals(responseStatus)&& "N".equals(isEnquiryRequired) && !responsecode.isEmpty() && (("," + successCode + ",").indexOf("," + responsecode + ",") >= 0)) {
							if (successAllowedMsgs != null && !"".equals(successAllowedMsgs) && successAllowedMsgs.toUpperCase().indexOf("," + responseMsg.toUpperCase() + ",") >= 0) {
								allowTxnProceed = true;
							}

							if (successAllowedMsgs == null || "".equals(successAllowedMsgs) || ",,".equals(successAllowedMsgs)) {
								allowTxnProceed = true;
							}
						}

						if (allowTxnProceed) {
							int updateResult = txnQryCntrl.updateTransactionStatus(rgtn, groupId, "101", "202", "-7", disbRefNO);
						}

						Logger.log("****allowTxnProceed : "+allowTxnProceed, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						
					}
				}
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in 00 processDisbursementAtTxnBooking", "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", e, Logger.CRITICAL,groupId);
		}
		return null;
	}
	
	public ArrayList getTransactionDisbComponentDtls(String groupId, String rgtn, String apiType)
	{
		
		//processingPartner = strBankId;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    ");
		query.append(" 	g.utilityClass,						    	");//0
		query.append(" 	g.utilityMethod,					    	");//1
		query.append(" 	g.successCode,						    	");//2
		query.append(" 	g.successAllowedMsgs,				    	");//3
		query.append(" 	g.retryAllowedErrorCodes,			    	");//4
		query.append(" 	g.retryAllowedErrorMsgs,			    	");//5
		query.append(" 	g.retryDeniedErrorCodes,			    	");//6
		query.append(" 	g.cancelledErrMsgs,					    	");//7
		query.append(" 	b.quoteId,					    			");//8
		query.append("  g.isEnquiryRequired,						");//9
		query.append("  b.recvAgencyId								");//10
		query.append(" FROM 									    ");
		query.append(" 	GroupDisbPartIntegrationDtls g,	");
		query.append(" 	Transactions b						");
		query.append(" WHERE 									    ");
		query.append(" 	g.groupId = ?       	");
		query.append(" AND   g.isActive = 'Y'                         	");
		query.append(" AND   g.apiType = ?	");
		query.append(" AND b.rgtn = ?	");
		query.append(" AND g.groupId = b.sendGroupId	");
		query.append(" AND b.recvAgencyId = g.payoutProcessingPartner ");

		params.add(groupId); //
		paramTypes.add(0);
		
		params.add(apiType); //
		paramTypes.add(0);

		params.add(rgtn); //
		paramTypes.add(0);
		
		//if(!"".equals(strBankId)){	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(" ******************** getTransactionDisbComponentDtls selQry: " + query + "\n params : " + params + "\n result : " + result.size(), "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in 00 getTransactionDisbComponentDtls", "DisbPartnerServicesDomain.java", "DisbPartnerServicesDomain", t, Logger.CRITICAL,groupId);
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
