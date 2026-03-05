/*
 * @(#)Group.java	02-Apr-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.APIHandler;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser;

/**
*  Class Name:			Group

*  Class Description:	This class use to manage Group details.

*  Methods List:         

    public ArrayList getGroupList();
	
	public ArrayList getActiveGroupList();
	
	public int addGroup(ArrayList groupInfo);
	
	public int checkGroupExists(String groupId);
	
	public ArrayList getGroupDetails(String groupId);
	
	public int modifyGroup(ArrayList formData);
	
	public int checkGroupExists(String groupId, String groupName);
	
	public ArrayList getGroupName(String groupId);
	
	public int addGroupContact(ArrayList groupContactInfo);
	
	public int addGroupIpAddress(ArrayList groupIpAddressInfo);
	
	public int checkGroupIpAddressExists(String strGroupId,String hostAddress,String remark);
	
	public ArrayList getGroupIpAddressList(String groupId);
	
	public int modifyGroupIpAddress(ArrayList grpIpAddressInfo);
	
	public int addGroupParam(ArrayList groupInfo);
	
	public ArrayList getGroupParamDetails(String groupId);
	
	public int modifyGroupParam(ArrayList groupParamData);
	
	public ArrayList getGroupContactDetails(String groupId,String contactId);
	
	public ArrayList getContactList();
	
	public int modifyGroupContact(ArrayList formData);
	
	public int addgroupBank(ArrayList groupBankData);
	
	public ArrayList getGroupBankDetails(String groupId,String bankId,String countryCode);
	
	public int modifyGroupBank(ArrayList formData);
	
	public String getLogs(String fileType, String logDate, String[] wordArr, String groupId);
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupAction.jsp

*  Version:				1.00, 02-Apr-2012

*  Author:				Shankar
*/

public class Group implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public Group(){

