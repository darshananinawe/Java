package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

/**
 * @author adnan.sayed
 *
 */
public class RebateManagementDaemon {
	
	/**
	 * @param args
	 */
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	public void callRebateMgmtDaemon(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "Rebate_Management_DAEMON");
		} catch (Exception e) {
			Logger.log("Rebate_Management_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, "RebateManagementDaemon.java", "RebateManagementDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("\n\n Rebate_Management_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "RebateManagementDaemon.java", "RebateManagementDaemon", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {
			int updateResult = -1;
			try {
				
					updateResult = processRebateData(groupId);		
					
			} catch (Throwable t) {
				Logger.log("4003 Error in calling RebateIntegration()  ", "RebateManagementDaemon.java", "RebateManagementDaemon", t, Logger.CRITICAL, groupId);
			}
			// update TreasuryRate Integration data end
			Logger.log("processRebate updateResult :" + updateResult , "RebateManagementDaemon.java", "RebateManagementDaemon", null, Logger.INFO, groupId);

		} else {
			Logger.log("Rebate_Management_DAEMON \nDaemon Status :" + daemonStatus + ": Rebate Daemon Active :" + daemonIsActive, "RebateManagementDaemon.java", "RebateManagementDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public ArrayList getTxnDetailsLst(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		StringBuffer selQry		        = new StringBuffer();

		try
		{
			selQry.append(" SELECT																						");	
			selQry.append(" 	t.txnRefNo ,																			");	//0
			selQry.append(" 	t.rgtn ,																				");	//1
			// selQry.append(" 	t.sendAmount ,																			");	//2
			selQry.append(" 	t.enteredAmount ,																		");	//2
			selQry.append(" 	t.recvAmount ,																			"); //3
			selQry.append(" 	t.interimConversionRate,																"); //4
			selQry.append(" 	am.settlementCurrency																	"); //5
			selQry.append(" 	,trm.usd_recvcurr_transfer_rate															"); //6
			selQry.append(" FROM																						");
			selQry.append(" 	 Transactions t																			");
			selQry.append(" 	 ,TransactionStatusDetails tsd															");
			selQry.append(" 	 , AgencyMaster am																		");
			selQry.append(" 	 , TreasuraryRateMaster trm																");
			selQry.append(" 	WHERE 																					");
			selQry.append(" 	t.sendGroupId = ?																		");
			selQry.append(" 	AND t.rgtn = tsd.rgtn																	");
			selQry.append(" 	AND t.agencyId = am.agencyId															");
			selQry.append(" 	AND trm.recvCurrencyCode = t.recvCurrency												");
			selQry.append(" 	AND t.rgtn not in (	select rgtn from GroupTxnRebateDtls gtrd where gtrd.groupId = ? )	");
			selQry.append(" 	AND tsd.statusCode  = '203'																");
			// selQry.append(" 	AND tsd.statusCode not in ('204','208','210','301','303','304','307')					");
			// selQry.append(" 	AND (t.recvAmount BETWEEN '10' AND '100')												");
			// selQry.append(" 	AND t.rgtn in ('51311355120414')											");
			
			params.add(groupId);
			paramTypes.add(0);
			
			params.add(groupId);
			paramTypes.add(0);
						
			try
			{
				
				recordData = repository.getRepositoryItems(selQry, params, paramTypes, groupId);	
				Logger.log("\n\n 40 getTxnDetailsLst : "+selQry.toString() + "\n params : " + params + "\n recordData : " + recordData.size(), "RebateManagementDaemon.java", "rebateManagementDaemon", null, Logger.INFO);			
			}catch(Throwable t) {
				Logger.log("Error in getTxnDetailsLst", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL,groupId);
				recordData = null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDetailsLst", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			selQry      = null;
			params      = null;
			paramTypes  = null;
		}

		return recordData;
	}
	
	public ArrayList getSingleTxnRebateDetailsLst(String groupId,String rgtn, Double t_sendAmount)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		StringBuffer selQry		        = new StringBuffer();

		try
		{
			selQry.append(" SELECT 												");	
			selQry.append(" 	rebateType ,									");	//0
			selQry.append(" 	rebateAmount ,									");	//1
			selQry.append(" 	sendShareValue ,								");	//2
			selQry.append(" 	sendShareType ,									");	//3
			selQry.append(" 	sendShareCurrency ,								");	//4
			selQry.append(" 	sendAgencyAccount ,								");	//5
			selQry.append(" 	recvAgencyAccount, 								");	//6
			selQry.append(" 	(select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencyCode = am.settlementCurrency ) ");	//7
			selQry.append(" FROM												");
			selQry.append(" 	 GroupAgencyRebateConfiguration garc			");
			selQry.append(" 	, AgencyMaster am 								");
			selQry.append(" 	, Transactions t 								");
			selQry.append(" 	, Sender sm 									");
			selQry.append(" 	,TransactionStatusDetails tsd 					");
			selQry.append(" WHERE	 											");
			selQry.append(" 	garc.groupId = t.sendGroupId AND garc.sendCountryCode = t.sendCountryCode 	");
			selQry.append(" 	AND garc.sendCurrencyCode = t.sendCurrencyCode  							");
			selQry.append(" 	AND garc.recvCountryCode = t.recvCountryCode  								");
			selQry.append(" 	AND garc.recvCurrencyCode = t.recvCurrencyCode								");
			selQry.append(" 	AND garc.sendAgencyId = t.agencyId											");
			selQry.append(" 	AND am.agencyId = t.agencyId 												");
			selQry.append(" 	AND am.groupId = t.sendGroupId 												");
			//selQry.append(" 	AND garc.recvAgencyId = t.PROCESSINGPARTNER 								");
			selQry.append(" 	AND t.rgtn= tsd.rgtn AND garc.recvAgencyId = tsd.PAYOUTPROCESSINGPARTNER  	");
			selQry.append(" 	AND t.receiverType = garc.recvCustomerType 									");
			selQry.append(" 	AND t.sendgroupid = sm.groupid 												");
			selQry.append(" 	AND t.sendUserId = sm.userId 												");
			selQry.append(" 	AND garc.sendCustomerType = sm.customerType 								");
			selQry.append(" 	AND garc.isActive = 'Y'  													");
			selQry.append(" 	AND t.bookingDate >= garc.createdDate  										");
			selQry.append(" 	AND t.rgtn = ?  															");//agnSettlementCurr		
			selQry.append(" 	AND garc.groupId = ?														");
			selQry.append(" 	AND (? BETWEEN rangeFrom AND rangeTo)										");
			
			params.add(rgtn);
			paramTypes.add(0);
			
			params.add(groupId);
			paramTypes.add(0);
			
			// params.add(""+recvAmount);
			params.add(""+t_sendAmount);
			paramTypes.add(0);
						
			try
			{
				recordData = repository.getRepositoryItems(selQry, params, paramTypes, groupId);	
				Logger.log("\n\n 177 getSingleTxnDetailsLst : "+ selQry.toString() + "\n params : " + params + "\n recordData : " + recordData.size(), "RebateManagementDaemon.java", "rebateManagementDaemon", null, Logger.INFO);			
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnDetailsLst", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL,groupId);
				recordData = null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDetailsLst", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			selQry      = null;
			params      = null;
			paramTypes  = null;
		}

		return recordData;
	}
	
	public int insertGroupTxnRebateDtls(ArrayList grpCtryCurrencyInfo, String strGroupId)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insUpdQry		                 = new StringBuffer();
		int insertResult		                     = -1;		

		try
		{
					insUpdQry	= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
						insUpdQry.append(" INSERT INTO  GroupTxnRebateDtls 	(								");			//0 SYSTEM         				
						insUpdQry.append("   	groupId       		,										");	//1		//1 strGroupId       
						insUpdQry.append("   	RGTN  				,										");	//2     //2 RGTN       
						insUpdQry.append("   	sendAgencyAccount 	,										");	//3     //3 sendAgencyAccount       
						insUpdQry.append("   	recvAgencyAccount  	,										");	//4     //4 recvAgencyAccount       
						insUpdQry.append("   	rebateType 			,										");	//5     //5 rebateType       
						insUpdQry.append("   	rebateAmount    	,										");	//6     //6 rebateAmount       
						insUpdQry.append("   	sendShareCurrency	,										");	//7     //7 sendShareCurrency       
						insUpdQry.append("   	sendShareValue		,										");	//8     //8 sendShareValue       
						insUpdQry.append("   	sendShareType		,										");	//9     //9 sendShareType       
						insUpdQry.append("   	calculatedRebateAmnt		,								");	//10    //10 calculatedRebateAmnt       
						insUpdQry.append("   	calculatedSendShareValue	,								");	//11    //11 calculatedSendShareValue    
						insUpdQry.append("   	settlementCurrency			,								");	//12    //12 settlementCurrency       
						insUpdQry.append("   	calSendShareValueInSettCurr	,								");	//13    //13 calSendShareValueInSettCurr 
						insUpdQry.append("   	groupShareValue				,   							");	//14    //14 groupShareValue       
						insUpdQry.append("   	groupShareCurrency 			,								");	//15    //15 groupShareCurrency        
						insUpdQry.append("   	createdBy       			,								");	//16
						insUpdQry.append("   	createdDate       			,								");	//17
						insUpdQry.append("   	updatedBy        			,								");	//18
						insUpdQry.append("   	updatedDate ) VALUES(      									");	//19
						
						insUpdQry.append("   	?, 															");	//1
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	//8
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	//10
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	//15
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	GETDATE(),													");	
						insUpdQry.append("   	?,															");	//19
						insUpdQry.append("   	GETDATE() )													");	//21	
				
						params.add((String)grpCtryCurrencyInfo.get(1));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(2));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(3));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(4));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(5));
						paramTypes.add(0);	
						params.add(grpCtryCurrencyInfo.get(6));
						paramTypes.add(4);	
						params.add((String)grpCtryCurrencyInfo.get(7));
						paramTypes.add(0);	
						params.add(grpCtryCurrencyInfo.get(8));
						paramTypes.add(4);	
						params.add((String)grpCtryCurrencyInfo.get(9));
						paramTypes.add(0);	
						params.add(grpCtryCurrencyInfo.get(10));
						paramTypes.add(4);	
						params.add(grpCtryCurrencyInfo.get(11));
						paramTypes.add(4);	
						params.add((String)grpCtryCurrencyInfo.get(12));
						paramTypes.add(0);	
						params.add(grpCtryCurrencyInfo.get(13));
						paramTypes.add(4);	
						params.add(grpCtryCurrencyInfo.get(14));
						paramTypes.add(4);	
						params.add((String)grpCtryCurrencyInfo.get(15));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(0));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(0));
						paramTypes.add(0);	
					
					try 
					{
						insertResult = repository.executeQuery(insUpdQry, params, paramTypes, strGroupId);
						Logger.log("\n\n 292 rebateDataSetup :"+ insUpdQry +  "  \n  params : "  + params +"\n insertResult "+insertResult, "RebateManagementDaemon.java", "rebateManagementDaemon", null, Logger.INFO);
					
					}
					catch (Throwable t) 
					{
						Logger.log("Error in rebateDataSetup inner", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL);
					}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in rebateDataSetup outer", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			insUpdQry	   = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	}
	
	@SuppressWarnings("rawtypes")	
	public int processRebateData(String groupId) {
		int updateResult = -1;

		try {
			
			
			ArrayList txnDtlsList = new ArrayList();
			ArrayList singleTxnRbtList = new ArrayList();
			ArrayList insertTxnRebateDtlsLst = new ArrayList();
			
			try
			{
				txnDtlsList = getTxnDetailsLst(groupId);  //country
				
				if (txnDtlsList != null && txnDtlsList.size() > 0)
				{
					for(int x = 0; x < txnDtlsList.size(); x++)
					{
						String t_txnRefNo = "", t_rgtn = "", agnSettlementCurr = "";
						Double t_sendAmount = 0.0, Fx_Rate = 20.50, t_recvAmount = 0.0, USD_rate = 0.0, receiveAmountUSD = 0.0, doubleRebateAmount = 0.0, doubleSendShareValue = 0.0;
						String rebateType ="", rebateAmount = "", sendShareValue = "" , sendShareType  = "", sendShareCurrency = "", sendAgencyAccount = "", recvAgencyAccount = "", SendShareValueInSettCurr = "", usdRateInSettCurr = "";
						singleTxnRbtList = new ArrayList();
						int insResult	= -1;
						try 
						{	
							String [] temp	= (String [])txnDtlsList.get(x);
							
							t_txnRefNo 	= temp[0] == null ? "" : temp[0];
							t_rgtn 	 	= temp[1] == null ? "" : temp[1];
							agnSettlementCurr 	 	= temp[5] == null ? "" : temp[5];
							
							if(temp[2] != null)
							t_sendAmount = Double.parseDouble(temp[2]);
						
							if(temp[3] != null)
								t_recvAmount = Double.parseDouble(temp[3]);
							
							// if(temp[4] != null)
							// USD_rate = Double.parseDouble(temp[4]);
							if(temp[6] != null)
							USD_rate = Double.parseDouble(temp[6]);	//trm.usd_recvcurr_transfer_rate
							
							if(t_recvAmount != null)
							{
								receiveAmountUSD = 	(t_recvAmount * USD_rate);								
							}
							
							if (t_recvAmount != null)
							{
								singleTxnRbtList = getSingleTxnRebateDetailsLst(groupId,t_rgtn,receiveAmountUSD);  //
							}
							
							Logger.log("\n\n 368 size- "+singleTxnRbtList.size() , "RebateManagementDaemon.java", "rebateManagementDaemon", null, Logger.INFO);
								
							if (singleTxnRbtList != null && singleTxnRbtList.size() > 0)
							{
									for(int y = 0; y < singleTxnRbtList.size(); y++)
									{
										try 
										{
											rebateType = "" ; rebateAmount = ""; sendShareValue = "" ; sendShareType = ""; sendShareCurrency = "" ; sendAgencyAccount = ""; recvAgencyAccount = "" ; usdRateInSettCurr = "";
											
											String [] Ytemp		= (String [])singleTxnRbtList.get(y);
											rebateType 			= Ytemp[0] == null ? "" : Ytemp[0];
											rebateAmount 		= Ytemp[1] == null ? "" : Ytemp[1];
											sendShareValue 		= Ytemp[2] == null ? "" : Ytemp[2];						
											sendShareType		= Ytemp[3] == null ? "" : Ytemp[3];						
											sendShareCurrency 	= Ytemp[4] == null ? "" : Ytemp[4];					
											sendAgencyAccount 	= Ytemp[5] == null ? "" : Ytemp[5];						
											recvAgencyAccount 	= Ytemp[6] == null ? "" : Ytemp[6];
											usdRateInSettCurr  	= Ytemp[7] == null ? "" : Ytemp[7];
										}
										catch (Throwable t) 
										{
											Logger.log("\n\n 317 Error in singleTxnRbtList inner", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL);
										}							
									}
			
									double calculatedRebateAmnt = 0.0, calculatedSendShareValue = 0.0, calSendShareValueInSettCurr = 0.0, calculatedGroupShareValue = 0.0, tempDouble = 0.0, doubleUsdRateInSettCurr = 0.0;
									try 
									{
										if(!"".equals(rebateAmount))
										{
											doubleRebateAmount = Double.parseDouble(rebateAmount);
										}
										
										if(!"".equals(sendShareValue))
										{
											doubleSendShareValue = Double.parseDouble(sendShareValue);
										}
								
										if(!"".equals(usdRateInSettCurr))
										{
											doubleUsdRateInSettCurr = Double.parseDouble(usdRateInSettCurr);
										}
										
											// calculatedRebateAmnt = ((usdRateInSettCurr * doubleRebateAmount)/100);
										if(rebateType.equals("P"))
											calculatedRebateAmnt = ((receiveAmountUSD * doubleRebateAmount)/100);
										else if(rebateType.equals("F"))
											calculatedRebateAmnt = doubleRebateAmount;
										else
											calculatedRebateAmnt = 0;
											
										// if(calculatedRebateAmnt > 0)
										{
											if(sendShareType.equals("P"))
												calculatedSendShareValue = ((calculatedRebateAmnt * doubleSendShareValue)/100);
											else if(sendShareType.equals("F"))
												calculatedSendShareValue = doubleSendShareValue;
											else
												calculatedSendShareValue = 0;
						
											calculatedGroupShareValue = (calculatedRebateAmnt - calculatedSendShareValue);
										}
										
										if(doubleUsdRateInSettCurr > 0)
										{
											calSendShareValueInSettCurr = (calculatedSendShareValue / doubleUsdRateInSettCurr);
										}else{
											calSendShareValueInSettCurr = 0.0;
										}
									}
									catch (Throwable t) 
									{
										Logger.log("\n\n 350 Error in singleTxnRbt cal inner", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL);
									}
								
									Double D_calculatedRebateAmnt = new Double(calculatedRebateAmnt);
									Double D_calculatedGroupShareValue = new Double(calculatedGroupShareValue);
				
									if(D_calculatedRebateAmnt.isInfinite() == false && D_calculatedRebateAmnt.isNaN() == false){
										if(D_calculatedGroupShareValue.isInfinite() == false && D_calculatedGroupShareValue.isNaN() == false){
										// if(calculatedRebateAmnt > 0)
										// {
											insertTxnRebateDtlsLst = new ArrayList();
											insertTxnRebateDtlsLst.add("SYSTEM");  					//0 SYSTEM         				
											insertTxnRebateDtlsLst.add(groupId);					//1 strGroupId       
											insertTxnRebateDtlsLst.add(t_rgtn);						//2 RGTN       
											insertTxnRebateDtlsLst.add(sendAgencyAccount);			//3 sendAgencyAccount       
											insertTxnRebateDtlsLst.add(recvAgencyAccount);			//4 recvAgencyAccount       
											insertTxnRebateDtlsLst.add(rebateType);					//5 rebateType       
											insertTxnRebateDtlsLst.add(doubleRebateAmount);			//6 rebateAmount       
											insertTxnRebateDtlsLst.add(sendShareCurrency);			//7 sendShareCurrency garc      
											insertTxnRebateDtlsLst.add(doubleSendShareValue);		//8 sendShareValue garc      
											insertTxnRebateDtlsLst.add(sendShareType);				//9 sendShareType   garc 
											insertTxnRebateDtlsLst.add(calculatedRebateAmnt);		//10 calculatedRebateAmnt       
											insertTxnRebateDtlsLst.add(calculatedSendShareValue);	//11 calculatedSendShareValue       
											insertTxnRebateDtlsLst.add(agnSettlementCurr);			//12 settlementCurrency      - sendShareCurrency  
											insertTxnRebateDtlsLst.add(calSendShareValueInSettCurr);//13 calSendShareValueInSettCurr 
											insertTxnRebateDtlsLst.add(calculatedGroupShareValue);	//14 calculatedGroupShareValue       
											insertTxnRebateDtlsLst.add("USD");	   					//15 groupShareCurrency        
									
											insResult = insertGroupTxnRebateDtls(insertTxnRebateDtlsLst, groupId); 
									
										// }
										}
									}
							
							}
						}
						catch (Throwable t) 
						{
							Logger.log("\n\n 376 Error in iteration.", "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL);
						}
									
					}

				}
			}
			catch(Throwable t)
			{
				Logger.log("getAgentDetails "+ t, "RebateManagementDaemon.java", "rebateManagementDaemon", null, Logger.WARNING);
			}
				
		}
		catch(Throwable t)
		{
			Logger.log(" In execution : " , "RebateManagementDaemon.java", "rebateManagementDaemon", t, Logger.CRITICAL);	
		}

		return updateResult;
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName) {
		ArrayList daemonResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");

		if (!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");

		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try {
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in checkDaemonStatus", "RebateManagementDaemon.java", "RebateManagementDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}
	
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		RebateManagementDaemon daemon = new RebateManagementDaemon();
		daemon.processDaemon();

	}
	
	public void processDaemon() {
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);

		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");

		try {
			if (!activeGroupIds.equals("")) {
				String[] grpArr = activeGroupIds.split(",");
				for (int i = 1; i < grpArr.length; i++) {
					if ("ALN".equals((String) grpArr[i])) {
						Logger.log("Daemon started at : " + datetime + " for groupId : " + ((String) grpArr[i]), "RebateManagementDaemon.java", "RebateManagementDaemon", null, Logger.INFO, ((String) grpArr[i]));
						
						RebateManagementDaemon callRebateDaemon = new RebateManagementDaemon();
						callRebateDaemon.callRebateMgmtDaemon((String) grpArr[i]);
						
					}
				}
			}
			
		} catch (Throwable t) {
			Logger.log("Error in calling for loop Rebate Daemon at Daemon : " + daemon, "RebateManagementDaemon.java", "RebateManagementDaemon", t, Logger.CRITICAL);
		}
	}

}
