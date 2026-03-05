/*
 * @(#)GroupFeeBreakUp.java	 24-April-2012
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
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.PromoApplicableDataObj;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			GroupFeeBreakUp

*  Class Description:	This class use to manage GroupFeeBreakUp details.

*  Methods List:       
*  

    public int addGroupFeeBreakUp(ArrayList groupcontactInfo);
	
	public int modifyGroupFeeChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupFeeBreakUpData(ArrayList feeData);
	
	public int modifyGroupFee(ArrayList grpCtryCurrencyInfo);
	
	public TransactionDataObj computeFee(TransactionDataObj txnObj);
	
	public TransactionDataObj getGroupFeeBreakUp(TransactionDataObj txnObj);
	
	public ArrayList getSendProgramFeeList(ArrayList feeData);
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupFeeBreakUpAction.jsp

*  Version:				1.00,  24-April-2012

*  Author:				Shankar
*/

public class GroupFeeBreakUp implements Serializable{
	
	// FBERR1001 = "Fee Not Define."
	private String feeErrCode = "";  //Fee BreakUp Error Code starts from 1001 eg : FBERR1001
	private String feeErrMsg = "";
	private HashMap feeErrParam = new HashMap();

	/**
	 * Stores amount user wishes to transact
	 */
	double  transactionAmt	= 0.0;
	
	float	groupTxnFee   			= 0.0f;
	String	isGroupFeeApplicable	= null;
	float	custTxnFee   			= 0.0f;
	String	isCustFeeApplicable		= null;
	String	flatPercFlag			= null;
	String	feeType					= null;
	double	totalFee				= 0.0;
	float	merchantTxnFee   		= 0.0f;
	String	isMerchantFeeApplicable	= "N";
	String	merchFeeFlatPercFlag	= "F";
	double	amountDiscount			= 0.0;
	
	//big Decimal
	BigDecimal transactionAmtBD = new BigDecimal("0.0");
	BigDecimal groupTxnFeeBD 	= new BigDecimal("0.0");
	BigDecimal custTxnFeeBD 	= new BigDecimal("0.0");
	BigDecimal totalFeeBD 		= new BigDecimal("0.0");
	BigDecimal merchantTxnFeeBD = new BigDecimal("0.0");
	BigDecimal amountDiscountBD = new BigDecimal("0.0");
	
	BigDecimal feeTaxBD 				= new BigDecimal("0.0");
	BigDecimal eduCessBD 				= new BigDecimal("0.0");
	BigDecimal higherEduCessBD 			= new BigDecimal("0.0");
	BigDecimal defaultFeeTaxFlatBD 		= new BigDecimal("0.0");
	BigDecimal payAmtMinusLowerLimitBD 	= new BigDecimal("0.0");
	BigDecimal maxfeeTaxAllowedBD 		= new BigDecimal("0.0");
 	BigDecimal lowerLimtBD 				= new BigDecimal("0.0");
	BigDecimal feeTaxAmtBD 				= new BigDecimal("0.0");
	BigDecimal eduCessAmtBD 			= new BigDecimal("0.0");
	BigDecimal higherEduCessAmtBD 		= new BigDecimal("0.0");
	BigDecimal payAmountBeforeTaxBD 	= new BigDecimal("0.0");
	BigDecimal payAmountBD 				= new BigDecimal("0.0");
	BigDecimal payAmountBD1 			= new BigDecimal("0.0");
	BigDecimal maxFeeTaxAllowedBD 		= new BigDecimal("0.0");
	BigDecimal computedFeeTaxBD 		= new BigDecimal("0.0");
	
	DecimalFormat dfExRate 			= new DecimalFormat("#.00###");
	
	String lowerLimt = "",  compoundType = "", defaultFeeTaxFlat = "", feeTax = "", feeTaxFlatPercFlag =  "",  eduCessTax  = "",  eduCessFlatPercFlag  = "",
			highEduCessTax   = "", highEduCessFlatPercFlag =  "",  maxFeeTaxAllowed = "", maxFeeTaxAllowedApplicable = "";
	
	double feeTaxD = 0.0d, eduCessD = 0.0d, higherEduCessD = 0.0d,  defaultFeeTaxFlatD = 0.0d, payAmtMinusLowerLimitD = 0.0d, maxfeeTaxAllowedD = 0.0d, lowerLimtD = 0.0d;
	double feeTaxAmtD = 0.0d, eduCessAmtD = 0.0d, higherEduCessAmtD = 0.0d, payAmountBeforeTaxD = 0.0d, payAmountD = 0.0d, payAmount= 0.0d;
	
	double maxFeeTaxAllowedD = 0.0d, computedFeeTaxD = 0.0d;
	String feeTaxAmt   = "", eduCessTaxAmt =  "", highEduCessTaxAmt = "", totalEduCess = "", strFeeTax = "";
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupFeeBreakUp(){

		repository = new SQLRepository();
	}
	
	public int addGroupFeeBreakUp(ArrayList groupcontactInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupcontactInfo.get(1));
		
		try
		{
			RGSequence rgSeq = new RGSequence();
			String feeId = rgSeq.getNextFeeId((String)groupcontactInfo.get(1));
			rgSeq = null;

			insQry.append(" INSERT INTO GroupFeeBreakUp (				            ");
			insQry.append("		feeId,									            ");
			insQry.append("		groupId,								            ");
			insQry.append("		recordStatus,									    ");
			insQry.append("		sendCountryCode,								    ");
			insQry.append("		sendCurrencyCode,							        ");
			insQry.append("		recvCountryCode,							        ");
			insQry.append("		recvCurrencyCode,							        ");
			insQry.append("		sendModeCode,									    ");
			insQry.append("		programCode,									    ");
			insQry.append("		receiveModeCode,								    ");
			insQry.append("		roleId,									            ");
			insQry.append("		rangeFrom,					                        "); 
			insQry.append("		rangeTo,						                    ");
			insQry.append("		groupTxnFee,				                        ");
			insQry.append("		isGroupFeeApplicable,						        ");
			insQry.append("		custTxnFee,								            ");
			insQry.append("		isCustFeeApplicable,							    ");
			insQry.append("		flatPercFlag,								        ");
			insQry.append("		feeType,								        	");
			insQry.append("		isActive,							                ");
			insQry.append("		updatedBy,							                ");
			insQry.append("		updatedUlId,						                ");
			insQry.append("		updatedDate)						                ");
			insQry.append("	     VALUES ( ?, ?, 'U' , ?, ?, ?, ?, ?, ?, ?, ?,		");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?, ?, " + currentdatetime + ")		    ");
									

