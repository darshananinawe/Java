/*
 * @(#)GroupMerchant.java	16-May-2012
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
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			GroupMerchant

*  Class Description:	This class use to manage GroupMerchant details.

*  Methods List:         
  
    public ArrayList getActiveMerchantLoginList(String groupId);
	
	public int addGroupMerchantChargesBreakUp(ArrayList groupMerchantChargesBreakUpInfo);
	
	public ArrayList getGroupMerchantChargesBreakUp(ArrayList currencyData);
	
	public int modifyGroupChargesBreakUpMaker(ArrayList grpChargesBreakUpInfo);
	
	public int modifyMerchantChargesBreakUpChecker(ArrayList grpChargesBreakUpInfo);
	
  					
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addGroupMerchantChargesBreakUpAction.jsp

*  Version:				1.00, 16-May-2012

*  Author:				Avenues
*/

public class GroupMerchant implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupMerchant(){

		repository = new SQLRepository();
	}
	
	public ArrayList getActiveMerchantLoginList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		userId,				");
		query.append("		loginId				");
		query.append(" FROM						");
		query.append("		UserMaster	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" AND	roleId  IN (SELECT roleId FROM role_mst WHERE roleType ='MERCH')	");
		query.append(" AND  groupId  = ?		");
		query.append(" ORDER BY					");
		query.append("		loginId				");		
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActiveMerchantLoginList"+query, "Login.java", "Login", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveMerchantLoginList", "Login.java", "Login", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;			
			query  = null;
		}

		return result;
	}
	
	public int addGroupMerchantChargesBreakUp(ArrayList groupMerchantChargesBreakUpInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupMerchantChargesBreakUpInfo.get(1));
		
		try
		{
			//Logger.log("addGroupMerchantCurrencyRate()    \n groupMerchantCurrRateInfo "+groupMerchantChargesBreakUpInfo.size(), "GroupMerchantCurrencyRate.java", "GroupMerchantCurrencyRate", null, Logger.INFO);
			RGSequence rgSeq       = new RGSequence();
			String merchCurrRateId = rgSeq.getNextMerchChargesBreakUpId((String)groupMerchantChargesBreakUpInfo.get(1));
			rgSeq                  = null;

			insQry.append(" INSERT INTO GroupMerchantChargesBreakUp (				");
			insQry.append("		merchCurrRateId,									");	//0 merchCurrRateId   
			insQry.append("		groupId,								            ");//1 groupId
			insQry.append("		userId,												 ");//2 userId
			insQry.append("		loginId,								            ");//3loginId
			insQry.append("		recordStatus,									    ");//4 recordStatus    
			insQry.append("		sendCountryCode,								    ");	//5 sendCountryCode    
			insQry.append("		sendCurrencyCode,							        ");	//6 sendCurrencyCode    
			insQry.append("		recvCountryCode,							        ");	//7 recvCountryCode   
			insQry.append("		recvCurrencyCode,							        ");	//8 recvCurrencyCode   
			insQry.append("		sendModeCode,									    ");	//9 sendModeCode   
			insQry.append("		programCode,									    ");	//9 programCode   
			insQry.append("		roleId,									            ");	//10 roleId  
			insQry.append("		rangeFrom,					                        "); //11 rangeFrom    
			insQry.append("		rangeTo,						                    ");	//12 rangeTo  
			insQry.append("		merchTxnSpread,				                        ");	//13merchTxnSpread  
			insQry.append("		isMerchSpreadApplicable,							");	//14isMerchSpreadApplicable 
			insQry.append("		merchServiceCharge,									");// merchServiceCharge
			insQry.append("		isMerchSvcChargeApplicable,							");// isMerchSvcChargeApplicable
			insQry.append("		serviceChargeflatPercFlag,							");// serviceChargeflatPercFlag
			insQry.append("		merchantTxnFee,										");// merchantTxnFee
			insQry.append("		ismerchantFeeApplicable,							");// ismerchantFeeApplicable
			insQry.append("		merchFeeFlatPercFlag,								");// merchFeeFlatPercFlag
			insQry.append("		isActive,											");	//15isActive
			insQry.append("		updatedBy,											");//16updatedBy	        
			insQry.append("		updatedUlId,										");//16updatedBy	        
			insQry.append("		updatedDate)										");//17updatedDate
			insQry.append("	     VALUES ( ?, ?, ?, ?, ? , ?, ?,	?, ?, ?, ?, ?,		");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " + currentdatetime + "        	");
									

			params.add(merchCurrRateId);//0 merchCurrRateId  
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(1));//1 groupId
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(2));//2 userId
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(2));//3 userId
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(4));//4 recordStatus    
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(5));//5 sendCountryCode   
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(6));//6 sendCurrencyCode
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(9));//7 recvCountryCode  
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(10));//8 recvCurrencyCode
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(7));//9 sendModeCode
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(8));//9 programCode
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(12));//10 roleId  
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(14));//11 rangeFrom
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(15));//12 rangeTo 
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(16));//13 merchTxnSpread  
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(17));//14 isMerchSpreadApplicable
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(18));//15 merchServiceCharge
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(19));//16 isMerchSvcChargeApplicable
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(20));//17 serviceChargeflatPercFlag
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(21));// merchantTxnFee
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(22));// ismerchantFeeApplicable
			paramTypes.add(0);
			params.add((String)groupMerchantChargesBreakUpInfo.get(23));// merchFeeFlatPercFlag
			paramTypes.add(0);
			params.add("Y");//18isActive
			paramTypes.add(0);
			//params.add((String)groupMerchantChargesBreakUpInfo.get(0));//19 updatedBy
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			//Logger.log("addGroupMerchantChargesBreakUp()   insQry : " + insQry + "  \n params :"  + params+" \n groupMerchantCurrRateInfo "+groupMerchantChargesBreakUpInfo.size(), "GroupMerchantCurrencyRate.java", "GroupMerchantCurrencyRate", null, Logger.INFO);

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupMerchantChargesBreakUpInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupMerchantCurrencyRate() inner", "GroupMerchantCurrencyRate.java", "GroupMerchantCurrencyRate", t, Logger.CRITICAL, (String)groupMerchantChargesBreakUpInfo.get(1));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupMerchantCurrencyRate()", "RGCurrencyRate.java", "GroupMerchantCurrencyRate", t, Logger.CRITICAL, (String)groupMerchantChargesBreakUpInfo.get(1));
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
	
	public ArrayList getGroupMerchantChargesBreakUp(ArrayList currencyData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.merchCurrRateId,					");
		query.append("       a.groupId,							");
		query.append("       a.userId,							");
		query.append("       a.loginId,							");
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
		query.append("       a.merchTxnSpread,					");
		query.append("       a.isMerchSpreadApplicable,			");
		query.append("       a.merchServiceCharge,				");
		query.append("       a.isMerchSvcChargeApplicable,		");
		query.append("       a.serviceChargeflatPercFlag,		");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("       a.isActive,						");
		query.append("       a.merchantTxnFee, 					");
		query.append("       a.isMerchantFeeApplicable, 		");
		query.append("       a.merchFeeFlatPercFlag				");
		query.append(" FROM 									");
		query.append(" 		GroupMerchantChargesBreakUp a,		");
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
		query.append(" AND	a.userId			= ?				");
		query.append(" ORDER BY a.merchCurrRateId, a.recordStatus	");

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
		params.add(currencyData.get(7));
		paramTypes.add(0);

		try
		{
			Logger.log("getGroupDetails"+query + " \n params : " +params , "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO, (String)currencyData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)currencyData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)currencyData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupChargesBreakUpMaker(ArrayList grpChargesBreakUpInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)grpChargesBreakUpInfo.get(1));
		
		try
		{
			for(int x=1; x < grpChargesBreakUpInfo.size(); x = x+14)
			{
				if(((String)grpChargesBreakUpInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO GroupMerchantChargesBreakUp ");
					insQry.append("			 (merchCurrRateId, 				");
					insQry.append("		      groupId,						");
					insQry.append("			  userId, 						");
					insQry.append("			  loginId, 						");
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
					insQry.append("		      merchTxnSpread,				");
					insQry.append("		      isMerchSpreadApplicable,		");
					insQry.append("		      merchServiceCharge,			");
					insQry.append("		      isMerchSvcChargeApplicable,	");
					insQry.append("		      serviceChargeflatPercFlag,	");
					insQry.append("		      isActive,						");//isActive
					insQry.append("		      merchantTxnFee,				");
					insQry.append("		      isMerchantFeeApplicable,		");
					insQry.append("		      merchFeeFlatPercFlag,			");
					insQry.append("		      updatedBy,					");
					insQry.append("		      updatedUlId,					");
					insQry.append("		      updatedDate,					");
					insQry.append("		      authorizedBy,					");
					insQry.append("		      authorizedDate)				");
					insQry.append("	 (										");
					insQry.append("   SELECT								");
					insQry.append("			  merchCurrRateId, 				");
					insQry.append("		      groupId,						");
					insQry.append("			  userId, 						");
					insQry.append("			  loginId, 						");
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
					insQry.append("		      ?,							");//isActive
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("	  " + currentdatetime + ",	");
					insQry.append("		      authorizedBy,					");
					insQry.append("		      authorizedDate				");
					insQry.append("		FROM								");
					insQry.append("			  GroupMerchantChargesBreakUp	");
					insQry.append("		WHERE								");		
			        insQry.append("		merchCurrRateId				= ?	)	");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpChargesBreakUpInfo.get(x+3));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+4));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+10));
					paramTypes.add(0);
					
					params.add((String)grpChargesBreakUpInfo.get(x+11));
					paramTypes.add(0);
					
					params.add((String)grpChargesBreakUpInfo.get(x+12));
					paramTypes.add(0);
					
					params.add((String)grpChargesBreakUpInfo.get(x+13));
					paramTypes.add(0);
					
					//params.add((String)grpChargesBreakUpInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupCurrency : "+ insQry.toString() +  "  \n  params : "  + params , "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupMerchantChargesBreakUp SET		");
					updQry.append("		rangeFrom				= ? ,			");
					updQry.append("		rangeTo					= ? ,			");
					updQry.append("		merchTxnSpread			= ? ,			");
					updQry.append("		isMerchSpreadApplicable	= ? ,			");
					updQry.append("		merchServiceCharge	    = ? ,			");
					updQry.append("		isMerchSvcChargeApplicable	= ? ,		");
					updQry.append("		serviceChargeflatPercFlag	= ? ,		");
					updQry.append("		isActive					= ? ,		");//isActive
					updQry.append("		merchantTxnFee				= ? ,		");
					updQry.append("		isMerchantFeeApplicable		= ? ,		");
					updQry.append("		merchFeeFlatPercFlag		= ? ,		");
					updQry.append("		updatedBy				= ? ,			");
					updQry.append("		updatedUlId				= ? ,			");
					updQry.append("		updatedDate				= " + currentdatetime + "		");	
					updQry.append("	WHERE 										");
					updQry.append("		merchCurrRateId			= ?			    ");
					updQry.append("	AND	recordStatus			= 'U'		    ");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpChargesBreakUpInfo.get(x+3));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+4));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+10));
					paramTypes.add(0);
					
					params.add((String)grpChargesBreakUpInfo.get(x+11));
					paramTypes.add(0);
					
					params.add((String)grpChargesBreakUpInfo.get(x+12));
					paramTypes.add(0);
					
					params.add((String)grpChargesBreakUpInfo.get(x+13));
					paramTypes.add(0);
					
					//params.add((String)grpChargesBreakUpInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupCurrency : "+ updQry.toString() +  "  \n  params : "  + params , "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpChargesBreakUpInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCurrency", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)grpChargesBreakUpInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCurrency", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL, (String)grpChargesBreakUpInfo.get(1));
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
	
	public int modifyMerchantChargesBreakUpChecker(ArrayList grpChargesBreakUpInfo)
	{  
		ArrayList quries	                          = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              = null;
		ArrayList<Integer> paramTypes	              = null;
		StringBuffer updQry		                      = new StringBuffer();
		StringBuffer delQry		                      = new StringBuffer();
		int insertResult		                      = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)grpChargesBreakUpInfo.get(1));

		try
		{
			for(int x=1; x < grpChargesBreakUpInfo.size(); x = x+3)
			{
				//Logger.log("X : "+ x + " -     " + (String)grpChargesBreakUpInfo.get(x+1), "RGMerchantCurrencyRate.java", "MerchantCurrencyRate", null, Logger.INFO);

				if(((String)grpChargesBreakUpInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupMerchantChargesBreakUp 	");
					delQry.append("	WHERE 										");
					delQry.append("		merchCurrRateId				= ?			");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpChargesBreakUpInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "RGMerchantCurrencyRate.java", "MerchantCurrencyRate", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupMerchantChargesBreakUp 	");
					delQry.append("	WHERE 										");
					delQry.append("		merchCurrRateId		= (SELECT merchCurrRateId FROM GroupMerchantChargesBreakUp WHERE merchCurrRateId  =  ?  AND recordStatus  = 'U' ) 					");
					delQry.append("	AND	recordStatus		= 'A'				");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpChargesBreakUpInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "RGMerchantCurrencyRate.java", "MerchantCurrencyRate", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupMerchantChargesBreakUp SET	");
					updQry.append("		recordStatus		= 'A',			");
					//updQry.append("		updatedBy			= ? ,			");
					//updQry.append("		updatedDate			= " + currentdatetime + ",	");
					updQry.append("		authorizedBy		= ? ,			");
					updQry.append("		authorizedUlId		= ? ,			");
					updQry.append("		authorizedDate		= " + currentdatetime + "		");
					updQry.append("	WHERE 									");
					updQry.append("		merchCurrRateId				= ?		");
					updQry.append("	AND	recordStatus		= 'U'			");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					//params.add((String)grpChargesBreakUpInfo.get(0));
					//paramTypes.add(0);
					//params.add((String)grpChargesBreakUpInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpChargesBreakUpInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpChargesBreakUpInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyMerchantCurrencyRate", "RGMerchantCurrencyRate.java", "MerchantCurrencyRate", t, Logger.CRITICAL, (String)grpChargesBreakUpInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyMerchantCurrencyRate", "RGgMerchantCurrencyRate.java", "MerchantCurrencyRate", t, Logger.CRITICAL, (String)grpChargesBreakUpInfo.get(1));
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
