/*
 * @(#)GroupFeeTaxBreakUp.java	04-May-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			GroupFeeTaxBreakUp

*  Class Description:	This class use to manage GroupFeeTaxBreakUp details.

*  Methods List:         

	public int addGroupFeeTaxBreakUp(ArrayList groupFeeTaxBreakUpData);
	
	public String getNextGroupFeeTaxId(String groupId);
	
	public ArrayList getGroupFeeBreakUpMaker(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency);
	
	public int modifyGroupFeeTaxBreakUpMaker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupFeeTaxBreakUpChk(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency);
	
	public int modifyGroupFeeTaxChecker(ArrayList grpFeeTaxBreakUpData)
	
	*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupFeeTaxBreakUp.jsp

*  Version:				1.00, 04-May-2012

*  Author:				Shankar
*/	
public class GroupFeeTaxBreakUp implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupFeeTaxBreakUp(){

		repository = new SQLRepository();
	}
	
	public String getNextGroupFeeTaxId(String groupId)
    {
		String groupFeeTaxId	= "1";
		String temp [] 	= null;
		StringBuffer selectQuery= new StringBuffer();
		ArrayList result = null;

		selectQuery.append(" SELECT max(groupFeeTaxId) FROM  GroupFeeTaxBreakUp ");

		try
		{
			result	= repository.getRepositoryItems(selectQuery, groupId);	

			if(result != null && result.size() > 0 )
			{
				temp = (String[])result.get(0);

				if(temp[0] != null)
				{
					groupFeeTaxId = (Integer.parseInt(temp[0]) + 1) + "";                    
				}
			}
		}
		catch(Throwable t)
		{
		   Logger.log("Error in getNextGroupFeeTaxId", "GroupFeeTaxBreakUp.java", " GroupFeeTaxBreakUp", t, Logger.CRITICAL,groupId);
		   groupFeeTaxId = null;
		}
		finally
		{
			selectQuery = null;
			result      = null;
		}

		return groupFeeTaxId;
	}

	public int addGroupFeeTaxBreakUp(ArrayList groupFeeTaxBreakUpData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupFeeTaxBreakUpData.get(1));
		
		try
		{
			String groupFeeTaxId = getNextGroupFeeTaxId((String)groupFeeTaxBreakUpData.get(1));

			insQry.append(" INSERT INTO GroupFeeTaxBreakUp (			");
			insQry.append("		groupFeeTaxId,							"); //0
			insQry.append("		groupId,								");//1
			insQry.append("		recordStatus,							"); //default
			insQry.append("		sendCountryCode,						");//2
			insQry.append("		sendCurrencyCode,						");//3 
			insQry.append("		recvCountryCode,						");//4
			insQry.append("		recvCurrencyCode,						");//5
			insQry.append("		sendModeCode,							");//22 
			insQry.append("		programCode,							");//23 
			insQry.append("		roleId,									"); //6
			insQry.append("		rangeFrom,					            ");//7
			insQry.append("		rangeTo,						        ");//8 
			insQry.append("		compoundType,							");//9 
			insQry.append("		defaultFeeTaxFlat,						");//10
			insQry.append("		feeTax,									");//11
			insQry.append("		feeTaxFlatPercFlag,						");//12
			insQry.append("		eduCessTax,								");//13
			insQry.append("		eduCessFlatPercFlag,					");//14
			insQry.append("		highEduCessTax,							");//15
			insQry.append("		highEduCessFlatPercFlag,				");//16
			insQry.append("		maxFeeTaxAllowed,						");//17
			insQry.append("		maxFeeTaxAllowedApplicable,				");//18
			insQry.append("		updatedBy,								");//19
			insQry.append("		updatedDate,							");//20
			insQry.append("		isActive)								");//21
			insQry.append("	     VALUES ( ?, ?, ?, ?, ?,?, ?, ?, ?, ?,	");
			insQry.append("		?, ?, ?, ?, ?,  ?, ?, ?, ?, ?, ?,?,?, " + currentdatetime +",?)");

			params.add(groupFeeTaxId);//groupFeeTaxId
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(1));//groupId
			paramTypes.add(0);
			params.add("U");//recordStatus
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(4));//recvCountryCode
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(5));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(20));//sendModeCode
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(21));//programCode
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(6));//roleId
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(7));//rangeFrom
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(8));//rangeTo
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(9));//compoundType
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(10));//defaultFeeTaxFlat
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(11));//feeTax
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(12));//feeTaxFlatPercFlag
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(13));//eduCessTax
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(14));//eduCessFlatPercFlag
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(15));//highEduCessTax
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(16));//highEduCessFlatPercFlag
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(17));//maxFeeTaxAllowed
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(18));//maxFeeTaxAllowedApplicable
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(0));//updatedBy
			paramTypes.add(0);
			params.add((String)groupFeeTaxBreakUpData.get(19));// Is Active
			paramTypes.add(0);

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupFeeTaxBreakUpData.get(1));
				Logger.log("addGroupFeeTaxBreakUp()   insQry : " + insQry + "  \n params :"  + params, "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", null, Logger.DEBUG, (String)groupFeeTaxBreakUpData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupFeeTaxBreakUp()", "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", t, Logger.CRITICAL, (String)groupFeeTaxBreakUpData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupFeeTaxBreakUp()", "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", t, Logger.CRITICAL, (String)groupFeeTaxBreakUpData.get(1));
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
	
	public ArrayList getGroupFeeBreakUpMaker(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.groupFeeTaxId,					");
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
		query.append("       a.defaultFeeTaxFlat,				");
		query.append("       a.feeTax,							");
		query.append("       a.feeTaxFlatPercFlag,				");
		query.append("       a.eduCessTax,						");
		query.append("       a.eduCessFlatPercFlag,				");
		query.append("       a.highEduCessTax,					");
		query.append("       a.highEduCessFlatPercFlag,			");
		query.append("       a.maxFeeTaxAllowed,				");
		query.append("       a.maxFeeTaxAllowedApplicable,		");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("      a.isActive	 						");
		query.append(" FROM 									");
		query.append(" 		GroupFeeTaxBreakUp a,				");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		query.append(" ORDER BY a.groupFeeTaxId, a.recordStatus	");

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
			Logger.log("getGroupFeeBreakUp() "+query + " \n params : " +params , "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupFeeBreakUp ()", "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
public int modifyGroupFeeTaxBreakUpMaker(ArrayList grpCtryCurrencyInfo)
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

					insQry.append(" INSERT INTO  GroupFeeTaxBreakUp (			");
					insQry.append("			  groupFeeTaxId, 					");
					insQry.append("		      groupId,							");
					insQry.append("		      recordStatus,						");
					insQry.append("		      sendCountryCode,					");
					insQry.append("		      sendCurrencyCode,					");
					insQry.append("		      recvCountryCode,					");
					insQry.append("		      recvCurrencyCode,					");
					insQry.append("		      sendModeCode,						");
					insQry.append("		      programCode,						");
					insQry.append("		      roleId,							");
					insQry.append("		      rangeFrom,						");
					insQry.append("		      rangeTo,							");
					insQry.append("		      compoundType,						");
					insQry.append("		      defaultFeeTaxFlat,				");
					insQry.append("		      feeTax,							");
					insQry.append("		      feeTaxFlatPercFlag,				");
					insQry.append("		      eduCessTax,						");
					insQry.append("		      eduCessFlatPercFlag,				");
					insQry.append("		      highEduCessTax,					");
					insQry.append("		      highEduCessFlatPercFlag,			");
					insQry.append("		      maxFeeTaxAllowed,					");
					insQry.append("		      maxFeeTaxAllowedApplicable,		");
					insQry.append("		      updatedBy,						");
					insQry.append("		      updatedUlId,						");
					insQry.append("		      updatedDate,						");
					insQry.append("		      authorizedBy,						");
					insQry.append("		      authorizedDate,					");
					insQry.append("		      isActive)							");
					insQry.append("		     (									");
					insQry.append("		SELECT 									");
					insQry.append("			  groupFeeTaxId, 					");
					insQry.append("		      groupId,							");
					insQry.append("		      'U',								");
					insQry.append("		      sendCountryCode,					");
					insQry.append("		      sendCurrencyCode,					");
					insQry.append("		      recvCountryCode,					");
					insQry.append("		      recvCurrencyCode,					");
					insQry.append("		      sendModeCode,						");
					insQry.append("		      programCode,						");
					insQry.append("		      roleId,							");
					insQry.append("		      ?,								");//4
					insQry.append("		      ?,								");//5
					insQry.append("		      ?,								");//6
					insQry.append("		      ?,								");//7
					insQry.append("		      ?,								");//8
					insQry.append("		      ?,								");//9
					insQry.append("		      ?,								");//10
					insQry.append("		      ?,								");//11
					insQry.append("		      ?,								");//12
					insQry.append("		      ?,								");//13
					insQry.append("		      ?,								");//14
					insQry.append("		      ?,								");//15
					insQry.append("		      ?,								");//16
					insQry.append("		      ?,								");//17
					insQry.append("  " + currentdatetime + ",			");
					insQry.append("		      authorizedBy,						");
					insQry.append("		      authorizedDate,					");
					insQry.append("		      ?					                ");//18
					insQry.append("		FROM									");
					insQry.append("			  GroupFeeTaxBreakUp				");
					insQry.append("		WHERE									");
			        insQry.append("		groupFeeTaxId				= ?	)		");//1

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)grpCtryCurrencyInfo.get(x+3));//4
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+4));//5
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+5));//6
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+6));//7
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));//8
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));//9
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));//10
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));//11
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11));//12
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+12));//13
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));//14
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));//15
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));//0
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));//16
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));//2
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupFeeTaxBreakUp SET			    	");
					updQry.append("		rangeFrom					= ? ,			");//0     
					updQry.append("		rangeTo						= ? ,			");//1     
					updQry.append("		compoundType				= ? ,			");//2     
					updQry.append("		defaultFeeTaxFlat			= ? ,			");//3     
					updQry.append("		feeTax						= ? ,			");//4     
					updQry.append("		feeTaxFlatPercFlag			= ? ,			");//5     
					updQry.append("		eduCessTax					= ? ,			");//6     
					updQry.append("		eduCessFlatPercFlag			= ? ,			");//7     
					updQry.append("		highEduCessTax				= ? ,			");//8     
					updQry.append("		highEduCessFlatPercFlag		= ? ,			");//9     
					updQry.append("		maxFeeTaxAllowed			= ? ,			");//10    
					updQry.append("		maxFeeTaxAllowedApplicable	= ? ,			");//11    
					updQry.append("		updatedBy					= ? ,			");//12    
					updQry.append("		updatedDate					= " + currentdatetime + ",	");	       
					updQry.append("		isActive					= ?				");//13    
					updQry.append("	WHERE 											");        
					updQry.append("		groupFeeTaxId				= ?				");//14    
					updQry.append("	AND	recordStatus				= 'U'			");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)grpCtryCurrencyInfo.get(x+3));//0 
					paramTypes.add(0);                                   
					params.add((String)grpCtryCurrencyInfo.get(x+4));//1 
					paramTypes.add(0);                                   
					params.add((String)grpCtryCurrencyInfo.get(x+5));//2 
					paramTypes.add(0);                                   
					params.add((String)grpCtryCurrencyInfo.get(x+6));//3 
					paramTypes.add(0);                                   
					params.add((String)grpCtryCurrencyInfo.get(x+7));//4 
					paramTypes.add(0);                                   
					params.add((String)grpCtryCurrencyInfo.get(x+8));//5 
					paramTypes.add(0);                                   
					params.add((String)grpCtryCurrencyInfo.get(x+9));//6 
					paramTypes.add(0);                                   
					params.add((String)grpCtryCurrencyInfo.get(x+10));//7
					paramTypes.add(0);                                   
					params.add((String)grpCtryCurrencyInfo.get(x+11));//8
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+12));//9
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));//10
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));//11
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));//12	
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));//13
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));//14
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes); 
				}
			}
			try
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
				Logger.log("modifyGroupFeeTaxBreakUpMaker() "+ quries + " \n paramsList : " +paramsList , "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", null, Logger.INFO, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in inner modifyGroupFeeTaxBreakUpMaker() ", "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in outer modifyGroupFeeTaxBreakUpMaker() ", "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	
  public ArrayList getGroupFeeTaxBreakUpChk(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency)
  {
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query 				= new StringBuffer();
	ArrayList result 				= new ArrayList();

	query.append(" SELECT									");
	query.append(" 		 a.groupFeeTaxId,					");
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
	query.append("       a.defaultFeeTaxFlat,				");
	query.append("       a.feeTax,							");
	query.append("       a.feeTaxFlatPercFlag,				");
	query.append("       a.eduCessTax,						");
	query.append("       a.eduCessFlatPercFlag,				");
	query.append("       a.highEduCessTax,					");
	query.append("       a.highEduCessFlatPercFlag,			");
	query.append("       a.maxFeeTaxAllowed,				");
	query.append("       a.maxFeeTaxAllowedApplicable,		");
	query.append("       a.updatedBy,						");
	query.append("       a.updatedDate,						");
	query.append("       a.authorizedBy,					");
	query.append("       a.authorizedDate,					");
	query.append("       b.roleName,						");
	query.append("       b.roleType, 						");
	query.append("      a.isActive	 						");
	query.append(" FROM 									");
	query.append(" 		GroupFeeTaxBreakUp a,				");
	query.append(" 		role_mst b							");
	query.append(" WHERE 									");
	query.append(" 		a.roleId = b.roleId 				");
	query.append(" AND	a.groupId			= ?				");
	query.append(" AND	a.sendCountryCode	= ?				");
	query.append(" AND	a.sendCurrencyCode	= ?				");
	query.append(" AND	a.recvCountryCode	= ?				");
	query.append(" AND	a.recvCurrencyCode	= ?				");
	query.append(" ORDER BY a.groupFeeTaxId, a.recordStatus	");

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
		result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		
		Logger.log(" query "+query + " \n params : " +params , "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", null, Logger.INFO,groupId);
	}
	catch(Throwable t)
	{
		Logger.log("Error in query getGroupFeeTaxBreakUpChk() ", "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", t, Logger.CRITICAL,groupId);
	}
	finally
	{
		params     = null;
		paramTypes = null;
		query      = null;
	}
	return result;
  }
  
    public int modifyGroupFeeTaxChecker(ArrayList grpFeeTaxBreakUpData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpFeeTaxBreakUpData.get(1));
		
		try
		{
			for(int x=1; x < grpFeeTaxBreakUpData.size(); x = x+2)
			{
				//Logger.log("X : "+ x + " - " + (String)grpFeeTaxBreakUpData.get(x+1), "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", null, Logger.INFO);

				if(((String)grpFeeTaxBreakUpData.get(x+1)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupFeeTaxBreakUp    	   ");
					delQry.append("	WHERE 								   ");
					delQry.append("		groupFeeTaxId				= ?	   ");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpFeeTaxBreakUpData.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupFeeTaxBreakUp 		");
					delQry.append("	WHERE 									");
					delQry.append("		groupFeeTaxId		= (SELECT groupFeeTaxId FROM GroupFeeTaxBreakUp WHERE groupFeeTaxId = ? AND recordStatus = 'U' )			  ");
					delQry.append("	AND	recordStatus		= 'A'			");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpFeeTaxBreakUpData.get(x+1));
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupFeeTaxBreakUp SET		    	");
					updQry.append("		recordStatus		= 'A',				");
					updQry.append("		updatedBy			= ? ,				");
					updQry.append("		updatedDate			= " + currentdatetime +",	");
					updQry.append("		authorizedBy		= ? ,				");
					updQry.append("		authorizedDate		= " + currentdatetime +"	");
					updQry.append("	WHERE 										");
					updQry.append("		groupFeeTaxId		= ?					");
					updQry.append("	AND	recordStatus		= 'U'				");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpFeeTaxBreakUpData.get(0));
					paramTypes.add(0);
					params.add((String)grpFeeTaxBreakUpData.get(0));
					paramTypes.add(0);
					params.add((String)grpFeeTaxBreakUpData.get(x+1));
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpFeeTaxBreakUpData.get(1));
				Logger.log(" quries "+quries + " \n paramsList : " +paramsList , "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", null, Logger.INFO,(String)grpFeeTaxBreakUpData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in inner  modifyGroupFeeTaxChecker () ", "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", t, Logger.CRITICAL, (String)grpFeeTaxBreakUpData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in outer modifyGroupTax", "GroupFeeTaxBreakUp.java", "GroupFeeTaxBreakUp", t, Logger.CRITICAL, (String)grpFeeTaxBreakUpData.get(1));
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
}	
