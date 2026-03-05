package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class TerrapayStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public int updateTerrapayViewTxnStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TerrapayTransactionDetails SET			");
			updQry.append("			terrapayStatusCode			= ? ,		");//3
			updQry.append("			terrapayStatusDesc			= ? ,		");//4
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
				Logger.log("Error in updateTerrapayViewTxnStatus"+updateResult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateTerrapayViewTxnStatus"+updateResult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int updateTerrapayRefNumber(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	TerrapayTransactionDetails SET			");
			updQry.append("			terrapayTxnRefNo			= ? ,		");//3
			updQry.append("			terrapayStatusCode			= ? ,		");//4
			updQry.append("			terrapayStatusDesc			= ? ,		");//5
			updQry.append("			statusCode					= ? ,		");//6
			updQry.append("			subStatusCode				= ? ,		");//7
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
				Logger.log("Error in updateTerrapayViewTxnStatus"+updateResult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateTerrapayViewTxnStatus"+updateResult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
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
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
			Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "TerrapayStatusUpdateDaemon.java","TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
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
		query.append("		d.terrapayQuoteId,		");//6
		query.append("		d.terrapayTxnRefNo,		");//7
		query.append("		d.terrapayStatusCode,	");//8
		query.append("		a.sendUserId,			");//9
		query.append("		d.benefitResponseCode,	");//10
		query.append("		d.i2cResponseCode,		");//11
		query.append("		d.benefitResultStatus,	");//12
		query.append("		a.PROCESSINGPARTNER,	");//13
		query.append("		d.tpTxnStatusFlag		");//14
		query.append(" FROM							");
		query.append("		Transactions a,						");
		query.append("		TransactionStatusDetails b,			");
		query.append("		TerrapayTransactionDetails d,		");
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
			Logger.log("Error in getTransactionStatusDetailsLists", "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTerrapayCreateTransactionDetails(String groupId,String userId,String txnRefNo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("		createdDate,			");//0
		query.append("		quoteId					");//1
		query.append(" FROM							");
		query.append("		TerraCreateTranDtls 	");
		query.append(" WHERE						");
		query.append("			reqOrgTranRef = ?	");
		query.append("		AND	userId	= ?			");
		query.append("		AND	groupId = ?			");
		query.append(" ORDER BY createdDate desc		");
	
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
			Logger.log("Error in getTransactionStatusDetailsLists", "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void callTerrapayStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "TERRAPAY_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("TERRAPAY_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("TERRAPAY_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			TerrapayIntegration tpIntegrations = new TerrapayIntegration();
			HashMap<String, String> resMap = new HashMap<String, String>();
			
			String txnRefNo ="",rgtn = "", tpQuoteId = "", statusCode = "",tpTxnRef = "",strUserId = "";
			String benefitResponseCode = "",i2cResponseCode = "",benefitResultStatus = "",tpTxnStatusCode="",procPartner = "",isConfirmed="";
				
			ArrayList txnData = new ArrayList();
			//ArrayList txnUpData = new ArrayList();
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
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						statusCode			= temp[1] == null ? "" : temp[1];
						rgtn				= temp[4] == null ? "" : temp[4];
						tpQuoteId			= temp[6] == null ? "" : temp[6];
						tpTxnRef			= temp[7] == null ? "" : temp[7];
						tpTxnStatusCode		= temp[8] == null ? "" : temp[8].trim();
						strUserId			= temp[9] == null ? "" : temp[9];
						benefitResponseCode	= temp[10] == null ? "" : temp[10];
						i2cResponseCode		= temp[11] == null ? "" : temp[11];
						benefitResultStatus	= temp[12] == null ? "" : temp[12];
						procPartner 		= temp[13] == null ? "" : temp[13];
						isConfirmed 		= temp[14] == null ? "" : temp[14].trim();
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+txnRefNo+  " tpTxnRef :"+tpTxnRef  +" statusCode : "+statusCode + " tpTxnStatusCode :"+tpTxnStatusCode+ " procPartner :"+procPartner, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);	
					
					String tpTxnErrDesc = "",tpTxnErrCode="",tpViewTxnStatus = "",apiCallFlag = "";
					
					if(!"TERRAPAY".equalsIgnoreCase(procPartner))
					{
						continue;
					}
					
					if("S".equalsIgnoreCase(isConfirmed) && null != tpTxnRef && !"".equalsIgnoreCase(tpTxnRef))
					{
						String failedResCodes = EnvProperties.getPropertyValue("TERRAPAY_FAILED_TXN_RES_CODES") == null ? "" : EnvProperties.getPropertyValue("TERRAPAY_FAILED_TXN_RES_CODES"); 
						
						ArrayList accStatusReq=new ArrayList();
						accStatusReq.add(groupId);
						accStatusReq.add(strUserId);
						accStatusReq.add(tpTxnRef); //check status with terrapay ref no
						
						//call terrapay status enquiry
						try
						{
							resMap = tpIntegrations.viewTransactionStatus(accStatusReq);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling terrapay viewTransactionStatus API for txnRef : "+tpTxnRef , "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
							
						if(null != resMap && resMap.size() > 0)
						{	
							tpViewTxnStatus		=  resMap.get("transactionStatus") == null ? "" : resMap.get("transactionStatus");
							tpTxnErrDesc 		=  resMap.get("errorDescription") == null ? "" : resMap.get("errorDescription");
							tpTxnErrCode 		=  resMap.get("errorCode") == null ? "" : resMap.get("errorCode").trim();
						}
						
						Logger.log("viewTransactionStatus API Response:"+tpTxnRef+"txnRefNo :"+txnRefNo+  ",tpViewTxnStatus :"+tpViewTxnStatus  +",tpTxnErrDesc : "+tpTxnErrDesc+","+tpTxnErrCode, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);
						
						if(!"".equals(tpViewTxnStatus) && !"".equals(tpViewTxnStatus))
						{
							// update status responses in transfast transaction details
							String tpViewTxnStatusCode="",tpViewTxnStatusDes="";
							
							if(null != tpViewTxnStatus && !"".equals(tpViewTxnStatus) && tpViewTxnStatus.indexOf(":") > -1)
							{
								try
								{
									tpViewTxnStatusCode = tpViewTxnStatus.split(":")[0];
									tpViewTxnStatusDes = tpViewTxnStatus.split(":")[1];
								}
								catch(Throwable t)
								{
									Logger.log("Error while splitting terrapayTxnStatus : " + tpViewTxnStatus, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("After Split tpViewTxnStatusCode :: " + tpViewTxnStatusCode + " :: tpViewTxnStatusDes :: " + tpViewTxnStatusDes + " :: txnRefNo :: " + txnRefNo, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								if(null != tpViewTxnStatusCode && !"".equals(tpViewTxnStatusCode))
								{
									
									ArrayList txnUpData=new ArrayList();
									String upStaCode="152";
									//String sucResCodes = ",3027,3000,3050,3150,3211,3212,3213,3214,3004,";
									String sucResCodes = EnvProperties.getPropertyValue("TERRAPAY_SUCCESS_TXN_RES_CODES") == null ? "" : EnvProperties.getPropertyValue("TERRAPAY_SUCCESS_TXN_RES_CODES"); 


									if(sucResCodes.indexOf(","+tpViewTxnStatusCode+",") > -1)
									{
										if ("3000".equalsIgnoreCase(tpViewTxnStatusCode))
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
												Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
							
											Logger.log("Update Txn Status 3000 in TerrapayTransactionDetails: " +rgtn + ",updated in TransactionStatus is :"+updateReult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);
											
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
										
										txnUpData = new ArrayList();
										int updResult = -1;
										
										txnUpData.add(groupId);//0
										txnUpData.add(strUserId);//1
										txnUpData.add(rgtn);//2
										txnUpData.add(tpViewTxnStatusCode);//3
										txnUpData.add(tpViewTxnStatusDes);//4
										txnUpData.add(upStaCode);//5
										txnUpData.add("");//6
										txnUpData.add("N");	//7 is cancelled
										txnUpData.add("-7");//8 UpdatedBy
										
										try
										{
											updResult = updateTerrapayViewTxnStatus(txnUpData);//tfcntrl.
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling updateTerrapayViewTxnStatus for ref no : " + txnRefNo+":"+upStaCode, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("Update Txn Status in TerrapayTransactionDetails"+upStaCode+" & "+tpViewTxnStatusCode+"-Updated:"+updResult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
									}
								}
							}
						}
						
						if(failedResCodes.indexOf(","+tpTxnErrCode+",") > -1)
						{
							int limitReset = -1;
							
							try
							{
								limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateTransactionCancelFromGatewayStatus for rgtn  : " + rgtn, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("TERRAPAY Status CANCEL updateTransactionCancelFromGatewayStatus"+limitReset, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

							ArrayList txnUpData = new ArrayList();
							
							int updResult = -1;
							
							txnUpData.add(groupId);				//0
							txnUpData.add(strUserId);			//1
							txnUpData.add(rgtn);				//2
							txnUpData.add(tpTxnErrCode);		//3
							txnUpData.add(tpTxnErrDesc);		//4
							txnUpData.add("301");				//5
							txnUpData.add("30101");				//6
							txnUpData.add("Y");					//7 is cancelled
							txnUpData.add("-7");				//8 UpdatedBy
							
							try
							{
								updResult = updateTerrapayViewTxnStatus(txnUpData);//tfcntrl.
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateTerrapayViewTxnStatus for ref no : " + txnRefNo+":"+"301", "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("TERRAPAY Status CANCEL : Update Txn Status in TerrapayTransactionDetails"+"-301"+" & "+tpTxnErrCode+"-Updated:"+updResult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
																									
						}
					}
					else if ("S".equalsIgnoreCase(isConfirmed) && "".equalsIgnoreCase(tpTxnRef))
					{
						RGUtil rgUtilObj= new RGUtil();
						ArrayList tpCreateTxnData = new ArrayList();
						int timeDiffrence=0;
						int statusCheck=600;
						String tpCreateTxnDate="";
						
						String failedResCodes 		= EnvProperties.getPropertyValue("TERRAPAY_FAILED_TXN_RES_CODES") == null ? "" : EnvProperties.getPropertyValue("TERRAPAY_FAILED_TXN_RES_CODES"); 
						String statusCheckInterval 	= EnvProperties.getPropertyValue("TERRAPAY_STATUS_CHECK_INTERVAL") == null ? "600" : EnvProperties.getPropertyValue("TERRAPAY_STATUS_CHECK_INTERVAL"); 
						
						if (null != statusCheckInterval && !"".equalsIgnoreCase(statusCheckInterval))
						{
							statusCheck = Integer.parseInt(statusCheckInterval); 
						}
						
						SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
						String currentTimeStamp = sdf1.format(new Date());
						
						try
						{
							tpCreateTxnData  = getTerrapayCreateTransactionDetails(groupId,strUserId,txnRefNo);
						}
						catch(Throwable t)
						{
							Logger.log("ERROR: Could Not Get Records By getTerrapayCreateTransactionDetails  : ", "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
						
						if(tpCreateTxnData != null &&  tpCreateTxnData.size() > 0)
						{
							String [] temp1		= (String [])tpCreateTxnData.get(0);
							try
							{
								tpCreateTxnDate	= temp1[0] == null ? "" : temp1[0];
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: error in reading getTerrapayCreateTransactionDetails Records: ", "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL);
							}
						}
						
						Logger.log("getTerrapayCreateTransactionDetails :"+txnRefNo+",tpCreateTxnDate :"+tpCreateTxnDate+",currentTimeStamp :"+currentTimeStamp+",statusCheck :"+statusCheck, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);
						
						if (!"".equalsIgnoreCase(tpCreateTxnDate) && !"".equalsIgnoreCase(currentTimeStamp))
						{
							timeDiffrence=rgUtilObj.calculateTimeDifference(tpCreateTxnDate,currentTimeStamp,"yyyy-MM-dd HH:mm:ss.SSS",groupId);
						
							Logger.log("getTerrapayCreateTransactionDetails :"+txnRefNo+",timeDiffrence :"+timeDiffrence, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);

							if (timeDiffrence>statusCheck)
							{
								String transactionReference="";
								ArrayList accStatusReq=new ArrayList();
								accStatusReq.add(groupId);
								accStatusReq.add(strUserId);
								accStatusReq.add(txnRefNo); //if terrapay ref number is blank then check status with DR ref no
								
								//call terrapay status enquiry
								try
								{
									resMap = tpIntegrations.viewTransactionStatus(accStatusReq);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling terrapay viewTransactionStatus API for txnRef : "+tpTxnRef , "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
									
								if(null != resMap && resMap.size() > 0)
								{	
									tpViewTxnStatus		=  resMap.get("transactionStatus") == null ? "" : resMap.get("transactionStatus");
									transactionReference=  resMap.get("transactionReference") == null ? "" : resMap.get("transactionReference");
									tpTxnErrDesc 		=  resMap.get("errorDescription") == null ? "" : resMap.get("errorDescription");
									tpTxnErrCode 		=  resMap.get("errorCode") == null ? "" : resMap.get("errorCode").trim();
								}
								
								Logger.log("viewTransactionStatus API Response:"+txnRefNo+"tpTxnRef :"+transactionReference+  ",tpViewTxnStatus :"+tpViewTxnStatus  +",tpTxnErrDesc : "+tpTxnErrDesc+","+tpTxnErrCode, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								if(!"".equals(tpViewTxnStatus) && !"".equals(transactionReference))
								{
									// update status responses in transfast transaction details
									String tpViewTxnStatusCode="",tpViewTxnStatusDes="";
									
									if(null != tpViewTxnStatus && !"".equals(tpViewTxnStatus) && tpViewTxnStatus.indexOf(":") > -1)
									{
										try
										{
											tpViewTxnStatusCode = tpViewTxnStatus.split(":")[0];
											tpViewTxnStatusDes = tpViewTxnStatus.split(":")[1];
										}
										catch(Throwable t)
										{
											Logger.log("Error while splitting terrapayTxnStatus : " + tpViewTxnStatus, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("After Split tpViewTxnStatusCode :: " + tpViewTxnStatusCode + " :: tpViewTxnStatusDes :: " + tpViewTxnStatusDes + " :: txnRefNo :: " + txnRefNo, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);
										
										if(null != tpViewTxnStatusCode && !"".equals(tpViewTxnStatusCode))
										{
											
											ArrayList txnUpData=new ArrayList();
											String upStaCode="152";
											String sucResCodes = EnvProperties.getPropertyValue("TERRAPAY_SUCCESS_TXN_RES_CODES") == null ? "" : EnvProperties.getPropertyValue("TERRAPAY_SUCCESS_TXN_RES_CODES"); 


											if(sucResCodes.indexOf(","+tpViewTxnStatusCode+",") > -1)
											{
												if ("3000".equalsIgnoreCase(tpViewTxnStatusCode))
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
														Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
													}
									
													Logger.log("Update Txn Status 3000 in TerrapayTransactionDetails: " +rgtn + ",updated in TransactionStatus is :"+updateReult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId);
													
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
												
												txnUpData = new ArrayList();
												int updResult = -1;
												
												txnUpData.add(groupId);	//0
												txnUpData.add(strUserId);//1
												txnUpData.add(rgtn);//2
												txnUpData.add(transactionReference);//3
												txnUpData.add(tpViewTxnStatusCode);//4
												txnUpData.add(tpViewTxnStatusDes);//5
												txnUpData.add(upStaCode);//6
												txnUpData.add("");//7
												txnUpData.add("-7");//8 UpdatedBy
												
												try
												{
													updResult = updateTerrapayRefNumber(txnUpData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR  in calling updateTerrapayRefNumber for ref no : " + txnRefNo+":"+upStaCode, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
												}
												Logger.log("Update Txn Status in TerrapayTransactionDetails"+upStaCode+" & "+tpViewTxnStatusCode+","+transactionReference+"-Updated:"+updResult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
											}
										}
									}
								}
								else if(failedResCodes.indexOf(","+tpTxnErrCode+",") > -1)
								{
									int limitReset = -1;
									
									try
									{
										limitReset = updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransactionCancelFromGatewayStatus for rgtn  : " + rgtn, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("TERRAPAY Status CANCEL updateTransactionCancelFromGatewayStatus"+limitReset, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());

									ArrayList txnUpData = new ArrayList();
									
									int updResult = -1;
									
									txnUpData.add(groupId);				//0
									txnUpData.add(strUserId);			//1
									txnUpData.add(rgtn);				//2
									txnUpData.add(tpTxnErrCode);		//3
									txnUpData.add(tpTxnErrDesc);		//4
									txnUpData.add("301");				//5
									txnUpData.add("30101");				//6
									txnUpData.add("Y");					//7 is cancelled
									txnUpData.add("-7");				//8 UpdatedBy
									
									try
									{
										updResult = updateTerrapayViewTxnStatus(txnUpData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTerrapayViewTxnStatus for ref no : " + txnRefNo+":"+"301", "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("TERRAPAY Status CANCEL : Update Txn Status in TerrapayTransactionDetails"+"-301"+" & "+tpTxnErrCode+"-Updated:"+updResult, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
																											
								}
							}
							else
							{
								Logger.log("time difference" + timeDiffrence +",statusCheck:"+statusCheck, "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO, groupId);
							}
							
						}
					}
				}
			}	
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		TerrapayStatusUpdateDaemon daemon = new TerrapayStatusUpdateDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals(((String)grpArr[i])) || "MAPP".equals((String)grpArr[i]) || "PRB".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TerrapayStatusUpdateDaemon terraDeamon = new TerrapayStatusUpdateDaemon();
					
						terraDeamon.callTerrapayStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TerrapayStatusUpdateDaemon.java", "TerrapayStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
