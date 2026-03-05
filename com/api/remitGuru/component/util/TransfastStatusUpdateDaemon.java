package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class TransfastStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public int updateTransfastStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			transfastStatus			= ? ,			");//3
			updQry.append("			transfastStatusDesc			= ? ,		");//4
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
				Logger.log("Error in updateTransfastStatusAndStatusCode", "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastStatusAndStatusCode", "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int updateTransfastStatusAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			transfastStatus			= ? ,			");//3
			updQry.append("			transfastStatusDesc			= ? ,		");//4
			updQry.append("			statusCode					= ? ,		");//5
			updQry.append("			substatusCode				= ? ,		");//6
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//7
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
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(7));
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
				Logger.log("Error in updateTransfastStatusAndStatusCode", "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastStatusAndStatusCode", "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			updateResult = -1;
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
		query.append("		a.txnRefNo,				");
		query.append("		b.statusCode,			");
		query.append("		c.description,			");
		query.append("		b.updatedDate,			");
		query.append("		a.rgtn	,				");
		query.append("		a.payModeType1,			");
		query.append("		d.tfPin,				");
		query.append("		d.isreleased,			");
		query.append("		d.statusCode,			");
		query.append("		a.sendUserId,			");
		query.append("		d.benefitResponseCode,	");
		query.append("		d.i2cResponseCode,		");
		query.append("		d.benefitResultStatus,	");
		query.append("		d.paymentStatus	,		");
		query.append("		a.isComplianceApp,		");
		query.append("		a.PROCESSINGPARTNER		");
		query.append(" FROM							");
		query.append("		Transactions a,			");
		query.append("		TransactionStatusDetails b,			");
		query.append("		TransfastTransactionDetails d,		");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND	a.rgtn = d.rgtn					");
		query.append("		AND	b.rgtn = d.rgtn					");
		query.append("		AND b.statusCode = c.statusCode 	");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND b.statusCode in ('152')			");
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
			Logger.log("Error in getTransactionStatusDetailsLists", "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void callTransfastStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "TRANSFAST_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("TRANSFAST_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("TRANSFAST_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			
			TransFastIntegrations tfIntegrations = new TransFastIntegrations();
						
			HashMap<String, String> resMap = new HashMap<String, String>();
			
			String strUserId = "";
			
			String txnRefNo ="",rgtn = "", tfPin = "", statusCode = "",isreleased = "";
			
			String benefitResponseCode = "",i2cResponseCode = "",benefitResultStatus = "",paymentStatus  = "",txnComplianceFlag="",procPartner = "";
				
			ArrayList txnData = new ArrayList();
			ArrayList txnUpData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			//userData.add("2022-03-10");
			//userData.add("2022-03-10");
			
			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("txnData size :"+txnData.size(), "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo		= temp[0] == null ? "" : temp[0];
						statusCode		= temp[1] == null ? "" : temp[1];
						rgtn			= temp[4] == null ? "" : temp[4];
						tfPin			= temp[6] == null ? "" : temp[6];
						isreleased		= temp[7] == null ? "" : temp[7];
						strUserId		= temp[9] == null ? "" : temp[9];
						benefitResponseCode	= temp[10] == null ? "" : temp[10];
						i2cResponseCode		= temp[11] == null ? "" : temp[11];
						benefitResultStatus	= temp[12] == null ? "" : temp[12];
						paymentStatus	= temp[13] == null ? "" : temp[13];
						txnComplianceFlag = temp[14] == null ? "" : temp[14];
						procPartner = temp[15] == null ? "" : temp[15];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("txnRefNo :"+txnRefNo+  " tfPin :"+tfPin  +" statusCode : "+statusCode + " isreleased :"+isreleased+ " procPartner :"+procPartner, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);	
					
					String statusName = "",statusId = "",apiCallFlag = "";
					
					
					if(!("BATELCO".equalsIgnoreCase(procPartner) || "MASTERCARD".equalsIgnoreCase(procPartner)))
					{
						continue;
					}
						
					if("Y".equals(isreleased))
					{
						try
						{
							resMap = tfIntegrations.transfastStatusApi(groupId,tfPin);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling transfastStatusApi for ref no : " , "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
							
						if(null != resMap && resMap.size() > 0)
						{	
							statusName = resMap.get("statusName") == null ? "" : resMap.get("statusName");
							statusId =  resMap.get("statusId") == null ? "" : resMap.get("statusId");	
						}
						
						Logger.log("tfPin :"+tfPin+  " statusId :"+statusId  +" statusName : "+statusName + " txnRefNo :"+txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
						
						if(!"".equals(statusId) && !"".equals(statusName))
						{
							// update status responses in transfast transaction details
			
							txnUpData = new ArrayList<>();
							
							int updResult = -1;
							
							txnUpData.add(groupId);//0
							txnUpData.add(strUserId);//1
							txnUpData.add(rgtn);//2
							txnUpData.add(statusId);//3
							txnUpData.add(statusName);//4
							txnUpData.add("-7");//5
							
							try
							{
								updResult = updateTransfastStatus(txnUpData);//tfcntrl.
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateTransfastStatus for ref no : " + txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("updateTransfastStatus : updResult :"+updResult , "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
						}
						
						//if pending to release 
						if("R".equalsIgnoreCase(statusId))
						{
							String releaseResp = "";
						
							try
							{
								releaseResp = tfIntegrations.releaseTransactionIntegration(groupId,strUserId,tfPin);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
			
							Logger.log("transfast release result :  tfPin :"+tfPin +" releaseResp :"+releaseResp , "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
							
							if("SUCCESS".equalsIgnoreCase(releaseResp))
							{
								ArrayList txnrelData = new ArrayList<>();
								
								int updResult = -1;
								
								txnrelData.add(groupId);
								txnrelData.add(strUserId);
								txnrelData.add(rgtn);
								txnrelData.add(tfPin);
								txnrelData.add("Y");
								txnrelData.add("-7");
								
								try
								{
									updResult = tfcntrl.updateTransfastTransactionDetails(txnrelData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransfastTransactionDetails for ref no : " + txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("release : updateTransfastTransactionDetails : updResult :"+updResult , "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								if(updResult > 0)
								{
									
									ArrayList<String[]> rgtnData = new ArrayList<String[]>();
									try
									{
										rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
											intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
											agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
											 subStatusCode = "", convSendAmount = "",sendModeCode = "",programCode = "",amtPayable= "";
									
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
										amtPayable 			= temp1[67] == null ? "" : temp1[67];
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
									transactionData.add(limitApplicableFlag);//12
									
									int result1	= -1;
									
									try
									{
										result1  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
							
									Logger.log( "updateSenderTransactionDetails result :  " + result1, "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
									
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
										Logger.log("ERROR  in calling updateAmtArrivedInTransactionStatus for rgtn : " + rgtn, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
					
									Logger.log(" updateAmtArrivedInTransactionStatus for rgtn : " +rgtn + " amtupdateReult : "+amtupdateReult, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
									
								}
							}
							else
							{
								Logger.log("failed to release Transfast Transaction for ref no  : "+ txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
							}
						}
						
						Logger.log("benefitResponseCode :"+benefitResponseCode+  " benefitResultStatus :"+benefitResultStatus  +" i2cResponseCode : "+i2cResponseCode + " isreleased :"+isreleased, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);	

						//status Paid - success
						if("P".equals(statusId) && "152".equals(statusCode) && (("00".equals(benefitResponseCode) && ("CAPTURED".equals(benefitResultStatus) || "SUCCESS".equals(benefitResultStatus))) || "00".equals(i2cResponseCode) ||  "SUCCESS".equalsIgnoreCase(paymentStatus) || "BPI".equals(groupId) || "SDD".equals(groupId) || "MBME".equals(groupId)|| "DTBK".equals(groupId) || "DTBU".equals(groupId) || "DTBT".equals(groupId) || "BCP".equals(groupId)))
						{
							//update Transaction status to 203 - amount deleivered
							int updateReult= -1;
							txnUpData = new ArrayList();
				
							txnUpData.add(groupId);
							txnUpData.add(rgtn);
							txnUpData.add("203");//amount deleivered
							txnUpData.add(strUserId);
			
							try
							{
								updateReult = txnQueryCntrl.updateTransactionStatus(txnUpData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
			
							Logger.log("Payment Transaction : updateTransactionStatus for rgtn : " +rgtn + " updateReult : "+updateReult, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
			
							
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
								
								// update status Code and status responses in transfast transaction details
			
								txnUpData = new ArrayList<>();
								
								int updResult = -1;
								
								txnUpData.add(groupId);//0
								txnUpData.add(strUserId);//1
								txnUpData.add(rgtn);//2
								txnUpData.add(statusId);//3
								txnUpData.add(statusName);//4
								txnUpData.add("203");// amount deleivered //5
								txnUpData.add("");// sub status code//6
								txnUpData.add("-7");//9
								
								try
								{
									updResult = updateTransfastStatusAndStatusCode(txnUpData);//tfcntrl.
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransfastStatusAndStatusCode for ref no : " + txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("updateTransfastStatusAndStatusCode : updResult :"+updResult , "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
			
								/*if(updResult > 0)
								{
									ArrayList<String[]> rgtnData = new ArrayList<String[]>();
									try
									{
										rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
									transactionData.add(sendAmount);//9
									transactionData.add(sendModeCode);//10
									transactionData.add(programCode);//11
									transactionData.add(limitApplicableFlag);//12
									
									int result	= -1;
									
									try
									{
										result  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
							
									Logger.log( "updateSenderTransactionDetails result :  " + result, "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
									
								}*/
							}
						}
						
						//if status cancel
						if("C".equals(statusId))
						{
							ArrayList<String[]> rgtnData = new ArrayList<String[]>();
							try
							{
								rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
							
							int result	= -1;
							
							try
							{
								result  = txnQueryCntrl.updateTransactionCancelFromGatewayStatus(transactionData);
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log( "Deleted result :  " + result, "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
							
							if(result > 0)
							{
								// update status Code and status responses in transfast transaction details
			
								txnUpData = new ArrayList<>();
								
								int updResult = -1;
								
								txnUpData.add(groupId);//0
								txnUpData.add(strUserId);//1
								txnUpData.add(rgtn);//2
								txnUpData.add(statusId);//3
								txnUpData.add(statusName);//4
								txnUpData.add("301");// cancel //5
								txnUpData.add("30101");// sub status code//6
								txnUpData.add("-7");//9
								
								try
								{
									updResult = updateTransfastStatusAndStatusCode(txnUpData);//tfcntrl.
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransfastStatusAndStatusCode for ref no : " + txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("updateTransfastStatusAndStatusCode : updResult :"+updResult , "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
						}
					}
					else
					{
						//release the transaction
						String releaseResp = "";
						if (!"Y".equalsIgnoreCase(txnComplianceFlag))
						{
							try
							{
								releaseResp = tfIntegrations.releaseTransactionIntegration(groupId,strUserId,tfPin);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
						}
						
						Logger.log("transfast release result :  tfPin :"+tfPin +" txnComplianceFlag :"+txnComplianceFlag +",releaseResp"+releaseResp, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
						
						if("SUCCESS".equalsIgnoreCase(releaseResp))
						{
							ArrayList txnrelData = new ArrayList<>();
							
							int updResult = -1;
							
							txnrelData.add(groupId);
							txnrelData.add(strUserId);
							txnrelData.add(rgtn);
							txnrelData.add(tfPin);
							txnrelData.add("Y");
							txnrelData.add("-7");
							
							try
							{
								updResult = tfcntrl.updateTransfastTransactionDetails(txnrelData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateTransfastTransactionDetails for ref no : " + txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("release : updateTransfastTransactionDetails : updResult :"+updResult , "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
						
							if(updResult > 0)
							{
								
								ArrayList<String[]> rgtnData = new ArrayList<String[]>();
								try
								{
									rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
								transactionData.add(limitApplicableFlag);//12
								
								int result1	= -1;
								
								try
								{
									result1  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
						
								Logger.log( "updateSenderTransactionDetails result :  " + result1, "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
							}
						}
						else
						{
							Logger.log("failed to release Transfast Transaction for ref no  : "+ txnRefNo+"-"+tfPin, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
						}
					}
				}
			}	
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastStatusUpdateDaemon daemon = new TransfastStatusUpdateDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals(((String)grpArr[i]))|| "MAPP".equals((String)grpArr[i])|| "DTBT".equals((String)grpArr[i]) || "DTBU".equals((String)grpArr[i]) || "DTBK".equals((String)grpArr[i]) || "BCP".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastStatusUpdateDaemon transDeamon = new TransfastStatusUpdateDaemon();
					
						transDeamon.callTransfastStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
