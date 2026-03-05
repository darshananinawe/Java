/*
 * @(#)Event.java	23-April-2012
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
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			Event

*  Class Description:	This class use to manage Event details.

*  Methods List:         
  
    public int addEventMaster(ArrayList eventMasterInfo);
	
	public ArrayList getEventMasterDetails(String eventId, String groupId);
	
	public int modifyEvent(ArrayList eventMasterData);
	
	public ArrayList getEventMasterList(String groupId);
	
	public int addGroupEventMap(ArrayList groupInfo);
	
	public int checkGroupEventMapExists(String groupId, String eventId);
	
	public int modifyGroupEventMap(ArrayList grpEventInfo);

	public ArrayList getGroupEventDetail(String groupId, String eventId);
	
	public int mapGroupEvent(ArrayList grpEventInfo);
	
	public ArrayList getGroupEventList(String groupId);
	
	public ArrayList getGroupSmsProviderDetail(String groupId,String smsProviderId,String countryCode);
	
	public ArrayList getSmsServiceProviderList();
	
	public int mapGroupSms(ArrayList grpSmsInfo);
	
	public int addSmsServiceProviderData(ArrayList addSmsService);
	
	public ArrayList getGroupSmsProviderList(String groupId);
	
	public int modifyGroupSMSMap(ArrayList grpSmsInfo);
	
	public ArrayList getEventType(String groupId);

	public ArrayList getActiveEventMasterList(ArrayList eventInfo);

	public ArrayList getEventDetails(ArrayList eventInfo);
	
	public ArrayList getActiveGroupEventList(ArrayList eventInfo);

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addEventAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Avenues
*/
public class Event implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Event(){

