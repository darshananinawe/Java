package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.MoneygramIntegrationController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.webapi.service.Transactions;

public class MoneygramCommitDaemon {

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
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//4
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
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
				Logger.log("Error in updateMoneygramViewTxnStatus"+updateResult, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateMoneygramViewTxnStatus"+updateResult, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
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
		query.append("		d.iscommited,			");//14
		query.append("		d.commitAttempt	,		");//15	
		query.append("		d.paymentStatus			");//16	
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
		query.append("		AND b.recordStatus = 'A'			");
		query.append("		AND d.readyToCommit ='true'			");
		query.append("		AND d.commitAttempt <= 3							");
		query.append("		AND (d.iscommited  IS NULL  OR  d.iscommited='')	");
		query.append("		AND d.commitError='UNCOMMITED'						");
		//query.append("		AND d.paymentStatus='SUCCESS'						");
		
		//query.append(" AND a.bookingDate BETWEEN ? AND ? 						");
	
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
			Logger.log("Error in getTransactionStatusDetailsLists", "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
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
			daemonResult = checkDaemonStatus(groupId, "MONEYGRAM_RETRY_COMMIT_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("MONEYGRAM_RETRY_COMMIT_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("MONEYGRAM_RETRY_COMMIT_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			MoneygramIntegrationController mgCnt = new MoneygramIntegrationController();
			MoneygramIntegration mgIntegrations = new MoneygramIntegration();
			HashMap<String, String> resMap = new HashMap<String, String>();
			
			String rgtn = "", statusCode = "",strUserId = "",txnRefNo="";
			String benefitResponseCode = "",i2cResponseCode = "",benefitResultStatus = "",tpTxnStatusCode="",iscommited="";
				
			String mgSesId="",mgRefNum="",readyToCommit="",faultcode="",moneygramTxnStatus="",recvMode="";
			String lookupSendAmount="",sendCurrency="",totalSendFees="",paymentStatus="";
			int commitAttempt=0;
			
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						statusCode			= temp[1] == null ? "" : temp[1];
						rgtn				= temp[4] == null ? "" : temp[4];
						mgSesId				= temp[6] == null ? "" : temp[6];
						mgRefNum			= temp[7] == null ? "" : temp[7];
						readyToCommit		= temp[8] == null ? "" : temp[8].trim();
						strUserId			= temp[9] == null ? "" : temp[9];
						benefitResponseCode	= temp[10] == null ? "" : temp[10];
						i2cResponseCode		= temp[11] == null ? "" : temp[11];
						benefitResultStatus	= temp[12] == null ? "" : temp[12];
						recvMode			= temp[13] == null ? "" : temp[13];
						iscommited			= temp[14] == null ? "" : temp[14];
						commitAttempt 		= temp[15] == null ? 0 : Integer.parseInt(temp[15]);
						paymentStatus		= temp[16] == null ? "" : temp[16];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+txnRefNo+  " mgRefNum :"+mgRefNum  +" statusCode : "+statusCode + " tpTxnStatusCode :"+tpTxnStatusCode, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId);	
					
					String apiCallFlag = "";
					
					if(null!=mgSesId && !"".equals(mgSesId))
					{
						ArrayList accStatusReq=new ArrayList();
						
						accStatusReq.add(groupId);
						accStatusReq.add(strUserId);
						accStatusReq.add(mgSesId);
						accStatusReq.add(rgtn);	
						accStatusReq.add("C");	//lookupType
						try
						{
							resMap = mgIntegrations.moneygramDetailLookup(accStatusReq);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling MG moneygramDetailLookup API for txnRef : "+mgSesId , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
						}
							
						if (null != resMap && resMap.size() > 0)
						{
							Logger.log("Inside parsedResponse is not null for userId  :" + strUserId, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.DEBUG,groupId);
							
							faultcode 				= resMap.get("ac:errorString") == null ? ""  : resMap.get("ac:errorString");
							moneygramTxnStatus 		= resMap.get("ac:transactionStatus") == null ? ""  : resMap.get("ac:transactionStatus");
							lookupSendAmount 		= resMap.get("ac:sendAmount") == null ? ""  : resMap.get("ac:sendAmount");
							sendCurrency 			= resMap.get("ac:sendCurrency") == null ? ""  : resMap.get("ac:sendCurrency");
							totalSendFees 			= resMap.get("ac:totalSendFees") == null ? ""  : resMap.get("ac:totalSendFees");	
							mgRefNum 				= resMap.get("ac:referenceNumber") == null ? ""  : resMap.get("ac:referenceNumber");	
						}
						
						Logger.log("Commit Daemon - MoneygramDetailLookup API Response:rgtn:"+rgtn+",mgRefNo:"+mgRefNum+",moneygramTxnStatus:"+moneygramTxnStatus, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId);

						if(null != moneygramTxnStatus && !"".equals(moneygramTxnStatus))
						{
							Transactions txnObj = new Transactions();
							String mgCommitStatus="";

							if("UNCOMMITED".equalsIgnoreCase(moneygramTxnStatus) && "152".equals(statusCode) && (("00".equals(benefitResponseCode) && ("CAPTURED".equals(benefitResultStatus) || "SUCCESS".equals(benefitResultStatus))) || "00".equals(i2cResponseCode) ||  "SUCCESS".equalsIgnoreCase(paymentStatus)))
							{
								try
								{
									mgCommitStatus=txnObj.commitMoneygramTransaction(groupId,strUserId,rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("Commit Daemon - commitMoneygramTransaction() :" + mgCommitStatus, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
								}
								commitAttempt=commitAttempt+1;
								
								Logger.log("Commit Daemon -commitMoneygramTransaction() rgtn: "+rgtn+",Commit Status :"+mgCommitStatus , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId);	
								Logger.log("Commit Daemon Completed Commit Attempt for rgtn: "+rgtn+",commitAttempt :"+commitAttempt , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId);	
								
							}
							else if (null != mgRefNum && !"".equalsIgnoreCase(mgRefNum) && ( "AVAIL".equalsIgnoreCase(moneygramTxnStatus) || "CANCL".equalsIgnoreCase(moneygramTxnStatus) || "RECVD".equalsIgnoreCase(moneygramTxnStatus) || "AFR".equalsIgnoreCase(moneygramTxnStatus) || "PRCSS".equalsIgnoreCase(moneygramTxnStatus)))
							{
								ArrayList txnDatatp = new ArrayList<>();
								
								txnDatatp.add(groupId);//0
								txnDatatp.add(strUserId);//1
								txnDatatp.add(rgtn);//2
								txnDatatp.add(mgSesId);//3
								txnDatatp.add(mgRefNum);//4
								txnDatatp.add("Y");// 5 iscommited
								txnDatatp.add("");//6 commit error
								txnDatatp.add("152");//7statusCode
								txnDatatp.add("");//8  SubStatusCode
								txnDatatp.add(""+(commitAttempt));//9  commitAttempt
								txnDatatp.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
								
								int upMgTxn=-1;
								try
								{
									upMgTxn = mgCnt.updateMoneygramTransactionDetails(txnDatatp);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateMoneygramTransactionDetails for rgtn : " + rgtn, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("INFO: COMMIT DAEMON : update in MoneygramTransactionDetails:"+upMgTxn+",rgtn:"+rgtn+",mgRefNum:"+mgRefNum+",moneygramTxnStatus:"+moneygramTxnStatus , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId.toUpperCase());
								
								if (upMgTxn>0)
								{
									//limit set
									ArrayList<String[]> rgtnData1 = new ArrayList<String[]>();
									try
									{
										rgtnData1  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
									}
									
									String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode1 = "", recvCurrencyCode1= "", sendAmount = "", convRate = "",
											intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
											agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
											 subStatusCode = "", convSendAmount = "",sendModeCode = "",programCode = "";
									
									if(rgtnData1 != null && rgtnData1.size() > 0)
									{
										String [] temp1	= (String [])rgtnData1.get(0);			
										
										roleId 				= temp1[59] == null ? "" : temp1[59];
										sendCountryCode 	= temp1[5] == null ? "" : temp1[5];
										sendCurrencyCode 	= temp1[6] == null ? "" : temp1[6];
										recvCountryCode1 	= temp1[24] == null ? "" : temp1[24];
										recvCurrencyCode1 	= temp1[25] == null ? "" : temp1[25];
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
									transactionData.add(recvCountryCode1);//7
									transactionData.add(recvCurrencyCode1);//8
									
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
									transactionData.add(limitApplicableFlag);//12
									
									int upSenderTxnDtls	= -1;
									
									try
									{
										upSenderTxnDtls  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "MoneygramCommitDaemon.java","MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("INFO: COMMIT DAEMON : 152 Limit reset :"+upSenderTxnDtls+",rgtn:"+rgtn , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId.toUpperCase());
								}
								
								EventHandler eh = new EventHandler();
								eh.setGroupId(groupId);
								eh.setUserId(strUserId);
								eh.setRgtn(rgtn);
								eh.setEventName("MAIL_TXN_STATUS_152");
								eh.raiseEvent();
								eh.setEventName("SMS_TXN_STATUS_152");
								eh.raiseEvent();
							}
							else if ("".equalsIgnoreCase(mgRefNum) && commitAttempt==3)
							{
								Logger.log("MG ref not generated after 3 detail lookup :"+rgtn , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId.toUpperCase());

								ArrayList txnDatatp = new ArrayList<>();
								//commitResponse="FAIL";
								
								txnDatatp.add(groupId);//0
								txnDatatp.add(strUserId);//1
								txnDatatp.add(rgtn);//2
								txnDatatp.add(mgSesId);//3
								txnDatatp.add(mgRefNum);//4
								txnDatatp.add("N");// 5 iscommited
								txnDatatp.add(faultcode);//6
								txnDatatp.add("301");//7statusCode
								txnDatatp.add("30101");//8  SubStatusCode
								txnDatatp.add(""+(commitAttempt));//9  commitAttempt
								txnDatatp.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
								
								int result=-1;
								try
								{
									result = mgCnt.updateMoneygramTransactionDetails(txnDatatp);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateMoneygramTransactionDetails for rgtn : " + rgtn, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("INFO: Updated: updateMoneygramTransactionDetails : updResult :"+result , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId.toUpperCase());
								
								
								int cancelresult = -1;
								
								Transactions txn = new Transactions();
								
								try
								{
									cancelresult = txn.cancelUserTransaction(groupId, strUserId, rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling cancelUserTransaction for rgtn : " + rgtn, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("INFO: cancelUserTransaction : cancelresult :"+cancelresult , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId.toUpperCase());
								
								Logger.log("ERROR: failed to get mg ref after 3 detail lookup at MG for the rgtn: "+ rgtn+":"+faultcode, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId.toUpperCase());
							
							}
							
							//update current moneygram status in moneygramTransactionDetails
							
							ArrayList txnUpData=new ArrayList();
							int updResult = -1;
							
							txnUpData.add(groupId);//0
							txnUpData.add(strUserId);//1
							txnUpData.add(rgtn);//2
							txnUpData.add(moneygramTxnStatus);//3
							txnUpData.add("-7");//4 UpdatedBy
							
							try
							{
								updResult = updateMoneygramViewTxnStatus(txnUpData);
							}
							catch(Throwable t)
							{	
								Logger.log("Commit Daemon- ERROR  in calling updateMoneygramViewTxnStatus for ref no : "+ rgtn, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("INFO:COMMIT DAEMON :MG_Status updated :"+updResult+",rgtn:"+rgtn , "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId.toUpperCase());

						}
						else
						{
							Logger.log("COMMIT DAEMON: Lookup Fail - mgTxnStatus not Generated for :"+rgtn+",ERROR:"+faultcode, "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,groupId.toUpperCase());
						}
					}
				}
			}	
		}
		else
		{
			Logger.log("MoneygramCommitDaemon Daemon Status :" + daemonStatus+", Daemon Active :" + daemonIsActive,  "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL, groupId);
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
		MoneygramCommitDaemon daemon = new MoneygramCommitDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "MAPP".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						MoneygramCommitDaemon mgDeamon = new MoneygramCommitDaemon();
					
						mgDeamon.callMoneygramStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "MoneygramCommitDaemon.java", "MoneygramCommitDaemon", t, Logger.CRITICAL);
		}
	}
}
