/*
 * @(#)TransactionReconciliation.java	12-June-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.DisbUtil2;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Integrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MCBIntegrations;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.RiskProcessing;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;

/**
*  Class Name:			TransactionReconciliation

*  Class Description:	This class use to manage TransactionReconciliation details.

*  Methods List:   
  
    public int updateTxnReconChecker(ArrayList txnData);
	
	public int getTxnFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getTxnReconCheckerRecords(ArrayList txnInfo);
	
	public int updateTxnReconMaker(ArrayList txnData);
	
	private String [] calculateReceivingAmount(String loginId, String groupId, String rgtn, String statusCode, String amount, Map promoBenefitsMap);
	
	public ArrayList getTransactionDetails(String groupId, String rgtn);
	
	private String [] getConversionRateDetails(String groupId, String rgtn, String amount, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String sendRoleId);
	
	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode);
	
	private String [] getGroupServiceTaxBreakUp(String amtCalculated);
	
	public ArrayList getTxnReconMakerRecords(ArrayList txnInfo);
	
	public ArrayList getTransactionDetailsList(String groupId, String rgtn);

	public ArrayList getTxnReconMakerRecordsExcel(ArrayList txnInfo);

	public int updateRiskDecisionRecords(ArrayList txnData)

	public int updateTxnCloseMaker(ArrayList  txnData)

	public ArrayList getTransactionStatus(String rgtn, String groupId);
	
  						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/.jsp

*  Version:				1.00, 12-June-2012

*  Author:				Shankar
*/


public class TransactionReconciliation implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public TransactionReconciliation(){