		repository = new SQLRepository();
	}
	
	public int addEventMaster(ArrayList eventMasterInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)eventMasterInfo.get(11));
		try
		{
			int result = checkEventMasterExists((String)eventMasterInfo.get(1), (String)eventMasterInfo.get(11));

			if (result != -9)
			{
				insQry.append(" INSERT INTO	EventMaster(						");
				insQry.append("		eventName,									");  
				insQry.append("		description,								"); 
				insQry.append("		eventType,									"); 
				insQry.append("		eventRaiseTo,								"); 
				insQry.append("		escallationIds,								"); 
				insQry.append("		contentType,								"); 
				insQry.append("		contentFileName,							"); 
				insQry.append("		subject,									"); 
				insQry.append("		content,									"); 
				insQry.append("		methodName,									"); 
				insQry.append("		isActive,									");                        
				insQry.append("		createdBy,									"); 
				insQry.append("		createdUlId,								");
				insQry.append("		createdDate,								");								
				
				if(!"ALN".equalsIgnoreCase((String)eventMasterInfo.get(11))) {
					insQry.append("		updatedBy,									"); 
					insQry.append("		updatedDate,								");
				}
				
				insQry.append("		 updatedUlId) VALUES (						"); 							                                                   
				insQry.append("		 ?, ?, ?, ?, ?, ?, ?,?,?,					");								     
				insQry.append("		?,	?,	?, ?, " + currentdatetime + ", 	");	
				
				if(!"ALN".equalsIgnoreCase((String)eventMasterInfo.get(11))) {
					insQry.append("		? ," + currentdatetime + ",							");	
				}
											      
				insQry.append("		? )							");
				
				params.add(((String)eventMasterInfo.get(1)).toUpperCase()); 
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(2)); 
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(3));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(4));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(5));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(6));
				paramTypes.add(0);
				params.add(((String)eventMasterInfo.get(7)).toUpperCase());
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(8));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(9));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(10));
				paramTypes.add(0);
				params.add("Y");			
				paramTypes.add(0);
				//params.add("-7");
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				//params.add("-7");
				
				if(!"ALN".equalsIgnoreCase((String)eventMasterInfo.get(11))) {
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
				}
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)eventMasterInfo.get(11));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addEventMaster", "EventMaster.java", "EventMaster", t, Logger.CRITICAL, (String)eventMasterInfo.get(11));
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
			Logger.log("Error in addEventMaster", "EventMaster.java", "EventMaster", t, Logger.CRITICAL, (String)eventMasterInfo.get(11));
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

	private int checkEventMasterExists(String eventName, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT eventName FROM EventMaster WHERE upper(eventName) = upper( ? )");

		params.add(eventName);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkEventMasterExists : "+selectRecordQry.toString(), "EventMaster.java", "EventMaster", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkEventMasterExists", "EventMaster.java", "EventMaster", t, Logger.CRITICAL,groupId);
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
	
	public ArrayList getEventMasterList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT					");
		query.append("		eventId,			");
		query.append("		eventName	,		");
		query.append("		description			");
		query.append(" FROM						");
		query.append("		EventMaster	 		");
		//query.append(" WHERE				    ");
		//query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		eventName			");

		try
		{
			//Logger.log("getEventMasterList"+query, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEventMasterList", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getEventMasterDetails(String eventId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");
		query.append("		eventId,			    ");  
		query.append("		eventName,			    ");  
		query.append("		description,			");  
		query.append("		eventType,			    ");
		query.append("		eventRaiseTo,			"); 
		query.append("		escallationIds,			"); 
		query.append("		contentType,			"); 
		query.append("		contentFileName,		"); 
		query.append("		subject,				"); 
		query.append("		content,				"); 
		query.append("		methodName,			    "); 
		query.append("		isActive				");
		query.append(" FROM							");
		query.append("		EventMaster				");
		query.append(" WHERE					    ");
		query.append("		eventId = ?				");
		
		params.add(eventId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getEventMasterDetails"+query, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEventMasterDetails", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifyEvent(ArrayList eventMasterData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	EventMaster  SET		");
			updQry.append("		eventName		= ?,		");  
			updQry.append("		description		= ?,		");	 
			updQry.append("		eventType		= ?,		"); 
			updQry.append("		eventRaiseTo	= ?,		"); 
			updQry.append("		escallationIds	= ?,		"); 
			updQry.append("		contentType		= ?,		"); 
			updQry.append("		contentFileName	= ?,		"); 
			updQry.append("		subject			= ?,		"); 
			updQry.append("		content			= ?,		"); 
			updQry.append("		methodName		= ?,		"); 
			updQry.append("		isActive		= ?,		"); 
			updQry.append("		updatedBy		= ?,		");
			updQry.append("		updatedUlId		= ?			");
			updQry.append(" WHERE	eventId	= ?				"); 

			params.add((String)eventMasterData.get(1));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(2));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(3));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(4));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(5));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(6));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(7));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(8));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(9));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(10));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(11));
			paramTypes.add(0);

			if("ALN".equalsIgnoreCase((String)eventMasterData.get(12))) {
				
				params.add((String)eventMasterData.get(13));
				paramTypes.add(0);
			}
			else {
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
			}
				
			
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			params.add((String)eventMasterData.get(0));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)eventMasterData.get(12));	
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyEventMasterAction", "Event.java", "Event", t, Logger.CRITICAL, (String)eventMasterData.get(12));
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
	
	public int addGroupEventMap(ArrayList groupInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupInfo.get(1));
		try
		{
			int result = checkGroupEventMapExists((String)groupInfo.get(1), (String)groupInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupEventMap (		");
				insQry.append("		groupId,					");
				insQry.append("		eventId,					");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdUlId,				");
				insQry.append("		createdDate,				");
				insQry.append("		updatedBy,					");
				insQry.append("		updatedUlId,				");
				insQry.append("		updatedDate)				");	
				insQry.append("	VALUES (?, ?, 'Y', ?, ?, " + currentdatetime + ", ?, ?, " + currentdatetime + " )	");
			
				params.add(((String)groupInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)groupInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				//params.add(((String)groupInfo.get(0)).toUpperCase());
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				//params.add(((String)groupInfo.get(0)).toUpperCase());
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);

				try 
				{
					//Logger.log("addGroupEventMap : "+insQry.toString(), "GroupEventMap.java", "GroupEventMap", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupInfo.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroupEventMap", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL, (String)groupInfo.get(1));
					insertResult = -1;
				}
				finally
				{
					insQry     =  null;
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
			Logger.log("Error in addGroupEventMap", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL, (String)groupInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry     =  null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int checkGroupEventMapExists(String groupId, String eventId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupEventMap WHERE groupId = upper( ? ) and upper(eventId) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(eventId);
		paramTypes.add(0);
		
		try
		{
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}

			//Logger.log("checkGroupEventMapExists : "+selectRecordQry.toString(), "GroupEventMap.java", "GroupEventMap", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupEventMapExists", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     =  null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public int modifyGroupEventMap(ArrayList grpEventInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		       				 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpEventInfo.get(1));
		
		try
		{
			for(int x=1; x < grpEventInfo.size(); x = x+3)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupEventMap SET		");
				updQry.append("		isActive	= ? ,			");
				updQry.append("		updatedBy	= ? ,			");
				updQry.append("		updatedUlId	= ? ,			");
				updQry.append("		updatedDate	= " + currentdatetime + "		");	
				updQry.append("	WHERE 							");
				updQry.append("		groupId		= ?				");
				updQry.append("	AND	eventId		= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpEventInfo.get(x+2));
				paramTypes.add(0);
				//params.add((String)grpEventInfo.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)grpEventInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpEventInfo.get(x+1));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupEventMap : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpEventInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupEventMap", "Group.java", "Group", t, Logger.CRITICAL, (String)grpEventInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupEventMap", "Group.java", "Group", t, Logger.CRITICAL, (String)grpEventInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;	
		}

		return insertResult;
	} 
	
	public ArrayList getGroupEventDetail(String groupId, String eventId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");//0
		query.append(" 		b.eventId,								");
		query.append(" 		b.eventName,							");
		query.append(" 		b.description,							");
		query.append(" 		b.eventType,							");
		query.append(" 		b.eventRaiseTo,							");//5
		query.append(" 		b.escallationIds,						");//6 from EventMaster
		query.append(" 		b.contentType,							");
		query.append(" 		b.contentFileName,						");
		query.append(" 		a.subject,								");
		query.append(" 		a.content,								");//10
		query.append(" 		a.methodName,							");
		query.append(" 		a.isActive,								");
		query.append(" 		b.subject,								");
		query.append(" 		b.content,								");
		query.append(" 		b.methodName,							");//15
		query.append(" 		a.escallationIds						");//16 from GroupEventMap
		query.append(" FROM											");
		query.append(" 		EventMaster b LEFT JOIN 				");
		query.append(" 			(SELECT 							");
		query.append(" 				groupId, 						");
		query.append(" 				eventId, 						");
		query.append(" 				subject, 						");
		query.append(" 				content, 						");
		query.append(" 				methodName, 					");
		query.append(" 				isActive, 						");
		query.append(" 				escallationIds 					");
		query.append(" 			 FROM 								");
		query.append(" 				GroupEventMap 					");
		query.append(" 			 WHERE 								");
		query.append(" 					groupId = ? 				");
		query.append(" 			 AND	eventId = ?					");
		query.append(" 			) a ON 	a.eventId = b.eventId		");
		query.append(" WHERE 										");
		query.append(" 		b.eventId = ?							");

		params.add(groupId);
		paramTypes.add(0);
		params.add(eventId);
		paramTypes.add(0);
		params.add(eventId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupEventDetail Query : " + query + "\n Param : " + params, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupEventDetail", "Event.java", "Event", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}	
	
	public int mapGroupEvent(ArrayList grpEventInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int result		        		= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpEventInfo.get(1));
		
		try
		{
			if (((String)grpEventInfo.get(3)).equals("I"))
			{
				insQry.append(" INSERT INTO GroupEventMap (		");
				insQry.append("		groupId,					");//0
				insQry.append("		eventId,					");//1
				insQry.append("		subject,					");//2
				insQry.append("		content,					");//3
				insQry.append("		methodName,					");//4
				insQry.append("		isActive,					");//5
				insQry.append("		createdBy,					");//6
				insQry.append("		createdUlId,				");
				insQry.append("		createdDate,				");//7
				insQry.append("		updatedBy,					");//8
				insQry.append("		updatedUlId,				");//8
				insQry.append("		updatedDate,				");	//9
				insQry.append("		escallationIds,				");	//10
				insQry.append("		attachmentFlag,				");	//11
				insQry.append("		attachmentContent,			");	//12
				insQry.append("		attachmentFileName)			");	//13
				insQry.append("	VALUES (?, ?, ? , ? , ? , 'Y', ?, ?, " + currentdatetime + ", ?, ? , " + currentdatetime + " ,?, 'N', ?, ?)	");
			
				params.add(((String)grpEventInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(2)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(4)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(5)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(6)));
				paramTypes.add(0);
				//params.add(((String)grpEventInfo.get(0)));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				//params.add(((String)grpEventInfo.get(0)).toUpperCase());
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(8)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(10)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(11)));
				paramTypes.add(0);

				try 
				{
					//Logger.log("mapGroupEvent insert query : "+insQry.toString(), "GroupEventMap.java", "GroupEventMap", null, Logger.INFO);
					result = repository.executeQuery(insQry, params, paramTypes, (String)grpEventInfo.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupEvent", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL, (String)grpEventInfo.get(1));
					result = -1;
				}
				finally
				{
					insQry     =  null;
					params     = null;
					paramTypes = null;
				}
			}
			else
			{
				updQry.append(" UPDATE	GroupEventMap  SET		");
				updQry.append("		subject			= ?,		");  
				updQry.append("		content			= ?,		");	 
				updQry.append("		methodName		= ?,		"); 
				updQry.append("		isActive		= ?,		"); 
				updQry.append("		updatedBy		= ?,		"); 
				updQry.append("		updatedUlId		= ?,		"); 
				updQry.append("		updatedDate		= " + currentdatetime + ", ");
				updQry.append("		escallationIds	= ?,		"); 				
				updQry.append("		attachmentFlag	= ?	,		"); 
				updQry.append("		attachmentContent	= ?	,	"); 
				updQry.append("		attachmentFileName	= ?		"); 
				updQry.append(" WHERE	groupId	= ?				"); 
				updQry.append(" AND		eventId	= ?				"); 
				
				params.add(((String)grpEventInfo.get(4)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(5)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(6)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(7)));
				paramTypes.add(0);
				//params.add((String)grpEventInfo.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(8)));
				paramTypes.add(0);//escallationIds
				params.add(((String)grpEventInfo.get(9)));
				paramTypes.add(0);//attachmentFlag
				params.add(((String)grpEventInfo.get(10)));
				paramTypes.add(0);//attachmentContent
				params.add(((String)grpEventInfo.get(11)));
				paramTypes.add(0);//attachmentFileName
				params.add(((String)grpEventInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(2)).toUpperCase());
				paramTypes.add(0);
			
				try 
				{
					//Logger.log("mapGroupEvent update query : "+insQry.toString(), "GroupEventMap.java", "GroupEventMap", null, Logger.INFO);
					result = repository.executeQuery(updQry, params, paramTypes, (String)grpEventInfo.get(1));	
				}
				catch(Throwable t)
				{
					Logger.log("Error in modifyEventMasterAction", "Event.java", "Event", t, Logger.CRITICAL, (String)grpEventInfo.get(1));
					result = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupEventMap", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL, (String)grpEventInfo.get(1));
			result = -1;
		}
		finally
		{
			updQry	   = null; 
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getGroupEventList(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		a.groupName,						");
		query.append(" 		b.eventId,							");
		query.append(" 		b.eventName, 						");
		query.append("		c.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupMaster a, 						");
		query.append(" 		EventMaster b, 						");
		query.append(" 		GroupEventMap c						");
		query.append(" WHERE 									");
		query.append(" 	    a.groupId = c.groupId 				");
		query.append(" AND	b.eventId = c.eventId				");
		query.append(" AND	a.groupId = ?						");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupEventList", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int addSmsServiceProviderData(ArrayList smsServiceProviderData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer insertQry			= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)smsServiceProviderData.get(7));
		try
		{
			insertQry.append("	INSERT INTO SMSServiceProvider(	 ");        
			insertQry.append("		smsProviderName,			 ");        
			insertQry.append("		smsProviderDesc,			 ");        
			insertQry.append("		smsUserId,					 ");        
			insertQry.append("		smsUserPassword,			 ");        
			insertQry.append("		smsPostingURL,				 ");        
			insertQry.append("		smsResponseURL,				 ");        
			insertQry.append("		smsTextLength,				 ");        
			insertQry.append("		isActive,					 ");        
			insertQry.append("		createdDate,				 ");        
			insertQry.append("		updatedDate )				 ");        
			insertQry.append("	VALUES(							 ");        
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		'Y',						 ");	                            
			insertQry.append("		" + currentdatetime + ",					 ");	                            
			insertQry.append("		" + currentdatetime + ")					 ");	
			
			params.add((String)smsServiceProviderData.get(0));   
			paramTypes.add(0);                                                                    
			params.add((String)smsServiceProviderData.get(1));                   
			paramTypes.add(0);                                        
			params.add((String)smsServiceProviderData.get(2));   
			paramTypes.add(0);                                        
			params.add((String)smsServiceProviderData.get(3));                   
			paramTypes.add(0);                                        
			params.add((String)smsServiceProviderData.get(4));                   
			paramTypes.add(0);                                        
			params.add((String)smsServiceProviderData.get(5));                   
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(6));                   
			paramTypes.add(0);
			
			try 
			{
				//Logger.log("addSmsServiceProvider : "+insQry.toString(), "addSmsServiceProvider.java", "addSmsServiceProvider", null, Logger.INFO);
				insertResult = repository.executeQuery(insertQry, params, paramTypes, (String)smsServiceProviderData.get(7));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addSmsServiceProvider", "Event.java", "Event", t, Logger.CRITICAL, (String)smsServiceProviderData.get(7));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addSmsServiceProvider", "Event.java", "Event", t, Logger.CRITICAL, (String)smsServiceProviderData.get(7));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insertQry  = null;
		}
		return insertResult;

	}
	
	public ArrayList getSmsServiceProviderData(String groupId)
	{

		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("	SELECT					");
			selectQry.append("		smsProviderId,		");
			selectQry.append("		smsProviderName		");
			selectQry.append("	FROM					");
			selectQry.append("		SMSServiceProvider	");

			try
			{
				//Logger.log("getSmsServiceProviderData"+selectQry + " \n  params : " + params, "Event.java", "Event", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in modifySmsServiceProvider() ", "Event.java", "Event", t, Logger.CRITICAL,groupId);
			}
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getSmsServiceProviderData() ", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList getSmsProviderDetails(String smsProviderId,String groupId)
	{

		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("	SELECT					");
			selectQry.append("		 smsProviderId,		");	
			selectQry.append("		 smsProviderName,	");			
			selectQry.append("		 smsProviderDesc,	");			
			selectQry.append("		 smsUserId,      	");			
			selectQry.append("		 smsUserPassword,	");			
			selectQry.append("		 smsPostingURL,  	");			
			selectQry.append("		 smsTextLength,  	");			
			selectQry.append("		 isActive       	");			
			selectQry.append("	FROM					");			
			selectQry.append("		SMSServiceProvider	");
			selectQry.append("	WHERE					");
			selectQry.append("	smsProviderId=?			");

			params.add(smsProviderId);
			paramTypes.add(0);

			try
			{
				Logger.log("getSmsProviderDetails"+selectQry + " \n  params : " + params, "Event.java", "Event", null, Logger.INFO,groupId);
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getSmsProviderDetails() ", "Event.java", "Event", t, Logger.CRITICAL,groupId);
			}
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getSmsProviderDetails() ", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int modifySmsServiceProvider(ArrayList smsServiceProviderData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)smsServiceProviderData.get(8));
		
		try
		{
			updQry.append(" UPDATE	SMSServiceProvider  SET			");
			updQry.append("		smsProviderName		= ?,			");	
			updQry.append("		smsProviderDesc	    = ?,			");	
			updQry.append("		smsUserId			= ?,			");	
			updQry.append("		smsUserPassword		= ?,			");	
			updQry.append("		smsPostingURL	    = ?,			");
			updQry.append("		smsTextLength		= ?,			");
			updQry.append("		isActive	        = ?,			");
			updQry.append("		updatedDate	        = " + currentdatetime + "		");
			updQry.append(" WHERE									");
			updQry.append("		smsProviderId       = ?				");

			params.add((String)smsServiceProviderData.get(1));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(2));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(3));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(4));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(5));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(6));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(7));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(0));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)smsServiceProviderData.get(8));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySmsServiceProvider", "Event.java", "Event", t, Logger.CRITICAL, (String)smsServiceProviderData.get(8));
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
	
	public ArrayList getGroupSmsProviderDetail(String groupId,String smsProviderId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT											");
		query.append("		a.groupId,									");
		query.append(" 		b.smsProviderId,							");
		query.append(" 		b.smsProviderName,							");
		query.append(" 		b.smsUserId,								");
		query.append(" 		b.smsPostingURL,							");
		query.append(" 		b.smsTextLength,							");
		query.append(" 		a.countryCode,								");
		query.append(" 		a.smsFrom,									");
		query.append(" 		a.isActive									");
		query.append(" FROM												");
		query.append(" 		SMSServiceProvider b LEFT JOIN				");
		query.append(" 		( SELECT									");
		query.append(" 		groupId,									");
		query.append(" 		smsProviderId,								");
		query.append(" 		countryCode,								");
		query.append(" 		smsFrom,									");
		query.append(" 		isActive									");
		query.append(" FROM												");
		query.append("		GroupSMSServiceProvider						");
		query.append(" WHERE											");
		query.append("		groupId = ?									");
		query.append("		AND countryCode = ?							");
		query.append("		AND smsProviderId = ?						");
		query.append(" 		) a ON 	a.smsProviderId = b.smsProviderId   ");
		query.append(" WHERE											");
		query.append("      b.smsProviderId = ?							");
		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);		
		params.add(smsProviderId);
		paramTypes.add(0);
		params.add(smsProviderId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupSmsProviderDetail", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getSmsServiceProviderList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT					 ");
		query.append("		smsProviderId,		 ");
		query.append("		smsProviderName		 ");
		query.append(" FROM						 ");
		query.append("		SMSServiceProvider	 ");		

		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSmsServiceProviderList", "Sms.java", "Sms", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int mapGroupSms(ArrayList grpSmsInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int result		        		= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpSmsInfo.get(1));
		
		try
		{
			if (((String)grpSmsInfo.get(3)).equals("I"))
			{

				insQry.append(" INSERT INTO GroupSMSServiceProvider (					");
				insQry.append("		groupId,											");
				insQry.append("		smsProviderId,										");
				insQry.append("		countryCode,										");
				insQry.append("		smsFrom,											");
				insQry.append("		isActive,											");
				insQry.append("		createdBy,											");
				insQry.append("		createdDate,										");
				insQry.append("		updatedBy,											");
				insQry.append("		updatedDate)										");	
				insQry.append("	VALUES (?, ?, ? , ? , 'Y', ?, " + currentdatetime + ", ?," + currentdatetime + " )	");
			
				params.add(((String)grpSmsInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(2)));
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(5)));
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(4)));
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(0)));
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(0)).toUpperCase());
				paramTypes.add(0);

				try 
				{
					result = repository.executeQuery(insQry, params, paramTypes, (String)grpSmsInfo.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupSms", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL, (String)grpSmsInfo.get(1));
					result = -1;
				}
				finally
				{
					insQry     =  null;
					params     = null;
					paramTypes = null;
				}
			}
			else
			{
			

				updQry.append(" UPDATE	GroupSMSServiceProvider  SET		");
				updQry.append("		smsFrom			= ?,					");	 
				updQry.append("		isActive		= ?,					"); 
				updQry.append("		updatedBy		= ?,					"); 
				updQry.append("		updatedDate		= " + currentdatetime + "				"); 
				updQry.append(" WHERE	 groupId	= ?						"); 
				updQry.append(" AND		smsProviderId	= ?					");
				updQry.append(" AND		countryCode =  ?					");				
				
				
				params.add(((String)grpSmsInfo.get(4))); //sms from
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(6))); //isActive
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(0)); //updatedBy
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(1)).toUpperCase()); //group id
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(2))); //sms provider id
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(5)).toUpperCase()); //country code
				paramTypes.add(0);
			
				try 
				{
					result = repository.executeQuery(updQry, params, paramTypes, (String)grpSmsInfo.get(1));	
				}
				catch(Throwable t)
				{
					Logger.log("Error in mapGroupSms", "Event.java", "Event", t, Logger.CRITICAL, (String)grpSmsInfo.get(1));
					result = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupSmsServiceProvider", "Event.java", "Event", t, Logger.CRITICAL, (String)grpSmsInfo.get(1));
			result = -1;
		}
		finally
		{
			updQry	   = null; 
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getGroupSmsProviderList(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		a.groupName,						");
		query.append(" 		c.smsProviderId,					");
		query.append(" 		c.smsProviderName,					");
		query.append(" 		d.countryCode, 						");
		query.append("		d.country,							");
		query.append("		b.smsFrom,							");
		query.append("		b.isActive						    ");
		query.append(" FROM 									");
		query.append(" 		GroupMaster a, 						");
		query.append(" 		GroupSMSServiceProvider b, 			");
		query.append(" 		SMSServiceProvider c, 				");
		query.append(" 		Country d							");
		query.append(" WHERE 									");
		query.append(" 	    a.groupId        = b.groupId 		");
		query.append(" AND	b.smsProviderId  = c.smsProviderId	");
		query.append(" AND	b.countryCode    = d.countryCode	");
		query.append(" AND	a.groupId        = ?				");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupSmsProviderList", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifyGroupSMSMap(ArrayList grpSmsInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		       				 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpSmsInfo.get(1));
		
		try
		{
			for(int x=1; x < grpSmsInfo.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupSMSServiceProvider SET		");
				updQry.append("		isActive	= ? ,					");
				updQry.append("		updatedBy	= ? ,					");
				updQry.append("		updatedDate	= " + currentdatetime + "				");	
				updQry.append("	WHERE 									");
				updQry.append("		groupId				= ?				");
				updQry.append("	AND	smsProviderId		= ?				");
				updQry.append("	AND	countryCode			= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpSmsInfo.get(x+3));
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(0));
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(x+2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpSmsInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupSMSMap", "Event.java", "Event", t, Logger.CRITICAL, (String)grpSmsInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupSMSMap", "Event.java", "Event", t, Logger.CRITICAL, (String)grpSmsInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;	
		}

		return insertResult;
	} 
	
	public ArrayList getEventType(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT	DISTINCT		");
		query.append("		eventType			");
		query.append(" FROM						");
		query.append("		EventMaster	 		");
		query.append("	WHERE	 				");
		query.append("		isActive = 'Y'	 	");
		query.append(" ORDER BY					");
		query.append("		eventType			");

		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEventType", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getActiveEventMasterList(ArrayList eventInfo)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		eventId,			");
		query.append("		eventName			");
		query.append(" FROM						");
		query.append("		EventMaster	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = ?		");
		query.append(" ORDER BY					");
		query.append("		eventName			");

		params.add((String) eventInfo.get(0));
		paramTypes.add(0);

		try
		{
			//Logger.log("getEventMasterList"+query, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, (String) eventInfo.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveEventMasterList", "Event.java", "Event", t, Logger.CRITICAL, (String) eventInfo.get(1));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getEventDetails(ArrayList eventInfo)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		a.eventId,			");
		query.append("		b.eventName,		");
		query.append("		b.description,		");
		query.append("		b.eventRaiseTo RaiseTo,			");
		query.append("		a.subject,			");
		query.append("		replace( a.content, CHAR(13) + CHAR(10), '<BR>' ) content 			");
		query.append(" FROM						");
		query.append("		GroupEventMap a	 ,	");
		query.append("		EventMaster b 		");
		query.append(" WHERE				    ");
		query.append("		a.eventId = b.eventId 	");
		query.append("	AND	a.isActive  = ? 	");
		query.append("	AND a.groupID = ? 		");
		query.append("	AND b.eventType = ? 	");

		if(!((String) eventInfo.get(3)).equals(""))
			query.append("	AND b.eventId = ? 		");

		params.add((String) eventInfo.get(0));
		paramTypes.add(0);
		params.add((String) eventInfo.get(1));
		paramTypes.add(0);
		params.add((String) eventInfo.get(2));
		paramTypes.add(0);

		if(!((String) eventInfo.get(3)).equals(""))
		{
			params.add((String) eventInfo.get(3));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getEventMasterList"+query, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query , params , paramTypes,(String) eventInfo.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEventDetails", "Event.java", "Event", t, Logger.CRITICAL, (String) eventInfo.get(1));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getActiveGroupEventList(ArrayList eventInfo)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT						");
		query.append("		a.eventId,				");
		query.append("		a.eventName				");
		query.append(" FROM							");
		query.append("		EventMaster	a,			");
		query.append("		GroupEventMap b			");
		query.append(" WHERE						");
		query.append("		a.eventId = b.eventId	");
		query.append(" AND	b.groupId = ?			");
		query.append(" AND	b.isActive = ?			");
		query.append(" ORDER BY						");
		query.append("		eventName				");

		params.add((String) eventInfo.get(0));
		paramTypes.add(0);
		params.add((String) eventInfo.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String) eventInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupEventList", "Event.java", "Event", t, Logger.CRITICAL, (String) eventInfo.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int addWAServiceProviderData(ArrayList waServiceProviderData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer insertQry			= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)waServiceProviderData.get(7));
		
		try
		{
			insertQry.append("	INSERT INTO WAServiceProvider(	 ");        
			insertQry.append("		waProviderName,				 ");        
			insertQry.append("		waProviderDesc,				 ");        
			insertQry.append("		waUserId,					 ");        
			insertQry.append("		waUserPassword,				 ");        
			insertQry.append("		waPostingURL,				 ");        
			insertQry.append("		waResponseURL,				 ");        
			insertQry.append("		waTextLength,				 ");        
			insertQry.append("		isActive,					 ");        
			insertQry.append("		createdDate,				 ");        
			insertQry.append("		updatedDate )				 ");        
			insertQry.append("	VALUES(							 ");        
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		'Y',						 ");	                            
			insertQry.append("		" + currentdatetime + ",	");	                            
			insertQry.append("		" + currentdatetime + ")	");	
			
			params.add((String)waServiceProviderData.get(0));   
			paramTypes.add(0);                                                                    
			params.add((String)waServiceProviderData.get(1));                   
			paramTypes.add(0);                                        
			params.add((String)waServiceProviderData.get(2));   
			paramTypes.add(0);                                        
			params.add((String)waServiceProviderData.get(3));                   
			paramTypes.add(0);                                        
			params.add((String)waServiceProviderData.get(4));                   
			paramTypes.add(0);                                        
			params.add((String)waServiceProviderData.get(5));                   
			paramTypes.add(0);
			params.add((String)waServiceProviderData.get(6));                   
			paramTypes.add(0);
			
			try 
			{
				//Logger.log("addWAServiceProvider : "+insQry.toString(), "addWAServiceProvider.java", "addWAServiceProvider", null, Logger.INFO);
				insertResult = repository.executeQuery(insertQry, params, paramTypes, (String)waServiceProviderData.get(7));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addWAServiceProvider", "Event.java", "Event", t, Logger.CRITICAL, (String)waServiceProviderData.get(7));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addWAServiceProvider", "Event.java", "Event", t, Logger.CRITICAL, (String)waServiceProviderData.get(7));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insertQry  = null;
		}
		return insertResult;

	}
	
	public ArrayList getWAServiceProviderData(String groupId)
	{

		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("	SELECT					");
			selectQry.append("		waProviderId,		");
			selectQry.append("		waProviderName		");
			selectQry.append("	FROM					");
			selectQry.append("		WAServiceProvider	");

			try
			{
				//Logger.log("getWAServiceProviderData"+selectQry + " \n  params : " + params, "Event.java", "Event", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in modifyWAServiceProvider() ", "Event.java", "Event", t, Logger.CRITICAL,groupId);
			}
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getWAServiceProviderData() ", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList getWAProviderDetails(String waProviderId,String groupId)
	{

		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("	SELECT					");
			selectQry.append("		 waProviderId,		");	
			selectQry.append("		 waProviderName,	");			
			selectQry.append("		 waProviderDesc,	");			
			selectQry.append("		 waUserId,      	");			
			selectQry.append("		 waUserPassword,	");			
			selectQry.append("		 waPostingURL,  	");			
			selectQry.append("		 waTextLength,  	");			
			selectQry.append("		 isActive       	");			
			selectQry.append("	FROM					");			
			selectQry.append("		WAServiceProvider	");
			selectQry.append("	WHERE					");
			selectQry.append("		waProviderId = ?	");

			params.add(waProviderId);
			paramTypes.add(0);

			try
			{
				Logger.log("getWAProviderDetails"+selectQry + " \n  params : " + params, "Event.java", "Event", null, Logger.INFO,groupId);
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getWAProviderDetails() ", "Event.java", "Event", t, Logger.CRITICAL,groupId);
			}
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getWAProviderDetails() ", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int modifyWAServiceProvider(ArrayList waServiceProviderData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)waServiceProviderData.get(8));
		
		try
		{
			updQry.append(" UPDATE	WAServiceProvider  SET			");
			updQry.append("		waProviderName		= ?,			");	
			updQry.append("		waProviderDesc	    = ?,			");	
			updQry.append("		waUserId			= ?,			");	
			updQry.append("		waUserPassword		= ?,			");	
			updQry.append("		waPostingURL	    = ?,			");
			updQry.append("		waTextLength		= ?,			");
			updQry.append("		isActive	        = ?,			");
			updQry.append("		updatedDate	        = " + currentdatetime + "		");
			updQry.append(" WHERE									");
			updQry.append("		waProviderId       = ?				");

			params.add((String)waServiceProviderData.get(1));
			paramTypes.add(0);
			params.add((String)waServiceProviderData.get(2));
			paramTypes.add(0);
			params.add((String)waServiceProviderData.get(3));
			paramTypes.add(0);
			params.add((String)waServiceProviderData.get(4));
			paramTypes.add(0);
			params.add((String)waServiceProviderData.get(5));
			paramTypes.add(0);
			params.add((String)waServiceProviderData.get(6));
			paramTypes.add(0);
			params.add((String)waServiceProviderData.get(7));
			paramTypes.add(0);
			params.add((String)waServiceProviderData.get(0));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)waServiceProviderData.get(8));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyWAServiceProvider", "Event.java", "Event", t, Logger.CRITICAL, (String)waServiceProviderData.get(8));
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
	
	public ArrayList getGroupWAProviderDetail(String groupId,String waProviderId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT											");
		query.append("		a.groupId,									");
		query.append(" 		b.waProviderId,								");
		query.append(" 		b.waProviderName,							");
		query.append(" 		b.waUserId,									");
		query.append(" 		b.waPostingURL,								");
		query.append(" 		b.waTextLength,								");
		query.append(" 		a.countryCode,								");
		query.append(" 		a.waFrom,									");
		query.append(" 		a.isActive									");
		query.append(" FROM												");
		query.append(" 		WAServiceProvider b LEFT JOIN				");
		query.append(" 		( SELECT									");
		query.append(" 		groupId,									");
		query.append(" 		waProviderId,								");
		query.append(" 		countryCode,								");
		query.append(" 		waFrom,										");
		query.append(" 		isActive									");
		query.append(" FROM												");
		query.append("		GroupWAServiceProvider						");
		query.append(" WHERE											");
		query.append("		groupId = ?									");
		query.append("		AND countryCode = ?							");
		query.append("		AND waProviderId = ?						");
		query.append(" 		) a ON 	a.waProviderId = b.waProviderId		");
		query.append(" WHERE											");
		query.append("      b.waProviderId = ?							");
		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);		
		params.add(waProviderId);
		paramTypes.add(0);
		params.add(waProviderId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupWAProviderDetail", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getWAServiceProviderList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT					 ");
		query.append("		waProviderId,		 ");
		query.append("		waProviderName		 ");
		query.append(" FROM						 ");
		query.append("		WAServiceProvider	 ");		

		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWAServiceProviderList", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int mapGroupWA(ArrayList grpWAInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int result		        		= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpWAInfo.get(1));
		
		try
		{
			if (((String)grpWAInfo.get(3)).equals("I"))
			{

				insQry.append(" INSERT INTO GroupWAServiceProvider (					");
				insQry.append("		groupId,											");
				insQry.append("		waProviderId,										");
				insQry.append("		countryCode,										");
				insQry.append("		waFrom,											");
				insQry.append("		isActive,											");
				insQry.append("		createdBy,											");
				insQry.append("		createdDate,										");
				insQry.append("		updatedBy,											");
				insQry.append("		updatedDate)										");	
				insQry.append("	VALUES (?, ?, ? , ? , 'Y', ?, " + currentdatetime + ", ?," + currentdatetime + " )	");
			
				params.add(((String)grpWAInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(2)));
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(5)));
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(4)));
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(0)));
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(0)).toUpperCase());
				paramTypes.add(0);

				try 
				{
					result = repository.executeQuery(insQry, params, paramTypes, (String)grpWAInfo.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupWA", "Event.java", "Event", t, Logger.CRITICAL, (String)grpWAInfo.get(1));
					result = -1;
				}
				finally
				{
					insQry     =  null;
					params     = null;
					paramTypes = null;
				}
			}
			else
			{
			

				updQry.append(" UPDATE	GroupWAServiceProvider  SET		");
				updQry.append("		waFrom			= ?,					");	 
				updQry.append("		isActive		= ?,					"); 
				updQry.append("		updatedBy		= ?,					"); 
				updQry.append("		updatedDate		= " + currentdatetime + "				"); 
				updQry.append(" WHERE	groupId			= ?					"); 
				updQry.append(" AND		waProviderId	= ?					");
				updQry.append(" AND		countryCode		= ?					");				
				
				
				params.add(((String)grpWAInfo.get(4))); //wa from
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(6))); //isActive
				paramTypes.add(0);
				params.add((String)grpWAInfo.get(0)); //updatedBy
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(1)).toUpperCase()); //group id
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(2))); //wa provider id
				paramTypes.add(0);
				params.add(((String)grpWAInfo.get(5)).toUpperCase()); //country code
				paramTypes.add(0);
			
				try 
				{
					result = repository.executeQuery(updQry, params, paramTypes, (String)grpWAInfo.get(1));	
				}
				catch(Throwable t)
				{
					Logger.log("Error in mapGroupWA", "Event.java", "Event", t, Logger.CRITICAL, (String)grpWAInfo.get(1));
					result = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupWAServiceProvider", "Event.java", "Event", t, Logger.CRITICAL, (String)grpWAInfo.get(1));
			result = -1;
		}
		finally
		{
			updQry	   = null; 
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getGroupWAProviderList(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		a.groupName,						");
		query.append(" 		c.waProviderId,						");
		query.append(" 		c.waProviderName,					");
		query.append(" 		d.countryCode, 						");
		query.append("		d.country,							");
		query.append("		b.waFrom,							");
		query.append("		b.isActive						    ");
		query.append(" FROM 									");
		query.append(" 		GroupMaster a, 						");
		query.append(" 		GroupWAServiceProvider b, 			");
		query.append(" 		WAServiceProvider c, 				");
		query.append(" 		Country d							");
		query.append(" WHERE 									");
		query.append(" 	    a.groupId        = b.groupId 		");
		query.append(" AND	b.waProviderId  = c.waProviderId	");
		query.append(" AND	b.countryCode    = d.countryCode	");
		query.append(" AND	a.groupId        = ?				");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupWAProviderList", "Event.java", "Event", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifyGroupWAMap(ArrayList grpWAInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		       				 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpWAInfo.get(1));
		
		try
		{
			for(int x=1; x < grpWAInfo.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupWAServiceProvider SET		");
				updQry.append("		isActive	= ? ,					");
				updQry.append("		updatedBy	= ? ,					");
				updQry.append("		updatedDate	= " + currentdatetime + "				");	
				updQry.append("	WHERE 									");
				updQry.append("		groupId				= ?				");
				updQry.append("	AND	waProviderId		= ?				");
				updQry.append("	AND	countryCode			= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpWAInfo.get(x+3));
				paramTypes.add(0);
				params.add((String)grpWAInfo.get(0));
				paramTypes.add(0);
				params.add((String)grpWAInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpWAInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpWAInfo.get(x+2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpWAInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupWAMap", "Event.java", "Event", t, Logger.CRITICAL, (String)grpWAInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupWAMap", "Event.java", "Event", t, Logger.CRITICAL, (String)grpWAInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;	
		}

		return insertResult;
	}
	
	public int saveDLRResponseData(ArrayList<String> waDLRDataList)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insrtQry = new StringBuffer();
		int insertResult = -1;

		String res = "", msgStatus = "";

		try 
		{					
			//if(((String)waDLRDataList.get(4)).equals("000"))// reasonCode
				//msgStatus = "Read";
			
			insrtQry.append(" INSERT INTO valuefirst_WAResponse (	");
			
			insrtQry.append("		wa_to,						");		
			insrtQry.append("		wa_from,					");		
			insrtQry.append("		wa_time,					");		
			insrtQry.append("		messageStatus,				");	
                
			insrtQry.append("		reasonCode,					");	
			insrtQry.append("		deliverDate,				");	
			insrtQry.append("		statusErr,					");	
			insrtQry.append("		clientGuid,					");	
			insrtQry.append("		clientSeqNo	,				");
			insrtQry.append("		messageId,					");	
                
			insrtQry.append("		circle,						");		
			insrtQry.append("		operator,					");	
			insrtQry.append("		textStatus,					");	
			insrtQry.append("		submitDate,					");	
			insrtQry.append("		msgStatus,					");	
			insrtQry.append("		addParam1,					");	
			insrtQry.append("		addParam2,					");	
			insrtQry.append("		addParam3,					");	
			insrtQry.append("		addParam4,					");	
			insrtQry.append("		addParam5,					");	
                
			insrtQry.append("		ipAddress)					");				
			insrtQry.append(" VALUES (							");
			insrtQry.append("	?, ?, ?, ?,						");
			insrtQry.append("	?, ?, ?, ?, ? , ?,				");
			insrtQry.append("	?, ?, ?, ?, ? , ?, ?, ?, ?, ?, ? )	");		
	
			params.add((String)waDLRDataList.get(0));		//to
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(1));		//from
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(2));		//time
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(3));		//messageStatus
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(4));		//reasonCode
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(5));		//deliverDate
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(6));		//statusErr
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(7));		//clientGuid
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(8));		//clientSeqNo
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(9));		//messageId
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(10));		//circle
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(11));		//operator
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(12));		//textStatus
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(13));		//submitDate
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(14));		//msgStatus
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(15));		//addParam1
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(16));		//addParam2
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(17));		//addParam3
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(18));		//addParam4
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(19));		//addParam5
			paramTypes.add(0);
			params.add((String)waDLRDataList.get(20));		//IP address
			paramTypes.add(0);

			Logger.log("insrtQry : " + insrtQry + "\n params" + params, "waDeliveryReport.java", "waDeliveryReport", null, Logger.INFO);

			insertResult = repository.executeQuery(insrtQry, params, paramTypes, (String)waDLRDataList.get(21));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in insertWhatsAppMsg params : " + params, "waDeliveryReport.java", "waDeliveryReport", t, Logger.CRITICAL);
			insertResult = -1;
		} 
		finally 
		{
			insrtQry = null;
			params = null;
			paramTypes = null;
		}		
		
		return insertResult;
	}
	
	public int sendHealthDaemonMailSMS(String groupId, String mailBody)
	{
		int sendResult = -1;

		try 
		{					
			EventHandler eh = new EventHandler();
			eh.setGroupId(groupId);
			eh.setEventName("ONEREMIT_ALERT_SMS");
			eh.setMailBody(mailBody);
			eh.raiseEvent();
			
			eh = new EventHandler();
			eh.setGroupId(groupId);
			eh.setMailBody(mailBody);
			eh.setEventName("ONEREMIT_ALERT_MAIL");
			eh.raiseEvent();
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in sendHealthDaemonMailSMS params : " + groupId, "HealthDaemon.java", "HealthDaemon", t, Logger.CRITICAL);
			sendResult = -1;
		}		
		
		return sendResult;
	}
}
