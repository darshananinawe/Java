/*
 * @(#)GroupServiceTax.java	15-May-2012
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
import java.util.ArrayList;
import java.util.HashMap;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			Account

*  Class Description:	This class use to manage GroupServiceTax details.

*  Methods List:        

    public int addgroupServiceTaxBreakUp(ArrayList serviceTaxInfo);
	
	public ArrayList getGroupServiceTaxBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency);
	
	public int modifyGroupServiceTaxMaker(ArrayList grpCtryCurrencyInfo);
	
	public int modifyGroupServiceTaxChecker(ArrayList grpCtryCurrencyInfo);
	
	public String calServiceTax(String amtReceived, String groupId);
	
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addGroupServiceTaxBreakUp.jsp

*  Version:				1.00, 15-May-2012

*  Author:				Avenues
*/

public class GroupServiceTax implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	// STERR1001 = "Service Tax Define."
	private String serviceTaxErrCode = "";  //Service Tax Error Code starts from 1001 eg : STERR1001
	private String serviceTaxErrMsg = "";
	private HashMap serviceTaxErrParam = new HashMap();
	
	SQLRepository repository;
	
	String servTax = "", eduCess = "", higherEduCess = "", totalEduCess = "",  computedServTax = "", defaultFlatServTax = "", payAmtMinusLowerLimit = "", maxServTaxAllowed = "", lowerLimt = "" ;
	double servTaxD = 0.0d, eduCessD = 0.0d, higherEduCessD = 0.0d, computedServTaxD = 0.0d, defaultFlatServTaxD = 0.0d, payAmtMinusLowerLimitD = 0.0d, maxServTaxAllowedD = 0.0d, lowerLimtD = 0.0d;
	double servTaxAmtD = 0.0d, eduCessAmtD = 0.0d, higherEduCessAmtD = 0.0d, payAmountBeforeTaxD = 0.0d, payAmountD = 0.0d, payAmount= 0.0d;
	String destPayAmtStr = "", servTaxFlatPercFlag = "", eduCessFlatPercFlag = "", highEduCessFlatPercFlag = "", maxServTaxAllowedApplicable = "", compoundType = "";
	
	String servTaxAmt		= "0";
	String eduCessTaxAmt	= "0";
	String highEduCessTaxAmt= "0";	
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupServiceTax(){

		repository = new SQLRepository();
	}
	
	public int addgroupServiceTaxBreakUp(ArrayList serviceTaxInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)serviceTaxInfo.get(1));
		
		try
		{
			RGSequence rgSeq  = new RGSequence();
			String groupSvcId = rgSeq.getNextGroupServTaxId((String)serviceTaxInfo.get(1));
			rgSeq             = null;

			insQry.append(" INSERT INTO GroupServiceTaxBreakUp (		");
			insQry.append("		groupServTaxId,							"); //0
			insQry.append("		groupId,								");//1
			insQry.append("		recordStatus,							"); //default
			insQry.append("		sendCountryCode,						");//2
			insQry.append("		sendCurrencyCode,						");//3 
			insQry.append("		recvCountryCode,						");//4
			insQry.append("		recvCurrencyCode,						");//5 
			insQry.append("		roleId,									"); //6
			insQry.append("		rangeFrom,					            ");//7
			insQry.append("		rangeTo,						        ");//8 
			insQry.append("		compoundType,							");//9 
			insQry.append("		defaultServTaxFlat,						");//10
			insQry.append("		servTax,								");//11
			insQry.append("		servTaxFlatPercFlag,					");//12
			insQry.append("		eduCessTax,								");//13
			insQry.append("		eduCessFlatPercFlag,					");//14
			insQry.append("		highEduCessTax,							");//15
			insQry.append("		highEduCessFlatPercFlag,				");//16
			insQry.append("		maxServTaxAllowed,						");//17
			insQry.append("		maxServTaxAllowedApplicable,			");//18
			insQry.append("		updatedBy,								");//19        
			insQry.append("		updatedUlId,							");//20        
			insQry.append("		updatedDate,							");//21
			insQry.append("		isActive)								");//22
			insQry.append("	     VALUES ( ?, ?, ?, ?, ?,	?, ?, ?, ?, ?,");
			insQry.append("		?, ?, ?, ?, ?,  ?, ?, ?, ?, ?,  ?,  ?, " + currentdatetime + ",?)");
									

			params.add(groupSvcId);//groupServTaxId
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(1));//groupId
			paramTypes.add(0);
			params.add("U");//recordStatus
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(4));//recvCountryCode
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(5));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(6));//roleId
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(7));//rangeFrom
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(8));//rangeTo
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(9));//compoundType
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(10));//defaultServTaxFlat
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(11));//servTax
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(12));//servTaxFlatPercFlag
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(13));//eduCessTax
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(14));//eduCessFlatPercFlag
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(15));//highEduCessTax
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(16));//highEduCessFlatPercFlag
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(17));//maxServTaxAllowed
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(18));//maxServTaxAllowedApplicable
			paramTypes.add(0);
			//params.add((String)serviceTaxInfo.get(0));//updatedBy
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)serviceTaxInfo.get(19));// Is Active
			paramTypes.add(0);

			try 
			{				
				//Logger.log("addgroupServiceTaxBreakUp()   insQry : " + insQry + "  \n params :"  + params, "RGGroupServiceTax.java", "GroupServiceTax", null, Logger.CRITICAL);
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)serviceTaxInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addgroupServiceTaxBreakUp()", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL,(String)serviceTaxInfo.get(1));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addgroupServiceTaxBreakUp()", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL, (String)serviceTaxInfo.get(1));
			insertResult = -1;
		}

		finally
		{
			insQry       = null;
			params       = null;
			paramTypes   = null;			
		}	

		return insertResult;
	}	
	
	public ArrayList getGroupServiceTaxBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.groupServTaxId,					");
		query.append("       a.groupId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");			
		query.append("       a.roleId,							");
		query.append("       a.rangeFrom,						");
		query.append("       a.rangeTo,							");
		query.append("       a.compoundType,					");
		query.append("       a.defaultServTaxFlat,				");
		query.append("       a.servTax,							");
		query.append("       a.servTaxFlatPercFlag,				");
		query.append("       a.eduCessTax,						");
		query.append("       a.eduCessFlatPercFlag,				");
		query.append("       a.highEduCessTax,					");
		query.append("       a.highEduCessFlatPercFlag,			");
		query.append("       a.maxServTaxAllowed,				");
		query.append("       a.maxServTaxAllowedApplicable,		");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("      a.isActive	 						");
		query.append(" FROM 									");
		query.append(" 		GroupServiceTaxBreakUp a,			");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		query.append(" ORDER BY a.groupServTaxId, a.recordStatus");

		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountry);
		paramTypes.add(0);
		params.add(sendCurrency);
		paramTypes.add(0);
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(recvCurrency);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "RGGroupServiceTax.java", "GroupServiceTax", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupServiceTaxMaker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries							 = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 	 = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry							 = new StringBuffer();
		StringBuffer insQry							 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult							 = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+16)
			{
				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupServiceTaxBreakUp 		");
					insQry.append("			 (groupServTaxId, 					");
					insQry.append("		      groupId,							");
					insQry.append("		      recordStatus,						");
					insQry.append("		      sendCountryCode,					");
					insQry.append("		      sendCurrencyCode,					");
					insQry.append("		      recvCountryCode,					");
					insQry.append("		      recvCurrencyCode,					");					
					insQry.append("		      roleId,							");
					insQry.append("		      rangeFrom,						");
					insQry.append("		      rangeTo,							");
					insQry.append("		      compoundType,						");
					insQry.append("		      defaultServTaxFlat,				");
					insQry.append("		      servTax,							");
					insQry.append("		      servTaxFlatPercFlag,				");
					insQry.append("		      eduCessTax,						");
					insQry.append("		      eduCessFlatPercFlag,				");
					insQry.append("		      highEduCessTax,					");
					insQry.append("		      highEduCessFlatPercFlag,			");
					insQry.append("		      maxServTaxAllowed,				");
					insQry.append("		      maxServTaxAllowedApplicable,		");
					insQry.append("		      updatedBy,						");
					insQry.append("		      updatedUlId,						");
					insQry.append("		      updatedDate,						");
					insQry.append("		      authorizedBy,						");
					insQry.append("		      authorizedDate,					");
					insQry.append("		      isActive)							");
					insQry.append("		     (									 ");
					insQry.append("		SELECT 									 ");
					insQry.append("			  groupServTaxId, 					");
					insQry.append("		      groupId,							");
					insQry.append("		      'U',								");
					insQry.append("		      sendCountryCode,					");
					insQry.append("		      sendCurrencyCode,					");
					insQry.append("		      recvCountryCode,					");
					insQry.append("		      recvCurrencyCode,					");					
					insQry.append("		      roleId,							");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      " + currentdatetime + ",						");
					insQry.append("		      authorizedBy,						");
					insQry.append("		      authorizedDate,					");
					insQry.append("		      ?					                ");
					insQry.append("		FROM									");
					insQry.append("			  GroupServiceTaxBreakUp			");
					insQry.append("		WHERE									");		
			        insQry.append("		groupServTaxId				= ?	)		");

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
					
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupServiceTaxBreakUp SET			    ");
					updQry.append("		rangeFrom					= ? ,			");
					updQry.append("		rangeTo						= ? ,			");
					updQry.append("		compoundType				= ? ,			");
					updQry.append("		defaultServTaxFlat			= ? ,			");
					updQry.append("		servTax						= ? ,			");
					updQry.append("		servTaxFlatPercFlag			= ? ,			");
					updQry.append("		eduCessTax					= ? ,			");
					updQry.append("		eduCessFlatPercFlag			= ? ,			");
					updQry.append("		highEduCessTax				= ? ,			");
					updQry.append("		highEduCessFlatPercFlag		= ? ,			");
					updQry.append("		maxServTaxAllowed			= ? ,			");
					updQry.append("		maxServTaxAllowedApplicable	= ? ,			");
					
					updQry.append("		updatedBy					= ? ,			");
					updQry.append("		updatedUlId					= ? ,			");
					updQry.append("		updatedDate					= " + currentdatetime + ",	");	
					updQry.append("		isActive					= ?				");	
					updQry.append("	WHERE 											");
					updQry.append("		groupServTaxId				= ?				");
					updQry.append("	AND	recordStatus				= 'U'			");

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
					
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes); 

				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupServiceTax", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupServiceTax", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	
	public int modifyGroupServiceTaxChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+2)
			{
				Logger.log("X : "+ x + " - " + (String)grpCtryCurrencyInfo.get(x+1), "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO, (String)grpCtryCurrencyInfo.get(1));

				if(((String)grpCtryCurrencyInfo.get(x+1)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupServiceTaxBreakUp    ");
					delQry.append("	WHERE 								   ");
					delQry.append("		groupServTaxId				= ?	   ");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupServiceTaxBreakUp 	");
					delQry.append("	WHERE 									");
					delQry.append("		groupServTaxId		= (SELECT groupServTaxId FROM GroupServiceTaxBreakUp WHERE groupServTaxId = ? AND recordStatus = 'U' )				");
					delQry.append("	AND	recordStatus		= 'A'			");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupServiceTaxBreakUp SET		    ");
					updQry.append("		recordStatus		= 'A',				");
					//updQry.append("		updatedBy			= ? ,				");
					//updQry.append("		updatedDate			= " + currentdatetime + ",		");
					updQry.append("		authorizedBy		= ? ,				");
					updQry.append("		authorizedUlId		= ? ,				");
					updQry.append("		authorizedDate		= " + currentdatetime + "			");
					updQry.append("	WHERE 										");
					updQry.append("		groupServTaxId			= ?				");
					updQry.append("	AND	recordStatus		= 'U'				");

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
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupTax", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupTax", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public TransactionDataObj computeFixDestAmtServiceTax(TransactionDataObj txnObj) {
		
		txnObj = getGroupServiceTaxBreakUpDetails(txnObj);
		
		if(txnObj.isServiceTaxDefine())
		{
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
			
			payAmountD = payAmountBeforeTaxD + (Double.parseDouble("" + Math.round(servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
			payAmount = Math.round(payAmountD);		
			
			txnObj.setTransactionDestinationAmount(""+payAmount);	
			txnObj.setEduCessFlatPercFlag(eduCessFlatPercFlag);
			txnObj.setEduCessTax(eduCessTaxAmt);
			txnObj.setHighEduCessFlatPercFlag(highEduCessFlatPercFlag);
			txnObj.setHighEduCessTax(highEduCessTaxAmt);
			txnObj.setMaxServTaxAllowedApplicable(maxServTaxAllowedApplicable);
			txnObj.setMaxServTaxAllowed(maxServTaxAllowed);
			txnObj.setServTax(servTaxAmt);
			
			
		}
		else
		{
			serviceTaxErrCode = "STERR1001";
			serviceTaxErrMsg = "Service Tax Not Define.";
			Logger.log("Service Tax not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
			
			//txnObj.setTxnErrCode(serviceTaxErrCode);
			//txnObj.setTxnErrMsg(serviceTaxErrMsg);
			//txnObj.setTxnErrParam(serviceTaxErrParam);
		}			

		Logger.log(" Service Tax Result for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getRecvRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Destination Amount : " + txnObj.getRecvCurrencyCode() + " " + txnObj.getTransactionDestinationAmount() + "\n"
			+ "EduCess FlatPercFlag : " + txnObj.getEduCessFlatPercFlag() + "\n"
			+ "EduCessTax : " + txnObj.getEduCessTax() + "\n"
			+ "HighEduCess FlatPercFlag : " + txnObj.getHighEduCessFlatPercFlag() + "\n"
			+ "HighEduCessTax : " + txnObj.getHighEduCessTax() + "\n"
			+ "Total EduCessTax : " + Math.round(Double.parseDouble(txnObj.getEduCessTax()) + Double.parseDouble(txnObj.getHighEduCessTax()))+ "\n"
			+ "Max Service Tax Allowed Applicable : " + txnObj.getMaxServTaxAllowedApplicable() + "\n"
			+ "Max Service Tax Allowed : " + txnObj.getMaxServTaxAllowed() + "\n"
			+ "Service Tax : " + txnObj.getServTax() + "\n"			
			+ "Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}
	
	public TransactionDataObj getGroupServiceTaxBreakUpDetails(TransactionDataObj txnObj) {
		
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		ArrayList result 					= new ArrayList();	
		
		txnObj.setServiceTaxDefine(false);		
		
		double amount		= Double.parseDouble("" +txnObj.getTransactionDestinationAmount());	//Transaction Amount
		double roundAmount	= Math.ceil(amount);	
		
		BigDecimal bigRoundAmount = new BigDecimal("" + roundAmount);
		
		Logger.log("bigRoundAmount : "+bigRoundAmount, "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,txnObj.getSendGroupId());
		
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
		query.append("			"+bigRoundAmount+"		");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	isActive			= 'Y'	");

		//params.add(roundAmount);
		//paramTypes.add(4);			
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

		try
		{			
			Logger.log("getGroupServiceTaxBreakUpDetails query : " + query +  "  \n params:  " + params, "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceTaxBreakUpDetails", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		
		if(result != null && result.size() > 0)
		{
			String [] serviceTaxInfo	= (String [])result.get(0);
			txnObj.setServiceTaxDefine(true);

			Logger.log("getGroupServiceTaxBreakUp roundAmount : " + roundAmount +  "rangeFrom : " + Double.parseDouble(""+serviceTaxInfo[1]) + " range To : " + Double.parseDouble(""+serviceTaxInfo[2]), "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,txnObj.getSendGroupId());
			
			payAmount = Double.parseDouble("" +txnObj.getTransactionDestinationAmount());
			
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
			
			defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
			servTaxD			= Double.parseDouble(servTax);
			eduCessD			= Double.parseDouble(eduCess);
			higherEduCessD		= Double.parseDouble(higherEduCess);
			defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
			lowerLimtD			= Double.parseDouble(lowerLimt);				

			Logger.log("inside serviceTaxData fro : " + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + "," + "\nlowerLimt : "+lowerLimt + "\ncompoundType : "+compoundType + "\ndefaultFlatServTax : "+defaultFlatServTax + "\nservTax : "+servTax + "\nservTaxFlatPercFlag : "+servTaxFlatPercFlag + "\neduCess : "+eduCess + "\neduCessFlatPercFlag : "+eduCessFlatPercFlag + "\nhigherEduCess : "+higherEduCess + "\nhighEduCessFlatPercFlag : "+highEduCessFlatPercFlag + "\nmaxServTaxAllowed : "+maxServTaxAllowed + "\nmaxServTaxAllowedApplicable : "+maxServTaxAllowedApplicable, "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,txnObj.getSendGroupId());			

		}
		else
		{
			serviceTaxErrCode = "STERR1002";
			serviceTaxErrMsg = "Service Tax Not Define for amount.";
			Logger.log("Service Tax not define for amount : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
			
			//txnObj.setTxnErrCode(serviceTaxErrCode);
			//txnObj.setTxnErrMsg(serviceTaxErrMsg);
			//txnObj.setTxnErrParam(serviceTaxErrParam);
		}			
		
		
		return txnObj;	
	}
	
	public TransactionDataObj computeDestAmtServiceTax(TransactionDataObj txnObj) {
		
		txnObj = getGroupServiceTaxBreakUpDetails(txnObj);
		
		if(txnObj.isServiceTaxDefine())
		{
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
			
			//payAmountD = payAmountBeforeTaxD - (Double.parseDouble("" + Math.round(servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
			//payAmount = Math.round(payAmountD);		
			
			//txnObj.setTransactionDestinationAmount(""+payAmount);	
			txnObj.setEduCessFlatPercFlag(eduCessFlatPercFlag);
			txnObj.setEduCessTax(eduCessTaxAmt);
			txnObj.setHighEduCessFlatPercFlag(highEduCessFlatPercFlag);
			txnObj.setHighEduCessTax(highEduCessTaxAmt);
			txnObj.setMaxServTaxAllowedApplicable(maxServTaxAllowedApplicable);
			txnObj.setMaxServTaxAllowed(maxServTaxAllowed);
			txnObj.setServTax(servTaxAmt);
		}
		else
		{
			serviceTaxErrCode = "STERR1001";
			serviceTaxErrMsg = "Service Tax Not Define.";
			Logger.log("Service Tax not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
			
			//txnObj.setTxnErrCode(serviceTaxErrCode);
			//txnObj.setTxnErrMsg(serviceTaxErrMsg);
			//txnObj.setTxnErrParam(serviceTaxErrParam);
		}			

		if("RXM".equals(txnObj.getSendGroupId().toUpperCase()) && ("CH".equalsIgnoreCase(txnObj.getSendCountryCode()) || "EU".equalsIgnoreCase(txnObj.getSendCountryCode())))
		{
			try
			{
				String conversionRate1	= (txnObj.getConversionRate() == null ? "0" : txnObj.getConversionRate()).trim();
				String finalAmount 		= (txnObj.getTransactionDestinationAmount() == null ? "0" : txnObj.getTransactionDestinationAmount()).trim();
				String fcyAmt 			= (txnObj.getTransactionAmount() == null ? "0" : txnObj.getTransactionAmount()).trim();
				String servTax 			= (txnObj.getServTax() == null ? "0" : txnObj.getServTax()).trim();
				
				BigDecimal conversionRate1bd	= new BigDecimal(""+conversionRate1);
				BigDecimal finalAmountbd 		= new BigDecimal(""+finalAmount);
				BigDecimal fcyAmtbd 			= new BigDecimal(""+fcyAmt);
				BigDecimal totalEarnPointsbd 	= new BigDecimal(""+(txnObj.getTxnEarnedLoyaltyPoints() == null ? "0" : txnObj.getTxnEarnedLoyaltyPoints()));
				BigDecimal servTaxbd 			= new BigDecimal(""+servTax);
				
				Logger.log("\n before setting values for rxm conversionRate1bd : " + conversionRate1bd + " :: finalAmountbd :: " + finalAmountbd + " :: fcyAmtbd :: " + fcyAmtbd + " :: totalEarnPointsbd :: " + totalEarnPointsbd + " :: getSendCountryCode :: " + txnObj.getSendCountryCode() + " :: customer id :: " + txnObj.getSendUserId() + "\n servTaxbd : " + servTaxbd, "GroupServiceTax.java","GroupServiceTax",null, Logger.INFO,txnObj.getSendGroupId().toUpperCase());
				
				finalAmountbd = finalAmountbd.subtract(servTaxbd).setScale(txnObj.getDestAmtDecimals(), RoundingMode.valueOf(txnObj.getRoundingOption()));
				
				Logger.log("\n finalAmountbd minus service tax : " + finalAmountbd, "GroupServiceTax.java","GroupServiceTax",null, Logger.INFO,txnObj.getSendGroupId().toUpperCase());
				
				conversionRate1bd = finalAmountbd.divide(fcyAmtbd,txnObj.getDestAmtDecimals(), RoundingMode.HALF_UP).setScale(txnObj.getExchnageRateDecimals(), RoundingMode.valueOf(txnObj.getExRateRoundingOption()));

				Logger.log("\n conversionRate1bd conversionRate1bd fcyAmtbd : " + conversionRate1bd, "GroupServiceTax.java","GroupServiceTax",null, Logger.INFO,txnObj.getSendGroupId().toUpperCase());					
				
				finalAmountbd = fcyAmtbd.multiply(conversionRate1bd).setScale(txnObj.getDestAmtDecimals(), RoundingMode.valueOf(txnObj.getRoundingOption()));
				
				Logger.log("\n finalAmountbd multiply conversionRate1bd : " + finalAmountbd, "GroupServiceTax.java","GroupServiceTax",null, Logger.INFO,txnObj.getSendGroupId().toUpperCase());
				
				totalEarnPointsbd = finalAmountbd.divide(new BigDecimal("200"),txnObj.getDestAmtDecimals(), RoundingMode.HALF_UP).setScale(txnObj.getDestAmtDecimals(), RoundingMode.valueOf(txnObj.getRoundingOption()));
				
				Logger.log("\n totalEarnPointsbd divide loyalty point : " + totalEarnPointsbd, "GroupServiceTax.java","GroupServiceTax",null, Logger.INFO,txnObj.getSendGroupId().toUpperCase());
				
				txnObj.setNetConversionRate(""+conversionRate1bd);
				txnObj.setConversionRate(""+conversionRate1);
				txnObj.setTransactionAmount(fcyAmt);
				txnObj.setTransactionDestinationAmount(""+finalAmountbd);
				txnObj.setTxnEarnedLoyaltyPoints(""+totalEarnPointsbd);
				
				Logger.log("\n after setting values for rxm conversionRate1bd : " + conversionRate1bd + " :: finalAmountbd :: " + finalAmountbd + " :: fcyAmtbd :: " + fcyAmtbd + " :: totalEarnPointsbd :: " + totalEarnPointsbd + " :: getSendCountryCode :: " + txnObj.getSendCountryCode() + " :: customer id :: " + txnObj.getSendUserId() + " :: servTaxbd :: " + servTaxbd, "GroupServiceTax.java","GroupServiceTax",null, Logger.INFO,txnObj.getSendGroupId().toUpperCase());
			}
			catch(Throwable t)
			{
				Logger.log("Error in calculating rxm amount", "GroupServiceTax.java","GroupServiceTax", t, Logger.CRITICAL,txnObj.getSendGroupId().toUpperCase());
			}
		}
		
		Logger.log(" Service Tax Result computeDestAmtServiceTax for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getRecvRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Destination Amount : " + txnObj.getRecvCurrencyCode() + " " + txnObj.getTransactionDestinationAmount() + "\n"
			+ "EduCess FlatPercFlag : " + txnObj.getEduCessFlatPercFlag() + "\n"
			+ "EduCessTax : " + txnObj.getEduCessTax() + "\n"
			+ "HighEduCess FlatPercFlag : " + txnObj.getHighEduCessFlatPercFlag() + "\n"
			+ "HighEduCessTax : " + txnObj.getHighEduCessTax() + "\n"
			+ "Total EduCessTax : " + Math.round(Double.parseDouble(txnObj.getEduCessTax()) + Double.parseDouble(txnObj.getHighEduCessTax()))+ "\n"
			+ "Max Service Tax Allowed Applicable : " + txnObj.getMaxServTaxAllowedApplicable() + "\n"
			+ "Max Service Tax Allowed : " + txnObj.getMaxServTaxAllowed() + "\n"
			+ "Service Tax : " + txnObj.getServTax() + "\n"			
			+ "Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj computeDestAmtServiceTax_Outward(TransactionDataObj txnObj) {
		
		Logger.log("Service Tax Outward : " + "[" + txnObj.toString() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
		
		txnObj = getGroupServiceTaxBreakUpDetails_Outward(txnObj);
		
		if(txnObj.isServiceTaxDefine())
		{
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

			totalEduCess = "" + (eduCessAmtD + higherEduCessAmtD);
			
			payAmountD = payAmountBeforeTaxD - (Double.parseDouble("" + (servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
			payAmount = (payAmountD);		
			
			//txnObj.setTransactionAmount(""+payAmount);
			txnObj.setTransactionNetAmount(""+payAmount);
			txnObj.setEduCessFlatPercFlag(eduCessFlatPercFlag);
			txnObj.setEduCessTax(eduCessTaxAmt);
			txnObj.setHighEduCessFlatPercFlag(highEduCessFlatPercFlag);
			txnObj.setHighEduCessTax(highEduCessTaxAmt);
			txnObj.setMaxServTaxAllowedApplicable(maxServTaxAllowedApplicable);
			txnObj.setMaxServTaxAllowed(maxServTaxAllowed);
			txnObj.setServTax(servTaxAmt);
			
			
		}
		else
		{
			serviceTaxErrCode = "STERR1001";
			serviceTaxErrMsg = "Service Tax Not Define.";
			Logger.log("Service Tax not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
			
			//txnObj.setTxnErrCode(serviceTaxErrCode);
			//txnObj.setTxnErrMsg(serviceTaxErrMsg);
			//txnObj.setTxnErrParam(serviceTaxErrParam);
		}			

		Logger.log(" Service Tax Result for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getRecvRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Destination Amount : " + txnObj.getRecvCurrencyCode() + " " + txnObj.getTransactionDestinationAmount() + "\n"
			+ "EduCess FlatPercFlag : " + txnObj.getEduCessFlatPercFlag() + "\n"
			+ "EduCessTax : " + txnObj.getEduCessTax() + "\n"
			+ "HighEduCess FlatPercFlag : " + txnObj.getHighEduCessFlatPercFlag() + "\n"
			+ "HighEduCessTax : " + txnObj.getHighEduCessTax() + "\n"
			+ "Total EduCessTax : " + (Double.parseDouble(txnObj.getEduCessTax()) + Double.parseDouble(txnObj.getHighEduCessTax()))+ "\n"
			+ "Max Service Tax Allowed Applicable : " + txnObj.getMaxServTaxAllowedApplicable() + "\n"
			+ "Max Service Tax Allowed : " + txnObj.getMaxServTaxAllowed() + "\n"
			+ "Service Tax : " + txnObj.getServTax() + "\n"			
			+ "Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}	
	
	public TransactionDataObj computeFixDestAmtServiceTax_Outward(TransactionDataObj txnObj) {
		
		Logger.log("Service Tax Outward : " + "[" + txnObj.toString() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
		
		txnObj = getGroupServiceTaxBreakUpDetails_Outward(txnObj);
		
		if(txnObj.isServiceTaxDefine())
		{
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

			totalEduCess = "" + (eduCessAmtD + higherEduCessAmtD);
			
			payAmountD = payAmountBeforeTaxD + (Double.parseDouble("" + (servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
			payAmount = (payAmountD);		
			
			DecimalFormat df1 = new DecimalFormat("0");
			df1.setRoundingMode(RoundingMode.CEILING);
			
			BigDecimal bigDestinationAmt = new BigDecimal("" + payAmount);
			Logger.log("bigDestinationAmt(bigdeci) : "+bigDestinationAmt, "GroupServiceTax.jsp", "CONVERSIONRATELOG", null, Logger.INFO,txnObj.getSendGroupId());
			//bigDestinationAmt = bigDestinationAmt.setScale(2,BigDecimal.ROUND_UP);	
			bigDestinationAmt = bigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			Logger.log("bigDestinationAmt(ROUND) : "+bigDestinationAmt +" - "  +   df1.format(payAmount), "GroupServiceTax.jsp", "CONVERSIONRATELOG", null, Logger.INFO,txnObj.getSendGroupId());
			
			txnObj.setTransactionAmount(""+bigDestinationAmt);
			txnObj.setTransactionNetAmount(""+bigDestinationAmt);
			txnObj.setEduCessFlatPercFlag(eduCessFlatPercFlag);
			txnObj.setEduCessTax(eduCessTaxAmt);
			txnObj.setHighEduCessFlatPercFlag(highEduCessFlatPercFlag);
			txnObj.setHighEduCessTax(highEduCessTaxAmt);
			txnObj.setMaxServTaxAllowedApplicable(maxServTaxAllowedApplicable);
			txnObj.setMaxServTaxAllowed(maxServTaxAllowed);
			txnObj.setServTax(servTaxAmt);
		}
		else
		{
			serviceTaxErrCode = "STERR1001";
			serviceTaxErrMsg = "Service Tax Not Define.";
			Logger.log("Service Tax not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
			
			//txnObj.setTxnErrCode(serviceTaxErrCode);
			//txnObj.setTxnErrMsg(serviceTaxErrMsg);
			//txnObj.setTxnErrParam(serviceTaxErrParam);
		}			

		Logger.log(" Service Tax Result for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getRecvRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Destination Amount : " + txnObj.getRecvCurrencyCode() + " " + txnObj.getTransactionDestinationAmount() + "\n"
			+ "EduCess FlatPercFlag : " + txnObj.getEduCessFlatPercFlag() + "\n"
			+ "EduCessTax : " + txnObj.getEduCessTax() + "\n"
			+ "HighEduCess FlatPercFlag : " + txnObj.getHighEduCessFlatPercFlag() + "\n"
			+ "HighEduCessTax : " + txnObj.getHighEduCessTax() + "\n"
			+ "Total EduCessTax : " + (Double.parseDouble(txnObj.getEduCessTax()) + Double.parseDouble(txnObj.getHighEduCessTax()))+ "\n"
			+ "Max Service Tax Allowed Applicable : " + txnObj.getMaxServTaxAllowedApplicable() + "\n"
			+ "Max Service Tax Allowed : " + txnObj.getMaxServTaxAllowed() + "\n"
			+ "Service Tax : " + txnObj.getServTax() + "\n"			
			+ "Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}
	
	public TransactionDataObj getGroupServiceTaxBreakUpDetails_Outward(TransactionDataObj txnObj) {
		
		Logger.log("Service Tax Outward : " + "[" + txnObj.toString() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
		
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		ArrayList result 					= new ArrayList();	
		
		txnObj.setServiceTaxDefine(false);		
		
		double amount		= Double.parseDouble("" +txnObj.getTransactionNetAmount());	//Transaction Amount
		double roundAmount	= Math.ceil(amount);	
		
		BigDecimal bigRoundAmount = new BigDecimal("" + roundAmount);
		
		Logger.log("bigRoundAmount : "+bigRoundAmount, "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,txnObj.getSendGroupId());
		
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
		query.append("			"+bigRoundAmount+"		");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	isActive			= 'Y'	");

		//params.add(roundAmount);
		//paramTypes.add(4);			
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

		try
		{			
			Logger.log("getGroupServiceTaxBreakUpDetails query : " + query +  "  \n params:  " + params, "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceTaxBreakUpDetails", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		
		if(result != null && result.size() > 0)
		{
			String [] serviceTaxInfo	= (String [])result.get(0);
			txnObj.setServiceTaxDefine(true);

			Logger.log("getGroupServiceTaxBreakUp roundAmount : " + roundAmount +  "rangeFrom : " + Double.parseDouble(""+serviceTaxInfo[1]) + " range To : " + Double.parseDouble(""+serviceTaxInfo[2]), "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,txnObj.getSendGroupId());
			
			payAmount = Double.parseDouble("" +txnObj.getTransactionNetAmount());
			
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
			
			defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
			servTaxD			= Double.parseDouble(servTax);
			eduCessD			= Double.parseDouble(eduCess);
			higherEduCessD		= Double.parseDouble(higherEduCess);
			defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
			lowerLimtD			= Double.parseDouble(lowerLimt);				

			Logger.log("inside serviceTaxData for : " + payAmountBeforeTaxD + ", " +  txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + "," + "\nlowerLimt : "+lowerLimt + "\ncompoundType : "+compoundType + "\ndefaultFlatServTax : "+defaultFlatServTax + "\nservTax : "+servTax + "\nservTaxFlatPercFlag : "+servTaxFlatPercFlag + "\neduCess : "+eduCess + "\neduCessFlatPercFlag : "+eduCessFlatPercFlag + "\nhigherEduCess : "+higherEduCess + "\nhighEduCessFlatPercFlag : "+highEduCessFlatPercFlag + "\nmaxServTaxAllowed : "+maxServTaxAllowed + "\nmaxServTaxAllowedApplicable : "+maxServTaxAllowedApplicable, "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,txnObj.getSendGroupId());			

		}
		else
		{
			serviceTaxErrCode = "STERR1002";
			serviceTaxErrMsg = "Service Tax Not Define for amount.";
			Logger.log("Service Tax not define for amount : " + "[" + txnObj.toString() + ", " +  txnObj.getTransactionNetAmount() + ", " + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "GroupServiceTax.java", "GroupServiceTax", null, Logger.WARNING,txnObj.getSendGroupId());
			
			//txnObj.setTxnErrCode(serviceTaxErrCode);
			//txnObj.setTxnErrMsg(serviceTaxErrMsg);
			//txnObj.setTxnErrParam(serviceTaxErrParam);
		}			
		
		
		return txnObj;	
	}
	
	public String calServiceTax(String amtReceived, String groupId)
	{
		String finalServiceTax = "",tax = "";
		DecimalFormat df = new DecimalFormat("0.00");
		double calculateCurrentCharge, calculateEduCess, calculateServiceCharge;
		 
		try
		{
			String	amount = df.format(Double.parseDouble(amtReceived));
			double amountReceived =Double.parseDouble(amount);
			
			if(amountReceived <= 0)
			{
				calculateCurrentCharge = 0;
			}
			else if(amountReceived<=100000)
			{
				calculateCurrentCharge = (amountReceived) * (0.18/100);

				if(calculateCurrentCharge<45)
				{
					calculateCurrentCharge = 45;
				}
			}
			else if (amountReceived<=1000000)
			{
				calculateCurrentCharge = ((amountReceived-100000) * (0.090/100)) + 180;
			}
			else
			{
				calculateCurrentCharge = ((amountReceived-1000000) * (0.018/100)) + 990;
				if(calculateCurrentCharge > 10800)
				{
					calculateCurrentCharge = 10800;
				}
			}

			calculateServiceCharge = calculateCurrentCharge;
			calculateEduCess = calculateServiceCharge * (0/100);
			tax = df.format(calculateEduCess + calculateServiceCharge);
			finalServiceTax = ""+tax;
			
			Logger.log("GroupId : "+groupId+" Received Amount: "+amtReceived+" Calculate Education Fees : "+calculateEduCess+" Calculated Service Charge : "+ calculateServiceCharge+" finalServiceTax : "+finalServiceTax, "GroupServiceTax.java", "GroupServiceTax", null, Logger.INFO,groupId);
							
		}
		catch(Exception e)
		{
			Logger.log("Error in calServiceTax groupId : " + groupId + " amtReceived : " + amtReceived, "GroupServiceTax.java", "GroupServiceTax", e, Logger.CRITICAL,groupId);
			
		}
		
		return finalServiceTax;	
	}
	
	public String computeServiceTax(ArrayList serviceTaxList) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	

		long payAmount = 0;
		String servTaxAmt			= "0";
		String eduCessTaxAmt		= "0";
		String highEduCessTaxAmt	= "0";
		String strServiceTax		= null;

		String servTax = "", eduCess = "", higherEduCess = "", totalEduCess = "",  computedServTax = "", defaultFlatServTax = "", payAmtMinusLowerLimit = "", maxServTaxAllowed = "", lowerLimt = "" ;

		double servTaxD = 0.0d, eduCessD = 0.0d, higherEduCessD = 0.0d, computedServTaxD = 0.0d, defaultFlatServTaxD = 0.0d, payAmtMinusLowerLimitD = 0.0d, maxServTaxAllowedD = 0.0d, lowerLimtD = 0.0d;
		
		double servTaxAmtD = 0.0d, eduCessAmtD = 0.0d, higherEduCessAmtD = 0.0d, payAmountBeforeTaxD = 0.0d, payAmountD = 0.0d;
		
		String destPayAmtStr = "", servTaxFlatPercFlag = "", eduCessFlatPercFlag = "", highEduCessFlatPercFlag = "", maxServTaxAllowedApplicable = "", compoundType = "";

		double amount		= Double.parseDouble((String)serviceTaxList.get(5));	//Transaction Amount
		double roundAmount	= Math.ceil(amount);			
		
		query.append(" SELECT							");  
		query.append("		roleId,						"); //0   
		query.append("		rangeFrom,					");       
		query.append("		rangeTo,					");       
		query.append("		compoundType,				");       
		query.append("		defaultServTaxFlat,			");       
		query.append("		servTax,					"); //5   
		query.append("		servTaxFlatPercFlag,		");       
		query.append("		eduCessTax,					");       
		query.append("		eduCessFlatPercFlag,		");       
		query.append("		highEduCessTax,				");       
		query.append("		highEduCessFlatPercFlag,	"); //10  
		query.append("		maxServTaxAllowed,			"); //11  
		query.append("		maxServTaxAllowedApplicable	");       
		query.append(" FROM 							"); 
		query.append(" 		GroupServiceTaxBreakUp		"); 
		query.append(" WHERE 							");
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	isActive			= 'Y'	");
		
		params.add(roundAmount);
		paramTypes.add(4);
		params.add((String)serviceTaxList.get(0));
		paramTypes.add(0);
		params.add((String)serviceTaxList.get(1));
		paramTypes.add(0);
		params.add((String)serviceTaxList.get(2));
		paramTypes.add(0);
		params.add((String)serviceTaxList.get(3));
		paramTypes.add(0);
		params.add((String)serviceTaxList.get(4));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)serviceTaxList.get(0));

			if(result != null && result.size() > 0)
			{
				String [] serviceTaxInfo	= (String [])result.get(0);						
				
				payAmount = (long)(Double.parseDouble((String)serviceTaxList.get(5)));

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
				
				defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
				servTaxD			= Double.parseDouble(servTax);
				eduCessD			= Double.parseDouble(eduCess);
				higherEduCessD		= Double.parseDouble(higherEduCess);
				defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
				lowerLimtD			= Double.parseDouble(lowerLimt);			

				if(maxServTaxAllowedApplicable.equals("Y"))
					maxServTaxAllowedD = Double.parseDouble(maxServTaxAllowed);//6000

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
				
				//strServiceTax = Double.toString((Double.parseDouble("" + Math.round(servTaxAmtD)) + Double.parseDouble("" + totalEduCess)));
				
				strServiceTax = Double.toString((Double.parseDouble("" + servTaxAmtD) + Double.parseDouble("" + totalEduCess)));
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in computeServiceTax", "GroupServiceTax.java", "GroupServiceTax", t, Logger.CRITICAL,(String)serviceTaxList.get(0));
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
			result		= null;
		}
		return strServiceTax;
	}
	
}
