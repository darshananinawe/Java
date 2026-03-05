package com.api.remitGuru.component.util;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.IntegrationsController;

public class KCBAMLPoolingDeamon {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String authToken="";
	public ArrayList<String[]> getKcbRecord(ArrayList<String> txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList<String[]> result				= new ArrayList<String[]>();	

		try
		{
	 		selectQry.append("	SELECT 											");
			selectQry.append("		b.accountNo as debitAccountNumber,        	");//0
			selectQry.append("		a.sendAmount as debitAmount,              	");//1
			selectQry.append("		a.txnRefNo as debitReference,             	");//2
			selectQry.append("		a.recvAccNumber as creditAccountNumber,   	");//3
			selectQry.append("		b.bankName as orderingBank,            		");//4
			selectQry.append("		a.sendCurrencyCode as debitCurrency,      	");//5
			selectQry.append("		a.recvCurrencyCode as creditCurrency,     	");//6
			selectQry.append("		a.bookingDate as dateTime,               	");//7
			selectQry.append("		a.recvAmount as creditAmount,             	");//8
			selectQry.append("		a.recvBankName as beneficiaryName,        	");//9
			selectQry.append("		b.accountHolder as userFullName,          	");//10
			selectQry.append("		a.recvAccHolderName,               			");//11
			selectQry.append("		a.sendLoginId,               				");//12
			selectQry.append("		a.rgtn,			               				");//13
			selectQry.append("		a.sendCountryCode as debitCountry,			");//14
			selectQry.append("		a.recvCountryCode as recvCountry,			");//15
			selectQry.append("		(select i.docName from DocumentMaster i where i.doctype=e.uniqueIdentifierType) as recvIdType, ");//16
			selectQry.append("		e.uniqueIdentifierValue as recvIdValue,		");//17
			selectQry.append("		(select i.docName from DocumentMaster i where i.doctype=f.uniqueIdentifierType) as sendIdType, ");//18
			selectQry.append("		f.uniqueIdentifierValue as sendIdValue,		");//19
			selectQry.append("		e.relationship,								");//20
			selectQry.append("		g.occupationName,							");//21
			selectQry.append("		f.additionalInfo1  as sendIdIssuer,			");//22
			selectQry.append("		f.additionalInfo2  as sendIdExpDate,		");//23
			selectQry.append("		h.dob,										");//24
			selectQry.append("		a.purposeDesc,								");//25
			selectQry.append("		h.loginId									");//26
			selectQry.append("	FROM Transactions a left join KcbFundTransferInfo d on a.rgtn=d.rgtn,");
			selectQry.append("	TxnAchDtls b,				");
			selectQry.append("	transactionstatusdetails c,						");
			selectQry.append("	usermaster h,receiver e,sender f left join Occupation g on g.occId=f.occupation	");
			selectQry.append("	WHERE                       		");
			selectQry.append("		a.rgtn = b.rgtn      			");
			selectQry.append("		and a.rgtn = c.rgtn      		");
			selectQry.append("		and f.userId=a.sendUserId      	");
			selectQry.append("		and e.userId=a.sendUserId      	");
			selectQry.append("		and h.userid=a.sendUserId      	");
			selectQry.append("		and e.nickName=a.recvNickName   ");
			selectQry.append("		and d.rgtn is null      		");
			selectQry.append("		and c.statusCode='202'    		");
			selectQry.append("		and a.receiveModeCode='DC' 		");
			selectQry.append("		and a.recvBankName='KCB'   		");
			selectQry.append("	AND a.sendGroupId = ?       		");//0
			selectQry.append("	AND a.rgtn = ?       				");//1
			selectQry.append("	ORDER BY a.bookingDate 				");
			
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnInfo.get(0));
				RGUtil.decryptRowData(result, 0,3,10,11,24);
				Logger.log("kcbFundTransfer selectQry " + selectQry + "\n params : " + params + "\n result : " + result, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,(String)txnInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Inside getKcbRecord inner : " + t, "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL,(String)txnInfo.get(0));	
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getKcbRecord : " + t, "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL,(String)txnInfo.get(0));			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public int insertFundTransferData(ArrayList<String> RFXList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			insQry.append(" INSERT INTO KcbFundTransferInfo( 		");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		request,							");	//2
			insQry.append("		response,							");	//3
			insQry.append("		transactionID,						");	//4
			insQry.append("		convertRule,						");	//5
			insQry.append("		currentBalance,						");	//6
			insQry.append("		availableBalance,					");	//7
			insQry.append("		beneficiaryName,					");	//8
			insQry.append("		statusDescription,					");	//9
			insQry.append("		rgtn,								");	//10
			insQry.append("		createdDate, createdBy ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , GETDATE(), '-7') ");

			params.add((String)RFXList.get(0));
			paramTypes.add(0);
			params.add((String)RFXList.get(1));
			paramTypes.add(0);
			params.add((String)RFXList.get(2));
			paramTypes.add(0);
			params.add((String)RFXList.get(3));
			paramTypes.add(0);
			params.add((String)RFXList.get(4));
			paramTypes.add(0);
			params.add((String)RFXList.get(5));
			paramTypes.add(0);
			params.add((String)RFXList.get(6));
			paramTypes.add(0);
			params.add((String)RFXList.get(7));
			paramTypes.add(0);
			params.add((String)RFXList.get(8));
			paramTypes.add(0);
			params.add((String)RFXList.get(9));
			paramTypes.add(0);
			params.add((String)RFXList.get(10));
			paramTypes.add(0);
			
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)RFXList.get(0));

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,(String)RFXList.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL,(String)RFXList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL,(String)RFXList.get(0));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}
	
	public int updateTransactionStatusDetails(String rgtn,String groupid,String statusCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult		        = -1;

		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				");	//0
			updQry.append("		updatedDate=GETDATE(),			");	//1
			updQry.append("		updatedBy='-7'				");	//2
			updQry.append("		where rgtn=?					");	//3
			

			params.add(statusCode);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupid);
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL,groupid);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL,groupid);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}

		return updateResult;
	}
	
