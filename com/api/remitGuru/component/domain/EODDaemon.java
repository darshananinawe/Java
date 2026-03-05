/*
 * @(#)EODDaemon.java	13-July-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.AlfaNowIntegrations;
import com.api.remitGuru.component.util.AlfaNowPayoutAgentDeamon;
import com.api.remitGuru.component.util.AutoPromoDeactivationDaemon;
import com.api.remitGuru.component.util.CarApiDeamon;
import com.api.remitGuru.component.util.ComplianceWhitelistDaemon;
import com.api.remitGuru.component.util.DailySFTPUploadMonthTxnReportDaemon;
import com.api.remitGuru.component.util.DailyTxnReportSFTPUploadDaemon;
import com.api.remitGuru.component.util.DealBalanceUpdateDaemon;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MoneygramGFFPDaemon;
import com.api.remitGuru.component.util.OTPReconDeamon;
import com.api.remitGuru.component.util.ProcessNEFTTransactions;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.ReferralBonusDeamon;
import com.api.remitGuru.component.util.RequestMoneyDueDateExpiredReminderDaemon;
import com.api.remitGuru.component.util.RequestMoneyDueDateReminderDaemon;
import com.api.remitGuru.component.util.TransactionProcessReportDailyDaemon;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			EODDaemon

*  Class Description:	This class use to manage EODDaemon details.

*  Methods List:   
*   
       public int deactivateGroup();
       
       public int resetCustomerRiskLimits();
       
       public int setForceChangePassword();
       
       public int deadTansactionBox();
       
       public int sendRPReminderMail();
       
       public int sendScheduleTxnReminderMail();
       
       public int deletePageFlowData();
       
       public static void main(String[] args);
       
       public void agentLowBalAlertEmail(String groupId)
      
	 						
*  Method Description:	

*  Version:				1.00, 13-July-2012

*  Author:				Manasi
*/

public final class EODDaemon{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	/**
	 *	Default no parameter constructor
	 */

	public EODDaemon(){

		repository = new SQLRepository();
	}
	
	public int deactivateGroup(String groupId)
	{
		int updateResult	= -1;					
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF DEACTIVATE GROUP********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry.append(" UPDATE  GroupMaster SET											");
		updQry.append("		isActive = 'N'												");
		updQry.append("	WHERE 															");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("		TO_DATE(validTo, 'DD-MM-YY') <= TO_DATE(SYSDATE, 'DD-MM-YY') ");
		} else {
			updQry.append("		validTo  <=	" + rgUtil.convertDateFormat("CONVERT(date, GETDATE(),5)", groupId) + " ");
		}
		updQry.append("	AND	isActive = 'Y'												");
		updQry.append("	AND	groupId = ?													");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in deactivateGroup updQry : " + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by deactivateGroup	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END  OF DEACTIVATE GROUP********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : DEACTIVATE GROUP\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}
	
