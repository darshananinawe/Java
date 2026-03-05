/*
 * @(#)Activity.java	16-Mar-2012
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
*  Class Name:			Activity

*  Class Description:	This class use to manage Activity details.

*  Methods List:         
    
    
    public int addActivity(ArrayList activityInfo);

	public int checkActivityExists(String activityName);
	
	public ArrayList getActivitiesList(String groupId);
	
	public ArrayList getActiveActivitiesList();

	public ArrayList getActivityDetails(String activityId);

	public int modifyActivity(ArrayList formData);

	public int checkActivityExists(String activityName, String activityId);

	public ArrayList getActivitiesForWorkset(String worksetId, String groupId);

	public int mapActivitiesToWorkset(ArrayList activityData, String worksetId);

	public ArrayList getActivitiesForCategory(String categoryId, String groupId);
	
	public ArrayList getActivitiesNotMappedWithCategory(String groupId);

	public int mapActivitiesToCategory(ArrayList activityData, String categoryId);

	public String getActivityID(String activityURL);

	public ArrayList getGroupActivityList(String userId, String groupId);
	
	public ArrayList getGroupActivityList(String userId, String groupId, String roleId);
	
	public int addChart(ArrayList chartInfo);
	
	public int checkChartExists(String chartType);
	
	public ArrayList getChartResults(String queryName,String groupId,String criteria);
	
	public ArrayList getChartList(String groupId);
	
	public ArrayList getChartDetails(String chartId);
	
	public ArrayList getActiveChartList();
	
	public int modifyChart(ArrayList formData);
	
	public ArrayList getUserId(String strgroupId,String strloginId);
	
	public ArrayList getAllCharts();
	
	public ArrayList getUserChartMapList(String groupId, String strloginId,String strUserId);
	
	public int mapChartsToUser(ArrayList chartData);
	
	public ArrayList getChartDetails(String groupId,String userId,String loginId);
	
	public ArrayList getMailPoolDetails(String eventId, String dateFrom,String dateTo);
	
	public int addUserActivityAuditLog(ArrayList auditData);

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addActivityAction.jsp

*  Version:				1.00, 27-Mar-2012

*  Author:				Shankar
*/

public class Activity implements Serializable {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	/**
	 *	Default no parameter constructor
	 */

	public Activity(){

		repository = new SQLRepository();
	}

	public int addActivity(ArrayList activityInfo)
	{   
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime( (String) activityInfo.get(5));
		
		try
		{
			int result = checkActivityExists((String)activityInfo.get(0),(String)activityInfo.get(5));

			if (result != -9)
			{		
				insQry.append(" INSERT INTO activity_mst (	");
				insQry.append("		activityName,			");
				insQry.append("		activityDesc,			");
				insQry.append("		activityURL,			");
				insQry.append("		activityIcon,			");
				insQry.append("		isActive,			 	");
				insQry.append("		createdBy,				");
				insQry.append("		createdUlId,			");
				insQry.append("		createdDate,			");
				insQry.append("		updatedBy,				");
				insQry.append("		updatedUlId,			");
				insQry.append("		updatedDate) VALUES (	");
				insQry.append("     ? , ? , ? , ? , 'Y' , ? , ? , " + currentdatetime + ", ? , ? , " + currentdatetime + ") ");

				params.add((String)activityInfo.get(0));
				paramTypes.add(0);
				params.add((String)activityInfo.get(1));
				paramTypes.add(0);
				params.add((String)activityInfo.get(2));
				paramTypes.add(0);
				params.add((String)activityInfo.get(3));
				paramTypes.add(0);
				params.add((String)activityInfo.get(4));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)activityInfo.get(4));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
			
				try 
				{
					//Logger.log("addActivity : "+insQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)activityInfo.get(5));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addActivity", "Activity.java", "Activity", t, Logger.CRITICAL, (String) activityInfo.get(5));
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
			Logger.log("Error in addActivity", "Activity.java", "Activity", t, Logger.CRITICAL, (String) activityInfo.get(5));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;			
		}

		return insertResult;
	} 

	public int checkActivityExists(String activityName,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
        ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT activityName FROM activity_mst WHERE upper(activityName) = upper( ? )");

		params.add(activityName);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkActivityExists : "+selectRecordQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkActivityExists", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			recordData 	= null;			
		}		

