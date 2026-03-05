package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.component.domain.GroupCurrencyRate;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class DisbursementPartnerProcessingDaemon {

	String callerFileName = "DisbursementPartnerProcessingDaemon.java";
	String logFileName = "DisbursementPartnerProcessingDaemon";
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

	private static String parseDateStrict(String inputDate) {
	    if (inputDate == null || inputDate.trim().isEmpty()) {
	        return "";
	    }
	    String[] formats = {"yyyy-MM-dd", "yyyy-dd-MM", "dd-MM-yyyy", "dd/MM/yyyy"};
	    
	    for (String format : formats) {
	        try {
	            SimpleDateFormat sdf = new SimpleDateFormat(format);
	            sdf.setLenient(false);
	            Date date = sdf.parse(inputDate);
	            return new SimpleDateFormat("yyyy-MM-dd").format(date);
	        } catch (ParseException e) {
	        }
	    }
	    return "";
	}

	
	private int updateTransactionSubStatus(List<String> updData) {

			ArrayList<String> quries = new ArrayList<>();
			ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
			ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer updQry = new StringBuffer();
			int updateResult = -1;
			String currentdatetime = SQLRepository.getCurrentDatetime((String) updData.get(0));
			

			try {
				updQry.append("UPDATE TransactionStatusDetails SET subStatusCode=?, statusRemarks=?, updatedBy='-7', updatedDate=GETDATE() WHERE rgtn=? and statusCode='202' ");// 2

				params = new ArrayList<>();
				paramTypes = new ArrayList<>();

				if (!updData.get(2).isEmpty()) {
					params.add(updData.get(2));
					paramTypes.add(0);// subStatusCode
				}

				if (!updData.get(3).isEmpty()) {
					params.add(updData.get(3));
					paramTypes.add(0);// remakrs
				}

				if (!updData.get(1).isEmpty()) {
					params.add(updData.get(1));
					paramTypes.add(0);// rgtn
				}


				quries.add(updQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				Logger.log("in updateTransactionSubStatus quries :"+quries + " :: paramsList :"+paramsList, "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", null, Logger.INFO, updData.get(0));

				updateResult = repository.executeBatch(quries, paramsList, paramTypesList, updData.get(0));

			} catch (Throwable t) {
				Logger.log("Error in updateTransactionSubStatus", "DisbusementProcessingDaemon.java", "DisbusementProcessingDaemon", t, Logger.CRITICAL, updData.get(0));
				updateResult = -1;
			}

			return updateResult;
		}
	
	public String callDisbursementPartnerIntegration(String groupId, String rgtn, String recvAgencyId, String disbProcId)
	{
		Logger.log("****in callDisbursementPartnerIntegration :groupId : "+groupId+" for RGTN :"+rgtn+" :: recvAgencyId :"+recvAgencyId, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

		String recvCountryCode = "", recvCurrencyCode = "", apiType = "CREATE_TXN", requestSendDate = "", partReqRefNoUiid = "";
		ArrayList alMthdResp = null;
				
		ArrayList disbIntgData = new ArrayList();
		ArrayList reqAlDtls = new ArrayList();
		AlfaNowPartnerDisbProcessingDaemon dsp = new AlfaNowPartnerDisbProcessingDaemon();		

		try
		{
			String isProceedWithCurrentRGTN = getProceedWithCurrentRGTNStatus(groupId, rgtn); //check currenct status of RGTN

			Logger.log(" After calling getProceedWithCurrentRGTNStatus:: isProceedWithCurrentRGTN :"+isProceedWithCurrentRGTN, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
			
			if("Yes".equals(isProceedWithCurrentRGTN)){
				try
				{
					try
					{
						reqAlDtls = getDisbPartRequestSendDate(groupId, rgtn);
					

						if(reqAlDtls != null && reqAlDtls.size()>0)
						{
							String[] rgtnData = (String[]) reqAlDtls.get(0);
							requestSendDate = rgtnData[1] == null ? "" : rgtnData[1];
							partReqRefNoUiid = rgtnData[2] == null ? "" : rgtnData[2];
						}
					}
					catch(Throwable t)
					{
						Logger.log("Issue in requestSendDate : "+rgtn, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}	

					int updateStatus = dsp.setTxnStatus(groupId, rgtn, "W", disbProcId); //Updating processing status to WIP
					
					Logger.log("122 before calling getDisbPartnerIntgDetails(): rgtn : " + rgtn + " updateStatus " + updateStatus + ":" , "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					if(updateStatus > 0) {
						disbIntgData  = getDisbPartnerIntgDetails(groupId, recvAgencyId, apiType, recvCountryCode, recvCurrencyCode);
					}
					Logger.log("****after calling getDisbPartnerIntgDetails(): rgtn : " + rgtn + " disbIntgData :" + disbIntgData + ":", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
				}
				catch(Throwable t)
				{	
					Logger.log("Error in getDisbPartnerIntgDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
				}
			}
		}
		catch(Throwable t)
		{	
			Logger.log("Error in getDisbPartnerIntgDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}

		//*** CODE START For the Disbursement processing **//
		if(disbIntgData != null && disbIntgData.size() > 0 )
		{
			String Id = "", intgid = "", payoutProcessingPartner = "", payoutProcessingBranch = "", securityKey = "", token = "", isEnquiryRequired = "", enquiryDurationInMins = "", successCode = "", retryAllowedErrorCodes = "", retryDeniedErrorCodes = "", isRetryRequestUpdateAllowed = "", utilityClass = "", utilityMethod = "", isOccupationMappingAvailable = "", isSourceOfFundMappingAvailable = "", isRelationshipMappingAvailable = "", isPurposeMappingAvailable = "", uniqueField1 = "", uniqueField2 = "", uniqueField3 = "", uniqueField4 = "", uniqueField5 = "", isDisbPartBankNetwrkMappingAvlb = "";

			boolean cancelTxn = false;
			boolean allowTxnProceed = false;

			String occupationMapCode = "", relationshipMapCode = "", sourceoffundMapCode = "", purposeMapcode = "", disbBankMapCode = "", bankMICRMappingCode = "", strRecvBankSubCode = "";
			String occupation = "", enquiryStatusCode = "", exceptionErrorCodes = "", senderProfessionId ="", walletMapCode = "", walletMapServiceCode = "", recvAgencyLiveRate = ""; 
			String recvExpiryDate = "", recvIssueDate = "", cashPickUpPin = "", successAllowedMsgs = "", cancelledErrMsgs = "", recvIdIssueCountryISOCode = "", recvIdIssueCountryCode = "";
			String transactionReferenceNo = "";
			String ccPurposeDesc = "";

			//for(int i=0; i < disbIntgData.size() ; i++)
			if(disbIntgData != null && disbIntgData.size() > 0)
			{
				String temp[] = (String[])disbIntgData.get(0);

				Id = temp[0];
				//groupId = temp[1];
				intgid = temp[2];
				apiType = temp[3];
				payoutProcessingPartner = recvAgencyId; //temp[4];
				payoutProcessingBranch = temp[5];
				recvCountryCode = temp[6];
				recvCurrencyCode = temp[7];
				securityKey = temp[8];
				token = temp[9];
				isEnquiryRequired = temp[10];
				enquiryDurationInMins = temp[11];
				successCode = temp[12];
				retryAllowedErrorCodes = temp[13];
				retryDeniedErrorCodes = temp[14];
				isRetryRequestUpdateAllowed = temp[15];
				utilityClass = temp[16];
				utilityMethod = temp[17];
				isOccupationMappingAvailable = temp[18];
				isSourceOfFundMappingAvailable = temp[19];
				isRelationshipMappingAvailable = temp[20];
				isPurposeMappingAvailable = temp[21];		
				isDisbPartBankNetwrkMappingAvlb = temp[27];
				enquiryStatusCode = temp[28];
				exceptionErrorCodes = temp[1];
				successAllowedMsgs		= temp[29] == null ? "" : temp[29];
				cancelledErrMsgs		= temp[30] == null ? "" : temp[30];
				transactionReferenceNo = "";

				Logger.log("****isDisbPartBankNetwrkMappingAvlb : "+isDisbPartBankNetwrkMappingAvlb+" :: isEnquiryRequired :"+isEnquiryRequired+" - enquiryStatusCode :"+enquiryStatusCode+":: utilityClass :"+utilityClass+" :: utilityMethod :"+utilityMethod, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

				/*uniqueField1 = temp[22];
				uniqueField2 = temp[23];
				uniqueField3 = temp[24];
				uniqueField4 = temp[25];
				uniqueField5 = temp[26];*/

				
				com.api.remitGuru.web.controller.TransactionQueriesController txnQueryCntrl = new com.api.remitGuru.web.controller.TransactionQueriesController();
				com.api.remitGuru.web.controller.RGUserController rgUsrCntrl = new com.api.remitGuru.web.controller.RGUserController();
				com.api.remitGuru.web.controller.ReceiverController receiverCntrl = new com.api.remitGuru.web.controller.ReceiverController();
				com.api.remitGuru.web.controller.CountryController cntCntrl = new com.api.remitGuru.web.controller.CountryController();

				ArrayList<String[]> txnDtlData = new ArrayList<String[]>();

				ArrayList alCntry = new ArrayList();
				EncryptionDecryption2 encDec = null;
							

				try
				{
					encDec = EncryptionDecryption2.getEncryptionDecryption();
				}
				catch(Throwable t)
				{}						
				
				String strRelationshipId = "", strOccupation = "", strSrcFund = "", strDCBankCode = "",recvBankId = "";
				String receiverFirstName = "", receiverMiddleName = "", receiverLastName = "", receiverAddress = "" , senderPlaceOfBirth= "" , receiverContactNumber = "", receiverCity = "", receiverCountry = "", recvCityName = "";
				String receiverBankCity = "", receiverPincode = "", receiverEmail = "", receiverDOB = "", recvCntryISOCode = "", sendCntryISOCode = "", sendNationalityISOCode = "", senderIdIssueCntrISOCode = "", senderIdIssueCountryCode = "", senderIdIssueCountryName = "", sendCntryName = "", recvNationality = "", receiverBankState = "",
						receiverGender = "", senderPlaceOfBirthCntCode = "", recvNationalityCountryName = "" 
						, senderPlaceOfBirthIsoCode = "", recvNationalityIsoCode = "", senderPlaceOfBirthFullName = "";

				try
				{
					Logger.log("****before calling getTransactionDetails() groupId :"+groupId+" :: rgtn - "+rgtn, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					txnDtlData  = txnQueryCntrl.getTransactionDetails(groupId, "", rgtn);

					Logger.log("****after calling getTransactionDetails() groupId :"+groupId+" :: rgtn - "+rgtn+" :: txnDtlData - "+txnDtlData, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
				}
				catch(Throwable t)
				{	
					Logger.log("Error in getTransactionDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
				}			
			
				if(txnDtlData != null && txnDtlData.size() > 0)
				{
					String [] temptxn	= (String []) txnDtlData.get(0);

					String [] tempSndrDtls = null;

					ArrayList senderDtls = new ArrayList();
					ArrayList senderDocDtls = new ArrayList();

					payoutProcessingPartner = recvAgencyId; //temptxn[188];
					strRelationshipId = temptxn[189];
					strSrcFund = temptxn[81];

					try
					{
						senderDtls = rgUsrCntrl.getSenderDetails(groupId, "", temptxn[53]);
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getTransactionDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}

					if(senderDtls != null && senderDtls.size() > 0)
					{
						tempSndrDtls	= (String []) senderDtls.get(0);
												
						strOccupation = tempSndrDtls[86] == null ? "" : tempSndrDtls[86].trim();
						senderPlaceOfBirth   = tempSndrDtls[69] == null ? "" : tempSndrDtls[69];

						//if("".equalsIgnoreCase(strOccupation)) {
						//	strOccupation = tempSndrDtls[92] == null ? "" : tempSndrDtls[92].trim();	 //in case if sender occupation is blank then assign value of sender.profession				
						//}
						Logger.log("\n 229 strOccupation : " + strOccupation+ " tempSndrDtls[86] : " + tempSndrDtls[86] + " tempSndrDtls[92 ]: " + tempSndrDtls[92] + " temptxn[53]: " + temptxn[53] +" tempSndrDtls[81] nationality:- " + tempSndrDtls[81], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						//strSrcFund = tempSndrDtls[91];
						//strDCBankCode = tempSndrDtls[86];
						//strDCBankCode = tempSndrDtls[86];
					}
					
					Logger.log("\n\n 230 groupId :"+groupId+" :: rgtn - "+rgtn+"\n\n temptxn : "+temptxn + " \n\n tempSndrDtls:"+ tempSndrDtls, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					ArrayList countryDtls = new ArrayList();
					ArrayList countryDtls1 = new ArrayList();
					ArrayList countryDtls2 = new ArrayList();
					ArrayList countryDtls3 = new ArrayList();
					ArrayList countryDtls4 = new ArrayList();
					ArrayList countryDtls6 = new ArrayList();
					ArrayList countryDtls7 = new ArrayList();

					try
					{
						countryDtls = cntCntrl.getCountryDetails(temptxn[24], groupId);
						countryDtls1 = cntCntrl.getCountryDetails(temptxn[5], groupId);					
						countryDtls2 = cntCntrl.getCountryDetails(tempSndrDtls[111], groupId);					
						countryDtls3 = cntCntrl.getCountryDetails(temptxn[190], groupId);
						countryDtls4 = cntCntrl.getAllCountryList(groupId,tempSndrDtls[69] == null ? "" :tempSndrDtls[69]);
						countryDtls6 = cntCntrl.getCountryDetails(tempSndrDtls[69] == null ? "" :tempSndrDtls[69], groupId);
						countryDtls7 = cntCntrl.getAllCountryList(groupId,temptxn[151] == null ? "" :temptxn[151]);
											
						Logger.log("RecvCountrycode :"+temptxn[24]+" :: sendercountrycode :"+temptxn[5]+" :: Sender nationality :"+tempSndrDtls[49], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getCountryDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}
					
					if(countryDtls7 != null && countryDtls7.size() > 0)
					{
						String[] tmpRecvNationalityCntyData	= (String []) countryDtls7.get(0);		
						recvNationalityIsoCode = tmpRecvNationalityCntyData[6];
					}
					
					if(countryDtls6 != null && countryDtls6.size() > 0)
					{
						String[] tmpSendPlaceOfbirth	= (String []) countryDtls6.get(0);		
						senderPlaceOfBirthIsoCode = tmpSendPlaceOfbirth[2];
						senderPlaceOfBirthFullName = tmpSendPlaceOfbirth[1];
					}
					
					if(countryDtls4 != null && countryDtls4.size() > 0)
					{
						String[] tmpRecvCntryDtls	= (String []) countryDtls4.get(0);

						senderPlaceOfBirthCntCode = tmpRecvCntryDtls[0];
					//	senderPlaceOfBirthIsoCode = tmpRecvCntryDtls[6];
					}

					if(countryDtls != null && countryDtls.size() > 0)
					{
						String[] tmpRecvCntryDtls	= (String []) countryDtls.get(0);

						recvCntryISOCode = tmpRecvCntryDtls[2];
					}
					if(countryDtls1 != null && countryDtls1.size() > 0)
					{
						String[] tmpSndCntryDtls	= (String []) countryDtls1.get(0);

						sendCntryISOCode = tmpSndCntryDtls[2];
						sendCntryName = tmpSndCntryDtls[1];
					}
					if(countryDtls2 != null && countryDtls2.size() > 0)
					{
						String[] tmpSndCntryDtls	= (String []) countryDtls2.get(0);

						sendNationalityISOCode = tmpSndCntryDtls[2];
					}

					if(countryDtls3 != null && countryDtls3.size() > 0)
					{
						String[] tmpSndCntryDtls = (String []) countryDtls3.get(0);

						senderIdIssueCntrISOCode = tmpSndCntryDtls[2];
						senderIdIssueCountryName = tmpSndCntryDtls[1];
						senderIdIssueCountryCode = tmpSndCntryDtls[0];
					}

					ArrayList recvData   = new ArrayList<>();
					ArrayList resultData = new ArrayList<>();
					String recvCountryISOCode = "" ,recvCustomerType = "", recvState = "", senderIdType = "", recvDocNumber = "", recvDocType = "", recvDocName = "" ;
					String recvDocIssueDate = "", recvDocExpriyDate = "", recvDocIdType = "", recvStateName = "", recvMobileNo = "", recvStateCode1 = "";
					try
					{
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
						recvCityName = tempr[65]== null ? "" : tempr[65];
						recvMobileNo = tempr[19]== null ? "" : tempr[19];
						//recvDocType = tempr[32]== null ? "" : tempr[32];
						//recvDocNumber = tempr[33]== null ? "" : tempr[33];
						recvDocType = (temptxn[213] == null || temptxn[213].isEmpty()) ? tempr[32] : temptxn[213];
						recvDocNumber = (temptxn[214] == null || temptxn[214].isEmpty()) ? tempr[33] : temptxn[214];
						recvNationality = tempr[35]== null ? "" : tempr[35];
						
						Logger.log("\n 306 Receiver details : "+tempr + " recvNationality: " + recvNationality + " receiverDOB: " + receiverDOB, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					}

					try
					{
						ArrayList alStateDtls = new ArrayList();

						alStateDtls = cntCntrl.getStateCodeDetails(receiverCountry, recvState, groupId);

						if(alStateDtls != null && alStateDtls.size() > 0)
						{
							String [] tempr1	= (String [])alStateDtls.get(0);							
							recvStateName	= tempr1[1]== null ? "" : tempr1[1];
							recvStateCode1	= tempr1[5]== null ? "" : tempr1[5];
						}
					}
					catch (Throwable e)
					{
						Logger.log("\n Error in getting receiver state details : recvState :"+recvState + " receiverCountry: " + receiverCountry, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL, groupId);
					}					

					Logger.log("txnrefno : "+temptxn[35]+" receiverCity : "+receiverCity+" recvState :"+recvState+" recvDocNumber : "+recvDocNumber+" :: recvDocIdType : "+recvDocIdType, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					ArrayList countryDtls41 = new ArrayList();
					ArrayList countryDtls5 = new ArrayList();
					ArrayList countryDtls8 = new ArrayList();
					ArrayList alRecvDocListData = new ArrayList();
					
					String disbBankBranchMpCode = "", isAnyWherePayout = "";
					String receiverCityCode1 = "";
					String recvBranchRemarks = "", recvAgencyBranchName ="", recvAgencyBranchCity = "", recvAgencyBranchState = "", recvAgencyBranchAddress = "", recvBranchId = "";

					
					try
					{
						/* commenting this code as data we are getting from receiver uniqueidentifertype & value.
						alRecvDocListData = receiverCntrl.getRecvUploadDocumentDetails(groupId,temptxn[53],"",temptxn[10]);

						Logger.log("Getting receiver doc details  : "+alRecvDocListData+" :: for :"+temptxn[53]+" :: temptxn[10] - "+temptxn[10], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						if(alRecvDocListData != null && alRecvDocListData.size() > 0)
						{
							String[] tmpRecvDocDtls	= (String []) alRecvDocListData.get(0);

							Logger.log("Getting receiver doc details  : tmpRecvDocDtls - "+tmpRecvDocDtls, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

							recvDocNumber = tmpRecvDocDtls[16] == null ? "" : tmpRecvDocDtls[16];
							recvDocType = tmpRecvDocDtls[3] == null ? "" : tmpRecvDocDtls[3];
							recvDocName = tmpRecvDocDtls[15] == null ? "" : tmpRecvDocDtls[15];
							recvDocIssueDate = tmpRecvDocDtls[17] == null ? "" : tmpRecvDocDtls[17];
							recvDocExpriyDate = tmpRecvDocDtls[18] == null ? "" : tmpRecvDocDtls[18];

							Logger.log("For getting receiver doc mapping  payoutProcessingPartner : "+payoutProcessingPartner+" : recvDocType - "+recvDocType, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
							
							
						}*/

						recvDocIdType = getTxnDocMasterMappingData(groupId, payoutProcessingPartner, recvDocType, "RECV"); 

						Logger.log("recvDocIdType : "+recvDocIdType+" :: recvDocIdType : "+recvDocIdType, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getting receiver document details ", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}

					Logger.log("txnrefno : "+temptxn[35]+" 00************************ ", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					
					ArrayList getRateForRateGivingAgent = new ArrayList();
					String rateGivAgentRate = "", settlementAmountStr = "";
					BigDecimal settlementAmount = BigDecimal.ZERO;
					BigDecimal rate = BigDecimal.ZERO;
					BigDecimal recvAmount = new BigDecimal(temptxn[23] == null ? "0" : temptxn[23]);

					try {
					    GroupCurrencyRate grpCurrRate = new GroupCurrencyRate();
					    getRateForRateGivingAgent = grpCurrRate.getUSDReceiveExchangeRate(groupId, rgtn, "PAYCONFIRM");
					} catch (Exception e) {
					    Logger.log("Error in calling getUSDReceiveExchangeRate for rgtn :" + rgtn, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL, groupId);
					}

					if (getRateForRateGivingAgent != null && getRateForRateGivingAgent.size() > 0) {
					    for (int y = 0; y < getRateForRateGivingAgent.size(); y++) {
					        String[] temp_new = (String[]) getRateForRateGivingAgent.get(y);

					        rateGivAgentRate = (temp_new[0] == null || temp_new[0].isEmpty()) ? (temp_new[1] == null ? "0" : temp_new[1]) : temp_new[0];
					        rate = new BigDecimal(rateGivAgentRate == null || rateGivAgentRate.isEmpty() ? "0" : rateGivAgentRate);
					        try {
					        
					            if (rate.compareTo(BigDecimal.ZERO) != 0) {
					            	settlementAmount = recvAmount.divide(rate, 4, RoundingMode.HALF_UP);
					            } else {
					            	settlementAmount = BigDecimal.ZERO;
					                settlementAmountStr = "0.00";
					            }
					            settlementAmountStr = settlementAmount.setScale(4, RoundingMode.HALF_UP).toPlainString();
					        } catch (NumberFormatException ne) {
					            Logger.log("Invalid numeric value while calculating settlementCurrency for rgtn :" + rgtn, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", ne, Logger.CRITICAL, groupId);
					            settlementAmount = BigDecimal.ZERO;
					        }
					    }
					} else {
					    Logger.log("Rate not defined", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}
					
					try
					{
						disbBankBranchMpCode = getTxnDisbBankBranchMap(groupId, rgtn, payoutProcessingPartner);				
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getTxnDisbBankBranchMap :"+t, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}

					Logger.log("txnrefno : "+temptxn[35]+" 111************************ "+"\n rateGivAgentRate :"+ rateGivAgentRate +"\n settlementCurrencyStr :"+settlementAmountStr + "\nrecvAmount : "+recvAmount +"\n rate :"+rate+"\n settlementCurrency :"+settlementAmount, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					
					try
					{
						recvAgencyLiveRate = getRecvAgencyLiveRate(groupId, temptxn[24], temptxn[25], payoutProcessingPartner);
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getRecvAgencyLiveRate :"+t, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}
					
					try
					{
						ArrayList recvRiskDtls = new ArrayList();
						Logger.log("\n Inside *** recvRiskDtls ***  sendUserId : "+temptxn[53]+ "\n Recvnickname :"+temptxn[10], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						recvRiskDtls = getReceiverRiskDtls(groupId, temptxn[53], temptxn[10], rgtn);
						
						/*if(recvRiskDtls!=null && recvRiskDtls.size()>0)
						{
							recvExpiryDate = (String) recvRiskDtls.get(0);
							recvIssueDate = (String) recvRiskDtls.get(1);;
						}*/

						if(recvRiskDtls != null && recvRiskDtls.size() > 0)
						{
							String[] tmpRecvRiskDtl	= (String []) recvRiskDtls.get(0);

							recvExpiryDate = tmpRecvRiskDtl[0];
							recvIssueDate = tmpRecvRiskDtl[1];
							recvIdIssueCountryCode = tmpRecvRiskDtl[2];
							recvIdIssueCountryISOCode = tmpRecvRiskDtl[3];
						}

						
						Logger.log("\n Inside *** recvRiskDtls ***  :RecvExpiryDate: "+recvExpiryDate+" \n RecvIssueDate: "+recvIssueDate, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
					}
					catch(Throwable t)
					{	
						Logger.log("Error in recvRiskDtls :"+t, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}
					
				/*	try
					{
						cashPickUpPin = getcashPickUpPin(groupId, temptxn[0]);
						Logger.log("\n Inside *** getcashPickUpPin ***  :cashPickUpPin: " + cashPickUpPin + " \n RGTN:- "+ temptxn[0], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getcashPickUpPin :"+t, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					} */

					try
					{
						ArrayList alBrnchDetails = new ArrayList();

						Logger.log("before calling getTxnRecvBranchDetails txnRefNo :"+temptxn[35], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						alBrnchDetails = getTxnRecvBranchDetails(groupId, temptxn[35]);

						if(alBrnchDetails != null && alBrnchDetails.size() > 0)
						{
							String[] tmpBrnchDtls	= (String []) alBrnchDetails.get(0);

							recvBranchRemarks = tmpBrnchDtls[0];
							recvAgencyBranchName = tmpBrnchDtls[1];
							recvAgencyBranchCity = tmpBrnchDtls[4];
							recvAgencyBranchState = tmpBrnchDtls[5];
							recvAgencyBranchAddress = tmpBrnchDtls[6];
							recvBranchId = tmpBrnchDtls[7];

						}
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getTxnRecvBranchDetails :"+t, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}
					
					String trangloBIssuerCode = "";
					Properties trangloBIssuerCodeProperties = new Properties();
					try
					{
						//AC-1771 Code to get Tranglo - BIssuerCode 
						String trangloBIssuerC = temptxn[24] + "~" + temptxn[25] + "~" + recvBranchId;
						Logger.log("498 trangloBIssuerCode trangloBIssuerC :"+ trangloBIssuerC, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						File trangloBIssuerCodePropFile = new File(Constants.configFilePath + "AlfaNowTrangloBranchCodeList.properties");
						trangloBIssuerCodeProperties.load(new FileInputStream(trangloBIssuerCodePropFile));
						trangloBIssuerCode 	= trangloBIssuerCodeProperties.getProperty(trangloBIssuerC);
						
						Logger.log("504 trangloBIssuerCode trangloBIssuerCode :"+ trangloBIssuerCode, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);						
					}
					catch(Throwable t)
					{	
						Logger.log("511 Error in trangloBIssuerCode :"+t, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}
					
					/** START : Code to get recv agency details **/
					
					try
					{
						ArrayList alAgnDtls = new ArrayList();
						ArrayList alAgnInputDtl = new ArrayList();
						
						alAgnInputDtl.add(groupId);
						alAgnInputDtl.add(payoutProcessingPartner);
						
						alAgnDtls = txnQueryCntrl.getAgencyDetails(alAgnInputDtl);
						
						if(alAgnDtls != null && alAgnDtls.size() > 0)
						{
							String tpAgnDt[] = (String[])alAgnDtls.get(0);
							
							isAnyWherePayout = tpAgnDt[4];
						}
					}
					catch(Exception e)
					{
						Logger.log("Error in getAgencyDetails :"+e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL, groupId);						
					}
					
					
					/** End : Code to get recv agency details **/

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

					

					try
					{
						countryDtls8 = cntCntrl.getCountryDetails(recvNationality, groupId);				
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getCountryDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}

					if(countryDtls8 != null && countryDtls8.size() > 0)
					{
						String[] tmpRecvCntryDtls	= (String []) countryDtls8.get(0);

						recvNationalityCountryName = tmpRecvCntryDtls[19];
						recvNationalityIsoCode =  tmpRecvCntryDtls[2];
						Logger.log("\n recvNationalityCountryName: "+ recvNationalityCountryName +
								" \n recvNationalityIsoCode :"+recvNationalityIsoCode, 
								"alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}
					
					try
					{
						countryDtls5 = cntCntrl.getCityDetails(receiverCountry, recvState, receiverCity, groupId);				
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getCountryDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}

					if(countryDtls5 != null && countryDtls5.size() > 0)
					{
						String[] tmpRecvCntryDtls	= (String []) countryDtls5.get(0);

						receiverCityCode1 = tmpRecvCntryDtls[2];
					}

					Logger.log("\n 414 sendNationalityISOCode :"+sendNationalityISOCode+" :: senderIdIssueCntrISOCode : "+senderIdIssueCntrISOCode + " senderIdIssueCountryCode: "+ senderIdIssueCountryCode + " senderIdIssueCountryName: "+ senderIdIssueCountryName +" - strOccupation : "+strOccupation+"\nstrSrcFund :"+strSrcFund+"\nstrRelationshipId :"+strRelationshipId+"\npurposecode :"+temptxn[189]+"\nrecvBankId :"+recvBankId+"\n receiverCityCode1 :" + receiverCityCode1, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					
					if(isOccupationMappingAvailable != null && "Y".equals(isOccupationMappingAvailable))
					{
						occupationMapCode = getTxnMappingData(groupId, payoutProcessingPartner, "GroupDisbPartnerOccupation", "occId", strOccupation, "dispPartOccupation",temptxn[24],temptxn[25]);

						occupationMapCode = (occupationMapCode == null || "".equals(occupationMapCode)) ? "02" : occupationMapCode;
					}
					
					if(isSourceOfFundMappingAvailable != null && "Y".equals(isSourceOfFundMappingAvailable))
					{
						sourceoffundMapCode = getTxnSOFMappingData(groupId, payoutProcessingPartner, "GroupDisbPartnerSourceOfFund", "sofId", strSrcFund, "dispPartSourceOfFund");
					}

					if(isRelationshipMappingAvailable != null && "Y".equals(isRelationshipMappingAvailable))
					{
						relationshipMapCode = getTxnRelationMappingData(groupId, payoutProcessingPartner, "GroupDisbPartnerRelationship", "relationId", strRelationshipId, "dispPartRelation");
					}

					//if(isRelationshipMappingAvailable != null && "Y".equals(isRelationshipMappingAvailable))
					//{
						String wallDlt[] = null;
						
						if(temptxn[184] != null && !"".equals(temptxn[184]))
						{
							wallDlt = temptxn[184].split("~");
							ArrayList alWlt = new ArrayList();

							Logger.log("wallDlt[0] : "+wallDlt[0], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

							alWlt = getTxnWalletMappingData(groupId, payoutProcessingPartner, wallDlt[0], temptxn[25]);

							if(alWlt != null && alWlt.size() > 0)
							{
								//ArrayList tmpWlt = (ArrayList)alWlt.get(0);
								walletMapCode			= (String) alWlt.get(0);
								walletMapServiceCode	= (String) alWlt.get(1);
							}
						}			
					//}

					if(isPurposeMappingAvailable != null && "Y".equals(isPurposeMappingAvailable))
					{
						ArrayList purposeData = new ArrayList<>();
						purposeData = getTxnPurposeMappingData(groupId, payoutProcessingPartner, "GroupUserPurposeMap", "purposeid", temptxn[43], "distinct correspondentPurCode", recvCustomerType, temptxn[24], temptxn[25], temptxn[5]);										
						
						if(purposeData != null && purposeData.size() > 0) {
							purposeMapcode = ((String[]) purposeData.get(0))[0];	
							ccPurposeDesc  = ((String[]) purposeData.get(0))[1];				
						}
					
					}
					
					if ("".equals(purposeMapcode) || isPurposeMappingAvailable == null)
					{
						purposeMapcode = temptxn[55];
					}

	Logger.log("Payment Details : "+temptxn[184]+" :: walletMapCode :"+walletMapCode+" :: walletMapServiceCode :"+walletMapServiceCode+":: before calling GroupBankNetworkMapping()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					if(isDisbPartBankNetwrkMappingAvlb != null && "Y".equals(isDisbPartBankNetwrkMappingAvlb))
					{
						Logger.log("isDisbPartBankNetwrkMappingAvlb : "+isDisbPartBankNetwrkMappingAvlb+"\nrecvBankId :"+recvBankId, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						disbBankMapCode = getTxnMappingData(groupId, payoutProcessingPartner, "GroupBankNetworkMapping", "bankId", recvBankId, "procPartnerBankCode", temptxn[24], temptxn[25]);
					}
					
					String senderTLDoctype 	= "",senderTLDocidnumber = "",senderTLIssuedate   = "",senderTLExpirydate  = "",senderTLIddocorigin = "",senderTLDocName     = "", senderTLIssuedate_yyyyddMM = "", senderTLExpirydate_yyyyddMM = "", senderIdIssueCntrISOCodeTL = "";
					String senderTLIssuedate_yyyyMMdd = "", senderTLExpirydate_yyyyMMdd = "", senderTLIssuedate_ddMMMyyyy = "", senderTLExpirydate_ddMMMyyyy = "",senderTLIddocoriginName = "" ;
					String sendCustomerTypeT = (tempSndrDtls[110] != null && tempSndrDtls[110] != "") ? tempSndrDtls[110] :""; //sendCustomerType
					try
					{ 						
						if("CORPORATE".equalsIgnoreCase(sendCustomerTypeT)) { 
							senderDocDtls = getSenderDocumentDetails(groupId, temptxn[35]);
						}
					}
					catch(Throwable t)
					{	
						Logger.log("Error in getTransactionDetails", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}

					if(senderDocDtls != null && senderDocDtls.size() > 0)
					{
						String [] tempSndrDocDtls = null;
						tempSndrDocDtls	= (String []) senderDocDtls.get(0); 
						senderTLDoctype 	= tempSndrDocDtls[0] == null ? "" : tempSndrDocDtls[0]; 
						senderTLDocidnumber = tempSndrDocDtls[1] == null ? "" : tempSndrDocDtls[1];
						senderTLIssuedate   = tempSndrDocDtls[2] == null ? "" : tempSndrDocDtls[2];
						senderTLExpirydate  = tempSndrDocDtls[3] == null ? "" : tempSndrDocDtls[3];
						senderTLIddocorigin = tempSndrDocDtls[4] == null ? "" : tempSndrDocDtls[4];
						senderTLDocName     = tempSndrDocDtls[5] == null ? "" : tempSndrDocDtls[5];
						senderTLIssuedate_yyyyddMM   = tempSndrDocDtls[6] == null ? "" : tempSndrDocDtls[6]; 
						senderTLExpirydate_yyyyddMM  = tempSndrDocDtls[7] == null ? "" : tempSndrDocDtls[7]; 
						senderIdIssueCntrISOCodeTL   = tempSndrDocDtls[8] == null ? "" : tempSndrDocDtls[8]; 
						senderTLIssuedate_yyyyMMdd   = tempSndrDocDtls[9] == null ? "" : tempSndrDocDtls[9]; 
						senderTLExpirydate_yyyyMMdd  = tempSndrDocDtls[10] == null ? "" : tempSndrDocDtls[10]; 
						senderTLIssuedate_ddMMMyyyy  = tempSndrDocDtls[11] == null ? "" : tempSndrDocDtls[11]; 
						senderTLExpirydate_ddMMMyyyy = tempSndrDocDtls[12] == null ? "" : tempSndrDocDtls[12]; 
						senderTLIddocoriginName 	 = tempSndrDocDtls[13] == null ? "" : tempSndrDocDtls[13]; 
						
						Logger.log("\n 558 senderTLDoctype : " + senderTLDoctype+ " senderTLDocidnumber : " + senderTLDocidnumber+ " senderTLIssuedate : " + senderTLIssuedate+ " senderTLExpirydate : " + senderTLExpirydate+ " senderTLIddocorigin : " + senderTLIddocorigin+ " senderTLDocName : " + senderTLDocName, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						 
					}

					try
					{		
						Logger.log("\n 534 Getting sender document details : txnefno :"+temptxn[141]+" payoutProcessingPartner :"+payoutProcessingPartner+" sendCustomerTypeT : " + sendCustomerTypeT+ " senderTLDocName : " + senderTLDocName+ " temptxn[141] : " + temptxn[141], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						senderIdType = getTxnDocMasterMappingData(groupId, payoutProcessingPartner, "CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLDocName : temptxn[141],"SEND"); 

						Logger.log("after getting sender document details : txnefno :"+temptxn[141]+" senderIdType :"+senderIdType, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						senderProfessionId = getTxnMappingData(groupId, payoutProcessingPartner, "GroupDisbPartnerProfession", "prfid", tempSndrDtls[92], "dispPartProffession",temptxn[24],temptxn[25]);
					}
					catch(Exception e)
					{
						//senderIdType = temptxn[141];
						senderProfessionId = tempSndrDtls[92];
					}
					
					try
					{
						ArrayList alDt1 = new ArrayList();

						//bankMICRMappingCode = getBankMICRFromTxn(groupId, temptxn[35]);
						alDt1 = getBankMICRFromTxn(groupId, temptxn[35]);

						if(alDt1 != null && alDt1.size() >  0)
						{
							String tmp[] = (String []) alDt1.get(0);
							bankMICRMappingCode = tmp[0];
							strRecvBankSubCode = tmp[1];
						}

						Logger.log("\n 496 txnrefno : "+temptxn[35]+" bankMICRMappingCode :"+bankMICRMappingCode, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}
					catch(Exception e)
					{
						Logger.log("\n 500 ERROR for  txnrefno : "+temptxn[35]+" bankMICRMappingCode :"+bankMICRMappingCode, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.INFO, groupId);
					}

					Logger.log("\n 491 senderIdType : "+senderIdType+" :: sender doc name : "+temptxn[141]+" :: occupationMapCode : "+occupationMapCode+"\nsourceoffundMapCode :"+sourceoffundMapCode+"\nrelationshipMapCode :"+relationshipMapCode+"\npurposeMapcode :"+purposeMapcode+"\ndisbBankMapCode :"+disbBankMapCode+"\n senderProfessionId :" + senderProfessionId, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);


					/****START : Code to get currency name ***/
					String sendCurrencyName = "";

					Logger.log("before caling getRecvCurrencyNameFromCurrencyCode :  sendcurrencycode :"+temptxn[6], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					try
					{					
						sendCurrencyName = getRecvCurrencyNameFromCurrencyCode(temptxn[6], groupId);						
					}
					catch(Exception e)
					{
						sendCurrencyName = "";
					}
					
					

					/****END : Code to get currency name ***/
					
					transactionReferenceNo = temptxn[35];
					
					/****START : Code to get token from table ***/
					String strtoken = "";

					Logger.log("before caling getTokenFromTable :  payoutProcessingPartner :"+temptxn[6], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					try
					{					
						strtoken = getTokenForDisbPartner(payoutProcessingPartner, groupId);						
					}
					catch(Exception e)
					{						
						Logger.log("Error in getting token from getTokenForDisbPartner()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL, groupId);

					}
					/****END : Code to get token from table ***/
					
					
					/**** START : ****/
					ArrayList alPayerDtl = new ArrayList();
					String bellmoneyPayerId = "", bellmoneyPayerBranchId = "";
					
					try
					{		
						Logger.log("Before calling method getBellmoneyPayerDetails()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						alPayerDtl = getBellmoneyPayerDetails(groupId, temptxn[24], temptxn[25], payoutProcessingPartner, temptxn[16]);
						
						if(alPayerDtl != null && alPayerDtl.size() >  0)
						{
							//String tmp[] = (String []) alPayerDtl.get(0);
							bellmoneyPayerId = (String)alPayerDtl.get(0);
							bellmoneyPayerBranchId = (String)alPayerDtl.get(1);
						}
						Logger.log("after calling method bellmoneyPayerId :"+bellmoneyPayerId+" :: bellmoneyPayerBranchId :"+bellmoneyPayerBranchId, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);						
					}
					catch(Exception e)
					{						
						Logger.log("Error in getting data from getBellmoneyPayerDetails()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL, groupId);

					}
					String economicActivity ="", currencyRate = "";
					if("CORPORATE".equalsIgnoreCase(sendCustomerTypeT)) {
						ArrayList<String[]> resultCompany = new ArrayList<String[]>();

						try
						{
							resultCompany  = rgUsrCntrl.getParentCompanyDetails(groupId,temptxn[53]);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getSenderDetails()  ", "API_User.java","UserEP", t, Logger.CRITICAL, groupId);
						}
						if(resultCompany != null && resultCompany.size() > 0)
						{	
							String [] temp1	= (String [])resultCompany.get(0);	
							 economicActivity =temp1[6] == null ? "" : temp1[6];
							 

						}
					}
					ArrayList respMap = new ArrayList();
					try
					{
						respMap = txnQueryCntrl.getRecvProcPartnerAgentRate(groupId,payoutProcessingPartner,temptxn[24],temptxn[25],temptxn[16]);
						if(respMap != null && respMap.size() > 0)
						{	
							String [] temp2	= (String [])respMap.get(0);	
							currencyRate =temp2[0] == null ? "" : temp2[0];
							 Logger.log("after calling method bellmoneyPayerId :"+currencyRate, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						}
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in processRejRefundTxnALN()  ", "alnPostDisbPartnerDaemon.java","alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
					}
					
					
					
					/**** END : ****/

					ArrayList<String> txnDataRequestList = new ArrayList();

					txnDataRequestList.add(groupId); // 0. Groupid
					txnDataRequestList.add(temptxn[0]); // 1. RGTN
					txnDataRequestList.add(temptxn[35]); // 2. agentTxnId - TxnRefno

					Logger.log("txnDataRequestList : "+txnDataRequestList +" temptxn[16] :"+temptxn[16], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					if("WL".equals(temptxn[16]) && !"".equals(temptxn[16]))
						txnDataRequestList.add(walletMapCode); // 3. locationId -- hardcoded
					else
						txnDataRequestList.add((disbBankMapCode==null || "".equals(disbBankMapCode))?"":disbBankMapCode); // 3. locationId -- hardcoded

					Logger.log("receiverAddress : "+receiverAddress+" - payment details name : "+temptxn[184], "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					try
					{
						txnDataRequestList.add(encDec.decryptString(temptxn[185])); // 4. senderFirstName firstName = encDec.decryptString(firstName);
						txnDataRequestList.add(encDec.decryptString(temptxn[186])); // 5. senderMiddleName
						txnDataRequestList.add(encDec.decryptString(temptxn[187])); // 6. senderLastName
					}
					catch(Throwable t)
					{}
					
					txnDataRequestList.add(tempSndrDtls[3]); // 7. senderGender
					//txnDataRequestList.add("Male"); // 7. senderGender -- hardcoded

					//txnDataRequestList.add("sendaddress"); // 8. senderAddress --hardcoded
					txnDataRequestList.add(tempSndrDtls[8]); // 8. senderAddress
					txnDataRequestList.add(tempSndrDtls[9]); // 9. senderCity
					txnDataRequestList.add(tempSndrDtls[10]); // 10. senderState
					txnDataRequestList.add(tempSndrDtls[11]); // 11. senderZipCode
					txnDataRequestList.add(sendCntryISOCode); // 12. senderCountry - ISO code
					txnDataRequestList.add(tempSndrDtls[7]); // 13. senderMobile
					
					//txnDataRequestList.add(tempSndrDtls[49]); // 14. senderNationality
					txnDataRequestList.add(sendNationalityISOCode); // 14. senderNationality - ISO Code
					
					//txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLDoctype : senderIdType); // 15. senderIdType
					txnDataRequestList.add(senderIdType); // 15. senderIdType
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLDocidnumber : temptxn[142]); // 16. senderIdNumber
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderIdIssueCntrISOCodeTL : senderIdIssueCntrISOCode); // 17. senderIdIssueCountry
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLIssuedate_yyyyddMM : temptxn[191] ); // 18. senderIdIssueDate -- yyyy-dd-mm
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLExpirydate_yyyyddMM : temptxn[192]); // 19. senderIdExpireDate -- yyyy-dd-mm
					txnDataRequestList.add(tempSndrDtls[4]); // 20. senderDateOfBirth
					
					//txnDataRequestList.add("05"); // 21. senderOccupation ---- hardcoded
					txnDataRequestList.add(occupationMapCode); // 21. senderOccupation

					txnDataRequestList.add(sourceoffundMapCode); // 22. senderSourceOfFund
					//txnDataRequestList.add("2"); // 22. senderSourceOfFund -- hardcoded

					txnDataRequestList.add(""); // 23. senderSecondaryIdType
					txnDataRequestList.add(""); // 24. senderSecondaryIdNumber
					try
					{
						txnDataRequestList.add(encDec.decryptString(tempSndrDtls[5])); // 25. senderEmail
					}
					catch(Throwable t)
					{
						txnDataRequestList.add(""); // 25. senderEmail
					}
					
					//txnDataRequestList.add("15"); // 26. senderBeneficiaryRelationship
					txnDataRequestList.add(relationshipMapCode); // 26. senderBeneficiaryRelationship
					
					//txnDataRequestList.add("11"); // 27. purposeOfRemittance -- hardcoded
					txnDataRequestList.add(purposeMapcode); // 27. purposeOfRemittance

					txnDataRequestList.add(receiverFirstName); // 28. receiverFirstName -- tempr[6]== null ? "" : tempr[6];
					txnDataRequestList.add(receiverMiddleName); // 29. receiverMiddleName -- tempr[7]== null ? "" : tempr[7]
					txnDataRequestList.add(receiverLastName); // 30. receiverLastName --tempr[8]== null ? "" : tempr[8]
					txnDataRequestList.add(receiverAddress); // 31. receiverAddress --tempr[11]== null ? "" : tempr[11]
					txnDataRequestList.add(receiverContactNumber); // 32. receiverContactNumber  --tempr[19]== null ? "" : tempr[19]
					txnDataRequestList.add(receiverCity); // 33. receiverCity  --tempr[14]== null ? "" : tempr[14]
					txnDataRequestList.add(recvCntryISOCode); // 34. receiverCountry --tempr[12]== null ? "" : tempr[12]
					txnDataRequestList.add((recvDocIdType == null || "".equals(recvDocIdType)) ? recvDocType : recvDocIdType); // 35. receiverIdType
					txnDataRequestList.add(recvDocNumber); // 36. receiverIdNumber				
					txnDataRequestList.add("C"); // 37. calcBy
					txnDataRequestList.add(temptxn[31]); // 38.transferAmount
					//txnDataRequestList.add(temptxn[23]); // 38. recvAmount from transactionstatusdetails asked by Govinda on 1st oct 25
					//txnDataRequestList.add("7292.88"); // 38. transferAmount
					//txnDataRequestList.add(temptxn[6]); // 39. remitCurrency
					txnDataRequestList.add(temptxn[25]); // 39. remitCurrency sending same as payoutCurrency -- hardcoded
					txnDataRequestList.add(temptxn[25]); // 40. payoutCurrency
					txnDataRequestList.add(temptxn[16]); // 41. paymentMode
				//	txnDataRequestList.add(temptxn[20]); // 42. bankName
					txnDataRequestList.add(temptxn[212]); // 42. bankName
					txnDataRequestList.add(temptxn[21]); // 43. bankBranchName
					txnDataRequestList.add(""); // 44. bankBranchCode 

					try
					{
						txnDataRequestList.add((temptxn[18] == null || "".equals(temptxn[18]) ? temptxn[73] : encDec.decryptString(temptxn[18]))); // 45. bankAccountNumber temptxn[73] - recvmicr / recvaccountnumber
					}
					catch(Throwable t)
					{}
					txnDataRequestList.add((temptxn[19] == null ? temptxn[19] : temptxn[19])); // 46. recvAccType
					txnDataRequestList.add("NEW"); // 47. txnRequestType -- NEW in case of sending first time / REPOST in case of exception queue
					txnDataRequestList.add(receiverBankCity); //48.  receiverBankCity
					txnDataRequestList.add(receiverPincode); //49. receiverPincode
					txnDataRequestList.add(receiverEmail); //50. receiverEmail
					txnDataRequestList.add(receiverDOB); //51. receiverDOB		
					txnDataRequestList.add(payoutProcessingPartner); //52. payoutProcessingPartner		
					txnDataRequestList.add(temptxn[25]); //53. payoutCurrency		
					txnDataRequestList.add(tempSndrDtls[110]); //54. sendCustomerType		
					txnDataRequestList.add(recvCustomerType); //55. recvCustomerType		
					txnDataRequestList.add(temptxn[31]); //56. payamount -- switched with the 55 index
					//txnDataRequestList.add(temptxn[23]); //56. payamount changed to recvAmount as asked by Govinda on 1st Oct 25 AC-1784
					txnDataRequestList.add(temptxn[10]); //57. recvnickname
					txnDataRequestList.add(temptxn[62]); //58. teller userid
					txnDataRequestList.add(recvState==null?"":recvState); //59. receiverState
					txnDataRequestList.add(temptxn[184]); //60. walletname  in format - Google Pay~63-5678912345
					txnDataRequestList.add(senderProfessionId); //61. profession 
					
					txnDataRequestList.add(temptxn[6]); //62.  sendCurrencyCode
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLIddocorigin : temptxn[190]); //63.  sender - iddocorigin					
					txnDataRequestList.add(tempSndrDtls[111]); //64. sender nationality
					txnDataRequestList.add(recvBankId); //65. recvBankId
					txnDataRequestList.add(""); //66.
					txnDataRequestList.add(""); //67.
					txnDataRequestList.add(""); //68.
					txnDataRequestList.add(""); //69.
					txnDataRequestList.add(""); //70.
					txnDataRequestList.add(""); //71.
					txnDataRequestList.add(""); //72.
					txnDataRequestList.add(""); //73.
					txnDataRequestList.add(""); //74.
					txnDataRequestList.add(""); //75.
					txnDataRequestList.add(""); //76.
					txnDataRequestList.add(""); //77.
					txnDataRequestList.add(""); //78.
					txnDataRequestList.add(temptxn[5]); //79. //sendcountrycode
					txnDataRequestList.add(temptxn[24]); //80. recvcountrycode
					txnDataRequestList.add(temptxn[193]); //81. bookingdate
					/* String BeneficiaryIFSC  = "";
					try
					{					
						BeneficiaryIFSC = getTxnBeneficiaryIFSCData(groupId, temptxn[35]); 
					}
					catch(Exception e)
					{
						Logger.log("\n error whle getTxnBeneficiaryIFSCData  :" , "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					} */
					
					/*String beneficiaryIFSC = "", destinationBranchCode = "";
					ArrayList<String[]> getBankBranchData = getTxnBeneficiaryIFSCData(groupId, temptxn[35]);
					if(getBankBranchData.size() > 0) {
						String bankBranchDetails[] = getBankBranchData.get(0);
						beneficiaryIFSC = bankBranchDetails[0];
						destinationBranchCode = bankBranchDetails[1];
					} */
					
					String beneficiaryIFSC = "", destinationBranchCode = "", routingNumber = "", swiftCode = "", sortCode = "";
					
					ArrayList<String[]> getBankBranchData = getTxnBeneficiaryIFSCData(groupId, temptxn[35]);
					
					if(getBankBranchData.size() > 0) {
						
						String bankBranchDetails[] = getBankBranchData.get(0);
						beneficiaryIFSC = bankBranchDetails[0];
						
						if(bankBranchDetails[1] != null && !bankBranchDetails[1].equals("")) {
							if(bankBranchDetails[1].toUpperCase().contains("BRANCH"))
								destinationBranchCode = bankBranchDetails[2];
							if(bankBranchDetails[1].toUpperCase().contains("ROUTING"))
								routingNumber = bankBranchDetails[2];
							if(bankBranchDetails[1].toUpperCase().contains("SWIFT"))
								swiftCode = bankBranchDetails[2];
							if(bankBranchDetails[1].toUpperCase().contains("SORT"))
								sortCode = bankBranchDetails[2];
						}
						
						if(bankBranchDetails[3] != null && !bankBranchDetails[3].equals("")) {
							if(bankBranchDetails[3].toUpperCase().contains("BRANCH"))
								destinationBranchCode = bankBranchDetails[4];
							if(bankBranchDetails[3].toUpperCase().contains("ROUTING"))
								routingNumber = bankBranchDetails[4];
							if(bankBranchDetails[3].toUpperCase().contains("SWIFT"))
								swiftCode = bankBranchDetails[4];
							if(bankBranchDetails[3].toUpperCase().contains("SORT"))
								sortCode = bankBranchDetails[4];
						}
						
						if(bankBranchDetails[5] != null && !bankBranchDetails[5].equals("")) {
							if(bankBranchDetails[5].toUpperCase().contains("BRANCH"))
								destinationBranchCode = bankBranchDetails[6];
							if(bankBranchDetails[5].toUpperCase().contains("ROUTING"))
								routingNumber = bankBranchDetails[6];
							if(bankBranchDetails[5].toUpperCase().contains("SWIFT"))
								swiftCode = bankBranchDetails[6];
							if(bankBranchDetails[5].toUpperCase().contains("SORT"))
								sortCode = bankBranchDetails[6];
						}
					}
					String destinationBranchCode_routingNumber_swiftCode_sortCode = "";
					if(destinationBranchCode != null && !destinationBranchCode.equals("")) {
						destinationBranchCode_routingNumber_swiftCode_sortCode = 	destinationBranchCode;					
					}else if(routingNumber != null && !routingNumber.equals("")) {
						destinationBranchCode_routingNumber_swiftCode_sortCode = 	routingNumber;					
					}else if(swiftCode != null && !swiftCode.equals("")) {
						destinationBranchCode_routingNumber_swiftCode_sortCode = 	swiftCode;					
					}else if(sortCode != null && !sortCode.equals("")) {
						destinationBranchCode_routingNumber_swiftCode_sortCode = 	sortCode;					
					}

					Logger.log("****** BANK DETAILS:  destinationBranchCode : "+destinationBranchCode+" : routingNumber : "+routingNumber+" : swiftCode :"+swiftCode+" :: sortCode "+sortCode, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					
					txnDataRequestList.add(""); //82. SIB SenderIFSC 			//Taking From propMap
					txnDataRequestList.add(""); //83. SIB SenderCustActType  	//Taking From propMap
					txnDataRequestList.add(""); //84. SIB RemitterAccNo			//Taking From propMap
					txnDataRequestList.add(""); //85. SIB RemitterAccName 	Remitter Account Name //Taking From propMap
					txnDataRequestList.add(beneficiaryIFSC == null ? "" : beneficiaryIFSC); //86. SIB Beneficiary IFSC 
					txnDataRequestList.add(""); //87.
					txnDataRequestList.add(""); //88.
					txnDataRequestList.add(""); //89.
					txnDataRequestList.add(temptxn[194]); 	//90. SIB bookingdate yyyyMMdd
					txnDataRequestList.add(""); 			//91. SIB // RemitterToBeneficiaryInfo1 For OtherTxn //NRE REMITTANCE
					txnDataRequestList.add(temptxn[195]); 	//92. //FORMAT(a.bookingDate,'MM-dd-yyyy')
					txnDataRequestList.add(temptxn[196]); 	//93. recvBankID/corrBankId
					txnDataRequestList.add(temptxn[197]); 	//94. KORI //recvCountry name
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLIssuedate_yyyyMMdd : temptxn[198]); 	// 95. senderIdIssueDate -- yyyy-MM-dd
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLExpirydate_yyyyMMdd : temptxn[199]); 	// 96. senderIdExpireDate -- yyyy-MM-dd
					txnDataRequestList.add(temptxn[200]); 	// 97. //FORMAT(GETDATE(), 'dd-MM-yyyy')	// 31-12-2024// HABIB
					txnDataRequestList.add(walletMapServiceCode); 	// 98. //Wallet service code mapped in mapping tool
					txnDataRequestList.add(destinationBranchCode); 	// 99. //Destination Branch Code
					//txnDataRequestList.add(temptxn[136] == null ? "" : temptxn[136]); // 100. Routing Number
					//txnDataRequestList.add(temptxn[196] == null ? "" : temptxn[196]); // 101. TempSwiftCode
					txnDataRequestList.add(temptxn[73] == null ? "" : temptxn[73]); 	// txnDataRequestList.add(routingNumber);  // 100. Routing Number
					txnDataRequestList.add(swiftCode); 	// 101. TempSwiftCode
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLIssuedate_ddMMMyyyy : (temptxn[201] == null ? "" : temptxn[201])); // 102. senderIdIssueDate - 11-JUL-2025
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLExpirydate_ddMMMyyyy: (temptxn[202] == null ? "" : temptxn[202])); // 103. senderIdExpireDate - 11-JUL-2025
					txnDataRequestList.add(sendCntryName); // 104. sender country name in full
					txnDataRequestList.add(temptxn[87] == null ? "" : temptxn[87]); // 105. sender currency amount
					txnDataRequestList.add(recvCityName); // 106. recvCityName
					txnDataRequestList.add(disbBankBranchMpCode); // 107. Disb Partner Bank Branch Map Code
					txnDataRequestList.add(recvNationality); // 108. 	recvNationality	
					txnDataRequestList.add(destinationBranchCode_routingNumber_swiftCode_sortCode); // 109. 	recvNatdestinationBranchCode_routingNumber_swiftCode_sortCodeionality	
					txnDataRequestList.add(receiverCountry); // 110 receiverCountry Code
					txnDataRequestList.add(receiverBankState); // 111 receiver bank state
					txnDataRequestList.add(receiverGender); // 112 receiver GENDER
					txnDataRequestList.add(recvStateName); // 113 receiver state NAME
					txnDataRequestList.add(receiverCityCode1); // 114 receiver CityCode1
					txnDataRequestList.add(tempSndrDtls[69] == null ? "" :tempSndrDtls[69]); // 115 sender placeOfBirth
					txnDataRequestList.add(temptxn[203] == null ? "" : temptxn[203]); //116  sender message
					txnDataRequestList.add(tempSndrDtls[36] == null ? "" : tempSndrDtls[36]); //117  sender.companyName [SHIFT]  
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLIddocoriginName :(senderIdIssueCountryName == null ? "" : senderIdIssueCountryName)); //118  sender identityIssuePlace [SHIFT]	
					txnDataRequestList.add(getFormatedDateIntoddMMyyyy(groupId,"CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLIssuedate_yyyyddMM : temptxn[191])); // 119. senderIdIssueDate -- dd/MM/yyyy [SHIFT]	
					txnDataRequestList.add(getFormatedDateIntoddMMyyyy(groupId,"CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLExpirydate_yyyyddMM : temptxn[192])); // 120. senderIdExpireDate -- dd/MM/yyyy [SHIFT]	
					txnDataRequestList.add(getFormatedDateIntoddMMyyyy2(groupId,tempSndrDtls[4])); // 121. senderDateOfBirth -- dd/MM/yyyy [SHIFT]	
					txnDataRequestList.add(getFormatedDateIntoddMMyyyy2(groupId,receiverDOB)); // 122. receiverDOB -- dd/MM/yyyy [SHIFT]
					txnDataRequestList.add(sortCode == null ? "" : sortCode); // 123. sortCode [SHIFT]
					txnDataRequestList.add(sendCurrencyName == null ? "" : sendCurrencyName); // 124. sending currency name
					txnDataRequestList.add(bankMICRMappingCode == null ? "" : bankMICRMappingCode); // 125. bankMICRMappingCode [SHIFT] - swiftCodeStartChar
					txnDataRequestList.add(temptxn[87] == null ? "" : temptxn[87]); // 126. Entered send amount in send currency
					txnDataRequestList.add(tempSndrDtls[117] == null ? "" : tempSndrDtls[117]); // 127. Sender citycode
					txnDataRequestList.add(tempSndrDtls[75] == null ? "" :  tempSndrDtls[75]); // 128. Sender u.CIF
					txnDataRequestList.add("CORPORATE".equalsIgnoreCase(sendCustomerTypeT) ? senderTLIddocorigin :senderIdIssueCountryCode); // 129 senderIdIssueCountryCode 2char
					txnDataRequestList.add(tempSndrDtls[105]); //130. sender PEP
					txnDataRequestList.add(senderPlaceOfBirthCntCode); //131. sender place of birth country code
					txnDataRequestList.add(strRecvBankSubCode); //132. recv bank sub code
					txnDataRequestList.add(recvBranchRemarks); //133. recv agent branch remarks
					txnDataRequestList.add(recvAgencyLiveRate); //134. recvAgencyLiveRate
					txnDataRequestList.add(recvIssueDate); //135. recv ID Issue date
					txnDataRequestList.add(recvExpiryDate); //136. recv ID expiry date
					txnDataRequestList.add(temptxn[206]); //137. recv cashPickUpPin 
					txnDataRequestList.add(temptxn[53]); //138. Sender UserId 
					txnDataRequestList.add(senderPlaceOfBirth); //139. Sender Place Of Birth (Country Name) 
					txnDataRequestList.add(strtoken); //140. Token
					txnDataRequestList.add((tempSndrDtls[48]==null || "".equals(tempSndrDtls[48])) ? (tempSndrDtls[49]):tempSndrDtls[48]); // 141. Sender Nationality country name
					txnDataRequestList.add(recvNationalityCountryName); // 142. Receiver Nationality country name

					txnDataRequestList.add(recvAgencyBranchName); // 143. Receiver Agency Branch Name
					txnDataRequestList.add(recvAgencyBranchCity); // 144. Receiver agency branch city
					txnDataRequestList.add(recvAgencyBranchState); // 145. Receiver agency branch State
					txnDataRequestList.add(isAnyWherePayout); // 146. Receive Agency / Processing Partner isAnyWherePayoutFlag
					txnDataRequestList.add(recvAgencyBranchAddress); // 147. Receiver agency branch address
					txnDataRequestList.add(bellmoneyPayerBranchId); // 148. bellmoney payer branch id
					txnDataRequestList.add(bellmoneyPayerId); // 149. bellmoney payer id
					txnDataRequestList.add(tempSndrDtls[81] == null ? "" : tempSndrDtls[81]); // 150. NEC Remitter nationality 
					
					txnDataRequestList.add(temptxn[208] == null ? "" : temptxn[208]); // 151. bookingDate in DD/MM/YYYY format	
					txnDataRequestList.add(temptxn[209] == null ? "" : temptxn[209]); // 152. Time in HH:MM:SS format
					txnDataRequestList.add(temptxn[210]); // 153. unix_timestamp
					txnDataRequestList.add(economicActivity); // 154. economicActivity in case of CORPORATE
					txnDataRequestList.add(tempSndrDtls[4] == null ? "" : parseDateStrict(tempSndrDtls[4])); // 155. senderDob parseDate
					txnDataRequestList.add(receiverDOB == null ? "" : parseDateStrict(receiverDOB)); // 156.  recvrDob parseDate
					txnDataRequestList.add(trangloBIssuerCode); // 157. trangloBIssuerCode
					txnDataRequestList.add(recvBranchId); // 158. recvBranchId
					txnDataRequestList.add(senderPlaceOfBirthIsoCode); // 159. senderPlaceOfBirthIsoCode
					txnDataRequestList.add(settlementAmountStr == null ? "" : settlementAmountStr); // 160. SendAmountInUSD
					txnDataRequestList.add(recvNationalityIsoCode == null ? "" : recvNationalityIsoCode); // 161. recvNationalityIsoCode
					txnDataRequestList.add(currencyRate == null ? "" : currencyRate); // 162. CurrecnyRate
					txnDataRequestList.add(senderPlaceOfBirthFullName == null ? "" : senderPlaceOfBirthFullName); // 163. sender PlaceOfBirth FullName
					txnDataRequestList.add(recvStateCode1 == null ? "" : recvStateCode1); // 164. recvStateCode1
					txnDataRequestList.add((tempSndrDtls[96]==null || "".equals(tempSndrDtls[96])) ? "" :tempSndrDtls[96]); // 165. recvStateCode1
					txnDataRequestList.add(ccPurposeDesc); // 166. CCpurposeDesc
					txnDataRequestList.add(temptxn[154]);	// 167. SendAgentName
					txnDataRequestList.add(temptxn[218]);	// 168. SendAgentCountryCode
					txnDataRequestList.add(recvIdIssueCountryISOCode);	// 169. Recv doc id issue country ISO code
					txnDataRequestList.add(requestSendDate);	// 170. Disb Request Send Date
					txnDataRequestList.add(partReqRefNoUiid);	// 171. partreqrefno from disbprocqueue table RBL (Uiid)
					txnDataRequestList.add(recvIdIssueCountryCode);	// 172. Recv doc id issue country code
					
 					/*try
					{
						alMthdResp = createNeoMoneyTransaction(txnDataRequestList);
					}
					catch(Exception e)
					{
						Logger.log("txnDataRequestList :"+txnDataRequestList, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}*/
	 
				try {
					Logger.log("\n 1058 START FOR TXNREFNO:"+ txnDataRequestList.get(2)+ ": RGTN: "+ txnDataRequestList.get(1) +":\n txnDataRequestList :"+txnDataRequestList, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					//utilityClass = "com.api.remitGuru.component.util.DisbursementPartnerAPIIntegration";
					//utilityMethod = "createNeoMoneyTransaction";

						//Class c = Class.forName("p1.CallingClass");
						Object callClsObj = Class.forName(utilityClass).newInstance();
						
						//System.out.println("c : "+c);
						Logger.log("callClsObj :"+callClsObj, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						Method methodObj = callClsObj.getClass().getDeclaredMethod(utilityMethod, ArrayList.class);

						Logger.log("methodObj :"+methodObj, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						//System.out.println("c : "+m.getReturnType());
						 alMthdResp = (ArrayList) methodObj.invoke(callClsObj, txnDataRequestList);

						 Logger.log("alMthdResp :"+alMthdResp, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						//System.out.println("output : "+name);
						
					} catch (ClassNotFoundException e) {
						// TODO Auto-generated catch block
						Logger.log("In ClassNotFoundException Exception :"+e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					}
					 catch (NoSuchMethodException e) {
						// TODO Auto-generated catch block
						Logger.log("In NoSuchMethodException Exception :"+e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					}
					catch (SecurityException e) {
						// TODO Auto-generated catch block
						Logger.log("In SecurityException Exception :"+e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					}
					catch (IllegalAccessException e) {
						// TODO Auto-generated catch block
						Logger.log("In IllegalAccessException Exception :"+e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					}
					catch (IllegalArgumentException e) {
						// TODO Auto-generated catch block
						Logger.log("In IllegalArgumentException Exception :"+e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					}
					catch (InvocationTargetException e) {
						// TODO Auto-generated catch block
						Logger.log("In InvocationTargetException Exception :"+e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					}
					catch (InstantiationException e) {
						// TODO Auto-generated catch block
						Logger.log("In InstantiationException Exception :"+e, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.ERROR, groupId);
					}					
				}
			}

			/****** START : Code to process the transaction status as per response ***/
		
		Logger.log("******* OUT After method invocation alMthdResp :"+alMthdResp, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
		
		/*alMthdResp.get(0);(apiStatus);
				alMthdResp.add(apiRespMsg);
				alMthdResp.add(commitTxnRespCode);
				commitRespDataList.add(commitTxnRespAgentSessionId);
				commitRespDataList.add(commitTxnRespMessage);
				commitRespDataList.add(commitTxnRespPinNumber);

				commitRespDataList.add(apiStatus);//0
				commitRespDataList.add(apiRespMsg);//1
				commitRespDataList.add(commitTxnRespCode);//2
				commitRespDataList.add(commitTxnRespAgentSessionId);//3
				commitRespDataList.add(commitTxnRespMessage);//4
				commitRespDataList.add(commitTxnRespPinNumber);//5
		/****** END : Code to process the transaction status as per response ***/

			try
			{	
				Logger.log("****kdfkdsfdsf check :"+(alMthdResp != null && alMthdResp.size() > 0), "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

				if(alMthdResp != null && alMthdResp.size() > 0)
				{
					Logger.log("****before getting parameters", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					//[S, TXN Successfully Authorized, 0, 629402, TXN Successfully Authorized, AAE00014780458]

					
					String responseStatus = alMthdResp.get(0) == null ? "" : (String)alMthdResp.get(0);					
					String responseMsg =  alMthdResp.get(1) == null ? "" : (String)alMthdResp.get(1);
					String responsecode = alMthdResp.get(2) == null ? "" : (String)alMthdResp.get(2);					
					String responsedata = alMthdResp.get(4) == null ? "" : (String)alMthdResp.get(4);
					String transactionTokenNo = alMthdResp.get(5) == null ? "" : (String)alMthdResp.get(5);
					String partReqRefNo = "";
					String reqRespResult = "";

					Logger.log("alMthdResp.size() : "+alMthdResp.size(), "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					
					if(alMthdResp.size() > 6) {
						Logger.log("2nd alMthdResp.size() : "+alMthdResp.size(), "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId); 
						try{
							Object valueAt6 = alMthdResp.get(6);
					        reqRespResult = String.valueOf(valueAt6);
						}
						catch(Exception e) {
							Logger.log("\n ERROR while retreive 6th element: "+e, "AlfaNowPartnerDisbProcessingDaemon.jsp", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL);
						}
						Logger.log("reqRespResult : "+reqRespResult, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}
					
					if(alMthdResp.size() > 7) {
						Logger.log("3rd alMthdResp.size() : "+alMthdResp.size(), "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					
						try{
							Object valueAt7 = alMthdResp.get(7);
							partReqRefNo = String.valueOf(valueAt7);
						}
						catch(Exception e) {
							Logger.log("\n ERROR while retreive 7th element: "+e, "AlfaNowPartnerDisbProcessingDaemon.jsp", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL);
						}
						Logger.log("partReqRefNo : "+partReqRefNo, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					}
						
					//responsecode = responsecode;
					enquiryStatusCode = ","+enquiryStatusCode+",";
					exceptionErrorCodes = ","+exceptionErrorCodes+",";
					successAllowedMsgs = ","+successAllowedMsgs.trim()+",";
					retryDeniedErrorCodes = ","+retryDeniedErrorCodes+",";

					String processingStatusBasedOnApiResponse = "";	

					Logger.log("responsecode :"+responsecode + ": \n responseStatus : " + responseStatus +": \n exceptionErrorCodes :"+exceptionErrorCodes+ ": \n retryDeniedErrorCodes : "+retryDeniedErrorCodes+": \n successCode : "+successCode+":\n successAllowedMsgs : "+successAllowedMsgs+": \n responseMsg :"+responseMsg  + ": \n enquiryStatusCode : " + enquiryStatusCode + ": \n cancelledErrMsgs : " + cancelledErrMsgs +
					"\n Exception queue condition1 : "+(exceptionErrorCodes.indexOf(","+responsecode+","))+ ": \n condition2 : "+("E".equals(responseStatus))+": \n condition3 :"+(!responsecode.isEmpty() && ((","+successCode+",").indexOf(","+responsecode+",") >= 0) )+": \n condition4 :"+(successAllowedMsgs != null && !"".equals(successAllowedMsgs) && successAllowedMsgs.toUpperCase().indexOf(","+responseMsg.toUpperCase()+",") >= 0)+"\n condition5 : "+(successAllowedMsgs == null || "".equals(successAllowedMsgs) || ",,".equals(successAllowedMsgs)) + ":\n isEnquiryRequired : "+ isEnquiryRequired, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

					//Need to move txns to 203-money delivered
					if ("N".equals(isEnquiryRequired) && !responsecode.isEmpty() && ((","+successCode+",").indexOf(","+responsecode+",") >= 0) )
					{						
						if(successAllowedMsgs != null && !"".equals(successAllowedMsgs) && successAllowedMsgs.toUpperCase().indexOf(","+responseMsg.toUpperCase()+",") >= 0)
						{
							allowTxnProceed = true;
						}
						
						if(successAllowedMsgs == null || "".equals(successAllowedMsgs) || ",,".equals(successAllowedMsgs))
						{							
							allowTxnProceed = true;							
						}					
					}

					Logger.log("allowTxnProceed :"+allowTxnProceed, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
					
					if(retryDeniedErrorCodes.indexOf(","+responsecode+",") >= 0) {
						cancelTxn = true;
						isEnquiryRequired = "N";
						Logger.log("\nIn disable retry option", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
					} else if(("E".equals(responseStatus) || exceptionErrorCodes.indexOf(","+responsecode+",") >= 0) 	 
								|| ( "F".equals(responseStatus)  && !allowTxnProceed && !cancelTxn) ) // AC-1942 If there is new response code which is not mapped then also park it in exceptionQ 
					{
						responseStatus = "E";

						Logger.log("\nIn exception queue checkc for rgtn :"+rgtn, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						//Capture in exception queue
						ArrayList expQueDtls = new ArrayList();

						expQueDtls.add(groupId); //0
						expQueDtls.add(reqRespResult); //1
						expQueDtls.add(rgtn); //2 rgtn
						expQueDtls.add(recvAgencyId); //3 payoutproc partner
						expQueDtls.add(responseStatus); //4
						expQueDtls.add("From Create_TXN"); //5 
						expQueDtls.add(responsecode);//6
						expQueDtls.add(responsedata); //7
						expQueDtls.add("-7"); //8

						try {
							int d = insertDisbPartTxnExceptionQueue(expQueDtls);
							Logger.log("\n 256 insertDisbPartTxnExceptionQueue expQueDtls :"+expQueDtls + "\n status d:" + d + ":", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						} catch (Exception e) {
							Logger.log("\n 257 Error while calling insertDisbPartTxnExceptionQueue for expQueDtls :" + expQueDtls, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", e, Logger.CRITICAL, groupId);
						}
					}
					

					if(!allowTxnProceed && ("".equals(isEnquiryRequired) || "Y".equals(isEnquiryRequired)))
					{			
						
						Logger.log("\n isEnquiryRequired :"+isEnquiryRequired+":\n responseStatus :"+ responseStatus + ":", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						if("E".equals(responseStatus))
							processingStatusBasedOnApiResponse = "E";
						else if("F".equals(responseStatus))
							processingStatusBasedOnApiResponse = "F";
						else if(("S".equals(responseStatus) && (enquiryStatusCode).indexOf(","+responsecode+",") >= 0) ||
							(retryAllowedErrorCodes.indexOf(","+responsecode+",") >= 0))
							processingStatusBasedOnApiResponse = "R";
						else
							processingStatusBasedOnApiResponse = "F";

						Logger.log("\n in processingStatusBasedOnApiResponse : "+processingStatusBasedOnApiResponse, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						// update transaction completed status
						List<String> data1 = new ArrayList<>();
						List<String> data = new ArrayList<>();

						data.add(groupId); //0
						data.add(rgtn); //1
						data.add(disbProcId); //2
						data.add(processingStatusBasedOnApiResponse); // processingStatus //3
						data.add(responsecode + "-" + responsedata); // remakrs //4
						data.add(transactionTokenNo); //5
						data.add(partReqRefNo); //6

						Logger.log("before calling updateProcessingQueueStatus data :  " + data, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						int status = dsp.updateProcessingQueueStatus(data);

						Logger.log("after calling updateProcessingQueueStatus status :  " + status, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

						
						if(processingStatusBasedOnApiResponse.equals("F"))
						{					
							data1.add(groupId);
							data1.add(rgtn); //rgtn
							data1.add("20203"); // substatuscode
							data1.add("API Failure Reason - "+responsecode + "-" + responsedata); // remakrs
							//Here txns needs to park in exception queue.
						}
						else if(processingStatusBasedOnApiResponse.equals("E"))
						{					
							data1.add(groupId);
							data1.add(rgtn); //rgtn
							data1.add("20207"); // substatuscode
							data1.add("API Failure Reason - "+responsecode + "-" + responsedata); // remakrs
							
							//Here txns needs to park in exception queue.
						}
						else 
						{
							data1.add(groupId);
							data1.add(rgtn); //rgtn
							data1.add("20204"); // substatuscode
							data1.add("API Interim Success - "+responsecode + "-" + responsedata); // remakrs
							
						}

						Logger.log("before calling updateTransactionSubStatus data1 :  " + data1, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
						int updateTxnStatus = updateTransactionSubStatus(data1);
						
						Logger.log("aFTER updateTransactionSubStatus updateTxnStatus :  " + updateTxnStatus + " FOR  " + data1, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
					}
					/*else
					{
						//Update transaction to  203-Money delivered status
					}*/

					try
					{
						/**** START : code to update the txn to 203-Money delivered **/
						Logger.log("\n allowTxnProceed : "+allowTxnProceed + ":\n cancelTxn : "+ cancelTxn + ":", "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						if(allowTxnProceed && !cancelTxn)
						{
							// update transaction completed status
							
							List<String> data = new ArrayList<>();
							data.add(groupId);
							data.add("C"); // processingStatus
							data.add(rgtn);
							data.add(disbProcId);
							data.add("203"); // 4 = 203-Amount Delivered
							
							responsedata = (String) alMthdResp.get(1); // Retrieve responsedata from index 1
							//transactionReferenceNo = temptxn[35]; // Retrieve transactionreferenceno from index 2
							data.add(responsedata + "-" + transactionReferenceNo); // Add remarks
			
							//data.add(alMthdResp.get("responsedata") + "-" + alMthdResp.get("tranasctionreferenceno")); // remarks
							data.add(payoutProcessingPartner);

							Logger.log("\n 1001 ******* before update in updateTransactionCompletedStatus data : "+data, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

							int status = dsp.updateTransactionCompletedStatus(data);
							
							com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution commissionMgmtExecution = new com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution();
							
							if(status>0)
							{
								
								try{
									com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO commissionDetailsRequestDTO = new com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO();
									commissionDetailsRequestDTO.setRgtn(rgtn);
									commissionDetailsRequestDTO.setRemitType("RECV");
									commissionDetailsRequestDTO.setGroupId(groupId);
																
									String commissionCalResponse = commissionMgmtExecution.AllModesOfCommissionCalculation(commissionDetailsRequestDTO);
									
									Logger.log("\n 1019 commission recv:"+commissionCalResponse, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("\n 1023 Error while calling recv:"+t, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL);
								}
								
								try{
									com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
									autoDisbFileTransmissionDaemon.receiveTransactionApi(groupId,rgtn);
								}
								catch(Throwable t)
								{
									Logger.log("\n 1032 Error while calling receiveTransactionApi:"+t, "AlfaNowPartnerDisbProcessingDaemon.jsp", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL);
								}
								
								ArrayList getTxnCommData = new ArrayList();
								try
								{
									getTxnCommData = new ArrayList();
									getTxnCommData = commissionMgmtExecution.getCommissionDtls(groupId,rgtn);
									Logger.log("\n 1040 getTxnCommData recv :  " + getTxnCommData.size(), "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
									
									
									 if(getTxnCommData.size() > 0){
										 
											String calSendShareAmnt="",calSendShareAmntInShareCurncy="",sendSareCurrencyCode="",sendTreasuryRate="",calRecvShareAmnt="",recvTreasuryRate="",fxRateRecvAgent="",fxRateRecvAgentRecvAmount="",recvfeeTax="",recvAmountTaxInRecvCurrency="",recvAmountTaxInRecvInUSD="";
											for(int z=0;z<getTxnCommData.size();z++)
											{
												String [] temp8			= (String [])getTxnCommData.get(z);
												calSendShareAmnt						= (temp8[0]  == null) ? "0"  :temp8[0];
												calSendShareAmntInShareCurncy			= (temp8[1]  == null) ? "0"  :temp8[1];
												sendSareCurrencyCode					= (temp8[2]  == null) ? ""  :temp8[2];
												sendTreasuryRate						= (temp8[3]  == null) ? "0"  :temp8[3];
												calRecvShareAmnt						= (temp8[4]  == null) ? "0"  :temp8[4];
												recvTreasuryRate						= (temp8[5]  == null) ? "0"  :temp8[5];
												fxRateRecvAgent   						= (temp8[6]  == null) ? "0"  :temp8[6];
												fxRateRecvAgentRecvAmount   			= (temp8[7]  == null) ? "0"  :temp8[7];
												recvfeeTax   							= (temp8[8]  == null) ? "0"  :temp8[8];
												recvAmountTaxInRecvCurrency 			= (temp8[9]  == null) ? "0"  :temp8[9];
												recvAmountTaxInRecvInUSD  				= (temp8[10]  == null) ? "0"  :temp8[10];
											Logger.log("\n 1060 calRecvShareAmnt recv :  " + calRecvShareAmnt + "\nfxRateRecvAgent:"+fxRateRecvAgent+"\nfxRateRecvAgentRecvAmount:"+fxRateRecvAgentRecvAmount+"\nrecvfeeTax:"+recvfeeTax+"\nrecvAmountTaxInRecvCurrency:"+recvAmountTaxInRecvCurrency+"\nrecvAmountTaxInRecvInUSD:"+recvAmountTaxInRecvInUSD, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
											}
											
										 int resultTax = commissionMgmtExecution.updateTxnTaxCommData(groupId,rgtn,"RECV",calRecvShareAmnt,calSendShareAmntInShareCurncy,"0","0","","",recvTreasuryRate,recvAmountTaxInRecvCurrency,recvAmountTaxInRecvInUSD);
										 
										 Logger.log("\n 1065 ***** recv getTxnCommData "+resultTax, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO,groupId);
										 
									 }

									 //START - Added by Yashashree to update the intrm conv rate at payout :: 
									try
									{
										Logger.log("Before calling getUpdateRecvExchangeRateAtPayout() for RGTN :"+rgtn, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO,groupId);

										com.api.remitGuru.web.controller.GroupCurrencyRateController grpCnt = new com.api.remitGuru.web.controller.GroupCurrencyRateController();
										int updtRes = grpCnt.getUpdateRecvExchangeRateAtPayout(groupId, rgtn);
									}
									catch(Exception e)
									{
										Logger.log("Error while updating getUpdateRecvExchangeRateAtPayout() for RGTN :"+rgtn, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.CRITICAL,groupId);
									}
									//END - Added by Yashashree to update the intrm conv rate at payout ::
								}
								catch(Throwable t)
								{
									Logger.log("\n 1071 Error in recv getTxnCommData ", "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL,groupId);
								}
							}
							
							try
							{
								if("ALN".equals(groupId)) {
									if(status>0){
										int insResult = -1;
										insResult = dsp.insertTxnAccStatementDtls(groupId,rgtn,"Receive");	//groupId RGTN event
								
										Logger.log("\n 1082  After insert in insertTxnAccStatementDtls 483 rgtn : "+rgtn+" :: insResult : "+insResult,"AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO,groupId);
									}
								}
								
							}
							catch(Throwable t)
							{	
								Logger.log("\n 1089 ERROR  in calling insertTxnAccStatementDtls for rgtn : " + rgtn, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL,groupId);
							}

							Logger.log("\n 1092 updateTransactionCompletedStatus = " + status + " | " + data, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.CRITICAL, groupId);
							}
						/**** END : code to update the txn to 203-Money delivered **/
						if(cancelTxn)
						{
							List<String> data = new ArrayList<>();
							data.add(groupId);
							data.add("F"); // processingStatus
							data.add(rgtn);
							data.add(disbProcId);
							data.add("204"); // 4 = 204-Amount Not Delivered							
							data.add(responsecode + "-" + responsedata); // Add remarks
							//data.add(alMthdResp.get("responsedata") + "-" + alMthdResp.get("tranasctionreferenceno")); // remarks
							data.add(payoutProcessingPartner);

							//com.api.remitGuru.component.util.AlfaNowPartnerDisbProcessingDaemon alParDsb = new com.api.remitGuru.component.util.AlfaNowPartnerDisbProcessingDaemon();

							int status = dsp.updateTransactionCompletedStatus(data);
							Logger.log("updateProcessingQueueStatus = At updating txns to 204 for data :"+data + ": status:" + status, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						}
					}
					catch (Exception e)
					{
						Logger.log("error while calling updateTransactionCompletedStatus for - rgtn :"+rgtn, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.CRITICAL, groupId);
					}											
				}
			}
			catch(Exception e)
			{
				Logger.log("******* Error in getting response :"+alMthdResp+ " For rgtn - "+rgtn, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.CRITICAL, groupId);
			}
			
			Logger.log("\n CYCLE END FOR  TXNREFNO: " + transactionReferenceNo + ": RGTN: "+ rgtn + ":", "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
		}	

		return "";
	}
	
	
	public ArrayList getDisbPartnerIntgDetails(String groupId, String recvAgencyId, String apiType, String recvCountryCode, String recvCurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT  '',exceptionErrorCodes,                     ");	
		query.append("		intgid,		");	//2
		query.append("		apiType,		");//3
		query.append("		payoutProcessingPartner,		");//4
		query.append("		payoutProcessingBranch,		");//5
		query.append("		recvCountryCode,		");//6
		query.append("		recvCurrencyCode,		");//7
		query.append("		securityKey,		");//8
		query.append("		token,		");//9
		query.append("		isEnquiryRequired,		");//10
		query.append("		enquiryDurationInMins,		");//11
		query.append("		successCode,		");//12
		query.append("		retryAllowedErrorCodes,		");//13
		query.append("		retryDeniedErrorCodes,		");//14
		query.append("		isRetryRequestUpdateAllowed,		");//15
		query.append("		utilityClass,		");//16
		query.append("		utilityMethod,		");//17
		query.append("		isOccupationMappingAvailable,		");//18
		query.append("		isSourceOfFundMappingAvailable,		");//19
		query.append("		isRelationshipMappingAvailable,		");//20
		query.append("		isPurposeMappingAvailable,		");//21
		query.append("		uniqueField1,		");//22
		query.append("		uniqueField2,		");//23
		query.append("		uniqueField3,		");//24
		query.append("		uniqueField4,		");//25
		query.append("		uniqueField5,		");//26
		query.append("		isDisbBankNetwrkMapAvlb,		");//27
		query.append("		enquiryStatusCode,		");//28
		query.append("		successAllowedMsgs		");//29
		query.append("		, cancelledErrMsgs		");//30
		query.append(" FROM							");
		query.append("		GroupDisbPartIntegrationDtls					");
		query.append(" WHERE					    ");
		query.append("		groupId = ?			");
		query.append("	AND	payoutProcessingPartner	= ?						");
		query.append("	AND	apiType	= ?			");
		query.append("	AND	isActive	= 'Y' AND 	recordStatus = 'A'		");

		if(!"".equals(recvCountryCode) && !"".equals(recvCurrencyCode))
		{
			query.append("	AND	recvCountryCode	= ?			");
			query.append("	AND	recvCurrencyCode	= ?			");
		}
		
		params.add(groupId);
		paramTypes.add(0);

		params.add(recvAgencyId);
		paramTypes.add(0);

		params.add(apiType);
		paramTypes.add(0);

		if(!"".equals(recvCountryCode) && !"".equals(recvCurrencyCode))
		{
			params.add(recvCountryCode);
			paramTypes.add(0);
			
			params.add(recvCurrencyCode);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("In getDisbPartnerIntgDetails() query: " +query+"\nParams: "+params+"result:-"+result, "alnPostDisbPartnerDaemon.jsp", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("In getDisbPartnerIntgDetails() Error in getCityDetails", "alnPostDisbPartnerDaemon.jsp", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL,groupId);
		}
		
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}

	public ArrayList getTxnPurposeMappingData(String groupId, String recvAgencyId, String mappingTable, String intrlFieldName, String internalCodeDtl, String selFieldName, String userType, String recvCountryCode ,String recvCurrencyCode , String sendCountryCode)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String mappingCode = "";
		
	/*	 query.append(" SELECT	"+selFieldName+"	");
		query.append("	FROM						");	
		query.append("		GroupUserPurposeMap	 	");
		query.append("	WHERE						");
		query.append("		groupId = ?				");
		query.append(" AND	bankid = ?				");
		query.append(" AND	"+intrlFieldName+" = ?	");
		query.append(" AND isActive = 'Y'			"); 
		query.append(" AND beneType = ?			");

		
		params.add(groupId.toUpperCase());//2 groupId
		paramTypes.add(0);

		params.add(recvAgencyId); //3 recvAgencyId
		paramTypes.add(0);

		params.add(internalCodeDtl); //5 internalCodeDtl
		paramTypes.add(0);

		params.add(userType); //5 userType
		paramTypes.add(0); 		*/
							
		/*try
		{
			Logger.log("getTxnMappingData()\n query : "+query+"\nparams :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			if(result != null && result.size()>1)
			{ 
			query.setLength(0);*/
		try {
			query.append(" SELECT	" + selFieldName + "	");
			query.append("	,gu.correspondentPurDescription					");
			query.append("	FROM						");
			query.append("	GroupUserPurposeMap gu , grouppurpose gp 	");
			query.append("	WHERE						");
			query.append("		gu.groupId = ?				");
			query.append(" AND	gu.bankid = ?				");
			query.append(" AND	gu." + intrlFieldName + " = ?	");
			query.append(" AND gu.isActive = 'Y'			");
			query.append(" AND gu.beneType = ?			");
			query.append(" AND gu.countryCode = ?			");
			query.append(" AND gu.currencyCode = ?			");
			query.append(" AND gp.countryCode =	?		");
			query.append(" AND gu.purposeId=gp.purposeId	");
			

			/*
			 * params.clear(); paramTypes.clear();
			 */

			params.add(groupId.toUpperCase());// 2 groupId
			paramTypes.add(0);

			params.add(recvAgencyId); // 3 recvAgencyId
			paramTypes.add(0);

			params.add(internalCodeDtl); // 5 internalCodeDtl
			paramTypes.add(0);

			params.add(userType); // 5 userType
			paramTypes.add(0);

			params.add(recvCountryCode); // 6 recvCountryCode
			paramTypes.add(0);

			params.add(recvCurrencyCode); // 7 recvCurrencyCode
			paramTypes.add(0);
			
			params.add(sendCountryCode); // 8 sendCountryCode
			paramTypes.add(0);

			Logger.log("\n Inside getTxnMappingData() for (result > 2) \n query : " + query + "\nparams :" + params,
					"alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			if(result != null && result.size()> 0)
			{
				String[] mapData = (String[]) result.get(0);
				mappingCode = mapData[0];
			}
			Logger.log("\n Inside getTxnMappingData() for (result > 2) \n mappingCode : " + mappingCode,
					"alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in getTxnMappingData()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t,
					Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return result;
	}

	public String getTxnMappingData(String groupId, String recvAgencyId, String mappingTable, String intrlFieldName, String internalCodeDtl, String selFieldName, String recvCountryCode , String recvCurrencyCode)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String mappingCode = "";
		
		query.append(" SELECT	"+selFieldName+"	");
		query.append("	FROM						");	
		query.append("		"+mappingTable+"	 					");
		query.append("	WHERE						");
		query.append("		groupId = ?				");

		if("GroupUserPurposeMap".equals(mappingTable))
			query.append(" AND	bankid = ?		  ");
		else if("GroupBankNetworkMapping".equals(mappingTable))
			query.append(" AND	procPartner = ?		  ");
		else
			query.append(" AND	payoutProcessingPartner = ?		  ");

		query.append(" AND	"+intrlFieldName+" = ?	");
		query.append(" AND isActive = 'Y'			"); 

		if(!"GroupUserPurposeMap".equals(mappingTable) && !"GroupBankNetworkMapping".equals(mappingTable))
			query.append(" AND recordStatus = 'A'		"); 
		
		if("GroupBankNetworkMapping".equals(mappingTable)) {
			query.append(" AND countryCode = ?		"); 
			query.append(" AND currencyCode = ?		"); 
		}
		
		params.add(groupId.toUpperCase());//2 groupId
		paramTypes.add(0);

		params.add(recvAgencyId); //3 recvAgencyId
		paramTypes.add(0);

		params.add(internalCodeDtl); //5 internalCodeDtl
		paramTypes.add(0);
		
		if("GroupBankNetworkMapping".equals(mappingTable)) {
			params.add(recvCountryCode); //6 recvCountryCode
			paramTypes.add(0);

			params.add(recvCurrencyCode); //7 recvCurrencyCode
			paramTypes.add(0);
		}
						
		try
		{
			Logger.log("getTxnMappingData()\n query : "+query+"\nparams :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			if(result != null && result.size()>0)
			{
				String[] mapData = (String[]) result.get(0);
				mappingCode = mapData[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnMappingData()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return mappingCode;
	}
	
	public ArrayList getBankMICRFromTxn(String groupId, String txnrefno)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		//String bankMICRMappingCode = "";
		
		query.append(" SELECT										");
		query.append(" 		TOP 1 b.swiftCodeStartChar, ta.recvfield2		");
		query.append("	FROM								");	
		query.append("		bank as b		 				");
		query.append("		, Transactions as t		 		");
		query.append("		, TransactionsAltDetails as ta	");
		query.append("	WHERE									");
		query.append("		groupId = ?							"); 
		query.append("		AND t.rgtn = ta.rgtn				");
		query.append("		AND ta.recvBankId = b.bankId		");
		query.append("		AND t.txnRefNo= ?					");
		
		params.add(groupId.toUpperCase());//2 groupId
		paramTypes.add(0);

		params.add(txnrefno); //3 recvAgencyId
		paramTypes.add(0); 
						
		try
		{
			Logger.log("\n 1258 getBankMICRFromTxn()\n query : "+query+"\nparams :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			/*if(result != null && result.size()>0)
			{
				String[] mapData = (String[]) result.get(0);
				bankMICRMappingCode = mapData[0];
			}*/
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnMappingData()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return result;
	}

	public String getTxnSOFMappingData(String groupId, String recvAgencyId, String mappingTable, String intrlFieldName, String internalCodeDtl, String selFieldName)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String mappingCode = "";
		
		/*query.append(" SELECT	ms."+selFieldName+"	");
		query.append("	FROM						");	
		query.append("		"+mappingTable+" ms, GroupSourceOfFund gs	 					");
		query.append("	WHERE						");
		query.append("		groupId = ?				");
		query.append(" AND	payoutProcessingPartner = ?		  ");
		query.append(" AND	"+intrlFieldName+" = ?	");
		query.append(" AND isActive = 'Y'			"); 
		query.append(" AND recordStatus = 'A'		"); 
		query.append(" AND gs.sourceoffund = ?		"); */

		query.append(" select ms.dispPartSourceOfFund from GroupDisbPartnerSourceOfFund ms, GroupSourceOfFund gs	");
		query.append(" WHERE ms.groupId = ?	");
		query.append(" AND ms.groupid = gs.groupid	");
		query.append("  AND payoutProcessingPartner = ?	");
		query.append("  AND ms.isActive = 'Y' AND recordStatus = 'A'	");
		query.append("  AND gs.sourceOfFund = ?	");
		query.append("  AND gs.sofId = ms.sofId	");

		
		params.add(groupId.toUpperCase());//2 groupId
		paramTypes.add(0);

		params.add(recvAgencyId); //3 recvAgencyId
		paramTypes.add(0);

		params.add(internalCodeDtl); //5 internalCodeDtl
		paramTypes.add(0);
						
		try
		{
			Logger.log("getTxnMappingData()\n query : "+query+"\nparams :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			if(result != null && result.size()>0)
			{
				String[] mapData = (String[]) result.get(0);
				mappingCode = mapData[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnMappingData()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return mappingCode;
	}

	public String getTxnDocMasterMappingData(String groupId, String recvAgencyId, String docName, String docFor)
    {
        Logger.log("In getTxnDocMasterMappingData() 4 parameter- recvAgencyId : "+recvAgencyId+" -- docName:: "+docName, "RGUser.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

        ArrayList result                 = new ArrayList();
        ArrayList<Object> params        = new ArrayList<Object>();
        ArrayList<Integer> paramTypes    = new ArrayList<Integer>();
        StringBuffer query                 = new StringBuffer();
        String mappingCode = "";

        query.append("select gb.dispPartDocMstMap from GroupDisbPartDocMastMapping gb, ");
		query.append("DocumentMaster dm ");
		query.append("WHERE gb.docid = dm.docId ");
		query.append("AND gb.docType = dm.docType ");
		query.append("AND gb.groupid=? ");
		query.append("AND gb.payoutProcessingPartner = ? ");
		query.append("AND gb.isActive = 'Y' ");
		query.append("AND gb.recordstatus = 'A' ");

		if(docFor.equals("SEND"))
			query.append("AND dm.docName= ? ");
		else if(docFor.equals("RECV"))
			query.append("AND dm.docType= ? ");


        params.add(groupId.toUpperCase());//2 groupId
        paramTypes.add(0);

        params.add(recvAgencyId); //3 recvAgencyId
        paramTypes.add(0);

        params.add(docName); //5 docName
        paramTypes.add(0);

        Logger.log("In getTxnDocMasterMappingData() - recvAgencyId : "+recvAgencyId+" -- docName:: "+docName, "RGUser.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);

        try
        {
            Logger.log("In getTxnDocMasterMappingData()\n query : "+query+"\nparams :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
            result = repository.getRepositoryItems(query,params,paramTypes, groupId);
            if(result != null && result.size()>0)
            {
                String[] mapData = (String[]) result.get(0);
                mappingCode = mapData[0];
            }
        }
        catch(Throwable t)
        {
            Logger.log("Error in getTxnDocMasterMappingData()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
        }
        finally
        {
             params        = null;
             paramTypes    = null;
             query         = null;
        }

        return mappingCode;
    }

	public String getRecvCurrencyNameFromCurrencyCode(String currencyCode, String groupId)
    {
        ArrayList result                 = new ArrayList();
        ArrayList<Object> params        = new ArrayList<Object>();
        ArrayList<Integer> paramTypes    = new ArrayList<Integer>();
        StringBuffer query                 = new StringBuffer();
        String currencyName = "";

        query.append("select currency from Currency where currencycode= ? ");

        params.add(currencyCode); 
        paramTypes.add(0);

        try
        {
            result = repository.getRepositoryItems(query,params,paramTypes, groupId);
            if(result != null && result.size()>0)
            {
                String[] mapData = (String[]) result.get(0);
                currencyName = mapData[0];
            }

			 Logger.log("in getRecvCurrencyNameFromCurrencyCode() params :"+params+" :: query :"+query +" :: currencyName :"+currencyName, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", null, Logger.INFO, groupId);
        }
        catch(Throwable t)
        {
            Logger.log("Error in getRecvCurrencyNameFromCurrencyCode()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", t, Logger.CRITICAL, groupId);
        }
        finally
        {
             params        = null;
             paramTypes    = null;
             query         = null;
        }

        return currencyName;
    }
	
	public String getTokenForDisbPartner(String payoutProcessingPartner, String groupId)
    {
        ArrayList result                 = new ArrayList();
        ArrayList<Object> params        = new ArrayList<Object>();
        ArrayList<Integer> paramTypes    = new ArrayList<Integer>();
        StringBuffer query                 = new StringBuffer();
        String token = "";

        query.append("select token from DisbursementPartnerTokenDtls where payoutProcessingPartner= ? and groupId= ?");

        params.add(payoutProcessingPartner); 
        paramTypes.add(0);
		params.add(groupId); 
        paramTypes.add(0);

        try
        {
            result = repository.getRepositoryItems(query,params,paramTypes, groupId);
            if(result != null && result.size()>0)
            {
                String[] mapData = (String[]) result.get(0);
                token = mapData[0];
            }

			 Logger.log("in getTokenFromTable() params :"+params+" :: query :"+query +" :: token :"+token, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", null, Logger.INFO, groupId);
        }
        catch(Throwable t)
        {
            Logger.log("Error in getTokenFromTable()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", t, Logger.CRITICAL, groupId);
        }
        finally
        {
             params        = null;
             paramTypes    = null;
             query         = null;
        }

        return token;
    }
	
	/*public String getcashPickUpPin(String groupId, String rgtn)
    {
        ArrayList result                 = new ArrayList();
        ArrayList<Object> params        = new ArrayList<Object>();
        ArrayList<Integer> paramTypes    = new ArrayList<Integer>();
        StringBuffer query                 = new StringBuffer();
        String partReqRefNo = "";

        query.append("  Select partReqRefNo  		");
        query.append("  from TransactionsAltDetails	");	
        query.append("  where						");	
        query.append("  rgtn= ?  					");	  
        
        params.add(rgtn); 
        paramTypes.add(0);

        try
        {
            result = repository.getRepositoryItems(query,params,paramTypes, groupId);
            if(result != null && result.size()>0)
            {
                String[] mapData = (String[]) result.get(0);
                partReqRefNo = mapData[0];
            }

			 Logger.log("\n in *** getcashPickUpPin() *** params :"+params+" :: query :"+query +" :: partReqRefNo :"+partReqRefNo, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", null, Logger.INFO, groupId);
        }
        catch(Throwable t)
        {
            Logger.log("Error in getcashPickUpPin()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", t, Logger.CRITICAL, groupId);
        }
        finally
        {
             params        = null;
             paramTypes    = null;
             query         = null;
        }

        return partReqRefNo;
    }*/
	
	
	public ArrayList getSenderDocumentDetails(String groupId, String txnRefno)
    {
        ArrayList result                 = new ArrayList();
        ArrayList<Object> params        = new ArrayList<Object>();
        ArrayList<Integer> paramTypes    = new ArrayList<Integer>();
        StringBuffer query                 = new StringBuffer();
        String currencyName = "";
        
        query.append("  SELECT TOP 1 srd.doctype,srd.docidnumber,srd.issuedate,srd.expirydate,srd.iddocorigin, dm.docName 	");	//0-5
        query.append("  , FORMAT(srd.issuedate, 'yyyy-dd-MM'),FORMAT(srd.expirydate, 'yyyy-dd-MM')							");	//6-7
        query.append("  , (SELECT TOP 1 c.isoCountryCode FROM Country c WHERE c.countryCode = srd.iddocorigin  )			");	//8  
        query.append("  , FORMAT(srd.issuedate, 'yyyy-MM-dd'), FORMAT(srd.expirydate, 'yyyy-MM-dd')							");	//9-10
        query.append("  , FORMAT(srd.issuedate, 'dd-MMM-yyyy'), FORMAT(srd.expirydate, 'dd-MMM-yyyy')						");	//11-12
        query.append("  , (SELECT TOP 1 c.country FROM Country c WHERE c.countryCode = srd.iddocorigin  )					");	//13
        
        query.append("	FROM transactions t,senderriskdocuploaddetails srd ,DocumentMaster dm  								");
        
        if("ALN".equalsIgnoreCase(groupId)) 
        	query.append("	,TxnRiskDocUploadDetails td 																	");
        
        query.append("	WHERE      t.sendGroupId = ? AND srd.docType=dm.docType AND srd.docIdNumber not like'%ADDTXNDOC%'  	");
        query.append("   AND dm.idFor='SEND' and t.sendUserId = srd.userId 													");

        if("ALN".equalsIgnoreCase(groupId))
        	query.append("  AND td.rgtn = t.rgtn AND td.srduId = srd.srduId													");
        
        query.append("  AND srd.docType = 'TL' 																				");
        
        if(!"ALN".equalsIgnoreCase(groupId))
        	query.append(" 	AND srd.isActive='Y' AND srd.ISEXPIRED = 'N'																		");
        
        query.append("  AND t.txnRefNo = ? 																					");

        params.add(groupId); 
        paramTypes.add(0);
        params.add(txnRefno); 
        paramTypes.add(0);

        try
        {
            result = repository.getRepositoryItems(query,params,paramTypes, groupId);
           
            if(result == null || result.size()==0)
            {
                 query = new StringBuffer();
                 params = new ArrayList<Object>();
                 paramTypes = new ArrayList<Integer>();
            	
            	 query.append("  SELECT TOP 1 srd.doctype,srd.docidnumber,srd.issuedate,srd.expirydate,srd.iddocorigin, dm.docName 	");	//0-5
                 query.append("  , FORMAT(srd.issuedate, 'yyyy-dd-MM'),FORMAT(srd.expirydate, 'yyyy-dd-MM')							");	//6-7
                 query.append("  , (SELECT TOP 1 c.isoCountryCode FROM Country c WHERE c.countryCode = srd.iddocorigin  )			");	//8  
                 query.append("  , FORMAT(srd.issuedate, 'yyyy-MM-dd'), FORMAT(srd.expirydate, 'yyyy-MM-dd')							");	//9-10
                 query.append("  , FORMAT(srd.issuedate, 'dd-MMM-yyyy'), FORMAT(srd.expirydate, 'dd-MMM-yyyy')						");	//11-12
                 query.append("  , (SELECT TOP 1 c.country FROM Country c WHERE c.countryCode = srd.iddocorigin  )					");	//13
                 
                 query.append("	FROM transactions t,senderriskdocuploaddetails srd ,DocumentMaster dm  								");
                 
             //    if("ALN".equalsIgnoreCase(groupId)) 
             //   	query.append("	,TxnRiskDocUploadDetails td 																	");
                 
                 query.append("	WHERE     t.sendGroupId = ? AND srd.docType=dm.docType AND srd.docIdNumber not like'%ADDTXNDOC%'  	");
                 query.append("  AND dm.idFor='SEND' and t.sendUserId = srd.userId 													");

            //     if("ALN".equalsIgnoreCase(groupId))
            //   	query.append("  AND td.rgtn = t.rgtn AND td.srduId = srd.srduId													");
                 
                 query.append("  AND srd.docType = 'TL' 																				");
                 
            //     if(!"ALN".equalsIgnoreCase(groupId))
                 query.append(" AND srd.isActive='Y' AND srd.ISEXPIRED = 'N'														");
                 
                 query.append("  AND t.txnRefNo = ? 																					");

                 params.add(groupId); 
                 paramTypes.add(0);
                 params.add(txnRefno); 
                 paramTypes.add(0);  
                                
                 result = repository.getRepositoryItems(query, params, paramTypes, groupId);
                 
                 if(result ==  null || result.size()==0 ) {
                	  
                	 query = new StringBuffer();
                      params = new ArrayList<Object>();
                      paramTypes = new ArrayList<Integer>();
                 	
                 	 query.append("  SELECT TOP 1 srd.doctype,srd.docidnumber,srd.issuedate,srd.expirydate,srd.iddocorigin, dm.docName 	");	//0-5
                      query.append("  , FORMAT(srd.issuedate, 'yyyy-dd-MM'),FORMAT(srd.expirydate, 'yyyy-dd-MM')							");	//6-7
                      query.append("  , (SELECT TOP 1 c.isoCountryCode FROM Country c WHERE c.countryCode = srd.iddocorigin  )			");	//8  
                      query.append("  , FORMAT(srd.issuedate, 'yyyy-MM-dd'), FORMAT(srd.expirydate, 'yyyy-MM-dd')							");	//9-10
                      query.append("  , FORMAT(srd.issuedate, 'dd-MMM-yyyy'), FORMAT(srd.expirydate, 'dd-MMM-yyyy')						");	//11-12
                      query.append("  , (SELECT TOP 1 c.country FROM Country c WHERE c.countryCode = srd.iddocorigin  )					");	//13
                      
                      query.append("	FROM transactions t,senderriskdocuploaddetails srd ,DocumentMaster dm  								");
                      
                  //    if("ALN".equalsIgnoreCase(groupId)) 
                  //   	query.append("	,TxnRiskDocUploadDetails td 																	");
                      
                      query.append("	WHERE     t.sendGroupId = ? AND srd.docType=dm.docType AND srd.docIdNumber not like'%ADDTXNDOC%'  	");
                      query.append("  AND dm.idFor='SEND' and t.sendUserId = srd.userId 													");

                 //     if("ALN".equalsIgnoreCase(groupId))
                 //   	query.append("  AND td.rgtn = t.rgtn AND td.srduId = srd.srduId													");
                      
                      query.append("  AND srd.docType = 'TL' 																				");
                      
                 //     if(!"ALN".equalsIgnoreCase(groupId))
                 //     query.append(" AND srd.isActive='Y' AND srd.ISEXPIRED = 'N'														");
                      
                      query.append("  AND t.txnRefNo = ?  order by srd.uploadDate desc 													");

                      params.add(groupId); 
                      paramTypes.add(0);
                      params.add(txnRefno); 
                      paramTypes.add(0);  
                                     
                      result = repository.getRepositoryItems(query, params, paramTypes, groupId);
                 }
                 
            }

			 Logger.log("\n 1526 in getSenderDocumentDetails params :"+params+" :: query :"+query +" :: txnRefno :"+txnRefno, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", null, Logger.INFO, groupId);
        }
        catch(Throwable t)
        {
            Logger.log("Error in getRecvCurrencyNameFromCurrencyCode()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", t, Logger.CRITICAL, groupId);
        }
        finally
        {
             params        = null;
             paramTypes    = null;
             query         = null;
        }

        return result;
    }



	public String getTxnRelationMappingData(String groupId, String recvAgencyId, String mappingTable, String intrlFieldName, String internalCodeDtl, String selFieldName)
	{
		Logger.log("In getTxnRelationMappingData()\n internalCodeDtl : "+internalCodeDtl, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);

		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String mappingCode = "";
		
		/*query.append(" SELECT	ms."+selFieldName+"	");
		query.append("	FROM						");	
		query.append("		"+mappingTable+" ms, GroupSourceOfFund gs	 					");
		query.append("	WHERE						");
		query.append("		groupId = ?				");
		query.append(" AND	payoutProcessingPartner = ?		  ");
		query.append(" AND	"+intrlFieldName+" = ?	");
		query.append(" AND isActive = 'Y'			"); 
		query.append(" AND recordStatus = 'A'		"); 
		query.append(" AND gs.sourceoffund = ?		"); */

		query.append(" select ms.dispPartRelation from GroupDisbPartnerRelationship ms, Relationship gs	");
		query.append(" WHERE ms.groupId = ?		");
		query.append(" AND ms.groupid = gs.groupid		");
		query.append(" AND payoutProcessingPartner = ?	 	");
		query.append(" AND ms.isActive = 'Y' AND ms.recordStatus = 'A'		");
		query.append("  AND ms.relationId = gs.relationId AND gs.relationship= ? ");

		
		params.add(groupId.toUpperCase());//2 groupId
		paramTypes.add(0);

		params.add(recvAgencyId); //3 recvAgencyId
		paramTypes.add(0);

		params.add(internalCodeDtl); //5 internalCodeDtl
		paramTypes.add(0);
						
		try
		{
			Logger.log("In getTxnRelationMappingData()\n query : "+query+"\nparams :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			if(result != null && result.size()>0)
			{
				String[] mapData = (String[]) result.get(0);
				mappingCode = mapData[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnMappingData()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return mappingCode;
	}
	
	public ArrayList getReceiverRiskDtls(String groupId, String senderUserId, String recvNickname,String rgtn)
	{
		Logger.log("\n In getReceiverRiskDtls() - senderUserId : "+senderUserId+" -- recvNickname :: "+recvNickname, "RGUser.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();

		if(!"ALN".equalsIgnoreCase(groupId)) {
			query.append(" select FORMAT(EXPIRYDATE,'yyyy-MM-dd'),  	");//0
			query.append(" FORMAT(issueDate,'yyyy-MM-dd'),"); //1
			query.append("     idDocOrigin, 												");//2
			query.append("     (select isoCountryCode from country where countrycode=idDocOrigin and isActive='Y') as docISOCountryCode  			");//3
			query.append("     from ReceiverRiskDocUploadDetails	");
			query.append(" WHERE groupId=?	");
			query.append(" AND sendUserId = ?		");
			query.append(" AND recvNickName = ?		");
			
			params.add(groupId.toUpperCase());//1 groupId
			paramTypes.add(0);
	
			params.add(senderUserId); //3 recvAgencyId
			paramTypes.add(0);
	
			params.add(recvNickname); //5 walletName
			paramTypes.add(0);								
		}
		else {
			query.append("		SELECT FORMAT(rd.EXPIRYDATE, 'yyyy-MM-dd') AS expiryDate, 	");
			query.append("     FORMAT(rd.issueDate, 'yyyy-MM-dd') AS issueDate,  			");
			query.append("     idDocOrigin, 												");
			query.append("     (select isoCountryCode from country where countrycode=idDocOrigin and isActive='Y') as docISOCountryCode  			");
			query.append("  FROM receiverRiskDocUploadDetails rd                            ");
			query.append("  INNER JOIN TxnRiskDocUploadDetails td                           ");
			query.append("      ON rd.groupId = td.groupId                                  ");
			query.append("      AND rd.rrduId = td.rrduId                                   ");
			query.append("      AND rd.sendUserId = td.sendUserId                           ");
			query.append("      AND rd.recvNickName = td.recvNickName                       ");
			query.append("  WHERE rd.groupId = ?                                            ");
			query.append("      AND td.rgtn = ?                                             ");
			query.append("                                                                  ");
			query.append("  UNION ALL                                                       ");
			query.append("                                                                  ");
			query.append("  SELECT FORMAT(EXPIRYDATE, 'yyyy-MM-dd') AS expiryDate,          ");//0
			query.append("         FORMAT(issueDate, 'yyyy-MM-dd') AS issueDate,             ");//1
			query.append("         idDocOrigin, 			");//2
			query.append("     (select isoCountryCode from country where countrycode=idDocOrigin and isActive='Y') as docISOCountryCode             ");//3
			query.append("  FROM ReceiverRiskDocUploadDetails                               ");
			query.append("  WHERE groupId = ?                                               ");
			query.append("      AND sendUserId = ?                                          ");
			query.append("      AND recvNickName = ?                                        ");
			query.append("      AND NOT EXISTS (                                            ");
			query.append("          SELECT 1                                                ");
			query.append("          FROM receiverRiskDocUploadDetails rd                    ");
			query.append("          INNER JOIN TxnRiskDocUploadDetails td                   ");
			query.append("              ON rd.groupId = td.groupId                          ");
			query.append("              AND rd.rrduId = td.rrduId                           ");
			query.append("              AND rd.sendUserId = td.sendUserId                   ");
			query.append("              AND rd.recvNickName = td.recvNickName               ");
			query.append("          WHERE rd.groupId = ?                                    ");
			query.append("              AND td.rgtn = ?                                     ");
			query.append("      )                                                           ");
			
			params.add(groupId.toUpperCase());//1 groupId
			paramTypes.add(0);
			
			params.add(rgtn); //2 rgtn
			paramTypes.add(0);
			
			params.add(groupId.toUpperCase());//3 groupId
			paramTypes.add(0);
			
			params.add(senderUserId); //4 sendUserId 
			paramTypes.add(0);
	
			params.add(recvNickname); //5 recvNickname
			paramTypes.add(0);
		
			params.add(groupId.toUpperCase());//6 groupId
			paramTypes.add(0);
			
			params.add(rgtn); //7 rgtn
			paramTypes.add(0);
			
		}
		

						
		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			Logger.log("In getReceiverRiskDtls()\n query : "+query+"\nparams :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId); 
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverRiskDtls()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return result;
	}

	public ArrayList getTxnWalletMappingData(String groupId, String recvAgencyId, String walletName, String recvCurrencyCode)
	{
		Logger.log("In getTxnWalletMappingData() - recvAgencyId : "+recvAgencyId+" -- walletName :: "+walletName, "RGUser.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
		ArrayList alMp = new ArrayList();

		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		//String mappingCode = "", mapServiceCode = "";

		query.append(" select dispPartWalletCode, dispPartWalletServiceCode from GroupDisbPartnerWalletMap  gmp, 	");
		query.append(" WalletMaster wm 	");
		query.append(" WHERE gmp.wid = wm.wid 	");
		query.append(" AND gmp.groupId = ?		");
		query.append(" AND gmp.isActive='Y'		");
		query.append(" AND gmp.recordstatus='A'		");
		query.append(" AND gmp.payoutProcessingPartner=?		");
		query.append(" AND wm.walletName = ?		");
		query.append(" AND wm.countrycurrency = ?		");

		
		params.add(groupId.toUpperCase());//2 groupId
		paramTypes.add(0);

		params.add(recvAgencyId); //3 recvAgencyId
		paramTypes.add(0);

		params.add(walletName); //5 walletName
		paramTypes.add(0);

		params.add(recvCurrencyCode); //5 recvCurrencyCode
		paramTypes.add(0);

		Logger.log("In getTxnWalletMappingData() - recvAgencyId : "+recvAgencyId+" -- walletName :: "+walletName, "RGUser.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);
						
		try
		{
			Logger.log("In getTxnWalletMappingData()\n query : "+query+"\nparams :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			if(result != null && result.size()>0)
			{
				String[] mapData = (String[]) result.get(0);
				//mappingCode = mapData[0];
				alMp.add(mapData[0]);
				alMp.add(mapData[1]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnWalletMappingData()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return alMp;
	}

	public int insertDisbPartTxnExceptionQueue(ArrayList excpDtls)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insUpdQry		                 = new StringBuffer();
		int insertResult		                     = -1;		

		try
		{
			insUpdQry	= new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();


			insUpdQry.append(" insert into TxnDisbPartnerExceptionQueue 	");	
			insUpdQry.append(" (txnDisbPartReqId, RGTN, payoutProcessingPartner, 		");	     
			insUpdQry.append("   	status, remarks, errorCode, errorMessage, 		");	     
			insUpdQry.append("   	createdby, createddate) 							");			 
			insUpdQry.append("   	 VALUES (      									");						
			insUpdQry.append("   	?, 															");	//0
			insUpdQry.append("   	?, 															");	//1
			insUpdQry.append("   	?, 															");	//2
			insUpdQry.append("   	?, 															");	//3
			insUpdQry.append("   	?, 															");	//4
			insUpdQry.append("   	?, 															");	//5
			insUpdQry.append("   	?, 															");	//6
			insUpdQry.append("   	?, 															");	//7
			insUpdQry.append("   	GETDATE())													");	//8	
	
			params.add(excpDtls.get(1)); //0-txnDisbPartReqId
			paramTypes.add(1);	
			params.add((String)excpDtls.get(2)); //0-RGTN
			paramTypes.add(0);	
			params.add((String)excpDtls.get(3)); //1-payoutProcessingPartner
			paramTypes.add(0);	
			params.add((String)excpDtls.get(4)); //2-status
			paramTypes.add(0);	
			params.add((String)excpDtls.get(5)); //3-remarks
			paramTypes.add(0);	
			params.add((String)excpDtls.get(6)); //4-errorCode
			paramTypes.add(0);	
			params.add((String)excpDtls.get(7)); //5-errorMessage
			paramTypes.add(0);	
			params.add((String)excpDtls.get(8)); //6-createdby
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insUpdQry, params, paramTypes, (String)excpDtls.get(0));
				Logger.log("\n\n 1287 insertDisbPartTxnExceptionQueue QRY :"+ insUpdQry +  "  \n  params : "  + params +"\n insertResult "+insertResult, "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO,(String)excpDtls.get(0));					
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertDisbPartTxnExceptionQueue inner", "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL,(String)excpDtls.get(0));
			}				
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDisbPartTxnExceptionQueue outer", "AlfaNowPartnerDisbProcessingDaemon.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL,(String)excpDtls.get(0));
		}
		finally
		{
			insUpdQry	   = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	}
	
	public ArrayList<String[]> getTxnBeneficiaryIFSCData(String groupId, String txnRefno)
	{
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		//String BeneficiaryIFSC = "";
		/*
		query.append("  select 								");	
		query.append("  b.ifscCode,                         ");//0
		query.append("  b.branchIdentifierName,             ");//1
		query.append("  b.branchIdentifierCode,             ");//2
		query.append("  b.branchIdentiferName1,            	");//3
		query.append("  b.branchIdentiferCode1,            	");//4
		query.append("  b.branchIdentiferName2,            	");//5
		query.append("  b.branchIdentiferCode2             	");//6
		query.append("  from                                ");
		query.append("  transactions t                      ");
		query.append("  , Receiver r                        ");
		query.append("  , BankBranch b                      ");
		query.append("  where                               ");
		query.append("  t.sendGroupId = ?	               	");
		query.append("  AND t.txnrefno= ?				    ");
		query.append("  AND t.sendGroupId = r.groupId       ");
		query.append("  AND t.sendUserId = r.userId         ");
		query.append("  AND t.recvNickName = r.nickName     ");
		query.append("  AND r.bankId = b.bankId             ");
		query.append("  AND t.recvBankBranch = b.branchName	");
		
		params.add(groupId.toUpperCase());//0 groupId
		paramTypes.add(0);
		params.add(txnRefno); //1 txnRefno 
		paramTypes.add(0);
		*/		
		
		query.append("  SELECT 																													");	
		query.append("  b.ifscCode,                         																					");//0
		query.append("  b.branchIdentifierName,             																					");//1
		query.append("  b.branchIdentifierCode,             																					");//2
		query.append("  b.branchIdentiferName1,            																						");//3
		query.append("  b.branchIdentiferCode1,            																						");//4
		query.append("  b.branchIdentiferName2,            																						");//5
		query.append("  b.branchIdentiferCode2             																						");//6
		query.append("  FROM transactions t																										");
		query.append("  JOIN Receiver r ON t.sendGroupId = r.groupId AND t.sendUserId = r.userId AND t.recvNickName = r.nickName            	");
		query.append("  JOIN BankBranch b ON r.bankId = b.bankId AND t.recvBankBranch = b.branchName                                        	");
		query.append("  WHERE t.sendGroupId = ?  AND t.txnrefno = ?                                                                         	");
		query.append("  UNION ALL                                                                                                           	");
		query.append("  SELECT 																													");	
		query.append("  b.ifscCode,                         																					");//0
		query.append("  b.branchIdentifierName,             																					");//1
		query.append("  b.branchIdentifierCode,             																					");//2
		query.append("  b.branchIdentiferName1,            																						");//3
		query.append("  b.branchIdentiferCode1,            																						");//4
		query.append("  b.branchIdentiferName2,            																						");//5
		query.append("  b.branchIdentiferCode2             																						");//6
		query.append("  FROM transactions t																							");
		query.append("  JOIN TransactionsAltDetails c ON t.rgtn = c.rgtn                                                               ");
		query.append("  JOIN Receiver r ON t.sendGroupId = r.groupId AND t.sendUserId = r.userId   AND t.recvNickName = r.nickName     ");
		query.append("  JOIN BankBranch b ON r.bankId = b.bankId AND c.recvBankBranchId = b.branchid                                   ");
		query.append("  WHERE t.sendGroupId = ?  AND t.txnrefno = ?                                                                             ");
		query.append("    AND NOT EXISTS (                                                                                                      ");
		query.append("        SELECT 1 FROM transactions t1                                                                                     ");
		query.append("        JOIN Receiver r1 ON t1.sendGroupId = r1.groupId AND t1.sendUserId = r1.userId AND t1.recvNickName = r1.nickName   ");
		query.append("        JOIN BankBranch b1 ON r1.bankId = b1.bankId AND t1.recvBankBranch = b1.branchName                                 ");
		query.append("        WHERE t1.sendGroupId = ? AND t1.txnrefno = ?                                                                      ");
		query.append("    )                                                                                                                     ");
		
		params.add(groupId.toUpperCase()); paramTypes.add(0);	//0 groupId		
		params.add(txnRefno); paramTypes.add(0); 				//1 txnRefno 
		params.add(groupId.toUpperCase()); paramTypes.add(0);	//0 groupId		
		params.add(txnRefno); paramTypes.add(0); 				//1 txnRefno 
		params.add(groupId.toUpperCase()); paramTypes.add(0);	//0 groupId		
		params.add(txnRefno); paramTypes.add(0); 				//1 txnRefno 
		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			Logger.log("\n 1298 getTxnMappingData()\n query : "+query+" params :"+params + " result.size(): " + result.size(), "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			/* if(result != null && result.size()>0)
			{
				String[] mapData = (String[]) result.get(0);
				BeneficiaryIFSC = mapData[0];
			} */
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnMappingData()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return result;
	}
	
	public String getTxnDisbBankBranchMap(String groupId, String rgtn, String payoutProcPartner)
	{
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String disbPartBankBranchCode = "";
		
		query.append("  SELECT							");
		query.append("  b.dispPartBranchCode			");
		query.append("  FROM							");
		query.append("  TransactionsAltDetails t,		");
		query.append("  GroupDisbPartnerBankBranchMap b	");
		query.append("  WHERE							");
		query.append("  t.groupId = ?					");
		query.append("  AND t.RGTN = ?					");
		query.append("  AND t.recvbankId = b.bankId		");
		query.append("  AND t.recvBankBranchId = b.branchId	");
		query.append("  AND b.payoutProcessingPartner = ?	");
		query.append("  AND b.isActive = 'Y'				");
		
		params.add(groupId.toUpperCase());//0 groupId
		paramTypes.add(0);
		params.add(rgtn); //1 txnRefno 
		paramTypes.add(0);
		params.add(payoutProcPartner); //1 txnRefno 
		paramTypes.add(0);
						
		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			Logger.log("\n 1298 getTxnDisbBankBranchMap()\n query : "+query+" params :"+params + " result.size(): " + result.size(), "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			 if(result != null && result.size()>0)
			{
				String[] mapData = (String[]) result.get(0);
				disbPartBankBranchCode = mapData[0];
			} 
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDisbBankBranchMap()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return disbPartBankBranchCode;
	}
	
	private String toBigDecimalString(Object rateObj) {
	    if (rateObj == null) return "0";
	    String val = rateObj.toString().trim();
	    if (val.isEmpty()) return "0";
	    return new BigDecimal(val).toPlainString();
	}
	
	public ArrayList getPayerDetailsForBellmoney(String groupId, String deliveryMode, String recvCurrencyCodeFrmReq, String rateResponse, String recvCountryCodeFrmReq, String processingPartner)
	{
		SQLRepository repository = new SQLRepository();
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String strPayerId = "", strPayerBranchId = "", belmoneyRate = "";
		ArrayList aldat = new ArrayList();
		
		JSONObject jsonObject = null;
		try {
			jsonObject = new JSONObject(rateResponse);
		} catch (JSONException e2) {
			// TODO Auto-generated catch block
		}
        JSONArray results = null;
		try {
			results = jsonObject.getJSONArray("Results");
		} catch (JSONException e1) {
			// TODO Auto-generated catch block
		}
		
		
	/*	query.append("  SELECT	TOP 1						");//change-Disha
		query.append("  a.payerid,						"); //0
		query.append("  a.payerBranchId					"); //1
		query.append("  FROM							");
		query.append("  BellmoneyPayerMapping a			");
		query.append("  WHERE							");
		query.append("  a.groupId = ?					");
		query.append("  AND a.recvCurrencyCode = ?		");
		query.append("  AND a.recvCountryCode  = ?		");
		//query.append("  AND a.receiveModeCode = ?		");	//change-Disha
		query.append("  AND a.isActive = 'Y'			");
		
		params.add(groupId.toUpperCase());//0 groupId
		paramTypes.add(0);
		params.add(recvCurrencyCode); //1 recvCurrencyCode 
		paramTypes.add(0);
		params.add(recvCountryCode); //1 recvCountryCode 
		paramTypes.add(0);  */
		//params.add(deliveryMode); //1 deliveryMode //change-Disha
		//paramTypes.add(0);
		
		query.append("  WITH BelMoney AS(                                                                              ");
		query.append("     SELECT a.payerid,                                                                           ");
		query.append("     a.payerBranchId,                                                                            ");
		query.append("     recvCountryCode,                                                                            ");
		query.append("     recvCurrencyCode,                                                                           ");
		query.append("  RN = ROW_NUMBER()OVER(PARTITION BY recvCountryCode,recvCurrencyCode ORDER BY recvCountryCode)  ");
		query.append("  FROM                                                                                           ");
		query.append("  BellmoneyPayerMapping a                                                                        ");
		query.append("  WHERE                                                                                          ");
		query.append("  a.groupId = ?                                                                            	   ");
		
	/*	if(recvCurrencyCode != null && !"".equals(recvCurrencyCode))
			query.append("  AND a.recvCurrencyCode = ?																	   ");
		
		if(recvCountryCode != null && !"".equals(recvCountryCode))
			query.append("  AND a.recvCountryCode  = ?																	   ");	
		
	*/
		query.append("  AND a.isActive = 'Y'                                                                           ");
		query.append("  )                                                                                              ");
		query.append("  Select payerid,                                                                                ");  // 0
		query.append("  	payerBranchId,                                                                             ");  // 1
		query.append("  	recvCountryCode,                                                                           ");  // 2
		query.append("  	recvCurrencyCode                                                                           ");  // 3
		query.append("  FROM BelMoney                                                                                  ");
		query.append("  WHERE RN = 1                                                                                   ");
		
		params.add(groupId.toUpperCase()); // groupId
		paramTypes.add(0);
		
		/*	if(recvCurrencyCode != null && !"".equals(recvCurrencyCode)) {
			params.add(recvCurrencyCode); //1 recvCurrencyCode 
			paramTypes.add(0);
		}
		
		if(recvCountryCode != null && !"".equals(recvCountryCode)) {
			params.add(recvCountryCode); //1 recvCountryCode 
			paramTypes.add(0);
		}
		
		*/
						
		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPayerDetailsForBellmoney()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}
		
		String PayerBranchID = "", payerBranchIdValue = "", countryCode = "", currencyCode = "", rate = "", payerId = ""
				, recvCountryCode="", recvCurrencyCode="", strRateToReturn ="" ,strPayerBranchIdToReturn ="";

	// Calling Procedure for BelMoney Rate Fetch -- 06-Nov-25 //by gaurang
	for (int b = 0; b < result.size(); b++) {
		
		String[] mapData = (String[]) result.get(b);
		strPayerId = mapData[0];
		strPayerBranchId = mapData[1];
		recvCountryCode = mapData[2];
		recvCurrencyCode = mapData[3];
		aldat = null;
		aldat = new ArrayList();
		belmoneyRate= "";		
		
		if(strPayerId != null && !"".equals(strPayerId))  //change-Disha
		{
			 try
			 {
				 JSONObject result1 = null;		

				 for (int y = 0; y < results.length(); y++) {
						result1 = results.getJSONObject(y);
						PayerBranchID = "";
						payerBranchIdValue = "";
						countryCode = "";
						currencyCode = "";
						rate = "";
						payerId = "";
						belmoneyRate= "";

						countryCode = result1.optString("CountryCode", "");
						currencyCode = result1.optString("CurrencyCode", "");
						payerBranchIdValue = result1.optString("PayerBranchID", null);
						payerId = result1.optString("PayerID", null);
						
						
						if(countryCode != null && !"".equals(countryCode) && recvCountryCode.equalsIgnoreCase(countryCode) && currencyCode != null && !"".equals(currencyCode) && recvCurrencyCode.equalsIgnoreCase(currencyCode))
						{
							if(strPayerBranchId != null && !"".equals(strPayerBranchId) && payerBranchIdValue != null  && payerBranchIdValue.equals(strPayerBranchId) && payerId != null  && payerId.equals(strPayerId))
							{
								aldat = null;
								aldat = new ArrayList();
								aldat.add(toBigDecimalString(result1.get("Rate")));
							//	belmoneyRate = new BigDecimal(""+result1.get("Rate")).toPlainString();
								belmoneyRate = toBigDecimalString(result1.get("Rate"));
								aldat.add(payerBranchIdValue);
								if(recvCountryCodeFrmReq.equalsIgnoreCase(recvCountryCode) 
										&& recvCurrencyCodeFrmReq.equalsIgnoreCase(recvCurrencyCode) ) {
									 strRateToReturn = toBigDecimalString(result1.get("Rate"));
									 strPayerBranchIdToReturn = payerBranchIdValue;
								}
								break;
							}
						}		
					} 				 

					if(aldat == null || aldat.size() == 0)
					{
						
						for (int y = 0; y < results.length(); y++) 
						{
							result1 = results.getJSONObject(y);
							PayerBranchID = "";
							payerId = "";
							payerBranchIdValue = "";
							countryCode = "";
							currencyCode = "";
							rate = "";
							belmoneyRate= "";

							countryCode = result1.optString("CountryCode", "");
							currencyCode = result1.optString("CurrencyCode", "");							
							payerId = result1.optString("PayerID", null);																						
							
							boolean countryMatch  = countryCode != null && !countryCode.isEmpty()
			                        && recvCountryCode.equalsIgnoreCase(countryCode);

							boolean currencyMatch = currencyCode != null && !currencyCode.isEmpty()
			                        && recvCurrencyCode.equalsIgnoreCase(currencyCode);

							boolean payerMatch    = payerId != null && payerId.equals(strPayerId);

							/*if(countryCode != null && !"".equals(countryCode) && recvCountryCode.equalsIgnoreCase(countryCode) && currencyCode != null && !"".equals(currencyCode) && recvCurrencyCode.equalsIgnoreCase(currencyCode) && payerId != null  && payerId.equals(strPayerId))
							{*/	
							if (countryMatch && currencyMatch && payerMatch) {
								
								aldat = null;
								aldat = new ArrayList();
								aldat.add(toBigDecimalString(result1.get("Rate")));
							//	belmoneyRate = new BigDecimal(""+result1.get("Rate")).toPlainString();
								belmoneyRate = toBigDecimalString(result1.get("Rate"));
								aldat.add(strPayerBranchId);
								if(recvCountryCodeFrmReq.equalsIgnoreCase(recvCountryCode) 
										&& recvCurrencyCodeFrmReq.equalsIgnoreCase(recvCurrencyCode) ) {
									 strRateToReturn = toBigDecimalString(result1.get("Rate"));
									 strPayerBranchIdToReturn = strPayerBranchId;
								}								
								break;
							}
						} //ENd of for
					 }
			 }
			 catch (Exception e)
			 {
				 Logger.log("in bellmoney string read Error in fetching string value : "+e + " ::" + e, callerFileName, logFileName, e, Logger.CRITICAL, groupId);
			 }
		}
		
			ArrayList rateData = new ArrayList<>();
			
			//rateData.add(groupId);
			rateData.add(recvCountryCode);
			rateData.add(recvCurrencyCode);
			rateData.add(processingPartner);
			rateData.add("");
			
			if (belmoneyRate == null || belmoneyRate.trim().isEmpty()) {
			    belmoneyRate = "0";  
			}
			
			rateData.add(belmoneyRate);
			
			Logger.log("\n 2891 rateData: "+rateData+" \n result.size(): " + result.size(),
					"alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			
			try
			{					
				repository.checkAndUpdateCurrencyRate(rateData, groupId);
				Logger.log("\n 2897 Procedure Calling for BelMoney End",
						"alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);	
			}
			catch(Throwable t)
			{
				Logger.log("Error in checkAndUpdateCurrencyRate Procedure Call", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}			
		}	
	
		aldat = null;
		aldat = new ArrayList();
		aldat.add(strRateToReturn);
		aldat.add(strPayerBranchIdToReturn);
		return aldat;
	}
	
	public String getFormatedDateIntoddMMyyyy(String groupId, String inputDate)
	{
		
		String formattedDate_ddMMyyyy = "";
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-dd-MM");  //2024-25-11
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy"); 
		 		
			try { 
				if (inputDate == null || inputDate.trim().isEmpty()) {
		            Logger.log("\n 1649 Error: Input date is null or empty", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.CRITICAL, groupId);
		            return "";
		        }				

				Date date = inputFormat.parse(inputDate);
				formattedDate_ddMMyyyy = outputFormat.format(date);  //output: 25/11/2024 

	        } catch (ParseException e) { 
	            Logger.log("\n 1660 date Format : e.getMessage()"+e.getMessage() , "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);						
	        }
			
		Logger.log("\n 1662 final return formattedDate_ddMMyyyy : " + formattedDate_ddMMyyyy, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId); 

		return formattedDate_ddMMyyyy;
	}
	
	
	public String getFormatedDateIntoddMMyyyy2(String groupId, String inputDate)
	{
		
		String formattedDate_ddMMyyyy = "";
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");  //2024-12-25
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy"); 
		 		
			try { 
				if (inputDate == null || inputDate.trim().isEmpty()) {
		            Logger.log("\n 1678 Error: Input date is null or empty", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.CRITICAL, groupId);
		            return "";
		        }				

				Date date = inputFormat.parse(inputDate);
				formattedDate_ddMMyyyy = outputFormat.format(date);  //output: 25/11/2024 

	        } catch (ParseException e) { 
	            Logger.log("\n 1686 date Format : e.getMessage()"+e.getMessage() , "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId);						
	        }
			
		Logger.log("\n 1689 final return formattedDate_ddMMyyyy : " + formattedDate_ddMMyyyy, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO, groupId); 

		return formattedDate_ddMMyyyy;
	}

	public String getRecvAgencyLiveRate(String groupId, String recvCountryCode, String recvCurrencyCode, String procPartner)
	{
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String rate = "";

		query.append("  SELECT cast(currencyrate as numeric(22,8)) FROM GroupInterimRate 		");
		query.append("  WHERE processingPartner = ?						");
		query.append("  AND recordStatus = 'A'							");
		query.append("  AND groupId = ?								");
		query.append("  AND countryCode = ?							");
		query.append("  AND currencyCode = ?							");
			
		params.add(procPartner);//0 groupId
		paramTypes.add(0);

		params.add(groupId.toUpperCase());//1 groupId
		paramTypes.add(0);

		params.add(recvCountryCode); //2 recvCountryCode 
		paramTypes.add(0);

		params.add(recvCurrencyCode); //3 recvCurrencyCode 
		paramTypes.add(0);
						
		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 			

			if(result != null && result.size()>0)
			{
				String[] data = (String[]) result.get(0);

				rate = (new BigDecimal(data[0] == null ? "0": data[0])).toPlainString();
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvAgencyLiveRate()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return rate;
	}
	
	public ArrayList getBellmoneyPayerDetails(String groupId, String recvCountryCode, String recvCurrencyCode, String procPartner, String deliveryMode)
	{
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList alPayerDtls = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String rate = "";

		query.append("  SELECT	TOP 1						");//change-Disha
		query.append("  a.payerid,						"); //0
		query.append("  a.payerBranchId					"); //1
		query.append("  FROM							");
		query.append("  BellmoneyPayerMapping a			");
		query.append("  WHERE							");
		query.append("  a.groupId = ?					");
		query.append("  AND a.recvCurrencyCode = ?		");
		query.append("  AND a.recvCountryCode  = ?		");
		query.append("  AND a.receiveModeCode = ?		");	//change-Disha
		query.append("  AND a.isActive = 'Y'			");
		
		params.add(groupId.toUpperCase());//0 groupId
		paramTypes.add(0);
		params.add(recvCurrencyCode); //1 recvCurrencyCode 
		paramTypes.add(0);
		params.add(recvCountryCode); //1 recvCountryCode 
		paramTypes.add(0);
		params.add(deliveryMode); //1 deliveryMode //change-Disha
		paramTypes.add(0);
						
		try
		{			
			Logger.log("In txn fow getPayerDetailsForBellmoney()\n query : "+query+" params :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO,groupId);

			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			
			if(result != null && result.size()>0)
			{
				String[] mapData = (String[]) result.get(0);
								
				alPayerDtls.add(mapData[0]==null?"":mapData[0].toString()); //payerid
				alPayerDtls.add(mapData[1]==null?"":mapData[1].toString()); //payerbranchid
			}

			Logger.log("\n result : "+result+" alPayerDtls :"+alPayerDtls, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPayerDetailsForBellmoney()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return alPayerDtls;
	}

	public ArrayList getTxnRecvBranchDetails(String groupId, String txnRefNo)
	{
		ArrayList<String[]> result = new ArrayList<String[]>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String disbPartBankBranchCode = "";
		
		query.append("  SELECT									"); 
		query.append("  b.REMARK, 								");//0
		query.append("  b.BRANCHNAME,							");//1
		query.append("  b.city,									");//2
		query.append("  b.statecode,							");//3
		query.append("  (SELECT TOP 1 ct2.city FROM City ct2 WHERE b.city = ct2.cityCode and b.statecode = ct2.stateCode and b.COUNTRYCODE = ct2.countryCode AND ct2.isActive='Y' ) as recvBranchCity,		");//4
		query.append("  (select TOP 1 st3.state from State st3 Where  b.stateCode = st3.stateCode and b.COUNTRYCODE=st3.countryCode ) as recvBranchState,								");//5
		query.append("  b.ADDRESS1 as recvBranchAddres							");//6
		query.append("  , a.recvBranchId										");//7
		query.append("  FROM transactions a,					");
		query.append("  BRANCHMASTER b							");
		query.append("  WHERE a.recvBranchId = b.BRANCHID		");
		query.append("  and a.recvAgencyId = b.AGENCYID			");
		query.append("  and a.sendGroupId = b.groupid			");
		query.append("  and a.sendGroupId = ?					");
		query.append("  and a.txnrefno = ?						");
		query.append("  and b.Recordstatus = 'A'				");
		query.append("  and b.ISACTIVE = 'Y'					");
		
		params.add(groupId.toUpperCase());//0 groupId
		paramTypes.add(0);
		params.add(txnRefNo); //1 txnRefno 
		paramTypes.add(0);
						
		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			Logger.log("\n getTxnRecvBranchDetails params :"+params, "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnRecvBranchDetails()", "RGUser.java", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return result;
	}
	

	
	public int updateDisbPartToken(String payoutProcessingPartner, String groupId, String token) {

	    ArrayList<String> queries = new ArrayList<>();
	    ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
	    ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();
	
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer updateQuery = new StringBuffer();
	    int updateResult = -1;
	
	    try {
	        updateQuery.append("UPDATE DisbursementPartnerTokenDtls SET token=? WHERE payoutProcessingPartner=? AND groupId=?");
	
	        if (token != null && !token.isEmpty()) {
	            params.add(token);
	            paramTypes.add(0); // token (VARCHAR)
	        }
	
	        if (payoutProcessingPartner != null && !payoutProcessingPartner.isEmpty()) {
	            params.add(payoutProcessingPartner);
	            paramTypes.add(0); // payoutProcessingPartner (VARCHAR)
	        }
	
	        if (groupId != null && !groupId.isEmpty()) {
	            params.add(groupId);
	            paramTypes.add(0); // groupId (VARCHAR)
	        }
	
	        queries.add(updateQuery.toString());
	        paramsList.add(params);
	        paramTypesList.add(paramTypes);
	
	        Logger.log("in updateToken queries :" + queries + " :: paramsList :" + paramsList,
	            "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", null, Logger.INFO, groupId);
	
	        updateResult = repository.executeBatch(queries, paramsList, paramTypesList, groupId);
	    } catch (Throwable t) {
	        Logger.log("Error in updateToken", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", t, Logger.CRITICAL, groupId);
	        updateResult = -1;
	    }
	
	    return updateResult;
	}


	public int insertDisbPartToken(String payoutProcessingPartner, String groupId, String token) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {
			insQry.append(" INSERT INTO DisbursementPartnerTokenDtls ( ");
			insQry.append(" payoutProcessingPartner, ");  // 0
			insQry.append(" groupId, ");                  // 1
			insQry.append(" token, ");                    // 2
			insQry.append(" createdDate, ");               // 3
			insQry.append(" createdBy ")                  // 4
				  .append(") VALUES ( ");
			insQry.append(" ?, ");  // payoutProcessingPartner
			insQry.append(" ?, ");  // groupId
			insQry.append(" ?, ");  // token
			insQry.append(currentdatetime); // createdDate (no placeholder, added directly)
			insQry.append(" ,? ");   // createdBy
			insQry.append(" )");

			// Add parameters
			params.add(payoutProcessingPartner);
			paramTypes.add(0);

			params.add(groupId);
			paramTypes.add(0);

			params.add(token != null ? token : "");
			paramTypes.add(0);
			
			params.add("SYSTEM");
			paramTypes.add(0);

			try {
				Logger.log("insertToken :: query: " + insQry + " :: params: " + params,
						"alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", null, Logger.INFO, groupId);

				insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in insertToken() inner", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}

		} catch (Throwable t) {
			Logger.log("Error in insertToken()", "alnPostDisbPartnerDaemon.java", "alnPostDisbPartnerDaemon", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			insQry = null;
		}

		return insertResult;
	}
	
	public String getProceedWithCurrentRGTNStatus(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		String returnRGTNSt = "";

		query.append(" SELECT  t.rgtn																");//0
		query.append(" FROM																				");
		query.append("		transactions t , TransactionStatusDetails tsd								");
		query.append(" WHERE					    													");
		query.append("		t.sendGroupId = ?															"); 
		query.append("  AND t.rgtn = tsd.rgtn															");
		query.append("  AND tsd.recordStatus = 'A'														");
		query.append("  AND tsd.statusCode = '202'														");
		query.append("  AND t.rgtn NOT IN (select rgtn from RefundTransactionDetails)					");
		query.append("  AND (CAST(tsd.statuscode as varchar))+'-'+(CAST(tsd.subStatusCode as varchar)) 	");
		query.append("  not in('202-3089','202-50101','202-50102','202-50103','202-20204')				");
		query.append("  AND t.rgtn = ?																	");
		
		params.add(groupId);
		paramTypes.add(0);

		params.add(rgtn);
		paramTypes.add(0); 

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("In getProceedWithCurrentRGTNStatus query: " +query+" Params: "+params+"result:-"+result, "alnPostDisbPartnerDaemon.jsp", "alnPostDisbPartnerDaemon_neo", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("In getProceedWithCurrentRGTNStatus Error in getCityDetails", "alnPostDisbPartnerDaemon.jsp", "alnPostDisbPartnerDaemon_neo", t, Logger.CRITICAL,groupId);
		}
		
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		if(result != null	&& result.size()> 0 )
		{
			String [] temp = (String[])result.get(0);
			String StatRgtn	= temp[0]==null?"":temp[0];
			
			if(!"".equalsIgnoreCase(StatRgtn)){
				returnRGTNSt = "Yes";
			}
		}

		return returnRGTNSt;
	}


	public ArrayList getDisbPartRequestSendDate(String groupId, String rgtn)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		
		
		query.append(" SELECT				  ");
		query.append("		disbRefNo,		  "); //0
		query.append("		requestSendDate,  "); //1
		query.append("		partReqRefNo	  "); //2
		query.append("	FROM				  ");	
		query.append("		disbpartnerprocessingqueue	 	  ");
		query.append("	WHERE				  ");
		query.append("		groupId = ?		  ");
		query.append("	AND	rgtn  = ?		  ");
 

		params.add(groupId);//0 groupId
		paramTypes.add(0);
		params.add(rgtn); //1 rgtn
		paramTypes.add(0);
						
		try
		{
 			result = repository.getRepositoryItems(query,params,paramTypes, groupId);
 			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserId", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return result;
	}

}