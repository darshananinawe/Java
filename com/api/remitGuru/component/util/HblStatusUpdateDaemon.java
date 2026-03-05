package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class HblStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public int updateHblViewTxnStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	HblTransactionDetails SET				");
			updQry.append("			hblStatusCode				= ? ,		");//3
			updQry.append("			hblStatus					= ? ,		");//4
			updQry.append("			statusCode					= ? ,		");//5
			updQry.append("			subStatusCode				= ? ,		");//6
			updQry.append("			iscancelled					= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);			
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateHblViewTxnStatus"+updateResult, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateHblViewTxnStatus"+updateResult, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int updateTransactionCancelFromGatewayStatus (String groupId,String strUserId,String rgtn)
	{
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		ArrayList<String[]> rgtnData = new ArrayList<String[]>();
		int cancelresult=-1;
		try
		{
			rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
				intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
				agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
				 subStatusCode = "", convSendAmount = "",sendModeCode = "",programCode = "";
		
		if(rgtnData != null && rgtnData.size() > 0)
		{
			String [] temp1	= (String [])rgtnData.get(0);			
			
			roleId 				= temp1[59] == null ? "" : temp1[59];
			
			sendCountryCode 	= temp1[5] == null ? "" : temp1[5];
			sendCurrencyCode 	= temp1[6] == null ? "" : temp1[6];
			recvCountryCode 	= temp1[24] == null ? "" : temp1[24];
			recvCurrencyCode 	= temp1[25] == null ? "" : temp1[25];
			sendAmount 			= temp1[7] == null ? "" : temp1[7];
			convSendAmount		= temp1[87] == null ? "" : temp1[87];
			convRate			= temp1[57] == null ? "" : temp1[57]; //temp[65] == null ? "" : temp[65];
			sendModeCode 		= temp1[8] == null ? "" : temp1[8];
			programCode			= temp1[26] == null ? "" : temp1[26];
		}
		
		GroupRiskLimitController grl = new GroupRiskLimitController();
		String limitApplicableFlag =  "P";
		limitApplicableFlag = grl.checkLimitApplicableFlag(groupId);
		
		String limitWithFeeFlag =  "N";
		limitWithFeeFlag = grl.getLimitWithFeeFlag(groupId);
		
		ArrayList<String> transactionData = new ArrayList<String>();

		transactionData.add(rgtn);//0
		transactionData.add(groupId);//1
		transactionData.add(strUserId);//2
		transactionData.add(strUserId);//3
		transactionData.add(roleId);//4
		transactionData.add(sendCountryCode);//5
		transactionData.add(sendCurrencyCode);//6
		transactionData.add(recvCountryCode);//7
		transactionData.add(recvCurrencyCode);//8
		
		if("N".equals(limitWithFeeFlag))
		{
			transactionData.add(convSendAmount);//9
		}
		else
		{
			transactionData.add(sendAmount);//9
		}
		
		transactionData.add(sendModeCode);//10
		transactionData.add(programCode);//11
		
		cancelresult	= -1;
		
		try
		{
			cancelresult  = txnQueryCntrl.updateTransactionCancelFromGatewayStatus(transactionData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "hblStatusUpdateDaemon.java","hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
		}
		return cancelresult;
	}
	
	public ArrayList getTransactionStatusDetailsLists(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("		a.txnRefNo,				");//0
		query.append("		b.statusCode,			");//1
		query.append("		c.description,			");//2
		query.append("		b.updatedDate,			");//3
		query.append("		a.rgtn	,				");//4
		query.append("		a.payModeType1,			");//5
		query.append("		d.hblStatus,			");//6
		query.append("		d.hblRefNo,				");//7
		query.append("		d.hblStatusCode,		");//8
		query.append("		a.sendUserId,			");//9
		query.append("		d.benefitResponseCode,	");//10
		query.append("		d.i2cResponseCode,		");//11
		query.append("		d.benefitResultStatus,	");//12
		query.append("		a.receiveModeCode		");//13
		query.append(" FROM							");
		query.append("		Transactions a,						");
		query.append("		TransactionStatusDetails b,			");
		query.append("		HblTransactionDetails d,		");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND	a.rgtn = d.rgtn					");
		query.append("		AND	b.rgtn = d.rgtn					");
		query.append("		AND b.statusCode = c.statusCode 	");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND b.statusCode in ('152')			");
		query.append("		AND b.recordStatus = 'A'			");
		query.append("		AND a.PROCESSINGPARTNER = 'HBL'		");
		query.append("		AND d.iscancelled = 'N'				");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getHblCreateTransactionDetails(String groupId,String userId,String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("		createdDate				");//0
		query.append(" FROM							");
		query.append("		hblCreateTransactionReqRes ");
		query.append(" WHERE						");
		query.append("			rgtn		 = ?	");
		query.append("		AND	userId	= ?			");
		query.append("		AND	groupId = ?			");
		query.append(" ORDER BY createdDate desc	");
	
		params.add(rgtn);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHblCreateTransactionDetails", "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void callHblStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "HBL_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("HBL_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("HBL_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			HblIntegration hblIntegrations = new HblIntegration();
			HashMap<String, String> resMap = new HashMap<String, String>();
			
			String txnRefNo ="",rgtn = "", tpQuoteId = "", statusCode = "",strUserId = "";
			String benefitResponseCode = "",i2cResponseCode = "",benefitResultStatus = "",tpTxnStatusCode="";
				
			String hblStatus="",hblRefNo="",hblStatusCode="",recvModeCode="";
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						statusCode			= temp[1] == null ? "" : temp[1];
						rgtn				= temp[4] == null ? "" : temp[4];
						hblStatus			= temp[6] == null ? "" : temp[6].trim();
						hblRefNo			= temp[7] == null ? "" : temp[7].trim();
						hblStatusCode		= temp[8] == null ? "" : temp[8].trim();
						strUserId			= temp[9] == null ? "" : temp[9];
						benefitResponseCode	= temp[10] == null ? "" : temp[10];
						i2cResponseCode		= temp[11] == null ? "" : temp[11];
						benefitResultStatus	= temp[12] == null ? "" : temp[12];
						recvModeCode		= temp[13] == null ? "" : temp[13];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+txnRefNo+  " hblRefNo :"+hblRefNo  +" hblStatus : "+hblStatus + " hblStatusCode :"+hblStatusCode, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId);	
					
					//check time difference 
					
					RGUtil rgUtilObj= new RGUtil();
					ArrayList usCreateTxnData = new ArrayList();
					int timeDiffrence=0;
					int statusCheck=600;
					String usCreateTxnDate="";
					
					String statusCheckInterval 	= EnvProperties.getPropertyValue("HBL_STATUS_CHECK_INTERVAL") == null ? "600" : EnvProperties.getPropertyValue("HBL_STATUS_CHECK_INTERVAL"); 
					
					if (null != statusCheckInterval && !"".equalsIgnoreCase(statusCheckInterval))
					{
						statusCheck = Integer.parseInt(statusCheckInterval); 
					}
					
					SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
					String currentTimeStamp = sdf1.format(new Date());
					
					try
					{
						usCreateTxnData  = getHblCreateTransactionDetails(groupId,strUserId,rgtn);
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: Could Not Get Records By getHblCreateTransactionDetails  : ", "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
					}
					
					if(usCreateTxnData != null &&  usCreateTxnData.size() > 0)
					{
						String [] temp1		= (String [])usCreateTxnData.get(0);
						try
						{
							usCreateTxnDate	= temp1[0] == null ? "" : temp1[0];
						}
						catch(Throwable t)
						{
							Logger.log("ERROR: error in reading getHblCreateTransactionDetails Records: ", "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL);
						}
					}
					
					Logger.log("getHblCreateTransactionDetails :"+txnRefNo+",usCreateTxnDate :"+usCreateTxnDate+",currentTimeStamp :"+currentTimeStamp+",statusCheck :"+statusCheck, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId);
					
					if (!"".equalsIgnoreCase(usCreateTxnDate) && !"".equalsIgnoreCase(currentTimeStamp))
					{
						timeDiffrence=rgUtilObj.calculateTimeDifference(usCreateTxnDate,currentTimeStamp,"yyyy-MM-dd HH:mm:ss.SSS",groupId);
					
						Logger.log("getUsiMoneyCreateTransactionDetails :"+txnRefNo+",timeDiffrence :"+timeDiffrence, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId);

						if (timeDiffrence<statusCheck)
						{
							continue;
						}
					}
					
					if(null!=txnRefNo && !"".equals(txnRefNo) &&  null!=hblRefNo && !"".equals(hblRefNo))
					{
						//need to call HBL Cancel API for below res codes
						String failedResCodes = EnvProperties.getPropertyValue("HBL_FAILED_TXN_RES_CODES") == null ? "" : EnvProperties.getPropertyValue("HBL_FAILED_TXN_RES_CODES"); 
						//consider successful
						String sucResCodes = EnvProperties.getPropertyValue("HBL_SUCCESS_TXN_RES_CODES") == null ? "" : EnvProperties.getPropertyValue("HBL_SUCCESS_TXN_RES_CODES"); 
						//direct Cancel no need to call HBL Cancel API
						String txnRejectedResCodes = EnvProperties.getPropertyValue("HBL_REJECT_TXN_RES_CODES") == null ? "" : EnvProperties.getPropertyValue("HBL_REJECT_TXN_RES_CODES"); 

						String responseCode="",responseMessage="",hblTxnStatusCode="",hblTxnStatusDes="";

						ArrayList accStatusReq=new ArrayList();
						accStatusReq.add(groupId);
						accStatusReq.add("-7");
						accStatusReq.add(rgtn);
						accStatusReq.add(hblRefNo);//need discussion
						
						try
						{
							resMap = hblIntegrations.hblTransactionStatus(accStatusReq);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling HBLpay viewTransactionStatus API for txnRef : "+hblRefNo , "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
							
						if(null != resMap && resMap.size() > 0)
						{	
							responseCode			=  resMap.get("responseCode") 		== null ? "" : resMap.get("responseCode");
							responseMessage			=  resMap.get("responseMessage") 	== null ? "" : resMap.get("responseMessage");
							hblTxnStatusCode 		=  resMap.get("hblTxnStatusCode") 	== null ? "" : resMap.get("hblTxnStatusCode");
							hblTxnStatusDes 		=  resMap.get("hblTxnStatusDes") 	== null ? "" : resMap.get("hblTxnStatusDes").trim();
						}
						
						Logger.log("hblTransactionStatus API Response:"+rgtn+",hblRefNo :"+hblRefNo+  ",hblTxnStatusCode :"+hblTxnStatusCode  +",responseCode : "+responseCode+","+responseMessage, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId);
						
						if(!"".equals(responseCode))
						{
							ArrayList txnUpData=new ArrayList();
							
							String upStaCode="152",upSubStaCode="",iscancelled="N";

							if(sucResCodes.indexOf(","+responseCode+",") > -1)
							{
								if (("0".equalsIgnoreCase(hblTxnStatusCode) && "DC".equalsIgnoreCase(recvModeCode)) || ("1".equalsIgnoreCase(hblTxnStatusCode) && "CP".equalsIgnoreCase(recvModeCode)))
								{
									upStaCode="203";
									int updateReult= -1;
									txnUpData = new ArrayList();
						
									txnUpData.add(groupId);
									txnUpData.add(rgtn);
									txnUpData.add(upStaCode);
									txnUpData.add(strUserId);
						
									try
									{
										updateReult = txnQueryCntrl.updateTransactionStatus(txnUpData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
						
									Logger.log("UpdateTransactionStatus: " +rgtn + ",updated in TransactionStatus is :"+updateReult, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId);
										
									if(updateReult > 0)
									{
											EventHandler eh = new EventHandler();
											eh.setGroupId(groupId);
											eh.setUserId(strUserId);
											eh.setRgtn(rgtn);
											eh.setEventName("MAIL_TXN_STATUS_203");
											eh.raiseEvent();
											eh.setEventName("SMS_TXN_STATUS_203");
											eh.raiseEvent();
									}
								}
								else if("4".equalsIgnoreCase(hblTxnStatusCode) && ("DC".equalsIgnoreCase(recvModeCode) || "CP".equalsIgnoreCase(recvModeCode)))
								{
									int limitReset = -1;
									upStaCode="301";
									upSubStaCode="30101";
									iscancelled="Y";	 
								
									try
									{
										limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransactionCancelFromGatewayStatus for rgtn  : " + rgtn, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("HBL Status CANCEL updateTransactionCancelFromGatewayStatus"+limitReset, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
								}
								
								txnUpData = new ArrayList();
								int updResult = -1;
								
								txnUpData.add(groupId);			//0
								txnUpData.add(strUserId);		//1
								txnUpData.add(rgtn);			//2
								txnUpData.add(hblTxnStatusCode);//3
								txnUpData.add(hblTxnStatusDes);	//4
								txnUpData.add(upStaCode);		//5
								txnUpData.add(upSubStaCode);	//6
								txnUpData.add(iscancelled);		//7 is cancelled
								txnUpData.add("-7");			//8 UpdatedBy
								
								try
								{
									updResult = updateHblViewTxnStatus(txnUpData);//tfcntrl.
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateHblViewTxnStatus for ref no : " + txnRefNo+":"+upStaCode, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								Logger.log("Update Txn Status in updateHblViewTxnStatus"+upStaCode+" & "+hblTxnStatusCode+"-Updated:"+updResult+",iscancelled:"+iscancelled, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
							else if(failedResCodes.indexOf(","+responseCode+",") > -1)
							{
								//call HBl Cancel API
								
								ArrayList hblCancelReq=new ArrayList();
								HashMap<String, String> hblCancelApiRes =new HashMap<>();
								String cancelApiResponseCode="",cancelApiResponseMessage="";
								hblCancelReq.add(groupId);
								hblCancelReq.add("-7");
								hblCancelReq.add(rgtn);
								hblCancelReq.add(rgtn);
								
								try
								{
									hblCancelApiRes = hblIntegrations.hblCancelTransaction(hblCancelReq);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling HBL hblCancelTransaction API for txnRef : "+hblRefNo , "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
									
								if(null != hblCancelApiRes && hblCancelApiRes.size() > 0)
								{	
									cancelApiResponseCode		=  hblCancelApiRes.get("responseCode") 		== null ? "" : hblCancelApiRes.get("responseCode");
									cancelApiResponseMessage	=  hblCancelApiRes.get("responseMessage") 	== null ? "" : hblCancelApiRes.get("responseMessage");
								}
								
								Logger.log("hblCancelTransaction "+rgtn+"-response:"+cancelApiResponseCode+","+cancelApiResponseMessage, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
								
								if ("0000".equalsIgnoreCase(cancelApiResponseCode))
								{
									int limitReset = -1;
									
									try
									{
										limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransactionCancelFromGatewayStatus for rgtn  : " + rgtn, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("HBL Status CANCEL updateTransactionCancelFromGatewayStatus"+limitReset, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

									txnUpData = new ArrayList();
									
									int updResult = -1;
									
									txnUpData.add(groupId);				//0
									txnUpData.add(strUserId);			//1
									txnUpData.add(rgtn);				//2
									txnUpData.add(responseCode);		//3
									txnUpData.add(responseMessage);		//4
									txnUpData.add("301");				//5
									txnUpData.add("30101");				//6
									txnUpData.add("Y");					//7 is cancelled
									txnUpData.add("-7");				//8 UpdatedBy
									
									try
									{
										updResult = updateHblViewTxnStatus(txnUpData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateHblViewTxnStatus for ref no : " + txnRefNo+":"+"301", "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("Update cancel status in HblTransactionDetails "+rgtn+"-Updated:"+updResult+","+cancelApiResponseCode+","+cancelApiResponseMessage, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
								}
							}
							else if (txnRejectedResCodes.indexOf(","+responseCode+",") > -1)
							{
								int limitReset = -1;
								try
								{
									limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransactionCancelFromGatewayStatus for rgtn  : " + rgtn, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("HBL Status CANCEL updateTransactionCancelFromGatewayStatus"+limitReset, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

								txnUpData = new ArrayList();
								
								int updResult = -1;
								
								txnUpData.add(groupId);				//0
								txnUpData.add(strUserId);			//1
								txnUpData.add(rgtn);				//2
								txnUpData.add(responseCode);		//3
								txnUpData.add(responseMessage);		//4
								txnUpData.add("301");				//5
								txnUpData.add("30101");				//6
								txnUpData.add("Y");					//7 is cancelled
								txnUpData.add("-7");				//8 UpdatedBy
								
								try
								{
									updResult = updateHblViewTxnStatus(txnUpData);//tfcntrl.
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateHblViewTxnStatus for ref no : " + txnRefNo+":"+"301", "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								Logger.log("Update cancel status in HblTransactionDetails "+rgtn+"-Updated:"+updResult+","+responseCode+","+responseMessage, "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
						}
					}
				}
			}	
		}
		else
		{
			Logger.log("HBL TransactionStatus Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO, groupId);
		}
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
			Logger.log("Error in checkDaemonStatus",  "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		HblStatusUpdateDaemon daemon = new HblStatusUpdateDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						HblStatusUpdateDaemon terraDeamon = new HblStatusUpdateDaemon();
					
						terraDeamon.callHblStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "hblStatusUpdateDaemon.java", "hblStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
