package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.EastnetIntegrationController;
import com.api.remitGuru.web.controller.EzRemitIntegrationController;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.MoneygramIntegrationController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.UsiMoneyIntegrationController;
import com.api.remitGuru.webapi.service.ExchangeRate2;
import com.api.remitGuru.webapi.service.Transactions;

public class EastnetStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	
	
	public int updateManualEastnetTxnStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TransactionComplianceDetails SET		");
			updQry.append("			isManualCalled				= ? ,		");//3
			updQry.append("			amlManualStatus				= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);			
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(5));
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
				Logger.log("Error in updateManualEastnetTxnStatus"+updateResult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateManualEastnetTxnStatus"+updateResult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	public int updateEastnetTxnStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TransactionComplianceDetails SET		");
			updQry.append("			isAmlApp					= ? ,		");//3
			updQry.append("			amlinfo						= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);			
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(5));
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
				Logger.log("Error in updateEastnetTxnStatus"+updateResult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateEastnetTxnStatus"+updateResult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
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
		query.append("		d.isComplianceApp,		");//6
		query.append("		d.isAmlApp,				");//7
		query.append("		d.amlinfo,				");//8
		query.append("		a.sendUserId,			");//9
		query.append("		a.processingPartner			");//10
		query.append(" FROM							");
		query.append("		Transactions a,						");
		query.append("		TransactionStatusDetails b,			");
		query.append("		TransactionComplianceDetails d,		");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND	a.rgtn = d.rgtn					");
		query.append("		AND	b.rgtn = d.rgtn					");
		query.append("		AND b.statusCode = c.statusCode 	");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND b.statusCode in ('151','101')	");
		query.append("		AND d.isAmlApp='Y'					");
		query.append("		AND (d.amlinfo='MANUAL' OR d.amlinfo='')	");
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
			Logger.log("Error in getTransactionStatusDetailsLists", "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void callEastnetStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "EASTNET_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("EASTNET_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("AML_log_2 EASTNET_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			EastnetIntegration estInt = new EastnetIntegration();
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			ExchangeRate2 erObj= new ExchangeRate2();
			Transactions txnObj= new Transactions();
			HashMap<String, String> resMap = new HashMap<String, String>();
			HashMap<String, String>	resultMap = new HashMap<String, String>();
			
			
			String rgtn = "", statusCode = "",strUserId = "",txnRefNo="",procPartner="";
				
			String isComplianceApp="",isAmlApp="",amlinfo="",recvMode="";
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				Logger.log("AML_log_3 Transactions Selected :"+txnData.size(), "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						statusCode			= temp[1] == null ? "" : temp[1];
						rgtn				= temp[4] == null ? "" : temp[4];
						isComplianceApp		= temp[6] == null ? "" : temp[6];
						isAmlApp			= temp[7] == null ? "" : temp[7];
						amlinfo				= temp[8] == null ? "" : temp[8];
						strUserId			= temp[9] == null ? "" : temp[9];
						procPartner			= temp[10] == null ? "" : temp[10];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("AML_log_4 Record:("+x+") txnRefNo :"+txnRefNo+  ", isAmlApp :"+isAmlApp  +", isComplianceApp : "+isComplianceApp+", aml status:"+amlinfo, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);	
					
					//check updated status
					
					ArrayList eastStatus=new ArrayList();
					eastStatus.add(groupId);
					eastStatus.add(strUserId);
					eastStatus.add(rgtn);
					eastStatus.add(rgtn);
					
					try
					{
						resultMap = estInt.EastnetTransactionStatus(eastStatus);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling EastnetTransactionStatus API for txnRef:"+rgtn , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
					}
					
					String eastactionId = "", eastaction="",errorReturn="",errorMessage="";
					
					Logger.log("AML_log_5 EastnetTransactionStatus API Response Size:"+resultMap.size(), "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);

					if (null != resultMap && resultMap.size() > 0)
					{
						Logger.log("EastnetTransactionStatus parsed Response :" + rgtn+",resMap:"+resMap, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.DEBUG,groupId);
						
						eastactionId 	= resultMap.get("actionId") == null ? "" : resultMap.get("actionId");
						eastaction 		= resultMap.get("action") == null ? "" : resultMap.get("action");
						errorReturn 	= resultMap.get("errorReturn") == null ? "" : resultMap.get("errorReturn");
						errorMessage 	= resultMap.get("errorMessage") == null ? "" : resultMap.get("errorMessage");
					}
					else 
					{
						Logger.log("EastnetTransactionStatus parsed Response is blank for rgtn:" + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.DEBUG,groupId);
					}
					
					Logger.log("AML_log_5.1 EastnetTransactionStatus API Response:"+rgtn+", eastaction-"+eastaction+", eastactionId-"+eastactionId+", errorReturn-"+errorReturn+", errorMessage-"+errorMessage, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);

					String eastManualStatus = "",errorManualCode="",errorManualMsg="";
					
					/*
					if ("MANUAL".equalsIgnoreCase(amlinfo))
					{
						if(null!=eastaction && !"".equals(eastaction) && "".equals(errorReturn))
						{
							if("MAN_VALID".equalsIgnoreCase(eastaction))
							{
								try
								{
									resMap = erObj.createEastnetTransactionOffline(groupId,strUserId,rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling createEastnetTransactionOffline API for txnRef:"+rgtn , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("AML_log_6 createEastnetTransactionOffline Response :" + rgtn+",size:"+resMap.size(), "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.DEBUG,groupId);

								if (null != resMap && resMap.size() > 0)
								{
									eastManualStatus	= resMap.get("return") == null ? "" : resMap.get("return");
									errorManualCode 	= resMap.get("errorCode") == null ? "" : resMap.get("errorCode");
									errorManualMsg 		= resMap.get("errorMsg") == null ? "" : resMap.get("errorMsg");
								}

								Logger.log("AML_log_6.1 createEastnetTransactionOffline parsed response :"+rgtn+", Status:"+eastManualStatus+", errorManualCode:"+errorManualCode+", errorManualMsg:"+errorManualMsg, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

								ArrayList txnUpData = new ArrayList();
								int updResult = -1;
								
								txnUpData.add(groupId);			//0
								txnUpData.add(strUserId);		//1
								txnUpData.add(rgtn);			//2
								txnUpData.add("Y");				//3 is manual called
								txnUpData.add(eastManualStatus);//4
								txnUpData.add("-7");			//5 UpdatedBy
								
								try
								{
									updResult = updateManualEastnetTxnStatus(txnUpData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateEastnetTxnStatus for rgtn " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("AML_log_6.2 Update Manual Api response updated  for "+rgtn+", updResult:"+updResult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

							}
							
							else if("MAN_BLOCK".equalsIgnoreCase(eastaction) || "MAN_BLOCK_EXPIRED".equalsIgnoreCase(eastaction)||"BLOCK".equalsIgnoreCase(eastaction))
							{
								isAmlApp="Y";
								
								int cancelTxnResult = -1;
								
								Transactions txn = new Transactions();
								
								try
								{
									cancelTxnResult = txn.cancelUserTransaction(groupId, strUserId, rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("EastnetStatusUpdateDaemon- ERROR  in calling cancelUserTransaction for ref no : " + rgtn , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("cancelUserTransaction() rgtn :"+rgtn+",eastaction is:"+eastaction+",CancelResult:"+cancelTxnResult , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
							else if("VALID".equalsIgnoreCase(eastaction))
							{
								isAmlApp="N";
								
								Logger.log("EastnetTxnStatus Valid for the "+rgtn+",isAmlApp-"+isAmlApp+"Status"+eastaction, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
							else
							{
								Logger.log("EastnetTxnStatus Not Found for the "+rgtn+",isAmlApp-"+isAmlApp+"Status"+eastaction, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
							
							
							//update TransactionComplianceDetails
							ArrayList txnUpData = new ArrayList();
							int updResult = -1;
							
							txnUpData.add(groupId);			//0
							txnUpData.add(strUserId);		//1
							txnUpData.add(rgtn);			//2
							txnUpData.add(isAmlApp);		//3
							txnUpData.add(eastaction);		//4
							txnUpData.add("-7");			//6 UpdatedBy
							
							try
							{
								updResult = updateEastnetTxnStatus(txnUpData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateEastnetTxnStatus for rgtn " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("Update Eastnet Txn Status for "+rgtn+", updResult:"+updResult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							
						}
					}
					else*/
					if (!"".equalsIgnoreCase(eastaction)) // status not received previously 
					{
						Logger.log("AML_Log_6.0 : AML DB Status Blank for the rgtn :" + rgtn+",amlinfo:"+amlinfo, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.DEBUG,groupId);

						//update TransactionComplianceDetails
						ArrayList txnUpData = new ArrayList();
						int updResult = -1;
						
						txnUpData.add(groupId);			//0
						txnUpData.add(strUserId);		//1
						txnUpData.add(rgtn);			//2
						txnUpData.add(isAmlApp);		//3
						txnUpData.add(eastaction);		//4
						txnUpData.add("-7");			//6 UpdatedBy
						
						try
						{
							updResult = updateEastnetTxnStatus(txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateEastnetTxnStatus for rgtn " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("AML_Log_6.1: AML updateEastnetTxnStatus for "+rgtn+", updResult:"+updResult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
					

						//check the action againts AML and Compliance Combination
						
						String txnAction="";
						
						EastnetIntegrationController eastCnt =new EastnetIntegrationController();
						
						try
						{
							txnAction = eastCnt.getAmlAndComplianceTxnAction(groupId,eastaction,isComplianceApp);
						}
						catch(Throwable t)
						{
							Logger.log("AML getAmlAndComplianceTxnAction- Error in calling getAmlAndComplianceTxnAction()", "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("AML_Log_6.2: GetAmlAndComplianceTxnAction- "+rgtn+",txnAction:"+txnAction, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO, groupId);
						
						ArrayList txnStatusUpData = new ArrayList();
							
						if ("CANCEL".equalsIgnoreCase(txnAction)) //301 Code
						{
							int cancelresult = -1;
							
							Transactions txn = new Transactions();
							try
							{
								cancelresult = txn.cancelUserTransaction(groupId, strUserId, rgtn);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling cancelUserTransaction for ref no : " + rgtn , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("AML_Log_7: CancelUserTransaction : cancelresult :"+cancelresult , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);

						}
						else if ("RELEASE".equalsIgnoreCase(txnAction)) // 152 Code
						{
							//update Transaction status to 152 - txn in progress
							int updateReult= -1;
							txnStatusUpData = new ArrayList();
							
							txnStatusUpData.add(groupId);
							txnStatusUpData.add(rgtn);
							txnStatusUpData.add("152");//txn in progress
							txnStatusUpData.add(strUserId);
							
							try
							{
								updateReult = txnQueryCntrl.updateTransactionStatus(txnStatusUpData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("AML_Log_7: UpdateTransactionStatus to 152 for rgtn: " +rgtn + ",updateReult : "+updateReult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);

							// if payment successful call transfast release api
							
							if(updateReult > 0)
							{
								if("TERRAPAY".equalsIgnoreCase(procPartner))
								{
									String terraTxnStatus="";
									try
									{
										terraTxnStatus=txnObj.createTerrapayTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -createTerrapayTransaction:" + terraTxnStatus, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("AML_Log_7.1: CreateTerrapayTransaction Response for rgtn "+rgtn+" is :"+terraTxnStatus , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								}
								else if ("MONEYGRAM".equalsIgnoreCase(procPartner))
								{
									MoneygramIntegrationController mgCnt= new MoneygramIntegrationController();
									String mgCommitStatus="";
									try
									{
										mgCommitStatus=txnObj.commitMoneygramTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -commitMoneygramTransaction:" + mgCommitStatus, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("AML_Log_7.1: CommitMoneygramTransaction "+rgtn+" is :"+mgCommitStatus , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								}
								else if ("USIMONEY".equalsIgnoreCase(procPartner))
								{
									UsiMoneyIntegrationController usiCnt= new UsiMoneyIntegrationController();
									String mgCommitStatus="";
									try
									{
										mgCommitStatus=txnObj.confirmUsiMoneyTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -confirmUsiMoneyTransaction:" + mgCommitStatus, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("AML_Log_7.1: ConfirmUsiMoneyTransaction "+rgtn+" is :"+mgCommitStatus , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
								else if ("HELLOPAISA".equalsIgnoreCase(procPartner))
								{

									ExchangeRate2 exObj=new ExchangeRate2();
									HashMap<String, String> hpCreateTxnRes = new HashMap<String, String>();
									try
									{
										hpCreateTxnRes=exObj.createAndConfirmHelloPaisaQuote(groupId,strUserId,rgtn,"ConfirmQuote");
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -confirmHelloPaisaQuote:" + hpCreateTxnRes, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("AML_Log_7.1: ConfirmHelloPaisaQuote Response Size for rgtn "+rgtn+" is :"+hpCreateTxnRes.size() , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);

									String resStatus="";
									
									if (null != hpCreateTxnRes && hpCreateTxnRes.size()>0)
									{
										resStatus	=	hpCreateTxnRes.get("HelloPaisaTransactionStatus") == null ? "" : hpCreateTxnRes.get("HelloPaisaTransactionStatus");
									}
									
									Logger.log("AML_Log_7.2: ConfirmHelloPaisaQuote for rgtn "+rgtn+" is :"+resStatus , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								}
								else if("HBL".equalsIgnoreCase(procPartner))
								{
									HashMap<String, String> hblCreteTxnMethodRes = new HashMap<String, String>();
									try
									{
										hblCreteTxnMethodRes=txnObj.createHblTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -createHblTransaction:" + hblCreteTxnMethodRes, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("AML_Log_7.1: CreateHblTransaction status for rgtn "+rgtn+" is :"+hblCreteTxnMethodRes , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
								
									if(null !=hblCreteTxnMethodRes && hblCreteTxnMethodRes.size()>0)
									{
										String hblRefNumber= hblCreteTxnMethodRes.get("hblRefNumber") == null ? "": hblCreteTxnMethodRes.get("hblRefNumber");
										String hblResponseMessage= hblCreteTxnMethodRes.get("hblResponseMessage") == null ? "": hblCreteTxnMethodRes.get("hblResponseMessage");
										
										Logger.log("AML_Log_7.2: CreateHblTransaction for rgtn "+rgtn+", hblRefNumber :"+hblRefNumber +","+hblResponseMessage, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
								}
								else if ("BATELCO".equalsIgnoreCase(procPartner))
								{
									String tfPIN = "";
									TransFastIntegrations tfIntegrations = new TransFastIntegrations();
									TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
									ArrayList txnDtlData = new ArrayList<>();
									try
									{
										txnDtlData  = txnQueryCntrl.getTfPinFromRGTN(groupId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Could Not Get Records By getTfPinFromRGTN() for refno : " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									if(txnDtlData != null && txnDtlData.size() > 0)
									{
										String [] temp1	= (String []) txnDtlData.get(0);
										tfPIN = temp1[0] == null ? "" : temp1[0];
									}
									
									// update status Code and i2c responses in transfast transaction details
								
									String releaseResp = "";
									
									try
									{
										releaseResp = tfIntegrations.releaseTransactionIntegration(groupId,strUserId,tfPIN);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}

									Logger.log("AML_Log_7.1: Transfast release result for rgtn :"+rgtn +" releaseResp :"+releaseResp , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
									
									if("SUCCESS".equals(releaseResp))
									{
										txnStatusUpData = new ArrayList<>();
										
										int updResult1 = -1;
										
										txnStatusUpData.add(groupId);
										txnStatusUpData.add(strUserId);
										txnStatusUpData.add(rgtn);
										txnStatusUpData.add(tfPIN);
										txnStatusUpData.add("Y");
										txnStatusUpData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
										
										try
										{
											updResult1 = tfcntrl.updateTransfastTransactionDetails(txnStatusUpData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling updateTransfastTransactionDetails for ref no : " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("AML_Log_7.2: Release : updateTransfastTransactionDetails : updResult :"+updResult1 , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
										
										if(updResult1 > 0)
										{
											ArrayList<String[]> rgtnData1 = new ArrayList<String[]>();
											try
											{
												rgtnData1  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											
											String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode1 = "", recvCurrencyCode1= "", sendAmount = "", convRate = "",
													intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
													agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
													 subStatusCode = "", convSendAmount = "",sendModeCode = "",programCode = "",amtPayable = "";
											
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
												amtPayable			= temp1[67] == null ? "" : temp1[67];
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
											
											int result1	= -1;
											
											try
											{
												result1  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
											}
											catch(Throwable t)
											{	
												Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "EastnetStatusUpdateDaemon.java","EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											
											Logger.log( "AML_Log_7.3: updateSenderTransactionDetails result :  " + result1, "EastnetStatusUpdateDaemon.java","EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
											
											int amtupdateReult= -1;
											ArrayList amtArrivedData = new ArrayList();
								
											amtArrivedData.add(groupId);
											amtArrivedData.add(rgtn);
											amtArrivedData.add(amtPayable);//amount collected
							
											try
											{
												amtupdateReult = txnQueryCntrl.updateAmtArrivedInTransactionStatus(amtArrivedData);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling updateAmtArrivedInTransactionStatus for rgtn : " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											Logger.log("AML_Log_7.4: updateAmtArrivedInTransactionStatus for rgtn : " +rgtn + " amtupdateReult : "+amtupdateReult, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
										}
									}
									else
									{
										Logger.log("AML_Log_7.5: failed to release Transfast Transaction for ref no  : "+ rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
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
								else if ("EZREMIT".equalsIgnoreCase(procPartner))
								{
									txnStatusUpData = new ArrayList<>();
									EzRemitIntegrationController usiCnt= new EzRemitIntegrationController();
									String mgCommitStatus="";
									try
									{
										mgCommitStatus=txnObj.confirmEzRemitTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -confirmEzRemitTransaction:" + mgCommitStatus, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("AML_Log_7.1: confirmEzRemitTransaction "+rgtn+" is :"+mgCommitStatus , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								}
								else if ("SWIFTX".equalsIgnoreCase(procPartner))
								{
									String swiftCreateTxnStatus="";
									
									try
									{
										swiftCreateTxnStatus=txnObj.createSwiftxTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -createSwiftxTransaction:" + swiftCreateTxnStatus, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("SSWIFTX-I2C- createSwiftxTransaction "+rgtn+" is :"+swiftCreateTxnStatus , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
							
								}
								else if ("IME".equalsIgnoreCase(procPartner))
								{
									String imeCreateTxnStatus="";
									
									try
									{
										imeCreateTxnStatus=txnObj.createImeTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -createImeTransaction:" + imeCreateTxnStatus, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("IME-I2C- createImeTransaction "+rgtn+" is :"+imeCreateTxnStatus , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
							
								}
								else if ("ARP".equalsIgnoreCase(procPartner))
								{
									String arpCreateTxnStatus="";
									
									try
									{
										arpCreateTxnStatus=txnObj.createArpTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -createArpTransaction:" + arpCreateTxnStatus, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("ARP-I2C- createArpTransaction "+rgtn+" is :"+arpCreateTxnStatus , "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
							
								}
							}
						}
						else if ("HOLD".equalsIgnoreCase(txnAction) && !"151".equalsIgnoreCase(statusCode))// isAML Applicable //151 Code
						{
							int updateCompStatus= -1;
							txnStatusUpData = new ArrayList();
							
							txnStatusUpData.add(groupId);
							txnStatusUpData.add(rgtn);
							txnStatusUpData.add("151");//txn under compliance queue
							txnStatusUpData.add(strUserId);
							
							try
							{
								updateCompStatus = txnQueryCntrl.updateTransactionStatus(txnStatusUpData);
							}
							catch(Throwable t)
							{	
								Logger.log("AML ERROR  in calling updateTransactionStatus for rgtn:" + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("AML_Log_8 : 151 Block UpdateTransactionStatus " +rgtn+ " update: "+updateCompStatus, "API_Transactions.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId);
							
							if (updateCompStatus>0)
							{
								EventHandler eh = new EventHandler();
								eh.setGroupId(groupId);
								eh.setUserId(strUserId);
								eh.setRgtn(rgtn);
								eh.setEventName("ADMIN_MAIL_TXN_STATUS_151");
								eh.raiseEvent();
							}
						}
					}
				}
			}
			else
			{
				Logger.log("No transaction to updated Status", "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
			}
		}
		else
		{
			Logger.log("EastnetStatusUpdateDaemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
		}
		
		String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "";
		String convSendAmount = "",sendModeCode = "",programCode = "",convRate="";
		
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
			Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "EastnetStatusUpdateDaemon.java","EastnetStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
			Logger.log("Error in checkDaemonStatus",  "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		EastnetStatusUpdateDaemon daemon = new EastnetStatusUpdateDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals(((String)grpArr[i])) || "MCPP".equals((String)grpArr[i]) || "MAPP".equals((String)grpArr[i]))
					{
						Logger.log("AML_log_1 Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						EastnetStatusUpdateDaemon mgDeamon = new EastnetStatusUpdateDaemon();
					
						mgDeamon.callEastnetStatusUpdate((String)grpArr[i]);
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "EastnetStatusUpdateDaemon.java", "EastnetStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
