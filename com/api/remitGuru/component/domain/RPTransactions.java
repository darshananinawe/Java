/*
 * @(#)RPTransactions.java	16-Jul-2012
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;

//import com.api.remitGuru.component.controller.TransactionHandlerBean;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.DisbUtil2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.PromoApplicableDataObj;
import com.api.remitGuru.component.util.PromoDataObj;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

/**
*  Class Name:			RPTransactions

*  Class Description:	This class use to Book RP Transactions.

*  Methods List:         

*  Method Description:	

*  List of JSPs associated with this class:	 daemon

*  Version:				1.00, 16-Jul-2012

*  Author:				Avenues
*/

public class RPTransactions implements Serializable {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public RPTransactions(){

		repository = new SQLRepository();
	}
	
	/**
	* This method is used to get the recurring transactions which are due for current date.
	*
	*/	
	public ArrayList getRPTransactionData(String groupId)
	{
		ArrayList rpAL					= null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();

		query.append(" SELECT													");
		query.append("		a.rpId,												");//0
		query.append(" 		a.sendGroupId,										");//1
		query.append("		a.sendUserId,										");//2
		query.append("		a.sendLoginId,										");//3
		query.append("		a.sendRoleId,										");//4
		query.append("		a.sendCountryCode,									");//5
		query.append("		a.sendCurrencyCode,									");//6
		query.append("		a.recvCountryCode,									");//7
		query.append("		a.recvCurrencyCode,									");//8
		query.append("		a.sendModeCode,										");//9
		query.append("		a.programCode,										");//10
		query.append("		a.recvGroupId,										");//11
		query.append("		a.recvUserId,										");//12
		query.append("		a.recvLoginId,										");//13
		query.append("		a.recvRoleId,										");//14
		query.append("		a.recvNickName,										");//15
		query.append("		a.amount,											");//16
		query.append("		a.achAccId,											");//17
		query.append("		a.routingNumber,									");//18
		query.append("		a.accountNo,										");//19
		query.append("		a.accountType,										");//20
		query.append("		a.bankName,											");//21
		query.append("		a.accountHolder,									");//22
		query.append("		a.purpose,											");//23
		query.append("		a.personalMsg,										");//24
		query.append("		a.status,											");//25
		query.append("		b.roleName AS sendRoleName,							");//26
		query.append("		b.roleType AS sendRoleType,							");//27
		query.append("		c.roleName AS recvRoleName,							");//28
		query.append("		c.roleType AS recvRoleType,							");//29
		query.append("		d.receiveModeCode,									");//30
		query.append("		'R' accStatus,										");//31
		query.append("		'Y' isAccVerified,									");//32
		query.append("		'RPTxn' txnType,									");//33
		query.append("		'NA' groupTransactionId,							");//34
		query.append("		'' ip,												");//35
		query.append("		'' bankBranch,										");//36
		query.append("		a.promoCode,										"); //37
		query.append("		a.exchangeRate,										"); //38
		query.append("		a.groupTxnSpread,									"); //39
		query.append("		a.isGroupSpreadApplicable,							"); //40
		query.append("		a.rgTxnSpread,										"); //41
		query.append("		a.isRGSpreadApplicable,								"); //42
		query.append("		a.totalspread,										"); //43
		query.append("		a.flatPercFlag,										"); //44
		query.append("		a.fixedRate	,										"); //45
		query.append("		a.corrBankId,										"); //46
		query.append("		a.purposeDesc,										"); //47
		query.append("		a.subPurpose,										"); //48
		query.append("		a.subPurposeDesc,									"); //49
		query.append("		a.outwardTransactionFlag,							"); //50
		query.append("		a.enteredAmtCurrency,								"); //51
		query.append("		a.channelId,										"); //52
		query.append("		a.sourceOFFunds,									"); //53
		query.append("		a.enteredAmount										"); //54
		query.append(" FROM														");
		query.append("		RecurringPaymentsDetail a,							");
		query.append("		role_mst b,											");
		query.append("		role_mst c,											");
		query.append("		Receiver d											");
		query.append("	WHERE													");
		query.append("		a.sendGroupId	= ?									");
		query.append("	AND	a.recvGroupId	= d.groupId							");
		query.append("	AND a.recvUserId	= d.userId							");                    
		//query.append("	AND	a.recvLoginId	= d.loginId							");                    
		query.append("	AND a.recvRoleId	= d.roleId						    ");                 
		query.append("	AND a.recvNickName	= d.nickName						");	
		query.append("	AND a.sendRoleId	= b.roleId							");
		query.append("	AND a.recvRoleId	= c.roleId							");
		query.append("	AND	a.nextDueDate	= " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)",groupId) + "");
		query.append("	AND	a.status		= 'A'								");		
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("getRPTransactionData Query : " + query + "\nparams : " + params, "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
			rpAL = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			rpAL = null;
			Logger.log("Error in getRPTransactionData", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return rpAL;
	}
	
	
	
	public ArrayList getRPTransactionDataForRateBlock(String groupId)
	{
		ArrayList rpAL					= null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();

		query.append(" SELECT													");
		query.append("		a.rpId,												");//0
		query.append(" 		a.sendGroupId,										");//1
		query.append("		a.sendUserId,										");//2
		query.append("		a.sendLoginId,										");//3
		query.append("		a.sendRoleId,										");//4
		query.append("		a.sendCountryCode,									");//5
		query.append("		a.sendCurrencyCode,									");//6
		query.append("		a.recvCountryCode,									");//7
		query.append("		a.recvCurrencyCode,									");//8
		query.append("		a.sendModeCode,										");//9
		query.append("		a.programCode,										");//10
		query.append("		a.recvGroupId,										");//11
		query.append("		a.recvUserId,										");//12
		query.append("		a.recvLoginId,										");//13
		query.append("		a.recvRoleId,										");//14
		query.append("		a.recvNickName,										");//15
		query.append("		a.amount,											");//16
		query.append("		a.achAccId,											");//17
		query.append("		a.routingNumber,									");//18
		query.append("		a.accountNo,										");//19
		query.append("		a.accountType,										");//20
		query.append("		a.bankName,											");//21
		query.append("		a.accountHolder,									");//22
		query.append("		a.purpose,											");//23
		query.append("		a.personalMsg,										");//24
		query.append("		a.status,											");//25
		query.append("		b.roleName AS sendRoleName,							");//26
		query.append("		b.roleType AS sendRoleType,							");//27
		query.append("		c.roleName AS recvRoleName,							");//28
		query.append("		c.roleType AS recvRoleType,							");//29
		query.append("		d.receiveModeCode,									");//30
		query.append("		'R' accStatus,										");//31
		query.append("		'Y' isAccVerified,									");//32
		query.append("		'RPTxnRate' txnType,								");//33
		query.append("		'NA' groupTransactionId,							");//34
		query.append("		'' ip,												");//35
		query.append("		'' bankBranch,										");//36
		query.append("		a.promoCode,										"); //37
		query.append("		a.exchangeRate,										"); //38
		query.append("		a.groupTxnSpread,									"); //39
		query.append("		a.isGroupSpreadApplicable,							"); //40
		query.append("		a.rgTxnSpread,										"); //41
		query.append("		a.isRGSpreadApplicable,								"); //42
		query.append("		a.totalspread,										"); //43
		query.append("		a.flatPercFlag,										"); //44
		query.append("		a.fixedRate	,										"); //45
		query.append("		a.corrBankId,										"); //46
		query.append("		a.purposeDesc,										"); //47
		query.append("		a.subPurpose,										"); //48
		query.append("		a.subPurposeDesc,									"); //49
		query.append("		a.outwardTransactionFlag,							"); //50
		query.append("		a.enteredAmtCurrency,								"); //51
		query.append("		a.channelId		,									"); //52
		query.append("		a.sourceOFFunds		,								"); //53
		query.append("		a.enteredAmount										"); //54
		query.append(" FROM														");
		query.append("		RecurringPaymentsDetail a,							");
		query.append("		role_mst b,											");
		query.append("		role_mst c,											");
		query.append("		Receiver d											");
		query.append("	WHERE													");
		query.append("		a.sendGroupId	= ?									");
		query.append("	AND	a.recvGroupId	= d.groupId							");
		query.append("	AND a.recvUserId	= d.userId							");                    
		//query.append("	AND	a.recvLoginId	= d.loginId						");                    
		query.append("	AND a.recvRoleId	= d.roleId						    ");                 
		query.append("	AND a.recvNickName	= d.nickName						");	
		query.append("	AND a.sendRoleId	= b.roleId							");
		query.append("	AND a.recvRoleId	= c.roleId							");
		//query.append("	AND	a.nextDueDate	= " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),GETDATE(),121)") + "");
		query.append("	AND	a.status		= 'A'								");		
		query.append("	AND	a.rateBlockFlag	= 'Y'								");	
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("getRPTransactionData Query : " + query + "\nparams : " + params, "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
			rpAL = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			rpAL = null;
			Logger.log("Error in getRPTransactionData", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return rpAL;
	}
	
	/**
	 * This method is to check if the recurring transaction is safe to process.
	 * If yes, it will process the transaction and make entry in RPTransactions table.
	 *
	 */	
	public int checkRPTransactions(String groupId)
	{
		ArrayList rpAL					= null;
		String[] resultAL				= null;
		StringBuffer failTxn			= new StringBuffer();
		StringBuffer successTxn			= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		StringBuffer insQry				= new StringBuffer();
		String status					= "";
		String serialId					= "";
		int result						= -1;
		int failedCount					= 0;	
		long startTime					= System.currentTimeMillis();
		RGSequence rgSeq  				= new RGSequence();
		//TransactionHandlerBean thb		= new TransactionHandlerBean();
		
		Logger.log("**********************************START**********************************","RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);	

		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{
			rpAL = getRPTransactionData(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("RPTransactions.java  -->  Error in getRPTransactionData() :  getRPTransactionData()", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
		}
					
		if(rpAL != null && rpAL.size() > 0)			
		{			
			Logger.log("Total transactions to be processed	::"+ rpAL.size(),"RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);	

			for(int i=0; i<rpAL.size(); i++)
			{
				String rpTemp[]= (String [])rpAL.get(i);

				try
				{
					//resultAL = thb.bookTransaction(rpTemp);
					//resultAL = bookTransaction(rpTemp);
					resultAL = bookTransaction2(rpTemp);

					status = resultAL[1];				
					
					serialId = rgSeq.getNextRPSerialId(rpTemp[0],rpTemp[1]);

					//insert record in RPTransactions table
					insQry = new StringBuffer();			
					insQry.append(" INSERT INTO RPTransactions (	");
					insQry.append("		rpId,						");			
					insQry.append("		serialId,					");
					insQry.append("		amount,						");
					insQry.append("		bookingDate,				");
					insQry.append("		status,						");
					insQry.append("		remark,						");
					insQry.append("		rgtn	)					");
					insQry.append(" VALUES (						");
					insQry.append(" ? ,								");
					insQry.append(" ? ,								");
					insQry.append(" ? ,								");
					insQry.append(" " + currentdatetime + " ,						");
					insQry.append(" ? ,								");
					insQry.append(" ? ,								");					
					insQry.append(" ? )								");

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
				
					params.add(rpTemp[0]);//rpId
					paramTypes.add(0);
					params.add(serialId);//serial id
					paramTypes.add(0);
					params.add(rpTemp[16]);//amount
					paramTypes.add(0);				
					params.add(resultAL[1]);//status
					paramTypes.add(0);
					params.add(resultAL[2] == null ? "" :  resultAL[2]);//remark
					paramTypes.add(0);
					params.add(resultAL[0] == null ? "" : resultAL[0]);//rgtn
					paramTypes.add(0);
					
					result = repository.executeQuery(insQry, params, paramTypes, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("RPTransactions.java : Error in checkRPTransactions execute query. rpTemp[0] : " + rpTemp[0] +  "\nserialId : " +  serialId + "\nstatus : " + status, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
				}
						
				try
				{
					//update record in TxnAdditionalDtls table
					StringBuffer updateQry = new StringBuffer();			
					updateQry.append(" UPDATE TxnAdditionalDtls	");
					updateQry.append("		SET  rgtn			= ?		");
					updateQry.append(" WHERE groupId			= ?		");
					updateQry.append("		AND  rpId			= ?		");

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
				
					params.add(resultAL[0] == null ? "" : resultAL[0]);//rpId
					paramTypes.add(0);
					params.add(groupId);//groupId
					paramTypes.add(0);
					params.add(rpTemp[0]);//rgtn
					paramTypes.add(0);
					
					result = repository.executeQuery(updateQry, params, paramTypes, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("RPTransactions.java : Error in update TxnAdditionalDtls rpTemp[0] : " + rpTemp[0] +  "\nserialId : " +  serialId + "\nstatus : " + status, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
				}
				//Send Recurring Transaction Booked Mail
				if(status.equals("S"))
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId(rpTemp[1]);
					eh.setUserId(rpTemp[2]);
					eh.setRgtn(resultAL[0]);
					eh.setEventName(Constants.RP_TXN_BOOKED_MAIL);								
					eh.raiseEvent();
					
					//Send RP BOOKED SMS
					eh.setEventName(Constants.RP_TXN_BOOKED_SMS);
					eh.raiseEvent();					
					successTxn.append("\n"+rpTemp[0]+"|"+ serialId + "|" + status + "|" + resultAL[0]);
				}
				else
				{
					failedCount++;
					failTxn.append("\n"+rpTemp[0]+"|"+ serialId + "|" + status + "|" + resultAL[2]);

				}		

			}

			Logger.log("Number of transactions failed	::"+ failedCount
					+"\nNumber of transactions success	::"+ (rpAL.size() - failedCount)
					+"\n-----------------------------------------------------------------------" 
					+"\nTotal Number of transactions	::"+ rpAL.size()
					+"\nSuccessful Transactions	::"+ successTxn
					+"\nFailed Transactions	::"+ failTxn
					,"RPTransactions.java", "RPTransactions", 
					null, Logger.INFO, groupId);	
		}
		else
		{				
			Logger.log("RPTransactions.java : No records found for getRPTransactionData()", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
		}		
		
		rpAL		= null;
		resultAL	= null;
		failTxn		= null;
		successTxn	= null;
		params		= null;
		paramTypes	= null;	
		insQry		= null;
		status		= null;
		serialId	= null;
		rgSeq  		= null;
		//thb			= null;
		
		Logger.log("Time taken by the daemon		::"+(System.currentTimeMillis() - startTime)+" ms"+"\n\n**********************************END**********************************","RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);			

		return result;
	}
	
	
	public int checkRPTransactionsForRateBlock(String groupId)
	{
		ArrayList rpAL					= null;
		String[] resultAL				= null;
		StringBuffer failTxn			= new StringBuffer();
		StringBuffer successTxn			= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		StringBuffer insQry				= new StringBuffer();
		String status					= "";
		String serialId					= "";
		int result						= -1;
		int failedCount					= 0;	
		long startTime					= System.currentTimeMillis();
		RGSequence rgSeq  				= new RGSequence();
		//TransactionHandlerBean thb		= new TransactionHandlerBean();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		Logger.log("**********************************START**********************************","RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);	

		try
		{
			rpAL = getRPTransactionDataForRateBlock(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("RPTransactions.java  -->  Error in getRPTransactionDataForRateBlock() :  getRPTransactionDataForRateBlock()", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
		}
					
		if(rpAL != null && rpAL.size() > 0)			
		{			
			Logger.log("Total transactions to be processed	::"+ rpAL.size(),"RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);	

			for(int i=0; i<rpAL.size(); i++)
			{
				String rpTemp[]= (String [])rpAL.get(i);
				
				ArrayList convrateData = new ArrayList();
				ArrayList arrData = new ArrayList();
				
				String conversionRate = "", totalSpread = "", flatPerc = "", outwardFlag = "", usrExchangeRate = "", userId = "";
				boolean blockRateFlag = false;
				
				usrExchangeRate	= rpTemp[38];
				userId			= rpTemp[2];
				
				Logger.log("usrExchangeRate	:"+ usrExchangeRate+": userId :"+userId,"RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);	
				
				arrData.add(rpTemp[1]);
				arrData.add(rpTemp[5]);
				arrData.add(rpTemp[6]);
				arrData.add(rpTemp[7]);
				arrData.add(rpTemp[8]);
				arrData.add(rpTemp[9]);
				arrData.add(rpTemp[10]);
				
				convrateData = getExchangeRateData(arrData);
				
				Logger.log("convrateData	:"+ convrateData.size()+": arrData :"+arrData,"RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);	
				
				
				if(null != convrateData && convrateData.size() >0)
				{
					String temp[]= (String [])convrateData.get(0);
					
					conversionRate	= temp[0];
					totalSpread		= temp[1];
					flatPerc		= temp[2];
					outwardFlag		= temp[3];
				}

				Logger.log("started conversionRate :" + conversionRate+": totalSpread :" + totalSpread+": flatPerc :" + flatPerc+": outwardFlag :" + outwardFlag, "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
			
				if(!"".equals(conversionRate))
				{
					DecimalFormat dfExRate = new DecimalFormat("#.00###");
					
					if(outwardFlag.equalsIgnoreCase("N"))
					{
						Logger.log("inside if 1", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
						
						if(flatPerc.equalsIgnoreCase("F"))
						{
							Logger.log("inside if 2", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
							
							conversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) - Double.parseDouble("" +totalSpread));
						}
						else 
						{
							Logger.log("inside if 3", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
							
							conversionRate = String.valueOf(Double.parseDouble(""+conversionRate) - (Double.parseDouble(""+conversionRate) * Double.parseDouble(""+totalSpread)));
						}
					}
					else
					{
						Logger.log("inside else 1", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
						
						
						if(flatPerc.equalsIgnoreCase("F"))
						{
							Logger.log("inside else 2", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
							
							
							conversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) + Double.parseDouble("" +totalSpread));
						}
						else 
						{
							Logger.log("inside else 3", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
							
							
							conversionRate = String.valueOf(Double.parseDouble(""+conversionRate) + (Double.parseDouble(""+conversionRate) * Double.parseDouble(""+totalSpread)));
						}
					}
	
					if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
					{
						conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
					}
					
					Logger.log("substring conversionRate conversionRate :"+conversionRate,"RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
				}
				
				if(Double.parseDouble(conversionRate) >= Double.parseDouble(usrExchangeRate))
				{
					blockRateFlag = true;
				}
				
				Logger.log("final rate conversionRate :"+conversionRate+": blockRateFlag :"+blockRateFlag,"RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
				
				if(blockRateFlag)
				{	
					try
					{
						//resultAL = thb.bookTransaction(rpTemp);
						//resultAL = bookTransaction(rpTemp);
						resultAL = bookTransaction2(rpTemp);
	
						status = resultAL[1];				
						
						serialId = rgSeq.getNextRPSerialId(rpTemp[0],rpTemp[1]);
	
						//insert record in RPTransactions table
						insQry = new StringBuffer();			
						insQry.append(" INSERT INTO RPTransactions (	");
						insQry.append("		rpId,						");			
						insQry.append("		serialId,					");
						insQry.append("		amount,						");
						insQry.append("		bookingDate,				");
						insQry.append("		status,						");
						insQry.append("		remark,						");
						insQry.append("		rgtn	)					");
						insQry.append(" VALUES (						");
						insQry.append(" ? ,								");
						insQry.append(" ? ,								");
						insQry.append(" ? ,								");
						insQry.append(" " + currentdatetime + " ,						");
						insQry.append(" ? ,								");
						insQry.append(" ? ,								");					
						insQry.append(" ? )								");
	
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
					
						params.add(rpTemp[0]);//rpId
						paramTypes.add(0);
						params.add(serialId);//serial id
						paramTypes.add(0);
						params.add(rpTemp[16]);//amount
						paramTypes.add(0);				
						params.add(resultAL[1]);//status
						paramTypes.add(0);
						params.add(resultAL[2] == null ? "" :  resultAL[2]);//remark
						paramTypes.add(0);
						params.add(resultAL[0] == null ? "" : resultAL[0]);//rgtn
						paramTypes.add(0);
						
						result = repository.executeQuery(insQry, params, paramTypes, groupId);
					}
					catch(Throwable t)
					{
						Logger.log("RPTransactions.java : Error in checkRPTransactionsForRateBlock execute query. rpTemp[0] : " + rpTemp[0] +  "\nserialId : " +  serialId + "\nstatus : " + status, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
					}
							
					//Send Recurring Transaction Booked Mail for Rate BLOCK
					if(status.equals("S"))
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId(groupId);
						eh.setUserId(rpTemp[2]);
						eh.setRgtn(resultAL[0]);
						eh.setEventName(Constants.RATEBLOCK_TXN_BOOKED_MAIL);								
						eh.raiseEvent();
						
						//Send RP RATE BLOCK BOOKED SMS
						eh.setEventName(Constants.RATEBLOCK_TXN_BOOKED_SMS);
						eh.raiseEvent();					
						successTxn.append("\n"+rpTemp[0]+"|"+ serialId + "|" + status + "|" + resultAL[0]);
					}
					else
					{
						failedCount++;
						failTxn.append("\n"+rpTemp[0]+"|"+ serialId + "|" + status + "|" + resultAL[2]);
	
					}
					

					int updResult	= -1;
					RecurringPayments recurringPayments = new RecurringPayments();
					ArrayList<String> scheduleTxnData = new ArrayList<String>();

					if(status.equals("S"))
						scheduleTxnData.add("C");//0
					else
						scheduleTxnData.add("I");//0
					scheduleTxnData.add(groupId);//1
					scheduleTxnData.add(rpTemp[2]);//2
					scheduleTxnData.add("");//3
					scheduleTxnData.add(rpTemp[0]);//4
					
					try
					{
						updResult  = recurringPayments.updateRecurringPaymentDetails(scheduleTxnData);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in updateRecurringPaymentDetails()  ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log( "updateRecurringPaymentDetails updResult :  " + updResult, "RPTransactions.java", "RPTransactions", null, Logger.INFO,groupId);
					
				}

			}

			Logger.log("Number of transactions failed	::"+ failedCount
					+"\nNumber of transactions success	::"+ (rpAL.size() - failedCount)
					+"\n-----------------------------------------------------------------------" 
					+"\nTotal Number of transactions	::"+ rpAL.size()
					+"\nSuccessful Transactions	::"+ successTxn
					+"\nFailed Transactions	::"+ failTxn
					,"RPTransactions.java", "RPTransactions", 
					null, Logger.INFO, groupId);	
		}
		else
		{				
			Logger.log("RPTransactions.java : No records found for getRPTransactionDataForRateBlock()", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
		}		
		
		rpAL		= null;
		resultAL	= null;
		failTxn		= null;
		successTxn	= null;
		params		= null;
		paramTypes	= null;	
		insQry		= null;
		status		= null;
		serialId	= null;
		rgSeq  		= null;
		//thb			= null;
		
		Logger.log("Time taken by the daemon		::"+(System.currentTimeMillis() - startTime)+" ms"+"\n\n**********************************END**********************************","RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);			

		return result;
	}
	
	public ArrayList repeatRemittance(String groupId, String rgtn) 
	{
		ArrayList txnBankData = new ArrayList();
		ArrayList txnData = new ArrayList();

		String wireBankName = "" ,wireBankBranch = "" ,  ibtrBankName = "" , ibtrBankBranch = "" ,ibtrAccNumber = "", nickName = "" , sendMode = "" , receiver = "" , transferAmount = "" , purpose = "" , achAccId = "" , roleType = "" ,userId = "" ,loginId = "", sendRoleId = "", sendRoleName = "" ,recvRoleName = "" , sendRoleType = "" ,  routingNo = "" , achAccountNo = "" , achAccountType = "" , achAccountBankName = "" , achAccountHolder = "" , achRecordStatus = "", sendCountry = "", sendCurrency = "" , recvCountry = "" , recvCurrency = "";

		String [] resultAL	= new String [1];
		String [] temp = null;
		String [] txnDetails	= new String[46];
		
		ArrayList result = new ArrayList();
		
		TransactionReconciliation txnReconciliation = new TransactionReconciliation();
		TransactionQueries txnQueries = new TransactionQueries();
		Receiver recObj = new Receiver();
		Account account = new Account();
		//TransactionHandlerBean txnHandlerBean = new TransactionHandlerBean();

		try
		{
			txnData = txnReconciliation.getTransactionDetailsList(groupId, rgtn);// txnReconciliationCntrl
		}
		catch (Throwable t) 
		{
			Logger.log("Error in statusTrackerDtl :: getTransactionDetailsList for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
			txnData = null;
		}
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] tempTxn	= (String [])txnData.get(0);

			sendMode =  tempTxn[9] + "-" + tempTxn[91];
			purpose  =  tempTxn[114];
			transferAmount = tempTxn[11];
			nickName =	tempTxn[30];
			roleType =	tempTxn[34];
			userId	 =	tempTxn[2];
			loginId	 =	tempTxn[2];
			sendRoleId	 =	tempTxn[4];
			
			sendRoleType = tempTxn[32];
			sendRoleName = tempTxn[33];
			recvRoleName = tempTxn[35];
			
			sendCountry =  tempTxn[5];
			sendCurrency =  tempTxn[6];
			recvCountry =  tempTxn[7];
			recvCurrency =  tempTxn[8];
		
			if(sendMode.split("-")[0].equals("ACH") || sendMode.split("-")[0].equals("PAD"))
			{
				txnBankData = new ArrayList();

				try
				{
					txnBankData = txnQueries.getTransactionACHDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionDetailsList for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
					txnBankData = null;
				}

				if(txnBankData != null && txnBankData.size() > 0)
				{
					achAccId = ((String [])txnBankData.get(0))[1];

					if(achAccId != null  && !achAccId.equals(""))
					{
						txnBankData = new ArrayList();

						try
						{
							txnBankData = account.getAccountDtls(groupId , achAccId);// txnQueryCntrl
						}
						catch (Throwable t) 
						{
							Logger.log("Error in getAccountDtls for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
							txnBankData = null;
						}

						if(txnBankData != null && txnBankData.size() > 0)
						{
							routingNo = ((String [])txnBankData.get(0))[9];
							achAccountNo = ((String [])txnBankData.get(0))[10];
							achAccountType = ((String [])txnBankData.get(0))[11];
							achAccountBankName = ((String [])txnBankData.get(0))[8];
							achAccountHolder = ((String [])txnBankData.get(0))[7];
							achRecordStatus = ((String [])txnBankData.get(0))[19];
						}
					}
				}
			}
			else if(sendMode.split("-")[0].equals("WIRE"))
			{
				txnBankData = new ArrayList();

				try
				{
					txnBankData = txnQueries.getTransactionWIREDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionDetailsList for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
					txnBankData = null;
				}

				if(txnBankData != null && txnBankData.size() > 0)
				{
					wireBankName = ((String [])txnBankData.get(0))[1];
					wireBankBranch = ((String [])txnBankData.get(0))[2];
				}
			}
			else if(sendMode.split("-")[0].equals("IBTR"))
			{
				txnBankData = new ArrayList();

				try
				{
					txnBankData = txnQueries.getTransactionIBTRDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionIBTRDetails for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
					txnBankData = null;
				}

				if(txnBankData != null && txnBankData.size() > 0)
				{
					ibtrBankName = ((String [])txnBankData.get(0))[1];
					ibtrAccNumber = ((String [])txnBankData.get(0))[3];
					ibtrBankBranch = ((String [])txnBankData.get(0))[2];
				}
			}
			else if(sendMode.split("-")[0].equals("CIP"))
			{
				txnBankData = new ArrayList();

				try
				{
					txnBankData = txnQueries.getTransactionCIPDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionCIPDetails for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
					txnBankData = null;
				}

				if(txnBankData != null && txnBankData.size() > 0)
				{
					ibtrBankName = ((String [])txnBankData.get(0))[1];
					ibtrAccNumber = ((String [])txnBankData.get(0))[3];
					ibtrBankBranch = ((String [])txnBankData.get(0))[2];
				}
			}
		
			ArrayList userData = new ArrayList();
			ArrayList receiverDtls = new ArrayList();

			userData.add(groupId);
			userData.add(userId);
			userData.add(loginId);
			userData.add(nickName);

			try
			{
				receiverDtls = recObj.getReceiverOrMerchantDetails(userData);
			}
			catch(Throwable t)
			{
				receiverDtls = null;
				Logger.log("receiverAdd Error in getting Receiver details for modify receiver", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
			}

			if(receiverDtls != null && receiverDtls.size() > 0)
			{		
				temp	= (String [])receiverDtls.get(0);
				receiver =  temp[0] + "~" + temp[1] + "~" + temp[2] + "~" + temp[3] + "~" +temp[4] + "~" + temp[21]+ "~" + temp[14] + "~" + roleType + "~" +temp[12];
			}
			else
			{
				Logger.log("No Receiver Details Found ", "RPTransactions.java","RPTransactions", null, Logger.INFO, groupId);
			}

			// check receiver transferAmount

			if(!receiver.equals("") &&  (((sendMode.split("-")[0].equals("ACH") || sendMode.split("-")[0].equals("PAD")) && !achAccId.equals("") && !achAccountType.equals("") && !achAccountBankName.equals("") && !achAccountNo.equals("") && !achAccountHolder.equals("") && achRecordStatus.equals("R")) || (!sendMode.split("-")[0].equals("ACH") && !sendMode.split("-")[0].equals("PAD"))))
			{
				Logger.log("Inside if", "RPTransactions.java","RPTransactions", null, Logger.INFO, groupId);

				txnDetails[1] = (groupId == null ? "" : groupId);
				txnDetails[2] = (userId == null ? "" : userId);
				txnDetails[3] = (loginId == null ? "" : loginId);
				txnDetails[4] = (sendRoleId == null ? "" : sendRoleId);		//role id tempTxn[5]
				txnDetails[5] = (sendCountry == null ? "" : sendCountry);	//sendCountry							
				txnDetails[6] = (sendCurrency == null ? "" : sendCurrency);	//sendCurrency
				txnDetails[7] = (recvCountry == null ? "" : recvCountry);	//recvCountry							
				txnDetails[8] = (recvCurrency == null ? "" : recvCurrency);	//recvCurrency			
				
				txnDetails[9] =	(sendMode.split("-")[0] == null ? "" : sendMode.split("-")[0]);		//send mode code
				txnDetails[10]=	(sendMode.split("-")[1] == null ? "" : sendMode.split("-")[1]);		//program code						

				txnDetails[11] = (receiver.split("~")[0] == null ? "" : receiver.split("~")[0]);	//recv group id
				txnDetails[12] = (receiver.split("~")[1] == null ? "" : receiver.split("~")[1]);	//recv User id
				txnDetails[13] = (receiver.split("~")[2] == null ? "" : receiver.split("~")[2]);	//recv Login id
				txnDetails[14] = (receiver.split("~")[2] == null ? "" : receiver.split("~")[4]);	//recv Role Id
				txnDetails[15] = (receiver.split("~")[3] == null ? "" : receiver.split("~")[3]);	//recv NickName
				txnDetails[16] = (transferAmount == null ? "" : transferAmount);	//Transaction Amount 
				txnDetails[18] = (routingNo == null ? "" : routingNo);				//routing number 
				
				if(sendMode.split("-")[0].equals("ACH") || sendMode.split("-")[0].equals("PAD"))
				{	
					txnDetails[17] = (achAccId == null ? "" : achAccId);						//ach acc id	
					txnDetails[20] = (achAccountType == null ? "" : achAccountType);			//account type
					txnDetails[21] = (achAccountBankName == null ? "" : achAccountBankName);	//ach bank name 
					txnDetails[19] = (achAccountNo == null ? "" : achAccountNo)	;				//account number 
					txnDetails[22] = (achAccountHolder == null ? "" : achAccountHolder);		//acc holder name  
					txnDetails[36] = "";//bank branch
				}
				else if(sendMode.split("-")[0].equals("WIRE"))
				{
					txnDetails[21] = (wireBankName == null ? "" : wireBankName);	//bank name 
					txnDetails[36] = (wireBankBranch == null ? "" : wireBankBranch);//bank branch	
				}
				else if(sendMode.split("-")[0].equals("IBTR") || sendMode.split("-")[0].equals("CIP"))
				{
					txnDetails[21] = (ibtrBankName == null ? "" : ibtrBankName);		//bank name 
					txnDetails[19] = (ibtrAccNumber == null ? "" : ibtrAccNumber);		//account number
					txnDetails[36] = (ibtrBankBranch == null ? "" : ibtrBankBranch);	//bank branch
				}
				
				txnDetails[23] = (purpose == null ? "" : purpose);	//purpose
				txnDetails[24] = "";	// personal message
				txnDetails[25] = "";	//status
				txnDetails[26] = sendRoleName;	//role name of sender
				txnDetails[27] = sendRoleType;	//role type of sender
				txnDetails[28] = recvRoleName;//role name of receiver

				txnDetails[29] = (roleType == null ? "" : roleType);//recv role type 
				txnDetails[30] = (receiver.split("~")[5] == null ? "" : receiver.split("~")[5]);//Receive mode code 
				txnDetails[31] = (achRecordStatus == null ? "" : achRecordStatus);				//AchRecordStatus

				if(!achRecordStatus.equals(""))
					txnDetails[32] = achRecordStatus.equals("R") ? "Y" :"N";//IsAccountVerified
				else
					txnDetails[32] = "";

				txnDetails[33] = "MobileTxn";//Transaction Type
				txnDetails[34] = "NA";//Group txn id
				txnDetails[35] = "127.0.0.1";//Daemon IP Address
				//txnDetails[36] = "";//bank branch
				txnDetails[37] = "";//promoCode				
				
				txnDetails[38] = ""; //exchangeRate
				txnDetails[39] = ""; //groupTxnSpread
				txnDetails[40] = ""; //isGroupSpreadApplicable
				txnDetails[41] = ""; //rgTxnSpread
				txnDetails[42] = ""; //isRGSpreadApplicable
				txnDetails[43] = ""; //totalspread
				txnDetails[44] = ""; //flatPercFlag
				txnDetails[45] = "N"; //fixedRate			                   			                            

				try
				{
					//resultAL = txnHandlerBean.bookTransaction(txnDetails);
					resultAL = bookTransaction(txnDetails);
				}
				catch(Throwable t)
				{
					Logger.log("Error in bookTransaction()  ", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL, groupId);
					resultAL[0] = "-1";
				}
			}
			else if(receiver.equals(""))
			{
				resultAL[0] = "-2"; // receiver not found
			}
			else
			{
				Logger.log("No Txn Details Found ", "RPTransactions.java","RPTransactions", null, Logger.INFO, groupId);
			}
		}

		if(resultAL[0] != null && !resultAL[0].equals("") && !resultAL[0].equals("-1") && !resultAL[0].equals("-2"))
		 {
			result.add(resultAL[0]);	//rgtn 
			result.add(resultAL[1]);	// S 
			result.add(resultAL[2]);	//Successful
			result.add(resultAL[3]);	//Ref No 
			
			result.add(groupId);		//groupId
			result.add(sendCountry);	//sendCountry
			result.add(sendCurrency);	//sendCurrency
			result.add(recvCountry);	//recvCountry
			result.add(recvCurrency);	//recvCurrency
			result.add(sendMode);		//sendMode
			result.add(loginId);		//loginId
			result.add(transferAmount);		//transferAmount
		 }
		 else if(resultAL[0].equals("-2"))
		 {
			result.add(resultAL[0]);	//Receiver not found
		 }

		return result;
	}

	/**
	 * This main method is to start the daemon
	 *
	 */
	public static void main(String [] args)
	{
		try
		{
			SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
			java.util.Date currdt = new java.util.Date();

			String datetime = bartDateFormat.format(currdt);
			boolean isGroupIdValid = false;
			
			Logger.log("Daemon started at : " + datetime, "RPTransactions.java", "RPTransactions", null, Logger.INFO, args[0]);
			
			String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{					
					if(grpArr[i].toString().equalsIgnoreCase(args[0]))
					{
						isGroupIdValid = true;
					}
				}
			}
			if(isGroupIdValid)
			{
				RPTransactions rpt = new RPTransactions();
				rpt.checkRPTransactions(args[0]);//pass groupId
			
				datetime = bartDateFormat.format(currdt);
				
				Logger.log("Daemon stop at : " + datetime, "RPTransactions.java", "RPTransactions", null, Logger.INFO, args[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in starting RPTransactions Daemon ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, args[0]);
		}
	}
	
	//Book Transaction process from TransactionHandlerBean started
	
	/*
	* This method will set all the parameters for a transaction 
	* and calls the processTransaction method.
	* @param String array which will contain transaction data in the below mentioned format.
	* @returns String array which contains rgtn,status and remark.
	*/
	 public String[] bookTransaction(String[] txnDtls)
	 {		
		 TransactionDataObj txnDataObj = new TransactionDataObj();

		 String[] resultAL		= new String[5] ;
		 String rgtn				= null;		
		 StringBuffer txnFormat	= new StringBuffer();		
		
		 resultAL[0]				= null; //rgtn

		 Logger.log("bookTransaction :: Transaction Data-->\n"
			+"\n1-GroupId	::"+txnDtls[1]
			+"\n2-UserId	::"+txnDtls[2]
			+"\n3-LoginId	::"+txnDtls[3]
			+"\n4-RoleId	::"+txnDtls[4]
			+"\n5-Sender country code	::"+txnDtls[5]
			+"\n6-Sender currency code	::"+txnDtls[6]
			+"\n7-Receiver country code	::"+txnDtls[7]
			+"\n8-Receiver currency code	::"+txnDtls[8]				
			+"\n9-Sendmode code	::"+txnDtls[9]
			+"\n10-Program code	::"+txnDtls[10]
			+"\n11-Receiver group Id	::"+txnDtls[11]
			+"\n12-Receiver User Id	::"+txnDtls[12]
			+"\n13-Receiver Login Id::"+txnDtls[13]
			+"\n14-Receiver Role Id::"+txnDtls[14]
			+"\n15-Receiver NickName::"+txnDtls[15]
			+"\n16-Transaction Amount::"+txnDtls[16]
			+"\n17-Account Id::"+txnDtls[17]
			+"\n18-Routing number::"+txnDtls[18]
			+"\n19-account number::"+txnDtls[19]
			+"\n20-account type::"+txnDtls[20]
			+"\n21-bank name::"+txnDtls[21]
			+"\n22-account holder::"+txnDtls[22]			
			+"\n23-Txn purpose	::"+txnDtls[23]
			+"\n24-Txn personal message	::"+txnDtls[24]
			+"\n25-Status	::"+txnDtls[25]
			+"\n26-Role name of sender	::"+txnDtls[26]
			+"\n27-Role type of sender	::"+txnDtls[27]
			+"\n28-Role name of receiver	::"+txnDtls[28]
			+"\n29-Role type of receiver	::"+txnDtls[29]
			+"\n30-Receive mode code	::"+txnDtls[30]
			+"\n31-Registered Account	::"+txnDtls[31]
			+"\n32-Verified ACH Account	::"+txnDtls[32]
			+"\n33-Transaction Type	::"+txnDtls[33]
			+"\n34-Group txn id	::"+txnDtls[34]
			+"\n35-Daemon IP Address::"+txnDtls[35]
			+"\n36-Bank Branch(WIRE/CIP/IBTR)::"+txnDtls[36]
			+"\n37-PromoCode::"+txnDtls[37]
			+"\n38-exchangeRate::"+txnDtls[38]
			+"\n39-groupTxnSpread::"+txnDtls[39]
			+"\n40-isGroupSpreadApplicable::"+txnDtls[40]
			+"\n41-rgTxnSpread::"+txnDtls[41]
			+"\n42-isRGSpreadApplicable::"+txnDtls[42]
			+"\n43-totalspread::"+txnDtls[43]
			+"\n44-flatPercFlag::"+txnDtls[44]
			+"\n45-fixedRate::"+txnDtls[45], "RPTransactions.java", "RPTransactions", null, Logger.INFO, (String)txnDtls[1]);
		
		 if(txnDtls.length >= 37)
		 {											
			 if(txnDtls[9].equals("ACH") || txnDtls[9].equals("PAD"))
			 {
				 //Set ACH Account Details
				 txnDataObj.setAchAccId(txnDtls[17]);//account id
				 txnDataObj.setAchAccountHolder(txnDtls[22]);//account holder
				 txnDataObj.setAchBankName(txnDtls[21]);//bank name
				 txnDataObj.setRoutingNo(txnDtls[18]);//routing number
				 txnDataObj.setAchAccountNo(txnDtls[19]);//account number
				 txnDataObj.setAchAccountType(txnDtls[20]);//account type
				 txnDataObj.setAchRecordStatus(txnDtls[31]);//Registered Account
				 txnDataObj.setIsAccountVerified(txnDtls[32]);	//Verified ACH Account
			 }
			 else if("CIP".equals(txnDtls[9]) || "IBTR".equals(txnDtls[9]) || "WIRE".equals(txnDtls[9]))
			 {
				 txnDataObj.setSenderBankName(txnDtls[21]);
				 txnDataObj.setSenderAccountNo(txnDtls[19]);
				 txnDataObj.setSenderBankBranch(txnDtls[36]);
			 }
			 
			 //Set Sender Details
			 txnDataObj.setSendGroupId(txnDtls[1]);//group id of sender
			 txnDataObj.setSendLoginId(txnDtls[2]);//login id of sender
			 txnDataObj.setSendUserId(txnDtls[2]);//user id of sender
			 txnDataObj.setSendRoleId(txnDtls[4]);//role id of sender
			 txnDataObj.setSendRoleName(txnDtls[26]);//role name of sender
			 txnDataObj.setSendRoleType(txnDtls[27]);//role type of sender
			 
			 //Set Receiver Details
			 txnDataObj.setRecvGroupId(txnDtls[11]);//group id of receiver
			 txnDataObj.setRecvUserId(txnDtls[12]);//user id of receiver
			 txnDataObj.setRecvLoginId(txnDtls[12]);//login id of receiver
			 txnDataObj.setRecvNickName(txnDtls[15]);//nickname of receiver
			 txnDataObj.setRecvRoleId(txnDtls[14]);//role id of receiver
			 txnDataObj.setRecvRoleType(txnDtls[29]);//role type of receiver
			 
			 //Set Transaction Details
			 txnDataObj.setIpAddress(txnDtls[35]);//Daemon IP Address
			 txnDataObj.setWebName(EnvProperties.getValue("WEB_NAME"));//Server Name
			 
			 txnDataObj.setTxnType(txnDtls[33]);//Transaction Type
			 txnDataObj.setSendCountryCode(txnDtls[5]);//sender country code
			 txnDataObj.setSendCurrencyCode(txnDtls[6]);//sender currency code
			 txnDataObj.setRecvCountryCode(txnDtls[7]);//receiver country code
			 txnDataObj.setRecvCurrencyCode(txnDtls[8]);//receiver currency code
			 txnDataObj.setTransactionAmount(txnDtls[16]);//txn amount
			 txnDataObj.setEnteredAmount(txnDtls[16]);//txn amount
			 txnDataObj.setConvSendAmount(txnDtls[16]);//txn amount

			 if(txnDataObj.getTransactionAmount() == null)
				 txnDataObj.setTransactionAmount("0");

			 txnDataObj.setSendModeCode(txnDtls[9]);//sendmode code

			 txnDataObj.setTransactionPurpose(txnDtls[23]);//txn purpose
			 txnDataObj.setTransactionPersonalMessage(txnDtls[24]);//txn personal message

			 txnDataObj.setReceiveModeCode(txnDtls[30]);//receive mode code

			 txnDataObj.setGroupTransactionId(txnDtls[34]);//group txn id
			 txnDataObj.setProgramCode(txnDtls[10]);//program code
			 
			 txnDataObj.setPromoCode(txnDtls[37]);//promoCode
			
			 if(("Y").equals(txnDtls[45]))//fixedRate flag
			 {
				 txnDataObj.setFixConversionRateDefine(true);
				 txnDataObj.setFixConversionRate(txnDtls[38]);				 
				 txnDataObj.setFixCurrRateFlatPercFlag(txnDtls[44]);
				 txnDataObj.setFixGroupTxnSpread(txnDtls[39]);
				 txnDataObj.setFixIsGroupSpreadApplicable(txnDtls[40]);
				 txnDataObj.setFixIsMerchSpreadApplicable("N");
				 txnDataObj.setFixIsRGSpreadApplicable(txnDtls[42]);
				 txnDataObj.setFixMerchTxnSpread("0");
				 txnDataObj.setFixRgTxnSpread(txnDtls[41]);
				 txnDataObj.setFixTotalSpread(txnDtls[43]);
				 txnDataObj.setFixTxnSpread1("0");
				 txnDataObj.setFixTxnSpread2("0");
			 }
			 else
			 {
				 txnDataObj.setFixConversionRateDefine(false);
			 }
				 
			 boolean isRiskLimitCompatible = false;
										
			 try
			 {
				 getTransactionData(txnDataObj);	
				 isRiskLimitCompatible = txnDataObj.isRiskLimitCompatible();			
			 }
			 catch(Throwable t)
			 {
				 resultAL[1] = "F";
				 resultAL[2] = "000|Error in bookTransaction :: getTransactionData()|null";
				 Logger.log("bookTransaction  -->  Error in getTransactionData()", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, (String)txnDtls[1]);
			 }

			 Logger.log("bookTransaction  -->  Login ID : "  + txnDtls[3] + "\n" + "isRiskLimitCompatible : " + isRiskLimitCompatible + "\n" + "txnDataObj.isFeeDefine() : " + txnDataObj.isFeeDefine() + "\n" + "txnDataObj.isCurrencyRateDefine() : " + txnDataObj.isCurrencyRateDefine() + "\n" + "txnDataObj.isServiceChargeDefine() : " + txnDataObj.isServiceChargeDefine() + "\n" + "txnDataObj.getTxnErrCode() : " + txnDataObj.getTxnErrCode() + "\n" + "txnDataObj.getTxnErrMsg() : " + txnDataObj.getTxnErrMsg(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, (String)txnDtls[1]);

			 if(isRiskLimitCompatible)
			 {
				 if(txnDataObj.isFeeDefine() && txnDataObj.isCurrencyRateDefine() && txnDataObj.isServiceChargeDefine() && (txnDataObj.getTxnErrCode() == null || txnDataObj.getTxnErrCode().equals("")))
				 {		
					 try{
						 processTransaction(txnDataObj);
					 }
					 catch(Throwable t)
					 {
						 Logger.log("bookTransaction  --> Error in processing the transaction!", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, (String)txnDtls[1]);
					 }
					 
					 rgtn = txnDataObj.getRgtn();
					 
					 if(rgtn != null && !rgtn.equals("0"))
					 {
						 resultAL[0] = rgtn;
						 resultAL[1] = "S";
						 resultAL[2] = "Successful";
						 resultAL[3] = txnDataObj.getTxnRefNumber()!=null ? txnDataObj.getTxnRefNumber() : "";
					 }
					 else
					 {
						 resultAL[1] = "F";					
						 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
								 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
								 + txnDataObj.getTxnErrParam().toString();
					 }
				 }
				 else
				 {
					 resultAL[1] = "F";			
					 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
							 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
							 + txnDataObj.getTxnErrParam().toString();
				 }
			 }
			 else
			 {
				 resultAL[1] = "F";		
				 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
						 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
						 + txnDataObj.getTxnErrParam().toString();
			 }		
			
			 Logger.log("bookTransaction  --> : rgtn : " + resultAL[0] + " resultAL[1] : " + resultAL[1] + " resultAL[2] : " + resultAL[2] + " resultAL[3] : " + resultAL[3], "RPTransactions.java", "RPTransactions", null, Logger.INFO, (String)txnDtls[1]);			 
		 }
		 else
		 {
			 Logger.log("bookTransaction  --> Length of array passed is not 37 : Data Not Sent in specified format." , "RPTransactions.java", "RPTransactions", null, Logger.INFO, (String)txnDtls[1]);
		 }

		 return resultAL;		
	 }
			
	 public String[] bookTransaction2(String[] txnDtls)
	 {		
		 TransactionDataObj txnDataObj = new TransactionDataObj();

		 String[] resultAL		= new String[5] ;
		 String rgtn				= null;		
		 String preRgtn = "";
		 StringBuffer txnFormat	= new StringBuffer();		
		
		 resultAL[0]				= null; //rgtn

		 Logger.log("bookTransaction :: Transaction Data-->\n"
			+"\n1-GroupId	::"+txnDtls[1]
			+"\n2-UserId	::"+txnDtls[2]
			+"\n3-LoginId	::"+txnDtls[3]
			+"\n4-RoleId	::"+txnDtls[4]
			+"\n5-Sender country code	::"+txnDtls[5]
			+"\n6-Sender currency code	::"+txnDtls[6]
			+"\n7-Receiver country code	::"+txnDtls[7]
			+"\n8-Receiver currency code	::"+txnDtls[8]				
			+"\n9-Sendmode code	::"+txnDtls[9]
			+"\n10-Program code	::"+txnDtls[10]
			+"\n11-Receiver group Id	::"+txnDtls[11]
			+"\n12-Receiver User Id	::"+txnDtls[12]
			+"\n13-Receiver Login Id::"+txnDtls[13]
			+"\n14-Receiver Role Id::"+txnDtls[14]
			+"\n15-Receiver NickName::"+txnDtls[15]
			+"\n16-Transaction Amount::"+txnDtls[16]
			+"\n17-Account Id::"+txnDtls[17]
			+"\n18-Routing number::"+txnDtls[18]
			+"\n19-account number::"+txnDtls[19]
			+"\n20-account type::"+txnDtls[20]
			+"\n21-bank name::"+txnDtls[21]
			+"\n22-account holder::"+txnDtls[22]			
			+"\n23-Txn purpose	::"+txnDtls[23]
			+"\n24-Txn personal message	::"+txnDtls[24]
			+"\n25-Status	::"+txnDtls[25]
			+"\n26-Role name of sender	::"+txnDtls[26]
			+"\n27-Role type of sender	::"+txnDtls[27]
			+"\n28-Role name of receiver	::"+txnDtls[28]
			+"\n29-Role type of receiver	::"+txnDtls[29]
			+"\n30-Receive mode code	::"+txnDtls[30]
			+"\n31-Registered Account	::"+txnDtls[31]
			+"\n32-Verified ACH Account	::"+txnDtls[32]
			+"\n33-Transaction Type	::"+txnDtls[33]
			+"\n34-Group txn id	::"+txnDtls[34]
			+"\n35-Daemon IP Address::"+txnDtls[35]
			+"\n36-Bank Branch(WIRE/CIP/IBTR)::"+txnDtls[36]
			+"\n37-PromoCode::"+txnDtls[37]
			+"\n38-exchangeRate::"+txnDtls[38]
			+"\n39-groupTxnSpread::"+txnDtls[39]
			+"\n40-isGroupSpreadApplicable::"+txnDtls[40]
			+"\n41-rgTxnSpread::"+txnDtls[41]
			+"\n42-isRGSpreadApplicable::"+txnDtls[42]
			+"\n43-totalspread::"+txnDtls[43]
			+"\n44-flatPercFlag::"+txnDtls[44]
			+"\n45-fixedRate::"+txnDtls[45], "RPTransactions.java", "RPTransactions", null, Logger.INFO, (String)txnDtls[1]);
		
		/* TransactionRequestDTO  txnReqDto  = new TransactionRequestDTO();
		 
		 //paramter set for txnReqDto object
		 txnReqDto.setUserId(txnDtls[2]);
		 txnReqDto.setSendCountryCode(txnDtls[5]);
		 txnReqDto.setSendCurrencyCode(txnDtls[6]);
		 txnReqDto.setRecvCountryCode(txnDtls[7]);
		 txnReqDto.setRecvCurrencyCode(txnDtls[8]);
		 txnReqDto.setRecvModeCode(txnDtls[30]);
		 txnReqDto.setRecvNickName(txnDtls[15]);
		 txnReqDto.setPromoCode(txnDtls[37]);
		 txnReqDto.setAmount(txnDtls[16]);
		 txnReqDto.setSendModeCode(txnDtls[9]);
		 txnReqDto.setProgramCode(txnDtls[10]);
		 //txnReqDto.setEnteredAmtCurrency("INR");
		 txnReqDto.setPaymentMode1("");
		 txnReqDto.setPaymentMode2("");
		 txnReqDto.setTxnPurposeId(txnDtls[23]);
		 txnReqDto.setTxnPurposeDesc(txnDtls[47]);
		 txnReqDto.setPersonalMessage(txnDtls[24]);
		 txnReqDto.setAchAccId(txnDtls[17]);
		 txnReqDto.setOutwardFlag(txnDtls[50]);
		 txnReqDto.setCorrBankId(txnDtls[46]);*/
		 
		 
		 if(txnDtls.length >= 37)
		 {											
			 if(txnDtls[9].equals("ACH") || txnDtls[9].equals("PAD"))
			 {
				 //Set ACH Account Details
				 txnDataObj.setAchAccId(txnDtls[17]);//account id
				 txnDataObj.setAchAccountHolder(txnDtls[22]);//account holder
				 txnDataObj.setAchBankName(txnDtls[21]);//bank name
				 txnDataObj.setRoutingNo(txnDtls[18]);//routing number
				 txnDataObj.setAchAccountNo(txnDtls[19]);//account number
				 txnDataObj.setAchAccountType(txnDtls[20]);//account type
				 txnDataObj.setAchRecordStatus(txnDtls[31]);//Registered Account
				 txnDataObj.setIsAccountVerified(txnDtls[32]);	//Verified ACH Account
			 }
			 else if("CIP".equals(txnDtls[9]) || "IBTR".equals(txnDtls[9]) || "WIRE".equals(txnDtls[9]))
			 {
				 txnDataObj.setSenderBankName(txnDtls[21]);
				 txnDataObj.setSenderAccountNo(txnDtls[19]);
				 txnDataObj.setSenderBankBranch(txnDtls[36]);
				 txnDataObj.setSendAccId(txnDtls[36]);
				 txnDataObj.setTraceNo("");;
				 txnDataObj.setSwiftCode("");
				 txnDataObj.setBsbCode("");
				 txnDataObj.setSenderAccountHolder(txnDtls[22]);
			 }
			 
			 //Set Sender Details
			 txnDataObj.setSendGroupId(txnDtls[1]);//group id of sender
			 txnDataObj.setSendLoginId(txnDtls[2]);//login id of sender
			 txnDataObj.setSendUserId(txnDtls[2]);//user id of sender
			 txnDataObj.setSendRoleId(txnDtls[4]);//role id of sender
			 txnDataObj.setSendRoleName(txnDtls[26]);//role name of sender
			 txnDataObj.setSendRoleType(txnDtls[27]);//role type of sender
			 
			 //Set Receiver Details
			 txnDataObj.setRecvGroupId(txnDtls[11]);//group id of receiver
			 txnDataObj.setRecvUserId(txnDtls[12]);//user id of receiver
			 txnDataObj.setRecvLoginId(txnDtls[12]);//login id of receiver
			 txnDataObj.setRecvNickName(txnDtls[15]);//nickname of receiver
			 txnDataObj.setRecvRoleId(txnDtls[14]);//role id of receiver
			 txnDataObj.setRecvRoleType(txnDtls[29]);//role type of receiver
			 
			//Calculate expected delivery date

			ArrayList countryInfo = new ArrayList();
			Country country = new Country();
			
			try
			{
				countryInfo = country.getCountryDetails(txnDataObj.getSendCountryCode(),txnDataObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "RPTransactions.jsp", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
			}
			
			if(countryInfo != null && countryInfo.size() > 0)
			{
				String [] temp	= (String [])countryInfo.get(0);			 
				String timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
				
				CurrentThreadRequest.set(attributes -> { 
					attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz);
				});
				
				Logger.log("Debug100 timeZone_tz : " + timeZone_tz + " expDelDateReqDto.getSendCountryCode()  : " + txnDataObj.getSendCountryCode(), "RPTransactions.jsp", "RPTransactions", null , Logger.INFO,  txnDataObj.getSendGroupId());
			}
			
			Map<String, String> userData = new HashMap<>();
			Map<String, String> expDeliveryDate = null;
			
			txnDataObj.setSendCountryCode(txnDtls[5]);//sender country code
			txnDataObj.setSendCurrencyCode(txnDtls[6]);//sender currency code
			 
			txnDataObj.setRecvCountryCode(txnDtls[7]);//receiver country code
			txnDataObj.setRecvCurrencyCode(txnDtls[8]);//receiver currency code
			 
			txnDataObj.setSendModeCode(txnDtls[9]);//sendmode code
			txnDataObj.setProgramCode(txnDtls[10]);//program code
			 
			txnDataObj.setReceiveModeCode(txnDtls[30]);//receive mode code

			userData.put("groupId", txnDtls[1]);
			userData.put("sendCountryCode", txnDtls[5]);
			userData.put("sendCurrencyCode", txnDtls[6]);
			userData.put("recvCountryCode",txnDtls[7]);
			userData.put("bookingDate", "");
			userData.put("sendModeCode", txnDtls[9]);
			userData.put("programCode", txnDtls[10]);
			userData.put("cutOffTime", "");
			userData.put("accountVerified", txnDataObj.getIsAccountVerified() == null ? "" : txnDataObj.getIsAccountVerified());

			try
			{
				expDeliveryDate = getExpDeliveryDate(userData);
				txnDataObj.setExpDeliveryDate(expDeliveryDate.get("txnExpDeliveryDate"));
				
				if("IUK".equals(txnDataObj.getSendGroupId()))
					txnDataObj.setExpDeliveryDateTZ(RGUtil.getStringFomattedDate("yyyy-MM-dd HH:mm:ss:sss" , expDeliveryDate.get("txnExpDeliveryDate_tz"),"dd/MM/yyyy, HH:mm"));
				else
					txnDataObj.setExpDeliveryDateTZ(RGUtil.getStringFomattedDate("yyyy-MM-dd HH:mm:ss:sss" , expDeliveryDate.get("txnExpDeliveryDate_tz"),"yyyy-MM-dd HH:mm a"));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getExpDeliveryDate calling : " + txnDtls[1] + " - " + txnDtls[2], "RPTransactions.jsp", "RPTransactions", t, Logger.CRITICAL,  txnDtls[1]);
			}		
			//Calculate expected delivery date
			 
			txnDataObj.setEntityId(EnvProperties.getPropertyValue("AGENCYID_"+txnDtls[1]));
			txnDataObj.setBranchId(EnvProperties.getPropertyValue("BRANCHID_"+txnDtls[1]) == null ? "0" : EnvProperties.getPropertyValue("BRANCHID_"+txnDtls[1]));
			txnDataObj.setAgentId(EnvProperties.getPropertyValue("AGENTID_"+txnDtls[1]) == null ? "0" : EnvProperties.getPropertyValue("AGENTID_"+txnDtls[1]));
			 //need to get via login or prop file
			 /*if("IUK".equals(txnDtls[1]))
			 {
				txnDataObj.setEntityId("3");
				txnDataObj.setBranchId("0");
				txnDataObj.setAgentId("0");
			 }
			 else if("ICA".equals(txnDtls[1]))
			 {
				txnDataObj.setEntityId("1004");
				txnDataObj.setBranchId("0");
				txnDataObj.setAgentId("0");
			 }*/
				
			 txnDataObj.setChannelId(txnDtls[52]);
			 
			 //Set Transaction Details
			 txnDataObj.setIpAddress(txnDtls[35]);//Daemon IP Address
			 txnDataObj.setWebName(EnvProperties.getValue("WEB_NAME"));//Server Name
			 
			 txnDataObj.setTxnType(txnDtls[33]);//Transaction Type
			 
			ArrayList ipResult = new ArrayList();
			try
			{
				ArrayList frmData = new ArrayList();
				frmData.add(txnDtls[1]);
				frmData.add(txnDtls[2]);
				frmData.add(txnDtls[2]);
				frmData.add(txnDtls[35]);
				frmData.add("");//need to send loginUlid
				
				//RGUserController rgUsrCntrl = new RGUserController();
				
				RGUser rgUser = new RGUser();
				
				ipResult = rgUser.getUserLoginTechnicalDetails(frmData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling ", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL, txnDtls[1]);
			}
			
			Logger.log("ipResult :"+ipResult+":", "RPTransactions.java","RPTransactions", null, Logger.INFO, txnDtls[1]);
			if(null != ipResult && ipResult.size() >0) {
				txnDataObj.setUserIPData(ipResult);
			}
			
			Logger.log("UserIPData :"+txnDataObj.getUserIPData()+":", "RPTransactions.java","RPTransactions", null, Logger.INFO, txnDtls[1]);
			 
			 txnDataObj.setSendCountryCode(txnDtls[5]);//sender country code
			 txnDataObj.setSendCurrencyCode(txnDtls[6]);//sender currency code
			 
			 txnDataObj.setRecvCountryCode(txnDtls[7]);//receiver country code
			 txnDataObj.setRecvCurrencyCode(txnDtls[8]);//receiver currency code
			 
			 txnDataObj.setSendModeCode(txnDtls[9]);//sendmode code
			 txnDataObj.setProgramCode(txnDtls[10]);//program code
			 
			 txnDataObj.setReceiveModeCode(txnDtls[30]);//receive mode code
			 
			 txnDataObj.setLimitCountryCode(txnDtls[5]);
			 txnDataObj.setLimitCurrencyCode(txnDtls[6]);
				
			 //GroupController grpCntrl 	= new GroupController();
			 
			 Group group = new Group();
			 ArrayList groupServiceData = new ArrayList<>();
			
			 try
			 {
				groupServiceData = group.getGroupServiceList(txnDtls[1]);
			 }
			 catch(Throwable t)
			 {	
				Logger.log( "4003 Error in getGroupServiceList()  ", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL,txnDtls[1]);
			 }
			
			 int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0,exRateRoundingOption = 0, sendAmtDecimals = 0, roundingOption = 0; 
			 String dealBookingFlag = "N";
					
			 if(groupServiceData != null && groupServiceData.size() > 0)
			 {
				String[] temp = (String[])groupServiceData.get(0);
				
				exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "2" : temp[26]);
				destAmtDecimals		 = Integer.parseInt(temp[27] == null ? "0" : temp[27]);
				roundingOption 		 = Integer.parseInt(temp[8] == null ? "0" : temp[8]);
				sendAmtRoundingOption= Integer.parseInt(temp[28] == null ? "0" : temp[28]);
				sendAmtDecimals		 = Integer.parseInt(temp[29] == null ? "0" : temp[29]);
				exRateRoundingOption= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
				dealBookingFlag		 = (temp[20] == null ? "N" : temp[20]);
			 }
				
			 txnDataObj.setDecimalValue(exchnageRateDecimals);
			 txnDataObj.setDestAmtDecimals(destAmtDecimals);
			 txnDataObj.setSendAmtRoundingOption(sendAmtRoundingOption);
			 txnDataObj.setSendAmtDecimals(sendAmtDecimals);
			 txnDataObj.setRoundingOption(roundingOption);
			 txnDataObj.setExRateRoundingOption(exRateRoundingOption);
			 txnDataObj.setExchnageRateDecimals(exchnageRateDecimals);
			
			 txnDataObj.setCorrBankId(txnDtls[46]);

			 txnDataObj.setTransactionPurpose(txnDtls[23]);//txn purpose
			 txnDataObj.setTransactionPurposeDesc(txnDtls[47]);
			 txnDataObj.setTransactionSubPurpose(txnDtls[48]);
			 txnDataObj.setTransactionSubPurposeDesc(txnDtls[49]);
			 txnDataObj.setSourceOfFund(txnDtls[53]);
				
			 txnDataObj.setTransactionPersonalMessage(txnDtls[24]);//txn personal message
			 
			 //Promo related activity to be done
			 if(null != txnDtls[37] && !"".equals(txnDtls[37])) {
				txnDataObj.setPromoCode(txnDtls[37]);
			 }
 
			 txnDataObj.setTransactionAmount(txnDtls[16]);//txn amount
			 txnDataObj.setConvSendAmount(txnDtls[16]);//txn amount
			 txnDataObj.setEnteredAmount(txnDtls[16]);//txn amount
			 
			 if(txnDataObj.getTransactionAmount() == null)
				 txnDataObj.setTransactionAmount("0");
			 
 			if(txnDataObj.getSendCurrencyCode().equals(txnDataObj.getSendCurrencyCode()))
			{
				txnDataObj.setTransactionAmount(txnDtls[16]);
			}
			else
			{
				GroupCurrencyRate grpCurrRate = new GroupCurrencyRate();
					
				String  sendAmount = grpCurrRate.reverseCalculationData(txnDataObj, txnDtls[16]);
					
				txnDataObj.setTransactionAmount(sendAmount);	///////////////////////////////////////////////////////////////////
			}
				
			// reverse calculation end
				
			/*if(txnDataObj.getRecvCurrencyCode().equalsIgnoreCase(txnDtls[51]))
			{
				txnDataObj.setFixedAmountFlag("FDA");
			}*/
			 
			 
			/* if(!"".equals(txnReqDto.getLoyaltyPoints()))
			 {
				txnDataObj.setTxnRedeemLoyaltyPoints("");
			 }*/
			
			 // get promo details
			
			boolean promoApplicableFlag = true;
			int txnCount = 0;
			String recvBankPromo = "",recvBankPromo20 ="",recvBankName = "", recvAcctype ="";
			
			String recvRoleId = "", recvMicr = "",recvRoleType = "", recvGroupId = "",recvUserId = "", recvLoginId = "";
			
			ArrayList recvDtl = new ArrayList();
			try
			{
				//ReceiverController recvCntrl = new ReceiverController();
				
				Receiver recv = new Receiver();
				ArrayList recvData = new ArrayList();
				
				recvData.add(txnDataObj.getSendGroupId());
				recvData.add(txnDataObj.getSendUserId());
				recvData.add(txnDataObj.getSendLoginId());
				recvData.add(txnDataObj.getRecvNickName());

				//recvDtl = recvCntrl.getReceiverDetails(recvData);
				recvDtl = recv.getReceiverOrMerchantDetails(recvData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getReceiverDetails", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, (String)txnDtls[1]);
			}
			
			try
			{ 
				TransactionQueriesController txnQrlCnt = new TransactionQueriesController();

				//txnCount = txnQrlCnt.getTxnCountForPromo(exRateReqDto.getUserId(), exRateReqDto.getSendCountryCode(),exRateReqDto.getSendCurrencyCode(),exRateReqDto.getRecvCountryCode(), exRateReqDto.getRecvCurrencyCode(), exRateReqDto.getGroupId());
				txnCount = txnQrlCnt.getTransactionCount(txnDataObj.getSendGroupId(),txnDataObj.getSendUserId());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getTxnCountForPromo", "API_Transactions.java", "Transactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
			}
			
			Logger.log(" getTxnCountForPromo txnCount :" +txnCount, "API_Transactions.java", "Transactions", null, Logger.INFO, txnDataObj.getSendGroupId());
			
			String promoConfig = EnvProperties.getPropertyValue("SAME_BANK_PROMO") == null ? "" : EnvProperties.getPropertyValue("SAME_BANK_PROMO");

			try {
				if (!promoConfig.isEmpty()) 
				{
					if (promoConfig.contains("~")) 
					{
						String[] temp = promoConfig.split("~");
						recvBankPromo = temp[0]; // ICICI10
						recvBankPromo20 = temp[1]; // ICICI20
					}
				}
			} 
			catch (Throwable t) {
				Logger.log("Error while calling promoConfig", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
			}
			
			if(null != recvDtl && recvDtl.size() > 0)
			{
				String rTemp[] = (String [])recvDtl.get(0);
				recvMicr = rTemp[25] == null ? "" : rTemp[25];
				recvBankName = rTemp[26] == null ? "" : rTemp[26];
				recvAcctype = rTemp[24] == null ? "" : rTemp[24];
				String sameBankCode = EnvProperties.getPropertyValue("SAME_BANK_CODE") == null ? "" : EnvProperties.getPropertyValue("SAME_BANK_CODE");
				if(recvMicr.indexOf(sameBankCode) > -1)
				{
					Logger.log("txnCount : " +txnCount +" recvBankPromo : "+ recvBankPromo +"recvBankPromo20 : "+ recvBankPromo20, "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
				    if (txnCount >= 1)
				    {
				    	Logger.log(" inside if of recvMicr txnCount : " +txnCount +"recvBankPromo : "+ recvBankPromo +"recvBankPromo20 : "+ recvBankPromo20, "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
					
					txnDataObj.setPrefRateApplicable(true);
					txnDataObj.setPrefRatePromoCode(recvBankPromo20);
				    }
				    else 
				    {
				    	txnDataObj.setPrefRateApplicable(true);
				    	txnDataObj.setPrefRatePromoCode(recvBankPromo);
				    }
				}
			}
			else if("NEWRECV_SB".equals(txnDataObj.getRecvNickName()))
			{
				recvBankName = EnvProperties.getPropertyValue("SAME_BANK_NAME") == null ? "" : EnvProperties.getPropertyValue("SAME_BANK_NAME");
				Logger.log("txnCount : " +txnCount +"recvBankPromo : "+ recvBankPromo +"recvBankPromo20 : "+ recvBankPromo20, "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
				if (txnCount >= 1) 
			    {
			    	Logger.log(" inside if of NEWRECV_SB txnCount : " +txnCount +"recvBankPromo : "+ recvBankPromo +"recvBankPromo20 : "+ recvBankPromo20, "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
			    	
			    	txnDataObj.setPrefRateApplicable(true);
			        txnDataObj.setPrefRatePromoCode(recvBankPromo20);
			    }
			    else 
			    {
			    	txnDataObj.setPrefRateApplicable(true);
			    	txnDataObj.setPrefRatePromoCode(recvBankPromo);
			    }
			}
		
			String promoCodes = "";
			if(null != txnDtls[37] && !"".equals(txnDtls[37]))
			{
				promoCodes = "~"+txnDtls[37]+"~";
			}
			
			if(!"".equals(recvBankPromo) && !"".equals(recvBankPromo20))
			{
				if(txnCount >=1) 
				{
					if("".equals(promoCodes))
					{
						promoCodes = "~" + recvBankPromo20 + "~";
					}
					else
					{
						promoCodes = promoCodes + recvBankPromo20 + "~";
					}	
				}
				else 
				{
					if("".equals(promoCodes))
					{
						promoCodes = "~" + recvBankPromo + "~";
					}
					else
					{
						promoCodes = promoCodes + recvBankPromo + "~";
					}
				}
				
			}

			Logger.log("promoCodes : "+promoCodes+":", "RPTransactions.java","RPTransactions", null, Logger.INFO, (String)txnDtls[1]);
			
			if(null != txnDataObj.getPromoCode() && !"".equals(txnDataObj.getPromoCode()))
			{	
				PromoCode promo = new PromoCode();
				
				ArrayList prmData =new ArrayList<>();
				prmData.add(txnDataObj.getSendGroupId());
				prmData.add(txnDataObj.getPromoCode());
				
				ArrayList promoMapData =new ArrayList<>();
				try
				{
					promoMapData  = promo.getPromoMultiMapData(prmData);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getPromoMultiMapData()", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
				}
				
				Logger.log(" promoMapData :"+promoMapData, "RPTransactions.java","RPTransactions", null, Logger.INFO,txnDataObj.getSendGroupId());
		
				if (null != promoMapData && promoMapData.size() > 0)
				{
					for(int x = 0; x < promoMapData.size(); x++) // loop for row
					{
						String [] temp1 = (String [])promoMapData.get(x);
					
						promoCodes = promoCodes + temp1[0] + "~";
					}
				}
			}

			if(!"".equals(promoCodes))
			{	
				promoApplicableFlag = false;
				
				ArrayList promoInternalData = new ArrayList<>();
			
				promoInternalData.add(txnDtls[1]);//groupId 0
				promoInternalData.add(txnDtls[2]);//userId  1
				promoInternalData.add(txnDtls[5]);//sendCountryCode 2
				promoInternalData.add(txnDtls[6]);//sendCurrencyCode 3
				promoInternalData.add(txnDtls[7]);//recvCountryCode 4
				promoInternalData.add(txnDtls[8]);//recvCurrencyCode 5
				promoInternalData.add(txnDtls[9]);//sendModeCode 6
				promoInternalData.add(txnDtls[10]);//programCOde 7
				promoInternalData.add(promoCodes);//promoCOdes 8
				promoInternalData.add(recvBankName);//recvbankName 9
				promoInternalData.add(txnDtls[52]);//channelId 10
				promoInternalData.add(txnDtls[16]);//amount 11
				
				try
				{
					promoApplicableFlag = getPromoEligibilityDetails(promoInternalData, txnDataObj);
				}
				catch(Throwable t)
				{	
					Logger.log("4003 Error in promoDetails", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL,txnDataObj.getSendGroupId());
				}
				
				Logger.log("promoApplicableFlag : "+promoApplicableFlag+":", "RPTransactions.java","RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
			}

			try
			{
				//to have flag to decide inward/outward flag
				/*if("FDA".equals(txnDataObj.getProgramCode()))
				{
					//if outward
					if(("Y").equals(txnDataObj.getOutwardFlag()))
					{
						txnCntrl.getFixDestAmtTransactionData_Outward();
					}
					else
					{	
						//If inward
						txnCntrl.getFixDestAmtTransactionData(); 
					}
				}
				else
				{
					
					if(("Y").equals(txnDataObj.getOutwardFlag()))
					{
						txnCntrl.getTransactionData_Outward();
					}
					else
					{	
						//If inward
						getTransactionData(); 
					}
					
					//txnCntrl.getTransactionData();
				}*/
				
				txnDataObj = getTransactionData(txnDataObj);
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in getTransactionData", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL, (String)txnDtls[1]);
			}

			Logger.log("Transaction Object value after calling get Txn data :"+txnDataObj.toString()+":", "RPTransactions.java","RPTransactions", null, Logger.INFO,  (String)txnDtls[1]);
			
			// for reverse calculation we have to set send and receive amount.
			BigDecimal finalSendAmt,feeBenefit,benefit,amountPayable; 
			String promoValueWithDesc = "";
			
			BigDecimal netRecvAmount =  new BigDecimal("0.0");
			
			BigDecimal transactionAmount =  new BigDecimal(txnDataObj.getTransactionAmount()).setScale(txnDataObj.getSendAmtDecimals(), txnDataObj.getSendAmtRoundingOption());
			BigDecimal totalFee =  new BigDecimal(txnDataObj.getTotalFee()).setScale(txnDataObj.getSendAmtDecimals(), txnDataObj.getSendAmtRoundingOption());
			BigDecimal recvAmount = new BigDecimal(txnDataObj.getTransactionDestinationAmount()).setScale(txnDataObj.getDestAmtDecimals(), txnDataObj.getRoundingOption());
			
			
			BigDecimal actualRate  =  new BigDecimal(txnDataObj.getRateWithoutPromo()).setScale(txnDataObj.getExchnageRateDecimals(), txnDataObj.getExRateRoundingOption());
			
			if(txnDataObj.getFeeType() != null && txnDataObj.getFeeType().equals("T"))
				finalSendAmt = transactionAmount.add(totalFee);
			else
				finalSendAmt = transactionAmount.subtract(totalFee);	
			
			finalSendAmt = finalSendAmt.setScale(txnDataObj.getSendAmtDecimals(), txnDataObj.getSendAmtRoundingOption());
			
			
			/*if(txnDataObj.getRecvCurrencyCode().equalsIgnoreCase(txnDtls[51]))
			{
				txnDataObj.setTransactionDestinationAmount(txnDtls[16]);
			}*/
			
			if("T".equals(txnDataObj.getFeeType()))
			{
				amountPayable = finalSendAmt;
			}
			else
			{
				amountPayable = transactionAmount;
			}
			
			txnDataObj.setTransactionAmount(""+amountPayable);
			
			if(txnDataObj.isPromoApplicable() && !"".equals(txnDtls[37]))
			{
				// net receiving amount before promo
				
				BigDecimal totalFeeWithoutPromo = new BigDecimal(txnDataObj.getTotalFeeWithoutPromo()).setScale(txnDataObj.getSendAmtDecimals(), txnDataObj.getSendAmtRoundingOption());
				
				feeBenefit = totalFeeWithoutPromo.subtract(totalFee);
				
				if(feeBenefit.doubleValue() > 0)
				{
					feeBenefit = feeBenefit.setScale(txnDataObj.getSendAmtDecimals(), txnDataObj.getSendAmtRoundingOption());
					txnDataObj.setFeeBenefit(""+feeBenefit);
				}
				
				BigDecimal promoAmountDiscount = new BigDecimal(txnDataObj.getPromoAmountDiscount()).setScale(txnDataObj.getSendAmtDecimals(), txnDataObj.getSendAmtRoundingOption());

				// net receiving amount before promo
				//netRecvAmount = df.format(Double.parseDouble(""+txnCntrl.txnDataObj.getTransactionAmount()) *  Double.parseDouble(""+actualRate));
				if(txnDataObj.getFeeType() != null && txnDataObj.getFeeType().equals("T"))
					netRecvAmount = transactionAmount.multiply(actualRate);
				else
					netRecvAmount = finalSendAmt.multiply(actualRate);
				
				//netRecvAmount = transactionAmount.multiply(actualRate);
				
				netRecvAmount = netRecvAmount.setScale(txnDataObj.getDestAmtDecimals(), txnDataObj.getRoundingOption());
				
				//if("INR".equalsIgnoreCase(txnDtls[51]))
				/*if(txnDataObj.getRecvCurrencyCode().equals(//txnDtls[51]))
				{
					Double oldSendAmount = Double.parseDouble(""+txnDtls[16]) / Double.parseDouble(""+Double.parseDouble(""+actualRate));
					Double newSendAmount = Double.parseDouble(""+txnDtls[16]) / Double.parseDouble(""+Double.parseDouble(""+txnDataObj.getNetConversionRate()));
										
					benefit = "" + (oldSendAmount - newSendAmount);
		
					if(benefit.substring(benefit.indexOf('.')+1,benefit.length()).length() > txnDataObj.getDecimalValue())
					{
		
						benefit = benefit.substring(0,benefit.indexOf('.')+(txnDataObj.getDecimalValue()+1));
					}
					
					Logger.log("oldSendAmount : " + oldSendAmount + " newSendAmount " + newSendAmount + " enteredAmount : " + txnDtls[16] + " actualRate "+ actualRate + " txnDataObj.getNetConversionRate()  " + txnDataObj.getNetConversionRate() +  " benefit : " + benefit, "API_Transactions.java","Transactions", null, Logger.INFO,(String)txnDtls[1]);
		
					promoValueWithDesc = "Congratulations! You have saved "+benefit+ " "+ txnDtls[6]+" extra on this transaction!";
				
					if("T".equals(txnDataObj.getFeeType()))
					{
						amountPayable = df.format(Double.parseDouble(""+finalSendAmt) -  Double.parseDouble(""+benefit));
					}
					else
					{
						amountPayable = df.format(Double.parseDouble(""+txnDataObj.getTransactionAmount()) -  Double.parseDouble(""+benefit));
					}
					
					amountPayable = df.format(Double.parseDouble(""+finalSendAmt) -  Double.parseDouble(""+benefit));
					
					txnDataObj.setTransactionAmount(amountPayable);
					txnDataObj.setTransactionDestinationAmount(txnDtls[16]);
					
					Logger.log("finalSendAmt : " + finalSendAmt + " amountPayable " + amountPayable + " benefit : "+ benefit, "API_Transactions.java","Transactions", null, Logger.INFO,(String)txnDtls[1]);
					//amountPayable = df.format(Double.parseDouble(""+finalSendAmt) -  Double.parseDouble(""+benefit));
				}
				else*/
				{
					benefit = (recvAmount.subtract(netRecvAmount)).setScale(txnDataObj.getDestAmtDecimals(), txnDataObj.getRoundingOption());
					
					promoValueWithDesc = "Congratulations! You have gained "+benefit+ " "+ txnDataObj.getRecvCurrencyCode()+" extra on this transaction!";
					
					//exRateResDto.setAmountPayable(df.format(Double.parseDouble(""+finalSendAmt)));
					if("T".equals(txnDataObj.getFeeType()))
					{
						//amountPayable = df.format(Double.parseDouble(""+finalSendAmt));
						amountPayable = finalSendAmt;
					}
					else
					{
						//amountPayable = df.format(Double.parseDouble(""+txnCntrl.txnDataObj.getTransactionAmount()));
						amountPayable = transactionAmount;
					}
					
					// if promoAmountDiscount has value
					if(promoAmountDiscount.doubleValue() > 0)
					{
						txnDataObj.setSendAmtBenefit(""+promoAmountDiscount);
						amountPayable = (amountPayable.subtract(promoAmountDiscount)).setScale(txnDataObj.getSendAmtDecimals(), txnDataObj.getSendAmtRoundingOption());
					}
					
					txnDataObj.setTransactionAmount(""+amountPayable);
					
					txnDataObj.setRecvAmtBenefit(""+benefit);
				}
			}
			
			Logger.log("Transaction Object value after reverse calculation :"+txnDataObj.toString()+":", "RPTransactions.java","RPTransactions", null, Logger.INFO, (String)txnDtls[1]);

			// end for reverse calculation we have to set send and receive amount.
			
			txnDataObj.setPayModeType1("0");
			txnDataObj.setPayModeTypeCharges1("0");
			txnDataObj.setPayModeType2("0");
			txnDataObj.setPayModeTypeCharges2("0");
			txnDataObj.setPayModeType3("0");
			txnDataObj.setPayModeTypeCharges3("0");
			txnDataObj.setPayModeType4("0");
			txnDataObj.setPayModeTypeCharges4("0");
			txnDataObj.setPayModeType5("0");
			txnDataObj.setPayModeTypeCharges5("0");
			
			txnDataObj.setPayModeTypeAmount1("0");
			txnDataObj.setPayModeTypeAmount2("0");
			txnDataObj.setPayModeTypeAmount3("0");
			txnDataObj.setPayModeTypeAmount4("0");
			txnDataObj.setPayModeTypeAmount5("0");
			
			txnDataObj.setPayModeTypeFee1("0");
			txnDataObj.setPayModeTypeFee2("0");
			txnDataObj.setPayModeTypeFee3("0");
			txnDataObj.setPayModeTypeFee4("0");
			txnDataObj.setPayModeTypeFee5("0");
			
			
			boolean isRiskLimitCompatible = txnDataObj.isRiskLimitCompatible();
			ArrayList<String> procResp = new ArrayList<String>();
			//need to set resp error and status from single location
			if(isRiskLimitCompatible)
			{			
				//Get corr bak details 
				ArrayList correspondenceBankAccDetails = new ArrayList();
				
				if(null != txnDataObj.getCorrBankId() && !"".equals(txnDataObj.getCorrBankId()))
				{
					Bank bank = new Bank();
					try
					{
						correspondenceBankAccDetails  = bank.getCorrespondenceBankAccDetails((String)txnDtls[1], txnDataObj.getSendCountryCode(), txnDataObj.getSendCurrencyCode(), txnDataObj.getSendModeCode(), txnDataObj.getCorrBankId());
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR: Could Not Get getCorrespondenceBankAccDetails Group Id : " + txnDataObj.getSendGroupId() + "\n Login Id : " +  txnDataObj.getSendUserId() + "\n By getCorrespondenceBankAccDetails() ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
					}
					
					if(correspondenceBankAccDetails != null && correspondenceBankAccDetails.size() > 0)
					{
						String [] tempCorr	= (String [])correspondenceBankAccDetails.get(0);
						txnDataObj.setCorrBankLabelCode(tempCorr[1]);
						txnDataObj.setCorrBankValueCode(tempCorr[2]);
					}
				}
				
				//need to reset value (setResponseValues) so as to set what is shown in compute txn service
				
				if(txnDataObj.isFeeDefine() && txnDataObj.isCurrencyRateDefine() && txnDataObj.isServiceChargeDefine())
				{
					//Verification block starts
					String showVerificationForm = "false";
					//need to write this block group wise and country wise
					showVerificationForm = checkSenderVeficationDetails(txnDataObj.getSendGroupId(),txnDataObj.getSendUserId(), txnDataObj.getSendUserId());
					
					//need to add error msg --> and what to do in each case (redirection)
					if("true".equals(showVerificationForm)) 
					{
						txnDataObj.setVerificationRequired(true);
					}
					
					//Verification block ends
					
					//Promo Details Section starts
					//need to add additional fields in req if needed
					//txnCntrl.txnDataObj = verifyAndSetPromoDetails(txnCntrl.txnDataObj, txnReqDto);
					//verifyAndSetPromoDetails(txnDataObj, txnReqDto);
					
					//Promo Details Section ends
					//Service Tax
					//Kyc Calling Section
					//need to add additional fields in req if needed
					//setKycCallingDetails(txnDataObj, txnReqDto);
					
					
					//data to be altered before inserting into txn tables
					preTxnCreationProperty(txnDataObj);
					
					try
					{
						//if(!recvMicr.equals("") && (txnDataObj.getProgramCode().equals("FER") || txnDataObj.getProgramCode().equals("FERINST") || txnDataObj.getProgramCode().equals("FERSB") || txnDataObj.getProgramCode().equals("PAYMENTFER")))
						if(!recvMicr.equals("") && (txnDataObj.getProgramCode().startsWith("FER")))
						{
							String  splitIMPSFlag = "N", isSameBankFlagA = "", isIMPSBankFlagA = "", txnRefNumber = "11111" ,splitTxnAmt=""; 
							ArrayList txnArray = new ArrayList();	
							Double transferAmountD =  Double.parseDouble("" + txnDataObj.getTransactionDestinationAmount());
							
							String mandatesActive = getActiveMandates(txnDataObj.getSendGroupId());
							Logger.log("mandatesActive : " + mandatesActive, "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
							
							// check the priorities here 
							if(mandatesActive == null || mandatesActive.isEmpty())
							{
								txnDataObj.setMandateType("");							
							}
							else
							{							
								ArrayList ifscFileData 					= new ArrayList();
								ifscFileData.add(recvMicr);
								
								HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
								ifscCodeMap = getIFSCCodeList((String)txnDtls[1], ifscFileData,txnDataObj.getRecvCountryCode());
				
								Logger.log("ifscCodeMap : " + ifscCodeMap, "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
			
								isSameBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[0];
								isIMPSBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[1];
								
								Logger.log("Final mandatesActive  : " + mandatesActive + "transferAmountD : " +  transferAmountD + "isSameBankFlagA : "+isSameBankFlagA +  "isIMPSBankFlagA : " + isIMPSBankFlagA + "splitIMPSFlag : " + splitIMPSFlag + "txnRefNumber : " + txnRefNumber, "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
								
								if("Y".equals(isSameBankFlagA) && mandatesActive.contains("IFT"))
									mandatesActive = "IFT";
								else
									mandatesActive = mandatesActive.replace("IFT","");
													
								Logger.log("Final mandatesActive2  : " + mandatesActive + " transferAmountD : " +  transferAmountD, "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
																				
								String[] activeMandatesList =  mandatesActive.split(",");
													
								for(String selectedMandate : activeMandatesList){
														
									if(!"".equals(selectedMandate))
									{
										txnArray = classifyPaymentType(mandatesActive, selectedMandate, transferAmountD, isSameBankFlagA, isIMPSBankFlagA, splitIMPSFlag, txnRefNumber,recvAcctype,splitTxnAmt,txnDataObj.getSendGroupId());
															
										if(txnArray != null && txnArray.size() > 0 ) 
										{
											String splitAmt[] = (String [])txnArray.get(0);
											Logger.log("TxnRefno : "+splitAmt[1]+" and txnAmount : "+ splitAmt[0] + " mandateType : "+splitAmt[2], "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
											txnDataObj.setMandateType(splitAmt[2]);
											break; // transaction was successful to no need to try the next mandate
										} 									
									}
										
									// remove the first mandate from comma seperated list 
									mandatesActive = mandatesActive.substring(mandatesActive.indexOf(",") + 1);						
								}
								
								/*txnArray = classifyPaymentType(mandatesActive, transferAmountD, isSameBankFlagA, isIMPSBankFlagA, splitIMPSFlag, txnRefNumber);
								
								if(txnArray != null && txnArray.size() > 0 )
								{		
									String splitAmt[] = (String [])txnArray.get(0);
									Logger.log("TxnRefno : "+splitAmt[1]+" and txnAmount : "+ splitAmt[0] + " mandateType : "+splitAmt[2], "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
									txnDataObj.setMandateType(splitAmt[2]);
								}*/
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while checking Mandate Type", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL,(String)txnDtls[1]);
					}
					
					//Genrate RGTN block starts
					
					try
					{
						RGSequence rgSeq = new RGSequence();
						preRgtn = rgSeq.generateRGTN((String)txnDtls[1],txnDataObj.getSendUserId(), txnDataObj.getSendLoginId());
						rgSeq = null;
					}
					catch(Throwable t)
					{
						Logger.log("Error while checking Mandate Type", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL,(String)txnDtls[1]);
					}
					//Genrate RGTN block ends
					Logger.log("PreBooking generated preRgtn :"+preRgtn+":", "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
					
					if(null != preRgtn && !"0".equals(preRgtn))
					{
						//lotPositionCheck Started
						boolean availBal = false;
						
						String remarks = "Transaction Booking", credenceDealId = "", noopDay = "";
						try
						{
							com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
							noopDay = rg.getCurrentDayType(txnDataObj.getSendCountryCode(), txnDataObj.getRecvCountryCode(), (String)txnDtls[1]);
							
							availBal = checkAndUpdateLotPositions(txnDataObj, preRgtn, procResp, "EQ", credenceDealId, "D", remarks ,noopDay, "");
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling EQ check", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL,(String)txnDtls[1]);
						}
						
						//lotPositionCheck Ended
						Logger.log("Noop check result for preRgtn :"+preRgtn+": status :"+availBal+": and result :"+procResp+":", "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
						try
						{
							if(availBal || dealBookingFlag.equals("N"))
							{
								//txnCntrl.processTransaction();
								
								 try
						 		 {
									 processTransaction(txnDataObj);
								 }
								 catch(Throwable t)
								 {
									 Logger.log("bookTransaction  --> Error in processing the transaction!", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, (String)txnDtls[1]);
								 }
								 
								 rgtn = txnDataObj.getRgtn();
								 
								 if(rgtn != null && !rgtn.equals("0"))
								 {
									 resultAL[0] = rgtn;
									 resultAL[1] = "S";
									 resultAL[2] = "Successful";
									 resultAL[3] = txnDataObj.getTxnRefNumber()!=null ? txnDataObj.getTxnRefNumber() : "";
									 // post txn activity
									 postTransactionActivity(txnDataObj);
								 }
								 else
								 {
									 resultAL[1] = "F";					
									 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
											 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
											 + txnDataObj.getTxnErrParam().toString();
								 }
							}
							else
							{
								Logger.log("Noop limit breached, hecne txn booking failed", "RPTransactions.java","RPTransactions", null, Logger.INFO, (String)txnDtls[1]);
								resultAL[1] = "F";			
								 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
										 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
										 + txnDataObj.getTxnErrParam().toString();
							}
						}
						catch(Throwable t)
						{
							Logger.log("4003 Error while calling processTransaction", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL,(String)txnDtls[1]);
						}
					}
					else
					{
						String remarks = "Transaction Booking Reversal", credenceDealId = "", noopDay = "";
						boolean revFlag = false;
						ArrayList<String> revProcResult = new ArrayList<String>();
						try
						{
							com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
							noopDay = rg.getCurrentDayType(txnDataObj.getSendCountryCode(), txnDataObj.getRecvCountryCode(), (String)txnDtls[1]);
							
							revFlag = checkAndUpdateLotPositions(txnDataObj, preRgtn, revProcResult, "REQ", credenceDealId, "D", remarks ,noopDay, procResp.get(12));
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling txn reversal of EQ entry", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL,(String)txnDtls[1]);
						}
						
						//lotPositionCheck Ended
						Logger.log("Noop reversal result for preRgtn :"+preRgtn+": status :"+revFlag+": and result :"+revProcResult+":", "RPTransactions.java","RPTransactions", null, Logger.INFO,(String)txnDtls[1]);
						
						 resultAL[1] = "F";			
						resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
							 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
							 + txnDataObj.getTxnErrParam().toString();
					}
				 }
				 else
				 {
					 resultAL[1] = "F";			
					 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
							 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
							 + txnDataObj.getTxnErrParam().toString();
				 }
			 }
			 else
			 {
				 resultAL[1] = "F";		
				 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
						 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
						 + txnDataObj.getTxnErrParam().toString();
			 }		
			
			 Logger.log("bookTransaction  --> : rgtn : " + resultAL[0] + " resultAL[1] : " + resultAL[1] + " resultAL[2] : " + resultAL[2] + " resultAL[3] : " + resultAL[3], "RPTransactions.java", "RPTransactions", null, Logger.INFO, (String)txnDtls[1]);			 
		 }
		 else
		 {
			 Logger.log("bookTransaction  --> Length of array passed is not 37 : Data Not Sent in specified format." , "RPTransactions.java", "RPTransactions", null, Logger.INFO, (String)txnDtls[1]);
		 }

			 return resultAL;		
	 }
 
	 public TransactionDataObj getTransactionData(TransactionDataObj txnObj) 
	 {	
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);

		 //txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);

		// if Risk Limit Compatible then get Fee & Currency Rate 
		//if(txnObj.isRiskLimitCompatible()) 
		{
			txnObj = new GroupFeeBreakUp().computeFee(txnObj);
			
			txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);

			if(txnObj.isFeeDefine())
			{
				txnObj = new GroupCurrencyRate().computeCurrencyRate(txnObj);
			}

			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupServiceCharge().computeServiceCharge(txnObj);
				
				txnObj = new GroupServiceTax().computeDestAmtServiceTax(txnObj);
			}
		}

		return txnObj;
	 }
	 
	 public TransactionDataObj processTransaction(TransactionDataObj txnObj) {
		
		txnObj =  new TransactionProcessor().processTransaction(txnObj);
		return txnObj;
	 }
	//Book Transaction proccess from TransactionHandlerBean ended
	 
	 public boolean getPromoEligibilityDetails(ArrayList promoInternalData, TransactionDataObj txnObj) {
			
			boolean validPromoFlag = false;
			//RGUserController rgUserContrl = new RGUserController();		
			RGUser rgUser = new RGUser();
			PromoCode promo = new PromoCode();
			//PromoCodeController promoCntrl = new PromoCodeController();
			ArrayList<Map<String,String>> promoList = new ArrayList<>();
			LinkedHashMap<String, PromoApplicableDataObj> promoMap = new LinkedHashMap<String, PromoApplicableDataObj>(); 
			
			ArrayList senderData		= new ArrayList(); 
			ArrayList cntDtl			= new ArrayList();
			ArrayList promoResult		= new ArrayList();	
			ArrayList userData			= new ArrayList();
			ArrayList promoData			= new ArrayList();
			ArrayList promoDataError	= new ArrayList();

			PromoDataObj promoObj = new PromoDataObj();
			PromoDataObj promoObjRes = new PromoDataObj();	

			SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
			
			String sendCountryCode		= "";
			String sendCurrencyCode		= "";
			String receiverCountryCode	= "";
			String receiverCurrencyCode = "";
			String rgtn					= "";
			String receiverCountry		= "";
			String senderDOB			= "";
			String registrationDate		= "";
			String marketingRef			= "";
			String sendModeCode			= "";
			String programCode			= "";
			String receiverModeCode		= "";
			String senderRoleId			= "";
			String bookingDate			= "";	
			String userId 				= (String)promoInternalData.get(1);
			String groupId 				= (String)promoInternalData.get(0);
			String promoAmount = "";
			String promoCodes = "";
			String recvBankName = "";
			String userCategoryId = "";
			String sendChannelId = "";
			String sendLoginId = "";
			
			// Get Data from UserMaster, Sender and Country table  to find out sender Name,country,mobileNo,DateOfBirth,MarketingRef and Registration Date
			try
			{
				senderData = rgUser.getSenderDetails(groupId,"",userId);//promoCodeCntrl
			}
			catch(Throwable t)
			{
				Logger.log("Error in getSenderDetails", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
			}
			if(senderData != null && senderData.size() > 0)
			{
				senderDOB = ((String [])senderData.get(0))[4] ;
				marketingRef = ((String [])senderData.get(0))[16];
				registrationDate = ((String [])senderData.get(0))[17];	
				senderRoleId = ((String [])senderData.get(0))[50];	
				sendLoginId= ((String [])senderData.get(0))[65];	
			}
			
			ArrayList categoryResult = new ArrayList<>();
			try
			{
				categoryResult  = rgUser.getSenderCategoryDetail(groupId, userId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getSenderCategoryDetail()  ", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL, groupId);
			}

			if(categoryResult != null && categoryResult.size() > 0)
			{	
				String [] temp	= (String [])categoryResult.get(0);	
				
				userCategoryId = temp[0] == null ? "" : temp[0];
				/*sendCategoryRespDTO.setCategoryId(temp[0] == null ? "" : temp[0]);
				sendCategoryRespDTO.setCategoryName(temp[1] == null ? "" : temp[1]);			
				
				sendCategoryRespDTO.setStatus("S");
				sendCategoryRespDTO.setMessage("Success");*/
			}
			
			Logger.log("userCategoryId : "+userCategoryId+":", "RPTransactions.java","RPTransactions", null, Logger.INFO, groupId);
		
			 sendCountryCode  = (String)promoInternalData.get(2) == null ? "" : (String)promoInternalData.get(2);
			 sendCurrencyCode = (String)promoInternalData.get(3) == null ? "" : (String)promoInternalData.get(3);
			 receiverCountryCode  = (String)promoInternalData.get(4) == null ? "" : (String)promoInternalData.get(4);
			 receiverCurrencyCode = (String)promoInternalData.get(5) == null ? "" : (String)promoInternalData.get(5);
			 sendModeCode = (String)promoInternalData.get(6) == null ? "" : (String)promoInternalData.get(6);
			 programCode = (String)promoInternalData.get(7) == null ? "" : (String)promoInternalData.get(7);
			 promoCodes = (String)promoInternalData.get(8) == null ? "" : (String)promoInternalData.get(8);
			 recvBankName = (String)promoInternalData.get(9) == null ? "" : (String)promoInternalData.get(9);
			 sendChannelId = (String)promoInternalData.get(10) == null ? "" : (String)promoInternalData.get(10);
			 receiverModeCode = "DC";  // hardCode

			promoObj.setSendGroupId(groupId);
			promoObj.setSendUserId(userId);
			promoObj.setSendLoginId(sendLoginId);
			promoObj.setPromoEvent("B");//B for Booking
			promoObj.setRgtn(rgtn);
			if("".equals((String)promoInternalData.get(11)))
			{
				promoAmount = "0";
			}
			promoObj.setTransactionAmount(txnObj.getTransactionAmount());	
			promoObj.setPromoCode(promoCodes);	
			promoObj.setSendCountryCode(sendCountryCode);
			promoObj.setSendCurrencyCode(sendCurrencyCode);
			promoObj.setRecvCountryCode(receiverCountryCode);
			promoObj.setRecvCurrencyCode(receiverCurrencyCode);
			promoObj.setSendModeCode(sendModeCode);
			promoObj.setProgramCode(programCode);
			promoObj.setReceiveModeCode(receiverModeCode);
			promoObj.setSendRoleId(senderRoleId);
			promoObj.setRecvBankId(recvBankName);
			promoObj.setSendCategoryId(userCategoryId);
			promoObj.setSendChannelId(sendChannelId);
			/*promoObj.add(senderDOB);
			promoObj.add(marketingRef);
			promoObj.add(registrationDate);
			promoObj.add(bookingDate);*/
			
			Logger.log("userId : " + userId + " promoObj  : " + promoObj, "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);

			try
			{
				promoObjRes = promo.computePromo(promoObj);
				
				if(promoObjRes != null)
				{
					promoData = promoObjRes.getPromoResult();
				}
				Logger.log(" promoData  : " + promoData, "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);

				if(promoObjRes != null)
				{
					promoDataError = promoObjRes.getErrorData();
				}
		
			}
			catch(Throwable t)
			{
				Logger.log(" Error in computePromo for 2  : " + promoObj.toString(), "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);

			}
			
			String strPromoName = null;
			String strPromoCode	= null;
			String strPromoDesc = null;
			String strComments = null;
			String strStartDate = null;
			String strEndDate = null;
			String strRangeDefine = null;
			String strIsMarktingDefine = null;
			String strLeadsDefine = null;
			String strCategoryDefine = null;
			String strCategoryId = null;
			String strPromoValue = null;
			String strPromoType = null;
			String flatPercFlag = null;
			Boolean isValidPromo = false;
			String eligibilityCode = null;
			String finalPromoCodes = "";

			if(promoData != null && promoData.size() > 0)
			{
				Map<String, String> promoMapResult = new HashMap<String, String>();
				
				for(int j = 0; j < promoData.size(); j++)
				{
					promoMapResult = new HashMap<String, String>();
					
					String [] temp	= (String [])promoData.get(j);
					strPromoValue = temp[4];
					strPromoType = temp[3];
					eligibilityCode = temp[6];
					flatPercFlag = temp[5];
					ArrayList promoIdData = new ArrayList<>();
					
					promoIdData = promo.getPromoMasterdata(temp[1],groupId);

					if(promoIdData != null && promoIdData.size() > 0)
					{
						String[] splitData = (String [])promoIdData.get(0);
					
						strPromoName = splitData[0]== null ? "" : splitData[0];
						strPromoCode = splitData[1]== null ? "" : splitData[1];
						strPromoDesc = splitData[2]== null ? "" : splitData[2];
						strComments  = splitData[3]== null ? "" : splitData[3];
						strStartDate = splitData[4]== null ? "" : splitData[4];
						strEndDate 	 = splitData[5]== null ? "" : splitData[5];
						strRangeDefine = splitData[6]  == null ? "" : splitData[6];
						strIsMarktingDefine = splitData[7]  == null ? "" : splitData[7];
						strCategoryDefine = splitData[10]  == null ? "" : splitData[10];
						strCategoryId = splitData[11] == null ? "" : splitData[11];
						//flatPercFlag = splitData[12] == null ? "" : splitData[12];
					}
					
					if(!"".equals(promoCodes))
					{
						if(promoCodes.indexOf("~"+strPromoCode+"~") > -1)
						{

							isValidPromo = true;
							validPromoFlag = true;
							
							Logger.log("isPrefRateApplicable :" + txnObj.isPrefRateApplicable() +":"+" txnObj.getPrefRatePromoCode() : "+ txnObj.getPrefRatePromoCode(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);

							if(txnObj.isPrefRateApplicable())
							{
								if(strPromoCode.equalsIgnoreCase((txnObj.getPrefRatePromoCode())) && !"".equals(txnObj.getPrefRatePromoCode()))
								{
									txnObj.setPrefRateValue(strPromoValue);
									txnObj.setPrefRateFlatPercFlag(flatPercFlag);
									
									Logger.log("txnObj.getPrefRateValue() :" + txnObj.getPrefRateValue() +":"+" txnObj.getPrefRateFlatPercFlag() : "+ txnObj.getPrefRateFlatPercFlag(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);

								}
							}
							
							Logger.log("isCustomPromoApplicable :" + txnObj.isCustomPromoApplicable() +":"+" txnObj.getCustomPromoCode1() : "+ txnObj.getCustomPromoCode1()+":"+" txnObj.getCustomPromoCode2() : "+ txnObj.getCustomPromoCode2(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);

							if(txnObj.isCustomPromoApplicable())
							{
								if(strPromoCode.equalsIgnoreCase((txnObj.getCustomPromoCode1())) && !"".equals(txnObj.getCustomPromoCode1()))
								{
									strPromoValue = txnObj.getCustomPromoValue1() == null ? strPromoValue  : txnObj.getCustomPromoValue1();
									
									txnObj.setCustomPromoType1(strPromoType);
									txnObj.setCustomPromoFlatPercFlag1(flatPercFlag);
									
									Logger.log("txnObj.getCustomPromoValue1() :" + txnObj.getCustomPromoValue1() +":"+" txnObj.setCustomPromoFlatPercFlag1() : "+ txnObj.getCustomPromoFlatPercFlag1(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
								}
								
								if(strPromoCode.equalsIgnoreCase((txnObj.getCustomPromoCode2())) && !"".equals(txnObj.getCustomPromoCode2()))
								{
									strPromoValue = txnObj.getCustomPromoValue2() == null ? strPromoValue  : txnObj.getCustomPromoValue2();
									
									txnObj.setCustomPromoType2(strPromoType);
									txnObj.setCustomPromoFlatPercFlag2(flatPercFlag);
									
									Logger.log("txnObj.getCustomPromoValue2() :" + txnObj.getCustomPromoValue2() +":"+" txnObj.setCustomPromoFlatPercFlag2() : "+ txnObj.getCustomPromoFlatPercFlag2(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
								}
							}
							
							if(strPromoCode.equalsIgnoreCase((txnObj.getPromoCode())) && !"".equals(txnObj.getPromoCode()))
							{
								txnObj.setPromoValue(strPromoValue);
								txnObj.setPromoType(strPromoType);
								txnObj.setPromoFlatPercFlag(flatPercFlag);
								
								if(eligibilityCode.indexOf("categoryId") > -1)
								{
									txnObj.setCategoryPromoApplicable(true);
								}
								else
								{
									txnObj.setCategoryPromoApplicable(false);
								}
							}
							
							//promoDetails = strPromoCode + "~"+strPromoType+ "~"+strPromoValue+"~"+flatPercFlag+ "~"+strPromoName+"~"+strPromoDesc;
							
							// get dynamic promo value for "LPREEDEM" promo
	 						if("LPREEDEM".equalsIgnoreCase(strPromoCode))
	 						{
	 							strPromoValue  = getCalcualtedRedeemedPromoValue(txnObj);
	 						}
							
							PromoApplicableDataObj pAppObj = new PromoApplicableDataObj();
							pAppObj.setPromoApplicable(true);
							pAppObj.setPromoCode(strPromoCode);
							pAppObj.setPromoType(strPromoType);
							pAppObj.setPromoValue(strPromoValue);
							pAppObj.setPromoFlatPercFlag(flatPercFlag);
							pAppObj.setPromoText(strPromoName);
							
							promoMap.put(strPromoCode, pAppObj);
							
							if("".equals(finalPromoCodes))
							{
								finalPromoCodes = "~" + strPromoCode + "~";
							}
							else
							{
								finalPromoCodes = finalPromoCodes + strPromoCode + "~";
							}
							Logger.log("promo details :" + pAppObj.toString() +":", "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
							
						}
						else
						{
							continue;
						}
					}
				}
				
				Logger.log(" promo details  : " + promoMap.size()+ " isvalidPromo : "+isValidPromo + " finalPromoCodes :"+finalPromoCodes, "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
			}
			
			if(null != promoMap && promoMap.size() > 0)
			{
				txnObj.setPromoCode(finalPromoCodes);
				txnObj.setPromoMap(promoMap);
				txnObj.setPromoApplicable(true);
			}
			
			return validPromoFlag;
		}
	 
	 public String checkSenderVeficationDetails(String groupId,String userId, String loginId){
			
			String showVerificationForm = "false";
			ArrayList userVerificationData = new ArrayList();
			GroupCustomerRiskLimit grpCust = new GroupCustomerRiskLimit();
			try
			{
				userVerificationData  = grpCust.getVerificationSenderDetails(groupId, userId, loginId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in  getVerificationSenderDetails Login Id :"+loginId+":" , "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
			}
			
			/* not need in ICICI
			if(null != userVerificationData && userVerificationData.size() >0)
			{
				String [] verificationTemp = (String [])userVerificationData.get(0);
				Logger.log("LoginId :" + loginId + ": nin :" + verificationTemp[19] + ": passport :" + verificationTemp[20] + ": uniqueIdentifierType :" + verificationTemp[29] + ": uniqueIdentifierValue :" + verificationTemp[30] + ": ssn :" + verificationTemp[18] + ": sin :" + verificationTemp[27] + ": address2 :" + verificationTemp[10] + ": drivingLicenseNo :" + verificationTemp[26] + ": txnCount :need to put:" , "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnReqDto.getGroupId());
				
				if("US".equals(txnReqDto.getSendCountryCode()))
				{
					if((verificationTemp[18] == null || verificationTemp[18].equals("")) || ((verificationTemp[6] == null || verificationTemp[6].equals("")) && (verificationTemp[10] == null || verificationTemp[10].equals("")) && (verificationTemp[11] == null || verificationTemp[11].equals(""))))
						showVerificationForm = "true";
				}
				else if("GB".equals(txnReqDto.getSendCountryCode()) || "SA".equals(txnReqDto.getSendCountryCode()))
				{
					if((verificationTemp[19] == null || verificationTemp[19].equals("")) && (verificationTemp[20] == null || verificationTemp[20].equals("")) && (verificationTemp[26] == null || verificationTemp[26].equals("")))
						showVerificationForm = "true";
				}
				else if("CA".equals(txnReqDto.getSendCountryCode()))
				{
					if((verificationTemp[27] == null || verificationTemp[27].equals("")) || ((verificationTemp[6] == null || verificationTemp[6].equals("")) && (verificationTemp[10] == null || verificationTemp[10].equals("")) && (verificationTemp[11] == null || verificationTemp[11].equals(""))))
						showVerificationForm = "true";
				}
				else if("AU".equals(txnReqDto.getSendCountryCode()))
				{
					if(((verificationTemp[29] == null || verificationTemp[29].equals("")) && (verificationTemp[30] == null || verificationTemp[30].equals(""))) || (verificationTemp[29] != null && !verificationTemp[29].equals("TXNNO")))
						showVerificationForm = "true";
				}
				else if("EU".equals(txnReqDto.getSendCountryCode()))
				{
					if((verificationTemp[20] == null || verificationTemp[20].equals("")))
						showVerificationForm = "true";
				}
				else if("SG".equals(txnReqDto.getSendCountryCode()))
				{
					if(((verificationTemp[29] == null || verificationTemp[29].equals("")) && (verificationTemp[30] == null || verificationTemp[30].equals(""))) || (verificationTemp[29] != null && !verificationTemp[29].equals("NRIC")))
						showVerificationForm = "true";
				}
				else if("AE".equals(txnReqDto.getSendCountryCode()) || "HK".equals(txnReqDto.getSendCountryCode()) || "CH".equals(txnReqDto.getSendCountryCode()) || "ZA".equals(txnReqDto.getSendCountryCode()) || "NZ".equals(txnReqDto.getSendCountryCode()))
				{
					if((verificationTemp[20] == null || verificationTemp[20].equals("")))
						showVerificationForm = "true";
				}
			}
			*/
			
			return showVerificationForm;
		}
	 
	 public void preTxnCreationProperty(TransactionDataObj txnDataObj) 
	 {
			
			//set values that you want to add group specific in this method that needs to be altered before inserting data in transaction tables
			
			// calculate  loyalty points to be earned;
			
			if(null != txnDataObj.getTransactionDestinationAmount()  && !"".equals(txnDataObj.getTransactionDestinationAmount()))
			{
				DecimalFormat df  = new DecimalFormat("0.0");
				String txnEarnedLoyaltyPoints = df.format(Double.valueOf(txnDataObj.getTransactionDestinationAmount()) / Double.valueOf("200"));
				
				if(!"".equals(txnEarnedLoyaltyPoints))
				{
					txnDataObj.setTxnEarnedLoyaltyPoints(txnEarnedLoyaltyPoints);
				}
			}
			
			//end of calculating loyalty points to be earned;
	}
	 
	public String getActiveMandates(String groupId)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer qry 				= new StringBuffer();
		String mandates					= "";

		if ("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
			qry.append(" SELECT STUFF((						");
			qry.append(" SELECT								");
			qry.append("	',' + mandateCode				");
			qry.append(" FROM								");
			qry.append("	GroupCountryMandate				");
			qry.append(" WHERE								");
			qry.append(" 	groupId = ?						");
			qry.append(" AND isActive = 'Y'		ORDER BY orderPriority ASC	");
			qry.append(" FOR XML PATH(''))					");
			qry.append(" ,1,1,'') AS mandateType			");
		} else  { // for oracle
			qry.append("select listagg(mandateCode, ',') within group (order by orderPriority) as mandateType from GroupCountryMandate WHERE groupId = ? AND isActive = 'Y'");
		}
	
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(qry, params, paramTypes, groupId);

			if(recordData != null && recordData.size() > 0)
			{
				String [] mandateArray = (String[])recordData.get(0);
				mandates = mandateArray[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveMandates", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
			recordData = null;
		}
		
		return mandates;
	}
	 
	public HashMap<String, String> getIFSCCodeList(String groupId, ArrayList ifscCodeMapTemp, String countryCode)
	{
		HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
		ArrayList result   					= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		if(ifscCodeMapTemp != null && ifscCodeMapTemp.size() > 0)
		{
			query.append("	SELECT					");		  
			query.append("		a.ifscCode,		    ");      
			query.append("		b.isSameBank,	    ");  
			query.append("		a.bankName,		    ");      
			query.append("		a.branchName,		");
			query.append("		b.isIMPSReady		");	  
			query.append("	FROM					");		  
			query.append("		BankBranch a,	    ");      
			query.append("		GroupBanks b	    ");  
			query.append("	WHERE					");	  
			query.append("		b.groupId = ?		");	      
			query.append("	AND	a.bankId = b.bankId	");
			
			if(null != countryCode && !"".equals(countryCode))
				query.append("	AND	b.countryCode = ?	");
		
			params.add(groupId);
			paramTypes.add(0);
			
			if(null != countryCode && !"".equals(countryCode))
			{
				params.add(countryCode);
				paramTypes.add(0);
			}

			query.append("AND (a.ifscCode IN	( ");
			for(int count = 0 ; count < ifscCodeMapTemp.size() ; count++)
			{
				if(count == (ifscCodeMapTemp.size()-1))
					query.append("? ))	");
				else if((count+1) % 999 == 0)
					query.append("? ) OR	a.ifscCode	IN ( ");
				else
					query.append("?, ");

				params.add(ifscCodeMapTemp.get(count));
				paramTypes.add(0);
			}

			try
			{
				Logger.log("query " + query + "\n params : " + params, "RPTransactions.java", "RPTransactions", null, Logger.INFO, groupId);
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("query " + query + "\n params : " + params + " : " +"Error in getIFSCCodeList", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				query 		= null;
				params      = null;
				paramTypes  = null;
			}
		}

		if(result != null && result.size() > 0)
		{
			for(int i=0; i < result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
				ifscCodeMap.put((temp[0] == null ? "" : temp[0]), (temp[1] == null ? "" : temp[1]) + "~" + (temp[4] == null ? "" : temp[4]) + "~" + (temp[2] == null ? "" : temp[2]) + "~" + (temp[3] == null ? "" : temp[3]));	
			}
		}

		return ifscCodeMap;
	}
	 
	/*public ArrayList classifyPaymentType(String mandatesActive, Double transferAmountD, String isSameBankFlagA, String isIMPSBankFlagA, String splitIMPSFlag, String txnRefNumber)
	{
		//String mandatesActive = "NEFT,IMPS,RTGS";

		ArrayList txnArray = new ArrayList();
		String paymentType = "";
		
		if(isSameBankFlagA.equals("Y"))
		{
			paymentType = "IFT"; //IFT

			String splitAmt[] = new String[3];
			splitAmt[0] = String.valueOf(transferAmountD);
			splitAmt[1] = txnRefNumber;
			splitAmt[2] = paymentType;
			txnArray.add(splitAmt);
		}
		else
		{
			if(transferAmountD <= 200000)
			{
				if(isIMPSBankFlagA.equals("Y"))
				{
					if(mandatesActive.contains("IMPS"))
					{
						paymentType = "IMPS"; //IMPS

						String splitAmt[] = new String[3];
						splitAmt[0] = String.valueOf(transferAmountD);
						splitAmt[1] = txnRefNumber;
						splitAmt[2] = paymentType;
						txnArray.add(splitAmt);
					}
					else
					{
						if(transferAmountD == 200000 && mandatesActive.contains("RTGS"))
						{
							paymentType = "RTGS";

							String splitAmt[] = new String[3];
							splitAmt[0] = String.valueOf(transferAmountD);
							splitAmt[1] = txnRefNumber;
							splitAmt[2] = paymentType;
							txnArray.add(splitAmt);
						}
						else if(mandatesActive.contains("NEFT"))
						{
							paymentType = "NEFT";

							String splitAmt[] = new String[3];
							splitAmt[0] = String.valueOf(transferAmountD);
							splitAmt[1] = txnRefNumber;
							splitAmt[2] = paymentType;
							txnArray.add(splitAmt);
						}
					}
				}
				else
				{
					if(transferAmountD == 200000 && mandatesActive.contains("RTGS"))
					{
						paymentType = "RTGS";

						String splitAmt[] = new String[3];
						splitAmt[0] = String.valueOf(transferAmountD);
						splitAmt[1] = txnRefNumber;
						splitAmt[2] = paymentType;
						txnArray.add(splitAmt);
					}
					else if(mandatesActive.contains("NEFT"))
					{
						paymentType = "NEFT";

						String splitAmt[] = new String[3];
						splitAmt[0] = String.valueOf(transferAmountD);
						splitAmt[1] = txnRefNumber;
						splitAmt[2] = paymentType;
						txnArray.add(splitAmt);
					}
				}
			}
			else if(transferAmountD > 200000 && isIMPSBankFlagA.equals("Y") && splitIMPSFlag.contains("Y") && mandatesActive.contains("IMPS"))
			{
				// split logic
				paymentType = "IMPS";
				double co = transferAmountD / 200000;
				for (int ii = 0; ii <= co; ii++) {
					if ((transferAmountD - 200000) > 0) {
						String splitAmt[] = new String[3];

						if (ii != 0)
							txnRefNumber = createMessageID(txnRefNumber);

						splitAmt[0] = "200000.00";
						splitAmt[1] = txnRefNumber;
						splitAmt[2] = paymentType;
						txnArray.add(splitAmt);
						transferAmountD = transferAmountD - 200000;
					} else {
						String splitAmt[] = new String[3];

						if (ii != 0)
							txnRefNumber = createMessageID(txnRefNumber);

						splitAmt[0] = String.valueOf(transferAmountD);
						splitAmt[1] = txnRefNumber;
						splitAmt[2] = paymentType;
						txnArray.add(splitAmt);
					}
				}
			}
			else if(transferAmountD > 200000)
			{
				if(mandatesActive.contains("RTGS"))
				{
					paymentType = "RTGS";

					String splitAmt[] = new String[3];
					splitAmt[0] = String.valueOf(transferAmountD);
					splitAmt[1] = txnRefNumber;
					splitAmt[2] = paymentType;
					txnArray.add(splitAmt);
				}
				else if(mandatesActive.contains("NEFT"))
				{
					paymentType = "NEFT";

					String splitAmt[] = new String[3];
					splitAmt[0] = String.valueOf(transferAmountD);
					splitAmt[1] = txnRefNumber;
					splitAmt[2] = paymentType;
					txnArray.add(splitAmt);
				}
			}
		}

		return txnArray;
	}*/
	
	public ArrayList classifyPaymentType(String mandatesActive, String selectedMandate, Double transferAmountD, String isSameBankFlagA, String isIMPSBankFlagA, String splitIMPSFlag, String txnRefNumber, String recvAccType ,String splitTxnAmt,String groupId) {
		
		// String mandatesActive = "NEFT,IMPS,RTGS";
		
		double IMPSLimit = 200000;
		try
		{
			if ("ICA".equals(groupId))
			 {
				 GroupController grpCntrl 	= new GroupController();
				 ArrayList groupServiceList = grpCntrl.getGroupServiceList(groupId);
				 
				 if (null != groupServiceList && groupServiceList.size() > 0) 
				 {
					String[] temp = (String[])groupServiceList.get(0);
					
					IMPSLimit = Double.parseDouble(temp[45] == null ? "" : temp[45]);
				  }
			 }
		}
		catch(Throwable t) {
			Logger.log("erorr occured at getGroupServiceList() for splitTxnAmt : "+splitTxnAmt, "RPTransactions.jsp", "RPTransactions", t, Logger.CRITICAL);
		}
		ArrayList txnArray = new ArrayList();
		String paymentType = "";

		if (isSameBankFlagA.equals("Y")) {
			// IFT used for internal bank transfer
			processTransactionMode("IFT", transferAmountD, txnRefNumber, txnArray);
		}
		else if ("N".equals(recvAccType))
		{
			processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
		}
		else {
			if (transferAmountD <= IMPSLimit) {
				switch (selectedMandate) {
				case "IMPS":
					if(isIMPSBankFlagA.equals("Y"))	processTransactionMode("IMPS", transferAmountD, txnRefNumber, txnArray);
					break;
				case "NEFT":
					//if(isValidNEFTTime.equals("Y")) 
					processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
					break;
				case "RTGS":
					//if(isValidRTGSTime.equals("Y")) 
					processTransactionMode("RTGS", transferAmountD, txnRefNumber, txnArray);
					break;
				}
			} else if (transferAmountD > IMPSLimit) {
				switch (selectedMandate) {
				case "IMPS":
					if (transferAmountD > IMPSLimit && isIMPSBankFlagA.equals("Y") && splitIMPSFlag.contains("Y")
							&& mandatesActive.contains("IMPS") && mandatesActive.contains("IMPS")) {
						// split logic
						double co = transferAmountD / IMPSLimit;
						for (int ii = 0; ii <= co; ii++) {
							if ((transferAmountD - IMPSLimit) > 0) {
								if (ii != 0) {
									txnRefNumber = createMessageID(txnRefNumber);
								}
								processTransactionMode("IMPS", IMPSLimit, txnRefNumber, txnArray);
								transferAmountD = transferAmountD - IMPSLimit;
							} else {
								if (ii != 0) {
									txnRefNumber = createMessageID(txnRefNumber);
								}
								processTransactionMode("IMPS", transferAmountD, txnRefNumber, txnArray);
							}
						}
					}
					break;
				case "NEFT":
					//if(isValidNEFTTime.equals("Y") && transferAmountD <= 1000000)
					processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
					break;
				case "RTGS":
					//if(isValidRTGSTime.equals("Y") && transferAmountD <= 1000000) 
					if(transferAmountD <= 1000000)
						processTransactionMode("RTGS", transferAmountD, txnRefNumber, txnArray);					
					break;
				}
			}
		}

		return txnArray;
	}

	private void processTransactionMode(String paymentType, Double transferAmountD, String txnRefNumber,
			ArrayList txnArray) {
		String splitAmt[] = new String[3];
		splitAmt[0] = String.valueOf(transferAmountD);
		splitAmt[1] = txnRefNumber;
		splitAmt[2] = paymentType;
		txnArray.add(splitAmt);
	}
	 
	public String createMessageID(String rgtn)
	{
		String result = "";
		try
		{
			char lastChar = rgtn.charAt(rgtn.length()-1);
			Logger.log("lastChar : "+lastChar, "RPTransactions.jsp", "RPTransactions", null, Logger.INFO);
			if(!Character.isDigit(lastChar))
			{
				//increment the ascii value of char and update it in RGTN value
				int asciiVal = (int)lastChar + 1;
				//Logger.log("ASCII value : "+asciiVal, "disbRouter.jsp", "disbRouter", null, Logger.INFO);
				char toAppend = (char)asciiVal;
				String val = rgtn.substring(0,rgtn.length()-1);
				//Logger.log("value after removing lastChar char : "+val, "disbRouter.jsp", "disbRouter", null, Logger.INFO);
				result = val+toAppend;
			}
			else
			{
				//add A to the start of the RGTN ....
				result = rgtn+"A";
			}
		}
		catch(Throwable t)
		{
			Logger.log("erorr occured at createMessageID() for rgtn : "+rgtn, "RPTransactions.jsp", "RPTransactions", t, Logger.CRITICAL);
		}
		return result;
	}
	 
	 private String getCalcualtedRedeemedPromoValue(TransactionDataObj txnDataObj) 
	 {
		if(null != txnDataObj.getTxnRedeemLoyaltyPoints() && !"".equals(txnDataObj.getTxnRedeemLoyaltyPoints()))
		{
			int insertResult = -1;
			String claimType = "D", custCategory = "N", currencyWorth = "1", comments = "Reedem Points", isActive = "Y", loyaltyType = "RED";
			
			String points = "";
			
			//LoyaltyController lylCntrl = new LoyaltyController(); 
			Loyalty loyalty = new Loyalty();
			
			String finalValues = "", promoValue = "0";
			
			if(Double.parseDouble(txnDataObj.getTxnRedeemLoyaltyPoints()) >= 0)
			{
				// get redeem category from getCategeryWiseLoyalyValues query
				try
				{
					ArrayList valueData = new ArrayList();
					
					valueData.add(txnDataObj.getSendGroupId());
					valueData.add(txnDataObj.getTxnRedeemLoyaltyPoints());
					valueData.add(txnDataObj.getSendUserId());
					valueData.add(txnDataObj.getSendUserId());
					
					try
					{
						finalValues = loyalty.getCategeryWiseLoyalyValues(valueData);
					}
					catch(Throwable t)
					{
						Logger.log("Error in getCategeryWiseLoyalyValues ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
					}
					
					try
					{
						if(finalValues.indexOf("|") > -1)
						{
							String promoValueString = finalValues.split("\\|")[4];
							
							if(promoValueString.indexOf("~") > -1)
							{
								promoValue = promoValueString.split("~")[1];
							}
							
							Logger.log(" Inside finalValues : " + finalValues + "\n userId : " + txnDataObj.getSendUserId(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
						}
						else
						{
							promoValue = "0.00";
							//validFlag  = "false";
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in parsing promoValueString ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
					}
					
					//user_info.addParam("reedemCategory",finalValues);
					
					//Logger.log(" finalValues : " + finalValues + "\n loginID : " + user_info.getLoginId() + "\n user_info.getParam(reedemPoints) : " + user_info.getParam("reedemPoints") + "\n user_info.getParam(reedemCategory) : " + user_info.getParam("reedemCategory") + "\n user_info.getParam(redeemRupee) : " +  user_info.getParam("redeemRupee"), "RPTransactions.java", "RPTransactions", null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in parsing finalValues ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
				}
				
				//user_info.addParam("reedemPoints",reedemPoints);
				//user_info.addParam("redeemRupee",""+promoValue);
			}
			
			return promoValue;
		}
		else
		{
			return "0";
		}
	}
	 
	public boolean checkAndUpdateLotPositions(TransactionDataObj txnObj, String rgtn, ArrayList<String> result, String txnType, String credenceDealId, String claimType, String remarks, String noopDay, String statmentId)
	{
		boolean flag = false;
		ArrayList resultData = new ArrayList();
		try
		{
			String p_remarks = "Cover Fund Entry";
			ArrayList<String> bookingData = new ArrayList<String>();
			bookingData.add(txnObj.getSendGroupId());//groupId
			bookingData.add(txnObj.getEntityId());//agencyId
			bookingData.add(txnObj.getBranchId());//p_branchId
			//bookingData.add(lotFundfData.get(8));//p_agentId
			bookingData.add(txnObj.getSendUserId());//p_agentId
			
			bookingData.add(txnObj.getSendCountryCode());//p_sendCntCode
			bookingData.add(txnObj.getSendCurrencyCode());//p_sendCurCode
			bookingData.add(txnObj.getRecvCountryCode());//p_recvCntCode
			bookingData.add(txnObj.getRecvCurrencyCode());//p_recvCurCode
			
			//bookingData.add("US");//p_intCntCode
			//bookingData.add("USD");//p_intCurCode
			bookingData.add(txnObj.getInterimCountryCode());//p_intCntCode
			bookingData.add(txnObj.getInterimCurrencyCode());//p_intCurCode
			
			bookingData.add(txnType);//p_txnType
			bookingData.add(rgtn);//p_uniqueRefno
			bookingData.add(credenceDealId);//p_credDealId
			bookingData.add(claimType);//p_claimType
			bookingData.add(remarks);//p_remarks
			bookingData.add(txnObj.getSendUserId());//p_updatedBy
			bookingData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//p_updBy_Ulid
			bookingData.add(txnObj.getTransactionAmount());//p_sendAmount
			
			bookingData.add(txnObj.getConversionRate());//p_credenceRate_S
			bookingData.add(txnObj.getInterimConversionRate());//p_credenceRate_I
			
			bookingData.add("");//p_sendInterimCreditFlag
			bookingData.add(noopDay);//p_noopDay
			bookingData.add(txnObj.getInterimSendAmount());//p_noopDay
			bookingData.add("");//p_sendInterimCreditFlag
			bookingData.add(statmentId == null ? "" : statmentId);//stmtId pass value in case of reverse entry
			
			Logger.log("Before calling proc data :"+bookingData, "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnObj.getSendGroupId());
			resultData = repository.checkAndUpdateBalance(bookingData, txnObj.getSendGroupId());
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateLotPosition", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnObj.getSendGroupId());
			flag = false;
		}
		
		Logger.log("Result of procedure :"+resultData+":", "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnObj.getSendGroupId());
		if(null != resultData && resultData.size() > 0)
		{
			try
			{
				String status = (String)resultData.get(0);
				result.addAll(resultData);
				if("S".equals(status))
					flag = true;
			}
			catch(Throwable t)
			{
				Logger.log("Error while checking procedure return value", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnObj.getSendGroupId());
				flag = false;
			}
		}
		
		return flag;
	}
	 
	public Map<String, String> getExpDeliveryDate(Map<String, String> userData)
	{	
		Map<String, String> expDelDate = new HashMap<>();
			
		int dueDay = 0,  dueHour = 0, dueDayAfterCutoff = 0, dueHourAfterCutoff = 0;
		boolean beforeCutOff = false; //boolean 
		ArrayList holidayList 	= new ArrayList();  //ArrayList 
		ArrayList holidayListIN = new ArrayList();  //ArrayList 
		String  bookingDate = "", processDate = "", cutoffTime = "";
		com.api.remitGuru.component.util.RGUtil rgutil1 = new com.api.remitGuru.component.util.RGUtil();
		SimpleDateFormat formatDate	= new SimpleDateFormat("yyyy-MM-dd HH:mm a");// HH:mm");
		if("ORACLE".equals(SQLRepository.getDatabaseType(userData.get("groupId"))))	{
			 formatDate	= new SimpleDateFormat("yyyy-MM-dd HH:mm");	
		}
		SimpleDateFormat formatTime	= new SimpleDateFormat("HH:mm");
		SimpleDateFormat formatDateTZ	= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm");
		
		bookingDate	= userData.get("bookingDate").equals("") ? formatDate.format(new java.util.Date()) : userData.get("bookingDate");
		Logger.log( "\n\n 5776 bookingDate ::  "+bookingDate, "RPTransactions.java", "RPTransactions", null, Logger.DEBUG, userData.get("groupId"));		
		String bookingTime = "", bookingDate_tz = "";
		String mandateType = userData.get("mandateType");
		
		//convert booking date to booking date TZ
		
		String timeZoneFrom = "India Standard Time";
		String timeZone_tz = "India Standard Time";
		String txnExpDeliveryDate_tz = "";
		
		try
		{
			bookingDate_tz = bookingDate;
			
			if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
				timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
			
			Logger.log("Debug1.1 timeZone_tz : " + CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ), "RPTransactions.java", "RPTransactions", null , Logger.INFO, userData.get("groupId"));
			
			bookingDate_tz = rgutil1.getTimeZoneWiseTime(timeZoneFrom, timeZone_tz, bookingDate, userData.get("groupId"));
			
			if(null != bookingDate_tz && !"".equals(bookingDate_tz))
			{
				Calendar cal1_tz = Calendar.getInstance();
				cal1_tz.setTime(formatDateTZ.parse(bookingDate_tz.split(" ")[0] + " " + bookingDate_tz.split(" ")[1]));
				bookingDate_tz = formatDate.format(cal1_tz.getTime());
			}
		}
		catch (Throwable t)
		{
			bookingDate_tz = bookingDate;
			Logger.log("Error1.1 in calculating timezone strBookingDate", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, userData.get("groupId"));
		}
		
		Logger.log("Debug1.1 bookingDate_tz : " + bookingDate_tz  + " bookingDate : " + bookingDate, "RPTransactions.java", "RPTransactions", null , Logger.INFO, userData.get("groupId"));
		
		
		try
		{
			java.util.Date bookingD =  formatDate.parse(""+bookingDate_tz);
			bookingTime = ""+ formatTime.format(bookingD);
		}		
		catch(Exception t)
		{
			Logger.log("Error in formatTime", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, userData.get("groupId"));
		}

		String getSendModeCode = userData.get("sendModeCode");
		String getProgramCode = userData.get("programCode");
		String accountVerified = userData.get("accountVerified");
		cutoffTime = userData.get("cutOffTime");
		String pageName = userData.get("pageName"); 

		SimpleDateFormat sdf12  = new SimpleDateFormat("yyyy-MM-dd");
		String strTodayDate 	= sdf12.format(new java.util.Date());
		ArrayList programCodeData = new ArrayList();
		
		try
		{
			programCodeData= getProgramCodeDetails(userData.get("groupId"), userData.get("sendCountryCode"), userData.get("sendCurrencyCode"), getSendModeCode, getProgramCode);
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getProgramCodeDetails", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, userData.get("groupId"));
		}
		if(programCodeData != null && programCodeData.size() > 0)
		{
			String [] programCodeArray = (String[])programCodeData.get(0);
			
			cutoffTime 	= (programCodeArray[0] == null ? "" : programCodeArray[0]);
			dueDay 		= Integer.parseInt("" + (programCodeArray[1]));
			dueHour 	= Integer.parseInt("" + (programCodeArray[2]));
			dueDayAfterCutoff 	= dueDay + 1;
			dueHourAfterCutoff 	= dueHour;
		}	
	
		Logger.log(" pageName : " + pageName + " cutoffTime : " + cutoffTime + "\n dueDay : " + dueDay + " dueHour :  " + dueHour + " dueDayAfterCutoff : " + dueDayAfterCutoff +  " dueHourAfterCutoff :  " + dueHourAfterCutoff , "RPTransactions.java", "RPTransactions", null, Logger.INFO, userData.get("groupId"));
		Logger.log("\n\n 5853 pageName : " + pageName + " cutoffTime : " + cutoffTime + "\n dueDay : " + dueDay + " dueHour :  " + dueHour + " dueDayAfterCutoff : " + dueDayAfterCutoff +  " dueHourAfterCutoff :  " + dueHourAfterCutoff , "RPTransactions.java", "RPTransactions", null, Logger.DEBUG, userData.get("groupId"));
		//dueDay = 2;

		if(!cutoffTime.equals(""))
		{
			Calendar calT1 = Calendar.getInstance(); //Calendar
			
			// Set time of calendar to booking date 
			calT1.set(Calendar.HOUR_OF_DAY, Integer.parseInt("" + bookingTime.split(":")[0]));
			calT1.set(Calendar.MINUTE, Integer.parseInt("" + bookingTime.split(":")[1]));
			calT1.set(Calendar.SECOND, 00);
			calT1.set(Calendar.MILLISECOND, 000);

			Calendar calT = Calendar.getInstance(); 
			// Set time of calendar to cut off time
			calT.set(Calendar.HOUR_OF_DAY, Integer.parseInt("" + cutoffTime.split(":")[0]));
			calT.set(Calendar.MINUTE, Integer.parseInt("" + cutoffTime.split(":")[1]));
			calT.set(Calendar.SECOND, 59);
			calT.set(Calendar.MILLISECOND, 999);
			 
			// Check if current time is after 18:00 today
			boolean afterCutOff = calT1.after(calT);
			 
			if (afterCutOff)
			{
				dueDay = dueDayAfterCutoff;
				dueHour = dueHourAfterCutoff;
			}
			else
				beforeCutOff = true;

			 Logger.log(" cutoffTime : " + cutoffTime + " \n bookingDate :  " + bookingDate + "\n bookingTime : " + bookingTime + "\n beforeCutOff : " + beforeCutOff, "RPTransactions.java", "RPTransactions", null, Logger.INFO, userData.get("groupId"));
			 Logger.log("\n\n 5885 cutoffTime : " + cutoffTime + " \n bookingDate :  " + bookingDate + "\n bookingTime : " + bookingTime + "\n beforeCutOff : " + beforeCutOff, "RPTransactions.java", "RPTransactions", null, Logger.DEBUG, userData.get("groupId"));
			
		}
		
		/*if(getSendModeCode.equals("CIP") && getProgramCode.startsWith("FER"))
			dueDay = 2;

		if(getSendModeCode.equals("CIP") && getProgramCode.equals("FERINST"))
		{
			dueDay = 0;
			dueHour = 1;
		}

		if((getSendModeCode.equals("ACH") || getSendModeCode.equals("PAD")) && getProgramCode.equals("FERINST"))
		{
			dueDay = 0;
			dueHour = 1;
		}*/

		//if((getSendModeCode.equals("ACH") || getSendModeCode.equals("PAD")) && getProgramCode.equals("FER"))
		if((getSendModeCode.equals("ACH") || getSendModeCode.equals("PAD")) && getProgramCode.startsWith("FER"))
		{
			if(accountVerified.equals("N"))
				dueDay = dueDay + 3;
		}
		
		RGUser rgUser = new RGUser();
		
		try
		{
			holidayList = rgUser.getHolidays(userData.get("sendCountryCode"), (userData.get("groupId") == null ? "RG" : userData.get("groupId")));
			holidayListIN = rgUser.getHolidays(userData.get("recvCountryCode"), (userData.get("groupId") == null ? "RG" : userData.get("groupId")));
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling getHolidays", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, userData.get("groupId"));
		}

		holidayList.addAll(holidayListIN);
		Logger.log("\n\n 5924 holidayList : " + holidayList, "RPTransactions.java", "RPTransactions", null, Logger.DEBUG, userData.get("groupId"));
		String groupId =  userData.get("groupId");

		
		// if balance is present then keep as it is else add one day to ExpDeliveryDate		
		if("TXNREVIEW".equals(pageName))
		{
			boolean hasSufficientBalance = false; 
			
			try {
				String amountToCheck = userData.get("amount");
				
				if (amountToCheck != null && !amountToCheck.isEmpty()) {
					
					//HashMap<String, BigDecimal> mandateAccNoBalanceMap = new HashMap<>();
					HashSet<String> mandateAccNoList = getGroupCountryWiseMandte(groupId, "IFT");
					DisbUtil2 disbUtil = new DisbUtil2();
	
					BigDecimal amountToTransfer = new BigDecimal(userData.get("amount"));
					
					for (String mandateAccNo : mandateAccNoList) {
						BigDecimal accNoBal = disbUtil.getAccountNumberBalance(groupId, "IFT", mandateAccNo);
						// mandateAccNoBalanceMap.put(mandateAccNo, accNoBal);
						if (accNoBal.compareTo(amountToTransfer) >= 0) {
							hasSufficientBalance = true;
							break;
						}
					}
					
					// if balance is not sufficient then add one day
					if (!hasSufficientBalance) {
						/*Calendar calendar = Calendar.getInstance();
						calendar.setTime(formatDate.parse(bookingDate));
						calendar.add(Calendar.DATE, 1);
						bookingDate = formatDate.format(calendar.getTime());*/
						
						dueDay = dueDay + 1;
					}
				}
			} catch (Exception e) {
				Logger.log("Error in calculating txnExpDeliveryDate", "RPTransactions.java", "RPTransactions", e, Logger.CRITICAL, groupId);
			}
			
			Logger.log(" pageName : " + pageName + " hasSufficientBalance : " + (hasSufficientBalance), "RPTransactions.java", "RPTransactions", null, Logger.INFO, userData.get("groupId"));
		}
		
		try 
		{
			if(beforeCutOff)
			{
				if("NEFT".equals(mandateType) && "IUK".equals(userData.get("groupId")) && getProgramCode.startsWith("FERINST"))
					dueHour = dueHour + 2;
				
				Calendar cal1 = Calendar.getInstance();
				cal1.setTime(formatDate.parse(bookingDate));
				cal1.add(Calendar.DATE, -1);
				String actualDate = formatDate.format(cal1.getTime());
				//processDate = rgutil1.calculateProcessingDate(actualDate,1,false,false,holidayList,userData.get("groupId"));
				processDate = calculateProcessingDate(userData.get("groupId"), actualDate,dueDay+1,dueHour,false,false,holidayList);
				
				Logger.log("processDate beforeCutoff : "+processDate, "RPTransactions.java", "RPTransactions", null, Logger.INFO, userData.get("groupId"));
				
				//processDate = processDate.split(" ")[0];
				//processDate = processDate + " 01:00 PM";    //2018-09-25 09:05 PM
			}
			else
			{
				processDate = calculateProcessingDate(userData.get("groupId"), bookingDate,dueDay,dueHour,false,false,holidayList);
				
				//processDate = processDate.split(" ")[0];
				//processDate = processDate + " 11:00 AM";    //2018-09-25 09:05 PM
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in calculating strBookingDate", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, userData.get("groupId"));
		}
				
		String txnExpDeliveryDate = "", getTxnBookedData = "", txnBookingDate = "";
		
		txnExpDeliveryDate = processDate;
		String UKTimeZone = "GMT";
		
		try 
		{
			if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
				timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
			
			Logger.log("Debug1 timeZone_tz : " + CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ), "API_Transactions.jsp", "Transactions", null , Logger.INFO, userData.get("groupId"));
			
			txnExpDeliveryDate_tz = rgutil1.getTimeZoneWiseTime(timeZoneFrom, timeZone_tz, txnExpDeliveryDate, userData.get("groupId"));
			
			SimpleDateFormat formatDateGMT	= null;			
			
			if("+01:00".equals(txnExpDeliveryDate_tz.split(" ")[2]))
			{
				formatDateGMT = new SimpleDateFormat("dd/MM/yyyy, HH:mm 'BST'");
				UKTimeZone = "BST";
			}
			else
			{
				formatDateGMT = new SimpleDateFormat("dd/MM/yyyy, HH:mm 'GMT'");// HH:mm"); new SimpleDateFormat("dd/MM/yyyy, HH:mm 'GMT'");
				UKTimeZone = "GMT";
			}
			
			if(null != txnExpDeliveryDate_tz && !"".equals(txnExpDeliveryDate_tz))
			{
				Calendar cal1_tz = Calendar.getInstance();
				cal1_tz.setTime(formatDateTZ.parse(txnExpDeliveryDate_tz.split(" ")[0] + " " + txnExpDeliveryDate_tz.split(" ")[1]));
				if("IUK".equals( userData.get("groupId")))
				{
					txnExpDeliveryDate_tz = formatDateGMT.format(cal1_tz.getTime());
					
					//SimpleDateFormat formatDateGMT1	= new SimpleDateFormat("dd/MM/yyyy, HH:mm z");// HH:mm");
					//Logger.log("formatDateGMT.format(cal1_tz.getTime()); " + formatDateGMT.format(cal1_tz.getTime()), "RPTransactions.java", "RPTransactions", null, Logger.INFO, userData.get("groupId"));
				}
				else
					txnExpDeliveryDate_tz = formatDate.format(cal1_tz.getTime());
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in calculating timezone strBookingDate", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, userData.get("groupId"));
		}		
		
		if(!beforeCutOff && "IUK".equals( userData.get("groupId")))
		{
			txnExpDeliveryDate_tz = txnExpDeliveryDate_tz.split(" ")[0];
			txnExpDeliveryDate_tz = txnExpDeliveryDate_tz + " 11:00 " + UKTimeZone;    //2018-09-25 09:05 PM
		}		
		else if(beforeCutOff && (dueDay > 0) && "IUK".equals( userData.get("groupId")))
		{
			txnExpDeliveryDate_tz = txnExpDeliveryDate_tz.split(" ")[0];
			txnExpDeliveryDate_tz = txnExpDeliveryDate_tz + " 11:00 " + UKTimeZone;    //2018-09-25 09:05 PM
		}
		
		expDelDate.put("txnExpDeliveryDate",txnExpDeliveryDate);//txnExpDeliveryDate);
		expDelDate.put("getTxnBookedData",bookingDate); //getTxnBookedData);
		expDelDate.put("dueDay", "" + dueDay);
		expDelDate.put("dueHour", "" + dueHour);
		expDelDate.put("beforeCutOff", "" + beforeCutOff);
		expDelDate.put("txnExpDeliveryDate_tz",txnExpDeliveryDate_tz);
		
		Logger.log(" txnExpDeliveryDate : " + txnExpDeliveryDate + "\n getTxnBookedData : " + getTxnBookedData + "\n timezone : " + timeZone_tz + "\n txnExpDeliveryDate_tz : " + txnExpDeliveryDate_tz+ " processDate :" + processDate, "RPTransactions.java", "RPTransactions", null, Logger.INFO, userData.get("groupId"));
		Logger.log("\n\n 6061 txnExpDeliveryDate : " + txnExpDeliveryDate + "\n getTxnBookedData : " + getTxnBookedData + "\n timezone : " + timeZone_tz + "\n txnExpDeliveryDate_tz : " + txnExpDeliveryDate_tz+ " processDate :" + processDate, "ExchangeRate2.java","Transactions", null, Logger.DEBUG, userData.get("groupId"));
		return expDelDate;
	}
	
	public String calculateProcessingDate(String groupId, String date, int n, int h, boolean includeSunday, boolean includeSaturday, ArrayList holidays)
	{
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm a");//HH:mm);
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))	{
			sdf	= new SimpleDateFormat("yyyy-MM-dd HH:mm");	
		}
		
		if(groupId!=null && "ALN".equals(groupId))
		{
			includeSunday=true;
			includeSaturday=true;
		}
		
		String actualDate = "";

		Calendar cal = Calendar.getInstance();
		
		try
		{
			cal.setTime(sdf.parse(date));
			if(n > 0)
			{
				l1: while(n > 0)
				{
					cal.add(Calendar.DATE, 1);
					
					actualDate = sdf.format(cal.getTime());
					actualDate = actualDate.split(" ")[0];
					
					//Logger.log(" actualDate : 1" + actualDate, logName + ".jsp", logName, null, Logger.INFO);
					
					if(holidays != null && holidays.size() > 0)
					{
						for(int k=0; k<holidays.size(); k++)
						{
							//if(!(n > 1 && ((String[])holidays.get(k))[1].equals("IN"))) //only 4th day holiday in INDIA will be considered in processing.
							//{
								if(actualDate.equals(((String[])holidays.get(k))[0]))
								{
									continue l1;
								}
							//}
						}
					}
		
					if(includeSunday && !includeSaturday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY)
						n--;
					}
					else if(includeSaturday && !includeSunday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n--;
					}
					else if(includeSaturday && includeSunday)
					{
						n--;
					}
					else
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n--;
					}
				}
			}
			else if(n < 0)
			{
				l1: while(n < 0)
				{
					cal.add(Calendar.DATE, -1);
		
					actualDate = sdf.format(cal.getTime());
					actualDate = actualDate.split(" ")[0];
					
					Logger.log(" actualDate 2: " + actualDate, "API_Transactions.java", "Transactions", null, Logger.INFO);
					
					if(holidays != null && holidays.size() > 0)
					{
						for(int k=0; k<holidays.size(); k++)
						{
							//if(!(n < 1 && ((String[])holidays.get(k))[1].equals("IN"))) //only 4th day holiday in INDIA will be considered in processing.
							//{
								if(actualDate.equals(((String[])holidays.get(k))[0]))
								{
									continue l1;
								}
							//}
						}
					}
		
					if(includeSunday && !includeSaturday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY)
						n++;
					}
					else if(includeSaturday && !includeSunday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n++;
					}
					else if(includeSaturday && includeSunday)
					{
						n++;
					}
					else
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n++;
					}
				}
			}
			
			cal.add(Calendar.HOUR,h);
		}
		catch(Throwable t)
		{
			Logger.log("Error in calculateProcessingDate", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
		}
		return sdf.format(cal.getTime());
	}
	
	public HashSet<String>  getGroupCountryWiseMandte(String groupId, String mandateType)
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		HashSet<String> mandateAccNoList= new HashSet<>();
		
		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		countryCode,	    ");
		query.append("		mandateCode,		");
		query.append("		accountNo			");
		query.append(" FROM						");
		query.append("		GroupCountryMandate ");
		query.append(" WHERE 					");
		query.append("	   groupId = ?	    	");
		query.append(" AND mandateCode = ?	    ");
		query.append(" AND isActive = 'Y'	    ");

		params.add(groupId);
		paramTypes.add(0);
		
		params.add(mandateType);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryList", "RPTransactions.jsp", "RPTransactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		if(null != result )
		{
			for(int i=0; i<result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
//				String grpId 	= temp[0];
//				String cntCode 	= temp[1];
//				String mandate	= temp[2];
				String accNo	= temp[3];
				mandateAccNoList.add(accNo);			
			}
		}
		
		Logger.log("Mandate Accno map :"+ " mandateAccNoList :"+mandateAccNoList+": " +":", "RPTransactions.jsp", "RPTransactions", null, Logger.INFO, groupId);
		
		return mandateAccNoList;
	}
	
	public String calculateProcessingDate(String date, int n, int h, boolean includeSunday, boolean includeSaturday, ArrayList holidays)
	{
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a");//HH:mm);
		String actualDate = "";

		Calendar cal = Calendar.getInstance();
		
		try
		{
			cal.setTime(sdf.parse(date));
			if(n > 0)
			{
				l1: while(n > 0)
				{
					cal.add(Calendar.DATE, 1);
					
					actualDate = sdf.format(cal.getTime());
					actualDate = actualDate.split(" ")[0];
					
					//Logger.log(" actualDate : 1" + actualDate, logName + ".jsp", logName, null, Logger.INFO);
					
					if(holidays != null && holidays.size() > 0)
					{
						for(int k=0; k<holidays.size(); k++)
						{
							if(!(n > 1 && ((String[])holidays.get(k))[1].equals("IN"))) //only 4th day holiday in INDIA will be considered in processing.
							{
								if(actualDate.equals(((String[])holidays.get(k))[0]))
								{
									continue l1;
								}
							}
						}
					}
		
					if(includeSunday && !includeSaturday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY)
						n--;
					}
					else if(includeSaturday && !includeSunday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n--;
					}
					else if(includeSaturday && includeSunday)
					{
						n--;
					}
					else
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n--;
					}
				}
			}
			else if(n < 0)
			{
				l1: while(n < 0)
				{
					cal.add(Calendar.DATE, -1);
		
					actualDate = sdf.format(cal.getTime());
					actualDate = actualDate.split(" ")[0];
					
					Logger.log(" actualDate 2: " + actualDate, "RPTransactions.java", "RPTransactions", null, Logger.INFO);
					
					if(holidays != null && holidays.size() > 0)
					{
						for(int k=0; k<holidays.size(); k++)
						{
							//if(!(n < 1 && ((String[])holidays.get(k))[1].equals("IN"))) //only 4th day holiday in INDIA will be considered in processing.
							//{
								if(actualDate.equals(((String[])holidays.get(k))[0]))
								{
									continue l1;
								}
							//}
						}
					}
		
					if(includeSunday && !includeSaturday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY)
						n++;
					}
					else if(includeSaturday && !includeSunday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n++;
					}
					else if(includeSaturday && includeSunday)
					{
						n++;
					}
					else
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n++;
					}
				}
			}
			
			cal.add(Calendar.HOUR,h);
		}
		catch(Throwable t)
		{
			Logger.log("Error in calculateProcessingDate", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
		}
		return sdf.format(cal.getTime());
	}
	
	public ArrayList getProgramCodeDetails(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer qry 				= new StringBuffer();

		qry.append(" SELECT								");
		qry.append("	cutoffTime,						");
		qry.append("	dueDay,							");
		qry.append("	dueHour							");
		qry.append(" FROM								");
		qry.append("	GrpCntCurSendModeProgram		");
		qry.append(" WHERE								");
		qry.append(" 	groupId 		= ?				");
		qry.append(" AND countryCode 	= ?				");
		qry.append(" AND currencyCode 	= ?				");
		qry.append(" AND sendModeCode 	= ?				");
		qry.append(" AND programCode	= ?				");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(qry, params, paramTypes, groupId);
			Logger.log( "\n\n 6099 getProgramCodeDetails :: \n qry : "+qry+"\n params : "+params+"\n recordData : "+recordData, "RPTransactions.java","RPTransactions", null, Logger.DEBUG, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProgramCodeDetails", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
		}
		
		return recordData;
	}
	
	
	
	public void postTransactionActivity(TransactionDataObj txnDataObj) 
	{
		
		// start for redeem loyalty points  in txn loyalty points details
		
		if(null != txnDataObj.getTxnRedeemLoyaltyPoints() && !"".equals(txnDataObj.getTxnRedeemLoyaltyPoints()))
		{
			int insertResult = -1;
			String claimType = "D", custCategory = "N", currencyWorth = "1", comments = "Reedem Points", isActive = "Y", loyaltyType = "RED";
			
			String points = "";
			
			Loyalty loyalty = new Loyalty(); 
			
			String finalValues = "", promoValue = "";
			
			if(Double.parseDouble(txnDataObj.getTxnRedeemLoyaltyPoints()) >= 0)
			{
				// get redeem category from getCategeryWiseLoyalyValues query
				try
				{
					ArrayList valueData = new ArrayList();
					
					valueData.add(txnDataObj.getSendGroupId());
					valueData.add(txnDataObj.getTxnRedeemLoyaltyPoints());
					valueData.add(txnDataObj.getSendUserId());
					valueData.add(txnDataObj.getSendUserId());
					
					try
					{
						finalValues = loyalty.getCategeryWiseLoyalyValues(valueData);
					}
					catch(Throwable t)
					{
						Logger.log("Error in getCategeryWiseLoyalyValues ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
					}
					
					try
					{
						if(finalValues.indexOf("|") > -1)
						{
							String promoValueString = finalValues.split("\\|")[4];
							
							if(promoValueString.indexOf("~") > -1)
							{
								promoValue = promoValueString.split("~")[1];
							}
							
							Logger.log(" Inside finalValues : " + finalValues + "\n userId : " + txnDataObj.getSendUserId(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
						}
						else
						{
							promoValue = "0.00";
							//validFlag  = "false";
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in parsing promoValueString ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
					}
					
					//user_info.addParam("reedemCategory",finalValues);
					
					//Logger.log(" finalValues : " + finalValues + "\n loginID : " + user_info.getLoginId() + "\n user_info.getParam(reedemPoints) : " + user_info.getParam("reedemPoints") + "\n user_info.getParam(reedemCategory) : " + user_info.getParam("reedemCategory") + "\n user_info.getParam(redeemRupee) : " +  user_info.getParam("redeemRupee"), "RPTransactions.java", "RPTransactions", null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in parsing finalValues ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
				}
				
				//user_info.addParam("reedemPoints",reedemPoints);
				//user_info.addParam("redeemRupee",""+promoValue);
				
				//Logger.log(" promoCode : " + promoCode + "\n promoType : " + promoType + "\n promoValue : " + promoValue + "\n user_info.addParam(reedemPoints : " + user_info.getParam("reedemPoints") + "\n user_info.addParam(reedemCategory : " + user_info.getParam("reedemCategory") + "\n user_info.addParam(redeemRupee : " + user_info.getParam("redeemRupee"), "RPTransactions.java", "RPTransactions", null, Logger.INFO);
				
				if(finalValues != null && !finalValues.equals(""))
				{
					String reedemCategory = finalValues;

					Logger.log("reedemCategory : "+ reedemCategory + "\n for rgtn : " + txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());

					if(reedemCategory.indexOf("|") > -1)
					{
						String[] redeemSlab = reedemCategory.split("\\|");
						
						for(int i = 0; i < redeemSlab.length; i++ )
						{
							custCategory = (redeemSlab[i]).split("~")[0];
							points = (redeemSlab[i]).split("~")[1];
							currencyWorth = "";
							
							if(Double.parseDouble(points) > 0 && custCategory.length() < 2)
							{
								if(custCategory.equals("G"))
								{
									currencyWorth = "2";
								}
								else if(custCategory.equals("S"))
								{
									currencyWorth = "1.5";
								}
								else if(custCategory.equals("B"))
								{
									currencyWorth = "1.25";
								}
								else if(custCategory.equals("N"))
								{
									currencyWorth = "1";
								}
								
								/*claimTypeEx 	= claimType;
								custCategoryEx  = custCategory;
								currencyWorthEx = currencyWorth;
								loyaltyTypeEx 	= loyaltyType;*/
									
								ArrayList insertData = new ArrayList();
								insertData.add(txnDataObj.getRgtn()); //0
								insertData.add(txnDataObj.getSendGroupId()); //1
								insertData.add(txnDataObj.getSendUserId()); //2
								insertData.add(txnDataObj.getSendLoginId()); //3
								insertData.add(txnDataObj.getSendRoleId()); //4
								insertData.add(points); //5
								insertData.add(claimType); //6
								insertData.add(custCategory); //7
								insertData.add(currencyWorth); //8
								insertData.add(txnDataObj.getTransactionAmount()); //9
								insertData.add(txnDataObj.getTransactionDestinationAmount()); //10
								insertData.add(txnDataObj.getRecvCountryCode()); //11
								insertData.add(txnDataObj.getRecvCurrencyCode()); //12
								insertData.add(comments); //13
								insertData.add(isActive); //14
								insertData.add(txnDataObj.getSendUserId()); //15
								insertData.add(txnDataObj.getSendUserId()); //16
								insertData.add(loyaltyType); //17
								
								try
								{
									insertResult = loyalty.addTxnLoyaltyDtls(insertData);
								}
								catch(Throwable t)
								{
									Logger.log("Error in addTxnLoyaltyDtls for rgtn : " + txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
								}
								
								if(insertResult != -1 )
								{
									//user_info.addParam("totalPointsBalance","0.0");
									Logger.log("insert successful in addTxnLoyaltyDtls for rgtn : " + txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
								}
								else
								{
									Logger.log("insert fail in addTxnLoyaltyDtls for rgtn : " + txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
								}
							}
							else
							{
								Logger.log("invalid custCategory : reedemCategory : "+ reedemCategory + "\n for rgtn : "+txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
							}
						}
					}
				}
			}	

			//need to check promoCode logic
			if(txnDataObj.getPromoCode().indexOf(",LPREEDEM,") > -1 && !("").equals(promoValue))
			{
				PromoCode promo = new PromoCode(); 
				int updPromoBene = -1;
				ArrayList updateData = new ArrayList();
			
				//Logger.log(" redeemRupee : " + user_info.getParam("redeemRupee") + "\n for rgtn : " + rgtn + "\n promoCode : " + txnController.txnDataObj.getPromoCode(), "RPTransactions.java", "RPTransactions", null, Logger.INFO);
				
				//update final extra rupees promovalue in promoBenefits
				
				updateData.add(txnDataObj.getSendGroupId()); //0
				updateData.add(txnDataObj.getRgtn()); //1
				updateData.add(promoValue); //2
				updateData.add("LPREEDEM"); // 3
				
				try
				{
					updPromoBene = promo.updatePromoBenefitsReedemRupee(updateData);
				}
				catch(Throwable t)
				{
					Logger.log("Error in updatePromoBenefitsReedemRupee for rgtn : " + txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
				}
				
				if(updPromoBene != -1 )
				{
					Logger.log("Update successful in updatePromoBenefitsReedemRupee for rgtn : " + txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
				}
				else
				{
					Logger.log("Update fail in updatePromoBenefitsReedemRupee for rgtn : " + txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
				}
			}
		}
		
		// end for redeem loyalty points  in txn loyalty points details
		
		// start loyalty points earned addition in txn loyalty points details
		
		if(null != txnDataObj.getTxnEarnedLoyaltyPoints() && !"".equals(txnDataObj.getTxnEarnedLoyaltyPoints()))
		{
			int insertResult = -1;
			String claimType = "C", custCategory = "N", currencyWorth = "1", comments = "Earn Points", isActive = "Y", loyaltyType = "ERN";
			ArrayList insertData = new ArrayList();
			
			Loyalty loyalty = new Loyalty(); 
			//todo get loaylty category from table
			
			ArrayList loyaltyCategory	 = new ArrayList();
			
			try
			{
				loyaltyCategory =  loyalty.getLoyaltyType(txnDataObj.getSendGroupId(),txnDataObj.getSendUserId(),txnDataObj.getSendUserId());
			}
			catch(Throwable t)
			{
				Logger.log(" Error in getLoyaltyType : " + t, "RPTransactions.java", "RPTransactions", null, Logger.CRITICAL);
			}
			
			if(loyaltyCategory != null && loyaltyCategory.size() > 0)
			{
				String[] temp = (String [])loyaltyCategory.get(0);
				
				custCategory = (temp[0] == null ? "" : temp[0]);
				currencyWorth = (temp[1] == null ? "" : temp[1]);
				String rank = (temp[2] == null ? "0" : temp[2]);
				
			}
			
			//end loyalty Type
			
			String points = txnDataObj.getTxnEarnedLoyaltyPoints() == null ? "0" : txnDataObj.getTxnEarnedLoyaltyPoints();
			
			insertData.add(txnDataObj.getRgtn()); //0
			insertData.add(txnDataObj.getSendGroupId()); //1
			insertData.add(txnDataObj.getSendUserId()); //2
			insertData.add(txnDataObj.getSendUserId()); //3
			insertData.add(txnDataObj.getSendRoleId()); //4
			insertData.add(points); //5
			insertData.add(claimType); //6
			insertData.add(custCategory); //7
			insertData.add(currencyWorth); //8
			insertData.add(txnDataObj.getTransactionAmount()); //9
			insertData.add(txnDataObj.getTransactionDestinationAmount()); //10   //  change if promo apply
			insertData.add(txnDataObj.getRecvCountryCode()); //11
			insertData.add(txnDataObj.getRecvCurrencyCode()); //12
			insertData.add(comments); //13
			insertData.add(isActive); //14
			insertData.add(txnDataObj.getSendUserId()); //15
			insertData.add(txnDataObj.getSendUserId()); //16
			insertData.add(loyaltyType); //17
			insertData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId //18
			
			try
			{
				insertResult = loyalty.addTxnLoyaltyDtls(insertData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in addTxnLoyaltyDtls for rgtn : " + txnDataObj.getRgtn(),"RPTransactions.java", "RPTransactions", t, Logger.CRITICAL, txnDataObj.getSendGroupId());
			}
			
			if(insertResult != -1 )
			{
				Logger.log("Update successful in addTxnLoyaltyDtls for rgtn : " + txnDataObj.getRgtn(),"RPTransactions.java", "RPTransactions", null, Logger.INFO, txnDataObj.getSendGroupId());
			}
			else
			{
				Logger.log("Update fail in addTxnLoyaltyDtls for rgtn : " + txnDataObj.getRgtn(), "RPTransactions.java", "RPTransactions", null, Logger.INFO,txnDataObj.getSendGroupId());
			}
		}
		
		// end loyalty points earned addition in txn loyalty points details
		
		//Agent Module
		//Balance and statement entry
		
		//Outward
		//Insert certain data in additional tables and update current tables
		
	}
	
	public ArrayList getExchangeRateData(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		if("ORACLE".equals(SQLRepository.getDatabaseType((String) accInfo.get(0))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String) accInfo.get(0))) )
			query.append(" SELECT						");
		else
			query.append(" SELECT TOP 1					");
		
		query.append("		conversionRate,			 		");
		query.append("		totalspread,			 		");
		query.append("		flatPercFlag,			 		");
		query.append("		outwardFlag				 		");
		query.append(" FROM							 		");
		query.append("		GroupCurrencyRate				");
		query.append(" WHERE					     		");
		query.append("		groupId 			= ?		    ");
		query.append(" AND	sendCountryCode 	= ?		    ");
		query.append(" AND	sendCurrencyCode 	= ?       	");
		query.append(" AND	recvCountryCode 	= ?       	");
		query.append(" AND	recvCurrencyCode 	= ?      	");
		query.append(" AND	sendModeCode 		= ?       	");
		query.append(" AND	programCode 		= ?       	");
		query.append(" AND	isActive 			='Y'        ");
		query.append(" AND	recordStatus   	 	= 'A'     	");
		query.append(" ORDER BY updatedDate ASC         	");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String) accInfo.get(0))))
			query.append("  FETCH FIRST 1 rows only   	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String) accInfo.get(0))))
			query.append("  LIMIT 1  	");

		params.add((String) accInfo.get(0));//groupId
		paramTypes.add(0);
		params.add((String) accInfo.get(1));//sendCountryCode
		paramTypes.add(0);
		params.add((String) accInfo.get(2));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String) accInfo.get(3));//recvCountryCode
		paramTypes.add(0);
		params.add((String) accInfo.get(4));//recvCurrencyCode
		paramTypes.add(0);
		params.add((String) accInfo.get(5));//sendModeCode
		paramTypes.add(0);
		params.add((String) accInfo.get(6));//programCode
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryDetails", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL,(String) accInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
}