		repository = new SQLRepository();
	}
	
	static String ACTIVE_VIAMERICAS = EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS");
	
	private boolean errFlagG = false;
	com.api.remitGuru.web.controller.TransactionQueriesController txnQuriesCntrl = new com.api.remitGuru.web.controller.TransactionQueriesController();
	
	public int updateTxnReconChecker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		PromoCode promoCodeObj 						= new PromoCode();
		String limitApplicableFlag 					= "P";
		
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry		        = new StringBuffer();
		StringBuffer delQry		        = new StringBuffer();
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer rgtnList	       	= new StringBuffer();
		int insertResult		        = -1;		
		int dataArrayStart				= 8;
		int srNo						= -1;
		String status					= "";
		Map promoBenefitsMap 			= new HashMap();
		
		errFlagG = false;
		
		GroupRiskLimit grl = new GroupRiskLimit();
		
		TransactionQueries txnQrl = new TransactionQueries();
		limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(1));
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			/* PROMO CODE GET DATA*/
			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+10)
				{
					rgtnList.append((String)txnData.get(x) + ",");
				}

				promoBenefitsMap = promoCodeObj.getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1), (String)txnData.get(1));
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling getPromoBenefitsData.", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));	
			}
			/* PROMO CODE GET DATA END*/


			for(int x=dataArrayStart; x < txnData.size(); x = x+10)
			{
				status		= (String)txnData.get(x+2);
				
				if(((String)txnData.get(x+9)).equals("N"))
				{
					delQry		= new StringBuffer();
					
					delQry.append(" DELETE FROM  TransactionStatusDetails ");
					delQry.append("	WHERE 								");
					delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'A' )		");
					delQry.append("	AND	recordStatus		= 'U'		");
	
					quries.add(delQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else
				{	
					delQry		= new StringBuffer();
	
					delQry.append(" DELETE FROM  TransactionStatusDetails ");
					delQry.append("	WHERE 								");
					delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn = ? AND recordStatus = 'U') 			");
					delQry.append("	AND	recordStatus		= 'A'		");
	
					quries.add(delQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
	
					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
	
					updQry		= new StringBuffer();
	
					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		recordStatus		= 'A',		");
					//updQry.append("		updatedBy			= ? ,		");
					//updQry.append("		updatedDate			= " + currentdatetime + ",");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= " + currentdatetime + "	");
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");
	
					quries.add(updQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					//params.add((String)txnData.get(0));
					//paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
	
					Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
					
					Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));	
					
					if(((String)txnData.get(x+2)).equals("122")) //Transaction File Generated
					{
						Logger.log("inside Status Code 122 for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));				
	
						if(x == dataArrayStart)
						{	
							Logger.log("Creating file number", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
							
							ArrayList dataAL = new ArrayList();
							dataAL.add((String)txnData.get(0));
							dataAL.add((String)txnData.get(1));
							dataAL.add((String)txnData.get(2));
							dataAL.add((String)txnData.get(3));
						
							srNo = getTxnFileGenerationQuery(dataAL);
							dataAL = null;
	
							Logger.log("File number Generated srNo : " + srNo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
						}
						
						ArrayList txnFileGenerationDtlQuery = new ArrayList();
	
						txnFileGenerationDtlQuery = getTxnFileGenerationDetailQuery(srNo, (String)txnData.get(x), (String)txnData.get(x+3), (String)txnData.get(1));
	
						if(txnFileGenerationDtlQuery != null)
						{
							Logger.log("Transaction File Generated insert Query : "+ (String)txnFileGenerationDtlQuery.get(0) +  "  \n  params : "  + (ArrayList)txnFileGenerationDtlQuery.get(1) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
							quries.add((String)txnFileGenerationDtlQuery.get(0));
							paramsList.add((ArrayList)txnFileGenerationDtlQuery.get(1));
							paramTypesList.add((ArrayList)txnFileGenerationDtlQuery.get(2));
						}
						
						txnFileGenerationDtlQuery = null;
					}
					else if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						updQry		= new StringBuffer();
	
						updQry.append(" UPDATE SenderTransactionDetails SET		");
						
						if(limitApplicableFlag.equals("P"))
						{
							updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,								");
							updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,								");
							updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,								");
							updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,								");
							updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,								");
							updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1,								");
						}
						
						updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
						updQry.append(" WHERE							");
						updQry.append("		groupId				= ?		"); 
						updQry.append(" AND	userId				= ?		"); 
						//updQry.append(" AND	loginId				= ?		"); 
						updQry.append(" AND	roleId				= ?		");
						updQry.append(" AND	sendCountryCode		= ?		");
						updQry.append(" AND	sendCurrencyCode	= ?		");
						updQry.append(" AND	recvCountryCode		= ?		");
						updQry.append(" AND	recvCurrencyCode	= ?		");
						updQry.append(" AND	sendModeCode		= ?		");
						updQry.append(" AND	programCode			= ?		");
						updQry.append(" AND	pendingTxns > 0				");
						
						quries.add(updQry.toString());
	
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(1)); //Group Id
						paramTypes.add(0);
						params.add((String)txnData.get(x+4));  //sendUserId
						paramTypes.add(0);
						//params.add((String)txnData.get(x+5));  //sendLoginId
						//paramTypes.add(0);
						params.add((String)txnData.get(x+6));  //sendRoleId
						paramTypes.add(0);
						params.add((String)txnData.get(2)); //sendCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(3));
						paramTypes.add(0);
						params.add((String)txnData.get(5)); //recvCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(6));
						paramTypes.add(0);
						params.add((String)txnData.get(x+7));  //sendModeCode
						paramTypes.add(0);
						params.add((String)txnData.get(x+8));  //programCode
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);
	
						/* Refer a Friend Check
						Step 1: check if txn of the logged in user is the first txn
						Step 2: if yes check if he is a referral
						Step 3: if yes then insert record in statement table
						*/			
						
						RGUtil rgutil = new RGUtil();
						String txnSrNo = rgutil.getSrNoFromRGTN((String)txnData.get(x),(String)txnData.get(2));
	
						int txnCount = 0;
						ArrayList txnStatusData = new ArrayList();
						
						txnStatusData.add((String)txnData.get(1));
						txnStatusData.add((String)txnData.get(x+4));// For Transaction
						txnStatusData.add((String)txnData.get(2));
						txnStatusData.add((String)txnData.get(3));
						txnStatusData.add((String)txnData.get(5));
						txnStatusData.add((String)txnData.get(6));
						
						try
						{
							txnCount  = txnQrl.getDeliveredTxnStatusCount(txnStatusData);		
						}
						catch(Throwable t)
						{
							Logger.log("Error in getDeliveredTxnStatusCount", "TransactionReconciliation.java", "TransactionReconciliation.java", t, Logger.CRITICAL, (String)txnData.get(1));
						}
						
						Logger.log("RGTN : " + ((String)txnData.get(x))+ " txnCount success : "+txnCount, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
						
						//if(txnSrNo.equals("0001"))
						if(txnCount == 0)
						{
							Logger.log("inside refer friend for RGTN : " + ((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
							insQry = new StringBuffer();
							String amount = "0.00";
							String redeemFlag = "N";
							boolean ispromoActive = false;
							Referral refer = new Referral();
	
							//Step 1  : Get if promo is defined or active for following form RAF~GB~GBP~IN~INR
							ArrayList promoDtls = promoCodeObj.getPromoMasterDetails("RAF~" + (String)txnData.get(2) + "~" +(String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" +(String)txnData.get(6) ,(String)txnData.get(1));
							
							//Step 2 : If promo is defined then check if entry is made in PromoBenefits table, else make redeemable flag as Y and amount as defined.
							if(promoDtls != null && promoDtls.size() > 0)
							{
								Logger.log("inside 1 : " +((String[])promoDtls.get(0))[0]+ "\t"+((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
								
								ArrayList value = (ArrayList) promoBenefitsMap.get((String)txnData.get(x));
								if(value != null && value.size() > 0)
								{
									for(int j=0;j<value.size();j++)
									{
										String [] temp = (String [])value.get(j);
										Logger.log("in map:"+(String)txnData.get(x) + " = " + temp[1] + "\t" + ((String[])promoDtls.get(0))[0], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
										if(temp[1].equals(((String[])promoDtls.get(0))[0]))
										{
											ispromoActive = true;
											break;
										}
									}
								}						  
								
								//Step 3 : If entry made in PromoBenefits table then make redeemable flag as Y and amount as defined, else set amount to  0 and redeemable flag as N
								if(ispromoActive)
								{
									Logger.log("inside 2 "  , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
									ArrayList referralData = new ArrayList();
									ArrayList referPointsDtls = new ArrayList();
									
									referralData.add((String)txnData.get(1));
									referralData.add("T");// For Transaction
									referralData.add((String)txnData.get(2));
									referralData.add((String)txnData.get(3));
									referralData.add((String)txnData.get(5));
									referralData.add((String)txnData.get(6));
									
									try{
										referPointsDtls  = refer.getCreditPoints(referralData);		
									}
									catch(Throwable t)
									{
										Logger.log("Error in getCreditPoints", "TransactionReconciliation.java", "TransactionReconciliation.java", t, Logger.CRITICAL, (String)txnData.get(1));
									}
									
									if(referPointsDtls != null && referPointsDtls.size() > 0)
									{
										Logger.log("inside 3 : " + ((String[])referPointsDtls.get(0))[1], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
										amount = ((String[])referPointsDtls.get(0))[1];
										redeemFlag = "Y";
									}
								}
								else
								{
									amount = "0.00";
									redeemFlag = "N";
								}
							}
							else
							{
								ArrayList referralData = new ArrayList();
								ArrayList referPointsDtls = new ArrayList();
								
								referralData.add((String)txnData.get(1));
								referralData.add("T");// For Transaction
								referralData.add((String)txnData.get(2));
								referralData.add((String)txnData.get(3));
								referralData.add((String)txnData.get(5));
								referralData.add((String)txnData.get(6));
								
								try{
									referPointsDtls  = refer.getCreditPoints(referralData);		
								}
								catch(Throwable t)
								{
									Logger.log("Error in getCreditPoints", "TransactionReconciliation.java", "TransactionReconciliation.java", t, Logger.CRITICAL, (String)txnData.get(1));
								}
								
								if(referPointsDtls != null && referPointsDtls.size() > 0)
								{
									amount = ((String[])referPointsDtls.get(0))[1];
									redeemFlag = "Y";
								}
							}
	
							insQry.append(" INSERT INTO referrerstatement (					");
							insQry.append("		groupId,									");   
							insQry.append("		userId,										");   
							insQry.append("		loginId,									");  
							insQry.append("		referralId,									");   
							insQry.append("		eventDate,									"); 
							insQry.append("		eventType,									");  
							insQry.append("		eventNo,									");				         
							insQry.append("		particulars,								");  
							insQry.append("		claimType,									");
							insQry.append("		currencycode,								");				
							insQry.append("		amount,										");
							insQry.append("		canRedeem,									");
							insQry.append("     createdBy,									");                
							insQry.append("     createdDate,								");   
							insQry.append("     updatedBy,									");    
							insQry.append("     updatedDate)			                    "); 
							insQry.append("     SELECT 										");
							insQry.append("     	referrerGroupId, 						");
							insQry.append("     	referrerUserId, 						");
							insQry.append("     	referrerLoginId, 						");
							insQry.append("     	referralId, 							");
							insQry.append("     	" + currentdatetime + ", 								");
							insQry.append("     	'T', 									");
							insQry.append("     	?, 										");
							insQry.append("     	'', 									");
							insQry.append("     	'C',									");
							insQry.append("     	?,	 									");
							insQry.append("      	?,										");
							insQry.append("     	?,										");
							insQry.append("     	?,										");
							insQry.append("     	" + currentdatetime + ",								");
							insQry.append("     	?,										");
							insQry.append("     	" + currentdatetime + "  								");
							insQry.append("     FROM 										");
							insQry.append("     	ReferralDetails 						");
							insQry.append("     WHERE 										");
							insQry.append("     	referrerGroupid			= ? 			");
							insQry.append("     AND UPPER(referralEmailId)	= ? 			");
							insQry.append("     AND status					= 'R'			"); 	
							
							quries.add(insQry.toString());
							
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
	
							params.add(((String)txnData.get(x))); //rgtn
							paramTypes.add(0);				
							params.add((String)txnData.get(6));//recv currency code
							paramTypes.add(0);
							
							params.add(amount);//amount
							paramTypes.add(0);
							params.add(redeemFlag);//redeemFlag
							paramTypes.add(0);
							
							params.add((String)txnData.get(x+5));// created by
							paramTypes.add(0);
							params.add((String)txnData.get(x+5));// updatedBy
							paramTypes.add(0);
							params.add((String)txnData.get(1));
							paramTypes.add(0);
							params.add(((String)txnData.get(x+5)).toUpperCase());// login id
							paramTypes.add(0);
							
							Logger.log("generateTransactionQueries Refer a Friend : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
							paramsList.add(params);
							paramTypesList.add(paramTypes);
	
							//Update status as transacted in referralDetails table
							updQry		= new StringBuffer();
	
							updQry.append(" UPDATE ReferralDetails SET					");
							updQry.append("		status			= 'T', 					");
							updQry.append("		updatedDate		= " + currentdatetime + "				");
							updQry.append("	WHERE 										");
							updQry.append("		referralId			IN					");
							updQry.append("		(SELECT referralId FROM ReferrerStatement");
							updQry.append("		WHERE									");
							updQry.append("			eventNo			= 	? )				");
	
							quries.add(updQry.toString());
	
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
	
							params.add(((String)txnData.get(x))); //rgtn
							paramTypes.add(0);	
	
							paramsList.add(params);
							paramTypesList.add(paramTypes);
	
							//Update redeem flag for registration also
							updQry		= new StringBuffer();
	
							updQry.append(" UPDATE referrerstatement SET					");
							updQry.append("		canRedeem			= ?,					");
							updQry.append("		updatedDate		= " + currentdatetime + "					");
							updQry.append("	WHERE 											");
							updQry.append("		referralId			IN						");
							updQry.append("		(SELECT referralId FROM ReferrerStatement	");
							updQry.append("		WHERE										");
							updQry.append("			eventNo			= 	? )					");
	
							quries.add(updQry.toString());
	
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
	
							params.add(redeemFlag);//redeemFlag
							paramTypes.add(0);
							params.add(((String)txnData.get(x))); //rgtn
							paramTypes.add(0);	
	
							paramsList.add(params);
							paramTypesList.add(paramTypes);
						}
						
						//Code to redeem the refer friend points
						
						ArrayList promoBenefitsAL = new ArrayList();
						
						try
						{
							promoBenefitsAL = (ArrayList)promoBenefitsMap.get(((String)txnData.get(x)));
							Logger.log(" promoBenefitsAL : " + promoBenefitsAL.size() + "  ---  rgtn : " + ((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
						}
						catch(Throwable t)
						{
							Logger.log("Error in promoBenefitsMap", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
						}
						
						if(promoBenefitsAL != null && promoBenefitsAL.size() > 0)
						{
							for(int i=0; i < promoBenefitsAL.size(); i++)
							{	
								String [] temp	= (String [])promoBenefitsAL.get(i);
								String lpPromoName = "LP~" + (String)txnData.get(2) + "~" + (String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" + (String)txnData.get(6) ;
	
								if(temp[7].contains("RAF-"))//promo code
								{
									Logger.log("in if>>>"+temp[7], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
									insQry = new StringBuffer();
									insQry.append(" INSERT INTO ReferrerStatement (					");
									insQry.append("		groupId,									");   
									insQry.append("		userId,										");   
									insQry.append("		loginId,									");  
									insQry.append("		referralId,									");   
									insQry.append("		eventDate,									"); 
									insQry.append("		eventType,									");  
									insQry.append("		eventNo,									");				    
									insQry.append("		particulars,								");  
									insQry.append("		claimType,									");
									insQry.append("		currencycode,								");				
									insQry.append("		amount,										");
									insQry.append("		canRedeem,									");
									insQry.append("     createdBy,									");                
									insQry.append("     createdDate,								");   
									insQry.append("     updatedBy,									");    
									insQry.append("     updatedDate)			                    "); 
									if ("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(1)))) 
									    insQry.append(" SELECT            ");
									 else 
									    insQry.append(" SELECT   TOP 1  ");
									
									insQry.append("     	referrerGroupId, 						");
									insQry.append("     	referrerUserId, 						");
									insQry.append("     	referrerLoginId, 						");
									insQry.append("     	referralId, 							");
									insQry.append("     	" + currentdatetime + ", 								");
									insQry.append("     	'T', 									");
									insQry.append("     	?, 										");
									insQry.append("     	'', 									");
									insQry.append("     	'D',									");
									insQry.append("     	?,	 									");
									insQry.append("     	?,										");
									insQry.append("     	'Y',									");
									insQry.append("     	?,										");
									insQry.append("     	" + currentdatetime + ",								");
									insQry.append("     	?,										");
									insQry.append("     	" + currentdatetime + "  								");
									insQry.append("     FROM 										");
									insQry.append("     	ReferralDetails 						");
									insQry.append("     WHERE 										");
									insQry.append("     	referrerGroupid			= ? 			");
									insQry.append("     AND UPPER(referrerLoginId)	= ? 			");
									insQry.append("     AND status					= 'T'			"); 
									
									if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
										insQry.append(" FETCH First 1 rows only ");
									else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
										insQry.append(" LIMIT 1 ");
									
									quries.add(insQry.toString());
									
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();
	
									params.add(((String)txnData.get(x))); //rgtn
									paramTypes.add(0);				
									params.add((String)txnData.get(6));//recv currency code
									paramTypes.add(0);	
									params.add(temp[4]);//amount
									paramTypes.add(0);
	
									params.add((String)txnData.get(x+5));// created by
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));// updatedBy
									paramTypes.add(0);
									
									params.add((String)txnData.get(1));//referrerGroupid
									paramTypes.add(0);
									params.add(((String)txnData.get(x+5)).toUpperCase());// login id
									paramTypes.add(0);
									
									Logger.log("generateTransactionQueries Refer a Friend Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
									paramsList.add(params);
									paramTypesList.add(paramTypes);	
								}
								else if(temp[7].contains("LP-"))
								{				
									int lpFactor = 1;
									double lpPoints = 0;// Take from property file
									if(Double.parseDouble(temp[4])== 2500)
											lpFactor = 1;
									else if(Double.parseDouble(temp[4])== 6000)
											lpFactor = 2;
									else if(Double.parseDouble(temp[4])== 10000)
										lpFactor = 3;								
										
									lpPoints = 2500 * lpFactor;
	
									insQry = new StringBuffer();
	
									insQry.append(" INSERT INTO LoyaltyPointStatement (				");
									insQry.append("		groupId,									");//0   
									insQry.append("		userId,										");//1
									insQry.append("		loginId,									");//2
									insQry.append("		eventDate,									");//3
									insQry.append("		eventType,									");//4
									insQry.append("		eventNo,									");//5
									insQry.append("		particulars,								");//6
									insQry.append("		claimType,									");//7
									insQry.append("		currencycode,								");//8
									insQry.append("		points,										");//9
									insQry.append("		amount,										");//10
									insQry.append("		canRedeem,									");//11
									insQry.append("     createdBy,									");//12
									insQry.append("     createdDate,								");//13
									insQry.append("     updatedBy,									");//14
									insQry.append("     updatedDate) VALUES (	                    ");//15
									insQry.append("     ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?," + currentdatetime + ",?," + currentdatetime + ")  "); 	
									
									quries.add(insQry.toString());
									
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();
	
									params.add((String)txnData.get(1)); //Group Id
									paramTypes.add(0);
									params.add((String)txnData.get(x+4));  //sendUserId
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));  //sendLoginId
									paramTypes.add(0);
									params.add("T");  //eventType
									paramTypes.add(0);
									params.add(((String)txnData.get(x))); //eventNo - rgtn
									paramTypes.add(0);	
									params.add(""); //particulars
									paramTypes.add(0);	
									params.add("D");  //claimType
									paramTypes.add(0);
									params.add((String)txnData.get(6));//currency code
									paramTypes.add(0);
									params.add(lpPoints);  //points
									paramTypes.add(4);
									params.add(temp[4]);//amount
									paramTypes.add(0);
									params.add("Y");  //canRedeem
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));// created by
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));// updatedBy
									paramTypes.add(0);
									
									Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
									paramsList.add(params);
									paramTypesList.add(paramTypes);
								}
								else if(temp[7].equalsIgnoreCase("LPREEDEM") && ((String)txnData.get(1)).equals("RXM"))
								{
	
									// reedem points update
									insQry = new StringBuffer();
	
									insQry.append(" update TxnLoyaltyDtls 		");			
									insQry.append(" SET canReedem = 'Y',        ");
									insQry.append("  updatedDate = " + currentdatetime + "    ");
									insQry.append(" Where                       ");
									insQry.append(" rgtn = ?                    ");
									insQry.append(" AND sendGroupId = ?         ");
									insQry.append(" AND sendUserId = ?          ");
									//insQry.append(" AND sendLoginId = ?         ");
									insQry.append(" AND claimType = 'D'         ");
									insQry.append(" AND canReedem = 'N'         ");
									insQry.append(" AND loyaltyType = 'RED'     ");
									insQry.append(" AND isActive = 'Y'   		");
									
									quries.add(insQry.toString());
									
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();
	
									params.add(((String)txnData.get(x))); //eventNo - rgtn
									paramTypes.add(0);	
									params.add((String)txnData.get(1)); //Group Id
									paramTypes.add(0);
									params.add((String)txnData.get(x+4));  //sendUserId
									paramTypes.add(0);
									//params.add((String)txnData.get(x+5));  //sendLoginId
									//paramTypes.add(0);
									
									Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
									paramsList.add(params);
									paramTypesList.add(paramTypes);
								}
								
								if(temp[8].equalsIgnoreCase(lpPromoName) && temp[3].equalsIgnoreCase("LP"))
								{
									insQry = new StringBuffer();
	
									insQry.append(" INSERT INTO LoyaltyPointStatement (				");
									insQry.append("		groupId,									");//0   
									insQry.append("		userId,										");//1
									insQry.append("		loginId,									");//2
									insQry.append("		eventDate,									");//3
									insQry.append("		eventType,									");//4
									insQry.append("		eventNo,									");//5
									insQry.append("		particulars,								");//6
									insQry.append("		claimType,									");//7
									insQry.append("		currencycode,								");//8
									insQry.append("		points,										");//9
									insQry.append("		amount,										");//10
									insQry.append("		canRedeem,									");//11
									insQry.append("     createdBy,									");//12
									insQry.append("     createdDate,								");//13
									insQry.append("     updatedBy,									");//14
									insQry.append("     updatedDate) VALUES (	                    ");//15
									insQry.append("     ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?," + currentdatetime + ",?," + currentdatetime + ")  "); 	
									
									quries.add(insQry.toString());
									
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();
	
									params.add((String)txnData.get(1)); //Group Id
									paramTypes.add(0);
									params.add((String)txnData.get(x+4));  //sendUserId
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));  //sendLoginId
									paramTypes.add(0);
									params.add("T");  //eventType
									paramTypes.add(0);
									params.add(((String)txnData.get(x))); //eventNo - rgtn
									paramTypes.add(0);	
									params.add(""); //particulars
									paramTypes.add(0);	
									params.add("C");  //claimType
									paramTypes.add(0);
									params.add((String)txnData.get(6));//currency code
									paramTypes.add(0);
									params.add(temp[4]);  //points
									paramTypes.add(0);
									params.add((String)txnData.get(x+3));//txn amount
									paramTypes.add(0);
									params.add("Y");  //canRedeem
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));// created by
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));// updatedBy
									paramTypes.add(0);
									
									Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
									paramsList.add(params);
									paramTypesList.add(paramTypes);
								}
								
								
								if(temp[8].equalsIgnoreCase("RXM_LP_All_Loyalty_Points") && temp[3].equalsIgnoreCase("LP") && ((String)txnData.get(1)).equals("RXM"))
								{
									// earn points update
									insQry = new StringBuffer();
	
									insQry.append(" UPDATE TxnLoyaltyDtls 		");			
									insQry.append(" SET canReedem = 'Y',        ");
									insQry.append("  updatedDate = " + currentdatetime + "    ");
									insQry.append(" Where                       ");
									insQry.append(" rgtn = ?                    ");
									insQry.append(" AND sendGroupId = ?         ");
									insQry.append(" AND sendUserId = ?          ");
									//insQry.append(" AND sendLoginId = ?         ");
									insQry.append(" AND claimType = 'C'         ");
									insQry.append(" AND canReedem = 'N'         ");
									insQry.append(" AND loyaltyType = 'ERN'     ");
									insQry.append(" AND isActive = 'Y'   		");
									
									quries.add(insQry.toString());
									
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();
	
									params.add(((String)txnData.get(x))); //eventNo - rgtn
									paramTypes.add(0);	
									params.add((String)txnData.get(1)); //Group Id
									paramTypes.add(0);
									params.add((String)txnData.get(x+4));  //sendUserId
									paramTypes.add(0);
									//params.add((String)txnData.get(x+5));  //sendLoginId
									//paramTypes.add(0);
									
									Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
									paramsList.add(params);
									paramTypesList.add(paramTypes);
								}
								
								Logger.log("outside refered txn temp[7]: " + temp[7] + "  temp[3] : " + temp[3], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
								if(temp[8].equalsIgnoreCase("RXM_Reward_On_Referral") && temp[3].equalsIgnoreCase("LP") && ((String)txnData.get(1)).equals("RXM"))
								{
									// Referral earn points update
									insQry = new StringBuffer();
	
									insQry.append(" update TxnLoyaltyDtls 		");			
									insQry.append(" set canReedem = 'Y',        ");
									insQry.append("  updatedDate = " + currentdatetime + "    ");
									insQry.append(" Where                       ");
									insQry.append(" rgtn = ?                    ");
									insQry.append(" AND sendGroupId = ?         ");
									insQry.append(" AND claimType = 'C'         ");
									insQry.append(" AND canReedem = 'N'         ");
									insQry.append(" AND loyaltyType = 'REF'     ");
									insQry.append(" AND isActive = 'Y'   		");
									
									quries.add(insQry.toString());
									
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();
	
									params.add(((String)txnData.get(x))); //eventNo - rgtn
									paramTypes.add(0);	
									params.add((String)txnData.get(1)); //Group Id
									paramTypes.add(0);
									
									Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
	
									paramsList.add(params);
									paramTypesList.add(paramTypes);
								}
							}
						}
	
						//Update status to Processed in TxnAmtCollectionStatusDetails table
						updQry		= new StringBuffer();
	
						updQry.append(" UPDATE TxnAmtCollectionStatusDetails SET	");
						updQry.append("		status			= 'P',					");
						updQry.append("		processBy		= ?,					");
						updQry.append("		processDate		= " + currentdatetime + "				");
						updQry.append("	WHERE 										");
						updQry.append("		rgtn			= ?						");
						updQry.append("	AND	status			= 'A'					");
	
						quries.add(updQry.toString());
	
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
	
						params.add((String)txnData.get(0)); //process By
						paramTypes.add(0);
						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	
	
						paramsList.add(params);
						paramTypesList.add(paramTypes);
	
						/* referenceNoQuery =	" UPDATE TxnAchDtls	 SET referenceNumber	= '"+refNo+"'  WHERE rgtn			= "+rgtn; */
	
						/* MAILER ON AMT ARRIVED*/
					}
					else if(((String)txnData.get(x+2)).equals("301")) //Transaction Closed
					{
						updQry		= new StringBuffer();
	
						updQry.append(" UPDATE SenderTransactionDetails SET		");
						
						if(limitApplicableFlag.equals("B"))
						{
							updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
							updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
							updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
							updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
							updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
							updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1,								");
						}
						
						updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
						updQry.append(" WHERE							");
						updQry.append("		groupId				= ?		"); 
						updQry.append(" AND	userId				= ?		"); 
						//updQry.append(" AND	loginId				= ?		"); 
						updQry.append(" AND	roleId				= ?		");
						updQry.append(" AND	sendCountryCode		= ?		");
						updQry.append(" AND	sendCurrencyCode	= ?		");
						updQry.append(" AND	recvCountryCode		= ?		");
						updQry.append(" AND	recvCurrencyCode	= ?		");
						updQry.append(" AND	sendModeCode		= ?		");
						updQry.append(" AND	programCode			= ?		");
						updQry.append(" AND	pendingTxns > 0				");
						
						quries.add(updQry.toString());
	
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(1)); //Group Id
						paramTypes.add(0);
						params.add((String)txnData.get(x+4));  //sendUserId
						paramTypes.add(0);
						//params.add((String)txnData.get(x+5));  //sendLoginId
						//paramTypes.add(0);
						params.add((String)txnData.get(x+6));  //sendRoleId
						paramTypes.add(0);
						params.add((String)txnData.get(2)); //sendCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(3));
						paramTypes.add(0);
						params.add((String)txnData.get(5)); //recvCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(6));
						paramTypes.add(0);
						params.add((String)txnData.get(x+7));  //sendModeCode
						paramTypes.add(0);
						params.add((String)txnData.get(x+8));  //programCode
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);
						
						//disable promo for transaction
						updQry		= new StringBuffer();
						
						updQry.append("	UPDATE PromoBenefits SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
						
						quries.add(updQry.toString());
			
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
			
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					else if(((String)txnData.get(x+2)).equals("302")) //Transaction Bounced
					{
						updQry		= new StringBuffer();
	
						String txnBouncedCharges = EnvProperties.getValue("ACH_BOUNCE_CHARGES", (String)txnData.get(1)) == null ? "0.00" : EnvProperties.getValue("ACH_BOUNCE_CHARGES", (String)txnData.get(1));
	
						updQry.append(" UPDATE Sender SET		");
						updQry.append(" 	txnBounced			= txnBounced + 1,	");
						updQry.append(" 	txnBouncedCharges	= txnBouncedCharges + ?	");
						updQry.append(" WHERE							");
						updQry.append("		groupId				= ?		"); 
						updQry.append(" AND	userId				= ?		"); 
						updQry.append(" AND	loginId				= ?		"); 
						
						quries.add(updQry.toString());
	
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add(txnBouncedCharges); //Txn Bounced Charges
						paramTypes.add(0);
						params.add((String)txnData.get(1)); //Group Id
						paramTypes.add(0);
						params.add((String)txnData.get(x+4));  //sendUserId
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));  //sendLoginId
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
				}
			}				

			try 
			{
				Logger.log("TransactionReconciliation Checker errFlag : + " + errFlagG + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!errFlagG)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
					
					if(status.equals("122")) //Transaction File Generated
					{
						insertResult = srNo; 
					}
				}
			}
			catch (Throwable t) 
			{
				errFlagG = true;
				Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}

			if(insertResult == -1)
			{
				int revertResult = -1;
				
				quries			= new ArrayList();
				paramsList      = new ArrayList<ArrayList<Object>>();
				paramTypesList	= new ArrayList<ArrayList<Integer>>();

				if(status.equals("122")) //Transaction File Generated
				{						
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM TransferFileGeneration							");
					delQry.append(" WHERE srno IN (												");
					delQry.append(" 		SELECT a.srno										");
					delQry.append("			FROM TransferFileGeneration a						");		
					delQry.append(" 		LEFT OUTER JOIN TransferFileGenerationDetails b		");
					delQry.append(" 		ON a.srno = b.srno									");	
					delQry.append(" 		WHERE b.srno  IS null)								");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);	
					
					//Logger.log("Status Code 122 Exception Query : "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

					try 
					{
						//Logger.log("TransactionReconciliation Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

						revertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
					}
					catch (Throwable t) 
					{
						errFlagG = true;
						Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
						revertResult = -1;
					}
				}			

			}	
			else
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+10)
				{
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					Logger.log("(String)txnData.get(1) : "+ (String)txnData.get(1)+" (String)txnData.get(x+5) "+(String)txnData.get(x+5) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
					

					eh.setEventName("MAIL_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();
					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						eh.setEventName("MAIL_TXN_STATUS_RECV_"+(String)txnData.get(x+2));
						eh.raiseEvent();

						eh.setEventName("SMS_TXN_STATUS_RECV_"+(String)txnData.get(x+2));
						eh.raiseEvent();
					}

				}
			}
		}
		catch(Throwable t)
		{
			errFlagG = true;
			Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry            = null;
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}

		return insertResult;
	}


	public int getTxnFileGenerationQuery(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	
		int fileNumber = 1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));

		query.append(" SELECT							");  
		query.append("		max(fileNumber)				"); 
		query.append(" FROM 							"); 
		query.append(" 		TransferFileGeneration		"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	countryCode			= ?		");
		query.append(" AND	currencyCode		= ?		");
		query.append(" AND	fileType			= 'T'	");
			
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);

		try
		{			
			Logger.log("getTxnFileGenerationQuery query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFileGenerationQuery ", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);

			if(temp[0] != null)
				fileNumber = Integer.parseInt("" + temp[0]) + 1;
			else
				fileNumber = 1;
		}

		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		query = new StringBuffer();
		int intResult = -1;	

		query.append(" INSERT INTO TransferFileGeneration	");  
		query.append("		(groupId,					"); 
		query.append("		countryCode,				"); 
		query.append("		currencyCode,				"); 
		query.append("		fileNumber,					"); 
		query.append("		fileType,					"); //T
		query.append("		createdBy,				");
		query.append("		createdUlId,			");
		query.append("		createdDate ) VALUES (	");
		query.append("		?, ?, ?, ?, 'T', ?, ?, " + currentdatetime + " )");

		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add(""+fileNumber);
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
		paramTypes.add(0);

		try
		{
			//Logger.log("getTxnFileGenerationQuery query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
				intResult = repository.retrieveIdentityOracle(query, params, paramTypes, (String)txnData.get(1), new String [] { "SRNO" });
			else
				intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFileGenerationQuery", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return intResult;
	}	


	public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId)
	{
		ArrayList queries 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		
		try
		{
			query.append(" INSERT INTO TransferFileGenerationDetails	");  
			query.append("		(srNo,		"); 
			query.append("		transferNo,	"); 
			query.append("		amount)		"); 
			query.append(" VALUES (			"); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		?)	 "); 

			queries.add(query.toString());

			params.add("" + srNo);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			params.add(amount);
			paramTypes.add(0);
			
			queries.add(params);
			queries.add(paramTypes);
			
			//Logger.log("getTxnFileGenerationDetailQuery query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFileGenerationDetailQuery", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return queries;
	}
	
	public ArrayList getTxnReconCheckerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");//6
		query.append("		d.lastName, 						");//7
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");//13
		query.append(" 		a.recvMiddleName,					");//14
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");	
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", ");
		query.append(" 		b.payAmount,						");
		
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");
		
		if(((String)txnInfo.get(3)).equals("IBTR"))
		{
			query.append("	f.bankName,		");
			query.append("	f.accountNo,		");
		}
		else if(((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	f.bankName,		");
			query.append("	f.accountNo,		");
		}
		else if(((String)txnInfo.get(3)).equals("WIRE"))
		{
			query.append("	f.bankName,		");
			query.append("	f.bankBranch,	");
		}	
		else
		{
			query.append("	'' bankName,	");
			query.append("	'' bankBranch,	");
		}
		
		query.append(" 		a.programCode,		 				");//39
		query.append(" 		g.subStatusCode, 					");
		query.append(" 		g.description,	 					");
		query.append(" 		a.txnRefNo,		 					");//42
		query.append(" 		b.payDate,		 					");//43
		query.append(" 		b.statusRemarks		 				");//44 //statusRemarks
		
		query.append(" FROM 									");		
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b LEFT JOIN SubStatus g ON b.subStatusCode = g.subStatusCode,		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		GroupServices gs  					");
		if(((String)txnInfo.get(3)).equals("IBTR"))
		{
			query.append("	,TxnCipDtls f	");			
		}
		else if(((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	,TxnCipDtls f	");			
		}
		else if(((String)txnInfo.get(3)).equals("WIRE"))
		{
			query.append("	,TxnCipDtls f	");
		}
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		if(((String)txnInfo.get(3)).equals("IBTR") || ((String)txnInfo.get(3)).equals("WIRE") || ((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	AND a.rgtn = f.rgtn					");			
		}
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.statusCode		= ? 			");
		query.append(" AND	b.recordStatus		= 'U'			");
		
		query.append(" AND	a.sendGroupId = gs.groupId 			");
		query.append(" AND (gs.sameMakerChecker = 'Y' OR (gs.sameMakerChecker = 'N' and b.updatedBy <> ?))");
		
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(7));
		paramTypes.add(0);
		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
			
			RGUtil.decryptRowData(result, 5 ,6, 7, 13, 14, 15);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}
	
	private ArrayList serviceTaxData = new ArrayList();

	public int updateTxnReconMaker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		StringBuffer rgtnList		                 = new StringBuffer();
		String [] calRecvAmtData					 = null;
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;
		Map promoBenefitsMap 						 = new HashMap();	
		PromoCode promoCodeObj 						 = new PromoCode();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		errFlagG = false;
		
		try
		{			
			/* PROMO CODE GET DATA*/
			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+7)
				{
					rgtnList.append((String)txnData.get(x) + ",");
				}
				
				promoBenefitsMap = promoCodeObj.getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1), (String)txnData.get(1));//promoCodeObj #2
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling getPromoBenefitsData.", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));	
			}
			/* PROMO CODE GET DATA END*/
			
			//Get the Service Tax Details
			try
			{
				serviceTaxData = getGroupServiceTaxBreakUpDetails((String)txnData.get(1), (String)txnData.get(2), (String)txnData.get(3), (String)txnData.get(5), (String)txnData.get(6)); //Group Id, Send Country Code, Send Currency Code, Recv Country Code, Recv Currency Code
			}
			catch (Throwable t) 
			{
				errFlagG = true;
				Logger.log("Error in serviceTaxData :: Service Tax Group Id : " + (String)txnData.get(1) + "   Send Country Code : " + (String)txnData.get(2) + "  Send Currency Code : " +  (String)txnData.get(3) + "  Recv Country Code : " +  (String)txnData.get(5) + " Recv Currency Code : " + (String)txnData.get(6), "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			}
			//End Get the Service Tax Details

			for(int x=dataArrayStart; x < txnData.size(); x = x+7)
			{
				//Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);	
				
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					//Logger.log("inside Status Code 201 for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);				

					try
					{
						calRecvAmtData = calculateReceivingAmount((String)txnData.get(0), (String)txnData.get(1), (String)txnData.get(x), (String)txnData.get(x+2), (String)txnData.get(x+3), promoBenefitsMap); //Admin Login Id, Group Id, rgtn, Status Code, Amount, promoBenefitsMap
					}
					catch (Throwable t) 
					{
						errFlagG = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
					}
				}

				if(((String)txnData.get(x+1)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  TransactionStatusDetails	");
					insQry.append("		(rgtn,							");
					insQry.append("		recordStatus,					");
					insQry.append("		statusCode,						");
					insQry.append("		subStatusCode,					");
					insQry.append("		amtArrived,						");
					insQry.append("		amtArrivedDate,					");
					insQry.append("		amtCalculated,					");
					insQry.append("		payAmount,						");
					insQry.append("		payDate,						");
					insQry.append("		conversionRate,					");
					insQry.append("		groupTxnSpread,					");
					insQry.append("		rgTxnSpread,					");
					insQry.append("		merchTxnSpread,					");
					insQry.append("		totalspread,					");
					insQry.append("		spreadFlatPercFlag,				");
					insQry.append("		conversionRateApplied,			");
					
					insQry.append("		txnSpread1,						");
					insQry.append("		txnSpread2,						");
					
					insQry.append("		serviceTaxAmt,					");
					insQry.append("		eduCessTaxAmt,					");
					insQry.append("		highEduCessTaxAmt,				");
					insQry.append("		statusRemarks,					");
					insQry.append("		mandatetype,					");
					insQry.append("		updatedBy,						");
					insQry.append("		updatedDate,					");
					insQry.append("		authorizedBy,					");
					insQry.append("		authorizedDate)					");
					insQry.append("		SELECT 							");
					insQry.append("			  rgtn, 					");
					insQry.append("		      'U',						");
					insQry.append("		      ? ,						"); //status
					insQry.append("		      subStatusCode,			");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						insQry.append("	?,  "); //	      amtArrived,				
						insQry.append("	" + currentdatetime + ",  "); //	      amtArrivedDate,			
						insQry.append("	?,  "); //	      amtCalculated,			
						insQry.append("	?,  "); //	      payAmount,				
						insQry.append("	" + currentdatetime + ",  "); //	      payDate,					
						insQry.append("	?,  "); //	      conversionRate,			
						insQry.append("	?,  "); //	      groupTxnSpread,			
						insQry.append("	?,  "); //	      rgTxnSpread,				
						insQry.append("	?,  "); //	      merchTxnSpread,				
						insQry.append("	?,  "); //	      totalspread,				
						insQry.append("	?,  "); //	      spreadFlatPercFlag,	
						insQry.append("	?,  "); //	      conversionRateApplied,
						
						insQry.append("	?,  "); //	      txnSpread1
						insQry.append("	?,  "); //	      txnSpread2
						
						insQry.append("	?,  "); //	      serviceTaxAmt,	
						insQry.append("	?,  "); //	      eduCessTaxAmt,	
						insQry.append("	?,  "); //	      highEduCessTaxAmt,	
					}
					else
					{
						insQry.append("		      amtArrived,				");
						insQry.append("		      amtArrivedDate,			");
						insQry.append("		      amtCalculated,			");
						insQry.append("		      payAmount,				");
						insQry.append("		      payDate,					");
						insQry.append("		      conversionRate,			");
						insQry.append("		      groupTxnSpread,			");
						insQry.append("		      rgTxnSpread,				");
						insQry.append("		      merchTxnSpread,			");
						insQry.append("		      totalspread,				");
						insQry.append("		      spreadflatPercFlag,		");
						insQry.append("		      conversionRateApplied,	");
						
						insQry.append("			  txnSpread1,				");
						insQry.append("			  txnSpread2,				");
						
						insQry.append("		      serviceTaxAmt,			");
						insQry.append("		      eduCessTaxAmt,			");
						insQry.append("		      highEduCessTaxAmt,		");
					}

					insQry.append("		      statusRemarks,			");
					insQry.append("		      mandatetype,				");
					insQry.append("		      ? ,						"); //updatedBy
					insQry.append("		      " + currentdatetime + ",				");	
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  TransactionStatusDetails	");
					insQry.append("		WHERE							");		
			        insQry.append("			  rgtn			= ?			");
			        insQry.append("		AND	  recordStatus	= 'A'		");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);

					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						params.add((String)txnData.get(x+3));
						paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);						
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);						
						
						params.add(calRecvAmtData[12]);
						paramTypes.add(0);
						params.add(calRecvAmtData[13]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateTxnReconMaker : "+ insQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,		");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						updQry.append("	amtArrived			= ? ,  ");			//	      amtArrived,				
						updQry.append("	amtArrivedDate		= " + currentdatetime + " ,  ");	//	      amtArrivedDate,			
						updQry.append("	amtCalculated		= ? ,  ");			//	      amtCalculated,			
						updQry.append("	payAmount			= ? ,  ");			//	      payAmount,				
						updQry.append("	payDate				= " + currentdatetime + " ,  ");	//	      payDate,					
						updQry.append("	conversionRate		= ? ,  ");			//	      conversionRate,			
						updQry.append("	groupTxnSpread		= ? ,  ");			//	      groupTxnSpread,			
						updQry.append("	rgTxnSpread			= ? ,  ");			//	      rgTxnSpread,				
						updQry.append("	merchTxnSpread		= ? ,  ");			//	      merchTxnSpread,				
						updQry.append("	totalspread			= ? ,  ");			//	      totalspread,				
						updQry.append("	spreadFlatPercFlag	= ? ,  ");			//	      spreadFlatPercFlag,	
						updQry.append("	conversionRateApplied= ? , ");			 //	      conversionRateApplied,	
						
						updQry.append("	txnSpread1			= ? ,  ");			//	      txnSpread1,
						updQry.append("	txnSpread2			= ? ,  ");			//	      txnSpread2,
						
						updQry.append("	serviceTaxAmt		= ? ,  ");			//	      serviceTaxAmt,	
						updQry.append("	eduCessTaxAmt		= ? ,  ");			//	      eduCessTaxAmt,	
						updQry.append("	highEduCessTaxAmt	= ? ,  ");			//	      highEduCessTaxAmt,	
					}

					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= " + currentdatetime + "	");	
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						params.add((String)txnData.get(x+3));
						paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[12]);
						paramTypes.add(0);
						params.add(calRecvAmtData[13]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateTxnReconMaker : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				}
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker updateTxnReconMaker errFlag : " + errFlagG + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!errFlagG)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlagG = true;
				Logger.log("Error in updateTxnReconMaker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			errFlagG = true;
			Logger.log("Error in updateTxnReconMaker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			calRecvAmtData = null;
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
			serviceTaxData = null;
		}

		return insertResult;
	}

	private String [] calculateReceivingAmount(String loginId, String groupId, String rgtn, String statusCode, String amount, Map promoBenefitsMap) throws Throwable
	{
		//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
		
		String [] calRecvAmtData 		= new String [14];
		ArrayList txnData 				= new ArrayList();
		String [] conversionRateInfo 	= null;

		double totalSpread			= 0.0d;
		double totalFee				= 0.0d;
		double totalServiceCharge 	= 0.0d;
		double conversionRate 		= 0.0d;
		float epPromo 				= 0.0f;
		float erPromo 				= 0.0f;
		float fcPromo 				= 0.0f;
		float faPromo				= 0.0f;
		float fdPromo				= 0.0f;

		try
		{
			txnData = getTransactionDetails(groupId, rgtn);
		}
		catch (Throwable t) 
		{
			errFlagG = true;
			Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : getTransactionDetails for rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
			txnData = null;
		}

		try
		{
			if(txnData != null && txnData.size() > 0)
			{
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				String [] txnInfo	= (String [])txnData.get(0);

				//if(txnInfo[34].equals("FER") || txnInfo[34].equals("PAYMENTFER"))
				if(txnInfo[34].startsWith("FER"))
				{
					conversionRateInfo =  new String [9];
					conversionRateInfo[0]	= txnInfo[13]; 	//conversionRate				
					conversionRateInfo[1]	= txnInfo[17]; 	//flatPercFlag
					conversionRateInfo[2]	= txnInfo[14]; 	//groupConvSpread			
					conversionRateInfo[3]	= "N"; 			//isGroupConvSpreadApplicable
					conversionRateInfo[4]	= txnInfo[15]; 	//rgConvSpread						
					conversionRateInfo[5]	= "Y"; 			//isRGConvSpreadApplicable					
					conversionRateInfo[6]	= txnInfo[16]; 	//totalspread	
					
					conversionRateInfo[7]	= txnInfo[36]; 	//txnSpread1
					conversionRateInfo[8]	= txnInfo[37]; 	//txnSpread2
				}
				else
				{
					try
					{
						conversionRateInfo = getConversionRateDetails(groupId, rgtn, amount, txnInfo[5], txnInfo[6], txnInfo[7], txnInfo[8], txnInfo[9], txnInfo[34], txnInfo[4]); //Amount, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, sendRoleId
					}
					catch (Throwable t) 
					{
						errFlagG = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : getConversionRateDetails for rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
					}						
				}			
				
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + " programCode : " + txnInfo[34] + "  Merchant Spread : " + txnInfo[33], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				//if(txnInfo[34].equals("FER") || txnInfo[34].equals("PAYMENTFER"))
				if(txnInfo[34].startsWith("FER"))
				{
					totalSpread = Double.parseDouble(conversionRateInfo[6]);
					
					//Logger.log("totalSpread : "+totalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);
				}
				else
				{
					if(conversionRateInfo[3].equals("Y")) {
						totalSpread = totalSpread + Double.parseDouble(conversionRateInfo[2]);
						//Logger.log("totalSpread : "+totalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);
					}
	
					if(conversionRateInfo[5].equals("Y")) {
						totalSpread = totalSpread + Double.parseDouble(conversionRateInfo[4]);
						//Logger.log("totalSpread : "+totalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);
					}
				}
				
				totalSpread = totalSpread + Double.parseDouble(txnInfo[33]); //Merch Spread	
				//Logger.log("totalSpread : "+totalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);

				BigDecimal bigTotalSpread = new BigDecimal("" + totalSpread);
				//Logger.log("bigTotalSpread : "+bigTotalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalSpread : " + totalSpread, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				if(!(txnInfo[18].equals("0"))) {
					totalFee = totalFee + Double.parseDouble(txnInfo[18]);
				}

				if(!(txnInfo[19].equals("0"))) {
					totalFee = totalFee + Double.parseDouble(txnInfo[19]);
				}

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!( txnInfo[21].equals("0"))) {
					totalServiceCharge = totalServiceCharge + Double.parseDouble(txnInfo[21]);
				}

				if(!(txnInfo[22].equals("0"))) {
					totalServiceCharge = totalServiceCharge + Double.parseDouble(txnInfo[22]);
				}			
				
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalServiceCharge : " + totalServiceCharge, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				conversionRate = Double.parseDouble(conversionRateInfo[0]) - (Double.parseDouble(conversionRateInfo[0]) * totalSpread);

				Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate = " + conversionRate  + " = " + conversionRateInfo[0] + " - ( " + conversionRateInfo[0] + " * " + totalSpread + " ) ", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);

				String tempNetConversionRate = conversionRate + "";

				if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > 2){

					tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+3);
				}
				
				conversionRate = Double.parseDouble(tempNetConversionRate);

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				Group grpCntrl 	= new Group();
				ArrayList groupServiceData = new ArrayList<>();
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(groupId);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getGroupServiceList()  ", "TransactionReconciliation.java","TransactionReconciliation", t, Logger.CRITICAL,groupId);
				}
				
				int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0,ferExpiryDays = 0, exRateRoundingOption = 0;
				String liveRate = "N"; 
				
				if(groupServiceData != null && groupServiceData.size() > 0)
				{
					String[] temp1 = (String[])groupServiceData.get(0);
					
					exchnageRateDecimals = Integer.parseInt(temp1[26] == null ? "2" : temp1[26]);
					destAmtDecimals		 = Integer.parseInt(temp1[27] == null ? "0" : temp1[27]);
					sendAmtRoundingOption= Integer.parseInt(temp1[28] == null ? "0" : temp1[28]);
					sendAmtDecimals		 = Integer.parseInt(temp1[29] == null ? "0" : temp1[29]);
					roundingOption  	 = Integer.parseInt(temp1[8] == null ? "0" : temp1[8]);
					liveRate			 = temp1[17] == null ? "N" : temp1[17];
					ferExpiryDays  		 = Integer.parseInt(temp1[6] == null ? "0" : temp1[6]);
					exRateRoundingOption= Integer.parseInt(temp1[38] == null ? "0" : temp1[38]);
				}
				
				boolean isEPpromoActive = false, isERpromoActive = false, isFCpromoActive = false, isFApromoActive = false, isSWpromoActive = false, isFWpromoActive = false, isFDpromoActive = false;
				ArrayList value = (ArrayList) promoBenefitsMap.get(rgtn);
				String EPflatPercFalg = "F", fcflatPercFalg = "F", faflatPercFalg = "F", fdflatPercFalg = "F";
				
				if(value != null && value.size() > 0)
				{
					epPromo = 0.0f; erPromo = 0.0f; fcPromo = 0.0f; faPromo = 0.0f; fdPromo = 0.0f;					
					for(int j=0;j<value.size();j++)
					{
						String [] temp = (String [])value.get(j);
						Logger.log("in map:"+rgtn + " = " + temp[1] + "\t", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
						if(temp[0].equals(rgtn))
						{
							if((temp[3]).equals("EP"))
							{
								isEPpromoActive = true;
								epPromo = epPromo + Float.parseFloat(temp[4]);
								EPflatPercFalg = temp[5];
								Logger.log("in map EP:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4]  + " - " +  temp[5], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("ER"))
							{
								isERpromoActive = true;
								erPromo = erPromo + Float.parseFloat(temp[4]);
								Logger.log("in map ER:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FC"))
							{
								isFCpromoActive = true;
								fcPromo = fcPromo + Float.parseFloat(temp[4]);
								fcflatPercFalg = temp[5];
								Logger.log("in map FC:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4]  + " - " +  temp[5], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FW"))
							{
								isFWpromoActive = true;
								Logger.log("in map FW:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("FA"))
							{
								isFApromoActive = true;
								faPromo = faPromo + Float.parseFloat(temp[4]);
								faflatPercFalg = temp[5];
								Logger.log("in map FA:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4]  + " - " +  temp[5], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
							}
							
							if((temp[3]).equals("FD"))
							{
								isFDpromoActive = true;
								fdPromo = fdPromo + Float.parseFloat(temp[4]);
								fdflatPercFalg = temp[5];
								Logger.log("in map FD:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] + " - " +  temp[5] , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
							}

							if((temp[3]).equals("SW"))
							{
								isSWpromoActive = true;
								Logger.log("in map SW:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
							}
						}
					}
				}	

				if(isEPpromoActive)
				{
					if("P".equals(EPflatPercFalg))
						conversionRate = Double.parseDouble(""+conversionRate) +  (Double.parseDouble(""+conversionRate) * epPromo);
					else
						conversionRate = conversionRate + epPromo;					
					

					BigDecimal tempNetConversionRate1 = new BigDecimal(""+conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);
				
					conversionRate = Double.parseDouble("" +tempNetConversionRate1);				

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for epPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate + " epPromo : "+ epPromo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				}

				if(isFCpromoActive)
				{
					if("P".equals(fcflatPercFalg))
						totalFee = Double.parseDouble(amount) * Double.parseDouble("" + fcPromo);
					else
						totalFee = fcPromo;

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for fcPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " fcPromo : "+ fcPromo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				}

				if(isFWpromoActive)
				{
					totalFee = 0.0d;

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for fwPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				}

				if(isFApromoActive)
				{
					if("P".equals(faflatPercFalg))
						totalFee = totalFee + (Double.parseDouble(amount)  * Double.parseDouble("" +faPromo));
					else
						totalFee = totalFee + faPromo;

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for faPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				}
				
				if(isFDpromoActive)
				{
					if("P".equals(fdflatPercFalg))
						totalFee = totalFee - (Double.parseDouble("" +totalFee)  * Double.parseDouble("" +fdPromo));
					else
						totalFee = totalFee - fdPromo;
					
					if(totalFee <= 0)
					{
						totalFee = 0.0d;
					}

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for fdPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				}
				
				if(isSWpromoActive)
				{
					totalSpread = 0.0d;

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for faPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				}
				
				long amtCalculated = 0;

				amtCalculated = Math.round((Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate)); 
				
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated = " + amtCalculated + " = (" + amount + " - " + totalFee + " - " + txnInfo[25] + " ) * " + conversionRate, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  txnInfo[23] : " + txnInfo[23] + " totalServiceCharge : " + totalServiceCharge, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				if(txnInfo[23].equals("F")) {
					amtCalculated = Math.round(amtCalculated - totalServiceCharge);
				}
				else if(txnInfo[23].equals("P")) {
					amtCalculated = Math.round(amtCalculated - (amtCalculated * totalServiceCharge));
				}

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  txnInfo[24] : " + txnInfo[24] + " FIRC : txnInfo[25] : " + txnInfo[25], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(txnInfo[24].equals("Y"))
				{
					double fircFee = 0.0d;
					fircFee = fircFee + Double.parseDouble(""+txnInfo[25]);
					amtCalculated =  Math.round(amtCalculated - fircFee); //txnInfo(25)-FIRC Fee
				}

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			
				//Compute Service Tax
				String servTaxAmt		 = "0";
				String eduCessTaxAmt	 = "0";
				String highEduCessTaxAmt = "0";
				
				long payAmount = 0;

				if(txnInfo[34].equals("PAYMENTFDA") || txnInfo[34].equals("FDA"))
				{
					payAmount = (long)(Double.parseDouble(""+txnInfo[12]));
				}
				else
				{
					payAmount = amtCalculated;
					
				/*	if(isERpromoActive)		// uncomment for ER promo
					{
						payAmount += (long) erPromo;

						Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for erPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate + " erPromo : "+ erPromo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					}  */
				}

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated + "  payAmount : " + payAmount + " programCode : " + txnInfo[34], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				if(serviceTaxData != null && serviceTaxData.size() > 0)
				{
					Logger.log("inside serviceTaxData fro rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);

					String [] serviceTaxInfo;
					
					//serviceTaxInfo = getGroupServiceTaxBreakUp(""+amtCalculated);
					serviceTaxInfo = getGroupServiceTaxBreakUp(""+payAmount, groupId);
					
					if(serviceTaxInfo != null)
					{
						String servTax = "", eduCess = "", higherEduCess = "", totalEduCess = "", computedServTax = "", defaultFlatServTax = "", payAmtMinusLowerLimit = "", maxServTaxAllowed = "", lowerLimt = "" ;
						double servTaxD = 0.0d, eduCessD = 0.0d, higherEduCessD = 0.0d, computedServTaxD = 0.0d, defaultFlatServTaxD = 0.0d, payAmtMinusLowerLimitD = 0.0d, maxServTaxAllowedD = 0.0d, lowerLimtD = 0.0d;
						double servTaxAmtD = 0.0d, eduCessAmtD = 0.0d, higherEduCessAmtD = 0.0d, payAmountBeforeTaxD = 0.0d, payAmountD = 0.0d;
						String destPayAmtStr = "", servTaxFlatPercFlag = "", eduCessFlatPercFlag = "", highEduCessFlatPercFlag = "", maxServTaxAllowedApplicable = "", compoundType = "";
						
						payAmountBeforeTaxD		= Double.parseDouble("" + payAmount);

						lowerLimt				= serviceTaxInfo[1] == null ? "" :	serviceTaxInfo[1];
						compoundType			= serviceTaxInfo[3] == null ? "" :	serviceTaxInfo[3];
						defaultFlatServTax		= serviceTaxInfo[4] == null ? "" :	serviceTaxInfo[4];
						servTax					= serviceTaxInfo[5] == null ? "" :	serviceTaxInfo[5];
						servTaxFlatPercFlag		= serviceTaxInfo[6] == null ? "" :	serviceTaxInfo[6];
						eduCess					= serviceTaxInfo[7] == null ? "" :	serviceTaxInfo[7];
						eduCessFlatPercFlag		= serviceTaxInfo[8] == null ? "" :	serviceTaxInfo[8];
						higherEduCess			= serviceTaxInfo[9] == null ? "" :	serviceTaxInfo[9];
						highEduCessFlatPercFlag	= serviceTaxInfo[10] == null ? "" :	serviceTaxInfo[10];
						maxServTaxAllowed		= serviceTaxInfo[11] == null ? "" :	serviceTaxInfo[11];
						maxServTaxAllowedApplicable = serviceTaxInfo[12] == null ? "" : serviceTaxInfo[12];

						//Logger.log("inside serviceTaxData fro rgtn : " + rgtn + "\nlowerLimt : "+lowerLimt + "\ncompoundType : "+compoundType + "\ndefaultFlatServTax : "+defaultFlatServTax + "\nservTax : "+servTax + "\nservTaxFlatPercFlag : "+servTaxFlatPercFlag + "\neduCess : "+eduCess + "\neduCessFlatPercFlag : "+eduCessFlatPercFlag + "\nhigherEduCess : "+higherEduCess + "\nhighEduCessFlatPercFlag : "+highEduCessFlatPercFlag + "\nmaxServTaxAllowed : "+maxServTaxAllowed + "\nmaxServTaxAllowedApplicable : "+maxServTaxAllowedApplicable, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

						defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
						servTaxD			= Double.parseDouble(servTax);
						eduCessD			= Double.parseDouble(eduCess);
						higherEduCessD		= Double.parseDouble(higherEduCess);
						defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
						lowerLimtD			= Double.parseDouble(lowerLimt);

						if(maxServTaxAllowedApplicable.equals("Y"))
							maxServTaxAllowedD = Double.parseDouble(maxServTaxAllowed);

						if(servTaxFlatPercFlag.equals("P") && compoundType.equals("OR"))
						{
							payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
							computedServTaxD		= servTaxD * payAmtMinusLowerLimitD;
							servTaxAmtD				= defaultFlatServTaxD > computedServTaxD ? defaultFlatServTaxD : computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("P") && compoundType.equals("AND"))
						{
							payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
							computedServTaxD		= servTaxD * payAmtMinusLowerLimitD;
							servTaxAmtD				= defaultFlatServTaxD + computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("F") && compoundType.equals("OR"))
						{
							//payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
							computedServTaxD		= servTaxD;
							servTaxAmtD				= defaultFlatServTaxD > computedServTaxD ? defaultFlatServTaxD : computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("F") && compoundType.equals("AND"))
						{
							//payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
							computedServTaxD		= servTaxD;
							servTaxAmtD				= defaultFlatServTaxD + computedServTaxD;
						}

						DecimalFormat df = new DecimalFormat("0.00");

						if(maxServTaxAllowedApplicable.equals("Y"))
							servTaxAmtD = servTaxAmtD > maxServTaxAllowedD ? maxServTaxAllowedD : servTaxAmtD;

						servTaxAmt	= df.format(servTaxAmtD);
						servTaxAmtD	= Double.parseDouble(servTaxAmt);

						if(eduCessFlatPercFlag.equals("P"))
							eduCessAmtD = eduCessD * servTaxAmtD;
						else if(eduCessFlatPercFlag.equals("F"))
							eduCessAmtD = eduCessD;

						eduCessTaxAmt = df.format(eduCessAmtD);
						eduCessAmtD = Double.parseDouble(eduCessTaxAmt);

						if(highEduCessFlatPercFlag.equals("P"))
							higherEduCessAmtD = higherEduCessD * servTaxAmtD;
						else if(highEduCessFlatPercFlag.equals("F"))
							higherEduCessAmtD = higherEduCessD;

						highEduCessTaxAmt = df.format(higherEduCessAmtD);
						higherEduCessAmtD = Double.parseDouble(highEduCessTaxAmt);
						
						totalEduCess = "" + Math.round(eduCessAmtD + higherEduCessAmtD);
						
						payAmountD = payAmountBeforeTaxD - (Double.parseDouble("" + Math.round(servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
						payAmount = Math.round(payAmountD);	
						
						Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated + " higherEduCessAmtD : " + higherEduCessAmtD + " eduCessAmtD : " + eduCessAmtD +  " totalEduCess : " + totalEduCess + " servTaxAmtD : " + servTaxAmtD + "  payAmount : " + payAmount + " programCode : " + txnInfo[34], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);	
					}
					else
					{
						Logger.log("inside serviceTaxData Slab Range not found for rgtn : " + rgtn +  "  amtCalculated : " + amtCalculated, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
					}
				}
				else
				{
					Logger.log("serviceTaxData not defined for rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				}
				//End Compute Service Tax
				
				calRecvAmtData[0] = amtCalculated + "";
				calRecvAmtData[1] = conversionRateInfo[0];
				calRecvAmtData[2] = conversionRateInfo[2];
				calRecvAmtData[3] = conversionRateInfo[4];
				//calRecvAmtData[4] = (Double.parseDouble(""+ totalSpread)) + "";
				calRecvAmtData[4] = bigTotalSpread + "";
				calRecvAmtData[5] = conversionRateInfo[1];
				calRecvAmtData[6] = conversionRate + "";			
				calRecvAmtData[7] = servTaxAmt;			
				calRecvAmtData[8] = eduCessTaxAmt;			
				calRecvAmtData[9] = highEduCessTaxAmt;
				calRecvAmtData[10] = payAmount + "";	
				calRecvAmtData[11] = txnInfo[33]; //Merch Spread
				
				calRecvAmtData[12] = txnInfo[33];
				calRecvAmtData[13] = txnInfo[33];

				if(txnInfo[34].equals("PAYMENTFDA") || txnInfo[34].equals("FDA"))
				{
					calRecvAmtData[0]	= txnInfo[12];
					calRecvAmtData[10]	= txnInfo[12];
				}
				
				txnInfo = null;
			}
		}
		catch (Throwable t) 
		{
			errFlagG = true;
			Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : compute receiving amount for rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
		finally
		{			
			conversionRateInfo 	= null;
			txnData 			= null;
		}

		return calRecvAmtData;
	}

	public ArrayList getTransactionDetails(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT							");		
		query.append("		a.rgtn,						"); //0
		query.append("		a.sendGroupId,				");
		query.append("		a.sendUserId,				");	
		query.append("		a.sendLoginId,				");
		query.append("		a.sendRoleId,				");
		query.append("		a.sendCountryCode,			"); //5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		a.sendModeCode,				");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + ",	"); //10
		query.append("		a.sendAmount,				"); 
		query.append("		a.recvAmount,				");
		query.append("		a.conversionRate,			");
		query.append("		a.groupTxnSpread,			");
		query.append("		a.rgTxnSpread,				"); //15
		query.append("		a.totalspread,				");
		query.append("		a.spreadflatPercFlag,		");
		query.append("		a.groupTxnFee,				");
		query.append("		a.custTxnFee,				");
		query.append("		a.feeFlatPercFlag,			"); //20
		query.append("		a.groupServiceCharge,		");
		query.append("		a.custServiceCharge,		");
		query.append("		a.serviceChargeFlatPercFlag,");
		query.append("		a.fircFlag,					");
		query.append("		a.fircFee,					"); //25
		query.append("		a.recvGroupId,				");
		query.append("		a.recvUserId,				");
		query.append("		a.recvLoginId,				");
		query.append("		a.recvRoleId,				");
		query.append("		a.recvNickName,				"); //30
		query.append("		a.recvCountry,				");
		query.append("		a.receiveModeCode,			"); //32
		query.append("		a.merchTxnSpread,			"); //33
		query.append("		a.programCode,				"); //34
		query.append("		a.txnRefNo,					"); //35
		query.append("		a.txnSpread1,				"); //36
		query.append("		a.txnSpread2				"); //37
		query.append(" FROM								");
		query.append("		Transactions a				");
		query.append(" WHERE							");
		query.append("		a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDetails"+query + " \n  params : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	private String [] getConversionRateDetails(String groupId, String rgtn, String amount, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String sendRoleId) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String [] conversionRateInfo 	= new String [9];

		double roundAmount	            = Math.ceil(Double.parseDouble(""+amount));	
		
		query.append(" SELECT								");  		
		query.append("		conversionRate,					"); //0
		query.append("		groupTxnSpread,					"); 
		query.append("		isGroupSpreadApplicable,		"); 
		query.append("		rgTxnSpread,					"); 
		query.append("		isRGSpreadApplicable,			"); 
		query.append("		totalSpread,					"); //5
		query.append("		flatPercFlag,					"); 
		query.append("		groupConvSpread,				"); 
		query.append("		isGroupConvSpreadApplicable,	");  
		query.append("		rgConvSpread,					"); 
		query.append("		isRGConvSpreadApplicable,		"); //10
		query.append("		totalConvSpread,				"); //11
		query.append("		txnSpread1,						"); //12
		query.append("		txnSpread2						"); //13
		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate				"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);
		params.add(sendRoleId);
		paramTypes.add(0);

		try
		{			
			//Logger.log("getConversionRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);				

				conversionRateInfo[0]	= temp[0]; //conversionRate				
				conversionRateInfo[1]	= temp[6]; //flatPercFlag
				conversionRateInfo[2]	= temp[7]; //groupConvSpread			
				conversionRateInfo[3]	= temp[8]; //isGroupConvSpreadApplicable
				conversionRateInfo[4]	= temp[9]; //rgConvSpread						
				conversionRateInfo[5]	= temp[10]; //isRGConvSpreadApplicable
				//totalConvSpread			= Float.parseFloat(temp[11]);	
				conversionRateInfo[6]	= temp[11]; //totalSpread
				conversionRateInfo[7]	= temp[12]; //txnSpread1
				conversionRateInfo[8]	= temp[13]; //txnSpread2
				
				Logger.log("getConversionRateDetails conversionRateInfo : " + conversionRateInfo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getConversionRateDetails GroupCurrencyRate", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params    	= null;
			paramTypes 	= null;
			query 		= null;
			result 		= null;
		}		

		return conversionRateInfo;
	}

	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode) {
		
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		ArrayList result 					= new ArrayList();	
		ArrayList<String []> serviceTaxInfo = new ArrayList<String []>();
		
		
		query.append(" SELECT								");  
		query.append("		roleId,							"); //0   
		query.append("		rangeFrom,						");       
		query.append("		rangeTo,						");       
		query.append("		compoundType,					");       
		query.append("		defaultServTaxFlat,				");       
		query.append("		servTax,						"); //5   
		query.append("		servTaxFlatPercFlag,			");       
		query.append("		eduCessTax,						");       
		query.append("		eduCessFlatPercFlag,			");       
		query.append("		highEduCessTax,					");       
		query.append("		highEduCessFlatPercFlag,		"); //10  
		query.append("		maxServTaxAllowed,				"); //11  
		query.append("		maxServTaxAllowedApplicable		");       
		query.append(" FROM 								"); 
		query.append(" 		GroupServiceTaxBreakUp			"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	isActive			= 'Y'	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);

		try
		{			
			//Logger.log("getGroupServiceTaxBreakUpDetails query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				for(int x=0; x < result.size(); x++)
				{
					String [] temp	= (String [])result.get(x);
					Logger.log("getGroupServiceTaxBreakUpDetails temp : " + temp, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
					
					serviceTaxInfo.add(temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceTaxBreakUpDetails", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
			result 		= null;
		}		

		return serviceTaxInfo;
	}
	
	private String [] getGroupServiceTaxBreakUp(String amtCalculated,String groupId) {
		
		double roundAmount	= Math.ceil(Double.parseDouble(""+amtCalculated));	
		String [] serviceTaxInfo = null;
		
		if(serviceTaxData != null && serviceTaxData.size() > 0)
		{
			for(int x=0; x < serviceTaxData.size(); x++)
			{
				String [] temp	= (String [])serviceTaxData.get(x);
				Logger.log("getGroupServiceTaxBreakUp roundAmount : " + roundAmount +  "rangeFrom : " + Double.parseDouble(""+temp[1]) + " range To : " + Double.parseDouble(""+temp[2]), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				
				if(roundAmount >= Double.parseDouble(""+temp[1]) && roundAmount <=Double.parseDouble(""+temp[2]))
				{
					serviceTaxInfo = new String [13];
					serviceTaxInfo = temp;
					break;
				}
			}
		}

		return serviceTaxInfo;
	}
	
	public ArrayList getTxnReconMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)txnInfo.get(7);
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		

		if(((String)txnInfo.get(6)).equals("152"))
		{
			query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR, c.authorizedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), c.authorizedDate, 114)",groupId) + ", "); //24
			query.append(" 	c.amount,	 						");		//25
		}
		else
		{
			query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //24
			query.append(" 	'0' amount,		 					");		//25			
		}
		
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");		
		query.append(" 		a.programCode,		 				");	//37
		query.append(" 		a.txnRefNo		 					");	//38
	
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");

		if(((String)txnInfo.get(6)).equals("152"))
		{		
			query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate FROM TxnAmtCollectionStatusDetails WHERE status in ('A','P')) c ON a.rgtn = c.rgtn		");
		}

		query.append(" 		, TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");

		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 152 OR b.statusCode  = 201 OR b.statusCode  = 301 OR b.statusCode  = 401)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.bookingDate <= " + rgUtil.convertDateFormat("CONVERT(datetime," + rgUtil.convertDateFormat("CONVERT(VARCHAR(11), GETDATE(), 106)",groupId) + " + ' ' + ?,113)",groupId) + " "); 

		if(!fileNumber.equals(""))
		{
			query.append(" AND a.rgtn IN								"); 
			query.append(" 		(SELECT 								"); 
			query.append("			transferNo 							"); 
			query.append(" 		FROM 									"); 
			query.append(" 			TransferFileGenerationDetails a, 	");  
			query.append(" 			TransferFileGeneration b 			"); 
			query.append(" 		WHERE  									"); 
			query.append("			a.srNo = b.srNo 					"); 
			query.append(" 		AND b.groupId		= ? 				"); 
			query.append(" 		AND b.countryCode	= ? 				"); 
			query.append("		AND b.currencyCode	= ? 				"); 
			query.append(" 		AND b.fileNumber	= ? 				"); 
			query.append(" 		AND b.fileType		= 'T')				"); 
		}

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(8));
		paramTypes.add(0);
		
		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTransactionDetailsList(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.sendGroupId,			");                  
		query.append("		a.sendUserId,			");	                 
		query.append("		a.sendLoginId,			");                  
		query.append("		a.sendRoleId,			");                  
		query.append("		a.sendCountryCode,		"); //5              
		query.append("		a.sendCurrencyCode,		");                  
		query.append("		a.recvCountryCode,		");                  
		query.append("		a.recvCurrencyCode,		");                  
		query.append("		a.sendModeCode,			");                  
																	
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)", groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)", groupId) + ",	"); //10
		query.append("		a.sendAmount,			");                  
		query.append("		a.recvAmount,			");                  
									                     
		query.append("		a.conversionRate,		");                  
		query.append("		a.groupTxnSpread,		");                  
		query.append("		a.rgTxnSpread,			"); //15             
		query.append("		a.totalspread,			");                  
		query.append("		a.spreadflatPercFlag,	");                  
									                     
		query.append("		a.groupTxnFee,			");                  
		query.append("		a.custTxnFee,			");                  
		query.append("		a.feeFlatPercFlag,		"); //20             
									                     
		query.append("		a.groupServiceCharge,	");                  
		query.append("		a.custServiceCharge,	");                  
		query.append("		a.serviceChargeFlatPercFlag,	");                  
		query.append("		a.fircFlag,				");                  
		query.append("		a.fircFee,				"); //25             
									                     
		query.append("		a.recvGroupId,			");                  
		query.append("		a.recvUserId,			");                  
		query.append("		a.recvLoginId,			");                  
		query.append("		a.recvRoleId,			");                  
		query.append("		a.recvNickName,	        "); //30             
									                     
		query.append("		a.receiveModeCode,		");                  

		query.append("		b.roleType,				");      	
		query.append("		b.roleName ,			");      
		query.append("		c.roleType,				");      
		query.append("		c.roleName,  			"); //35     
		query.append("		d.country,				"); 
		query.append("		e.country ,				");

		query.append("		a.recvFirstName,        ");      
		query.append("		a.recvMiddleName,       ");      
		query.append("		a.recvLastName,        	");  //40    
		query.append("		a.recvGender,           "); //41    
		query.append("		a.recvState,            "); 
		query.append("		a.recvCity,				");      	 
		query.append("		a.recvCountry,			");      
		query.append("		a.recvPinCode,          "); //45     
		query.append("		a.recvEmailId,          ");      
		query.append("		a.recvResPhone,         ");  
		query.append("		a.recvOffPhone,         "); 
		query.append("		a.recvMobileNo,         "); 
		query.append("		a.recvFax,              "); //50

		query.append("		a.recvAccHolderName,    "); 
		query.append("		a.recvAccNumber,        "); 
		query.append("		a.recvAccType, 	 		"); 
		query.append("		a.recvMicr, 			"); 
		query.append("		a.recvBankName, 	 	"); //55
		query.append("		a.recvBankBranch, 	 	"); 
		query.append("		a.recvBankCity, 	 	"); 
		query.append("		a.recvBankState, 	 	"); 
		query.append("		a.recvIsSameBank,		"); 
		query.append("		a.recvNearestLogisticCity,	"); //60

		query.append("		f.recordStatus,			");    		
		query.append("		f.statusCode,			"); 
		query.append("		g.description, 			"); 
		query.append("		g.userDescription,  	"); 	
		query.append("		f.subStatusCode,		"); //65
		query.append("		f.amtArrived,			"); 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.amtArrivedDate, 106)", groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.amtArrivedDate, 114)", groupId) + ",		"); 
		query.append("		f.amtCalculated,		"); 
		query.append("		f.payAmount,			"); 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.payDate, 106)", groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.payDate, 114)", groupId) + ",				"); //70 
		query.append("		f.conversionRate,		"); 
		query.append("		f.groupTxnSpread,		"); 
		query.append("		f.rgTxnSpread,			"); 
		query.append("		f.totalspread,			"); 
		query.append("		f.spreadFlatPercFlag,	"); //75
		query.append("		f.conversionRateApplied,");  
		query.append("		f.serviceTaxAmt,		"); 
		query.append("		f.eduCessTaxAmt,		"); 
		query.append("		f.highEduCessTaxAmt,	"); 
		query.append("		f.statusRemarks,		"); //80
		query.append("		f.updatedBy,			"); 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.updatedDate, 106)", groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.updatedDate, 114)", groupId) + ",			"); 
		query.append("		f.authorizedBy,			"); 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.authorizedDate, 106) ", groupId) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.authorizedDate, 114)", groupId) + ",		"); 
		query.append("		h.firstName,			"); //85
		query.append("		h.middleName,			"); 
		query.append("		h.lastName,				"); 
		query.append("		a.merchTxnSpread,		"); //88
		query.append("		f.merchTxnSpread,		"); //89		
		query.append("		a.groupTransactionId,	"); //90
		query.append("		a.programCode,			"); //91
		
		query.append("		i.webName,				");	//92	
		query.append("		i.txnType,				");		
		query.append("		i.ipAddress,			");
		query.append("		i.country_code,			");	//95
		query.append("		i.country_name,			");         
		query.append("		i.region,				"); //97          
		query.append("		i.city,					");        
		query.append("		i.latitude,				");      
		query.append("		i.longitude,			"); //100		
		query.append("		i.zipcode,				"); //101
		
		query.append("		i.time_zone,			"); //102
		query.append("		i.isp_name,				"); //103
		query.append("		i.domain_name,			"); //104
		query.append("		i.netspeed,				"); //105
		query.append("		i.idd_code,				"); //106
		query.append("		i.area_code,			"); //107
		
		query.append("		fu.recordStatus,		");
		query.append("		fu.statusCode,			");
		query.append("		fu.subStatusCode,		");//110
		query.append("		fu.payAmount,			");
		query.append("		fu.conversionRate,		");
		query.append("		fu.conversionRateApplied, ");//113
		query.append("		a.fircPurpose,			  ");//114
		query.append(" 		j.subStatusCode, 		");//115
		query.append(" 		j.description,	 		");//116
		query.append(" 		a.txnRefNo	 			");//117
		
		query.append("	FROM						"); 			
		query.append("		Transactions a			"); 
		query.append("					LEFT OUTER JOIN (SELECT rgtn, recordStatus, statusCode, subStatusCode, payAmount, conversionRate, conversionRateApplied ");
		query.append("									 FROM TransactionStatusDetails		");	
		query.append("									 WHERE								");
		query.append("										recordStatus	= 'U'			");
		query.append("									 AND	rgtn		= ?)  fu		");
		query.append("					ON a.rgtn = fu.rgtn, ");
		query.append("		role_mst b,				"); 
		query.append("		role_mst c,				"); 
		query.append("		Country d,				"); 
		query.append("		Country e,				"); 
		query.append("		TransactionStatusDetails f LEFT JOIN SubStatus j ON f.subStatusCode = j.subStatusCode,	");  
		query.append("		Status g,				"); 
		query.append("		Sender h,				"); 
		query.append("		TransactionTechnicalDetails i		"); 
		query.append("	WHERE									"); 
		query.append("		a.sendRoleId = b.roleId				"); 				
		query.append("	AND	a.recvRoleId = c.roleId 			"); 					
		query.append("	AND	a.sendCountryCode = d.countryCode	"); 	
		query.append("	AND	a.recvCountryCode = e.countryCode 	"); 
		query.append("	AND	a.rgtn			= f.rgtn 			"); 
		query.append("	AND	f.statusCode	= g.statusCode 		"); 
		query.append("	AND	a.sendGroupId	= h.groupId 		"); 
		query.append("	AND	a.sendUserId	= h.userId			"); 
		//query.append("	AND	a.sendLoginId	= h.loginId 		"); 
		query.append("	AND	a.rgtn			= i.rgtn	 		"); 
		query.append("	AND	f.recordStatus	= 'A'				"); 
		query.append("	AND	a.sendGroupId	= ?					"); 
		query.append("	AND	a.rgtn			= ?					"); 
		
		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDetailsList"+query + " \n  params : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetailsList", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getTxnRiskDecisionReconMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String criteria 				= (String)txnInfo.get(7);
		String groupId =  (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		um.loginId,							"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106) ", groupId) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)", groupId) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)", groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)", groupId) + ", "); //24
		query.append(" 		c.comments,		 					");//25	
		query.append(" 		g.amount,		 					");//26	
		query.append(" 		b.subStatusCode,		 				");//27	
		query.append(" 		a.txnRefNo,		 						");//28	
		query.append(" 		a.sendModeCode,		 					");//29	
		query.append(" 		a.programCode		 					");//30	
			
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");		
		query.append(" 		LEFT JOIN TxnRiskScoreDetails f ON a.rgtn = f.rgtn	");		
		query.append(" 		LEFT JOIN (SELECT amount, rgtn FROM TxnAmtCollectionStatusDetails WHERE status in ('A','P')) g ON a.rgtn = g.rgtn,	");		
		query.append(" 		TransactionStatusDetails b 			");

		query.append(" 		LEFT JOIN (							");	
		query.append(" 				SELECT TOP 1000 rgtn, comments, recordStatus, statusCode	");
		query.append(" 				FROM														");
		query.append(" 					(SELECT TransactionRiskDecision.*,						");
		query.append(" 					ROW_NUMBER() OVER (PARTITION BY rgtn, statusCode, recordStatus ORDER BY treId DESC) AS RN	");
		query.append(" 					FROM TransactionRiskDecision WHERE updatedDate > GETDATE() - 20 ) AS t						");
		query.append(" 				WHERE RN = 1												");
		query.append(" 				ORDER BY treId DESC												");	
		query.append(" 		) c ON b.rgtn = c.rgtn and b.recordStatus = c.recordStatus and b.statusCode=c.statusCode,		");

		//SELECT rgtn, comments, recordStatus, statusCode FROM TransactionRiskDecision 

		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		UserMaster um						");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");

		query.append(" AND	a.sendGroupId	= um.groupId		");
		query.append(" AND	a.sendUserId	= um.userId			");

		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");
		//query.append("		 OR b.recordStatus  = 'U')			");

		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 101 OR b.statusCode  = 151 OR b.statusCode  = 152 OR b.statusCode  = 303 OR b.statusCode  = 304)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");

		if((!criteria.equals("NA")) || (!criteria.equals("")))
		{
			if(criteria.equals("NEW_RECV"))
			{
				query.append(" AND a.recvNickName + '~' + a.receiveModeCode+ '~' + a.recvAccNumber+ '~' + a.recvMicr  NOT IN (SELECT recvNickName + '~' + receiveModeCode + '~' + recvAccNumber+ '~' +recvMicr FROM Transactions g, TransactionStatusDetails h WHERE a.sendUserId = g.sendUserId AND a.sendGroupId = g.sendGroupId AND g.rgtn = h.rgtn AND h.statusCode  IN (152,122,201,202,203,403) AND h.recordStatus = 'A' GROUP BY recvNickName , g.receiveModeCode, g.recvAccNumber , g.recvMicr )");
			}
			else if(criteria.equals("OLD_RECV"))
			{
				query.append(" AND a.recvNickName + '~' + a.receiveModeCode+ '~' + a.recvAccNumber+ '~' + a.recvMicr   IN (SELECT recvNickName + '~' + receiveModeCode + '~' + recvAccNumber+ '~' +recvMicr FROM Transactions g, TransactionStatusDetails h WHERE a.sendUserId = g.sendUserId AND a.sendGroupId = g.sendGroupId AND g.rgtn = h.rgtn AND h.statusCode IN (152,122,201,202,203,403) AND h.recordStatus = 'A' GROUP BY recvNickName , g.receiveModeCode, g.recvAccNumber , g.recvMicr )");
			}
			else if(criteria.equals("HIGH_AMT"))
			{
				query.append(" AND a.sendAmount >=(SELECT amount FROM RiskTxnAmountLimit WHERE sendCountryCode=? AND sendCurrencyCode=? and recvCountryCode=? and recvCurrencyCode=? and sendModeCode=? and isActive='Y') ");
			}
			else if(criteria.equals("LOW_RISK_SCORE"))
			{
				query.append(" AND f.RiskScore < 50	 "); 
			}
			else if(criteria.equals("HIGH_RISK_SCORE"))
			{
				query.append(" AND f.RiskScore >= 50 "); 
			}
			else if(criteria.equals("NEG_IP"))
			{
				query.append(" AND f.RiskScoreDtls like '%\"IPHIGHRISK\":\"1\"%' ");
			}
			else if(criteria.equals("NEW_TXN"))
			{
				query.append(" AND f.RiskScoreDtls like '%\"NEWTXN\":\"1\"%' "); 
			}
			else if(criteria.equals("NEW_CORRIDOR"))
			{
				query.append(" AND a.sendCountryCode NOT IN (SELECT sendCountryCode FROM Transactions g ,TransactionStatusDetails h WHERE a.sendUserId = g.sendUserId AND a.sendGroupId = g.sendGroupId AND g.rgtn = h.rgtn AND h.statusCode IN (152,122,201,202,203,403) AND h.recordStatus = 'A' GROUP BY sendCountryCode)  ");
			}
			else if(criteria.equals("CROSS_NATIONALITY"))
			{
				query.append(" AND f.RiskScoreDtls like '%\"CROSS_NATIONALITY\":\"1\"%' ");
			}
			else if(criteria.equals("MANY_TO_ONE_RECEIVER"))
			{
				query.append(" AND f.RiskScoreDtls like '%\"MANY_TO_ONE_RECEIVER\":\"1\"%' ");
			}
			else if(criteria.equals("ONE_TO_MANY_RECEIVER"))
			{
				query.append(" AND f.RiskScoreDtls like '%\"ONE_TO_MANY_RECEIVER\":\"1\"%' ");
			}
			else if(criteria.equals("ONE_TO_MANY_TXN_SAME_RECEIVER"))
			{
				query.append(" AND f.RiskScoreDtls like '%\"ONE_TO_MANY_TXN_SAME_RECEIVER\":\"1\"%' ");
			}
		}

		if(!((String)txnInfo.get(6)).equals("") && ((String)txnInfo.get(6)).equals("304"))
		{
			query.append(" AND a.bookingDate > DATEADD(DAY, -90, GETDATE()) ");
		}

		if("IUK".equals((String)txnInfo.get(0)))
			query.append(" ORDER BY a.bookingDate DESC , a.rgtn, b.recordStatus			");
		else
			query.append(" ORDER BY a.bookingDate , a.rgtn, b.recordStatus");
		
		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
			
		if(!criteria.equals(""))
		{
			if(criteria.equals("HIGH_AMT"))
			{
				params.add((String)txnInfo.get(1));
				paramTypes.add(0);
				params.add((String)txnInfo.get(2));
				paramTypes.add(0);
				params.add((String)txnInfo.get(4));
				paramTypes.add(0);
				params.add((String)txnInfo.get(5));
				paramTypes.add(0);
				params.add((String)txnInfo.get(3));
				paramTypes.add(0);
			}
		}

		try
		{
			Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));

			RGUtil.decryptRowData(result, 5 ,6, 7, 13, 14, 15);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}

	public int updateTxnRiskDecisionReconMakerRecords(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();		
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;
		boolean errFlag = false;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));

		try
		{	

			for(int x=dataArrayStart; x < txnData.size(); x = x+8)
			{
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				
				if(((String)txnData.get(x+1)).equals("A"))
				{
					//if(((String)txnData.get(x+2)).equals("151") || ((String)txnData.get(x+2)).equals("150") || ((String)txnData.get(x+2)).equals("902")) //Risk Evaluation in Progress
					/*if(((String)txnData.get(x+2)).equals("151") || ((String)txnData.get(x+2)).equals("150")) //Risk Evaluation in Progress
					{
						updQry		= new StringBuffer();

						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		statusCode			= ? ,			");
						updQry.append("		updatedBy			= ? ,			");
						updQry.append("		updatedDate			= " + currentdatetime + "		");	
						updQry.append("	WHERE 									");
						updQry.append("		rgtn				= ?				");
						updQry.append("	AND	recordStatus		= 'A'			");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(x+2));
						paramTypes.add(0);						
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

					}
					else
					{*/
						insQry		= new StringBuffer();

						insQry.append(" INSERT INTO  TransactionStatusDetails	");
						insQry.append("		(rgtn,							");
						insQry.append("		recordStatus,					");
						insQry.append("		statusCode,						");
						insQry.append("		subStatusCode,					");
						insQry.append("		amtArrived,						");
						insQry.append("		amtArrivedDate,					");
						insQry.append("		amtCalculated,					");
						insQry.append("		payAmount,						");
						insQry.append("		payDate,						");
						insQry.append("		conversionRate,					");
						insQry.append("		groupTxnSpread,					");
						insQry.append("		rgTxnSpread,					");
						insQry.append("		merchTxnSpread,					");
						insQry.append("		totalspread,					");
						insQry.append("		spreadFlatPercFlag,				");
						insQry.append("		conversionRateApplied,			");
						
						insQry.append("		txnSpread1,						");
						insQry.append("		txnSpread2,						");
						
						insQry.append("		serviceTaxAmt,					");
						insQry.append("		eduCessTaxAmt,					");
						insQry.append("		highEduCessTaxAmt,				");
						insQry.append("		statusRemarks,					");
						insQry.append("		mandatetype,					");
						insQry.append("		riskClearDate,					");
						insQry.append("		riskClearBy,					");
						insQry.append("		riskClearUlId,					");
						insQry.append("		updatedBy,						");
						insQry.append("		updatedDate,					");
						insQry.append("		authorizedBy,					");
						insQry.append("		authorizedDate)					");
						insQry.append("		SELECT 							");
						insQry.append("			  rgtn, 					");
						insQry.append("		      'U',						");					
						insQry.append("		      ? ,						"); //status
						insQry.append("		      subStatusCode,			");					
						insQry.append("		      amtArrived,				");
						insQry.append("		      amtArrivedDate,			");
						insQry.append("		      amtCalculated,			");
						insQry.append("		      payAmount,				");
						insQry.append("		      payDate,					");
						insQry.append("		      conversionRate,			");
						insQry.append("		      groupTxnSpread,			");
						insQry.append("		      rgTxnSpread,				");
						insQry.append("		      merchTxnSpread,			");
						insQry.append("		      totalspread,				");
						insQry.append("		      spreadflatPercFlag,		");
						insQry.append("		      conversionRateApplied,	");
						
						insQry.append("			  txnSpread1,				");
						insQry.append("			  txnSpread2,				");
						
						insQry.append("		      serviceTaxAmt,			");
						insQry.append("		      eduCessTaxAmt,			");
						insQry.append("		      highEduCessTaxAmt,		");
						insQry.append("		      statusRemarks,			");
						insQry.append("			  mandatetype,				");
						insQry.append("			  riskClearDate,			");
						insQry.append("			  riskClearBy,				");
						insQry.append("			  riskClearUlId,			");
						insQry.append("		      ? ,						"); //updatedBy
						insQry.append("		      " + currentdatetime + ",				");	
						insQry.append("		      authorizedBy,				");
						insQry.append("		      authorizedDate			");
						insQry.append("		FROM							");
						insQry.append("			  TransactionStatusDetails	");
						insQry.append("		WHERE							");		
						insQry.append("			  rgtn			= ?			");
						insQry.append("		AND	  recordStatus	= 'A'		");

						quries.add(insQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(x+2));
						paramTypes.add(0);		
						
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					//}

					
					insQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					insQry.append(" INSERT INTO TransactionRiskDecision	"); 
					insQry.append("    (groupId,				"); 
					insQry.append("    userId,				"); 
					insQry.append("    loginId,				"); 
					insQry.append("    rgtn,				"); 
					insQry.append("    recordStatus,			"); 
					insQry.append("    statusCode,				"); 
					insQry.append("    comments,				"); 
					insQry.append("    updatedBy,				"); 
					insQry.append("    updatedDate)				"); 
					insQry.append(" VALUES					"); 
					insQry.append("    (					"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					
					if(((String)txnData.get(x+2)).equals("151")) //Risk Evaluation in Progress
						insQry.append(" 	'A',  				"); 
					else
						insQry.append(" 	'U',  				"); 

					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	" + currentdatetime + "			"); 
					insQry.append("     )					"); 

					params.add((String)txnData.get(1));//groupId
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));//userId
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));//loginId
					paramTypes.add(0);
					params.add((String)txnData.get(x));//rgtn
					paramTypes.add(0);
					params.add((String)txnData.get(x+2));//statusCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+7));//comments
					paramTypes.add(0);
					params.add((String)txnData.get(0));//updatedBy
					paramTypes.add(0);

					quries.add(insQry.toString());

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("updateTxnRiskDecisionReconMakerRecords : "+ insQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,			");
					updQry.append("		updatedBy			= ? ,			");
					updQry.append("		updatedDate			= " + currentdatetime + "		");	
					updQry.append("	WHERE 									");
					updQry.append("		rgtn				= ?				");
					updQry.append("	AND	recordStatus		= 'U'			");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					
					
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					updQry.append("	UPDATE TransactionRiskDecision SET	"); 
					updQry.append("		statusCode	= ?,				"); 
					updQry.append("		comments	= ?,				"); 
					updQry.append("		updatedBy	= ?,				"); 
					updQry.append("		updatedDate	= " + currentdatetime + "			"); 
					updQry.append("	WHERE 								");				
					updQry.append("		rgtn		= ?					"); 
					updQry.append("	AND	recordStatus	= 'U'			"); 

					params.add((String)txnData.get(x+2));//statusCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+7));//comments
					paramTypes.add(0);
					params.add((String)txnData.get(0));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(x));//rgtn
					paramTypes.add(0);

					quries.add(updQry.toString());

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("updateTxnRiskDecisionReconMakerRecords : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				
				}

				
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker errFlag : " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
			
			if (insertResult != -1)
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+8)
				{
					if(((String)txnData.get(x+1)).equals("A"))
					{
						if(((String)txnData.get(x+2)).equals("151")) //Risk Evaluation in Progress
						{
							//Send Mail
							EventHandler eh = new EventHandler();
							eh.setGroupId((String)txnData.get(1)); //groupId
							eh.setLoginId((String)txnData.get(x+5)); //loginId
							eh.setRgtn((String)txnData.get(x)); //rgtn
							eh.setEventName("MAIL_TXN_STATUS_151");
							eh.raiseEvent();
							
							//Send sms
							eh.setEventName("SMS_TXN_STATUS_151");
							eh.raiseEvent();
						}
					}
					
				}	
			}
			
			
		}
		catch(Throwable t)
		{
			errFlag = true;
			Logger.log("Error in updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;			
		}

		return insertResult;
	}
	
	public ArrayList getTxnRiskDecisionReconCheckerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId =  (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		um.loginId,							"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106) ",groupId) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");	
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", ");//24
		query.append(" 		c.comments,		 					");//25	
		query.append(" 		a.txnRefNo,		 					");//26	
		query.append(" 		a.sendModeCode,		 				");//27	
		query.append(" 		a.programCode		 				");//28
		query.append(" FROM 									");
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b 			");
		query.append(" 		LEFT JOIN (SELECT rgtn, comments, recordStatus, statusCode FROM TransactionRiskDecision) c ON b.rgtn = c.rgtn and b.recordStatus = c.recordStatus and b.statusCode=c.statusCode,		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		UserMaster um,						");
		query.append("		GroupServices gs 					");//add for samemakerchecker
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		
		query.append(" AND	a.sendGroupId	= um.groupId		");
		query.append(" AND	a.sendUserId	= um.userId			");
		 
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.statusCode		= ? 			");
		query.append(" AND	b.recordStatus		= 'U'			");
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 

		//sameMakerChecker check
		query.append("	AND	 a.sendGroupId = gs.groupId				");
		query.append("	AND (gs.sameMakerChecker = 'Y' OR (gs.sameMakerChecker = 'N' and b.updatedBy <> ?))");//10

		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		if("IUK".equals((String)txnInfo.get(0)))
			query.append(" ORDER BY a.bookingDate DESC , a.rgtn, b.recordStatus			");
		else
			query.append(" ORDER BY a.bookingDate , a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(7));
		paramTypes.add(0);

		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}
		
		RGUtil.decryptRowData(result, 5 ,6, 7, 13, 14, 15);
		
		return result;
	}

	public int updateTxnRiskDecisionReconCheckerRecords(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry		        = new StringBuffer();
		StringBuffer delQry		        = new StringBuffer();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;		
		int dataArrayStart				= 8;		
		boolean errFlag = false;
		String limitApplicableFlag		= "P";
		String rgtn 					= "";
		ArrayList transDataList = new ArrayList();
		
		GroupRiskLimit grl = new GroupRiskLimit();
		limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(1));
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));

		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+10)
			{
				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM  TransactionStatusDetails ");
				delQry.append("	WHERE 								");
				delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn = ? AND recordStatus = 'U') ");
				delQry.append("	AND	recordStatus		= 'A'		");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		recordStatus		= 'A',		");
				
				if(((String)txnData.get(x+2)).equals("152")) //Risk  Cleared
					updQry.append("		riskClearDate		= " + currentdatetime + ", ");
				
				if(((String)txnData.get(x+2)).equals("904")) //Risk  Cleared
					updQry.append("		blackListClearDate	= " + currentdatetime + ", ");
				
				updQry.append("		authorizedBy		= ? ,		");
				updQry.append("		authorizedDate		= " + currentdatetime + "	");
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	recordStatus		= 'U'		");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));	
				
				if(((String)txnData.get(x+2)).equals("301")) //Transaction Closed
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					
					if(limitApplicableFlag.equals("B"))
					{
						updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
						updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
						updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1,								");
					}
					
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					//updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					updQry.append(" AND	sendModeCode		= ?		");
					updQry.append(" AND	programCode			= ?		");
					updQry.append(" AND	pendingTxns > 0				");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					//params.add((String)txnData.get(x+5));  //sendLoginId
					//paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					
					params.add((String)txnData.get(x+8));  //sendModeCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+9));  //programCode
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}

				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
	
				insQry.append(" INSERT INTO TransactionRiskDecision	"); 
				insQry.append("    (groupId,				"); 
				insQry.append("    userId,				"); 
				insQry.append("    loginId,				"); 
				insQry.append("    rgtn,				"); 
				insQry.append("    recordStatus,			"); 
				insQry.append("    statusCode,				"); 
				insQry.append("    comments,				"); 
				insQry.append("    updatedBy,				"); 
				insQry.append("    updatedDate)				"); 
				insQry.append(" VALUES					"); 
				insQry.append("    (					"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	'A',  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	" + currentdatetime + "			"); 
				insQry.append("     )					"); 
	
				params.add((String)txnData.get(1));//groupId
				paramTypes.add(0);
				params.add((String)txnData.get(x+4));//userId
				paramTypes.add(0);
				params.add((String)txnData.get(x+4));//loginId
				paramTypes.add(0);
				params.add((String)txnData.get(x));//rgtn
				paramTypes.add(0);
				params.add((String)txnData.get(x+2));//statusCode
				paramTypes.add(0);
				params.add((String)txnData.get(x+7));//comments
				paramTypes.add(0);
				params.add((String)txnData.get(0));//updatedBy
				paramTypes.add(0);
	
				quries.add(insQry.toString());
	
				paramsList.add(params);
				paramTypesList.add(paramTypes);

			}				

			try 
			{
				Logger.log("TransactionReconciliation Checker errFlag : + " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}

			if(insertResult != -1)
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+10)
				{
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					//eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					Logger.log("(String)txnData.get(1) : "+ (String)txnData.get(1)+" (String)txnData.get(x+5) "+(String)txnData.get(x+5) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
					
					if("FERINST".equals(((String)txnData.get(x+9))) && (((String)txnData.get(x+2)).equals("152") || ((String)txnData.get(x+2)).equals("904")))
					{
						eh.setEventName("MAIL_TXN_STATUS_152_FERINST");
						eh.raiseEvent();

						eh.setEventName("SMS_TXN_STATUS_152_FERINST");
						eh.raiseEvent();
					}
					else if(!"FEROB".equals(((String)txnData.get(x+9))))
					{
						eh.setEventName("MAIL_TXN_STATUS_"+(String)txnData.get(x+2));
						eh.raiseEvent();

						eh.setEventName("SMS_TXN_STATUS_"+(String)txnData.get(x+2));
						eh.raiseEvent();
					}
					
					if(((String)txnData.get(x+2)).equals("904") && "IUK".equals((String)txnData.get(1)))
					{
						rgtn = (String)txnData.get(x);
						
						RGUserController  rgUserCntrl = new RGUserController();
						ArrayList userData   = new ArrayList();
						
						try
						{
							userData = rgUserCntrl.getSenderKYCDetails((String)txnData.get(1),(String)txnData.get(x+4));
						}
						catch(Throwable t)
						{
							Logger.log(" Error in getSenderDetails " , "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL,(String)txnData.get(1));
						}
						
						if(userData != null && userData.size() > 0)	
						{
							String[] temp1 = (String[]) userData.get(0);
							
							String verificationStatus = temp1[23] == null ? "" : temp1[23];
							String fircoTrustStatus = temp1[20] == null ? "" : temp1[20];
							
							Logger.log("verificationStatus :"+verificationStatus+": fircoTrustStatus :"+fircoTrustStatus+": for rgtn :"+rgtn , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
							
							if("FAIL".equals(verificationStatus))
							{
								Logger.log("inside fail for rgtn :"+rgtn , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
								
								updQry		= new StringBuffer();
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								updQry.append(" UPDATE  TransactionStatusDetails SET	");						
								updQry.append("		statusCode			= '306',	");
								updQry.append("		authorizedBy		= ? ,		");
								updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
								updQry.append("		recordStatus		= 'A' 		");
								updQry.append("	WHERE 								");
								updQry.append("		rgtn				= ?			");

								params.add("-7");
								paramTypes.add(0);
								params.add(rgtn);
								paramTypes.add(0);
								
								paramsList.add(params);
								paramTypesList.add(paramTypes);

								quries.add(updQry.toString());
							}
							else if("PEP".equals(verificationStatus))
							{
								Logger.log("inside PEP for rgtn :"+rgtn , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
								
								updQry		= new StringBuffer();
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								updQry.append(" UPDATE  TransactionStatusDetails SET	");						
								updQry.append("		statusCode			= '908',	");
								updQry.append("		authorizedBy		= ? ,		");
								updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
								updQry.append("		recordStatus		= 'A' 		");
								updQry.append("	WHERE 								");
								updQry.append("		rgtn				= ?			");

								params.add("-7");
								paramTypes.add(0);
								params.add(rgtn);
								paramTypes.add(0);
								
								paramsList.add(params);
								paramTypesList.add(paramTypes);

								quries.add(updQry.toString());
							}
							else if(("PENDING".equals(verificationStatus) || "SUCCESS".equals(verificationStatus)) && ("U".equals(fircoTrustStatus) || "H".equals(fircoTrustStatus)))
							{
								Logger.log("inside PENDING verificationStatus for rgtn :"+rgtn , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
								
								updQry		= new StringBuffer();
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								updQry.append(" UPDATE  TransactionStatusDetails SET	");						
								updQry.append("		statusCode			= '908',	");
								updQry.append("		authorizedBy		= ? ,		");
								updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
								updQry.append("		recordStatus		= 'A' 		");
								updQry.append("	WHERE 								");
								updQry.append("		rgtn				= ?			");

								params.add("-7");
								paramTypes.add(0);
								params.add(rgtn);
								paramTypes.add(0);
								
								paramsList.add(params);
								paramTypesList.add(paramTypes);

								quries.add(updQry.toString());
							}
							
							insertResult = -1;
									
							try 
							{
								insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
								
								Logger.log("TransactionReconciliation Queries : "+ quries +  ": paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
								
							}
							catch (Throwable t) 
							{
								Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords 2", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
								insertResult = -1;
							}
							
							Logger.log("verificationStatus insertResult :"+insertResult+"for rgtn :"+rgtn , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
						}
					}
					if(((String)txnData.get(x+2)).equals("152") && txnData.get(1).toString().equals("MAPP"))
					{
						Logger.log("Inside Mastercard Condition Status:"+(String)txnData.get(x+2), "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
						
						GroupController grpCntrl 	= new GroupController();
						ArrayList groupServiceData = new ArrayList<>();
						String isMCBTxnEnabled = "N";
						try
						{
							groupServiceData = grpCntrl.getGroupServiceList((String)txnData.get(1));
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getGroupServiceList()  ", "TransactionReconciliation.java","TransactionReconciliation", t, Logger.CRITICAL,(String)txnData.get(1));
						}
								
						if(groupServiceData != null && groupServiceData.size() > 0)
						{
							String[] tempData = (String[])groupServiceData.get(0);
							
							isMCBTxnEnabled = (tempData[41] == null ? "N" : tempData[41]);
						}
						Logger.log("isMCBTxnEnabled:"+isMCBTxnEnabled, "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
						
						try
						{
							transDataList = txnQuriesCntrl.getTransactionDtl((String)txnData.get(1), "", rgtn);
						}
						catch(Throwable t)
						{
							errFlag = true;
							Logger.log("Error in getTransactionDtl for rgtn " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
						}			

						if(transDataList != null && transDataList.size() > 0 && !errFlag)
						{
							String [] transDtlsArray = (String[])transDataList.get(0);
							
							if("Y".equalsIgnoreCase(isMCBTxnEnabled))
							{
								MCBIntegrations mcbIntg = new MCBIntegrations();
								HashMap<String, String> paymentMap = new HashMap<String, String>();
								HashMap<String, String> actBalanceMap = new HashMap<String, String>();
								ArrayList paymentList = new ArrayList();						
								
								boolean isActBalanceAvailable = false;
								
								String recvAddress = "", recvCity = "", recvCntCode = "", recvPostalCode = "", recvCountrySubdivision = "",
										recvBankName = "", recvAcctNumber = "", paymentAmount = "", paymentCurrency = "", paymentOrignCountry = "", senderCurrency = "",
										senderFirstName = "", senderMiddleName = "", senderLastName = "",senderDOB = "", senderAddress = "", senderCity = "", senderCountry = "",
										senderPostalCode = "", senderNationality = "", senderAcctNumber = "", purposeOfPayment = "", trnasactionRefNo = "",
										senderActURI = "",recvCountryCode = "",recvCurrencyCode = "", senderCurrencyCode = "",
										recvActURI = "", organizationName = "", recvFirstName ="", recvLastName ="",recvMobileNo = "",
										actCode = "", mcbActBalStatus = "", senderSwiftCode ="",ifscCode = "",routingNumber = "",senderMobileNo = "", 
										mcbAvailBalanceAmount = "", senderMobileCountryCode = "", senderIsoCountryCode = "",recvMobileCountryCode  = "", recvIsoCountryCode = "",
										statusTo = "";
								String govtIdURI = "",govtIdNumber = "", govtIdIssueDate = "", govtIdExpiryDate = "";
								
								
								try
								{		
										
									ArrayList reqData = new ArrayList();
									RGUserController usrCntrl = new RGUserController();
									EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
									
									Logger.log("GroupId:"+(String)txnData.get(1)+" UserId:"+(String)txnData.get(x+4), "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
									
									try
									{
										reqData  = usrCntrl.getSenderDetails((String)txnData.get(1),"",(String)txnData.get(x+4));
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in getSenderCIFDetails  ", "TransactionReconciliation.java","TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
									}
									
									Logger.log("reqData:"+reqData.size(), "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
									
									if(reqData != null && reqData.size() > 0)
									{
										String [] temp1	= (String [])reqData.get(0);
									
										//=====Recv Details=======
										recvAddress 			= (transDtlsArray[14] == null) ? ""  : transDtlsArray[14];
										recvCity 				= (transDtlsArray[69] == null) ? ""  : transDtlsArray[69];
										recvPostalCode 			= (transDtlsArray[70] == null) ? ""  : transDtlsArray[70];
										recvCountryCode			= (transDtlsArray[24] == null) ? ""  : transDtlsArray[24];//Recv Country Code
										recvCurrencyCode		= (transDtlsArray[25] == null) ? ""  : transDtlsArray[25];
										recvCountrySubdivision 	= (transDtlsArray[68] == null) ? ""  : transDtlsArray[68];
										recvBankName 			= (transDtlsArray[20] == null) ? ""  : transDtlsArray[20];
										recvAcctNumber 			= (transDtlsArray[18] == null) ? ""  : transDtlsArray[18];
										paymentAmount 			= (transDtlsArray[7] == null) ? ""  : transDtlsArray[7];//sendAmount
										paymentCurrency 		= (transDtlsArray[25] == null) ? ""  : transDtlsArray[25];//recvCurrency
										senderCurrencyCode 		= (transDtlsArray[6] == null) ? ""  : transDtlsArray[6];//sendCurrencyCode
										senderAcctNumber 		= (transDtlsArray[45] == null) ? ""  : transDtlsArray[45];//senderActNo
										purposeOfPayment 		= (transDtlsArray[90] == null) ? ""  : transDtlsArray[90];//purposeOfPayment
										trnasactionRefNo 		= (transDtlsArray[35] == null) ? ""  : transDtlsArray[35];
										senderSwiftCode			= (transDtlsArray[48] == null) ? ""  : transDtlsArray[48];
										recvFirstName			= (transDtlsArray[11] == null) ? ""  : transDtlsArray[11];
										recvLastName			= (transDtlsArray[13] == null) ? ""  : transDtlsArray[13];
										recvMobileNo			= (transDtlsArray[15] == null) ? ""  : transDtlsArray[15];
										ifscCode				= (transDtlsArray[73] == null) ? ""  : transDtlsArray[73];
										routingNumber			= (transDtlsArray[136] == null) ? ""  : transDtlsArray[136];
										
										recvAcctNumber			= encDec.decryptD(recvAcctNumber);
										recvFirstName			= encDec.decryptD(recvFirstName);
										recvLastName			= encDec.decryptD(recvLastName);
										recvAddress				= encDec.decryptD(recvAddress);
										
										//=======Sender Details=======
										senderFirstName 		= (temp1[0] == null) ? ""  : temp1[0];
										senderMiddleName 		= (temp1[1] == null) ? ""  : temp1[1];
										senderLastName 			= (temp1[2] == null) ? ""  : temp1[2];
										senderDOB 				= (temp1[4] == null) ? ""  : temp1[4];
										senderAddress	 		= (temp1[8] == null) ? ""  : temp1[8];
										senderCity 				= (temp1[9] == null) ? ""  : temp1[9];
										senderCountry 			= (temp1[12] == null) ? ""  : temp1[12];//senderCountryCode
										senderPostalCode 		= (temp1[11] == null) ? ""  : temp1[11];
										//senderNationality 		= (temp1[12] == null) ? ""  : temp1[12];//senderCountryCode
										senderMobileNo 			= (temp1[7] == null) ? ""  : temp1[7];
										
										//get sender ISO Country Code
										com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
										ArrayList countryDtls = new ArrayList();
										try
										{
											countryDtls = countryCnt.getCountryDetails(senderCountry,(String)txnData.get(1));
										}
										catch(Throwable t)
										{	
											Logger.log( "getCountryDetails()", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL, (String)txnData.get(1));
										}
										if(countryDtls != null && countryDtls.size() > 0)
										{
											String [] temp	= (String [])countryDtls.get(0);
											senderMobileCountryCode		= temp[3];
											senderIsoCountryCode		= temp[2];						
										}
										
										//get Receiver ISO Country Code					
										
										try
										{
											countryDtls = countryCnt.getCountryDetails(recvCountryCode,(String)txnData.get(1));
										}
										catch(Throwable t)
										{	
											Logger.log( "getCountryDetails()", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL, (String)txnData.get(1));
										}
										if(countryDtls != null && countryDtls.size() > 0)
										{
											String [] temp	= (String [])countryDtls.get(0);
											recvMobileCountryCode	= temp[3];	
											recvIsoCountryCode		= temp[2];
										}
										if(senderMobileNo.contains("-"))
										{
											String senderPhone = senderMobileNo.replaceAll("[\\s\\-()]", "");
											senderActURI = "tel:+"+senderPhone;
										}
										else
										{
											senderActURI = "tel:+"+senderMobileCountryCode+senderMobileNo;
										}
										
										ArrayList recipientActList = new ArrayList();
										recipientActList.add(recvAcctNumber);
										recipientActList.add(recvCurrencyCode);
										recipientActList.add(senderSwiftCode);
										recipientActList.add(recvCountryCode);
										recipientActList.add(routingNumber);
										recipientActList.add(ifscCode);
										recipientActList.add(recvFirstName);
										recipientActList.add(recvLastName);
										recipientActList.add(recvMobileCountryCode);
										recipientActList.add(recvMobileNo);
										
										MCBIntegrations intg = new MCBIntegrations();
										
										recvActURI = intg.generateRecipientAccountURI((String)txnData.get(1),"P2P","BANKACCOUNT", recipientActList);
																				
										paymentList.add((String)txnData.get(1));//groupId //0
										paymentList.add((String)txnData.get(x+4));//userId //1
										paymentList.add(rgtn);//rgtn //2
										paymentList.add("P2P");//paymentType //3
										paymentList.add("BANKACCOUNT");//serviceType //4
										paymentList.add("");//organizationName //5
										paymentList.add(trnasactionRefNo);//transactionReference //6	
										paymentList.add(purposeOfPayment);//purposeOfPayment //7
										paymentList.add(senderActURI);//senderAccountURI //8
										paymentList.add(senderAcctNumber);//senderAcctNumber //9					
										paymentList.add(recvBankName);//receivingBankName //10
										paymentList.add(senderFirstName);//senderFirstName //11
										paymentList.add(senderMiddleName);//senderMiddleName //12
										paymentList.add(senderLastName);//senderLastName //13
										paymentList.add(senderDOB);//dateOfBirth //14
										paymentList.add(senderIsoCountryCode);//senderNationality  //15
										paymentList.add(senderAddress);//senderAddressLine1  //16
										paymentList.add(senderCity);//senderCity //17
										paymentList.add(senderCountry);//senderCountry  //18
										paymentList.add(senderPostalCode);//senderPostalCode  //19
										paymentList.add(recvActURI);//receiverAccountURI //20
										paymentList.add(recvAddress);//recvAddressLine1  //21
										paymentList.add(recvCity);//recvCity //22
										paymentList.add(recvCountrySubdivision);//recvCountrySubdivision //23
										paymentList.add(recvCountryCode);//recvCountry //24
										paymentList.add(recvPostalCode);//recvPostalCode //25
										paymentList.add(paymentAmount);//paymentAmount  //26
										paymentList.add(paymentCurrency);//paymentCurrency //27
										paymentList.add(paymentOrignCountry);//paymentOrignCountry //28					
										paymentList.add(senderCurrencyCode);//senderCurrencyCode //29
										paymentList.add(recvCurrencyCode);//recvCurrencyCode //30
										paymentList.add(recvIsoCountryCode);//recvIsoCountryCode //31					
										
										String destinationServiceTag = intg.generateDestinationServiceTag((String)txnData.get(1),"P2P","BANKACCOUNT",recvIsoCountryCode);
										
										if(govtIdNumber != null && !"".equals(govtIdNumber) &&  govtIdIssueDate != null && govtIdExpiryDate != null &&  senderIsoCountryCode != null)
										{
											govtIdURI = intg.generateGovtIdURI((String)txnData.get(1),"P2P","BANKACCOUNT",recvCurrencyCode,"", "", "", senderIsoCountryCode);
										}
										paymentList.add(govtIdURI);//govtIdURI //32
										paymentList.add(destinationServiceTag);//destinationServiceTag //33
										paymentList.add(recvFirstName);//recvFirstName //34
										paymentList.add(recvLastName);//recvLastName //35										
									}
									
									if(paymentList != null)
									{
										try 
										{
											actBalanceMap = mcbIntg.BalanceCheckByAccountId(paymentList);
											Logger.log("Response from Mastercard Balanace Check API:"+actBalanceMap.size()+" actBalanceMap:"+actBalanceMap, "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
											
											if(actBalanceMap != null)
											{
												mcbActBalStatus = (String)actBalanceMap.get("status");
												mcbAvailBalanceAmount = (String)actBalanceMap.get("availBalance");
												
												if(Float.parseFloat(mcbAvailBalanceAmount) > 0)
												{
													isActBalanceAvailable = true;
												}
												Logger.log("mcbActBalStatus:"+mcbActBalStatus+":mcbAvailBalanceAmount:"+mcbAvailBalanceAmount+":isActBalanceAvailable:"+isActBalanceAvailable, "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
											}
										}
										catch(Throwable t)
										{	
											Logger.log( "Error while calling MasterCard BalanceCheckByAccountId()  ", "TransactionReconciliation.java","TransactionReconciliation", t, Logger.CRITICAL,(String)txnData.get(1));
										}
										if(isActBalanceAvailable)
										{
											paymentMap = mcbIntg.PaymentApi(paymentList);
											Logger.log("Response from Mastercard Payment API:"+paymentMap.size()+" paymentMap:"+paymentMap, "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
											
											if(paymentMap != null)
											{
												String mcbActCode = (String)paymentMap.get("actCode");
												Logger.log("mcbActCode:"+mcbActCode, "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
												
												if("200".equals(mcbActCode))
												{
													statusTo = "203";
												}
												else
												{
													statusTo = "204";
												}
												Logger.log("Final Status Code inside MCB  Payment API:"+statusTo, "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);													
											}
											
											if(("203".equals(statusTo) || "204".equals(statusTo) ) && "MAPP".equals((String)txnData.get(1)))
											{
												int updateResult = 0;
												updQry		= new StringBuffer();
												params		= new ArrayList<Object>();
												paramTypes	= new ArrayList<Integer>();
				
												updQry.append(" UPDATE  TransactionStatusDetails SET	");						
												updQry.append("		statusCode			= ?,	");
												updQry.append("		authorizedBy		= ? ,		");
												updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
												updQry.append("		recordStatus		= 'A' 		");
												updQry.append("	WHERE 								");
												updQry.append("		rgtn				= ?			");
												
												params.add(statusTo);
												paramTypes.add(0);
												params.add("-7");
												paramTypes.add(0);
												params.add(rgtn);
												paramTypes.add(0);
												
												updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(1));
												Logger.log("Mastercard updateResult : " + updateResult  + "\n updQry : "+ updQry +  "  \n  params : "  + params +"\n paramTypes:"+paramTypes, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
											}
										}
									}									
								}
								catch(Throwable t)
								{	
									Logger.log( "Error while calling MasterCard PaymentApi()  ", "TransactionReconciliation.java","TransactionReconciliation", t, Logger.CRITICAL,(String)txnData.get(1));
								}
							}
							else
							{
								Logger.log( "isMCBTxnEnabled is false  ", "TransactionReconciliation.java","TransactionReconciliation", null, Logger.INFO,(String)txnData.get(1));
							}
						}
						else
						{
							Logger.log("No Transaction data found", "TransactionReconciliation.jsp", "TransactionReconciliation", null, Logger.INFO);
						}
					}
				}
			}
		}
		catch(Throwable t)
		{
			errFlag = true;
			Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry            = null;
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}

		return insertResult;
	}


	public ArrayList getTxnReconCheckerRecordsExcel(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String groupId = (String)txnInfo.get(0);
		
		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");//21	
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");	
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", ");
		query.append(" 		b.payAmount,						");
		
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");
		
		if(((String)txnInfo.get(3)).equals("IBTR"))
		{
			query.append("	f.bankName,		");
			query.append("	f.accountNo,	");
		}
		else if(((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	f.bankName,		");
			query.append("	f.accountNo,	");
		}
		else if(((String)txnInfo.get(3)).equals("WIRE"))
		{
			query.append("	f.bankName,		");
			query.append("	f.bankBranch,	");
		}	
		else
		{
			query.append("	'' bankName,	"); //37
			query.append("	'' bankBranch,	"); //38
		}
		
		query.append("	g.coverRate,	");	//39
		query.append("	g.ticketNo,		");	//40
		query.append("	a.programCode,		"); //41
		query.append("	a.txnRefNo,			"); //42
		query.append("	a.spreadflatPercFlag	"); //43
								
		query.append(" FROM 									");		
		query.append(" 		Transactions a 					");
		query.append(" 		LEFT OUTER JOIN TransactionDealRate g ON g.rgtn=a.rgtn	");
		query.append("		LEFT OUTER JOIN TransactionStatusDetails b ON a.rgtn =b.rgtn, ");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		if(((String)txnInfo.get(3)).equals("IBTR"))
		{
			query.append("	,TxnCipDtls f	");			
		}
		else if(((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	,TxnCipDtls f	");			
		}
		else if(((String)txnInfo.get(3)).equals("WIRE"))
		{
			query.append("	,TxnCipDtls f	");
		}
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		if(((String)txnInfo.get(3)).equals("IBTR") || ((String)txnInfo.get(3)).equals("WIRE") || ((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	AND a.rgtn = f.rgtn					");			
		}
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.statusCode		= ? 			");
		query.append(" AND	b.recordStatus		= 'A'			");
		query.append(" AND	a.sendGroupId		= ?				"); 
		
		if(((String)txnInfo.get(1)).equals("Eurozone"))
		{
			String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
			query.append(" AND	a.sendCountryCode IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
		}
		else
		{	
			query.append(" AND	a.sendCountryCode	= ?				");
		}
		
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");

		if(	!((String)txnInfo.get(9)).equals("") && !((String)txnInfo.get(10)).equals(""))
		{
			query.append(" AND b.amtArrivedDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "");
		}
		
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		if(!(((String)txnInfo.get(1)).equals("Eurozone")))
		{	
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
		}
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);

		if(	!((String)txnInfo.get(9)).equals("") && !((String)txnInfo.get(10)).equals(""))
		{
			params.add((String)txnInfo.get(9));
			paramTypes.add(0);
			params.add((String)txnInfo.get(10));
			paramTypes.add(0);
		}
		

		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnReconCheckerRecordsExcel", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}

	
	public ArrayList getTransactionMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId =  (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		c.firstName,						");//5
		query.append("		c.middleName,						");
		query.append("		c.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		d.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");
		query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //24
		query.append(" 	'0' amount,			 					");		//25
		query.append(" 		g.subStatusCode, 					");//26
		query.append(" 		g.description,	 					");
		query.append(" 		a.txnRefNo	 						");//28
		query.append(" 	FROM				 					");		
		query.append(" 		Transactions a,	 					");
		query.append(" 		TransactionStatusDetails b LEFT JOIN SubStatus g ON b.subStatusCode = g.subStatusCode,");
		query.append(" 		Sender c,	 						");
		query.append(" 		Status d	 						");
		query.append(" 	WHERE				 					");		
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = c.groupId			");
		query.append(" AND	a.sendUserId = c.userId				");
		//query.append(" AND	a.sendLoginId  = c.loginId			");
		query.append(" AND	b.statusCode = d.statusCode			");
		query.append(" AND	a.rgtn IN							");
		query.append(" (SELECT a.rgtn 		 					");						
		query.append(" FROM 									");
		query.append(" 		Transactions a,	 					");
		query.append(" 		TransactionStatusDetails b	 		");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");		
		query.append(" AND	b.statusCode = ?					");
		//query.append(" AND	b.recordStatus = 'A'				");		
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.bookingDate <= " + rgUtil.convertDateFormat("CONVERT(datetime," + rgUtil.convertDateFormat("CONVERT(VARCHAR(11), GETDATE(), 106)",groupId) + " + ' ' + ?,113)",groupId) + ""); 
		query.append(" )										");
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(8));
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTxnReconMakerPullRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)txnInfo.get(7);
		String groupId  = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId ) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId ) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		

		query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR, c.authorizedDate, 106) ",groupId ) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), c.authorizedDate, 114)",groupId ) + ", "); //24
		query.append(" 	c.amount,	 						");		//25
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");
		query.append(" 		c.status,							"); //37
				
		query.append(" 		a.programCode,		 				");	//38
		query.append(" 		a.txnRefNo,		 					");	//39
		query.append(" 		g.loginId			 				");	//40
	
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");
		query.append(" 		LEFT JOIN UserMaster g on a.sendUserId = g.userId	");
		query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate, status FROM TxnAmtCollectionStatusDetails WHERE status in ("+ (String)txnInfo.get(9) +")) c ON a.rgtn =c.rgtn   ");
		query.append(" 		, TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");

		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 201 OR b.statusCode  = 301 OR b.statusCode  = 302 OR b.statusCode  = 401)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.bookingDate <= " + rgUtil.convertDateFormat("CONVERT(datetime," + rgUtil.convertDateFormat("CONVERT(VARCHAR(11), GETDATE(), 106) ",groupId ) + "+ ' ' + ?,113)",groupId ) + " "); 

		if(!fileNumber.equals(""))
		{
			query.append(" AND a.rgtn IN								"); 
			query.append(" 		(SELECT 								"); 
			query.append("			transferNo 							"); 
			query.append(" 		FROM 									"); 
			query.append(" 			TransferFileGenerationDetails a, 	");  
			query.append(" 			TransferFileGeneration b 			"); 
			query.append(" 		WHERE  									"); 
			query.append("			a.srNo = b.srNo 					"); 
			query.append(" 		AND b.groupId		= ? 				"); 
			query.append(" 		AND b.countryCode	= ? 				"); 
			query.append("		AND b.currencyCode	= ? 				"); 
			query.append(" 		AND b.fileNumber	= ? 				"); 
			query.append(" 		AND b.fileType		= 'T')				"); 
		}

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(8));
		paramTypes.add(0);
		
		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTxnReconMakerRecordsExcel(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)txnInfo.get(7);
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId ) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId ) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		

		if(((String)txnInfo.get(6)).equals("152"))
		{
			query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR, c.authorizedDate, 106) ",groupId ) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), c.authorizedDate, 114)",groupId ) + ", "); //24
			query.append(" 	c.amount,	 						");		//25
			query.append(" 		b.amtCalculated,	 				"); //26
			query.append(" 		b.payAmount,	 					");
			query.append(" 		a.conversionRate,	 				");
			query.append(" 		a.groupTxnSpread,	 				");
			query.append(" 		a.rgTxnSpread,	 					"); //30
			query.append(" 		a.merchTxnSpread,	 				");
			query.append(" 		a.totalspread,	 					");
			query.append(" 		b.conversionRateApplied,	 		");
			query.append(" 		b.serviceTaxAmt,	 				");
			query.append(" 		b.eduCessTaxAmt,	 				"); //35
			query.append(" 		b.highEduCessTaxAmt, 				");
		}
		else
		{
			query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId ) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId ) + ", "); //24
			query.append(" 	'0' amount,		 					");		//25
			query.append(" 		b.amtCalculated,	 				"); //26
			query.append(" 		b.payAmount,	 					");
			query.append(" 		b.conversionRate,	 				");
			query.append(" 		b.groupTxnSpread,	 				");
			query.append(" 		b.rgTxnSpread,	 					"); //30
			query.append(" 		b.merchTxnSpread,	 				");
			query.append(" 		b.totalspread,	 					");
			query.append(" 		b.conversionRateApplied,	 		");
			query.append(" 		b.serviceTaxAmt,	 				");
			query.append(" 		b.eduCessTaxAmt,	 				"); //35
			query.append(" 		b.highEduCessTaxAmt, 				");
		}
		
		query.append(" 		a.programCode,		 					");	//37
		query.append(" 		f.conversionRate,	 					");	//38
		query.append(" 		f.groupTxnSpread,	 					");	//39
		query.append(" 		f.rgTxnSpread,	 						");	//40
		query.append(" 		f.totalspread,	 						");	//41
		query.append(" 		a.txnRefNo,		 						");	//42
		query.append(" 		a.spreadflatPercFlag					");	//43
	
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");

		if(((String)txnInfo.get(6)).equals("152"))
		{		
			query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate FROM TxnAmtCollectionStatusDetails WHERE status in ('A','P')) c ON a.rgtn = c.rgtn		");
		}

		query.append(" 		, TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		GroupCurrencyRate f					");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");

		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 152 OR b.statusCode  = 201 OR b.statusCode  = 301 OR b.statusCode  = 401)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				");

		if(((String)txnInfo.get(1)).equals("Eurozone"))
		{
				String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
				query.append(" AND	a.sendCountryCode IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
		}
		else
		{	
				query.append(" AND	a.sendCountryCode	= ?				");
		}
		
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.bookingDate <= " + rgUtil.convertDateFormat("CONVERT(datetime," + rgUtil.convertDateFormat("CONVERT(VARCHAR(11), GETDATE(), 106)",groupId ) + " + ' ' + ?,113)",groupId ) + " "); 

		query.append(" AND	a.sendAmount 										");
		query.append("		BETWEEN rangeFrom AND rangeTo						");
		query.append(" AND	f.groupId				= a.sendGroupId				");
		query.append(" AND	f.recordStatus			= 'A'						");
		query.append(" AND	f.sendCountryCode		= a.sendCountryCode			");
		query.append(" AND	f.sendCurrencyCode		= a.sendCurrencyCode		");	
		query.append(" AND	f.recvCountryCode		= a.recvCountryCode			");
		query.append(" AND	f.recvCurrencyCode		= a.recvCurrencyCode		");
		query.append(" AND	f.sendModeCode			= a.sendModeCode			");
		query.append(" AND	f.programCode			= a.programCode 			");
		query.append(" AND	f.roleId				= a.sendRoleId 				");
		
		if(!fileNumber.equals(""))
		{
			query.append(" AND a.rgtn IN								"); 
			query.append(" 		(SELECT 								"); 
			query.append("			transferNo 							"); 
			query.append(" 		FROM 									"); 
			query.append(" 			TransferFileGenerationDetails a, 	");  
			query.append(" 			TransferFileGeneration b 			"); 
			query.append(" 		WHERE  									"); 
			query.append("			a.srNo = b.srNo 					"); 
			query.append(" 		AND b.groupId		= ? 				"); 
			query.append(" 		AND b.countryCode	= ? 				"); 
			query.append("		AND b.currencyCode	= ? 				"); 
			query.append(" 		AND b.fileNumber	= ? 				"); 
			query.append(" 		AND b.fileType		= 'T')				"); 
		}

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);

		if(!(((String)txnInfo.get(1)).equals("Eurozone")))
		{	
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
		}
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(8));
		paramTypes.add(0);
		
		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		try
		{
			//Logger.log("getTxnReconMakerRecordsExcel"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnReconMakerRecordsExcel", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}

	public int updateRiskDecisionRecords(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = null;
		StringBuffer insQry		                     = null;		
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		try
		{	
			for(int x= 3; x < txnData.size(); x = x+6)
			{
			//	if(((String)txnData.get(x+4)).equals("A"))
			//	{	
					insQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					insQry.append(" INSERT INTO TransactionRiskDecision	"); 
					insQry.append("    (groupId,						"); 
					insQry.append("    userId,							"); 
					insQry.append("    loginId,							"); 
					insQry.append("    rgtn,							"); 
					insQry.append("    recordStatus,					"); 
					insQry.append("    statusCode,						"); 
					insQry.append("    comments,						"); 
					insQry.append("    updatedBy,						"); 
					insQry.append("    updatedDate,						"); 
					insQry.append("    subStatusCode)					"); 
					insQry.append(" VALUES								"); 
					insQry.append("    (								"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	" + currentdatetime + ",						"); 
					insQry.append(" 	?								"); 
					insQry.append("    )								"); 

					params.add((String)txnData.get(1));//groupId
					paramTypes.add(0);
					params.add((String)txnData.get(x+1));//userId
					paramTypes.add(0);
					params.add((String)txnData.get(x+1));//loginId
					paramTypes.add(0);
					params.add((String)txnData.get(x));//rgtn
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));//recordStatus
					paramTypes.add(0);
					params.add((String)txnData.get(2));//statusCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));//comments
					paramTypes.add(0);
					params.add((String)txnData.get(0));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));//subStatus
					paramTypes.add(0);

					quries.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);

			/*	}
				else
				{  */
					
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					updQry.append("	UPDATE TransactionStatusDetails SET	"); 
					updQry.append("		subStatusCode = ?,			"); 
					updQry.append("		updatedBy = ?,				"); 
					updQry.append("		updatedDate	= " + currentdatetime + "		"); 
					updQry.append("	WHERE 							");				
					updQry.append("		rgtn = ?					");			
					updQry.append("	AND	statusCode = 151			"); 
					updQry.append("	AND	recordStatus = 'A'			"); 

					params.add((String)txnData.get(x+5));//subStatus
					paramTypes.add(0);
					params.add((String)txnData.get(0));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(x));//rgtn
					paramTypes.add(0);
					
					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
			//	}									
				
			}
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in inner catch updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;			
		}
		return insertResult;
	}


	public int updateTxnCloseMaker(ArrayList  txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = null;
		StringBuffer insQry		                     = null;		
		int insertResult		                     = -1;
		
		String groupId = "";
		if(txnData.size() > 0)
		{
			int index = txnData.size()-1;
			groupId = (String)txnData.get(index);
		}
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			for(int x=1; x < txnData.size()-1; x = x+5)
			{
				if(((String)txnData.get(x+1)).equals("A"))
				{
					insQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					insQry.append(" INSERT INTO  TransactionStatusDetails	");
					insQry.append("		(rgtn,							");
					insQry.append("		recordStatus,					");
					insQry.append("		statusCode,						");
					insQry.append("		subStatusCode,					");
					insQry.append("		amtArrived,						");
					insQry.append("		amtArrivedDate,					");
					insQry.append("		amtCalculated,					");
					insQry.append("		payAmount,						");
					insQry.append("		payDate,						");
					insQry.append("		conversionRate,					");
					insQry.append("		groupTxnSpread,					");
					insQry.append("		rgTxnSpread,					");
					insQry.append("		merchTxnSpread,					");
					insQry.append("		totalspread,					");
					insQry.append("		spreadFlatPercFlag,				");
					insQry.append("		conversionRateApplied,			");
					
					insQry.append("		txnSpread1,						");
					insQry.append("		txnSpread2,						");
					
					insQry.append("		serviceTaxAmt,					");
					insQry.append("		eduCessTaxAmt,					");
					insQry.append("		highEduCessTaxAmt,				");
					insQry.append("		mandateType,					");
					insQry.append("		statusRemarks,					");
					insQry.append("		updatedBy,						");
					insQry.append("		updatedDate,					");
					insQry.append("		authorizedBy,					");
					insQry.append("		authorizedDate)					");
					insQry.append("		SELECT 							");
					insQry.append("			  rgtn, 					");
					insQry.append("		      'U',						");
					insQry.append("		      ? ,						"); //statusCode
					insQry.append("		      ?,						"); //subStatusCode
					insQry.append("		      amtArrived,				");
					insQry.append("		      amtArrivedDate,			");
					insQry.append("		      amtCalculated,			");
					insQry.append("		      payAmount,				");
					insQry.append("		      payDate,					");
					insQry.append("		      conversionRate,			");
					insQry.append("		      groupTxnSpread,			");
					insQry.append("		      rgTxnSpread,				");
					insQry.append("		      merchTxnSpread,			");
					insQry.append("		      totalspread,				");
					insQry.append("		      spreadflatPercFlag,		");
					insQry.append("		      conversionRateApplied,	");
					
					insQry.append("			  txnSpread1,				");
					insQry.append("			  txnSpread2,				");
					
					insQry.append("		      serviceTaxAmt,			");
					insQry.append("		      eduCessTaxAmt,			");
					insQry.append("		      highEduCessTaxAmt,		");
					insQry.append("		      mandateType,				");
					insQry.append("		      ? ,						"); //statusRemarks
					insQry.append("		      ? ,						"); //updatedBy
					insQry.append("		      " + currentdatetime + ",				");	
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  TransactionStatusDetails	");
					insQry.append("		WHERE							");		
					insQry.append("			  rgtn			= ?			");
					insQry.append("		AND	  recordStatus	= 'A'		");



					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);

					quries.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
				}
				else
				{
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,			");
					updQry.append("		subStatusCode		= ? ,			");
					updQry.append("		statusRemarks		= ? ,			");
					updQry.append("		updatedBy			= ? ,			");
					updQry.append("		updatedDate			= " + currentdatetime + "		");	
					updQry.append("	WHERE 									");
					updQry.append("		rgtn				= ?				");
					updQry.append("	AND	  recordStatus		= 'U'			");

					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);	
					
					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
			}
			
			//Logger.log("updateTxnCloseMaker"+query + " \n params : " +params , "TransactionReconciliation.java", "updateTxnCloseMaker", null, Logger.INFO);

			insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnCloseMaker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;		
		}
		return insertResult;
	}
	
	public ArrayList getTxnReconMakerRecordsExcelPull(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)txnInfo.get(7);
	//	String returnStatus				= (String)txnInfo.get(8);
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		

		if(((String)txnInfo.get(6)).equals("122"))
		{
			query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR, c.authorizedDate, 106) ",groupId) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), c.authorizedDate, 114)",groupId) + ", "); //24
			query.append(" 	c.amount,	 						");		//25
			query.append(" 		b.amtCalculated,	 				"); //26
			query.append(" 		b.payAmount,	 					");
			query.append(" 		a.conversionRate,	 				");
			query.append(" 		a.groupTxnSpread,	 				");
			query.append(" 		a.rgTxnSpread,	 					"); //30
			query.append(" 		a.merchTxnSpread,	 				");
			query.append(" 		a.totalspread,	 					");
			query.append(" 		b.conversionRateApplied,	 		");
			query.append(" 		b.serviceTaxAmt,	 				");
			query.append(" 		b.eduCessTaxAmt,	 				"); //35
			query.append(" 		b.highEduCessTaxAmt, 				");
		}
		else
		{
			query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //24
			query.append(" 	'0' amount,		 					");		//25
			query.append(" 		b.amtCalculated,	 				"); //26
			query.append(" 		b.payAmount,	 					");
			query.append(" 		b.conversionRate,	 				");
			query.append(" 		b.groupTxnSpread,	 				");
			query.append(" 		b.rgTxnSpread,	 					"); //30
			query.append(" 		b.merchTxnSpread,	 				");
			query.append(" 		b.totalspread,	 					");
			query.append(" 		b.conversionRateApplied,	 		");
			query.append(" 		b.serviceTaxAmt,	 				");
			query.append(" 		b.eduCessTaxAmt,	 				"); //35
			query.append(" 		b.highEduCessTaxAmt, 				");
		}
		
		query.append(" 		a.programCode,		 					");	//37
		query.append(" 		f.conversionRate,	 					");	//38
		query.append(" 		f.groupTxnSpread,	 					");	//39
		query.append(" 		f.rgTxnSpread,	 						");	//40
		query.append(" 		f.totalspread,	 						");	//41
		query.append(" 		c.status,	 							");	//42
		query.append("		a.groupTxnFee,							");//43
		query.append("		a.custTxnFee,							");//44
		query.append("		a.txnRefNo								");//45
	
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");

		if(((String)txnInfo.get(6)).equals("122") )
		{		
			query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate,status FROM TxnAmtCollectionStatusDetails WHERE status in ("+ (String)txnInfo.get(8) +")) c ON a.rgtn = c.rgtn		");
		}

		query.append(" 		, TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		GroupCurrencyRate f					");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");

		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 122 OR b.statusCode  = 201 OR b.statusCode  = 301 OR b.statusCode  = 401)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.sendAmount 										");
		query.append("		BETWEEN rangeFrom AND rangeTo						");
		query.append(" AND	f.groupId				= a.sendGroupId				");
		query.append(" AND	f.recordStatus			= 'A'						");
		query.append(" AND	f.sendCountryCode		= a.sendCountryCode			");
		query.append(" AND	f.sendCurrencyCode		= a.sendCurrencyCode		");	
		query.append(" AND	f.recvCountryCode		= a.recvCountryCode			");
		query.append(" AND	f.recvCurrencyCode		= a.recvCurrencyCode		");
		query.append(" AND	f.sendModeCode			= a.sendModeCode			");
		query.append(" AND	f.programCode			= a.programCode 			");
		query.append(" AND	f.roleId				= a.sendRoleId 				");
		
		if(!fileNumber.equals(""))
		{
			query.append(" AND a.rgtn IN								"); 
			query.append(" 		(SELECT 								"); 
			query.append("			transferNo 							"); 
			query.append(" 		FROM 									"); 
			query.append(" 			TransferFileGenerationDetails a, 	"); 
			query.append(" 			TransferFileGeneration b 			"); 
			query.append(" 		WHERE  									"); 
			query.append("			a.srNo = b.srNo 					"); 
			query.append(" 		AND b.groupId		= ? 				"); 
			query.append(" 		AND b.countryCode	= ? 				"); 
			query.append("		AND b.currencyCode	= ? 				"); 
			query.append(" 		AND b.fileNumber	= ? 				"); 
			query.append(" 		AND b.fileType		= 'T')				"); 
		}

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		
		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		try
		{
			//Logger.log("getTxnReconMakerRecordsExcel"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnReconMakerRecordsExcelPull", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}

	public ArrayList getTxnReconCheckerRecordsExcelPull(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String fileNumber 				= (String)txnInfo.get(7);
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");//21	
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");	
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", ");
		query.append(" 		b.payAmount,						");
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");
		query.append("		h.bankName,							"); //37
		query.append("		h.accountNo,						"); //38
		query.append("		g.coverRate,						");	//39
		query.append("		g.ticketNo,							");	//40
		query.append("		a.programCode,						"); //41
		query.append(" 		c.status,	 						");	//42
		query.append("		a.groupTxnFee,						");//43
		query.append("		a.custTxnFee,						");//44
		query.append("		a.txnRefNo,							");//45
		query.append(" 		j.loginId			 				");	//46
		query.append(" FROM 									");		
		query.append(" 		Transactions a 						");
		query.append(" 	 		LEFT JOIN UserMaster j on a.sendUserId = j.userId		");
		query.append(" 	 		LEFT JOIN (SELECT rgtn, amount, authorizedDate,status FROM TxnAmtCollectionStatusDetails WHERE status in ("+ (String)txnInfo.get(8) +")) c ON a.rgtn = c.rgtn		");
		query.append(" 		LEFT OUTER JOIN TransactionDealRate g ON g.rgtn=a.rgtn	");
		query.append("		LEFT OUTER JOIN TransactionStatusDetails b ON a.rgtn =b.rgtn, ");
		query.append(" 		Sender d,							");
		query.append(" 		Status e ,							");
		query.append(" 		TxnAchDtls h						");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.statusCode		= ? 			");
		query.append(" AND	b.recordStatus		= 'A'			");
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		query.append("	AND	a.rgtn = h.rgtn						");		 

		if(!fileNumber.equals(""))
		{
			query.append(" AND a.rgtn IN								"); 
			query.append(" 		(SELECT 								"); 
			query.append("			transferNo 							"); 
			query.append(" 		FROM 									"); 
			query.append(" 			TransferFileGenerationDetails a, 	");  
			query.append(" 			TransferFileGeneration b 			"); 
			query.append(" 		WHERE  									"); 
			query.append("			a.srNo = b.srNo 					"); 
			query.append(" 		AND b.groupId		= ? 				"); 
			query.append(" 		AND b.countryCode	= ? 				"); 
			query.append("		AND b.currencyCode	= ? 				"); 
			query.append(" 		AND b.fileNumber	= ? 				"); 
			query.append(" 		AND b.fileType		= 'T')				"); 
		}
		

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);

		

		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		

		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnReconCheckerRecordsExcelPull", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}
	
	public int updateTransactionCancelStatus(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList rgtnStatus                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		String statusCode = "", subStatusCode = "", limitApplicableFlag = "P", toStatusCode = "301", dealRefundStatusCode = "",groupId="";
		groupId = txnData.get(0) == null ? "" : (String)txnData.get(0);
		statusCode 	= txnData.get(20) == null ? "" : (String)txnData.get(20);
		subStatusCode = txnData.get(21) == null ? "" : (String)txnData.get(21);
		
		//301 normal close reset all limits
		//303 compliance/risk close do not reset limits
		
		if(txnData.size() > 28)
			toStatusCode = txnData.get(28) == null ? "301" : (String)txnData.get(28);
		else
			toStatusCode = "301";
		
		GroupRiskLimit grl = new GroupRiskLimit();
		limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(0));
		
		Logger.log("inside updateTransactionCancelStatus txnData :"+txnData+":", "updateTransactionCancelStatus.jsp", "updateTransactionCancelStatus", null, Logger.INFO, (String)txnData.get(0));
		
		boolean refundFlag = false;
		String ACTIVE_WISE = EnvProperties.getPropertyValue("ACTIVE_WISE") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_WISE");
		
		if(!"ICA".equals((String)txnData.get(0)) && !"BT".equals((String)txnData.get(0)) && !"BPI".equals((String)txnData.get(0)) && !"SDD".equals((String)txnData.get(0)) && !"MBME".equals((String)txnData.get(0)) && !"MCPP".equals((String)txnData.get(0))  && !"MAPP".equals((String)txnData.get(0)) && !"KCB".equals((String)txnData.get(0)) && !"XR".equals((String)txnData.get(0)) && !"ALN".equals((String)txnData.get(0)) && !"MF".equals((String)txnData.get(0)) && !"CSB".equals((String)txnData.get(0)) && (null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && !(ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+((String)txnData.get(0)).toUpperCase()+",") > -1)) && (null != ACTIVE_WISE && !"".equals(ACTIVE_WISE) && !(ACTIVE_WISE.toUpperCase().indexOf(","+((String)txnData.get(0)).toUpperCase()+",") > -1)))
		{
			//check if Refund already done ?

			ArrayList dealBookingInfo = new ArrayList();
			ArrayList dealBookingData = new ArrayList(); 

			dealBookingInfo.add((String)txnData.get(0));//grouoId
			dealBookingInfo.add("RF"); // eventType
			dealBookingInfo.add((String)txnData.get(4)); //referenceId

			try
			{
				dealBookingData = getDealRefundData(dealBookingInfo);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getdealBookingReportData dealBookingInfo : " + dealBookingInfo, "updateTransactionCancelStatus.jsp", "updateTransactionCancelStatus", t, Logger.CRITICAL);
			}
			
			if(dealBookingData == null || dealBookingData.size() <= 0)
			{
				try
				{
					DealBooking dbook = new DealBooking();
					refundFlag = dbook.refundTransaction(txnData);
					
					/*if(refundFlag)
					{
						//update status to deal reversed
						insQry = new StringBuffer();
						
						insQry.append("	UPDATE TransactionStatusDetails SET statusCode = ?, updatedBy=?, updatedUlId=?,"
								+ " updatedDate = " + currentdatetime + ", authorizedby=?, authorizedDate = " + currentdatetime + "  WHERE rgtn = ?  AND statusCode in ('101','102','105','107','121','151','150') ");
						
						quries.add(insQry.toString());		
							
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add("300");//toStatusCode
						paramTypes.add(0);					
						params.add((String)txnData.get(25));//updatedBy
						paramTypes.add(0);
						params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
						paramTypes.add(0);
						params.add((String)txnData.get(25));//authorizedby
						paramTypes.add(0);					
						params.add((String)txnData.get(4));//rgtn
						paramTypes.add(0);
			
						paramsList.add(params);
						paramTypesList.add(paramTypes);
						
					}*/
				}
				catch(Exception e)
				{
					Logger.log("Error in updateTransactionCancelStatus outer catch", "updateTransactionCancelStatus.java", "updateTransactionCancelStatus",e, Logger.CRITICAL, (String)txnData.get(0));
				}		
			}
			else 
			{
				refundFlag = true;  //refund already done
				Logger.log("Deal refund already done for rgtn  :" + (String)txnData.get(4), "updateTransactionCancelStatus.jsp", "updateTransactionCancelStatus", null, Logger.INFO, (String)txnData.get(0));
			}
		}
		else
		{
			refundFlag = true;
		}
		
		Logger.log("inside updateTransactionCancelStatus rgtn  :" + (String)txnData.get(4) + " statusCode :" + statusCode + ": subStatusCode :" + subStatusCode+": limitApplicableFlag :"+limitApplicableFlag+": refundFlag :"+refundFlag+":", "updateTransactionCancelStatus.jsp", "updateTransactionCancelStatus", null, Logger.INFO, (String)txnData.get(0));
		
		if(refundFlag)
		{
			//accounting entry
			ArrayList accEntryStatusData = new ArrayList();
			accEntryStatusData.add((String)txnData.get(0)); //groupId
			accEntryStatusData.add((String)txnData.get(4));	//rgtn
			
			String accEntryStatus = "N";
			String cdciInterationalStatus = "";
			ArrayList accTransferData = new ArrayList();
			String collStatus = "FAIL";
			
			accEntryStatus = checkTxnCollAccountingStatus(accEntryStatusData);
			
			Logger.log("accounting entry status : " + accEntryStatus + " : " + (String)txnData.get(0) + " : " +  (String)txnData.get(4), "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", null, Logger.INFO, (String)txnData.get(0));
			
			ArrayList txnReverseData = new ArrayList();
			TransactionQueries txnQuriesCntrl = new TransactionQueries();
			try
			{
				txnReverseData = txnQuriesCntrl.getTransactionDtl((String)txnData.get(0), "", (String)txnData.get(4));
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)txnData.get(4)+":", "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", t, Logger.CRITICAL, (String)txnData.get(0));
			}
			
			String feeTxnAmt = "", programCode = "", convSendAmount = "", purposeCode = "", sendModeCode = "", sendAccNo = "";
			
			if(null != txnReverseData && txnReverseData.size() >0)
			{
				String [] temp	= (String [])txnReverseData.get(0);
				
				feeTxnAmt			= temp[80] == null ? "" : temp[80];
				programCode			= temp[26] == null ? "" : temp[26];
				convSendAmount		= temp[87] == null ? "" : temp[87];
				purposeCode			= temp[93] == null ? "" : temp[93];
				sendModeCode		= temp[8] == null ? "" : temp[8];
				sendAccNo			= temp[45] == null ? "" : temp[45];
			}
			
			if(accEntryStatus.equals("Y"))
			{
				try
				{	
					accTransferData.add((String)txnData.get(1)); //sendUserId
					accTransferData.add((String)txnData.get(4));	//rgtn
					accTransferData.add((String)txnData.get(16));//txnAmt
					accTransferData.add((String)txnData.get(16));//authNum
					accTransferData.add((String)txnData.get(11));//currency
					accTransferData.add((String)txnData.get(5));//txnRefNo
					accTransferData.add(feeTxnAmt);//feeTxnAmt
					accTransferData.add(convSendAmount);//convSendAmount
					accTransferData.add(sendModeCode);//sendModeCode
					accTransferData.add(programCode);//programCode
					accTransferData.add(purposeCode);//purposeCode
													
					cdciInterationalStatus =  callCDCIIntegrationTransaction((String)txnData.get(0), accTransferData, sendAccNo,  "");
					
					Logger.log( " cdciInterationalStatus : "+ cdciInterationalStatus +" for groupid :"+ (String)txnData.get(0) + " : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
				}
				catch(Throwable t)
				{	
					Logger.log("Error while calling callCDCIIntegrationTransaction", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(0));
				}
				
				//update txnCollstatus
				int accountingResult = -1;
				try
				{
					collStatus = cdciInterationalStatus.split("~")[0];
					
					accTransferData = new ArrayList();
					accTransferData.add((String)txnData.get(0));
					accTransferData.add((String)txnData.get(4));	//rgtn
					accTransferData.add(collStatus);
					accTransferData.add("");
					
					if("SUCCESS".equals(collStatus))
						accountingResult = updateTxnCollStatus(accTransferData);
				}
				catch(Throwable t)
				{	
					Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(0));
				}
				
				Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + (String)txnData.get(0) + " : " +  (String)txnData.get(4), "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", null, Logger.INFO, (String)txnData.get(0));
			}
			
			
			//accounting entry
			
			try
			{
				insQry = new StringBuffer();
				
				String status="'101','102','105','107','121','151','150','161','160','300'";
				if(groupId!=null && "XR".equals(groupId))
					status="'101','102','105','107','121','151','152','150','300'";
				else if(groupId!=null && "RXM".equals(groupId))
					status="'101','102','105','107','121','151','150','300','152'";
				else if(groupId!=null && "SCB".equals(groupId))
					status="'101','102','105','107','121','151','152','150','300','202'";
				
				insQry.append("	UPDATE TransactionStatusDetails SET statusCode = ?, subStatusCode = ?, updatedBy=?, updatedUlId=?,"
						+ " updatedDate = " + currentdatetime + ", authorizedby=?, authorizedDate = " + currentdatetime + ","
								+ " statusRemarks = ?  WHERE rgtn = ?  AND statusCode in ("+status+") ");
				
				quries.add(insQry.toString());		
					
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(toStatusCode);//toStatusCode
				paramTypes.add(0);
				params.add((String)txnData.get(23));//subStatusCode
				paramTypes.add(0);
				params.add((String)txnData.get(25));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)txnData.get(25));//authorizedby
				paramTypes.add(0);
				params.add((String)txnData.get(6));//statusRemarks
				paramTypes.add(0);
				params.add((String)txnData.get(4));//rgtn
				paramTypes.add(0);
	
				paramsList.add(params);
				paramTypesList.add(paramTypes);
	
				insQry		= new StringBuffer();
				
				// Promo Remove
				if (!"303".equals(toStatusCode) || !"310".equals(toStatusCode))
				{
					insQry.append("	UPDATE PromoBenefits SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
					
					quries.add(insQry.toString());
		
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(25));//updatedBy
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)txnData.get(4));//rgtn
					paramTypes.add(0);
		
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				
				
					// Loylty Points Remove
					
					insQry	= new StringBuffer();
					
					insQry.append("	UPDATE TxnLoyaltyDtls SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
					
					quries.add(insQry.toString());
		
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(25));//updatedBy
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)txnData.get(4));//rgtn
					paramTypes.add(0);
		
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				
				
					// Transaction Limit Reset
					if(!statusCode.equals("301"))
					{
						insQry		= new StringBuffer();
		
						insQry.append(" UPDATE SenderTransactionDetails SET		");
						
						if(limitApplicableFlag.equals("B"))
						{
							insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(16)) +",	");
							insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
							insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(16)) +",	");
							insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
							insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(16)) +",	");
							insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
							insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(16)) +",	");
							insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
							insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(16)) +",	");
							insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
							insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(16)) +",	");
							insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1,								");
						}
						
						insQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(16)) +",	");
						insQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
						insQry.append(" WHERE									");
						insQry.append("		groupId				= ?				"); 
						insQry.append(" AND	userId				= ?				"); 
						//insQry.append(" AND	loginId				= ?				"); 
						insQry.append(" AND	roleId				= ?				");
						insQry.append(" AND	sendCountryCode		= ?				");
						insQry.append(" AND	sendCurrencyCode	= ?				");
						insQry.append(" AND	recvCountryCode		= ?				");
						insQry.append(" AND	recvCurrencyCode	= ?				");
						insQry.append(" AND	sendModeCode		= ?				");
						insQry.append(" AND	programCode			= ?				");
						insQry.append(" AND	pendingTxns > 0						");
		
						quries.add(insQry.toString());
		
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
		
						params.add((String)txnData.get(0)); //Group Id
						paramTypes.add(0);
						params.add((String)txnData.get(1));  //sendUserId
						paramTypes.add(0);
						//params.add((String)txnData.get(3));  //sendLoginId
						//paramTypes.add(0);
						params.add((String)txnData.get(3));  //sendRoleId
						paramTypes.add(0);
						params.add((String)txnData.get(10)); //sendCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(11)); //sendCurrencyCode
						paramTypes.add(0);
						params.add((String)txnData.get(12)); //recvCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(13)); //recvCurrencyCode
						paramTypes.add(0);
						params.add(sendModeCode); //sendModeCode
						paramTypes.add(0);
						params.add(programCode); //programCode
						paramTypes.add(0);
		
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
				}
				
				try 
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(0));
					Logger.log(" updateTransactionCancelStatus quries :"+ quries +"\n paramsList : "+ paramsList + "\n insertResult : " + insertResult, "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", null, Logger.INFO, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in updateTransactionCancelStatus inner catch", "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", t, Logger.CRITICAL, (String)txnData.get(0));
				}
				finally
				{
					insQry	          = null;
					quries	          = null;
					params            = null;
					paramTypes        = null;
					paramsList        = null;
					paramTypesList    = null;
				}
	
				boolean sendMail = false;
				
				if(((String)txnData.get(24)).equals("Y"))
				{
					sendMail = true;
				}
				
				if(insertResult != -1 && sendMail)
				{
					com.api.remitGuru.component.util.EventHandler eh = new com.api.remitGuru.component.util.EventHandler();
					
					eh.setGroupId((String)txnData.get(0));
					eh.setUserId((String)txnData.get(1));
					//eh.setLoginId((String)txnData.get(3));
					eh.setRgtn((String)txnData.get(4));
	
					eh.setEventName("MAIL_TXN_STATUS_"+toStatusCode);
					eh.raiseEvent();
	
					eh.setEventName("SMS_TXN_STATUS_"+toStatusCode);
					eh.raiseEvent();
				}
			}
			catch(Exception e)
			{
				Logger.log("Error in updateTransactionCancelStatus outer catch", "updateTransactionCancelStatus.java", "updateTransactionCancelStatus",e, Logger.CRITICAL, (String)txnData.get(0));
			}
		}
		
		return insertResult;
	}
	
	public ArrayList getDealRefundData(ArrayList transactionValues)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append(" SELECT						");
			selectQry.append("   lotPosId,					");//0
			selectQry.append("   eventType,					");//1
			selectQry.append("   referenceId				");//2
			selectQry.append(" FROM lotPositionHistory		");
			selectQry.append(" WHERE groupId = ?			");
			selectQry.append(" And eventType  = ?			");
			selectQry.append(" And referenceId  = ?			");
			
			params.add((String)transactionValues.get(0)); 
			paramTypes.add(0);
			params.add((String)transactionValues.get(1)); 
			paramTypes.add(0);
			params.add((String)transactionValues.get(2)); 
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)transactionValues.get(0));
				
				Logger.log(" getDealRefundData selectQry : " + selectQry + "\n params :" + params + "\n result : " + result.size(), "dealBooking.jsp", "dealBooking", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getDealRefundData ", "dealBooking.jsp", "dealBooking", t, Logger.CRITICAL);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDealRefundData ", "dealBooking.jsp", "dealBooking", t, Logger.CRITICAL);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public String checkTxnCollAccountingStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		String collectionLeg1Status	= "N";
		
		query		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		query.append(" SELECT 	collectionLeg1Status			");
		query.append(" FROM TxnAmtCollectionStatusDetails 		");
		query.append(" WHERE	rgtn	= ?						");		
		
		params.add((String)statusData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query,params, paramTypes,(String)statusData.get(0));

			if(result != null && result.size() > 0)
			{
					collectionLeg1Status	= ((String [])result.get(0))[0];
					
					if(null == collectionLeg1Status)
						collectionLeg1Status = "N";
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", t, Logger.CRITICAL, (String)statusData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return collectionLeg1Status;
	}
	
	public int updateTxnCollStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		int result 						= -1;	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();

		query		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		query.append(" UPDATE	TxnAmtCollectionStatusDetails SET		");
		query.append("			collectionLeg1Status	= 'R'			");
		query.append(" WHERE	rgtn	= ?								");
		
		params.add((String)statusData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.executeQuery(query, params, paramTypes, (String)statusData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", t, Logger.CRITICAL, (String)statusData.get(0));
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return result;
	}
	
	public String callCDCIIntegrationTransaction(String groupId, ArrayList temp, String sourceAccNo, String recvAccNo)
	{
		Integrations intgUtil = new Integrations();
		String result = "", apiResult = "", apiErrCode = "";
		try
		{
			HashMap<String,String> apiRespMap = new HashMap<String,String>();
			ArrayList<String> accTransferData = new ArrayList<String>();
			accTransferData.add(groupId);
			accTransferData.add((String)temp.get(0));
			accTransferData.add((String)temp.get(1));
			accTransferData.add((String)temp.get(2));//txnAmt
			accTransferData.add((String)temp.get(3));//authNum
			accTransferData.add((String)temp.get(4));//currency
			accTransferData.add(sourceAccNo);//sendAccNo
			accTransferData.add(recvAccNo);//recvAccNo
			//accTransferData.add("INFT/20191216000001/Exp/Self");//addnDataPvt125 remar5ks need to decide
			accTransferData.add((String)temp.get(5));//ref no
			accTransferData.add((String)temp.get(6));//feeamt
			accTransferData.add((String)temp.get(7));//convSendAmount
			accTransferData.add((String)temp.get(8));//sendModeCode
			accTransferData.add((String)temp.get(9));//programCode
			accTransferData.add((String)temp.get(10));//purposeCode
			
			Logger.log("Sending data to CDCI_INT fundtransfer :"+accTransferData+":", "TransactionReconciliation.java", "DisbProcessing", null, Logger.INFO, groupId);
			apiRespMap = intgUtil.CDCIInternationalTransaction(accTransferData, "REVERSE");
			
			if(null != apiRespMap && apiRespMap.size() >0)
			{
				String apiStatus = apiRespMap.get("apiStatus");
				if("S".equals(apiStatus)) {
					apiResult = "SUCCESS";
					apiErrCode = "SUFFICIENT";
				} else {
					String apiErrMsg = apiRespMap.get("apiErrorCode");
					
					//might need to right logic to check insufficient
					
					apiResult = "FAIL";
					apiErrCode = "INSUFFICIENT";
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in callCDCIIntegrationTransaction CDCI_INT", "TransactionReconciliation.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		
		result = apiResult+"~"+apiErrCode;
		
		return result;
	}

	public ArrayList getRgtnStatus(ArrayList txnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{		
			selQry.append("   SELECT						");
			selQry.append("   	statusCode,					");
			selQry.append("   	subStatusCode				");
			selQry.append("   FROM							");
			selQry.append("   	TransactionStatusDetails	");
			selQry.append("   WHERE							");
			selQry.append("   	 rgtn = ?       			");

			params.add((String)txnData.get(0));//rgtn
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selQry, params, paramTypes,(String)txnData.get(1));
				//Logger.log(" getRgtnStatus quries " + selQry + "\n paramsList : " + params + "\n result : " + result.size(), "updateTransactionCancelStatus.jsp", "updateTransactionCancelStatus", null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getRgtnStatus inner", "TransactionReconciliation.jsp", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnStatus", "TransactionReconciliation.jsp", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{	
			selQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	public ArrayList getTransactionStatus(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		insQry.append(" SELECT 			    			");
		insQry.append("		statusCode,					");
		insQry.append("		rgtn						");  	
		insQry.append("	FROM transactionStatusDetails 	"); 		
		insQry.append("	WHERE rgtn = ?					");	
		insQry.append("	AND statusCode = '105'			");			
																				
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(insQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyDetails", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			insQry      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateTxnRiskDecisionCloseRecords(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();		
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;
		boolean errFlag = false;
		String limitApplicableFlag		= "P";

		GroupRiskLimit grl = new GroupRiskLimit();
		limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(1));
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{	

			for(int x=dataArrayStart; x < txnData.size(); x = x+8)
			{
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				
				updQry		= new StringBuffer();

				updQry.append(" DELETE FROM TransactionStatusDetails	"); 
				updQry.append(" WHERE							");
				updQry.append("		rgtn				= ?				");
				updQry.append(" AND	recordStatus  = 'U'				");

				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				quries.add(updQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				updQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
				updQry.append("		   statusCode = ?,			"); 
				updQry.append("		   updatedBy	= ? ,		"); 
				updQry.append("		   updatedDate	= " + currentdatetime + ",	");
				updQry.append("		   updatedUlId	= ? 		");
				updQry.append(" WHERE							");
				updQry.append("		rgtn				= ?				");
				updQry.append(" AND statusCode = ?				");
				updQry.append(" AND recordStatus = 'A'			");
				
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				quries.add(updQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO TransactionRiskDecision	"); 
				insQry.append("    (groupId,				"); 
				insQry.append("    userId,				"); 
				insQry.append("    loginId,				"); 
				insQry.append("    rgtn,				"); 
				insQry.append("    recordStatus,			"); 
				insQry.append("    statusCode,				"); 
				insQry.append("    comments,				"); 
				insQry.append("    updatedBy,				"); 
				insQry.append("    updatedDate)				"); 
				insQry.append(" VALUES					"); 
				insQry.append("    (					"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	'A',  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	" + currentdatetime + "			"); 
				insQry.append("     )					"); 

				params.add((String)txnData.get(1));//groupId
				paramTypes.add(0);
				params.add((String)txnData.get(x+4));//userId
				paramTypes.add(0);
				params.add((String)txnData.get(x+5));//loginId
				paramTypes.add(0);
				params.add((String)txnData.get(x));//rgtn
				paramTypes.add(0);
				params.add((String)txnData.get(x+2));//statusCode
				paramTypes.add(0);
				params.add((String)txnData.get(x+7));//comments
				paramTypes.add(0);
				params.add((String)txnData.get(0));//updatedBy
				paramTypes.add(0);

				quries.add(insQry.toString());

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				if(((String)txnData.get(x+2)).equals("301")) //Transaction Closed
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					
					if(limitApplicableFlag.equals("B"))
					{
						updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
						updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
						updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1,								");
					}
					
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					//updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					updQry.append(" AND	sendModeCode		= ?		");
					updQry.append(" AND	programCode			= ?		");
					updQry.append(" AND	pendingTxns > 0				");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					//params.add((String)txnData.get(x+5));  //sendLoginId
					//paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					
					params.add((String)txnData.get(x+8));  //sendModeCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+9));  //programCode
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
			}	

			try 
			{
				Logger.log("TransactionReconciliation Checker errFlag : + " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnRiskDecisionCloseRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
			
			if(insertResult != -1)
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+10)
				{
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					//eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					Logger.log("(String)txnData.get(1) : "+ (String)txnData.get(1)+" (String)txnData.get(x+5) "+(String)txnData.get(x+5) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
					

					eh.setEventName("MAIL_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();	

				}
			}
		}
		catch(Throwable t)
		{
			errFlag = true;
			Logger.log("Error in updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;			
		}

		return insertResult;
	}

	public int updateTransactionStatus(ArrayList txnInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		

		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnInfo.get(0));
		
		try
		{
			updQry		= new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn	IN	("+ ((String)txnInfo.get(1)) +")	");
			updQry.append(" AND	recordStatus  = 'U'				");

			quries.add(updQry.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
			updQry.append("		   statusCode = ?,			"); 
			
			if("203".equals((String)txnInfo.get(2)))
				updQry.append("		   payDate		= " + currentdatetime + ",	"); 
			
			updQry.append("		   updatedBy	= ? ,		");
			updQry.append("		   updatedUlId	= ? ,		");
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	"); 


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));//statusCode
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TxnDisbursmentStatus	SET	"); 
			updQry.append("		   disbLeg1Status = ?,			"); 
			updQry.append("		   disbStatus	= ?,			"); 
			if("S".equals((String)txnInfo.get(6)))
				updQry.append("		   vostroDebitDate	= " + currentdatetime + ",	"); 
			updQry.append("		   updatedBy	= ? ,			"); 
			updQry.append("		   updatedUlId	= ? ,			");
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE								");
			updQry.append(" 	rgtn IN	("+ (((String)txnInfo.get(1))) +")	");
			
			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(6));//cdciDisbStatus
			paramTypes.add(0);
			params.add((String)txnInfo.get(5));//disbStatus
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			
			Logger.log("updateTransactionStatus :"+quries+": paramsList :"+paramsList+":", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, (String)txnInfo.get(0));

			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
				
				if(insertResult > 0 )
				{
					if("203".equals((String)txnInfo.get(2)))
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)txnInfo.get(0)); //Group Id
						eh.setRgtn(((String)txnInfo.get(1)));
						eh.setUserId(((String)txnInfo.get(7)));

						eh.setEventName("MAIL_TXN_STATUS_"+(String)txnInfo.get(2));
						eh.raiseEvent();

						eh.setEventName("SMS_TXN_STATUS_"+(String)txnInfo.get(2));
						eh.raiseEvent();
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionStatus", "DisbProcessing.java", "DisbProcessing", null, Logger.INFO, (String)txnInfo.get(0));
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, (String)txnInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public String refundGlobalPayTxn(ArrayList refundData) 
	{
		RiskProcessing riskProcess = new RiskProcessing();
		String refundResponse = "";

		try
		{
			refundResponse = riskProcess.refundGlobalPayTxn(refundData);
		} 
		catch (Throwable t) 
		{
			Logger.log("ERROR: Could Not Get refundGlobalPayTxn : ", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}

		return refundResponse;
	}
	
	public String cdciFundTransferStatusInquiry(ArrayList txnData) 
	{
		Integrations integrations = new Integrations();
		
		String cdciResponse = "";

		try
		{
			cdciResponse = integrations.cdciFundTransferStatusInquiry(txnData);
		} 
		catch (Throwable t) 
		{
			Logger.log("ERROR: Could Not Get cdciFundTransferStatusInquiry : ", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}

		return cdciResponse;
	}
	
	public String impsFundTransferStatusInquiry2(ArrayList txnData) 
	{
		Integrations integrations = new Integrations();
		
		String refundResponse = "";

		try
		{
			refundResponse = integrations.impsFundTransferStatusInquiry2(txnData);
		} 
		catch (Throwable t) 
		{
			Logger.log("ERROR: Could Not Get impsFundTransferStatusInquiry2 : ", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}

		return refundResponse;
	}
	
	public int updateTxnStatus(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 2;
		int insertResult		                     = -1;		
		String groupId = "";
		
		if(txnData.size() > 0)
		{
			int index = txnData.size()-1;
			groupId = (String)txnData.get(index);
		}
			
		int count = 4;	
		if( groupId.equals("RXM") ) count = 6; 

		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			for(int x=1; x < txnData.size()-1; x = x+6)
			{
				if(((String)txnData.get(x+4)).equals("A"))
				{
					updQry		= new StringBuffer();

					updQry.append(" DELETE FROM TransactionStatusDetails	"); 
					updQry.append(" WHERE							");
					//updQry.append(" 	rgtn	IN	("+ ((String)txnData.get(x)) +")	");				
					updQry.append("		rgtn			= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn = "+ ((String)txnData.get(x)) +" AND recordStatus = 'U') ");
					updQry.append(" AND	recordStatus	= ?			");
					if ("DTBK".equalsIgnoreCase(groupId) || "DTBU".equalsIgnoreCase(groupId) || "DTBT".equalsIgnoreCase(groupId))
					{
						updQry.append("	AND	statusCode		in (101, 121,105,123)	");	
					}
					else
					{
						updQry.append("	AND	statusCode		in (101, 121,105)	");
					}

					quries.add(updQry.toString());
					
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add("A");
					paramTypes.add(0);
					//params.add("101");
					//paramTypes.add(0);
				
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode		= ?,		");
					//updQry.append("		updatedBy		= ? ,		");
					//updQry.append("		updatedDate		= " + currentdatetime + ",");
					updQry.append("		authorizedBy	= ? ,		");
					updQry.append("		authorizedDate	= " + currentdatetime + ",");
					
					if ("DTBK".equalsIgnoreCase(groupId) || "DTBU".equalsIgnoreCase(groupId) || "DTBT".equalsIgnoreCase(groupId))
					{
						if("151".equals((String)txnData.get(x+5)))
						{
							updQry.append("		amtArrived		= ? ,		");
							
							if(null != ((String)txnData.get(x+2)) && !"".equals((String)txnData.get(x+2)))
								updQry.append("		amtArrivedDate	= ?,		");
							else
								updQry.append("		amtArrivedDate	= " + currentdatetime + ",");
								
						}
					}
					else
					{
						if("123".equals((String)txnData.get(x+5)))
						{
							updQry.append("		amtArrived		= ? ,		");
							updQry.append("		amtArrivedDate	= ?,		");
						}
					}
					
					updQry.append("		recordStatus	= 'A'		");
					updQry.append("	WHERE 							");
					updQry.append("		rgtn			= ?			");
					updQry.append("	AND	recordStatus	= 'U'		");

					if ("DTBK".equalsIgnoreCase(groupId) || "DTBU".equalsIgnoreCase(groupId) || "DTBT".equalsIgnoreCase(groupId))
					{
						updQry.append("	AND	statusCode		in (101, 121, 123,105,151,301)	");	
					}
					else
					{
						updQry.append("	AND	statusCode		in (101, 121, 123,105)			");
					}
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x+5));
					paramTypes.add(0);
					//params.add((String)txnData.get(0));
					//paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					
					if ("DTBK".equalsIgnoreCase(groupId) || "DTBU".equalsIgnoreCase(groupId) || "DTBT".equalsIgnoreCase(groupId))
					{
						if("151".equals((String)txnData.get(x+5)))
						{
							params.add((String)txnData.get(x+1));
							paramTypes.add(0);
							
							if(null != ((String)txnData.get(x+2)) && !"".equals((String)txnData.get(x+2)))
							{
								params.add((String)txnData.get(x+2));
								paramTypes.add(0);
							}
						}
					}
					else
					{
						if("123".equals((String)txnData.get(x+5)))
						{
							params.add((String)txnData.get(x+1));
							paramTypes.add(0);
							params.add((String)txnData.get(x+2));
							paramTypes.add(0);
						}
					}
					
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					//params.add((String)txnData.get(x+5));
					//paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" DELETE FROM TransactionStatusDetails	"); 
					updQry.append(" WHERE							");
					updQry.append(" 	rgtn	IN	("+ ((String)txnData.get(x)) +")	");				
					updQry.append(" AND	recordStatus	= ?			");

					quries.add(updQry.toString());
					
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add("U");
					paramTypes.add(0); 
				
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker Final txnData.size()  : "+ txnData.size() , "groupTransactionAmountArrivedCheckerAction.jsp", "groupTransactionAmountArrivedCheckerAction", null, Logger.INFO);
				Logger.log("TransactionReconciliation Maker Final Queries  : "+ quries +  "  \n  paramsList : "  + paramsList , "groupTransactionAmountArrivedCheckerAction.jsp", "groupTransactionAmountArrivedCheckerAction", null, Logger.INFO);
				
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);
				
				for(int x=1; x < txnData.size()-1; x = x+6)
				{
					if(((String)txnData.get(x+4)).equals("A"))
					{
						if("123".equals((String)txnData.get(x+5)))
						{
							EventHandler eh = new EventHandler();
							eh.setGroupId(groupId); //Group Id
							eh.setRgtn((String)txnData.get(x));
							
							eh.setEventName("SMS_TXN_STATUS_123");
							eh.raiseEvent();

							eh.setEventName("MAIL_TXN_STATUS_123");
							eh.raiseEvent();
						}
					}
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnStatus", "groupTransactionAmountArrivedCheckerAction.jsp", "groupTransactionAmountArrivedCheckerAction", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnStatus", "groupTransactionAmountArrivedCheckerAction.jsp", "groupTransactionAmountArrivedCheckerAction", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public int updateTransactionRespUpdatedDate(String groupId, String dateTime, String rgtn, String statusCode,String reqType)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails  SET ");
			
			if("NEFT".equals(reqType))
			{
				updQry.append("		ResponseUpdateDate	= ?,	");
				updQry.append("		N10Code				= ?		");
				
				params.add(dateTime);
				paramTypes.add(0);
				params.add(statusCode);
				paramTypes.add(0);
			}
			
			if("IMPS".equals(reqType))
			{
				updQry.append("		RRNNumber			= ?		");
				
				params.add(statusCode);
				paramTypes.add(0);
			}
			
			updQry.append("	WHERE 								");
			updQry.append("		rgtn			= ?				");

			params.add(rgtn);
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			
			Logger.log("update query updateTransactionRespUpdatedDate "+updQry+"\n params "+params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in  updateTransactionRespUpdatedDate", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return updateResult;
	}
	
	public String refundNEFTTxn(String groupId,String rgtn) 
	{
		DisbUtil2 db2 = new DisbUtil2();
		IntegrationsController intgCntrl = new IntegrationsController();
		
		String cdciDisbResult = "", cdciDisbStatus = "",recvAccNo = "",refundResponse = "",vostroRtrnAccNo = "";
		ArrayList txnData1 = new ArrayList();
		int txnUpdResult = -1;
		
		recvAccNo = intgCntrl.getGroupCountryWiseMandte(groupId, "IFT");
		
		vostroRtrnAccNo = getGroupMandteReturnAccount(groupId, "NEFT");

		try
		{
			txnData1 = db2.getTranDisbursementDtl(groupId, rgtn);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtn+":","TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
	
		if(null != txnData1 && txnData1.size() > 0)
		{
			String temp[] = (String[])txnData1.get(0);
			
			cdciDisbResult = db2.callCDCIIntegrationDisbNEFTR(groupId, temp, vostroRtrnAccNo, recvAccNo, "NEFTR");
			
			Logger.log("rgtn : " +rgtn + " cdciDisbResult : " + cdciDisbResult, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
			
			cdciDisbStatus = cdciDisbResult.split("~")[0];

			//if("SUCCESS".equals(cdciDisbStatus))
				//cdciDisbStatus = "R";
			
			/*ArrayList txnData2  = new ArrayList();
			
			txnData2.add(groupId);
			txnData2.add(rgtn);
			txnData2.add("208");
			txnData2.add("-7");
			txnData2.add("-7");
			txnData2.add("R");
			txnData2.add(cdciDisbStatus);
			
			if(!"".equals(rgtn))
			{
				try
				{
					txnUpdResult  = updateTransactionStatus(txnData2);
					
					Logger.log("inside try txnUpdResult :"+txnUpdResult, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, groupId);
				}
				catch(Throwable t)
				{	
					Logger.log("Error while calling updateTransactionStatus", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
				}
			}*/
		}

		if("SUCCESS".equals(cdciDisbStatus))
			refundResponse = "SUCCESS";
		else
			refundResponse = "FAIL";
		
		return refundResponse;
	}
	
	public ArrayList<String[]> processRefund(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;		
		int dataArrayStart				             = 8;
		int srNo						             = -1;
		String status		 			             = "";
		String strGroupId   = (String)txnData.get(1);
		String sendCountry  = (String)txnData.get(2);
		String sendCurrency = (String)txnData.get(3);
		String recvCountry  = (String)txnData.get(4);
		String recvCurrency = (String)txnData.get(5);
		
		ArrayList<String[]> reportData = new ArrayList<String[]>();
		
		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+14)
			{
				if("N".equals((String)txnData.get(x+11)))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  TransactionStatusDetails ");
					delQry.append("	WHERE 								");
					delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'A' )		");
					delQry.append("	AND	recordStatus		= 'U'		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusRemarks		= ? ,		");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= " + Constants.currentdatetime + " ");
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add("CHECKER_REJ_REMARKS~"+(String)txnData.get(x+13));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					Logger.log("Delete Unauthorised (Reject Record ): "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
					try 
					{
						Logger.log("Disbursement Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList, strGroupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error in updateDisbFileDownloadChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
						insertResult = -1;
					}
					
					Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Transaction Rejected by OPS");
					
					if(insertResult == -1)
					{
						String [] temp1 = new String[3];
					
						temp1 [0] = (String)txnData.get(x+9);
						temp1 [1] = "Record modification Failed - "+(String)txnData.get(x+8);
						temp1 [2] = (String)txnData.get(x);
						reportData.add(temp1);
						
					}
					else
					{
						String [] temp1 = new String[3];
						
						temp1 [0] = (String)txnData.get(x+9);
						temp1 [1] = "Record modified successfully-"+(String)txnData.get(x+8);
						temp1 [2] = (String)txnData.get(x);
						reportData.add(temp1);
					}
				}
				else
				{
					
					String intConvRate="",agencyId ="",branchId="",agentId="",intCountryCode="", intCurrencyCode="",convRate="",intAmount="", sendRoleId="", refundAmt="", mandatetype="",comments= "",p_noopDay= "",sendModeCode = "", programCode = "",feeTxnAmt = "", convSendAmount = "", purposeCode = "", sendAccNo = ""; 

					ArrayList userData = new ArrayList();

					userData.add(strGroupId);//0
					userData.add((String)txnData.get(x+4));//1 //send user ID 
					userData.add((String)txnData.get(x+5));//2 ///being passed empty
					userData.add(sendRoleId);//3 //roleId
					userData.add((String)txnData.get(x));//4 //rgtn
					userData.add((String)txnData.get(x+8));//5 //txnRefNo
					userData.add("");//6
					userData.add(agencyId);//7 //agencyId
					userData.add(branchId);//8 //branchId
					userData.add(agentId);//9 //agentId					
					userData.add(sendCountry);//10				
					userData.add(sendCurrency);//11				
					userData.add(recvCountry);//12			
					userData.add(recvCurrency);//13		
					userData.add(intCountryCode);//14 //intCountryCode
					userData.add(intCurrencyCode);//15 //intCurrencyCode
					
					if(!"".equals((String)txnData.get(x+10)) && null != (String)txnData.get(x+10))
						userData.add((String)txnData.get(x+10));//16 //refundAmount
					else
						userData.add((String)txnData.get(x+3));//16 //sendAmount
					
					userData.add(convRate);//17 //convRate
					userData.add(intAmount);//18 //intAmount
					userData.add(intConvRate);//19 //intConvRate
											
					userData.add((String)txnData.get(x+2));//20//statusCode
											
					userData.add((String)txnData.get(x+9));//21//subStatusCode
					userData.add(""); //22
					userData.add((String)txnData.get(x+9));//23//subStatusCode
					userData.add("N"); //24 sendMail
											
					userData.add((String)txnData.get(x+4));//25 ///sendUserId
					userData.add("RF"); //26 p_txnType
					userData.add(p_noopDay); //27
					userData.add(sendModeCode); //28
					userData.add(programCode); //29
					userData.add((String)txnData.get(x+3)); //30
					
					String collStatus = "FAIL";
					
					if("NEFT".equals((String)txnData.get(x+12)))
					{
						Logger.log("inside neft block :"+(String)txnData.get(x) ,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						String NEFTRefundRes = "";
						
						try
						{
							ArrayList accDisbStatusData = new ArrayList();
							accDisbStatusData.add(strGroupId); //groupId
							accDisbStatusData.add((String)txnData.get(x));	//rgtn
							
							String accDisbStatus = "N";
							
							accDisbStatus = checkTxnDisbStatus(accDisbStatusData);
							
							Logger.log("checkTxnDisbStatus : " + accDisbStatus + " : " +strGroupId+ " : " +  (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO,strGroupId);
							
							if(accDisbStatus.equals("S"))
							{
								NEFTRefundRes = refundNEFTTxn(strGroupId,(String)txnData.get(x));
							}
							else
							{
								NEFTRefundRes = "SUCCESS";
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)userData.get(4)+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
						}
						
						Logger.log("NEFTRefundRes :"+ NEFTRefundRes ,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						
						if("SUCCESS".equals(NEFTRefundRes))
						{
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","NEFT Reversal success");
							
							ArrayList accEntryStatusData = new ArrayList();
							accEntryStatusData.add((String)userData.get(0)); //groupId
							accEntryStatusData.add((String)userData.get(4));	//rgtn
							
							String accEntryStatus = "N";
							String cdciInterationalStatus = "";
							ArrayList accTransferData = new ArrayList();
							
							accEntryStatus = checkTxnCollAccountingStatus(accEntryStatusData);
							
							Logger.log("accounting entry status : " + accEntryStatus + " : " + (String)userData.get(0) + " : " +  (String)userData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO,strGroupId);
							
							ArrayList txnReverseData = new ArrayList();
							TransactionQueries txnQuriesCntrl = new TransactionQueries();
							try
							{
								txnReverseData = txnQuriesCntrl.getTransactionDtl((String)userData.get(0), "", (String)userData.get(4));
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)userData.get(4)+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
							}
							
							RGUtil.decryptRowData(txnReverseData, 45);
							
							 
							if(null != txnReverseData && txnReverseData.size() >0)
							{
								String [] temp	= (String [])txnReverseData.get(0);
								
								feeTxnAmt			= temp[80] == null ? "" : temp[80];
								programCode			= temp[26] == null ? "" : temp[26];
								convSendAmount		= temp[87] == null ? "" : temp[87];
								purposeCode			= temp[93] == null ? "" : temp[93];
								sendModeCode		= temp[8] == null ? "" : temp[8];
								sendAccNo			= temp[45] == null ? "" : temp[45];
							}
							
							if(accEntryStatus.equals("Y"))
							{
								try
								{	
									accTransferData.add((String)userData.get(1)); //sendUserId
									accTransferData.add((String)userData.get(4));	//rgtn
									accTransferData.add((String)userData.get(16));//txnAmt
									accTransferData.add((String)userData.get(16));//authNum
									accTransferData.add((String)userData.get(11));//currency
									accTransferData.add((String)userData.get(5));//txnRefNo
									accTransferData.add(feeTxnAmt);//feeTxnAmt
									accTransferData.add(convSendAmount);//convSendAmount
									accTransferData.add(sendModeCode);//sendModeCode
									accTransferData.add(programCode);//programCode
									accTransferData.add(purposeCode);//purposeCode
																	
									cdciInterationalStatus =  callCDCIIntegrationTransaction((String)userData.get(0), accTransferData, sendAccNo,  "");
									
									Logger.log( " cdciInterationalStatus : "+ cdciInterationalStatus +" for groupid :"+ (String)userData.get(0) + " : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
								}
								catch(Throwable t)
								{	
									Logger.log("Error while calling callCDCIIntegrationTransaction", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
								}
								
								//update txnCollstatus
								int accountingResult = -1;
								try
								{
									collStatus = cdciInterationalStatus.split("~")[0];
									
									accTransferData = new ArrayList();
									accTransferData.add((String)userData.get(0));
									accTransferData.add((String)userData.get(4));	//rgtn
									accTransferData.add(collStatus);
									accTransferData.add("");
									
									if("SUCCESS".equals(collStatus))
										accountingResult = updateTxnCollStatus(accTransferData);
								}
								catch(Throwable t)
								{	
									Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
								}
								
								Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + (String)userData.get(0) + " : " +  (String)userData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
							
								Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Accounting entries done");
							}
							else
							{
								collStatus = "SUCCESS";
								Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Accounting already  done");
							}
						}
						else
						{
							collStatus = "FAIL";
							
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","NEFT Reversal fail");
						}
					}
					else
					{
						ArrayList accEntryStatusData = new ArrayList();
						accEntryStatusData.add((String)userData.get(0)); //groupId
						accEntryStatusData.add((String)userData.get(4));	//rgtn
						
						String accEntryStatus = "N";
						String cdciInterationalStatus = "";
						ArrayList accTransferData = new ArrayList();
						
						
						accEntryStatus = checkTxnCollAccountingStatus(accEntryStatusData);
						
						Logger.log("accounting entry status : " + accEntryStatus + " : " + (String)userData.get(0) + " : " +  (String)userData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO,strGroupId);
						
						ArrayList txnReverseData = new ArrayList();
						TransactionQueries txnQuriesCntrl = new TransactionQueries();
						try
						{
							txnReverseData = txnQuriesCntrl.getTransactionDtl((String)userData.get(0), "", (String)userData.get(4));
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)userData.get(4)+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
						}
						
						 
						if(null != txnReverseData && txnReverseData.size() >0)
						{
							String [] temp	= (String [])txnReverseData.get(0);
							
							feeTxnAmt			= temp[80] == null ? "" : temp[80];
							programCode			= temp[26] == null ? "" : temp[26];
							convSendAmount		= temp[87] == null ? "" : temp[87];
							purposeCode			= temp[93] == null ? "" : temp[93];
							sendModeCode		= temp[8] == null ? "" : temp[8];
							sendAccNo			= temp[45] == null ? "" : temp[45];
						}
						
						if(accEntryStatus.equals("Y"))
						{
							try
							{	
								accTransferData.add((String)userData.get(1)); //sendUserId
								accTransferData.add((String)userData.get(4));	//rgtn
								accTransferData.add((String)userData.get(16));//txnAmt
								accTransferData.add((String)userData.get(16));//authNum
								accTransferData.add((String)userData.get(11));//currency
								accTransferData.add((String)userData.get(5));//txnRefNo
								accTransferData.add(feeTxnAmt);//feeTxnAmt
								accTransferData.add(convSendAmount);//convSendAmount
								accTransferData.add(sendModeCode);//sendModeCode
								accTransferData.add(programCode);//programCode
								accTransferData.add(purposeCode);//purposeCode
																
								cdciInterationalStatus =  callCDCIIntegrationTransaction((String)userData.get(0), accTransferData, sendAccNo,  "");
								
								Logger.log( " cdciInterationalStatus : "+ cdciInterationalStatus +" for groupid :"+ (String)userData.get(0) + " : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling callCDCIIntegrationTransaction", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
							}
							
							//update txnCollstatus
							int accountingResult = -1;
							try
							{
								collStatus = cdciInterationalStatus.split("~")[0];
								
								accTransferData = new ArrayList();
								accTransferData.add((String)userData.get(0));
								accTransferData.add((String)userData.get(4));	//rgtn
								accTransferData.add(collStatus);
								accTransferData.add("");
								
								if("SUCCESS".equals(collStatus))
									accountingResult = updateTxnCollStatus(accTransferData);
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
							}
							
							Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + (String)userData.get(0) + " : " +  (String)userData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
						
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Accounting entries done");
						}
						else
						{
							collStatus = "SUCCESS";
							
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Accounting entries done");
						}
						
					}
					
					if("SUCCESS".equals(collStatus))
					{
						status		= (String)txnData.get(x+2);
						
						delQry		= new StringBuffer();

						delQry.append(" DELETE FROM  TransactionStatusDetails ");
						delQry.append("	WHERE 								");
						delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'U' )		");
						delQry.append("	AND	recordStatus		= 'A'		");

						quries.add(delQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

						updQry		= new StringBuffer();

						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		recordStatus		= 'A',		");
						updQry.append("		statusRemarks		= ? ,		");
						updQry.append("		authorizedBy		= ? ,		");
						updQry.append("		authorizedDate		= " + Constants.currentdatetime + ",");
						updQry.append("		refundDate			= " + Constants.currentdatetime + "	");
						updQry.append("	WHERE 								");
						updQry.append("		rgtn				= ?			");
						updQry.append("	AND	recordStatus		= 'U'		");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add((String)txnData.get(x+13));
						paramTypes.add(0);
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						try 
						{
							Logger.log("Disbursement Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
							insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
						}
						catch (Throwable t) 
						{
							Logger.log("Error in updateDisbFileDownloadChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
							insertResult = -1;
						}

						if (insertResult != -1)
						{
							status		= (String)txnData.get(x+2);
							programCode = (String)txnData.get(x+7);
							
							if(!programCode.equals("FERINST"))
							{
								//Send Transaction Booked Mail and SMS
								EventHandler eh = new EventHandler();
								eh.setGroupId((String)txnData.get(1)); //Group Id
								eh.setUserId((String)txnData.get(x+4));
								eh.setLoginId((String)txnData.get(x+5));
								eh.setRgtn((String)txnData.get(x));

								eh.setEventName("MAIL_TXN_STATUS_"+status);
								eh.raiseEvent();

								eh.setEventName("SMS_TXN_STATUS_"+status);
								eh.raiseEvent();			
							}
							else
							{
								Logger.log("FERINST txn - no mail : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);	
							}
						}
						
						if(insertResult != -1)
						{
							
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Transaction updated successfully");
							/*String [] temp1 = new String[3];
							
							temp1 [0] = (String)txnData.get(x+9);
							temp1 [1] = "Record Modified successfully"+(String)txnData.get(x+8);
							temp1 [2] = (String)txnData.get(x);
							reportData.add(temp1);
							*/
							Logger.log("RecoProcessing Refund Started for rgtn :"+ (String)txnData.get(x)+": for groupId :"+strGroupId+":", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, strGroupId);
							
							ArrayList recordData = new ArrayList();

							try
							{
								recordData = txnQuriesCntrl.getTransactionDtl(strGroupId, "",(String)txnData.get(x));
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)txnData.get(x)+":", "groupDisbRefundCheckerAction", "groupDisbRefundCheckerAction", t, Logger.CRITICAL,strGroupId);
							}
										
							for(int y = 0; y < recordData.size(); y++)
							{
								String [] temp	= (String [])recordData.get(y);

								  intConvRate = temp[96] == null ? "" : temp[96]; //temp[57] == null ? "" : temp[57];
								  sendRoleId = temp[59] == null ? "" : temp[59];
								  agencyId = temp[60] == null ? "" : temp[60];
								  branchId = temp[61] == null ? "" : temp[61];
								  agentId = temp[62] == null ? "" : temp[62];
								  intCountryCode = temp[63] == null ? "" : temp[63];
								  intCurrencyCode  = temp[64] == null ? "" : temp[64];
								  convRate  = temp[57] == null ? "" : temp[57]; // temp[65] == null ? "" : temp[65];
								  intAmount  = temp[56] == null ? "" : temp[56];
							}
							
							RGUtil rg = new RGUtil();
							p_noopDay = rg.getCurrentDayType(sendCountry, recvCountry, strGroupId);
									
							Logger.log("groupId:"+strGroupId + "\n p_noopDay :"+ p_noopDay +"\n sendUserId :"+ userData.get(1)+ "\n login Id :"+ userData.get(2)  + " userData : " + userData ,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
								
							int updateResult = -1;
							
							try
							{	
								updateResult = updateTransactionCancelStatusForRefund(userData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling adminProcessing for rgtn :"+ (String)txnData.get(x)+": with status :"+status+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, strGroupId);
							}
							
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Limit reverse");
							
							Logger.log("updateTransactionCancelStatusForRefund updateResult :"+updateResult + "\n p_noopDay :"+ p_noopDay +"\n sendUserId :"+ userData.get(1)+ "\n login Id :"+ userData.get(2)  + " userData : " + userData ,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						}
						
						if(insertResult == -1)
						{
							String [] temp1 = new String[3];
						
							temp1 [0] = (String)txnData.get(x+9);
							temp1 [1] = "Record modification Failed - "+(String)txnData.get(x+8);
							temp1 [2] = (String)txnData.get(x);
							reportData.add(temp1);
							
						}
						else
						{
							String [] temp1 = new String[3];
							
							temp1 [0] = (String)txnData.get(x+9);
							temp1 [1] = "Record modified successfully - "+(String)txnData.get(x+8);
							temp1 [2] = (String)txnData.get(x);
							reportData.add(temp1);
						}
					}
					else
					{	
						Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","CDCI international fail for Reference No");
						
						String [] temp1 = new String[3];
						
						temp1 [0] = (String)txnData.get(x+9);
						temp1 [1] = "Record Modification failed-"+(String)txnData.get(x+8);
						temp1 [2] = (String)txnData.get(x);
						reportData.add(temp1);
					}	
				}
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
			insertResult = -1;
		}
		
		return reportData;
	}
	
	public int updateTransactionCancelStatusForRefund(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList rgtnStatus                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		String statusCode = "", subStatusCode = "", limitApplicableFlag = "P", toStatusCode = "301", dealRefundStatusCode = "",groupId="";
		groupId = txnData.get(0) == null ? "" : (String)txnData.get(0);
		statusCode 	= txnData.get(20) == null ? "" : (String)txnData.get(20);
		subStatusCode = txnData.get(21) == null ? "" : (String)txnData.get(21);
		
		//301 normal close reset all limits
		//303 compliance/risk close do not reset limits
		
		if(txnData.size() > 28)
			toStatusCode = txnData.get(28) == null ? "301" : (String)txnData.get(28);
		else
			toStatusCode = "301";
		
		GroupRiskLimit grl = new GroupRiskLimit();
		limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(0));
		
		Logger.log("inside updateTransactionCancelStatus txnData :"+txnData+":", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
		
		boolean refundFlag = false;
		
		if(!"ICA".equals((String)txnData.get(0)) && !"BT".equals((String)txnData.get(0)) && !"BPI".equals((String)txnData.get(0)) && !"SDD".equals((String)txnData.get(0)) && !"MBME".equals((String)txnData.get(0)) && !"MCPP".equals((String)txnData.get(0))  && !"MAPP".equals((String)txnData.get(0)) && !"KCB".equals((String)txnData.get(0)) && !"XR".equals((String)txnData.get(0)) && !"ALN".equals((String)txnData.get(0)) && !"CSB".equals((String)txnData.get(0)) && (null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && !(ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+((String)txnData.get(0)).toUpperCase()+",") > -1)))
		{
			//check if Refund already done ?

			ArrayList dealBookingInfo = new ArrayList();
			ArrayList dealBookingData = new ArrayList(); 

			dealBookingInfo.add((String)txnData.get(0));//grouoId
			dealBookingInfo.add("RF"); // eventType
			dealBookingInfo.add((String)txnData.get(4)); //referenceId

			try
			{
				dealBookingData = getDealRefundData(dealBookingInfo);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getdealBookingReportData dealBookingInfo : " + dealBookingInfo, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
			}
			
			if(dealBookingData == null || dealBookingData.size() <= 0)
			{
				try
				{
					DealBooking dbook = new DealBooking();
					refundFlag = dbook.refundTransaction(txnData);
					
					/*if(refundFlag)
					{
						//update status to deal reversed
						insQry = new StringBuffer();
						
						insQry.append("	UPDATE TransactionStatusDetails SET statusCode = ?, updatedBy=?, updatedUlId=?,"
								+ " updatedDate = " + currentdatetime + ", authorizedby=?, authorizedDate = " + currentdatetime + "  WHERE rgtn = ?  AND statusCode in ('101','102','105','107','121','151','150') ");
						
						quries.add(insQry.toString());		
							
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add("300");//toStatusCode
						paramTypes.add(0);					
						params.add((String)txnData.get(25));//updatedBy
						paramTypes.add(0);
						params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
						paramTypes.add(0);
						params.add((String)txnData.get(25));//authorizedby
						paramTypes.add(0);					
						params.add((String)txnData.get(4));//rgtn
						paramTypes.add(0);
			
						paramsList.add(params);
						paramTypesList.add(paramTypes);
						
					}*/
				}
				catch(Exception e)
				{
					Logger.log("Error in updateTransactionCancelStatus outer catch", "TransactionReconciliation.java", "TransactionReconciliation",e, Logger.CRITICAL, (String)txnData.get(0));
				}		
			}
			else 
			{
				refundFlag = true;  //refund already done
				Logger.log("Deal refund already done for rgtn  :" + (String)txnData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
			}
		}
		else
		{
			refundFlag = true;
		}
		
		Logger.log("updateTransactionCancelStatus rgtn  :" + (String)txnData.get(4) + " statusCode :" + statusCode + ": subStatusCode :" + subStatusCode+": limitApplicableFlag :"+limitApplicableFlag+": refundFlag :"+refundFlag+":", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
		
		if("307".equals(statusCode) || "208".equals(statusCode))
		  refundFlag = true;
		
		Logger.log("refundFlag :"+refundFlag+":  rgtn  :" + (String)txnData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
		
		if(refundFlag)
		{
			//accounting entry removed for refund
			
			Logger.log("inside refundFlag ", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
			
			try
			{
				insQry = new StringBuffer();
				
				// Promo Remove
				if(!"303".equals(toStatusCode))
				{
					insQry.append("	UPDATE PromoBenefits SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
					
					quries.add(insQry.toString());
		
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(25));//updatedBy
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)txnData.get(4));//rgtn
					paramTypes.add(0);
		
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				
				
					// Loylty Points Remove
					
					insQry	= new StringBuffer();
					
					insQry.append("	UPDATE TxnLoyaltyDtls SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
					
					quries.add(insQry.toString());
		
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(25));//updatedBy
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)txnData.get(4));//rgtn
					paramTypes.add(0);
		
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					Logger.log("quries before limit set :"+quries, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
					
					// Transaction Limit Reset
					if(!statusCode.equals("301"))
					{
						String amtArrivedDate = getTxnDate((String)txnData.get(0), (String)txnData.get(4));
						
						boolean isTodayDate = true,isSameWeekDate = true,isSameMonthDate = true,isSameQuarterDate = true,isSameHalfQuarterDate = true,isSameAnnualYearDate = true;
						

						Group grp = new Group();
						String limitResetFY = grp.getLimitResetFlag((String)txnData.get(0));
						
						if(!"".equals(amtArrivedDate))
						{
							isTodayDate = RGUtil.isTodayDate(amtArrivedDate, "dd-MM-yyyy");
							isSameWeekDate = RGUtil.isSameWeekDate(amtArrivedDate, "dd-MM-yyyy");	
							isSameMonthDate = RGUtil.isSameMonthDate(amtArrivedDate, "dd-MM-yyyy");
							isSameQuarterDate = RGUtil.isSameQuarterDate(amtArrivedDate, "dd-MM-yyyy");
							isSameHalfQuarterDate = RGUtil.isSameHalfQuarterDate(amtArrivedDate, "dd-MM-yyyy",limitResetFY);
							isSameAnnualYearDate = RGUtil.isSameAnnualYearDate(amtArrivedDate, "dd-MM-yyyy",limitResetFY);
						}
						
						Logger.log("isTodayDate :"+isTodayDate+": isSameWeekDate :"+isSameWeekDate+": isSameMonthDate :"+isSameMonthDate+": isSameQuarterDate :"+isSameQuarterDate
								+": isSameHalfQuarterDate :"+isSameHalfQuarterDate+": isSameAnnualYearDate :"+isSameAnnualYearDate, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
						
						insQry		= new StringBuffer();
		
						insQry.append(" UPDATE SenderTransactionDetails SET		");
						
						if(isTodayDate)
						{
							insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(30)) +",	");
							insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
						}
						if(isSameWeekDate)
						{
							insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(30)) +",	");
							insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
						}
						if(isSameMonthDate)
						{
							insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(30)) +",	");
							insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
						}
						if(isSameQuarterDate)
						{
							insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(30)) +",	");
							insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
						}
						if(isSameHalfQuarterDate)
						{
							insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(30)) +",	");
							insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
						}
						if(isSameAnnualYearDate)
						{
							insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(30)) +",	");
							insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1,								");	
						}
						
						insQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(30)) +",	");
						insQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
						insQry.append(" WHERE									");
						insQry.append("		groupId				= ?				"); 
						insQry.append(" AND	userId				= ?				"); 
						//insQry.append(" AND	loginId				= ?				"); 
						insQry.append(" AND	roleId				= ?				");
						insQry.append(" AND	sendCountryCode		= ?				");
						insQry.append(" AND	sendCurrencyCode	= ?				");
						insQry.append(" AND	recvCountryCode		= ?				");
						insQry.append(" AND	recvCurrencyCode	= ?				");
						insQry.append(" AND	sendModeCode		= ?				");
						insQry.append(" AND	programCode			= ?				");
						insQry.append(" AND	pendingTxns > 0						");
		
						quries.add(insQry.toString());
		
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
		
						params.add((String)txnData.get(0)); //Group Id
						paramTypes.add(0);
						params.add((String)txnData.get(1));  //sendUserId
						paramTypes.add(0);
						//params.add((String)txnData.get(3));  //sendLoginId
						//paramTypes.add(0);
						params.add((String)txnData.get(3));  //sendRoleId
						paramTypes.add(0);
						params.add((String)txnData.get(10)); //sendCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(11)); //sendCurrencyCode
						paramTypes.add(0);
						params.add((String)txnData.get(12)); //recvCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(13)); //recvCurrencyCode
						paramTypes.add(0);
						params.add((String)txnData.get(28)); //sendModeCode
						paramTypes.add(0);
						params.add((String)txnData.get(29)); //programCode
						paramTypes.add(0);
		
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
				}
				
				Logger.log("final quries :"+quries, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
				
				try 
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(0));
					Logger.log(" updateTransactionCancelStatus quries :"+ quries +"\n paramsList : "+ paramsList + "\n insertResult : " + insertResult, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in updateTransactionCancelStatus inner catch", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(0));
				}
				finally
				{
					insQry	          = null;
					quries	          = null;
					params            = null;
					paramTypes        = null;
					paramsList        = null;
					paramTypesList    = null;
				}
	
				boolean sendMail = false;
				
				if(((String)txnData.get(24)).equals("Y"))
				{
					sendMail = true;
				}
				
				if(insertResult != -1 && sendMail)
				{
					com.api.remitGuru.component.util.EventHandler eh = new com.api.remitGuru.component.util.EventHandler();
					
					eh.setGroupId((String)txnData.get(0));
					eh.setUserId((String)txnData.get(1));
					//eh.setLoginId((String)txnData.get(3));
					eh.setRgtn((String)txnData.get(4));
	
					eh.setEventName("MAIL_TXN_STATUS_"+toStatusCode);
					eh.raiseEvent();
	
					eh.setEventName("SMS_TXN_STATUS_"+toStatusCode);
					eh.raiseEvent();
				}
			}
			catch(Exception e)
			{
				Logger.log("Error in updateTransactionCancelStatus outer catch", "TransactionReconciliation.java", "TransactionReconciliation",e, Logger.CRITICAL, (String)txnData.get(0));
			}
		}
		
		return insertResult;
	}
	
	public ArrayList<String[]> processGPayRefund(ArrayList txnData)
	{
		ArrayList<String[]> reportData = new ArrayList<String[]>();
		
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;		
		int dataArrayStart				             = 8;
		int srNo						             = -1;
		String status					             = "";
		String recvNickName				             = "";
		String programCode				             = "";
		
		String strGroupId = (String)txnData.get(1);

		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+15)
			{
				if("N".equals((String)txnData.get(x+13)))	
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  TransactionStatusDetails ");
					delQry.append("	WHERE 								");
					delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'A' )		");
					delQry.append("	AND	recordStatus		= 'U'		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("Delete Unauthorised : checker rejects record: "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			
					try 
					{
						Logger.log("groupDisbGlobalPayRefundCheckerAction Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
						Logger.log("updateResult insertResult : " + insertResult , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						
					}
					catch (Throwable t) 
					{
						Logger.log("Error in updateDisbFileDownloadChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
						insertResult = -1;
					}
					
					if(insertResult == -1)
					{
						String [] temp1 = new String[3];
					
						temp1 [0] = (String)txnData.get(x+9);
						temp1 [1] = "Record modification Failed - "+(String)txnData.get(x+8);
						temp1 [2] = (String)txnData.get(x);
						reportData.add(temp1);
						
					}
					else
					{
						String [] temp1 = new String[3];
						
						temp1 [0] = (String)txnData.get(x+9);
						temp1 [1] = "Record modified successfully-"+(String)txnData.get(x+8);
						temp1 [2] = (String)txnData.get(x);
						reportData.add(temp1);
					}
					
					Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Record rejected by ops");
				}
				else if("Y".equals((String)txnData.get(x+13)))
				{	
					ArrayList recordData = new ArrayList();
					
					String intConvRate="",agencyId ="",branchId="",agentId="",intCountryCode="",intCurrencyCode="",convRate="",intAmount="", sendCurrencyCode = "",sendRoleId="", sendCountryCode = "", recvCountryCode = "", recvCurrencyCode = "";
					
					try
					{
						recordData = txnQuriesCntrl.getTransactionDtl(strGroupId, "",(String)txnData.get(x));
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)txnData.get(x)+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL,strGroupId);
					}
							
					if(recordData != null && recordData.size() > 0)
					{
						String [] temp	= (String [])recordData.get(0);	
						
						sendCountryCode 	= temp[5] == null ? "" : temp[5];
						sendCurrencyCode 	= temp[6] == null ? "" : temp[6];
						recvCountryCode 	= temp[24] == null ? "" : temp[24];
						recvCurrencyCode 	= temp[25] == null ? "" : temp[25];
						intConvRate = temp[96] == null ? "" : temp[96]; //temp[57] == null ? "" : temp[57];
						sendRoleId = temp[59] == null ? "" : temp[59];
						agencyId = temp[60] == null ? "" : temp[60];
						branchId = temp[61] == null ? "" : temp[61];
						agentId = temp[62] == null ? "" : temp[62];
						intCountryCode = temp[63] == null ? "" : temp[63];
						intCurrencyCode  = temp[64] == null ? "" : temp[64];
						convRate  = temp[57] == null ? "" : temp[57]; // temp[65] == null ? "" : temp[65];
						intAmount  = temp[56] == null ? "" : temp[56];
						programCode 	= temp[26] == null ? "" : temp[26];
					}

					Logger.log("RecoProcessing Refund Started for rgtn :"+ (String)txnData.get(x)+": intConvRate :"+intConvRate+": convRate : " + convRate, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, strGroupId);

					RGUtil rg = new RGUtil();
					String p_noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, strGroupId);

					Logger.log("RecoProcessing Refund Started for rgtn :"+ (String)txnData.get(x)+": p_noopDay :"+p_noopDay+":", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, strGroupId);
						
					ArrayList userData = new ArrayList();

					userData.add(strGroupId);//0
					userData.add((String)txnData.get(x+4));//1 //send user ID 
					userData.add((String)txnData.get(x+4));//2 ///being passed empty
					userData.add(sendRoleId);//3 //roleId
					userData.add((String)txnData.get(x));//4 //rgtn 

					userData.add((String)txnData.get(x+8));//5 //txnRefNo
					userData.add("");//6
					userData.add(agencyId);//7 //agencyId
					userData.add(branchId);//8 //branchId
					userData.add(agentId);//9 //agentId					
					userData.add(sendCountryCode);//10				
					userData.add(sendCurrencyCode);//11				
					userData.add(recvCountryCode);//12			
					userData.add(recvCurrencyCode);//13		
					userData.add(intCountryCode);//14 //intCountryCode
					userData.add(intCurrencyCode);//15 //intCurrencyCode

					if(!"".equals((String)txnData.get(x+12)) && null != (String)txnData.get(x+12))
						userData.add((String)txnData.get(x+12));//16 //refundAmount
					else
						userData.add(((String)txnData.get(x+9)));//16 //sendAmount
					
					//userData.add(((String)txnData.get(x+9)));//16 //sendAmount
					userData.add(convRate);//17 //convRate
					userData.add(intAmount);//18 //intAmount
					userData.add(intConvRate);//19 //intConvRate

					userData.add((String)txnData.get(x+2));//20//statusCode

					userData.add((String)txnData.get(x+11));//21//subStatusCode
					userData.add(""); //22
					userData.add((String)txnData.get(x+11));//23//subStatusCode
					userData.add("Y"); //24 sendMail

					userData.add((String)txnData.get(x+4));//25 ///sendUserId
					userData.add("RF"); //26 p_txnType
					userData.add(p_noopDay); //27
					userData.add((String)txnData.get(x+2)); //28
					userData.add(programCode); //29
					userData.add(((String)txnData.get(x+9)));//30 //sendAmount

					Logger.log("groupId:"+strGroupId + "\n p_noopDay :"+ p_noopDay +"\n sendUserId :"+ userData.get(1)+ "\n login Id :"+ userData.get(2)  + " userData : " + userData,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					
					String NEFTRefundRes = "";
					String collStatus = "FAIL";
					
					if("NEFT".equals((String)txnData.get(x+14)))
					{
						try
						{
							Logger.log("inside neft block :"+(String)txnData.get(x) ,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
							
							ArrayList accDisbStatusData = new ArrayList();
							accDisbStatusData.add(strGroupId); //groupId
							accDisbStatusData.add((String)txnData.get(x));	//rgtn
							
							String accDisbStatus = "N";
							
							accDisbStatus = checkTxnDisbStatus(accDisbStatusData);
							
							Logger.log("checkTxnDisbStatus : " + accDisbStatus + " : " +strGroupId+ " : " +  (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO,strGroupId);
							
							if(accDisbStatus.equals("S"))
							{
								NEFTRefundRes = refundNEFTTxn(strGroupId,(String)txnData.get(x));
							}
							else
							{
								NEFTRefundRes = "SUCCESS";
							}
							
							Logger.log("NEFTRefundRes :"+ NEFTRefundRes ,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling refund neft for rgtn :"+ (String)txnData.get(x)+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, strGroupId);
						}
						
						if("SUCCESS".equals(NEFTRefundRes))
						{
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","NEFT reversal success");
							//accounting entry
							ArrayList accEntryStatusData = new ArrayList();
							accEntryStatusData.add((String)userData.get(0)); //groupId
							accEntryStatusData.add((String)userData.get(4));	//rgtn
							
							String accEntryStatus = "N";
							String cdciInterationalStatus = "";
							ArrayList accTransferData = new ArrayList();
							
							accEntryStatus = checkTxnCollAccountingStatus(accEntryStatusData);
							
							Logger.log("accounting entry status : " + accEntryStatus + " : " + (String)userData.get(0) + " : " +  (String)userData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
							
							ArrayList txnReverseData = new ArrayList();
							TransactionQueries txnQuriesCntrl = new TransactionQueries();
							try
							{
								txnReverseData = txnQuriesCntrl.getTransactionDtl((String)userData.get(0), "", (String)userData.get(4));
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)userData.get(4)+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
							}
							
							String feeTxnAmt = "", convSendAmount = "", purposeCode = "", sendModeCode = "", sendAccNo = "";
							
							if(null != txnReverseData && txnReverseData.size() >0)
							{
								String [] temp	= (String [])txnReverseData.get(0);
								
								feeTxnAmt			= temp[80] == null ? "" : temp[80];
								programCode			= temp[26] == null ? "" : temp[26];
								convSendAmount		= temp[87] == null ? "" : temp[87];
								purposeCode			= temp[93] == null ? "" : temp[93];
								sendModeCode		= temp[8] == null ? "" : temp[8];
								sendAccNo			= temp[45] == null ? "" : temp[45];
							}
							
							if(accEntryStatus.equals("Y"))
							{
								try
								{	
									accTransferData.add((String)userData.get(1)); //sendUserId
									accTransferData.add((String)userData.get(4));	//rgtn
									accTransferData.add((String)userData.get(16));//txnAmt
									accTransferData.add((String)userData.get(16));//authNum
									accTransferData.add((String)userData.get(11));//currency
									accTransferData.add((String)userData.get(5));//txnRefNo
									accTransferData.add(feeTxnAmt);//feeTxnAmt
									accTransferData.add(convSendAmount);//convSendAmount
									accTransferData.add(sendModeCode);//sendModeCode
									accTransferData.add(programCode);//programCode
									accTransferData.add(purposeCode);//purposeCode
																	
									cdciInterationalStatus =  callCDCIIntegrationTransaction((String)userData.get(0), accTransferData, sendAccNo,  "");
									
									Logger.log( " cdciInterationalStatus : "+ cdciInterationalStatus +" for groupid :"+ (String)userData.get(0) + " : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
								}
								catch(Throwable t)
								{	
									Logger.log("Error while calling callCDCIIntegrationTransaction", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
								}
								
								//update txnCollstatus
								int accountingResult = -1;
								try
								{
									collStatus = cdciInterationalStatus.split("~")[0];
									
									accTransferData = new ArrayList();
									accTransferData.add((String)userData.get(0));
									accTransferData.add((String)userData.get(4));	//rgtn
									accTransferData.add(collStatus);
									accTransferData.add("");
									
									if("SUCCESS".equals(collStatus))
										accountingResult = updateTxnCollStatus(accTransferData);
								}
								catch(Throwable t)
								{	
									Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
								}
								
								Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + (String)userData.get(0) + " : " +  (String)userData.get(4), "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", null, Logger.INFO, (String)userData.get(0));
								Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","CDCI collection success");
							}
							else
							{
								collStatus = "SUCCESS";
								
								Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","CDCI collection already done");
							}	
						}
						else
						{
							String [] temp1 = new String[2];
							
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","NEFT Reversal fail");
						}	
					}
					else
					{
						//accounting entry
						ArrayList accEntryStatusData = new ArrayList();
						accEntryStatusData.add((String)userData.get(0)); //groupId
						accEntryStatusData.add((String)userData.get(4));	//rgtn
						
						String accEntryStatus = "N";
						String cdciInterationalStatus = "";
						ArrayList accTransferData = new ArrayList();
						
						accEntryStatus = checkTxnCollAccountingStatus(accEntryStatusData);
						
						Logger.log("accounting entry status : " + accEntryStatus + " : " + (String)userData.get(0) + " : " +  (String)userData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
						
						ArrayList txnReverseData = new ArrayList();
						TransactionQueries txnQuriesCntrl = new TransactionQueries();
						try
						{
							txnReverseData = txnQuriesCntrl.getTransactionDtl((String)userData.get(0), "", (String)userData.get(4));
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)userData.get(4)+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
						}
						
						String feeTxnAmt = "", convSendAmount = "", purposeCode = "", sendModeCode = "", sendAccNo = "";
						
						if(null != txnReverseData && txnReverseData.size() >0)
						{
							String [] temp	= (String [])txnReverseData.get(0);
							
							feeTxnAmt			= temp[80] == null ? "" : temp[80];
							programCode			= temp[26] == null ? "" : temp[26];
							convSendAmount		= temp[87] == null ? "" : temp[87];
							purposeCode			= temp[93] == null ? "" : temp[93];
							sendModeCode		= temp[8] == null ? "" : temp[8];
							sendAccNo			= temp[45] == null ? "" : temp[45];
						}
						
						if(accEntryStatus.equals("Y"))
						{
							try
							{	
								accTransferData.add((String)userData.get(1)); //sendUserId
								accTransferData.add((String)userData.get(4));	//rgtn
								accTransferData.add((String)userData.get(16));//txnAmt
								accTransferData.add((String)userData.get(16));//authNum
								accTransferData.add((String)userData.get(11));//currency
								accTransferData.add((String)userData.get(5));//txnRefNo
								accTransferData.add(feeTxnAmt);//feeTxnAmt
								accTransferData.add(convSendAmount);//convSendAmount
								accTransferData.add(sendModeCode);//sendModeCode
								accTransferData.add(programCode);//programCode
								accTransferData.add(purposeCode);//purposeCode
																
								cdciInterationalStatus =  callCDCIIntegrationTransaction((String)userData.get(0), accTransferData, sendAccNo,  "");
								
								Logger.log( " cdciInterationalStatus : "+ cdciInterationalStatus +" for groupid :"+ (String)userData.get(0) + " : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling callCDCIIntegrationTransaction", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
							}
							
							//update txnCollstatus
							int accountingResult = -1;
							try
							{
								collStatus = cdciInterationalStatus.split("~")[0];
								
								accTransferData = new ArrayList();
								accTransferData.add((String)userData.get(0));
								accTransferData.add((String)userData.get(4));	//rgtn
								accTransferData.add(collStatus);
								accTransferData.add("");
								
								if("SUCCESS".equals(collStatus))
									accountingResult = updateTxnCollStatus(accTransferData);
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)userData.get(0));
							}
							
							Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + (String)userData.get(0) + " : " +  (String)userData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)userData.get(0));
						
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","CDCI collection Success");
						}
						else
						{
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","CDCI collection already done");
							collStatus = "SUCCESS";
						}
					}	

					
					if("SUCCESS".equals(collStatus))
					{
						ArrayList<String> refundData = new ArrayList<String>();
						String refundResponse = "";
						
						refundData.add(strGroupId);
						refundData.add((String)txnData.get(x+4));
						refundData.add((String)txnData.get(x+4));
						refundData.add(sendRoleId);
						refundData.add((String)txnData.get(x));		
						refundData.add((String)txnData.get(x+8));
						
						if(!"".equals((String)txnData.get(x+12)) && null != (String)txnData.get(x+12))
							refundData.add(((String)txnData.get(x+12)).replaceAll("\\.",""));//16 //refundAmount
						else
							refundData.add(((String)txnData.get(x+9)).replaceAll("\\.",""));//16 //sendAmount
						
						//refundData.add(((String)txnData.get(x+9)).replaceAll("\\.",""));
						refundData.add(sendCurrencyCode);
						
						Logger.log("RecoProcessing Ended for rgtn :"+(String)txnData.get(x)+": for groupId :"+strGroupId+": refundData :"+refundData+":", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, strGroupId);

						try
						{
							refundResponse = refundGlobalPayTxn(refundData);
						}
						catch(Throwable t)
						{
							Logger.log("Error: Record Not Updated. txnData : " + refundData, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
						}
						
						Logger.log("refundResponse refundData : " + refundData  + " refundResponse : " + refundResponse, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						
						if("S".equals(refundResponse))	
						{	
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","GPAY Refund Suceess");
							int updateResult = -1;
							/*try
							{
								updateResult = updateGlobalPayRespData(refundData);
								
								Logger.log("updateResult refundData : " + refundData  + " updateResult : " + updateResult, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
							}
							catch(Throwable t)
							{
								Logger.log("Error: Record Not Updated. txnData : " + refundData, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.ERROR);
							}*/
							
							p_noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, strGroupId);
									
							Logger.log("groupId:"+strGroupId + "\n p_noopDay :"+ p_noopDay +"\n sendUserId :"+ userData.get(1)+ "\n login Id :"+ userData.get(2)  + " userData : " + userData ,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
								
							status		= (String)txnData.get(x+2);
							recvNickName= (String)txnData.get(x+6);
							
							delQry		= new StringBuffer();
		
							delQry.append(" DELETE FROM  TransactionStatusDetails ");
							delQry.append("	WHERE 								");
							delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'U' )		");
							delQry.append("	AND	recordStatus		= 'A'		");
		
							quries.add(delQry.toString());
		
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
					
							params.add((String)txnData.get(x));
							paramTypes.add(0);
							
							paramsList.add(params);
							paramTypesList.add(paramTypes);
		
							Logger.log("Delete Unauthorised :checker  Approves record "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
		
							updQry		= new StringBuffer();
		
							updQry.append(" UPDATE  TransactionStatusDetails SET	");
							updQry.append("		recordStatus		= 'A',		");
							updQry.append("		authorizedBy		= ? ,		");
							updQry.append("		authorizedDate		= GETDATE(),");
							updQry.append("		refundDate			= GETDATE()	");
							updQry.append("	WHERE 								");
							updQry.append("		rgtn				= ?			");
							updQry.append("	AND	recordStatus		= 'U'		");
		
							quries.add(updQry.toString());
		
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
					
							params.add((String)txnData.get(0));
							paramTypes.add(0);
							params.add((String)txnData.get(x));
							paramTypes.add(0);
							
							paramsList.add(params);
							paramTypesList.add(paramTypes);
							
							updQry		= new StringBuffer(); //For debit card txn to be move to 307
							
							updQry.append(" UPDATE  TransactionStatusDetails SET");
							updQry.append("		refundDate			= GETDATE(),");
							updQry.append("		refundBy			= ?,		");
							updQry.append("		statusCode			= '307',	");	
							updQry.append("		authorizedBy		= ? ,		");
							updQry.append("		authorizedDate		= GETDATE(),");	
							updQry.append("		recordStatus		= 'A' 		");
							updQry.append("	WHERE 								");
							updQry.append("		rgtn				= ?			");
							
							quries.add(updQry.toString());
							
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
					
							params.add((String)txnData.get(0));
							paramTypes.add(0);
							params.add((String)txnData.get(0));
							paramTypes.add(0);
							params.add((String)txnData.get(x));
							paramTypes.add(0);
							
							paramsList.add(params);
							paramTypesList.add(paramTypes);
		
							Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						
							try 
							{
								Logger.log("groupDisbGlobalPayRefundCheckerAction Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
								insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
								Logger.log("updateResult insertResult : " + insertResult , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
								
							}
							catch (Throwable t) 
							{
								Logger.log("Error in updateDisbFileDownloadChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
								insertResult = -1;
							}

							if (insertResult != -1)
							{
								status		= (String)txnData.get(x+2);
								recvNickName= (String)txnData.get(x+6);
								programCode = (String)txnData.get(x+7);
								
								if(!programCode.equals("FERINST"))
								{
									//Send Transaction Booked Mail and SMS
									EventHandler eh = new EventHandler();
									eh.setGroupId((String)txnData.get(1)); //Group Id
									eh.setUserId((String)txnData.get(x+4));
									eh.setLoginId((String)txnData.get(x+5));
									eh.setRgtn((String)txnData.get(x));

									eh.setEventName("MAIL_TXN_STATUS_"+status);
									eh.raiseEvent();

									eh.setEventName("SMS_TXN_STATUS_"+status);
									eh.raiseEvent();

									if(status.equals("203") || status.equals("204") || status.equals("403") || status.equals("404")) //Amount Delivered for DC and DD
									{
										if(recvNickName.equalsIgnoreCase("JustRechargeIt")) 
										{
											eh.setEventName("MAIL_MERCH_TXN_STATUS_203");
											eh.raiseEvent();
										}
										else
										{
											eh.setEventName("MAIL_TXN_STATUS_RECV_"+status);
											eh.raiseEvent();

											eh.setEventName("SMS_TXN_STATUS_RECV_"+status);
											eh.raiseEvent();
										}
									}			
								}
								else
								{
									Logger.log("FERINST txn - no mail : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);	
								}
							}
							
							updateResult = -1;
							
							try
							{	
								updateResult = updateTransactionCancelStatusForRefund(userData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling adminProcessing for rgtn :"+ (String)txnData.get(x)+": with status :"+status+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, strGroupId);
							}
							
							Logger.log("updateTransactionCancelStatusForRefund updateResult :"+updateResult + "\n p_noopDay :"+ p_noopDay +"\n sendUserId :"+ userData.get(1)+ "\n login Id :"+ userData.get(2)  + " userData : " + userData ,"TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						
							Logger.logEvent(strGroupId,"","",(String)txnData.get(x),"208","Processing","Limit update done");

							if (insertResult != -1)
							{
								String [] temp1 = new String[3];
								
								temp1 [0] = (String)txnData.get(x+9);
								temp1 [1] = "Record modified successfully-"+(String)txnData.get(x+8);
								temp1 [2] = (String)txnData.get(x);
								reportData.add(temp1);
							}
							else
							{
								String [] temp1 = new String[3];
								
								temp1 [0] = (String)txnData.get(x+9);
								temp1 [1] = "Record modification failed-"+(String)txnData.get(x+8);
								temp1 [2] = (String)txnData.get(x);
								reportData.add(temp1);
							}
						}
						else
						{
							String [] temp1 = new String[3];
							
							temp1 [0] = (String)txnData.get(x+9);
							temp1 [1] = "Record modification Failed - GP Reversal fail"+(String)txnData.get(x+8);
							temp1 [2] = (String)txnData.get(x);
							reportData.add(temp1);
						}	
						
					}
					else
					{
						String [] temp1 = new String[3];
						
						temp1 [0] = (String)txnData.get(x+9);
						temp1 [1] = "Record modification Failed -"+(String)txnData.get(x+8);
						temp1 [2] = (String)txnData.get(x);
						reportData.add(temp1);
					}	
				}
				//Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
			insertResult = -1;
		}
		
		return reportData;
	}

	public int updateGlobalPayRespData(ArrayList refundData)
	{
			ArrayList quries		= new ArrayList();
			ArrayList<ArrayList<Object>> paramsList  = new ArrayList<ArrayList<Object>>();
			ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
			
	
			//Logger.log("Started Refund process : groupId : " + groupId + "  sendUserId: " + sendUserId + "  rgtn : " + rgtn + " sendAmount : " + sendAmount, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
	
			StringBuffer updQry				= new StringBuffer();
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			boolean errFlag = false;
			int updateResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)refundData.get(0));
	
	
			updQry.append(" UPDATE  TransactionStatusDetails SET	");
			updQry.append("		refundDate			= " + currentdatetime + ", ");
			updQry.append("		refundBy			= '-7',		");
			updQry.append("		refundUlId			= '-33',	");
			updQry.append("		statusCode			= '307',	");  //refund
			updQry.append("		authorizedBy		= ? ,		");
			updQry.append("		authorizedDate		= " + currentdatetime + ",  ");	
			updQry.append("		recordStatus		= 'A' 		");
			updQry.append("	WHERE 								");
			updQry.append("		rgtn				= ?			");
	
			params.add("-7");
			paramTypes.add(0);
			params.add((String)refundData.get(4));
			paramTypes.add(0);
		
			quries.add(updQry);
			paramsList.add(params);
			paramTypesList.add(paramTypes);								
	
		try 
		{
			Logger.log("errFlag : " + errFlag  + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			
			if(!errFlag)
			{
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)refundData.get(0));
				Logger.log("updateResult updateResult : " + updateResult , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			}
		}
		catch (Throwable t) 
		{
			errFlag = true;
			Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords" + " : " + (String)refundData.get(0) + " : " +  (String)refundData.get(4), "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
			updateResult = -1;
		}	
		return updateResult;
	}
	
	public String getGroupMandteReturnAccount(String groupId, String mandateCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String vostroAcc				= "";
		
		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		countryCode,	    ");
		query.append("		mandateCode,		");
		query.append("		accountNo	,		");
		query.append("		returnAccountNo		");
		query.append(" FROM						");
		query.append("		GroupCountryMandate ");
		query.append(" WHERE 					");
		query.append("	   groupId = ?	    	");
		query.append(" AND isActive = 'Y'	    ");
		query.append(" AND mandateCode = ?	    ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(mandateCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryWiseMandte","Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		if(null != result && result.size() >0)
		{
			String temp[] = (String [])result.get(0);
			vostroAcc	= temp[4];
		}
		
		return vostroAcc;
	}

	public String checkTxnDisbStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		String collectionLeg1Status	= "N";
		
		query		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		query.append(" SELECT 	disbLeg1Status			");
		query.append(" FROM TxnDisbursmentStatus 		");
		query.append(" WHERE	rgtn	= ?				");		
		
		params.add((String)statusData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query,params, paramTypes,(String)statusData.get(0));

			if(result != null && result.size() > 0)
			{
					collectionLeg1Status	= ((String [])result.get(0))[0];
					
					if(null == collectionLeg1Status)
						collectionLeg1Status = "N";
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in checkTxnDisbStatus", "updateTransactionCancelStatus.java", "updateTransactionCancelStatus", t, Logger.CRITICAL, (String)statusData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return collectionLeg1Status;
	}
	
	public int updateTxnReconMaker1(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		StringBuffer rgtnList		                 = new StringBuffer();
		String [] calRecvAmtData					 = null;
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;
		Map promoBenefitsMap 						 = new HashMap();	
		PromoCode promoCodeObj 						 = new PromoCode();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		errFlagG = false;
		
		try
		{			
			/* PROMO CODE GET DATA*/
			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+8)
				{
					rgtnList.append((String)txnData.get(x) + ",");
				}
				
				promoBenefitsMap = promoCodeObj.getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1), (String)txnData.get(1));//promoCodeObj #2
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling getPromoBenefitsData.", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));	
			}
			/* PROMO CODE GET DATA END*/
			
			//Get the Service Tax Details
			try
			{
				serviceTaxData = getGroupServiceTaxBreakUpDetails((String)txnData.get(1), (String)txnData.get(2), (String)txnData.get(3), (String)txnData.get(5), (String)txnData.get(6)); //Group Id, Send Country Code, Send Currency Code, Recv Country Code, Recv Currency Code
			}
			catch (Throwable t) 
			{
				errFlagG = true;
				Logger.log("Error in serviceTaxData :: Service Tax Group Id : " + (String)txnData.get(1) + "   Send Country Code : " + (String)txnData.get(2) + "  Send Currency Code : " +  (String)txnData.get(3) + "  Recv Country Code : " +  (String)txnData.get(5) + " Recv Currency Code : " + (String)txnData.get(6), "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			}
			//End Get the Service Tax Details

			for(int x=dataArrayStart; x < txnData.size(); x = x+8)
			{
				//Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);	
				
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					//Logger.log("inside Status Code 201 for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);				

					try
					{
						calRecvAmtData = calculateReceivingAmount((String)txnData.get(0), (String)txnData.get(1), (String)txnData.get(x), (String)txnData.get(x+2), (String)txnData.get(x+3), promoBenefitsMap); //Admin Login Id, Group Id, rgtn, Status Code, Amount, promoBenefitsMap
					}
					catch (Throwable t) 
					{
						errFlagG = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
					}
				}

				if(((String)txnData.get(x+1)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  TransactionStatusDetails	");
					insQry.append("		(rgtn,							");
					insQry.append("		recordStatus,					");
					insQry.append("		statusCode,						");
					insQry.append("		subStatusCode,					");
					insQry.append("		amtArrived,						");
					insQry.append("		amtArrivedDate,					");
					insQry.append("		amtCalculated,					");
					insQry.append("		payAmount,						");
					insQry.append("		payDate,						");
					insQry.append("		conversionRate,					");
					insQry.append("		groupTxnSpread,					");
					insQry.append("		rgTxnSpread,					");
					insQry.append("		merchTxnSpread,					");
					insQry.append("		totalspread,					");
					insQry.append("		spreadFlatPercFlag,				");
					insQry.append("		conversionRateApplied,			");
					
					insQry.append("		txnSpread1,						");
					insQry.append("		txnSpread2,						");
					
					insQry.append("		serviceTaxAmt,					");
					insQry.append("		eduCessTaxAmt,					");
					insQry.append("		highEduCessTaxAmt,				");
					insQry.append("		statusRemarks,					");
					insQry.append("		mandatetype,					");
					insQry.append("		updatedBy,						");
					insQry.append("		updatedDate,					");
					insQry.append("		authorizedBy,					");
					insQry.append("		authorizedDate)					");
					insQry.append("		SELECT 							");
					insQry.append("			  rgtn, 					");
					insQry.append("		      'U',						");
					insQry.append("		      ? ,						"); //status
					insQry.append("		      subStatusCode,			");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						insQry.append("	?,  "); //	      amtArrived,				
						insQry.append("	" + currentdatetime + ",  "); //	      amtArrivedDate,			
						insQry.append("	?,  "); //	      amtCalculated,			
						insQry.append("	?,  "); //	      payAmount,				
						insQry.append("	" + currentdatetime + ",  "); //	      payDate,					
						insQry.append("	?,  "); //	      conversionRate,			
						insQry.append("	?,  "); //	      groupTxnSpread,			
						insQry.append("	?,  "); //	      rgTxnSpread,				
						insQry.append("	?,  "); //	      merchTxnSpread,				
						insQry.append("	?,  "); //	      totalspread,				
						insQry.append("	?,  "); //	      spreadFlatPercFlag,	
						insQry.append("	?,  "); //	      conversionRateApplied,
						
						insQry.append("	?,  "); //	      txnSpread1
						insQry.append("	?,  "); //	      txnSpread2
						
						insQry.append("	?,  "); //	      serviceTaxAmt,	
						insQry.append("	?,  "); //	      eduCessTaxAmt,	
						insQry.append("	?,  "); //	      highEduCessTaxAmt,	
					}
					else
					{
						insQry.append("		      amtArrived,				");
						insQry.append("		      amtArrivedDate,			");
						insQry.append("		      amtCalculated,			");
						insQry.append("		      payAmount,				");
						insQry.append("		      payDate,					");
						insQry.append("		      conversionRate,			");
						insQry.append("		      groupTxnSpread,			");
						insQry.append("		      rgTxnSpread,				");
						insQry.append("		      merchTxnSpread,			");
						insQry.append("		      totalspread,				");
						insQry.append("		      spreadflatPercFlag,		");
						insQry.append("		      conversionRateApplied,	");
						
						insQry.append("			  txnSpread1,				");
						insQry.append("			  txnSpread2,				");
						
						insQry.append("		      serviceTaxAmt,			");
						insQry.append("		      eduCessTaxAmt,			");
						insQry.append("		      highEduCessTaxAmt,		");
					}

					insQry.append("		      ? ,						");
					insQry.append("		      mandatetype,				");
					insQry.append("		      ? ,						"); //updatedBy
					insQry.append("		      " + currentdatetime + ",				");	
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  TransactionStatusDetails	");
					insQry.append("		WHERE							");		
			        insQry.append("			  rgtn			= ?			");
			        insQry.append("		AND	  recordStatus	= 'A'		");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);

					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						params.add((String)txnData.get(x+3));
						paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);						
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);						
						
						params.add(calRecvAmtData[12]);
						paramTypes.add(0);
						params.add(calRecvAmtData[13]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
					}
					
					params.add((String)txnData.get(x+7));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateTxnReconMaker : "+ insQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,		");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						updQry.append("	amtArrived			= ? ,  ");			//	      amtArrived,				
						updQry.append("	amtArrivedDate		= " + currentdatetime + " ,  ");	//	      amtArrivedDate,			
						updQry.append("	amtCalculated		= ? ,  ");			//	      amtCalculated,			
						updQry.append("	payAmount			= ? ,  ");			//	      payAmount,				
						updQry.append("	payDate				= " + currentdatetime + " ,  ");	//	      payDate,					
						updQry.append("	conversionRate		= ? ,  ");			//	      conversionRate,			
						updQry.append("	groupTxnSpread		= ? ,  ");			//	      groupTxnSpread,			
						updQry.append("	rgTxnSpread			= ? ,  ");			//	      rgTxnSpread,				
						updQry.append("	merchTxnSpread		= ? ,  ");			//	      merchTxnSpread,				
						updQry.append("	totalspread			= ? ,  ");			//	      totalspread,				
						updQry.append("	spreadFlatPercFlag	= ? ,  ");			//	      spreadFlatPercFlag,	
						updQry.append("	conversionRateApplied= ? , ");			 //	      conversionRateApplied,	
						
						updQry.append("	txnSpread1			= ? ,  ");			//	      txnSpread1,
						updQry.append("	txnSpread2			= ? ,  ");			//	      txnSpread2,
						
						updQry.append("	serviceTaxAmt		= ? ,  ");			//	      serviceTaxAmt,	
						updQry.append("	eduCessTaxAmt		= ? ,  ");			//	      eduCessTaxAmt,	
						updQry.append("	highEduCessTaxAmt	= ? ,  ");			//	      highEduCessTaxAmt,	
					}

					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= " + currentdatetime + "	");	
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						params.add((String)txnData.get(x+3));
						paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[12]);
						paramTypes.add(0);
						params.add(calRecvAmtData[13]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateTxnReconMaker : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				}
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker updateTxnReconMaker1 errFlag : " + errFlagG + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!errFlagG)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlagG = true;
				Logger.log("Error in updateTxnReconMaker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			errFlagG = true;
			Logger.log("Error in updateTxnReconMaker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			calRecvAmtData = null;
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
			serviceTaxData = null;
		}

		return insertResult;
	}
	
	public int updateTransactionQueueName(String groupId, String rgtn, String logname,String activityName)
	{ 
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();	
		int updateResult 				= -1;
		
		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails SET ");
			updQry.append("		workflowpage	= ?				");
			updQry.append("	WHERE 								");
			updQry.append("		rgtn = ? and recordStatus = 'A'	");

			params.add(activityName);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			
			Logger.log("updateTransactionQueueName :"+updQry+": params :"+params+": updateResult :"+updateResult, "TransactionReconciliation.java", logname, null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionQueueName", "TransactionReconciliation.java", logname, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return updateResult;
	}
	
	public String getTxnDate(String groupId,String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer();
		
		GroupRiskLimit grl = new GroupRiskLimit();
		String limitApplicableFlag = grl.checkLimitApplicableFlag(groupId);
		
		String bookingDate = "";
		
		selectRecordQry.append (" SELECT "+rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz , 105)",groupId)+", 	");
		selectRecordQry.append (" 	"+rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate_tz , 105)",groupId)+" 	");
		selectRecordQry.append (" FROM Transactions a, TxnAmtCollectionStatusDetails b				");
		selectRecordQry.append (" WHERE	a.rgtn =b.rgtn			");
		selectRecordQry.append (" AND	a.rgtn = ?				");
		
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{	
			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{
				String [] temp = (String[])result.get(0);
				
				if(limitApplicableFlag.equals("B"))
				{
					bookingDate =temp[0] == null ? "": temp[0];
				}
				else
				{
					bookingDate =temp[1] == null ? "": temp[1];
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnAmountArrivedDate", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null; 
		}

		return bookingDate;
	}	
	
	public int updateTxnReconciliationChecker(ArrayList txnData)
	{  
			ArrayList quries	                         = new ArrayList();
			ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
			ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
			String limitApplicableFlag 					= "P";
			
			ArrayList<Object> params		= null;
			ArrayList<Integer> paramTypes	= null;
			StringBuffer updQry		        = new StringBuffer();
			StringBuffer delQry		        = new StringBuffer();
			StringBuffer insQry		        = new StringBuffer();
			StringBuffer rgtnList	       	= new StringBuffer();
			int insertResult		        = -1;		
			int dataArrayStart				= 8;
			int srNo						= -1;
			String status					= "";
			Map promoBenefitsMap 			= new HashMap();
			
			com.api.remitGuru.web.controller.PromoCodeController promoCodeObj = new com.api.remitGuru.web.controller.PromoCodeController();
			com.api.remitGuru.web.controller.GroupRiskLimitController grl = new com.api.remitGuru.web.controller.GroupRiskLimitController();
			
			boolean errFlagG = false;
			
			limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(1));
			
			String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
			
			try
			{
				/* PROMO CODE GET DATA*/
				try
				{
					for(int x=dataArrayStart; x < txnData.size(); x = x+11)
					{
						rgtnList.append((String)txnData.get(x) + ",");
					}

					promoBenefitsMap = promoCodeObj.getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1), (String)txnData.get(1));
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling getPromoBenefitsData.", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));	
				}
				/* PROMO CODE GET DATA END*/


				for(int x=dataArrayStart; x < txnData.size(); x = x+11)
				{
					status		= (String)txnData.get(x+2);
					
					if(((String)txnData.get(x+9)).equals("N"))
					{
						delQry		= new StringBuffer();
						
						delQry.append(" DELETE FROM  TransactionStatusDetails ");
						delQry.append("	WHERE 								");
						delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'A' )		");
						delQry.append("	AND	recordStatus		= 'U'		");
		
						quries.add(delQry.toString());
		
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					else
					{	
						delQry		= new StringBuffer();
		
						delQry.append(" DELETE FROM  TransactionStatusDetails ");
						delQry.append("	WHERE 								");
						delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn = ? AND recordStatus = 'U') 			");
						delQry.append("	AND	recordStatus		= 'A'		");
		
						quries.add(delQry.toString());
		
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);
		
						//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
		
						updQry		= new StringBuffer();
		
						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		recordStatus		= 'A',		");
						updQry.append("		statusRemarks			= ? ,		");
						//updQry.append("		updatedBy			= ? ,		");
						//updQry.append("		updatedDate			= " + currentdatetime + ",");
						updQry.append("		authorizedBy		= ? ,		");
						updQry.append("		authorizedDate		= " + currentdatetime + "	");
						updQry.append("	WHERE 								");
						updQry.append("		rgtn				= ?			");
						updQry.append("	AND	recordStatus		= 'U'		");
		
						quries.add(updQry.toString());
		
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add((String)txnData.get(x+10));
						paramTypes.add(0);
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);
		
						Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
						
						Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));	
						
						
						
						if(((String)txnData.get(x+2)).equals("301")) //Transaction Closed
						{
							updQry		= new StringBuffer();
		
							updQry.append(" UPDATE SenderTransactionDetails SET		");
							
							if(limitApplicableFlag.equals("B"))
							{
								updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(x+3)) +",	");
								updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
								updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(x+3)) +",	");
								updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
								updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
								updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
								updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
								updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
								updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(x+3)) +",	");
								updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
								updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(x+3)) +",	");
								updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1,								");
							}
							
							updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
							updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
							updQry.append(" WHERE							");
							updQry.append("		groupId				= ?		"); 
							updQry.append(" AND	userId				= ?		"); 
							//updQry.append(" AND	loginId				= ?		"); 
							updQry.append(" AND	roleId				= ?		");
							updQry.append(" AND	sendCountryCode		= ?		");
							updQry.append(" AND	sendCurrencyCode	= ?		");
							updQry.append(" AND	recvCountryCode		= ?		");
							updQry.append(" AND	recvCurrencyCode	= ?		");
							updQry.append(" AND	sendModeCode		= ?		");
							updQry.append(" AND	programCode			= ?		");
							updQry.append(" AND	pendingTxns > 0				");
							
							quries.add(updQry.toString());
		
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							
							params.add((String)txnData.get(1)); //Group Id
							paramTypes.add(0);
							params.add((String)txnData.get(x+4));  //sendUserId
							paramTypes.add(0);
							//params.add((String)txnData.get(x+5));  //sendLoginId
							//paramTypes.add(0);
							params.add((String)txnData.get(x+6));  //sendRoleId
							paramTypes.add(0);
							params.add((String)txnData.get(2)); //sendCountryCode
							paramTypes.add(0);
							params.add((String)txnData.get(3));
							paramTypes.add(0);
							params.add((String)txnData.get(5)); //recvCountryCode
							paramTypes.add(0);
							params.add((String)txnData.get(6));
							paramTypes.add(0);
							params.add((String)txnData.get(x+7));  //sendModeCode
							paramTypes.add(0);
							params.add((String)txnData.get(x+8));  //programCode
							paramTypes.add(0);
							
							paramsList.add(params);
							paramTypesList.add(paramTypes);
							
							//disable promo for transaction
							updQry		= new StringBuffer();
							
							updQry.append("	UPDATE PromoBenefits SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
							
							quries.add(updQry.toString());
				
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							
							params.add((String)txnData.get(0));
							paramTypes.add(0);
							params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
							paramTypes.add(0);
							params.add((String)txnData.get(x));
							paramTypes.add(0);
				
							paramsList.add(params);
							paramTypesList.add(paramTypes);
						}
					}
				}				

				try 
				{
					Logger.log("TransactionReconciliation Checker errFlag : + " + errFlagG + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					
					if(!errFlagG)
					{
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));	
					}
				}
				catch (Throwable t) 
				{
					errFlagG = true;
					Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
					insertResult = -1;
				}

				if(insertResult == -1)
				{
					quries			= new ArrayList();
					paramsList      = new ArrayList<ArrayList<Object>>();
					paramTypesList	= new ArrayList<ArrayList<Integer>>();
				}	
				
			}
		
			catch(Throwable t)
			{
				errFlagG = true;
				Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
			finally
			{
				delQry            = null;
				updQry            = null;
				quries	          = null;
				params            = null;
				paramTypes        = null;
				paramsList        = null;
				paramTypesList    = null;
			}

			return insertResult;
	}	
	
	public int updateTransactionRefund(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;
		int dataArrayStart				             = 8;
		int srNo						             = -1;
		String status					             = "";
		String recvNickName				             = "";
		String programCode				             = "";

		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+11)
			{
				if("N".equals((String)txnData.get(x+8)))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM TransactionStatusDetails ");
					delQry.append("	WHERE						");
					delQry.append("		rgtn	= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'A' )	");
					delQry.append("	AND	recordStatus	= 'U'	");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusRemarks		= ? 		");
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add("CHECKER_REJ_REMARKS~"+(String)txnData.get(x+9));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else
				{
					status		= (String)txnData.get(x+2);
					recvNickName= (String)txnData.get(x+6);
					
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM TransactionStatusDetails ");
					delQry.append("	WHERE						");
					delQry.append("		rgtn = (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'U' )	");
					delQry.append("	AND	recordStatus	= 'A'	");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET ");
					updQry.append("		recordStatus		= 'A',		");
					updQry.append("		statusRemarks		= ?,		");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= GETDATE()	");
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x+9));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					if(!"303".equals(status))
					{
						updQry		= new StringBuffer();
						
						updQry.append("	UPDATE PromoBenefits SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = GETDATE() WHERE rgtn = ? ");
						
						quries.add(updQry.toString());
			
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add("-33");
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
			
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					
						// Loylty Points Remove
						
						updQry	= new StringBuffer();
						
						updQry.append("	UPDATE TxnLoyaltyDtls SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = GETDATE() WHERE rgtn = ? ");
						
						quries.add(updQry.toString());
			
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add("-33");
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
			
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					
						// Transaction Limit Reset
						if(!status.equals("301"))
						{
							String amtArrivedDate = getTxnDate((String)txnData.get(1), (String)txnData.get(x));
							
							boolean isTodayDate = true,isSameWeekDate = true,isSameMonthDate = true,isSameQuarterDate = true,isSameHalfQuarterDate = true,isSameAnnualYearDate = true;
							
							if(!"".equals(amtArrivedDate))
							{
								isTodayDate = RGUtil.isTodayDate(amtArrivedDate, "dd-MM-yyyy");
								isSameWeekDate = RGUtil.isSameWeekDate(amtArrivedDate, "dd-MM-yyyy");	
								isSameMonthDate = RGUtil.isSameMonthDate(amtArrivedDate, "dd-MM-yyyy");
								isSameQuarterDate = RGUtil.isSameQuarterDate(amtArrivedDate, "dd-MM-yyyy");
								isSameHalfQuarterDate = RGUtil.isSameHalfQuarterDate(amtArrivedDate, "dd-MM-yyyy","Y");
								isSameAnnualYearDate = RGUtil.isSameAnnualYearDate(amtArrivedDate, "dd-MM-yyyy","Y");
							}
							String payAmount = ((String)txnData.get(x+3));
							updQry		= new StringBuffer();
			
							updQry.append(" UPDATE SenderTransactionDetails SET		");
							
							if(isTodayDate)
							{
								updQry.append(" txnAmtDailyLimit = txnAmtDailyLimit - "+ payAmount +", ");
								updQry.append("	dailyTxnNoLimit	= dailyTxnNoLimit - 1,");
							}
							if(isSameWeekDate)
							{
								updQry.append(" txnAmtWeeklyLimit = txnAmtWeeklyLimit		- "+ payAmount +",	");
								updQry.append(" weeklyTxnNoLimit = weeklyTxnNoLimit - 1, ");
							}
							if(isSameMonthDate)
							{
								updQry.append(" txnAmtMonthlyLimit = txnAmtMonthlyLimit	- "+ payAmount +",	");
								updQry.append(" monthlyTxnNoLimit = monthlyTxnNoLimit		- 1, ");
							}
							if(isSameQuarterDate)
							{
								updQry.append(" txnAmtQuarterlyLimit = txnAmtQuarterlyLimit	- "+ payAmount +",	");
								updQry.append(" quarterlyTxnNoLimit = quarterlyTxnNoLimit	- 1, ");
							}
							if(isSameHalfQuarterDate)
							{
								updQry.append(" txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ payAmount +",	");
								updQry.append(" halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1, ");
							}
							if(isSameAnnualYearDate)
							{
								updQry.append(" 	txnAmtAnnualLimit = txnAmtAnnualLimit - "+ payAmount +", ");
								updQry.append(" 	annualTxnNoLimit = annualTxnNoLimit	- 1,	");	
							}
							
							updQry.append(" 	pendingAmt = pendingAmt - "+ payAmount +",	");
							updQry.append(" 	pendingTxns = pendingTxns - 1 "); 	
							updQry.append(" WHERE									");
							updQry.append("		groupId				= ?				"); 
							updQry.append(" AND	userId				= ?				"); 
							updQry.append(" AND	roleId				= ?				");
							updQry.append(" AND	sendCountryCode		= ?				");
							updQry.append(" AND	sendCurrencyCode	= ?				");
							updQry.append(" AND	recvCountryCode		= ?				");
							updQry.append(" AND	recvCurrencyCode	= ?				");
							updQry.append(" AND	sendModeCode		= ?				");
							updQry.append(" AND	programCode			= ?				");
							updQry.append(" AND	pendingTxns > 0						");
			
							quries.add(updQry.toString());
			
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
			
							params.add((String)txnData.get(1)); //Group Id
							paramTypes.add(0);
							params.add((String)txnData.get(x+4));  //sendUserId
							paramTypes.add(0);
							params.add("2");  //sendRoleId
							paramTypes.add(0);
							params.add((String)txnData.get(2)); //sendCountryCode
							paramTypes.add(0);
							params.add((String)txnData.get(3)); //sendCurrencyCode
							paramTypes.add(0);
							params.add((String)txnData.get(4)); //recvCountryCode
							paramTypes.add(0);
							params.add((String)txnData.get(5)); //recvCurrencyCode
							paramTypes.add(0);
							params.add((String)txnData.get(x+10)); //sendModeCode
							paramTypes.add(0);
							params.add((String)txnData.get(x+7)); //programCode
							paramTypes.add(0);
			
							paramsList.add(params);
							paramTypesList.add(paramTypes);
						}
					}
				}
			}

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
				Logger.log("groupDisbStatusUpdateCheckerAction Checker Final Queries : " + quries + "\n paramsList : " + paramsList + "\n insertResult : " + insertResult, "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
			}
			catch(Throwable t) 
			{
				Logger.log("Error in updateDisbFileDownloadChecker", "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
				
				insertResult = -1;
			}

			if(insertResult != -1)
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+11)
				{
					ArrayList dealBookingInfo = new ArrayList();
					ArrayList dealBookingData = new ArrayList(); 

					dealBookingInfo.add((String)txnData.get(1));//groupId
					dealBookingInfo.add("RF"); // eventType
					dealBookingInfo.add((String)txnData.get(x)); //referenceId

					try
					{
						dealBookingData = getDealRefundData(dealBookingInfo);
					}
					catch(Throwable t)
					{
						Logger.log("Error in getdealBookingReportData dealBookingInfo : " + dealBookingInfo, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
					}
					
					Logger.log("dealBookingData : " + dealBookingData, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					
					if(dealBookingData == null || dealBookingData.size() <= 0)
					{
						ArrayList recordData = new ArrayList();
						
						String intConvRate="",agencyId ="",branchId="",agentId="",intCountryCode="",intCurrencyCode="",convRate="",intAmount="", sendCurrencyCode = "",sendRoleId="", sendCountryCode = "", recvCountryCode = "", recvCurrencyCode = "";
						
						try
						{
							recordData = txnQuriesCntrl.getTransactionDtl((String)txnData.get(1), "",(String)txnData.get(x));
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling getTransactionDtl for rgtn :"+(String)txnData.get(x)+":", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL,(String)txnData.get(1));
						}
								
						if(recordData != null && recordData.size() > 0)
						{
							String [] temp	= (String [])recordData.get(0);	
							
							sendCountryCode 	= temp[5] == null ? "" : temp[5];
							sendCurrencyCode 	= temp[6] == null ? "" : temp[6];
							recvCountryCode 	= temp[24] == null ? "" : temp[24];
							recvCurrencyCode 	= temp[25] == null ? "" : temp[25];
							intConvRate = temp[96] == null ? "" : temp[96]; //temp[57] == null ? "" : temp[57];
							sendRoleId = temp[59] == null ? "" : temp[59];
							agencyId = temp[60] == null ? "" : temp[60];
							branchId = temp[61] == null ? "" : temp[61];
							agentId = temp[62] == null ? "" : temp[62];
							intCountryCode = temp[63] == null ? "" : temp[63];
							intCurrencyCode  = temp[64] == null ? "" : temp[64];
							convRate  = temp[57] == null ? "" : temp[57]; // temp[65] == null ? "" : temp[65];
							intAmount  = temp[56] == null ? "" : temp[56];
							programCode 	= temp[26] == null ? "" : temp[26];
						}
						
						RGUtil rg = new RGUtil();
						String p_noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, (String)txnData.get(1));
								
						ArrayList userData = new ArrayList();

						userData.add((String)txnData.get(1));//0
						userData.add((String)txnData.get(x+4));//1 //send user ID 
						userData.add((String)txnData.get(x+4));//2 ///being passed empty
						userData.add(sendRoleId);//3 //roleId
						userData.add((String)txnData.get(x));//4 //rgtn 

						userData.add((String)txnData.get(x+8));//5 //txnRefNo
						userData.add("");//6
						userData.add(agencyId);//7 //agencyId
						userData.add(branchId);//8 //branchId
						userData.add(agentId);//9 //agentId					
						userData.add(sendCountryCode);//10				
						userData.add(sendCurrencyCode);//11				
						userData.add(recvCountryCode);//12			
						userData.add(recvCurrencyCode);//13		
						userData.add(intCountryCode);//14 //intCountryCode
						userData.add(intCurrencyCode);//15 //intCurrencyCode
						userData.add(((String)txnData.get(x+3)));//16 //sendAmount
						userData.add(convRate);//17 //convRate
						userData.add(intAmount);//18 //intAmount
						userData.add(intConvRate);//19 //intConvRate
						userData.add((String)txnData.get(x+2));//20//statusCode
						userData.add("");//21//subStatusCode
						userData.add(""); //22
						userData.add("");//23//subStatusCode
						userData.add("Y"); //24 sendMail
						userData.add((String)txnData.get(x+4));//25 ///sendUserId
						userData.add("RF"); //26 p_txnType
						userData.add(p_noopDay); //27
						userData.add((String)txnData.get(x+2)); //28
						userData.add(programCode); //29
						userData.add(((String)txnData.get(x+3)));//30 //sendAmount
						
						boolean refundFlag = false;
						
						try
						{
							com.api.remitGuru.component.domain.DealBooking dbook = new com.api.remitGuru.component.domain.DealBooking();
							
							refundFlag = dbook.refundTransaction(userData);
						}
						catch(Exception e)
						{
							Logger.log("Error in updateTransactionCancelStatus outer catch", "TransactionReconciliation.java", "TransactionReconciliation",e, Logger.CRITICAL, (String)txnData.get(0));
						}	
					}
						
					status		= (String)txnData.get(x+2);
					
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					eh.setEventName("MAIL_TXN_STATUS_"+status);
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+status);
					eh.raiseEvent();
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadChecker", "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			delQry            = null;
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}

		return insertResult;
	}
	
	public int updateTxnRecon(ArrayList txnData) // This method only to direct update, do not use in maker checker
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		PromoCode promoCodeObj 						= new PromoCode();
		String limitApplicableFlag 					= "P";
		
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry		        = new StringBuffer();
		StringBuffer delQry		        = new StringBuffer();
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer rgtnList	       	= new StringBuffer();
		int insertResult		        = -1;		
		int dataArrayStart				= 8;
		int srNo						= -1;
		String status					= "";
		Map promoBenefitsMap 			= new HashMap();
		
		errFlagG = false;
		
		GroupRiskLimit grl = new GroupRiskLimit();
		
		TransactionQueries txnQrl = new TransactionQueries();
		limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(1));
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			/* PROMO CODE GET DATA*/
			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+10)
				{
					rgtnList.append((String)txnData.get(x) + ",");
				}

				promoBenefitsMap = promoCodeObj.getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1), (String)txnData.get(1));
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling getPromoBenefitsData.", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));	
			}
			/* PROMO CODE GET DATA END*/


			for(int x=dataArrayStart; x < txnData.size(); x = x+10)
			{
				status		= (String)txnData.get(x+2);
				
				delQry		= new StringBuffer();
				
				delQry.append(" DELETE FROM  TransactionStatusDetails ");
				delQry.append("	WHERE 								");
				delQry.append("		rgtn				= ? 		");
				delQry.append("	AND	recordStatus		= 'U'		");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		recordStatus		= 'A',		");
				updQry.append("		statusCode			= ?,		");
				//updQry.append("		updatedBy			= ? ,		");
				//updQry.append("		updatedDate			= " + currentdatetime + ",");
				updQry.append("		authorizedBy		= ? ,		");
				updQry.append("		authorizedDate		= " + currentdatetime + "	");
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	statusCode in (142)				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add(status);
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));	
				
				if(((String)txnData.get(x+2)).equals("122")) //Transaction File Generated
				{
					Logger.log("inside Status Code 122 for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));				

					if(x == dataArrayStart)
					{	
						Logger.log("Creating file number", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
						
						ArrayList dataAL = new ArrayList();
						dataAL.add((String)txnData.get(0));
						dataAL.add((String)txnData.get(1));
						dataAL.add((String)txnData.get(2));
						dataAL.add((String)txnData.get(3));
					
						srNo = getTxnFileGenerationQuery(dataAL);
						dataAL = null;

						Logger.log("File number Generated srNo : " + srNo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
					}
					
					ArrayList txnFileGenerationDtlQuery = new ArrayList();

					txnFileGenerationDtlQuery = getTxnFileGenerationDetailQuery(srNo, (String)txnData.get(x), (String)txnData.get(x+3), (String)txnData.get(1));

					if(txnFileGenerationDtlQuery != null)
					{
						Logger.log("Transaction File Generated insert Query : "+ (String)txnFileGenerationDtlQuery.get(0) +  "  \n  params : "  + (ArrayList)txnFileGenerationDtlQuery.get(1) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

						quries.add((String)txnFileGenerationDtlQuery.get(0));
						paramsList.add((ArrayList)txnFileGenerationDtlQuery.get(1));
						paramTypesList.add((ArrayList)txnFileGenerationDtlQuery.get(2));
					}
					
					txnFileGenerationDtlQuery = null;
				}
				else if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					
					if(limitApplicableFlag.equals("P"))
					{
						updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,								");
						updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,								");
						updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1,								");
					}
					
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					//updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					updQry.append(" AND	sendModeCode		= ?		");
					updQry.append(" AND	programCode			= ?		");
					updQry.append(" AND	pendingTxns > 0				");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					//params.add((String)txnData.get(x+5));  //sendLoginId
					//paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					params.add((String)txnData.get(x+7));  //sendModeCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+8));  //programCode
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					/* Refer a Friend Check
					Step 1: check if txn of the logged in user is the first txn
					Step 2: if yes check if he is a referral
					Step 3: if yes then insert record in statement table
					*/			
					
					RGUtil rgutil = new RGUtil();
					String txnSrNo = rgutil.getSrNoFromRGTN((String)txnData.get(x),(String)txnData.get(2));

					int txnCount = 0;
					ArrayList txnStatusData = new ArrayList();
					
					txnStatusData.add((String)txnData.get(1));
					txnStatusData.add((String)txnData.get(x+4));// For Transaction
					txnStatusData.add((String)txnData.get(2));
					txnStatusData.add((String)txnData.get(3));
					txnStatusData.add((String)txnData.get(5));
					txnStatusData.add((String)txnData.get(6));
					
					try
					{
						txnCount  = txnQrl.getDeliveredTxnStatusCount(txnStatusData);		
					}
					catch(Throwable t)
					{
						Logger.log("Error in getDeliveredTxnStatusCount", "TransactionReconciliation.java", "TransactionReconciliation.java", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					Logger.log("RGTN : " + ((String)txnData.get(x))+ " txnCount success : "+txnCount, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
					
					//if(txnSrNo.equals("0001"))
					if(txnCount == 0)
					{
						Logger.log("inside refer friend for RGTN : " + ((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
						insQry = new StringBuffer();
						String amount = "0.00";
						String redeemFlag = "N";
						boolean ispromoActive = false;
						Referral refer = new Referral();

						//Step 1  : Get if promo is defined or active for following form RAF~GB~GBP~IN~INR
						ArrayList promoDtls = promoCodeObj.getPromoMasterDetails("RAF~" + (String)txnData.get(2) + "~" +(String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" +(String)txnData.get(6) ,(String)txnData.get(1));
						
						//Step 2 : If promo is defined then check if entry is made in PromoBenefits table, else make redeemable flag as Y and amount as defined.
						if(promoDtls != null && promoDtls.size() > 0)
						{
							Logger.log("inside 1 : " +((String[])promoDtls.get(0))[0]+ "\t"+((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
							
							ArrayList value = (ArrayList) promoBenefitsMap.get((String)txnData.get(x));
							if(value != null && value.size() > 0)
							{
								for(int j=0;j<value.size();j++)
								{
									String [] temp = (String [])value.get(j);
									Logger.log("in map:"+(String)txnData.get(x) + " = " + temp[1] + "\t" + ((String[])promoDtls.get(0))[0], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
									if(temp[1].equals(((String[])promoDtls.get(0))[0]))
									{
										ispromoActive = true;
										break;
									}
								}
							}						  
							
							//Step 3 : If entry made in PromoBenefits table then make redeemable flag as Y and amount as defined, else set amount to  0 and redeemable flag as N
							if(ispromoActive)
							{
								Logger.log("inside 2 "  , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
								ArrayList referralData = new ArrayList();
								ArrayList referPointsDtls = new ArrayList();
								
								referralData.add((String)txnData.get(1));
								referralData.add("T");// For Transaction
								referralData.add((String)txnData.get(2));
								referralData.add((String)txnData.get(3));
								referralData.add((String)txnData.get(5));
								referralData.add((String)txnData.get(6));
								
								try{
									referPointsDtls  = refer.getCreditPoints(referralData);		
								}
								catch(Throwable t)
								{
									Logger.log("Error in getCreditPoints", "TransactionReconciliation.java", "TransactionReconciliation.java", t, Logger.CRITICAL, (String)txnData.get(1));
								}
								
								if(referPointsDtls != null && referPointsDtls.size() > 0)
								{
									Logger.log("inside 3 : " + ((String[])referPointsDtls.get(0))[1], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
									amount = ((String[])referPointsDtls.get(0))[1];
									redeemFlag = "Y";
								}
							}
							else
							{
								amount = "0.00";
								redeemFlag = "N";
							}
						}
						else
						{
							ArrayList referralData = new ArrayList();
							ArrayList referPointsDtls = new ArrayList();
							
							referralData.add((String)txnData.get(1));
							referralData.add("T");// For Transaction
							referralData.add((String)txnData.get(2));
							referralData.add((String)txnData.get(3));
							referralData.add((String)txnData.get(5));
							referralData.add((String)txnData.get(6));
							
							try{
								referPointsDtls  = refer.getCreditPoints(referralData);		
							}
							catch(Throwable t)
							{
								Logger.log("Error in getCreditPoints", "TransactionReconciliation.java", "TransactionReconciliation.java", t, Logger.CRITICAL, (String)txnData.get(1));
							}
							
							if(referPointsDtls != null && referPointsDtls.size() > 0)
							{
								amount = ((String[])referPointsDtls.get(0))[1];
								redeemFlag = "Y";
							}
						}

						insQry.append(" INSERT INTO referrerstatement (					");
						insQry.append("		groupId,									");   
						insQry.append("		userId,										");   
						insQry.append("		loginId,									");  
						insQry.append("		referralId,									");   
						insQry.append("		eventDate,									"); 
						insQry.append("		eventType,									");  
						insQry.append("		eventNo,									");				         
						insQry.append("		particulars,								");  
						insQry.append("		claimType,									");
						insQry.append("		currencycode,								");				
						insQry.append("		amount,										");
						insQry.append("		canRedeem,									");
						insQry.append("     createdBy,									");                
						insQry.append("     createdDate,								");   
						insQry.append("     updatedBy,									");    
						insQry.append("     updatedDate)			                    "); 
						insQry.append("     SELECT 										");
						insQry.append("     	referrerGroupId, 						");
						insQry.append("     	referrerUserId, 						");
						insQry.append("     	referrerLoginId, 						");
						insQry.append("     	referralId, 							");
						insQry.append("     	" + currentdatetime + ", 								");
						insQry.append("     	'T', 									");
						insQry.append("     	?, 										");
						insQry.append("     	'', 									");
						insQry.append("     	'C',									");
						insQry.append("     	?,	 									");
						insQry.append("      	?,										");
						insQry.append("     	?,										");
						insQry.append("     	?,										");
						insQry.append("     	" + currentdatetime + ",								");
						insQry.append("     	?,										");
						insQry.append("     	" + currentdatetime + "  								");
						insQry.append("     FROM 										");
						insQry.append("     	ReferralDetails 						");
						insQry.append("     WHERE 										");
						insQry.append("     	referrerGroupid			= ? 			");
						insQry.append("     AND UPPER(referralEmailId)	= ? 			");
						insQry.append("     AND status					= 'R'			"); 	
						
						quries.add(insQry.toString());
						
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);				
						params.add((String)txnData.get(6));//recv currency code
						paramTypes.add(0);
						
						params.add(amount);//amount
						paramTypes.add(0);
						params.add(redeemFlag);//redeemFlag
						paramTypes.add(0);
						
						params.add((String)txnData.get(x+5));// created by
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));// updatedBy
						paramTypes.add(0);
						params.add((String)txnData.get(1));
						paramTypes.add(0);
						params.add(((String)txnData.get(x+5)).toUpperCase());// login id
						paramTypes.add(0);
						
						Logger.log("generateTransactionQueries Refer a Friend : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Update status as transacted in referralDetails table
						updQry		= new StringBuffer();

						updQry.append(" UPDATE ReferralDetails SET					");
						updQry.append("		status			= 'T', 					");
						updQry.append("		updatedDate		= " + currentdatetime + "				");
						updQry.append("	WHERE 										");
						updQry.append("		referralId			IN					");
						updQry.append("		(SELECT referralId FROM ReferrerStatement");
						updQry.append("		WHERE									");
						updQry.append("			eventNo			= 	? )				");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	

						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Update redeem flag for registration also
						updQry		= new StringBuffer();

						updQry.append(" UPDATE referrerstatement SET					");
						updQry.append("		canRedeem			= ?,					");
						updQry.append("		updatedDate		= " + currentdatetime + "					");
						updQry.append("	WHERE 											");
						updQry.append("		referralId			IN						");
						updQry.append("		(SELECT referralId FROM ReferrerStatement	");
						updQry.append("		WHERE										");
						updQry.append("			eventNo			= 	? )					");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(redeemFlag);//redeemFlag
						paramTypes.add(0);
						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	

						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					//Code to redeem the refer friend points
					
					ArrayList promoBenefitsAL = new ArrayList();
					
					try
					{
						promoBenefitsAL = (ArrayList)promoBenefitsMap.get(((String)txnData.get(x)));
						Logger.log(" promoBenefitsAL : " + promoBenefitsAL.size() + "  ---  rgtn : " + ((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("Error in promoBenefitsMap", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(promoBenefitsAL != null && promoBenefitsAL.size() > 0)
					{
						for(int i=0; i < promoBenefitsAL.size(); i++)
						{	
							String [] temp	= (String [])promoBenefitsAL.get(i);
							String lpPromoName = "LP~" + (String)txnData.get(2) + "~" + (String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" + (String)txnData.get(6) ;

							if(temp[7].contains("RAF-"))//promo code
							{
								Logger.log("in if>>>"+temp[7], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

								insQry = new StringBuffer();
								insQry.append(" INSERT INTO ReferrerStatement (					");
								insQry.append("		groupId,									");   
								insQry.append("		userId,										");   
								insQry.append("		loginId,									");  
								insQry.append("		referralId,									");   
								insQry.append("		eventDate,									"); 
								insQry.append("		eventType,									");  
								insQry.append("		eventNo,									");				    
								insQry.append("		particulars,								");  
								insQry.append("		claimType,									");
								insQry.append("		currencycode,								");				
								insQry.append("		amount,										");
								insQry.append("		canRedeem,									");
								insQry.append("     createdBy,									");                
								insQry.append("     createdDate,								");   
								insQry.append("     updatedBy,									");    
								insQry.append("     updatedDate)			                    "); 
								if ("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(1)))) 
								    insQry.append(" SELECT            ");
								 else 
								    insQry.append(" SELECT   TOP 1  ");
								insQry.append("     	referrerGroupId, 						");
								insQry.append("     	referrerUserId, 						");
								insQry.append("     	referrerLoginId, 						");
								insQry.append("     	referralId, 							");
								insQry.append("     	" + currentdatetime + ", 								");
								insQry.append("     	'T', 									");
								insQry.append("     	?, 										");
								insQry.append("     	'', 									");
								insQry.append("     	'D',									");
								insQry.append("     	?,	 									");
								insQry.append("     	?,										");
								insQry.append("     	'Y',									");
								insQry.append("     	?,										");
								insQry.append("     	" + currentdatetime + ",								");
								insQry.append("     	?,										");
								insQry.append("     	" + currentdatetime + "  								");
								insQry.append("     FROM 										");
								insQry.append("     	ReferralDetails 						");
								insQry.append("     WHERE 										");
								insQry.append("     	referrerGroupid			= ? 			");
								insQry.append("     AND UPPER(referrerLoginId)	= ? 			");
								insQry.append("     AND status					= 'T'			"); 
								
								if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
									insQry.append(" FETCH First 1 rows only ");
								else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
									insQry.append(" LIMIT 1 ");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //rgtn
								paramTypes.add(0);				
								params.add((String)txnData.get(6));//recv currency code
								paramTypes.add(0);	
								params.add(temp[4]);//amount
								paramTypes.add(0);

								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								params.add((String)txnData.get(1));//referrerGroupid
								paramTypes.add(0);
								params.add(((String)txnData.get(x+5)).toUpperCase());// login id
								paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Refer a Friend Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);	
							}
							else if(temp[7].contains("LP-"))
							{				
								int lpFactor = 1;
								double lpPoints = 0;// Take from property file
								if(Double.parseDouble(temp[4])== 2500)
										lpFactor = 1;
								else if(Double.parseDouble(temp[4])== 6000)
										lpFactor = 2;
								else if(Double.parseDouble(temp[4])== 10000)
									lpFactor = 3;								
									
								lpPoints = 2500 * lpFactor;

								insQry = new StringBuffer();

								insQry.append(" INSERT INTO LoyaltyPointStatement (				");
								insQry.append("		groupId,									");//0   
								insQry.append("		userId,										");//1
								insQry.append("		loginId,									");//2
								insQry.append("		eventDate,									");//3
								insQry.append("		eventType,									");//4
								insQry.append("		eventNo,									");//5
								insQry.append("		particulars,								");//6
								insQry.append("		claimType,									");//7
								insQry.append("		currencycode,								");//8
								insQry.append("		points,										");//9
								insQry.append("		amount,										");//10
								insQry.append("		canRedeem,									");//11
								insQry.append("     createdBy,									");//12
								insQry.append("     createdDate,								");//13
								insQry.append("     updatedBy,									");//14
								insQry.append("     updatedDate) VALUES (	                    ");//15
								insQry.append("     ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?," + currentdatetime + ",?," + currentdatetime + ")  "); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));  //sendLoginId
								paramTypes.add(0);
								params.add("T");  //eventType
								paramTypes.add(0);
								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add(""); //particulars
								paramTypes.add(0);	
								params.add("D");  //claimType
								paramTypes.add(0);
								params.add((String)txnData.get(6));//currency code
								paramTypes.add(0);
								params.add(lpPoints);  //points
								paramTypes.add(4);
								params.add(temp[4]);//amount
								paramTypes.add(0);
								params.add("Y");  //canRedeem
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							else if(temp[7].equalsIgnoreCase("LPREEDEM") && ((String)txnData.get(1)).equals("RXM"))
							{

								// reedem points update
								insQry = new StringBuffer();

								insQry.append(" update TxnLoyaltyDtls 		");			
								insQry.append(" SET canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND sendUserId = ?          ");
								//insQry.append(" AND sendLoginId = ?         ");
								insQry.append(" AND claimType = 'D'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'RED'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								//params.add((String)txnData.get(x+5));  //sendLoginId
								//paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							
							if(temp[8].equalsIgnoreCase(lpPromoName) && temp[3].equalsIgnoreCase("LP"))
							{
								insQry = new StringBuffer();

								insQry.append(" INSERT INTO LoyaltyPointStatement (				");
								insQry.append("		groupId,									");//0   
								insQry.append("		userId,										");//1
								insQry.append("		loginId,									");//2
								insQry.append("		eventDate,									");//3
								insQry.append("		eventType,									");//4
								insQry.append("		eventNo,									");//5
								insQry.append("		particulars,								");//6
								insQry.append("		claimType,									");//7
								insQry.append("		currencycode,								");//8
								insQry.append("		points,										");//9
								insQry.append("		amount,										");//10
								insQry.append("		canRedeem,									");//11
								insQry.append("     createdBy,									");//12
								insQry.append("     createdDate,								");//13
								insQry.append("     updatedBy,									");//14
								insQry.append("     updatedDate) VALUES (	                    ");//15
								insQry.append("     ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?," + currentdatetime + ",?," + currentdatetime + ")  "); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));  //sendLoginId
								paramTypes.add(0);
								params.add("T");  //eventType
								paramTypes.add(0);
								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add(""); //particulars
								paramTypes.add(0);	
								params.add("C");  //claimType
								paramTypes.add(0);
								params.add((String)txnData.get(6));//currency code
								paramTypes.add(0);
								params.add(temp[4]);  //points
								paramTypes.add(0);
								params.add((String)txnData.get(x+3));//txn amount
								paramTypes.add(0);
								params.add("Y");  //canRedeem
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							
							
							if(temp[8].equalsIgnoreCase("RXM_LP_All_Loyalty_Points") && temp[3].equalsIgnoreCase("LP") && ((String)txnData.get(1)).equals("RXM"))
							{
								// earn points update
								insQry = new StringBuffer();

								insQry.append(" UPDATE TxnLoyaltyDtls 		");			
								insQry.append(" SET canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND sendUserId = ?          ");
								//insQry.append(" AND sendLoginId = ?         ");
								insQry.append(" AND claimType = 'C'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'ERN'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								//params.add((String)txnData.get(x+5));  //sendLoginId
								//paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							
							Logger.log("outside refered txn temp[7]: " + temp[7] + "  temp[3] : " + temp[3], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

							if(temp[8].equalsIgnoreCase("RXM_Reward_On_Referral") && temp[3].equalsIgnoreCase("LP") && ((String)txnData.get(1)).equals("RXM"))
							{
								// Referral earn points update
								insQry = new StringBuffer();

								insQry.append(" update TxnLoyaltyDtls 		");			
								insQry.append(" set canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND claimType = 'C'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'REF'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
						}
					}

					//Update status to Processed in TxnAmtCollectionStatusDetails table
					updQry		= new StringBuffer();

					updQry.append(" UPDATE TxnAmtCollectionStatusDetails SET	");
					updQry.append("		status			= 'P',					");
					updQry.append("		processBy		= ?,					");
					updQry.append("		processDate		= " + currentdatetime + "				");
					updQry.append("	WHERE 										");
					updQry.append("		rgtn			= ?						");
					updQry.append("	AND	status			= 'A'					");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)txnData.get(0)); //process By
					paramTypes.add(0);
					params.add(((String)txnData.get(x))); //rgtn
					paramTypes.add(0);	

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					/* referenceNoQuery =	" UPDATE TxnAchDtls	 SET referenceNumber	= '"+refNo+"'  WHERE rgtn			= "+rgtn; */

					/* MAILER ON AMT ARRIVED*/
				}
				else if(((String)txnData.get(x+2)).equals("301")) //Transaction Closed
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					
					if(limitApplicableFlag.equals("B"))
					{
						updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
						updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
						updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
						updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1,								");
					}
					
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					//updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					updQry.append(" AND	sendModeCode		= ?		");
					updQry.append(" AND	programCode			= ?		");
					updQry.append(" AND	pendingTxns > 0				");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					//params.add((String)txnData.get(x+5));  //sendLoginId
					//paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					params.add((String)txnData.get(x+7));  //sendModeCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+8));  //programCode
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					//disable promo for transaction
					updQry		= new StringBuffer();
					
					updQry.append("	UPDATE PromoBenefits SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
					
					quries.add(updQry.toString());
		
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
		
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else if(((String)txnData.get(x+2)).equals("302")) //Transaction Bounced
				{
					updQry		= new StringBuffer();

					String txnBouncedCharges = EnvProperties.getValue("ACH_BOUNCE_CHARGES", (String)txnData.get(1)) == null ? "0.00" : EnvProperties.getValue("ACH_BOUNCE_CHARGES", (String)txnData.get(1));

					updQry.append(" UPDATE Sender SET		");
					updQry.append(" 	txnBounced			= txnBounced + 1,	");
					updQry.append(" 	txnBouncedCharges	= txnBouncedCharges + ?	");
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					updQry.append(" AND	loginId				= ?		"); 
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add(txnBouncedCharges); //Txn Bounced Charges
					paramTypes.add(0);
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));  //sendLoginId
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
		}				

		try 
		{
			Logger.log("TransactionReconciliation Checker errFlag : + " + errFlagG + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			
			if(!errFlagG)
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				
				if(status.equals("122")) //Transaction File Generated
				{
					insertResult = srNo; 
				}
			}
		}
		catch (Throwable t) 
		{
			errFlagG = true;
			Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}

		if(insertResult == -1)
		{
			int revertResult = -1;
			
			quries			= new ArrayList();
			paramsList      = new ArrayList<ArrayList<Object>>();
			paramTypesList	= new ArrayList<ArrayList<Integer>>();

			if(status.equals("122")) //Transaction File Generated
			{						
				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM TransferFileGeneration							");
				delQry.append(" WHERE srno IN (												");
				delQry.append(" 		SELECT a.srno										");
				delQry.append("			FROM TransferFileGeneration a						");		
				delQry.append(" 		LEFT OUTER JOIN TransferFileGenerationDetails b		");
				delQry.append(" 		ON a.srno = b.srno									");	
				delQry.append(" 		WHERE b.srno  IS null)								");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
				
				//Logger.log("Status Code 122 Exception Query : "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				try 
				{
					//Logger.log("TransactionReconciliation Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

					revertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
				catch (Throwable t) 
				{
					errFlagG = true;
					Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
					revertResult = -1;
				}
			}			

		}	
		else
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+10)
			{
				//Send Transaction Booked Mail and SMS
				EventHandler eh = new EventHandler();
				eh.setGroupId((String)txnData.get(1)); //Group Id
				eh.setUserId((String)txnData.get(x+4));
				eh.setLoginId((String)txnData.get(x+5));
				eh.setRgtn((String)txnData.get(x));

				Logger.log("(String)txnData.get(1) : "+ (String)txnData.get(1)+" (String)txnData.get(x+5) "+(String)txnData.get(x+5) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO, (String)txnData.get(1));
				

				eh.setEventName("MAIL_TXN_STATUS_"+(String)txnData.get(x+2));
				eh.raiseEvent();

				eh.setEventName("SMS_TXN_STATUS_"+(String)txnData.get(x+2));
				eh.raiseEvent();
				
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					eh.setEventName("MAIL_TXN_STATUS_RECV_"+(String)txnData.get(x+2));
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_RECV_"+(String)txnData.get(x+2));
					eh.raiseEvent();
				}

				}
			}
		}
		catch(Throwable t)
		{
			errFlagG = true;
			Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry            = null;
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}

		return insertResult;
	}
}
