package com.api.remitGuru.component.util;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.IntegrationsController;


public class PesalinkFundTransfer {
	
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
			selectQry.append("		e.mobile			               			");//14
			selectQry.append("	FROM Transactions a left join PesalinkFundTransferInfo d on a.rgtn=d.rgtn,");
			selectQry.append("	TxnAchDtls b,						");
			selectQry.append("	transactionstatusdetails c,			");
			selectQry.append("	sender e							");
			selectQry.append("	WHERE                       		");
			selectQry.append("		a.rgtn = b.rgtn      			");
			selectQry.append("		and a.rgtn = c.rgtn      		");
			selectQry.append("		and a.senduserid = e.userid 	");
			selectQry.append("		and d.rgtn is null      		");
			selectQry.append("		and c.statusCode='202'    		");
			selectQry.append("		and a.receiveModeCode='DC' 		");
			selectQry.append("		and a.recvBankName!='KCB'   	");
			selectQry.append("	AND a.sendGroupId = ?       		");//0
			
			
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			
			selectQry.append("	ORDER BY a.bookingDate DESC		");

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnInfo.get(0));
				RGUtil.decryptRowData(result, 0,3,10,11,12,14);
				Logger.log("kcbFundTransfer selectQry " + selectQry + "\n params : " + params + "\n result : " + result, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,(String)txnInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Inside getKcbRecord inner : " + t, "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL,(String)txnInfo.get(0));	
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getKcbRecord : " + t, "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL,(String)txnInfo.get(0));			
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
			insQry.append(" INSERT INTO PesalinkFundTransferInfo( 	");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		request,							");	//2
			insQry.append("		response,							");	//3
			insQry.append("		endToEndID,							");	//4
			insQry.append("		transactionStatus,					");	//5
			insQry.append("		transactionStatusDescription,		");	//6
			insQry.append("		statusDescription,					");	//7
			insQry.append("		rgtn,								");	//8
			insQry.append("		createdDate, createdBy ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , GETDATE(), '-7') ");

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
			
			
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)RFXList.get(0));

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO, (String)RFXList.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL, (String)RFXList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL, (String)RFXList.get(0));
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

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL);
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

	public String  getAuthToken(String groupid) 
	{
	
		HashMap<String, String> resultHM = new HashMap<String, String>();
		String respResult="";
		APIHandler api = new APIHandler(groupid, "KCB_AUTHTOKEN");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			Logger.log("Inside getIntgCallFlag: "+  api.getIntgCallFlag(), "API_Integrations.java", "KCB_AUTH_TOKEN_Integrations", null, Logger.INFO,api.getGroupId());
			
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
				Logger.log( "4003 Error in TU_Integration getApiPropDetails()  ", "API_Integrations.java","RIBSESSION_Integrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_Integrations.java", "RIBSESSION_Integrations", null, Logger.INFO,api.getGroupId());
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				userName = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("FIBENEIntegration  Api  properties not found  ", "API_Integrations.java", "RIBSESSION_Integrations", null, Logger.INFO,api.getGroupId());
			}
			
			Logger.log("\n  readTimeOut "+ readTimeOut + "\n connectionTimeOut"+ connectionTimeOut, "API_Integrations.java", "RIBSESSION_Integrations", null, Logger.INFO,api.getGroupId());
			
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
					Logger.log("After api.getStopFlag() :"+api.getStopFlag(), "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO,groupid);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO,groupid);	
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
						Logger.log("Error in reading response " + res + "\n api : " + api.toString(), "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.CRITICAL,groupid);	
					}
				}
						
			}
			else
			{
				Logger.log("KCB_AUTHTOKENIntegration Error in insert rib session data : "  + reqData , "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO,groupid);
			}
		}
		else
		{
			Logger.log("KCB_AUTHTOKENIntegration  is stopped due to issues " + api.toString() , "API_Integrations.java", "KCB_AUTHTOKEN_Integrations", null, Logger.INFO,groupid);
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
			Logger.log("timestampVal :"+timestampVal, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
			String messageTimeStamp=timestampVal.toString().substring(0,12);
			
			APIHandler api = new APIHandler(groupId, "PESALINK_FUND_TRANSFER");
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
					propMap = intgCntrl.getApiPropDetails(groupId,"PESALINK_FUND_TRANSFER");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in GMTInsertTransaction   ", "PesalinkFundTransfer.java","PesalinkFundTransfer", t, Logger.CRITICAL, groupId);
				}
				
				String readTimeOut = "", transactionReference="",connectionTimeOut = "",messageID="",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",channelCode="",channelName="",routeCode="",timeStamp="",serviceMode="",subscribeEvents="",callBackURL="",senderBankCode="";
				String companyCode="",apikey="",apichannel="",invokeCoreBanking="",debtorsAccountNumber="",debtorsBankCode="",transactionNarrative="",transactionItemKey="",beneficiaryBankCode="",sendToWallet="",sendToPhone="",creditReference="",paymentDetails="",messageType="",currencyCode="",agentCommAccount="";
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
					callBackURL = propMap.get("callBackURL") == null ? "" :  propMap.get("callBackURL");
					senderBankCode = propMap.get("senderBankCode") == null ? "" :  propMap.get("senderBankCode");
					messageType = propMap.get("messageType") == null ? "" :  propMap.get("messageType");
					invokeCoreBanking = propMap.get("invokeCoreBanking") == null ? "" :  propMap.get("invokeCoreBanking"); 
					debtorsAccountNumber = propMap.get("debtorsAccountNumber") == null ? "" :  propMap.get("debtorsAccountNumber");
					debtorsBankCode = propMap.get("debtorsBankCode") == null ? "" :  propMap.get("debtorsBankCode");
					transactionNarrative = propMap.get("transactionNarrative") == null ? "" :  propMap.get("transactionNarrative");
					transactionItemKey = propMap.get("transactionItemKey") == null ? "" :  propMap.get("transactionItemKey");
					beneficiaryBankCode = propMap.get("beneficiaryBankCode") == null ? "" :  propMap.get("beneficiaryBankCode");
					transactionReference = propMap.get("transactionReference") == null ? "" :  propMap.get("transactionReference");
					sendToWallet = propMap.get("sendToWallet") == null ? "" :  propMap.get("sendToWallet");
					sendToPhone = propMap.get("sendToPhone") == null ? "" :  propMap.get("sendToPhone");
					apikey = propMap.get("apikey") == null ? "" :  propMap.get("apikey");
					apichannel = propMap.get("apichannel") == null ? "" :  propMap.get("apichannel");
					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api  properties not found  GMTInsertTransaction : " , "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
				}
				
				
				reqPropertyMap.put("Content-Type", "application/json");
				reqPropertyMap.put("accept", "application/json");
				reqPropertyMap.put("api-key", apikey);
				reqPropertyMap.put("api-channel", apichannel);
				reqPropertyMap.put("Authorization", "Bearer "+authtoken);
				api.setReqPropertyMap(reqPropertyMap);
				
				api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
				api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
				com.api.remitGuru.component.util.RGUtil rgUtil = new com.api.remitGuru.component.util.RGUtil();
				String randomno=""+rgUtil.generateOtp(2);
				messageID="EA"+randomno+""+messageTimeStamp;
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
						reqValueList.add(fundTransferData.get(4)); //currency 14
						reqValueList.add(companyCode); //companyCode 15
						reqValueList.add(senderBankCode); //senderBankCode 16
						reqValueList.add(messageType); //messageType 17
						reqValueList.add(fundTransferData.get(6)); //totalTransactionAmount 18
						reqValueList.add("null"); //transactionCode 19
						reqValueList.add("null"); //transactionPurpose 20
						reqValueList.add(invokeCoreBanking); //invokeCoreBanking 21
						reqValueList.add(fundTransferData.get(8)); //debtorsName 22
						reqValueList.add(debtorsAccountNumber); //debtorsAccountNumber 23
						reqValueList.add(debtorsBankCode); //debtorsBankCode 24
						reqValueList.add(fundTransferData.get(12)); //debtorsPhoneNumber 25
						reqValueList.add(fundTransferData.get(6)); //debtorsAmount 26
						reqValueList.add(transactionNarrative); //transactionNarrative 27
						reqValueList.add(transactionItemKey); //transactionItemKey 28
						reqValueList.add(fundTransferData.get(1)); //transactionReference 29
						reqValueList.add("null"); //transactionCreationTime 30
						reqValueList.add("null"); //transactionEndToEndId 31
						reqValueList.add(fundTransferData.get(9)); //beneficiaryName 32
						reqValueList.add(fundTransferData.get(11)); //beneficiaryAccountNumber 33
						reqValueList.add(beneficiaryBankCode); //beneficiaryBankCode 34
						reqValueList.add(fundTransferData.get(12)); //beneficiaryPhoneNumber 35
						reqValueList.add(fundTransferData.get(6)); //beneficiaryAmount 36
						reqValueList.add(transactionNarrative); //transactionNarrative 37
						reqValueList.add(transactionItemKey); //transactionItemKey 38
						reqValueList.add(transactionReference); //transactionReference 39
						reqValueList.add("null"); //transactionCreationTime 40
						reqValueList.add("null"); //transactionEndToEndId 41
						reqValueList.add(sendToWallet); //sendToWallet 42
						reqValueList.add(sendToPhone); //sendToPhone 43
						
						api.setReqValueList(reqValueList);	
												
						String res = "";

						api.setRequestBodyData();
						
						requestbody=api.getRequestBody();
						
						Logger.log("requestbody :" + requestbody+":", "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
						
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
							
							Logger.log("res : " + res , "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
							
							
							formattedSOAPResponse = res;
							Logger.log("Output String :"+formattedSOAPResponse, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);	
						}
				
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
			}
			
			ArrayList<String> reqresp=new ArrayList<String>();
			reqresp.add(requestbody);
			reqresp.add(formattedSOAPResponse);
			return reqresp;
		}
		
		public void processPesalinkFundTransferDaemon()
		{
			String groupId="KCB";
			ArrayList daemonResult = new ArrayList();
			String daemonStatus = "0", daemonIsActive = "N";
			try
			{
				daemonResult = checkDaemonStatus(groupId, "PESALINK_FUND_TRANSFER_DAEMON");
			}
			catch(Exception e)
			{
				Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "PesalinkFundTransfer.java", "PesalinkFundTransfer", e, Logger.CRITICAL, groupId);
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
			
			Logger.log("PESALINK_FUND_TRANSFER_DAEMON Daemon() >> Status " + daemonStatus + " PESALINK_FUND_TRANSFER_DAEMON Daemon Active " + daemonIsActive, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO, groupId);
			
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
				Logger.log("Error in getKcbRecord", "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL);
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

								Logger.log(" sendLoginId :" + sendLoginId +"\ndebitAmount :" + debitAmount +"\n debitRef :"+ debitRef  +"\n ordBank :"+ ordBank  +"\n debitCurr :"+ debitCurr  +"\n creditCurr :"+ creditCurr  +"\n dateTime :"+ dateTime  +"\n creAmt :"+ creAmt  +"\n recvBankName :"+ recvBankName  +"\n userFullName :"+ userFullName  +"\n recAccHolName :"+ recAccHolName  +"\n decAccNo :"+ decAccNo  +"\n creAccNo :"+ creAccNo, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
								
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
								
								try
								{
										authtoken=(String)getAuthToken(groupId);
										
								
										ArrayList<String> getPostFundTransferResponse=(ArrayList<String>)postFundTransfer(postData);
										Logger.log(" getPostFundTransferResponse :" + getPostFundTransferResponse, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
										
										if(getPostFundTransferResponse.size()>0)
										{
											com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
											String responseValue=(String)getPostFundTransferResponse.get(1);
											if(responseValue.contains("responseData"))
											{
												try
												{
													ArrayList<String> ReqData = new ArrayList<String>();
													ReqData.add(responseValue);
													Map responseHm = trjsonp.readJSONRequestData(ReqData);
													
													
													String header = (String)responseHm.get("header");
													Logger.log("header :"+header, "secure/pesalinkFundTransferAction.jsp", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													ArrayList<String> headerData = new ArrayList<String>();
													headerData.add(header);
													Map headerResponseHm = trjsonp.readJSONRequestData(headerData);
													
													String statusDescription=(String)headerResponseHm.get("statusDescription");
													Logger.log("statusDescription :"+statusDescription, "secure/pesalinkFundTransferAction.jsp", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													
													String responsePayload		= (String)responseHm.get("responsePayload");
													Logger.log("responsePayload :"+responsePayload, "secure/pesalinkFundTransferAction.jsp", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													
													ArrayList<String> ReqData1 = new ArrayList<String>();
													ReqData1.add(responsePayload);
													Map responseHm1 = trjsonp.readJSONRequestData(ReqData1);
													String responseData = (String)responseHm1.get("responseData");
													Logger.log("responseData :"+responseData, "secure/pesalinkFundTransferAction.jsp", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													responseData=responseData.replace("[", "").replace("]", "");
													ArrayList<String> ReqData2 = new ArrayList<String>();
													ReqData2.add(responseData);
													Map responseHm2 = trjsonp.readJSONRequestData(ReqData2);
													String endToEndID=(String)responseHm2.get("endToEndID");
													String transactionStatus=(String)responseHm2.get("transactionStatus");
													String transactionStatusDescription=(String)responseHm2.get("transactionStatusDescription");
													Logger.log("endToEndID  :"+endToEndID+" transactionStatus  :"+transactionStatus+" transactionStatusDescription  :"+transactionStatusDescription, "secure/pesalinkFundTransferAction.jsp", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													
													ArrayList<String> PesalinkFundTransferData = new ArrayList<String>();
													int KcbFundTransferDataInsertId				= -1;

													PesalinkFundTransferData.add(groupId);								//0
													PesalinkFundTransferData.add(sendLoginId);							//1
													PesalinkFundTransferData.add(getPostFundTransferResponse.get(0));	//2
													PesalinkFundTransferData.add(getPostFundTransferResponse.get(1));	//3
													PesalinkFundTransferData.add(endToEndID);							//4
													PesalinkFundTransferData.add(transactionStatus);					//5
													PesalinkFundTransferData.add(transactionStatusDescription);			//6
													PesalinkFundTransferData.add(statusDescription);         			//7
													PesalinkFundTransferData.add(rgtn);         						//8
													
													try
													{
														KcbFundTransferDataInsertId = insertFundTransferData(PesalinkFundTransferData);
													}
													catch(Throwable t)
													{
														KcbFundTransferDataInsertId = -1;
														Logger.log(" Error in calling insertFundTransferData : ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL,groupId);
													}

													if(KcbFundTransferDataInsertId != -1 )
													{
														Logger.log(" insertFundTransferData Record inserted Successfully ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
														int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","203");
														Logger.log("updateStatus : "+updateStatus, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
														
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
														Logger.log(" Fail to insert insertFundTransferData Record ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													}
													
												}
												catch (Exception e)
												{
													Logger.log("Error in parsing insertFundTransferData Response : ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", e, Logger.CRITICAL,groupId);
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
													Logger.log("header :"+header, "secure/pesalinkFundTransferAction.jsp", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													ArrayList<String> headerData = new ArrayList<String>();
													headerData.add(header);
													Map headerResponseHm = trjsonp.readJSONRequestData(headerData);
													
													String statusDescription=(String)headerResponseHm.get("statusDescription");
													Logger.log("statusDescription :"+statusDescription, "secure/pesalinkFundTransferAction.jsp", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													
													ArrayList<String> KcbFundTransferData = new ArrayList<String>();
													int KcbFundTransferDataInsertId				= -1;

													KcbFundTransferData.add(groupId);									//0
													KcbFundTransferData.add(sendLoginId);							//1
													KcbFundTransferData.add(getPostFundTransferResponse.get(0));	//2
													KcbFundTransferData.add(getPostFundTransferResponse.get(1));	//3
													KcbFundTransferData.add("");									//4
													KcbFundTransferData.add("");									//5
													KcbFundTransferData.add("");									//6
													KcbFundTransferData.add(statusDescription);         			//7
													KcbFundTransferData.add(rgtn);         							//8
													

													try
													{
														KcbFundTransferDataInsertId = insertFundTransferData(KcbFundTransferData);
													}
													catch(Throwable t)
													{
														KcbFundTransferDataInsertId = -1;
														Logger.log(" Error in calling insertFundTransferData : ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", t, Logger.CRITICAL,groupId);
													}

													if(KcbFundTransferDataInsertId != -1 )
													{
														Logger.log(" insertFundTransferData Record inserted Successfully ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
														int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","204");
														Logger.log("updateStatus : "+updateStatus, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
														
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
														Logger.log(" Fail to insert insertFundTransferData Record ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.INFO,groupId);
													}
													
												}
												catch (Exception e)
												{
													Logger.log("Error in parsing insertFundTransferData Response : ", "PesalinkFundTransfer.java", "PesalinkFundTransfer", e, Logger.CRITICAL,groupId);
												}
											}
									}
								}
								catch (Exception e)
								{
									Logger.log(" Error Inner : " + e, "PesalinkFundTransfer.java", "PesalinkFundTransfer", null, Logger.CRITICAL,groupId);
								}
						
					}
				}
			}
		}

}
