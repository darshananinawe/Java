/*
 * @(#)GroupCurrencyRate.java	24-April-2012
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
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.PromoApplicableDataObj;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupPurposeController;
import com.api.remitGuru.web.controller.RGUserController;

/**
*  Class Name:			GroupCurrencyRate

*  Class Description:	This class use to manage GroupCurrencyRate details.

*  Methods List:         
 
    public int addGroupCurrencyRate(ArrayList groupCurrencyRateInfo);
	
	public ArrayList getCheckerGroupCurrencyRate(ArrayList currencyData);
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCurrencyRate(ArrayList currencyData);
	
	public int modifyGroupCurrencyRateMaker(ArrayList grpCtryCurrencyInfo);
	
	public TransactionDataObj computeCurrencyRate(TransactionDataObj txnObj);
	
	public TransactionDataObj getGroupConversionRate(TransactionDataObj txnObj);
	
	public ArrayList getGroupConversionRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String sendAmount, String sendRoleId);
	
	public ArrayList getBulkCurrencyRate(String groupId);
	
	public int groupCurrencyBulkModifyMaker(ArrayList bulkData);

	public ArrayList getExchangeRateData(String groupId,String userId,String loginId,String roleId);

	public int exchangeRateStatusUpdate(String groupId,String userId,String loginId,ArrayList ExchangeRateInfo);

	public ArrayList getExchangeRateDataForReport(ArrayList exchangeRateInfoList);

	public ArrayList<String []> getExchangeRate(String groupId,String sendModeCode,String programCode)

	public ArrayList getExchangeRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String minMax, String sendRoleId);
	
	public ArrayList getCurrencyRateSlabDetails(ArrayList inputData);
	
	public ArrayList getGroupActiveSlabDetails(String groupId);

	public int addExchangeRate(ArrayList exRateList);

	public ArrayList getLatestExRateList(ArrayList exRateList);
	
	public ArrayList checkExchangeRateExists(String groupId, String userId);
	
	public int insertExhRateDetails(ArrayList exchangeRateDetailsList);

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupCurrencyRateAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Avenues
*/


public class GroupCurrencyRate implements Serializable{
	
	// CRERR1001 = "Currency Rate Not Define."
	private String currRateErrCode = "";  //Currency Rate Error Code starts from 1001 eg : CRERR1001
	private String currRateErrMsg = "";
	private HashMap currRateErrParam = new HashMap();

	/**
	 * Stores amount user wishes to transact
	 */
	
	//bigDecimal
	BigDecimal netTransactionAmtBD 	= new BigDecimal("0.0")	;
	BigDecimal totalSpreadBD 		= new BigDecimal("0.0")	;
	BigDecimal groupTxnSpreadBD 	= new BigDecimal("0.0")	;
	BigDecimal netConversionRateBD 	= new BigDecimal("0.0")	;
	BigDecimal destinationAmtBD 	= new BigDecimal("0.0")	;
	BigDecimal conversionRateBD		= new BigDecimal("0.0")	;
	BigDecimal rgTxnSpreadBD 		= new BigDecimal("0.0")	;
	BigDecimal groupConvSpreadBD 	= new BigDecimal("0.0")	;
	BigDecimal rgConvSpreadBD 		= new BigDecimal("0.0")	;
	BigDecimal totalConvSpreadBD 	= new BigDecimal("0.0")	;
	BigDecimal txnSpread1BD 		= new BigDecimal("0.0")	;
	BigDecimal txnSpread2BD 		= new BigDecimal("0.0")	;
	BigDecimal merchTxnSpreadBD 	= new BigDecimal("0.0")	;
	
	double netTransactionAmt			= 0.0;
	double netConversionRate			= 0.0;
	double destinationAmt				= 0.0;

	double conversionRate				= 0.0;		
	double groupTxnSpread				= 0.0;
	String isGroupSpreadApplicable		= null;
	double rgTxnSpread					= 0.0;
	String isRGSpreadApplicable			= null;	
	double totalSpread					= 0.0;
	String flatPercFlag					= null;
	double groupConvSpread				= 0.0;	
	String isGroupConvSpreadApplicable	= null;
	double rgConvSpread					= 0.0;
	String isRGConvSpreadApplicable		= null;
	double totalConvSpread				= 0.0;
	
	double txnSpread1					= 0.0;
	double txnSpread2					= 0.0;

	double merchTxnSpread				= 0.0;	
	String isMearchSpreadApplicable		= "N";

	String outwardFlag					= "N";
	
	String rangeType = null;
	String minRangeType = "0";
	String maxRangeType = "0";
	
	String rateCode = "";
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	/**
	 *	Default no parameter constructor
	 */

	public GroupCurrencyRate(){

		repository = new SQLRepository();
	}
	
	public int addGroupCurrencyRate(ArrayList groupCurrencyRateInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupCurrencyRateInfo.get(1));
		
		try
		{
			RGSequence rgSeq = new RGSequence();
			String currRateId = rgSeq.getNextCurrRateId((String)groupCurrencyRateInfo.get(1));
			rgSeq = null;

			insQry.append(" INSERT INTO GroupCurrencyRate (				            ");
			insQry.append("		currRateId,									        ");	   
			insQry.append("		groupId,								            ");	    
			insQry.append("		recordStatus,									    ");	    
			insQry.append("		sendCountryCode,								    ");	    
			insQry.append("		sendCurrencyCode,							        ");	    
			insQry.append("		recvCountryCode,							        ");	    
			insQry.append("		recvCurrencyCode,							        ");	    
			insQry.append("		sendModeCode,									    ");	    
			insQry.append("		programCode,									    ");	    
			insQry.append("		roleId,									            ");	    
			insQry.append("		rangeFrom,					                        ");     
			insQry.append("		rangeTo,						                    ");	   
			insQry.append("		conversionRate,				                        ");	   
			insQry.append("		groupTxnSpread,										");	   
			insQry.append("		isGroupSpreadApplicable,							");	   
			insQry.append("		rgTxnSpread,										");	   
			insQry.append("		isRGSpreadApplicable,								");	   
			insQry.append("		totalspread,										");	  
			insQry.append("		flatPercFlag,										");	   
			insQry.append("		groupConvSpread,									");	   
			insQry.append("		isGroupConvSpreadApplicable,						");	   
			insQry.append("		rgConvSpread,										");	   
			insQry.append("		isRGConvSpreadApplicable,							");	   
			insQry.append("		totalConvSpread,									");	   
			insQry.append("		isActive,											");	
			insQry.append("		updatedBy,											");	   
			insQry.append("		updatedUlId,										");	
			insQry.append("		updatedDate,										");
			insQry.append("		outwardFlag,										");
			insQry.append("		txnSpread1,											");
			insQry.append("		txnSpread2 )										");
			insQry.append("	     VALUES ( ?, ?, 'U' , ?, ?,	?, ?, ?, ?,	?,			");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " + currentdatetime + ",?,?,?)");

			params.add(currRateId);
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(1));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(2));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(3));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(6));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(7));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(4));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(5));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(9));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(11));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(12));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(13));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(14));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(15));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(16));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(17));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(18));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(19));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(20));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(21));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(22));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(23));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(24));
			paramTypes.add(0);
			params.add("Y");
			paramTypes.add(0);
			//params.add((String)groupCurrencyRateInfo.get(0));
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(25));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(26));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(27));
			paramTypes.add(0);

			
			//Logger.log("addGroupCurrencyRate()   insQry : " + insQry + "  \n params :"  + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.CRITICAL);

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupCurrencyRateInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupCurrencyRate()", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)groupCurrencyRateInfo.get(1));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupCurrencyRate()", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)groupCurrencyRateInfo.get(1));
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
	
	
	
	public ArrayList getCheckerGroupCurrencyRate(ArrayList currencyData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.currRateId,						");
		query.append("       a.groupId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");
		query.append("       a.sendModeCode,					");
		query.append("       a.programCode,					    ");
		query.append("       a.roleId,							");
		query.append("       a.rangeFrom,						");
		query.append("       a.rangeTo,							");
		query.append("       a.conversionRate,					");
		query.append("       a.groupTxnSpread,					");
		query.append("       a.isGroupSpreadApplicable,			");
		query.append("       a.rgTxnSpread,						");
		query.append("       a.isRGSpreadApplicable,			");
		query.append("       a.totalspread,						");
		query.append("       a.flatPercFlag,					");
		query.append("       a.groupConvSpread,					");
		query.append("       a.isGroupConvSpreadApplicable,		");
		query.append("       a.rgConvSpread,					");
		query.append("       a.isRGConvSpreadApplicable,		");
		query.append("       a.totalConvSpread,					");	
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("       a.isActive	,						");
		query.append("       a.outwardFlag,						");
		query.append("       a.txnSpread1,						");
		query.append("       a.txnSpread2						");
		query.append(" FROM 									");
		query.append(" 		GroupCurrencyRate a,				");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		//query.append(" AND	a.recordStatus		= 'U'		");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.sendModeCode		= ?				");
		query.append(" AND	a.programCode		= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		
		params.add(currencyData.get(0));
		paramTypes.add(0);
		params.add(currencyData.get(1));
		paramTypes.add(0);
		params.add(currencyData.get(2));
		paramTypes.add(0);
		params.add(currencyData.get(3));
		paramTypes.add(0);
		params.add(currencyData.get(4));
		paramTypes.add(0);
		params.add(currencyData.get(5));
		paramTypes.add(0);
		params.add(currencyData.get(6));
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "RGGroupFee.java", "GroupFee", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)currencyData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "RGGroupFee.java", "GroupFee", t, Logger.CRITICAL, (String)currencyData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		int insertResult		                     = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)grpCtryCurrencyInfo.get(1));

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+4)
			{
				//Logger.log("X : "+ x + " -     " + (String)grpCtryCurrencyInfo.get(x+1), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupCurrencyRate 		");
					delQry.append("	WHERE 								");
					delQry.append("		currRateId				= ?		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, (String)grpCtryCurrencyInfo.get(1));
				}
				else
				{
					if(((String)grpCtryCurrencyInfo.get(x+3)).equals("A"))
					{
						delQry		= new StringBuffer();
						
						delQry.append(" DELETE FROM  GroupCurrencyRate 		");
						delQry.append("	WHERE 								");
						delQry.append("		currRateId			= (SELECT currRateId FROM GroupCurrencyRate WHERE currRateId = ? AND recordStatus = 'U') ");
						delQry.append("	AND	recordStatus		= 'A'		");

						quries.add(delQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add((String)grpCtryCurrencyInfo.get(x+1));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);

						updQry		= new StringBuffer();

						updQry.append(" UPDATE  GroupCurrencyRate SET		");
						updQry.append("		recordStatus		= 'A',		");
						//updQry.append("		updatedBy			= ? ,		");
						//updQry.append("		updatedDate			= " + currentdatetime + ",");
						updQry.append("		authorizedBy		= ? ,		");
						updQry.append("		authorizedUlId		= ? ,		");
						updQry.append("		authorizedDate		= " + currentdatetime + "	");
						updQry.append("	WHERE 								");
						updQry.append("		currRateId				= ?		");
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
					}
					else
					{
						delQry		= new StringBuffer();
						
						delQry.append(" DELETE FROM  GroupCurrencyRate 		");
						delQry.append("	WHERE 								");
						delQry.append("		currRateId			= (SELECT currRateId FROM GroupCurrencyRate WHERE currRateId = ? AND recordStatus = 'A') ");
						delQry.append("	AND	recordStatus		= 'U'		");

						quries.add(delQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add((String)grpCtryCurrencyInfo.get(x+1));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRate", "RGgCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry          = null;
			updQry          = null;
			quries	        = null;
			params          = null;
			paramTypes      = null;
			paramsList      = null;
			paramTypesList  = null;
		}

		return insertResult;
	}
	
	public ArrayList getGroupCurrencyRate(ArrayList currencyData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.currRateId,						");
		query.append("       a.groupId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");
		query.append("       a.sendModeCode,					");
		query.append("       a.programCode,					    ");
		query.append("       a.roleId,							");
		query.append("       a.rangeFrom,						");
		query.append("       a.rangeTo,							");
		query.append("       a.conversionRate,					");
		query.append("       a.groupTxnSpread,					");
		query.append("       a.isGroupSpreadApplicable,			");
		query.append("       a.rgTxnSpread,						");
		query.append("       a.isRGSpreadApplicable,			");
		query.append("       a.totalSpread,						");
		query.append("       a.flatPercFlag,					");
		query.append("       a.groupConvSpread,					");
		query.append("       a.isGroupConvSpreadApplicable,		");
		query.append("       a.rgConvSpread,					");
		query.append("       a.isRGConvSpreadApplicable,		");
		query.append("       a.totalConvSpread,					");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("       a.isActive,						");
		query.append("       a.outwardFlag, 					");
		query.append("       a.txnSpread1,						");
		query.append("       a.txnSpread2 						");
		query.append(" FROM 									");
		query.append(" 		GroupCurrencyRate a,				");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		query.append(" AND	a.isActive			= 'Y'			");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.sendModeCode		= ?				");
		query.append(" AND	a.programCode		= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		query.append(" ORDER BY a.currRateId, a.recordStatus	");

		params.add(currencyData.get(0));
		paramTypes.add(0);
		params.add(currencyData.get(1));
		paramTypes.add(0);
		params.add(currencyData.get(2));
		paramTypes.add(0);
		params.add(currencyData.get(3));
		paramTypes.add(0);
		params.add(currencyData.get(4));
		paramTypes.add(0);
		params.add(currencyData.get(5));
		paramTypes.add(0);
		params.add(currencyData.get(6));
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)currencyData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)currencyData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public int modifyGroupCurrencyRateMaker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();		
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer insQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+19)
			{
				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupCurrencyRate 			");
					insQry.append("			  (currRateId, 					");
					insQry.append("		      groupId,						");
					insQry.append("		      recordStatus,					");
					insQry.append("		      sendCountryCode,				");
					insQry.append("		      sendCurrencyCode,				");
					insQry.append("		      recvCountryCode,				");
					insQry.append("		      recvCurrencyCode,				");
					insQry.append("		      sendModeCode,					");
					insQry.append("		      programCode,					");
					insQry.append("		      roleId,						");
					insQry.append("		      rangeFrom,					");
					insQry.append("		      rangeTo,						");
					insQry.append("		      conversionRate,				");
					insQry.append("		      groupTxnSpread,				");
					insQry.append("		      isGroupSpreadApplicable,		");
					insQry.append("		      rgTxnSpread,					");
					insQry.append("		      isRGSpreadApplicable,			");
					insQry.append("		      totalspread,					");
					insQry.append("		      flatPercFlag,					");
					insQry.append("		      groupConvSpread,				");
					insQry.append("		      isGroupConvSpreadApplicable,	");
					insQry.append("		      rgConvSpread,					");
					insQry.append("		      isRGConvSpreadApplicable,		");
					insQry.append("		      totalConvSpread,				");
					insQry.append("		      isActive,						");
					insQry.append("		      updatedBy,					");
					insQry.append("		      updatedUlId,					");
					insQry.append("		      updatedDate,					");
					insQry.append("		      authorizedBy,					");
					insQry.append("		      authorizedUlId,				");
					insQry.append("		      authorizedDate,				");
					insQry.append("		      outwardFlag)					");
					insQry.append("		      (								");
					insQry.append("		SELECT 								");
					insQry.append("			  currRateId, 					");
					insQry.append("		      groupId,						");
					insQry.append("		      'U',							");
					insQry.append("		      sendCountryCode,				");
					insQry.append("		      sendCurrencyCode,				");
					insQry.append("		      recvCountryCode,				");
					insQry.append("		      recvCurrencyCode,				");
					insQry.append("		      sendModeCode,					");
					insQry.append("		      programCode,					");
					insQry.append("		      roleId,						");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      " + currentdatetime + ",					");
					insQry.append("		      authorizedBy,					");
					insQry.append("		      authorizedUlId,				");
					insQry.append("		      authorizedDate,				");
					insQry.append("		      ?								");
					insQry.append("		FROM								");
					insQry.append("			  GroupCurrencyRate				");
					insQry.append("		WHERE								");		
			        insQry.append("		currRateId				= ?	)		");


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
					params.add((String)grpCtryCurrencyInfo.get(x+11));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+12));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+16));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+17));
					paramTypes.add(0);
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupCurrency : "+ insQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupCurrencyRate SET					");
					updQry.append("		rangeFrom				= ? ,				");
					updQry.append("		rangeTo					= ? ,				");
					updQry.append("		conversionRate			= ? ,				");
					updQry.append("		groupTxnSpread			= ? ,				");
					updQry.append("		isGroupSpreadApplicable	= ? ,				");
					updQry.append("		rgTxnSpread				= ? ,				");
					updQry.append("		isRGSpreadApplicable	= ? ,				");
					updQry.append("		totalspread				= ? ,				");
					updQry.append("		flatPercFlag			= ? ,				");
					updQry.append("		groupConvSpread			= ? ,				");
					updQry.append("		isGroupConvSpreadApplicable	= ? ,			");
					updQry.append("		rgConvSpread			= ? ,				");
					updQry.append("		isRGConvSpreadApplicable= ? ,				");
					updQry.append("		totalConvSpread			= ? ,				");
					updQry.append("		isActive				= ? ,				");
					updQry.append("		outwardFlag				= ?	,				");	
					updQry.append("		updatedBy				= ? ,				");
					updQry.append("		updatedUlId				= ? ,				");
					updQry.append("		updatedDate				= " + currentdatetime + "			");	
					updQry.append("	WHERE 											");
					updQry.append("		currRateId				= ?					");
					updQry.append("	AND	recordStatus			= 'U'				");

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
					params.add((String)grpCtryCurrencyInfo.get(x+11));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+12));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+16));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+17));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+18));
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

					//Logger.log("modifyGroupCurrency : "+ updQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCurrency", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCurrency", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	
	@SuppressWarnings("unchecked")
	public Map<String, String> getPurpose(String groupId, String searchItem) {
		Map<String, String> purposeMap = new HashMap<>();
		try {
			// Get transaction purpose list
			GroupPurposeController purposeCntrl = new GroupPurposeController();
			ArrayList<String> purposeReq = new ArrayList<>();
			purposeReq.add(groupId);
			purposeReq.add(searchItem == null ? "" : searchItem);

			ArrayList<String[]> result = purposeCntrl.getPurposeListForGroup(purposeReq);
			if (result != null && !result.isEmpty()) {
				for (String[] purpose : result) {
					purposeMap.put(purpose[0], purpose[2]);
				}
			}
		} catch (Throwable t) {
			Logger.log("Exception in getPurpose ","GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		return purposeMap;
	}
	
	public ArrayList getGroupPurposeDetails(String groupId, String purposeId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 purposeCode,						");
		query.append("       purpose							");
		query.append(" FROM 									");
		query.append(" 		GroupPurpose						");
		query.append(" WHERE 									");
		query.append("  	isActive	= 'Y'					");
		query.append(" AND	groupId		= ?						");
		query.append(" AND	purposeId	= ?						");
		

		params.add(groupId);
		paramTypes.add(0);
		params.add(purposeId);
		paramTypes.add(0);
		

		try
		{
			//Logger.log("getGroupPurposeDetails"+query + " \n params : " +params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	public ArrayList getCurrencyCodeMaster(String groupId, String Currency)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 CurrencyCode,						");
		query.append("       Currency							");
		query.append(" FROM 									");
		query.append(" 		currencyCodeMaster					");
		query.append(" WHERE 									");
 		query.append(" 	Currency	= ?							");
		
 
		params.add(Currency);
		paramTypes.add(0);
		

		try
		{
			//Logger.log("getGroupPurposeDetails"+query + " \n params : " +params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrencyCodeMaster", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList calculateTaxCollectedAtSource(TransactionDataObj txnObj, String purposeCode,String senderType,String isItrReturnFile,String panAadharStatus, String channelId,boolean isPromoApplicable,String getSendAmount,String calculationType)
	{
		String logName = "TCS_Calculation_"+channelId;
		
		Logger.log(" Inside Tcs Method : loginId : " + txnObj.getSendLoginId() + "\n channelId : " + channelId + "\n purposeCode : " + purposeCode + "\n senderType : " + senderType +" isItrReturnFile : " + isItrReturnFile + "\n panAadharStatus : " + panAadharStatus + "\n isPromoApplicable : " + isPromoApplicable + "\n getSendAmount : " + getSendAmount + "\n calculationType : " + calculationType + "\n txnObj : " + txnObj.toString(), "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
	
		if(isItrReturnFile == null || "null".equalsIgnoreCase(isItrReturnFile) || "".equalsIgnoreCase(isItrReturnFile))
		{
			isItrReturnFile = "Y";
		}
		
		if(panAadharStatus == null || "null".equalsIgnoreCase(panAadharStatus) || "".equalsIgnoreCase(panAadharStatus))
		{
			panAadharStatus = "Not Linked";
		}
		
		Logger.log(" Inside Tcs Method : loginId : " + txnObj.getSendLoginId() + "\n fundingAmount : " + txnObj.getTransactionAmount() + "\n amtrecvINR : " + txnObj.getTransactionAmount() + "\n senderType : " + senderType + "\n txnObj.getEnteredAmount() : " + txnObj.getTransactionNetAmount() + "\n isItrReturnFile : " + isItrReturnFile + "\n panAadharStatus : " + panAadharStatus + "\n txnObj : " + txnObj.toString(), "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
		
		DecimalFormat df = new DecimalFormat("0.00");
		
		String totalChargesStr = "0", isTCSApplied="N", amountForCalculation = "", userPurpose = "";
		
		double fcTax = 0.00,taxApplicableAmount = 700000.00, taxPercent = 20.00, eduTaxPercent = 0.5,taxPercentLevelOne = 5.00,taxPercentLevelTwo = 10.00, tempAmount = 0.00, totalTax = 0.00,totalEduTax = 0.00, taxableAmount = 0.00, tcsLevelOne = 0.0, tax=0.00,loanAmtTax=0.00, RevisedAmt=0.00;
		double totalAmtWithLRS = 0.00;
		
		ArrayList TCSData = new ArrayList();
		
		if(null != txnObj.getTransactionNetAmount() && Double.valueOf(txnObj.getTransactionNetAmount()) > 0.00)
			amountForCalculation = txnObj.getTransactionNetAmount();
		else
			amountForCalculation = txnObj.getTransactionAmount();
		
		if(isPromoApplicable && "RECV".equals(calculationType))
		{
			amountForCalculation = getSendAmount;
		}
		
		Logger.log(" isPromoApplicable : " + isPromoApplicable + "\n calculationType : " + calculationType + "\n getSendAmount : " + getSendAmount + " amountForCalculation : " + amountForCalculation, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
		
		Map<String, String> purposeMap = getPurpose(txnObj.getSendGroupId(), purposeCode);
		String purposeDesc = purposeMap.get(purposeCode);

		try
		{
			amountForCalculation = df.format(Double.parseDouble(amountForCalculation));
			double amountReceived =Double.parseDouble(amountForCalculation);
			
			Logger.log(" amountForCalculation : " + amountForCalculation + "\n amountReceived : " + amountReceived + "\n purpose Id : " + purposeCode, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
			
			if(amountReceived <= 100000)
			{
				fcTax = amountReceived * 0.0018;
				
				if(fcTax < 45)
				{
					fcTax = 45;
				}
			}
			else if(amountReceived > 100000 && amountReceived <= 1000000)
			{
				fcTax = ((amountReceived - 100000) * 0.0009) + 180;
			}
			else
			{
				fcTax = ((amountReceived - 1000000) * 0.00018) + 990;
			}
			
			if(fcTax > 10800)
			{
				fcTax = 10800;
			}
			
			if("RI".equalsIgnoreCase(senderType)) //Resident Indian
			{
				ArrayList totalSendAmountRes = new ArrayList();
				ArrayList totalSendAmountResForLrs = new ArrayList();
				ArrayList totalSendAmountResForOverseas = new ArrayList();
				String txnDateRange = "", txnDateFrom = "", txnDateTo = "", txnAmount = "",calculationFlag = "";	
				
				try
				{
					txnDateRange = RGUtil.getFinancialYear();
					
					if(!"".equals(txnDateRange) && txnDateRange.indexOf("~") > -1)
					{	
						txnDateFrom = txnDateRange.split("~")[0];
						txnDateTo	= txnDateRange.split("~")[1];
					}
									
				    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
				    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
				    
				    if(!"".equals(txnDateFrom))
				    	txnDateFrom = (sdf2.format(sdf.parse(txnDateFrom)));
				    
				    if(!"".equals(txnDateTo))
				    	txnDateTo = (sdf2.format(sdf.parse(txnDateTo)));
									
					Logger.log(" getLoginId : " +txnObj.getSendUserId() + "\n txnDateRange : " + txnDateRange + " :: txnDateFrom :: " + txnDateFrom + " :: txnDateTo :: " + txnDateTo, "GroupCurrencyRate.java", logName, null, Logger.INFO,txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling getFinancialYear method : " + t, "GroupCurrencyRate.java", logName, t, Logger.CRITICAL,txnObj.getSendGroupId());
				}

				String userid = txnObj.getSendUserId();
				
				String checkDplicatePan = (EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+txnObj.getSendGroupId()) == null ? "" : EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+txnObj.getSendGroupId())).trim();
				
				if("Y".equalsIgnoreCase(checkDplicatePan))
				{
					//get duplicate pan user
					RGUserController rguser = new RGUserController();
					ArrayList userList = new ArrayList();
					
					try
					{
						userList = rguser.getDuplicatePan(txnObj.getSendGroupId(),txnObj.getSendUserId());
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getDuplicatePan method : " + t, "GroupCurrencyRate.java", logName, t, Logger.CRITICAL,txnObj.getSendGroupId());
					}
					
					if(null != userList && userList.size() > 0)
					{
						userid = "";
						
						for (int i = 0; i < userList.size(); i++)
						{
							String [] temp = (String [])userList.get(i);
							
							userid += (temp[0] == null ? "" : temp[0])+",".trim();
						}
					}
					
					if(null != userid && !"".equals(userid))
					{
						userid = userid.replaceAll(",", "','");
						
						if(userid.endsWith(",'"))
							userid = userid.substring(0, userid.length()-2);
							
						userid = "'"+userid;
						
						if(!userid.endsWith("'"))
							userid = userid+"'";
					}
				}
				
				try
				{
					totalSendAmountResForLrs = getTransactionStatusLimitDailyForLRS(txnObj.getSendGroupId(),userid,txnDateFrom,txnDateTo);
				}
				catch(Throwable t)
				{
					Logger.log(" Error while calling getTransactionStatusLimitDailyForLRS ", "GroupCurrencyRate.java", logName, t, Logger.INFO, txnObj.getSendGroupId());
				}
				
				try
				{
					totalSendAmountResForOverseas = getTransactionStatusLimitDailyForOverseas(txnObj.getSendGroupId(),userid,txnDateFrom,txnDateTo);
				}
				catch(Throwable t)
				{
					Logger.log(" Error while calling totalSendAmountResForOverseas ", "GroupCurrencyRate.java", logName, t, Logger.INFO, txnObj.getSendGroupId());
				}
				
				ArrayList getGroupPurposeRes = new ArrayList();
				try
				{
					getGroupPurposeRes = getGroupPurposeDetails(txnObj.getSendGroupId(),purposeCode);
				}
				catch(Throwable t)
				{
					Logger.log(" Error while calling getGroupPurposeDetails ", "GroupCurrencyRate.java", logName, t, Logger.INFO, txnObj.getSendGroupId());
				}
				
				if(getGroupPurposeRes != null && getGroupPurposeRes.size() > 0)
				{
					String [] temp	= (String [])getGroupPurposeRes.get(0);
					purposeCode = temp[0] == null ? "" : temp[0];
					userPurpose = temp[1] == null ? "" : temp[1];
					
				}
				Logger.log("purposeCode : " + purposeCode + "\n userPurpose : " + userPurpose, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
				
				if(purposeCode.equalsIgnoreCase("S1108") || purposeCode.equalsIgnoreCase("S0304") || purposeCode.equalsIgnoreCase("S0304MEDICAL") || purposeCode.equalsIgnoreCase("S0305") || purposeCode.equalsIgnoreCase("S1107") || purposeCode.equalsIgnoreCase("S1107LOAN") || purposeCode.equalsIgnoreCase("S1107WITHOUTLOAN") || purposeCode.equalsIgnoreCase("S0305LOAN") || purposeCode.equalsIgnoreCase("S0305WITHOUTLOAN"))
				{
					if(userPurpose.toLowerCase().contains("overseas tour packages"))
					{
						Logger.log("LRS with OverSeas Purpose If ", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
					}
					else
					{
						Logger.log("Inside LRS purpose if", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
						if(totalSendAmountResForLrs != null && totalSendAmountResForLrs.size() > 0)
						{
							String [] temp	= (String [])totalSendAmountResForLrs.get(0);
							txnAmount = temp[0] == null ? "" : temp[0];
						}
						
						Logger.log("Inside LRS purpose if \n Total utilized amount (txnAmount) : " + txnAmount, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
						
						if("N".equalsIgnoreCase(isItrReturnFile))
						{
							if("Linked".equalsIgnoreCase(panAadharStatus))
							{
								Logger.log("Inside LRS isItrReturnFile N and panAadharStatus Linked", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
								
								tax =taxPercentLevelOne;
								if(purposeCode.equalsIgnoreCase("S1107LOAN") || purposeCode.equalsIgnoreCase("S0305LOAN"))
								{
									eduTaxPercent = 0.00;
								}
								else
								{
									eduTaxPercent = 5.00;
								}
							}
							else if("Not Linked".equalsIgnoreCase(panAadharStatus))
							{
								Logger.log("Inside LRS isItrReturnFile N and panAadharStatus Not Linked", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
								
								tax =taxPercentLevelTwo;
								if(purposeCode.equalsIgnoreCase("S1107LOAN") || purposeCode.equalsIgnoreCase("S0305LOAN"))
								{
									eduTaxPercent = 0.00;
								}
								else
								{
									eduTaxPercent = 10.00;
								}
							}
						}
						if("Y".equalsIgnoreCase(isItrReturnFile))
						{
							if("Linked".equalsIgnoreCase(panAadharStatus))
							{
								Logger.log("Inside LRS isItrReturnFile Y and panAadharStatus Linked", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
								
								tax =taxPercentLevelTwo;
								if(purposeCode.equalsIgnoreCase("S1107LOAN") || purposeCode.equalsIgnoreCase("S0305LOAN"))
								{
									eduTaxPercent = 0.00;
								}
								else
								{
									eduTaxPercent = 5.00;
								}
							}
							else if("Not Linked".equalsIgnoreCase(panAadharStatus))
							{
								Logger.log("Inside LRS isItrReturnFile Y and panAadharStatus Not Linked", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
								
								tax =taxPercentLevelTwo;
								if(purposeCode.equalsIgnoreCase("S1107LOAN") || purposeCode.equalsIgnoreCase("S0305LOAN"))
								{
									eduTaxPercent = 0.00;
								}
								else
								{
									eduTaxPercent = 10.00;
								}
							}
						}
						
						if(Double.parseDouble(txnAmount) <= 1000000)
						{
							double totalTcsTaxableAmt = Double.parseDouble(txnAmount) + amountReceived;
							Logger.log("If LRS privious txn amount is less than 700000 : " + txnAmount + "\n amountReceived : " + amountReceived + "\n totalTcsTaxableAmt : " + totalTcsTaxableAmt, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
							
							if(totalTcsTaxableAmt > 1000000)
							{
								amountReceived = totalTcsTaxableAmt - 1000000;
							}
							else
							{
								eduTaxPercent = 0.00;
								tax = 0.00;
								Logger.log("If TCS applicable", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
							}
						}
						else if(Double.parseDouble(txnAmount) > 1000000)
						{
							Logger.log("Inside LRS purpose else if", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
							amountReceived = amountReceived;
						}
						
						Logger.log("1132 TAX : " + tax + "\n eduTaxPercent : " + eduTaxPercent, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
						isTCSApplied="Y";
						totalTax = amountReceived*(tax/100);
						totalEduTax=amountReceived*(eduTaxPercent/100);
						TCSData.add(new BigDecimal(amountReceived+totalTax));
						TCSData.add(new BigDecimal(tax));
						TCSData.add(isTCSApplied);
						TCSData.add(new BigDecimal(totalTax));
						TCSData.add(new BigDecimal(amountReceived));
						TCSData.add(new BigDecimal(fcTax));
						TCSData.add(new BigDecimal(totalEduTax));
						
						Logger.log("1190 TCS calculated data array : " + TCSData.toString(), "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
					}
					return TCSData;
				}
				else
				{
					if(totalSendAmountResForLrs != null && totalSendAmountResForLrs.size() > 0)
					{
						String [] temp	= (String [])totalSendAmountResForLrs.get(0);
						txnAmount = temp[0] == null ? "" : temp[0];
					}
					Logger.log("1255 inside else none Overseas Tour packages txnAmount : " + txnAmount, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
					if(Double.parseDouble(txnAmount) <= 1000000)
					{
						double totalTcsTaxableAmt = Double.parseDouble(txnAmount) + amountReceived;
						Logger.log("If LRS privious txn amount is less than 700000 : " + txnAmount + "\n amountReceived : " + amountReceived + "\n totalTcsTaxableAmt : " + totalTcsTaxableAmt, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
						
						if(totalTcsTaxableAmt > 1000000)
						{
							amountReceived = totalTcsTaxableAmt - 1000000;
							tax=taxPercent;
						}
						else
						{
							Logger.log("If TCS applicable", "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
							tax=0.00;
						}
					}
					else if(Double.parseDouble(txnAmount) > 1000000)
					{
						amountReceived = amountReceived;
						tax=taxPercent;
					}
					
					
					isTCSApplied="Y";	
					totalTax = amountReceived*(tax/100);
					TCSData.add(new BigDecimal(amountReceived+totalTax));
					TCSData.add(new BigDecimal(tax));
					TCSData.add(isTCSApplied);
					TCSData.add(new BigDecimal(totalTax));
					TCSData.add(new BigDecimal(amountReceived));
					TCSData.add(new BigDecimal(fcTax));
					TCSData.add(new BigDecimal(totalEduTax));
					Logger.log("1410 Other LRS purpose TCS calculated data array : " + TCSData.toString(), "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
				
					//return TCSData;
				}
			}
			else
			{
				TCSData.add(0.00);
				TCSData.add(0.00);
				TCSData.add("Y");
				TCSData.add(0.00);
				TCSData.add(0.00);
				TCSData.add(fcTax);
				TCSData.add(0.00);
				//return TCSData;
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in calculateDebitAmount groupId : " + txnObj.getSendGroupId() + " amtrecvINR : " + txnObj.getTransactionAmount(), "GroupCurrencyRate.java", logName, e, Logger.CRITICAL, txnObj.getSendGroupId());
			return TCSData;
		}
		
		return TCSData;
	}
	
	public ArrayList calculateTaxCollectedAtSourceForOEQ(TransactionDataObj txnObj, String purposeCode,String senderType,String isItrReturnFile,String panAadharStatus, String channelId,boolean isPromoApplicable,String getSendAmount,String calculationType)
	{ 
		String logName = "OEQ_TCS_Calculation_"+channelId;
		
		Logger.log(" Inside Tcs Method : loginId : " + txnObj.getSendLoginId() + "\n channelId : " + channelId + "\n purposeCode : " + purposeCode + "\n senderType : " + senderType +" isItrReturnFile : " + isItrReturnFile + "\n panAadharStatus : " + panAadharStatus + "\n isPromoApplicable : " + isPromoApplicable + "\n getSendAmount : " + getSendAmount + "\n calculationType : " + calculationType + "\n txnObj : " + txnObj.toString(), "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
	
		DecimalFormat df = new DecimalFormat("0.00");
		
		String  amountForCalculation = "";
		
		double fcTax = 0.00 ;
		
		ArrayList TCSData = new ArrayList();
		
		if(null != txnObj.getTransactionNetAmount() && Double.valueOf(txnObj.getTransactionNetAmount()) > 0.00)
			amountForCalculation = txnObj.getTransactionNetAmount();
		else
			amountForCalculation = txnObj.getTransactionAmount();
		
		if(isPromoApplicable && "RECV".equals(calculationType))
		{
			amountForCalculation = getSendAmount;
		} 
	 
		try
		{
			amountForCalculation = df.format(Double.parseDouble(amountForCalculation));
			double amountReceived =Double.parseDouble(amountForCalculation);
			
			Logger.log(" amountForCalculation : " + amountForCalculation + "\n amountReceived : " + amountReceived + "\n purpose Id : " + purposeCode, "GroupCurrencyRate.java", logName, null, Logger.INFO, txnObj.getSendGroupId());
			
			if(amountReceived <= 100000)
			{
				fcTax = amountReceived * 0.0018;
				
				if(fcTax < 45)
				{
					fcTax = 45;
				}
			}
			else if(amountReceived > 100000 && amountReceived <= 1000000)
			{
				fcTax = ((amountReceived - 100000) * 0.0009) + 180;
			}
			else
			{
				fcTax = ((amountReceived - 1000000) * 0.00018) + 990;
			}
			
			if(fcTax > 10800)
			{
				fcTax = 10800;
			}
			
			TCSData.add(fcTax);			
			return TCSData;
			
		}
		catch(Exception e)
		{
			Logger.log("Error in calculateDebitAmount groupId : " + txnObj.getSendGroupId() + " amtrecvINR : " + txnObj.getTransactionAmount(), "GroupCurrencyRate.java", logName, e, Logger.CRITICAL, txnObj.getSendGroupId());
			return TCSData;
		}
	}
	
	public ArrayList getCurrentYearTotalAmountInInr(String groupId, String sendUserId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append("	Select * from													");
		query.append("	(SELECT															");
		query.append("		sum(sendAmount) as sum_sendAmount,							");//0
		query.append("		min(bookingDate) as minbd,									");//1
		query.append("		max(bookingDate) as maxbd									");//2
		query.append("	FROM	transactions											");
		query.append("	WHERE															");
		query.append("		sendgroupId 	= ?											");
		query.append("	AND	sendUserId 		= ?											");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("      AND       to_char(bookingdate,'YYYYMMDD') >= to_char(sysdate,'YYYY') || '0401'			");
			query.append("            AND  to_char(bookingdate,'YYYYMMDD') < to_char(sysdate+365,'YYYY') || '0401'	");
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append(" AND TO_CHAR(bookingDate,'YYYYMMDD') >= TO_CHAR(CURRENT_DATE,'YYYY') || '0401' ");
			query.append(" AND TO_CHAR(bookingDate,'YYYYMMDD') < TO_CHAR(CURRENT_DATE + INTERVAL '365 day','YYYY') || '0401' ");
        }
		else
		{
			query.append("	AND	bookingDate >=CAST(YEAR(GETDATE()) AS VARCHAR) + '0401'							");
			query.append("	AND bookingDate	 < DATEADD(yy, 1, CAST(YEAR(GETDATE()) AS VARCHAR) + '0401')	");
		}
					
		query.append("	) A1																	");
		
		query.append("	where sum_sendAmount is not null													");
				
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendUserId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log(" getCurrentYearTotalAmountInInr query : " + query + "\n params : " + params + "\n result : " + result.size(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrentYearTotalAmountInInr", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public String reverseCalculationData(TransactionDataObj txnObj,String recvAmount)
	{
		Logger.log(" inside reverseCalculationData  recvAmount:"+recvAmount+"\n txnObj.getSendGroupId() : " + txnObj.getSendGroupId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
		String rateFlag = "",revConversionRate = "0", revTotalSpread = "0", revFlatPercFlag = "", revOutwardFlag = ""; 
		
		ArrayList<String> rateData = new ArrayList<>();
		ArrayList result = new ArrayList();
		
		if(txnObj.getSendGroupId().equals("ALN"))
		{
			Logger.log(" inside If ALN condition \n txnObj.getSendGroupId() : " + txnObj.getSendGroupId() + "\n isBankRateFlag : " + txnObj.isBankRateFlag() + "\n isAncRateFlag : " + txnObj.isAncRateFlag() + "\n isBncRateFlag : " + txnObj.isBncRateFlag() + "\n rateData Size : " + rateData.size() + "\n processingPartner : " + txnObj.getProcessingPartner(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			/*if(txnObj.isBankRateFlag())
			{
				rateFlag = getGroupBankRateDetails(txnObj, recvAmount, rateData);
			}
			if(txnObj.isAncRateFlag())
			{
				rateFlag = getAgentBankRateDetails(txnObj, recvAmount, rateData);
			}
			if(txnObj.isBncRateFlag())
			{
				rateFlag = getBranchBankRateDetails(txnObj, recvAmount, rateData);
			}*/
			
			if((txnObj.getProcessingPartner() == null || txnObj.getProcessingPartner().equals("")))
			{
				result = getBranchExchangeRateForRev("MAX",txnObj,recvAmount);
				
				if(result.size()>0){
						rateFlag="Y";
				}
			}
			else
			{
				try
				{
					rateFlag = getGroupBankRateDetails(txnObj, recvAmount, rateData);
				}
				catch(Throwable t)
				{
					Logger.log("Error occured while setting Bank Conversion Rate details (getBankRateDetails) for reverse calculation", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
				}
				
				try
				{
					rateFlag = getAgentBankRateDetails(txnObj, recvAmount, rateData);
				}
				catch(Throwable t)
				{
					Logger.log("Error occured while setting Agency Conversion Rate details (getAgencyRateDetails) for reverse calculation", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
				}
				
				try
				{
					rateFlag = getBranchBankRateDetails(txnObj, recvAmount, rateData);
				}
				catch(Throwable t)
				{
					Logger.log("Error occured while setting Branch Conversion Rate details (getBranchRateDetails) for reverse calculation", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
				}
			}
			Logger.log(" RateFlag Check \n txnObj.getSendGroupId() : " + txnObj.getSendGroupId() + "\n isBankRateFlag : " + txnObj.isBankRateFlag() + "\n isAncRateFlag : " + txnObj.isAncRateFlag() + "\n isBncRateFlag : " + txnObj.isBncRateFlag(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			if(txnObj.isBankRateFlag())
			{
				revConversionRate	= txnObj.getBankConversionRate();
				revTotalSpread		= txnObj.getBankTotalspread();
				revFlatPercFlag		= txnObj.getBankRateFlatPercFlag();
				revOutwardFlag		= txnObj.getBankOutwardFlag();
			}
			if(txnObj.isAncRateFlag())
			{
				revConversionRate	= txnObj.getAncConversionRate();
				revTotalSpread		= txnObj.getAncTotalspread();
				revFlatPercFlag		= txnObj.getAncRateFlatPercFlag();
				revOutwardFlag		= txnObj.getAncOutwardFlag();
			}
			if(txnObj.isBncRateFlag())
			{
				revConversionRate	= txnObj.getBncConversionRate();
				revTotalSpread		= txnObj.getBncTotalspread();
				revFlatPercFlag		= txnObj.getBncRateFlatPercFlag();
				revOutwardFlag		= txnObj.getBncOutwardFlag();
				txnObj.setCurrencyRateDefine(true); 
			}
			
			/*rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add("F");
			rateData.add("N");
			
			revConversionRate	= (String)rateData.get(0);
			revTotalSpread		= (String)rateData.get(1);
			revFlatPercFlag		= (String)rateData.get(2);
			revOutwardFlag		= (String)rateData.get(3);*/
			
			Logger.log("revConversionRate:"+revConversionRate+":"+" revTotalSpread:"+revTotalSpread+":" +" revFlatPercFlag:"+revFlatPercFlag+":" +" revOutwardFlag:"+revOutwardFlag+":" +" revConversionRate:"+revConversionRate+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			Logger.log(" inside If ALN condition \n txnObj.getSendGroupId() : " + txnObj.getSendGroupId() + "\n revConversionRate : " + revConversionRate + "\n revTotalSpread : " + revTotalSpread + "\n revFlatPercFlag : " + revFlatPercFlag + "\n revOutwardFlag : " + revOutwardFlag, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			if(revFlatPercFlag.equals("F"))
			{
				if(revOutwardFlag.equals("Y"))
				{
					revConversionRate	= String.valueOf(Double.parseDouble("" + revConversionRate));
				}
				else
				{
					revConversionRate	= String.valueOf(Double.parseDouble("" + revConversionRate));
				}
			}
			else
			{
				if(revOutwardFlag.equals("Y"))
				{
					revConversionRate	= String.valueOf(Double.parseDouble(revConversionRate) * (1));
				}
				else
				{
					revConversionRate	= String.valueOf(Double.parseDouble(revConversionRate) * (1));
				}
			}
			
			Logger.log("\n 1606 txnObj.isCurrencyRateDefine() : " + txnObj.isCurrencyRateDefine() , "RGCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG,txnObj.getSendGroupId());
			if(!txnObj.isCurrencyRateDefine()) {
				currRateErrCode = "CRERR1001";
				currRateErrMsg = "Currency Rate Not Define.";
				Logger.log("\n 1609 Currency Rate not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
				if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
				{
					txnObj.setTxnErrCode(currRateErrCode);
					txnObj.setTxnErrMsg(currRateErrMsg);
					txnObj.setTxnErrParam(currRateErrParam);
				}
				return "0" + "##False";
			}
			
		}
		else
		{
			Logger.log(" inside else for other group id condition \n txnObj.getSendGroupId() : " + txnObj.getSendGroupId() + " : " + txnObj.toString(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			rateFlag =  getBankRateDetails(txnObj, recvAmount, rateData);
			
			if(null != rateData && rateData.size() > 0)
			{
				revConversionRate	= (String)rateData.get(0);
				revTotalSpread		= (String)rateData.get(1);
				revFlatPercFlag		= (String)rateData.get(2);
				revOutwardFlag		= (String)rateData.get(3);
			}
			
			Logger.log(" inside else for other group id condition \n txnObj.getSendGroupId() : " + txnObj.getSendGroupId() + "\n revConversionRate : " + revConversionRate + "\n revTotalSpread : " + revTotalSpread + "\n revFlatPercFlag : " + revFlatPercFlag + "\n revOutwardFlag : " + revOutwardFlag, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			if(revFlatPercFlag.equals("F"))
			{
				if(revOutwardFlag.equals("Y"))
				{
					revConversionRate = String.valueOf(Double.parseDouble(revConversionRate) + Double.parseDouble(revTotalSpread));
				}
				else
				{
					revConversionRate = String.valueOf(Double.parseDouble(revConversionRate) - Double.parseDouble(revTotalSpread));
				}
			}
			else
			{
				if(revOutwardFlag.equals("Y"))
				{
					revConversionRate	= String.valueOf(Double.parseDouble(revConversionRate) * (1 + Double.parseDouble(revTotalSpread)));
				}
				else
				{
					revConversionRate	= String.valueOf(Double.parseDouble(revConversionRate) * (1 - Double.parseDouble(revTotalSpread)));
				}
			}
		}
		
		Logger.log("In reverseCalculationData() txnObj.isCurrencyRateDefine() :"+txnObj.isCurrencyRateDefine() +" txnObj.getTransactionNetAmount() :"+txnObj.getTransactionNetAmount(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);

		String rSendAmount = "0";
			
		Logger.log("revConversionRate:"+revConversionRate+":"+" revTotalSpread:"+revTotalSpread+":" +" revFlatPercFlag:"+revFlatPercFlag+":" +" revOutwardFlag:"+revOutwardFlag+":" +" revConversionRate:"+revConversionRate+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
		Logger.log("Reverse rate details for revConversionRate:"+revConversionRate+": revTotalSpread :"+revTotalSpread+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
		BigDecimal bigRecvAmount = new BigDecimal("" + recvAmount);
		bigRecvAmount = bigRecvAmount.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			
		BigDecimal bigRevConversionRate = new BigDecimal("" + revConversionRate);
		bigRevConversionRate = bigRevConversionRate.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

		
		BigDecimal bigrSendAmount = BigDecimal.ZERO;
		
		if("Y".equals(revOutwardFlag))
		{
			bigrSendAmount = bigRecvAmount.multiply(bigRevConversionRate).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		}
		else
		{
			if(bigRevConversionRate.compareTo(BigDecimal.ZERO) > 0)
				bigrSendAmount = bigRecvAmount.divide(bigRevConversionRate,txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
		}
			
		Logger.log("rSendAmount:"+bigrSendAmount+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);

		Logger.log("bigRevConversionRate:"+bigRevConversionRate+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);

		Logger.log("bigRecvAmount:"+bigRecvAmount+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
						
		txnObj.setTransactionAmount("" + bigrSendAmount);
		
	//	txnObj.setConvSendAmount("" + bigrSendAmount ); // Added by Robin for as transactionAmount is same as convSendAmount for Jira 1023 
			
		Logger.log("bigTransactionAmt:" + bigrSendAmount + ":" + "\n *** txnObj.getConvSendAmount :" + txnObj.getConvSendAmount()  , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
		rSendAmount = ""+bigrSendAmount;
		
		return rSendAmount;
	}
	
    public TransactionDataObj computeCurrencyRate(TransactionDataObj txnObj) {
		
		if("ALN".equals(txnObj.getSendGroupId()))
		{
			Logger.log("In computeCurrencyRate for :"+txnObj.getSendCountryCode()  + "-" + txnObj.getSendCurrencyCode()  + "-" + txnObj.getRecvCountryCode()  + "-" + txnObj.getRecvCurrencyCode(), "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
		}

		txnObj = getGroupConversionRate(txnObj);

		if("ALN".equals(txnObj.getSendGroupId()))
		{
			Logger.log("After getGroupConversionRate() In computeCurrencyRate for :"+txnObj.getSendCountryCode()  + "-" + txnObj.getSendCurrencyCode()  + "-" + txnObj.getRecvCountryCode()  + "-" + txnObj.getRecvCurrencyCode()+"::conversionRate :"+conversionRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
		}
		
		if(txnObj.isCurrencyRateDefine())
		{
			netTransactionAmt = Double.parseDouble(txnObj.getTransactionNetAmount());			
			//Logger.log("netTransactionAmt(get) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") &&  groupTxnSpread > 0.0)) {

				totalSpread += groupTxnSpread;
				txnObj.setGroupTxnSpread(""+groupTxnSpread);
			}
			else
			{
				txnObj.setGroupTxnSpread("0");
			}

			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  rgTxnSpread > 0.0)) {

				totalSpread += rgTxnSpread;
				txnObj.setRgTxnSpread(""+rgTxnSpread);
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}
			
			if(txnSpread1 > 0.0) {

				totalSpread += txnSpread1;
				txnObj.setTxnSpread1(""+txnSpread1);
			}
			else
			{
				txnObj.setTxnSpread1("0");
			}
			
			if(txnSpread2 > 0.0) {

				totalSpread += txnSpread2;
				txnObj.setTxnSpread2(""+txnSpread2);
			}
			else
			{
				txnObj.setTxnSpread1("0");
			}
			
			if(isMearchSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += merchTxnSpread;
				txnObj.setMerchTxnSpread(""+merchTxnSpread);
			}
			else
			{
				txnObj.setMerchTxnSpread("0");
			}
			
			DecimalFormat dfExRate = new DecimalFormat("#.00###");
			
			//promo start for spread waiver
			
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("SW".equalsIgnoreCase(promoDto.getPromoType()))
						{
							totalSpread = 0.0d;
						}
					}
				}
			}
			
			//promo end for spread waiver
			
			Logger.log("In computeCurrencyRate() before calculation conversionRate :"+conversionRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
			
			
			if(txnObj.getSendGroupId().equals("ALN"))  {
				
				if(flatPercFlag.equals("F"))
				{
					if(outwardFlag.equals("Y"))
					{
						//netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
						netConversionRate	= Double.parseDouble("" + conversionRate);
					}
					else
					{
						//netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
						netConversionRate	= Double.parseDouble("" + conversionRate);
					}
				}
				else
				{
					if(outwardFlag.equals("Y"))
					{
						//netConversionRate	= conversionRate * (1 + totalSpread);
						netConversionRate	= conversionRate * (1);
					}
					else
					{
						BigDecimal netConversionRate_bd =  new BigDecimal("0");
						BigDecimal conversionRate_bd =  new BigDecimal("" + conversionRate);//.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						BigDecimal totalSpread_bd =  new BigDecimal(""+ totalSpread);
						
						Logger.log("before calculation conversionRate_bd :"+conversionRate_bd+": totalSpread_bd :"+totalSpread_bd, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
						
						//netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd));
						netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")));
						
						netConversionRate = Double.parseDouble("" +  netConversionRate_bd);
						
						Logger.log("after : netConversionRate :"+netConversionRate+"netConversionRate_bd :"+netConversionRate_bd, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
						
						
						//netConversionRate	= conversionRate * (1 - totalSpread);
					}
				}
			}
			else  // for diff groupId
			{
				if(flatPercFlag.equals("F"))
				{
					if(outwardFlag.equals("Y"))
					{
						netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
					}
					else
					{
						netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
					}
				}
				else
				{
					if(outwardFlag.equals("Y"))
					{
						netConversionRate	= conversionRate * (1 + totalSpread);
					}
					else
					{
						BigDecimal netConversionRate_bd =  new BigDecimal("0");
						BigDecimal conversionRate_bd =  new BigDecimal("" + conversionRate);//.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						BigDecimal totalSpread_bd =  new BigDecimal(""+ totalSpread);
						
						Logger.log("before calculation conversionRate_bd :"+conversionRate_bd+": totalSpread_bd :"+totalSpread_bd, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
						
						netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd));
						
						netConversionRate = Double.parseDouble("" +  netConversionRate_bd);
						
						Logger.log("after : netConversionRate :"+netConversionRate+"netConversionRate_bd :"+netConversionRate_bd, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
						
						
						//netConversionRate	= conversionRate * (1 - totalSpread);
					}
				}
			}
							
			Logger.log("after calculation netConversionRate :"+netConversionRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
			
			
			String tempNetConversionRate = netConversionRate + "";
			
			/*if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > txnObj.getDecimalValue()){

				tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
			}

			netConversionRate = Double.parseDouble(tempNetConversionRate);	*/
			
			
			//rate before applying extra rate promo
			txnObj.setRateWithoutPromo(""+netConversionRate);		
			
			//promo start
			
			BigDecimal netConvRate = new BigDecimal(""+netConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			BigDecimal actualNetConvRate = new BigDecimal(""+netConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

			Logger.log("netConvRate :"+netConvRate +" actualNetConvRate :"+actualNetConvRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
			
			txnObj.setConversionRateApplied(""+netConvRate);
			BigDecimal totalMaxCapping = new BigDecimal("0.00");
			BigDecimal promoValue = new BigDecimal("0.00");
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() > 0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("EP".equalsIgnoreCase(promoDto.getPromoType()))
						{	
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									 promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
									 
									if(outwardFlag.equals("Y"))
									{
										//netConversionRate = (netConversionRate * 100) - (Double.parseDouble(promoDto.getPromoValue())* 100);
									
										 netConvRate = netConvRate.subtract(promoValue);
									}
									else
									{
										//netConversionRate = (netConversionRate * 100) + (Double.parseDouble(promoDto.getPromoValue())* 100);
										 netConvRate = netConvRate.add(promoValue);
									}
									
									//netConversionRate = netConversionRate / 100;
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									BigDecimal staticValue = new BigDecimal("1").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
									
									promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(4, txnObj.getExRateRoundingOption());// for percentage less than 1 
									
									if(outwardFlag.equals("Y"))
									{
										BigDecimal extraValue  = actualNetConvRate.subtract(netConvRate);

										//netConversionRate = netConversionRate * (1 - Double.parseDouble(promoDto.getPromoValue()));
										promoValue = staticValue.subtract(promoValue);
										
										if(Double.parseDouble(""+extraValue) > 0)
										{
											netConvRate = extraValue.subtract(actualNetConvRate.multiply(promoValue));
										}
										else
										{
											netConvRate = netConvRate.multiply(promoValue);
										}
									}
									else
									{
										BigDecimal extraValue  = netConvRate.subtract(actualNetConvRate);
										// = netConversionRate * (1 + Double.parseDouble(promoDto.getPromoValue()));	
										
										promoValue = staticValue.add(promoValue);
										
										if(Double.parseDouble(""+extraValue) > 0)
										{
											netConvRate = extraValue.add(actualNetConvRate.multiply(promoValue));
										}
										else
										{
											netConvRate = netConvRate.multiply(promoValue);
										}
									}
								}
							}
							
							if(promoDto.isCappingApplicable())
							{	
								totalMaxCapping = totalMaxCapping.add(new BigDecimal(promoDto.getMaxCapping()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption()));
								txnObj.setCappingCurrency(promoDto.getCappingCurrency());
							}
						}
					}
				}
			}
			Logger.log("netConvRate :"+netConvRate + " totalMaxCapping :"+totalMaxCapping+ " promoValue :"+promoValue, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
			
			//promo end
			
			netConversionRate = Double.parseDouble(""+netConvRate);
			
			tempNetConversionRate = netConversionRate + "";
			
			/*if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > txnObj.getDecimalValue()){

				tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
			}*/

			netConversionRate = Double.parseDouble(tempNetConversionRate);
			
			netConvRate = new BigDecimal(tempNetConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			
			Logger.log("netConvRate :"+netConvRate+": netConversionRate :"+netConversionRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());

			BigDecimal netTxnAmt = new BigDecimal(""+netTransactionAmt).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

			BigDecimal bigDestinationAmt;
			BigDecimal netbigDestinationAmt;
			
			//Final Destination ABigDecimal bigDestinationAmt;mount = (Transaction Amount - Fee Charged) * (Conversion Rate * (1 -  Total Spread)) - fircFee
			//Logger.log("netTransactionAmt(before cal) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//Logger.log("netConversionRate(before cal) : "+netConversionRate, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			
			if(outwardFlag.equals("Y"))
			{
				//destinationAmt		= (netTransactionAmt / netConversionRate);
				bigDestinationAmt = netTxnAmt.divide(netConvRate, txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
				netbigDestinationAmt = netTxnAmt.divide(actualNetConvRate, txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			}
			else
			{
				bigDestinationAmt = netTxnAmt.multiply(netConvRate);
				netbigDestinationAmt = netTxnAmt.multiply(actualNetConvRate);

				//destinationAmt		= (netTransactionAmt * netConversionRate);
			}

			destinationAmt = Double.parseDouble(""+bigDestinationAmt);
			
			Logger.log("destinationAmt(cal) : "+destinationAmt + " : " + netTxnAmt + " : " + bigDestinationAmt + " : " + txnObj.getDestAmtDecimals() + " : " + txnObj.getRoundingOption(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG,txnObj.getSendGroupId());
			
			//Logger.log("bigDestinationAmt(bigdeci) : "+bigDestinationAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//bigDestinationAmt = bigDestinationAmt.setScale(2,BigDecimal.ROUND_UP);	
			bigDestinationAmt = bigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			netbigDestinationAmt = netbigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

			//Logger.log("bigDestinationAmt(ROUND) : "+bigDestinationAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);

			//max benefit capping logic
			if(txnObj.isCappingApplicable() && totalMaxCapping.doubleValue() > 0)
			{
				BigDecimal bigTotalMaxCapping  =  totalMaxCapping.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

				BigDecimal benefit = bigDestinationAmt.subtract(netbigDestinationAmt);
				
				if(benefit.doubleValue() > 0 && benefit.doubleValue() > bigTotalMaxCapping.doubleValue())
				{
					bigDestinationAmt = netbigDestinationAmt.add(bigTotalMaxCapping);
					txnObj.setDisplayCapping(true);
				}
				
				BigDecimal maxSendAmountPromo = totalMaxCapping.divide(promoValue,txnObj.getSendAmtDecimals(), RoundingMode.valueOf(txnObj.getSendAmtRoundingOption()));

				Logger.log("maxSendAmountPromo : "+maxSendAmountPromo, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG,txnObj.getSendGroupId());

				if(maxSendAmountPromo.doubleValue() > 0)
				{
					txnObj.setMaxSendAmountPromo(""+maxSendAmountPromo);
				}
			}
			
			txnObj.setConversionRateApplied(""+netConversionRate);
			txnObj.setConversionRate(""+conversionRate);
			txnObj.setTotalSpread(""+totalSpread);
			txnObj.setCurrRateFlatPercFlag(""+flatPercFlag);
			txnObj.setTransactionDestinationAmount(""+bigDestinationAmt);
			txnObj.setNetConversionRate(""+netConversionRate);
			txnObj.setOutwardTransactionFlag(outwardFlag);
			txnObj.setOutwardFlag(outwardFlag);
			
			txnObj.setCurrencyRateDefine(true);
			
			txnObj.setIsGroupSpreadApplicable(isGroupSpreadApplicable);
			txnObj.setIsRGSpreadApplicable(isRGSpreadApplicable);
			txnObj.setIsMerchSpreadApplicable(isMearchSpreadApplicable);
			
			txnObj.setTotalMaxCapping(""+totalMaxCapping);
			
			if(null != rateCode && !"".equals(rateCode) && "FDB".equals((txnObj.getSendGroupId())))
			{
				txnObj.setTxnSessionId(rateCode);
			}
			
			//get interim currency rate	
			if(null != txnObj.getInterimCountryCode() && !"".equals(txnObj.getInterimCountryCode()))
			{
				String interimConversionRate = txnObj.getSendInterimConversionRate();
				double interimSendAmount = 0.00;				
				/*String totalSpread = "0.0";
				
				interimConversionRate = String.valueOf(Double.parseDouble(interimConversionRate) - (Double.parseDouble(interimConversionRate) * Double.parseDouble(totalSpread)));
				
				if(interimConversionRate.substring(interimConversionRate.indexOf('.')+1,interimConversionRate.length()).length() > 2)
				{
					interimConversionRate = interimConversionRate.substring(0,interimConversionRate.indexOf('.')+3);
				}
				
				//interimSendAmount = (netConversionRate / Double.parseDouble(""+interimConversionRate)) * Double.parseDouble(""+txnObj.getTransactionAmount());
				
				Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				String tempInterimRate = (netConversionRate / Double.parseDouble(""+interimConversionRate)) + "";
				
				Logger.log("Checkkkk tempInterimRate :"+tempInterimRate+": TransactionAmount :"+txnObj.getTransactionAmount()+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				if(tempInterimRate.substring(tempInterimRate.indexOf('.')+1,tempInterimRate.length()).length() > txnObj.getDecimalValue()){

					tempInterimRate = tempInterimRate.substring(0,tempInterimRate.indexOf('.')+(txnObj.getDecimalValue()+1));
				}
				Logger.log("Checkkkk2 tempInterimRate :"+tempInterimRate+": TransactionAmount :"+txnObj.getTransactionAmount()+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				*/
				
				Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				
				/*if(interimConversionRate.substring(interimConversionRate.indexOf('.')+1,interimConversionRate.length()).length() > txnObj.getDecimalValue())
				{
					interimConversionRate = interimConversionRate.substring(0,interimConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
				}
				Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				*/
				
				interimSendAmount = Double.parseDouble(interimConversionRate) * Double.parseDouble(""+txnObj.getTransactionAmount());
				
				Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+": interimSendAmount :"+interimSendAmount+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				
				BigDecimal bigInterimSendAmt = new BigDecimal("" + interimSendAmount);
				//bigInterimSendAmt = bigInterimSendAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
				bigInterimSendAmt = bigInterimSendAmt.setScale(4, txnObj.getSendAmtRoundingOption());
				
				
				txnObj.setInterimSendAmount("" + bigInterimSendAmt);
				txnObj.setInterimConversionRate("" + interimConversionRate);
				
				Logger.log("InterimSendAmount : " + "[" + interimSendAmount + ", " + interimConversionRate + ", " +  txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
				
			}
			//get interim currency rate			
		}
		else
		{
			currRateErrCode = "CRERR1001";
			currRateErrMsg = "Currency Rate Not Define.";
			Logger.log("Currency Rate not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(currRateErrCode);
				txnObj.setTxnErrMsg(currRateErrMsg);
				txnObj.setTxnErrParam(currRateErrParam);
			}
		}		

		Logger.log(" Currency Rate Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Group Txn Spread : " + txnObj.getGroupTxnSpread() + "\n"
			+ "RG Txn Spread : " + txnObj.getRgTxnSpread() + "\n"
			+ "Txn Spread1 : " + txnObj.getTxnSpread1() + "\n"
			+ "Txn Spread2 : " + txnObj.getTxnSpread2() + "\n"
			+ "Merchant Txn Spread : " + txnObj.getMerchTxnSpread() + "\n"
			+ "Conversion Rate : " + txnObj.getConversionRate() + "\n"
			+ "Conversion Rate without promo : " + txnObj.getRateWithoutPromo() + "\n"
			+ "Net Conversion Rate : " + txnObj.getNetConversionRate() + "\n"
			+ "Flat Perc Flag : " + txnObj.getCurrRateFlatPercFlag() + "\n"
			+ "Total Spread : " + txnObj.getTotalSpread() + "\n"
			+ "Is Currency Rate Define : " + txnObj.isCurrencyRateDefine() + "\n"
			
			+ "IsGroupSpreadApplicable : " + txnObj.getIsGroupSpreadApplicable() + "\n"
			+ "IsRGSpreadApplicable : " + txnObj.getIsRGSpreadApplicable() + "\n"
			+ "IsMerchSpreadApplicable : " + txnObj.getIsMerchSpreadApplicable() + "\n"

			
			+ "Txn Dest Amt : " + txnObj.getTransactionDestinationAmount() + "\n"			
			+ "Outward Flag : " + txnObj.getOutwardTransactionFlag() + "\n"			
			+ "Conversion Rate Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Conversion Rate Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Conversion Rate Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj computeCurrencyRateBestRate(TransactionDataObj txnObj) {

		// ALN has its own best rate logic via getBranchExchangeRate("MAX") - fallback to existing method
		if("ALN".equals(txnObj.getSendGroupId()))
		{
			Logger.log("computeCurrencyRateBestRate ALN group - fallback to computeCurrencyRate()", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			return computeCurrencyRate(txnObj);
		}

		// Fixed conversion rate - fallback to existing method
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("computeCurrencyRateBestRate fixConversionRate defined - fallback to computeCurrencyRate()", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			return computeCurrencyRate(txnObj);
		}

		Logger.log("In computeCurrencyRateBestRate for :" + txnObj.getSendGroupId() + "-" + txnObj.getSendCountryCode() + "-" + txnObj.getSendCurrencyCode() + "-" + txnObj.getRecvCountryCode() + "-" + txnObj.getRecvCurrencyCode(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Get ALL partner rates (no PROCESSINGPARTNER filter)
		ArrayList result = getGroupConversionRateBestRate(txnObj);

		if(result == null || result.size() == 0)
		{
			currRateErrCode = "CRERR1001";
			currRateErrMsg = "Currency Rate Not Define.";
			Logger.log("Currency Rate not define (best rate) for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode() + ", " + txnObj.getSendCurrencyCode() + ", " + txnObj.getRecvCountryCode() + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getSendRoleId() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(currRateErrCode);
				txnObj.setTxnErrMsg(currRateErrMsg);
				txnObj.setTxnErrParam(currRateErrParam);
			}
			return txnObj;
		}

		Logger.log("computeCurrencyRateBestRate total partner rows found : " + result.size() + " for groupId : " + txnObj.getSendGroupId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Best rate selection loop
		double bestNetRate = -1;
		int bestIndex = -1;
		String bestProcessingPartner = "";
		StringBuffer allPartnerRatesLog = new StringBuffer();
		String savedMarketExchangeRate = txnObj.getMarketExchangeRate();

		for(int i = 0; i < result.size(); i++)
		{
			String[] temp = (String[])result.get(i);

			// Get conversionRate for this partner (same logic as original getGroupConversionRate)
			double tempConvRate = 0.0;

			String tempMarketRate = savedMarketExchangeRate;
			if(tempMarketRate == null)
				tempMarketRate = temp[0];

			if(null != temp[15] && null != tempMarketRate)
			{
				if(Double.parseDouble(temp[15]) > Double.parseDouble(tempMarketRate))
					tempConvRate = Double.parseDouble(tempMarketRate);
				else
					tempConvRate = Double.parseDouble(temp[15]);
			}
			else if(null != temp[15])
				tempConvRate = Double.parseDouble(temp[15]);
			else if(null != tempMarketRate)
				tempConvRate = Double.parseDouble(tempMarketRate);
			else
				tempConvRate = Double.parseDouble(temp[0]);

			// Get spreads for this partner
			double tempGroupSpread = Double.parseDouble(temp[1]);
			String tempIsGroupSpreadApplicable = temp[2];
			double tempRgSpread = Double.parseDouble(temp[3]);
			String tempIsRGSpreadApplicable = temp[4];
			double tempTxnSpread1 = Double.parseDouble(temp[23]);
			double tempTxnSpread2 = Double.parseDouble(temp[24]);
			String tempFlatPercFlag = temp[6];
			String tempOutwardFlag = temp[12];
			String tempPartner = temp[26] == null ? "" : temp[26];

			// Calculate totalSpread for this partner
			double tempTotalSpread = 0.0;

			if(tempIsGroupSpreadApplicable.equalsIgnoreCase("Y") || (tempIsGroupSpreadApplicable.trim().equalsIgnoreCase("") && tempGroupSpread > 0.0))
			{
				tempTotalSpread += tempGroupSpread;
			}
			if(tempIsRGSpreadApplicable.equalsIgnoreCase("Y") || (tempIsRGSpreadApplicable.trim().equalsIgnoreCase("") && tempRgSpread > 0.0))
			{
				tempTotalSpread += tempRgSpread;
			}
			if(tempTxnSpread1 > 0.0)
			{
				tempTotalSpread += tempTxnSpread1;
			}
			if(tempTxnSpread2 > 0.0)
			{
				tempTotalSpread += tempTxnSpread2;
			}

			// Calculate netRate for this partner
			double tempNetRate = 0.0;

			if(tempFlatPercFlag.equals("F"))
			{
				if(tempOutwardFlag.equals("Y"))
				{
					tempNetRate = tempConvRate + tempTotalSpread;
				}
				else
				{
					tempNetRate = tempConvRate - tempTotalSpread;
				}
			}
			else
			{
				if(tempOutwardFlag.equals("Y"))
				{
					tempNetRate = tempConvRate * (1 + tempTotalSpread);
				}
				else
				{
					BigDecimal convRate_bd = new BigDecimal("" + tempConvRate);
					BigDecimal totalSpread_bd = new BigDecimal("" + tempTotalSpread);
					BigDecimal netRate_bd = convRate_bd.multiply((new BigDecimal("1")).subtract(totalSpread_bd));
					tempNetRate = Double.parseDouble("" + netRate_bd);
				}
			}

			// Log each partner rate
			allPartnerRatesLog.append("\n  Partner[" + i + "]: " + tempPartner + " | convRate:" + tempConvRate + " | totalSpread:" + tempTotalSpread + " | flatPercFlag:" + tempFlatPercFlag + " | outwardFlag:" + tempOutwardFlag + " | netRate:" + tempNetRate);

			// Compare to find best rate
			if(bestIndex == -1)
			{
				bestNetRate = tempNetRate;
				bestIndex = i;
				bestProcessingPartner = tempPartner;
			}
			else
			{
				if(tempOutwardFlag.equals("Y"))
				{
					// Outward: lowest net rate is best for customer
					if(tempNetRate < bestNetRate)
					{
						bestNetRate = tempNetRate;
						bestIndex = i;
						bestProcessingPartner = tempPartner;
					}
				}
				else
				{
					// Inward: highest net rate is best for customer
					if(tempNetRate > bestNetRate)
					{
						bestNetRate = tempNetRate;
						bestIndex = i;
						bestProcessingPartner = tempPartner;
					}
				}
			}
		}

		// Log all partner rates and selected best
		Logger.log("computeCurrencyRateBestRate ALL PARTNER RATES:" + allPartnerRatesLog.toString() + "\n  SELECTED BEST -> Partner: " + bestProcessingPartner + " | bestNetRate: " + bestNetRate + " | bestIndex: " + bestIndex, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Use the winning row
		String[] temp = (String[])result.get(bestIndex);
		txnObj.setCurrencyRateDefine(true);

		// Set processingPartner on txnObj so downstream knows which partner won
		txnObj.setProcessingPartner(bestProcessingPartner);

		Logger.log("computeCurrencyRateBestRate selected processingPartner : " + bestProcessingPartner + " for groupId : " + txnObj.getSendGroupId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Set interim rate data from winning row
		if(null != temp[20] && !"".equals(temp[20]))
		{
			txnObj.setInterimCountryCode(temp[16]);
			txnObj.setInterimCurrencyCode(temp[17]);
			txnObj.setInterimConversionRate("" + temp[14]);
			txnObj.setSendInterimConversionRate("" + temp[13]);
		}
		else
		{
			txnObj.setInterimCountryCode("");
			txnObj.setInterimCurrencyCode("");
			txnObj.setInterimConversionRate("0");
			txnObj.setInterimSendAmount("0");
			txnObj.setSendInterimConversionRate("0");
		}

		// Set conversionRate from winning row
		if(null == txnObj.getMarketExchangeRate())
			txnObj.setMarketExchangeRate(temp[0]);

		if(null != temp[15] && null != txnObj.getMarketExchangeRate())
		{
			if(Double.parseDouble(temp[15]) > Double.parseDouble(txnObj.getMarketExchangeRate()))
				conversionRate = Double.parseDouble(txnObj.getMarketExchangeRate());
			else
				conversionRate = Double.parseDouble(temp[15]);
		}
		else if(null != temp[15])
			conversionRate = Double.parseDouble(temp[15]);
		else if(null != txnObj.getMarketExchangeRate())
			conversionRate = Double.parseDouble(txnObj.getMarketExchangeRate());
		else
			conversionRate = Double.parseDouble(temp[0]);

		// Set instance variables from winning row
		groupTxnSpread				= Double.parseDouble(temp[1]);
		isGroupSpreadApplicable		= temp[2];
		rgTxnSpread					= Double.parseDouble(temp[3]);
		isRGSpreadApplicable		= temp[4];
		txnSpread1					= Double.parseDouble(temp[23]);
		txnSpread2					= Double.parseDouble(temp[24]);
		flatPercFlag				= temp[6];
		groupConvSpread				= Double.parseDouble(temp[7]);
		isGroupConvSpreadApplicable	= temp[8];
		rgConvSpread				= Double.parseDouble(temp[9]);
		isRGConvSpreadApplicable	= temp[10];
		outwardFlag					= temp[12];
		rateCode 					= temp[25] == null ? "" : temp[25];

		Logger.log("Currency Rate define (best rate) for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode() + ", " + txnObj.getSendCurrencyCode() + ", " + txnObj.getRecvCountryCode() + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

		// Merchant spread query
		double roundAmount = Math.ceil(Double.parseDouble(txnObj.getTransactionAmount()));

		if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
		{
			ArrayList<Object> mParams		= new ArrayList<Object>();
			ArrayList<Integer> mParamTypes	= new ArrayList<Integer>();
			StringBuffer mQuery = new StringBuffer();
			ArrayList mResult = new ArrayList();

			mQuery.append(" SELECT								");
			mQuery.append("		merchTxnSpread,					");
			mQuery.append("		isMerchSpreadApplicable			");
			mQuery.append(" FROM 								");
			mQuery.append(" 		GroupMerchantChargesBreakUp		");
			mQuery.append(" WHERE 							");
			mQuery.append("			?						");
			mQuery.append(" BETWEEN rangeFrom AND rangeTo	");
			mQuery.append(" AND	groupId				= ?		");
			mQuery.append(" AND	recordStatus		= 'A'	");
			mQuery.append(" AND	sendCountryCode		= ?		");
			mQuery.append(" AND	sendCurrencyCode	= ?		");
			mQuery.append(" AND	recvCountryCode		= ?		");
			mQuery.append(" AND	recvCurrencyCode	= ?		");
			mQuery.append(" AND	sendModeCode		= ?		");
			mQuery.append(" AND	programCode			= ?		");
			mQuery.append(" AND	roleId				= ?		");
			mQuery.append(" AND	userId				= ?		");
			mQuery.append(" AND	isActive			= 'Y'	");

			mParams.add(roundAmount);
			mParamTypes.add(4);
			mParams.add(txnObj.getSendGroupId());
			mParamTypes.add(0);
			mParams.add(txnObj.getSendCountryCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getSendCurrencyCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getRecvCountryCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getRecvCurrencyCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getSendModeCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getProgramCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getSendRoleId());
			mParamTypes.add(0);
			mParams.add(txnObj.getRecvUserId());
			mParamTypes.add(0);

			try
			{
				Logger.log("computeCurrencyRateBestRate Merchant query : " + mQuery +  "  \n params:  " + mParams, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
				mResult = repository.getRepositoryItems(mQuery, mParams, mParamTypes, txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in computeCurrencyRateBestRate Merchant GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
			}
			finally
			{
				mParams     = null;
				mParamTypes = null;
				mQuery = null;
			}

			if(mResult != null && mResult.size() > 0)
			{
				String[] mTemp	= (String [])mResult.get(0);

				merchTxnSpread				= Double.parseDouble(mTemp[0]);
				isMearchSpreadApplicable	= mTemp[1];
			}
		}

		// Apply spreads
		netTransactionAmt = Double.parseDouble(txnObj.getTransactionNetAmount());

		if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") &&  groupTxnSpread > 0.0)) {

			totalSpread += groupTxnSpread;
			txnObj.setGroupTxnSpread(""+groupTxnSpread);
		}
		else
		{
			txnObj.setGroupTxnSpread("0");
		}

		if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  rgTxnSpread > 0.0)) {

			totalSpread += rgTxnSpread;
			txnObj.setRgTxnSpread(""+rgTxnSpread);
		}
		else
		{
			txnObj.setRgTxnSpread("0");
		}

		if(txnSpread1 > 0.0) {

			totalSpread += txnSpread1;
			txnObj.setTxnSpread1(""+txnSpread1);
		}
		else
		{
			txnObj.setTxnSpread1("0");
		}

		if(txnSpread2 > 0.0) {

			totalSpread += txnSpread2;
			txnObj.setTxnSpread2(""+txnSpread2);
		}
		else
		{
			txnObj.setTxnSpread1("0");
		}

		if(isMearchSpreadApplicable.equalsIgnoreCase("Y")) {

			totalSpread += merchTxnSpread;
			txnObj.setMerchTxnSpread(""+merchTxnSpread);
		}
		else
		{
			txnObj.setMerchTxnSpread("0");
		}

		DecimalFormat dfExRate = new DecimalFormat("#.00###");

		//promo start for spread waiver

		if(txnObj.isPromoApplicable())
		{
			if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
			{
				for(Map.Entry map : txnObj.getPromoMap().entrySet())
				{
					PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();

					if("SW".equalsIgnoreCase(promoDto.getPromoType()))
					{
						totalSpread = 0.0d;
					}
				}
			}
		}

		//promo end for spread waiver

		Logger.log("In computeCurrencyRateBestRate() before calculation conversionRate :"+conversionRate+" totalSpread:"+totalSpread, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Calculate netConversionRate (non-ALN logic)
		if(flatPercFlag.equals("F"))
		{
			if(outwardFlag.equals("Y"))
			{
				netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
			}
			else
			{
				netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
			}
		}
		else
		{
			if(outwardFlag.equals("Y"))
			{
				netConversionRate	= conversionRate * (1 + totalSpread);
			}
			else
			{
				BigDecimal netConversionRate_bd =  new BigDecimal("0");
				BigDecimal conversionRate_bd =  new BigDecimal("" + conversionRate);
				BigDecimal totalSpread_bd =  new BigDecimal(""+ totalSpread);

				Logger.log("before calculation conversionRate_bd :"+conversionRate_bd+": totalSpread_bd :"+totalSpread_bd, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

				netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd));

				netConversionRate = Double.parseDouble("" +  netConversionRate_bd);

				Logger.log("after : netConversionRate :"+netConversionRate+"netConversionRate_bd :"+netConversionRate_bd, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			}
		}

		Logger.log("after calculation netConversionRate :"+netConversionRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		String tempNetConversionRate = netConversionRate + "";

		//rate before applying extra rate promo
		txnObj.setRateWithoutPromo(""+netConversionRate);

		//promo start

		BigDecimal netConvRate = new BigDecimal(""+netConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
		BigDecimal actualNetConvRate = new BigDecimal(""+netConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

		Logger.log("netConvRate :"+netConvRate +" actualNetConvRate :"+actualNetConvRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		txnObj.setConversionRateApplied(""+netConvRate);
		BigDecimal totalMaxCapping = new BigDecimal("0.00");
		BigDecimal promoValue = new BigDecimal("0.00");
		if(txnObj.isPromoApplicable())
		{
			if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() > 0)
			{
				for(Map.Entry map : txnObj.getPromoMap().entrySet())
				{
					PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();

					if("EP".equalsIgnoreCase(promoDto.getPromoType()))
					{
						if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
						{
							if(null != promoDto.getPromoValue())
							{
								 promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

								if(outwardFlag.equals("Y"))
								{
									 netConvRate = netConvRate.subtract(promoValue);
								}
								else
								{
									 netConvRate = netConvRate.add(promoValue);
								}
							}
						}
						else // for P - percentage
						{
							if(null != promoDto.getPromoValue())
							{
								BigDecimal staticValue = new BigDecimal("1").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

								promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(4, txnObj.getExRateRoundingOption());// for percentage less than 1

								if(outwardFlag.equals("Y"))
								{
									BigDecimal extraValue  = actualNetConvRate.subtract(netConvRate);

									promoValue = staticValue.subtract(promoValue);

									if(Double.parseDouble(""+extraValue) > 0)
									{
										netConvRate = extraValue.subtract(actualNetConvRate.multiply(promoValue));
									}
									else
									{
										netConvRate = netConvRate.multiply(promoValue);
									}
								}
								else
								{
									BigDecimal extraValue  = netConvRate.subtract(actualNetConvRate);

									promoValue = staticValue.add(promoValue);

									if(Double.parseDouble(""+extraValue) > 0)
									{
										netConvRate = extraValue.add(actualNetConvRate.multiply(promoValue));
									}
									else
									{
										netConvRate = netConvRate.multiply(promoValue);
									}
								}
							}
						}

						if(promoDto.isCappingApplicable())
						{
							totalMaxCapping = totalMaxCapping.add(new BigDecimal(promoDto.getMaxCapping()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption()));
							txnObj.setCappingCurrency(promoDto.getCappingCurrency());
						}
					}
				}
			}
		}
		Logger.log("netConvRate :"+netConvRate + " totalMaxCapping :"+totalMaxCapping+ " promoValue :"+promoValue, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		//promo end

		netConversionRate = Double.parseDouble(""+netConvRate);

		tempNetConversionRate = netConversionRate + "";

		netConversionRate = Double.parseDouble(tempNetConversionRate);

		netConvRate = new BigDecimal(tempNetConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

		Logger.log("netConvRate :"+netConvRate+": netConversionRate :"+netConversionRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		BigDecimal netTxnAmt = new BigDecimal(""+netTransactionAmt).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

		BigDecimal bigDestinationAmt;
		BigDecimal netbigDestinationAmt;

		if(outwardFlag.equals("Y"))
		{
			bigDestinationAmt = netTxnAmt.divide(netConvRate, txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			netbigDestinationAmt = netTxnAmt.divide(actualNetConvRate, txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
		}
		else
		{
			bigDestinationAmt = netTxnAmt.multiply(netConvRate);
			netbigDestinationAmt = netTxnAmt.multiply(actualNetConvRate);
		}

		destinationAmt = Double.parseDouble(""+bigDestinationAmt);

		Logger.log("destinationAmt(cal) : "+destinationAmt + " : " + netTxnAmt + " : " + bigDestinationAmt + " : " + txnObj.getDestAmtDecimals() + " : " + txnObj.getRoundingOption(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG, txnObj.getSendGroupId());

		bigDestinationAmt = bigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
		netbigDestinationAmt = netbigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

		//max benefit capping logic
		if(txnObj.isCappingApplicable() && totalMaxCapping.doubleValue() > 0)
		{
			BigDecimal bigTotalMaxCapping  =  totalMaxCapping.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

			BigDecimal benefit = bigDestinationAmt.subtract(netbigDestinationAmt);

			if(benefit.doubleValue() > 0 && benefit.doubleValue() > bigTotalMaxCapping.doubleValue())
			{
				bigDestinationAmt = netbigDestinationAmt.add(bigTotalMaxCapping);
				txnObj.setDisplayCapping(true);
			}

			BigDecimal maxSendAmountPromo = totalMaxCapping.divide(promoValue,txnObj.getSendAmtDecimals(), RoundingMode.valueOf(txnObj.getSendAmtRoundingOption()));

			Logger.log("maxSendAmountPromo : "+maxSendAmountPromo, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG, txnObj.getSendGroupId());

			if(maxSendAmountPromo.doubleValue() > 0)
			{
				txnObj.setMaxSendAmountPromo(""+maxSendAmountPromo);
			}
		}

		txnObj.setConversionRateApplied(""+netConversionRate);
		txnObj.setConversionRate(""+conversionRate);
		txnObj.setTotalSpread(""+totalSpread);
		txnObj.setCurrRateFlatPercFlag(""+flatPercFlag);
		txnObj.setTransactionDestinationAmount(""+bigDestinationAmt);
		txnObj.setNetConversionRate(""+netConversionRate);
		txnObj.setOutwardTransactionFlag(outwardFlag);
		txnObj.setOutwardFlag(outwardFlag);

		txnObj.setCurrencyRateDefine(true);

		txnObj.setIsGroupSpreadApplicable(isGroupSpreadApplicable);
		txnObj.setIsRGSpreadApplicable(isRGSpreadApplicable);
		txnObj.setIsMerchSpreadApplicable(isMearchSpreadApplicable);

		txnObj.setTotalMaxCapping(""+totalMaxCapping);

		if(null != rateCode && !"".equals(rateCode) && "FDB".equals((txnObj.getSendGroupId())))
		{
			txnObj.setTxnSessionId(rateCode);
		}

		//get interim currency rate
		if(null != txnObj.getInterimCountryCode() && !"".equals(txnObj.getInterimCountryCode()))
		{
			String interimConversionRate = txnObj.getSendInterimConversionRate();
			double interimSendAmount = 0.00;

			Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

			interimSendAmount = Double.parseDouble(interimConversionRate) * Double.parseDouble(""+txnObj.getTransactionAmount());

			Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+": interimSendAmount :"+interimSendAmount+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

			BigDecimal bigInterimSendAmt = new BigDecimal("" + interimSendAmount);
			bigInterimSendAmt = bigInterimSendAmt.setScale(4, txnObj.getSendAmtRoundingOption());

			txnObj.setInterimSendAmount("" + bigInterimSendAmt);
			txnObj.setInterimConversionRate("" + interimConversionRate);

			Logger.log("InterimSendAmount : [" + interimSendAmount + ", " + interimConversionRate + ", " +  txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

		}
		//get interim currency rate

		Logger.log(" Best Rate Currency Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Selected Processing Partner : " + bestProcessingPartner + "\n"
			+ "Total Partners Evaluated : " + result.size() + "\n"
			+ "Group Txn Spread : " + txnObj.getGroupTxnSpread() + "\n"
			+ "RG Txn Spread : " + txnObj.getRgTxnSpread() + "\n"
			+ "Txn Spread1 : " + txnObj.getTxnSpread1() + "\n"
			+ "Txn Spread2 : " + txnObj.getTxnSpread2() + "\n"
			+ "Merchant Txn Spread : " + txnObj.getMerchTxnSpread() + "\n"
			+ "Conversion Rate : " + txnObj.getConversionRate() + "\n"
			+ "Conversion Rate without promo : " + txnObj.getRateWithoutPromo() + "\n"
			+ "Net Conversion Rate : " + txnObj.getNetConversionRate() + "\n"
			+ "Flat Perc Flag : " + txnObj.getCurrRateFlatPercFlag() + "\n"
			+ "Total Spread : " + txnObj.getTotalSpread() + "\n"
			+ "Is Currency Rate Define : " + txnObj.isCurrencyRateDefine() + "\n"

			+ "IsGroupSpreadApplicable : " + txnObj.getIsGroupSpreadApplicable() + "\n"
			+ "IsRGSpreadApplicable : " + txnObj.getIsRGSpreadApplicable() + "\n"
			+ "IsMerchSpreadApplicable : " + txnObj.getIsMerchSpreadApplicable() + "\n"


			+ "Txn Dest Amt : " + txnObj.getTransactionDestinationAmount() + "\n"
			+ "Outward Flag : " + txnObj.getOutwardTransactionFlag() + "\n"
			+ "Conversion Rate Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Conversion Rate Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Conversion Rate Error Param : " + txnObj.getTxnErrParam() + "\n"
			, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj computeCurrencyRateBestRateBigDecimal(TransactionDataObj txnObj) {

		// ALN has its own best rate logic via getBranchExchangeRate("MAX") - fallback to existing method
		if("ALN".equals(txnObj.getSendGroupId()))
		{
			Logger.log("computeCurrencyRateBestRateBigDecimal ALN group - fallback to computeCurrencyRateBigDecimal()", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			return computeCurrencyRateBigDecimal(txnObj);
		}

		// Fixed conversion rate - fallback to existing method
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("computeCurrencyRateBestRateBigDecimal fixConversionRate defined - fallback to computeCurrencyRateBigDecimal()", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			return computeCurrencyRateBigDecimal(txnObj);
		}

		Logger.log("In computeCurrencyRateBestRateBigDecimal for :" + txnObj.getSendGroupId() + "-" + txnObj.getSendCountryCode() + "-" + txnObj.getSendCurrencyCode() + "-" + txnObj.getRecvCountryCode() + "-" + txnObj.getRecvCurrencyCode(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Get ALL partner rates (no PROCESSINGPARTNER filter)
		ArrayList result = getGroupConversionRateBestRate(txnObj);

		if(result == null || result.size() == 0)
		{
			currRateErrCode = "CRERR1001";
			currRateErrMsg = "Currency Rate Not Define.";
			Logger.log("Currency Rate not define (BestRateBigDecimal) for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode() + ", " + txnObj.getSendCurrencyCode() + ", " + txnObj.getRecvCountryCode() + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getSendRoleId() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(currRateErrCode);
				txnObj.setTxnErrMsg(currRateErrMsg);
				txnObj.setTxnErrParam(currRateErrParam);
			}
			return txnObj;
		}

		Logger.log("computeCurrencyRateBestRateBigDecimal total partner rows found : " + result.size() + " for groupId : " + txnObj.getSendGroupId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Best rate selection loop using BigDecimal
		BigDecimal bestNetRate = BigDecimal.ZERO;
		int bestIndex = -1;
		String bestProcessingPartner = "";
		StringBuffer allPartnerRatesLog = new StringBuffer();
		String savedMarketExchangeRate = txnObj.getMarketExchangeRate();

		for(int i = 0; i < result.size(); i++)
		{
			String[] temp = (String[])result.get(i);

			// Get conversionRate for this partner using BigDecimal
			BigDecimal tempConvRate = BigDecimal.ZERO;

			String tempMarketRate = savedMarketExchangeRate;
			if(tempMarketRate == null)
				tempMarketRate = temp[0];

			if(null != temp[15] && null != tempMarketRate)
			{
				BigDecimal lotRate = new BigDecimal(temp[15]);
				BigDecimal marketRate = new BigDecimal(tempMarketRate);
				if(lotRate.compareTo(marketRate) > 0)
					tempConvRate = marketRate;
				else
					tempConvRate = lotRate;
			}
			else if(null != temp[15])
				tempConvRate = new BigDecimal(temp[15]);
			else if(null != tempMarketRate)
				tempConvRate = new BigDecimal(tempMarketRate);
			else
				tempConvRate = new BigDecimal(temp[0]);

			// Get spreads for this partner using BigDecimal
			BigDecimal tempGroupSpread = new BigDecimal(temp[1]);
			String tempIsGroupSpreadApplicable = temp[2];
			BigDecimal tempRgSpread = new BigDecimal(temp[3]);
			String tempIsRGSpreadApplicable = temp[4];
			BigDecimal tempTxnSpread1 = new BigDecimal(temp[23]);
			BigDecimal tempTxnSpread2 = new BigDecimal(temp[24]);
			String tempFlatPercFlag = temp[6];
			String tempOutwardFlag = temp[12];
			String tempPartner = temp[26] == null ? "" : temp[26];

			// Calculate totalSpread for this partner using BigDecimal
			BigDecimal tempTotalSpread = BigDecimal.ZERO;

			if(tempIsGroupSpreadApplicable.equalsIgnoreCase("Y") || (tempIsGroupSpreadApplicable.trim().equalsIgnoreCase("") && tempGroupSpread.compareTo(BigDecimal.ZERO) > 0))
			{
				tempTotalSpread = tempTotalSpread.add(tempGroupSpread);
			}
			if(tempIsRGSpreadApplicable.equalsIgnoreCase("Y") || (tempIsRGSpreadApplicable.trim().equalsIgnoreCase("") && tempRgSpread.compareTo(BigDecimal.ZERO) > 0))
			{
				tempTotalSpread = tempTotalSpread.add(tempRgSpread);
			}
			if(tempTxnSpread1.compareTo(BigDecimal.ZERO) > 0)
			{
				tempTotalSpread = tempTotalSpread.add(tempTxnSpread1);
			}
			if(tempTxnSpread2.compareTo(BigDecimal.ZERO) > 0)
			{
				tempTotalSpread = tempTotalSpread.add(tempTxnSpread2);
			}

			// Calculate netRate for this partner using BigDecimal
			BigDecimal tempNetRate = BigDecimal.ZERO;

			if(tempFlatPercFlag.equals("F"))
			{
				if(tempOutwardFlag.equals("Y"))
				{
					tempNetRate = tempConvRate.add(tempTotalSpread);
				}
				else
				{
					tempNetRate = tempConvRate.subtract(tempTotalSpread);
				}
			}
			else
			{
				if(tempOutwardFlag.equals("Y"))
				{
					tempNetRate = tempConvRate.multiply((new BigDecimal("1")).add(tempTotalSpread));
				}
				else
				{
					tempNetRate = tempConvRate.multiply((new BigDecimal("1")).subtract(tempTotalSpread));
				}
			}

			// Log each partner rate
			allPartnerRatesLog.append("\n  Partner[" + i + "]: " + tempPartner + " | convRate:" + tempConvRate + " | totalSpread:" + tempTotalSpread + " | flatPercFlag:" + tempFlatPercFlag + " | outwardFlag:" + tempOutwardFlag + " | netRate:" + tempNetRate);

			// Compare to find best rate using BigDecimal compareTo
			if(bestIndex == -1)
			{
				bestNetRate = tempNetRate;
				bestIndex = i;
				bestProcessingPartner = tempPartner;
			}
			else
			{
				if(tempOutwardFlag.equals("Y"))
				{
					// Outward: lowest net rate is best for customer
					if(tempNetRate.compareTo(bestNetRate) < 0)
					{
						bestNetRate = tempNetRate;
						bestIndex = i;
						bestProcessingPartner = tempPartner;
					}
				}
				else
				{
					// Inward: highest net rate is best for customer
					if(tempNetRate.compareTo(bestNetRate) > 0)
					{
						bestNetRate = tempNetRate;
						bestIndex = i;
						bestProcessingPartner = tempPartner;
					}
				}
			}
		}

		// Log all partner rates and selected best
		Logger.log("computeCurrencyRateBestRateBigDecimal ALL PARTNER RATES:" + allPartnerRatesLog.toString() + "\n  SELECTED BEST -> Partner: " + bestProcessingPartner + " | bestNetRate: " + bestNetRate + " | bestIndex: " + bestIndex, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Use the winning row
		String[] temp = (String[])result.get(bestIndex);
		txnObj.setCurrencyRateDefine(true);

		// Set processingPartner on txnObj so downstream knows which partner won
		txnObj.setProcessingPartner(bestProcessingPartner);

		Logger.log("computeCurrencyRateBestRateBigDecimal selected processingPartner : " + bestProcessingPartner + " for groupId : " + txnObj.getSendGroupId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Set interim rate data from winning row
		if(null != temp[20] && !"".equals(temp[20]))
		{
			txnObj.setInterimCountryCode(temp[16]);
			txnObj.setInterimCurrencyCode(temp[17]);
			txnObj.setInterimConversionRate("" + temp[14]);
			txnObj.setSendInterimConversionRate("" + temp[13]);
		}
		else
		{
			txnObj.setInterimCountryCode("");
			txnObj.setInterimCurrencyCode("");
			txnObj.setInterimConversionRate("0");
			txnObj.setInterimSendAmount("0");
			txnObj.setSendInterimConversionRate("0");
		}

		// Set conversionRateBD from winning row using BD instance variable
		if(null == txnObj.getMarketExchangeRate())
			txnObj.setMarketExchangeRate(temp[0]);

		if(null != temp[15] && null != txnObj.getMarketExchangeRate())
		{
			BigDecimal lotRate = new BigDecimal(temp[15]);
			BigDecimal marketRate = new BigDecimal(txnObj.getMarketExchangeRate());
			if(lotRate.compareTo(marketRate) > 0)
				conversionRateBD = marketRate;
			else
				conversionRateBD = lotRate;
		}
		else if(null != temp[15])
			conversionRateBD = new BigDecimal(temp[15]);
		else if(null != txnObj.getMarketExchangeRate())
			conversionRateBD = new BigDecimal(txnObj.getMarketExchangeRate());
		else
			conversionRateBD = new BigDecimal(temp[0]);

		// Set BD instance variables from winning row
		groupTxnSpreadBD			= new BigDecimal(temp[1]);
		isGroupSpreadApplicable		= temp[2];
		rgTxnSpreadBD				= new BigDecimal(temp[3]);
		isRGSpreadApplicable		= temp[4];
		txnSpread1BD				= new BigDecimal(temp[23]);
		txnSpread2BD				= new BigDecimal(temp[24]);
		flatPercFlag				= temp[6];
		groupConvSpreadBD			= new BigDecimal(temp[7]);
		isGroupConvSpreadApplicable	= temp[8];
		rgConvSpreadBD				= new BigDecimal(temp[9]);
		isRGConvSpreadApplicable	= temp[10];
		outwardFlag					= temp[12];
		rateCode 					= temp[25] == null ? "" : temp[25];

		Logger.log("Currency Rate define (BestRateBigDecimal) for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode() + ", " + txnObj.getSendCurrencyCode() + ", " + txnObj.getRecvCountryCode() + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

		// Merchant spread query
		BigDecimal roundAmount_bd = new BigDecimal(txnObj.getTransactionAmount()).setScale(0, RoundingMode.CEILING);
		double roundAmount = roundAmount_bd.doubleValue();

		if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
		{
			ArrayList<Object> mParams		= new ArrayList<Object>();
			ArrayList<Integer> mParamTypes	= new ArrayList<Integer>();
			StringBuffer mQuery = new StringBuffer();
			ArrayList mResult = new ArrayList();

			mQuery.append(" SELECT								");
			mQuery.append("		merchTxnSpread,					");
			mQuery.append("		isMerchSpreadApplicable			");
			mQuery.append(" FROM 								");
			mQuery.append(" 		GroupMerchantChargesBreakUp		");
			mQuery.append(" WHERE 							");
			mQuery.append("			?						");
			mQuery.append(" BETWEEN rangeFrom AND rangeTo	");
			mQuery.append(" AND	groupId				= ?		");
			mQuery.append(" AND	recordStatus		= 'A'	");
			mQuery.append(" AND	sendCountryCode		= ?		");
			mQuery.append(" AND	sendCurrencyCode	= ?		");
			mQuery.append(" AND	recvCountryCode		= ?		");
			mQuery.append(" AND	recvCurrencyCode	= ?		");
			mQuery.append(" AND	sendModeCode		= ?		");
			mQuery.append(" AND	programCode			= ?		");
			mQuery.append(" AND	roleId				= ?		");
			mQuery.append(" AND	userId				= ?		");
			mQuery.append(" AND	isActive			= 'Y'	");

			mParams.add(roundAmount);
			mParamTypes.add(4);
			mParams.add(txnObj.getSendGroupId());
			mParamTypes.add(0);
			mParams.add(txnObj.getSendCountryCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getSendCurrencyCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getRecvCountryCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getRecvCurrencyCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getSendModeCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getProgramCode());
			mParamTypes.add(0);
			mParams.add(txnObj.getSendRoleId());
			mParamTypes.add(0);
			mParams.add(txnObj.getRecvUserId());
			mParamTypes.add(0);

			try
			{
				Logger.log("computeCurrencyRateBestRateBigDecimal Merchant query : " + mQuery +  "  \n params:  " + mParams, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
				mResult = repository.getRepositoryItems(mQuery, mParams, mParamTypes, txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in computeCurrencyRateBestRateBigDecimal Merchant GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
			}
			finally
			{
				mParams     = null;
				mParamTypes = null;
				mQuery = null;
			}

			if(mResult != null && mResult.size() > 0)
			{
				String[] mTemp	= (String [])mResult.get(0);

				merchTxnSpreadBD			= new BigDecimal(mTemp[0]);
				isMearchSpreadApplicable	= mTemp[1];
			}
		}

		// Apply spreads using BD instance variables
		netTransactionAmtBD = new BigDecimal("" + txnObj.getTransactionNetAmount()).setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

		totalSpreadBD = BigDecimal.ZERO;

		if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") &&  groupTxnSpreadBD.compareTo(BigDecimal.ZERO) > 0)) {

			totalSpreadBD = totalSpreadBD.add(groupTxnSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			txnObj.setGroupTxnSpread(""+groupTxnSpreadBD);
		}
		else
		{
			txnObj.setGroupTxnSpread("0");
		}

		if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  rgTxnSpreadBD.compareTo(BigDecimal.ZERO) > 0)) {

			totalSpreadBD = totalSpreadBD.add(rgTxnSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			txnObj.setRgTxnSpread(""+rgTxnSpreadBD);
		}
		else
		{
			txnObj.setRgTxnSpread("0");
		}

		if(txnSpread1BD.compareTo(BigDecimal.ZERO) > 0) {

			totalSpreadBD = totalSpreadBD.add(txnSpread1BD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			txnObj.setTxnSpread1(""+txnSpread1BD);
		}
		else
		{
			txnObj.setTxnSpread1("0");
		}

		if(txnSpread2BD.compareTo(BigDecimal.ZERO) > 0) {

			totalSpreadBD = totalSpreadBD.add(txnSpread2BD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			txnObj.setTxnSpread2(""+txnSpread2BD);
		}
		else
		{
			txnObj.setTxnSpread1("0");
		}

		if(isMearchSpreadApplicable.equalsIgnoreCase("Y")) {

			totalSpreadBD = totalSpreadBD.add(merchTxnSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			txnObj.setMerchTxnSpread(""+merchTxnSpreadBD);
		}
		else
		{
			txnObj.setMerchTxnSpread("0");
		}

		//promo start for spread waiver

		if(txnObj.isPromoApplicable())
		{
			if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
			{
				for(Map.Entry map : txnObj.getPromoMap().entrySet())
				{
					PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();

					if("SW".equalsIgnoreCase(promoDto.getPromoType()))
					{
						totalSpreadBD = new BigDecimal("" + "0.0").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
					}
				}
			}
		}

		//promo end for spread waiver

		Logger.log("In computeCurrencyRateBestRateBigDecimal() before calculation conversionRateBD :"+conversionRateBD+" totalSpreadBD:"+totalSpreadBD, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		// Calculate netConversionRate using BD instance variables (non-ALN logic)
		if(flatPercFlag.equals("F"))
		{
			if(outwardFlag.equals("Y"))
			{
				netConversionRateBD = new BigDecimal("" + conversionRateBD.add(totalSpreadBD)).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			}
			else
			{
				netConversionRateBD = new BigDecimal("" + conversionRateBD.subtract(totalSpreadBD)).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			}
		}
		else
		{
			if(outwardFlag.equals("Y"))
			{
				netConversionRateBD = conversionRateBD.multiply(totalSpreadBD.add(new BigDecimal(1))).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			}
			else
			{
				BigDecimal conversionRate_bd_local = new BigDecimal("" + conversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
				BigDecimal totalSpread_bd_local = new BigDecimal("" + totalSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

				Logger.log("before calculation conversionRateBD :"+conversionRate_bd_local+": totalSpreadBD :"+totalSpread_bd_local, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

				BigDecimal netConversionRate_bd_local = conversionRate_bd_local.multiply((new BigDecimal("1")).subtract(totalSpread_bd_local)).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

				netConversionRateBD = new BigDecimal("" + netConversionRate_bd_local).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

				Logger.log("after : netConversionRateBD :"+netConversionRateBD, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			}
		}

		Logger.log("after calculation netConversionRateBD :"+netConversionRateBD, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		//rate before applying extra rate promo
		txnObj.setRateWithoutPromo(""+netConversionRateBD);

		//promo start

		BigDecimal netConvRate = new BigDecimal(""+netConversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
		BigDecimal actualNetConvRate = new BigDecimal(""+netConversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

		Logger.log("netConvRate :"+netConvRate +" actualNetConvRate :"+actualNetConvRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		txnObj.setConversionRateApplied(""+netConvRate);
		BigDecimal totalMaxCapping = new BigDecimal("0.00");
		BigDecimal promoValue = new BigDecimal("0.00");
		if(txnObj.isPromoApplicable())
		{
			if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() > 0)
			{
				for(Map.Entry map : txnObj.getPromoMap().entrySet())
				{
					PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();

					if("EP".equalsIgnoreCase(promoDto.getPromoType()))
					{
						if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
						{
							if(null != promoDto.getPromoValue())
							{
								 promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

								if(outwardFlag.equals("Y"))
								{
									 netConvRate = netConvRate.subtract(promoValue);
								}
								else
								{
									 netConvRate = netConvRate.add(promoValue);
								}
							}
						}
						else // for P - percentage
						{
							if(null != promoDto.getPromoValue())
							{
								BigDecimal staticValue = new BigDecimal("1").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

								promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(4, txnObj.getExRateRoundingOption());// for percentage less than 1

								if(outwardFlag.equals("Y"))
								{
									BigDecimal extraValue  = actualNetConvRate.subtract(netConvRate);

									promoValue = staticValue.subtract(promoValue);

									if(extraValue.compareTo(BigDecimal.ZERO) > 0)
									{
										netConvRate = extraValue.subtract(actualNetConvRate.multiply(promoValue));
									}
									else
									{
										netConvRate = netConvRate.multiply(promoValue);
									}
								}
								else
								{
									BigDecimal extraValue  = netConvRate.subtract(actualNetConvRate);

									promoValue = staticValue.add(promoValue);

									if(extraValue.compareTo(BigDecimal.ZERO) > 0)
									{
										netConvRate = extraValue.add(actualNetConvRate.multiply(promoValue));
									}
									else
									{
										netConvRate = netConvRate.multiply(promoValue);
									}
								}
							}
						}

						if(promoDto.isCappingApplicable())
						{
							totalMaxCapping = totalMaxCapping.add(new BigDecimal(promoDto.getMaxCapping()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption()));
							txnObj.setCappingCurrency(promoDto.getCappingCurrency());
						}
					}
				}
			}
		}
		Logger.log("netConvRate :"+netConvRate + " totalMaxCapping :"+totalMaxCapping+ " promoValue :"+promoValue, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		//promo end

		netConversionRateBD = new BigDecimal(""+netConvRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

		String tempNetConversionRate = netConversionRateBD + "";

		netConversionRateBD = new BigDecimal(tempNetConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

		netConvRate = new BigDecimal(tempNetConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

		Logger.log("netConvRate :"+netConvRate+": netConversionRateBD :"+netConversionRateBD, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		BigDecimal netTxnAmt = new BigDecimal(""+netTransactionAmtBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

		BigDecimal bigDestinationAmt;

		if(outwardFlag.equals("Y"))
		{
			bigDestinationAmt = netTxnAmt.divide(netConvRate, txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
		}
		else
		{
			bigDestinationAmt = netTxnAmt.multiply(netConvRate);
		}

		destinationAmtBD = bigDestinationAmt;

		Logger.log("destinationAmtBD(cal) : "+destinationAmtBD + " : " + netTxnAmt + " : " + bigDestinationAmt + " : " + txnObj.getDestAmtDecimals() + " : " + txnObj.getRoundingOption(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG, txnObj.getSendGroupId());

		bigDestinationAmt = bigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

		//max benefit capping logic
		if(txnObj.isCappingApplicable() && totalMaxCapping.compareTo(BigDecimal.ZERO) > 0)
		{
			BigDecimal bigTotalMaxCapping  =  totalMaxCapping.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

			BigDecimal netbigDestinationAmt;
			if(outwardFlag.equals("Y"))
			{
				netbigDestinationAmt = netTxnAmt.divide(actualNetConvRate, txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			}
			else
			{
				netbigDestinationAmt = netTxnAmt.multiply(actualNetConvRate);
			}
			netbigDestinationAmt = netbigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());

			BigDecimal benefit = bigDestinationAmt.subtract(netbigDestinationAmt);

			if(benefit.compareTo(BigDecimal.ZERO) > 0 && benefit.compareTo(bigTotalMaxCapping) > 0)
			{
				bigDestinationAmt = netbigDestinationAmt.add(bigTotalMaxCapping);
				txnObj.setDisplayCapping(true);
			}

			BigDecimal maxSendAmountPromo = totalMaxCapping.divide(promoValue,txnObj.getSendAmtDecimals(), RoundingMode.valueOf(txnObj.getSendAmtRoundingOption()));

			Logger.log("maxSendAmountPromo : "+maxSendAmountPromo, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG, txnObj.getSendGroupId());

			if(maxSendAmountPromo.compareTo(BigDecimal.ZERO) > 0)
			{
				txnObj.setMaxSendAmountPromo(""+maxSendAmountPromo);
			}
		}

		txnObj.setConversionRateApplied(""+netConversionRateBD);
		txnObj.setConversionRate(""+conversionRateBD);
		txnObj.setTotalSpread(""+totalSpreadBD);
		txnObj.setCurrRateFlatPercFlag(""+flatPercFlag);
		txnObj.setTransactionDestinationAmount(""+bigDestinationAmt);
		txnObj.setNetConversionRate(""+netConversionRateBD);
		txnObj.setOutwardTransactionFlag(outwardFlag);
		txnObj.setOutwardFlag(outwardFlag);

		txnObj.setCurrencyRateDefine(true);

		txnObj.setIsGroupSpreadApplicable(isGroupSpreadApplicable);
		txnObj.setIsRGSpreadApplicable(isRGSpreadApplicable);
		txnObj.setIsMerchSpreadApplicable(isMearchSpreadApplicable);

		txnObj.setTotalMaxCapping(""+totalMaxCapping);

		if(null != rateCode && !"".equals(rateCode) && "FDB".equals((txnObj.getSendGroupId())))
		{
			txnObj.setTxnSessionId(rateCode);
		}

		//get interim currency rate
		if(null != txnObj.getInterimCountryCode() && !"".equals(txnObj.getInterimCountryCode()))
		{
			String interimConversionRate = txnObj.getSendInterimConversionRate();

			BigDecimal interimSendAmount = new BigDecimal("0.0");

			Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRateBD :"+netConversionRateBD+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

			interimSendAmount = new BigDecimal(""+(interimConversionRate)).multiply(new BigDecimal(""+txnObj.getTransactionAmount()));

			Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRateBD :"+netConversionRateBD+": interimSendAmount :"+interimSendAmount+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

			BigDecimal bigInterimSendAmt = new BigDecimal("" + interimSendAmount);
			bigInterimSendAmt = bigInterimSendAmt.setScale(4, txnObj.getSendAmtRoundingOption());

			txnObj.setInterimSendAmount("" + bigInterimSendAmt);
			txnObj.setInterimConversionRate("" + interimConversionRate);

			Logger.log("InterimSendAmount : [" + interimSendAmount + ", " + interimConversionRate + ", " +  txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

		}
		//get interim currency rate

		Logger.log(" BestRateBigDecimal Currency Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Selected Processing Partner : " + bestProcessingPartner + "\n"
			+ "Total Partners Evaluated : " + result.size() + "\n"
			+ "Group Txn Spread : " + txnObj.getGroupTxnSpread() + "\n"
			+ "RG Txn Spread : " + txnObj.getRgTxnSpread() + "\n"
			+ "Txn Spread1 : " + txnObj.getTxnSpread1() + "\n"
			+ "Txn Spread2 : " + txnObj.getTxnSpread2() + "\n"
			+ "Merchant Txn Spread : " + txnObj.getMerchTxnSpread() + "\n"
			+ "Conversion Rate : " + txnObj.getConversionRate() + "\n"
			+ "Conversion Rate without promo : " + txnObj.getRateWithoutPromo() + "\n"
			+ "Net Conversion Rate : " + txnObj.getNetConversionRate() + "\n"
			+ "Flat Perc Flag : " + txnObj.getCurrRateFlatPercFlag() + "\n"
			+ "Total Spread : " + txnObj.getTotalSpread() + "\n"
			+ "Is Currency Rate Define : " + txnObj.isCurrencyRateDefine() + "\n"

			+ "IsGroupSpreadApplicable : " + txnObj.getIsGroupSpreadApplicable() + "\n"
			+ "IsRGSpreadApplicable : " + txnObj.getIsRGSpreadApplicable() + "\n"
			+ "IsMerchSpreadApplicable : " + txnObj.getIsMerchSpreadApplicable() + "\n"


			+ "Txn Dest Amt : " + txnObj.getTransactionDestinationAmount() + "\n"
			+ "Outward Flag : " + txnObj.getOutwardTransactionFlag() + "\n"
			+ "Conversion Rate Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Conversion Rate Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Conversion Rate Error Param : " + txnObj.getTxnErrParam() + "\n"
			, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj getGroupConversionRate(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	

		txnObj.setCurrencyRateDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("Fixed Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
			txnObj.setCurrencyRateDefine(true);

			conversionRate				= Double.parseDouble(txnObj.getFixConversionRate());				
			groupTxnSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());		
			isGroupSpreadApplicable		= txnObj.getFixIsGroupSpreadApplicable();	
			rgTxnSpread					= Double.parseDouble(txnObj.getFixRgTxnSpread());		
			isRGSpreadApplicable		= txnObj.getFixIsRGSpreadApplicable();
			flatPercFlag				= txnObj.getFixCurrRateFlatPercFlag();	
			
			txnSpread1					= Double.parseDouble(txnObj.getFixTxnSpread1());	
			txnSpread2					= Double.parseDouble(txnObj.getFixTxnSpread2());	
			
			groupConvSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());			
			isGroupConvSpreadApplicable	= txnObj.getFixIsGroupSpreadApplicable();
			rgConvSpread				= Double.parseDouble(txnObj.getFixRgTxnSpread());						
			isRGConvSpreadApplicable	= txnObj.getFixIsRGSpreadApplicable();
			outwardFlag					= txnObj.getFixOutwardFlag();
			
			merchTxnSpread				= Double.parseDouble(txnObj.getFixMerchTxnSpread());		
			isMearchSpreadApplicable	= txnObj.getFixIsMerchSpreadApplicable();				
		}
		else
		{
			/*query.append(" SELECT								");  		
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
			query.append("		totalConvSpread,				"); 
			query.append("		outwardFlag						"); //12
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
			query.append(" AND	isActive			= 'Y'	");*/
			
			if(txnObj.getSendGroupId().equals("ALN") && (txnObj.getProcessingPartner() == null || txnObj.getProcessingPartner().equals("")))
			{
				result = getBranchExchangeRate("MAX",txnObj);
			}
			else
			{			
				query.append(" SELECT								");  		
				query.append("		a.conversionRate,				"); //0
				query.append("		a.groupTxnSpread,				"); 
				query.append("		a.isGroupSpreadApplicable,		"); 
				query.append("		a.rgTxnSpread,					"); 
				query.append("		a.isRGSpreadApplicable,			"); 
				query.append("		a.totalSpread,					"); //5
				query.append("		a.flatPercFlag,					"); 
				query.append("		a.groupConvSpread,				"); 
				query.append("		a.isGroupConvSpreadApplicable,	");  
				query.append("		a.rgConvSpread,					"); 
				query.append("		a.isRGConvSpreadApplicable,		"); //10
				query.append("		a.totalConvSpread,				"); 
				query.append("		a.outwardFlag,					"); //12
	
				query.append("		e.weightedBaseRate_S_I,			"); //13
				query.append("		e.weightedBaseRate_I_R,			"); //14
				query.append("		e.rate,							"); //15
				query.append("		e.interimCountryCode,			"); //16
				query.append("		e.interimCurrencyCode,			"); //17
				
				query.append("		f.liverate,						"); //18
				query.append("		f.dealBookingFlag,				"); //19
				query.append("		g.intCountryCode,				"); //20
				
				query.append("		a.interimSendconvRate,			"); //21
				query.append("		a.interimRecvconvRate,			"); //22
				query.append("		a.txnSpread1,					"); //23
				query.append("		a.txnSpread2,					"); //24
				query.append("		a.RateCode						"); //25
				query.append(" FROM 								"); 
				query.append(" 		GroupCurrencyRate a 																									");
				query.append(" 			LEFT JOIN GroupServices f ON a.groupId = f.groupId																	");
				query.append(" 			LEFT JOIN GrpCntCurRCntCurICntCur g ON a.groupId = g.groupId AND a.sendCountryCode = g.sendCountryCode AND a.sendCurrencyCode = g.sendCurrencyCode	" + 
						"			AND a.recvCountryCode = g.recvCountryCode AND a.recvCurrencyCode = g.recvCurrencyCode AND g.isActive = 'Y'				");
				query.append(" 			LEFT JOIN (SELECT b.groupId,b.sendCountryCode,b.sendCurrencyCode,b.recvCountryCode,b.recvCurrencyCode,				");
				query.append(" 				b.interimCountryCode,b.interimCurrencyCode,b.weightedBaseRate_S_I,b.weightedBaseRate_I_R,						");
				
				if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) 
					query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"RATE\"												");
				else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) 
					query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"rate\"												");
				else
					query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as 'Rate'													");
				
				query.append(" 			 FROM lotPosition b, agencyMaster c, GrpCntCurRCntCurICntCur d, GroupServices s										");
				query.append(" 			 	WHERE b.groupId = ?																								");
				query.append("				AND b.groupID = s.groupId			");
				query.append("				AND s.dealBookingFlag  = 'Y'		");
				query.append(" 			 	AND b.agencyId = ?																								");
				query.append(" 			 	AND b.sendCountryCode = ? AND b.sendCurrencyCode = ?															");
				query.append(" 			 	AND b.recvCountryCode = ? AND b.recvCurrencyCode = ?															");
				query.append(" 			 	AND b.agencyId = c.agencyId																						");
				query.append(" 			 	AND c.isActive ='Y'																								");
				query.append(" 			 	AND b.groupId = c.groupId																						");
				query.append(" 			 	AND b.sendCountryCode = d.sendCountryCode																		");
				query.append(" 			 	AND b.interimCountryCode = d.intCountryCode																		");
				query.append(" 			 	AND b.interimCurrencyCode = d.intCurrencyCode																	");
				query.append(" 			 	AND b.recvCountryCode = d.recvCountryCode																		");
				query.append(" 			 	AND b.recvCurrencyCode = d.recvCurrencyCode																		");
				query.append(" 			 	AND d.isActive = 'Y'																							");
				query.append(" 			 )e ON  a.groupId = e.groupId AND a.sendCountryCode = e.sendCountryCode AND a.sendCurrencyCode = e.sendCurrencyCode	");
				query.append(" 			 	AND a.recvCountryCode = e.recvCountryCode AND a.recvCurrencyCode = e.recvCurrencyCode							");
				query.append(" WHERE 								"); 
				query.append("			?							");
				query.append(" BETWEEN a.rangeFrom AND a.rangeTo	");
				query.append(" AND	a.groupId			= ?			"); 
				query.append(" AND	a.recordStatus		= 'A'		");
				query.append(" AND	a.sendCountryCode	= ?			");
				query.append(" AND	a.sendCurrencyCode	= ?			");
				query.append(" AND	a.recvCountryCode	= ?			");
				query.append(" AND	a.recvCurrencyCode	= ?			");
				query.append(" AND	a.sendModeCode		= ?			");
				query.append(" AND	a.programCode		= ?			");
				query.append(" AND	a.recvMode			= ?			");
				query.append(" AND	a.roleId			= ?			");
				query.append(" AND	a.isActive			= 'Y'		");
				
				if(null != txnObj.getProcessingPartner() && !"".equals(txnObj.getProcessingPartner()))
				{
					query.append(" AND	a.PROCESSINGPARTNER			= ?		");
				}
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getEntityId());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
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
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);
				params.add(txnObj.getReceiveModeCode());
				paramTypes.add(0);
				params.add(txnObj.getSendRoleId());
				paramTypes.add(0);
				
				if(null != txnObj.getProcessingPartner() && !"".equals(txnObj.getProcessingPartner()))
				{
					params.add(txnObj.getProcessingPartner());
					paramTypes.add(0);
				}
				
				try
				{			
					Logger.log("getGroupConversionRate GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
					result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupConversionRate GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}
				finally
				{
					params     = null;
					paramTypes = null;
					query = null;
				}
			}
	
			if(result != null && result.size() > 0)
			{
				Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
				
				String [] temp	= (String [])result.get(0);
				txnObj.setCurrencyRateDefine(true);
				
				Logger.log("LotPostion Rate Check weightedBaseRate_S_I :"+temp[13]+": weightedBaseRate_I_R :"+temp[14]+": Rate :"+temp[15]+": interimCountryCode :"+temp[16]+": interimCurrencyCode :"+temp[17]+": txnObj.getMarketExchangeRate() :" + txnObj.getMarketExchangeRate(), "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
				
				//if(null != temp[15])
				if(null != temp[20] && !"".equals(temp[20]))
				{
					txnObj.setInterimCountryCode(temp[16]);
					txnObj.setInterimCurrencyCode(temp[17]);
					txnObj.setInterimConversionRate("" + temp[14]);
					txnObj.setSendInterimConversionRate("" + temp[13]);
				}
				else
				{
					//might need to changes in proc if blank value is not accepted
					//setting interim rate and sendamt as 0 as it will be not be used in these cases
					txnObj.setInterimCountryCode("");
					txnObj.setInterimCurrencyCode("");
					txnObj.setInterimConversionRate("0");
					txnObj.setInterimSendAmount("0");
					txnObj.setSendInterimConversionRate("0");
				}
				
				//use in case of best rate as per deal
				if("IUK".equals(txnObj.getSendGroupId()))
				{
					txnObj.setLiveRateS(temp[21]);
					txnObj.setLiveRateI(temp[22]);
					txnObj.setDealRateS(temp[13]);
					txnObj.setDealRateI(temp[14]);
					setMinConversionRate(temp, txnObj.getDecimalValue());
				}
				else
				{
					if(null == txnObj.getMarketExchangeRate())
						txnObj.setMarketExchangeRate(temp[0]);
					
					if(null != temp[15] && null != txnObj.getMarketExchangeRate())
					{
						if(Double.parseDouble(temp[15]) > Double.parseDouble(txnObj.getMarketExchangeRate()))
							conversionRate		= Double.parseDouble(txnObj.getMarketExchangeRate());
						else
							conversionRate		= Double.parseDouble(temp[15]);
					}
					else if(null != temp[15])
						conversionRate			= Double.parseDouble(temp[15]);
					else if(null != txnObj.getMarketExchangeRate())
						conversionRate			= Double.parseDouble(txnObj.getMarketExchangeRate());
					else
						conversionRate			= Double.parseDouble(temp[0]);
				}
				
				groupTxnSpread				= Double.parseDouble(temp[1]);		
				isGroupSpreadApplicable		= temp[2];	
				rgTxnSpread					= Double.parseDouble(temp[3]);		
				isRGSpreadApplicable		= temp[4];
				//totalSpread					= Double.parseDouble(temp[5]);	
				txnSpread1					= Double.parseDouble(temp[23]);	
				txnSpread2					= Double.parseDouble(temp[24]);	
				flatPercFlag				= temp[6];	
				groupConvSpread				= Double.parseDouble(temp[7]);			
				isGroupConvSpreadApplicable	= temp[8];
				rgConvSpread				= Double.parseDouble(temp[9]);						
				isRGConvSpreadApplicable	= temp[10];
				//totalConvSpread				= Double.parseDouble(temp[11]);	
				outwardFlag					= temp[12];
				rateCode 					= temp[25] == null ? "" : temp[25];
				
				Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
	
				if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
				{
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					query = new StringBuffer();
					result = new ArrayList();
					
					query.append(" SELECT								");  		
					query.append("		merchTxnSpread,					"); 
					query.append("		isMerchSpreadApplicable			"); 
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
					params.add(txnObj.getSendRoleId());
					paramTypes.add(0);
					params.add(txnObj.getRecvUserId());
					paramTypes.add(0);
					//params.add(txnObj.getRecvLoginId());
					//paramTypes.add(0);
	
					try
					{			
						Logger.log("getGroupConversionRate Merchant GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
						result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in getGroupConversionRate Merchant GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,txnObj.getSendGroupId());
					}
					finally
					{
						params     = null;
						paramTypes = null;
						query = null;
					}
	
					if(result != null && result.size() > 0)
					{
						temp	= (String [])result.get(0);
	
						merchTxnSpread				= Double.parseDouble(temp[0]);		
						isMearchSpreadApplicable	= temp[1];	
					}
				}
			}
		}

		return txnObj;
	}

	public ArrayList getGroupConversionRateBestRate(TransactionDataObj txnObj) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);

		query.append(" SELECT								");
		query.append("		a.conversionRate,				"); //0
		query.append("		a.groupTxnSpread,				");
		query.append("		a.isGroupSpreadApplicable,		");
		query.append("		a.rgTxnSpread,					");
		query.append("		a.isRGSpreadApplicable,			");
		query.append("		a.totalSpread,					"); //5
		query.append("		a.flatPercFlag,					");
		query.append("		a.groupConvSpread,				");
		query.append("		a.isGroupConvSpreadApplicable,	");
		query.append("		a.rgConvSpread,					");
		query.append("		a.isRGConvSpreadApplicable,		"); //10
		query.append("		a.totalConvSpread,				");
		query.append("		a.outwardFlag,					"); //12

		query.append("		e.weightedBaseRate_S_I,			"); //13
		query.append("		e.weightedBaseRate_I_R,			"); //14
		query.append("		e.rate,							"); //15
		query.append("		e.interimCountryCode,			"); //16
		query.append("		e.interimCurrencyCode,			"); //17

		query.append("		f.liverate,						"); //18
		query.append("		f.dealBookingFlag,				"); //19
		query.append("		g.intCountryCode,				"); //20

		query.append("		a.interimSendconvRate,			"); //21
		query.append("		a.interimRecvconvRate,			"); //22
		query.append("		a.txnSpread1,					"); //23
		query.append("		a.txnSpread2,					"); //24
		query.append("		a.RateCode,						"); //25
		query.append("		a.PROCESSINGPARTNER				"); //26
		query.append(" FROM 								");
		query.append(" 		GroupCurrencyRate a 																									");
		query.append(" 			LEFT JOIN GroupServices f ON a.groupId = f.groupId																	");
		query.append(" 			LEFT JOIN GrpCntCurRCntCurICntCur g ON a.groupId = g.groupId AND a.sendCountryCode = g.sendCountryCode AND a.sendCurrencyCode = g.sendCurrencyCode	" +
				"			AND a.recvCountryCode = g.recvCountryCode AND a.recvCurrencyCode = g.recvCurrencyCode AND g.isActive = 'Y'				");
		query.append(" 			LEFT JOIN (SELECT b.groupId,b.sendCountryCode,b.sendCurrencyCode,b.recvCountryCode,b.recvCurrencyCode,				");
		query.append(" 				b.interimCountryCode,b.interimCurrencyCode,b.weightedBaseRate_S_I,b.weightedBaseRate_I_R,						");

		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
			query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"RATE\"												");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
			query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"rate\"												");
		else
			query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as 'Rate'													");

		query.append(" 			 FROM lotPosition b, agencyMaster c, GrpCntCurRCntCurICntCur d, GroupServices s										");
		query.append(" 			 	WHERE b.groupId = ?																								");
		query.append("				AND b.groupID = s.groupId			");
		query.append("				AND s.dealBookingFlag  = 'Y'		");
		query.append(" 			 	AND b.agencyId = ?																								");
		query.append(" 			 	AND b.sendCountryCode = ? AND b.sendCurrencyCode = ?															");
		query.append(" 			 	AND b.recvCountryCode = ? AND b.recvCurrencyCode = ?															");
		query.append(" 			 	AND b.agencyId = c.agencyId																						");
		query.append(" 			 	AND c.isActive ='Y'																								");
		query.append(" 			 	AND b.groupId = c.groupId																						");
		query.append(" 			 	AND b.sendCountryCode = d.sendCountryCode																		");
		query.append(" 			 	AND b.interimCountryCode = d.intCountryCode																		");
		query.append(" 			 	AND b.interimCurrencyCode = d.intCurrencyCode																	");
		query.append(" 			 	AND b.recvCountryCode = d.recvCountryCode																		");
		query.append(" 			 	AND b.recvCurrencyCode = d.recvCurrencyCode																		");
		query.append(" 			 	AND d.isActive = 'Y'																							");
		query.append(" 			 )e ON  a.groupId = e.groupId AND a.sendCountryCode = e.sendCountryCode AND a.sendCurrencyCode = e.sendCurrencyCode	");
		query.append(" 			 	AND a.recvCountryCode = e.recvCountryCode AND a.recvCurrencyCode = e.recvCurrencyCode							");
		query.append(" WHERE 								");
		query.append("			?							");
		query.append(" BETWEEN a.rangeFrom AND a.rangeTo	");
		query.append(" AND	a.groupId			= ?			");
		query.append(" AND	a.recordStatus		= 'A'		");
		query.append(" AND	a.sendCountryCode	= ?			");
		query.append(" AND	a.sendCurrencyCode	= ?			");
		query.append(" AND	a.recvCountryCode	= ?			");
		query.append(" AND	a.recvCurrencyCode	= ?			");
		query.append(" AND	a.sendModeCode		= ?			");
		query.append(" AND	a.programCode		= ?			");
		query.append(" AND	a.recvMode			= ?			");
		query.append(" AND	a.roleId			= ?			");
		query.append(" AND	a.isActive			= 'Y'		");

		// NO PROCESSINGPARTNER filter - get ALL partner rates

		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getEntityId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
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
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);

		try
		{
			Logger.log("getGroupConversionRateBestRate GroupCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes, txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupConversionRateBestRate GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		Logger.log("getGroupConversionRateBestRate result size : " + (result != null ? result.size() : 0) + " for groupId : " + txnObj.getSendGroupId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		return result;
	}

	public TransactionDataObj computeFixDestAmtCurrencyRate(TransactionDataObj txnObj) {
		
		txnObj = getHighestGroupConversionRate(txnObj);
		
		if(txnObj.isCurrencyRateDefine())
		{
			destinationAmt = Double.parseDouble(txnObj.getTransactionDestinationAmount());
			//Logger.log("destinationAmt(get) : "+destinationAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") &&  groupTxnSpread > 0.0)) {

				totalSpread += groupTxnSpread;
				txnObj.setGroupTxnSpread(""+groupTxnSpread);
			}
			else
			{
				txnObj.setGroupTxnSpread("0");
			}

			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  rgTxnSpread > 0.0)) {

				totalSpread += rgTxnSpread;
				txnObj.setRgTxnSpread(""+rgTxnSpread);
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}
			
			if(txnSpread1 > 0.0) {

				totalSpread += txnSpread1;
				txnObj.setTxnSpread1(""+txnSpread1);
			}
			else
			{
				txnObj.setTxnSpread1("0");
			}
			
			if(txnSpread2 > 0.0) {

				totalSpread += txnSpread2;
				txnObj.setTxnSpread2(""+txnSpread2);
			}
			else
			{
				txnObj.setTxnSpread2("0");
			}
			
			if(isMearchSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += merchTxnSpread;
				txnObj.setMerchTxnSpread(""+merchTxnSpread);
			}
			else
			{
				txnObj.setMerchTxnSpread("0");
			}
			
			DecimalFormat dfExRate = new DecimalFormat("#.00###");
			
			if(flatPercFlag.equals("F"))
			{
				if(outwardFlag.equals("Y"))
				{
					netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
				}
				else
				{
					netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
				}
			}
			else
			{
				if(outwardFlag.equals("Y"))
				{
					netConversionRate	= conversionRate * (1 + totalSpread);
				}
				else
				{
					netConversionRate	= conversionRate * (1 - totalSpread);
				}
			}
			
			String tempNetConversionRate = netConversionRate + "";

			if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > txnObj.getDecimalValue()){

				tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
			}

			netConversionRate = Double.parseDouble(tempNetConversionRate);
			
			
			//Final Destination Amount = (Transaction Amount - Fee Charged) * (Conversion Rate * (1 -  Total Spread)) - fircFee
			if(outwardFlag.equals("Y"))
			{
				netTransactionAmt		= (destinationAmt * netConversionRate);
			}
			else
			{				
				netTransactionAmt		= (destinationAmt / netConversionRate);
			}
			//Logger.log("netTransactionAmt(cal) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			BigDecimal bigNetTransactionAmt = new BigDecimal("" + netTransactionAmt);
			//Logger.log("bigNetTransactionAmt(bigdeci) : "+bigNetTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//bigNetTransactionAmt = bigNetTransactionAmt.setScale(2,BigDecimal.ROUND_UP);
			bigNetTransactionAmt = bigNetTransactionAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			
			//Logger.log("bigNetTransactionAmt(ROUND) : "+bigNetTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);

			txnObj.setConversionRate(""+conversionRate);
			txnObj.setTotalSpread(""+totalSpread);
			txnObj.setCurrRateFlatPercFlag(""+flatPercFlag);
			txnObj.setTransactionNetAmount(""+bigNetTransactionAmt);
			txnObj.setNetConversionRate(""+netConversionRate);
			txnObj.setOutwardTransactionFlag(outwardFlag);
			txnObj.setOutwardFlag(outwardFlag);
			
			txnObj.setCurrencyRateDefine(true);
			txnObj.setIsGroupSpreadApplicable(isGroupSpreadApplicable);
			txnObj.setIsRGSpreadApplicable(isRGSpreadApplicable);
			txnObj.setIsMerchSpreadApplicable(isMearchSpreadApplicable);
		}
		else
		{
			currRateErrCode = "CRERR1001";
			currRateErrMsg = "Currency Rate Not Define.";
			Logger.log("Currency Rate not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(currRateErrCode);
				txnObj.setTxnErrMsg(currRateErrMsg);
				txnObj.setTxnErrParam(currRateErrParam);
			}
		}				

		Logger.log("Fix Dest Currency Rate Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionNetAmount() + "\n"
			+ "Group Txn Spread : " + txnObj.getGroupTxnSpread() + "\n"
			+ "RG Txn Spread : " + txnObj.getRgTxnSpread() + "\n"
			+ "Txn Spread1 : " + txnObj.getTxnSpread1() + "\n"
			+ "Txn Spread2 : " + txnObj.getTxnSpread2() + "\n"
			+ "Merchant Txn Spread : " + txnObj.getMerchTxnSpread() + "\n"
			+ "Conversion Rate : " + txnObj.getConversionRate() + "\n"
			+ "Net Conversion Rate : " + txnObj.getNetConversionRate() + "\n"
			+ "Flat Perc Flag : " + txnObj.getCurrRateFlatPercFlag() + "\n"
			+ "Total Spread : " + txnObj.getTotalSpread() + "\n"
			+ "Is Currency Rate Define : " + txnObj.isCurrencyRateDefine() + "\n"
			+ "Txn Dest Amt : " + txnObj.getTransactionDestinationAmount() + "\n"	
			+ "Outward Flag : " + txnObj.getOutwardTransactionFlag() + "\n"	
			+ "CurrencyRate Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "CurrencyRate Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "CurrencyRate Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj getHighestGroupConversionRate(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	

		txnObj.setCurrencyRateDefine(false);
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("Fixed Highest Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
			txnObj.setCurrencyRateDefine(true);

			conversionRate				= Double.parseDouble(txnObj.getFixConversionRate());				
			groupTxnSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());		
			isGroupSpreadApplicable		= txnObj.getFixIsGroupSpreadApplicable();	
			rgTxnSpread					= Double.parseDouble(txnObj.getFixRgTxnSpread());		
			isRGSpreadApplicable		= txnObj.getFixIsRGSpreadApplicable();
			flatPercFlag				= txnObj.getFixCurrRateFlatPercFlag();	
			
			txnSpread1					= Double.parseDouble(txnObj.getFixTxnSpread1());	
			txnSpread2					= Double.parseDouble(txnObj.getFixTxnSpread2());	
			
			groupConvSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());			
			isGroupConvSpreadApplicable	= txnObj.getFixIsGroupSpreadApplicable();
			rgConvSpread				= Double.parseDouble(txnObj.getFixRgTxnSpread());						
			isRGConvSpreadApplicable	= txnObj.getFixIsRGSpreadApplicable();
			outwardFlag					= txnObj.getFixOutwardFlag();
			
			merchTxnSpread				= Double.parseDouble(txnObj.getFixMerchTxnSpread());		
			isMearchSpreadApplicable	= txnObj.getFixIsMerchSpreadApplicable();				
		}
		else
		{
			query.append(" SELECT								");  		
			query.append("		conversionRate,					"); 
			query.append("		groupTxnSpread,					"); 
			query.append("		isGroupSpreadApplicable,		"); 
			query.append("		rgTxnSpread,					"); 
			query.append("		isRGSpreadApplicable,			"); 
			query.append("		totalSpread,					"); 
			query.append("		flatPercFlag,					"); 
			query.append("		groupConvSpread,				"); 
			query.append("		isGroupConvSpreadApplicable,	");  
			query.append("		rgConvSpread,					"); 
			query.append("		isRGConvSpreadApplicable,		"); 
			query.append("		totalConvSpread,				"); 
			query.append("		outwardFlag,					"); //12
			query.append("		txnSpread1,						"); //13
			query.append("		txnSpread2						"); //14
			query.append(" FROM 								"); 
			query.append(" 		GroupCurrencyRate				"); 
			query.append(" WHERE 								"); 
			query.append("		groupId				= ?			"); 
			query.append(" AND	recordStatus		= 'A'		");
			query.append(" AND	sendCountryCode		= ?			");
			query.append(" AND	sendCurrencyCode	= ?			");
			query.append(" AND	recvCountryCode		= ?			");
			query.append(" AND	recvCurrencyCode	= ?			");
			query.append(" AND	sendModeCode		= ?			");
			query.append(" AND	programCode			= ?			");
			query.append(" AND	roleId				= ?			");
			query.append(" AND	isActive			= 'Y'		");
			query.append(" AND	totalSpread			= (			");
			query.append("		SELECT MAX(totalSpread)			");
			query.append("		FROM 							"); 
			query.append(" 			GroupCurrencyRate			"); 
			query.append("		WHERE 							"); 
			query.append("			groupId				= ?		"); 
			query.append("		AND	recordStatus		= 'A'	");
			query.append("		AND	sendCountryCode		= ?		");
			query.append("		AND	sendCurrencyCode	= ?		");
			query.append("		AND	recvCountryCode		= ?		");
			query.append("		AND	recvCurrencyCode	= ?		");
			query.append("		AND	sendModeCode		= ?		");
			query.append("		AND	programCode			= ?		");
			query.append("		AND	roleId				= ?		");
			query.append("		AND	isActive			= 'Y')	");
			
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
	
			try
			{			
				Logger.log("getHighestGroupConversionRate GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getHighestGroupConversionRate GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params    	 = null;
				paramTypes 	= null;
				query 		= null;
			}
	
			if(result != null && result.size() > 0)
			{
				Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
				
				String [] temp	= (String [])result.get(0);
				txnObj.setCurrencyRateDefine(true);
	
				conversionRate				= Double.parseDouble(temp[0]);				
				groupTxnSpread				= Double.parseDouble(temp[1]);		
				isGroupSpreadApplicable		= temp[2];	
				rgTxnSpread					= Double.parseDouble(temp[3]);		
				isRGSpreadApplicable		= temp[4];
				//totalSpread					= Double.parseDouble(temp[5]);			
				flatPercFlag				= temp[6];	
				groupConvSpread				= Double.parseDouble(temp[7]);			
				isGroupConvSpreadApplicable	= temp[8];
				rgConvSpread				= Double.parseDouble(temp[9]);						
				isRGConvSpreadApplicable	= temp[10];
				//totalConvSpread				= Double.parseDouble(temp[11]);
				outwardFlag					= temp[12];
				
				txnSpread1					= Double.parseDouble(temp[13] == null ? "0" : temp[13]);	
				txnSpread2					= Double.parseDouble(temp[14] == null ? "0" : temp[14]);	
				
				Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
	
				if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
				{
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					query = new StringBuffer();
					result = new ArrayList();
					
					query.append(" SELECT								");  		
					query.append("		merchTxnSpread,					"); 
					query.append("		isMerchSpreadApplicable			"); 
					query.append(" FROM 								"); 
					query.append(" 		GroupMerchantChargesBreakUp		"); 
					query.append(" WHERE 							"); 
					query.append("		groupId				= ?		"); 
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
					query.append(" AND	merchTxnSpread		= (			");
					query.append("		SELECT MAX(merchTxnSpread)		");
					query.append("		FROM 							"); 
					query.append(" 			GroupMerchantChargesBreakUp	"); 
					query.append("		WHERE 							"); 
					query.append("		groupId				= ?		"); 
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
					query.append(" AND	isMerchSpreadApplicable	= 'Y'	");
					query.append(" AND	isActive			= 'Y'	)	");
					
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
					params.add(txnObj.getRecvUserId());
					paramTypes.add(0);
					//params.add(txnObj.getRecvLoginId());
					//paramTypes.add(0);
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
					params.add(txnObj.getRecvUserId());
					paramTypes.add(0);
					//params.add(txnObj.getRecvLoginId());
					//paramTypes.add(0);
	
					try
					{			
						Logger.log("getHighestGroupConversionRate Merchant GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
						result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in getHighestGroupConversionRate Merchant GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,txnObj.getSendGroupId());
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
	
						merchTxnSpread				= Double.parseDouble(temp[0]);		
						isMearchSpreadApplicable	= temp[1];	
					}
				}
			}
		}

		return txnObj;
	}
	
	public ArrayList getGroupConversionRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode,String programCode, String sendAmount, String sendRoleId) {	
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	

		double amount		= Double.parseDouble("" + sendAmount);
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT								");  		
		query.append("		conversionRate,					"); 
		query.append("		groupTxnSpread,					"); 
		query.append("		isGroupSpreadApplicable,		"); 
		query.append("		rgTxnSpread,					"); 
		query.append("		isRGSpreadApplicable,			"); 
		query.append("		totalSpread,					"); 
		query.append("		flatPercFlag,					"); 
		query.append("		groupConvSpread,				"); 
		query.append("		isGroupConvSpreadApplicable,	");  
		query.append("		rgConvSpread,					"); 
		query.append("		isRGConvSpreadApplicable,		"); 
		query.append("		totalConvSpread,				"); 
		query.append("		txnSpread1,						");
		query.append("		txnSpread2,						");
		query.append("		PROCESSINGPARTNER				");//14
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
		params.add(sendGroupId);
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
			//Logger.log("getGroupConversionRate GroupExchangeRate query : " + query +  "  \n params:  " + params, "RGExchangeRate.java", "ExchangeRate", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupConversionRate GroupExchangeRate", "RGExchangeRate.java", "ExchangeRate", t, Logger.CRITICAL,sendGroupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getUserExchangeRateDetails(ArrayList grpCtryCurrencyInfo)
	{
		ArrayList exchangeRateResult				 = new ArrayList();
		ArrayList<Object> params		             = new ArrayList();
		ArrayList<Integer> paramTypes	             = new ArrayList();
		StringBuffer selectQry						 = new StringBuffer();

		
		selectQry.append("	SELECT													"); 				
		selectQry.append("		a.groupId,											"); //0
		selectQry.append("		a.loginId,											"); 
		selectQry.append("		a.userExRateId,										"); 
		selectQry.append("		a.sendRoleId,										"); 
		selectQry.append("		a.sendCountryCode,									"); 
		selectQry.append("		a.sendCurrencyCode,									"); //5
		selectQry.append("		a.recvCountryCode,									"); 
		selectQry.append("		a.recvCurrencyCode,									"); 
		selectQry.append("		a.sendModeCode,										"); 
		selectQry.append("		a.programCode,										"); 
		selectQry.append("		a.recvRoleId,										"); //10
		selectQry.append("		a.exchangeRate,										"); //11
		selectQry.append("		a.expiryDate,										"); 
		selectQry.append("		a.createdDate,										"); 
		selectQry.append("		a.createdBy,										"); 
		selectQry.append("		a.updatedBy,										");		
		selectQry.append("		b.conversionRate,									"); //16
		selectQry.append("		b.totalspread										"); //17
		selectQry.append("	FROM													"); 
		selectQry.append("		UserExchangeRate a,(								"); 
		
		if ("POSTGRE".equals(SQLRepository.getDatabaseType((String)grpCtryCurrencyInfo.get(1)))) {
		    selectQry.append("		SELECT conversionRate,totalspread				"); 
		} else {
		    selectQry.append("		SELECT TOP 1 conversionRate,totalspread			"); 
		} 
		
		selectQry.append("		FROM GroupCurrencyRate								"); 
		selectQry.append("	WHERE groupId = ?										"); 
		selectQry.append("		AND sendCountryCode =?								"); 
		selectQry.append("		AND sendCurrencyCode =?								"); 
		selectQry.append("		AND recvCountryCode =?								"); 
		selectQry.append("		AND recvCurrencyCode =?								");		 
		selectQry.append("		AND sendModeCode =?									");
		selectQry.append("		AND programCode =?									");	
		selectQry.append("		AND isActive = 'Y'									");	
		selectQry.append("		AND recordStatus = 'A'								"); 
		selectQry.append("		ORDER BY conversionRate desc , totalspread asc) b	"); 
		selectQry.append("	WHERE													"); 
		selectQry.append("			a.isActive='Y'									"); 
		selectQry.append("		AND a.groupId =?									"); 
		selectQry.append("		AND a.sendCountryCode =?							"); 
		selectQry.append("		AND a.sendCurrencyCode =?							"); 
		selectQry.append("		AND a.recvCountryCode =?							"); 
		selectQry.append("		AND a.recvCurrencyCode =?							");		 
		selectQry.append("		AND a.sendModeCode =?								");
		selectQry.append("		AND a.programCode =?								");		
		selectQry.append("		AND a.expiryDate >= " + rgUtil.convertDateFormat("CONVERT(VARCHAR,GETDATE(),102)",(String)grpCtryCurrencyInfo.get(1)) + " 	");		
		selectQry.append("		AND a.exchangeRate <= b.conversionRate				");		
		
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
		
		try 
		{
			exchangeRateResult = repository.getRepositoryItems(selectQry, params, paramTypes,(String)grpCtryCurrencyInfo.get(1));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getUserExchangeRateDetails", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(1));
		}
		finally
		{
			selectQry	= null;
			params		= null;
			paramTypes	= null;

		}
		return exchangeRateResult;
	}
	
	public ArrayList getBulkCurrencyRate(String groupId)
	{     
		ArrayList result			= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();

		try
		{
			insQry.append(" SELECT 										");
			insQry.append("		a.groupId,								");//0
			insQry.append("		a.sendCountryCode,						");//1
			insQry.append("		a.sendCurrencyCode,						");//2
			insQry.append("		a.recvCountryCode,  					");//3
			insQry.append("		a.recvCurrencyCode,						");//4
			insQry.append("		a.conversionRate,						");//5
			insQry.append("		a.sendModeCode,							");//6
			insQry.append("		a.recordStatus,							");//7
			insQry.append("		b.country as SendCountry,				");//8
			insQry.append("		c.country as RecvCountry				");//9
			insQry.append("	FROM										");
			insQry.append("		(SELECT GroupCurrencyRate.*,			");
			insQry.append("		ROW_NUMBER()							");
			insQry.append("	OVER(										");
			insQry.append("	PARTITION BY								");
			insQry.append("		sendCountryCode,						");
			insQry.append("		sendCurrencyCode,						");
			insQry.append("		recvCountryCode,						");
			insQry.append("		recvCurrencyCode						");
			insQry.append("	ORDER BY									");
			insQry.append("		sendModeCode)							");
			insQry.append("	AS											");
			insQry.append("		RN FROM GroupCurrencyRate)	a,			");
			insQry.append("		Country b,Country c						");
			insQry.append("	WHERE										");
			insQry.append("		RN = 1									");
			insQry.append("		AND groupId = ?							");
			insQry.append("		AND roleId = 2							");
			insQry.append("		AND recordStatus = 'A'					");
			insQry.append("		AND a.isActive  = 'Y'					");
			insQry.append("		AND a.sendCountryCode = b.countryCode	");
			insQry.append("		AND a.recvCountryCode = c.countryCode	");
			insQry.append("	ORDER BY									");
			insQry.append("		sendModeCode							");

			params.add(groupId);//groupId
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(insQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBulkCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBulkCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return result;
	}		
	
	public int groupCurrencyBulkModifyMaker(ArrayList bulkData)
	{    
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();		
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer insQry								= new StringBuffer();
		StringBuffer updQry 							= new StringBuffer();
		int insertResult    							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)bulkData.get(2));

		try
		{
			for(int x=0; x < bulkData.size(); x = x+7)
			{
				updQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updQry.append(" UPDATE GroupCurrencyRate		");
				updQry.append("	SET	conversionRate = ?,			");
				updQry.append("		updatedBy = ?,				");
				updQry.append("		updatedUlId = ?,			");
				updQry.append("		updatedDate = " + currentdatetime + "		");
				updQry.append(" WHERE							");
				updQry.append("		groupId = ?					");
				updQry.append("		and sendCountryCode = ?		");
				updQry.append("		and sendCurrencyCode = ?	");
				updQry.append("		and recvCountryCode = ?		");
				updQry.append("		and recvCurrencyCode = ?	");
				updQry.append("		and	recordStatus = 'U'		");
				
				params.add((String)bulkData.get(x+0));//newConvRate
				paramTypes.add(0);
				params.add((String)bulkData.get(x+1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);	
				params.add((String)bulkData.get(x+2));//grpId
				paramTypes.add(0);
				params.add((String)bulkData.get(x+3));//sndCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+4));//recCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+5));//sndCurrCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+6));//recCurrCode
				paramTypes.add(0);

				quries.add(updQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO  GroupCurrencyRate 			");
				insQry.append("		      (currRateId,					");//1
				insQry.append("		      groupId,						");//2
				insQry.append("		      recordStatus,					");//3
				insQry.append("		      sendCountryCode,				");//4
				insQry.append("		      sendCurrencyCode,				");//5
				insQry.append("		      recvCountryCode,				");//6
				insQry.append("		      recvCurrencyCode,				");//7
				insQry.append("		      sendModeCode,					");//8
				insQry.append("		      programCode,					");//9
				insQry.append("		      roleId,						");//10
				insQry.append("		      rangeFrom,					");//11
				insQry.append("		      rangeTo,						");//12
				insQry.append("		      conversionRate,				");//13
				insQry.append("		      groupTxnSpread,				");//14
				insQry.append("		      isGroupSpreadApplicable,		");//15
				insQry.append("		      rgTxnSpread,					");//16
				insQry.append("		      isRGSpreadApplicable,			");//17
				insQry.append("		      totalspread,					");//18
				insQry.append("		      flatPercFlag,					");//19
				insQry.append("		      groupConvSpread,				");//20
				insQry.append("		      isGroupConvSpreadApplicable,	");//21
				insQry.append("		      rgConvSpread,					");//22
				insQry.append("		      isRGConvSpreadApplicable,		");//23
				insQry.append("		      totalConvSpread,				");//24
				
				insQry.append("		      txnSpread1,					");//25
				insQry.append("		      txnSpread2,					");//26
				
				insQry.append("		      isActive,						");//27
				insQry.append("		      updatedBy,					");//28
				insQry.append("		      updatedUlId,					");//29
				insQry.append("		      updatedDate,					");//30
				insQry.append("		      outwardFlag, 					");
				insQry.append("		      rateCode,						");
				insQry.append("			  slabId, 						");
				insQry.append("			  processingPartner, 			");
				insQry.append("			  recvMode,						");
				insQry.append("			  rangeType,					");
				insQry.append("			  minRangeType,					");
				insQry.append("			  maxRangeType )				");//38
				insQry.append("		      (								");
				insQry.append("	SELECT 									");
				insQry.append("		      currRateId,					");//1
				insQry.append("		      groupId,						");//2
				insQry.append("		      'U',							");//3
				insQry.append("		      sendCountryCode,				");//4
				insQry.append("		      sendcurrencyCode,				");//5
				insQry.append("		      recvcountrycode,				");//6
				insQry.append("		      recvCurrencyCode,				");//7
				insQry.append("		      sendModeCode,					");//8
				insQry.append("		      programCode,					");//9
				insQry.append("		      roleid,						");//10
				insQry.append("		      rangefrom,					");//11
				insQry.append("		      rangeTo,						");//12
				insQry.append("		      ?,							");//13
				insQry.append("		      groupTxnSpread,				");//14
				insQry.append("		      isGroupSpreadApplicable,		");//15
				insQry.append("		      rgTxnSpread,					");//16
				insQry.append("		      isRGSpreadApplicable,			");//17
				insQry.append("		      totalspread,					");//18
				insQry.append("		      flatPercFlag,					");//19
				insQry.append("		      groupConvSpread,				");//20
				insQry.append("		      isGroupConvSpreadApplicable,	");//21
				insQry.append("		      rgConvSpread,					");//22
				insQry.append("		      isRGConvSpreadApplicable,		");//23
				insQry.append("		      totalConvSpread,				");//24
				insQry.append("		      txnSpread1,					");//25
				insQry.append("		      txnSpread2,					");//26
				insQry.append("		      isActive,						");//27
				insQry.append("		      ?,							");//28
				insQry.append("		      ?,							");//29
				insQry.append("		      " + currentdatetime + ",	");//30
				insQry.append("		      outwardFlag, 					");
				insQry.append("		      rateCode,						");
				insQry.append("			  slabId, 						");
				insQry.append("			  processingPartner, 			");
				insQry.append("			  recvMode,						");
				insQry.append("			  rangeType,					");
				insQry.append("			  minRangeType,					");
				insQry.append("			  maxRangeType					");//38
				insQry.append("	FROM									");
				insQry.append("			  GroupCurrencyRate				");
				insQry.append("	WHERE									");
				insQry.append("		      sendCountryCode = ?			");
				insQry.append("		 and  sendcurrencyCode = ?			");
				insQry.append("		 and  recvcountrycode = ?			");
				insQry.append("		 and  recvCurrencyCode = ?			");
				insQry.append("		 and  groupId = ?					");
				insQry.append("		 and  isActive = 'Y'				");
				insQry.append("		 and  currRateId not in (			");
				insQry.append("	SELECT 									");
				insQry.append("		      currRateId					");
				insQry.append("	FROM	  								");
				insQry.append("		      GroupCurrencyRate				");
				insQry.append("	WHERE									");
				insQry.append("		      recordStatus ='U'))			");
	
				params.add((String)bulkData.get(x+0));//newConvRate
				paramTypes.add(0);
				params.add((String)bulkData.get(x+1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)bulkData.get(x+3));//sndCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+4));//sendCurrCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+5));//recCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+6));//recCurrCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+2));//grpId
				paramTypes.add(0);
				
				quries.add(insQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
							
			}
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)bulkData.get(2));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in groupCurrencyBulkModifyMaker", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,(String)bulkData.get(2));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in groupCurrencyBulkModifyMaker", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,(String)bulkData.get(2));
			insertResult = -1;
		}
		finally
		{
			paramsList      = null;
			paramTypesList  = null;
			quries      = null;
			params      = null;
			paramTypes  = null;
			updQry      = null;
			insQry      = null;
		}

		return insertResult;
	}		

	public ArrayList getUserExchangeRateData(String groupId,String userId,String loginId,String roleId)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result=new ArrayList();

		StringBuffer query 				= new StringBuffer();		

		query.append(" SELECT									 ");
		query.append("      a.userExRateId,						 ");//0
		query.append("		a.sendCountryCode,					 ");//1
		query.append("		a.sendCurrencyCode,					 ");//2
		query.append("		a.exchangeRate,						 ");//3
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		TO_Date(a.expirydate,'YYYY-MM-DD HH24:MI:SS') expirydate, ");//4
		else
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),a.expiryDate,120)",groupId) + " expiryDate, ");//4
		
		query.append("		a.programCode,						 ");//5
		query.append("		c.sendModeDesc,						 ");//6
		query.append("		b.country,							 ");//7
		query.append("		e.currency,							 ");//8
		query.append("		a.isActive,							 ");//9
		query.append("		a.sendModeCode,						 ");//10
		query.append("		a.userFlag,							 ");//11	
		query.append("		a.recvCountryCode,					 ");//12	
		query.append("		a.recvCurrencyCode,					 ");//13
		query.append("		a.userId,							 ");//14
		query.append("		a.currentExchangeRate,				 ");//15
		query.append("		a.sendAmount						 ");//16
		query.append(" FROM										 ");
		query.append("		UserExchangeRate a,					 ");
		query.append("		Country b,							 ");
		query.append("		SendMode c,							 ");
		query.append("		Program d,							 ");
		query.append("		Currency e 							 ");
		query.append(" WHERE		 							 ");
		query.append("		a.sendCountryCode = b.countryCode    ");
		query.append("AND   a.sendCurrencyCode =e.currencyCode   ");
		query.append("AND   a.sendModeCode =c.sendModeCode       ");
		query.append("AND   a.programCode =d.programCode         ");
		query.append("AND   a.isActive 	  ='Y'        	 		 ");
		query.append("AND	groupId=?			                 ");
		query.append("AND	userId=?			                 ");
		//query.append("AND   loginId=?			                 ");
		query.append("AND   sendRoleId=?		                 ");
		query.append("ORDER BY a.createdDate DESC                ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		//params.add(loginId);
		//paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in myExchangeRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int addUserExchangeRate(ArrayList exchangeRateDetailsList)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;	
		int result                      = 1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exchangeRateDetailsList.get(0));
		try
		{
			insQry.append("	INSERT INTO  UserExchangeRate(	     ");	
			insQry.append("	 groupId,							 "); //1
			insQry.append("	 userId,							 "); //2
			insQry.append("	 loginId,							 "); //3
			insQry.append("	 sendRoleId,						 ");//4 
			insQry.append("	 sendCountryCode,					 "); //5
			insQry.append("	 sendCurrencyCode,					 "); //6
			insQry.append("	 recvCountryCode,					 "); //7
			insQry.append("	 recvCurrencyCode,					 "); //8
			insQry.append("	 sendModeCode,						 "); //9
			insQry.append("	 programCode,						 "); //10
			insQry.append("	 recvRoleId,						 "); //11
			insQry.append("	 exchangeRate,						 "); //12
			insQry.append("	 expiryDate,						 "); //13
			insQry.append("	 createdDate,						 "); //14
			insQry.append("	 createdBy,							 "); //15
			insQry.append("	 updatedDate,						 "); //16
			insQry.append("	 updatedBy,							 "); //17
			insQry.append("	 isActive,							 "); //18
			insQry.append("	 userFlag		    				 )"); //19		
			insQry.append("	 VALUES(							 "); //values
			insQry.append("	 ?,							         "); //1
			insQry.append("	 ?,							         "); //2
			insQry.append("	 ?,							         "); //3
			insQry.append("	 ?,							         "); //4
			insQry.append("	 ?,							         "); //5
			insQry.append("	 ?,							         "); //6
			insQry.append("	 ?,							         "); //7
			insQry.append("	 ?,							         "); //8
			insQry.append("	 ?,							         "); //9
			insQry.append("	 ?,							         "); //10
			insQry.append("	 ?,							         "); //11
			insQry.append("	 ?,							         "); //12
			insQry.append("	 ?,							         "); //13
			insQry.append("	 " + currentdatetime + ",	 "); //14
			insQry.append("	 ?,							         "); //15
			insQry.append("	 ?,							         "); //16
			insQry.append("	 ?,							         "); //17
			insQry.append("	 ?,									 "); //18
			insQry.append("	 ?							        )"); //19


			params.add(((String)exchangeRateDetailsList.get(0)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(1));
			paramTypes.add(0);
			params.add(((String)exchangeRateDetailsList.get(1)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(3));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(4));
			paramTypes.add(0);
			params.add(((String)exchangeRateDetailsList.get(5)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(6));
			paramTypes.add(0);
			params.add(((String)exchangeRateDetailsList.get(7)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(8));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(9));
			paramTypes.add(0);


			params.add(((String)exchangeRateDetailsList.get(10)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(11));
			paramTypes.add(0);
			params.add(((String)exchangeRateDetailsList.get(13)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(14));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(15));
			paramTypes.add(0);

			params.add((String)exchangeRateDetailsList.get(16));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(17));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(12));
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)exchangeRateDetailsList.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addExchangeRateDetailsAction", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,(String)exchangeRateDetailsList.get(0));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addExchangeRateDetailsAction", "GroupCurrencyRate.java", "CurrencyRate",t, Logger.CRITICAL, (String)exchangeRateDetailsList.get(0));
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

	public int userExchangeRateisActiveStatusUpdate(String groupId,String userId, String userExRateId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
	    int updateResult		        = -1;
		
	    String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try
		{
			updQry.append(" UPDATE UserExchangeRate SET					");
			updQry.append("			isActive='N',						");
			updQry.append("			updatedBy = ?,						");
			updQry.append("			updatedDate = "+currentdatetime+",	");
			updQry.append("			updatedUlId = ?						");
			updQry.append(" WHERE	userExRateId = ?					");
			updQry.append(" AND 	groupId = ?		        			");
			updQry.append(" AND 	userId = ?		        			");	
			updQry.append(" AND 	isActive = 'Y'		    			");	

			params.add(userId);
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add(userExRateId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,((String)groupId));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in exchangeRateStatusUpdate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
				updateResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in exchangeRateStatusUpdate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}		
		return updateResult;
	}

	public ArrayList getUserExchangeRateDataForReport(ArrayList exchangeRateInfoList)
		{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result=new ArrayList();
		String groupId =  (String)exchangeRateInfoList.get(0);
		StringBuffer query 				= new StringBuffer();		
		
		query.append(" SELECT									 ");
		query.append("      userExRateId,						 ");//1
		query.append("		groupId,							 ");//2
		query.append("		userId,								 ");//3
		query.append("		loginId,							 ");//4
		query.append("		sendRoleId,						     ");//5
		query.append("		sendCountryCode,					 ");//6
		query.append("		sendCurrencyCode,					 ");//7
		query.append("		recvCountryCode,					 ");//8
		query.append("		recvCountryCode,					 ");//9
		query.append("		sendModeCode,						 ");//10
		query.append("		programCode,						 ");//10
		query.append("		recvRoleId,						     ");//10
		query.append("		exchangeRate,					     ");//11
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),expiryDate,120)",groupId) + " expiryDate, ");//5
		query.append("		createdDate,						 ");//13
		query.append("		createdBy,						     ");//14
		query.append("		updatedDate,					     ");//15
		query.append("		updatedBy,						     ");//16
		query.append("		isActive						     ");//17

		query.append(" FROM										 ");
		query.append("		UserExchangeRate 					 ");
		query.append(" WHERE		 							 ");
		query.append("		groupId=?							 ");
		query.append("AND	sendCountryCode=?					 ");
		query.append("AND   sendCurrencyCode=?					 ");
		query.append("AND   sendModeCode=?						 ");
		query.append("AND   recvCountryCode=?					 ");
		query.append("AND	recvCurrencyCode=?			         ");
		
		if(!((String)exchangeRateInfoList.get(6)).equals(""))
		{
			query.append("AND	exchangeRate> ?						 ");		
		}

		if(!((String)exchangeRateInfoList.get(7)).equals(""))
		{
			query.append("AND   isActive=?						");		
		}

		query.append("AND   expiryDate							");
		query.append("BETWEEN									");
		query.append("" + rgUtil.convertDateFormat("CONVERT(VARCHAR,?,105)",groupId) + " ");
		query.append("AND										");
		query.append("" + rgUtil.convertDateFormat("CONVERT(VARCHAR,?,105)",groupId) + " ");

		params.add(exchangeRateInfoList.get(0));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(1));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(2));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(3));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(4));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(5));
		paramTypes.add(0);

		if(!((String)exchangeRateInfoList.get(6)).equals(""))
		{		
		params.add(exchangeRateInfoList.get(6));
		paramTypes.add(0);
		}

		if(!((String)exchangeRateInfoList.get(7)).equals(""))
		{		
		params.add(exchangeRateInfoList.get(7));
		paramTypes.add(0);
		}

		params.add(exchangeRateInfoList.get(8));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(9));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)exchangeRateInfoList.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExchangeRateDataForReport", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)exchangeRateInfoList.get(0));
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList<String []> getExchangeRate(String groupId,String sendModeCode,String programCode)
	{
		StringBuffer query				= new  StringBuffer();
		ArrayList<String []> result		= new  ArrayList<String []>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT                      	  							 ");
		query.append("     	sendCountryCode,      								 "); //0
		query.append("     	sendCurrencyCode,     								 "); //1
		query.append("     	recvCountryCode,      								 "); //2
		query.append("     	recvCurrencyCode,     								 "); //3
		query.append("     	conversionRate,       								 "); //4
		query.append("     	totalspread,           								 "); //5
		query.append("  " + rgUtil.convertDateFormat("CONVERT(VARCHAR(20), updatedDate, 113)",groupId) + ",	 ");
		query.append("     	programCode,       							  	 	 "); //7
		query.append("     	flatPercFlag,	           							 "); //8
		query.append("     	outwardFlag								           	 "); //9
		query.append(" FROM                    		  							 ");
		query.append("		(SELECT                       						 ");
		query.append("			a.*,											 ");
		query.append("          ROW_NUMBER()   		  							 ");
		query.append("				OVER (PARTITION BY                       	 ");
		query.append("					sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode			 			 ");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("					ORDER BY CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) DESC ");
		else
			query.append("					ORDER BY CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) DESC ");
		
		query.append("		) As RN												 ");
		query.append("		FROM                      					 		 ");
		query.append("			GroupCurrencyRate a,Country b, GroupCntCurSendModeProgram c	 ");
		query.append("		WHERE							  					 ");
		query.append("			a.sendCountryCode = b.countryCode				 ");

		query.append("	AND a.sendCountryCode = c.countryCode 					 ");	
		query.append("	AND a.groupId  = c.groupId								 ");
		query.append("	AND a.sendCurrencyCode = c.currencyCode					 ");		
		query.append("	AND a.sendModeCode = c.sendModeCode						 ");
		query.append("	AND a.programCode = c.programCode						 ");
		query.append("	AND c.isActive = 'Y'									 ");

		query.append("		AND a.groupId = ?                  					 ");
		
		if(!sendModeCode.equals(""))
			query.append("		AND a.sendModeCode = ?							 ");
		
		query.append("		AND a.programCode = ?									 ");
		query.append("		AND a.isActive ='Y' 								 ");
		query.append("		AND b.isActive ='Y' 								 ");
		query.append("		AND recordStatus = 'A'      						 ");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		)  currRate						 		 			 ");
		else
			query.append("		) As currRate						 		 		 ");
		
		query.append(" WHERE							  						 ");
		query.append("		RN=1							  					 ");
		query.append("		ORDER BY sendModeCode							  	 ");

		params.add(groupId);
		paramTypes.add(0);
		if(!sendModeCode.equals(""))
		{
			params.add(sendModeCode);
			paramTypes.add(0);
		}
		
		params.add(programCode);
		paramTypes.add(0);

		try	
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("getExchangeRate :: query : " + query + "\n params : " + params + "\n result : " + result.size(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("ERROR IN getExchangeRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
		}

		return result;
	}
	
//  public ArrayList getUSDSenderExchangeRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String minMax, String sendRoleId)
	public ArrayList getUSDSenderExchangeRate(ArrayList data)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String) data.get(0))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String) data.get(0))))
			query.append(" SELECT							");
		else
			query.append(" SELECT TOP 1						");
		
		query.append("		interimSendconvRate						");	//0 
		query.append("		, interimRecvconvRate					"); //1
		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate				"); 
		query.append(" WHERE 							"); 
		query.append(" 		groupId				= ?		"); 
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	recordStatus		= 'A'	");
		if("ALN".equals((String)data.get(0)))
		{
			query.append(" AND	isActive			= 'Y'   ");
			query.append(" AND	recvMode			= ?		");		
			query.append(" AND  PROCESSINGPARTNER	= ? 	");
		}
		query.append(" ORDER BY							");
			
		if("ORACLE".equals(SQLRepository.getDatabaseType((String) data.get(0))))
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END DESC	");
			
			query.append("  FETCH FIRST 1 rows only  ");			
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) data.get(0))))
		{
		    query.append(" CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END ASC, ");
		    query.append(" CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END DESC ");
		    query.append(" LIMIT 1 ");
		}
		else
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) END DESC	");
		}
		
/*		params.add(sendGroupId);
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
		params.add(minMax);
		paramTypes.add(0);
		params.add(minMax);
		paramTypes.add(0);  */
		
		params.add((String) data.get(0));  // sendGroupId
		paramTypes.add(0);
		params.add((String) data.get(1));  // sendCountryCode
		paramTypes.add(0);
		params.add((String) data.get(2));  // sendCurrencyCode
		paramTypes.add(0);
		params.add((String) data.get(3));  // recvCountryCode
		paramTypes.add(0);
		params.add((String) data.get(4));  // recvCurrencyCode
		paramTypes.add(0);
		params.add((String) data.get(13));  // sendModeCode
		paramTypes.add(0);
		params.add((String) data.get(10)); // programCode
		paramTypes.add(0);
		params.add((String) data.get(6));  // sendRoleId
		paramTypes.add(0);
		if("ALN".equals((String)data.get(0)))
		{
			params.add((String) data.get(5));  // recvMode 
			paramTypes.add(0);
			params.add((String) data.get(7));  // processingPartner
			paramTypes.add(0);	
		}
		params.add((String) data.get(14));                
		paramTypes.add(0);	
		params.add((String) data.get(14));               
		paramTypes.add(0);

		try
		{
			Logger.log("\n***3914 getExchangeRate() query ALN : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, (String) data.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String) data.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExchangeRate GroupExchangeRate", "RGExchangeRate.java", "ExchangeRate", t, Logger.CRITICAL, (String) data.get(0));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	
	}
	
	public ArrayList getExchangeRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String minMax, String sendRoleId)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(sendGroupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(sendGroupId)))
			query.append(" SELECT							");
		else
			query.append(" SELECT TOP 1						");
		
		query.append("		conversionRate,					"); 
		query.append("		groupTxnSpread,					"); 
		query.append("		isGroupSpreadApplicable,		"); 
		query.append("		rgTxnSpread,					"); 
		query.append("		isRGSpreadApplicable,			"); 
		query.append("		totalSpread,					"); 
		query.append("		flatPercFlag,					"); 
		query.append("		groupConvSpread,				"); 
		query.append("		isGroupConvSpreadApplicable,	");  
		query.append("		rgConvSpread,					"); 
		query.append("		isRGConvSpreadApplicable,		"); 
		query.append("		totalConvSpread,				"); 
		query.append("		txnSpread1,						"); 
		query.append("		txnSpread2						"); 
		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate				"); 
		query.append(" WHERE 							"); 
		query.append(" 		groupId				= ?		"); 
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" ORDER BY							");
			
		if("ORACLE".equals(SQLRepository.getDatabaseType(sendGroupId)))
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END DESC	");
			
			query.append("  FETCH FIRST 1 rows only  ");			
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(sendGroupId)))
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END DESC	");
			
			query.append("  LIMIT 1  ");			
		}
		else
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) END DESC	");
		}
		
		params.add(sendGroupId);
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
		params.add(minMax);
		paramTypes.add(0);
		params.add(minMax);
		paramTypes.add(0);

		try
		{
			Logger.log("***\n 3926 getExchangeRate() query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, sendGroupId);
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExchangeRate GroupExchangeRate", "RGExchangeRate.java", "ExchangeRate", t, Logger.CRITICAL, sendGroupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getBranchExchangeRate(String minMax,TransactionDataObj txnObj)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		long agencyIdN=0,branchIdN=0;
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);
		
		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
			
			try
			{			
				Logger.log(" getBranchRateDetails txnObj.getEntityId() : " + txnObj.getEntityId() +  "  \n txnObj.getBranchId():  " + txnObj.getBranchId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
				
				if( !"".equals(txnObj.getEntityId()==null?"":txnObj.getEntityId()) && !"".equals(txnObj.getBranchId()==null?"":txnObj.getBranchId()) )
				{
					agencyIdN = Long.parseLong(txnObj.getEntityId()==null?"0":txnObj.getEntityId());
					branchIdN = Long.parseLong(txnObj.getBranchId()==null?"0":txnObj.getBranchId());
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getBranchRateDetails agencyid", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
			}
		}
	
		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())) || "POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
				query.append(" SELECT							");
			else
				query.append(" SELECT TOP 1						");
		query.append("      conversionRate,						");//0
		query.append("  	groupTxnSpread,						");//1
		query.append("  	isGroupSpreadApplicable,		 	");//2
		query.append("  	rgTxnSpread,					 	");//3
		query.append("  	isRGSpreadApplicable,			 	");//4
		query.append("  	totalSpread,					 	");//5
		query.append("  	flatPercFlag,					 	");//6
		query.append("  	groupConvSpread,				 	");//7
		query.append("  	isGroupConvSpreadApplicable,	  	");//8
		query.append("  	rgConvSpread,					 	");//9
		query.append("  	isRGConvSpreadApplicable,		 	");//10
		query.append("  	totalConvSpread,				 	");//11
		query.append("  	outwardFlag,					 	");//12
		
		query.append("  	0,					 	");//13	 - weightedBaseRate_S_I
		query.append("  	0,					 	");//14 - weightedBaseRate_I_R	
		query.append("  	conversionRate,					 	");//15  - Rate
		query.append("  	'',					 	");//16	 - interimCountryCode
		query.append("  	'',					 	");//17	 - interimCurrencyCode
		query.append("  	0,					 	");//18	 - liverate
		query.append("  	'',					 	");//19	 - dealBookingFlag
		query.append("  	'',					 	");//20	 - intCountryCode
		query.append("		0,			"); //21
		query.append("		0,			"); //22		
	
		query.append("		txnSpread1,							");//16 -23
		query.append("		txnSpread2,							");//17 -24
		query.append("		rangeType,							");//13 -25
		query.append("		minRangeType,						");//14 -26
		query.append("		maxRangeType						");//15 -27
	
		query.append("  FROM BranchCurrencyRate WHERE 			");
		
		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
		
			if(agencyIdN > 0 && branchIdN > 0){
				query.append("      agencyId = ?						");
				query.append("  AND branchId = ?	AND					");
			}
		}
		
		query.append("  	groupId	= ?						 	");
		query.append("  AND SLABID in ( 							");
		query.append("  (SELECT								  	");
		query.append("  	SLABID								");
		query.append("  FROM 								 	");
		query.append("  	GroupCurrencyRate				 	");
		query.append("  WHERE 							 		");
		query.append("  		?								");
		query.append("  BETWEEN rangeFrom AND rangeTo			");
		query.append("  AND	groupId				= ?			 	");
		query.append("  AND	recordStatus		= 'A'			");
		query.append("  AND	sendCountryCode		= ?				");
		query.append("  AND	sendCurrencyCode	= ?				");
		query.append("  AND	recvCountryCode		= ?				");
		query.append("  AND	recvCurrencyCode	= ?				");
		query.append("  AND	recvMode			= ?				");
		query.append("  AND	sendModeCode		= ?				");
		query.append("  AND	programCode			= ?				");
		query.append("  AND	roleId				= ?				");
		//query.append("  AND	processingPartner	= ?				");
		query.append("  AND	isActive			= 'Y'			");
		query.append("  	)	)								");
		query.append("  AND	isActive			= 'Y'			");
		query.append(" ORDER BY							");
			
		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END DESC	");

			query.append("  FETCH FIRST 1 rows only  ");
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END DESC	");

			query.append("  LIMIT 1  ");
		}
		else
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) END DESC	");
		}
	
		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
		
			if(agencyIdN > 0 && branchIdN > 0){
				params.add(txnObj.getEntityId());
				paramTypes.add(0);
				params.add(txnObj.getBranchId());
				paramTypes.add(0);
			}
		}
		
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
		params.add(minMax);
		paramTypes.add(0);
		params.add(minMax);
		paramTypes.add(0);
	
		try
		{			
			Logger.log("Branch getBranchRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBranchRateDetails GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
	
		if(result != null && result.size() > 0)
		{
			Logger.log("00Branch Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
		
			String [] temp	= (String [])result.get(0);
		
			txnObj.setBncConversionRate(temp[0] == null ? "0.0" : temp[0]);
			txnObj.setBncGroupTxnSpread(temp[1] == null ? "0.0" : temp[1]);
			txnObj.setBncIsGroupSpreadApplicable(temp[2] == null ? "N" : temp[2]);
			txnObj.setBncRgTxnSpread(temp[3] == null ? "0.0" : temp[3]);
			txnObj.setBncIsRGSpreadApplicable(temp[4] == null ? "N" : temp[4]);
			txnObj.setBncTotalspread(temp[5] == null ? "0.0" : temp[5]);
			txnObj.setBncRateFlatPercFlag(temp[6] == null ? "F" : temp[6]);
			txnObj.setBncGroupConvSpread(temp[7] == null ? "0.0" : temp[7]);
			txnObj.setBncIsGroupConvSpreadApplicable(temp[8] == null ? "N" : temp[8]);
			txnObj.setBncRgConvSpread(temp[9] == null ? "0.0" : temp[9]);
			txnObj.setBncIsRGConvSpreadApplicable(temp[01] == null ? "N" : temp[10]);
			txnObj.setBncTotalConvSpread(temp[11] == null ? "0.0" : temp[11]);
			txnObj.setBncOutwardFlag(temp[12] == null ? "N" : temp[12]);
		
			txnObj.setBncRangeType(temp[25] == null ? "" : temp[25]);
			txnObj.setBncMinRangeType(temp[26] == null ? "" : temp[26]);
			txnObj.setBncMaxRangeType(temp[27] == null ? "" : temp[27]);
		
			txnObj.setBncRateFlag(true);
	
		//Logger.log("Agency Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
	
		}
	
		return result;
	}
	
	public ArrayList getBranchExchangeRateForRev(String minMax,TransactionDataObj txnObj,String recvAmount)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		long agencyIdN=0,branchIdN=0;
		
		//double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double amount		= Double.parseDouble(recvAmount);
		double roundAmount	= Math.ceil(amount);
		
		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
			
			try
			{			
				Logger.log(" getBranchRateDetails txnObj.getEntityId() : " + txnObj.getEntityId() +  "  \n txnObj.getBranchId():  " + txnObj.getBranchId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
				
				if( !"".equals(txnObj.getEntityId()==null?"":txnObj.getEntityId()) && !"".equals(txnObj.getBranchId()==null?"":txnObj.getBranchId()) )
				{
					agencyIdN = Long.parseLong(txnObj.getEntityId()==null?"0":txnObj.getEntityId());
					branchIdN = Long.parseLong(txnObj.getBranchId()==null?"0":txnObj.getBranchId());
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getBranchRateDetails agencyid", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
			}
		}
	
		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())) || "POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
				query.append(" SELECT							");
			else
				query.append(" SELECT TOP 1						");
		query.append("      conversionRate,						");//0
		query.append("  	groupTxnSpread,						");//1
		query.append("  	isGroupSpreadApplicable,		 	");//2
		query.append("  	rgTxnSpread,					 	");//3
		query.append("  	isRGSpreadApplicable,			 	");//4
		query.append("  	totalSpread,					 	");//5
		query.append("  	flatPercFlag,					 	");//6
		query.append("  	groupConvSpread,				 	");//7
		query.append("  	isGroupConvSpreadApplicable,	  	");//8
		query.append("  	rgConvSpread,					 	");//9
		query.append("  	isRGConvSpreadApplicable,		 	");//10
		query.append("  	totalConvSpread,				 	");//11
		query.append("  	outwardFlag,					 	");//12
		
		query.append("  	0,					 	");//13	 - weightedBaseRate_S_I
		query.append("  	0,					 	");//14 - weightedBaseRate_I_R	
		query.append("  	conversionRate,					 	");//15  - Rate
		query.append("  	'',					 	");//16	 - interimCountryCode
		query.append("  	'',					 	");//17	 - interimCurrencyCode
		query.append("  	0,					 	");//18	 - liverate
		query.append("  	'',					 	");//19	 - dealBookingFlag
		query.append("  	'',					 	");//20	 - intCountryCode
		query.append("		0,			"); //21
		query.append("		0,			"); //22		
	
		query.append("		txnSpread1,							");//16 -23
		query.append("		txnSpread2,							");//17 -24
		query.append("		rangeType,							");//13 -25
		query.append("		minRangeType,						");//14 -26
		query.append("		maxRangeType						");//15 -27
	
		query.append("  FROM BranchCurrencyRate WHERE 			");
		
		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
		
			if(agencyIdN > 0 && branchIdN > 0){
				query.append("      agencyId = ?						");
				query.append("  AND branchId = ?	AND					");
			}
		}
		
		query.append("  	groupId	= ?						 	");
		query.append("  AND SLABID in ( 							");
		query.append("  (SELECT								  	");
		query.append("  	SLABID								");
		query.append("  FROM 								 	");
		query.append("  	GroupCurrencyRate				 	");
		query.append("  WHERE 							 		");
		//query.append("  		?								");
		//query.append("  BETWEEN rangeFrom AND rangeTo			");
		query.append("   (( ? BETWEEN rangefrom * conversionrate AND rangeto * conversionrate ) OR ( ? > rangeto * conversionrate ))			");
		query.append("  AND	groupId				= ?			 	");
		query.append("  AND	recordStatus		= 'A'			");
		query.append("  AND	sendCountryCode		= ?				");
		query.append("  AND	sendCurrencyCode	= ?				");
		query.append("  AND	recvCountryCode		= ?				");
		query.append("  AND	recvCurrencyCode	= ?				");
		query.append("  AND	recvMode			= ?				");
		query.append("  AND	sendModeCode		= ?				");
		query.append("  AND	programCode			= ?				");
		query.append("  AND	roleId				= ?				");
		//query.append("  AND	processingPartner	= ?				");
		query.append("  AND	isActive			= 'Y'			");
		query.append("  	)	)								");
		query.append("  AND	isActive			= 'Y'			");
		query.append(" ORDER BY							");
			
		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END DESC	");

			query.append("  FETCH FIRST 1 rows only  ");
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2) AS DECIMAL(12,5)) END DESC	");

			query.append("  LIMIT 1  ");
		}
		else
		{
			query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) END ASC,	");
			query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(12,5)) END DESC	");
		}
	
		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
		
			if(agencyIdN > 0 && branchIdN > 0){
				params.add(txnObj.getEntityId());
				paramTypes.add(0);
				params.add(txnObj.getBranchId());
				paramTypes.add(0);
			}
		}
		
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(roundAmount);
		paramTypes.add(4);	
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
		params.add(minMax);
		paramTypes.add(0);
		params.add(minMax);
		paramTypes.add(0);
	
		try
		{			
			Logger.log("Branch getBranchRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBranchRateDetails GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
	
		if(result != null && result.size() > 0)
		{
			Logger.log("Branch Currency Rate define for Rev : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
		
			String [] temp	= (String [])result.get(0);
		
			txnObj.setBncConversionRate(temp[0] == null ? "0.0" : temp[0]);
			txnObj.setBncGroupTxnSpread(temp[1] == null ? "0.0" : temp[1]);
			txnObj.setBncIsGroupSpreadApplicable(temp[2] == null ? "N" : temp[2]);
			txnObj.setBncRgTxnSpread(temp[3] == null ? "0.0" : temp[3]);
			txnObj.setBncIsRGSpreadApplicable(temp[4] == null ? "N" : temp[4]);
			txnObj.setBncTotalspread(temp[5] == null ? "0.0" : temp[5]);
			txnObj.setBncRateFlatPercFlag(temp[6] == null ? "F" : temp[6]);
			txnObj.setBncGroupConvSpread(temp[7] == null ? "0.0" : temp[7]);
			txnObj.setBncIsGroupConvSpreadApplicable(temp[8] == null ? "N" : temp[8]);
			txnObj.setBncRgConvSpread(temp[9] == null ? "0.0" : temp[9]);
			txnObj.setBncIsRGConvSpreadApplicable(temp[01] == null ? "N" : temp[10]);
			txnObj.setBncTotalConvSpread(temp[11] == null ? "0.0" : temp[11]);
			txnObj.setBncOutwardFlag(temp[12] == null ? "N" : temp[12]);
		
			txnObj.setBncRangeType(temp[25] == null ? "" : temp[25]);
			txnObj.setBncMinRangeType(temp[26] == null ? "" : temp[26]);
			txnObj.setBncMaxRangeType(temp[27] == null ? "" : temp[27]);
		
			txnObj.setBncRateFlag(true);
	
		//Logger.log("Agency Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
	
		}
	
		return result;
	}
	
	public ArrayList getCurrencyRateSlabDetails(ArrayList inputData)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		rangeFrom,					");
		query.append("		rangeTo,					");
		query.append("		conversionRate,				");
		query.append("		groupTxnSpread,				");
		query.append("		isGroupSpreadApplicable,	");
		query.append("		rgTxnSpread,				");
		query.append("		isRGSpreadApplicable,		");
		query.append("		totalSpread,				");
		query.append("		flatPercFlag,				");
		query.append("		groupConvSpread,			");
		query.append("		isGroupConvSpreadApplicable,");
		query.append("		rgConvSpread,				");
		query.append("		isRGConvSpreadApplicable,	");
		query.append("		totalConvSpread	,			");
		query.append("		txnSpread1,					");
		query.append("		txnSpread2					");
		query.append(" FROM								");
		query.append("		GroupCurrencyRate			");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND	sendCountryCode = ?			");
		query.append(" AND	sendCurrencyCode = ?		");
		query.append(" AND	recvCountryCode = ?			");
		query.append(" AND	recvCurrencyCode = ?		");
		query.append(" AND	sendModeCode = ?			");
		query.append(" AND	programCode = ?				");
		query.append(" AND	isActive = 'Y'				");
		query.append(" AND	roleId = 2					");
		query.append(" ORDER BY rangeFrom, rangeTo asc	");

		params.add((String)inputData.get(0));
		paramTypes.add(0);
		params.add((String)inputData.get(1));
		paramTypes.add(0);
		params.add((String)inputData.get(2));
		paramTypes.add(0);
		params.add((String)inputData.get(3));
		paramTypes.add(0);
		params.add((String)inputData.get(4));
		paramTypes.add(0);
		params.add((String)inputData.get(5));
		paramTypes.add(0);
		params.add((String)inputData.get(6));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)inputData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrencyRateSlabDetails", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)inputData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getGroupActiveSlabDetails(String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.currRateId,				");
		query.append("		a.groupId,					");
		query.append("		a.sendCountryCode,			");
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		a.sendModeCode,				");
		query.append("		a.programCode,				");
		query.append("		a.roleId,					");
		query.append("		a.rangeFrom,				");
		query.append("		a.rangeTo,					");
		query.append("		a.conversionRate,			");
		query.append("		a.groupTxnSpread,			");
		query.append("		a.isGroupSpreadApplicable,	");
		query.append("		a.rgTxnSpread,				");
		query.append("		a.isRGSpreadApplicable,		");
		query.append("		a.totalSpread,				");
		query.append("		a.flatPercFlag,				");
		query.append("		b.roleName,					");
		query.append("		b.roleType,					");
		query.append("		a.outwardFlag,				");
		query.append("		d.country,					");
		query.append("		a.txnSpread1,				");
		query.append("		a.txnSpread2				");
		query.append(" FROM								");
		query.append("		GroupCurrencyRate a,		");
		query.append("		role_mst b,					");
		query.append("		GroupCountryCurrency c,		");
		query.append("		Country d					");
		query.append(" WHERE							");
		query.append("		a.roleId = b.roleId			");
		query.append(" AND	a.sendCountryCode = c.countryCode	");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.groupId = c.groupId 		");
		query.append(" AND  c.isActive = 'Y'			");
		query.append(" AND	a.isActive = 'Y'			");
		query.append(" AND	d.isActive = 'Y'			");
		query.append(" AND	a.groupId  = ?				");
		query.append(" AND	a.recordStatus = 'A'		");
		query.append(" ORDER BY d.displayOrder, a.sendCountryCode, a.sendCurrencyCode, a.sendModeCode, a.programCode, a.roleId, a.rangeFrom	  ");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupActiveSlabDetails", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public int addExchangeRate(ArrayList exRateList)
	{   
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateList.get(0));

		try
		{
		
			for(int i=1;i<exRateList.size();i=i+4)
			{
				insQry		= new StringBuffer();		

				insQry.append(" INSERT INTO ExRateTracker 	");
				insQry.append("		(						");
				insQry.append("		comptCode,				");
				insQry.append("		comptName,				");
				insQry.append("		countryCode,			");
				insQry.append("		exchangeRate,			");
				insQry.append("		createdDate				");
				insQry.append("		)						");
				insQry.append("		VALUES (				");
				insQry.append("     ? ,						");
				insQry.append("     ? ,						");
				insQry.append("     ? ,						");
				insQry.append("     ? ,						");
				insQry.append("     " + currentdatetime + " 				");
				insQry.append("				)				");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					

				params.add((String)exRateList.get(i+0));
				paramTypes.add(0);
				params.add((String)exRateList.get(i+1));
				paramTypes.add(0);
				params.add((String)exRateList.get(i+2));
				paramTypes.add(0);
				params.add((String)exRateList.get(i+3));
				paramTypes.add(0);
		
				paramsList.add(params);
				paramTypesList.add(paramTypes);

			}		
			try 
			{
				//Logger.log("addExchangeRate : "+insQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)exRateList.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addExchangeRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)exRateList.get(0));

			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addExchangeRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)exRateList.get(0));

		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;			
		}

		return insertResult;
	}
	
	public ArrayList getLatestExRateList(ArrayList exRateList)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT											");
		query.append("		a.extId,									");
		query.append("		a.comptCode,								");
		query.append("		a.comptName,								");
		query.append("		a.countryCode,								");
		query.append("		a.exchangeRate,								");
		query.append("		a.createdDate								");
		query.append(" FROM												");
		query.append("		 ExRateTracker a						");
		query.append(" INNER JOIN										");
		query.append("		(											");
		query.append("			SELECT comptCode,						");
		query.append("				   MAX(createdDate)	 AS MaxDateTime ");
		query.append("			FROM   ExRateTracker					");
		query.append("			where countryCode = ?					");
		query.append("			GROUP BY comptCode						");
		query.append("		) b											");
		query.append("	ON  a.comptCode = b.comptCode					");
		query.append("	AND a.createdDate = b.MaxDateTime				");
		query.append("	WHERE a.countryCode = ?							");

		params.add((String)exRateList.get(0));
		paramTypes.add(0);
		params.add((String)exRateList.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, (String)exRateList.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLatestExRateList", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)exRateList.get(1));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	//Agent Module starts
	public TransactionDataObj computeAgentCurrencyRate(TransactionDataObj txnObj) 
	{
		Logger.log("\n***ALN Before getGroupAgentConversionRate result :", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
		txnObj = getGroupAgentConversionRate(txnObj);
		
		if(txnObj.getSendGroupId().equals("ALN"))
			Logger.log("In computeAgentCurrencyRate() txnObj.isCurrencyRateDefine() :"+txnObj.isCurrencyRateDefine() +" txnObj.getTransactionNetAmount() :"+txnObj.getTransactionNetAmount(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		
		if(txnObj.isCurrencyRateDefine())
		{
			Logger.log("isGroupSpreadApplicable :"+isGroupSpreadApplicable +" groupTxnSpread :"+groupTxnSpread+" totalSpread :" + totalSpread, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG, txnObj.getSendGroupId());

			
			netTransactionAmt = Double.parseDouble(txnObj.getTransactionNetAmount());			
			//Logger.log("netTransactionAmt(get) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().trim().equalsIgnoreCase("") &&  groupTxnSpread > 0.0)) {

				totalSpread += groupTxnSpread;
				txnObj.setGroupTxnSpread(""+new BigDecimal(""+groupTxnSpread));
			}
			else
			{
				txnObj.setGroupTxnSpread("0");
			}
			
			Logger.log("isRGSpreadApplicable :"+isRGSpreadApplicable +" rgTxnSpread :"+rgTxnSpread +" totalSpread : " + totalSpread, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG, txnObj.getSendGroupId());

			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  rgTxnSpread > 0.0)) {

				totalSpread += rgTxnSpread;
				txnObj.setRgTxnSpread(""+new BigDecimal(""+rgTxnSpread));
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}
			
			Logger.log("isMearchSpreadApplicable :"+isMearchSpreadApplicable +" merchTxnSpread :"+merchTxnSpread +" totalSpread : " + totalSpread, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG, txnObj.getSendGroupId());

			if(isMearchSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += merchTxnSpread;
				txnObj.setMerchTxnSpread(""+new BigDecimal(""+merchTxnSpread));
			}
			else
			{
				txnObj.setMerchTxnSpread("0");
			}
			
			if(txnSpread1 > 0.0) {

				totalSpread += txnSpread1;
				txnObj.setTxnSpread1(""+new BigDecimal(""+txnSpread1));
			}
			else
			{
				txnObj.setTxnSpread1("0");
			}
			
			if(txnSpread2 > 0.0) {

				totalSpread += txnSpread2;
				txnObj.setTxnSpread2(""+new BigDecimal(""+txnSpread2));
			}
			else
			{
				txnObj.setTxnSpread2("0");
			}
			
			DecimalFormat dfExRate = new DecimalFormat("#.00###");
			
			//promo start for spread waiver
			
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("SW".equalsIgnoreCase(promoDto.getPromoType()))
						{
							totalSpread = 0.0d;
						}
					}
				}
			}			
		
			//promo end for spread waiver
			
			if(txnObj.getSendGroupId().equals("ALN")) {
				
				if(flatPercFlag.equals("F"))
				{
					if(outwardFlag.equals("Y"))
					{
						//netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
						netConversionRate	= Double.parseDouble("" + conversionRate);
					}
					else
					{
						//netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate));
						netConversionRate	= Double.parseDouble("" + conversionRate);
					}
				}
				else
				{
					if(outwardFlag.equals("Y"))
					{
						//netConversionRate	= conversionRate * (1 + totalSpread);
						netConversionRate	= conversionRate * (1);
					}
					else
					{
						//netConversionRate	= conversionRate * (1 - totalSpread);
						netConversionRate	= conversionRate * (1);
						/*if(totalSpread >= 0)
						{
							netConversionRate = conversionRate + (conversionRate * (totalSpread * 0.01));
						}
						else
						{
							//kept in case if different logic required
							netConversionRate = conversionRate + (conversionRate * (totalSpread * 0.01));
						}*/
					}
				}
			}
			else //for diff group Id
			{
				if(flatPercFlag.equals("F"))
				{
					if(outwardFlag.equals("Y"))
					{
						netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
					}
					else
					{
						if(txnObj.getSendGroupId().equals("ALN"))
						{
							netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
						}
						else
						{
							if(totalSpread >= 0)
							{
								netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
							}
							else
							{
								//kept in case if different logic required
								netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
							}
						}
					}
				}
				else
				{
					if(outwardFlag.equals("Y"))
					{
						netConversionRate	= conversionRate * (1 + totalSpread);
					}
					else
					{
						netConversionRate	= conversionRate * (1 - totalSpread);
						/*if(totalSpread >= 0)
						{
							netConversionRate = conversionRate + (conversionRate * (totalSpread * 0.01));
						}
						else
						{
							//kept in case if different logic required
							netConversionRate = conversionRate + (conversionRate * (totalSpread * 0.01));
						}*/
					}
				}
			}
			
			if(txnObj.getSendGroupId().equals("ALN"))
				Logger.log("In computeAgentCurrencyRate() conversionRate :"+conversionRate+" :: totalSpread :"+totalSpread+ " :: netConversionRate :: "+netConversionRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

			String tempNetConversionRate = netConversionRate + "";

			if(txnObj.getSendGroupId().equals("ALN"))
				Logger.log("In computeAgentCurrencyRate() ** tempNetConversionRate "+tempNetConversionRate+" ::::: "+netConversionRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			
			/*if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > txnObj.getDecimalValue()){

				tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
			}

			netConversionRate = Double.parseDouble(tempNetConversionRate);	*/
		
			
			//rate before applying extra rate promo
			txnObj.setRateWithoutPromo(""+netConversionRate);	
			
			
			//promo start

			if(txnObj.getSendGroupId().equals("ALN"))
				Logger.log("In computeAgentCurrencyRate() (**) netConversionRate "+netConversionRate+" rateDecimal :"+txnObj.getExchnageRateDecimals()+" roudingOption :"+txnObj.getExRateRoundingOption()+" calculation :"+(new BigDecimal(""+netConversionRate).setScale(4, 0)), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			
			BigDecimal netConvRate = new BigDecimal(""+netConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
/*
			if(txnObj.getSendGroupId().equals("ALN"))
			{
				netConvRate = new BigDecimal(""+netConversionRate).setScale(4, 0);
			}
			else
			{
				netConvRate = new BigDecimal(""+netConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			}
		*/	

			if(txnObj.getSendGroupId().equals("ALN"))
				Logger.log("In computeAgentCurrencyRate() (**) netConvRate "+netConvRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			
			txnObj.setConversionRateApplied(""+netConvRate);
			
			BigDecimal totalMaxCapping = new BigDecimal("0.00");

			BigDecimal promoValue;
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() > 0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("EP".equalsIgnoreCase(promoDto.getPromoType()))
						{	
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									 promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
									 
									if(outwardFlag.equals("Y"))
									{
										//netConversionRate = (netConversionRate * 100) - (Double.parseDouble(promoDto.getPromoValue())* 100);
									
										 netConvRate = netConvRate.subtract(promoValue);
									}
									else
									{
										//netConversionRate = (netConversionRate * 100) + (Double.parseDouble(promoDto.getPromoValue())* 100);
										 netConvRate = netConvRate.add(promoValue);
									}
									
									//netConversionRate = netConversionRate / 100;
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									BigDecimal staticValue = new BigDecimal("1").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
									
									promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
									
									if(outwardFlag.equals("Y"))
									{
										
										//netConversionRate = netConversionRate * (1 - Double.parseDouble(promoDto.getPromoValue()));
										promoValue = staticValue.subtract(promoValue);
										netConvRate = netConvRate.multiply(promoValue);
									}
									else
									{
										// = netConversionRate * (1 + Double.parseDouble(promoDto.getPromoValue()));	
										
										promoValue = staticValue.add(promoValue);
										netConvRate = netConvRate.multiply(promoValue);
									}
								}
							}
							
							if(promoDto.isCappingApplicable())
							{	
								totalMaxCapping = totalMaxCapping.add(new BigDecimal(promoDto.getMaxCapping()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption()));
							}
						}
					}
				}
			}
			
			//promo end
			
			//Final Destination Amount = (Transaction Amount - Fee Charged) * (Conversion Rate * (1 -  Total Spread)) - fircFee
			//Logger.log("netTransactionAmt(before cal) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			Logger.log("***** netConversionRate(netConvRate) : "+netConvRate, "GroupCurrencyRate.jsp", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			
			netConversionRate = Double.parseDouble(""+netConvRate);
			
			tempNetConversionRate = netConversionRate + "";
			
			/*if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > txnObj.getDecimalValue()){

				tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
			}*/

			netConvRate = new BigDecimal(tempNetConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

			BigDecimal netTxnAmt = new BigDecimal(""+netTransactionAmt).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

			BigDecimal bigDestinationAmt;
			//Final Destination Amount = (Transaction Amount - Fee Charged) * (Conversion Rate * (1 -  Total Spread)) - fircFee
			//Logger.log("netTransactionAmt(before cal) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//Logger.log("netConversionRate(before cal) : "+netConversionRate, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			
			if(txnObj.getSendGroupId().equals("ALN"))
			{
				Logger.log("\n netTxnAmt(before Parse) : netTransactionAmt : "+netTransactionAmt+" :: netTxnAmt :"+netTxnAmt+" :: tempNetConversionRate :"+tempNetConversionRate+" : netConvRate : "+netConvRate, "GroupCurrencyRate.jsp", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			}
			
			if(outwardFlag.equals("Y"))
			{
				//destinationAmt		= (netTransactionAmt / netConversionRate);
				bigDestinationAmt = netTxnAmt.divide(netConvRate, txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			}
			else
			{
				bigDestinationAmt = netTxnAmt.multiply(netConvRate);
				//destinationAmt		= (netTransactionAmt * netConversionRate);
			}
			
			if(txnObj.getSendGroupId().equals("ALN"))
			{
				Logger.log("\n bigestinationAmtt(before Parse) : "+bigDestinationAmt, "GroupCurrencyRate.jsp", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			}
			
			destinationAmt = Double.parseDouble(""+bigDestinationAmt);

			if(txnObj.getSendGroupId().equals("ALN"))
			{
			 Logger.log("destinationAmt(cal) : "+destinationAmt, "GroupCurrencyRate.jsp", "CurrencyRate", null, Logger.INFO);
			
			 Logger.log("bigDestinationAmt(bigdeci) : "+bigDestinationAmt +" ::::::: bigdecimal value :"+(new BigDecimal(""+bigDestinationAmt).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption())), "GroupCurrencyRate.jsp", "CurrencyRate", null, Logger.INFO);
			 Logger.log("getDestAmtDecimals : "+txnObj.getDestAmtDecimals()+" xnObj.getRoundingOption(): "+txnObj.getRoundingOption(), "GroupCurrencyRate.jsp", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			}
			 //bigDestinationAmt = bigDestinationAmt.setScale(2,BigDecimal.ROUND_UP);	
			bigDestinationAmt = bigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
 
			Logger.log("In bigDestinationAmt  :"+bigDestinationAmt, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

			//Logger.log("bigDestinationAmt(ROUND) : "+bigDestinationAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			
			if(txnObj.getSendGroupId().equals("ALN"))
				Logger.log("In computeAgentCurrencyRate() conversionRate :"+conversionRate +" :: netConversionRate :"+netConversionRate, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());


			txnObj.setConversionRate(""+conversionRate);
			txnObj.setTotalSpread(""+new BigDecimal(""+totalSpread));
			txnObj.setCurrRateFlatPercFlag(""+flatPercFlag);
			txnObj.setTransactionDestinationAmount(""+bigDestinationAmt);
			txnObj.setNetConversionRate(""+netConversionRate);
			txnObj.setOutwardTransactionFlag(outwardFlag);
			
			txnObj.setRangeType(rangeType);
			txnObj.setMinRangeType(minRangeType);
			txnObj.setMaxRangeType(maxRangeType);
			
			txnObj.setCurrencyRateDefine(true);
			txnObj.setIsGroupSpreadApplicable(isGroupSpreadApplicable);
			txnObj.setIsRGSpreadApplicable(isRGSpreadApplicable);
			txnObj.setIsMerchSpreadApplicable(isMearchSpreadApplicable);
			txnObj.setTotalMaxCapping(""+totalMaxCapping);

			if(txnObj.getSendGroupId().equals("ALN"))
				Logger.log("After setting in dataobject : Conversion Rate : " + txnObj.getConversionRate() + "\n"
			+ "Net Conversion Rate : " + txnObj.getNetConversionRate(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			
			//get interim currency rate	
			if(null != txnObj.getInterimCountryCode() && !"".equals(txnObj.getInterimCountryCode()))
			{
				String interimConversionRate = txnObj.getSendInterimConversionRate();
				double interimSendAmount = 0.00;				
				/*String totalSpread = "0.0";
				
				interimConversionRate = String.valueOf(Double.parseDouble(interimConversionRate) - (Double.parseDouble(interimConversionRate) * Double.parseDouble(totalSpread)));
				
				if(interimConversionRate.substring(interimConversionRate.indexOf('.')+1,interimConversionRate.length()).length() > 2)
				{
					interimConversionRate = interimConversionRate.substring(0,interimConversionRate.indexOf('.')+3);
				}
				
				//interimSendAmount = (netConversionRate / Double.parseDouble(""+interimConversionRate)) * Double.parseDouble(""+txnObj.getTransactionAmount());
				
				Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				String tempInterimRate = (netConversionRate / Double.parseDouble(""+interimConversionRate)) + "";
				
				Logger.log("Checkkkk tempInterimRate :"+tempInterimRate+": TransactionAmount :"+txnObj.getTransactionAmount()+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				if(tempInterimRate.substring(tempInterimRate.indexOf('.')+1,tempInterimRate.length()).length() > txnObj.getDecimalValue()){

					tempInterimRate = tempInterimRate.substring(0,tempInterimRate.indexOf('.')+(txnObj.getDecimalValue()+1));
				}
				Logger.log("Checkkkk2 tempInterimRate :"+tempInterimRate+": TransactionAmount :"+txnObj.getTransactionAmount()+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				*/
				
				Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				
				/*if(interimConversionRate.substring(interimConversionRate.indexOf('.')+1,interimConversionRate.length()).length() > txnObj.getDecimalValue())
				{
					interimConversionRate = interimConversionRate.substring(0,interimConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
				}
				Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				*/
				
				interimSendAmount = Double.parseDouble(interimConversionRate) * Double.parseDouble(""+txnObj.getTransactionAmount());
				
				Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+": interimSendAmount :"+interimSendAmount+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				
				BigDecimal bigInterimSendAmt = new BigDecimal("" + interimSendAmount);
				//bigInterimSendAmt = bigInterimSendAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
				bigInterimSendAmt = bigInterimSendAmt.setScale(4, txnObj.getSendAmtRoundingOption());
				
				
				txnObj.setInterimSendAmount("" + bigInterimSendAmt);
				txnObj.setInterimConversionRate("" + interimConversionRate);
				
				Logger.log("InterimSendAmount : " + "[" + interimSendAmount + ", " + interimConversionRate + ", " +  txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
				
			}
			//get interim currency rate
		}
		else
		{
			currRateErrCode = "CRERR1001";
			currRateErrMsg = "Currency Rate Not Define.";
			Logger.log("Currency Rate not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(currRateErrCode);
				txnObj.setTxnErrMsg(currRateErrMsg);
				txnObj.setTxnErrParam(currRateErrParam);
			}
		}		

		Logger.log("Agent Currency Rate Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Group Txn Spread : " + txnObj.getGroupTxnSpread() + "\n"
			+ "RG Txn Spread : " + txnObj.getRgTxnSpread() + "\n"
			+ "Txn Spread1 : " + txnObj.getTxnSpread1() + "\n"
			+ "Txn Spread2 : " + txnObj.getTxnSpread2() + "\n"
			+ "Merchant Txn Spread : " + txnObj.getMerchTxnSpread() + "\n"
			+ "Conversion Rate : " + txnObj.getConversionRate() + "\n"
			+ "Net Conversion Rate : " + txnObj.getNetConversionRate() + "\n"
			+ "Flat Perc Flag : " + txnObj.getCurrRateFlatPercFlag() + "\n"
			+ "Total Spread : " + txnObj.getTotalSpread() + "\n"
			+ "Is Currency Rate Define : " + txnObj.isCurrencyRateDefine() + "\n"
			+ "Txn Dest Amt : " + txnObj.getTransactionDestinationAmount() + "\n"			
			+ "Outward Flag : " + txnObj.getOutwardTransactionFlag() + "\n"
			+ "Range Type : " + txnObj.getRangeType() + "\n"
			+ "Min Range Type : " + txnObj.getMinRangeType() + "\n"
			+ "Max Range Type : " + txnObj.getMaxRangeType() + "\n"
			+ "Conversion Rate Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Conversion Rate Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Conversion Rate Error Param : " + txnObj.getTxnErrParam() + "\n"
			+ "Limit Send Amount : " + txnObj.getLimitSendAmount() + "\n "
			+ "Transaction Amount :"+ txnObj.getTransactionAmount() + "\n"
			+ "Conv Send Amount :" + txnObj.getConvSendAmount() + "\n"
			, "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj getGroupAgentConversionRate(TransactionDataObj txnObj) 
	{		
		if(txnObj.getSendGroupId().equals("ALN"))
			Logger.log("In getGroupAgentConversionRate() :processingPartner :"+txnObj.getProcessingPartner()+"::"+txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + "\nALN_txnObj.getEntityId() "+txnObj.getEntityId(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		ArrayList bankResult			= new ArrayList();
		ArrayList ancResult				= new ArrayList();
		ArrayList bncResult				= new ArrayList();

		txnObj.setCurrencyRateDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);
		
		if(txnObj.getProcessingPartner() != null && !txnObj.getProcessingPartner().equals(""))
		{		
			try
			{
				bankResult 	= getBankRateDetails(txnObj);
			}
			catch(Throwable t)
			{
				Logger.log("Error occured while setting Bank Conversion Rate details (getBankRateDetails)", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
			}
		
			try
			{
				ancResult 	= getAgencyRateDetails(txnObj);
			}
			catch(Throwable t)
			{
				Logger.log("Error occured while setting Agency Conversion Rate details (getAgencyRateDetails)", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
			}
			
			try
			{
				bncResult 	= getBranchRateDetails(txnObj);
			}
			catch(Throwable t)
			{
				Logger.log("Error occured while setting Branch Conversion Rate details (getBranchRateDetails)", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
			}
			
			
			
			//Flag to specify which rate to be applied
			if(txnObj.isBankRateFlag())
			{
				result = bankResult;
			}
			if(txnObj.isAncRateFlag())
			{
				result = ancResult;
			}
			if(txnObj.isBncRateFlag())
			{
				result = bncResult;
			}
			
			if(txnObj.getSendGroupId().equals("ALN"))
			{
				Logger.log("\n***ALN BranchRate result :"+result, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
				result = bncResult;
				if(txnObj.isBncRateFlag() == false)
					txnObj.setCurrencyRateDefine(false);					
				Logger.log("\n***ALN BranchRate After result :"+result + ":: txnObj.getAncConversionRate()"+txnObj.getAncConversionRate(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			}
		}
		else
		{
			result = getBranchExchangeRate("MAX",txnObj);
		}
		
		if(txnObj.getSendGroupId().equals("ALN"))
			Logger.log("\n Rate result :"+result.size() +" ::txnObj.isBankRateFlag() :"+txnObj.isBankRateFlag()+" txnObj.isAncRateFlag() :"+txnObj.isAncRateFlag()+" :: txnObj.isBncRateFlag() :"+txnObj.isBncRateFlag(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
		
		
		if(result != null && result.size() > 0)
		{
			//Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			txnObj.setCurrencyRateDefine(true);

			if (txnObj.getSendGroupId().equals("ALN")) 
			{
				Logger.log(" In getGroupAgentConversionRate() temp :" + temp + " conversion rate :" , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

				// conversionRate = Double.parseDouble(temp[0]);
				try {
					Logger.log("inside try conversion rate :" + temp[0]+": "+(temp[0]).getClass(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

					double conversionRateResult = Double.parseDouble(temp[0]);
					Logger.log(" conversionRateResult :" + conversionRateResult + " " + (new BigDecimal(""+conversionRateResult)).toPlainString() , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

					DecimalFormat decimalFormatCon = new DecimalFormat("0.##############"); // Set the desired format 
					
					 conversionRate = Double.parseDouble(decimalFormatCon.format(conversionRateResult));  
					Logger.log("conversionRate :" + conversionRate + " " + (new BigDecimal(""+conversionRate)).toPlainString(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());

				} catch (Exception e) {
					Logger.log("NumberFormatException occurred", "RGCurrencyRate.java", "CurrencyRate", e, Logger.CRITICAL, txnObj.getSendGroupId());
				}
			} 
			else{
				conversionRate = Double.parseDouble(temp[0]);
			}

			Logger.log("\n 5168 temp :" + temp.toString() + ":: txnObj.getAncConversionRate()"+txnObj.getAncConversionRate() , "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

			groupTxnSpread				= Double.parseDouble( (temp[1] == null || "".equalsIgnoreCase(temp[1]))  ? "0" : temp[1]);		
			isGroupSpreadApplicable		= temp[2] == null  ? "" : temp[2];	
			rgTxnSpread					= Double.parseDouble((temp[3] == null || "".equalsIgnoreCase(temp[3]))  ? "0" : temp[3]);		
			isRGSpreadApplicable		= temp[4] == null  ? "" : temp[4];	
			//totalSpread					= Double.parseDouble(temp[5]);			
			flatPercFlag				= temp[6] == null  ? "" : temp[6];	
			groupConvSpread				= Double.parseDouble((temp[7] == null || "".equalsIgnoreCase(temp[7]))  ? "0" : temp[7]);			
			isGroupConvSpreadApplicable	= temp[8] == null  ? "" : temp[8];
			rgConvSpread				= Double.parseDouble((temp[9] == null || "".equalsIgnoreCase(temp[9]))  ? "0" : temp[9]);						
			isRGConvSpreadApplicable	= temp[10] == null  ? "" : temp[10];
			//totalConvSpread				= Double.parseDouble(temp[11]);	
			outwardFlag					= temp[12] == null  ? "" : temp[12];
			
			rangeType					= temp[13] == null  ? "" : temp[13];
			minRangeType				= temp[14] == null  ? "" : temp[14];
			maxRangeType				= temp[15] == null  ? "" : temp[15];
			
			txnSpread1					= Double.parseDouble((temp[16] == null || "".equalsIgnoreCase(temp[16]))  ? "0" : temp[16]);	
			txnSpread2					= Double.parseDouble((temp[17] == null || "".equalsIgnoreCase(temp[17]))  ? "0" : temp[17]);	
			
			Logger.log("\n 5188 Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType()+", "+conversionRate + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());

			if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				query = new StringBuffer();
				result = new ArrayList();
				
				query.append(" SELECT								");  		
				query.append("		merchTxnSpread,					"); 
				query.append("		isMerchSpreadApplicable			"); 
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
				params.add(txnObj.getSendRoleId());
				paramTypes.add(0);
				params.add(txnObj.getRecvUserId());
				paramTypes.add(0);
				//params.add(txnObj.getRecvLoginId());
				//paramTypes.add(0);

				try
				{			
					Logger.log("getGroupAgentConversionRate Merchant GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
					result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupAgentConversionRate Merchant GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
				}
				finally
				{
					params     = null;
					paramTypes = null;
					query = null;
				}

				if(result != null && result.size() > 0)
				{
					temp	= (String [])result.get(0);

					merchTxnSpread				= Double.parseDouble(temp[0]);		
					isMearchSpreadApplicable	= temp[1];	
				}
			}
		}
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("*** Fixed Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
			txnObj.setCurrencyRateDefine(true);

			conversionRate				= Double.parseDouble(txnObj.getFixConversionRate());				
			groupTxnSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());		
			isGroupSpreadApplicable		= txnObj.getFixIsGroupSpreadApplicable();	
			rgTxnSpread					= Double.parseDouble(txnObj.getFixRgTxnSpread());		
			isRGSpreadApplicable		= txnObj.getFixIsRGSpreadApplicable();
			flatPercFlag				= txnObj.getFixCurrRateFlatPercFlag();	
			
			txnSpread1					= Double.parseDouble(txnObj.getFixTxnSpread1());
			txnSpread2					= Double.parseDouble(txnObj.getFixTxnSpread2());
			
			groupConvSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());			
			isGroupConvSpreadApplicable	= txnObj.getFixIsGroupSpreadApplicable();
			rgConvSpread				= Double.parseDouble(txnObj.getFixRgTxnSpread());						
			isRGConvSpreadApplicable	= txnObj.getFixIsRGSpreadApplicable();
			outwardFlag					= txnObj.getFixOutwardFlag();
			
			merchTxnSpread				= Double.parseDouble(txnObj.getFixMerchTxnSpread());		
			isMearchSpreadApplicable	= txnObj.getFixIsMerchSpreadApplicable();
			
			if("ALN".equals(txnObj.getSendGroupId()))
				Logger.log("\n 5293 txnObj.getFixGroupTxnSpread() : "  + txnObj.getFixGroupTxnSpread() + ", txnObj.getFixRgTxnSpread(): " + txnObj.getFixRgTxnSpread()  + ", totalSpread: " + totalSpread  + ", totalConvSpread : " + totalConvSpread  , "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			
			
			BigDecimal bigGroupTxnSpread = new BigDecimal("" + txnObj.getFixGroupTxnSpread());
			bigGroupTxnSpread = bigGroupTxnSpread.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			
			BigDecimal bigRgTxnSpread = new BigDecimal("" + txnObj.getFixRgTxnSpread());
			bigRgTxnSpread = bigRgTxnSpread.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			
			BigDecimal bigTotalSpread = new BigDecimal("" + totalSpread);
			bigTotalSpread = bigTotalSpread.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			
			BigDecimal bigGroupConvSpread = new BigDecimal("" + txnObj.getFixGroupTxnSpread());
			bigGroupConvSpread = bigGroupConvSpread.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			
			BigDecimal bigRgConvSpread = new BigDecimal("" + txnObj.getFixRgTxnSpread());
			bigRgConvSpread = bigRgConvSpread.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			
			BigDecimal bigTotalConvSpread = new BigDecimal("" + totalConvSpread);
			bigTotalConvSpread = bigTotalConvSpread.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
			
			if("ALN".equals(txnObj.getSendGroupId()))
				Logger.log("\n 5315 conversionRate : " + conversionRate+ " bigGroupTxnSpread : " + bigGroupTxnSpread + " bigRgTxnSpread : " +  bigRgTxnSpread + " bigTotalSpread: " + bigTotalSpread  + " bigGroupConvSpread: " + bigGroupConvSpread  + " bigRgConvSpread : " + bigRgConvSpread + " bigTotalConvSpread: " + bigTotalConvSpread , "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			
			if("ALN".equals(txnObj.getSendGroupId()))
				txnObj.setTlrConversionRate(BigDecimal.valueOf(conversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption()).toPlainString());
			else				
				txnObj.setTlrConversionRate(""+conversionRate);
			
			//txnObj.setTlrGroupTxnSpread(""+groupTxnSpread);
			txnObj.setTlrGroupTxnSpread(bigGroupTxnSpread.toPlainString());
			txnObj.setTlrIsGroupSpreadApplicable(isGroupSpreadApplicable);
			//txnObj.setTlrRgTxnSpread(""+rgTxnSpread);
			txnObj.setTlrRgTxnSpread(bigRgTxnSpread.toPlainString());
			
			txnObj.setTlrIsRGSpreadApplicable(isRGSpreadApplicable);
			//txnObj.setTlrTotalspread(""+totalSpread);
			txnObj.setTlrTotalspread(bigTotalSpread.toPlainString());
				
			txnObj.setTlrFlatPercFlag(flatPercFlag);
			//txnObj.setTlrGroupConvSpread(""+groupConvSpread);
			txnObj.setTlrGroupConvSpread(bigGroupConvSpread.toPlainString());
			
			txnObj.setTlrIsGroupConvSpreadApplicable(isGroupConvSpreadApplicable);
			
			//txnObj.setTlrRgConvSpread(""+rgConvSpread);
			txnObj.setTlrRgConvSpread(bigRgConvSpread.toPlainString());
			
			txnObj.setTlrIsRGConvSpreadApplicable(isRGConvSpreadApplicable);
			//txnObj.setTlrTotalConvSpread(""+totalConvSpread);
			txnObj.setTlrTotalConvSpread(bigTotalConvSpread.toPlainString());
			txnObj.setTlrOutwardFlag(outwardFlag);
			
			if("ALN".equals(txnObj.getSendGroupId()))
				Logger.log("\n 5343  getTlrConversionRate: " + txnObj.getTlrConversionRate() + "getTlrGroupTxnSpread : " + txnObj.getTlrGroupTxnSpread()  + " getTlrRgTxnSpread : " +  txnObj.getTlrRgTxnSpread() + " getTlrTotalspread : " +  txnObj.getTlrTotalspread() + " getTlrGroupConvSpread : " +  txnObj.getTlrGroupConvSpread() + " getTlrRgConvSpread : " +  txnObj.getTlrRgConvSpread() + " getTlrTotalConvSpread : " +  txnObj.getTlrTotalConvSpread() , "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
		}

		try {
			if ("ALN".equals(txnObj.getSendGroupId()))
				Logger.log("\n 5348 txnObj : " + txnObj.toString()+ "\n isBncRateFlag :-" + txnObj.isBncRateFlag(), "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
		} catch (Throwable t) {
			Logger.log("\n 5351 Error in getGroupAgentConversionRate Merchant GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}

		return txnObj;
	}

	public ArrayList getBankRateDetails(TransactionDataObj txnObj) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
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
		query.append("		totalConvSpread,				"); 
		query.append("		outwardFlag,					"); //12
		
		query.append("		rangeType,						"); //13
		query.append("		minRangeType,					"); //14
		query.append("		maxRangeType,					"); //15
		
		query.append("		txnSpread1,						"); //16
		query.append("		txnSpread2						"); //17
		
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
		query.append(" AND	recvMode		= ?			");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	processingPartner	= ?		");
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
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		params.add(txnObj.getProcessingPartner());
		paramTypes.add(0);
			
		try
		{			
			Logger.log("getBankRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankRateDetails GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("Bank Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setCurrencyRateDefine(true);

			txnObj.setBankConversionRate(temp[0] == null ? "0.0" : temp[0]);
			txnObj.setBankGroupTxnSpread(temp[1] == null ? "0.0" : temp[1]);
			txnObj.setBankIsGroupSpreadApplicable(temp[2] == null ? "N" : temp[2]);
			txnObj.setBankRgTxnSpread(temp[3] == null ? "0.0" : temp[3]);
			txnObj.setBankIsRGSpreadApplicable(temp[4] == null ? "N" : temp[4]);
			txnObj.setBankTotalspread(temp[5] == null ? "0.0" : temp[5]);
			txnObj.setBankRateFlatPercFlag(temp[6] == null ? "F" : temp[6]);
			txnObj.setBankGroupConvSpread(temp[7] == null ? "0.0" : temp[7]);
			txnObj.setBankIsGroupConvSpreadApplicable(temp[8] == null ? "N" : temp[8]);
			txnObj.setBankRgConvSpread(temp[9] == null ? "0.0" : temp[9]);
			txnObj.setBankIsRGConvSpreadApplicable(temp[10] == null ? "N" : temp[10]);
			txnObj.setBankTotalConvSpread(temp[11] == null ? "0.0" : temp[11]);
			txnObj.setBankOutwardFlag(temp[12] == null ? "N" : temp[12]);
			
			txnObj.setBankRangeType(temp[13] == null ? "" : temp[13]);
			txnObj.setBankMinRangeType(temp[14] == null ? "" : temp[14]);
			txnObj.setBankMaxRangeType(temp[15] == null ? "" : temp[15]);
			
			txnObj.setBankRateFlag(true);						
			
			Logger.log("Bank Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
		}
		
		return result;
	}
	
	//Reverse calculation login started	
	public String getBankRateDetails(TransactionDataObj txnObj,String recvAmount, ArrayList<String> rateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String rateFlag  = "";
		
		//double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double amount		= Double.parseDouble(recvAmount);
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT								");  		
		query.append("		a.conversionRate,					"); //0
		query.append("		a.groupTxnSpread,					"); 
		query.append("		a.isGroupSpreadApplicable,		"); 
		query.append("		a.rgTxnSpread,					"); 
		query.append("		a.isRGSpreadApplicable,			"); 
		query.append("		a.totalSpread,					"); //5
		query.append("		a.flatPercFlag,					"); 
		query.append("		a.groupConvSpread,				"); 
		query.append("		a.isGroupConvSpreadApplicable,	");  
		query.append("		a.rgConvSpread,					"); 
		query.append("		a.isRGConvSpreadApplicable,		"); //10
		query.append("		a.totalConvSpread,				"); 
		query.append("		a.outwardFlag,					"); //12
		
		query.append("		e.weightedBaseRate_S_I,			"); //13
		query.append("		e.weightedBaseRate_I_R,			"); //14
		query.append("		e.rate,							"); //15
		query.append("		e.interimCountryCode,			"); //16
		query.append("		e.interimCurrencyCode,			"); //17
		
		query.append("		f.liverate,						"); //18
		query.append("		f.dealBookingFlag,				"); //19
		query.append("		g.intCountryCode,				"); //20
		query.append("		a.interimSendconvRate,			"); //21
		query.append("		a.interimRecvconvRate,			"); //22
		
		query.append("		a.txnSpread1,					"); //23
		query.append("		a.txnSpread2					"); //24

		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate a 																									");
		query.append(" 			LEFT JOIN GroupServices f ON a.groupId = f.groupId																	");
		query.append(" 			LEFT JOIN GrpCntCurRCntCurICntCur g ON a.groupId = g.groupId AND a.sendCountryCode = g.sendCountryCode AND a.sendCurrencyCode = g.sendCurrencyCode	" + 
				"			AND a.recvCountryCode = g.recvCountryCode AND a.recvCurrencyCode = g.recvCurrencyCode AND g.isActive = 'Y'																	");
		query.append(" 			LEFT JOIN (SELECT b.groupId,b.sendCountryCode,b.sendCurrencyCode,b.recvCountryCode,b.recvCurrencyCode,						");
		query.append(" 				b.interimCountryCode,b.interimCurrencyCode,b.weightedBaseRate_S_I,b.weightedBaseRate_I_R,						");
		
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) 
			query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"RATE\"												");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) 
			query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"rate\"												");
		else
			query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as 'Rate'													");
		
		query.append(" 			 FROM lotPosition b, agencyMaster c, GrpCntCurRCntCurICntCur d, GroupServices s										");
		query.append(" 			 	WHERE b.groupId = ?																								");
		query.append("				AND b.groupID = s.groupId																						");
		query.append("				AND s.dealBookingFlag  = 'Y'																					");
		query.append(" 			 	AND b.agencyId = ?																								");
		query.append(" 			 	AND b.sendCountryCode = ? AND b.sendCurrencyCode = ?															");
		query.append(" 			 	AND b.recvCountryCode = ? AND b.recvCurrencyCode = ?															");
		query.append(" 			 	AND b.agencyId = c.agencyId																						");
		query.append(" 			 	AND c.isActive ='Y'																								");
		query.append(" 			 	AND b.groupId = c.groupId																						");
		query.append(" 			 	AND b.sendCountryCode = d.sendCountryCode																		");
		query.append(" 			 	AND b.interimCountryCode = d.intCountryCode																		");
		query.append(" 			 	AND b.interimCurrencyCode = d.intCurrencyCode																	");
		query.append(" 			 	AND b.recvCountryCode = d.recvCountryCode																		");
		query.append(" 			 	AND b.recvCurrencyCode = d.recvCurrencyCode																		");
		query.append(" 			 	AND d.isActive = 'Y'																							");
		query.append(" 			 )e ON  a.groupId = e.groupId AND a.sendCountryCode = e.sendCountryCode AND a.sendCurrencyCode = e.sendCurrencyCode	");
		query.append(" 			 	AND a.recvCountryCode = e.recvCountryCode AND a.recvCurrencyCode = e.recvCurrencyCode							");		
		
		query.append(" WHERE 							"); 
		
		query.append(" 		a.groupId			= ?		"); 
		query.append(" AND	a.recordStatus		= 'A'	");
		query.append(" AND	a.sendCountryCode	= ?		");
		query.append(" AND	a.sendCurrencyCode	= ?		");
		query.append(" AND	a.recvCountryCode	= ?		");
		query.append(" AND	a.recvCurrencyCode	= ?		");
		query.append(" AND	a.recvMode			= ?		");
		query.append(" AND	a.sendModeCode		= ?		");
		query.append(" AND	a.programCode		= ?		");
		query.append(" AND	a.roleId			= ?		");
		//query.append(" AND	a.processingPartner	= ?		");
		query.append(" AND	a.isActive			= 'Y'	"); 
		
		
		query.append(" AND (							");
		query.append(" 		 (a.outwardflag = 'N'		");
		query.append(" 			AND ( ( ? BETWEEN a.rangefrom * a.conversionrate AND a.rangeto * a.conversionrate )		");
		query.append(" 			OR ( ? > a.rangeto * a.conversionrate ) ))		");
		query.append(" 			OR												");
		query.append(" 			(a.outwardflag = 'Y'							");	
		query.append(" 			AND ( ( ? BETWEEN a.rangefrom AND a.rangeto )	");
		query.append(" 			OR ( ? > a.rangeto) ))							");	
		query.append(" 		)													");
		
		
		//query.append(" AND( (? BETWEEN a.rangeFrom * a.conversionRate  AND  a.rangeTo * a.conversionRate)	"); 
		//query.append(" 		OR (? > a.rangeTo * a.conversionRate) )		"); 
		query.append(" ORDER BY a.rangeFrom * a.conversionRate DESC		"); 
		
		
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getEntityId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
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
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		//params.add(txnObj.getProcessingPartner());
		//paramTypes.add(0);
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(roundAmount);
		paramTypes.add(4);	
		
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(roundAmount);
		paramTypes.add(4);
			
		try
		{			
			Logger.log("getBankRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.SQL);
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			rateFlag = "E";
			Logger.log("Error in getBankRateDetails GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("Fixed Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
			txnObj.setCurrencyRateDefine(true);

			conversionRate				= Double.parseDouble(txnObj.getFixConversionRate());				
		
			String totalSprad ="0.000";
			
			rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add("F");
			rateData.add("N");
			
			rateFlag = "Y";
			
			Logger.log("Bank Rate Flag :"+rateFlag+": and data :"+rateData+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
		}
		else if(result != null && result.size() > 0)
		{
			Logger.log("Bank Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getMarketExchangeRate() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setCurrencyRateDefine(true);

			//txnObj.setBankConversionRate(temp[0] == null ? "" : temp[0]);
			//txnObj.setBankGroupTxnSpread(temp[1] == null ? "" : temp[1]);
			
			if(null != temp[20] && !"".equals(temp[20]))
			{
				txnObj.setInterimCountryCode(temp[16]);
				txnObj.setInterimCurrencyCode(temp[17]);
				txnObj.setInterimConversionRate("" + temp[14]);		
				txnObj.setSendInterimConversionRate("" + temp[13]);
			}
			else
			{
				//might need to changes in proc if blank value is not accepted
				//setting interim rate and sendamt as 0 as it will be not be used in these cases
				txnObj.setInterimCountryCode("");
				txnObj.setInterimCurrencyCode("");
				txnObj.setInterimConversionRate("0");
				txnObj.setInterimSendAmount("0");
				txnObj.setSendInterimConversionRate("0");
			}
			
			//use in case of best rate as per deal
			if("IUK".equals(txnObj.getSendGroupId()))
			{
				txnObj.setLiveRateS(temp[21]);
				txnObj.setLiveRateI(temp[22]);
				txnObj.setDealRateS(temp[13]);
				txnObj.setDealRateI(temp[14]);
				setMinConversionRate(temp, txnObj.getDecimalValue());
			}
			else
			{
				if(null == txnObj.getMarketExchangeRate())
					txnObj.setMarketExchangeRate(temp[0]);
				
				if(null != temp[15] && null != txnObj.getMarketExchangeRate())
				{
					if(Double.parseDouble(temp[15]) > Double.parseDouble(txnObj.getMarketExchangeRate()))
						conversionRate		= Double.parseDouble(txnObj.getMarketExchangeRate());
					else
						conversionRate		= Double.parseDouble(temp[15]);
				}
				else if(null != temp[15])
					conversionRate			= Double.parseDouble(temp[15]);
				else if(null != txnObj.getMarketExchangeRate())
					conversionRate			= Double.parseDouble(txnObj.getMarketExchangeRate());
				else
					conversionRate			= Double.parseDouble(temp[0]);	
			}	
			
			String isGroupSpreadApplicable = temp[2] == null ? "" : temp[2];
			String isRGSpreadApplicable = temp[4] == null ? "" : temp[4];
			String totalSprad = "";
			
			double recvTotalSpread = 0.0;			
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") && Double.parseDouble(temp[1] == null ?  "0.0" : temp[1]) > 0.0)) 
			{
				recvTotalSpread += Double.parseDouble(temp[1] == null ?  "0.0" : temp[1]);
			}
			
			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  Double.parseDouble(temp[3] == null ?  "0.0" : temp[3]) > 0.0)) 
			{
				recvTotalSpread += Double.parseDouble(temp[3] == null ?  "0.0" : temp[3]);
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}
			
			if("N".equals(isGroupSpreadApplicable) && "N".equals(isRGSpreadApplicable))
			{
				totalSprad ="0.000";
			}
			else
				totalSprad = ""+recvTotalSpread;
				
			rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add(temp[6] == null ? "" : temp[6]);
			rateData.add(temp[12] == null ? "" : temp[12]);
			
			rateFlag = "Y";
			
			Logger.log("Bank Rate Flag :"+rateFlag+": and data :"+rateData+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
		}
		
		return rateFlag;
	}
	
	//Reverse calculation login started	
	public String getGroupBankRateDetails(TransactionDataObj txnObj,String recvAmount, ArrayList<String> rateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String rateFlag  = "";
		
		//double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double amount		= Double.parseDouble(recvAmount);
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT								");  		
		query.append("		a.conversionRate,				"); //0
		query.append("		a.groupTxnSpread,				"); //1
		query.append("		a.isGroupSpreadApplicable,		"); //2
		query.append("		a.rgTxnSpread,					"); //3
		query.append("		a.isRGSpreadApplicable,			"); //4
		query.append("		a.totalSpread,					"); //5
		query.append("		a.flatPercFlag,					"); //6
		query.append("		a.groupConvSpread,				"); //7
		query.append("		a.isGroupConvSpreadApplicable,	");  //8
		query.append("		a.rgConvSpread,					"); //9
		query.append("		a.isRGConvSpreadApplicable,		"); //10
		query.append("		a.totalConvSpread,				"); //11
		query.append("		a.outwardFlag,					"); //12
		query.append("  	0,					 			");//13	- weightedBaseRate_S_I
		query.append("  	0,					 			");//14	- weightedBaseRate_I_R	
		query.append("  	a.conversionRate,				");//15	- Rate
		query.append("  	'',					 			");//16	- interimCountryCode
		query.append("  	'',					 			");//17	- interimCurrencyCode
		query.append("  	0,					 			");//18	- liverate
		query.append("  	'',					 			");//19	- dealBookingFlag
		query.append("  	'',					 			");//20	- intCountryCode
		query.append("		0,								");//21
		query.append("		0,								");//22	
		query.append("		a.txnSpread1,					"); //23
		query.append("		a.txnSpread2,					"); //24
		query.append("		a.rangeType,					");//25 -25
		query.append("		a.minRangeType,					");//26 -26
		query.append("		a.maxRangeType					");//27 -27
		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate a 			");
		query.append(" WHERE 								"); 
		query.append(" 		a.groupId			= ?			"); 
		query.append(" AND	a.recordStatus		= 'A'		");
		query.append(" AND	a.sendCountryCode	= ?			");
		query.append(" AND	a.sendCurrencyCode	= ?			");
		query.append(" AND	a.recvCountryCode	= ?			");
		query.append(" AND	a.recvCurrencyCode	= ?			");
		query.append(" AND	a.recvMode			= ?			");
		query.append(" AND	a.sendModeCode		= ?			");
		query.append(" AND	a.programCode		= ?			");
		query.append(" AND	a.roleId			= ?			");
		query.append(" AND	a.isActive			= 'Y'		"); 
		query.append(" AND   a.PROCESSINGPARTNER =?			");
		query.append(" AND( (? BETWEEN a.rangeFrom * a.conversionRate  AND  a.rangeTo * a.conversionRate)	"); 
		query.append(" 		OR (? > a.rangeTo * a.conversionRate) )			"); 
		query.append(" ORDER BY a.rangeFrom * a.conversionRate DESC			"); 
		
		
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
		params.add(txnObj.getProcessingPartner());
		paramTypes.add(0);
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(roundAmount);
		paramTypes.add(4);	
			
		try
		{			
			Logger.log("getGroupBankRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.SQL);
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			rateFlag = "E";
			Logger.log("Error in getGroupBankRateDetails GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("Fixed Group Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
			txnObj.setCurrencyRateDefine(true);
			String [] tempOne	= (String [])result.get(0);
			
			conversionRate				= Double.parseDouble(tempOne[0] == null ? "" : tempOne[0]);				
		
			String totalSprad ="0.000";
			
			/*rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add("F");
			rateData.add("N");*/
			
			txnObj.setBankConversionRate(tempOne[0] == null ? "0.0" : tempOne[0]);
			txnObj.setBankTotalspread(tempOne[5] == null ? "0.0" : tempOne[5]);
			txnObj.setBankRateFlatPercFlag(tempOne[6] == null ? "F" : tempOne[6]);
			txnObj.setBankOutwardFlag(tempOne[12] == null ? "N" : tempOne[12]);
			
			rateFlag = "Y";
			
			Logger.log("GroupCurrency Bank Rate Flag :"+rateFlag+": and data :"+rateData+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
		}
		else if(result != null && result.size() > 0)
		{
			Logger.log("GroupCurrency Bank Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getMarketExchangeRate() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setCurrencyRateDefine(true);

			//txnObj.setBankConversionRate(temp[0] == null ? "" : temp[0]);
			//txnObj.setBankGroupTxnSpread(temp[1] == null ? "" : temp[1]);
			
			if(null != temp[20] && !"".equals(temp[20]))
			{
				txnObj.setInterimCountryCode(temp[16]);
				txnObj.setInterimCurrencyCode(temp[17]);
				txnObj.setInterimConversionRate("" + temp[14]);		
				txnObj.setSendInterimConversionRate("" + temp[13]);
			}
			else
			{
				//might need to changes in proc if blank value is not accepted
				//setting interim rate and sendamt as 0 as it will be not be used in these cases
				txnObj.setInterimCountryCode("");
				txnObj.setInterimCurrencyCode("");
				txnObj.setInterimConversionRate("0");
				txnObj.setInterimSendAmount("0");
				txnObj.setSendInterimConversionRate("0");
			}
			
			//use in case of best rate as per deal
			if("IUK".equals(txnObj.getSendGroupId()))
			{
				txnObj.setLiveRateS(temp[21]);
				txnObj.setLiveRateI(temp[22]);
				txnObj.setDealRateS(temp[13]);
				txnObj.setDealRateI(temp[14]);
				setMinConversionRate(temp, txnObj.getDecimalValue());
			}
			else
			{
				if("ALN".equals(txnObj.getSendGroupId()))
				{
					conversionRate	= Double.parseDouble(temp[0]);	
				}
				else
				{
					if(null == txnObj.getMarketExchangeRate())
						txnObj.setMarketExchangeRate(temp[0]);
					
					if(null != temp[15] && null != txnObj.getMarketExchangeRate())
					{
						if(Double.parseDouble(temp[15]) > Double.parseDouble(txnObj.getMarketExchangeRate()))
							conversionRate		= Double.parseDouble(txnObj.getMarketExchangeRate());
						else
							conversionRate		= Double.parseDouble(temp[15]);
					}
					else if(null != temp[15])
						conversionRate			= Double.parseDouble(temp[15]);
					else if(null != txnObj.getMarketExchangeRate())
						conversionRate			= Double.parseDouble(txnObj.getMarketExchangeRate());
					else
						conversionRate			= Double.parseDouble(temp[0]);	
				}
			}	
			
			String isGroupSpreadApplicable = temp[2] == null ? "" : temp[2];
			String isRGSpreadApplicable = temp[4] == null ? "" : temp[4];
			String totalSprad = "";
			
			double recvTotalSpread = 0.0;			
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") && Double.parseDouble(temp[1] == null ?  "0.0" : temp[1]) > 0.0)) 
			{
				recvTotalSpread += Double.parseDouble(temp[1] == null ?  "0.0" : temp[1]);
			}
			
			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  Double.parseDouble(temp[3] == null ?  "0.0" : temp[3]) > 0.0)) 
			{
				recvTotalSpread += Double.parseDouble(temp[3] == null ?  "0.0" : temp[3]);
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}
			
			if("N".equals(isGroupSpreadApplicable) && "N".equals(isRGSpreadApplicable))
			{
				totalSprad ="0.000";
			}
			else
				totalSprad = ""+recvTotalSpread;
				
			/*rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add(temp[6] == null ? "" : temp[6]);
			rateData.add(temp[12] == null ? "" : temp[12]);*/
			
			txnObj.setBankConversionRate(temp[0] == null ? "0.0" : temp[0]);
			txnObj.setBankTotalspread(temp[5] == null ? "0.0" : temp[5]);
			txnObj.setBankRateFlatPercFlag(temp[6] == null ? "F" : temp[6]);
			txnObj.setBankOutwardFlag(temp[12] == null ? "N" : temp[12]);
			
			txnObj.setBankRateFlag(true);	
			
			rateFlag = "Y";
			
			Logger.log("GroupCurrency Bank Rate Flag :"+rateFlag+": and data :"+rateData+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
		}
		
		return rateFlag;
	}
		
	public String getAgentBankRateDetails(TransactionDataObj txnObj,String recvAmount, ArrayList<String> rateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String rateFlag  = "";
		
		//double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double amount		= Double.parseDouble(recvAmount);
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT								");
		query.append("		a.conversionRate,				");//0	
		query.append("		a.groupTxnSpread,				");//1	
		query.append("		a.isGroupSpreadApplicable,		");//2	
		query.append("		a.rgTxnSpread,					");//3
		query.append("		a.isRGSpreadApplicable,			");//4	
		query.append("		a.totalSpread,					");//5
		query.append("		a.flatPercFlag,					");//6
		query.append("		a.groupConvSpread,				");//7
		query.append("		a.isGroupConvSpreadApplicable,	");//8	  
		query.append("		a.rgConvSpread,					");//9
		query.append("		a.isRGConvSpreadApplicable,		");//10
		query.append("		a.totalConvSpread,				");//11
		query.append("		a.outwardFlag,					");//12
		query.append("  	0,					 			");//13	- weightedBaseRate_S_I
		query.append("  	0,					 			");//14	- weightedBaseRate_I_R	
		query.append("  	a.conversionRate,				");//15	- Rate
		query.append("  	'',					 			");//16	- interimCountryCode
		query.append("  	'',					 			");//17	- interimCurrencyCode
		query.append("  	0,					 			");//18	- liverate
		query.append("  	'',					 			");//19	- dealBookingFlag
		query.append("  	'',					 			");//20	- intCountryCode
		query.append("		0,								");//21
		query.append("		0,								");//22	
		query.append("		a.txnSpread1,					");
		query.append("		a.txnSpread2,					");
		query.append("		b.rangeType,					");//25 -25
		query.append("		b.minRangeType,					");//26 -26
		query.append("		b.maxRangeType					");//27 -27
		query.append(" FROM 								");
		query.append(" 		AGENTCURRENCYRATE a,            ");
		query.append("		GroupCurrencyRate b 			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId			= ?			");	
		query.append(" AND	a.recordStatus		= 'A'		");
		query.append(" AND	b.sendCountryCode	= ?			");	
		query.append(" AND	b.sendCurrencyCode	= ?			");	
		query.append(" AND	b.recvCountryCode	= ?			");	
		query.append(" AND	b.recvCurrencyCode	= ?			");	
		query.append(" AND	a.recvMode			= ?			");	
		query.append(" AND	b.sendModeCode		= ?			");	
		query.append(" AND	b.programCode		= ?			");	
		query.append(" AND	b.roleId			= ?			");	
		query.append(" AND	a.isActive			= 'Y'		");
		query.append(" and    a.PROCESSINGPARTNER = ?		");
		query.append(" AND   a.SLABID = b.currRateId		");
		
		if("ALN".equals(txnObj.getSendGroupId()))
		{
			query.append(" AND	a.agencyid	= ? 				");
		}
		query.append(" AND  a.GROUPID = b.groupId			");
		query.append(" AND( (? BETWEEN b.rangeFrom * a.conversionRate AND  b.rangeTo * a.conversionRate) ");
		query.append(" OR (? > b.rangeTo * a.conversionRate))					");
		query.append("  ORDER BY b.rangeFrom * a.conversionRate DESC			");
		
		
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
		params.add(txnObj.getProcessingPartner());
		paramTypes.add(0);
		
		if("ALN".equals(txnObj.getSendGroupId()))
		{
			params.add(txnObj.getEntityId());
			paramTypes.add(0);
		}
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(roundAmount);
		paramTypes.add(4);	
			
		try
		{			
			Logger.log("getAgentBankRateDetails AgentCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.SQL);
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			rateFlag = "E";
			Logger.log("Error in getAgentBankRateDetails AgentCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("Fixed Agent Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
			txnObj.setCurrencyRateDefine(true);

			String [] tempOne	= (String [])result.get(0);
			
			conversionRate	= Double.parseDouble(tempOne[0] == null ? "" : tempOne[0]);						
		
			String totalSprad ="0.000";
			
			/*rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add("F");
			rateData.add("N");*/
			
			txnObj.setAncConversionRate(tempOne[0] == null ? "0.0" : tempOne[0]);
			txnObj.setAncTotalspread(tempOne[5] == null ? "0.0" : tempOne[5]);
			txnObj.setAncRateFlatPercFlag(tempOne[6] == null ? "F" : tempOne[6]);
			txnObj.setAncOutwardFlag(tempOne[12] == null ? "N" : tempOne[12]);
			
			txnObj.setAncRateFlag(true);
			
			rateFlag = "Y";
			
			Logger.log("AgentCurrency Bank Rate Flag :"+rateFlag+": and data :"+rateData+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
		}
		else if(result != null && result.size() > 0)
		{
			Logger.log("AgentCurrency Bank Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getMarketExchangeRate() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setCurrencyRateDefine(true);

			//txnObj.setBankConversionRate(temp[0] == null ? "" : temp[0]);
			//txnObj.setBankGroupTxnSpread(temp[1] == null ? "" : temp[1]);
			
			if(null != temp[20] && !"".equals(temp[20]))
			{
				txnObj.setInterimCountryCode(temp[16]);
				txnObj.setInterimCurrencyCode(temp[17]);
				txnObj.setInterimConversionRate("" + temp[14]);		
				txnObj.setSendInterimConversionRate("" + temp[13]);
			}
			else
			{
				//might need to changes in proc if blank value is not accepted
				//setting interim rate and sendamt as 0 as it will be not be used in these cases
				txnObj.setInterimCountryCode("");
				txnObj.setInterimCurrencyCode("");
				txnObj.setInterimConversionRate("0");
				txnObj.setInterimSendAmount("0");
				txnObj.setSendInterimConversionRate("0");
			}
			
			//use in case of best rate as per deal
			if("IUK".equals(txnObj.getSendGroupId()))
			{
				txnObj.setLiveRateS(temp[21]);
				txnObj.setLiveRateI(temp[22]);
				txnObj.setDealRateS(temp[13]);
				txnObj.setDealRateI(temp[14]);
				setMinConversionRate(temp, txnObj.getDecimalValue());
			}
			else
			{
				if("ALN".equals(txnObj.getSendGroupId()))
				{
					conversionRate			= Double.parseDouble(temp[0]);
				}
				else
				{
					if(null == txnObj.getMarketExchangeRate())
						txnObj.setMarketExchangeRate(temp[0]);
					
					if(null != temp[15] && null != txnObj.getMarketExchangeRate())
					{
						if(Double.parseDouble(temp[15]) > Double.parseDouble(txnObj.getMarketExchangeRate()))
							conversionRate		= Double.parseDouble(txnObj.getMarketExchangeRate());
						else
							conversionRate		= Double.parseDouble(temp[15]);
					}
					else if(null != temp[15])
						conversionRate			= Double.parseDouble(temp[15]);
					else if(null != txnObj.getMarketExchangeRate())
						conversionRate			= Double.parseDouble(txnObj.getMarketExchangeRate());
					else
						conversionRate			= Double.parseDouble(temp[0]);	
				}
			}	
			
			String isGroupSpreadApplicable = temp[2] == null ? "" : temp[2];
			String isRGSpreadApplicable = temp[4] == null ? "" : temp[4];
			String totalSprad = "";
			
			double recvTotalSpread = 0.0;			
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") && Double.parseDouble(temp[1] == null ?  "0.0" : temp[1]) > 0.0)) 
			{
				recvTotalSpread += Double.parseDouble(temp[1] == null ?  "0.0" : temp[1]);
			}
			
			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  Double.parseDouble(temp[3] == null ?  "0.0" : temp[3]) > 0.0)) 
			{
				recvTotalSpread += Double.parseDouble(temp[3] == null ?  "0.0" : temp[3]);
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}
			
			if("N".equals(isGroupSpreadApplicable) && "N".equals(isRGSpreadApplicable))
			{
				totalSprad ="0.000";
			}
			else
				totalSprad = ""+recvTotalSpread;
				
			/*rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add(temp[6] == null ? "" : temp[6]);
			rateData.add(temp[12] == null ? "" : temp[12]);*/
			
			txnObj.setAncConversionRate(temp[0] == null ? "0.0" : temp[0]);
			txnObj.setAncTotalspread(temp[5] == null ? "0.0" : temp[5]);
			txnObj.setAncRateFlatPercFlag(temp[6] == null ? "F" : temp[6]);
			txnObj.setAncOutwardFlag(temp[12] == null ? "N" : temp[12]);
			
			txnObj.setAncRateFlag(true);
			
			rateFlag = "Y";
			
			Logger.log("AgentCurrency Bank Rate Flag :"+rateFlag+": and data :"+rateData+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
		}
		
		return rateFlag;
	}
		
	public String getBranchBankRateDetails(TransactionDataObj txnObj,String recvAmount, ArrayList<String> rateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String rateFlag  = "";
		
		//double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double amount		= Double.parseDouble(recvAmount);
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT								");
		query.append("		a.conversionRate,				");//0
		query.append("		a.groupTxnSpread,				");//1
		query.append("		a.isGroupSpreadApplicable,		");//2
		query.append("		a.rgTxnSpread,					");//3
		query.append("		a.isRGSpreadApplicable,			");//4
		query.append("		a.totalSpread,					");	//5
		query.append("		a.flatPercFlag,					");	//6
		query.append("		a.groupConvSpread,				");	//7
		query.append("		a.isGroupConvSpreadApplicable,	");	//8
		query.append("		a.rgConvSpread,					"); //9
		query.append("		a.isRGConvSpreadApplicable,		"); //10
		query.append("		a.totalConvSpread,				"); //11
		query.append("		a.outwardFlag,					");	//12
		query.append("  	0,					 			");//13	- weightedBaseRate_S_I
		query.append("  	0,					 			");//14	- weightedBaseRate_I_R	
		query.append("  	a.conversionRate,				");//15	- Rate
		query.append("  	'',					 			");//16	- interimCountryCode
		query.append("  	'',					 			");//17	- interimCurrencyCode
		query.append("  	0,					 			");//18	- liverate
		query.append("  	'',					 			");//19	- dealBookingFlag
		query.append("  	'',					 			");//20	- intCountryCode
		query.append("		0,								");//21
		query.append("		0,								");//22	
		query.append("		a.txnSpread1,					"); //23
		query.append("		a.txnSpread2,					"); //24
		query.append("		b.rangeType,					");//25 -25
		query.append("		b.minRangeType,					");//26 -26
		query.append("		b.maxRangeType					");//27 -27
		query.append(" FROM 								");
		query.append(" 		BRANCHCURRENCYRATE a,            ");
		query.append("		GroupCurrencyRate b 			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId			= ?			");	
		query.append(" AND	a.recordStatus		= 'A'		");
		query.append(" AND	b.sendCountryCode	= ?			");	
		query.append(" AND	b.sendCurrencyCode	= ?			");	
		query.append(" AND	b.recvCountryCode	= ?			");	
		query.append(" AND	b.recvCurrencyCode	= ?			");	
		query.append(" AND	a.recvMode			= ?			");	
		query.append(" AND	b.sendModeCode		= ?			");	
		query.append(" AND	b.programCode		= ?			");	
		query.append(" AND	b.roleId			= ?			");	
		query.append(" AND	a.isActive			= 'Y'		");
		query.append(" and    a.PROCESSINGPARTNER = ?		");
		query.append(" AND   a.SLABID = b.currRateId		");
		query.append(" AND  a.GROUPID = b.groupId			");

		if("ALN".equals(txnObj.getSendGroupId()) && !"".equals(txnObj.getEntityId()))
		{
			query.append(" AND	a.agencyid	= ? 				");
			
			if(txnObj.getBranchId() != null && !"".equals(txnObj.getBranchId()))
			{
				query.append(" AND a.BRANCHID	= ? 			");
			}
		}
		
		query.append(" AND( (? BETWEEN b.rangeFrom * a.conversionRate  AND  b.rangeTo * a.conversionRate) ");
		query.append(" OR (? > b.rangeTo * a.conversionRate))					");
		query.append("  ORDER BY b.rangeFrom * a.conversionRate DESC			");
		
		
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
		params.add(txnObj.getProcessingPartner());
		paramTypes.add(0);
		
		if("ALN".equals(txnObj.getSendGroupId()) && !"".equals(txnObj.getEntityId()))
		{
			params.add(txnObj.getEntityId());
			paramTypes.add(0);
			
			if(txnObj.getBranchId() != null && !"".equals(txnObj.getBranchId()))
			{
				params.add(txnObj.getBranchId());
				paramTypes.add(0);
			}
		}
		
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(roundAmount);
		paramTypes.add(4);	
			
		try
		{			
			Logger.log("getBranchBankRateDetails BranchCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.SQL);
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			rateFlag = "E";
			Logger.log("Error in getBranchBankRateDetails BranchCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 		= null;
		}
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("Fixed Branch Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
			
			txnObj.setCurrencyRateDefine(true);

			String [] tempOne	= (String [])result.get(0);
			
			conversionRate				= Double.parseDouble(tempOne[0] == null ? "" : tempOne[0]);						
		
			String totalSprad ="0.000";
			
			/*rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add("F");
			rateData.add("N");*/
			
			txnObj.setBncConversionRate(tempOne[0] == null ? "0.0" : tempOne[0]);
			txnObj.setBncTotalspread(tempOne[5] == null ? "0.0" : tempOne[5]);
			txnObj.setBncRateFlatPercFlag(tempOne[6] == null ? "F" : tempOne[6]);
			txnObj.setBncOutwardFlag(tempOne[12] == null ? "N" : tempOne[12]);
			
			txnObj.setBncRateFlag(true);
			
			rateFlag = "Y";
			
			Logger.log("Branch Currency Bank Rate Flag :"+rateFlag+": and data :"+rateData+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
		}
		else if(result != null && result.size() > 0)
		{
			Logger.log("Bank Branch Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getMarketExchangeRate() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setCurrencyRateDefine(true);

			//txnObj.setBankConversionRate(temp[0] == null ? "" : temp[0]);
			//txnObj.setBankGroupTxnSpread(temp[1] == null ? "" : temp[1]);
			
			if(null != temp[20] && !"".equals(temp[20]))
			{
				txnObj.setInterimCountryCode(temp[16]);
				txnObj.setInterimCurrencyCode(temp[17]);
				txnObj.setInterimConversionRate("" + temp[14]);		
				txnObj.setSendInterimConversionRate("" + temp[13]);
			}
			else
			{
				//might need to changes in proc if blank value is not accepted
				//setting interim rate and sendamt as 0 as it will be not be used in these cases
				txnObj.setInterimCountryCode("");
				txnObj.setInterimCurrencyCode("");
				txnObj.setInterimConversionRate("0");
				txnObj.setInterimSendAmount("0");
				txnObj.setSendInterimConversionRate("0");
			}
			
			//use in case of best rate as per deal
			if("IUK".equals(txnObj.getSendGroupId()))
			{
				txnObj.setLiveRateS(temp[21]);
				txnObj.setLiveRateI(temp[22]);
				txnObj.setDealRateS(temp[13]);
				txnObj.setDealRateI(temp[14]);
				setMinConversionRate(temp, txnObj.getDecimalValue());
			}
			else
			{
				if("ALN".equals(txnObj.getSendGroupId()))
				{
					conversionRate			= Double.parseDouble(temp[0]);
				}
				else
				{
					if(null == txnObj.getMarketExchangeRate())
						txnObj.setMarketExchangeRate(temp[0]);
					
					if(null != temp[15] && null != txnObj.getMarketExchangeRate())
					{
						if(Double.parseDouble(temp[15]) > Double.parseDouble(txnObj.getMarketExchangeRate()))
							conversionRate		= Double.parseDouble(txnObj.getMarketExchangeRate());
						else
							conversionRate		= Double.parseDouble(temp[15]);
					}
					else if(null != temp[15])
						conversionRate			= Double.parseDouble(temp[15]);
					else if(null != txnObj.getMarketExchangeRate())
						conversionRate			= Double.parseDouble(txnObj.getMarketExchangeRate());
					else
						conversionRate			= Double.parseDouble(temp[0]);	
				}
			}	
			
			String isGroupSpreadApplicable = temp[2] == null ? "" : temp[2];
			String isRGSpreadApplicable = temp[4] == null ? "" : temp[4];
			String totalSprad = "";
			
			double recvTotalSpread = 0.0;			
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") && Double.parseDouble(temp[1] == null ?  "0.0" : temp[1]) > 0.0)) 
			{
				recvTotalSpread += Double.parseDouble(temp[1] == null ?  "0.0" : temp[1]);
			}
			
			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  Double.parseDouble(temp[3] == null ?  "0.0" : temp[3]) > 0.0)) 
			{
				recvTotalSpread += Double.parseDouble(temp[3] == null ?  "0.0" : temp[3]);
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}
			
			if("N".equals(isGroupSpreadApplicable) && "N".equals(isRGSpreadApplicable))
			{
				totalSprad ="0.000";
			}
			else
				totalSprad = ""+recvTotalSpread;
				
			/*rateData.add("" + conversionRate);
			rateData.add(totalSprad);
			rateData.add(temp[6] == null ? "" : temp[6]);
			rateData.add(temp[12] == null ? "" : temp[12]);*/
			
			txnObj.setBncConversionRate(temp[0] == null ? "0.0" : temp[0]);
			txnObj.setBncTotalspread(temp[5] == null ? "0.0" : temp[5]);
			txnObj.setBncRateFlatPercFlag(temp[6] == null ? "F" : temp[6]);
			txnObj.setBncOutwardFlag(temp[12] == null ? "N" : temp[12]);
			
			txnObj.setBncRateFlag(true);
			
			rateFlag = "Y";
			
			Logger.log("Bank Branch Currency Rate Flag :"+rateFlag+": and data :"+rateData+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
		}
		
		return rateFlag;
	}
	
	public ArrayList getAgencyRateDetails(TransactionDataObj txnObj) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		query.append("  SELECT 									");
		query.append("      conversionRate,						");//0
		query.append("  	groupTxnSpread,						");
		query.append("  	isGroupSpreadApplicable,		 	");
		query.append("  	rgTxnSpread,					 	");
		query.append("  	isRGSpreadApplicable,			 	");
		query.append("  	totalSpread,					 	");//5
		query.append("  	flatPercFlag,					 	");
		query.append("  	groupConvSpread,				 	");
		query.append("  	isGroupConvSpreadApplicable,	  	");
		query.append("  	rgConvSpread,					 	");
		query.append("  	isRGConvSpreadApplicable,		 	");//10
		query.append("  	totalConvSpread,				 	");
		query.append("  	outwardFlag,					 	");//12
		
		query.append("		rangeType,							");//13
		query.append("		minRangeType,						");//14
		query.append("		maxRangeType,						");//15
		
		query.append("		txnSpread1,							");//16
		query.append("		txnSpread2							");//17
		
		query.append("  FROM AgentCurrencyRate WHERE 			");
		query.append("      agencyId = ?						");
		query.append("  AND	groupId	= ?						 	");
		query.append("  AND SLABID = 							");
		query.append("  (SELECT								  	");
		if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("		TOP 1				 	 		");  
		}
		query.append("  	SLABID								");
		query.append("  FROM 								 	");
		query.append("  	GroupCurrencyRate				 	");
		query.append("  WHERE 							 		");
		query.append("  		?								");
		query.append("  BETWEEN rangeFrom AND rangeTo			");
		query.append("  AND	groupId				= ?			 	");
		query.append("  AND	recordStatus		= 'A'			");
		query.append("  AND	sendCountryCode		= ?				");
		query.append("  AND	sendCurrencyCode	= ?				");
		query.append("  AND	recvCountryCode		= ?				");
		query.append("  AND	recvCurrencyCode	= ?				");
		query.append("  AND	recvMode			= ?				");
		query.append("  AND	sendModeCode		= ?				");
		query.append("  AND	programCode			= ?				");
		query.append("  AND	roleId				= ?				");
		query.append("  AND	processingPartner	= ?				");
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
		params.add(txnObj.getProcessingPartner());
		paramTypes.add(0);
			
		try
		{			
			Logger.log("Agency getAgencyRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgencyRateDetails GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("Agency Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			txnObj.setCurrencyRateDefine(true);
			
			txnObj.setAncConversionRate(temp[0] == null ? "0.0" : temp[0]);
			txnObj.setAncGroupTxnSpread(temp[1] == null ? "0.0" : temp[1]);
			txnObj.setAncIsGroupSpreadApplicable(temp[2] == null ? "N" : temp[2]);
			txnObj.setAncRgTxnSpread(temp[3] == null ? "0.0" : temp[3]);
			txnObj.setAncIsRGSpreadApplicable(temp[4] == null ? "N" : temp[4]);
			txnObj.setAncTotalspread(temp[5] == null ? "0.0" : temp[5]);
			txnObj.setAncRateFlatPercFlag(temp[6] == null ? "F" : temp[6]);
			txnObj.setAncGroupConvSpread(temp[7] == null ? "0.0" : temp[7]);
			txnObj.setAncIsGroupConvSpreadApplicable(temp[8] == null ? "N" : temp[8]);
			txnObj.setAncRgConvSpread(temp[9] == null ? "0.0" : temp[9]);
			txnObj.setAncIsRGConvSpreadApplicable(temp[01] == null ? "N" : temp[10]);
			txnObj.setAncTotalConvSpread(temp[11] == null ? "0.0" : temp[11]);
			txnObj.setAncOutwardFlag(temp[12] == null ? "N" : temp[12]);
			
			txnObj.setAncRangeType(temp[13] == null ? "" : temp[13]);
			txnObj.setAncMinRangeType(temp[14] == null ? "" : temp[14]);
			txnObj.setAncMaxRangeType(temp[15] == null ? "" : temp[15]);
			
			txnObj.setAncRateFlag(true);
			
			Logger.log("Agency Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
		}
		
		return result;
	}
	
	public ArrayList getBranchRateDetails(TransactionDataObj txnObj) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		query.append("  SELECT 									");
		query.append("      conversionRate,						");//0
		query.append("  	groupTxnSpread,						");
		query.append("  	isGroupSpreadApplicable,		 	");
		query.append("  	rgTxnSpread,					 	");
		query.append("  	isRGSpreadApplicable,			 	");
		query.append("  	totalSpread,					 	");//5
		query.append("  	flatPercFlag,					 	");
		query.append("  	groupConvSpread,				 	");
		query.append("  	isGroupConvSpreadApplicable,	  	");
		query.append("  	rgConvSpread,					 	");
		query.append("  	isRGConvSpreadApplicable,		 	");//10
		query.append("  	totalConvSpread,				 	");
		query.append("  	outwardFlag,					 	");//12
		
		query.append("		rangeType,							");//13
		query.append("		minRangeType,						");//14
		query.append("		maxRangeType,						");//15
		
		query.append("		txnSpread1,							");//16
		query.append("		txnSpread2							");//17
		
		query.append("  FROM BranchCurrencyRate WHERE 			");
		query.append("      agencyId = ?						");
		query.append("  AND branchId = ?						");
		query.append("  AND	groupId	= ?						 	");
		query.append("  AND SLABID = 							");
		query.append("  (SELECT								  	");
		if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("		TOP 1				 	 		");  
		}
		query.append("  	SLABID								");
		query.append("  FROM 								 	");
		query.append("  	GroupCurrencyRate				 	");
		query.append("  WHERE 							 		");
		query.append("  		?								");
		query.append("  BETWEEN rangeFrom AND rangeTo			");
		query.append("  AND	groupId				= ?			 	");
		query.append("  AND	recordStatus		= 'A'			");
		query.append("  AND	sendCountryCode		= ?				");
		query.append("  AND	sendCurrencyCode	= ?				");
		query.append("  AND	recvCountryCode		= ?				");
		query.append("  AND	recvCurrencyCode	= ?				");
		query.append("  AND	recvMode			= ?				");
		query.append("  AND	sendModeCode		= ?				");
		query.append("  AND	programCode			= ?				");
		query.append("  AND	roleId				= ?				");
		query.append("  AND	processingPartner	= ?				");
		query.append("  AND	isActive			= 'Y'			");
		if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("  AND rownum = 1							");
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
			query.append("  LIMIT 1						");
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
		params.add(txnObj.getProcessingPartner());
		paramTypes.add(0);
			
		try
		{			
			Logger.log("Branch getBranchRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBranchRateDetails GroupCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("11Branch Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			
			txnObj.setBncConversionRate(temp[0] == null ? "0.0" : temp[0]);
			txnObj.setBncGroupTxnSpread(temp[1] == null ? "0.0" : temp[1]);
			txnObj.setBncIsGroupSpreadApplicable(temp[2] == null ? "N" : temp[2]);
			txnObj.setBncRgTxnSpread(temp[3] == null ? "0.0" : temp[3]);
			txnObj.setBncIsRGSpreadApplicable(temp[4] == null ? "N" : temp[4]);
			txnObj.setBncTotalspread(temp[5] == null ? "0.0" : temp[5]);
			txnObj.setBncRateFlatPercFlag(temp[6] == null ? "F" : temp[6]);
			txnObj.setBncGroupConvSpread(temp[7] == null ? "0.0" : temp[7]);
			txnObj.setBncIsGroupConvSpreadApplicable(temp[8] == null ? "N" : temp[8]);
			txnObj.setBncRgConvSpread(temp[9] == null ? "0.0" : temp[9]);
			txnObj.setBncIsRGConvSpreadApplicable(temp[01] == null ? "N" : temp[10]);
			txnObj.setBncTotalConvSpread(temp[11] == null ? "0.0" : temp[11]);
			txnObj.setBncOutwardFlag(temp[12] == null ? "N" : temp[12]);
			
			txnObj.setBncRangeType(temp[13] == null ? "" : temp[13]);
			txnObj.setBncMinRangeType(temp[14] == null ? "" : temp[14]);
			txnObj.setBncMaxRangeType(temp[15] == null ? "" : temp[15]);
			
			txnObj.setBncRateFlag(true);
			
			//Logger.log("Agency Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.WARNING, txnObj.getSendGroupId());
			
		}
		
		return result;
	}
	
	public int insertExhRateDetails(ArrayList exchangeRateDetailsList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertUpdateResult			= -1;	
		int result                      = 1;
		StringBuffer updQry 			= new StringBuffer();	
		ArrayList data					= new ArrayList();
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exchangeRateDetailsList.get(0));
		
		try
		{
			if(!"IUS".equals((String)exchangeRateDetailsList.get(0)))
				data = checkExchangeRateExists((String)exchangeRateDetailsList.get(0), (String)exchangeRateDetailsList.get(1), (String)exchangeRateDetailsList.get(7), (String)exchangeRateDetailsList.get(16));
		
			if(data != null && data.size() > 0)
			{
				try
				{
					updQry.append("	Update  									");
					updQry.append("		UserExchangeRate  						");
					updQry.append("		set  									");
					updQry.append("			isActive = 'N'  					");
					updQry.append("	where  										");
					updQry.append("	 groupID	  = ? 	AND						");
					updQry.append("	 userId       = ? 						    ");
					
					if("IFR".equals((String)exchangeRateDetailsList.get(0)) || "RRR".equals((String)exchangeRateDetailsList.get(0)))
					{
						updQry.append(" AND sendModeCode = ?	");
						
						if("DAILY".equalsIgnoreCase((String)exchangeRateDetailsList.get(16) == null ? "" : (String)exchangeRateDetailsList.get(16)))
							updQry.append(" AND exchangeRate = '0.00' ");
						if("CUSTOM".equalsIgnoreCase((String)exchangeRateDetailsList.get(16) == null ? "" : (String)exchangeRateDetailsList.get(16)))
							updQry.append(" AND exchangeRate != '0.00' ");
					}
					else
					{
						updQry.append("	AND exchangeRate != '0.00'		    	"); 
					}

					params.add(((String)exchangeRateDetailsList.get(0)));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(1));  
					paramTypes.add(0);
					
					if("IFR".equals((String)exchangeRateDetailsList.get(0)) || "RRR".equals((String)exchangeRateDetailsList.get(0)))
					{
						params.add((String)exchangeRateDetailsList.get(7));  
						paramTypes.add(0);
					}
					
					try 
					{
						insertUpdateResult = repository.executeQuery(updQry, params, paramTypes,(String)exchangeRateDetailsList.get(0));
						Logger.log(" 1. insertExhRateDetails UpdateResult : " + insertUpdateResult + "\n updQry : " + updQry + "\n params : " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
					}
					catch (Throwable t) 
					{
						Logger.log("Error in insertExhRateDetails inner", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
					}		
				}
				catch(Throwable t)
				{
					Logger.log("Error in insertExhRateDetails", "GroupCurrencyRate.java", "CurrencyRate",t, Logger.CRITICAL);
				}
				finally
				{
					params     = null;
					paramTypes = null;
					updQry     = null;
				}
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				if(insertUpdateResult != -9)
				{	
					insQry.append("	INSERT INTO  UserExchangeRate(	     ");
					insQry.append("	 groupId,							 "); //0
					insQry.append("	 userId,							 "); //1
					insQry.append("	 loginId,							 "); //1
					insQry.append("	 sendRoleId,						 "); //2
					insQry.append("	 sendCountryCode,					 "); //3
					insQry.append("	 sendCurrencyCode,					 "); //4
					insQry.append("	 recvCountryCode,					 "); //5
					insQry.append("	 recvCurrencyCode,					 "); //6
					insQry.append("	 sendModeCode,						 "); //7
					insQry.append("	 programCode,						 "); //8
					insQry.append("	 recvRoleId,						 "); //9
					insQry.append("	 exchangeRate,						 "); //10
					insQry.append("	 expiryDate,						 "); //11
					insQry.append("	 createdBy,							 "); //1
					insQry.append("	 createdUlId,						 "); 
					insQry.append("	 createdDate,						 "); 
					insQry.append("	 createdDate_tz,					 "); 
					insQry.append("	 isActive,							 "); //12
					insQry.append("	 userFlag,		    				 ");//13		
					insQry.append("	 currentExchangeRate,		    	 ");//14		
					insQry.append("	 sendAmount		    )				 ");//15		
					insQry.append("	 VALUES(							 "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 ?,							         "); 
					insQry.append("	 " + currentdatetime + "			 "); 
					
					if("SQL".equals(SQLRepository.getDatabaseType((String)exchangeRateDetailsList.get(0)))) {
						insQry.append(" , GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? , 	");
					} else {
						insQry.append(" , " + currentdatetime + " , ");
					}
					
					insQry.append("	 ?,									 "); 
					insQry.append("	 ?,									 "); 
					insQry.append("	 ?,									 "); 
					insQry.append("	 ?							        )"); 

					params.add((String)exchangeRateDetailsList.get(0));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(1));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(1));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(2));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(3));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(4));  
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(5));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(6));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(7));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(8)); 
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(9));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(10));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(11));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(1));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					
					if("SQL".equals(SQLRepository.getDatabaseType((String)exchangeRateDetailsList.get(0)))) {
						String timeZone_tz = "India Standard Time";
						if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
							timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
						
						params.add(timeZone_tz);
						paramTypes.add(0);
					}
					params.add((String)exchangeRateDetailsList.get(12));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(13));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(14));
					paramTypes.add(0);
					params.add((String)exchangeRateDetailsList.get(15));
					paramTypes.add(0);
					
					try 
					{
						insertUpdateResult = repository.executeQuery(insQry, params, paramTypes,(String)exchangeRateDetailsList.get(0));
						Logger.log(" 2. insertResult : " + insertUpdateResult + "\n insQry : " + insQry + "\n params : " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
					}
					catch (Throwable t) 
					{
						Logger.log("Error in enteredExchangeRateAction", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
						insertUpdateResult = -1;
					}
				}
			}	
			else
			{
				insQry.append("	INSERT INTO  UserExchangeRate(	     ");
				insQry.append("	 groupId,							 "); //0
				insQry.append("	 userId,							 "); //1
				insQry.append("	 loginId,							 "); //1
				insQry.append("	 sendRoleId,						 "); //2
				insQry.append("	 sendCountryCode,					 "); //3
				insQry.append("	 sendCurrencyCode,					 "); //4
				insQry.append("	 recvCountryCode,					 "); //5
				insQry.append("	 recvCurrencyCode,					 "); //6
				insQry.append("	 sendModeCode,						 "); //7
				insQry.append("	 programCode,						 "); //8
				insQry.append("	 recvRoleId,						 "); //9
				insQry.append("	 exchangeRate,						 "); //10
				insQry.append("	 expiryDate,						 "); //11
				insQry.append("	 createdBy,							 "); //1
				insQry.append("	 createdUlId,						 "); 
				insQry.append("	 createdDate,						 "); 
				insQry.append("	 isActive,							 "); //12
				insQry.append("	 userFlag,		    				 ");//13		
				insQry.append("	 currentExchangeRate,		    	 ");//14		
				insQry.append("	 sendAmount		    )				 ");//15		
				insQry.append("	 VALUES(							 "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 ?,							         "); 
				insQry.append("	 " + currentdatetime + ",	 "); 
				insQry.append("	 ?,									 "); 
				insQry.append("	 ?,									 "); 
				insQry.append("	 ?,									 "); 
				insQry.append("	 ?							        )"); 

				params.add((String)exchangeRateDetailsList.get(0));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(1));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(1));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(2));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(3));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(4));  
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(5));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(6));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(7));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(8)); 
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(9));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(10));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(11));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(1));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(12));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(13));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(14));
				paramTypes.add(0);
				params.add((String)exchangeRateDetailsList.get(15));
				paramTypes.add(0);
				
				try 
				{
					insertUpdateResult = repository.executeQuery(insQry, params, paramTypes,(String)exchangeRateDetailsList.get(0));
					Logger.log(" 3. insertResult : " +insertUpdateResult, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in enteredExchangeRateAction inner", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
					insertUpdateResult = -1;
				}	
			}
			
			if (insertUpdateResult != -1)
			{
				//Set Rate Alert SMS and Mail Event
				EventHandler eh = new EventHandler();
				eh.setGroupId((String)exchangeRateDetailsList.get(0));
				eh.setLoginId((String)exchangeRateDetailsList.get(1));
				eh.setUserId((String)exchangeRateDetailsList.get(1));
				eh.setEventName(Constants.RATEALERT_SET_MAIL);
				eh.raiseEvent();
				
				eh.setEventName(Constants.RATEALERT_SET_SMS);
				eh.raiseEvent();
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in enteredExchangeRateAction", "GroupCurrencyRate.java", "CurrencyRate",t, Logger.CRITICAL);
			insertUpdateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		return insertUpdateResult;	
	}

	public ArrayList checkExchangeRateExists(String groupId, String userId, String sendMode, String rateAlertType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectRecordQry	= new StringBuffer();
		
		selectRecordQry.append("SELECT groupId,userId FROM UserExchangeRate WHERE groupId = ? AND userId = ? ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		if("IFR".equals(groupId) || "RRR".equals(groupId))
		{
			selectRecordQry.append(" AND sendModeCode = ?	");
			
			params.add(sendMode);
			paramTypes.add(0);
			
			if("DAILY".equalsIgnoreCase(rateAlertType))
				selectRecordQry.append(" AND exchangeRate = '0.00' ");
			if("CUSTOM".equalsIgnoreCase(rateAlertType))
				selectRecordQry.append(" AND exchangeRate != '0.00' ");
		}
		else
		{
			selectRecordQry.append(" AND exchangeRate != '0.00' "); 
		}
		
		ArrayList recordData  = new ArrayList();
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			Logger.log(" checkExchangeRateExists selectRecordQry : " + selectRecordQry + "\n params : " + params + "\n recordData : " + recordData.size(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkExchangeRateExists", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
			recordData = null;
		}

		return recordData;
	}

	public double setMinConversionRate(String temp[], int getDecimalValue)
	{
		getDecimalValue = 4;
		//conversionRate		
		String liveRateS = "", liveRateI = "", dealRateS = "", dealRateI = "";
		String baseRateS = "", baseRateI = "", baseRate = "";
		
		liveRateS = temp[21];
		liveRateI = temp[22];
		dealRateS = temp[13];
		dealRateI = temp[14];
		
		if(null == liveRateS || "".equals(liveRateS))
			liveRateS = dealRateS;
		
		if(null == liveRateI || "".equals(liveRateI))
			liveRateI = dealRateI;
			
		if(null != dealRateS && !"".equals(dealRateS))
		{
			BigDecimal s1 = new BigDecimal(liveRateS);
			BigDecimal s2 = new BigDecimal(dealRateS);
			if(s1.compareTo(s2) > 0)
				baseRateS = dealRateS;
			else
				baseRateS = liveRateS;
		}
		else
		{
			baseRateS = liveRateS;
		}
		
		if(null != dealRateI && !"".equals(dealRateI))
		{
			BigDecimal r1 = new BigDecimal(liveRateI);
			BigDecimal r2 = new BigDecimal(dealRateI);
			if(r1.compareTo(r2) > 0)
				baseRateI = dealRateI;
			else
				baseRateI = liveRateI;
		}
		else
		{
			baseRateI = liveRateI;
		}
		
		if(baseRateS.substring(baseRateS.indexOf('.')+1,baseRateS.length()).length() > getDecimalValue){

			baseRateS = baseRateS.substring(0,baseRateS.indexOf('.')+(getDecimalValue+1));
		}
		
		if(baseRateI.substring(baseRateI.indexOf('.')+1,baseRateI.length()).length() > getDecimalValue){

			baseRateI = baseRateI.substring(0,baseRateI.indexOf('.')+(getDecimalValue+1));
		}
		
		Logger.log("setMinConversionRate baseRateS : " + baseRateS + " baseRateI : " + baseRateI, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				
		BigDecimal sr = new BigDecimal(baseRateS);
		BigDecimal rr = new BigDecimal(baseRateI);
		BigDecimal baseRateBD = sr.multiply(rr);
		
		conversionRate = Double.parseDouble(baseRateBD.toString());
		
		return conversionRate;
	}
	
	public ArrayList getRateAlertNotification(String groupId,String userId)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();	
		ArrayList result				= new ArrayList();

		/*query.append(" SELECT		 TOP 1						 ");
		query.append("      userExRateId	,					 ");
		query.append("      updatedDate							 ");
		query.append(" FROM										 ");
		query.append("		UserExchangeRate					 ");
		query.append(" WHERE		 							 ");
		query.append("		isActive = 'N'					     ");
		query.append("AND   groupId  = ?   						 ");
		query.append("AND   userId   = ?       					 ");
		query.append("AND   updatedDate  > DATEADD(DAY, -5, GETDATE())   ");
		query.append("ORDER BY updatedDate DESC                  ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);*/
		
		ArrayList userDistinctComboData = new ArrayList();
		
		try
		{
			userDistinctComboData = getUserExchangeRateData(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRateAlertNotifcation", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
		}
		
		if(userDistinctComboData != null && userDistinctComboData.size() > 0)
		{
			String temp[] = (String[]) userDistinctComboData.get(0);
			
			query.append(" SELECT		Top 1 					 ");
			query.append("      a.sendCountryCode	,			 ");//0
			query.append("      a.sendCurrencyCode	,			 ");//1
			query.append("      a.recvCountryCode	,			 ");//2
			query.append("      a.recvCurrencyCode	,			 ");//3
			query.append("      a.sendModeCode	,				 ");//4
			query.append("      b.programCode	,				 ");//5
			query.append("      a.exchangeRate	,			     ");//6
			query.append("      CONVERT(VARCHAR(10), a.expiryDate, 120) expiryDate	, ");//7
			query.append("      a.userFlag	,					 ");//8
			query.append("      b.conversionRate	,			 ");//9
			query.append("      b.totalspread	,				 ");//10
			query.append("      b.flatPercFlag	,				 ");//11
			query.append("      f.weightedBaseRate_S_I,			 ");//12
			query.append("      f.weightedBaseRate_I_R,			 ");//13
			query.append("      f.rate,							 ");//14
			query.append("      f.interimCountryCode,			 ");//15
			query.append("      f.interimCurrencyCode,			 ");//16
			query.append("      b.interimSendconvRate,			 ");//17
			query.append("      b.interimRecvconvRate,			 ");//18
			query.append("      a.updatedDate,			 		 ");//19
			query.append("      b.outwardFlag			 		 ");//20
			query.append(" FROM									 ");
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
			{
				query.append("		UserExchangeRate a LEFT JOIN (SELECT c.groupId,c.sendCountryCode,c.sendCurrencyCode,c.recvCountryCode,c.recvCurrencyCode,c.interimCountryCode,c.interimCurrencyCode,c.weightedBaseRate_S_I,c.weightedBaseRate_I_R,(c.weightedBaseRate_S_I * c.weightedBaseRate_I_R) AS \"RATE\" ");
			}
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
			{
				query.append("		UserExchangeRate a LEFT JOIN (SELECT c.groupId,c.sendCountryCode,c.sendCurrencyCode,c.recvCountryCode,c.recvCurrencyCode,c.interimCountryCode,c.interimCurrencyCode,c.weightedBaseRate_S_I,c.weightedBaseRate_I_R,(c.weightedBaseRate_S_I * c.weightedBaseRate_I_R) AS \"rate\" ");
			}
			else
			{
				query.append("		UserExchangeRate a LEFT JOIN (SELECT c.groupId,c.sendCountryCode,c.sendCurrencyCode,c.recvCountryCode,c.recvCurrencyCode,c.interimCountryCode,c.interimCurrencyCode,c.weightedBaseRate_S_I,c.weightedBaseRate_I_R,(c.weightedBaseRate_S_I * c.weightedBaseRate_I_R) AS 'Rate' ");
			}
			query.append(" FROM lotPosition c,agencyMaster d,GrpCntCurRCntCurICntCur e,GroupServices s WHERE c.groupId = ? AND c.groupID = s.groupId AND s.dealBookingFlag = 'Y' AND c.agencyId = ? AND c.sendCountryCode = ? AND c.sendCurrencyCode = ? AND c.recvCountryCode = ? ");
			query.append(" AND c.recvCurrencyCode = ? AND c.agencyId = d.agencyId AND d.isActive = 'Y' AND c.groupId = d.groupId AND c.sendCountryCode = e.sendCountryCode AND c.interimCountryCode = e.intCountryCode AND c.interimCurrencyCode = e.intCurrencyCode AND c.recvCountryCode = e.recvCountryCode AND c.recvCurrencyCode = e.recvCurrencyCode AND e.isActive = 'Y' )	f ON a.groupId = f.groupId	");
			query.append(" AND a.sendCountryCode = f.sendCountryCode		 			 ");
			query.append(" AND a.sendCurrencyCode = f.sendCurrencyCode				     ");
			query.append(" AND a.recvCountryCode = f.recvCountryCode				     ");
			query.append(" AND a.recvCurrencyCode = f.recvCurrencyCode,				     ");
			query.append(" (SELECT TOP 1 conversionRate,totalspread,flatPercFlag,interimSendconvRate,interimRecvconvRate,outwardFlag,programCode FROM				     ");
			query.append(" GroupCurrencyRate WHERE groupId = ? AND sendCountryCode = ? AND sendCurrencyCode = ? AND recvCountryCode				     ");
			query.append(" = ? AND recvCurrencyCode = ? AND sendModeCode = 'CIP' AND programCode = 'FERINST' AND isActive = 'Y'  AND  recordStatus = 'A' ORDER BY conversionRate DESC , totalspread ASC) b				     ");
			query.append(" WHERE a.groupId = ?				   	 	");
			//query.append(" AND a.isActive='Y'				    	");
			query.append(" AND a.sendCountryCode =?					");
			query.append(" AND a.sendCurrencyCode = ?				");
			query.append(" AND a.recvCountryCode = ?				");
			query.append(" AND a.recvCurrencyCode = ?				");
			query.append(" AND a.sendModeCode = 'CIP'				");
			query.append(" AND a.programCode = 'FERINST'				");
			// query.append(" AND FORMAT(a.expiryDate, 'yyyy-MM-dd 23:59:59') >= CONVERT(VARCHAR,GETDATE(), 120)				     ");
			query.append(" AND FORMAT(a.expiryDate, 'yyyy-MM-dd 23:59:59') >= " + rgUtil.convertDateFormat("CONVERT(VARCHAR,GETDATE(),120) ",groupId));
		 
			query.append(" AND a.userId  = ?			     		");
			query.append(" ORDER BY  a.updatedDate DESC			    ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(EnvProperties.getPropertyValue("AGENCYID_"+temp[0]));
			paramTypes.add(0);
			params.add(temp[1] == null ? "" : temp[1]);
			paramTypes.add(0);
			params.add(temp[2] == null ? "" : temp[2]);
			paramTypes.add(0);
			params.add(temp[3] == null ? "" : temp[3]);
			paramTypes.add(0);
			params.add(temp[4] == null ? "" : temp[4]);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(temp[1] == null ? "" : temp[1]);
			paramTypes.add(0);
			params.add(temp[2] == null ? "" : temp[2]);
			paramTypes.add(0);
			params.add(temp[3] == null ? "" : temp[3]);
			paramTypes.add(0);
			params.add(temp[4] == null ? "" : temp[4]);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(temp[1] == null ? "" : temp[1]);
			paramTypes.add(0);
			params.add(temp[2] == null ? "" : temp[2]);
			paramTypes.add(0);
			params.add(temp[3] == null ? "" : temp[3]);
			paramTypes.add(0);
			params.add(temp[4] == null ? "" : temp[4]);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRateAlertNotifcation", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
			}
			finally
			{	
				query	   = null;
				params     = null;
				paramTypes = null;
			}
		}
		
		return result;
	}
	
	public ArrayList getUserExchangeRateData(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT   DISTINCT                    ");
		query.append("		a.groupId,			 			");
		query.append("		a.sendCountryCode,			 	");
		query.append("		a.sendCurrencyCode,			 	");
		query.append("		a.recvCountryCode,			 	");
		query.append("		a.recvCurrencyCode,			 	");
		query.append("		a.sendModeCode,			 		");
		query.append("		a.programCode			 		");
		query.append(" FROM							 		");
		query.append("	UserExchangeRate a,GroupMaster b	");
		query.append(" WHERE					     		");
		query.append("		a.groupId = ?		        	");
		//query.append(" AND	a.isActive = 'Y'		      	");
		query.append(" AND	a.groupId = b.groupId       	");
		query.append(" AND	b.isActive ='Y'         		");
		// query.append(" AND	a.expiryDate >= CONVERT(VARCHAR, GETDATE(), 102)	");
		query.append(" AND	a.expiryDate >= "+ rgUtil.convertDateFormat("CONVERT(VARCHAR, GETDATE(),102)  ", groupId) );
	  
		query.append(" ORDER BY a.groupId ASC         		");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserExchangeRateData", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public String setMinConversionRateNotification(String temp[], int getDecimalValue)
	{
		getDecimalValue = 4;
		//conversionRate
		String liveRateS = "", liveRateI = "", dealRateS = "", dealRateI = "";
		String baseRateS = "", baseRateI = "", baseRate = "";
		
		liveRateS = temp[17];
		liveRateI = temp[18];
		dealRateS = temp[12];
		dealRateI = temp[13];
		
		Logger.log("inside setMinConversionRate liveRateS :"+liveRateS+": liveRateI :"+liveRateI+": dealRateS :"+dealRateS+": dealRateI :"+dealRateI+":", "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, temp[0]);
		
		if(null == liveRateS || "".equals(liveRateS))
			liveRateS = dealRateS;
		
		if(null == liveRateI || "".equals(liveRateI))
			liveRateI = dealRateI;
		
		if(null != dealRateS && !"".equals(dealRateS))
		{
			BigDecimal s1 = new BigDecimal(liveRateS);
			BigDecimal s2 = new BigDecimal(dealRateS);
			if(s1.compareTo(s2) > 0)
				baseRateS = dealRateS;
			else
				baseRateS = liveRateS;
		}
		else
		{
			baseRateS = liveRateS;
		}
		
		if(null != dealRateI && !"".equals(dealRateI))
		{
			BigDecimal r1 = new BigDecimal(liveRateI);
			BigDecimal r2 = new BigDecimal(dealRateI);
			if(r1.compareTo(r2) > 0)
				baseRateI = dealRateI;
			else
				baseRateI = liveRateI;
		}
		else
		{
			baseRateI = liveRateI;
		}
		
		if(baseRateS.substring(baseRateS.indexOf('.')+1,baseRateS.length()).length() > getDecimalValue){

			baseRateS = baseRateS.substring(0,baseRateS.indexOf('.')+(getDecimalValue+1));
		}
		
		if(baseRateI.substring(baseRateI.indexOf('.')+1,baseRateI.length()).length() > getDecimalValue){

			baseRateI = baseRateI.substring(0,baseRateI.indexOf('.')+(getDecimalValue+1));
		}
		
		BigDecimal sr = new BigDecimal(baseRateS);
		BigDecimal rr = new BigDecimal(baseRateI);
		BigDecimal baseRateBD = sr.multiply(rr);
		
		return baseRateBD.toString();
	}
	
	public ArrayList getSetRateAlertData(String groupId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();	
		ArrayList result				= new ArrayList();

		query.append(" SELECT		 							 ");
		query.append("      userExRateId	,					 ");
		query.append("      createdDate	,						 ");
		query.append("      expiryDate	,						 ");
		query.append("      updatedDate	,						 ");
		query.append("      isActive	,						 ");
		query.append("      exchangeRate						 ");
		query.append(" FROM										 ");
		query.append("		UserExchangeRate					 ");
		query.append(" WHERE		 							 ");
		query.append("		isActive = 'Y'					     ");
		query.append("AND   groupId  = ?   						 ");
		query.append("AND   userId   = ?       					 ");
		
		// query.append("AND   FORMAT(expiryDate, 'yyyy-MM-dd 23:59:59') >= CONVERT(VARCHAR,GETDATE(), 120)   ");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("AND   createdDate  <= sysdate 			 ");
			query.append("AND to_char(expirydate, 'yyyy-MM-dd 23:59:59') >= TO_CHAR(localtimestamp, 'YYYY-MM-DD HH24:MI:SS')"); 
		}
		else
		{
			query.append("AND   createdDate  <= GETDATE()  			 ");
			query.append("AND   FORMAT(expiryDate, 'yyyy-MM-dd 23:59:59') >= " + rgUtil.convertDateFormat("CONVERT(VARCHAR,GETDATE(),120)  ", groupId)); 
		}
		
		query.append("ORDER BY createdDate DESC                  ");
		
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
			Logger.log("Error in getSetRateAlertData", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getExpiryRateAlertData(String groupId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();	
		ArrayList result				= new ArrayList();

		query.append(" SELECT		 							 ");
		query.append("      userExRateId	,					 ");
		query.append("      createdDate		,					 ");
		query.append("      expiryDate		,					 ");
		query.append("      updatedDate		,					 ");
		query.append("      isActive		,					 ");
		query.append("      exchangeRate						 ");
		query.append(" FROM										 ");
		query.append("		UserExchangeRate					 ");
		query.append(" WHERE		 							 ");
		query.append("		isexpired = 'Y'					     ");
		query.append("AND   groupId  = ?   						 ");
		query.append("AND   userId   = ?       					 ");
		query.append("ORDER BY createdDate DESC                  ");
		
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
			Logger.log("Error in getExpiryRateAlertData", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;

	}

	public ArrayList getTransactionStatusLimitDaily(ArrayList txnLimit) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("  SELECT isnull(sum(totalSendAmountUS),0)	totalSendAmountUS	");
		query.append("  FROM (														");	
		
		query.append("  SELECT isnull(sum(a.sendAmountUS),0) totalSendAmountUS		");
		query.append("	FROM TransactionLimitDetails a,TransactionStatusDetails b 	");// 0
		query.append("	WHERE 														");// 1
		query.append("		a.rgtn = b.rgtn 										");// 2
		query.append("	AND a.groupId = ? 											");// 3
		query.append("	AND b.recordstatus ='A'										");// 4
		//query.append("	AND b.statusCode IN ('101','152','190') 				");// 5 		
		query.append("	AND b.statusCode NOT IN ('301','302','304','307') 			");
		query.append("	AND a.userId IN ("+(String)txnLimit.get(1)+")				");// 7
		
		//query.append(" 	AND	CONVERT(date,a.bookingDate) >= CONVERT(date,GETDATE()+ 1)");
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnLimit.get(0))))
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",(String)txnLimit.get(0)) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",(String)txnLimit.get(0)) + " ");
		else
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",(String)txnLimit.get(0)) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",(String)txnLimit.get(0)) + " ");
		
		query.append("	UNION ALL												");// 7
		
		query.append("	SELECT isnull(SUM(a.sendAmountUS),0) totalSendAmountUS  FROM transactionlimitdetails a WHERE a.groupId = ? AND a.userid IN("+(String)txnLimit.get(1)+") AND (a.rgtn IS NULL OR a.rgtn = '')		");// 7
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnLimit.get(0))))
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",(String)txnLimit.get(0)) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",(String)txnLimit.get(0)) + " ");
		else
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",(String)txnLimit.get(0)) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",(String)txnLimit.get(0)) + " ");
		
		query.append("	)s													");// 7
				
		params.add((String)txnLimit.get(0));
		paramTypes.add(0);
		//params.add((String)txnLimit.get(1));
		//paramTypes.add(0);
		params.add((String)txnLimit.get(2));
		paramTypes.add(0);
		params.add((String)txnLimit.get(3));
		paramTypes.add(0);
		
		params.add((String)txnLimit.get(0));
		paramTypes.add(0);
		//params.add((String)txnLimit.get(1));
		//paramTypes.add(0);
		params.add((String)txnLimit.get(2));
		paramTypes.add(0);
		params.add((String)txnLimit.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnLimit.get(0));
			Logger.log(" getTransactionStatusLimitDaily query : params : " + params + "\n result : " + result.size(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO,(String)txnLimit.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusLimitDaily", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,(String)txnLimit.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getTransactionStatusLimitDailyForLRS(String groupId, String sendUserId, String txnDateFrom,String txnDateTo) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("  SELECT isnull(sum(sendAmount),0)	sendAmount	");
		query.append("  FROM (														");	
		
		query.append("  SELECT isnull(sum(a.sendAmount),0) sendAmount		");
		query.append("	FROM TransactionLimitDetails a,TransactionStatusDetails b 	");// 0
		query.append("	WHERE 														");// 1
		query.append("		a.rgtn = b.rgtn 										");// 2
		query.append("	AND a.groupId = ? 											");// 3
		query.append("	AND b.recordstatus ='A'										");// 4
		//query.append("	AND b.statusCode IN ('101','152','190') 					");// 5 
		query.append("	AND b.statusCode NOT IN ('301','302','304','307') 			");
		query.append("	AND a.userId IN ("+sendUserId+")							");
		query.append("	AND UPPER(a.purpose) not like '%OVERSEAS TOUR PACKAGES%'		");// 7
		//query.append(" 	AND	CONVERT(date,a.bookingDate) >= CONVERT(date,GETDATE()+ 1)");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		else
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",groupId) + " ");
		
		query.append("	UNION ALL												");// 7
		
		query.append("	SELECT isnull(SUM(a.sendAmtINR),0) sendAmtINR  FROM transactionlimitdetails a WHERE a.groupId = ? AND a.userid IN ("+sendUserId+") AND UPPER(a.purpose) not like '%OVERSEAS TOUR PACKAGES%' AND (a.rgtn IS NULL OR a.rgtn = '')		");// 7
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		else
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",groupId) + " ");
		
		query.append("	)s													");// 7
				
		params.add(groupId);
		paramTypes.add(0);
		//params.add(sendUserId);
		//paramTypes.add(0);
		params.add(txnDateFrom);
		paramTypes.add(0);
		params.add(txnDateTo);
		paramTypes.add(0);
		
		params.add(groupId);
		paramTypes.add(0);
		//params.add(sendUserId);
		//paramTypes.add(0);
		params.add(txnDateFrom);
		paramTypes.add(0);
		params.add(txnDateTo);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(" getTransactionStatusLimitDailyForLRS query : "+ query +"\n params : " + params + "\n result : " + result.size(), "GroupCurrencyRate.java", "TCS_Calculation_Branch", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusLimitDailyForLRS", "GroupCurrencyRate.java", "TCS_Calculation_Branch", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getTransactionStatusLimitDailyForOverseas(String groupId, String sendUserId, String txnDateFrom,String txnDateTo) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("  SELECT isnull(sum(sendAmount),0) sendAmount 	");
		query.append("  FROM (														");	
		
		query.append("  SELECT isnull(sum(a.sendAmount),0) sendAmount		");
		query.append("	FROM TransactionLimitDetails a,TransactionStatusDetails b 	");// 0
		query.append("	WHERE 														");// 1
		query.append("		a.rgtn = b.rgtn 										");// 2
		query.append("	AND a.groupId = ? 											");// 3
		query.append("	AND b.recordstatus ='A'										");// 4
		//query.append("	AND b.statusCode IN ('101','152','190') 					");// 5 
		query.append("	AND b.statusCode NOT IN ('301','302','304','307') 			");
		query.append("	AND a.userId IN("+sendUserId+")								");// 7
		query.append("	AND UPPER(a.purpose) like '%OVERSEAS TOUR PACKAGES%'		");// 7
		//query.append(" 	AND	CONVERT(date,a.bookingDate) >= CONVERT(date,GETDATE()+ 1)");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		else
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",groupId) + " ");

		query.append("	UNION ALL												");// 7
		
		query.append("	SELECT isnull(SUM(a.sendAmount),0) sendAmount  FROM transactionlimitdetails a WHERE a.groupId = ? AND a.userid IN ("+sendUserId+") AND UPPER(a.purpose) like '%OVERSEAS TOUR PACKAGES%' AND (a.rgtn IS NULL OR a.rgtn = '')		");// 7
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		else
			query.append("	AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',120)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',120)",groupId) + " ");

		query.append("	)s													");// 7
				
		params.add(groupId);
		paramTypes.add(0);
		//params.add(sendUserId);
		//paramTypes.add(0);
		params.add(txnDateFrom);
		paramTypes.add(0);
		params.add(txnDateTo);
		paramTypes.add(0);
		
		params.add(groupId);
		paramTypes.add(0);
		//params.add(sendUserId);
		//paramTypes.add(0);
		params.add(txnDateFrom);
		paramTypes.add(0);
		params.add(txnDateTo);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(" getTransactionStatusLimitDailyForOverseas query :" + query+"\n params : " + params + "\n result : " + result.size(), "GroupCurrencyRate.java", "TCS_Calculation_Branch", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusLimitDailyForOverseas", "GroupCurrencyRate.java", "TCS_Calculation_Branch", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getGroupRateAlertConfig(String groupId)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result=new ArrayList();

		StringBuffer query 				= new StringBuffer();		

		query.append(" SELECT									 ");
		query.append("      groupid,							 ");//0
		query.append("		alertType,							 ");//1
		query.append("		maxAlertCount,						 ");//2
		query.append("		thresholdValue,						 ");//3
		query.append("		isActive							 ");//4
		query.append(" FROM										 ");
		query.append("		groupRateAlertConfig				 ");
		query.append(" WHERE		 							 ");
		query.append("   	isActive 	  ='Y'        	 		 ");
		query.append("AND	groupId= ?			                 ");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRateAlertConfig", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,groupId);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public String getCntCurrOutwardFlag(ArrayList outwardData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result = new ArrayList();

		String outwardFlag = "";
		StringBuffer query 				= new StringBuffer();		

		query.append(" SELECT									");
		query.append("      a.outwardFlag						");//0
		query.append(" FROM										");
		query.append("		GroupCurrencyRate a				 	");
		query.append(" WHERE		 							");
		query.append(" 		a.groupId			= ?				"); 
		query.append(" AND	a.recordStatus		= 'A'			");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		query.append(" AND	a.sendModeCode		= ?				");
		query.append(" AND	a.programCode		= ?				");
		query.append(" AND	a.recvMode			= ?				");
		query.append(" AND	a.isActive			= 'Y'			");
		
		params.add((String)outwardData.get(0));
		paramTypes.add(0);
		params.add((String)outwardData.get(1));
		paramTypes.add(0);
		params.add((String)outwardData.get(2));
		paramTypes.add(0);
		params.add((String)outwardData.get(3));
		paramTypes.add(0);
		params.add((String)outwardData.get(4));
		paramTypes.add(0);
		params.add((String)outwardData.get(5));
		paramTypes.add(0);
		params.add((String)outwardData.get(6));
		paramTypes.add(0);
		params.add((String)outwardData.get(7));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)outwardData.get(0));
			
			if(null != result && result.size() > 0)
			{
				String [] temp = (String [])result.get(0);
				outwardFlag = temp[0] == null ? "N" : temp[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurrOutwardFlag", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,(String)outwardData.get(0));
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}
		return outwardFlag;
	}
	
	 public TransactionDataObj computeCurrencyRateBigDecimal(TransactionDataObj txnObj) {
			
			if("ALN".equals(txnObj.getSendGroupId()))
			{
				Logger.log("In computeCurrencyRate for :"+txnObj.getSendCountryCode()  + "-" + txnObj.getSendCurrencyCode()  + "-" + txnObj.getRecvCountryCode()  + "-" + txnObj.getRecvCurrencyCode(), "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
			}

			txnObj = getGroupConversionRateBigDecimal(txnObj);

			if("ALN".equals(txnObj.getSendGroupId()))
			{
				Logger.log("After getGroupConversionRate() In computeCurrencyRate for :"+txnObj.getSendCountryCode()  + "-" + txnObj.getSendCurrencyCode()  + "-" + txnObj.getRecvCountryCode()  + "-" + txnObj.getRecvCurrencyCode()+"::conversionRate :"+conversionRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
			}
			
			if(txnObj.isCurrencyRateDefine())
			{
				//netTransactionAmt = Double.parseDouble(txnObj.getTransactionNetAmount());	
				
				netTransactionAmtBD =  new BigDecimal("" + txnObj.getTransactionNetAmount()).setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
				//Logger.log("netTransactionAmt(get) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
				if(isGroupSpreadApplicable.equalsIgnoreCase("Y") || (isGroupSpreadApplicable.trim().equalsIgnoreCase("") &&  groupTxnSpreadBD.compareTo(BigDecimal.ZERO) > 0)) {

					//totalSpread += groupTxnSpread;
					//totalSpreadBD =  new BigDecimal("" + groupTxnSpread);
					totalSpreadBD = totalSpreadBD.add(groupTxnSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
					if("ALN".equals(txnObj.getSendGroupId())){
						txnObj.setGroupTxnSpread(""+groupTxnSpreadBD.toPlainString());
					}
					else {
						txnObj.setGroupTxnSpread(""+groupTxnSpreadBD);
					}
				}
				else
				{
					txnObj.setGroupTxnSpread("0");
				}

				// If RG spread is to be applied then add it to totalSpread
				if(isRGSpreadApplicable.equalsIgnoreCase("Y") || (isRGSpreadApplicable.trim().equalsIgnoreCase("") &&  rgTxnSpreadBD.compareTo(BigDecimal.ZERO) > 0)) {

					//totalSpread += rgTxnSpread;
					//totalSpreadBD =  new BigDecimal("" + rgTxnSpread);
					totalSpreadBD = totalSpreadBD.add(rgTxnSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
					if("ALN".equals(txnObj.getSendGroupId())){
						txnObj.setRgTxnSpread(""+rgTxnSpreadBD.toPlainString());
					}
					else {
						txnObj.setRgTxnSpread(""+rgTxnSpreadBD);
					}
				}
				else
				{
					txnObj.setRgTxnSpread("0");
				}
				
				if(txnSpread1BD.compareTo(BigDecimal.ZERO) > 0) {

					//totalSpread += txnSpread1;
					//totalSpreadBD =  new BigDecimal("" + txnSpread1);
					totalSpreadBD = totalSpreadBD.add(txnSpread1BD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
					if("ALN".equals(txnObj.getSendGroupId())){
						txnObj.setTxnSpread1(""+txnSpread1BD.toPlainString());
					}
					else {
						txnObj.setTxnSpread1(""+txnSpread1BD);
					}
				}
				else
				{
					txnObj.setTxnSpread1("0");
				}
				
				if(txnSpread2BD.compareTo(BigDecimal.ZERO) > 0) {

					//totalSpread += txnSpread2;
					//totalSpreadBD =  new BigDecimal("" + txnSpread2);
					totalSpreadBD = totalSpreadBD.add(txnSpread2BD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
					if("ALN".equals(txnObj.getSendGroupId())){
						txnObj.setTxnSpread2(""+txnSpread2BD.toPlainString());
					}
					else {
						txnObj.setTxnSpread2(""+txnSpread2BD);
					}
					
				}
				else
				{
					txnObj.setTxnSpread1("0");
				}
				
				if(isMearchSpreadApplicable.equalsIgnoreCase("Y")) {

					//totalSpread += merchTxnSpread;
					//totalSpreadBD =  new BigDecimal("" + txnSpread2);
					totalSpreadBD = totalSpreadBD.add(merchTxnSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
					if("ALN".equals(txnObj.getSendGroupId())){
						txnObj.setMerchTxnSpread(""+merchTxnSpreadBD.toPlainString());
					}
					else {
						txnObj.setMerchTxnSpread(""+merchTxnSpreadBD);
					}
					
				}
				else
				{
					txnObj.setMerchTxnSpread("0");
				}
				
				//DecimalFormat dfExRate = new DecimalFormat("#.00###");
				
				//promo start for spread waiver
				
				if(txnObj.isPromoApplicable())
				{
					if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
					{
						for(Map.Entry map : txnObj.getPromoMap().entrySet())
						{
							PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
							
							if("SW".equalsIgnoreCase(promoDto.getPromoType()))
							{
								//totalSpread = 0.0d;
								totalSpreadBD =  new BigDecimal("" + "0.0").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							}
						}
					}
				}
				
				//promo end for spread waiver
				
				Logger.log("In computeCurrencyRate() before calculation conversionRate :"+conversionRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				
				
				if(txnObj.getSendGroupId().equals("ALN"))  {
					
					if(flatPercFlag.equals("F"))
					{
						if(outwardFlag.equals("Y"))
						{
							//netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
							//netConversionRate	= Double.parseDouble("" + conversionRate);
							netConversionRateBD =  new BigDecimal("" + conversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						}
						else
						{
							//netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
							//netConversionRate	= Double.parseDouble("" + conversionRate);
							netConversionRateBD =  new BigDecimal("" + conversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						}
					}
					else
					{
						if(outwardFlag.equals("Y"))
						{
							//netConversionRate	= conversionRate * (1 + totalSpread);
							//netConversionRate	= conversionRate * (1);
							netConversionRateBD =  new BigDecimal("" + conversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						}
						else
						{
							BigDecimal netConversionRate_bd =  new BigDecimal("0").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							BigDecimal conversionRate_bd =  new BigDecimal("" + conversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());//.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							BigDecimal totalSpread_bd =  new BigDecimal(""+ totalSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							
							Logger.log("before calculation conversionRate_bd :"+conversionRate_bd+": totalSpread_bd :"+totalSpread_bd, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
							
							//netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd));
							netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1"))).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							
							//netConversionRate = Double.parseDouble("" +  netConversionRate_bd);
							netConversionRateBD =  new BigDecimal("" + netConversionRate_bd).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							
							Logger.log("after : netConversionRate :"+netConversionRate+"netConversionRate_bd :"+netConversionRate_bd, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
							
							
							//netConversionRate	= conversionRate * (1 - totalSpread);
						}
					}
				}
				else  // for diff groupId
				{
					if(flatPercFlag.equals("F"))
					{
						if(outwardFlag.equals("Y"))
						{
							//netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate + totalSpread));
							netConversionRateBD	= new BigDecimal("" +conversionRateBD.add(totalSpreadBD)).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());;
						}
						else
						{
							//netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
							netConversionRateBD	= new BigDecimal("" + conversionRateBD.subtract(totalSpreadBD)).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						}
					}
					else
					{
						if(outwardFlag.equals("Y"))
						{
							//netConversionRate	= conversionRate * (1 + totalSpread);
							netConversionRateBD	= conversionRateBD.multiply(totalSpreadBD.add(new BigDecimal(1))).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());;
						}
						else
						{
							BigDecimal netConversionRate_bd =  new BigDecimal("0").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							BigDecimal conversionRate_bd =  new BigDecimal("" + conversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());//.setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							BigDecimal totalSpread_bd =  new BigDecimal(""+ totalSpreadBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							
							Logger.log("before calculation conversionRate_bd :"+conversionRate_bd+": totalSpread_bd :"+totalSpread_bd, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
							
							netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd)).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());;
							
							//netConversionRate = Double.parseDouble("" +  netConversionRate_bd);
							netConversionRateBD = new BigDecimal("" +  netConversionRate_bd).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
														
							Logger.log("after : netConversionRate :"+netConversionRate+"netConversionRate_bd :"+netConversionRate_bd, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
							
							
							//netConversionRate	= conversionRate * (1 - totalSpread);
						}
					}
				}
				
				Logger.log("after calculation netConversionRate :"+netConversionRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				
				
				String tempNetConversionRate = netConversionRateBD + "";
				
				/*if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > txnObj.getDecimalValue()){

					tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
				}

				netConversionRate = Double.parseDouble(tempNetConversionRate);	*/
				
				
				//rate before applying extra rate promo
				txnObj.setRateWithoutPromo(""+netConversionRateBD);		
				
				//promo start
				
				BigDecimal netConvRate = new BigDecimal(""+netConversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
				BigDecimal actualNetConvRate = new BigDecimal(""+netConversionRateBD).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());

				Logger.log("netConvRate :"+netConvRate +" actualNetConvRate :"+actualNetConvRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				
				txnObj.setConversionRateApplied(""+netConvRate);

				BigDecimal promoValue;
				if(txnObj.isPromoApplicable())
				{
					if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() > 0)
					{
						for(Map.Entry map : txnObj.getPromoMap().entrySet())
						{
							PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
							
							if("EP".equalsIgnoreCase(promoDto.getPromoType()))
							{	
								if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
								{
									if(null != promoDto.getPromoValue())
									{	
										 promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
										 
										if(outwardFlag.equals("Y"))
										{
											//netConversionRate = (netConversionRate * 100) - (Double.parseDouble(promoDto.getPromoValue())* 100);
										
											 netConvRate = netConvRate.subtract(promoValue);
										}
										else
										{
											//netConversionRate = (netConversionRate * 100) + (Double.parseDouble(promoDto.getPromoValue())* 100);
											 netConvRate = netConvRate.add(promoValue);
										}
										
										//netConversionRate = netConversionRate / 100;
									}
								}
								else // for P - percentage 
								{
									if(null != promoDto.getPromoValue())
									{	
										BigDecimal staticValue = new BigDecimal("1").setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
										
										promoValue = new BigDecimal(""+promoDto.getPromoValue()).setScale(4, txnObj.getExRateRoundingOption());// for percentage less than 1 
										
										if(outwardFlag.equals("Y"))
										{
											BigDecimal extraValue  = actualNetConvRate.subtract(netConvRate);

											//netConversionRate = netConversionRate * (1 - Double.parseDouble(promoDto.getPromoValue()));
											promoValue = staticValue.subtract(promoValue);
											
											if(Double.parseDouble(""+extraValue) > 0)
											{
												netConvRate = extraValue.subtract(actualNetConvRate.multiply(promoValue));
											}
											else
											{
												netConvRate = netConvRate.multiply(promoValue);
											}
										}
										else
										{
											BigDecimal extraValue  = netConvRate.subtract(actualNetConvRate);
											// = netConversionRate * (1 + Double.parseDouble(promoDto.getPromoValue()));	
											
											promoValue = staticValue.add(promoValue);
											
											if(Double.parseDouble(""+extraValue) > 0)
											{
												netConvRate = extraValue.add(actualNetConvRate.multiply(promoValue));
											}
											else
											{
												netConvRate = netConvRate.multiply(promoValue);
											}
										}
									}
								}
							}
						}
					}
				}
				Logger.log("netConvRate :"+netConvRate, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
				
				//promo end
				
				//netConversionRate = Double.parseDouble(""+netConvRate);
				netConversionRateBD = new BigDecimal(""+netConvRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
				
				tempNetConversionRate = netConversionRateBD + "";
				
				/*if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > txnObj.getDecimalValue()){

					tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
				}*/

				netConversionRateBD = new BigDecimal(tempNetConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
				
				netConvRate = new BigDecimal(tempNetConversionRate).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
				
				Logger.log("netConvRate :"+netConvRate+": netConversionRateBD :"+netConversionRateBD, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());

				BigDecimal netTxnAmt = new BigDecimal(""+netTransactionAmtBD).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());

				BigDecimal bigDestinationAmt;
				//Final Destination Amount = (Transaction Amount - Fee Charged) * (Conversion Rate * (1 -  Total Spread)) - fircFee
				//Logger.log("netTransactionAmt(before cal) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
				//Logger.log("netConversionRate(before cal) : "+netConversionRate, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
				
				if(outwardFlag.equals("Y"))
				{
					//destinationAmt		= (netTransactionAmt / netConversionRate);
					bigDestinationAmt = netTxnAmt.divide(netConvRate, txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
				}
				else
				{
					bigDestinationAmt = netTxnAmt.multiply(netConvRate);
					//destinationAmt		= (netTransactionAmt * netConversionRate);
				}

				//destinationAmt = Double.parseDouble(""+bigDestinationAmt);
				destinationAmtBD = bigDestinationAmt;

				
				Logger.log("destinationAmt(cal) : "+destinationAmtBD + " : " + netTxnAmt + " : " + bigDestinationAmt + " : " + txnObj.getDestAmtDecimals() + " : " + txnObj.getRoundingOption(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.DEBUG,txnObj.getSendGroupId());
				
				//Logger.log("bigDestinationAmt(bigdeci) : "+bigDestinationAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
				//bigDestinationAmt = bigDestinationAmt.setScale(2,BigDecimal.ROUND_UP);	
				bigDestinationAmt = bigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
				
				//Logger.log("bigDestinationAmt(ROUND) : "+bigDestinationAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);

				txnObj.setConversionRateApplied(""+netConversionRateBD);
				txnObj.setConversionRate(""+conversionRateBD);
				txnObj.setTotalSpread(""+totalSpreadBD);
				txnObj.setCurrRateFlatPercFlag(""+flatPercFlag);
				txnObj.setTransactionDestinationAmount(""+bigDestinationAmt);
				txnObj.setNetConversionRate(""+netConversionRateBD);
				txnObj.setOutwardTransactionFlag(outwardFlag);
				txnObj.setOutwardFlag(outwardFlag);
				
				txnObj.setCurrencyRateDefine(true);
				
				txnObj.setIsGroupSpreadApplicable(isGroupSpreadApplicable);
				txnObj.setIsRGSpreadApplicable(isRGSpreadApplicable);
				txnObj.setIsMerchSpreadApplicable(isMearchSpreadApplicable);
				
				if(null != rateCode && !"".equals(rateCode) && "FDB".equals((txnObj.getSendGroupId())))
				{
					txnObj.setTxnSessionId(rateCode);
				}
				
				//get interim currency rate	
				if(null != txnObj.getInterimCountryCode() && !"".equals(txnObj.getInterimCountryCode()))
				{
					String interimConversionRate = txnObj.getSendInterimConversionRate();
					//double interimSendAmount = 0.00;	
					
					BigDecimal interimSendAmount=new BigDecimal("0.0 ");
					/*String totalSpread = "0.0";
					
					interimConversionRate = String.valueOf(Double.parseDouble(interimConversionRate) - (Double.parseDouble(interimConversionRate) * Double.parseDouble(totalSpread)));
					
					if(interimConversionRate.substring(interimConversionRate.indexOf('.')+1,interimConversionRate.length()).length() > 2)
					{
						interimConversionRate = interimConversionRate.substring(0,interimConversionRate.indexOf('.')+3);
					}
					
					//interimSendAmount = (netConversionRate / Double.parseDouble(""+interimConversionRate)) * Double.parseDouble(""+txnObj.getTransactionAmount());
					
					Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
					String tempInterimRate = (netConversionRate / Double.parseDouble(""+interimConversionRate)) + "";
					
					Logger.log("Checkkkk tempInterimRate :"+tempInterimRate+": TransactionAmount :"+txnObj.getTransactionAmount()+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
					if(tempInterimRate.substring(tempInterimRate.indexOf('.')+1,tempInterimRate.length()).length() > txnObj.getDecimalValue()){

						tempInterimRate = tempInterimRate.substring(0,tempInterimRate.indexOf('.')+(txnObj.getDecimalValue()+1));
					}
					Logger.log("Checkkkk2 tempInterimRate :"+tempInterimRate+": TransactionAmount :"+txnObj.getTransactionAmount()+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
					*/
					
					Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
					
					/*if(interimConversionRate.substring(interimConversionRate.indexOf('.')+1,interimConversionRate.length()).length() > txnObj.getDecimalValue())
					{
						interimConversionRate = interimConversionRate.substring(0,interimConversionRate.indexOf('.')+(txnObj.getDecimalValue()+1));
					}
					Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
					*/
					
					//interimSendAmount = Double.parseDouble(interimConversionRate) * Double.parseDouble(""+txnObj.getTransactionAmount());
					interimSendAmount =  new BigDecimal(""+(interimConversionRate)).multiply(new BigDecimal(""+txnObj.getTransactionAmount()));

					Logger.log("Checkkkk interimConversionRate :"+interimConversionRate+": TransactionAmount :"+txnObj.getTransactionAmount()+": netConversionRate :"+netConversionRate+": interimSendAmount :"+interimSendAmount+":", "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
					
					BigDecimal bigInterimSendAmt = new BigDecimal("" + interimSendAmount);
					//bigInterimSendAmt = bigInterimSendAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
					bigInterimSendAmt = bigInterimSendAmt.setScale(4, txnObj.getSendAmtRoundingOption());
					
					
					txnObj.setInterimSendAmount("" + bigInterimSendAmt);
					txnObj.setInterimConversionRate("" + interimConversionRate);
					
					Logger.log("InterimSendAmount : " + "[" + interimSendAmount + ", " + interimConversionRate + ", " +  txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
					
				}
				//get interim currency rate			
			}
			else
			{
				currRateErrCode = "CRERR1001";
				currRateErrMsg = "Currency Rate Not Define.";
				Logger.log("Currency Rate not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
				
				if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
				{
					txnObj.setTxnErrCode(currRateErrCode);
					txnObj.setTxnErrMsg(currRateErrMsg);
					txnObj.setTxnErrParam(currRateErrParam);
				}
			}		

			Logger.log(" Currency Rate Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
				+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
				+ "Group Txn Spread : " + txnObj.getGroupTxnSpread() + "\n"
				+ "RG Txn Spread : " + txnObj.getRgTxnSpread() + "\n"
				+ "Txn Spread1 : " + txnObj.getTxnSpread1() + "\n"
				+ "Txn Spread2 : " + txnObj.getTxnSpread2() + "\n"
				+ "Merchant Txn Spread : " + txnObj.getMerchTxnSpread() + "\n"
				+ "Conversion Rate : " + txnObj.getConversionRate() + "\n"
				+ "Conversion Rate without promo : " + txnObj.getRateWithoutPromo() + "\n"
				+ "Net Conversion Rate : " + txnObj.getNetConversionRate() + "\n"
				+ "Flat Perc Flag : " + txnObj.getCurrRateFlatPercFlag() + "\n"
				+ "Total Spread : " + txnObj.getTotalSpread() + "\n"
				+ "Is Currency Rate Define : " + txnObj.isCurrencyRateDefine() + "\n"
				
				+ "IsGroupSpreadApplicable : " + txnObj.getIsGroupSpreadApplicable() + "\n"
				+ "IsRGSpreadApplicable : " + txnObj.getIsRGSpreadApplicable() + "\n"
				+ "IsMerchSpreadApplicable : " + txnObj.getIsMerchSpreadApplicable() + "\n"

				
				+ "Txn Dest Amt : " + txnObj.getTransactionDestinationAmount() + "\n"			
				+ "Outward Flag : " + txnObj.getOutwardTransactionFlag() + "\n"			
				+ "Conversion Rate Error Code : " + txnObj.getTxnErrCode() + "\n"
				+ "Conversion Rate Error Message : " + txnObj.getTxnErrMsg() + "\n"
				+ "Conversion Rate Error Param : " + txnObj.getTxnErrParam() + "\n"			
				, "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());

			return txnObj;
		}
	 
	 public TransactionDataObj getGroupConversionRateBigDecimal(TransactionDataObj txnObj) {
			
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query = new StringBuffer();
			ArrayList result = new ArrayList();	

			txnObj.setCurrencyRateDefine(false);
			
			//double amount		= Double.parseDouble(txnObj.getTransactionAmount());
			//double roundAmount	= Math.ceil(amount);	
			BigDecimal amountBD = new BigDecimal(txnObj.getTransactionAmount()).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption());
			
			if(txnObj.isFixConversionRateDefine())
			{
				Logger.log("Fixed Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
				
				txnObj.setCurrencyRateDefine(true);

				//conversionRate			= Double.parseDouble(txnObj.getFixConversionRate());

				conversionRateBD			= new BigDecimal(txnObj.getFixConversionRate()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
				
				//conversionRate			= Double.parseDouble(txnObj.getFixConversionRate());
				groupTxnSpreadBD			= new BigDecimal(txnObj.getFixGroupTxnSpread()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
				
				isGroupSpreadApplicable		= txnObj.getFixIsGroupSpreadApplicable();	
				
				
				rgTxnSpreadBD				= new BigDecimal(txnObj.getFixRgTxnSpread()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
				
				isRGSpreadApplicable		= txnObj.getFixIsRGSpreadApplicable();
				flatPercFlag				= txnObj.getFixCurrRateFlatPercFlag();	
				
				txnSpread1BD				= new BigDecimal(txnObj.getFixTxnSpread1()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());	
				txnSpread2BD				= new BigDecimal(txnObj.getFixTxnSpread2()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());	
				
				groupConvSpreadBD			= new BigDecimal(txnObj.getFixGroupTxnSpread()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());			
				isGroupConvSpreadApplicable	= txnObj.getFixIsGroupSpreadApplicable();
				rgConvSpreadBD				= new BigDecimal(txnObj.getFixRgTxnSpread()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());						
				isRGConvSpreadApplicable	= txnObj.getFixIsRGSpreadApplicable();
				outwardFlag					= txnObj.getFixOutwardFlag();
				
				merchTxnSpreadBD			= new BigDecimal(txnObj.getFixMerchTxnSpread()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());		
				isMearchSpreadApplicable	= txnObj.getFixIsMerchSpreadApplicable();				
			}
			else
			{
				/*query.append(" SELECT								");  		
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
				query.append("		totalConvSpread,				"); 
				query.append("		outwardFlag						"); //12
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
				query.append(" AND	isActive			= 'Y'	");*/
				
				if(txnObj.getSendGroupId().equals("ALN") && (txnObj.getProcessingPartner() == null || txnObj.getProcessingPartner().equals("")))
				{
					result = getBranchExchangeRate("MAX",txnObj);
				}
				else
				{			
					query.append(" SELECT								");  		
					query.append("		a.conversionRate,				"); //0
					query.append("		a.groupTxnSpread,				"); 
					query.append("		a.isGroupSpreadApplicable,		"); 
					query.append("		a.rgTxnSpread,					"); 
					query.append("		a.isRGSpreadApplicable,			"); 
					query.append("		a.totalSpread,					"); //5
					query.append("		a.flatPercFlag,					"); 
					query.append("		a.groupConvSpread,				"); 
					query.append("		a.isGroupConvSpreadApplicable,	");  
					query.append("		a.rgConvSpread,					"); 
					query.append("		a.isRGConvSpreadApplicable,		"); //10
					query.append("		a.totalConvSpread,				"); 
					query.append("		a.outwardFlag,					"); //12
		
					query.append("		e.weightedBaseRate_S_I,			"); //13
					query.append("		e.weightedBaseRate_I_R,			"); //14
					query.append("		e.rate,							"); //15
					query.append("		e.interimCountryCode,			"); //16
					query.append("		e.interimCurrencyCode,			"); //17
					
					query.append("		f.liverate,						"); //18
					query.append("		f.dealBookingFlag,				"); //19
					query.append("		g.intCountryCode,				"); //20
					
					query.append("		a.interimSendconvRate,			"); //21
					query.append("		a.interimRecvconvRate,			"); //22
					query.append("		a.txnSpread1,					"); //23
					query.append("		a.txnSpread2,					"); //24
					query.append("		a.RateCode						"); //25
					query.append(" FROM 								"); 
					query.append(" 		GroupCurrencyRate a 																									");
					query.append(" 			LEFT JOIN GroupServices f ON a.groupId = f.groupId																	");
					query.append(" 			LEFT JOIN GrpCntCurRCntCurICntCur g ON a.groupId = g.groupId AND a.sendCountryCode = g.sendCountryCode AND a.sendCurrencyCode = g.sendCurrencyCode	" + 
							"			AND a.recvCountryCode = g.recvCountryCode AND a.recvCurrencyCode = g.recvCurrencyCode AND g.isActive = 'Y'				");
					query.append(" 			LEFT JOIN (SELECT b.groupId,b.sendCountryCode,b.sendCurrencyCode,b.recvCountryCode,b.recvCurrencyCode,				");
					query.append(" 				b.interimCountryCode,b.interimCurrencyCode,b.weightedBaseRate_S_I,b.weightedBaseRate_I_R,						");
					
					if("ORACLE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) 
						query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"RATE\"												");
					else if("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) 
						query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as \"rate\"												");
					else
						query.append(" 				(b.weightedBaseRate_S_I * b.weightedBaseRate_I_R) as 'Rate'													");
					
					
					query.append(" 			 FROM lotPosition b, agencyMaster c, GrpCntCurRCntCurICntCur d, GroupServices s										");
					query.append(" 			 	WHERE b.groupId = ?																								");
					query.append("				AND b.groupID = s.groupId			");
					query.append("				AND s.dealBookingFlag  = 'Y'		");
					query.append(" 			 	AND b.agencyId = ?																								");
					query.append(" 			 	AND b.sendCountryCode = ? AND b.sendCurrencyCode = ?															");
					query.append(" 			 	AND b.recvCountryCode = ? AND b.recvCurrencyCode = ?															");
					query.append(" 			 	AND b.agencyId = c.agencyId																						");
					query.append(" 			 	AND c.isActive ='Y'																								");
					query.append(" 			 	AND b.groupId = c.groupId																						");
					query.append(" 			 	AND b.sendCountryCode = d.sendCountryCode																		");
					query.append(" 			 	AND b.interimCountryCode = d.intCountryCode																		");
					query.append(" 			 	AND b.interimCurrencyCode = d.intCurrencyCode																	");
					query.append(" 			 	AND b.recvCountryCode = d.recvCountryCode																		");
					query.append(" 			 	AND b.recvCurrencyCode = d.recvCurrencyCode																		");
					query.append(" 			 	AND d.isActive = 'Y'																							");
					query.append(" 			 )e ON  a.groupId = e.groupId AND a.sendCountryCode = e.sendCountryCode AND a.sendCurrencyCode = e.sendCurrencyCode	");
					query.append(" 			 	AND a.recvCountryCode = e.recvCountryCode AND a.recvCurrencyCode = e.recvCurrencyCode							");
					query.append(" WHERE 								"); 
					query.append("			?							");
					query.append(" BETWEEN a.rangeFrom AND a.rangeTo	");
					query.append(" AND	a.groupId			= ?			"); 
					query.append(" AND	a.recordStatus		= 'A'		");
					query.append(" AND	a.sendCountryCode	= ?			");
					query.append(" AND	a.sendCurrencyCode	= ?			");
					query.append(" AND	a.recvCountryCode	= ?			");
					query.append(" AND	a.recvCurrencyCode	= ?			");
					query.append(" AND	a.sendModeCode		= ?			");
					query.append(" AND	a.programCode		= ?			");
					query.append(" AND	a.recvMode			= ?			");
					query.append(" AND	a.roleId			= ?			");
					query.append(" AND	a.isActive			= 'Y'		");
					
					params.add(txnObj.getSendGroupId());
					paramTypes.add(0);
					params.add(txnObj.getEntityId());
					paramTypes.add(0);
					params.add(txnObj.getSendCountryCode());
					paramTypes.add(0);
					params.add(txnObj.getSendCurrencyCode());
					paramTypes.add(0);
					params.add(txnObj.getRecvCountryCode());
					paramTypes.add(0);
					params.add(txnObj.getRecvCurrencyCode());
					paramTypes.add(0);
					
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
					params.add(txnObj.getReceiveModeCode());
					paramTypes.add(0);
					params.add(txnObj.getSendRoleId());
					paramTypes.add(0);
					
					try
					{			
						Logger.log("getGroupConversionRate GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
						result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in getGroupConversionRate GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,txnObj.getSendGroupId());
					}
					finally
					{
						params     = null;
						paramTypes = null;
						query = null;
					}
				}
		
				if(result != null && result.size() > 0)
				{
					Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
					
					String [] temp	= (String [])result.get(0);
					txnObj.setCurrencyRateDefine(true);
					
					Logger.log("LotPostion Rate Check weightedBaseRate_S_I :"+temp[13]+": weightedBaseRate_I_R :"+temp[14]+": Rate :"+temp[15]+": interimCountryCode :"+temp[16]+": interimCurrencyCode :"+temp[17]+": txnObj.getMarketExchangeRate() :" + txnObj.getMarketExchangeRate(), "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, txnObj.getSendGroupId());
					
					//if(null != temp[15])
					if(null != temp[20] && !"".equals(temp[20]))
					{
						txnObj.setInterimCountryCode(temp[16]);
						txnObj.setInterimCurrencyCode(temp[17]);
						txnObj.setInterimConversionRate("" + temp[14]);
						txnObj.setSendInterimConversionRate("" + temp[13]);
					}
					else
					{
						//might need to changes in proc if blank value is not accepted
						//setting interim rate and sendamt as 0 as it will be not be used in these cases
						txnObj.setInterimCountryCode("");
						txnObj.setInterimCurrencyCode("");
						txnObj.setInterimConversionRate("0");
						txnObj.setInterimSendAmount("0");
						txnObj.setSendInterimConversionRate("0");
					}
					
					//use in case of best rate as per deal
					if("IUK".equals(txnObj.getSendGroupId()))
					{
						txnObj.setLiveRateS(temp[21]);
						txnObj.setLiveRateI(temp[22]);
						txnObj.setDealRateS(temp[13]);
						txnObj.setDealRateI(temp[14]);
						setMinConversionRate(temp, txnObj.getDecimalValue());
					}
					else
					{
						if(null == txnObj.getMarketExchangeRate())
							txnObj.setMarketExchangeRate(temp[0]);
						
						if(null != temp[15] && null != txnObj.getMarketExchangeRate())
						{
							if(Double.parseDouble(temp[15]) > Double.parseDouble(txnObj.getMarketExchangeRate()))
								conversionRateBD		= new BigDecimal(""+txnObj.getMarketExchangeRate()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
							else
								conversionRateBD		= new BigDecimal(""+temp[15]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						}
						else if(null != temp[15])
							conversionRateBD			= new BigDecimal(""+temp[15]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						else if(null != txnObj.getMarketExchangeRate())
							conversionRateBD			= new BigDecimal(""+txnObj.getMarketExchangeRate()).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
						else
							conversionRateBD			= new BigDecimal(""+temp[0]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
					}
					
					groupTxnSpreadBD			= new BigDecimal(""+temp[1]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());		
					isGroupSpreadApplicable		= temp[2];	
					rgTxnSpreadBD				= new BigDecimal(""+temp[3]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());		
					isRGSpreadApplicable		= temp[4];
					//totalSpread				= Double.parseDouble(temp[5]);	
					txnSpread1BD				= new BigDecimal(""+temp[23]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());
					txnSpread2BD				= new BigDecimal(""+temp[24]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());	
					flatPercFlag				= temp[6];	
					groupConvSpreadBD			= new BigDecimal(""+temp[7]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());			
					isGroupConvSpreadApplicable	= temp[8];
					rgConvSpreadBD				= new BigDecimal(""+temp[9]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());						
					isRGConvSpreadApplicable	= temp[10];
					//totalConvSpread				= Double.parseDouble(temp[11]);	
					outwardFlag					= temp[12];
					rateCode 					= temp[25] == null ? "" : temp[25];
					
					Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendUserId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING,txnObj.getSendGroupId());
		
					if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
					{
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						query = new StringBuffer();
						result = new ArrayList();
						
						query.append(" SELECT								");  		
						query.append("		merchTxnSpread,					"); 
						query.append("		isMerchSpreadApplicable			"); 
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
						params.add(txnObj.getSendRoleId());
						paramTypes.add(0);
						params.add(txnObj.getRecvUserId());
						paramTypes.add(0);
						//params.add(txnObj.getRecvLoginId());
						//paramTypes.add(0);
		
						try
						{			
							Logger.log("getGroupConversionRate Merchant GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO,txnObj.getSendGroupId());
							result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
						}
						catch(Throwable t)
						{
							Logger.log("Error in getGroupConversionRate Merchant GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL,txnObj.getSendGroupId());
						}
						finally
						{
							params     = null;
							paramTypes = null;
							query = null;
						}
		
						if(result != null && result.size() > 0)
						{
							temp	= (String [])result.get(0);
		
							merchTxnSpreadBD				= new BigDecimal(""+temp[0]).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());		
							isMearchSpreadApplicable	= temp[1];	
						}
					}
				}
			}
			return txnObj;
		}
	 
	 //Added by Yashashree
	 
	 public int getUpdateRecvExchangeRateAtPayout(String sendGroupId, String rgtn)
	 {
			int result = -1;
			
			StringBuffer insQry = new StringBuffer();
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();		 
			ArrayList alRecvRate = new ArrayList();
		 
		 try
		 {
			 alRecvRate = getUSDReceiveExchangeRate(sendGroupId, rgtn, "PAYOUT");
		 }
		 catch(Exception e)
		 {
			Logger.log("Error in calling getUSDReceiveExchangeRate for rgtn :"+rgtn, "RGCurrencyRate.java", "CurrencyRate", e, Logger.CRITICAL,sendGroupId);			 
		 }
		 

		Logger.log("in getUpdateRecvExchangeRateAtPayout() After calling - getUSDReceiveExchangeRate() alRecvRate : "+alRecvRate, "CurrencyRate.jsp", "CurrencyRate", null, Logger.INFO, sendGroupId);
			
		 
		 //Code to update intrm conversion rate - total spread from groupcurrencyrate & branchcurrencyrate at the time of payout
		 
		if(alRecvRate != null && alRecvRate.size() > 0)
		{
			try
			{
				insQry.append(" UPDATE TransactionsAltDetails  	");
				insQry.append(" SET recvAgencyPayoutDtRate = ? , weightAvgCostRate_payout = ? 	");
				insQry.append(" WHERE rgtn = ?           ");
				
				params.add(((String [])alRecvRate.get(0))[0]);
				paramTypes.add(0);
				
				params.add(((String [])alRecvRate.get(0))[2]);
				paramTypes.add(0);
				
				params.add(rgtn);
				paramTypes.add(0);
				
				Logger.log("in getUpdateRecvExchangeRateAtPayout() insQry : "+insQry.toString()+" :params :"+params, "CurrencyRate.jsp", "CurrencyRate", null, Logger.INFO, sendGroupId);
				
				
				try
				{
					result = repository.executeQuery(insQry, params, paramTypes, sendGroupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getUpdateRecvExchangeRateAtPayout() in inner catch ", "CurrencyRate.jsp", "CurrencyRate", t, Logger.CRITICAL, sendGroupId);
				}
			}	
			catch(Throwable  t)
			{
				Logger.log("Error in getUpdateRecvExchangeRateAtPayout() in inner catch ", "CurrencyRate.jsp", "CurrencyRate", t, Logger.CRITICAL, sendGroupId);
			}
			finally
			{
				params         = null;
				paramTypes     = null;
				insQry         = null;
			}
		}
		 
		 return result;
	 }
	 
	 public ArrayList getUSDReceiveExchangeRate(String sendGroupId, String rgtn, String source)
		{
			
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query 				= new StringBuffer();
			ArrayList result 				= new ArrayList();	
			
			/*query.append(" select (a.interimRecvconvRate - (		");
			query.append(" CAST(d.groupTxnSpread AS DECIMAL(19,4)) +	");
			query.append(" CAST(d.rgTxnSpread AS DECIMAL(19,4)) +		");
			query.append(" CAST(d.txnSpread1 AS DECIMAL(19,4)) +		");
			query.append(" CAST(d.txnSpread2 AS DECIMAL(19,4)))) as 'USDEquvRecvConvRate',	");*/

			/*query.append("SELECT ((case when am.FUNDING_TYPE='RATE_AGENT' then gr.currencyRate else (select top 1 weightedAvgRate_RecvCur from GroupBankDealBalance where agencyid=a.PROCESSINGPARTNER and sellingCurrencyCode=a.recvCurrencyCode) end )) as 'USDEquvRecvConvRate', ");
			query.append(" a.interimRecvconvRate , b.interimConversionRate	");
			query.append(" from GroupCurrencyRate a	");
			query.append(" LEFT JOIN GroupInterimRate gr	");
			query.append(" ON gr.processingPartner = a.PROCESSINGPARTNER AND gr.groupid = a.groupid 	");
			query.append(" and gr.countrycode = a.recvCountryCode 	");
			query.append(" and gr.receiveModeCode=a.RECVMODE	");
			query.append(" and gr.currencycode = a.recvCurrencyCode and gr.recordStatus='A',	");
			query.append(" transactions b	");*/// commented by yash on 15th July
			//query.append(" AgentCurrencyRate c,	");
			//query.append(" BranchCurrencyRate d	");
			/*query.append(" , AgencyMaster am ");
			query.append(" , TransactionStatusDetails st ");
			query.append(" where a.sendCountryCode = b.sendCountryCode	");
			query.append(" and a.sendCurrencyCode = b.sendCurrencyCode	");
			query.append(" and a.recvCountryCode = b.recvCountryCode 	");
			query.append(" and a.recvCurrencyCode = b.recvCurrencyCode	");
			query.append(" and a.RECVMODE = b.receiveModeCode  	");
			query.append(" and b.rgtn = ?	");						//RGTN
			query.append(" AND b.rgtn = st.rgtn	");						
			query.append(" and b.sendRoleId = a.roleId	");
			query.append(" AND a.sendModeCode = b.sendModeCode	");
			query.append(" AND a.programCode = b.programCode	");
			query.append(" AND a.recordStatus = 'A'	");
			query.append(" and a.PROCESSINGPARTNER = st.PAYOUTPROCESSINGPARTNER	");*/ // commented by yash on 15th July
			//query.append(" and b.agencyId = c.AGENCYID	");
			//query.append(" and c.AGENCYID = d.AGENCYID	");
			//query.append(" and b.branchid = d.branchid	");
			//query.append(" AND  a.SLABID = c.SLABID	");
			//query.append(" AND  a.SLABID = d.SLABID	");
			//query.append(" AND  c.SLABID = d.SLABID	");
			//query.append(" AND  c.agencyId = d.agencyId	");
			//query.append(" AND a.RECVMODE = c.RECVMODE	");
			//query.append(" AND a.RECVMODE = d.RECVMODE	");
			//query.append(" AND a.PROCESSINGPARTNER = c.PROCESSINGPARTNER	");
			//query.append(" AND a.PROCESSINGPARTNER = d.PROCESSINGPARTNER 	");
			/*query.append(" AND a.processingPartner = am.agencyId		");		
			query.append(" AND am.isActive = 'Y'		");*/ // commented by yash on 15th July

			/***************************** New query built on - 15th July 25 ****/

			


			query.append("SELECT ((case when am.FUNDING_TYPE='RATE_AGENT' then gr.currencyRate else (select top 1 weightedAvgRate_RecvCur from GroupBankDealBalance where agencyid=a.PROCESSINGPARTNER and sellingCurrencyCode=a.recvCurrencyCode) end )) as 'RecvAgentAPIDealRate', ");// 0-hanged by yash on 15th July - to insert in 
			query.append(" (a.interimRecvconvRate - (		");
			query.append(" CAST(d.groupTxnSpread AS DECIMAL(19,4)) +	");
			query.append(" CAST(d.rgTxnSpread AS DECIMAL(19,4)) +		");
			query.append(" CAST(d.txnSpread1 AS DECIMAL(19,4)) +		");
			query.append(" CAST(d.txnSpread2 AS DECIMAL(19,4)))) as 'CustomerRateInUSD',	");// 1-uncommented by yash on 15th July

			query.append(" a.interimRecvconvRate , b.interimConversionRate	");//2,3
			query.append(" from GroupCurrencyRate a	");
			query.append(" LEFT JOIN GroupInterimRate gr	");
			query.append(" ON gr.processingPartner = a.PROCESSINGPARTNER AND gr.groupid = a.groupid 	");
			query.append(" and gr.countrycode = a.recvCountryCode 	");
			query.append(" and gr.receiveModeCode=a.RECVMODE	");
			query.append(" and gr.currencycode = a.recvCurrencyCode and gr.recordStatus='A',	");
			query.append(" transactions b,	");
			query.append(" AgentCurrencyRate c,	");
			query.append(" BranchCurrencyRate d	");
			query.append(" , AgencyMaster am ");
			query.append(" , TransactionStatusDetails st ");
			query.append(" where a.sendCountryCode = b.sendCountryCode	");
			query.append(" and a.sendCurrencyCode = b.sendCurrencyCode	");
			query.append(" and a.recvCountryCode = b.recvCountryCode 	");
			query.append(" and a.recvCurrencyCode = b.recvCurrencyCode	");
			query.append(" and a.RECVMODE = b.receiveModeCode  	");
			query.append(" and b.rgtn = ?	");						//RGTN
			query.append(" AND b.rgtn = st.rgtn	");						
			query.append(" and b.sendRoleId = a.roleId	");
			query.append(" AND a.sendModeCode = b.sendModeCode	");
			query.append(" AND a.programCode = b.programCode	");
			query.append(" AND a.recordStatus = 'A'	");

			if(source != null && "PAYOUT".equals(source))
				query.append(" and a.PROCESSINGPARTNER = st.PAYOUTPROCESSINGPARTNER	");

			query.append(" and b.agencyId = c.AGENCYID	");
			query.append(" and c.AGENCYID = d.AGENCYID	");
			query.append(" and b.branchid = d.branchid	");
			query.append(" AND  a.SLABID = c.SLABID	");
			query.append(" AND  a.SLABID = d.SLABID	");
			query.append(" AND  c.SLABID = d.SLABID	");
			query.append(" AND  c.agencyId = d.agencyId	");
			query.append(" AND a.RECVMODE = c.RECVMODE	");
			query.append(" AND a.RECVMODE = d.RECVMODE	");
			
			if (!("ALN".equals(sendGroupId) && source != null && "PAYOUT".equals(source))) {
			    query.append(" AND b.recvAgencyId = a.PROCESSINGPARTNER ");
			}
			query.append(" AND a.PROCESSINGPARTNER = c.PROCESSINGPARTNER	");
			query.append(" AND a.PROCESSINGPARTNER = d.PROCESSINGPARTNER 	");
			query.append(" AND a.processingPartner = am.agencyId		");		
			//query.append(" AND am.isActive = 'Y'		"); //commented by Yash on 4th Dec 2025
			
			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				Logger.log("In getUSDReceiveExchangeRate query: " + query.toString() +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, sendGroupId);
				result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
				
				Logger.log("In getUSDReceiveExchangeRate result: " + result, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, sendGroupId);
				
			}
			catch(Throwable t)
			{
				Logger.log("Error in getExchangeRate GroupExchangeRate", "RGExchangeRate.java", "ExchangeRate", t, Logger.CRITICAL, sendGroupId);
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}

			return result;
		
		}
	 
	 public ArrayList getCustomerRateInUSD(ArrayList DataList) 
		{
			
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query 				= new StringBuffer();
			ArrayList result 				= new ArrayList();	
			String returnCustomerRate = "";
			String groupId = (String)DataList.get(0);
			
			query.append(" SELECT DISTINCT TOP 1 						"); //  
			query.append(" (a.interimRecvconvRate - (					");
			query.append(" CAST(d.groupTxnSpread AS DECIMAL(19,4)) +	");
			query.append(" CAST(d.rgTxnSpread AS DECIMAL(19,4)) +		");
			query.append(" CAST(d.txnSpread1 AS DECIMAL(19,4)) +		");
			query.append(" CAST(d.txnSpread2 AS DECIMAL(19,4)))) as 'CustomerRateInUSD',  	");// 0
			query.append(" a.interimRecvconvRate  	");// 1			
			query.append(" FROM GroupCurrencyRate a,					");
			query.append(" BranchCurrencyRate d							");
			
			query.append(" WHERE a.recordStatus = 'A'					");  
			query.append(" AND  a.SLABID = d.SLABID						"); 
			query.append(" AND a.RECVMODE = d.RECVMODE					"); 
			query.append(" AND a.PROCESSINGPARTNER = d.PROCESSINGPARTNER 		");
			query.append(" AND a.sendCountryCode  = ? AND a.sendCurrencyCode = ? ");	
			query.append(" AND a.recvCountryCode  = ? AND a.recvCurrencyCode = ? ");
			query.append(" AND a.roleId = (SELECT TOP 1 roleId FROM role_mst WHERE roleName = ? ) ");
			query.append(" AND a.RECVMODE 		   = ?                           ");
			query.append(" AND a.PROCESSINGPARTNER = ? 				             ");
			query.append(" AND ? between rangeFrom and rangeTo	                 ");			 
			
			//params.add((String)DataList.get(0)); paramTypes.add(0);
			params.add((String)DataList.get(7)); paramTypes.add(0);
			params.add((String)DataList.get(2)); paramTypes.add(0);
			params.add((String)DataList.get(8)); paramTypes.add(0);
			params.add((String)DataList.get(3)); paramTypes.add(0);
			params.add((String)DataList.get(9)); paramTypes.add(0);	
			params.add((String)DataList.get(10)); paramTypes.add(0);
			params.add((String)DataList.get(11)); paramTypes.add(0);
			params.add((String)DataList.get(4)); paramTypes.add(0);
			
			try
			{
				Logger.log("In getCustomerRateInUSD query: " + query.toString() +  "  \n params:  " + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, groupId);
				result = repository.getRepositoryItems(query, params, paramTypes,groupId);
				
				Logger.log("In getCustomerRateInUSD result: " + result.size(), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO, groupId);
				
				
				/*if(result != null && result.size() > 0)
				{
					for(int i=0;i<result.size();i++)
					{
						String [] temp	= (String [])result.get(i);	
						returnCustomerRate= ((temp[0]==null && temp[0].trim().isEmpty()) ? "0" : temp[0]);
						Logger.log("\n returnCustomerRate : "+ returnCustomerRate, "Api_Transactions.java", "Transactions", null, Logger.INFO, groupId);	
					}
				}*/
				
			}
			catch(Throwable t)
			{
				Logger.log("Error in getCustomerRateInUSD", "RGExchangeRate.java", "ExchangeRate", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}

			return result;

		}

	public int deleteExRateToken(String groupId, String txnToken)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer delQry             = new StringBuffer();
		int delResult = -1;
		try
		{
			delQry.append(" DELETE FROM TxnIneterimParam where txnToken = ? ");
			params.add(txnToken);
			paramTypes.add(0);
			delResult = repository.executeQuery(delQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			delResult = -1;
			Logger.log("Error while deleting deleteExRateToken", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			delQry     = null;
			params     = null;
			paramTypes = null;
		}
		return delResult;
	}

	public ArrayList getTxnIneterimParam(String groupId, String tokenId, String sendUserId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		try
		{
			query.append(" SELECT                       ");
			query.append("      a.groupId,              ");//0
			query.append("      a.sendUserId,           ");//1
			query.append("      a.sendAmount,           ");//2
			query.append("      a.conversionRate,       ");//3
			query.append("      a.recvAmount,           ");//4
			query.append("      a.groupTxnFee,          ");//5
			query.append("      a.promoCode,            ");//6
			query.append("      a.recvNickName,         ");//7
			query.append("      a.accId,                ");//8
			query.append("      a.fircPurpose,          ");//9
			query.append("      a.outwardFlag,          ");//10
			query.append("      a.groupTxnSpread,       ");//11
			query.append("      a.isGroupSpreadApplicable,");//12
			query.append("      a.rgTxnSpread,          ");//13
			query.append("      a.isRGSpreadApplicable, ");//14
			query.append("      a.currRateflatPercFlag, ");//15
			query.append("      a.merchTxnSpread,       ");//16
			query.append("      a.isMerchSpreadApplicable,");//17
			query.append("      a.isGroupFeeApplicable, ");//18
			query.append("      a.flatPercFlag,         ");//19
			query.append("      a.isCustFeeApplicable,  ");//20
			query.append("      a.feeType,              ");//21
			query.append("      a.interimCountryCode,   ");//22
			query.append("      a.interimCurrencyCode,  ");//23
			query.append("      a.interimSendAmount,    ");//24
			query.append("      a.interimConversionRate, ");//25
			query.append("      a.custTxnFee,           ");//26
			query.append("      a.enteredAmount,        ");//27
			query.append("      a.convSendAmount,       ");//28
			query.append("      a.sendInterimConversionRate,");//29
			query.append("      a.liveRateS,            ");//30
			query.append("      a.liveRateI,            ");//31
			query.append("      a.dealRateS,            ");//32
			query.append("      a.dealRateI,            ");//33
			query.append("      a.txnSpread1,           ");//34
			query.append("      a.txnSpread2,           ");//35
			query.append("      a.txnSessionId,         ");//36
			query.append("      a.recvAgentId           ");//37

			if("ALN".equals(groupId))
			{
				query.append("      ,backendChargesOn              ");//38
				query.append("      ,backendCharges                ");//39
				query.append("      ,taxOnBackend                  ");//40
				query.append("      ,netBackendCharges             ");//41
				query.append("      ,backendChargesFlag            ");//42
				query.append("      ,backendChargesTax             ");//43
				query.append("      ,backendChargesCalculated      ");//44
				query.append("      ,enteredAmountCurrency         ");//45
				query.append("      ,sendCountryCode               ");//46
				query.append("      ,sendCurrencyCode              ");//47
				query.append("      ,recvCountryCode               ");//48
				query.append("      ,recvCurrencyCode              ");//49
				query.append("      ,sendAgencyId                  ");//50
				query.append("      ,sendBranchid                  ");//51
				query.append("      ,exchangeRateQuoteExpiryTime   ");//52
				query.append("      ,isQuoteUsed                   ");//53
				query.append("      ,recvModeCode                  ");//54
				query.append("      ,senderType                    ");//55
			}

			query.append(" FROM                         ");
			query.append("      TxnIneterimParam a      ");
			query.append(" WHERE                        ");
			query.append("      a.groupId = ?           ");
			query.append(" AND  a.txnToken = ?          ");

			if(!"ALN".equals(groupId) && sendUserId != null && !"".equals(sendUserId))
			{
				query.append(" AND  a.sendUserId = ?    ");
				query.append(" AND  a.createdUlId = ?   ");
			}
			params.add(groupId);
			paramTypes.add(0);
			params.add(tokenId);
			paramTypes.add(0);

			if(!"ALN".equals(groupId) && sendUserId != null && !"".equals(sendUserId))
			{
				params.add(sendUserId);
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
			}

			Logger.log("getTxnIneterimParam "+ query + " params: " + params, "GroupCurrencyRate.java", "GroupCurrencyRate", null, Logger.DEBUG, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnIneterimParam", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getExchangeRateQuoteExpiryTime(String groupId, String tokenId, String operation)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();

		try
		{
			query.append("SELECT TOP 1  CONVERT(VARCHAR, exchangeRateQuoteExpiryTime, 120) AS exchangeRateQuoteExpiryTime ");
			query.append("FROM TxnIneterimParam                     ");
			query.append("WHERE groupId = ?                         ");
			query.append("AND txnToken = ?                          ");

			if(operation != null && "validate".equalsIgnoreCase(operation)) {
				query.append("AND exchangeRateQuoteExpiryTime IS NOT NULL AND exchangeRateQuoteExpiryTime != '' ");
				query.append(" AND GETDATE() > exchangeRateQuoteExpiryTime ");
			}

			params.add(groupId);
			paramTypes.add(0);
			params.add(tokenId);
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getExchangeRateQuoteExpiryTime query : " + query + " params: "+ params, "GroupCurrencyRate.java", "GroupCurrencyRate", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExchangeRateQuoteExpiryTime", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public String getUSDCurrencyRate(ArrayList isAgencyBalData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		String usdConversionSendAmt="0",usdConversionRate="0";

		String amountPayable   = isAgencyBalData.size() > 5 ? (String)isAgencyBalData.get(5) : "0";
		String enteredSendCurr = isAgencyBalData.size() > 6 ? (String)isAgencyBalData.get(6) : "";

		try
		{
			selectQry.append(" select                               ");
			selectQry.append("  a.usd_recvcurr_transfer_rate        ");
			selectQry.append(" from                                 ");
			selectQry.append(" TreasuraryRateMaster a               ");
			selectQry.append(" where                                ");
			selectQry.append("  a.recvCurrencyCode=?                ");

			params.add((String)isAgencyBalData.get(2));
			paramTypes.add(0);

			try
			{
				Logger.log("select :"+selectQry+"\n params"+params, "GroupCurrencyRate.java", "GroupCurrencyRate", null, Logger.INFO, (String)isAgencyBalData.get(0));
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)isAgencyBalData.get(0));

				if(result != null && result.size() > 0)
				{
					for(int i=0;i<result.size();i++)
					{
						String [] temp = (String [])result.get(i);
						usdConversionRate= ((temp[0]==null && temp[0].trim().isEmpty()) ? "0" : temp[0]);

						if("ALN".equalsIgnoreCase((String)isAgencyBalData.get(0)) && Double.parseDouble(usdConversionRate.trim()) == 0.0)
							Logger.log("\n\n\n ******* Rate Found ZERO usd_recvcurr_transfer_rate : "+ usdConversionRate + " For recvCurrencyCode : " + (String)isAgencyBalData.get(2) + "\n\n\n", "GroupCurrencyRate.java", "GroupCurrencyRate", null, Logger.INFO, (String)isAgencyBalData.get(0));
					}
				}

				if("USD".equals((String)isAgencyBalData.get(2))) {
					usdConversionSendAmt=(String)isAgencyBalData.get(4);
				}
				else {
					BigDecimal rate = new BigDecimal(usdConversionRate.trim());
					BigDecimal amount = new BigDecimal(0.00);

					String checkReverseExchangeRateCoverFund = EnvProperties.getPropertyValue("checkReverseExchangeRateCoverFund");
					checkReverseExchangeRateCoverFund = ( null !=checkReverseExchangeRateCoverFund && !"".equalsIgnoreCase(checkReverseExchangeRateCoverFund) )? checkReverseExchangeRateCoverFund : "";

					if("ALN".equalsIgnoreCase((String)isAgencyBalData.get(0))
							 && !(enteredSendCurr).equals((String)isAgencyBalData.get(2))){
						String customerRateInUSD  = "";
						try
						{
							ArrayList alResultLst = new ArrayList();
							amount = new BigDecimal(amountPayable);
							alResultLst = getCustomerRateInUSD(isAgencyBalData);

							if(alResultLst != null && alResultLst.size() > 0)
							{
								String [] temp = (String [])alResultLst.get(0);
								customerRateInUSD= ((temp[0]==null && temp[0].trim().isEmpty()) ? "0" : temp[0]);
							}

							BigDecimal rateBD = new BigDecimal(( (customerRateInUSD == null || "".equalsIgnoreCase(customerRateInUSD)) ? "0" : customerRateInUSD));
							BigDecimal resultAmount = BigDecimal.ZERO;

							if(rateBD.compareTo(BigDecimal.ZERO) > 0 )
								resultAmount = amount.divide(rateBD, 8, RoundingMode.HALF_UP);

							usdConversionSendAmt = resultAmount.toPlainString();
						}
						catch(Exception e)
						{
							Logger.log("Error in calling getCustomerRateInUSD " , "GroupCurrencyRate.java", "GroupCurrencyRate", e, Logger.CRITICAL, (String)isAgencyBalData.get(0));
						}
					}
					else {
						amount = new BigDecimal((String) isAgencyBalData.get(4));
						BigDecimal resultAmount = rate.multiply(amount).setScale(8, 4);
						usdConversionSendAmt = resultAmount.toPlainString();
					}
				}
			}
			catch (Throwable t)
			{
				Logger.log("Error in getUSDCurrencyRate() ", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL, (String)isAgencyBalData.get(0));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in getUSDCurrencyRate() ", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL, (String)isAgencyBalData.get(0));
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}

		return usdConversionSendAmt+"~"+usdConversionRate;
	}

	public String getRecvAmountInUSD(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String receiveModeCode, String sendRoleId, String processingPartner, String convSendAmount)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();
		String interimRecvconvRate = "0";

		try
		{
			query.append("  select  TOP 1 gcr.interimRecvconvRate              ");
			query.append("  From  GroupCurrencyRate gcr                        ");
			query.append("  WHERE                                              ");
			query.append("          gcr.groupId = ?                            ");
			query.append("  AND     gcr.isActive = 'Y' AND gcr.recordStatus = 'A' ");
			query.append("  AND     gcr.sendCountryCode = ?                    ");
			query.append("  AND     gcr.sendCurrencyCode = ?                   ");
			query.append("  AND     gcr.recvCountryCode = ?                    ");
			query.append("  AND     gcr.recvCurrencyCode = ?                   ");
			query.append("  AND     gcr.RECVMODE = ?                           ");
			query.append("  AND     gcr.PROCESSINGPARTNER = ?                  ");
			query.append("  AND     ? BETWEEN gcr.rangeFrom AND gcr.rangeTo    ");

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
			params.add(receiveModeCode);
			paramTypes.add(0);
			params.add(processingPartner);
			paramTypes.add(0);
			params.add(convSendAmount);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);

				if(result != null && result.size() > 0)
				{
					for(int i=0;i<result.size();i++)
					{
						String [] temp21 = (String [])result.get(i);
						interimRecvconvRate = temp21[0] == null ? "0" : temp21[0];
					}
				}
			}
			catch (Throwable t)
			{
				Logger.log("Error in getRecvAmountInUSD inner", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvAmountInUSD", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		Logger.log("getRecvAmountInUSD interimRecvconvRate : " + interimRecvconvRate, "GroupCurrencyRate.java", "GroupCurrencyRate", null, Logger.INFO, groupId);

		return interimRecvconvRate;
	}

}
