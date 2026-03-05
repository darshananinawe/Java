package com.api.remitGuru.web.controller.transferWebServices;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransferRequestHandlerDataObj;

public class TransferRequestResponseGenerator {

	public String generateResponseData(TransferRequestHandlerDataObj trhDataObj,String requestedGroupId)
	{		
		TransferRequestProcessorController trp = new TransferRequestProcessorController();
		JSONObject jsonRespPacket	= new JSONObject();
		JSONObject jsonCorridorDtls	= new JSONObject();
		JSONArray jsonArry = new JSONArray();		
		int insertResult = -2;
		
		try
		{		
			if(trhDataObj.getStatus().equals("F") && !trhDataObj.getReasonCode().equals("") && Integer.parseInt(trhDataObj.getReasonCode()) < 3006)
			{
				if(trhDataObj.getRequestId() != null)
					jsonRespPacket.put("requestId",trhDataObj.getRequestId());
								
				if(trhDataObj.getRequestType() != null)
					jsonRespPacket.put("responseType",trhDataObj.getRequestType());				
				
				if(trhDataObj.getGroupId() != null)					
					jsonRespPacket.put("groupId",trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
				
				if(trhDataObj.getLoginId() != null && !trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS") && !trhDataObj.getRequestType().equals("CONTACTME") && !trhDataObj.getRequestType().equals("IPCOUNTRYCHECK"))
					jsonRespPacket.put("loginId",trhDataObj.getLoginId());				
					
				jsonRespPacket.put("status",trhDataObj.getStatus());
				jsonRespPacket.put("reasonCode",trhDataObj.getReasonCode());
				jsonRespPacket.put("reason",trhDataObj.getReason().replace("Year of Birth cannot be smaller than", "Age cannot be less than"));
				
				if(!trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
					jsonRespPacket.put("key",trhDataObj.getKey()); //tbd
				
				if(trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
				{
					jsonRespPacket.put("orderNo",trhDataObj.getOrderNo());
					jsonRespPacket.put("clientId",trhDataObj.getClientId());
					jsonRespPacket.put("rgtn",trhDataObj.getRgtn());
				}
				
				if(trhDataObj.getRequestType().equals("SMSTRANSFER") || trhDataObj.getRequestType().equals("OTPCONFIRM") || trhDataObj.getRequestType().equals("LASTTXN"))
				{
					jsonRespPacket.put("smsMobile",trhDataObj.getSmsMobile());
					jsonRespPacket.put("smsMessage","Unable to process your request. Please login to www.remitguru.com for details.");
				}					
			}
			else
			{
				//jsonRespPacket.put("responseId",trhDataObj.getResponseId());
				jsonRespPacket.put("requestId",trhDataObj.getRequestId());
				jsonRespPacket.put("responseType",trhDataObj.getResponseType());
				jsonRespPacket.put("groupId",trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
				
				if(!trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS") && !trhDataObj.getRequestType().equals("CONTACTME") && !trhDataObj.getRequestType().equals("IPCOUNTRYCHECK"))
					jsonRespPacket.put("loginId",trhDataObj.getLoginId());	
				
				jsonRespPacket.put("status",trhDataObj.getStatus());
				
				if(!trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
					jsonRespPacket.put("key",trhDataObj.getKey()); //tbd
		
				if(trhDataObj.getStatus().equals("F"))
				{
					jsonRespPacket.put("reasonCode",trhDataObj.getReasonCode());
					jsonRespPacket.put("reason",trhDataObj.getReason());
					
					if(trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
					{
						jsonRespPacket.put("orderNo",trhDataObj.getOrderNo());
						jsonRespPacket.put("clientId",trhDataObj.getClientId());
						jsonRespPacket.put("rgtn",trhDataObj.getRgtn());
					}
					else if(trhDataObj.getRequestType().equals("SMSTRANSFER") || trhDataObj.getRequestType().equals("OTPCONFIRM") || trhDataObj.getRequestType().equals("LASTTXN"))
					{
						jsonRespPacket.put("smsMobile",trhDataObj.getSmsMobile());
						if((!trhDataObj.getReasonCode().equals("")) && (Integer.parseInt(trhDataObj.getReasonCode()) > 9000 && Integer.parseInt(trhDataObj.getReasonCode()) < 9050))//CHANGE THE ERROR CODE
						{
							jsonRespPacket.put("smsMessage","Unable to process your request. Please login to www.remitguru.com for details.");
						}
						else
						{
							jsonRespPacket.put("smsMessage",trhDataObj.getSmsMessage());
						}
						Logger.log("Response Fail:: Mobile :" + trhDataObj.getSmsMobile() + "\tMessage : " + trhDataObj.getSmsMessage(), "TransferRequestResponseGenerator.java", "TransferRequestResponseGenerator", null, Logger.INFO, trhDataObj.getGroupId());
					}
				}
				else
				{
					if(trhDataObj.getRequestType().equals("LOGIN"))
					{
						jsonRespPacket.put("sessionId",trhDataObj.getSessionId());//tbd
						jsonRespPacket.put("firstName",trhDataObj.getFirstName());
						jsonRespPacket.put("lastName",trhDataObj.getLastName());
						jsonRespPacket.put("lastLoginTime",trhDataObj.getLastLoginTime());
						jsonRespPacket.put("roleType",trhDataObj.getRoleType());
						jsonRespPacket.put("roleId",trhDataObj.getRoleId());
						
						jsonRespPacket.put("registrationCountry",trhDataObj.getCountry());
						jsonRespPacket.put("sendCountry",trhDataObj.getSendCountry());
						jsonRespPacket.put("descCountry",trhDataObj.getRecvCountry());
						jsonRespPacket.put("lastSendAmount",trhDataObj.getAmount());
						jsonRespPacket.put("userId",trhDataObj.getUserId());
					}
					else if(trhDataObj.getRequestType().equals("COUNTRY"))
					{
						jsonArry			= new JSONArray();
						ArrayList countryList = trhDataObj.getCountryList();
		
						for(int i=0;i<countryList.size();i++)
						{
							jsonCorridorDtls	= new JSONObject();
							jsonCorridorDtls.put("sendCountry",((String)countryList.get(i)).split("~")[0]);
							jsonCorridorDtls.put("recvCountry","IN-INR");
							jsonCorridorDtls.put("country",((String)countryList.get(i)).split("~")[1]);
							jsonCorridorDtls.put("displayOrder",((String)countryList.get(i)).split("~")[2]);

							jsonArry.put(jsonCorridorDtls);	
						}
						
						jsonRespPacket.put("countryData",jsonArry);
						countryList = null;
					}
					else if(trhDataObj.getRequestType().equals("EXCHANGERATE"))
					{
						jsonRespPacket.put("sendCountry",trhDataObj.getSendCountry());
						jsonRespPacket.put("recvCountry",trhDataObj.getRecvCountry());
						jsonRespPacket.put("currencyRate",trhDataObj.getCurrencyRate());
						jsonRespPacket.put("fee",trhDataObj.getFee());
					}
					else if(trhDataObj.getRequestType().equals("SENDMONEY"))
					{
						jsonCorridorDtls	= new JSONObject();
						jsonArry			= new JSONArray();	
						
						ArrayList sendMoneyList	= trhDataObj.getSendModeList();
						String sendMoneyDetails	= "";
						
						for(int i=0;i<sendMoneyList.size();i++)
						{
							sendMoneyDetails = (String)sendMoneyList.get(i);
							
							if(sendMoneyDetails != null)
							{
								String[] temp = sendMoneyDetails.split("-");
							
								jsonCorridorDtls	= new JSONObject();
								jsonCorridorDtls.put("sendMode",temp[0] +"-" + temp[1]);
								jsonCorridorDtls.put("programName",temp[2]);
					
								jsonArry.put(jsonCorridorDtls);
							}
						}
						
						jsonRespPacket.put("sendModeList",jsonArry);
						
						//--------------------------------------------------------------
						
						sendMoneyList	= trhDataObj.getReceiverList();
						sendMoneyDetails	= "";
						jsonArry			= new JSONArray();
						
						for(int i=0;i<sendMoneyList.size();i++)
						{
							sendMoneyDetails = (String)sendMoneyList.get(i);
							
							if(sendMoneyDetails != null)
							{
								String[] temp = sendMoneyDetails.split("~");
							
								jsonCorridorDtls	= new JSONObject();
								jsonCorridorDtls.put("receiver",temp[0] + "~" + temp[1] + "~" + temp[2] + "~" + temp[3] + "~" + temp[4] + "~" + temp[5] + "~" + temp[6]+ "~" + temp[7] + "~" + temp[9]);
								jsonCorridorDtls.put("nickName",temp[8]);
					
								jsonArry.put(jsonCorridorDtls);
							}
						}
						
						jsonRespPacket.put("receiverList",jsonArry);
						
						//--------------------------------------------------------------
						
						sendMoneyList	= trhDataObj.getBankNameList();
						sendMoneyDetails	= "";
						jsonArry			= new JSONArray();
						
						for(int i=0;i<sendMoneyList.size();i++)
						{
							sendMoneyDetails = (String)sendMoneyList.get(i);
							
							if(sendMoneyDetails != null)
							{
								String[] temp = sendMoneyDetails.split("=");
							
								jsonCorridorDtls	= new JSONObject();
								jsonCorridorDtls.put("bankNameValue",temp[0]);
								jsonCorridorDtls.put("bankName",temp[1]);
					
								jsonArry.put(jsonCorridorDtls);
							}
						}
						
						jsonRespPacket.put("bankNameList",jsonArry);
						
		
						//--------------------------------------------------------------
						
						sendMoneyList	= trhDataObj.getPurposeList();
						sendMoneyDetails	= "";
						jsonArry			= new JSONArray();
						
						for(int i=0;i<sendMoneyList.size();i++)
						{
							sendMoneyDetails = (String)sendMoneyList.get(i);
							
							if(sendMoneyDetails != null)
							{
								String[] temp = sendMoneyDetails.split("-");
							
								jsonCorridorDtls	= new JSONObject();
								jsonCorridorDtls.put("purposeValue",temp[0]);
								jsonCorridorDtls.put("purpose",temp[1]);
					
								jsonArry.put(jsonCorridorDtls);
							}
						}
						
						jsonRespPacket.put("purposeList",jsonArry);
						
						sendMoneyList	= trhDataObj.getAccountNoList();
						if(sendMoneyList!=null && sendMoneyList.size()>0)
						{
							sendMoneyDetails	= "";
							jsonArry			= new JSONArray();
							
							for(int i=0;i<sendMoneyList.size();i++)
							{
								sendMoneyDetails = (String)sendMoneyList.get(i);
								
								if(sendMoneyDetails != null)
								{
									String[] temp = sendMoneyDetails.split("~");
								
									jsonCorridorDtls	= new JSONObject();
									jsonCorridorDtls.put("achAccId",temp[0]);
									jsonCorridorDtls.put("accHolder",temp[1]);
									jsonCorridorDtls.put("bankName",temp[2]);
									jsonCorridorDtls.put("accType",temp[3]);
						
									jsonArry.put(jsonCorridorDtls);
								}
							}
							
							jsonRespPacket.put("accountList",jsonArry);
						}
						
						sendMoneyList = trhDataObj.getPromoCodeList();
						if(sendMoneyList!=null && sendMoneyList.size()>0)
						{
							sendMoneyDetails	= "";
							jsonArry			= new JSONArray();
							
							for(int i=0;i<sendMoneyList.size();i++)
							{
								sendMoneyDetails = (String)sendMoneyList.get(i);
								
								if(sendMoneyDetails != null)
								{
									String[] temp = sendMoneyDetails.split("\\|");
								
									jsonCorridorDtls	= new JSONObject();
									jsonCorridorDtls.put("promoCode",temp[0]);
									jsonCorridorDtls.put("promoDesc",temp[1]);
									jsonCorridorDtls.put("promoComments",temp[2]);								
						
									jsonArry.put(jsonCorridorDtls);
								}
							}
							
							jsonRespPacket.put("promoCodeList",jsonArry);
						}
						
		
						//--------------------------------------------------------------
					}
					else if(trhDataObj.getRequestType().equals("TRANSACTION") || trhDataObj.getRequestType().equals("REPEATREMITTANCE"))
					{
						jsonRespPacket.put("sendMode",trhDataObj.getSendMode());
						jsonRespPacket.put("sendCountry",trhDataObj.getSendCountry());
						jsonRespPacket.put("rgtn",trhDataObj.getRgtn());
						jsonRespPacket.put("txnRefNumber",trhDataObj.getTxnRefNumber());
						jsonRespPacket.put("amount",trhDataObj.getAmount());
						
						if(trhDataObj.getRequestType().equals("TRANSACTION"))	// set receiver name to display on confirmation page
						{
							jsonRespPacket.put("receiver",trhDataObj.getFirstName() + " " + trhDataObj.getLastName());
						}
						
						jsonRespPacket.put("bankAcc_labelCode",trhDataObj.getBankAcc_labelCode() == null ? "NA" : trhDataObj.getBankAcc_labelCode());
						jsonRespPacket.put("bankAcc_valueCode",trhDataObj.getBankAcc_valueCode() == null ? "NA" : trhDataObj.getBankAcc_valueCode());
						jsonRespPacket.put("bankAcc_captionCode",trhDataObj.getBankAcc_captionCode() == null ? "NA" : trhDataObj.getBankAcc_captionCode());
					}
					else if(trhDataObj.getRequestType().equals("GETRGTNDETAILS"))
					{
						jsonRespPacket.put("rgtn",trhDataObj.getRgtn());
						jsonRespPacket.put("txnRefNumber",trhDataObj.getTxnRefNumber());
						jsonRespPacket.put("amount",trhDataObj.getAmount());
						jsonRespPacket.put("sendMode",trhDataObj.getSendMode());
						jsonRespPacket.put("bookingDate",trhDataObj.getBookingDate());
						jsonRespPacket.put("receiverNickName",trhDataObj.getRecvNickName());
						jsonRespPacket.put("receiverAddress",trhDataObj.getAddress());
						jsonRespPacket.put("receiverMobile",trhDataObj.getMobileNo());
						jsonRespPacket.put("receivingMode",trhDataObj.getRecvMode());
						jsonRespPacket.put("receiveModeDetail",trhDataObj.getRecvModeDesc());
						jsonRespPacket.put("traceNo",trhDataObj.getTraceNo());
						jsonRespPacket.put("txnStatus",trhDataObj.getStatusCode() + "-" + trhDataObj.getStatusDesc());
						jsonRespPacket.put("updatedDate",trhDataObj.getProcessingDate());
						jsonRespPacket.put("recvAmount",trhDataObj.getDestAmount());
						jsonRespPacket.put("recvAccType",trhDataObj.getRecvDataObj().getAccType());
						jsonRespPacket.put("recvBankName",trhDataObj.getRecvDataObj().getBankName());
						jsonRespPacket.put("recvBankBranch",trhDataObj.getRecvDataObj().getBankBranch());
						jsonRespPacket.put("receiverName",trhDataObj.getRecvDataObj().getFirstName() + " " +  trhDataObj.getRecvDataObj().getLastName());
						
						jsonRespPacket.put("sendCountry",trhDataObj.getSendCountry());	// GB-GBP
						jsonRespPacket.put("recvCountry",trhDataObj.getRecvCountry());	// IN-INR
						jsonRespPacket.put("detailedTxnStatusDesc",trhDataObj.getSubStatusDesc());
						
						jsonRespPacket.put("bankAcc_labelCode",trhDataObj.getBankAcc_labelCode() == null ? "NA" : trhDataObj.getBankAcc_labelCode());
						jsonRespPacket.put("bankAcc_valueCode",trhDataObj.getBankAcc_valueCode() == null ? "NA" : trhDataObj.getBankAcc_valueCode());
						jsonRespPacket.put("bankAcc_captionCode",trhDataObj.getBankAcc_captionCode() == null ? "NA" : trhDataObj.getBankAcc_captionCode());
					}
					else if(trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
					{
						jsonRespPacket.put("rgtn",trhDataObj.getRgtn());
						jsonRespPacket.put("orderNo",trhDataObj.getOrderNo());
						jsonRespPacket.put("statusCode",trhDataObj.getStatusCode());
						jsonRespPacket.put("statusDesc",trhDataObj.getStatusDesc());
						jsonRespPacket.put("subStatusCode",trhDataObj.getSubStatusCode());
						jsonRespPacket.put("subStatusDesc",trhDataObj.getSubStatusDesc());
						jsonRespPacket.put("amount",trhDataObj.getAmount());
						jsonRespPacket.put("countryCode",trhDataObj.getSendCountry());
						jsonRespPacket.put("currencyCode",trhDataObj.getSendCurrency());
						jsonRespPacket.put("senderFirstName",trhDataObj.getFirstName());
						jsonRespPacket.put("senderMiddleName",trhDataObj.getMiddleName());
						jsonRespPacket.put("senderLastName",trhDataObj.getLastName());						
						jsonRespPacket.put("senderEmailId",trhDataObj.getEmail());
						jsonRespPacket.put("senderMobileNo",trhDataObj.getMobileNo());
						jsonRespPacket.put("bookingDate",trhDataObj.getBookingDate());
						jsonRespPacket.put("processingDate",trhDataObj.getProcessingDate());
						jsonRespPacket.put("disbursementDate",trhDataObj.getDisbursementDate());
						jsonRespPacket.put("clientId",trhDataObj.getClientId());
					}
					else if(trhDataObj.getRequestType().equals("GETIFSCDATA"))
					{
						jsonRespPacket.put("bankName",trhDataObj.getRecvDataObj().getBankName());
						jsonRespPacket.put("bankCity",trhDataObj.getRecvDataObj().getBankCity());
						jsonRespPacket.put("branchName",trhDataObj.getRecvDataObj().getBankBranch());
						jsonRespPacket.put("bankState",trhDataObj.getRecvDataObj().getBankState());
						jsonRespPacket.put("ifscCode",trhDataObj.getRecvDataObj().getMicr());
					//	jsonRespPacket.put("bankMicr",trhDataObj.getBankMicr());
						jsonRespPacket.put("bankAddress",trhDataObj.getRecvDataObj().getAddress1());
						jsonRespPacket.put("bankId",trhDataObj.getRecvDataObj().getBankId());
					}
					else if(trhDataObj.getRequestType().equals("TRANSACTIONLIST"))
					{
						jsonArry			= new JSONArray();
						ArrayList txnList	= trhDataObj.getRgtnList();
						String txnDetails	= "";
	
						for(int i=0;i<txnList.size();i++)
						{
							txnDetails = (String)txnList.get(i);
							if(txnDetails !=null)
							{
								String[] temp = txnDetails.split("~");
								//rgtn ~ bookingDate ~ recvFirstName ~ recvLastName ~ recvEmail ~ sendAmount ~ status ~ sendModeCode ~ sendCurrencyCode ~ txnRefNo ~ txnStatus ~ programName ~ recvCurrency recvAmount
								jsonCorridorDtls	= new JSONObject();
								jsonCorridorDtls.put("rgtn",temp[0]);
								jsonCorridorDtls.put("sendMode",temp[7]);
								jsonCorridorDtls.put("programName",temp[11]);
								jsonCorridorDtls.put("amount",temp[5]);
								jsonCorridorDtls.put("receiver",temp[2] + " " + temp[3]);
								jsonCorridorDtls.put("currency",temp[8]);
								jsonCorridorDtls.put("txnRefNo",temp[9]);
								jsonCorridorDtls.put("txnStatus",temp[10]);
								jsonCorridorDtls.put("recvAmount",temp[12]);
								jsonCorridorDtls.put("bookingDate",temp[1]);
					
								jsonArry.put(jsonCorridorDtls);
							}
						}
					
						jsonRespPacket.put("transactionList",jsonArry);
						jsonRespPacket.put("hasNext", trhDataObj.getHasNext());
						txnList = null;
					
					}
					else if(trhDataObj.getRequestType().equals("PERSONALINFO"))
					{
						jsonRespPacket.put("email",trhDataObj.getEmail());
						jsonRespPacket.put("gender",trhDataObj.getGender());
						jsonRespPacket.put("dob",trhDataObj.getDob());
						jsonRespPacket.put("address",trhDataObj.getAddress1());
						jsonRespPacket.put("phoneNo",trhDataObj.getPhoneNo());
						jsonRespPacket.put("mobileNo",trhDataObj.getMobileNo());
						jsonRespPacket.put("industry",trhDataObj.getRgUserDataObj().getIndustry());
						jsonRespPacket.put("income",trhDataObj.getRgUserDataObj().getIncome());
						jsonRespPacket.put("name",trhDataObj.getFirstName() + " " + trhDataObj.getLastName());
					}
					else if(trhDataObj.getRequestType().equals("ACHACCLIST"))
					{
						String achList = "";
						jsonArry = new JSONArray();
						ArrayList achAccList = trhDataObj.getAccountNoList();
						
						for(int i=0;i<achAccList.size();i++)
						{
							achList = (String)achAccList.get(i);
							if(achList != null)
							{
								String[] temp = achList.split("~");
								//achAccId ~ accountHolder ~ bankName ~ recordStatus ~ authStatus ~ accountNo ~ routingNumber
								jsonCorridorDtls = new JSONObject();
								jsonCorridorDtls.put("achAccId", temp[0]);
								jsonCorridorDtls.put("accountHolder", temp[1]);
								jsonCorridorDtls.put("bankName", temp[2]);
								jsonCorridorDtls.put("accountType", temp[3]);
								jsonCorridorDtls.put("recordStatus", temp[4]);
								jsonCorridorDtls.put("authStatus", temp[5]);
								jsonCorridorDtls.put("accountNo", temp[6]);
								jsonCorridorDtls.put("routingNumber", temp[7]);

								jsonArry.put(jsonCorridorDtls);
							}
						}
						
						jsonRespPacket.put("accountList", jsonArry);
						jsonRespPacket.put("hasNext", trhDataObj.getHasNext());
						achAccList = null;
					}
					else if(trhDataObj.getRequestType().equals("GETRECVLIST"))
					{
						String recvList = "";
						jsonArry = new JSONArray();
						ArrayList receiverList = trhDataObj.getReceiverList();
						
						for(int i=0;i<receiverList.size();i++)
						{
							recvList = (String)receiverList.get(i);
							if(recvList != null)
							{
								String[] temp = recvList.split("~");
								//nickName ~ firstName ~ lastName ~ address1 ~ countryCode ~ state ~ city ~ pinCode ~ resPhone ~ mobile
								jsonCorridorDtls = new JSONObject();
								jsonCorridorDtls.put("recvNickName", temp[0]);
								jsonCorridorDtls.put("firstName", temp[1]);
								jsonCorridorDtls.put("lastName", temp[2]);
								jsonCorridorDtls.put("address", temp[3]);
								jsonCorridorDtls.put("countryCode", temp[4]);
								jsonCorridorDtls.put("state", temp[5]);
								jsonCorridorDtls.put("city", temp[6]);
								jsonCorridorDtls.put("recvPinCode", temp[7]);
								jsonCorridorDtls.put("resPhone", temp[8]);
								jsonCorridorDtls.put("mobile", temp[9]);
								jsonCorridorDtls.put("roleId", temp[10]);

								jsonArry.put(jsonCorridorDtls);
							}
						}

						jsonRespPacket.put("receiverList", jsonArry);
						jsonRespPacket.put("hasNext", trhDataObj.getHasNext());
						receiverList = null;
					}	
					else if(trhDataObj.getRequestType().equals("SMSTRANSFER") || trhDataObj.getRequestType().equals("OTPCONFIRM") || trhDataObj.getRequestType().equals("LASTTXN"))
					{											
						jsonRespPacket.put("smsMobile",trhDataObj.getSmsMobile());
						jsonRespPacket.put("smsMessage",trhDataObj.getSmsMessage());
						jsonRespPacket.put("rgtn",trhDataObj.getRgtn());
						
						Logger.log("Response Success for request :: " + trhDataObj.getRequestType() + "\tMobile :" + trhDataObj.getSmsMobile() + "\tMessage : " + trhDataObj.getSmsMessage(), "TransferRequestResponseGenerator.java", "TransferRequestResponseGenerator", null, Logger.INFO, trhDataObj.getGroupId());					
					}
					else if(trhDataObj.getRequestType().equals("IDCHECK"))
					{
						jsonRespPacket.put("uniqueIdentifierType",trhDataObj.getRgUserDataObj().getUniqueIdentifierType());
						jsonRespPacket.put("uniqueIdentifierValue",trhDataObj.getRgUserDataObj().getUniqueIdentifierValue());
					}
					else if(trhDataObj.getRequestType().equals("IPCOUNTRYCHECK"))
					{
						jsonRespPacket.put("ipCountryCode",trhDataObj.getRgUserDataObj().getCountryCode());
						jsonRespPacket.put("ipCountry",trhDataObj.getCountry());
					}
					else if(trhDataObj.getRequestType().equals("QUICKTRANSFER"))
					{
						jsonRespPacket.put("destAmount",trhDataObj.getDestAmount());
						jsonRespPacket.put("conversionRate",trhDataObj.getCurrencyRate());
						jsonRespPacket.put("fee",trhDataObj.getFee());
						jsonRespPacket.put("txnAmount",trhDataObj.getAmount());
						
						String sendAmtMsg = trhDataObj.getSendAmtMsg() == null ? "" : trhDataObj.getSendAmtMsg();
						
						int index = trhDataObj.getSendAmtMsg().indexOf("As per our standard policy, you can send an amount between");
						
						if(index > -1)
						{
							jsonRespPacket.put("sendAmtMsg","Amount should be between" + trhDataObj.getSendAmtMsg().substring(index + "As per our standard policy, you can send an amount between".length(),sendAmtMsg.length()));
						}
						else
							jsonRespPacket.put("sendAmtMsg",trhDataObj.getSendAmtMsg());
						
						jsonRespPacket.put("isRiskLimitCompatible",trhDataObj.isRiskLimitCompatible());
						jsonRespPacket.put("currencyCode",trhDataObj.getCurrencyCode());
						jsonRespPacket.put("sendAmtErrCode",trhDataObj.getSendAmtErrCode());
					}
					else if(trhDataObj.getRequestType().equals("REPEATREMITTANCELIST"))
					{
						jsonArry		  = new JSONArray();
						ArrayList txnList = trhDataObj.getRgtnList();
						String txnDetails = "";
	
						for(int i=0; i<txnList.size(); i++)
						{
							txnDetails = (String)txnList.get(i);

							if(txnDetails != null)
							{
								String[] temp = txnDetails.split("~");
								//rgtn ~ bookingDate ~ recvNickName ~ recvCountry ~ sendCurrency sendAmount ~ sendModeDesc ~ recvCurrency recvAmount ~ recvModeCode ~ txnRefNo ~ txnStatus
								jsonCorridorDtls = new JSONObject();
								jsonCorridorDtls.put("rgtn",temp[0]);
								jsonCorridorDtls.put("bookingDate",temp[1]);
								jsonCorridorDtls.put("recvNickName",temp[2]);
								jsonCorridorDtls.put("recvCountry",temp[3]);
								jsonCorridorDtls.put("sendAmount",temp[4]);
								jsonCorridorDtls.put("sendModeDesc",temp[5]);
								jsonCorridorDtls.put("recvAmount",temp[6]);
								jsonCorridorDtls.put("recvModeCode",temp[7]);
								jsonCorridorDtls.put("txnRefNo",temp[8]);
								jsonCorridorDtls.put("txnStatus",temp[9]);

								jsonArry.put(jsonCorridorDtls);
							}
						}

						jsonRespPacket.put("repeatRemittanceList",jsonArry);
						jsonRespPacket.put("hasNext", trhDataObj.getHasNext());
						txnList = null;
					}
					else if(trhDataObj.getRequestType().equals("GETRECVEDIT"))
					{
						jsonRespPacket.put("firstName",trhDataObj.getRecvDataObj().getFirstName());
						jsonRespPacket.put("lastName",trhDataObj.getRecvDataObj().getLastName());
						jsonRespPacket.put("nickName",trhDataObj.getRecvDataObj().getNickName());
						jsonRespPacket.put("address",trhDataObj.getRecvDataObj().getAddress1());
						jsonRespPacket.put("city",trhDataObj.getRecvDataObj().getCity());
						jsonRespPacket.put("state",trhDataObj.getRecvDataObj().getState());
						jsonRespPacket.put("pinCode",trhDataObj.getRecvDataObj().getPincode());
						jsonRespPacket.put("emailId",trhDataObj.getRecvDataObj().getEmailId());
						jsonRespPacket.put("resPhone",trhDataObj.getRecvDataObj().getResPhone());
						jsonRespPacket.put("mobile",trhDataObj.getRecvDataObj().getMobile());
						jsonRespPacket.put("recvModeCode",trhDataObj.getRecvDataObj().getReceiveModeCode());
						jsonRespPacket.put("accNumber",trhDataObj.getRecvDataObj().getAccNumber());
						jsonRespPacket.put("bankName",trhDataObj.getRecvDataObj().getBankName());
						jsonRespPacket.put("accType",trhDataObj.getRecvDataObj().getAccType());
						jsonRespPacket.put("bankBranch",trhDataObj.getRecvDataObj().getBankBranch());
						jsonRespPacket.put("ifscCode",trhDataObj.getRecvDataObj().getMicr());
						jsonRespPacket.put("bankCity",trhDataObj.getRecvDataObj().getBankCity());
						jsonRespPacket.put("bankState",trhDataObj.getRecvDataObj().getBankState());
						jsonRespPacket.put("nearestLogisticCity",trhDataObj.getRecvDataObj().getNearestLogisticCity());
					}
					else if(trhDataObj.getRequestType().equals("TXNREVIEW"))
					{
						/** Transaction Details **/

						jsonRespPacket.put("sendCountry",trhDataObj.getSendCountry());
						jsonRespPacket.put("recvCountry",trhDataObj.getRecvCountry());
						jsonRespPacket.put("sendMode",trhDataObj.getSendMode());
						jsonRespPacket.put("receiver",trhDataObj.getReceiver());
						jsonRespPacket.put("amount",trhDataObj.getAmount());
						jsonRespPacket.put("purpose",trhDataObj.getPurpose());
						jsonRespPacket.put("personalMessage",trhDataObj.getPersonalMessage());
						jsonRespPacket.put("promoCode",trhDataObj.getPromoCode());

						if(trhDataObj.getTxnDataObj() != null)
						{
							jsonRespPacket.put("routingNo",trhDataObj.getTxnDataObj().getRoutingNo());
							jsonRespPacket.put("achAccNo",trhDataObj.getTxnDataObj().getAchAccountNo());
							jsonRespPacket.put("achAccType",trhDataObj.getTxnDataObj().getAchAccountType());
							jsonRespPacket.put("bankName",trhDataObj.getTxnDataObj().getAchBankName());
							jsonRespPacket.put("achAccHolder",trhDataObj.getTxnDataObj().getAchAccountHolder());
							jsonRespPacket.put("achAccRecStatus",trhDataObj.getTxnDataObj().getAchRecordStatus());
							jsonRespPacket.put("isAchAccVerified",trhDataObj.getTxnDataObj().getIsAccountVerified());
						}
						else
						{
							jsonRespPacket.put("bankName",trhDataObj.getBankName());
							jsonRespPacket.put("accountNo",trhDataObj.getAccountNo());
						}

						/** Exchange Rate Details **/

						jsonRespPacket.put("destAmount",trhDataObj.getDestAmount());
						jsonRespPacket.put("conversionRate",trhDataObj.getCurrencyRate());
						jsonRespPacket.put("fee",trhDataObj.getFee());
						jsonRespPacket.put("txnAmount",trhDataObj.getAmount());
						
						String sendAmtMsg = trhDataObj.getSendAmtMsg() == null ? "" : trhDataObj.getSendAmtMsg();
						
						int index = trhDataObj.getSendAmtMsg().indexOf("As per our standard policy, you can send an amount between");
						
						if(index > -1)
						{
							jsonRespPacket.put("sendAmtMsg","Amount should be between" + trhDataObj.getSendAmtMsg().substring(index + "As per our standard policy, you can send an amount between".length(),sendAmtMsg.length()));
						}
						else
							jsonRespPacket.put("sendAmtMsg",trhDataObj.getSendAmtMsg());
						
						jsonRespPacket.put("isRiskLimitCompatible",trhDataObj.isRiskLimitCompatible());
						jsonRespPacket.put("currencyCode",trhDataObj.getCurrencyCode());
						jsonRespPacket.put("sendAmtErrCode",trhDataObj.getSendAmtErrCode());

						/** Receiver Details **/

						jsonRespPacket.put("firstName",trhDataObj.getRecvDataObj().getFirstName());
						jsonRespPacket.put("lastName",trhDataObj.getRecvDataObj().getLastName());
						jsonRespPacket.put("nickName",trhDataObj.getRecvDataObj().getNickName());
						jsonRespPacket.put("address",trhDataObj.getRecvDataObj().getAddress1());
						jsonRespPacket.put("city",trhDataObj.getRecvDataObj().getCity());
						jsonRespPacket.put("state",trhDataObj.getRecvDataObj().getState());
						jsonRespPacket.put("pinCode",trhDataObj.getRecvDataObj().getPincode());
						jsonRespPacket.put("emailId",trhDataObj.getRecvDataObj().getEmailId());
						jsonRespPacket.put("resPhone",trhDataObj.getRecvDataObj().getResPhone());
						jsonRespPacket.put("mobile",trhDataObj.getRecvDataObj().getMobile());
						jsonRespPacket.put("recvModeCode",trhDataObj.getRecvDataObj().getReceiveModeCode());
						jsonRespPacket.put("accNumber",trhDataObj.getRecvDataObj().getAccNumber());
						jsonRespPacket.put("bankNameModify",trhDataObj.getRecvDataObj().getBankName());
						jsonRespPacket.put("accType",trhDataObj.getRecvDataObj().getAccType());
						jsonRespPacket.put("bankBranch",trhDataObj.getRecvDataObj().getBankBranch());
						jsonRespPacket.put("ifscCode",trhDataObj.getRecvDataObj().getMicr());
						jsonRespPacket.put("bankCity",trhDataObj.getRecvDataObj().getBankCity());
						jsonRespPacket.put("bankState",trhDataObj.getRecvDataObj().getBankState());
						jsonRespPacket.put("nearestLogisticCity",trhDataObj.getRecvDataObj().getNearestLogisticCity());
					}
					else if(trhDataObj.getRequestType().equals("REFERFRIENDLIST"))
					{
						jsonArry			= new JSONArray();
						ArrayList refList	= trhDataObj.getRgtnList();
						String referralDtls	= "";
	
						for(int i=0; i < refList.size(); i++)
						{
							referralDtls = (String)refList.get(i);

							if(referralDtls != null)
							{
								String[] temp = referralDtls.split("~");
								//rgtn ~ refEmail ~ refName ~ refDate ~ refStatus ~ txnPoints
								jsonCorridorDtls = new JSONObject();
								jsonCorridorDtls.put("rgtn",temp[0]);
								jsonCorridorDtls.put("refEmail",temp[1]);
								jsonCorridorDtls.put("refName",temp[2]);
								jsonCorridorDtls.put("refDate",temp[3]);
								jsonCorridorDtls.put("refStatus",temp[4]);
								jsonCorridorDtls.put("txnPoints",temp[5]);

								jsonArry.put(jsonCorridorDtls);
							}
						}

						jsonRespPacket.put("referFriendList",jsonArry);
						jsonRespPacket.put("hasNext", trhDataObj.getHasNext());
						refList = null;
					}
					else if(trhDataObj.getRequestType().equals("SCHEDULEREMINDERLIST"))
					{
						jsonArry			 = new JSONArray();
						ArrayList schRemList = trhDataObj.getRgtnList();
						String schRemDtls	 = "";
	
						for(int i=0; i < schRemList.size(); i++)
						{
							schRemDtls = (String)schRemList.get(i);

							if(schRemDtls != null)
							{
								String[] temp = schRemDtls.split("~");
								//recvNickName ~ sendCurr amount ~ startDate ~ nextDate ~ status ~ frequency
								jsonCorridorDtls = new JSONObject();
								jsonCorridorDtls.put("sendTo",temp[0]);
								jsonCorridorDtls.put("amount",temp[1]);
								jsonCorridorDtls.put("startDate",temp[2]);
								jsonCorridorDtls.put("nextDate",temp[3]);
								jsonCorridorDtls.put("status",temp[4]);
								jsonCorridorDtls.put("frequency",temp[5]);

								jsonArry.put(jsonCorridorDtls);
							}
						}

						jsonRespPacket.put("schRemList",jsonArry);
						jsonRespPacket.put("hasNext", trhDataObj.getHasNext());
						schRemList = null;
					}
					else if(trhDataObj.getRequestType().equals("SCHEDULEREMITTANCELIST"))
					{
						jsonArry			   = new JSONArray();
						ArrayList schRemitList = trhDataObj.getRgtnList();
						String schRemDtls	   = "";
	
						for(int i=0; i < schRemitList.size(); i++)
						{
							schRemDtls = (String)schRemitList.get(i);

							if(schRemDtls != null)
							{
								String[] temp = schRemDtls.split("~");
								//recvNickName ~ sendCurr amount ~ noOfTransactions ~ frequency ~ startDate ~ nextDate ~ status
								jsonCorridorDtls = new JSONObject();
								jsonCorridorDtls.put("sendTo",temp[0]);
								jsonCorridorDtls.put("amount",temp[1]);
								jsonCorridorDtls.put("noOfTransactions",temp[2]);
								jsonCorridorDtls.put("frequency",temp[3]);
								jsonCorridorDtls.put("startDate",temp[4]);
								jsonCorridorDtls.put("nextDate",temp[5]);
								jsonCorridorDtls.put("status",temp[6]);

								jsonArry.put(jsonCorridorDtls);
							}
						}

						jsonRespPacket.put("schRemitList",jsonArry);
						jsonRespPacket.put("hasNext", trhDataObj.getHasNext());
						schRemitList = null;
					}
					else if(trhDataObj.getRequestType().equals("NOTIFICATIONS"))
					{
						jsonArry			   = new JSONArray();
						ArrayList notfList = trhDataObj.getRgtnList();
						String notfDtls	   = "";
	
						for(int i=0; i < notfList.size(); i++)
						{
							notfDtls = (String)notfList.get(i);

							if(notfDtls != null)
							{
								String[] temp = notfDtls.split("~");
								//Format : shortMessage ~ message ~ subNotification ~ updatedDate ~ notfId
								jsonCorridorDtls = new JSONObject();
								jsonCorridorDtls.put("shortMessage",temp[0]);
								jsonCorridorDtls.put("message",temp[1]);
								jsonCorridorDtls.put("subNotification",temp[2]);
								jsonCorridorDtls.put("updatedDate",temp[3]);
								jsonCorridorDtls.put("notfId",temp[4]);

								jsonArry.put(jsonCorridorDtls);
							}
						}
						
						jsonRespPacket.put("notificationType",trhDataObj.getNotificationType());
						jsonRespPacket.put("subNotification",trhDataObj.getSubNotification());
						jsonRespPacket.put("notfList",jsonArry);
						notfList = null;
					}
					else if(trhDataObj.getRequestType().equals("LOGINCHECK"))
					{
						jsonArry			   = new JSONArray();
						ArrayList loginDt		= trhDataObj.getRgtnList();
						String idMsg	   = "";
	
						for(int i=0; i < loginDt.size(); i++)
						{
							idMsg = (String)loginDt.get(i);

							if(idMsg != null)
							{
								jsonCorridorDtls = new JSONObject();
								jsonCorridorDtls.put("message",idMsg);

								jsonArry.put(jsonCorridorDtls);
							}
						}

						jsonRespPacket.put("loginDt",jsonArry);
						loginDt = null;
					}
					else if(trhDataObj.getRequestType().equals("DOCUPLOADLIST"))
					{
						jsonArry			= new JSONArray();
						ArrayList docList	= trhDataObj.getRgtnList();
						String doc	= "";

						for(int i=0;i<docList.size();i++)
						{
							doc = (String )docList.get(i);

							if(doc !=null)
							{
								jsonCorridorDtls = new JSONObject();
								
								String temp [] = doc.split("~");

								jsonCorridorDtls.put("docType",temp[0]);
								jsonCorridorDtls.put("docName",temp[1]);

								jsonArry.put(jsonCorridorDtls);
							}
						}

						jsonRespPacket.put("docuploadList",jsonArry);
						docList = null ;
					}
				}
				
				trhDataObj.setResponseData(jsonRespPacket.toString());
				//Inserting data in Response Table				
				try
				{
					insertResult = trp.insertTransferResponseData(trhDataObj);
				} 
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertTransferResponseData trhDataObj : " + trhDataObj, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, trhDataObj.getGroupId());
				}
				
				trhDataObj.setResponseId("" +insertResult);
					
				if(insertResult > 0)//Update flag in request table
				{
					try
					{
						insertResult = trp.updateTransferRequestStatus(trhDataObj);
					}
					catch(Throwable t)
					{
						insertResult = -1;
						Logger.log("Error in generateResponseData trhDataObj : " + trhDataObj, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, trhDataObj.getGroupId());
					}			
				}
				
				jsonRespPacket.put("responseId",trhDataObj.getResponseId());
			}
		}
		catch(Exception e)
		{
			insertResult = -1;
			Logger.log("8052 Error in generateResponseData trhDataObj : " + trhDataObj, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, trhDataObj.getGroupId());
		}
		
		try
		{
			if(insertResult == -1)
			{
				if(trhDataObj.getResponseData() != null && trhDataObj.getResponseData().length() > 5000)
				{
					Logger.log("Too many characters in response : " + trhDataObj.getResponseData() + "\n\nfor request : " + trhDataObj.getRequestData(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, trhDataObj.getGroupId());

					jsonRespPacket	= new JSONObject();
					jsonRespPacket.put("status","F");
					jsonRespPacket.put("reasonCode","8053");
					jsonRespPacket.put("reason","Too many characters in response");
					jsonRespPacket.put("key",trhDataObj.getKey()); //tbd
				}
				else
				{
					jsonRespPacket	= new JSONObject();
					jsonRespPacket.put("status","F");
					jsonRespPacket.put("reasonCode",trhDataObj.getReasonCode().equals("") ? "8051" : trhDataObj.getReasonCode());
					jsonRespPacket.put("reason",trhDataObj.getReason().equals("") ? "Error in generating response" : trhDataObj.getReason());
					jsonRespPacket.put("key",trhDataObj.getKey()); //tbd
				}
			}
		}
		catch(Exception e)
		{
			Logger.log("8051 Error in generateResponseData trhDataObj : " + trhDataObj, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, trhDataObj.getGroupId());
		}
		
		trhDataObj.setResponseData(jsonRespPacket.toString());
		
		try
		{
			if(trhDataObj.getSessionId() != null && trp.checkISLoggedIn(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId(), trhDataObj.getSessionId()))
			{
				try
				{
					insertResult = trp.updateTransferRequestSessionDetails(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(), trhDataObj.getSessionId());
				}
				catch(Throwable t)
				{
					insertResult = -1;
					Logger.log("Error in updateTransferRequestSessionDetails trhDataObj : " + trhDataObj, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, trhDataObj.getGroupId());
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Not Logged In ERROR: checkISLoggedIn() trhDataObj : " + trhDataObj, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, trhDataObj.getGroupId());
		}
			
		return jsonRespPacket.toString().replace("\\\\","\\");
	}
}
