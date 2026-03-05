package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class MoneygramStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public int updateMoneygramViewTxnStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
			updQry.append("			mgTxnStatus					= ? ,		");//3
			updQry.append("			islookup					= ? ,		");//4
			updQry.append("			statusCode					= ? ,		");//5
			updQry.append("			subStatusCode				= ? ,		");//6
			updQry.append("			lookupError					= ? ,		");//7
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
				Logger.log("Error in updateMoneygramViewTxnStatus"+updateResult, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateMoneygramViewTxnStatus"+updateResult, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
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
		query.append("		d.mgSessionId,			");//6
		query.append("		d.mgTxnNo,				");//7
		query.append("		d.readyToCommit,		");//8
		query.append("		a.sendUserId,			");//9
		query.append("		d.benefitResponseCode,	");//10
		query.append("		d.i2cResponseCode,		");//11
		query.append("		d.benefitResultStatus,	");//12
		query.append("		d.recvModeCode,			");//13
		query.append("		d.paymentStatus,		");//14
		query.append("		a.PROCESSINGPARTNER		");//15
		query.append(" FROM							");
		query.append("		Transactions a,						");
		query.append("		TransactionStatusDetails b,			");
		query.append("		MoneygramTransactionDetails d,		");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND	a.rgtn = d.rgtn					");
		query.append("		AND	b.rgtn = d.rgtn					");
		query.append("		AND b.statusCode = c.statusCode 	");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND b.statusCode in ('152')			");
		query.append("		AND d.readyToCommit ='true'			");
		query.append("		AND b.recordStatus = 'A'			");
		//query.append(" AND a.bookingDate BETWEEN ? AND ? 		");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		/*params.add((String)txnData.get(1)+" 00:00:00");
		paramTypes.add(0);
		params.add((String)txnData.get(2)+" 23:59:59");
		paramTypes.add(0);*/
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void callMoneygramStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "MONEYGRAM_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("MONEYGRAM_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("MONEYGRAM_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			MoneygramIntegration mgIntegrations = new MoneygramIntegration();
			HashMap<String, String> resMap = new HashMap<String, String>();
			
			String rgtn = "", statusCode = "",strUserId = "",txnRefNo="";
			String benefitResponseCode = "",i2cResponseCode = "",benefitResultStatus = "",tpTxnStatusCode="",paymentStatus = "";
				
			String mgSesId="",mgTxnId="",readyToCommit="",faultcode="",moneygramTxnStatus="",recvMode="",procPartner = "";
			String lookupSendAmount="",sendCurrency="",totalSendFees="";
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						statusCode			= temp[1] == null ? "" : temp[1];
						rgtn				= temp[4] == null ? "" : temp[4];
						mgSesId				= temp[6] == null ? "" : temp[6];
						mgTxnId				= temp[7] == null ? "" : temp[7];
						readyToCommit		= temp[8] == null ? "" : temp[8].trim();
						strUserId			= temp[9] == null ? "" : temp[9];
						benefitResponseCode	= temp[10] == null ? "" : temp[10];
						i2cResponseCode		= temp[11] == null ? "" : temp[11];
						benefitResultStatus	= temp[12] == null ? "" : temp[12];
						recvMode			= temp[13] == null ? "" : temp[13];
						procPartner 		= temp[15] == null ? "" : temp[15];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+txnRefNo+  " mgTxnId :"+mgTxnId  +" statusCode : "+statusCode + " tpTxnStatusCode :"+tpTxnStatusCode+ " procPartner :"+procPartner, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO,groupId);	
					
					String apiCallFlag = "";
					
					if(!"MONEYGRAM".equalsIgnoreCase(procPartner))
					{
						continue;
					}
					
					
					if(null!=mgTxnId && !"".equals(mgTxnId))
					{
						ArrayList accStatusReq=new ArrayList();
						
						accStatusReq.add(groupId);
						accStatusReq.add(strUserId);
						accStatusReq.add(mgTxnId);
						accStatusReq.add(rgtn);	
						accStatusReq.add("S");//lookupType	
						try
						{
							resMap = mgIntegrations.moneygramDetailLookup(accStatusReq);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling MG moneygramDetailLookup API for txnRef : "+mgTxnId , "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
							
						if (null != resMap && resMap.size() > 0)
						{
							Logger.log("Inside parsedResponse is not null for userId  :" + strUserId, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.DEBUG,groupId);
							
							faultcode 				= resMap.get("ac:errorString") == null ? ""  : resMap.get("ac:errorString");
							moneygramTxnStatus 		= resMap.get("ac:transactionStatus") == null ? ""  : resMap.get("ac:transactionStatus");
							lookupSendAmount 		= resMap.get("ac:sendAmount") == null ? ""  : resMap.get("ac:sendAmount");
							sendCurrency 			= resMap.get("ac:sendCurrency") == null ? ""  : resMap.get("ac:sendCurrency");
							totalSendFees 			= resMap.get("ac:totalSendFees") == null ? ""  : resMap.get("ac:totalSendFees");
							
						}
						
						Logger.log("moneygramDetailLookup API Response:rgtn "+rgtn+"mgRefNo :"+mgTxnId+  ",moneygramTxnStatus :"+moneygramTxnStatus, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO,groupId);

						if(null != moneygramTxnStatus && !"".equals(moneygramTxnStatus))
						{
							ArrayList txnUpData=new ArrayList();
							String upStaCode="152",upSubStaCode="";
							
							if("RECVD".equalsIgnoreCase(moneygramTxnStatus) && "152".equals(statusCode) && (("00".equals(benefitResponseCode) && ("CAPTURED".equals(benefitResultStatus) || "SUCCESS".equals(benefitResultStatus))) || "00".equals(i2cResponseCode) || "SUCCESS".equalsIgnoreCase(paymentStatus) || "BPI".equals(groupId) || "SDD".equals(groupId) || "MBME".equals(groupId)))
							{
								upStaCode="203";
								
								int updateReult= -1;
								txnUpData = new ArrayList();
								txnUpData.add(groupId);
								txnUpData.add(rgtn);
								txnUpData.add(upStaCode);//amount delivered
								txnUpData.add(strUserId);
				
								try
								{
									updateReult = txnQueryCntrl.updateTransactionStatus(txnUpData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
				
								Logger.log("Update Txn Status 3000 in moneygramTransactionDetails: " +rgtn + ",updated in TransactionStatus is :"+updateReult, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO,groupId);
								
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
							else if ("AFR".equalsIgnoreCase(moneygramTxnStatus) && ("DC".equalsIgnoreCase(recvMode) || "MW".equalsIgnoreCase(recvMode)))
							{
								ArrayList <String> exData = new ArrayList <String>();

								exData.add(groupId);
								exData.add(strUserId);
								exData.add(rgtn);
								exData.add(mgTxnId);
								exData.add(lookupSendAmount);
								exData.add(totalSendFees);
								exData.add(sendCurrency);//sendCurrency
								exData.add("-7");//operatorName
								exData.add("R");
								exData.add("INCORRECT_AMT");
								exData.add(recvMode);
								
								try
								{
									resMap = mgIntegrations.moneygramSendReversal(exData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling MG moneygramSendReversal API for txnRef : "+mgTxnId , "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
									
								if (null != resMap && resMap.size() > 0)
								{
									String refundTotalAmount="",refundFaceAmount="",refundFeeAmount="";
									faultcode 				= resMap.get("ac:errorString") == null ? ""  : resMap.get("ac:errorString");
									refundTotalAmount 		= resMap.get("ac:refundTotalAmount") == null ? ""  : resMap.get("ac:refundTotalAmount");
									refundFaceAmount 		= resMap.get("ac:refundFaceAmount") == null ? ""  : resMap.get("ac:refundFaceAmount");
									refundFeeAmount 		= resMap.get("ac:refundFeeAmount") == null ? ""  : resMap.get("ac:refundFeeAmount");
									
									if(null != refundTotalAmount &&  !"".equals(refundTotalAmount))
									{
										int limitReset = -1;
										
										try
										{
											limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling cancelUserTransaction for rgtn  : " + rgtn, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										if (limitReset>0)
										{
											upStaCode="301"; upSubStaCode="30101";
										}
									}
									else 
									{
										Logger.log("Send Reversal Not Success:"+rgtn+",Error:"+faultcode, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
									}
								}
							}
							else if ("CANCL".equalsIgnoreCase(moneygramTxnStatus))
							{
								int limitReset = -1;
								
								try
								{
									limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling cancelUserTransaction for rgtn  : " + rgtn, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								if (limitReset>0)
								{
									upStaCode="301"; upSubStaCode="30101";
								}
							}
							
							//update status in moneygramTransactionDetails
							txnUpData = new ArrayList();
							int updResult = -1;
							
							txnUpData.add(groupId);		//0
							txnUpData.add(strUserId);	//1
							txnUpData.add(rgtn);		//2
							txnUpData.add(moneygramTxnStatus);//3
							txnUpData.add("Y");//4 is lookup
							txnUpData.add(upStaCode);//5
							txnUpData.add(upSubStaCode);//6
							txnUpData.add(faultcode);//7 lookupError
							txnUpData.add("-7");//8UpdatedBy
							
							try
							{
								updResult = updateMoneygramViewTxnStatus(txnUpData);//tfcntrl.
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateMoneygramViewTxnStatus for ref no : " + txnRefNo+":"+upStaCode, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							Logger.log("Update Txn Status in moneygramTransactionDetails:"+rgtn+",Status:"+upStaCode+" & "+moneygramTxnStatus+"-Updated:"+updResult, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
						}
						else
						{
							Logger.log("Lookup Fail - mgTxnStatus not Generated for :"+rgtn+",ERROR:"+faultcode, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
						}
					}
				}
			}	
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO, groupId);
		}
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
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
			Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "MoneygramStatusUpdateDaemon.java","MoneygramStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
		}
		return cancelresult;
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
			Logger.log("Error in checkDaemonStatus",  "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		MoneygramStatusUpdateDaemon daemon = new MoneygramStatusUpdateDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i]) || "MAPP".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						MoneygramStatusUpdateDaemon mgDeamon = new MoneygramStatusUpdateDaemon();
					
						mgDeamon.callMoneygramStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "MoneygramStatusUpdateDaemon.java", "MoneygramStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