		return result;
	}
	
	public ArrayList getActivitiesList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT					");
		query.append("		activityId,			");
		query.append("		activityName,		");
		query.append("		isActive			");
		query.append(" FROM						");
		query.append("	   activity_mst	 		");
		query.append(" ORDER BY					");
		query.append("		activityName		");

		try
		{
			//Logger.log("getActiveActivitiessList"+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActivitiesList", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;			
		}

		return result;
	}
	
	public ArrayList getActiveActivitiesList(String groupId)
	{
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		activityId,			");
		query.append("		activityName		");
		query.append(" FROM						");
		query.append("	   activity_mst	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		activityName		");

		try
		{
			//Logger.log("getActiveActivitiessList"+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveActivitiessList", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;			
		}

		return result;
	}

	public ArrayList getActivityDetails(String activityId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");
		query.append("		activityName,			");
		query.append("		activityDesc,			");
		query.append("		activityUrl,			");
		query.append("		activityIcon,			");
		query.append("		isActive				");
		query.append(" FROM							");
		query.append("		activity_mst			");
		query.append(" WHERE					    ");
		query.append("		activityId = ?          ");

		params.add(activityId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActivityDetails"+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActivityDetails", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;			
		}

		return result;
	}
	
	public int modifyActivity(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String) formData.get(7));
		
		try
		{
			int result = checkActivityExists((String)formData.get(0), (String)formData.get(5), (String)formData.get(7));

			if (result != -9)
			{		
				updQry.append(" UPDATE	activity_mst  SET			");
				updQry.append("		activityName		= ?,		");
				updQry.append("		activityDesc		= ?,		");	
				updQry.append("		activityURL			= ?,		");
				updQry.append("		activityIcon		= ?,		");
				updQry.append("		isActive			= ?,		");
				updQry.append("		updatedBy			= ?,		");				
				updQry.append("		updatedUlId			= ?,		");				
				updQry.append("		updatedDate			= " + currentdatetime + " ");
				updQry.append(" WHERE	activityId		= ?			");


				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add((String)formData.get(3));
				paramTypes.add(0);
				params.add((String)formData.get(4));
				paramTypes.add(0);
				params.add((String)formData.get(6));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)formData.get(5));
				paramTypes.add(0);				
			
				//Logger.log("modifyActivity: "+updQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(7));			
			}
			else
			{
				updateResult = result;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyActivity", "Activity.java", "Activity", t, Logger.CRITICAL, (String) formData.get(7));
			updateResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			updQry 		= null;			
		}

		return updateResult;
	}

	public int checkActivityExists(String activityName, String activityId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT activityName FROM activity_mst WHERE upper(activityName) = upper( ? ) and activityId <>  ? ");

		params.add(activityName);
		paramTypes.add(0);
		params.add(activityId);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkActivityExists : "+selectRecordQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkActivityExists", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params = null;
			paramTypes = null;
			recordData = null;			
		}	

		return result;
	}

	public ArrayList getActivitiesForWorkset(String worksetId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT								");
		query.append("		a.activityId,					");
		query.append("		a.activityName,					");
		query.append("		a.activityDesc,					");
		query.append("		a.isActive						");
		query.append(" FROM									");
		query.append("		activity_mst a,					");
		query.append("		workset_activity_map b,			");
		query.append("		workset_mst c					");
		query.append(" WHERE								");
		query.append("		a.activityId = b.activityId		");
		query.append(" AND	b.worksetId = c.worksetId		");
		query.append(" AND  a.isActive = 'Y'				");
		query.append(" AND  b.isActive = 'Y'				");
		query.append(" AND  c.isActive = 'Y'				");
		query.append(" AND  c.worksetId  = ?				");
		query.append(" AND  b.groupId	 = ?				");
		query.append(" ORDER BY								");
		query.append("		b.orderId						");

		params.add(worksetId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getActivitiesForWorkset"+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActivitiesForWorkset", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;			
		}
		
		return result;
	}

	public int mapActivitiesToWorkset(ArrayList activityData, String worksetId)
	{
		
		StringBuffer insQry 							= new StringBuffer();
		ArrayList<String> quries						= new ArrayList<String>();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) activityData.get(1));
		
		insQry.append(" DELETE FROM workset_activity_map WHERE worksetId = ? AND groupId= ? ");

		quries.add(insQry.toString());
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();

		params.add(worksetId);
		paramTypes.add(0);
		params.add((String)activityData.get(1));
		paramTypes.add(0);

		paramsList.add(params);
		paramTypesList.add(paramTypes);
		
		for(int i=2; i< activityData.size(); i++)
		{
			insQry = new StringBuffer();

			insQry.append(" INSERT INTO workset_activity_map (	");
			insQry.append(" groupId,							");
			insQry.append(" worksetId,							");
			insQry.append(" activityId,							");
			insQry.append(" orderId,							");
			insQry.append(" isActive,							");
			insQry.append(" createdDate,						");
			insQry.append("	createdUlId,						");
			insQry.append(" createdBy,							");
			insQry.append(" updatedDate,						");
			insQry.append("	updatedUlId,						");
			insQry.append(" updatedBy ) VALUES (				");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" 'Y',								");
			insQry.append(" " + currentdatetime + ",	");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" " + currentdatetime + ",	");
			insQry.append(" ? ,									");
			insQry.append(" ? )									");

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)activityData.get(1));
			paramTypes.add(0);
			params.add(worksetId);
			paramTypes.add(0);
			params.add(((String)activityData.get(i)));
			paramTypes.add(0);
			params.add("" + (i-1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)activityData.get(0));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)activityData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
		}

		try 
		{
			//Logger.log("mapActivitiesToWorkset : "+insQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)activityData.get(1));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in mapActivitiesToWorkset", "Activity.java", "Activity", t, Logger.CRITICAL, ((String) activityData.get(1)));
			insertResult = -1;
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
			quries 			= null;
			insQry 			= null;			
		}
		
		return insertResult;
	}

	public ArrayList getActivitiesForCategory(String categoryId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT								");
		query.append("		a.activityId,					");
		query.append("		a.activityName,					");
		query.append("		a.activityDesc,					");
		query.append("		a.isActive						");
		query.append(" FROM									");
		query.append("		activity_mst a,					");
		query.append("		category_activity_map b,		");
		query.append("		category_mst c					");
		query.append(" WHERE								");
		query.append("		a.activityId = b.activityId		");
		query.append(" AND	b.categoryId = c.categoryId		");
		query.append(" AND  a.isActive = 'Y'				");
		query.append(" AND  b.isActive = 'Y'				");
		query.append(" AND  c.isActive = 'Y'				");
		query.append(" AND  c.categoryId  = ?				");
		query.append(" AND  b.groupId	  = ?				");
		query.append(" ORDER BY								");
		query.append("		a.activityName					");

		params.add(categoryId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getActivitiesForCategory"+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActivitiesForCategory", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;			
		}
		
		return result;
	}
	
	public ArrayList getActivitiesNotMappedWithCategory(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT								");
		query.append("		a.activityId,					");
		query.append("		a.activityName,					");
		query.append("		a.activityDesc,					");
		query.append("		a.isActive						");
		query.append(" FROM									");
		query.append("		activity_mst a					");
		query.append(" WHERE								");
		query.append("		a.activityId NOT IN 			");
		query.append("			(SELECT activityid FROM 	");
		query.append("			 category_activity_map 		");
		query.append("			 WHERE groupId = ?)			");
		query.append(" AND  a.isActive = 'Y'				");
		query.append(" ORDER BY								");
		query.append("		a.activityName					");

		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getActivitiesNotMappedWithCategory"+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActivitiesNotMappedWithCategory", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;			
		}
		
		return result;
	}

	public int mapActivitiesToCategory(ArrayList activityData, String categoryId)
	{
		
		StringBuffer insQry 							= new StringBuffer();
		ArrayList<String> quries						= new ArrayList<String>();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) activityData.get(1));

		insQry.append(" DELETE FROM category_activity_map WHERE categoryId = ? AND groupId= ? ");

		quries.add(insQry.toString());
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();

		params.add(categoryId);
		paramTypes.add(0);
		params.add((String)activityData.get(1));
		paramTypes.add(0);

		paramsList.add(params);
		paramTypesList.add(paramTypes);
		
		for(int i=2; i< activityData.size(); i++)
		{
			insQry = new StringBuffer();
			insQry.append(" INSERT INTO category_activity_map (	");
			insQry.append(" groupId,							");
			insQry.append(" categoryId,							");
			insQry.append(" activityId,							");
			insQry.append(" isActive,							");
			insQry.append(" createdDate,						");
			insQry.append("	createdUlId,						");
			insQry.append(" createdBy,							");
			insQry.append(" updatedDate,						");
			insQry.append("	updatedUlId,						");
			insQry.append(" updatedBy ) VALUES (				");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" 'Y',								");
			insQry.append(" " + currentdatetime + ",	");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" " + currentdatetime + ",	");
			insQry.append(" ? ,									");
			insQry.append(" ? )									");

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)activityData.get(1));
			paramTypes.add(0);
			params.add(categoryId);
			paramTypes.add(0);
			params.add(((String)activityData.get(i)));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)activityData.get(0));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)activityData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
		}

		try 
		{
			//Logger.log("mapActivitiesToCategory : "+insQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)activityData.get(1));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in mapActivitiesToCategory", "Activity.java", "Activity", t, Logger.CRITICAL, (String) activityData.get(1));
			insertResult = -1;
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
			quries 			= null;
			insQry 			= null;			
		}
		
		return insertResult;
	}

	public String getActivityID(String activityURL,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		String activityId 				= "-1";

		query.append(" SELECT					");
		query.append(" 		a.activityId 		");
		query.append(" FROM 					");
		query.append(" 		activity_mst a		");
		query.append(" WHERE 					");
		query.append("		a.activityURL = ?	");
		query.append(" AND	a.isActive = 'Y'	");	
		
		params.add(activityURL);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActivityID : "+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			if(result != null &&  result.size() > 0)
			{
				String [] data = (String[]) result.get(0);
				activityId = data[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActivityID", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
			result = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
			result 		= null;			
		}		

		return activityId;
	}
	
	
	public String getActivityName(String activityURL,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		String activityName				= "";

		query.append(" SELECT					");
		query.append(" 		a.activityName 		");
		query.append(" FROM 					");
		query.append(" 		activity_mst a		");
		query.append(" WHERE 					");
		query.append("		a.activityURL = ?	");
		query.append(" AND	a.isActive = 'Y'	");	
		
		params.add(activityURL);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActivityID : "+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			if(result != null &&  result.size() > 0)
			{
				String [] data = (String[]) result.get(0);
				activityName = data[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActivityName", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
			result = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
			result 		= null;			
		}		

		return activityName;
	}

	public ArrayList getGroupActivityList(String userId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT									");
		query.append(" 	a.activityId, 							");
		query.append(" 	a.activityName, 						");
		query.append(" 	a.activityDesc, 						");
		query.append(" 	a.activityURL, 							");
		query.append(" 	a.activityIcon, 						");
		query.append(" 	f.categoryId, 							");
		query.append(" 	f.categoryName, 						");
		query.append(" 	f.categoryDesc, 						");
		query.append(" 	f.categoryIcon, 						");
		query.append(" 	c.orderId, 								");
		query.append(" 	b.orderId, 								");//10
		query.append(" 	g.roleId, 								");//11
		query.append(" 	g.roleName,								");//12
		query.append(" 	g.roleType								");//13
		query.append(" FROM 									");
		query.append(" 	activity_mst a, 						");
		query.append(" 	workset_activity_map b, 				");
		query.append(" 	role_workset_map c, 					");
		query.append(" 	userMaster d, 							");
		query.append(" 	category_activity_map e, 				");
		query.append(" 	category_mst f,							");
		query.append(" 	role_mst g								");
		query.append(" WHERE 									");
		query.append(" 		a.activityId = b.activityId 		");
		query.append(" AND	b.worksetId = c.worksetId 			");
		query.append(" AND	c.roleId = d.roleId 				");
		query.append(" AND	d.roleId = g.roleId 				");
		query.append(" AND	a.activityId = e.activityId 		");
		query.append(" AND	e.categoryId = f.categoryId 		");
		query.append(" AND	d.userId		= ?					");

		query.append(" AND	b.groupId		= ?					");
		query.append(" AND	c.groupId		= ?					");
		query.append(" AND	e.groupId		= ?					");

		query.append(" AND a.isActive = 'Y'						");	
		query.append(" AND f.isActive = 'Y'						");	
		query.append(" AND d.isActive = 'Y'						");	
		query.append(" ORDER BY c.orderId, b.orderId			");  //f.categoryId,
		
		params.add(userId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupActivityList : "+query, "Activity.java", "Activity", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupActivityList", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
			result = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public ArrayList getGroupActivityList(String userId, String groupId, String roleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

			
		query.append(" 	SELECT										");
		query.append(" 	a.activityId, 						        ");
		query.append(" 	a.activityName, 					        ");
		query.append(" 	a.activityDesc, 					        ");
		query.append(" 	a.activityURL, 						        ");
		query.append(" 	a.activityIcon, 					        ");
		query.append(" 	f.categoryId, 						        ");
		query.append(" 	f.categoryName, 					        ");
		query.append(" 	f.categoryDesc, 					        ");
		query.append(" 	f.categoryIcon, 					        ");
		query.append(" 	c.orderId, 							        ");
		query.append(" 	b.orderId, 							        ");
		query.append(" 	g.roleId, 							        ");
		query.append(" 	g.roleName,							        ");
		query.append(" 	g.roleType							        ");
		query.append(" FROM 								        ");
		query.append(" 	activity_mst a, 					        ");
		query.append(" 	workset_activity_map b, 			        ");
		query.append(" 	role_workset_map c, 				        ");
		query.append(" 	userMaster d left JOIN (select userid, roleid, groupId from  user_roles where userid = ? and roleid = ?) h ON d.userId = h.userid and d.groupId = h.groupId,"); 						
		query.append(" 	category_activity_map e, 			        ");
		query.append(" 	category_mst f,						        ");
		query.append(" 	role_mst g                                  ");
		query.append(" WHERE 								        ");
		query.append(" a.activityId = b.activityId 	                ");
		query.append(" AND	b.worksetId = c.worksetId 		        ");
		query.append(" AND	g.roleId = c.roleId                     ");
		query.append(" AND (d.roleId=?  or h.roleid = ?)        ");
		query.append(" and  g.roleid = ?                          ");                              
		query.append(" AND	a.activityId = e.activityId 	        ");
		query.append(" AND	e.categoryId = f.categoryId 	        ");
		query.append(" AND	d.userId		= ?						");
		query.append("                                              ");

		query.append(" AND	d.groupId		= b.groupId				");

		query.append(" AND	b.groupId		= ?			        ");
		query.append(" AND	c.groupId		= ?		            ");
		query.append(" AND	e.groupId		= ?			        ");
		query.append("                                              ");
		query.append(" AND a.isActive = 'Y'					        ");
		query.append(" AND f.isActive = 'Y'					        ");
		query.append(" AND d.isActive = 'Y'					        ");
		query.append(" ORDER BY c.orderId, b.orderId	            ");
		

		params.add(userId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getGroupActivityList : "+query+"\n params "+params +"Result "+result, "multiRole.java", "multiRole", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupActivityList", "multiRole.java", "multiRole", t, Logger.CRITICAL, groupId);
			result = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public int addChart(ArrayList chartInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)chartInfo.get(11));
		
		try
		{
			
				insQry.append(" INSERT INTO ChartMaster (			");
				insQry.append("		chartName,						");
				insQry.append("		chartType,						");
				insQry.append("		chartHeader,					");
				insQry.append("		chartXaxisParam,				");
				insQry.append("		chartYaxisParam,				");
				insQry.append("		chartQueryName,					");
				insQry.append("		chartWidth,						");
				insQry.append("		chartHeight,					");
				insQry.append("		selValue,						");
				insQry.append("		selDisplay,						");
				insQry.append("		selectionParamFlag ,			");
				insQry.append("		createdBy,						");
				insQry.append("		createdUlId,					");
				insQry.append("		createdDate ) VALUES (			");
				insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? ," + currentdatetime + ")");
				
				
				params.add((String)chartInfo.get(0));
				paramTypes.add(0);
				params.add((String)chartInfo.get(1));
				paramTypes.add(0);
				params.add((String)chartInfo.get(2));
				paramTypes.add(0);
				params.add((String)chartInfo.get(3));
				paramTypes.add(0);
				params.add((String)chartInfo.get(4));
				paramTypes.add(0);
				params.add((String)chartInfo.get(5));
				paramTypes.add(0);
				params.add((String)chartInfo.get(6));
				paramTypes.add(0);
				params.add((String)chartInfo.get(7));
				paramTypes.add(0);
				params.add((String)chartInfo.get(8));
				paramTypes.add(0);
				params.add((String)chartInfo.get(9));
				paramTypes.add(0);
				params.add((String)chartInfo.get(10));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)chartInfo.get(11));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addChart", "Activity.java", "Activity", t, Logger.CRITICAL, (String)chartInfo.get(11));
					insertResult = -1;
				}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in addChart", "Activity.java", "Activity", t, Logger.CRITICAL, (String) chartInfo.get(11));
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

	/**
	 * This method provides functionality for checking the ChartType exit or not in ChartMaster
	 * 
	 */

	public int checkChartExists(String chartType,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		
		StringBuffer selectRecordQry = new StringBuffer("SELECT chartType FROM ChartMaster WHERE upper(chartType) = upper( ? )");
														
		params.add(chartType);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkChartExists : "+selectRecordQry.toString(), "Chart.java", "Chart", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkChartExists", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getChartResults(String queryName,String groupId,String criteria)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query					= new StringBuffer();
		ArrayList result					= new ArrayList();		

		params.add(groupId);
		paramTypes.add(0);
		if(!criteria.equals("NA"))
		{
			params.add(Integer.parseInt(criteria));
			paramTypes.add(1);
		}

		try
		{
			//Logger.log("queryName>>"+queryName, "DashBoard.java", "DashBoard", null, Logger.INFO);
			result = repository.getRepositoryItemsFromFile(queryName, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRegistrationCount", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getChartList(String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT						");
		query.append("		chartId,				");
		query.append("		chartName				");
		query.append(" FROM							");
		query.append("		ChartMaster	 			");
		query.append(" ORDER BY						");
		query.append("		chartName				");

		try
		{
			//Logger.log("getActiveRolesList"+query, "modifyChart.java", "modifyChart", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveModifyChartList", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	/**
	 * This method provides functionality to Select the Data from ChartMaster
	 * 
	 */

	public ArrayList getChartDetails(String chartId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT							");
		query.append("		chartName,					");
		query.append("		chartType,					");
		query.append("		chartHeader,			    ");
		query.append("		chartXaxisParam,			");
		query.append("		chartYaxisParam,			");
		query.append("		chartQueryName,			    ");
		query.append("		chartWidth,					");
		query.append("		chartHeight,			    ");
		query.append("		selValue,					");
		query.append("		selDisplay,					");
		query.append("		selectionParamFlag			");
		query.append(" FROM								");
		query.append("		ChartMaster					");
		query.append(" WHERE							");
		query.append("		chartId = ?					");
		
		params.add(chartId);
		paramTypes.add(0);

		try
		{			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getChartDetails", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;
		}

		return result;
	}

	public ArrayList getActiveChartList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT DISTINCT			");
		query.append("		chartType			");
		query.append(" FROM						");
		query.append("		ChartMaster			");
		query.append("		chartType			");
		
		try
		{
			//Logger.log("getChartList"+query, "Chart.java", "Chart", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveChartList", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int modifyChart(ArrayList formData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) formData.get(11));

		try
		{
				updQry.append(" UPDATE	ChartMaster  SET			");
				updQry.append("		chartType			= ? ,		");	
				updQry.append("		chartHeader			= ? ,		");
				updQry.append("		chartXaxisParam		= ? ,		");
				updQry.append("		chartYaxisParam		= ? ,		");
				updQry.append("		chartQueryName		= ? ,		");
				updQry.append("		chartWidth			= ? ,		");
				updQry.append("		chartHeight			= ? ,		");
				updQry.append("		selValue			= ? ,		");
				updQry.append("		selDisplay			= ? ,		");
				updQry.append("		selectionParamFlag	= ?	,		");
				updQry.append("		updatedBy	= ?,				");
				updQry.append("		updatedUlId	= ?,				");
				updQry.append("		updatedDate	= "+currentdatetime+" ");
				updQry.append(" WHERE	chartId			= ?			");

				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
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
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
				params.add((String)formData.get(10));
				paramTypes.add(0);
								
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(11));		
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyChart", "Activity.java", "Activity", t, Logger.CRITICAL, (String) formData.get(11));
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
	
	public ArrayList getUserId(String strgroupId,String strloginId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT								");
		query.append("		userId,							");
		query.append("		loginId							");
		query.append(" FROM									");
		query.append("	   UserMaster a, role_mst b	 		");
		query.append(" WHERE								");
		query.append("		a.roleId = b.roleId				");
		query.append(" AND	groupId = ?						");
		query.append(" AND	loginId = ?						");
		query.append(" AND	b.roleType = 'ADM'				");

		params.add(strgroupId);
		paramTypes.add(0);
		params.add(strloginId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,strgroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserId", "Activity.java", "Activity", t, Logger.CRITICAL, strgroupId);
		}
		finally
		{
			query		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}

	/**
	 * This method provides functionality to Select Chart ID and Chart Name from the ChartMaster 
	 * 
	 */

	public ArrayList getAllCharts(String groupId)
	{
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();
	
		query.append(" SELECT					");
		query.append("		chartId,			");
		query.append("		chartName,			");
		query.append("		chartWidth,			");
		query.append("		chartHeight			");
		query.append(" FROM						");
		query.append("	   ChartMaster	 		");
		query.append(" ORDER BY					");
		query.append("		chartId			    ");	

		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAllCharts", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query		= null;		
		}

		return result;
	}
	
	public ArrayList getUserChartMapList(String groupId, String strloginId,String strUserId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT								");
		query.append("		a.chartId,						");
		query.append("		a.chartName,					");
		query.append("		a.chartWidth,					");
		query.append("		a.chartHeight					");
		query.append(" FROM									");
		query.append("		ChartMaster a,					");
		query.append("		UserChartMap b					");
		query.append(" WHERE								");
		query.append("		a.chartId	= b.chartId			");
		query.append(" AND  b.groupId	= ?					");
		//query.append(" AND  b.loginId   = ?					");
		query.append(" AND  b.userId   = ?					");
		query.append(" ORDER BY	b.chartId				    ");
			
		params.add(groupId);
		paramTypes.add(0);
		//params.add(strloginId);
		//paramTypes.add(0);
		params.add(strUserId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserChartMapList", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
        }   
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;			
		}
		
		return result;
	}

	public int mapChartsToUser(ArrayList chartData)
	{
		
		StringBuffer insQry 							= new StringBuffer();
		ArrayList<String> quries						= new ArrayList<String>();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) chartData.get(0));
		
		insQry.append(" DELETE FROM UserChartMap WHERE groupId= ? AND userId = ?");

		quries.add(insQry.toString());
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();

		params.add((String)chartData.get(0));
		paramTypes.add(0);
		params.add((String)chartData.get(1));
		paramTypes.add(0);

		paramsList.add(params);
		paramTypesList.add(paramTypes);
		
		for(int i=3,j=2; i < chartData.size(); i= i+3,j=j+2)
		{
			insQry = new StringBuffer();

			insQry.append(" INSERT INTO UserChartMap (			");
			insQry.append(" groupId,							");
			insQry.append(" userId,								");
			insQry.append(" loginId,							");
			insQry.append(" chartId,							");
			insQry.append(" chartWidth,							");
			insQry.append(" chartHeight,							");
			insQry.append(" displayOrder,						");
			insQry.append("	createdBy,							");
			insQry.append("	createdUlId,							");
			insQry.append("	createdDate ) VALUES (		");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, " + currentdatetime + " )");

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)chartData.get(0));
			paramTypes.add(0);
			params.add((String)chartData.get(1));
			paramTypes.add(0);
			params.add((String)chartData.get(1));
			paramTypes.add(0);
			params.add((String)chartData.get(i));
			paramTypes.add(0);
			params.add((String)chartData.get(i+1));
			paramTypes.add(0);
			params.add((String)chartData.get(i+2));
			paramTypes.add(0);
			params.add(String.valueOf(i-j));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			Logger.log("mapChartsToUser : " + insQry.toString() + "\nparams" + params, "userChartMapAction.java", "userChartMapAction", null, Logger.INFO, ((String) chartData.get(0)));
		}
				
		try 
		{
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)chartData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in mapChartsToUser", "Activity.java", "Activity", t, Logger.CRITICAL, (String) chartData.get(0));
			insertResult = -1;
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
			quries 			= null;
			insQry 			= null;			
		}
		
		return insertResult;
	}

	
	public ArrayList getChartDetails(String groupId,String userId,String loginId)
	{
		ArrayList result								=	new ArrayList();
		ArrayList<Object> params		             	= 	new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= 	new ArrayList<Integer>();		
		StringBuffer query								=	new StringBuffer();

		query.append(" SELECT															");
		query.append("		 a.chartId													");//0 
		query.append("		,chartName													");//1 
		query.append("		,chartType													");//2 
		query.append("		,chartHeader												");//3 
		query.append("		,chartXaxisParam											");//4 
		query.append("		,chartYaxisParam											");//5 
		query.append("		,chartQueryName												");//6 
		query.append("		,a.chartWidth												");//7 
		query.append("		,a.chartHeight												");//8 
		query.append("		,selValue													");//9 
		query.append("		,selDisplay													");//10
		query.append("		,selectionParamFlag											");//11
		query.append("	FROM															");
		query.append("		ChartMaster a, UserChartMap b								");
		query.append("	WHERE															");
		query.append("		a.chartId = b.chartId										");
		query.append("		AND b.groupId = ?											");
		query.append("		AND b.userId = ?											");
		//query.append("		AND b.loginId = ?											");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);
		
		//params.add(loginId);
		//paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getChartDetails.", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes = null;
			
		}

		return result;
	}
	
	public int activityCategoryMap(ArrayList grpCategoryInfo)
	{		   
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int resultMap		        	= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCategoryInfo.get(0));

		try
		{		
				insQry.append(" INSERT INTO category_activity_map (		");
				insQry.append("		groupId,							");
				insQry.append("		activityId,							");
				insQry.append("		categoryId,							");				
				insQry.append("		isActive,							");
				insQry.append("		createdBy,							");
				insQry.append("		createdUlId,						");
				insQry.append("		createdDate,						");
				insQry.append("		updatedBy,							");
				insQry.append("		updatedUlId,						");
				insQry.append("		updatedDate)						");	
				insQry.append("	VALUES (?, ?, ?, 'Y', ?, ?, " + currentdatetime + ", ?,?," + currentdatetime + " )");

			
				params.add(((String)grpCategoryInfo.get(0)));//strgroupId
				paramTypes.add(0);
				params.add(((String)grpCategoryInfo.get(3)));//activityId
				paramTypes.add(0);
				params.add(((String)grpCategoryInfo.get(2)));//categoryId
				paramTypes.add(0);
				params.add(((String)grpCategoryInfo.get(1)));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
				paramTypes.add(0);
				params.add(((String)grpCategoryInfo.get(1)));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("mapGroupCategory insert query : "+insQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
					resultMap = repository.executeQuery(insQry, params, paramTypes,((String)grpCategoryInfo.get(0)));
				}
				catch (Throwable t) 
				{
			     	Logger.log("Error in mapGroupCategory", "Activity.java", "Activity", t, Logger.CRITICAL, (String) grpCategoryInfo.get(0));
					resultMap = -1;
				}
				finally
				{
					insQry     =  null;
					params     = null;
					paramTypes = null;
				}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupCategoryMapActionTest", "Activity.java", "Activity", t, Logger.CRITICAL, ((String)grpCategoryInfo.get(0)));
			resultMap = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;	
		}

		return resultMap;
	}
	
	public int modifyActivityCategory(ArrayList formData,String insertUpdateFlag)
	{      
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList quries	            				= new ArrayList();
		StringBuffer updQry             				= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult                				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) formData.get(0));
		
		try
		{
			int result = checkActivityExists((String)formData.get(3), (String)formData.get(2),(String)formData.get(0));

			if (result != -9)
			{
				updQry.append(" UPDATE	activity_mst  SET			");
				updQry.append("		activityName		= ?,		");
				updQry.append("		activityDesc		= ?,		");	
				updQry.append("		activityURL			= ?,		");
				updQry.append("		activityIcon		= ?,		");
				updQry.append("		isActive			= ?,		");
				updQry.append("		updatedBy			= ?,		");
				updQry.append("		updatedUlId			= ?,		");
				updQry.append("		updatedDate			= " + currentdatetime + " ");
				updQry.append(" WHERE	activityId		= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();


				params.add((String)formData.get(3));//activityName
				paramTypes.add(0);
				params.add((String)formData.get(4));//activityDesc
				paramTypes.add(0);
				params.add((String)formData.get(5));//activityURL
				paramTypes.add(0);
				params.add((String)formData.get(6));//activityIcon
				paramTypes.add(0);
				params.add((String)formData.get(7));//isActive
				paramTypes.add(0);
				params.add((String)formData.get(1));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)formData.get(2));//activityId
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);


				if(insertUpdateFlag.equals("U"))
				{
					updQry = new StringBuffer();

					updQry.append(" UPDATE category_activity_map SET			");
					updQry.append(" 	categoryId	= ? ,						");	
					updQry.append(" 	updatedBy	= ? ,						");
					updQry.append("		updatedUlId = ? ,						");
					updQry.append(" 	updatedDate	=  " + currentdatetime + "				");
					updQry.append(" WHERE	activityId	= ?						");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)formData.get(8));//categoryId
					paramTypes.add(0);
					params.add((String)formData.get(1));//updatedBy
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)formData.get(2));//activityId
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else
				{
					ArrayList activityInfo = new ArrayList();
					activityInfo.add((String)formData.get(0));//0 group id
					activityInfo.add((String)formData.get(1));//1 login id
					activityInfo.add((String)formData.get(8));//2 categoryId
					activityInfo.add((String)formData.get(2));//3 activityId					
					activityCategoryMap(activityInfo);
				}

				try 
				{
					updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)formData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in modifyActivityCategory", "Activity.java", "Activity", t, Logger.CRITICAL, (String) formData.get(0));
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
			Logger.log("Error in modifyActivityCategory", "Activity.java", "Activity", t, Logger.CRITICAL, (String) formData.get(0));
			updateResult = -1;
		}
		finally{
			
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public ArrayList getCategoryActivityMapDetails(String groupId,String activityId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		query.append("	SELECT							");
		query.append("		a.categoryId,				");
		query.append("		b.categoryName				");		
		query.append("	FROM							");
		query.append("		category_activity_map a,	");
		query.append("		category_mst b				");
		query.append("	WHERE							");
		query.append("		a.categoryId	= b.categoryId");
		query.append("	AND	a.groupId		= ?			");
		query.append("	AND a.activityId	= ?			");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(activityId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getCategoryActivityMapDetails query. ", "Activity.java", "Activity", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}

		return result;
	}
	
	public ArrayList getMailPoolDetails(ArrayList mailPoolDetails)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		
		String groupId = (String) mailPoolDetails.get(0);

		query.append("  SELECT				");		
		query.append("		a.mail_Id,		");		
		query.append("		a.mail_to,		");
		query.append("		a.subject,		");
		query.append("		a.created_date,	");
		query.append("		a.send_date,		");		
		query.append("		a.send_flag, 		");
		query.append("		a.mail_from, 		");
		query.append("		a.mail_reply, 		");
		query.append("		a.attachmentFlag	");
		query.append("  FROM					");
		query.append("		mail_pool a,	 	");				
		query.append("		GroupEventMap b		");
		query.append("	WHERE				 	");	
		query.append("		a.eventId=b.eventId	");
		query.append("	AND	b.groupId=?			");
		//query.append("	AND created_date BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) AND " + rgUtil.convertDateFormat("CONVERT(datetime,? + '  23:59',104) ") + "");
		query.append("	AND created_date BETWEEN " + rgUtil.convertDateFormat("" + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + "",groupId) + " AND " + rgUtil.convertDateFormat("" + rgUtil.convertDateFormat("CONVERT(datetime,? + '  23:59',104)",groupId) + "",groupId) + "");

		params.add((String)mailPoolDetails.get(0)); 
		paramTypes.add(0);	
		params.add((String)mailPoolDetails.get(1)); 
		paramTypes.add(0);	
		params.add((String)mailPoolDetails.get(2)); 
		paramTypes.add(0);	
		
		if (!((String)mailPoolDetails.get(3)).equals(""))	
		{
			query.append("  AND a.eventId IN (SELECT eventId FROM EventMaster WHERE eventName= ?	)  ");

			params.add((String)mailPoolDetails.get(3));
			paramTypes.add(0);
		}

		if (!((String)mailPoolDetails.get(4)).equals(""))	
		{
			query.append("  AND a.mail_to = ?	");

			params.add((String)mailPoolDetails.get(4));
			paramTypes.add(0);
		}

		query.append(" ORDER BY a.created_date DESC				");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)mailPoolDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMailPoolDetails", "Activity.java", "Activity", t, Logger.CRITICAL, (String) mailPoolDetails.get(0));
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
			
		}

		return result;
	}
	
	public int addUserActivityAuditLog(ArrayList auditData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) auditData.get(0));
		
		try
		{
			insQry.append(" INSERT INTO	UserActivityAuditLog(			");
			insQry.append("		groupId,								");//0
			insQry.append("		raalGroupId,							");//1
			insQry.append("		raalCode,								");//2
			insQry.append("		raalDesc,								");//3
			insQry.append("		comments,								");//4
			insQry.append("		infoData,								");//5
			insQry.append("		createdBy,								");//6
			insQry.append("		createdUlId,							");//7
			insQry.append("		createdDate) 							");//8
			insQry.append("		VALUES (?,?,?,?,?,?,?,?," + currentdatetime + ")	");

			params.add((String)auditData.get(0));
			paramTypes.add(0);
			params.add((String)auditData.get(1));
			paramTypes.add(0);
			params.add((String)auditData.get(2));
			paramTypes.add(0);
			params.add((String)auditData.get(3));
			paramTypes.add(0);
			params.add((String)auditData.get(4));
			paramTypes.add(0);
			
			params.add((String)auditData.get(6)); //infoData
			paramTypes.add(0);
			
			params.add((String)auditData.get(5));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);

			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)auditData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in addUserActivityAuditLog inner", "Activity.java", "Activity", t, Logger.CRITICAL, (String) auditData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addUserActivityAuditLog outer", "Activity.java", "Activity", t, Logger.CRITICAL, (String) auditData.get(0));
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
}
