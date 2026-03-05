/*
 * @(#)GroupCountryCurrency.java	23-April-2012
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
import java.util.HashSet;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			GroupCountryCurrency

*  Class Description:	This class use to manage GroupCountryCurrency details.

*  Methods List:         
  
   public int mapGroupCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode);
	
	public ArrayList getGroupCountryCurrency(String groupId);
	
	public int modifyGroupCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public int mapGroupRecvCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupRecvCountryCurrencyExists(String groupId, String countryCode, String currencyCode);
	
	public ArrayList getGroupRecvCountryCurrency(String groupId);
	
	public int modifyGroupRecvCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public int mapGroupReceivingCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupReceivingCountryCurrencyExists(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode,String recvCurrencyCode);
	
	public int modifyGroupCountryCurrencyReceivingCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId);

	public ArrayList getActiveGroupRecvCountryCurrency(String groupId);
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupCountryCurrencyAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Shankar
*/

public class GroupCountryCurrency implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupCountryCurrency(){

		repository = new SQLRepository();
	}
	
	public int mapGroupCountryCurrency(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCntCurData.get(1));
		
		try
		{
			int result = checkGroupCountryCurrencyExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupCountryCurrency(		");
				insQry.append("		groupId,							");
				insQry.append("		countryCode,						");	
				insQry.append("		currencyCode,						");	
				insQry.append("		displayOrder,						");	
				insQry.append("		isActive,							");
				insQry.append("		createdBy,							");
				insQry.append("		createdUlId,						");
				insQry.append("		createdDate,						");
				insQry.append("		updatedBy,							");
				insQry.append("		updatedUlId,						");
				insQry.append("		updatedDate)						");
				insQry.append("		VALUES (?, ?, ?, ?, 'Y' ,?, ?, " + currentdatetime + ",?, ?, " + currentdatetime + ")	");

				params.add((String)grpCntCurData.get(1));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(2));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(3));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(4));
				paramTypes.add(0);
				//params.add((String)grpCntCurData.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
	
				try 
				{
					//Logger.log("mapGroupCountryCurrency : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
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
			Logger.log("Error in addGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
			insertResult = -1;
		}
		finally{
			insQry     = null;
			params     =null;
			paramTypes =null;
		}

		return insertResult;
	}
	
	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM GroupCountryCurrency WHERE upper(groupId) = upper( ? ) and  upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkGroupCountryCurrencyExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupCountryCurrencyExists", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.isoCountrycode					");
		
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.groupId = ?						");
		query.append(" ORDER BY c.countryCode 					");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getActiveGroupCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.timeZone,							");
		query.append("		c.isoCountrycode					");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" ORDER BY c.displayOrder 					");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getActiveCountryWiseGroupCountryCurrency(String groupId,String sendCountry)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.timeZone,							");
		query.append("		c.isoCountrycode,					");
		query.append("		c.timeZone_tz						");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND	a.countryCode = ?					");
		query.append(" ORDER BY a.displayOrder 					");

		params.add(groupId);
		paramTypes.add(0);
		
		params.add(sendCountry);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	
	public ArrayList getActiveGroupCountryCurrencyForProgramCode(String groupId,String programCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT DISTINCT							");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.displayOrder						");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d,							");
		query.append(" 		GrpCntCurSendModeProgram	e,		");
		query.append(" 		SendMode f,							");
		query.append(" 		Program g							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND 	e.countryCode   = c.countryCode		");
		query.append(" AND	e.currencyCode  = d.currencyCode	");
		query.append(" AND	e.sendModeCode  = f.sendModeCode	");
		query.append(" AND	e.programCode   = g.programCode		");
		query.append(" AND	e.isActive = 'Y'					");
		query.append(" AND	e.programCode IN ('" + programCode + "')		");
		query.append(" AND	e.groupId = ?						");
		query.append(" ORDER BY c.displayOrder 					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupCountryCurrencyForProgramCode", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupCountryCurrency(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                          =  new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       =  new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  =  new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              =  null;
		ArrayList<Integer> paramTypes	              =  null;
		StringBuffer updQry		                      =  new StringBuffer();
		int insertResult		                      =  -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupCountryCurrency SET		");
				updQry.append("		isActive		= ? ,				");
				updQry.append("		updatedBy		= ? ,				");
				updQry.append("		updatedUlId		= ? ,				");
				updQry.append("		updatedDate		= " + currentdatetime + "			");	
				updQry.append("	WHERE 									");
				updQry.append("		groupId			= ?					");
				updQry.append("	AND	countryCode		= ?					");
				updQry.append("	AND	currencyCode	= ?					");
			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpCtryCurrencyInfo.get(x+3));
				paramTypes.add(0);
				//params.add((String)grpCtryCurrencyInfo.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupCountryCurrency : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry          = null;
			quries	        = null;
			params          = null;
			paramTypes      = null;
			paramsList      = null;
			paramTypesList  = null;
		}

		return insertResult;
	} 
	
	public int mapGroupRecvCountryCurrency(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCntCurData.get(1));

		try
		{
			int result = checkGroupRecvCountryCurrencyExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupRecvCountryCurrency(		");
				insQry.append("		groupId,								");
				insQry.append("		countryCode,							");	
				insQry.append("		currencyCode,							");	
				insQry.append("		isActive,								");
				insQry.append("		CREATEDBY,								");
				insQry.append("		createdUlId,							");
				insQry.append("		CREATEDDATE,							");
				insQry.append("		updatedBy,								");
				insQry.append("		updatedUlId,							");
				insQry.append("		updatedDate)							");
				insQry.append("		VALUES (?, ?, ?, 'Y',?, ?," + currentdatetime + ",?, ?," + currentdatetime + ")		");

				params.add((String)grpCntCurData.get(1));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(2));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(3));
				paramTypes.add(0);
				//params.add((String)grpCntCurData.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
	
				try 
				{
					//Logger.log("mapGroupRecvCountryCurrency : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupRecvCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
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
			Logger.log("Error in addGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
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
	
	public int checkGroupRecvCountryCurrencyExists(String groupId, String countryCode, String currencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM GroupRecvCountryCurrency WHERE upper(groupId) = upper( ? ) and  upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkGroupRecvCountryCurrencyExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupRecvCountryCurrencyExists", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getGroupRecvCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupRecvCountryCurrency a, 		");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND	a.isActive= 'Y'						");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRecvCountryCurrencyList", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupRecvCountryCurrency(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupRecvCountryCurrency SET	");
				updQry.append("		isActive		= ? ,				");
				updQry.append("		updatedBy		= ? ,				");
				updQry.append("		updatedUlId		= ? ,				");
				updQry.append("		updatedDate		= " + currentdatetime + "			");	
				updQry.append("	WHERE 									");
				updQry.append("		groupId			= ?					");
				updQry.append("	AND	countryCode		= ?					");
				updQry.append("	AND	currencyCode	= ?					");
			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpCtryCurrencyInfo.get(x+3));
				paramTypes.add(0);
				//params.add((String)grpCtryCurrencyInfo.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);

				params.add((String)grpCtryCurrencyInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupRecvCountryCurrency : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupRecvCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupRecvCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	
	public int mapGroupReceivingCountryCurrency(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCntCurData.get(1));

		try
		{
			int result = checkGroupReceivingCountryCurrencyExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3), (String)grpCntCurData.get(4),(String)grpCntCurData.get(5));
	
			if (result != -9)
			{
				insQry.append(" INSERT INTO GrpCntCurRecvCntCur(							");
				insQry.append("		groupId,												");
				insQry.append("		sendCountryCode,										");	
				insQry.append("		sendCurrencyCode,										");	
				insQry.append("		recvCountryCode,										");	
				insQry.append("		recvCurrencyCode,										");	
				insQry.append("		isActive,												");
				insQry.append("		updatedBy,												");
				insQry.append("		updatedUlId,											");
				insQry.append("		updatedDate)											");
				insQry.append("		VALUES (?, ?, ?, ?, ?, 'Y',?, ?, " + currentdatetime + ")				");

				params.add((String)grpCntCurData.get(1));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(2));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(3));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(4));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(5));
				paramTypes.add(0);
				//params.add((String)grpCntCurData.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);

				try 
				{
					//Logger.log("mapGroupReceivingCountryCurrency : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupReceivingCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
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
			Logger.log("Error in addGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int checkGroupReceivingCountryCurrencyExists(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode,String recvCurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT sendCountryCode FROM GrpCntCurRecvCntCur WHERE upper(groupId) = upper( ? ) and  upper(sendCountryCode) = upper( ? ) and upper(sendCurrencyCode) = upper( ? ) and upper(recvCountryCode) = upper( ? ) and upper(recvCurrencyCode) = upper( ? )");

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
			//Logger.log("checkGroupReceivingCountryCurrencyExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupReceivingCountryCurrencyExists", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
	
	public int modifyGroupCountryCurrencyReceivingCountryCurrency(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		                        = new StringBuffer();
		ArrayList<Object> params		                = null;
		ArrayList<Integer> paramTypes	                = null;
		int insertResult		                        = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+6)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GrpCntCurRecvCntCur SET ");
				updQry.append("		isActive		= ? ,						");
				updQry.append("		updatedBy		= ? ,						");
				updQry.append("		updatedUlId		= ? ,						");
				updQry.append("		updatedDate		= " + currentdatetime + "					");	
				updQry.append("	WHERE 											");
				updQry.append("		groupId			    = ?						");
				updQry.append("	AND	sendCountryCode		= ?						");
				updQry.append("	AND	sendCurrencyCode	= ?						");		
				updQry.append("	AND	recvCountryCode	    = ?						");		
				updQry.append("	AND	recvCurrencyCode	= ?						");		
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();



				params.add((String)grpCtryCurrencyInfo.get(x+5));
				paramTypes.add(0);
				//params.add((String)grpCtryCurrencyInfo.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+2));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+3));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+4));
				paramTypes.add(0);
				
							
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupCountryCurrencyReceivingCountryCurrency : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCountryCurrencyReceivingCountryCurrency", "Group.java", "Group", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryCurrencyReceivingCountryCurrency", "Group.java", "Group", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry 			= null;
			quries			= null;
			params   		= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
		}

		return insertResult;
	}
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT												");//0
		query.append(" 		a.groupId,										");//1
		query.append(" 		b.countryCode,									");//2
		query.append(" 		b.currencyCode,									");//3
		query.append(" 		c.countryCode,									");//4
		query.append(" 		c.currencyCode, 								");//5
		query.append(" 		a.isActive										");//6
		query.append(" FROM 												");
		query.append(" 		GrpCntCurRecvCntCur a,							");
		query.append(" 		GroupCountryCurrency b, 	 					");
		query.append(" 		GroupRecvCountryCurrency c,						");
		query.append(" 		GroupMaster d									");
		query.append(" WHERE 												");
		query.append(" 		a.sendCountryCode  = b.countryCode				");
		query.append("	AND a.sendCurrencyCode = b.currencyCode				");
		query.append("  AND a.recvCountryCode  = c.countryCode				");
		query.append("  AND a.recvCurrencyCode = c.currencyCode				");
		query.append("  AND a.groupId = b.groupId							");
		query.append("  AND c.groupId = b.groupId							");
		query.append("	AND d.groupId=?										");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceivingList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrency(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.groupId = ?						");

		params.add(groupId);
		paramTypes.add(0);

		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}

		query.append(" ORDER BY c.displayOrder 						");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT												");//0
		query.append(" 		a.groupId,										");//1
		query.append(" 		b.countryCode,									");//2
		query.append(" 		b.currencyCode,									");//3
		query.append(" 		c.countryCode,									");//4
		query.append(" 		c.currencyCode, 								");//5
		query.append(" 		a.isActive										");//6
		query.append(" FROM 												");
		query.append(" 		GrpCntCurRecvCntCur a,							");
		query.append(" 		GroupCountryCurrency b, 	 					");
		query.append(" 		GroupRecvCountryCurrency c						");
		query.append(" WHERE 												");
		query.append(" 		a.sendCountryCode  = b.countryCode				");
		query.append("	AND a.sendCurrencyCode = b.currencyCode				");
		query.append("  AND a.recvCountryCode  = c.countryCode				");
		query.append("  AND a.recvCurrencyCode = c.currencyCode				");
		query.append("  AND a.groupId = b.groupId							");
		query.append("  AND a.groupId = c.groupId							");
		query.append("	AND a.groupId=?										");

		params.add(groupId);
		paramTypes.add(0);

		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.sendCountryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceivingList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupRecvCountryCurrency(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupRecvCountryCurrency a, 		");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.groupId = ?						");

		params.add(groupId);
		paramTypes.add(0);

		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRecvCountryCurrencyList", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public ArrayList getActiveGroupRecvCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT DISTINCT							");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.displayOrder						");
		query.append(" FROM 									");
		query.append(" 		GroupRecvCountryCurrency a, 		");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" ORDER BY c.displayOrder 					");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupCountryCurrencyForProgramCode", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT DISTINCT							");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.recvcountryCode,					");
		query.append(" 		c.country, 							");
		query.append(" 		a.recvcurrencyCode, 				");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.displayOrder,						");
		query.append("		c.countryPhoneCode,					");
		query.append("		c.showPhoneCode						");
		query.append(" FROM 									");
		query.append(" 		GrpCntCurRecvCntCur a, 				");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");

		if(groupId.equals("ALN"))
		{
			query.append(" 		,GroupFeeBreakUp gf				");
		}
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.recvcountryCode = c.countryCode		");
		query.append(" AND	a.recvcurrencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND	a.sendCountryCode = ?				");

		if(groupId.equals("ALN"))
		{
			query.append(" 		AND	a.groupId = gf.groupId						");
			query.append(" 		AND	a.sendCountryCode = gf.sendCountryCode		");
			query.append(" 		AND	a.sendCurrencyCode = gf.sendCurrencyCode	");
			query.append(" 		AND	a.recvCountryCode = gf.recvCountryCode		");
			query.append(" 		AND	a.recvCurrencyCode = gf.recvCurrencyCode	");
			query.append(" 		AND	gf.isActive = 'Y'						");
			query.append(" 		AND	gf.recordStatus = 'A'					");
		}

		query.append(" ORDER BY c.displayOrder 					");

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
			Logger.log("Error in getActiveGroupCountryCurrencyForProgramCode", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode,String gCifId,String cifId,String channelId,String recvCountry)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		// Query to get the records from CIF table gcif table and main table
		
		query.append("		WITH base_data AS (														");
		query.append("		    SELECT a.groupId, b.groupName, a.recvcountryCode, c.country,        ");
		query.append("		           a.recvcurrencyCode, d.currency, a.isActive,                  ");
		query.append("		           c.displayOrder, c.countryPhoneCode, c.showPhoneCode,         ");
		query.append("		           1 AS priority                                                ");
		query.append("		    FROM GroupCurrencyRate_CIF a                                        ");
		query.append("		    JOIN GroupMaster b ON a.groupId = b.groupId                         ");
		query.append("		    JOIN Country c ON a.recvcountryCode = c.countryCode                 ");
		query.append("		    JOIN Currency d ON a.recvcurrencyCode = d.currencyCode              ");
		query.append("		    WHERE a.isActive = 'Y'                                              ");
		query.append("		      AND c.isActive = 'Y'                                              ");
		query.append("		      AND a.groupId = ?                                                 ");
		query.append("		      AND a.sendCountryCode = ?                                         ");
		if(null != recvCountry  && !recvCountry.equals(""))
		{
			query.append("		      AND a.recvCountryCode = ?                                         ");
		}
		query.append("			  AND a.custcifid = ?                                                   ");
		query.append("			  AND a.custgcifid = ?                                                  ");
		query.append("		                                                                        ");
		query.append("		    UNION ALL                                                           ");
		query.append("		                                                                        ");
		query.append("		    SELECT a.groupId, b.groupName, a.recvcountryCode, c.country,        ");
		query.append("		           a.recvcurrencyCode, d.currency, a.isActive,                  ");
		query.append("		           c.displayOrder, c.countryPhoneCode, c.showPhoneCode,         ");
		query.append("		           2 AS priority                                                ");
		query.append("		    FROM GroupCurrencyRate_GCIF a                                       ");
		query.append("		    JOIN GroupMaster b ON a.groupId = b.groupId                         ");
		query.append("		    JOIN Country c ON a.recvcountryCode = c.countryCode                 ");
		query.append("		    JOIN Currency d ON a.recvcurrencyCode = d.currencyCode              ");
		query.append("		    WHERE a.isActive = 'Y'                                              ");
		query.append("		      AND c.isActive = 'Y'                                              ");
		query.append("		      AND a.groupId = ?                                                 ");
		query.append("		      AND a.sendCountryCode = ?                                         ");
		if(null != recvCountry  && !recvCountry.equals(""))
		{
			query.append("		      AND a.recvCountryCode = ?                                         ");
		}
		query.append("			  and a.custgcifid= ?                                                   ");
		query.append("		                                                                        ");
		query.append("		    UNION ALL                                                           ");
		query.append("		                                                                        ");
		query.append("		    SELECT a.groupId, b.groupName, a.recvcountryCode, c.country,        ");
		query.append("		           a.recvcurrencyCode, d.currency, a.isActive,                  ");
		query.append("		           c.displayOrder, c.countryPhoneCode, c.showPhoneCode,         ");
		query.append("		           3 AS priority                                                ");
		query.append("		    FROM GroupCurrencyRate a                                            ");
		query.append("		    JOIN GroupMaster b ON a.groupId = b.groupId                         ");
		query.append("		    JOIN Country c ON a.recvcountryCode = c.countryCode                 ");
		query.append("		    JOIN Currency d ON a.recvcurrencyCode = d.currencyCode              ");
		query.append("		    WHERE a.isActive = 'Y'                                              ");
		query.append("		      AND c.isActive = 'Y'                                              ");
		query.append("		      AND a.groupId = ?                                                 ");
		query.append("		      AND a.sendCountryCode = ?                                         ");
		if(null != recvCountry  && !recvCountry.equals(""))
		{
			query.append("		      AND a.recvCountryCode = ?                                         ");
		}
		query.append("		)                                                                       ");
		query.append("		SELECT *                                                                ");
		query.append("		FROM (                                                                  ");
		query.append("		    SELECT bd.*,                                                        ");
		query.append("		           ROW_NUMBER() OVER (                                          ");
		if(null == recvCountry  || recvCountry.equals(""))
		{
			query.append("		               PARTITION BY bd.recvcountryCode                          ");
		}
		else
		{
			query.append("		               PARTITION BY bd.recvcurrencyCode                          ");
		}
		
		query.append("		               ORDER BY bd.priority, bd.displayOrder                    ");
		query.append("		           ) rn                                                         ");
		query.append("		    FROM base_data bd                                                   ");
		query.append("		) x                                                                     ");
		query.append("		WHERE x.rn = 1                                                          ");
		query.append("		ORDER BY x.displayOrder;                                                ");
		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		if(null != recvCountry  && !recvCountry.equals(""))
		{
			params.add(recvCountry);
			paramTypes.add(0);
		}
		params.add(cifId);
		paramTypes.add(0);
		params.add(gCifId);
		paramTypes.add(0);

		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		if(null != recvCountry  && !recvCountry.equals(""))
		{
			params.add(recvCountry);
			paramTypes.add(0);
		}
		params.add(gCifId);
		paramTypes.add(0);
	
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		if(null != recvCountry  && !recvCountry.equals(""))
		{
			params.add(recvCountry);
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getActiveCurrencyListFAB "+query+"\n params : "+params+"\n : result : "+result.size(), "GroupCountryCurrency.java", "getActiveCurrencyListFAB", null, Logger.INFO, groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRecvCountryCurrencyList with agencyid ", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode,String agencyId,String roleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		/*

		query.append("  SELECT DISTINCT										");					
		query.append("  		a.groupId,							        ");
		query.append("  		b.groupName,						        ");
		query.append("  		a.recvcountryCode,					        ");
		query.append("  		c.country, 							        ");
		query.append("  		a.recvcurrencyCode, 				        ");
		query.append("  		d.currency, 						        ");
		query.append(" 			a.isActive,							        ");
		query.append(" 			c.displayOrder,						        ");
		query.append(" 			c.countryPhoneCode,					        ");
		query.append(" 			c.showPhoneCode						        ");
		query.append("  FROM 									            ");
		query.append("  		GrpCntCurRecvCntCur a, 				        ");
		query.append("  		GroupMaster b, 						        ");
		query.append("  		Country c,							        ");
		query.append("  		Currency d,                                 ");
		query.append(" 			groupCurrencyRate e,                        ");
		query.append(" 			agentCurrencyRate f,                        ");
		query.append(" 			branchCurrencyRate g,						");
		query.append(" 			GroupFeeBreakUp h,                          ");
		query.append(" 			agentFeeBreakUp i,                          ");
		query.append(" 			branchFeeBreakUp j                          ");
		query.append("  WHERE 									            ");
		query.append("  		a.groupId = b.groupId 				        ");
		query.append("  AND		a.recvcountryCode = c.countryCode	        ");
		query.append("  AND		a.recvcurrencyCode = d.currencyCode		    ");
		query.append("  AND		a.recvcountryCode = e.recvCountryCode	    ");
		query.append("  AND		a.recvcurrencyCode = e.recvcurrencyCode	    ");
		query.append("  AND     e.SLABID = f.SLABID						    ");
		query.append("  AND     e.SLABID = g.SLABID						    ");
		query.append("  AND     f.SLABID = g.SLABID						    ");
		query.append("  AND     f.agencyId = g.agencyId					    ");
		
		//query.append("  AND  e.RECVMODE = f.RECVMODE					    ");
		//query.append("  AND  e.RECVMODE = g.RECVMODE					    ");
		//query.append("  AND  e.PROCESSINGPARTNER = f.PROCESSINGPARTNER   ");
		//query.append("  AND  e.PROCESSINGPARTNER = g.PROCESSINGPARTNER   ");
		
		query.append("  AND		a.recvcountryCode = h.recvCountryCode		");
		query.append("  AND		a.recvcurrencyCode = h.recvcurrencyCode     ");
		query.append("  AND     h.feeId = i.SLABID		                    ");
		query.append("  AND     i.SLABID = j.SLABID		                    ");
		query.append("  AND     i.agencyId = j.agencyId                     ");
		query.append("  AND   	i.recordStatus='A'                          ");
		query.append("  AND   	f.recordStatus='A'                          ");
		query.append("  AND		f.isActive			= 'Y'      			    ");
		query.append("  AND		e.isActive			= 'Y'        	        ");
		query.append("  AND		a.isActive = 'Y'					        ");
		query.append("  AND		c.isActive = 'Y'					        ");
		query.append("  AND		h.isActive = 'Y'					        ");
		query.append("  AND		i.isActive = 'Y'					        ");
		query.append("  AND		a.groupId = ?							    ");
		query.append("  AND		a.sendCountryCode = ?				        ");
		query.append("  AND     f.agencyid= ?                               ");
		query.append("  AND     i.agencyid= ?                               ");
		
		if("ALN".equals(groupId) && roleId != null  && !"".equals(roleId) )
		{
			query.append("  AND     e.roleId= ?                               ");
			query.append("  AND     h.roleId= ?                               ");
		}
		
		query.append("  ORDER BY c.displayOrder 					        ");

		*/

		query.append("    SELECT			");
		query.append("    		a.groupId,	 ");
		query.append("    		b.groupName,	 ");
		query.append("    		a.recvcountryCode,	 ");
		query.append("    		c.country,	 ");
		query.append("    		a.recvcurrencyCode,	 ");
		query.append("    		d.currency,	 ");
		query.append("   			a.isActive,	 ");
		query.append("   			c.displayOrder,	 ");
		query.append("   			c.countryPhoneCode,	 ");
		query.append("   			c.showPhoneCode	 ");
		query.append("    FROM	 ");
		query.append("    		GrpCntCurRecvCntCur a,	 ");
		query.append("    		GroupMaster b,	 ");
		query.append("    		Country c,	 ");
		query.append("    		Currency d	 ");
		query.append("   WHERE	 ");
		query.append("    		a.groupId = b.groupId	 ");
		query.append("    AND		a.recvcountryCode = c.countryCode	 ");
		query.append("    AND		a.recvcurrencyCode = d.currencyCode	 ");
		query.append("    AND		a.groupId = ?	 ");
		query.append("    AND		a.sendCountryCode = ?	 ");
		query.append("    and exists	 ");
		query.append("    (	 ");
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" Select e.groupid "); 
		} else {
		    query.append("Select top 1 e.groupid ");
		}
		
		query.append("  	From	 ");
		query.append("   			groupCurrencyRate e,	 ");
		query.append("   			agentCurrencyRate f,	 ");
		query.append("   			branchCurrencyRate g,	 ");
		query.append("   			GroupFeeBreakUp h,	 ");
		query.append("   			agentFeeBreakUp i,	 ");
		query.append("   			branchFeeBreakUp j	 ");
		query.append("  	where	 ");
		query.append("  	 		a.recvcountryCode = e.recvCountryCode	 ");
		query.append("    AND		a.recvcurrencyCode = e.recvcurrencyCode	 ");
		query.append("    AND     e.SLABID = f.SLABID	 ");
		query.append("    AND     e.SLABID = g.SLABID	 ");
		query.append("     and a.sendCountryCode =e.sendCountryCode	 ");
		query.append("    and a.sendCurrencyCode=e.sendCurrencyCode	 ");
		query.append("    AND     f.SLABID = g.SLABID	 ");
		query.append("  	AND     f.agencyId = g.agencyId	 ");
		query.append("  	and f.PROCESSINGPARTNER=g.PROCESSINGPARTNER	 ");
		query.append("  	and f.RECVMODE=g.RECVMODE	 ");
		query.append("  	and f.groupid =g.groupid	 ");
		query.append("  	and f.groupid = 'ALN'	 ");
		query.append("  	and g.ISACTIVE='Y'	 ");
		query.append("  	and a.sendCountryCode=h.sendCountryCode	 ");
		query.append("  	and a.sendCurrencyCode=h.sendCurrencyCode	 ");
		query.append("  	and f.RECVMODE=h.receiveModeCode  	 ");
		query.append("  	and f.RECVMODE=i.receiveModeCode 	 ");
		query.append("  	  and g.BRANCHID=j.BRANCHID 	 ");
		query.append("  	  and a.groupId=j.groupid	 ");
		query.append("  	  and f.RECVMODE=j.receiveModeCode	 ");
		query.append("  	  AND  e.RECVMODE = f.RECVMODE	 ");
		query.append("  	  AND  e.RECVMODE = g.RECVMODE	 ");
		query.append("  	  AND  e.PROCESSINGPARTNER = f.PROCESSINGPARTNER	 ");
		query.append("  	  AND  e.PROCESSINGPARTNER = g.PROCESSINGPARTNER	 ");
		query.append("    AND		a.recvcountryCode = h.recvCountryCode	 ");
		query.append("    AND		a.recvcurrencyCode = h.recvcurrencyCode	 ");
		query.append("    AND     h.feeId = i.SLABID	 ");
		query.append("    AND     i.SLABID = j.SLABID	 ");
		query.append("    AND     i.agencyId = j.agencyId	 ");
		query.append("    AND   	i.recordStatus='A'	 ");
		query.append("    AND   	f.recordStatus='A'	 ");
		query.append("    AND		f.isActive			= 'Y'	 ");
		query.append("    AND		e.isActive			= 'Y'	 ");
		query.append("    AND		a.isActive = 'Y'	 ");
		query.append("    AND		c.isActive = 'Y'	 ");
		query.append("    AND		h.isActive = 'Y'	 ");
		query.append("    AND		i.isActive = 'Y'	 ");
		query.append("    AND		a.groupId = ?	 ");
		query.append("    AND		a.sendCountryCode = ?	 ");
		query.append("   AND     f.agencyid= ?	 ");
		query.append("    AND     i.agencyid= ?	 ");
		
		if("ALN".equals(groupId) && roleId != null  && !"".equals(roleId) )
		{
			query.append("  		 AND     e.roleId= ?	 ");
		}
		
		query.append("   )  ORDER BY c.displayOrder	 ");
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" LIMIT 1 ");
		}
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);

		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);

		params.add(agencyId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		
		if("ALN".equals(groupId) && roleId != null  && !"".equals(roleId) )
		{
			params.add(roleId);
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRecvCountryCurrencyList with agencyid ", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public ArrayList getProgramCodeDetails(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		StringBuffer qry                = new StringBuffer();

		qry.append(" SELECT                         ");
		qry.append("    cutoffTime,                 ");
		qry.append("    dueDay,                     ");
		qry.append("    dueHour,                    ");
		qry.append("    dueMin                      ");
		qry.append(" FROM                           ");
		qry.append("    GrpCntCurSendModeProgram    ");
		qry.append(" WHERE                          ");
		qry.append("    groupId         = ?         ");
		qry.append(" AND countryCode    = ?         ");
		qry.append(" AND currencyCode   = ?         ");
		qry.append(" AND sendModeCode   = ?         ");
		qry.append(" AND programCode    = ?         ");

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
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProgramCodeDetails", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			paramTypes = null;
			params     = null;
			qry        = null;
		}

		return recordData;
	}

	public String getActiveMandates(String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		StringBuffer qry                = new StringBuffer();
		String mandates                 = "";

		if ("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
			qry.append(" SELECT STUFF((                     ");
			qry.append(" SELECT                             ");
			qry.append("    ',' + mandateCode               ");
			qry.append(" FROM                               ");
			qry.append("    GroupCountryMandate              ");
			qry.append(" WHERE                              ");
			qry.append("    groupId = ?                     ");
			qry.append(" AND isActive = 'Y'   ORDER BY orderPriority ASC ");
			qry.append(" FOR XML PATH(''))                  ");
			qry.append(" ,1,1,'') AS mandateType            ");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			qry.append(
				" SELECT string_agg(mandateCode, ',' ORDER BY orderPriority) AS mandateType " +
				" FROM GroupCountryMandate " +
				" WHERE groupId = ? AND isActive = 'Y' "
			);
		}
		else {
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
			Logger.log("Error in getActiveMandates", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			qry        = null;
			recordData = null;
		}

		return mandates;
	}

	public HashSet<String> getGroupCountryWiseMandte(String groupId, String mandateType)
	{
		ArrayList<Object> params        = new ArrayList<>();
		ArrayList<Integer> paramTypes   = new ArrayList<>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		HashSet<String> mandateAccNoList= new HashSet<>();

		query.append(" SELECT                   ");
		query.append("      groupId,            ");
		query.append("      countryCode,        ");
		query.append("      mandateCode,        ");
		query.append("      accountNo           ");
		query.append(" FROM                     ");
		query.append("      GroupCountryMandate ");
		query.append(" WHERE                    ");
		query.append("     groupId = ?          ");
		query.append(" AND mandateCode = ?      ");
		query.append(" AND isActive = 'Y'       ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(mandateType);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryWiseMandte", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		if(null != result)
		{
			for(int i=0; i<result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
				String accNo  = temp[3];
				mandateAccNoList.add(accNo);
			}
		}

		Logger.log("Mandate Accno map : mandateAccNoList :"+mandateAccNoList+": :", "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO, groupId);

		return mandateAccNoList;
	}

}