		repository = new SQLRepository();
	}
	
	public ArrayList getGroupList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		groupName,			");
		query.append("		isActive			");
		query.append(" FROM						");
		query.append("		GroupMaster			");
		query.append(" ORDER BY 				");
		query.append("		groupName			");
		
		try
		{
			//Logger.log("getActiveGroupList"+query, "Category.java", "Category", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupList", "Category.java", "Category", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getActiveGroupList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		groupName			");
		query.append(" FROM						");
		query.append("		GroupMaster			");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY 				");
		query.append("		groupName			");
		
		try
		{
			//Logger.log("getActiveGroupList"+query, "Category.java", "Category", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupList", "Category.java", "Category", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getActiveGroupListForAdmin(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		groupName			");
		query.append(" FROM						");
		query.append("		GroupMaster			");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		query.append(" AND	(groupId = ? OR parentGroupId = ? )	");
		query.append(" ORDER BY 				");
		query.append("		groupName			");

		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActiveGroupListForAdmin"+query, "Group.java", "Group", null, Logger.INFO);
			
			if(null != groupId && !"".equals(groupId))
				result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			else
				Logger.log("null groupId in method getActiveGroupListForAdmin", "Group.java", "Group", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupListForAdmin", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int addGroup(ArrayList groupInfo)
	{  		
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList quries	            			  = new ArrayList();
		StringBuffer insQry		       				  = new StringBuffer();
		ArrayList<Object> params					  = null;
		ArrayList<Integer> paramTypes				  = null;
		int insertResult		                      = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupInfo.get(1));
		
		try
		{
			int result = checkGroupExists(groupInfo);

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupMaster (		");
				insQry.append("		parentGroupId,				");
				insQry.append("		groupId,					");
				insQry.append("		groupName,					");
				insQry.append("		groupDesc,					");
				insQry.append("		registrationDate,			");
				insQry.append("		businessContactName,		");
				insQry.append("		designation,				");
				insQry.append("		validFrom,					");
				insQry.append("		validTo,					");
				insQry.append("		emailOfficial,				");
				insQry.append("		emailPersonal,				");
				insQry.append("		officeAddress,				");
				insQry.append("		telephoneOffice,			");
				insQry.append("		mobile,						");
				insQry.append("		fax,						");
				insQry.append("		website,					");
				insQry.append("		incommingUrl,				");
				insQry.append("		confRedirectUrl,			");
				insQry.append("		isActive ,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdUlId,				");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ?, ?,					");
				insQry.append("	" + currentdatetime + ", ");
				insQry.append("	?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,  ");
				insQry.append("	'Y',?,?," + currentdatetime + ") ");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add(((String)groupInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)groupInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				params.add((String)groupInfo.get(3));
				paramTypes.add(0);
				params.add((String)groupInfo.get(4));
				paramTypes.add(0);
				params.add((String)groupInfo.get(5));
				paramTypes.add(0);
				params.add((String)groupInfo.get(6));
				paramTypes.add(0);
				params.add((String)groupInfo.get(7));
				paramTypes.add(0);
				params.add((String)groupInfo.get(8));
				paramTypes.add(0);
				params.add((String)groupInfo.get(9));
				paramTypes.add(0);
				params.add((String)groupInfo.get(10));
				paramTypes.add(0);
				params.add((String)groupInfo.get(11));
				paramTypes.add(0);
				params.add((String)groupInfo.get(12));
				paramTypes.add(0);
				params.add((String)groupInfo.get(13));
				paramTypes.add(0);
				params.add((String)groupInfo.get(14));
				paramTypes.add(0);
				params.add((String)groupInfo.get(15));
				paramTypes.add(0);
				params.add((String)groupInfo.get(16));
				paramTypes.add(0);
				params.add((String)groupInfo.get(17));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				insQry = new StringBuffer();
				insQry.append(" INSERT INTO GroupServices (		");
				insQry.append("		groupId,				    ");
				insQry.append("		mailFlag,					");
				insQry.append("		smsFlag,					");
				insQry.append("		remark,						");
				insQry.append("		limitResetFY,				");
				insQry.append("		sameMakerChecker,			");
				insQry.append("		createdBy,					");
				insQry.append("		createdUlId,				");
				insQry.append("		createdDate,				");
				insQry.append("		updatedBy,					");
				insQry.append("		updatedUlId,				");
				insQry.append("		updatedDate) VALUES (		");
				insQry.append("		?, ?, ?, ?, ?, ?, ? , ?,	");
				insQry.append("		" + currentdatetime + ", ? , ? , " + currentdatetime + ")	");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add(((String)groupInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				params.add((String)groupInfo.get(18));
				paramTypes.add(0);
				params.add((String)groupInfo.get(19));
				paramTypes.add(0);
				params.add((String)groupInfo.get(20));
				paramTypes.add(0);
				params.add((String)groupInfo.get(21));
				paramTypes.add(0);
				params.add((String)groupInfo.get(22));
				paramTypes.add(0);
				params.add((String)groupInfo.get(0));
				paramTypes.add(0);				
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);				
				params.add((String)groupInfo.get(0));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);				

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				try 
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)groupInfo.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroup", "Group.java", "Group", t, Logger.CRITICAL,(String)groupInfo.get(1));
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
			Logger.log("Error in addGroup", "Group.java", "Group", t, Logger.CRITICAL, (String)groupInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			quries         = null;
			params         = null;
			paramTypes     = null;			
			paramsList     = null;
			paramTypesList = null;
		}	

		return insertResult;
	} 
	
	public int checkGroupExists(ArrayList groupInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupMaster WHERE groupId = ? ");

		params.add(((String)groupInfo.get(2)).toUpperCase());
		paramTypes.add(0);
		
		try
		{
			
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,(String)groupInfo.get(1));		

			//Logger.log("checkGroupExists : "+selectRecordQry.toString()+"params :"+params+"groupId :"+groupId+"strGroupId :"+strGroupId, "Group.java", "Group", null, Logger.INFO);
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupExists", "Group.java", "Group", t, Logger.CRITICAL, (String)groupInfo.get(1));
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}		

		return result;
	}
	
	public ArrayList getGroupDetails(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		
		query.append(" SELECT						");
		query.append("		parentGroupId,			");
		query.append("		a.groupId,				");
		query.append("		groupName,				");
		query.append("		groupDesc,				");
		
		/*if("ORACLE".equals(Constants.databaseType))
			query.append("		TO_CHAR(registrationDate, 'YYYY-MM-DD HH24:MI:SS'),	");
		else
			query.append("		CONVERT(VARCHAR(20),registrationDate, 120),		");*/
				
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),registrationDate, 120)",groupId) + ",	");
		
		query.append("		businessContactName,	");
		query.append("		designation,			");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			//query.append("		TO_CHAR(validFrom, 'YYYY-MM-DD'),		");
			//query.append("		TO_CHAR(validTo, 'YYYY-MM-DD'),			");
			
			query.append("		TO_CHAR(validFrom, 'DD-MM-YYYY'),		");
			query.append("		TO_CHAR(validTo, 'DD-MM-YYYY'),			");
		}
		else
		{
			query.append("		CONVERT(VARCHAR(10),validFrom, 120),	");
			query.append("		CONVERT(VARCHAR(10),validTo, 120),		");
		}
		
		query.append("		emailOfficial,			");
		query.append("		emailPersonal,			");
		query.append("		officeAddress,			");
		query.append("		telephoneOffice,		");
		query.append("		mobile,					");
		query.append("		fax,					");
		query.append("		website,				");
		query.append("		incommingUrl,			");
		query.append("		confRedirectUrl,		");
		query.append("		isActive,				");
		query.append("		b.mailFlag,				");
		query.append("		b.smsFlag,				");
		query.append("		b.remark,				");
		query.append("		b.limitResetFY,			");
		query.append("		b.sameMakerChecker		");
		query.append(" FROM							");
		query.append("		GroupMaster a,			");
		query.append("		GroupServices b			");
		query.append(" WHERE						");
		query.append("		a.groupId = b.groupId	");
		query.append(" AND	a.groupId = ?			");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query, "Group.java", "Group", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupDetails", "Group.java", "Group", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int modifyGroup(ArrayList formData)
	{      		
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList quries	            				= new ArrayList();
		StringBuffer updQry             				= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult                				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(1));

		try
		{
			int result = checkGroupExists((String)formData.get(1), (String)formData.get(2));

			if (result != -9)
			{
				updQry.append(" UPDATE	GroupMaster  SET				");
				updQry.append("			groupName				= ? ,	");
				updQry.append("			groupDesc				= ? ,	");
				updQry.append("			businessContactName		= ? ,   ");
				updQry.append("			designation				= ? ,	");
				updQry.append("			validFrom				= ? ,	");
				updQry.append("			validTo					= ? ,	");
				updQry.append("			emailOfficial		    = ? ,	");
				updQry.append("			emailPersonal		    = ? ,	");
				updQry.append("			officeAddress		    = ? ,	");
				updQry.append("			telephoneOffice		    = ? ,	");
				updQry.append("			mobile					= ? ,	");
				updQry.append("			fax						= ? ,	");
				updQry.append("			website					= ? ,	");
				updQry.append("			incommingUrl		    = ? ,	");
				updQry.append("			confRedirectUrl		    = ? ,	");
				updQry.append("			isActive			    = ? ,	");
				updQry.append("			updatedBy			    = ? ,	");
				updQry.append("			updatedUlId			    = ? ,	");
				updQry.append("			updatedDate	= "+currentdatetime+" ");				
				updQry.append(" WHERE	groupId					= ? 	");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add((String)formData.get(3));
				paramTypes.add(0);
				params.add((String)formData.get(4));
				paramTypes.add(0);
				params.add((String)formData.get(5));
				paramTypes.add(0);
				params.add((String)formData.get(6));
				paramTypes.add(0);
				params.add((String)formData.get(7));
				paramTypes.add(0);
				params.add((String)formData.get(8));
				paramTypes.add(0);
				params.add((String)formData.get(9));
				paramTypes.add(0);
				params.add((String)formData.get(10));
				paramTypes.add(0);
				params.add((String)formData.get(11));
				paramTypes.add(0);
				params.add((String)formData.get(12));
				paramTypes.add(0);
				params.add((String)formData.get(13));
				paramTypes.add(0);
				params.add((String)formData.get(14));
				paramTypes.add(0);
				params.add((String)formData.get(15));
				paramTypes.add(0);
				params.add((String)formData.get(16));
				paramTypes.add(0);
				params.add((String)formData.get(17));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);


				updQry = new StringBuffer();
				updQry.append(" UPDATE GroupServices SET 			 ");
				updQry.append("		mailFlag			= ? ,		 ");
				updQry.append("		smsFlag				= ? ,		 ");
				updQry.append("		remark				= ? ,		 ");
				updQry.append("		limitResetFY		= ? ,		 ");
				updQry.append("		sameMakerChecker	= ? ,		 ");
				updQry.append("		updatedBy			= ? ,		 ");
				updQry.append("		updatedUlId			= ? ,		 ");
				updQry.append("		updatedDate			=  " + currentdatetime + " ");
				updQry.append(" WHERE	groupId			= ? 		 ");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)formData.get(18));
				paramTypes.add(0);
				params.add((String)formData.get(19));
				paramTypes.add(0);
				params.add((String)formData.get(20));
				paramTypes.add(0);
				params.add((String)formData.get(21));
				paramTypes.add(0);
				params.add((String)formData.get(22));
				paramTypes.add(0);
				//params.add((String)formData.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				try 
				{
					updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)formData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroup", "Group.java", "Group", t, Logger.CRITICAL, (String)formData.get(1));
					updateResult = -1;
				}
			}
			else
			{
				updateResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroup", "Group.java", "Group", t, Logger.CRITICAL, (String)formData.get(1));
			updateResult = -1;
		}
		finally{
			
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}

	public int checkGroupExists(String groupId, String groupName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupName FROM GroupMaster WHERE upper(groupName) = upper( ? ) and groupId <> ? ");

		params.add(groupName);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupExists", "Group.java", "Group", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params 			= null;	
			paramTypes 		= null;
			recordData 		= null;
			selectRecordQry = null;
		}	

		return result;
	}
	
	public ArrayList getGroupName(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");
		query.append("		parentGroupId,			");
		query.append("		groupId,				");
		query.append("		groupName,				");
		query.append("		groupDesc				");
		query.append(" FROM							");
		query.append("		GroupMaster 			");
		query.append(" WHERE						");
		query.append("		isActive = 'Y'			");
		query.append(" AND	groupId = ?				");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query, "Group.java", "Group", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupDetails", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int addGroupContact(ArrayList groupContactInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)groupContactInfo.get(1));
		
		try
		{
			insQry.append(" INSERT INTO GroupContacts (					");
			insQry.append("		groupId,								");
			insQry.append("		title,									");
			insQry.append("		firstName,								");
			insQry.append("		lastName,								");
			insQry.append("		officePhone,							");
			insQry.append("		mobile,									");
			insQry.append("		fax,									");
			insQry.append("		email,									");
			insQry.append("		mailingAddress1,						"); //10
			insQry.append("		mailingAddress2,						");
			insQry.append("		mailingAddress3,						");
			insQry.append("		city,									");
			insQry.append("		state,									");
			insQry.append("		countryCode,							");
			insQry.append("		pin,									");
			insQry.append("		remarks,								");
			insQry.append("		designation,							");
			insQry.append("		decisionMakerFlag,						"); 
			insQry.append("		isActive,								"); //20
			insQry.append("		createdBy,								"); 
			insQry.append("		createdDate,							");
			insQry.append("		updatedBy,								");
			insQry.append("		updatedDate) VALUES (					");
			insQry.append("		?, ?, ?, ?,	?, ?, ?, ?,					");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?,	");
			insQry.append("		" + currentdatetime + ",? ," + currentdatetime + ")					");

			params.add(((String)groupContactInfo.get(1)).toUpperCase());
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(2));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(3));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(4));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(5));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(6));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(7));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(8));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(9));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(10));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(11));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(12));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(13));
			paramTypes.add(0);
			params.add(((String)groupContactInfo.get(14)).toUpperCase());
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(15));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(16));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(17));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(18));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(0));
			paramTypes.add(0);
			params.add((String)groupContactInfo.get(0));
			paramTypes.add(0);

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupContactInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupContact", "GroupContact.java", "GroupContact", t, Logger.CRITICAL, (String)groupContactInfo.get(1));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupContact", "GroupContact.java", "GroupContact", t, Logger.CRITICAL, (String)groupContactInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;			
		}	

		return insertResult;
	}
	
	public int addGroupIpAddress(ArrayList groupIpAddressInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupIpAddressInfo.get(1));
		
		try
		{
			int result = checkGroupIpAddressExists((String)groupIpAddressInfo.get(1),(String)groupIpAddressInfo.get(2),(String)groupIpAddressInfo.get(3));

			if (result != -9)
			{

				insQry.append(" INSERT INTO GroupIPAddress (							");
				insQry.append("		groupId,											"); //1 groupId 
				insQry.append("		hostAddress,										"); //2 hostAddress
				insQry.append("		remark,												"); //3 remark
				insQry.append("		isActive,											"); //4 isActive
				insQry.append("		createdBy,											");
				insQry.append("		createdUlId,										");
				insQry.append("		createdDate,										");
				insQry.append("		updatedBy,											");
				insQry.append("		updatedUlId,										");
				insQry.append("		updatedDate)										");
				insQry.append("		 VALUES (?, ?, ?, 'Y', ?, ?, " + currentdatetime + ", ?,?," + currentdatetime + " )	");

				
				params.add(((String)groupIpAddressInfo.get(1)));
				paramTypes.add(0);
				params.add(((String)groupIpAddressInfo.get(2)));
				paramTypes.add(0);
				params.add(((String)groupIpAddressInfo.get(3)));
				paramTypes.add(0);
				//params.add(((String)groupIpAddressInfo.get(0)));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				//params.add(((String)groupIpAddressInfo.get(0)));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
					
				try 
				{
					//Logger.log("addGroupIpAddress : "+insQry.toString(), "GroupIpAddress.java", "GroupIpAddress", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)groupIpAddressInfo.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroupIpAddress", "GroupIpAddress.java", "GroupIpAddress", t, Logger.CRITICAL, (String)groupIpAddressInfo.get(1));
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
			Logger.log("Error in addGroupIpAddress", "GroupIpAddress.java", "GroupIpAddress", t, Logger.CRITICAL, (String)groupIpAddressInfo.get(1));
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

	public int checkGroupIpAddressExists(String strGroupId,String hostAddress,String remark)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupIPAddress WHERE upper(groupId) = upper( ? ) and upper(hostAddress) = upper( ? ) and upper(remark) = upper( ? )");

		params.add(strGroupId);
		paramTypes.add(0);
		params.add(hostAddress);
		paramTypes.add(0);
		params.add(remark);
		paramTypes.add(0);
	
		
		try
		{
			//Logger.log("checkGroupIpAddressExists : "+selectRecordQry.toString(), "GroupIpAddress.java", "GroupIpAddress", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,strGroupId);	
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupIpAddressExists", "GroupIpAddress.java", "GroupIpAddress", t, Logger.CRITICAL, strGroupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;	
		}
		
		return result;
	}
	
	public ArrayList getGroupIpAddressList(String groupId)
	{
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");//0
		query.append(" 		a.groupName,						");//1
		query.append(" 		b.hostAddress,						");//2
		query.append(" 		b.remark, 							");//3
		query.append("		b.isActive,							");//4
		query.append("		b.createdDate						");//5
		query.append(" FROM 									");
		query.append(" 		GroupMaster a, 						");
		query.append(" 		GroupIPAddress b 					");
		query.append(" WHERE 			                        ");
		query.append("		a.groupId=b.groupId				    ");
		query.append(" AND  a.groupId=?			                ");
		query.append("						                    ");


		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupIpAddressList"+query, "GroupIpAddress.java", "GroupIpAddress", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupIpAddressList", "GroupIpAddress.java", "GroupIpAddress", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int modifyGroupIpAddress(ArrayList grpIpAddressInfo)
	{  
		ArrayList quries	                          = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              = null;
		ArrayList<Integer> paramTypes	              = null;
		StringBuffer updQry		                      = new StringBuffer();
		int insertResult		                      = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpIpAddressInfo.get(1));

		try
		{
			for(int x=1; x < grpIpAddressInfo.size(); x = x+5)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupIPAddress SET		");
				updQry.append("		isActive	= ? ,			");//3
				updQry.append("		updatedBy	= ? ,			");
				updQry.append("		updatedUlId	= ? ,			");
				updQry.append("		updatedDate	= " + currentdatetime + "		");	
				updQry.append("	WHERE 							");
				updQry.append("		groupId		  = ?			");//0
				updQry.append("	AND	hostAddress	  = ?		    ");//1
				updQry.append(" AND remark		  = ?			");//2
				
			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)grpIpAddressInfo.get(x+3));//isActive
				paramTypes.add(0);
				//params.add((String)grpIpAddressInfo.get(x+4));//updatedBy
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)grpIpAddressInfo.get(1));//groupId
				paramTypes.add(0);
				params.add((String)grpIpAddressInfo.get(x+1));//hostAddress
				paramTypes.add(0);
				params.add((String)grpIpAddressInfo.get(x+2));//remark
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

			}	

			try 
			{
				//Logger.log("modifyGroupIpAddress : "+grpIpAddressInfo.toString(), "Group.java", "Group", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpIpAddressInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupIpAddress", "Group.java", "Group", t, Logger.CRITICAL, (String)grpIpAddressInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupIpAddress", "Group.java", "Group", t, Logger.CRITICAL, (String)grpIpAddressInfo.get(1));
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
	
	public int addGroupParam(ArrayList groupInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupInfo.get(0));

		try
		{
				insQry.append(" INSERT INTO GroupParam(							");
				insQry.append("		groupId,									");  //0
				insQry.append("		header_uploadHeader,						"); //1
				insQry.append("		footer_uploadFooter,						"); //2
				insQry.append("		np_mainMenu_bgColor,						"); //3
				insQry.append("		np_mainMenu_ftColor,						"); //4
				insQry.append("		np_mainMenu_brColor,						"); //5
				insQry.append("		np_mainMenu_drColor,						"); //6
				insQry.append("		np_mainMenuActive_bgColor,					"); //7
				insQry.append("		np_mainMenuActive_ftColor,					"); //8
				insQry.append("		np_subMenu_bgColor,							"); //9
				insQry.append("		np_subMenu_ftColor,							"); //10
				insQry.append("		np_subMenu_brColor,							"); //11
				insQry.append("		np_smActive_ftColor,						"); //12
				insQry.append("		bc_pageTitle_ftColor,						"); //13
				insQry.append("		bc_formTable_ftColor,						"); //14
				insQry.append("		bc_formTable_brColor,						"); //15
				insQry.append("		bc_listTable_bgColor,						"); //16
				insQry.append("		bc_listTable_ftColor,						"); //17
				insQry.append("		bc_listTable_brColor,						"); //18
				insQry.append("		bc_header_bgColor,							"); //19
				insQry.append("		bc_header_ftColor,							"); //20
				insQry.append("		bc_subHeader_bgColor,					    "); //21
				insQry.append("		bc_subHeader_ftColor,						"); //22
				insQry.append("		bc_inner_bgColor,							"); //23
				insQry.append("		bc_inner_ftColor,							"); //24
				insQry.append("		bc_subInner_bgColor,						"); //25
				insQry.append("		bc_subInner_ftColor,						"); //26
				insQry.append("		bc_titleText_ftColor,						"); //27
				insQry.append("		bc_exRateText_ftColor,						"); //28
				insQry.append("		bc_legendText_ftColor,						"); //29
				insQry.append("		bc_note_ftColor,							"); //30
				insQry.append("		bc_errorText_ftColor,						"); //31
				insQry.append("		if_btn_if_ftColor,							"); //32
				insQry.append("		if_btn_if_brColor,							"); //33
				insQry.append("		if_btn_button1_ftColor,						"); //34
				insQry.append("		if_btn_button1_bgColor,						"); //35
				insQry.append("		if_btn_button2_ftColor,						"); //36
				insQry.append("		if_btn_button2_bgColor,					    "); //37
				insQry.append("		lnk_link1_ftColor,						    "); //38
				insQry.append("		lnk_link2_ftColor,							"); //39
				insQry.append("		lnk_link3_ftColor,							"); //40
				insQry.append("		lnk_link4_ftColor,							"); //41
				insQry.append("		lnk_link4_bgColor,							"); //42
				insQry.append("		lnk_link4_brColor,							"); //43
				insQry.append("		createdBy,									");
				insQry.append("		createdUlId,								");
				insQry.append("		createdDate 								");
				insQry.append("		 ) VALUES (									");
				insQry.append("		? , ? , ? ,? , ? , ?, ? , ? , ? ,? , ? , ?, ? , ? , ? ,? , ? , ?, ? , ? , ?,? , ? , ?, ? , ? , ? ,? , ? , ?, ? , ? , ? ,? , ? , ?, ? , ? , ? ,? , ? ,?,?,? ,?, ?, " + currentdatetime +") ");

				params.add((String)groupInfo.get(0));
				paramTypes.add(0);
				params.add((String)groupInfo.get(1));
				paramTypes.add(0);
				params.add((String)groupInfo.get(2));
				paramTypes.add(0);
				params.add((String)groupInfo.get(3));
				paramTypes.add(0);
				params.add((String)groupInfo.get(4));
				paramTypes.add(0);
				params.add((String)groupInfo.get(5));
				paramTypes.add(0);
				params.add((String)groupInfo.get(6));
				paramTypes.add(0);
				params.add((String)groupInfo.get(7));
				paramTypes.add(0);
				params.add((String)groupInfo.get(8));
				paramTypes.add(0);
				params.add((String)groupInfo.get(9));
				paramTypes.add(0);
				params.add((String)groupInfo.get(10));
				paramTypes.add(0);
				params.add((String)groupInfo.get(11));
				paramTypes.add(0);
				params.add((String)groupInfo.get(12));
				paramTypes.add(0);
				params.add((String)groupInfo.get(13));
				paramTypes.add(0);
				params.add((String)groupInfo.get(14));
				paramTypes.add(0);
				params.add((String)groupInfo.get(15));
				paramTypes.add(0);
				params.add((String)groupInfo.get(16));
				paramTypes.add(0);
				params.add((String)groupInfo.get(17));
				paramTypes.add(0);
				params.add((String)groupInfo.get(18));
				paramTypes.add(0);
				params.add((String)groupInfo.get(19));
				paramTypes.add(0);
				params.add((String)groupInfo.get(20));
				paramTypes.add(0);
				params.add((String)groupInfo.get(21));
				paramTypes.add(0);
				params.add((String)groupInfo.get(22));
				paramTypes.add(0);
				params.add((String)groupInfo.get(23));
				paramTypes.add(0);
				params.add((String)groupInfo.get(24));
				paramTypes.add(0);
				params.add((String)groupInfo.get(25));
				paramTypes.add(0);
				params.add((String)groupInfo.get(26));
				paramTypes.add(0);
				params.add((String)groupInfo.get(27));
				paramTypes.add(0);
				params.add((String)groupInfo.get(28));
				paramTypes.add(0);
				params.add((String)groupInfo.get(29));
				paramTypes.add(0);
				params.add((String)groupInfo.get(30));
				paramTypes.add(0);
				params.add((String)groupInfo.get(31));
				paramTypes.add(0);
				params.add((String)groupInfo.get(32));
				paramTypes.add(0);
				params.add((String)groupInfo.get(33));
				paramTypes.add(0);
				params.add((String)groupInfo.get(34));
				paramTypes.add(0);
				params.add((String)groupInfo.get(35));
				paramTypes.add(0);
				params.add((String)groupInfo.get(36));
				paramTypes.add(0);
				params.add((String)groupInfo.get(37));
				paramTypes.add(0);
				params.add((String)groupInfo.get(38));
				paramTypes.add(0);
				params.add((String)groupInfo.get(39));
				paramTypes.add(0);
				params.add((String)groupInfo.get(40));
				paramTypes.add(0);
				params.add((String)groupInfo.get(41));
				paramTypes.add(0);
				params.add((String)groupInfo.get(42));
				paramTypes.add(0);
				params.add((String)groupInfo.get(43));
				paramTypes.add(0);			
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addGroupParam : "+insQry.toString(), "Group.java", "Group", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)groupInfo.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroupParam", "Group.java", "Group", t, Logger.CRITICAL, (String)groupInfo.get(0));
					insertResult = -1;
				}
			}
				
		catch(Throwable t)
		{
			Logger.log("Error in addGroupParam", "Group.java", "Group", t, Logger.CRITICAL, (String)groupInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}

		return insertResult;
	}
	
	public ArrayList getGroupParamDetails(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT											");
		query.append("		groupId,									");  //0
		query.append("		header_uploadHeader,						"); //1
		query.append("		footer_uploadFooter,						"); //2
		query.append("		np_mainMenu_bgColor,						"); //3
		query.append("		np_mainMenu_ftColor,						"); //4
		query.append("		np_mainMenu_brColor,						"); //5
		query.append("		np_mainMenu_drColor,						"); //6
		query.append("		np_mainMenuActive_bgColor,					"); //7
		query.append("		np_mainMenuActive_ftColor,					"); //8
		query.append("		np_subMenu_bgColor,							"); //9
		query.append("		np_subMenu_ftColor,							"); //10
		query.append("		np_subMenu_brColor,							"); //11
		query.append("		np_smActive_ftColor,						"); //12
		query.append("		bc_pageTitle_ftColor,						"); //13
		query.append("		bc_formTable_ftColor,						"); //14
		query.append("		bc_formTable_brColor,						"); //15
		query.append("		bc_listTable_bgColor,						"); //16
		query.append("		bc_listTable_ftColor,						"); //17
		query.append("		bc_listTable_brColor,						"); //18
		query.append("		bc_header_bgColor,							"); //19
		query.append("		bc_header_ftColor,							"); //20
		query.append("		bc_subHeader_bgColor,					    "); //21
		query.append("		bc_subHeader_ftColor,						"); //22
		query.append("		bc_inner_bgColor,							"); //23
		query.append("		bc_inner_ftColor,							"); //24
		query.append("		bc_subInner_bgColor,						"); //25
		query.append("		bc_subInner_ftColor,						"); //26
		query.append("		bc_titleText_ftColor,						"); //27
		query.append("		bc_exRateText_ftColor,						"); //28
		query.append("		bc_legendText_ftColor,						"); //29
		query.append("		bc_note_ftColor,							"); //30
		query.append("		bc_errorText_ftColor,						"); //31
		query.append("		if_btn_if_ftColor,							"); //32
		query.append("		if_btn_if_brColor,							"); //33
		query.append("		if_btn_button1_ftColor,						"); //34
		query.append("		if_btn_button1_bgColor,						"); //35
		query.append("		if_btn_button2_ftColor,						"); //36
		query.append("		if_btn_button2_bgColor,					    "); //37
		query.append("		lnk_link1_ftColor,						    "); //38
		query.append("		lnk_link2_ftColor,							"); //39
		query.append("		lnk_link3_ftColor,							"); //40
		query.append("		lnk_link4_ftColor,							"); //41
		query.append("		lnk_link4_bgColor,							"); //42
		query.append("		lnk_link4_brColor							"); //43
		query.append(" FROM												");
		query.append("		GroupParam									");
		query.append(" WHERE											");
		query.append("		groupId = ?									");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupParamDetails"+query, "Group.java", "Group", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupParamDetails", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes = null;
			
		}
		return result;
	}
	
	public int modifyGroupParam(ArrayList groupParamData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupParamData.get(0));

		try
		{				
				updQry.append(" UPDATE	GroupParam  SET						");
				updQry.append("		header_uploadHeader			= ?,		");  
				updQry.append("		footer_uploadFooter			= ?,		");	 
				updQry.append("		np_mainMenu_bgColor			= ?,		"); 
				updQry.append("		np_mainMenu_ftColor			= ?,		"); 
				updQry.append("		np_mainMenu_brColor			= ?,		"); 
				updQry.append("		np_mainMenu_drColor			= ?,		"); 
				updQry.append("		np_mainMenuActive_bgColor	= ?,		"); 
				updQry.append("		np_mainMenuActive_ftColor	= ?,		");
				updQry.append("		np_subMenu_bgColor			= ?,		"); 
				updQry.append("		np_subMenu_ftColor			= ?,		"); 
				updQry.append("		np_subMenu_brColor			= ?,		"); 
				updQry.append("		np_smActive_ftColor			= ?,		"); 
				updQry.append("		bc_pageTitle_ftColor		= ?,		"); 
				updQry.append("		bc_formTable_ftColor		= ?,		"); 
				updQry.append("		bc_formTable_brColor		= ?,		"); 
				updQry.append("		bc_listTable_bgColor		= ?,		"); 
				updQry.append("		bc_listTable_ftColor		= ?,		"); 
				updQry.append("		bc_listTable_brColor		= ?,		"); 
				updQry.append("		bc_header_bgColor			= ?,		"); 
				updQry.append("		bc_header_ftColor			= ?,		"); 
				updQry.append("		bc_subHeader_bgColor		= ?,		"); 
				updQry.append("		bc_subHeader_ftColor		= ?,		"); 
				updQry.append("		bc_inner_bgColor			= ?,		"); 
				updQry.append("		bc_inner_ftColor			= ?,		"); 
				updQry.append("		bc_subInner_bgColor			= ?,		"); 
				updQry.append("		bc_subInner_ftColor			= ?,		"); 
				updQry.append("		bc_titleText_ftColor		= ?,		"); 
				updQry.append("		bc_exRateText_ftColor		= ?,		"); 
				updQry.append("		bc_legendText_ftColor		= ?,		"); 
				updQry.append("		bc_note_ftColor				= ?,		"); 
				updQry.append("		bc_errorText_ftColor		= ?,		"); 
				updQry.append("		if_btn_if_ftColor			= ?,		"); 
				updQry.append("		if_btn_if_brColor			= ?,		"); 
				updQry.append("		if_btn_button1_ftColor		= ?,		"); 
				updQry.append("		if_btn_button1_bgColor		= ?,		"); 
				updQry.append("		if_btn_button2_ftColor		= ?,		"); 
				updQry.append("		if_btn_button2_bgColor		= ?,		"); 
				updQry.append("		lnk_link1_ftColor			= ?,		"); 
				updQry.append("		lnk_link2_ftColor			= ?,		"); 
				updQry.append("		lnk_link3_ftColor			= ?,		"); 
				updQry.append("		lnk_link4_ftColor			= ?,		"); 
				updQry.append("		lnk_link4_bgColor			= ?,		"); 
				updQry.append("		lnk_link4_brColor			= ?,		"); 
				updQry.append("		updatedBy					= ?,		");
				updQry.append("		updatedUlId					= ?,		");
				updQry.append("		updatedDate	= "+currentdatetime+" ");

				updQry.append(" WHERE	groupId		= ?						"); 

				params.add((String)groupParamData.get(1));
				paramTypes.add(0);
				params.add((String)groupParamData.get(2));
				paramTypes.add(0);
				params.add((String)groupParamData.get(3));
				paramTypes.add(0);
				params.add((String)groupParamData.get(4));
				paramTypes.add(0);
				params.add((String)groupParamData.get(5));
				paramTypes.add(0);
				params.add((String)groupParamData.get(6));
				paramTypes.add(0);
				params.add((String)groupParamData.get(7));
				paramTypes.add(0);
				params.add((String)groupParamData.get(8));
				paramTypes.add(0);
				params.add((String)groupParamData.get(9));
				paramTypes.add(0);
				params.add((String)groupParamData.get(10));
				paramTypes.add(0);
				params.add((String)groupParamData.get(11));
				paramTypes.add(0);
				params.add((String)groupParamData.get(12));
				paramTypes.add(0);
				params.add((String)groupParamData.get(13));
				paramTypes.add(0);
				params.add((String)groupParamData.get(14));
				paramTypes.add(0);
				params.add((String)groupParamData.get(15));
				paramTypes.add(0);
				params.add((String)groupParamData.get(16));
				paramTypes.add(0);
				params.add((String)groupParamData.get(17));
				paramTypes.add(0);
				params.add((String)groupParamData.get(18));
				paramTypes.add(0);
				params.add((String)groupParamData.get(19));
				paramTypes.add(0);
				params.add((String)groupParamData.get(20));
				paramTypes.add(0);
				params.add((String)groupParamData.get(21));
				paramTypes.add(0);
				params.add((String)groupParamData.get(22));
				paramTypes.add(0);
				params.add((String)groupParamData.get(23));
				paramTypes.add(0);
				params.add((String)groupParamData.get(24));
				paramTypes.add(0);
				params.add((String)groupParamData.get(25));
				paramTypes.add(0);
				params.add((String)groupParamData.get(26));
				paramTypes.add(0);
				params.add((String)groupParamData.get(27));
				paramTypes.add(0);
				params.add((String)groupParamData.get(28));
				paramTypes.add(0);
				params.add((String)groupParamData.get(29));
				paramTypes.add(0);
				params.add((String)groupParamData.get(30));
				paramTypes.add(0);
				params.add((String)groupParamData.get(31));
				paramTypes.add(0);
				params.add((String)groupParamData.get(32));
				paramTypes.add(0);
				params.add((String)groupParamData.get(33));
				paramTypes.add(0);
				params.add((String)groupParamData.get(34));
				paramTypes.add(0);
				params.add((String)groupParamData.get(35));
				paramTypes.add(0);
				params.add((String)groupParamData.get(36));
				paramTypes.add(0);
				params.add((String)groupParamData.get(37));
				paramTypes.add(0);
				params.add((String)groupParamData.get(38));
				paramTypes.add(0);
				params.add((String)groupParamData.get(39));
				paramTypes.add(0);
				params.add((String)groupParamData.get(40));
				paramTypes.add(0);
				params.add((String)groupParamData.get(41));
				paramTypes.add(0);
				params.add((String)groupParamData.get(42));
				paramTypes.add(0);
				params.add((String)groupParamData.get(43));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
				params.add((String)groupParamData.get(0));
				paramTypes.add(0);

				//Logger.log("modifyGroupParam: "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)groupParamData.get(0));	
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupParam", "Group.java", "Group", t, Logger.CRITICAL,(String)groupParamData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry  	= null;
			params  	= null;
			paramTypes 	= null;
		}
		return updateResult;
	}
	
	public ArrayList getGroupContactDetails(String groupId,String contactId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		contactId,					");
		query.append("		groupId,					");
		query.append("		title,						");
		query.append("		firstName,					");
		query.append("		lastName,					");
		query.append("		officePhone,				");
		query.append("		mobile,						");
		query.append("		fax,						");
		query.append("		email,						");
		query.append("		mailingAddress1,			");
		query.append("		mailingAddress2,			");
		query.append("		mailingAddress3,			");
		query.append("		city,						");
		query.append("		state,						");
		query.append("		countryCode,				");
		query.append("		pin,						");
		query.append("		remarks,					");
		query.append("		designation,				");
		query.append("		decisionMakerFlag,			");
		query.append("		isActive					");
		query.append(" FROM								");
		query.append("		GroupContacts 				");
		query.append(" WHERE							");
		query.append("      groupId = ?				    ");
		query.append(" AND contactId=?				    ");
		

		params.add(groupId);
		paramTypes.add(0);
		params.add(contactId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupContactDetails"+query, "GroupContact.java", "GroupContact", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupContactDetails", "GroupContact.java", "GroupContact", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	/**
	 * This method provides functionality to selecting Contact id and Name data 
	 * 
	 */

	public ArrayList getContactList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT					");
		query.append("		contactId,			");
		query.append("		firstName			");
		query.append(" FROM						");
		query.append("		GroupContacts	 	");
		query.append(" ORDER BY					");
		query.append("		contactId			");

		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupContactDetails", "GroupContact.java", "GroupContact", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
	
	public int modifyGroupContact(ArrayList formData)
	{    
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList quries	            				= new ArrayList();
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer updQry 							= new StringBuffer();
		int updateResult 								= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(1));

		try
		{	
			
			int result = checkGroupContactExists((String)formData.get(1), (String)formData.get(3));

			if (result != -9)
			{

				updQry.append(" UPDATE	GroupContacts  SET							");
				updQry.append("			title					=?,					"); //3
				updQry.append("			firstName				=?,					"); //4
				updQry.append("			lastName				=?,					"); //5
				updQry.append("			officePhone				=?,					"); //6
				updQry.append("			mobile					=?,					"); //7
				updQry.append("			fax						=?,					"); //8
				updQry.append("			email					=?,					"); //9
				updQry.append("			mailingAddress1		    =?,					"); //10       
				updQry.append("			mailingAddress2			=?,					"); //11
				updQry.append("			mailingAddress3			=?,					"); //12
				updQry.append("			city					=?,					"); //13
				updQry.append("			state					=?,					"); //14
				updQry.append("			countryCode				=?,					"); //15
				updQry.append("			pin						=?,					"); //16
				updQry.append("			remarks					=?,					"); //17
				updQry.append("			designation				=?,					"); //18
				updQry.append("			decisionMakerFlag		=?,					"); //19
				updQry.append("			isActive				=?,					");//20
				updQry.append("			createdBy				=?,					"); //0
				updQry.append("			createdDate				=" + currentdatetime + ",			"); 
				updQry.append("			updatedBy				=?,					"); //0
				updQry.append("			updatedDate				=" + currentdatetime + "			"); 																
				updQry.append(" WHERE	groupId					=?					");   //1
				updQry.append(" AND	    contactId				=?					");  //2

				params.add((String)formData.get(3));//firstName
				paramTypes.add(0);
				params.add((String)formData.get(4));//lastName
				paramTypes.add(0);
				params.add((String)formData.get(5));//officePhone
				paramTypes.add(0);
				params.add((String)formData.get(6));//mobile
				paramTypes.add(0);
				params.add((String)formData.get(7));//fax
				paramTypes.add(0);
				params.add((String)formData.get(8));//email
				paramTypes.add(0);
				params.add((String)formData.get(9));//mailingAddress1
				paramTypes.add(0);
				params.add((String)formData.get(10));//mailingAddress2
				paramTypes.add(0);
				params.add((String)formData.get(11));//mailingAddress3
				paramTypes.add(0);
				params.add((String)formData.get(12));//city
				paramTypes.add(0);
				params.add((String)formData.get(13));//state
				paramTypes.add(0);
				params.add((String)formData.get(14));//countryCode
				paramTypes.add(0);
				params.add((String)formData.get(15));//pin
				paramTypes.add(0);
				params.add((String)formData.get(16));//remarks
				paramTypes.add(0);
				params.add((String)formData.get(17));//designation
				paramTypes.add(0);
				params.add((String)formData.get(18));//decisionMakerFlag
				paramTypes.add(0);
				params.add((String)formData.get(19));//decisionMakerFlag   Testing
				paramTypes.add(0);

				params.add((String)formData.get(20));//isActive
				paramTypes.add(0);

				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(1));//groupId
				paramTypes.add(0);
				params.add((String)formData.get(2));//contactId
				paramTypes.add(0);


				//Logger.log("modifyGroupContact: "+updQry.toString(), "UpdateContactDataQuries.java", "UpdateContactDataQuries", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry,params, paramTypes,(String)formData.get(1));	
				
				try 
				{
					updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)formData.get(1));
					
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroup", "GroupContacts.java", "GroupContacts", t, Logger.CRITICAL, (String)formData.get(1));
					updateResult = -1;
				}
			}
			else
			{
				updateResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroup", "GroupContacts.java", "GroupContacts", t, Logger.CRITICAL, (String)formData.get(1));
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


	public int checkGroupContactExists(String groupId, String firstName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupContacts WHERE upper(groupId) = upper( ? ) and firstName <> ?");

		params.add(groupId);
		paramTypes.add(0);
		params.add(firstName);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);	

			if(recordData != null && recordData.size() > 0)
			{	
				result = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupExists", "GroupContacts.java", "GroupContacts", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params 			= null;	
			paramTypes 		= null;
			recordData 		= null;
			selectRecordQry = null;
		}	

		return result;
	}
	
	public int addgroupBank(ArrayList groupBankData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupBankData.get(1));
		
		try
		{
			int result = checkGroupCountryCurrencyExists((String)groupBankData.get(1), (String)groupBankData.get(2), (String)groupBankData.get(3),(String)groupBankData.get(4));

			if (result != -9)
			{
		
			insQry.append(" INSERT INTO GroupBanks  (					");
			insQry.append("		groupId,								");//1 groupId
			insQry.append("		countryCode,							"); //2 countryCode
			insQry.append("		currencyCode,							");//3 currencyCode
			insQry.append("		bankId,									");//4 bankId 
			insQry.append("		bankCode,								");//5 bankCode
			insQry.append("		bankType,								");//6 bankType
			insQry.append("		isSponserBank,							");//7isSponserBank
			insQry.append("		receiveModeCode,						");//8 receiveModeCode
			insQry.append("		isSameBank,								");//9 isSameBank
			insQry.append("		bankcontactName,						"); //10 bankcontactName
			insQry.append("		designation,					        ");//11 designation
			insQry.append("		emailOfficial,						    ");//12emailOfficial
			insQry.append("		emailPersonal,							");//13 emailPersonal
			insQry.append("		bankAddress,							");//14 bankAddress
			insQry.append("		telNo,									");//15 telNo
			insQry.append("		mobile,									");//16 mobile
			insQry.append("		fax,									");//17 fax
			insQry.append("		accountHolder,							");//18 accountHolder
			insQry.append("		routingNumber,							");//19 routingNumber
			insQry.append("		accountNo,								");//20 accountNo
			insQry.append("		accountType,							");//21 accountType
			insQry.append("		isActive,								");//22 isACtive
			insQry.append("		createdBy,								");//23createdBy        
			insQry.append("		createdDate,							");//24 createdDate
			insQry.append("		uniqueFieldId1,							");//25 uniqueFieldId1
			insQry.append("		uniqueFieldId2,							");//26 uniqueFieldId2
			insQry.append("		uniqueFieldId3,							");//27 uniqueFieldId2
			insQry.append("		isIMPSReady,							");//28 isIMPSReady
			insQry.append("		minAccNumberLength,						");//29 minAccNumberLength
			insQry.append("		maxAccNumberLength,						");//30 maxAccNumberLength
			insQry.append("		branchCodeStartChar,					");//31 branchCodeStartChar
			insQry.append("		swiftCodeStartChar,						");//32 swiftCodeStartChar
			insQry.append("		accNoType)								");//33 accNoType
			insQry.append("	     VALUES ( ?, ?, ? , ?, ?,	?, ?, ?, ?, ?,	?,");
			insQry.append("		?, ?, ?, ?, ?,   ?, ?, ?, ?, ?,   ?, ?, " + currentdatetime + ",?, ?, ?, ?, ?, ? ,? ,? ,? )");

			params.add((String)groupBankData.get(1));//groupId
			paramTypes.add(0);
			params.add((String)groupBankData.get(2));//countryCode
			paramTypes.add(0);
			params.add((String)groupBankData.get(3));//CurrencyCode
			paramTypes.add(0);
			params.add((String)groupBankData.get(4));//bankId
			paramTypes.add(0);
			params.add((String)groupBankData.get(5));//bankCode
			paramTypes.add(0);
			params.add((String)groupBankData.get(6));//bankType
			paramTypes.add(0);
			params.add((String)groupBankData.get(7));//isSponserBank
			paramTypes.add(0);
			params.add((String)groupBankData.get(8));//receiveModeCode
			paramTypes.add(0);
			params.add((String)groupBankData.get(9));//isSameBank
			paramTypes.add(0);
			params.add((String)groupBankData.get(10));//bankcontactName
			paramTypes.add(0);
			params.add((String)groupBankData.get(11));//designation
			paramTypes.add(0);
			params.add((String)groupBankData.get(12));//emailOfficial
			paramTypes.add(0);
			params.add((String)groupBankData.get(13));//emailPersonal
			paramTypes.add(0);
			params.add((String)groupBankData.get(14));//bankAddress
			paramTypes.add(0);
			params.add((String)groupBankData.get(15));//telNo
			paramTypes.add(0);
			params.add((String)groupBankData.get(16));//mobile
			paramTypes.add(0);
			params.add((String)groupBankData.get(17));//fax
			paramTypes.add(0);
			params.add((String)groupBankData.get(18));//accountHolder
			paramTypes.add(0);
			params.add((String)groupBankData.get(19));//routingNumber
			paramTypes.add(0);
			params.add((String)groupBankData.get(20));//accountNo
			paramTypes.add(0);
			params.add((String)groupBankData.get(21));//accountType
			paramTypes.add(0);
			params.add("Y");//21 isActive
			paramTypes.add(0);
			params.add((String)groupBankData.get(0));//22 createdBy
			paramTypes.add(0);
			params.add((String)groupBankData.get(22));//uniqueFieldId1
			paramTypes.add(0);
			params.add((String)groupBankData.get(23));//uniqueFieldId2
			paramTypes.add(0);
			params.add((String)groupBankData.get(24));//uniqueFieldId3
			paramTypes.add(0);
			params.add((String)groupBankData.get(25));//isIMPSReady
			paramTypes.add(0);
			params.add((String)groupBankData.get(26));//minAccNumberLength
			paramTypes.add(0);
			params.add((String)groupBankData.get(27));//maxAccNumberLength
			paramTypes.add(0);
			params.add((String)groupBankData.get(28));//branchCodeStart
			paramTypes.add(0);
			params.add((String)groupBankData.get(29));//swiftCodeStart
			paramTypes.add(0);
			params.add((String)groupBankData.get(30));//accountType
			paramTypes.add(0);
			
			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)groupBankData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addgroupBank", "RGaddgroupBank.java", "addgroupBank", t, Logger.CRITICAL, (String)groupBankData.get(1));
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
			Logger.log("Error in addgroupBank", "addgroupBank.java", "addgroupBank", t, Logger.CRITICAL, (String)groupBankData.get(1));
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
	
	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode, String bankId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupBanks WHERE upper(groupId) = upper( ? ) and upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(bankId) = upper( ? ) ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(bankId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupBanksExists", "GroupBanks.java", "GroupBanks", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
	
	public ArrayList getGroupBankDetails(String groupId,String bankId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		groupId,					");//0
		query.append("		countryCode,				");//1
		query.append("		currencyCode,				");//2
		query.append("		bankId,						");//3
		query.append("		bankCode,					");//4
		query.append("		bankType,					");//5
		query.append("		isSponserBank,				");//5+1
		query.append("		receiveModeCode,			");//6
		query.append("		isSameBank,					");//7
		query.append("		bankcontactName,			");//8
		query.append("		designation,				");//9
		query.append("		emailOfficial,				");//10
		query.append("		emailPersonal,				");//11
		query.append("		bankAddress,				");//12
		query.append("		telNo,						");//13
		query.append("		mobile,						");//14
		query.append("		fax,						");//15
		query.append("		accountHolder,				");//16
		query.append("		routingNumber,				");//17
		query.append("		accountNo,					");//18
		query.append("		accountType,				");//19
		query.append("		isActive,					");//20
		query.append("		createdBy,					");//21
		query.append("		createdDate,				");//22
		query.append("		uniqueFieldId1,				");//23
		query.append("		uniqueFieldId2,				");//24
		query.append("		uniqueFieldId3,				");//25
		query.append("		isIMPSReady,				");//27
		query.append("		minAccNumberLength,			");//28
		query.append("		maxAccNumberLength,			");//29
		query.append("		branchCodeStartChar,		");//30
		query.append("		swiftCodeStartChar,			");//31
		query.append("		accNoType					");//32
		query.append(" FROM								");
		query.append("		GroupBanks 					");
		query.append(" WHERE							");
		query.append("      groupId		 = ?			");
		query.append(" AND  bankId		 = ?			");
		query.append(" AND countryCode	 = ?			");
			
		params.add(groupId);
		paramTypes.add(0);
		params.add(bankId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupBankDetails"+query, "GroupBank.java", "GroupBank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupBankDetails", "GroupBank.java", "GroupBank", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int modifyGroupBank(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
				updQry.append(" UPDATE	GroupBanks  SET							");
				updQry.append("			bankType					= ? ,		");//5							
				updQry.append("			isSponserBank				= ? ,		");//6
				updQry.append("			receiveModeCode				= ? ,		");//7
				updQry.append("			isSameBank					= ? ,		");//8
				updQry.append("			bankcontactName				= ? ,		");//9
				updQry.append("			designation					= ? ,		");//10
				updQry.append("			emailOfficial				= ? ,		");//11
				updQry.append("			emailPersonal				= ? ,		");//12
				updQry.append("			bankAddress					= ? ,		");//13
				updQry.append("			telNo						= ? ,		");//14
				updQry.append("			mobile						= ? ,		");//15
				updQry.append("			fax							= ? ,		");//16
				updQry.append("			accountHolder				= ? ,		");//17
				updQry.append("			routingNumber				= ? ,		");//18
				updQry.append("			accountNo					= ? ,		");//19
				updQry.append("			accountType					= ? ,		");//20
				updQry.append("			isActive					= ?, 		");//21
				updQry.append("			uniqueFieldId1			    = ?, 		");//22
				updQry.append("			uniqueFieldId2			    = ?, 		");//23
				updQry.append("			uniqueFieldId3			    = ?, 		");//24
				updQry.append("			isIMPSReady				    = ?,		");//25
				updQry.append("			minAccNumberLength			= ?, 		");//26
				updQry.append("			maxAccNumberLength			= ?, 		");//27
				updQry.append("			branchCodeStartChar			= ?,		");//28
				updQry.append("			swiftCodeStartChar			= ?,		");//29
				updQry.append("			accNoType			   		= ? 		");//30
				updQry.append(" WHERE	groupId						= ? 		");//1
				updQry.append(" AND	bankId							= ? 		");//2
				updQry.append(" AND	countryCode						= ? 		");//3

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)formData.get(4));
				paramTypes.add(0);
				params.add((String)formData.get(5));
				paramTypes.add(0);
				params.add((String)formData.get(6));
				paramTypes.add(0);
				params.add((String)formData.get(7));
				paramTypes.add(0);
				params.add((String)formData.get(8));
				paramTypes.add(0);
				params.add((String)formData.get(9));
				paramTypes.add(0);
				params.add((String)formData.get(10));
				paramTypes.add(0);
				params.add((String)formData.get(11));
				paramTypes.add(0);
				params.add((String)formData.get(12));
				paramTypes.add(0);
				params.add((String)formData.get(13));
				paramTypes.add(0);
				params.add((String)formData.get(14));
				paramTypes.add(0);
				params.add((String)formData.get(15));
				paramTypes.add(0);
				params.add((String)formData.get(16));
				paramTypes.add(0);
				params.add((String)formData.get(17));
				paramTypes.add(0);
				params.add((String)formData.get(18));
				paramTypes.add(0);
				params.add((String)formData.get(19));
				paramTypes.add(0);
				params.add((String)formData.get(20));
				paramTypes.add(0);
				params.add((String)formData.get(21));
				paramTypes.add(0);
				params.add((String)formData.get(22));
				paramTypes.add(0);
				params.add((String)formData.get(23));
				paramTypes.add(0);
				params.add((String)formData.get(24));
				paramTypes.add(0);
				params.add((String)formData.get(25));
				paramTypes.add(0);
				params.add((String)formData.get(26));
				paramTypes.add(0);
				params.add((String)formData.get(27));
				paramTypes.add(0);
				params.add((String)formData.get(28));
				paramTypes.add(0);
				params.add((String)formData.get(29));
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add((String)formData.get(3));
				paramTypes.add(0);

				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)formData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroup", "GroupContacts.java", "GroupContacts", t, Logger.CRITICAL, (String)formData.get(1));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupBank", "Group.java", "Group", t, Logger.CRITICAL, (String)formData.get(1));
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
	
	public ArrayList LoadGroupIdOnStartUp(String groupId)
	{
		ArrayList result   = new ArrayList();
		ArrayList groupIds = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		groupName			");
		query.append(" FROM						");
		query.append("		GroupMaster			");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY 				");
		query.append("		groupName			");
		
		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in LoadGroupIdOnStartUp", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		for (int i = 0; i < result.size(); i++) {
			String [] temp = (String [])result.get(i);
			groupIds.add(temp[0]);
		}

		return groupIds;
	}
	
	public String getLogs(String fileType, String logDate, String[] wordArr, String groupId, String selGrpLogFlag)
	{
		String line = "", line1 = "";

		//String appFilePath = EnvProperties.getValue("LOGPATH",groupId) + fileType + Integer.parseInt(logDate.split("-")[0]) + "-" + Integer.parseInt(logDate.split("-")[1]) + "-" + Integer.parseInt(logDate.split("-")[2]) + ".txt";
		String appFilePath = "";
		
		if("N".equals(selGrpLogFlag))
		{
			appFilePath = EnvProperties.getValue("LOGPATH") + fileType + Integer.parseInt(logDate.split("-")[0]) + "-" + Integer.parseInt(logDate.split("-")[1]) + "-" + Integer.parseInt(logDate.split("-")[2]) + ".txt";
		}
		else
		{
			appFilePath = EnvProperties.getValue("LOGPATH",groupId) + fileType + Integer.parseInt(logDate.split("-")[0]) + "-" + Integer.parseInt(logDate.split("-")[1]) + "-" + Integer.parseInt(logDate.split("-")[2]) + ".txt";
		}
		
		
		File file = new File(appFilePath);

		try
		{
			if(file.exists())
			{
				BufferedReader br = new BufferedReader(new FileReader(file));
				
				while((line = br.readLine())!= null)
				{
					for(String s : wordArr)
					{
						if((line.toUpperCase()).contains(s.toUpperCase()))
						{
							int lineLen = line.length();
							line = "";
							for(int i=0; i<lineLen; i++)
								line += "*";
						}
					}
					
					line1 = line1 + "\r\n" + line;
				}
				br.close();
				br = null;
				//line1 = line1.replaceAll("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!","\r\n"+"\r\n");	
			}
			else
			{
				line1 = "File Not Found";
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLogs()", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}

		return line1;
	}
	
	public String getRepositoryLogs(String fileType, String logDate, String[] wordArr, String groupId)
	{
			String line = "";
			String line1 = "";
			String filePath = "";

			String appFilePath = EnvProperties.getValue("LOGPATH") + fileType + Integer.parseInt(logDate.split("-")[0]) + "-" + Integer.parseInt(logDate.split("-")[1]) + "-" + Integer.parseInt(logDate.split("-")[2]) + ".txt";

			for(int j = 0; ;j++)
			{
				if(j == 0)
				{
					filePath = appFilePath;
				}
				else
				{
					filePath = EnvProperties.getValue("LOGPATH") + fileType + Integer.parseInt(logDate.split("-")[0]) + "-" + Integer.parseInt(logDate.split("-")[1]) + "-" + Integer.parseInt(logDate.split("-")[2]) +"_"+ j +".txt";
				}
				File file = new File(filePath);

				try
				{
					if(file.exists())
					{
						BufferedReader br = new BufferedReader(new FileReader(file));
				
						while((line = br.readLine())!= null)
						{
							for(String s : wordArr)
							{
								if((line.toUpperCase()).contains(s.toUpperCase()))
								{
									int lineLen = line.length();
									line = "";
									for(int i=0; i<lineLen; i++)
										line += "*";
								}
							}
							line1 = line1 + "\r\n" + line;
						}
						br.close();
						br = null;
					}
					else
					{
						break;
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in getLogs()", "Group.java", "Group", t, Logger.CRITICAL, groupId);
				}
			}
			return line1;
	}
	
	public ArrayList getGroupServiceList(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append(" 		groupId,			");//0
		query.append(" 		mailFlag,			");//1
		query.append(" 		smsFlag,			");//2
		query.append(" 		remark,				");//3
		query.append(" 		riskScoreEnable,	");//4
		query.append(" 		limitResetFY, 		");//5
		query.append("		FerExpiryDays,		");//6
		query.append("		TxnTimedOutDays,	");//7
		query.append("		roundingOption,		");//8
		query.append("		beneMaxCount,		");//9
		query.append("		sendAccountMaxCount,		");//10
		query.append("		transactionMaxCount,		");//11
		query.append("		profileUpdateBeneDiff,		");//12
		query.append("		profileUpdateAccDiff,		");//13
		query.append("		profileUpdateTxnDiff,		");//14
		query.append("		newBeneCoolingPeriod,		");//15
		query.append("		otpExpiryTime,				");//16
		query.append("		liverate,					");//17
		query.append("		limitApplicableOn,			");//18
		query.append("		otpNoofAttempts	,			");//19
		query.append("		dealBookingFlag,			");//20
		query.append("		nameMatchPerc,				");//21
		query.append("		splitIMPSFlag,				");//22
		query.append("		senderMaxAgeCheck,			");//23		
		query.append("		reKycPeriod,				");//24	
		query.append("		credenceTicketExpiry,		");//25
		query.append("		exchnageRateDecimals,		");//26
		query.append("		destAmtDecimals,			");//27
		query.append("		sendAmtRoundingOption,		");//28
		query.append("		sendAmtDecimals	,			");//29
		query.append("		achVeriNoOfAttempts,		");//30
		query.append("		txnCoolingTime,				");//31
		query.append("		twoFactoForLogin,			");//32
		query.append("		resendOTPcoolingTime,		");//33
		query.append("		txnInitTime,				");//34
		query.append("		otpResendCount,				");//35
		query.append("		adminUserMaxCount,			");//36
		query.append("		branchMaxCount,				");//37
		query.append("		exRateRoundingOption,		");//38
		query.append("		isAmlActive,				");//39
		query.append("		limitWithFee,				");//40
		query.append("		isMCBTxnEnabled,			");//41
		query.append("		txnComplianceCheck,			");//42
		query.append("		limitonOccupation,			");//43
		query.append("		senderNameMatchPerc	,		");//44
		query.append("		splitTxnAmt	,				");//45
		query.append("		NEFTAccNo					");//46
		query.append(" FROM 							");
		query.append(" 		GroupServices 				");	
		query.append(" WHERE 							");
		query.append(" 	groupId        = ?				");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("In getGroupServiceList"+query+"\n params: "+params, "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceList", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public ArrayList getGroupServiceCorridorList(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			query.append(" SELECT							");
			query.append(" 		a.sendCurrencyCode,			");//0
			query.append(" 		a.recvCurrencyCode,			");//1
			query.append(" 		a.liverate,					");//2
			query.append(" 		a.dealBookingFlag			");//3
			query.append(" FROM 							");
			query.append(" 		GroupServicesCorridor a		");	
			query.append(" WHERE 							");
			query.append(" 		a.groupId        = ?		");
			query.append("  AND	a.isActive       = 'Y'		");
			
			params.add(groupId);
			paramTypes.add(0);
		
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceCorridorList", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}
		return result;
	}
	
	public double getNameMatchPercentage(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		double matchPercentage 			= 100.0;

		query.append(" SELECT					");
		query.append(" 		groupId,			");//0
		query.append(" 		nameMatchPerc		");//1
		query.append(" FROM 					");
		query.append(" 		GroupServices 		");	
		query.append(" WHERE 					");
		query.append(" 		groupId        = ?	");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("Error in getNameMatchPercentage"+query+"\n params: "+params, "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNameMatchPercentage", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}
		
		if(result != null && result.size() > 0)
		{
			matchPercentage =  Double.parseDouble("" + (((String[]) result.get(0)))[1]);
		}

		return matchPercentage;
	}
	
	public double getTxnNameMatchPercentage(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		double matchPercentage 			= 100.0;

		query.append(" SELECT					");
		query.append(" 		groupId,			");//0
		query.append(" 		TxnNameMatchPerc	");//1
		query.append(" FROM 					");
		query.append(" 		GroupServices 		");	
		query.append(" WHERE 					");
		query.append(" 		groupId        = ?	");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("Error in getNameMatchPercentage"+query+"\n params: "+params, "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnNameMatchPercentage", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}
		
		if(result != null && result.size() > 0)
		{
			matchPercentage =  Double.parseDouble("" + (((String[]) result.get(0)))[1]);
		}

		return matchPercentage;
	}
	
	public ArrayList getBannerList(String groupId, String countryCode, String position)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		//String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		 // Format the current date and time
	    String currentDatetime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());

		query.append(" SELECT					");
		query.append(" 		countryCode,		");
		query.append(" 		filepath,			");
		query.append(" 		header,				");
		query.append(" 		subHeader,			");
		query.append(" 		bannerDesc,			");
		query.append(" 		displayOrder, 		");
		query.append("		positionId			");
		query.append(" FROM 					");
		query.append(" 		BannerDtls	 		");	
		query.append(" WHERE 					");
		query.append(" 		groupId        = ?	");
		query.append(" AND ? between startDate and endDate	");
		query.append(" AND isActive 	= 'Y'	");
		query.append(" AND recordStatus	= 'A'	");
		query.append(" AND countryCode 	=  ?	");		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(currentDatetime);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		
		if(!"".equals(position))
		{
			query.append(" AND positionId	=  ?	");
			
			params.add(position);
			paramTypes.add(0);		
		}
		
		query.append(" ORDER BY displayOrder ASC	");	
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("getBannerList"+query+"\n params: "+params + " result " + result.size(), "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBannerList", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}	
	
	public ArrayList getTickerData(String groupId, String countryCode, String position)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		query.append(" SELECT					");
		query.append(" 		countryCode,		");
		query.append(" 		message,			");
		query.append("		positionId,			");
		query.append("		createdDate,		");
		query.append("		startDate,			");
		query.append("		subject,			");
		query.append("		groupId				");
		
		if("RXM".equals(groupId))	
			query.append("		,messageType	");
		
		query.append(" FROM 					");
		query.append(" 		HolidayMessage 		");	
		query.append(" WHERE 					");
		query.append(" 		groupId        = ?	");
		query.append(" AND " + currentdatetime + " between startDate and endDate	");
		query.append(" AND isActive 	= 'Y'	");
		query.append(" AND recordStatus = 'A'	");
		query.append(" AND countryCode 	=  ?	");		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		
		if(!"".equals(position))
		{
			query.append(" AND positionId	=  ?	");
			
			params.add(position);
			paramTypes.add(0);		
		}
		
		query.append(" ORDER BY createdDate desc	");
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("getBannerList"+query+"\n params: "+params + " result " + result.size(), "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBannerList", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public ArrayList getTickerData(String groupId, String countryCode, String position,String recvCountryCode)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		query.append(" SELECT						");
		query.append(" 		a.countryCode,			");
		query.append(" 		a.message,				");
		query.append("		a.positionId,			");
		query.append("		a.createdDate,			");
		query.append("		a.startDate,			");
		query.append("		a.subject,				");
		query.append("		a.groupId				");
		query.append(" FROM 						");
		query.append(" 		HolidayMessage a 		");	
		query.append(" WHERE 						");
		query.append(" 		a.groupId        = ?	");
		query.append(" AND " + currentdatetime + " between startDate and endDate	");
		query.append(" AND a.isActive 	= 'Y'		");
		query.append(" AND a.recordStatus = 'A'		");
		query.append(" AND a.countryCode in (?,'ALL')		");
		query.append(" AND a.recvCountryCode in (?,'ALL')	");
		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);	
		
		if(!"".equals(position))
		{
			query.append(" AND a. positionId	=  ?	");
			
			params.add(position);
			paramTypes.add(0);		
		}
		
		query.append(" and (a.sendingto = 'ALL' or a.sendingto is null) ");
		query.append(" ORDER BY  a.createdDate desc	");
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getTickerData"+query+"\n params: "+params + " result " + result.size(), "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTickerData", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public ArrayList getUserTickerData(String groupId, String countryCode, String position,String recvCountryCode,String userId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		query.append(" SELECT						");
		query.append(" 		b.countryCode,			");
		query.append(" 		b.message,				");
		query.append("		b.positionId,			");
		query.append("		b.createdDate,			");
		query.append("		b.startDate,			");
		query.append("		b.subject,				");
		query.append("		b.groupId				");
		query.append(" FROM 						");
		query.append(" 	notificationBulkMaster a LEFT JOIN HolidayMessage b ON a.holidayMsgid = b.holidayMsgid AND a.groupId = b.groupId	");	
		query.append(" WHERE 						");
		query.append(" 		a.groupId        = ?	");
		query.append(" AND " + currentdatetime + " between b.startDate and b.endDate	");
		query.append(" AND b.isActive 	= 'Y'		");
		query.append(" AND b.recordStatus = 'A'		");
		query.append(" AND b.countryCode in (?,'ALL')		");
		query.append(" AND b.recvCountryCode in (?,'ALL')	");
				
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);	
		
		if(!"".equals(position))
		{
			query.append(" AND b. positionId	=  ?	");
			
			params.add(position);
			paramTypes.add(0);		
		}
				
		if(!"".equals(userId))
		{
			query.append(" AND a.loginId	=  ?	");
			
			params.add(userId);
			paramTypes.add(0);		
		}
		
		query.append(" AND (b.sendingto = 'INDIVIDUAL') ");
		query.append(" ORDER BY  a.createdDate desc	");
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getUserTickerData :"+query+"\n params: "+params + " result " + result.size(), "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserTickerData()", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public ArrayList getOTPData(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry				= new StringBuffer();
		ArrayList result				= new ArrayList();

		try
		{
			selQry.append(" SELECT				");
			selQry.append(" 	refId,			");	
			selQry.append(" 	otp,			");	//1
			selQry.append(" 	validUpto,		");	//2
			selQry.append(" 	noofattempt,	");//3
			selQry.append(" 	status,			");//4
			selQry.append(" 	smsMail_id,		");//5
			selQry.append(" 	send_flag,		");//6
			selQry.append(" 	a.createdDate,	");//7
			selQry.append(" 	send_date,		");//8
			selQry.append(" 	a.userid,		");//9
			
			if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
				selQry.append(" 	case when a.mobileno != '' then a.mobileNo else b.mobile end,		");//10
				selQry.append(" 	case when a.emailid != '' then a.emailid else b.emailId end			");//11
			} else {
				selQry.append(" 	case when TRIM (a.mobileno) IS NOT NULL then a.mobileNo else b.mobile end,		");//10
				selQry.append(" 	case when TRIM (a.emailid) IS NOT NULL then a.emailid else b.emailId end		");//11
			}
			
			
			selQry.append(" FROM				");
			selQry.append(" 	 otp_pool a left join userMaster b on a.groupId=b.groupId and a.userId = b.userId	");	
			selQry.append(" WHERE				");	
			selQry.append(" 	a.groupId = ?		");	
			
			if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
			{
				selQry.append(" AND	a.createdDate > dateadd(MINUTE,-120,GETDATE())	");
			}
			else 
			{
				selQry.append(" AND a.createdDate > NOW() - INTERVAL '120 minutes' ");
			}
		
		
			selQry.append(" ORDER BY a.createdDate DESC	");

			params.add(groupId); // grpId
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
				
				Logger.log("getARMData selQry: " + selQry + "\n params : " + params + "\n result : " + result.size(), "otpReport.java", "otpReport", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Exception in getARMData inner ", "otpReport.java", "otpReport", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Exception in getARMData outer ", "otpReport.java", "otpReport", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selQry 		= null;
		}
		
		RGUtil.decryptRowData(result, 1, 10 ,11);
		
		return result;
	}
	
	public String getSqlDate(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		String strDate = "";

		try
		{
			selQry.append(" SELECT				");
			selQry.append(" 	GETDATE()		");	
			
			try 
			{
				result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
				
				//Logger.log("getSqlDate selQry: " + selQry + "\n params : " + params + "\n result : " + result.size(), "Group.java", "Group", null, Logger.INFO);
				
				if(result != null && result.size() > 0)
				{	
					String [] temp	= (String [])result.get(0);
					
					strDate = temp[0] == null ? "" : temp[0];
				}
			
			}
			catch (Throwable t) 
			{
				Logger.log("Exception in getSqlDate inner ", "Group.java", "Group", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Exception in getSqlDate outer ", "Group.java", "Group", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selQry 		= null;
		}
		
		return strDate;
	}

	public String getChannelName(String groupId, String channelId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String channelName				= "";

		query.append(" SELECT						");
		query.append("		channelId,				");//0
		query.append("		subChannelId			");//1
		query.append(" FROM							");
		query.append("		SubChannel 				");
		query.append(" WHERE						");
		query.append("		subChannelId = ?		");
		query.append(" AND	isActive = 'Y'			");

		params.add(channelId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query, "Group.java", "Group", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getChannelName", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		if(null != result && result.size() > 0)
		{
			String temp[] = (String[])result.get(0);
			channelName = temp[0] == null ? "" : temp[0];
		}

		return channelName;
	}
	
	public HashMap<String, String> getApiPropDetails(String groupId, String apiname) {
		SQLRepository repository		= new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		HashMap<String,String> propMap	= new HashMap<>();
		
		try
		{
			query.append(" SELECT                        			");
			query.append("		b.propName,			 				");//0
			query.append("		b.propVal,			 				");//1
			query.append("		b.isConnProperty,		         	");//2
			query.append("		b.isConstant	         			");//3
			query.append(" FROM							 			");
			query.append("		Integrations a, IntegrationPropDtls b	");
			query.append(" WHERE					     			");
			query.append("		a.groupId = ?	         			");
			query.append("	AND	a.apiName = ?	         			");
			query.append("	AND	a.intgId = b.intgId		         	");
			query.append("	AND	a.isActive = 'Y'	         		");
			query.append("	AND	b.isActive = 'Y'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(apiname.toUpperCase());
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getApiPropDetails", "Group.java", "verifyCaptchaToken", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		RGUtil.decryptRowData(result ,1);
		
		if(null != result && result.size() > 0)
		{
			for(int i=0; i<result.size(); i++)
			{
				String temp[] = (String[]) result.get(i);
				String propName = "", propValue = "";
				propName 	= (temp[0] == null ? "" : temp[0]);
				propValue 	= (temp[1] == null ? "" : temp[1]);
				
				propMap.put(propName, propValue);
			}
		}
		
		return propMap;
	}
	
	// URL: https://www.google.com/recaptcha/api/siteverify METHOD: POST
	public ArrayList verifyCatpchaToken(ArrayList captchaData) 
	{
		String apiname = "VERIFY_CAPTCHA_TOKEN", callerFileName = "Group.java", fileName = "verifyCaptchaToken", res = "", status = "", serverSecretKey = "", readTimeOut = "", connectionTimeOut = "";
		ArrayList respList = new ArrayList<>();
		
		String groupId = (String) captchaData.get(0);
		
		APIHandler api = new APIHandler(groupId, apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, callerFileName, fileName, null, Logger.INFO, groupId);
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = getApiPropDetails(groupId, apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() , callerFileName, fileName, t, Logger.CRITICAL, groupId);
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				serverSecretKey		= propMap.get("serverSecretKey")	== null ? "" : propMap.get("serverSecretKey");
				readTimeOut			= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() , callerFileName, fileName, null, Logger.INFO, groupId);
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut, callerFileName, fileName,  null, Logger.INFO, groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set request parameters - set in admin pannel
			// secret	Required. The shared key between your site and reCAPTCHA.
			// response	Required. The user response token provided by the reCAPTCHA client-side integration on your site.
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), serverSecretKey, (String) captchaData.get(1)));
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			// reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			 
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), callerFileName, fileName, null, Logger.INFO,groupId);
			
			/*
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(serverSecretKey);
			reqValueList.add((String) captchaData.get(1));
			reqValueList.add("");
			 
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), callerFileName, fileName, null, Logger.INFO,groupId);
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", callerFileName, fileName, null, Logger.INFO,groupId);
			*/
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(),  callerFileName, fileName, null, Logger.INFO,groupId);	
			}
			 
			if(null != res && !"".equals(res))
			{
				try
				{
					TransferRequestJSONParser trjsonp = new TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap!=null && tempRespMap.containsKey("success") && tempRespMap.get("success").equals("true"))
					{
						status = "S";
						respList.add(status);
						respList.add((String)tempRespMap.get("challenge_ts") == null ? "" : (String)tempRespMap.get("challenge_ts"));
						respList.add((String)tempRespMap.get("hostname") == null ? "" : (String)tempRespMap.get("hostname"));
						respList.add((String)tempRespMap.get("error-codes") == null ? "" : (String)tempRespMap.get("error-codes"));
					}
					else
					{
						status = "F";
						respList.add(status);
						respList.add((String)tempRespMap.get("error-codes") == null ? "" : (String)tempRespMap.get("error-codes"));
					 
					}					
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, callerFileName, fileName, t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				status = "F";
				respList.add(status);
			}
		}
		else
		{
			status = "F";
			respList.add(status);
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , callerFileName, fileName, null, Logger.INFO,groupId);
		}
		
		return respList;
	}

	public double getRelationShipNameMatchPercentage(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		double matchPercentage 			= 100.0;

		query.append(" SELECT					");
		query.append(" 		groupId,			");//0
		query.append(" 		RelMatchPerc		");//1
		query.append(" FROM 					");
		query.append(" 		GroupServices 		");	
		query.append(" WHERE 					");
		query.append(" 		groupId        = ?	");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("Error in getNameMatchPercentage"+query+"\n params: "+params, "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRelationShipNameMatchPercentage", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}
		
		if(result != null && result.size() > 0)
		{
			matchPercentage =  Double.parseDouble("" + (((String[]) result.get(0)))[1]);
		}

		return matchPercentage;
	}
	
	public String getLimitResetFlag(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String limitResetFY 			= "N";

		query.append(" SELECT					");
		query.append(" 		limitResetFY		");//0
		query.append(" FROM 					");
		query.append(" 		GroupServices 		");	
		query.append(" WHERE 					");
		query.append(" 		groupId        = ?	");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLimitResetFlag", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}
		
		if(result != null && result.size() > 0)
		{
			limitResetFY =  ((String[]) result.get(0))[0];
		}

		return limitResetFY;
	}

	public ArrayList<String[]> getForceUpdate(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList<String[]> result		= new ArrayList<String[]>();		

		query.append(" SELECT							");
		query.append("		groupId,					");
		query.append("		iosVersion,					");//1
		query.append("		isIOSForceUpdate,			");//2
		query.append("		androidVersion,				");//3
		query.append("		isAndroidForceUpdate		");//4
		query.append(" FROM								");
		query.append("		GroupApplicationMaster 		");
		query.append(" WHERE							");
		query.append("      groupId = ?				    ");
		query.append(" AND  isactive = 'Y'				 ");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			Logger.log("getForceUpdate"+query, "Group.java", "Group", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getForceUpdate", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnCount(String groupId, String dateFrom, String dateTo)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT CAST(MONTH(a.bookingDate) AS VARCHAR(2)) + '-' + CAST(YEAR(a.bookingDate) AS VARCHAR(4)) AS bkmnth,	   ");
		query.append(" 		C.description,				");
		query.append(" 		count(a.rgtn) Totalcnt,		");
		query.append(" 		sum(sendAmount)				");
		query.append(" FROM 							");
		query.append(" 		Transactions a,	 			");	
		query.append(" 		TransactionStatusDetails b,	");	
		query.append(" 		Status C 					");	
		query.append(" WHERE 							");
		query.append(" 		 a.rgtn = b.rgtn			");
		query.append(" AND a.sendGroupId IN (?)		");
		query.append(" AND b.statusCode=C.statusCode	");
		query.append(" AND a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00', 104) AND CONVERT(datetime, ? + ' 23:59', 104)			");
		query.append(" GROUP BY CAST(MONTH(a.bookingDate) AS VARCHAR(2)) + '-' + CAST(YEAR(a.bookingDate) AS VARCHAR(4)),C.description	");		
		query.append(" ORDER BY CAST(MONTH(a.bookingDate) AS VARCHAR(2)) + '-' + CAST(YEAR(a.bookingDate) AS VARCHAR(4))				");		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(dateFrom);
		paramTypes.add(0);
		params.add(dateTo);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("getBannerList"+query+"\n params: "+params + " result " + result.size(), "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBannerList", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}

	public ArrayList getGroupServiceList(String groupId, String loginId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("      SELECT							");
		query.append(" 		a.groupId,					");//0
		query.append(" 		a.mailFlag,					");//1
		query.append(" 		a.smsFlag,					");//2
		query.append(" 		a.remark,						");//3
		query.append(" 		a.riskScoreEnable,			");//4
		query.append(" 		a.limitResetFY, 				");//5
		query.append("		a.FerExpiryDays,				");//6
		query.append("		a.TxnTimedOutDays,			");//7
		query.append("		a.roundingOption,				");//8
		query.append("		a.beneMaxCount,				");//9
		query.append("		a.sendAccountMaxCount,		");//10
		query.append("		a.transactionMaxCount,		");//11
		query.append("		a.profileUpdateBeneDiff,		");//12
		query.append("		a.profileUpdateAccDiff,		");//13
		query.append("		a.profileUpdateTxnDiff,		");//14
		query.append("		a.newBeneCoolingPeriod,		");//15
		query.append("		a.otpExpiryTime,				");//16
		query.append("		a.liverate,					");//17
		query.append("		a.limitApplicableOn,			");//18
		query.append("		a.otpNoofAttempts	,			");//19
		query.append("		a.dealBookingFlag,			");//20
		query.append("		a.nameMatchPerc,				");//21
		query.append("		a.splitIMPSFlag,				");//22
		query.append("		a.senderMaxAgeCheck,			");//23
		query.append("		a.reKycPeriod,				");//24
		query.append("		a.credenceTicketExpiry,		");//25
		query.append("		a.exchnageRateDecimals,		");//26
		query.append("		a.destAmtDecimals,			");//27
		query.append("		a.sendAmtRoundingOption,		");//28
		query.append("		a.sendAmtDecimals	,			");//29
		query.append("		a.achVeriNoOfAttempts,		");//30
		query.append("		a.txnCoolingTime,				");//31
		query.append("		b.twoFactoForLogin,			");//32
		query.append("		a.resendOTPcoolingTime,		");//33
		query.append("		a.txnInitTime,				");//34
		query.append("		a.otpResendCount,				");//35
		query.append("		a.adminUserMaxCount,			");//36
		query.append("		a.branchMaxCount,				");//37
		query.append("		a.exRateRoundingOption,		");//38
		query.append("		a.isAmlActive,				");//39
		query.append("		a.limitWithFee,				");//40
		query.append("		a.isMCBTxnEnabled,			");//41
		query.append("		a.txnComplianceCheck,			");//42
		query.append("		a.limitonOccupation,			");//43
		query.append("		a.twoFactoForLogin			");//44
		query.append(" FROM 							");
		query.append(" 		GroupServices 	 a, UserMaster b					");
		query.append(" WHERE 							");
		query.append(" 	a.groupId= b.groupId and			");
		query.append(" a.groupId        = ?	and			");
		query.append(" 	 b.LoginId=?						");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("In getGroupServiceList"+query+"\n params: "+params, "Group.java", "Group", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceList", "Group.java", "Group", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
}