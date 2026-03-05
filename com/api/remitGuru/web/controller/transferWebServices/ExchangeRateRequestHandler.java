package com.api.remitGuru.web.controller.transferWebServices;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Vector;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.Base64Coder;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.ReceiverDataObj;
import com.api.remitGuru.component.util.TransferRequestHandlerDataObj;
import com.api.remitGuru.component.util.UserInfo;
import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.GroupCurrencyRateController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionController;

public class ExchangeRateRequestHandler {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	
	String logName = "getExchangeRateRest";
	DecimalFormat df1 = new DecimalFormat("0.00");
	
	public String calServiceTax(String amtReceived,String groupId)
	{
		String finalServiceTax = "",tax = "";
		DecimalFormat df = new DecimalFormat("0.00");
		double calculateCurrentCharge, calculateEduCess, calculateServiceCharge;
		 
		try
		{
			String	amount = df.format(Double.parseDouble(amtReceived));
			double amountReceived =Double.parseDouble(amount);
			
			if(amountReceived <= 0)
			{
				calculateCurrentCharge = 0;
			}
			else if(amountReceived<=100000)
			{
				calculateCurrentCharge = (amountReceived) * (0.18/100);

				if(calculateCurrentCharge<45)
				{
					calculateCurrentCharge = 45;
				}
			}
			else if (amountReceived<=1000000)
			{
				calculateCurrentCharge = ((amountReceived-100000) * (0.090/100)) + 180;
			}
			else
			{
				calculateCurrentCharge = ((amountReceived-1000000) * (0.018/100)) + 990;
				if(calculateCurrentCharge > 10800)
				{
					calculateCurrentCharge = 10800;
				}
			}

			calculateServiceCharge = calculateCurrentCharge;
			calculateEduCess = calculateServiceCharge * (0/100);
			tax = df.format(calculateEduCess + calculateServiceCharge);
			finalServiceTax = ""+tax;
		}
		catch(Exception e)
		{
			Logger.log("Error in calServiceTax : ", logName + ".jsp", logName, e, Logger.CRITICAL,groupId);
		}
		
		return finalServiceTax;	
	}
	
	public String getExRateFcy(com.api.remitGuru.component.util.TransferRequestHandlerDataObj trhDataObj, ArrayList txnExRateData)
	{
		com.api.remitGuru.web.controller.GroupFeeBreakUpController groupFeeBreckUpCntrl = new com.api.remitGuru.web.controller.GroupFeeBreakUpController();
		com.api.remitGuru.web.controller.GroupCurrencyRateController groupCurrencyrateCntrl = new com.api.remitGuru.web.controller.GroupCurrencyRateController();
		
		ArrayList txnData 	= new ArrayList();
		ArrayList resultFee = new ArrayList();
		ArrayList result    = new ArrayList();
		
		String conversionRate = "";
		
		txnData.add((String)txnExRateData.get(2));
		txnData.add("RXM");
		txnData.add((String)txnExRateData.get(3));
		txnData.add((String)txnExRateData.get(4));
		txnData.add("IN");
		txnData.add("INR");
		txnData.add((String)txnExRateData.get(0));
		txnData.add((String)txnExRateData.get(1));
		txnData.add("2");
		
		try
		{
			resultFee = groupFeeBreckUpCntrl.getGroupFeeBreakUp(txnData);
		} 
		catch (Throwable e) 
		{
			Logger.log( "4016 Error in getGroupFeeBreakUp ", logName + ".jsp",logName, e, Logger.CRITICAL, trhDataObj.getGroupId());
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
				}
				
				if(temp[3].equalsIgnoreCase("Y")) 
				{
					totalFee += Double.parseDouble(temp[2]);
				}
			} 
			// Fee amounts are on Percentage basis
			else if(temp[4].equalsIgnoreCase("P")) 
			{
				if(temp[1].equalsIgnoreCase("Y")) 
				{
					totalFee += 100.0 * Double.parseDouble(temp[0]) * 0.01;
				}
				
				if(temp[3].equalsIgnoreCase("Y")) 
				{
					totalFee += 100.0 * Double.parseDouble(temp[2]) * 0.01;
				}
			}
			