			params.add(feeId);
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(1));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(2));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(3));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(6));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(7));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(4));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(5));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(8));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(9));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(11));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(12));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(13));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(14));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(15));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(16));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(17));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(18)); //feeType
			paramTypes.add(0);
			//params.add((String)groupcontactInfo.get(0));
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			//Logger.log("addGroupFeeBreakUp()   insQry : " + insQry + "  \n params :"  + params, "GroupFeeBreakUp.java", "GroupFee", null, Logger.CRITICAL);

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupcontactInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupFeeBreakUp()", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL, (String)groupcontactInfo.get(1));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupFeeBreakUp()", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL, (String)groupcontactInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			params       = null;
			paramTypes   = null;
			insQry       = null;
		}	

		return insertResult;
	} 	
	
	public int modifyGroupFeeChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+3)
			{
				//Logger.log("X : "+ x + " -     " + (String)grpCtryCurrencyInfo.get(x+1), "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupFeeBreakUp 		");
					delQry.append("	WHERE 								");
					delQry.append("		feeId				= ?			");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupFeeBreakUp 		");
					delQry.append("	WHERE 								");
					delQry.append("		feeId				= (SELECT feeId FROM GroupFeeBreakUp WHERE feeId = ? AND recordStatus = 'U')	");
					delQry.append("	AND	recordStatus		= 'A'		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupFeeBreakUp SET			");
					updQry.append("		recordStatus		= 'A',		");
					//updQry.append("		updatedBy			= ? ,		");
					//updQry.append("		updatedDate			= " + currentdatetime + ",");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedUlId		= ? ,		");
					updQry.append("		authorizedDate		= " + currentdatetime + "	");
					updQry.append("	WHERE 								");
					updQry.append("		feeId				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					//params.add((String)grpCtryCurrencyInfo.get(0));
					//paramTypes.add(0);
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupFee", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFee", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	
	public ArrayList getGroupFeeBreakUpData(ArrayList feeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.feeId,							");
		query.append("       a.groupId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");
		query.append("       a.sendModeCode,					");
		query.append("       a.programCode,					    ");
		query.append("       a.receiveModeCode,					");
		query.append("       a.roleId,							");
		query.append("       a.rangeFrom,						");
		query.append("       a.rangeTo,							");
		query.append("       a.groupTxnFee,						");
		query.append("       a.isGroupFeeApplicable,			");
		query.append("       a.custTxnFee,						");
		query.append("       a.isCustFeeApplicable,				");
		query.append("       a.flatPercFlag,					");
		query.append("       a.isActive,						");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("       a.feeType	 						");
		query.append(" FROM 									");
		query.append(" 		GroupFeeBreakUp a,					");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		//query.append(" AND	a.isActive			= 'Y'		");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.sendModeCode		= ?				");
		query.append(" AND	a.programCode		= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		query.append(" AND	a.receiveModeCode	= ?				");
		query.append(" ORDER BY a.feeId, a.recordStatus			");

		params.add(feeData.get(0));
		paramTypes.add(0);
		params.add(feeData.get(1));
		paramTypes.add(0);
		params.add(feeData.get(2));
		paramTypes.add(0);
		params.add(feeData.get(3));
		paramTypes.add(0);
		params.add(feeData.get(4));
		paramTypes.add(0);
		params.add(feeData.get(5));
		paramTypes.add(0);
		params.add(feeData.get(6));
		paramTypes.add(0);
		params.add(feeData.get(7));
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)feeData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL, (String)feeData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupFee(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+12)
			{
				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupFeeBreakUp 		");
					insQry.append("			  (feeId, 					");
					insQry.append("		      groupId,					");
					insQry.append("		      recordStatus,				");
					insQry.append("		      sendCountryCode,			");
					insQry.append("		      sendCurrencyCode,			");
					insQry.append("		      recvCountryCode,			");
					insQry.append("		      recvCurrencyCode,			");
					insQry.append("		      sendModeCode,				");
					insQry.append("		      programCode,				");
					insQry.append("		      receiveModeCode,			");
					insQry.append("		      roleId,					");
					insQry.append("		      rangeFrom,				");
					insQry.append("		      rangeTo,					");
					insQry.append("		      groupTxnFee,				");
					insQry.append("		      isGroupFeeApplicable,		");
					insQry.append("		      custTxnFee,				");
					insQry.append("		      isCustFeeApplicable,		");
					insQry.append("		      flatPercFlag,				");
					insQry.append("		      feeType,					");
					insQry.append("		      isActive,					");
					insQry.append("		      updatedBy,				");
					insQry.append("		      updatedUlId,				");
					insQry.append("		      updatedDate,				");
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate)			");
					insQry.append("		      (							");
					insQry.append("		SELECT 							");
					insQry.append("			  feeId, 					");
					insQry.append("		      groupId,					");
					insQry.append("		      'U',						");
					insQry.append("		      sendCountryCode,			");
					insQry.append("		      sendCurrencyCode,			");
					insQry.append("		      recvCountryCode,			");
					insQry.append("		      recvCurrencyCode,			");
					insQry.append("		      sendModeCode,				");
					insQry.append("		      programCode,				");
					insQry.append("		      receiveModeCode,			");
					insQry.append("		      roleId,					");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      " + currentdatetime + ",				");
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  GroupFeeBreakUp			");
					insQry.append("		WHERE							");		
			        insQry.append("		feeId				= ?	)		");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpCtryCurrencyInfo.get(x+3));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+4));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11)); //feeType
					paramTypes.add(0);
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("modifyGroupFee : "+ insQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO, (String)grpCtryCurrencyInfo.get(1));
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupFeeBreakUp SET			");
					updQry.append("		rangeFrom			= ? ,		");
					updQry.append("		rangeTo				= ? ,		");
					updQry.append("		groupTxnFee			= ? ,		");
					updQry.append("		isGroupFeeApplicable= ? ,		");
					updQry.append("		custTxnFee			= ? ,		");
					updQry.append("		isCustFeeApplicable	= ? ,		");
					updQry.append("		flatPercFlag		= ? ,		");
					updQry.append("		feeType				= ? ,		");
					updQry.append("		isActive			= ? ,		");
					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedUlId			= ? ,		");
					updQry.append("		updatedDate			= " + currentdatetime + "	");	
					updQry.append("	WHERE 								");
					updQry.append("		feeId				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpCtryCurrencyInfo.get(x+3));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+4));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11));// feeType
					paramTypes.add(0);
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("modifyGroupFee : "+ updQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO, (String)grpCtryCurrencyInfo.get(1));
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupFee", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFee", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	 
	public TransactionDataObj computeFee(TransactionDataObj txnObj) {
		
		txnObj = getGroupFeeBreakUp(txnObj);
		
		if(txnObj.isFeeDefine())
		{
			transactionAmt = Double.parseDouble(txnObj.getTransactionAmount());

			// Fee amounts are on Flat basis
			if(flatPercFlag.equalsIgnoreCase("F")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{		
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + groupTxnFee));
					//totalFee += groupTxnFee;
					txnObj.setGroupTxnFee(""+groupTxnFee);
				}
				else
				{
					txnObj.setGroupTxnFee("0");
				}
				
				// for swift charge ignore fee or zero of cust txn fee
				if(null != txnObj.getSwiftChargeType() && "BEN".equals(txnObj.getSwiftChargeType()))
				{
					txnObj.setCustTxnFee("0");
				}
				else
				{
					if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
					{
						totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
						//totalFee += custTxnFee;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
					else
					{
						txnObj.setCustTxnFee("0");
					}
					
					if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
					{
						totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
						//totalFee += custTxnFee;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
				}
			} 
			// Fee amounts are on Percentage basis
			else if(flatPercFlag.equalsIgnoreCase("P")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee += transactionAmt * groupTxnFee * 0.01;
					txnObj.setGroupTxnFee(""+groupTxnFee);
				}
				else
				{
					txnObj.setGroupTxnFee("0");
				}
				
				// for swift charge ignore fee or zero of cust txn fee
				if(null != txnObj.getSwiftChargeType() && "BEN".equals(txnObj.getSwiftChargeType()))
				{
					txnObj.setCustTxnFee("0");
				}
				else
				{
					if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
					{
						totalFee += transactionAmt * custTxnFee * 0.01;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
					else
					{
						txnObj.setCustTxnFee("0");
					}
					
					if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
					{
						totalFee += transactionAmt * custTxnFee * 0.01;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
				}
			}
			
			// merchant fee applicable 
			if(isMerchantFeeApplicable.equalsIgnoreCase("Y")) 
			{
				if(merchFeeFlatPercFlag.equalsIgnoreCase("F")) 
				{
					totalFee += merchantTxnFee;
					txnObj.setMerchantTxnFee(""+merchantTxnFee);
				}

				if(merchFeeFlatPercFlag.equalsIgnoreCase("P")) 
				{
					totalFee += transactionAmt * merchantTxnFee * 0.01;
					txnObj.setMerchantTxnFee(""+merchantTxnFee);
				}				
			}
			else
			{
				txnObj.setMerchantTxnFee("0");
			}
			
			//fee before applying promo
			txnObj.setTotalFeeWithoutPromo(""+totalFee);
			
			
			BigDecimal bigTotalFee = new BigDecimal(""+totalFee);
			BigDecimal actualTotalFee = new BigDecimal(""+totalFee);

			BigDecimal bigTxnAmt= new BigDecimal(""+transactionAmt);

			BigDecimal bigAmountDiscount = new BigDecimal("0.00");

			BigDecimal totalFeeMaxCapping = new BigDecimal("0.00");
			
			//------------ Compute Fee Tax before promo----------------
			txnObj.setTotalFee(""+bigTotalFee);
			
			if(txnObj.getSendGroupId().equals("BT"))
			{
				txnObj = getGroupFeeTaxBreakUpBigDecimal(txnObj);
			}
			else
			{
				txnObj = getGroupFeeTaxBreakUp(txnObj);
			}
			
			// add fee tax in total fee
			if(null != txnObj.getFeeTax() && !"".equals(txnObj.getFeeTax()) && bigTotalFee.doubleValue() > 0)
			{
				txnObj.setFeeTaxWithoutPromo(""+txnObj.getFeeTax());
				//txnObj.setFeeTax(null);
			}
			
			//------------ Compute Fee Tax before promo end----------------
			
			//promo start
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("FW".equalsIgnoreCase(promoDto.getPromoType()))
						{
							bigTotalFee = new BigDecimal("0.00");
							//totalFee =  0.0d;
							break;
						}
						
						if("FC".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{
									
									bigTotalFee = new BigDecimal(promoDto.getPromoValue());
									
									//totalFee =  Double.parseDouble(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = transactionAmt * Double.parseDouble(promoDto.getPromoValue());
									
									bigTotalFee = bigTxnAmt.multiply(new BigDecimal(promoDto.getPromoValue()));

								}
							}
							// only if case of fee charge
							//txnObj.setTotalFeeWithoutPromo(""+totalFee);
							txnObj.setTotalFeeWithoutPromo(""+bigTotalFee);
						}
						
						if("FA".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee +  Double.parseDouble(promoDto.getPromoValue());
									bigTotalFee = bigTotalFee.add(new BigDecimal(promoDto.getPromoValue()));
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee + (transactionAmt * Double.parseDouble(promoDto.getPromoValue()));
									
									bigTotalFee = bigTotalFee.add(bigTxnAmt.multiply(new BigDecimal(promoDto.getPromoValue())));

								}
							}
						}
						
						if("FD".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee -  Double.parseDouble(promoDto.getPromoValue());
									
									bigTotalFee = bigTotalFee.subtract(new BigDecimal(promoDto.getPromoValue()));

								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee - (transactionAmt * Double.parseDouble(promoDto.getPromoValue()) * 0.01);
									//totalFee = totalFee -  (actualTotalFee * Double.parseDouble(promoDto.getPromoValue()));
									
									bigTotalFee = bigTotalFee.subtract(actualTotalFee.multiply(new BigDecimal(promoDto.getPromoValue())));
								}
							}
							
							/*if(totalFee <= 0)
							{
								totalFee = 0.0d;
							}*/
							
							if(Double.parseDouble(""+bigTotalFee) <= 0)
							{
								bigTotalFee = new BigDecimal("0.00"); 
							}
							
							if(promoDto.isCappingApplicable())
							{	
								totalFeeMaxCapping = totalFeeMaxCapping.add(new BigDecimal(promoDto.getMaxCapping()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption()));
							}
						}
						
						if("AD".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									//amountDiscount =  Double.parseDouble(promoDto.getPromoValue());
									
									bigAmountDiscount = new BigDecimal(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//amountDiscount = transactionAmt * Double.parseDouble(promoDto.getPromoValue());
									
									bigAmountDiscount = bigTxnAmt.multiply(new BigDecimal(promoDto.getPromoValue()));

								}
							}
						}
					}
				}
			}
			//promo end
			
			//max benefit capping logic
			
			Logger.log("txnObj.isCappingApplicable :"+txnObj.isCappingApplicable()+ " totalFeeMaxCapping :"+totalFeeMaxCapping+ " bigTotalFee :"+bigTotalFee+ " actualTotalFee :"+actualTotalFee , "GroupFeeBreakUp.java", "GroupFee", null, Logger.DEBUG, txnObj.getSendGroupId());
			
			if(txnObj.isCappingApplicable() && totalFeeMaxCapping.doubleValue() > 0)
			{
				BigDecimal bigTotalMaxCapping  =  totalFeeMaxCapping.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

				BigDecimal benefit = actualTotalFee.subtract(bigTotalFee);
				
				Logger.log("Capping :benefit FEE:"+benefit+" bigTotalMaxCapping :"+bigTotalMaxCapping+ " bigTotalFee :"+bigTotalFee+ " actualTotalFee :"+actualTotalFee , "GroupFeeBreakUp.java", "GroupFee", null, Logger.DEBUG, txnObj.getSendGroupId());
				
				if(benefit.doubleValue() > 0 && benefit.doubleValue() > bigTotalMaxCapping.doubleValue())
				{
					bigTotalFee = actualTotalFee.subtract(bigTotalMaxCapping);
					txnObj.setDisplayCapping(true);
				}
			}
			
			Logger.log("Capping: bigTotalMaxCapping :"+totalFeeMaxCapping+ " bigTotalFee :"+bigTotalFee+ " actualTotalFee :"+actualTotalFee , "GroupFeeBreakUp.java", "GroupFee", null, Logger.DEBUG, txnObj.getSendGroupId());
			
			txnObj.setFeeWithPromo("" + bigTotalFee);
			txnObj.setTotalFee("" + bigTotalFee);
			txnObj.setFeeFlatPercFlag(flatPercFlag);
			txnObj.setFeeType(feeType);
			
			txnObj.setTotalMaxFeeCapping(""+totalFeeMaxCapping);
			
			//------------ Compute Fee Tax  ----------------
			if(txnObj.getSendGroupId().equals("BT"))
			{
				txnObj = getGroupFeeTaxBreakUpBigDecimal(txnObj);
			}
			else
			{
				txnObj = getGroupFeeTaxBreakUp(txnObj);
			}
			
			// add fee tax in total fee
			if(null != txnObj.getFeeTax() && !"".equals(txnObj.getFeeTax()) && Double.parseDouble(""+bigTotalFee) > 0)
			{
				bigTotalFee = bigTotalFee.add(new BigDecimal(txnObj.getFeeTax()));
				//totalFee = totalFee + Double.parseDouble(txnObj.getFeeTax());
				txnObj.setTotalFee("" + bigTotalFee);
			}
			
			if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
			{
				if(bigTotalFee.doubleValue() <= 0)
				{
					txnObj.setFeeTax("0.00");
				}
			}
			
			// amount discount on transaction
			//if(amountDiscount > 0.0)
			if(Double.parseDouble(""+bigAmountDiscount) > 0)
			{
				txnObj.setPromoAmountDiscount(""+bigAmountDiscount);
			}
			//------------ Compute Fee Tax  ----------------
			
			if(feeType != null && feeType.equals("T"))
				txnObj.setTransactionNetAmount("" + (transactionAmt));
			else
				txnObj.setTransactionNetAmount("" + (bigTxnAmt.subtract(bigTotalFee)));
				//txnObj.setTransactionNetAmount("" + (transactionAmt - totalFee));
			
			BigDecimal bigTransactionAmt = new BigDecimal("" + txnObj.getTransactionNetAmount());
			bigTransactionAmt = bigTransactionAmt.setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			
			txnObj.setTransactionNetAmount("" + bigTransactionAmt);
			
			if(null != txnObj.getLimitWithFee() && "Y".equals(txnObj.getLimitWithFee()))
			{
				//BigDecimal bigTotalsFee= new BigDecimal("" + totalFee);
				
				if(txnObj.getFeeType() != null && txnObj.getFeeType().equals("T"))
				{
					bigTransactionAmt = bigTransactionAmt.add(bigTotalFee);
					txnObj.setLimitSendAmount(""+bigTransactionAmt);
				}
			}
			
			txnObj.setFeeDefine(true);
			txnObj.setIsGroupFeeApplicable(isGroupFeeApplicable);
			txnObj.setIsCustFeeApplicable(isCustFeeApplicable);
			
			txnObj.setMerchFeeFlatPercFlag(merchFeeFlatPercFlag);
			txnObj.setIsMerchantFeeApplicable(isMerchantFeeApplicable);
		}
		else
		{
			feeErrCode = "FBERR1001";
			feeErrMsg = "Fee Not Define.";
			Logger.log("Fee not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(feeErrCode);
				txnObj.setTxnErrMsg(feeErrMsg);
				txnObj.setTxnErrParam(feeErrParam);
			}
		}		

		Logger.log(" Fee Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Cust Fee : " + txnObj.getCustTxnFee() + "\n"
			+ "Group Fee : " + txnObj.getGroupTxnFee() + "\n"
			+ "Flat Perc Flag : " + txnObj.getFeeFlatPercFlag() + "\n"
			+ "Fee Type : " + txnObj.getFeeType() + "\n"
			+ "Total Fee : " + txnObj.getTotalFee() + "\n"
			+ "Is Fee Define : " + txnObj.isFeeDefine() + "\n"
			+ "IsGroupFeeApplicable : " + txnObj.getIsGroupFeeApplicable() + "\n"
			+ "CustFeeApplicable : " + txnObj.getIsCustFeeApplicable() + "\n"
			+ "Is Optional Fee Define : " + txnObj.getIsOptionalFeeApplicable()  + "\n"
			+ "isMerchantFeeApplicable : " + txnObj.getIsMerchantFeeApplicable() + "\n"
			+ "merchFeeFlatPercFlag : " + txnObj.getMerchFeeFlatPercFlag() + "\n"
			+ "Merchant Fee : " + txnObj.getMerchantTxnFee()  + "\n"
			+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj getGroupFeeBreakUp(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		txnObj.setFeeDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		if(txnObj.isFixFeeDefine())
		{
			Logger.log("getGroupFeeBreakUp Fixed Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			txnObj.setFeeDefine(true);

			groupTxnFee   			= Float.parseFloat(txnObj.getFixGroupTxnFee());
			isGroupFeeApplicable	= txnObj.getFixIsGroupFeeApplicable();
			custTxnFee				= Float.parseFloat(txnObj.getFixCustTxnFee());
			isCustFeeApplicable		= txnObj.getFixIsCustFeeApplicable();
			flatPercFlag			= txnObj.getFixFlatPercFlag();
			feeType					= txnObj.getFixFeeType();
		}
		else
		{
			query.append(" SELECT							");  
			query.append("		groupTxnFee,   				");
			query.append("		isGroupFeeApplicable,		");
			query.append("		custTxnFee,   				");
			query.append("		isCustFeeApplicable,		");
			query.append("		flatPercFlag,				");
			query.append("		feeType						");
			query.append(" FROM 							"); 
			query.append(" 		GroupFeeBreakUp				"); 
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
			
			if(null != txnObj.getReceiveModeCode() && !"".equals(txnObj.getReceiveModeCode()))
			{
				query.append(" AND	receiveModeCode		= ?		");
			}
			query.append(" AND	isActive			= 'Y'	");	
			
			if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
			{
				params.add(amount);
				paramTypes.add(4);	
			}
			else
			{
				params.add(roundAmount);
				paramTypes.add(4);	
			}
		
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendModeCode());
			paramTypes.add(0);
			params.add(txnObj.getProgramCode());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
			
			if(null != txnObj.getReceiveModeCode() && !"".equals(txnObj.getReceiveModeCode()))
			{
				params.add(txnObj.getReceiveModeCode());
				paramTypes.add(0);
			}
	
			try
			{			
				Logger.log("getGroupFeeBreakUp GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getGroupFeeBreakUp GroupFeeBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query      = null;
			}
	
			if(result != null && result.size() > 0)
			{
				Logger.log("getGroupFeeBreakUp Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + roundAmount + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
				
				String [] temp	= (String [])result.get(0);
				txnObj.setFeeDefine(true);
	
				groupTxnFee   			= Float.parseFloat(temp[0]);
				isGroupFeeApplicable	= temp[1];
				custTxnFee				= Float.parseFloat(temp[2]);
				isCustFeeApplicable		= temp[3];
				flatPercFlag			= temp[4];
				feeType					= temp[5];
				
				// merchant fee if applicable
				if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
				{
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					query 		= new StringBuffer();
					result 		= new ArrayList();
					
					query.append(" SELECT								");  		
					query.append("		merchantTxnFee,					"); 
					query.append("		isMerchantFeeApplicable,		"); 
					query.append("		merchFeeFlatPercFlag			"); 
					query.append(" FROM 								"); 
					query.append(" 		GroupMerchantChargesBreakUp		"); 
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
					query.append(" AND	userId				= ?		");
					//query.append(" AND	loginId				= ?		");
					query.append(" AND	isActive			= 'Y'	");

					params.add(roundAmount);
					paramTypes.add(4);	
					params.add(txnObj.getSendGroupId());
					paramTypes.add(0);
					params.add(txnObj.getSendCountryCode());
					paramTypes.add(0);
					params.add(txnObj.getSendCurrencyCode());
					paramTypes.add(0);
					params.add(txnObj.getRecvCountryCode());
					paramTypes.add(0);
					params.add(txnObj.getRecvCurrencyCode());
					paramTypes.add(0);
					params.add(txnObj.getSendModeCode());
					paramTypes.add(0);
					params.add(txnObj.getProgramCode());
					paramTypes.add(0);
					params.add(txnObj.getRecvRoleId());
					paramTypes.add(0);
					params.add(txnObj.getRecvUserId());
					paramTypes.add(0);
					//params.add(txnObj.getRecvLoginId());
					//paramTypes.add(0);

					try
					{			
						Logger.log("getGroupFeeBreakUp Merchant GroupMerchantChargesBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp,java", "FeeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
						result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in getGroupFeeBreakUp Merchant GroupMerchantChargesBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
					}
					finally
					{
						params     	= null;
						paramTypes 	= null;
						query 		= null;
					}

					if(result != null && result.size() > 0)
					{
						temp	= (String [])result.get(0);

						merchantTxnFee			= Float.parseFloat(temp[0]);		
						isMerchantFeeApplicable	= temp[1];	
						merchFeeFlatPercFlag	= temp[2];	
					}
				}
			}
		}

		return txnObj;
	}
	
	public TransactionDataObj computeFixDestAmtFee(TransactionDataObj txnObj) {
		
		txnObj.setTransactionAmount(txnObj.getTransactionNetAmount());
		txnObj = getGroupFeeBreakUp(txnObj);
		
		if(txnObj.isFeeDefine())
		{
			transactionAmt = Double.parseDouble(txnObj.getTransactionNetAmount()); //Calculated Transaction amount without Fee

			// Fee amounts are on Flat basis
			if(flatPercFlag.equalsIgnoreCase("F")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + groupTxnFee));
					//totalFee += groupTxnFee;
					txnObj.setGroupTxnFee(""+groupTxnFee);					
				}
				// for swift charge ignore fee or zero of cust txn fee
				if(null != txnObj.getSwiftChargeType() && "BEN".equals(txnObj.getSwiftChargeType()))
				{
					txnObj.setCustTxnFee("0");
				}
				else
				{
					if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
					{
						totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
						//totalFee += custTxnFee;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
					
					if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y"))
					{
						totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
						//totalFee += custTxnFee;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
				}
			} 
			// Fee amounts are on Percentage basis
			else if(flatPercFlag.equalsIgnoreCase("P")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee += transactionAmt * groupTxnFee * 0.01;
					txnObj.setGroupTxnFee(""+groupTxnFee);					
				}
				// for swift charge ignore fee or zero of cust txn fee
				if(null != txnObj.getSwiftChargeType() && "BEN".equals(txnObj.getSwiftChargeType()))
				{
					txnObj.setCustTxnFee("0");
				}
				else
				{
					if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
					{
						totalFee += transactionAmt * custTxnFee * 0.01;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
					
					if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
					{
						totalFee += transactionAmt * custTxnFee * 0.01;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
				}
			}
			
			txnObj.setTotalFee("" + totalFee);
			txnObj.setFeeFlatPercFlag(flatPercFlag);
			txnObj.setFeeType(feeType);
			
			/*java.text.DecimalFormat df = new java.text.DecimalFormat("0.00");
			
			if(feeType != null && feeType.equals("T"))
				txnObj.setTransactionAmount("" + df.format((transactionAmt)));
			else
				txnObj.setTransactionAmount("" + df.format((transactionAmt + totalFee))); */
			
			if(feeType != null && feeType.equals("T"))
				txnObj.setTransactionAmount("" + (transactionAmt));
			else
				txnObj.setTransactionAmount("" + (transactionAmt + totalFee));
			
			BigDecimal bigTransactionAmt = new BigDecimal("" + txnObj.getTransactionAmount());
			bigTransactionAmt = bigTransactionAmt.setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			
			txnObj.setTransactionAmount("" + bigTransactionAmt);

			//txnObj.setTransactionAmount("" + (transactionAmt + totalFee));

			//BigDecimal bigdeci = new BigDecimal(txnObj.getTransactionAmount());
			//bigdeci = bigdeci.setScale(0,BigDecimal.ROUND_UP);

			//txnObj.setTransactionAmount(""+bigdeci.doubleValue());
			
			txnObj.setFeeDefine(true);
			txnObj.setIsGroupFeeApplicable(isGroupFeeApplicable);
			txnObj.setIsCustFeeApplicable(isCustFeeApplicable);
			
			//------------ Compute Fee Tax  ----------------
			txnObj = getGroupFeeTaxBreakUp(txnObj);
			//------------ Compute Fee Tax  ----------------
		}
		else
		{
			feeErrCode = "FBERR1001";
			feeErrMsg = "Fee Not Define.";
			Logger.log("Fee not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(feeErrCode);
				txnObj.setTxnErrMsg(feeErrMsg);
				txnObj.setTxnErrParam(feeErrParam);
			}
		}
		
		Logger.log("Fix Dest Fee Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Cust Fee : " + txnObj.getCustTxnFee() + "\n"
			+ "Group Fee : " + txnObj.getGroupTxnFee() + "\n"
			+ "Flat Perc Flag : " + txnObj.getFeeFlatPercFlag() + "\n"
			+ "Fee Type : " + txnObj.getFeeType() + "\n"
			+ "Total Fee : " + txnObj.getTotalFee() + "\n"
			+ "Is Fee Define : " + txnObj.isFeeDefine() + "\n"
			+ "Is Optional Fee Define : " + txnObj.getIsOptionalFeeApplicable()  + "\n"
			+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}
	
	public TransactionDataObj getGroupFeeTaxBreakUp(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		double feeamount		= Double.parseDouble(txnObj.getTotalFee());
		double roundFeeAmount	= Math.ceil(feeamount);	
				
		query.append(" SELECT							");		
		query.append("		roleId,						"); //0   
		query.append("		rangeFrom,					");       
		query.append("		rangeTo,					");       
		query.append("		compoundType,				");       
		query.append("		defaultFeeTaxFlat,			");       
		query.append("		feeTax,						"); //5   
		query.append("		feeTaxFlatPercFlag,			");       
		query.append("		eduCessTax,					");       
		query.append("		eduCessFlatPercFlag,		");       
		query.append("		highEduCessTax,				");       
		query.append("		highEduCessFlatPercFlag,	"); //10  
		query.append("		maxFeeTaxAllowed,			"); //11  
		query.append("		maxfeeTaxAllowedApplicable,	"); 
		query.append("		recvCountryCode,			");
		query.append("		groupFeeTaxId				");  
		query.append(" FROM 							"); 
		query.append(" 		GroupFeeTaxBreakUp			"); 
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
		query.append(" AND	(programCode 	IS NULL 	OR programCode = '' OR programCode = ?)	");
		query.append(" AND	(STATECODE 	IS NULL 	OR STATECODE = '' OR STATECODE = ?)	");
		query.append(" AND	roleId				= ?		");
		//query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	isActive			= 'Y'	");	
		
		query.append(" UNION							");
		
		query.append(" SELECT							");		
		query.append("		roleId,						"); //0   
		query.append("		rangeFrom,					");       
		query.append("		rangeTo,					");       
		query.append("		compoundType,				");       
		query.append("		defaultFeeTaxFlat,			");       
		query.append("		feeTax,						"); //5   
		query.append("		feeTaxFlatPercFlag,			");       
		query.append("		eduCessTax,					");       
		query.append("		eduCessFlatPercFlag,		");       
		query.append("		highEduCessTax,				");       
		query.append("		highEduCessFlatPercFlag,	"); //10  
		query.append("		maxFeeTaxAllowed,			"); //11  
		query.append("		maxfeeTaxAllowedApplicable,	"); 
		query.append("		recvCountryCode,			");   
		query.append("		groupFeeTaxId				");  
		query.append(" FROM 							"); 
		query.append(" 		GroupFeeTaxBreakUp			"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND (recvCountryCode 	IS NULL 	OR recvCountryCode = '')	");
		query.append(" AND (recvCurrencyCode	IS NULL		OR recvCurrencyCode	= '')	");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	(programCode 	IS NULL 	OR programCode = '' OR programCode = ?)	");
		query.append(" AND	(STATECODE 	IS NULL 	OR STATECODE = '' OR STATECODE = ?)	");
		query.append(" AND	roleId				= ?		");
		//query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	isActive			= 'Y'	");			
		query.append(" ORDER BY recvCountryCode DESC		");
		
		if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
		{
			params.add(feeamount);
			paramTypes.add(4);	
		}
		else
		{
			params.add(roundFeeAmount);
			paramTypes.add(4);	
		}
		
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getAgencyBranchState());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		//params.add(txnObj.getReceiveModeCode());
		//paramTypes.add(0);
		
		if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
		{
			params.add(feeamount);
			paramTypes.add(4);	
		}
		else
		{
			params.add(roundFeeAmount);
			paramTypes.add(4);	
		}
		
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);		
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getAgencyBranchState());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		//params.add(txnObj.getReceiveModeCode());
		//paramTypes.add(0);

		try
		{			
			Logger.log("getGroupFeeTaxBreakUp GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupFeeBreakUp GroupFeeBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		String groupFeeTaxId = "";
		
		if(result != null && result.size() > 0)
		{
			Logger.log("getGroupFeeTaxBreakUp Fee TAX define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setFeeDefine(true);
			
			lowerLimt				= temp[1] == null ? "" :	temp[1];
			compoundType			= temp[3] == null ? "" :	temp[3];
			defaultFeeTaxFlat		= temp[4] == null ? "" :	temp[4];
			feeTax					= temp[5] == null ? "" :	temp[5];
			feeTaxFlatPercFlag		= temp[6] == null ? "" :	temp[6];
			eduCessTax				= temp[7] == null ? "" :	temp[7];
			eduCessFlatPercFlag		= temp[8] == null ? "" :	temp[8];
			highEduCessTax			= temp[9] == null ? "" :	temp[9];
			highEduCessFlatPercFlag	= temp[10] == null ? "" :	temp[10];
			maxFeeTaxAllowed		= temp[11] == null ? "" :	temp[11];
			maxFeeTaxAllowedApplicable = temp[12] == null ? "" : temp[12];
			groupFeeTaxId 			= temp[14] == null ? "" : temp[14];
			
			defaultFeeTaxFlatD	= Double.parseDouble(defaultFeeTaxFlat);
			feeTaxD				= Double.parseDouble(feeTax);
			eduCessD			= Double.parseDouble(eduCessTax);
			higherEduCessD		= Double.parseDouble(highEduCessTax);			
			lowerLimtD			= Double.parseDouble(lowerLimt);
			
			if("ALN".equals(txnObj.getSendGroupId()))
			{
				//select query to fetch data from GroupFeeTaxAddOnDtls table
				
				String applicableOn = getFeeTaxAddOnDetails(groupFeeTaxId, txnObj.getSendGroupId());
				txnObj.setFeeTaxApplicableOn(applicableOn);
				txnObj.setFeeTaxFlat("" + feeTaxD);
				Logger.log("applicableOn " + applicableOn + " :: feeamount :"+feeamount, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
				
				
				if("SERVICE_CHARGE".equals(applicableOn)) //SERVICE_CHARGE
					feeamount		= Double.parseDouble(txnObj.getGroupTxnFee());
				else if("ADDITIONAL_SERVICE_CHARGE".equals(applicableOn))
					feeamount		= Double.parseDouble(txnObj.getCustTxnFee());
				else
					feeamount		= Double.parseDouble(txnObj.getTotalFee());
				
				Logger.log("txnObj.getTransactionAmount() : "+txnObj.getTransactionAmount()+" :: feeamount : "+feeamount+" :: maxFeeTaxAllowedApplicable : "+maxFeeTaxAllowedApplicable +" compoundType :"+compoundType, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
				
				if(txnObj.getFeeFlatPercFlag().equals("P") && ("SERVICE_CHARGE".equals(applicableOn) || "ADDITIONAL_SERVICE_CHARGE".equals(applicableOn)))
				{
					feeamount = Double.parseDouble(txnObj.getTransactionAmount()) * feeamount * 0.01;
				}	
				
				Logger.log("final feeamount " + feeamount + " txnObj.getCustTxnFee() : "+txnObj.getCustTxnFee()+" txnObj.getGroupTxnFee() :"+txnObj.getGroupTxnFee()+ " feeTaxFlatPercFlag :"+feeTaxFlatPercFlag+" feeTaxD :"+feeTaxD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
				
			}	
			
			
			if(feeTaxFlatPercFlag.equals("P"))
			{
				if(feeTaxD > 0)
				{
					txnObj.setFeeTaxPercentage(""+(feeTaxD * 100));
				}
			}
			

			Logger.log("before feeTaxD : "+feeTaxD +" feeamount :"+feeamount+" feeTaxFlatPercFlag :"+feeTaxFlatPercFlag, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
			
			
			if("ALN".equals(txnObj.getSendGroupId()))
			{
				if(feeTaxFlatPercFlag.equals("P"))
				{
					feeTaxAmtD = feeamount * feeTaxD;
				}
				else if(feeTaxFlatPercFlag.equals("F"))
				{
					feeTaxAmtD	= feeTaxD;
				}
				
				Logger.log("inside feeTaxAmtD : "+feeTaxAmtD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
				
			}
			else
			{
				
				Logger.log("maxFeeTaxAllowedApplicable : "+maxFeeTaxAllowedApplicable +" compoundType :"+compoundType, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
				
				if(maxFeeTaxAllowedApplicable.equals("Y"))
					maxFeeTaxAllowedD = Double.parseDouble(maxFeeTaxAllowed);//6000
	
				if(feeTaxFlatPercFlag.equals("P") && compoundType.equals("OR"))
				{
					payAmtMinusLowerLimitD	= feeamount;
					computedFeeTaxD		= feeTaxD * payAmtMinusLowerLimitD;
					feeTaxAmtD				= defaultFeeTaxFlatD > computedFeeTaxD ? defaultFeeTaxFlatD : computedFeeTaxD;
				}
				else if(feeTaxFlatPercFlag.equals("P") && compoundType.equals("AND"))
				{
					payAmtMinusLowerLimitD	= feeamount - (lowerLimtD - 1);
					computedFeeTaxD		= feeTaxD * payAmtMinusLowerLimitD;
					feeTaxAmtD				= defaultFeeTaxFlatD + computedFeeTaxD;
				}
				else if(feeTaxFlatPercFlag.equals("F") && compoundType.equals("OR"))
				{
					//payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
					computedFeeTaxD		= feeTaxD;
					feeTaxAmtD				= defaultFeeTaxFlatD > computedFeeTaxD ? defaultFeeTaxFlatD : computedFeeTaxD;
				}
				else if(feeTaxFlatPercFlag.equals("F") && compoundType.equals("AND"))
				{
					//payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
					computedFeeTaxD		= feeTaxD;
					feeTaxAmtD				= defaultFeeTaxFlatD + computedFeeTaxD;
				}
			}
			
			Logger.log("feeTaxAmt : "+feeTaxAmt+" :: feeTaxAmtD : "+feeTaxAmtD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
			
			DecimalFormat df ;			
			if("ALN".equals(txnObj.getSendGroupId()))
			{
				df = new DecimalFormat("0.0000");				
			}else {
				df = new DecimalFormat("0.00");				
			}

			if(maxFeeTaxAllowedApplicable.equals("Y"))
				feeTaxAmtD = feeTaxAmtD > maxFeeTaxAllowedD ? maxFeeTaxAllowedD : feeTaxAmtD;

			feeTaxAmt	= df.format(feeTaxAmtD);
			feeTaxAmtD	= Double.parseDouble(feeTaxAmt);

			if(eduCessFlatPercFlag.equals("P"))
				eduCessAmtD = eduCessD * feeTaxAmtD;
			else if(eduCessFlatPercFlag.equals("F"))
				eduCessAmtD = eduCessD;

			eduCessTaxAmt = df.format(eduCessAmtD);
			eduCessAmtD = Double.parseDouble(eduCessTaxAmt);

			if(highEduCessFlatPercFlag.equals("P"))
				higherEduCessAmtD = higherEduCessD * feeTaxAmtD;
			else if(highEduCessFlatPercFlag.equals("F"))
				higherEduCessAmtD = higherEduCessD;

			highEduCessTaxAmt = df.format(higherEduCessAmtD);
			higherEduCessAmtD = Double.parseDouble(highEduCessTaxAmt);
			
			Logger.log("eduCessAmtD : "+eduCessAmtD+" :: higherEduCessAmtD : "+higherEduCessAmtD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());

			totalEduCess = "" + Math.round(eduCessAmtD + higherEduCessAmtD);
			
			txnObj.setEduCessfeeTax(""+eduCessAmtD);
			txnObj.setEduCessfeeTaxPercentage(eduCessFlatPercFlag);
			
			txnObj.setHiEduCessfeeTax(""+higherEduCessAmtD);
			txnObj.setHiEduCessfeeTaxPercentage(highEduCessFlatPercFlag);
			
			Logger.log("feeTaxAmtD : "+feeTaxAmtD +" totalEduCess :"+totalEduCess, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
			
			//strFeeiceTax = Double.toString((Double.parseDouble("" + Math.round(feeTaxAmtD)) + Double.parseDouble("" + totalEduCess)));
			
			strFeeTax = Double.toString((Double.parseDouble("" + feeTaxAmtD) + Double.parseDouble("" + totalEduCess)));
			
			txnObj.setFeeTax(strFeeTax);
			
			Logger.log("getGroupFeeTaxBreakUp two Fee TAX define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "] txnObj.getFeeTax() : " + txnObj.getFeeTax()+" txnObj.getFeeTaxPercentage() : " + txnObj.getFeeTaxPercentage(), "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());			
		}		

		return txnObj;
	}
	
	public ArrayList getGroupFeeBreakUp(ArrayList txnData) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		double amount		= Double.parseDouble("" +txnData.get(0));	//Transaction Amount
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT							");  
		query.append("		groupTxnFee,   				");
		query.append("		isGroupFeeApplicable,		");
		query.append("		custTxnFee,   				");
		query.append("		isCustFeeApplicable,		");
		query.append("		flatPercFlag,				");
		query.append("		feeType						");
		query.append(" FROM 							"); 
		query.append(" 		GroupFeeBreakUp				"); 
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
		
		if(null != txnData.get(9) && !"".equals(txnData.get(9)))
		{
			query.append(" AND	receiveModeCode		= ?		");
		}
		
		query.append(" AND	isActive			= 'Y'	");	
		
		if("BT".equals(txnData.get(1)) || "BPI".equals(txnData.get(1)) || "SDD".equals(txnData.get(1)) || "MBME".equals(txnData.get(1)))
		{
			params.add(amount);
			paramTypes.add(4);	
		}
		else
		{
			params.add(roundAmount);
			paramTypes.add(4);	
		}
		
		params.add(txnData.get(1));	//Send GroupId
		paramTypes.add(0);
		params.add(txnData.get(2));	//Send CountryCode
		paramTypes.add(0);
		params.add(txnData.get(3));	//Send CurrencyCode
		paramTypes.add(0);
		params.add(txnData.get(4));	//Recv CountryCode
		paramTypes.add(0);
		params.add(txnData.get(5));	//Recv CurrencyCode
		paramTypes.add(0);
		params.add(txnData.get(6));	//Send ModeCode
		paramTypes.add(0);
		params.add(txnData.get(7));	//ProgramCode
		paramTypes.add(0);
		params.add(txnData.get(8));	//SendRoleId
		paramTypes.add(0);
		
		if(null != txnData.get(9) && !"".equals(txnData.get(9)))
		{
			params.add(txnData.get(9));	//getReceiveModeCode
			paramTypes.add(0);
		}

		try
		{			
			Logger.log("getGroupFeeBreakUp ArrayList GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, (String)txnData.get(1));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupFeeBreakUp GroupFeeBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public String getRangeStatus(ArrayList rangeDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		String respMsg = "";
		
		try
		{
			query.append(" SELECT 													");
			query.append("	    CASE                                                ");
			query.append("	        WHEN Count(*) = '0' Then 'RANGE_NOT_PRESENT'    ");
			query.append("	        WHEN Count(*) > '0' Then 'RANGE_PRESENT'        ");
			query.append("	    END Range_Status                                    ");
			query.append("	FROM GroupFeeBreakup                                  	");
			query.append("	WHERE                                                   ");
			query.append("		groupId = ?                                         ");
			query.append("	AND sendCountryCode = ?									");
			query.append(" 	AND sendCurrencyCode = ? 								");
			query.append(" 	AND sendModeCode = ? 									");
			query.append(" 	AND programCode = ?		   					            ");
			query.append("	AND recvCountryCode = ? 								");
			query.append("	AND recvCurrencyCode = ? 								");
			query.append("	AND receiveModeCode = ? 								");
			query.append(" 	AND processingpartner = ?			   					");
			query.append(" 	AND isActive = 'Y'   									");
			query.append("	AND (? BETWEEN rangeFrom AND rangeTo                    ");
			query.append("	OR 	 ? BETWEEN rangeFrom AND rangeTo                    ");
			query.append("	OR 	rangeTo BETWEEN ? AND ?                             ");
			query.append("	OR 	rangeFrom BETWEEN ? AND ?)                          ");
			
			params.add((String)rangeDetails.get(1));//groupId
			paramTypes.add(0);
			params.add((String)rangeDetails.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(4));//sendModeCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(5));//programCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(6));//recvCountryCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(7));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(8));//recvMode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(20));//procPartner
			paramTypes.add(0);
			params.add((String)rangeDetails.get(11));//rangeFrom
			paramTypes.add(0);
			params.add((String)rangeDetails.get(12));//rangeTo
			paramTypes.add(0);
			params.add((String)rangeDetails.get(11));//rangeTo
			paramTypes.add(0);
			params.add((String)rangeDetails.get(12));//rangeFrom
			paramTypes.add(0);
			params.add((String)rangeDetails.get(11));//rangeFrom
			paramTypes.add(0);
			params.add((String)rangeDetails.get(12));//rangeTo
			paramTypes.add(0);
		
			Logger.log(" getRangeStatus Query : " + query + "\n params : " + params, "GroupFeeBreakUp.java", "GroupFeeBreakUp", null, Logger.CONF, (String)rangeDetails.get(1));
		
			result = repository.getRepositoryItems(query, params, paramTypes,(String)rangeDetails.get(1));
			
			if(null != result && result.size() > 0)
			{
				String temp[] = (String [])result.get(0);
				respMsg = temp[0] == null ? "" : temp[0];
			}
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getRangeStatus", "GroupFeeBreakUp.java", "GroupFeeBreakUp", t, Logger.CRITICAL, (String)rangeDetails.get(1));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return respMsg;
	}
	
	public String getNextSlabId(String groupId)
    {
		String slabId	= "1";
		String temp [] 	= null;
		StringBuffer selectQuery = new StringBuffer();	
		ArrayList result 	= null;
		
		selectQuery.append(" SELECT max(slabId) FROM  GroupFeeBreakUp  ");
		
		try
		{
			result	= repository.getRepositoryItems(selectQuery, groupId);	
			
			if(result != null && result.size() > 0 )
			{
				temp = (String[])result.get(0);
				
				if(temp[0] != null)
				{
					slabId = (Integer.parseInt(temp[0]) + 1) + "";                    
				}
			}
		}
		catch(Throwable t)
		{
		   Logger.log("Error in getNextSlabId", "GroupFeeBreakUp.java", "GroupFeeBreakUp", t, Logger.CRITICAL, groupId);
		   slabId = null;
		}
		finally
		{
			selectQuery = null;
			result      = null;
		}
		return slabId;
	}
	
	public int addGroupFeeBreakUpWithRangeCheck(ArrayList groupcontactInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupcontactInfo.get(1));
		
		try
		{
			//check for range exists starts
			String rangeExists = getRangeStatus(groupcontactInfo);
			//check for range exists ends
			
			Logger.log("rangeExists :" + rangeExists + ":", "GroupFeeBreakUp.java", "GroupFeeBreakUp", null, Logger.INFO, (String)groupcontactInfo.get(1));
			
			if("RANGE_NOT_PRESENT".equals(rangeExists))
			{
				RGSequence rgSeq = new RGSequence();
				String feeId = rgSeq.getNextFeeId((String)groupcontactInfo.get(1));
				rgSeq = null;

				insQry.append(" INSERT INTO GroupFeeBreakUp (				            ");
				insQry.append("		feeId,									            ");
				insQry.append("		groupId,								            ");
				insQry.append("		recordStatus,									    ");
				insQry.append("		sendCountryCode,								    ");
				insQry.append("		sendCurrencyCode,							        ");
				insQry.append("		recvCountryCode,							        ");
				insQry.append("		recvCurrencyCode,							        ");
				insQry.append("		sendModeCode,									    ");
				insQry.append("		programCode,									    ");
				insQry.append("		receiveModeCode,								    ");
				insQry.append("		roleId,									            ");
				insQry.append("		rangeFrom,					                        "); 
				insQry.append("		rangeTo,						                    ");
				insQry.append("		groupTxnFee,				                        ");
				insQry.append("		isGroupFeeApplicable,						        ");
				insQry.append("		custTxnFee,								            ");
				insQry.append("		isCustFeeApplicable,							    ");
				insQry.append("		flatPercFlag,								        ");
				insQry.append("		feeType,								        	");
				insQry.append("		isActive,							                ");
				insQry.append("		updatedBy,							                ");
				insQry.append("		updatedUlId,						                ");
				insQry.append("		updatedDate,						                ");
				insQry.append("		slabId,								                ");
				insQry.append("		processingPartner)							        ");
				insQry.append("	     VALUES ( ?, ?, 'U' , ?, ?, ?, ?, ?, ?, ?, ?,		");
				insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?, ?, " + currentdatetime + ", ? , ?)	");
				
				params.add(feeId);
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(1));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(2));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(3));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(6));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(7));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(4));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(5));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(8));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(9));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(11));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(12));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(13));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(14));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(15));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(16));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(17));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(18)); //feeType
				paramTypes.add(0);
				//params.add((String)groupcontactInfo.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(19)); //slabId
				paramTypes.add(0);
				params.add((String)groupcontactInfo.get(20)); //processingPartner
				paramTypes.add(0);
				
				//Logger.log(" addGroupFeeBreakUp insQry : " + insQry + "\n params : "  + params, "GroupFeeBreakUp.java", "GroupFeeBreakUp", null, Logger.INFO, (String)groupcontactInfo.get(1));

				try 
				{				
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupcontactInfo.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroupFeeBreakUp()", "GroupFeeBreakUp.java", "GroupFeeBreakUp", t, Logger.CRITICAL, (String)groupcontactInfo.get(1));
					insertResult = -1;
				}	
			}
			else
			{
				insertResult = -9;
				Logger.log("in else Range already present "+insertResult, "GroupFeeBreakUp.java", "GroupFeeBreakUp", null, Logger.INFO, (String)groupcontactInfo.get(1));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupFeeBreakUp", "GroupFeeBreakUp.java", "GroupFeeBreakUp", t, Logger.CRITICAL, (String)groupcontactInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			params       = null;
			paramTypes   = null;
			insQry       = null;
		}	

		return insertResult;
	}
	
	
	public String getRangeStatus(ArrayList rangeDetails, String strRangeFrom, String strRangeTo, String feeId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		String respMsg = "";
		
		try
		{
			query.append(" SELECT 													");
			query.append("	    CASE                                                ");
			query.append("	        WHEN Count(*) = '0' Then 'RANGE_NOT_PRESENT'    ");
			query.append("	        WHEN Count(*) > '0' Then 'RANGE_PRESENT'        ");
			query.append("	    END Range_Status                                    ");
			query.append("	FROM GroupFeeBreakup                                  	");
			query.append("	WHERE                                                   ");
			query.append("		groupId = ?                                         ");
			query.append("	AND feeId != ?											");
			query.append("	AND sendCountryCode = ?									");
			query.append(" 	AND sendCurrencyCode = ? 								");
			query.append(" 	AND sendModeCode = ? 									");
			query.append(" 	AND programCode = ?		   					            ");
			query.append("	AND recvCountryCode = ? 								");
			query.append("	AND recvCurrencyCode = ? 								");
			query.append("	AND receiveModeCode = ? 								");
			query.append(" 	AND processingPartner = ?   							");
			query.append(" 	AND isActive = 'Y'   									");
			query.append("	AND (? BETWEEN rangeFrom AND rangeTo                    ");
			query.append("	OR 	 ? BETWEEN rangeFrom AND rangeTo                    ");
			query.append("	OR 	rangeTo BETWEEN ? AND ?                             ");
			query.append("	OR 	rangeFrom BETWEEN ? AND ?)                          ");
			
			params.add((String)rangeDetails.get(0));//groupId
			paramTypes.add(0);
			params.add(feeId);//groupId
			paramTypes.add(0);
			
			params.add((String)rangeDetails.get(1));//sendCountryCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(2));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(3));//sendModeCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(4));//programCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(5));//recvCountryCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(6));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(7));//recvMode
			paramTypes.add(0);
			params.add((String)rangeDetails.get(8));//processingPartner
			paramTypes.add(0);
			params.add(strRangeFrom);//rangeFrom
			paramTypes.add(0);
			params.add(strRangeTo);//rangeTo
			paramTypes.add(0);
			params.add(strRangeTo);//rangeTo
			paramTypes.add(0);
			params.add(strRangeFrom);//rangeFrom
			paramTypes.add(0);
			params.add(strRangeFrom);//rangeFrom
			paramTypes.add(0);
			params.add(strRangeTo);//rangeTo
			paramTypes.add(0);
		
			result = repository.getRepositoryItems(query, params, paramTypes,(String)rangeDetails.get(0));
			
			if(null != result && result.size() > 0)
			{
				String temp[] = (String [])result.get(0);
				respMsg = temp[0] == null ? "" : temp[0];
			}
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getRangeStatus feeid", "GroupFeeBreakUp.java", "GroupFeeBreakUp", t, Logger.CRITICAL, (String)rangeDetails.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return respMsg;
	}
	
	public int modifyGroupFeeWithRangeCheck(ArrayList grpCtryCurrencyInfo, ArrayList formData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insUpdQry		                 = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+12)
			{
				//check for range exists starts
				String strRangeFrom = (String)grpCtryCurrencyInfo.get(x+3);
				String strRangeTo = (String)grpCtryCurrencyInfo.get(x+4);
				String feeId = (String)grpCtryCurrencyInfo.get(x+1);
				
				String rangeExists = getRangeStatus(formData, strRangeFrom, strRangeTo, feeId);
				//check for range exists ends
				
				Logger.log("feeId :" + feeId + ": recordStatus :"+grpCtryCurrencyInfo.get(x+2)+": strRangeFrom :"+strRangeFrom+": strRangeTo :"+strRangeTo+": rangeExists :"+rangeExists+":", "GroupFeeBreakUp.java", "GroupFeeBreakUp", null, Logger.INFO, (String)grpCtryCurrencyInfo.get(1));
				if("RANGE_NOT_PRESENT".equals(rangeExists))
				{
					insUpdQry	= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
					{
						insUpdQry.append(" INSERT INTO  GroupFeeBreakUp 		");
						insUpdQry.append("			  (feeId, 					");
						insUpdQry.append("		      groupId,					");
						insUpdQry.append("		      recordStatus,				");
						insUpdQry.append("		      sendCountryCode,			");
						insUpdQry.append("		      sendCurrencyCode,			");
						insUpdQry.append("		      recvCountryCode,			");
						insUpdQry.append("		      recvCurrencyCode,			");
						insUpdQry.append("		      sendModeCode,				");
						insUpdQry.append("		      programCode,				");
						insUpdQry.append("		      receiveModeCode,			");
						insUpdQry.append("		      roleId,					");
						insUpdQry.append("		      rangeFrom,				");
						insUpdQry.append("		      rangeTo,					");
						insUpdQry.append("		      groupTxnFee,				");
						insUpdQry.append("		      isGroupFeeApplicable,		");
						insUpdQry.append("		      custTxnFee,				");
						insUpdQry.append("		      isCustFeeApplicable,		");
						insUpdQry.append("		      flatPercFlag,				");
						insUpdQry.append("		      feeType,					");
						insUpdQry.append("		      isActive,					");
						insUpdQry.append("		      updatedBy,				");
						insUpdQry.append("			  updatedUlId,				");
						insUpdQry.append("		      updatedDate,				");
						insUpdQry.append("		      authorizedBy,				");						
						insUpdQry.append("		      authorizedDate,			");
						insUpdQry.append("		      slabId,					");
						insUpdQry.append("		      processingPartner)		");
						insUpdQry.append("		      (							");
						insUpdQry.append("		SELECT 							");
						insUpdQry.append("			  feeId, 					");
						insUpdQry.append("		      groupId,					");
						insUpdQry.append("		      'U',						");
						insUpdQry.append("		      sendCountryCode,			");
						insUpdQry.append("		      sendCurrencyCode,			");
						insUpdQry.append("		      recvCountryCode,			");
						insUpdQry.append("		      recvCurrencyCode,			");
						insUpdQry.append("		      sendModeCode,				");
						insUpdQry.append("		      programCode,				");
						insUpdQry.append("		      receiveModeCode,			");
						insUpdQry.append("		      roleId,					");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append("		      ?,						");
						insUpdQry.append(" " + currentdatetime + ",	");
						insUpdQry.append("		      authorizedBy,				");
						insUpdQry.append("		      authorizedDate,			");
						insUpdQry.append("		      slabId,					");
						insUpdQry.append("		      processingPartner			");
						insUpdQry.append("		FROM							");
						insUpdQry.append("			  GroupFeeBreakUp			");
						insUpdQry.append("		WHERE							");		
						insUpdQry.append("		feeId				= ?	)		");

						params.add((String)grpCtryCurrencyInfo.get(x+3));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+4));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+5));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+6));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+7));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+8));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+9));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+10));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+11)); //feeType
						paramTypes.add(0);
						//params.add((String)grpCtryCurrencyInfo.get(0));
						params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
						paramTypes.add(0);
						params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+1));
						paramTypes.add(0);
					
					}
					else
					{
						
						insUpdQry.append(" UPDATE  GroupFeeBreakUp SET			");
						insUpdQry.append("		rangeFrom			= ? ,		");
						insUpdQry.append("		rangeTo				= ? ,		");
						insUpdQry.append("		groupTxnFee			= ? ,		");
						insUpdQry.append("		isGroupFeeApplicable= ? ,		");
						insUpdQry.append("		custTxnFee			= ? ,		");
						insUpdQry.append("		isCustFeeApplicable	= ? ,		");
						insUpdQry.append("		flatPercFlag		= ? ,		");
						insUpdQry.append("		feeType				= ? ,		");
						insUpdQry.append("		isActive			= ? ,		");
						insUpdQry.append("		updatedBy			= ? ,		");
						insUpdQry.append("		updatedUlId			= ? ,		");
						insUpdQry.append("		updatedDate			= " + currentdatetime + "	");	
						insUpdQry.append("	WHERE 								");
						insUpdQry.append("		feeId				= ?			");
						insUpdQry.append("	AND	recordStatus		= 'U'		");

						params.add((String)grpCtryCurrencyInfo.get(x+3));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+4));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+5));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+6));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+7));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+8));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+9));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+10));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+11));// feeType
						paramTypes.add(0);
						//params.add((String)grpCtryCurrencyInfo.get(0));
						params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
						paramTypes.add(0);
						params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
						paramTypes.add(0);
						params.add((String)grpCtryCurrencyInfo.get(x+1));
						paramTypes.add(0);
						
					}
					
					Logger.log("modifyGroupFeeWithRangeCheck :"+ insUpdQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFeeBreakUp", null, Logger.INFO);
					
					try 
					{
						insertResult = repository.executeQuery(insUpdQry, params, paramTypes, (String)grpCtryCurrencyInfo.get(1));
					}
					catch (Throwable t) 
					{
						Logger.log("Error in modifyGroupFeeWithRangeCheck", "GroupFeeBreakUp.java", "GroupFeeBreakUp", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
						insertResult = -1;
					}
				}
				else
				{
					
				}
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFeeWithRangeCheck", "GroupFeeBreakUp.java", "GroupFeeBreakUp", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			insUpdQry	   = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	}
	
	//Agent Module starts
	
	public TransactionDataObj computeAgentFee(TransactionDataObj txnObj) 
	{
		txnObj = getGroupAgentFeeBreakUp(txnObj);
		

		if(txnObj.getSendGroupId().equals("ALN"))
			Logger.log("txnObj.isFeeDefine() :"+txnObj.isFeeDefine()+" :: isGroupFeeApplicable :"+isGroupFeeApplicable+" :: isCustFeeApplicable :"+isCustFeeApplicable+" :: txnObj.getIsOptionalFeeApplicable() : " + txnObj.getIsOptionalFeeApplicable(), "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
		
		
		if(txnObj.isFeeDefine())
		{
			transactionAmt = Double.parseDouble(txnObj.getTransactionAmount());
			
			Logger.log("\n 2194 transactionAmt :"+ transactionAmt +" :: flatPercFlag :"+flatPercFlag, "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());

			// Fee amounts are on Flat basis
			if(flatPercFlag.equalsIgnoreCase("F")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{		
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + groupTxnFee));
					//totalFee += groupTxnFee;
					txnObj.setGroupTxnFee(""+groupTxnFee);
				}
				else
				{
					txnObj.setGroupTxnFee("0");
				}
				
				// for swift charge ignore fee or zero of cust txn fee
				if(null != txnObj.getSwiftChargeType() && "BEN".equals(txnObj.getSwiftChargeType()))
				{
					txnObj.setCustTxnFee("0");
				}
				else
				{
					if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
					{
						totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
						//totalFee += custTxnFee;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
					else
					{
						txnObj.setCustTxnFee("0");
					}
					
					if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
					{
						totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
						//totalFee += custTxnFee;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
				}
				
				Logger.log("\n 2229 totalFee :"+ totalFee +" :: groupTxnFee :"+groupTxnFee +" :: custTxnFee :"+custTxnFee, "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
			} 
			// Fee amounts are on Percentage basis
			else if(flatPercFlag.equalsIgnoreCase("P")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee += transactionAmt * groupTxnFee * 0.01;
					txnObj.setGroupTxnFee(""+groupTxnFee);
				}
				else
				{
					txnObj.setGroupTxnFee("0");
				}
				
				// for swift charge ignore fee or zero of cust txn fee
				if(null != txnObj.getSwiftChargeType() && "BEN".equals(txnObj.getSwiftChargeType()))
				{
					txnObj.setCustTxnFee("0");
				}
				else
				{
					if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
					{
						totalFee += transactionAmt * custTxnFee * 0.01;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
					else
					{
						txnObj.setCustTxnFee("0");
					}
					
					if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
					{
						totalFee += transactionAmt * custTxnFee * 0.01;
						txnObj.setCustTxnFee(""+custTxnFee);
					}
				}
				
				Logger.log("\n 2260 totalFee :"+ totalFee +" :: groupTxnFee :"+groupTxnFee +" :: custTxnFee :"+custTxnFee, "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
			}
			
			// merchant fee applicable 
			if(isMerchantFeeApplicable.equalsIgnoreCase("Y")) 
			{
				if(merchFeeFlatPercFlag.equalsIgnoreCase("F")) 
				{
					totalFee += merchantTxnFee;
					txnObj.setMerchantTxnFee(""+merchantTxnFee);
				}

				if(merchFeeFlatPercFlag.equalsIgnoreCase("P")) 
				{
					totalFee += transactionAmt * merchantTxnFee * 0.01;
					txnObj.setMerchantTxnFee(""+merchantTxnFee);
				}
				
				Logger.log("\n 2278 totalFee :"+ totalFee +" :: merchFeeFlatPercFlag :"+merchFeeFlatPercFlag +" :: merchantTxnFee :"+merchantTxnFee, "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
			}
			else
			{
				txnObj.setMerchantTxnFee("0");
			}
			
			//fee before applying promo
			txnObj.setTotalFeeWithoutPromo(""+totalFee);
			Logger.log("\n 2287 totalFee :"+ totalFee , "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
						
			//promo start
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("FW".equalsIgnoreCase(promoDto.getPromoType()))
						{
							totalFee =  0.0d;
							break;
						}
						
						if("FC".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									totalFee =  Double.parseDouble(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									totalFee = transactionAmt * Double.parseDouble(promoDto.getPromoValue());
								}
							}
							// only if case of fee charge
							txnObj.setTotalFeeWithoutPromo(""+totalFee);
						}
						
						if("FA".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									totalFee = totalFee +  Double.parseDouble(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									totalFee = totalFee + (transactionAmt * Double.parseDouble(promoDto.getPromoValue()));
								}
							}
						}
						
						if("FD".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									totalFee = totalFee -  Double.parseDouble(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee - (transactionAmt * Double.parseDouble(promoDto.getPromoValue()) * 0.01);
									totalFee = totalFee -  (totalFee * Double.parseDouble(promoDto.getPromoValue()));
								}
							}
							
							if(totalFee <= 0)
							{
								totalFee = 0.0d;
							}
						}
						
						if("AD".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									amountDiscount =  Double.parseDouble(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									amountDiscount = transactionAmt * Double.parseDouble(promoDto.getPromoValue());
								}
							}
						}
					}
				}
			}
			
			//promo end
			
			txnObj.setTotalFee("" + totalFee);
			txnObj.setFeeFlatPercFlag(flatPercFlag);
			txnObj.setFeeType(feeType);
			
			Logger.log("\n 2392 totalFee :"+ totalFee + " flatPercFlag: " + flatPercFlag + " feeType: " + feeType , "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
			
			//------------ Compute Fee Tax  ----------------
			txnObj = getGroupFeeTaxBreakUp(txnObj);
			
			// add fee tax in total fee
			if(null != txnObj.getFeeTax() && !"".equals(txnObj.getFeeTax()) && totalFee > 0)
			{
				totalFee = totalFee + Double.parseDouble(txnObj.getFeeTax());
				txnObj.setTotalFee("" + totalFee);
				Logger.log("\n 2403 totalFee :"+ totalFee + " txnObj.getFeeTax(): " + txnObj.getFeeTax() , "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
			}
			
			if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
			{
				if(totalFee <= 0)
				{
					txnObj.setFeeTax("0.00");
				}
			}
			
			// amount discount on transaction
			if(amountDiscount > 0.0)
			{
				txnObj.setPromoAmountDiscount(""+amountDiscount);
			}
			//------------ Compute Fee Tax  ----------------
			
			if(feeType != null && feeType.equals("T"))
				txnObj.setTransactionNetAmount("" + (transactionAmt));
			else
				txnObj.setTransactionNetAmount("" + (transactionAmt - totalFee));
			
			
			BigDecimal bigTransactionAmt = new BigDecimal("" + txnObj.getTransactionNetAmount());
			bigTransactionAmt = bigTransactionAmt.setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			
			txnObj.setTransactionNetAmount("" + bigTransactionAmt);
			
			txnObj.setFeeDefine(true);
			txnObj.setIsGroupFeeApplicable(isGroupFeeApplicable);
			txnObj.setIsCustFeeApplicable(isCustFeeApplicable);
			
			try
			{
				if(txnObj.getSendGroupId().equals("ALN"))
				{
					double calTxnAmnt = Double.parseDouble(txnObj.getTransactionAmount());
					
					Logger.log("\n 2440GG40 calTxnAmnt : " + calTxnAmnt + " getPayModeTypeFee1 : " + txnObj.getPayModeTypeFee1() + " Total Fee : " + txnObj.getTotalFee() + " getPayModeTypeCharges1 : " + txnObj.getPayModeTypeCharges1(), "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());					
					
					if(txnObj.getPayModeTypeCharges1() != null && !txnObj.getPayModeTypeCharges1().equals("") && Double.parseDouble(txnObj.getPayModeTypeCharges1()) > 0)
						calTxnAmnt = calTxnAmnt + (Double.parseDouble("" + txnObj.getPayModeTypeCharges1()) ); //PayModeTypeCharges1());
						//calTxnAmnt = calTxnAmnt + (Double.parseDouble(txnObj.getPayModeTypeFee1()) - Double.parseDouble("" + txnObj.getTotalFee()) ); //PayModeTypeCharges1());
					Logger.log("\n 2445GG45 calTxnAmnt : " + calTxnAmnt + " getPayModeTypeFee1 : " + txnObj.getPayModeTypeFee1() + " Total Fee : " + txnObj.getTotalFee() + " getPayModeTypeCharges1 : " + txnObj.getPayModeTypeCharges1(), "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
					
					if(txnObj.getPayModeTypeCharges2() != null && !txnObj.getPayModeTypeCharges2().equals("") && Double.parseDouble(txnObj.getPayModeTypeCharges2()) > 0)
						calTxnAmnt = calTxnAmnt + Double.parseDouble(txnObj.getPayModeTypeFee2()); //getPayModeTypeCharges2());
					
					if(txnObj.getPayModeTypeCharges3() != null && !txnObj.getPayModeTypeCharges3().equals("") && Double.parseDouble(txnObj.getPayModeTypeCharges3()) > 0)
						calTxnAmnt = calTxnAmnt + Double.parseDouble(txnObj.getPayModeTypeFee3()); //getPayModeTypeCharges3());
					
					if(txnObj.getPayModeTypeCharges4() != null && !txnObj.getPayModeTypeCharges4().equals("") && Double.parseDouble(txnObj.getPayModeTypeCharges4()) > 0)
						calTxnAmnt = calTxnAmnt + Double.parseDouble(txnObj.getPayModeTypeFee4()); //getPayModeTypeCharges4());
					
					if(txnObj.getPayModeTypeCharges5() != null && !txnObj.getPayModeTypeCharges5().equals("") && Double.parseDouble(txnObj.getPayModeTypeCharges5()) > 0)
						calTxnAmnt = calTxnAmnt + Double.parseDouble(txnObj.getPayModeTypeFee5()); //getPayModeTypeCharges5());
					
					Logger.log("calTxnAmnt : 1 : " + calTxnAmnt, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.DEBUG, txnObj.getSendGroupId());
					
					BigDecimal bigTransactionAmt1 = new BigDecimal("" + calTxnAmnt);
					bigTransactionAmt1 = bigTransactionAmt1.setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
					
					txnObj.setTransactionAmount("" + bigTransactionAmt1);				
				}
			}
			catch(Exception e)
			{
				Logger.log("Error while calculating txnamount with payment mode charges : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getPayModeTypeCharges1()  + ", " + txnObj.getPayModeTypeCharges2()  + ", " + txnObj.getPayModeTypeCharges3()  + ", " + txnObj.getPayModeTypeCharges4() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING, txnObj.getSendGroupId());
				
			}
		}
		else
		{
			feeErrCode = "FBERR1001";
			feeErrMsg = "Fee Not Define.";
			Logger.log("Fee not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING, txnObj.getSendGroupId());
			
			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(feeErrCode);
				txnObj.setTxnErrMsg(feeErrMsg);
				txnObj.setTxnErrParam(feeErrParam);
			}
		}
		
		Logger.log("TransactionObject after setting fee data::"+txnObj+"::", "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());

		Logger.log("Agent Fee Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Cust Fee : " + txnObj.getCustTxnFee() + "\n"
			+ "Group Fee : " + txnObj.getGroupTxnFee() + "\n"
			+ "Flat Perc Flag : " + txnObj.getFeeFlatPercFlag() + "\n"
			+ "Fee Type : " + txnObj.getFeeType() + "\n"  
			+ "Fee Tax : " + txnObj.getFeeTax() + "\n"
			+ "Group Txn Fee : " + txnObj.getGroupTxnFee() + "\n"
			+ "Cust Txn Fee : " + txnObj.getCustTxnFee() + "\n"
			+ "Total Fee : " + txnObj.getTotalFee() + "\n"
			+ "Is Fee Define : " + txnObj.isFeeDefine() + "\n"
			+ "Is Optional Fee Define : " + txnObj.getIsOptionalFeeApplicable()  + "\n"
			+ "isMerchantFeeApplicable : " + txnObj.getIsMerchantFeeApplicable() + "\n"
			+ "merchFeeFlatPercFlag : " + txnObj.getMerchFeeFlatPercFlag() + "\n"
			+ "Merchant Fee : " + txnObj.getMerchantTxnFee()  + "\n"
			+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING, txnObj.getSendGroupId());

		return txnObj;
	}
	
	public TransactionDataObj getGroupAgentFeeBreakUp(TransactionDataObj txnObj) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		ArrayList bankResult			= new ArrayList();
		ArrayList ancResult				= new ArrayList();
		ArrayList bncResult				= new ArrayList();
		
		txnObj.setFeeDefine(false);
		
		//double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		//double roundAmount	= Math.ceil(amount);	
		try
		{
			bankResult 	= getBankFeeDetails(txnObj);
		}
		catch(Throwable t)
		{
			Logger.log("Error occured while setting Bank Fee details (getBankFeeDetails)", "GroupFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		
		try
		{
			ancResult 	= getAgencyFeeDetails(txnObj);
		}
		catch(Throwable t)
		{
			Logger.log("Error occured while setting Agency Fee details (getAgencyFeeDetails)", "GroupFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		
		try
		{
			bncResult 	= getBranchFeeDetails(txnObj);
		}
		catch(Throwable t)
		{
			Logger.log("Error occured while setting Branch Fee details (getBranchFeeDetails)", "GroupFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		
		if(txnObj.getSendGroupId().equals("ALN"))
			Logger.log("txnObj.isBankFeeFlag() :"+txnObj.isBankFeeFlag()+" :: txnObj.isAncFeeFlag() :"+txnObj.isAncFeeFlag()+" :: txnObj.isBncFeeFlag() :"+txnObj.isBncFeeFlag(), "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
		
		//Flag to specify which rate to be applied
		if(txnObj.isBankFeeFlag())
		{
			result = bankResult;
		}
		if(txnObj.isAncFeeFlag())
		{
			result = ancResult;
		}
		if(txnObj.isBncFeeFlag())
		{
			result = bncResult;
		}
		
		if(txnObj.getSendGroupId().equals("ALN"))
			Logger.log("result :"+result, "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());

		
		if(result != null && result.size() > 0)
		{
			Logger.log("getGroupAgentFeeBreakUp Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING, txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			txnObj.setFeeDefine(true);

			groupTxnFee   			= Float.parseFloat(temp[0]);
			isGroupFeeApplicable	= temp[1];
			custTxnFee				= Float.parseFloat(temp[2]);
			isCustFeeApplicable		= temp[3];
			flatPercFlag			= temp[4];
			feeType					= temp[5];
			
			/*if(txnObj.getSendGroupId().equals("ALN"))
				custTxnFee = Float.parseFloat("" + txnObj.getBankCustTxnFee()); code commented by yash*/
		}
		
		if(txnObj.isFixFeeDefine())
		{
			Logger.log("getGroupAgentFeeBreakUp Fixed Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING, txnObj.getSendGroupId());
			
			txnObj.setFeeDefine(true);

			groupTxnFee   			= Float.parseFloat(txnObj.getFixGroupTxnFee());
			isGroupFeeApplicable	= txnObj.getFixIsGroupFeeApplicable();
			custTxnFee				= Float.parseFloat(txnObj.getFixCustTxnFee());
			isCustFeeApplicable		= txnObj.getFixIsCustFeeApplicable();
			flatPercFlag			= txnObj.getFixFlatPercFlag();
			feeType					= txnObj.getFixFeeType();
			
			txnObj.setTlrGroupTxnFee(""+groupTxnFee);
			txnObj.setTlrIsGroupFeeApplicable(isGroupFeeApplicable);
			txnObj.setTlrCustTxnFee(""+custTxnFee);
			txnObj.setTlrIsCustFeeApplicable(isCustFeeApplicable);
			txnObj.setTlrFlatPercFlag(flatPercFlag);
			txnObj.setTlrFeeType(feeType);
		}
		
		return txnObj;
	}
	
	public ArrayList getBankFeeDetails(TransactionDataObj txnObj) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		txnObj.setFeeDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT							");  
		query.append("		groupTxnFee,   				");
		query.append("		isGroupFeeApplicable,		");
		query.append("		custTxnFee,   				");
		query.append("		isCustFeeApplicable,		");
		query.append("		flatPercFlag,				");
		query.append("		feeType						");
		query.append(" FROM 							"); 
		query.append(" 		GroupFeeBreakUp				"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		
		if(!txnObj.getSendGroupId().equals("ALN"))
		{
			query.append(" AND	processingPartner	= ?		");
		}
		
		query.append(" AND	isActive			= 'Y'	");
		

		if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
		{
			params.add(amount);
			paramTypes.add(4);	
		}
		else
		{
			params.add(roundAmount);
			paramTypes.add(4);	
		}
		
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		
		if(!txnObj.getSendGroupId().equals("ALN"))
		{
			params.add(txnObj.getProcessingPartner());
			paramTypes.add(0);
		}
			
		try
		{			
			Logger.log("Bank getBankFeeDetails GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankFeeDetails GroupFeeBreakUp", "GroupFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("Bank(IBTR) Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING, txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setFeeDefine(true);

			txnObj.setBankGroupTxnFee(temp[0] == null ? "0" : temp[0]);
			txnObj.setBankIsGroupFeeApplicable(temp[1] == null ? "N" : temp[1]);
			txnObj.setBankCustTxnFee(temp[2] == null ? "0" : temp[2]);
			txnObj.setBankIsCustFeeApplicable(temp[3] == null ? "N" : temp[3]);
			txnObj.setBankFlatPercFlag(temp[4] == null ? "F" : temp[4]);
			txnObj.setBankFeeType(temp[5] == null ? "T" : temp[5]);
			txnObj.setBankFeeFlag(true);
		}
		
		return result;
	}
	
	public ArrayList getAgencyFeeDetails(TransactionDataObj txnObj) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		txnObj.setFeeDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		query.append("  SELECT 									");
		query.append("      groupTxnFee,						");//0
		query.append("  	isGroupFeeApplicable,				");//1
		query.append("  	custTxnFee,		 					");//2
		query.append("  	isCustFeeApplicable,				");//3
		query.append("  	flatPercFlag,			 			");//4
		query.append("  	feeType						 		");//5
		query.append("  FROM AgentFeeBreakUp WHERE 				");
		query.append("      agencyId = ?						");
		query.append("  AND groupId = ?							");
		query.append("  AND SLABID = 							");
		query.append("  (SELECT								  	");
		if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("		TOP 1				 	 		");  
		}
		query.append("  	SLABID								");
		query.append("  FROM 								 	");
		query.append("  	GroupFeeBreakUp					 	");
		query.append("  WHERE 							 		");
		query.append("  		?								");
		query.append("  BETWEEN rangeFrom AND rangeTo			");
		query.append("  AND	groupId				= ?			 	");
		query.append("  AND	recordStatus		= 'A'			");
		query.append("  AND	sendCountryCode		= ?				");
		query.append("  AND	sendCurrencyCode	= ?				");
		query.append("  AND	recvCountryCode		= ?				");
		query.append("  AND	recvCurrencyCode	= ?				");
		query.append("  AND	receiveModeCode		= ?				");
		query.append("  AND	sendModeCode		= ?				");
		query.append("  AND	programCode			= ?				");
		query.append("  AND	roleId				= ?				");
		
		if(!txnObj.getSendGroupId().equals("ALN"))
		{
			query.append("  AND	processingPartner	= ?				");
		}
		
		query.append("  AND	isActive			= 'Y'			");
		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("  AND rownum = 1							");
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("  LIMIT 1							");
		}
		query.append("  	)									");
		
		params.add(txnObj.getEntityId());
		paramTypes.add(0);
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		
		if(!txnObj.getSendGroupId().equals("ALN"))
		{
			params.add(txnObj.getProcessingPartner());
			paramTypes.add(0);
		}
			
		try
		{			
			Logger.log("Agency getAgencyFeeDetails GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgencyFeeDetails GroupFeeBreakUp", "GroupFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("Agency Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING, txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setFeeDefine(true);

			txnObj.setAncGroupTxnFee(temp[0] == null ? "0" : temp[0]);
			txnObj.setAncIsGroupFeeApplicable(temp[1] == null ? "N" : temp[1]);
			txnObj.setAncCustTxnFee(temp[2] == null ? "0" : temp[2]);
			txnObj.setAncIsCustFeeApplicable(temp[3] == null ? "N" : temp[3]);
			txnObj.setAncFlatPercFlag(temp[4] == null ? "F" : temp[4]);
			txnObj.setAncFeeType(temp[5] == null ? "T" : temp[5]);
			txnObj.setAncFeeFlag(true);
		}
		else
		{
			txnObj.setAncGroupTxnFee("0");
			txnObj.setAncIsGroupFeeApplicable("N");
			txnObj.setAncCustTxnFee("0");
			txnObj.setAncIsCustFeeApplicable("N");
			txnObj.setAncFlatPercFlag("F");
			txnObj.setAncFeeType("T");
			txnObj.setAncFeeFlag(false);
		}
		
		return result;
	}
	
	public ArrayList getBranchFeeDetails(TransactionDataObj txnObj) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		txnObj.setFeeDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		query.append("  SELECT 									");
		query.append("      groupTxnFee,						");//0
		query.append("  	isGroupFeeApplicable,				");//1
		query.append("  	custTxnFee,		 					");//2
		query.append("  	isCustFeeApplicable,				");//3
		query.append("  	flatPercFlag,			 			");//4
		query.append("  	feeType						 		");//5
		query.append("  FROM BranchFeeBreakUp WHERE 			");
		query.append("      agencyId = ?						");
		query.append("  AND branchId = ?						");
		query.append("  AND groupId = ?							");
		query.append("  AND SLABID = 							");
		query.append("  (SELECT								  	");
		
		if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("		TOP 1				 	 		");  
		}
		
		query.append("  	SLABID								");
		query.append("  FROM 								 	");
		query.append("  	GroupFeeBreakUp					 	");
		query.append("  WHERE 							 		");
		query.append("  		?								");
		query.append("  BETWEEN rangeFrom AND rangeTo			");
		query.append("  AND	groupId				= ?			 	");
		query.append("  AND	recordStatus		= 'A'			");
		query.append("  AND	sendCountryCode		= ?				");
		query.append("  AND	sendCurrencyCode	= ?				");
		query.append("  AND	recvCountryCode		= ?				");
		query.append("  AND	recvCurrencyCode	= ?				");
		query.append(" AND	receiveModeCode		= ?				");
		query.append("  AND	sendModeCode		= ?				");
		query.append("  AND	programCode			= ?				");
		query.append("  AND	roleId				= ?				");
		
		if(!txnObj.getSendGroupId().equals("ALN"))
		{
			query.append(" AND	processingPartner	= ?				");
		}
		
		query.append("  AND	isActive			= 'Y'			");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("  AND rownum = 1							");
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("  LIMIT 1							");
		}
			
		query.append("  	)									");
		
		params.add(txnObj.getEntityId());
		paramTypes.add(0);
		params.add(txnObj.getBranchId());
		paramTypes.add(0);
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		
		if(!txnObj.getSendGroupId().equals("ALN"))
		{
			params.add(txnObj.getProcessingPartner());
			paramTypes.add(0);
		}
			
		try
		{			
			Logger.log("Branch getBranchFeeDetails GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBranchFeeDetails GroupFeeBreakUp", "GroupFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("Branch Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING, txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setFeeDefine(true);

			txnObj.setBncGroupTxnFee(temp[0] == null ? "0" : temp[0]);
			txnObj.setBncIsGroupFeeApplicable(temp[1] == null ? "N" : temp[1]);
			txnObj.setBncCustTxnFee(temp[2] == null ? "0" : temp[2]);
			txnObj.setBncIsCustFeeApplicable(temp[3] == null ? "N" : temp[3]);
			txnObj.setBncFlatPercFlag(temp[4] == null ? "F" : temp[4]);
			txnObj.setBncFeeType(temp[5] == null ? "T" : temp[5]);
			txnObj.setBncFeeFlag(true);
		}
		else
		{
			txnObj.setBncGroupTxnFee("0");
			txnObj.setBncIsGroupFeeApplicable("N");
			txnObj.setBncCustTxnFee("0");
			txnObj.setBncIsCustFeeApplicable("N");
			txnObj.setBncFlatPercFlag("F");
			txnObj.setBncFeeType("T");
			txnObj.setBncFeeFlag(false);
		}
		
		return result;
	}
	
	public ArrayList getSendProgramFeeList(ArrayList feeData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT							");  
		query.append("		groupTxnFee,   				");
		query.append("		isGroupFeeApplicable,		");
		query.append("		custTxnFee,   				");
		query.append("		isCustFeeApplicable,		");
		query.append("		flatPercFlag,				");
		query.append("		feeType						");
		query.append(" FROM 							"); 
		query.append(" 		GroupFeeBreakUp				"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	isActive			= 'Y'	");	
		
		params.add(feeData.get(1));//amount
		paramTypes.add(0);	
		params.add(feeData.get(0));	//Send GroupId
		paramTypes.add(0);
		params.add(feeData.get(2));	//Send ModeCode
		paramTypes.add(0);
		params.add(feeData.get(3));	//ProgramCode
		paramTypes.add(0);
		params.add(feeData.get(4));	//SendRoleId
		paramTypes.add(0);

		try
		{			
			Logger.log("getSendProgramFeeList GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO, (String)feeData.get(1));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)feeData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupFeeBreakUp GroupFeeBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL, (String)feeData.get(1));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public String getFeeTaxAddOnDetails(String feeTaxId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String strApplicableOn = "";		
				
		query.append(" select applicableOn from GroupFeeTaxAddOnDtls where groupFeeTaxId=? and groupid=? and isActive='Y' and recordStatus='A' ");		
		
		params.add(feeTaxId);
		paramTypes.add(1);	
		params.add(groupId);
		paramTypes.add(0);
		
		Logger.log("query :"+query.toString() +" params :"+params+" paramTypes :"+paramTypes, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO,groupId);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupFeeBreakUp GroupFeeBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL,groupId);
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
			
			strApplicableOn	= temp[0] == null ? "" :temp[0];
		}
		
		return strApplicableOn;
	}
	
 	public TransactionDataObj computeFeeBigDecimal(TransactionDataObj txnObj) {
		
		txnObj = getGroupFeeBreakUpBigDecimal(txnObj);
		
		if(txnObj.isFeeDefine())
		{
			//transactionAmt = Double.parseDouble(txnObj.getTransactionAmount());
			BigDecimal transactionAmtBD = new BigDecimal(txnObj.getTransactionAmount()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

			// Fee amounts are on Flat basis
			if(flatPercFlag.equalsIgnoreCase("F")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{		
					//totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + groupTxnFee));
					totalFeeBD	= (totalFeeBD.add(groupTxnFeeBD)).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
					//totalFee += groupTxnFee;
					txnObj.setGroupTxnFee(""+groupTxnFeeBD);
				}
				else
				{
					txnObj.setGroupTxnFee("0");
				}
				
				// for swift charge ignore fee or zero of cust txn fee
				if(null != txnObj.getSwiftChargeType() && "BEN".equals(txnObj.getSwiftChargeType()))
				{
					txnObj.setCustTxnFee("0");
				}
				else
				{
					if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
					{
						//totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
						totalFeeBD	= (totalFeeBD.add(custTxnFeeBD)).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
						//totalFee += custTxnFee;
						txnObj.setCustTxnFee(""+custTxnFeeBD);
					}
					else
					{
						txnObj.setCustTxnFee("0");
					}
					
					if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
					{
						//totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
						totalFeeBD	= (totalFeeBD.add(custTxnFeeBD)).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
						//totalFee += custTxnFee;
						txnObj.setCustTxnFee(""+custTxnFeeBD);
					}
				}
			} 
			// Fee amounts are on Percentage basis
			else if(flatPercFlag.equalsIgnoreCase("P")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{
					//totalFee += transactionAmt * groupTxnFee * 0.01;
					
					totalFeeBD = totalFeeBD.add((transactionAmtBD.multiply(groupTxnFeeBD.multiply(new BigDecimal("0.0"))))).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
					txnObj.setGroupTxnFee(""+groupTxnFeeBD);
				}
				else
				{
					txnObj.setGroupTxnFee("0");
				}
				
				// for swift charge ignore fee or zero of cust txn fee
				if(null != txnObj.getSwiftChargeType() && "BEN".equals(txnObj.getSwiftChargeType()))
				{
					txnObj.setCustTxnFee("0");
				}
				else
				{
					if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
					{
						//totalFee += transactionAmt * custTxnFee * 0.01;
						totalFeeBD = totalFeeBD.add((transactionAmtBD.multiply(custTxnFeeBD.multiply(new BigDecimal("0.01"))))).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
						txnObj.setCustTxnFee(""+custTxnFeeBD);
					}
					else
					{
						txnObj.setCustTxnFee("0");
					}
					
					if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
					{
						//totalFee += transactionAmt * custTxnFee * 0.01;
						totalFeeBD = totalFeeBD.add((transactionAmtBD.multiply(custTxnFeeBD.multiply(new BigDecimal("0.01"))))).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
						txnObj.setCustTxnFee(""+custTxnFeeBD);
					}
				}
			}
			
			// merchant fee applicable 
			if(isMerchantFeeApplicable.equalsIgnoreCase("Y")) 
			{
				if(merchFeeFlatPercFlag.equalsIgnoreCase("F")) 
				{
					//totalFee += merchantTxnFee;
					totalFeeBD = totalFeeBD.add(merchantTxnFeeBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
					txnObj.setMerchantTxnFee(""+merchantTxnFeeBD);
				}

				if(merchFeeFlatPercFlag.equalsIgnoreCase("P")) 
				{
					//totalFee += transactionAmt * merchantTxnFee * 0.01;
					
					totalFeeBD = totalFeeBD.add((transactionAmtBD.multiply(merchantTxnFeeBD.multiply(new BigDecimal("0.01"))))).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

					txnObj.setMerchantTxnFee(""+merchantTxnFee);
				}				
			}
			else
			{
				txnObj.setMerchantTxnFee("0");
			}
			
			//fee before applying promo
			txnObj.setTotalFeeWithoutPromo(""+totalFee);
			
			
			BigDecimal bigTotalFee = totalFeeBD;
			BigDecimal actualTotalFee = totalFeeBD;

			BigDecimal bigTxnAmt= transactionAmtBD;

			BigDecimal bigAmountDiscount = new BigDecimal("0.00");

			BigDecimal totalFeeMaxCapping = new BigDecimal("0.00");
			
			//------------ Compute Fee Tax before promo----------------
			txnObj.setTotalFee(""+bigTotalFee);
			txnObj = getGroupFeeTaxBreakUpBigDecimal(txnObj);
			
			// add fee tax in total fee
			if(null != txnObj.getFeeTax() && !"".equals(txnObj.getFeeTax()) && Double.parseDouble(""+bigTotalFee) > 0)
			{
				txnObj.setFeeTaxWithoutPromo(""+txnObj.getFeeTax());
				//txnObj.setFeeTax(null);
			}
			
			//promo start
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("FW".equalsIgnoreCase(promoDto.getPromoType()))
						{
							bigTotalFee = new BigDecimal("0.00");
							//totalFee =  0.0d;
							break;
						}
						
						if("FC".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{
									
									bigTotalFee = new BigDecimal(promoDto.getPromoValue());
									
									//totalFee =  Double.parseDouble(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = transactionAmt * Double.parseDouble(promoDto.getPromoValue());
									
									bigTotalFee = bigTxnAmt.multiply(new BigDecimal(promoDto.getPromoValue()));

								}
							}
							// only if case of fee charge
							//txnObj.setTotalFeeWithoutPromo(""+totalFee);
							txnObj.setTotalFeeWithoutPromo(""+bigTotalFee);
						}
						
						if("FA".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee +  Double.parseDouble(promoDto.getPromoValue());
									bigTotalFee = bigTotalFee.add(new BigDecimal(promoDto.getPromoValue()));
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee + (transactionAmt * Double.parseDouble(promoDto.getPromoValue()));
									
									bigTotalFee = bigTotalFee.add(bigTxnAmt.multiply(new BigDecimal(promoDto.getPromoValue())));

								}
							}
						}
						
						if("FD".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee -  Double.parseDouble(promoDto.getPromoValue());
									
									bigTotalFee = bigTotalFee.subtract(new BigDecimal(promoDto.getPromoValue()));

								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//totalFee = totalFee - (transactionAmt * Double.parseDouble(promoDto.getPromoValue()) * 0.01);
									//totalFee = totalFee -  (actualTotalFee * Double.parseDouble(promoDto.getPromoValue()));
									
									bigTotalFee = bigTotalFee.subtract(actualTotalFee.multiply(new BigDecimal(promoDto.getPromoValue())));
								}
							}
							
							/*if(totalFee <= 0)
							{
								totalFee = 0.0d;
							}*/
							
							if(Double.parseDouble(""+bigTotalFee) <= 0)
							{
								bigTotalFee = new BigDecimal("0.00"); 
							}
							
							if(promoDto.isCappingApplicable())
							{	
								totalFeeMaxCapping = totalFeeMaxCapping.add(new BigDecimal(promoDto.getMaxCapping()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption()));
							}
						}
						
						if("AD".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									//amountDiscount =  Double.parseDouble(promoDto.getPromoValue());
									
									bigAmountDiscount = new BigDecimal(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									//amountDiscount = transactionAmt * Double.parseDouble(promoDto.getPromoValue());
									
									bigAmountDiscount = bigTxnAmt.multiply(new BigDecimal(promoDto.getPromoValue()));

								}
							}
						}
					}
				}
			}
			//promo end
			
			//max benefit capping logic
			
			Logger.log("txnObj.isCappingApplicable :"+txnObj.isCappingApplicable()+ " totalFeeMaxCapping :"+totalFeeMaxCapping+ " bigTotalFee :"+bigTotalFee+ " actualTotalFee :"+actualTotalFee , "GroupFeeBreakUp.java", "GroupFee", null, Logger.DEBUG, txnObj.getSendGroupId());
			
			if(txnObj.isCappingApplicable() && totalFeeMaxCapping.doubleValue() > 0)
			{
				BigDecimal bigTotalMaxCapping  =  totalFeeMaxCapping.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

				BigDecimal benefit = actualTotalFee.subtract(bigTotalFee);
				
				Logger.log("Capping :benefit FEE:"+benefit+" bigTotalMaxCapping :"+bigTotalMaxCapping+ " bigTotalFee :"+bigTotalFee+ " actualTotalFee :"+actualTotalFee , "GroupFeeBreakUp.java", "GroupFee", null, Logger.DEBUG, txnObj.getSendGroupId());
				
				if(benefit.doubleValue() > 0 && benefit.doubleValue() > bigTotalMaxCapping.doubleValue())
				{
					bigTotalFee = actualTotalFee.subtract(bigTotalMaxCapping);
					txnObj.setDisplayCapping(true);
				}
			}
			
			Logger.log("Capping: bigTotalMaxCapping :"+totalFeeMaxCapping+ " bigTotalFee :"+bigTotalFee+ " actualTotalFee :"+actualTotalFee , "GroupFeeBreakUp.java", "GroupFee", null, Logger.DEBUG, txnObj.getSendGroupId());
			
			txnObj.setFeeWithPromo("" + bigTotalFee);
			txnObj.setTotalFee("" + bigTotalFee);
			txnObj.setFeeFlatPercFlag(flatPercFlag);
			txnObj.setFeeType(feeType);
			
			txnObj.setTotalMaxFeeCapping(""+totalFeeMaxCapping);
			
			//------------ Compute Fee Tax  ----------------
			txnObj = getGroupFeeTaxBreakUpBigDecimal(txnObj);
			
			// add fee tax in total fee
			if(null != txnObj.getFeeTax() && !"".equals(txnObj.getFeeTax()) && bigTotalFee.doubleValue() > 0)
			{
				bigTotalFee = bigTotalFee.add(new BigDecimal(txnObj.getFeeTax())).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
				//totalFee = totalFee + Double.parseDouble(txnObj.getFeeTax());
				txnObj.setTotalFee("" + bigTotalFee);
			}
			
			if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
			{
				if(bigTotalFee.doubleValue() <= 0)
				{
					txnObj.setFeeTax("0.00");
				}
			}
			
			// amount discount on transaction
			//if(amountDiscount > 0.0)
			if(Double.parseDouble(""+bigAmountDiscount) > 0)
			{
				txnObj.setPromoAmountDiscount(""+bigAmountDiscount);
			}
			//------------ Compute Fee Tax  ----------------
			
			if(feeType != null && feeType.equals("T"))
				txnObj.setTransactionNetAmount("" + (transactionAmt));
			else
				txnObj.setTransactionNetAmount("" + (bigTxnAmt.subtract(bigTotalFee)));
				//txnObj.setTransactionNetAmount("" + (transactionAmt - totalFee));
			
			BigDecimal bigTransactionAmt = new BigDecimal("" + txnObj.getTransactionNetAmount());
			bigTransactionAmt = bigTransactionAmt.setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			
			txnObj.setTransactionNetAmount("" + bigTransactionAmt);
			
			if(null != txnObj.getLimitWithFee() && "Y".equals(txnObj.getLimitWithFee()))
			{
				//BigDecimal bigTotalsFee= new BigDecimal("" + totalFee);
				
				if(txnObj.getFeeType() != null && txnObj.getFeeType().equals("T"))
				{
					bigTransactionAmt = bigTransactionAmt.add(bigTotalFee);
					txnObj.setLimitSendAmount(""+bigTransactionAmt);
				}
			}
			
			txnObj.setFeeDefine(true);
			txnObj.setIsGroupFeeApplicable(isGroupFeeApplicable);
			txnObj.setIsCustFeeApplicable(isCustFeeApplicable);
			
			txnObj.setMerchFeeFlatPercFlag(merchFeeFlatPercFlag);
			txnObj.setIsMerchantFeeApplicable(isMerchantFeeApplicable);
		}
		else
		{
			feeErrCode = "FBERR1001";
			feeErrMsg = "Fee Not Define.";
			Logger.log("Fee not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(feeErrCode);
				txnObj.setTxnErrMsg(feeErrMsg);
				txnObj.setTxnErrParam(feeErrParam);
			}
		}		

		Logger.log(" Fee Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Cust Fee : " + txnObj.getCustTxnFee() + "\n"
			+ "Group Fee : " + txnObj.getGroupTxnFee() + "\n"
			+ "Flat Perc Flag : " + txnObj.getFeeFlatPercFlag() + "\n"
			+ "Fee Type : " + txnObj.getFeeType() + "\n"
			+ "Total Fee : " + txnObj.getTotalFee() + "\n"
			+ "Is Fee Define : " + txnObj.isFeeDefine() + "\n"
			+ "IsGroupFeeApplicable : " + txnObj.getIsGroupFeeApplicable() + "\n"
			+ "CustFeeApplicable : " + txnObj.getIsCustFeeApplicable() + "\n"
			+ "Is Optional Fee Define : " + txnObj.getIsOptionalFeeApplicable()  + "\n"
			+ "isMerchantFeeApplicable : " + txnObj.getIsMerchantFeeApplicable() + "\n"
			+ "merchFeeFlatPercFlag : " + txnObj.getMerchFeeFlatPercFlag() + "\n"
			+ "Merchant Fee : " + txnObj.getMerchantTxnFee()  + "\n"
			+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}

public TransactionDataObj getGroupFeeBreakUpBigDecimal(TransactionDataObj txnObj) {
	
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query 				= new StringBuffer();
	ArrayList result 				= new ArrayList();	
	
	txnObj.setFeeDefine(false);
	
	//double amount		= Double.parseDouble(txnObj.getTransactionAmount());
	//double roundAmount	= Math.ceil(amount);	
	
	BigDecimal amountBD = new BigDecimal(txnObj.getTransactionAmount()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

	if(txnObj.isFixFeeDefine())
	{
		Logger.log("getGroupFeeBreakUp Fixed Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
		
		txnObj.setFeeDefine(true);

		//groupTxnFee   			= Float.parseFloat(txnObj.getFixGroupTxnFee());
		groupTxnFeeBD   			= new BigDecimal(txnObj.getFixGroupTxnFee());
		isGroupFeeApplicable		= txnObj.getFixIsGroupFeeApplicable();
		//custTxnFee				= Float.parseFloat(txnObj.getFixCustTxnFee());
		custTxnFeeBD				= new BigDecimal(txnObj.getFixCustTxnFee());
		isCustFeeApplicable			= txnObj.getFixIsCustFeeApplicable();
		flatPercFlag				= txnObj.getFixFlatPercFlag();
		feeType						= txnObj.getFixFeeType();
	}
	else
	{
		query.append(" SELECT							");  
		query.append("		groupTxnFee,   				");
		query.append("		isGroupFeeApplicable,		");
		query.append("		custTxnFee,   				");
		query.append("		isCustFeeApplicable,		");
		query.append("		flatPercFlag,				");
		query.append("		feeType						");
		query.append(" FROM 							"); 
		query.append(" 		GroupFeeBreakUp				"); 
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
		
		if(null != txnObj.getReceiveModeCode() && !"".equals(txnObj.getReceiveModeCode()))
		{
			query.append(" AND	receiveModeCode		= ?		");
		}
		query.append(" AND	isActive			= 'Y'	");	
		
		if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
		{
			params.add(""+amountBD);
			paramTypes.add(0);	
		}
		else
		{
			params.add(""+amountBD);
			//params.add(roundAmount);
			paramTypes.add(0);	
		}
	
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		
		if(null != txnObj.getReceiveModeCode() && !"".equals(txnObj.getReceiveModeCode()))
		{
			params.add(txnObj.getReceiveModeCode());
			paramTypes.add(0);
		}

		try
		{			
			Logger.log("getGroupFeeBreakUp GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupFeeBreakUp GroupFeeBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("getGroupFeeBreakUp Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + amountBD + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			txnObj.setFeeDefine(true);

			//groupTxnFee   			= Float.parseFloat(temp[0]);
			groupTxnFeeBD   			= new BigDecimal(temp[0]).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			isGroupFeeApplicable		= temp[1];
			//custTxnFee				= Float.parseFloat(temp[2]);
			custTxnFeeBD				= new BigDecimal(temp[2]).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			isCustFeeApplicable			= temp[3];
			flatPercFlag				= temp[4];
			feeType						= temp[5];
			
			// merchant fee if applicable
			if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				query 		= new StringBuffer();
				result 		= new ArrayList();
				
				query.append(" SELECT								");  		
				query.append("		merchantTxnFee,					"); 
				query.append("		isMerchantFeeApplicable,		"); 
				query.append("		merchFeeFlatPercFlag			"); 
				query.append(" FROM 								"); 
				query.append(" 		GroupMerchantChargesBreakUp		"); 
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
				query.append(" AND	userId				= ?		");
				//query.append(" AND	loginId				= ?		");
				query.append(" AND	isActive			= 'Y'	");

				params.add(""+amountBD);
				paramTypes.add(0);	
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvRoleId());
				paramTypes.add(0);
				params.add(txnObj.getRecvUserId());
				paramTypes.add(0);
				//params.add(txnObj.getRecvLoginId());
				//paramTypes.add(0);

				try
				{			
					Logger.log("getGroupFeeBreakUp Merchant GroupMerchantChargesBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp,java", "FeeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
					result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupFeeBreakUp Merchant GroupMerchantChargesBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}
				finally
				{
					params     	= null;
					paramTypes 	= null;
					query 		= null;
				}

				if(result != null && result.size() > 0)
				{
					temp	= (String [])result.get(0);

					//merchantTxnFee			= Float.parseFloat(temp[0]);
					merchantTxnFeeBD			= new BigDecimal(temp[0]).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
					isMerchantFeeApplicable	= temp[1];	
					merchFeeFlatPercFlag	= temp[2];	
				}
			}
		}
	}

	return txnObj;
	}

public TransactionDataObj getGroupFeeTaxBreakUpBigDecimal(TransactionDataObj txnObj) {
	
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query 				= new StringBuffer();
	ArrayList result 				= new ArrayList();	
	
	//double feeamount		= Double.parseDouble(txnObj.getTotalFee());
	//double roundFeeAmount	= Math.ceil(feeamount);	
	
	BigDecimal feeamountBD = new BigDecimal(txnObj.getTotalFee()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

	
	
	query.append(" SELECT							");		
	query.append("		roleId,						"); //0   
	query.append("		rangeFrom,					");       
	query.append("		rangeTo,					");       
	query.append("		compoundType,				");       
	query.append("		defaultFeeTaxFlat,			");       
	query.append("		feeTax,						"); //5   
	query.append("		feeTaxFlatPercFlag,			");       
	query.append("		eduCessTax,					");       
	query.append("		eduCessFlatPercFlag,		");       
	query.append("		highEduCessTax,				");       
	query.append("		highEduCessFlatPercFlag,	"); //10  
	query.append("		maxFeeTaxAllowed,			"); //11  
	query.append("		maxfeeTaxAllowedApplicable,	"); 
	query.append("		recvCountryCode,			");
	query.append("		groupFeeTaxId				");  
	query.append(" FROM 							"); 
	query.append(" 		GroupFeeTaxBreakUp			"); 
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
	query.append(" AND	(programCode 	IS NULL 	OR programCode = '' OR programCode = ?)	");
	query.append(" AND	(STATECODE 	IS NULL 	OR STATECODE = '' OR STATECODE = ?)	");
	query.append(" AND	roleId				= ?		");
	//query.append(" AND	receiveModeCode		= ?		");
	query.append(" AND	isActive			= 'Y'	");	
	
	query.append(" UNION							");
	
	query.append(" SELECT							");		
	query.append("		roleId,						"); //0   
	query.append("		rangeFrom,					");       
	query.append("		rangeTo,					");       
	query.append("		compoundType,				");       
	query.append("		defaultFeeTaxFlat,			");       
	query.append("		feeTax,						"); //5   
	query.append("		feeTaxFlatPercFlag,			");       
	query.append("		eduCessTax,					");       
	query.append("		eduCessFlatPercFlag,		");       
	query.append("		highEduCessTax,				");       
	query.append("		highEduCessFlatPercFlag,	"); //10  
	query.append("		maxFeeTaxAllowed,			"); //11  
	query.append("		maxfeeTaxAllowedApplicable,	"); 
	query.append("		recvCountryCode,			");   
	query.append("		groupFeeTaxId				");  
	query.append(" FROM 							"); 
	query.append(" 		GroupFeeTaxBreakUp			"); 
	query.append(" WHERE 							"); 
	query.append("			?						");
	query.append(" BETWEEN rangeFrom AND rangeTo	");
	query.append(" AND	groupId				= ?		"); 
	query.append(" AND	recordStatus		= 'A'	");
	query.append(" AND	sendCountryCode		= ?		");
	query.append(" AND	sendCurrencyCode	= ?		");
	query.append(" AND (recvCountryCode 	IS NULL 	OR recvCountryCode = '')	");
	query.append(" AND (recvCurrencyCode	IS NULL		OR recvCurrencyCode	= '')	");
	query.append(" AND	sendModeCode		= ?		");
	query.append(" AND	(programCode 	IS NULL 	OR programCode = '' OR programCode = ?)	");
	query.append(" AND	(STATECODE 	IS NULL 	OR STATECODE = '' OR STATECODE = ?)	");
	query.append(" AND	roleId				= ?		");
	//query.append(" AND	receiveModeCode		= ?		");
	query.append(" AND	isActive			= 'Y'	");			
	query.append(" ORDER BY recvCountryCode DESC		");
	
	if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
	{
		params.add(""+feeamountBD);
		paramTypes.add(0);	
	}
	else
	{
		params.add(""+feeamountBD);
		paramTypes.add(0);	
	}
	
	params.add(txnObj.getSendGroupId());
	paramTypes.add(0);
	params.add(txnObj.getSendCountryCode());
	paramTypes.add(0);
	params.add(txnObj.getSendCurrencyCode());
	paramTypes.add(0);
	params.add(txnObj.getRecvCountryCode());
	paramTypes.add(0);
	params.add(txnObj.getRecvCurrencyCode());
	paramTypes.add(0);
	params.add(txnObj.getSendModeCode());
	paramTypes.add(0);
	params.add(txnObj.getProgramCode());
	paramTypes.add(0);
	params.add(txnObj.getAgencyBranchState());
	paramTypes.add(0);
	params.add(txnObj.getSendRoleId());
	paramTypes.add(0);
	//params.add(txnObj.getReceiveModeCode());
	//paramTypes.add(0);
	
	if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
	{
		params.add(""+feeamountBD);
		paramTypes.add(0);	
	}
	else
	{
		params.add(""+feeamountBD);
		paramTypes.add(0);	
	}
	
	params.add(txnObj.getSendGroupId());
	paramTypes.add(0);
	params.add(txnObj.getSendCountryCode());
	paramTypes.add(0);
	params.add(txnObj.getSendCurrencyCode());
	paramTypes.add(0);		
	params.add(txnObj.getSendModeCode());
	paramTypes.add(0);
	params.add(txnObj.getProgramCode());
	paramTypes.add(0);
	params.add(txnObj.getAgencyBranchState());
	paramTypes.add(0);
	params.add(txnObj.getSendRoleId());
	paramTypes.add(0);
	//params.add(txnObj.getReceiveModeCode());
	//paramTypes.add(0);

	try
	{			
		Logger.log("getGroupFeeTaxBreakUp GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
		result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
	}
	catch(Throwable t)
	{
		Logger.log("Error in getGroupFeeBreakUp GroupFeeBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
	}
	finally
	{
		params     = null;
		paramTypes = null;
		query      = null;
	}

	String groupFeeTaxId = "";
	
	if(result != null && result.size() > 0)
	{
		Logger.log("getGroupFeeTaxBreakUp Fee TAX define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
		
		String [] temp	= (String [])result.get(0);
		//txnObj.setFeeDefine(true);
		
		lowerLimt				= temp[1] == null ? "" :	temp[1];
		compoundType			= temp[3] == null ? "" :	temp[3];
		defaultFeeTaxFlat		= temp[4] == null ? "" :	temp[4];
		feeTax					= temp[5] == null ? "" :	temp[5];
		feeTaxFlatPercFlag		= temp[6] == null ? "" :	temp[6];
		eduCessTax				= temp[7] == null ? "" :	temp[7];
		eduCessFlatPercFlag		= temp[8] == null ? "" :	temp[8];
		highEduCessTax			= temp[9] == null ? "" :	temp[9];
		highEduCessFlatPercFlag	= temp[10] == null ? "" :	temp[10];
		maxFeeTaxAllowed		= temp[11] == null ? "" :	temp[11];
		maxFeeTaxAllowedApplicable = temp[12] == null ? "" : temp[12];
		groupFeeTaxId 			= temp[14] == null ? "" : temp[14];
		
		/*
		defaultFeeTaxFlatD	= Double.parseDouble(defaultFeeTaxFlat);
		feeTaxD				= Double.parseDouble(feeTax);
		eduCessD			= Double.parseDouble(eduCessTax);
		higherEduCessD		= Double.parseDouble(highEduCessTax);			
		lowerLimtD			= Double.parseDouble(lowerLimt);
		*/
		defaultFeeTaxFlatBD	= new BigDecimal(defaultFeeTaxFlat).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		feeTaxBD			= new BigDecimal(feeTax).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		eduCessBD			= new BigDecimal(eduCessTax).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		higherEduCessBD		= new BigDecimal(highEduCessTax).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());			
		lowerLimtBD			= new BigDecimal(lowerLimt).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		
		if("ALN".equals(txnObj.getSendGroupId()))
		{
			//select query to fetch data from GroupFeeTaxAddOnDtls table
			
			String applicableOn = getFeeTaxAddOnDetails(groupFeeTaxId, txnObj.getSendGroupId());
			txnObj.setFeeTaxApplicableOn(applicableOn);
			txnObj.setFeeTaxFlat("" + feeTaxD);
			Logger.log("applicableOn " + applicableOn + " :: feeamountBD :"+feeamountBD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			
			if("SERVICE_CHARGE".equals(applicableOn)) //SERVICE_CHARGE
				feeamountBD		= new BigDecimal(txnObj.getGroupTxnFee()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			else if("ADDITIONAL_SERVICE_CHARGE".equals(applicableOn))
				feeamountBD		= new BigDecimal(txnObj.getCustTxnFee()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			else
				feeamountBD		= new BigDecimal(txnObj.getTotalFee()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			
			Logger.log("txnObj.getTransactionAmount() : "+txnObj.getTransactionAmount()+" :: feeamountBD : "+feeamountBD+" :: maxFeeTaxAllowedApplicable : "+maxFeeTaxAllowedApplicable +" compoundType :"+compoundType, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
			
			if(txnObj.getFeeFlatPercFlag().equals("P") && ("SERVICE_CHARGE".equals(applicableOn) || "ADDITIONAL_SERVICE_CHARGE".equals(applicableOn)))
			{
				//feeamount = Double.parseDouble(txnObj.getTransactionAmount()) * feeamount * 0.01;
				feeamountBD = new BigDecimal(txnObj.getTransactionAmount()).multiply(feeamountBD).multiply(new BigDecimal("0.01")).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			}	
			
			Logger.log("final feeamount " + feeamountBD + " txnObj.getCustTxnFee() : "+txnObj.getCustTxnFee()+" txnObj.getGroupTxnFee() :"+txnObj.getGroupTxnFee()+ " feeTaxFlatPercFlag :"+feeTaxFlatPercFlag+" feeTaxD :"+feeTaxD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
		}	
		
		
		if(feeTaxFlatPercFlag.equals("P"))
		{
			if(feeTaxBD.compareTo(BigDecimal.ZERO) > 0)
			{
				//txnObj.setFeeTaxPercentage(""+(feeTaxD * 100));
				txnObj.setFeeTaxPercentage(""+(feeTaxBD.multiply(new BigDecimal("100"))).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption()));
			}
		}
		

		Logger.log("before feeTaxBD : "+feeTaxBD +" feeamountBD :"+feeamountBD+" feeTaxFlatPercFlag :"+feeTaxFlatPercFlag, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
		
		
		if("ALN".equals(txnObj.getSendGroupId()))
		{
			if(feeTaxFlatPercFlag.equals("P"))
			{
				//feeTaxAmtD = feeamount * feeTaxD;
				feeTaxAmtBD = feeamountBD.multiply(feeTaxBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			}
			else if(feeTaxFlatPercFlag.equals("F"))
			{
				//feeTaxAmtD	= feeTaxD;
				feeTaxAmtBD	= feeTaxBD;
			}
			
			Logger.log("inside feeTaxAmtBD : "+feeTaxAmtBD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
			
		}
		else
		{
			
			Logger.log("maxFeeTaxAllowedApplicable : "+maxFeeTaxAllowedApplicable +" compoundType :"+compoundType, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
			
			if(maxFeeTaxAllowedApplicable.equals("Y"))
				//maxFeeTaxAllowedD = Double.parseDouble(maxFeeTaxAllowed);//6000
				maxFeeTaxAllowedBD = new BigDecimal(maxFeeTaxAllowed).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());//6000

			if(feeTaxFlatPercFlag.equals("P") && compoundType.equals("OR"))
			{
				/*payAmtMinusLowerLimitD	= feeamount;
				computedFeeTaxD		= feeTaxD * payAmtMinusLowerLimitD;
				feeTaxAmtD				= defaultFeeTaxFlatD > computedFeeTaxD ? defaultFeeTaxFlatD : computedFeeTaxD;
				 */
				payAmtMinusLowerLimitBD	= feeamountBD;
				computedFeeTaxBD		= feeTaxBD.multiply(payAmtMinusLowerLimitBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
				feeTaxAmtBD				= (defaultFeeTaxFlatBD.compareTo(computedFeeTaxBD) ==1) ? defaultFeeTaxFlatBD : computedFeeTaxBD;

			}
			else if(feeTaxFlatPercFlag.equals("P") && compoundType.equals("AND"))
			{
				/*payAmtMinusLowerLimitD	= feeamount - (lowerLimtD - 1);
				computedFeeTaxD		= feeTaxD * payAmtMinusLowerLimitD;
				feeTaxAmtD				= defaultFeeTaxFlatD + computedFeeTaxD;*/
				
				payAmtMinusLowerLimitBD		= feeamountBD.subtract(lowerLimtBD.subtract(new BigDecimal("1.00"))).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
				computedFeeTaxBD			= feeTaxBD.multiply(payAmtMinusLowerLimitBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
				feeTaxAmtBD					= defaultFeeTaxFlatBD.add(computedFeeTaxBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			}
			else if(feeTaxFlatPercFlag.equals("F") && compoundType.equals("OR"))
			{
				//payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
				/*computedFeeTaxD		= feeTaxD;
				feeTaxAmtD				= defaultFeeTaxFlatD > computedFeeTaxD ? defaultFeeTaxFlatD : computedFeeTaxD;
				 */
				computedFeeTaxBD		= feeTaxBD;
				feeTaxAmtBD				= (defaultFeeTaxFlatBD.compareTo(computedFeeTaxBD) ==1) ? defaultFeeTaxFlatBD : computedFeeTaxBD;

			}
			else if(feeTaxFlatPercFlag.equals("F") && compoundType.equals("AND"))
			{
				//payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
				
				computedFeeTaxBD	= feeTaxBD;
				feeTaxAmtBD			= defaultFeeTaxFlatBD.add(computedFeeTaxBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			}
		}
		
		Logger.log("feeTaxAmtBD : "+feeTaxAmtBD+" :: feeTaxAmtBD : "+feeTaxAmtBD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
		
		DecimalFormat df ;			
		if("ALN".equals(txnObj.getSendGroupId()))
		{
			df = new DecimalFormat("0.0000");				
		}else {
			df = new DecimalFormat("0.00");				
		}

		if(maxFeeTaxAllowedApplicable.equals("Y"))
			//feeTaxAmtD = feeTaxAmtD > maxFeeTaxAllowedD ? maxFeeTaxAllowedD : feeTaxAmtD;
			feeTaxAmtBD	= (feeTaxAmtBD.compareTo(maxFeeTaxAllowedBD) ==1) ? maxFeeTaxAllowedBD : feeTaxAmtBD;


		//feeTaxAmt	= df.format(feeTaxAmtD);
		//feeTaxAmtD	= Double.parseDouble(feeTaxAmt);
		
		feeTaxAmt	= ""+feeTaxAmtBD;
		feeTaxAmtBD	= new BigDecimal(feeTaxAmt).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

		if(eduCessFlatPercFlag.equals("P"))
			//eduCessAmtD = eduCessD * feeTaxAmtD;
			eduCessAmtBD = eduCessBD.multiply(feeTaxAmtBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		else if(eduCessFlatPercFlag.equals("F"))
			//eduCessAmtD = eduCessD;
			eduCessAmtBD = eduCessBD;

		//eduCessTaxAmt = df.format(eduCessAmtD);
		//eduCessAmtD = Double.parseDouble(eduCessTaxAmt);
		
		eduCessTaxAmt = ""+eduCessAmtBD;
		eduCessAmtBD = new BigDecimal(eduCessTaxAmt).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

		if(highEduCessFlatPercFlag.equals("P"))
			//higherEduCessAmtD = higherEduCessD * feeTaxAmtD;
			higherEduCessAmtBD = higherEduCessBD.multiply(feeTaxAmtBD);
		else if(highEduCessFlatPercFlag.equals("F"))
			//higherEduCessAmtD = higherEduCessD;
			higherEduCessAmtBD = higherEduCessBD;

		//highEduCessTaxAmt = df.format(higherEduCessAmtD);
		//higherEduCessAmtD = Double.parseDouble(highEduCessTaxAmt);
		
		highEduCessTaxAmt 	= ""+higherEduCessAmtBD;
		higherEduCessAmtBD = new BigDecimal(highEduCessTaxAmt).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		
		Logger.log("eduCessAmtBD : "+eduCessAmtBD+" :: higherEduCessAmtBD : "+higherEduCessAmtBD, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());

		//totalEduCess = "" + Math.round(eduCessAmtD + higherEduCessAmtD);
		
		totalEduCess = "" + (eduCessAmtBD.add(higherEduCessAmtBD)).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		
		txnObj.setEduCessfeeTax(""+eduCessAmtBD);
		txnObj.setEduCessfeeTaxPercentage(eduCessFlatPercFlag);
		
		txnObj.setHiEduCessfeeTax(""+higherEduCessAmtBD);
		txnObj.setHiEduCessfeeTaxPercentage(highEduCessFlatPercFlag);
		
		Logger.log("feeTaxAmtBD : "+feeTaxAmtBD +" totalEduCess :"+totalEduCess, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());	
		
		//strFeeiceTax = Double.toString((Double.parseDouble("" + Math.round(feeTaxAmtD)) + Double.parseDouble("" + totalEduCess)));
		
		//strFeeTax = Double.toString((Double.parseDouble("" + feeTaxAmtD) + Double.parseDouble("" + totalEduCess)));
		strFeeTax = ""+ (feeTaxAmtBD.add(new BigDecimal(totalEduCess))).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		
		txnObj.setFeeTax(strFeeTax);
		
		Logger.log("getGroupFeeTaxBreakUp two Fee TAX define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "] txnObj.getFeeTax() : " + txnObj.getFeeTax()+" txnObj.getFeeTaxPercentage() : " + txnObj.getFeeTaxPercentage(), "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());			
	}		

	return txnObj;
	}
}
