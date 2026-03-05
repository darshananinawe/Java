/*
 * @(#)GroupPurpose.java	04-May-2012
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

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			GroupPurpose

*  Class Description:	This class use to manage GroupPurpose details.

*  Methods List:         

	public int addGroupPurpose(ArrayList purposeData);
	
	public int checkPurposeExists(ArrayList purposeInfo);
	
	public ArrayList getPurpose(String groupId,String countrycode);
	
	public ArrayList getPurposeDetails(ArrayList purposeDtls);
	
	public int modifyGroupPurpose(ArrayList purposeData);
	
	public int addGroupSubPurpose(ArrayList subPurposeData);
	
	public int checkIfSubPurposeExists(ArrayList purposeInfo);
	
	public ArrayList getSubPurpose(String groupId,String countrycode,String purposeId);
	
	public ArrayList getSubPurposeDetails(ArrayList subPurposeDtls);
	
	public int modifyGroupSubPurpose(ArrayList subPurposeData);
	
	public ArrayList getPurpose(String groupId);
	
	public ArrayList getSubPurpose(String groupId,String purposeId);
	
	public ArrayList getDocCountryMapList(String groupId);
	
	public ArrayList getDocList(String groupId);
	
	public int checkIfDataExists(ArrayList purposeInfo);
	
	public int addGroupPurposeLimitDocDtls(ArrayList purposeInfo);
	
	public int addGroupPurposeLimitDtls(ArrayList purposeInfo);
	
	public ArrayList getPurposeRange(String groupId,String currencyCode,String purposeId,String subPurposeId);
	
	public String getMyDocList(String gplId,String groupId);
	
	public int deleteExisingDocList(String gplId,String groupId);
	
	public int modifyGroupPurposeLimit(ArrayList purposeData);
	
	public ArrayList getGroupPurposeLimitDetails(ArrayList purposeDtls);
	
	public int checkIfGroupPurposeDataExists(ArrayList purposeInfo);
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupPurpose.jsp

*  Version:				1.00, 04-May-2012

*  Author:				Shankar
*/	

public class GroupPurpose implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupPurpose(){

