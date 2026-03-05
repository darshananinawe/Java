package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.MoneygramIntegrationController;
import com.api.remitGuru.web.controller.TerrapayIntegrationController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class CancelPendingTxnDaemon {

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
				Logger.log("Error in updateTransfastStatusAndStatusCode", "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastStatusAndStatusCode", "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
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
				Logger.log("Error in updateTransfastStatusAndStatusCode", "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastStatusAndStatusCode", "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
		String CANCEL_PENDING_TXN_TIME 	= RGUtil.checkBlankorNull(EnvProperties.getPropertyValue("CANCEL_PENDING_TXN_TIME"), "60"); 

		query.append(" SELECT						");
		query.append("		a.txnRefNo,				");//0
		query.append("		b.statusCode,			");//1
		query.append("		c.description,			");//2
		query.append("		b.updatedDate,			");//3
		query.append("		a.rgtn	,				");//4
		query.append("		a.payModeType1,			");//5
		query.append("		a.PROCESSINGPARTNER,	");//6
		query.append("		a.sendUserId			");//7
		query.append(" FROM							");
		query.append("		Transactions a,			");
		query.append("		TransactionStatusDetails b,			");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND b.statusCode = c.statusCode 	");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND b.statusCode in ('101')			");
		query.append(" 		AND a.bookingDate  < DateADD(mi, -"+CANCEL_PENDING_TXN_TIME+", CURRENT_TIMESTAMP) 	");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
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
			daemonResult = checkDaemonStatus(groupId, "CANCEL_PENDING_TXN_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("CANCEL_PENDING_TXN_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("CANCEL_PENDING_TXN_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();

			TransFastIntegrations tfIntegrations = new TransFastIntegrations();
			
			HashMap<String, String> resMap = new HashMap<String, String>();

			String strUserId = "";
			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "",paymentModeId = "",sendAmount = "";

			String txnRefNo ="",rgtn = "", tfPin = "", statusCode = "",isreleased = "",processingPartner="";

			ArrayList txnData = new ArrayList();
			ArrayList txnUpData = new ArrayList();
			ArrayList userData = new ArrayList();

			userData.add(groupId);

			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL);
			}

			if(null != txnData &&  txnData.size() > 0)
			{
				Logger.log("txnData size :"+txnData.size(), "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						statusCode			= temp[1] == null ? "" : temp[1];
						rgtn				= temp[4] == null ? "" : temp[4];
						processingPartner	= temp[6] == null ? "" : temp[6];
						strUserId			= temp[7] == null ? "" : temp[7];
					}	
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("txnRefNo :"+txnRefNo+  " tfPin :"+tfPin  +" statusCode : "+statusCode + " isreleased :"+isreleased, "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId);	
					
					String statusName = "",statusId = "",apiCallFlag = "";
					
				
					ArrayList<String[]> rgtnData = new ArrayList<String[]>();
					try
					{
						rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL,groupId);
					}
					
					String roleId = "", convRate = "",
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
						result  = txnQueryCntrl.updateTransactionCancelStatus(transactionData);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "CancelPendingTxnDaemon.java","CancelPendingTxnDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log( "Deleted result :  " + result, "CancelPendingTxnDaemon.java","CancelPendingTxnDaemon", null, Logger.INFO,groupId);
					
					if(result > 0)
					{
						Logger.log("ProcessingPartner : rgtn-"+rgtn+","+processingPartner , "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId.toUpperCase());

						if("TERRAPAY".equalsIgnoreCase(processingPartner))
						{
							TerrapayIntegrationController tpcntrl = new TerrapayIntegrationController();
							ArrayList txnDataTerra = new ArrayList<>();
							
							int updResult = -1;
							
							txnDataTerra.add(groupId);
							txnDataTerra.add(strUserId);
							txnDataTerra.add(rgtn);
							txnDataTerra.add("Y");
							txnDataTerra.add("301");
							txnDataTerra.add("30101");
							txnDataTerra.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
							
							try
							{
								updResult = tpcntrl.updateTerrapayCancelTxn(txnDataTerra);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: updateTerrapayCancelTxn for ref no : " + rgtn, "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL,groupId);
							}

							Logger.log("INFO: updateTerrapayCancelTxn : updResult :"+updResult , "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId.toUpperCase());
						
						}
						else if("MONEYGRAM".equalsIgnoreCase(processingPartner))
						{
							MoneygramIntegrationController tpcntrl = new MoneygramIntegrationController();
							ArrayList txnDataMg = new ArrayList<>();
							
							int updResult = -1;
							
							txnDataMg.add(groupId);
							txnDataMg.add(strUserId);
							txnDataMg.add(rgtn);
							txnDataMg.add("Y");
							txnDataMg.add("301");
							txnDataMg.add("30101");
							txnDataMg.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
							
							try
							{
								updResult = tpcntrl.updateMoneygramCancelTxn(txnDataMg);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: updateMoneygramCancelTxn for ref no : " + rgtn, "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL,groupId);
							}

							Logger.log("INFO: updateMoneygramCancelTxn : updResult :"+updResult , "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId.toUpperCase());
						
						}
						else
						{
							String cancelResp = "";
							ArrayList tfpinRes = new  ArrayList();
							try
							{
								tfpinRes  = txnQueryCntrl.getTfPinFromRGTN(groupId,rgtn);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getTfPinFromRGTN() for refno : " + rgtn, "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL,groupId);
							}
							
							if(tfpinRes != null && tfpinRes.size() > 0)
							{
								String [] tempTfpin	= (String []) tfpinRes.get(0);
								tfPin = tempTfpin[0] == null ? "" : tempTfpin[0];
							}
							
							if(null != tfPin && !"".equals(tfPin))
							{
								try
								{
									cancelResp = tfIntegrations.cancelTransactionIntegration(groupId,strUserId,tfPin,"156");
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + rgtn, "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL,groupId);
								}

								Logger.log(" tfPin :"+tfPin +" cancelResp :"+cancelResp , "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId.toUpperCase());
								
								if("SUCCESS".equals(cancelResp))
								{
									Logger.log("Transaction cancelled at transfast." , "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId.toUpperCase());
								
									ArrayList txnmyData = new ArrayList<>();
									
									int updResult = -1;
									
									txnmyData.add(groupId);
									txnmyData.add(strUserId);
									txnmyData.add(rgtn);
									txnmyData.add(tfPin);
									txnmyData.add("Y");
									txnmyData.add("-7");
									
									try
									{
										updResult = tfcntrl.updateTransfastCancelTxn(txnmyData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateTransfastCancelTxn for ref no : " + rgtn, "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("updateTransfastTransactionDetails : updResult :"+updResult , "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId.toUpperCase());

								}
								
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
									Logger.log("ERROR  in calling updateTransfastStatusAndStatusCode for ref no : " + txnRefNo, "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("updateTransfastStatusAndStatusCode : updResult :"+updResult , "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId.toUpperCase());
							
							}
							else
							{
								Logger.log("tfpin Not found : rgtn :"+rgtn , "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,groupId.toUpperCase());

							}
							
						}
						
					}		
						
				}	
			}	
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL, groupId);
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
		CancelPendingTxnDaemon daemon = new CancelPendingTxnDaemon();	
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
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						CancelPendingTxnDaemon transDeamon = new CancelPendingTxnDaemon();
					
						transDeamon.callTransfastStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "CancelPendingTxnDaemon.java", "CancelPendingTxnDaemon", t, Logger.CRITICAL);
		}
	}
}