private ArrayList<String> postFundTransfer(ArrayList<String> fundTransferData)
		{
			String groupId="KCB";
			String requestbody="",formattedSOAPResponse="";
			
			Date date = new Date();  
			
	        Timestamp ts1=new Timestamp(date.getTime());
			Long timestampVal=ts1.getTime();
			Logger.log("timestampVal :"+timestampVal, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
			String messageTimeStamp=timestampVal.toString().substring(0,12);
			
			APIHandler api = new APIHandler(groupId, "KCB_FUND_TRANSFER");
			api.getIntegrationDetails(api.getGroupId(), api.getApiName());
			
			if("Y".equals(api.getIntgCallFlag()))
			{
				api.setReqMethod("POST");
				
				//specific for IMPS
				api.setPostQueryParamFlag(false);
				
				HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
				HashMap<String,String> propMap = new HashMap<String,String>();
				
				IntegrationsController intgCntrl = new IntegrationsController();
				
				try
				{
					propMap = intgCntrl.getApiPropDetails(groupId,"KCB_FUND_TRANSFER");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in GMTInsertTransaction   ", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL, groupId);
				}
				
				String readTimeOut = "", connectionTimeOut = "",messageID="",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",channelCode="",channelName="",routeCode="",timeStamp="",serviceMode="",subscribeEvents="";
				String companyCode="",transactionType="",debitAccountNumber="",creditReference="",paymentDetails="",messageType="",currencyCode="",agentCommAccount="";
				if(null != propMap && propMap.size() > 0)
				{
					featureCode =  propMap.get("featureCode") == null ? "" :  propMap.get("featureCode");
					featureName =  propMap.get("featureName") == null ? "" :  propMap.get("featureName");
					serviceCode =  propMap.get("serviceCode") == null ? "" :  propMap.get("serviceCode");
					serviceName = propMap.get("serviceName") == null ? "" :  propMap.get("serviceName");
					serviceSubCategory = propMap.get("serviceSubCategory") == null ? "" :  propMap.get("serviceSubCategory");
					minorServiceVersion = propMap.get("minorServiceVersion") == null ? "" :  propMap.get("minorServiceVersion");
					channelCode = propMap.get("channelCode") == null ? "" :  propMap.get("channelCode");
					channelName = propMap.get("channelName") == null ? "" :  propMap.get("channelName");
					routeCode = propMap.get("routeCode") == null ? "" :  propMap.get("routeCode");
					serviceMode = propMap.get("serviceMode") == null ? "" :  propMap.get("serviceMode");
					subscribeEvents = propMap.get("subscribeEvents") == null ? "" :  propMap.get("subscribeEvents");
					companyCode = propMap.get("companyCode") == null ? "" :  propMap.get("companyCode");
					transactionType = propMap.get("transactionType") == null ? "" :  propMap.get("transactionType");
					debitAccountNumber = propMap.get("debitAccountNumber") == null ? "" :  propMap.get("debitAccountNumber");
					creditReference = propMap.get("creditReference") == null ? "" :  propMap.get("creditReference");
					paymentDetails = propMap.get("paymentDetails") == null ? "" :  propMap.get("paymentDetails");
					messageType = propMap.get("messageType") == null ? "" :  propMap.get("messageType");
					currencyCode = propMap.get("currencyCode") == null ? "" :  propMap.get("currencyCode");
					agentCommAccount = propMap.get("agentCommAccount") == null ? "" :  propMap.get("agentCommAccount");
					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api  properties not found  GMTInsertTransaction : " , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
				}
				
				
				reqPropertyMap.put("Content-Type", "application/json");
				reqPropertyMap.put("accept", "application/json");
				reqPropertyMap.put("Authorization", "Bearer "+authToken);
				api.setReqPropertyMap(reqPropertyMap);
				
				api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
				api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				messageID=messageTimeStamp;
				timeStamp=messageTimeStamp;
				
						ArrayList<String> reqValueList = new ArrayList<String>();	
						
						reqValueList.add(messageID); // messageTimeStamp 0
						reqValueList.add(featureCode); //featureCode  1
						reqValueList.add(featureName); //featureName 2
						reqValueList.add(serviceCode); //serviceCode 3
						reqValueList.add(serviceName); //serviceName 4
						reqValueList.add(serviceSubCategory); //serviceSubCategory 5
						reqValueList.add(minorServiceVersion); //minorServiceVersion 6
						reqValueList.add(channelCode); //channelCode 7
						reqValueList.add(channelName); //channelName 8
						reqValueList.add(routeCode); //routeCode 9
						reqValueList.add(timeStamp); //timeStamp 10
						reqValueList.add(serviceMode); //serviceMode 11
						reqValueList.add(subscribeEvents); //subscribeEvents 12
						reqValueList.add(companyCode); //companyCode 13
						reqValueList.add(transactionType); //transactionType 14
						reqValueList.add(debitAccountNumber); //debitAccountNumber 15
						reqValueList.add(fundTransferData.get(6)); //debitAmount 16
						reqValueList.add(fundTransferData.get(1)); //debitReference 17
						reqValueList.add(creditReference); //creditReference 18
						reqValueList.add(fundTransferData.get(11)); //creditAccountNumber 19
						reqValueList.add(fundTransferData.get(2)); //orderingBank 20
						reqValueList.add(paymentDetails); //paymentDetails 21
						reqValueList.add(""); //terminalID 22
						reqValueList.add(messageType); //messageType 23
						reqValueList.add(currencyCode); //currencyCode 24
						reqValueList.add(messageID); //retrievalRefNumber 25
						reqValueList.add(""); //fxReferenceNo 26
						reqValueList.add(""); //amountCurrency 27
						reqValueList.add(fundTransferData.get(5)); //dateTime 28
						reqValueList.add(""); //dateString 29
						reqValueList.add(""); //agentCommAmount 30
						reqValueList.add(""); //totalChrgAmount 31
						reqValueList.add(agentCommAccount); //agentCommAccount 32
						reqValueList.add(""); //custChrgAmount 33
						reqValueList.add(fundTransferData.get(3)); //debitCurrency 34
						reqValueList.add(fundTransferData.get(4)); //creditCurrency 35
						reqValueList.add(""); //deptCode 36
						reqValueList.add(""); //commissionType 37
						reqValueList.add(""); //commissionAmount 38
						reqValueList.add(""); //billerName 39
						reqValueList.add(""); //billerMobileNo 40
						reqValueList.add(""); //bulkChargeCode 41
						reqValueList.add(""); //originAccountNo 42
						reqValueList.add(""); //ssReason 43
						reqValueList.add(""); //comments 44
						reqValueList.add(""); //creditAmount 45
						reqValueList.add(fundTransferData.get(9)); //beneficiaryName 46
						reqValueList.add(""); //beneficiaryEmail 47
						reqValueList.add(fundTransferData.get(8)); //userFullName 48
						reqValueList.add(""); //attachmentFilePath 49
						reqValueList.add(""); //attachmentFileName 50
						
						api.setReqValueList(reqValueList);	
												
						String res = "";

						api.setRequestBodyData();
						
						requestbody=api.getRequestBody();
						
						Logger.log("requestbody :" + requestbody+":", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
						
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
							
							Logger.log("res : " + res , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
							
							
							formattedSOAPResponse = res;
							Logger.log("Output String :"+formattedSOAPResponse, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);	
						}
				
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
			}
			
			ArrayList<String> reqresp=new ArrayList<String>();
			reqresp.add(requestbody);
			reqresp.add(formattedSOAPResponse);
			return reqresp;
		}	

public ArrayList getAMLPooilingList(String groupId)
{
	ArrayList<Object> params	= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query		= new StringBuffer();
	ArrayList result		= new ArrayList();
	

	query.append(" SELECT 							");
	query.append(" 	alertId,        				");//0
	query.append(" 	rgtn,           				");//1
	query.append(" 	attempts,          				");//2
	query.append(" 	isClosed,          				");//3	
	query.append(" 	loginId          				");//4	
	query.append(" FROM                 			");
	query.append(" 	KcbAMLPoolingRepush    			");
	query.append(" WHERE                			");
	query.append(" 	groupId =  ?    				");	
	query.append(" AND	isClosed =  'N'				");	
	query.append(" and attempts < 5					");	
	
	
	params.add(groupId);
	paramTypes.add(0);

	try
	{
		result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		
		Logger.log("Query getAMLPooilingList query : " + query + "\n params : " + params + "\n result : " + result.size(),"AMLPooling.jsp", "AMLPooling", null, Logger.INFO);	
	}
	catch(Throwable t)
	{
		Logger.log("Error in getAMLPooilingList", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL);
	}
	finally
	{
		query      = null;
		params     = null;
		paramTypes = null;
	}

	return result;
}

public String  getAuthToken(String groupId) 
{
	
	HashMap<String, String> resultHM = new HashMap<String, String>();
	String respResult="";
	APIHandler api = new APIHandler(groupId, "KCB_AUTHTOKEN");
	api.getIntegrationDetails(api.getGroupId(), api.getApiName());

	
	if("Y".equals(api.getIntgCallFlag()))
	{
		Logger.log("Inside getIntgCallFlag: "+  api.getIntgCallFlag(), "AMLPooling.java", "AMLPooling", null, Logger.INFO,groupId);
		
		api.setReqMethod("POST");	

		IntegrationsController intgCntrl = new IntegrationsController();

		HashMap<String,String> propMap = new HashMap<String,String>();

		String readTimeOut = "",connectionTimeOut = "",userName="",password="";			
		
		try
		{
			propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in TU_Integration getApiPropDetails()  ", "AMLPooling.java","AMLPooling", t, Logger.CRITICAL, api.getGroupId());
		}
		
		Logger.log("Inside propMap not null : " + propMap , "AMLPooling.java", "AMLPooling", null, Logger.INFO,api.getGroupId());
	
		if(null != propMap && propMap.size() > 0)
		{
			readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
			connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			userName = propMap.get("userName") == null ? "" : propMap.get("userName");
			password = propMap.get("password") == null ? "" : propMap.get("password");
		}
		else
		{
			Logger.log("FIBENEIntegration  Api  properties not found  ", "AMLPooling.java", "AMLPooling", null, Logger.INFO,api.getGroupId());
		}
		
		Logger.log("\n  readTimeOut "+ readTimeOut + "\n connectionTimeOut"+ connectionTimeOut, "AMLPooling.java", "AMLPooling", null, Logger.INFO,api.getGroupId());
		
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		String userCredentials = userName + ":" + password;
		String basicAuth = new String(base64.encodeString(userCredentials));
		
		HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
		reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
		reqPropertyMap.put("Authorization", "Basic "+ basicAuth);
		api.setReqPropertyMap(reqPropertyMap);	
		
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		ArrayList<String> reqData = new ArrayList<String>();
		int insertResult = 1;
		String res="";
		if(insertResult > 0)
		{
			if("N".equals(api.getStopFlag()))
			{
				Logger.log("After api.getStopFlag() :"+api.getStopFlag(), "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
				
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);	
			}
			
			if(res!=null &&  !"".equals(res))
			{
				try 
				{
					reqData.add(res);
					parsedResponse = trjsonp.readJSONRequestData(reqData);
					
					respResult=(String)parsedResponse.get("access_token");
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\n api : " + api.toString(), "AMLPooling.jsp", "AMLPooling", null, Logger.CRITICAL,groupId);	
				}
			}
					
		}
		else
		{
			Logger.log("KCB_AUTHTOKENIntegration Error in insert rib session data : "  + reqData , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
		}
	}
	else
	{
		Logger.log("KCB_AUTHTOKENIntegration  is stopped due to issues " + api.toString() , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
	}		
		
	return respResult;
}

private ArrayList<String> postAMLPooing(String groupId, ArrayList amlPoolData)
{
	//String groupId="KCB";
	String requestbody="",formattedSOAPResponse="", readTimeOut = "", connectionTimeOut = "",messageID="",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",channelCode="",channelName="",routeCode="",timeStamp="",serviceMode="",subscribeEvents="", callBackURL="";
	
	int insertResult = 0;
	int updateResult = 0;
	
	ArrayList<String> requestBodyData = new ArrayList<String>();
	
	Date date = new Date();  
	
	Timestamp ts1=new Timestamp(date.getTime());
	Long timestampVal=ts1.getTime();
	
	Logger.log("timestampVal :"+timestampVal, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
	
	String messageTimeStamp=timestampVal.toString().substring(0,12);
	
	APIHandler api = new APIHandler(groupId, "KCB_AML_POOLING");
	api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
	if("Y".equals(api.getIntgCallFlag()))
	{
		api.setReqMethod("POST");
		
		//specific for IMPS
		api.setPostQueryParamFlag(false);
		
		HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
		
		try
		{
			propMap = intgCntrl.getApiPropDetails(groupId,"KCB_AML_POOLING");
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in GMTInsertTransaction   ", "AMLPooling.jsp","AMLPooling", t, Logger.CRITICAL, groupId);
		}
		
		if(null != propMap && propMap.size() > 0)
		{
			featureCode =  propMap.get("featureCode") == null ? "" :  propMap.get("featureCode");
			featureName =  propMap.get("featureName") == null ? "" :  propMap.get("featureName");
			serviceCode =  propMap.get("serviceCode") == null ? "" :  propMap.get("serviceCode");
			serviceName = propMap.get("serviceName") == null ? "" :  propMap.get("serviceName");
			serviceSubCategory = propMap.get("serviceSubCategory") == null ? "" :  propMap.get("serviceSubCategory");
			minorServiceVersion = propMap.get("minorServiceVersion") == null ? "" :  propMap.get("minorServiceVersion");
			channelCode = propMap.get("channelCode") == null ? "" :  propMap.get("channelCode");
			channelName = propMap.get("channelName") == null ? "" :  propMap.get("channelName");
			routeCode = propMap.get("routeCode") == null ? "" :  propMap.get("routeCode");
			serviceMode = propMap.get("serviceMode") == null ? "" :  propMap.get("serviceMode");
			subscribeEvents = propMap.get("subscribeEvents") == null ? "" :  propMap.get("subscribeEvents");
			callBackURL = propMap.get("callBackURL") == null ? "" :  propMap.get("callBackURL");
			readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
			connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
		}
		else
		{
			Logger.log(" Api  properties not found  GMTInsertTransaction : " , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
		}
		
		
		reqPropertyMap.put("Content-Type", "application/json");
		reqPropertyMap.put("accept", "application/json");
		reqPropertyMap.put("Authorization", "Bearer "+(String)amlPoolData.get(4));//passing token value
		api.setReqPropertyMap(reqPropertyMap);
		
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
		messageID=messageTimeStamp;
		timeStamp=messageTimeStamp;
		
		ArrayList<String> reqValueList = new ArrayList<String>();	
		
		reqValueList.add(messageID); // messageTimeStamp 0
		reqValueList.add(featureCode); //featureCode  1
		reqValueList.add(featureName); //featureName 2
		reqValueList.add(serviceCode); //serviceCode 3
		reqValueList.add(serviceName); //serviceName 4
		reqValueList.add(serviceSubCategory); //serviceSubCategory 5
		reqValueList.add(minorServiceVersion); //minorServiceVersion 6
		reqValueList.add(channelCode); //channelCode 7
		reqValueList.add(channelName); //channelName 8
		reqValueList.add(routeCode); //routeCode 9
		reqValueList.add(timeStamp); //timeStamp 10
		reqValueList.add(serviceMode); //serviceMode 11
		reqValueList.add(subscribeEvents); //subscribeEvents 12
		reqValueList.add(callBackURL); //callBackURL 13
		reqValueList.add((String)amlPoolData.get(3)); //alertId 14
		
		
		api.setReqValueList(reqValueList);	
				
		String res = "";

		api.setRequestBodyData();
		
		requestbody=api.getRequestBody();
		
		Logger.log("requestbody :" + requestbody+":", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
		
		if(!requestbody.equals(""))
		{			
			requestBodyData.add((String)amlPoolData.get(0));//groupId
			requestBodyData.add((String)amlPoolData.get(1));//loginId
			requestBodyData.add(requestbody);//request
			requestBodyData.add("");//response
			requestBodyData.add((String)amlPoolData.get(3));//alertID
			requestBodyData.add("");//alertMessage
			requestBodyData.add("");//screeningStep
			requestBodyData.add("");//screeningStatus
			requestBodyData.add("");//screeningFinding
			requestBodyData.add("");//statusDescription
			requestBodyData.add((String)amlPoolData.get(2));//rgtn
			requestBodyData.add("ADMIN");//createdBy
			
			insertResult = addAMLRequestData(requestBodyData);
			
			Logger.log("insertResult :" + insertResult+":", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
		}
		
		if("N".equals(api.getStopFlag()))
		{
			api.setReqValueList(reqValueList);
			
			res = api.executeApi();
			
			Logger.log("res : " + res , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
						
			formattedSOAPResponse = res;
			//Logger.log("Output String :"+formattedSOAPResponse, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("Daemon is stopped : " + api.toString() , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);	
		}
		
	}
	else
	{
		Logger.log("Integartion is stopped due to issues " + api.toString() , "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
	}
	
	ArrayList<String> reqresp=new ArrayList<String>();
	reqresp.add(""+insertResult);
	reqresp.add(formattedSOAPResponse);
	return reqresp;
}

public int addAMLRequestData(ArrayList amlInfo)
{     
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer insQry				= new StringBuffer();
	int insertResult				= -1;

	try
	{
			insQry.append(" INSERT INTO KcbAMLPooling (");
			insQry.append("		GroupId,			");//0
			insQry.append("		loginId,			");//1
			insQry.append("		request,			");//2
			insQry.append("		response,			");//3
			insQry.append("		alertID,			");//4
			insQry.append("		alertMessage,		");//5
			insQry.append("		screeningStep,		");//6
			insQry.append("		screeningStatus,	");//7
			insQry.append("		screeningFinding,	");//8
			insQry.append("		statusDescription,	");//9
			insQry.append("		rgtn,				");//10
			insQry.append("		createdBy,			");//11		
			insQry.append("		createdDate) VALUES (	");
			
			insQry.append("		?, ?, ? , ?, ?, ?, ?,?, ?,?, ?, ? , GETDATE())  ");

			params.add((String)amlInfo.get(0));//groupId
			paramTypes.add(0);
			params.add((String)amlInfo.get(1));//loginId
			paramTypes.add(0);
			params.add((String)amlInfo.get(2));//request
			paramTypes.add(0);
			params.add((String)amlInfo.get(3));//response
			paramTypes.add(0);
			params.add((String)amlInfo.get(4));//alertID
			paramTypes.add(0);
			params.add((String)amlInfo.get(5));//alertMessage
			paramTypes.add(0);
			params.add((String)amlInfo.get(6));//screeningStep
			paramTypes.add(0);
			params.add((String)amlInfo.get(7));//screeningStatus
			paramTypes.add(0);
			params.add((String)amlInfo.get(8));//screeningFinding
			paramTypes.add(0);
			params.add((String)amlInfo.get(9));//statusDescription
			paramTypes.add(0);
			params.add((String)amlInfo.get(10));//rgtn
			paramTypes.add(0);				
			params.add((String)amlInfo.get(11));//createdBy
			paramTypes.add(0);
	
			try 
			{
				if("ORACLE".equals(repository.getDatabaseType((String)amlInfo.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)amlInfo.get(0), new String [] { "AMLPOOLINGID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)amlInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addAMLRequestData", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL);
				insertResult = -1;
			}
			finally
			{
				insQry	   = null;
				params     = null;
				paramTypes = null;	
			}
	}
	catch(Throwable t)
	{
		Logger.log("Error in addAMLRequestData", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL);
		insertResult = -1;
	}
	finally
	{
		insQry	   = null;
		params     = null;
		paramTypes = null;
	}

	return insertResult;
}

public int updateResponseBody(ArrayList updateRespBodyList)
{ 
	ArrayList<Object> params					= new ArrayList<Object>();
	ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
	StringBuffer updQry		                    = new StringBuffer();	
	int updateResult 							= -1;
	
	try
	{	
		updQry.append(" UPDATE KcbAMLPooling SET			");
		updQry.append("		response			= 	?,		");		
		updQry.append("		screeningFinding	= 	?,		");	
		updQry.append("		screeningStatus		= 	?,		");	
		updQry.append("		screeningStep		= 	?,		");	
		updQry.append("		statusDescription	= 	?,		");			
		updQry.append("		alertMessage		= 	?,		");			
		updQry.append("		updatedDate		= 	GETDATE()	");				
		updQry.append("	WHERE 								");
		updQry.append("		groupId			= ?				");	
		updQry.append("	AND	amlPoolingId	= ?				");
		
		
		params.add((String)updateRespBodyList.get(1));//response
		paramTypes.add(0);
		
		params.add((String)updateRespBodyList.get(3));//screeningFinding
		paramTypes.add(0);
		
		params.add((String)updateRespBodyList.get(4));//screeningStatus
		paramTypes.add(0);
		
		params.add((String)updateRespBodyList.get(5));//screeningStep
		paramTypes.add(0);
		
		params.add((String)updateRespBodyList.get(6));//statusDescription
		paramTypes.add(0);
		
		params.add((String)updateRespBodyList.get(7));//alertMessage
		paramTypes.add(0);
		
		params.add((String)updateRespBodyList.get(0));//groupId
		paramTypes.add(0);
		
		params.add((String)updateRespBodyList.get(2));//amlPoolingId
		paramTypes.add(0);	
		
		updateResult = repository.executeQuery(updQry, params, paramTypes, (String)updateRespBodyList.get(0));
		
		Logger.log(" update query updateResponseBody "+updQry+"\n params "+params, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO);
	}
	catch(Throwable t)
	{
		Logger.log("Error in updateResponseBody update", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL);
		updateResult = -1;
	}
	finally
	{
		updQry	   = null;
		params     = null;
		paramTypes = null;
	}		
	return updateResult;
}

public int updateAttemptsCount(String groupId,String loginId,String alertId,String rgtn,String attempts,String isClosed)
{ 
	ArrayList<Object> params					= new ArrayList<Object>();
	ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
	StringBuffer updQry		                    = new StringBuffer();	
	int updateResult 							= -1;
	
	try
	{	
		updQry.append(" UPDATE KcbAMLPoolingRepush SET			");
		updQry.append("		attempts			= 	? ,			");
		updQry.append("		isClosed			= 	? ,			");
		updQry.append("		updatedBy			= 	'-7',	");
		updQry.append("		updatedDate		= 	GETDATE()	");				
		updQry.append("	WHERE 								");
		updQry.append("		groupId	= ?						");	
		updQry.append("	AND	loginId	= ?						");
		updQry.append("	AND	alertId	= ?						");
		updQry.append("	AND	rgtn	= ?						");
		
		int count = (Integer.parseInt(attempts) + 1);
		
		params.add(""+count);//attempts
		paramTypes.add(0);
		
		params.add(isClosed);//isClosed
		paramTypes.add(0);
		
		params.add(groupId);//groupId
		paramTypes.add(0);
		
		params.add(loginId);//loginId
		paramTypes.add(0);
		
		params.add(alertId);//alertId
		paramTypes.add(0);
		
		params.add(rgtn);//rgtn
		paramTypes.add(0);
		
		updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		
		Logger.log(" update query updateAttemptsCount :\n"+updQry+"\n params "+params, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO);
	}
	catch(Throwable t)
	{
		Logger.log("Error in updateAttemptsCount update", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL);
		updateResult = -1;
	}
	finally
	{
		updQry	   = null;
		params     = null;
		paramTypes = null;
	}		
	return updateResult;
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "AMLPooling.java", "AMLPooling", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}

public void processAMLPooling()
{
	String groupId = "KCB";
	ArrayList daemonResult = new ArrayList();
	String daemonStatus = "0", daemonIsActive = "N";
	try
	{
		daemonResult = checkDaemonStatus(groupId, "KCB_AML_POOLING_DAEMON");
	}
	catch(Exception e)
	{
		Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "AMLPooling.java", "AMLPooling", e, Logger.CRITICAL, groupId);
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
	
	if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
	{
		ArrayList AMCPoolList = new ArrayList();
		ArrayList amlPoolData = new ArrayList();
		ArrayList apiResponse = new ArrayList();
		ArrayList updateRespBodyList = new ArrayList();
		ArrayList<String> reqData = new ArrayList<String>();
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

		String alertId = "", rgtn = "", loginId = "", attempts = "", isClosed = "", apiResponseBody = "", screeningFinding = "", screeningStatus = "", screeningStep = "", alertMessage = "", statusDescription = "", responsePayload = "", header = "";

		int updateResult = 0;

		try
		{
			authToken = getAuthToken(groupId);
			
			AMCPoolList = getAMLPooilingList(groupId);
			
			if (AMCPoolList != null && AMCPoolList.size() > 0)
			{
				for (int i = 0; i < AMCPoolList.size(); i++)
				{			
					String[] amcPoolListTemp = (String[]) AMCPoolList.get(i);
					
					alertId = amcPoolListTemp[0];
					rgtn = amcPoolListTemp[1];
					attempts = amcPoolListTemp[2];
					isClosed = amcPoolListTemp[3];
					loginId = amcPoolListTemp[4];
					
					Logger.log("alertId:" + alertId + "rgtn:" + rgtn + "attempts:" + attempts +"isClosed:"+isClosed,"AMLPooling.jsp", "AMLPooling", null, Logger.INFO);
						
				
				amlPoolData = new ArrayList();
				amlPoolData.add(groupId);//0
				amlPoolData.add(loginId);//1
				amlPoolData.add(rgtn);//2
				amlPoolData.add(alertId);//3
				amlPoolData.add(authToken);//4
				
				if(!authToken.equals(""))
				{
					apiResponse = postAMLPooing(groupId,amlPoolData);
					
					if(apiResponse != null && apiResponse.size() > 0)
					{
						apiResponseBody = (String)apiResponse.get(1);
						Logger.log("apiResponseBody:" + apiResponseBody,"AMLPooling.jsp", "AMLPooling", null, Logger.INFO);
						
						if(apiResponseBody!=null &&  !"".equals(apiResponseBody))
						{
							try 
							{
								reqData = new ArrayList<String>();
								reqData.add(apiResponseBody);
								parsedResponse = trjsonp.readJSONRequestData(reqData);
								
								responsePayload =(String)parsedResponse.get("responsePayload");
								header =(String)parsedResponse.get("header");
								
								
								Logger.log("responsePayload:" + responsePayload+":header:"+header,"AMLPooling.jsp", "AMLPooling", null, Logger.INFO);
								reqData = new ArrayList<String>();
								reqData.add(responsePayload);
								parsedResponse = trjsonp.readJSONRequestData(reqData);
								Logger.log("parsedResponse:" + parsedResponse,"AMLPooling.jsp", "AMLPooling", null, Logger.INFO);
								
								screeningFinding =(String)parsedResponse.get("screeningFinding");
								screeningStatus =(String)parsedResponse.get("screeningStatus");
								screeningStep =(String)parsedResponse.get("screeningStep");
								alertMessage =(String)parsedResponse.get("alertMessage");
								
								Logger.log("screeningFinding:"+screeningFinding+"\n screeningStatus:"+screeningStatus+"\n screeningStep:"+screeningStep+"\n statusDescription:"+statusDescription+"\n alertMessage:"+alertMessage,"AMLPooling.jsp", "AMLPooling", null, Logger.INFO);
								
								reqData = new ArrayList<String>();
								reqData.add(header);
								parsedResponse = trjsonp.readJSONRequestData(reqData);
								
								statusDescription =(String)parsedResponse.get("statusDescription");
								
								Logger.log("statusDescription:" + statusDescription,"AMLPooling.jsp", "AMLPooling", null, Logger.INFO);
								
								
								updateRespBodyList.add(groupId);//response
								updateRespBodyList.add(apiResponseBody);//response
								updateRespBodyList.add((String)apiResponse.get(0));//insertResultId
								updateRespBodyList.add(screeningFinding);
								updateRespBodyList.add(screeningStatus);
								updateRespBodyList.add(screeningStep);
								updateRespBodyList.add(statusDescription);
								updateRespBodyList.add(alertMessage);
								
								updateResult = updateResponseBody(updateRespBodyList);
									
								Logger.log("updateResult :" + updateResult+":", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
							} 
							catch (Exception e) 
							{
								Logger.log("Error in updating response " + apiResponseBody, "AMLPooling.jsp", "AMLPooling", null, Logger.CRITICAL,groupId);
							}
							
							if(screeningStatus.trim().equalsIgnoreCase("Open"))
							{						
								int updateSttus = -1;
								if("4".equals(attempts))
									updateSttus=updateAttemptsCount(groupId,loginId,alertId,rgtn,attempts,"Y");
								else
									updateSttus=updateAttemptsCount(groupId,loginId,alertId,rgtn,attempts,"N");
								
								if(updateSttus!=-1 && "4".equals(attempts))
								{
									int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","301");
								}
								
								Logger.log("updateSttus :" + updateSttus+":", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
							}
							else if(screeningStatus.trim().equalsIgnoreCase("Closed"))
							{	
								ArrayList<String> txnInfo = new ArrayList<String>();				
								ArrayList<String[]> txnData = new ArrayList<String[]>();
								txnInfo.add(groupId);	//Group Id
								txnInfo.add(rgtn);	//Group Id
								try
								{
									txnData = getKcbRecord(txnInfo);
									
									if(txnData != null && txnData.size() > 0)
									{
						
										for(int x = 0; x < txnData.size(); x++)
										{
										String [] temp	= (String [])txnData.get(x);

										String decAccNo				= temp[0] == null ? "" : temp[0];
										String debitAmount 			= temp[1] == null ? "" : temp[1];
										String debitRef 			= temp[2] == null ? "" : temp[2];
										String creAccNo				= temp[3] == null ? "" : temp[3];
										String ordBank				= temp[4] == null ? "" : temp[4];	
										String debitCurr			= temp[5] == null ? "" : temp[5];	
										String creditCurr			= temp[6] == null ? "" : temp[6];	
										String dateTime				= temp[7] == null ? "" : temp[7];	
										String creAmt				= temp[8] == null ? "" : temp[8];	
										String recvBankName			= temp[9] == null ? "" : temp[9];	
										String userFullName			= temp[10] == null ? "" : temp[10];	
										String recAccHolName		= temp[11] == null ? "" : temp[11];	
										String sendLoginId			= temp[12] == null ? "" : temp[12];
										String rgtnVal				= temp[13] == null ? "" : temp[13];
										String debitCountry			= temp[14] == null ? "" : temp[14];
										String recvCountry			= temp[15] == null ? "" : temp[15];
										String recvIdType			= temp[16] == null ? "" : temp[16];
										String recvIdValue			= temp[17] == null ? "" : temp[17];
										String sendIdType			= temp[18] == null ? "" : temp[18];
										String sendIdValue			= temp[19] == null ? "" : temp[19];
										String relationship			= temp[20] == null ? "" : temp[20];
										String occupationName		= temp[21] == null ? "" : temp[21];
										String sendIdIssuer			= temp[22] == null ? "" : temp[22];
										String sendIdExpDate		= temp[23] == null ? "" : temp[23];
										String dob					= temp[24] == null ? "" : temp[24];
										String purposeDesc			= temp[25] == null ? "" : temp[25];
										String loginIdVal			= temp[26] == null ? "" : temp[26];
										
										ArrayList<String> postData=new ArrayList<String>();
										postData.add(debitAmount);  	//0
										postData.add(rgtnVal);			//1
										postData.add(ordBank);			//2
										postData.add(debitCurr);		//3
										postData.add(creditCurr);		//4
										postData.add(dateTime);			//5
										postData.add(creAmt);			//6
										postData.add(recvBankName);		//7	
										postData.add(userFullName);		//8
										postData.add(recAccHolName);	//9	
										postData.add(decAccNo);			//10
										postData.add(creAccNo);			//11
										
										try
										{
												
												
											
												ArrayList<String> getPostFundTransferResponse=(ArrayList<String>)postFundTransfer(postData);
												Logger.log(" getPostFundTransferResponse :" + getPostFundTransferResponse, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
												
												if(getPostFundTransferResponse.size()>0)
												{
													trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
													String responseValue=(String)getPostFundTransferResponse.get(1);
													if(responseValue.contains("transactionInfo"))
													{
														try
														{
															ArrayList<String> ReqData = new ArrayList<String>();
															ReqData.add(responseValue);
															Map responseHm = trjsonp.readJSONRequestData(ReqData);
															
															
															String headers = (String)responseHm.get("header");
															Logger.log("header :"+headers, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															ArrayList<String> headerData = new ArrayList<String>();
															headerData.add(headers);
															Map headerResponseHm = trjsonp.readJSONRequestData(headerData);
															
															String statusDescriptions=(String)headerResponseHm.get("statusDescription");
															Logger.log("statusDescriptions :"+statusDescriptions, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															
															String responsePayloads		= (String)responseHm.get("responsePayload");
															Logger.log("responsePayloads :"+responsePayloads, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															
															ArrayList<String> ReqData1 = new ArrayList<String>();
															ReqData1.add(responsePayloads);
															Map responseHm1 = trjsonp.readJSONRequestData(ReqData1);
															String transactionInfo = (String)responseHm1.get("transactionInfo");
															Logger.log("transactionInfo :"+transactionInfo, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															
															ArrayList<String> ReqData2 = new ArrayList<String>();
															ReqData2.add(transactionInfo);
															Map responseHm2 = trjsonp.readJSONRequestData(ReqData2);
															String transactionID=(String)responseHm2.get("transactionID");
															String convertRule=(String)responseHm2.get("convertRule");
															String currentBalance=(String)responseHm2.get("currentBalance");
															String availableBalance=(String)responseHm2.get("availableBalance");
															String beneficiaryName=(String)responseHm2.get("beneficiaryName");		
															Logger.log("transactionID  :"+transactionID+" convertRule  :"+convertRule+" currentBalance  :"+currentBalance+" availableBalance  :"+availableBalance+" beneficiaryName  :"+beneficiaryName, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															
															ArrayList<String> KcbFundTransferData = new ArrayList<String>();
															int KcbFundTransferDataInsertId				= -1;

															KcbFundTransferData.add(groupId);									//0
															KcbFundTransferData.add(sendLoginId);							//1
															KcbFundTransferData.add(getPostFundTransferResponse.get(0));	//2
															KcbFundTransferData.add(getPostFundTransferResponse.get(1));	//3
															KcbFundTransferData.add(transactionID);							//4
															KcbFundTransferData.add(convertRule);							//5
															KcbFundTransferData.add(currentBalance);						//6
															KcbFundTransferData.add(availableBalance);						//7
															KcbFundTransferData.add(beneficiaryName);						//8
															KcbFundTransferData.add(statusDescriptions);         			//9
															KcbFundTransferData.add(rgtn);         							//10
															
															try
															{
																KcbFundTransferDataInsertId = insertFundTransferData(KcbFundTransferData);
															}
															catch(Throwable t)
															{
																KcbFundTransferDataInsertId = -1;
																Logger.log(" Error in calling insertFundTransferData : ", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL,groupId);
															}

															if(KcbFundTransferDataInsertId != -1 )
															{
																Logger.log(" insertFundTransferData Record inserted Successfully ", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
																int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","203");
																Logger.log("updateStatus : "+updateStatus, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															
																if(updateStatus!=-1)
																{
																				
																	EventHandler eh = new EventHandler();
																	eh.setGroupId(groupId);
																	eh.setLoginId(sendLoginId);
																	eh.setRgtn(rgtn);
																	eh.setEventName("FUNDS_DELIVERED");
																	eh.raiseEvent();		
																}
																
																int updateSttus = updateAttemptsCount(groupId,loginId,alertId,rgtn,attempts,"Y");
															
															}
															else
															{
																Logger.log(" Fail to insert insertFundTransferData Record ", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															}
															
														}
														catch (Exception e)
														{
															Logger.log("Error in parsing insertFundTransferData Response : ", "AMLPooling.jsp", "AMLPooling", e, Logger.CRITICAL,groupId);
														}
														
													}
													else if(responseValue.contains("Failure") && !responseValue.contains("System unavailable"))
													{
														
														try
														{
															ArrayList<String> ReqData = new ArrayList<String>();
															ReqData.add(responseValue);
															Map responseHm = trjsonp.readJSONRequestData(ReqData);
															
															
															String headers = (String)responseHm.get("header");
															Logger.log("headers :"+headers, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															ArrayList<String> headerData = new ArrayList<String>();
															headerData.add(headers);
															Map headerResponseHm = trjsonp.readJSONRequestData(headerData);
															
															String statusDescriptions=(String)headerResponseHm.get("statusDescription");
															Logger.log("statusDescriptions :"+statusDescriptions, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															
															ArrayList<String> KcbFundTransferData = new ArrayList<String>();
															int KcbFundTransferDataInsertId				= -1;

															KcbFundTransferData.add(groupId);									//0
															KcbFundTransferData.add(sendLoginId);							//1
															KcbFundTransferData.add(getPostFundTransferResponse.get(0));	//2
															KcbFundTransferData.add(getPostFundTransferResponse.get(1));	//3
															KcbFundTransferData.add("");									//4
															KcbFundTransferData.add("");									//5
															KcbFundTransferData.add("");									//6
															KcbFundTransferData.add("");									//7
															KcbFundTransferData.add("");									//8
															KcbFundTransferData.add(statusDescriptions);         			//9
															KcbFundTransferData.add(rgtn);         							//10
															

															try
															{
																KcbFundTransferDataInsertId = insertFundTransferData(KcbFundTransferData);
															}
															catch(Throwable t)
															{
																KcbFundTransferDataInsertId = -1;
																Logger.log(" Error in calling insertFundTransferData : ", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL,groupId);
															}

															if(KcbFundTransferDataInsertId != -1 )
															{
																Logger.log(" insertFundTransferData Record inserted Successfully ", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
																int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","204");
																Logger.log("updateStatus : "+updateStatus, "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															
																if(updateStatus!=-1)
																{
																				
																	EventHandler eh = new EventHandler();
																	eh.setGroupId(groupId);
																	eh.setLoginId(sendLoginId);
																	eh.setRgtn(rgtn);
																	eh.setEventName("FUNDS_NOT_DELIVERED");
																	eh.raiseEvent();		
																}
																
																int updateSttus = updateAttemptsCount(groupId,loginId,alertId,rgtn,attempts,"Y");
															
															}
															else
															{
																Logger.log(" Fail to insert insertFundTransferData Record ", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
															}
															
														}
														catch (Exception e)
														{
															Logger.log("Error in parsing insertFundTransferData Response : ", "AMLPooling.jsp", "AMLPooling", e, Logger.CRITICAL,groupId);
														}
													}
											}
										}
										catch (Exception e)
										{
											Logger.log(" Error Inner : " + e, "AMLPooling.jsp", "AMLPooling", null, Logger.CRITICAL,groupId);
										}
									}
								}
							}
							catch (Exception e)
							{
								Logger.log(" Error Inner : " + e, "AMLPooling.jsp", "AMLPooling", null, Logger.CRITICAL,groupId);
							}
						}
					}
				}
				}
			}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error While calling getAMLPooilingList", "AMLPooling.jsp", "AMLPooling", t, Logger.CRITICAL);
		}
	}
	else
	{
		Logger.log(" Daemon Stop ", "AMLPooling.jsp", "AMLPooling", null, Logger.INFO,groupId);
	}
}

}
