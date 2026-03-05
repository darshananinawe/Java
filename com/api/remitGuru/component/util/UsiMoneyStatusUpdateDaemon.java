package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.UsiMoneyIntegrationController;

public class UsiMoneyStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public int updateUsiMoneyTxnStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	UsiMoneyTransactionDetails SET			");
			updQry.append("			usiTxnStatus					= ? ,	");//3
			updQry.append("			statusCode					= ? ,		");//4
			updQry.append("			subStatusCode				= ? ,		");//5
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//6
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
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(6));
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
				Logger.log("Error in updateUsiMoneyTxnStatus"+updateResult, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateUsiMoneyTxnStatus"+updateResult, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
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
		query.append("		d.transsessionid,		");//6
		query.append("		d.usiRefNo,				");//7
		query.append("		d.isConfirmed,			");//8
		query.append("		a.sendUserId,			");//9
		query.append("		d.benefitResponseCode,	");//10
		query.append("		d.i2cResponseCode,		");//11
		query.append("		d.benefitResultStatus,	");//12
		query.append("		d.recvModeCode,			");//13
		query.append("		d.paymentStatus			");//14
		query.append(" FROM							");
		query.append("		Transactions a,						");
		query.append("		TransactionStatusDetails b,			");
		query.append("		usimoneytransactiondetails d,		");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND	a.rgtn = d.rgtn					");
		query.append("		AND	b.rgtn = d.rgtn					");
		query.append("		AND b.statusCode = c.statusCode 	");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND b.statusCode in ('152')			");
		query.append("		AND d.isConfirmed ='Y'				");
		query.append("		AND b.recordStatus = 'A'			");
		query.append("		AND a.PROCESSINGPARTNER = 'USIMONEY'");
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
			Logger.log("Error in getTransactionStatusDetailsLists", "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getUsiMoneyCreateTransactionDetails(String groupId,String userId,String txnRefNo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("		createdDate				");//0
		query.append(" FROM							");
		query.append("		usiMoneyCreateTxnReqResDtls ");
		query.append(" WHERE						");
		query.append("			rgtn		 = ?	");
		query.append("		AND	userId	= ?			");
		query.append("		AND	groupId = ?			");
		query.append(" ORDER BY createdDate desc	");
	
		params.add(txnRefNo);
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
			Logger.log("Error in getTransactionStatusDetailsLists", "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void callUsiMoneyStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "USIMONEY_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("USIMONEY_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("MONEYGRAM_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			UsiMoneyIntegration usiInt = new UsiMoneyIntegration();
			UsiMoneyIntegrationController usiCnt = new UsiMoneyIntegrationController();
			HashMap<String, String> resMap = new HashMap<String, String>();
			
			String rgtn = "", statusCode = "",strUserId = "",txnRefNo="";
			String benefitResponseCode = "",i2cResponseCode = "",benefitResultStatus = "",tpTxnStatusCode="",paymentStatus = "";
				
			String usiSessionId="",usiRefNo="",isConfirmed="",recvMode="";
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId);	
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						statusCode			= temp[1] == null ? "" : temp[1];
						rgtn				= temp[4] == null ? "" : temp[4];
						usiSessionId		= temp[6] == null ? "" : temp[6];
						usiRefNo			= temp[7] == null ? "" : temp[7];
						isConfirmed			= temp[8] == null ? "" : temp[8].trim();
						strUserId			= temp[9] == null ? "" : temp[9];
						benefitResponseCode	= temp[10] == null ? "" : temp[10];
						i2cResponseCode		= temp[11] == null ? "" : temp[11];
						benefitResultStatus	= temp[12] == null ? "" : temp[12];
						recvMode			= temp[13] == null ? "" : temp[13];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+txnRefNo+  ", usiRefNo :"+usiRefNo  +" statusCode : "+statusCode + " tpTxnStatusCode :"+tpTxnStatusCode, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId);	
					
					String apiCallFlag = "";
					String apiStatus="",usiTxnStatus="",usiErrorMsg="",usiErrorDesc="";
					if ("Y".equalsIgnoreCase(isConfirmed))
					{
						if(null!=usiRefNo && !"".equals(usiRefNo))
						{
							ArrayList accStatusReq=new ArrayList();
							accStatusReq.add(groupId);
							accStatusReq.add(strUserId);
							accStatusReq.add(usiRefNo);
							accStatusReq.add(rgtn);	
							
							try
							{
								resMap = usiInt.usiMoneyGetTransactionStatus(accStatusReq);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling usiMoneyGetTransactionStatus API for txnRef:"+rgtn , "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
								
							if (null != resMap && resMap.size() > 0)
							{
								Logger.log("usiMoneyGetTransactionStatus parsed Response :" + rgtn+",resMap:"+resMap, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.DEBUG,groupId);
								
								apiStatus 	= resMap.get("apiStatus") == null ? ""  : resMap.get("apiStatus");
								
								if ("SUCCESS".equalsIgnoreCase(apiStatus))
								{
									usiTxnStatus 	= resMap.get("transStatus") == null ? ""  : resMap.get("transStatus");
								}
								else
								{
									usiErrorMsg 	= resMap.get("message") == null ? ""  : resMap.get("message");
									usiErrorDesc 	= resMap.get("error") == null ? ""  : resMap.get("error");
								}
							}
							Logger.log("usiMoneyGetTransactionStatus API Response:rgtn-"+rgtn+", usiTxnStatus-"+usiTxnStatus+  ",usiErrorMsg-"+usiErrorMsg, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId);

							if(null != usiTxnStatus && !"".equals(usiTxnStatus))
							{
								ArrayList txnUpData=new ArrayList();
								String upStaCode="152",upSubStaCode="";
								
								if("PROCESSED".equalsIgnoreCase(usiTxnStatus) && "152".equals(statusCode) && (("00".equals(benefitResponseCode) && ("CAPTURED".equals(benefitResultStatus) || "SUCCESS".equals(benefitResultStatus))) || "00".equals(i2cResponseCode) || "SUCCESS".equalsIgnoreCase(paymentStatus) || "BPI".equals(groupId) || "SDD".equals(groupId) ||"MBME".equals(groupId)))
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
										Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("updateTransactionStatus in transactionStatusDetails for the rgtn- " +rgtn + ",Update Result-"+updateReult, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId);
									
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
								else if ("DELETED".equalsIgnoreCase(usiTxnStatus))
								{
									int limitReset = -1;
									try
									{
										limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling cancelUserTransaction for rgtn  : " + rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									if (limitReset>0)
									{
										upStaCode="301"; upSubStaCode="30101";
									}
									Logger.log("updateTransactionCancelFromGatewayStatus for the rgtn- " +rgtn + ",Update Result-"+limitReset, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
								
								txnUpData = new ArrayList();
								int updResult = -1;
								
								txnUpData.add(groupId);			//0
								txnUpData.add(strUserId);		//1
								txnUpData.add(rgtn);			//2
								txnUpData.add(usiTxnStatus);	//3
								txnUpData.add(upStaCode);		//4
								txnUpData.add(upSubStaCode);	//5
								txnUpData.add("-7");			//6 UpdatedBy
								
								try
								{
									updResult = updateUsiMoneyTxnStatus(txnUpData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateUsiMoneyTxnStatus for rgtn " + rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("Update Txn Status in UsiMoneyTransactionDetails :"+rgtn+", usiTxnStatus:"+usiTxnStatus+",upStaCode-"+upStaCode+",Updated-"+updResult, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
							else
							{
								Logger.log("usiTxnStatus Not Found for the "+rgtn+",usiRefNo-"+usiRefNo, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
						}
						else
						{
							Logger.log("usiRefNo Not Found for the "+rgtn+",usiMoneyGetTransactionStatusByAgentBlock-"+usiRefNo, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

							RGUtil rgUtilObj= new RGUtil();
							ArrayList usCreateTxnData = new ArrayList();
							int timeDiffrence=0;
							int statusCheck=600;
							String usCreateTxnDate="";
							
							String statusCheckInterval 	= EnvProperties.getPropertyValue("USIMONEY_STATUS_CHECK_INTERVAL") == null ? "600" : EnvProperties.getPropertyValue("USIMONEY_STATUS_CHECK_INTERVAL"); 
							
							if (null != statusCheckInterval && !"".equalsIgnoreCase(statusCheckInterval))
							{
								statusCheck = Integer.parseInt(statusCheckInterval); 
							}
							
							SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
							String currentTimeStamp = sdf1.format(new Date());
							
							try
							{
								usCreateTxnData  = getUsiMoneyCreateTransactionDetails(groupId,strUserId,rgtn);
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: Could Not Get Records By getUsiMoneyCreateTransactionDetails  : ", "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
									Logger.log("ERROR: error in reading getUsiMoneyCreateTransactionDetails Records: ", "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL);
								}
							}
							
							Logger.log("getUsiMoneyCreateTransactionDetails :"+txnRefNo+",usCreateTxnDate :"+usCreateTxnDate+",currentTimeStamp :"+currentTimeStamp+",statusCheck :"+statusCheck, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId);
							
							if (!"".equalsIgnoreCase(usCreateTxnDate) && !"".equalsIgnoreCase(currentTimeStamp))
							{
								timeDiffrence=rgUtilObj.calculateTimeDifference(usCreateTxnDate,currentTimeStamp,"yyyy-MM-dd HH:mm:ss.SSS",groupId);
							
								Logger.log("getUsiMoneyCreateTransactionDetails :"+txnRefNo+",timeDiffrence :"+timeDiffrence, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId);

								if (timeDiffrence>statusCheck)
								{
									//need to check by using agent ref no 
									HashMap<String, String> usiGetStatusRes = new HashMap<String, String>();
									ArrayList exData=new ArrayList();
									exData.add(groupId);
									exData.add(strUserId);
									exData.add(txnRefNo);
									exData.add(rgtn);
									exData.add(usiSessionId);
									
									try
									{
										usiGetStatusRes = usiInt.usiMoneyGetTransactionStatusByAgent(exData);//feeCnt.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: usiMoneyGetTransactionStatusByAgent for refno : " + rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("INFO usiMoneyGetTransactionStatusByAgent() -usiMoneyGetTransactionStatusByAgent Response- "+rgtn+","+usiGetStatusRes, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
								
									if(null !=usiGetStatusRes && usiGetStatusRes.size()>0)
									{
										apiStatus 	= usiGetStatusRes.get("apiStatus") == null ? ""  : usiGetStatusRes.get("apiStatus");
										
										if ("SUCCESS".equalsIgnoreCase(apiStatus))
										{
											usiRefNo 		= usiGetStatusRes.get("trans_ref") == null ? ""  : usiGetStatusRes.get("trans_ref");
											usiTxnStatus 	= usiGetStatusRes.get("transStatus") == null ? ""  : usiGetStatusRes.get("transStatus");
										}
										else
										{
											usiErrorMsg 	= usiGetStatusRes.get("errorCode") == null ? ""  : usiGetStatusRes.get("errorCode").trim();
											usiErrorDesc 	= usiGetStatusRes.get("message") == null ? ""  : usiGetStatusRes.get("message");
										}
									}
									
									Logger.log("INFO usiMoneyGetTransactionStatusByAgent() -usiMoneyGetTransactionStatusByAgent Response- "+rgtn+",usiRefNo:"+usiRefNo, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

									if (null !=usiRefNo && !"".equalsIgnoreCase(usiRefNo))
									{
										//if usiRefNo Found 
										ArrayList txnDatatp = new ArrayList<>();
										int result=-1;
										
										txnDatatp.add(groupId);			//0
										txnDatatp.add(strUserId);			//1
										txnDatatp.add(rgtn);			//2
										txnDatatp.add(usiSessionId);	//3
										txnDatatp.add(usiRefNo);		//4
										txnDatatp.add("Y");				//5 isConfirmed
										txnDatatp.add(usiTxnStatus);	//6
										txnDatatp.add(usiErrorMsg);		//7
										txnDatatp.add(usiErrorDesc);	//8
										txnDatatp.add("152");			//9  statusCode
										txnDatatp.add("");				//10  SubStatusCode
										txnDatatp.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
										
										try
										{
											result = usiCnt.updateUsiMoneyConfirmTxnDtls(txnDatatp);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling updateUsiMoneyConfirmTxnDtls for rgtn : " + rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("INFO confirmUsiMoneyTransaction()- updateUsiMoneyConfirmTxnDtls:"+result , "UsiMoneyStatusUpdateDaemon.java", "usiConfirmTxn", null, Logger.INFO,groupId.toUpperCase());
									}
									else if ("ERR0024".equalsIgnoreCase(usiErrorMsg))
									{
										Logger.log("usiRefNo Not Found for the "+rgtn+",usiErrorMsg-"+usiErrorMsg, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

										int limitReset = -1;
										try
										{
											limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling cancelUserTransaction for rgtn  : " + rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										if (limitReset>0)
										{
											Logger.log("updateTransactionCancelFromGatewayStatus for the rgtn- " +rgtn + ",Update Result-"+limitReset, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId);
											
											ArrayList txnUpData = new ArrayList();
											int updResult = -1;
											
											txnUpData.add(groupId);			//0
											txnUpData.add(strUserId);		//1
											txnUpData.add(rgtn);			//2
											txnUpData.add(usiTxnStatus);	//3
											txnUpData.add("301");		//4
											txnUpData.add("30101");	//5
											txnUpData.add("-7");			//6 UpdatedBy
											
											try
											{
												updResult = updateUsiMoneyTxnStatus(txnUpData);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling updateUsiMoneyTxnStatus for rgtn " + rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											Logger.log("Update Txn Status in UsiMoneyTransactionDetails :"+rgtn+",updated-"+updResult, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
										}
									}
								}
							}
						}
					}
					else 
					{
						Logger.log("Transaction not yet confirmed :"+rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
					}
					
				}
			}
			else
			{
				Logger.log("No transaction to updated Status", "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
			}
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
			Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "UsiMoneyStatusUpdateDaemon.java","UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
			Logger.log("Error in checkDaemonStatus",  "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		UsiMoneyStatusUpdateDaemon daemon = new UsiMoneyStatusUpdateDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals(((String)grpArr[i])) || "MAPP".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						UsiMoneyStatusUpdateDaemon mgDeamon = new UsiMoneyStatusUpdateDaemon();
					
						mgDeamon.callUsiMoneyStatusUpdate((String)grpArr[i]);
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "UsiMoneyStatusUpdateDaemon.java", "UsiMoneyStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