			trhDataObj.setFee("" +totalFee);
		}

		try
		{
			result = groupCurrencyrateCntrl.getExchangeRate("RXM", (String)txnExRateData.get(3), (String)txnExRateData.get(4), "IN", "INR", (String)txnExRateData.get(0), "FER", "MAX", "2");
		} 
		catch (Throwable e) 
		{
			Logger.log( "4002 Error in getExchangeRate ", logName + ".jsp",logName, e, Logger.CRITICAL, trhDataObj.getGroupId());
		}

		if(result != null && result.size() > 0)
		{
			conversionRate 		= ((String [])result.get(0))[0];
			String totalSpread 	= ((String [])result.get(0))[5];
			
			
			conversionRate = String.valueOf(Double.parseDouble(conversionRate) - Double.parseDouble(totalSpread));
			
			if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
			{
				conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
			}
		}
		
		return conversionRate;
	}
	
	public ArrayList getExRate(com.api.remitGuru.component.util.TransferRequestHandlerDataObj trhDataObj, ArrayList txnExRateData)
	{
		com.api.remitGuru.web.controller.GroupCurrencyRateController groupCurrencyrateCntrl = new com.api.remitGuru.web.controller.GroupCurrencyRateController();
		
		DecimalFormat dfExRate = new DecimalFormat("#.00###");
		DecimalFormat df  = new DecimalFormat("0.00");
		DecimalFormat df2 = new DecimalFormat("0.00");
		
		double recvAmount = Double.parseDouble(""+(String)txnExRateData.get(2));

		String finaldisb = "0", finalFCYAmount = "", conversionRate = "";

		if(recvAmount > 0 && recvAmount <= 24955)
				recvAmount = recvAmount + 45;
		else if(recvAmount > 24955 && recvAmount <= 99820)
				recvAmount = recvAmount/0.9982;
		else if(recvAmount > 99820 && recvAmount <= 999010)
				recvAmount = (recvAmount+90)/(1-0.0009);
		else if(recvAmount > 999010 && recvAmount <= 55489200)
				recvAmount = (recvAmount+810)/(1-0.00018);
		else if(recvAmount > 55489200)
				recvAmount = (recvAmount+10800);

		finaldisb = df.format(recvAmount);

		//Logger.log(" finaldisb : " + finaldisb, logName + ".jsp", logName, null, Logger.INFO);

		String conversionRateMax = "0.00";
		ArrayList resultR = new ArrayList();
		ArrayList result  = new ArrayList();

		try 
		{
			resultR = groupCurrencyrateCntrl.getExchangeRate(trhDataObj.getGroupId(), trhDataObj.getSendCountry().split("-")[0], trhDataObj.getSendCountry().split("-")[1], "IN","INR",(String)txnExRateData.get(0), (String)txnExRateData.get(1),"MAX","2");
		} 
		catch (Throwable e) 
		{
			Logger.log("Error in getGroupConversionRate()", logName + ".jsp", logName, e, Logger.CRITICAL, trhDataObj.getGroupId());
		}

		//Logger.log(" resultR.size : " + resultR.size(), logName + ".jsp", logName, null, Logger.INFO);

		if(resultR != null && resultR.size() > 0)
		{
			double totalSpread		= 0.0;
			float groupTxnSpread	= 0.0f;
			float rgTxnSpread		= 0.0f;
			groupTxnSpread 			= Float.parseFloat(((String [])resultR.get(0))[1]);
			rgTxnSpread 			= Float.parseFloat(((String [])resultR.get(0))[3]);

			totalSpread += groupTxnSpread;
			totalSpread += rgTxnSpread;
			
			conversionRateMax 		= ((String [])resultR.get(0))[0];
			//String totalSpread 	= ((String [])resultR.get(0))[5];
			String flatPercFlag 	= ((String [])resultR.get(0))[6];			
			
			//Logger.log(" totalSpread : " + totalSpread + " groupTxnSpread : " + groupTxnSpread + " rgTxnSpread : " + rgTxnSpread + " flatPercFlag : " + flatPercFlag, logName + ".jsp", logName, null, Logger.INFO);
			
			if(flatPercFlag.equals("F"))
			{
				conversionRateMax	= dfExRate.format(Double.parseDouble("" +conversionRateMax) - Double.parseDouble("" +totalSpread));
			}
			else
			{
				conversionRateMax = dfExRate.format(Double.parseDouble(conversionRateMax) - (Double.parseDouble(conversionRateMax) * Double.parseDouble(""+totalSpread)));
			}
			
			//Logger.log(" conversionRateMax : " + conversionRateMax, logName + ".jsp", logName, null, Logger.INFO);
			
			if(conversionRateMax.substring(conversionRateMax.indexOf('.')+1,conversionRateMax.length()).length() > 2)
			{
				conversionRateMax = conversionRateMax.substring(0,conversionRateMax.indexOf('.')+3);
			}
		}
		
		//Logger.log(" sendTxnAmount : " + (String)txnExRateData.get(2) + "\n conversionRateMax : " + conversionRateMax , logName + ".jsp", logName, null, Logger.INFO);

		String currencyConversionTax = df.format(Double.parseDouble("" + finaldisb) - Double.parseDouble("" + (String)txnExRateData.get(2))); //	84.76
		String fcyAmount 	=	df.format(Double.parseDouble("" + finaldisb) / Double.parseDouble("" + conversionRateMax));
		
		String transferFee 	= "0";
		
		finalFCYAmount = df2.format(Double.parseDouble("" + transferFee) + Double.parseDouble("" + fcyAmount));
		
		conversionRate = String.valueOf(Double.valueOf((String)txnExRateData.get(2)) / Double.valueOf(finalFCYAmount));

		if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
		{
			conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
		}

		//Logger.log(" conversionRateMax : " + conversionRateMax + "\n finalFCYAmount : " + finalFCYAmount + "\n conversionRate : " + conversionRate + "\n transferFee : " + transferFee + "\n fcyAmount : " + fcyAmount  + "\n currencyConversionTax : " + currencyConversionTax , logName + ".jsp", logName, null, Logger.INFO);

		result.add(conversionRate);
		result.add(finalFCYAmount);
		
		return result;
	}

	public String transferRequestHandler(ArrayList reqData,javax.servlet.http.HttpServletRequest request)
	{
		String responseData = "";
		String requestData	= (String)reqData.get(0);
		String dataFormat	= (String)reqData.get(1);
		String webName		= (String)reqData.get(2);
		String ipAddress	= (String)reqData.get(3);
		String requestedGroupId = (String)reqData.get(4);
		
		String validDataFormats		= ",JSON,"; //XML,HTTPREQUEST,
		String validRequestTypes	= ",GETEXCHANGERATE,";
		String validChannelIds		= EnvProperties.getPropertyValue("API_VALIDCHANNELIDS") == null ? "" : EnvProperties.getPropertyValue("API_VALIDCHANNELIDS"); //IVR
		String apiSaltKey			= EnvProperties.getPropertyValue("API_SALTKEY") == null ? "" : EnvProperties.getPropertyValue("API_SALTKEY"); //apiSaltKey
		String validClientIds		= EnvProperties.getPropertyValue("API_VALIDCLIENTDS") == null ? "" : EnvProperties.getPropertyValue("API_VALIDCLIENTDS");//",RG,ONECARD,YR,AR,RXM,";
		String newUserAddPaise		= EnvProperties.getPropertyValue("API_NEWUSERADDPAISE") == null ? "" : EnvProperties.getPropertyValue("API_NEWUSERADDPAISE");//"CA=0.20~AU=0.20~SG=0.20~EU=0.20~CH=0.20~US=0.20~GB=0.20";		
		
		String errCode		  = "";
		String errMsg		  = "";
		HashMap requestDataHm = new HashMap();
		String userId 		  = "";
		double addDiff 		  = 0.0;
		int auditRequestId	  = -1;
		
		RGUserController rgUserCntrl 		= new RGUserController();
		ReceiverController recvCntrl 		= new ReceiverController();
		TransactionController txnCntrlAch 	= new TransactionController();
		AccountController accCntrl 			= new AccountController();
		Base64Coder base64 					= new Base64Coder();
		
		
		ArrayList getTxnListData			= new ArrayList();

		Logger.log(" getExchangeRateRest requestData : " + requestData + "\n dataFormat : " + dataFormat + "\n webName : " + webName + "\n ipAddress : " + ipAddress, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO, requestedGroupId);

		TransferRequestHandlerDataObj trhDataObj = new TransferRequestHandlerDataObj();
		ReceiverDataObj recvDataObj = new ReceiverDataObj();
		
		trhDataObj.setReasonCode(errCode);
		trhDataObj.setReason(errMsg);
		trhDataObj.setKey("");
		trhDataObj.setStatus("F");
		
		TransferRequestProcessorController trpAuth = new TransferRequestProcessorController();
		ArrayList<String[]> authList = new ArrayList<String[]>();
		
		String requestAuth = "", dbAuth = "";
		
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
					Logger.log("errCode : 2011 \nerrMsg : Error xssCheck requestData : " + requestData + " dataFormat : " + dataFormat, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
				}

				if(isXSSCheckFlag)
				{
					errCode	= "2012";
					errMsg = "xss Check Fail";
					Logger.log("errCode : 2012 1 \nerrMsg : xssCheck Fail requestData : " + requestData + " dataFormat : " + dataFormat, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR, trhDataObj.getGroupId());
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
							Logger.log("requestData is greater than 1000  requestData : " + requestData + "\ndataFormat : " + dataFormat + "\nwebName : " + webName + "\nipAddress : " + ipAddress, "getExchangeRateRest.jsp", "getExchangeRateRestSize", null, Logger.WARNING, trhDataObj.getGroupId());
						
						auditRequestId = trp.insertRequestData(reqDataTemp);
					}
					catch(Throwable t)
					{
						errCode	= "2021";
						errMsg = "Error in logging request";
						Logger.log("errCode : 2021 \nerrMsg : Error in logging request requestData : " + requestData + " dataFormat : " + dataFormat + " webName : " + webName + " ipAddress : " +ipAddress, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
					}
					
					if(auditRequestId == -1)
					{
						errCode	= "2022"; //tbd
						errMsg = "Logging request fail";
						Logger.log("errCode : 2022 1 \nerrMsg : Error in logging request requestData : " + requestData + " dataFormat : " + dataFormat + " webName : " + webName + " ipAddress : " +ipAddress, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR, trhDataObj.getGroupId());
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
						Logger.log("2031 Error in reading data requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
					}	
					
					if(requestDataHm == null || requestDataHm.size() < 1)
					{
						errCode	= "2032";
						errMsg = "Not able to read request data";
						Logger.log("2032 Error in requestDataHm size requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm.size() : " + requestDataHm.size(), "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.CRITICAL, trhDataObj.getGroupId());
					}
				}	
				//****************** Read and Store Request Data in Request HashMap ******************

				//****************** Match KEY for data tampering ******************
				if(errCode.equals(""))
				{
					try
					{
						String assignedTo = "";
						ArrayList reqDataTmp = new ArrayList();
						requestAuth = request.getHeader("authorization");
						
						String groupId = requestDataHm.get("groupId") != null ? requestDataHm.get("groupId").toString().toUpperCase():"";
						
						reqDataTmp.add(groupId);
						reqDataTmp.add(requestAuth);
						
						authList = trpAuth.getAPIAuthData(reqDataTmp);
						trpAuth	 = null;
						
						if(authList != null && authList.size() > 0 && authList.get(0) != null && authList.get(0)[0] != null && !"".equals(authList.get(0)[0]))
						{
							dbAuth = authList.get(0)[0];
							assignedTo = authList.get(0)[4];
						}
						
						if( requestAuth != null && !"".equals(requestAuth) && dbAuth != null && !"".equals(dbAuth) && dbAuth.equals(requestAuth) )
						{
							Logger.log("APIAuthData: \n dbAuth = " + dbAuth + "\n requestAuth = "+requestAuth +"\n Assigned to  "+assignedTo , "getExchangeRateRest.jsp", "getExchangeRateRest",null, Logger.INFO, trhDataObj.getGroupId());
						}
						else
						{
							responseData = "-1";
							errCode	= "1001";
							errMsg = "Unauthorized Request";
							Logger.log("1001 Unauthorized request requestData : " + requestData + " dataFormat : " + dataFormat, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO, trhDataObj.getGroupId());
						}
					}
					catch(Throwable t)
					{
						errCode	= "2021";
						errMsg = "Error in getting APIAuthData";
						Logger.log("errCode : 2021 \nerrMsg : Error in getting APIAuthData: \n dbAuth = " + dbAuth + "\n requestAuth = "+requestAuth, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
					}
					try
					{
						if(((String)requestDataHm.get("channelId")).equals("MOBILE"))
						{
							String reqKey = ((String)requestDataHm.get("key"));
							String timeStamp = ((String)requestDataHm.get("requestId"));

							String strToRep = "" , pattern = "\"key\":";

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

							//Logger.log("requestData:"+requestDataTemp+" requestDataTempLen:"+requestDataLen, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO);

							long longTimeStamp = Long.parseLong(timeStamp);

							String genKey = "" + (requestDataLen * longTimeStamp);

							com.api.remitGuru.component.util.Base64Coder encoder = new com.api.remitGuru.component.util.Base64Coder();

							genKey =  encoder.encodeString(genKey+apiSaltKey);  //API_SALTKEY

							//Logger.log("requestDataLen:"+requestDataLen+" longTimeStamp:"+longTimeStamp, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO);

							
							
							if(reqKey.equals(genKey))
								Logger.log("key matched for request Id : " + (String)requestDataHm.get("requestId"), "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO,trhDataObj.getGroupId());
							else
							{
								Logger.log("key mismatched for request id :  "  + (String)requestDataHm.get("requestId") +  " key : "+((String)requestDataHm.get("key")) + " key generated : " + genKey, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO, trhDataObj.getGroupId());
								errCode	= "2059";
								errMsg = "Invalid Key";
								Logger.log("2059 Error in KEY Validation requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR, trhDataObj.getGroupId());								
							}
						}
					}
					catch(Exception e)
					{
						errCode	= "2060";
						errMsg = "Error in KEY Validation";
						Logger.log("2060 Error in KEY Validation requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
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
							trhDataObj.setSessionId((String)requestDataHm.get("sessionId"));
							trhDataObj.setSendCountry((String)requestDataHm.get("sendCountry"));
							trhDataObj.setRecvCountry((String)requestDataHm.get("recvCountry"));
						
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
									Logger.log("4052 ERROR: getUserId() EXCHANGERATE", "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
								}
							}
							trhDataObj.setSendMode((String)requestDataHm.get("sendMode"));
							trhDataObj.setAmount((String)requestDataHm.get("amount"));
							trhDataObj.setDestAmount((String)requestDataHm.get("destAmount"));
							trhDataObj.setSendAmount(trhDataObj.getAmount());
						}
						else
						{
							errCode	= "2062";
							errMsg = "Invalid Request Type";
							Logger.log("2062 Invalid Request Type  requestHandlerDataObject requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.CRITICAL, trhDataObj.getGroupId());
						}
					}
					catch(Exception e)
					{
						errCode	= "2061";
						errMsg = "Error in mapping request data";
						Logger.log("2061 Error in defining  requestHandlerDataObject requestData : " + requestData + " dataFormat : " + dataFormat + " requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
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
						htSiteValidation = checkServerSideValidation(trhDataObj);
					}
					catch(Throwable t)
					{
						errCode	= "2071";
						errMsg = "Error in Server Side Validation";
						Logger.log("2071 Error in Server Side Validation requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
					}
				
					if(htSiteValidation != null && htSiteValidation.size() > 0)
					{
						Set<String> set = htSiteValidation.keySet();
						
						Iterator<String> itr = set.iterator();
						String validationErrors = ""; 
						while (itr.hasNext()) {
							validationErrors =  validationErrors + htSiteValidation.get(itr.next()) + "\n";
						}

						Logger.log("Site Validation error for \n Error : " + validationErrors, "getExchangeRateRest.jsp", "SiteValidation", null, Logger.WARNING, trhDataObj.getGroupId());
						errCode	= "2072";
						errMsg = validationErrors; //"Data Validation Fail. Errors :\n" 
						Logger.log("2072 Error in Server Side Validation requestDataHm : " + requestDataHm + "\nvalidationErrors : " + validationErrors, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.CRITICAL, trhDataObj.getGroupId());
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
						Logger.log("2081 Error in Processing tranferRequest : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());		
					}

					if(insertResult == -1)
					{
						errCode	= "2082"; 
						errMsg = "Logging request information Fail";
						Logger.log("2082 Error in inserting tranferRequest : " + requestData + " dataFormat : " + dataFormat + " webName : " + webName + " ipAddress : " +ipAddress, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR, trhDataObj.getGroupId());
					}
					else
					{
						trhDataObj.setTrdId("" +insertResult);
						trhDataObj.setResponseType(trhDataObj.getRequestType());
					}
				}
				//****************** Store Data in Request Table ******************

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
							Logger.log("Error in isRequestIDExists trhDataObj : " + trhDataObj, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
						}

						if(!isGroupIdProper)
						{
							Logger.log("3002 Site Validation error for groupId : "+trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()+" isGroupIdProper : "+isGroupIdProper, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR, trhDataObj.getGroupId());
							errCode	= "3002"; //tbd
							errMsg = "Invalid Group ID";
						}
						else if(isRequestIdPresent)
						{
							Logger.log("3003 Site Validation error for groupId : "+trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()+" getRequestId : "+trhDataObj.getRequestId(), "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR, trhDataObj.getGroupId());
							errCode	= "3003"; //tbd
							errMsg = "Duplicate Request ID";
						}
						else if((validChannelIds).indexOf(","+trhDataObj.getChannelId().toUpperCase()+",") == -1)
						{
							Logger.log("3004 Site Validation error for groupId : "+trhDataObj.getGroupId()+" getRequestId : "+trhDataObj.getRequestId() + " channelId : " +trhDataObj.getChannelId(), "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR, trhDataObj.getGroupId());
							errCode	= "3004"; //tbd
							errMsg = "Invalid Channel ID";
						}
						else if((validClientIds).indexOf(","+trhDataObj.getClientId().toUpperCase()+",") == -1)
						{
							Logger.log("3005 Site Validation error for groupId : "+trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId()+" getRequestId : "+trhDataObj.getRequestId() + " getClientId : " +trhDataObj.getClientId(), "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR,trhDataObj.getGroupId());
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
							Logger.log("3006 ERROR: getUserId() ", "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
						}
						
						if(!trhDataObj.getRequestType().equals("GETEXCHANGERATE") && trhDataObj.getSessionId() != null)
						{
							try
							{
								if(!trp.checkISLoggedIn(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(),trhDataObj.getLoginId(), trhDataObj.getSessionId()))
								{
									Logger.log("3007 Not Logged In error for requestDataHm : "+requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.ERROR, trhDataObj.getGroupId());
									errCode	= "3007"; //tbd
									errMsg = "Not Logged In";
								}
							}
							catch(Throwable t)
							{
								Logger.log("3008 Not Logged In ERROR: checkISLoggedIn()  requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
							}
						}
						//else check for sessionId and status
					}
					catch(Exception e)
					{
						errCode	= "3001";
						errMsg = "Not a valid Data";
						Logger.log("3001 Error in Data Validity requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
					}
				}
				//****************** Verify Data in requestHandlerDataObject ******************
				
				//****************** Process Request ******************
				if(errCode.equals(""))
				{
					/* Record Per Page */

					String recPerPgProp =  EnvProperties.getPropertyValue("API_RECPERPAGE") == null ? "" : EnvProperties.getPropertyValue("API_RECPERPAGE");

					//Logger.log("recPerPgProp:" + recPerPgProp, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO);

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
						Logger.log("Invalid Record Page Size recPerPgStr:" + recPerPgStr, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
						recPerPg = 5 ; 
					}

					//Logger.log(" trhDataObj.getChannelId() : " + trhDataObj.getChannelId() + " recPerPg:" + recPerPg, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO);
					
					/* Record Per Page */
					
					try
					{ 
						ArrayList result = new ArrayList();
			
						if(trhDataObj.getRequestType().equals("GETEXCHANGERATE"))
						{
							getTxnListData = new ArrayList();
							
							GroupCurrencyRateController groupCurrencyrateCntrl = new GroupCurrencyRateController();
							
							String sendMode = "CIP", programCode = "FER", conversionRate = "", conversionRateWithPromo = "", finalRecvAmount = "", finalSendAmount = "", finalRecvAmountWithPromo = "", finalSendAmountWithPromo = "", serviceTax = "";
							
							Logger.log(" ********* getAmount : " + trhDataObj.getAmount() + "\n getDestAmount : " + trhDataObj.getDestAmount() + "\n getRecvCountry : " + trhDataObj.getRecvCountry() + "\n getSendCountry : " + trhDataObj.getSendCountry(), "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO, trhDataObj.getGroupId());
							
							if(!trhDataObj.getDestAmount().equals(""))
							{
								Logger.log("Login ID : inside countryCode 1 IN-INR ", logName + ".jsp", logName, null, Logger.INFO, trhDataObj.getGroupId());
								
								ArrayList txnExRateData = new ArrayList();
								ArrayList exRateMax  	= new ArrayList();
								
								txnExRateData.add(sendMode);
								txnExRateData.add(programCode);
								txnExRateData.add(trhDataObj.getDestAmount());
								
								try
								{
									exRateMax = getExRate(trhDataObj, txnExRateData);
								} 
								catch (Throwable e) 
								{
									Logger.log("404516 Error in getExRate ", logName + ".jsp",logName, e, Logger.CRITICAL, trhDataObj.getGroupId());
								}
								
								finalSendAmount 	= (String)exRateMax.get(1);
								conversionRate 		= (String)exRateMax.get(0);
								
								finalRecvAmount 	= trhDataObj.getDestAmount();
								
								//Logger.log(" finalRecvAmount : " + finalRecvAmount + "\n finalSendAmount : " + finalSendAmount + "\n conversionRate : " + conversionRate  , logName + ".jsp", logName, null, Logger.INFO);
								
								if(!((trhDataObj.getSendCountry().split("-")[0]).equals("AE") || (trhDataObj.getSendCountry().split("-")[0]).equals("ZA")))
								{
									try
									{
										double promoRate = Double.parseDouble(conversionRate) + 0.20;
		
										double promoRecvAmount = Double.parseDouble(finalSendAmount) * promoRate;

										BigDecimal bigDestinationAmt = new BigDecimal("" + promoRecvAmount);
										bigDestinationAmt = bigDestinationAmt.setScale(2,BigDecimal.ROUND_UP);
										promoRecvAmount = Double.parseDouble("" + bigDestinationAmt);

										//Logger.log(" ******* promoRate : " + promoRate + "\n promoRecvAmount : "+ promoRecvAmount + "\n conversionRate : "+ conversionRate, logName + ".jsp", logName, null, Logger.INFO);

										String conversionRate1 = String.valueOf(promoRecvAmount / Double.parseDouble(finalSendAmount));
										
										//Logger.log(" ************** conversionRate1 : " + conversionRate1, logName + ".jsp", logName, null, Logger.INFO);
										
										String promoServiceTax = "";
										
										try
										{
											promoServiceTax = calServiceTax(""+promoRecvAmount,trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log(" Error in Promo computeServiceTax", logName + ".jsp", logName, t, Logger.CRITICAL, trhDataObj.getGroupId());
										}
										
										//promoRecvAmount = promoRecvAmount - Double.parseDouble(promoServiceTax);
										
										conversionRateWithPromo  = conversionRate1;
										finalRecvAmountWithPromo = ""+promoRecvAmount;
										finalSendAmountWithPromo = finalSendAmount;
										
										conversionRateWithPromo = df1.format(Double.parseDouble(""+conversionRateWithPromo));
									}
									catch(Throwable t)
									{
										Logger.log(" ERROR Calc Promo ", logName + ".jsp", logName, t, Logger.CRITICAL, trhDataObj.getGroupId());
									}
								}
							}
							else
							{
								ArrayList txnExRateData  = new ArrayList();
								
								txnExRateData.add(sendMode);
								txnExRateData.add(programCode);
								txnExRateData.add(trhDataObj.getAmount());
								txnExRateData.add((trhDataObj.getSendCountry().split("-")[0]));
								txnExRateData.add((trhDataObj.getSendCountry().split("-")[1]));
								
								try
								{
									conversionRate = getExRateFcy(trhDataObj, txnExRateData);
								} 
								catch (Throwable e) 
								{
									Logger.log("404516 Error in getExRateFcy ", logName + ".jsp",logName, e, Logger.CRITICAL, trhDataObj.getGroupId());
								}
								
								finalSendAmount = trhDataObj.getAmount();
								
								//Logger.log(" conversionRate : " + conversionRate , logName + ".jsp", logName, null, Logger.INFO);
								
								try
								{
									finalRecvAmount = "" + (Double.parseDouble(trhDataObj.getAmount()) * Double.parseDouble(conversionRate));

									finalRecvAmount = df1.format(Double.parseDouble(""+finalRecvAmount));
									
									serviceTax = calServiceTax(finalRecvAmount,trhDataObj.getGroupId());
									
									//Logger.log(" serviceTax : " + serviceTax + "\n finalRecvAmount : " + finalRecvAmount , logName + ".jsp", logName, null, Logger.INFO);
									
									finalRecvAmount = "" + (Double.parseDouble("" +finalRecvAmount) - Double.parseDouble("" +serviceTax));
									
									//Logger.log(" ****** finalRecvAmount 1 : " + finalRecvAmount , logName + ".jsp", logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log(" ERROR HERE ", logName + ".jsp", logName, t, Logger.CRITICAL, trhDataObj.getGroupId());
								}
								
								try
								{
									conversionRate = "" + (Double.parseDouble(finalRecvAmount) / Double.parseDouble(trhDataObj.getAmount()));
									
									if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
									{
										conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
									}
									
									Logger.log(" conversionRate : " + conversionRate + "\n finalRecvAmount : " + finalRecvAmount  + "\n getAmount : " + trhDataObj.getAmount() , logName + ".jsp", logName, null, Logger.INFO, trhDataObj.getGroupId());
								}
								catch(Throwable t)
								{
									Logger.log(" ERROR conversionRate ", logName + ".jsp", logName, t, Logger.CRITICAL, trhDataObj.getGroupId());
								}
								
								if(!((trhDataObj.getSendCountry().split("-")[0]).equals("AE") || (trhDataObj.getSendCountry().split("-")[0]).equals("ZA")))
								{
									try
									{
										double promoRate = Double.parseDouble(conversionRate) + 0.20;
		
										double promoRecvAmount = Double.parseDouble(trhDataObj.getAmount()) * promoRate;

										BigDecimal bigDestinationAmt = new BigDecimal("" + promoRecvAmount);
										bigDestinationAmt = bigDestinationAmt.setScale(2,BigDecimal.ROUND_UP);
										promoRecvAmount = Double.parseDouble("" + bigDestinationAmt);

										//Logger.log(" ******* promoRate : " + promoRate + "\n promoRecvAmount : "+ promoRecvAmount + "\n conversionRate : "+ conversionRate, logName + ".jsp", logName, null, Logger.INFO);

										String conversionRate1 = String.valueOf(promoRecvAmount / Double.parseDouble(trhDataObj.getAmount()));
										
										//Logger.log(" ************** conversionRate1 : " + conversionRate1, logName + ".jsp", logName, null, Logger.INFO);
										
										String promoServiceTax = "";
										
										try
										{
											promoServiceTax = calServiceTax(""+promoRecvAmount,trhDataObj.getGroupId());
										}
										catch(Throwable t)
										{
											Logger.log(" Error in Promo computeServiceTax", logName + ".jsp", logName, t, Logger.CRITICAL, trhDataObj.getGroupId());
										}
										
										//promoRecvAmount = promoRecvAmount - Double.parseDouble(promoServiceTax);
										
										conversionRateWithPromo  = conversionRate1;
										finalRecvAmountWithPromo = ""+promoRecvAmount;
										finalSendAmountWithPromo = trhDataObj.getAmount();
									}
									catch(Throwable t)
									{
										Logger.log(" ERROR Calc Promo ", logName + ".jsp", logName, t, Logger.CRITICAL, trhDataObj.getGroupId());
									}
								}
							}
							
							getTxnListData.add(conversionRate);
							getTxnListData.add(finalRecvAmount);
							getTxnListData.add(finalSendAmount);
							getTxnListData.add(conversionRateWithPromo);
							getTxnListData.add(finalRecvAmountWithPromo);
							getTxnListData.add(finalSendAmountWithPromo);
							
							Logger.log(" getTxnListData : " + getTxnListData.toString(), logName + ".jsp", logName, null, Logger.INFO, trhDataObj.getGroupId());

							if(getTxnListData != null && getTxnListData.size() > 0)
							{
								trhDataObj.setStatus("S");								
							}
							else
							{
								trhDataObj.setReasonCode("4002");
								trhDataObj.setReason("No Exchange Rate Data Found");
								trhDataObj.setStatus("F");
							}
						}
						else
						{
							trhDataObj.setReasonCode("9009");
							trhDataObj.setReason("Request Type Invalid");
							trhDataObj.setStatus("F");
						}
					}
					catch(Exception e)
					{
						trhDataObj.setReasonCode("9010");
						trhDataObj.setReason("Error in Processing Request");
						trhDataObj.setStatus("F");
						insertResult = -1;						
						errCode	= "9010";
						errMsg = "Error in Processing Request";	
						Logger.log("9010 Error in Processing tranferRequest : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());		
					}
				}
				//****************** Process Request ******************
			}
			else
			{
				responseData = "-1";
				errCode	= "1002";
				errMsg = "Invalid  Data Format";
				Logger.log("1002 Invalid  dataFormat : " + dataFormat, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO, trhDataObj.getGroupId());
			}
		}
		else
		{
			responseData = "-1";
			errCode	= "1001";
			errMsg = "Empty Request";
			Logger.log("1001 Empty request requestData : " + requestData + " dataFormat : " + dataFormat, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO, trhDataObj.getGroupId());
		}
		
		//****************** Generate Success / Fail Response ******************
		TransferRequestResponseGenerator trrg = new TransferRequestResponseGenerator();
		TransferRequestProcessorController trp = new TransferRequestProcessorController();
		
		Logger.log("Err Code: " + errCode, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.INFO, trhDataObj.getGroupId());
		
		if(errCode.equals(""))
		{					
			try
			{			
				responseData = generateResponseData(trhDataObj,requestedGroupId,getTxnListData);	
			}
			catch(Exception e)
			{
				errCode	= "8001";
				errMsg = "Error in Generating Response";
				Logger.log("TRHERR00014 Error in Generating request requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
			}

			if(responseData.equals("-1"))
			{
				errCode	= "8002";
				errMsg = "Response Generating Fail";
				Logger.log("8002 Error in Generating request requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.CRITICAL, trhDataObj.getGroupId());
			}
		}
		else
		{
			//Generate Fail Response
			Logger.log("Fail Error in Generating request requestDataHm : " + requestDataHm + " errCode : " + errCode, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.CRITICAL, trhDataObj.getGroupId());

			trhDataObj.setResponseType(trhDataObj.getRequestType());
			trhDataObj.setReasonCode(errCode);
			trhDataObj.setReason(errMsg);
			trhDataObj.setStatus("F");
			
			try
			{				
				responseData = generateResponseData(trhDataObj,requestedGroupId,getTxnListData);	
			}
			catch(Exception e)
			{
				errCode	= "8003";
				errMsg = "Error in Generating Fail Response";
				Logger.log("8003 Error in Generating request requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
			}

			if(responseData.equals("-1"))
			{
				errCode	= "8014";
				errMsg = "Response Generating Fail for Status F";
				Logger.log("8014 Error in Generating request requestDataHm : " + requestDataHm, "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.CRITICAL, trhDataObj.getGroupId());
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
			Logger.log("Error in updateTransferRequestAuditTrail : for Data : " + auditRequestResponseData, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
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
	
	public LinkedHashMap checkServerSideValidation(TransferRequestHandlerDataObj trhDataObj)
	{
		Vector vecSiteValidation = null;
		LinkedHashMap ht = null;
		
		String[] valChkArray = new String[2];

		com.api.remitGuru.web.controller.SiteValidations siteValidation = new com.api.remitGuru.web.controller.SiteValidations();
	
		siteValidation.initializeValidation();
		
		//validation for requestId
		siteValidation.checkMandatoryTxtbox("requestId", "label.common.requestId",trhDataObj.getRequestId());
		//siteValidation.checkStringValue("requestId", "label.common.requestId",trhDataObj.getRequestId());
		
		//validation for requestType
		siteValidation.checkMandatoryTxtbox("requestType", "label.common.requestType",trhDataObj.getRequestType());
		siteValidation.checkStringValue("requestType", "label.common.requestType",trhDataObj.getRequestType());

		//validation for channelId
		siteValidation.checkMandatoryTxtbox("channelId", "label.common.channelId",trhDataObj.getChannelId());
		siteValidation.checkStringValue("channelId", "label.common.channelId",trhDataObj.getChannelId());

		//validation for clientId
		siteValidation.checkMandatoryTxtbox("clientId", "label.common.clientId",trhDataObj.getClientId());
		siteValidation.checkStringValue("clientId", "label.common.clientId",trhDataObj.getClientId());
		
		//validation for groupId
		siteValidation.checkMandatoryTxtbox("groupId", "label.common.groupId",trhDataObj.getGroupId());
		siteValidation.checkStringValue("groupId", "label.common.groupId",trhDataObj.getGroupId());

		//validation for loginId
		siteValidation.checkMandatoryTxtbox("loginId", "label.common.loginId",trhDataObj.getLoginId());
		siteValidation.checkValidLoginID("loginId", "label.common.loginId",trhDataObj.getLoginId());
		
		//validation for ipAddress
		siteValidation.checkMandatoryTxtbox("ipAddress", "label.common.ipAddress",trhDataObj.getIpAddress());
		//siteValidation.checkNumericValue("ipAddress", "label.common.ipAddress",trhDataObj.getIpAddress());

		//validation for Key
		siteValidation.checkMandatoryTxtbox("key", "label.common.key",trhDataObj.getKey());
		//siteValidation.validateMessage("key", "label.common.key", trhDataObj.getKey());
		siteValidation.validateMessageWithSeparator("key", "label.common.key", trhDataObj.getKey(),"=/-?(),\\\"+#&_[]@$%*:;\\n\\r");
		siteValidation.validateLength("key", "label.common.key", trhDataObj.getKey(),1,500);
		//Also Check Key Logic //tbd

		//validation for sessionId
		siteValidation.checkMandatoryTxtbox("sessionId", "label.common.sessionId",trhDataObj.getSessionId());
		siteValidation.checkNumericValue("sessionId", "label.common.sessionId",trhDataObj.getSessionId());

		//validation for sendCountry
		siteValidation.checkMandatoryTxtbox("sendCountry", "label.common.sendCountry", trhDataObj.getSendCountry());
		siteValidation.checkSpaceValueEntered("sendCountry", "label.common.sendCountry", trhDataObj.getSendCountry());

		//validation for recvCountry
		siteValidation.checkMandatoryTxtbox("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());
		siteValidation.checkSpaceValueEntered("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());
		//siteValidation.checkStringValue("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());

		int maxSize = trhDataObj.getDestAmount().equals("") ? 6 : 8;

		siteValidation.checkMandatoryTxtbox("sendMode", "label.common.sendMode", trhDataObj.getSendMode());
		siteValidation.checkSpaceValueEntered("sendMode", "label.common.sendMode", trhDataObj.getSendMode());
		siteValidation.validateMessage("sendMode", "label.common.sendMode", trhDataObj.getSendMode());

		if(!trhDataObj.getAmount().equals(""))
		{
		//	siteValidation.checkMandatoryTxtbox("amount", "label.common.amount", trhDataObj.getAmount());
			siteValidation.checkNumericValueUserMsg("amount", "label.common.amount", trhDataObj.getAmount());
			siteValidation.checkIsPositive("amount", "label.common.amount", trhDataObj.getAmount());
			siteValidation.checkSpaceValueEntered("amount", "label.common.amount", trhDataObj.getAmount());
			siteValidation.validateLength("amount","label.common.amount",trhDataObj.getAmount(), 1, maxSize);
		}

		if(!trhDataObj.getDestAmount().equals(""))
		{
		//	siteValidation.checkMandatoryTxtbox("amount", "label.common.amount", trhDataObj.getDestAmount());
			siteValidation.checkNumericValueUserMsg("amount", "label.common.amount", trhDataObj.getDestAmount());
			siteValidation.checkIsPositive("amount", "label.common.amount", trhDataObj.getDestAmount());
			siteValidation.checkSpaceValueEntered("amount", "label.common.amount", trhDataObj.getDestAmount());
			siteValidation.validateLength("amount","label.common.amount",trhDataObj.getDestAmount(),1,maxSize);
		}

		vecSiteValidation = siteValidation.returnErrorMessages();
		
		ht = siteValidation.returnErrorMessageText();

		if(vecSiteValidation!= null && vecSiteValidation.size() > 0)
		{
			String validationErrors = ""; 
			for(int vecSiteValCnt=0;vecSiteValCnt<vecSiteValidation.size();vecSiteValCnt++){
				validationErrors =  validationErrors + vecSiteValidation.get(vecSiteValCnt) + "\n";
			}

			Logger.log("Site Validation error for \n Error : " + validationErrors, "getExchangeRateRest.jsp", "SiteValidation", null, Logger.WARNING, trhDataObj.getGroupId());

		}
		
		siteValidation.deInitializeValidation();

		return ht;
	}
	
	public String generateResponseData(TransferRequestHandlerDataObj trhDataObj,String requestedGroupId,ArrayList getTxnListData)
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
			}
			else
			{
				//jsonRespPacket.put("responseId",trhDataObj.getResponseId());
				jsonRespPacket.put("requestId",trhDataObj.getRequestId());
				jsonRespPacket.put("responseType",trhDataObj.getResponseType());
				jsonRespPacket.put("groupId",trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
				jsonRespPacket.put("loginId",trhDataObj.getLoginId());	
			    jsonRespPacket.put("key",trhDataObj.getKey());
			    jsonRespPacket.put("sendCountry",trhDataObj.getSendCountry());
				jsonRespPacket.put("recvCountry",trhDataObj.getRecvCountry());
				jsonRespPacket.put("exRate",(String)getTxnListData.get(0));
				jsonRespPacket.put("fee",trhDataObj.getFee());
				jsonRespPacket.put("status",trhDataObj.getStatus());
				jsonRespPacket.put("recAmount",(String)getTxnListData.get(1));
				jsonRespPacket.put("sendAmount",(String)getTxnListData.get(2));
				jsonRespPacket.put("exRatePromo",(String)getTxnListData.get(3));
				jsonRespPacket.put("recAmountPromo",(String)getTxnListData.get(4));
				
				trhDataObj.setResponseData(jsonRespPacket.toString());
				
				try
				{
					insertResult = trp.insertTransferResponseData(trhDataObj);
				} 
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertTransferResponseData trhDataObj : " + trhDataObj, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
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
						Logger.log("Error in generateResponseData trhDataObj : " + trhDataObj, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
					}
				}
				
				jsonRespPacket.put("responseId",trhDataObj.getResponseId());
			}
		}
		catch(Exception e)
		{
			insertResult = -1;
			Logger.log("8052 Error in generateResponseData trhDataObj : " + trhDataObj, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
		}
		
		try
		{
			if(insertResult == -1)
			{
				if(trhDataObj.getResponseData() != null && trhDataObj.getResponseData().length() > 5000)
				{
					Logger.log("Too many characters in response : " + trhDataObj.getResponseData() + "\n\nfor request : " + trhDataObj.getRequestData(), "getExchangeRateRest.jsp", "getExchangeRateRest", null, Logger.CRITICAL, trhDataObj.getGroupId());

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
			Logger.log("8051 Error in generateResponseData trhDataObj : " + trhDataObj, "getExchangeRateRest.jsp", "getExchangeRateRest", e, Logger.CRITICAL, trhDataObj.getGroupId());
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
					Logger.log("Error in updateTransferRequestSessionDetails trhDataObj : " + trhDataObj, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Not Logged In ERROR: checkISLoggedIn() trhDataObj : " + trhDataObj, "getExchangeRateRest.jsp", "getExchangeRateRest", t, Logger.CRITICAL, trhDataObj.getGroupId());
		}
		
		return jsonRespPacket.toString().replace("\\\\","\\");
	}
}
