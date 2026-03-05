package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class MCBPaymentStatusAPIDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public String getMcbTxnFlagActiveGroupList()
	{
		ArrayList result   			= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String groupList 			= "";
		String groupId 				= "";

		query.append(" SELECT				");
		query.append("		groupId			");		
		query.append(" FROM					");
		query.append("		GroupServices	");
		query.append(" WHERE				");
		query.append(" 		isMCBTxnEnabled = 'Y'	");
				
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,"RG");
			
			
			if(result != null && result.size() > 0)
			{
				for(int i=0; i < result.size(); i++)
				{
					String temp[] = (String [])result.get(i);
					
					if("".equals(groupId))
					{
						groupId = "," + temp[0] + ",";
					}
					else
					{
						groupId += temp[0] + ",";
					}					
				}
			}
			Logger.log("Final GroupId List:"+groupId, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO, "MCPP");
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMcbTxnFlagActiveGroupList", "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL, "MCPP");
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}		

		return groupId;
	}
	
	
	public String getMcbTxnFlagGroupWise(String groupId)
	{
		ArrayList result   			= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String groupList 			= "";
		String isMCBTxnEnabled = "N";

		query.append(" SELECT				");
		query.append("		isMCBTxnEnabled	");		
		query.append(" FROM					");
		query.append("		GroupServices	");
		query.append(" WHERE				");
		query.append(" 		isMCBTxnEnabled = 'Y'	");
		query.append(" AND		groupId =  ?");
				
		params.add(groupId);
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			
			if(result != null && result.size() > 0)
			{	
				String temp[] = (String [])result.get(0);
				
				isMCBTxnEnabled = temp[0] == null ? "N" : temp[0]; 
				
			}
			//Logger.log("Final GroupId List:"+groupId, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMcbTxnFlagActiveGroupList", "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}		

		return isMCBTxnEnabled;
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
			Logger.log("Error in checkDaemonStatus", "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public ArrayList getTransactionStatusDtlsData(String groupId)
	{
		ArrayList txnStatusDtlsResult   	= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		String MCB_PAYMENT_STATUS_CHECK_TIME 	= EnvProperties.getPropertyValue("MCB_PAYMENT_STATUS_CHECK_TIME") == null ? "30" : EnvProperties.getPropertyValue("MCB_PAYMENT_STATUS_CHECK_TIME"); 

		query.append(" SELECT				");
		query.append("		a.sendGroupId,	");
		query.append("		a.rgtn,			");
		query.append("		a.sendUserId,	");
		query.append("		a.sendCurrencyCode,	");
		query.append("		a.txnRefNo		");
		query.append(" FROM					");
		query.append("		transactions a,			");
		query.append("		TransactionStatusDetails b			");
		
		if(!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE					");
		query.append(" 		a.rgtn = b.rgtn		");
		query.append(" AND	a.sendGroupId = ?	");
		if(groupId.equalsIgnoreCase("FDB"))
		{
			query.append(" AND	b.statusCode =154		");
			query.append(" AND	b.ResponeCodeDesc ='Y'  ");
			query.append(" AND b.updatedDate  < DateADD(mi, -"+MCB_PAYMENT_STATUS_CHECK_TIME+", CURRENT_TIMESTAMP) 	");
		}
		else
		{
			query.append(" AND	b.statusCode =202	");
		}
		query.append(" AND	b.recordStatus = 'A' ");

		params.add(groupId);
		paramTypes.add(0);
		

		try
		{
			txnStatusDtlsResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDtlsData", "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return txnStatusDtlsResult;
	}
	public void processDeamon() 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		//String activeGroupIds = getMcbTxnFlagActiveGroupList();
		
		String activeGroupIdsList = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
				
		String isMCBflag = "N";
		
		Logger.log("activeGroupIdsList : "+activeGroupIdsList, "MCBPaymentStatusAPIDaemon.java","MCBPaymentStatusAPIDaemon", null, Logger.INFO);

		try
		{
			if(!activeGroupIdsList.equals(""))
			{
				String [] grpArr = activeGroupIdsList.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{
					isMCBflag = getMcbTxnFlagGroupWise((String)grpArr[i]);
					//if(((String)grpArr[i]).contains(activeGroupIdsList))
					//if(activeGroupIdsList.contains((String)grpArr[i]))
					if("Y".equalsIgnoreCase(isMCBflag))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "MCBPaymentStatusAPIDaemon.java","MCBPaymentStatusAPIDaemon", null, Logger.INFO,((String)grpArr[i]));
						
						MCBPaymentStatusAPIDaemon mcbPaymentStatusApiDaemon = new MCBPaymentStatusAPIDaemon();
					
						mcbPaymentStatusApiDaemon.callMCBPaymentStatusApiIntegration((String)grpArr[i]);
					}
					else
					{
						Logger.log("Group Id not found in Active Group List.groupId : "+((String)grpArr[i]), "MCBPaymentStatusAPIDaemon.java","MCBPaymentStatusAPIDaemon", null, Logger.INFO,((String)grpArr[i]));
					}
				}
			}				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "MCBPaymentStatusAPIDaemon.java","MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL,"MCPP");
		}		
	}
	
	private void callMCBPaymentStatusApiIntegration(String groupId)
	{
		Logger.log("Inside callMCBPaymentStatusApiIntegration() for groupId : "+groupId, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO, groupId);
		
		
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		ArrayList daemonResult = new ArrayList();
		ArrayList txnStatusDtlsData = new ArrayList();
		ArrayList mcnbTxnDataList = new ArrayList();
		MCBIntegrations mcbIntg = new MCBIntegrations();
		HashMap<String, String> paymentMap = new HashMap<String, String>();
		
		String daemonStatus = "0", daemonIsActive = "N", mcbActCode = "", status = "";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "MCB_PAYMENT_STATUS_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("MCB_PaymentStatusAPI() >> Exception in checking Daemon Status groupId : "+groupId, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("mcb_Rate Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//get 202 txn status data
			txnStatusDtlsData = getTransactionStatusDtlsData(groupId);
			
			if(txnStatusDtlsData != null && txnStatusDtlsData.size() > 0)
			{
				for(int i=0; i < txnStatusDtlsData.size(); i++)
				{
					String temp[] = (String [])txnStatusDtlsData.get(i);
					
					mcnbTxnDataList = new ArrayList();
					mcnbTxnDataList.add(groupId);
					mcnbTxnDataList.add(temp[2] == null ? "" : temp[2]);//userId
					mcnbTxnDataList.add(temp[4] == null ? "" : temp[4]);//txnRefNumber					
					mcnbTxnDataList.add("P2P");//paymentType
					mcnbTxnDataList.add(temp[1] == null ? "" : temp[1]);//rgtn
										
					try
					{
						if(mcnbTxnDataList != null && mcnbTxnDataList.size() > 0)
						{
							paymentMap = mcbIntg.PaymentByTranId(mcnbTxnDataList);
							Logger.log("Response from Mastercard Payment using Transaction Id API:"+paymentMap.size()+" paymentMap:"+paymentMap, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO,groupId);
								
							if(null != paymentMap && paymentMap.size() > -1)
							{
								mcbActCode = (String)paymentMap.get("actCode");
								status = (String)paymentMap.get("status");
								Logger.log("mcbActCode:"+mcbActCode, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO,groupId);
								
								if("FDB".equals(groupId))
								{
									String code = paymentMap.get("actCode") == null ? "" : (String)paymentMap.get("actCode");

									Logger.log("code: "+code, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO,groupId);
									
									if("200".equalsIgnoreCase(code))
									{
										String transaction_reference = paymentMap.get("transaction_reference") == null ? "" : (String)paymentMap.get("transaction_reference");
										String respStatus = paymentMap.get("respStatus") == null ? "" : (String)paymentMap.get("respStatus");

										Logger.log("transaction_reference:"+transaction_reference+ " respStatus  :"+respStatus, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO,groupId);

										if(!"".equals(respStatus) && !"".equals(transaction_reference))
										{
											if("SUCCESS".equalsIgnoreCase(respStatus))
											{
												//amount delivered
												
												int updateReult= -1;
												ArrayList txnUpData = new ArrayList();
									
												txnUpData.add(groupId);
												txnUpData.add(temp[1]);
												txnUpData.add("203");//amount deleivered
												txnUpData.add(temp[2]);
								
												try
												{
													updateReult = txnQueryCntrl.updateTransactionStatus(txnUpData);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + temp[1], "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL,groupId);
												}
								
												Logger.log("Payment Transaction : updateTransactionStatus for rgtn : " +temp[1] + " updateReult : "+updateReult, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO,groupId);
								
												
												if(updateReult > 0)
												{
													
													EventHandler eh = new EventHandler();
													eh.setGroupId(groupId);
													eh.setUserId(temp[2]);
													eh.setRgtn(temp[1]);
													eh.setEventName("MAIL_TXN_STATUS_203");
													eh.raiseEvent();
													eh.setEventName("SMS_TXN_STATUS_203");
													eh.raiseEvent();
												}
											}
											else if ("REJECTED".equalsIgnoreCase(respStatus) || "RETURNED".equalsIgnoreCase(respStatus))
											{
												//cancel after payment gateway also like refund

												ArrayList<String[]> rgtnData = new ArrayList<String[]>();
												try
												{
													rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, temp[2], temp[1]); //txnQueryCntrl. //loginId
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + temp[1], "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL,groupId);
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

												transactionData.add(temp[1]);//0
												transactionData.add(groupId);//1
												transactionData.add(temp[2]);//2
												transactionData.add(temp[2]);//3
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
												
												int result	= -1;
												
												try
												{
													result  = txnQueryCntrl.updateTransactionCancelFromGatewayStatus(transactionData);
												}
												catch(Throwable t)
												{	
													Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "MCBPaymentStatusAPIDaemon.java","MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL,groupId);
												}
												
												Logger.log( "Deleted result :  " + result, "MCBPaymentStatusAPIDaemon.java","MCBPaymentStatusAPIDaemon", null, Logger.INFO,groupId);
											}
										}
									}
									else
									{
										String reasonCode = paymentMap.get("reasonCode") == null ? "" : (String)paymentMap.get("reasonCode");
										String reasonDesc = paymentMap.get("reasonDesc") == null ? "" : (String)paymentMap.get("reasonDesc");

										Logger.log("reasonCode:"+reasonCode+ " reasonDesc  :"+reasonDesc, "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO);
									}
								}
							}
							
							Logger.log("Status updated for RGTN :"+temp[1]+":Status : " + status +  " mcbActCode : " + mcbActCode , "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", null, Logger.INFO,groupId);
						}
					}
					catch(Throwable t)
					{			
						Logger.log("Error in getTransactionDtl for Trans Ref Number " + temp[4], "MCBPaymentStatusAPIDaemon.java", "MCBPaymentStatusAPIDaemon", t, Logger.CRITICAL,groupId);
					}					
				}
			}
		}
	}

}
