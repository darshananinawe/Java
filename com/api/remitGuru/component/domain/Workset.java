/*
 * @(#)Workset.java	16-Mar-2012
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
*  Class Name:			Workset

*  Class Description:	This class use to manage Role details.

*  Methods List:         
  
  
    public int addWorkset(ArrayList worksetInfo);
	
	public int checkWorksetExists(String worksetName);
	
	public ArrayList getWorksetsList();
	
	public ArrayList getActiveWorksetsList();

	public ArrayList getWorksetDetails(String worksetId);

	public int modifyWorkset(ArrayList formData);

	public int checkWorksetExists(String worksetName, String worksetId);
	
	public int deleteWorkset(String worksetId);	
	
	public int mapWorksetToRole(ArrayList worksetData, String roleId);
	
	public ArrayList getWorksetsForRole(String roleId, String groupId);
	
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addWorkseteAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Shankar
*/

public class Workset implements Serializable {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;

	/**
	 *	Default no parameter constructor
	 */

	public Workset()
	{
		repository = new SQLRepository();
	}

	/**
	 * This method provides functionality to insert the table workset_mst
	 * 
	 */

	public int addWorkset(ArrayList worksetInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)worksetInfo.get(2));
		
		try
		{
			int result = checkWorksetExists((String)worksetInfo.get(0), (String)worksetInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO workset_mst (	");
				insQry.append("		worksetName,			");
				insQry.append("		worksetDesc,			");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,				");
				insQry.append("		createdUlId,				");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ?, 'Y', ?, ?,  " + currentdatetime + " )");

				params.add((String)worksetInfo.get(0));
				paramTypes.add(0);
				params.add((String)worksetInfo.get(1));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addWorkset : "+insQry.toString(), "Workset.java", "Workset", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)worksetInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addWorkset", "Workset.java", "Workset", t, Logger.CRITICAL,(String)worksetInfo.get(2));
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
			Logger.log("Error in addWorkset", "Workset.java", "Workset", t, Logger.CRITICAL,(String)worksetInfo.get(2));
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

	public int checkWorksetExists(String worksetName, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT worksetName FROM workset_mst WHERE upper(worksetName) = upper( ? )");

		params.add(worksetName);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkWorksetExists : "+selectRecordQry.toString(), "Workset.java", "Workset", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkWorksetExists", "Workset.java", "Workset", t, Logger.CRITICAL,groupId);
			recordData = null;
		}
		finally
		{
			params           = null;
			paramTypes       = null;
			recordData       = null;
			selectRecordQry  = null;
		}
		
		return result;
	}
	
	public ArrayList getWorksetsList(String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result   = new ArrayList();		

		query.append(" SELECT					");
		query.append("		worksetId,			");
		query.append("		worksetName,		");
		query.append("		isActive			");
		query.append(" FROM						");
		query.append("		workset_mst	 		");
		query.append(" ORDER BY					");
		query.append("		worksetName			");

		try
		{
			//Logger.log("getActiveWorksetsList"+query, "Workset.java", "Workset", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWorksetsList", "Workset.java", "Workset", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getActiveWorksetsList(String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result   = new ArrayList();		

		query.append(" SELECT					");
		query.append("		worksetId,			");
		query.append("		worksetName			");
		query.append(" FROM						");
		query.append("		workset_mst	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		worksetName			");

		try
		{
			//Logger.log("getActiveWorksetsList"+query, "Workset.java", "Workset", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveWorksetsList", "Workset.java", "Workset", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getWorksetDetails(String worksetId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT               ");
		query.append("		worksetName,	");
		query.append("		worksetDesc,	");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		workset_mst		");
		query.append(" WHERE				");
		query.append("		worksetId = ?   ");

		params.add(worksetId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getWorksetDetails"+query, "Workset.java", "Workset", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWorksetDetails", "Workset.java", "Workset", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}		
	
	/* This method provides functionality to modify the table modify_mst
	 **/
	public int modifyWorkset(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(4));
		
		try
		{
			int result = checkWorksetExists((String)formData.get(0), (String)formData.get(3), (String)formData.get(4));

			if (result != -9)
			{
				updQry.append(" UPDATE	workset_mst  SET	");
				updQry.append("	worksetName		    = ?,    ");
				updQry.append("	worksetDesc		    = ?,    ");	
				updQry.append("	isActive		    = ? ,		      ");	
				updQry.append("	updatedBy	= ?,				  ");
				updQry.append("	updatedUlId	= ?,				  ");
				updQry.append("	updatedDate	= "+currentdatetime+" ");
				updQry.append(" WHERE	worksetId	=?      ");

				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
				params.add((String)formData.get(3));
				paramTypes.add(0);
				
				//Logger.log("modifyWorkset: "+updQry.toString(), "Workset.java", "Workset", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry,params, paramTypes, (String)formData.get(4));		
			}
			else
			{
				updateResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyWorkset", "Workset.java", "Workset", t, Logger.CRITICAL,(String)formData.get(4));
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

	public int checkWorksetExists(String worksetName, String worksetId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT worksetName FROM workset_mst WHERE upper(worksetName) = upper( ? ) and worksetId <> ? ");

		params.add(worksetName);
		paramTypes.add(0);
		params.add(worksetId);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkWorksetExists : "+selectRecordQry.toString(), "Workset.java", "Workset", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);	

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkWorksetExists", "Workset.java", "Workset", t, Logger.CRITICAL,groupId);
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

	/**
	 * This method provides functionality to delete the table workset_Activity
	 * 
	 */
	public int deleteWorkset(String worksetId, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer(1000);
		int updateResult                = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{	   
			updQry.append(" UPDATE	workset_mst SET		");
			updQry.append("			isActive	= 'N'	,	");
			updQry.append("		updatedBy	= ?,		");
			updQry.append("		updatedUlId	= ?,		");
			updQry.append("		updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE	worksetId	= ?		");

			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add(worksetId);
			paramTypes.add(0);

			//Logger.log("deleteWorkset : "+updQry.toString(), "Workset.java", "Workset", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteWorkset", "Workset.java", "Workset", t, Logger.CRITICAL,groupId);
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

	public int mapWorksetToRole(ArrayList worksetData, String roleId)
	{
		
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer insQry 						 = new StringBuffer();
		ArrayList quries							 = new ArrayList();
		ArrayList<Object> params				     = null;
		ArrayList<Integer> paramTypes			     = null;
		int insertResult							 = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)worksetData.get(1));

		insQry.append(" DELETE FROM role_workset_map WHERE roleId = ? AND groupId= ? ");
		
		quries.add(insQry.toString());
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();

		params.add(roleId);
		paramTypes.add(0);
		params.add((String)worksetData.get(1));
		paramTypes.add(0);

		paramsList.add(params);
		paramTypesList.add(paramTypes);

		
		for(int i=2; i< worksetData.size(); i++)
		{
			insQry = new StringBuffer();
			insQry.append(" INSERT INTO role_workset_map (						");
			insQry.append(" groupId,											");
			insQry.append(" roleId,												");
			insQry.append(" worksetId,											");
			insQry.append(" orderId,											");
			insQry.append(" isActive,											");
			insQry.append(" createdDate,										");
			insQry.append("	createdUlId,										");
			insQry.append(" createdBy,											");			
			insQry.append(" updatedDate,										");
			insQry.append("	updatedUlId,										");
			insQry.append(" updatedBy ) VALUES (								");
			insQry.append(" ? ,													");
			insQry.append(" ? ,													");
			insQry.append(" ? ,													");
			insQry.append(" ? ,													");
			insQry.append(" 'Y',												");
			insQry.append(" " + currentdatetime + ",					");
			insQry.append(" ? ,													");
			insQry.append(" ? ,													");
			insQry.append(" " + currentdatetime + ",					");
			insQry.append(" ? ,													");
			insQry.append(" ? )													");

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)worksetData.get(1));
			paramTypes.add(0);
			params.add(roleId);
			paramTypes.add(0);
			params.add(((String)worksetData.get(i)));
			paramTypes.add(0);
			params.add("" + (i-1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)worksetData.get(0));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)worksetData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
		}

		try 
		{
			//Logger.log("mapWorksetToRole : "+insQry.toString(), "Workset.java", "Workset", null, Logger.INFO);
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)worksetData.get(1));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in mapWorksetToRole", "Workset.java", "Workset", t, Logger.CRITICAL,(String)worksetData.get(1));
			insertResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
			quries         = null;
			paramsList     = null;
			paramTypesList = null;
		}
		
		return insertResult;
	}
	
	public ArrayList getWorksetsForRole(String roleId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();

		query.append(" SELECT												");
		query.append("		a.worksetId,									");
		query.append("		a.worksetName,									");
		query.append("		a.worksetDesc,									");
		query.append("		a.isActive										");
		query.append(" FROM													");
		query.append("		workset_mst a,									");
		query.append("		role_workset_map b,								");
		query.append("		role_mst c										");
		query.append(" WHERE												");
		query.append("		a.worksetId = b.worksetId						");
		query.append(" AND	b.roleId = c.roleId								");
		query.append(" AND  a.isActive = 'Y'								");
		query.append(" AND  b.isActive = 'Y'								");
		query.append(" AND  c.isActive = 'Y'								");
		query.append(" AND  c.roleId	= ?									");
		query.append(" AND  b.groupId	= ?									");
		query.append(" ORDER BY												");
		query.append("		b.orderId										");

		params.add(roleId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getWorksetsForRole"+query, "Workset.java", "Workset", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWorksetsForRole", "Workset.java", "Workset", t, Logger.CRITICAL,groupId);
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
