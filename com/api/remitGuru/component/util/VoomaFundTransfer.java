package com.api.remitGuru.component.util;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.IntegrationsController;

public class VoomaFundTransfer {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String authtoken="";
	public ArrayList<String[]> getKcbRecord(ArrayList<String> txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList<String[]> result				= new ArrayList<String[]>();	

		try
		{
	 		selectQry.append("	SELECT 											");
			selectQry.append("		b.accountNo as debitAccountNumber,        ");//0
			selectQry.append("		a.sendAmount as debitAmount,              ");//1
			selectQry.append("		a.txnRefNo as debitReference,             ");//2
			selectQry.append("		a.recvAccNumber as creditAccountNumber,   ");//3
			selectQry.append("		b.bankName as orderingBank,            	");//4
			selectQry.append("		a.sendCurrencyCode as debitCurrency,      ");//5
			selectQry.append("		a.recvCurrencyCode as creditCurrency,     ");//6
			selectQry.append("		a.bookingDate as dateTime,               	");//7
			selectQry.append("		a.recvAmount as creditAmount,             ");//8
			selectQry.append("		a.recvBankName as beneficiaryName,        ");//9
			selectQry.append("		b.accountHolder as userFullName,          ");//10
			selectQry.append("		a.recvAccHolderName,               			");//11
			selectQry.append("		a.sendLoginId,               				");//12
			selectQry.append("		a.rgtn,			               				");//13
			selectQry.append("		e.mobile,			               			");//14
			selectQry.append("		a.recvMobileNo		               			");//15
			selectQry.append("	FROM Transactions a left join VoomaFundTransferInfo d on a.rgtn=d.rgtn,");
			selectQry.append("	TxnAchDtls b,						");
			selectQry.append("	transactionstatusdetails c,			");
			selectQry.append("	sender e							");
			selectQry.append("	WHERE                       		");
			selectQry.append("		a.rgtn = b.rgtn      			");
			selectQry.append("		and a.rgtn = c.rgtn      		");
			selectQry.append("		and a.senduserid = e.userid 	");
			selectQry.append("		and d.rgtn is null      		");
			selectQry.append("		and c.statusCode='202'    		");
			selectQry.append("		and a.receiveModeCode='VOOMA'	");
			selectQry.append("	AND a.sendGroupId = ?       		");//0
			
			
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			
			selectQry.append("	ORDER BY a.bookingDate DESC		");

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnInfo.get(0));
				RGUtil.decryptRowData(result, 0,3,10,11,14,15);
				Logger.log("voomaFundTransferAction selectQry " + selectQry + "\n params : " + params + "\n result : " + result, "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO,(String)txnInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Inside getKcbRecord inner : " + t, "voomaFundTransferAction.jsp", "voomaFundTransferAction", t, Logger.CRITICAL,(String)txnInfo.get(0));	
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getKcbRecord : " + t, "voomaFundTransferAction.jsp", "voomaFundTransferAction", t, Logger.CRITICAL,(String)txnInfo.get(0));			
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
			insQry.append(" INSERT INTO VoomaFundTransferInfo( 	");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		request,							");	//2
			insQry.append("		response,							");	//3
			insQry.append("		transactionID,						");	//4
			insQry.append("		statusMessage,						");	//5
			insQry.append("		statusDescription,					");	//6
			insQry.append("		rgtn,								");	//7
			insQry.append("		createdDate, createdBy ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , GETDATE(), '-7') ");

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
			
			
			
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)RFXList.get(0));

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO,(String)RFXList.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in voomaFundTransferActionInfo Inner : ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", t, Logger.CRITICAL,(String)RFXList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in voomaFundTransferActionInfo : ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", t, Logger.CRITICAL,(String)RFXList.get(0));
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
			Logger.log("Error in checkDaemonStatus", "getKCBEXRate.java", "KCBCurrencyExRate", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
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

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO, groupid);
			}
			catch (Throwable t)
			{
				Logger.log("Error in voomaFundTransferActionInfo Inner : ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in voomaFundTransferActionInfo : ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", t, Logger.CRITICAL, groupid);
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

	public String  getAuthToken(String groupid) 
	{
	
		HashMap<String, String> resultHM = new HashMap<String, String>();
		String respResult="";
		APIHandler api = new APIHandler(groupid, "KCB_AUTHTOKEN");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			Logger.log("Inside getIntgCallFlag: "+  api.getIntgCallFlag(), "VoomaFundTransfer.java", "KCB_AUTH_TOKEN_Integrations", null, Logger.INFO,groupid);
			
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
				Logger.log( "4003 Error in TU_Integration getApiPropDetails()  ", "VoomaFundTransfer.java","VoomaFundTransfer", t, Logger.CRITICAL, groupid);
			}
			
			Logger.log("Inside propMap not null : " + propMap , "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupid);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				userName = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("FIBENEIntegration  Api  properties not found  ", "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupid);
			}
			
			Logger.log("\n  readTimeOut "+ readTimeOut + "\n connectionTimeOut"+ connectionTimeOut, "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupid);
			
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
					Logger.log("After api.getStopFlag() :"+api.getStopFlag(), "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupid);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupid);	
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
						Logger.log("Error in reading response " + res + "\n api : " + api.toString(), "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.CRITICAL,groupid);	
					}
				}
						
			}
			else
			{
				Logger.log("KCB_AUTHTOKENIntegration Error in insert rib session data : "  + reqData , "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupid);
			}
		}
		else
		{
			Logger.log("KCB_AUTHTOKENIntegration  is stopped due to issues " + api.toString() , "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupid);
		}		
		
		
		return respResult;
	}

		private ArrayList<String> postFundTransfer(ArrayList<String> fundTransferData)
		{
			String groupId="KCB";
			String requestbody="",formattedSOAPResponse="";
			
			Date date = new Date();  
			
	        Timestamp ts1=new Timestamp(date.getTime());
			Long timestampVal=ts1.getTime();
			Logger.log("timestampVal :"+timestampVal, "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupId);
			String messageTimeStamp=timestampVal.toString().substring(0,12);
			
			APIHandler api = new APIHandler(groupId, "VOOMA_FUND_TRANSFER");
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
					propMap = intgCntrl.getApiPropDetails(groupId,"VOOMA_FUND_TRANSFER");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in GMTInsertTransaction   ", "VoomaFundTransfer.java","VoomaFundTransfer", t, Logger.CRITICAL, groupId);
				}
				
				String readTimeOut = "", connectionTimeOut = "",messageID="",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",channelCode="",channelName="",routeCode="",timeStamp="",serviceMode="",subscribeEvents="",callBackURL="";
				String keyOwner="",transactionType="",initiatorIdentifierType="",initiatorIdentifier="",initiatorSecurityCredentials="",initiatorShortCode="",receiverIdentifierType="",transactionNarration="";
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
					transactionType = propMap.get("transactionType") == null ? "" :  propMap.get("transactionType");
					keyOwner = propMap.get("keyOwner") == null ? "" :  propMap.get("keyOwner");
					initiatorIdentifierType = propMap.get("initiatorIdentifierType") == null ? "" :  propMap.get("initiatorIdentifierType");
					initiatorIdentifier = propMap.get("initiatorIdentifier") == null ? "" :  propMap.get("initiatorIdentifier");
					initiatorShortCode = propMap.get("initiatorShortCode") == null ? "" :  propMap.get("initiatorShortCode");
					receiverIdentifierType = propMap.get("receiverIdentifierType") == null ? "" :  propMap.get("receiverIdentifierType");
					transactionNarration = propMap.get("transactionNarration") == null ? "" :  propMap.get("transactionNarration");
					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api  properties not found  GMTInsertTransaction : " , "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupId);
				}
				
				
				reqPropertyMap.put("Content-Type", "application/json");
				reqPropertyMap.put("accept", "application/json");
				reqPropertyMap.put("Authorization", "Bearer "+authtoken);
				api.setReqPropertyMap(reqPropertyMap);
				
				api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
				api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				com.api.remitGuru.component.util.RGUtil rgUtil = new com.api.remitGuru.component.util.RGUtil();
				String randomno=""+rgUtil.generateOtp(2);
				messageID=randomno+""+messageTimeStamp;
				timeStamp=messageTimeStamp;
				initiatorSecurityCredentials="jH/U+kcMAYybyz76d3MNBHpTOhNreCtMf8uHFpgEklN6Axc90tWE50rytt2IVs5u3cLwOdq9PGuhTbHtPcguf1gDB+tN8MytGxpJziEYB2uSY1x149zSCTXItKCKJACU3qeK5qohcmHqDccA/CBMx6aGU+X7yEMRmV+kebvc7ZW+q4teYoDqzL6PaZWLLm/hMAU42/7j2Xu9oUC0uj14SlQzv1hOQoqnIileV2tipCejj63Kr6P8ZFtPNvJfz9uZUmbpBaaETwsUpCniMTnCur0FMkghdR6WDL1cJhyS8y4qs+0RG1/H6y5sUbih1/mt3+X02VqrGpa1ahxwVHV0OC/38ae6lFQIeh4xg9X6hgR/7ZnIrOvpNjEVq2wfyDDJZ+Zp28843Telch2Adl1h2+3Rwvf4bo/urdXXFZ2F+Ug6+BvXmsDN3QJjubgQ9Dd48g/Hs0L8Ieg8tjoLtwEpc//DO8beV4OmYB5cLSh4bPOuP7+8XCNV6BmGbZ31vDEAamfCHGB7xsqwrLhOL8A6PByqfdI5La6ZYztwutVfkuWhpmCdwHdWkPDIAT/GMCf2qQUQBCrUGqq/0iL0cioCU4mND3A5jT8l3B/oqW3qAYevW/NMOSEIgbIN1zVBK0f3ob1IjssvX2VQjQPoQTd0tvqcbx8yiNjEFBXghOXYo6U=";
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
						reqValueList.add(fundTransferData.get(1)); //currency 14
						reqValueList.add(transactionType); //transactionType 15
						reqValueList.add(keyOwner); //keyOwner 16
						reqValueList.add(initiatorIdentifierType); //initiatorIdentifierType 17
						reqValueList.add(initiatorIdentifier); //initiatorIdentifier 18
						reqValueList.add(initiatorSecurityCredentials); //initiatorSecurityCredentials 19
						reqValueList.add(initiatorShortCode); //initiatorShortCode 20
						reqValueList.add(receiverIdentifierType); //receiverIdentifierType 21
						reqValueList.add(fundTransferData.get(11)); //receiverIdentifier 22
						reqValueList.add(fundTransferData.get(6)); //amount 23
						reqValueList.add(fundTransferData.get(4)); //currency 24
						reqValueList.add(fundTransferData.get(7)); //customerName 25
						reqValueList.add(fundTransferData.get(13)); //customerMSISDN 26
						reqValueList.add(transactionNarration); //transactionNarration 27
						
						api.setReqValueList(reqValueList);	
						
						Logger.log("getIntegrationDetails() :" + api.toString()+":", "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupId);
						
						String res = "";

						api.setRequestBodyData();
						
						requestbody=api.getRequestBody();
						
						Logger.log("requestbody :" + requestbody+":", "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupId);
						
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
							
							Logger.log("res : " + res , "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupId);
							
							
							formattedSOAPResponse = res;
							Logger.log("Output String :"+formattedSOAPResponse, "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupId);
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupId);	
						}
				
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "VoomaFundTransfer.java", "VoomaFundTransfer", null, Logger.INFO,groupId);
			}
			
			ArrayList<String> reqresp=new ArrayList<String>();
			reqresp.add(requestbody);
			reqresp.add(formattedSOAPResponse);
			return reqresp;
		}
		
		public void processVoomaFundTransferDaemon()
		{
			String groupId="KCB";
			ArrayList daemonResult = new ArrayList();
			String daemonStatus = "0", daemonIsActive = "N";
			try
			{
				daemonResult = checkDaemonStatus(groupId, "VOOMA_FUND_TRANSFER_DAEMON");
			}
			catch(Exception e)
			{
				Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "voomaFundTransferAction.java", "voomaFundTransferAction", e, Logger.CRITICAL, groupId);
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
			
			Logger.log("VOOMA_FUND_TRANSFER_DAEMON Daemon() >> Status " + daemonStatus + " VOOMA_FUND_TRANSFER_DAEMON Daemon Active " + daemonIsActive, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO, groupId);
			
			if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
			{
			
				ArrayList<String[]> txnData = new ArrayList<String[]>();
				ArrayList<String> txnInfo = new ArrayList<String>();
				txnInfo.add(groupId);	//Group Id
				try
				{
					txnData = getKcbRecord(txnInfo);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getKcbRecord", "voomaFundTransferAction.java", "voomaFundTransferAction", t, Logger.CRITICAL,groupId);
				}
					
	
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
							String rgtn					= temp[13] == null ? "" : temp[13];
							String senderMobile			= temp[14] == null ? "" : temp[14];
							String receiverMobile		= temp[15] == null ? "" : temp[15];
	
									Logger.log(" sendLoginId :" + sendLoginId +"\ndebitAmount :" + debitAmount +"\n debitRef :"+ debitRef  +"\n ordBank :"+ ordBank  +"\n debitCurr :"+ debitCurr  +"\n creditCurr :"+ creditCurr  +"\n dateTime :"+ dateTime  +"\n creAmt :"+ creAmt  +"\n recvBankName :"+ recvBankName  +"\n userFullName :"+ userFullName  +"\n recAccHolName :"+ recAccHolName  +"\n decAccNo :"+ decAccNo  +"\n creAccNo :"+ creAccNo, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
									
									ArrayList<String> postData=new ArrayList<String>();
									postData.add(debitAmount);  	//0
									postData.add(rgtn);				//1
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
									postData.add(senderMobile);		//12
									postData.add(receiverMobile);	//13
									
									
									try
									{
											authtoken=(String)getAuthToken(groupId);
										
											ArrayList<String> getPostFundTransferResponse=(ArrayList<String>)postFundTransfer(postData);
											Logger.log(" getPostFundTransferResponse :" + getPostFundTransferResponse, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
											
											if(getPostFundTransferResponse.size()>0)
											{
												com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
												String responseValue=(String)getPostFundTransferResponse.get(1);
												if(responseValue.contains("responsePayload"))
												{
													try
													{
														ArrayList<String> ReqData = new ArrayList<String>();
														ReqData.add(responseValue);
														Map responseHm = trjsonp.readJSONRequestData(ReqData);
														
														
														String header = (String)responseHm.get("header");
														Logger.log("header :"+header, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
														ArrayList<String> headerData = new ArrayList<String>();
														headerData.add(header);
														Map headerResponseHm = trjsonp.readJSONRequestData(headerData);
														
														String statusMessage=(String)headerResponseHm.get("statusMessage");
														Logger.log("statusMessage :"+statusMessage, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
														
														String statusDescription=(String)headerResponseHm.get("statusDescription");
														Logger.log("statusDescription :"+statusDescription, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
														
														String responsePayload		= (String)responseHm.get("responsePayload");
														Logger.log("responsePayload :"+responsePayload, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
														
														ArrayList<String> ReqData1 = new ArrayList<String>();
														ReqData1.add(responsePayload);
														Map responseHm1 = trjsonp.readJSONRequestData(ReqData1);
														String transactionInfo = (String)responseHm1.get("transactionInfo");
														Logger.log("transactionInfo :"+transactionInfo, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
														ArrayList<String> ReqData2 = new ArrayList<String>();
														ReqData2.add(transactionInfo);
														Map responseHm2 = trjsonp.readJSONRequestData(ReqData2);
														String endToEndID=(String)responseHm2.get("endToEndID");
														String transactionID=(String)responseHm2.get("transactionID");
														Logger.log("transactionID  :"+transactionID, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
														
														ArrayList<String> PesalinkFundTransferData = new ArrayList<String>();
														int voomaFundTransferActionDataInsertId				= -1;
	
														PesalinkFundTransferData.add(groupId);								//0
														PesalinkFundTransferData.add(sendLoginId);							//1
														PesalinkFundTransferData.add(getPostFundTransferResponse.get(0));	//2
														PesalinkFundTransferData.add(getPostFundTransferResponse.get(1));	//3
														PesalinkFundTransferData.add(transactionID);						//4
														PesalinkFundTransferData.add(statusMessage);						//5
														PesalinkFundTransferData.add(statusDescription);         			//6
														PesalinkFundTransferData.add(rgtn);         						//7
														
														try
														{
															voomaFundTransferActionDataInsertId = insertFundTransferData(PesalinkFundTransferData);
														}
														catch(Throwable t)
														{
															voomaFundTransferActionDataInsertId = -1;
															Logger.log(" Error in calling insertFundTransferData : ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", t, Logger.CRITICAL,groupId);
														}
	
														/*if(voomaFundTransferActionDataInsertId != -1 )
														{
															Logger.log(" insertFundTransferData Record inserted Successfully ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO,groupId);
															int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","203");
															Logger.log("updateStatus : "+updateStatus, "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO,groupId);
														
															if(updateStatus!=-1)
															{
																			
																EventHandler eh = new EventHandler();
																eh.setGroupId(groupId);
																eh.setLoginId(sendLoginId);
																eh.setRgtn(rgtn);
																eh.setEventName("FUNDS_DELIVERED");
																eh.raiseEvent();		
															}
														
														}
														else
														{
															Logger.log(" Fail to insert insertFundTransferData Record ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO,groupId);
														}*/
														
													}
													catch (Exception e)
													{
														Logger.log("Error in parsing insertFundTransferData Response : ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", e, Logger.CRITICAL,groupId);
													}
													
												}
												else if(responseValue.contains("Failure") && !responseValue.contains("System unavailable"))
												{
													
													try
													{
														ArrayList<String> ReqData = new ArrayList<String>();
														ReqData.add(responseValue);
														Map responseHm = trjsonp.readJSONRequestData(ReqData);
														
														
														String header = (String)responseHm.get("header");
														Logger.log("header :"+header, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
														ArrayList<String> headerData = new ArrayList<String>();
														headerData.add(header);
														Map headerResponseHm = trjsonp.readJSONRequestData(headerData);
														
														String statusMessage=(String)headerResponseHm.get("statusMessage");
														Logger.log("statusMessage :"+statusMessage, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
																								
														String statusDescription=(String)headerResponseHm.get("statusDescription");
														Logger.log("statusDescription :"+statusDescription, "voomaFundTransferAction.java", "voomaFundTransferAction", null, Logger.INFO,groupId);
														
														ArrayList<String> voomaFundTransferActionData = new ArrayList<String>();
														int voomaFundTransferActionDataInsertId				= -1;
	
														voomaFundTransferActionData.add(groupId);									//0
														voomaFundTransferActionData.add(sendLoginId);							//1
														voomaFundTransferActionData.add(getPostFundTransferResponse.get(0));	//2
														voomaFundTransferActionData.add(getPostFundTransferResponse.get(1));	//3
														voomaFundTransferActionData.add("");									//4
														voomaFundTransferActionData.add(statusMessage);							//5
														voomaFundTransferActionData.add(statusDescription);         			//6
														voomaFundTransferActionData.add(rgtn);         							//7
														
	
														try
														{
															voomaFundTransferActionDataInsertId = insertFundTransferData(voomaFundTransferActionData);
														}
														catch(Throwable t)
														{
															voomaFundTransferActionDataInsertId = -1;
															Logger.log(" Error in calling insertFundTransferData : ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", t, Logger.CRITICAL,groupId);
														}
	
														if(voomaFundTransferActionDataInsertId != -1 )
														{
															Logger.log(" insertFundTransferData Record inserted Successfully ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO,groupId);
															int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","204");
															Logger.log("updateStatus : "+updateStatus, "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO,groupId);
															
															if(updateStatus!=-1)
															{
																			
																EventHandler eh = new EventHandler();
																eh.setGroupId(groupId);
																eh.setLoginId(sendLoginId);
																eh.setRgtn(rgtn);
																eh.setEventName("FUNDS_NOT_DELIVERED");
																eh.raiseEvent();		
															}
														
														}
														else
														{
															Logger.log(" Fail to insert insertFundTransferData Record ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.INFO,groupId);
														}
														
													}
													catch (Exception e)
													{
														Logger.log("Error in parsing insertFundTransferData Response : ", "voomaFundTransferAction.jsp", "voomaFundTransferAction", e, Logger.CRITICAL,groupId);
													}
												}
										}
									}
									catch (Exception e)
									{
										Logger.log(" Error Inner : " + e, "voomaFundTransferAction.jsp", "voomaFundTransferAction", null, Logger.CRITICAL,groupId);
									}
							
						}
					}
				}
		}
}
