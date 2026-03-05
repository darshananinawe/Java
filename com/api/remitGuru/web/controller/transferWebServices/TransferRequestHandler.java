package com.api.remitGuru.web.controller.transferWebServices;

import java.io.FileOutputStream;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.Base64Coder;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MailPool;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.ReceiverDataObj;
import com.api.remitGuru.component.util.TransferRequestHandlerDataObj;
import com.api.remitGuru.component.util.UserInfo;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.GroupCurrencyRateController;
import com.api.remitGuru.web.controller.GroupCustomerRiskLimitController;
import com.api.remitGuru.web.controller.GroupFeeBreakUpController;
import com.api.remitGuru.web.controller.MerchantPaymentController;
import com.api.remitGuru.web.controller.ProgramController;
import com.api.remitGuru.web.controller.PromoCodeController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.RPTransactionsController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.RecurringPaymentsController;
import com.api.remitGuru.web.controller.ReferralController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionController;
import com.api.remitGuru.web.controller.TransactionQueriesController;


public class TransferRequestHandler {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	
	public int bookTransactionOneCard(ArrayList oneCardData)
	{  
		ArrayList quries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)oneCardData.get(4));
		try
		{		
			insQry.append(" INSERT INTO	TxnOneCardDtls (	");
			insQry.append("		requestId,					");  
			insQry.append("		requestType,				");  
			insQry.append("		channelId,					");  
			insQry.append("		clientId,					");  
			insQry.append("		groupId,					");  
			insQry.append("		ipAddress,					"); 
			insQry.append("		rgchecksum,					");//6  
			insQry.append("		transferDate,				");  
			insQry.append("		trackingNumber,				"); 
			insQry.append("		sendEmailId,				"); //10 
			insQry.append("		sendName,					");                      
			insQry.append("		sendMobile,					"); 
			insQry.append("		sendGender,					"); 
			insQry.append("		sendDob,					"); 
			insQry.append("		sendAddress1,				"); 
			insQry.append("		sendAddress2,				"); 
			insQry.append("		sendCity,					"); 
			insQry.append("		sendState,					"); 
			insQry.append("		sendZipCode,				"); 
			insQry.append("		sendSSN,					"); //20
			insQry.append("		sendCountry,				"); 
			insQry.append("		sendCurrency,				"); 
			insQry.append("		transferMethod,				"); 
			insQry.append("		transferAmount,				"); 
			insQry.append("		transferFees,				"); 
			insQry.append("		transferExRate,				"); 
			insQry.append("		purpose,					"); 
			insQry.append("		oneCardId,					"); 
			insQry.append("		recvNickName,				"); 
			insQry.append("		recvName,					"); //30
			insQry.append("		recvAddress,				"); 
			insQry.append("		recvCity,					"); 
			insQry.append("		recvState,					");
			insQry.append("		recvPinCode,				");
			insQry.append("		recvCountry,				");
			insQry.append("		recvCurrency,				");
			insQry.append("		recvMobile,					");
			insQry.append("		recvEmailId,				");
			insQry.append("		recvAccNo,					");
			insQry.append("		recvAccType,				");//40
			insQry.append("		recvIFSCCode,				");
			insQry.append("		recvBankName,				");
			insQry.append("		recvBankBranch,				");
			insQry.append("		recvBankBranchState,		");
			insQry.append("		recvBankBranchCity,			");//45
			insQry.append("		field1,						");
			insQry.append("		field2,						");
			insQry.append("		field3,						");
			insQry.append("		field4,						");
			insQry.append("		field5, 					"); //50
			insQry.append("		status,						"); //51
			insQry.append("		createdDate,				"); //52
			insQry.append("		updatedDate,				"); //53
			insQry.append("		updatedBy ) VALUES (		"); //50
			insQry.append("	?,?,?,?,?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?," + currentdatetime + "," + currentdatetime + ",?)");     
																												
																												   
			params.add(((String)oneCardData.get(0))); //requestId
			paramTypes.add(0);																	                                                   
			params.add((String)oneCardData.get(1)); //requestType
			paramTypes.add(0);
			params.add((String)oneCardData.get(2)); //channelId
			paramTypes.add(0);
			params.add((String)oneCardData.get(3));//clientId
			paramTypes.add(0);
			params.add((String)oneCardData.get(4));//groupId
			paramTypes.add(0);
			params.add((String)oneCardData.get(5));//ipAddress
			paramTypes.add(0);
			params.add((String)oneCardData.get(6));//keys
			paramTypes.add(0);
			params.add((String)oneCardData.get(7));//trackingNumber
			paramTypes.add(0);
			params.add((String)oneCardData.get(8));//sendEmailId
			paramTypes.add(0);
			params.add((String)oneCardData.get(9));//sendName
			paramTypes.add(0);
			params.add((String)oneCardData.get(10));//sendMobile
			paramTypes.add(0);
			params.add((String)oneCardData.get(11));//sendGender
			paramTypes.add(0);
			params.add((String)oneCardData.get(12));//sendDob
			paramTypes.add(0);
			params.add((String)oneCardData.get(13));//sendAddress1
			paramTypes.add(0);
			params.add((String)oneCardData.get(14));//sendAddress2
			paramTypes.add(0);
			params.add((String)oneCardData.get(15));//sendCity
			paramTypes.add(0);
			params.add((String)oneCardData.get(16));//sendState
			paramTypes.add(0);
			params.add((String)oneCardData.get(17));//sendZipCode
			paramTypes.add(0);
			params.add((String)oneCardData.get(18));//sendSSN
			paramTypes.add(0);
			params.add((String)oneCardData.get(19));//sendCountry
			paramTypes.add(0);
			params.add((String)oneCardData.get(20));//sendCurrency
			paramTypes.add(0);
			params.add((String)oneCardData.get(21));//transferMethod
			paramTypes.add(0);
			params.add((String)oneCardData.get(22));//transferAmount
			paramTypes.add(0);
			params.add((String)oneCardData.get(23));//transferFees
			paramTypes.add(0);
			params.add((String)oneCardData.get(24));//transferExRate
			paramTypes.add(0);
			params.add((String)oneCardData.get(25));//purpose
			paramTypes.add(0);
			params.add((String)oneCardData.get(26));//oneCardId
			paramTypes.add(0);
			params.add((String)oneCardData.get(27));//recvNickName
			paramTypes.add(0);
			params.add((String)oneCardData.get(28));//recvName
			paramTypes.add(0);
			params.add((String)oneCardData.get(29));//recvAddress
			paramTypes.add(0);
			params.add((String)oneCardData.get(30));//recvCity
			paramTypes.add(0);
			params.add((String)oneCardData.get(31));//recvState
			paramTypes.add(0);
			params.add((String)oneCardData.get(32));//recvPinCode
			paramTypes.add(0);
			params.add((String)oneCardData.get(33));//recvCountry
			paramTypes.add(0);
			params.add((String)oneCardData.get(34));//recvCurrency
			paramTypes.add(0);
			params.add((String)oneCardData.get(35));//recvMobile
			paramTypes.add(0);
			params.add((String)oneCardData.get(36));//recvEmailId
			paramTypes.add(0);
			params.add((String)oneCardData.get(37));//recvAccNo
			paramTypes.add(0);
			params.add((String)oneCardData.get(38));//recvAccType
			paramTypes.add(0);
			params.add((String)oneCardData.get(39));//recvIFSCCode
			paramTypes.add(0);
			params.add((String)oneCardData.get(40));//recvBankName
			paramTypes.add(0);
			params.add((String)oneCardData.get(41));//recvBankBranch
			paramTypes.add(0);
			params.add((String)oneCardData.get(42));//recvBankBranchState
			paramTypes.add(0);
			params.add((String)oneCardData.get(43));//recvBankBranchCity
			paramTypes.add(0);
			params.add((String)oneCardData.get(44));//field1
			paramTypes.add(0);
			params.add((String)oneCardData.get(45));//field2
			paramTypes.add(0);
			params.add((String)oneCardData.get(46));//field3
			paramTypes.add(0);
			params.add((String)oneCardData.get(47));//field4
			paramTypes.add(0);
			params.add((String)oneCardData.get(48));//field5
			paramTypes.add(0);
			params.add((String)oneCardData.get(49));//field5
			paramTypes.add(0);
			params.add((String)oneCardData.get(50));//field5
			paramTypes.add(0);
			
			try 
			{
				Logger.log("insQry : " + insQry.toString(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, (String)oneCardData.get(4));
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)oneCardData.get(4));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in bookTransactionOneCard", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, (String)oneCardData.get(4));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in bookTransactionOneCard", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, (String)oneCardData.get(4));
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;			
		}	
		return insertResult;
	}
	
	public String transferRequestHandler(ArrayList reqData)
	{
		Logger.log("Inside TransferRequestHandler", "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, (String)reqData.get(4));

		String responseData = "";		
		String requestData	= (String)reqData.get(0);
		String dataFormat	= (String)reqData.get(1);
		String webName		= (String)reqData.get(2);
		String ipAddress	= (String)reqData.get(3);
		String requestedGroupId = (String)reqData.get(4);
		
		String validDataFormats		= ",JSON,"; //XML,HTTPREQUEST,
		String validRequestTypes	= ",LOGIN,COUNTRY,EXCHANGERATE,SENDMONEY,TRANSACTION,TRANSACTIONLIST,PERSONALINFO,LOGOUT,REFERFRIEND,TRACENOUPDATE,GETRGTNDETAILS,GETMERCHRGTNDTLS,CONTACTME,GETIFSCDATA,RECEIVERADD,REGISTRATION,ACHACCADD,ACHACCLIST,GETRECVLIST,ACHACCVERIFY,SMSTRANSFER,OTPCONFIRM,IDCHECK,PERSONALINFOEDIT,IPCOUNTRYCHECK,SCHEDULEREMINDER,SCHEDULEREMITTANCE,QUICKTRANSFER,REPEATREMITTANCE,RECEIVERREMOVE,FORGOTPASSWORD,UNLOCKACCOUNT,CHANGEPASSWORD,LASTTXN,RACB,REPEATREMITTANCELIST,FEEDBACK,GETRECVEDIT,TXNREVIEW,REFERFRIENDLIST,SCHEDULEREMINDERLIST,SCHEDULEREMITTANCELIST,NOTIFICATIONS,LOGINCHECK,FILEUPLOAD,DOCUPLOADLIST,ONECARDTXN,";
		String validChannelIds		= EnvProperties.getPropertyValue("API_VALIDCHANNELIDS") == null ? "" : EnvProperties.getPropertyValue("API_VALIDCHANNELIDS"); //IVR
		String apiSaltKey			= EnvProperties.getPropertyValue("API_SALTKEY") == null ? "" : EnvProperties.getPropertyValue("API_SALTKEY"); //apiSaltKey
		String validClientIds		= EnvProperties.getPropertyValue("API_VALIDCLIENTDS") == null ? "" : EnvProperties.getPropertyValue("API_VALIDCLIENTDS");//",RG,ONECARD,YR,AR,RXM,";

		String errCode		= "";
		String errMsg		= "";
		HashMap requestDataHm		= new HashMap();
		String userId 		= "";
		int auditRequestId	=	-1;
		RGUserController rgUserCntrl = new RGUserController();
		ReceiverController recvCntrl = new ReceiverController();
		TransactionController txnCntrlAch = new TransactionController();
		AccountController accCntrl = new AccountController();
		Base64Coder base64 = new Base64Coder();

		Logger.log("Inside getTxnRequestHandler requestData : " + requestData + " dataFormat : " + dataFormat + " webName : " + webName + " ipAddress : " + ipAddress, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);

		TransferRequestHandlerDataObj trhDataObj = new TransferRequestHandlerDataObj();
		ReceiverDataObj recvDataObj = new ReceiverDataObj();
		trhDataObj.setReasonCode(errCode);
		trhDataObj.setReason(errMsg);
		trhDataObj.setKey("");
		trhDataObj.setStatus("F");
		
		if(!requestData.equals("") && !dataFormat.equals(""))
		{
			if((validDataFormats).indexOf(","+dataFormat.toUpperCase()+",") > -1)
			{
				int insertResult = -1;
				SiteValidations siteValidations = new SiteValidations();
				TransferRequestProcessorController trp = new TransferRequestProcessorController();
				TransferRequestJSONParser trjsonp = new TransferRequestJSONParser();
				UserInfo userInfo = new UserInfo();

				//****************** Check Request Data for XSS Error ******************
				boolean isXSSCheckFlag = false;
				
				try
				{
					isXSSCheckFlag = siteValidations.checkForXSSError(reqData,requestedGroupId);
				}
				catch(Exception e)
				{
					errCode	= "2011";
					errMsg  = "Error in xss Check";
					Logger.log("errCode : 2011 \nerrMsg : Error xssCheck requestData : " + requestData + " dataFormat : " + dataFormat, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
				}

				if(isXSSCheckFlag)
				{
					errCode	= "2012";
					errMsg = "xss Check Fail";
					Logger.log("errCode : 2012 1 \nerrMsg : xssCheck Fail requestData : " + requestData + " dataFormat : " + dataFormat, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR, requestedGroupId);
				}
				//****************** Check Request Data for XSS Error ******************
				
				//****************** Store Request Data in Table for Audit ******************
				if(errCode.equals(""))
				{
					try
					{
						ArrayList reqDataTemp = new ArrayList();

						reqDataTemp.add(requestData.length() > 1000 ? requestData.substring(0,1000) : requestData);
						reqDataTemp.add(dataFormat);
						reqDataTemp.add(webName);
						reqDataTemp.add(ipAddress);
						reqDataTemp.add(requestedGroupId);
						
						if(requestData.length() > 1000)
							Logger.log("requestData is greater than 1000  requestData : " + requestData + "\ndataFormat : " + dataFormat + "\nwebName : " + webName + "\nipAddress : " + ipAddress, "getTxnRequestHandler.jsp", "getTxnRequestHandlerSize", null, Logger.WARNING, requestedGroupId);
						
						auditRequestId = trp.insertRequestData(reqDataTemp);
					}
					catch(Throwable t)
					{
						errCode	= "2021";
						errMsg = "Error in logging request";
						Logger.log("errCode : 2021 \nerrMsg : Error in logging request requestData : " + requestData + " dataFormat : " + dataFormat + " webName : " + webName + " ipAddress : " +ipAddress, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
					}		
					
					if(auditRequestId == -1)
					{
						errCode	= "2022"; //tbd
						errMsg = "Logging request fail";
						Logger.log("errCode : 2022 1 \nerrMsg : Error in logging request requestData : " + requestData + " dataFormat : " + dataFormat + " webName : " + webName + " ipAddress : " +ipAddress, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR, requestedGroupId);
					}
				}
				//****************** Store Request Data in table for Audit ******************
				
				//****************** Read and Store Request Data in Request HashMap ******************
				if(errCode.equals(""))
				{
					try
					{
						if(dataFormat.equalsIgnoreCase("JSON"))
						{
							requestDataHm = trjsonp.readJSONRequestData(reqData);
						}
						else if(dataFormat.equalsIgnoreCase("XML"))
						{
							//Getting XML in HashMap format
						}
						else if(dataFormat.equalsIgnoreCase("HTTPREQUEST"))
						{
							//Getting HTTPREQUEST in HashMap format
						}
					}
					catch(Exception e)
					{
						errCode	= "2031";
						errMsg = "Error in reading request data";
						Logger.log("2031 Error in reading data requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
					}	
					
					if(requestDataHm == null || requestDataHm.size() < 1)
					{
						errCode	= "2032";
						errMsg = "Not able to read request data";
						Logger.log("2032 Error in requestDataHm size requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm.size() : " + requestDataHm.size(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestedGroupId);
					}
				}	
				//****************** Read and Store Request Data in Request HashMap ******************

				//****************** Match KEY for data tampering ******************
				if(errCode.equals(""))
				{
					try
					{
						if(((String)requestDataHm.get("channelId")).equals("MOBILE"))
						{
							String reqKey = ((String)requestDataHm.get("key"));
							String timeStamp = ((String)requestDataHm.get("requestId"));

							String strToRep = "" , pattern = "\"key\":";

							Logger.log("requestData before:"+requestData+" requestData len:"+requestData.length(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
							   
							if(requestData != null && !requestData.equals(""))
							{
								if(requestData.indexOf(",", requestData.indexOf(pattern)) == -1) // "key":"value" at last
								{
									if(requestData.indexOf(pattern) > -1 && (requestData.lastIndexOf("\"") + 1) > -1)
									{
										strToRep = requestData.substring(requestData.indexOf(pattern), requestData.lastIndexOf("\"") + 1);
						
										requestData = requestData.replace(strToRep, "");
									  
										if(requestData.lastIndexOf(",") > -1 && (requestData.lastIndexOf(",") + 1) > -1)
										{
											requestData = requestData.substring(0, requestData.lastIndexOf(",")) + "}";
										}
									}
								}
								else	// "key":"value" not at last
								{
									if(requestData.indexOf(pattern) > -1 && (requestData.indexOf(",", requestData.indexOf(pattern)) + 1) > -1)
									{
										strToRep = requestData.substring(requestData.indexOf(pattern), requestData.indexOf(",", requestData.indexOf(pattern)) + 1);

										requestData = requestData.replace(strToRep, "");
									}
								}
							}

							String requestDataTemp = requestData.substring(requestData.indexOf('{') + 1,requestData.indexOf('}'));
							
							long requestDataLen = requestDataTemp.length() + 2;

							Logger.log("requestData:"+requestDataTemp+" requestDataTempLen:"+requestDataLen, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);

							long longTimeStamp = Long.parseLong(timeStamp);

							String genKey = "" + (requestDataLen * longTimeStamp);

							com.api.remitGuru.component.util.Base64Coder encoder = new com.api.remitGuru.component.util.Base64Coder();

							genKey =  encoder.encodeString(genKey+apiSaltKey);  //API_SALTKEY

							Logger.log("requestDataLen:"+requestDataLen+" longTimeStamp:"+longTimeStamp, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);

							
							
							if(reqKey.equals(genKey))
								Logger.log("key matched for request Id : " + (String)requestDataHm.get("requestId"), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
							else
							{
								Logger.log("key mismatched for request id :  "  + (String)requestDataHm.get("requestId") +  " key : "+((String)requestDataHm.get("key")) + " key generated : " + genKey, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
								//errCode	= "2059";
								//errMsg = "Invalid Key";
								//Logger.log("2059 Error in KEY Validation requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR);
							}	
						}
					}
					catch(Exception e)
					{
						//errCode	= "2060";
						//errMsg = "Error in KEY Validation";
						Logger.log("2060 Error in KEY Validation requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
					}
					
				}
				//****************** Match KEY for data tampering ******************
				
				//****************** Store Data in requestHandlerDataObject  ******************
				if(errCode.equals(""))
				{
					try
					{				
						trhDataObj.setRequestId((String)requestDataHm.get("requestId"));
						trhDataObj.setRequestType(((String)requestDataHm.get("requestType")).toUpperCase());
						trhDataObj.setChannelId((String)requestDataHm.get("channelId"));
						trhDataObj.setClientId((String)requestDataHm.get("clientId"));
						trhDataObj.setGroupId(((String)requestDataHm.get("groupId")).toUpperCase());
						
						if(trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS") || trhDataObj.getRequestType().equals("CONTACTME") || trhDataObj.getChannelId().equals("SMS") || trhDataObj.getChannelId().equals("WHATSAPP") || trhDataObj.getRequestType().equals("IPCOUNTRYCHECK") || trhDataObj.getRequestType().equals("ONECARDTXN") ||  (trhDataObj.getRequestType().equals("GETRGTNDETAILS") && (requestDataHm.get("loginId") == null || requestDataHm.get("loginId").equals(""))))
						{
							if(trhDataObj.getRequestType().equals("ONECARDTXN"))
								trhDataObj.setLoginId(((String)requestDataHm.get("sendEmailId")).toUpperCase());
							else
								trhDataObj.setLoginId("DUMMY");
						}
						else
							trhDataObj.setLoginId(((String)requestDataHm.get("loginId")).toUpperCase());
						
						if((trhDataObj.getChannelId().toUpperCase()).equals("MOBILE"))
						{
							trhDataObj.setIpAddress("1.1.1.1");							
							rgUserCntrl.rgUserDataObj.setPageReferer((String)requestDataHm.get("ipAddress"));
						}
						else
						{
							trhDataObj.setIpAddress((String)requestDataHm.get("ipAddress"));
						}
						
						trhDataObj.setKey((String)requestDataHm.get("key"));

						trhDataObj.setRequestData(requestData);
						trhDataObj.setDataFormat(dataFormat.toUpperCase());
						trhDataObj.setWebName(webName);				

						if((validRequestTypes).indexOf(","+trhDataObj.getRequestType()+",") > -1)
						{
							if((!trhDataObj.getRequestType().equals("LOGIN") && !trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS") && !trhDataObj.getRequestType().equals("CONTACTME") && !trhDataObj.getRequestType().equals("REGISTRATION") && !trhDataObj.getChannelId().equals("SMS") && !trhDataObj.getChannelId().equals("WHATSAPP") && !trhDataObj.getRequestType().equals("IPCOUNTRYCHECK") && !trhDataObj.getRequestType().equals("QUICKTRANSFER") && !trhDataObj.getRequestType().equals("FORGOTPASSWORD") && !trhDataObj.getRequestType().equals("UNLOCKACCOUNT") && !trhDataObj.getRequestType().equals("GETRGTNDETAILS") && !trhDataObj.getRequestType().equals("RACB") && !trhDataObj.getRequestType().equals("FEEDBACK") && !trhDataObj.getRequestType().equals("LOGINCHECK") && !trhDataObj.getRequestType().equals("LOGINCHECK") && !trhDataObj.getRequestType().equals("ONECARDTXN")) || ((trhDataObj.getRequestType().equals("QUICKTRANSFER") && !trhDataObj.getLoginId().equals("DUMMYLOGINID")) || ((trhDataObj.getRequestType().equals("GETRGTNDETAILS") || trhDataObj.getRequestType().equals("RACB") ||  trhDataObj.getRequestType().equals("FEEDBACK")) && (requestDataHm.get("sessionId") != null && !requestDataHm.get("sessionId").equals("")))))
							{
								trhDataObj.setSessionId((String)requestDataHm.get("sessionId"));
							}

							if(trhDataObj.getRequestType().equals("LOGIN"))
							{
								String passwordENC = "" ;

								try
								{
									passwordENC = base64.decodeString((String)requestDataHm.get("password") == null ? "" :(String)requestDataHm.get("password"));
								}
								catch(Throwable t)
								{
									Logger.log("Error Decoding Password" , "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}

								trhDataObj.setPassword(passwordENC);
								
								trhDataObj.setNoofAttempts((String)requestDataHm.get("noofAttempts"));
							}
							else if(trhDataObj.getRequestType().equals("REFERFRIEND") || trhDataObj.getRequestType().equals("CONTACTME"))
							{
								trhDataObj.setFirstName((String)requestDataHm.get("firstName"));
								trhDataObj.setLastName((String)requestDataHm.get("lastName"));
								trhDataObj.setEmail((String)requestDataHm.get("emailId"));
								trhDataObj.setMobileNo((String)requestDataHm.get("mobile"));
								trhDataObj.setCountry((String)requestDataHm.get("country"));
							}
							else if(trhDataObj.getRequestType().equals("EXCHANGERATE") || trhDataObj.getRequestType().equals("SENDMONEY"))
							{
								trhDataObj.setSendCountry((String)requestDataHm.get("sendCountry"));
								trhDataObj.setRecvCountry((String)requestDataHm.get("recvCountry"));					
							}
							else if(trhDataObj.getRequestType().equals("TRANSACTION") || trhDataObj.getRequestType().equals("TXNREVIEW"))
							{
								trhDataObj.setSendCountry((String)requestDataHm.get("sendCountry"));
								trhDataObj.setRecvCountry((String)requestDataHm.get("recvCountry"));
								trhDataObj.setSendMode((String)requestDataHm.get("sendMode"));
								trhDataObj.setReceiver((String)requestDataHm.get("receiver"));
								rgUserCntrl.rgUserDataObj.setRoleId("2");
								rgUserCntrl.rgUserDataObj.setRoleType("SEND");

								trhDataObj.setBankName((String)requestDataHm.get("bankName"));
								trhDataObj.setAccountNo((String)requestDataHm.get("accountNo"));
								trhDataObj.setAmount((String)requestDataHm.get("amount"));
								trhDataObj.setPurpose((String)requestDataHm.get("purpose"));
								trhDataObj.setPersonalMessage((String)requestDataHm.get("personalMessage"));
								trhDataObj.setPromoCode((String)requestDataHm.get("promoCode"));
								
								if((trhDataObj.getSendCountry().split("-")[0]).equals("CA") || (trhDataObj.getSendCountry().split("-")[0]).equals("US"))
									txnCntrlAch.txnDataObj.setAchAccId((String)requestDataHm.get("accountNo"));
								
								if(trhDataObj.getRequestType().equals("TRANSACTION"))	// set receiver name to display on confirmation page
								{
									trhDataObj.setFirstName((String)requestDataHm.get("firstName"));
									trhDataObj.setLastName((String)requestDataHm.get("lastName"));
								}
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4082 ERROR: getUserId() TRANSACTION", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
							}
							else if(trhDataObj.getRequestType().equals("TRACENOUPDATE"))
							{
								trhDataObj.setRgtn((String)requestDataHm.get("rgtn"));
								trhDataObj.setTraceNo((String)requestDataHm.get("traceNo"));								
							}
							else if(trhDataObj.getRequestType().equals("GETRGTNDETAILS") || trhDataObj.getRequestType().equals("REPEATREMITTANCE"))
							{
								trhDataObj.setRgtn((String)requestDataHm.get("rgtn"));
							}
							else if(trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
							{
								trhDataObj.setRgtn((String)requestDataHm.get("rgtn") == null ? "" : (String)requestDataHm.get("rgtn"));
								trhDataObj.setOrderNo((String)requestDataHm.get("orderNo"));
							}
							else if(trhDataObj.getRequestType().equals("GETIFSCDATA"))
							{
								recvDataObj.setMicr((String)requestDataHm.get("ifscCode"));
								
								trhDataObj.setRecvDataObj(recvDataObj);
							}
							else if(trhDataObj.getRequestType().equals("RECEIVERADD"))
							{
								recvCntrl.receiverDataObj.setGroupId(((String)requestDataHm.get("groupId")).toUpperCase());

								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									recvCntrl.receiverDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4031 ERROR: getUserId() Receiver ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}

								recvCntrl.receiverDataObj.setLoginId(((String)requestDataHm.get("loginId")).toUpperCase());

								recvCntrl.receiverDataObj.setNickName((String)requestDataHm.get("recvNickName"));
								recvCntrl.receiverDataObj.setRoleIdRecv("3");
								recvCntrl.receiverDataObj.setRoleType("RECV");
														
								recvCntrl.receiverDataObj.setFirstName((String)requestDataHm.get("firstName"));
								recvCntrl.receiverDataObj.setMiddleName("");
								recvCntrl.receiverDataObj.setLastName((String)requestDataHm.get("lastName"));
								recvCntrl.receiverDataObj.setGender("M");
								recvCntrl.receiverDataObj.setDob("");
								recvCntrl.receiverDataObj.setAddress1((String)requestDataHm.get("recvAddress"));
								recvCntrl.receiverDataObj.setCountryCode((String)requestDataHm.get("recvCountry"));	//IN
								recvCntrl.receiverDataObj.setState((String)requestDataHm.get("recvState"));
								recvCntrl.receiverDataObj.setCity((String)requestDataHm.get("recvCity"));
								recvCntrl.receiverDataObj.setPincode((String)requestDataHm.get("recvPinCode"));
								
								recvCntrl.receiverDataObj.setEmailId((String)requestDataHm.get("recvEmail"));
							//	recvCntrl.receiverDataObj.setAlternateEmailId("");
								recvCntrl.receiverDataObj.setResPhone((String)requestDataHm.get("recvPhoneNo"));
								recvCntrl.receiverDataObj.setOffPhone("");
								recvCntrl.receiverDataObj.setMobile((String)requestDataHm.get("recvMobileNo"));
								recvCntrl.receiverDataObj.setFax("");
								
								recvCntrl.receiverDataObj.setReceiveModeCode((String)requestDataHm.get("recvMode"));																
							//	recvCntrl.receiverDataObj.setAccHolderName("");
								recvCntrl.receiverDataObj.setAccNumber((String)requestDataHm.get("accountNo"));
								recvCntrl.receiverDataObj.setAccType((String)requestDataHm.get("accountType"));
								
								recvCntrl.receiverDataObj.setMicr((String)requestDataHm.get("ifscCode"));
								
								if(!((String)requestDataHm.get("ifscCode")).equals(""))
								{
								//	recvCntrl.receiverDataObj.setMicr(((String)requestDataHm.get("bankBranch")).split("~")[1]);	
									recvCntrl.receiverDataObj.setBankState((String)requestDataHm.get("bankState"));
									recvCntrl.receiverDataObj.setBankCity((String)requestDataHm.get("bankCity"));
									recvCntrl.receiverDataObj.setBankBranch(((String)requestDataHm.get("bankBranch")).split("~")[0]);
									recvCntrl.receiverDataObj.setBankName((String)requestDataHm.get("bankName"));
								}

								recvCntrl.receiverDataObj.setIsPartnerBank("Y");
								recvCntrl.receiverDataObj.setNearestLogisticCity("");
								recvCntrl.receiverDataObj.setRoleIdSender("2");
								recvCntrl.receiverDataObj.setGroupIdRecv((String)requestDataHm.get("groupId"));
								recvCntrl.receiverDataObj.setLoginIdRecv((String)requestDataHm.get("recvNickName"));
								
								trhDataObj.setRecvDataObj(recvCntrl.receiverDataObj);
							}
							else if(trhDataObj.getRequestType().equals("REGISTRATION"))
							{
								rgUserCntrl.rgUserDataObj.setLoggedInGroupId(((String)requestDataHm.get("groupId")).toUpperCase());
								rgUserCntrl.rgUserDataObj.setLoggedInEmailId(((String)requestDataHm.get("loginId")).toUpperCase());
								rgUserCntrl.rgUserDataObj.setHostAddress((String)requestDataHm.get("ipAddress"));
								rgUserCntrl.rgUserDataObj.setHostAddress(((String)requestDataHm.get("ipAddress")).length() > 20 ? ((String)requestDataHm.get("ipAddress")).substring(0,20) : ((String)requestDataHm.get("ipAddress")));

								rgUserCntrl.rgUserDataObj.setGroupId(((String)requestDataHm.get("groupId")).toUpperCase());
								rgUserCntrl.rgUserDataObj.setRoleId("2");
								rgUserCntrl.rgUserDataObj.setRoleType("SEND");

								rgUserCntrl.rgUserDataObj.setLoginId(((String)requestDataHm.get("loginId")).toUpperCase());
								rgUserCntrl.rgUserDataObj.setPassword((String)requestDataHm.get("password"));
								rgUserCntrl.rgUserDataObj.setEmailId(((String)requestDataHm.get("loginId")).toUpperCase());
								rgUserCntrl.rgUserDataObj.setAlternateEmailId("");
								
								rgUserCntrl.rgUserDataObj.setFirstName((String)requestDataHm.get("firstName"));
								rgUserCntrl.rgUserDataObj.setMiddleName((String)requestDataHm.get("middleName"));
								rgUserCntrl.rgUserDataObj.setLastName((String)requestDataHm.get("lastName"));
								rgUserCntrl.rgUserDataObj.setGender((String)requestDataHm.get("gender"));
								rgUserCntrl.rgUserDataObj.setDob((String)requestDataHm.get("dob"));
								
								rgUserCntrl.rgUserDataObj.setTelNo((String)requestDataHm.get("telNo"));
								rgUserCntrl.rgUserDataObj.setFax("");
								rgUserCntrl.rgUserDataObj.setMobile((String)requestDataHm.get("mobileNo"));
								rgUserCntrl.rgUserDataObj.setAddress1((String)requestDataHm.get("houseBldgNo"));
								rgUserCntrl.rgUserDataObj.setAddress2((String)requestDataHm.get("houseBldgName"));
								rgUserCntrl.rgUserDataObj.setAddress3((String)requestDataHm.get("flatNo"));
								
								rgUserCntrl.rgUserDataObj.setStreet((String)requestDataHm.get("street"));
								rgUserCntrl.rgUserDataObj.setCity((String)requestDataHm.get("city"));
								rgUserCntrl.rgUserDataObj.setCountryCode((String)requestDataHm.get("selCountry"));
								rgUserCntrl.rgUserDataObj.setState((String)requestDataHm.get("county"));
								rgUserCntrl.rgUserDataObj.setZip((String)requestDataHm.get("zipCode"));
								
								rgUserCntrl.rgUserDataObj.setPassportNo((String)requestDataHm.get("passportNo"));
								rgUserCntrl.rgUserDataObj.setPassportIssuePlace((String)requestDataHm.get("passportIssuePlace"));
								rgUserCntrl.rgUserDataObj.setPassportExpiryDt((String)requestDataHm.get("passportExpiryDt"));
								rgUserCntrl.rgUserDataObj.setPassportNationality((String)requestDataHm.get("passportNationality"));
								rgUserCntrl.rgUserDataObj.setMrzNo((String)requestDataHm.get("mrzNo"));
								rgUserCntrl.rgUserDataObj.setPassportPersonalNo((String)requestDataHm.get("passportPersonalNo"));
								rgUserCntrl.rgUserDataObj.setDrivingLicenseNo((String)requestDataHm.get("drivingLicenseNo"));
								rgUserCntrl.rgUserDataObj.setNin((String)requestDataHm.get("nin"));
								rgUserCntrl.rgUserDataObj.setSin((String)requestDataHm.get("sin"));
								
								rgUserCntrl.rgUserDataObj.setEducation("");				
								rgUserCntrl.rgUserDataObj.setIndustry("");				
								rgUserCntrl.rgUserDataObj.setIncome("");
								rgUserCntrl.rgUserDataObj.setMarketingRef((String)requestDataHm.get("mktRefDropDown")+"~"+(String)requestDataHm.get("mktRef"));
								rgUserCntrl.rgUserDataObj.setPeriodicUpdates((String)requestDataHm.get("periodicUpdates"));

								rgUserCntrl.rgUserDataObj.setAddress4("");

								if(!((String)requestDataHm.get("euroCountry")).equals(""))
								{
									rgUserCntrl.rgUserDataObj.setAddress5((String)requestDataHm.get("euroCountry"));
								}
								else
								{
									rgUserCntrl.rgUserDataObj.setAddress5("");
								}
								
								rgUserCntrl.rgUserDataObj.setRegRecordStatus((String)requestDataHm.get("regRecordStatus"));

								rgUserCntrl.rgUserDataObj.setUniqueIdentifierType("");
								rgUserCntrl.rgUserDataObj.setUniqueIdentifierValue("");
								rgUserCntrl.rgUserDataObj.setPageReferer("");
								rgUserCntrl.rgUserDataObj.setRecvCountryCode((String)requestDataHm.get("recvCountry"));

								trhDataObj.setRgUserDataObj(rgUserCntrl.rgUserDataObj);
							}
							else if(trhDataObj.getRequestType().equals("ACHACCADD"))
							{
								txnCntrlAch.txnDataObj.setSendGroupId(((String)requestDataHm.get("groupId")).toUpperCase());
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									txnCntrlAch.txnDataObj.setSendUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4031 ERROR: getUserId() Add Account ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								txnCntrlAch.txnDataObj.setSendLoginId(((String)requestDataHm.get("loginId")).toUpperCase());
								txnCntrlAch.txnDataObj.setSendRoleId("2");
								txnCntrlAch.txnDataObj.setSendRoleType("SEND");
								txnCntrlAch.txnDataObj.setAchAccountHolder((String)requestDataHm.get("accHolder"));
								txnCntrlAch.txnDataObj.setAchBankName((String)requestDataHm.get("bankName"));
								txnCntrlAch.txnDataObj.setRoutingNo((String)requestDataHm.get("routingNo"));
								txnCntrlAch.txnDataObj.setAchAccountNo((String)requestDataHm.get("achAccNo"));
								txnCntrlAch.txnDataObj.setAchAccountType((String)requestDataHm.get("achAccType"));
								txnCntrlAch.txnDataObj.setSendCountryCode((String)requestDataHm.get("sendCountry"));
								txnCntrlAch.txnDataObj.setSendCurrencyCode((String)requestDataHm.get("sendCurrency"));
								
								//if(((String)requestDataHm.get("sendCountry")).equals("US"))
									txnCntrlAch.txnDataObj.setSsn((String)requestDataHm.get("ssn"));
								
							  	//if(((String)requestDataHm.get("sendCountry")).equals("CA"))
									txnCntrlAch.txnDataObj.setSin((String)requestDataHm.get("sin"));
									
								trhDataObj.setTxnDataObj(txnCntrlAch.txnDataObj);
							}
							else if(trhDataObj.getRequestType().equals("ACHACCLIST"))
							{
								trhDataObj.setLoginId((String)requestDataHm.get("loginId"));
								trhDataObj.setCountry((String)requestDataHm.get("selCountry"));
								trhDataObj.setStartIndex((String)requestDataHm.get("startIndex"));
							}
							else if(trhDataObj.getRequestType().equals("GETRECVLIST") || trhDataObj.getRequestType().equals("IDCHECK"))
							{
								if(trhDataObj.getRequestType().equals("IDCHECK"))
									trhDataObj.setCountry((String)requestDataHm.get("country"));

								if(trhDataObj.getRequestType().equals("GETRECVLIST"))
									trhDataObj.setStartIndex((String)requestDataHm.get("startIndex"));

								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4031 ERROR: getUserId() Get Receiver List ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
							}
							else if(trhDataObj.getRequestType().equals("ACHACCVERIFY"))
							{
								String amount1 = ((String)requestDataHm.get("amount1")).equals("") ? "0.00" : (String)requestDataHm.get("amount1");
								String amount2 = ((String)requestDataHm.get("amount2")).equals("") ? "0.00" : (String)requestDataHm.get("amount2");
								String amount3 = ((String)requestDataHm.get("amount3")).equals("") ? "0.00" : (String)requestDataHm.get("amount3");

								txnCntrlAch.txnDataObj.setSendGroupId(((String)requestDataHm.get("groupId")).toUpperCase());
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									txnCntrlAch.txnDataObj.setSendUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4031 ERROR: getUserId() Account Verify ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								txnCntrlAch.txnDataObj.setSendLoginId(((String)requestDataHm.get("loginId")).toUpperCase());
								txnCntrlAch.txnDataObj.setSendRoleId("2");
								txnCntrlAch.txnDataObj.setSendRoleType("SEND");
								txnCntrlAch.txnDataObj.setAchAccId((String)requestDataHm.get("achAccId"));
								txnCntrlAch.txnDataObj.setAmount1(amount1);
								txnCntrlAch.txnDataObj.setAmount2(amount2);
								txnCntrlAch.txnDataObj.setAmount3(amount3);
								
								trhDataObj.setTxnDataObj(txnCntrlAch.txnDataObj);
							}			
							else if(trhDataObj.getRequestType().equals("SMSTRANSFER") || trhDataObj.getRequestType().equals("OTPCONFIRM") || trhDataObj.getRequestType().equals("LASTTXN"))
							{
								trhDataObj.setSmsMobile((String)requestDataHm.get("smsMobile"));
								trhDataObj.setSmsMessage((String)requestDataHm.get("smsMessage"));												
							}
							else if(trhDataObj.getRequestType().equals("PERSONALINFOEDIT"))
							{
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4048 ERROR: getUserId() Edit Profile", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								trhDataObj.setPhoneNo((String)requestDataHm.get("telNo"));
								trhDataObj.setMobileNo((String)requestDataHm.get("mobile"));
								rgUserCntrl.rgUserDataObj.setIndustry((String)requestDataHm.get("industry"));
								rgUserCntrl.rgUserDataObj.setIncome((String)requestDataHm.get("income"));
								
								trhDataObj.setRgUserDataObj(rgUserCntrl.rgUserDataObj);
							}
							else if(trhDataObj.getRequestType().equals("SCHEDULEREMINDER"))
							{
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4072 ERROR: getUserId() Schedule Reminder", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								trhDataObj.setSendCountry((String)requestDataHm.get("sendCountry"));
								trhDataObj.setRecvCountry((String)requestDataHm.get("recvCountry"));
								trhDataObj.setSendMode((String)requestDataHm.get("sendMode"));
								trhDataObj.setReceiver((String)requestDataHm.get("receiver"));
								trhDataObj.setAmount((String)requestDataHm.get("amount"));
								trhDataObj.setBankName((String)requestDataHm.get("bankName"));
								trhDataObj.setAccountNo((String)requestDataHm.get("accountNo"));
								trhDataObj.setNoOfTxn((String)requestDataHm.get("noOfTxn"));
								trhDataObj.setFrequency((String)requestDataHm.get("frequency"));
								trhDataObj.setBookingDate((String)requestDataHm.get("startDate"));
								trhDataObj.setPurpose((String)requestDataHm.get("purpose"));
								trhDataObj.setPersonalMessage((String)requestDataHm.get("message"));
							}
							else if(trhDataObj.getRequestType().equals("SCHEDULEREMITTANCE"))
							{
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4076 ERROR: getUserId() Schedule Remittance", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								trhDataObj.setSendCountry((String)requestDataHm.get("sendCountry"));
								trhDataObj.setSendMode((String)requestDataHm.get("sendMode"));
								trhDataObj.setReceiver((String)requestDataHm.get("receiver"));
								trhDataObj.setAmount((String)requestDataHm.get("amount"));
								trhDataObj.setAchAccount((String)requestDataHm.get("achAccount"));
								trhDataObj.setNoOfTxn((String)requestDataHm.get("noOfTxn"));
								trhDataObj.setFrequency((String)requestDataHm.get("frequency"));
								trhDataObj.setBookingDate((String)requestDataHm.get("startDate"));
								trhDataObj.setPurpose((String)requestDataHm.get("purpose"));
								trhDataObj.setPersonalMessage((String)requestDataHm.get("message"));
							}
							else if(trhDataObj.getRequestType().equals("QUICKTRANSFER"))
							{
								if(trhDataObj.getLoginId().equals("DUMMYLOGINID"))
								{
									trhDataObj.setUserId("DUMMYUSERID");
								}
								else
								{
									try
									{
										userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
										trhDataObj.setUserId(userId);
									}
									catch(Throwable t)
									{
										Logger.log("4052 ERROR: getUserId() Quick Transfer", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
									}
								}
								
								trhDataObj.setSendMode((String)requestDataHm.get("sendMode"));
								trhDataObj.setReceiver((String)requestDataHm.get("receiver"));
								trhDataObj.setRecvMode((String)requestDataHm.get("deliveryOption"));
								trhDataObj.setSendCountry((String)requestDataHm.get("sendCountry"));
								trhDataObj.setRecvCountry((String)requestDataHm.get("recvCountry"));
								
								trhDataObj.setAmount((String)requestDataHm.get("amount"));
								trhDataObj.setDestAmount((String)requestDataHm.get("destAmount"));
							}
							else if(trhDataObj.getRequestType().equals("RECEIVERREMOVE") || trhDataObj.getRequestType().equals("GETRECVEDIT"))
							{
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4056 ERROR: getUserId() " + trhDataObj.getRequestType(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								trhDataObj.setRecvNickName((String)requestDataHm.get("recvNickName"));
							}
							else if(trhDataObj.getRequestType().equals("FORGOTPASSWORD") || trhDataObj.getRequestType().equals("UNLOCKACCOUNT"))
							{
								trhDataObj.setRoleType("SEND");
								trhDataObj.setDob((String)requestDataHm.get("dob"));
							}
							else if(trhDataObj.getRequestType().equals("CHANGEPASSWORD"))
							{
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4067 ERROR: getUserId() Change Password", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								trhDataObj.setRoleType((String)requestDataHm.get("roleType"));
								trhDataObj.setPassword((String)requestDataHm.get("password"));
								trhDataObj.setNewPassword((String)requestDataHm.get("newPassword"));
							}
							else if(trhDataObj.getRequestType().equals("RACB"))
							{
								trhDataObj.setFirstName((String)requestDataHm.get("fullName"));
								trhDataObj.setCountry((String)requestDataHm.get("country"));
								trhDataObj.setPhoneNo((String)requestDataHm.get("telNo"));
							}
							else if(trhDataObj.getRequestType().equals("FEEDBACK"))
							{
								trhDataObj.setFirstName((String)requestDataHm.get("name"));
								trhDataObj.setCountry((String)requestDataHm.get("country"));
								trhDataObj.setEmail((String)requestDataHm.get("email"));
								trhDataObj.setMobileNo((String)requestDataHm.get("mobile"));
								trhDataObj.setPersonalMessage((String)requestDataHm.get("feedback"));
								trhDataObj.setStatusDesc((String)requestDataHm.get("answers") + " ~");
							}
							else if(trhDataObj.getRequestType().equals("TRANSACTIONLIST"))
							{
								trhDataObj.setRgtn((String)requestDataHm.get("rgtn"));
								trhDataObj.setRecvNickName((String)requestDataHm.get("recvNickName"));
								trhDataObj.setStatus((String)requestDataHm.get("status"));
								trhDataObj.setBookingDate((String)requestDataHm.get("bookingDate"));
								trhDataObj.setStartIndex((String)requestDataHm.get("startIndex"));
							}
							else if(trhDataObj.getRequestType().equals("SCHEDULEREMINDERLIST") || trhDataObj.getRequestType().equals("SCHEDULEREMITTANCELIST"))
							{
								trhDataObj.setRoleId((String)requestDataHm.get("roleId"));
								trhDataObj.setStartIndex((String)requestDataHm.get("startIndex"));
								
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4097 ERROR: getUserId() " + trhDataObj.getRequestType(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
							}
							else if(trhDataObj.getRequestType().equals("NOTIFICATIONS"))
							{
								trhDataObj.setNotificationType((String)requestDataHm.get("notificationType"));
								trhDataObj.setSubNotification((String)requestDataHm.get("subNotification") == null ? "" : (String)requestDataHm.get("subNotification") );
							}
							else if(trhDataObj.getRequestType().equals("REFERFRIENDLIST") || trhDataObj.getRequestType().equals("REPEATREMITTANCELIST"))
							{
								trhDataObj.setStartIndex((String)requestDataHm.get("startIndex"));
							}
							else if(trhDataObj.getRequestType().equals("FILEUPLOAD"))
							{
								//commented in jsp
								trhDataObj.setDocType((String)requestDataHm.get("docType"));
								trhDataObj.setDocExtn((String)requestDataHm.get("docExtn"));
								trhDataObj.setDocFileName((String)requestDataHm.get("docFileName"));
								trhDataObj.setDocFileSize((String)requestDataHm.get("docFileSize"));
								trhDataObj.setDocFile((String)requestDataHm.get("docFile"));

								//FILEUPLOAD variables //uncommented in jsp
								/*docTypeFlUp = (String)requestDataHm.get("docType") == null ? "" : (String)requestDataHm.get("docType");
								docExtnFlUp = (String)requestDataHm.get("docExtn") == null ? "" : (String)requestDataHm.get("docExtn");
								docFileNameFlUp = (String)requestDataHm.get("docFileName") == null ? "" : (String)requestDataHm.get("docFileName");
								docFileSizeFlUp = (String)requestDataHm.get("docFileSize") == null ? "" : (String)requestDataHm.get("docFileSize");
								docFileFlUp = (String)requestDataHm.get("docFile") == null ? "" : (String)requestDataHm.get("docFile");*/
								//FILEUPLOAD variables 
							}
							else if(trhDataObj.getRequestType().equals("DOCUPLOADLIST"))
							{
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4031 ERROR: getUserId() Get DOCUPLOADLIST", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
							}
							else if(trhDataObj.getRequestType().equals("ONECARDTXN"))
							{	
								String firstName = "" , middleName = "" , lastName = "";

								trhDataObj.setLoginId(((String)requestDataHm.get("sendEmailId")).toUpperCase());
								
								String name = (String)requestDataHm.get("sendName") == null ? "" : ((String)requestDataHm.get("sendName")).toUpperCase();

								String nameArr [] = name.split(" ");

								if(nameArr.length == 2)
								{
									firstName = nameArr[0];
									lastName = nameArr[1];
								}

								if(nameArr.length == 3)
								{
									firstName = nameArr[0];
									middleName = nameArr[1];
									lastName = nameArr[2];
								}

								if(nameArr.length == 1)
								{
									firstName = nameArr[0];
								}

								trhDataObj.setFirstName(firstName);
								trhDataObj.setMiddleName(middleName);
								trhDataObj.setLastName(lastName);

								trhDataObj.setMobileNo(((String)requestDataHm.get("sendMobile")) == null ? "" : ((String)requestDataHm.get("sendMobile")));
								trhDataObj.setSendCountry(((String)requestDataHm.get("sendCountry")) == null ? "" : ((String)requestDataHm.get("sendCountry")));
								trhDataObj.setSendCurrency(((String)requestDataHm.get("sendCurrency")) == null ? "" : ((String)requestDataHm.get("sendCurrency")));
								trhDataObj.setAmount(((String)requestDataHm.get("transferAmount")) == null ? "" : ((String)requestDataHm.get("transferAmount")));
								trhDataObj.setFee(((String)requestDataHm.get("transferFees")) == null ? "" : ((String)requestDataHm.get("transferFees")));
								trhDataObj.setCurrencyRate(((String)requestDataHm.get("transferExRate")) == null ? "" : ((String)requestDataHm.get("transferExRate")));
								trhDataObj.setPurpose(((String)requestDataHm.get("purpose")) == null ? "" : ((String)requestDataHm.get("purpose")));
								trhDataObj.setRecvCountry(((String)requestDataHm.get("recvCountry")) == null ? "" : ((String)requestDataHm.get("recvCountry")));
								trhDataObj.setCurrencyCode(((String)requestDataHm.get("recvCurrency")) == null ? "" : ((String)requestDataHm.get("recvCurrency")));

								trhDataObj.setGender(((String)requestDataHm.get("sendGender")) == null ? "" : ((String)requestDataHm.get("sendGender")));
								trhDataObj.setDob(((String)requestDataHm.get("sendDob")) == null ? "" : ((String)requestDataHm.get("sendDob")));
								trhDataObj.setAddress1(((String)requestDataHm.get("sendAddress1")) == null ? "" : ((String)requestDataHm.get("sendAddress1")));
								trhDataObj.setAddress2(((String)requestDataHm.get("sendAddress2")) == null ? "" : ((String)requestDataHm.get("sendAddress2")));
								trhDataObj.setSendMode(((String)requestDataHm.get("transferMethod")) == null ? "" : ((String)requestDataHm.get("transferMethod")));
								trhDataObj.setBookingDate(((String)requestDataHm.get("transferDate")) == null ? "" : ((String)requestDataHm.get("transferDate")));
								
								// Recv
								recvCntrl.receiverDataObj.setEmailId(((String)requestDataHm.get("recvEmailId")) == null ? "" : ((String)requestDataHm.get("recvEmailId")));

								recvCntrl.receiverDataObj.setNickName(((String)requestDataHm.get("recvNickName")) == null ? "" : ((String)requestDataHm.get("recvNickName")));
								
								firstName = "" ; middleName = "" ; lastName = ""; name = "";

								name = (String)requestDataHm.get("recvName") == null ? "" : ((String)requestDataHm.get("recvName")).toUpperCase();

								nameArr = name.split(" ");

								if(nameArr.length == 2)
								{
									firstName = nameArr[0];
									lastName = nameArr[1];
								}
								if(nameArr.length == 3)
								{
									firstName = nameArr[0];
									middleName = nameArr[1];
									lastName = nameArr[2];
								}
								if(nameArr.length == 1)
								{
									firstName = nameArr[0];
								}
								
								recvCntrl.receiverDataObj.setFirstName(firstName);
								recvCntrl.receiverDataObj.setMiddleName(middleName);
								recvCntrl.receiverDataObj.setLastName(lastName);

								recvCntrl.receiverDataObj.setAddress1((String)requestDataHm.get("recvAddress") == null ? "" : (String)requestDataHm.get("recvAddress"));

								recvCntrl.receiverDataObj.setCity((String)requestDataHm.get("recvCity") == null ? "" : (String)requestDataHm.get("recvCity"));
								recvCntrl.receiverDataObj.setState((String)requestDataHm.get("recvState") == null ? "" : (String)requestDataHm.get("recvState"));
								recvCntrl.receiverDataObj.setPincode((String)requestDataHm.get("recvPinCode") == null ? "" : (String)requestDataHm.get("recvPinCode"));
								recvCntrl.receiverDataObj.setMobile((String)requestDataHm.get("recvMobile") == null ? "" : (String)requestDataHm.get("recvMobile"));
								recvCntrl.receiverDataObj.setAccNumber((String)requestDataHm.get("recvAccNo") == null ? "" : (String)requestDataHm.get("recvAccNo"));
								recvCntrl.receiverDataObj.setAccType((String)requestDataHm.get("recvAccType") == null ? "" : (String)requestDataHm.get("recvAccType"));
								recvCntrl.receiverDataObj.setMicr((String)requestDataHm.get("recvIFSCCode") == null ? "" : (String)requestDataHm.get("recvIFSCCode"));
								recvCntrl.receiverDataObj.setBankName((String)requestDataHm.get("recvBankName") == null ? "" : (String)requestDataHm.get("recvBankName"));
								recvCntrl.receiverDataObj.setBankBranch((String)requestDataHm.get("recvBankBranch") == null ? "" : (String)requestDataHm.get("recvBankBranch"));
								recvCntrl.receiverDataObj.setBankState((String)requestDataHm.get("recvBankBranchState") == null ? "" : (String)requestDataHm.get("recvBankBranchState"));
								recvCntrl.receiverDataObj.setBankCity((String)requestDataHm.get("recvBankBranchCity") == null ? "" : (String)requestDataHm.get("recvBankBranchCity"));

								trhDataObj.setRecvDataObj(recvCntrl.receiverDataObj);
								// Recv

								/*//ONECARDTXN variables
								trackingNumber = (String)requestDataHm.get("trackingNumber") == null ? "" : (String)requestDataHm.get("trackingNumber");
								oneCardId = (String)requestDataHm.get("oneCardId") == null ? "" : (String)requestDataHm.get("oneCardId");
								
								field1 = (String)requestDataHm.get("field1") == null ? "" : (String)requestDataHm.get("field1");
								field2 = (String)requestDataHm.get("field2") == null ? "" : (String)requestDataHm.get("field2");
								field3 = (String)requestDataHm.get("field3") == null ? "" : (String)requestDataHm.get("field3");
								field4 = (String)requestDataHm.get("field4") == null ? "" : (String)requestDataHm.get("field4");
								field5 = (String)requestDataHm.get("field5") == null ? "" : (String)requestDataHm.get("field5");

								sendCity = (String)requestDataHm.get("sendCity") == null ? "" : (String)requestDataHm.get("sendCity");
								sendState = (String)requestDataHm.get("sendState") == null ? "" : (String)requestDataHm.get("sendState");
								sendZipCode = (String)requestDataHm.get("sendZipCode") == null ? "" : (String)requestDataHm.get("sendZipCode");
								sendSSN = (String)requestDataHm.get("sendSSN") == null ? "" : (String)requestDataHm.get("sendSSN");
								//ONECARDTXN variables*/
								
								//ONECARDTXN setters
								trhDataObj.setTrackingNumber((String)requestDataHm.get("trackingNumber") == null ? "" : (String)requestDataHm.get("trackingNumber"));
								trhDataObj.setOneCardId((String)requestDataHm.get("oneCardId") == null ? "" : (String)requestDataHm.get("oneCardId"));
								
								trhDataObj.setField1((String)requestDataHm.get("field1") == null ? "" : (String)requestDataHm.get("field1"));
								trhDataObj.setField2((String)requestDataHm.get("field2") == null ? "" : (String)requestDataHm.get("field2"));
								trhDataObj.setField3((String)requestDataHm.get("field3") == null ? "" : (String)requestDataHm.get("field3"));
								trhDataObj.setField4((String)requestDataHm.get("field4") == null ? "" : (String)requestDataHm.get("field4"));
								trhDataObj.setField5((String)requestDataHm.get("field5") == null ? "" : (String)requestDataHm.get("field5"));
								
								trhDataObj.setSendCity((String)requestDataHm.get("sendCity") == null ? "" : (String)requestDataHm.get("sendCity"));
								trhDataObj.setSendState((String)requestDataHm.get("sendState") == null ? "" : (String)requestDataHm.get("sendState"));
								trhDataObj.setSendZipCode((String)requestDataHm.get("sendZipCode") == null ? "" : (String)requestDataHm.get("sendZipCode"));
								trhDataObj.setSendSSN((String)requestDataHm.get("sendSSN") == null ? "" : (String)requestDataHm.get("sendSSN"));
								//ONECARDTXN setters
							}
							
						}
						else
						{
							errCode	= "2062";
							errMsg = "Invalid Request Type";
							Logger.log("2062 Invalid Request Type  requestHandlerDataObject requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestedGroupId);
						}
					}
					catch(Exception e)
					{
						errCode	= "2061";
						errMsg = "Error in mapping request data";
						Logger.log("2061 Error in defining  requestHandlerDataObject requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
					}
				}
				//****************** Store Data in requestHandlerDataObject ******************
				
				//****************** Validate Data in requestHandlerDataObject ******************
				boolean isValidateFlag = false;
				
				if(errCode.equals(""))
				{
					LinkedHashMap htSiteValidation = null;

					try
					{				
						htSiteValidation = trp.checkServerSideValidation(trhDataObj);
					}
					catch(Throwable t)
					{
						errCode	= "2071";
						errMsg = "Error in Server Side Validation";
						Logger.log("2071 Error in Server Side Validation requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
					}
				
					if(htSiteValidation != null && htSiteValidation.size() > 0)
					{
						Set<String> set = htSiteValidation.keySet();
						
					    Iterator<String> itr = set.iterator();
					    String validationErrors = ""; 
					    while (itr.hasNext()) {
					    	validationErrors =  validationErrors + htSiteValidation.get(itr.next()) + "\n";
					    }

					    Logger.log("Site Validation error for \n Error : " + validationErrors, "getTxnRequestHandler.jsp", "SiteValidation", null, Logger.WARNING, requestedGroupId);
						errCode	= "2072";
						errMsg = validationErrors; //"Data Validation Fail. Errors :\n" 
						Logger.log("2072 Error in Server Side Validation requestDataHm : " + requestDataHm + "\nvalidationErrors : " + validationErrors, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestedGroupId);
						trhDataObj.setSmsMessage(validationErrors);
					}	
					
					htSiteValidation = null;
				}
				//****************** Validate Data in requestHandlerDataObject ******************

				//****************** Store Data in Request Table ******************
				if(errCode.equals(""))
				{
					insertResult = -1;			

					try
					{	
						insertResult = trp.insertTransferRequestData(trhDataObj);	
					}
					catch(Throwable t)
					{				
						insertResult = -1;
						errCode	= "2081";
						errMsg = "Error in Logging request information";
						Logger.log("2081 Error in Processing tranferRequest : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);		
					}

					if(insertResult == -1)
					{
						errCode	= "2082"; 
						errMsg = "Logging request information Fail";
						Logger.log("2082 Error in inserting tranferRequest : " + requestData + " dataFormat : " + dataFormat + " webName : " + webName + " ipAddress : " +ipAddress, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR, requestedGroupId);
					}
					else
					{
						trhDataObj.setTrdId("" +insertResult);
						trhDataObj.setResponseType(trhDataObj.getRequestType());
					}
				}
				//****************** Store Data in Request Table ******************
				
				//****************** Verify Data in requestHandlerDataObject ******************
				if(errCode.equals(""))
				{
					if(trhDataObj.getRequestType().equals("SMSTRANSFER")|| trhDataObj.getRequestType().equals("OTPCONFIRM") || trhDataObj.getRequestType().equals("LASTTXN"))
					{
						ArrayList result = new ArrayList();					
						
						result.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
						result.add(trhDataObj.getSmsMobile());
						result.add("R");
						result.add(trhDataObj.getChannelId());
								
						try
						{
							result = trp.getSMSRemitUserDetails(result);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getSMSRemitUserDetails. " , "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							errCode = "9001";
							errMsg = "Error in getSMSRemitUserDetails";									
						}

						if(result!=null && result.size()>0)
						{		
							String[] temp = (String[])result.get(0);
							trhDataObj.setLoginId(temp[3]);
							trhDataObj.setUserId(temp[2]);
							trhDataObj.setSmsRemitUsrId(temp[0]);
							txnCntrlAch.txnDataObj.setAchAccId(temp[4] == null ? "" : temp[4]);
						}
						else
						{
							errCode = "4039";
							errMsg = "Sorry, you are not registered for remittance using SMS. Please visit www.remitguru.com to register.";		
							trhDataObj.setSmsMessage("Sorry, you are not registered for remittance using SMS. Please visit www.remitguru.com to register.");
						}	
					}
					else if(trhDataObj.getRequestType().equalsIgnoreCase("TRANSACTION"))
					{
						//txnblock check
						String txnBlockFlag = "Y";

						ArrayList resultAccessFlags = new ArrayList();
						try
						{
							resultAccessFlags = rgUserCntrl.getAccessFlagsForSender(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getUserId(), trhDataObj.getLoginId()); //rgUserCntrl

							if(resultAccessFlags != null && resultAccessFlags.size() > 0)
							{
								String [] temp	= (String [])resultAccessFlags.get(0);
								txnBlockFlag	= temp[3];
								Logger.log("trhDataObj.getLoginId() : " + trhDataObj.getLoginId() + "  txnBlockFlag "+txnBlockFlag, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
							}
						}
						catch(Throwable t)
						{
							//msg = "Error: Could not check details " ;
							Logger.log("getAccessFlagsForSender trhDataObj.getLoginId() : " + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
						}
						
						if(txnBlockFlag.equals("N"))
						{
						if(trhDataObj.getPromoCode()!=null && !trhDataObj.getPromoCode().equals(""))
						{
							ArrayList promoDetails = new ArrayList();
							ArrayList userDtls = new ArrayList();
							
							PromoCodeController promoCodeCntrl = new PromoCodeController();
							String marketingRef = "";
							try
							{
									promoDetails = promoCodeCntrl.getPromoDetailsWithPromoCode(trhDataObj.getPromoCode(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							}
							catch(Throwable t)
							{
								Logger.log("getPromoDetailsWithPromoCode error ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							try
							{
									userDtls  = rgUserCntrl.getSenderDetails(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(),trhDataObj.getUserId());
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: Could Not Get Records By getSenderDetails()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);	
							}
	
							if(userDtls != null && userDtls.size() > 0)
							{
								String [] temp	= (String [])userDtls.get(0);  
								marketingRef= (temp[16] == null) ? "" : temp[16];
							}
							
							if((promoDetails!=null && promoDetails.size() >0))
							{
								if(trhDataObj.getPromoCode().equals("RAF~" + (trhDataObj.getSendCountry().split("-"))[0] + "~" + trhDataObj.getSendCountry().split("-")[1] + "~" + trhDataObj.getRecvCountry().split("-")[0] + "~" + trhDataObj.getRecvCountry().split("-")[1]) && (marketingRef.indexOf("~") > -1 && !(marketingRef.split("~")[0]).equals("ReferFriend")))
								{							
									errCode = "2083";
									errMsg = "Promo Code not applicable to this user.";		
										Logger.log("Promo Code not applicable to this user!\nUser : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + "\t" + trhDataObj.getLoginId() + " entered promo: " + trhDataObj.getPromoCode(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);							
								}					
							}
							else
							{		
								errCode = "2084";
								errMsg = "Promo Code Invalid";	
									Logger.log("Promo Code invalid!\nUser : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + "\t" + trhDataObj.getLoginId() + " entered promo: " + trhDataObj.getPromoCode(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
							}
							}
						}
						else
						{
							errCode = "5000";
							errMsg = "We are sorry for the inconvenience caused to you. You will not be able to make remittance transfers since this login ID is inactive. Please contact our customer support team for more details.";	
							Logger.log("transaction blocked!\nUser : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + "\t" + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
						}
					}
				}

				if(errCode.equals(""))
				{
					boolean isRequestIdPresent	= false;
					boolean isGroupIdProper		= false;

					try
					{			
						try
						{
							isGroupIdProper = rgUserCntrl.isGroupExists(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
						}
						catch(Throwable t)
						{
							isGroupIdProper	= false;
						}
						
						try 
						{
							isRequestIdPresent	= trp.isRequestIDExists(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getRequestId());
						} 
						catch (Throwable t) 
						{
							Logger.log("Error in isRequestIDExists trhDataObj : " + trhDataObj, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
						}

						if(!isGroupIdProper)
						{	
							Logger.log("3002 Site Validation error for groupId : "+trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()+" isGroupIdProper : "+isGroupIdProper, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR, requestedGroupId);
							errCode	= "3002"; //tbd
							errMsg = "Invalid Group ID";
						}
						else if(isRequestIdPresent)
						{	
							Logger.log("3003 Site Validation error for groupId : "+trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()+" getRequestId : "+trhDataObj.getRequestId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR, requestedGroupId);
							errCode	= "3003"; //tbd
							errMsg = "Duplicate Request ID";
						}				
						else if((validChannelIds).indexOf(","+trhDataObj.getChannelId().toUpperCase()+",") == -1)
						{
							Logger.log("3004 Site Validation error for groupId : "+trhDataObj.getGroupId()+" getRequestId : "+trhDataObj.getRequestId() + " channelId : " +trhDataObj.getChannelId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR, requestedGroupId);
							errCode	= "3004"; //tbd
							errMsg = "Invalid Channel ID";
						}				 
						else if((validClientIds).indexOf(","+trhDataObj.getClientId().toUpperCase()+",") == -1)
						{
							Logger.log("3005 Site Validation error for groupId : "+trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()+" getRequestId : "+trhDataObj.getRequestId() + " getClientId : " +trhDataObj.getClientId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR, requestedGroupId);
							errCode	= "3005"; //tbd
							errMsg = "Invalid Client ID";
						}	
						
						try
						{
							userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
							trhDataObj.setUserId(userId);
						}
						catch(Throwable t)
						{
							Logger.log("3006 ERROR: getUserId() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
						}					
						
						if((!trhDataObj.getRequestType().equals("LOGIN") && !trhDataObj.getRequestType().equals("EXCHANGERATE") && !trhDataObj.getRequestType().equals("COUNTRY") && !trhDataObj.getRequestType().equals("REFERFRIEND") && !trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS") && !trhDataObj.getRequestType().equals("CONTACTME") && !trhDataObj.getRequestType().equals("REGISTRATION") && !trhDataObj.getRequestType().equals("SMSTRANSFER") && !trhDataObj.getRequestType().equals("OTPCONFIRM") && !trhDataObj.getRequestType().equals("IPCOUNTRYCHECK") && !trhDataObj.getRequestType().equals("QUICKTRANSFER") && !trhDataObj.getRequestType().equals("FORGOTPASSWORD") && !trhDataObj.getRequestType().equals("UNLOCKACCOUNT") && !trhDataObj.getRequestType().equals("LASTTXN") && !trhDataObj.getRequestType().equals("GETRGTNDETAILS") && !trhDataObj.getRequestType().equals("RACB")  && !trhDataObj.getRequestType().equals("NOTIFICATIONS") && !trhDataObj.getRequestType().equals("FEEDBACK") && !trhDataObj.getRequestType().equals("LOGINCHECK") && !trhDataObj.getRequestType().equals("ONECARDTXN")) || ((trhDataObj.getRequestType().equals("QUICKTRANSFER") && !trhDataObj.getLoginId().equals("DUMMYLOGINID")) || ((trhDataObj.getRequestType().equals("GETRGTNDETAILS") || trhDataObj.getRequestType().equals("RACB") || trhDataObj.getRequestType().equals("FEEDBACK")) && trhDataObj.getSessionId() != null)))
						{
							try
							{
								if(!trp.checkISLoggedIn(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId(), trhDataObj.getSessionId()))
								{
									Logger.log("3007 Not Logged In error for requestDataHm : "+requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.ERROR, requestedGroupId);
									errCode	= "3007"; //tbd
									errMsg = "Not Logged In";
								}								
							}
							catch(Throwable t)
							{
								Logger.log("3008 Not Logged In ERROR: checkISLoggedIn()  requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
						}						
						else if(trhDataObj.getRequestType().equals("SMSTRANSFER"))
						{							
							ArrayList nickNameDetails = new ArrayList();
							String[] messageArr = trhDataObj.getSmsMessage().split(" ");
							try
							{
								nickNameDetails	= recvCntrl.getNickNameDetails(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getUserId(), "", messageArr[3]);		
							}
							catch(Throwable t)
							{	
								Logger.log("Error in getNickNameDetails.", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								errCode = "9002";
								errMsg = "Error in getNickNameDetails";								
							}
							
							if (nickNameDetails != null && nickNameDetails.size() > 0)
							{
								txnCntrlAch.txnDataObj.setRecvNickName(((String[])nickNameDetails.get(0))[0]);								
								String sendCurrency = messageArr[2] != null ? messageArr[2].trim() : ""; 
								trhDataObj.setSendCurrency(sendCurrency);
							}	
							else
							{
								errCode = "4040";
								errMsg = "No nickname details found for " + messageArr[3];
								trhDataObj.setSmsMessage("Invalid receiver. Please send correct request.");
							}						
						}						
						else if(trhDataObj.getRequestType().equals("OTPCONFIRM"))
						{			
							String[] messageArr = trhDataObj.getSmsMessage().split(" ");
							ArrayList reqResult = new ArrayList();						
							
							reqResult.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							reqResult.add(trhDataObj.getSmsMobile());
							reqResult.add("P");
							reqResult.add("");
							reqResult.add("");
							reqResult.add(trhDataObj.getChannelId());
							
							try
							{
								reqResult = trp.getSMSTransferRequestDtls(reqResult);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getSMSTransferRequestDtls. " , "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							if(reqResult!=null && reqResult.size()>0)
							{
								String[] reqTemp = (String[])reqResult.get(0);
								trhDataObj.setSmsRemitTxnId(reqTemp[0]);
								trhDataObj.setSmsRemitUsrId(reqTemp[1]);
								trhDataObj.setSendCurrency(reqTemp[9]);
								txnCntrlAch.txnDataObj.setRecvNickName(reqTemp[10]);
								trhDataObj.setAmount(reqTemp[8]);								
							}
							else
							{
								errCode = "2073";
								errMsg = "No pending transfer request found for the user.";
								trhDataObj.setSmsMessage("Unable to process your request. Please login to www.remitguru.com for details.");
							}
							if(!messageArr[0].equalsIgnoreCase("YESGURU"))
							{									
								try
								{
									int updateRes = trp.updateSMSTransferRequestDtlsStatusById(trhDataObj.getSmsRemitTxnId(),"I",trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
								}
								catch(Throwable t)
								{
									Logger.log("Error in updateSMSTransferRequestDtlsStatusById to Invalid", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
									errCode = "9003";
									errMsg = "Error in updateSMSTransferRequestDtlsStatusById to Invalid";									
								}
								
								errCode = "4042";
								errMsg = "User reply : " + messageArr[0];	
								trhDataObj.setSmsMessage("Unable to process your request. Please login to www.remitguru.com for details.");
							}
													
						}
						//else check for sessionId and status 						
					}
					catch(Exception e)
					{
						errCode	= "3001";
						errMsg = "Not a valid Data";
						Logger.log("3001 Error in Data Validity requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
					}
				}
				//****************** Verify Data in requestHandlerDataObject ******************
				
				//****************** Process Request ******************
				if(errCode.equals(""))
				{
					/* Record Per Page */

					String recPerPgProp =  EnvProperties.getPropertyValue("API_RECPERPAGE") == null ? "" : EnvProperties.getPropertyValue("API_RECPERPAGE");

					Logger.log("recPerPgProp:" + recPerPgProp, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);

					String [] recPerPgStrArr = recPerPgProp.split(",");

					String recPerPgStr = "" ;

					for(String rec : recPerPgStrArr)
					{
						String chnldRecArr [] = rec.split("~");

						if(chnldRecArr.length >= 2)
						{
							if(trhDataObj.getChannelId().equals(chnldRecArr[0]))
							{
								recPerPgStr = chnldRecArr[1];
								break;
							}
						}
					}

					int recPerPg = 5;

					try
					{
						recPerPg = Integer.parseInt(recPerPgStr);
					}
					catch(Throwable t)
					{
						Logger.log("Invalid Record Page Size recPerPgStr:" + recPerPgStr, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
						recPerPg = 5 ; 
					}

					Logger.log("trhDataObj.getChannelId() : " + trhDataObj.getChannelId() + " recPerPg:" + recPerPg, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
							
					/* Record Per Page */
					
					try
					{
						ArrayList result = new ArrayList();
			
						if(trhDataObj.getRequestType().equals("LOGIN"))
						{			
							insertResult = -1;
							Logger.log("in Processing LOGIN Request for LoginId: " + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO,requestedGroupId);
							
							//Check Login Fail Attempts
							int noofaAttempts = 0;
							try 
							{
								noofaAttempts = trp.checkNoofLoginAttmpts(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(), trhDataObj.getChannelId().toUpperCase());
							}
							catch (Throwable t) 
							{
								Logger.log("4014 Error in checkNoofLoginAttmpts tranferRequest : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								noofaAttempts = 0;
							}							
							//Check Login Fail Attempts
							
							if(noofaAttempts > 3)
							{
								int resultLogout = -1 ;

								try
								{
									resultLogout = rgUserCntrl.lockUserAccount(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(),trhDataObj.getUserId());
								}
								catch(Throwable t)
								{
									Logger.log("4015 ERROR: Could Not Get details By UserAcountLocked() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}	
								
								trhDataObj.setReasonCode("4015");
								trhDataObj.setReason("Account Locked");
								trhDataObj.setStatus("F");
							}
							else
							{
								rgUserCntrl.userObj.setGroupId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());   
								rgUserCntrl.userObj.setWebName(trhDataObj.getWebName());
								rgUserCntrl.userObj.setHostAddress(trhDataObj.getIpAddress());
								rgUserCntrl.userObj.setUserAgent(trhDataObj.getChannelId().toUpperCase());
								
								if((trhDataObj.getChannelId().toUpperCase()).equals("MOBILE"))
									rgUserCntrl.userObj.setSessionId(rgUserCntrl.rgUserDataObj.getPageReferer());
								else
									rgUserCntrl.userObj.setSessionId("NA");
							
								UserInfo userObj = new UserInfo();
								
								try 
								{
									userObj = rgUserCntrl.doLogin(trhDataObj.getLoginId(), trhDataObj.getPassword(), "");
								}
								catch (Throwable e) 
								{
									Logger.log("4009 Error in rgUserCntrl.doLogin tranferRequest : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
								} 
	
								if(userObj.getIsLoggedIn())
								{
									Logger.log("logged for LoginId: " + trhDataObj.getLoginId()  + " userObj.getIsLocked() : " + userObj.getIsLocked(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
	
									insertResult = 1;
									if (userObj.getIsLocked().equalsIgnoreCase("Y"))
									{
										int resultLogout	= -1;
	
										try
										{
											resultLogout = userInfo.logoutUser(userObj.getLoginulId(), trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()); 
										}
										catch(Throwable t)
										{
											Logger.log("4011 Error in Logout tranferRequest : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);	
										}
										
										trhDataObj.setReasonCode("4010");
										trhDataObj.setReason("Account Locked");
										trhDataObj.setStatus("F");
									}
									else
									{
										Calendar now = Calendar.getInstance();
										
										trhDataObj.setUserId(userObj.getUserId()); 
										trhDataObj.setFirstName(userObj.getFirstName());
										trhDataObj.setLastName(userObj.getLastName());
										trhDataObj.setRoleType(userObj.getRoleType());
										trhDataObj.setRoleId(userObj.getRoleId());
										
										trhDataObj.setSessionId(""+now.getTimeInMillis());
										
										String lastLoginTime = "";
										ArrayList resultLastLogin = new ArrayList();
	
										try 
										{
											resultLastLogin = rgUserCntrl.getLastLoginDetails(userObj.getGroupId(), userObj.getLoginId());
										} 
										catch (Throwable e) 
										{
											Logger.log("4012 Error in getting last login time : requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
										} 
	
										if(resultLastLogin != null &&  resultLastLogin.size() > 1)
										{
											RGUtil rgUtil = new RGUtil();
											String [] data = (String[]) resultLastLogin.get(1);	
											lastLoginTime = data[1] == null ? "" : data[1];
										}
										
										trhDataObj.setLastLoginTime(lastLoginTime);
										trhDataObj.setLoginulId("" + userObj.getLoginulId());
										
										try 
										{
											insertResult = trp.insertTransferRequestSessionDetails(trhDataObj);
										} 
										catch (Throwable t) {
											Logger.log("Error in insertTransferRequestSessionDetails trhDataObj : " + trhDataObj, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
										}

										if((trhDataObj.getRoleType()).equals("SEND"))
										{
											ArrayList cntDtl = new ArrayList();
											try
											{
												cntDtl  = rgUserCntrl.getRegistrationCountry(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId()); //login
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR: Could Not Get details By getRegistrationCountry() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
											}
											
											if(cntDtl != null && cntDtl.size() > 0)
											{
												String [] temp	= (String [])cntDtl.get(0);
												
												trhDataObj.setCountry(temp[7]); //Registration Country Code
											}
											
											String sendCountryCode	= trhDataObj.getCountry();
											String sendCurrencyCode = "";

											if(sendCountryCode.equals("US"))
												sendCurrencyCode = "USD";
											else if(sendCountryCode.equals("GB") || sendCountryCode.equals("UK"))
												sendCurrencyCode = "GBP";
											else if(sendCountryCode.equals("AU"))
												sendCurrencyCode = "AUD";
											else if(sendCountryCode.equals("DE") || sendCountryCode.equals("EU"))
												sendCurrencyCode = "EUR";
											else if(sendCountryCode.equals("SG"))
												sendCurrencyCode = "SGD";
											else if(sendCountryCode.equals("JP"))
												sendCurrencyCode = "JPY";
											else if(sendCountryCode.equals("CA"))
												sendCurrencyCode = "CAD";
											
											trhDataObj.setCountry(trhDataObj.getCountry() + "-" + sendCurrencyCode); //Registration Country
											
											//Check last txn country
											ArrayList resultLastTxn		= new ArrayList();
											ArrayList txnCorridorData	= new ArrayList();
											
											txnCorridorData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
											txnCorridorData.add(trhDataObj.getUserId());
											txnCorridorData.add("");
											txnCorridorData.add("");
											txnCorridorData.add("");
											txnCorridorData.add("");
											
											try
											{
												TransactionQueriesController txnQuryCntrl = new TransactionQueriesController();
												resultLastTxn = txnQuryCntrl.getSenderLastTxnDetail(txnCorridorData); //txnQueryCntrl
												
												if(resultLastTxn != null && resultLastTxn.size() > 0)
												{
													String[] temp = (String [])resultLastTxn.get(0);
													trhDataObj.setSendCountry(temp[1] + "-" + temp[2]); //Send Country
													trhDataObj.setAmount(temp[7]); //Send Amount
												}
												else
												{
													trhDataObj.setSendCountry(sendCountryCode + "-" + sendCurrencyCode); //Send Country
												}

												trhDataObj.setRecvCountry("IN-INR"); //Receiving Country
											}
											catch(Throwable t)
											{
												Logger.log("getSenderLastTxnDetail error ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
											}
										}
										
										trhDataObj.setStatus("S");
									}
								}
								else
								{
									Logger.log("not login for LoginId: " + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
	
									insertResult = 1;
									trhDataObj.setReasonCode("4013");
									trhDataObj.setReason("Login Error");
									trhDataObj.setStatus("F");
								}
							}
						}
						else if(trhDataObj.getRequestType().equals("COUNTRY"))
						{		
							GroupCountryCurrencyController grpCntCurCntrl = new GroupCountryCurrencyController();
							ArrayList cntCurList = new ArrayList();
							
							try
							{
								result  = grpCntCurCntrl.getActiveGroupCountryCurrency(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()); //getActiveGroupCountryCurrency
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "getTxnRequestHandler.jsp","getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(result != null && result.size() > 0)
							{	
								for(int i=0;i<result.size();i++)
								{
									String [] temp	= (String [])result.get(i);
									
									if(temp[6].equals("Y"))
										cntCurList.add(temp[2] + "-" + temp[4] + "~" + temp[3] + "~" + (i+1));
								}
								
								trhDataObj.setCountryList(cntCurList);
								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4003");
								trhDataObj.setReason("No Country List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("EXCHANGERATE"))
						{
							GroupCurrencyRateController groupCurrencyrateCntrl = new GroupCurrencyRateController();
							String amount = "100";
							String sendMode = "CIP";	
							
							if((trhDataObj.getSendCountry().split("-")[0]).equals("CA"))
							{
								sendMode = "PAD";
							}
							else if((trhDataObj.getSendCountry().split("-")[0]).equals("US"))
							{
								sendMode = "ACH";
							}
							
							GroupFeeBreakUpController groupFeeBreckUpCntrl = new GroupFeeBreakUpController();							
							ArrayList txnData = new ArrayList();
							ArrayList resultFee = new ArrayList();
							
							txnData.add(amount);
							txnData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							txnData.add(trhDataObj.getSendCountry().split("-")[0]);
							txnData.add(trhDataObj.getSendCountry().split("-")[1]);
							txnData.add(trhDataObj.getRecvCountry().split("-")[0]);
							txnData.add(trhDataObj.getRecvCountry().split("-")[1]);
							txnData.add(sendMode);
							txnData.add("NORMAL");
							txnData.add("2");
							
							try 
							{
								resultFee = groupFeeBreckUpCntrl.getGroupFeeBreakUp(txnData);
							} 
							catch (Throwable e) 
							{
								Logger.log( "4016 Error in getGroupFeeBreakUp()  ", "getTxnRequestHandler.jsp","getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
							}
							
							if(resultFee != null && resultFee.size() > 0)
							{
								String [] temp	= (String [])resultFee.get(0);
								double	totalFee = 0.0;

								// Fee amounts are on Flat basis
								if(temp[4].equalsIgnoreCase("F")) 
								{
									if(temp[1].equalsIgnoreCase("Y"))
									{			
										totalFee += Double.parseDouble(temp[0]);
										//Logger.log("totalFee : "+totalFee, "TransferRequestHandler.java", "DoubleChangeLog", null, Logger.INFO);
									}
									if(temp[3].equalsIgnoreCase("Y")) 
									{
										totalFee += Double.parseDouble(temp[2]);
										//Logger.log("totalFee : "+totalFee, "TransferRequestHandler.java", "DoubleChangeLog", null, Logger.INFO);
									}
								} 
								// Fee amounts are on Percentage basis
								else if(temp[4].equalsIgnoreCase("P")) 
								{
									if(temp[1].equalsIgnoreCase("Y")) 
									{
										totalFee += 100.0 * Double.parseDouble(temp[0]) * 0.01;
										//Logger.log("totalFee : "+totalFee, "TransferRequestHandler.java", "DoubleChangeLog", null, Logger.INFO);
									}
									
									if(temp[3].equalsIgnoreCase("Y")) 
									{
										totalFee += 100.0 * Double.parseDouble(temp[2]) * 0.01;
										//Logger.log("totalFee : "+totalFee, "TransferRequestHandler.java", "DoubleChangeLog", null, Logger.INFO);
									}
								}
								
								trhDataObj.setFee("" +totalFee);
							}							
					
							try 
							{
								result = groupCurrencyrateCntrl.getExchangeRate(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getSendCountry().split("-")[0], trhDataObj.getSendCountry().split("-")[1], trhDataObj.getRecvCountry().split("-")[0], trhDataObj.getRecvCountry().split("-")[1], sendMode, "NORMAL", "MAX", "2");
							} 
							catch (Throwable e) 
							{
								Logger.log( "4002 Error in getGroupConversionRate()  ", "getTxnRequestHandler.jsp","getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
							}

							if(result != null && result.size() > 0)
							{
								String conversionRate = ((String [])result.get(0))[0];
								String totalSpread = ((String [])result.get(0))[5];
								conversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));
								
								if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
								{
									conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
								}
								trhDataObj.setCurrencyRate(conversionRate);
								trhDataObj.setStatus("S");								
							}
							else
							{
								trhDataObj.setReasonCode("4002");
								trhDataObj.setReason("No Exchange Rate Data Found");
								trhDataObj.setStatus("F");
							}
						}						
						else if(trhDataObj.getRequestType().equals("SENDMONEY"))
						{
							trhDataObj.getSendCountry();
							trhDataObj.getRecvCountry();
							
							ArrayList sendModeList = new ArrayList();
							ProgramController sendModePrgCntrl = new ProgramController();
							PromoCodeController promoCodeCntrl = new PromoCodeController();
							
							try
							{
								sendModeList  = sendModePrgCntrl.getGroupCountryCurrencySendModeProgramList(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getSendCountry().split("-")[0]);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Send Mode List for Group Id : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + " By getGroupCountryCurrencySendModeList() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(sendModeList != null && sendModeList.size() > 0)
							{
								ArrayList sendModeListTemp = new ArrayList();
								for(int x = 0; x < sendModeList.size(); x++)
								{
									String [] temp	= (String [])sendModeList.get(x);
									
									if ((",NORMAL,FER,FIXF,").indexOf(("," + temp[8] + ",")) > -1)
										sendModeListTemp.add(temp[6] + "-" + temp[8] + "-" + temp[11]);
								}
								
								trhDataObj.setSendModeList(sendModeListTemp);
							}
							
							ArrayList receiverList = new ArrayList();
							ReceiverController receiverCntrl = new ReceiverController();
							try
							{
								receiverList  = receiverCntrl.getReceiverList(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId());
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Receiver List for Group Id : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + " Login Id : " +  trhDataObj.getLoginId() + " By getReceiverList() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(receiverList != null && receiverList.size() > 0)
							{
								ArrayList receiverListTemp = new ArrayList();
								
								for(int x = 0; x < receiverList.size(); x++)
								{
									String [] temp	= (String [])receiverList.get(x);
									receiverListTemp.add(temp[0] + "~" + temp[1] + "~" + temp[2] + "~" + temp[3] + "~" + temp[16] + "~" + temp[7] + "~" + temp[9]+ "~" + temp[17] + "~" + temp[3] + "~" + temp[10]);
								}
								
								trhDataObj.setReceiverList(receiverListTemp);
							}
							
							ArrayList bankNameListTemp = new ArrayList();
							
							String bankValue = EnvProperties.getPropertyValue("BANK_"+ (trhDataObj.getSendCountry().split("-")[0]) == null ? "" : "BANK_"+ (trhDataObj.getSendCountry().split("-")[0]));
									
							if(bankValue != null  && !bankValue.equals(""))
							{
								String bankList [] = bankValue.split("~");
								
								for(int i = 0; i < bankList.length; i++)
								{
									String bankListCodes []  = bankList[i].split("\\|");
									
									if(bankListCodes != null && bankListCodes.length > 0)
										bankNameListTemp.add(bankListCodes[0] + "=" + bankListCodes[1]);
								}
							}
							
							bankNameListTemp.add("Other=Other");
							trhDataObj.setBankNameList(bankNameListTemp);
							
							ArrayList purposeListTemp = new ArrayList();
							
							String purposeListTemp1 = "";
							
							if(trhDataObj.getGroupId().equals("YR"))
							{
								purposeListTemp1 = "PURPOSE_LIST_"+(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							}
							else
							{
								if((trhDataObj.getSendCountry().split("-")[0]).equals("GB") || (trhDataObj.getSendCountry().split("-")[0]).equals("CA"))
									purposeListTemp1 = "PURPOSE_LIST_INDB";
								else
									purposeListTemp1 = "PURPOSE_LIST_KKBK";
							}
								String purposeValue = EnvProperties.getPropertyValue(purposeListTemp1) == null ? "" : EnvProperties.getPropertyValue(purposeListTemp1);

								if(purposeValue != null && !purposeValue.equals(""))
								{
									String [] purposeList = purposeValue.split("~");
									
									for(int i = 0; i < purposeList.length; i++)
									{
										purposeListTemp.add(purposeList[i].replace("|", "-"));
									}
								}
								else
								{
									purposeListTemp.add("Other-Other");
								}
							
							trhDataObj.setPurposeList(purposeListTemp);	
							
							if(trhDataObj.getSendCountry().split("-")[0].equals("CA") || trhDataObj.getSendCountry().split("-")[0].equals("US"))
							{
								String achList = "";
								ArrayList achAccList = new ArrayList();
	
								try
								{
									result  = accCntrl.getAccountList(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(), trhDataObj.getSendCountry().split("-")[0], trhDataObj.getRecvNickName(), "",""); 
								}
								catch(Throwable t)
								{	
									Logger.log("4036 ERROR: getAccountList() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
	
								if(result != null && result.size() > 0)
								{
									for(int x = 0; x < result.size(); x++)
									{	
										String [] temp	= (String [])result.get(x);
										//Format : achAccId ~ accountHolder ~ bankName ~ accountType ~ recordStatus ~ authStatus ~ accountNo ~ routingNumber
										achList = temp[0] + "~" + temp[7] + "~" + temp[8] + "~" + temp[9] + "~" + temp[10] + "~" + temp[11] + "~" + temp[12] + "~" + temp[13];
										
										achAccList.add(achList);
									}
	
									trhDataObj.setAccountNoList(achAccList);
								}
							}
							
							//Promo Code Block Start
							ArrayList promoCodeData = new ArrayList();
							ArrayList promoCodeList = new ArrayList();
							try
							{
								promoCodeData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
								promoCodeData.add(trhDataObj.getLoginId());
								promoCodeData.add(trhDataObj.getUserId());
								promoCodeData.add(trhDataObj.getSendCountry().split("-")[0]);
								promoCodeData.add(trhDataObj.getSendCountry().split("-")[1]);
								promoCodeData.add(trhDataObj.getRecvCountry().split("-")[0]);
								promoCodeData.add(trhDataObj.getRecvCountry().split("-")[1]);								
								promoCodeList = promoCodeCntrl.getPromoCodeList(promoCodeData);//promoCodeCntrl
							}
							catch(Throwable t)
							{	
								Logger.log("4036 ERROR: getPromoCodeList() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, requestedGroupId);
							}
							finally
							{
								promoCodeData = null;
							}
							
							if(promoCodeList!=null && promoCodeList.size()>0)
							{
								trhDataObj.setPromoCodeList(promoCodeList);
							}
							
							//Promo Code Block End
							
							trhDataObj.setStatus("S");
						}
						else if(trhDataObj.getRequestType().equals("TRANSACTION") || trhDataObj.getRequestType().equals("OTPCONFIRM"))
						{				
							TransactionController txnCntrl	= new TransactionController();
							String[] resultAL				= null;
							String[] txnDetails				= new String[46];	
							String match 					= "";

							Logger.log( "TRANSACTION 111-->" + trhDataObj.toString(), "getTxnRequestHandler.jsp","getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
								
							
							//Get Account Details
							if(txnCntrlAch.txnDataObj.getAchAccId()!=null && !txnCntrlAch.txnDataObj.getAchAccId().equals(""))
							{
								ArrayList accResult = new ArrayList();
								
								try
								{
									accResult = accCntrl.getAccountDtls(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),txnCntrlAch.txnDataObj.getAchAccId());//accCntrl
								}
								catch(Throwable t)
								{
									Logger.log("Error in getACHAccontDtl", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								if(accResult!=null && accResult.size()>0)
								{
									String[] accTemp		= (String [])accResult.get(0);
									
									txnCntrlAch.txnDataObj.setRoutingNo(accTemp[9]);
									txnCntrlAch.txnDataObj.setAchAccountNo(accTemp[10]);
									txnCntrlAch.txnDataObj.setAchAccountType(accTemp[11]);
									trhDataObj.setBankName(accTemp[8]);
									txnCntrlAch.txnDataObj.setAchAccountHolder(accTemp[7]);
									txnCntrlAch.txnDataObj.setAchRecordStatus(accTemp[19]);
									txnCntrlAch.txnDataObj.setIsAccountVerified(accTemp[19].equals("R") ? "Y" : "N");
								}	
								else
								{
									if(trhDataObj.getRequestType().equals("OTPCONFIRM"))
									{
										trhDataObj.setBankName("Other");	
										trhDataObj.setAccountNo("0");
									}
								}
							}
							else
							{
								if(trhDataObj.getRequestType().equals("OTPCONFIRM"))
								{
									trhDataObj.setBankName("Other");	
									trhDataObj.setAccountNo("0");
								}
							}
							
							if(trhDataObj.getRequestType().equals("OTPCONFIRM"))
							{
								String[] messageArr = trhDataObj.getSmsMessage().split(" ");
								
								//if(messageArr[0].equalsIgnoreCase("YESGURU"))
								//{								
									//Match OTP sent by user..get otp from DB and decode and compare with what user entered.
									try
									{
										match = rgUserCntrl.matchOTP(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),"",trhDataObj.getSmsRemitTxnId(),"SMSRemitTxn");
									}
									catch(Throwable t)
									{
										Logger.log("Error in matchOTP", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
									}
									if((match.equals("Y") || match.equals("F")) && messageArr[0].equalsIgnoreCase("YESGURU"))
									{		
										try
										{
											int updateRes = trp.updateSMSTransferRequestDtlsStatusById(trhDataObj.getSmsRemitTxnId(),"Y",trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in updateSMSTransferRequestDtlsStatusById to Yes", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
										}
										//Get Receiver Details
										ArrayList receiverInfo	= new ArrayList();
										ArrayList recvResult	= new ArrayList();
										receiverInfo.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());//groupId
										receiverInfo.add(trhDataObj.getUserId());//userId
										receiverInfo.add(trhDataObj.getLoginId());//loginId
										receiverInfo.add(txnCntrlAch.txnDataObj.getRecvNickName());
										try
										{
											recvResult = recvCntrl.getReceiverDetails(receiverInfo);
										}
										catch(Throwable t)
										{
											Logger.log("Error in getReceiverDetails", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
										}
										finally
										{
											receiverInfo = null;
										}											
										
										//Set all transaction parameters
										if((recvResult!=null && recvResult.size()>0))
										{
											String[] recvTemp		= (String [])recvResult.get(0);
											
											ArrayList queryResult = new ArrayList();
											ArrayList<Object> params		= new ArrayList<Object>();
											ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

											params.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
											paramTypes.add(0);	
											params.add("SMS");//Programcode
											paramTypes.add(0);	
											params.add(trhDataObj.getSendCurrency());
											paramTypes.add(0);	

											try
											{
												queryResult = rgUserCntrl.getRepositoryItemsFromFile("SMS_CNTRY_CURR_QRY",params,paramTypes, trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
											}
											catch(Throwable e)
											{
												Logger.log("Error in getRepositoryItemsFromFile for SMS_CNTRY_CURR_QRY", "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL,requestedGroupId);
											} 
											finally
											{
												params = null;
												paramTypes = null;
											}							
											
											if(queryResult!=null && queryResult.size() >1)
											{
												trhDataObj.setSendCountry(((String[])queryResult.get(1))[0] + "-" + trhDataObj.getSendCurrency());//countryCode-currencyCode
												trhDataObj.setSendMode(((String[])queryResult.get(1))[2] + "-" + "SMS");//programcode
											}
											else
											{
												trhDataObj.setSendCountry("");
												trhDataObj.setSendMode("" + "-" + "NORMAL");
											}
											
											rgUserCntrl.rgUserDataObj.setRoleId("2");//roleId
											trhDataObj.setRecvCountry("IN-INR");//recvcountryCode-recvcurrencyCode
											trhDataObj.setReceiver(recvTemp[0] + "~" + recvTemp[1]+ "~" + recvTemp[2]+ "~" + recvTemp[3] + "~" + recvTemp[4] + "~" + recvTemp[21] + "~" + "RECEIVER" + "~" + "RECV");
											trhDataObj.setPurpose("Family Maintenance");           
											trhDataObj.setPersonalMessage("");							
										}				
									}
									/*else if(match.equals("Y") && messageArr[0].equalsIgnoreCase("NoRG"))
									{
										trhDataObj.setReasonCode("4043");
										trhDataObj.setReason("User reply : " + messageArr[0]);
										trhDataObj.setStatus("F");	
										trhDataObj.setSmsMessage("Transaction Cancelled By User");
																				
										try
										{
											int updateRes = trp.updateSMSTransferRequestDtlsStatusById(trhDataObj.getSmsRemitTxnId(),"N",trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in updateSMSTransferRequestDtlsStatusById to Txn cancelled", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL);
										}
										
										try
										{
											int updateRes = trp.updateSMSTransferRequestDtlsErrCode(trhDataObj.getSmsRemitTxnId(),trhDataObj.getReasonCode() + "|" +trhDataObj.getReason(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in updateSMSTransferRequestDtlsErrCode", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL);
										}
									}
									else if(match.equals("M"))
									{
										trhDataObj.setReasonCode("4044");
										trhDataObj.setReason("OTP mismatch. Please initiate another transfer.");
										trhDataObj.setStatus("F");	
										trhDataObj.setSmsMessage("OTP mismatch. Please initiate another transfer.");
																				
										try
										{
											int updateRes = trp.updateSMSTransferRequestDtlsStatusById(trhDataObj.getSmsRemitTxnId(),"M",trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in updateSMSTransferRequestDtlsStatusById to Mismatch", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL);
										}	
										
										try
										{
											int updateRes = trp.updateSMSTransferRequestDtlsErrCode(trhDataObj.getSmsRemitTxnId(),trhDataObj.getReasonCode() + "|" +trhDataObj.getReason(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in updateSMSTransferRequestDtlsErrCode", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL);
										}
									}*/
									else if(match.equals("E"))
									{
										trhDataObj.setReasonCode("4045");
										trhDataObj.setReason("Validity/noOfAttempts of request over.");
										trhDataObj.setStatus("F");	
										trhDataObj.setSmsMessage("Your request has timed out.");
																				
										try
										{
											int updateRes = trp.updateSMSTransferRequestDtlsStatusById(trhDataObj.getSmsRemitTxnId(),"E",trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in updateSMSTransferRequestDtlsStatusById to Expired", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
										}	
										
										try
										{
											int updateRes = trp.updateSMSTransferRequestDtlsErrCode(trhDataObj.getSmsRemitTxnId(),trhDataObj.getReasonCode() + "|" +trhDataObj.getReason(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in updateSMSTransferRequestDtlsErrCode", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL,requestedGroupId);
										}
									}
									else
									{
										trhDataObj.setReasonCode("4047");
										trhDataObj.setReason("No condition matched in OTP check");
										trhDataObj.setStatus("F");	
										trhDataObj.setSmsMessage("Unable to process your request. Please login to www.remitguru.com for details.");
									}
								//}								
							}


							if(trhDataObj.getReasonCode()==null  || trhDataObj.getReasonCode().equals(""))
							{								
								if(!trhDataObj.getRequestType().equals("OTPCONFIRM") || ((trhDataObj.getRequestType().equals("OTPCONFIRM")) && (trhDataObj.getSmsMessage().split(" ")[0].equalsIgnoreCase("YESGURU")) && (match.equals("Y") || match.equals("F"))))
								{
									txnDetails[1] = trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId();
									txnDetails[2] = trhDataObj.getUserId();
									txnDetails[3] = trhDataObj.getLoginId();
									txnDetails[4] = rgUserCntrl.rgUserDataObj.getRoleId();//role id
									txnDetails[5] = trhDataObj.getSendCountry()!=null ? (trhDataObj.getSendCountry().split("-"))[0] : "";							
									txnDetails[6] = trhDataObj.getSendCountry()!=null ? (trhDataObj.getSendCountry().split("-"))[1] : "";							
									txnDetails[7] = trhDataObj.getRecvCountry()!=null ? (trhDataObj.getRecvCountry().split("-"))[0] : "";							
									txnDetails[8] = trhDataObj.getRecvCountry()!=null ? (trhDataObj.getRecvCountry().split("-"))[1] : "";				
									txnDetails[9]  = trhDataObj.getSendMode()!= null ? (trhDataObj.getSendMode().split("-"))[0] : "";//send mode code
									txnDetails[10]  = trhDataObj.getSendMode()!= null ? (trhDataObj.getSendMode().split("-"))[1] : "";//program code						
									txnDetails[11] = trhDataObj.getReceiver()!=null ? (trhDataObj.getReceiver().split("~"))[0] : "";//recv group id
									txnDetails[12] = trhDataObj.getReceiver()!=null ? (trhDataObj.getReceiver().split("~"))[1] : "";//recv User id
									txnDetails[13] = trhDataObj.getReceiver()!=null ? (trhDataObj.getReceiver().split("~"))[2] : "";//recv Login id
									txnDetails[14] = trhDataObj.getReceiver()!=null ? (trhDataObj.getReceiver().split("~"))[4] : "";//recv Role Id
									txnDetails[15] = trhDataObj.getReceiver()!=null ? (trhDataObj.getReceiver().split("~"))[3] : "";//recv NickName
									txnDetails[16] = trhDataObj.getAmount();//Transaction Amount
									txnDetails[17] = txnCntrlAch.txnDataObj.getAchAccId()!=null ? txnCntrlAch.txnDataObj.getAchAccId() : "";//ach acc id	
									txnDetails[18] = txnCntrlAch.txnDataObj.getRoutingNo()!=null ? txnCntrlAch.txnDataObj.getRoutingNo() : "";//routing number
									
									String accNo = trhDataObj.getAccountNo() == null ? "" : trhDataObj.getAccountNo();
									String encAccNo = "";
									try
									{
										Logger.log("Encrypted AccNumber : "+accNo, "wsCall.jsp", "encryptionCol", null, Logger.INFO, requestedGroupId);
										EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
										encAccNo = encDec.encryptString(accNo.trim());
										Logger.log("Encrypting data : "+accNo+" val :"+encAccNo, "wsCall.jsp", "wsCall", null, Logger.INFO, requestedGroupId);
									}
									catch(Throwable t)
									{
										encAccNo = accNo;
										Logger.log("Error while encrypting data : "+accNo, "wsCall.jsp", "wsCall", t, Logger.CRITICAL, requestedGroupId);
									}
									
									String acchAccNo = txnCntrlAch.txnDataObj.getAchAccountNo() == null ? "" : txnCntrlAch.txnDataObj.getAchAccountNo();
									String encAcchAccNo = "";
									try
									{
										Logger.log("Encrypted AchAccNumber : "+acchAccNo, "wsCall.jsp", "encryptionCol", null, Logger.INFO, requestedGroupId);
										EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
										encAcchAccNo = encDec.encryptString(acchAccNo.trim());
										Logger.log("encrypting data : "+acchAccNo+" val : "+encAcchAccNo, "wsCall.jsp", "wsCall", null, Logger.INFO, requestedGroupId);
									}
									catch(Throwable t)
									{
										encAcchAccNo = acchAccNo;
										Logger.log("Error while encrypting data : "+acchAccNo, "wsCall.jsp", "wsCall", t, Logger.CRITICAL, requestedGroupId);
									}
									
									//txnDetails[19] = (txnCntrlAch.txnDataObj.getAchAccountNo()!= null && !txnCntrlAch.txnDataObj.getAchAccountNo().equals("")) ? txnCntrlAch.txnDataObj.getAchAccountNo() : trhDataObj.getAccountNo() ;//account number
									
									//txnDetails[19] = (txnCntrlAch.txnDataObj.getAchAccountNo()!= null && !txnCntrlAch.txnDataObj.getAchAccountNo().equals("")) ? txnCntrlAch.txnDataObj.getAchAccountNo() : encAccNo ;//account number
									
									txnDetails[19] = (encAcchAccNo != null && !encAcchAccNo.equals("")) ? encAcchAccNo : encAccNo ;//account number
									
									txnDetails[20] = txnCntrlAch.txnDataObj.getAchAccountType()!=null ? txnCntrlAch.txnDataObj.getAchAccountType() : "";//account type
									txnDetails[21] = trhDataObj.getBankName();//bank name
									txnDetails[22] = txnCntrlAch.txnDataObj.getAchAccountHolder()!=null ? txnCntrlAch.txnDataObj.getAchAccountHolder() : "";//acc holder name
									txnDetails[23] = trhDataObj.getPurpose();
									txnDetails[24] = trhDataObj.getPersonalMessage();
									txnDetails[25] = "";//status
									txnDetails[26] = "SENDER";//role name of sender
									txnDetails[27] = "SEND";//role type of sender
									txnDetails[28] = "RECEIVER";//role name of receiver
									txnDetails[29] = trhDataObj.getReceiver()!=null ? (trhDataObj.getReceiver().split("~"))[7] : "";//recv role type
									txnDetails[30] = trhDataObj.getReceiver()!=null ? (trhDataObj.getReceiver().split("~"))[5] : "";//Receive mode code
									txnDetails[31] = txnCntrlAch.txnDataObj.getAchRecordStatus()!=null ? txnCntrlAch.txnDataObj.getAchRecordStatus() : "";//AchRecordStatus
									txnDetails[32] = txnCntrlAch.txnDataObj.getIsAccountVerified()!=null ? txnCntrlAch.txnDataObj.getIsAccountVerified() :"";//IsAccountVerified
									txnDetails[33] = trhDataObj.getChannelId().equals("SMS")? "SMSTxn" : (trhDataObj.getChannelId().equals("MOBILE") ? "MobileTxn" : (trhDataObj.getChannelId().equals("WHATSAPP")? "WhatsAppTxn" : ""));//Transaction Type
									txnDetails[34] = "NA";//Group txn id
									txnDetails[35] = "127.0.0.1";//Daemon IP Address
									txnDetails[36] = "";//bank branch
									txnDetails[37] = trhDataObj.getPromoCode()!=null ? trhDataObj.getPromoCode() : "";//Promo code															
									
									txnDetails[38] = ""; //exchangeRate
									txnDetails[39] = ""; //groupTxnSpread
									txnDetails[40] = ""; //isGroupSpreadApplicable
									txnDetails[41] = ""; //rgTxnSpread
									txnDetails[42] = ""; //isRGSpreadApplicable
									txnDetails[43] = ""; //totalspread
									txnDetails[44] = ""; //flatPercFlag
									txnDetails[45] = "N"; //fixedRate  
									
									try
									{
										resultAL = txnCntrl.bookTransaction(txnDetails);
									}
									catch(Throwable t)
									{
										Logger.log("Error in bookTransaction()  ", "getTxnRequestHandler.jsp","getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
									}
	
									if(resultAL[1].equals("S"))
									{
										trhDataObj.setRgtn(resultAL[0]);
										trhDataObj.setTxnRefNumber(resultAL[3]);
										trhDataObj.setStatus("S");
										
										if(trhDataObj.getRequestType().equals("TRANSACTION"))
										{
											if((trhDataObj.getSendMode().split("-")[0]).equals("IBTR") || (trhDataObj.getSendMode().split("-")[0]).equals("CIP"))
											{
												BankController bankCntrl = new BankController();
												ArrayList correspondenceBankAccDetails = new ArrayList();
												ArrayList fileData = new ArrayList();
												ArrayList bankData = new ArrayList();
												String bankId= "";
												
												try
												{
													fileData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());	//groupId
													fileData.add((trhDataObj.getSendCountry().split("-"))[0]);  //sendCountry
													fileData.add((trhDataObj.getSendCountry().split("-"))[1]); //sendCurrency
	
													bankData = bankCntrl.getCorrespondenceBankId(fileData);	//bankCntrl
	
													if(bankData != null && bankData.size() > 0)
													{													
														bankId = ((String [])bankData.get(0))[0];
													}
												}
												catch(Throwable t)
												{
													Logger.log("Error in getCorrespondenceBankId()", "Bank.java", "Bank", t, Logger.CRITICAL, requestedGroupId);
												}
												finally
												{
													fileData = null;
													bankData = null;
												}
												
												try
												{
													correspondenceBankAccDetails  = bankCntrl.getCorrespondenceBankAccDetails(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), (trhDataObj.getSendCountry().split("-"))[0], (trhDataObj.getSendCountry().split("-"))[1], trhDataObj.getSendMode().split("-")[0], bankId);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR: Could Not Get transactionConfirmation List for Group Id : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + " Login Id : " +  trhDataObj.getLoginId() + " By getCorrespondenceBankAccDetails() ", "transactionConfirmation.jsp", "transactionConfirmation", t, Logger.CRITICAL, requestedGroupId);
												}
	
												if(correspondenceBankAccDetails != null && correspondenceBankAccDetails.size() > 0)
												{
													String [] temp	= (String [])correspondenceBankAccDetails.get(0);
													trhDataObj.setBankAcc_labelCode(temp[0]);
													trhDataObj.setBankAcc_captionCode(temp[1]);
													trhDataObj.setBankAcc_valueCode(temp[2]);										
												}
											}
										}
										else if(trhDataObj.getRequestType().equals("OTPCONFIRM"))
										{
											trhDataObj.setSmsMessage("Transaction request received. RGTN: "  + trhDataObj.getTxnRefNumber() + ". Thank you for using RemitGuru.");
										
											try
											{
												int updateRes = trp.updateSMSTransferRequestDtlsStatusById(trhDataObj.getSmsRemitTxnId(),"S",trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
											}
											catch(Throwable t)
											{
												Logger.log("Error in updateSMSTransferRequestDtlsStatusById to Success", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
											}
	
											try
											{
												int updateRes = trp.updateSMSTransferRequestDtlsRGTN(trhDataObj.getSmsRemitTxnId(),trhDataObj.getRgtn(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
											}
											catch(Throwable t)
											{
												Logger.log("Error in updateSMSTransferRequestDtlsRGTN", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
											}
										}
										
									}
									else if(resultAL[1].equals("F"))
									{
										trhDataObj.setReasonCode("9005");
										trhDataObj.setReason(resultAL[2]);
										trhDataObj.setStatus("F");
										
										if(trhDataObj.getRequestType().equals("OTPCONFIRM"))
										{
											trhDataObj.setSmsMessage("Transaction Booking Fail.");									
											try
											{
												int updateRes = trp.updateSMSTransferRequestDtlsStatusById(trhDataObj.getSmsRemitTxnId(),trhDataObj.getStatus(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
											}
											catch(Throwable t)
											{
												Logger.log("Error in updateSMSTransferRequestDtlsStatusById to Fail", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
											}
	
											try
											{
												int updateRes = trp.updateSMSTransferRequestDtlsErrCode(trhDataObj.getSmsRemitTxnId(),trhDataObj.getReasonCode() + "|" +trhDataObj.getReason(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
											}
											catch(Throwable t)
											{
												Logger.log("Error in updateSMSTransferRequestDtlsErrCode", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
											}
										}
									}
									else
									{
										trhDataObj.setReasonCode("9004");
										trhDataObj.setReason("Error in Booking Transaction");
										trhDataObj.setStatus("F");
									}
								}
							}
						}
						else if(trhDataObj.getRequestType().equals("TRACENOUPDATE"))
						{
							TransactionQueriesController txnQuryCntrl = new TransactionQueriesController();
							int result1 = -1;
							ArrayList traceNoData=new ArrayList();

							traceNoData.add(trhDataObj.getTraceNo());
							traceNoData.add(trhDataObj.getRgtn()); 
							traceNoData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							
							try
							{
								result1  = txnQuryCntrl.updateCustomerCIPTraceNo(traceNoData);
							}
							catch(Throwable t)
							{
								Logger.log("4025 ERROR: Could Not update Records By updateCustomerTraceNo()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);	
							}
							
							if(result1 == 1)
							{
								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4025");
								trhDataObj.setReason("Trace No Not Updated");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("GETRGTNDETAILS"))
						{
							TransactionQueriesController txnQuryCntrl = new TransactionQueriesController();
							ArrayList txnDtlData = new ArrayList();
							ArrayList txnData = new ArrayList();
							
							try
							{
								txnData  = txnQuryCntrl.getRGTN(trhDataObj.getRgtn(), trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getRGTN() for rgtn : " + trhDataObj.getRgtn(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(txnData != null && txnData.size() > 0)
							{
								String [] temp	= (String [])txnData.get(0);
								trhDataObj.setRgtn(temp[0] == null ? "" : temp[0]);
							}

							String txnLoginId = trhDataObj.getLoginId().equals("DUMMY") ? "" : trhDataObj.getLoginId();

							try
							{
								txnDtlData  = txnQuryCntrl.getTransactionDtl(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), txnLoginId, trhDataObj.getRgtn());
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getTransactionList() for rgtn : " + trhDataObj.getRgtn(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(txnDtlData != null && txnDtlData.size() > 0)
							{
								ArrayList traceNoDtls= new ArrayList();

								String [] temp	= (String [])txnDtlData.get(0);
								trhDataObj.setRgtn(temp[0] == null ? "" : temp[0]);
								trhDataObj.setAmount((temp[6] == null ? "" : temp[6]) + " " + (temp[7] == null ? "" : temp[7]));
								trhDataObj.setSendMode(temp[8] == null ? "" : temp[8] + "-" + temp[9]);
								trhDataObj.setBookingDate(temp[36] == null ? "" : temp[36]);
								trhDataObj.setRecvNickName(temp[10] == null ? "" : temp[10]);
								trhDataObj.setAddress(temp[14] == null ? "" : temp[14]);
								trhDataObj.setMobileNo(temp[15] == null ? "" : temp[15]);
								trhDataObj.setRecvMode(temp[16] == null ? "" : temp[16]);
								trhDataObj.setRecvModeDesc(temp[17] == null ? "" : temp[17]);
								trhDataObj.setStatus("S");
								trhDataObj.setTxnRefNumber(temp[35] == null ? "" : temp[35]);
								trhDataObj.setStatusCode(temp[1] == null ? "" : temp[1]);
								trhDataObj.setStatusDesc(temp[3] == null ? "" : temp[3]);
								trhDataObj.setProcessingDate(temp[37] == null ? "" : temp[37]);
								trhDataObj.setDestAmount((temp[25] == null ? "" : temp[25]) + " " + (temp[23] == null ? "" : temp[23]));
								recvDataObj.setAccType(temp[19] == null ? "" : temp[19]);
								recvDataObj.setBankName(temp[20] == null ? "" : temp[20]);
								recvDataObj.setBankBranch(temp[21] == null ? "" : temp[21]);
								recvDataObj.setFirstName(temp[11] == null ? "" : temp[11]);
								recvDataObj.setLastName(temp[13] == null ? "" : temp[13]);
								
								trhDataObj.setRecvDataObj(recvDataObj);

								trhDataObj.setSendCountry(temp[5] + "-" + temp[6]);		// GB-GBP
								trhDataObj.setRecvCountry(temp[24] + "-" + temp[25]);	// IN-INR
								
								if(temp[8].equals("CIP"))
								{
									try
									{
										traceNoDtls = txnQuryCntrl.getCIPTraceNo(trhDataObj.getRgtn(), trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Could Not Get Records By getCIPTraceNo() for rgtn : " + trhDataObj.getRgtn(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
									}
								}
								else if(temp[8].equals("IBTR"))
								{
									try
									{
										traceNoDtls = txnQuryCntrl.getIBTRTraceNo(trhDataObj.getRgtn(), trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Could Not Get Records By getIBTRTraceNo() for rgtn : " + trhDataObj.getRgtn(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL ,requestedGroupId);
									}
								}
								
								if(traceNoDtls != null && traceNoDtls.size() > 0)
								{									
									trhDataObj.setTraceNo(((String[])traceNoDtls.get(0))[0]);
								}
								else
								{
									trhDataObj.setTraceNo("");
								}
								
								Map statusPushMap = new HashMap();
								Map statusPullMap = new HashMap();
								String detailedStatus = "";

								if(temp[8].equals("ACH") || temp[8].equals("PAD"))	// PULL
								{
									try
									{
										statusPullMap.put("101","You have successfully booked your transaction with RemitGuru.<br>Your transaction would now be verified and your account would be debited there after.");
										statusPullMap.put("102","Please login to your account and please verify the amounts credited and debited from your bank statement.<br>After verifying your account and successful completion of KYC(Know-Your-Customer) verification, your account would be debited with the transaction amount.");
										statusPullMap.put("103","Your account has been verified.<br>After successfully completion of KYC(Know-Your-Customer) verification procedures, your account would be debited. Please make sure you have sufficient funds in your account to avoid bounce charges.");
										statusPullMap.put("104","Your transaction has been put on hold.<br>Please contact customer support for more information.");
										statusPullMap.put("122","Your transaction is being processed.<br> Please ensure you have sufficient funds in your bank account for us to debit.");
										statusPullMap.put("151","Your KYC(Know-Your-Customer) verification call would be done soon. Certain documents may be required by the verificaion team.<br>Your account would be debited with the transaction amount soon on completion of verification.");
										statusPullMap.put("152","Your KYC(Know-Your-Customer) verification has been completed. Your account would be debited soon with the transaction amount.<br>Your receivers account would be credited in 24-72 working hours.");
										statusPullMap.put("201","We have received your funds in India. The process of transfer is underway & the amount will soon be transferred to the receivers account soon.");
										statusPullMap.put("202","Your funds have been sent out to be credited to your receivers account. Reflection of the funds in the receivers account may take some time since timeframe differs from bank to bank.");
										statusPullMap.put("203","Your transaction has been successfully completed with RemitGuru. We request you to please check your Indian receiver bank a/c in the next 4-5 hours, as your Indian receiver bank also needs to update the fund details in its system.<br>Please check with your receiver to confirm the same.");
										statusPullMap.put("301","Your transaction has been closed / cancelled.<br>Please contact customer support for more information.");
										statusPullMap.put("302","Your account could not be debited due to some reason.<br>Please contact customer support for more information.");
										statusPullMap.put("303","Your KYC(Know-Your-Customer) verification has failed. <br>Please contact customer support for more information.");
										statusPullMap.put("304","Your transaction has timed-out / expired due to inactivity for 7 days.<br>Please contact customer support to re-activate this transaction.");
										statusPullMap.put("401","Your transaction has been put on hold.<br>Please contact customer support for more information.");
										statusPullMap.put("403","Your amount could not be delivered.<br>Please contact customer support.");

										detailedStatus = (String)statusPullMap.get(temp[1]) == null ? "" : (String)statusPullMap.get(temp[1]);
									}
									catch (Throwable t) 
									{
										Logger.log("Error in GETRGTNDETAILS : statusPullMap", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
										detailedStatus = "";
									}
								}
								else	// PUSH
								{
									try
									{
										statusPushMap.put("101", "You have successfully booked your transaction with RemitGuru.<br>Please make sure you log in to your local net banking portal and transfer the funds to our partner bank account which is a local transfer for you.");
										statusPushMap.put("151","Your KYC(Know-Your-Customer) verification call would be done soon. Certain documents may be required by the verificaion team.<br>After verification, your transaction would be processed the next day.");
										statusPushMap.put("152","Your KYC(Know-Your-Customer) verification has been completed.<br>Your transaction would be processed soon.");
										statusPushMap.put("201","We have received your funds in India. The process of transfer is underway & the amount will soon be transferred to your Indian receiver bank a/c.");
										statusPushMap.put("202","Your funds have been sent out to be credited to your receivers account. Reflection of the funds in the receivers account may take some time since timeframe differs from bank to bank.");
										statusPushMap.put("203","Your transaction has been successfully completed with RemitGuru. We request you to please check your Indian receiver bank a/c in the next 4-5 hours, as your Indian receiver bank also needs to update the fund details in its system.");
										statusPushMap.put("301","Your transaction has been closed / cancelled.<br>Please contact customer support for more information.");
										statusPushMap.put("303","Your KYC(Know-Your-Customer) verification has failed. <br>Please contact customer support for more information.");
										statusPushMap.put("304","Your transaction has timed-out / expired due to inactivity for 7 days.<br>Please contact customer support to re-activate this transaction.");
										statusPushMap.put("401","Your transaction has been put on hold.<br>Please contact customer support for more information.");
										statusPushMap.put("403","Your amount could not be delivered.<br>Please contact customer support for more information.");

										detailedStatus = (String)statusPushMap.get(temp[1]) == null ? "" : (String)statusPushMap.get(temp[1]);
									}
									catch (Throwable t) 
									{
										Logger.log("Error in GETRGTNDETAILS : statusPushMap", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
										detailedStatus = "";
									}
								}

								trhDataObj.setSubStatusDesc(detailedStatus);
								
								String corrBankName = "";
								if(temp[6].equals("EUR") || temp[6].equals("SGD"))
									corrBankName = "KKBK";
								else if(temp[6].equals("GBP"))
									corrBankName = "UTIB";
								else
									corrBankName = "INDB";

								ArrayList corrBankAccDtls = new ArrayList();
								try
								{
									BankController bankCntrl = new BankController();
									corrBankAccDtls = bankCntrl.getCorrespondenceBankAccDetails(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), temp[5], temp[6], temp[8], corrBankName); //sendModeCode
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: Could Not Get transactionConfirmation List for Group Id : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + " Login Id : " +  trhDataObj.getLoginId() + " By getCorrespondenceBankAccDetails() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}

								if(corrBankAccDtls != null && corrBankAccDtls.size() > 0)
								{
									String [] tempBank = (String []) corrBankAccDtls.get(0);

									trhDataObj.setBankAcc_labelCode(tempBank[0]);
									trhDataObj.setBankAcc_captionCode(tempBank[1]);
									trhDataObj.setBankAcc_valueCode(tempBank[2]);
								}
							}
							else
							{
								trhDataObj.setReasonCode("4026");
								trhDataObj.setReason("RGTN Not Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
						{
							MerchantPaymentController merchPayCntrl = new MerchantPaymentController();
							TransactionQueriesController txnQuryCntrl = new TransactionQueriesController();
							ArrayList merchData = new ArrayList();
							ArrayList merchDtlData = new ArrayList();
							ArrayList txnData = new ArrayList();

							ArrayList sendMerchData = new ArrayList();
							
							sendMerchData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							sendMerchData.add(trhDataObj.getOrderNo());

							ArrayList merchAmountData = new ArrayList();
							String actualAmount = "";
							String merchantValue = "";
							try
							{
								merchAmountData = getMerchRequestData(sendMerchData);
							}

							catch(Throwable t)
							{	
									Logger.log("4005 ERROR: Could Not Get Records By getSenderDetails() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
						
							Logger.log("merchAmountData : "+merchAmountData.size(), "GETMERCHRGTNDTLS.jsp", "GETMERCHRGTNDTLS", null, Logger.INFO, requestedGroupId);
							if(merchAmountData != null && merchAmountData.size() > 0)
							{
								String [] temp	= (String [])merchAmountData.get(0);
								merchantValue  = temp[0];

								if(merchantValue.contains("~"))
								{
									int start1 = merchantValue.lastIndexOf("~");
									actualAmount = merchantValue.substring(start1+1, merchantValue.length());
									merchantValue = merchantValue.substring(0, start1);
								}
								Logger.log("actualAmount : "+actualAmount, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);

							}
														
							if(!trhDataObj.getRgtn().equals(""))
							{
								try
								{
									txnData  = txnQuryCntrl.getRGTN(trhDataObj.getRgtn(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: Could Not Get Records By getRGTN() for rgtn : " + trhDataObj.getRgtn(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}

							if(txnData != null && txnData.size() > 0)
							{
								String [] temp	= (String [])txnData.get(0);
								trhDataObj.setRgtn(temp[0] == null ? "" : temp[0]);
							}
							}
							
							merchData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							merchData.add(trhDataObj.getRgtn());
							merchData.add(trhDataObj.getOrderNo());
							merchData.add(trhDataObj.getClientId());

							try
							{
								merchDtlData = merchPayCntrl.getMerchantPaymentDetails(merchData);	// merchPayCntrl
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getMerchantPaymentDetails() for rgtn : " + trhDataObj.getRgtn(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(merchDtlData != null && merchDtlData.size() > 0)
							{
								String [] temp	= (String [])merchDtlData.get(0);
								trhDataObj.setRgtn(temp[0] == null ? "" : temp[0]);
								trhDataObj.setStatusCode(temp[11] == null ? "" : temp[11]);
								trhDataObj.setStatusDesc(temp[12] == null ? "" : temp[12]);
								trhDataObj.setSubStatusCode(temp[13] == null ? "" : temp[13]);
								trhDataObj.setSubStatusDesc(temp[14] == null ? "" : temp[14]);
								//trhDataObj.setAmount(temp[7] == null ? "" : temp[7]);
								trhDataObj.setAmount(actualAmount == "" ?  temp[7] : actualAmount);

								trhDataObj.setSendCountry(temp[5] == null ? "" : temp[5]);
								trhDataObj.setSendCurrency(temp[6] == null ? "" : temp[6]);

								trhDataObj.setFirstName(temp[2] == null ? "" : temp[2]);
								trhDataObj.setMiddleName(temp[3] == null ? "" : temp[3]);
								trhDataObj.setLastName(temp[4] == null ? "" : temp[4]);
								
								trhDataObj.setEmail(temp[15] == null ? "" : temp[15]);
								trhDataObj.setMobileNo(temp[16] == null ? "" : temp[16]);

								trhDataObj.setBookingDate(temp[17] == null ? "" : temp[17]);
								trhDataObj.setProcessingDate(temp[18] == null ? "" : temp[18]);
								trhDataObj.setDisbursementDate(temp[19] == null ? "" : temp[19]);

								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4027");
								trhDataObj.setReason("Data Not Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("PERSONALINFO"))
						{
							try
							{
								result  = rgUserCntrl.getSenderDetails(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(), trhDataObj.getUserId());
							}
							catch(Throwable t)
							{
								Logger.log("4005 ERROR: Could Not Get Records By getSenderDetails()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);	
							}

							if(result != null && result.size() > 0)
							{
								String [] temp	= (String [])result.get(0);  

								trhDataObj.setFirstName(temp[0]);
								trhDataObj.setLastName(temp[2]);
								trhDataObj.setGender(temp[3]);
								trhDataObj.setDob(temp[4] != null ? temp[4].replaceAll(" ","-").toUpperCase() : "");			
								trhDataObj.setEmail(temp[5] != null ? temp[5].toUpperCase() : "");
								trhDataObj.setPhoneNo(temp[6]);
								trhDataObj.setMobileNo(temp[7]);
								trhDataObj.setAddress1(temp[8]+"~"+temp[9]+"~"+temp[10]+"~"+temp[11]+"~"+temp[13]);		
								
								rgUserCntrl.rgUserDataObj.setIndustry(temp[14]);
								rgUserCntrl.rgUserDataObj.setIncome(temp[15]);
								
								trhDataObj.setRgUserDataObj(rgUserCntrl.rgUserDataObj);
								
								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4005");
								trhDataObj.setReason("No User Data Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("TRANSACTIONLIST"))
						{
							String txnDetails = "", rgtn = "";
							TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
							ArrayList rgtnData = new ArrayList();
							ArrayList txnListData = new ArrayList();
							
							try
							{
								userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
								trhDataObj.setUserId(userId);
							}
							catch(Throwable t)
							{
								Logger.log("4031 ERROR: getUserId() TRANSACTIONLIST ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(trhDataObj.getRgtn() != null && !trhDataObj.getRgtn().equals(""))
							{
								try
								{
									rgtnData = txnQueryCntrl.getRGTN(trhDataObj.getRgtn(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: TRANSACTIONLIST Could Not Get Records By getRGTN() for rgtn : " + trhDataObj.getRgtn(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}

								if(rgtnData != null && rgtnData.size() > 0)
								{
									String [] temp	= (String []) rgtnData.get(0);
								//	trhDataObj.setRgtn(temp[0] == null ? "" : temp[0]);
									rgtn = temp[0];
								}
							}

							String recvNickName = trhDataObj.getRecvNickName() == null ? "" : trhDataObj.getRecvNickName();
							String status = trhDataObj.getStatus() == null ? "" : trhDataObj.getStatus();

							String fromDate = "", toDate = "";

							if(trhDataObj.getBookingDate() == null || trhDataObj.getBookingDate().equals(""))
							{
								fromDate = "";
								toDate = "";
							}
							else
							{
								fromDate = trhDataObj.getBookingDate().split("~")[0];
								toDate = trhDataObj.getBookingDate().split("~")[1];

								fromDate = fromDate.split("-")[2] + "-" + fromDate.split("-")[1] + "-" + fromDate.split("-")[0];
								toDate = toDate.split("-")[2] + "-" + toDate.split("-")[1] + "-" + toDate.split("-")[0];
							}
								
							try
							{
								if(rgtn.equals("") && (trhDataObj.getRgtn() != null && !trhDataObj.getRgtn().equals("")))
								{

								}
								else
								{
									ArrayList txnListData1 = new ArrayList();
									txnListData1.add(trhDataObj.getGroupId());			//0
									txnListData1.add(trhDataObj.getLoginId());								//1
									txnListData1.add(rgtn);									//2
									txnListData1.add(recvNickName);		//3
									txnListData1.add(status);				//4
									txnListData1.add(fromDate);	//5
									txnListData1.add(toDate);		//6
									txnListData1.add(trhDataObj.getUserId());			//7
									txnListData1.add("");		//8	ExchangeRate
									txnListData1.add("");		//9 CancelTxnFlag
									
									result = txnQueryCntrl.getTransactionList(txnListData1); // , rgtn, recvNickName, status, fromDate, toDate, trhDataObj.getUserId());
								}
							}
							catch(Throwable t)
							{	
								Logger.log("4006 ERROR: getTransactionList() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							//Code For Pagenation
							int vRecSize = 0;
							int startIndex = 0;
							int recPos = 0;
							int limit = 0;
							String sIndex = trhDataObj.getStartIndex() == null ? "0" : trhDataObj.getStartIndex(); 
							
							if(!sIndex.equals("-1"))
							{
								if(sIndex == null){
									startIndex = 0;
								}
								else{
									startIndex = Integer.parseInt(sIndex);
								}
								if(result != null){
									vRecSize = result.size();
								}
								limit = startIndex + recPerPg;

								if ((startIndex + recPerPg) >= vRecSize){
									limit = vRecSize;
									trhDataObj.setHasNext("0");
								}
								else
									trhDataObj.setHasNext(""+vRecSize);
							}
							else
							{
								startIndex = 0 ;
								limit = result.size();
								trhDataObj.setHasNext("0");
							}
							//Code End For Pagenation
							if(startIndex < limit)
							{
								if(result != null && result.size() > 0)
								{
									for(int x = startIndex; x < limit; x++)
									{	
										String [] temp	= (String [])result.get(x);
										//Format : rgtn ~ bookingDate ~ recvFirstName ~ recvLastName ~ recvEmail ~ sendAmount ~ status ~ sendModeCode ~ sendCurrencyCode ~ txnRefNo ~ txnStatus ~ programName ~ recvCurrency recvAmount
										txnDetails = temp[0] + "~" + temp[4] + "~" + temp[11] + "~" + temp[13] + "~" + temp[17] + "~" + temp[7] + "~" + temp[1] + "~" + temp[9] + "~" + temp[6] + "~" + temp[25] + "~" + (temp[1] + "-" + temp[3]) + "~" + temp[26] + "~" + (temp[20] + " " + (temp[24] == null ? (temp[21] == null ? "" : temp[21]) : temp[24]));
										
										txnListData.add(txnDetails);
									}
						
									trhDataObj.setRgtnList(txnListData);
									trhDataObj.setStatus("S");
								}
								else
								{
									trhDataObj.setReasonCode("4006");
									trhDataObj.setReason("No Transaction List Found");
									trhDataObj.setStatus("F");
								}
							}
							else
							{
								trhDataObj.setReasonCode("4041");
								trhDataObj.setReason("No Transaction List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("REFERFRIEND"))
						{
							ReferralController refCntrl = new ReferralController();
							ArrayList referralData = new ArrayList();							
							ArrayList senderResult = new ArrayList();							
							int insResult = -1;
							
							trhDataObj.setUserId(userId);						
							
							try
							{
								senderResult  = rgUserCntrl.getSenderDetails(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(), trhDataObj.getUserId());
							}
							catch(Throwable t)
							{
								Logger.log("4005 ERROR: Could Not Get Records By getSenderDetails for Refer Friend", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);	
							}

							if(senderResult != null && senderResult.size() > 0)
							{
								String [] temp	= (String [])senderResult.get(0);						
								
								referralData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());	//0	
								referralData.add(trhDataObj.getUserId());	//1	
								referralData.add(trhDataObj.getLoginId());	//2	
								referralData.add(trhDataObj.getFirstName()); //3
								referralData.add(trhDataObj.getLastName()); //4
								referralData.add(trhDataObj.getEmail()); //5
								referralData.add(trhDataObj.getMobileNo()); //6
								referralData.add(trhDataObj.getCountry()); //7	
								referralData.add(temp[0]); //8						
								referralData.add(temp[2]); //9
								referralData.add("MOBILE"); //10
																
								try
								{
									insResult = refCntrl.createReferral(referralData);				
								}
								catch(Throwable t)
								{
									Logger.log("4007 ERROR: createReferral(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								finally
								{
									referralData = null;							
								}
							}
							else
							{
								Logger.log("4005 ERROR: No user data found. createReferral(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestedGroupId);
								
							}

							if(insResult == -1)
							{
								trhDataObj.setReasonCode("4007");
								trhDataObj.setReason("Refer Friend Error");
								trhDataObj.setStatus("F");
							}
							else
							{
								trhDataObj.setStatus("S");
							}
						}
						else if(trhDataObj.getRequestType().equals("CONTACTME"))
						{
							ArrayList contactUsData = new ArrayList();
							
							int insResult = -1;

							contactUsData.add(trhDataObj.getFirstName()); //0
							contactUsData.add(trhDataObj.getLastName()); //1
							contactUsData.add(trhDataObj.getEmail()); //2
							contactUsData.add("NA"); //3
							contactUsData.add(trhDataObj.getMobileNo()); //4
							contactUsData.add(""); //5
							contactUsData.add(trhDataObj.getCountry()); //6						
							contactUsData.add("Mobile"); //7
							contactUsData.add(trhDataObj.getIpAddress());	//8
							contactUsData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());	//9	
							contactUsData.add("");	//10
							
							try
							{
								insResult = rgUserCntrl.addRegistrationData(contactUsData);				
							}
							catch(Throwable t)
							{
								Logger.log("4028 ERROR: addRegistrationData(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							finally
							{
								contactUsData = null;							
							}

							if(insResult == -1)
							{
								trhDataObj.setReasonCode("4028");
								trhDataObj.setReason("Contact Me Error");
								trhDataObj.setStatus("F");
							}
							else
							{
								trhDataObj.setStatus("S");
							}
						}
						else if(trhDataObj.getRequestType().equals("GETIFSCDATA"))
						{
							BankController bankCntrl = new BankController();
							ArrayList ifscBankData = new ArrayList();

							try
							{
								ifscBankData = bankCntrl.getBankDetailsforIFSC(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getRecvDataObj().getMicr(),"", "");	// bankCntrl
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getBankDetailsforIFSC() for ifscCode : " + trhDataObj.getRecvDataObj().getMicr(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							if(ifscBankData != null && ifscBankData.size() > 0)
							{
								String [] temp	= (String [])ifscBankData.get(0);
								recvDataObj.setBankName(temp[0] == null ? "" : temp[0]);
								recvDataObj.setBankCity(temp[1] == null ? "" : temp[1]);
								recvDataObj.setBankBranch(temp[2] == null ? "" : temp[2]);
							//	recvDataObj.setIfscCode(temp[3] == null ? "" : temp[3]);
								recvDataObj.setMicr(temp[3] == null ? "" : temp[3]);
								recvDataObj.setBankState(temp[5] == null ? "" : temp[5]);
								recvDataObj.setAddress1(temp[6] == null ? "" : temp[6]);
								recvDataObj.setBankId(temp[7] == null ? "" : temp[7]);
							
								trhDataObj.setStatus("S");
								trhDataObj.setRecvDataObj(recvDataObj);
							}
							else
							{
								trhDataObj.setReasonCode("4029");
								trhDataObj.setReason("No IFSC Data Found");
								trhDataObj.setStatus("F");
							}							
						}
						else if(trhDataObj.getRequestType().equals("RECEIVERADD"))
						{							
							int insResult = -1;
							
							try
							{
								insResult = recvCntrl.addReceiver();			
							}
							catch(Throwable t)
							{
								Logger.log("4030 ERROR: addReceiver(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(insResult == -1)
							{
								trhDataObj.setReasonCode("4030");
								trhDataObj.setReason("Receiver Add Error");
								trhDataObj.setStatus("F");
							}
							else
							{
								trhDataObj.setStatus("S");
							}
						}
						else if(trhDataObj.getRequestType().equals("REGISTRATION"))
						{							
							int insResult = -1;
							
							if(trhDataObj.getRgUserDataObj().getCountryCode().equals("EU"))
							{
								trhDataObj.getRgUserDataObj().setAddress5((trhDataObj.getRgUserDataObj().getAddress5().split("~")[1]).trim());
							}
							
							try
							{
								insResult = rgUserCntrl.createUser();			
							}
							catch(Throwable t)
							{
								Logger.log("4032 ERROR: createUser(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(insResult == -9)
							{
								trhDataObj.setReasonCode("4094");
								trhDataObj.setReason("Duplicate Login ID");
								trhDataObj.setStatus("F");
							}
							else
							{
								if(insResult == -1)
								{
									trhDataObj.setReasonCode("4032");
									trhDataObj.setReason("Registration Error");
									trhDataObj.setStatus("F");
								}
								else
								{
									trhDataObj.setStatus("S");
								}
							}
						}
						else if(trhDataObj.getRequestType().equals("ACHACCADD"))
						{
							int resultExists = 0;
							String processType = trhDataObj.getTxnDataObj().getSendCountryCode().equals("CA") ? "PAD" : "ACH";
							
							try
							{
								resultExists = accCntrl.accountExists(trhDataObj.getTxnDataObj().getSendGroupId(), trhDataObj.getTxnDataObj().getRoutingNo(), trhDataObj.getTxnDataObj().getAchAccountNo(), processType,trhDataObj.getTxnDataObj().getSendUserId());
							}
							catch(Throwable t)
							{
								resultExists = 0;
							}
							if(resultExists != -9)
							{
								ArrayList achAccData = new ArrayList();
								
								int[] achInsResult = new int[2];
								achInsResult[0] = -1;
								achInsResult[1] = -1;
								
								achAccData.add(trhDataObj.getTxnDataObj().getSendGroupId()); //0
								achAccData.add(trhDataObj.getTxnDataObj().getSendUserId()); //1
								achAccData.add(trhDataObj.getTxnDataObj().getSendLoginId()); //2
								achAccData.add(trhDataObj.getTxnDataObj().getSendRoleId()); //3
								achAccData.add(trhDataObj.getTxnDataObj().getSendRoleType()); //4
								achAccData.add(trhDataObj.getTxnDataObj().getAchAccountHolder()); //5
								achAccData.add(trhDataObj.getTxnDataObj().getAchBankName()); //6						
								achAccData.add(trhDataObj.getTxnDataObj().getRoutingNo()); //7
								achAccData.add(trhDataObj.getTxnDataObj().getAchAccountNo());	//8
								achAccData.add(trhDataObj.getTxnDataObj().getAchAccountType());	//9	
								achAccData.add(trhDataObj.getTxnDataObj().getSendCountryCode()); //10
								achAccData.add(trhDataObj.getTxnDataObj().getSendCurrencyCode()); //11
								achAccData.add("Y"); //12
								achAccData.add(trhDataObj.getTxnDataObj().getSsn()); //13
								achAccData.add(processType); //14
								achAccData.add(trhDataObj.getTxnDataObj().getSin()); //15
								
								try
								{
									achInsResult = accCntrl.addAccount(achAccData);				
								}
								catch(Throwable t)
								{
									Logger.log("4035 ERROR: addAccount(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								finally
								{
									achAccData = null;							
								}

								if(achInsResult[0] == -9)
								{
									trhDataObj.setReasonCode("4034");
									trhDataObj.setReason("Duplicate ACH Account");
									trhDataObj.setStatus("F");
								}
								else
								{
									if(achInsResult[0] == -1)
									{
										trhDataObj.setReasonCode("4035");
										trhDataObj.setReason("ACH Account Add Error");
										trhDataObj.setStatus("F");
									}
									else
									{
										trhDataObj.setStatus("S");
									}
								}
							}
							else
							{
								trhDataObj.setReasonCode("4033");
								trhDataObj.setReason("Duplicate ACH Account");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("ACHACCLIST"))
						{
							String achList = "";
							ArrayList achAccList = new ArrayList();
							
							try
							{
								result  = accCntrl.getAccountList(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(), trhDataObj.getCountry(), trhDataObj.getRecvNickName(), "", ""); 
							}
							catch(Throwable t)
							{	
								Logger.log("4036 ERROR: getAccountList() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							//Code For Pagenation
							int vRecSize = 0;
							int startIndex = 0;
							int recPos = 0;
							int limit = 0;
							String sIndex = trhDataObj.getStartIndex() == null ? "0" : trhDataObj.getStartIndex(); 
							
							if(!sIndex.equals("-1"))
							{
								if(sIndex == null){
									startIndex = 0;
								}
								else{
									startIndex = Integer.parseInt(sIndex);
								}
								if(result != null){
									vRecSize = result.size();
								}
								limit = startIndex + recPerPg;

								if ((startIndex + recPerPg) >= vRecSize){
									limit = vRecSize;
									trhDataObj.setHasNext("0");
								}
								else
									trhDataObj.setHasNext(""+vRecSize);
							}
							else
							{
								startIndex = 0 ;
								limit = result.size();
								trhDataObj.setHasNext("0");
							}
							//Code End For Pagenation
							
							if(startIndex < limit)
							{
								if(result != null && result.size() > 0)
								{
									for(int x = startIndex; x < limit; x++)
									{	
										String [] temp	= (String [])result.get(x);
										//Format : achAccId ~ accountHolder ~ bankName ~ accountType ~ recordStatus ~ authStatus ~ accountNo ~ routingNumber
										achList = temp[0] + "~" + temp[7] + "~" + temp[8] + "~" + temp[9] + "~" + temp[10] + "~" + temp[11] + "~" + temp[12] + "~" + temp[13];
										
										achAccList.add(achList);
									}
	
									trhDataObj.setAccountNoList(achAccList);
									trhDataObj.setStatus("S");
								}
								else
								{
									trhDataObj.setReasonCode("4036");
									trhDataObj.setReason("No Account List Found");
									trhDataObj.setStatus("F");
								}
							}
							else
							{
								trhDataObj.setReasonCode("4041");
								trhDataObj.setReason("No Account List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("GETRECVLIST"))
						{
							String recvList = "";
							ArrayList recvData = new ArrayList();
							ArrayList receiverList = new ArrayList();
							
							try
							{
								recvData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
								recvData.add(trhDataObj.getUserId());
								recvData.add(trhDataObj.getLoginId());
								recvData.add("");
								
								result  = recvCntrl.getReceiverDetails(recvData); 
							}
							catch(Throwable t)
							{	
								Logger.log("4037 ERROR: getReceiverDetails() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							//Code For Pagenation
							int vRecSize = 0;
							int startIndex = 0;
							int recPos = 0;
							int limit = 0;
							String sIndex = trhDataObj.getStartIndex() == null ? "0" : trhDataObj.getStartIndex(); 
							
							if(!sIndex.equals("-1"))
							{
								if(sIndex == null){
									startIndex = 0;
								}
								else{
									startIndex = Integer.parseInt(sIndex);
								}
								if(result != null){
									vRecSize = result.size();
								}
								limit = startIndex + recPerPg;

								if ((startIndex + recPerPg) >= vRecSize){
									limit = vRecSize;
									trhDataObj.setHasNext("0");
								}
								else
									trhDataObj.setHasNext(""+vRecSize);
							}
							else
							{
								startIndex = 0 ;
								limit = result.size();
								trhDataObj.setHasNext("0");
							}
							//Code End For Pagenation
							
							if(startIndex < limit)
							{
								if(result != null && result.size() > 0)
								{
									for(int x = startIndex; x < limit; x++)
									{	
										String [] temp	= (String [])result.get(x);
										//Format : nickName ~ firstName ~ lastName ~ address1 ~ countryCode ~ state ~ city ~ pinCode ~ resPhone ~ mobile ~ roleId
										recvList = temp[3] + "~" + temp[6] + "~" + temp[8] + "~" + temp[11] + "~" + temp[12] + "~" + temp[13] + "~" + temp[14] + "~" +temp[15] + "~" + temp[17] + "~" + temp[19] + "~" + temp[4];
										
										receiverList.add(recvList);
									}
	
									trhDataObj.setReceiverList(receiverList);
									trhDataObj.setStatus("S");
								}
								else
								{
									trhDataObj.setReasonCode("4037");
									trhDataObj.setReason("No Receiver List Found");
									trhDataObj.setStatus("F");
								}
							}
							else
							{
								trhDataObj.setReasonCode("4041");
								trhDataObj.setReason("No Receiver List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("ACHACCVERIFY"))
						{
							int verifyResult = -1;
							DecimalFormat formatter = new DecimalFormat("#0.00");
							
							trhDataObj.getTxnDataObj().setAmount1("" + formatter.format(Double.parseDouble(""+trhDataObj.getTxnDataObj().getAmount1().trim())));
							trhDataObj.getTxnDataObj().setAmount2("" + formatter.format(Double.parseDouble(""+trhDataObj.getTxnDataObj().getAmount2().trim())));
							trhDataObj.getTxnDataObj().setAmount3("" + formatter.format(Double.parseDouble(""+trhDataObj.getTxnDataObj().getAmount3().trim())));
							
							ArrayList achBankAccData = new ArrayList();

							achBankAccData.add(trhDataObj.getTxnDataObj().getSendGroupId());	//0
							achBankAccData.add(trhDataObj.getTxnDataObj().getSendUserId());		//1
							achBankAccData.add(trhDataObj.getTxnDataObj().getSendLoginId());	//2
							achBankAccData.add(trhDataObj.getTxnDataObj().getSendRoleId());		//3
							achBankAccData.add(trhDataObj.getTxnDataObj().getSendRoleType());	//4
							achBankAccData.add(trhDataObj.getTxnDataObj().getAchAccId().trim());//5
							
							achBankAccData.add("" + formatter.format(Double.parseDouble(""+trhDataObj.getTxnDataObj().getAmount1().trim())));	//6
							achBankAccData.add("" + formatter.format(Double.parseDouble(""+trhDataObj.getTxnDataObj().getAmount2().trim())));	//7
							achBankAccData.add("" + formatter.format(Double.parseDouble(""+trhDataObj.getTxnDataObj().getAmount3().trim())));	//8
							
							try
							{
								verifyResult = accCntrl.verifyAccount(achBankAccData);				
							}
							catch(Throwable t)
							{
								Logger.log("4038 ERROR: verifyAccount(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(verifyResult == -1)
							{
								trhDataObj.setReasonCode("4038");
								trhDataObj.setReason("ACH Account Verify Error");
								trhDataObj.setStatus("F");
							}
							else
							{
								trhDataObj.setStatus("S");
							}
						}
						else if(trhDataObj.getRequestType().equals("IDCHECK"))
						{
							ArrayList resultSSN = new ArrayList();

							try
							{
								resultSSN  = rgUserCntrl.getSenderSSNDetail(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getUserId());
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getSenderSSNDetail() for userId : " + trhDataObj.getUserId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(resultSSN != null && resultSSN.size() > 0)
							{
								String [] temp	= (String [])resultSSN.get(0);
								
								if(trhDataObj.getCountry().equals("US"))
								{
									rgUserCntrl.rgUserDataObj.setUniqueIdentifierType("ssn");
									rgUserCntrl.rgUserDataObj.setUniqueIdentifierValue(temp[0] == null ? "" : temp[0]);
								}
								else if(trhDataObj.getCountry().equals("CA"))
								{
									rgUserCntrl.rgUserDataObj.setUniqueIdentifierType("sin");
									rgUserCntrl.rgUserDataObj.setUniqueIdentifierValue(temp[3] == null ? "" : temp[3]);
								}
								
								trhDataObj.setStatus("S");
								trhDataObj.setRgUserDataObj(rgUserCntrl.rgUserDataObj);
							}
							else
							{
								trhDataObj.setReasonCode("4046");
								trhDataObj.setReason("IDCHECK Error");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("PERSONALINFOEDIT"))
						{
							ArrayList userData = new ArrayList();
							
							int insResult = -1;

							userData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()); //0
							userData.add(trhDataObj.getLoginId()); //1
							userData.add(trhDataObj.getUserId()); //2
							userData.add(trhDataObj.getPhoneNo()); //3
							userData.add(trhDataObj.getMobileNo()); //4
							userData.add(trhDataObj.getRgUserDataObj().getIndustry()); //5
							userData.add(trhDataObj.getRgUserDataObj().getIncome()); //6						
							
							try
							{
								insResult = rgUserCntrl.modifyProfile(userData);				
							}
							catch(Throwable t)
							{
								Logger.log("4049 ERROR: modifyProfile(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							finally
							{
								userData = null;							
							}

							if(insResult == -1)
							{
								trhDataObj.setReasonCode("4048");
								trhDataObj.setReason("Edit Profile Error");
								trhDataObj.setStatus("F");
							}
							else
							{
								trhDataObj.setStatus("S");
							}
						}
						else if(trhDataObj.getRequestType().equals("IPCOUNTRYCHECK"))
						{
							ArrayList ipCountry	=	new ArrayList();
							ipCountry.add(trhDataObj.getIpAddress());
							ipCountry.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							ipCountry.add(null);
							
							try
							{
								RGUtil rgUtil = new RGUtil();
								result = rgUtil.getIPCountryStateCityZipData(ipCountry);
							}
							catch(Throwable t)
							{
								Logger.log("4050 ERROR: getIPCountryStateCityZipData(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(result != null && result.size() > 0)
							{	
								trhDataObj.setCountry(((String[])result.get(0))[3]);
								rgUserCntrl.rgUserDataObj.setCountryCode(((String[])result.get(0))[2]);
								
								trhDataObj.setRgUserDataObj(rgUserCntrl.rgUserDataObj);
								
								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4051");
								trhDataObj.setReason("Error Getting User IP Country");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("SCHEDULEREMINDER"))
						{
							ArrayList payments = new ArrayList();
							
							String startDate = trhDataObj.getBookingDate().split("/")[2] + "-" + trhDataObj.getBookingDate().split("/")[1] + "-" + trhDataObj.getBookingDate().split("/")[0];
							
							payments.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()   		);//0 sendGroupId    
							payments.add(trhDataObj.getUserId()			);//1 UserId      
							payments.add(trhDataObj.getLoginId()	    );//2 loginId     
							payments.add("2"							);//3 roleId
							payments.add((trhDataObj.getSendCountry().split("-")[0]).trim()	);//4 sendcountrycode
							payments.add((trhDataObj.getSendCountry().split("-")[1]).trim() );//5 sendcurrencycode								 
							payments.add(trhDataObj.getRecvCountry().split("-")[0]			);//6 reccountrycode								                 
							payments.add(trhDataObj.getRecvCountry().split("-")[1]			);//7 recurrecycode	
							payments.add(trhDataObj.getSendMode().split("-")[0]			);//8 sendmode 	
							payments.add(trhDataObj.getSendMode().split("-")[1]			);//9 programcode		                 		  
							payments.add((trhDataObj.getReceiver().split("~")[0]).trim()	);//10 recvgroupid				
							payments.add((trhDataObj.getReceiver().split("~")[1]).trim()	);//11 recuserid				
							payments.add((trhDataObj.getReceiver().split("~")[2]).trim()	);//12 redvLogin				
							payments.add((trhDataObj.getReceiver().split("~")[4]).trim()	);//13 recRoleId				
							payments.add((trhDataObj.getReceiver().split("~")[3]).trim()	);//14 recvNickName				
							payments.add(trhDataObj.getAmount().trim()	);//15 amount					
							payments.add(trhDataObj.getBankName().trim());//16 bankName		

							String schAccNo = trhDataObj.getAccountNo().trim();
							String encAcchAccNo = "";
							try
							{
								Logger.log("Encrypted SchAccNumber : "+schAccNo, "wsCall.jsp", "encryptionCol", null, Logger.INFO, requestedGroupId);
								EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
								encAcchAccNo = encDec.encryptString(schAccNo.trim());
								Logger.log("encrypting data : "+schAccNo+" val : "+encAcchAccNo, "wsCall.jsp", "wsCall", null, Logger.INFO, requestedGroupId);
							}
							catch(Throwable t)
							{
								encAcchAccNo = schAccNo;
								Logger.log("Error while encrypting data : "+schAccNo, "wsCall.jsp", "wsCall", t, Logger.CRITICAL, requestedGroupId);
							}

							payments.add(encAcchAccNo.trim()	);//17 accountNo								
							payments.add(trhDataObj.getNoOfTxn().trim()	);//18 no of transaction							
							payments.add("0");//19 nextduedate(frequency added)
							payments.add(startDate.trim()				);//20 nextduedate(startdate added)
							payments.add(startDate.trim()				);//21 startdate
							payments.add(trhDataObj.getFrequency().trim()	);//22 frequency
							payments.add(trhDataObj.getPurpose().trim()	);//23 purpose
							payments.add(trhDataObj.getPersonalMessage().trim()	);//24 message
							payments.add("A"							);//25 status
							payments.add(trhDataObj.getLoginId()		);//26 updatedBy							
							
							int srResult = -1;
							
							RecurringPaymentsController recPayCntrl = new RecurringPaymentsController();
							
							try
							{	
								srResult = recPayCntrl.addSchedulePayments(payments); //recPayCntrl 
							}
							catch(Throwable t)
							{
								Logger.log("4073 ERROR: addSchedulePayments()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(srResult == -9)
							{
								trhDataObj.setReasonCode("4074");
								trhDataObj.setReason("Thank You, your Scheduled Reminder Request has not been added");
								trhDataObj.setStatus("F");
							}
							else
							{
								if(srResult == -1)
								{
									trhDataObj.setReasonCode("4075");
									trhDataObj.setReason("Thank You, your Scheduled Reminder Request has not been added");
									trhDataObj.setStatus("F");
								}
								else
								{
									trhDataObj.setStatus("S");
								}
							}
						}
						else if(trhDataObj.getRequestType().equals("SCHEDULEREMITTANCE"))
						{
							ArrayList payments1 = new ArrayList();
							
							String accountHolder = " ", bankName = " ", routingNo = " ", accountType = " ", accountNo = " ";
							
							try
							{
								payments1 = accCntrl.getACHAccontDtl(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(), trhDataObj.getAchAccount(), trhDataObj.getSendCountry().split("-")[0], trhDataObj.getSendCountry().split("-")[1]);  //accCntrl
								
								if(payments1 != null && payments1.size() > 0)
								{
									String [] temp = (String []) payments1.get(0);
									
									accountHolder = temp[7];
									bankName = temp[8];
									routingNo = temp[9];
									accountNo = temp[10];
									accountType = temp[11];
								}
								else
								{
									Logger.log("Invalid Acccount Details else", "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestedGroupId);
								}
							}
							catch(Throwable t)
							{
								Logger.log("Invalid Acccount Details catch",  "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.WARNING, requestedGroupId);
							}
							
							ArrayList payments = new ArrayList();
							
							String startDate = trhDataObj.getBookingDate().split("/")[2] + "-" + trhDataObj.getBookingDate().split("/")[1] + "-" + trhDataObj.getBookingDate().split("/")[0];
							
							payments.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()   		);//0 sendGroupId    
							payments.add(trhDataObj.getUserId()			);//1 UserId      
							payments.add(trhDataObj.getLoginId()	    );//2 loginId     
							payments.add("2"							);//3 roleId
							payments.add((trhDataObj.getSendCountry().split("-")[0]).trim()	);//4 sendcountrycode
							payments.add((trhDataObj.getSendCountry().split("-")[1]).trim() );//5 sendcurrencycode								 
							payments.add("IN"							);//6 reccountrycode								                 
							payments.add("INR"							);//7 recurrecycode	
							payments.add(trhDataObj.getSendMode()		);//8 sendmode 	
							payments.add("NORMAL"						);//9 programcode		                 		  
							payments.add((trhDataObj.getReceiver().split("~")[0]).trim()	);//10 recvgroupid				
							payments.add((trhDataObj.getReceiver().split("~")[1]).trim()	);//11 recuserid				
							payments.add((trhDataObj.getReceiver().split("~")[2]).trim()	);//12 redvLogin				
							payments.add((trhDataObj.getReceiver().split("~")[4]).trim()	);//13 recRoleId				
							payments.add((trhDataObj.getReceiver().split("~")[3]).trim()	);//14 recvNickName				
							payments.add(trhDataObj.getAmount().trim()	);//15 amount
							payments.add(trhDataObj.getAchAccount().trim()	);//16 achAccount
							payments.add(routingNo.trim()				);//17 routingNo
							payments.add(accountNo.trim()				);//18 accountNo								
							payments.add(accountType.trim()				);//19 accountType
							payments.add(bankName.trim()				);//20 bankName
							payments.add(accountHolder.trim()			);//21 accountHolder
							payments.add(trhDataObj.getNoOfTxn().trim()	);//22 no of transaction							
							payments.add(trhDataObj.getFrequency().trim()	);//23 nextduedate(frequency added)
							payments.add(startDate.trim()				);//24 nextduedate(startdate added)
							payments.add(startDate.trim()				);//25 startdate
							payments.add(trhDataObj.getFrequency().trim()	);//26 frequency
							payments.add(trhDataObj.getPurpose().trim()	);//27 purpose
							payments.add(trhDataObj.getPersonalMessage().trim()	);//28 message
							payments.add("A"							);//29 status
							payments.add(trhDataObj.getLoginId()		);//30 updatedBy							
							
							int[] srResult = null;
							
							RecurringPaymentsController recPayCntrl = new RecurringPaymentsController();
							
							try
							{	
								srResult = recPayCntrl.addRecurringPayments(payments); //recPayCntrl 
							}
							catch(Throwable t)
							{
								Logger.log("4077 ERROR: addRecurringPayments()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(srResult[0] == -9)
							{
								trhDataObj.setReasonCode("4078");
								trhDataObj.setReason("Please check one or more of the inputs while attempting to add a Reminder or a Scheduled Remittance Transfer&#46;<br>Please call or email us in case you need any help&#46; Thank You");
								trhDataObj.setStatus("F");
							}
							else
							{
								if(srResult[0] == -1)
								{
									trhDataObj.setReasonCode("4079");
									trhDataObj.setReason("Please check one or more of the inputs while attempting to add a Reminder or a Scheduled Remittance Transfer&#46;<br>Please call or email us in case you need any help&#46; Thank You");
									trhDataObj.setStatus("F");
								}
								else
								{
									trhDataObj.setStatus("S");
								}
							}
						}
						else if(trhDataObj.getRequestType().equals("QUICKTRANSFER"))
						{
							String fxConvStr = "";
							
							ArrayList fxConvData = new ArrayList();
							
							fxConvData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							fxConvData.add(trhDataObj.getSendMode());
							fxConvData.add(trhDataObj.getReceiver());
							fxConvData.add(trhDataObj.getAmount());
							fxConvData.add(trhDataObj.getRecvMode());
							fxConvData.add(trhDataObj.getSendCountry());
							fxConvData.add(trhDataObj.getRecvCountry());
							fxConvData.add(trhDataObj.getLoginId());

							if(trhDataObj.getLoginId().equals("DUMMYLOGINID"))
								fxConvData.add("DUMMYUSERID");
							else
								fxConvData.add(trhDataObj.getUserId());
							
							fxConvData.add(trhDataObj.getDestAmount());
							
							try
							{
								TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
								fxConvStr = txnQuriesCntrl.getFXConversion(fxConvData);
							}
							catch(Throwable t)
							{
								Logger.log("4053 ERROR: getFXConversion()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(!fxConvStr.equals("") && fxConvStr.indexOf("|") > -1)
							{
								trhDataObj.setDestAmount(fxConvStr.split("\\|")[0]);
								trhDataObj.setCurrencyRate(fxConvStr.split("\\|")[1]);
								trhDataObj.setFee(fxConvStr.split("\\|")[2]);
								trhDataObj.setAmount(fxConvStr.split("\\|")[3]);
								trhDataObj.setSendAmtMsg(fxConvStr.split("\\|")[4]);
								trhDataObj.setRiskLimitCompatible(Boolean.valueOf(fxConvStr.split("\\|")[5]));
								trhDataObj.setCurrencyCode(fxConvStr.split("\\|")[6]);
								trhDataObj.setSendAmtErrCode(fxConvStr.split("\\|")[7]);
								
								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4054");
								trhDataObj.setReason("Error Getting FX Conversion");
								trhDataObj.setStatus("F");
							}														
						}
						else if(trhDataObj.getRequestType().equals("REPEATREMITTANCE"))
						{
							String txnBlockFlag = "Y";
							ArrayList resultAccessFlags = new ArrayList();
							try
							{
								resultAccessFlags = rgUserCntrl.getAccessFlagsForSender(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getUserId(), trhDataObj.getLoginId()); //rgUserCntrl

								if(resultAccessFlags != null && resultAccessFlags.size() > 0)
								{
									String [] temp	= (String [])resultAccessFlags.get(0);
									txnBlockFlag	= temp[3];
									Logger.log("txnBlockFlag "+txnBlockFlag + " trhDataObj.getLoginId() : " + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
								}
							}
							catch(Throwable t)
							{
								Logger.log("getAccessFlagsForSender trhDataObj.getLoginId()  " + trhDataObj.getLoginId() , "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(txnBlockFlag.equals("N"))
							{
							ArrayList repeatData = new ArrayList();
							
							try
							{
								RPTransactionsController rpTxnCntrl = new RPTransactionsController();
								repeatData = rpTxnCntrl.repeatRemittance(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getRgtn());
							}
							catch(Throwable t)
							{
								Logger.log("4055 ERROR: repeatRemittance()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(repeatData != null && repeatData.size() > 1)
							{
								if(((String)repeatData.get(1)).equals("S"))
								{
									trhDataObj.setRgtn(((String)repeatData.get(0)));
									trhDataObj.setTxnRefNumber(((String)repeatData.get(3)));
									trhDataObj.setStatus("S");
									
									trhDataObj.setSendMode((String)repeatData.get(9));
									trhDataObj.setSendCountry((String)repeatData.get(5) + "-" + (String)repeatData.get(6));
									trhDataObj.setAmount((String)repeatData.get(11));

									BankController bankCntrl = new BankController();
									ArrayList correspondenceBankAccDetails = new ArrayList();
									ArrayList fileData = new ArrayList();
									ArrayList bankData = new ArrayList();
									String bankId = "";
									
									try
									{
										fileData.add(((String)repeatData.get(4)));	//groupId
										fileData.add(((String)repeatData.get(5)));  //sendCountry
										fileData.add(((String)repeatData.get(6))); //sendCurrency

										bankData = bankCntrl.getCorrespondenceBankId(fileData);	//bankCntrl

										if(bankData != null && bankData.size() > 0)
										{													
											bankId = ((String [])bankData.get(0))[0];
										}
									}
									catch(Throwable t)
									{
										Logger.log("Error in getCorrespondenceBankId()", "Bank.java", "Bank", t, Logger.CRITICAL, requestedGroupId);
									}
									finally
									{
										fileData = null;
										bankData = null;
									}
									
									try
									{
										correspondenceBankAccDetails  = bankCntrl.getCorrespondenceBankAccDetails((String)repeatData.get(4), (String)repeatData.get(5), (String)repeatData.get(6), ((String)repeatData.get(9)).split("-")[0], bankId);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Could Not Get transactionConfirmation List for Group Id : " + ((String)repeatData.get(0)) + " Login Id : " +  ((String)repeatData.get(10)) + " By getCorrespondenceBankAccDetails() ", "transactionConfirmation.jsp", "transactionConfirmation", t, Logger.CRITICAL, requestedGroupId);
									}

									if(correspondenceBankAccDetails != null && correspondenceBankAccDetails.size() > 0)
									{
										String [] temp	= (String [])correspondenceBankAccDetails.get(0);
										trhDataObj.setBankAcc_labelCode(temp[0]);
										trhDataObj.setBankAcc_captionCode(temp[1]);
										trhDataObj.setBankAcc_valueCode(temp[2]);										
									}
								}
							}
							else if(repeatData != null  &&  repeatData.size() == 1 && ((String)repeatData.get(0)).equals("-2"))
							{
								trhDataObj.setReasonCode("9005");
								trhDataObj.setReason("Receiver Not Found");
								trhDataObj.setStatus("F");
							}
							else
							{
								trhDataObj.setReasonCode("9004");
								trhDataObj.setReason("Error in Repeat Remittance");
								trhDataObj.setStatus("F");
							}
						}
							else
							{
								errCode = "5001";
								errMsg = "We are sorry for the inconvenience caused to you. You will not be able to make remittance transfers since this login ID is inactive. Please contact our customer support team for more details.";	
								Logger.log("Ptransaction blocked!\nUser : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + "\t" + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
							}
						}
						else if(trhDataObj.getRequestType().equals("RECEIVERREMOVE"))
						{
							int rrResult = -1;
							
							try
							{
								rrResult = recvCntrl.deleteReceiverData(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getUserId(), trhDataObj.getLoginId(), trhDataObj.getRecvNickName());				
							}
							catch(Throwable t)
							{
								Logger.log("4057 ERROR: deleteReceiverData(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(rrResult == -1)
							{
								trhDataObj.setReasonCode("4058");
								trhDataObj.setReason("Receiver Remove Error");
								trhDataObj.setStatus("F");
							}
							else
							{
								trhDataObj.setStatus("S");
							}
						}
						else if(trhDataObj.getRequestType().equals("FORGOTPASSWORD"))
						{
							ArrayList forgotPasswordData = new ArrayList();

							forgotPasswordData.add(trhDataObj.getLoginId());
							forgotPasswordData.add(trhDataObj.getDob());
							forgotPasswordData.add(trhDataObj.getRoleType());
							forgotPasswordData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());

							int fgPasswd = -1;
							
							try
							{
								fgPasswd = rgUserCntrl.forgotPassword(forgotPasswordData);				
							}
							catch(Throwable t)
							{
								Logger.log("4059 ERROR: forgotPassword()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							finally
							{
								forgotPasswordData = null;
							}
							
							if(fgPasswd == -9)
							{
								trhDataObj.setReasonCode("4060");
								trhDataObj.setReason("Forgot Password Error - Invalid Credentials");
								trhDataObj.setStatus("F");
							}
							else
							{
								if(fgPasswd == -1)
								{
									trhDataObj.setReasonCode("4061");
									trhDataObj.setReason("Forgot Password Error");
									trhDataObj.setStatus("F");
								}
								else
								{
									trhDataObj.setStatus("S");
								}
							}
						}
						else if(trhDataObj.getRequestType().equals("UNLOCKACCOUNT"))
						{
							ArrayList userData = new ArrayList();

							userData.add(trhDataObj.getLoginId());	//0
							userData.add(trhDataObj.getDob());		//1
							userData.add(trhDataObj.getRoleType()); //2
							userData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());  //3
							userData.add("Unlock Account");        //4

							int uaResult = -1;
							
							try
							{
								uaResult = rgUserCntrl.unlockAccount(userData);				
							}
							catch(Throwable t)
							{
								Logger.log("4062 ERROR: unlockAccount()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							finally
							{
								userData = null;
							}
							
							if(uaResult == -9)
							{
								trhDataObj.setReasonCode("4063");
								trhDataObj.setReason("Sorry ! your details do not match.");
								trhDataObj.setStatus("F");
							}
							else if(uaResult == -8)
							{
								trhDataObj.setReasonCode("4064");
								trhDataObj.setReason("Your account is not locked !");
								trhDataObj.setStatus("F");
							}
							else if(uaResult == -7)
							{
								trhDataObj.setReasonCode("4065");
								trhDataObj.setReason("Your account was unlocked once in last 24 hours. You cannot unlock it again. Please contact the Customer Support Team or e-mail us at support@remitguru.com to get your account unlocked.");
								trhDataObj.setStatus("F");
							}
							else 
							{
								if(uaResult == -1)
								{
									trhDataObj.setReasonCode("4066");
									trhDataObj.setReason("Sorry ! your account could not be unlocked.");
									trhDataObj.setStatus("F");
								}
								else
								{
									trhDataObj.setStatus("S");
								}
							}
						}
						else if(trhDataObj.getRequestType().equals("CHANGEPASSWORD"))
						{
							ArrayList passwordData = new ArrayList();

							passwordData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							passwordData.add(trhDataObj.getUserId());
							passwordData.add(trhDataObj.getLoginId());
							passwordData.add(trhDataObj.getRoleType());
							passwordData.add(trhDataObj.getPassword());
							passwordData.add(trhDataObj.getNewPassword());
							passwordData.add(trhDataObj.getNewPassword());
							
							int cpResult = -1;
							
							try
							{
								cpResult = rgUserCntrl.modifyPassword(passwordData);				
							}
							catch(Throwable t)
							{
								Logger.log("4068 ERROR: modifyPassword(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							finally
							{
								passwordData = null;
							}

							if(cpResult == -9)
							{
								trhDataObj.setReasonCode("4069");
								trhDataObj.setReason("The old password typed by you does not match with the existing password.");
								trhDataObj.setStatus("F");
							}
							else if(cpResult == -7)
							{
								String CHECK_NO_OF_RECENT_PASSWORDS = EnvProperties.getValue("CHECK_NO_OF_RECENT_PASSWORDS");
								
								Logger.log("getPropertyValueIfAvailable : groupId = " + requestedGroupId + "| proeprtyName = " + CHECK_NO_OF_RECENT_PASSWORDS + " |incomingVariable = " + CHECK_NO_OF_RECENT_PASSWORDS, "API_User.java", "User", null, Logger.INFO, requestedGroupId);
								String propertyVal = new RGUtil().getPropertyValueFromDBIfAvailable(requestedGroupId, "CHECK_NO_OF_RECENT_PASSWORDS", CHECK_NO_OF_RECENT_PASSWORDS + "");
								if (propertyVal != null) CHECK_NO_OF_RECENT_PASSWORDS = propertyVal;
								
								Map<String, String> map = new HashMap<String, String>();
								map.put("context",CHECK_NO_OF_RECENT_PASSWORDS);
								
								trhDataObj.setReasonCode("4070");
								trhDataObj.setReason(EnvProperties.getErrorMessage("constraint.samePasswords.violated",map, SQLRepository.getDBLanguage(requestedGroupId)));
								//trhDataObj.setReason("Please try again with a new password as the one entered by you was previously used. For security reasons you can not use the passwords used by you in your past 10 attempts.")
								trhDataObj.setStatus("F");
							}
							else 
							{
								if(cpResult == -1)
								{
									trhDataObj.setReasonCode("4071");
									trhDataObj.setReason("Please check your inputs and try again&#46;Thank you");
									trhDataObj.setStatus("F");
								}
								else
								{
									trhDataObj.setStatus("S");
								}
							}
						}
						else if(trhDataObj.getRequestType().equals("RACB"))
						{
							String to="support@remitguru.com";
							String from ="contact@remitguru.com";
							String mailResult = "", msg = "", contactNo = trhDataObj.getPhoneNo();
							String WEB_NAME	= EnvProperties.getValue("WEB_NAME") == null ? "" : EnvProperties.getValue("WEB_NAME");

							String subject = "RACB - " + trhDataObj.getFirstName() + " / " + trhDataObj.getCountry();
							String content = "Name : " + trhDataObj.getFirstName() + "\nCountry : " + trhDataObj.getCountry() + "\nEmail ID : " + trhDataObj.getLoginId() + "\nPhone No : " + trhDataObj.getPhoneNo() + "\nSource : " + ((trhDataObj.getSessionId() == null ? "Pre" : "Post") + "-Login") + "\n\nRequested a Call Back" + "\n\n\n\n* Mail Source : " + WEB_NAME;

							int result1 = -1;
							
							MailPool mp = new MailPool();
							mailResult = mp.simpleMailSend(to, from, "", "", subject, content, "", trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());

							if(mailResult.equalsIgnoreCase("true"))
							{
								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4080");
								trhDataObj.setReason(trhDataObj.getSessionId() == null ? "Sorry. Request failed." : "Mail Sending failed");
								trhDataObj.setStatus("F");
							}

							ArrayList racbData = new ArrayList();

							racbData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							racbData.add(trhDataObj.getFirstName());
							racbData.add(trhDataObj.getCountry());
							racbData.add(trhDataObj.getLoginId());
							racbData.add(trhDataObj.getPhoneNo());
							racbData.add(trhDataObj.getSessionId() == null ? "N" : "R");
							racbData.add(trhDataObj.getIpAddress());
							racbData.add("");

							int insResult = -1;

							try
							{
								insResult = rgUserCntrl.insertCallbackRequest(racbData);//rgUserCntrl
							}
							catch(Throwable t)
							{
								Logger.log("4081 ERROR: insertCallbackRequest()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
						}
						else if(trhDataObj.getRequestType().equals("REPEATREMITTANCELIST"))
						{
							int txnCnt = 0;
							String txnDetails = "";
							ArrayList txnListData = new ArrayList();
							ArrayList receiverList = new ArrayList();

							TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
							
							try
							{
								userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
								trhDataObj.setUserId(userId);
							}
							catch(Throwable t)
							{
								Logger.log("4082 ERROR: getUserId() REPEATREMITTANCELIST", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							try
							{
								ArrayList txnListData1 = new ArrayList();
								txnListData1.add(trhDataObj.getGroupId());			//0
								txnListData1.add(trhDataObj.getLoginId());								//1
								txnListData1.add("");									//2
								txnListData1.add("");		//3
								txnListData1.add("");				//4
								txnListData1.add("");	//5
								txnListData1.add("");		//6
								txnListData1.add(trhDataObj.getUserId());			//7
								txnListData1.add("");		//8	ExchangeRate
								txnListData1.add("");		//9 CancelTxnFlag
								
								result  = txnQueryCntrl.getTransactionList(txnListData1); 
							}
							catch(Throwable t)
							{	
								Logger.log("4083 ERROR: getTransactionList() REPEATREMITTANCELIST", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							try
							{
								receiverList = recvCntrl.getReceiverList(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId());
							}
							catch(Throwable t)
							{	
								Logger.log("4084 ERROR: Could Not Get Receiver List for Group Id : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + " Login Id : " +  trhDataObj.getLoginId() + " By getReceiverList() ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							//Code For Pagenation
							int vRecSize = 0;
							int startIndex = 0;
							int recPos = 0;
							int limit = 0;
							String sIndex = trhDataObj.getStartIndex() == null ? "0" : trhDataObj.getStartIndex(); 
							
							if(!sIndex.equals("-1"))
							{
								if(sIndex == null){
									startIndex = 0;
								}
								else{
									startIndex = Integer.parseInt(sIndex);
								}
								if(result != null){
									vRecSize = result.size();
								}
								limit = startIndex + recPerPg;

								if ((startIndex + recPerPg) >= vRecSize){
									limit = vRecSize;
									trhDataObj.setHasNext("0");
								}
								else
									trhDataObj.setHasNext(""+vRecSize);
							}
							else
							{
								startIndex = 0 ;
								limit = result.size();
								trhDataObj.setHasNext("0");
							}
							//Code End For Pagenation
							if(startIndex < limit)
							{
								if(result != null && result.size() > 0)
								{
									String [] tempData = (String [])result.get(0);
									String senderUserId	= tempData[14] == null ? "" : tempData[14];
									String senderFirstName	= tempData[15] == null ? "" : tempData[15];
									String senderLastName = tempData[16] == null ? "" : tempData[16];
									int recCount = 0 ;// TO add only "recPerPg" records to list
								//	RGUtil rgUtil = new RGUtil();
	
									for(int x = 0; x < result.size(); x++)
									{
										boolean recvPresent = false;
	
										String [] temp	= (String [])result.get(x);
									//	String time = rgUtil.calculateTimeZone(temp[4] == null ? "" : temp[4],"MMM dd yyyy h:mma","+05:30",trhDataObj.getTimeZone());
	
										if(receiverList != null && receiverList.size() > 0)
										{
											for(int x1 = 0; x1 < receiverList.size(); x1++)
											{
												String [] temp1	= (String []) receiverList.get(x1);
	
												if(temp1[3].equals(temp[10]))
												{
													recvPresent = true;
													break;
												}
											}
										}
	
										if(recvPresent && (temp[26].equalsIgnoreCase("NORMAL") || temp[26].equalsIgnoreCase("FER") || temp[26].equalsIgnoreCase("FIXF")))
										{
											txnCnt = txnCnt + 1;

											//Format : rgtn ~ bookingDate ~ recvNickName ~ recvCountry ~ sendCurrency sendAmount ~ sendModeDesc ~ recvCurrency recvAmount ~ recvModeCode ~ txnRefNo ~ txnStatus
											txnDetails = temp[0] + "~" + temp[4] + "~" + temp[10] + "~" + temp[19] + "~" + (temp[6] + " " + temp[7]) + "~" + temp[9] + "~" + (temp[20] + " " + (temp[24] == null ? (temp[21] == null ? "" : temp[21]) : temp[24])) + "~" + temp[22] + "~" + temp[25] + "~" + temp[3];
										
											if(((x+1) > startIndex && recCount < limit) || sIndex.equals("-1"))
											{
												txnListData.add(txnDetails);
												recCount++;
											}
										}
									}
									
									if(!sIndex.equals("-1"))
									{
										ArrayList txnListDataTemp = new ArrayList();

										for(int i = 0 ; i < txnListData.size() ; i++)
										{
											if(i >= txnListData.size()-recPerPg)
											{
												txnListDataTemp.add(txnListData.get(i));
											}
										}

										txnListData = txnListDataTemp;
									}									
	
									trhDataObj.setRgtnList(txnListData);
									trhDataObj.setStatus("S");
								}
								else
								{
									trhDataObj.setReasonCode("4086");
									trhDataObj.setReason("No REPEAT A REMITTANCE List Found");
									trhDataObj.setStatus("F");
								}
							}
							else
							{
								trhDataObj.setReasonCode("4041");
								trhDataObj.setReason("No REPEAT A REMITTANCE List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("FEEDBACK"))
						{
							String to = "support@remitguru.com,info@remitguru.com,cro@avenues.in";
							String from = "contact@remitguru.com";
							String mailResult = "", msg = "";
							String WEB_NAME	= EnvProperties.getValue("WEB_NAME") == null ? "" : EnvProperties.getValue("WEB_NAME");
							String subject = "RemitGuru - FeedBack";
							
							String mobileNo = trhDataObj.getMobileNo() == null ? "" : trhDataObj.getMobileNo();

							String[] quesAnsArr = trhDataObj.getStatusDesc().split("~");
							trhDataObj.setStatusDesc(trhDataObj.getStatusDesc().substring(0, trhDataObj.getStatusDesc().lastIndexOf("~") - 1));

							String content = " Name : " + trhDataObj.getFirstName() + "\n Email ID : " + trhDataObj.getLoginId() + "\n Mobile : " + mobileNo + "\n Feed Back : " + trhDataObj.getPersonalMessage() + "\n Country : " + trhDataObj.getCountry() + "\n Post Login" + "\n\n";

							for(int i=1; i < quesAnsArr.length; i=i+2)
							{
								content += quesAnsArr[i] + " = " + quesAnsArr[i+1].trim() + "\n\n";
							}

							content += "\n\n\n\n" + "* Mail Source " + WEB_NAME;

							MailPool mp = new MailPool();
							mailResult = mp.simpleMailSend(to, from, "", "", subject, content, "", trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());

							if(mailResult.equalsIgnoreCase("true"))
							{
								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4085");
								trhDataObj.setReason("Sorry Feedback Not Delivered");
								trhDataObj.setStatus("F");
							}

							ArrayList feedback = new ArrayList();

							feedback.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());//0
							feedback.add(trhDataObj.getFirstName());//1
							feedback.add(trhDataObj.getCountry());//2
							feedback.add(trhDataObj.getLoginId());//3
							feedback.add(mobileNo);//4
							feedback.add(trhDataObj.getPersonalMessage());//5
							feedback.add(trhDataObj.getStatusDesc());//6
							feedback.add(trhDataObj.getIpAddress());//7

							int insResult = -1;

							try
							{
								insResult = rgUserCntrl.insertFeedback(feedback);//rgUserCntrl
							}
							catch(Throwable t)
							{
								Logger.log("4087 ERROR: insertFeedback()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
						}
						else if(trhDataObj.getRequestType().equals("GETRECVEDIT"))
						{
							ArrayList userData = new ArrayList();
							ArrayList receiverDtls = new ArrayList();

							userData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							userData.add(trhDataObj.getUserId());
							userData.add(trhDataObj.getLoginId());
							userData.add(trhDataObj.getRecvNickName());

							try
							{
								receiverDtls = recvCntrl.getReceiverDetails(userData);	// recvCntrl
							}
							catch(Throwable t)
							{
								Logger.log("4088 ERROR: getReceiverDetails()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if (receiverDtls != null && receiverDtls.size() > 0)
							{
								String[] modifyData = (String[]) receiverDtls.get(0);

								recvDataObj.setFirstName(modifyData[6] == null ? "" : modifyData[6]);
								recvDataObj.setLastName(modifyData[8] == null ? "" : modifyData[8]);
								recvDataObj.setNickName(modifyData[3] == null ? "" : modifyData[3]);
								recvDataObj.setAddress1(modifyData[11] == null ? "" : modifyData[11]);
								recvDataObj.setCity(modifyData[14] == null ? "" : modifyData[14]);
								recvDataObj.setState(modifyData[13] == null ? "" : modifyData[13]);
								recvDataObj.setPincode(modifyData[15] == null ? "" : modifyData[15]);
								recvDataObj.setEmailId(modifyData[16] == null ? "" : modifyData[16]);
								recvDataObj.setResPhone(modifyData[17] == null ? "" : modifyData[17]);
								recvDataObj.setMobile(modifyData[19] == null ? "" : modifyData[19]);
								recvDataObj.setReceiveModeCode(modifyData[21] == null ? "" : modifyData[21]);
								recvDataObj.setAccNumber(modifyData[23] == null ? "" : modifyData[23]);
								recvDataObj.setBankName(modifyData[26] == null ? "" : modifyData[26]);
								recvDataObj.setAccType(modifyData[24] == null ? "" : modifyData[24]);
								recvDataObj.setBankBranch(modifyData[27] == null ? "" : modifyData[27]);
								recvDataObj.setMicr(modifyData[25] == null ? "" : modifyData[25]);
								recvDataObj.setBankCity(modifyData[28] == null ? "" : modifyData[28]);
								recvDataObj.setBankState(modifyData[29] == null ? "" : modifyData[29]);
								recvDataObj.setNearestLogisticCity(modifyData[31] == null ? "" : modifyData[31]);

								trhDataObj.setRecvDataObj(recvDataObj);

								trhDataObj.setStatus("S");
							}
							else
							{
								trhDataObj.setReasonCode("4089");
								trhDataObj.setReason("Error Getting Receiver Details");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("TXNREVIEW"))
						{
							/** Get Exchange Rate Details Start **/

							String fxConvStr = "";

							ArrayList fxConvData = new ArrayList();

							fxConvData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							fxConvData.add(trhDataObj.getSendMode());
							fxConvData.add(trhDataObj.getReceiver());
							fxConvData.add(trhDataObj.getAmount());
							fxConvData.add(trhDataObj.getRecvMode());
							fxConvData.add(trhDataObj.getSendCountry());
							fxConvData.add(trhDataObj.getRecvCountry());
							fxConvData.add(trhDataObj.getLoginId());
							fxConvData.add(trhDataObj.getUserId());
							fxConvData.add(trhDataObj.getDestAmount());

							try
							{
								TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
								fxConvStr = txnQuriesCntrl.getFXConversion(fxConvData);
							}
							catch(Throwable t)
							{
								Logger.log("4090 ERROR: getFXConversion()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(!fxConvStr.equals("") && fxConvStr.indexOf("|") > -1)
							{
								trhDataObj.setDestAmount(fxConvStr.split("\\|")[0]);
								trhDataObj.setCurrencyRate(fxConvStr.split("\\|")[1]);
								trhDataObj.setFee(fxConvStr.split("\\|")[2]);
								trhDataObj.setAmount(fxConvStr.split("\\|")[3]);
								trhDataObj.setSendAmtMsg(fxConvStr.split("\\|")[4]);
								trhDataObj.setRiskLimitCompatible(Boolean.valueOf(fxConvStr.split("\\|")[5]));
								trhDataObj.setCurrencyCode(fxConvStr.split("\\|")[6]);
								trhDataObj.setSendAmtErrCode(fxConvStr.split("\\|")[7]);

								trhDataObj.setStatus("S");

								/** Get Receiver Details Start **/

								ArrayList userData = new ArrayList();
								ArrayList receiverDtls = new ArrayList();

								userData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
								userData.add(trhDataObj.getUserId());
								userData.add(trhDataObj.getLoginId());
								userData.add(trhDataObj.getReceiver().split("~")[3]);

								try
								{
									receiverDtls = recvCntrl.getReceiverDetails(userData);	// recvCntrl
								}
								catch(Throwable t)
								{
									Logger.log("4092 ERROR: getReceiverDetails()", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}

								if(receiverDtls != null && receiverDtls.size() > 0)
								{
									String[] modifyData = (String[]) receiverDtls.get(0);

									recvDataObj.setFirstName(modifyData[6] == null ? "" : modifyData[6]);
									recvDataObj.setLastName(modifyData[8] == null ? "" : modifyData[8]);
									recvDataObj.setNickName(modifyData[3] == null ? "" : modifyData[3]);
									recvDataObj.setAddress1(modifyData[11] == null ? "" : modifyData[11]);
									recvDataObj.setCity(modifyData[14] == null ? "" : modifyData[14]);
									recvDataObj.setState(modifyData[13] == null ? "" : modifyData[13]);
									recvDataObj.setPincode(modifyData[15] == null ? "" : modifyData[15]);
									recvDataObj.setEmailId(modifyData[16] == null ? "" : modifyData[16]);
									recvDataObj.setResPhone(modifyData[17] == null ? "" : modifyData[17]);
									recvDataObj.setMobile(modifyData[19] == null ? "" : modifyData[19]);
									recvDataObj.setReceiveModeCode(modifyData[21] == null ? "" : modifyData[21]);
									recvDataObj.setAccNumber(modifyData[23] == null ? "" : modifyData[23]);
									recvDataObj.setBankName(modifyData[26] == null ? "" : modifyData[26]);
									recvDataObj.setAccType(modifyData[24] == null ? "" : modifyData[24]);
									recvDataObj.setBankBranch(modifyData[27] == null ? "" : modifyData[27]);
									recvDataObj.setMicr(modifyData[25] == null ? "" : modifyData[25]);
									recvDataObj.setBankCity(modifyData[28] == null ? "" : modifyData[28]);
									recvDataObj.setBankState(modifyData[29] == null ? "" : modifyData[29]);
									recvDataObj.setNearestLogisticCity(modifyData[31] == null ? "" : modifyData[31]);

									trhDataObj.setRecvDataObj(recvDataObj);

									trhDataObj.setStatus("S");
								}
								else
								{
									trhDataObj.setReasonCode("4093");
									trhDataObj.setReason("Error Getting Receiver Details");
									trhDataObj.setStatus("F");
								}

								/** Get Receiver Details End **/
								
								/** Get ACH Account Details Start **/

								if(txnCntrlAch.txnDataObj.getAchAccId() != null && !txnCntrlAch.txnDataObj.getAchAccId().equals(""))
								{
									ArrayList achAccResult = new ArrayList();
									
									try
									{
										achAccResult = accCntrl.getACHAccontDtl(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId(), txnCntrlAch.txnDataObj.getAchAccId(), trhDataObj.getSendCountry().split("-")[0], trhDataObj.getSendCountry().split("-")[1]);	// accCntrl
									}
									catch(Throwable t)
									{
										Logger.log("Error in getACHAccontDtl TXNREVIEW", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
									}
									
									if(achAccResult != null && achAccResult.size() > 0)
									{
										String[] accTemp = (String [])achAccResult.get(0);
										
										txnCntrlAch.txnDataObj.setRoutingNo(accTemp[9]);
										txnCntrlAch.txnDataObj.setAchAccountNo(accTemp[10]);
										txnCntrlAch.txnDataObj.setAchAccountType(accTemp[11]);
										txnCntrlAch.txnDataObj.setAchBankName(accTemp[8]);
										txnCntrlAch.txnDataObj.setAchAccountHolder(accTemp[7]);
										txnCntrlAch.txnDataObj.setAchRecordStatus(accTemp[17]);
										txnCntrlAch.txnDataObj.setIsAccountVerified(accTemp[17].equals("R") ? "Y" : "N");

										trhDataObj.setTxnDataObj(txnCntrlAch.txnDataObj);

										trhDataObj.setStatus("S");
									}
									else
									{
										trhDataObj.setReasonCode("4095");
										trhDataObj.setReason("Error Getting ACH Account");
										trhDataObj.setStatus("F");
									}
								}

								/** Get ACH Account Details End **/
							}
							else
							{
								trhDataObj.setReasonCode("4091");
								trhDataObj.setReason("Error Getting FX Conversion");
								trhDataObj.setStatus("F");
							}

							/** Get Exchange Rate Details End **/
						}
						else if(trhDataObj.getRequestType().equals("REFERFRIENDLIST"))
						{
							ArrayList stmtListData = new ArrayList();
							ArrayList refListData = new ArrayList();
							String referralDtls = "";

							try
							{
								ReferralController refCntrl = new ReferralController();
								stmtListData = refCntrl.getReferralPassbook(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId()); //refCntrl
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getReferralPassbook", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);	
							}
							
							//Code For Pagenation
							int vRecSize = 0;
							int startIndex = 0;
							int recPos = 0;
							int limit = 0;
							String sIndex = trhDataObj.getStartIndex() == null ? "0" : trhDataObj.getStartIndex(); 
							
							if(!sIndex.equals("-1"))
							{
								if(sIndex == null){
									startIndex = 0;
								}
								else{
									startIndex = Integer.parseInt(sIndex);
								}
								if(stmtListData != null){
									vRecSize = stmtListData.size();
								}
								limit = startIndex + recPerPg;

								if ((startIndex + recPerPg) >= vRecSize){
									limit = vRecSize;
									trhDataObj.setHasNext("0");
								}
								else
									trhDataObj.setHasNext(""+vRecSize);
							}
							else
							{
								startIndex = 0 ;
								limit = stmtListData.size();
								trhDataObj.setHasNext("0");
							}
							//Code End For Pagenation

							if(startIndex < limit)
							{
								if(stmtListData != null && stmtListData.size() > 0)
								{
									for(int x = startIndex; x < limit; x++)
									{
										String [] temp = (String []) stmtListData.get(x);
	
										//Format : rgtn ~ refEmail ~ refName ~ refDate ~ refStatus ~ txnPoints
										referralDtls = temp[0] + "~" + temp[1] + "~" + (temp[2] + " " + temp[3]) + "~" + temp[4] + "~" + temp[5] + "~" + (Double.parseDouble(temp[7]) + Double.parseDouble(temp[6]));
	
										refListData.add(referralDtls);									
									}
	
									trhDataObj.setRgtnList(refListData);
									trhDataObj.setStatus("S");
								}
								else
								{
									trhDataObj.setReasonCode("4096");
									trhDataObj.setReason("No Referral List Found");
									trhDataObj.setStatus("F");
								}
							}
							else
							{
								trhDataObj.setReasonCode("4041");
								trhDataObj.setReason("No Referral List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("SCHEDULEREMINDERLIST"))
						{
							ArrayList schRemList = new ArrayList();
							ArrayList schRemData = new ArrayList();
							String schRemDtls = "";
							
							try
							{
								RecurringPaymentsController recPayCntrl = new RecurringPaymentsController();
								schRemList  = recPayCntrl.getScheduleTxnReminderDetail(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getUserId(), trhDataObj.getLoginId(), trhDataObj.getRoleId()); 
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: getScheduleTxnReminderDetail for groupId : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + " login id : " + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							//Code For Pagenation
							int vRecSize = 0;
							int startIndex = 0;
							int recPos = 0;
							int limit = 0;
							String sIndex = trhDataObj.getStartIndex() == null ? "0" : trhDataObj.getStartIndex(); 
							
							if(!sIndex.equals("-1"))
							{
								if(sIndex == null){
									startIndex = 0;
								}
								else{
									startIndex = Integer.parseInt(sIndex);
								}
								if(schRemList != null){
									vRecSize = schRemList.size();
								}
								limit = startIndex + recPerPg;

								if ((startIndex + recPerPg) >= vRecSize){
									limit = vRecSize;
									trhDataObj.setHasNext("0");
								}
								else
									trhDataObj.setHasNext(""+vRecSize);
							}
							else
							{
								startIndex = 0 ;
								limit = schRemList.size();
								trhDataObj.setHasNext("0");
							}
							//Code End For Pagenation
							
							if(startIndex < limit)
							{
								if(schRemList != null && schRemList.size() > 0)
								{
									for(int x = startIndex; x < limit; x++)
									{
										String [] temp = (String []) schRemList.get(x);
										
										String status = "", frequency = "";
	
										if(temp[7].equals("A"))
											status = "Active";
										else if(temp[7].equals("I"))
											status = "Inactive";
										else if(temp[7].equals("C"))
											status = "Completed";
										
										if(temp[6].equals("30"))
											frequency = "Monthly";
										else if(temp[6].equals("90"))
											frequency = "Quaterly";
										else if(temp[6].equals("180"))
											frequency = "Half Yearly";
										else if(temp[6].equals("365"))
											frequency = "Yearly";
										else
											frequency = "NA";
	
										//Format : recvNickName ~ sendCurr amount ~ startDate ~ nextDate ~ status ~ frequency
										schRemDtls = temp[1] + "~" + (temp[9] + " " + temp[2]) + "~" + temp[5] + "~" + temp[4] + "~" + status + "~" + frequency;
	
										schRemData.add(schRemDtls);									
									}
	
									trhDataObj.setRgtnList(schRemData);
									trhDataObj.setStatus("S");
								}
								else
								{
									trhDataObj.setReasonCode("4098");
									trhDataObj.setReason("No Schedule Reminder List Found");
									trhDataObj.setStatus("F");
								}
							}
							else
							{
								trhDataObj.setReasonCode("4041");
								trhDataObj.setReason("No Schedule Reminder List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("SCHEDULEREMITTANCELIST"))
						{
							ArrayList schRemitList = new ArrayList();
							ArrayList schRemitData = new ArrayList();
							String schRemitDtls = "";
							
							ArrayList recData = new ArrayList();
							
							recData.add(trhDataObj.getGroupId());
							recData.add(trhDataObj.getUserId());
							recData.add(trhDataObj.getRoleId());
							recData.add("");//getBookingDateFrom()
							recData.add("");//getBookingDateTo()
							recData.add("");//rpId
							recData.add("");//getFavouriteFlag()
							
							try
							{
								RecurringPaymentsController recPayCntrl = new RecurringPaymentsController();
								schRemitList  = recPayCntrl.getRecurringPaymentsList(recData); 
							}
							catch(Throwable t)
							{	
								Logger.log("Error: getRecurringPaymentsList() for groupId : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId() + " login id : " + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							//Code For Pagenation
							int vRecSize = 0;
							int startIndex = 0;
							int recPos = 0;
							int limit = 0;
							String sIndex = trhDataObj.getStartIndex() == null ? "0" : trhDataObj.getStartIndex(); 
							
							if(!sIndex.equals("-1"))
							{
								if(sIndex == null){
									startIndex = 0;
								}
								else{
									startIndex = Integer.parseInt(sIndex);
								}
								if(schRemitList != null){
									vRecSize = schRemitList.size();
								}
								limit = startIndex + recPerPg;

								if ((startIndex + recPerPg) >= vRecSize){
									limit = vRecSize;
									trhDataObj.setHasNext("0");
								}
								else
									trhDataObj.setHasNext(""+vRecSize);
							}
							else
							{
								startIndex = 0 ;
								limit = schRemitList.size();
								trhDataObj.setHasNext("0");
							}
							//Code End For Pagenation
							
							if(startIndex < limit)
							{
								if(schRemitList != null && schRemitList.size() > 0)
								{
									for(int x = startIndex; x < limit; x++)
									{
										String [] temp = (String []) schRemitList.get(x);
										
										String status = "", frequency = "";
	
										if(temp[7].equals("A"))
											status = "Active";
										else if(temp[7].equals("I"))
											status = "Inactive";
										else if(temp[7].equals("C"))
											status = "Completed";
										
										if(temp[6].equals("30"))
											frequency = "Monthly";
										else if(temp[6].equals("90"))
											frequency = "Quaterly";
										else if(temp[6].equals("180"))
											frequency = "Half Yearly";
										else if(temp[6].equals("365"))
											frequency = "Yearly";
										else
											frequency = "NA";
	
										//Format : recvNickName ~ sendCurr amount ~ noOfTransactions ~ frequency ~ startDate ~ nextDate ~ status
										schRemitDtls = temp[1] + "~" + (temp[9] + " " + temp[2]) + "~" + temp[3] + "~" + frequency + "~" + temp[5] + "~" + temp[4] + "~" + status;
	
										schRemitData.add(schRemitDtls);									
									}
	
									trhDataObj.setRgtnList(schRemitData);
									trhDataObj.setStatus("S");
								}
								else
								{
									trhDataObj.setReasonCode("4099");
									trhDataObj.setReason("No Schedule Remittance List Found");
									trhDataObj.setStatus("F");
								}
							}
							else
							{
								trhDataObj.setReasonCode("4041");
								trhDataObj.setReason("No Schedule Reminder List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("NOTIFICATIONS"))
						{
							ArrayList notfList = new ArrayList();
							ArrayList notfData = new ArrayList();
							ArrayList alertData = new ArrayList();
							
							String notfDtls = "";
							
							try
							{
								notfList.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
								notfList.add(trhDataObj.getNotificationType());
								notfList.add(trhDataObj.getSubNotification() == null ? "" : trhDataObj.getSubNotification());
								notfList.add("Y");
			
								notfList  = trp.getNotifications(notfList); 
							}
							catch(Throwable t)
							{	
								Logger.log("Error: Notifications() for groupId : " + trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(trhDataObj.getNotificationType().equals("N") && !trhDataObj.getLoginId().equals("DUMMYLOGINID") && !trhDataObj.getLoginId().equals(""))
							{
								
								GroupCustomerRiskLimitController groupcustCntrl = new GroupCustomerRiskLimitController();
								
								try
								{
									userId = rgUserCntrl.getUserId(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId());
									trhDataObj.setUserId(userId);
								}
								catch(Throwable t)
								{
									Logger.log("4031 ERROR: getUserId() Get Receiver List ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
								
								try
								{			
									alertData  = groupcustCntrl.alertLinkData(trhDataObj.getUserId(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
								}
								catch(Throwable t)
								{
									Logger.log("Error in alertLinkData()  ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
							}
							
							if((notfList != null && notfList.size() > 0) || (alertData != null && alertData.size() > 0))
							{
								if(notfList != null && notfList.size() > 0)
								{
									for(int x = 0; x < notfList.size() && x < 100; x++)
									{
										String [] temp = (String []) notfList.get(x);
										
										//Format : shortMessage ~ message ~ subNotification ~ updatedDate ~ notfId
										notfDtls = temp[2] + "~" + temp[3] + "~" + temp[5] + "~" + temp[10] + "~" + temp[0];

										notfData.add(notfDtls);									
									}

									trhDataObj.setRgtnList(notfData);
									trhDataObj.setStatus("S");
								}
								
								if(alertData != null && alertData.size() > 0)
								{
									notfDtls = "Upload your document for KYC" + "~" + "Upload your document for KYC" + "~" + "-" + "~" + new Date() + "~" + "-999";

									notfData.add(notfDtls);	
									trhDataObj.setRgtnList(notfData);
									trhDataObj.setStatus("S");
								}
							}
							else
							{
								trhDataObj.setReasonCode("4100");
								trhDataObj.setReason("No Notification List Found");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("LOGOUT"))
						{
							int logoutResult = -1;
							int logoutResult2 = -1;

							try
							{
								logoutResult = trp.logoutUser(trhDataObj.getSessionId(), trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId());
								
								if(logoutResult != -1)
									logoutResult2 = userInfo.logoutUser(trp.getLoginulId(trhDataObj.getSessionId(), trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId()), trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()); //trhDataObj.getuiId());
							}
							catch(Throwable t)
							{
								Logger.log("4008 ERROR: logoutUser(): ", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(logoutResult == -1)
							{
								trhDataObj.setReasonCode("4018");
								trhDataObj.setReason("Logout Error");
								trhDataObj.setStatus("F");
							}
							else if(logoutResult2 == -1)
							{
								trhDataObj.setReasonCode("4008");
								trhDataObj.setReason("Logout Error");
								trhDataObj.setStatus("F");
							}
							else
							{
								trhDataObj.setStatus("S");
							}
						}	
						else if(trhDataObj.getRequestType().equals("SMSTRANSFER"))
						{							
							String[] messageArr = trhDataObj.getSmsMessage().split(" ");					
							
							ArrayList transferReqDtls = new ArrayList();
							int updateRes = -1;									
							try
							{
								//If any pending request, update all to Expired and then create new request
															
								ArrayList reqDtls = new ArrayList();
								reqDtls.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());//groupId
								reqDtls.add(trhDataObj.getLoginId());//loginId
								reqDtls.add(trhDataObj.getSmsMobile());//mobile
								reqDtls.add("P");//fromStatus
								reqDtls.add("E");//toStatus
								reqDtls.add(trhDataObj.getChannelId());//channelId

								try
								{
									updateRes = trp.updateSMSTransferRequestDtlsStatus(reqDtls);
								}
								catch(Throwable t)
								{
									Logger.log("Error in updateSMSTransferRequestDtlsStatus", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
									trhDataObj.setReasonCode("9006");
									trhDataObj.setReason("Error in updateSMSTransferRequestDtlsStatus");
									trhDataObj.setStatus("F");
								}
								finally
								{
									reqDtls = null;
								}
								
							}
							catch(Throwable t)
							{
								Logger.log("Error in isSMSTransferReqPending", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								trhDataObj.setReasonCode("9007");
								trhDataObj.setReason("Error in isSMSTransferReqPending");
								trhDataObj.setStatus("F");
							}
							
							transferReqDtls.add(trhDataObj.getSmsRemitUsrId());//smsRemitUsrId
							transferReqDtls.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());//groupId
							transferReqDtls.add(trhDataObj.getUserId());//userId
							transferReqDtls.add(trhDataObj.getLoginId());//loginId
							transferReqDtls.add(trhDataObj.getSmsMobile());//mobile
							transferReqDtls.add(txnCntrlAch.txnDataObj.getAchAccId());//achAccId
							transferReqDtls.add(messageArr[1]);//currencyCode
							transferReqDtls.add(messageArr[2]);//sendAmount
							transferReqDtls.add(messageArr[3]);//recvNickName
							transferReqDtls.add("P");//status
							transferReqDtls.add(null);//rgtn
							transferReqDtls.add("");//errorCode
							transferReqDtls.add("");//errorMsg
							transferReqDtls.add("");//errorDesc			
							transferReqDtls.add(trhDataObj.getChannelId());//channelId
	
							//Insert in SMSTransferRequestDtls
							try
							{
								insertResult	=	trp.addSMSTransferRequestDtls(transferReqDtls);		
							}
							catch(Throwable t)
							{	
								Logger.log("Error in addSMSTransferRequestDtls", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								insertResult = -1;
								trhDataObj.setReasonCode("9008");
								trhDataObj.setReason("Error in addSMSTransferRequestDtls");
								trhDataObj.setStatus("F");
							}
							finally
							{
								transferReqDtls = null;
							}
							
							if(insertResult!= -1)
							{
								transferReqDtls = new ArrayList();
								int otpInsertResult = -1;		
								int sendResult = -1;								
	
								//Generate OTP and send confirmation msg
								java.security.SecureRandom r = new java.security.SecureRandom();

								int otp = 1000 + (int) (r.nextInt(9999));

								trhDataObj.setStatus("S");
								trhDataObj.setSmsMessage("To confirm the transaction '"+ (String)requestDataHm.get("smsMessage") + "' reply as YESGURU");										
								//insert in otp_pool with encryption 
							
								transferReqDtls.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());//groupId
								transferReqDtls.add(String.valueOf(insertResult));//refId
								transferReqDtls.add("SMSRemitTxn");//refModule
								transferReqDtls.add("S");//sendTypeFlag
								transferReqDtls.add(base64.encodeString(String.valueOf(otp)));//otp					
								transferReqDtls.add(EnvProperties.getValue("SMS_TRANSFER_REQUEST_OTP_VALIDITY_IN_MIN") == null ? 1 : Integer.parseInt(EnvProperties.getValue("SMS_TRANSFER_REQUEST_OTP_VALIDITY_IN_MIN")));//validUpto in minutes
								transferReqDtls.add(EnvProperties.getValue("SMS_TRANSFER_REQUEST_OTP_NO_OF_ATTEMPTS") == null ? 1 : Integer.parseInt(EnvProperties.getValue("SMS_TRANSFER_REQUEST_OTP_NO_OF_ATTEMPTS")));//noofattempt
								transferReqDtls.add("P");//status
								transferReqDtls.add(String.valueOf(sendResult));//smsMail_id
								transferReqDtls.add("N");//send_flag
								transferReqDtls.add(trhDataObj.getLoginId());//createdBy
								transferReqDtls.add(trhDataObj.getUserId() == null ? "" : trhDataObj.getUserId());//userId
								transferReqDtls.add(trhDataObj.getMobileNo() == null ? "" : trhDataObj.getMobileNo());
								transferReqDtls.add(trhDataObj.getEmail() == null ? "" : trhDataObj.getEmail());
								transferReqDtls.add("N");//resendFlag
								transferReqDtls.add("TX");
								//Insert in SMSTransferRequestDtls
								try
								{
									otpInsertResult	=	rgUserCntrl.addOTPPool(transferReqDtls);		
								}
								catch(Throwable t)
								{	
									Logger.log("Error in addOTPPool", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}											
							}								
						}
						else if(trhDataObj.getRequestType().equals("LASTTXN"))
						{
							ArrayList txnCorridorData	= new ArrayList();
							ArrayList resultLastTxn	= new ArrayList();
							TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();

							txnCorridorData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							txnCorridorData.add(trhDataObj.getLoginId());
							txnCorridorData.add("");
							txnCorridorData.add("");
							txnCorridorData.add("");
							txnCorridorData.add("");

							try
							{
								
								resultLastTxn = txnQueryCntrl.getSenderLastTxnStatus(txnCorridorData); // txnQueryCntrl
								
								if(resultLastTxn == null || resultLastTxn.size() <= 0)
								{
									trhDataObj.setSmsMessage("You have not booked any transaction with us.");
								}
								else
								{
									String temp[] = (String[])resultLastTxn.get(0);
									trhDataObj.setSmsMessage("Your last transaction status for RGTN + " + temp[18] + " is : "+ temp[23] + (temp[25]!=null ? temp[25]:""));
								}
							}
							catch(Throwable t)
							{	
								Logger.log("getSenderLastTxnStatus last txn of any corridor ", "transactionReview.jsp", "transactionReview", t, Logger.CRITICAL, requestedGroupId);
								trhDataObj.setReasonCode("9011");
								trhDataObj.setReason("Error in getSenderLastTxnStatus");
								trhDataObj.setStatus("F");
							}
							finally
							{
								resultLastTxn = null;
								txnCorridorData = null;
							}
						}
						else if(trhDataObj.getRequestType().equals("LOGINCHECK"))
						{
							com.api.remitGuru.component.util.RGUtil rgUtil = new com.api.remitGuru.component.util.RGUtil();
							
							int res = rgUtil.checkValidDomain(trhDataObj.getLoginId(),trhDataObj.getGroupId());

							ArrayList loginDt = new ArrayList();

							if(res == -1)
							{
								loginDt.add("Your Email Id and Domain is not Valid");
								trhDataObj.setReasonCode("9013");
								trhDataObj.setReason("Your Email Id and Domain is not Valid");
								trhDataObj.setStatus("F");
							}
							else
							{
								ArrayList loginDetails = new ArrayList();
								String msg = "";
								boolean isUserExists = false;

								try
								{
									loginDetails	= rgUserCntrl.getLoginDetails(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getLoginId());//rgUserCntrl
								}
								catch(Throwable t)
								{
									Logger.log("checkLoginId:"+ t, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.WARNING, requestedGroupId);

									trhDataObj.setReasonCode("9012");
									trhDataObj.setReason("Error in checkLoginId");
									trhDataObj.setStatus("F");
								}
								
								if (loginDetails != null && loginDetails.size() > 0)
								{
									loginDt.add("Chosen Login Id is already in use");
								}
								else
								{
									loginDt.add("Chosen Login Id is available");
								}

								trhDataObj.setRgtnList(loginDt);
								trhDataObj.setStatus("S");
							}
						}
						else if(trhDataObj.getRequestType().equals("FILEUPLOAD"))
						{
							String docData = "" ;
							
							ArrayList docDataList = new ArrayList();

							//docData = trhDataObj.getLoginId() + "~" + trhDataObj.getDocType() + "~" + trhDataObj.getDocExtn() + "~" + trhDataObj.getDocFileName() + "~" + trhDataObj.getDocFileSize() + "~" + trhDataObj.getDocFile() ;

							docData = trhDataObj.getLoginId() + "~" + trhDataObj.getDocType() + "~" + trhDataObj.getDocExtn() + "~" + trhDataObj.getDocFileName() + "~" + trhDataObj.getDocFileSize() + "~" + trhDataObj.getDocFile() ;

							docDataList.add(docData);

							Logger.log("docData:" + docData, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
							
							String decodedData = "" , docType = "" , content = "" , fileExt = "" , fileDt = "" , fileName = "" , fileSize  = "";

							long maxFileSizeLong = 3 * 1048576;

							int insResult = -1  ; 

							long fileSizeLong = 0 ; 

							/*docType = trhDataObj.getDocType() == null ? "" : trhDataObj.getDocType();
							fileExt = trhDataObj.getDocExtn() == null ? "" : trhDataObj.getDocExtn();
							fileDt = trhDataObj.getDocFile();
							fileDt = (fileDt == null ? "" : fileDt);
							fileName = trhDataObj.getDocFileName() == null ? "" : trhDataObj.getDocFileName();
							fileSize = trhDataObj.getDocFileSize() == null ? "" : trhDataObj.getDocFileSize();*/

							docType = trhDataObj.getDocType();
							fileExt = trhDataObj.getDocExtn();
							fileDt = trhDataObj.getDocFile();
							fileName = trhDataObj.getDocFileName();
							fileSize = trhDataObj.getDocFileSize();
							
							byte[] message = fileDt.getBytes();

							try
							{
								fileSizeLong = Long.parseLong(fileSize);
							}
							catch(Throwable t)
							{
								fileSizeLong = -1;
								Logger.log("Error parsing fileSize loginId : " + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}
							
							if(fileSizeLong <= maxFileSizeLong && fileSizeLong != -1)
							{
								try
								{

									ArrayList addData = new ArrayList();

									addData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());	//0
									addData.add(trhDataObj.getUserId());		//1
									addData.add(trhDataObj.getLoginId());	//2
									addData.add(docType.trim());			//3
									addData.add("U");						//4
									addData.add("Y");						//5	- Mail to Sender
									addData.add("Y");						//6	- Mail to CS

									if(docType.equals("PP"))
										content = "Passport";
									else if(docType.equals("DL"))
										content = "Driving License";
									else if(docType.equals("NIN"))
										content = "National Insurance Number";
									else if(docType.equals("SIN"))
										content = "Social Insurance Number";
									else if(docType.equals("BS"))
										content = "Bank Statement";
									else if(docType.equals("BST"))
										content = "Bank Statement for Trace";
									else if(docType.equals("AP"))
										content = "Address Proof";
									else if(docType.equals("NRIC"))
										content = "National Registration Identity Card";
									else if(docType.equals("OT"))
										content = "Other";

									addData.add(content);					//7
									addData.add(trhDataObj.getLoginId());	//8 - Added for same uploadBy
									
									if(fileName.toLowerCase().contains(".jpg") || fileName.toLowerCase().contains(".jpeg") || fileName.toLowerCase().contains(".png") || fileName.toLowerCase().contains(".gif") || fileName.toLowerCase().contains(".bmp"))
									{
										DateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmssS");
										String strFileName = df.format(new java.util.Date());
										strFileName  = strFileName + "_" + trhDataObj.getUserId() + "_" + docType + fileName.substring(fileName.lastIndexOf("."));

										addData.add(strFileName.trim());	//9 onwards

										/* inserting record starts here */

										com.api.remitGuru.web.controller.GroupCustomerRiskLimitController groupCustCntrl = new com.api.remitGuru.web.controller.GroupCustomerRiskLimitController();

										try
										{
											insResult = groupCustCntrl.insertUploadDocumentData(addData);	// groupCustCntrl
										}
										catch(Throwable t)
										{
											Logger.log("Error in insertUploadDocumentData loginId : " + trhDataObj.getLoginId(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
										}
										/* inserting record ends here */

										if(insResult == 1)
										{
												byte[] imageByteArray = org.apache.commons.codec.binary.Base64.decodeBase64(message);

												FileOutputStream imageOutFile = new FileOutputStream(com.api.remitGuru.component.environment.Constants.configFilePath + "upload/riskDocUpload/" + strFileName);
												imageOutFile.write(imageByteArray);
												imageOutFile.close();

												trhDataObj.setRgtnList(docDataList);
												trhDataObj.setStatus("S");
										}
										else
										{
											trhDataObj.setReasonCode("9014");
											trhDataObj.setReason("File Upload Fail");
											trhDataObj.setStatus("F");
										}
									}
									else
									{
										trhDataObj.setReasonCode("9015");
										trhDataObj.setReason("File Extension other than jpg , jpeg , png , gif , bmp");
										trhDataObj.setStatus("F");
									}
								}
								catch(Throwable t)
								{
									Logger.log("Error parsing " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
								}
							}
							else
							{
								trhDataObj.setReasonCode("9016");
								trhDataObj.setReason("File size greate than 3 MB ");
								trhDataObj.setStatus("F");
							}
						}
						else if(trhDataObj.getRequestType().equals("DOCUPLOADLIST"))
						{
							ArrayList alertData = new ArrayList();
							ArrayList docList = new ArrayList();

							GroupCustomerRiskLimitController groupCustCntrl = new GroupCustomerRiskLimitController();

							try
							{			
								alertData  = groupCustCntrl.alertLinkData(trhDataObj.getUserId(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							}
							catch(Throwable t)
							{
								Logger.log("Error in alertLinkData", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(alertData != null && alertData.size() > 0)
							{
								for(int i=0; i< alertData.size(); i++)
								{
									String [] temp	= (String [])alertData.get(i);

									String displayDocType = "" ;
		
									if(temp[0].equals("PP"))
										displayDocType="Passport";
									else if(temp[0].equals("DL"))
										displayDocType="Driving License";
									else if(temp[0].equals("NIN"))
										displayDocType="National Insurance Number";
									else if(temp[0].equals("SIN"))
										displayDocType="Social Insurance Number";
									else if(temp[0].equals("BS"))
										displayDocType="Bank Statement";
									else if(temp[0].equals("BST"))
										displayDocType="Bank Statement for Trace";
									else if(temp[0].equals("AP"))
										displayDocType="Address Proof";
									else if(temp[0].equals("NRIC"))
										displayDocType="National Registration Identity Card";
									else if(temp[0].equals("OT"))
										displayDocType="KYC Document";
									else
										displayDocType="KYC Document";

									docList.add(temp[0] + "~" + displayDocType );
								}
							}
							else
							{
								final String docArr [] = {"PP~Passport" , "DL~Driving License" , "SIN~Social Insurance Number" , "NRIC~National Registration Identity Card" , "BS~Bank Statement" , "BST~Bank Statement for Trace" , "AP~Address Proof" , "OT~Other"} ;

								for(String doc : docArr)
								{
									docList.add(doc);
								}

							}
							
							trhDataObj.setRgtnList(docList);
							trhDataObj.setStatus("S");

						}
						else if(trhDataObj.getRequestType().equals("ONECARDTXN"))
						{
							ArrayList oneCardTxnList = new ArrayList();

							String oneCardTxnDt = "" ;

							oneCardTxnDt =	"transferDate=" + trhDataObj.getBookingDate()
											+ "\ntrackingNumber=" + trhDataObj.getTrackingNumber()
											+ "\nsendEmailId=" + trhDataObj.getLoginId()
											+ "\nsendName=" + (trhDataObj.getFirstName() + " " + trhDataObj.getMiddleName() + " " + trhDataObj.getLastName()) 
											+ "\nsendMobile=" + trhDataObj.getMobileNo() 
											+ "\nsendGender=" + trhDataObj.getGender() 
											+ "\nsendDob=" + trhDataObj.getDob() 
											+ "\nsendAddress1=" + trhDataObj.getAddress1()
											+ "\nsendAddress2=" + trhDataObj.getAddress2()
											+ "\nsendCity=" + trhDataObj.getSendCity()
											+ "\nsendState=" + trhDataObj.getSendState()
											+ "\nsendZipCode=" + trhDataObj.getSendZipCode()
											+ "\nsendSSN=" + trhDataObj.getSendSSN()
											+ "\nsendCountry=" + trhDataObj.getSendCountry()
											+ "\nsendCurrency=" + trhDataObj.getSendCurrency()
											+ "\ntransferMethod=" + trhDataObj.getSendMode()
											+ "\ntransferAmount=" + trhDataObj.getAmount()
											+ "\ntransferFees=" + trhDataObj.getFee()
											+ "\ntransferExRate=" + trhDataObj.getCurrencyRate()
											+ "\npurpose=" + trhDataObj.getPurpose()
											+ "\noneCardId=" + trhDataObj.getOneCardId()
											+ "\nrecvNickName=" + trhDataObj.getRecvDataObj().getNickName()
											+ "\nrecvName=" + (trhDataObj.getRecvDataObj().getFirstName() +  trhDataObj.getRecvDataObj().getLastName())
											+ "\nrecvAddress=" + trhDataObj.getRecvDataObj().getAddress1()
											+ "\nrecvCity=" + trhDataObj.getRecvDataObj().getCity()
											+ "\nrecvState=" + trhDataObj.getRecvDataObj().getState()
											+ "\nrecvPinCode=" + trhDataObj.getRecvDataObj().getPincode()
											+ "\nrecvCountry=" + trhDataObj.getRecvCountry()
											+ "\nrecvCurrency=" + trhDataObj.getCurrencyCode()
											+ "\nrecvMobile=" + trhDataObj.getRecvDataObj().getMobile()
											+ "\nrecvEmailId=" + trhDataObj.getRecvDataObj().getEmailId()
											+ "\nrecvAccNo=" + trhDataObj.getRecvDataObj().getAccNumber()
											+ "\nrecvAccType=" + trhDataObj.getRecvDataObj().getAccType()
											+ "\nrecvIFSCCode=" + trhDataObj.getRecvDataObj().getMicr()
											+ "\nrecvBankName=" + trhDataObj.getRecvDataObj().getBankName()
											+ "\nrecvBankBranch=" + trhDataObj.getRecvDataObj().getBankBranch()
											+ "\nrecvBankBranchState=" + trhDataObj.getRecvDataObj().getBankState()
											+ "\nrecvBankBranchCity=" + trhDataObj.getRecvDataObj().getBankCity()
											+ "\nfield1=" + trhDataObj.getField1()
											+ "\nfield2=" + trhDataObj.getField2()
											+ "\nfield3=" + trhDataObj.getField3()
											+ "\nfield4=" + trhDataObj.getField4()
											+ "\nfield5=" + trhDataObj.getField5();

							Logger.log("oneCardTxnDt:\n" + oneCardTxnDt, "getTxnRequestHandler.jsp", "oneCardTxnDt", null, Logger.INFO, requestedGroupId);
							
							Logger.log("oneCardTxnDt:\n" + oneCardTxnDt, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);

							oneCardTxnDt = "" ;

							ArrayList oneCardTxnInfo = new ArrayList();
							
							oneCardTxnInfo.add(trhDataObj.getRequestId());
							oneCardTxnInfo.add(trhDataObj.getRequestType());
							oneCardTxnInfo.add(trhDataObj.getChannelId());
							oneCardTxnInfo.add(trhDataObj.getClientId());
							oneCardTxnInfo.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
							oneCardTxnInfo.add(trhDataObj.getIpAddress());
							oneCardTxnInfo.add(trhDataObj.getKey());
							//oneCardTxnInfo.add(trhDataObj.getBookingDate());
							oneCardTxnInfo.add(trhDataObj.getTrackingNumber());
							oneCardTxnInfo.add(trhDataObj.getLoginId());
							oneCardTxnInfo.add(trhDataObj.getFirstName() + " " + trhDataObj.getLastName());
							oneCardTxnInfo.add(trhDataObj.getMobileNo());
							oneCardTxnInfo.add(trhDataObj.getGender());
							oneCardTxnInfo.add(trhDataObj.getDob());
							oneCardTxnInfo.add(trhDataObj.getAddress1());
							oneCardTxnInfo.add(trhDataObj.getAddress2());
							oneCardTxnInfo.add(trhDataObj.getSendCity());
							oneCardTxnInfo.add(trhDataObj.getSendState());
							oneCardTxnInfo.add(trhDataObj.getSendZipCode());
							oneCardTxnInfo.add(trhDataObj.getSendSSN());
							oneCardTxnInfo.add(trhDataObj.getSendCountry());
							oneCardTxnInfo.add(trhDataObj.getSendCurrency());
							oneCardTxnInfo.add(trhDataObj.getSendMode());
							oneCardTxnInfo.add(trhDataObj.getAmount());
							oneCardTxnInfo.add(trhDataObj.getFee());
							oneCardTxnInfo.add(trhDataObj.getCurrencyRate());
							oneCardTxnInfo.add(trhDataObj.getPurpose());
							oneCardTxnInfo.add(trhDataObj.getOneCardId());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getNickName());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getFirstName() + " " + trhDataObj.getRecvDataObj().getLastName());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getAddress1());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getCity());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getState());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getPincode());
							oneCardTxnInfo.add(trhDataObj.getRecvCountry());
							oneCardTxnInfo.add(trhDataObj.getCurrencyCode());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getMobile());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getEmailId());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getAccNumber());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getAccType());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getMicr());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getBankName());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getBankBranch());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getBankState());
							oneCardTxnInfo.add(trhDataObj.getRecvDataObj().getBankCity());
							oneCardTxnInfo.add(trhDataObj.getField1());
							oneCardTxnInfo.add(trhDataObj.getField2());
							oneCardTxnInfo.add(trhDataObj.getField3());
							oneCardTxnInfo.add(trhDataObj.getField4());
							oneCardTxnInfo.add(trhDataObj.getField5());
							oneCardTxnInfo.add("");//status
							oneCardTxnInfo.add("");// updatedBy
							
							int oneCardRes = -1;

							try
							{
								oneCardRes = bookTransactionOneCard(oneCardTxnInfo);
							}
							catch(Throwable t)
							{
								Logger.log("Error in bookTransactionOneCard" , "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
							}

							if(oneCardRes == 1)
								trhDataObj.setStatus("S");
							else
							{
								trhDataObj.setReasonCode("9017");
								trhDataObj.setReason("Duplicate Request Id");
								trhDataObj.setStatus("F");
							}
						}
						else
						{
							trhDataObj.setReasonCode("9009");
							trhDataObj.setReason("Request Type Invalid");
							trhDataObj.setStatus("F");
						}
						
						Logger.log("loginId:" + trhDataObj.getLoginId() + " successFlag:"+trhDataObj.getStatus() + " requestType:" + trhDataObj.getRequestType() + " ip address:" + trhDataObj.getIpAddress(), "getTxnRequestHandler.jsp", "Mobile", null, Logger.INFO, requestedGroupId);
					}
					catch(Exception e)
					{
						trhDataObj.setReasonCode("9010");
						trhDataObj.setReason("Error in Processing Request");
						trhDataObj.setStatus("F");
						insertResult = -1;						
						errCode	= "9010";
						errMsg = "Error in Processing Request";	
						Logger.log("9010 Error in Processing tranferRequest : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);		
					}
				}
				//****************** Process Request ******************
			}
			else
			{
				responseData = "-1";
				errCode	= "1002";
				errMsg = "Invalid  Data Format";
				Logger.log("1002 Invalid  dataFormat : " + dataFormat, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
			}
		}
		else
		{
			responseData = "-1";
			errCode	= "1001";
			errMsg = "Empty Request";
			Logger.log("1001 Empty request requestData : " + requestData + " dataFormat : " + dataFormat, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
		}
		
		//****************** Generate Success / Fail Response ******************
		TransferRequestResponseGenerator trrg = new TransferRequestResponseGenerator();
		TransferRequestProcessorController trp = new TransferRequestProcessorController();
		
		Logger.log("Err Code: " + errCode, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.INFO, requestedGroupId);
		
		if(errCode.equals(""))
		{					
			try
			{			
				responseData = trrg.generateResponseData(trhDataObj,requestedGroupId);	
			}
			catch(Exception e)
			{
				errCode	= "8001";
				errMsg = "Error in Generating Response";
				Logger.log("TRHERR00014 Error in Generating request requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
			}

			if(responseData.equals("-1"))
			{
				errCode	= "8002";
				errMsg = "Response Generating Fail";
				Logger.log("8002 Error in Generating request requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestedGroupId);
			}
		}
		else
		{
			//Generate Fail Response
			Logger.log("Fail Error in Generating request requestDataHm : " + requestDataHm + " errCode : " + errCode, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestedGroupId);

			
			trhDataObj.setResponseType(trhDataObj.getRequestType());
			trhDataObj.setReasonCode(errCode);
			trhDataObj.setReason(errMsg);
			trhDataObj.setStatus("F");
			
			if(trhDataObj.getSmsRemitTxnId() != null)
			{
				try
				{
					int updateRes = trp.updateSMSTransferRequestDtlsErrCode(trhDataObj.getSmsRemitTxnId(),trhDataObj.getReasonCode() + "|" +trhDataObj.getReason(),trhDataObj.getLoginId(),trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("Error in updateSMSTransferRequestDtlsErrCode", "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
				}
			}
			
			try
			{				
				responseData = trrg.generateResponseData(trhDataObj,requestedGroupId);	
			}
			catch(Exception e)
			{
				errCode	= "8003";
				errMsg = "Error in Generating Fail Response";
				Logger.log("8003 Error in Generating request requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", e, Logger.CRITICAL, requestedGroupId);
			}

			if(responseData.equals("-1"))
			{
				errCode	= "8014";
				errMsg = "Response Generating Fail for Status F";
				Logger.log("8014 Error in Generating request requestDataHm : " + requestDataHm, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestedGroupId);
			}			
		}
		//****************** Generate Success / Fail Response ******************
		
		//****************** Update audit table with Success / Fail Response ******************

		ArrayList auditRequestResponseData = new ArrayList();
		auditRequestResponseData.add("" + auditRequestId);//auditRequestId
		auditRequestResponseData.add(errCode.equals("") ? "S" : "F");//status
		auditRequestResponseData.add(errCode);//errCode
		auditRequestResponseData.add(errMsg);//errMsg
		auditRequestResponseData.add(responseData);//responseData		
		auditRequestResponseData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());// getGroupId
	
		try
		{
			int updateRes = trp.updateTransferRequestAuditTrail(auditRequestResponseData);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransferRequestAuditTrail : for Data : " + auditRequestResponseData, "getTxnRequestHandler.jsp", "getTxnRequestHandler", t, Logger.CRITICAL, requestedGroupId);
		}
		finally
		{
			auditRequestResponseData = null;
			trp = null;
		}
		//****************** Update audit table with Success / Fail Response ******************

		//****************** Clear variables and Data Object ******************
		//trhDataObj.resetTransferRequestHandlerDataObj();
		trhDataObj = null;
		recvDataObj = null;
		requestData = null;
		dataFormat = null;
		webName	= null; 	
		ipAddress = null;
		errCode = null; 	
		errMsg = null;		
		requestDataHm = null;	
		validDataFormats = null;
		validRequestTypes = null;
		validChannelIds = null;
		validClientIds = null;
		reqData = null;
	
		//****************** Clear variables and Data Object ******************
		
		return responseData;
	}
	
	public ArrayList getMerchRequestData(ArrayList sendMerchData)
	{
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query		= new StringBuffer();
		ArrayList result		= new ArrayList();		

		query.append(" SELECT							 ");
		query.append("		a.merchantParamValue,		 ");//0
		query.append("		b.loginId					 ");//0
		query.append(" FROM								 ");
		query.append("		merchantTransactionRequest a,");
		query.append("		userMaster b				 ");
		query.append(" WHERE							 ");
		query.append(" 	        a.groupId = ?			 ");  
		query.append("   AND	a.orderNo = ?			 ");  
		query.append("   AND	a.clientId = b.loginId	 "); 
		query.append("   AND	a.groupId  = b.groupId	 "); 

		params.add((String)sendMerchData.get(0));
		paramTypes.add(0);
		
		params.add((String)sendMerchData.get(1));
		paramTypes.add(0);

		Logger.log("Query getMerchRequestData :"+query+ "params :"+params, "TransferRequestHandler.java", "getTxnRequestHandler", null, Logger.INFO, (String)sendMerchData.get(0));

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)sendMerchData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMerchRequestData", "TransferRequestHandler.java", "getTxnRequestHandler", t, Logger.CRITICAL, (String)sendMerchData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
}