	public int resetCustomerRiskLimits(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF RESET CUSTOMER RISK LIMITS********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry = getResetCustomerRiskLimitsQueryForOracle();
		} else {
		
		updQry.append(" UPDATE SenderTransactionDetails SET										");
		updQry.append("		dailyTxnNoLimit = 0,												");
		updQry.append("		txnAmtDailyLimit = 0,												");	
		updQry.append("		weeklyTxnNoLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(WEEKDAY,GETDATE()) = 2)								");  
		updQry.append("		THEN																");   
		updQry.append("			0																");   
		updQry.append("		ELSE																");   
		updQry.append("			weeklyTxnNoLimit												");   
		updQry.append("		END),																");
		updQry.append("		txnAmtWeeklyLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(WEEKDAY,GETDATE()) = 2)								");  
		updQry.append("		THEN																");   
		updQry.append("			0																");   
		updQry.append("		ELSE																");   
		updQry.append("			txnAmtWeeklyLimit												");   
		updQry.append("		END),																");	
		updQry.append("		monthlyTxnNoLimit =													");
		updQry.append("(CASE																	");  
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(DAY,GETDATE()) = 1)									"); 
		updQry.append("		THEN																");  
		updQry.append("			0																");  
		updQry.append("		ELSE																");  
		updQry.append("			monthlyTxnNoLimit												");  
		updQry.append("		END),																");
		updQry.append("		txnAmtMonthlyLimit =												");
		updQry.append("(CASE																	");  
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(DAY,GETDATE()) = 1)									"); 
		updQry.append("		THEN																");  
		updQry.append("			0																");  
		updQry.append("		ELSE																");  
		updQry.append("			txnAmtMonthlyLimit												");  
		updQry.append("		END),																");
		updQry.append("		quarterlyTxnNoLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN(																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0104) 	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0110)	");	
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			quarterlyTxnNoLimit												"); 
		updQry.append("		END),																");
		updQry.append("		txnAmtQuarterlyLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN(																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0104) 	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0110)	");	
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtQuarterlyLimit											"); 
		updQry.append("		END),																");
		updQry.append("		halfyearlyTxnNoLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			((REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0110' ELSE '0107' END from GroupServices  where groupId = ?))	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))) "); 
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			halfyearlyTxnNoLimit											"); 
		updQry.append("		END),																");
		updQry.append("		txnAmtHalfyearlyLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			((REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0110' ELSE '0107' END from GroupServices  where groupId = ?))	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?)))	"); 
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtHalfyearlyLimit											"); 
		updQry.append("		END),																");
		updQry.append("		annualTxnNoLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))		");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			annualTxnNoLimit												"); 
		updQry.append("		END),																");

		updQry.append("		txnAmtAnnualLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))		");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtAnnualLimit												"); 
		updQry.append("		END)																");

		updQry.append("	WHERE																	");
		updQry.append("		groupId = ?															");
		//updQry.append("		groupId IN(															");		
		//updQry.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')				");
		
		}
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try		
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in resetCustomerRiskLimits", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + updateResult, "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by resetCustomerRiskLimits	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF RESET CUSTOMER RISK LIMITS********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : RESET CUSTOMER RISK LIMITS\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;

	}
	
	public int resetReceiverRiskLimits(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF RESET RECEIVER RISK LIMITS********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			//updQry = getResetCustomerRiskLimitsQueryForOracle();
		} else {
		
		updQry.append(" UPDATE ReceiverTransactionDetails SET									");
		updQry.append("		dailyTxnNoLimit = 0,												");
		updQry.append("		txnAmtDailyLimit = 0,												");	
		updQry.append("		weeklyTxnNoLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(WEEKDAY,GETDATE()) = 2)								");  
		updQry.append("		THEN																");   
		updQry.append("			0																");   
		updQry.append("		ELSE																");   
		updQry.append("			weeklyTxnNoLimit												");   
		updQry.append("		END),																");
		updQry.append("		txnAmtWeeklyLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(WEEKDAY,GETDATE()) = 2)								");  
		updQry.append("		THEN																");   
		updQry.append("			0																");   
		updQry.append("		ELSE																");   
		updQry.append("			txnAmtWeeklyLimit												");   
		updQry.append("		END),																");	
		updQry.append("		monthlyTxnNoLimit =													");
		updQry.append("(CASE																	");  
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(DAY,GETDATE()) = 1)									"); 
		updQry.append("		THEN																");  
		updQry.append("			0																");  
		updQry.append("		ELSE																");  
		updQry.append("			monthlyTxnNoLimit												");  
		updQry.append("		END),																");
		updQry.append("		txnAmtMonthlyLimit =												");
		updQry.append("(CASE																	");  
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(DAY,GETDATE()) = 1)									"); 
		updQry.append("		THEN																");  
		updQry.append("			0																");  
		updQry.append("		ELSE																");  
		updQry.append("			txnAmtMonthlyLimit												");  
		updQry.append("		END),																");
		updQry.append("		quarterlyTxnNoLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN(																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0104) 	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0110)	");	
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			quarterlyTxnNoLimit												"); 
		updQry.append("		END),																");
		updQry.append("		txnAmtQuarterlyLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN(																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0104) 	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0110)	");	
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtQuarterlyLimit											"); 
		updQry.append("		END),																");
		updQry.append("		halfyearlyTxnNoLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			((REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0110' ELSE '0107' END from GroupServices  where groupId = ?))	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))) "); 
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			halfyearlyTxnNoLimit											"); 
		updQry.append("		END),																");
		updQry.append("		txnAmtHalfyearlyLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			((REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0110' ELSE '0107' END from GroupServices  where groupId = ?))	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?)))	"); 
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtHalfyearlyLimit											"); 
		updQry.append("		END),																");
		updQry.append("		annualTxnNoLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))		");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			annualTxnNoLimit												"); 
		updQry.append("		END),																");

		updQry.append("		txnAmtAnnualLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))		");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtAnnualLimit												"); 
		updQry.append("		END)																");

		updQry.append("	WHERE																	");
		updQry.append("		groupId = ?															");
		//updQry.append("		groupId IN(															");		
		//updQry.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')				");
		
		}
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try		
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			Logger.log("\n 450 updQry :"+ updQry + " params: "+ params + " updateResult :"+ updateResult , "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in resetCustomerRiskLimits", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("\n 463 Number of records updated	:: " + updateResult, "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("\n 465 Time taken by resetCustomerRiskLimits	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF RESET RECEIVER RISK LIMITS********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : RESET RECEIVER RISK LIMITS\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;

	}
	
	public int setForceChangePassword(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		Logger.log("**********************************START OF SET FORCE CHANGE PASSWORD********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry.append(" UPDATE  UserMaster SET											");
		updQry.append("		eventType			= 'Force Change Password',				");
		updQry.append("		forceChangePassword	= 'Y',									");
		updQry.append("		updatedBy			= '-7',								");
		updQry.append("		updatedDate			= " + currentdatetime + "		");
		updQry.append("	WHERE 															");
		updQry.append("		forceChangePassword = 'N' 									");		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("	AND TO_DATE(nextPasswordChangeDate, 'DD-MM-YY') <= TO_DATE(SYSDATE, 'DD-MM-YY') ");
		} else {
			updQry.append("	AND	nextPasswordChangeDate <= " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)",groupId) + "");
		}
		
		updQry.append("	AND	groupId = ?													");
		//updQry.append("	AND	groupId IN(													");		
		//updQry.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in setForceChangePassword", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by setForceChangePassword	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		Logger.log("**********************************END OF SET FORCE CHANGE PASSWORD********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
	
		logger.append("\n\nDaemon : SET FORCE CHANGE PASSWORD\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");
		
		return updateResult;

	}
	
	public int setDormantAdminUser(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		String ADM_DORMANT_DAYS = EnvProperties.getValue("ADM_DORMANT_DAYS",groupId) == null ? (EnvProperties.getValue("ADM_DORMANT_DAYS") == null ? "90" : EnvProperties.getValue("ADM_DORMANT_DAYS")) : EnvProperties.getValue("ADM_DORMANT_DAYS",groupId);
		
		String ADM_DORMANT_COOLING_DAYS = EnvProperties.getValue("ADM_DORMANT_COOLING_DAYS",groupId) == null ? (EnvProperties.getValue("ADM_DORMANT_COOLING_DAYS") == null ? "6" : EnvProperties.getValue("ADM_DORMANT_COOLING_DAYS")) : EnvProperties.getValue("ADM_DORMANT_COOLING_DAYS",groupId);
		
		String propertyVal = new RGUtil().getPropertyValueFromDBIfAvailable(groupId, "ADM_DORMANT_DAYS", ADM_DORMANT_DAYS + "");
		if (propertyVal != null) ADM_DORMANT_DAYS = propertyVal;

		String ADM_REGISTER_DORMANT_DAYS = EnvProperties.getValue("ADM_REGISTER_DORMANT_DAYS",groupId) == null ? (EnvProperties.getValue("ADM_REGISTER_DORMANT_DAYS") == null ? "10" : EnvProperties.getValue("ADM_REGISTER_DORMANT_DAYS")) : EnvProperties.getValue("ADM_REGISTER_DORMANT_DAYS",groupId);
		
		String propertyValReg = new RGUtil().getPropertyValueFromDBIfAvailable(groupId, "ADM_REGISTER_DORMANT_DAYS", ADM_REGISTER_DORMANT_DAYS + "");
		if (propertyValReg != null) ADM_REGISTER_DORMANT_DAYS = propertyValReg;
		
		Logger.log("**********************************START OF SET DORMANT ADMIN USER ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		/*updQry.append(" UPDATE	UserMaster						");
		updQry.append(" SET	isDormant 		= 'Y',				");

		if(!"HDFC".equals(groupId))
		{
			updQry.append("		isActive		= 'N',				");
		}
		updQry.append("		eventType		= 'Dormant User',	");
		updQry.append("		updatedBy		= '-7',				");
		updQry.append("		updatedDate		= " + currentdatetime + "		");
		updQry.append(" WHERE									");	
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append(" 	(groupId || '-' || userId)			");	
			updQry.append(" 	IN (								");
			updQry.append(" 	SELECT								");
			updQry.append(" 		a.groupId || '-' || a.userId	");
		} else {
			updQry.append(" 	(groupId + '-' + CONVERT(VARCHAR(20),userId))		");	
			updQry.append(" 	IN (								");
			updQry.append(" 	SELECT								");
			updQry.append(" 		a.groupId + '-' + CONVERT(VARCHAR(20),a.userId)	");
		}		
		updQry.append(" 	FROM								");	
		updQry.append(" 		Usermaster a,					");
		updQry.append(" 		UserLoginDetails b				"); 
		updQry.append(" 	WHERE								");
		updQry.append(" 		a.groupId	= b.groupId			");
		updQry.append(" 	AND	a.userId	= b.userId			");
		updQry.append(" 	AND	a.roleId	<> '2'				");
		updQry.append(" 	AND	a.isDormant	= 'N'				");	
		updQry.append(" 	AND	a.groupId	= ?					");
		updQry.append(" 	GROUP BY							");
		updQry.append(" 		a.groupId, a.userId, a.roleId, a.updatedDate	");
		updQry.append(" 	HAVING								");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append(" 	trunc(MAX(b.loginTime)) - trunc(GETDATE())  >  ?	");
			if(!"".equals(ADM_DORMANT_COOLING_DAYS) && null != ADM_DORMANT_COOLING_DAYS)
			{
				updQry.append(" 	OR trunc(a.updatedDate) - trunc(GETDATE())  >  ?	");
			}
		} else {
			updQry.append(" 		DATEDIFF(DAY,MAX(b.loginTime),GETDATE()) > ?	");
			if(!"".equals(ADM_DORMANT_COOLING_DAYS) && null != ADM_DORMANT_COOLING_DAYS)
			{
				updQry.append(" 		AND DATEDIFF(DAY,a.updatedDate,GETDATE()) > ?		");
			}
		}
		
		updQry.append(" 	)									");	
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		
		if(!"".equals(ADM_DORMANT_COOLING_DAYS) && null != ADM_DORMANT_COOLING_DAYS)
		{
			params.add(ADM_DORMANT_COOLING_DAYS);
			paramTypes.add(1);
		}*/
		
		/*updQry.append(" WITH never_logged_in AS (																	");
		updQry.append("     SELECT 																					");
		updQry.append("         u.userid,																			");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("         (SYSDATE - u.registrationdate) AS REG_BUT_NEVER_LOGIN_DATE,						");
		} else {
			updQry.append("			DATEDIFF(day, u.registrationdate, GETDATE()) as REG_BUT_NEVER_LOGIN_DATE,		");
		}
		updQry.append("         CASE 																				");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("             WHEN (SYSDATE - u.registrationdate) > ? THEN 'Y'							");
		} else {
			updQry.append("            	WHEN DATEDIFF(day, u.registrationdate, GETDATE()) > ? THEN 'Y'				");
		}
		if(!"".equals(ADM_DORMANT_COOLING_DAYS) && null != ADM_DORMANT_COOLING_DAYS)
		{
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				updQry.append("             WHEN (SYSDATE - u.updatedDate) > ? THEN 'Y'								");
			} else {
				updQry.append("            WHEN DATEDIFF(day, u.updatedDate, GETDATE()) > ? THEN 'Y'				");
			}
		}
		updQry.append("             ELSE 'N'																		");
		updQry.append("         END AS should_be_locked																");
		updQry.append("     FROM 																					");
		updQry.append("         UserMaster u																		");
		updQry.append("     LEFT JOIN 																				");
		updQry.append("         UserLoginDetails l ON u.userid = l.userid											");
		updQry.append("     WHERE 																					");
		updQry.append("         l.userid IS NULL																	");
		updQry.append("         AND u.roleId <> '2' 																");
		updQry.append("         AND u.isDormant = 'N' 																");
		updQry.append("         AND u.groupId = ?  																	");	
		if("HDFC".equals(groupId))
		{
			updQry.append(" 	AND	u.islocked	= 'N'				");	
			updQry.append(" 	AND	u.isdeleted	= 'N'				");	
			updQry.append(" 	AND	u.isactive	= 'Y'				");	
		}

		updQry.append(" ),																							");
		updQry.append(" logged_in AS (																				");
		updQry.append("     SELECT																					");
		updQry.append("         u.userid,																			");
		updQry.append("         MAX(l.loginTime) AS loginTime,														");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("         (SYSDATE - ?) AS NOT_LOGIN_FOR_MONTH,											");
		} else {
			updQry.append("         DATEADD(day, - ?, GETDATE()) AS NOT_LOGIN_FOR_MONTH,							");
		}
		updQry.append("         CASE 																				");		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {												
			updQry.append("             WHEN MAX(l.loginTime) < (SYSDATE - ?) THEN 'Y'								");
		} else {
			updQry.append("             WHEN MAX(l.loginTime) < DATEADD(day, - ?, GETDATE()) THEN 'Y'				");
		}
		updQry.append("             ELSE 'N'																		");
		updQry.append("         END AS should_be_locked																");
		updQry.append("     FROM 																					");
		updQry.append("         UserMaster u																		");
		updQry.append("     JOIN 																					");
		updQry.append("         UserLoginDetails l ON u.userid = l.userid											");
		updQry.append("     WHERE  																					");
		updQry.append("         u.roleId <> '2' 																	");
		updQry.append("         AND u.isDormant = 'N' 																");
		updQry.append("         AND u.groupId = ?	 																");
		updQry.append("     GROUP BY 																				");
		updQry.append("         u.userid																			");
		updQry.append(" )																							");
		updQry.append(" UPDATE 																						");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("     UserMaster u																		");
			updQry.append(" SET 																					");
			updQry.append("     isDormant = 'Y'	,																	");
			if(!"HDFC".equals(groupId))
			{
				updQry.append("		isActive		= 'N',															");
			}
			updQry.append("		eventType		= 'Dormant User',													");
			updQry.append("		updatedBy		= '-7',																");
			updQry.append("		updatedDate		= " + currentdatetime + "											");
			updQry.append(" WHERE  																					");
			updQry.append("     EXISTS (																			");
			updQry.append("         SELECT 1																		");
			updQry.append("         FROM never_logged_in nli														");
			updQry.append("         WHERE u.userid = nli.userid AND nli.should_be_locked = 'Y'						");
			updQry.append("         UNION ALL																		");
			updQry.append("         SELECT 1																		");
			updQry.append("         FROM logged_in li																");
			updQry.append("         WHERE u.userid = li.userid AND li.should_be_locked = 'Y'						");
			updQry.append("     )																					");
		} else {
			updQry.append("     UserMaster  																		");
			updQry.append("     	SET																				");
			updQry.append("     		isDormant	='Y',															");
			if(!"HDFC".equals(groupId))
			{
				updQry.append("			isActive	= 'N',															");
			}
			updQry.append("		eventType		= 'Dormant User',													");
			updQry.append("		updatedBy		= '-7',																");
			updQry.append("		updatedDate		= " + currentdatetime + "											");
			updQry.append("     	WHERE 																			");
			updQry.append("				COALESCE(never_logged_in.should_be_locked,									");
			updQry.append("				logged_in.should_be_locked) = 'Y'											");
		}

		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		if(!"".equals(ADM_DORMANT_COOLING_DAYS) && null != ADM_DORMANT_COOLING_DAYS)
		{
			params.add(ADM_DORMANT_COOLING_DAYS);
			paramTypes.add(1);
		}
		params.add(groupId);
		paramTypes.add(0);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);
		
		*/
		
		//The final query updated includes  user active not login
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{	
			updQry.append(" UPDATE usermaster u																						");										
			updQry.append(" SET                                                                                             ");
			updQry.append("     isdormant = 'Y',                                                                            ");
			
			if(!"HDFC".equals(groupId))
			{
				updQry.append("			isActive	= 'N',															");
			}
			
			updQry.append("     eventtype = 'Dormant User',                                                                 ");
			updQry.append("     updatedby = '-7',                                                                           ");
			updQry.append("     updateddate = localtimestamp                                                                ");
			updQry.append(" WHERE                                                                                           ");
			updQry.append("     exists (                                                                                    ");
			updQry.append("         SELECT                                                                                  ");
			updQry.append("             1                                                                                   ");
			updQry.append("         FROM                                                                                    ");
			updQry.append("             (                                                                                   ");
			updQry.append("                 SELECT                                                                          ");
			updQry.append("                         u.userid,                                                               ");
			updQry.append("                         MAX(trunc(l.logintime)) AS logintime,                                   ");
			updQry.append("                         trunc(SYSDATE) - ? AS not_login_for_month,                             ");
			updQry.append("                         CASE                                                                    ");
			updQry.append("                                 WHEN MAX(l.logintime) > u.updateddate THEN       		 		");
			updQry.append("                                         case                                                    ");
			updQry.append("                                     WHEN ( trunc(SYSDATE) - MAX(trunc(l.logintime)) ) > ? THEN    ");
			updQry.append("                                         'Y'                                                        ");
			updQry.append("                                     ELSE                                                           ");
			updQry.append("                                         'N'                                                        ");
			updQry.append("                                 END                                                                ");
			updQry.append("                         WHEN ( trunc(SYSDATE) - MAX(trunc(l.logintime)) ) > ?                     ");
			updQry.append("                              AND u.updateddate > MAX(l.logintime) THEN              	 		  ");
			updQry.append("                             CASE                                                                   ");
			updQry.append("                                 WHEN ( trunc(SYSDATE) - trunc(u.updateddate) ) > ? THEN           ");
			updQry.append("                                     'Y'                                                            ");
			updQry.append("                                 ELSE                                                               ");
			updQry.append("                                     'N'                                                            ");
			updQry.append("                             END                                                                    ");
			updQry.append("                         WHEN trunc(u.updateddate) IS NULL THEN                                     ");
			updQry.append("                             CASE                                                                   ");
			updQry.append("                                 WHEN ( trunc(SYSDATE) - MAX(trunc(l.logintime)) ) > ? THEN        ");
			updQry.append("                                     'Y'                                                            ");
			updQry.append("                                 ELSE                                                               ");
			updQry.append("                                     'N'                                                            ");
			updQry.append("                             END                                                                    ");
			updQry.append("                         ELSE                                                                       ");
			updQry.append("                             'N'                                                                    ");
			updQry.append("                     END AS should_be_locked                                                        ");
			updQry.append("                 FROM                                                                               ");
			updQry.append("                     usermaster         u                                                           ");
			updQry.append("                     JOIN userlogindetails   l ON u.userid = l.userid                               ");
			updQry.append("                 WHERE                                                                              ");
			updQry.append("                     u.roleid <> '2'                                                                ");
			updQry.append("                     AND u.isdormant = 'N'                                                          ");
			updQry.append("                         AND u.groupid = ?                                                         ");
			updQry.append("                 GROUP BY                                                                           ");
			updQry.append("                     u.userid,                                                                      ");
			updQry.append("                     u.updateddate                                                                  ");
			updQry.append("             ) li                                                                                   ");
			updQry.append("         WHERE                                                                                      ");
			updQry.append("             u.userid = li.userid                                                                   ");
			updQry.append("             AND li.should_be_locked = 'Y'                                                          ");
			updQry.append("     )                                                                                              ");
			updQry.append("     AND groupid = ?                                                                               ");
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{updQry.append(" WITH logged_in AS (                                                                 ");
		updQry.append("     SELECT                                                                            ");
		updQry.append("         u.userid,                                                                     ");
		updQry.append("         MAX(l.logintime) AS logintime,                                                 ");
		updQry.append("         (CURRENT_DATE - (?)) AS not_login_for_month,                                  ");
		updQry.append("         CASE                                                                          ");
		updQry.append("             WHEN MAX(l.logintime) > u.updateddate THEN                                ");
		updQry.append("                 CASE                                                                  ");
		updQry.append("                     WHEN (CURRENT_DATE - DATE(MAX(l.logintime))) > ? THEN 'Y'        ");
		updQry.append("                     ELSE 'N'                                                          ");
		updQry.append("                 END                                                                   ");
		updQry.append("             WHEN (CURRENT_DATE - DATE(MAX(l.logintime))) > ?                          ");
		updQry.append("                  AND u.updateddate > MAX(l.logintime) THEN                            ");
		updQry.append("                 CASE                                                                  ");
		updQry.append("                     WHEN (CURRENT_DATE - DATE(u.updateddate)) > ? THEN 'Y'           ");
		updQry.append("                     ELSE 'N'                                                          ");
		updQry.append("                 END                                                                   ");
		updQry.append("             WHEN u.updateddate IS NULL THEN                                           ");
		updQry.append("                 CASE                                                                  ");
		updQry.append("                     WHEN (CURRENT_DATE - DATE(MAX(l.logintime))) > ? THEN 'Y'        ");
		updQry.append("                     ELSE 'N'                                                          ");
		updQry.append("                 END                                                                   ");
		updQry.append("             ELSE 'N'                                                                  ");
		updQry.append("         END AS should_be_locked                                                        ");
		updQry.append("     FROM                                                                              ");
		updQry.append("         usermaster u                                                                  ");
		updQry.append("     JOIN                                                                              ");
		updQry.append("         userlogindetails l ON u.userid = l.userid                                     ");
		updQry.append("     WHERE                                                                             ");
		updQry.append("         u.roleid <> '2'                                                               ");
		updQry.append("         AND u.isdormant = 'N'                                                         ");
		updQry.append("         AND u.groupid = ?                                                            ");
		updQry.append("     GROUP BY                                                                          ");
		updQry.append("         u.userid,                                                                     ");
		updQry.append("         u.updateddate                                                                ");
		updQry.append(" )                                                                                    ");

		updQry.append(" UPDATE usermaster um                                                                 ");
		updQry.append(" SET                                                                                  ");
		updQry.append("     isdormant   = 'Y',                                                               ");

		if (!"HDFC".equals(groupId)) {
		    updQry.append("     isactive    = 'N',                                                               ");
		}

		updQry.append("     eventtype   = 'Dormant User',                                                    ");
		updQry.append("     updatedby   = '-7',                                                              ");
		updQry.append("     updateddate = CURRENT_TIMESTAMP                                                  ");
		updQry.append(" FROM logged_in li                                                                    ");
		updQry.append(" WHERE                                                                                ");
		updQry.append("     li.should_be_locked = 'Y'                                                        ");
		updQry.append("     AND um.userid = li.userid                                                        ");
		updQry.append("     AND um.groupid = ?                                                              ");
}
		else
		{
			updQry.append(" WITH logged_in AS (																				");
			updQry.append("     SELECT																					");
			updQry.append("         u.userid,																			");
			updQry.append("				 MAX(l.loginTime) AS loginTime,																																						 ");		
			updQry.append("		         DATEADD(day, - ?, GETDATE()) AS NOT_LOGIN_FOR_MONTH,							                                                                                                     ");
			updQry.append("		         CASE 																						                                                                                         ");
			updQry.append("						 when MAX(l.loginTime) > u.updatedDate  then case when DATEDIFF(day, MAX(l.loginTime), GETDATE()) > ? then 'Y' ELSE 'N' end                                                  ");
			updQry.append("						 when (DATEDIFF(day, MAX(l.loginTime), GETDATE()) > ? and u.updatedDate > MAX(l.loginTime)) then case when DATEDIFF(day, u.updatedDate, GETDATE()) > ? then 'Y' ELSE 'N' end ");
			updQry.append("						 when u.updatedDate is null then case when DATEDIFF(day, MAX(l.loginTime), GETDATE()) > ? then 'Y' ELSE 'N' end                                                              ");
			updQry.append("		             ELSE 'N'																		                                                                                                 ");
			updQry.append("		         END AS should_be_locked				                                                                                                                                             ");
			updQry.append("     FROM 																					");
			updQry.append("         UserMaster u																		");
			updQry.append("     JOIN 																					");
			updQry.append("         UserLoginDetails l ON u.userid = l.userid											");
			updQry.append("     WHERE  																					");
			updQry.append("         u.roleId <> '2' 																	");
			updQry.append("         AND u.isDormant = 'N' 																");
			updQry.append("         AND u.groupId = ?	 																");
			updQry.append("     GROUP BY 																				");
			updQry.append("         u.userid,u.updatedDate																				");
			updQry.append(" )																							");
			
			updQry.append(" UPDATE 																						");
			updQry.append("     UserMaster  																		");
			updQry.append("     	SET																				");
			updQry.append("     		isDormant	='Y',															");
			if(!"HDFC".equals(groupId))
			{
				updQry.append("			isActive	= 'N',															");
			}
			updQry.append("		eventType		= 'Dormant User',													");
			updQry.append("		updatedBy		= '-7',																");
			updQry.append("		updatedDate		= " + currentdatetime + "											");
			updQry.append("     	From logged_in l,usermaster um 											");
			updQry.append("     	 WHERE  groupid = ? and 														");
			updQry.append("				l.should_be_locked = 'Y'													");
			updQry.append("				and um.userid=l.userId														");
		}
		
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_COOLING_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		
		params.add(groupId);
		paramTypes.add(0);
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			if(!(ADM_DORMANT_DAYS.equals("") || ADM_DORMANT_DAYS.equals("-1")))
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
				flag = true;
				Logger.log("setDormantAdminUser method call	::" + updateResult + "\n updQry : " + updQry + "\n params : " + params,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in setDormantAdminUser", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by setDormantAdminUser	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		Logger.log("**********************************END OF SET DORMANT ADMIN USER ********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
	
		logger.append("\n\nDaemon : SET DORMANT ADMIN USER\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");
		
		return updateResult;

	}
	
	public int setRegisteredDormantAdminUser(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		String ADM_REGISTER_DORMANT_DAYS = EnvProperties.getValue("ADM_REGISTER_DORMANT_DAYS",groupId) == null ? (EnvProperties.getValue("ADM_REGISTER_DORMANT_DAYS") == null ? "10" : EnvProperties.getValue("ADM_REGISTER_DORMANT_DAYS")) : EnvProperties.getValue("ADM_REGISTER_DORMANT_DAYS",groupId);
		
		String ADM_DORMANT_COOLING_DAYS = EnvProperties.getValue("ADM_DORMANT_COOLING_DAYS",groupId) == null ? (EnvProperties.getValue("ADM_DORMANT_COOLING_DAYS") == null ? "6" : EnvProperties.getValue("ADM_DORMANT_COOLING_DAYS")) : EnvProperties.getValue("ADM_DORMANT_COOLING_DAYS",groupId);

		String propertyVal = new RGUtil().getPropertyValueFromDBIfAvailable(groupId, "ADM_REGISTER_DORMANT_DAYS", ADM_REGISTER_DORMANT_DAYS + "");
		if (propertyVal != null) ADM_REGISTER_DORMANT_DAYS = propertyVal;

		Logger.log("**********************************START OF SET DORMANT ADMIN USER ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		/*updQry.append(" UPDATE	UserMaster						");
		updQry.append(" SET	isDormant 		= 'Y',				");

		if(!"HDFC".equals(groupId))
		{
			updQry.append("		isActive		= 'N',				");
		}
		updQry.append("		eventType		= 'Dormant User',	");
		updQry.append("		updatedBy		= '-7',				");
		updQry.append("		updatedDate		= " + currentdatetime + "		");
		updQry.append(" WHERE									");	
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append(" 	(groupId || '-' || userId)			");	
			updQry.append(" 	IN (								");
			updQry.append(" 	SELECT								");
			updQry.append(" 		a.groupId || '-' || a.userId	");
		} else {
			updQry.append(" 	(groupId + '-' + CONVERT(VARCHAR(20),userId))		");	
			updQry.append(" 	IN (								");
			updQry.append(" 	SELECT								");
			updQry.append(" 		a.groupId + '-' + CONVERT(VARCHAR(20),a.userId)	");
		}		
		updQry.append(" 	FROM								");	
		updQry.append(" 		Usermaster a					");
		updQry.append(" 	WHERE								");
		updQry.append(" 	 a.roleId	<> '2'					");
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
		{
			updQry.append(" 	AND ((a.groupId || '-' || a.userId) not in (Select (groupId || '-' || userId) from UserLoginDetails)				");
			updQry.append(" 	OR (Select count(b.groupId || '-' || b.userId) from UserLoginDetails b where a.groupid = b.groupId and a.userId = b.userId) = 1)		");

		}
		else
		{
			updQry.append(" 	AND (a.groupId + '-' + CONVERT(VARCHAR(20),a.userId) not in (Select groupId + '-' + CONVERT(VARCHAR(20),userId) from UserLoginDetails)				");
			updQry.append(" 	OR (Select count(b.groupId + '-' + CONVERT(VARCHAR(20),b.userId)) from UserLoginDetails b where a.groupid = b.groupId and a.userId = b.userId) = 1)		");

		}
		updQry.append(" 	AND	a.isDormant	= 'N'				");	
		updQry.append(" 	AND	a.groupId	= ?					");
		updQry.append(" 	GROUP BY							");
		updQry.append(" 		a.groupId, a.userId, a.roleId	");
		updQry.append(" 	HAVING								");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append(" 	trunc(localtimestamp) - trunc(MAX(a.registrationDate))   >  ?	");
		} else {
			updQry.append(" 		DATEDIFF(DAY,MAX(a.registrationDate),GETDATE()) > ?	");
		}
		
		updQry.append(" 	)									");	
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(ADM_REGISTER_DORMANT_DAYS);
		paramTypes.add(1);
		*/
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
		{
			updQry.append(" UPDATE usermaster u                                                                                ");
			updQry.append(" SET                                                                                                ");
			updQry.append("     isdormant = 'Y',                                                                               ");
			if(!"HDFC".equals(groupId))
			{
				updQry.append("			isActive	= 'N',															");
			}
			updQry.append("     eventtype = 'Dormant User',                                                                    ");
			updQry.append("     updatedby = '-7',                                                                              ");
			updQry.append("     updateddate = localtimestamp                                                                   ");
			updQry.append(" WHERE                                                                                              ");
			updQry.append("     exists (                                                                                       ");
			updQry.append("         SELECT                                                                                     ");
			updQry.append("             1                                                                                      ");
			updQry.append("         FROM                                                                                       ");
			updQry.append("             (                                                                                      ");
			updQry.append("                 SELECT                                                                             ");
			updQry.append("                         u.userid,                                                                  ");
			updQry.append("                         ( trunc(SYSDATE) - trunc(u.registrationdate) ) AS reg_but_never_login_date,");
			updQry.append("                         ( trunc(SYSDATE) - trunc(u.updateddate) ) AS reg_but_never_login_date_upda,");
			updQry.append("                         CASE                                                                       ");
			updQry.append("                                 WHEN trunc(u.updateddate) IS NULL THEN                             ");
			updQry.append("                                         case                                                       ");
			updQry.append("                                     WHEN ( trunc(SYSDATE) - trunc(u.registrationdate) ) > ? THEN  ");
			updQry.append("                                         'Y'                                                        ");
			updQry.append("                                     ELSE                                                           ");
			updQry.append("                                         'N'                                                        ");
			updQry.append("                                 END                                                                ");
			updQry.append("                         WHEN ( trunc(u.updateddate) IS NOT NULL                                    ");
			updQry.append("                                AND ( trunc(SYSDATE) - trunc(u.registrationdate) ) > ? ) THEN      ");
			updQry.append("                             CASE                                                                   ");
			updQry.append("                                 WHEN ( trunc(SYSDATE) - trunc(u.updateddate) ) > ? THEN           ");
			updQry.append("                                     'Y'                                                            ");
			updQry.append("                                 ELSE                                                               ");
			updQry.append("                                     'N'                                                            ");
			updQry.append("                             END                                                                    ");
			updQry.append("                         ELSE                                                                       ");
			updQry.append("                             'N'                                                                    ");
			updQry.append("                     END AS should_be_locked                                                        ");
			updQry.append("                 FROM                                                                               ");
			updQry.append("                     usermaster         u                                                           ");
			updQry.append("                     LEFT JOIN userlogindetails   l ON u.userid = l.userid                          ");
			updQry.append("                 WHERE                                                                              ");
			updQry.append("                     l.userid IS NULL                                                               ");
			updQry.append("                     AND u.roleid <> '2'                                                            ");
			updQry.append("                         AND u.isdormant = 'N'                                                      ");
			updQry.append("                             AND u.groupid = ?                                                     ");
			
			if("HDFC".equals(groupId))
			{
				updQry.append(" 				AND	u.islocked	= 'N'																");	
				updQry.append(" 				AND	u.isdeleted	= 'N'																");	
				updQry.append(" 				AND	u.isactive	= 'Y'																");	
			}
	
			updQry.append("             ) nli                                                                                  ");
			updQry.append("         WHERE                                                                                      ");
			updQry.append("             u.userid = nli.userid                                                                  ");
			updQry.append("             AND nli.should_be_locked = 'Y'                                                         ");
			updQry.append("     )                                                                                              ");
			updQry.append("     AND groupid = ?                                                                               ");
			
		}
		else
		{
			updQry.append(" WITH never_logged_in AS (																	");
			updQry.append("     SELECT 																					");
			updQry.append("         u.userid,																			");
			updQry.append("			DATEDIFF(day, u.registrationdate, GETDATE()) as REG_BUT_NEVER_LOGIN_DATE,		");
			updQry.append("			DATEDIFF(day, u.updatedDate, GETDATE()) as REG_BUT_NEVER_LOGIN_DATE_upda,		");
			updQry.append("		         CASE 																																											 ");
			updQry.append("						when u.updatedDate is null then case when DATEDIFF(day, u.registrationdate, GETDATE()) > ? then 'Y' ELSE 'N' end														 ");
			updQry.append("						when (u.updatedDate is not null and DATEDIFF(day, u.registrationdate, GETDATE()) > ?) then case when DATEDIFF(day, u.updatedDate, GETDATE()) > ? then 'Y' ELSE 'N' end   ");
			updQry.append("		             ELSE 'N'																																									 ");	
			updQry.append("		         END AS should_be_locked																																						 ");	
			updQry.append("     FROM 																					");
			updQry.append("         UserMaster u																		");
			updQry.append("     LEFT JOIN 																				");
			updQry.append("         UserLoginDetails l ON u.userid = l.userid											");
			updQry.append("     WHERE 																					");
			updQry.append("         l.userid IS NULL																	");
			updQry.append("         AND u.roleId <> '2' 																");
			updQry.append("         AND u.isDormant = 'N' 																");
			updQry.append("         AND u.groupId = ?  																	");	
			if("HDFC".equals(groupId))
			{
				updQry.append(" 	AND	u.islocked	= 'N'																");	
				updQry.append(" 	AND	u.isdeleted	= 'N'																");	
				updQry.append(" 	AND	u.isactive	= 'Y'																");	
			}
			updQry.append(" )																							");
			updQry.append(" UPDATE 																						");
			updQry.append("     UserMaster  																		");
			updQry.append("     	SET																				");
			updQry.append("     		isDormant	='Y',															");
			if(!"HDFC".equals(groupId))
			{
				updQry.append("			isActive	= 'N',															");
			}
			updQry.append("		eventType		= 'Dormant User',													");
			updQry.append("		updatedBy		= '-7',																");
			updQry.append("		updatedDate		= " + currentdatetime + "											");
			updQry.append("     	From never_logged_in nl,usermaster um 											");
			updQry.append("     	 WHERE  groupid = ? and 														");
			updQry.append("				nl.should_be_locked = 'Y'													");
			updQry.append("				and um.userid=nl.userId														");
		}
		
		params.add(ADM_REGISTER_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_REGISTER_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_COOLING_DAYS);
		paramTypes.add(1);
		
		/*if(!"".equals(ADM_DORMANT_COOLING_DAYS) && null != ADM_DORMANT_COOLING_DAYS)
		{
			params.add(ADM_DORMANT_COOLING_DAYS);
			paramTypes.add(1);
		}*/
		
		params.add(groupId);
		paramTypes.add(0);
		/*params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_COOLING_DAYS);
		paramTypes.add(1);
		params.add(ADM_DORMANT_DAYS);
		paramTypes.add(1);
		
		params.add(groupId);
		paramTypes.add(0);*/
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			if(!(ADM_REGISTER_DORMANT_DAYS.equals("") || ADM_REGISTER_DORMANT_DAYS.equals("-1")))
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
				flag = true;
				Logger.log("setRegisteredDormantAdminUser method call	::" + updateResult + "\n updQry : " + updQry + "\n params : " + params,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);				
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in setRegisteredDormantAdminUser", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by setRegisteredDormantAdminUser	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		Logger.log("**********************************END OF SET REGISTER DORMANT ADMIN USER ********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
	
		logger.append("\n\nDaemon : SET REGISTERD DORMANT ADMIN USER\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");
		
		return updateResult;

	}
	
	//public int deadTansactionBox()
	public int deadTansactionBox(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		boolean flag = false;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		StringBuffer selQry		= new StringBuffer();

		selQry.append("	SELECT a.rgtn, b.statusCode from Transactions a,TransactionStatusDetails b		");
		selQry.append("	WHERE statusCode IN (101,102)													");
		selQry.append(" AND	a.rgtn = b.rgtn												");
		selQry.append(" AND	b.recordStatus ='A'											");
		selQry.append(" AND	a.rgtn IN													");
		selQry.append(" (																");
		selQry.append("		SELECT rgtn FROM Transactions								");
		selQry.append("		WHERE 														");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			selQry.append("		trunc(sysdate) - to_date(to_char(bookingdate, 'DD-MM-RR'),'DD-MM-RR') >= (SELECT NVL(TXNTIMEDOUTDAYS,30) FROM groupServices WHERE groupId = ?) ");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    selQry.append(" EXTRACT(EPOCH FROM (NOW() - bookingDate)) / 3600 >= (SELECT COALESCE(TXNTIMEDOUTDAYS,30) * 24 FROM groupServices WHERE groupId = ?) ");	    
		}
		else
		{
			selQry.append("		 datediff(hour, bookingDate,GETDATE()) ");
			selQry.append("		>= (SELECT TOP 1 ISNULL(TXNTIMEDOUTDAYS,30) *24 FROM groupServices WHERE groupId = ?) ");
			
		}
		
		selQry.append("		AND	sendGroupId = ?		)									");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList","EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			selQry = null;
			params = null;
			paramTypes = null;
		}
		
		Logger.log("deadTansactionBox result :"+result.size()+" for GroupId : "+groupId,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		updQry		= new StringBuffer();
		
		Logger.log("**********************************START OF DEAD TRANSACTION BOX********************************** for GroupId : "+groupId,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry.append(" UPDATE TransactionStatusDetails SET								");
		updQry.append("		statusCode		= '304',									");
		updQry.append("		updatedBy		= '-7',										");
		updQry.append("		updatedDate		= " + currentdatetime + "					");
		updQry.append("	WHERE 															");
		updQry.append("		statusCode IN (101,102)		 								");		
		updQry.append(" AND	rgtn IN														");
		updQry.append(" (																");
		updQry.append("		SELECT rgtn FROM Transactions								");
		updQry.append("		WHERE 										 				");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("		trunc(sysdate) - to_date(to_char(bookingdate, 'DD-MM-RR'),'DD-MM-RR') >= (SELECT NVL(TXNTIMEDOUTDAYS,30) FROM groupServices WHERE groupId = ?) ");
		} else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append(" EXTRACT(EPOCH FROM (NOW() - bookingdate))/3600 >= (SELECT COALESCE(TXNTIMEDOUTDAYS,30)*24 FROM groupServices WHERE groupId = ?) ");
		}
		else
		{
			updQry.append("		datediff(hour, bookingDate,GETDATE()) 				");
			updQry.append("		>= (SELECT TOP 1 ISNULL(TXNTIMEDOUTDAYS,30)*24 FROM groupServices WHERE groupId = ?) ");
			
		}
		
		updQry.append("		AND	sendGroupId = ?											");	
		//updQry.append("		AND	sendGroupId IN(											");		
		//updQry.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		updQry.append(" )																");
		
		//params.add(Integer.parseInt(EnvProperties.getValue("TXN_TIMED_OUT_DAYS")));
		//params.add(Integer.parseInt(EnvProperties.getValue("TXN_TIMED_OUT_DAYS", groupId)));
		params.add(groupId);
		paramTypes.add(0);	
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
			
			if(updateResult > 0 && result != null && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String[] temp = (String[]) result.get(i);
					
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId); //groupId
					eh.setRgtn(temp[0]); //rgtn
					eh.setEventName("MAIL_TXN_STATUS_304");
					eh.raiseEvent();
					
					//Send sms
					eh.setEventName("SMS_TXN_STATUS_304");
					eh.raiseEvent();
				}
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in deadTansactionBox :" + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;	
		}
		
		Logger.log("Number of records updated	:: " + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by deadTansactionBox	::"+ (System.currentTimeMillis() - startTime)+" ms"+"\n\n**********************************END********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF DEAD TRANSACTION BOX********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : DEAD TRANSACTION BOX\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}


	//public int deadTansactionBox_minutesDuration()
	public int deadTansactionBox_minutesDuration(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		boolean flag = false;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		StringBuffer selQry		= new StringBuffer();

		selQry.append("	SELECT a.rgtn, b.statusCode, a.txnrefno from Transactions a,TransactionStatusDetails b		");
		selQry.append("	WHERE statusCode IN (101,102)													");
		selQry.append(" AND	a.rgtn = b.rgtn												");
		selQry.append(" AND	b.recordStatus ='A'											");
		selQry.append(" AND	a.rgtn IN													");
		selQry.append(" (																");
		selQry.append("		SELECT rgtn FROM Transactions								");
		selQry.append("		WHERE 														");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			selQry.append("		trunc(sysdate) - to_date(to_char(bookingdate, 'DD-MM-RR'),'DD-MM-RR') >= (SELECT NVL(TXNTIMEDOUTDAYS,30) FROM groupServices WHERE groupId = ?) ");
		} else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    selQry.append(" EXTRACT(EPOCH FROM (NOW() - bookingdate))/3600 >= (SELECT COALESCE(TXNTIMEDOUTDAYS,30)*24 FROM groupServices WHERE groupId = ?) ");
		}
		else
		{
			selQry.append("		 datediff(MINUTE, bookingDate,GETDATE()) ");
			selQry.append("		>= (SELECT TOP 1 ISNULL(TXNTIMEDOUTDAYS,30) FROM groupServices WHERE groupId = ?) ");
			
		}
		
		selQry.append("		AND	sendGroupId = ?		)									");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList","EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			selQry = null;
			params = null;
			paramTypes = null;
		}
		
		Logger.log("deadTansactionBox_minutesDuration result :"+result.size()+" for GroupId : "+groupId,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		updQry		= new StringBuffer();
		
		Logger.log("**********************************START OF DEAD TRANSACTION BOX********************************** for GroupId : "+groupId,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry.append(" UPDATE TransactionStatusDetails SET								");
		updQry.append("		statusCode		= '304',									");
		updQry.append("		updatedBy		= '-7',										");
		updQry.append("		updatedDate		= " + currentdatetime + "					");
		updQry.append("	WHERE 															");
		updQry.append("		statusCode IN (101,102)		 								");		
		updQry.append(" AND	rgtn IN														");
		updQry.append(" (																");
		updQry.append("		SELECT rgtn FROM Transactions								");
		updQry.append("		WHERE 										 				");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("		trunc(sysdate) - to_date(to_char(bookingdate, 'DD-MM-RR'),'DD-MM-RR') >= (SELECT NVL(TXNTIMEDOUTDAYS,30) FROM groupServices WHERE groupId = ?) ");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append(" EXTRACT(EPOCH FROM (NOW() - bookingdate))/3600 >= (SELECT COALESCE(TXNTIMEDOUTDAYS,30)*24 FROM groupServices WHERE groupId = ?) ");
		}
		else
		{
			updQry.append("		datediff(MINUTE, bookingDate,GETDATE()) 				");
			updQry.append("		>= (SELECT TOP 1 ISNULL(TXNTIMEDOUTDAYS,30) FROM groupServices WHERE groupId = ?) ");
			
		}
		
		updQry.append("		AND	sendGroupId = ?											");	
		//updQry.append("		AND	sendGroupId IN(											");		
		//updQry.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		updQry.append(" )																");
		
		//params.add(Integer.parseInt(EnvProperties.getValue("TXN_TIMED_OUT_DAYS")));
		//params.add(Integer.parseInt(EnvProperties.getValue("TXN_TIMED_OUT_DAYS", groupId)));
		params.add(groupId);
		paramTypes.add(0);	
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
			
			if(updateResult > 0 && result != null && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String[] temp = (String[]) result.get(i);
					
					if("ALN".equalsIgnoreCase(groupId)) { //call for risk limit count & amount deductions
						
						try {							
							Logger.log("\n 1410 call for txnrefno :" + temp[2], "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
							AlfaNowIntegrations callAlfanow = new AlfaNowIntegrations();
							int resultResponse = callAlfanow.updateRiskLimits(groupId, temp[2]);
							Logger.log("\n 1413 resultResponse :" + resultResponse, "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						}
						catch (Throwable t) 
						{
							Logger.log("\n 1417 Error in call for risk limit count & amount deductions deadTansactionBox_minutesDuration :" + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId); 
						}
					}
					
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId); //groupId
					eh.setRgtn(temp[0]); //rgtn
					eh.setEventName("MAIL_TXN_STATUS_304");
					eh.raiseEvent();
					
					//Send sms
					eh.setEventName("SMS_TXN_STATUS_304");
					eh.raiseEvent();
				}
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in deadTansactionBox_minutesDuration :" + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;	
		}
		
		Logger.log("Number of records updated	:: " + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by deadTansactionBox_minutesDuration	::"+ (System.currentTimeMillis() - startTime)+" ms"+"\n\n**********************************END********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF DEAD TRANSACTION BOX********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : DEAD TRANSACTION BOX MINUTE\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}
	
	
	public ArrayList getRecvAgentList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		query.append("  select 												");
		query.append("  	a.agencyId,                                     ");//0
		query.append("  	a.prefundBalance,                               ");//1
		query.append("  	a.USDBalance,                                   ");//2
		query.append("  	a.recvBalance,                                  ");//3
		query.append("  	b.FUNDING_TYPE,                                 ");//4
		query.append("  	a.sellingCurrencyCode                           ");//5
		query.append("  from GroupBankDealBalance a,                        ");
		query.append("  	AGENCYMASTER b                                  ");
		query.append("  where                                               ");
		query.append("  	 a.groupId=b.GROUPID                            ");
		query.append("  	 and a.groupId= ?	                            ");
		query.append("  	 and a.agencyId=b.AGENCYID                      ");
		query.append("  	 and b.ISACTIVE='Y'                             ");
		query.append("  	 and b.remitType in('BOTH','RECV-RECEIVER')     ");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log(" query : " + query + "\n params : " + params, "EODDaemon.java", "EODDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getRecvAgentList_size: " + result.size(), "EODDaemon.java", "EODDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvProcPartnerAgentRate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getDealRecord(String groupId,String sellingCurrencyCode,String agencyId) {
		ArrayList dealResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQry = new StringBuffer();

		if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    selQry.append(" SELECT 			");
		} else {
		    selQry.append(" SELECT top 1	");
		}
	
		selQry.append("		COUNTRYCODE,	"); //0
		selQry.append("		CURRENCYCODE,	"); //1
		selQry.append("		sellingCurrencyCode, "); //2
		
		if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    selQry.append("    (dealDateFrom::date - CURRENT_DATE) AS datediff, "); //3
		} else {
		    selQry.append("    DATEDIFF(DAY, GETDATE(), dealDateFrom) as datediff, "); 
		}
		
		selQry.append("		agencyId,		"); //4
		selQry.append("		dealId,			"); //5
		selQry.append("		dealAmount,		"); //6
		selQry.append("		dealType,		"); //7
		selQry.append("		dealRate,		"); //8
		selQry.append("		dealDateFrom,	"); //9
		selQry.append("		dealCalculatedAmnt	"); //10
		selQry.append(" FROM GroupBankDealDetails WHERE dealType= 'DEAL'	AND amountUtilizationFlag = 'C'	 AND recordStatus = 'A'	"); 
		selQry.append(" AND groupId = ?	 		"); 
		selQry.append(" AND agencyId = ?	 		"); 
		selQry.append(" AND sellingCurrencyCode = ?	 ORDER BY updateddate desc		"); 
		
		if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			selQry.append(" LIMIT 1 ");
		}
	 
		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		params.add(sellingCurrencyCode);
		paramTypes.add(0);
		
		try {
			dealResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getDealRecord", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}

		return dealResult;
	}
	
	public void agentLowBalAlertEmail(String groupId)
	{
		int updateResult	= -1;			
		long startTime					= System.currentTimeMillis();
		StringBuffer updQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		ArrayList dealResult 				= new ArrayList();
		int mailsSent = 0;
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		Logger.log("**********************************START OF agentLowBalAlertEmail********************************** for GroupId : "+groupId,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		String dealAgentlowBalAmtForAll = EnvProperties.getPropertyValue(groupId+"_DEAL_THREASHOLD_AMOUNT_LIMIT_FOR_ALL") == null ? "false" : EnvProperties.getPropertyValue(groupId+"_DEAL_THREASHOLD_AMOUNT_LIMIT_FOR_ALL");
		String rateAgentlowBalAmtForAll = EnvProperties.getPropertyValue(groupId+"_PREFUND_THREASHOLD_AMOUNT_LIMIT_FOR_ALL") == null ? "false" : EnvProperties.getPropertyValue(groupId+"_PREFUND_THREASHOLD_AMOUNT_LIMIT_FOR_ALL");
		
		String dealAgentlowBalAmt="",rateAgentlowBalAmt="";
		
		try
		{
			result = getRecvAgentList(groupId);
			
			if(result != null && result.size() > 0)
			{
				for(int l=0;l<result.size();l++){
					
					String[] temp2 = (String[])result.get(l);
					String agencyId		  	= (temp2[0] == null ? "" :  temp2[0]);
					String prefundBalance  	= (temp2[1] == null ? "0" : temp2[1]);
					String USDBalance  		= (temp2[2] == null ? "0" : temp2[2]);
					String recvBalance  	= (temp2[3] == null ? "0" : temp2[3]);
					String FUNDING_TYPE 	= (temp2[4] == null ? "" :  temp2[4]);
					String sellingCurrencyCode=(temp2[5] == null ? "" : temp2[5]);
					double dealCalculatedAmnt=0.0;
					
					if(FUNDING_TYPE.equalsIgnoreCase("DEAL_AGENT")){
					
						try{
							dealResult = getDealRecord(groupId,sellingCurrencyCode, agencyId); 
							if(dealResult != null && dealResult.size() > 0)
							{
								for(int k=0;k<dealResult.size();k++){
									String[] temp3 = (String[])dealResult.get(k);
									String dealAmount= (temp3[6] == null ? "0" :  temp3[6]);
									String dealRate= (temp3[8] == null ? "0" :  temp3[8]);
									dealCalculatedAmnt= Double.parseDouble(temp3[10] == null ? "0.0" :  temp3[10]);
									Logger.log("dealCalculatedAmnt : "+dealCalculatedAmnt,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
								}
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in getDealRecord","EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
						}
					}
					
					Logger.log("rateAgentlowBalAmtForAll : "+rateAgentlowBalAmtForAll+"\n dealAgentlowBalAmtForAll:"+dealAgentlowBalAmtForAll,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					if("false".equalsIgnoreCase(dealAgentlowBalAmtForAll))
					{
						 dealAgentlowBalAmt = EnvProperties.getPropertyValue(groupId+"_DEAL_THREASHOLD_AMOUNT_LIMIT_"+agencyId) == null ? "0" : EnvProperties.getPropertyValue(groupId+"_DEAL_THREASHOLD_AMOUNT_LIMIT_"+agencyId);
						 
						 if("".equals(dealAgentlowBalAmt))
							 dealAgentlowBalAmt="0";
						 //Logger.log("dealAgentlowBalAmtForAll : "+(groupId+"_DEAL_THREASHOLD_AMOUNT_LIMIT_"+agencyId),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					}
					else{
						dealAgentlowBalAmt = dealAgentlowBalAmtForAll;
						//Logger.log("dealAgentlowBalAmtForAll else : "+dealAgentlowBalAmtForAll,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					}
					
					if("false".equalsIgnoreCase(rateAgentlowBalAmtForAll))
					{
						rateAgentlowBalAmt = EnvProperties.getPropertyValue(groupId+"_PREFUND_THREASHOLD_AMOUNT_LIMIT_"+agencyId) == null ? "0" : EnvProperties.getPropertyValue(groupId+"_PREFUND_THREASHOLD_AMOUNT_LIMIT_"+agencyId);
						
						if("".equals(rateAgentlowBalAmt))
							 rateAgentlowBalAmt="0";
					}
					else{
						rateAgentlowBalAmt=rateAgentlowBalAmtForAll;
						//Logger.log("rateAgentlowBalAmtForAll else : "+(groupId+"_PREFUND_THREASHOLD_AMOUNT_LIMIT_"+agencyId),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					}
					
					
					Logger.log("rateAgentlowBalAmt : "+rateAgentlowBalAmt+"\n dealAgentlowBalAmt:"+dealAgentlowBalAmt,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					
					BigDecimal f25Rsult = new BigDecimal("0");
					BigDecimal recvBalanceN  = new BigDecimal(recvBalance);
					BigDecimal rateAgentlowBalAmtN  = new BigDecimal(rateAgentlowBalAmt);
					BigDecimal prefundBalanceN  = new BigDecimal(prefundBalance);
					try{
						
						BigDecimal clAmt = new BigDecimal(dealCalculatedAmnt);
						BigDecimal big1 =clAmt.multiply( new BigDecimal(dealAgentlowBalAmt))  ;
						 f25Rsult =big1.divide( new BigDecimal("100"))  ;
						
						Logger.log("recvBalanceN : "+recvBalanceN+"\nagencyId:"+agencyId+":f25Rsult:"+f25Rsult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					}
					catch(Throwable t)
					{
						Logger.log("Error in amt25Per","EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
					}
		
					boolean eventFlag = false;
					String  mailContent="", eventName="";
					
					if(FUNDING_TYPE.equalsIgnoreCase("DEAL_AGENT")){
						
						//if(Double.parseDouble(USDBalance)< Double.parseDouble(dealAgentlowBalAmt)){
						if(recvBalanceN.compareTo(f25Rsult) < 0 || recvBalanceN.compareTo(f25Rsult)==0 ){
						
							eventFlag = true;
							eventName = "ALN_DEAL_LOWBALANCE";
							mailContent = "Deal Agent Low balance";
							
						}
					}
					else if(FUNDING_TYPE.equalsIgnoreCase("RATE_AGENT")){
						
						//if(Double.parseDouble(prefundBalance)< Double.parseDouble(rateAgentlowBalAmt)){
						if(prefundBalanceN.compareTo(rateAgentlowBalAmtN) < 0 || prefundBalanceN.compareTo(rateAgentlowBalAmtN)==0 ){
						
							eventFlag = true;
							eventName = "ALN_RATE_PREFUND_LOWBALANCE";
							mailContent = "Rate Agent Low balance";
						}
					}else{
						//Logger.log("else result :"+result.size()+" for GroupId : "+groupId,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					}
					
					if(eventFlag){
							
							EventHandler eh = new EventHandler();
							eh.setGroupId(groupId);
							eh.setUserId(agencyId);
							eh.setEventName(eventName);	 				
							eh.setMailBody(mailContent.toString());
							eh.raiseEvent();
							mailsSent++;
					}
					
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvAgentList","EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			
		}
		
		Logger.log("Time taken by agentLowBalAlertEmail	::"+ (System.currentTimeMillis() - startTime)+" ms"+"\n\n**********************************END********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF agentLowBalAlertEmail ********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		logger.append("\n\nDaemon : AGENT LOW BAL ALERT MAIL\t" + ((result!=null ? result.size() : 0) > 0 ? "Success" : "Fail"));
		logger.append("\nMails sent	:: " + mailsSent + "\n\n");
	}

	public int sendRPReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("**********************************START OF SEND RP REMINDER MAIL********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						
		query.append(" SELECT															");
		query.append("		a.rpId,														");
		query.append("		a.sendGroupId,												");
		query.append("		a.sendLoginId,												");
		query.append("		a.sendUserId												");
		query.append("	FROM															");
		query.append("		RecurringPaymentsDetail	a,									");
		query.append("		UserMaster	b												");
		query.append("	WHERE															");
		query.append("		a.nextDueDate	=											");		
		query.append("			(" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE() + ? ,121)",groupId) + ")				");
		query.append("		AND	a.sendGroupId = ?										");
		//query.append("		AND	a.sendGroupId IN(										");		
		//query.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		query.append(" AND	a.status = 'A'												");
		query.append(" AND	a.sendUserId=b.userId										");
		query.append(" AND	a.sendGroupId=b.groupId										");
		//query.append(" AND	a.sendLoginId=b.loginId										");
		query.append(" AND	b.isActive='Y'												");
		
		params.add(Integer.parseInt(EnvProperties.getValue("RP_REMINDER_MAIL_DAYS",groupId)));
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendRPReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query         = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				eh.setGroupId(temp[1]);
				//eh.setLoginId(temp[2]);
				eh.setUserId(temp[3]);
				eh.setRpId(temp[0]);
				eh.setEventName(Constants.SCH_TXN_MAIL);
				eh.raiseEvent();
				
				eh.setEventName(Constants.RPREMINDER_SMS);
				eh.raiseEvent();
				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by sendRPReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF SEND RP REMINDER MAIL*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
	
		logger.append("\n\nDaemon : SEND RP REMINDER MAIL\t" + ((result!=null ? result.size() : 0)==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails sent	:: " + mailsSent + "\n\n");
		
		return mailsSent;
	}
	
	public int sendScheduleTxnReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("**********************************START OF SEND Schedule Txn REMINDER MAIL********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						
		query.append(" SELECT															");
		query.append("		a.strId,													");
		query.append("		a.sendGroupId,												");
		query.append("		a.sendUserId,												");
		query.append("		a.sendLoginId												");
		query.append("	FROM															");
		query.append("		ScheduleTxnReminderDetail	a,								");
		query.append("		UserMaster	b												");
		query.append("	WHERE															");
		query.append("		a.nextDueDate	=											");		
		query.append("			(" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE() + ? ,121)",groupId) + ") ");
		query.append("		AND	a.sendGroupId = ?										");
		//query.append("		AND	a.sendGroupId IN(										");		
		//query.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		query.append(" AND	a.status = 'A'												");
		query.append(" AND	a.sendUserId=b.userId										");
		query.append(" AND	a.sendGroupId=b.groupId										");
		//query.append(" AND	a.sendLoginId=b.loginId										");
		query.append(" AND	b.isActive='Y'												");
		
		params.add(Integer.parseInt(EnvProperties.getValue("SCHEDULE_TXN_REMINDER_MAIL_DAYS",groupId)));
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendScheduleTxnReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query         = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				eh.setGroupId(temp[1]);
				//eh.setLoginId(temp[3]);
				eh.setUserId(temp[2]);
				eh.setStrId(temp[0]);
				eh.setEventName(Constants.SCH_REMINDER_MAIL);
				eh.raiseEvent();				

				eh.setEventName(Constants.SCH_TXN_REMINDER_SMS);								
				eh.raiseEvent();				
				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by sendScheduleTxnReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF SEND Schedule Txn REMINDER MAIL*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : SEND SCHEDULE TXN REMINDER MAIL\t" + ((result!=null ? result.size() : 0)==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	public int scheduleReminderStatusUpdate(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF scheduleReminderStatusUpdate ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
		
			updQry.append("	UPDATE scheduletxnreminderdetail SET ");
			updQry.append("    nextduedate = ( ");
			updQry.append("        CASE WHEN ( frequency < 30 ) THEN nextduedate + frequency ELSE ADD_MONTHS(nextduedate, (frequency / 30))        END ");
			updQry.append("    ), ");
			updQry.append("    status = ( ");
			updQry.append("       CASE WHEN (	( ");
			updQry.append("                CASE WHEN ( frequency < 30 ) THEN startdate + (frequency * nooftransactions) ELSE ADD_MONTHS(startdate,(frequency / 30) * nooftransactions) END) <= TO_CHAR(localtimestamp, 'YYYY-MM-DD HH24:MI:SS:FF') )  ");
			updQry.append("			THEN 'C' ");
			updQry.append("           ELSE 'A' ");
			updQry.append("        END ");
			updQry.append("    ) ");
			updQry.append(" WHERE nextduedate <= TO_CHAR(LOCALTIMESTAMP, 'YYYY-MM-DD HH24:MI:SS:FF') AND sendgroupid = ? AND status = 'A' 												");

		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{

		    updQry.append(" UPDATE scheduletxnreminderdetail SET                                   ");
		    updQry.append("     nextduedate =                                                      ");
		    updQry.append("     (CASE                                                             ");
		    updQry.append("         WHEN (frequency < 30) THEN                                    ");
		    updQry.append("             nextduedate + (frequency * INTERVAL '1 day')              ");
		    updQry.append("         ELSE                                                          ");
		    updQry.append("             nextduedate + ((frequency / 30) * INTERVAL '1 month')     ");
		    updQry.append("     END),                                                             ");
		    updQry.append("     status =                                                          ");
		    updQry.append("     (CASE                                                             ");
		    updQry.append("         WHEN                                                          ");
		    updQry.append("         (CASE                                                         ");
		    updQry.append("             WHEN (frequency < 30) THEN                                ");
		    updQry.append("                 startdate + ((frequency * nooftransactions) * INTERVAL '1 day') ");
		    updQry.append("             ELSE                                                      ");
		    updQry.append("                 startdate + (((frequency / 30) * nooftransactions) * INTERVAL '1 month') ");
		    updQry.append("         END) <= CURRENT_TIMESTAMP                                     ");
		    updQry.append("         THEN 'C'                                                      ");
		    updQry.append("         ELSE 'A'                                                      ");
		    updQry.append("     END)                                                              ");

		    updQry.append(" WHERE                                                                 ");
		    updQry.append("     nextduedate <= CURRENT_TIMESTAMP                                  ");
		    updQry.append("     AND sendgroupid = ?                                                ");
		    updQry.append("     AND status = 'A'                                                   ");
		}
		else {
		
		updQry.append("	UPDATE ScheduleTxnReminderDetail SET												");
		updQry.append("	     nextDueDate =                                                               	");
		updQry.append("	(CASE                                                                            	");
		updQry.append("	     WHEN                                                                        	");
		updQry.append("		(frequency < 30)                                                         	 	");
		updQry.append("	    THEN                                                                         	");
		updQry.append("		DATEADD(day,frequency,nextDueDate)                                       		");
		updQry.append("	    ELSE                                                                         	");
		updQry.append("		DATEADD(month,(frequency/30),nextDueDate)                                		");
		updQry.append("	END),                                                                            	");
		updQry.append("	    status =                                                                     	");
		updQry.append("	(CASE                                                                            	");
		updQry.append("	     WHEN                                                                        	");
		updQry.append("		((CASE                                                                   		");
		updQry.append("		      WHEN                                                               		");
		updQry.append("			 (frequency < 30)                                                			");
		updQry.append("		      THEN                                                               		");
		updQry.append("			  DATEADD(day,(frequency*noOfTransactions),startDate)            			");
		updQry.append("		      ELSE                                                               		");
		updQry.append("			  DATEADD(month,((frequency/30)*noOfTransactions),startDate)     			");
		updQry.append("		 END) <= " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)",groupId) + ")");
		updQry.append("	    THEN                                                                         	");
		updQry.append("		'C'                                                                      		");
		updQry.append("	    ELSE                                                                         	");
		updQry.append("		'A'                                                                      		");
		updQry.append("	END)                                                                             	");
		updQry.append("	WHERE 										 										");
		updQry.append("		nextDueDate <= " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)",groupId) + " ");
		updQry.append("	AND	sendGroupId = ?				 													");
		//updQry.append("	AND	sendGroupId IN(SELECT groupId FROM Groupmaster WHERE isActive = 'Y')	 		");
		updQry.append("	AND	status = 'A'	                                                         		");
		
		}
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in scheduleReminderStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("scheduleReminderStatusUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		Logger.log("**********************************END OF scheduleReminderStatusUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		logger.append("\n\nDaemon : SCHEDULE REMINDER STATUS UPDATE\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");
		
		return updateResult;
	}	

	
	public int rpStatusUpdate(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF rpStatusUpdate ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry.append("	UPDATE RecurringPaymentsDetail SET													");
		updQry.append("	     nextDueDate =                                                               	");
		updQry.append("	(CASE                                                                            	");
		updQry.append("	     WHEN                                                                        	");
		updQry.append("		(frequency < 30)                                                         	 	");
		updQry.append("	    THEN                                                                         	");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("		nextduedate + frequency                                        				");
			updQry.append("	    ELSE                                                                        ");
			updQry.append("		ADD_MONTHS(nextduedate, (frequency / 30))                                	");
		} 
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("        nextduedate + (frequency * INTERVAL '1 day')                    ");
			updQry.append("    ELSE                                                                ");
			updQry.append("        nextduedate + ((frequency / 30) * INTERVAL '1 month')           ");
		}
		else {
			updQry.append("		DATEADD(day,frequency,nextDueDate)                                       	");
			updQry.append("	    ELSE                                                                        ");
			updQry.append("		DATEADD(month,(frequency/30),nextDueDate)                                	");
		}
		updQry.append("	END),                                                                            	");
		updQry.append("	    status =                                                                     	");
		updQry.append("	(CASE                                                                            	");
		updQry.append("	     WHEN                                                                        	");
		updQry.append("		((CASE                                                                   		");
		updQry.append("		      WHEN                                                               		");
		updQry.append("			 (frequency < 30)                                                			");
		updQry.append("		      THEN                                                               		");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
		    updQry.append("              startdate + (frequency * nooftransactions)               ");
		    updQry.append("          ELSE                                                                ");
		    updQry.append("              ADD_MONTHS(startdate, (frequency / 30) * nooftransactions )    ");
		    updQry.append("     END) <= TO_CHAR(localtimestamp, 'YYYY-MM-DD HH24:MI:SS:FF'))             ");
		} 
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    updQry.append("              startdate + (frequency * nooftransactions * INTERVAL '1 day')  ");
		    updQry.append("          ELSE                                                                ");
		    updQry.append("              startdate + ((frequency / 30) * nooftransactions * INTERVAL '1 month') ");
		    updQry.append("     END) <= TO_CHAR(CURRENT_TIMESTAMP, 'YYYY-MM-DD HH24:MI:SS') )           ");
		} 
		else {
		    updQry.append("              DATEADD(day,(frequency*noOfTransactions),startDate)            ");
		    updQry.append("          ELSE                                                                ");
		    updQry.append("              DATEADD(month,((frequency/30)*noOfTransactions),startDate)     ");
		    updQry.append("     END) <= " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)",groupId) + ")");
		}
	
		updQry.append("	    THEN                                                                         	");
		updQry.append("		'C'                                                                      		");
		updQry.append("	    ELSE                                                                         	");
		updQry.append("		'A'                                                                      		");
		updQry.append("	END)                                                                             	");
		updQry.append("	WHERE 										 										");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			updQry.append("		nextDueDate <= TO_CHAR(LOCALTIMESTAMP, 'YYYY-MM-DD HH24:MI:SS:FF')			");
		} else {
			updQry.append("		nextDueDate <= " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)",groupId) + " ");	
		}
		
		updQry.append("	AND	sendGroupId = ?					 												");
		//updQry.append("	AND	sendGroupId IN(SELECT groupId FROM Groupmaster WHERE isActive = 'Y')	 		");
		updQry.append("	AND	status = 'A'	                                                         		");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in rpStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("rpStatusUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		Logger.log("**********************************END OF rpStatusUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		logger.append("\n\nDaemon : RP STATUS UPDATE\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}	
	
	
	public int groupCustomerRiskLimitRulesStatusUpdate(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		boolean flag = false;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		Logger.log("**********************************START OF groupCustomerRiskLimitRulesStatusUpdate ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry.append("	UPDATE GroupCustomerRiskLimitRules SET  		");
		updQry.append("		isActive = 'N',                 			");
		updQry.append("		authorizedBy = '-7',        				");
		updQry.append("		authorizedUlId = '-7',        				");
		updQry.append("		authorizedDate = " + currentdatetime + "      			");
		updQry.append("	WHERE	groupId = ?								");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			updQry.append("	AND updateddate < (sysdate - ? )				");
		else
			updQry.append("	AND	updatedDate < (GETDATE()- ? )				");
		
		updQry.append("	AND	isActive = 'Y'								");
		//updQry.append(" AND	allowResetFlag = 'Y'						");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(Integer.parseInt(EnvProperties.getValue("CUSTOMER_RISK_LIMIT_VALID_DAYS",groupId)));
		paramTypes.add(1);
		

		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in groupCustomerRiskLimitRulesStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;				
		}
		
		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		Logger.log("groupCustomerRiskLimitRulesStatusUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		Logger.log("**********************************END OF groupCustomerRiskLimitRulesStatusUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				
		logger.append("\n\nDaemon : GROUP CUSTOMER RISK LIMIT RULES STATUS UPDATE\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}
	

	public int sendRFReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("**********************************START OF Refer Friend REMINDER MAIL********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						
		query.append(" SELECT															");
		query.append("		a.referralId,												");
		query.append("		a.referrerGroupId,											");
		query.append("		a.referralEmailId,											");
		query.append("		a.referrerUserId											");		
		query.append("	FROM															");
		query.append("		ReferralDetails	a,											");
		query.append("		UserMaster b												");
		query.append("	WHERE															");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("	 TO_CHAR(a.updatedDate , 'YYYY-MM-DD HH24:MI:SS') = 		");		
			query.append("			TO_CHAR(sysdate - 30 , 'YYYY-MM-DD HH24:MI:SS') 	");
		} else {
			query.append("		(CONVERT(VARCHAR(10) , a.updatedDate ,121))	=			");		
			query.append("			(CONVERT(VARCHAR(10),GETDATE() - 30 ,121))			");
		}		
		query.append("		AND	a.referrerGroupId = ?									");
		//query.append("		AND	a.referrerGroupId IN	(								");		
		//query.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		query.append(" AND	a.status = 'R'												");
		query.append(" AND	a.referrerUserId=b.userId									");
		query.append(" AND	a.referrerGroupId=b.groupId									");
		//query.append(" AND	a.referrerLoginId=b.loginId									");
		query.append(" AND	b.isActive='Y'												");
		
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendRFReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query         = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				eh.setGroupId(temp[1]);
				eh.setUserId(temp[3]);
				eh.setReferralId(temp[0]);
				eh.setEventName(Constants.RF_REFERRER_REMINDER_MAIL);		// send mail to referrer
				eh.raiseEvent();
				
				eh.setLoginId(temp[2]);
				eh.setEventName(Constants.REFERRAL_REMINDER_MAIL);		// send mail to referral	
				eh.raiseEvent();
							
				mailsSent = mailsSent + 2;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by sendRFReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF Refer Friend REMINDER MAIL*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		logger.append("\n\nDaemon : REFER FRIEND REMINDER MAIL\t" + ((result!=null ? result.size() : 0)==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent(Referral and Referrer both)	:: " + mailsSent + "\n\n");

		return mailsSent;
	}

	public int FERProgramStatusUpdate(String groupId)
	{
		int updateResult	= -1;
		ArrayList quries	=  new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry	= new StringBuffer();
		long startTime		= System.currentTimeMillis();
		boolean flag = false;
		StringBuffer delQry		        			 = new StringBuffer();
		StringBuffer selQry							 = new StringBuffer();
		ArrayList result 							 = new ArrayList();
		
		RGUtil rgutil = new RGUtil();
		RGUser rgUser = new RGUser();
		ArrayList holidayListIN = new ArrayList();
		String processingDate = "", todaysDate = "";
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		GroupCountryCurrency grpConCurr = new GroupCountryCurrency();
		ArrayList holidayCountry = new ArrayList();
		try
		{
			holidayCountry = grpConCurr.getActiveGroupCountryCurrencyForProgramCode(groupId,"FER");
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling getActiveGroupCountryCurrencyForProgramCode()", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
		}
		try
		{
			holidayListIN = rgUser.getHolidays("IN",groupId);
		}
		catch (Throwable e)
		{
			Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,groupId);
		}
		Logger.log("\n 2058 holidayCountry: " + holidayCountry.size(), "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		if(holidayCountry!=null && holidayCountry.size() > 0)
		{
			for(int x = 0; x < holidayCountry.size(); x++)
			{
				String [] temp1=(String[])holidayCountry.get(x);
				ArrayList holidayList = new ArrayList();
				try
				{
					holidayList = rgUser.getHolidays(temp1[2],groupId);
					Logger.log("processingDate for FER Close Country ::" + temp1[2],"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				}
				catch (Throwable e)
				{
					Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,groupId);
				}
				
				holidayList.addAll(holidayListIN); //FER Country + IN
				
				Group group = new Group();
				ArrayList grpData = new ArrayList();
				String fer_expiry_days = "3";
				
				try
				{
					grpData = group.getGroupServiceList(groupId);
					Logger.log("processingDate for FER Close Country ::" + temp1[2] + " holidayList : " + holidayList.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				}
				catch (Throwable e)
				{
					Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,groupId);
				}
				
				if(grpData!=null && grpData.size() > 0)
				{
					fer_expiry_days = ((String[])grpData.get(0))[6];
					
					if(null == fer_expiry_days)
						fer_expiry_days = "3";
				}
				
				try 
				{
					SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");

					Date d = sdf2.parse(sdf2.format(new Date()));
					todaysDate = sdf2.format(d);

					processingDate = rgutil.calculateProcessingDate(todaysDate,(Integer.parseInt(fer_expiry_days) * -1),false,false,holidayList,groupId);

					Date d2 = sdf2.parse(processingDate);
					processingDate = sdf2.format(d2);
				}
				catch (Throwable t)
				{
					Logger.log("Error in calculating ProcessingDate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
					processingDate = "2012-01-01";
				}
		
				Logger.log("processingDate for FER Close	::" + processingDate,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

				Logger.log("**********************************START OF FERProgramStatusUpdate********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				selQry		= new StringBuffer();
				
				selQry.append("	SELECT a.rgtn, b.statusCode,a.sendUserId,a.convSendAmount,a.sendCountryCode,a.sendCurrencyCode, ");
				selQry.append("	a.recvCountryCode,a.recvCurrencyCode,a.sendModeCode,a.programCode								");
				selQry.append("	FROM Transactions a,TransactionStatusDetails b													");
				selQry.append("	WHERE  a.rgtn = b.rgtn															");
				selQry.append("	AND a.programCode like 'FER%'													");
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
					selQry.append("	AND a.bookingDate <= TO_DATE(?, 'YYYY-MM-DD')								");
				} else {
					selQry.append("	AND a.bookingDate <= ?														");
				}				
				selQry.append("	AND a.sendGroupId = ? 															");
				selQry.append("	AND b.statuscode < 152 															");
				selQry.append("	AND recordStatus = 'A'															");
				selQry.append("	AND a.sendCountryCode = ?														");
		
				params.add(processingDate);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(temp1[2]);
				paramTypes.add(0);
				
				try
				{
					result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupCountryCurrencyList", "RGGroupFee.java", "GroupFee", t, Logger.CRITICAL,groupId);
				}
				finally
				{
					selQry = null;
					params = null;
					paramTypes = null;
				}
				
				if(result != null && result.size() > 0)
				{
					Logger.log("Number of records selected	::" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					quries	=  new ArrayList(); 
					updQry	= new StringBuffer();
					
					updQry.append("	UPDATE TransactionStatusDetails													");
					updQry.append("	SET statusCode = '301', subStatusCode = '122', updatedBy = '-7', updatedDate = " + currentdatetime + "	");
					updQry.append("	WHERE rgtn IN (																	");
					updQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
					updQry.append("	WHERE  a.rgtn = b.rgtn															");
					updQry.append("	AND a.programCode  like 'FER%' 													");
					if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
						updQry.append("	AND a.bookingDate <= TO_DATE(?, 'YYYY-MM-DD')								");
					} else {
						updQry.append("	AND a.bookingDate <= ?														");
					}					
					updQry.append("	AND a.sendGroupId = ? 															");
					updQry.append("	AND a.sendCountryCode = ? 														");
					updQry.append("	AND b.statuscode < 152 															");
					updQry.append("	) AND recordStatus = 'A'														");
					
			
					quries.add(updQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add(processingDate);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(temp1[2]);
					paramTypes.add(0);
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);
			
					delQry		= new StringBuffer();
	
					delQry.append(" DELETE FROM  TransactionStatusDetails 											");
					delQry.append("	WHERE rgtn IN (																	");
					delQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
					delQry.append("	WHERE  a.rgtn = b.rgtn															");
					delQry.append("	AND a.programCode like 'FER%'													");
					if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
						delQry.append("	AND a.bookingDate <= TO_DATE(?, 'YYYY-MM-DD')								");
					} else {
						delQry.append("	AND a.bookingDate <= ?														");
					}						
					delQry.append("	AND a.sendGroupId = ? 															");
					delQry.append("	AND a.sendCountryCode = ?														");
					delQry.append("	AND b.statuscode < 152 															");
					delQry.append("	AND b.recordStatus = 'U')  AND recordStatus = 'U'								");
			
			
					quries.add(delQry.toString());
			
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add(processingDate);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(temp1[2]);
					paramTypes.add(0);
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					if(result != null && result.size() > 0)
					{
						GroupRiskLimit grl = new GroupRiskLimit();
						String limitApplicableFlag = grl.checkLimitApplicableFlag(groupId);
						
						for(int i=0; i<result.size(); i++)
						{
							String[] temp = (String[]) result.get(i);
							
							String statusCode 		= temp[1] == null ? "" : temp[1];
							String sendUserId 		= temp[2] == null ? "" : temp[2];
							String convSendAmount 	= temp[3] == null ? "" : temp[3];
							String sendCountryCode 	= temp[4] == null ? "" : temp[4];
							String sendCurrencyCode = temp[5] == null ? "" : temp[5];
							String recvCountryCode 	= temp[6] == null ? "" : temp[6];
							String recvCurrencyCode = temp[7] == null ? "" : temp[7];
							String sendModeCode 	= temp[8] == null ? "" : temp[8];
							String programCode	 	= temp[9] == null ? "" : temp[9];
							
							updQry		= new StringBuffer();
							
							updQry.append(" UPDATE SenderTransactionDetails SET		");
							
							if(limitApplicableFlag.equals("B") && statusCode.equals("101"))
							{
								updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ convSendAmount +",	");
								updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
								updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ convSendAmount +",	");
								updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
								updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ convSendAmount +",	");
								updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
								updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ convSendAmount +",	");
								updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
								updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ convSendAmount +",	");
								updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
								updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ convSendAmount +",	");
								updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1,								");
							}
							
							updQry.append(" 	pendingAmt				= pendingAmt			- "+ convSendAmount +",	");
							updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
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
			
							params.add(groupId); //Group Id
							paramTypes.add(0);
							params.add(sendUserId);  //sendUserId
							paramTypes.add(0);
							params.add("2");  //sendRoleId
							paramTypes.add(0);
							params.add(sendCountryCode); //sendCountryCode
							paramTypes.add(0);
							params.add(sendCurrencyCode); //sendCurrencyCode
							paramTypes.add(0);
							params.add(recvCountryCode); //recvCountryCode
							paramTypes.add(0);
							params.add(recvCurrencyCode); //recvCurrencyCode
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
						updateResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);	
						flag = true;
					}
					catch (Throwable t) 
					{
						Logger.log("Error in FERProgramStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
						updateResult = -1;
					}		
					finally
					{
						updQry			= null;	
						delQry			= null;
						quries			= null;
					}
					if(updateResult != -1)
					{
						if(result != null && result.size() > 0)
						{
							StringBuffer mailContent = new StringBuffer();
					
							mailContent.append("List of transactions closed in FER Daemon, as follows:");
					
							for(int i=0; i<result.size(); i++)
							{
								String[] temp = (String[]) result.get(i);
	
								mailContent.append("\n"+temp[0]+" - "+temp[1]);
							}
	
							Logger.log("mailContent for FER Close	::" + mailContent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
	
							EventHandler eh = new EventHandler();
							eh.setGroupId(groupId);
							eh.setEventName(Constants.FER_DAEMON_CLOSED_MAIL);					
							eh.setMailBody(mailContent.toString());
							eh.raiseEvent();
							
							Logger.log("Number of records updated	::" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						}
					}
				}
		
				Logger.log("FERProgramStatusUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
				Logger.log("**********************************END OF FERProgramStatusUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

				logger.append("\n\nDaemon : FER PROGRAM STATUS UPDATE\t" + (flag ? "Success" : "Fail"));
				logger.append("\nNumber of records updated	:: " + ((updateResult != -1 && result != null && result.size() > 0) ? result.size() : updateResult) + "\n\n");
			}
		}
		return updateResult;
	}
	
	public int FERProgramCodeUpdate(String groupId, String rgtn) 
	{
		int updateResult	= -1;
		ArrayList quries	=  new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry	= new StringBuffer();
		long startTime		= System.currentTimeMillis();
		boolean flag = false;
		StringBuffer delQry		        			 = new StringBuffer();
		StringBuffer selQry							 = new StringBuffer();
		StringBuffer insQry							 = new StringBuffer();
		ArrayList result 							 = new ArrayList();
		
		RGUser rgUser = new RGUser();
		ArrayList holidayListIN = new ArrayList();
		String processingDate = "", todaysDate = "";
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		GroupCountryCurrency grpConCurr = new GroupCountryCurrency();
		ArrayList holidayCountry = new ArrayList();
		try
		{
			holidayCountry = grpConCurr.getActiveGroupCountryCurrencyForProgramCode(groupId,"FER");
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling getActiveGroupCountryCurrencyForProgramCode()", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
		}
		try
		{
			holidayListIN = rgUser.getHolidays("IN", groupId);
		}
		catch (Throwable e)
		{
			Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,groupId);
		}
		
		if(holidayCountry!=null && holidayCountry.size() > 0)
		{
			for(int x = 0; x < holidayCountry.size(); x++)
			{
				String [] temp1=(String[])holidayCountry.get(x);
				Logger.log("processing started for YR for holidayCountry : " + holidayCountry.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				ArrayList holidayList = new ArrayList();
				try
				{
					holidayList = rgUser.getHolidays(temp1[2], groupId);
					Logger.log("processingDate for FER convert Country ::" + temp1[2] + " holidayList : " + holidayList.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				}
				catch (Throwable e)
				{
					Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,groupId);
				}
				
				holidayList.addAll(holidayListIN); //FER Country + IN
				
				try 
				{
					SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");

					Date d = sdf2.parse(sdf2.format(new Date()));
					todaysDate = sdf2.format(d);

					RGUtil rgutil = new RGUtil();
					Group group = new Group();
					ArrayList grpData = new ArrayList();
					String fer_expiry_days = "3";
					
					try
					{
						grpData = group.getGroupServiceList(groupId);
						//Logger.log("processingDate for FER convert Country ::" + temp1[2] + " holidayList : " + holidayList.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					}
					catch (Throwable e)
					{
						Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,groupId);
					}
					
					if(grpData!=null && grpData.size() > 0)
					{
						fer_expiry_days = ((String[])grpData.get(0))[6];
						
						if(null == fer_expiry_days)
							fer_expiry_days = "3";
					}					

					/*if(EnvProperties.getValue("FER_EXPIRY_DAYS_" + temp1[2].trim(), groupId) == null)
					{
						if(EnvProperties.getValue("FER_EXPIRY_DAYS", groupId) == null)
						{
							fer_expiry_days = "3";
						}
						else
							fer_expiry_days = EnvProperties.getValue("FER_EXPIRY_DAYS", groupId);
					}
					else
						fer_expiry_days = EnvProperties.getValue("FER_EXPIRY_DAYS_" + temp1[2].trim(), groupId);*/
					
					
					Logger.log("processingDate for FER convert Country ::" + temp1[2] + " fer_expiry_days : " + fer_expiry_days,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

					processingDate = rgutil.calculateProcessingDate(todaysDate,(Integer.parseInt(fer_expiry_days) * -1),false,false,holidayList,groupId);
					
					/*if(temp1[2].trim().equalsIgnoreCase("AU"))
					{
						processingDate = rgutil.calculateProcessingDate(todaysDate,(Integer.parseInt(EnvProperties.getValue("FER_EXPIRY_DAYS_AU", groupId) == null ? "4" : EnvProperties.getValue("FER_EXPIRY_DAYS_AU", groupId)) * -1),false,false,holidayList);
						//processingDate = rgutil.calculateProcessingDate(todaysDate,(3 * -1),false,false,holidayList);
					}
					else
					{
						processingDate = rgutil.calculateProcessingDate(todaysDate,(Integer.parseInt(EnvProperties.getValue("FER_EXPIRY_DAYS", groupId) == null ? "3" : EnvProperties.getValue("FER_EXPIRY_DAYS", groupId)) * -1),false,false,holidayList);
						//processingDate = rgutil.calculateProcessingDate(todaysDate,(2 * -1),false,false,holidayList);
					}*/

					Date d2 = sdf2.parse(processingDate);
					processingDate = sdf2.format(d2);
				}
				catch (Throwable t)
				{
					Logger.log("Error in calculating ProcessingDate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
					processingDate = "2012-01-01";
				}
		
				Logger.log("FER convert Country : " + temp1[2] + " processingDate : "+ processingDate,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

				Logger.log("**********************************START OF FERProgramCodeUpdate********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				selQry		= new StringBuffer();
				quries		= new ArrayList(); 
				paramsList  = new ArrayList<ArrayList<Object>>();
				paramTypesList = new ArrayList<ArrayList<Integer>>();
				
				selQry.append("	SELECT a.bookingDate, a.rgtn, b.statusCode, c.firstName, c.lastName, c.emailId, a.txnRefNo, a.sendCountryCode, a.programCode, a.sendUserId	");
				selQry.append("	FROM Transactions a LEFT JOIN sender c on a.sendGroupId = c.groupId and a.sendUserId = c.userId and a.sendRoleId = c.roleId, TransactionStatusDetails b ");
				selQry.append("	WHERE  a.rgtn = b.rgtn															");
				selQry.append("	AND a.programCode like 'FER%'													");
				selQry.append("	AND a.bookingDate <= ?															");
				selQry.append("	AND a.sendGroupId = ? 															");
				selQry.append("	AND b.statuscode < 152 															");
				selQry.append("	AND recordStatus = 'A'															");
				selQry.append("	AND a.sendCountryCode = ?														");
				selQry.append(" AND a.sendGroupId = c.groupId													");
				
				if(!rgtn.equals(""))
					selQry.append(" AND a.rgtn = ?																");
				
				params.add(processingDate);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(temp1[2]);
				paramTypes.add(0);
				
				if(!rgtn.equals(""))
				{
					params.add(rgtn);
					paramTypes.add(0);					
				}
				
				try
				{
					result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
					Logger.log("Select Query Executed.............. : "+ selQry + " \nparams : "+params,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupCountryCurrencyList", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
				}
				finally
				{
					selQry = null;
					params = null;
					paramTypes = null;
				}
				
				if(result != null && result.size() > 0)
				{
					Logger.log("Number of records selected	:" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

					for(int i=0; i<result.size(); i++)
					{
						String[] temp = (String[]) result.get(i);
						int insResult = 0;
						
						insQry	= new StringBuffer();
					
						insQry.append("	INSERT INTO TxnFERModeChangeDetails (			");
						insQry.append("		groupId,									");
						insQry.append("		rgtn,										");
						insQry.append("		programCode,								");
						insQry.append("		bookingDate,								");
						insQry.append("		sendCountryCode,							");
						insQry.append("		statusCode,									");
						insQry.append("		createdBy,									");
						insQry.append("		createdDate,								");
						insQry.append("		updatedBy,									");
						insQry.append("		updatedDate) VALUES (						");
						insQry.append("	   	?, ?, ?, ?, ?, ?, ?," + currentdatetime + ", ?, " + currentdatetime + ")");
						
						quries.add(insQry.toString());
		
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add(groupId);
						paramTypes.add(0);
						params.add(temp[1]);
						paramTypes.add(0);
						params.add(temp[8]);
						paramTypes.add(0);
						params.add(temp[0]);
						paramTypes.add(0);
						params.add(temp[7]);
						paramTypes.add(0);
						params.add(temp[2]);
						paramTypes.add(0);
						params.add("-7");
						paramTypes.add(0);
						params.add("-7");
						paramTypes.add(0);
				
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					updQry	= new StringBuffer();
					
					updQry.append("	UPDATE Transactions																");
					updQry.append("	SET programCode = 'NORMAL'														");
					updQry.append("	WHERE rgtn IN (																	");
					updQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
					updQry.append("	WHERE  a.rgtn = b.rgtn															");
					updQry.append("	AND a.programCode like 'FER%'													");
					updQry.append("	AND a.bookingDate <= ?															");
					updQry.append("	AND a.sendGroupId = ? 															");
					updQry.append("	AND a.sendCountryCode = ? 														");
					updQry.append("	AND b.statuscode < 152 AND b.recordStatus = 'A' 								");
					
					if(!rgtn.equals(""))
					{
						updQry.append("	AND a.rgtn = ? 																");					
					}
					
					updQry.append("	) 																				");
					
					quries.add(updQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add(processingDate);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(temp1[2]);
					paramTypes.add(0);
					
					if(!rgtn.equals(""))
					{
						params.add(rgtn);
						paramTypes.add(0);					
					}
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);
			
					delQry		= new StringBuffer();
	
					delQry.append(" DELETE FROM  TransactionStatusDetails 											");
					delQry.append("	WHERE rgtn IN (																	");
					delQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
					delQry.append("	WHERE  a.rgtn = b.rgtn															");
					delQry.append("	AND a.programCode like 'FER%'													");
					delQry.append("	AND a.bookingDate <= ?															");
					delQry.append("	AND a.sendGroupId = ? 															");
					delQry.append("	AND a.sendCountryCode = ?														");
					delQry.append("	AND b.statuscode < 152 															");
					
					if(!rgtn.equals(""))
					{
						delQry.append("	AND a.rgtn = ? 																");					
					}
					
					delQry.append("	AND b.recordStatus = 'U')  AND recordStatus = 'U'								");
					
					quries.add(delQry.toString());
			
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add(processingDate);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(temp1[2]);
					paramTypes.add(0);
					
					if(!rgtn.equals(""))
					{
						params.add(rgtn);
						paramTypes.add(0);					
					}
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);	
	
					try 
					{
						Logger.log("Queries Executed.............. : "+ quries +" \nparamsList : "+paramsList,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
	
						updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);	
						flag = true;
					}
					catch (Throwable t) 
					{
						Logger.log("Error in FERProgramCodeUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
						updateResult = -1;
					}		
					finally
					{	
						insQry			= null;
						updQry			= null;	
						delQry			= null;
						quries			= null;
					}
					if(updateResult != -1)
					{
						if(result != null && result.size() > 0)
						{
							String firstName = "", lastName = "", transactionNumber = "", emailId = "", countryCode = "";
							String validityDate = "", bookingDate = "", userId = "", rgtn1 = "";
							String mailStatus = "false";
							
							for(int i=0; i<result.size(); i++)
							{
								StringBuffer mailContent = new StringBuffer();
								String[] temp = (String[]) result.get(i);
								rgtn1 = temp[1] == null ? "" : temp[1];
								firstName = temp[3] == null ? "" : temp[3];
								lastName = temp[4] == null ? "" : temp[4];
								emailId = temp[5] == null ? "" : temp[5];
								transactionNumber = temp[6] == null ? "" : temp[6];
								countryCode = temp[7] == null ? "" : temp[7];
								bookingDate = temp[0] == null ? "" : temp[0];
								userId = temp[9] == null ? "" : temp[9];
								
								try
								{
									validityDate = getValidityDate(countryCode, bookingDate, groupId);	
									Logger.log("records updated for firstName : " + firstName + " lastName : " + lastName + " emailId : " + emailId + " transactionNumber : " + transactionNumber + " bookingDate : "+ bookingDate +" countryCode : " + countryCode,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
								}
								catch (Throwable t) 
								{
									Logger.log("Error in getValidityDate method ", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
								}
 								
								mailContent.append(validityDate);
								
								EventHandler eh = new EventHandler();
								eh.setGroupId(groupId);
								//eh.setLoginId(loginId);
								eh.setUserId(userId);
								eh.setRgtn(rgtn1);
								eh.setEventName("FER_DAEMON_NORMAL_MAIL");					
								eh.setMailBody(mailContent.toString());
								eh.raiseEvent();
								
								Logger.log("mailContent for FER Close	::" + mailContent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);	
							}

							Logger.log("Number of records updated :" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						}
					}
				}
		
				Logger.log("FERProgramCodeUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
				Logger.log("**********************************END OF FERProgramCodeUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
	
				//StringBuffer logger = new StringBuffer("");
				logger.append("\n\nDaemon : FER PROGRAM STATUS UPDATE YR\t" + (flag ? "Success" : "Fail"));
				logger.append("\nNumber of records updated by FER Daemon for YR:: " + ((updateResult != -1 && result != null && result.size() > 0) ? result.size() : updateResult) + "\n\n");
			}
		}
		return updateResult;
	}
	
	
	public int FERProgramCodeUpdate_hourly(String groupId, String rgtn) 
	{
		int updateResult	= -1;
		ArrayList quries	=  new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry	= new StringBuffer();
		long startTime		= System.currentTimeMillis();
		boolean flag = false;
		StringBuffer delQry		        			 = new StringBuffer();
		StringBuffer selQry							 = new StringBuffer();
		StringBuffer insQry							 = new StringBuffer();
		ArrayList result 							 = new ArrayList();

		String fer_expiry_time = "72";
		RGUtil rgutil = new RGUtil();
		Group group = new Group();
		ArrayList grpData = new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			grpData = group.getGroupServiceList(groupId);
			//Logger.log("processingDate for FER convert Country ::" + temp1[2] + " holidayList : " + holidayList.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		}
		catch (Throwable e)
		{
			Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,groupId);
		}
		
		if(grpData!=null && grpData.size() > 0)
		{
			fer_expiry_time = ((String[])grpData.get(0))[6];
			
			if(null == fer_expiry_time)
				fer_expiry_time = "72";
			
			fer_expiry_time = "" + (Integer.parseInt("" + fer_expiry_time) * 60);
		}					

					
		Logger.log("FER convert rgtn : " + rgtn + " fer_expiry_days : "+ fer_expiry_time,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************START OF FERProgramCodeUpdate_hourly********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		selQry		= new StringBuffer();
		quries		= new ArrayList(); 
		paramsList  = new ArrayList<ArrayList<Object>>();
		paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		selQry.append("	SELECT a.bookingDate, a.rgtn, b.statusCode, c.firstName, c.lastName, c.emailId, a.txnRefNo, a.sendCountryCode, a.programCode, a.sendUserId	");
		selQry.append("	FROM Transactions a LEFT JOIN sender c on a.sendGroupId = c.groupId and a.sendUserId = c.userId and a.sendRoleId = c.roleId, TransactionStatusDetails b ");
		selQry.append("	WHERE  a.rgtn = b.rgtn															");
		
		if("IUK".equals(groupId))
			selQry.append("	AND a.programCode = 'FER'													");
		else
			selQry.append("	AND a.programCode  like 'FER%'												");
		
		//selQry.append("	AND a.bookingDate <= DATEADD(hh, - ?, GETDATE())								");
		selQry.append("	AND DATEDIFF(mi,  a.bookingdate, b.amtarriveddate)	> ?							");		
		selQry.append("	AND a.sendGroupId = ? 															");
		selQry.append("	AND b.statuscode < 152 															");
		selQry.append("	AND recordStatus = 'A'															");
		//selQry.append("	AND a.sendCountryCode = ?														");
		selQry.append(" AND a.sendGroupId = c.groupId													");
		
		if(!rgtn.equals(""))
			selQry.append(" AND a.rgtn = ?																");
		
		params.add(fer_expiry_time);
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);
		//params.add(temp1[2]);
		//paramTypes.add(0);
		
		if(!rgtn.equals(""))
		{
			params.add(rgtn);
			paramTypes.add(0);					
		}
		
		try
		{
			result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			Logger.log("Select Query Executed.............. : "+ selQry + " \nparams : "+params + " paramTypes : " + paramTypes,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			selQry = null;
			params = null;
			paramTypes = null;
		}
		
		if(result != null && result.size() > 0)
		{
			Logger.log("Number of records selected	:" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

			for(int i=0; i<result.size(); i++)
			{
				String[] temp = (String[]) result.get(i);
				int insResult = 0;
				
				insQry	= new StringBuffer();
			
				insQry.append("	INSERT INTO TxnFERModeChangeDetails (			");
				insQry.append("		groupId,									");
				insQry.append("		rgtn,										");
				insQry.append("		programCode,								");
				insQry.append("		bookingDate,								");
				insQry.append("		sendCountryCode,							");
				insQry.append("		statusCode,									");
				insQry.append("		createdBy,									");
				insQry.append("		createdDate,								");
				insQry.append("		updatedBy,									");
				insQry.append("		updatedDate) VALUES (						");
				insQry.append("	   	?, ?, ?, ?, ?, ?, ?," + currentdatetime + ", ?, " + currentdatetime + ")");
				
				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add(groupId);
				paramTypes.add(0);
				params.add(temp[1]);
				paramTypes.add(0);
				params.add(temp[8]);
				paramTypes.add(0);
				params.add(temp[0]);
				paramTypes.add(0);
				params.add(temp[7]);
				paramTypes.add(0);
				params.add(temp[2]);
				paramTypes.add(0);
				params.add("-7");
				paramTypes.add(0);
				params.add("-7");
				paramTypes.add(0);
		
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			
			updQry	= new StringBuffer();
			
			updQry.append("	UPDATE Transactions																");
			updQry.append("	SET programCode = 'NORMAL'														");
			updQry.append("	WHERE rgtn IN (																	");
			updQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
			updQry.append("	WHERE  a.rgtn = b.rgtn															");
			updQry.append("	AND a.programCode like 'FER%'														");
			//updQry.append("	AND a.bookingDate <= DATEADD(hh, - ?, GETDATE())								");
			updQry.append("	AND DATEDIFF(mi,  a.bookingdate, b.amtarriveddate)	> ?							");
			updQry.append("	AND a.sendGroupId = ? 															");
			//updQry.append("	AND a.sendCountryCode = ? 														");
			updQry.append("	AND b.statuscode < 152 AND b.recordStatus = 'A' 								");
			
			if(!rgtn.equals(""))
			{
				updQry.append("	AND a.rgtn = ? 																");					
			}
			
			updQry.append("	) 																				");
			
			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
	
			params.add(fer_expiry_time);
			paramTypes.add(1);
			params.add(groupId);
			paramTypes.add(0);
			//params.add(temp1[2]);
			//paramTypes.add(0);
			
			if(!rgtn.equals(""))
			{
				params.add(rgtn);
				paramTypes.add(0);					
			}
	
			paramsList.add(params);
			paramTypesList.add(paramTypes);
	
			delQry		= new StringBuffer();

			delQry.append(" DELETE FROM  TransactionStatusDetails 											");
			delQry.append("	WHERE rgtn IN (																	");
			delQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
			delQry.append("	WHERE  a.rgtn = b.rgtn															");
			delQry.append("	AND a.programCode like 'FER%'													");
			//delQry.append("	AND a.bookingDate <= DATEADD(hh, - ?, GETDATE())								");
			delQry.append("	AND DATEDIFF(mi,  a.bookingdate, b.amtarriveddate)	> ?							");
			delQry.append("	AND a.sendGroupId = ? 															");
			//delQry.append("	AND a.sendCountryCode = ?														");
			delQry.append("	AND b.statuscode < 152 															");
			
			if(!rgtn.equals(""))
			{
				delQry.append("	AND a.rgtn = ? 																");					
			}
			
			delQry.append("	AND b.recordStatus = 'U')  AND recordStatus = 'U'								");
			
			quries.add(delQry.toString());
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
	
			params.add(fer_expiry_time);
			paramTypes.add(1);
			params.add(groupId);
			paramTypes.add(0);
			//params.add(temp1[2]);
			//paramTypes.add(0);
			
			if(!rgtn.equals(""))
			{
				params.add(rgtn);
				paramTypes.add(0);					
			}
	
			paramsList.add(params);
			paramTypesList.add(paramTypes);	

			try 
			{
				Logger.log("Queries Executed.............. : "+ quries +" \nparamsList : "+paramsList,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

				updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);	
				flag = true;
			}
			catch (Throwable t) 
			{
				Logger.log("Error in FERProgramCodeUpdate_hourly", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
				updateResult = -1;
			}		
			finally
			{	
				insQry			= null;
				updQry			= null;	
				delQry			= null;
				quries			= null;
			}
			if(updateResult != -1)
			{
				if(result != null && result.size() > 0)
				{
					String firstName = "", lastName = "", transactionNumber = "", emailId = "", countryCode = "";
					String validityDate = "", bookingDate = "", userId = "", rgtn1 = "";
					String mailStatus = "false";
					
					for(int i=0; i<result.size(); i++)
					{
						StringBuffer mailContent = new StringBuffer();
						String[] temp = (String[]) result.get(i);
						rgtn1 = temp[1] == null ? "" : temp[1];
						firstName = temp[3] == null ? "" : temp[3];
						lastName = temp[4] == null ? "" : temp[4];
						emailId = temp[5] == null ? "" : temp[5];
						transactionNumber = temp[6] == null ? "" : temp[6];
						countryCode = temp[7] == null ? "" : temp[7];
						bookingDate = temp[0] == null ? "" : temp[0];
						userId = temp[9] == null ? "" : temp[9];
						
						try
						{
							validityDate = getValidityDate(countryCode, bookingDate, groupId);	
							Logger.log("records updated for firstName : " + firstName + " lastName : " + lastName + " emailId : " + emailId + " transactionNumber : " + transactionNumber + " bookingDate : "+ bookingDate +" countryCode : " + countryCode,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						}
						catch (Throwable t) 
						{
							Logger.log("Error in getValidityDate method ", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
						}
						
						mailContent.append(validityDate);
						
						EventHandler eh = new EventHandler();
						eh.setGroupId(groupId);
						//eh.setLoginId(loginId);
						eh.setUserId(userId);
						eh.setRgtn(rgtn1);
						eh.setEventName("FER_DAEMON_NORMAL_MAIL");					
						eh.setMailBody(mailContent.toString());
						eh.raiseEvent();
						
						Logger.log("mailContent for FER Close	::" + mailContent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);	
					}

					Logger.log("Number of records updated :" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				}
			}
		}

		Logger.log("FERProgramCodeUpdate_hourly	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF FERProgramCodeUpdate_hourly********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		//StringBuffer logger = new StringBuffer("");
		logger.append("\n\nDaemon : FER PROGRAM STATUS UPDATE YR\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated by FER Daemon for YR:: " + ((updateResult != -1 && result != null && result.size() > 0) ? result.size() : updateResult) + "\n\n");
			
		return updateResult;
	}
	
	public String getValidityDate(String txnCountryCode, String bookingDate, String groupId)
	{
		RGUtil rgutil = new RGUtil();
		ArrayList holidayList = new ArrayList();
		ArrayList holidayListIN = new ArrayList();
		String strBookingDate = "";
		try
		{
			RGUser rgUserCntrl1 = new RGUser();
			holidayList = rgUserCntrl1.getHolidays(txnCountryCode, groupId);
			holidayListIN = rgUserCntrl1.getHolidays("IN", groupId);
		}			
		catch(Throwable t)
		{
			Logger.log("Error in calling getHolidays", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
		}
		holidayList.addAll(holidayListIN);
		
		try 
		{
			if(txnCountryCode.equals("AU"))
			{
				strBookingDate = rgutil.calculateProcessingDate(bookingDate,3,false,false,holidayList,groupId);
			}
			else
			{
				strBookingDate = rgutil.calculateProcessingDate(bookingDate,1,false,false,holidayList,groupId);
			}
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
	
			Date d2 = sdf1.parse(strBookingDate);		
			sdf1.applyPattern("dd MMM yyyy");	
			strBookingDate = sdf1.format(d2);
		}
		catch (Throwable t)
		{
			Logger.log("Error in calculating strBookingDate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			
		}
		return strBookingDate;
	}
	
	public int deactivateUserExchangeRateAlert(String groupId)
	{
		int updateResult	= -1;					
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		ArrayList result	=  new ArrayList();
		params		        =  new ArrayList<Object>();
		paramTypes	        =  new ArrayList<Integer>();
		StringBuffer query	=  new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		query.append(" SELECT													");
		query.append("		userId												");
		query.append("	FROM													");
		query.append("		UserExchangeRate									");
		query.append("	WHERE													");
		query.append("		groupId = ?											");
		query.append("	AND	expiryDate  <=	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)",groupId) + " ");		
		query.append("	AND	isActive = 'Y'										");
		
		params.add(groupId);
		paramTypes.add(0);		
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in userid from UserExchangeRate" , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query = null;								
		}
		
		Logger.log("result :"+result.size() , "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);	
		
		Logger.log("**********************************START OF DEACTIVATE User Exchange Rate Alert********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry 		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		updQry.append(" UPDATE  UserExchangeRate SET									");
		updQry.append("		isActive = 'N',												");
		updQry.append("		isExpired = 'Y',												");
		updQry.append("		updatedBy = '-7',											");
		updQry.append("		updatedDate = " + currentdatetime + "										");
		updQry.append("	WHERE 															");
		updQry.append("		groupId = ?													");
		updQry.append("	AND	expiryDate  <=	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)",groupId) + " ");		
		updQry.append("	AND	isActive = 'Y'												");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			
			Logger.log("updQry :"+updQry+": params :"+params+" updateResult :"+updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in deactivateUserExchangeRateAlert updQry : " + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + (updateResult== -1 ? 0 : updateResult),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by deactivateUserExchangeRateAlert	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END  OF DEACTIVATE User Exchange Rate Alert********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : DEACTIVATE USER EXCHANGE RATE ALERT\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");
		
		if (updateResult != -1)
		{
			if(result != null && result.size() > 0)
			{
				for (int i=0;i<result.size();i++)
				{
					String[] temp = (String[]) result.get(i);
					eh = new EventHandler();
					
					eh.setUserId(temp[0]);
					eh.setGroupId(groupId);
					//eh.setLoginId(temp[2]);
					eh.setEventName("RATEALERT_EXP_SMS");							
					eh.raiseEvent();				

					eh.setEventName("RATEALERT_EXP_MAIL");							
					eh.raiseEvent();				

					mailsSent++;
				}
			}	
		}
		
		logger.append("\n\nDaemon : DEACTIVATE USER EXCHANGE RATE ALERT MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));		
		logger.append("\nMails sent	:: " + mailsSent + "\n\n");
		
		return updateResult;
	}

	public boolean isEncrypted(String value) {
	    return value != null
	        && value.matches("^[0-9A-F]{32,}$");
	}
	
	public int encryptAndUpdateAltEmails(String groupId){
	    
	    ArrayList<Object> selParams = new ArrayList<>();
	    ArrayList<Integer> selParamTypes = new ArrayList<>();
	    ArrayList resultList = null;
	    
	    StringBuffer selectQry = new StringBuffer();
	    String encryptedEmail = "";
	    int totalUpdated = 0;

	    selectQry.append(" SELECT t.alternateEmailId, ");
	    selectQry.append(" t.roleId, 	");
	    selectQry.append(" t.UserId, 	");
	    selectQry.append(" t.loginId 	");
	    selectQry.append(" FROM userMaster t   ");
	    selectQry.append(" WHERE t.groupId = ? ");
	    selectQry.append(" AND t.alternateEmailId IS NOT NULL   ");
	  //  selectQry.append(" AND TRIM(t.alternateEmailId) <> '' 	");
	    selectQry.append(" AND t.alternateEmailId  LIKE '%@%'	");

	    selParams.add(groupId);
	    selParamTypes.add(0);    

	    try {
	        resultList = repository.getRepositoryItems(selectQry, selParams, selParamTypes, groupId);
	    } catch (Throwable t) {
	        Logger.log("Error while fetching alternate emails","EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, groupId);
	        return -1;
	    }
	    
		if (resultList != null && resultList.size() > 0) {

		    for (int i = 0; i < resultList.size(); i++) {
	
		        try {
		            String[] row = (String[]) resultList.get(i);
	
		            String altEmail = row[0] == null ? "" : row[0].trim();
		            String roleId   = row[1] == null ? "" : row[1];
		            String userId   = row[2] == null ? "" : row[2];
		            String loginId  = row[3] == null ? "" : row[3];
	
		            Logger.log("\nBefore Encryption:" +
		                "\naltEmail : " + altEmail +
		                "\nroleId   : " + roleId +
		                "\nuserId   : " + userId +
		                "\nloginId  : " + loginId,
		                "EODDaemon.java", "EODDaemon", null, Logger.INFO
		            );
	
		            if (isEncrypted(altEmail)) {
		                Logger.log("Already encrypted, skipping userId=" + userId,
		                    "EODDaemon.java", "EODDaemon", null, Logger.INFO);
		                continue;
		            }
		            
		            if (!altEmail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
		                Logger.log("Invalid email skipped: " + altEmail,
		                        "EODDaemon.java", "EODDaemon", null, Logger.INFO);
		                continue;
		            }		        
		            		            
		            try {
		            	EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		                encryptedEmail = encDec.encryptString(altEmail);
		            } catch (Throwable t) {
		                Logger.log("Encryption failed for userId=" + userId, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		                continue;
		            }
	
		            try {
		                ArrayList<Object> updParams = new ArrayList<>();
		                ArrayList<Integer> updParamTypes = new ArrayList<>();
		                StringBuffer updQry = new StringBuffer();
	
		                updQry.append(" UPDATE userMaster SET ");
		                updQry.append(" alternateEmailId = ?  ");
		                updQry.append(" WHERE groupId = ?  ");
		                updQry.append(" AND roleId = ?  ");
		                updQry.append(" AND loginId = ? ");
		                updQry.append(" AND UserId = ?  ");
	
		                updParams.add(encryptedEmail);
		                updParamTypes.add(0);
		                updParams.add(groupId);        
		                updParamTypes.add(0);
		                updParams.add(roleId);         
		                updParamTypes.add(0);
		                updParams.add(loginId);        
		                updParamTypes.add(0);
		                updParams.add(userId);         
		                updParamTypes.add(0);
	
		                int res = repository.executeQuery(updQry, updParams, updParamTypes, groupId);
	
		                totalUpdated += res;
	
		                Logger.log("Updated altEmail for userId=" + userId, "EODDaemon.java", "EODDaemon", null, Logger.INFO);
	
		            } catch (Throwable t) {
		                Logger.log("Update failed for userId=" + userId,"EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		            }
	
		        } catch (Throwable t) {
		            Logger.log("Unexpected error processing row index=" + i,"EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		        }
		    }
		}
	    return totalUpdated;
	}

	
	public int sendRORReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("*********** START OF SEND ROR days REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						
		query.append(" SELECT													");
		query.append("		referralId,											");
		query.append("		referrerGroupId,									");
		query.append("		referralEmailId										");
		query.append("	FROM													");
		query.append("		ReferralDetails										");
		query.append("	WHERE													");
		query.append(" 		referrerGroupId = ?									");	
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append(" AND TO_DATE(referralDate + ?, 'DD-MM-YY')= TO_DATE(SYSDATE, 'DD-MM-YY')	");	
		} 
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" AND (referralDate + (? * INTERVAL '1 day'))::date = CURRENT_DATE ");
		} 
		else {
			query.append(" AND	convert(varchar, DATEADD(day,?,referralDate),111)	");	
			query.append("		 = convert(varchar, GETDATE(),111)					");	
		}

		query.append(" AND	status = 'P'										");		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(Integer.parseInt(EnvProperties.getValue("ROR_REMINDER_MAIL_DAYS",groupId)));
		paramTypes.add(1);		
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendRORReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				eh.setReferralId(temp[0]);
				eh.setGroupId(temp[1]);
				//eh.setLoginId(temp[2]);
				eh.setEventName(Constants.ROR_DAYS_MAIL_REMINDER);							
				eh.raiseEvent();				

				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by sendRORReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("*********** END OF SEND ROR days REMINDER MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : SEND ROR DAYS REMINDER MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	public int checkDuplicatetxnRefNo(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		StringBuffer refNoList	=	new StringBuffer();	
		EventHandler eh		=	new EventHandler();
		boolean flag = false;
		int mailsSent = 0;

		Logger.log("**********************************START OF CHECK DUPLICATE TXN REF NO********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						
		query.append(" SELECT															");
		query.append("		sendGroupId,												");
		query.append("		txnRefNo,													");
		query.append("		COUNT(txnRefNo) AS dup_count								");
		query.append("	FROM															");
		query.append("		Transactions												");
		query.append("	WHERE sendGroupId = ?											");
		query.append("	GROUP BY sendGroupId,txnRefNo									");
		query.append("	HAVING (COUNT(txnRefNo) > 1)									");
		
		params.add(groupId);
		paramTypes.add(0);


		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in checkDuplicatetxnRefNo." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query         	= null;	
			params			= null;
			paramTypes		= null;
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				refNoList.append(temp[1] + "~"  + temp[2] + " | ");				
			}
			
			Logger.log("Number of duplicate txn Ref No	::" + result.size() + "\n" + refNoList,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
			eh = new EventHandler();
			
			eh.setGroupId(groupId);
			eh.setEventName(Constants.DUPLICATE_TXN_REF_NO_MAIL);								
			eh.setSubject("Duplicate Txn Ref No");
			eh.setMailBody("Duplicate Txn refno found in system.Please check.\nValue~Count : "+refNoList);
			eh.raiseEvent();
			mailsSent++;
		}	
		else
		{
			Logger.log("NO duplicate values for txn Ref No.","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		}		

		
		Logger.log("Time taken by checkDuplicatetxnRefNo	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF CHECK DUPLICATE TXN REF NO*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : CHECK DUPLICATE TXN REF NO\t" + (flag ? "Success" : "Fail"));		
		logger.append("\nMails sent	:: " + mailsSent + "\n\n");
		
		return 1;
	}
	
	public int deletePageFlowSecureData(String groupId)
	{
		StringBuffer delQry		= new StringBuffer();
		int deleteResult		= -1;
		boolean flag = false;
		
		try
		{
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				delQry.append(" DELETE FROM pageFlowTrackerSecure WHERE createddate  < (LOCALTIMESTAMP - 2) ");	
			} else {
				delQry.append(" DELETE FROM pageFlowTrackerSecure ");	
				delQry.append(" WHERE " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10), createdDate, 121)",groupId) + " < " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10), GETDATE()-2, 121)",groupId) + " "); 
			}
			try 
			{
				deleteResult = repository.executeQuery(delQry,groupId);
				flag = true;
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deletePageFlowSecureData", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
				deleteResult = -1;
			}
			finally
			{
				delQry 		= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in deletePageFlowSecureData main catch", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			deleteResult = -1;
		}
		finally
		{
			delQry 		= null;
		}
		
		logger.append("\n\nDaemon : DELETE PAGE FLOW SECURE DATA\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records deleted	:: " + deleteResult + "\n\n");
		
		return deleteResult;
	}
	
	public int deleteLastLoginUserData(String groupId)
	{
		StringBuffer delQry		= new StringBuffer();
		int deleteResult		= -1;
		boolean flag = false;
		
		try
		{
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				delQry.append(" DELETE FROM UserLastLoginDetails WHERE createddate  < (LOCALTIMESTAMP - 2) and groupId = '"+groupId+"' ");	
			} else {
				delQry.append(" DELETE FROM UserLastLoginDetails ");	
				delQry.append(" WHERE " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10), createdDate, 121)",groupId) + " < " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10), GETDATE()-2, 121)",groupId) + "and groupId = '"+groupId+"' "); 
			}
			try 
			{
				deleteResult = repository.executeQuery(delQry,groupId);
				flag = true;
			}
			catch (Throwable t) 
			{
				Logger.log("Error in UserLastLoginDetails", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
				deleteResult = -1;
			}
			finally
			{
				delQry 		= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in UserLastLoginDetails main catch", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			deleteResult = -1;
		}
		finally
		{
			delQry 		= null;
		}
		
		logger.append("\n\nDaemon : DELETE LAST LOGIN DETAILS DATA\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records deleted	:: " + deleteResult + "\n\n");
		
		return deleteResult;
	}

	public int sendREMExpiryWarningReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();
		DateFormat df1 = new SimpleDateFormat("MMMMM dd yyyy");
		DateFormat df2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		Logger.log("*********** START OF SEND REM expiry warning days REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						
		query.append(" SELECT														");
		query.append("		b.userId,												");
		query.append("		a.dateFrom,												");
		query.append("		a.dateTo,												");
		query.append("		b.firstName,											");
		query.append("		b.lastName												");
		query.append("	FROM														");
		query.append("		PromoBeneficiary a,Sender b								");
		query.append("	WHERE														");
		query.append("		a.groupId=b.groupId										");	
		query.append("		AND a.userId = b.userId									");	
		query.append("		AND promoId IN ( SELECT promoId FROM PromoMaster WHERE promoName LIKE 'LP~%IN~INR' )		");	
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" AND TO_DATE(a.dateTo - ?, 'DD-MM-YY') = TO_DATE(SYSDATE, 'DD-MM-YY') ");
		} 
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" AND (a.dateTo - (? * INTERVAL '1 day'))::date = CURRENT_DATE ");
		} 
		else {
		    query.append(" AND CONVERT(varchar, DATEADD(day, -?, a.dateTo), 111) = CONVERT(varchar, GETDATE(), 111) ");
		}

		query.append("		AND a.groupId = ?										");		
		
		params.add(EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS")!=null && !EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS").equals("") ? Integer.parseInt(EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS")): 15);
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendREMExpiryWarningReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				StringBuffer mailContent = new StringBuffer();
				String endDate = "";
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				try
				{
					endDate = df1.format(df2.parse(temp[2]));
				}
				catch(Exception e)
				{
					Logger.log("Error in sendREMExpiryWarningReminderMail." , "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,groupId);	
				}

				mailContent.append("Dear " + temp[3] + " " + temp[4] + ",");
				mailContent.append("\n\t\tORP would like to inform you that your ORP Earn Money (REM) account is going to expire after "  + ((EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS")!=null  && !EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS").equals("")) ?  Integer.parseInt(EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS")) :  "15" ) + " days on " + endDate + ".");
				mailContent.append("\n\nORP recommends that you please redeem whatever points you have leftover.");
				mailContent.append("\n\nIn the absence of that, those points will lapse after the expiry of your REM membership.");
				mailContent.append("\n\nIf you need any further clarifications, you can log on to www.ORP.com or e-mail us at support@remitguru.com.");
				mailContent.append("\n\nRegards,");
				mailContent.append("\nORP.com");
								
				eh.setGroupId(groupId);
				eh.setUserId(temp[0]);
				eh.setEventName("LP_EARN_MONEY_SCHEME_EXPIRY_WARNING");							
				eh.setSubject("Warning. Your Remitguru Earn Money scheme membership is going to expire soon.");		
				eh.setMailBody(mailContent.toString());
				eh.raiseEvent();				

				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by sendREMExpiryWarningReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("*********** END OF SEND REM expiry warning days REMINDER MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : SEND REM expiry warning days REMINDER MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}


	public int sendREMExpiryMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		int updateResult	= -1;
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();		
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		Logger.log("*********** START OF SEND REM expiry REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		//UPDATE query to lapse all the points		
		
		query.append("	UPDATE LoyaltyPointStatement SET  canRedeem = 'E',				");
		query.append("	updatedBy = '-7',												");
		query.append("	updatedDate = " + currentdatetime + "					");
		query.append("	WHERE statementId IN											");
		query.append("	(SELECT statementId FROM LoyaltyPointStatement a, Transactions b");
		query.append("	WHERE a.eventNo = b.rgtn										");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("	AND to_char(a.userid) ||'~'|| b.sendcountrycode IN 				");
			query.append("	(SELECT	distinct to_char(a.userid) ||'~'|| b.sendcountrycode	");
		} else {
			query.append("	AND convert(varchar,userId) + sendCountryCode IN 				");
			query.append("	(SELECT	distinct convert(varchar,a.userId) + b.sendCountryCode	");	
		}
		query.append("	FROM PromoBeneficiary a,PromoMaster b							");
		query.append("	WHERE a.promoId=b.promoId										");
		query.append("	AND a.promoId IN												");
		query.append("	(SELECT promoId FROM PromoMaster WHERE promoName LIKE 'LP~%IN~INR')");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("	AND TO_CHAR(a.dateto, 'YYYY/MM/DD') = TO_CHAR(localtimestamp, 'YYYY/MM/DD')			");
		} else {			
			query.append("	AND " + rgUtil.convertDateFormat("CONVERT(varchar,a.dateTo,111)",groupId) + " = " + rgUtil.convertDateFormat("CONVERT(varchar, GETDATE(),111)",groupId) + "");		
		}
		query.append("	AND a.groupId = ? )												");		
		query.append("	AND claimType='C' 												");
		query.append("	and canRedeem = 'Y' )											");
				
		params.add(groupId);
		paramTypes.add(0);			

		try 
		{
			updateResult = repository.executeQuery(query, params, paramTypes,groupId);			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in groupCustomerRiskLimitRulesStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			query         = null;
			params         = null;
			paramTypes     = null;				
		}
		
		Logger.log("Points lapsed for :: " + updateResult + " users.","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
					
		params		             	= new ArrayList<Object>();
		paramTypes	             	= new ArrayList<Integer>();	
		query						=	new StringBuffer();	
		
		query.append(" SELECT														");
		query.append("		b.userId,												");
		query.append("		a.dateFrom,												");
		query.append("		a.dateTo												");
		query.append("	FROM														");
		query.append("		PromoBeneficiary a,Sender b								");
		query.append("	WHERE														");
		query.append("		a.groupId=b.groupId										");	
		query.append("		AND a.userId = b.userId									");	
		query.append("		AND promoId IN ( SELECT promoId FROM PromoMaster WHERE promoName LIKE 'LP~%IN~INR' )		");	
		query.append("		AND " + rgUtil.convertDateFormat("CONVERT(varchar,a.dateTo,111)",groupId) + " = ");	
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, GETDATE(),111)",groupId) + " ");	
		query.append("		AND a.groupId = ?										");		
				
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendREMExpiryMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
								
				eh.setGroupId(groupId);
				eh.setUserId(temp[0]);
				eh.setEventName("LP_EARN_MONEY_SCHEME_EXPIRY");							
				eh.raiseEvent();				

				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by sendREMExpiryMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("*********** END OF SEND REM expiry MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : SEND REM expiry MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	public int sendAgencyValidityReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("**********************************START OF SEND AgencyValidity REMINDER MAIL********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		String validityReminderDays = EnvProperties.getValue("SCHEDULE_AGENCY_VALIDITY_REMINDER_MAIL_DAYS", groupId);
		if(validityReminderDays ==null || validityReminderDays.isEmpty()) {
			return 0;
		}
		
		String[] dayDifference = validityReminderDays.split(",");
		if(dayDifference.length <= 0) {
			return 0;
		}
		
		query.append(" SELECT											");
		query.append("		GROUPID,									");
		query.append("		AGENCYID,									");
		query.append("		AGENCYNAME,									");
		query.append("		AGENCYDISPLAYNAME,							");
		query.append("		DATEDIFF(day, GETDATE(), VALIDTO) as dayDiff ");
		query.append("	FROM											");
		query.append("		AgencyMaster								");
		query.append("	WHERE											");
		query.append("	(												");
		for (int i = 0; i < dayDifference.length; i++) {
			query.append("	DATEDIFF(day, GETDATE(), VALIDTO) = ").append(dayDifference[i]).append("  ");
			query.append("OR");
		}
		query.setLength(query.length() - 2); // remove extra OR after completion of for loop
		query.append("	)												");		
		query.append("		AND	groupId = ?									");
		query.append(" 		AND	isActive='Y'								");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendAgencyValidityReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query         = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				eh.setGroupId(temp[0]);
				eh.setEventName(Constants.AGENCY_VALIDITY_REMINDER_MAIL);
				eh.raiseEvent();				

				//eh.setEventName(Constants.SCH_TXN_REMINDER_SMS);								
				//eh.raiseEvent();
				
				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by sendAgencyValidityReminderMail ::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF SEND AgencyValidity REMINDER MAIL*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : SEND SCHEDULE AgencyValidity REMINDER MAIL\t" + ((result!=null ? result.size() : 0)==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	public int senderDocExpReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();
		EODDaemon eodDaemon = new EODDaemon();

		Logger.log("*********** START OF senderDocExpReminderMail REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						
		String validityReminderDays = EnvProperties.getValue("SCHEDULE_DOC_EXPIRY_REMINDER_MAIL", groupId);
		if(validityReminderDays ==null || validityReminderDays.isEmpty()) {
			return 0;
		}
		
		String[] dayDifference = validityReminderDays.split(",");
		if(dayDifference.length <= 0) {
			return 0;
		}
		
		query.append(" 		SELECT														");	
		query.append(" 		a.groupId,                                                  ");	//0
		query.append(" 		a.userId,                                                   ");	//1
		query.append(" 		a.loginId,                                                  ");	//2
		query.append(" 		a.ISEXPIRED,										        ");	//3
		query.append(" 		a.EXPIRYDATE,	                                            ");	//4
 		query.append(" 		DATEDIFF(day,GETDATE(), EXPIRYDATE) AS DateDiff	,           ");	//5
		query.append(" 		b.firstName,                                                ");	//6
		query.append(" 		b.lastName,                                                 ");	//7
		query.append(" 		a.docIdNumber,                                              ");	//8
		query.append(" 		c.docName,                                                  ");	//9
		query.append(" 		b.emailId                                                   ");	//10
		query.append(" 	FROM												            ");	
		query.append(" 		SenderRiskDocUploadDetails	a, sender b	, DocumentMaster c  ");	
		query.append(" 		where a.groupId=?                                   	    ");	
		query.append(" 		and a.groupid = b.groupid                                   ");	
		query.append(" 		and b.userId = a.userId                                     ");	
		query.append(" 		and a.docType = c.docType                                   ");			
		query.append(" 		and a.ISEXPIRED='N'                                         ");			
 		query.append("	 and (															");
		for (int i = 0; i < dayDifference.length; i++) {
			query.append("	DATEDIFF(day, GETDATE(), EXPIRYDATE) = ").append(dayDifference[i]).append("  ");
			query.append("OR");
		}
		query.setLength(query.length() - 2); // remove extra OR after completion of for loop
		query.append("	)																");		
		query.append(" 		order by a.createdDate desc                                 ");	

		
		params.add(groupId);
		paramTypes.add(0);
		
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in senderDocExpReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query = null;								
		}

		 
		if(result != null && result.size() > 0)
				{
				
			 
					String firstName = "", lastName = "",  emailId = "", documentName = "";
					String expDate = "",  userId = "",loginId="",isexpired="";
					String mailStatus = "false";
					
					for(int i=0; i<result.size(); i++)
					{
						StringBuffer mailContent = new StringBuffer();
						String[] temp = (String[]) result.get(i);
						userId 			 = temp[1] == null ? "" : temp[1];
						loginId 		 = temp[2] == null ? "" : temp[2];
						expDate 		 = temp[4] == null ? "" : temp[4];						
						firstName		 = temp[6] == null ? "" : temp[6];
						lastName		 = temp[7] == null ? "" : temp[7];
						emailId 		 = temp[10] == null ? "" : temp[10];
						documentName 	 = temp[8] == null ? "" : temp[8];						 
						isexpired 		 = temp[3] == null ? "" : temp[3];	
						
						
						
 						eh.setGroupId(groupId);
						eh.setLoginId(emailId);
						eh.setUserId(userId);
 						eh.setEventName("SEND_DOC_EXP_REM_MAIL");					
						eh.setMailBody(mailContent.toString());
						eh.raiseEvent();
						
						Logger.log("mailContent for DocExp Close	::" + mailContent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);	
					}

					Logger.log("Number of records updated :" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				}
		
		Logger.log("Number of senderDocExpReminderMail   sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by senderDocExpReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("*********** END OF SEND senderDocExpReminderMail days REMINDER MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : SEND ROR DAYS REMINDER MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	public int agencyDocExpReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();
		EODDaemon eodDaemon = new EODDaemon();

		Logger.log("*********** START OF agencyDocExpReminderMail REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
						
		String validityReminderDays = EnvProperties.getValue("SCHEDULE_DOC_EXPIRY_REMINDER_MAIL", groupId);
		if(validityReminderDays ==null || validityReminderDays.isEmpty()) {
			return 0;
		}
		
		String[] dayDifference = validityReminderDays.split(",");
		if(dayDifference.length <= 0) {
			return 0;
		}
		
		query.append(" 		SELECT														");	
		query.append(" 		a.groupId,                                                  ");	//0
		query.append(" 		a.AGENCYID,                                                  ");//1
		query.append(" 		b.AGENCYNAME,                                                 ");//2
		query.append(" 		a.ISEXPIRED,										        ");	//3
		query.append(" 		a.EXPIRYDATE,	                                            ");	//4
 		query.append(" 		DATEDIFF(day,GETDATE(), EXPIRYDATE) AS DateDiff	,           ");	//5	
 		query.append(" 		c.docName,                                                  ");	//6
		query.append(" 		b.emailId                                                   ");	//7
		query.append(" 	FROM												            ");	
		query.append(" 		agencyDocUploadDtls	a, AGENCYMASTER b	, DocumentMaster c  ");	
		query.append(" 		where a.groupId=?                                   	    ");	
		query.append(" 		and a.groupid = b.groupid                                   ");	
 		query.append(" 		and a.docType = c.docType                                   ");
		query.append(" 		and a.agencyId = b.agencyId                                    ");
		//query.append(" 		and DATEDIFF(day,GETDATE(), EXPIRYDATE) <= 5                ");	
		//query.append(" 		and DATEDIFF(day,GETDATE(), EXPIRYDATE) >= 0                ");	
		//query.append(" 		--and recordStatus='U'                                      ");	
		query.append(" 		and a.ISEXPIRED='N'                                         ");			
 		query.append("	 and (															");
		for (int i = 0; i < dayDifference.length; i++) {
			query.append("	DATEDIFF(day, GETDATE(), EXPIRYDATE) = ").append(dayDifference[i]).append("  ");
			query.append("OR");
		}
		query.setLength(query.length() - 2); // remove extra OR after completion of for loop
		query.append("	)																");		
		query.append(" 		order by a.createdDate desc                                 ");	

		
		params.add(groupId);
		paramTypes.add(0);
		
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in agencyDocExpReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query = null;								
		}

		 
		if(result != null && result.size() > 0)
				{
				
			 
					String agencyId = "", agencyName = "",  emailId = "", documentName = "";
					String expDate = "",  userId = "",loginId="",isexpired="";
					String mailStatus = "false";
					
					for(int i=0; i<result.size(); i++)
					{
						StringBuffer mailContent = new StringBuffer();
						String[] temp = (String[]) result.get(i);
						agencyId 		 = temp[1] == null ? "" : temp[1];
						agencyName 		 = temp[2] == null ? "" : temp[2];
						expDate 		 = temp[4] == null ? "" : temp[4];			
						
						emailId 		 = temp[7] == null ? "" : temp[7];
						documentName 	 = temp[6] == null ? "" : temp[6];						 
						isexpired 		 = temp[4] == null ? "" : temp[4];	
						
						
						
 						eh.setGroupId(groupId);
						eh.setLoginId(emailId);
						eh.setUserId(agencyId);
						eh.setMailBody2(documentName);
						eh.setEventName("ADM_DOC_EXP_REM_MAIL");					
						eh.setMailBody(mailContent.toString());
						eh.raiseEvent();
						
						Logger.log("mailContent for DocExp Close	::" + mailContent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);	
					}

					Logger.log("Number of records updated :" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				}
		
		Logger.log("Number of DocExp mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by agencyDocExpReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("*********** END OF SEND sendDocExpReminderMail days REMINDER MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : SEND ROR DAYS REMINDER MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	
	public int agencyOwnerExpReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();
		EODDaemon eodDaemon = new EODDaemon();

		Logger.log("*********** START OF agencyOwnerExpReminderMail REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		 
		

		query.append(" 		SELECT	distinct															");	
		query.append(" 		a.groupId,                                                  				");	//0
		query.append(" 		a.AGENCYID,                                                 				"); //1		 
		query.append(" 		a.Email	,                                            						");	//2
		query.append(" 		FORMAT(a.docEXPIRYDATE, 'dd-MM-yyyy'),						        		");	//3 
		query.append(" 		b.AGENCYNAME		,										        		");	//4
		query.append(" 		g.docName,													        		");	//5
		query.append(" 		A.DoctNumber												        		");	//6
 		query.append(" 		FROM												        				");	
		query.append(" 		AgentOwnerDetails	a, AGENCYMASTER b  ,DocumentMaster g					");	
		query.append(" 		where a.groupId=?	                         	          	    			");	
 		query.append(" 		and a.groupid = b.groupid                                   				");
		query.append(" 		and a.agencyId = b.agencyId  												");			
		query.append(" 		and a.DocType=cast(g.docId as varchar)										");			
		query.append(" 		and (( DATEDIFF(day, GETDATE(), docEXPIRYDATE)=30 ) 						");	
		query.append(" 		OR ( DATEDIFF(day, GETDATE(), docEXPIRYDATE)=15 )							");	
		query.append(" 		OR ( DATEDIFF(day, GETDATE(), docEXPIRYDATE)=7 ))							");	
 
		
		params.add(groupId);
		paramTypes.add(0);
		
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in agencyOwnerExpReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);			
		}		
		finally
		{
			query = null;								
		}

		 
		if(result != null && result.size() > 0)
				{
				
			 
					String agencyId = "", agencyName = "",  emailId = "", documentName = "",documentNumber = "";
					String expDate = "",  userId = "",loginId="",isexpired="";
					String mailStatus = "false";
					
					for(int i=0; i<result.size(); i++)
					{
						StringBuffer mailContent = new StringBuffer();
						String[] temp = (String[]) result.get(i);
						agencyId 		 = temp[1] == null ? "" : temp[1];
						agencyName 		 = temp[4] == null ? "" : temp[4];
						expDate 		 = temp[3] == null ? "" : temp[3];						
						emailId 		 = temp[2] == null ? "" : temp[2];
						documentName 	 = temp[5] == null ? "" : temp[5];		
						documentNumber 	 = temp[6] == null ? "" : temp[6];
 						
  						eh.setGroupId(groupId);
						eh.setLoginId(emailId);
						eh.setUserId(agencyId);
 						eh.setEventName("AGM_OWNER_EXP_REM_MAIL");					
						eh.setMailBody(mailContent.toString());
						eh.raiseEvent();
						
						Logger.log("mailContent for DocExp Close	::" + mailContent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);	
					}
					
					
					

					Logger.log("Number of records updated :" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
				}
		
		Logger.log("Number of agencyOwnerExpReminderMail mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by agencyOwnerExpReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("*********** END OF SEND agencyOwnerExpReminderMail days REMINDER MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : SEND AGENCYOWNEREXP DAYS REMINDER MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	

	public int senderDocExpUpdateDaemon(String groupId)
	{
		int updateResult	= -1;					
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF update senderDocExpUpdateDaemon ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry.append(" UPDATE  SenderRiskDocUploadDetails SET							");
		updQry.append("		ISEXPIRED = 'Y'												");
		if ("ALN".equals(groupId))
		{
			updQry.append("		,isActive='N'											");
		}
		updQry.append("	WHERE 															");
 		updQry.append("		groupId = ?													");
 		updQry.append("	AND	ISEXPIRED='N'												");

 		if ("ALN".equals(groupId) || "DTBK".equals(groupId) || "DTBU".equals(groupId) || "DTBT".equals(groupId))
 		{
 	        if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
 	        {
 	            updQry.append(" AND EXPIRYDATE < SYSDATE ");
 	        }
 	        else
 	        {
 	            updQry.append(" AND EXPIRYDATE < GETDATE() ");
 	        }
 	    }
		else
		{
			updQry.append("	AND DATEADD(ms, -3, DATEADD(day, DATEDIFF(day, 0, EXPIRYDATE) + 1, 0)) < DATEADD(day, 1, GETDATE())	");//This explicitly adds 1 day to the current date.

		}
		
		params.add(groupId);
		paramTypes.add(0);
		
		Logger.log("senderDocExpUpdateDaemon Query: "+updQry+" \n"+params, "EODDaemon.java", "EODDaemon", null, Logger.INFO);	

		Logger.log("**********************************START OF update senderDocExpUpdateDaemon ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in senderDocExpUpdateDaemon updQry : " + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by senderDocExpUpdateDaemon	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END  OF senderDocExpUpdateDaemon ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : senderDocExpUpdateDaemon \t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}
	
	
	
	public int agencyDocExpUpdateDaemon(String groupId)
	{
		int updateResult	= -1;					
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF update agencyDocExpUpdateDaemon ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		updQry.append(" UPDATE  agencyDocUploadDtls SET											");
		updQry.append("		ISEXPIRED = 'Y'												");
		updQry.append("	WHERE 															");
 		updQry.append("		groupId = ?													");
  		updQry.append("	AND	ISEXPIRED='N' AND EXPIRYDATE < DATEADD(day, 1, GETDATE())	");//This explicitly adds 1 day to the current date.

		params.add(groupId);
		paramTypes.add(0);
		 
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in agencyDocExpUpdateDaemon updQry : " + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1; 
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("Time taken by agencyDocExpUpdateDaemon	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END  OF agencyDocExpUpdateDaemon ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : agencyDocExpUpdateDaemon \t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}	

	public int cleanUpData(String groupId)
	{  
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer delQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int deleteResult								= -1;
		boolean flag = false;
		
		try
		{	
			delQry		= new StringBuffer();

			delQry.append(" DELETE	FROM  UserTokenDetails			");
			delQry.append("	WHERE 									");
			delQry.append("		groupId = ?							");
			delQry.append("	AND createdDate <=						");
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			    delQry.append(" SYSDATE - INTERVAL '48' HOUR ");
			} 
			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			    delQry.append(" CURRENT_TIMESTAMP - INTERVAL '48 hours' ");
			} 
			else {
			    delQry.append(" DATEADD(hour, -48, GETDATE()) ");
			}
			
			quries.add(delQry.toString());
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(groupId);	//groupId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			delQry		= new StringBuffer();
			
			delQry.append(" DELETE	FROM  SessionParams				");
			delQry.append("	WHERE 									");
			delQry.append("		groupId = ?							");
			delQry.append("	AND createdDate <=						");
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			    delQry.append(" SYSDATE - INTERVAL '48' HOUR ");
			} 
			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			    delQry.append(" CURRENT_TIMESTAMP - INTERVAL '48 hours' ");
			} 
			else {
			    delQry.append(" DATEADD(hour, -48, GETDATE()) ");
			}
			quries.add(delQry.toString());
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(groupId);	//groupId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			delQry		= new StringBuffer();
			
			delQry.append(" DELETE	FROM  SessionLogDetails			");
			delQry.append("	WHERE 									");
			delQry.append("		groupId = ?							");
			delQry.append("	AND createdDate <=						");
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			    delQry.append(" SYSDATE - INTERVAL '48' HOUR ");
			} 
			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			    delQry.append(" CURRENT_TIMESTAMP - INTERVAL '48 hours' ");
			} 
			else {
			    delQry.append(" DATEADD(hour, -48, GETDATE()) ");
			}

			quries.add(delQry.toString());
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(groupId);	//groupId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{
				deleteResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
				flag = true;
				Logger.log("CleanUp Data quries : groupId : " + groupId + " deleteResult : "+ deleteResult, "EODDaemon.java", "EODDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in cleanUpData", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
				deleteResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in cleanUpData", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			deleteResult = -1;
		}
		
		logger.append("\n\nDaemon : CleanUp Data \t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records deleted	:: " + deleteResult + "\n\n");
		
		return deleteResult;
	}
	
	private StringBuffer getResetCustomerRiskLimitsQueryForOracle() {
		
		StringBuffer updQry = new StringBuffer();
		updQry.append(" UPDATE sendertransactiondetails															");
		updQry.append(" SET                                                                                     ");
		updQry.append("     dailytxnnolimit = 0,                                                                ");
		updQry.append("     txnamtdailylimit = 0,                                                               ");
		updQry.append("     weeklytxnnolimit = (                                                                ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( TO_CHAR(localtimestamp, 'DAY') = 'TUESDAY' ) THEN                    ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 weeklytxnnolimit                                                        ");
		updQry.append("         END                                                                             ");
		updQry.append("     ),                                                                                  ");
		updQry.append("     txnamtweeklylimit = (                                                               ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( TO_CHAR(localtimestamp, 'DAY') = 'TUESDAY' ) THEN 0                  ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 txnamtweeklylimit                                                       ");
		updQry.append("         END                                                                             ");
		updQry.append("     ),                                                                                  ");
		updQry.append("     monthlytxnnolimit = (                                                               ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( to_char(sysdate,'DD') = 1 ) THEN                                     ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 monthlytxnnolimit                                                       ");
		updQry.append("         END                                                                             ");
		updQry.append("     ), txnAmtMonthlyLimit = (                                                           ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( to_char(sysdate,'DD') = 1 ) THEN                                     ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 txnamtmonthlylimit                                                      ");
		updQry.append("         END),                                                                           ");
		updQry.append("     quarterlytxnnolimit = (                                                             ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( ( to_char(sysdate,'DDMM') = 0104 )                                   ");
		updQry.append("                    OR ( to_char(sysdate,'DDMM') = 0107)                                 ");
		updQry.append("                    OR ( to_char(sysdate,'DDMM') = 0110 )                                ");
		updQry.append("                    OR ( to_char(sysdate,'DDMM') = 0101 ) ) THEN			                ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 quarterlytxnnolimit                                                     ");
		updQry.append("         END                                                                             ");
		updQry.append("     ),                                                                                  ");
		updQry.append("     txnamtquarterlylimit = (                                                            ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( ( to_char(sysdate,'DDMM') = 0104 )                                   ");
		updQry.append("                    OR ( to_char(sysdate,'DDMM') = 0107 )                                ");
		updQry.append("                    OR ( to_char(sysdate,'DDMM') = 0110 )                                ");
		updQry.append("                    OR ( to_char(sysdate,'DDMM') = 0101 ) ) THEN                         ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 txnamtquarterlylimit                                                    ");
		updQry.append("         END                                                                             ");
		updQry.append("     ),                                                                                  ");
		updQry.append("     halfyearlytxnnolimit = (                                                            ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( ( to_char(sysdate,'DDMM') = (                                        ");
		updQry.append("                 SELECT                                                                  ");
		updQry.append("                     CASE                                                                ");
		updQry.append("                         WHEN limitresetfy = 'Y' THEN                                    ");
		updQry.append("                             '0110'                                                      ");
		updQry.append("                         ELSE                                                            ");
		updQry.append("                             '0107'                                                      ");
		updQry.append("                     END                                                                 ");
		updQry.append("                 FROM                                                                    ");
		updQry.append("                     groupservices                                                       ");
		updQry.append("                 WHERE                                                                   ");
		updQry.append("                     groupid = ?                                                    		");
		updQry.append("             ) )                                                                         ");
		updQry.append("                    OR ( to_char(sysdate,'DDMM') = (                                     ");
		updQry.append("                 SELECT                                                                  ");
		updQry.append("                     CASE                                                                ");
		updQry.append("                         WHEN limitresetfy = 'Y' THEN                                    ");
		updQry.append("                             '0104'                                                      ");
		updQry.append("                         ELSE                                                            ");
		updQry.append("                             '0101'                                                      ");
		updQry.append("                     END                                                                 ");
		updQry.append("                 FROM                                                                    ");
		updQry.append("                     groupservices                                                       ");
		updQry.append("                 WHERE                                                                   ");
		updQry.append("                     groupid = ?                                                    		");
		updQry.append("             ) ) ) THEN                                                                  ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 halfyearlytxnnolimit                                                    ");
		updQry.append("         END                                                                             ");
		updQry.append("     ),                                                                                  ");
		updQry.append("     txnamthalfyearlylimit = (                                                           ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( ( to_char(sysdate,'DDMM') = (                                        ");
		updQry.append("                 SELECT                                                                  ");
		updQry.append("                     CASE                                                                ");
		updQry.append("                         WHEN limitresetfy = 'Y' THEN                                    ");
		updQry.append("                             '0110'                                                      ");
		updQry.append("                         ELSE                                                            ");
		updQry.append("                             '0107'                                                      ");
		updQry.append("                     END                                                                 ");
		updQry.append("                 FROM                                                                    ");
		updQry.append("                     groupservices                                                       ");
		updQry.append("                 WHERE                                                                   ");
		updQry.append("                     groupid = ?                                                    		");
		updQry.append("             ) )                                                                         ");
		updQry.append("                    OR ( to_char(sysdate,'DDMM') = (                                     ");
		updQry.append("                 SELECT                                                                  ");
		updQry.append("                     CASE                                                                ");
		updQry.append("                         WHEN limitresetfy = 'Y' THEN                                    ");
		updQry.append("                             '0104'                                                      ");
		updQry.append("                         ELSE                                                            ");
		updQry.append("                             '0101'                                                      ");
		updQry.append("                     END                                                                 ");
		updQry.append("                 FROM                                                                    ");
		updQry.append("                     groupservices                                                       ");
		updQry.append("                 WHERE                                                                   ");
		updQry.append("                     groupid = ?                                                    		");
		updQry.append("             ) ) ) THEN                                                                  ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 txnamthalfyearlylimit                                                   ");
		updQry.append("         END                                                                             ");
		updQry.append("     ),                                                                                  ");
		updQry.append("     annualtxnnolimit = (                                                                ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( to_char(sysdate,'DDMM') = (                                          ");
		updQry.append("                 SELECT                                                                  ");
		updQry.append("                     CASE                                                                ");
		updQry.append("                         WHEN limitresetfy = 'Y' THEN                                    ");
		updQry.append("                             '0104'                                                      ");
		updQry.append("                         ELSE                                                            ");
		updQry.append("                             '0101'                                                      ");
		updQry.append("                     END                                                                 ");
		updQry.append("                 FROM                                                                    ");
		updQry.append("                     groupservices                                                       ");
		updQry.append("                 WHERE                                                                   ");
		updQry.append("                     groupid = ?                                                   		");
		updQry.append("             ) ) THEN                                                                    ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 annualtxnnolimit                                                        ");
		updQry.append("         END                                                                             ");
		updQry.append("     ),                                                                                  ");
		updQry.append("     txnamtannuallimit = (                                                               ");
		updQry.append("         CASE                                                                            ");
		updQry.append("             WHEN ( to_char(sysdate,'DDMM') = (                                          ");
		updQry.append("                 SELECT                                                                  ");
		updQry.append("                     CASE                                                                ");
		updQry.append("                         WHEN limitresetfy = 'Y' THEN                                    ");
		updQry.append("                             '0104'                                                      ");
		updQry.append("                         ELSE                                                            ");
		updQry.append("                             '0101'                                                      ");
		updQry.append("                     END                                                                 ");
		updQry.append("                 FROM                                                                    ");
		updQry.append("                     groupservices                                                       ");
		updQry.append("                 WHERE                                                                   ");
		updQry.append("                     groupid = ?                                                    		");
		updQry.append("             ) ) THEN                                                                    ");
		updQry.append("                 0                                                                       ");
		updQry.append("             ELSE                                                                        ");
		updQry.append("                 txnamtannuallimit                                                       ");
		updQry.append("         END                                                                             ");
		updQry.append("     )                                                                                   ");
		updQry.append(" WHERE                                                                                   ");
		updQry.append("     groupid = ?                                                                   		");

		return updQry;
	}
	
	/**
	 * @param args
	 */
	public static void main(String[] args) 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		EODDaemon eodDaemon = new EODDaemon();
		
		eodDaemon.logger.append("\nSummary --> Start time : " + datetime);
		
		//Group group = new Group();
		//ArrayList groupList = group.getActiveGroupList(args[0]);
		//if(groupList != null && groupList.size() > 0)
		//{
			//for(int i=0; i<groupList.size(); i++)
			//{
				//String[] grpArr = (String[])groupList.get(i);

		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					try
					{
						daemon = "1";
						
						eodDaemon.deactivateGroup((String)grpArr[i]);
						
						if(!"ICA".equals((String)grpArr[i]))
						{
						
							daemon = "2";
							
							eodDaemon.resetCustomerRiskLimits((String)grpArr[i]);
						}
						
						if("ALN".equals((String)grpArr[i]))
						{
						
							daemon = "2.2";
							
							eodDaemon.resetReceiverRiskLimits((String)grpArr[i]);
							
							try
							{
								//CODE TO RESET THE RATE SCHEDULER CONFIG FLAG -- ADDED BY YASH
								daemon = "2.3";
								
								eodDaemon.resetRecvAgencyRateScheduleFlag((String)grpArr[i]);
							}
							catch(Exception e)
							{
								Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,(String)grpArr[i]);
							}
						}
						
						daemon = "3";
						
						//eodDaemon.deadTansactionBox((String)grpArr[i]); //moved it in 1 hour daemon
						
						if(!("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]) || "IUS".equals((String)grpArr[i]) || "ISG".equals((String)grpArr[i])))
						{
							daemon = "4";
		
							eodDaemon.setForceChangePassword((String)grpArr[i]);
						}
						
						if(!("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]) || "IUS".equals((String)grpArr[i]) || "ISG".equals((String)grpArr[i]) || "BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i])))
						{
							daemon = "4.5";
							
							eodDaemon.setDormantAdminUser((String)grpArr[i]);
							
							daemon = "4.6";
							
							eodDaemon.setRegisteredDormantAdminUser((String)grpArr[i]);
						}
						
						daemon = "5";
	
						eodDaemon.sendRPReminderMail((String)grpArr[i]);
						
						daemon = "6";			
						
						RPTransactions rpt = new RPTransactions();
						rpt.checkRPTransactions((String)grpArr[i]);
						
						daemon = "7";
						
						eodDaemon.sendScheduleTxnReminderMail((String)grpArr[i]);
						
						daemon = "8";
						
						eodDaemon.scheduleReminderStatusUpdate((String)grpArr[i]);
						
						daemon = "9";	
						
						eodDaemon.rpStatusUpdate((String)grpArr[i]);
						
						if(!("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]) || "IUS".equals((String)grpArr[i]) || "ISG".equals((String)grpArr[i])))
						{
							daemon = "10";
							
							eodDaemon.groupCustomerRiskLimitRulesStatusUpdate((String)grpArr[i]);
						}
						
						daemon = "11";
	
						eodDaemon.sendRFReminderMail((String)grpArr[i]);
						
						daemon = "12";
						
						datetime = bartDateFormat.format(currdt);
						
						daemon = "13";
						
						if(!"IUK".equals((String)grpArr[i]))
						{
							eodDaemon.deactivateUserExchangeRateAlert((String)grpArr[i]);
							
							daemon = "14";
						}
						
						try
						{
							String grpId = (String)grpArr[i];
							String codeUpdateList = EnvProperties.getPropertyValue("FER_PROGRAMCODE_CHANGE_GROUP_ID");
							if(codeUpdateList.contains("," + grpId + ","))
							{
								eodDaemon.FERProgramCodeUpdate((String)grpArr[i], "");
							}
							else
							{
								if(!("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]) || "IUS".equals((String)grpArr[i]) || "ISG".equals((String)grpArr[i]) || "BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i])))
								{
									Logger.log("\n 4336 calling FERProgramStatusUpdate : "  , "EODDaemon.java", "EODDaemon", null, Logger.INFO, (String)grpArr[i]);
									eodDaemon.FERProgramStatusUpdate((String)grpArr[i]);
								}
							}
						}
						catch (Throwable t)
						{
							Logger.log("Error in calling FERProgramStatusUpdate Daemon at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,(String)grpArr[i]);
						}	
						
						
						daemon = "15";
	
						eodDaemon.sendRORReminderMail((String)grpArr[i]);
						
						daemon = "16";
						
						eodDaemon.checkDuplicatetxnRefNo((String)grpArr[i]);
						
						daemon = "17";
						
						eodDaemon.deletePageFlowSecureData((String)grpArr[i]);
						
						daemon = "18";
						
						eodDaemon.sendREMExpiryWarningReminderMail((String)grpArr[i]);
						
						daemon = "19";
						
						eodDaemon.sendREMExpiryMail((String)grpArr[i]);
						
						daemon = "20";
						
						try 
						{
							CarApiDeamon carDeamon = new CarApiDeamon();
							carDeamon.proccessCarApiDeamon((String)grpArr[i]);
						} 
						catch(Throwable t) 
						{
							Logger.log("Error while calling CarApiDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						daemon = "21";
						
						eodDaemon.sendAgencyValidityReminderMail((String)grpArr[i]); 
						
						daemon = "22";
						
						eodDaemon.cleanUpData((String)grpArr[i]); 
						
						daemon = "23";
						
						if("BT".equals((String)grpArr[i]))
						{
							eodDaemon.deleteLastLoginUserData((String)grpArr[i]);
							daemon = "24";
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,(String)grpArr[i]);
					}
					eodDaemon.logger.append("\n\n\nEnd Time : " + datetime);
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+eodDaemon.logger.toString(), "EODDaemon.java", "EODDaemon", null, Logger.INFO,(String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "EODDaemon.java", "EODDaemon", null, Logger.INFO,(String)grpArr[i]);
				}
			}
			else
			{
				Logger.log("No active groupId found", "EODDaemon.java", "EODDaemon", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		}
		
	}
	
	public void proccessEOD() 
	{
		
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		EODDaemon eodDaemon = new EODDaemon();
		
		eodDaemon.logger.append("\nSummary --> Start time : " + datetime);
		
		//Group group = new Group();
		//ArrayList groupList = group.getActiveGroupList(args[0]);
		//if(groupList != null && groupList.size() > 0)
		//{
			//for(int i=0; i<groupList.size(); i++)
			//{
				//String[] grpArr = (String[])groupList.get(i);

		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					try
					{
						daemon = "1";
						
						eodDaemon.deactivateGroup((String)grpArr[i]);
						
						if(!"ICA".equals((String)grpArr[i]))
						{
							daemon = "2";
							
							eodDaemon.resetCustomerRiskLimits((String)grpArr[i]);
						}
						
						Logger.log("\n 4634 " + ((String)grpArr[i])  , "EODDaemon.java", "EODDaemon", null, Logger.INFO,((String)grpArr[i]));
						if("ALN".equals((String)grpArr[i]))
						{
						
							daemon = "2.2";
							Logger.log("\n 4639 Daemon : " + daemon+" for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO,((String)grpArr[i]));
							eodDaemon.resetReceiverRiskLimits((String)grpArr[i]);
							Logger.log("\n 4641 Daemon "+ daemon , "EODDaemon.java", "EODDaemon", null, Logger.INFO,((String)grpArr[i]));
						}
						Logger.log("\n 4643 Daemon " , "EODDaemon.java", "EODDaemon", null, Logger.INFO,((String)grpArr[i]));
						
						try
						{
							//CODE TO RESET THE RATE SCHEDULER CONFIG FLAG -- ADDED BY YASH
							daemon = "2.3";
							
							eodDaemon.resetRecvAgencyRateScheduleFlag((String)grpArr[i]);
							Logger.log("\n 4975 Daemon : " + daemon +" for groupId : " + ((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO,((String)grpArr[i]));
						}
						catch(Exception e)
						{
							Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL,(String)grpArr[i]);
						}
						
						daemon = "3";
						
						eodDaemon.deadTansactionBox((String)grpArr[i]);
						
						if(!("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]) || "IUS".equals((String)grpArr[i]) || "ISG".equals((String)grpArr[i])))
						{
							daemon = "4";
		
							eodDaemon.setForceChangePassword((String)grpArr[i]);
						}
						
						if(!("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]) || "IUS".equals((String)grpArr[i]) || "ISG".equals((String)grpArr[i]) || "AU".equals((String)grpArr[i])))
						{	
							daemon = "4.5";
							
							eodDaemon.setDormantAdminUser((String)grpArr[i]);
							
							daemon = "4.6";
							
							eodDaemon.setRegisteredDormantAdminUser((String)grpArr[i]);
							
						}
						
						daemon = "5";
	
						eodDaemon.sendRPReminderMail((String)grpArr[i]);
						
						daemon = "6";			
						
						RPTransactions rpt = new RPTransactions();
						rpt.checkRPTransactions((String)grpArr[i]);
						
						daemon = "7";
						
						eodDaemon.sendScheduleTxnReminderMail((String)grpArr[i]);
						
						daemon = "8";
						
						eodDaemon.scheduleReminderStatusUpdate((String)grpArr[i]);
						
						daemon = "9";	
						
						eodDaemon.rpStatusUpdate((String)grpArr[i]);	
						
						if(!("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]) || "IUS".equals((String)grpArr[i]) || "ISG".equals((String)grpArr[i])))
						{
							daemon = "10";
							
							eodDaemon.groupCustomerRiskLimitRulesStatusUpdate((String)grpArr[i]);
						}
						
						daemon = "11";
	
						eodDaemon.sendRFReminderMail((String)grpArr[i]);
						
						daemon = "12";
						
						datetime = bartDateFormat.format(currdt);
						
						if(!"IUK".equals((String)grpArr[i]))
						{
							daemon = "13";
							
							eodDaemon.deactivateUserExchangeRateAlert((String)grpArr[i]);
						}
						
						daemon = "14";
						
						try
						{
							String grpId = (String)grpArr[i];
							if(!("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]) || "IUS".equals((String)grpArr[i]) || "ISG".equals((String)grpArr[i]) || "BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i])))
							{
								String codeUpdateList = EnvProperties.getPropertyValue("FER_PROGRAMCODE_CHANGE_GROUP_ID");
								if(codeUpdateList.contains("," + grpId + ","))
								{
									eodDaemon.FERProgramCodeUpdate((String)grpArr[i], "");
								}
								else
								{
									Logger.log("\n 4535 calling FERProgramStatusUpdate : "  , "EODDaemon.java", "EODDaemon", null, Logger.INFO, (String)grpArr[i]);
									eodDaemon.FERProgramStatusUpdate((String)grpArr[i]);
								}
							}
						}
						catch (Throwable t)
						{
							Logger.log("Error in calling FERProgramStatusUpdate Daemon at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,(String)grpArr[i]);
						}	
						
						
						daemon = "15";
	
						eodDaemon.sendRORReminderMail((String)grpArr[i]);
						
						daemon = "16";
						
						eodDaemon.checkDuplicatetxnRefNo((String)grpArr[i]);
						
						daemon = "17";
						
						eodDaemon.deletePageFlowSecureData((String)grpArr[i]);
						
						daemon = "18";
						
						eodDaemon.sendREMExpiryWarningReminderMail((String)grpArr[i]);
						
						daemon = "19";
						
						eodDaemon.sendREMExpiryMail((String)grpArr[i]);
						
						if("IUK".equals((String)grpArr[i]))
						{	
							daemon = "20";
							
							try 
							{
								CarApiDeamon carDeamon = new CarApiDeamon();
								carDeamon.proccessCarApiDeamon((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling CarApiDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
						/*daemon = "21";
						
						try 
						{
							TransactionONEDAYREMINDERDaemon mailerDeamon = new TransactionONEDAYREMINDERDaemon();
							mailerDeamon.callTxnMailer((String)grpArr[i]);
						} 
						catch(Throwable t) 
						{
							Logger.log("Error while calling TransactionONEDAYREMINDERDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						daemon = "22";
						
						if("IUK".equals((String)grpArr[i]))
						{
							try 
							{
								TransactionTWODAYREMINDERDaemon mailerDeamon = new TransactionTWODAYREMINDERDaemon();
								mailerDeamon.callTxnMailer((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling TransactionTWODAYREMINDERDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
							daemon = "23";
							
							try 
							{
								TransactionFIVEDAYREMINDERDaemon mailerDeamon = new TransactionFIVEDAYREMINDERDaemon();
								mailerDeamon.callTxnMailer((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling TransactionFIVEDAYREMINDERDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}*/
						
						if("XR".equals((String)grpArr[i]))
						{
							daemon = "24";
							
							try 
							{
								ReferralBonusDeamon mailerDeamon = new ReferralBonusDeamon();
								mailerDeamon.proccessReferralBonusDeamon((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling proccessReferralBonusDeamon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}

						if ("HDFC".equals((String) grpArr[i])) {
							daemon = "25";
							try {
								OTPReconDeamon deamon = new OTPReconDeamon();
								deamon.generateOTPRecon((String) grpArr[i], null);
							} catch (Throwable t) {
								Logger.log("Error while calling OTPReconDeamon for groupId :" + ((String) grpArr[i]) + " at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String) grpArr[i]);
							}
						}
						
						if("ALN".equals((String) grpArr[i]))
						{
							daemon = "26";

							try 
							{
								DealBalanceUpdateDaemon updGroupBankDealBalanceHistDtls = new DealBalanceUpdateDaemon();
								
								updGroupBankDealBalanceHistDtls.callDealBalanceUpdateIntegration((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling DealBalanceUpdateDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}							
							
						}
						
						
						if("BT".equals((String) grpArr[i]) || "BPI".equals((String) grpArr[i]) || "SDD".equals((String) grpArr[i]) || "MBME".equals((String) grpArr[i]))
						{
							
							daemon = "27";
							try 
							{
								MoneygramGFFPDaemon moneygramGFFPDaemon = new MoneygramGFFPDaemon();
								
								moneygramGFFPDaemon.processDaemon();
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling MoneygramGFFPDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
							if("BT".equals((String) grpArr[i]))
							{
								daemon = "28";
								try 
								{
									DailyTxnReportSFTPUploadDaemon dailyTxnreportDaemon = new DailyTxnReportSFTPUploadDaemon();
									
									dailyTxnreportDaemon.processDaemon();
								} 
								catch(Throwable t) 
								{
									Logger.log("Error while calling DailyTxnReportSFTPUploadDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
								}
								
								daemon = "36";
								try 
								{
									ComplianceWhitelistDaemon compWhiteDaemon = new ComplianceWhitelistDaemon();
									
									compWhiteDaemon.processDaemon();
								} 
								catch(Throwable t) 
								{
									Logger.log("Error while calling DailyTxnReportSFTPUploadDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
								}
								
								daemon = "36-1";
								try 
								{
									DailySFTPUploadMonthTxnReportDaemon dailyTxnreportDaemon = new DailySFTPUploadMonthTxnReportDaemon();
									
									dailyTxnreportDaemon.processDaemon();
								} 
								catch(Throwable t) 
								{
									Logger.log("Error while calling DailyTxnReportSFTPUploadDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
								}
							}
							
							daemon = "37";
							
							try 
							{
								TransactionProcessReportDailyDaemon dailyTxnDaemon = new TransactionProcessReportDailyDaemon();
								
								dailyTxnDaemon.processDaemon();
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling DailyTxnReportSFTPUploadDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
						if("ALN".equals((String) grpArr[i]))
						{
							daemon = "28";
							try 
							{
								eodDaemon.senderDocExpReminderMail((String)grpArr[i]);								
								
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling DealBalanceUpdateDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							daemon = "29";
							try 
							{
								eodDaemon.agencyDocExpReminderMail((String)grpArr[i]);								
								
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling DealBalanceUpdateDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
						}
						if("ALN".equals((String) grpArr[i]))
						{
							daemon = "30";
							try 
							{
								eodDaemon.senderDocExpUpdateDaemon( (String)grpArr[i]);
								
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling updateDocExpDatesDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							daemon = "31";
							try 
							{
								eodDaemon.agencyDocExpUpdateDaemon( (String)grpArr[i]);							
								
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling agencyDocUploadDtlsDocExpDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
							daemon = "32";
							try 
							{
								//eodDaemon.agentLowBalAlertEmail( (String)grpArr[i]);							
								
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling agentLowBalAlertEmail for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							daemon = "33";
							try 
							{
								eodDaemon.agencyOwnerExpReminderMail((String)grpArr[i]);								
								
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling DealBalanceUpdateDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
							daemon = "34";

							try 
							{
								AlfaNowPayoutAgentDeamon alfPayAgntDaem = new AlfaNowPayoutAgentDeamon();
								
								alfPayAgntDaem.syncPayoutAgents((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling syncPayoutAgents for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
						}
						
						if("DTBK".equals((String) grpArr[i]) || "DTBU".equals((String) grpArr[i]) || "DTBT".equals((String) grpArr[i]))
						{
							daemon = "30";
							try 
							{
								eodDaemon.senderDocExpUpdateDaemon( (String)grpArr[i]);
								
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling updateDocExpDatesDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
						
						if("IUK".equals(((String)grpArr[i])) || "ICA".equals(((String)grpArr[i])))
						{
							try
							{
								daemon = "35";
								
								Logger.log("ProcessNEFTTransactions call start for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO, ((String)grpArr[i]));
								
								ProcessNEFTTransactions prDaemon = new ProcessNEFTTransactions();
								
								prDaemon.callProcessTransaction((String)grpArr[i]);
								   
								Logger.log("ProcessNEFTTransactions daemon call ended for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO, ((String)grpArr[i]));
							}
							catch(Throwable t)
							{
								Logger.log("Error in starting daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
						
						daemon = "36";
						try 
						{
							eodDaemon.cleanUpData( (String)grpArr[i]);
							
						} 
						catch(Throwable t) 
						{
							Logger.log("Error while calling cleanUpData for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						if("ICA".equals((String)grpArr[i]))
						{
							daemon = "37";
							
							try
							{
								Logger.log("autoPromoDeactivationDaemon call start for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO, ((String)grpArr[i]));
								
								AutoPromoDeactivationDaemon autoPromoDeactivationDaemon = new AutoPromoDeactivationDaemon();
								
								autoPromoDeactivationDaemon.callForAutoPromoDeactivationDaemons((String)grpArr[i]);
							} 
							catch (Throwable t) 
							{
								Logger.log("Error while calling callForAutoPromoDeactivationDaemons for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
						if ("AU".equals((String) grpArr[i])) {

						    daemon = "38";

						    long startTimeMillis = System.currentTimeMillis();
						    String startTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS")
						            .format(new java.util.Date(startTimeMillis));

						    Logger.log("altEmail EncryptUpdate START | groupId: " + grpArr[i] +" || startTime: " + startTime ,"EODDaemon.java","EODDaemon", null,Logger.INFO,(String) grpArr[i]);

						    try {
						        eodDaemon.encryptAndUpdateAltEmails((String) grpArr[i]);
						    }
						    catch (Throwable t) {
						    	Logger.log("Error while calling encryptAndUpdateAltEmails for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
						    }
						    finally {
						        long endTimeMillis = System.currentTimeMillis();
						        String endTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new java.util.Date(endTimeMillis));
						        Logger.log("altEmail EncryptUpdate || endTime: " + endTime ,"EODDaemon.java","EODDaemon", null,Logger.INFO,(String) grpArr[i]);
						    }
						}
						
						if("OB".equals((String)grpArr[i]))
						{
							daemon = "39";
							
							try
							{
								Logger.log("RequestMoneyDueDateReminderDaemon call start for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO, ((String)grpArr[i]));
								
								RequestMoneyDueDateReminderDaemon dueDateReminderDaemon = new RequestMoneyDueDateReminderDaemon();
								
								dueDateReminderDaemon.callDaemon((String)grpArr[i]);
							} 
							catch (Throwable t) 
							{
								Logger.log("Error while calling RequestMoneyDueDateReminderDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
							daemon = "40";
							
							try
							{
								Logger.log("RequestMoneyDueDateExpiredReminderDaemon call start for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO, ((String)grpArr[i]));
								
								RequestMoneyDueDateExpiredReminderDaemon dueDateReminderDaemon = new RequestMoneyDueDateExpiredReminderDaemon();
								
								dueDateReminderDaemon.callDaemon((String)grpArr[i]);
							} 
							catch (Throwable t) 
							{
								Logger.log("Error while calling RequestMoneyDueDateExpiredReminderDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL, (String)grpArr[i]);
					}
					eodDaemon.logger.append("\n\n\nEnd Time : " + datetime);
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+eodDaemon.logger.toString(), "EODDaemon.java", "EODDaemon", null, Logger.INFO, (String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "EODDaemon.java", "EODDaemon", null, Logger.INFO, (String)grpArr[i]);
				}
			}
			else
			{
				Logger.log("No active groupId found", "EODDaemon.java", "EODDaemon", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		}
	}
	
	//Added by Yashashree - 31st Oct 25
	public int resetRecvAgencyRateScheduleFlag(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF RESET isCallHappen flag in GrpBankRateFetchScheduleConfig *************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			//updQry = getResetCustomerRiskLimitsQueryForOracle();
		} else {
		
		
		updQry.append(" UPDATE GrpBankRateFetchScheduleConfig SET 		");
		updQry.append(" isCallHappen='N', callCount=0,								");
		updQry.append(" updatedBy = '-7',								");
		updQry.append(" updatedDate = GETDATE()					");
		updQry.append(" WHERE isActive = 'Y' 					");
		updQry.append(" AND groupId = ?		 					");
		updQry.append(" AND rateUpdationFrequency in('ONCE','TWICE')		");
		updQry.append(" AND isCallHappen='Y'					");
		
		}
		
		params.add(groupId);
		paramTypes.add(0);
		
		try		
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			Logger.log("\n 450 updQry :"+ updQry + " params: "+ params + " updateResult :"+ updateResult , "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in resetCustomerRiskLimits", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("\n 463 Number of records updated	:: " + updateResult, "EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("\n 465 Time taken by resetCustomerRiskLimits	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF RESET RECEIVER RISK LIMITS********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : RESET RECEIVER RISK LIMITS\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;

	}
}