		repository = new SQLRepository();
	}
	
	
	public int addGroupPurpose(ArrayList purposeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)purposeData.get(0));
		
		try
		{
			int result = checkPurposeExists(purposeData);

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupPurpose (		");
				insQry.append("		groupId,					");
				insQry.append("		countryCode,				");
				insQry.append("		purposeCode,				");
				insQry.append("		purpose,					");
				insQry.append("		purposeDescription,			");
				insQry.append("		displayName,				");
				insQry.append("		isSubPurposeDefine,			");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ? , ? , ? , ? , ? ,?,'-7'," + currentdatetime +" )");

				params.add((String)purposeData.get(0));
				paramTypes.add(0);
				params.add((String)purposeData.get(1));
				paramTypes.add(0);
				params.add((String)purposeData.get(2));
				paramTypes.add(0);
				params.add((String)purposeData.get(3));
				paramTypes.add(0);
				params.add((String)purposeData.get(4));
				paramTypes.add(0);
				params.add((String)purposeData.get(5));
				paramTypes.add(0);
				params.add((String)purposeData.get(6));
				paramTypes.add(0);
				params.add((String)purposeData.get(7));
				paramTypes.add(0);

				try 
				{

					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)purposeData.get(0));

					Logger.log("addGroupPurpose : "+ insQry.toString() + "\n params :" + params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in inner addGroupPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeData.get(0));
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeData.get(0));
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
	
	public int checkPurposeExists(ArrayList purposeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT purposeCode , purpose FROM GroupPurpose WHERE groupId = ? AND countryCode =? AND purposeCode = ? OR purpose = ? ");

		params.add((String)purposeInfo.get(0));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(1));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(2));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(3));
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)purposeInfo.get(0));
		
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}

			Logger.log("checkPurposeExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPurposeExists", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeInfo.get(0));
			recordData = null;
		}
		finally
		{
			params 				= null;
			paramTypes 			= null;	
			recordData 			= null;
			selectRecordQry 	= null;
		}

		return result;
	}
	
	public ArrayList getPurpose(String groupId,String countrycode)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		purposeId,			");
		query.append("		purposeCode,		");
		query.append("		purpose				");
		query.append(" FROM						");
		query.append("		GroupPurpose	 	");
		query.append(" WHERE			 		");
		query.append("			groupId		= ? ");
		query.append(" AND		countryCode	= ? ");
		query.append(" ORDER BY					");
		query.append("		createdDate asc		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countrycode);
		paramTypes.add(0);		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getPurposeDetails(ArrayList purposeDtls)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		purposeCode,		");
		query.append("		purpose	,			");
		query.append("		purposeDescription,	");
		query.append("		displayName	,		");
		query.append("		isSubPurposeDefine, ");
		query.append("		isActive			");
		query.append(" FROM						");
		query.append("		GroupPurpose	 	");
		query.append(" WHERE			 		");
		query.append("			groupId		= ? ");
		query.append(" AND		countryCode	= ? ");
		query.append(" AND		purposeCode	= ? ");
		
		params.add((String)purposeDtls.get(0));
		paramTypes.add(0);
		params.add((String)purposeDtls.get(1));
		paramTypes.add(0);
		params.add((String)purposeDtls.get(2));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)purposeDtls.get(0));

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeDtls.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPurposeDetails", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeDtls.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int modifyGroupPurpose(ArrayList purposeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)purposeData.get(5));
		
		try
		{
				updQry.append(" UPDATE	GroupPurpose  SET				");
				updQry.append("		purpose					= ? ,		");
				updQry.append("		purposeDescription		= ? ,		");
				updQry.append("		displayName				= ? ,		");
				updQry.append("		isSubPurposeDefine		= ? ,		");
				updQry.append("		isActive				= ?	,		");
				updQry.append("		updatedBy				= '-7', 	");
				updQry.append("		updatedDate				= " + currentdatetime +"	");
				updQry.append(" WHERE	groupId				= ?			");
				updQry.append(" AND	countryCode				= ?			");
				updQry.append(" AND	purposeCode				= ?			");

				params.add((String)purposeData.get(0));
				paramTypes.add(0);
				params.add((String)purposeData.get(1));
				paramTypes.add(0);
				params.add((String)purposeData.get(2));
				paramTypes.add(0);
				params.add((String)purposeData.get(3));
				paramTypes.add(0);
				params.add((String)purposeData.get(4));
				paramTypes.add(0);
				params.add((String)purposeData.get(5));
				paramTypes.add(0);
				params.add((String)purposeData.get(6));
				paramTypes.add(0);
				params.add((String)purposeData.get(7));
				paramTypes.add(0);


				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)purposeData.get(5));	

				Logger.log("updqry : "+updQry.toString() + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeData.get(5));
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyRole", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeData.get(5));
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;	
			updQry      = null;
		}
		return updateResult;
	}
	
	public int addGroupSubPurpose(ArrayList subPurposeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)subPurposeData.get(0));
		
		try
		{
			int result = checkIfSubPurposeExists(subPurposeData);

			if (result != -9)
			{		
	
				insQry.append(" INSERT INTO GroupSubPurpose (	");
				insQry.append("		groupId,					");
				insQry.append("		countryCode,				");
				insQry.append("		purposeId,					");
				insQry.append("		purposeCode,				");
				insQry.append("		subPurposeCode,				");
				insQry.append("		subPurpose,					");
				insQry.append("		displayName,				");
				insQry.append("		subPurposeDescription,		");
				insQry.append("		schemeCode,					");
				insQry.append("		minTxnLimit,				");
				insQry.append("		maxTxnLimit,				");
				insQry.append("		dailyTxnLimit,				");
				insQry.append("		annualTxnLimit,				");
				insQry.append("		corridorFlag,				");
				insQry.append("		txnType,					");
				insQry.append("		senderType,					");
				insQry.append("		receiverType,				");
				insQry.append("		swift70Desc,				");
				insQry.append("		LRSFlag,					");
				insQry.append("		LRSFetersCode,				");
				insQry.append("		TCSFlag,					");
				insQry.append("		TCSAmount,					");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? ,?, ? , ? ,'-7'," + currentdatetime +" )");

				params.add((String)subPurposeData.get(0));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(1));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(2));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(3));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(4));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(5));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(6));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(7));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(8));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(9));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(10));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(11));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(12));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(13));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(14));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(15));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(16));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(17));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(18));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(19));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(20));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(21));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(22));
				paramTypes.add(0);

				try 
				{

					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)subPurposeData.get(0));

					Logger.log("addGroupSubPurpose : "+ insQry.toString() + "\n params :" + params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)subPurposeData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in inner addGroupSubPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)subPurposeData.get(0));
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupSubPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)subPurposeData.get(0));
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
	
	public int checkIfSubPurposeExists(ArrayList purposeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT subPurposeCode , subPurpose FROM GroupSubPurpose WHERE groupId = ? AND countryCode =? AND purposeId = ? AND subPurposeCode = ? OR subPurpose = ? ");

		params.add((String)purposeInfo.get(0));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(1));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(2));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(4));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(5));
		paramTypes.add(0);

		try
		{

			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)purposeInfo.get(0));
		
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}

			Logger.log("checkIfSubPurposeExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfSubPurposeExists", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeInfo.get(0));
			recordData = null;
		}
		finally
		{
			params 				= null;
			paramTypes 			= null;	
			recordData 			= null;
			selectRecordQry 	= null;
		}

		return result;
	}
	
	public ArrayList getSubPurpose(String groupId,String countrycode,String purposeId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		purposeId,			");
		query.append("		subPurposeCode,		");
		query.append("		subPurpose			");
		query.append(" FROM						");
		query.append("		GroupSubPurpose	 	");
		query.append(" WHERE			 		");
		query.append("			groupId		= ? ");
		query.append(" AND		countryCode	= ? ");
		query.append(" AND		purposeId	= ? ");
		query.append(" ORDER BY					");
		query.append("		createdDate asc		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countrycode);
		paramTypes.add(0);
		params.add(purposeId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSubPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	public ArrayList getSubPurposeTCS(String groupId,String purposeId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		purposeId,			");
		query.append("		subPurposeCode,		");
		query.append("		subPurpose			");
		query.append(" FROM						");
		query.append("		GroupSubPurpose	 	");
		query.append(" WHERE			 		");
		query.append("			groupId		= ? ");
 		query.append(" AND		subpurposeid	= ? ");
		query.append(" ORDER BY					");
		query.append("		createdDate asc		");
		
		params.add(groupId);
		paramTypes.add(0);		 
		params.add(purposeId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSubPurposeTCS", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getSubPurposeDetails(ArrayList subPurposeDtls)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		subPurposeCode,		");
		query.append("		subPurpose	,		");
		query.append("		displayName,		");
		query.append("		subPurposeDescription	,		");
		query.append("		schemeCode	,		");
		query.append("		minTxnLimit	,		");
		query.append("		maxTxnLimit	,		");
		query.append("		dailyTxnLimit	,	");
		query.append("		annualTxnLimit	,	");
		query.append("		corridorFlag	,	");
		query.append("		txnType	,			");
		query.append("		senderType	,		");
		query.append("		receiverType	,	");
		query.append("		isActive,			");
		query.append("		swift70Desc,		");
		query.append("		LRSFlag,			");
		query.append("		LRSFetersCode,		");
		query.append("		TCSFlag,			");
		query.append("		TCSAmount			");
		query.append(" FROM						");
		query.append("		GroupSubPurpose	 	");
		query.append(" WHERE			 		");
		query.append("			groupId		= ? ");
		query.append(" AND		countryCode	= ? ");
		query.append(" AND		purposeId	= ? ");
		query.append(" AND	subPurposeCode	= ? ");
		
		params.add((String)subPurposeDtls.get(0));
		paramTypes.add(0);
		params.add((String)subPurposeDtls.get(1));
		paramTypes.add(0);
		params.add((String)subPurposeDtls.get(2));
		paramTypes.add(0);
		params.add((String)subPurposeDtls.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)subPurposeDtls.get(0));

			Logger.log("query :"+query + "\n params :" + params+ "\n result :" + result, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)subPurposeDtls.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSubPurposeDetailsPurposeDetails", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)subPurposeDtls.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int modifyGroupSubPurpose(ArrayList subPurposeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)subPurposeData.get(18));

		try
		{
				updQry.append(" UPDATE	GroupSubPurpose  SET			");   
				updQry.append("		subPurpose	= ? ,					");  
				updQry.append("		subPurposeDescription	= ? ,		");  
				updQry.append("		displayName				= ? ,		");  
				updQry.append("		schemeCode				= ? ,	    ");  
				updQry.append("		minTxnLimit				= ?	,		");  
				updQry.append("		maxTxnLimit				= ?	,		");  
				updQry.append("		dailyTxnLimit			= ?	,		");  
				updQry.append("		annualTxnLimit			= ?	,		");  
				updQry.append("		corridorFlag			= ?	,		");  
				updQry.append("		txnType					= ?	,		");  
				updQry.append("		senderType				= ?	,		");  
				updQry.append("		receiverType			= ?	,		");  
				updQry.append("		isActive				= ?	,		"); 
				updQry.append("		swift70Desc				= ?	,		"); 
				updQry.append("		LRSFlag					= ?	,		"); 
				updQry.append("		LRSFetersCode			= ?	,		"); 
				updQry.append("		TCSFlag					= ?	,		"); 
				updQry.append("		TCSAmount				= ?	,		"); 
				updQry.append("		updatedBy				= '-7', ");    
				updQry.append("		updatedDate				= " + currentdatetime +"	");  
				updQry.append(" WHERE	groupId				= ?			");  
				updQry.append(" AND	countryCode				= ?			");  
				updQry.append(" AND	subPurposeCode			= ?			");      
                                                                                 
				params.add((String)subPurposeData.get(0));          
				paramTypes.add(0);                                  
				params.add((String)subPurposeData.get(1));          
				paramTypes.add(0);                                  
				params.add((String)subPurposeData.get(2));          
				paramTypes.add(0);                                  
				params.add((String)subPurposeData.get(3));          
				paramTypes.add(0);                                  
				params.add((String)subPurposeData.get(4));          
				paramTypes.add(0);                                  
				params.add((String)subPurposeData.get(5));          
				paramTypes.add(0);                                  
				params.add((String)subPurposeData.get(6));          
				paramTypes.add(0);                                  
				params.add((String)subPurposeData.get(7));          
				paramTypes.add(0);                                  
				params.add((String)subPurposeData.get(8));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(9));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(10));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(11));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(12));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(13));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(14));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(15));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(16));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(17));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(18));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(19));
				paramTypes.add(0);
				params.add((String)subPurposeData.get(20));
				paramTypes.add(0);

				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)subPurposeData.get(18));	

				Logger.log("updqry : "+updQry.toString() + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,(String)subPurposeData.get(18));
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupSubPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL,(String)subPurposeData.get(18));
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;	
			updQry      = null;
		}
		return updateResult;
	}
	
	public ArrayList getPurpose(String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		purposeId,			");
		query.append("		purposeCode,		");
		query.append("		purpose				");
		query.append(" FROM						");
		query.append("		GroupPurpose	 	");
		query.append(" WHERE			 		");
		query.append("			groupId		= ? ");
		query.append(" ORDER BY					");
		query.append("		createdDate asc		");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDocList", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getPurposeFromPurposeId(String groupId,String purposeId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		purposeId,			");
		query.append("		purposeCode,		");
		query.append("		purpose				");
		query.append(" FROM						");
		query.append("		GroupPurpose	 	");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	purposeId	= ? 	");
		query.append("	AND	isActive	= 'Y' 	");
		
		params.add(groupId);
		paramTypes.add(0);
		
		params.add(purposeId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDocList", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getSubPurpose(ArrayList recvData)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		if("ALN".equals((String)recvData.get(0))) {
			query.append(" SELECT	DISTINCT					");
			query.append("		a.subPurposeId,					");
			query.append("		a.subPurposeCode,				");
			query.append("		a.subPurpose,					");
			query.append("		a.displayName,					");
			query.append("		a.purposeId,					");
			query.append("		'',								");
			query.append("		b.isSubPurposeDefine,			");
			query.append("		''								");
			query.append(" FROM									");
			query.append("		GroupSubPurpose	 a, 			");
			query.append("		GroupPurpose b 					");
			query.append(" WHERE			 					");
			query.append("			a.purposeId = b.purposeId 	");
			query.append(" AND		a.isActive ='Y' 			");
			query.append(" AND		b.isSubPurposeDefine ='Y'	");
			query.append(" AND		a.groupId = ?				");
			query.append(" AND		a.purposeId = ? 			");		
		
			if(!"".equals((String)recvData.get(6)))
			{
				query.append(" AND		a.subPurpose like ?		");
			}
		
			query.append(" ORDER BY								");
			query.append("		a.subPurpose 					");

			params.add((String)recvData.get(0));
			paramTypes.add(0);
			params.add((String)recvData.get(2));
			paramTypes.add(0);		
		
			if(!"".equals((String)recvData.get(6)))
			{	
				params.add(((String)recvData.get(6)).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
		
		}else {
			
			query.append(" SELECT	DISTINCT					");
			query.append("		a.subPurposeId,					");
			query.append("		a.subPurposeCode,				");
			query.append("		a.subPurpose,					");
			query.append("		a.displayName,					");
			query.append("		a.purposeId,					");
			query.append("		c.isDeclarationReq,				");
			query.append("		b.isSubPurposeDefine,			");
			query.append("		c.declPageName					");
			query.append(" FROM									");
			query.append("		GroupSubPurpose	 a, 			");
			query.append("		GroupPurpose b, 				");
			query.append("		GroupUserPurposeMap c 			");
			
			if(!"".equals((String)recvData.get(5)))
			{
				query.append("		,AccTypeConstCodeMap d 		");
			}
			query.append(" WHERE			 					");
			query.append("			a.purposeId = b.purposeId 	");
			query.append(" AND		a.purposeId = c.purposeId	");
			query.append(" AND a.subpurposeid = c.subpurposeid	");
			
			if(!"".equals((String)recvData.get(5)))
			{	
				query.append(" AND		c.accTypeId = d.accTypeId	");
			}
			query.append(" AND		a.isActive ='Y' 			");
			query.append(" AND		b.isSubPurposeDefine ='Y'	");
			query.append(" AND		a.groupId = ?				");
			query.append(" AND		a.purposeId = ? 			");
			query.append(" AND		c.accType = ?				");
			query.append(" AND		c.beneType= ?				");
			
			if(!"".equals((String)recvData.get(5)))
			{
				query.append(" AND		d.constcode = ?				");
			}
			
			if(!"".equals((String)recvData.get(6)))
			{
				query.append(" AND		a.subPurpose like ?			");
			}
			
			query.append(" ORDER BY								");
			query.append("		a.subPurpose 					");

			params.add((String)recvData.get(0));
			paramTypes.add(0);
			params.add((String)recvData.get(2));
			paramTypes.add(0);
			params.add((String)recvData.get(3));
			paramTypes.add(0);
			params.add((String)recvData.get(4));
			paramTypes.add(0);
			
			if(!"".equals((String)recvData.get(5)))
			{
				params.add((String)recvData.get(5));
				paramTypes.add(0);
			}
			
			if(!"".equals((String)recvData.get(6)))
			{	
				params.add(((String)recvData.get(6)).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));

			Logger.log("getSubPurpose query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSubPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL,(String)recvData.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getDocCountryMapList(String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT						");
		query.append("		docId,					");
		query.append("		documentDisplayName		");
		query.append(" FROM							");
		query.append("		GroupPurposeLimit		");
		query.append("WHERE							");
		query.append("		groupId 	= ?			");
		query.append("AND	isActive 	= 'Y'		");
		query.append(" ORDER BY						");
		query.append("		documentDisplayName		");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query +"\n params :"+params+"\n result :"+result.size(), "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDocList", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getDocList(String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT					");
		query.append("		docId,				");
		query.append("		docType,			");
		query.append("		docName				");
		query.append(" FROM						");
		query.append("		DocumentMaster	 	");
		query.append(" WHERE					");
		query.append("  	isActive 	= 'Y'	");
		query.append(" ORDER BY					");
		query.append("		docName				");

		try
		{
			result = repository.getRepositoryItems(query, groupId);

			Logger.log("query :"+query, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDocList", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addGroupPurposeLimitDtls(ArrayList purposeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)purposeInfo.get(0));
		
		try
		{
				insQry.append(" INSERT INTO GroupPurposeLimit (	");
				insQry.append("		groupId,					");
				insQry.append("		purposeId,					");
				insQry.append("		subPurposeId,				");
				insQry.append("		currencyCode,				");
				insQry.append("		rangeFrom,					");
				insQry.append("		rangeTo,					");
				insQry.append("		isSourceOfFundRequired,		");
				insQry.append("		isDocRequired,				");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ? , ? , ? , ? , ? , ?,?,?," + currentdatetime +") ");
				
				params.add((String)purposeInfo.get(0));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(1));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(2));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(3));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(4));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(5));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(6));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(7));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(8));
				paramTypes.add(0);
				params.add((String)purposeInfo.get(9));
				paramTypes.add(0);
			
				try 
				{

					//insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)purposeInfo.get(0));
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)purposeInfo.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)purposeInfo.get(0),new String [] { "GPLID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)purposeInfo.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)purposeInfo.get(0),new String [] { "gplid" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)purposeInfo.get(0));
					
					Logger.log("addGroupPurposeLimitDtls : "+ insQry.toString() + "\n params :" + params + "\n insertResult :" + insertResult, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,(String)purposeInfo.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in inner addGroupPurposeLimitDtls", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeInfo.get(0));
					insertResult = -1;
				}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupPurposeLimitDtls", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeInfo.get(0));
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
	
	public int addGroupPurposeLimitDocDtls(ArrayList purposeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)purposeInfo.get(0));
		
		try
		{
					insQry.append(" INSERT INTO GroupPurposeLimitDoc (	");
					insQry.append("		gplId,							");
					insQry.append("		docId,							");
					insQry.append("		isMandatory,					");
					insQry.append("		isActive,						");
					insQry.append("		createdBy,						");
					insQry.append("		createdDate ) VALUES (			");
					insQry.append("		?, ?, 'Y' , 'Y' ,?," + currentdatetime +")	");

					params.add((String)purposeInfo.get(1));
					paramTypes.add(0);
					params.add((String)purposeInfo.get(2));
					paramTypes.add(0);
					params.add((String)purposeInfo.get(3));
					paramTypes.add(0);

				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)purposeInfo.get(0));
					Logger.log("addGroupPurposeLimitDocDtls : "+ insQry.toString() + "\n params :" + params + "\n insertResult :" + insertResult, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeInfo.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in inner addGroupPurposeLimitDocDtls", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeInfo.get(0));
					insertResult = -1;
				}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupPurposeLimitDocDtls", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeInfo.get(0));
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
	
	public int checkIfDataExists(ArrayList purposeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;
 
		StringBuffer selectRecordQry = new StringBuffer("SELECT purposeId FROM groupPurposeLimit WHERE groupId = ? AND purposeId =? AND subpurposeId = ? AND currencyCode = ? AND (? between rangeFrom and rangeTo  or ? between rangeFrom and rangeTo) ");

		params.add((String)purposeInfo.get(0));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(1));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(2));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(3));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(4));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(5));
		paramTypes.add(0);

		try
		{

			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)purposeInfo.get(0));

			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}

			Logger.log("checkIfDataExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfDataExists", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeInfo.get(0));
			recordData = null;
		}
		finally
		{
			params 				= null;
			paramTypes 			= null;	
			recordData 			= null;
			selectRecordQry 	= null;
		}

		return result;
	}
	
	public ArrayList getPurposeRange(String groupId,String currencyCode,String purposeId,String subPurposeId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT						");
		query.append("		rangeFrom,				");
		query.append("		rangeTo					");
		query.append(" FROM							");
		query.append("		GroupPurposeLimit	 	");
		query.append(" WHERE			 			");
		query.append("			groupId		 = ? 	");
		query.append(" AND		currencyCode = ? 	");
		query.append(" AND		purposeId    = ? 	");
		query.append(" AND		subPurposeId = ? 	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(purposeId);
		paramTypes.add(0);
		params.add(subPurposeId);
		paramTypes.add(0);
	

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPurposeDetails", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public String getMyDocList(String gplId,String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		String myDocList = "";
		
		query.append(" SELECT					");
		query.append("		docId				");
		query.append(" FROM						");
		query.append("		GroupPurposeLimitDoc	");
		query.append(" WHERE			 			");
		query.append("		gplId		 = ? 	");
		
		
		params.add(gplId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query + "\n params :" +params+ " result : "+result.size(), "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, groupId);
			if(result != null && result.size() > 0)
			{
				for(int i = 0; i < result.size(); i++)
				{
					String [] temp	= (String [])result.get(i);
					myDocList =myDocList + temp[0] + "~";
				}
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMyDocList", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return myDocList;
	}
	
	public int deleteExisingDocList(String gplId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" delete from GroupPurposeLimitDoc  where gplId = ?	"); 
			
			params.add(gplId);                            
			paramTypes.add(0);  	
				
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	

			Logger.log("updqry : "+updQry.toString() + "\n params :" +params + "\n updateResult :" +updateResult, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, groupId);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;	
			updQry      = null;
		}
		
		return updateResult;
	}
	
	public int modifyGroupPurposeLimit(ArrayList purposeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)purposeData.get(6));
		
		try
		{
			int result = checkIfDataExists(purposeData);

			if (result != -9)
			{
				updQry.append(" UPDATE	GroupPurposeLimit  SET			"); 
				updQry.append("		rangeFrom	= ?	,					"); 
				updQry.append("		rangeTo	= ?	,						"); 
				updQry.append("		isSourceOfFundRequired	= ?	,		");        
				updQry.append("		isDocRequired			= ?	,		");        
				updQry.append("		isActive				= ?	,		");        
				updQry.append("		updatedBy				= ? , 		");        
				updQry.append("		updatedDate				= " + currentdatetime +"	");        
				updQry.append(" WHERE	gplId				= ?			");        
					
                
				params.add((String)purposeData.get(0));                            
				paramTypes.add(0);                                                 
				params.add((String)purposeData.get(1));
				paramTypes.add(0);	
				params.add((String)purposeData.get(2));
				paramTypes.add(0);
				params.add((String)purposeData.get(3));
				paramTypes.add(0);
				params.add((String)purposeData.get(4));
				paramTypes.add(0);
				params.add((String)purposeData.get(5));
				paramTypes.add(0);
				params.add((String)purposeData.get(10));
				paramTypes.add(0);
				
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)purposeData.get(6));	

				Logger.log("updqry : "+updQry.toString() + "\n params :" +params + "\n updateResult :" +updateResult, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeData.get(6));
			
			}
			else
			{
				updateResult = result;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeData.get(6));
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;	
			updQry      = null;
		}
		return updateResult;
	}
	
	public int checkIfGroupPurposeDataExists(ArrayList purposeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;
 
		StringBuffer selectRecordQry = new StringBuffer("SELECT purposeId FROM groupPurposeLimit WHERE groupId = ? AND purposeId =? AND subpurposeId = ? AND currencyCode = ? AND (? between rangeFrom and rangeTo  OR ? between rangeFrom and rangeTo)  AND gplId <> ?");

		params.add((String)purposeInfo.get(6));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(8));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(9));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(7));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(0));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(1));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(10));
		paramTypes.add(0);

		try
		{

			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)purposeInfo.get(6));

			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}

			Logger.log("checkIfGroupPurposeDataExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeInfo.get(6));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfGroupPurposeDataExists", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeInfo.get(6));
			recordData = null;
		}
		finally
		{
			params 				= null;
			paramTypes 			= null;	
			recordData 			= null;
			selectRecordQry 	= null;
		}

		return result;
	}
	
	public ArrayList getGroupPurposeLimitDetails(ArrayList purposeDtls)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT						");
		query.append("		rangeFrom,				");
		query.append("		rangeTo	,				");
		query.append("		isSourceOfFundRequired ,");
		query.append("		isDocRequired	,		");
		query.append("		isActive,				");
		query.append("		gplId					");
		query.append(" FROM							");
		query.append("		GroupPurposeLimit	 	");
		query.append(" WHERE			 			");
		query.append("			groupId		 = ? 	");
		query.append(" AND		currencyCode = ? 	");
		query.append(" AND		purposeId    = ? 	");
		query.append(" AND		subPurposeId = ? 	");
		query.append(" AND		rangeFrom	 = ? 	");
		query.append(" AND		rangeTo		 = ? 	");

		params.add((String)purposeDtls.get(0));
		paramTypes.add(0);
		params.add((String)purposeDtls.get(1));
		paramTypes.add(0);
		params.add((String)purposeDtls.get(2));
		paramTypes.add(0);
		params.add((String)purposeDtls.get(3));
		paramTypes.add(0);
		params.add((String)purposeDtls.get(4));
		paramTypes.add(0);
		params.add((String)purposeDtls.get(5));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)purposeDtls.get(0));

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)purposeDtls.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupPurposeLimitDetails", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)purposeDtls.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	

	public ArrayList getGroupPurpose(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		Boolean recvTypeFlag = true;
		
		if(("AU".equals((String)recvData.get(0) == null ? "" : (String)recvData.get(0)) || "OEQ".equals((String)recvData.get(0) == null ? "" : (String)recvData.get(0))) && "".equals((String)recvData.get(3) == null ? "" : (String)recvData.get(3)))
			recvTypeFlag = false;

		query.append(" SELECT	DISTINCT				");
		query.append("		a.purposeId,				");
		query.append("		a.purposeCode	,			");
		query.append("		a.purpose ,					");
		query.append("		a.displayName	,			");
		query.append("		a.isSubPurposeDefine		");
		//query.append("		b.isDeclarationReq	,		");
		//query.append("		b.declPageName				");
		
		if("AU".equals((String)recvData.get(0) == null ? "" : (String)recvData.get(0)) || "OEQ".equals((String)recvData.get(0) == null ? "" : (String)recvData.get(0)))
			query.append("		,b.declarationContent	"); //5
		
		query.append(" FROM								");
		query.append("		GroupPurpose a	, 			");
		query.append("		GroupUserPurposeMap b		");
		
		if(!"".equals((String)recvData.get(4)))
		{
			query.append("		,AccTypeConstCodeMap c		");
		}
		
		query.append(" WHERE			 				");
		query.append(" 	 a.purposeId = b.purposeId		");
		
		if(!"".equals((String)recvData.get(4)))
		{
			query.append(" AND b.accTypeId = c.accTypeId	");
		}
		
		query.append(" AND a.isActive ='Y'				");
		query.append(" AND a.groupId = ?				");
		query.append(" AND a.countryCode = ?			");
		query.append(" AND b.accType = ?				");
		
		if(recvTypeFlag)
			query.append(" AND b.beneType= ?				");
		
		if(!"".equals((String)recvData.get(4)))
		{
			query.append(" AND c.constcode = ?				");
		}
		
		if(!"".equals((String)recvData.get(5)))
		{
			query.append(" AND a.purpose like ?				");
		}
		
		query.append(" ORDER BY a.purpose 				");
		
		params.add((String)recvData.get(0));
		paramTypes.add(0);
		params.add((String)recvData.get(1));
		paramTypes.add(0);
		params.add((String)recvData.get(2));
		paramTypes.add(0);
		
		if(recvTypeFlag)
		{
			params.add((String)recvData.get(3));
			paramTypes.add(0);
		}
		
		if(!"".equals((String)recvData.get(4)))
		{
			params.add((String)recvData.get(4));
			paramTypes.add(0);
		}
		
		if(!"".equals((String)recvData.get(5)))
		{
			params.add(((String)recvData.get(5)).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			Logger.log("query: "+query+"\n params:"+params , "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)recvData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPurpose", "transaction.jsp", "transaction", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
	
		return result;
	}
	
	public ArrayList getGroupPurposeDataFromPurposeId(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		query.append(" SELECT	DISTINCT				");
		query.append("		b.purposeId,				");
		query.append("		b.subPurposeId	,			");
		query.append("		b.isDeclarationReq	,		");
		query.append("		b.declPageName				");
		query.append(" FROM								");
		query.append("		GroupUserPurposeMap b		");
		query.append(" WHERE			 				");
		query.append("  	b.groupId = ?				");
		query.append(" AND b.purposeId = ?				");
		query.append(" AND b.accType = ?				");
		query.append(" AND b.beneType= ?				");
		
		params.add((String)recvData.get(0));
		paramTypes.add(0);
		params.add((String)recvData.get(1));
		paramTypes.add(0);
		params.add((String)recvData.get(2));
		paramTypes.add(0);
		params.add((String)recvData.get(3));
		paramTypes.add(0);
		
		try
		{
			Logger.log("query: "+query+"\n params:"+params , "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)recvData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupPurposeDataFromPurposeId", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
	
		return result;
	}
	
	public ArrayList getGroupPurposeList(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		if("ALN".equals((String)recvData.get(0))) {
			
			query.append(" SELECT	DISTINCT				");
			query.append("		a.purposeId,				");
			query.append("		a.purposeCode,				");
			query.append("		a.purpose,					");
			query.append("		a.displayName,				");
			query.append("		a.isSubPurposeDefine,		");
			query.append("		'N' as isDeclarationReq	,	");
			query.append("		'NA' declPageName, 			");
			query.append("		a.isDefault, 				");
			query.append("		a.purpose1 					");
			query.append(" FROM								");
			query.append("		GroupPurpose a,				");
			query.append("		GroupPurposeUserType b		");
			query.append(" WHERE			 				");
			query.append(" a.isActive ='Y'					");
			query.append(" AND a.groupId = ?				");
			query.append(" AND a.purposeId = b.purposeId	");
			query.append(" AND a.countryCode = ?			");
		
			if(!"".equals((String)recvData.get(5)))
			{
				query.append(" AND a.purpose like ?				");
			}
			query.append(" AND b.userType = ?			");
			query.append(" ORDER BY a.purpose 				");
			
			params.add((String)recvData.get(0));
			paramTypes.add(0);
			params.add((String)recvData.get(1));
			paramTypes.add(0);
			
			if(!"".equals((String)recvData.get(5)))
			{
				params.add(((String)recvData.get(5)).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			params.add((String)recvData.get(6));
			paramTypes.add(0);
			
		}
		else{
			query.append(" SELECT	DISTINCT				");
			query.append("		a.purposeId,				");
			query.append("		a.purposeCode,				");
			query.append("		a.purpose,					");
			query.append("		a.displayName,				");
			query.append("		a.isSubPurposeDefine,		");
			query.append("		'N' as isDeclarationReq	,	");
			query.append("		'NA' declPageName, 			");
			query.append("		a.isDefault, 				");
			query.append("		a.purpose1 					");
			query.append(" FROM								");
			query.append("		GroupPurpose a				");
			query.append(" WHERE			 				");
			query.append(" a.isActive ='Y'					");
			query.append(" AND a.groupId = ?				");
			query.append(" AND a.countryCode = ?			");
		
			if(!"".equals((String)recvData.get(5)))
			{
				query.append(" AND a.purpose like ?				");
			}
			
			query.append(" ORDER BY a.purpose 				");
			
			params.add((String)recvData.get(0));
			paramTypes.add(0);
			params.add((String)recvData.get(1));
			paramTypes.add(0);
			
			if(!"".equals((String)recvData.get(5)))
			{
				params.add(((String)recvData.get(5)).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
		}
		try
		{
			Logger.log("query: "+query+"\n params:"+params , "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)recvData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupPurposeList", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
	
		return result;
	}
	
	public ArrayList getGroupRegulatoryPurpose(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

	     query.append(" SELECT	DISTINCT			");
		 query.append("		rbiPurId,				");
		 query.append("		rbiPurposeCode,			");
		 query.append("		rbiPurpose,				");
		 query.append("		rbiPurposeDesc			");
		 query.append("	FROM						");
		 query.append("		rbiPurposeMaster		");
		 query.append("	WHERE						");
		 query.append("	isActive='Y'				");
		
		try
		{
			Logger.log("query: "+query+"\n params:"+params , "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)recvData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupPurposeList", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
	
		return result;
	}
	
	public ArrayList getRBIPurposeFromPurposeId(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		query.append(" SELECT							");
		query.append("		rbiPurId,					");
		query.append("		rbiPurposeCode				");
		query.append(" FROM								");
		query.append("		GroupUserPurposeMap 		");
		query.append(" WHERE			 				");
		query.append("  	groupId 	= ?				");
		query.append(" AND purposeId 	= ?				");
		query.append(" AND accType 		= ?				");
		query.append(" AND beneType		= ?				");
		query.append(" order by createdDate desc		");
		
		params.add((String)recvData.get(0));
		paramTypes.add(0);
		params.add((String)recvData.get(1));
		paramTypes.add(0);
		params.add((String)recvData.get(2));
		paramTypes.add(0);
		params.add((String)recvData.get(3));
		paramTypes.add(0);
		
		try
		{
			Logger.log("query: "+query+"\n params:"+params , "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)recvData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRBIPurposeFromPurposeId", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
	
		return result;
	}
	
	public ArrayList getPurposeListForGroup(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	


		query.append(" SELECT	DISTINCT				");
		query.append("		a.purposeId,				");
		query.append("		a.purposeCode,				");
		query.append("		a.purpose,					");
		query.append("		a.displayName,				");
		query.append("		a.isSubPurposeDefine,		");
		query.append("		'N' as isDeclarationReq	,	");
		query.append("		'NA' declPageName, 			");
		query.append("		a.isDefault 				");
		query.append(" FROM								");
		query.append("		GroupPurpose a				");
		query.append(" WHERE			 				");
		query.append(" a.isActive ='Y'					");
		query.append(" AND a.groupId = ?				");
		if (!"".equals((String) recvData.get(1))) {
			query.append(" AND a.purpose like ?			");
		}
		query.append(" ORDER BY a.purpose 				");
		
		params.add((String)recvData.get(0));
		paramTypes.add(0);
		if (!"".equals((String) recvData.get(1))) {
			params.add(((String) recvData.get(1)).toUpperCase().replace("_", "[_]") + "%");
			paramTypes.add(0);
		}
		
		try {
			Logger.log("query: " + query + "\n params:" + params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String) recvData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes, (String) recvData.get(0));
		} catch (Throwable t) {
			Logger.log("Error in getGroupPurposeList", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String) recvData.get(0));
		}
	
		return result;
	}
	
	public ArrayList getExtPurpose(String groupId,String countryCode,String purpose)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT purposeCode FROM GroupPurpose WHERE groupId = ? AND countryCode = ? AND purpose = ? AND	isActive	= 'Y' ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(purpose);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("query :"+query + "\n params :" +params, "GroupPurpose.java", "GroupPurpose", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExtPurpose", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	//sender Receiver specific purpose
	public ArrayList getGroupPurposeSenderReceiverSpecific(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

			query.append(" SELECT	DISTINCT				");
			query.append("		a.purposeId,				");
			query.append("		a.purposeCode,				");
			query.append("		a.purpose,					");
			query.append("		a.displayName,				");
			query.append("		a.isSubPurposeDefine,		");
			query.append("		'N' as isDeclarationReq	,	");
			query.append("		'NA' declPageName, 			");
			query.append("		a.isDefault, 				");
			query.append("		a.purpose1 					");
			query.append(" FROM								");
			query.append("		GroupPurpose a				");
			query.append(" WHERE			 				");
			query.append(" a.isActive ='Y'					");
			query.append(" AND a.groupId = ?				");
			query.append(" AND a.countryCode = ?			");
			query.append(" AND a.purpose1 	=  ?   			");//column name 
			query.append(" ORDER BY a.purpose 				");
			
			params.add((String)recvData.get(0));
			paramTypes.add(0);
			params.add((String)recvData.get(1));
			paramTypes.add(0);
			params.add((String)recvData.get(2));
			paramTypes.add(0);
		
		try
		{
			Logger.log("query: "+query+"\n params:"+params , "GroupPurpose.java", "GroupPurpose", null, Logger.INFO, (String)recvData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupPurposeSenderReceiverSpecific", "GroupPurpose.java", "GroupPurpose", t, Logger.CRITICAL, (String)recvData.get(0));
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