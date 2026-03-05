/*
 * @(#)TransactionQuery.java	04-June-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
//import com.api.remitGuru.component.controller.TransactionHandlerBean;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
/**
*  Class Name:			TransactionQuery

*  Class Description:	This class use to manage TransactionQuery details.

*  Methods List:  
  
    public int getTransactionCount(String groupId, String loginId);
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn);
	
	public ArrayList getTransactionList(ArrayList txnListData);
	
	public ArrayList getTransactionACHDetails(String rgtn, String groupId);
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode);
    
    public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode);
    
    public ArrayList getTransactionDetailsList(String groupId, String loginId, String rgtn, String receiver, String status, String fromDate, String toDate);
    
    public ArrayList getSenderLastTxnDetail(ArrayList txnCorridorData);
    
    public ArrayList getSenderLastTxnStatus(ArrayList txnCorridorData);
    
    public int getDownloadFileId(ArrayList txnData);
    
    public ArrayList getDownloadFilesList(ArrayList fileInfo);
    
    public ArrayList getTransactionStatusHistoryDetails(String rgtn, String groupId);
    
    public ArrayList getTraceNo(String rgtn, String groupId);
    
    public int updateCustomerTraceNo(ArrayList traceData);
    
    public ArrayList getTxnAmtCollectionStatusDetails(String groupId, String rgtn,String status,String dateFrom,String dateTo, String sendCountryCode, String sendCurrencyCode);
    
    public int updateTxnCollStatus(ArrayList statusData);
    
    public ArrayList getRiskStatusComments(String rgtn, String groupId);
    
    public int updateTxnAmtCollectionStatus(ArrayList txnData);
    
    public ArrayList getTxnAmtCollectionStatus(String rgtn);
    
	public int getProcessedTransactionCount(String groupId, String loginId, Integer statusCodeFrom, Integer statusCodeTo);
    
    public ArrayList getTransactionReportDetails(ArrayList transactionValues);
    
    public ArrayList getTransactionTechnicalDetails(String sendGroupId, String sendCountryCode,String dateFrom,String dateTo);
	
	public ArrayList getTransactionKycDetail(String groupId, String countryCode ,String dateFrom,String dateTo);
	
	public ArrayList getLendProtectResponseDetails(ArrayList lendProtectInfo);
	
	public ArrayList getMobileResponseDetails(ArrayList mobileInfo);

	public ArrayList getSmsList(String groupId,String dateFrom,String dateTo,String loginId,String userId,String sendFlag,String mobile,String selectedEventType);
	
	public ArrayList getTxnDetails(String rgtn, String strGroupId);
	
	public ArrayList getAmtArrivedMTD(String groupId, String sendCountryCode);

	public ArrayList getScheduleRecurringDetails(ArrayList schRecData);
	
	public ArrayList getFIRCData(ArrayList fircData);
	
	public ArrayList getTxnRefNo(String rgtn, String groupId);
	
	public ArrayList getRGTNFromRefNo(String refNo, String groupId);

	public ArrayList getRGTN(String rgtn, String groupId);
	
	public ArrayList getTxnDetails_1(ArrayList txnInfo);
	
	public int updateTransactionStatus(ArrayList txnInfo);
   
   	public int addUpdateTransactionNotes(ArrayList notesData);
   	
   	public int updateTransactionNotes(ArrayList notesData);
   	
   	public ArrayList getTransactionNotes(ArrayList notesData);
   	
   	public String getFXConversion(ArrayList fxData);
   	
   	public HashMap getTxnNotesList(String rgtnList, String loginIdList, String groupId);
   	
   	public ArrayList getTransactionNotesHistory(ArrayList notesData);
   	
   	public int updateTxnPurpose(ArrayList lstTransactionUpdateList);

	public ArrayList getSender1stTxn(ArrayList txnCorridorData);
	
	public ArrayList getRequestMoneyDetails(String rmId, String groupId);
	
	public int updateUserTransactionStatus(String rgtn, String groupId);
	
	public int updateKotakUserStatus(ArrayList kotakUserData);
	
	public ArrayList txnRiskScoreData(String groupId, String rgtn);
	
	public ArrayList getSenderDtls(String groupId,String loginId, String userId)
	
	public int insertTransactionLimitDetails(ArrayList txnLimitData)
	
	public int addUserOTPDetails(ArrayList otpInfo);
	
	public int addTxnAcceptanceStatus(ArrayList txnStatus);
	
	public int updateUserOTPDetails(String url, String groupId,String userId,int ulId);
	
	public int updateTxnDetails(ArrayList formData);
	
	public String isNickNameExist(ArrayList txnData);
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit);
	
	public ArrayList getRgtnStatus(String rgtn, String groupId);
	
	public ArrayList getRequestMoneyRecv(String rmId, String groupId);
	
	public ArrayList getTransactionStatusLimit(ArrayList txnLimit);
	
	public int modifySocialMediaDetails(String status, String rmId, String groupId);
	
	public int insertTxnAmtCollectionStatus(ArrayList txnData);
	
	public ArrayList getSsoFlagDtls(String groupId, String userId, String loginId);
	
	public boolean isACHAccountStatusActive(ArrayList listData);
	
	public ArrayList getWeightBasedRate(ArrayList txnData);
	
	public int insertGlobalPay(ArrayList txnData);
	
	public int scheduleTransaction(ArrayList txnData);
	
	public ArrayList checkTxnIntiate(ArrayList txnData);

*    *  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addTransactionQuery.jsp

*  Version:				1.00, 04-June-2012

*  Author:				Shankar
*/


public class TransactionQueries implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public TransactionQueries(){

		repository = new SQLRepository();
	}
	
	
	public int getTransactionCount(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		int count						= 0;

		query.append(" SELECT				");
		query.append("		COUNT(rgtn)		");
		query.append(" FROM					");
		query.append("		Transactions	");
		query.append(" WHERE				");
		query.append("		sendGroupId = ?	");
		query.append(" AND	sendLoginId = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionCount"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{		
				String [] temp	= (String [])result.get(0);
				count = Integer.parseInt(""+ temp[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionCountry", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			count = 0;
		}
		finally
		{
			result 	   = null;
			query      = null;
			params     = null;
			paramTypes = null;
		}		

		return count;
	}
	
	public ArrayList getSenderLastTxnDetail(ArrayList txnCorridorData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT								");
		
		if("SQL".equals(SQLRepository.getDatabaseType((String)txnCorridorData.get(0))))
			query.append("		TOP 1						");
		
		query.append("		a.rgtn,							");//0
		query.append("		a.sendCountryCode,				");
		query.append("		a.sendCurrencyCode,				");
		query.append("		a.recvCountryCode,				");
		query.append("		a.recvCurrencyCode,				");
		query.append("		a.sendModeCode,					");//5
		query.append("		a.programCode,					");
		query.append("		a.sendAmount,					");
		query.append("		a.fircPurpose,					");
		query.append("		a.personalMsg,					");
		query.append("		a.recvGroupId,					");//10
		query.append("		a.recvUserId,					");
		query.append("		a.recvLoginId,					");
		query.append("		a.recvRoleId,					");
		query.append("		a.recvNickName,					");
		query.append("		a.recvCity,						");//15
		query.append("		a.receiveModeCode,				");		
		query.append("		b.roleType,						");
		query.append("		a.txnRefNo,						");//18
		query.append("		a.recvAmount 					");//19
		query.append("	FROM 								");
		query.append("		Transactions a,					");
		query.append("		role_mst b						");
		query.append("	WHERE 								");
		query.append("		a.recvRoleId	= b.roleId 		");
		query.append("	AND	a.sendGroupId		= ?			");
		query.append("	AND	a.sendUserId		= ?			");		

		params.add((String)txnCorridorData.get(0));
		paramTypes.add(0);
		params.add((String)txnCorridorData.get(1));
		paramTypes.add(0);

		if(!((String)txnCorridorData.get(2)).equals(""))
		{
			query.append("	AND	a.sendCountryCode	= ?		");
			params.add((String)txnCorridorData.get(2));
			paramTypes.add(0);
		}

		if(!((String)txnCorridorData.get(3)).equals(""))
		{
			query.append("	AND	a.sendCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(3));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(4)).equals(""))
		{
			query.append("	AND	a.recvCountryCode	= ?		");
			params.add((String)txnCorridorData.get(4));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(5)).equals(""))
		{
			query.append("	AND	a.recvCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(5));
			paramTypes.add(0);
		}
		
		if(txnCorridorData.size() > 6 && !((String)txnCorridorData.get(6)).equals(""))
		{
			query.append("	AND	a.recvNickName	= ?			");
			params.add((String)txnCorridorData.get(6));
			paramTypes.add(0);
			
		}
		
		query.append("	ORDER BY a.rgtn DESC				");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnCorridorData.get(0))))
			query.append("	FETCH First 1 rows only			");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnCorridorData.get(0))))
			query.append("	LIMIT 1		");
		
		try
		{
			//Logger.log("getSenderLastTxnDetail", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnCorridorData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getSenderLastTxnDetail", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnCorridorData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getSenderDefaultTxnDetail(ArrayList txnCorridorData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT								");		
		query.append("		a.sendCountryCode,				");//0
		query.append("		a.sendCurrencyCode,				");
		query.append("		a.recvCountryCode,				");
		query.append("		a.recvCurrencyCode,				");
		query.append("		a.sendModeCode,					");//4
		query.append("		a.programCode,					");//5
		query.append("		a.amount						");//6
		query.append("	FROM 								");
		query.append("		TxnMinAmount a					");
		query.append("	WHERE 								");
		query.append("		a.groupId		= ?				");
		query.append("	AND	a.isActive		= 'Y'			");
	
		params.add((String)txnCorridorData.get(0));
		paramTypes.add(0);	

		if(!((String)txnCorridorData.get(2)).equals(""))
		{
			query.append("	AND	a.sendCountryCode	= ?		");
			params.add((String)txnCorridorData.get(2));
			paramTypes.add(0);
		}

		if(!((String)txnCorridorData.get(3)).equals(""))
		{
			query.append("	AND	a.sendCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(3));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(4)).equals(""))
		{
			query.append("	AND	a.recvCountryCode	= ?		");
			params.add((String)txnCorridorData.get(4));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(5)).equals(""))
		{
			query.append("	AND	a.recvCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(5));
			paramTypes.add(0);
		}
		
		if(!((String)txnCorridorData.get(6)).equals(""))
		{
			query.append("	AND	a.sendModeCode	= ?		");
			params.add((String)txnCorridorData.get(6));
			paramTypes.add(0);
		}
		
		if(!((String)txnCorridorData.get(7)).equals(""))
		{
			query.append("	AND	a.programCode	= ?		");
			params.add((String)txnCorridorData.get(7));
			paramTypes.add(0);
		}			
		
		if("BRANCH".equals((String)txnCorridorData.get(8)))
		{
			query.append("	AND	a.channelId	= ?		");
			params.add((String)txnCorridorData.get(8));
			paramTypes.add(0);
		}
		else
		{
			query.append("	AND	(a.channelId != 'BRANCH' OR a.channelId IS NULL)	");
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnCorridorData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getSenderLastTxnDetail", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnCorridorData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getSenderLastTxnStatus(ArrayList txnCorridorData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT 								");
		
		if("SQL".equals(SQLRepository.getDatabaseType((String)txnCorridorData.get(0))))
			query.append("		TOP 1						");
		
		query.append("		a.rgtn,							");//0
		query.append("		a.sendCountryCode,				");
		query.append("		a.sendCurrencyCode,				");
		query.append("		a.recvCountryCode,				");
		query.append("		a.recvCurrencyCode,				");
		query.append("		a.sendModeCode,					");//5
		query.append("		a.programCode,					");
		query.append("		a.sendAmount,					");
		query.append("		a.fircPurpose,					");
		query.append("		a.personalMsg,					");
		query.append("		a.recvGroupId,					");//10
		query.append("		a.recvUserId,					");
		query.append("		a.recvLoginId,					");
		query.append("		a.recvRoleId,					");
		query.append("		a.recvNickName,					");
		query.append("		a.recvCity,						");//15
		query.append("		a.receiveModeCode,				");		
		query.append("		b.roleType,						");
		query.append("		a.txnRefNo,						");//18
		query.append("		c.statusCode, 					");//19
		query.append("		c.statusRemarks, 				");//20
		query.append("		c.subStatusCode, 				");//21
		query.append("		d.description, 					");//22
		query.append("		d.userDescription,				");//23
		query.append("		e.description,					");//24
		query.append("		e.userDescription,				");//25		
		query.append("		a.bookingDate					");//26		
		query.append("	FROM 								");
		query.append("		Transactions a,					");
		query.append("		role_mst b,						");
		query.append("		TransactionStatusDetails c LEFT JOIN SubStatus e ON c.subStatusCode = e.subStatusCode, ");
		query.append("		Status d						");
		query.append("	WHERE 								");
		query.append("		a.recvRoleId	= b.roleId 		");
		query.append("	AND	c.statusCode = d.statusCode 	");
		query.append("	AND	a.rgtn = c.rgtn 				");
		query.append("	AND	a.sendGroupId		= ?			");
		query.append("	AND	a.sendLoginId		= ?			");		

		params.add((String)txnCorridorData.get(0));
		paramTypes.add(0);
		params.add((String)txnCorridorData.get(1));
		paramTypes.add(0);	
		
		query.append("	ORDER BY a.rgtn DESC				");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnCorridorData.get(0))))
			query.append("	FETCH First 1 rows only			");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnCorridorData.get(0))))
			query.append("	LIMIT 1			");
		
		try
		{
			//Logger.log("getSenderLastTxnDetail", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnCorridorData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getSenderLastTxnStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnCorridorData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");
		query.append("		c.description, 				");
		query.append("		c.userDescription,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//4
		query.append("		a.sendCountryCode,			");//5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.sendAmount,				");//7
		query.append("		a.sendModeCode,				");
		query.append("		d.programName,				");
		query.append("		a.recvNickName,				");//10
		query.append("		a.recvFirstName,			");
		query.append("		a.recvMiddleName,			");
		query.append("		a.recvLastName,				");
		query.append("		a.recvAddress,				");
		query.append("		a.recvMobileNo,				");//15
		query.append("		a.receiveModeCode,			");
		query.append("		e.receiveModeDesc,			");
		query.append("		a.recvAccNumber,			");
		query.append("		a.recvAccType,				");
		query.append("		a.recvBankName,				");//20
		query.append("		a.recvBankBranch,			");
		query.append("		b.subStatusCode,			");
		query.append("		a.recvAmount,				");//23
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");//25
		query.append("		a.programCode,				");//26
		query.append("		a.groupTransactionId,		");//27
		query.append("		a.recvEmailId,				");//28
		query.append("		a.recvBankState,			");//29
		query.append("		a.recvNearestLogisticCity,	");//30	
		query.append("		b.payAmount,				");//31
		query.append("		b.serviceTaxAmt,			");//32
		query.append("		b.eduCessTaxAmt,			");//33
		query.append("		b.highEduCessTaxAmt,		");//34
		query.append("		a.txnRefNo,					");//35
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm			
		}
		else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm
		}
		
		query.append("		a.groupTxnFee + a.custTxnFee fee,		");//38
		query.append("		a.groupTxnFee, 				");//39
		query.append("		a.custTxnFee,				");//40
		query.append("		a.conversionRate, 			");//41
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	//42
		query.append("		a.fircPurpose,				");//43
		
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode = 'CIP' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode = 'IBTR' THEN f.bankName	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.bankName		");
		query.append("			ELSE ''											");
		query.append("		END bankName,										");//44
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//45
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bankBranch		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bankBranch	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankBranch	");
		query.append("			ELSE ''											");
		query.append("		END bankBranch,										");//46
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.traceNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.traceNo		");
		query.append("			ELSE ''											");
		query.append("		END traceNo,										");//47
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.swiftCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.swiftCode		");
		query.append("			ELSE ''											");
		query.append("		END swiftCode,										");//48
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bsbCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bsbCode		");
		query.append("			ELSE ''											");
		query.append("		END bsbCode,										");//49
		query.append("		i.achAccId,					");//50
		query.append("		a.personalMsg,				");//51
		query.append("		a.expDeliveryDate,			");//52
		query.append("		a.sendUserId,				");//53
		query.append("		b.mandateType,				");//54
		query.append("		a.purposeDesc,				");//55
		query.append("		a.interimSendAmount,		");//56
		query.append("		a.interimConversionRate,	");//57
		query.append("		j.loyaltyPts	,			");//58
		query.append("		a.sendRoleId,				");//59
		query.append("		a.agencyId,					");//60
		query.append("		a.branchId,					");//61
		query.append("		a.agentId,					");//62
		query.append("		a.interimCountryCode,		");//63
		query.append("		a.interimCurrencyCode,		");//64
		query.append("		a.conversionRate,			");//65
		query.append("		a.payModeType1	,			");//66
		query.append("		a.txnAmtPayable	,			");//67
		query.append("		a.recvState	,				");//68
		query.append("		a.recvCity	,				");//69
		query.append("		a.recvPinCode,				");//70
		query.append("		a.CONVERSIONRATEAPPLIED,	");//71
		query.append("		a.feeType,					");//72
		query.append("		a.recvMicr,					");//73
		query.append("		f.sendAccId,				");//74
		query.append("		a.fircSubPurpose,			");//75
		query.append("		a.subPurposeDesc,			");//76
		query.append("		a.fixedAmountFlag	,		");//77
		query.append("		g.displayName	,			");//78
		query.append("		a.NETRATEAPPLIED,			");//79
		query.append("		a.totalFee	,				");//80
		query.append("		g.sourceOfFund,				");//81
		query.append("		a.receiveModeCode,			");//82
		query.append("		a.pepStatus,				");//83
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//84
		query.append("		a.expDeliveryDate_tz,		");//85
		query.append("		a.enteredAmount,			");//86
		query.append("		a.convSendAmount,			");//87
		query.append("		m.txnType	,				");//88
		query.append("		gp.purposeId	,			");//89
		query.append("		gp.purpose	,				");//90
		query.append("		sp.subPurposeId	,			");//91
		query.append("		sp.subPurpose,				");//92
		query.append("		gp.purposeCode	,			");//93
		query.append("		o.sortCode	,				");//94
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR((a.bookingDate_tz + interval '2' HOUR ),'YYYY-MM-DD HH24:MI:SS'), 	");//95		
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
		    query.append( " TO_CHAR(a.bookingDate_tz + INTERVAL '2 HOUR','YYYY-MM-DD HH24:MI:SS'), " ); //95
		}
		else
		{
			query.append("		DATEADD(HOUR, 2, a.bookingDate_tz), ");//95
		}
		query.append("		a.dealRateI,					");//96
		query.append("		a.feeTax,					");//97
		query.append("		a.feeTaxPercentage	,		");//98
		query.append("		a.wisetransactiondid,		");//99
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRES".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR(a.bookingDate_tz,'YYYY-MM-DD HH24:MI:SS'), 		");//100		
		}
		else
		{
			query.append("	FORMAT(a.bookingDate_tz,'yyyy-MM-dd hh:mm:ss tt'), 		");//100
		}
		query.append("		a.bookingDate,				");//101
		query.append("		a.bookingDate_tz,			");//102
		query.append("		a.sendAmtBenefit,			");//103
		query.append("		a.recvAmtBenefit,			");//104
		query.append("		a.feeBenefit,				");//105
		query.append("		a.payModeType1,				");//106
		query.append("		a.payModeTypeCharges1,		");//107
		query.append("		a.payModeType2,				");//108
		query.append("		a.payModeTypeCharges2,		");//109
		query.append("		a.payModeType3,				");//110
		query.append("		a.payModeTypeCharges3,		");//111
		query.append("		a.payModeType4,				");//112
		query.append("		a.payModeTypeCharges4,		");//113
		query.append("		a.payModeType5,				");//114
		query.append("		a.payModeTypeCharges5,		");//115
		query.append("		a.payModeTypeAmount1,		");//116
		query.append("		a.payModeTypeFee1,			");//117
		query.append("		a.payModeTypeAmount2,		");//118
		query.append("		a.payModeTypeFee2,			");//119
		query.append("		a.payModeTypeAmount3,		");//120
		query.append("		a.payModeTypeFee3,			");//121
		query.append("		a.payModeTypeAmount4,		");//122
		query.append("		a.payModeTypeFee4,			");//123
		query.append("		a.payModeTypeAmount5,		");//124
		query.append("		a.payModeTypeFee5,			");//125
		query.append("		a.quoteId,					");//126
		query.append("		a.rateExpirationTime,		");//127
		query.append("		a.luluTransactionId,		");//128
		query.append("		a.bankRefNo,				");//129
		query.append("		b.amtArrivedDate,			");//130
		query.append("		b.dealUtilzeDate,			");//131
		query.append("		b.riskClearDate	,			");//132
		query.append("		a.PROCESSINGPARTNER,		");//133
		query.append("		a.QUOTEDETAILS,				");//134
		query.append("		a.RECVADDRESS2,				");//135
		query.append("		i.routingNumber,			");//136
		query.append("		a.iscomplianceApp,			");//137
		query.append("		a.complianceRuleApplied ,	");//138
		query.append("		a.viaFolioId ,				");//139
		query.append("		a.refCode 	,				");//140
		query.append("		a.backendChargesCalculated ,");//141
		query.append("		a.recvMicr, 				"); //142
		query.append("		g.displayname ,				"); //143
		query.append("		a.recvBranchId ,			"); //144
		query.append("		'' ,						"); //145
		query.append("		'' ,						"); //146
		query.append("		'' ,						"); //147
		query.append("		'',							"); //148
		query.append("		'', 						"); //149
		
		if("IAU".equals(groupId))
			query.append("		u.cif,					"); //150
		else 
			query.append("		u.loginId,				"); //150
		
		query.append("		snd.singxSenderId,			"); //151
		query.append("		rc.singXReceiverId,			"); //152
		query.append("		a.partnerRefData,			"); //153
		query.append("		'', 						"); //154 AGENCYNAME
		query.append("		'', 						"); //155 BRANCHNAME
		query.append("		'', 						"); //156 TellerName
		query.append("		'', 						"); //157 LIMITCURRENCYCODE
		query.append("		a.LIMITSENDAMOUNT, 						"); //158 LIMITSENDAMOUNT
		query.append("		'', 						"); //159 LIMITCONVERSIONRATE
		query.append("		u.firstName,				"); //160 middleName
		query.append("		u.middleName,				"); //161 LIMITCONVERSIONRATE
		query.append("		u.lastName,					"); //162 lastName
		query.append("		a.partnerTransactionId,		"); //163
		query.append("		a.tcsAmount,				"); //164
		query.append("		a.isTCSApplied,				"); //165
		query.append("		a.TCSTaxableAmt,			"); //166
		query.append("		a.gstAmount,				"); //167
		query.append("		a.swiftChargeType,			"); //168
		query.append("		a.paymentDetails,			"); //169
		query.append("		snd.address1,				"); //170
		query.append("		snd.address2,				"); //171
		query.append("		snd.uniqueIdentifierValue,	"); //172
		query.append("		snd.address3,				"); //173
		query.append("		snd.address4,				"); //174
		query.append("		snd.city,					"); //175
		query.append("		cct.country	,				"); //176
		query.append("		u.emailId,					"); //177
		query.append("		snd.customerType,			"); //178
		query.append("		rc.FIELD2,					"); //179
		query.append("		recvcct.country,			"); //180
		query.append("		rc.relationship	,			"); //181
		query.append("		a.luluTransactionId	,		"); //182
		query.append("		snd.luluCustomerNumber,		"); //183
		query.append("		snd.nationality,			"); //184
		query.append("		a.viaTransactionId,			"); //185
		query.append("		a.viaTransactionUuid		"); //186
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{			
			query.append("		,(SELECT a.rbiPurposeCode FROM GroupUserPurposeMap a, GroupPurpose b WHERE a.groupId=? and a.purposeId=b.purposeId and a.isActive='Y' and b.isActive='Y' and b.purposeCode=gp.purposeCode  FETCH FIRST 1 rows only) as rbiPurposeCode  	");//187
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
		    query.append(" ,(SELECT a.rbiPurposeCode   FROM GroupUserPurposeMap a, GroupPurpose b  WHERE a.groupId=?    AND a.purposeId=b.purposeId  AND a.isActive='Y'     AND b.isActive='Y'    AND b.purposeCode=gp.purposeCode   LIMIT 1) AS rbiPurposeCode " );//187
		}
		else
		{
			query.append("	,(SELECT TOP 1 a.rbiPurposeCode FROM GroupUserPurposeMap a, GroupPurpose b WHERE a.groupId=? and a.purposeId=b.purposeId and a.isActive='Y' and b.isActive='Y' and b.purposeCode=gp.purposeCode) as rbiPurposeCode	");//187
		}
		
		query.append("		,ac.amount,					"); //188
		query.append("		gp.displayname,				");//189
		query.append("		cct2.country,				");//190
		
		if("XR".equalsIgnoreCase(groupId) || "AU".equalsIgnoreCase(groupId))
			query.append("		gp.purpose1				");//191
		else
			query.append("		''						");//191
		
		query.append("		,o.ifsc						");//192
		query.append("		,snd.mobile					");//193
		query.append("		,a.extTxnId					");//194
		query.append("		,u.cif						");//195
		query.append("		,rc.uniqueIdentifierValue	");//196
		query.append("		,snd.additionalInfo1		");//197
		query.append("		,snd.ifrRegistrationCode	");//198
		query.append("		,g.sofId					");//199
		query.append("		,a.totalspread				");//200
		query.append("		,a.recvRoleId				");//201
		query.append("		,a.sourceOfFundsName		");//202
		
		if("AU".equalsIgnoreCase(groupId))
		{
			query.append("		,f.OPS_Traceno				");//203
			query.append("		,f.traceNo					");//204
		}
		else {
			query.append("		,''						");//203
			query.append("		,''						");//204
		}
		
		query.append("		,snd.additionalInfo10,		");//205
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.accHolderName		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.accHolderName		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountHolder		");
		query.append("			ELSE ''											");
		query.append("		END accountNo										");//206
		query.append("		,a.receiverType										");//207
		query.append("		,b.conversionRate									");//208
		query.append("		,b.amtCalculated									");//209
		
		if("OEQ".equalsIgnoreCase(groupId))
		{
			query.append("		,rc.bankAddress				");//210
			query.append("		,sp.subPurposeCode				");//211
		}else {
			query.append("		,''							");//210 
			query.append("		,''							");//211
		}
		
		if("AU".equalsIgnoreCase(groupId))
		{
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append(" ,(Select ob.ReferenceNoCHR FROM txnOBPMStatusDtls ob Where ob.TXNREFNO = a.txnRefNo and ob.groupId = a.sendGroupId Order by ob.createdDate DESC FETCH FIRST 1 ROW ONLY)	");//212
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append(" ,(Select ob.ReferenceNoCHR FROM txnOBPMStatusDtls ob Where ob.TXNREFNO = a.txnRefNo and ob.groupId = a.sendGroupId Order by ob.createdDate DESC LIMIT 1)	");//212
			else
				query.append(" ,(Select top 1 ob.ReferenceNoCHR FROM txnOBPMStatusDtls ob Where ob.TXNREFNO = a.txnRefNo and ob.groupId = a.sendGroupId Order by ob.createdDate DESC)	");//212
		}
		if("OEQ".equalsIgnoreCase(groupId))
		{
			
			query.append("		,b.statusRemarks 		");//212
			query.append("		,snd.state 				");//213
			query.append("		,snd.zip 				");//214

		}else {
			
			query.append("		,''							");//212
			query.append("		,''							");//213
			query.append("		,''							");//214

		}
		
		if("AU".equalsIgnoreCase(groupId))
		{
			query.append("		,a.refCode					");//215	
		}
		else
		{
			query.append("		,''							");//215	
		}
		
		query.append(" FROM								");
		query.append("		Transactions a				");
		query.append("			LEFT JOIN TxnCipDtls f LEFT JOIN (select sendAccId,sortcode,ifsc from senderaccount) o ON f.sendAccId = o.sendAccId ON a.rgtn = f.rgtn			");
		//query.append("			LEFT JOIN TxnIbtrDtls g ON a.rgtn = g.rgtn			");
		//query.append("			LEFT JOIN TxnWireDtls h ON a.rgtn = h.rgtn			");
		query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn			");
		query.append("			LEFT JOIN TxnLoyaltyDtls j ON a.rgtn = j.rgtn		");
		query.append("			LEFT JOIN TxnKycDtls k LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) g ON g.sourceOfFund = k.sourceOFFunds and g.groupId =k.groupId ON a.rgtn = k.rgtn 		");
		query.append("			LEFT JOIN TransactionTechnicalDetails m ON a.rgtn = m.rgtn		");
		
		if("HDFC".equals(groupId))
			query.append("			LEFT JOIN GroupPurpose gp ON a.purposeDesc = gp.purposeCode ");
		else if("AU".equals(groupId))
			query.append("			LEFT JOIN GroupPurpose gp ON a.fircPurpose = gp.purposeId	");
		else if("RXM".equals(groupId))
			query.append("			LEFT JOIN GroupPurpose gp ON a.fircPurpose = cast(gp.purposeid as varchar) and a.purposeDesc = gp.purpose ");
		else
			query.append("			LEFT JOIN GroupPurpose gp ON a.fircPurpose = gp.purposeId and a.purposeDesc = gp.purpose ");

		if("RXM".equals(groupId))
			query.append("			LEFT JOIN GroupSubPurpose sp ON a.fircSubPurpose = cast(sp.subpurposeid as varchar) and a.subPurposeDesc = sp.subPurpose		");
		else
			query.append("			LEFT JOIN GroupSubPurpose sp ON a.fircSubPurpose = sp.subPurposeId and a.subPurposeDesc = sp.subPurpose		");
		//query.append("			LEFT JOIN GroupSubPurpose sp ON a.fircSubPurpose = sp.subPurposeId and a.subPurposeDesc = sp.subPurpose		");
		query.append("			LEFT JOIN usermaster u on a.sendUserId=u.userId and a.sendGroupId=u.groupId			");
		query.append("			LEFT JOIN Receiver rc ON a.recvNickName=rc.nickName AND a.recvUserId=rc.userId AND a.sendGroupId=rc.groupId	");
		query.append("			LEFT JOIN Sender snd on a.sendUserId=snd.userId and a.sendGroupId=snd.groupId			");
		query.append("			LEFT JOIN Country cct ON a.sendCountryCode=cct.countryCode							");
		query.append("			LEFT JOIN Country recvcct ON a.recvCountryCode=recvcct.countryCode							");
		query.append("			LEFT JOIN TxnAmtCollectionStatusDetails ac ON ac.rgtn = a.rgtn	");
		query.append("			LEFT JOIN country cct2 on a.recvCountryCode = cct2.countryCode,	");

		query.append("		TransactionStatusDetails b,	");
		query.append("		Status c,					");
		query.append("		GrpCntCurSendModeProgram d,	");
		query.append("		ReceiveMode e				");
		 
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND	b.statusCode = c.statusCode	");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");	  
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");		

		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		/*if(!(loginId.equals("")))
		{
			query.append(" AND	a.sendLoginId = ?			");
			
			params.add(loginId);
			paramTypes.add(0);
		}*/
		

		try
		{
			Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 206);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDtl", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getItDelaration(String groupId,String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append("  SELECT b.itrcompliant						");
		query.append("  FROM   transactions a						");
		query.append("         JOIN customerfetchdata b				");
		query.append("           ON a.sendgroupid = b.groupid		");
		query.append("         JOIN usermaster c					");
		query.append("           ON c.userid = a.senduserid			");
		query.append("              AND c.loginid = b.customerid	");
		query.append("  WHERE  a.sendGroupId = ?					"); 
		query.append("  and  a.rgtn = ?								"); 

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);	
			
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getSenderLastTxnStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getTransactionList(ArrayList txnListData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String groupId =  (String)txnListData.get(0);

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			query.append(" SELECT							");					
			query.append("		a.rgtn,	 					");// 0   
			query.append("		b.statusCode, 				");// 1   
			query.append("		c.description, 				");// 2   
			query.append("		c.userDescription,			");// 3   
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 4   
			query.append("		a.sendCountryCode,			");// 5   
			query.append("		a.sendCurrencyCode,			");// 6   
			query.append("		a.sendAmount,				");// 7   
			query.append("		a.sendModeCode,				");// 8   
			query.append("		d.programName,				");// 9   
			query.append("		a.recvNickName,				");// 10  
			query.append("		a.recvFirstName,			");// 11  
			query.append("		a.recvMiddleName,			");// 12  
			query.append("		a.recvLastName,				");// 13  
			query.append("		e.userId,					");// 14  
			query.append("		e.firstName,				");// 15  
			query.append("		e.lastName,					");// 16  
			query.append("		a.recvEmailId,				");// 17 
			query.append("		a.recvCountryCode,			");// 18
			query.append("		f.country,					");// 19
			query.append("		a.recvCurrencyCode,			");// 20
			query.append("		a.recvAmount,				");// 21
			query.append("		a.receiveModeCode,			");// 22
			query.append("		c.userDescription,			");// 23
			query.append("		b.payAmount,				");// 24
			query.append("		a.txnRefNo,					");// 25
			query.append("		a.programCode,				");// 26
			query.append("		b.serviceTaxAmt,			");// 27
			query.append("		b.eduCessTaxAmt,			");// 28
			query.append("		b.highEduCessTaxAmt,		");// 29
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 30
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 31 
			query.append("		a.conversionRate,			");// 32
			query.append("		a.NETRATEAPPLIED,			");// 33
			query.append("		a.FAVORITEFLAG,				");// 34
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 35
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 36
			query.append("		g.txnType	,			    ");// 37
			query.append("		a.totalFee,				    ");// 38
			query.append("		a.convSendAmount,			");// 39
			query.append("		a.wisetransactiondid,		");// 40
			query.append("		a.quoteId,					");// 41
			query.append("		a.rateExpirationTime,		");// 42
			query.append("		a.viaTransactionId,			");// 43
			query.append("		a.viaTransactionUuid,		");// 44
			query.append("		a.viaFolioId,				");// 45
			query.append("		a.luluTransactionId,		");// 46
			query.append("		a.bankRefNo,				");// 47
			query.append("		a.SUBPURPOSEDESC,			");// 48
			query.append("		a.PROCESSINGPARTNER		,	");// 49
			query.append("		a.refCode,					");// 50
			query.append("		u.loginId	,				");// 51
			query.append("		a.noOfAttempts,				");// 52
			query.append("		a.txnAmtPayable,				");// 53
			query.append("		(select substatus.userdescription from substatusmap , substatus where substatusmap.substatuscode=b.substatuscode and substatusmap.statuscode=b.statusCode and substatusmap.substatuscode = substatus.substatuscode),				");// 54
			query.append("		b.substatuscode,			");// 55
			query.append("		a.payModeTypeCharges4,		");// 56
			
			if("RXM".equals(groupId))
				query.append("		CASE WHEN gp.purpose IS NOT NULL THEN gp.purpose ELSE a.fircPurpose END AS FIRCPUPOSE				");// 57
			else
				query.append("		a.fircPurpose				");// 57
			
			query.append("		,e.additionalInfo10				");// 58
			
			query.append(" FROM								");
			query.append("		Transactions a LEFT JOIN TransactionTechnicalDetails g ON a.rgtn = g.rgtn LEFT JOIN usermaster u ON a.sendGroupId=u.groupId and a.sendUserId=u.userId		"); 
			
			if("RXM".equals(groupId))
			{
				query.append(" LEFT JOIN GroupPurpose gp ON convert(varchar, gp.purposeId) = convert(varchar,a.fircPurpose)	");
				query.append("		LEFT JOIN TxnCipDtls g1  ON a.rgtn = g1.rgtn		");
				query.append("		LEFT JOIN TxnIbtrDtls h ON a.rgtn = h.rgtn		");
				query.append("		LEFT JOIN TxnWireDtls i ON a.rgtn = i.rgtn		");
				query.append("		LEFT JOIN TxnAchDtls j  ON a.rgtn = j.rgtn		");
			}

			
			query.append("		,TransactionStatusDetails b,	");  
			query.append("		Status c,					");  
			query.append("		GrpCntCurSendModeProgram d,	");  
			query.append("		Sender e,					");
			query.append("		Country f					");
			query.append(" WHERE							");			
			query.append("		a.rgtn	= b.rgtn			");			
			query.append(" AND	b.statusCode = c.statusCode	");			
			query.append(" AND	a.sendModeCode = d.sendModeCode		");	
			query.append(" AND	a.sendCountryCode = d.countryCode	");
			query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
			query.append(" AND	a.programCode = d.programCode		");
			query.append(" AND	a.sendGroupId = d.groupId			");
																		
			query.append(" AND	a.sendGroupId = e.groupId	");			
			query.append(" AND	a.sendUserId = e.userId		");				
			//query.append(" AND	a.sendLoginId = e.loginId	");	
			query.append(" AND	a.recvCountryCode = f.countryCode	");	
																		
			query.append(" AND	b.recordStatus = 'A'		");			
			query.append(" AND	a.sendGroupId = ?			");			
			query.append(" AND	a.sendUserId = ?			");			
			
			params.add((String)txnListData.get(0));										
			paramTypes.add(0);											
			params.add((String)txnListData.get(7));										
			paramTypes.add(0);											
																		
			if (!((String)txnListData.get(2)).equals(""))										
			{															
				query.append(" AND	a.rgtn = ?			");				
				params.add((String)txnListData.get(2));										
				paramTypes.add(0);										
			}
			
			if (!((String)txnListData.get(3)).equals(""))
			{
				query.append(" AND	a.recvNickName = ?			");
				params.add((String)txnListData.get(3));
				paramTypes.add(0);
			}
			
			if (!((String)txnListData.get(4)).equals(""))
			{
				query.append(" AND b.statusCode = ?			");
				params.add((String)txnListData.get(4));
				paramTypes.add(0);
			}
	
			if (!((String)txnListData.get(5)).equals("") && !((String)txnListData.get(6)).equals(""))
			{
				/*
				query.append(" AND a.bookingDate BETWEEN ? AND ? ");
				params.add((String)txnListData.get(5)+" 00:00:00");
				paramTypes.add(0);
				params.add((String)txnListData.get(6)+" 23:59:59");
				paramTypes.add(0); 
				*/
				
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnListData.get(0))))
					query.append(" AND a.bookingDate BETWEEN TO_DATE(? || ' 00:00', 'DD-MM-YYYY HH24:MI') AND TO_DATE(? || ' 23:59', 'DD-MM-YYYY HH24:MI') ");
				else
					query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
				
				params.add((String)txnListData.get(5)); 
				paramTypes.add(0);	
				params.add((String)txnListData.get(6)); 
				paramTypes.add(0);	
			}
			
			query.append(" AND e.userId = ?					");
			params.add((String)txnListData.get(7));
			paramTypes.add(0);
			
			if (!((String)txnListData.get(8)).equals(""))
			{
				query.append(" AND a.FAVORITEFLAG = ?			");
				
				params.add((String)txnListData.get(8));
				paramTypes.add(0);
			}
			
			if (!((String)txnListData.get(9)).equals(""))
			{
				query.append(" AND	(a.recvFirstName = ? OR a.recvlastName = ?)		");
				
				params.add(encDec.encryptE(((String)txnListData.get(9)).toUpperCase()));
				paramTypes.add(0);
				params.add(encDec.encryptE(((String)txnListData.get(9)).toUpperCase()));
				paramTypes.add(0);
			}
			
			if(txnListData.size() > 10)
			{
				if("RXM".equals(groupId) && !"".equals((String) txnListData.get(10) == null ? "" : (String) txnListData.get(10))) 
				{
				    query.append(" AND g1.accountNo = ? ");
				    
				    params.add((String) txnListData.get(10));
				    paramTypes.add(0);
				}
			}
			
			if (!((String)txnListData.get(8)).equals(""))
				query.append(" ORDER BY a.favouriteUpdatedDate DESC	");
			else
				query.append(" ORDER BY a.bookingDate DESC			");

			//Logger.log("getTransactionList"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnListData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnListData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionACHDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.achAccId,				");                  
		query.append("		a.accountHolder,		");                  
		query.append("		a.bankName,				"); //3              
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");                 
		//query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");//5               
		query.append("		a.accountNo, 			");//5  
		query.append("		a.accountType,			");                  
		query.append("		a.isAccountVerified,	");                  
		query.append("		a.referenceNumber		"); //8                 
		query.append("	FROM						"); 			
		query.append("		TxnAchDtls a			");
		query.append("	WHERE						"); 
		query.append("		a.rgtn	= ?				"); 

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionACHDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionACHDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT							");		  
		query.append("		sum(a.pendingAmt),			");//0		
		query.append("		sum(a.pendingTxns),			");//1		
		query.append("		sum(a.txnAmtAnnualLimit),	");//2
		query.append("		sum(a.annualTxnNoLimit)		");//3
		query.append("	FROM							"); 			
		query.append("		SenderTransactionDetails a 	");
		query.append("	WHERE							"); 
		query.append("			a.groupId			= ?		"); 
		query.append("	AND		a.userId			= ?		"); 
		//query.append("	AND		a.loginId			= ?		"); 
		query.append("	AND		a.roleId			= ?		"); 
		query.append("	AND		a.sendCountryCode	= ?		"); 
		query.append("	AND		a.sendCurrencyCode	= ?		"); 
		query.append("	AND		a.recvCountryCode	= ?		"); 
		query.append("	AND		a.recvCurrencyCode	= ?		"); 
		query.append(" GROUP BY a.groupId, a.userId, a.sendCountryCode, a.sendCurrencyCode, a.recvCountryCode, a.recvCurrencyCode, a.roleId 		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		//params.add(loginId);
		//paramTypes.add(0);
		params.add(roleId);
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
			//Logger.log("getSenderTransactionDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderTransactionDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		  
		query.append("		a.pendingAmt,			");//0		
		query.append("		a.pendingTxns,			");//1		
		query.append("		a.txnAmtAnnualLimit,	");//2
		query.append("		a.annualTxnNoLimit,		");//3
		query.append("		txnAmtDailyLimit,		");//4
		query.append("		dailyTxnNoLimit,		");//5
		query.append("		txnAmtWeeklyLimit,		");//6
		query.append("		weeklyTxnNoLimit,		");//7
		query.append("		txnAmtMonthlyLimit,		");//8
		query.append("		monthlyTxnNoLimit,		");//9
		query.append("		txnAmtQuarterlyLimit,	");//10
		query.append("		quarterlyTxnNoLimit,	");//11	
		query.append("		txnAmtHalfyearlyLimit,	");//12
		query.append("		halfyearlyTxnNoLimit,	");//13
		query.append("		a.sendModeCode,			");//14
		query.append("		a.programCode			");//15	
		query.append("	FROM						"); 			
		query.append("		SenderTransactionDetails a 	");
		query.append("	WHERE								"); 
		query.append("			a.groupId			= ?		"); 
		query.append("	AND		a.userId			= ?		"); 
		//query.append("	AND		a.loginId			= ?		"); 
		query.append("	AND		a.roleId			= ?		"); 
		query.append("	AND		a.sendCountryCode	= ?		"); 
		query.append("	AND		a.sendCurrencyCode	= ?		"); 
		query.append("	AND		a.recvCountryCode	= ?		"); 
		query.append("	AND		a.recvCurrencyCode	= ?		"); 
		
		if(!sendModeCode.equals(""))
			query.append("	AND		a.sendModeCode		= ?		");
		
		if(!programCode.equals(""))
			query.append("	AND		a.programCode		= ?		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		//params.add(loginId);
		//paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		
		if(!sendModeCode.equals(""))
		{
			params.add(sendModeCode);
			paramTypes.add(0);
		}
		
		if(!programCode.equals(""))
		{
			params.add(programCode);
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getSenderTransactionDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderTransactionDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionDetailsList(String groupId, String loginId, String rgtn, String receiver, String status, String fromDate, String toDate)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");//1
		query.append("		c.description, 				");//2
		query.append("		c.userDescription,			");//3
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + ",	");//4
		query.append("		a.sendCountryCode,			");// 5  
		query.append("		a.sendCurrencyCode,			");// 6  
		query.append("		a.sendAmount,				");// 7  
		query.append("		a.sendModeCode,				");// 8  
		query.append("		d.sendModeDesc,				");// 9  
		query.append("		a.recvNickName,				");// 10 
		query.append("		a.recvFirstName,			");// 11 
		query.append("		a.recvMiddleName,			");// 12 
		query.append("		a.recvLastName,				");// 13 
		query.append("		a.recvAddress,				");// 14 
		query.append("		a.recvMobileNo,				");// 15 
		query.append("		a.receiveModeCode,			");// 16 
		query.append("		e.receiveModeDesc,			");// 17 
		query.append("		a.recvAccNumber,			");// 18 
		query.append("		a.recvAccType,				");// 19 
		query.append("		a.recvBankName,				");// 20 
		query.append("		a.recvBankBranch,			");// 21 
		query.append("		b.subStatusCode,			");// 22 
		query.append("		a.recvAmount,				");// 23 
		query.append("		a.recvCountryCode,			");// 24 
		query.append("		a.recvCurrencyCode,			");// 25 
		query.append("		a.txnRefNo,					");// 26
		query.append("		b.payAmount					");// 27
		query.append(" FROM								");
		query.append("		Transactions a,				");
		query.append("		TransactionStatusDetails b,	");
		query.append("		Status c,					");
		query.append("		SendMode d,					");
		query.append("		ReceiveMode e				");
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND	b.statusCode = c.statusCode	");
		query.append(" AND	a.sendModeCode = d.sendModeCode	        ");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND	a.sendLoginId = ?			");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		if (!rgtn.equals(""))
		{
			query.append(" AND	a.rgtn = ?			 ");
			params.add(rgtn);
			paramTypes.add(0);
		}
		
		if (!receiver.equals(""))
		{
			query.append(" AND	a.recvNickName = ?	 ");
			params.add(receiver);
			paramTypes.add(0);
		}

		if (!status.equals(""))
		{
			query.append(" AND b.statusCode = ?	     ");
			params.add(status);
			paramTypes.add(0);
		}

		if (!fromDate.equals("") && !toDate.equals(""))
		{
			query.append(" AND a.bookingDate BETWEEN ? AND ? ");
			params.add(fromDate+" 00:00:00");
			paramTypes.add(0);
			params.add(toDate+" 23:59:59");
			paramTypes.add(0);
		}

		query.append(" ORDER BY a.bookingDate DESC   ");


		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetailsList", "statusTracker.java", "statusTracker", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}	
	
	public ArrayList getTransactionWIREDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.bankName,				");                  
		query.append("		a.bankBranch			");                  
		query.append("	FROM						"); 			
		query.append("		TxnWireDtls a			");
		query.append("	WHERE						"); 
		query.append("		a.rgtn	= ?				"); 

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionWireDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionWireDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getTransactionIBTRDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.bankName,				");                  
		query.append("		a.bankBranch,			");                  
		query.append("		a.accountNo,			");                  
		query.append("		a.traceNo,				");
		query.append("		a.swiftCode,			");	
		query.append("		a.bsbCode				");
		query.append("	FROM						"); 			
		query.append("		TxnIbtrDtls a			");
		query.append("	WHERE						"); 
		query.append("		a.rgtn	= ?				"); 

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionIBTRDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionIBTRDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionCIPDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.bankName,				");                  
		query.append("		a.bankBranch,			");                  
		query.append("		a.accountNo,			");                  
		query.append("		a.traceNo,				");
		query.append("		a.swiftCode,			");	
		query.append("		a.bsbCode				");
		if("AU".equalsIgnoreCase(groupId))
		{
			query.append("		,a.OPS_Traceno					");//7	
			query.append("		,a.updatedby_OPS				");//8
			query.append("		,a.updateddate_OPS				");//9
 			query.append("		,a.updatedby_branch				");//10
			query.append("		,a.updateddate_branch			");//11
		}
		query.append("	FROM						"); 			
		query.append("		TxnCipDtls a			");
		query.append("	WHERE						"); 
		query.append("		a.rgtn	= ?				"); 

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionCIPDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionCIPDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int getDownloadFileId(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		int intResult 					= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)txnData.get(1));

		query.append(" INSERT INTO DownloadFileParam	");  
		query.append("		(groupId,					"); 
		query.append("		queryType,					"); 
		query.append("		query,						"); 
		query.append("		params,						"); 
		query.append("		paramTypes,					"); 
		query.append("		noofRec,					"); 
		query.append("		createdBy,					"); 
		query.append("		createdDate)				"); 
		query.append(" VALUES (							"); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		" + currentdatetime + ")	 "); 

		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);
		params.add((String)txnData.get(5));
		paramTypes.add(0);
		params.add((String)txnData.get(6));
		paramTypes.add(0);
		params.add((String)txnData.get(0));
		paramTypes.add(0);

		try
		{
			//Logger.log("getDownloadFileId query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
				intResult = repository.retrieveIdentityOracle(query, params, paramTypes, (String)txnData.get(1), new String [] { "SRNO" });
			else
				intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDownloadFileId", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return intResult;
	}
	
	public ArrayList getDownloadFilesList(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId = (String)fileInfo.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		query.append(" SELECT									");
		query.append("		a.srNo,								");
		query.append("		a.queryType,						");
		query.append("		a.query,							");
		query.append("		a.params,							");
		query.append("		a.paramTypes,						");
		query.append("		a.noofRec,							");
		query.append("		a.createdBy,						");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",groupId) + "");
		query.append(" FROM										");
		query.append(" 		DownloadFileParam a					");
		query.append(" WHERE 									");
		query.append("		a.groupId		= ?					");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);


		if(!((String)fileInfo.get(1)).equals(""))
		{
			query.append(" AND	a.srNo	= ?				      ");

			params.add((String)fileInfo.get(1));
			paramTypes.add(0);
		}

		if(!((String)fileInfo.get(2)).equals(""))
		{
			query.append(" AND	a.createdBy	= ?				 ");

			params.add(((String)fileInfo.get(2)).toUpperCase());
			paramTypes.add(0);
		}
		
		if(!((String)fileInfo.get(3)).equals("")  && !(((String)fileInfo.get(4)).equals("")))
		{
			//query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',113)") + " and " + rgUtil.convertDateFormat("CONVERT(VARCHAR, ? + ' 23:59',113)") + "	 ");				
			query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) ",groupId) + "and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");	
			
			params.add((String)fileInfo.get(3));
			paramTypes.add(0);
			params.add((String)fileInfo.get(4));
			paramTypes.add(0);
		}

		query.append(" ORDER BY	a.createdDate DESC				");

		try
		{
			//Logger.log("getDownloadFilesList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDownloadFilesList", "Bank.java", "Bank", t, Logger.CRITICAL, (String)fileInfo.get(0));
		}

		return result;
	}
	
	public ArrayList getTransactionStatusHistoryDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		query.append(" SELECT									");		
		query.append("		a.rgtn, 							"); //0 
		query.append("		a.recordStatus, 					");     
		query.append("		a.statusCode, 						");     
		query.append("		b.description, 						"); 	
		query.append("		b.userDescription, 					");     
		query.append("		a.subStatusCode,					"); //5 
		query.append("		a.statusRemarks, 					");		    
		query.append("		case when um.loginid is null then a.updatedBy else um.loginid end updatedBy, 						");
		query.append("		a.updatedDate, 						");     
		query.append("		case when um1.loginid is null then a.authorizedBy else um1.loginid  end authorizedBy, 					");     
		query.append("		a.authorizedDate,					"); //10
		query.append("		a.triggerDate ,						");//11
		//query.append("		c.eventRemark, 						"); //12
		query.append("		d.description ,						"); //12
		query.append("		case when um.displayLoginID is null then a.updatedBy else um.displayLoginID end updatedBy						");//13
		  
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("	, ''  as updatedDate_tz  			");
			query.append("	FROM 									");  
			query.append("		TransactionStatusDetails_H a 	");
			query.append("			LEFT JOIN UserMaster  um  ON a.updatedBy = CAST(um.userId as varchar(150)) 		");
			query.append("			LEFT JOIN UserMaster  um1  ON a.authorizedBy = CAST(um1.userId as varchar(150)) 	");
			//query.append("			LEFT JOIN ActivityTracker c ON  a.statusCode = c.uniqueId and a.rgtn = c.rgtn	");
			query.append("			LEFT JOIN SubStatus d	ON a.subStatusCode = CAST(d.subStatusCode as varchar(150)) ,				");		
		} else {
			
			query.append("	, a.updatedDate AT TIME ZONE 'India Standard Time'  AT TIME ZONE (Select top 1 timeZone_tz from country cnt where cnt.countryCode = t.sendCountryCode ) as updatedDate_tz  ");
			query.append("	FROM 									");  	
			query.append("		TransactionStatusDetailsHistory a 	");
			query.append("			LEFT JOIN UserMaster  um  ON a.updatedBy = CAST(um.userId as varchar) 		");
			query.append("			LEFT JOIN UserMaster  um1  ON a.authorizedBy = CAST(um1.userId as varchar) 	");
			//query.append("			LEFT JOIN ActivityTracker c ON  a.statusCode = c.uniqueId and a.rgtn = c.rgtn	");
			query.append("			LEFT JOIN SubStatus d	ON a.subStatusCode = CAST(d.subStatusCode as varchar) ,				");
			query.append("	 Transactions t, ");
		}
		query.append("		Status b							"); 
		query.append("	WHERE 									");     
		query.append("		a.statusCode	= b.statusCode 		");  
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	AND a.rgtn = t.rgtn					");
					
		query.append("	AND	a.rgtn			=  ? 				"); 	
		query.append("	ORDER BY a.triggerDate DESC, a.statusCode DESC			");     

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionStatusHistoryDetails : "+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusHistoryDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getIBTRTraceNo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT			");
			selectQry.append("		traceNo		"); //0
			selectQry.append("  FROM			");
			selectQry.append("		TxnIbtrDtls	");
			selectQry.append("  WHERE			");
			selectQry.append("     rgtn	= ?		");

			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getIBTRTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getIBTRTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList getCIPTraceNo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT			");
			selectQry.append("		traceNo		"); //0
			selectQry.append("  FROM			");
			selectQry.append("		TxnCipDtls	");
			selectQry.append("  WHERE			");
			selectQry.append("     rgtn	= ?		");

			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getCIPTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCIPTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList getAUTraceNo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT ");
			selectQry.append("   branch_utr ");
			selectQry.append(" FROM ");
			selectQry.append("   auUTRDtls ");
			selectQry.append(" WHERE ");
			selectQry.append("   rgtn = ? ");
			selectQry.append(" ORDER BY ");
			selectQry.append("   utr_position ");

			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getAUTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getAUTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}

	public ArrayList getTraceNo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT					");
			selectQry.append("     t.traceNo			"); 
			selectQry.append("  FROM					");
			selectQry.append("		TxnCipDtls t		");
			selectQry.append("  WHERE					");
			selectQry.append("     t.rgtn=?				");
			params.add(rgtn);
			paramTypes.add(0);


			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTraceNo() ", "statusTrackerDtl.jsp", "getTraceNo", t, Logger.CRITICAL, groupId);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTraceNo() ", "statusTrackerDtl.jsp", "getTraceNo", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}

		return result;
	}
	
	public int updateCustomerTraceNo(ArrayList traceData)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)traceData.get(2));
		
		try
		{
			insQry.append("	Update auUTRDtls           ");
			insQry.append(" set branch_utr= ? 				");
			
			if("AU".equalsIgnoreCase((String)traceData.get(2)))
			{
				insQry.append(" ,  updatedby_branch  = ?     	 		");
				insQry.append("	,	updateddate_branch	= " + currentdatetime + "	");
			}
			
			insQry.append("  where rgtn=? 				");
			
			
			params.add((String)traceData.get(0));
			paramTypes.add(0);
			
			if("AU".equalsIgnoreCase((String)traceData.get(2)))
			{
				params.add((String)traceData.get(3));
				paramTypes.add(0);				  
			}
			
			
			params.add((String)traceData.get(1));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)traceData.get(2));
			}
			catch(Throwable t)
			{
				Logger.log("Error in addCustomerTraceNo() in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)traceData.get(2));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in addCustomerTraceNo() in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)traceData.get(2));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}
	
	public int updateCustomerCIPTraceNo(ArrayList traceData)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		try
		{
			insQry.append("	Update TxnCipDtls           ");
			insQry.append(" set traceNo= ? where rgtn=? ");
			
			params.add((String)traceData.get(0));
			paramTypes.add(0);
			params.add((String)traceData.get(1));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)traceData.get(2));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateCustomerCIPTraceNo() in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)traceData.get(2));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updateCustomerCIPTraceNo() in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)traceData.get(2));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}
	
	public int insertCustomerTraceNo(ArrayList traceData) 
	{
	    ArrayList<Object> params = null;
	    ArrayList<Integer> paramTypes = null;
	    StringBuffer insQry = new StringBuffer();
	    int insertResult = -1;
	    String currentdatetime = SQLRepository.getCurrentDatetime((String) traceData.get(2));

	    try {
	        insQry = new StringBuffer();

	        insQry.append(" INSERT INTO auUTRDtls (     ");
	        insQry.append("     rgtn,                   ");
	        insQry.append("     branch_utr,             ");
	        insQry.append("     updatedby_branch,       ");  
	        insQry.append("     updateddate_branch,     ");  
	        insQry.append("     createdBy,              ");  
	        insQry.append("     createdDate             ");  
	        insQry.append(" )                           ");
	        insQry.append(" VALUES (                    ");
	        insQry.append(" ?,                          ");  // rgtn
	        insQry.append(" ?,                          ");  // branch_utr
	        insQry.append(" ?,                          ");  // updatedby_branch
	        insQry.append(" " + currentdatetime + ",    ");  // updateddate_branch
	        insQry.append(" ?,                          ");  // createdBy
	        insQry.append(" " + currentdatetime + "     ");  // createdDate
	        insQry.append(" )                           ");

	        params = new ArrayList<Object>();
	        paramTypes = new ArrayList<Integer>();

	        params.add((String) traceData.get(1)); // rgtn
	        paramTypes.add(0);
	        params.add((String) traceData.get(0)); // branch_utr
	        paramTypes.add(0);
	        params.add((String) traceData.get(3)); // updatedby_branch (was createdby_branch)
	        paramTypes.add(0);
	        params.add((String) traceData.get(3)); // createdBy (same as updatedby_branch)
	        paramTypes.add(0);

	        try {
	            insertResult = repository.executeQuery(insQry, params, paramTypes, (String) traceData.get(2));
	        }
	        catch(Throwable t) {
	            Logger.log("Error in insertCustomerTraceNo", "TransactionQueries.java", "insertCustomerTraceNo", t, Logger.CRITICAL, (String) traceData.get(2));
	            insertResult = -1;
	        }
	    }
	    catch(Throwable t) {
	        Logger.log("Error in insertCustomerTraceNo", "TransactionQueries.java", "insertCustomerTraceNo", t, Logger.CRITICAL, (String) traceData.get(2));
	        insertResult = -1;
	    }
	    finally {
	        insQry = null;
	        params = null;
	        paramTypes = null;
	    }

	    return insertResult;
	}
	
	public ArrayList getAlertTxnData(String groupId, String loginId, int days)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			selectQry.append(" SELECT 						");
			selectQry.append(" 		a.rgtn, 				"); //0
			selectQry.append(" 		a.sendModeCode, 		"); //1
			selectQry.append(" 		a.bookingDate, 			"); //2
			selectQry.append(" 		a.sendamount, 			"); //3
			selectQry.append(" 		b.Statuscode,			"); //4
			selectQry.append(" 		a.recvNickName, 		"); //5
			selectQry.append(" 		a.recvFirstName, 		"); //6
			selectQry.append(" 		a.recvLastName, 		"); //7
			selectQry.append(" 		a.txnRefNo, 			"); //8
			selectQry.append(" 		a.wisetransactiondid,	"); //9
			selectQry.append(" 		a.sendCountryCode,		"); //10
			selectQry.append(" 		a.sendCurrencyCode,		"); //11
			selectQry.append(" 		a.rateExpirationTime,	"); //12
			selectQry.append(" 		a.conversionRate,		"); //13
			selectQry.append(" 		b.conversionRate,		"); //14
			selectQry.append(" 		b.amtCalculated	,		"); //15
			selectQry.append(" 		a.recvAmount			"); //16
			selectQry.append(" FROM 						");
			selectQry.append(" 		Transactions a, 		");
			selectQry.append(" 		TransactionStatusDetails b 	");
			selectQry.append(" WHERE							");	
			selectQry.append(" 		a.rgtn = b.rgtn 			");
			selectQry.append(" AND	a.sendModecode in ('IBTR','WIRE','CIP')	");
			selectQry.append(" AND	b.statusCode	= '101'				");		
			selectQry.append(" AND	b.recordStatus	= 'A'				");		
			selectQry.append(" AND	a.sendGroupId	= ?					");
			selectQry.append(" AND	a.sendLoginId	= ?					");
			selectQry.append(" AND	a.bookingDate	<= " + currentdatetime + " - ?	");
			
			if("SCB".equalsIgnoreCase(groupId))
				selectQry.append(" AND	b.workflowpage NOT IN('WAITING_CUSTOMER_INPUT') AND b.workflowpage is not null and b.workflowpage != '' 	");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
			params.add(days);
			paramTypes.add(1);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getAlertTxnData() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAlertTxnData() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}

		return result;
	}
	
	public ArrayList getTxnAmtCollectionStatusDetails(String groupId, String rgtn,String status,String dateFrom,String dateTo, String sendCountryCode, String sendCurrencyCode)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result                = new ArrayList();
	
		try
		{
			selectQry.append("  SELECT									");	
			selectQry.append("		a.rgtn,                      		"); 
			selectQry.append("		a.amount,							"); 
			selectQry.append("		a.status,							"); 
			selectQry.append("		a.createdBy,						"); 
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			{
				selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.createdDate, 114)",groupId) + ",       "); 
				selectQry.append("		a.authorizedBy,						"); 
				selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.authorizedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.authorizedDate, 114)",groupId) + ", "); 
				selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.processDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.processDate, 114)",groupId) + ",	    "); 
				selectQry.append("		b.sendAmount,	               		");
				selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.bookingDate, 106) ",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.bookingDate, 114)",groupId) + ",		"); //9
				
			}
			else
			{
				selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.createdDate, 114)",groupId) + ",       "); 
				selectQry.append("		a.authorizedBy,						"); 
				selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.authorizedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.authorizedDate, 114)",groupId) + ", "); 
				selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.processDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.processDate, 114)",groupId) + ",	    "); 
				selectQry.append("		b.sendAmount,	               		");
				selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.bookingDate, 106) ",groupId) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.bookingDate, 114)",groupId) + ",		"); //9
			}
			
			selectQry.append("		b.sendCountryCode,					"); //10
			selectQry.append("		b.sendCurrencyCode,					"); //11
			selectQry.append("		c.country,							"); //12
			selectQry.append("		b.recvCountryCode,					"); //13
			selectQry.append("		b.recvCurrencyCode,					"); //14
			selectQry.append("		b.txnRefNo,							"); //15
			selectQry.append("		d.firstName,						"); //16
			selectQry.append("		d.lastName,							"); //17
			selectQry.append("		b.recvFirstName,					"); //18
			selectQry.append("		b.recvLastName,						"); //19
			selectQry.append(" CASE				   						");
			selectQry.append("		WHEN b.sendModeCode='CIP' THEN e.bankName	");
			selectQry.append("		WHEN b.sendModeCode='IBTR' THEN e.bankName	");
			selectQry.append("		WHEN b.sendModeCode='WIRE' THEN e.bankName	");
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				selectQry.append(" END bankName,				   			");	//20
			} else {
				selectQry.append(" END 'bankName',				   			");	//20
			}
			
			selectQry.append(" CASE										");
			selectQry.append("		WHEN b.sendModeCode='CIP' THEN e.accountNo		");
			selectQry.append("		WHEN b.sendModeCode='IBTR' THEN e.accountNo		");
			selectQry.append("		WHEN b.sendModeCode='WIRE' THEN e.bankBranch	");
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				selectQry.append(" END accountNo,				   			");	//21
			} else {
				selectQry.append(" END 'accountNo',							");	//21
			}
			selectQry.append(" CASE										");
			selectQry.append("		WHEN b.sendModeCode='CIP' THEN e.traceNo	");
			selectQry.append("		WHEN b.sendModeCode='IBTR' THEN e.traceNo	");
			selectQry.append("		WHEN b.sendModeCode='WIRE' THEN ''	");
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				selectQry.append(" END traceNo,				   				");	//22
			} else {
				selectQry.append(" END 'traceNo',							");	//22
			}
			selectQry.append(" 		refNo,								");	//23
			selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.amtArrivedDate, 114)",groupId) + "      "); //24
					
			selectQry.append(" FROM TxnAmtCollectionStatusDetails a,	");
			selectQry.append("		Transactions b						");	
			selectQry.append("			LEFT JOIN TxnCipDtls e ON b.rgtn = e.rgtn,   "); 
			//selectQry.append("			LEFT JOIN TxnIbtrDtls f ON b.rgtn = f.rgtn  "); 
			//selectQry.append("			LEFT JOIN TxnWireDtls g ON b.rgtn = g.rgtn, ");	
			selectQry.append("		Country c,							");
			selectQry.append("		Sender d							");
			selectQry.append(" WHERE									");	
			selectQry.append("		a.rgtn = b.rgtn						");	
			selectQry.append(" AND  b.sendCountryCode = c.countryCode	");	
			selectQry.append(" AND	b.sendGroupId = ?					");
			selectQry.append(" AND	b.sendGroupId = d.groupId			");
			selectQry.append(" AND	b.sendUserId = d.userId				");
			//selectQry.append(" AND	b.sendLoginId = d.loginId			");
			
			params.add(groupId); 
			paramTypes.add(0);		
			
			if(!sendCountryCode.equals(""))
			{	
				if(sendCountryCode.equals("Eurozone"))
				{
					String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
					selectQry.append(" AND	b.sendCountryCode IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
				}
				else
				{
					selectQry.append(" AND	b.sendCountryCode	= ?			"); 
					params.add(sendCountryCode);
					paramTypes.add(0);
				}		
			}
			
			if(!sendCurrencyCode.equals(""))
			{
				selectQry.append("	AND	b.sendCurrencyCode = ?			");
				params.add(sendCurrencyCode); 
				paramTypes.add(0);		
			}
			
			if(!rgtn.equals(""))
			{
				if(sendCountryCode.equals("SG"))
				{
					selectQry.append("	AND	b.txnRefNo LIKE ?				");
					params.add(rgtn + "%"); 
					paramTypes.add(0);	
				}
				else
				{
					selectQry.append("	AND	b.txnRefNo = ?					");
					params.add(rgtn); 
					paramTypes.add(0);	
				}
				
			}
	
			if(!status.equals(""))
			{
				selectQry.append("	AND	a.status in ('" + status + "')	");
			}
	
			if((!dateFrom.equals("")) && (!dateTo.equals("")))
			{
				selectQry.append("	AND a.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
				
				params.add(dateFrom); 
				paramTypes.add(0);	
				params.add(dateTo); 
				paramTypes.add(0);	
			}
			
			selectQry.append(" ORDER BY a.createdDate DESC	 			");
			
			try
			{
				//Logger.log("getTxnAmtCollectionStatusDetails"+selectQry + " \n  params : " + params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTxnAmtCollectionStatusDetails()","TransactionQueries.java","TransactionQueries", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnAmtCollectionStatusDetails()","TransactionQueries.java","TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
	
		return result;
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

		String groupId = "";
		if(statusData.size() > 0)
		{
			int index = statusData.size()-1;
			groupId = (String)statusData.get(index);
		}
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		for(int x=1; x < statusData.size()-1; x = x+3)
		{				   
			query		= new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			if(((String)statusData.get(x+2)).equals("A"))
			{
				query.append(" UPDATE	TxnAmtCollectionStatusDetails SET		");
				query.append("			status	= ?,							");
				query.append("			authorizedBy	= ?,					");
				query.append("			authorizedDate	= " + currentdatetime + "				");
				query.append(" WHERE	rgtn	= ?								");
				
				params.add((String)statusData.get(x+1));
				paramTypes.add(0);	
				params.add((String)statusData.get(0));
				paramTypes.add(0);
				params.add((String)statusData.get(x));
				paramTypes.add(0);				
			}
			else if(((String)statusData.get(x+2)).equals("R"))
			{
				query.append(" DELETE FROM	TxnAmtCollectionStatusDetails		");
				query.append(" WHERE rgtn	= ?									");

				params.add((String)statusData.get(x));
				paramTypes.add(0);
			}

			queries.add(query.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes); 
		}

		try 
		{
			//Logger.log("statusData>>"+statusData.toString()+"updateTxnCollStatus : "+queries.toString()+"\nparamsList:"+paramsList.toString(), "getTxnAmtCollectionStatusDetailsAction.java", "groupTxnAmtCollStatusAction", null, Logger.INFO);
			if(queries!=null && queries.size() > 0)
				result = repository.executeBatch(queries, paramsList, paramTypesList, groupId);
			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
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

	
	public ArrayList getRiskStatusComments(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    ");
		query.append(" 		a.comments,							    ");
		query.append(" 		a.recordStatus,						    ");
		query.append(" 		a.updatedDate,						    ");
		query.append(" 		a.statusCode,							");
		query.append(" 		case when um.loginid is null then a.updatedBy else um.loginid end updatedBy,							");
		query.append(" 		a.rgtn,								    ");
		query.append(" 		b.txnRefNo								");
		query.append(" FROM 									    ");
		query.append(" 		TransactionRiskDecision	a				");
		
		if("RXM".equals(groupId))
			query.append(" 			LEFT JOIN UserMaster  um  ON convert (varchar,a.updatedBy) = convert (varchar,um.userId),	");
		else
			query.append(" 			LEFT JOIN UserMaster  um  ON a.updatedBy = um.userId ,	");
		
		query.append(" 		Transactions b							");
		query.append(" WHERE 									    ");
		query.append(" 		b.sendGroupId = a.groupId				");
		query.append(" AND  b.sendUserId = a.userId					");
		//query.append(" AND  b.sendLoginId = a.loginId				");
		query.append(" AND  b.rgtn = a.rgtn							");
		query.append(" AND	a.userId		=	?			 		");
		query.append(" ORDER BY										");
		query.append("		a.updatedDate	DESC					");
		
		params.add(rgtn.substring(0, 10));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskStatusComments", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateTxnAmtCollectionStatus(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int dataArrayStart							 = 2;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+4)
			{
				insQry		= new StringBuffer();

				insQry.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
				insQry.append("		rgtn,					");		
				insQry.append("		amount,					");		
				insQry.append("		status,					");		
				insQry.append("		createdBy,				");	
				insQry.append("		createdDate,			");
				insQry.append("		refNo)					");
				insQry.append("	VALUES	(					");
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			");
				insQry.append("	" + currentdatetime + ",  ");
				insQry.append("	?)			");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				params.add((String)txnData.get(x+1));
				paramTypes.add(0);
				params.add((String)txnData.get(x+2));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x+3));
				paramTypes.add(0);
					
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("TransactionReconciliation Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnAmtCollectionStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmtCollectionStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}	
	
	public int getProcessedTransactionCount(String groupId, String loginId, Integer statusCodeFrom, Integer statusCodeTo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		int count						= 0;

		query.append(" SELECT				");
		query.append("		COUNT(a.rgtn)	");
		query.append(" FROM					");
		query.append("		Transactions a,	");
		query.append("		TransactionStatusDetails b	");
		query.append(" WHERE				");
		query.append(" 		a.rgtn = b.rgtn 	");
		query.append(" AND	a.sendGroupId = ?	");
		query.append(" AND	a.sendLoginId = ?	");
		
		if("SCB".equals(groupId) && statusCodeFrom == 0 && statusCodeTo == 0)
		{
			query.append(" AND	a.wisetransactiondid is not null and a.wisetransactiondid != ''	");
		}
		else
		{
			if(statusCodeFrom == -1 && statusCodeTo == -1)
				query.append(" AND	b.statusCode NOT IN('301','302','307','304')	");
			else
				query.append(" AND	b.statusCode BETWEEN ? AND ?	");
		}
		
		query.append(" AND	b.recordStatus = 'A'				");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		
		if("SCB".equals(groupId) && statusCodeFrom == 0 && statusCodeTo == 0)
		{}
		else
		{
			if(!(statusCodeFrom == -1 && statusCodeTo == -1))
			{
				params.add(statusCodeFrom);
				paramTypes.add(1);
				params.add(statusCodeTo);
				paramTypes.add(1);
			}
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{		
				String [] temp	= (String [])result.get(0);
				count = Integer.parseInt(""+ temp[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProcessedTransactionCount", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
			count = 0;
		}
		finally
		{
			result 	   = null;
			query      = null;
			params     = null;
			paramTypes = null;
		}		

		return count;
	}
	
	
	public ArrayList getDisbTraceNoHistory(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    ");
		query.append(" 		serviceProvider,					    ");
		query.append(" 		traceNo,							    ");
		query.append(" 		remark,								    ");
		query.append(" 		createdDate,						    ");
		query.append(" 		createdBy							    ");
		query.append(" FROM 									    ");
		query.append(" 		TxnDisbursmentDtlsHistory				");
		query.append(" WHERE 									    ");
		query.append(" 		rgtn		=	?			 		    ");
		query.append(" ORDER BY										");
		query.append("		createdDate	DESC						");
		
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbTraceNoHistory", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getTxnAmtArrivedMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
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
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //24		
		query.append(" 		b.amtCalculated,	 				"); //25
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); 
		query.append(" 		b.merchTxnSpread,	 				"); //30
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); 
		query.append(" 		b.highEduCessTaxAmt, 				"); //35
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, h.dob, 105)",groupId) + ",		");
		query.append(" 		d.address1,	 						");
		query.append(" 		d.address2,	 						");
		query.append(" 		d.address3,	 						"); //40
		query.append(" 		d.street,	 						");
		query.append(" 		d.city,	 							");
		query.append(" 		d.state,	 						");
		query.append(" 		d.zip,	 							");
		query.append(" 		a.recvAddress,	 					"); //45
		query.append(" 		a.recvCity,							");
		query.append(" 		a.recvState,	 					");
		query.append(" 		a.recvPinCode,	 					");
		query.append(" 		a.txnRefNo,	 						");
		query.append(" CASE				   						");
		query.append("		WHEN a.sendModeCode='CIP' THEN c.bankName	");
		query.append("		WHEN a.sendModeCode='IBTR' THEN c.bankName	");
		query.append("		WHEN a.sendModeCode='WIRE' THEN c.bankName	");
		query.append(" END 'bankName',				   			");	//50
		query.append(" CASE										");
		query.append("		WHEN a.sendModeCode='CIP' THEN c.accountNo	 ");
		query.append("		WHEN a.sendModeCode='IBTR' THEN c.accountNo	 ");
		query.append("		WHEN a.sendModeCode='WIRE' THEN c.bankBranch ");
		query.append(" END 'accountNo',						");	//51
		query.append(" CASE										");
		query.append("		WHEN a.sendModeCode='CIP' THEN c.traceNo	");
		query.append("		WHEN a.sendModeCode='IBTR' THEN c.traceNo	");
		query.append("		WHEN a.sendModeCode='WIRE' THEN ''	");
		query.append(" END 'traceNo',							");	//52
		query.append(" 		a.programCode	 					"); //53
		query.append(" FROM 									");
		query.append(" 		Transactions a						");
		query.append("			LEFT JOIN TxnCipDtls c ON a.rgtn = c.rgtn ,  "); 
		//query.append("			LEFT JOIN TxnIbtrDtls f ON a.rgtn = f.rgtn  "); 
		//query.append("			LEFT JOIN TxnWireDtls g ON a.rgtn = g.rgtn, ");	
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		UserMaster h						");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND  a.sendGroupId = h.groupId			");
		query.append(" AND	a.sendUserId = h.userId				");
		//query.append(" AND	a.sendLoginId = h.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");	
		query.append(" AND	a.rgtn NOT IN						");		
		query.append("	(SELECT rgtn FROM TxnAmtCollectionStatusDetails) ");		

		if(!((String)txnInfo.get(6)).equals("All"))
		{
			query.append(" AND	b.statusCode  = ? 				");
			params.add((String)txnInfo.get(6));
			paramTypes.add(0);
		}
		else
		{
			query.append(" AND (b.statusCode  = 101 OR b.statusCode  = 152 OR b.statusCode  = 301 OR b.statusCode  = 401 OR b.statusCode  = 122)  	");
		}

		if(((String)txnInfo.get(1)).equals("Eurozone"))
		{
			String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
			query.append(" AND	a.sendCountryCode IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
		}
		else
		{
			query.append(" AND	a.sendCountryCode	= ?			"); 
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
		}
		
		query.append(" AND	a.sendGroupId		= ?				");		
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	b.recordStatus		= 'A'			"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("		(SELECT roleId FROM role_mst		");
		query.append("		WHERE roleType = 'SEND')			");
		
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);

		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
				query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104) ",groupId) + "");
				
				params.add((String)txnInfo.get(7)); 
				paramTypes.add(0);	
				params.add((String)txnInfo.get(8)); 
				paramTypes.add(0);	
		}

		if(!((String)txnInfo.get(9)).equals(""))
		{
			query.append("	AND a.rgtn = ?		");
				
			params.add((String)txnInfo.get(9)); 
			paramTypes.add(0);	
		}
		
		if(!((String)txnInfo.get(10)).equals(""))
		{
			if(((String)txnInfo.get(1)).equals("SG"))
			{
				query.append("	AND a.txnRefNo LIKE ? ");
				params.add((String)txnInfo.get(10) + "%"); 
				paramTypes.add(0);	
			}
			else
			{
				if(((String)txnInfo.get(11)).equals("Y"))
					query.append("	AND a.sendUserId IN (SELECT i.sendUserId from Transactions i where i.txnRefNo = ?)	");
				else
					query.append("	AND a.txnRefNo = ?	");
				
				params.add((String)txnInfo.get(10)); 
				paramTypes.add(0);	
			}
		}

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");
		
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTransactionReportDetails(ArrayList transactionValues)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String groupId = (String)transactionValues.get(0);

		try
		{	
			selectQry.append(" SELECT							");                                                     
			selectQry.append("	a.rgtn,							");//0                                             
			selectQry.append("	a.sendUserId,					");//1                                                  
			selectQry.append("	a.sendLoginId,					");//2                                                  
			selectQry.append("  a.sendCountryCode,				");//3                                                
			selectQry.append("	a.bookingdate,					");//4
			selectQry.append("	a.sendModeCode,					");//5
			selectQry.append("	a.programCode,					");//6 
			selectQry.append("	a.sendAmount,					");//7
			selectQry.append("	a.receiveModeCode,				");//8
			selectQry.append("	a.recvNickName,					");//9
			selectQry.append("	a.recvFirstName,				");//10
			selectQry.append("	a.recvMiddleName,				");//11
			selectQry.append("	a.recvLastName,					");//12
			selectQry.append("	a.recvEmailId,					");//13
			selectQry.append("	a.recvResPhone,					");//14
			selectQry.append("	a.recvAmount,					");//15
			selectQry.append("	a.recvMobileNo,					");//16
			selectQry.append("	a.recvCity,						");//17
			selectQry.append("	a.recvState,					");//18
			selectQry.append("	a.conversionRate,				");//19
			selectQry.append("	a.groupTxnFee,					");//20
			selectQry.append("	a.custTxnFee,					");//21
			selectQry.append("	a.fircPurpose,					");//22 
			selectQry.append("	b.statusCode,					");//23
			selectQry.append("	c.description,					");//24
			selectQry.append("	a.sendGroupId,					");//25
			
			selectQry.append("	CASE WHEN e.riskScoreDtls IS NOT NULL 									");
			selectQry.append("			THEN (CASE WHEN e.riskScoreDtls LIKE '%\"NEWRECEIVER\":\"1\"%' 	");
			selectQry.append("			THEN '1' WHEN e.riskScoreDtls LIKE '%\"NEWRECEIVER\":\"0\"%' 	");
			selectQry.append("			THEN '0' ELSE 'NA' END) ELSE 'NA' END NewReceiver,				");//26
			
			selectQry.append("	d.marketingRef,					");//27
			selectQry.append("	d.pageReferer,					");//28
			selectQry.append("	f.subStatusCode,				");//29
			selectQry.append("	f.description,					");//30
			selectQry.append("	b.amtArrivedDate,				");//31
			selectQry.append("	b.payDate,						");//32
			selectQry.append("	b.payAmount,					");//33
			selectQry.append("	a.txnRefNo,						");//34	
			selectQry.append("	d.address5,						");//35	
			selectQry.append("	d.firstName,					");//36	
			selectQry.append("	d.middleName,					");//37	
			selectQry.append("	d.lastName,						");//38
			
			selectQry.append("	CASE WHEN e.riskScoreDtls IS NOT NULL 									");
			selectQry.append("			THEN (CASE WHEN e.riskScoreDtls LIKE '%\"NEWCORRIDOR\":\"1\"%' 	");
			selectQry.append("			THEN '1' WHEN e.riskScoreDtls LIKE '%\"NEWCORRIDOR\":\"0\"%' 	");
			selectQry.append("			THEN '0' ELSE 'NA' END) ELSE 'NA' END NewCorridor				");//39
			
			
			selectQry.append(" FROM								");
			selectQry.append("  Transactions a  LEFT JOIN TxnRiskScoreDetails e  on a.rgtn = e.rgtn,	"); 
			selectQry.append("  TransactionStatusDetails b LEFT JOIN SubStatus f ON b.subStatusCode = f.subStatusCode,		"); 
			selectQry.append("  Status c,						"); 
			selectQry.append("  Sender d						");
			selectQry.append(" WHERE							");
			selectQry.append("  a.rgtn	= b.rgtn				");
			selectQry.append(" AND b.statusCode	= c.statusCode	");
			selectQry.append(" AND b.recordStatus = 'A'			");
			selectQry.append(" AND sendGroupId = ?				");
			selectQry.append(" AND d.userId = a.sendUserId	    ");
			selectQry.append(" AND d.groupId = a.sendGroupId      "); 
			selectQry.append(" AND bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "");
			if(!((String)transactionValues.get(3)).equals(""))
			{	
				selectQry.append(" AND b.statusCode = ?			");              	
			}
			selectQry.append(" AND a.sendCountryCode  = ?		");  
			selectQry.append("    ORDER BY bookingdate desc		"); 

			
			params.add((String)transactionValues.get(0));
			paramTypes.add(0);

			params.add((String)transactionValues.get(1)); 
			paramTypes.add(0);
			
			params.add((String)transactionValues.get(2)); 
			paramTypes.add(0);	

			if(!((String)transactionValues.get(3)).equals(""))
			{
				params.add((String)transactionValues.get(3)); 
				paramTypes.add(0);              	
			}
			
			params.add((String)transactionValues.get(4));
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)transactionValues.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTransactionReportDetails() ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)transactionValues.get(0));				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionReportDetails() ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)transactionValues.get(0));			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getTransactionTechnicalDetails(String sendGroupId, String sendCountryCode,String dateFrom,String dateTo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append("  SELECT					");	
		query.append("  a.rgtn ,				"); 
		query.append("  a.groupId ,				"); 
		query.append("  a.webName ,				"); 
		query.append("  a.txnType ,				"); 
		query.append("  a.ipAddress ,			"); 
		query.append("  " + rgUtil.convertDateFormat("CONVERT(VARCHAR,b.bookingDate,105) ",sendGroupId) + ", "); 
		query.append("  b.sendCountryCode ,			"); 
		query.append("  a.country_code ,			"); 
		query.append("  a.country_name ,			"); 
		query.append("  a.region ,					"); 
		query.append("  a.city ,					"); 
		query.append("  a.latitude ,				"); 
		query.append("  a.longitude ,				"); 
		query.append("  a.zipcode ,					"); 
		query.append("  a.time_zone ,				"); 
		query.append("  a.isp_name ,				"); 
		query.append("  a.domain_name ,				"); 
		query.append("  a.netspeed ,				"); 
		query.append("  a.idd_code ,				"); 
		query.append("  a.area_code  				"); 
		query.append("  FROM 						"); 
		query.append("  TransactionTechnicalDetails a,	"); 
		query.append("  Transactions b 					"); 
		query.append("  WHERE							"); 
		query.append("	     a.rgtn	   = b.rgtn 		"); 
		query.append("  AND  a.groupId = b.sendGroupId 	"); 
		query.append("  AND b.sendGroupId	= ? 		"); 

			params.add(sendGroupId);
			paramTypes.add(0);

		if (!sendCountryCode.equals(""))	
		{
			query.append(" AND b.sendCountryCode = ?	");

			params.add(sendCountryCode);
			paramTypes.add(0);
		}


		if((!dateFrom.equals("")) && (!dateTo.equals("")))
		{
				query.append("	 AND b.bookingDate between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",sendGroupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",sendGroupId) + " ");
				
				params.add(dateFrom); 
				paramTypes.add(0);	
				params.add(dateTo); 
				paramTypes.add(0);	
		}

		query.append("  ORDER BY b.bookingDate			");	


		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionTechnicalDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, sendGroupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionKycDetail(String groupId, String countryCode ,String dateFrom,String dateTo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT								");											
		query.append("		a.groupId,						");	//0						 
		query.append("		a.rgtn,							");	//1				     
		query.append("		a.userId,						");	//2	
		query.append("		a.loginId,						");	//3	
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),a.callingDate,120)",groupId) + " callingDate, "); //4	
		query.append("		a.timeFrom,						");	//5	
		query.append("		a.timeFrom1,					");	//6	
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),a.senderCallingDate,120)",groupId) + " senderCallingDate,	"); //7		
		query.append("		a.senderTimeFrom,				"); //8	
		query.append("		a.senderTimeFrom1,				"); //9	
		query.append("		a.senderTimeZone,				"); //10	
		query.append("		b.mobile,						");	//11
		query.append("		b.countryCode					");	//12
		query.append(" FROM									");									     
		query.append("		TransactionKYCCallingDetails a, ");			  
		query.append("		Sender b						");	
		query.append(" WHERE								");
		query.append("		a.groupId	= b.groupId			");
		query.append(" AND	a.userId	= b.userId			");
		query.append(" AND b.groupId		= ?				");

			params.add(groupId);
			paramTypes.add(0);

		if (!countryCode.equals(""))	
		{
			query.append(" AND	b.countryCode	= ?			");

			params.add(countryCode);
			paramTypes.add(0);
		}
		
		if((!dateFrom.equals("")) && (!dateTo.equals("")))
		{
				query.append("	AND a.callingDate between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
				
				params.add(dateFrom); 
				paramTypes.add(0);	
				params.add(dateTo); 
				paramTypes.add(0);	
		}

		query.append(" ORDER BY a.callingDate				");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionKycDetail", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
			
		}

		return result;
	}
	
	public ArrayList getLendProtectResponseDetails(ArrayList lendProtectInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String groupId = (String)lendProtectInfo.get(0);

		query.append(" SELECT														");
		query.append("		a.groupId,												");//0          
		query.append("		a.userId,												");//1          
		query.append("		a.loginId,												");//2          
		query.append("		a.requestId,											");//3          
		query.append("		a.rgtn,													");//4          
		query.append("		a.mobileNumber,											");//5          
		query.append("		a.gender,												");//6          
		query.append("		a.foreName,												");//7          
		query.append("		a.middleName,											");//8          
		query.append("		a.surname,												");//9          
		query.append("		a.ipAddress,											");//10         
		query.append("		a.dlNumber,												");//11         
		query.append("		a.dlMailSort,											");//12         
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,a.dateOfBirth,105)",groupId) + ",						");//13         
		query.append("		a.buildingName,											");//14     
		query.append("		a.buildingNumber,										");//15 //new added      
		query.append("		a.flatNumber,											");//16         
		query.append("		a.street,												");//17         
		query.append("		a.city,													");//18         
		query.append("		a.county,												");//19         
		query.append("		a.postCode,												");//20         
		query.append("		a.country,												");//21         
		query.append("		a.homePhone,											");//22         
		query.append("		a.nin,													");//23         
		query.append("		a.mrzLine2,												");//24 //passportMRZ
		query.append(" CASE WHEN a.accNumber!='' THEN LEFT(REPLICATE('*', LEN(substring(a.accNumber,0 ,LEN(a.accNumber)-3))), LEN(substring(a.accNumber,0 ,LEN(accNumber)-3)))+substring(a.accNumber,LEN(a.accNumber) -3 ,5) ELSE a.accNumber  END,	");//25
		query.append("		a.accType,												");//26 
		query.append("		a.sortCode,												");//27 
		query.append("		a.bankName,												");//28 
		query.append("		a.postedFlag,											");//29 
		query.append("		a.createdDate,											");//30 
		query.append("		a.postedDate,											");//31 
		query.append("		b.responseId,											");//32 
		query.append("		b.response,												");//33 
		query.append("		b.createdDate,											");//34 
		query.append("		c.resultId,												");//35 
		query.append("		c.applicationId,										"); 
		query.append("		c.storeIdentifier,										"); 
		query.append("		c.merchantIdentifier,									"); 
		query.append("		c.clientTransactionID,									"); 
		query.append("		c.transactionStatus,									");//40 
		query.append("		c.approvedAmount,										"); 
		query.append("		c.transactionScore,										"); 
		query.append("		c.riskScore,											"); 
		query.append("		c.processedServicesStatus,								"); 
		query.append("		c.reportLink,											");//45 
		query.append("		c.responseCodes,										"); 
		query.append("		c.addressPart,											"); 
		query.append("		c.deathScreenResult,									"); 
		query.append("		c.telephonePart,										"); 
		query.append("		c.drivingLicencePart,									");//50 
		query.append("		c.nHSPart,												"); 
		query.append("		c.nIPart,												"); 
		query.append("		c.sanctionPart,											"); 
		query.append("		c.passportPart,											"); 
		query.append("		c.birthPart,											");//55 
		query.append("		c.bankAccountPart,										"); 
		query.append("		c.bankAccountVerify,									"); 
		query.append("		c.insolvencyResult,										"); 
		query.append("		c.iPGEO,												"); 
		query.append("		c.other,												");//60 
		query.append("		c.createdDate,											");//61 
		query.append("		a.request,												");//62 
		query.append("		a.sin,													");//63 
		query.append("		a.uniqueIdentifierType,									");//64 
		query.append("		a.uniqueIdentifierValue									");//65 
		query.append(" FROM															");
		query.append(" 		UserVerificationRequest a 								");
		query.append(" 		LEFT OUTER JOIN UserVerificationResponse b ON a.requestId = b.requestId	");
		query.append(" 		LEFT OUTER JOIN UserVerificationResult c ON a.requestId = c.requestId	");
		query.append(" WHERE														");
		query.append("		    a.groupId		= ?									");
		query.append(" AND	    a.country		= ?									");
		
		if(!((String)lendProtectInfo.get(3)).equals(""))
		{
			query.append("	AND 	a.postedFlag	= ?								");
		}
		
		if((((String)lendProtectInfo.get(3)).equals("C")  || ((String)lendProtectInfo.get(3)).equals("F")))
		{
			query.append(" AND	a.responseDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) ",groupId) + "and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");
			query.append(" ORDER BY														");
			query.append("		a.responseDate desc										");	

		}
		else if(((String)lendProtectInfo.get(3)).equals("P"))
		{
			query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) ",groupId) + "and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");
			query.append(" ORDER BY														");
			query.append("		a.createdDate desc										");	

		}
		else if(((String)lendProtectInfo.get(3)).equals("W"))
		{
			query.append(" AND	a.updatedDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");
			query.append(" ORDER BY														");
			query.append("		a.updatedDate desc										");	

		}
		else
		{
			query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");
			query.append(" ORDER BY														");
			query.append("		a.createdDate desc										");	
		}
		
		params.add((String)lendProtectInfo.get(0));
		paramTypes.add(0);
		params.add((String)lendProtectInfo.get(4));
		paramTypes.add(0);
		
		if(!((String)lendProtectInfo.get(3)).equals(""))
		{
			params.add((String)lendProtectInfo.get(3));
			paramTypes.add(0);
		}

		params.add((String)lendProtectInfo.get(1));
		paramTypes.add(0);
		params.add((String)lendProtectInfo.get(2));
		paramTypes.add(0);
	

		try
		{
			Logger.log("getLendProtectResponseDetails query : "+query + " \n params : " +params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)lendProtectInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)lendProtectInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLendProtectResponseDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)lendProtectInfo.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;	
		}

		return result;
	}
	
	public ArrayList getMobileResponseDetails(ArrayList mobileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String groupId = (String)mobileInfo.get(0);

		query.append(" SELECT															");
		query.append("		a.trdId AS ReqestResponseId,								");//0
		query.append("		a.requestId AS RequestId,									");//1
		query.append("		requestType AS RequestResponseType,							");//2
		query.append("		requestData AS RequestData,									");//3
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(25), a.createdDate, 113)",groupId) + " AS RequestDate,	");//4
		query.append("		a.userId AS LoginId,										");//5
		query.append("		a.userId AS UserId,											");//6
		query.append("		responseId AS ResponseId,										");//7
		query.append("		responseData AS ResponseData,								");//8
		query.append("		reason AS Reason,											");//9
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar(25), b.createdDate, 113)",groupId) + " AS ResponseDate,	");	//10	
		query.append("		b.status,													");	//11
		query.append("		a.threadId													");	//12
		query.append("	FROM															");		
		query.append(" 		TransferRequestDetails a LEFT OUTER JOIN					");
		query.append(" 		TransferResponseDetails b									");
		query.append(" 		ON a.trdId = b.trdId										");
		query.append(" WHERE															");
		query.append("		a.groupId		= ?											");
		

		if(!((String)mobileInfo.get(1)).equals(""))
		{
			query.append(" AND	b.status		= ?										");
		}
		
		if(!((String)mobileInfo.get(4)).equals(""))
		{
			query.append(" AND	a.requestId		= ?										");
		}
		
		if(!((String)mobileInfo.get(5)).equals(""))
		{
			query.append(" AND	a.userId		= ?										");
		}
		
		if(!((String)mobileInfo.get(6)).equals(""))
		{
			query.append(" AND	a.requestType	= ?										");
		}

		if(!((String)mobileInfo.get(2)).equals("")  && !(((String)mobileInfo.get(3)).equals("")))
		{
			query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)	",groupId) + " ");					
		}

		query.append(" ORDER BY														");
		query.append("		a.createdDate desc										");	


		params.add((String)mobileInfo.get(0));
		paramTypes.add(0);

		if(!((String)mobileInfo.get(1)).equals(""))
		{
			params.add((String)mobileInfo.get(1));
			paramTypes.add(0);
		}

		if(!((String)mobileInfo.get(4)).equals(""))
		{
			params.add((String)mobileInfo.get(4));
			paramTypes.add(0);
		}
		
		if(!((String)mobileInfo.get(5)).equals(""))
		{
			params.add((String)mobileInfo.get(5));
			paramTypes.add(0);
		}
		
		if(!((String)mobileInfo.get(6)).equals(""))
		{
			params.add((String)mobileInfo.get(6));
			paramTypes.add(0);
		}
		
		if(!((String)mobileInfo.get(2)).equals("")  && !(((String)mobileInfo.get(3)).equals("")))
		{
			params.add((String)mobileInfo.get(2));
			paramTypes.add(0);
			params.add((String)mobileInfo.get(3));
			paramTypes.add(0);
		}

		try
		{
			Logger.log("getMobileResponseDetails query : "+query + " \n params : " +params , "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String)mobileInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)mobileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMobileResponseDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)mobileInfo.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;	
		}

		return result;
	}


	public ArrayList getSmsList(String groupId,String dateFrom,String dateTo,String loginId,String userId,String sendFlag,String mobile,String mobileCountryCode,String selectedEventType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT							"); 
		query.append("		a.sms_id,					");//0 
		query.append("		a.groupId,					");//1 
		query.append("		a.msg,						");//2 
		query.append("		a.sms_to,					");//3 
		query.append("		a.send_flag,					");//4 
		query.append("		a.response,					");//5 
		query.append("		a.smsProviderId,				");//6 
		query.append("		b.reasonCode,					");//7 
		query.append("		c.reasonDesc,					");//8 
		query.append("		d.smsStatusCode,				");//9 
		query.append("		d.smsStatusDesc,				");//10  
		query.append("		a.created_date,					");//11 
		query.append("		a.send_date,					");//12  
		query.append("		b.ipAddress,					");//13 
		query.append("		a.userId,					");//14
		query.append("		a.sms_From,					");//15
		query.append("		b.smsDeliveryDate,				");//16
		query.append("		e.loginId,					");//17
		query.append("		f.eventName, 					");//18
		query.append("		f.description					");//19
		query.append("	FROM							"); 
		query.append("		sms_pool a 											"); 
		query.append("		LEFT OUTER JOIN valuefirst_SmsResponse b ON a.sms_id = b.sms_id					"); 
		query.append("		LEFT OUTER JOIN valuefirst_SmsFailureReason c ON b.reasonCode = c.reasonCode	"); 
		query.append("		LEFT OUTER JOIN valuefirst_SmsStatus d ON b.smsStatusCode = d.smsStatusCode		"); 
		query.append("		LEFT OUTER JOIN UserMaster e ON a.userId=e.userId,										"); 
		query.append("		EventMaster f										"); 
		query.append("  WHERE											");      
		query.append("		    a.eventId = f.eventId 							"); 
		query.append("  AND    a.groupId= ?									"); 
		if (!userId.equals(""))	
		{
			query.append(" AND    a.userId= ?                   "); 
		}
		if (!loginId.equals(""))	
		{
			query.append(" AND    e.loginId= ?                  ");  
		}
		if (!mobileCountryCode.equals("") && mobile.equals(""))	
		{
			query.append(" AND    a.sms_to like  '"+mobileCountryCode+"-%'");  
		}
		if (!mobile.equals(""))	
		{
			query.append(" AND    e.mobile= ?                   ");  
		}
		if (!sendFlag.equals(""))	
		{
			query.append(" AND    a.send_flag= ?                   "); 
		}
	
		if(!dateFrom.equals("") && !dateTo.equals(""))
		{
			if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType(groupId))) {
				query.append(" AND a.created_date BETWEEN TO_DATE(? || ' 00:00', 'DD-MM-YYYY HH24:MI') AND TO_DATE(? || ' 23:59', 'DD-MM-YYYY HH24:MI') ");
			} else {
				query.append(" AND a.created_date BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "");	
			}			
		}
	
	
		if(!selectedEventType.equals(""))
		{
			query.append(" AND f.eventId = ? ");
		}

			params.add(groupId);
			paramTypes.add(0);

		if (!userId.equals(""))	
		{		
			params.add(userId);
			paramTypes.add(0);
		}

		if (!loginId.equals(""))	
		{
			params.add(loginId);
			paramTypes.add(0);
		}

		if (!mobile.equals(""))	
		{
			params.add(mobile);
			paramTypes.add(0);
		}

		if(!sendFlag.equals(""))
		{
			params.add(sendFlag);
			paramTypes.add(0);
		}
	
		if(!dateFrom.equals("") && !dateTo.equals(""))
		{
			params.add(dateFrom);
			paramTypes.add(0);

			params.add(dateTo);
			paramTypes.add(0);
		}
	
		if(!selectedEventType.equals(""))
		{
			params.add(selectedEventType);
			paramTypes.add(0);
		}
	
			query.append("	 order by  a.created_date desc	"); 

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSmsList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}
	
	public String getTxnCountMailContent(String groupId,int dateRange)
	{
		ArrayList<Object> params		     = null;
		ArrayList<Integer> paramTypes	     = null;
		ArrayList  selectResult				 = new ArrayList();
		StringBuffer mailContent			 = new StringBuffer();
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		params.add(groupId);
		paramTypes.add(0);
		params.add(dateRange);
		paramTypes.add(1);

		params.add(groupId);
		paramTypes.add(0);
		params.add(dateRange);
		paramTypes.add(1);

		params.add(groupId);
		paramTypes.add(0);
		params.add(dateRange);
		paramTypes.add(1);
		
		try 
		{
			selectResult = repository.getRepositoryItemsFromFile("DB_TXN_CNT_AND_TXN_AMT_HTML_QRY", params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendTxnCountMail."+selectResult + " params : "+ params, "StartOfDayDaemon.java", "StartOfDayDaemon",t, Logger.CRITICAL, groupId);
		}		
		finally
		{
			params         = null;						
			paramTypes     = null;						
		}

		
		if(selectResult != null && selectResult.size() > 0)
		{
			for(int x=1;x<selectResult.size();x++)
			{
				String [] temp				 =	(String [])selectResult.get(x);	
				//mailContent.append(String.format("%-20s", temp[1])+String.format("%-8s", temp[2])+String.format("%-20s", (temp[4] + " " + temp[3]))+String.format("%-8s", temp[5])+String.format("%-20s", (temp[4] + " " + temp[6]))+String.format("%-8s", temp[7])+"\r\n");											
				mailContent.append(temp[0]);
			}
		}
		
		return mailContent.toString();
	}
	
	public ArrayList getTxnDetails(String rgtn, String strGroupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("  SELECT						"); 
		query.append(" 		sendGroupId,            ");// 0 
		query.append(" 		sendUserId,             ");// 1 
		query.append(" 		sendLoginId,            ");// 2 
		query.append(" 		sendAmount,            	");// 3 
		query.append(" 		sendModeCode,           ");// 4
		query.append(" 		programCode,            ");// 5
		query.append(" 		receiveModeCode,        ");// 6
		query.append(" 		sendRoleId,             ");// 7
		query.append(" 		receiverType            ");// 8
		query.append(" 	FROM						");
		query.append(" 		Transactions			");
		query.append(" 	WHERE						");
		query.append(" 		rgtn = ?				");
		query.append(" 	AND	sendGroupId = ?			");
	
		params.add(rgtn);
		paramTypes.add(0);

		params.add(strGroupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getTxnDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, strGroupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getAmtArrivedMTD(String groupId, String sendCountryCode)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		a.sendCountryCode,	");
		query.append("		COUNT(b.authorizedDate) AS No_of_Txn,	");
		query.append("		SUM(sendAmount) AS totalAmountArrived,	");
		query.append("		c.country			");
		query.append(" FROM						");
		query.append("		Transactions a, 	");
		query.append("		TxnAmtCollectionStatusDetails b, ");
		query.append("		Country c 			");
		query.append(" WHERE				    ");
		query.append("		a.sendGroupId = ?	");
		query.append("	AND a.rgtn = b.rgtn		");
		query.append("	AND b.authorizedDate BETWEEN cast(cast(DATEADD(dd,-(DAY(GETDATE())-1),GETDATE()) as varchar(12)) as datetime)");
		query.append("	AND " + rgUtil.convertDateFormat("CONVERT(VARCHAR, GETDATE(), 121)",groupId) + "");
		query.append("	AND (b.status='A' OR b.status='P') ");
		query.append("	AND a.sendCountryCode = ? ");
		query.append("	AND a.sendCountryCode = c.countryCode ");
		query.append(" GROUP BY					");
		query.append("		a.sendCountryCode,c.country	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAmtArrivedMTD", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}

	public ArrayList getTxnAmtCollectionStatusPullDetails(ArrayList txnInfo)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result                = new ArrayList();
		String groupId = (String)txnInfo.get(0);
		
		try
		{
			selectQry.append("  SELECT									");	
			selectQry.append("			a.rgtn,                      	"); 
			selectQry.append("			a.amount,                       "); 
			selectQry.append("			a.status,                       "); 
			selectQry.append("			a.createdBy,                    "); 
			selectQry.append("			" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.createdDate, 114)",groupId) + ",       "); 
			selectQry.append("			a.authorizedBy,                 "); 
			selectQry.append("			" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.authorizedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.authorizedDate, 114)",groupId) + ", "); 
			selectQry.append("			" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.processDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.processDate, 114)",groupId) + ",	    "); 
			selectQry.append("			b.sendAmount,	               	");
			selectQry.append("			" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.bookingDate, 114)",groupId) + ",		"); //9
			selectQry.append("			b.sendCountryCode,				"); //10
			selectQry.append("			b.sendCurrencyCode,				"); //11
			selectQry.append("			c.country,						"); //12
			selectQry.append("			b.recvCountryCode,				"); //13
			selectQry.append("			b.recvCurrencyCode,				"); //14
			selectQry.append("			f.reasonCode,					"); //15
			selectQry.append("			g.reasonDesc,					"); //16
			selectQry.append("			f.createdDate,					"); //17
			selectQry.append("			d.firstName,					"); //18
			selectQry.append("			d.middleName,					"); //19
			selectQry.append("			d.lastName,						"); //20
			selectQry.append("			b.sendLoginId,				    "); //21
			selectQry.append("			b.recvFirstName,				"); //22
			selectQry.append("			b.recvMiddleName,				"); //23
			selectQry.append("			b.recvLastName,				    "); //24
			selectQry.append("			b.txnRefNo,				    	"); //25
			selectQry.append("			b.recvBankName			    	"); //26
			selectQry.append("	FROM	TxnAmtCollectionStatusDetails a,");
			selectQry.append("			Transactions b					");
			selectQry.append("			LEFT JOIN  PaylynxACHResponse f ON b.rgtn=f.rgtn	AND  f.refType='T'					");
			selectQry.append("			LEFT JOIN  PaylynxACHReason g ON f.reasonCode=g.reasonCode,								");
			selectQry.append("			Country c,						 ");
			selectQry.append("			Sender d						 ");
			selectQry.append("	WHERE									 ");	
			selectQry.append("			a.rgtn=b.rgtn					 ");	
			selectQry.append("	AND 	b.sendCountryCode = c.countryCode");	
			selectQry.append("	AND		b.sendGroupId = ?				 ");
			selectQry.append("	AND		b.sendUserId=d.userId			 ");
			//selectQry.append("	AND		b.sendLoginId=d.loginId			 ");
			selectQry.append("	AND		b.sendGroupId=d.groupId			 ");
			
			params.add((String)txnInfo.get(0)); // groupId
			paramTypes.add(0);		
			
			if(!((String)txnInfo.get(5)).equals(""))
			{
				selectQry.append("	AND	b.sendCountryCode = ?			");
				params.add((String)txnInfo.get(5)); 
				paramTypes.add(0);		
			}
			
			if(!((String)txnInfo.get(6)).equals(""))
			{
				selectQry.append("	AND	b.sendCurrencyCode = ?			");
				params.add((String)txnInfo.get(6)); 
				paramTypes.add(0);		
			}
			
			if(!((String)txnInfo.get(1)).equals(""))
			{
				selectQry.append("	AND	a.rgtn = ?						");
				params.add((String)txnInfo.get(1)); 
				paramTypes.add(0);		
			}
	
			if(!((String)txnInfo.get(2)).equals(""))
			{
				selectQry.append("	AND	a.status in ('" + (String)txnInfo.get(2) + "')	");
			}
	
			if((!((String)txnInfo.get(3)).equals("")) && (!((String)txnInfo.get(4)).equals("")))
			{
				selectQry.append("	AND a.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
				
				params.add((String)txnInfo.get(3)); 
				paramTypes.add(0);	
				params.add((String)txnInfo.get(4)); 
				paramTypes.add(0);	
			}

			if(!((String)txnInfo.get(7)).equals(""))
			{
				selectQry.append(" AND a.rgtn IN								"); 
				selectQry.append(" 		(SELECT 								"); 
				selectQry.append("			transferNo 							"); 
				selectQry.append(" 		FROM 									"); 
				selectQry.append(" 			TransferFileGenerationDetails a, 	"); 
				selectQry.append(" 			TransferFileGeneration b 			"); 
				selectQry.append(" 		WHERE  									"); 
				selectQry.append("			a.srNo = b.srNo 					"); 
				selectQry.append(" 		AND b.groupId		= ? 				"); 
				selectQry.append(" 		AND b.countryCode	= ? 				"); 
				selectQry.append("		AND b.currencyCode	= ? 				"); 
				selectQry.append(" 		AND b.fileNumber	= ? 				"); 
				selectQry.append(" 		AND b.fileType		= 'T')				"); 

				
				params.add((String)txnInfo.get(0)); 
				paramTypes.add(0);
				params.add((String)txnInfo.get(5)); 
				paramTypes.add(0);		
				params.add((String)txnInfo.get(6)); 
				paramTypes.add(0);		
				params.add((String)txnInfo.get(7)); 
				paramTypes.add(0);		
			}
			
			selectQry.append(" ORDER BY a.createdDate DESC	 			");
			
			try
			{
				//Logger.log("getTxnAmtCollectionStatusPullDetails"+selectQry + " \n  params : " + params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnInfo.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTxnAmtCollectionStatusPullDetails()","TransactionQueries.java","TransactionQueries", t, Logger.CRITICAL,  (String)txnInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnAmtCollectionStatusPullDetails()","TransactionQueries.java","TransactionQueries", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
	
		return result;
	}

	public ArrayList getTxnAmtArrivedPullMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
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
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //24		
		query.append(" 		b.amtCalculated,	 				"); //25
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); 
		query.append(" 		b.merchTxnSpread,	 				"); //30
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); 
		query.append(" 		b.highEduCessTaxAmt, 				"); //35
		query.append(" 		f.reasonCode,						"); //36
		query.append(" 		g.reasonDesc,						"); //37
		query.append("		f.createdDate,						"); //38
		query.append("		a.txnRefNo,							"); //39
		query.append("		a.recvBankName			    		"); //40
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");
		query.append(" 		LEFT JOIN  PaylynxACHResponse f ON a.rgtn=f.rgtn  AND  f.refType='T'");
		query.append(" 		LEFT JOIN  PaylynxACHReason g ON f.reasonCode=g.reasonCode,");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");		
		query.append(" AND	a.rgtn NOT IN						");		
		query.append("	(SELECT rgtn FROM TxnAmtCollectionStatusDetails) ");		

		if(!((String)txnInfo.get(6)).equals("All"))
		{
			query.append(" AND	b.statusCode  = ? 				");
			params.add((String)txnInfo.get(6));
			paramTypes.add(0);
		}
		else
		{
			query.append(" AND (b.statusCode  = 101 OR b.statusCode  = 152 OR b.statusCode  = 301 OR b.statusCode  = 401 OR b.statusCode  = 122)  	");
		}

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	b.recordStatus		= 'A'			"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");

		
		if(!((String)txnInfo.get(9)).equals(""))// fileNumber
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
		
		if(!((String)txnInfo.get(9)).equals(""))// fileNumber
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(9));
			paramTypes.add(0);
		}

		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
				query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) ",groupId) + "and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
				
				params.add((String)txnInfo.get(7)); 
				paramTypes.add(0);	
				params.add((String)txnInfo.get(8)); 
				paramTypes.add(0);	
		}

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");
		
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}

	public ArrayList getScheduleRecurringDetails(ArrayList schRecData)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String groupId = (String)schRecData.get(0);
		
		query.append(" SELECT										");

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append("		rpId AS RP_ID,						");
		}
		else if(((String)schRecData.get(2)).equals("S"))
		{
			query.append("		strId AS SR_ID,						");
		}

		query.append("		sendUserId AS SendUserId,				");
		query.append("		sendLoginId AS SendLoginId,				");
		query.append("		sendRoleId AS SendRoleId,				");
		query.append("		sendCountryCode AS SendCountryCode,		");
		query.append("		sendCurrencyCode AS SendCurrencyCode,	");
		query.append("		recvCountryCode AS RecvCountryCode,		");
		query.append("		recvCurrencyCode AS recvCurrencyCode,	");
		query.append("		sendModeCode AS SendModeCode,			");
		query.append("		programCode AS ProgramCode,				");
		query.append("		recvGroupId AS RecvGroupId,				");
		query.append("		recvUserId AS RecvUserId,				");
		query.append("		recvLoginId AS RecvLoginId,				");
		query.append("		recvRoleId AS RecvRoleId,				");
		query.append("		recvNickName AS RecvNickName,			");
		query.append("		amount AS Amt,							");
		query.append("		bankName AS BankName,					");
		query.append("		accountNo AS AccountNo,					");

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append("		achAccId AS ACHAccId,				");
			query.append("		routingNumber AS RoutingNumber,		");
			query.append("		accountType AS AccountType,			");
			query.append("		accountHolder AS AccountHolder,		");
		}

		query.append("		noOfTransactions AS NoOfTxn,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),nextDueDate,120)",groupId) + " AS NextDueDate,				");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),startDate,120) ",groupId) + "AS StartDate,					");
		query.append("		frequency AS Frequency,					");
		query.append("		purpose AS Purpose,						");
		query.append("		personalMsg AS Msg,						");
		query.append("		status AS Status,						");

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append("		rpBookingDate AS rpBookingDate,		");
		}
		else if(((String)schRecData.get(2)).equals("S"))
		{
			query.append("		srBookingDate AS srBookingDate,		");
		}

		query.append("		updatedBy AS updatedBy,					");
		query.append("		updatedDate	AS updatedDate				");
		query.append(" FROM											");

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append("		RecurringPaymentsDetail				");
		}
		else if(((String)schRecData.get(2)).equals("S"))
		{
			query.append("		ScheduleTxnReminderDetail			");
		}

		query.append(" WHERE										");
		query.append("		sendGroupId = ?							");
		query.append(" AND	sendCountryCode = ?						");

		params.add((String)schRecData.get(0));
		paramTypes.add(0);
		params.add((String)schRecData.get(1));
		paramTypes.add(0);

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append(" AND	rpBookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	");
		}
		else if(((String)schRecData.get(2)).equals("S"))
		{
			query.append(" AND	srBookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	");
		}

		params.add((String)schRecData.get(3));
		paramTypes.add(0);
		params.add((String)schRecData.get(4));
		paramTypes.add(0);

		if(!((String)schRecData.get(5)).equals(""))
		{
			query.append(" AND	sendLoginId = ?			");
			params.add((String)schRecData.get(5));
			paramTypes.add(0);
		}
		if(!((String)schRecData.get(6)).equals(""))
		{
			query.append(" AND	status = ?				");
			params.add((String)schRecData.get(6));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItemsWithHeader(query, params, paramTypes,(String)schRecData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getScheduleRecurringDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)schRecData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getFIRCData(ArrayList fircData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT								");
		query.append("	   a.rgtn,							");//0
		query.append("	   c.firstName,						");
		query.append("	   c.middleName,					");
		query.append("	   c.lastName,						");
		query.append("	   c.address1,						");
		query.append("	   c.address2,						");//5
		query.append("	   c.city,							");
		query.append("	   c.state,							");
		query.append("	   c.zip,							");
		query.append("	   a.recvFirstName,					");
		query.append("	   a.recvMiddleName,				");//10
		query.append("	   a.recvLastName,					");
		query.append("	   a.recvAddress,					");
		query.append("	   a.recvCity,						");
		query.append("	   a.recvState,						");
		query.append("	   a.recvPinCode,					");//15
		query.append("	   a.sendCountryCode,				");
		query.append("	   a.sendCurrencyCode,				");
		query.append("	   a.bookingDate,					");
		query.append("	   a.sendAmount,					");
		query.append("	   b.payAmount,						");//20
		query.append("	   b.conversionRateApplied,			");
		query.append("	   a.groupTxnFee + a.custTxnFee fee,");
		query.append("	   a.recvBankName,					");
		query.append("	   a.recvBankBranch,				");
		query.append("	   a.recvBankCity,					");//25
		query.append("	   a.recvBankState,					");
		query.append("	   a.recvMicr,						");
		query.append("	   a.recvAccNumber,					");
		query.append("	   a.fircPurpose,					");
		query.append("	   b.payDate,						");//30
		query.append("	   c.address3,						");//31
		query.append("	   c.street,						");//32
		query.append("	   a.txnRefNo						");//33
		query.append(" FROM									");
		query.append("	   Transactions a,					");
		query.append("	   TransactionStatusDetails b,		");
		query.append("     Sender c							");
		query.append(" WHERE								");
		query.append("     a.rgtn = b.rgtn					");
		query.append(" AND a.sendGroupId = c.groupId		");
		query.append(" AND a.sendUserId = c.userId			");
		//query.append(" AND a.sendLoginId = c.loginId		");
		query.append(" AND a.sendGroupId = ?				");
		query.append(" AND a.rgtn IN ("+ (String)fircData.get(1) +") ");
		query.append(" AND b.statuscode = '203'				");

		params.add((String)fircData.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fircData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFIRCData", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)fircData.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTxnRefNo(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionCountry", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getRGTNFromRefNo(String refNo, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT                 ");
		query.append("     t.rgtn,             ");
		query.append("     t.txnRefNo,         ");
		query.append("     tsd.statusCode      ");
		query.append(" FROM                   ");
		query.append("     Transactions t,     ");
		query.append("     TransactionStatusDetails tsd ");
		query.append(" WHERE                  ");
		query.append("     t.txnRefNo = ?      ");
		query.append(" AND t.rgtn = tsd.rgtn   ");

		params.add(refNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	public ArrayList getRGTN(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo,				");
		query.append("		sendUserId,				");
		query.append("		PROCESSINGPARTNER		");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("		txnRefNo = ?			");

		params.add(rgtn);
		paramTypes.add(0);

		if(rgtn.matches("[0-9]+"))
		{		
			query.append("	OR	rgtn = ?			");

			params.add(rgtn);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getPayoutCurrencyConfigured(String txnrefno, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT											");
		query.append("		GARCC.currencyCode							");
		query.append(" FROM												");
		query.append("		transactions t								");
		query.append("		, GroupAgencyRecvCountryCurrency GARCC		");
		query.append(" WHERE											");
		query.append("		t.recvAgencyId = GARCC.agencyId 			");
		query.append("		AND t.recvCountryCode = GARCC.countryCode	");
		query.append("		AND t.recvCurrencyCode = GARCC.currencyCode	");
		query.append("		AND GARCC.ISACTIVE = 'Y'					");
		query.append("		AND GARCC.Recordstatus = 'A'				");
		query.append("		AND t.txnRefNo  = ?							");

		params.add(txnrefno);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 4120 getPayoutCurrencyConfigured \n query : " + query + "\n params: " + params + "\n result : " + result.size(), "TransactionQuery.java", "TransactionQuery", null , Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnDealDtls(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		sendGroupId,			");
		query.append("		sendCountryCode,		");
		query.append("		sendCurrencyCode,		");
		query.append("		recvCountryCode,		");
		query.append("		recvCurrencyCode,		");
		query.append("		bankId,					");
		query.append("		dealDate,				");
		query.append("		utlisationDate,			");
		query.append("		coverRate,				");//9
		query.append("		ticketNo,				");//10
		query.append("		margin,					");
		query.append("		defaultMarginFlat		");
		query.append(" FROM							");
		query.append("		TransactionDealRate		");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDealDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnDetails_1(ArrayList txnInfo)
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
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");//5
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");//10
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  //15
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		b.payAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		a.recvAccHolderName,				");//20
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		a.recvAccType,						");
		query.append(" 		a.recvMicr,							");
		query.append(" 		a.recvBankName,						");
		query.append(" 		a.recvBankBranch,					");//25
		query.append(" 		a.recvBankCity,						");
		query.append(" 		a.recvBankState,					");
		query.append(" 		a.recvIsSameBank,					");
		query.append(" 		a.recvNearestLogisticCity,			");
		query.append(" 		b.statusCode, 						");//30
		query.append(" 		e.description,	 					");
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //34
		query.append(" 		a.txnRefNo,							"); //35
		query.append(" 		a.fircPurpose,						"); //36
		query.append(" 		b.statusRemarks						"); //37
		query.append(" FROM 									");
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");		

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.rgtn	IN	("+ ((String)txnInfo.get(1)) +")	"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		query.append(" ORDER BY a.bookingDate	asc				");


		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getDisbFileMakerRecords"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}

		return result;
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
			updQry.append("		   updatedBy	= ? ,		"); 
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	"); 


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			Logger.log("updateTransactionStatus : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String)txnInfo.get(0));

			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "RGAccount.java", "Account", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionStatus", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String)txnInfo.get(0));
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnInfo.get(0));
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
	
	public int addUpdateTransactionNotes(ArrayList notesData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer query			= new StringBuffer();
		int result				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)notesData.get(0));
		try
		{
			if(((String)notesData.get(11)).equals(""))
			{
				query.append("	INSERT INTO TransactionNotes(	");
				query.append("		groupId,					");
				query.append("		loginId,					");
				query.append("		rgtn,						");
				query.append("		achId,						");
				query.append("		leadId,						");
				query.append("		notes,						");
				query.append("		height,						");
				query.append("		width,						");
				query.append("		status,						");
				query.append("		priority,					");
				query.append("		createdBy,					");
				query.append("		createdDate,				");
				query.append("		userId,						");
				query.append("		updatedBy,					");
				query.append("		updatedDate )				");
				query.append("	VALUES(							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		" + currentdatetime + ",					");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		" + currentdatetime + ")					");

				params.add((String)notesData.get(0));   
				paramTypes.add(0);                                                                    
				params.add((String)notesData.get(12));                   
				paramTypes.add(0);                                        
				params.add((String)notesData.get(2));   
				paramTypes.add(0);                                        
				params.add((String)notesData.get(3));                   
				paramTypes.add(0);                                        
				params.add((String)notesData.get(4));                   
				paramTypes.add(0);                                        
				params.add((String)notesData.get(5));                   
				paramTypes.add(0);
				params.add((String)notesData.get(6));                   
				paramTypes.add(0);
				params.add((String)notesData.get(7));                   
				paramTypes.add(0);
				params.add((String)notesData.get(8));                   
				paramTypes.add(0);
				params.add((String)notesData.get(9));                   
				paramTypes.add(0);
				params.add((String)notesData.get(10));                   
				paramTypes.add(0);
				params.add((String)notesData.get(12));                   
				paramTypes.add(0);
				params.add((String)notesData.get(10));                   
				paramTypes.add(0);

				try
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)notesData.get(0))))
						result = repository.retrieveIdentityOracle(query, params, paramTypes, (String)notesData.get(0), new String [] { "TNID" });
					else
						result = repository.retrieveIdentity(query, params, paramTypes,(String)notesData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addUpdateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)notesData.get(0));
					result = -1;
				}
			}
			else
			{
				query.append(" UPDATE TransactionNotes SET	");
				query.append("		notes		= ?,		");  
				query.append("		height		= ?,		");	 
				query.append("		width		= ?,		");  
				query.append("		updatedBy	= ?,		");  
				query.append("		updatedDate	= " + currentdatetime + "	");  
				query.append(" WHERE tnId	= ?				");

				params.add(((String)notesData.get(5)).replaceAll("\n","<br/>"));                   
				paramTypes.add(0);
				params.add((String)notesData.get(6));                   
				paramTypes.add(0);
				params.add((String)notesData.get(7));                   
				paramTypes.add(0);
				params.add((String)notesData.get(10));                   
				paramTypes.add(0);
				params.add((String)notesData.get(11));                   
				paramTypes.add(0);

				try 
				{
					result = repository.executeQuery(query, params, paramTypes, (String)notesData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addUpdateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)notesData.get(0));
					result = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addUpdateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)notesData.get(0));
			result = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query  = null;
		}
		return result;
	}

	public int updateTransactionNotes(ArrayList notesData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		int result						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)notesData.get(5));
		try
		{
			query.append(" UPDATE TransactionNotes SET	");
			query.append("		status		= ?,		");
			query.append("		height		= ?,		");
			query.append("		width		= ?,		");
			query.append("		updatedBy	= ?,		");
			query.append("		updatedDate	= " + currentdatetime + "	");
			query.append(" WHERE tnId	= ?				");

			params.add((String)notesData.get(0));                 
			paramTypes.add(0);
			params.add((String)notesData.get(1));
			paramTypes.add(0);
			params.add((String)notesData.get(2));
			paramTypes.add(0);
			params.add((String)notesData.get(3));
			paramTypes.add(0);
			params.add((String)notesData.get(4));
			paramTypes.add(0);

			try 
			{
				result = repository.executeQuery(query, params, paramTypes, (String)notesData.get(5));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)notesData.get(5));
				result = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)notesData.get(5));
			result = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query  = null;
		}
		return result;
	}
	
	public ArrayList getTransactionNotes(ArrayList notesData)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		tnId,				");//0
		query.append("		groupId,			");//1
		query.append("		loginId,			");//2
		query.append("		rgtn,				");//3
		query.append("		achId,				");//4
		query.append("		leadId,				");//5
		query.append("		notes,				");//6
		query.append("		height,				");//7
		query.append("		width,				");//8
		query.append("		status,				");//9
		query.append("		priority,			");//10
		query.append("		createdBy,			");//11
		query.append("		createdDate,		");//12
		query.append("		updatedBy,			");//13
		query.append("		updatedDate			");//14
		query.append(" FROM						");
		query.append("		TransactionNotes	");
		query.append(" WHERE				    ");
		query.append("		status = ?			");

		params.add((String)notesData.get(0));
		paramTypes.add(0);

		if(!((String)notesData.get(1)).equals(""))//loginId
		{
			query.append(" AND	userId = ?			");

			params.add((String)notesData.get(1));
			paramTypes.add(0);
		}
		if(!((String)notesData.get(2)).equals(""))//rgtn
		{
			query.append(" AND	rgtn = ?			");

			params.add((String)notesData.get(2));
			paramTypes.add(0);
		}
		if(!((String)notesData.get(3)).equals(""))//achId
		{
			query.append(" AND	achId = ?			");

			params.add((String)notesData.get(3));
			paramTypes.add(0);
		}
		if(!((String)notesData.get(4)).equals(""))//leadId
		{
			query.append(" AND	leadId = ?			");

			params.add((String)notesData.get(4));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)notesData.get(5));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionNotes", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)notesData.get(5));
		}
		finally
		{
			query = null;
		}
		return result;
	}
	
	public String getFXConversion(ArrayList fxData)
	{
		TransactionDataObj txnDataObj = new TransactionDataObj();
		//TransactionHandlerBean thb = new TransactionHandlerBean();
		GroupCurrencyRate groupCurrRate = new GroupCurrencyRate();

		txnDataObj.setTxnErrCode(null);
		txnDataObj.setTxnErrMsg(null);
		txnDataObj.setTxnErrParam(null);

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();

		String programCode = "NORMAL", sendAmtMsg = " ", sendAmtErrCode = " ";

		String groupId	= (String)fxData.get(0);
		String sendMode	= (String)fxData.get(1); 
		String receiver	= (String)fxData.get(2); 
		String amount	= (String)fxData.get(3); 
		String deliveryOption = (String)fxData.get(4); 
		String sendCountry = (String)fxData.get(5);
		String recvCountry = (String)fxData.get(6);
		String loginId = (String)fxData.get(7);
		String userId = (String)fxData.get(8);
		String destAmount = (String)fxData.get(9);

		if(amount.equals(""))
		{
			amount = destAmount;

			if((sendCountry.split("-")[0]).equals("CA"))
				sendMode	= "PAD-FDA"; 
			else if((sendCountry.split("-")[0]).equals("US"))
				sendMode	= "ACH-FDA"; 			
			else
				sendMode	= "CIP-FDA";
		}

		if(loginId.equals("DUMMYLOGINID"))
		{
			deliveryOption = recvCountry.split("-")[0] + "-" + recvCountry.split("-")[1] + "-DC-Direct Credit";
		}

		Logger.log("Login ID : "  + loginId + "\n" + "sendMode : " + sendMode + "\n" + "receiver : " + receiver + "\n" + "amount : " + amount + "\n" + "deliveryOption : " + deliveryOption, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

		programCode = sendMode.split("-")[1];
		sendMode	= sendMode.split("-")[0];
		//Validate Parameter

		if(!programCode.equals("FDA"))
		{
			if(receiver.equals("NewRecv"))
			{	
				receiver = groupId + "~" + userId + "~" + loginId + "~" + "DUMMY" +"~3~"+ deliveryOption + "~DUMMY~RECV";
			}
	
			Logger.log("Login ID : "  + loginId + "\n" + "sendMode : " + sendMode + "\n" + "receiver : " + receiver + "\n" + "amount : " + amount + "\n" + "deliveryOption : " + deliveryOption, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
	
			//Transaction Part
			//TransactionController txnControllerSTS = new TransactionController();
			String recvGroupId			= receiver.split("~")[0];
			String recvUserId			= receiver.split("~")[1];
			String recvLoginId			= receiver.split("~")[2];
			String recvNickName			= receiver.split("~")[3];
			String recvRoleId			= receiver.split("~")[4];
			String receiveModeCode		= receiver.split("~")[5];
			String receiveRoleType		= receiver.split("~")[7];
	
			//Set Sender Details
			txnDataObj.setSendGroupId(groupId);
			txnDataObj.setSendLoginId(loginId);
			txnDataObj.setSendUserId(userId);
	
			if(!loginId.equals("DUMMYLOGINID"))
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				query       = new StringBuffer();
	
				query.append(" SELECT					");
				query.append("		b.roleId,			");
				query.append("		b.roleName,			");
				query.append("		b.roleType			");		
				query.append(" FROM						");
				query.append(" 		UserMaster a, role_mst b ");
				query.append(" WHERE					");
				query.append("		a.roleId = b.roleId	");
				query.append(" AND	a.groupId = ?		");
				//query.append(" AND  a.loginId = ?		");
				query.append(" AND  a.userId = ?		");
	
				params.add(groupId);
				paramTypes.add(0);
				//params.add(loginId);
				//paramTypes.add(0);
				params.add(userId);
				paramTypes.add(0);
	
				try
				{
					result = repository.getRepositoryItems(query, params, paramTypes,groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getFXConversion", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
				}
				finally
				{
					params     = null;
					paramTypes = null;
					query      = null;
				}
	
				if(result != null && result.size() > 0)
				{
					String [] temp	= (String [])result.get(0);
	
					txnDataObj.setSendRoleId(temp[0]);
					txnDataObj.setSendRoleName(temp[1]);
					txnDataObj.setSendRoleType(temp[2]);
				}
			}
			else
			{
				txnDataObj.setSendRoleId("2");
				txnDataObj.setSendRoleName("SENDER");
				txnDataObj.setSendRoleType("SEND");
			}
	
			//Set Receiver Details
			txnDataObj.setRecvGroupId(recvGroupId);
			txnDataObj.setRecvUserId(recvUserId);
			txnDataObj.setRecvLoginId(recvLoginId);
			txnDataObj.setRecvNickName(recvNickName);
			txnDataObj.setRecvRoleId(recvRoleId);
			txnDataObj.setRecvRoleType(receiveRoleType);
	
			//Set Transaction Details
			txnDataObj.setProgramCode(programCode);
	
			txnDataObj.setSendCountryCode(sendCountry.split("-")[0]);
			txnDataObj.setSendCurrencyCode(sendCountry.split("-")[1]);
			txnDataObj.setRecvCountryCode(recvCountry.split("-")[0]);
			txnDataObj.setRecvCurrencyCode(recvCountry.split("-")[1]);
	
			if(programCode.equals("FDA") || programCode.equals("PAYMENTFDA"))
			{
				txnDataObj.setTransactionDestinationAmount(""+amount); //Set Destination Amount
	
				if(txnDataObj.getTransactionDestinationAmount() == null || txnDataObj.getTransactionDestinationAmount().equals("null"))
					txnDataObj.setTransactionDestinationAmount("0");
			}
			else
			{
				txnDataObj.setTransactionAmount(amount);
	
				if(txnDataObj.getTransactionAmount() == null || txnDataObj.getTransactionAmount().equals("null"))
					txnDataObj.setTransactionAmount("0");
			}
	
			txnDataObj.setSendModeCode(sendMode);		
	
			txnDataObj.setReceiveModeCode(receiveModeCode);
	
			boolean isRiskLimitCompatible = false;
	
			try
			{
				if(programCode.equals("FDA") || programCode.equals("PAYMENTFDA"))
				{
					//thb.getFixDestAmtTransactionData(txnDataObj);
					getFixDestAmtTransactionData(txnDataObj);
					txnDataObj.setTransactionDestinationAmount(""+amount); //Set Destination Amount
				}
				else
				{
					Logger.log("\n 4849 Transaction Queries, ","TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
					//thb.getTransactionData(txnDataObj);
					if(txnDataObj.getSendGroupId().equals("ALN"))
						getAgentTransactionData(txnDataObj);
					else
						getTransactionData(txnDataObj);
				}
	
				isRiskLimitCompatible = txnDataObj.isRiskLimitCompatible();			
			}
			catch(Throwable t)
			{
				sendAmtMsg = "Error: Record Not Added. " + t;
			}
	
			Logger.log("\n 4863 Login ID Transaction Queries: "  + loginId + "\n" + "isRiskLimitCompatible : " + isRiskLimitCompatible + "\n" + "txnDataObj.isFeeDefine() : " + txnDataObj.isFeeDefine() + "\n" + "txnDataObj.isCurrencyRateDefine() : " + txnDataObj.isCurrencyRateDefine() + "\n" + "txnDataObj.isServiceChargeDefine() : " + txnDataObj.isServiceChargeDefine() + "\n" + "txnDataObj.getTxnErrCode() : " + txnDataObj.getTxnErrCode() + "\n" + "txnDataObj.getTxnErrMsg() : " + txnDataObj.getTxnErrMsg(), "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
	
			Logger.log("\n 4866 Txn : Login ID : "  + loginId + "\n" 
						+ "sendModeCode : " + txnDataObj.getSendModeCode() + "\n" 
						+ "programCode : " + txnDataObj.getProgramCode() + "\n" 
						+ "sendAmount : " + txnDataObj.getTransactionAmount() + "\n" 
						+ "recvAmount : " + txnDataObj.getTransactionDestinationAmount() + "\n" 
						+ "conversionRate : " + txnDataObj.getConversionRate() + "\n" 
						+ "groupTxnSpread : " + txnDataObj.getGroupTxnSpread() + "\n" 
						+ "rgTxnSpread : " + txnDataObj.getRgTxnSpread() + "\n" 
						+ "totalSpread : " + txnDataObj.getTotalSpread() + "\n" 
						+ "merchTxnSpread : " + txnDataObj.getMerchTxnSpread()  + "\n" 
						+ "spreadflatPercFlag : " + txnDataObj.getCurrRateFlatPercFlag() + "\n" 
						+ "groupTxnFee : " + txnDataObj.getGroupTxnFee() + "\n" 
						+ "custTxnFee : " + txnDataObj.getCustTxnFee() + "\n" 
						+ "feeFlatPercFlag : " + txnDataObj.getFeeFlatPercFlag() + "\n" 
						+ "groupServiceCharge : " + txnDataObj.getGroupServiceCharge() + "\n" 
						+ "custServiceCharge : " + txnDataObj.getCustServiceCharge() + "\n" 
						+ "serviceChargeFlatPercFlag : " + txnDataObj.getServiceChargeFlatPercFlag() + "\n" 
						+ "fircFlag : " + txnDataObj.getFircFlag() + "\n" 
						+ "fircFee : " + txnDataObj.getFircFee() + "\n" 
						+ "recvLoginId : " + txnDataObj.getRecvLoginId() + "\n" 
						+ "recvRoleId : " + txnDataObj.getRecvRoleId() + "\n" 
						+ "groupTransactionId : " + txnDataObj.getGroupTransactionId()
						, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
	
			if(isRiskLimitCompatible)
			{
				if(txnDataObj.isFeeDefine() && txnDataObj.isCurrencyRateDefine() && txnDataObj.isServiceChargeDefine() && (txnDataObj.getTxnErrCode() == null || txnDataObj.getTxnErrCode().equals("")))
				{
					//Final Send Amount				
				}
				else
				{
					sendAmtMsg = txnDataObj.getTxnErrMsg();
					sendAmtErrCode = txnDataObj.getTxnErrCode();
				}
			}
			else
			{
				sendAmtMsg = txnDataObj.getTxnErrMsg();
				sendAmtErrCode = txnDataObj.getTxnErrCode();
			}
			//End Transaction Part
	
			DecimalFormat df = new DecimalFormat("0.00");
	
			String conversionRate = "0.0";
				
			conversionRate = String.valueOf(Double.parseDouble("" + txnDataObj.getConversionRate()) - (Double.parseDouble("" + txnDataObj.getConversionRate()) * Double.parseDouble("" + txnDataObj.getTotalSpread())));
	
			if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > txnDataObj.getDecimalValue())
			{
				conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+ (txnDataObj.getDecimalValue()+1));
			}
	
			if(programCode.equals("FDA") || programCode.equals("PAYMENTFDA"))
			{
				return df.format(Double.parseDouble(""+txnDataObj.getTransactionDestinationAmount())) +  
				"|" + df.format(Double.parseDouble(""+conversionRate)) + 
				"|" + df.format(Double.parseDouble(""+(Double.parseDouble("" + txnDataObj.getGroupTxnFee()) + Double.parseDouble("" + txnDataObj.getCustTxnFee())))) +  
				"|" + df.format(Double.parseDouble(""+ txnDataObj.getTransactionAmount())) +
				"|" + sendAmtMsg + 
				"|" + isRiskLimitCompatible + 
				"|" + recvCountry.split("-")[1] + 
				"|" + sendAmtErrCode;
			}
			else
			{
				return df.format(Double.parseDouble(""+txnDataObj.getTransactionDestinationAmount())) +  
				"|" + df.format(Double.parseDouble(""+conversionRate)) + 
				"|" + df.format(Double.parseDouble(""+(Double.parseDouble("" + txnDataObj.getGroupTxnFee()) + Double.parseDouble("" + txnDataObj.getCustTxnFee())))) +  
				"|" + df.format(Double.parseDouble(""+ (Double.parseDouble("" + amount) - (Double.parseDouble("" + txnDataObj.getGroupTxnFee()) + Double.parseDouble("" + txnDataObj.getCustTxnFee()))))) +
				"|" + sendAmtMsg + 
				"|" + isRiskLimitCompatible + 
				"|" + sendCountry.split("-")[1] + 
				"|" + sendAmtErrCode;
			}
		}
		else
		{	
			String conversionRate = "0.0";
			String totalSpread = "0.0";
			String totalFee = "0.0";
			
			if((sendCountry.split("-")[0]).equals("CA"))
			{
				sendMode = "PAD"; 
				totalFee = "4.0";
			}
			else
			{
				sendMode = "CIP";
				totalFee = "0.0";
			}

			result = new ArrayList();	

			try
			{
				result = groupCurrRate.getExchangeRate(groupId, sendCountry.split("-")[0], sendCountry.split("-")[1],recvCountry.split("-")[0],recvCountry.split("-")[1],sendMode,"NORMAL","MIN","2");//groupCurrencyrateCntrl
			}
			catch(Throwable t)
			{
				Logger.log("Error in getExchangeRate : ", "getQTStatistics.jsp", "getQTStatistics", t, Logger.CRITICAL, groupId);
			}

			DecimalFormat df = new DecimalFormat("0.00");

			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
				conversionRate	= temp[0];
				totalSpread	= temp[5];
				//Conversion rate after applying the total spread
				conversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));

				if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > txnDataObj.getDecimalValue())
				{
					conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+ (txnDataObj.getDecimalValue()+1));
				}
			}
			
			return ("0" +  
			"|" + df.format(Double.parseDouble(""+conversionRate)) + 
			"|" + totalFee +  
			"|" + Math.round((Double.parseDouble(""+amount) / Double.parseDouble(""+conversionRate))+Double.parseDouble(totalFee)) +
			"|" + "0" + 
			"|" + "0" + 
			"|" + EnvProperties.getFieldName("label.common.currency." + recvCountry.split("-")[1], "en") +
			"|" + "0");	
		}
	}
	
	public HashMap getTxnNotesList(String rgtnList, String loginIdList, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		HashMap txnNotesMap			= new HashMap();

		if(rgtnList!=null && !rgtnList.equals(""))
		{
			String [] rgtnListArr = rgtnList.split(",");
			String [] loginIdListArr = loginIdList.split(",");

			query.append(" SELECT							");
			query.append("		tnId,						");//0
			query.append("		groupId,					");//1
			query.append("		loginId,					");//2
			query.append("		rgtn,						");//3
			query.append("		achId,						");//4
			query.append("		leadId,						");//5
			query.append("		notes,						");//6
			query.append("		height,						");//7
			query.append("		width,						");//8
			query.append("		status,						");//9
			query.append("		priority,					");//10
			query.append("		createdBy,					");//11
			query.append("		createdDate,				");//12
			query.append("		updatedBy,					");//13
			query.append("		updatedDate					");//14
			query.append(" FROM								");
			query.append("		TransactionNotes			");
			query.append(" WHERE							");
			query.append("		status = 'A'				");
			query.append(" AND	(							");
				
			if(rgtnListArr.length > 0)
			{
				query.append("rgtn IN	( ");

				for(int count = 0 ; count < rgtnListArr.length ; count++)
				{
					if(count == (rgtnListArr.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	rgtn	IN ( ");
					else
						query.append("?, ");
				
					params.add(rgtnListArr[count]);
					paramTypes.add(0);
				}
			}

			query.append("  OR											");

			if(loginIdListArr.length > 0)
			{
				query.append("userId IN	( ");

				for(int count = 0 ; count < loginIdListArr.length ; count++)
				{
					if(count == (loginIdListArr.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	userId	IN ( ");
					else
						query.append("?, ");
				
					params.add(loginIdListArr[count]);
					paramTypes.add(0);
				}
			}
			
			query.append("  )											");

			try
			{
				result = repository.getRepositoryItems(query,params,paramTypes, groupId);

				ArrayList docUploadListKYC = new ArrayList();

				if(result != null && result.size() > 0)
				{
					for(int x=0; x < result.size(); x++)
					{
						String [] temp	= (String [])result.get(x);

						if(temp[2] != null && !temp[2].equals(""))//loginId
							txnNotesMap.put(temp[2],temp);
						else if(temp[3] != null && !temp[3].equals("") && !temp[3].equals("0"))//rgtn
							txnNotesMap.put(temp[3],temp);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnNotesList", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		return txnNotesMap;
	}
	
	public ArrayList getTransactionNotesHistory(ArrayList notesData)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		a.tnhId,				");//0
		query.append("		a.tnId,				");//1
		query.append("		a.groupId,			");//2
		query.append("		a.userId,				");//3
		query.append("		a.loginId,			");//4
		query.append("		a.rgtn,				");//5
		query.append("		a.achId,				");//6
		query.append("		a.leadId,				");//7
		query.append("		a.notes,				");//8
		query.append("		a.height,				");//9
		query.append("		a.width,				");//10
		query.append("		a.status,				");//11
		query.append("		a.priority,			");//12
		query.append("		a.triggerDate,		");//13
		query.append("		case when um.loginid is null then a.updatedBy else um.loginid end updatedBy,			");//14
		query.append("		a.updatedDate			");//15
		query.append(" FROM						");
		query.append("		TransactionNotesHistory	a ");
		query.append(" 			LEFT JOIN UserMaster  um  ON a.updatedBy = um.userId	");
		query.append(" WHERE				    ");
		query.append("		a.groupId = ?		");
		query.append(" AND	a.userId = ?		");
		query.append(" ORDER BY					");
		query.append("		a.updatedDate desc	");

		params.add((String)notesData.get(0));
		paramTypes.add(0);
		params.add((String)notesData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)notesData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionNotes", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)notesData.get(0));
		}
		finally
		{
			query = null;
		}
		return result;
	}
	
	public int updateTxnPurpose(ArrayList lstTransactionUpdateList)
	{
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updateQry		        = new StringBuffer();
		ArrayList quries	                = new ArrayList();
		int updateResult		            = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)lstTransactionUpdateList.get(4));

		try
		{
			updateQry		= new StringBuffer();

			updateQry.append(" UPDATE Transactions SET	");
			updateQry.append("		fircPurpose = ?		");
			updateQry.append(" WHERE rgtn = ?			");	
			updateQry.append(" AND sendGroupId = ?		");
			updateQry.append(" AND sendUserId = ?		");
			//updateQry.append(" AND sendLoginId = ?		");
			
			quries.add(updateQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)lstTransactionUpdateList.get(3));
			paramTypes.add(0);

			params.add((String)lstTransactionUpdateList.get(2));
			paramTypes.add(0);	
			
			params.add((String)lstTransactionUpdateList.get(4));
			paramTypes.add(0);	

			params.add((String)lstTransactionUpdateList.get(5));
			paramTypes.add(0);	

			//params.add((String)lstTransactionUpdateList.get(6));
			//paramTypes.add(0);	

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updateQry		= new StringBuffer();

			updateQry.append(" UPDATE TransactionStatusDetails SET		");
			updateQry.append("		statusRemarks = ?,					");
			updateQry.append("		updatedBy = ?,						");
			updateQry.append("		updatedDate = " + currentdatetime + "				");
			updateQry.append(" WHERE rgtn = ?							");		
			
			quries.add(updateQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)lstTransactionUpdateList.get(0));
			paramTypes.add(0);

			params.add((String)lstTransactionUpdateList.get(5));
			paramTypes.add(0);

			params.add((String)lstTransactionUpdateList.get(2));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{				
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)lstTransactionUpdateList.get(4));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnPurpose", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, (String)lstTransactionUpdateList.get(4));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnPurpose", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, (String)lstTransactionUpdateList.get(4));
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updateQry  = null;
			quries	   = null;
			paramsList = null;
			paramTypesList = null;
		}
		return updateResult;
	}

	public ArrayList getSender1stTxn(ArrayList txnCorridorData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT 												");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,MIN(a.bookingDate),106)",(String)txnCorridorData.get(0)) + ",		 ");//0
		query.append("		a.sendLoginId					");//1
		query.append("	FROM 								");
		query.append("		Transactions a					");
		query.append("	WHERE 								");
		query.append("		a.sendGroupId		= ?			");
		query.append("	AND	a.sendLoginId		= ?			");		

		params.add((String)txnCorridorData.get(0));
		paramTypes.add(0);
		params.add((String)txnCorridorData.get(1));
		paramTypes.add(0);

		if(!((String)txnCorridorData.get(2)).equals(""))
		{
			query.append("	AND	a.sendCountryCode	= ?		");
			params.add((String)txnCorridorData.get(2));
			paramTypes.add(0);
		}

		if(!((String)txnCorridorData.get(3)).equals(""))
		{
			query.append("	AND	a.sendCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(3));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(4)).equals(""))
		{
			query.append("	AND	a.recvCountryCode	= ?		");
			params.add((String)txnCorridorData.get(4));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(5)).equals(""))
		{
			query.append("	AND	a.recvCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(5));
			paramTypes.add(0);
		}		
		
		query.append("	GROUP by a.sendLoginId				");
		
		try
		{
			//Logger.log("getSender1stTxn", "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnCorridorData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getSender1stTxn", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnCorridorData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}

	public ArrayList getCustBankAccDetails(ArrayList custData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query					= new StringBuffer();
		ArrayList result					= new ArrayList();
		
		query.append(" SELECT DISTINCT						");
		query.append("		bankName,						");//0
		query.append("		accountNo,						");//1
		query.append("		bankBranch,						");//2
		query.append("		traceNo,						");//3
		query.append("		swiftCode,						");//4
		query.append("		bsbCode,						");//5
		query.append("		countryCode						");//6
		query.append("	FROM								");
		query.append("		TxnCipDtls a,			 		");
		query.append("		TransactionS b, 				");
		query.append("		TransactionStatusDetails c 		");
		query.append("	WHERE								");
		query.append("		 a.rgtn = b.rgtn				");
		query.append("	AND	 a.rgtn = c.rgtn				");
		query.append("	AND  c.recordStatus ='A'			");
		query.append("	AND  c.statusCode not in(301,302,303)");
		query.append("	AND  b.sendLoginId = ?				");
		query.append("	AND  b.sendCountryCode = ?			");
		query.append("	AND  b.sendModeCode = ?				");

		params.add((String)custData.get(0));
		paramTypes.add(0);
		params.add((String)custData.get(1));
		paramTypes.add(0);
		params.add((String)custData.get(2));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)custData.get(3));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCustBankAccDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)custData.get(3));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public boolean isCheckUserLastTxn(String groupId, String userId, String loginId, String CountryCode, String CurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= true;
		StringBuffer selectQry			= new StringBuffer();

		selectQry.append("  select a.rgtn from transactions a , TransactionStatusDetails b  ");
		selectQry.append("  where a.sendGroupId = ?      									");
		selectQry.append("  AND a.sendUserId = ?			      							");
		//selectQry.append("  AND a.sendLoginId = ?					      					");
		selectQry.append("  AND a.sendCountryCode 	= ?					      				");
		selectQry.append("  AND a.sendCurrencyCode  = ?					      				");
		selectQry.append("  AND a.rgtn = b.rgtn      										");
		selectQry.append("  AND b.statusCode = 203      									");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		//params.add(loginId);
		//paramTypes.add(0);
		params.add(CountryCode);
		paramTypes.add(0);
		params.add(CurrencyCode);
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = false;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isCheckUserLastTxn", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectQry		= null;
		}	

		return result;
	}
	
	public ArrayList getRequestMoneyDetails(String rmId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		insQry.append(" SELECT  ");
		insQry.append("		recvFirstName,	");  
		insQry.append("		recvLastName,	");  
		insQry.append("		sendFirstName,	");  
		insQry.append("		sendLastName,	");  
		insQry.append("		nickName,		");  
		insQry.append("		emailId,		"); 
		insQry.append("		recvMobileNo	"); 
		insQry.append("	FROM RequestMoney "); 		
		insQry.append("	WHERE rmId = ?	");																	
																				
		params.add(rmId);
		paramTypes.add(0);

		insQry.append(" ORDER BY createdDate DESC ");

		try
		{
			result = repository.getRepositoryItems(insQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			insQry      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList txnRiskScoreData(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append(" SELECT								");
		query.append("		riskScoreDtls	 				");				
		query.append(" FROM									");
		query.append("		TxnRiskScoreDetails				");  
		query.append(" WHERE								");			
		query.append("		rgtn	= ?						");
																					
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in TransactionQueries.java", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;	
	}
	
	public int insertTransactionLimitDetails(ArrayList txnLimitData)
	{  
		ArrayList quries		        = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{		
			insQry.append(" INSERT INTO TransactionLimitDetails (	");
			insQry.append(" rgtn,						");		//0	
			insQry.append(" groupId,					");		//1
			insQry.append(" userId,						");		
			insQry.append(" loginId,					");		
			insQry.append(" roleId,						");			
			insQry.append(" bookingDate,				");		
			insQry.append(" sendCountryCode,			");		
			insQry.append(" sendCurrencyCode,			");	
			insQry.append(" sendAmount,					");	
			insQry.append(" conversionRate,				");		
			insQry.append(" countryCodeUS,				");
			insQry.append(" currencyCodeUS,				");	
			insQry.append(" sendAmountUS,				");	
			insQry.append(" conversionRateUS			");		
			insQry.append(" ) VALUES (					");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ?)							");							     
																																																																																   
			params.add((String)txnLimitData.get(0));//rgtn
			paramTypes.add(0);
			params.add((String)txnLimitData.get(1));//groupId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(2));//userId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(2));//loginId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(4));//roleId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(5));//bookingDate
			paramTypes.add(0);
			params.add((String)txnLimitData.get(6));//sendCountryCode
			paramTypes.add(0);
			params.add((String)txnLimitData.get(7));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)txnLimitData.get(8));//sendAmount
			paramTypes.add(0);
			params.add((String)txnLimitData.get(9));//conversionRate
			paramTypes.add(0);
			params.add((String)txnLimitData.get(10));//countryCodeUS
			paramTypes.add(0);
			params.add((String)txnLimitData.get(11));//currencyCodeUS
			paramTypes.add(0);
			params.add((String)txnLimitData.get(12));//sendAmountUS
			paramTypes.add(0);
			params.add((String)txnLimitData.get(13));//conversionRateUS
			paramTypes.add(0);
				
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)txnLimitData.get(1));
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertTransactionLimitDetailsInsert", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnLimitData.get(1));
				insertResult = -1;
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTransactionLimitDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnLimitData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;
		}
		return insertResult;
	}
	
	public int addUserOTPDetails(ArrayList otpInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)otpInfo.get(0));
		
		try
		{
				insQry.append(" INSERT INTO UserOTPDetails (");
				insQry.append("		groupId,				");
				insQry.append("		userId,					");
				insQry.append("		txnType,				");
				insQry.append("		URL,					");
				insQry.append("		expiryDate,				");
				insQry.append("		statusFlag,				");
				insQry.append("		createdBy,				"); 
				insQry.append("		createdDate,			");								
				insQry.append("		updatedBy,				"); 
				insQry.append("		updatedDate) VALUES (	"); 
				insQry.append("		?, ?, ? , ?, 		    ");
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)otpInfo.get(0)))) {
					insQry.append("	TO_DATE(?, 'YYYY-MM-DD'),  " );				
				} else {
					insQry.append("			?, 				" );		
				}	
				insQry.append("	?, ?," + currentdatetime + ", ?," + currentdatetime + ")	    ");

				params.add((String)otpInfo.get(0));
				paramTypes.add(0);
				params.add((String)otpInfo.get(1));
				paramTypes.add(0);
				params.add((String)otpInfo.get(2));
				paramTypes.add(0);
				params.add((String)otpInfo.get(3));
				paramTypes.add(0);
				params.add((String)otpInfo.get(4));
				paramTypes.add(0);
				params.add((String)otpInfo.get(5));
				paramTypes.add(0);
				params.add((String)otpInfo.get(6));
				paramTypes.add(0);
				params.add((String)otpInfo.get(7));
				paramTypes.add(0);
		
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)otpInfo.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)otpInfo.get(0), new String [] { "ULID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)otpInfo.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)otpInfo.get(0), new String [] { "ulId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)otpInfo.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addUserOTPDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)otpInfo.get(0));
					insertResult = -1;
				}
				finally
				{
					insQry	   = null;
					params     = null;
					paramTypes = null;	
				}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addUserOTPDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)otpInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int addTxnAcceptanceStatus(ArrayList txnStatus)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnStatus.get(1));
		try
		{
			insQry.append(" INSERT INTO transactionAcceptanceStatus(	");
			insQry.append("		rgtn,									");
			insQry.append("		sendGroupId,							");
			insQry.append("		sendUserId,								");
			insQry.append("		sendLoginId,							");
			insQry.append("		createdDate,							");
			insQry.append("		accptStatus,createdBy) VALUES (			"); 
			insQry.append("		?, ?, ?, ?, " + currentdatetime + ",?,?)				");

			params.add((String)txnStatus.get(0));
			paramTypes.add(0);
			params.add((String)txnStatus.get(1));
			paramTypes.add(0);
			params.add((String)txnStatus.get(2));
			paramTypes.add(0);
			params.add((String)txnStatus.get(2));
			paramTypes.add(0);
			params.add((String)txnStatus.get(4));
			paramTypes.add(0);
			params.add((String)txnStatus.get(2));
			paramTypes.add(0);

			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnStatus.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addTxnAcceptanceStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnStatus.get(1));
				insertResult = -1;
			}
			finally
			{
				insQry	   = null;
				params     = null;
				paramTypes = null;	
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTxnAcceptanceStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnStatus.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int updateUserOTPDetails(String url, String groupId,String userId,int ulId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;

		try
		{		
			updQry.append(" UPDATE UserOTPDetails SET	");
			updQry.append("		URL				= ?		");
			updQry.append("	WHERE 						");
			updQry.append("		groupId			= ?		");	
			updQry.append("	AND	userId			= ?		");	
			updQry.append("	AND	ulId			= ?		");	
			
			params.add(url);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(ulId);
			paramTypes.add(1);
			
			Logger.log("updateUserOTPDetails update queryyyyyyyy "+updQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserOTPDetails update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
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
	
	public int updateTxnDetails(ArrayList formData)
	{      
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList quries	            				= new ArrayList();
		StringBuffer updQry             				= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult                				= -1;
		
		try
		{
			int result = checkPromoDtls((String)formData.get(3),(String)formData.get(0));

			if (result == 1)
			{
				updQry.append(" UPDATE	transactions  SET		");

				if(((String)formData.get(7)).equals("FD"))
				{	
					updQry.append("		groupTxnFee		= '0',		");
				}
				else if(((String)formData.get(7)).equals("FW"))
				{
					updQry.append("		groupTxnFee		= '0',		");
					updQry.append("		custTxnFee		= '0',		");
				}
				else if(((String)formData.get(7)).equals("EP") && ((String)formData.get(8)).equals("TECHMAHINDRA"))
				{
					updQry.append("		groupTxnFee		= '236',		");
					updQry.append("		custTxnFee		= '0',		");
				}

				updQry.append("		sendAmount		= ?,		");
				updQry.append("		conversionRate	= ?			");	
				updQry.append(" WHERE	sendGroupId	= ?			");
				updQry.append(" AND	sendUserId		= ?			");
				//updQry.append(" AND	sendLoginId		= ?			");
				updQry.append(" AND	rgtn			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();


				params.add((String)formData.get(6));//sendAmount
				paramTypes.add(0);
				params.add((String)formData.get(4));//conversionRate
				paramTypes.add(0);
				params.add((String)formData.get(0));//sendGroupId
				paramTypes.add(0);
				params.add((String)formData.get(1));//sendUserId
				paramTypes.add(0);
				//params.add((String)formData.get(2));//sendLoginId
				//paramTypes.add(0);						
				params.add((String)formData.get(3));//rgtn
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);

				updQry = new StringBuffer();

				updQry.append(" UPDATE TransactionStatusDetails SET			");
				updQry.append(" 	serviceTaxAmt	= ? 					");	
				updQry.append(" WHERE	rgtn	= ?							");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)formData.get(5));//serviceTaxAmt
				paramTypes.add(0);
				params.add((String)formData.get(3));//rgtn
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				try 
				{
					updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)formData.get(0));
					Logger.log("query :"+quries + " \nparams : "+paramsList, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)formData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTxnDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)formData.get(0));
					updateResult = -1;
				}	
			}
			else
			{
				updateResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)formData.get(0));
			updateResult = -1;
		}
		finally{
			
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public int checkPromoDtls(String rgtn,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT rgtn, promoId, value FROM PromoBenefits WHERE rgtn = ?");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkPromoDtls : "+selectRecordQry.toString(), "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = 1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPromoDtls", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			recordData 	= null;			
		}		

		return result;
	}	
	
	public ArrayList getRequestMoneyRecv(String rmId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");					
		query.append("		groupId,	 				");// 0   
		query.append("		loginId, 					");// 1  
		query.append("		nickName,					");// 2
		query.append("		registrationDate, 			");// 3 
		query.append("		recvFirstName,				");// 4 
		query.append("		recvMiddleName,				");// 5
		query.append("		recvLastName,				");// 6   
		query.append("		gender,						");// 7  
		query.append("		dob,						");// 8  
		query.append("		address1,					");// 9
		query.append("		countryCode,				");// 10 
		query.append("		state,						");// 11
		query.append("		city,						");// 12
		query.append("		pinCode,					");// 13
		query.append("		emailId,					");// 14
		query.append("		resPhone,					");// 15
		query.append("		offPhone,					");// 16
		query.append("		recvMobileNo,				");// 17
		query.append("		fax,						");// 18
		query.append("		receiveModeCode,			");// 19
		query.append("		accHolderName,				");// 20
		query.append("		accNumber,					");// 21
		query.append("		accType,					");// 22
		query.append("		micr,						");// 23
		query.append("		bankName,					");// 24
		query.append("		bankBranch,					");// 25
		query.append("		bankCity,					");// 26
		query.append("		bankState,					");// 27
		query.append("		isSameBank,					");// 28
		query.append("		nearestLogisticCity,		");// 29
		query.append("		sendAmount,					");// 30
		query.append("		sendCountryCode,			");// 31
		query.append("		sendCurrencyCode,			");// 32
		query.append("		status,						");// 33
		query.append("		sendFirstName,				");// 34
		query.append("		sendLastName,				");// 35
		query.append("		sendMobileNo,				");// 36 
		query.append("		createdBy,					");// 37
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, createdDate, 100)",groupId) + "	");	// 38   
		query.append(" FROM								");
		query.append("		RequestMoney 				");  
		query.append(" WHERE							");			
		query.append("		rmId	= ?					");						
		query.append(" ORDER BY createdDate DESC		");
																
		params.add(rmId);										
		paramTypes.add(0);																				

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyRecvList", "TransactionQuery.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionStatusLimit(ArrayList txnLimit)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String groupId = (String)txnLimit.get(0);

		query.append(" select " + SQLRepository.getNullCheck(groupId) + "(sum(a.sendAmountUS),0)							");					
		query.append("		from TransactionLimitDetails a,TransactionStatusDetails b 	");// 0   
		query.append("		where 														");// 1  
		query.append("		a.rgtn = b.rgtn 											");// 2
		query.append("		and a.groupId = ? 										");// 3 
		query.append("		and b.recordstatus ='A'										");// 4 
		query.append("		and b.statusCode <> '301' 									");// 5
		//query.append("		and a.loginId = ?											");// 6 
		query.append("		and a.userId = ?											");// 7 
		query.append(" AND	a.bookingDate between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)	",groupId) + " ");

		params.add((String)txnLimit.get(0));
		paramTypes.add(0);																			
		//params.add((String)txnLimit.get(1));
		//paramTypes.add(0);
		params.add((String)txnLimit.get(2));
		paramTypes.add(0);
		params.add((String)txnLimit.get(3));
		paramTypes.add(0);
		params.add((String)txnLimit.get(4));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnLimit.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusLimit", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnLimit.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getRgtnStatus(String rgtn, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT statusCode,subStatusCode FROM TransactionStatusDetails where rgtn = ? ");  
				
			params.add(rgtn); 
			paramTypes.add(0);	
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getRgtnStatus() ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnStatus() ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public String getDisbPartRefNo(String groupId, String rgtn)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String disbPartnerRefNo 					= "";
		
		query.append(" SELECT				  ");
		query.append("		disbRefNo,			  	  ");
		query.append("		requestSendDate			  	  ");
		query.append("	FROM				  ");	
		query.append("		disbpartnerprocessingqueue	 	  ");
		query.append("	WHERE				  ");
		query.append("		groupId = ?		  ");
		query.append("	AND	rgtn  = ?		  ");
 

		params.add(groupId);//0 groupId
		paramTypes.add(0);
		params.add(rgtn); //1 rgtn
		paramTypes.add(0);
						
		try
		{
 			result = repository.getRepositoryItems(query,params,paramTypes, groupId);
 			Logger.log("6176  query: " + query + " params: "+ params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
			
			if(result != null && result.size()>0)
			{
				String[] rgtnData = (String[]) result.get(0);
				disbPartnerRefNo = rgtnData[0] == null ? "" : rgtnData[0];
			}
			Logger.log("6182  result.size()" + result.size() + " disbPartnerRefNo: "+ disbPartnerRefNo, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserId", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return disbPartnerRefNo;
	}
	
	public ArrayList processPartnerCancellation(ArrayList<String> requestData, String apiType) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "", customerType = "";
		String kiaResult = "", recvnickname = "", agencyId = "", ownerid = "", sendCountry = "", event = "", screenFields = "", recvAgencyId = "", recvCountry = "", recvBankName = "", strRgtn = "", strTxnRefNo = "";
		ArrayList<String> echoResponse = new ArrayList<String>();
		ArrayList<String> apiRespResult = new ArrayList<String>();
		
		String respCode = "", respStatus = "", respMessage = "", txnRefNoForNeo = "", rtnMsg = "";
		
		String utilityClass = "",utilityMethod = "", successCode = "", successAllowedMsgs = "", retryAllowedErrorCodes = "";
		String retryAllowedErrorMsgs = "",retryDeniedErrorCodes = "", cancelledErrMsgs = "",recvModeCode = "" , requestSendDate="",amountToPay="" ;
		groupId = requestData.get(0);
		strRgtn = requestData.get(1);
		strTxnRefNo = requestData.get(2);
		agencyId = requestData.get(5);
		Logger.log("\n 6214 recvAgencyId: " + agencyId +" strRgtn:  " +strRgtn , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO,groupId);
		
		ArrayList disbIntgData = new ArrayList();
		disbIntgData = getDisbPartnerIntgDetails(groupId,agencyId,apiType,strRgtn,strTxnRefNo);
		
		Logger.log("\n 6219 ****after calling getDisbPartnerIntgDetails disbIntgData :"+disbIntgData.size(), "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
		// Logger.log("disbIntgData" + disbIntgData , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO,groupId);
		
		if(disbIntgData != null && disbIntgData.size() > 0 )
		{
				String temp[] = (String[])disbIntgData.get(0);
				utilityClass			= (String)temp[0] == null ? "" : temp[0];
				utilityMethod			= (String)temp[1] == null ? "" : temp[1];
				successCode				= (String)temp[2] == null ? "" : temp[2];
				successAllowedMsgs		= (String)temp[3] == null ? "" : temp[3];
				retryAllowedErrorCodes	= (String)temp[4] == null ? "" : temp[4]; 
				retryAllowedErrorMsgs 	= (String)temp[5] == null ? "" : temp[5];
				retryDeniedErrorCodes 	= (String)temp[6] == null ? "" : temp[6];
				cancelledErrMsgs 		= (String)temp[7] == null ? "" : temp[7];
				recvModeCode	 		= (String)temp[10] == null ? "" : temp[10];
				requestSendDate	 		= (String)temp[11] == null ? "" : temp[11];
				amountToPay		 		= (String)temp[8] == null ? "" : temp[8]; 
				
				requestData.add(recvModeCode); // 7 delivery mode code
				requestData.add(requestSendDate); // 8 requestSendDate
				requestData.add(amountToPay); // 9 amountToPay
			
				Logger.log("\n 6241 utilityMeth: " + utilityMethod +" recvModeCode: " +recvModeCode	  , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO,groupId);
			
			
			if("DC".equalsIgnoreCase(recvModeCode) || "WL".equalsIgnoreCase(recvModeCode)|| "CP".equalsIgnoreCase(recvModeCode)|| "DTD".equalsIgnoreCase(recvModeCode))
			{  
				try {
				Logger.log("\n 6247 successCode :"+successCode + " successAllowedMsgs: " + successAllowedMsgs, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

					Object callClsObj = Class.forName(utilityClass).newInstance();
					
					Logger.log("\n 688 callClsObj :"+callClsObj, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

					Method methodObj = callClsObj.getClass().getDeclaredMethod(utilityMethod, ArrayList.class);

					Logger.log("\n 692 methodObj :"+methodObj, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
					
					Logger.log("\n 694 Request Data :"+requestData, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
					//System.out.println("c : "+m.getReturnType());
					echoResponse = (ArrayList) methodObj.invoke(callClsObj, requestData);

					Logger.log("\n 41 call methodObj.invoke : " + echoResponse.size() + "\n\n Response: " + echoResponse, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
					respCode = echoResponse.get(0) == null ? "" : echoResponse.get(0);
					respStatus = echoResponse.get(1) == null ? "" : echoResponse.get(1);
					respMessage = echoResponse.get(2) == null ? "" : echoResponse.get(2);
					txnRefNoForNeo = echoResponse.get(3) == null ? "" : echoResponse.get(3);
					
					String partnerAgencyCode = EnvProperties.getPropertyValue("ALN_REFUND_UPDATION_SKIP_PARTNER") == null ? "" : EnvProperties.getPropertyValue("ALN_REFUND_UPDATION_SKIP_PARTNER"); 
					Logger.log("\n 705 ALN_REFUND_UPDATION_SKIP_PARTNER :: partnerAgencyCode Data :"+partnerAgencyCode, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
					boolean isAgencyIdPresent = partnerAgencyCode.indexOf("," + agencyId + ",") >= 0;
					Logger.log("\n 707 ALN_REFUND_UPDATION_SKIP_PARTNER :: agencyId Data :"+agencyId + " isAgencyIdPresent : " +isAgencyIdPresent, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
					if (respCode != null && (successCode.equalsIgnoreCase(respCode) || "S".equalsIgnoreCase(respStatus)) &&  !isAgencyIdPresent) // If success echo
					{
						rtnMsg = "SUCCESS";
						apiRespResult.add(rtnMsg);
						
					} else {
					
						rtnMsg = "FAIL";
						apiRespResult.add(rtnMsg);
					}
					
					apiRespResult.add(recvModeCode);
					Logger.log("\n 720 rtnMsg Data :"+rtnMsg + " apiRespResult : " + apiRespResult + " respCode:"+ respCode + " respStatus:"+ respStatus + " respMessage:"+ respMessage + " txnRefNoForNeo:"+ txnRefNoForNeo , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
										
				} catch (ClassNotFoundException e) {
					// TODO Auto-generated catch block
					
					Logger.log("In ClassNotFoundException Exception :"+e, "TransactionQueries.java", "TransactionQueries", e, Logger.ERROR, groupId);
				}
				catch (NoSuchMethodException e) {
					// TODO Auto-generated catch block
					
					Logger.log("In NoSuchMethodException Exception :"+e, "TransactionQueries.java", "TransactionQueries", e, Logger.ERROR, groupId);
				}
				catch (SecurityException e) {
					// TODO Auto-generated catch block
					
					Logger.log("In SecurityException Exception :"+e, "TransactionQueries.java", "TransactionQueries", e, Logger.ERROR, groupId);
				}
				catch (IllegalAccessException e) {
					// TODO Auto-generated catch block
					
					Logger.log("In IllegalAccessException Exception :"+e, "TransactionQueries.java", "TransactionQueries", e, Logger.ERROR, groupId);
				}
				catch (IllegalArgumentException e) {
					// TODO Auto-generated catch block
					
					Logger.log("In IllegalArgumentException Exception :"+e, "TransactionQueries.java", "TransactionQueries", e, Logger.ERROR, groupId);
				}
				catch (InvocationTargetException e) {
					// TODO Auto-generated catch block
					
					Logger.log("In InvocationTargetException Exception :"+e, "TransactionQueries.java", "TransactionQueries", e, Logger.ERROR, groupId);
				}
				catch (InstantiationException e) {
					// TODO Auto-generated catch block
					
					Logger.log("In InstantiationException Exception :"+e, "TransactionQueries.java", "TransactionQueries", e, Logger.ERROR, groupId);
				}
				
			}
			else
			{
				apiRespResult.add("SUCCESS");
				apiRespResult.add(recvModeCode);
			}
		
		}else{
			Logger.log("\n 750  NoDefinationFound " , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
			apiRespResult.add("NoDefinationFound");
			apiRespResult.add(recvModeCode);				
		}
		apiRespResult.add(respCode);				
		Logger.log("\n 771  apiRespResult " + apiRespResult , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
		
		return apiRespResult;
	}
	
	public ArrayList getDisbPartnerIntgDetails(String groupId, String recvAgencyId, String apiType, String rgtn,String txnRefNo)
	{
		ArrayList result   				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 	= new StringBuffer();

		query.append(" select g.utilityClass, 											");//0
		query.append("   g.utilityMethod,												");//1
		query.append("   g.successCode,													");//2
		query.append("   g.successAllowedMsgs,											");//3
		query.append("   g.retryAllowedErrorCodes,										");//4
		query.append("   g.retryAllowedErrorMsgs,										");///5
		query.append("   g.retryDeniedErrorCodes,										");//6
		query.append("   g.cancelledErrMsgs,											");//7
		query.append("   ts.payAmount,													");//8
		query.append("   d.disbRefNo,													");//9
		query.append("   t.receiveModeCode,												");//10
		query.append("   d.requestSendDate												");//11
		query.append("   from GroupDisbPartIntegrationDtls g,							");
		query.append("   Transactions t,												");
		query.append("   Transactionstatusdetails ts,									");
		query.append("   DISBPARTNERPROCESSINGQUEUE d									");
		query.append("   WHERE g.groupId = t.sendGroupId								");
		query.append("   AND t.sendgroupid = ?											");
		query.append("   AND t.txnrefno = ?												");
		query.append("   AND t.rgtn = ?													");
		query.append("   AND d.rgtn = t.rgtn											");
		query.append("   AND t.rgtn = ts.rgtn											");
		//query.append("   AND ts.PAYOUTPROCESSINGPARTNER = g.payoutProcessingPartner		");
		query.append("   AND t.recvAgencyId = g.payoutProcessingPartner					");
		query.append("   AND t.receiveModeCode in ('DC','WL','CP','DTD')							");
		query.append("   AND g.isActive='Y'												");
		query.append("   AND g.apiType=?												");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(apiType);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 6387 getDisbPartnerIntgDetails \n query : " + query+ "\n params : " + params + "\n result : "+ result.size() , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);	
		}
		catch(Throwable t)
		{
			Logger.log("\n 6391 Error in getActiveAgencyList", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params          = null;
			paramTypes      = null;
		}
		return result;
	}	
	
	public int modifyTxnStatusForStopPayment(String refundAmt, String refundFee, String totalRefundAmt, String statusRemarks, String rgtn, String groupId, String logInId, String commWaiver,String subStatusCode,String txnStatus,String apiStatus)
	{  
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                 	 = new StringBuffer();
		int updResult		                     	 = -1;		

		Logger.log(" 6409 apiStatus: "+ apiStatus, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
		
		if ("updateSubStatus".equalsIgnoreCase(apiStatus)) {
        updQry.append(" UPDATE TRANSACTIONSTATUSDETAILS SET ");
        updQry.append("   subStatusCode = '20208' 			");  
        updQry.append("   ,updatedDate = GETDATE() 			"); 		
		updQry.append("		,updatedBy = ?					"); //3
		updQry.append("		,updatedUlId = ?				"); //4
        updQry.append(" WHERE rgtn = ? ");  
        
		params.add(logInId);
		paramTypes.add(0);
		params.add(logInId);
		paramTypes.add(0);
		params.add(rgtn);
        paramTypes.add(0);
    } else {
		
		updQry.append(" update TRANSACTIONSTATUSDETAILS		");
		updQry.append("	set 								");		 
		updQry.append("		refundAmt = ?,                  "); //0
		updQry.append("		refundFee = ?,                  "); //1
		updQry.append("		totalRefundAmt = ?,             "); //2	 
		updQry.append("		statusCode = ?,  	           ");
		updQry.append("		updatedDate = GETDATE(),		");
		updQry.append("		updatedBy = ?,					"); //3
		updQry.append("		updatedUlId = ?	,				"); //4
		// updQry.append("		statusRemarks = isnull(statusRemarks,'') + '-Cancellation Remark :'+ ?	"); //5
		updQry.append("		statusRemarks = ?	"); //5
		updQry.append("	,	subStatusCode = ?				"); //6
		updQry.append("	,	recordStatus = 'A'				"); //6
		updQry.append("	where 								");
		updQry.append("		rgtn = ?						"); //7
		
		if(!txnStatus.equals("202"))
		{
			updQry.append("	AND statusCode != ?						"); //8
		}
	 	
		params.add(refundAmt);
		paramTypes.add(0);
		params.add(refundFee);
		paramTypes.add(0);
		params.add(totalRefundAmt);
		paramTypes.add(0);

		if("SUCCESS".equalsIgnoreCase(apiStatus))
		{
			params.add("204");
			paramTypes.add(0);
		}
		else if("NO_CHANGE".equalsIgnoreCase(apiStatus))
		{
			params.add("202");
			paramTypes.add(0);
		}
		else
		{
			params.add("308");
			paramTypes.add(0);	
		}
		 
		params.add(logInId);
		paramTypes.add(0);
		params.add(logInId);
		paramTypes.add(0);
		params.add(statusRemarks);
		paramTypes.add(0);
		params.add(subStatusCode);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
 
		if(!txnStatus.equals("202"))
		{
			params.add("308");
			paramTypes.add(0);		
		}
	}			
		try 
		{
			updResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log(	"\n 6491 modifyTxnStatus \nquery : " + updQry + "\n params : " + params + "\n result : "+ updResult, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);	
		}
		catch(Throwable t)
		{
			Logger.log("6495 Error in modifyTxnStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			updResult = -1;
		}
		finally
		{
			updQry	   	   = null;
			params         = null;
			paramTypes     = null;
		}

		return updResult;
	}
	
	
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String groupId = (String)ferLimit.get(0);
		
		query.append(" select " + SQLRepository.getNullCheck(groupId) + "(sum(a.sendAmount),0)					");					
		query.append("		from transactions a,TransactionStatusDetails b 	");// 0   
		query.append("		where 											");// 1  
		query.append("		a.rgtn = b.rgtn 								");// 2
		query.append("		and a.sendGroupId = ? 							");// 3 
		query.append("		and b.recordstatus ='A'							");// 4 
		query.append("		and b.statusCode <= '152' 						");// 5
		query.append("		and a.sendCountryCode = ? 						");// 6   
		query.append("		and a.programCode like 'FER%'					");// 7  
														
		params.add((String)ferLimit.get(0));
		paramTypes.add(0);																			

		params.add((String)ferLimit.get(1));
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)ferLimit.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFERStatusLimit", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)ferLimit.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getSenderDtls(String groupId,String loginId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT								");
		
		if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		TOP 1						");
		
		query.append("		a.emailId,		 				");// 0				
		query.append("		a.firstName,	 				");// 1  
		query.append("		a.lastName ,					");// 2
		query.append("		b.txnRefNo						");// 3	
		query.append(" FROM									");
		query.append("		Sender a, Transactions b		");  
		query.append(" WHERE								");			
		query.append("		groupId	= ?						");					
		//query.append(" AND	loginId = ?						");
		query.append(" AND	userId  = ?						");
		query.append(" AND a.groupId = b.sendGroupId		");	
		//query.append(" AND a.loginId = b.sendLoginId		");	
		query.append(" AND a.userId = b.sendUserId			");	
		query.append(" AND a.roleId = b.sendRoleId			");	
		query.append(" order by b.bookingDate desc			");	
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	FETCH First 1 rows only			");
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	LIMIT 1		");
																
		params.add(groupId);										
		paramTypes.add(0);																			
		//params.add(loginId);
		//paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in TransactionQueries.java", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateUserTransactionStatus(String rgtn, String groupId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails SET		");
			updQry.append("		statusCode				= '105'		");
			updQry.append("	WHERE 									");
			updQry.append("		rgtn			= ?					");	
			
			params.add(rgtn);
			paramTypes.add(0);
			
			Logger.log("inside updateUserTransactionStatus update queryyyyyyyy "+updQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserTransactionStatus update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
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
	
	public int updateKotakUserStatus(ArrayList kotakUserData)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)kotakUserData.get(0));
		
		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails SET			");
			updQry.append("		statusCode				= '153',		");
			updQry.append("		updatedBy				=  ?,			");
			updQry.append("		updatedDate				= " + currentdatetime + "		");
			updQry.append("	WHERE 										");
			updQry.append("		rgtn					= ?			    ");	
			
			
			params.add((String)kotakUserData.get(2));//loginId
			paramTypes.add(0);
			params.add((String)kotakUserData.get(1));//rgtn
			paramTypes.add(0);
			
			
			Logger.log("inside updateKotakUserStatus update queryyyyyyyy "+updQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)kotakUserData.get(0));

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)kotakUserData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateKotakUserStatus update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)kotakUserData.get(0));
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
	
	public String isNickNameExist(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList 	 result             = new ArrayList();	
		String isNickNameExist 		    = "false";
		
		query.append(" SELECT 									");
		query.append("		a.rgtn,	   							");
		query.append("		b.statusCode	   					");
		query.append("	FROM 									");
		query.append("		Transactions a ,TransactionStatusDetails b, ACHAccount c	");
		query.append("	WHERE 									");
		query.append("	    a.rgtn = b.rgtn						");
		query.append("	AND a.sendUserId 	  = c.userId		");
		query.append("	AND a.sendgroupId 	  = ?				");
		//query.append("	AND a.sendloginId 	  = ?				");
		query.append("	AND a.senduserId 	  = ?				");
		query.append("	AND a.recvNickName 	  = ?				");
		query.append("	AND a.sendCountryCode = 'US'			");
		query.append("	AND a.programCode 	  = 'FERINST'		");
		query.append("	AND c.recordStatus 	  = 'R'				");
		query.append("	AND b.statusCode IN ('101' 	,'203')		");
		query.append("	AND c.achAccId		  = ?				");
		
		params.add((String)txnData.get(0));										
		paramTypes.add(0);											
		//params.add((String)txnData.get(1));										
		//paramTypes.add(0);	
		params.add((String)txnData.get(2));										
		paramTypes.add(0);
		params.add((String)txnData.get(3));										
		paramTypes.add(0);
		params.add((String)txnData.get(4));										
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(0));
		
			Logger.log(" result : " + result + " isNickNameExist query : "+query + " \n params : " +params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)txnData.get(0));
		
			if(result == null  || result.size() <= 0)
			{
				isNickNameExist = "true";
			}
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in isNickNameExist : ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return isNickNameExist;
	}
	
	public int modifySocialMediaDetails(String status, String rmId, String groupId)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	RequestMoney  SET ");
			updQry.append("		status		= ?	");  		
			updQry.append(" WHERE	rmId = ?	"); 

			params.add(status);
			paramTypes.add(0);	
			
			params.add(rmId);
			paramTypes.add(0);	

			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);					
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySocialMediaDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}
	
	public int insertTxnAmtCollectionStatus(ArrayList txnData)
	{
		
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{		
				insQry.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
				insQry.append("		rgtn,					");		
				insQry.append("		amount,					");		                           
				insQry.append("		status,					");		
				insQry.append("		createdBy,				");	
				insQry.append("		createdDate,			");
				insQry.append("		refNo)					");
				insQry.append("	VALUES	(					");
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			");
				insQry.append("	" + currentdatetime + ",  ");
				insQry.append("	?)			");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(2));
				paramTypes.add(0);
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				params.add((String)txnData.get(4));
				paramTypes.add(0);
				params.add((String)txnData.get(5));
				paramTypes.add(0);

			try 
			{
				//Logger.log("TransactionReconciliation Maker Final Queries : "+ insQry +  "  \n  params : "  + params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				
				insertResult = repository.executeQuery(insQry,params,paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnAmtCollectionStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmtCollectionStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			params         = null;
			paramTypes     = null;
			
		}

		return insertResult;
	}

	public ArrayList getTransactionList(String groupId, String loginId, String rgtn, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT										");
		query.append("		a.sendCountryCode,						");// 0
		query.append("		a.sendCurrencyCode,						");// 1
		query.append("		a.sendAmount,							");// 2
		query.append("		a.sendModeCode,							");// 3
		query.append("		a.recvFirstName,						");// 4
		query.append("		a.recvLastName,							");// 5
		query.append("		a.txnRefNo, 							");// 6
		query.append("		a.recvAccNumber,						");// 7
		query.append("		a.fircPurpose,							");// 8
		query.append("		a.recvNickName,							");// 9
		query.append("		a.recvBankName,							");// 10
		query.append("		a.recvBankBranch,						");// 11
		query.append("		a.recvAddress,							");// 12
		query.append("		a.recvCity,								");// 13
		query.append("		a.recvState								");// 14
		query.append(" FROM											");
		query.append("		Transactions a,							");
		query.append("		TransactionStatusDetails b,				");
		query.append("		Status c,								");
		query.append("		GrpCntCurSendModeProgram d,				");
		query.append("		Sender e,								");
		query.append("		Country f								");
		query.append(" WHERE										");
		query.append("		a.rgtn	= b.rgtn						");
		query.append(" AND	b.statusCode = c.statusCode				");
		query.append(" AND	a.sendModeCode = d.sendModeCode			");
		query.append(" AND	a.sendCountryCode = d.countryCode		");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode		");
		query.append(" AND	a.programCode = d.programCode			");
		query.append(" AND	a.sendGroupId = d.groupId				");
		query.append(" AND	a.sendGroupId = e.groupId				");
		query.append(" AND	a.sendUserId = e.userId					");
		//query.append(" AND	a.sendLoginId = e.loginId				");
		query.append(" AND	a.recvCountryCode = f.countryCode		");
		query.append(" AND	b.recordStatus = 'A'					");
		query.append(" AND	a.sendGroupId = ?						");
		query.append(" AND	a.sendUserId = ?						");
		
		params.add(groupId);
		paramTypes.add(0);	
		params.add(userId);
		paramTypes.add(0);	
		
		if (!rgtn.equals(""))
		{
			query.append(" AND	a.rgtn = ?				");
			params.add(rgtn);
			paramTypes.add(0);
		}
		
		query.append(" AND e.userId = ?					");
		params.add(userId);
		paramTypes.add(0);

		query.append(" ORDER BY a.bookingDate DESC		");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log(" getTransactionList query : " + query + "\n params : " + params + "\n result " + result.size() , "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getSsoFlagDtls(String groupId, String userId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		

		query.append("	SELECT											");  
		query.append("		CRNAccountNumbers,							"); //0  
		query.append("		SSOUserFlag									"); //1  
		query.append("	FROM	SenderKYCDetails						");  
		query.append("	WHERE											");  
		query.append("			isSameBank = 'Y'						");  
		query.append("	AND		groupId = ?								");
		query.append("	AND		userId 	= ?								");
		//query.append("	AND		loginId = ?								");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		//params.add(loginId);
		//paramTypes.add(0);

		try
		{
			Logger.log("getSsoFlagDtls : "+query + " \n  params : " + params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSsoFlagDtls", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int updateTransactionCancelStatus(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			insQry.append("	UPDATE TransactionStatusDetails SET statusCode = '301' , subStatusCode = '30101',updatedBy=?,updatedDate = " + currentdatetime + ",authorizedby=?,authorizedDate = " + currentdatetime + ",statusRemarks = 'Close by customer'  WHERE rgtn = ?  AND statusCode in ('101','102','105','152','151','123') ");
			
			quries.add(insQry.toString());		
				
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			// Loylty Points Remove
			
			insQry	= new StringBuffer();
			
			insQry.append("	UPDATE TxnLoyaltyDtls SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
			
			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)txnData.get(0));//rgtn
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			insQry		= new StringBuffer();
			
			insQry.append("	UPDATE PromoBenefits SET isActive = 'N',updatedBy=?,updatedDate=" + currentdatetime + " WHERE rgtn = ? ");
			
			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			insQry		= new StringBuffer();

			insQry.append(" UPDATE SenderTransactionDetails SET		");
			insQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(9)) +",	");
			insQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
			insQry.append(" WHERE							");
			insQry.append("		groupId				= ?		"); 
			insQry.append(" AND	userId				= ?		"); 
			//insQry.append(" AND	loginId				= ?		"); 
			insQry.append(" AND	roleId				= ?		");
			insQry.append(" AND	sendCountryCode		= ?		");
			insQry.append(" AND	sendCurrencyCode	= ?		");
			insQry.append(" AND	recvCountryCode		= ?		");
			insQry.append(" AND	recvCurrencyCode	= ?		");
			insQry.append(" AND	pendingTxns > 0				");
			
			if(txnData.size() > 10)
			{
				insQry.append(" AND	sendModeCode	= ?			");
				insQry.append(" AND	programCode		= ?			");
			}

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)txnData.get(1)); //Group Id
			paramTypes.add(0);
			params.add((String)txnData.get(2));  //sendUserId
			paramTypes.add(0);
			//params.add((String)txnData.get(3));  //sendLoginId
			//paramTypes.add(0);
			params.add((String)txnData.get(4));  //sendRoleId
			paramTypes.add(0);
			params.add((String)txnData.get(5)); //sendCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7)); //recvCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			
			if(txnData.size() > 10)
			{
				params.add((String)txnData.get(10)); //sendModeCode
				paramTypes.add(0);
				params.add((String)txnData.get(11));//programCode
				paramTypes.add(0);
			}

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				Logger.log("insQry :"+insQry+"\n params :"+params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in updateTransactionCancelStatus inner catch", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in updateTransactionCancelStatus outer catch", "TransactionQueries.java", "TransactionQueries",e, Logger.CRITICAL, (String)txnData.get(1));
		}

		return insertResult;
	}
	
	
	public int updateTransactionCancelFromGatewayStatus(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		String amtArrivedDate = getTxnAmountArrivedDate((String)txnData.get(1), (String)txnData.get(0));
		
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
		
		try
		{
			insQry.append("	UPDATE TransactionStatusDetails SET statusCode = '301' , subStatusCode = '30101',updatedBy=?,updatedDate = " + currentdatetime + ",authorizedby=?,authorizedDate = " + currentdatetime + ",statusRemarks = 'Close by customer'  WHERE rgtn = ?  AND statusCode in ('101','102','105','152','154','151','203') ");
			
			quries.add(insQry.toString());		
				
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			// Loylty Points Remove
			
			insQry	= new StringBuffer();
			
			insQry.append("	UPDATE TxnLoyaltyDtls SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = " + currentdatetime + " WHERE rgtn = ? ");
			
			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)txnData.get(0));//rgtn
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			insQry		= new StringBuffer();
			
			insQry.append("	UPDATE PromoBenefits SET isActive = 'N',updatedBy=?,updatedDate=" + currentdatetime + " WHERE rgtn = ? ");
			
			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			insQry		= new StringBuffer();
			
			insQry.append(" UPDATE SenderTransactionDetails SET		");
			
			if(isTodayDate)
			{
				insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
			}
			if(isSameWeekDate)
			{
				insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
			}
			if(isSameMonthDate)
			{
				insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
			}
			if(isSameQuarterDate)
			{
				insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
			}
			if(isSameHalfQuarterDate)
			{
				insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
			}
			if(isSameAnnualYearDate)
			{
				insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1								");	
			}
			insQry.append(" WHERE							");
			insQry.append("		groupId				= ?		"); 
			insQry.append(" AND	userId				= ?		"); 
			insQry.append(" AND	roleId				= ?		");
			insQry.append(" AND	sendCountryCode		= ?		");
			insQry.append(" AND	sendCurrencyCode	= ?		");
			insQry.append(" AND	recvCountryCode		= ?		");
			insQry.append(" AND	recvCurrencyCode	= ?		");
			
			if(txnData.size() > 10)
			{
				insQry.append(" AND	sendModeCode	= ?			");
				insQry.append(" AND	programCode		= ?			");
			}

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)txnData.get(1)); //Group Id
			paramTypes.add(0);
			params.add((String)txnData.get(2));  //sendUserId
			paramTypes.add(0);
			//params.add((String)txnData.get(3));  //sendLoginId
			//paramTypes.add(0);
			params.add((String)txnData.get(4));  //sendRoleId
			paramTypes.add(0);
			params.add((String)txnData.get(5)); //sendCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7)); //recvCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			
			if(txnData.size() > 10)
			{
				params.add((String)txnData.get(10)); //sendModeCode
				paramTypes.add(0);
				params.add((String)txnData.get(11));//programCode
				paramTypes.add(0);
			}

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				Logger.log("insQry :"+insQry+"\n params :"+params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
			
				if (insertResult !=-1)
				{
					if("BT".equals((String)txnData.get(1)) || "BPI".equals((String)txnData.get(1))  || "SDD".equals((String)txnData.get(1)))
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)txnData.get(1));
						eh.setUserId((String)txnData.get(2));
						eh.setRgtn((String)txnData.get(0));
						eh.setEventName("MAIL_TXN_STATUS_301");
						eh.raiseEvent();
						eh.setEventName("SMS_TXN_STATUS_301");
						eh.raiseEvent();
					}
				}
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in updateTransactionCancelStatus inner catch", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in updateTransactionCancelStatus outer catch", "TransactionQueries.java", "TransactionQueries",e, Logger.CRITICAL, (String)txnData.get(1));
		}

		return insertResult;
	}
	
	public int updateSenderTransactionDetails(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		boolean isTodayDate = true,isSameWeekDate = true,isSameMonthDate = true,isSameQuarterDate = true,isSameHalfQuarterDate = true,isSameAnnualYearDate = true;
		
		try
		{
			String operation = " + ";
			boolean refunAPIFlag = true;
			if("ALN".equals((String) txnData.get(1)) && txnData.size() > 16 ) {
				if ("refundTransaction".equals((String) txnData.get(16))) {
					refunAPIFlag = false;
					operation = " - ";
				}
				
					String amtArrivedDate = getTxnAmountArrivedDate((String)txnData.get(1), (String)txnData.get(0));
					String groupId = (String)txnData.get(1);
					String considerRiskLimitFinancialYear = EnvProperties.getPropertyValue("considerRiskLimitFinancialYear") == null ? "N" : EnvProperties.getPropertyValue("considerRiskLimitFinancialYear");
					
					Logger.log("\n 6915 refunAPIFlag "+ refunAPIFlag +" operation " + operation + " amtArrivedDate: " + amtArrivedDate + " considerRiskLimitFinancialYear:"+ considerRiskLimitFinancialYear, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
					
										
										
					if(!refunAPIFlag && !"".equals(amtArrivedDate)) //consider only when deducting
					{
						try {
							isTodayDate = RGUtil.isTodayDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId));
							isSameWeekDate = RGUtil.isSameWeekDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId));	
							isSameMonthDate = RGUtil.isSameMonthDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId));
							isSameQuarterDate = RGUtil.isSameQuarterDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId));
							isSameHalfQuarterDate = RGUtil.isSameHalfQuarterDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId), considerRiskLimitFinancialYear);
							isSameAnnualYearDate = RGUtil.isSameAnnualYearDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId), considerRiskLimitFinancialYear);
						}
						catch(Throwable t)
						{
							Logger.log("\n 6935Error in isTodayDateSQL  ", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1)); 
						}
					}
					
				Logger.log("\n 6929 isTodayDate : "+ isTodayDate +" isSameWeekDate:  " + isSameWeekDate +" isSameMonthDate : " + isSameMonthDate +" isSameMonthDate : " + isSameMonthDate +" isSameQuarterDate : " + isSameQuarterDate +" isSameHalfQuarterDate : " + isSameHalfQuarterDate +" isSameAnnualYearDate : " + isSameAnnualYearDate , "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
			}

			insQry.append(" UPDATE SenderTransactionDetails SET		");
			
			if ("ALN".equals((String) txnData.get(1))) {

				if(isTodayDate) {
					insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		" + operation + ((String)txnData.get(9)) +",		");
					insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		" + operation + " 1,								");
				}
				if(isSameWeekDate) {
					insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		" + operation + ((String)txnData.get(9)) +",		");
					insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		" + operation + " 1,								");
				}
				if(isSameMonthDate) {
					insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	" + operation + ((String)txnData.get(9)) +",		");
					insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		" + operation + " 1,								");
				}
				if(isSameQuarterDate) {
					insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	" + operation + ((String)txnData.get(9)) +",		");
					insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	" + operation + " 1,								");
				}
				if(isSameHalfQuarterDate) {
					insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit " + operation + ((String)txnData.get(9)) +",		");
					insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	" + operation + " 1,								");
				}
				if(isSameAnnualYearDate) {
					insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		" + operation + ((String)txnData.get(9)) +",		");
					insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		" + operation + " 1									");
				}
			
			}		
			else if((null != (String)txnData.get(12)) && !"".equals((String)txnData.get(12)) &&  "P".equals((String)txnData.get(12)))
			{
				insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,								");
				insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,								");
				insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,								");
				insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,								");
				insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,								");
				insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1								");
			}
			
			if(refunAPIFlag) {
				insQry.append(" 	, pendingAmt				= pendingAmt			- "+ ((String)txnData.get(9)) +"	");
				insQry.append(" 	, pendingTxns				= pendingTxns			- 1									"); 
			}
			insQry.append(" WHERE							");
			insQry.append("		groupId				= ?		"); 
			insQry.append(" AND	userId				= ?		"); 
			//insQry.append(" AND	loginId				= ?		"); 
			
			//if (!"ALN".equals((String) txnData.get(1))) {
				
				insQry.append(" AND	roleId				= ?		");
				insQry.append(" AND	sendCountryCode		= ?		");
				insQry.append(" AND	sendCurrencyCode	= ?		");
				insQry.append(" AND	recvCountryCode		= ?		");
				insQry.append(" AND	recvCurrencyCode	= ?		");
			
				if(refunAPIFlag) {
					insQry.append(" AND	pendingTxns > 0				");
				}
				insQry.append(" AND	sendModeCode	= ?			");
				insQry.append(" AND	programCode		= ?			");
			//}
			

				params.add((String)txnData.get(1)); //Group Id
				paramTypes.add(0);
				params.add((String)txnData.get(3));  //sendUserId
				paramTypes.add(0);
			
			//if (!"ALN".equals((String) txnData.get(1))) {
				// params.add((String)txnData.get(3)); //sendLoginId
				// paramTypes.add(0);
				params.add((String) txnData.get(4)); // sendRoleId
				paramTypes.add(0);
				params.add((String) txnData.get(5)); // sendCountryCode
				paramTypes.add(0);
				params.add((String) txnData.get(6));
				paramTypes.add(0);
				params.add((String) txnData.get(7)); // recvCountryCode
				paramTypes.add(0);
				params.add((String) txnData.get(8));
				paramTypes.add(0);
				params.add((String) txnData.get(10)); // sendModeCode
				paramTypes.add(0);
				params.add((String) txnData.get(11));// programCode
				paramTypes.add(0);
			//}
			
			insertResult = repository.executeQuery(insQry, params, paramTypes,(String)txnData.get(1));
			Logger.log("\n 6991 update SenderTransactionDetails query "+insQry+"\n params "+params + " insertResult:"+ insertResult, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in UserOTPDetails update", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return insertResult;
	}
	
	public int updateReceiverTransactionDetails(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		boolean isTodayDate = true,isSameWeekDate = true,isSameMonthDate = true,isSameQuarterDate = true,isSameHalfQuarterDate = true,isSameAnnualYearDate = true;
		
		try
		{
			String operation = " + ";
			boolean refunAPIFlag = true;
			if("ALN".equals((String) txnData.get(1)) && txnData.size() > 16 ) {
				if ("refundTransaction".equals((String) txnData.get(16))) {
					refunAPIFlag = false;
					operation = " - ";
				}
				
				String amtArrivedDate = getTxnAmountArrivedDate((String)txnData.get(1), (String)txnData.get(0));
				String groupId = (String)txnData.get(1);
				String considerRiskLimitFinancialYear = EnvProperties.getPropertyValue("considerRiskLimitFinancialYear") == null ? "N" : EnvProperties.getPropertyValue("considerRiskLimitFinancialYear");
				
				Logger.log("\n 7027 refunAPIFlag "+ refunAPIFlag +" operation " + operation + " amtArrivedDate:"+ amtArrivedDate + " considerRiskLimitFinancialYear:"+ considerRiskLimitFinancialYear, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
				
				
				
				if(!refunAPIFlag && !"".equals(amtArrivedDate)) //consider only when deducting
				{
					try {
						isTodayDate = RGUtil.isTodayDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId));
						isSameWeekDate = RGUtil.isSameWeekDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId));	
						isSameMonthDate = RGUtil.isSameMonthDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId));
						isSameQuarterDate = RGUtil.isSameQuarterDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId));
						isSameHalfQuarterDate = RGUtil.isSameHalfQuarterDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId), considerRiskLimitFinancialYear);
						isSameAnnualYearDate = RGUtil.isSameAnnualYearDateSQL(amtArrivedDate, "dd-MM-yyyy", getSQLDate(groupId), considerRiskLimitFinancialYear);
					}
					catch(Throwable t)
					{
						Logger.log("\n 6935Error in isTodayDateSQL  ", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1)); 
					}
				}
					
				Logger.log("\n 7074 isTodayDate: "+ isTodayDate +" isSameWeekDate: " + isSameWeekDate +" isSameMonthDate: " + isSameMonthDate +" isSameMonthDate: " + isSameMonthDate +" isSameQuarterDate: " + isSameQuarterDate +" isSameHalfQuarterDate: " + isSameHalfQuarterDate +" isSameAnnualYearDate: " + isSameAnnualYearDate , "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
			}

			insQry.append(" UPDATE ReceiverTransactionDetails SET		");

				if((null != (String)txnData.get(13)) && !"".equals((String)txnData.get(13)) )
				{
					if(isTodayDate) {
						insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		" + operation + ((String)txnData.get(13)) +",		");
						insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		" + operation + " 1,								");
					}
					if(isSameWeekDate) {
						insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		" + operation + ((String)txnData.get(13)) +",		");
						insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		" + operation + " 1,								");
					}
					if(isSameMonthDate) {
						insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	" + operation + ((String)txnData.get(13)) +",		");
						insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		" + operation + " 1,								");
					}
					if(isSameQuarterDate) {
						insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	" + operation + ((String)txnData.get(13)) +",		");
						insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	" + operation + " 1,								");
					}
					if(isSameHalfQuarterDate) {
						insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit " + operation + ((String)txnData.get(13)) +",		");
						insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	" + operation + " 1,								");
					}
					if(isSameAnnualYearDate) {
						insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		" + operation + ((String)txnData.get(13)) +",		");
						insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		" + operation + " 1									");
					}
				
				}
				
				if(refunAPIFlag) {
						insQry.append(" 	, pendingAmt				= pendingAmt			- "+ ((String)txnData.get(13)) +"	");
						insQry.append(" 	, pendingTxns				= pendingTxns			- 1									"); 	
				}
				
			insQry.append(" WHERE							");
			insQry.append("		groupId				= ?		");  
			insQry.append(" AND	sendUserId			= ?		");
			insQry.append(" AND	recvNickName		= ?		"); 
			insQry.append(" AND	roleId				= ?		");
			insQry.append(" AND	sendCountryCode		= ?		");
			insQry.append(" AND	sendCurrencyCode	= ?		");
			insQry.append(" AND	recvCountryCode		= ?		");
			insQry.append(" AND	recvCurrencyCode	= ?		");
			//insQry.append(" AND	pendingTxns > 0				"); 
			insQry.append(" AND	sendModeCode	= ?			");
			insQry.append(" AND	programCode		= ?			");

			params.add((String)txnData.get(1)); //Group Id
			paramTypes.add(0); 
			params.add((String)txnData.get(3));  //sendUserId
			paramTypes.add(0);
			params.add((String)txnData.get(14));  //recvNickName
			paramTypes.add(0); 			
			params.add((String) txnData.get(15)); // recvRoleId
			paramTypes.add(0);
			params.add((String) txnData.get(5)); // sendCountryCode
			paramTypes.add(0);
			params.add((String) txnData.get(6));
			paramTypes.add(0);
			params.add((String) txnData.get(7)); // recvCountryCode
			paramTypes.add(0);
			params.add((String) txnData.get(8));
			paramTypes.add(0);
			params.add((String) txnData.get(10)); // sendModeCode
			paramTypes.add(0);
			params.add((String) txnData.get(11));// programCode
			paramTypes.add(0);
			
			insertResult = repository.executeQuery(insQry, params, paramTypes,(String)txnData.get(1));
			Logger.log("\n 7019 update updateReceiverTransactionDetails  query "+insQry+"\n params "+params + " insertResult:"+ insertResult , "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("\n 7023 updateReceiverTransactionDetails Error in UserOTPDetails update", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return insertResult;
	}
	
	public int updateSenderCancelTransactionDetails(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{

			insQry.append(" UPDATE SenderTransactionDetails SET		");
			
			if((null != (String)txnData.get(12)) && !"".equals((String)txnData.get(12)) &&  "P".equals((String)txnData.get(12)))
			{
				insQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		- 1,								");
				insQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		- 1,								");
				insQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		- 1,								");
				insQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	- 1,								");
				insQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1,								");
				insQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		- "+ ((String)txnData.get(9)) +",	");
				insQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		- 1								");
			}
			//insQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(9)) +",	");
			//insQry.append(" 	completed				= completed			- 1									"); 	
			insQry.append(" WHERE							");
			insQry.append("		groupId				= ?		"); 
			insQry.append(" AND	userId				= ?		"); 
			//insQry.append(" AND	loginId				= ?		"); 
			insQry.append(" AND	roleId				= ?		");
			insQry.append(" AND	sendCountryCode		= ?		");
			insQry.append(" AND	sendCurrencyCode	= ?		");
			insQry.append(" AND	recvCountryCode		= ?		");
			insQry.append(" AND	recvCurrencyCode	= ?		");
			insQry.append(" AND	pendingTxns > 0				");
			insQry.append(" AND	sendModeCode	= ?			");
			insQry.append(" AND	programCode		= ?			");
			

			params.add((String)txnData.get(1)); //Group Id
			paramTypes.add(0);
			params.add((String)txnData.get(2));  //sendUserId
			paramTypes.add(0);
			//params.add((String)txnData.get(3));  //sendLoginId
			//paramTypes.add(0);
			params.add((String)txnData.get(4));  //sendRoleId
			paramTypes.add(0);
			params.add((String)txnData.get(5)); //sendCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7)); //recvCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(10)); //sendModeCode
			paramTypes.add(0);
			params.add((String)txnData.get(11));//programCode
			paramTypes.add(0);
			
			insertResult = repository.executeQuery(insQry, params, paramTypes,(String)txnData.get(1));
			Logger.log("\n 7101 updateSenderCancelStatus update query "+insQry+"\n params "+params, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, (String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in UserOTPDetails update", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return insertResult;
	}

	public ArrayList gettxnAuthenticationDetails(String groupId,String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		ArrayList result                = new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer();
		selectRecordQry.append ("SELECT accptStatus 						");
		selectRecordQry.append ("	from  transactionAcceptanceStatus		");	
		selectRecordQry.append (" WHERE sendGroupId = ?						");
		selectRecordQry.append ("AND sendUserId = ? 						");	
		selectRecordQry.append ("AND rgtn = ? 								");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{	
			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
			Logger.log("transactionAcceptanceStatus query "+selectRecordQry+"\n params "+params, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in gettxnAuthenticationDetails", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
	
	public String getTxnAmountArrivedDate(String groupId,String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer();
		
		String amtArrivedDate = "";
		
		if("ALN".equalsIgnoreCase(groupId)) {
			selectRecordQry.append ("SELECT "+rgUtil.convertDateFormat("CONVERT(VARCHAR, t.bookingDate , 105)",groupId)+" 	");
			selectRecordQry.append ("	from  transactions t				");	
			selectRecordQry.append ("	where								");	
			selectRecordQry.append (" rgtn = ? 								");	
		}else {
			selectRecordQry.append ("SELECT "+rgUtil.convertDateFormat("CONVERT(VARCHAR, amtArrivedDate , 105)",groupId)+" 	");
			selectRecordQry.append ("	from  TransactionStatusDetails		");	
			selectRecordQry.append ("	where								");	
			selectRecordQry.append (" rgtn = ? 								");				
		}
		
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{	
			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
			
			Logger.log("\n 7276 getTxnAmountArrivedDate query "+selectRecordQry+"\n params "+params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

			if(result != null && result.size() > 0)
			{
				String [] temp = (String[])result.get(0);
				amtArrivedDate =temp[0] == null ? "": temp[0];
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

		return amtArrivedDate;
	}
	
	public Date getSQLDate(String groupId)
	{
	    ArrayList<Object> params        = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
	    ArrayList result                = new ArrayList();
	    StringBuffer selectRecordQry    = new StringBuffer();

	    Date currDate = null;

	    selectRecordQry.append("SELECT CONVERT(VARCHAR(10), GETDATE(), 120)");

	    try
	    {   
	        result = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

	        Logger.log("\n 7276 getSQLDate query "+selectRecordQry+"\n params "+params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

	        if(result != null && result.size() > 0)
	        {
	            String[] temp = (String[]) result.get(0);
	            String currDateStr = temp[0] == null ? "" : temp[0];

	            if (!currDateStr.isEmpty()) {
	                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	                currDate = sdf.parse(currDateStr);
	            }
	        }
	    }
	    catch(Throwable t)
	    {
	        Logger.log("Error in getSQLDate", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
	    }
	    finally
	    {
	        params     = null;
	        paramTypes = null; 
	    }

	    return currDate;
	}


	public int updateTxnAcceptanceStatus(String accptStatus, String groupId, String rgtn, String userId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{		
			updQry.append(" UPDATE transactionAcceptanceStatus SET		");
			updQry.append("		accptStatus		= ?,					");
			updQry.append("		accptDate		= " + currentdatetime + ",	");
			updQry.append("		updatedDate		= " + currentdatetime + ",	");
			updQry.append("		updatedBy		= sendUserId			");
			updQry.append("	WHERE 									");
			updQry.append("		sendGroupId			= ?				");	
			updQry.append("	AND	rgtn			= ?					");	
			updQry.append("	AND	sendUserId			= ?				");
			updQry.append("	AND	accptStatus		= 'N'				");	
			
			params.add(accptStatus);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			Logger.log("updateTxnAcceptanceStatus update query "+updQry+"\n params "+params, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in UserOTPDetails update", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, groupId);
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

	public int updateTxnFGMDtls(ArrayList recordList)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(6));
		
		try
		{		
			updQry.append(" UPDATE	TxnFGMDtls  SET				");
			updQry.append("		functionCode		= ?,		");
			updQry.append("		postStatus			= 'P',		");
			updQry.append("		errorcode			= ?,		");
			updQry.append("		errordesc			= ?,		");
			updQry.append("		updateDate			= " + currentdatetime + ",");
			updQry.append("		updatedBy			= ?			");		
			updQry.append(" WHERE	transactionId	= ?			");
			updQry.append(" AND		groupId			= ?			");

			params.add((String)recordList.get(0));
			paramTypes.add(0);
			//params.add((String)recordList.get(1));
			//paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(6));
			paramTypes.add(0);

			try 
			{
				Logger.log("updQry :"+updQry.toString()+" \n params : "+params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)recordList.get(6));
				insertResult = repository.retrieveIdentity(updQry, params, paramTypes, (String)recordList.get(6));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in updateTxnFGMDtls inner catch", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)recordList.get(6));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnFGMDtls", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)recordList.get(6));
			insertResult = -1;
		}
		finally
		{	
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public int insertTxnFGMReqRes(ArrayList recordList)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(4));
		
		try
		{		
			insQry.append(" INSERT INTO TxnFGMReqRes (							");
			insQry.append("			functionCode,								");//0
			insQry.append("			request,									");//1
			insQry.append("			response,									");//2
			insQry.append("			transactionId,								");//3
			insQry.append("			groupId,									");//4
			insQry.append("			craetedBy,									");//5
			insQry.append("			createdDate,								");//6
			insQry.append("			updatedBy,									");//7		
			insQry.append("			updatedDate	 )	VALUES	(					");//8
			insQry.append("		      ?,										");//functionCode
			insQry.append("		      ?,			    						");//request
			insQry.append("		      ?,			    						");//response
			insQry.append("		      ?,			    						");//transactionId
			insQry.append("		      ?,			    						");//groupId
			insQry.append("		      ?,										");//createdBy
			insQry.append("		      " + currentdatetime + ",		");//createdDate
			insQry.append("		      ?,										");//updatedBy
			insQry.append("		      " + currentdatetime + "	)		");//updatedDate
			

			params.add((String)recordList.get(0));//functionCode
			paramTypes.add(0);
			params.add((String)recordList.get(1));//request
			paramTypes.add(0);
			params.add((String)recordList.get(2));//response
			paramTypes.add(0);
			params.add((String)recordList.get(3));//transactionId
			paramTypes.add(0);
			params.add((String)recordList.get(4));//groupId
			paramTypes.add(0);
			params.add((String)recordList.get(5));//createdBy
			paramTypes.add(0);
			params.add((String)recordList.get(5));//updatedBy
			paramTypes.add(0);

			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)recordList.get(4));
				Logger.log("insQry :"+insQry.toString()+" \n params : "+params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)recordList.get(4));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTxnFGMReqRes inner catch", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)recordList.get(4));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTxnFGMReqRes", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)recordList.get(4));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	}
	
	public boolean isACHAccountStatusActive(ArrayList listData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= false;
		StringBuffer selectQry			= new StringBuffer();

		selectQry.append("  SELECT  recordStatus  							");
		selectQry.append("	FROM	ACHAccount								");  
		selectQry.append("	WHERE											");  
		selectQry.append("			recordStatus = 'R'						");  
		selectQry.append("	AND		groupId = ?								");
		selectQry.append("	AND		userId 	= ?								");
		//selectQry.append("	AND		loginId = ?								");
		selectQry.append("	AND		countryCode = 'US'						");

		params.add((String)listData.get(0));
		paramTypes.add(0);
		params.add((String)listData.get(1));
		paramTypes.add(0);
		//params.add((String)listData.get(2));
		//paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectQry, params, paramTypes,(String)listData.get(0));		

			if(recordData != null && recordData.size() > 0)
			{	
				result = true;
				Logger.log("selectQry : "+selectQry + " \n  params : " + params + "\n result : " + result, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)listData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isCheckUserLastTxn", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)listData.get(0));
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectQry		= null;
		}	

		return result;
	}
	
	public TransactionDataObj getFixDestAmtTransactionData(TransactionDataObj txnObj) {
		 
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);
			
		txnObj = new GroupServiceTax().computeFixDestAmtServiceTax(txnObj);
		
		txnObj = new GroupServiceCharge().computeFixDestAmtServiceCharge(txnObj);

		if(txnObj.isServiceChargeDefine())
		{
			txnObj = new GroupCurrencyRate().computeFixDestAmtCurrencyRate(txnObj);
			
			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupFeeBreakUp().computeFixDestAmtFee(txnObj);
				
				if(txnObj.isFeeDefine())
				{
					txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
				}
			}
		}
	
		return txnObj;
	 }
	
	public TransactionDataObj getTransactionData(TransactionDataObj txnObj) {
		
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);		

		// if Risk Limit Compatible then get Fee & Currency Rate 
		//if(txnObj.isRiskLimitCompatible()) 
		{
			txnObj = new GroupFeeBreakUp().computeFee(txnObj);
			
			txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
			
			if(txnObj.isFeeDefine())
			{
				if("BT".equals(txnObj.getSendGroupId())) // bigdecimal change
				{
					txnObj = new GroupCurrencyRate().computeCurrencyRateBigDecimal(txnObj);
				}
				else
				{
					txnObj = new GroupCurrencyRate().computeCurrencyRate(txnObj);	
				}
			}

			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupServiceCharge().computeServiceCharge(txnObj);
				
				txnObj = new GroupServiceTax().computeDestAmtServiceTax(txnObj);
			}
		}

		return txnObj;
	}
	
	//New method created by Yashashree for Agent specific computation
	public TransactionDataObj getAgentTransactionData(TransactionDataObj txnObj) {
		
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);		

		// if Risk Limit Compatible then get Fee & Currency Rate 
		//if(txnObj.isRiskLimitCompatible()) 
		{
			txnObj = new GroupFeeBreakUp().computeAgentFee(txnObj); // Previous method - computeFee(txnObj);
			
			txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
			
			if(txnObj.isFeeDefine())
			{
				txnObj = new GroupCurrencyRate().computeAgentCurrencyRate(txnObj); // Previous method - computeCurrencyRate(txnObj);
			}

			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupServiceCharge().computeServiceCharge(txnObj); 
				
				txnObj = new GroupServiceTax().computeDestAmtServiceTax(txnObj);
			}
		}

		return txnObj;
	}
	
	public ArrayList getWeightBasedRate(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		try
		{
			query.append(" SELECT								");
			query.append("		a.sendCountryCode,				");//0
			query.append("		a.sendCurrencyCode,				");//1
			query.append("		a.recvCountryCode,				");//2
			query.append("		a.recvCurrencyCode,				");//3
			query.append("		a.interimCountryCode,			");//4
			query.append("		a.weightedBaseRate_S_I,			");//5
			query.append("		a.weightedBaseRate_I_R,			");//6
			query.append("		(a.weightedBaseRate_S_I*a.weightedBaseRate_I_R)				");//7
			query.append("	FROM 								");
			query.append("		LotPosition a,					");
			query.append("		AgencyMaster b,					");
			query.append("		GrpCntCurRCntCurICntCur c		");
			query.append("	WHERE 								");
			query.append("		 a.groupId = ?					");
			query.append("	AND	a.agencyId = ?					");
			query.append("	AND	a.sendCountryCode = ?			");
			query.append("	AND	a.sendCurrencyCode = ?			");
			query.append("	AND	a.recvCountryCode = ?			");
			query.append("	AND	a.recvCurrencyCode = ?			");
			query.append("	AND	a.agencyId = b.agencyId			");
			query.append("	AND	b.isActive = 'Y'				");

			query.append("	AND	a.sendCountryCode = c.sendCountryCode		");
			query.append("	AND	a.sendCurrencyCode = c.sendCurrencyCode		");
			query.append("	AND	a.interimCountryCode = c.intCountryCode		");
			query.append("	AND	a.interimCurrencyCode = c.intCurrencyCode	");
			query.append("	AND	a.recvCountryCode = c.recvCountryCode		");
			query.append("	AND	a.recvCurrencyCode = c.recvCurrencyCode		");
			query.append("	AND	c.isActive = 'Y'				");
			
			params.add((String)txnData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)txnData.get(1));//agencyId
			paramTypes.add(0);
			params.add((String)txnData.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)txnData.get(4));//recvCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(5));//recvCurrencyCode
			paramTypes.add(0);
			
			Logger.log("getWeightBasedRate query :"+query+":\nparams :"+params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getWeightBasedRate", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
		
		return result;
	}
	
	public ArrayList getScheduleTransactionFlag(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append(" SELECT						");
		query.append("		scheduleTransaction		");
		query.append(" FROM							");
		query.append("		GroupServices			");
		query.append(" WHERE						");
		query.append("		groupId = ?				");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getScheduleTransactionFlag", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getUserTxnSumAmount(ArrayList senderData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT										");
			selectQry.append("		ISNULL(SUM(a.convSendAmount),0),			"); //0
			selectQry.append("		(select c.amount from NonKycTxnAmount c where  c.groupId = ? and c.sendCountryCode = ? "+ 
					"	and c.sendCurrencyCode = ? and c.recvCountryCode = ? and c.recvCurrencyCode = ? and c.isActive = 'Y') 'limitAmount',"); //1
			selectQry.append("		(select c.nooftxn from NonKycTxnAmount c where  c.groupId = ? and c.sendCountryCode = ? "+ 
					"	and c.sendCurrencyCode = ? and c.recvCountryCode = ? and c.recvCurrencyCode = ? and c.isActive = 'Y') 'limitTxn',	"); //2
			selectQry.append("		ISNULL(count(a.rgtn), 0)				"); //3
			selectQry.append("  FROM							");
			selectQry.append("		Transactions a, TransactionStatusDetails b	");
			selectQry.append("  WHERE							");
			selectQry.append("      a.sendUserId	= ?			");
			selectQry.append("  AND a.sendGroupId 	= ?			");
			selectQry.append("  AND a.rgtn = b.rgtn				");
			selectQry.append("  AND b.statusCode NOT IN (301)	");//to be changes once status flow is decided

			params.add((String) senderData.get(0));//groupId
			paramTypes.add(0);
			params.add((String) senderData.get(1));//sendCountryCode
			paramTypes.add(0);
			params.add((String) senderData.get(2));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String) senderData.get(3));//recvCountryCode
			paramTypes.add(0);
			params.add((String) senderData.get(4));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String) senderData.get(0));//groupId
			paramTypes.add(0);
			params.add((String) senderData.get(1));//sendCountryCode
			paramTypes.add(0);
			params.add((String) senderData.get(2));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String) senderData.get(3));//recvCountryCode
			paramTypes.add(0);
			params.add((String) senderData.get(4));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String) senderData.get(5));//sendUserId
			paramTypes.add(0);
			params.add((String) senderData.get(0));//groupId
			paramTypes.add(0);

			result = repository.getRepositoryItems(selectQry, params, paramTypes, (String) senderData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserTxnSumAmount", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) senderData.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList checkTxnIntiate(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT								");
		query.append("		a.rgtn							");
		query.append(" FROM									");
		query.append("		transactions a,					");
		query.append("		TxnKYCDtls b					");
		query.append(" WHERE								");
		query.append("		a.rgtn = b.rgtn					");
		query.append(" AND	a.sendGroupId	 = ?			");
		query.append(" AND	a.sendUserId 	  = ?			");
		query.append(" AND	a.sendCountryCode = ?			");
		query.append(" AND	a.recvCountryCode = ?			");
		query.append(" AND	a.convSendAmount  = ?			");
		query.append(" AND	a.recvNickName 	  = ?			");
		
		if(null != (String) txnData.get(7) && !"".equals((String) txnData.get(7)))
			query.append(" AND  b.sourceOFFunds   = ?			");
		
		query.append(" AND	a.fircPurpose 	  = ?			");
		query.append(" AND	a.bookingDate > DATEADD(MINUTE,  - ?, GETDATE()) ");

		params.add((String) txnData.get(0));
		paramTypes.add(0);
		params.add((String) txnData.get(1));
		paramTypes.add(0);
		params.add((String) txnData.get(2));
		paramTypes.add(0);
		params.add((String) txnData.get(3));
		paramTypes.add(0);
		params.add((String) txnData.get(4));
		paramTypes.add(0);
		params.add((String) txnData.get(5));
		paramTypes.add(0);
		
		if(null != (String) txnData.get(7) && !"".equals((String) txnData.get(7)))
		{	
			params.add((String) txnData.get(7));
			paramTypes.add(0);
		}
		
		params.add((String) txnData.get(8));
		paramTypes.add(0);
		params.add(Integer.parseInt((String) txnData.get(6)));
		paramTypes.add(1);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getScheduleTransactionFlag", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getStatusCodeDetails(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append(" select   										");
		query.append("  a.statusCode ,   								");//0
		query.append("  a.description ,  								");
		query.append("  b.userDescription , 							");
		query.append("  b.actionRequired ,  							");
		query.append("  b.displayStatus , 								");
		query.append("  c.expDeliveryDate, 								");//5
		query.append("  c.rgtn,											");
		query.append("  c.txnRefNo,										");
		query.append("  c.sendModeCode,									");
		query.append("  c.programCode,									");
		query.append("  d.programName,									");//10
		query.append("  c.sendUserId,									");
		query.append("  c.payDate,										");
		query.append("  c.expDeliveryDate_tz,							");//13
		query.append("  a.userDescription, 								");//14
		query.append("  a.actionRequired,  								");//15
		query.append("  c.viaTransactionId,  							");//16
		query.append("  c.wisetransactiondid , 							");//17
		query.append("  c.sendCountryCode,  							");//18
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
			query.append("  (select s.additionalInfo10 from sender s where c.senduserId=s.userid and c.sendGroupid=s.groupid FETCH FIRST 1 rows only),	"); 
		else
			query.append("  (select top 1 s.additionalInfo10 from sender s where c.senduserId=s.userid and c.sendGroupid=s.groupid),	"); 
		
		query.append("  c.subStatusCode , 							 	");//20
		query.append("  c.bankRefNo  							 		");//21
		if("ALN".equals((String) txnData.get(0))){
			query.append("  ,c.agentId	  							 		");//22
			query.append("  ,c.partnerTransactionId	  						");//23
		}else {
			query.append("  ,'',''	  							 		");//22-23
		}
				
		query.append(" 	from Status a,									");		
		query.append(" (Select ta.rgtn,ta.txnRefNo,tb.recordStatus,statusCode,sendCountryCode,recvCountryCode,subStatusCode,sendModeCode,programCode,paymodeType1,expDeliveryDate, expDeliveryDate_tz,viaTransactionId,wisetransactiondid,ta.sendGroupId,ta.sendUserId, tb.payDate,ta.bankRefNo	");
		if("ALN".equals((String) txnData.get(0))){
			query.append(" 	, ta.partnerTransactionId, ta.agentId		");	
		} 
		query.append("  from transactions ta,TransactionStatusDetails tb where ta.rgtn=tb.rgtn and tb.recordStatus='A') c	");
		query.append("  LEFT JOIN 	UserStatusDesc  b ON	b.statusCode = c.statusCode 		");
		query.append(" AND (b.sendCountryCode 	= c.sendCountryCode OR b.sendCountryCode  = '') ");
		query.append(" AND (b.recvCountryCode 	= c.recvCountryCode OR b.recvCountryCode  = '') ");
		query.append(" AND (b.subStatusCode  	= c.subStatusCode 	OR b.subStatusCode    = '')	");
		query.append(" AND (b.sendModeCode  	= c.sendModeCode 	OR b.sendModeCode  	  = '')	");
		query.append(" AND (b.programCode  		= c.programCode 	OR b.programCode      = '')	");
		query.append(" AND (b.paymentType  		= c.paymodeType1 	OR b.paymentType      = ''),");
		query.append(" 		GrpCntCurSendModeProgram d											");
		query.append(" WHERE 											");
		query.append(" 	c.statusCode 	   	  = a.statusCode	  		");
		query.append(" 	AND c.programCode     = d.programCode  			");
		query.append(" 	AND c.sendModeCode    = d.sendModeCode  		");
		query.append(" 	AND c.sendCountryCode = d.countryCode	  		");
		query.append(" 	AND c.sendGroupId 	  = d.groupId	  			");
		query.append(" 	AND c.recordStatus 	  = 'A'						");
		query.append(" 	AND c.sendGroupId 	  	  = ?						");
		
		params.add((String) txnData.get(0));
		paramTypes.add(0);

		if (!"".equals((String) txnData.get(1))) {
			if (((String) txnData.get(1)).matches("[0-9]+")) {
				query.append(" 	AND c.rgtn 		  = ?						");

				params.add((String) txnData.get(1));
				paramTypes.add(0);
			} else {
				query.append(" 	AND c.txnRefNo 		  = ?					");

				params.add((String) txnData.get(1));
				paramTypes.add(0);
			}
		}

		if(!"".equals((String) txnData.get(2)))
		{
			query.append(" 	AND c.sendUserId	= ?						");
			params.add((String) txnData.get(2));
			paramTypes.add(0);
		}
		
		if (!"".equals((String) txnData.get(3)) && !"".equals((String) txnData.get(4))) {
			query.append(" 	AND c.partnerTransactionId	= ?	AND c.agentId = ?	");
			params.add((String) txnData.get(3));
			paramTypes.add(0);
			params.add((String) txnData.get(4));
			paramTypes.add(0);
		}
		
		query.append(" 	ORDER BY c.sendCountryCode, c.recvCountryCode, c.subStatusCode,			");
		query.append(" 	c.sendModeCode, c.programCode, c.paymodeType1	");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusCodeDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getTranDisbursementDtl(String groupId, String rgtnList, String statusCodeList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");
		query.append("		c.description, 				");
		query.append("		c.userDescription,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//4
		query.append("		a.sendCountryCode,			");//5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.sendAmount,				");//7
		query.append("		a.sendModeCode,				");
		query.append("		d.programName,				");
		query.append("		a.recvNickName,				");//10
		query.append("		a.recvFirstName,			");
		query.append("		a.recvMiddleName,			");
		query.append("		a.recvLastName,				");
		query.append("		a.recvAddress,				");
		query.append("		a.recvMobileNo,				");//15
		query.append("		a.receiveModeCode,			");
		query.append("		e.receiveModeDesc,			");
		query.append("		a.recvAccNumber,			");
		query.append("		a.recvAccType,				");
		query.append("		a.recvBankName,				");//20
		query.append("		a.recvBankBranch,			");
		query.append("		b.subStatusCode,			");
		query.append("		a.recvAmount,				");//23
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");//25
		query.append("		a.programCode,				");//26
		query.append("		a.groupTransactionId,		");//27
		query.append("		a.recvEmailId,				");//28
		query.append("		a.recvBankState,			");//29
		query.append("		a.recvNearestLogisticCity,	");//30	
		query.append("		b.payAmount,				");//31
		query.append("		b.serviceTaxAmt,			");//32
		query.append("		b.eduCessTaxAmt,			");//33
		query.append("		b.highEduCessTaxAmt,		");//34
		query.append("		a.txnRefNo,					");//35
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm			
		}
		else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm
		}
		
		query.append("		a.groupTxnFee + a.custTxnFee fee,		");//38
		query.append("		a.groupTxnFee, 				");//39
		query.append("		a.custTxnFee,				");//40
		query.append("		a.conversionRate, 			");//41
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	//42
		query.append("		a.fircPurpose,				");//43
		
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode = 'CIP' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode = 'IBTR' THEN f.bankName	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.bankName		");
		query.append("			ELSE ''											");
		query.append("		END bankName,										");//44
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//45
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bankBranch		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bankBranch	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankBranch	");
		query.append("			ELSE ''											");
		query.append("		END bankBranch,										");//46
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.traceNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.traceNo		");
		query.append("			ELSE ''											");
		query.append("		END traceNo,										");//47
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.swiftCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.swiftCode		");
		query.append("			ELSE ''											");
		query.append("		END swiftCode,										");//48
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bsbCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bsbCode		");
		query.append("			ELSE ''											");
		query.append("		END bsbCode,										");//49
		query.append("		i.achAccId,					");//50
		query.append("		a.personalMsg,				");//51
		query.append("		a.expDeliveryDate,			");//52
		query.append("		a.sendUserId,				");//53
		query.append("		b.mandateType,				");//54
		query.append("		a.purposeDesc,				");//55
		query.append("		a.interimSendAmount,		");//56
		query.append("		a.interimConversionRate,	");//57
		query.append("		j.loyaltyPts	,			");//58
		query.append("		a.sendRoleId,				");//59
		query.append("		a.agencyId,					");//60
		query.append("		a.branchId,					");//61
		query.append("		a.agentId,					");//62
		query.append("		a.interimCountryCode,		");//63
		query.append("		a.interimCurrencyCode,		");//64
		query.append("		a.conversionRate,			");//65
		query.append("		a.payModeType1	,			");//66
		query.append("		a.txnAmtPayable	,			");//67
		query.append("		a.recvState	,				");//68
		query.append("		a.recvCity	,				");//69
		query.append("		a.recvPinCode,				");//70
		query.append("		a.CONVERSIONRATEAPPLIED,	");//71
		query.append("		a.feeType,					");//72
		query.append("		a.recvMicr,					");//73
		query.append("		a.sendGroupId				");//74
		query.append("		f.sendAccId,				");//74
		query.append("		a.fircSubPurpose,			");//75
		query.append("		a.subPurposeDesc,			");//76
		query.append("		a.fixedAmountFlag	,		");//77
		query.append("		g.displayName	,			");//78
		query.append("		a.NETRATEAPPLIED,			");//79
		query.append("		a.totalFee	,				");//80
		query.append("		g.sourceOfFund				");//81
		query.append(" FROM								");
		query.append("		Transactions a				");
		query.append("			LEFT JOIN TxnCipDtls f ON a.rgtn = f.rgtn			");
		query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn			");
		query.append("			LEFT JOIN TxnLoyaltyDtls j ON a.rgtn = j.rgtn		");
		query.append("			LEFT JOIN TxnKycDtls k LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) g ON g.sourceOfFund = k.sourceOFFunds and g.groupId =k.groupId ON a.rgtn = k.rgtn ,		");
		
		query.append("		TransactionStatusDetails b,	");
		query.append("		Status c,					");
		query.append("		GrpCntCurSendModeProgram d,	");
		query.append("		ReceiveMode e				");
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND	b.statusCode = c.statusCode	");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");
		query.append(" AND	b.recordStatus = 'A'				");
		query.append(" AND	a.sendGroupId = ?					");
		query.append(" AND	b.statusCode IN ("+statusCodeList+")	");
		query.append(" AND  a.rgtn IN ("+rgtnList+")	");	

		query.append(" ORDER BY  a.rgtn asc				");	

		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "DisbProcessing.java", "DisbProcessing", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTranDisbursementDtl", "DisbProcessing.java", "DisbProcessing", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionPurpose(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rbiPurposeCode			");
		query.append(" FROM							");
		query.append("		GroupUserPurposeMap		");
		query.append(" WHERE						");
		query.append("	   purposeId = (SELECT fircPurpose FROM Transactions WHERE rgtn = ?)		");
		query.append(" AND beneType  = (SELECT receiverType FROM Transactions  WHERE rgtn = ?)		");
		query.append(" AND accType	 = (SELECT  case when recvAccType = 'S' then 'SAVINGS' when recvAccType = 'N' then 'NRE/NRO' when recvAccType = 'C' then 'CURRENT' end recvAccType FROM Transactions WHERE rgtn = ?)	");
		query.append(" AND recordStatus = 'A' 		");
		query.append(" AND isActive 	= 'Y'		");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionPurpose", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	
	public ArrayList getTransactionStatusDetails(String groupId, String userId)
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
		query.append("		a.payModeType1			");
		query.append(" FROM							");
		query.append("		Transactions a,			");
		query.append("		TransactionStatusDetails b,			");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND b.statusCode = c.statusCode 	");
		query.append("		AND b.recordstatus  = 'A' 			");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND a.sendUserId = ?				");
		query.append("		AND b.statusCode in ('101','203','301','208','307','304')");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" AND b.updateddate > trunc(SYSDATE - 15) ");
		} 
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" AND b.updateddate > (CURRENT_DATE - INTERVAL '15 days') ");
		} 
		else {
		    query.append(" AND b.updatedDate > DATEADD(DAY, -15, GETDATE()) ");
		}

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	 public ArrayList getTransactionDetails(ArrayList txnData)
	 {
		  ArrayList<Object> params		= new ArrayList<Object>();
		  ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		  ArrayList result				= new ArrayList();
		  StringBuffer selQry			  = new StringBuffer();
		  RGUtil rgUtil = new RGUtil();
		  String groupId = (String) txnData.get(0);
		
		  selQry.append(" SELECT               ");
		  selQry.append(" a.txnRefNo,          ");//0
		  selQry.append(" a.recvAmount,        ");//1
		  selQry.append(" a.sendAmount,        ");//2
		  selQry.append(" " + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",");//3
		  selQry.append(" " + rgUtil.convertDateFormat("CONVERT(VARCHAR, c.payDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");//4
		  selQry.append(" d.description,       ");//5
		  selQry.append(" a.purposeDesc,       ");//6
		  selQry.append(" a.recvAccNumber,     ");//7
		  selQry.append(" a.recvAccHolderName, ");//8
		  selQry.append(" b.firstName,         ");//9
		  selQry.append(" b.lastName,          ");//10
		  selQry.append(" b.address1,          ");//11
		  selQry.append(" b.address2,          ");//12
		  selQry.append(" b.state,             ");//13
		  selQry.append(" b.city,              ");//14
		  selQry.append(" b.zip ,              ");//15
		  selQry.append(" e.dob ,              ");//16
		  selQry.append(" a.totalFee ,         ");//17
		  selQry.append(" a.convSendAmount ,   ");//18
		  selQry.append(" a.NETRATEAPPLIED,    ");//19
		  selQry.append(" a.sendCurrencyCode,  ");//20
		  selQry.append(" c.statusCode		   ");//21
		  selQry.append(" FROM 				   ");
		  selQry.append("  Transactions a ,    ");
		  selQry.append("  Sender b ,          ");
		  selQry.append("  TransactionStatusDetails c LEFT JOIN Status d ON c.statusCode = d.statusCode, ");
		  selQry.append("  UserMaster e 	   ");
		  selQry.append(" WHERE 					     ");
		  selQry.append(" 	   a.sendUserId = ?          ");
		  selQry.append(" AND  a.sendGroupId = ?         ");
		  selQry.append(" AND  c.recordStatus ='A'       ");
		  selQry.append(" AND  a.rgtn 	= c.rgtn         ");
		  selQry.append(" AND  a.sendUserId = b.UserId   ");
		  selQry.append(" AND  a.sendUserId = e.UserId   ");
		  selQry.append(" AND  a.sendGroupId = b.groupId ");
		  selQry.append(" AND  a.sendGroupId = e.groupId ");
		  
		  params.add((String) txnData.get(1));
		  paramTypes.add(0);
		  params.add((String) txnData.get(0));
		  paramTypes.add(0);
		  
		  if(!"".equals((String) txnData.get(2)))
		  {
			  selQry.append(" AND  a.rgtn 	= ?       ");
			  
			  params.add((String) txnData.get(2));
			  paramTypes.add(0);
		  }
		  
		  if(!"".equals((String) txnData.get(3)))
		  {
			  selQry.append(" AND  c.statusCode = ?   ");
			  
			  params.add((String) txnData.get(3));
			  paramTypes.add(0);
		  }
		  
		  if(!((String)txnData.get(4)).equals("") && !((String)txnData.get(5)).equals(""))
		  {
			  if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
			  {
				  selQry.append(" AND to_char(a.bookingDate,'dd-mm-yyyy HH24:MI:SS') BETWEEN to_char(to_date(?,'yyyy-mm-dd HH24:MI:SS'),'dd-mm-yyyy HH24:MI:SS') AND to_char(to_date(?,'yyyy-mm-dd HH24:MI:SS'),'dd-mm-yyyy HH24:MI:SS') ");
			  }
			  else
			  {
				  selQry.append(" AND a.bookingDate BETWEEN ? AND ? ");
			  }
			
			  params.add((String)txnData.get(4)+" 00:00:00");
			  paramTypes.add(0);
			  params.add((String)txnData.get(5)+" 23:59:59");
			  paramTypes.add(0);
		  }
		  
		  if (!((String)txnData.get(6)).equals(""))
		  {
			  selQry.append(" AND	a.recvNickName = ?			");
			  
			  params.add((String)txnData.get(6));
			  paramTypes.add(0);
		  }

		  if (!((String)txnData.get(7)).equals(""))
		  {
			  selQry.append(" AND a.FAVORITEFLAG = ?			");
			
			  params.add((String)txnData.get(7));
			  paramTypes.add(0);
		  }
		  
		  selQry.append(" ORDER BY a.bookingDate DESC  ");
		 
		  try
		  {
			 result = repository.getRepositoryItems(selQry, params, paramTypes,(String) txnData.get(0));
			 
			 //Logger.log(" getTransactionDetails query : " + selQry + "\n params : " + params + "\n result : " + result.size(), "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);		
			 
			 RGUtil.decryptRowData(result,7, 8, 9 ,10, 11, 12, 16);		
		  }
		  catch(Throwable t)
		  {
			  Logger.log("Error in getTransactionDetails inner catch","TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		  }
		  finally
		  {
			selQry		= null;
			params		= null;
			paramTypes	= null;
		  }

	  return result;
	 }
	 
	public ArrayList getPaymentModeList(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 								");
		query.append("		pm.payModeName,			        ");// 0
		query.append("		pm.payModeDesc,				    ");// 1
		query.append("		pm.payModeCharges				");// 2
		query.append(" FROM						    		");
		query.append("		PaymentMode pm					");
		query.append(" WHERE					        	"); // where
		query.append("		pm.groupId		 = ?	   		");
		query.append(" AND	pm.isActive='Y'			     	");
		
		if(reqData.size()>2)
		{
			query.append(" AND 	pm.payModeName = ?				");
		}

		params.add((String) reqData.get(0));
		paramTypes.add(0);
		
		if(reqData.size()>2)
		{
			params.add((String) reqData.get(2));
			paramTypes.add(0);
		}

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getPaymentModeList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getDenomination(ArrayList reqData) 
	{
		ArrayList<Object> params	  = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query 			  = new StringBuffer();
		ArrayList result 			  = new ArrayList();
		
		// select displayOrder,denomination from CurDenomination where countryCode = 'CA' and currencyCode = 'CAD' and isActive='Y' order by displayOrder asc;
		query.append(" SELECT 								");
		query.append("		cd.displayOrder,			    ");// 0
		query.append("		cd.denomination,				");// 1
		query.append("		cd.title,				    	");// 2
		query.append("		(select isDenominationRequired from AGENCYMASTER where AGENCYID = ? )	");// 3
		query.append(" FROM						   			");
		query.append("		CurDenomination cd				");
		query.append(" WHERE					        	"); 
		query.append("		cd.countryCode		 = ?	   	");
		query.append(" AND	cd.currencyCode		 = ?	   	");
		query.append(" AND	cd.isActive='Y'			     	");
		query.append(" ORDER BY cd.displayOrder ASC			");

		params.add((String) reqData.get(4));
		paramTypes.add(0);
		params.add((String) reqData.get(2));
		paramTypes.add(0);
		params.add((String) reqData.get(3));
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		} 
		catch (Throwable t)
		{
			Logger.log("Error in getDenomination", "TransactionQuery.java", "Transaction", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	
	public int getPaymentDetails(ArrayList reqData) 
	{
		ArrayList quries		        = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry1		        = new StringBuffer();
		StringBuffer insQry2		        = new StringBuffer();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		int insertResult		        = -1;
		String payModeType=(String)reqData.get(27);
		String paybleAmt=(String)reqData.get(4);
		String collAmt=(String)reqData.get(5);
		String groupId=(String)reqData.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{		
			
			insQry1.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
			insQry1.append("		rgtn,					");		
			insQry1.append("		amount,					");		
			insQry1.append("		status,					");		
			insQry1.append("		createdBy,				");	
			insQry1.append("		createdDate,			");
			insQry1.append("		authorizedBy,			");
			insQry1.append("		authorizedDate,			");
			insQry1.append("		amtArrivedDate,			");
			insQry1.append("		payModeType,			");
			insQry1.append("		payModeAmt,				");
			insQry1.append("		refNo,					");
			insQry1.append("		bankName,				");
			insQry1.append("		payModeDate,			");
			insQry1.append("		payModeType1,			");
			insQry1.append("		payModeAmt1,			");
			insQry1.append("		refNo1,					");
			insQry1.append("		bankName1,				");
			insQry1.append("		payModeDate1,			");
			insQry1.append("		payModeType2,			");
			insQry1.append("		payModeAmt2,			");
			insQry1.append("		refNo2,					");
			insQry1.append("		bankName2,				");
			insQry1.append("		payModeDate2,			");
			insQry1.append("		payModeType3,			");
			insQry1.append("		payModeAmt3,			");
			insQry1.append("		refNo3,					");
			insQry1.append("		bankName3,				");
			insQry1.append("		payModeDate3,			");
			insQry1.append("		payModeType4,			");
			insQry1.append("		payModeAmt4,			");
			insQry1.append("		refNo4,					");
			insQry1.append("		bankName4,				");
			insQry1.append("		payModeDate4)			");
			insQry1.append("	VALUES	(					");
			insQry1.append("	?,			"); 
			insQry1.append("	?,			"); 
			insQry1.append("	?,			"); 
			insQry1.append("	?,			");
			insQry1.append("	" + currentdatetime + ",  ");
			insQry1.append("	?,			");
			insQry1.append("	" + currentdatetime + ",  ");
			insQry1.append("	" + currentdatetime + ",  ");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?,			");
			insQry1.append("	?)			");

			params.add((String)reqData.get(33));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			if(groupId!=null && "ALN".equals(groupId))
			{
				if(paybleAmt!=null && collAmt!=null && paybleAmt.equals(collAmt))
				{
					params.add("A");
				}
				else
				{
					params.add("U");
				}
			}
			else
			{
				params.add("A");
			}
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);
			params.add((String)reqData.get(9));
			paramTypes.add(0);
			params.add((String)reqData.get(10));
			paramTypes.add(0);
			params.add((String)reqData.get(11));
			paramTypes.add(0);
			params.add((String)reqData.get(12));
			paramTypes.add(0);
			params.add((String)reqData.get(13));
			paramTypes.add(0);
			params.add((String)reqData.get(14));
			paramTypes.add(0);
			params.add((String)reqData.get(15));
			paramTypes.add(0);
			params.add((String)reqData.get(16));
			paramTypes.add(0);
			params.add((String)reqData.get(17));
			paramTypes.add(0);
			params.add((String)reqData.get(18));
			paramTypes.add(0);
			params.add((String)reqData.get(19));
			paramTypes.add(0);
			params.add((String)reqData.get(20));
			paramTypes.add(0);
			params.add((String)reqData.get(21));
			paramTypes.add(0);
			params.add((String)reqData.get(22));
			paramTypes.add(0);
			params.add((String)reqData.get(23));
			paramTypes.add(0);
			params.add((String)reqData.get(24));
			paramTypes.add(0);
			params.add((String)reqData.get(25));
			paramTypes.add(0);
			params.add((String)reqData.get(26));
			paramTypes.add(0);
			params.add((String)reqData.get(27));
			paramTypes.add(0);
			params.add((String)reqData.get(28));
			paramTypes.add(0);
			params.add((String)reqData.get(29));
			paramTypes.add(0);
			params.add((String)reqData.get(30));
			paramTypes.add(0);
			params.add((String)reqData.get(31));
			paramTypes.add(0);
				
			quries.add(insQry1.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			if(payModeType!=null && payModeType.equals("CASH"))
			{
				Logger.log("reqData.get(17) "+reqData.get(17), "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)reqData.get(0));
				Map<String, String> denomList=(Map<String, String>)reqData.get(32);
				Logger.log("denomList "+denomList, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)reqData.get(0));
				
				String[] denomiationId=new String[0];
				String[] denomiationCnt=new String[0];
				String[] denomiationVal=new String[0];
				String[] returnDenomiationCnt=new String[0];
				String[] returnDenomiationVal=new String[0];
				
				if(denomList.size()>0)
				{
					denomiationId=denomList.get("denomiationId").split("#");
					denomiationCnt=denomList.get("denomiationCnt").split("#");
					denomiationVal=denomList.get("denomiationVal").split("#");
					returnDenomiationCnt=denomList.get("returnDenomiationCnt").split("#");
					returnDenomiationVal=denomList.get("returnDenomiationVal").split("#");
					
						for(int i=0;i<denomiationId.length;i++) 
						{
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							insQry2		= new StringBuffer();
							
							insQry2.append(" INSERT INTO TxnCashDetails (	");
							insQry2.append(" referenceId,				");		//0	
							insQry2.append(" countryCode,				");		//1
							insQry2.append(" currencyCode,				");		
							insQry2.append(" claimFlag,					");		
							insQry2.append(" eventType,					");			
							insQry2.append(" denomiationId,				");		
							insQry2.append(" denomiationCnt,			");		
							insQry2.append(" denomiationVal,			");	
							insQry2.append(" returnDenomiationCnt,		");		
							insQry2.append(" returnDenomiationVal,		");	
							insQry2.append(" eventDate,					");	
							insQry2.append(" createdBy,				    ");		
							insQry2.append(" createdUlId,				");
							insQry2.append(" createdDate				");	
							insQry2.append(" ) VALUES (					");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append(" ? ,							");
							insQry2.append("  "+ currentdatetime + ",	");
							insQry2.append(" ? ,							");

							if("ALN".equals((String)reqData.get(0)) && (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID) == null || "".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID))))
								insQry2.append(" 		-7, ");
							else
								insQry2.append(" 		" + CurrentThreadRequest.get().get(RequestAttributeTypes.ULID) +", ");

							insQry2.append(" 		" + currentdatetime + ") "); 
							 						     
																																																																																				   
							params.add((String)reqData.get(33));//referenceId
							paramTypes.add(0);
							params.add((String)reqData.get(2));//countryCode
							paramTypes.add(0);
							params.add((String)reqData.get(3));//currencyCode
							paramTypes.add(0);
							if(reqData.get(6)!=null && reqData.get(6).equals("0"))
								params.add("C");//claimFlag
							else
								params.add("D");//claimFlag
							paramTypes.add(0);
							params.add("T");//eventType
							paramTypes.add(0);
							params.add((String)denomiationId[i]);//denomiationId
							paramTypes.add(0);
							params.add((String)denomiationCnt[i]);//denomiationCnt
							paramTypes.add(0);
							params.add((String)denomiationVal[i]);//denomiationVal
							paramTypes.add(0);
							params.add((String)returnDenomiationCnt[i]);//returnDenomiationCnt
							paramTypes.add(0);
							params.add((String)returnDenomiationVal[i]);//returnDenomiationVal
							paramTypes.add(0);
							params.add((String)reqData.get(1));//createdBy
							paramTypes.add(0);
							
							quries.add(insQry2.toString());

							paramsList.add(params);
							paramTypesList.add(paramTypes);
							
						}
				}
			}
			
			try 
			{
				Logger.log("quries : "+quries+ " - paramsList :"+paramsList, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)reqData.get(0));

				if(quries!=null && quries.size() > 0)
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getPaymentDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)reqData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPaymentDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)reqData.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry1      = null;
			insQry2      = null;
			params      = null;
			paramTypes  = null;
		}
		return insertResult;
	}
	
	public int getTransactionUniqueReqChecker(ArrayList reqData) 
	{
		ArrayList<Object> params	  = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query 			  = new StringBuffer();
		StringBuffer insupdQry		  = new StringBuffer();
		ArrayList result 			  = new ArrayList();
		int insertupdateResult = -1;
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(1));
		
		// select displayOrder,denomination from CurDenomination where countryCode = 'CA' and currencyCode = 'CAD' and isActive='Y' order by displayOrder asc;
		query.append(" SELECT 								");
		query.append("		tc.txunId			    ");// 0
		query.append("		FROM						    ");
		query.append("		TransactionUniqueReqChecker tc				");
		query.append(" WHERE					        	"); 
		query.append("		tc.txunId		 = ?	   	");
		query.append(" AND	tc.groupId		 = ?	   	");
		query.append(" AND	tc.referenceId    = ?		");
		query.append(" ANd  (tc.status!='S' or tc.status!='P'	");

		params.add((String) reqData.get(0)); //TXUNID
		paramTypes.add(0);
		params.add((String) reqData.get(1)); //GROUPID
		paramTypes.add(0);
		params.add((String) reqData.get(2)); //REFERENCEID
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
			
			if(result != null && result.size() > 0)
			{
				

				try
				{		
					insupdQry.append(" UPDATE TransactionUniqueReqChecker SET	");
					insupdQry.append("		status				= ?		,");
					insupdQry.append("		updatedDate			=" + currentdatetime 	+ ",");
					insupdQry.append("		updatedUlId			=" + CurrentThreadRequest.get().get(RequestAttributeTypes.ULID) +" ");
					insupdQry.append("	WHERE 						");
					insupdQry.append("		tc.txunId		 = ?	   	");
					insupdQry.append(" AND	tc.groupId		 = ?	   	");
					insupdQry.append(" AND	tc.referenceId    = ?		");
					insupdQry.append(" ANd  (tc.status!='S' or tc.status!='P'	");
					
					params.add((String)reqData.get(3)); //STATUS
					paramTypes.add(0);
					params.add(reqData.get(0)); //TXUNID
					paramTypes.add(0);
					params.add(reqData.get(1)); //GROUPID
					paramTypes.add(0);
					params.add(reqData.get(2)); //REFERENCEID
					paramTypes.add(0);
					
					Logger.log("TransactionUniqueReqChecker update query"+insupdQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)reqData.get(1));

					insertupdateResult = repository.executeQuery(insupdQry, params, paramTypes, (String)reqData.get(1));
				
				}
				catch(Throwable t)
				{
					Logger.log("Error in TransactionUniqueReqChecker update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)reqData.get(1));
					insertupdateResult = -1;
				}
			}
			else
			{
				insupdQry.append(" INSERT INTO TransactionUniqueReqChecker	");  
				insupdQry.append("		(groupId,					"); 
				insupdQry.append("		referenceId,					"); 
				insupdQry.append("		intgId,						"); 
				insupdQry.append("		status,						"); 
				insupdQry.append("		updatedBy,					"); 
				insupdQry.append("		updatedDate,					"); 
				insupdQry.append("		updatedUlId)				"); 
				insupdQry.append(" VALUES (							"); 
				insupdQry.append(" 		? ,	 "); 
				insupdQry.append(" 		? ,	 "); 
				insupdQry.append(" 		? ,	 "); 
				insupdQry.append(" 		? ,	 "); 
				insupdQry.append(" 		? ,	 "); 
				insupdQry.append(" 		" + currentdatetime + ", "); 
				insupdQry.append(" 		" + CurrentThreadRequest.get().get(RequestAttributeTypes.ULID) +" )	 "); 
				

				params.add((String)reqData.get(1)); //GROUPID
				paramTypes.add(0);
				params.add((String)reqData.get(2)); //REFERENCEID
				paramTypes.add(0);
				params.add((String)reqData.get(4)); //INTGID
				paramTypes.add(0);
				params.add((String)reqData.get(3)); //STATUS
				paramTypes.add(0);
				params.add((String)reqData.get(5)); //UPDATEDBY
				paramTypes.add(0);


				try
				{
					//Logger.log("getDownloadFileId query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);
					
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(1))))
						insertupdateResult = repository.retrieveIdentityOracle(insupdQry, params, paramTypes, (String)reqData.get(1), new String [] { "TXUNID" });
					else
						insertupdateResult = repository.retrieveIdentity(insupdQry, params, paramTypes,(String)reqData.get(1));
				}
				catch(Throwable t)
				{
					Logger.log("Error in TransactionUniqueReqChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)reqData.get(1));
					insertupdateResult=-1;
				}
			}
		} 
		catch (Throwable t)
		{
			insertupdateResult=-1;

			Logger.log("Error in TransactionUniqueReqChecker", "TransactionQuery.java", "Transaction", t, Logger.CRITICAL, ((String) reqData.get(1)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
			insupdQry=null;
		}

		return insertupdateResult;
	}
	
	public ArrayList getTxnPayDetails(String groupId , String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT								");
		query.append("		tsd.statusCode 	 				");//0 
		query.append("		,t.sendUserId 	 				");//1
		query.append(" FROM									");
		query.append("		TransactionStatusDetails tsd , Transactions t	");
		query.append(" WHERE								");
		query.append("		 tsd.rgtn = ? and tsd.rgtn = t.rgtn				");	
		

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("\n 8614 getTransactionDtl query: "+query + " \n  params : " + params + " result.size():" + result.size(), "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			
			//RGUtil.decryptRowData(result, 3 ,4, 5, 6, 15,21,23);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	 
	public ArrayList getTransfastTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT							");
		query.append("		a.sendGroupId,	 			");//0
		query.append("		a.sendUserId, 				");//1
		query.append("		b.cif, 						");//2
		query.append("		a.recvFirstName,			");//3
		query.append("		a.recvMiddleName,			");//4
		query.append("		a.recvLastName,				");//5
		query.append("		a.recvMobileNo,				");//6
		query.append("		a.recvCountryCode,			");//7
		query.append("		a.recvCountryCode,			");//8
		query.append("		a.receiveModeCode,			");//9
		query.append("		a.recvCurrencyCode,			");//10
		query.append("		a.fircPurpose,				");//11
		query.append("		g.sourceOfFund,				");//12
		query.append("		a.txnRefNo,					");//13
		query.append("		a.recvMicr,					");//14
		query.append("		a.recvAccNumber,			");//15
		query.append("		a.recvAccType,				");//16
		query.append("		a.sendCurrencyCode,			");//17
		query.append("		'CA',						");//18
		query.append("		a.recvAmount,				");//19
		query.append("		c.uniqueIdentifierValue	,	");//20
		query.append("		b.mobile,					");//21
		query.append("		a.recvBankName,				");//22
		query.append("		c.address1,					");//23
		query.append("		c.state,					");//24
		query.append("		c.city,						");//25
		query.append("		c.pinCode,					");//26
		query.append("		c.field2,					");//27
		query.append("		a.receiverType,				");//28
		query.append("		a.recvAccHolderName			");//29
		query.append(" FROM								");
		query.append("		Transactions a	,			");
		query.append("		UserMaster b,				");
		query.append("		Receiver c, 				");
		query.append("		TxnKYCDtls f,				");
		query.append("		GroupSourceOfFund g			");
		query.append(" WHERE							");
		query.append("		a.sendUserId = b.userId		");
		query.append(" AND	a.sendGroupId = b.groupId	");
		query.append(" AND	a.sendGroupId = c.groupId	");
		query.append(" AND	a.sendGroupId = g.groupId		");
		query.append(" AND  f.sourceOFFunds= g.sourceOfFund	");
		query.append(" AND  a.rgtn=f.rgtn					");
		query.append(" AND	a.sendUserId = c.userId		");
		query.append(" AND	a.recvNickName = c.nickName	");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND	a.sendUserId = ?			");
		query.append(" AND  a.rgtn = ?					");		

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 3 ,4, 5, 6, 15,21,23,29);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getTfPinFromRGTN(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		tfpin	,				");
		query.append("		isreleased				");
		query.append(" FROM							");
		query.append("		transfasttransactiondetails	");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");
		query.append(" AND	groupId = ?				");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTfPinFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTpQuoteIdFromRGTN(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		terrapayQuoteId	,		");
		query.append("		terrapayTxnRefNo		");
		query.append(" FROM							");
		query.append("		TerrapayTransactionDetails	");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");
		query.append(" AND	groupId = ?				");
		query.append(" ORDER BY createdDate DESC	");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTpQuoteIdFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getswiftXQuoteIdFromRGTN(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		swiftxQuoteId	,		");
		query.append("		swiftxRefNo				");
		query.append(" FROM							");
		query.append("		SwiftxTransactionDetails");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");
		query.append(" AND	groupId = ?				");
		query.append(" ORDER BY createdDate DESC	");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getswiftXQuoteIdFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getImeQuoteIdFromRGTN(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		imequoteid	,		    ");
		query.append("		imerefno				");
		query.append(" FROM							");
		query.append("		imetransactiondetails   ");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");
		query.append(" AND	groupId = ?				");
		query.append(" ORDER BY createdDate DESC	");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getImeQuoteIdFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	
	public ArrayList getMgSessionIdFromRGTN(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT							");
		query.append("		mgSessionId,				");
		query.append("		mgTxnNo,					");
		query.append("		userId,						");
		query.append("		recvModeCode,				");//3
		query.append("		statusCode,					");//4
		query.append("		createdDate,				");
		query.append("		mgTxnNo,					");
		query.append("		commitAttempt,				");//7
		query.append("		rgtn,						");//8
		query.append("		benefitResponseCode,		");//9
		query.append("		i2cResponseCode,			");//10
		query.append("		benefitResultStatus	,		");//11
		query.append("		paymentStatus				");//12
		query.append(" FROM								");
		query.append("		MoneygramTransactionDetails	");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND (rgtn = ? OR  mgTxnNo = ? )	");
		query.append(" ORDER BY createdDate DESC		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTpQuoteIdFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getUsiMoneySessionIdFromRGTN(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT							");
		query.append("		transSessionId,				");//0
		query.append("		usiRefNo,					");//1
		query.append("		userId,						");//2
		query.append("		recvModeCode,				");//3
		query.append("		statusCode,					");//4
		query.append("		createdDate,				");//5
		query.append("		usiTxnStatus,				");//6
		query.append("		isConfirmed,				");//7
		query.append("		rgtn,						");//8
		query.append("		benefitResponseCode,		");//9
		query.append("		i2cResponseCode,			");//10
		query.append("		benefitResultStatus	,		");//11
		query.append("		paymentStatus,				");//12
		query.append("		txnRefNo					");//13
		query.append(" FROM								");
		query.append("		UsiMoneyTransactionDetails	");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND (rgtn = ? OR  usiRefNo=? )	");
		query.append(" ORDER BY createdDate DESC		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUsiMoneySessionIdFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	
	public ArrayList getRgtnfromMgRefNo(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT							");
		query.append("		mgSessionId,				");
		query.append("		groupId,					");
		query.append("		userId,						");
		query.append("		recvModeCode,				");//3
		query.append("		statusCode,					");//4
		query.append("		createdDate,				");
		query.append("		mgTxnNo,					");
		query.append("		commitAttempt,				");//7
		query.append("		rgtn,						");//8
		query.append("		benefitResponseCode,		");//9
		query.append("		i2cResponseCode,			");//10
		query.append("		benefitResultStatus			");//11
		query.append(" FROM								");
		query.append("		MoneygramTransactionDetails	");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND (rgtn = ? OR  mgTxnNo = ? )	");
		query.append(" ORDER BY createdDate DESC		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTpQuoteIdFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTransactionDetailsList(ArrayList txnListData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String groupId = (String)txnListData.get(0);

		query.append(" SELECT							");					
		query.append("		a.rgtn,	 					");// 0   
		query.append("		b.statusCode, 				");// 1   
		query.append("		c.description, 				");// 2   
		query.append("		c.userDescription,			");// 3   
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 4   
		query.append("		a.sendCountryCode,			");// 5   
		query.append("		a.sendCurrencyCode,			");// 6   
		query.append("		a.sendAmount,				");// 7   
		query.append("		a.sendModeCode,				");// 8   
		query.append("		d.programName,				");// 9   
		query.append("		a.recvNickName,				");// 10  
		query.append("		a.recvFirstName,			");// 11  
		query.append("		a.recvMiddleName,			");// 12  
		query.append("		a.recvLastName,				");// 13  
		query.append("		e.userId,					");// 14  
		query.append("		e.firstName,				");// 15  
		query.append("		e.lastName,					");// 16  
		query.append("		a.recvEmailId,				");// 17 
		query.append("		a.recvCountryCode,			");// 18
		query.append("		f.country,					");// 19
		query.append("		a.recvCurrencyCode,			");// 20
		query.append("		a.recvAmount,				");// 21
		query.append("		a.receiveModeCode,			");// 22
		query.append("		c.userDescription,			");// 23
		query.append("		b.payAmount,				");// 24
		query.append("		a.txnRefNo,					");// 25
		query.append("		a.programCode,				");// 26
		query.append("		b.serviceTaxAmt,			");// 27
		query.append("		b.eduCessTaxAmt,			");// 28
		query.append("		b.highEduCessTaxAmt,		");// 29
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 30
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 31 
		query.append("		a.conversionRate,			");// 32
		query.append("		a.NETRATEAPPLIED,			");// 33
		query.append("		a.FAVORITEFLAG,				");// 34
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 35
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 36
		query.append("		g.txnType,				    ");// 37
		query.append("		case when h.rgtn is null then 'N' else 'Y' end,	");// 38
		query.append("		h.status,				    ");// 39
		query.append("		a.payModeTypeAmount1,		");//40
		query.append("		a.payModeTypeFee1,			");//41
		query.append("		a.payModeTypeAmount2,		");//42
		query.append("		a.payModeTypeFee2,			");//43
		query.append("		a.payModeTypeAmount3,		");//44
		query.append("		a.payModeTypeFee3,			");//45
		query.append("		a.payModeTypeAmount4,		");//46
		query.append("		a.payModeTypeFee4,			");//47
		query.append("		a.payModeTypeAmount5,		");//48
		query.append("		a.payModeTypeFee5,			");//49
		query.append("		a.payModeType1,				");//50
		query.append("		a.payModeType2,				");//51
		query.append("		a.payModeType3,				");//52
		query.append("		a.payModeType4,				");//53
		query.append("		a.payModeType5,				");//54
		query.append("		a.recvBankName,				");//55
		query.append("		a.recvAccNumber,			");//56
		query.append("		a.txnAmtPayable,			");//57
		query.append("		a.recvState,				");//58
		query.append("		a.recvCity	,				");//59
		query.append("		a.totalFee	,				");//60
		query.append("		gg.displayName	,			");//61
		query.append("		a.purposedesc	,			");//62
		query.append("		a.fircPurpose	,			");//63
		query.append("		a.enteredAmount	,			");//64
		query.append("		gg.sourceOfFund	,			");//65

		if(((String)txnListData.get(0)).equals("ALN"))
			query.append("		sp.isSubPurposeDefine		");//66
		else
			query.append("		''		");//66
		
		query.append("		, a.backendChargesOn				");//67
		query.append("		, a.backendChargesCalculated		");//68
		query.append("		, (select city from city where cityCode = a.recvCity and stateCode= a.recvState and countryCode=a.recvCountryCode)		");//69
		query.append("		, a.sendRoleId				");//70
		
		if(((String)txnListData.get(0)).equals("ALN"))
			query.append("		,a.recvMicr		");//71
		else
			query.append("		,''				");//71
		
		query.append("		,a.swiftChargeType				");//72
		
		if(((String)txnListData.get(0)).equals("ALN"))
		{
		  query.append("		,rr.DisplayFirstName,			");//73
		  query.append("		rr.DisplayLastName,				");//74
		  query.append("		rr.DisplayMiddleName,			");//75
		  query.append("		rr.DisplayEmailID				");//76
		}
		else if(((String)txnListData.get(0)).equals("AU") || ((String)txnListData.get(0)).equals("OEQ"))
		{
			 query.append("		,a.paymentDetails			");//73
			 query.append("		,a.payModeTypeCharges1		");//74
			 query.append("		,a.payModeTypeCharges2		");//75
			 query.append("		,a.personalMsg				");//76
		}
		else
		{
			query.append("		,''				");//73
			query.append("		,''				");//74
			query.append("		,''				");//75
			query.append("		,''				");//76
		}
		
		query.append("		,a.payModeTypeCharges4		");//77
		query.append("		,a.convSendAmount			");//78
		query.append("		,b.subStatusCode			");//79
		query.append("		,a.receiverType				");//80
		query.append(" FROM								");
 		query.append("		Transactions a LEFT JOIN TransactionTechnicalDetails g ON a.rgtn = g.rgtn LEFT JOIN TxnAmtCollectionStatusDetails h ON a.rgtn = h.rgtn				"); 
		query.append("	LEFT JOIN TxnKycDtls kk LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) gg ON gg.sourceOfFund = kk.sourceOFFunds and gg.groupId =kk.groupId ON a.rgtn = kk.rgtn ,	"); 
		
		query.append("		TransactionStatusDetails b,	");  
		query.append("		Status c,					");  
		query.append("		GrpCntCurSendModeProgram d,	");  
		query.append("		Sender e,					");
		query.append("		Country f					"); 

		if(((String)txnListData.get(0)).equals("ALN"))
			query.append("		 ,GroupPurpose sp , transactionsAltDetails rr	"); 

		query.append(" WHERE							");			
		query.append("		a.rgtn	= b.rgtn			");			
		query.append(" AND	b.statusCode = c.statusCode	");			
		query.append(" AND	a.sendModeCode = d.sendModeCode		");	
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
																	
		query.append(" AND	a.sendGroupId = e.groupId	");	
		query.append(" AND	a.sendUserId = e.userId		");		

		//query.append(" AND	a.sendLoginId = e.loginId	");	
		query.append(" AND	a.recvCountryCode = f.countryCode	");	
																	
		query.append(" AND	b.recordStatus = 'A'		");			
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND	a.sendUserId = ?			");	

		params.add((String)txnListData.get(0));										
		paramTypes.add(0);	
		
		params.add((String)txnListData.get(7));										
		paramTypes.add(0);											

		
		if (!((String)txnListData.get(2)).equals(""))										
		{															
			query.append(" AND	a.rgtn = ?			");				
			params.add((String)txnListData.get(2));										
			paramTypes.add(0);										
		}
		
		if (!((String)txnListData.get(3)).equals(""))
		{
			query.append(" AND	a.recvNickName = ?			");
			params.add((String)txnListData.get(3));
			paramTypes.add(0);
		}

		if (!((String)txnListData.get(4)).equals(""))
		{
			query.append(" AND b.statusCode = ?			");
			params.add((String)txnListData.get(4));
			paramTypes.add(0);
		}

		if (!((String)txnListData.get(5)).equals("") && !((String)txnListData.get(6)).equals(""))
		{
			query.append(" AND a.bookingDate BETWEEN ? AND ? ");
			params.add((String)txnListData.get(5)+" 00:00:00");
			paramTypes.add(0);
			params.add((String)txnListData.get(6)+" 23:59:59.999");
			paramTypes.add(0);
		}		
			
			query.append(" AND e.userId = ?					");
			params.add((String)txnListData.get(7));
			paramTypes.add(0);

		if("ALN".equals((String)txnListData.get(0))){
			query.append(" AND a.agencyId = ?				");
			params.add((String)txnListData.get(9));
			paramTypes.add(0);
		}
		
		if (!((String)txnListData.get(8)).equals(""))
		{
			query.append(" AND a.FAVORITEFLAG = ?			");
			
			params.add((String)txnListData.get(8));
			paramTypes.add(0);
		}
		
		if(((String)txnListData.get(0)).equals("ALN"))
		{
			query.append(" AND sp.purpose = a.purposeDesc			");
			query.append(" AND sp.countryCode = a.sendCountryCode ");
			query.append(" AND sp.groupId = a.sendGroupId		");
			query.append(" AND a.fircpurpose = sp.purposeid		");// new add query to get distinct
			query.append(" AND a.sendGroupId=rr.groupId			");
		  //query.append(" AND a.recvNickName=rr.nickName		");
		  //query.append(" AND a.sendUserId=rr.userId			");
			query.append(" AND a.rgtn=rr.rgtn		            ");
		}
		
		if (!((String)txnListData.get(8)).equals(""))
			query.append(" ORDER BY a.favouriteUpdatedDate DESC	");
		else		
			query.append(" ORDER BY a.bookingDate DESC			");

		try
		{
			//Logger.log("getTransactionList"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnListData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnListData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("       select 															");
		query.append("       a.recvAmount,														"); //0
		query.append("       a.recvBankName,													"); //1
		query.append("       a.recvAccNumber,													"); //2
		query.append("       a.recvCurrencyCode,												"); //3
		query.append("       a.conversionRate,													"); //4
		query.append("       a.groupTxnFee,														"); //5
		query.append("       a.sendAmount,														"); //6
		query.append("       a.sendCurrencyCode,												"); //7
		query.append("       a.sendModeCode,													"); //8
		query.append("		 case when a.recvAccType='S' then 'SV' else 'CHK' end recvAccType,	"); //9
		query.append("       a.recvAddress,														"); //10
		query.append("       a.recvCity,														"); //11
		query.append("       a.recvCountry,														"); //12
		query.append("       a.recvFirstName,													"); //13
		query.append("       a.recvLastName,													"); //14
		query.append("       a.recvMobileNo,													"); //15
		query.append("       a.recvState,														"); //16 
		query.append("       a.recvPinCode,														"); //17
		query.append("       b.accountNo,														"); //18
		query.append("       b.routingNumber,													"); //19
		query.append("       case when b.accountType='C' then 'CHK' else 'SV' end accountType ,	"); //20
		query.append("       c.address1,														"); //21
		query.append("       d.dob,																"); //22
		query.append("       c.city,															"); //23
		query.append("       a.sendCountryCode,													"); //24
		query.append("       a.sendCurrencyCode,												"); //25
		query.append("       d.emailId,															"); //26
		query.append("       d.ipAddress,														"); //27
		query.append("       d.firstName,														"); //28
		query.append("       d.lastName,														"); //29
		query.append("       d.mobile,															"); //30
		query.append("       a.txnRefNo,														"); //31
		query.append("       c.zip,																"); //32
		query.append("       c.state,															"); //33
		query.append("       a.rgtn,															"); //34
		query.append("       c.ssn,																"); //35
		query.append("       c.address2,														"); //36
		query.append("       c.uniqueIdentifierType,											"); //37
		query.append("       c.uniqueIdentifierValue,											"); //38
		query.append("       c.additionalInfo2 							exiredate,				"); //39
		query.append("       c.additionalInfo1,													"); //40
		query.append("       a.receiveModeCode													"); //41
		query.append("       from Transactions a left join TxnAchDtls b on a.rgtn=b.rgtn,		");
		query.append("       Sender c,															");
		query.append("       UserMaster d 														");
		query.append("       where a.sendUserId=c.userId										");
		query.append("       and a.sendGroupId=?												");
		query.append("       and a.sendUserId=d.userId 											");
		query.append("       and a.rgtn=?		 											");		

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 2,10,13,14,15,18,21,22,26,28,29,30,35,36);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	
	public ArrayList getTransTxnDtlsNew(ArrayList reqList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String groupId=reqList.get(0)==null?"":(String) reqList.get(0);
		String userId =reqList.get(1)==null?"":(String) reqList.get(1);
		String rgtn=reqList.get(2)==null?"":(String) reqList.get(2);
		String achAccId=reqList.get(3)==null?"":(String) reqList.get(3);
		String nickName=reqList.get(4)==null?"":(String) reqList.get(4);

		query.append("       select 															");
		query.append("       a.recvAmount,														"); //0
		query.append("       a.recvBankName,													"); //1
		query.append("       a.recvAccNumber,													"); //2
		query.append("       a.recvCurrencyCode,												"); //3
		query.append("       a.conversionRate,													"); //4
		query.append("       a.groupTxnFee,														"); //5
		query.append("       a.sendAmount,														"); //6
		query.append("       a.sendCurrencyCode,												"); //7
		query.append("       a.sendModeCode,													"); //8
		query.append("		 case when a.recvAccType='S' then 'SV' else 'CHK' end recvAccType,	"); //9
		query.append("       a.recvAddress,														"); //10
		query.append("       a.recvCity,														"); //11
		query.append("       a.recvCountry,														"); //12
		query.append("       a.recvFirstName,													"); //13
		query.append("       a.recvLastName,													"); //14
		query.append("       a.recvMobileNo,													"); //15
		query.append("       a.recvState,														"); //16 
		query.append("       a.recvPinCode,														"); //17
		query.append("       b.accountNo,														"); //18
		query.append("       b.routingNumber,													"); //19
		query.append("       case when b.accountType='C' then 'CHK' else 'SV' end accountType ,	"); //20
		query.append("       c.address1,														"); //21
		query.append("       d.dob,																"); //22
		query.append("       c.city,															"); //23
		query.append("       a.sendCountryCode,													"); //24
		query.append("       a.sendCurrencyCode,												"); //25
		query.append("       d.emailId,															"); //26
		query.append("       d.ipAddress,														"); //27
		query.append("       d.firstName,														"); //28
		query.append("       d.lastName,														"); //29
		query.append("       d.mobile,															"); //30
		query.append("       a.txnRefNo,														"); //31
		query.append("       c.zip,																"); //32
		query.append("       c.state,															"); //33
		query.append("       a.rgtn,															"); //34
		query.append("       c.ssn,																"); //35
		query.append("       c.address2,														"); //36
		query.append("       h.docname,															"); //37
		query.append("       c.uniqueIdentifierValue,											"); //38
		query.append("       c.additionalInfo2 							exiredate,				"); //39
		query.append("       c.additionalInfo1,													"); //40
		query.append("       a.receiveModeCode,													"); //41
		query.append("       e.bankName,														"); //42
		query.append("       f.occupationname,													"); //43
		query.append("       c.companyName,														"); //44
		query.append("       c.additionalInfo3,													"); //45 companyAddress
		query.append("       g.relationship														"); //46 
		query.append("       from Transactions a left join TxnAchDtls b on a.rgtn=b.rgtn,		");
		query.append("       Sender c,															");
		query.append("       UserMaster d, ACHAccount e, Occupation f, Receiver g, documentmaster h");
		query.append("       where a.sendUserId=c.userId										");
		query.append("       and a.sendGroupId=?												");
		query.append("       and a.sendUserId=d.userId 											");
		query.append("       and a.rgtn=? and e.achAccId=? and f.occid=c.occupation	 			");		
		query.append("       and g.userId=? and g.nickname=? and h.doctype=c.uniqueIdentifierType");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(achAccId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(nickName);
		paramTypes.add(0);
		try
		{
			Logger.log("getTransactionDtl  query : "+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 2,10,13,14,15,18,21,22,26,28,29,30,35,36);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getRGTNFromTFPIN(String groupId, String tfpin)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn					");
		query.append(" FROM							");
		query.append("		transfasttransactiondetails			");
		query.append(" WHERE						");
		query.append("		tfpin = ?				");
		query.append(" AND	groupId = ?				");

		params.add(tfpin);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromTFPIN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getViAmericaTxnDtls(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("SELECT 							");
		query.append("		a.rgtn,						"); //0
		query.append("		a.sendUserId,				"); //1
		query.append("		a.sendCountryCode,			"); //2
		query.append("		a.sendCurrencyCode,			"); //3
		query.append("		a.recvCountryCode,			"); //4
		query.append("		a.recvCurrencyCode,			"); //5
		query.append("		a.bookingDate,				"); //6
		query.append("		a.sendAmount,				"); //7
		query.append("		a.recvAmount,				"); //8
		query.append("		a.recvNickName,				"); //9
		query.append("		a.recvFirstName,			"); //10
		query.append("		a.recvLastName,				"); //11
		query.append("		a.recvAddress,				"); //12
		query.append("		a.recvState, 				"); //13
		query.append("		a.recvCity,					"); //14
		query.append("		a.recvPinCode, 				"); //15
		query.append("		a.recvEmailId, 				"); //16
		query.append("		a.recvAccHolderName,		"); //17
		query.append("		a.recvAccNumber,			"); //18
		query.append("		a.recvMicr, 				"); //19
		query.append("		a.recvBankName,				"); //20
		query.append("		a.txnRefNo,					"); //21
		query.append("		c.accountHolder,			"); //22
		query.append("		c.accountNo, 				"); //23
		query.append("		c.accountType,				"); //24
		query.append("		c.bankName, 				"); //25
		query.append("		c.routingNumber ,			"); //26
		query.append("		CAST((ISNULL(a.sendAmount,0) + ISNULL(a.custTxnFee,0) + ISNULL(a.groupTxnFee,0)) AS DECIMAL(10,2)),	"); //27
		query.append("		a.enteredAmount				"); //28
		query.append(" FROM 							"); //0
		query.append("	Transactions a,					"); //0
		query.append("	TxnAchDtls c 					"); //0
		query.append(" WHERE  							"); //0
		query.append("	a.sendGroupId = ? 				"); //0
		query.append("  AND	a.rgtn = c.rgtn				"); //0
		query.append("and a.rgtn=?						");	//0

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 10,11,12,16,17,18,22,23);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getViAmericaTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getViAmericaFeeDtls(String groupId, String loginId, String ccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT  						");
		
		if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  TOP 1					");
		
		query.append("	conversionRate,					");	//0
		query.append("	CASE WHEN fee='' OR fee IS NULL THEN '0' ELSE fee END fee,			");	//1
		query.append("	payer,							");	//2
		query.append("	CASE WHEN taxes='' OR taxes IS NULL THEN '0' ELSE taxes END taxes	");	//3
		query.append(" FROM								");
		query.append("	txnViaDtls						");	
		query.append(" WHERE							");
		query.append("		groupId			= ?			");	
		query.append(" AND	loginId			= ?			");
		query.append(" AND	viaApiStatus	= 'S'		");
		query.append(" AND	requestType IN ('VIA_PAYOUTS','CALCULATE_COSTS')	");
		
		if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" AND	conversionRate	!= ''   	");
		
		query.append(" AND	conversionRate IS NOT NULL	");	
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		if(null != ccId && !"".equals(ccId))
		{
			query.append(" AND txnViaId = ?				");	
			
			params.add(ccId);
			paramTypes.add(0);
		}
		
		query.append(" ORDER By createdDate DESC		");	

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  FETCH FIRST 1 rows only					");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  LIMIT 1				");
		
		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getViAmericaFeeDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getViAmericaSenderDtls(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT 				");
		
		if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  TOP 1					");
		
		query.append(" 	viaId_token,				");
		query.append(" 	idSenderGlobal				");
		query.append(" FROM 						");
		query.append(" 	txnViaDtls 					");
		query.append(" WHERE 						");
		query.append(" 	groupId = ? 				");
		query.append(" AND loginId = ?  			");
		query.append(" AND viaApiStatus = 'S' 		");
		query.append(" AND requestType = 'VIA_SIGNIN' 	");
		query.append(" ORDER BY createdDate DESC	");	
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	FETCH First 1 rows only			");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	LIMIT 1			");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getViAmericaSenderDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getViAmericaReceiverDtls(String groupId, String loginId, String nickName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT 								");
		
		if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  TOP 1							");
		
		query.append(" 	stateOrigin, 						");
		query.append(" 	recipientUuid, 						");
		query.append(" 	receiverCountryCode	,				");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" 	(select relationship from receiver where receiver.nickName=txnViaDtls.nickName and receiver.userId=txnViaDtls.userId  FETCH FIRST 1 rows only)	"); //3
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" 	(select relationship from receiver where receiver.nickName=txnViaDtls.nickName and receiver.userId=txnViaDtls.userId  LIMIT 1)	"); //3
		else
			query.append(" 	(select top 1 relationship from receiver where receiver.nickName=txnViaDtls.nickName and receiver.userId=txnViaDtls.userId  )	"); //3
	
		query.append(" FROM  								");
		query.append(" 	txnViaDtls  						");
		query.append(" WHERE  								");
		query.append(" 	groupId = ?  						");
		query.append(" AND loginId = ?   					");
		query.append(" AND nickName = ? 					");
		query.append(" AND viaApiStatus = 'S'  				");
		query.append(" AND requestType = 'ADD_BENEFICIARY'  ");
		query.append(" ORDER BY createdDate DESC			");	

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  FETCH FIRST 1 rows only					");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  LIMIT 1				");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(nickName);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getViAmericaReceiverDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getStatusList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" select statusCode,description,userDescription,isActive from Status ");	


		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnSofortStatus(String groupId,String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT  tranStatus	");
		query.append("	FROM txnSofortDtls	"); 		
		query.append("	WHERE rgtn = ?		");	

		params.add(rgtn);
		paramTypes.add(0);


		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int updateTransactionType(ArrayList txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE Transactions SET		");
			
			if("TXNTYPE".equalsIgnoreCase((String)txnData.get(4) == null ? "" : (String)txnData.get(4)))			
				updQry.append("		transactionType = ?	");	
			
			if("RRSTYPE".equalsIgnoreCase((String)txnData.get(4) == null ? "" : (String)txnData.get(4)))
				updQry.append("		RRSType = ?			");	
			
			if("NEW_RATE".equalsIgnoreCase((String)txnData.get(4) == null ? "" : (String)txnData.get(4)))
			{
				updQry.append("		conversionRate = (select top 1 conversionRate from TransactionStatusDetails where rgtn = ?),		");		
				updQry.append("		recvAmount = (select top 1 amtCalculated from TransactionStatusDetails where rgtn = ?)				");	
			}
			
			updQry.append("	WHERE						");
			updQry.append("		sendGroupId = ?			");
			updQry.append("	AND sendUserId	= ?			");
			updQry.append("	AND rgtn		= ?			");
			
			if("TXNTYPE".equalsIgnoreCase((String)txnData.get(4) == null ? "" : (String)txnData.get(4)) || "RRSTYPE".equalsIgnoreCase((String)txnData.get(4) == null ? "" : (String)txnData.get(4)))
			{
				params.add((String)txnData.get(3)); //transactionType
				paramTypes.add(0);
			}
			
			if("NEW_RATE".equalsIgnoreCase((String)txnData.get(4) == null ? "" : (String)txnData.get(4)))
			{
				params.add((String)txnData.get(2)); //rgtn
				paramTypes.add(0);
				params.add((String)txnData.get(2)); //rgtn
				paramTypes.add(0);
			}
			
			params.add((String)txnData.get(0)); //sendGroupId
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //sendUserId
			paramTypes.add(0);
			params.add((String)txnData.get(2)); //rgtn
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionType", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionType", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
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

	public Boolean checkACHReturnDetails(ArrayList achReturnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		Boolean checkAchReturn			= true;

		if("CHECK_ACH_RETURN".equalsIgnoreCase((String)achReturnData.get(3) == null ? "" : (String)achReturnData.get(3)))
		{
			query.append(" SELECT DISTINCT		");
			query.append("		a.rgtn			");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	DATEDIFF(MONTH, a.bookingDate, GETDATE()) <= 6	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode	= ? 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	
								
			params.add((String)achReturnData.get(0));
			paramTypes.add(0);
			params.add((String)achReturnData.get(1));
			paramTypes.add(0);
			params.add((String)achReturnData.get(2));
			paramTypes.add(0);
			params.add((String)achReturnData.get(4));
			paramTypes.add(0);
		}

		if("REMITTER_ENROLLED".equalsIgnoreCase((String)achReturnData.get(3) == null ? "" : (String)achReturnData.get(3)))
		{
			query.append(" SELECT				");
			query.append("		txnViaId		");
			query.append(" FROM					"); 		
			query.append("		txnViaDtls		"); 		
			query.append(" WHERE				");	
			query.append("		groupId	= ?		");	
			query.append(" AND	userId	= ?		");	
			query.append(" AND	requestType = 'SIGNUP-ORIGINATORS-2'	");	
			query.append(" AND	(viaApiStatus = 'S' OR viaApiResMessage = 'USER EXIST')	");	
			query.append(" AND	DATEDIFF(DAY, createdDate, GETDATE()) >= 60	");	
					
			params.add((String)achReturnData.get(0));
			paramTypes.add(0);
			params.add((String)achReturnData.get(1));
			paramTypes.add(0);
		}
		
		if("CHECK_LAST_TWO_PAYMENTS".equalsIgnoreCase((String)achReturnData.get(3) == null ? "" : (String)achReturnData.get(3)))
		{
			query.append(" SELECT DISTINCT		");
			query.append("		a.rgtn			");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	CAST(a.sendAmount AS DECIMAL) >= '2500'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode	= ? 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	
					
			params.add((String)achReturnData.get(0));
			paramTypes.add(0);
			params.add((String)achReturnData.get(1));
			paramTypes.add(0);
			params.add((String)achReturnData.get(2));
			paramTypes.add(0);
			params.add((String)achReturnData.get(4));
			paramTypes.add(0);
		}		

		if("CHECK_SAME_BENE_PAYMENTS".equalsIgnoreCase((String)achReturnData.get(3) == null ? "" : (String)achReturnData.get(3)))
		{
			query.append(" SELECT				");
			query.append("		COUNT(a.recvNickName)	");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	CAST(a.sendAmount AS DECIMAL) >= '1000'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode	= ? 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	
			query.append(" GROUP BY a.recvNickName	 	");		
			query.append(" HAVING COUNT(a.recvNickName) >= 2 	");		
					
			params.add((String)achReturnData.get(0));
			paramTypes.add(0);
			params.add((String)achReturnData.get(1));
			paramTypes.add(0);
			params.add((String)achReturnData.get(2));
			paramTypes.add(0);
			params.add((String)achReturnData.get(4));
			paramTypes.add(0);
		}		

		if("CHECK_PAYMENT_AMOUNT".equalsIgnoreCase((String)achReturnData.get(3) == null ? "" : (String)achReturnData.get(3)))
		{
			query.append(" SELECT				");
			query.append("		COUNT(a.recvNickName)	");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	CAST(a.sendAmount AS DECIMAL) >= '1000'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode	= ? 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	
			query.append(" GROUP BY a.recvNickName	 	");		
			query.append(" HAVING COUNT(a.recvNickName) >= 2 	");		
					
			params.add((String)achReturnData.get(0));
			paramTypes.add(0);
			params.add((String)achReturnData.get(1));
			paramTypes.add(0);
			params.add((String)achReturnData.get(2));
			paramTypes.add(0);
			params.add((String)achReturnData.get(4));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)achReturnData.get(0));
			
			if("CHECK_LAST_TWO_PAYMENTS".equalsIgnoreCase((String)achReturnData.get(3) == null ? "" : (String)achReturnData.get(3)))
			{
				if(null != result && result.size() > 1)
					checkAchReturn = true;
				else 
					checkAchReturn = false;
			}
			else
			{
				if(null != result && result.size() > 0)
					checkAchReturn = false;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)achReturnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return checkAchReturn;
	}
	
	
	public int updateTxnStatusForKiaResult(ArrayList txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		String kiaResult = (String)txnData.get(2);
		
		try
		{
			updQry.append(" UPDATE TransactionStatusDetails set 				");
			updQry.append(" statusCode = (SELECT                 				");
			updQry.append(" (													");
			updQry.append(" CASE												");
			updQry.append(" 	WHEN (a.kiaresult='HIGH_RISK' OR a.fraudCheckResult='HIGH_RISK')  THEN '151' ");
			updQry.append(" 	ELSE '107'										");
			updQry.append(" END													");
			updQry.append(" )													");
			updQry.append(" FROM SENDERKYCDETAILS a,transactions b 				");
			updQry.append(" WHERE a.USERID = b.sendUserId        				");
			updQry.append(" and a.groupid = b.sendGroupId       				");
			updQry.append(" and b.rgtn= ? ),      				");
			updQry.append(" updatedby=  ?,                       				");
			updQry.append(" updatedDate=GETDATE()               				");
			updQry.append(" where RGTN= ?         				");
			updQry.append(" and recordStatus= 'A'        				");
										
			params.add((String)txnData.get(1)); //rgtn
			paramTypes.add(0);
			params.add((String)txnData.get(3)); //userId
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //rgtn
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnStatusForKiaResult", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnStatusForKiaResult", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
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

	public ArrayList getTxnDetails(ArrayList userData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		Boolean checkAchReturn			= true;

		if("CHECK_NEW_TXN".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{
			query.append(" SELECT DISTINCT					");
			query.append("		a.rgtn						");
			query.append(" FROM								"); 		
			query.append("		Transactions a, Transactionstatusdetails b 	"); 		
			query.append(" WHERE							");
			query.append(" 		a.sendGroupId	= ?			");
			query.append(" AND	a.sendModeCode	= 'ACH'		");
			query.append(" AND	a.sendUserId	= ?			");	
			query.append(" AND	a.rgtn			= b.rgtn	");	
			query.append(" AND	a.sendCountryCode	= ?		");	
			query.append(" AND	b.statusCode NOT IN ('301','302','307','304')	");	
			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(4));
			paramTypes.add(0);
		}

		if("CHECK_OLD_TXN_FOR_PROMO".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{
			String promoCode = EnvProperties.getPropertyValue("NEW_TXN_PROMO_"+(String)userData.get(0)) == null ? "" : EnvProperties.getPropertyValue("NEW_TXN_PROMO_"+(String)userData.get(0));
			
			query.append(" SELECT DISTINCT					");
			query.append("		a.rgtn						");
			query.append(" FROM								"); 		
			query.append("		Transactions a, Transactionstatusdetails b 	"); 		
			query.append(" WHERE							");
			query.append(" 		a.sendGroupId	= ?			");
			query.append(" AND	a.sendModeCode	= 'ACH'		");
			query.append(" AND	a.sendUserId	= ?			");	
			query.append(" AND	a.rgtn			= b.rgtn	");	
			query.append(" AND	a.sendCountryCode	= ?		");	
			query.append(" AND	b.statusCode NOT IN ('301','302','307','304')	");	
			query.append(" AND	a.payModeType4 = ?			");	
			query.append(" AND	DATEADD(MONTH,-6,GETDATE()) < a.bookingDate	");	
								  
			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(4));
			paramTypes.add(0);
			params.add(promoCode);
			paramTypes.add(0);
		}
		
		if("CHECK_LAST_BOOKED_TXN".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{
			query.append(" SELECT DISTINCT		");
			query.append("		a.rgtn			");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode NOT IN ("+(String)userData.get(2)+") 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	

			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(4));
			paramTypes.add(0);
		}
		
		if("GET_COMPLETED_TXN".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{
			query.append(" SELECT DISTINCT		");
			query.append("		a.rgtn			");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode 	= ? 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	
			
			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(2));
			paramTypes.add(0);
			params.add((String)userData.get(4));
			paramTypes.add(0);
		}
		
		if("CHECK_MONTLY_TXN".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{
			query.append(" SELECT				");
			query.append("		COUNT(a.rgtn)	");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode NOT IN ("+(String)userData.get(2)+") 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	
			query.append(" AND	MONTH(a.bookingDate) = MONTH(GETDATE()) ");	
			query.append(" AND	YEAR(a.bookingDate) = YEAR(GETDATE()) ");
			//query.append(" GROUP BY a.rgtn  			");	
			query.append(" HAVING COUNT(a.rgtn) >= 10 	");	

			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(4));
			paramTypes.add(0);
		}

		if("CHECK_SINGLE_BENE_PER_DAY_TXN".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{			
			query.append(" SELECT				");
			query.append("		COUNT(a.recvNickName)	");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode NOT IN ("+(String)userData.get(2)+") 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	
			query.append(" AND	MONTH(a.bookingDate) = MONTH(GETDATE()) ");	
			query.append(" AND	YEAR(a.bookingDate) = YEAR(GETDATE()) 	");	
			query.append(" AND	DAY(a.bookingDate) = DAY(GETDATE()) 	");	
			query.append(" AND	a.recvNickName = ? 		");	
			query.append(" GROUP BY a.recvNickName  	");	
			query.append(" HAVING COUNT(a.recvNickName) >= 3 			");	

			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(4));
			paramTypes.add(0);
			params.add((String)userData.get(5));
			paramTypes.add(0);
		}

		if("CHECK_ALL_BENE_PER_DAY_TXN".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{			
			query.append(" SELECT				");
			query.append("		COUNT(a.rgtn)	");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode NOT IN ("+(String)userData.get(2)+") 	");	
			query.append(" AND	a.sendCountryCode	= ?	");	
			query.append(" AND	MONTH(a.bookingDate) = MONTH(GETDATE()) ");	
			query.append(" AND	YEAR(a.bookingDate) = YEAR(GETDATE()) 	");	
			query.append(" AND	DAY(a.bookingDate) = DAY(GETDATE()) 	");
			//query.append(" GROUP BY a.rgtn  			");	
			query.append(" HAVING COUNT(a.rgtn) >= 5 	");	

			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(4));
			paramTypes.add(0);
		}
		
		if("GET_TOTAL_TXN_AMOUNT".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)) || "GET_MONTHLY_TOTAL_TXN_AMOUNT".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{
			query.append(" SELECT				");
			query.append("		SUM(a.sendAmount)	");
			query.append(" FROM					"); 		
			query.append("		Transactions a,Transactionstatusdetails b "); 		
			query.append(" WHERE				");	
			query.append("		a.rgtn = b.rgtn	");	
			query.append(" AND	a.sendGroupId	= ?		");
			query.append(" AND	a.sendModeCode	= 'ACH'	");
			query.append(" AND	a.sendUserId	= ?		");
			query.append(" AND	b.statusCode NOT IN ("+(String)userData.get(2)+") 	");	
			query.append(" AND	a.sendCountryCode	= ?	");
			
			if("GET_MONTHLY_TOTAL_TXN_AMOUNT".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
			{
				query.append(" AND	MONTH(a.bookingDate) = MONTH(GETDATE()) ");	
				query.append(" AND	YEAR(a.bookingDate) = YEAR(GETDATE()) 	");
			}

			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(4));
			paramTypes.add(0);
		}		
		
		if("CHECK_USER_COMPLETE_2_MONTHS".equalsIgnoreCase((String)userData.get(3) == null ? "" : (String)userData.get(3)))
		{
			query.append(" SELECT				");
			query.append("		loginId			");
			query.append(" FROM					"); 		
			query.append("		Sender			"); 		
			query.append(" WHERE				");	
			query.append("		groupId = ?		");	
			query.append(" AND	userId	= ?		");	
			query.append(" AND DATEDIFF(DAY, registrationDate, GETDATE()) <= 60	");	

			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)userData.get(0));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)userData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	/** Added by Yashashree / Akshatha on 12-08-2022 **/
	public ArrayList getSenderKYCKiaFraudResult(String groupId, String userid, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		 
		
		query.append("	SELECT							 									");
		query.append("	  	a.groupId,		                                                ");
		query.append("	  	a.userId,                                                       ");
		query.append("	  	a.kiaResult,                                                    ");
		query.append("	  	a.fraudCheckResult ,r.kiaResult,r.fraudCheckResult     			 ");
		query.append("	  FROM                                                              ");
		query.append("	  	SenderKYCDetails a,                                             ");
		query.append("	  	Transactions b  , ReceiverKYCDetails  r                         ");
		query.append("	  WHERE                                                             ");
		query.append("	  	   a.groupId = b.sendGroupId                                    ");
		query.append("	  AND a.userId = b.sendUserId                                       ");
		query.append("	  and b.recvUserId=r.userId                                         ");
		query.append("	  and  r.groupId = b.sendGroupId                                    ");
		query.append("	  and b.recvNickName=r.nickName                                     ");
		//query.append("	  AND b.recvUserId = r.userId                                       ");
		query.append("	  AND a.groupId = ?		  	                                           ");
		query.append(" 		AND b.rgtn = ?														");
		query.append(" 		AND a.userid = ?             									   ");

		params.add(groupId);
		paramTypes.add(0);

		params.add(rgtn);
		paramTypes.add(0);

		params.add(userid);
		paramTypes.add(0);


		try
		{
			Logger.log("getSenderKYCKiaFraudResult :: "+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderKYCKiaFraudResult", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int updateTransactionStatusDetails(ArrayList txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE TransactionStatusDetails SET		");
			updQry.append("		statusCode = ?,					");			

			if(!((String)txnData.get(4)).equals(""))
			{
				updQry.append("		substatuscode = ?,					");
			}
			updQry.append("		updatedBy = ?,						");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
				updQry.append(" updatedDate = localtimestamp 	");
			else 
				updQry.append(" updatedDate = GETDATE()			");
			
			updQry.append(" WHERE rgtn = ?							");	
			updQry.append(" AND  statusCode = ?							");	
			updQry.append(" and recordStatus= 'A'        				");
										
			params.add((String)txnData.get(3)); //toStatus
			paramTypes.add(0);

			if(!((String)txnData.get(4)).equals(""))
			{
				params.add((String)txnData.get(4)); //substatus
				paramTypes.add(0);
			}

			params.add((String)txnData.get(5)); //updatedby
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //rgtn
			paramTypes.add(0);
			params.add((String)txnData.get(2)); //fromStatus
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionStatusDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatusDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getBranchPaymentModeList(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 								");
		
		if("ALN".equalsIgnoreCase((String) reqData.get(0))) {
			
			query.append("		ap.payModeDesc,				    ");// 0
			query.append("		ap.payModeName,			        ");// 1
			query.append("		(case when pm.payModeCharges is null then ap.payModeCharges else pm.payModeCharges end),			");// 2
			query.append("		(case when pm.flatPercFlag is null then ap.flatPercFlag else pm.flatPercFlag end)					");// 3
			query.append(" FROM						    		");
			query.append("	AgentPaymentMode ap left join BranchPaymentMode pm		");
			
			query.append(" on 					        		");
			query.append("		ap.groupId = pm.groupId			");
			query.append(" AND	ap.agencyId = pm.agencyId		");
			query.append(" AND ap.payModeName = pm.payModeName	");
			query.append(" AND	ap.isActive='Y'			     	");
			query.append(" AND	ap.groupId		 = ?	   		");
			query.append(" AND	pm.agencyId		 = ?	   		");
			query.append(" AND	pm.branchId		 = ?	   		");
			query.append(" AND	pm.isActive='Y'			     	");
			query.append(" AND  pm.payModeCharges is not null  	");
			query.append(" Where  								");
			query.append(" 		ap.groupId = ?  				");
			query.append(" and ap.isActive='Y'  				");
			query.append(" AND ap.agencyId = ?  				");
			query.append("  AND ap.payModeCharges is not null  	");

			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			
		}else {
			
			query.append("		pm.payModeDesc,				    ");// 0
			query.append("		pm.payModeName,			        ");// 1
			query.append("		pm.payModeCharges,				");// 2
			query.append("		pm.flatPercFlag					");// 3
			query.append(" FROM						    		");
			query.append("		BranchPaymentMode pm			");
			query.append(" WHERE					        	"); // where
			query.append("		pm.groupId		 = ?	   		");
			query.append(" AND	pm.agencyId		 = ?	   		");
			query.append(" AND	pm.branchId		 = ?	   		");
			query.append(" AND	pm.isActive='Y'			     	");			
			query.append(" AND  pm.payModeCharges is not null  	");
			
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			params.add((String) reqData.get(3));
			paramTypes.add(0);
		}
		
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getBranchPaymentModeList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getGmtMessage(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 								");
		query.append("		ks.gmtMessage				    ");// 0
		query.append(" FROM						    		");
		query.append("		kcbgmtinsertstatus ks			");
		query.append(" WHERE					        	"); // where
		query.append("		ks.groupId		 = ?	   		");
		query.append(" AND	ks.rgtn		 	 = ?	   		");
		query.append(" AND	ks.gmtstatus	 = 'Rejected'	");
		
		params.add((String) reqData.get(0));
		paramTypes.add(0);
		params.add((String) reqData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getGmtMessage", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getRoutingRuleAgent(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		String recvMode = (String) reqData.get(5);

		query.append(" SELECT DISTINCT 						");
		query.append("		d.Routing_Bank,				    ");// 0
		query.append("		d.Routing_Bank_Priority,	    ");// 1
		query.append("		d.Indirect_Routing,				");// 2
		query.append("		b.AGENCYNAME,					");// 3
		query.append("		b.businessName					");// 4
		
		query.append("		, b.ADDRESS1 as 'agencyAddress1'								");// 5
		query.append("		, (select c2.country from country c2 where c2.countryCode = b.countryCode AND c2.isActive = 'Y' ) AS 'AgencyCountry'	");// 6
		query.append("		, b.MOBILE as 'AgencyMobile'									");// 7
		query.append("		, b.UNIQUEIDENTIFIERTYPE as 'AgencyUniqueIdenitierType'			");// 8
		query.append("		, b.UNIQUEIDENTIFIERVALUE as 'AgencyUniqueIdenitierValue'		");// 9
		query.append("		, b.emailid as 'agencyEmailid'									");// 10
		query.append("		, d.Sender_Type									");// 11
		query.append("		, d.Receiver_Type									");// 12
		
		query.append(" FROM						    										");
		query.append("		droute d														");
		query.append("		, AGENCYMASTER b 												");
		query.append("		, AgentRecvMode a												");
		
		if(recvMode.equals("DC"))
			query.append("	, GroupBankNetworkMapping c		");

		query.append(" WHERE					        	"); // where		
		query.append(" 	b.AGENCYID = d.Routing_Bank   		");
		query.append(" and	b.AGENCYID = a.AGENCYID		   		");
		query.append(" and b.ISACTIVE='Y'					");
		query.append(" and a.ISACTIVE='Y'					");
		query.append(" and b.recordStatus='A'				");

		if(recvMode.equals("DC"))
		{
			query.append(" AND cast(b.agencyid as varchar)=c.procPartner ");
			query.append(" and c.isActive='Y' ");
		}

		query.append(" and d.isActive='Y' ");
		
		query.append(" AND	((Snd_Country = ? and Snd_Country_Currency like ?) ");
		query.append(" OR ((d.Snd_Country IS NULL OR d.Snd_Country = '' OR d.Snd_Country ='NULL' OR d.Snd_Country ='ALL' ) AND ");
		query.append(" (d.Snd_Country_Currency 	IS NULL OR d.Snd_Country_Currency = '' OR d.Snd_Country_Currency ='NULL' OR d.Snd_Country_Currency ='ALL')))	");
		
		params.add((String) reqData.get(1));
		paramTypes.add(0);
		params.add("%"+(String) reqData.get(2)+"%");
		paramTypes.add(0);
		
		String recvCountry=(String) reqData.get(3);
		if(recvCountry!=null && !"".equals(recvCountry))
		{
			query.append(" AND	d.Rcv_Country_Currency like ?	");
			query.append(" AND	a.countryCode =  ?	");

			params.add("%"+recvCountry+"-%");
			paramTypes.add(0);			
			params.add(recvCountry);
			paramTypes.add(0);
		}
		
		String recvCurrency=(String) reqData.get(4);
		if(recvCurrency!=null && !"".equals(recvCurrency))
		{
			query.append(" AND	d.Rcv_Country_Currency like ?	");
			query.append(" AND	a.currencyCode =  ?	");

			params.add("%-"+recvCurrency+"%");
			paramTypes.add(0);
			params.add(recvCurrency);
			paramTypes.add(0);
		}
		
		
		if(recvMode!=null && !"".equals(recvMode))
		{
			query.append(" AND	d.Rcv_Mode = ?	");
			query.append(" AND	d.Rcv_Mode = a.receiveModeCode ");
			params.add(recvMode);
			paramTypes.add(0);
		}
		
		String programCode=(String) reqData.get(6);
		if(programCode!=null && !"".equals(programCode))
		{
			query.append(" AND	d.Program = ?	");
			params.add(programCode);
			paramTypes.add(0);
		}
		
		String sendModeCode=(String) reqData.get(7);
		if(sendModeCode!=null && !"".equals(sendModeCode))
		{
			query.append(" AND	d.Send_mode = ?	");
			params.add(sendModeCode);
			paramTypes.add(0);
		}
		
		String senderType=(String) reqData.get(8);
		if(senderType!=null && !"".equals(senderType))
		{
			query.append(" AND	d.Sender_Type = ?	");
			params.add(senderType);
			paramTypes.add(0);
		}
		
		String receiverType=(String) reqData.get(9);
		if(receiverType!=null && !"".equals(receiverType))
		{
			query.append(" AND	d.Receiver_Type = ?	");
			params.add(receiverType);
			paramTypes.add(0);
		}
		
		String branch=(String) reqData.get(10);
		if(branch!=null && !"".equals(branch))
		{
			query.append(" AND	d.branch = ?	");
			params.add(branch);
			paramTypes.add(0);
		}
		
		String entityId=(String) reqData.get(11);
		if(entityId!=null && !"".equals(entityId))
		{
			query.append(" and ( d.Entity=? OR d.Entity = '' OR d.Entity ='NULL' OR d.Entity 	IS NULL)	");
			params.add(entityId);
			paramTypes.add(0);
		}
		
		String bankId=(String) reqData.get(12);

		if(recvMode.equals("DC") && bankId != null && !bankId.equals(""))
		{
			query.append(" and c.bankId	=?					 ");
			params.add(bankId);
			paramTypes.add(0);
		}
			query.append(" order by d.Routing_Bank_Priority");
		
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getRoutingRuleAgent", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getTxnResponseDtls(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");

		if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" TOP 1					");

		query.append("		TxnDate	,			");
		query.append("		TxnID	,			");
		query.append("		TxnSrNo				");
		query.append(" FROM						");
		query.append("		TxnResponseDtls		");
		query.append(" WHERE					");
		query.append("		rgtn 		= ?		");
		query.append("	AND groupId 	= ?		");
		query.append(" ORDER BY createdDate DESC	");

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" FETCH FIRST 1 ROWS ONLY	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" LIMIT 1					");


		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionPurpose", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTerrapayTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("select 						");
		query.append("a.sendGroupId,				");
		query.append("a.sendUserId,					");
		query.append("a.rgtn,						");
		query.append("a.receiveModeCode,			");
		query.append("a.recvAmount,					");
		query.append("a.recvCurrencyCode,			");
		query.append("a.txnRefNo,					");
		query.append("b.mobile,						");//7
		query.append("a.recvAccNumber,				");//8
		query.append("a.recvAccType,				");
		query.append("a.recvBankName,				");
		query.append("a.recvMicr,					");
		query.append("a.recvMobileNo,				");//12
		query.append("b.dob,						");//13
		query.append("c.nationality ,				");
		query.append("c.uniqueIdentifierType,		");
		query.append("c.uniqueIdentifierValue,		");
		query.append("c.address1,					");//17
		query.append("c.city,						");
		query.append("c.countryCode,				");
		query.append("c.firstName,					");//20
		query.append("c.lastName,					");//21
		query.append("a.recvFirstName,				");//22
		query.append("a.recvLastName,				");//23
		query.append("a.recvNickName,				");//24
		query.append("h.purpose1,					");//25
		query.append("g.sourceOfFund1,				");
		query.append("r.relationship1,				");//27
		query.append("a.recvCountryCode,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//29// YYYY-MM-dd
		query.append("b.cif,						");//30
		query.append("a.convSendAmount,				");//31 convSendAmount
		query.append("a.recvUniqueIdentifierValue,	");//32
		query.append("a.sendCurrencyCode,			");//33
		query.append("a.recvAddress,				");//34
		query.append("a.recvState,					");//35
		query.append("a.recvcity,					");//36
		query.append("a.recvPinCode,				");//37
		query.append("a.recvCountry					");//38
		query.append("from 							");
		query.append("Transactions a 			 	");
		query.append("Left Join Relationship r	ON	a.recvRelationship =r.relationshipValue, ");
		query.append("UserMaster b,					");
		query.append("Sender c , 					");
		query.append("TxnKYCDtls f,					");
		query.append("GroupSourceOfFund g,			");
		query.append("GroupPurpose h				");
		query.append("where 								");
		query.append("a.sendUserId=b.userId 				");
		query.append("AND a.sendUserId=c.userId 			");
		query.append("AND a.sendGroupId=b.groupId 			");
		query.append("AND a.sendGroupId=c.groupId			");
		query.append("AND a.sendGroupId=r.groupId			");
		query.append("AND a.sendGroupId=f.groupId			");
		query.append("AND a.sendGroupId=h.groupId			");
		query.append("AND a.sendGroupId=g.groupId			");
		query.append("AND a.rgtn=f.rgtn						");
		query.append("AND f.sourceOFFunds=g.sourceOfFund	");
		query.append("AND a.fircPurpose=h.purposeId			");
		query.append("AND a.sendGroupId=? 					");
		query.append("AND a.sendUserId =? 					");
		query.append("AND a.rgtn=?							");		

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 7,8,12,13,17,20,21,22,23,34);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getMoneygramTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("select 						");
		query.append("a.sendGroupId,				");
		query.append("a.sendUserId,					");
		query.append("a.rgtn,						");
		query.append("a.receiveModeCode,			");
		query.append("a.convSendAmount,				");//4
		query.append("a.recvCurrencyCode,			");
		query.append("a.txnRefNo,					");
		query.append("b.mobile,						");//7
		query.append("a.recvAccNumber,				");//8
		query.append("a.recvAccType,				");
		query.append("a.recvBankName,				");
		query.append("a.recvMicr,					");
		query.append("a.recvMobileNo,				");//12
		query.append("b.dob,						");//13
		query.append("c.nationality ,				");
		query.append("a.recvUniqueIdentifierType,	");
		query.append("a.recvUniqueIdentifierValue,	");
		query.append("c.address1,					");//17 Sender Address
		query.append("c.city,						");//18 Sender City
		query.append("c.countryCode,				");//19 Sender Country
		query.append("c.firstName,					");//20 Sender First Name
		query.append("c.lastName,					");//21
		query.append("a.recvFirstName,				");//22
		query.append("a.recvLastName,				");//23
		query.append("a.recvNickName,				");//24
		query.append("h.purpose2,					");//25
		query.append("g.sourceOfFund2,				");
		query.append("e.relationship2,				");//27
		query.append("a.recvCountryCode,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//29// YYYY-MM-dd
		query.append("b.loginId	,					");//30
		query.append("a.recvCountryCode,			");//31
		query.append("a.sendCountryCode,			");//32
		query.append("c.mobile	,					");//33
		query.append("c.occupation	,				");//34
		query.append("a.sendCurrencyCode,			");//35
		query.append("j.mgOccValue,					");//36 occupation name
		query.append("c.zip	,						");//37 sender Zip
		query.append("a.recvcity,					");//38 receiver city
		query.append("a.recvstate,					");//39 receiver state
		query.append("a.recvMiddleName				");//40 recvMiddleName
		query.append("from 							");
		query.append("Transactions a 				");
		query.append("	LEFT JOIN UserMaster b ON a.sendUserId=b.userId 													");
		query.append("	LEFT JOIN GroupPurpose h ON  a.fircPurpose=h.purposeId AND a.sendGroupId=h.groupId 					");
		query.append("	LEFT JOIN Relationship e ON	a.recvRelationship =e.relationshipValue	AND a.sendgroupId=e.groupId, 	");
		query.append("	TxnKYCDtls f LEFT JOIN GroupSourceOfFund g ON f.sourceOFFunds=g.sourceOfFund AND f.groupId=g.groupId, 		");
		query.append("	Sender c LEFT JOIN occupationMap j ON  c.occupation=j.occId AND c.groupId=j.groupId 				");
		query.append("where 								");
		query.append("a.rgtn=f.rgtn							");
		query.append("AND a.sendUserId=c.userId 							");
		query.append("AND a.sendGroupId=c.groupId							");
		query.append("AND a.sendGroupId=f.groupId							");
		query.append("AND a.sendGroupId=? 					");
		query.append("AND a.sendUserId =? 					");
		query.append("AND a.rgtn=?							");	
		query.append("AND a.PROCESSINGPARTNER = 'MONEYGRAM'	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 7,8,12,13,17,20,21,22,23,33,40);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getUsiMoneyTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("select 						");
		query.append("a.sendGroupId,				");
		query.append("a.sendUserId,					");
		query.append("a.rgtn,						");
		query.append("a.receiveModeCode,			");
		query.append("a.convSendAmount,				");//4
		query.append("a.recvCurrencyCode,			");
		query.append("a.txnRefNo,					");
		query.append("b.mobile,						");//7
		query.append("a.recvAccNumber,				");//8
		query.append("a.recvAmount,					");
		query.append("a.recvBankName,				");
		query.append("a.recvMicr,					");
		query.append("a.recvMobileNo,				");//12
		query.append("b.dob,						");//13
		query.append("c.nationality ,				");
		query.append("a.recvUniqueIdentifierType,	");
		query.append("a.recvUniqueIdentifierValue,	");
		query.append("c.address1,					");//17 Sender Address
		query.append("c.city,						");//18 Sender City
		query.append("c.countryCode,				");//19 Sender Country
		query.append("c.firstName,					");//20 Sender First Name
		query.append("c.lastName,					");//21
		query.append("a.recvFirstName,				");//22
		query.append("a.recvLastName,				");//23
		query.append("a.recvNickName,				");//24
		query.append("h.purpose4,					");//25
		query.append("g.sourceOfFund4,				");
		query.append("e.relationship2,				");//27
		query.append("a.recvCountryCode,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//29// YYYY-MM-dd
		query.append("b.loginId	,					");//30
		query.append("a.recvCountryCode,			");//31
		query.append("a.sendCountryCode,			");//32
		query.append("c.mobile	,					");//33
		query.append("c.occupation	,				");//34
		query.append("a.sendCurrencyCode,			");//35
		query.append("j.mgOccValue,					");//36 occupation name
		query.append("c.zip	,						");//37 sender Zip
		query.append("a.recvcity,					");//38 receiver city
		query.append("a.recvstate					");//39 receiver state
		query.append("from 							");
		query.append("Transactions a 				");
		query.append("	LEFT JOIN UserMaster b ON a.sendUserId=b.userId 													");
		query.append("	LEFT JOIN GroupPurpose h ON  a.fircPurpose=h.purposeId AND a.sendGroupId=h.groupId 					");
		query.append("	LEFT JOIN Relationship e ON	a.recvRelationship =e.relationshipValue	AND a.sendgroupId=e.groupId, 	");
		query.append("	TxnKYCDtls f LEFT JOIN GroupSourceOfFund g ON f.sourceOFFunds=g.sourceOfFund AND f.groupId=g.groupId, 		");
		query.append("	Sender c LEFT JOIN occupationMap j ON  c.occupation=j.occId AND c.groupId=j.groupId 				");
		query.append("where 								");
		query.append("a.rgtn=f.rgtn							");
		query.append("AND a.sendUserId=c.userId 							");
		query.append("AND a.sendGroupId=c.groupId							");
		query.append("AND a.sendGroupId=f.groupId							");
		query.append("AND a.sendGroupId=? 					");
		query.append("AND a.sendUserId =? 					");
		query.append("AND a.rgtn=?							");	
		query.append("AND a.PROCESSINGPARTNER = 'USIMONEY'	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 7,8,12,13,17,20,21,22,23,33);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnRFXNotificationDtls(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append(" SELECT DISTINCT				");
		query.append("		(b.note),				");
		query.append("		a.userId,				");
		query.append("		a.requestType,			");
		query.append("		a.rgtn	,				");
		query.append("		a.responseID,			");
		query.append("		b.requestType,			");
		query.append("		b.type,					");
		query.append("		b.status,				");
		query.append("		a.createdDate			");
		query.append(" FROM							");
		query.append("		TxnRationalFXDtls a,				");
		query.append("		TxnRFXNotificationDtls b			");
		query.append(" WHERE									");
		query.append("		b.status = 'REJECTED'				");
		query.append("		AND b.type = 'DOCUMENT'				");
		query.append("		AND a.requestType = 'Client'		");
		query.append("		AND a.responseID = b.clientID 		");
		query.append("		AND userId = ?						");

		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTxnCollectionNotifDtls(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		 
		query.append(" SELECT 						");
		query.append("		a.rgtn,					");
		query.append("		a.updatedDate,			");
		query.append("		a.statusCode			");
		query.append(" FROM							");
		query.append("		TransactionStatusDetails a,			");
		query.append("		transactions b						");
		query.append(" WHERE									");
		query.append("		a.rgtn = b.rgtn						");
		query.append("	AND a.statusCode = '154'				");
		query.append("	AND a.rgtn not in (Select rgtn from TxnAmtCollectionStatusDetails)	");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	AND a.updateddate < sysdate - 1				");
		else
			query.append("	AND a.updatedDate < FORMAT(GETDATE()-1,'yyyy-MM-dd')				");
		
		query.append("	AND b.sendUserId = ?					");

		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnCollectionNotifDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getRgtnForWiseTransactionId(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("		WISETRANSACTIONDID = ?	");
		query.append(" 	AND	sendGroupId = ?			");
		
		params.add(rgtn);
		paramTypes.add(0);
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnForWiseTransactionId", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getRgtnForLuluTransactionId(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("		LULUTRANSACTIONID = ?	");
		query.append(" 	AND	sendGroupId = ?			");
		
		params.add(rgtn);
		paramTypes.add(0);
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnForLuluTransactionId", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getRGTNfromUserId(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo,				");
		query.append("		sendUserId				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("		sendGroupId = ?			");
		query.append("	AND sendUserId = ?			");
		query.append("	AND	txnRefNo = ?			");

		params.add((String) reqData.get(0));
		paramTypes.add(0);
		params.add((String) reqData.get(1));
		paramTypes.add(0);
		params.add((String) reqData.get(2));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) reqData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getAgentPaymentModeList(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 								");
		query.append("		pm.payModeDesc,				    ");// 0
		query.append("		pm.payModeName,			        ");// 1
		query.append("		pm.payModeCharges,				");// 2
		query.append("		pm.flatPercFlag					");// 3
		query.append(" FROM						    		");
		query.append("		AgentPaymentMode pm				");
		query.append(" WHERE					        	"); // where
		query.append("		pm.groupId		 = ?	   		");
		query.append(" AND	pm.agencyId		 = ?	   		");
		query.append(" AND	pm.isActive='Y'			     	");
		query.append(" AND  pm.payModeCharges is not null  	");
		
		
		params.add((String) reqData.get(0));
		paramTypes.add(0);
		params.add((String) reqData.get(2));
		paramTypes.add(0);
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getAgentPaymentModeList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getGroupPaymentModeList(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 								");
		query.append("		pm.payModeDesc,				    ");// 0
		query.append("		pm.payModeName,			        ");// 1
		query.append("		pm.payModeCharges,				");// 2
		query.append("		'F' as 'flatPercFlag'			");// 3
		query.append(" FROM						    		");
		query.append("		PaymentMode pm					");
		query.append(" WHERE					        	"); // where
		query.append("		pm.groupId		 = ?	   		");
		query.append(" AND	pm.isActive='Y'			     	");
		query.append(" AND  pm.payModeCharges is not null  	");
		
		
		params.add((String) reqData.get(0));
		paramTypes.add(0);
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getPaymentModeList1", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public int updateExtTxnId(ArrayList txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE Transactions SET		");	
			
			if(!("".equals((String)txnData.get(1))))
				updQry.append("		extTxnId = ?			");
			
			if(!("".equals((String)txnData.get(3))))
				updQry.append("		refCode = ?			");
			
			updQry.append("	WHERE						");
			updQry.append("		sendGroupId = ?			");
			updQry.append("	AND rgtn		= ?			");
			
			if(!("".equals((String)txnData.get(1))))
			{
				params.add((String)txnData.get(1)); //extTxnId
				paramTypes.add(0);
			}
			if(!("".equals((String)txnData.get(3))))
			{
				params.add((String)txnData.get(3)); //refCode
				paramTypes.add(0);
			}
			params.add((String)txnData.get(0)); //sendGroupId
			paramTypes.add(0);
			params.add((String)txnData.get(2)); //rgtn
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateExtTxnId", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}	
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateExtTxnId", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTransactionRecvAmount(String rgtn, String groupId, String calRecvAmount, String recvAmountWithoutBackendCharg)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE Transactions SET		");	
			updQry.append("		recvAmount = ?			");
			updQry.append("	WHERE						");
			updQry.append("		sendGroupId = ?			");
			updQry.append("	AND rgtn		= ?			");
			
			params.add(calRecvAmount); //sendGroupId
			paramTypes.add(0);
			
			params.add(groupId); //sendGroupId
			paramTypes.add(0);
			
			params.add(rgtn); //rgtn
			paramTypes.add(0);
			
			Logger.log("In updateTransactionRecvAmount 1st query - updQry :"+updQry+" params :"+params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, groupId);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionRecvAmount for table Transactions", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			updQry 			= new StringBuffer();
			updateResult = -1;
			
			updQry.append(" UPDATE TransactionStatusDetails SET	payAmount = ?	");			
			updQry.append("	WHERE rgtn		= ?			");
			
			params.add(recvAmountWithoutBackendCharg); //sendGroupId
			paramTypes.add(0);
			
			params.add(rgtn); //rgtn
			paramTypes.add(0);
			
			Logger.log("In updateTransactionRecvAmount 2nd query - updQry :"+updQry+" params :"+params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, groupId);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionRecvAmount for table TransactionStatusDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionRecvAmount", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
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
	
	public int insertInvoiceDetails(ArrayList invoiceData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int insertResult 				= -1;
		
		try
		{
			insQry.append(" INSERT INTO bzInvoiceDetails (	");
			insQry.append(" groupId,					");//0
			insQry.append(" userId,						");//1						
			insQry.append(" companyId,					");//2
			insQry.append(" invoiceNumber,				");//3
			insQry.append(" sendCountryCode,			");//4	
			insQry.append(" sendCurrencyCode,			");//5
			insQry.append(" recvCountryCode,			");//6
			insQry.append(" recvCurrencyCode,			");//7
			insQry.append(" sendModeCode,				");//8
			insQry.append(" programCode,				");//9			
			insQry.append(" sendAmount,					");//10
			insQry.append(" recvAmount,					");//11
			insQry.append(" fircPurpose,				");//12
			insQry.append(" description,				");//13
			insQry.append(" statusFlag,					");//14
			insQry.append(" createdBy,					");
			insQry.append(" bookingDate,				");
			insQry.append(" createdDate					");		
			insQry.append(" ) VALUES (					");
			insQry.append(" ? ,							");//0
			insQry.append(" ? ,							");//1
			insQry.append(" ? ,							");//2
			insQry.append(" ? ,							");//3
			insQry.append(" ? ,							");//4
			insQry.append(" ? ,							");//5
			insQry.append(" ? ,							");//6
			insQry.append(" ? ,							");//7
			insQry.append(" ? ,							");//8
			insQry.append(" ? ,							");//9
			insQry.append(" ? ,							");//10
			insQry.append(" ? ,							");//11
			insQry.append(" ? ,							");//12
			insQry.append(" ? ,							");//13			
			insQry.append(" 'P' ,						");//14
			insQry.append(" ? ,							");//15
			insQry.append(" GETDATE(),GETDATE() )		");					     
																																																																																   
			params.add((String)invoiceData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)invoiceData.get(1));//userId
			paramTypes.add(0);			
			params.add((String)invoiceData.get(2));//companyId
			paramTypes.add(0);
			params.add((String)invoiceData.get(3));//invoiceNumber
			paramTypes.add(0);
			params.add((String)invoiceData.get(4));//sendCountryCode
			paramTypes.add(0);
			params.add((String)invoiceData.get(5));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)invoiceData.get(6));//recvCountryCode
			paramTypes.add(0);
			params.add((String)invoiceData.get(7));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String)invoiceData.get(8));//sendModeCode
			paramTypes.add(0);
			params.add((String)invoiceData.get(9));//programCode
			paramTypes.add(0);
			params.add((String)invoiceData.get(10));//sendAmount
			paramTypes.add(0);
			params.add((String)invoiceData.get(11));//recvAmount
			paramTypes.add(0);
			params.add((String)invoiceData.get(12));//fircPurpose
			paramTypes.add(0);
			params.add((String)invoiceData.get(13));//description
			paramTypes.add(0);			
			params.add((String)invoiceData.get(1));//createdBy
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)invoiceData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertInvoiceDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)invoiceData.get(0));
				insertResult = -1;
			}	
		}	
		catch(Throwable t)
		{
			Logger.log("Error in insertInvoiceDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)invoiceData.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int updateInterimConversionD(ArrayList txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE Transactions SET									");			
			updQry.append("		outwardTransactionFlag  = gcr.outwardflag,			");
			updQry.append("		interimConversionRate  = gcr.interimRecvconvRate	");
			updQry.append("	From  GroupCurrencyRate gcr								");
			updQry.append("	WHERE													");
			updQry.append("		gcr.groupId = ?										"); 
			updQry.append("	AND rgtn = ?											");
			updQry.append("	AND sendGroupId = gcr.groupId							");
			updQry.append("	AND gcr.isActive = 'Y' AND gcr.recordStatus = 'A'									");
			updQry.append("	AND gcr.sendCountryCode = ?								");
			updQry.append("	AND gcr.recvCountryCode = ?								");
			updQry.append("	AND gcr.recvCurrencyCode = ?							");
			updQry.append("	AND gcr.RECVMODE = ?									");
			updQry.append("	AND gcr.PROCESSINGPARTNER = ?							");
			updQry.append("	AND (? BETWEEN gcr.rangeFrom AND gcr.rangeTo)			");
			
			params.add((String)txnData.get(0)); //getGroupId
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //getRgtn
			paramTypes.add(0);
			params.add((String)txnData.get(2)); //getSendCountryCode 
			paramTypes.add(0);
			params.add((String)txnData.get(3)); //getRecvCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(4)); //getRecvCurrencyCode
			paramTypes.add(0);
			params.add((String)txnData.get(5)); //getReceiveModeCode
			paramTypes.add(0);
			params.add((String)txnData.get(6)); //getProcessingPartner
			paramTypes.add(0);
			params.add((String)txnData.get(7)); //getTransactionAmount
			paramTypes.add(0);
			
			try 
			{
				Logger.log("\n\n updateInterimConversionD \n Query :"+updQry + " \n  params : " + params, "Transactions.java", "performanceRptExchangeRate2", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateInterimConversionD", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}	
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateInterimConversionD", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getAgencyLocatorList(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		Logger.log("getAgencyLocatorList : reqData : "+reqData, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) reqData.get(0));

		
		
		if(!"".equals((String) reqData.get(11)) && "NA".equals((String) reqData.get(11))) //if agencyid is not blank
		{
			Logger.log("in first if", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) reqData.get(0));
			
			Logger.log("branchId: "+(String) reqData.get(3) +"\n branchid trim :"+((String) reqData.get(3)).trim(),
					"TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) reqData.get(0));
			
			if ("".equals((String) reqData.get(3))) {
				Logger.log("in second if", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) reqData.get(0));
				
		/*		query.append("	  SELECT									");
				query.append("	        distinct                        ");
				query.append("	        B.AGENCYNAME,                       ");
				query.append("			B.AGENCYID     ,                    ");
				query.append("			B.ISANYWHEREPAYOUT   ,              ");
				query.append("			C.BRANCHID   ,                      ");
				query.append("			C.BRANCHNAME                     	");
				query.append("			, c.ADDRESS1                 		");
				query.append("			, cc.country                 		");
				query.append("			, c.MOBILE                 			");
				query.append("			,B.businessName		            ");
				query.append("			,B.ADDRESS1 as 'agencyAddress1'		            			");	//9
				query.append("			,c2.country as 'AgencyCountry'		            			");	//10
				query.append("			,B.MOBILE as 'AgencyMobile'		            				");	//11
				query.append("			,B.UNIQUEIDENTIFIERTYPE as 'AgencyUniqueIdenitierType'		");	//12
				query.append("			,B.UNIQUEIDENTIFIERVALUE as 'AgencyUniqueIdenitierValue'	");	//13
				query.append("			,B.emailid as 'agencyEmailid'								");	//14
				query.append("			, C.emailid   as 'branchEmailid'                      	 		"); //15
				query.append("			, C.REMARK   as 'branchRemark'                      	 		"); //16
				query.append("	 FROM                                       ");		
	
				query.append("	        GroupAgencyRecvCountryCurrency D,");
				query.append(" AGENCYMASTER B								");
				query.append("	,BRANCHMASTER C              			");
				query.append("	,	Country cc								");
				query.append("	        ,AgentRecvMode E	");
				query.append("	        , Country c2		");
				query.append("	 WHERE                                      ");
				query.append("			B.ISACTIVE = 'Y' AND D.ISACTIVE='Y'                   ");
	
				query.append("	 AND    B.groupid = ? ");
				query.append("	 AND	B.RECORDSTATUS = 'A'                ");
				query.append("	 AND	C.ISACTIVE = 'Y'                ");
				query.append("	 AND	C.RECORDSTATUS = 'A'                ");
				query.append("	 AND 	cc.isActive = 'Y'         			");
				query.append("	 AND 	c.COUNTRYCODE = cc.countryCode        ");
				query.append("	 AND    B.AGENCYID = D.AGENCYID         ");
				query.append("	 AND    B.groupid = D.groupid         ");
				query.append("	 AND    D.COUNTRYCODE = ?                	");
				query.append("	 AND	D.countryCode+'-'+D.currencyCode = ?   		");        */
				
				query.append(" SELECT DISTINCT                                                               ");
				query.append("    B.agencyname,                                                              ");
				query.append("    B.agencyid,                                                                ");
				query.append("    B.isanywherepayout,                                                        ");
				query.append("    C.branchid,                                                                ");
				query.append("    C.branchname,                                                              ");
				query.append("    C.address1,                                                                ");
				query.append("    cc.country,                                                                ");
				query.append("    C.mobile,                                                                  ");
				query.append("    B.businessname,                                                            ");
				query.append("    B.address1 AS agencyAddress1,                                              ");
				query.append("    c2.country AS AgencyCountry,                                               ");
				query.append("    B.mobile AS AgencyMobile,                                                  ");
				query.append("    B.uniqueidentifiertype AS AgencyUniqueIdenitierType,                       ");
				query.append("    B.uniqueidentifiervalue AS AgencyUniqueIdenitierValue,                     ");
				query.append("    B.emailid AS agencyEmailid,                                                ");
				query.append("    C.emailid AS branchEmailid,                                                ");
				query.append("    C.remark AS branchRemark                                                   ");
				query.append(" FROM                                                                          ");
				query.append("    groupagencyrecvcountrycurrency D                                           ");
				query.append(" JOIN                                                                          ");
				query.append("    agencymaster B ON B.agencyid = D.agencyid AND B.groupid = D.groupid        ");
				query.append(" JOIN                                                                          ");
				query.append("    country cc ON cc.countrycode = D.countrycode                               ");
				query.append(" JOIN                                                                          ");
				query.append("    agentrecvmode E ON D.agencyid = E.agencyid                                 ");
				query.append("        AND D.groupid = E.groupid                                              ");
				query.append("        AND D.countrycode = E.countrycode                                      ");
				query.append("        AND D.currencycode = E.currencycode                                    ");
				query.append("        AND E.isActive = 'Y'                               				     "); // new
				query.append(" JOIN                                                                          ");
				query.append("    country c2 ON B.countrycode = c2.countrycode                               ");
				query.append(" LEFT OUTER JOIN                                                               ");
				query.append("    branchmaster C ON C.isactive = 'Y'                                         ");
				query.append("        AND C.recordstatus = 'A'                                               ");
				query.append("        AND C.countrycode = cc.countrycode                                     ");
				query.append("        AND C.countrycode = ?                                                  ");
				query.append("        AND B.agencyid = C.agencyid                                            ");
				query.append(" WHERE                                                                         ");
				query.append("    B.isactive = 'Y'                                                           ");
				query.append("    AND D.isactive = 'Y'                                                       ");
				query.append("    AND B.groupid = ?                                                          ");
				query.append("    AND B.recordstatus = 'A'                                                   ");
				query.append("    AND cc.isactive = 'Y'                                                      ");
				query.append("    AND D.countrycode = ?                                               		 ");
				query.append("    AND D.countrycode + '-' + D.currencycode = ?                    		     ");
				query.append("    AND B.remittype IN ('RECV-RECEIVER', 'BOTH')                               ");
				query.append("    AND E.receivemodecode = ?                                                  ");
				query.append("    AND c2.isactive = 'Y'                                                      ");
				
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				
				params.add((String) reqData.get(0));
				paramTypes.add(0);
	
				params.add((String) reqData.get(5));
				paramTypes.add(0);
	
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				
				if(!"".equals((String) reqData.get(7))) 
				{
					query.append("	 AND	E.countryCode+'-'+E.currencyCode = ?   		");
					
					params.add((String) reqData.get(7));
					paramTypes.add(0);
				}
						
				
				if(!"".equals((String) reqData.get(9)))
				{
					query.append("	 AND	B.STATE = ?                  		");
	
					params.add((String) reqData.get(9));
					paramTypes.add(0);
				}
	
				if(!"".equals((String) reqData.get(10)))
				{
					query.append("	 AND    B.CITY = ?					        ");
	
					params.add((String) reqData.get(10));
					paramTypes.add(0);
				}
	
		/*		query.append("	 AND 	B.AGENCYID = C.AGENCYID	         	");
				query.append("	 AND 	c.COUNTRYCODE = ?	         	");	
				
				params.add((String)reqData.get(5));
				paramTypes.add(0);													
	
				query.append("	 AND    D.AGENCYID = E.AGENCYID         ");
				query.append("	 AND    D.groupid = E.groupid         ");
				query.append("	 AND    D.countryCode = E.countryCode         ");
				query.append("	 AND    D.currencyCode = E.currencyCode         ");
				query.append("	 AND    B.REMITTYPE IN ('RECV-RECEIVER','BOTH')		       ");
				query.append("	 AND    E.receiveModeCode = ?	       ");
				
				params.add((String) reqData.get(8));
				paramTypes.add(0);
	
				if(!"".equals((String) reqData.get(7))) //recv country currency
				{
					query.append("	 AND	E.countryCode+'-'+E.currencyCode = ?   		");
					
					params.add((String) reqData.get(7));
					paramTypes.add(0);
				}
	
				query.append("	 AND c2.isActive = 'Y'	       					");
				query.append("	 AND B.COUNTRYCODE = c2.countryCode		       	");			*/
				
				if("ALN".equalsIgnoreCase((String) reqData.get(0)) && reqData.size() > 13) {	//this will be added from exchangeRateMd and it will pick partner those are having Rate and Fee
					if("ExRateMdAPI".equalsIgnoreCase((String) reqData.get(13))) {
						Logger.log("12133 in for ExRateMdAPI ", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) reqData.get(0));
					query.append(" AND exists ( Select top 1 e.groupid 																				");
					query.append(" 		From groupCurrencyRate e, agentCurrencyRate f, branchCurrencyRate g                                         ");
					query.append(" 		, GroupFeeBreakUp h, agentFeeBreakUp i, branchFeeBreakUp j                                                  ");
					query.append(" 		where e.recvCountryCode = ? AND e.recvcurrencyCode = ? AND e.SLABID = f.SLABID AND e.SLABID = g.SLABID      ");
					query.append(" 		and e.sendCountryCode = ? and e.sendCurrencyCode = ? AND f.SLABID = g.SLABID AND f.agencyId = g.agencyId    ");
					query.append(" 		and f.PROCESSINGPARTNER=g.PROCESSINGPARTNER and f.RECVMODE=g.RECVMODE and f.groupid =g.groupid              ");
					query.append(" 		and f.groupid = B.groupid and g.ISACTIVE='Y' and h.sendCountryCode = ? and h.sendCurrencyCode = ?           ");
					query.append(" 		and f.RECVMODE=h.receiveModeCode and f.RECVMODE=i.receiveModeCode and g.BRANCHID=j.BRANCHID                 ");
					query.append(" 		and B.groupid =j.groupid and f.RECVMODE=j.receiveModeCode AND e.RECVMODE = f.RECVMODE                       ");
					query.append(" 		AND e.RECVMODE = g.RECVMODE AND e.PROCESSINGPARTNER = f.PROCESSINGPARTNER                                   ");
					query.append(" 		AND e.PROCESSINGPARTNER = g.PROCESSINGPARTNER                                                               ");
					query.append(" 		AND h.recvCountryCode = ? AND h.recvcurrencyCode = ? AND h.feeId = i.SLABID AND i.SLABID = j.SLABID         ");
					query.append(" 		AND i.agencyId = j.agencyId AND i.recordStatus='A' AND f.recordStatus='A'                                   ");
					query.append(" 		AND f.isActive = 'Y' AND e.isActive = 'Y'                                                                   ");
					//query.append(" 		AND c.isActive = 'Y' AND h.isActive = 'Y' AND i.isActive = 'Y'                                              ");
					query.append(" 		AND h.isActive = 'Y' AND i.isActive = 'Y'                                              						");
					query.append(" 		AND f.agencyid= ? AND i.agencyid= ? AND e.roleId= ?                                                         ");
					query.append(" 		AND cast (D.AGENCYID as varchar) = e.PROCESSINGPARTNER)                                                     ");
					
					params.add((String) reqData.get(5));paramTypes.add(0); 	//recvCountryCode
					params.add((String) reqData.get(15));paramTypes.add(0); //recvcurrencyCode
					params.add((String) reqData.get(14));paramTypes.add(0); //sendCountryCode
					params.add((String) reqData.get(6));paramTypes.add(0); 	//sendCurrencyCode
					params.add((String) reqData.get(14));paramTypes.add(0); //sendCountryCode
					params.add((String) reqData.get(6));paramTypes.add(0);  //sendCurrencyCode
					params.add((String) reqData.get(5));paramTypes.add(0); 	//recvCountryCode
					params.add((String) reqData.get(15));paramTypes.add(0); //recvcurrencyCode
					params.add((String) reqData.get(2));paramTypes.add(0); //agencyid
					params.add((String) reqData.get(2));paramTypes.add(0); //agencyid
					params.add((String) reqData.get(16));paramTypes.add(0); //roleId
					
					}
				}
			}
			else {
				Logger.log("121369in 1st if's else. ", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) reqData.get(0));
				query.append("	  SELECT									");
				query.append("	        distinct                        ");
				query.append("	        B.AGENCYNAME,                       ");
				query.append("			B.AGENCYID     ,                    ");
				query.append("			B.ISANYWHEREPAYOUT   ,              ");
				query.append(" '','','','','' ");
				query.append("			,B.businessName		            ");
				query.append("			,B.ADDRESS1 as 'agencyAddress1'		            			");	//9
				query.append("			,c2.country as 'AgencyCountry'		            			");	//10
				query.append("			,B.MOBILE as 'AgencyMobile'		            				");	//11
				query.append("			,B.UNIQUEIDENTIFIERTYPE as 'AgencyUniqueIdenitierType'		");	//12
				query.append("			,B.UNIQUEIDENTIFIERVALUE as 'AgencyUniqueIdenitierValue'	");	//13
				query.append("			,B.emailid as 'agencyEmailid'								");	//14
				query.append(" , '' ");	//15
				query.append(" , '' ");	//16
				query.append("	 FROM                                       ");		
	
				query.append("	        GroupAgencyRecvCountryCurrency D,");
				query.append(" AGENCYMASTER B								");
				//query.append("	,BRANCHMASTER C              			");
				//query.append("	,	Country cc								");
				query.append("	        ,AgentRecvMode E	");
				query.append("	        , Country c2		");
				query.append("	 WHERE                                      ");
				query.append("			B.ISACTIVE = 'Y' AND D.ISACTIVE='Y' AND E.isActive = 'Y'     "); // new
	
				query.append("	 AND    B.groupid = ? ");
				query.append("	 AND	B.RECORDSTATUS = 'A'                ");
				//query.append("	 AND	C.ISACTIVE = 'Y'                ");
				//query.append("	 AND	C.RECORDSTATUS = 'A'                ");
				//query.append("	 AND 	cc.isActive = 'Y'         			");
				//query.append("	 AND 	c.COUNTRYCODE = cc.countryCode        ");
				query.append("	 AND    B.AGENCYID = D.AGENCYID         ");
				query.append("	 AND    B.groupid = D.groupid         ");
				//query.append("	 AND    D.COUNTRYCODE = ?                	");
				query.append("	 AND	D.countryCode+'-'+D.currencyCode = ?   		");
	
				params.add((String) reqData.get(0));
				paramTypes.add(0);
	
				//params.add((String) reqData.get(5));
				//paramTypes.add(0);
	
				params.add((String) reqData.get(7));
				paramTypes.add(0);
	
				/*if(!"".equals((String) reqData.get(9)))
				{
					query.append("	 AND	B.STATE = ?                  		");
	
					params.add((String) reqData.get(9));
					paramTypes.add(0);
				}
	
				if(!"".equals((String) reqData.get(10)))
				{
					query.append("	 AND    B.CITY = ?					        ");
	
					params.add((String) reqData.get(10));
					paramTypes.add(0);
				}
	
				//query.append("	 AND 	B.AGENCYID = C.AGENCYID	         	");
				//query.append("	 AND 	c.COUNTRYCODE = ?	         	");	
				
				params.add((String)reqData.get(5));
				paramTypes.add(0);*/
	
				query.append("	 AND    D.AGENCYID = E.AGENCYID         ");
				query.append("	 AND    D.groupid = E.groupid         ");
				query.append("	 AND    D.countryCode = E.countryCode         ");
				query.append("	 AND    D.currencyCode = E.currencyCode         ");
				query.append("	 AND    B.REMITTYPE IN ('RECV-RECEIVER','BOTH')		       ");
				query.append("	 AND    E.receiveModeCode = ?	       ");
				
				params.add((String) reqData.get(8));
				paramTypes.add(0);
	
				if(!"".equals((String) reqData.get(7))) //recv country currency
				{
					query.append("	 AND	E.countryCode+'-'+E.currencyCode = ?   		");
					
					params.add((String) reqData.get(7));
					paramTypes.add(0);
				}
	
				query.append("	 AND c2.isActive = 'Y'	       					");
				query.append("	 AND B.COUNTRYCODE = c2.countryCode		       	");			
				
				if("ALN".equalsIgnoreCase((String) reqData.get(0)) && reqData.size() > 13) {	//this will be added from exchangeRateMd and it will pick partner those are having Rate and Fee
					if("ExRateMdAPI".equalsIgnoreCase((String) reqData.get(13))) {
						Logger.log("12261 in 1st if's else ExRateMdAPI. ", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) reqData.get(0));
					query.append(" AND exists ( Select top 1 e.groupid 																				");
					query.append(" 		From groupCurrencyRate e, agentCurrencyRate f, branchCurrencyRate g                                         ");
					query.append(" 		, GroupFeeBreakUp h, agentFeeBreakUp i, branchFeeBreakUp j                                                  ");
					query.append(" 		where e.recvCountryCode = ? AND e.recvcurrencyCode = ? AND e.SLABID = f.SLABID AND e.SLABID = g.SLABID      ");
					query.append(" 		and e.sendCountryCode = ? and e.sendCurrencyCode = ? AND f.SLABID = g.SLABID AND f.agencyId = g.agencyId    ");
					query.append(" 		and f.PROCESSINGPARTNER=g.PROCESSINGPARTNER and f.RECVMODE=g.RECVMODE and f.groupid =g.groupid              ");
					query.append(" 		and f.groupid = B.groupid and g.ISACTIVE='Y' and h.sendCountryCode = ? and h.sendCurrencyCode = ?           ");
					query.append(" 		and f.RECVMODE=h.receiveModeCode and f.RECVMODE=i.receiveModeCode and g.BRANCHID=j.BRANCHID                 ");
					query.append(" 		and B.groupid =j.groupid and f.RECVMODE=j.receiveModeCode AND e.RECVMODE = f.RECVMODE                       ");
					query.append(" 		AND e.RECVMODE = g.RECVMODE AND e.PROCESSINGPARTNER = f.PROCESSINGPARTNER                                   ");
					query.append(" 		AND e.PROCESSINGPARTNER = g.PROCESSINGPARTNER                                                               ");
					query.append(" 		AND h.recvCountryCode = ? AND h.recvcurrencyCode = ? AND h.feeId = i.SLABID AND i.SLABID = j.SLABID         ");
					query.append(" 		AND i.agencyId = j.agencyId AND i.recordStatus='A' AND f.recordStatus='A'                                   ");
					query.append(" 		AND f.isActive = 'Y' AND e.isActive = 'Y'                                                                   ");
					//query.append(" 		AND c.isActive = 'Y' AND h.isActive = 'Y' AND i.isActive = 'Y'                                              ");
					query.append(" 		AND h.isActive = 'Y' AND i.isActive = 'Y'                                              						");
					query.append(" 		AND f.agencyid= ? AND i.agencyid= ? AND e.roleId= ?                                                         ");
					query.append(" 		AND cast (D.AGENCYID as varchar) = e.PROCESSINGPARTNER)                                                     ");
					
					params.add((String) reqData.get(5));paramTypes.add(0); 	//recvCountryCode
					params.add((String) reqData.get(15));paramTypes.add(0); //recvcurrencyCode
					params.add((String) reqData.get(14));paramTypes.add(0); //sendCountryCode
					params.add((String) reqData.get(6));paramTypes.add(0); 	//sendCurrencyCode
					params.add((String) reqData.get(14));paramTypes.add(0); //sendCountryCode
					params.add((String) reqData.get(6));paramTypes.add(0);  //sendCurrencyCode
					params.add((String) reqData.get(5));paramTypes.add(0); 	//recvCountryCode
					params.add((String) reqData.get(15));paramTypes.add(0); //recvcurrencyCode
					params.add((String) reqData.get(2));paramTypes.add(0); //agencyid
					params.add((String) reqData.get(2));paramTypes.add(0); //agencyid
					params.add((String) reqData.get(16));paramTypes.add(0); //roleId
					
					}
				}
			}
		}
		else
		{
			/// ELSE STARTS HERE //
			query.append("	  SELECT									");
			query.append("	        B.AGENCYNAME,                       ");
			query.append("			B.AGENCYID     ,                    ");
			query.append("			B.ISANYWHEREPAYOUT   ,              ");
			query.append("			C.BRANCHID   ,                      ");
			query.append("			C.BRANCHNAME                     	");
			query.append("			, c.ADDRESS1                 		");
			query.append("			, cc.country                 		");
			query.append("			, c.MOBILE                 			");
			query.append("			,B.businessName		            ");		
			query.append("			,B.ADDRESS1 as 'agencyAddress1'		            			");	//9
			query.append("			,c2.country as 'AgencyCountry'		            			");	//10
			query.append("			,B.MOBILE as 'AgencyMobile'		            				");	//11
			query.append("			,B.UNIQUEIDENTIFIERTYPE as 'AgencyUniqueIdenitierType'		");	//12
			query.append("			,B.UNIQUEIDENTIFIERVALUE as 'AgencyUniqueIdenitierValue'	");	//13
			query.append("			,B.emailid as 'agencyEmailid'								");	//14
			query.append("			, C.emailid   as 'branchEmailid'                      	 		"); //15
			query.append("			, C.REMARK   as 'branchRemark'                      	 		"); //16
			query.append("	 FROM                                       ");	
			query.append("	        GroupAgencyRecvCountryCurrency D,");
			query.append("	AGENCYMASTER B								");
			query.append("	,BRANCHMASTER C              			");
			query.append("	,	Country cc								");
			query.append("	        ,AgentRecvMode E	");
			query.append("	        , Country c2		");
			query.append("	 WHERE                                      ");
			query.append("			B.ISACTIVE = 'Y' AND D.ISACTIVE='Y' AND E.isActive = 'Y'     ");
			query.append("	 AND    B.groupid = ? ");
			query.append("	 AND	B.RECORDSTATUS = 'A'                ");
			query.append("	 AND	C.ISACTIVE = 'Y'                ");
			query.append("	 AND	C.RECORDSTATUS = 'A'                ");
			query.append("	 AND	E.RECORDSTATUS = 'A'                ");
			query.append("	 AND 	cc.isActive = 'Y'         			");
			query.append("	 AND 	c.COUNTRYCODE = cc.countryCode        ");
			query.append("	 AND    B.AGENCYID = D.AGENCYID         ");
			query.append("	 AND    B.groupid = D.groupid         ");
			//query.append("	 AND    D.COUNTRYCODE = ?                	");
			query.append("	 AND	D.countryCode+'-'+D.currencyCode = ?   		");
			

			params.add((String) reqData.get(0));
			paramTypes.add(0);

			/*params.add((String) reqData.get(5));
			paramTypes.add(0);*/

			params.add((String) reqData.get(7));
			paramTypes.add(0);

			if(!"".equals((String) reqData.get(9)))
			{
				query.append("	 AND	c.STATEcode = ?                  		");

				params.add((String) reqData.get(9));
				paramTypes.add(0);
			}

			if(!"".equals((String) reqData.get(10)))
			{
				query.append("	 AND    c.CITY = ?					        ");

				params.add((String) reqData.get(10));
				paramTypes.add(0);
			}

			query.append("	 AND 	B.AGENCYID = C.AGENCYID	         	");

			if(!"".equals((String) reqData.get(11)) && !"NA".equals((String) reqData.get(11)))
			{
				query.append("	 AND 	B.AGENCYID = ?	         	");	

				params.add((String)reqData.get(11));
				paramTypes.add(0);
			}

			query.append("	 AND 	c.COUNTRYCODE = ?	         	");	

			params.add((String)reqData.get(5));
			paramTypes.add(0);

			query.append("	 AND    D.AGENCYID = E.AGENCYID         ");
			query.append("	 AND    D.groupid = E.groupid         ");
			query.append("	 AND    D.countryCode = E.countryCode         ");
			query.append("	 AND    D.currencyCode = E.currencyCode         ");
			query.append("	 AND    B.REMITTYPE IN ('RECV-RECEIVER','BOTH')		       ");
			query.append("	 AND    E.receiveModeCode = ?	       ");
			
			params.add((String) reqData.get(8));
			paramTypes.add(0);

			if(!"".equals((String) reqData.get(7))) //recv country currency
			{
				query.append("	 AND	E.countryCode+'-'+E.currencyCode = ?   		");
				
				params.add((String) reqData.get(7));
				paramTypes.add(0);
			}

			query.append("	 AND c2.isActive = 'Y'	       					");
			query.append("	 AND B.COUNTRYCODE = c2.countryCode		       	");
			
			
			/// ELSE eNDS HERE //
		}

		
		
		Logger.log("In getAgencyLocatorInfo(): query :"+query.toString()+" :: params :"+params+" paramTypes :"+paramTypes, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, ((String) reqData.get(0)));
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getAgencyLocatorInfo(): ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public int updateInvoiceTxtStatus(ArrayList txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE bzInvoiceDetails SET	");			
			updQry.append("		rgtn = ?,				");
			updQry.append("		statusFlag = 'S'		");
			updQry.append("	WHERE						");
			updQry.append("		groupId 	= ?			");
			updQry.append("	AND invId		= ?			");
			
			params.add((String)txnData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)txnData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //invId
			paramTypes.add(0);			
			
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateInvoiceTxtStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}	
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateInvoiceTxtStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList checkComplianceTxnFromRGTN(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		 
		query.append(" SELECT 						");
		query.append("		iscomplianceApp,		");
		query.append("		complianceRuleApplied,	");
		query.append("		PROCESSINGPARTNER		");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("	sendGroupId		= ?			");
		query.append("	AND 	rgtn=	?			");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkComplianceTxnFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getInvoiceReviewDetail(ArrayList usrInvoiceData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT								");
		query.append("		b.invoiceNumber,				");//0		
		query.append("		b.sendCurrencyCode,				");//1		
		query.append("		b.recvCurrencyCode,				");//2
		query.append("		b.sendAmount,					");//3
		query.append("		b.fircPurpose,					");//4
		query.append("		b.description					");//5
		query.append("	FROM 								");
		query.append("		userMaster a,					");
		query.append("		bzInvoiceDetails b,				");
		query.append("		CompanyInfo c					");
		query.append("	WHERE 								");
		query.append("		a.groupId = b.GroupId 			");
		query.append("	AND	a.GroupId = c.groupId			");
		query.append("	AND	b.GroupId = c.groupId			");
		query.append("	AND	a.userId = b.userId				");
		query.append("	AND	b.userId = c.userId				");
		query.append("	AND	b.companyId = c.companyId		");
		query.append("	AND	b.groupId		= ?				");
		query.append("	AND	b.userId		= ?				");
		query.append("	AND	b.invId			= ?				");
		query.append("	AND	a.isActive	= 'Y'				");

		params.add((String)usrInvoiceData.get(0));
		paramTypes.add(0);
		params.add((String)usrInvoiceData.get(1));
		paramTypes.add(0);
		params.add((String)usrInvoiceData.get(2));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)usrInvoiceData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getInvoiceReviewDetail", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)usrInvoiceData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getTransactionType(String groupId, String agencyId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
						
			selectQry.append(" SELECT 								");
			selectQry.append("		transactionType              	");//0
			selectQry.append("		from						    ");		
			selectQry.append("		AgentTransactionType 			");
			selectQry.append("		where					        ");	//where 
			selectQry.append("		groupId		 = ?			   	");
			selectQry.append(" AND	isActive='Y'			     	");
			selectQry.append(" AND	recordStatus='A'			   	");
			selectQry.append(" AND	agencyid =?				   	");
 				
			params.add(groupId); 
			paramTypes.add(0);
			params.add(agencyId); 
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTransactionType() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionType() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getCompanyRecvReviewDetail(ArrayList usrData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT							");
		query.append("		b.firstName,				");//0		
		query.append("		b.lastName,					");//1		
		query.append("		b.nickName,					");//2
		query.append("		b.address1,					");//3
		query.append("		b.state,					");//4
		query.append("		b.city,						");//5
		query.append("		b.pinCode,					");//6
		query.append("		b.bankName,					");//7
		query.append("		b.accNumber,				");//8
		query.append("		b.micr						");//9
		query.append("	FROM 							");
		query.append("		userMaster a,				");
		query.append("		receiver b					");		
		query.append("	WHERE 							");
		query.append("		a.groupId = b.GroupId 		");
		query.append("	AND	a.userId = b.userId			");
		query.append("	AND	b.groupId		= ?			");
		query.append("	AND	b.userId		= ?			");
		query.append("	AND	a.isActive	= 'Y'			");

		params.add((String)usrData.get(0));
		paramTypes.add(0);
		params.add((String)usrData.get(1));
		paramTypes.add(0);		
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)usrData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getCompanyRecvReviewDetail", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)usrData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
		RGUtil.decryptRowData(result, 0 ,1, 3, 8);

		return result;
	}
	
	public String calculateAmountforRoundUp(double roundUpCap, String sendAmount, ArrayList denm)
	{
		double decimalPart = 0.0;
		boolean isDenominationAvl = false;
		String finalAmount = "";
		String [] denominations = null;

		Logger.log("In calculateAmountforRoundUp roundUpCap :"+roundUpCap+" :: sendAmount :"+sendAmount, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
		
		//Convert amount to bigdecimal
		BigDecimal bd1 = new BigDecimal(sendAmount);
		BigDecimal bd4 = null;

		Logger.log("in calculateAmountforRoundUp denominations :"+denominations, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);

		try
		{
			Logger.log("in calculateAmountforRoundUp denm.size() :"+denm.size(), "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);

			for(int i=0; i<denm.size(); i++)
			{
				denominations	= (String [])denm.get(i);	
				
				if((bd1.setScale(1, RoundingMode.UP)).doubleValue() % Double.parseDouble(denominations[0]) == 0)
				{
					isDenominationAvl = true;
					break;
				}
			}

			Logger.log("isDenominationAvl : "+isDenominationAvl, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
			
			if(isDenominationAvl)
			{
				Logger.log("In if true of isDenominationAvl : ", "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);

				double amntDiff = bd1.setScale(1, RoundingMode.UP).doubleValue() - bd1.doubleValue();

				Logger.log("In if amntDiff : "+amntDiff, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
				
				if(amntDiff < roundUpCap)
					finalAmount = (bd1.setScale(1, RoundingMode.UP).toString()) ;
			}

			Logger.log("outside if finalAmount : "+finalAmount, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
			
			if(!isDenominationAvl)
			{
				decimalPart = Double.parseDouble(bd1.toString().substring(bd1.toString().indexOf(".")));

				Logger.log("decimalPart : "+decimalPart, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
				
				for(int i=0; i<denm.size(); i++)
				{
					denominations	= (String [])denm.get(i);
					
					if(Double.parseDouble(denominations[0]) - decimalPart  > 0 && Double.parseDouble(denominations[0]) - decimalPart < roundUpCap)
					{
						bd4 = bd1.add(new BigDecimal(Double.parseDouble(denominations[0]) - decimalPart));
						
						if( bd4.doubleValue() % Double.parseDouble(denominations[0]) == 0)
						{
							finalAmount = (bd4.doubleValue())+"" ;
							break;
						}
						else if( bd4.doubleValue() % Double.parseDouble(denominations[0]) != 0)
						{
							bd4 = bd4.setScale(1, RoundingMode.UP);
							finalAmount = bd4.toString();
							break;
						}				
					}
					
				}//for loop ends
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in calculateAmountforRoundUp e :"+e, "TransactionQueries.jsp", "TransactionQueries", e, Logger.CRITICAL);
		}

		//if(finalAmount == null || finalAmount.equals(""))
		//	finalAmount = "Denomination not available!!";
		
		return finalAmount;		
	}

	public ArrayList getCurrencyDenomination(String countryCode, String currencyCode, String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		denomination				");
		query.append("		FROM CurDenomination		");
		query.append("		WHERE countryCode=?			");
		query.append("		AND currencycode=?			");
		query.append("		AND isActive='Y'			");
		query.append("		ORDER BY denomination ASC	");

		params.add(countryCode);
		paramTypes.add(0);

		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrencyDenomination", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;			
		}
		return result;
	}
	
	public ArrayList getGroupCountryRoundingOption(String countryCode, String currencyCode, String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT 						");
		query.append("	sendAmtRoundingOption,		");
		query.append("	sendAmtRoundingCap,			");
		query.append("	recvAmtRoundingOption,		");
		query.append("	recvAmtRoundingCap			");
		query.append(" FROM GroupCountryRoundingOption 	");
		query.append(" WHERE groupId = ? 			");
		query.append(" AND countryCode = ?			");
		query.append(" AND currencyCode = ?			");
		query.append(" AND ISACTIVE='Y'	order by CREATEDDATE desc			");
		
		params.add(groupId);
		paramTypes.add(0);

		params.add(countryCode);
		paramTypes.add(0);

		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryRoundingOption", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;			
		}
		return result;
	}
	
	public String calculateAmountforRoundDown(double roundDownCap, String sendAmount, ArrayList denm)
	{
		boolean isDenominationAvl = false;
		String finalAmount = "";
		String [] denominations = null;
		
		//Convert amount to bigdecimal
		BigDecimal bd1 = new BigDecimal(sendAmount);
		BigDecimal bd3 = bd1.subtract(new BigDecimal(roundDownCap));

		try
		{		
			for(int i=0; i<denm.size(); i++)
			{
				denominations	= (String [])denm.get(i);

				if((bd1.setScale(2, RoundingMode.DOWN)).doubleValue() % Double.parseDouble(denominations[0]) == 0)
				{
					isDenominationAvl = true;
					break;
				}
			}
			
			double amntDiff = bd1.doubleValue() - bd1.setScale(0, RoundingMode.DOWN).doubleValue();
			
			if(isDenominationAvl)
			{				
				if(amntDiff < roundDownCap)
					finalAmount = (bd1.setScale(0, RoundingMode.DOWN).toString()) ;
				else
					isDenominationAvl = false;
			}
			
			if(!isDenominationAvl)
			{		
				for(int i=0; i<denm.size(); i++)
				{
					denominations	= (String [])denm.get(i);

					if(amntDiff % Double.parseDouble(denominations[0]) != 0 && amntDiff % Double.parseDouble(denominations[0]) < roundDownCap)
					{
						finalAmount = (bd1.doubleValue() - (amntDiff % Double.parseDouble(denominations[0])))+"";
						break;
					}
				}
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in calculateAmountforRoundDown", "TransactionQueries.jsp", "TransactionQueries", e, Logger.CRITICAL);
		}
		
		//if(finalAmount == null || finalAmount.equals(""))
		//	finalAmount = "Denomination not available!!";

		return finalAmount;		
	}

	public String getSendAmountWithRoundingOption_Denomination(ArrayList alData) {
		// TODO Auto-generated method stub
		ArrayList alDenomLst = new ArrayList();
		ArrayList alRoundOpt = new ArrayList();
		String finalAmount ="";
		String sendAmount = "" , roundOption = "", roundCap = "";
		
		try
		{	
			try
			{
				alDenomLst = getCurrencyDenomination((String)alData.get(1),(String)alData.get(2),(String)alData.get(0));//country,currency,groupid
			}
			catch(Exception e)
			{
				Logger.log("Error while getting getCurrencyDenomination() ", "TransactionQueries.jsp", "TransactionQueries", e, Logger.CRITICAL);
			}
			
			if(alDenomLst != null && alDenomLst.size() > 0)
			{		
				try
				{
					alRoundOpt = getGroupCountryRoundingOption((String)alData.get(1),(String)alData.get(2),(String)alData.get(0));//country,currency,groupid
				}
				catch(Exception e)
				{
					Logger.log("Error while getting getCurrencyDenomination() ", "TransactionQueries.jsp", "TransactionQueries", e, Logger.CRITICAL);
				}
				
				if(alRoundOpt != null && alRoundOpt.size()>0)
				{
					String tmp[] = (String[])alRoundOpt.get(0);
					roundOption = (tmp[0] != null &&  tmp[0].equals("0")) ? "UP" : "DOWN";
					roundCap = tmp[1];
					
					sendAmount =alData.get(3) == null ? "0.00" : (String)alData.get(3);
					
					Logger.log("roundOption : "+roundOption+" roundCap : "+roundCap+" :: sendAmount :"+sendAmount, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
				
					if(roundOption.equals("UP"))
						finalAmount = calculateAmountforRoundUp(Double.parseDouble(roundCap), sendAmount, alDenomLst);
					else if(roundOption.equals("DOWN"))
						finalAmount = calculateAmountforRoundDown(Double.parseDouble(roundCap), sendAmount, alDenomLst);
						
					Logger.log("finalAmount : "+finalAmount, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
				}
				else
				{
					finalAmount = "";
					Logger.log("Rounding option not found!!", "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
				}			
			}
			else
			{
				finalAmount = "";
				Logger.log("Currency Denomination not found!! alData :"+alData, "TransactionQueries.jsp", "TransactionQueries", null, Logger.INFO);
			}
		}
		catch(Exception e)
		{
			Logger.log("In getSendAmountWithRoundingOption_Denomination() Error while calculating amount for alData :"+alData, "TransactionQueries.jsp", "TransactionQueries", e, Logger.CRITICAL);
		}
		
		return finalAmount;
	}
	
	public ArrayList getNonKYCUserTxnSumAmount(ArrayList senderData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT										");
			selectQry.append("		ISNULL(SUM(a.convSendAmount),0),		"); //0
			selectQry.append("		ISNULL(count(a.rgtn), 0),				"); //1
			selectQry.append("		(select c.amount from NonKycTxnAmount c where  c.groupId = ? and c.sendCountryCode = ? and c.isActive = 'Y') 'limitAmount',");//2
			selectQry.append("		(select c.nooftxn from NonKycTxnAmount c where  c.groupId = ? and c.sendCountryCode = ?  and c.isActive = 'Y') 'limitTxn'  ");//3
			selectQry.append("  FROM							");
			selectQry.append("		Transactions a, TransactionStatusDetails b	");
			selectQry.append("  WHERE							");
			selectQry.append("      a.sendUserId	= ?			");
			selectQry.append("  AND a.sendGroupId 	= ?			");
			selectQry.append("  AND a.rgtn = b.rgtn				");
			selectQry.append("  AND b.statusCode NOT IN (301)	");

			params.add((String) senderData.get(0));//groupId
			paramTypes.add(0);
			params.add((String) senderData.get(1));//sendCountryCode
			paramTypes.add(0);
			params.add((String) senderData.get(0));//groupId
			paramTypes.add(0);
			params.add((String) senderData.get(1));//sendCountryCode
			paramTypes.add(0);
			params.add((String) senderData.get(2));//sendUserId
			paramTypes.add(0);
			params.add((String) senderData.get(0));//groupId
			paramTypes.add(0);

			result = repository.getRepositoryItems(selectQry, params, paramTypes, (String) senderData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNonKYCUserTxnSumAmount", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) senderData.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public int checkDuplicateTxnRecvExists(ArrayList reqData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;
		StringBuffer query			= new StringBuffer();

		query.append(" SELECT rgtn from TxnCipDtls aa 		");
		query.append(" 		WHERE rgtn IN (					");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))		
			query.append(" SELECT a.rgtn					");
		else
			query.append(" SELECT TOP 1 a.rgtn				");
		query.append(" FROM									");
		query.append("	 	Transactions a,					");
		query.append("	 	TransactionStatusDetails b		");
		query.append(" WHERE								");
		query.append("	   	a.sendGroupId		= ?			");
		query.append(" AND 	a.sendLoginId		= ? 		");
		query.append(" AND 	a.sendUserId		= ? 		");
		query.append(" AND	a.recvNickName		= ?  		");
		query.append(" AND 	a.sendAmount		= ?  		");
		query.append(" AND 	a.recvAccNumber		= ?  		");
		query.append(" AND 	a.purposeDesc		= ?  		");
		query.append(" AND 	b.recordStatus		= 'A'		");
		query.append(" AND 	a.rgtn	= b.rgtn				");
		query.append(" AND 	a.bookingDate between ? and ?	");
		query.append(" AND 	b.statusCode NOT IN('301','203')");
		query.append(" AND aa.accountNo			= ?  		");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
			query.append(" ORDER BY a.bookingDate DESC FETCH FIRST 1 rows only	)			");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
			query.append(" ORDER BY a.bookingDate DESC  LIMIT 1	)							");
		else	
			query.append(" ORDER BY a.bookingDate DESC)			");
		
		params.add((String) reqData.get(0));
		paramTypes.add(0);
		params.add((String) reqData.get(1));
		paramTypes.add(0);
		params.add((String) reqData.get(1));
		paramTypes.add(0);
		params.add((String) reqData.get(2));
		paramTypes.add(0);
		params.add((String) reqData.get(3));
		paramTypes.add(0);
		params.add((String) reqData.get(6));
		paramTypes.add(0);
		params.add((String) reqData.get(7));
		paramTypes.add(0);
		params.add((String) reqData.get(4));
		paramTypes.add(0);
		params.add((String) reqData.get(5));
		paramTypes.add(0);
		params.add((String) reqData.get(8));
		paramTypes.add(0);
		
		try 
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
			
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getPaymentModeList1", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) reqData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getUserPendingInvoiceList(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT								");
		query.append("		b.invId,						");//0
		query.append("		b.invoiceNumber					");//1
		query.append("	FROM 								");
		query.append("		userMaster a,					");
		query.append("		bzInvoiceDetails b,				");
		query.append("		CompanyInfo c					");
		query.append("	WHERE 								");
		query.append("		a.groupId = b.GroupId 			");
		query.append("	AND	a.GroupId = c.groupId			");
		query.append("	AND	b.GroupId = c.groupId			");
		query.append("	AND	a.userId = b.userId				");
		query.append("	AND	b.userId = c.userId				");
		query.append("	AND	b.companyId = c.companyId		");
		query.append("	AND	b.groupId		= ?				");
		query.append("	AND	b.userId		= ?				");		
		query.append("	AND	a.isActive	= 'Y'				");
		query.append("	AND	b.statusFlag	= 'P'			");
		query.append("	AND	b.rgtn	IS NULL					");

		params.add(groupId);
		paramTypes.add(0);
		
		params.add(userId);
		paramTypes.add(0);
		
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getUserPendingInvoiceList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getUserPendingInvoiceData(ArrayList invData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT							");
		query.append("		invoiceNumber,				");//0
		query.append("		sendCountryCode,			");//1
		query.append("		recvCountryCode,			");//2		
		query.append("		sendModeCode,				");//3
		query.append("		programCode,				");//4
		query.append("		sendAmount,					");//5
		query.append("		fircPurpose,				");//6
		query.append("		description,				");//7
		query.append("		sendCurrencyCode,			");//8
		query.append("		recvCurrencyCode			");//9
		query.append("	FROM 							");
		query.append("		bzInvoiceDetails 			");
		query.append("	WHERE 							");
		query.append("		groupId		= ?				");
		query.append("	AND	userId		= ?				");	
		query.append("	AND	invId		= ?				");
		
		params.add((String) invData.get(0));
		paramTypes.add(0);
		
		params.add((String) invData.get(1));
		paramTypes.add(0);
		
		params.add((String) invData.get(2));
		paramTypes.add(0);
		
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String) invData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getUserPendingInvoiceData", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) invData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}

	public ArrayList getDealData(ArrayList isDealData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList 	 result             = new ArrayList();	

		query.append(" SELECT 						");
		query.append("		a.groupId,	   			");//0
		query.append("		a.userId,				");//1
		query.append("		a.loginId,				");//2
		query.append("		a.requestType,	   		");//3
		query.append("		a.responseID,			");//4
		query.append("		a.success,				");//5
		query.append("		a.message				");//6
		query.append("	FROM 						");
		query.append("		TxnRationalFxDtls a		");
		query.append("	WHERE 						");
		query.append("	    a.groupId 	  = ?		");
		query.append("	AND a.userId 	  = ?		");
		query.append("	AND a.rgtn	 	  = ?		");
		query.append("	AND a.success 	  = 'true'	");
		query.append("	AND a.requestType = 'ClientDeal' ");
		
		params.add((String)isDealData.get(0));
		paramTypes.add(0);
		params.add((String)isDealData.get(1));
		paramTypes.add(0);
		params.add((String)isDealData.get(2));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)isDealData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDealData", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) isDealData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}
	
	public ArrayList getDealDetails(String countrycode,String currencycode,String dealmode,String dealtype,String procPartner,String groupId, String agencyId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
						
			selectQry.append(" select									");
			selectQry.append("	a.groupId            	,		  		");//0
			selectQry.append("	a.agencyId           	,		    	");	//1	
			selectQry.append("	a.bankId             	,		 		");//2
			selectQry.append("	a.bankCode           	,		    	");	//3 
			selectQry.append("	a.dealType           	,		   		");//4
			selectQry.append(" a.countryCode        	,		  		");//5
			selectQry.append(" a.currencyCode       	,		   		");//6
			selectQry.append(" a.dealMode           	,				");//7
			selectQry.append(" a.dealValue          	,				");//8
			selectQry.append(" a.dealDateFrom       	,				");//9
			selectQry.append(" a.dealTimeFrom       	,				");//10
			selectQry.append(" a.dealRefNo          	,				");//11
			selectQry.append(" a.dealAmount         	,				");//12
			selectQry.append(" a.dealRate           	,				");//13
			selectQry.append(" a.dealRule           	,				");//14
			selectQry.append(" a.dealCalculatedAmnt 	,				");//15
			selectQry.append(" a.dealAllocatedType  	,				");//16
			selectQry.append(" a.dealAllocatedTo    	,				");//17
			selectQry.append(" a.recordStatus       	,				");//18
			selectQry.append(" a.ISACTIVE           	,				");//19
			selectQry.append(" a.CREATEDBY       	,					");//20
			selectQry.append(" a.sellingCurrencyCode   , 				");//21
			selectQry.append(" a.usd_rate    				,			");//22
			selectQry.append(" a.weightedAvgRate_SendCur    ,			");//23
			selectQry.append(" a.weightedAvgRate_RecvCur    ,			");//24
			selectQry.append(" a.amountUtilizationFlag   ,   			");//25
			selectQry.append(" a.currentBalance     					");//26
			selectQry.append(" from 									");
			selectQry.append(" GroupBankDealDetails a , GrpCntCurProcPartner b			");
			selectQry.append(" where 									");
			selectQry.append(" a.bankId = b.procPartner					");
 			selectQry.append(" and a.countrycode=?						");
			selectQry.append(" and  a.currencycode =?					");
			selectQry.append(" and a.dealmode=?							");
			selectQry.append(" and b.procPartner=?						");
			selectQry.append(" and  a.groupid=?							");
			selectQry.append(" and a.dealtype=?							");
			selectQry.append(" and a.recordstatus='A'						");
			selectQry.append(" and amountutilizationflag='P'			");
			selectQry.append(" and a.isactive='Y'							");
 			 

			if(!"".equals(agencyId))
			{
				selectQry.append(" and a.agencyid=?							");
			}
			 
			params.add(countrycode); //countrycode
			paramTypes.add(0);
			params.add(currencycode); // currencycode
			paramTypes.add(0);
			params.add(dealmode); // dealmode
			paramTypes.add(0);
			params.add(procPartner); //procPartner
			paramTypes.add(0);
			params.add(groupId); //groupid
			paramTypes.add(0);
			params.add(dealtype); //dealtype
			paramTypes.add(0);
			
			if(!"".equals(agencyId))
			{
				params.add(agencyId); //agencyid
				paramTypes.add(0);
				
			}
			
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getDealDetails() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,groupId);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getDealDetails() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	
	public ArrayList getAgencyBalanceDetails(ArrayList isAgencyBalData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			
			selectQry.append(" select									");
			selectQry.append("	a.groupId            	,		  		");//0
			selectQry.append("	a.agencyId           	,		    	");	//1
			selectQry.append(" a.countryCode        	,		  		");//2
			selectQry.append(" a.currencyCode       	,		   		");//3
			selectQry.append(" a.CLAIMTYPE 				,      			");//4
			selectQry.append(" a.branchId  				,     			");//5
			selectQry.append(" a.deductedFlag  			,     			");//6
			selectQry.append(" a.agentBalId 			,  				");//7
			selectQry.append(" a.CURRENTBALANCE  		,				");//8
			selectQry.append(" a.AVAILABLEBALANCE       ,  				");//9
			selectQry.append(" b.OVERDRAFTLIMIT          				");//10
			selectQry.append(" from 									");
			selectQry.append(" GROUPAGENTBALANCE a,AGENCYMASTER b		");
			selectQry.append(" where 									");
			selectQry.append(" a.GROUPID=b.GROUPID						");//
			selectQry.append(" and a.agencyId=b.agencyId				");//
			selectQry.append(" and a.GROUPID=?							");//0
			selectQry.append(" and a.agencyId=?							");//1
			
			if(!"ALN".equals((String)isAgencyBalData.get(0)))
				selectQry.append(" and a.countryCode=?						");//2
			
			selectQry.append(" and a.currencyCode=?						");//3
			
			if(!"ALN".equals((String)isAgencyBalData.get(0))) {
				if(!"".equals((String)isAgencyBalData.get(4)))
				{
					selectQry.append(" and a.claimtype=?					");//4
				}
				 
				if(!"".equals((String)isAgencyBalData.get(5)))
				{
					selectQry.append(" and a.branchId=?						");//5
				}
				if(!"".equals((String)isAgencyBalData.get(6)))
				{
					selectQry.append(" and a.deductedFlag=?					");//6
				}
			}
			
			
			params.add((String)isAgencyBalData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)isAgencyBalData.get(1));//agencyId
			paramTypes.add(0);
			
			if(!"ALN".equals((String)isAgencyBalData.get(0))) {
				params.add((String)isAgencyBalData.get(2));//countryCode
				paramTypes.add(0);
			}
			params.add((String)isAgencyBalData.get(3));//currencyCode
			paramTypes.add(0);
			
			if(!"ALN".equals((String)isAgencyBalData.get(0))) {
				if(!"".equals((String)isAgencyBalData.get(4)))
				{
					params.add((String)isAgencyBalData.get(4)); //claimtype
					paramTypes.add(0);
					
				}
				if(!"".equals((String)isAgencyBalData.get(5)))
				{
					params.add((String)isAgencyBalData.get(5)); //branchId
					paramTypes.add(0);
					
				}
				if(!"".equals((String)isAgencyBalData.get(6)))
				{
					params.add((String)isAgencyBalData.get(6)); //deductedFlag
					paramTypes.add(0);					
				}
			}
		
		try 
		{
			Logger.log("select :"+selectQry+"\n params"+params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO,(String)isAgencyBalData.get(0));
			result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)isAgencyBalData.get(0));
			Logger.log("result in getAgencyBalanceDetails() result:: "+result.size(), "TransactionQuery.java", "TransactionQuery", null, Logger.INFO,(String)isAgencyBalData.get(0));				
			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getAgencyBalanceDetails() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(String)isAgencyBalData.get(0));				
		}

	}
	catch(Throwable t)
	{
		Logger.log("Error in getAgencyBalanceDetails() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(String)isAgencyBalData.get(0));
		
	}
	finally
	{
		params 		= null;
		paramTypes 	= null;
		selectQry 	= null;
	}
	return result;
	}
	
	public ArrayList getAgencyDetails(ArrayList isAgencyBalData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append(" select									");
			selectQry.append("	a.groupId            	,		  		");//0
			selectQry.append("	a.agencyId           	,		    	");//1
			selectQry.append("  a.OVERDRAFTLIMIT        ,  				");//2
			selectQry.append("  a.lisServPrdId			,				");//3
			selectQry.append("  a.isAnywherePayout						");//4
			selectQry.append(" from 									");
			selectQry.append(" AGENCYMASTER a							");
			selectQry.append(" where 									");
			selectQry.append("  a.GROUPID=?								");//0
			selectQry.append(" and a.agencyId=?							");//1
			
			params.add((String)isAgencyBalData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)isAgencyBalData.get(1));//agencyId
			paramTypes.add(0);
		
		try 
		{
			Logger.log("select :"+selectQry+"\n params"+params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO,(String)isAgencyBalData.get(0));
			result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)isAgencyBalData.get(0));
			Logger.log("result in getAgencyDetails() result:: "+result.size(), "TransactionQuery.java", "TransactionQuery", null, Logger.INFO,(String)isAgencyBalData.get(0));				
			
		}
		catch (Throwable t) 
		{
			Logger.log("Error inside getAgencyDetails() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(String)isAgencyBalData.get(0));				
		}
	}
	catch(Throwable t)
	{
		Logger.log("Error in getAgencyDetails() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(String)isAgencyBalData.get(0));
	}
	finally
	{
		params 		= null;
		paramTypes 	= null;
		selectQry 	= null;
	}
		return result;
	}
	
	public ArrayList getAgencyPendingTxnDetails(ArrayList isAgencyBalData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append(" select									");
			selectQry.append("	 sum(b.limitSendAmount)     		  	");//0
			selectQry.append(" from 									");
			selectQry.append(" AGENCYMASTER a,Transactions b,			");
			selectQry.append(" TransactionStatusDetails c 		 		");
			selectQry.append("  where 									");
			selectQry.append("  a.groupId=b.sendGroupId					");
			selectQry.append("  and a.agencyId=b.agencyId				");
			selectQry.append("  and b.rgtn=c.rgtn						");
			selectQry.append("  and a.GROUPID=?							");//0
			selectQry.append("  and a.agencyId=?						");//1
			selectQry.append("  and c.statusCode in ('151','152','121','401','402','501','502')	");
			
			params.add((String)isAgencyBalData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)isAgencyBalData.get(1));//agencyId
			paramTypes.add(0);
		
		try 
		{
			Logger.log("select :"+selectQry+"\n params"+params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO,(String)isAgencyBalData.get(0));
			result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)isAgencyBalData.get(0));
			Logger.log("result in getAgencyPendingTxnDetails() result:: "+result.size(), "TransactionQuery.java", "TransactionQuery", null, Logger.INFO,(String)isAgencyBalData.get(0));				
			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getAgencyPendingTxnDetails() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(String)isAgencyBalData.get(0));				
		}
	}
	catch(Throwable t)
	{
		Logger.log("Error in getAgencyPendingTxnDetails() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(String)isAgencyBalData.get(0));
		
	}
	finally
	{
		params 		= null;
		paramTypes 	= null;
		selectQry 	= null;
	}
		return result;
	}

	public int getDeliveredTxnStatusCount(ArrayList txnStatusData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 0;
		StringBuffer query			= new StringBuffer();

		query.append(" select count(a.rgtn) 				");
		query.append(" FROM									");
		query.append("	 	Transactions a,					");
		query.append("	 	TransactionStatusDetails b		");
		query.append(" WHERE								");
		query.append("	   	a.sendGroupId		= ?			");
		query.append(" AND 	a.sendUserId		= ? 			");
		query.append(" AND 	b.statusCode  IN ('201','203','204') ");
		query.append(" AND 	a.rgtn=b.rgtn					");
		query.append(" AND 	b.recordStatus = 'A'			");
		
		
		params.add((String) txnStatusData.get(0));
		paramTypes.add(0);
		params.add((String) txnStatusData.get(1));
		paramTypes.add(0);
		
		try 
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, (String) txnStatusData.get(0));
			
			if(recordData != null && recordData.size() > 0)
			{
				String [] temp = (String[])recordData.get(0);
				result =Integer.parseInt(temp[0]);
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getDeliveredTxnStatusCount", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, ((String) txnStatusData.get(0)));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public int updatePaymentStatus(ArrayList tranData)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		try
		{
			insQry.append("	Update            ");
			
			if("MONEYGRAM".equals((String)tranData.get(3)))
			{
				insQry.append("	 MoneygramTransactionDetails           	");
			}
			else if("TERRAPAY".equals((String)tranData.get(3)))
			{
				insQry.append("	 TerrapayTransactionDetails           	");
			}
			else if("HBL".equals((String)tranData.get(3)))
			{
				insQry.append("	 HblTransactionDetails           	");
			}
			else if("USIMONEY".equals((String)tranData.get(3)))
			{
				insQry.append("	 UsiMoneyTransactionDetails           	");
			}
			else if("HELLOPAISA".equals((String)tranData.get(3)))
			{
				insQry.append("	 HellopaisaTransactionDetails           ");
			}
			else if("BATELCO".equals((String)tranData.get(3)))
			{	
				insQry.append("	 TransfastTransactionDetails           	");
			}
			else if("EZREMIT".equals((String)tranData.get(3)))
			{	
				insQry.append("	 EzRemitTransactionDetails           	");
			}
			else if("SWIFTX".equals((String)tranData.get(3)))
			{
				insQry.append("	 SwiftXTransactionDetails           	");
			}
			
			insQry.append(" set paymentStatus= ? where rgtn=? 			");
			
			insQry.append(" AND (paymentStatus is null OR paymentStatus='')	");
			
			params.add((String)tranData.get(2));
			paramTypes.add(0);
			params.add((String)tranData.get(1));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)tranData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updatePaymentStatus() in inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)tranData.get(0));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updatePaymentStatus() in inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)tranData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}

	public int updateTxnStatusWithComplianceCheck(ArrayList al)
	{
		/**START : Update Transaction Status FOR ALN**/
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList paymentResult				= new ArrayList();
		int updateResult = -1;

		try
		{	
			if("ALN".equals((String)al.get(0))) {
				selectQry.append(" SELECT  a.payModeType1,a.payModeType2,a.payModeType3,a.payModeType4,a.payModeType5,a.receiverType,s.customerType as 'sendCustomerType' 	");
				selectQry.append(" , tad.sendRiskLimitBlockedFor, tad.recvRiskLimitBlockedFor 	");
				selectQry.append(" , tad.blockedSenderNationality,tad.blockedReceiverNationality	");
				selectQry.append(" , tad.sendHighRiskCntryBlocked,tad.recvHighRiskCntryBlocked 	");
				selectQry.append(" , tad.txnKeywordMatchPercentage 								");	//13
				selectQry.append(" FROM transactions a , Sender s								"); 
				selectQry.append(" , TransactionsAltDetails  tad								"); 
				selectQry.append(" WHERE 														");
				selectQry.append("  a.sendGroupId = s.groupId AND a.sendUserId = s.userId AND a.rgtn = tad.rgtn	");
				selectQry.append("	AND a.rgtn=?																");
			}else {
				selectQry.append(" SELECT  a.payModeType1,a.payModeType2,a.payModeType3,a.payModeType4,a.payModeType5 from transactions a where rgtn=?		"); 				
			}
							
			
			params.add((String)al.get(2)); 
			paramTypes.add(0);
			
			try 
			{
				paymentResult = repository.getRepositoryItems(selectQry, params, paramTypes, (String)al.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTransactionType() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(String)al.get(0));				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionType() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(String)al.get(0));
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}

		Logger.log("In updateTxnStatusWithComplianceCheck() RGTN : "+(String)al.get(2), "TransactionQueryCheck.java", "TransactionQueryCheck", null, Logger.INFO,(String)al.get(0));
		
		if(paymentResult != null && paymentResult.size() > 0)
		{
			String [] temp1		= (String [])paymentResult.get(0);
			String payMd1  	= temp1[0] == null ? "" : temp1[0];
			String payMd2  	= temp1[1] == null ? "" : temp1[1];
			String payMd3  	= temp1[2] == null ? "" : temp1[2];
			String payMd4  	= temp1[3] == null ? "" : temp1[3];
			String payMd5  	= temp1[4] == null ? "" : temp1[4];
			String recvCustomerType5 = "";
			String sendCustomerType6 = "";
			String sendRiskLimitBlockedFor = "", recvRiskLimitBlockedFor = "", senderNationalityBlocked = "", recvNationalityBlocked = "";
			String sendHighRiskCntryBlocked = "", recvHighRiskCntryBlocked = "", complainceKeywordMatched = "";

			if("ALN".equals((String)al.get(0))) {
				recvCustomerType5  	= temp1[5] == null ? "" : temp1[5];
				sendCustomerType6  	= temp1[6] == null ? "" : temp1[6];
				sendRiskLimitBlockedFor  	= temp1[7] == null ? "" : temp1[7];
				recvRiskLimitBlockedFor  	= temp1[8] == null ? "" : temp1[8];
				senderNationalityBlocked  	= temp1[9] == null ? "" : temp1[9];
				recvNationalityBlocked  	= temp1[10] == null ? "" : temp1[10];
				sendHighRiskCntryBlocked  	= temp1[11] == null ? "" : temp1[11];
				recvHighRiskCntryBlocked  	= temp1[12] == null ? "" : temp1[12];
				complainceKeywordMatched  	= temp1[13] == null ? "" : temp1[13];
			}

			Logger.log("In updateTxnStatusWithComplianceCheck() payMd1 :"+payMd1+":: payMd2 :"+payMd2+":: payMd3 :"+payMd3+":: payMd4 :"+payMd4+":: payMd5 :"+payMd5, "TransactionQueryCheck.java", "TransactionQueryCheck", null, Logger.INFO,(String)al.get(0));
			
			String kiaResult = "", fraudResult = "",senderKiaResult="",receiverKiaResult="";
			
			String fromStatus = "",toStatus = "", subStatus ="";
			fromStatus = "101";
			if ("ALN".equals((String) al.get(0))) {
				toStatus = "501";
			} else {
				toStatus = "107";
			}
			ArrayList txnStatusData = new ArrayList();
			 List<String> timeBuckets = Arrays.asList("DAILY", "WEEKLY", "MONTHLY", "QUARTERLY", "HALF_YEARLY", "YEARLY");
			
			if(payMd1.equalsIgnoreCase("CHEQUE PAYMENT") || payMd2.equalsIgnoreCase("CHEQUE PAYMENT") || payMd3.equalsIgnoreCase("CHEQUE PAYMENT") || payMd4.equalsIgnoreCase("CHEQUE PAYMENT") || payMd5.equalsIgnoreCase("CHEQUE PAYMENT") || payMd1.equalsIgnoreCase("CHEQUE") || payMd2.equalsIgnoreCase("CHEQUE") || payMd3.equalsIgnoreCase("CHEQUE") || payMd4.equalsIgnoreCase("CHEQUE") || payMd5.equalsIgnoreCase("CHEQUE"))
			{
				toStatus = "151";
				if("ALN".equals((String)al.get(0))) {
					toStatus = "171";	//AC-1344
				}
				subStatus = "";

				Logger.log("In updateTxnStatusWithComplianceCheck() in CHEQUE PAYMENT case", "TransactionQueryCheck.java", "TransactionQueryCheck", null, Logger.INFO,(String)al.get(0));
				
			}else {

				ArrayList kiaFraudRes = getSenderKYCKiaFraudResult((String)al.get(0), (String)al.get(1), (String)al.get(2));

				

				if(kiaFraudRes != null && kiaFraudRes.size() >0)
				{
					//String tempRes[] = kiaFraudRes.get(0);
					String [] tempRes	= (String [])kiaFraudRes.get(0);	
	
					kiaResult = (tempRes[2] == null ? "" :tempRes[2]);
					fraudResult = (tempRes[3] == null ? "" :tempRes[3]);
					senderKiaResult=(tempRes[2] == null ? "" :tempRes[2]);
					receiverKiaResult=(tempRes[4] == null ? "" :tempRes[4]);
				}

				Logger.log( "RGTN :" + (String) al.get(2) + " userid :" + (String) al.get(1) + " :: senderKiaResult : "
								+ senderKiaResult +" :: receiverKiaResult : " +receiverKiaResult+" :: fraudResult : " + fraudResult+ " complainceKeywordMatched: " + complainceKeywordMatched,
						"TransactionQueryCheck.java", "TransactionQueryCheck", null, Logger.INFO);

				if (senderKiaResult.equals("HIGH_RISK") || receiverKiaResult.equals("HIGH_RISK")) {
					toStatus = "501";
					subStatus = "01";

				} /*else if (senderKiaResult.equals("LOW_RISK") && receiverKiaResult.equals("LOW_RISK")) {
					toStatus = "152";
					subStatus = "";
				}*/
				else if (!senderKiaResult.equals("") && (senderKiaResult.equals("LOW_RISK") || senderKiaResult.equals("MEDIUM_RISK")) && (receiverKiaResult.equals("LOW_RISK") || receiverKiaResult.equals("MEDIUM_RISK"))) {

					toStatus = "402";
					subStatus = "";

					if (recvCustomerType5.equalsIgnoreCase("CORPORATE") || sendCustomerType6.equalsIgnoreCase("CORPORATE"))
					{
						toStatus = "501";
						subStatus = "";
					}
					/*else if("ALN".equals((String)al.get(0)) && ( 
			        		(sendRiskLimitBlockedFor != null && timeBuckets.contains(sendRiskLimitBlockedFor.toUpperCase()))
				            || (recvRiskLimitBlockedFor != null && timeBuckets.contains(recvRiskLimitBlockedFor.toUpperCase())) ))
					{
						toStatus = "501";
						subStatus = "03";
					}*/ // "DAILY", "WEEKLY", "MONTHLY", "QUARTERLY", "HALF_YEARLY", "YEARLY"
					else if("ALN".equals((String)al.get(0)) && ( 
			        		(sendRiskLimitBlockedFor != null && ((sendRiskLimitBlockedFor.indexOf("DAILY") >= 0) || (sendRiskLimitBlockedFor.indexOf("WEEKLY") >= 0) || (sendRiskLimitBlockedFor.indexOf("MONTHLY") >= 0)|| (sendRiskLimitBlockedFor.indexOf("QUARTERLY") >= 0) || (sendRiskLimitBlockedFor.indexOf("HALF_YEARLY") >= 0)|| (sendRiskLimitBlockedFor.indexOf("YEARLY") >= 0)))
				            || (recvRiskLimitBlockedFor != null && ((recvRiskLimitBlockedFor.indexOf("DAILY") >= 0) || (recvRiskLimitBlockedFor.indexOf("WEEKLY") >= 0) || (recvRiskLimitBlockedFor.indexOf("MONTHLY") >= 0)|| (recvRiskLimitBlockedFor.indexOf("QUARTERLY") >= 0) || (recvRiskLimitBlockedFor.indexOf("HALF_YEARLY") >= 0)|| (recvRiskLimitBlockedFor.indexOf("YEARLY") >= 0))) ))
					{
						toStatus = "501";
						subStatus = "03";
					}
					else if((senderNationalityBlocked  != null && !"".equals(senderNationalityBlocked)) || (recvNationalityBlocked  != null && !"".equals(recvNationalityBlocked))|| (sendHighRiskCntryBlocked  != null && !"".equals(sendHighRiskCntryBlocked))|| (recvHighRiskCntryBlocked  != null && !"".equals(recvHighRiskCntryBlocked)))
					{
						toStatus = "501";
						subStatus = "04";
					}
					else if (!fraudResult.equals("") && fraudResult.equals("HIGH_RISK")) /** Code to check fraudresult **/
					{
						toStatus = "401";
						subStatus = "01";
					} else if (fraudResult.equals("")) 
					{
						toStatus = "401";
						subStatus = "02";
					} else if (!fraudResult.equals("") && (fraudResult.equals("LOW_RISK") || fraudResult.equals("MEDIUM_RISK"))) 
					{
						/*if (recvCustomerType5.equalsIgnoreCase("CORPORATE") || sendCustomerType6.equalsIgnoreCase("CORPORATE"))
						{
							toStatus = "501";
							subStatus = "";
						} else {
							toStatus = "402";
							subStatus = "";
						}*/

					}

				} else if ((senderKiaResult.equals("") || receiverKiaResult.equals("")|| receiverKiaResult.equals("NOT_FOUND") 
						|| senderKiaResult.equals("NOT_FOUND") ) || !complainceKeywordMatched.equals("") ) {
					toStatus = "501";
					subStatus = "02";
				}

			}

			txnStatusData.add((String)al.get(0));    //0
			txnStatusData.add((String)al.get(2));       //1
			txnStatusData.add(fromStatus); //2
			txnStatusData.add(toStatus);   //3
			txnStatusData.add(subStatus);   //4
			//txnStatusData.add((String)al.get(1));  //5
			txnStatusData.add("-9");   //5 updatedby

			try
			{
				updateResult  = updateTransactionStatusDetails(txnStatusData);
				Logger.log("txnStatusData : "+txnStatusData+" :: updateResult : "+updateResult,"TransactionQueryCheck.java", "TransactionQueryCheck", null, Logger.INFO,(String)al.get(0));
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling updateTransactionStatusDetails for rgtn : " + (String)al.get(2), "API_Transactions.java", "Transactions", t, Logger.CRITICAL,(String)al.get(0));
			}
			
			try
			{
				if("ALN".equals((String)al.get(0))) {
					
					int insResult = -1;
					insResult = insertTxnAccStatementDtls((String)al.get(0),(String)al.get(2),"Booking");	//groupId RGTN event
				
					Logger.log("\n 12586 txnStatusData : "+txnStatusData+" :: insResult : "+insResult,"TransactionQueryCheck.java", "TransactionQueryCheck", null, Logger.INFO,(String)al.get(0));
				}
				
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling insertTxnAccStatementDtls for rgtn : " + (String)al.get(2), "TransactionQueries.java", "TransactionQueryCheck", t, Logger.CRITICAL,(String)al.get(0));
			}
			
		}

		/**END : Update Transaction Status FOR ALN**/
		return updateResult;
	}
	
	public int insertTxnAccStatementDtls(String groupId, String RGTN, String t_event)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		ArrayList insertTxnAccStatementDtlsLst            = new ArrayList();
		StringBuffer selQry		        = new StringBuffer();
		int insResult	= -1;
		try
		{
			selQry.append(" SELECT																					");	
			selQry.append(" 	t.rgtn ,																			");	//0
			selQry.append(" 	am.settlementCurrency ,																");	//1
			selQry.append(" 	t.groupTxnFee ,																		");	//2
			selQry.append(" 	t.custTxnFee ,																		"); //3
			selQry.append(" 	t.LIMITCONVERSIONRATE,																"); //4
			selQry.append(" 	am.settlementCurrency																"); //5
			selQry.append(" 	,t.sendAmount																		"); //6
			selQry.append(" 	,?																					"); //7
			selQry.append(" FROM																					");
			selQry.append(" 	 Transactions t																		");
			selQry.append(" 	 LEFT JOIN AGENCYMASTER am ON am.AGENCYID = t.agencyId								");
			selQry.append(" 	WHERE 																				");
			selQry.append(" 	t.sendGroupId = ?																	");
			selQry.append(" 	AND t.rgtn = ?																		");
			selQry.append(" 	order by t.bookingDate desc															");
			
			params.add(t_event);
			paramTypes.add(0);		
			params.add(groupId);
			paramTypes.add(0);
			params.add(RGTN);
			paramTypes.add(0);
			
			try
			{
				
				recordData = repository.getRepositoryItems(selQry, params, paramTypes, groupId);	
				Logger.log("\n\n 12639 getTxnDetailsLst : "+selQry.toString() + "\n params : " + params + "\n recordData : " + recordData.size(), "TransactionQuery.java", "TransactionQueryCheck", null, Logger.INFO);			
			}catch(Throwable t) {
				Logger.log("Error in getTxnDetailsLst", "TransactionQuery.java", "TransactionQueryCheck", t, Logger.CRITICAL,groupId);
				recordData = null;
			}
			
			if (recordData != null && recordData.size() > 0)
			{
				for(int x = 0; x < recordData.size(); x++)
				{
						String t_sendAmount = "", t_rgtn = "", agnSettlementCurr = "", t_groupTxnFee = "", t_custTxnFee = "", t_LIMITCONVERSIONRATE = "";
						Double D_sendAmount = 0.0, D_agnSettlementCurr = 0.0, D_groupTxnFee = 0.0, D_custTxnFee = 0.0, D_LIMITCONVERSIONRATE = 0.0;
						String t_Event = "";
						
					try 
					{	
						String [] temp	= (String [])recordData.get(x);
						
						t_rgtn 				= temp[0] == null ? "" : temp[0];
						agnSettlementCurr 	= temp[1] == null ? "" : temp[1];
						t_groupTxnFee 		= temp[2] == null ? "" : temp[2];
						t_custTxnFee 		= temp[3] == null ? "" : temp[3];
						t_LIMITCONVERSIONRATE 	= temp[4] == null ? "" : temp[4];
						t_sendAmount 		= temp[6] == null ? "" : temp[6];
						t_Event 			= temp[7] == null ? "" : temp[7];
						
						if(!"".equals(t_groupTxnFee))
							D_groupTxnFee = Double.parseDouble(t_groupTxnFee);

						if(!"".equals(t_custTxnFee))
						D_custTxnFee = Double.parseDouble(t_custTxnFee);
					
						if(!"".equals(t_LIMITCONVERSIONRATE))
						D_LIMITCONVERSIONRATE = Double.parseDouble(t_LIMITCONVERSIONRATE);
					
						if(!"".equals(t_sendAmount))
						D_sendAmount = Double.parseDouble(t_sendAmount);
											
						try 
						{	
							D_groupTxnFee = ((D_groupTxnFee * D_LIMITCONVERSIONRATE));
							D_custTxnFee = ((D_custTxnFee * D_LIMITCONVERSIONRATE));
						}
						catch (Throwable t) 
						{
							Logger.log("\n\n 12685 Error in singleTxnRbt cal inner", "TransactionQuery.java", "TransactionQueryCheck", t, Logger.CRITICAL);
						}
						
								
						insertTxnAccStatementDtlsLst = new ArrayList();
						insertTxnAccStatementDtlsLst.add("SYSTEM");  					//0 SYSTEM         				
						insertTxnAccStatementDtlsLst.add(""+groupId);					//1 groupId       
						insertTxnAccStatementDtlsLst.add(""+t_rgtn);					//2 RGTN       
						insertTxnAccStatementDtlsLst.add(""+D_groupTxnFee);				//3        
						insertTxnAccStatementDtlsLst.add(""+D_custTxnFee);				//4        
						insertTxnAccStatementDtlsLst.add(""+agnSettlementCurr);			//5        
						insertTxnAccStatementDtlsLst.add(""+D_sendAmount);				//6     
						insertTxnAccStatementDtlsLst.add(""+t_Event);					//7     Event
						
						insResult = insertGroupTxnAccStatementDtls(insertTxnAccStatementDtlsLst, groupId); 
						
					}
					catch (Throwable t) 
					{
						Logger.log("\n\n 12704 Error in iteration.", "TransactionQuery.java", "TransactionQueryCheck", t, Logger.CRITICAL);
					}
								
				}

			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in method.", "TransactionQuery.java", "TransactionQueryCheck", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			selQry      = null;
			params      = null;
			paramTypes  = null;
		}

		return insResult;
	}

		
	public int insertGroupTxnAccStatementDtls(ArrayList grpCtryCurrencyInfo, String strGroupId)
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

						insUpdQry.append(" INSERT INTO  txnAccountStatementDtls 	(						");			//0 SYSTEM         				
						insUpdQry.append("   	groupId       		,										");	//1		//1 strGroupId       
						insUpdQry.append("   	RGTN  				,										");	//2     //2 RGTN       
						insUpdQry.append("   	groupTxnFee_USD 	,										");	//3     //        
						insUpdQry.append("   	custTxnFee_USD 		,										");	//4     //         
						insUpdQry.append("   	Settlement_Currency ,										");	//5     //         
						insUpdQry.append("   	SendAmount_USD 		,										");	//6     //         
						insUpdQry.append("   	Event 				,										");	//7     //         
						insUpdQry.append("   	createdBy       			,								");	//8
						insUpdQry.append("   	createdDate       			,								");	//9
						insUpdQry.append("   	updatedBy        			,								");	//10
						insUpdQry.append("   	updatedDate ) VALUES(      									");	//11
						
						insUpdQry.append("   	?, 															");	//1
						insUpdQry.append("   	?, 															");	//2
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	?, 															");	
						insUpdQry.append("   	GETDATE(),													");	
						insUpdQry.append("   	?,															");	//10
						insUpdQry.append("   	GETDATE() )													");	//11	
				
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
						params.add((String)grpCtryCurrencyInfo.get(6));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(7));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(0));
						paramTypes.add(0);	
						params.add((String)grpCtryCurrencyInfo.get(0));
						paramTypes.add(0);	
					
					try 
					{
						insertResult = repository.executeQuery(insUpdQry, params, paramTypes, strGroupId);
						Logger.log("\n\n 1287 insertGroupTxnAccStatementDtls QRY :"+ insUpdQry +  "  \n  params : "  + params +"\n insertResult "+insertResult, "TransactionQuery.java", "TransactionQueryCheck", null, Logger.INFO);
					
					}
					catch (Throwable t) 
					{
						Logger.log("Error in insertGroupTxnAccStatementDtls inner", "TransactionQuery.java", "TransactionQueryCheck", t, Logger.CRITICAL);
					}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGroupTxnAccStatementDtls outer", "TransactionQuery.java", "TransactionQueryCheck", t, Logger.CRITICAL);
		}
		finally
		{
			insUpdQry	   = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	}
	
	public int updateAmtArrivedInTransactionStatus(ArrayList txnInfo)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnInfo.get(0));

		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails SET		");
			updQry.append("		amtArrived			= ?,			");
			updQry.append("		amtArrivedDate		= " + currentdatetime + "");
			updQry.append("	WHERE 									");
			updQry.append("		rgtn			= ?					");	
			
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			
			//Logger.log("inside updateAmtArrivedInTransactionStatus update query : "+updQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, (String)txnInfo.get(0));

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateAmtArrivedInTransactionStatus update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnInfo.get(0));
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
	
	public ArrayList getSendValidationDtls(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("select 							");					
		query.append("		c.groupId,					");		
		query.append("		c.userId,					");		
		query.append("		c.userId,					");	
		query.append("		a.receiveModeCode,			");	
		query.append("		'',							");		//4
		query.append("		a.currencyCode,				");	
		query.append("		'',							");	
		query.append("		b.mobile,					");		//7
		query.append("		a.accNumber,				");		//8
		query.append("		a.accType,					");	
		query.append("		a.bankName,					");	
		query.append("		a.micr,						");	
		query.append("		a.mobile,					");		//12
		query.append("		b.dob,						");//13
		query.append("		c.nationality ,				");			
		query.append("		a.uniqueIdentifierType,		");
		query.append("		a.uniqueIdentifierValue,	");//
		query.append("		c.address1,					");//17 Sender Address
		query.append("		c.city,						");//18 Sender City
		query.append("		c.countryCode,				");//19 Sender Country
		query.append("		c.firstName,				");//20 Sender First Name
		query.append("		c.lastName,					");//21
		query.append("		a.firstName,				");//22
		query.append("		a.lastName,					");//23
		query.append("		a.nickName,					");//24
		query.append("		h.purpose2,					");//25
		query.append("		g.sourceOfFund2,			");
		query.append("		e.relationship2,			");//27
		query.append("		a.recvCountryCode,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",(String)reqData.get(0)) + ", 	");//29// YYYY-MM-dd
		query.append("		b.loginId	,					");//30
		query.append("		a.countryCode,					");//31
		query.append("		c.countryCode,					");// //32
		query.append("		c.mobile	,					");//33
		query.append("		c.occupation	,				");//34
		query.append("		'',								");//35
		query.append("		j.mgOccValue,					");//36 occupation name
		query.append("		c.zip,							");//37 sender Zip
		query.append("		a.city,							");//38 receiver city
		query.append("		a.state	,						");//39 receiver state
		query.append("		a.middleName					");//40 receiver state
		query.append("		from 							");			
		query.append("		receiver a 						");		
		query.append("			LEFT JOIN UserMaster b ON a.userid=b.userId 											");		
		query.append("			LEFT JOIN Relationship e ON	a.relationship =e.relationshipValue	AND a.groupId=e.groupId	");
		query.append("			LEFT JOIN GroupPurpose h ON a.groupId=h.groupId											");
		query.append("			LEFT JOIN GroupSourceOfFund g ON g.groupId=g.groupId,									");
		//query.append("			LEFT JOIN (select sendAmount,groupId,nickName,userId,mgiTxnSesId,sendCountry from MoneygramFeeLookupReqResDtls where groupId= ? and userId= ? and nickName= ? and mgiTxnSesId=? ) as mr on mr.groupId=a.groupId and mr.nickName=a.nickName and mr.userId=a.userId, ");
		query.append("			Sender c LEFT JOIN occupationMap j ON  c.occupation=j.occId AND c.groupId=j.groupId		");		
		query.append("		where 							");						
		query.append("		a.userId=c.userId 				");												
		query.append("		AND a.groupId=c.groupId			");							
		query.append("		AND a.groupId=?					");				
		query.append("		AND a.userId =?					");				
		query.append("		AND a.nickName =? 				");	
		query.append("		AND h.purposeId=?				");
		query.append("		And g.sourceOfFund=? 			");
		
		/*
		params.add((String)reqData.get(0));
		paramTypes.add(0);
		params.add((String)reqData.get(1));
		paramTypes.add(0);
		params.add((String)reqData.get(2));
		paramTypes.add(0);
		params.add((String)reqData.get(3));
		paramTypes.add(0);
		*/
		params.add((String)reqData.get(0));
		paramTypes.add(0);
		params.add((String)reqData.get(1));
		paramTypes.add(0);
		params.add((String)reqData.get(2));
		paramTypes.add(0);
		params.add((String)reqData.get(4));
		paramTypes.add(0);
		params.add((String)reqData.get(5));
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
			RGUtil.decryptRowData(result, 7,8,12,13,17,20,21,22,23,33,40);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnKycDtls(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		c.docName	,			");//0
		query.append("		a.docIdNumber	,		");//1
		query.append("		a.issueDate,			");//2
		query.append("		a.EXPIRYDATE 	,		");//3
		query.append("		a.iddocorigin	,		");//4
		query.append("		c.docName,				");//5
		query.append("		a.srduid,				");//6
		query.append("		a.docType,				");//7
		query.append(" 		FORMAT(a.EXPIRYDATE,'yyyy-MM-dd')			"); //8
		query.append(" FROM							");
		query.append("		senderriskdocuploaddetails a,txnriskdocuploaddetails b ,DocumentMaster c 		");
		query.append(" WHERE						");
		query.append("		a.srduid=b.srduid		");
		query.append(" AND	a.docType=c.docType		");
		query.append(" AND	b.rgtn = ?				");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnKycDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	public ArrayList getTransactionDetails(String groupId, String loginId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");
		query.append("		c.description, 				");
		query.append("		c.userDescription,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//4
		query.append("		a.sendCountryCode,			");//5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.sendAmount,				");//7
		query.append("		a.sendModeCode,				");
		query.append("		d.programName,				");
		query.append("		a.recvNickName,				");//10
		query.append("		a.recvFirstName,			");
		query.append("		a.recvMiddleName,			");
		query.append("		a.recvLastName,				");
		query.append("		a.recvAddress,				");
		query.append("		a.recvMobileNo,				");//15
		query.append("		a.receiveModeCode,			");
		query.append("		e.receiveModeDesc,			");
		query.append("		a.recvAccNumber,			");
		query.append("		a.recvAccType,				");
		query.append("		a.recvBankName,				");//20
		query.append("		a.recvBankBranch,			");
		query.append("		b.subStatusCode,			");
		query.append("		a.recvAmount,				");//23
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");//25
		query.append("		a.programCode,				");//26
		query.append("		a.groupTransactionId,		");//27
		query.append("		a.recvEmailId,				");//28
		query.append("		a.recvBankState,			");//29
		query.append("		a.recvNearestLogisticCity,	");//30	
		query.append("		b.payAmount,				");//31
		query.append("		b.serviceTaxAmt,			");//32
		query.append("		b.eduCessTaxAmt,			");//33
		query.append("		b.highEduCessTaxAmt,		");//34
		query.append("		a.txnRefNo,					");//35
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm			
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
		    query.append(" TO_CHAR(a.bookingDate, 'DD MON YYYY') || '@' || TO_CHAR(a.bookingDate, 'HH24:MI') , "); //36  dd MMM yyyy@HH:mm
		    query.append(" TO_CHAR(b.updatedDate, 'DD MON YYYY') || '@' || TO_CHAR(b.updatedDate, 'HH24:MI') , "); //37  dd MMM yyyy@HH:mm
		}
		else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm
		}
		
		query.append("		a.groupTxnFee + a.custTxnFee fee,		");//38
		query.append("		a.groupTxnFee, 				");//39
		query.append("		a.custTxnFee,				");//40
		query.append("		a.conversionRate, 			");//41
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	//42
		query.append("		a.fircPurpose,				");//43
		
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode = 'CIP' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode = 'IBTR' THEN f.bankName	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.bankName		");
		query.append("			ELSE ''											");
		query.append("		END bankName,										");//44
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//45
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bankBranch		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bankBranch	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankBranch	");
		query.append("			ELSE ''											");
		query.append("		END bankBranch,										");//46
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.traceNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.traceNo		");
		query.append("			ELSE ''											");
		query.append("		END traceNo,										");//47
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.swiftCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.swiftCode		");
		query.append("			ELSE ''											");
		query.append("		END swiftCode,										");//48
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bsbCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bsbCode		");
		query.append("			ELSE ''											");
		query.append("		END bsbCode,										");//49
		query.append("		i.achAccId,					");//50
		query.append("		a.personalMsg,				");//51
		query.append("		a.expDeliveryDate,			");//52
		query.append("		a.sendUserId,				");//53
		query.append("		b.mandateType,				");//54
		query.append("		a.purposeDesc,				");//55
		query.append("		a.interimSendAmount,		");//56
		query.append("		a.interimConversionRate,	");//57
		query.append("		j.loyaltyPts	,			");//58
		query.append("		a.sendRoleId,				");//59
		query.append("		a.agencyId,					");//60
		query.append("		a.branchId,					");//61
		query.append("		a.agentId,					");//62
		query.append("		a.interimCountryCode,		");//63
		query.append("		a.interimCurrencyCode,		");//64
		query.append("		a.conversionRate,			");//65
		query.append("		a.payModeType1	,			");//66
		query.append("		a.txnAmtPayable	,			");//67
		query.append("		a.recvState	,				");//68
		query.append("		a.recvCity	,				");//69
		query.append("		a.recvPinCode,				");//70
		query.append("		a.CONVERSIONRATEAPPLIED,	");//71
		query.append("		a.feeType,					");//72
		query.append("		a.recvMicr,					");//73
		query.append("		f.sendAccId,				");//74
		query.append("		a.fircSubPurpose,			");//75
		query.append("		a.subPurposeDesc,			");//76
		query.append("		a.fixedAmountFlag	,		");//77
		query.append("		g.displayName	,			");//78
		query.append("		a.NETRATEAPPLIED,			");//79
		query.append("		a.totalFee	,				");//80
		query.append("		g.sourceOfFund,				");//81
		query.append("		a.receiveModeCode,			");//82
		query.append("		a.pepStatus,				");//83
		if(groupId.equals("ALN"))
		{
			query.append(" a.bookingDate_tz,			");		//84
		}else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//84

		}
		query.append("		a.expDeliveryDate_tz,		");//85
		query.append("		a.enteredAmount,			");//86
		query.append("		a.convSendAmount,			");//87
		query.append("		m.txnType	,				");//88
		query.append("		gp.purposeId	,			");//89
		query.append("		gp.purpose	,				");//90
		query.append("		sp.subPurposeId	,			");//91
		query.append("		sp.subPurpose,				");//92
		query.append("		gp.purposeCode	,			");//93
		query.append("		o.sortCode	,				");//94
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR((a.bookingDate_tz + interval '2' HOUR ),'YYYY-MM-DD HH24:MI:SS'), 	");//95		
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
		    query.append(" TO_CHAR(a.bookingDate_tz + INTERVAL '2 HOURS', 'YYYY-MM-DD HH24:MI:SS'), "); //95
		}
		else
		{
			query.append("		DATEADD(HOUR, 2, a.bookingDate_tz), ");//95
		}
		query.append("		a.dealRateI,					");//96
		query.append("		a.feeTax,					");//97
		query.append("		a.feeTaxPercentage	,		");//98
		query.append("		a.wisetransactiondid,		");//99
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR(a.bookingDate_tz,'YYYY-MM-DD HH24:MI:SS'), 		");//100		
		}
		else
		{
			query.append("	FORMAT(a.bookingDate_tz,'yyyy-MM-dd hh:mm:ss tt'), 		");//100
		}
		query.append("		a.bookingDate,				");//101
		query.append("		a.bookingDate_tz,			");//102
		query.append("		a.sendAmtBenefit,			");//103
		query.append("		a.recvAmtBenefit,			");//104
		query.append("		a.feeBenefit,				");//105
		query.append("		a.payModeType1,				");//106
		query.append("		a.payModeTypeCharges1,		");//107
		query.append("		a.payModeType2,				");//108
		query.append("		a.payModeTypeCharges2,		");//109
		query.append("		a.payModeType3,				");//110
		query.append("		a.payModeTypeCharges3,		");//111
		query.append("		a.payModeType4,				");//112
		query.append("		a.payModeTypeCharges4,		");//113
		query.append("		a.payModeType5,				");//114
		query.append("		a.payModeTypeCharges5,		");//115
		query.append("		a.payModeTypeAmount1,		");//116
		query.append("		a.payModeTypeFee1,			");//117
		query.append("		a.payModeTypeAmount2,		");//118
		query.append("		a.payModeTypeFee2,			");//119
		query.append("		a.payModeTypeAmount3,		");//120
		query.append("		a.payModeTypeFee3,			");//121
		query.append("		a.payModeTypeAmount4,		");//122
		query.append("		a.payModeTypeFee4,			");//123
		query.append("		a.payModeTypeAmount5,		");//124
		query.append("		a.payModeTypeFee5,			");//125
		query.append("		a.quoteId,					");//126
		query.append("		a.rateExpirationTime,		");//127
		query.append("		a.luluTransactionId,		");//128
		query.append("		a.bankRefNo,				");//129
		query.append("		b.amtArrivedDate,			");//130
		query.append("		b.dealUtilzeDate,			");//131
		query.append("		b.riskClearDate	,			");//132
		query.append("		a.PROCESSINGPARTNER,		");//133
		query.append("		a.QUOTEDETAILS,				");//134
		query.append("		a.RECVADDRESS2,				");//135
		query.append("		i.routingNumber,			");//136
		query.append("		a.iscomplianceApp,			");//137
		query.append("		a.complianceRuleApplied ,	");//138
		query.append("		a.viaFolioId ,				");//139
		query.append("		a.refCode 	,				");//140
		 
		query.append("		g1.docName 	,				");//141
		query.append("		g1.docIdNumber 	,				");//142
		query.append("		g1.issueDate 	,				");//143
		query.append("		g1.EXPIRYDATE 	,				");//144
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		(select country from Country where countryCode = g1.idDocOrigin FETCH FIRST 1 rows only) as idDocOrigin , 	");//145
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		(select country from Country where countryCode = g1.idDocOrigin LIMIT 1) as idDocOrigin , 	");//145
		}
		else
		{
			query.append("		(select top 1 country from Country where countryCode = g1.idDocOrigin) as idDocOrigin		,				");//145
		}		
		query.append("		a.backendChargesCalculated 	,				");//146
		query.append("		a.recvMicr, 				"); //147
		query.append("		  g.displayname ,			"); //148
		
		if(groupId.equals("ALN"))
			query.append("		  a.recvBranchId 			"); //149
		else 
			query.append("		  '' 			"); //149
		
		query.append("		, a.backendChargesOn 			"); //150
		query.append("		,c1.country as 'recvNationality' 	"); //151
		query.append("		,r1.relationship 					"); //152
		query.append("		,a.feeFlatPercFlag 					"); //153
		query.append("		, am.AGENCYNAME 					"); //154
		query.append("		, bm.BRANCHNAME 					"); //155
		query.append("		, (Select loginId from Usermaster um1 where a.agentId=um1.userId) as 'TellerName' 					"); //156
		query.append("		, a.LIMITCURRENCYCODE 						"); //157
		query.append("		, a.LIMITSENDAMOUNT 						"); //158
		query.append("		, a.LIMITCONVERSIONRATE 					"); //159
		
		if(groupId.equals("ALN")) {
			query.append("		, am2.agencyname	 			"); //160
			query.append("		, am2.ADDRESS1	 				"); //161
			query.append("		, (select  c2.country from Country c2 where c2.isActive = 'Y'  AND am2.COUNTRYCODE = c2.countryCode) "); //162
			query.append("		, am2.MOBILE	 				"); //163
			query.append("		, am2.UNIQUEIDENTIFIERTYPE	 	"); //164
			query.append("		, am2.UNIQUEIDENTIFIERVALUE	 	"); //165
			query.append("		, am2.emailid	 				"); //166
			query.append("		,(select bch.ADDRESS1 from BRANCHMASTER bch where bch.GROUPID = a.sendGroupId AND bch.AGENCYID = a.agencyid AND bch.BRANCHID = a.branchid ) as 'sendBranchAddress'	 				"); //167
			query.append("		,( select cpc.countryPhoneCode  from country cpc where cpc.countryCode = ( select bch.countryCode from BRANCHMASTER bch where bch.BRANCHID = a.branchid ) ) as 'sendBranchCountryPhoneCode'	 				"); //168
			query.append("		,(select bch.MOBILE from BRANCHMASTER bch where bch.GROUPID = a.sendGroupId AND bch.AGENCYID = a.agencyid AND bch.BRANCHID = a.branchid  ) as 'sendBranchMobNo'	 				"); //169
			query.append("		,(select bch.emailid from BRANCHMASTER bch where bch.GROUPID = a.sendGroupId AND bch.AGENCYID = a.agencyid AND bch.BRANCHID = a.branchid ) as 'sendBranchEmailid'	 				"); //170
			query.append("		,(select bch.businessName from AGENCYMASTER bch where cast(bch.agencyId as varchar) = cast(a.PROCESSINGPARTNER as varchar) ) as 'recvAgentDBAName'	 				"); //171
			query.append("		,( select cpc.countryPhoneCode  from country cpc where cpc.countryCode = ( select bch.countryCode from BRANCHMASTER bch where cast(bch.BRANCHID as varchar) = cast(a.recvBranchId as varchar) ) ) as 'recvBranchCountryPhoneCode'	 				"); //172
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("		,(select country from Country where countryCode = rc1.countryCode FETCH FIRST 1 rows only) as 'receiverCountryName'	"); //173
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("		,(select country from Country where countryCode = rc1.countryCode LIMIT 1) as 'receiverCountryName'	"); //173
			else
				query.append("		,(select top 1 country from Country where countryCode = rc1.countryCode) as 'receiverCountryName'					"); //173
			
			query.append("		, rc1.bankbranch	 				"); //174
			query.append("		,(select bch1.city from BRANCHMASTER bch1 where bch1.GROUPID = a.sendGroupId AND bch1.AGENCYID = a.agencyid AND bch1.BRANCHID = a.branchid ) as 'sendBranchCity'	 				"); //175
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("		, (select bb6.ifscCode from BankBranch bb6 where bb6.bankName = a.recvBankName and bb6.branchName = a.recvBankBranch FETCH FIRST 1 rows only)	as 'recvBranchifscCode' 	"); //176
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("		, (select bb6.ifscCode from BankBranch bb6 where bb6.bankName = a.recvBankName and bb6.branchName = a.recvBankBranch LIMIT 1)	as 'recvBranchifscCode' 	"); //176
			else
				query.append("		, (select TOP 1 bb6.ifscCode from BankBranch bb6 where bb6.bankName = a.recvBankName and bb6.branchName = a.recvBankBranch)	as 'recvBranchifscCode' 								"); //176
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("		, (SELECT ct2.city FROM City ct2 WHERE bch1.city = ct2.cityCode and bch1.statecode = ct2.stateCode and bch1.COUNTRYCODE = ct2.countryCode AND ct2.isActive='Y' FETCH FIRST 1 rows only) as 'sendCityName'	"); //177
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("		, (SELECT ct2.city FROM City ct2 WHERE bch1.city = ct2.cityCode and bch1.statecode = ct2.stateCode and bch1.COUNTRYCODE = ct2.countryCode AND ct2.isActive='Y' LIMIT 1) as 'sendCityName'	"); //177
			else
				query.append("		, (SELECT TOP 1 ct2.city FROM City ct2 WHERE bch1.city = ct2.cityCode and bch1.statecode = ct2.stateCode and bch1.COUNTRYCODE = ct2.countryCode AND ct2.isActive='Y' ) as 'sendCityName'	"); //177
			
			query.append("		, (Select um2.DisplayFirstName from Usermaster um2 where a.agentId=um2.userId AND um2.groupid = a.sendgroupid) as 'agentIdFName' 					"); //178
			query.append("		, (Select um3.DisplayMiddleName from Usermaster um3 where a.agentId=um3.userId AND um3.groupid = a.sendgroupid) as 'agentIdMName' 					"); //179
			query.append("		, (Select um4.DisplayLastName from Usermaster um4 where a.agentId=um4.userId AND um4.groupid = a.sendgroupid) as 'agentIdLName' 					"); //180
			query.append("		, rc1.DisplayFirstName as 'recvDisplayFName' 					"); //181
			query.append("		, rc1.DisplayMiddleName as 'recvDisplayMName' 					"); //182
			query.append("		, rc1.DisplayLastName as 'recvDisplayLName' 					"); //183
			query.append("		, a.paymentDetails as 'paymentDetails' 							"); //184
		}else {
			query.append("		,  '' ,  '',  '',  '',  '',  ''	,  '' , '', '' , '' , '' , '' , '', ''				"); //160-173
			query.append("		, rc1.bankbranch	 				"); //174
			query.append("		, '', '', ''				 		"); //175-177
			query.append("		, '', '', '', '', '', '', ''		"); //178-184
		}
		
		query.append("		, ums.firstName as 'senderfirstname' 							"); //185
		query.append("		, ums.middleName as 'sendermiddlename' 							"); //186
		query.append("		, ums.lastName as 'senderlastname' 							"); //187
		query.append("		, b.PAYOUTPROCESSINGPARTNER						"); //188
		query.append("		, rc1.relationship						"); //189 --added by yash
		query.append("		, g1.iddocorigin						"); //190 --added by yash
		query.append("		, g1.form_issdate						"); //191 --added by yash
		query.append("		, g1.form_expdate						"); //192 --added by yash
		query.append("		, FORMAT(a.bookingDate,'yyyy-MM-dd')	"); //193 --added by yash
		query.append("		, FORMAT(a.bookingDate,'yyyyMMdd')		"); //194 --added by adn
		query.append("		, FORMAT(a.bookingDate,'MM-dd-yyyy')	"); //195 --added by adn
		query.append("		, a.corrBankId							"); //196 --added by adn recvBankID
		query.append("		, (select c2.country from country c2 where c2.countryCode = a.recvCountryCode AND c2.isActive = 'Y' ) AS 'recvCountryName' "); //197 --added by adn KORI //recvCountry name
		query.append("		, g1.form_issdate_new					"); //198 --added by yash
		query.append("		, g1.form_expdate_new					"); //199 --added by yash
		query.append("		,  FORMAT(GETDATE(), 'dd-MM-yyyy')		"); //200 --added by adn //31-12-2024//HABIB
		query.append("		,  g1.form_issdate_new1		"); //201 --added by Yash dd-MMM-yyyy
		query.append("		,  g1.form_expdate_new1		"); //202 --added by Yash dd-MMM-yyyy
		query.append("		,  a.personalMsg			"); //203 --added by SHIFT
		query.append("      ,  a.recvRelationship       "); //204 -- RecvRelationship
		query.append("      , (select top 1 country from Country where countryCode = a.recvCountryCode and isActive = 'Y') as 'receiverCountryName1' "); //205 -- RecvCountryName
		if(groupId.equals("ALN")) {
			query.append("      ,  alt.partReqRefNo      	"); //206 -- CashPickUpPin 
			query.append("      ,  a.recvUserId      	"); //207 -- recvUserId
			query.append("   , FORMAT(a.bookingDate, 'dd/MM/yyyy') AS bookingDateFormatted ");  //208	 Date in DD/MM/YYYY format		 
			query.append("   , CONVERT(VARCHAR(8), a.bookingDate, 108) AS bookingTime "); //209 Time in HH:MM:SS format
			query.append("   , DATEDIFF(SECOND, '1970-01-01 00:00:00', CAST(a.bookingDate AS DATETIME2)) AS unix_timestamp "); //210  unix_timestamp
			query.append("   ,  alt.panNo 	"); //211  cardNo
			query.append("   ,  bnk.bankName  "); //212  cardBankName
			query.append("   ,  g2.docType 		 "); //213  recvDocType
			query.append("   ,  g2.docidnumber   "); //214  recvDocNumber
			query.append("   ,  (a.txnAmtPayable-a.feeTax)   "); //215  recvDocNumber
			
		}
		else
		{
			query.append(" 	,''				"); 
			query.append(" 	,''				"); 
			query.append(" 	,''				"); 
			query.append(" 	,''				"); 
			query.append(" 	,'' ,'','','','','' "); 
		}
		query.append(" ,quoteId	");//216
		query.append(" ,recvComments	");//217
		query.append(" ,am.COUNTRYCODE	");//218
		query.append(" ,a.recvAgencyId	");//219
		
		query.append(" FROM																										");
		query.append("		Transactions a																						");
		query.append("			LEFT JOIN TxnCipDtls f on a.rgtn=f.rgtn LEFT JOIN (select sendAccId,sortcode from senderaccount) o ON f.sendAccId = o.sendAccId 		");		
		query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn			");
		query.append("			LEFT JOIN TxnLoyaltyDtls j ON a.rgtn = j.rgtn		");
		query.append("			LEFT JOIN TxnKycDtls k  ON a.rgtn = k.rgtn LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) g ON g.sourceOfFund = k.sourceOFFunds and g.groupId =k.groupId 		");
		query.append("			LEFT JOIN TransactionTechnicalDetails m ON a.rgtn = m.rgtn		");
		query.append("			LEFT JOIN GroupPurpose gp ON  a.fircPurpose = gp.purposeid and a.sendGroupId=gp.groupId "); //a.fircPurpose = gp.purposeId and 
		query.append("			LEFT JOIN GroupSubPurpose sp ON a.subPurposeDesc = sp.subPurpose and a.sendGroupId=sp.groupId and a.fircPurpose=sp.purposeId		"); //a.fircSubPurpose = sp.subPurposeId and 
		query.append("			LEFT JOIN Receiver rc1 ON a.sendGroupId = rc1.groupId AND a.recvUserId = rc1.userId AND a.recvNickName = rc1.nickName	");
		query.append("			LEFT JOIN Country c1 ON c1.countryCode = rc1.FIELD1						");
		query.append("			LEFT JOIN Relationship r1 ON r1.relationshipValue = rc1.relationship	");
		
		if(groupId.equals("ALN")) {
			query.append("			LEFT JOIN agencymaster am2 ON a.PROCESSINGPARTNER = am2.agencyid and  a.sendgroupid = am2.groupid	");
			query.append("			LEFT JOIN BRANCHMASTER bch1 ON bch1.GROUPID = a.sendGroupId AND bch1.AGENCYID = a.agencyid AND bch1.BRANCHID = a.branchid	");
			query.append("			LEFT JOIN TransactionsAltDetails alt ON  a.rgtn = alt.rgtn 			");
			query.append("			LEFT JOIN Bank bnk ON bnk.isActive = 'Y'  AND a.corrBankId = bnk.bankId 	");
		}
		
		query.append("		, TransactionStatusDetails b	");
		if(groupId.equals("ALN")) {
			query.append("	LEFT JOIN ( SELECT k1.rgtn,srd.doctype,srd.docidnumber,srd.issuedate,srd.expirydate,srd.iddocorigin, dm.docName,FORMAT(srd.issuedate, 'yyyy-dd-MM') as form_issdate,FORMAT(srd.expirydate, 'yyyy-dd-MM') as form_expdate, FORMAT(srd.issuedate, 'yyyy-MM-dd') as form_issdate_new,FORMAT(srd.expirydate, 'yyyy-MM-dd') as form_expdate_new, FORMAT(srd.issuedate, 'dd-MMM-yyyy') as form_issdate_new1,FORMAT(srd.expirydate, 'dd-MMM-yyyy') as form_expdate_new1 FROM   senderriskdocuploaddetails srd,txnriskdocuploaddetails k1 ,DocumentMaster dm WHERE  srd.srduid=k1.srduid and srd.docType=dm.docType AND srd.docIdNumber not like'%ADDTXNDOC%' AND k1.senduserid = srd.userid  AND dm.idFor='SEND') g1 ON   b.rgtn = g1.rgtn ");
			
			query.append("	LEFT JOIN ( SELECT k2.rgtn,rrd.doctype,rrd.docidnumber,rrd.issuedate,rrd.expirydate,rrd.iddocorigin, dm2.docName,FORMAT(rrd.issuedate, 'yyyy-dd-MM') as form_issdate,FORMAT(rrd.expirydate, 'yyyy-dd-MM') as form_expdate, FORMAT(rrd.issuedate, 'yyyy-MM-dd') as form_issdate_new, FORMAT(rrd.expirydate, 'yyyy-MM-dd') as form_expdate_new, FORMAT(rrd.issuedate, 'dd-MMM-yyyy') as form_issdate_new1, FORMAT(rrd.expirydate, 'dd-MMM-yyyy') as form_expdate_new1 FROM receiverRiskDocUploadDetails rrd,txnriskdocuploaddetails k2 ,DocumentMaster dm2 WHERE rrd.rrduId=k2.rrduId and rrd.docType=dm2.docType AND rrd.docIdNumber not like'%ADDTXNDOC%' AND k2.senduserid = rrd.senduserid AND dm2.idFor='RECV') g2 ON  b.rgtn = g2.rgtn,");
		}
		else {
			query.append("	LEFT JOIN ( SELECT k1.rgtn,srd.doctype,srd.docidnumber,srd.issuedate,srd.expirydate,srd.iddocorigin, dm.docName,FORMAT(srd.issuedate, 'yyyy-dd-MM') as form_issdate,FORMAT(srd.expirydate, 'yyyy-dd-MM') as form_expdate, FORMAT(srd.issuedate, 'yyyy-MM-dd') as form_issdate_new,FORMAT(srd.expirydate, 'yyyy-MM-dd') as form_expdate_new, FORMAT(srd.issuedate, 'dd-MMM-yyyy') as form_issdate_new1,FORMAT(srd.expirydate, 'dd-MMM-yyyy') as form_expdate_new1 FROM   senderriskdocuploaddetails srd,txnriskdocuploaddetails k1 ,DocumentMaster dm WHERE  srd.srduid=k1.srduid and srd.docType=dm.docType AND srd.docIdNumber not like'%ADDTXNDOC%' AND srd.ISEXPIRED = 'N' AND k1.senduserid = srd.userid  AND dm.idFor='SEND') g1 ON   b.rgtn = g1.rgtn,");
		}
		query.append("		 UserMaster ums,	");
		query.append("		Status c,					");
		query.append("		GrpCntCurSendModeProgram d,	");
		query.append("		ReceiveMode e,				");
		query.append("		AGENCYMASTER am	,			"); 
		query.append("		BRANCHMASTER bm				");		
		 
		query.append(" WHERE									");
		query.append("		a.rgtn	= b.rgtn					");
		
		query.append(" AND	b.statusCode = c.statusCode			");
		query.append("	and a.agencyId=am.AGENCYID	and a.sendGroupId=am.GROUPID			");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" and a.AGENCYID=bm.AGENCYID and a.branchid=bm.BRANCHID  and a.sendGroupId=bm.GROUPID			");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");	  
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");	
		query.append(" AND a.senduserid = ums.userId	");
		query.append(" AND a.sendGroupId = ums.groupId	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		/*if(!(loginId.equals("")))
		{
			query.append(" AND	a.sendLoginId = ?			");
			
			params.add(loginId);
			paramTypes.add(0);
		}*/
		

		try
		{
			 Logger.log("getTransactionDetails : "+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getAgencyBranchDetails(String groupId, String agencyId, String branchId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 0;
		StringBuffer query			= new StringBuffer();

		query.append(" select branchid,				");
		query.append(" branchname,					");
		query.append(" stateCode , 					");
		query.append(" MOBILE  						");	//3
		query.append(" ,IsActive  					");	//4
		query.append(" FROM							");
		query.append("	 	BranchMaster a			");
		query.append(" WHERE						");
		query.append("	   	a.GroupId		= ?		");
		query.append(" AND 	a.agencyId		= ? 	");
		query.append(" AND 	a.branchid  	= ?		");
		
		
		params.add(groupId);
		paramTypes.add(0);
		
		params.add(agencyId);
		paramTypes.add(0);
		
		params.add(branchId);
		paramTypes.add(0);
		
		try 
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getAgencyBranchDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return recordData;
	}
	
	public ArrayList getAgencyTxnHistoryDetailsList(String groupId, String bookingDateFrom, String bookingDateTo,
			String agentId, String statusCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		RGUtil rgUtil = new RGUtil();

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.sendGroupId,			");                  
		query.append("		a.sendUserId,			");	                 
		//query.append("		a.sendLoginId,			");                  
		query.append("		n.loginId,				");                  
		query.append("		a.sendRoleId,			");                  
		query.append("		a.sendCountryCode,		"); //5              
		query.append("		a.sendCurrencyCode,		");                  
		query.append("		a.recvCountryCode,		");                  
		query.append("		a.recvCurrencyCode,		");                  
		query.append("		a.sendModeCode,			");                  
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//10		// dd MMM yyyy@HH:mm
		} else {
			query.append("		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114),	"); //10
		}
		query.append("		a.sendAmount,			");                  
		query.append("		a.recvAmount,			");                  
		query.append("		a.conversionRate,		");                  
		query.append("		a.groupTxnSpread,		"); //14 //as Safety_Margin                
		query.append("		a.rgTxnSpread,			"); //15 //as Volatility_Margin           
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
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.amtArrivedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.amtArrivedDate, 114)",groupId) + ",	");
		} else {
			query.append("		CONVERT(VARCHAR, f.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), f.amtArrivedDate, 114),		"); 
		}
		query.append("		f.amtCalculated,		"); 
		query.append("		f.payAmount,			"); 
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.payDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.payDate, 114)",groupId) + ",	");
		} else {
			query.append("		CONVERT(VARCHAR, f.payDate, 106) + '@' + CONVERT(VARCHAR(5), f.payDate, 114),				"); //70  
		}		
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
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.updatedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.updatedDate, 114)",groupId) + ",	");
		} else {
			query.append("		CONVERT(VARCHAR, f.updatedDate, 106) + '@' + CONVERT(VARCHAR(5), f.updatedDate, 114),			"); 
		}
		query.append("		f.authorizedBy,			"); //83
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.authorizedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.authorizedDate, 114)",groupId) + ",	");
		} else {
			query.append("		CONVERT(VARCHAR, f.authorizedDate, 106) + '@' + CONVERT(VARCHAR(5), f.authorizedDate, 114),		"); 
		}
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
		query.append(" 		j.subStatusCode, 					");//115
		query.append(" 		j.description,	 					");//116
		query.append(" 		a.txnRefNo,	 						");//117
		query.append(" 		k.relationship,	 					");//118
		query.append(" 		a.outwardTransactionFlag,	 		");//119
		query.append(" 		a.personalMsg,	 					");//120
		query.append(" 		a.recvDob,	 						");//121
		query.append(" 		a.receiverType,	  					");//122
		query.append("		h.address1,							");//123		
		query.append(" 		f.mandateType,						");//124
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, f.riskClearDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), f.riskClearDate, 114)",groupId) + ",	");//125
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate_tz, 114)",groupId) + ",	");//126
		} else {
			query.append(" 		CONVERT(VARCHAR, f.riskClearDate, 106) + '@' + CONVERT(VARCHAR(5), f.riskClearDate, 114),	");//125
			query.append("		CONVERT(VARCHAR, a.bookingDate_tz, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate_tz, 114),	"); //126
		}		
		query.append(" 		a.pepStatus,						");//127
		query.append(" 		a.feeType,							");//128
		query.append(" 		a.enteredAmount,					");//129
		query.append(" 		a.convSendAmount,					");//130
		query.append(" 		i.channelId,						");//131
		if("HDFC".equals(groupId))
		{
			query.append(" 		a.purposedesc,					");//132
			query.append("      '',					    		");//133
			query.append("      m.programName,					");//134
			query.append(" 		'',								");//135
			query.append("      '',								");//136
		}
		else
		{
			query.append(" 		p.purpose,							");//132
			query.append("      p.purposeCode,					    ");//133
			query.append("      m.programName,					    ");//134
			query.append(" 		sp.subPurposeCode,					");//135
			query.append("      sp.subPurpose,						");//136
		}		
		query.append("      n.cif,								");//137
		query.append("      f.refundAmt,						");//138
		query.append("      f.refundFee,						");//139
		query.append("      f.totalRefundAmt,					");//140
		query.append("      a.netRateApplied,					");//141
		query.append("      a.WISETRANSACTIONDID,				");//142
		query.append("      a.QUOTEID,							");//143
		query.append("      a.wisetransactiondid,				");//144
		query.append("      a.viaTransactionId,					");//145
		query.append("      a.txnSpread1,						");//146 //as AlfaNow_Margin
		query.append("      a.txnSpread2,						");//147 //as Agent_Margin
		query.append("      k.address1	,						");//148
		query.append("      k.address2,							");//149
		query.append("      k.STATUS	,						");//150
		query.append("      a.rateexpirationtime				");//151
		query.append("      , am.AGENCYNAME						");//152
		query.append("      , a.recvBankBranch					");//153
		query.append("      , h.customerType					");//154
		query.append("      , n.Mobile							");//155
		query.append("      , case when upper(n.gender) = 'M' then 'Male' else 'Female' end sgender ");//156
		query.append("      , n.dob								");//157
		query.append("      , cc.country						");//158
		query.append("      , sd.residentialStatus				");//159
		query.append("      , srdud.docType						");//160
		query.append("      , srdud.docIdNumber					");//161
		query.append("      , srdud.issueDate					");//162
		query.append("      , srdud.EXPIRYDATE					");//163
		query.append("      , ag.AGENCYNAME						");//164
		query.append("      , bm.BRANCHNAME						");//165

		query.append("	FROM									"); 			
		query.append("		Transactions a						"); 
		query.append("			LEFT OUTER JOIN (SELECT rgtn, recordStatus, statusCode, subStatusCode, payAmount, conversionRate, conversionRateApplied FROM TransactionStatusDetails WHERE recordStatus = 'U') fu ON a.rgtn = fu.rgtn "); //AND rgtn = ?
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("			LEFT OUTER JOIN (select docType,docIdNumber,issueDate,EXPIRYDATE,userid,groupId from SenderRiskDocUploadDetails FETCH FIRST 1 rows only) srdud ON a.sendGroupId = srdud.groupId AND a.sendUserId = srdud.userid ");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("			LEFT OUTER JOIN (select docType,docIdNumber,issueDate,EXPIRYDATE,userid,groupId from SenderRiskDocUploadDetails LIMIT 1) srdud ON a.sendGroupId = srdud.groupId AND a.sendUserId = srdud.userid ");
		else
			query.append("			LEFT OUTER JOIN (select TOP 1 docType,docIdNumber,issueDate,EXPIRYDATE,userid,groupId from SenderRiskDocUploadDetails ) srdud ON a.sendGroupId = srdud.groupId AND a.sendUserId = srdud.userid ");
		
		query.append("			LEFT JOIN SENDERALTDETAILS sd ON sd.groupid = a.sendGroupId and sd.userid = a.sendUserId ");
		query.append("			LEFT JOIN Receiver k ON a.sendUserId = k.userId AND a.sendGroupId = k.groupId  AND  a.recvNickName = k.nickName			 ");
		
		if(!"HDFC".equals(groupId))
		{
			query.append("			LEFT JOIN GroupPurpose p ON a.fircPurpose = p.purposeId		"); 
			query.append("			LEFT JOIN GroupSubPurpose sp ON a.fircSubPurpose = sp.subPurposeId	");
		}
		query.append("		,role_mst b,						"); 
		query.append("		role_mst c,							"); 
		query.append("		Country d,							"); 
		query.append("		Country e,							"); 
		query.append("		TransactionStatusDetails f LEFT JOIN SubStatus j ON f.subStatusCode = j.subStatusCode,	");  
		query.append("		Status g,							"); 
		query.append("		Sender h,							"); 
		query.append("		TransactionTechnicalDetails i,		"); 
		query.append("		UserMaster n,						"); 
		query.append("		GrpCntCurSendModeProgram m			"); 
		query.append("		, AGENCYMASTER ag					"); 
		query.append("		, UserMaster um						"); 
		query.append("		, Sender sn							"); 
		query.append("		, Country cc						"); 
		// query.append("		, SENDERALTDETAILS sd				"); 
		query.append("		, BRANCHMASTER bm					"); 
		query.append("		, AGENCYMASTER am					"); 
		query.append("	WHERE									"); 
		query.append("		a.sendRoleId = b.roleId				"); 				
		query.append("	AND	a.recvRoleId = c.roleId 			");
		query.append("	AND	a.sendCountryCode = d.countryCode	"); 	
		query.append("	AND	a.recvCountryCode = e.countryCode 	"); 
		query.append("	AND	a.rgtn			= f.rgtn 			"); 
		query.append("	AND	f.statusCode	= g.statusCode 		"); 
		query.append("	AND	a.sendGroupId	= h.groupId 		"); 
		query.append("	AND	a.sendUserId	= h.userId			"); 
		query.append("	AND	a.sendLoginId	= h.loginId 		"); 
		query.append("	AND	a.rgtn			= i.rgtn	 		"); 
		query.append("	AND	a.sendGroupId	= n.groupId 		"); 
		query.append("	AND	a.sendUserId	= n.userId			"); 

		query.append("	AND	a.sendGroupId = m.groupId			"); 	
		query.append("	AND	a.sendCountryCode = m.countryCode	"); 
		query.append("	AND	a.sendCurrencyCode = m.currencyCode	"); 
		query.append("	AND	a.sendModeCode = m.sendModeCode		"); 
		query.append("	AND	a.programCode = m.programCode		"); 
		query.append("	AND a.agencyId = ag.agencyId			"); 
		// query.append("	AND a.recvLoginId = um.userId			"); 
		query.append("	AND a.agentId = um.userId			"); 
		query.append("	AND sn.citizenship = cc.countryCode		"); 
		query.append("	AND a.sendGroupId = sn.groupId AND a.sendUserId = sn.userId AND a.sendLoginId = sn.loginId		"); 
		// query.append("	AND sd.groupid = a.sendGroupId and sd.userid = a.sendUserId										"); 
		query.append("	AND a.sendGroupId = bm.GROUPID AND a.branchid = bm.BRANCHID										"); 
		query.append("	AND a.sendGroupId = am.GROUPID AND a.PROCESSINGPARTNER = cast(am.agencyid as varchar)							"); 

		query.append("	AND	f.recordStatus	= 'A'				"); 
		query.append("	AND	a.sendGroupId	= ?					"); 
		//query.append("	AND	a.rgtn			= ?					"); 
		query.append("	AND	a.agentId			= ?				"); 
		query.append("	AND	f.statusCode		= ?					"); 
		
		query.append(" AND						");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append(" a.bookingDate BETWEEN TO_DATE(? || ' 00:00', 'DD-MM-YYYY HH24:MI') AND TO_DATE(? || ' 23:59', 'DD-MM-YYYY HH24:MI') ");
		} else {
			query.append(" a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',105) and CONVERT(datetime, ? + ' 23:59',105)          ");
		}
		
		//params.add(rgtn);
		//paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(agentId);
		paramTypes.add(0);
		params.add(statusCode);
		paramTypes.add(0);
		
		params.add(bookingDateFrom);
		paramTypes.add(0);
		params.add(bookingDateTo);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log(" getTransactionDetailsList query : " + query + "\n params : " + params + "\n result : " + result.size(), "TransactionQuery.java", "TransactionQuery", null, Logger.INFO,groupId);
			
			RGUtil.decryptRowData(result, 85 ,86, 87, 38, 39, 40, 51, 52, 148 , 149,46,49,155,157);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetailsList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	
	public ArrayList getTransactionLookupList(ArrayList txnListData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String groupId = (String)txnListData.get(0);

		query.append(" SELECT distinct					");					
		query.append("		a.rgtn,	 					");// 0   
		query.append("		b.statusCode, 				");// 1   
		query.append("		c.description, 				");// 2   
		query.append("		c.userDescription,			");// 3   
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 4   
		query.append("		a.sendCountryCode,			");// 5   
		query.append("		a.sendCurrencyCode,			");// 6   
		query.append("		a.sendAmount,				");// 7   
		query.append("		a.sendModeCode,				");// 8   
		query.append("		d.programName,				");// 9   
		query.append("		a.recvNickName,				");// 10  
		query.append("		a.recvFirstName,			");// 11  
		query.append("		a.recvMiddleName,			");// 12  
		query.append("		a.recvLastName,				");// 13  
		query.append("		e.userId,					");// 14  
		query.append("		e.firstName,				");// 15  
		query.append("		e.lastName,					");// 16  
		query.append("		a.recvEmailId,				");// 17 
		query.append("		a.recvCountryCode,			");// 18
		query.append("		f.country,					");// 19
		query.append("		a.recvCurrencyCode,			");// 20
		query.append("		a.recvAmount,				");// 21
		query.append("		a.receiveModeCode,			");// 22
		query.append("		c.userDescription,			");// 23
		query.append("		b.payAmount,				");// 24
		query.append("		a.txnRefNo,					");// 25
		query.append("		a.programCode,				");// 26
		query.append("		b.serviceTaxAmt,			");// 27
		query.append("		b.eduCessTaxAmt,			");// 28
		query.append("		b.highEduCessTaxAmt,		");// 29
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 30
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 31 
		query.append("		a.conversionRate,			");// 32
		query.append("		a.NETRATEAPPLIED,			");// 33
		query.append("		a.FAVORITEFLAG,				");// 34
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 35
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 36
		query.append("		g.txnType,				    ");// 37
		query.append("		case when h.rgtn is null then 'N' else 'Y' end,	");// 38
		query.append("		h.status,				    ");// 39
		query.append("		a.payModeTypeAmount1,		");//40
		query.append("		a.payModeTypeFee1,			");//41
		query.append("		a.payModeTypeAmount2,		");//42
		query.append("		a.payModeTypeFee2,			");//43
		query.append("		a.payModeTypeAmount3,		");//44
		query.append("		a.payModeTypeFee3,			");//45
		query.append("		a.payModeTypeAmount4,		");//46
		query.append("		a.payModeTypeFee4,			");//47
		query.append("		a.payModeTypeAmount5,		");//48
		query.append("		a.payModeTypeFee5,			");//49
		query.append("		a.payModeType1,				");//50
		query.append("		a.payModeType2,				");//51
		query.append("		a.payModeType3,				");//52
		query.append("		a.payModeType4,				");//53
		query.append("		a.payModeType5,				");//54
		query.append("		a.recvBankName,				");//55
		query.append("		a.recvAccNumber,			");//56
		query.append("		a.txnAmtPayable,			");//57
		query.append("		a.recvState,				");//58
		query.append("		a.recvCity	,				");//59
		query.append("		a.totalFee	,				");//60
		query.append("		gg.displayName	,			");//61
		query.append("		a.purposedesc	,			");//62
		query.append("		a.fircPurpose	,			");//63
		query.append("		a.enteredAmount	,			");//64
		query.append("		gg.sourceOfFund	,			");//65

		if(((String)txnListData.get(0)).equals("ALN"))
			query.append("		sp.isSubPurposeDefine,		");//66
		else
			query.append("		'',		");//66
		
		query.append("		a.bookingDate		");//67
		query.append("		, a.recvAddress		");//68
		query.append("		, a.recvMobileNo	");//69
		query.append("		, b.subStatusCode	");//70
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		, (select description from SubStatus where subStatusCode = b.subStatusCode and isActive = 'Y' FETCH FIRST 1 rows only)	");//71
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		, (select description from SubStatus where subStatusCode = b.subStatusCode and isActive = 'Y' LIMIT 1)	");//71
		else
			query.append("		, (select TOP 1 description from SubStatus where subStatusCode = b.subStatusCode and isActive = 'Y')	");//71
		
		query.append("		, sendUserId		");//72
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		, ( select gp3.purposeCode from GroupPurpose gp3 where gp3.groupId = a.sendGroupId and gp3.purposeid = a.fircPurpose and gp3.isActive = 'Y' FETCH FIRST 1 rows only)	");//73
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		, ( select gp3.purposeCode from GroupPurpose gp3 where gp3.groupId = a.sendGroupId and gp3.purposeid = a.fircPurpose and gp3.isActive = 'Y' LIMIT 1)	");//73
		else
			query.append("		, ( select TOP 1 gp3.purposeCode from GroupPurpose gp3 where gp3.groupId = a.sendGroupId and gp3.purposeid = a.fircPurpose and gp3.isActive = 'Y' )	");//73
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		, (select st3.state from State st3 where  a.recvState = st3.stateCode and a.recvCountryCode=st3.countryCode FETCH FIRST 1 rows only) 	");//74
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		, (select st3.state from State st3 where  a.recvState = st3.stateCode and a.recvCountryCode=st3.countryCode LIMIT 1) 	");//74
		else	
			query.append("		, (select TOP 1 st3.state from State st3 where  a.recvState = st3.stateCode and a.recvCountryCode=st3.countryCode )");//74
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		, (select ct3.city from City ct3 where  a.recvCity = ct3.cityCode and a.recvState=ct3.stateCode and a.recvCountryCode=ct3.countryCode FETCH FIRST 1 rows only) 		");//75
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		, (select ct3.city from City ct3 where  a.recvCity = ct3.cityCode and a.recvState=ct3.stateCode and a.recvCountryCode=ct3.countryCode LIMIT 1) 		");//75
		else	
			query.append("		, (select TOP 1 ct3.city from City ct3 where  a.recvCity = ct3.cityCode and a.recvState=ct3.stateCode and a.recvCountryCode=ct3.countryCode) 		");//75

		query.append(" FROM								");
 		query.append("		Transactions a LEFT JOIN TransactionTechnicalDetails g ON a.rgtn = g.rgtn LEFT JOIN TxnAmtCollectionStatusDetails h ON a.rgtn = h.rgtn				"); 
		query.append("	LEFT JOIN TxnKycDtls kk LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) gg ON gg.sourceOfFund = kk.sourceOFFunds and gg.groupId =kk.groupId ON a.rgtn = kk.rgtn ,	"); 
		
		query.append("		TransactionStatusDetails b,	");  
		query.append("		Status c,					");  
		query.append("		GrpCntCurSendModeProgram d,	");  
		query.append("		Sender e,					");
		query.append("		Country f					"); 

		if(((String)txnListData.get(0)).equals("ALN"))
			query.append("		 ,GroupPurpose sp			"); 

		query.append(" WHERE							");			
		query.append("		a.rgtn	= b.rgtn			");			
		query.append(" AND	b.statusCode = c.statusCode	");			
		query.append(" AND	a.sendModeCode = d.sendModeCode		");	
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
																	
		query.append(" AND	a.sendGroupId = e.groupId	");			
		query.append(" AND	a.sendUserId = e.userId		");				
		//query.append(" AND	a.sendLoginId = e.loginId	");	
		query.append(" AND	a.recvCountryCode = f.countryCode	");	
																	
		query.append(" AND	b.recordStatus = 'A'		");			
		query.append(" AND	b.statusCode NOT IN ('203')	");	
		
		query.append(" AND	a.sendGroupId = ?			");
		//query.append(" AND	a.sendUserId = ?			");	
		query.append(" AND	a.rgtn = ?			");
		
		params.add((String)txnListData.get(0));	//groupId								
		paramTypes.add(0);											
		
		//params.add((String)txnListData.get(7)); //sendUserId									
		//paramTypes.add(0);											
						
		params.add((String)txnListData.get(2));	//rgtn									
		paramTypes.add(0);										
		
		if (!((String)txnListData.get(5)).equals("") && !((String)txnListData.get(6)).equals(""))
		{
			query.append(" AND a.bookingDate BETWEEN ? AND ? ");
			params.add((String)txnListData.get(5)+" 00:00:00");
			paramTypes.add(0);
			params.add((String)txnListData.get(6)+" 23:59:59");
			paramTypes.add(0);
		}
		
		if (!((String)txnListData.get(8)).equals(""))
		{
			query.append(" AND a.FAVORITEFLAG = ?			");
			
			params.add((String)txnListData.get(8));
			paramTypes.add(0);
		}
		
		if(((String)txnListData.get(0)).equals("ALN"))
		{
			//query.append(" AND		sp.purposeDescription = a.purposeDesc			");
			//query.append("  AND sp.purpose = a.purposeDesc					");
			query.append("  AND sp.purposeId = a.fircPurpose					");
			//query.append("  AND sp.countryCode  = a.recvCountryCode			");
			query.append("  AND sp.countryCode  = a.sendCountryCode			");
			query.append("  AND sp.groupId = a.sendGroupId					");
		}
		
		if (!((String)txnListData.get(8)).equals(""))
			query.append(" ORDER BY a.favouriteUpdatedDate DESC	");
		else		
			query.append(" ORDER BY a.bookingDate DESC			");

		try
		{
			//Logger.log("getTransactionList"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnListData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionLookupList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnListData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	
	public ArrayList getAgencyTxnHistoryDetailsList(ArrayList txnListData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String groupId = (String)txnListData.get(0);

		query.append(" SELECT distinct					");					
		query.append("		a.rgtn,	 					");// 0   
		query.append("		b.statusCode, 				");// 1   
		query.append("		c.description, 				");// 2   
		query.append("		c.userDescription,			");// 3   
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 4   
		query.append("		a.sendCountryCode,			");// 5   
		query.append("		a.sendCurrencyCode,			");// 6   
		query.append("		a.sendAmount,				");// 7   
		query.append("		a.sendModeCode,				");// 8   
		query.append("		d.programName,				");// 9   
		query.append("		a.recvNickName,				");// 10  
		query.append("		a.recvFirstName,			");// 11  
		query.append("		a.recvMiddleName,			");// 12  
		query.append("		a.recvLastName,				");// 13  
		query.append("		e.userId,					");// 14  
		query.append("		e.firstName,				");// 15  
		query.append("		e.lastName,					");// 16  
		query.append("		a.recvEmailId,				");// 17 
		query.append("		a.recvCountryCode,			");// 18
		query.append("		f.country,					");// 19
		query.append("		a.recvCurrencyCode,			");// 20
		query.append("		a.recvAmount,				");// 21
		query.append("		a.receiveModeCode,			");// 22
		query.append("		c.userDescription,			");// 23
		query.append("		b.payAmount,				");// 24
		query.append("		a.txnRefNo,					");// 25
		query.append("		a.programCode,				");// 26
		query.append("		b.serviceTaxAmt,			");// 27
		query.append("		b.eduCessTaxAmt,			");// 28
		query.append("		b.highEduCessTaxAmt,		");// 29
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 30
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 31 
		query.append("		a.conversionRate,			");// 32
		query.append("		a.NETRATEAPPLIED,			");// 33
		query.append("		a.FAVORITEFLAG,				");// 34
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 35
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 36
		query.append("		g.txnType,				    ");// 37
		query.append("		case when h.rgtn is null then 'N' else 'Y' end,	");// 38
		query.append("		h.status,				    ");// 39
		query.append("		a.payModeTypeAmount1,		");//40
		query.append("		a.payModeTypeFee1,			");//41
		query.append("		a.payModeTypeAmount2,		");//42
		query.append("		a.payModeTypeFee2,			");//43
		query.append("		a.payModeTypeAmount3,		");//44
		query.append("		a.payModeTypeFee3,			");//45
		query.append("		a.payModeTypeAmount4,		");//46
		query.append("		a.payModeTypeFee4,			");//47
		query.append("		a.payModeTypeAmount5,		");//48
		query.append("		a.payModeTypeFee5,			");//49
		query.append("		a.payModeType1,				");//50
		query.append("		a.payModeType2,				");//51
		query.append("		a.payModeType3,				");//52
		query.append("		a.payModeType4,				");//53
		query.append("		a.payModeType5,				");//54
		query.append("		a.recvBankName,				");//55
		query.append("		a.recvAccNumber,			");//56
		query.append("		a.txnAmtPayable,			");//57
		query.append("		a.recvState,				");//58
		query.append("		a.recvCity	,				");//59
		query.append("		a.totalFee	,				");//60
		query.append("		gg.displayName	,			");//61
		query.append("		a.purposedesc	,			");//62
		query.append("		a.fircPurpose	,			");//63
		query.append("		a.enteredAmount	,			");//64
		query.append("		gg.sourceOfFund	,			");//65

		if(((String)txnListData.get(0)).equals("ALN"))
			query.append("		sp.isSubPurposeDefine,		");//66
		else
			query.append("		'',				");//66
		query.append("		a.bookingDate		");//67

		query.append(" FROM								");
 		query.append("		Transactions a LEFT JOIN TransactionTechnicalDetails g ON a.rgtn = g.rgtn LEFT JOIN TxnAmtCollectionStatusDetails h ON a.rgtn = h.rgtn				"); 
		query.append("	LEFT JOIN TxnKycDtls kk LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) gg ON gg.sourceOfFund = kk.sourceOFFunds and gg.groupId =kk.groupId ON a.rgtn = kk.rgtn ,	"); 
		
		query.append("		TransactionStatusDetails b,	");  
		query.append("		Status c,					");  
		query.append("		GrpCntCurSendModeProgram d,	");  
		query.append("		Sender e,					");
		query.append("		Country f					"); 

		if(((String)txnListData.get(0)).equals("ALN"))
			query.append("		 ,GroupPurpose sp			"); 

		query.append(" WHERE							");			
		query.append("		a.rgtn	= b.rgtn			");			
		query.append(" AND	b.statusCode = c.statusCode	");			
		query.append(" AND	a.sendModeCode = d.sendModeCode		");	
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
																	
		query.append(" AND	a.sendGroupId = e.groupId	");			
		query.append(" AND	a.sendUserId = e.userId		");				
		//query.append(" AND	a.sendLoginId = e.loginId	");	
		query.append(" AND	a.recvCountryCode = f.countryCode	");	
																	
		query.append(" AND	b.recordStatus = 'A'		");			
		query.append(" AND	a.sendGroupId = ?			");
		
		//query.append(" AND	a.sendUserId = ?			");	
		//query.append(" AND	a.rgtn = ?			");
		
		query.append(" AND	a.agentId = ?			");

		
		params.add((String)txnListData.get(0));	//sendGroupId								
		paramTypes.add(0);											
		
		//params.add((String)txnListData.get(7)); //sendUserId									
		//paramTypes.add(0);											
		//params.add((String)txnListData.get(2));	//rgtn									
		//paramTypes.add(0);
		
		params.add((String)txnListData.get(9));	//agentId									
		paramTypes.add(0);										

		if (!((String)txnListData.get(4)).equals(""))
		{
			query.append(" AND b.statusCode = ?			");
			params.add((String)txnListData.get(4));
			paramTypes.add(0);
		}

		if (!((String)txnListData.get(5)).equals("") && !((String)txnListData.get(6)).equals(""))
		{
			query.append(" AND a.bookingDate BETWEEN ? AND ? ");
			params.add((String)txnListData.get(5)+" 00:00:00");
			paramTypes.add(0);
			params.add((String)txnListData.get(6)+" 23:59:59");
			paramTypes.add(0);
		}
		
			if (!((String)txnListData.get(8)).equals(""))
			{
				query.append(" AND a.FAVORITEFLAG = ?			");
				
				params.add((String)txnListData.get(8));
				paramTypes.add(0);
			}
			
			if(((String)txnListData.get(0)).equals("ALN"))
			{
				query.append(" AND		sp.purposeDescription = a.purposeDesc			");
				query.append(" AND sp.groupId = a.sendGroupId	");
			}
			
			if (!((String)txnListData.get(8)).equals(""))
				query.append(" ORDER BY a.favouriteUpdatedDate DESC	");
			else		
				query.append(" ORDER BY a.bookingDate DESC			");

		try
		{
			//Logger.log("getAgencyTxnHistoryDetailsList"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnListData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgencyTxnHistoryDetailsList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnListData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	public ArrayList getStopPaymentDetails(ArrayList isTxnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT																		");
		query.append("		a.txnRefNo,																"); //0
		query.append("		a.recvFirstName,														"); //1
		query.append("		b.statusCode,															"); //2
		query.append("		s.userDescription,														"); //3
		query.append("		a.sendCurrencyCode,														"); //4
		// query.append("		a.SENDAMOUNT,														"); //5
		query.append("		a.enteredAmount,														"); //5
		query.append("		a.RECVCURRENCYCODE,														"); //6
		query.append("		a.RECVAMOUNT,															"); //7
		query.append("      a.conversionRate,                                                      	"); //8
		query.append("      a.totalFee,                                                         	"); //9
		query.append("     FORMAT( a.bookingDate, 'dd-MM-yyyy'	)	,					         	"); //10
		query.append("      a.RGTN,									                               	"); //11
		query.append("		a.txnAmtPayable,                                                        "); //12
		query.append("		a.custTxnFee,                                                           "); //13
		query.append("		a.feeTax,                                                               "); //14
		query.append("		a.recvLastName                         ,                                "); //15
		query.append("		a.sendUserId,                                                           "); //16
		query.append("	    a.agencyId,                                                          	"); //17
		query.append("		b.subStatusCode,	                                                   	"); //18
		query.append("		a.agentId	                                               	      		"); //19
		query.append("		,a.recvAgencyId	                                               	      	"); //20
		query.append("	FROM																		");
		query.append("		TRANSACTIONS a, TRANSACTIONSTATUSDETAILS b, STATUS s					");
		query.append("	WHERE																		");
		query.append("      a.RGTN = b.RGTN	AND b.statusCode = s.statusCode							");		
		query.append("      AND b.STATUSCODE in (121,123,125,127,151,152,155,251,602,611,851,250,501,401,402,202,307,308,203) 	");
		query.append("      AND a.rgtn not in (select rgtn from TRANSACTIONSTATUSDETAILS where recordStatus='U' AND a.rgtn = b.rgtn) ");
		
		if("ALN".equalsIgnoreCase((String) isTxnData.get(0)))
			query.append("	AND	concat(b.STATUSCODE,'-',b.subStatusCode) not in('202-3089')		");
		
		query.append("		AND a.txnRefNo = ?														");


		params.add((String) isTxnData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) isTxnData.get(0));
			Logger.log("\n 14533 getStopPaymentDetails query: " + query + " params: " + params + " result: " + result.size() , "TransactionQuery.java", "stopPaymentRequestAction", null, Logger.INFO, (String)isTxnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnKycDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)isTxnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTLRAgency(String groupId, String TLRUserId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT											");
		query.append("		a.agencyid	,   							"); //0
		query.append("	 	am.isActive,		  						"); //1
		query.append("		u.userId ,   								"); //2
		query.append("		u.isLocked ,   								"); //3
		query.append("		am.ISLOCKED ,   						    	"); //4
		query.append("		u.isActive    						    	"); //5
		query.append("	FROM											");
		query.append("		agencyuser a, UserMaster u 	, agencyMaster am 				");
		query.append("	WHERE											");
	//	query.append("      a.userid = u.userId	AND u.isActive = 'Y' AND am.agencyId=a.agencyId	");	
		query.append("      a.userid = u.userId AND am.agencyId=a.agencyId	");	
		query.append("		AND a.userid = ?							");


		params.add("" + TLRUserId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 14573 getStopPaymentDetails query: " + query + " params: " + params + " result: " + result.size() , "TransactionQuery.java", "stopPaymentRequestAction", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnKycDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTLRAgencyForActiveCheck(String groupId, String TLRUserId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT											");
		query.append("		a.agencyid	,   							"); //0
		query.append("	 	am.isActive ,		  						"); //1
		query.append("		u.isActive  ,   							"); //2
		query.append("		u.isLocked  ,   							"); //3
		query.append("		am.ISLOCKED ,   						    "); //4
		query.append("		a.branchid    						    	"); //5
		query.append("	FROM											");
		query.append("		agencyuser a, UserMaster u 	, agencyMaster am 				");
		query.append("	WHERE											");
		query.append("      a.userid = u.userId AND am.agencyId=a.agencyId	");		
		query.append("		AND a.userid = ?							");


		params.add("" + TLRUserId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n *** getTLRAgencyForActiveCheck query: " + query + " params: " + params + " result: " + result.size() , "TransactionQuery.java", "stopPaymentRequestAction", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTLRAgencyForActiveCheck", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getStatusCodeDtlsCheck(String groupId, String txnRefno , String subStatusCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT b.rgtn						 ");
		query.append("	FROM transactions a,			     ");
		query.append("		 transactionstatusdetails b,	 ");
		query.append("		 status c,					     ");
		query.append("		 SubStatusMap d					 ");
		query.append("	WHERE a.rgtn = b.rgtn				 ");
		query.append("	  AND a.txnrefno = ?				 ");
		query.append("	  AND b.statusCode = c.statusCode    ");
		query.append("	  AND c.statusCode = d.statusCode	 ");
		query.append("	  AND d.subStatusCode = ?		     ");
		
		
		params.add("" + txnRefno);
		paramTypes.add(0);
		params.add("" + subStatusCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n *** getStatusCodeDtlsCheck query: " + query + " params: " + params + "\n result: " + result.size() , "TransactionQuery.java", "stopPaymentRequestAction", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusCodeDtlsCheck", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	public int modifyStopPaymentTxnStatus(String refundAmt, String refundFee, String totalRefundAmt, String statusRemarks, String rgtn, String groupId, String logInId, String commWaiver,String subStatusCode,String txnStatus)
	{  
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                 	 = new StringBuffer();
		int updResult		                     	 = -1;		

		updQry.append(" update TRANSACTIONSTATUSDETAILS		");
		updQry.append("	set 								");		 
		updQry.append("		refundAmt = ?,                  "); //0
		updQry.append("		refundFee = ?,                  "); //1
		updQry.append("		totalRefundAmt = ?,             "); //2	 
		updQry.append("		statusCode = ?,  	           	");
		updQry.append("		updatedDate = GETDATE(),		");
		updQry.append("		updatedBy = ?,					"); //3
		updQry.append("		updatedUlId = ?	,				"); //4
		if(!groupId.equals("ALN"))
			updQry.append("		statusRemarks = isnull(statusRemarks,'') + '-Cancellation Remark :'+ ?	"); //5
		else
			updQry.append("		statusRemarks = ?	"); //5
		updQry.append("	,	subStatusCode = ?				"); //6
		updQry.append("	,	recordStatus = 'A'				"); //6
		updQry.append("	where 								");
		updQry.append("		rgtn = ?						"); //7
		
		if(groupId.equals("ALN") && !txnStatus.equals("202"))
		{
			updQry.append("	AND statusCode != ?						"); //8
		}

		params.add(refundAmt);
		paramTypes.add(0);
		params.add(refundFee);
		paramTypes.add(0);
		params.add(totalRefundAmt);
		paramTypes.add(0);

		if(txnStatus.equals("202"))
		{
			params.add("202");
			paramTypes.add(0);
		}
		else{
			params.add("308");
			paramTypes.add(0);	
		}			

		params.add(logInId);
		paramTypes.add(0);
		params.add(logInId);
		paramTypes.add(0);
		params.add(statusRemarks);
		paramTypes.add(0);
		params.add(subStatusCode);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		if(groupId.equals("ALN") && !txnStatus.equals("202"))
		{
			params.add("308");
			paramTypes.add(0);		
		}

		try 
		{
			updResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log(	"\n 14602 modifyTxnStatus \n query : " + updQry + "\n params : " + params + "\n result : "+ updResult, "TransactionQuery.jsp","stopPaymentRequestAction", null, Logger.INFO);	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyTxnStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
			updResult = -1;
		}
		finally
		{
			updQry	   	   = null;
			params         = null;
			paramTypes     = null;
		}

		return updResult;
	}



	public int addRefundTxnDetails(ArrayList refundTxnInfo,String rrn, String grpId)
	{
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		            = -1;

		try
		{
			for(int x=0; x < refundTxnInfo.size()-1; x = x+14) 
			{
				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO RefundTransactionDetails (			");
				insQry.append("		 rrn					        ");//0
				insQry.append("		,rgtn			                ");//1
				insQry.append("		,sendGroupId				    ");//2
				insQry.append("		,sendUserId				        ");//3
				insQry.append("		,sendLoginId				    ");//4
				insQry.append("		,refundBookingDate				");//5
				insQry.append("		,totalRefundAmt					");//6
				insQry.append("		,comments				        ");//7
				insQry.append("		,createdBy					    ");//8
				insQry.append("     ,createdUlId                    ");//9
				insQry.append("		,createdDate					");//10
				insQry.append("		,refundChrgType					");//11
				if(grpId.equalsIgnoreCase("ALN"))
				insQry.append("		,refundSource					");//12

				insQry.append("	     ) VALUES (?,?,?,?,?,GETDATE(),?,?,?,?,GETDATE() ,? ");
				if(grpId.equalsIgnoreCase("ALN"))
					insQry.append("	       ,? ");
				insQry.append("	      )");

				params.add(""+refundTxnInfo.get(x));   //rrn								//refundTxnInfo.add(rrn);				           //0
				paramTypes.add(0);                                                              //refundTxnInfo.add(rgtn);	                   //1
				params.add(""+refundTxnInfo.get(x+1)); //rgtn                                //refundTxnInfo.add(user_info.getGroupId());     //2
				paramTypes.add(0);                                                              //refundTxnInfo.add(sendUserId);                 //3
				params.add(""+refundTxnInfo.get(x+2)); //sendGroupId                         //refundTxnInfo.add(sendLoginId);                //4
				paramTypes.add(0);                                                              //refundTxnInfo.add("");                         //5	
				params.add(""+refundTxnInfo.get(x+3)); //sendUserId                          //refundTxnInfo.add(totalRefundAmt);	           //6
				paramTypes.add(0);                                                              //refundTxnInfo.add(comments);	               //7
				params.add(""+refundTxnInfo.get(x+4)); //sendLoginId                         // //refundTxnInfo.add(user_info.getGroupId());	   //8
				paramTypes.add(0);                                                              //refundTxnInfo.add(sendUserId);	               //8
				// params.add((String)refundTxnInfo.get(x+5)); //refundBookingDate                //refundTxnInfo.add(createdUlId);	               //9
				// paramTypes.add(0);                                                           //refundTxnInfo.add("");	                       //10
				params.add(""+refundTxnInfo.get(x+6)); //totalRefundAmt                      //refundTxnInfo.add(user_info.getGroupId());	   //11
				paramTypes.add(0);                                                              //refundTxnInfo.add(updatedUlId);	               //12
				params.add(""+refundTxnInfo.get(x+7)); //comments                            //refundTxnInfo.add("");	                       //13
				paramTypes.add(0);
				params.add(""+refundTxnInfo.get(x+8)); //createdBy
				paramTypes.add(0);
				params.add(""+refundTxnInfo.get(x+9)); //createdUlId
				paramTypes.add(0);
				params.add("REFUND_WITH_CHARGES"); //REFUND_WITH_CHARGES'
				paramTypes.add(0); 
				if(grpId.equalsIgnoreCase("ALN")) {
					params.add("UNPAID_CANCEL"); //CANCEL
					paramTypes.add(0); 
				}

				quries.add(insQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				Logger.log("\n 14681 addRefundTxnDetails : \n quries : "+ quries + "\n paramsList : "+ paramsList , "TransactionQuery.java", "stopPaymentRequestAction", null, Logger.INFO, grpId);
			}

			try
			{
				// insertResult = repository.executeQuery(insQry, params, paramTypes, grpId);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, grpId);
				Logger.log("\n 14688 addRefundTxnDetails : \n quries : "+ quries + "\n paramsList : "+ paramsList + "\n insertResult : "+ insertResult, "TransactionQuery.java", "stopPaymentRequestAction", null, Logger.INFO, grpId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in addRefundTxnDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,grpId);
				insertResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in addRefundTxnDetailsAction", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL,(grpId));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}

	public ArrayList getStaleTransactionDetails(String groupId, String strTxnRefNo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append("	SELECT												");
		query.append("		a.txnRefNo,										"); //0
		query.append("		a.bookingDate,									"); //1
		query.append("		a.sendCurrencyCode,								"); //2
		query.append("		a.SENDAMOUNT,									"); //3
		query.append("		a.RECVCURRENCYCODE,								"); //4
		query.append("		a.RECVAMOUNT,									"); //5
		query.append("		a.RECVNICKNAME,									"); //6
		query.append("		a.RGTN,											"); //7
		query.append("		c.agencyName											"); //8
		query.append("	FROM												");
		query.append("		TRANSACTIONS a, TRANSACTIONSTATUSDETAILS b,AGENCYMASTER	c	");
		query.append("	WHERE												");
		query.append("      a.RGTN = b.RGTN				");		
		query.append("      AND a.agencyId = c.agencyId				");		
		query.append("      AND a.sendGroupId = c.groupId				");		
		query.append("      AND b.STATUSCODE = '205'			");

		if(strTxnRefNo != null & !strTxnRefNo.equals(""))
		{
			query.append("		AND a.txnRefNo = ?							");

			params.add(strTxnRefNo);
			paramTypes.add(0);
		}
		if(groupId.equals("ALN"))
		{
			query.append("		AND a.recvGroupId = ?							");

			params.add(groupId);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getStaleTransactionDetails query : " + query + "\n params : " + params + "\n result : " + result.size(), "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStaleTransactionDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public int modifyStaleTxnStatus(ArrayList txnData, ArrayList txnSatusData, String groupId, String logInId)
	{  
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                 	 = new StringBuffer();
		int insertResult		                     = -1;		

		try
		{
			for(int i=0; txnData.size() > i; i++)
			{
				updQry.append(" update TRANSACTIONSTATUSDETAILS		");
				updQry.append("	set 								");
				updQry.append("		statusCode = ?, 				");
				updQry.append("		updatedBy = ?,					");
				updQry.append("		updatedDate = GETDATE()			");
				updQry.append("	where 								");
				updQry.append("		rgtn = ?						");

				params.add((String)txnSatusData.get(i));
				paramTypes.add(0);
				params.add(logInId);
				paramTypes.add(0);
				params.add((String)txnData.get(i));
				paramTypes.add(0);

				try 
				{
					insertResult = repository.executeQuery(updQry, params, paramTypes, groupId);
					Logger.log(	"modifyRefundTxnStatus result: "+ insertResult, "TransactionQuery.java","TransactionQuery", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in modifyRefundTxnStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyRefundTxnStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry	   = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	}

	public String generateRRN(String sendGroupId, String selectedAgencyId)
	{

		String rrn="";
		String date;
		SimpleDateFormat    formatter = new SimpleDateFormat("yyyy-MM-dd");
		Date date1 = new Date();
		formatter = new SimpleDateFormat("yyMMdd");
		date = formatter.format(date1); 

		String randomId=randomString(8);
		//rrn="ALN"+selectedAgencyId+date+randomId;
		rrn=date+selectedAgencyId+randomId;
		rrn = rrn.replaceAll("\\s","");

		// Logger.log("rrn in generateRRN : "+rrn, "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);

		return rrn;
	}

	public String randomString(int len) {
		//	Capital O and small l  and 0 and 1 removed to avoid confusion for user						
		String ranAlphabets = "abcdefghijkmnopqrstuvwxyz";
		String ranAlphabetsCaps = "ABCDEFGHIJKLMNPQRSTUVWXYZ";
		// Capital O and small l and 0 and 1 removed to avoid confusion for user
		String ranAlphabetsNum = "ABCDEFGHIJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
		String ranSpecial = "@#$%^&+=";
		//String ranNum 			= "23456789";
		String ranNum = "0123456789";

		java.security.SecureRandom random = new java.security.SecureRandom();

		StringBuilder finalRanString = new StringBuilder(len);

		for (int i = 0; i < len; i++) {

			switch (i) {
			case 0: // ranAlphabets
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 1: // ranNum
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 2: // ranAlphabets
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 3: // ranAlphabetsCaps
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 4: // ranAlphabets
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 5: // ranAlphabetsNum
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 6: // ranSpecial
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 7: // ranAlphabetsNum
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 8: // ranAlphabets
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 9: // ranAlphabetsNum
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 10: // ranAlphabets
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			}

		}

		return finalRanString.toString();
	}
	

public LinkedHashMap<String,String> processRejRefundTxn(ArrayList rejRefData, String strGroupId, HashMap<String,String> rgtnDeductMap)
	{
		LinkedHashMap<String,String> resultMap		 = new LinkedHashMap<String,String>();
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry				= new StringBuffer();
		StringBuffer insQry		        = new StringBuffer();
		int updResult				= -1;
		
		try
		{
			if(null != rejRefData && rejRefData.size() > 0)
			{
				for(int i=0; i < rejRefData.size(); i++)
				{
					ArrayList txnData = (ArrayList)rejRefData.get(i);
					Logger.log("Proccessing started for :"+txnData+":" , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
					
					String rgtnD = (String)txnData.get(7);
					String deductFlag = rgtnDeductMap.get(rgtnD) == null ? "" : rgtnDeductMap.get(rgtnD);
					Logger.log("Deduction status for rgtn :"+rgtnD+": and deductFlag :"+deductFlag+": and strGroupId :"+strGroupId+":" , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
					
					String txnRefNo = (String)txnData.get(8);
					int insUpdResult = -1;
					
					String fromStatusCode = (String)txnData.get(14);
					
					//update balance and txn status and add statement entry
					
					if("PSG".equals(strGroupId) && ("121".equals(fromStatusCode) || "123".equals(fromStatusCode) || "125".equals(fromStatusCode)))
					{
						//no need to deduct balance
					}
					else
					{	
						updQry		= new StringBuffer();
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						updQry.append("	Update GroupAgentBalance SET					");
						updQry.append(" 	currentBalance = currentBalance + ?,		");
						
						if("ALN".equals(strGroupId))
						{
							if("Y".equals(deductFlag))
							{
								updQry.append("   	availableBalance = availableBalance + ?,    ");
							}
							else
							{
								//no need to add availableBalance as availableBalance was not deducted for it
							}
						}
						else
						{
							updQry.append("   	availableBalance = availableBalance + ?,    ");
						}
						
						updQry.append("   	claimType = ?,     							");
						updQry.append("   	remarks = ?,   								");
						updQry.append("   	cancellactionRemarks = ?,   				");
						updQry.append("   	updatedBy = ?,	     						");
						updQry.append("   	updatedDate = GETDATE(), 				");
						updQry.append("   	branchId = ?, 								");
						updQry.append("   	agentId = ?					 				");
						updQry.append("	WHERE 	    									");
						updQry.append("	  	groupId	 = ?    							");
						updQry.append("	AND agencyId = ?    							");
						//updQry.append("	AND countryCode = ?    							");
						updQry.append("	AND currencyCode = ?   							");
						
						params.add((String)txnData.get(12));//currentBalance
						paramTypes.add(0);
						
						if("ALN".equals(strGroupId))
						{
							if("Y".equals(deductFlag))
							{
								params.add((String)txnData.get(12));//availableBalance
								paramTypes.add(0);
							}
							else
							{
								//no need to add availableBalance as availableBalance was not deducted for it
							}
						}
						else
						{
							params.add((String)txnData.get(12));//availableBalance
							paramTypes.add(0);
						}
						
						params.add((String)txnData.get(17));//claimType
						paramTypes.add(0);
						params.add((String)txnData.get(16));//remarks
						paramTypes.add(0);
						params.add((String)txnData.get(13));//cancellactionRemarks
						paramTypes.add(0);
						params.add((String)txnData.get(1));//updatedBy
						paramTypes.add(0);
						params.add((String)txnData.get(3));//branchId
						paramTypes.add(0);
						params.add((String)txnData.get(4));//agentId
						paramTypes.add(0);
						params.add((String)txnData.get(0));//groupId
						paramTypes.add(0);
						params.add((String)txnData.get(2));//agencyId
						paramTypes.add(0);
						//params.add((String)txnData.get(5));//countryCode
						//paramTypes.add(0);
						//params.add((String)txnData.get(6));//currencyCode
						params.add("USD");//currencyCode
						paramTypes.add(0);
						
						quries.add(updQry.toString());
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					updQry.append(" UPDATE	TransactionStatusDetails  SET 		");
					updQry.append("		statusCode			= ?,	            ");
					updQry.append("		statusRemarks			= ?,	            ");
					updQry.append("		updatedBy			= ?,		        ");//0
					updQry.append("		updatedDate			= GETDATE(),		");//1
					updQry.append("		refundDate			= GETDATE()	,	    ");//2
					updQry.append("		refundBy			= ?   ,      	    ");//3
					updQry.append("		recordStatus = 'A'		            ");
					updQry.append("     WHERE  rgtn = ?                         ");//4
					updQry.append("	AND	statusCode			= ?					");
						
					params.add((String)txnData.get(15)); //toStatusCode
					paramTypes.add(0);
			
					params.add((String)txnData.get(13));//statusRemarks
					paramTypes.add(0);
					params.add((String)txnData.get(1));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(1));//authorizedBy
					paramTypes.add(0);
					params.add((String)txnData.get(7));//rgtn
					paramTypes.add(0);
					params.add((String)txnData.get(14));//fromStatusCode
					paramTypes.add(0);
					
					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					if("PSG".equals(strGroupId) && ("121".equals(fromStatusCode) || "123".equals(fromStatusCode) || "125".equals(fromStatusCode)))
					{
						//no deduction so no entry
					}
					else
					{
						insQry		= new StringBuffer();
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						insQry.append(" 	INSERT INTO GroupAgentStatement (   ");
						insQry.append(" 			groupId,                 	");// 0     
						insQry.append(" 			agencyId,                	");// 1     
						insQry.append(" 			sendCountryCode,                ");// 2     
						insQry.append(" 			sendCurrencyCode,               ");// 3     
						insQry.append(" 			agentFundId,                ");// 4    
						insQry.append(" 			userId,                  	");// 5     
						insQry.append(" 			loginId,                	");// 6     
						insQry.append(" 			eventType,               	");// 7     
						insQry.append(" 			claimFlag,                  ");// 8     
						insQry.append(" 			amount,                     ");// 9     
						insQry.append(" 			canRedeem,                  ");// 10    
						insQry.append(" 			referenceId,                 ");// 11    
						insQry.append(" 			particulars,                ");// 12    
						insQry.append(" 			createdBy,                   ");// 13    
						insQry.append(" 			corrSendCountryCode,                   ");// 13    
						insQry.append(" 			corrRecvCountryCode ,                  ");// 13    
						insQry.append(" 			recvCountryCode     ,              ");// 13    
						insQry.append(" 			recvCurrencyCode    ,               ");// 13    
						insQry.append(" 			createdUlId                   ");// 13    
						
						insQry.append(" 		) VALUES (			           	"); 
						
						insQry.append(" 	    	?,				            ");//0  
						insQry.append(" 		    ?,				            ");//1
						insQry.append(" 		    ?,				            ");//2  
						insQry.append(" 		    ?,				            ");//3
						insQry.append(" 	   	    ?,				            ");//4
						insQry.append(" 		    ?,				   	        ");//5
						insQry.append(" 		    ?,				            ");//6
						insQry.append(" 		    ?,				            ");//7
						insQry.append(" 	    	?,				            ");//8
						insQry.append(" 	    	?,				            ");//9	
						insQry.append(" 		    ?,				            ");//10
						insQry.append(" 		    ?,				            ");//11 
						insQry.append(" 		    ?,				            ");//12 
						insQry.append(" 		    ?,				            ");//13
						insQry.append(" 		    ?,				            ");//14 
						insQry.append(" 		    ?,				            ");//15 
						insQry.append(" 		    ?,				            ");//16 
						insQry.append(" 		    ?,				            ");//17 
						insQry.append(" 		    ?   ) 				        ");//18
						
						params.add(strGroupId);//groupId
						paramTypes.add(0);
						params.add((String)txnData.get(2));//agencyId
						paramTypes.add(0);
						params.add((String)txnData.get(5));//countryCode
						paramTypes.add(0);
						params.add((String)txnData.get(6));//currencyCode
						paramTypes.add(0);
						params.add("");//agentFundId
						paramTypes.add(0);
						params.add((String)txnData.get(9));//userId
						paramTypes.add(0);
						params.add((String)txnData.get(10));//loginId
						paramTypes.add(0);
						params.add((String)txnData.get(18));//eventType
						paramTypes.add(0);
						params.add((String)txnData.get(17));//claimType
						paramTypes.add(0);
						params.add((String)txnData.get(12));//amount
						paramTypes.add(0);			
						params.add((String)txnData.get(19));//canRedeem
						paramTypes.add(0);
						params.add((String)txnData.get(7));//refNo
						paramTypes.add(0);
						params.add((String)txnData.get(16));//particulars
						paramTypes.add(0);
						params.add((String)txnData.get(1));//createdBy
						paramTypes.add(0);
						
						params.add((String)txnData.get(5));//createdBy
						paramTypes.add(0);
						params.add((String)txnData.get(20));//createdBy
						paramTypes.add(0);
						params.add((String)txnData.get(20));//createdBy
						paramTypes.add(0);
						params.add((String)txnData.get(21));//createdBy
						paramTypes.add(0);
						
						params.add((String)txnData.get(1));//createdBy
						paramTypes.add(0);
						
						quries.add(insQry.toString());
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					try 
					{
						Logger.log("Reject/Refund status and statement entry query Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
						
						insUpdResult = repository.executeBatch2(quries, paramsList, paramTypesList, strGroupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while updating balance, status and statement entry for txnData :"+txnData+":", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL);
						insUpdResult = -1;
					}
					
					if(insUpdResult > 0)
					{
						resultMap.put(txnRefNo, "SUCCESS");
					}
					else
					{
						resultMap.put(txnRefNo, "FAILED");
					}
					
					Logger.log("Proccessing ended for :"+txnData+": and insUpdResult :"+insUpdResult+":", "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
				}
			}
			else
			{
				Logger.log("No Records found for proccessing :"+rejRefData+":" , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in outer processRejRefundTxn", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL);
			updResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return resultMap;
	}

	public LinkedHashMap<String,String> processRejRefundTxnALN(ArrayList rejRefData, String strGroupId, HashMap<String,String> rgtnDeductMap)
	{
		LinkedHashMap<String,String> resultMap		 = new LinkedHashMap<String,String>();
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry				= new StringBuffer();
		StringBuffer insQry		        = new StringBuffer();
		int updResult				= -1;
 		com.api.remitGuru.component.util.RGUtil RGUtil = new com.api.remitGuru.component.util.RGUtil();
		   String formattedDateTz="";
			try {
				 SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				 formattedDateTz = outputFormat.format(new Date());
				}
				catch (Exception t) {
					Logger.log("Error in formatting timezone getFormatedDatetimeTz", "refundTransactionAction.java", "refundTransactionAction", t, Logger.CRITICAL, "ALN");
					 
				}
		
		try
		{
			if(null != rejRefData && rejRefData.size() > 0)
			{
				for(int i=0; i < rejRefData.size(); i++)
				{
					ArrayList txnData = (ArrayList)rejRefData.get(i);
					Logger.log("\n 15223 Proccessing started for :"+txnData+":" , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
					 String refundDateTz = RGUtil.getTzFormatedDatetime((String)txnData.get(5), formattedDateTz, (String) txnData.get(0));	

					String rgtnD = (String)txnData.get(7);
					String deductFlag = rgtnDeductMap.get(rgtnD) == null ? "" : rgtnDeductMap.get(rgtnD);
					Logger.log("\n 15228 Deduction status for rgtn :"+rgtnD+": and deductFlag :"+deductFlag+": and strGroupId :"+strGroupId+":" , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
					
					String txnRefNo = (String)txnData.get(8);
					int insUpdResult = -1;
					
					Logger.log("\n 15233 txnRefNo :"+txnRefNo , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
					
					String fromStatusCode = (String)txnData.get(14);
					
					//update balance and txn status and add statement entry
					
					if("PSG".equals(strGroupId) && ("121".equals(fromStatusCode) || "123".equals(fromStatusCode) || "125".equals(fromStatusCode)))
					{
						//no need to deduct balance
					}
					else
					{	
						updQry		= new StringBuffer();
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						/*
						updQry.append("	Update GroupAgentBalance SET					");
						updQry.append(" 	currentBalance = currentBalance + ?,		");
						
						if("ALN".equals(strGroupId))
						{
							if("Y".equals(deductFlag))
							{
								updQry.append("   	availableBalance = availableBalance + ?,    ");
							}
							else
							{
								//no need to add availableBalance as availableBalance was not deducted for it
							}
						}
						else
						{
							updQry.append("   	availableBalance = availableBalance + ?,    ");
						}
						
						updQry.append("   	claimType = ?,     							");
						updQry.append("   	remarks = ?,   								");
						updQry.append("   	cancellactionRemarks = ?,   				");
						updQry.append("   	updatedBy = ?,	     						");
						updQry.append("   	updatedDate = GETDATE(), 				");
						updQry.append("   	branchId = ?, 								");
						updQry.append("   	agentId = ?					 				");
						updQry.append("	WHERE 	    									");
						updQry.append("	  	groupId	 = ?    							");
						updQry.append("	AND agencyId = ?    							");
						//updQry.append("	AND countryCode = ?    							");
						updQry.append("	AND currencyCode = ?   							");
						
						params.add((String)txnData.get(12));//currentBalance
						paramTypes.add(0);
						
						if("ALN".equals(strGroupId))
						{
							if("Y".equals(deductFlag))
							{
								params.add((String)txnData.get(12));//availableBalance
								paramTypes.add(0);
							}
							else
							{
								//no need to add availableBalance as availableBalance was not deducted for it
							}
						}
						else
						{
							params.add((String)txnData.get(12));//availableBalance
							paramTypes.add(0);
						}
						
						params.add((String)txnData.get(17));//claimType
						paramTypes.add(0);
						params.add((String)txnData.get(16));//remarks
						paramTypes.add(0);
						params.add((String)txnData.get(13));//cancellactionRemarks
						paramTypes.add(0);
						params.add((String)txnData.get(1));//updatedBy
						paramTypes.add(0);
						params.add((String)txnData.get(3));//branchId
						paramTypes.add(0);
						params.add((String)txnData.get(4));//agentId
						paramTypes.add(0);
						params.add((String)txnData.get(0));//groupId
						paramTypes.add(0);
						params.add((String)txnData.get(2));//agencyId
						paramTypes.add(0);
						//params.add((String)txnData.get(5));//countryCode
						//paramTypes.add(0);
						//params.add((String)txnData.get(6));//currencyCode
						params.add("USD");//currencyCode
						paramTypes.add(0);
						
						quries.add(updQry.toString());
						paramsList.add(params);
						paramTypesList.add(paramTypes); */
					}
					
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					updQry.append(" UPDATE	TransactionStatusDetails  SET 		");
					updQry.append("		statusCode			= ?,	            ");
					updQry.append("		statusRemarks			= ?,	            ");
					updQry.append("		updatedBy			= ?,		        ");//0
					updQry.append("		updatedDate			= GETDATE(),		");//1
					updQry.append("		refundDate			= GETDATE()	,	    ");//2
					updQry.append("		RefundDate_tz 		=   ?,				 ");
					updQry.append("		refundBy			= ?   ,      	    ");//3
					updQry.append("		recordStatus = 'A',	 	            	");
					updQry.append("		subStatusCode = ''						 ");
					updQry.append("     WHERE  rgtn = ?                         ");//4
					updQry.append("	AND	statusCode			= ?					");
						
					params.add((String)txnData.get(15)); //toStatusCode
					paramTypes.add(0);
			
					params.add((String)txnData.get(13));//statusRemarks
					paramTypes.add(0);
					params.add((String)txnData.get(1));//updatedBy
					paramTypes.add(0);
					params.add(refundDateTz);//
					paramTypes.add(0);
					params.add((String)txnData.get(1));//authorizedBy
					paramTypes.add(0);
					//params.add((String)txnData.get(15)); //For subStatusCode
					//paramTypes.add(0);
					params.add((String)txnData.get(7));//rgtn
					paramTypes.add(0);
					params.add((String)txnData.get(14));//fromStatusCode
					paramTypes.add(0);
					
					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					updQry.append(" UPDATE	RefundTransactionDetails  SET 		");
					
					if("ORACLE".equals(SQLRepository.getDatabaseType(strGroupId)))
						updQry.append("		refundprocessingpartner			= ( select agencyid from agencyuser  where userid = ? FETCH FIRST 1 rows only),	");
					else if("POSTGRE".equals(SQLRepository.getDatabaseType(strGroupId)))
						updQry.append("		refundprocessingpartner			= ( select agencyid from agencyuser  where userid = ? LIMIT 1),	");
					else	
						updQry.append("		refundprocessingpartner			= ( select TOP 1 agencyid from agencyuser  where userid = ? ),	");
					
					if("ORACLE".equals(SQLRepository.getDatabaseType(strGroupId)))
						updQry.append("		refundprocessingbranch			= ( select branchid from agencyuser  where userid = ? FETCH FIRST 1 rows only)	");
					else if("POSTGRE".equals(SQLRepository.getDatabaseType(strGroupId)))
						updQry.append("		refundprocessingbranch			= ( select branchid from agencyuser  where userid = ? LIMIT 1)	");
					else
						updQry.append("		refundprocessingbranch			= ( select TOP 1 branchid from agencyuser  where userid = ? )	");	
					
					updQry.append(" WHERE  rgtn = ?                        	 	");//
					updQry.append(" AND sendGroupId =  ?                     	 ");//
						
					params.add((String)txnData.get(1));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(1));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(7));//rgtn
					paramTypes.add(0);
					params.add(strGroupId);//strGroupId
					paramTypes.add(0);
					
					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					ArrayList stsResult = new ArrayList();
		
					try{
						stsResult = getRefundTxnDtls(strGroupId,(String)txnData.get(7));
						
						if(stsResult != null && stsResult.size() > 0)
						{
							updQry		= new StringBuffer();
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
					
							updQry.append(" UPDATE  GroupBankDealBalance SET					");
					
							if("DEAL_AGENT".equalsIgnoreCase((String)txnData.get(24)))
							{
								updQry.append("		recvbalance 		= recvbalance + ?  ,		");
								updQry.append("		USDbalance 			= USDbalance + (? / weightedAvgRate_RecvCur)  	");
							}
							else{
								updQry.append("		prefundBalance = prefundBalance +  ?   	");
							}
							
							updQry.append("	WHERE 								");
							updQry.append("		groupId				= ?			");
							updQry.append("	AND	agencyId			= ?			");
							
							if("DEAL_AGENT".equalsIgnoreCase((String)txnData.get(24)))
							{
								updQry.append("	AND	sellingCurrencyCode	= ?			");
								updQry.append("	AND	currencyCode		= 'USD'		");
							}
											
							if("DEAL_AGENT".equalsIgnoreCase((String)txnData.get(24))) //FUNDING_TYPE
							{
								params.add((String)txnData.get(22)); //recvAmount
								paramTypes.add(0);
								params.add((String)txnData.get(22));
								paramTypes.add(0);
							}
							else{
								
								String recvUsdAmount="",rateGivAgentRate="";
								ArrayList  getRateForRateGivingAgent = new ArrayList();
								
								if( ((String)txnData.get(24)).equalsIgnoreCase("RATE_AGENT")){
												
									getRateForRateGivingAgent = getRecvProcPartnerAgentRate((String)txnData.get(0), (String)txnData.get(23), (String)txnData.get(20), (String)txnData.get(21), (String)txnData.get(48));
									Logger.log("\n 15438 RATE_AGENT getRateForRateGivingAgent : " + getRateForRateGivingAgent.size(), "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO,(String)txnData.get(0));

									if(getRateForRateGivingAgent != null && getRateForRateGivingAgent.size() > 0)
									{
										for(int y=0;y<getRateForRateGivingAgent.size();y++){
										
											String[] temp_new = (String[])getRateForRateGivingAgent.get(y);
											
											rateGivAgentRate  		= (temp_new[0] == null ? "" : temp_new[0]);
											if(!"".equals(rateGivAgentRate))
												recvUsdAmount = ""+(Double.parseDouble((String)txnData.get(22))/Double.parseDouble(rateGivAgentRate));
										}
										Logger.log("\n 15450 recvamount 2 RATE_AGENT: " + (String)txnData.get(22)+"\nrateGivAgentRate:"+rateGivAgentRate, "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO,(String)txnData.get(0));
									}
									else{
										Logger.log("\n 15453 Rate not defined in bulk update rate tool for recv agent:"+(String)txnData.get(23), "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO,(String)txnData.get(0));
									}
								}
								
								params.add(recvUsdAmount);
								paramTypes.add(0);
							}
							
							params.add((String)txnData.get(0));
							paramTypes.add(0);
							params.add((String)txnData.get(23)); //procPartner
							paramTypes.add(0);
							
							if("DEAL_AGENT".equalsIgnoreCase((String)txnData.get(24)))
							{
								params.add((String)txnData.get(21)); //recvCurrencyCode
								paramTypes.add(0);
							}

							quries.add(updQry.toString());
							paramsList.add(params);
							paramTypesList.add(paramTypes);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing :", "AccountingApiIntegrationPBC.jsp", "AccountingApiIntegrationPBC", t, Logger.CRITICAL);
					}
					
					
					if("PSG".equals(strGroupId) && ("121".equals(fromStatusCode) || "123".equals(fromStatusCode) || "125".equals(fromStatusCode)))
					{
						//no deduction so no entry
					}
					else
					{
						insQry		= new StringBuffer();
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						insQry.append(" 	INSERT INTO GroupAgentStatement (   ");
						insQry.append(" 			groupId,                 	");// 0     
						insQry.append(" 			agencyId,                	");// 1     
						insQry.append(" 			sendCountryCode,                ");// 2     
						insQry.append(" 			sendCurrencyCode,               ");// 3     
						insQry.append(" 			agentFundId,                ");// 4    
						insQry.append(" 			userId,                  	");// 5     
						insQry.append(" 			loginId,                	");// 6     
						insQry.append(" 			eventType,               	");// 7     
						insQry.append(" 			claimFlag,                  ");// 8     
						insQry.append(" 			amount,                     ");// 9     
						insQry.append(" 			canRedeem,                  ");// 10    
						insQry.append(" 			referenceId,                 ");// 11    
						insQry.append(" 			particulars,                ");// 12    
						insQry.append(" 			createdBy,                   ");// 13    
						insQry.append(" 			corrSendCountryCode,                   ");// 13    
						insQry.append(" 			corrRecvCountryCode ,                  ");// 13    
						insQry.append(" 			recvCountryCode     ,              ");// 13    
						insQry.append(" 			recvCurrencyCode    ,               ");// 13    
						insQry.append(" 			createdUlId                   ");// 13    
						
						insQry.append(" 		) VALUES (			           	"); 
						
						insQry.append(" 	    	?,				            ");//0  
						insQry.append(" 		    ?,				            ");//1
						insQry.append(" 		    ?,				            ");//2  
						insQry.append(" 		    ?,				            ");//3
						insQry.append(" 	   	    ?,				            ");//4
						insQry.append(" 		    ?,				   	        ");//5
						insQry.append(" 		    ?,				            ");//6
						insQry.append(" 		    ?,				            ");//7
						insQry.append(" 	    	?,				            ");//8
						insQry.append(" 	    	?,				            ");//9	
						insQry.append(" 		    ?,				            ");//10
						insQry.append(" 		    ?,				            ");//11 
						insQry.append(" 		    ?,				            ");//12 
						insQry.append(" 		    ?,				            ");//13
						insQry.append(" 		    ?,				            ");//14 
						insQry.append(" 		    ?,				            ");//15 
						insQry.append(" 		    ?,				            ");//16 
						insQry.append(" 		    ?,				            ");//17 
						insQry.append(" 		    ?   ) 				        ");//18
						
						params.add(strGroupId);//groupId
						paramTypes.add(0);
						params.add((String)txnData.get(2));//agencyId
						paramTypes.add(0);
						params.add((String)txnData.get(5));//countryCode
						paramTypes.add(0);
						params.add((String)txnData.get(6));//currencyCode
						paramTypes.add(0);
						params.add("");//agentFundId
						paramTypes.add(0);
						params.add((String)txnData.get(9));//userId
						paramTypes.add(0);
						params.add((String)txnData.get(10));//loginId
						paramTypes.add(0);
						params.add((String)txnData.get(18));//eventType
						paramTypes.add(0);
						params.add((String)txnData.get(17));//claimType
						paramTypes.add(0);
						params.add((String)txnData.get(12));//amount
						paramTypes.add(0);			
						params.add((String)txnData.get(19));//canRedeem
						paramTypes.add(0);
						params.add((String)txnData.get(7));//refNo
						paramTypes.add(0);
						params.add((String)txnData.get(16));//particulars
						paramTypes.add(0);
						params.add((String)txnData.get(1));//createdBy
						paramTypes.add(0);
						
						params.add((String)txnData.get(5));//createdBy
						paramTypes.add(0);
						params.add((String)txnData.get(20));//createdBy
						paramTypes.add(0);
						params.add((String)txnData.get(20));//createdBy
						paramTypes.add(0);
						params.add((String)txnData.get(21));//createdBy
						paramTypes.add(0);
						
						params.add((String)txnData.get(1));//createdBy
						paramTypes.add(0);
						
						quries.add(insQry.toString());
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					try 
					{
												
						insUpdResult = repository.executeBatch2(quries, paramsList, paramTypesList, strGroupId);
						Logger.log("\n 15584 Reject/Refund status and statement entry query Final \n Queries : "+ quries +  "  \n  paramsList : "  + paramsList + "\n insUpdResult: " + insUpdResult , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while updating balance, status and statement entry for txnData :"+txnData+":", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL);
						insUpdResult = -1;
					}
					
					try 
					{
						if("ALN".equals(strGroupId))
						{
							if(insUpdResult > 0)
							{
								int insResult43 = -1;
								insResult43 = insertTxnAccStatementDtls(strGroupId,(String)txnData.get(7),"Refund"); //groupId RGTN event
								Logger.log("\n\n 1229 insertTxnAccStatementDtls insResult43 : "+ insResult43 +  "  \n  (String)txnData.get(7) : "  + (String)txnData.get(7) , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
							
							}
						}
					}
					catch (Throwable t) 
					{
						Logger.log("\n 1236 Error while insertTxnAccStatementDtlsa :"+txnData+":", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL);
					}
					
					if(insUpdResult > 0)
					{
						resultMap.put(txnRefNo, "SUCCESS");
					}
					else
					{
						resultMap.put(txnRefNo, "FAILED");
					}
					
					Logger.log("\n 15621 Proccessing ended for :"+txnData+"\n and insUpdResult :"+insUpdResult+"\n resultMap: " + resultMap, "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
				}
			}
			else
			{
				Logger.log("\n 15626 No Records found for proccessing :"+rejRefData+":" , "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("\n 15631 Error in outer processRejRefundTxn", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL);
			updResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return resultMap;
	}

public ArrayList getRecvProcPartnerAgentRate(String groupId,String agencyId,String recvCountryCode,String recvCurrencyCode,String receiveModeCode)
{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT										");
		query.append("	 	a.currencyRate							");
		query.append(" FROM 									    ");
		query.append(" 		GroupInterimRate a 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 		");
		query.append(" 	AND	a.countryCode = ? 						");
		query.append(" 	AND	a.currencyCode = ? 						");
		query.append(" 	AND	a.recordStatus = 'A' 					");
		query.append(" 	AND	a.processingPartner = ? 				");
		query.append(" 	AND	a.receiveModeCode = ? 					");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		

		try
		{
			Logger.log("\n 15673 query : " + query + "\n params : " + params, "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("result Data : " + result.size(), "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvProcPartnerAgentRate", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
}

public ArrayList getRefundTxnDtls(String groupId, String rgtn)
{
	ArrayList result   					= new ArrayList();
	ArrayList<Object> params			= new ArrayList<Object>();
	ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
	StringBuffer query 					= new StringBuffer();

	query.append(" SELECT					");
	query.append("		a.groupId			");
	
	query.append(" FROM																					");
	query.append("		GroupBankDealDetails a			");
	
	if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		query.append("		WITH(NOLOCK)	");
	
	query.append(" WHERE				");

	query.append(" 		a.groupId = ?		");
	query.append(" 	AND	cast(a.dealrefno as varchar) = cast( ? as varchar)				");

	params.add(groupId);
	paramTypes.add(0);
	params.add(rgtn);
	paramTypes.add(0);

	try
	{
		Logger.log("\n 15719 query : " + query + "\n params : " + params, "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
		result = repository.getRepositoryItems(query, params, paramTypes, groupId);
	}
	catch(Throwable t)
	{
		Logger.log("Error in getRefundTxnDtls:", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL, groupId);
	}
	finally
	{
		query 		= null;
		params      = null;
		paramTypes  = null;
	}

	return result;
}

public ArrayList getTxnStatusALN(String groupId, String rgtn)
{
	ArrayList result   			= new ArrayList();
	ArrayList<Object> params			= new ArrayList<Object>();
	ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
	StringBuffer query 					= new StringBuffer();

	query.append(" SELECT				");
	query.append("		statuscode,		");
	query.append("		a.sendUserId,			");
	query.append("		a.sendLoginId,			");
	query.append("		c.refundChrgType,		");//3
	query.append("		a.enteredAmount,		");//4
	query.append("		a.groupTxnFee,			");//5
	query.append("		a.recvAmount,			");//6
	//query.append("		a.processingPartner,	");//7
	//query.append("		(case when b.statusCode in('204') then b.PAYOUTPROCESSINGPARTNER else a.processingPartner end),	");//7
	query.append("		(case when (b.PAYOUTPROCESSINGPARTNER is not null) then b.PAYOUTPROCESSINGPARTNER else a.processingPartner end),	");//7
	query.append("		(select FUNDING_TYPE from agencyMaster where cast(agencyId as varchar)= (case when (b.PAYOUTPROCESSINGPARTNER is not null) then b.PAYOUTPROCESSINGPARTNER else a.processingPartner end ) )		");//8
	query.append(" FROM																					");
	query.append("		transactions a,TransactionStatusDetails b,RefundTransactionDetails c			");
	
	if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		query.append("		WITH(NOLOCK)	");
	
	query.append(" WHERE				");
	query.append(" 		a.rgtn=b.rgtn		");
	query.append(" 	and	a.rgtn=c.rgtn		");
	query.append(" 	AND	a.sendgroupId = ?		");
	query.append(" 	AND	a.rgtn = ?				");

	params.add(groupId);
	paramTypes.add(0);
	params.add(rgtn);
	paramTypes.add(0);

	try
	{
		result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		Logger.log("\n 15774 query : "+query+"\n params :  "+params+"\n result:"+ result.size(), "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO,groupId);
	}
	catch(Throwable t)
	{
		Logger.log("Error in getTxnStatus:", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL, groupId);
	}
	finally
	{
		query 		= null;
		params      = null;
		paramTypes  = null;
	}

	return result;
}
	
	
	public HashMap<String,String> getTxnStatementDeductDetails(String strGroupId, ArrayList rgtnList)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		HashMap<String,String> rgtnDeductMap = new HashMap<String,String>();
		
		try
		{
			if(null != rgtnList && rgtnList.size() >0)
			{
				selectQry.append("	SELECT							"); 
				selectQry.append("		 a.referenceId,					"); //0
				selectQry.append("		 a.deductedFlag 			"); //1
				selectQry.append(" 	FROM GroupAgentStatement a		");
				selectQry.append(" 	WHERE							");	
				selectQry.append(" 		a.groupId = ?				");	
				
				params.add(strGroupId);
				paramTypes.add(0);
				
				selectQry.append(" 	AND a.referenceId IN(					");
				for(int i=0; i < rgtnList.size(); i++)
				{
					if(i == (rgtnList.size()-1))
					{
						selectQry.append("	?	)						");
					}
					else if((i+1) % 999 == 0)
					{
						selectQry.append("	?	) OR referenceId IN(				");
					}
					else
					{
						selectQry.append("	?,							");
					}
					params.add((String)rgtnList.get(i)); //refNo
					paramTypes.add(0);
				}
				selectQry.append(" 	AND a.eventType = 'TB'			");
				
				try 
				{
					Logger.log("\n 15835 selectQry :"+selectQry+": params: " + params, "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
					result = repository.getRepositoryItems(selectQry, params, paramTypes, strGroupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Error inner getTxnStatementDeductDetails", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL);	
					throw(t);					
				}
			}
			else
			{
				Logger.log("No Record found in rgtnList :"+rgtnList+":", "refundTransactionAction.jsp", "refundTransactionAction", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error outer getTxnStatementDeductDetails", "refundTransactionAction.jsp", "refundTransactionAction", t, Logger.CRITICAL);
			//throw(t);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		if(null != result && result.size() > 0)
		{
			for(int j =0; j < result.size(); j++)
			{
				String temp[] = (String[])result.get(j);
				String refNo = "", deductedFlag = "";
				
				refNo = temp[0] == null ? "" : temp[0];
				deductedFlag = temp[1] == null ? "" : temp[1];
				
				rgtnDeductMap.put(refNo, deductedFlag);
			}
			
		}
		
		return rgtnDeductMap;
	}
	
	public ArrayList getRefundTxnDetails(String sendGroupId ,String txnRefNo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		query.append(" SELECT                                              																			 ");
		query.append("		t.txnRefNo, 			                       																			 "); //0
		query.append("		tsd.rgtn,		                               																			 "); //1
		query.append("		tsd.refundAmt,                                 																			 "); //2
		query.append("		tsd.refundFee,                                 																			 "); //3
		query.append("		tsd.totalRefundAmt,                            																			 "); //4
		query.append("		tsd.statusCode,		                           																			 "); //5
		query.append("		FORMAT(tsd.updatedDate,'dd-MM-yyyy hh:mm:ss'	)	,		             												 "); //6
		query.append("		t.sendCountryCode,				               																			 "); //7
		query.append("		t.sendCurrencyCode,				               																			 "); //8
		query.append("		t.recvCountryCode,				               																			 "); //9
		query.append("		t.recvCurrencyCode,				               																			 "); //10
		query.append("		t.sendModeCode,			                       																			 "); //11
		query.append("		t.enteredAmount,				               																			     "); //12
		query.append("		FORMAT(t.bookingDate,	'dd-MM-yyyy'	)	,			                   																			 "); //13
		query.append("		t.sendUserId,				                   																			 "); //14
		query.append("		(t.enteredAmount+t.payModeTypeFee1+t.payModeTypeFee2+t.payModeTypeFee3+t.payModeTypeFee4)	,			                    "); //15
		query.append("		t.sendGroupId	,			              																				      "); //16
		query.append("		a.AGENCYNAME,				              																				      "); //17
		query.append("		b.BRANCHNAME	,			              																				      "); //18
		query.append("		t.recvAmount	,			              																				      "); //19
		query.append("		  tsd.recordStatus  ,                                                                                      				      "); //20
		query.append("		  (select loginid from usermaster where tsd.UPDATEDBY=userId and groupid='ALN') as 'Updated_By'   ,      "); //21
		query.append("		   ss.description              ,                                                                         				      "); //22 
		query.append("		   a.agencyID      ,                                                                   				      "); //23 
		query.append("		  tsd.statusRemarks    ,                                                                     				      "); //24 
		query.append("		  rt.checkerComments,                                                                         				      "); //25 
		query.append("		  t.LIMITSENDAMOUNT,                                                                         				      "); //26 
		query.append("		  t.branchId,                                                                        				      "); //27 
		query.append("		  t.agentId                                                                         				      "); //28 
					
		if("ORACLE".equals(SQLRepository.getDatabaseType(sendGroupId)))		
			query.append("		  ,(select  country from Country where countryCode = t.sendCountryCode FETCH FIRST 1 rows only) "); //29 
		else
			query.append("		  ,(select top 1 country from Country where countryCode = t.sendCountryCode)               				  "); //29 
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(sendGroupId)))
			query.append("		  ,(select country from Country where countryCode = t.recvCountryCode FETCH FIRST 1 rows only), "); //30 
		else
			query.append("		  ,(select top 1 country from Country where countryCode = t.recvCountryCode),               			"); //30 
			
		query.append("		 (select loginid from usermaster where tsd.authorizedBy=CAST(userid as varchar) and groupid='ALN') as 'Authorized_By',	"); //31
		query.append("		tsd.authorizedDate,		"); //32
		query.append("		FORMAT( tsd.updatedDate ,	'dd-MM-yyyy hh:mm:ss'	)	,	"); //33
		query.append("	FORMAT(	rt.createdDate,	'dd-MM-yyyy hh:mm:ss'	)		"); //34
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(sendGroupId)))	
			query.append("			''  as 'compliance comments',				");	 //35	
		else
		{
			query.append("	      , (SELECT top 1 th.statusRemarks FROM TransactionStatusDetailsHistory th ");		
			query.append("		   WHERE th.rgtn = tsd.rgtn and                              		");
			query.append("	       ((th.statuscode = '401' AND th.substatuscode = '01') OR (th.statuscode = '402' AND th.substatuscode = '40202') or   		");
			query.append("	      (th.statuscode = '303' AND th.substatuscode = '01'))       		");
			query.append("			ORDER BY  CASE    WHEN th.statuscode = '401' THEN 1      		");
			query.append("			WHEN th.statuscode = '303' THEN 2    ELSE 3   END)  as 'compliance comments',				");	 //35	
		}
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(sendGroupId)))	
			query.append("			''  as 'f comments',				");	 //36	
		else
		{
			query.append("(SELECT TOP 1 th.statusremarks										  ");	
		    query.append("FROM     transactionstatusdetailshistory th                             ");
		    query.append("WHERE    th.rgtn = tsd.rgtn                                             ");
		    query.append("AND (( th.statuscode = '303' AND      th.substatuscode = '01') OR       ");
			query.append("( th.statuscode = '402' AND      th.substatuscode = '40202'))           ");
		    query.append("ORDER BY CASE WHEN th.statuscode = '303' THEN 1                         ");
			query.append("WHEN th.statuscode = '402' THEN 2 ELSE 3 END) AS 'f comments'           "); 	//36	
		}
		
		
	 	query.append(" ,rt.totalRefundAmt      													");//37
		query.append(" ,t.LIMITCONVERSIONRATE      												");//38
		query.append("		, t.convSendAmount										 			");//39
		query.append("		, t.sendAmount										 				");//40
		query.append("		, t.sendRoleId										 				");//41
		query.append("		, t.sendModeCode										 			");//42
		query.append("		, t.programCode										 				");//43
		query.append("		, t.interimConversionRate											");//44
		query.append("		, t.totalspread														");//45
		query.append("		, t.recvNickName													");//46
		query.append("		, t.recvRoleId														");//47
		query.append("		, t.receiveModeCode													");//48
				
		query.append(" FROM							                       																			 ");
		query.append("		 Transactions t , TransactionStatusDetails tsd 	,AGENCYMASTER a ,BRANCHMASTER b		,status ss	,RefundTransactionDetails rt ");
		query.append(" WHERE					                           																			 ");
		query.append("		 tsd.statusCode in ('308')                     																			 ");	
		query.append("   AND t.rgtn = tsd.rgtn                             																			 ");
		query.append("  and  t.rgtn=rt.rgtn                             																			 ");
		query.append(" and tsd.rgtn=rt.rgtn                            																			 ");
		query.append("   and t.agencyId=a.AGENCYID                            																			 ");
		query.append("   and t.branchid=b.BRANCHID                            																			 ");	
		query.append("   AND tsd.recordStatus in( 'A' ,'U')                    																			 ");
		query.append("   AND t.sendGroupId = ?                      																			   ");
		query.append("   and tsd.statusCode=ss.statusCode       											"); 
		query.append("	 AND t.txnRefNo = ?                                  ");
		
		params.add(sendGroupId); //sendGroupId
		paramTypes.add(0);
		
		params.add(txnRefNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes,sendGroupId);
			Logger.log("\n 15961 getRefundTxnDetails Query: "+query+"\n Params : "+params, "refundTransaction_v1.jsp", "refundTransactionAction", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRefundTxnDetails" + query+ "\n Params : "+params, "refundTransaction_v1.jsp", "refundTransaction", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList getRateSheetList(ArrayList txnListData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String groupId = (String)txnListData.get(0);
		
		query.append("  select distinct  				");  
		query.append("  gcr.sendCountryCode,  			"); // 0
		query.append("  (select country from Country where countryCode=gcr.sendCountryCode) Send_Country,  "); // 1
		query.append("  gcr.sendCurrencyCode,  			"); // 2
		query.append("  gcr.sendModeCode,  				"); // 3
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnListData.get(0))))
			query.append("  (select  sendModeDesc from SendMode where sendModeCode = gcr.sendModeCode FETCH FIRST 1 rows only) sendModeDesc,  "); // 4
		else
			query.append("  (select top 1 sendModeDesc from SendMode where sendModeCode = gcr.sendModeCode) sendModeDesc,  "); // 4
		
		query.append("  gcr.programCode,  				"); // 5
		query.append("  acr.AGENCYID,  					"); // 6 
		query.append("  (select AGENCYNAME from AGENCYMASTER where AGENCYID=acr.AGENCYID) Send_Agent,  "); //7
		query.append("  bcr.BRANCHID,  					"); // 8 
		query.append("  (select Branchname from BRANCHMASTER where BRANCHID=bcr.BRANCHID) Send_Branch,  "); // 9
		query.append("  gcr.recvCountryCode,  			"); // 10
		query.append("  (select country from Country where countryCode=gcr.recvCountryCode) recvCountry,  "); // 11
		query.append("  gcr.recvCurrencyCode,  			"); // 12
		query.append("  gcr.RECVMODE,  					"); // 13
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnListData.get(0))))
			query.append("  (select receiveModeDesc from ReceiveMode where receiveModeCode = gcr.RECVMODE FETCH FIRST 1 rows only) receiveModeDesc,  "); // 14
		else
			query.append("  (select top 1 receiveModeDesc from ReceiveMode where receiveModeCode = gcr.RECVMODE) receiveModeDesc,  "); // 14
		
		query.append("  (select AGENCYNAME from AGENCYMASTER where AGENCYID=gcr.PROCESSINGPARTNER) Receive_Agent,  "); // 15 Receive Agent(as PROCESSINGPARTNER)
		query.append("  gcr.groupTxnSpread as Safety_Margin,  "); // 16
		query.append("  gcr.rgTxnSpread as Volatility_Margin,  "); // 17
		query.append("  gcr.txnSpread1 as AlfaNow_Margin,  		"); // 18
		query.append("  gcr.txnSpread2 as Agent_Margin, 	 	"); // 19
		query.append("  gcr.totalspread as Total_Spread,  		"); // 20
		query.append("  bcr.flatPercFlag,  						"); // 21
		query.append("  gcr.interimRecvconvRate as Agent_Weighted_avg_Rate,  "); // 22 FxRate_Receiving_Agent
		query.append("  gcr.interimRecvconvRate as Currency_Weighted_Average_Rate,  "); // 23 FX_Cost_Rate_Wtd_Avg
		query.append("  (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvcurrencycode=gcr.sendCurrencyCode) USD_eqv_Customer_Rate,  "); // 24 USD_SENDCURR_RATE
		query.append("  (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvcurrencycode=gcr.recvCurrencyCode) Send_Currency_USD_rate,  "); // 25 USD_RECVCURR_RATE
		query.append("  bcr.CONVERSIONRATE,  "); // 26 Final_Customer_Rate
		query.append("  gcr.groupConvSpread,  "); // 27
		
		query.append("  (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvcurrencycode=gcr.sendCurrencyCode) +  ");
		query.append("  (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvcurrencycode=gcr.recvCurrencyCode) Final_Customer_Rate  "); // 28
		
		query.append("  from GroupCurrencyRate gcr, AGENTCURRENCYRATE acr, BRANCHCURRENCYRATE bcr ");
		query.append("  where  								");
		query.append("  acr.groupId = ?		  				");
		query.append("  and gcr.sendCountryCode = ?  		");
		query.append("  and gcr.sendCurrencyCode = ?	  	");
		query.append("  and gcr.sendModeCode = ?	  		");
		query.append("  and gcr.programCode = ?		  		");
		query.append("  and acr.AGENCYID = ?	  			");
		query.append("  and bcr.BRANCHID = ? 	 			");
						
		
		params.add((String)txnListData.get(0));	//groupId									
		paramTypes.add(0);										
		params.add((String)txnListData.get(3));	//sendCountryCode									
		paramTypes.add(0);										
		params.add((String)txnListData.get(4));	//sendCurrencyCode									
		paramTypes.add(0);										
		params.add((String)txnListData.get(5));	//sendModeCode									
		paramTypes.add(0);	
		params.add((String)txnListData.get(6));	//programCode									
		paramTypes.add(0);		
		params.add((String)txnListData.get(7));	//AGENCYID (sendAgent)									
		paramTypes.add(0);										
		params.add((String)txnListData.get(8));	//BRANCHID (sendBranch)								
		paramTypes.add(0);	
		
		if (!((String)txnListData.get(9)).equals(""))
		{
			query.append("  and gcr.recvCountryCode = ?		  	");
			params.add((String)txnListData.get(9));	//recvCountryCode									
			paramTypes.add(0);
		}
		
		if (!((String)txnListData.get(10)).equals(""))
		{
			query.append("  and gcr.recvCurrencyCode = ?	  	");
			params.add((String)txnListData.get(10));	//recvCurrencyCode									
			paramTypes.add(0);
		}
		
		if (!((String)txnListData.get(11)).equals(""))
		{
			query.append("  and gcr.RECVMODE = ?	   			");
			params.add((String)txnListData.get(11));	//RECVMODE									
			paramTypes.add(0);
		}
		
		if (!((String)txnListData.get(12)).equals(""))
		{
			query.append("  and gcr.PROCESSINGPARTNER = ?		"); // Receive Agent(as PROCESSINGPARTNER)
			params.add((String)txnListData.get(12));	//PROCESSINGPARTNER (recvAgent)									
			paramTypes.add(0);
		}
		
		query.append("  and gcr.PROCESSINGPARTNER = acr.PROCESSINGPARTNER  	");
		query.append("  and acr.AGENCYID = bcr.AGENCYID	  	 				");
		query.append("  and gcr.SLABID = acr.SLABID  	 					");
		query.append("  and acr.SLABID = bcr.SLABID  	 					");

		
		try
		{
			Logger.log("getRateSheetList"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnListData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRateSheetList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnListData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public int addLRSPrevTxnDetails(ArrayList lrsData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int insertResult 				= -1;
		
		try
		{
			insQry.append(" INSERT INTO TransactionLimitDetails (	");
			insQry.append(" groupId,				");//0
			insQry.append(" userId,					");//1	
			insQry.append(" loginId,				");//2
			insQry.append(" sendCountryCode,		");//3
			insQry.append(" sendCurrencyCode,		");//4
			insQry.append(" countryCodeUS,			");//5
			insQry.append(" currencyCodeUS,			");//6
			insQry.append(" bookingDate,			");//7
			insQry.append(" sendAmount,				");//8
			insQry.append(" sendAmountUS,			");//9
			insQry.append(" bankName,				");//10
			insQry.append(" purpose,				");//11
			insQry.append(" sendAmtINR,				");//12
			insQry.append(" purposeCode,			");//13
			insQry.append(" createdBy,				");//14			
			insQry.append(" recvAmount,				");//14			
			insQry.append(" recvCountryCode,		");//14			
			insQry.append(" recvCurrencyCode,		");//14			
			insQry.append(" conversionRate,			");//14			
			insQry.append(" createdDate				");//15		
			insQry.append(" ) VALUES (				");
			insQry.append(" ? ,						");//0
			insQry.append(" ? ,						");//1
			insQry.append(" ? ,						");//2
			insQry.append(" ? ,						");//3
			insQry.append(" ? ,						");//4
			insQry.append(" ? ,						");//5
			insQry.append(" ?,						");//6
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)lrsData.get(0))))
				insQry.append("	TO_DATE(?,'DD-MM-YYYY HH24:MI:SS'), 	");//bookingDate
			else 
				insQry.append(" CONVERT(datetimeoffset, ?, 103),");//7
			
			insQry.append(" ? ,						");//8
			insQry.append(" ? ,						");//9
			insQry.append(" ? ,						");//10	
			insQry.append(" ? ,						");//11
			insQry.append(" ? ,						");//12
			insQry.append(" ? ,						");//13
			insQry.append(" ? ,	? ,?,?,	?,			");//14
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)lrsData.get(0))))
				insQry.append(" localtimestamp)			");//15
			else 
				insQry.append(" GETDATE() )				");//15
																																																																																		   
			params.add((String)lrsData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)lrsData.get(1));//userId
			paramTypes.add(0);	
			params.add((String)lrsData.get(1));//loginId
			paramTypes.add(0);
			params.add((String)lrsData.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)lrsData.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)lrsData.get(11));//countryCodeUS
			paramTypes.add(0);
			params.add((String)lrsData.get(12));//currencyCodeUS
			paramTypes.add(0);
			params.add((String)lrsData.get(5));//bookingDate
			paramTypes.add(0);
			params.add((String)lrsData.get(6));//sendAmount
			paramTypes.add(0);
			params.add((String)lrsData.get(9));//sendAmountUS
			paramTypes.add(0);
			params.add((String)lrsData.get(7));//bankName
			paramTypes.add(0);
			params.add((String)lrsData.get(8));//purpose
			paramTypes.add(0);
			params.add((String)lrsData.get(6));//sendAmtINR
			paramTypes.add(0);
			params.add((String)lrsData.get(10));//purposeCode
			paramTypes.add(0);
			params.add((String)lrsData.get(1));//userId
			paramTypes.add(0);
			params.add((String)lrsData.get(13));//recvAmount
			paramTypes.add(0);
			params.add((String)lrsData.get(14));//recvCountryCode
			paramTypes.add(0);
			params.add((String)lrsData.get(15));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String)lrsData.get(16));//conversionRate
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)lrsData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addLRSPrevTxnDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)lrsData.get(0));
				insertResult = -1;
			}	
		}	
		catch(Throwable t)
		{
			Logger.log("Error in addLRSPrevTxnDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)lrsData.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int modifyLRSPrevTxnDetails(ArrayList lrsUpdData)
	{
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		try
		{
			updQry.append("	UPDATE TransactionLimitDetails SET ");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)lrsUpdData.get(0))))
				updQry.append("bookingDate = to_date(?,'DD-MM-YYYY'),		");
			else 
				updQry.append("bookingDate = CONVERT(datetimeoffset,?, 103),");
			
			updQry.append(" 	sendAmount	= ?, 	");
			updQry.append(" 	sendAmountUS= ?,  	");
			updQry.append(" 	sendAmtINR	= ?,  	");
			updQry.append(" 	bankName	= ?, 	");
			updQry.append(" 	updatedBy	= ?, 	");
			updQry.append(" 	purpose		= ?, 	");
			updQry.append(" 	purposeCode	= ?, 	");
			updQry.append(" 	countryCodeUS	= ?, 	");
			updQry.append(" 	currencyCodeUS	= ?, 	");
			updQry.append(" 	recvAmount			= ?, 	");
			updQry.append(" 	recvCountryCode		= ?, 	");
			updQry.append(" 	recvCurrencyCode	= ?, 	");
			updQry.append(" 	conversionRate		= ?, 	");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)lrsUpdData.get(0))))
				updQry.append(" updateddate = localtimestamp ");
			else 
				updQry.append(" updateddate = GETDATE()		 ");

			updQry.append(" WHERE groupId	= ? 	");
			updQry.append(" AND userId		= ? 	");
			updQry.append(" AND srNo		= ? 	");
			
			params.add((String)lrsUpdData.get(2));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(3));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(6));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(3));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(4));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(1));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(7));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(8));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(9));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(10));
			paramTypes.add(0);			
			params.add((String)lrsUpdData.get(11));
			paramTypes.add(0);			
			params.add((String)lrsUpdData.get(12));
			paramTypes.add(0);			
			params.add((String)lrsUpdData.get(13));
			paramTypes.add(0);			
			params.add((String)lrsUpdData.get(14));
			paramTypes.add(0);			
			
			params.add((String)lrsUpdData.get(0));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(1));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(5));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(updQry, params, paramTypes, (String)lrsUpdData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in modifyLRSPrevTxnDetails in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)lrsUpdData.get(0));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in modifyLRSPrevTxnDetails in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)lrsUpdData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry         = null;
		}
		
		return result;
	}
	
	public int deleteLRSPrevTxnDetails(ArrayList lrsDelData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer delQry            	= new StringBuffer();
		int result 						= -1;
		
		try
		{			
			delQry.append(" DELETE FROM  TransactionLimitDetails			"); 
			delQry.append(" WHERE groupId = ? AND userId = ? AND srNo = ?	"); 
			
			params.add((String)lrsDelData.get(0));
			paramTypes.add(0);
			params.add((String)lrsDelData.get(1));
			paramTypes.add(0);
			params.add((String)lrsDelData.get(2));
			paramTypes.add(0);

			try
			{
				result = repository.executeQuery(delQry, params, paramTypes, (String)lrsDelData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in deleteLRSPrevTxnDetails in inner catch ", "TransactionQuery.jsp", "TransactionQuery", t, Logger.CRITICAL, (String)lrsDelData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteLRSPrevTxnDetails in inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)lrsDelData.get(0));
			result = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;	
			delQry      = null;
		}
		return result;
	}
	
	public ArrayList lrsTransactionList(ArrayList userData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		String checkDplicatePan = (EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+(String)userData.get(0)) == null ? "" : EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+(String)userData.get(0))).trim();
		
		query.append(" SELECT					");
		
		/*if("ORACLE".equals(SQLRepository.getDatabaseType((String)userData.get(0))))
			query.append("		to_char(bookingdate, 'dd-MM-yyyy'),		");//0
		else
			query.append("		FORMAT(bookingDate,'dd-MM-yyyy'),		");//0*/
		
		query.append("		bookingdate AS bookingDate,		");//0
		query.append("		sendAmountUS,		");//1
		query.append("		bankName,			");//2
		query.append("		srNo,				");//3
		query.append("		rgtn,				");//4
		query.append("		purpose,			");//5
		query.append("		sendAmtINR,			");//6
		query.append("		purposeCode	,		");//7
		query.append("		sendAmount,			");//8
		query.append("		countryCodeUS,		");//9
		query.append("		currencyCodeUS,		");//10
		query.append("		recvAmount,			");//11
		query.append("		recvCountryCode	,	");//12
		query.append("		recvCurrencyCode	");//13
		
		query.append("	FROM 					");
		query.append("		TransactionLimitDetails ");
		query.append("	WHERE 					");
		query.append("		groupId = ? 		");
		
		if("Y".equalsIgnoreCase(checkDplicatePan))
			query.append("	AND	userId IN (select distinct userId from Sender where uniqueIdentifierValue IN(select uniqueIdentifierValue from Sender where groupId = ? and userId = ? and uniqueIdentifierType = 'PAN' and uniqueIdentifierValue is not null) and groupId = ?)		");
		else
			query.append("	AND	userId = ?			");
				
		query.append("	AND	sendCountryCode = 'IN' ");
		query.append("	AND sendCurrencyCode = 'INR' ");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)userData.get(0))))
			query.append("	AND bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",(String)userData.get(0)) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",(String)userData.get(0)) + " ");
		else
			query.append("	AND bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",(String)userData.get(0)) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",(String)userData.get(0)) + " ");
		query.append("	AND (rgtn IS NULL OR rgtn = '') ");
				
		query.append(" UNION ALL				");
		query.append(" SELECT					");
		
		/*if("ORACLE".equals(SQLRepository.getDatabaseType((String)userData.get(0))))
			query.append("		to_char(a.bookingdate, 'dd-MM-yyyy'),		");//0
		else
			query.append("		FORMAT(a.bookingDate,'dd-MM-yyyy'),		");//0*/
		
		query.append("		a.bookingdate AS bookingDate,		");//0
		query.append("		a.sendAmountUS,		");//1
		query.append("		a.bankName,			");//2
		query.append("		a.srNo,				");//3
		query.append("		a.rgtn,				");//4
		query.append("		a.purpose,			");//5
		query.append("		a.sendAmtINR,			");//6
		query.append("		a.purposeCode	,		");//7
		query.append("		a.sendAmount,			");//8
		query.append("		a.countryCodeUS,		");//9
		query.append("		a.currencyCodeUS,		");//10
		query.append("		a.recvAmount,			");//11
		query.append("		a.recvCountryCode	,	");//12
		query.append("		a.recvCurrencyCode	");//13
		
		query.append("	FROM 					");
		query.append("		TransactionLimitDetails a,TransactionStatusDetails b ");
		query.append("	WHERE 					");
		query.append("		a.groupId = ? 		");
		
		if("Y".equalsIgnoreCase(checkDplicatePan))
			query.append("	AND	a.userId IN (select distinct userId from Sender where uniqueIdentifierValue IN(select uniqueIdentifierValue from Sender where groupId = ? and userId = ? and uniqueIdentifierType = 'PAN' and uniqueIdentifierValue is not null) and groupId = ?)		");
		else
			query.append("	AND	a.userId = ?			");
			
		query.append("	AND	a.sendCountryCode = 'IN' ");
		query.append("	AND a.sendCurrencyCode = 'INR' ");
		query.append("	AND b.recordstatus ='A' ");
		query.append("	AND a.rgtn = b.rgtn 	");
		query.append("	AND b.statusCode NOT IN ('301','302','304','307') ");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)userData.get(0))))
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",(String)userData.get(0)) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",(String)userData.get(0)) + " ");
		else
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",(String)userData.get(0)) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",(String)userData.get(0)) + " ");

		query.append("	ORDER BY bookingDate DESC ");
		
		params.add((String)userData.get(0));
		paramTypes.add(0);
				
		if("Y".equalsIgnoreCase(checkDplicatePan))
		{
			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(0));
			paramTypes.add(0);	
		}
		else
		{
			params.add((String)userData.get(1));
			paramTypes.add(0);
		}
		
		params.add((String)userData.get(2));
		paramTypes.add(0);
		params.add((String)userData.get(3));
		paramTypes.add(0);
		
		params.add((String)userData.get(0));
		paramTypes.add(0);
		
		if("Y".equalsIgnoreCase(checkDplicatePan))
		{
			params.add((String)userData.get(0));
			paramTypes.add(0);
			params.add((String)userData.get(1));
			paramTypes.add(0);
			params.add((String)userData.get(0));
			paramTypes.add(0);	
		}
		else
		{
			params.add((String)userData.get(1));
			paramTypes.add(0);
		}
		
		params.add((String)userData.get(2));
		paramTypes.add(0);
		params.add((String)userData.get(3));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)userData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in lrsTransactionList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)userData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList lrsExternalTransactionList(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result 				= new ArrayList();
		String tcsExternalAmount = "";
		
		RGUtil rgUtil = new RGUtil();
		LocalDate currentDate = LocalDate.now(); // Get current date
		int year = currentDate.getYear();

        LocalDate fromDate;
        LocalDate toDate;

        if (currentDate.getMonthValue() >= 4) {
            // If current month is April or later, we're in the FY that started this year
            fromDate = LocalDate.of(year, Month.APRIL, 1);
            toDate = LocalDate.of(year + 1, Month.MARCH, 31);
        } else {
            // If current month is Jan-Mar, we're in the FY that started last year
            fromDate = LocalDate.of(year - 1, Month.APRIL, 1);
            toDate = LocalDate.of(year, Month.MARCH, 31);
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        String fromDateStr = fromDate.format(formatter);
        String toDateStr = toDate.format(formatter);
		
		query.append(" SELECT						");
		query.append("		bookingdate AS bookingDate,		");//0
		query.append("		sendAmountUS,		");//1
		query.append("		bankName,			");//2
		query.append("		srNo,				");//3
		query.append("		rgtn,				");//4
		query.append("		purpose,			");//5
		query.append("		sendAmtINR,			");//6
		query.append("		purposeCode	,		");//7
		query.append("		sendAmount,			");//8
		query.append("		countryCodeUS,		");//9
		query.append("		currencyCodeUS,		");//10
		query.append("		recvAmount,			");//11
		query.append("		recvCountryCode	,	");//12
		query.append("		recvCurrencyCode	");//13
		query.append("	FROM 						");
		query.append("		TransactionLimitDetails ");
		query.append("	WHERE 						");
		query.append("		groupId = ? 			");
		query.append("	AND	userId = ?				");
		query.append("	AND	sendCountryCode = 'IN'	 ");
		query.append("	AND sendCurrencyCode = 'INR' ");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	AND bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		else
			query.append("	AND bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",groupId) + " ");
		query.append("	AND (rgtn IS NULL OR rgtn = '') ");
		query.append("	ORDER BY bookingDate DESC ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(fromDateStr);
		paramTypes.add(0);
		params.add(toDateStr);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in lrsTransactionList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getProcessingPartnerRefNo(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT								");
		query.append("		a.txnRefNo,						");//0
		query.append("		COALESCE(b.tfPin,m.terrapayTxnRefNo,mg.mgTxnNo,us.usiRefNo,hb.hblRefNo,hp.helloPaisaRefNo,sw.swiftxRefNo,ime.imerefno,arp.arpRefNo) as refno,	");//1
		query.append("		a.rgtn							");//2
		query.append(" FROM									");
		query.append("		Transactions a					");
		query.append("		LEFT JOIN TransfastTransactionDetails b ON a.rgtn = b.rgtn and a.sendGroupId=b.groupId	");
		query.append("		LEFT JOIN TerrapayTransactionDetails m ON a.rgtn = m.rgtn and a.sendGroupId=m.groupId	");
		query.append("		LEFT JOIN MoneygramTransactionDetails mg ON a.rgtn = mg.rgtn  and a.sendGroupId=mg.groupId ");
		query.append("		LEFT JOIN HblTransactionDetails hb ON a.rgtn = hb.rgtn  and a.sendGroupId=hb.groupId ");
		query.append("		LEFT JOIN UsiMoneyTransactionDetails us ON a.rgtn = us.rgtn  and a.sendGroupId=us.groupId ");
		query.append("		LEFT JOIN HelloPaisaTransactionDetails hp ON a.rgtn = hp.rgtn  and a.sendGroupId=hp.groupId ");
		query.append("		LEFT JOIN SwiftXTransactionDetails sw ON a.rgtn = sw.rgtn and a.sendGroupId=sw.groupId	   ");
		query.append("		LEFT JOIN imeTransactionDetails ime ON a.rgtn = ime.rgtn and a.sendGroupId=ime.groupId	   ");
		query.append("		LEFT JOIN arpTransactionDetails arp ON a.rgtn = arp.rgtn and a.sendGroupId=arp.groupId	   ");
		query.append(" WHERE									");
		query.append("		a.sendGroupId = ?					");
		query.append("		AND a.rgtn = ? 						");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	
	public ArrayList getLRSTxnDetails(ArrayList lrsTxnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		query.append(" SELECT						");
		query.append("		a.rgtn,					");//0
		query.append("		a.sendUserId,			");//1
		query.append("		a.bookingDate,			");//2
		query.append("		a.sendCountryCode,		");//3
		query.append("		a.sendCurrencyCode,		");//4
		//query.append("		a.enteredAmount,		");//5
		//query.append("		a.convSendAmount,		");//5
		query.append("		(a.NETRATEAPPLIED*a.recvAmount),	");//5
		query.append("		a.recvAmount,			");//6
		query.append("		a.conversionRate,		");//7
		query.append("		a.recvCountryCode,		");//8
		query.append("		a.recvCurrencyCode,		");//9
		query.append("		a.txnAmtPayable,		");//10
		query.append("		b.purpose,				");//11
		query.append("		b.purposeCode,			");//12
		query.append("		a.CONVERSIONRATEAPPLIED,	");//13
		query.append("		a.sendModeCode,			");//14
		query.append("		a.programCode			");//15
		query.append("	FROM 						");
		query.append("		Transactions a			");
		query.append("	LEFT JOIN GroupPurpose b	");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)lrsTxnData.get(0))))
			query.append("	ON TO_CHAR(a.fircPurpose )=TO_CHAR(b.purposeId)			");
		else
			query.append("	ON CAST(a.fircPurpose AS VARCHAR)=CAST(b.purposeId AS VARCHAR)");
		
		query.append("	WHERE 						");
		query.append("		a.sendGroupId = ? 		");
		query.append("	AND	a.sendUserId = ?		");
		query.append("	AND	a.rgtn 		= ? 		");

		params.add((String)lrsTxnData.get(0));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(1));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(2));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)lrsTxnData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getLRSTxnDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)lrsTxnData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public int addLRSTransaction(ArrayList lrsTxnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry              = new StringBuffer();
		int result                		= -1;
		
		insQry.append(" INSERT INTO TransactionLimitDetails (	");
		insQry.append(" groupId,				");//0
		insQry.append(" rgtn,					");//2
		insQry.append(" userId,					");//1	
		insQry.append(" loginId,				");//1
		insQry.append(" bookingDate,			");//5
		insQry.append(" sendCountryCode,		");//6
		insQry.append(" sendCurrencyCode,		");//7
		insQry.append(" sendAmount,				");//9
		insQry.append(" sendAmountUS,			");//9
		insQry.append(" conversionRate,			");//10
		insQry.append(" conversionRateUS,		");//10
		insQry.append(" countryCodeUS,			");//US
		insQry.append(" currencyCodeUS,			");//USD
		insQry.append(" bankName,				");//13
		insQry.append(" sendAmtINR,				");//14
		insQry.append(" purposeCode,			");//15
		insQry.append(" purpose,				");//16
		insQry.append(" createdBy,				");//17			
		insQry.append(" recvAmount,				");//18			
		insQry.append(" recvCountryCode,		");//19			
		insQry.append(" recvCurrencyCode,		");//20			
		insQry.append(" createdDate				");		
		insQry.append(" ) VALUES (				");
		insQry.append(" ? ,						");//groupId
		insQry.append(" ? ,						");//refNO
		insQry.append(" ? ,						");//userId
		insQry.append(" ? ,						");//loginId
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)lrsTxnData.get(0))))
			insQry.append("	TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SS.FF'), 		");//bookingDate
		else
			insQry.append("	?, 					");//bookingDate
		
		insQry.append(" ? ,						");//sendCountryCode
		insQry.append(" ? ,						");//sendCurrencyCode
		insQry.append(" ? ,						");//sendAmount
		insQry.append(" ? ,						");//sendAmountUS
		insQry.append(" ? ,						");//conversionRate
		insQry.append(" ? ,						");//conversionRateUS
		insQry.append(" 'US',					");//countryCodeUS
		insQry.append(" 'USD',					");//currencyCodeUS
		insQry.append(" ? ,						");//bankName
		insQry.append(" ? ,						");//sendAmtINR
		insQry.append(" ? ,						");//purposeCode
		insQry.append(" ? ,						");//purpose
		insQry.append(" ? ,	?,?,?,				");//createdBy
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)lrsTxnData.get(0))))
			insQry.append(" localtimestamp)			");//17
		else 
			insQry.append(" GETDATE() )				");//17
		
		params.add((String)lrsTxnData.get(0));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(2));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(1));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(1));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(5));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(6));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(7));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(8));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(17));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(10));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(10));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(13));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(14));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(16));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(15));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(1));
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(9));	//recvAmount
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(11)); //recvCountryCode
		paramTypes.add(0);
		params.add((String)lrsTxnData.get(12)); //recvCurrencyCode
		paramTypes.add(0);
		
		try
		{
			result = repository.executeQuery(insQry, params, paramTypes, (String)lrsTxnData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in addLRSTransaction", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)lrsTxnData.get(0));
			result =-1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry = null;
		}

		return result;
	}
	
	public ArrayList referralExtraDoclists(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		query.append(" SELECT						");
		query.append("		a.taskId,				");//0
		query.append("		a.rgtn,					");//1
		query.append("		a.groupId,				");//2
		query.append("		a.userId,				");//3
		query.append("		a.loginId,				");//4
		query.append("		a.errorComments,		");//5
		query.append("		a.fileType,				");//6
		query.append("		a.isTaskDoneFlag		");//7
		query.append("	FROM 						");
		query.append("		txnExtraInfo a, 		");
		query.append("		TransactionStatusDetails b 	");
		query.append("	WHERE 						");
		query.append("		a.rgtn = b.rgtn 		");
		if("OEQ".equals(groupId)) {
			query.append("	AND b.statusCode ='150' ");
		}
		else {
			query.append("	AND b.statusCode NOT IN('203','301','302','304','307') 	");
		}
		query.append("	AND b.recordStatus = 'A'	");
		query.append("	AND	a.groupId = ? 			");
		query.append("	AND	a.userId = ?			");
		query.append("	AND	a.isTaskDoneFlag = 'N'	");
				
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in referralExtraDoclists", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}

	public int modifyReferralExtraDoc(ArrayList lrsUpdData)
	{
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
			
		try
		{
			updQry.append(" UPDATE txnExtraInfo			");
			updQry.append(" SET fileName = ?,			");
			updQry.append(" 	comments = ?,			");
			updQry.append(" 	updatedBy = ?,			");
			updQry.append(" 	isTaskDoneFlag = 'Y',	");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)lrsUpdData.get(0))))
				updQry.append(" updateddate = localtimestamp ");
			else 
				updQry.append(" updateddate = GETDATE()		 ");
			
			updQry.append(" WHERE						");
			updQry.append("		taskId  = ?				");
			updQry.append(" AND rgtn	= ?				");
			updQry.append(" AND groupId	= ?				");
			updQry.append(" AND loginId	= ?				");
			updQry.append(" AND isTaskDoneFlag = 'N'	");
			
			params.add((String)lrsUpdData.get(2));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(3));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(1));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(5));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(4));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(0));
			paramTypes.add(0);
			params.add((String)lrsUpdData.get(1));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(updQry, params, paramTypes, (String)lrsUpdData.get(0));
				Logger.log("updateTransactionStatus : "+ updQry.toString() +  "  \n  params : "  + params+"  result: "+result , "modifyReferralExtraDoc.java", "modifyReferralExtraDoc", null, Logger.INFO, (String)lrsUpdData.get(0));

				if("OEQ".equals((String)lrsUpdData.get(0)))
				{
					 if (result > 0)
				        {
				            updateTxnStatusIfAllDocsUploaded(
				                (String) lrsUpdData.get(0), // groupId
				                (String) lrsUpdData.get(1), // userId
				                (String) lrsUpdData.get(4)  // rgtn
				            );
				        }
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in modifyReferralExtraDoc in inner catch ", "statusTrackerDtl.jsp", "modifyReferralExtraDoc", t, Logger.CRITICAL, (String)lrsUpdData.get(0));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in modifyReferralExtraDoc in inner catch ", "statusTrackerDtl.jsp", "modifyReferralExtraDoc", t, Logger.CRITICAL, (String)lrsUpdData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry         = null;
		}
		
		return result;
	}
	
	public void updateTxnStatusIfAllDocsUploaded(String groupId, String userId, String rgtn)
	{
	    ArrayList<Object> params        = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
	    StringBuffer query              = new StringBuffer();
	    int result 						= -1;
	    try
	    { 
	        int pendingDocCount = referralExtraDocCount(groupId, userId, rgtn);

	         
	        if (pendingDocCount == 0)
	        {
	            query.append(" UPDATE TransactionStatusDetails SET  ");
	            query.append("     statusCode = '101', 				");
	            query.append("     updatedBy = ?, 					");

	            if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
	                query.append(" updatedDate = localtimestamp 	");
	            else
	                query.append(" updatedDate = GETDATE()	 	 	");

	            query.append(" WHERE rgtn = ? 						");

	            params.add(userId);
	            paramTypes.add(0);

	            params.add(rgtn);
	            paramTypes.add(0);
	             
	            try
				{
	            	result=	repository.executeQuery(query, params, paramTypes, groupId);
		            Logger.log( "updateTxnStatusIfAllDocsUploaded Query : " + query.toString()+ " | params : " + params+" result : "+result,"TransactionQuery.java","modifyReferralExtraDoc",null,Logger.INFO, groupId );

				}
				catch(Throwable t)
				{
					Logger.log("Error in updateTxnStatusIfAllDocsUploaded in inner catch ", "TransactionQuery.jsp", "modifyReferralExtraDoc", t, Logger.CRITICAL, groupId);
				}
 
	        }
	    }
	    catch (Throwable t)
	    {
	        Logger.log("Error in updateTxnStatusIfAllDocsUploaded","TransactionQuery.java","TransactionQuery", t,Logger.CRITICAL,groupId);
	    }
	    finally
	    {
	        params = null;
	        paramTypes = null;
	        query = null;
	    }
	} 
	public int referralExtraDocCount(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 0;
		StringBuffer query			= new StringBuffer();

			query.append(" SELECT 																	");							 
		  query.append("        count(*)				                                            ");		 
		  query.append(" FROM txnextrainfo a                                                        ");
		  query.append(" JOIN transactions b ON a.rgtn = b.rgtn                                     ");
		  query.append(" LEFT JOIN usermaster u ON u.groupid = ? AND u.userid = a.loginid      		");
		  query.append(" WHERE a.istaskdoneflag = 'N'                                               ");
		  query.append("   AND a.groupid = ?                                                        ");
		  query.append("	AND	b.rgtn = ? 															");

		  params.add(groupId);
		  paramTypes.add(0);
		  
		  params.add(groupId);
		  paramTypes.add(0); 

		  params.add(rgtn);
		  paramTypes.add(0);
	    
	    
		try 
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);
            Logger.log( "referralExtraDocCount Query : " + query.toString()+ " | params : " + params+" result : "+recordData.size(),"TransactionQuery.java","modifyReferralExtraDoc",null,Logger.INFO, groupId );

			if(recordData != null && recordData.size() > 0)
			{
				String [] temp = (String[])recordData.get(0);
				result =Integer.parseInt(temp[0]);
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getDeliveredTxnStatusCount", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	public int updateTransactionId(ArrayList txnData) 
	{
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
			
		try
		{
			updQry.append(" UPDATE Transactions	SET			");

			if(!"".equals((String)txnData.get(2) == null ? "" : (String)txnData.get(2)))
				updQry.append(" 	partnerTransactionId = ?	");

			if(!"".equals((String)txnData.get(3) == null ? "" : (String)txnData.get(3)))
			{
				if(!"".equals((String)txnData.get(2) == null ? "" : (String)txnData.get(2)))
					updQry.append(" 	,					");
		
				updQry.append(" 	bankRefNo 		= ?,	");
				updQry.append(" 	partnerRefData 	= ?,	");
				updQry.append(" 	refCode			= ?		");
			}


			updQry.append(" WHERE							");
			updQry.append("		sendGroupId  = ?			");
			updQry.append(" AND rgtn = ?					");
			
			if(!"".equals((String)txnData.get(2) == null ? "" : (String)txnData.get(2)))
			{
				params.add((String)txnData.get(2));
				paramTypes.add(0);
			}
			
			if(!"".equals((String)txnData.get(3) == null ? "" : (String)txnData.get(3)))
			{
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				params.add((String)txnData.get(4));
				paramTypes.add(0);
				params.add((String)txnData.get(5));
				paramTypes.add(0);
			}
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(updQry, params, paramTypes, (String)txnData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionId in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)txnData.get(0));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updateTransactionId in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry         = null;
		}
		
		return result;
	}
	
	public int updateTransactionPaymentStatus(ArrayList tranData)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		try
		{
			insQry.append("	Update transactions      	");
			insQry.append(" set paymentDetails= ? 		");
			insQry.append(" where rgtn	= ? 			");
			insQry.append(" AND sendGroupId= ? 			");
			insQry.append(" AND (paymentDetails is null OR paymentDetails='') ");
			
			params.add((String)tranData.get(2));
			paramTypes.add(0);
			params.add((String)tranData.get(1));
			paramTypes.add(0);
			params.add((String)tranData.get(0));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)tranData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updatePaymentStatus() in inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)tranData.get(0));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updatePaymentStatus() in inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)tranData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}
		
	public ArrayList getTransactionDebitAdviceDtls(String groupId, String loginId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");
		query.append("		c.description, 				");
		query.append("		c.userDescription,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//4
		query.append("		a.sendCountryCode,			");//5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.sendAmount,				");//7
		query.append("		a.sendModeCode,				");
		query.append("		d.programName,				");
		query.append("		a.recvNickName,				");//10
		query.append("		a.recvFirstName,			");
		query.append("		a.recvMiddleName,			");
		query.append("		a.recvLastName,				");
		query.append("		a.recvAddress,				");
		query.append("		a.recvMobileNo,				");//15
		query.append("		a.receiveModeCode,			");
		query.append("		e.receiveModeDesc,			");
		query.append("		a.recvAccNumber,			");
		query.append("		a.recvAccType,				");
		query.append("		a.recvBankName,				");//20
		query.append("		a.recvBankBranch,			");
		query.append("		b.subStatusCode,			");
		query.append("		a.recvAmount,				");//23
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");//25
		query.append("		a.programCode,				");//26
		query.append("		a.groupTransactionId,		");//27
		query.append("		a.recvEmailId,				");//28
		query.append("		a.recvBankState,			");//29
		query.append("		a.recvNearestLogisticCity,	");//30	
		query.append("		b.payAmount,				");//31
		query.append("		b.serviceTaxAmt,			");//32
		query.append("		b.eduCessTaxAmt,			");//33
		query.append("		b.highEduCessTaxAmt,		");//34
		query.append("		a.txnRefNo,					");//35
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm			
		}
		else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm
		}
		
		query.append("		a.groupTxnFee + a.custTxnFee fee,		");//38
		query.append("		a.groupTxnFee, 				");//39
		query.append("		a.custTxnFee,				");//40
		query.append("		a.conversionRate, 			");//41
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	//42
		query.append("		a.fircPurpose,				");//43
		
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode = 'CIP' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode = 'IBTR' THEN f.bankName	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.bankName		");
		query.append("			ELSE ''											");
		query.append("		END bankName,										");//44
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//45
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bankBranch		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bankBranch	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankBranch	");
		query.append("			ELSE ''											");
		query.append("		END bankBranch,										");//46
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.traceNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.traceNo		");
		query.append("			ELSE ''											");
		query.append("		END traceNo,										");//47
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.swiftCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.swiftCode		");
		query.append("			ELSE ''											");
		query.append("		END swiftCode,										");//48
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bsbCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bsbCode		");
		query.append("			ELSE ''											");
		query.append("		END bsbCode,										");//49
		query.append("		i.achAccId,					");//50
		query.append("		a.personalMsg,				");//51
		query.append("		a.expDeliveryDate,			");//52
		query.append("		a.sendUserId,				");//53
		query.append("		b.mandateType,				");//54
		query.append("		a.purposeDesc,				");//55
		query.append("		a.interimSendAmount,		");//56
		query.append("		a.interimConversionRate,	");//57
		query.append("		j.loyaltyPts	,			");//58
		query.append("		a.sendRoleId,				");//59
		query.append("		a.agencyId,					");//60
		query.append("		a.branchId,					");//61
		query.append("		a.agentId,					");//62
		query.append("		a.interimCountryCode,		");//63
		query.append("		a.interimCurrencyCode,		");//64
		query.append("		a.conversionRate,			");//65
		query.append("		a.payModeType1	,			");//66
		query.append("		a.txnAmtPayable	,			");//67
		query.append("		a.recvState	,				");//68
		query.append("		a.recvCity	,				");//69
		query.append("		a.recvPinCode,				");//70
		query.append("		a.CONVERSIONRATEAPPLIED,	");//71
		query.append("		a.feeType,					");//72
		query.append("		a.recvMicr,					");//73
		query.append("		f.sendAccId,				");//74
		query.append("		a.fircSubPurpose,			");//75
		query.append("		a.subPurposeDesc,			");//76
		query.append("		a.fixedAmountFlag	,		");//77
		query.append("		g.displayName	,			");//78
		query.append("		a.NETRATEAPPLIED,			");//79
		query.append("		a.totalFee	,				");//80
		query.append("		g.sourceOfFund,				");//81
		query.append("		a.receiveModeCode,			");//82
		query.append("		a.pepStatus,				");//83
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//84
		query.append("		a.expDeliveryDate_tz,		");//85
		query.append("		a.enteredAmount,			");//86
		query.append("		a.convSendAmount,			");//87
		query.append("		m.txnType	,				");//88
		query.append("		gp.purposeId	,			");//89
		query.append("		gp.purpose	,				");//90
		query.append("		sp.subPurposeId	,			");//91
		query.append("		sp.subPurpose,				");//92
		query.append("		gp.purposeCode	,			");//93
		query.append("		o.sortCode	,				");//94
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" TO_CHAR((a.bookingDate_tz + interval '2' HOUR ),'YYYY-MM-DD HH24:MI:SS'), "); // Oracle
		} 
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" TO_CHAR(a.bookingDate_tz + INTERVAL '2 hour','YYYY-MM-DD HH24:MI:SS'), "); // PostgreSQL
		} 
		else {
		    query.append(" DATEADD(HOUR, 2, a.bookingDate_tz), "); // SQL Server
		}
		
		query.append("		a.dealRateI,					");//96
		query.append("		a.feeTax,					");//97
		query.append("		a.feeTaxPercentage	,		");//98
		query.append("		a.wisetransactiondid,		");//99
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR(a.bookingDate_tz,'YYYY-MM-DD HH24:MI:SS'), 		");//100		
		}
		else
		{
			query.append("	FORMAT(a.bookingDate_tz,'yyyy-MM-dd hh:mm:ss tt'), 		");//100
		}
		query.append("		a.bookingDate,				");//101
		query.append("		a.bookingDate_tz,			");//102
		query.append("		a.sendAmtBenefit,			");//103
		query.append("		a.recvAmtBenefit,			");//104
		query.append("		a.feeBenefit,				");//105
		query.append("		a.payModeType1,				");//106
		query.append("		a.payModeTypeCharges1,		");//107
		query.append("		a.payModeType2,				");//108
		query.append("		a.payModeTypeCharges2,		");//109
		query.append("		a.payModeType3,				");//110
		query.append("		a.payModeTypeCharges3,		");//111
		query.append("		a.payModeType4,				");//112
		query.append("		a.payModeTypeCharges4,		");//113
		query.append("		a.payModeType5,				");//114
		query.append("		a.payModeTypeCharges5,		");//115
		query.append("		a.payModeTypeAmount1,		");//116
		query.append("		a.payModeTypeFee1,			");//117
		query.append("		a.payModeTypeAmount2,		");//118
		query.append("		a.payModeTypeFee2,			");//119
		query.append("		a.payModeTypeAmount3,		");//120
		query.append("		a.payModeTypeFee3,			");//121
		query.append("		a.payModeTypeAmount4,		");//122
		query.append("		a.payModeTypeFee4,			");//123
		query.append("		a.payModeTypeAmount5,		");//124
		query.append("		a.payModeTypeFee5,			");//125
		query.append("		a.quoteId,					");//126
		query.append("		a.rateExpirationTime,		");//127
		query.append("		a.luluTransactionId,		");//128
		query.append("		a.bankRefNo,				");//129
		query.append("		b.amtArrivedDate,			");//130
		query.append("		b.dealUtilzeDate,			");//131
		query.append("		b.riskClearDate	,			");//132
		query.append("		a.PROCESSINGPARTNER,		");//133
		query.append("		a.QUOTEDETAILS,				");//134
		query.append("		a.RECVADDRESS2,				");//135
		query.append("		i.routingNumber,			");//136
		query.append("		a.iscomplianceApp,			");//137
		query.append("		a.complianceRuleApplied ,	");//138
		query.append("		a.viaFolioId ,				");//139
		query.append("		a.refCode 	,				");//140
		query.append("		a.backendChargesCalculated ,");//141
		query.append("		a.recvMicr, 				"); //142
		query.append("		g.displayname ,				"); //143
		query.append("		a.recvBranchId ,			"); //144
		query.append("		'' ,						"); //145
		query.append("		'' ,						"); //146
		query.append("		'' ,						"); //147
		query.append("		'',							"); //148
		query.append("		'', 						"); //149
		query.append("		u.loginId,					"); //150
		query.append("		snd.singxSenderId,			"); //151
		query.append("		rc.singXReceiverId,			"); //152
		query.append("		a.partnerRefData,			"); //153
		query.append("		'', 						"); //154 AGENCYNAME
		query.append("		'', 						"); //155 BRANCHNAME
		query.append("		'', 						"); //156 TellerName
		query.append("		'', 						"); //157 LIMITCURRENCYCODE
		query.append("		'', 						"); //158 LIMITSENDAMOUNT
		query.append("		'', 						"); //159 LIMITCONVERSIONRATE
		query.append("		u.firstName,				"); //160 middleName
		query.append("		u.middleName,				"); //161 LIMITCONVERSIONRATE
		query.append("		u.lastName,					"); //162 lastName
		query.append("		a.partnerTransactionId,		"); //163
		query.append("		a.tcsAmount,				"); //164
		query.append("		a.isTCSApplied,				"); //165
		query.append("		a.TCSTaxableAmt,			"); //166
		query.append("		a.gstAmount,				"); //167
		query.append("		a.swiftChargeType,			"); //168
		query.append("		a.paymentDetails,			"); //169
		query.append("		snd.address1,				"); //170
		query.append("		snd.address2,				"); //171
		query.append("		snd.uniqueIdentifierValue,	"); //172
		query.append("		snd.address3,				"); //173
		query.append("		snd.address4,				"); //174
		query.append("		snd.city,					"); //175
		query.append("		cct.country	,				"); //176
		query.append("		u.emailId,					"); //177
		query.append("		snd.customerType,			"); //178
		query.append("		rc.FIELD2,					"); //179
		query.append("		recvcct.country,			"); //180
		query.append("		rc.relationship	,			"); //181
		query.append("		a.luluTransactionId	,		"); //182
		query.append("		snd.luluCustomerNumber,		"); //183
		query.append("		snd.nationality,			"); //184
		
		query.append("		ts.TXNID,							"); //185				
		query.append("		ts.GROUPID,                         "); //186
		query.append("		ts.USERID,                          "); //187
		query.append("		ts.LOGINID,                         "); //188
		query.append("		ts.TXNREFNO,                        "); //189
		query.append("		ts.REFERENCENOCHR,                  "); //190
		query.append("		ts.BRANCHCHR,                       "); //191
		query.append("		ts.SOURCECODECHR,                   "); //192
		query.append("		ts.HOSTCODECHR,                     "); //193.
		query.append("		ts.USERIDCHR,                       "); //194
		query.append("		ts.MAKERDTTMCHR,                    "); //195
		query.append("		ts.AUTHIDCHR,                       "); //196
		query.append("		ts.SOURCEREFERENCECHR,              "); //197
		query.append("		ts.USERREFERENCECHR,                "); //198
		query.append("		ts.NETWORKCODECHR,                  "); //199
		query.append("		ts.PAYMENTTYPECHR,                  "); //200
		query.append("		ts.PAYMENTTXNTYPECHR,               "); //201
		query.append("		ts.TRANSFERTYPECHR,                 "); //202
		query.append("		ts.CHANNELCHR ,                     "); //203
		query.append("		ts.CUSTOMERCHR,                     "); //204
		query.append("		ts.QUEUECODECHR,                    "); //205
		query.append("		ts.STATUSCHR,                       "); //206
		query.append("		ts.ENDTOENDIDCI,                    "); //207
		query.append("		ts.INSTRUCTIONDTCI,                 "); //208
		query.append("		ts.CRVALDTCI,                       "); //209
		query.append("		ts.DRVALDTCI,                       "); //210
		query.append("		ts.ACTVNDTCI,                       "); //211
		query.append("		ts.ORIGVALDATECI,                   "); //212
		query.append("		ts.SERVICELEVELCDCI,                "); //213
		query.append("		ts.BANKOPERCDCI,                    "); //214
		query.append("		ts.ISGPICI,                         "); //215
		query.append("		ts.NM1CI,                           "); //216
		query.append("		ts.ADRLINE1CI,                      "); //217
		query.append("		ts.NMDBTRACCCI,                     "); //218
		query.append("		ts.OTHERIDCI,                       "); //219
		query.append("		ts.CCYCI,                           "); //220
		query.append("		ts.ACCOUNTCTRYCI,                   "); //221
		query.append("		ts.OTHERID2CI,                      "); //222
		query.append("		ts.CCY2CI,                          "); //223
		query.append("		ts.TRNREFNOACC,                     "); //224
		query.append("		ts.EVENTSRNOACC,                    "); //225
		query.append("		ts.AMTTAGACC,                       "); //226
		query.append("		ts.ACCCYACC,                        "); //227
		query.append("		ts.ACAMTACC,                        "); //228
		query.append("		ts.FCYAMTACC,                       "); //229
		query.append("		ts.ACBRANCHACC,                     "); //230
		query.append("		ts.ACNOACC,                         "); //231
		query.append("		ts.DRCRINDICATORACC,                "); //232
		query.append("		ts.LCYAMTACC,                       "); //233
		query.append("		ts.TRNCODEACC,                      "); //234
		query.append("		ts.ISREVERSALACC,                   "); //235
		query.append("		ts.CREATEDBY,                       "); //236
		query.append("		ts.CREATEDDATE,                     "); //237
		query.append("		ts.UPDATEDBY,                       "); //238
		query.append("		ts.UPDATEDDATE                      "); //239	
		query.append(" FROM								");
		query.append("		Transactions a				");
		query.append("			LEFT JOIN TxnCipDtls f LEFT JOIN (select sendAccId,sortcode from senderaccount) o ON f.sendAccId = o.sendAccId ON a.rgtn = f.rgtn			");
		//query.append("			LEFT JOIN TxnIbtrDtls g ON a.rgtn = g.rgtn			");
		//query.append("			LEFT JOIN TxnWireDtls h ON a.rgtn = h.rgtn			");
		query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn			");
		query.append("			LEFT JOIN TxnLoyaltyDtls j ON a.rgtn = j.rgtn		");
		query.append("			LEFT JOIN TxnKycDtls k LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) g ON g.sourceOfFund = k.sourceOFFunds and g.groupId =k.groupId ON a.rgtn = k.rgtn 		");
		query.append("			LEFT JOIN TransactionTechnicalDetails m ON a.rgtn = m.rgtn		");
		query.append("			LEFT JOIN GroupPurpose gp ON a.fircPurpose = gp.purposeId and a.purposeDesc = gp.purpose ");
		query.append("			LEFT JOIN GroupSubPurpose sp ON a.fircSubPurpose = sp.subPurposeId and a.subPurposeDesc = sp.subPurpose		");
		query.append("			LEFT JOIN usermaster u on a.sendUserId=u.userId and a.sendGroupId=u.groupId			");
		query.append("			LEFT JOIN Receiver rc ON a.recvNickName=rc.nickName AND a.recvUserId=rc.userId AND a.sendGroupId=rc.groupId	");
		query.append("			LEFT JOIN Sender snd on a.sendUserId=snd.userId and a.sendGroupId=snd.groupId			");
		query.append("			LEFT JOIN Country cct ON a.sendCountryCode=cct.countryCode							");
		query.append("			LEFT JOIN Country recvcct ON a.recvCountryCode=recvcct.countryCode,							");
		query.append("		TransactionStatusDetails b,	");
		query.append("		Status c,					");
		query.append("		GrpCntCurSendModeProgram d,	");
		query.append("		ReceiveMode e,				");
		query.append("		txnOBPMStatusDtls ts		");
		 
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND	b.statusCode = c.statusCode	");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");	  
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.txnRefNo = ts.txnRefNo	");
		query.append(" AND	a.sendGroupId=ts.groupId	");
		query.append(" AND	ts.txnStatus='S'			");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");	
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log(" getTransactionDebitAdviceDtls : "+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDebitAdviceDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList<String[]> getRgtnForVIATransactionId(ArrayList txnList) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo,				");
		query.append("		sendUserId				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append(" 		sendGroupId = ?			");
		query.append(" AND	(rgtn = ? OR txnRefNo = ? OR viaFolioId = ? OR viaTransactionId = ? OR viaTransactionUuid = ?)		");
		
		params.add( (String)txnList.get(0));
		paramTypes.add(0);		
		params.add( (String)txnList.get(1));
		paramTypes.add(0);
		params.add( (String)txnList.get(2));
		paramTypes.add(0);
		params.add( (String)txnList.get(2));
		paramTypes.add(0);
		params.add( (String)txnList.get(2));
		paramTypes.add(0);
		params.add( (String)txnList.get(2));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnList.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnForVIATransactionId", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnList.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}	
	
	public ArrayList getGroupIdFromMGRef(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT 							");
		query.append("		groupId,					");
		query.append("		rgtn						");
		query.append(" FROM								");
		query.append("		MoneygramTransactionDetails	");
		query.append(" WHERE							");
		query.append("      mgTxnNo = ? 				");
		query.append(" ORDER BY createdDate DESC		");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTpQuoteIdFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getHblTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("select 						");
		query.append("a.sendGroupId,				");
		query.append("a.sendUserId,					");
		query.append("a.rgtn,						");
		query.append("a.receiveModeCode,			");
		query.append("a.recvAmount,					");
		query.append("a.recvCurrencyCode,			");
		query.append("a.txnRefNo,					");
		query.append("b.mobile,						");//7
		query.append("a.recvAccNumber,				");//8
		query.append("a.recvAccType,				");
		query.append("a.recvBankName,				");
		query.append("a.recvMicr,					");
		query.append("a.recvMobileNo,				");//12
		query.append("b.dob,						");//13
		query.append("c.nationality ,				");
		query.append("c.uniqueIdentifierType,		");
		query.append("c.uniqueIdentifierValue,		");
		query.append("c.address1,					");//17
		query.append("c.city,						");
		query.append("c.countryCode,				");
		query.append("c.firstName,					");//20
		query.append("c.lastName,					");//21
		query.append("a.recvFirstName,				");//22
		query.append("a.recvLastName,				");//23
		query.append("a.recvNickName,				");//24
		query.append("h.purpose3,					");//25
		query.append("r.relationship3,				");//26
		query.append("a.recvCountryCode,			");//27
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//28// YYYY-MM-dd
		query.append("b.cif,						");//29
		query.append("a.convSendAmount,				");//30 convSendAmount
		query.append("a.recvUniqueIdentifierValue,	");//31
		query.append("a.sendCurrencyCode,			");//32
		query.append("b.loginId						");//33
		query.append("from 							");
		query.append("Transactions a 			 	");
		query.append("Left Join Relationship r	ON	a.recvRelationship =r.relationshipValue, ");
		query.append("UserMaster b,					");
		query.append("Sender c , 					");
		query.append("GroupPurpose h				");
		query.append("where 								");
		query.append("a.sendUserId=b.userId 				");
		query.append("AND a.sendUserId=c.userId 			");
		query.append("AND a.sendGroupId=b.groupId 			");
		query.append("AND a.sendGroupId=c.groupId			");
		query.append("AND a.sendGroupId=r.groupId			");
		query.append("AND a.sendGroupId=h.groupId			");
		query.append("AND a.fircPurpose=h.purposeId			");
		query.append("AND a.sendGroupId=? 					");
		query.append("AND a.sendUserId =? 					");
		query.append("AND a.rgtn=?							");	
		query.append("AND a.PROCESSINGPARTNER = 'HBL'		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 7,8,12,13,17,20,21,22,23);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public String getViaTxnPromo(ArrayList txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		String promoCode = EnvProperties.getPropertyValue("REPEAT_TXN_PROMO_"+(String)txnData.get(0)) == null ? "" : EnvProperties.getPropertyValue("REPEAT_TXN_PROMO_"+(String)txnData.get(0));
		//for the repeat transaction promo	
				
		query.append(" SELECT 							");
		query.append("		COUNT(*)					");
		query.append(" FROM								");
		query.append("		Transactions a,TransactionStatusDetails b	");
		query.append(" WHERE							");
		query.append("      a.rgtn = b.rgtn				");
		query.append(" AND	a.sendGroupId = ? 			");
		query.append(" AND	b.statusCode NOT IN ('301','302','307','304')		");
		query.append(" AND  a.sendUserId = ?			");
		query.append(" AND  b.recordStatus = 'A'		");
		query.append(" AND  a.sendModeCode = 'ACH'		");
		query.append(" AND  a.sendCountryCode = ?		");
		query.append(" AND  a.payModeType4 = ?			"); //check repeat promo applied or not
		query.append(" AND  DATEADD(MONTH,-6,GETDATE()) < a.bookingDate "); //within 6 months
				 
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add(promoCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));	
			
			if(null != result && result.size() > 0)
			{
				String temp[] = (String[])result.get(0);
				
				if(Integer.valueOf(temp[0] == null ? "" : temp[0]) >= 2)
					promoCode = "";
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getViaTxnPromo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return promoCode;
	}
	
	public ArrayList getTxnAdditionalDtls(ArrayList txnCorridorData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT								");
		query.append("		a.userId,						");//0
		query.append("		a.rgtn,							");//1
		query.append("		a.sofId,						");
		query.append("		a.sofName,						");
		query.append("		a.sofFirstName,					");
		query.append("		a.sofMiddleName,				");
		query.append("		a.sofLastName,					");//6
		query.append("		a.sofFullName,					");
		query.append("		a.sofaccountNo,					");
		query.append("		a.policyNo,						");
		query.append("		a.sofIdentifNo,					");//10
		query.append("		a.purposeId,					");//11
		query.append("		a.purposeName,					");
		query.append("		a.purposeFirstName,				");
		query.append("		a.purposeMiddleName,			");
		query.append("		a.purposeLastName,				");
		query.append("		a.purposeFullName,				");//16
		query.append("		a.purposeaccountNo,				");		
		query.append("		a.purposepolicyNo,				");
		query.append("		a.purposeIdentifNo				");//19
		query.append("	FROM 								");
		query.append("		TxnAdditionalDtls a				");
		query.append("	WHERE 								");
		query.append("		a.rgtn		= ?					");
		query.append("	AND	a.userId	= ?					");		

		params.add((String)txnCorridorData.get(2));
		paramTypes.add(0);
		params.add((String)txnCorridorData.get(1));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnCorridorData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getTxnAdditionalDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnCorridorData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getHelloPaisaTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("select 						");
		query.append("a.sendGroupId,				");
		query.append("a.sendUserId,					");
		query.append("a.rgtn,						");
		query.append("a.receiveModeCode,			");
		query.append("a.convSendAmount,				");//4
		query.append("a.recvCurrencyCode,			");
		query.append("a.txnRefNo,					");
		query.append("b.gender,						");//7
		query.append("a.recvAccNumber,				");//8
		query.append("a.recvAmount,					");
		query.append("a.recvBankName,				");
		query.append("a.recvMicr,					");
		query.append("a.recvMobileNo,				");//12
		query.append("b.dob,						");//13
		query.append("c.nationality ,				");//14
		query.append("a.recvUniqueIdentifierType,	");
		query.append("a.recvUniqueIdentifierValue,	");
		query.append("c.address1,					");//17 Sender Address
		query.append("c.city,						");//18 Sender City
		query.append("c.countryCode,				");//19 Sender Country
		query.append("c.firstName,					");//20 Sender First Name
		query.append("c.lastName,					");//21
		query.append("a.recvFirstName,				");//22
		query.append("a.recvLastName,				");//23
		query.append("a.recvNickName,				");//24
		query.append("h.purpose5,					");//25
		query.append("g.sourceOfFund4,				");
		query.append("c.state,						");//27
		query.append("a.recvCountryCode,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//29// YYYY-MM-dd
		query.append("b.loginId	,					");//30
		query.append("a.recvCountryCode,			");//31
		query.append("a.sendCountryCode,			");//32
		query.append("c.mobile	,					");//33
		query.append("a.sendCurrencyCode,			");//34
		query.append("c.zip	,						");//35 sender Zip
		query.append("a.recvcity,					");//36 receiver city
		query.append("a.recvstate,					");//37 receiver state
		query.append("a.recvEmailId					");//38 receiver email
		query.append("from 							");
		query.append("Transactions a 				");
		query.append("	LEFT JOIN UserMaster b ON a.sendUserId=b.userId 													");
		query.append("	LEFT JOIN GroupPurpose h ON  a.fircPurpose=h.purposeId AND a.sendGroupId=h.groupId,					");
		query.append("	TxnKYCDtls f LEFT JOIN GroupSourceOfFund g ON f.sourceOFFunds=g.sourceOfFund AND f.groupId=g.groupId, 		");
		query.append("	Sender c 							");
		query.append("where 								");
		query.append("a.rgtn=f.rgtn							");
		query.append("AND a.sendUserId=c.userId 			");
		query.append("AND a.sendGroupId=c.groupId			");
		query.append("AND a.sendGroupId=f.groupId			");
		query.append("AND a.sendGroupId=? 					");
		query.append("AND a.sendUserId =? 					");
		query.append("AND a.rgtn=?							");	
		query.append("AND a.PROCESSINGPARTNER = 'HELLOPAISA'");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 7,8,12,13,17,20,21,22,23,33,38);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHelloPaisaTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getEzRemitSessionIdFromRGTN(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT							");
		query.append("		ezRemitRefNo,				");//0
		query.append("		userId,						");//1
		query.append("		recvModeCode,				");//2
		query.append("		statusCode,					");//3
		query.append("		createdDate,				");//4
		query.append("		ezRemitTxnStatus,			");//5
		query.append("		isConfirmed,				");//6
		query.append("		rgtn,						");//7
		query.append("		benefitResponseCode,		");//8
		query.append("		i2cResponseCode,			");//9
		query.append("		benefitResultStatus	,		");//10
		query.append("		paymentStatus,				");//11
		query.append("		txnRefNo,					");//12
		query.append("		recvNickName,				");//13
		query.append("		ezrTransactionId			");//14
		query.append(" FROM								");
		query.append("		EzRemitTransactionDetails	");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND ( rgtn = ? OR ezRemitRefNo=? OR ezrTransactionId=? ) ");
		query.append(" ORDER BY createdDate DESC		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEzRemitSessionIdFromRGTN", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getEZRMoneyTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("select 						");
		query.append("a.sendGroupId,				");
		query.append("a.sendUserId,					");
		query.append("a.rgtn,						");
		query.append("a.receiveModeCode,			");
		query.append("a.convSendAmount,				");//4
		query.append("a.recvCurrencyCode,			");
		query.append("a.txnRefNo,					");
		query.append("b.mobile,						");//7
		query.append("a.recvAccNumber,				");//8
		query.append("a.recvAmount,					");//9
		query.append("a.recvBankName,				");
		query.append("a.recvMicr,					");//11 IFSC code
		query.append("a.recvMobileNo,				");//12
		query.append("b.dob,						");//13
		query.append("c.nationality ,				");//14
		query.append("a.recvUniqueIdentifierType,	");
		query.append("a.recvUniqueIdentifierValue,	");
		query.append("c.address1,					");//17 Sender Address
		query.append("c.city,						");//18 Sender City
		query.append("c.countryCode,				");//19 Sender Country
		query.append("c.firstName,					");//20 Sender First Name
		query.append("c.lastName,					");//21
		query.append("a.recvFirstName,				");//22
		query.append("a.recvLastName,				");//23
		query.append("a.recvNickName,				");//24
		query.append("a.fircPurpose,				");//25
		query.append("g.sourceOfFund,				");//26
		query.append("a.recvRelationship,			");//27
		query.append("a.recvCountryCode,			");//28
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//29// YYYY-MM-dd
		query.append("b.loginId	,					");//30
		query.append("a.recvCountryCode,			");//31
		query.append("a.sendCountryCode,			");//32
		query.append("c.mobile	,					");//33
		query.append("c.occupation	,				");//34
		query.append("a.sendCurrencyCode,			");//35
		query.append("j.mgOccValue,					");//36 occupation name
		query.append("c.zip	,						");//37 sender Zip
		query.append("a.recvcity,					");//38 receiver city
		query.append("a.recvstate,					");//39 receiver state
		query.append("c.passportExpiryDt,			");//40 ID Expiry dt
		query.append("a.sendAmount					");//41 send Amount
		query.append("from 							");
		query.append("Transactions a 				");
		query.append("	LEFT JOIN UserMaster b ON a.sendUserId=b.userId, 													");
		query.append("	TxnKYCDtls f LEFT JOIN GroupSourceOfFund g ON f.sourceOFFunds=g.sourceOfFund AND f.groupId=g.groupId,");
		query.append("	Sender c LEFT JOIN occupationMap j ON  c.occupation=j.occId AND c.groupId=j.groupId 				");
		query.append("where 								");
		query.append("a.rgtn=f.rgtn							");
		query.append("AND a.sendUserId=c.userId 							");
		query.append("AND a.sendGroupId=c.groupId							");
		query.append("AND a.sendGroupId=f.groupId							");
		query.append("AND a.sendGroupId=? 					");
		query.append("AND a.sendUserId =? 					");
		query.append("AND a.rgtn=?							");	
		query.append("AND a.PROCESSINGPARTNER = 'EZREMIT'	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			Logger.log("getEZRMoneyTxnDtls : "+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 7,8,12,13,17,20,21,22,23,33);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEZRMoneyTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int insertApiRequestIdAndProcPartner(ArrayList invoiceData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int insertResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)invoiceData.get(0));
		
		try
		{
			insQry.append(" INSERT INTO apiReqResMapWithProcPartner (	");
			insQry.append(" groupId,					");//0
			insQry.append(" requestId,					");//1						
			insQry.append(" requestType,				");//2
			insQry.append(" userId,						");//3
			insQry.append(" rgtn,						");//4	
			insQry.append(" processingPartner,			");//5
			insQry.append("	createdBy,					");//3
			insQry.append("	createdDate,				");
			insQry.append("	createdUlId)	VALUES(		");//6
			insQry.append(" 			? ,				");//0
			insQry.append(" 			? ,				");//1
			insQry.append("		     	?,				");//2
			insQry.append("		      	?,				");//3
			insQry.append("		      	?,			    ");//4
			insQry.append("		      	?,			    ");//5
			insQry.append("		      	?,				");//3
			insQry.append("	 " + currentdatetime +",	");
			insQry.append("		      	?)				");//6				     
																																																																																   
			params.add((String)invoiceData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)invoiceData.get(1));//requestId
			paramTypes.add(0);			
			params.add((String)invoiceData.get(2));//requestType
			paramTypes.add(0);
			params.add((String)invoiceData.get(3));//userId
			paramTypes.add(0);
			params.add((String)invoiceData.get(4));//rgtn
			paramTypes.add(0);
			params.add((String)invoiceData.get(5));//processingPartner
			paramTypes.add(0);
			params.add((String)invoiceData.get(3));//userId
			paramTypes.add(0);
			params.add((String)invoiceData.get(6));//createdUlId
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)invoiceData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertApiRequestIdAndProcPartner", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)invoiceData.get(0));
				insertResult = -1;
			}	
		}	
		catch(Throwable t)
		{
			Logger.log("Error in insertApiRequestIdAndProcPartner", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)invoiceData.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public String getTransactionStatusCode(String groupId,String userId, String rgtn) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String statusCode				= "";
				
		query.append(" SELECT						");
		query.append("		b.statusCode			");
		query.append(" FROM							");
		query.append("		Transactions a,			");
		query.append("		TransactionStatusDetails b			");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND b.recordstatus  = 'A' 			");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND a.sendUserId = ?				");
		query.append("		AND a.rgtn = ?						");
				 
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);	
			
			if(null != result && result.size() > 0)
			{
				String temp[] = (String[])result.get(0);
				statusCode = temp[0] == null ? "" : temp[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusCode", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return statusCode;
	}
	
	public String getProcPartnerCatalogMapDetails(String groupId,String procType, String mapType, String existingValue) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String procValue				= "";
				
		query.append(" SELECT									");
		query.append("		procValue							");
		query.append(" FROM										");
		query.append("		ProcPartnerMasterCatalogMap			");
		query.append(" WHERE									");
		query.append("			groupId  = ? 					");
		query.append("		AND processingPartner = ?			");
		query.append("		AND mapType = ?						");
		query.append("		AND DRValue = ?						");
				 
		params.add(groupId);
		paramTypes.add(0);
		params.add(procType);
		paramTypes.add(0);
		params.add(mapType);
		paramTypes.add(0);
		params.add(existingValue);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);	
			
			if(null != result && result.size() > 0)
			{
				String temp[] = (String[])result.get(0);
				procValue = temp[0] == null ? "" : temp[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProcPartnerCatalogMapDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return procValue;
	}
	
	public ArrayList getProcPartnerCatalogMapDetail(String groupId,String procType, String mapType, String existingValue) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String procValue				= "";
				
		query.append(" SELECT								 	");
		query.append("		procValue,						    ");
		query.append("		procValue2							");
		query.append(" FROM										");
		query.append("		ProcPartnerMasterCatalogMap			");
		query.append(" WHERE									");
		query.append("			groupId  = ? 					");
		query.append("		AND processingPartner = ?			");
		query.append("		AND mapType = ?						");
		query.append("		AND DRValue = ?						");
				 
		params.add(groupId);
		paramTypes.add(0);
		params.add(procType);
		paramTypes.add(0);
		params.add(mapType);
		paramTypes.add(0);
		params.add(existingValue);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);	
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProcPartnerCatalogMapDetail", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getEastnetTxnDtls(String groupId, String userId, String rgtn)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("SELECT 						");
		query.append("a.sendGroupId,				"); // 0
		query.append("a.sendUserId,					"); // 1
		query.append("a.rgtn,						"); // 2
		query.append("a.receiveModeCode,			"); // 3
		query.append("a.recvCurrencyCode,			"); // 4
		query.append("a.txnRefNo,					"); // 5
		query.append("a.recvAccNumber,				"); // 6
		query.append("a.recvAmount,					"); // 7
		query.append("a.recvMobileNo,				"); // 8
		query.append("b.dob,						"); // 9
		query.append("c.nationality ,				"); // 10
		query.append("c.address1,					"); // 11 Sender Address
		query.append("c.city,						"); // 12 Sender City
		query.append("c.countryCode,				"); // 13 Sender Country
		query.append("a.recvFirstName,				"); // 14
		query.append("a.recvLastName,				"); // 15
		query.append("a.recvNickName,				"); // 16
		query.append("g.displayName,				"); // 17
		query.append("a.recvRelationship,			"); // 18
		query.append("a.recvCountryCode,			"); // 19
		query.append("b.loginId	,					"); // 20
		query.append("a.recvCountryCode,			"); // 21
		query.append("a.sendCountryCode,			"); // 22
		query.append("c.mobile	,					"); // 23
		query.append("a.sendCurrencyCode,			"); // 24
		query.append("a.recvcity,					"); // 25 receiver city
		query.append("a.recvstate,					"); // 26 receiver state
		query.append("a.sendAmount,					"); // 27 send Amount
		query.append("a.bookingDate,				"); // 28
		query.append("a.programCode,				"); // 29
		query.append("a.recvAddress,				"); // 30
		query.append("a.recvMiddleName				"); // 31
		query.append("FROM 							");
		query.append("Transactions a 				");
		query.append("	LEFT JOIN UserMaster b ON a.sendUserId=b.userId, 													");
		query.append("	TxnKYCDtls f LEFT JOIN GroupSourceOfFund g ON f.sourceOFFunds=g.sourceOfFund AND f.groupId=g.groupId,");
		query.append("	Sender c LEFT JOIN occupationMap j ON  c.occupation=j.occId AND c.groupId=j.groupId 				");
		query.append("where 								");
		query.append("a.rgtn=f.rgtn							");
		query.append("AND a.sendUserId=c.userId 			");
		query.append("AND a.sendGroupId=c.groupId			");
		query.append("AND a.sendGroupId=f.groupId			");
		query.append("AND a.sendGroupId=? 					");
		query.append("AND a.sendUserId =? 					");
		query.append("AND a.rgtn=?							");	


		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			Logger.log("getEZRMoneyTxnDtls : "+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 6,8,9,11,14,15,23,30);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEZRMoneyTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int insertTxnComplianceDetails(ArrayList txnLimitData)
	{  
		ArrayList quries		        = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)txnLimitData.get(0));

		try
		{		
			insQry.append(" INSERT INTO TransactionComplianceDetails (	");
			insQry.append(" groupId,					");	//0
			insQry.append(" userId,						"); //1
			insQry.append(" rgtn,						");	//2	
			insQry.append(" isAmlApp,					");	//3		
			insQry.append(" amlInfo,					");	//4
			insQry.append(" isComplianceApp,			");	//5
			insQry.append(" complianceInfo,				");	//6	
			insQry.append("	createdBy,					");	//1
			insQry.append("	createdDate,				");	
			insQry.append("	createdUlId  )	VALUES	(	");	//7
			insQry.append(" ? ,							");	//0
			insQry.append(" ? ,							"); //1
			insQry.append(" ? ,							"); //2
			insQry.append(" ? ,							"); //3
			insQry.append(" ? ,							"); //4
			insQry.append(" ? ,							"); //5
			insQry.append(" ? ,							"); //6
			insQry.append(" ? ,							"); //1
			insQry.append("	" + currentdatetime +" ,	");
			insQry.append(" ?)							");	//7					     
																																																																																   
			params.add((String)txnLimitData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(1));//userid
			paramTypes.add(0);
			params.add((String)txnLimitData.get(2));//rgtn
			paramTypes.add(0);
			params.add((String)txnLimitData.get(3));//comp1
			paramTypes.add(0);
			params.add((String)txnLimitData.get(4));//comp1Info
			paramTypes.add(0);
			params.add((String)txnLimitData.get(5));//comp2
			paramTypes.add(0);
			params.add((String)txnLimitData.get(6));//comp2Info
			paramTypes.add(0);
			params.add((String)txnLimitData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)txnLimitData.get(7));//ulid
			paramTypes.add(0);
				
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)txnLimitData.get(0));
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertTxnComplianceDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnLimitData.get(1));
				insertResult = -1;
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTxnComplianceDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnLimitData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;
		}
		return insertResult;
	}
	
	public int insertTransactionWebhookRequest(ArrayList txnLimitData)
	{  
		ArrayList quries		        = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)txnLimitData.get(0));

		try
		{		
			insQry.append(" INSERT INTO groupTransactionWebhookEvent (	");
			insQry.append(" groupId,					");	//0
			insQry.append(" userId,						"); //1
			insQry.append(" rgtn,						");	//2	
			insQry.append(" txnRefNo,					");	//3		
			insQry.append(" statuscode,					");	//4
			insQry.append(" substatuscode,				");	//5
			insQry.append(" payload,					");	//6	
			insQry.append("	createdBy,					");	//1
			insQry.append("	createdDate,				");	
			insQry.append("	createdUlId  )	VALUES	(	");	//7
			insQry.append(" ? ,							");	//0
			insQry.append(" ? ,							"); //1
			insQry.append(" ? ,							"); //2
			insQry.append(" ? ,							"); //3
			insQry.append(" ? ,							"); //4
			insQry.append(" ? ,							"); //5
			insQry.append(" ? ,							"); //6
			insQry.append(" ? ,							"); //1
			insQry.append("	" + currentdatetime +" ,	");
			insQry.append(" ?)							");	//7					     
																																																																																   
			params.add((String)txnLimitData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(1));//userid
			paramTypes.add(0);
			params.add((String)txnLimitData.get(2));//rgtn
			paramTypes.add(0);
			params.add((String)txnLimitData.get(3));//comp1
			paramTypes.add(0);
			params.add((String)txnLimitData.get(4));//comp1Info
			paramTypes.add(0);
			params.add((String)txnLimitData.get(5));//comp2
			paramTypes.add(0);
			params.add((String)txnLimitData.get(6));//comp2Info
			paramTypes.add(0);
			params.add((String)txnLimitData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)txnLimitData.get(7));//ulid
			paramTypes.add(0);
				
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)txnLimitData.get(0));
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertTxnComplianceDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnLimitData.get(1));
				insertResult = -1;
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTxnComplianceDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnLimitData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;
		}
		return insertResult;
	}

	public ArrayList findTraceNo(ArrayList traceNoData) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT			");
			selectQry.append("		rgtn		"); //0
			selectQry.append("  FROM			");
			selectQry.append("		TxnCipDtls a	");
			selectQry.append("  WHERE			");
			selectQry.append("     traceNo	= ?	");
			
			if("AU".equals( (String)traceNoData.get(0)))
			{
				selectQry.append(" and a.rgtn IN (select rgtn from TransactionStatusDetails b where a.rgtn=b.rgtn and b.statusCode not in ('301','304','192')) ");
			}

			params.add((String)traceNoData.get(1));
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)traceNoData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in findTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)traceNoData.get(0));
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in findTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)traceNoData.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	public ArrayList findTraceNoAU(ArrayList traceNoData) {
        ArrayList result = new ArrayList();
        try {
            String groupId = (String) traceNoData.get(0);
            String traceNoCSV = (String) traceNoData.get(1);
            String dbType = SQLRepository.getDatabaseType(groupId);

            String[] traceNos = traceNoCSV.split(",");

            for (String traceNo : traceNos) {
                ArrayList<Object> params = new ArrayList<Object>();
                ArrayList<Integer> paramTypes = new ArrayList<Integer>();
                StringBuffer selectQry = new StringBuffer();

                selectQry.append(" SELECT rgtn FROM TxnCipDtls a WHERE ");
                if ("ORACLE".equalsIgnoreCase(dbType)) {
                    selectQry.append(" ',' || a.traceNo || ',' LIKE ? ");
                } else {
                    selectQry.append(" ',' + a.traceNo + ',' LIKE ? ");
                }

                params.add("%," + traceNo.trim() + ",%");
                paramTypes.add(0);

                if ("AU".equals(groupId)) {
                    selectQry.append(" AND a.rgtn IN (");
                    selectQry.append("   SELECT b.rgtn FROM TransactionStatusDetails b ");
                    selectQry.append("   WHERE a.rgtn = b.rgtn AND b.statusCode NOT IN ('301','304','192')");
                    selectQry.append(" )");
                }

                try {
                    ArrayList singleResult = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
                    if (singleResult != null && !singleResult.isEmpty()) {
                        result.addAll(singleResult);
                    }
                } catch (Throwable t) {
                    Logger.log("Error in findTraceNo",  "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
                }
            }
        } catch (Throwable t) {
            Logger.log("Error in findTraceNo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) traceNoData.get(0));
        }

        return result;
    }
	
//	  public String getTraceNoByRgtn(String rgtn, String groupId) {
//	        ArrayList<Object> params = new ArrayList<>();
//	        ArrayList<Integer> paramTypes = new ArrayList<>();
//	        StringBuffer sql = new StringBuffer();
//
//	        sql.append("SELECT BRANCH_UTR FROM auUTRDtls WHERE rgtn = ? AND BRANCH_UTR IS NOT NULL ");
//
//	        params.add(rgtn);
//	        paramTypes.add(0);
//
//	        ArrayList result = null;
//	        try {
//	            result = repository.getRepositoryItems(sql, params, paramTypes, groupId);
//	        } catch (Throwable t) {
//	            Logger.log("Error in getTraceNoByRgtn", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
//	        }
//
//	        if (result != null && !result.isEmpty()) {
//	            Object[] row = (Object[]) result.get(0);
//	            return row[0] != null ? row[0].toString() : "";
//	        }
//	        else
//	        {
//	        	return "";
//	        }
//	    }
	
	public ArrayList<String[]> expiredCorporateDocument(String userId, String groupId) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList<String[]> result      = new ArrayList<String[]>();

		try
		{
			selectQry.append("  SELECT								");
			selectQry.append("		typeOfDocument					");
			selectQry.append("  FROM								");
			selectQry.append("		SENDERRISKDOCUPLOADDETAILS		");
			selectQry.append("  WHERE								");
			selectQry.append("     TYPEOFDOCUMENT in ('CORP_CUST','CORP_OWNER','CORP_AUTHORIZE','CORP_REPRESENTATIVE')	");
			selectQry.append("	AND ISEXPIRED = 'N'					");
			selectQry.append("	AND isActive = 'Y'					");
			selectQry.append("	AND userId = ?						");
			selectQry.append("	AND groupId = ?						");
			selectQry.append("	GROUP BY TYPEOFDOCUMENT				");
			
			params.add(userId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log("expiredCorporateDocument selectQry : " + selectQry.toString() + "\nparams : " + params + "\nresult : " + result.size(), 
				"TransactionQuery.java", "TransactionQuery", null, Logger.INFO, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in expiredCorporateDocument() inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in expiredCorporateDocument() outer catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public ArrayList getStatusFromTxnRefNo(String groupId, String txnRefNo) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result     		    = new ArrayList();

		try
		{
			selectQry.append(" select statusCode, subStatusCode from TransactionStatusDetails where rgtn in ( select rgtn from transactions where txnrefno = ? ) ");

			params.add(txnRefNo);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log("getRgtnFromDb selectQry : " + selectQry.toString() + "\nparams : " + params + "\nresult : " + result.size(), 
				"TransactionQuery.java", "TransactionQuery", null, Logger.INFO, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getStatusFromTxnRefNo() inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusFromTxnRefNo() outer catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}


	public boolean isTradeLiscnseSenderDocAvailable(String userId, String groupId) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList<String[]> result      = new ArrayList<String[]>();
		boolean isDocAvailable = false;

		try
		{
			selectQry.append("  SELECT								");
			selectQry.append("		srduid							");
			selectQry.append("  FROM								");
			selectQry.append("		SENDERRISKDOCUPLOADDETAILS		");
			selectQry.append("  WHERE								");
			selectQry.append("     TYPEOFDOCUMENT in ('CORP_CUST')	");
			selectQry.append("	AND ISEXPIRED = 'N'					");
			selectQry.append("	AND isActive = 'Y'					");
			selectQry.append("	AND userId = ?						");
			selectQry.append("	AND groupId = ?						");
			selectQry.append("	AND doctype = 'TL'						");
			
			params.add(userId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log("expiredCorporateDocument selectQry : " + selectQry.toString() + "\nparams : " + params + "\nresult : " + result.size(), 
				"TransactionQuery.java", "TransactionQuery", null, Logger.INFO, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in expiredCorporateDocument() inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}

			if(result != null && result.size() > 0)
				isDocAvailable = true;
		}
		catch(Throwable t)
		{
			Logger.log("Error in expiredCorporateDocument() outer catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return isDocAvailable;
	}

	public int updateTxnStatusComment(ArrayList updData) 
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)updData.get(2));
		
		try
		{
			insQry.append("	Update TransactionStatusDetails		");
			insQry.append(" set ResponeCodeDesc	= ?,			");
			insQry.append(" ResponseUpdateDate	= "+currentdatetime+" ");
			insQry.append(" where rgtn = ? 						");
			
			params.add((String)updData.get(1));
			paramTypes.add(0);
			params.add((String)updData.get(0));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)updData.get(2));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTxnStatusComment in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)updData.get(2));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updateTxnStatusComment in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)updData.get(2));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}

	public int updateTxnStatusRemarks(ArrayList updData) 
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		try
		{
			insQry.append("	Update TransactionStatusDetails		");
			insQry.append(" set statusRemarks	= ?				");
			insQry.append(" where rgtn = ? 						");
						
			params.add((String)updData.get(1));
			paramTypes.add(0);
			params.add((String)updData.get(0));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)updData.get(2));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTxnStatusRemarks in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)updData.get(2));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updateTxnStatusRemarks in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL, (String)updData.get(2));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}

	public ArrayList getStatusCommentsList(String groupId, String userId) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList<String[]> result      = new ArrayList<String[]>();
			
		try
		{
			selectQry.append("  SELECT								");
			selectQry.append("		a.rgtn,							"); //0

			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				selectQry.append("		(select w.rate from wiseWebhookTransferSuspension w where w.rgtn=b.rgtn and w.requestType='WEBHOOK_TRANSFER_SUSPENSION' FETCH FIRST 1 rows only),	"); //1
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				selectQry.append("		(select w.rate from wiseWebhookTransferSuspension w where w.rgtn=b.rgtn and w.requestType='WEBHOOK_TRANSFER_SUSPENSION' LIMIT 1),	"); //1
			else
				selectQry.append("		(select top 1 w.rate from wiseWebhookTransferSuspension w where w.rgtn=b.rgtn and w.requestType='WEBHOOK_TRANSFER_SUSPENSION'),	"); //1

			selectQry.append("		a.sendAmount,					");	//2
			selectQry.append("		a.recvAmount,					");	//3
			selectQry.append("		a.totalFee,						");	//4
			selectQry.append("		a.wisetransactiondid,			");	//5
			selectQry.append("		b.ResponeCodeDesc,				");	//6
			selectQry.append("		b.ResponseUpdateDate,			");	//7
			selectQry.append("		b.statusCode,					");	//8
			selectQry.append("		a.rateExpirationTime,			");	//9
			selectQry.append("		a.sendCountryCode,				");	//10

			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				selectQry.append("		(select w.expired_rate from wiseWebhookTransferSuspension w where w.rgtn=b.rgtn and w.requestType='WEBHOOK_TRANSFER_SUSPENSION' FETCH FIRST 1 rows only),	"); //11
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				selectQry.append("		(select w.expired_rate from wiseWebhookTransferSuspension w where w.rgtn=b.rgtn and w.requestType='WEBHOOK_TRANSFER_SUSPENSION' LIMIT 1),	"); //11
			else
				selectQry.append("		(select top 1 w.expired_rate from wiseWebhookTransferSuspension w where w.rgtn=b.rgtn and w.requestType='WEBHOOK_TRANSFER_SUSPENSION'),	"); //11

			selectQry.append("		b.conversionRate,				");	//12
			selectQry.append("		b.amtCalculated					");	//13
			selectQry.append("  FROM								");
			selectQry.append("		Transactions a, TransactionStatusDetails b		");
			selectQry.append("  WHERE								");
			selectQry.append("     a.rgtn = b.rgtn					");
			selectQry.append("	AND a.sendGroupId = ?				");
			selectQry.append("	AND a.sendUserId = ?				");
			selectQry.append("	AND b.ResponeCodeDesc = 'awaiting_response'	");
			
			if("SCB".equals(groupId))
				selectQry.append("	AND b.statusCode in('101','152')	");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getStatusCommentsList inner catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusCommentsList outer catch ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int updateExRateAltDtls(ArrayList exRateAltDtlsData) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		Logger.log("In updateExRateAltDtls for rgtn :"+(String) exRateAltDtlsData.get(6)+" :: " + exRateAltDtlsData, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);

		try {
			updQry.append(" UPDATE	TransactionsAltDetails  SET 				"); 
			updQry.append("		currencyRate_conf			= ?,		        ");// 0
			updQry.append("		interimConversionRate_conf 	 = ?,		        ");// 1
			updQry.append("		totalSpread_conf 				= ?,		    ");// 2
			updQry.append("		netRateApplied_conf 			= ?,		    ");// 3
			updQry.append("		limitConversionRate_conf 			= ?	,		");// 4
			updQry.append("		usdCustomerRate_conf	 			= ?			");// 5
			updQry.append("     WHERE  rgtn = ?                         		");// 6

			params.add((String) exRateAltDtlsData.get(2)); // currencyRate 6 
			paramTypes.add(0);
			params.add((String) exRateAltDtlsData.get(7)); // interimConversionRate 1 
			paramTypes.add(0);
			params.add((String) exRateAltDtlsData.get(4)); // totalSpread 2
			paramTypes.add(0);
			params.add((String) exRateAltDtlsData.get(5)); // netRateApplied 3 
			paramTypes.add(0);
			params.add((String) exRateAltDtlsData.get(3)); // limitConversionRate 4
			paramTypes.add(0);	
			params.add((String) exRateAltDtlsData.get(8)); // usdCustomerRate_conf 8
			paramTypes.add(0);	
			params.add((String) exRateAltDtlsData.get(6)); // rgtn   
			paramTypes.add(0);			
			
		

			try { 
				Logger.log("\n 3936 updateExRateAltDtls : " + updQry.toString() + "\n params " + params,"TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) exRateAltDtlsData.get(0));

				Logger.log("\n 3939 updateExRateAltDtls updQry " + updQry + "\n" + params + " updateResult: " + updateResult,"TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateExRateAltDtls","TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
				updateResult = -1;
			}

		} catch (Throwable t) {
			updateResult = -1;
			Logger.log("Error in catch updateExRateAltDtls : " + t, "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}

	public int updateExpDeliveryDate_tz(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE	Transactions  SET				");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
				updQry.append("			expDeliveryDate_tz	= TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS'),	"); //0
			else
				updQry.append("			expDeliveryDate_tz	= CONVERT(DATETIME, ? ,120),	"); //0
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
				updQry.append("			expDeliveryDate	= TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS')		"); //1
			else
				updQry.append("			expDeliveryDate	= CONVERT(DATETIME, ? ,120)			"); //1
			
			updQry.append(" WHERE	sendgroupId			= ? 		");
			updQry.append(" 	AND	rgtn				= ? 	    ");

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)txnData.get(2)); //expDeliveryDate_tz
			paramTypes.add(0);
			params.add((String)txnData.get(3)); //expDeliveryDate
			paramTypes.add(0);
			params.add((String)txnData.get(0)); //sendgroupId
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //rgtn
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateExpDeliveryDate_tz", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateExpDeliveryDate_tz", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	public int updateInterimConversionAfterTxnConfirm(ArrayList txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{

			updQry.append("	UPDATE TransactionsAltDetails SET												 ");
			updQry.append("		interimConversionRate_conf  = gcr.interimRecvconvRate	                     ");
			updQry.append("	From  GroupCurrencyRate gcr, Transactions b		,TransactionsAltDetails a		 ");			
			updQry.append("	WHERE													                         ");
			updQry.append("		gcr.groupId = ?							                          			  ");
			updQry.append("	AND b.rgtn = ?					                                                 ");
			updQry.append("	AND a.rgtn = b.rgtn                                                              ");
			updQry.append("	and b.sendRoleId=gcr.roleId                                                      ");
			updQry.append("	AND sendGroupId = gcr.groupId							                         ");
			updQry.append("	AND gcr.isActive = 'Y' AND gcr.recordStatus = 'A'								 ");
			updQry.append("	AND gcr.sendCountryCode = b.sendCountryCode								         ");
			updQry.append("	AND gcr.recvCountryCode = b.recvCountryCode								         ");
			updQry.append("	AND gcr.recvCurrencyCode = b.recvCurrencyCode							         ");
			updQry.append("	AND gcr.RECVMODE = b.receivemodecode								             ");
			updQry.append("	AND gcr.PROCESSINGPARTNER = b.processingpartner	                                 ");
			updQry.append("	AND (b.convSendAmount BETWEEN gcr.rangeFrom AND gcr.rangeTo)	                 ");
			 
			params.add((String)txnData.get(0)); //getGroupId
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //getRgtn
			paramTypes.add(0);
			 
			try 
			{
				Logger.log("\n\n updateInterimConversionAfterTxnConfirm \n Query :"+updQry + " \n  params : " + params, "Transactions.java", "performanceRptExchangeRate2", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateInterimConversionAfterTxnConfirm", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}	
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateInterimConversionAfterTxnConfirm", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getTxnSendReceiveDetails(String rgtn, String strGroupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT"); 
		query.append("  	t.sendGroupId,				"); //0
		query.append("  	t.sendUserId,				"); //1
		query.append("  	t.sendLoginId,				"); //2
		query.append("  	t.sendAmount,				"); //3
		query.append("  	t.sendModeCode,				"); //4
		query.append("  	t.programCode,				"); //5
		query.append("  	t.receiveModeCode,			"); //6
		query.append("  	t.sendRoleId,				"); //7
		query.append("  	t.sendCountryCode,			"); //8
		query.append("  	t.sendCurrencyCode,			"); //9
		query.append("  	t.recvCountryCode,			"); //10
		query.append("  	t.recvCurrencyCode,			"); //11
		query.append("  	t.LIMITSENDAMOUNT,			"); //12
		query.append("  	t.totalspread,				"); //13
		query.append("  	t.interimConversionRate,	"); //14
		query.append("  	s.citizenship,				"); //15
		query.append("  	s.nationality,				"); //16
		query.append("  	ta.recvNationality,			"); //17
		query.append("  	t.recvAmount,				"); //18
		query.append("  	ta.sendRiskLimitBlockedFor,		"); //19
		query.append("  	ta.recvRiskLimitBlockedFor,		"); //20
		query.append("  	ta.blockedSenderNationality,	"); //21
		query.append("  	ta.blockedReceiverNationality,	"); //22
		query.append("  	ta.recvAgencyPayoutDtRate		"); //23	
		query.append("  FROM							"); 
		query.append("  	Transactions t, Sender s,	"); 
		query.append("  	TransactionsAltDetails ta	"); 
		query.append("  WHERE							"); 
		query.append("  	t.rgtn = ?					"); 
		query.append("  AND	sendGroupId = ?				"); 
		query.append("  AND t.rgtn = ta.rgtn			"); 
		query.append("  AND t.sendUserId = s.userId		"); 
		query.append("  AND t.sendGroupId = s.groupId	"); 
		query.append("  AND t.sendLoginId = s.loginId	"); 
	
		params.add(rgtn);
		paramTypes.add(0);

		params.add(strGroupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getTxnDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, strGroupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int updateTransactionAltDetails(ArrayList txnDtls) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)txnDtls.get(1));

		Logger.log("\n 3894 In updateTransactionAltDetails " + txnDtls, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);

		try {
			updQry.append(" UPDATE	TransactionsAltDetails  SET 				"); 
			updQry.append("		blockedSenderNationality	 = ?,				");// 0
			updQry.append("		blockedReceiverNationality 	 = ?,		        ");// 1
			updQry.append("		sendHighRiskCntryBlocked     = ?,				");// 2
			updQry.append("		recvHighRiskCntryBlocked 	 = ?,		        ");// 3
			updQry.append("		UPDATEDBY 					 = ?,		     	");// 4
			updQry.append("		updatedDate	= " + currentdatetime + "			"); 		
			updQry.append("     WHERE  rgtn = ?                         		");// 5

			params.add((String) txnDtls.get(2)); // blockedSenderNationality
			paramTypes.add(0);
			params.add((String) txnDtls.get(3)); // blockedReceiverNationality 
			paramTypes.add(0);	
			params.add((String) txnDtls.get(5)); // sendHighRiskCntryBlocked
			paramTypes.add(0);
			params.add((String) txnDtls.get(6)); // recvHighRiskCntryBlocked 
			paramTypes.add(0);	
			params.add((String) txnDtls.get(4)); // UPDATEDBY 
			paramTypes.add(0);	
			params.add((String) txnDtls.get(0)); // rgtn   
			paramTypes.add(0);	

			try { 
				Logger.log("\n 3936 updateTransactionAltDetails : " + updQry.toString() + "\n params " + params,"TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) txnDtls.get(1));
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) txnDtls.get(1));

				Logger.log("\n 3939 updateTransactionAltDetails updQry " + updQry + "\n" + params + " updateResult: " + updateResult,"TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String) txnDtls.get(1));
			} catch (Throwable t) {
				Logger.log("Error in updateTransactionAltDetails","TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) txnDtls.get(1));
				updateResult = -1;
			}

		} catch (Throwable t) {
			updateResult = -1;
			Logger.log("Error in catch updateTransactionAltDetails : " + t, "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) txnDtls.get(1));
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}
	
	public String getRecvAmountInUSD(String groupId, String intrmRecvCovnRate, String transactionDestinationAmount, String totalSpread) 
	{
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    ArrayList result = new ArrayList<>();
	    StringBuffer query = new StringBuffer();
	    String recvAmntUSD = "";
	    //BigDecimal interimRecvconvRate = BigDecimal.ZERO;
	    
	    
	    try {

	        try {
	            BigDecimal interimRecvconvRateBD = new BigDecimal(intrmRecvCovnRate).setScale(8, RoundingMode.HALF_UP);
	            BigDecimal totalSpreadBD = new BigDecimal(totalSpread).setScale(8, RoundingMode.HALF_UP);

	            Logger.log("In getRecvAmountInUSD() 2978 interimRecvconvRateStr: " + intrmRecvCovnRate + " totalSpread: " + totalSpread + " interimRecvconvRateBD: " + interimRecvconvRateBD, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
	            
	            // Subtract totalSpread from interimRecvconvRate
	            BigDecimal adjustedRate = interimRecvconvRateBD.subtract(totalSpreadBD).setScale(8, RoundingMode.HALF_UP);
	            Logger.log("In getRecvAmountInUSD() 2983 adjustedRate: " + adjustedRate, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);
	            
	            // Calculate transaction amount in USD
	            BigDecimal txnDestinationAmountBD = new BigDecimal(transactionDestinationAmount).setScale(8, RoundingMode.HALF_UP);
	            BigDecimal amountInUSD = txnDestinationAmountBD.divide(adjustedRate, 8, RoundingMode.HALF_UP);
	            Logger.log("In getRecvAmountInUSD() 2987 adjustedRate: " + adjustedRate + " txnDestinationAmountBD: "+ txnDestinationAmountBD, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

	            recvAmntUSD = ""+amountInUSD;

	            Logger.log("\n 2999 transactionDestinationAmount: " + transactionDestinationAmount + " adjustedRate: " + adjustedRate + " amountInUSD: " + amountInUSD, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

	        } catch (Throwable t) {
	            Logger.log("\n 2992 Error in getAgencyIdByValue inner", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
	        }

	    } catch (Throwable t) {
	        Logger.log("\n 2982 Error in getTxnInterimParam", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
	    } finally {
	        query = null;
	        params = null;
	        paramTypes = null;
	    }

	    Logger.log("\n 3005 recvAmntUSD: " + recvAmntUSD, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

	    return recvAmntUSD;
	}


	public int updateTxnAmount(ArrayList txnData) 
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		String wiseStatus = ((String)txnData.get(5) == null ? "" : (String)txnData.get(5));
		
		try
		{		
			updQry = new StringBuffer();

			updQry.append(" UPDATE	Transactions  SET	");
			updQry.append(" 	conversionRate	= ?,	");
			updQry.append(" 	recvAmount		= ?,	");
			updQry.append(" 	convSendAmount	= ?		");
			
			if("funds_converted".equalsIgnoreCase(wiseStatus))
				updQry.append(" ,CONVERSIONRATEAPPLIED	= ?		");
			
			updQry.append(" WHERE	sendgroupId	= ? 	");
			updQry.append(" 	AND	rgtn		= ? 	");

			quries.add(updQry.toString());
			
			params.add((String)txnData.get(2)); //conversionRate
			paramTypes.add(0);
			params.add((String)txnData.get(3)); //recvAmount
			paramTypes.add(0);
			params.add((String)txnData.get(4)); //sendAmount
			paramTypes.add(0);
			
			if("funds_converted".equalsIgnoreCase(wiseStatus))
			{
				params.add((String)txnData.get(2)); //CONVERSIONRATEAPPLIED
				paramTypes.add(0);
			}
			
			params.add((String)txnData.get(0)); //sendgroupId
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //rgtn
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			if("processing".equalsIgnoreCase(wiseStatus) || "outgoing_payment_sent".equalsIgnoreCase(wiseStatus) || "funds_refunded".equalsIgnoreCase(wiseStatus))
			{
				updQry = new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				updQry.append(" UPDATE	TransactionStatusDetails	SET	"); 
				
				switch (wiseStatus)
				{
					case "processing":
						if ("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0)))) 
						{
							updQry.append("	 amtArrivedDate = TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') 	");
							
							params.add((String)txnData.get(6));
							paramTypes.add(0);
						} 
						else
						{
							updQry.append("	 amtArrivedDate = CONVERT(DATETIME, ? ,120)	");
							
							params.add((String)txnData.get(6));
							paramTypes.add(0);
						}
					break;
					case "outgoing_payment_sent":
						if ("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0)))) 
						{
							updQry.append("	 payDate = TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') 	");
							
							params.add((String)txnData.get(6));
							paramTypes.add(0);
						} 
						else
						{
							updQry.append("	 payDate = CONVERT(DATETIME, ? ,120)	");
							
							params.add((String)txnData.get(6));
							paramTypes.add(0);
						}
					break;
					case "funds_refunded":
						if ("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0)))) 
						{
							updQry.append("	 REFUNDDATE = TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') 	");
							
							params.add((String)txnData.get(6));
							paramTypes.add(0);
						} 
						else
						{
							updQry.append("	 REFUNDDATE = CONVERT(DATETIME, ? ,120)	");
							
							params.add((String)txnData.get(6));
							paramTypes.add(0);
						}
					break;
				}			
						
				if("outgoing_payment_sent".equals(wiseStatus))
					updQry.append("	 	,payAmount = ?			");
			
				updQry.append(" WHERE							");
				updQry.append(" rgtn = ?						"); 
						
				quries.add(updQry.toString());
					
				if("outgoing_payment_sent".equals(wiseStatus))
				{
					params.add((String)txnData.get(3));
					paramTypes.add(0);
				}
				
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTxnAmount", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO, (String)txnData.get(0));
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmount", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getSwiftXTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append("select 							");
		query.append("a.sendGroupId,					"); //0 
		query.append("a.sendUserId,				        ");
		query.append("a.rgtn,						    ");  
		query.append("a.txnRefNo,					    ");  
		query.append("a.recvNickName,				    ");  
		query.append("a.sendCountryCode,			    "); //5 
		query.append("a.sendCurrencyCode,			    ");  
		query.append("a.recvCountryCode,			    ");  
		query.append("a.recvCurrencyCode,			    ");  
		query.append("a.receiveModeCode,			    ");  
		query.append("a.recvAmount,				        ");//10
		query.append("a.convSendAmount,			        ");
		query.append("a.recvFirstName,			        ");
		query.append("a.recvLastName,				    ");  
		query.append("a.recvAccNumber,			        ");
		query.append("a.recvAccType,				    ");//15  
		query.append("a.recvBankName,				    ");  
		query.append("a.recvBankBranch,			        ");
		query.append("a.recvMicr,					    ");  
		query.append("a.recvUniqueIdentifierValue,      ");
		query.append("a.recvMobileNo,				    ");//20  
		query.append("a.recvAddress,				    ");  
		query.append("a.recvState,				        ");
		query.append("a.recvcity,					    ");  
		query.append("a.recvPinCode,				    ");  
		query.append("a.recvEmailId,				    ");//25 
		query.append("c.firstName,				        ");
		query.append("c.lastName,					    ");  
		query.append("c.address1,					    ");  
		query.append("c.city,						    ");  
		query.append("c.countryCode,				    ");//30
		query.append("b.loginId,		    			"); 
		query.append("c.uniqueIdentifierValue,          ");
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//29// YYYY-MM-dd
		query.append("c.nationality ,						");
		query.append("b.dob,								");//35			
		query.append("b.mobile,			    				");	
		query.append("a.recvRelationship					");	//37			
		query.append("from 									");			
		query.append("Transactions a,					 	");		 	
		query.append("UserMaster b,						    ");
		query.append("Sender c 		                        ");
		query.append("where 								");
		query.append("a.sendUserId=b.userId 				");
		query.append("AND a.sendUserId=c.userId 			");
		query.append("AND a.sendGroupId=b.groupId 			");
		query.append("AND a.sendGroupId=c.groupId			");
		query.append("AND a.sendGroupId=?	 				");	
		query.append("AND a.sendUserId =? 					");			
		query.append("AND a.rgtn=?	        				");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
		
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 12,13,14,20,21,25,26,27,28,35,36);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSwiftXTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getImeTxnDtls(String groupId, String userId, String rgtn) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append("select 							");
		query.append("a.sendGroupId,					"); //0 
		query.append("a.sendUserId,				        ");
		query.append("a.rgtn,						    ");  
		query.append("a.txnRefNo,					    ");  
		query.append("a.recvNickName,				    ");  
		query.append("a.sendCountryCode,			    "); //5 
		query.append("a.sendCurrencyCode,			    ");  
		query.append("a.recvCountryCode,			    ");  
		query.append("a.recvCurrencyCode,			    ");  
		query.append("a.receiveModeCode,			    ");  
		query.append("a.recvAmount,				        ");//10
		query.append("a.convSendAmount,			        ");
		query.append("a.recvFirstName,			        ");
		query.append("a.recvLastName,				    ");  
		query.append("a.recvAccNumber,			        ");
		query.append("a.recvAccType,				    ");//15  
		query.append("a.recvBankName,				    ");  
		query.append("a.recvBankBranch,			        ");
		query.append("a.recvMicr,					    ");  
		query.append("a.recvUniqueIdentifierValue,      ");
		query.append("a.recvMobileNo,				    ");//20  
		query.append("a.recvAddress,				    ");  
		query.append("a.recvState,				        ");
		query.append("a.recvcity,					    ");  
		query.append("a.recvPinCode,				    ");  
		query.append("a.recvEmailId,				    ");//25 
		query.append("c.firstName,				        ");
		query.append("c.lastName,					    ");  
		query.append("c.address1,					    ");  
		query.append("c.city,						    ");  
		query.append("c.countryCode,				    ");//30
		query.append("b.loginId,		    			"); 
		query.append("c.uniqueIdentifierValue,          ");
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//29// YYYY-MM-dd
		query.append("c.nationality ,						");
		query.append("b.dob,								");//35			
		query.append("b.mobile,			    				");	
		query.append("r.relationship,						");	//37			
		query.append("g.displayName,						");	//38	
		query.append("a.fircPurpose,					    ");	//39	
		query.append("a.sendAmount	,				       	");	//40	
		query.append("cct.country ,				       		");	//41
		query.append("recvcct.country,					    ");	//42
		query.append("a.bookingDate					        ");	//43
		query.append("from 									");			
		query.append("Transactions a					 	");	
		query.append("	LEFT JOIN Country cct ON a.sendCountryCode=cct.countryCode		");
		query.append("	LEFT JOIN Country recvcct ON a.recvCountryCode=recvcct.countryCode	");
		query.append("	LEFT JOIN Relationship r ON a.sendGroupId=r.groupid and a.recvRelationship=r.relationshipValue,		");
		query.append("TxnKYCDtls f LEFT JOIN GroupSourceOfFund g ON f.sourceOFFunds=g.sourceOfFund AND f.groupId=g.groupId, ");
		query.append("UserMaster b,						    ");
		query.append("Sender c 		                        ");
		query.append("where 								");
		query.append("a.sendUserId=b.userId 				");
		query.append("AND a.sendUserId=c.userId 			");
		query.append("AND a.sendGroupId=b.groupId 			");
		query.append("AND a.sendGroupId=c.groupId			");
		query.append("AND a.rgtn=f.rgtn						");
		query.append("AND a.sendGroupId=f.groupId			");
		query.append("AND a.sendGroupId=?	 				");	
		query.append("AND a.sendUserId =? 					");			
		query.append("AND a.rgtn=?	        				");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
		
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 12,13,14,20,21,25,26,27,28,35,36);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getImeTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	
	}

	public ArrayList getArpTxnDtls(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append("select 							");
		query.append("a.sendGroupId,					"); //0 
		query.append("a.sendUserId,				        ");
		query.append("a.rgtn,						    ");  
		query.append("a.txnRefNo,					    ");  
		query.append("a.recvNickName,				    ");  
		query.append("a.sendCountryCode,			    "); //5 
		query.append("a.sendCurrencyCode,			    ");  
		query.append("a.recvCountryCode,			    ");  
		query.append("a.recvCurrencyCode,			    ");  
		query.append("a.receiveModeCode,			    ");  
		query.append("a.recvAmount,				        ");//10
		query.append("a.convSendAmount,			        ");
		query.append("a.recvFirstName,			        ");
		query.append("a.recvLastName,				    ");  
		query.append("a.recvAccNumber,			        ");
		query.append("a.recvAccType,				    ");//15  
		query.append("a.recvBankName,				    ");  
		query.append("a.recvBankBranch,			        ");
		query.append("a.recvMicr,					    ");  
		query.append("a.recvUniqueIdentifierValue,      ");
		query.append("a.recvMobileNo,				    ");//20  
		query.append("a.recvAddress,				    ");  
		query.append("a.recvState,				        ");
		query.append("a.recvcity,					    ");  
		query.append("a.recvPinCode,				    ");  
		query.append("a.recvEmailId,				    ");//25 
		query.append("c.firstName,				        ");
		query.append("c.lastName,					    ");  
		query.append("c.address1,					    ");  
		query.append("c.city,						    ");  
		query.append("c.countryCode,				    ");//30
		query.append("b.loginId,		    			"); 
		query.append("c.uniqueIdentifierValue,          ");
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR,c.passportExpiryDt,23)",groupId) + ", 	");//29// YYYY-MM-dd
		query.append("c.nationality ,						");
		query.append("b.dob,								");//35			
		query.append("b.mobile,			    				");	
		query.append("r.relationship,						");	//37			
		query.append("g.displayName,						");	//38	
		query.append("a.fircPurpose,					    ");	//39	
		query.append("a.sendAmount	,				       	");	//40	
		query.append("cct.country ,				       		");	//41
		query.append("recvcct.country,					    ");	//42
		query.append("a.bookingDate,					     ");	//43
		query.append("a.recvGender,				            ");	//44
		query.append("a.recvMiddleName,					      ");	//45
		query.append("a.recvAccHolderName,					 ");	//46
		query.append("a.recvDob,					         ");	//47
		query.append("a.recvBankState,					     ");	//48
		query.append("a.recvBankcity,					     ");	//49
		query.append("a.recvUniqueIdentifierType,			");	//50
		query.append("a.recvRelationship,			        ");	//51
		query.append("a.recvBranchId,			            ");	//52
		query.append("a.receiverType			             ");	//53
		query.append("from 									");			
		query.append("Transactions a					 	");	
		query.append("	LEFT JOIN Country cct ON a.sendCountryCode=cct.countryCode		");
		query.append("	LEFT JOIN Country recvcct ON a.recvCountryCode=recvcct.countryCode	");
		query.append("	LEFT JOIN Relationship r ON a.sendGroupId=r.groupid and a.recvRelationship=r.relationshipValue,		");
		query.append("TxnKYCDtls f LEFT JOIN GroupSourceOfFund g ON f.sourceOFFunds=g.sourceOfFund AND f.groupId=g.groupId, ");
		query.append("UserMaster b,						    ");
		query.append("Sender c 		                        ");
		query.append("where 								");
		query.append("a.sendUserId=b.userId 				");
		query.append("AND a.sendUserId=c.userId 			");
		query.append("AND a.sendGroupId=b.groupId 			");
		query.append("AND a.sendGroupId=c.groupId			");
		query.append("AND a.rgtn=f.rgtn						");
		query.append("AND a.sendGroupId=f.groupId			");
		query.append("AND a.sendGroupId=?	 				");	
		query.append("AND a.sendUserId =? 					");			
		query.append("AND a.rgtn=?	        				");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 12,13,14,20,21,25,26,27,28,35,36);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getArpTxnDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public int updateTxnIneterimParam(ArrayList txnData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try 
		{	
			updQry.append(" UPDATE	TxnIneterimParam  SET 		"); 
			updQry.append("		conversionRate	= ?,			");// 0
			updQry.append("		sendAmount 	 = ?,		        ");// 1
			updQry.append("		recvAmount   = ?				");// 2		
			updQry.append(" WHERE  txnToken	= ?             	");

			params.add((String) txnData.get(2)); // conversionRate
			paramTypes.add(0);
			params.add((String) txnData.get(3)); // sendAmount
			paramTypes.add(0);
			params.add((String) txnData.get(4)); // recvAmount
			paramTypes.add(0);
			params.add((String) txnData.get(1)); // txnToken
			paramTypes.add(0);

			try 
			{ 
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) txnData.get(0));
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnIneterimParam","TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) txnData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t)
		{
			updateResult = -1;
			Logger.log("Error in catch updateTxnIneterimParam : " + t, "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String) txnData.get(0));
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}
	
	//getReceiveFlowTransactionList and getReceiveFlowTransactionDtls
	
	public ArrayList getReceiveFlowTransactionList(String groupId, String userId, String tfpin)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 						");
		query.append("a.TfPin,                      "); // 0
		query.append("a.AgentBranchId,              "); // 1
		query.append("a.Status,                     "); // 2
		query.append("a.StatusName,                 "); // 3
		query.append("a.TransactionDate,            "); // 4
		query.append("a.ReceiveCurrencyIsoCode,     "); // 5
		query.append("a.ReceiveAmount,              "); // 6
		query.append("a.SendAmount,                 "); // 7
		query.append("a.PayoutBranchId,             "); // 8
		query.append("a.ExchangeRate,               "); // 9
		query.append("a.PaymentModeId,              "); // 10
		query.append("a.PaymentModeName,            "); // 11
		query.append("a.AccountNumber,              "); // 12
		query.append("a.BankName,                   "); // 13
		query.append("a.BankBranch,                 "); // 14
		query.append("a.SenderFullName,             "); // 15
		query.append("a.SenderId,                   "); // 16
		query.append("a.SenderIDNumber,             "); // 17
		query.append("a.SenderIDType,               "); // 18
		query.append("a.SenderAddress,              "); // 19
		query.append("a.SenderIDDateExpiry,         "); // 20
		query.append("a.SenderDateofBirth,          "); // 21
		query.append("a.SenderCityId,               "); // 22
		query.append("a.SenderCityName,             "); // 23
		query.append("a.SenderStateId,              "); // 24
		query.append("a.SenderStateName,            "); // 25
		query.append("a.SenderCountryIsoCode,       "); // 26
		query.append("a.SenderCountryName,          "); // 27
		query.append("a.SenderPhoneMobile,          "); // 28
		query.append("a.ReceiverFullName,           "); // 29
		query.append("a.ReceiverCountryIsoCode,     "); // 30
		query.append("a.ReceiverCountryName,        "); // 31
		query.append("a.ReceiverStateId,            "); // 32
		query.append("a.ReceiverStateName,          "); // 33
		query.append("a.ReceiverCityId,             "); // 34
		query.append("a.ReceiverCityName,           "); // 35
		query.append("a.ReceiverAddress,            "); // 36
		query.append("a.ReceiverPhoneMobile,        "); // 37
		query.append("a.ReceiverPhoneHome,          "); // 38
		query.append("a.PurposeOfRemittanceId,      "); // 39
		query.append("a.PurposeOfRemittanceDesc,    "); // 40
		query.append("a.SourceOfFunds,              "); // 41
		query.append("a.isAcknowledged,             "); // 42
		query.append("a.credentialMode,             "); // 43
		query.append("a.isAddPayment,               "); // 44
		query.append("a.isAComplaintRaised,         "); // 45
		query.append("a.payeeBankId,                "); // 46
		query.append("a.accessRefNum,               "); // 47
		query.append("a.addPaymentStatus,           "); // 48
		query.append("b.createdDate,                "); // 49
		query.append(" DATEDIFF(MINUTE, b.putInvoiceDateTime, GETDATE()) AS putDiff ,"); // 50
		query.append(" c.branchName,                "); // 51
		query.append(" d.loginId,                   "); // 52
		query.append(" a.fee                     	"); // 53
		query.append(" FROM transfastReceiveInvoiceTransactions a ");
		query.append(" JOIN transfastRecvCPTransactionDtls b ON a.tfpin = b.tfpin AND a.groupId = b.groupId ");
		query.append(" LEFT JOIN BRANCHMASTER c ON b.branchId = c.branchId AND b.groupId = c.groupId  ");
		query.append(" LEFT JOIN usermaster d ON d.userId = b.agentId AND d.groupId = b.groupId ");
		query.append(" WHERE a.groupId = ? ");
		query.append(" AND b.userId = ?    ");
		
 
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		if (tfpin != null && !tfpin.trim().isEmpty()) 
		{
			query.append(" AND a.tfpin = ? ");
			params.add(tfpin);
			paramTypes.add(0);
		}
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			RGUtil.decryptRowData(result,12,15,17,19,20,21,28,29,36,37,38);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getReceiveFlowTransactionList", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
		} 
		finally 
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateRateConfirmationAmount(ArrayList txnData)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		
		try
		{
			insQry.append("	Update TransactionStatusDetails set ");
			insQry.append("		conversionRate = ?, 			");
			insQry.append("		amtCalculated = ? 				");			
			insQry.append(" where rgtn = ? 						");			
			
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)txnData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateRateConfirmationAmount inner catch ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(2));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updateRateConfirmationAmount outer catch ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(2));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}

	public ArrayList checkRateDecisionChanges(ArrayList txnData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
	
		query.append(" SELECT 					");
		query.append("	b.conversionRate,       "); 
		query.append("	b.amtCalculated,        "); 
		query.append("	a.conversionRate,       "); 
		query.append("	a.recvAmount            "); 
		query.append(" FROM  					");
		query.append("	Transactions a, TransactionStatusDetails b ");
		query.append(" WHERE					");
		query.append("		a.sendGroupId = ? 	");
		query.append(" AND 	a.rgtn = ?    		");
		query.append(" AND 	a.rgtn = b.rgtn    	");
		 
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in checkRateDecisionChanges", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(0));
		} 
		finally 
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		
		return result;	
	}


	public int updateRefundData(ArrayList txnData)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		
		try
		{
			insQry.append("	Update TransactionStatusDetails set ");
			
			if("refund".equalsIgnoreCase((String)txnData.get(1) == null ? "" : (String)txnData.get(1)))
			{
				insQry.append("		noOfAttempts = noOfAttempts+"+((String)txnData.get(8))+" 	");
			}
			else
			{
				insQry.append("		refundBy	= ?, 				");				
				insQry.append("		refundAmt 	= ?,				");			
				insQry.append("		totalRefundAmt = ?, 			");			
				insQry.append("		statusCode 	= ?, 				");			
				insQry.append("		subStatusCode = ? ,				");	
				
				if(!"".equalsIgnoreCase((String)txnData.get(3) == null ? "" : (String)txnData.get(3)))
					insQry.append("		refundUlId = ? ,				");	
				
				if(!"".equalsIgnoreCase((String)txnData.get(2) == null ? "" : (String)txnData.get(2)))
				{
					if ("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(9)))) 
            		{
                		insQry.append("refundDate = TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SS.FF3'), ");
            		}
            		else  
            		{
                		insQry.append("refundDate = CONVERT(DATETIME, ?, 121), ");
            		}
				}
				
				insQry.append("		noOfAttempts = noOfAttempts+"+((String)txnData.get(8))+" 	");	
			}
			
			insQry.append(" where rgtn = ? 						");		
			
			if("refund".equalsIgnoreCase((String)txnData.get(1) == null ? "" : (String)txnData.get(1)))
			{				
				params.add((String)txnData.get(0)); //rgtn
				paramTypes.add(0);				
			}
			else
			{
				params.add((String)txnData.get(1)); //refundBy
				paramTypes.add(0);				
				params.add((String)txnData.get(4));	//refundAmt
				paramTypes.add(0);
				params.add((String)txnData.get(5));	//totalRefundAmt
				paramTypes.add(0);
				params.add((String)txnData.get(6));	//statusCode
				paramTypes.add(0);
				params.add((String)txnData.get(7));	//subStatusCode
				paramTypes.add(0);
				
				if(!"".equalsIgnoreCase((String)txnData.get(3) == null ? "" : (String)txnData.get(3)))
				{
					params.add((String)txnData.get(3));	//refundUlId
					paramTypes.add(0);
				}
				
				if(!"".equalsIgnoreCase((String)txnData.get(2) == null ? "" : (String)txnData.get(2)))
				{
					params.add((String)txnData.get(2));	//refundDate
					paramTypes.add(0);
				}
				
				params.add((String)txnData.get(0)); //rgtn
				paramTypes.add(0);
				
				
	
				
			}
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)txnData.get(9));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateRefundData inner catch ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(9));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updateRefundData outer catch ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)txnData.get(9));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}
	public ArrayList getRgtnFromExtTxnId(String refNo, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		if("ALN".equalsIgnoreCase(groupId)) {
			query.append("		partnerTransactionId = ?	");
		}else {
			query.append("		extTxnId = ?			");
		}
		query.append("		and sendGroupId = ?		");
		
		params.add(refNo);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList transactionHistory(ArrayList userData) {

	    ArrayList<Object> params        = new ArrayList<>();
	    ArrayList<Integer> paramTypes   = new ArrayList<>();
	    ArrayList result                = new ArrayList();
	    StringBuffer query              = new StringBuffer();
	    String rgtn    = (String) userData.get(0);
        String groupId = (String) userData.get(1);

	    Logger.log("Inside transactionHistory", "TransactionQuery",  "transactionHistory",  null,  Logger.CRITICAL,  groupId);

	    try
	    {
	    	
	    	 query.append(" SELECT rgtn,											");
	    	 query.append("        statuscode,										");
	    	 query.append("        description,										");
	    	 query.append("        statusremarks,									");
	    	 query.append(" 	   gpiuetr,											");
	    	 query.append("        bookingdate,										");
	    	 query.append("        txnrefno,										");
	    	 query.append("        sendamount,										");
	    	 query.append("        triggerdate,										");
	    	 query.append("        RECVBANKNAME										");
	    	 query.append(" FROM   (SELECT a.rgtn,									");
	    	 query.append("                a.statuscode,							");
	    	 query.append("                b.description,							");
	    	 query.append("                a.statusremarks,							");
	    	 query.append("                d.bookingdate,							");			
	    	 query.append("                d.txnrefno,								");
	    	 query.append("                d.sendamount,							");
	    	 query.append("                a.triggerdate,							");
	    	 query.append("                d.RECVBANKNAME,							");
	    	 query.append("                (SELECT gpiuetr							");	
	    	 query.append("                 FROM   txnobpmstatusdtls c				");
	    	 query.append("                 WHERE  d.txnrefno = c.txnrefno			");
	    	 query.append("                        AND rownum = 1) GPIUETR,			");
	    	 query.append("                Row_number()								");
	    	 query.append("                  OVER (									");
	    	 query.append("                    partition BY a.statuscode			");
	    	 query.append("                    ORDER BY a.triggerdate ASC ) AS rn	");
	    	 query.append("					FROM									");
	    	 if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
	    		query.append(" TransactionStatusDetails_H a			");
	    	 else
	    		query.append(" TransactionStatusDetailsHistory a	");
	    	 query.append("                JOIN	status b							");
	    	 query.append("                  ON a.statuscode = b.statuscode			");
	    	 query.append("                JOIN transactions d						");
	    	 query.append("                  ON a.rgtn = d.rgtn						");
	    	 query.append("         WHERE  a.rgtn = ?								");
	    	 query.append("                AND a.recordstatus = 'A')				");
	    	 query.append(" WHERE  rn = 1											");
	    	 query.append(" ORDER  BY triggerdate ASC 								");
	        
	        params.add(rgtn);
	        paramTypes.add(0);

	        Logger.log("transactionHistory query: " + query.toString(),  "TransactionQuery.java",  "transactionHistory", null,  Logger.CRITICAL,  groupId);

	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);

	        Logger.log("DB Result: " + result,   "TransactionQuery.java",  "transactionHistory",  null,  Logger.CRITICAL,  groupId);

	    } catch (Throwable t) {
	        Logger.log("Error in transactionHistory",  "TransactionQuery.java",  "transactionHistory", t,   Logger.CRITICAL, groupId);

	    } finally {
	        query = null;
	        params = null;
	        paramTypes = null;
	    }

	    return result;
	}
	
	public ArrayList getMerchantTransactionList(ArrayList txnListData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String groupId =  (String)txnListData.get(0);

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			query.append(" SELECT							");					
			query.append("		a.rgtn,	 					");// 0   
			query.append("		b.statusCode, 				");// 1   
			query.append("		c.description, 				");// 2   
			query.append("		c.userDescription,			");// 3   
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 4   
			query.append("		a.sendCountryCode,			");// 5   
			query.append("		a.sendCurrencyCode,			");// 6   
			query.append("		a.sendAmount,				");// 7   
			query.append("		a.sendModeCode,				");// 8   
			query.append("		d.programName,				");// 9   
			query.append("		a.recvNickName,				");// 10  
			query.append("		a.recvFirstName,			");// 11  
			query.append("		a.recvMiddleName,			");// 12  
			query.append("		a.recvLastName,				");// 13  
			query.append("		e.userId,					");// 14  
			query.append("		e.firstName,				");// 15  
			query.append("		e.lastName,					");// 16  
			query.append("		a.recvEmailId,				");// 17 
			query.append("		a.recvCountryCode,			");// 18
			query.append("		f.country,					");// 19
			query.append("		a.recvCurrencyCode,			");// 20
			query.append("		a.recvAmount,				");// 21
			query.append("		a.receiveModeCode,			");// 22
			query.append("		c.userDescription,			");// 23
			query.append("		b.payAmount,				");// 24
			query.append("		a.txnRefNo,					");// 25
			query.append("		a.programCode,				");// 26
			query.append("		b.serviceTaxAmt,			");// 27
			query.append("		b.eduCessTaxAmt,			");// 28
			query.append("		b.highEduCessTaxAmt,		");// 29
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 30
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 31 
			query.append("		a.conversionRate,			");// 32
			query.append("		a.NETRATEAPPLIED,			");// 33
			query.append("		a.FAVORITEFLAG,				");// 34
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 35
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.expDeliveryDate_tz, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	// 36
			query.append("		g.txnType	,			    ");// 37
			query.append("		a.totalFee,				    ");// 38
			query.append("		a.convSendAmount,			");// 39
			query.append("		a.wisetransactiondid,		");// 40
			query.append("		a.quoteId,					");// 41
			query.append("		a.rateExpirationTime,		");// 42
			query.append("		a.viaTransactionId,			");// 43
			query.append("		a.viaTransactionUuid,		");// 44
			query.append("		a.viaFolioId,				");// 45
			query.append("		a.luluTransactionId,		");// 46
			query.append("		a.bankRefNo,				");// 47
			query.append("		a.SUBPURPOSEDESC,			");// 48
			query.append("		a.PROCESSINGPARTNER		,	");// 49
			query.append("		a.refCode,					");// 50
			query.append("		u.loginId	,				");// 51
			query.append("		a.noOfAttempts,				");// 52
			query.append("		a.txnAmtPayable,				");// 53
			query.append("		(select substatus.userdescription from substatusmap , substatus where substatusmap.substatuscode=b.substatuscode and substatusmap.statuscode=b.statusCode and substatusmap.substatuscode = substatus.substatuscode),				");// 54
			query.append("		b.substatuscode,			");// 55
			query.append("		a.payModeTypeCharges4,		");// 56
			
			if("RXM".equals(groupId))
				query.append("		CASE WHEN gp.purpose IS NOT NULL THEN gp.purpose ELSE a.fircPurpose END AS FIRCPUPOSE				");// 57
			else
				query.append("		a.fircPurpose				");// 57
			
			query.append("		,e.additionalInfo10				");// 58
			
			query.append(" FROM								");
			query.append("		Transactions a LEFT JOIN TransactionTechnicalDetails g ON a.rgtn = g.rgtn LEFT JOIN usermaster u ON a.sendGroupId=u.groupId and a.sendUserId=u.userId		"); 
			
			if("RXM".equals(groupId))
			{
				query.append(" LEFT JOIN GroupPurpose gp ON convert(varchar, gp.purposeId) = convert(varchar,a.fircPurpose)	");
				query.append("		LEFT JOIN TxnCipDtls g1  ON a.rgtn = g1.rgtn		");
				query.append("		LEFT JOIN TxnIbtrDtls h ON a.rgtn = h.rgtn		");
				query.append("		LEFT JOIN TxnWireDtls i ON a.rgtn = i.rgtn		");
				query.append("		LEFT JOIN TxnAchDtls j  ON a.rgtn = j.rgtn		");
			}
			query.append("		,TransactionStatusDetails b,	");  
			query.append("		Status c,					");  
			query.append("		GrpCntCurSendModeProgram d,	");  
			query.append("		Sender e,					");
			query.append("		Country f					");
			query.append(" WHERE							");			
			query.append("		a.rgtn	= b.rgtn			");			
			query.append(" AND	b.statusCode = c.statusCode	");			
			query.append(" AND	a.sendModeCode = d.sendModeCode		");	
			query.append(" AND	a.sendCountryCode = d.countryCode	");
			query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
			query.append(" AND	a.programCode = d.programCode		");
			query.append(" AND	a.sendGroupId = d.groupId			");
																		
			query.append(" AND	a.sendGroupId = e.groupId	");			
			query.append(" AND	a.sendUserId = e.userId		");				
			//query.append(" AND	a.sendLoginId = e.loginId	");	
			query.append(" AND	a.recvCountryCode = f.countryCode	");	
																		
			query.append(" AND	b.recordStatus = 'A'		");			
			query.append(" AND	a.sendGroupId = ?			");			
			params.add((String)txnListData.get(0));										
			paramTypes.add(0);		
			
			//userId
			if (!((String)txnListData.get(7)).equals(""))										
			{	
				query.append(" AND	a.sendUserId = ?			");	
				params.add((String)txnListData.get(7));										
				paramTypes.add(0);	
			}
													
			//rgtn															
			if (!((String)txnListData.get(2)).equals(""))										
			{															
				query.append(" AND	a.rgtn = ?			");				
				params.add((String)txnListData.get(2));										
				paramTypes.add(0);										
			}
			
			//recvNickName
			if (!((String)txnListData.get(3)).equals(""))
			{
				query.append(" AND	a.recvNickName = ?			");
				params.add((String)txnListData.get(3));
				paramTypes.add(0);
			}
			
			//statusCode
			if (!((String)txnListData.get(4)).equals(""))
			{
				query.append(" AND b.statusCode = ?			");
				params.add((String)txnListData.get(4));
				paramTypes.add(0);
			}
	
			//bookingDate
			if (!((String)txnListData.get(5)).equals("") && !((String)txnListData.get(6)).equals(""))
			{
							
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnListData.get(0))))
					query.append(" AND a.bookingDate BETWEEN TO_DATE(? || ' 00:00', 'DD-MM-YYYY HH24:MI') AND TO_DATE(? || ' 23:59', 'DD-MM-YYYY HH24:MI') ");
				else
					query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
				
				params.add((String)txnListData.get(5)); 
				paramTypes.add(0);	
				params.add((String)txnListData.get(6)); 
				paramTypes.add(0);	
			}
			
			if (!((String)txnListData.get(7)).equals(""))										
			{
				query.append(" AND e.userId = ?					");
				params.add((String)txnListData.get(7));
				paramTypes.add(0);
			}
			
			if (!((String)txnListData.get(8)).equals(""))										
			{
				query.append(" AND a.recvAgencyId = ?			");
				params.add((String)txnListData.get(8));
				paramTypes.add(0);
			}
			
			query.append(" ORDER BY a.bookingDate DESC			");

			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnListData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, (String)txnListData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateTransactionStatus(String rgtn, String groupId, String prevStatusCode, String newStatusCode, String updatedBy, String disbRefNO)
	{ 
		ArrayList<String> quries = new ArrayList<>();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails SET		");
			updQry.append("		statusCode	= ?						");
			updQry.append("		,updatedDate	= GETDATE()			");
			updQry.append("		,updatedBy	= ?						");
			updQry.append("	WHERE 									");
			updQry.append("		rgtn			= ?					");	
			updQry.append("		AND statusCode		= ?					");	
			updQry.append("		AND recordStatus 	= 'A'				");	
			
			params.add(newStatusCode);
			paramTypes.add(0);
			
			params.add(updatedBy);
			paramTypes.add(0);
			
			params.add(rgtn);
			paramTypes.add(0);
			
			params.add(prevStatusCode);
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			quries.add(updQry.toString());

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();
			updQry = new StringBuffer();

			updQry.append(" Update Transactions set bankRefNo = ? WHERE rgtn = ?			");

			
			params.add(disbRefNO);
			paramTypes.add(0);

			params.add(rgtn);
			paramTypes.add(0);	
			
			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			
			Logger.log("inside updateTransactionStatus update queryyyyyyyy "+updQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO, groupId);

			//updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserTransactionStatus update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getTransactionDetailsWithoutSendAgent(String groupId, String loginId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");
		query.append("		c.description, 				");
		query.append("		c.userDescription,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//4
		query.append("		a.sendCountryCode,			");//5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.sendAmount,				");//7
		query.append("		a.sendModeCode,				");
		query.append("		d.programName,				");
		query.append("		a.recvNickName,				");//10
		query.append("		a.recvFirstName,			");
		query.append("		a.recvMiddleName,			");
		query.append("		a.recvLastName,				");
		query.append("		a.recvAddress,				");
		query.append("		a.recvMobileNo,				");//15
		query.append("		a.receiveModeCode,			");
		query.append("		e.receiveModeDesc,			");
		query.append("		a.recvAccNumber,			");
		query.append("		a.recvAccType,				");
		query.append("		a.recvBankName,				");//20
		query.append("		a.recvBankBranch,			");
		query.append("		b.subStatusCode,			");
		query.append("		a.recvAmount,				");//23
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");//25
		query.append("		a.programCode,				");//26
		query.append("		a.groupTransactionId,		");//27
		query.append("		a.recvEmailId,				");//28
		query.append("		a.recvBankState,			");//29
		query.append("		a.recvNearestLogisticCity,	");//30	
		query.append("		b.payAmount,				");//31
		query.append("		b.serviceTaxAmt,			");//32
		query.append("		b.eduCessTaxAmt,			");//33
		query.append("		b.highEduCessTaxAmt,		");//34
		query.append("		a.txnRefNo,					");//35
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm			
		}
		else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm
		}
		
		query.append("		a.groupTxnFee + a.custTxnFee fee,		");//38
		query.append("		a.groupTxnFee, 				");//39
		query.append("		a.custTxnFee,				");//40
		query.append("		a.conversionRate, 			");//41
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	//42
		query.append("		a.fircPurpose,				");//43
		
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode = 'CIP' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode = 'IBTR' THEN f.bankName	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.bankName		");
		query.append("			ELSE ''											");
		query.append("		END bankName,										");//44
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//45
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bankBranch		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bankBranch	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankBranch	");
		query.append("			ELSE ''											");
		query.append("		END bankBranch,										");//46
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.traceNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.traceNo		");
		query.append("			ELSE ''											");
		query.append("		END traceNo,										");//47
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.swiftCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.swiftCode		");
		query.append("			ELSE ''											");
		query.append("		END swiftCode,										");//48
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bsbCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bsbCode		");
		query.append("			ELSE ''											");
		query.append("		END bsbCode,										");//49
		query.append("		i.achAccId,					");//50
		query.append("		a.personalMsg,				");//51
		query.append("		a.expDeliveryDate,			");//52
		query.append("		a.sendUserId,				");//53
		query.append("		b.mandateType,				");//54
		query.append("		a.purposeDesc,				");//55
		query.append("		a.interimSendAmount,		");//56
		query.append("		a.interimConversionRate,	");//57
		query.append("		j.loyaltyPts	,			");//58
		query.append("		a.sendRoleId,				");//59
		query.append("		a.agencyId,					");//60
		query.append("		a.branchId,					");//61
		query.append("		a.agentId,					");//62
		query.append("		a.interimCountryCode,		");//63
		query.append("		a.interimCurrencyCode,		");//64
		query.append("		a.conversionRate,			");//65
		query.append("		a.payModeType1	,			");//66
		query.append("		a.txnAmtPayable	,			");//67
		query.append("		a.recvState	,				");//68
		query.append("		a.recvCity	,				");//69
		query.append("		a.recvPinCode,				");//70
		query.append("		a.CONVERSIONRATEAPPLIED,	");//71
		query.append("		a.feeType,					");//72
		query.append("		a.recvMicr,					");//73
		query.append("		f.sendAccId,				");//74
		query.append("		a.fircSubPurpose,			");//75
		query.append("		a.subPurposeDesc,			");//76
		query.append("		a.fixedAmountFlag	,		");//77
		query.append("		g.displayName	,			");//78
		query.append("		a.NETRATEAPPLIED,			");//79
		query.append("		a.totalFee	,				");//80
		query.append("		g.sourceOfFund,				");//81
		query.append("		a.receiveModeCode,			");//82
		query.append("		a.pepStatus,				");//83
		if(groupId.equals("ALN"))
		{
			query.append(" a.bookingDate_tz,			");		//84
		}else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//84

		}
		query.append("		a.expDeliveryDate_tz,		");//85
		query.append("		a.enteredAmount,			");//86
		query.append("		a.convSendAmount,			");//87
		query.append("		m.txnType	,				");//88
		query.append("		gp.purposeId	,			");//89
		query.append("		gp.purpose	,				");//90
		query.append("		sp.subPurposeId	,			");//91
		query.append("		sp.subPurpose,				");//92
		query.append("		gp.purposeCode	,			");//93
		query.append("		o.sortCode	,				");//94
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR((a.bookingDate_tz + interval '2' HOUR ),'YYYY-MM-DD HH24:MI:SS'), 	");//95		
		}
		else
		{
			query.append("		DATEADD(HOUR, 2, a.bookingDate_tz), ");//95
		}
		query.append("		a.dealRateI,					");//96
		query.append("		a.feeTax,					");//97
		query.append("		a.feeTaxPercentage	,		");//98
		query.append("		a.wisetransactiondid,		");//99
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR(a.bookingDate_tz,'YYYY-MM-DD HH24:MI:SS'), 		");//100		
		}
		else
		{
			query.append("	FORMAT(a.bookingDate_tz,'yyyy-MM-dd hh:mm:ss tt'), 		");//100
		}
		query.append("		a.bookingDate,				");//101
		query.append("		a.bookingDate_tz,			");//102
		query.append("		a.sendAmtBenefit,			");//103
		query.append("		a.recvAmtBenefit,			");//104
		query.append("		a.feeBenefit,				");//105
		query.append("		a.payModeType1,				");//106
		query.append("		a.payModeTypeCharges1,		");//107
		query.append("		a.payModeType2,				");//108
		query.append("		a.payModeTypeCharges2,		");//109
		query.append("		a.payModeType3,				");//110
		query.append("		a.payModeTypeCharges3,		");//111
		query.append("		a.payModeType4,				");//112
		query.append("		a.payModeTypeCharges4,		");//113
		query.append("		a.payModeType5,				");//114
		query.append("		a.payModeTypeCharges5,		");//115
		query.append("		a.payModeTypeAmount1,		");//116
		query.append("		a.payModeTypeFee1,			");//117
		query.append("		a.payModeTypeAmount2,		");//118
		query.append("		a.payModeTypeFee2,			");//119
		query.append("		a.payModeTypeAmount3,		");//120
		query.append("		a.payModeTypeFee3,			");//121
		query.append("		a.payModeTypeAmount4,		");//122
		query.append("		a.payModeTypeFee4,			");//123
		query.append("		a.payModeTypeAmount5,		");//124
		query.append("		a.payModeTypeFee5,			");//125
		query.append("		a.quoteId,					");//126
		query.append("		a.rateExpirationTime,		");//127
		query.append("		a.luluTransactionId,		");//128
		query.append("		a.bankRefNo,				");//129
		query.append("		b.amtArrivedDate,			");//130
		query.append("		b.dealUtilzeDate,			");//131
		query.append("		b.riskClearDate	,			");//132
		query.append("		a.PROCESSINGPARTNER,		");//133
		query.append("		a.QUOTEDETAILS,				");//134
		query.append("		a.RECVADDRESS2,				");//135
		query.append("		i.routingNumber,			");//136
		query.append("		a.iscomplianceApp,			");//137
		query.append("		a.complianceRuleApplied ,	");//138
		query.append("		a.viaFolioId ,				");//139
		query.append("		a.refCode 	,				");//140
		 
		query.append("		g1.docName 	,				");//141
		query.append("		g1.docIdNumber 	,				");//142
		query.append("		g1.issueDate 	,				");//143
		query.append("		g1.EXPIRYDATE 	,				");//144
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		(select country from Country where countryCode = g1.idDocOrigin FETCH FIRST 1 rows only) as idDocOrigin , 	");//145
		}
		else
		{
			query.append("		(select top 1 country from Country where countryCode = g1.idDocOrigin) as idDocOrigin		,				");//145
		}		
		query.append("		a.backendChargesCalculated 	,				");//146
		query.append("		a.recvMicr, 				"); //147
		query.append("		  g.displayname ,			"); //148
		
		if(groupId.equals("ALN"))
			query.append("		  a.recvBranchId 			"); //149
		else 
			query.append("		  '' 			"); //149
		
		query.append("		, a.backendChargesOn 			"); //150
		query.append("		,c1.country as 'recvNationality' 	"); //151
		query.append("		,r1.relationship 					"); //152
		query.append("		,a.feeFlatPercFlag 					"); //153
		query.append("		, '' 					"); //154
		query.append("		, '' 					"); //155
		query.append("		, (Select loginId from Usermaster um1 where a.agentId=um1.userId) as 'TellerName' 					"); //156
		query.append("		, a.LIMITCURRENCYCODE 						"); //157
		query.append("		, a.LIMITSENDAMOUNT 						"); //158
		query.append("		, a.LIMITCONVERSIONRATE 					"); //159
		query.append("		,  '' ,  '',  '',  '',  '',  ''	,  '' , '', '' , '' , '' , '' , '', ''				"); //160-173
		query.append("		, rc1.bankbranch	 				"); //174
		query.append("		, '', '', ''				 		"); //175-177
		query.append("		, '', '', '', '', '', '', ''		"); //178-184	
		query.append("		, ums.firstName as 'senderfirstname' 							"); //185
		query.append("		, ums.middleName as 'sendermiddlename' 							"); //186
		query.append("		, ums.lastName as 'senderlastname' 							"); //187
		query.append("		, b.PAYOUTPROCESSINGPARTNER						"); //188
		query.append("		, rc1.relationship						"); //189 --added by yash
		query.append("		, g1.iddocorigin						"); //190 --added by yash
		query.append("		, g1.form_issdate						"); //191 --added by yash
		query.append("		, g1.form_expdate						"); //192 --added by yash
		query.append("		, FORMAT(a.bookingDate,'yyyy-MM-dd')	"); //193 --added by yash
		query.append("		, FORMAT(a.bookingDate,'yyyyMMdd')		"); //194 --added by adn
		query.append("		, FORMAT(a.bookingDate,'MM-dd-yyyy')	"); //195 --added by adn
		query.append("		, a.corrBankId							"); //196 --added by adn recvBankID
		query.append("		, (select c2.country from country c2 where c2.countryCode = a.recvCountryCode AND c2.isActive = 'Y' ) AS 'recvCountryName' "); //197 --added by adn KORI //recvCountry name
		query.append("		, g1.form_issdate_new					"); //198 --added by yash
		query.append("		, g1.form_expdate_new					"); //199 --added by yash
		query.append("		,  FORMAT(GETDATE(), 'dd-MM-yyyy')		"); //200 --added by adn //31-12-2024//HABIB
		query.append("		,  g1.form_issdate_new1		"); //201 --added by Yash dd-MMM-yyyy
		query.append("		,  g1.form_expdate_new1		"); //202 --added by Yash dd-MMM-yyyy
		query.append("		,  a.personalMsg			"); //203 --added by SHIFT
		query.append("      ,  a.recvRelationship       "); //204 -- RecvRelationship
		query.append("      , (select top 1 country from Country where countryCode = a.recvCountryCode and isActive = 'Y') as 'receiverCountryName1' "); //205 -- RecvCountryName
		
		query.append(" 	,''				"); 
		query.append(" 	,''				"); 
		query.append(" 	,''				"); 
		query.append(" 	,''				"); 
		query.append(" 	,'' ,'','','','','' "); 
		query.append(" ,quoteId			");//216
		query.append(" ,recvComments	");//217
		query.append(" ,g1.doctype		");//218
		query.append(" ,a.receiverType	");//219
		query.append(" FROM																										");
		query.append("		Transactions a																						");
		query.append("			LEFT JOIN TxnCipDtls f on a.rgtn=f.rgtn LEFT JOIN (select sendAccId,sortcode from senderaccount) o ON f.sendAccId = o.sendAccId 		");		
		query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn			");
		query.append("			LEFT JOIN TxnLoyaltyDtls j ON a.rgtn = j.rgtn		");
		query.append("			LEFT JOIN TxnKycDtls k  ON a.rgtn = k.rgtn LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) g ON g.sourceOfFund = k.sourceOFFunds and g.groupId =k.groupId 		");
		query.append("			LEFT JOIN TransactionTechnicalDetails m ON a.rgtn = m.rgtn		");
		query.append("			LEFT JOIN GroupPurpose gp ON  a.fircPurpose = gp.purposeid and a.sendGroupId=gp.groupId "); //a.fircPurpose = gp.purposeId and 
		query.append("			LEFT JOIN GroupSubPurpose sp ON a.subPurposeDesc = sp.subPurpose and a.sendGroupId=sp.groupId and a.fircPurpose=sp.purposeId		"); //a.fircSubPurpose = sp.subPurposeId and 
		query.append("			LEFT JOIN Receiver rc1 ON a.sendGroupId = rc1.groupId AND a.recvUserId = rc1.userId AND a.recvNickName = rc1.nickName	");
		query.append("			LEFT JOIN Country c1 ON c1.countryCode = rc1.FIELD1						");
		query.append("			LEFT JOIN Relationship r1 ON r1.relationshipValue = rc1.relationship	");		
		
		//query.append("		, TransactionStatusDetails b	");
		
		query.append("	LEFT JOIN ( SELECT srd.userid,srd.doctype,srd.docidnumber,srd.issuedate,srd.expirydate,srd.iddocorigin, dm.docName,FORMAT(srd.issuedate, 'yyyy-dd-MM') as form_issdate,FORMAT(srd.expirydate, 'yyyy-dd-MM') as form_expdate, FORMAT(srd.issuedate, 'yyyy-MM-dd') as form_issdate_new,FORMAT(srd.expirydate, 'yyyy-MM-dd') as form_expdate_new, FORMAT(srd.issuedate, 'dd-MMM-yyyy') as form_issdate_new1,FORMAT(srd.expirydate, 'dd-MMM-yyyy') as form_expdate_new1 FROM senderriskdocuploaddetails srd ,DocumentMaster dm WHERE  srd.docType=dm.docType AND srd.docIdNumber not like'%ADDTXNDOC%' AND srd.ISEXPIRED = 'N' AND dm.idFor='SEND') g1 ON g1.userid = a.senduserid , TransactionStatusDetails b ,");
		
		query.append("		 UserMaster ums,	");
		query.append("		Status c,					");
		query.append("		GrpCntCurSendModeProgram d,	");
		query.append("		ReceiveMode e				");			 
		query.append(" WHERE									");
		query.append("		a.rgtn	= b.rgtn					");
		
		query.append(" AND	b.statusCode = c.statusCode			");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");	  
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");	
		query.append(" AND a.senduserid = ums.userId	");
		query.append(" AND a.sendGroupId = ums.groupId	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		/*if(!(loginId.equals("")))
		{
			query.append(" AND	a.sendLoginId = ?			");
			
			params.add(loginId);
			paramTypes.add(0);
		}*/
		

		try
		{
			 Logger.log("getTransactionDetails : "+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList findTraceNoAUExcludeRgtn(ArrayList params) {
	    ArrayList<Object> queryParams = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer sql = new StringBuffer();
	    
	    String groupId = (String) params.get(0);
	    String utrValue = (String) params.get(1);
	    String excludeRgtn = (String) params.get(2);
	    
	    sql.append("SELECT utrid FROM auUTRDtls ");
	    sql.append("WHERE branch_utr = ? AND rgtn != ? ");
	    
	    queryParams.add(utrValue);
	    paramTypes.add(0);
	    queryParams.add(excludeRgtn);
	    paramTypes.add(0);
	    
	    ArrayList result = null;
	    try {
	        result = repository.getRepositoryItems(sql, queryParams, paramTypes, groupId);
	    } catch (Throwable t) {
	        Logger.log("Error in findTraceNoAUExcludeRgtn", "TransactionQueries.java", 
	            "findTraceNoAUExcludeRgtn", t, Logger.CRITICAL, groupId);
	    }
	    
	    return result;
	}
	
	public boolean checkUTRRecordExists(String rgtn, String utrPosition, String groupId) {
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer sql = new StringBuffer();
	    
	    sql.append("SELECT COUNT(*) FROM auUTRDtls ");
	    sql.append("WHERE rgtn = ? AND utr_position = ? ");
	    
	    params.add(rgtn);
	    paramTypes.add(0);
	    params.add(utrPosition);
	    paramTypes.add(0);
	    
	    ArrayList result = null;
	    try {
	        result = repository.getRepositoryItems(sql, params, paramTypes, groupId);
	        
	        if (result != null && !result.isEmpty()) {
	            Object[] row = (Object[]) result.get(0);
	            int count = row[0] != null ? Integer.parseInt(row[0].toString()) : 0;
	            return count > 0;
	        }
	    } catch (Throwable t) {
	        Logger.log("Error in checkUTRRecordExists", "TransactionQueries.java", "checkUTRRecordExists", t, Logger.CRITICAL, groupId);
	    }
	    
	    return false;
	}
	
	public int insertUTRByLocation(ArrayList params) {
	    ArrayList<Object> insertParams = null;
	    ArrayList<Integer> paramTypes = null;
	    StringBuffer insQry = new StringBuffer();
	    int insertResult = -1;
	    
	    String utrValue = (String) params.get(0);
	    String rgtn = (String) params.get(1);
	    String utrPosition = (String) params.get(2);  // UTR1, UTR2, or UTR3
	    String userId = (String) params.get(3);
	    String groupId = (String) params.get(4);
	    
	    String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
	    
	    try {
	        insQry.append(" INSERT INTO auUTRDtls (          ");
	        insQry.append("     rgtn,                        ");
	        insQry.append("     branch_utr,                  ");
	        insQry.append("     utr_position,                ");
	        insQry.append("     updatedby_branch,            ");
	        insQry.append("     updateddate_branch,          ");
	        insQry.append("     createdBy,                   ");
	        insQry.append("     createdDate                  ");
	        insQry.append(" )                                ");
	        insQry.append(" VALUES (                         ");
	        insQry.append(" ?,                               ");  // rgtn
	        insQry.append(" ?,                               ");  // branch_utr
	        insQry.append(" ?,                               ");  // utr_position
	        insQry.append(" ?,                               ");  // updatedby_branch
	        insQry.append(" " + currentdatetime + ",         ");  // updateddate_branch
	        insQry.append(" ?,                               ");  // createdBy
	        insQry.append(" " + currentdatetime + "          ");  // createdDate
	        insQry.append(" )                                ");
	        
	        insertParams = new ArrayList<Object>();
	        paramTypes = new ArrayList<Integer>();
	        
	        insertParams.add(rgtn);
	        paramTypes.add(0);
	        insertParams.add(utrValue);
	        paramTypes.add(0);
	        insertParams.add(utrPosition);
	        paramTypes.add(0);
	        insertParams.add(userId);
	        paramTypes.add(0);
	        insertParams.add(userId);
	        paramTypes.add(0);
	        
	        try {
	            insertResult = repository.executeQuery(insQry, insertParams, paramTypes, groupId);
	        } catch (Throwable t) {
	            Logger.log("Error executing insert query", "TransactionQueries.java", 
	                "insertUTRByLocation", t, Logger.CRITICAL, groupId);
	            insertResult = -1;
	        }
	    } catch (Throwable t) {
	        Logger.log("Error in insertUTRByLocation", "TransactionQueries.java", 
	            "insertUTRByLocation", t, Logger.CRITICAL, groupId);
	        insertResult = -1;
	    } finally {
	        insQry = null;
	        insertParams = null;
	        paramTypes = null;
	    }
	    
	    return insertResult;
	}

	public int updateUTRByLocation(ArrayList params) {
	    ArrayList<Object> updateParams = null;
	    ArrayList<Integer> paramTypes = null;
	    StringBuffer updQry = new StringBuffer();
	    int updateResult = -1;
	    
	    String utrValue = (String) params.get(0);
	    String rgtn = (String) params.get(1);
	    String utrPosition = (String) params.get(2);  // UTR1, UTR2, or UTR3
	    String userId = (String) params.get(3);
	    String groupId = (String) params.get(4);
	    
	    String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
	    
	    try {
	        updQry.append(" UPDATE auUTRDtls SET                ");
	        updQry.append("     branch_utr = ?,                 ");
	        updQry.append("     updatedby_branch = ?,           ");
	        updQry.append("     updateddate_branch = " + currentdatetime);
	        updQry.append(" WHERE rgtn = ? AND utr_position = ? ");
	        
	        updateParams = new ArrayList<Object>();
	        paramTypes = new ArrayList<Integer>();
	        
	        updateParams.add(utrValue);
	        paramTypes.add(0);
	        updateParams.add(userId);
	        paramTypes.add(0);
	        updateParams.add(rgtn);
	        paramTypes.add(0);
	        updateParams.add(utrPosition);
	        paramTypes.add(0);
	        
	        try {
	            updateResult = repository.executeQuery(updQry, updateParams, paramTypes, groupId);
	        } catch (Throwable t) {
	            Logger.log("Error executing update query", "TransactionQueries.java", 
	                "updateUTRByLocation", t, Logger.CRITICAL, groupId);
	            updateResult = -1;
	        }
	    } catch (Throwable t) {
	        Logger.log("Error in updateUTRByLocation", "TransactionQueries.java", 
	            "updateUTRByLocation", t, Logger.CRITICAL, groupId);
	        updateResult = -1;
	    } finally {
	        updQry = null;
	        updateParams = null;
	        paramTypes = null;
	    }
	    
	    return updateResult;
	}
	
	public String getTraceNoByRgtn(String rgtn, String groupId) {
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer sql = new StringBuffer();

	    sql.append("SELECT branch_utr FROM auUTRDtls ");
	    sql.append("WHERE rgtn = ? AND branch_utr IS NOT NULL ");
	    sql.append("ORDER BY utr_position ");

	    params.add(rgtn);
	    paramTypes.add(0);

	    ArrayList result = null;
	    try {
	        result = repository.getRepositoryItems(sql, params, paramTypes, groupId);
	    } catch (Throwable t) {
	        Logger.log("Error in getTraceNoByRgtn", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
	    }

	    if (result != null && !result.isEmpty()) {
	        // Join multiple UTRs with comma
	        List<String> utrs = new ArrayList<>();
	        for (int i = 0; i < result.size(); i++) {
	            Object[] row = (Object[]) result.get(i);
	            if (row[0] != null) {
	                utrs.add(row[0].toString());
	            }
	        }
	        return String.join(",", utrs);
	    }
	    
	    return "";
	}

	
}