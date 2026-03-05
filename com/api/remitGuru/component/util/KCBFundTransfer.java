package com.api.remitGuru.component.util;


import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.IntegrationsController;


public class KCBFundTransfer {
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
			selectQry.append("		a.sendCountryCode as debitCountry,		");//14
			selectQry.append("		a.recvCountryCode as recvCountry,			");//15
			selectQry.append("		(select i.docName from DocumentMaster i where i.doctype=e.uniqueIdentifierType) as recvIdType,		");//16
			selectQry.append("		e.uniqueIdentifierValue as recvIdValue,	");//17
			selectQry.append("		(select i.docName from DocumentMaster i where i.doctype=f.uniqueIdentifierType) as sendIdType,		");//18
			selectQry.append("		f.uniqueIdentifierValue as sendIdValue,	");//19
			selectQry.append("		e.relationship,								");//20
			selectQry.append("		g.occupationName,							");//21
			selectQry.append("		f.additionalInfo1  as sendIdIssuer,			");//22
			selectQry.append("		f.additionalInfo2  as sendIdExpDate,		");//23
			selectQry.append("		h.dob,										");//24
			selectQry.append("		a.purposeDesc,								");//25
			selectQry.append("		h.loginId									");//26
			selectQry.append("	FROM Transactions a left join KcbFundTransferInfo d on a.rgtn=d.rgtn left join KcbAMLPoolingRepush j on a.rgtn=j.rgtn, ");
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
			selectQry.append("		and j.rgtn is null      		");
			selectQry.append("		and c.statusCode='202'    		");
			selectQry.append("		and a.receiveModeCode='DC' 		");
			selectQry.append("		and a.recvBankName='KCB'   		");
			selectQry.append("	AND a.sendGroupId = ?       		");//0
			selectQry.append("	ORDER BY a.bookingDate 				");
			
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnInfo.get(0));
				RGUtil.decryptRowData(result, 0,3,10,11,24);
				Logger.log("kcbFundTransfer selectQry " + selectQry + "\n params : " + params + "\n result : " + result, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,(String)txnInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Inside getKcbRecord inner : " + t, "KCBFundTransfer.java", "KCBFundTransfer", t, Logger.CRITICAL,(String)txnInfo.get(0));	
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getKcbRecord : " + t, "KCBFundTransfer.java", "KCBFundTransfer", t, Logger.CRITICAL,(String)txnInfo.get(0));			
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

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "KCBFundTransfer", "KCBFundTransfer", null, Logger.INFO,(String)RFXList.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,(String)RFXList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,(String)RFXList.get(0));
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
	
	public int insertAMLSCreeningData(ArrayList<String> RFXList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			insQry.append(" INSERT INTO KcbAMLScanning( 			");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		request,							");	//2
			insQry.append("		response,							");	//3
			insQry.append("		alertID,							");	//4
			insQry.append("		score,								");	//5
			insQry.append("		isAlerted,							");	//6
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

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "KCBFundTransfer", "KCBFundTransfer", null, Logger.INFO,(String)RFXList.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in insertAMLSCreeningData Inner : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,(String)RFXList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAMLSCreeningData : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,(String)RFXList.get(0));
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
	
	public int insertAMLPoolingData(ArrayList<String> RFXList)
	{
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			insQry.append(" INSERT INTO KcbAMLPooling( 			");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		request,							");	//2
			insQry.append("		response,							");	//3
			insQry.append("		alertID,							");	//4
			insQry.append("		alertMessage,						");	//5
			insQry.append("		screeningStep,						");	//6
			insQry.append("		screeningStatus,					");	//7
			insQry.append("		screeningFinding,					");	//8
			insQry.append("		statusDescription,					");	//9
			insQry.append("		rgtn,								");	//10
			insQry.append("		createdDate, createdBy ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , GETDATE(), '-7') ");
			
			quries.add(insQry.toString());

			params.add((String)RFXList.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)RFXList.get(1)); //loginId
			paramTypes.add(0);
			params.add((String)RFXList.get(2)); //request
			paramTypes.add(0);
			params.add((String)RFXList.get(3)); //response
			paramTypes.add(0);
			params.add((String)RFXList.get(4)); //alertID
			paramTypes.add(0);
			params.add((String)RFXList.get(5)); //alertMessage
			paramTypes.add(0);
			params.add((String)RFXList.get(6)); //screeningStep
			paramTypes.add(0);
			params.add((String)RFXList.get(7)); //screeningStatus
			paramTypes.add(0);
			params.add((String)RFXList.get(8)); //screeningFinding
			paramTypes.add(0);
			params.add((String)RFXList.get(9)); //statusDescription
			paramTypes.add(0);
			params.add((String)RFXList.get(10)); //rgtn
			paramTypes.add(0);
			
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			insQry	= new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			insQry.append(" INSERT INTO KcbAMLPoolingRepush( 			");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		alertID,							");	//2
			insQry.append("		rgtn,								");	//3
			insQry.append("		attempts,							");	//4
			insQry.append("		isClosed,							");	//5
			insQry.append("		createdDate, createdBy, updatedBy ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , GETDATE(), '-7', '-7') ");
			
			quries.add(insQry.toString());

			params.add((String)RFXList.get(0));
			paramTypes.add(0);
			params.add((String)RFXList.get(1));
			paramTypes.add(0);
			params.add((String)RFXList.get(4));
			paramTypes.add(0);
			params.add((String)RFXList.get(10));
			paramTypes.add(0);
			params.add("1");
			paramTypes.add(0);
			params.add((String)RFXList.get(11));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			try
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)RFXList.get(0));

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "KCBFundTransfer", "KCBFundTransfer", null, Logger.INFO,(String)RFXList.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in insertAMLPoolingData Inner : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,(String)RFXList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAMLPoolingData : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,(String)RFXList.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			quries         = null;
			params         = null;
			paramTypes     = null;			
			paramsList     = null;
			paramTypesList = null;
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

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "KCBFundTransfer", "KCBFundTransfer", null, Logger.INFO,groupid);
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,groupid);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,groupid);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "KCBFundTransfer.java", "KCBFundTransfer", t, Logger.CRITICAL, groupId);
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
			Logger.log("Inside getIntgCallFlag: "+  api.getIntgCallFlag(), "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupid);
			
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
				Logger.log( "4003 Error in TU_Integration getApiPropDetails()  ", "KCBFundTransfer.java","KCBFundTransfer", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,api.getGroupId());
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				userName = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("FIBENEIntegration  Api  properties not found  ", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,api.getGroupId());
			}
			
			Logger.log("\n  readTimeOut "+ readTimeOut + "\n connectionTimeOut"+ connectionTimeOut, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,api.getGroupId());
			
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
					Logger.log("After api.getStopFlag() :"+api.getStopFlag(), "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupid);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupid);	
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
						Logger.log("Error in reading response " + res + "\n api : " + api.toString(), "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.CRITICAL,groupid);	
					}
				}
						
			}
			else
			{
				Logger.log("KCB_AUTHTOKENIntegration Error in insert rib session data : "  + reqData , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupid);
			}
		}
		else
		{
			Logger.log("KCB_AUTHTOKENIntegration  is stopped due to issues " + api.toString() , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupid);
		}		
				
		return respResult;
	}
		
		private HashMap<String,String> postAMLScreening(ArrayList<String> amlData)
		{
			HashMap<String,String> postAMLResponse=new HashMap<String,String>();
			String groupId=(String)amlData.get(22);
			String requestbody="",formattedSOAPResponse="";
			
			Date date = new Date();  
			
			 SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");  
			 String messageDateTime= formatter.format(date);  
			
	        Timestamp ts1=new Timestamp(date.getTime());
			Long timestampVal=ts1.getTime();
			Logger.log("timestampVal :"+timestampVal, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
			String messageTimeStamp=timestampVal.toString().substring(0,12);
			
			APIHandler api = new APIHandler(groupId, "KCB_AML_SCREENING");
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
					propMap = intgCntrl.getApiPropDetails(groupId,"KCB_AML_SCREENING");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in GMTInsertTransaction   ", "KCFundTransfer.java","KCFundTransfer", t, Logger.CRITICAL, groupId);
				}
				
				String readTimeOut = "", connectionTimeOut = "",messageID="",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",channelCode="",channelName="",routeCode="",timeStamp="",serviceMode="",subscribeEvents="";
				String searchDefId="",businessUnit="",sourceSystemName="",enableSuppression="",generateAlert="",partyType="",messageInstanceNumber="",messageRefNumber="",messageSourceType="",messageTypeCd="",productKey="",messageDirection="",originatorPartyTypeCd="",originatingFICd="",beneficiaryFICd="",beneficiaryFIOrgName="";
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
					searchDefId = propMap.get("searchDefId") == null ? "" :  propMap.get("searchDefId");
					businessUnit = propMap.get("businessUnit") == null ? "" :  propMap.get("businessUnit");
					sourceSystemName = propMap.get("sourceSystemName") == null ? "" :  propMap.get("sourceSystemName");
					enableSuppression = propMap.get("enableSuppression") == null ? "" :  propMap.get("enableSuppression");
					generateAlert = propMap.get("generateAlert") == null ? "" :  propMap.get("generateAlert");
					partyType = propMap.get("partyType") == null ? "" :  propMap.get("partyType");
					messageInstanceNumber = propMap.get("messageInstanceNumber") == null ? "" :  propMap.get("messageInstanceNumber");
					messageRefNumber = propMap.get("messageRefNumber") == null ? "" :  propMap.get("messageRefNumber");
					messageSourceType = propMap.get("messageSourceType") == null ? "" :  propMap.get("messageSourceType");
					messageTypeCd = propMap.get("messageTypeCd") == null ? "" :  propMap.get("messageTypeCd");
					productKey = propMap.get("productKey") == null ? "" :  propMap.get("productKey");
					messageDirection = propMap.get("messageDirection") == null ? "" :  propMap.get("messageDirection");
					originatorPartyTypeCd = propMap.get("originatorPartyTypeCd") == null ? "" :  propMap.get("originatorPartyTypeCd");
					originatingFICd = propMap.get("originatingFICd") == null ? "" :  propMap.get("originatingFICd");
					beneficiaryFICd = propMap.get("beneficiaryFICd") == null ? "" :  propMap.get("beneficiaryFICd");
					beneficiaryFIOrgName = propMap.get("beneficiaryFIOrgName") == null ? "" : propMap.get("beneficiaryFIOrgName");
					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api  properties not found  GMTInsertTransaction : " , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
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
						reqValueList.add(searchDefId); //searchDefId 13
						reqValueList.add(businessUnit); //businessUnit 14
						reqValueList.add(messageID); //requestId 15
						reqValueList.add(sourceSystemName); //sourceSystemName 16
						reqValueList.add(enableSuppression); //enableSuppression 17
						reqValueList.add(generateAlert); //generateAlert 18
						reqValueList.add(partyType); //partyType 19
						reqValueList.add(timeStamp); //partyKey 20
						reqValueList.add(timeStamp); //messageKey 21
						reqValueList.add(messageInstanceNumber); //messageInstanceNumber 22
						reqValueList.add(messageRefNumber); //messageRefNumber 23
						reqValueList.add(messageSourceType); //messageSourceType 24
						reqValueList.add(messageTypeCd); //messageTypeCd 25
						reqValueList.add(messageDateTime); //messageDateTime 26
						reqValueList.add(amlData.get(0)); //amount 27
						reqValueList.add(amlData.get(1)); //currencyCd 28
						reqValueList.add(productKey); //productKey 29
						reqValueList.add(messageDirection); //messageDirection 30
						reqValueList.add(amlData.get(2)); //originatorCountryCd 31
						reqValueList.add(amlData.get(3)); //originatorName 32
						reqValueList.add(amlData.get(4)); //originatorIdType 33
						reqValueList.add(originatorPartyTypeCd); //originatorPartyTypeCd 34
						reqValueList.add(originatingFICd); //originatingFICd 35
						reqValueList.add(amlData.get(5)); //originatingFICountryCd 36
						reqValueList.add(amlData.get(6)); //originatingFIOrgName 37
						reqValueList.add(amlData.get(7)); //beneficiaryCountryCd 38
						reqValueList.add(beneficiaryFICd); //beneficiaryFICd 39
						reqValueList.add(amlData.get(8)); //beneficiaryFICountryCd 40
						reqValueList.add(beneficiaryFIOrgName); //beneficiaryFIOrgName 41
						reqValueList.add(amlData.get(10)); //beneficiaryIdCountry 42
						reqValueList.add(amlData.get(11)); //beneficiaryIdNumber 43
						reqValueList.add(amlData.get(12)); //beneficiaryIdType 44
						reqValueList.add(amlData.get(13)); //beneficiaryPrimaryName 45
						reqValueList.add(amlData.get(14)); //idType 46
						reqValueList.add(amlData.get(15)); //idNumber 47
						reqValueList.add(amlData.get(16)); //idIssuer 48
						reqValueList.add(amlData.get(17)); //idExpiryDate 49
						reqValueList.add(amlData.get(18)); //dateOfBirth 50
						reqValueList.add(amlData.get(19)); //occupation 51
						reqValueList.add(amlData.get(20)); //purpose 52
						reqValueList.add(amlData.get(21)); //relationship 53
						
						api.setReqValueList(reqValueList);	
												
						String res = "";

						api.setRequestBodyData();
						
						requestbody=api.getRequestBody();
						
						Logger.log("requestbody :" + requestbody+":", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
						
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
							
							Logger.log("res : " + res , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
							
							
							formattedSOAPResponse = res;
							Logger.log("Output String :"+formattedSOAPResponse, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);	
						}
						
						Logger.log(" KCB_AUTHTOKENIntegration executeApi response() : " + res , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
						if(res!=null &&  !"".equals(res))
						{
							try 
							{
								HashMap<String, String> parsedResponse = new HashMap<String, String>();
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
								ArrayList<String> reqData = new ArrayList<String>();
								reqData.add(res);
								parsedResponse = trjsonp.readJSONRequestData(reqData);
								
								String header=(String)parsedResponse.get("header");
								String responsePayload=(String)parsedResponse.get("responsePayload");
								
								//Header data parse start here
								reqData = new ArrayList<String>();
								parsedResponse = new HashMap<String, String>();
								reqData.add(header);
								parsedResponse = trjsonp.readJSONRequestData(reqData);
								String statusDescription=(String)parsedResponse.get("statusDescription");
								
								Logger.log("AML Screening statusDescription " + statusDescription , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
								//Header data parse end here
								
								if(statusDescription!=null && "Success".equals(statusDescription))
								{
									//responsePayload data parse start here
									reqData = new ArrayList<String>();
									parsedResponse = new HashMap<String, String>();
									reqData.add(responsePayload);
									parsedResponse = trjsonp.readJSONRequestData(reqData);
									String alertId=(String)parsedResponse.get("alertId");
									String score=(String)parsedResponse.get("score");
									String isAlerted=(String)parsedResponse.get("isAlerted");
									Logger.log("AML Screening alertId " + alertId + " score "+ score + " isAlerted "+isAlerted , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
									//responsePayload data parse end here
									
									ArrayList<String> KcbAMLScreeningData = new ArrayList<String>();
									int KcbAMLScreeningInsertId				= -1;
	
									KcbAMLScreeningData.add(groupId);								//0
									KcbAMLScreeningData.add((String)amlData.get(23));				//1
									KcbAMLScreeningData.add(requestbody);							//2
									KcbAMLScreeningData.add(res);									//3
									KcbAMLScreeningData.add(alertId);								//4
									KcbAMLScreeningData.add(score);									//5
									KcbAMLScreeningData.add(isAlerted);								//6
									KcbAMLScreeningData.add(statusDescription);         			//7
									KcbAMLScreeningData.add((String)amlData.get(24));    			//8
									
									try 
									{
										KcbAMLScreeningInsertId=insertAMLSCreeningData(KcbAMLScreeningData);
									}
									catch (Exception e) 
									{
										Logger.log("Error " + e.getMessage(), "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.CRITICAL,groupId);	
									}
									
									if(KcbAMLScreeningInsertId!=-1 && alertId!=null && !"".equals(alertId))
									{
										postAMLResponse.put("status", statusDescription);
										postAMLResponse.put("alertId", alertId);
										ArrayList<String> amlPoolingData=new ArrayList<String>();
										amlPoolingData.add(groupId);
										amlPoolingData.add((String)amlData.get(23));
										amlPoolingData.add(alertId);
										amlPoolingData.add((String)amlData.get(24));
										try
										{
											HashMap<String,String> postAMLPoolingResponse=(HashMap<String,String>) postAMLPooling(amlPoolingData);
											String amlPoolingStatus=(String)postAMLPoolingResponse.get("status");
											if(amlPoolingStatus!=null && "Success".equals(amlPoolingStatus))
											{
												postAMLResponse.put("screeningStatus", (String)postAMLPoolingResponse.get("screeningStatus"));
												postAMLResponse.put("screeningFinding", (String)postAMLPoolingResponse.get("screeningFinding"));
											}
											else
											{
												postAMLResponse.put("screeningStatus", "");
												postAMLResponse.put("screeningFinding", "");
											}
										}
										catch (Exception e) 
										{
											Logger.log("Error " + e.getMessage(), "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.CRITICAL,groupId);	
											postAMLResponse.put("screeningStatus", "");
											postAMLResponse.put("screeningFinding", "");
										}
									}
									else if(KcbAMLScreeningInsertId!=-1 && "".equals(alertId))
									{
										postAMLResponse.put("status", statusDescription);
										postAMLResponse.put("alertId", "");
										postAMLResponse.put("screeningStatus", "");
										postAMLResponse.put("screeningFinding", "");
									}
								}
								else
								{
									postAMLResponse.put("status", statusDescription);
									postAMLResponse.put("alertId", "");
									postAMLResponse.put("screeningStatus", "");
									postAMLResponse.put("screeningFinding", "");
								}
							} 
							catch (Exception e) 
							{
								Logger.log("Error in reading response " + res + "\n api : " + api.toString(), "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.CRITICAL,groupId);	
							}
						}
						else
						{
							postAMLResponse.put("status", "NORESPONSE");
							postAMLResponse.put("alertId", "");
							postAMLResponse.put("screeningStatus", "");
							postAMLResponse.put("screeningFinding", "");
						}
				
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
			}
			
			return postAMLResponse;
		}
		
		private HashMap<String,String> postAMLPooling(ArrayList<String> amlData)
		{
			HashMap<String,String> poolingResMap=new HashMap<String,String>();
			String groupId=(String)amlData.get(0);
			String requestbody="",formattedSOAPResponse="";
			
			Date date = new Date();  
			
			 SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");  
			 String messageDateTime= formatter.format(date);  
			
	        Timestamp ts1=new Timestamp(date.getTime());
			Long timestampVal=ts1.getTime();
			Logger.log("timestampVal :"+timestampVal, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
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
					Logger.log( "4003 Error in GMTInsertTransaction   ", "KCFundTransfer.java","KCFundTransfer", t, Logger.CRITICAL, groupId);
				}
				
				String readTimeOut = "", connectionTimeOut = "",messageID="",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",channelCode="",channelName="",routeCode="",timeStamp="",serviceMode="",subscribeEvents="";
				String searchDefId="",businessUnit="",sourceSystemName="",enableSuppression="",generateAlert="",partyType="",messageInstanceNumber="",messageRefNumber="",messageSourceType="",messageTypeCd="",productKey="",messageDirection="",originatorPartyTypeCd="",originatingFICd="",beneficiaryFICd="",beneficiaryFIOrgName="";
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
					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api  properties not found  GMTInsertTransaction : " , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
				}
				
				
				reqPropertyMap.put("Content-Type", "application/json");
				reqPropertyMap.put("accept", "application/json");
				reqPropertyMap.put("Authorization", "Bearer "+authtoken);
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
						reqValueList.add(""); //subscribeEvents 13
						reqValueList.add((String)amlData.get(2)); //alertId 14
						
						api.setReqValueList(reqValueList);	
						
						
						String res = "";

						api.setRequestBodyData();
						
						requestbody=api.getRequestBody();
						
						Logger.log("Pooling requestbody :" + requestbody+":", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
						
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
							
							Logger.log("Pooling res : " + res , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
							
							
							formattedSOAPResponse = res;
							Logger.log("Pooling Output String :"+formattedSOAPResponse, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);	
						}
						
						if(res!=null &&  !"".equals(res))
						{
							try 
							{
								HashMap<String, String> parsedResponse = new HashMap<String, String>();
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
								ArrayList<String> reqData = new ArrayList<String>();
								reqData.add(res);
								parsedResponse = trjsonp.readJSONRequestData(reqData);
								
								String header=(String)parsedResponse.get("header");
								String responsePayload=(String)parsedResponse.get("responsePayload");
								
								//Header data parse start here
								reqData = new ArrayList<String>();
								parsedResponse = new HashMap<String, String>();
								reqData.add(header);
								parsedResponse = trjsonp.readJSONRequestData(reqData);
								String statusDescription=(String)parsedResponse.get("statusDescription");
								
								Logger.log("AML Pooling  statusDescription " + statusDescription , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
								//Header data parse end here
								
								if(statusDescription!=null && "Success".equals(statusDescription))
								{
									//responsePayload data parse start here
									reqData = new ArrayList<String>();
									parsedResponse = new HashMap<String, String>();
									reqData.add(responsePayload);
									parsedResponse = trjsonp.readJSONRequestData(reqData);
									String alertId=(String)parsedResponse.get("alertId");
									String alertMessage=(String)parsedResponse.get("alertMessage");
									String screeningStep=(String)parsedResponse.get("screeningStep");
									String screeningStatus=(String)parsedResponse.get("screeningStatus");
									String screeningFinding=(String)parsedResponse.get("screeningFinding");
									Logger.log("AML Pooling alertId " + alertId + " alertMessage "+ alertMessage + " screeningStep "+screeningStep + " screeningStatus "+screeningStatus + " screeningFinding "+screeningFinding , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
									//responsePayload data parse end here
									
									ArrayList<String> KcbAMLPoolingData = new ArrayList<String>();
									int KcbAMLPoolingInsertId				= -1;
									Logger.log("KcbAMLPoolingData 1:: " + KcbAMLPoolingData, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
									
									try 
									{
										
										KcbAMLPoolingData.add(groupId);								//0
										KcbAMLPoolingData.add((String)amlData.get(1));				//1
										KcbAMLPoolingData.add(requestbody);							//2
										KcbAMLPoolingData.add(res);									//3
										KcbAMLPoolingData.add(alertId);								//4
										KcbAMLPoolingData.add(alertMessage);						//5
										KcbAMLPoolingData.add(screeningStep);						//6
										KcbAMLPoolingData.add(screeningStatus);						//7
										KcbAMLPoolingData.add(screeningFinding);					//8
										KcbAMLPoolingData.add(statusDescription);         			//9
										KcbAMLPoolingData.add((String)amlData.get(3));    			//10
										if(screeningStatus!=null && "Open".equals(screeningStatus))
											KcbAMLPoolingData.add("N");    							//11
										else
											KcbAMLPoolingData.add("Y");    							//11
										Logger.log("KcbAMLPoolingData 1:: " + KcbAMLPoolingData, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
										
										Logger.log("Before Insert KcbAMLPoolingInsertId:: "+KcbAMLPoolingInsertId , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
									
										KcbAMLPoolingInsertId=insertAMLPoolingData(KcbAMLPoolingData);
										
										Logger.log("After Insert KcbAMLPoolingInsertId:: "+KcbAMLPoolingInsertId , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);

									}
									catch (Exception e) 
									{
										Logger.log("Error " + e.getMessage(), "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.CRITICAL,groupId);	
									}
									
									poolingResMap.put("status", statusDescription);
									poolingResMap.put("screeningStatus", screeningStatus);
									poolingResMap.put("screeningFinding", screeningFinding);
									Logger.log("Success Map poolingResMap :: "+poolingResMap , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
								
								}
								else
								{
									poolingResMap.put("status", statusDescription);
									poolingResMap.put("screeningStatus", "");
									poolingResMap.put("screeningFinding", "");
									Logger.log("Failure Map poolingResMap :: "+poolingResMap , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
								}
							} 
							catch (Exception e) 
							{
								Logger.log("Error in reading response " + res + "\n api : " + api.toString(), "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.CRITICAL,groupId);	
							}
						}
						else
						{
							poolingResMap.put("status", "NORESPONSE");
							poolingResMap.put("screeningStatus", "");
							poolingResMap.put("screeningFinding", "");
							Logger.log("NORESPONSE Map poolingResMap :: "+poolingResMap , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
						}
				
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
			}
			
			return poolingResMap;
		}

		private ArrayList<String> postFundTransfer(ArrayList<String> fundTransferData)
		{
			String groupId="KCB";
			String requestbody="",formattedSOAPResponse="";
			
			Date date = new Date();  
			
	        Timestamp ts1=new Timestamp(date.getTime());
			Long timestampVal=ts1.getTime();
			Logger.log("timestampVal :"+timestampVal, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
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
					Logger.log( "4003 Error in GMTInsertTransaction   ", "KCFundTransfer.java","KCFundTransfer", t, Logger.CRITICAL, groupId);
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
					Logger.log(" Api  properties not found  GMTInsertTransaction : " , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
				}
				
				
				reqPropertyMap.put("Content-Type", "application/json");
				reqPropertyMap.put("accept", "application/json");
				reqPropertyMap.put("Authorization", "Bearer "+authtoken);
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
						//reqValueList.add(messageID); //retrievalRefNumber 25
						reqValueList.add(fundTransferData.get(1)); //retrievalRefNumber 25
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
						
						Logger.log("requestbody :" + requestbody+":", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
						
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
							
							Logger.log("res : " + res , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
							
							
							formattedSOAPResponse = res;
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);	
						}
				
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
			}
			
			ArrayList<String> reqresp=new ArrayList<String>();
			reqresp.add(requestbody);
			reqresp.add(formattedSOAPResponse);
			return reqresp;
		}
		
		public void processKcbFundTransferDaemon()
		{
			String groupId="KCB";
			//String isAmlFlag = EnvProperties.getPropertyValue("IS_AML_ON") == null ? "" : EnvProperties.getPropertyValue("IS_AML_ON");
			String isAmlFlag="";
			ArrayList daemonResult = new ArrayList();
			String daemonStatus = "0", daemonIsActive = "N";
			try
			{
				daemonResult = checkDaemonStatus(groupId, "KCB_FUND_TRANSFER_DAEMON");
			}
			catch(Exception e)
			{
				Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "KCBFundTransfer.java", "KCBFundTransfer", e, Logger.CRITICAL, groupId);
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
			
			Logger.log("KCB_FUND_TRANSFER_DAEMON Daemon() >> Status " + daemonStatus + " KCB_FUND_TRANSFER_DAEMON Daemon Active " + daemonIsActive, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO, groupId);
			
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
					Logger.log("Error in getKcbRecord", "KCBFundTransfer.java", "KCBFundTransfer", t, Logger.CRITICAL,groupId);
				}
				
				GroupController grpCntrl 	= new GroupController();
				ArrayList groupServiceData = new ArrayList<>();
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(groupId);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getGroupServiceList()  ", "KCBFundTransfer.java","KCBFundTransfer", t, Logger.CRITICAL,groupId);
				}
				
				if(groupServiceData != null && groupServiceData.size() > 0)
				{
					String[] temp = (String[])groupServiceData.get(0);
					
					isAmlFlag = temp[39] == null ? "" : temp[39];
				}
					
				
				authtoken=(String)getAuthToken(groupId);
				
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
							String loginId				= temp[26] == null ? "" : temp[26];
							
							String postAMLScreeningStatus="";
							String fundTransferAPICall="N";
							
							if(isAmlFlag!=null && "Y".equals(isAmlFlag))
							{
								ArrayList<String> amlData=new ArrayList<String>();
								amlData.add(debitAmount);//0
								amlData.add(debitCurr);//1
								amlData.add(debitCountry);//2
								amlData.add(userFullName);//3
								amlData.add(sendIdType);//4
								amlData.add(debitCountry);//5
								amlData.add(ordBank);//6
								amlData.add(recvCountry);//7
								amlData.add(recvCountry);//8
								amlData.add(recvBankName);//9
								amlData.add(recvCountry);//10
								amlData.add(recvIdValue);//11
								amlData.add(recvIdType);//12
								amlData.add(recAccHolName);//13
								amlData.add(sendIdType);//14
								amlData.add(sendIdValue);//15
								amlData.add(sendIdIssuer);//16
								amlData.add(sendIdExpDate);//17
								amlData.add(dob);//18
								amlData.add(occupationName);//19
								amlData.add(purposeDesc);//20
								amlData.add(relationship);//21
								amlData.add(groupId);//22
								amlData.add(loginId);//23
								amlData.add(rgtn);//24
								
								HashMap<String,String> postAMLScreeningResponse = new HashMap<String,String>();
								
								try
								{
									postAMLScreeningResponse = (HashMap<String,String>)postAMLScreening(amlData);
								}
								catch (Exception e)
								{
									Logger.log("Error in parsing postAMLScreening Response : "+e.getMessage(), "KCBFundTransfer", "KCBFundTransfer", e, Logger.CRITICAL,groupId);
								}
								
								postAMLScreeningStatus=(String)postAMLScreeningResponse.get("status");
								String alertId=(String)postAMLScreeningResponse.get("alertId");
								String screeningStatus=(String)postAMLScreeningResponse.get("screeningStatus");
								
								Logger.log("After API postAMLScreeningStatus :"+postAMLScreeningStatus, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
								Logger.log("After API alertId :"+alertId, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
								Logger.log("After API screeningStatus :"+screeningStatus, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
								
								
								
								if(postAMLScreeningStatus!=null && "Success".equals(postAMLScreeningStatus) && "".equals(alertId))
								{
									fundTransferAPICall="Y";
								}
								else if(postAMLScreeningStatus!=null && "Success".equals(postAMLScreeningStatus) && !"".equals(alertId) && "Closed".equals(screeningStatus))
								{
									fundTransferAPICall="Y";
								}
								else if(postAMLScreeningStatus!=null && "Success".equals(postAMLScreeningStatus) && !"".equals(alertId) && "Redflag".equals(screeningStatus))
								{
									fundTransferAPICall="N";
									int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","301");
									Logger.log("updateStatus :"+updateStatus+" Transaction Closed ", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
								}
								else 
								{
									fundTransferAPICall="N";
								}
							}	
							else
							{
								fundTransferAPICall="Y";
							}
							
							if(postAMLScreeningStatus!=null && "Y".equals(fundTransferAPICall))
							{

									Logger.log(" sendLoginId :" + sendLoginId +"\ndebitAmount :" + debitAmount +"\n debitRef :"+ debitRef  +"\n ordBank :"+ ordBank  +"\n debitCurr :"+ debitCurr  +"\n creditCurr :"+ creditCurr  +"\n dateTime :"+ dateTime  +"\n creAmt :"+ creAmt  +"\n recvBankName :"+ recvBankName  +"\n userFullName :"+ userFullName  +"\n recAccHolName :"+ recAccHolName  +"\n decAccNo :"+ decAccNo  +"\n creAccNo :"+ creAccNo, "KCBFundTransfer", "KCBFundTransfer", null, Logger.INFO,groupId);
									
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
									
									try
									{
											
											
										
											ArrayList<String> getPostFundTransferResponse=(ArrayList<String>)postFundTransfer(postData);
											Logger.log(" getPostFundTransferResponse :" + getPostFundTransferResponse, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
											
											if(getPostFundTransferResponse.size()>0)
											{
												com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
												String responseValue=(String)getPostFundTransferResponse.get(1);
												if(responseValue.contains("transactionInfo"))
												{
													try
													{
														ArrayList<String> ReqData = new ArrayList<String>();
														ReqData.add(responseValue);
														Map responseHm = trjsonp.readJSONRequestData(ReqData);
														
														
														String header = (String)responseHm.get("header");
														Logger.log("header :"+header, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														ArrayList<String> headerData = new ArrayList<String>();
														headerData.add(header);
														Map headerResponseHm = trjsonp.readJSONRequestData(headerData);
														
														String statusDescription=(String)headerResponseHm.get("statusDescription");
														Logger.log("statusDescription :"+statusDescription, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														
														String responsePayload		= (String)responseHm.get("responsePayload");
														Logger.log("responsePayload :"+responsePayload, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														
														ArrayList<String> ReqData1 = new ArrayList<String>();
														ReqData1.add(responsePayload);
														Map responseHm1 = trjsonp.readJSONRequestData(ReqData1);
														String transactionInfo = (String)responseHm1.get("transactionInfo");
														Logger.log("transactionInfo :"+transactionInfo, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														
														ArrayList<String> ReqData2 = new ArrayList<String>();
														ReqData2.add(transactionInfo);
														Map responseHm2 = trjsonp.readJSONRequestData(ReqData2);
														String transactionID=(String)responseHm2.get("transactionID");
														String convertRule=(String)responseHm2.get("convertRule");
														String currentBalance=(String)responseHm2.get("currentBalance");
														String availableBalance=(String)responseHm2.get("availableBalance");
														String beneficiaryName=(String)responseHm2.get("beneficiaryName");		
														Logger.log("transactionID  :"+transactionID+" convertRule  :"+convertRule+" currentBalance  :"+currentBalance+" availableBalance  :"+availableBalance+" beneficiaryName  :"+beneficiaryName, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														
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
														KcbFundTransferData.add(statusDescription);         			//9
														KcbFundTransferData.add(rgtn);         							//10
														
														try
														{
															KcbFundTransferDataInsertId = insertFundTransferData(KcbFundTransferData);
														}
														catch(Throwable t)
														{
															KcbFundTransferDataInsertId = -1;
															Logger.log(" Error in calling insertFundTransferData : ", "KCBFundTransfer", "KCBFundTransfer", t, Logger.CRITICAL,groupId);
														}

														if(KcbFundTransferDataInsertId != -1 )
														{
															Logger.log(" insertFundTransferData Record inserted Successfully ", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
															int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","203");
															Logger.log("updateStatus : "+updateStatus, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														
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
															Logger.log(" Fail to insert insertFundTransferData Record ", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														}
														
													}
													catch (Exception e)
													{
														Logger.log("Error in parsing insertFundTransferData Response : ", "KCBFundTransfer.java", "KCBFundTransfer", e, Logger.CRITICAL,groupId);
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
														Logger.log("header :"+header, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														ArrayList<String> headerData = new ArrayList<String>();
														headerData.add(header);
														Map headerResponseHm = trjsonp.readJSONRequestData(headerData);
														
														String statusDescription=(String)headerResponseHm.get("statusDescription");
														Logger.log("statusDescription :"+statusDescription, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														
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
														KcbFundTransferData.add(statusDescription);         			//9
														KcbFundTransferData.add(rgtn);         							//10
														

														try
														{
															KcbFundTransferDataInsertId = insertFundTransferData(KcbFundTransferData);
														}
														catch(Throwable t)
														{
															KcbFundTransferDataInsertId = -1;
															Logger.log(" Error in calling insertFundTransferData : ", "KCBFundTransfer.java", "KCBFundTransfer", t, Logger.CRITICAL,groupId);
														}

														if(KcbFundTransferDataInsertId != -1 )
														{
															Logger.log(" insertFundTransferData Record inserted Successfully ", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
															int updateStatus=updateTransactionStatusDetails(rgtn,"KCB","204");
															Logger.log("updateStatus : "+updateStatus, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														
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
															Logger.log(" Fail to insert insertFundTransferData Record ", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
														}
														
													}
													catch (Exception e)
													{
														Logger.log("Error in parsing insertFundTransferData Response : ", "KCBFundTransfer.java", "KCBFundTransfer", e, Logger.CRITICAL,groupId);
													}
												}
										}
									}
									catch (Exception e)
									{
										Logger.log(" Error Inner : " + e, "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.CRITICAL,groupId);
									}
							}
							else
							{
								Logger.log("Alert Id is not blank or screeningStatus open for this reasion not call fund transfer", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
							}
							
						}
					}
			}
			else
			{
				Logger.log(" Daemon Stop ", "KCBFundTransfer.java", "KCBFundTransfer", null, Logger.INFO,groupId);
			}
			
		}

}
