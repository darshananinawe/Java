/*
 * @(#)Status.java	23-April-2012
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
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			Status

*  Class Description:	This class use to manage Status details.

*  Methods List: 
  
         
    public int addStatus(ArrayList statusInfo);
	
	public int checkStatusExists(String statusCode);
	
	public ArrayList getActiveStatusList();
	
	public ArrayList getStatusDetails(String statusCode);
	
	public int modifyStatus(ArrayList formData);
	
	public int addSubStatus(ArrayList statusInfo);
	
	public int checkSubStatusExists(String subStatusCode);
	
	public ArrayList getActiveSubStatusList();
	
	public ArrayList getSubStatusDetails(String subStatusCode);
	
	public int modifySubStatus(ArrayList formData);
	
	public int addStatusMap(ArrayList mapInfo);
	
	public int checkStatusMapExists(String statusCode,String subStatusCode);
	
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addStatusAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Shankar
*/

public class Status implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Status(){

		repository = new SQLRepository();
	}
	
	public int addStatus(ArrayList statusInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)statusInfo.get(3));
		
		try
		{
			int result = checkStatusExists((String)statusInfo.get(0), (String)statusInfo.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO Status (		");
				insQry.append("		statusCode,				");
				insQry.append("		description,			");
				insQry.append("		userDescription,		");
				insQry.append("		isActive,				");
				insQry.append("		actionRequired,			");
				insQry.append("		createdBy,				");
				insQry.append("		createdUlId,			");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ?, ?, ?, ?, ?, ?, " + currentdatetime + " )");

				params.add((String)statusInfo.get(0));
				paramTypes.add(0);
				params.add((String)statusInfo.get(1));
				paramTypes.add(0);
				params.add((String)statusInfo.get(2));
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);
				params.add((String)statusInfo.get(4));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addStatus : "+insQry.toString(), "Status.java", "Status", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)statusInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addStatus", "Status.java", "Status", t, Logger.CRITICAL, (String)statusInfo.get(3));
					insertResult = -1;
				}
				finally
				{
					insQry	   = null;
					params     = null;
					paramTypes = null;	
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addStatus", "Status.java", "Status", t, Logger.CRITICAL, (String)statusInfo.get(3));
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
	
	public int checkStatusExists(String statusCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT statusCode FROM Status WHERE statusCode =  ? ");

		params.add(statusCode);
		paramTypes.add(0);

		ArrayList recordData = new ArrayList();
		try
		{
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
			//Logger.log("checkStatusExists : "+selectRecordQry.toString(), "Status.java", "Status", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkStatusExists", "Status.java", "Status", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getActiveStatusList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		statusCode,			");
		query.append("		description,		");
		query.append("		userDescription		");
		query.append(" FROM						");
		query.append("		Status	 			");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		statusCode			");

		try
		{
			//Logger.log("getActiveStatusList"+query, "Status.java", "Status", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveStatusList", "Status.java", "Status", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getStatusDetails(String statusCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                    ");	
		query.append("		description,		 ");
		query.append("		userDescription,	 ");
		query.append("		isActive,			 ");
		query.append("		actionRequired	 	 ");
		query.append(" FROM						 ");
		query.append("		Status				 ");
		query.append(" WHERE					 ");
		query.append("		statusCode = ?		 ");
		
		params.add(statusCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getStatusDetails"+query, "Status.java", "Status", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusDetails", "Status.java", "Status", t, Logger.CRITICAL,groupId.toUpperCase());
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;	
		}

		return result;
	}
	
	public int modifyStatus(ArrayList formData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(3));
		
		try
		{
			updQry.append(" UPDATE	Status  SET			");
			updQry.append("		description		= ?,	");	
			updQry.append("		userDescription	= ?,	");
			updQry.append("		actionRequired	= ?,	");
			updQry.append("		updatedBy	= ?,		");
			updQry.append("		updatedUlId	= ?,		");
			updQry.append("		updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE	statusCode	= ?		");
		
			params.add((String)formData.get(1));
			paramTypes.add(0);
			params.add((String)formData.get(2));
			paramTypes.add(0);
			params.add((String)formData.get(4));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add((String)formData.get(0));
			paramTypes.add(0);
			
			//Logger.log("modifyStatus: "+updQry.toString(), "Status.java", "Status", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(3));		
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyStatus", "Status.java", "Status", t, Logger.CRITICAL, (String)formData.get(3));
			updateResult = -1;
		}
		finally
		{
			updQry	    = null;
			params      = null;
			paramTypes  = null;	
		}
		
		return updateResult;
	}
	
	public int addSubStatus(ArrayList statusInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)statusInfo.get(3));
		
		try
		{
			int result = checkSubStatusExists((String)statusInfo.get(0), (String)statusInfo.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO SubStatus(		");
				insQry.append("		subStatusCode,			");
				insQry.append("		description,			");
				insQry.append("		userDescription,		");
				insQry.append("		isActive ,				");
				insQry.append("		actionRequired, ");
				insQry.append("		createdBy,				");
				insQry.append("		createdUlId,			");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ?, ?, ?, ?, ?, ?, " + currentdatetime + " )");

				params.add((String)statusInfo.get(0));
				paramTypes.add(0);
				params.add((String)statusInfo.get(1));
				paramTypes.add(0);
				params.add((String)statusInfo.get(2));
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);
				params.add((String)statusInfo.get(4));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addSubStatus : "+insQry.toString(), "SubStatus.java", "SubStatus", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)statusInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addSubStatus", "SubStatus.java", "SubStatus", t, Logger.CRITICAL, (String)statusInfo.get(3));
					insertResult = -1;
				}
				finally
				{
					insQry     = null;
					params     = null;
					paramTypes = null;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addStatus", "Status.java", "Status", t, Logger.CRITICAL, (String)statusInfo.get(3));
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
	
	public int checkSubStatusExists(String subStatusCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT subStatusCode FROM SubStatus WHERE upper(subStatusCode) = upper( ? )");

		params.add(subStatusCode);
		paramTypes.add(0);

		ArrayList recordData = new ArrayList();
		try
		{
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
			//Logger.log("checkStatusExists : "+selectRecordQry.toString(), "Status.java", "Status", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkStatusExists", "Status.java", "Status", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes =  null;
		}

		return result;
	}
	
	public ArrayList getActiveSubStatusList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		subStatusCode,		");
		query.append("		description			");
		query.append(" FROM						");
		query.append("		SubStatus	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		subStatusCode		");

		try
		{
			//Logger.log("getActiveStatusList"+query, "SubStatus.java", "Status", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveStatusList", "Status.java", "Status", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query  =  null;
		}

		return result;
	}
	
	public ArrayList getSubStatusDetails(String subStatusCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");
		query.append("		description,			");
		query.append("		userDescription,		");
		query.append("		isActive,				");
		query.append("		actionRequired			");
		query.append(" FROM							");
		query.append("		SubStatus				");
		query.append(" WHERE					    ");
		query.append("		subStatusCode = ?		");
		
		params.add(subStatusCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getStatusDetails"+query, "Status.java", "Status", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusDetails", "Status.java", "Status", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}
		
		return result;
	}
	
	public int modifySubStatus(ArrayList formData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult                = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(3));

		try
		{					
			updQry.append(" UPDATE	SubStatus  SET			");
			updQry.append("		description			= ?,	");	
			updQry.append("		userDescription		= ?,	");
			updQry.append("		actionRequired		= ?,	");
			updQry.append("		isActive			= ?,	");
			updQry.append("		updatedBy	= ?,		");
			updQry.append("		updatedUlId	= ?,		");
			updQry.append("		updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE	subStatusCode	= ?		");
					
			params.add((String)formData.get(1));
			paramTypes.add(0);
			params.add((String)formData.get(2));
			paramTypes.add(0);
			params.add((String)formData.get(4));
			paramTypes.add(0);
			params.add((String)formData.get(5));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add((String)formData.get(0));
			paramTypes.add(0);
			
			//Logger.log("modifySubStatus: "+updQry.toString(), "Status.java", "Status", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(3));		
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySubStatus", "Status.java", "Status", t, Logger.CRITICAL, (String)formData.get(3));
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
	
	public int addStatusMap(ArrayList mapInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mapInfo.get(2));
		
		try
		{
			int result = checkStatusMapExists((String)mapInfo.get(0),(String)mapInfo.get(1), (String)mapInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO SubStatusMap (		");
				insQry.append("		statusCode,					");
				insQry.append("		subStatusCode,           ");			
				insQry.append("		createdBy,				    ");
				insQry.append("		createdUlId,			        ");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ?, ?, ?, " + currentdatetime + " )");
				
				params.add((String)mapInfo.get(0));
				paramTypes.add(0);
				params.add((String)mapInfo.get(1));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("addStatusMap : "+insQry.toString(), "Status.java", "Status", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)mapInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addStatusMap", "Status.java", "Status", t, Logger.CRITICAL, (String)mapInfo.get(2));
					insertResult = -1;
				}
				finally
				{
					insQry     =  null;
					params     =  null;
					paramTypes = null;	
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addStatusMap", "Status.java", "Status", t, Logger.CRITICAL, (String)mapInfo.get(2));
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
	
	public int checkStatusMapExists(String statusCode,String subStatusCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT statusCode FROM SubStatusMap WHERE upper(statusCode) = upper( ? ) and upper(subStatusCode) = upper( ? ) ");    

		params.add(statusCode);
		paramTypes.add(0);
		params.add(subStatusCode);
		paramTypes.add(0);

		ArrayList recordData = new ArrayList();
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkStatusExists", "Status.java", "Status", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			selectRecordQry = null;
			params          = null;
			paramTypes      = null;
		}

		return result;
	}
	
	public ArrayList getActiveSubStatus(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append("	SELECT									");
		query.append("		a.statusCode,						");
		query.append("		b.subStatusCode,					");
		query.append("		b.description						");
		query.append("	FROM									");
		query.append("		Status a,SubStatus b,SubStatusMap c	");
		query.append("	WHERE									");
		query.append("		a.statusCode	= c.statusCode		");
		query.append("	AND	b.subStatusCode = c.subStatusCode	");
		query.append("	AND	a.isActive	= 'Y'					");
		query.append("	AND	b.isActive	= 'Y'					");
		//query.append("	AND	a.statusCode in(?)				");

		try
		{
			//Logger.log("getActiveSubStatus"+query, "Status.java", "Status", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveSubStatus", "Status.java", "Status", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getActiveSubStatus(String statusCode, String groupId)
	{
		ArrayList<Object> params	  = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT									");
		query.append("		a.statusCode,						");
		query.append("		b.subStatusCode,					");
		query.append("		b.description,						");
		query.append("		b.userDescription					");
		query.append(" FROM										");
		query.append("		Status a,							");
		query.append("		SubStatus b,						");
		query.append("		SubStatusMap c						");
		query.append(" WHERE									");
		query.append("		a.statusCode	= c.statusCode		");
		query.append(" AND	b.subStatusCode = c.subStatusCode	");
		query.append(" AND	a.isActive	= 'Y'					");
		query.append(" AND	b.isActive	= 'Y'					");
		query.append(" AND	a.statusCode = ?					");

		params.add(statusCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveSubStatus for status : "+statusCode, "Status.java", "Status", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getSubStatusList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		subStatusCode,		");
		query.append("		description			");
		query.append(" FROM						");
		query.append("		SubStatus	 		");
		query.append(" ORDER BY					");
		query.append("		subStatusCode		");

		try
		{
			//Logger.log("getSubStatusList"+query, "SubStatus.java", "Status", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSubStatusList", "Status.java", "Status", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query  =  null;
		}

		return result;
	}
	
}
