/*
 * @(#)Leads.java	04-Oct-2013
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
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;



/**
*  Class Name:			Leads

	*  Class Description:	This class use to manage Leads details.

	*  Methods List:
	  
	  public ArrayList getLeadsAssignedToList(String groupId,String productId)
	
	  public int addLeadsUserMaster(ArrayList userMasterData)
	    
	  public int addLeadsTrackerDtls(ArrayList leadsData)
	  
	  public int modifyLeadsDetailsAssignTo(ArrayList leadsData)
	  
	  public ArrayList getLeadsBatchList(ArrayList leadsData)
	  
	  public int insertLeads(ArrayList statusInfo)
	  
	  public ArrayList getLeadsTrackerStatus(String groupId)
	  
	  public getLeadsTrackerData(String groupId,String status)
	  
	  public ArrayList getLeadsBatchDetails(ArrayList leadsData)
	  
	  public int modifyLeadsDetails(ArrayList leadsData)
	  
	  public int updateLeadsTrackerDtlstComments(ArrayList addComments)
	  
	  public ArrayList getCallingLeadsDetails(ArrayList leadsData, String strSummaryReport)
	  
	  public int removeLeadsDetails(ArrayList leadsData)
	  
	  public ArrayList getLeadsSummaryReportDtls(ArrayList leadsDtls)
	  
	  public ArrayList getIntgUserDtls(String groupId, String productId, String groupLoginId)
	  
	  public ArrayList getChatDetails(ArrayList chatListData)
	  
	  public ArrayList getChatOperatorDetails()
	  
	  public ArrayList getChatCountryDetails()
	  
	  *  Method Description:	

 	  *  List of JSPs associated with this class:	 secure/admin/addLeadsBatch.jsp

 	  *  Version:				1.00, 03-Oct-2013

 	  *  Author:				
	  
*/

public class Leads implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	public Leads() {
		// TODO Auto-generated constructor stub
		
		repository = new SQLRepository();
	}
	
	public ArrayList getLeadsAssignedToList(String groupId,String productId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		userId,				");
		query.append("		groupLoginId,		");
		query.append("		firstName,			");
		query.append("		lastName			");
		query.append(" FROM						");
		query.append("		Intg_UserMaster		");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		query.append(" AND  groupId = ?			");
		query.append(" AND  intgProductId = ?	");

		query.append(" ORDER BY					");
		query.append("		groupLoginId		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(productId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadsAssignedToList", "CRMUserMaster.java", "CRMUserMaster", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addLeadsUserMaster(ArrayList userMasterData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)userMasterData.get(0));
		
		try
		{
				insQry.append(" INSERT INTO LeadsTracker (		");
				insQry.append("		groupId,						");
				insQry.append("		ltBatchName,					");
				insQry.append("		ltBatchDesc,					");
				insQry.append("		assignTo,						");
				insQry.append("		startDate,						");
				insQry.append("		createdDate,					");
				insQry.append("		createdBy,						");
				insQry.append("		isActive ,					    ");
				insQry.append("		status 	) VALUES(				");			
				insQry.append("		?, ?, ?, ?, ?," + currentdatetime + ",?,?,?)	");


				params.add((String)userMasterData.get(0));
				paramTypes.add(0);
				params.add((String)userMasterData.get(1));
				paramTypes.add(0);
				params.add((String)userMasterData.get(2));
				paramTypes.add(0);
				params.add((String)userMasterData.get(3));
				paramTypes.add(0);
				params.add((String)userMasterData.get(4));
				paramTypes.add(0);
				params.add((String)userMasterData.get(5));
				paramTypes.add(0);
				params.add((String)userMasterData.get(6));
				paramTypes.add(0);
				params.add((String)userMasterData.get(7));
				paramTypes.add(0);
					

				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)userMasterData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addLeadsUserMaster", "addLeadsBatchAction.java", "addLeadsBatchAction", t, Logger.CRITICAL, (String)userMasterData.get(0));
					insertResult = -1;
				}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in addLeadsUserMaster", "UserMaster.java", "UserMaster", t, Logger.CRITICAL, (String)userMasterData.get(0));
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
	
	public int addLeadsTrackerDtls(ArrayList leadsData)
	{
		StringBuffer insQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)leadsData.get(10));
		
		try 
		{
			for(int i=1;i<leadsData.size();i=i+10)
			{
				insQry.append("			INSERT INTO LeadsTrackerDtls (    	"); 
				insQry.append("				ltId,							");
				insQry.append("				userId,							");
				insQry.append("				emailId,						");
				insQry.append("				leadsFlag,						");
				insQry.append("				assignTo,						");
				insQry.append("				statusId,						");
				insQry.append("				comments,						");
				insQry.append("				createdDate,					");
				insQry.append("				createdBy,						");
				insQry.append("				updatedDate,					");
				insQry.append("				updatedBy,						");
				insQry.append("				isActive,						");
				insQry.append("				followUpDate,					");
				insQry.append("				followUpTime)					");
				insQry.append("				VALUES(							");
				insQry.append("			             ?,                     	"); //1
				insQry.append("						 ?,                        	");	//2
				insQry.append("						 ?,                        	");	//3
				insQry.append("						 ?,                        	");	//4
				insQry.append("						 ?,                        	");	//5
				insQry.append("						 ?,                        	");	//6
				insQry.append("						 ?,                        	");	//7
				insQry.append("						 " + currentdatetime + ",                	");	
				insQry.append("						 ?,							");	//0
				insQry.append("						 " + currentdatetime + ",                	");	
				insQry.append("						 ?,			            	");	//0
				insQry.append("			             'Y',                      	");
				insQry.append("			             " + rgUtil.convertDateFormat("CONVERT(date,?,104)", (String)leadsData.get(10)) + ",      	"); //8
				insQry.append("			             ?)                      	"); //9
				
				params.add((String)leadsData.get(i));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+1));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+2));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+3));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+4));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+5));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+6));
				paramTypes.add(0);
	
				params.add((String)leadsData.get(i+1));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+1));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+7));
				paramTypes.add(0);
				params.add((String)leadsData.get(i+8));
				paramTypes.add(0);
	
				quries.add(insQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
	
				insQry				= new StringBuffer();
				params				= new ArrayList<Object>();
				paramTypes			= new ArrayList<Integer>();
	
			}		
		
			//Logger.log(" quries : "+quries.toString() + " paramsList : " + paramsList.toString(), "Leads.java", "Leads", null, Logger.INFO);
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)leadsData.get(10));		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in addLeadsTrackerDtls", "Leads.java", "Leads", t, Logger.CRITICAL, (String)leadsData.get(10));
			insertResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
			quries         = null;
			paramsList	   = null;
			paramTypesList = null;
		}
		return insertResult;
	}
	
	public int modifyLeadsDetailsAssignTo(ArrayList leadsData)
	{      
        ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		int updateResult 				= -1;
		
		String groupId = ""; 
		if(leadsData.size() > 0)
		{
			int index = leadsData.size()-1;
			groupId = (String)leadsData.get(index);
		}
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		for(int i=1;i<leadsData.size()-1;i=i+2)
		{

			updQry.append(" UPDATE	LeadsTrackerDtls  SET	 ");
			updQry.append("		assignTo		= ?,         ");
			updQry.append("		updatedDate		= " + currentdatetime + ", ");
			updQry.append("		updatedBy		= ?			 ");
			updQry.append(" WHERE	ltdId		= ?          ");		
			
			params.add((String)leadsData.get(i+1));//assign to
			paramTypes.add(0);			
			params.add((String)leadsData.get(0));//login id
			paramTypes.add(0);			
			params.add((String)leadsData.get(i));//ltid
			paramTypes.add(0);

			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			updQry		= new StringBuffer();
		
		}
		
		try
		{
			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyLeadsDetailsAssignTo", "modifyLeadsDetailsAssignTo.java", "modifyLeadsDetailsAssignTo", t, Logger.CRITICAL, groupId);
		}	
		finally
		{
			params 		= null;
			paramTypes 	= null;	
			updQry 		= null;
			quries 		= null;
			paramsList 	= null;
			paramTypesList = null;

		}

		return updateResult;
	}
	
	public ArrayList getLeadsBatchList(ArrayList leadsData)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		ArrayList result 	= new ArrayList();

		query.append(" SELECT					");
		query.append("		a.ltId,				");
		query.append("		a.ltBatchName 		");
		query.append(" FROM						");
		query.append("		LeadsTracker a 		");	
		query.append(" WHERE					");
		query.append("		a.groupId=?		    ");
		query.append("	AND	a.isActive=?	    ");
		

		params.add((String)leadsData.get(0));
		paramTypes.add(0);
		params.add((String)leadsData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)leadsData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadsBatchList", "modifyLeadsBatch.java", "modifyLeadsBatch", t, Logger.CRITICAL, (String)leadsData.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int insertLeads(ArrayList statusInfo)
	{
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)statusInfo.get(0));
		
		try
		{
			for(int x=0; x<statusInfo.size()-3; x=x+8)
			{
				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO ExternalLeads (	");
				insQry.append("		groupId,				");
				insQry.append("		firstName,				");
				insQry.append("		lastName,  				");
				insQry.append("		emailId,  			    ");
				insQry.append("		telNo,  			    ");
				insQry.append("		mobile,  			    ");
				insQry.append("		country,  			    ");
				insQry.append("		source,  			    ");
				insQry.append("		referer,  			    ");
				insQry.append("		registrationFlag,  		");
				insQry.append("		createdBy,				");
				insQry.append("		createdDate )			");
				insQry.append("		values  (				");
				insQry.append("		?,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		? ,						");
				insQry.append("		" + currentdatetime + ")				");

				queries.add(insQry.toString());
			
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)statusInfo.get(0));
				paramTypes.add(0);
				params.add((String)statusInfo.get(x+3));
				paramTypes.add(0);
				params.add((String)statusInfo.get(x+4));
				paramTypes.add(0);
				params.add((String)statusInfo.get(x+5));
				paramTypes.add(0);
				params.add((String)statusInfo.get(x+6));
				paramTypes.add(0);
				params.add((String)statusInfo.get(x+7));
				paramTypes.add(0);
				params.add((String)statusInfo.get(x+8));
				paramTypes.add(0);
				params.add((String)statusInfo.get(x+9));
				paramTypes.add(0);
				params.add((String)statusInfo.get(x+10));
				paramTypes.add(0);
				params.add((String)statusInfo.get(1));
				paramTypes.add(0);
				params.add((String)statusInfo.get(2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);	
			}
			try 
			{
				insertResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)statusInfo.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertLeads inner catch", "insertLeads.jsp", "insertLeads", t, Logger.CRITICAL, (String)statusInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in insertLeads outer catch", "insertLeads.jsp", "insertLeads", t, Logger.CRITICAL, (String)statusInfo.get(0));
		}
		finally
		{
			insQry         = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getLeadsTrackerStatus(String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("		SELECT DISTINCT status,			 ");
		query.append("		CASE WHEN status='N' THEN 'New'  ");
		query.append("			 WHEN status='W' THEN 'WIP'  ");
		query.append("			 WHEN status='D' THEN 'Done' ");
		query.append("			 WHEN status='H' THEN 'Hold' ");
		query.append("			 END AS StatusName			 ");
		query.append("		FROM							 ");
		query.append("			LeadsTracker				 ");
		query.append("		WHERE groupId = ?				 ");

		params.add(groupId);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadsTrackerStatus", "LeadsTracker.java", "LeadsTracker", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;
			query			= null;
		}		

		return result;
	}
	
	public ArrayList getLeadsTrackerData(String groupId,String status)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String nullCheck = SQLRepository.getNullCheck(groupId);

		query.append("	SELECT									");
		query.append("		b.ltid,								");
		query.append("		ltBatchName,						");
		query.append("		ltBatchDesc,						");
		query.append("		a.assignTo,							");
		query.append("		Status,								");
		query.append("		startDate,							");
		query.append("		a.createdDate,						");
		query.append("		a.createdBy,						");
		query.append("		a.updatedDate,						");
		query.append("		a.updatedBy,						");
		query.append("		b.leads_Count,						");
		query.append("		" + nullCheck + "(d.New_Count, 0) New_Leads,	");
		query.append("		" + nullCheck + "(e.Txn_Count,0) Txn_Count,	");
		query.append("		c.firstName+' '+c.lastName,			");
		query.append("		c.grouploginId						");
		query.append("	FROM									");
		query.append("		LeadsTracker a						");
		query.append("	LEFT JOIN								");
		query.append("		(SELECT ltid,						");
		query.append("			COUNT(ltid) leads_Count			");
		query.append("		FROM								");
		query.append("			LeadsTrackerDtls				");
		query.append("		WHERE								");
		query.append("			isActive='Y'					");
		query.append("		GROUP BY ltId) b					");
		query.append("		ON a.ltId = b.ltId					");
		query.append("	LEFT JOIN Intg_UserMaster c				");
		query.append("		ON a.assignTo=c.userId 				");
		query.append("	LEFT JOIN								");
		query.append("		(SELECT ltid,						");
		query.append("			COUNT(ltid) New_Count			");
		query.append("		FROM								");
		query.append("			LeadsTrackerDtls				");
		query.append("		WHERE								");
		query.append("			isActive='Y'					");
		query.append("		AND	statusId = 1000					");
		query.append("		GROUP BY ltId, statusId				");
		query.append("		) d									");
		query.append("		ON a.ltId = d.ltId					");
		query.append("	LEFT JOIN								");
		query.append("		(SELECT a.ltId, 					");
		query.append("			COUNT(DISTINCT b.sendLoginId) Txn_Count 	");
		query.append("		FROM	LeadsTracker d, LeadsTrackerDtls a, 		");
		query.append("			Transactions b, TransactionStatusDetails c		");
		query.append("		WHERE 								");
		query.append("			a.emailId = b.sendLoginId and b.rgtn = c.rgtn 	");
		query.append("		AND a.ltId = d.ltid AND c.recordStatus ='A'			");
		query.append("		AND c.statusCode = 203				");
		query.append("		AND b.bookingDate > d.startDate  	");
		query.append("		AND a.emailId <> ''					");
		query.append("		GROUP BY a.ltId, statusCode			");
		query.append("		) e									");
		query.append("		ON a.ltId = e.ltId					");
		query.append("	WHERE									");
		query.append("		a.ltId = b.ltId						");
		query.append("	AND	a.groupId	= ?						");
		query.append("	AND	a.isActive	= 'Y'					");
		
		params.add(groupId);
		paramTypes.add(0);

		if(status!=null && !status.equals(""))
		{
			query.append("	AND a.status = ?			");
			params.add(status);
			paramTypes.add(0);
		}

		query.append("	ORDER BY a.createdDate DESC				");
		
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadsTrackerData", "LeadsTracker.java", "LeadsTracker", t, Logger.CRITICAL, groupId);
		}
			finally
		{
			params 			= null;
			paramTypes 		= null;
			query			= null;
		}		

		return result;
	}
	
	public ArrayList getLeadsBatchDetails(ArrayList leadsData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result	 			= new ArrayList();
		

		query.append(" SELECT                    ");
		query.append("		ltBatchName,		 ");
		query.append("		ltBatchDesc,	     ");
		query.append("		assignTo,			 ");
		query.append("		startDate,			 ");
		query.append("		isActive,			 ");
		query.append("		status,				 ");
		query.append("		createdDate,		 ");
		query.append("		createdBy,			 ");
		query.append("		updatedDate,		 ");
		query.append("		updatedBy			 ");
		query.append(" FROM						 ");
		query.append("		LeadsTracker		 ");
		query.append(" WHERE					 ");
		query.append("		ltId = ?			 ");
		query.append(" AND	groupId = ?			 ");
		query.append(" AND	isActive = ?		 ");

		params.add((String)leadsData.get(0));
		paramTypes.add(0);
		params.add((String)leadsData.get(1));
		paramTypes.add(0);
		params.add((String)leadsData.get(2));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)leadsData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadsBatchDetails", "modifyLeadsBatch.java", "modifyLeadsBatch", t, Logger.CRITICAL, (String)leadsData.get(1));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;	
			query 		= null;
		}

		return result;
	}
	
	public int modifyLeadsDetails(ArrayList leadsData)
	{      
        ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)leadsData.get(8));
		
		try
		{
			updQry.append(" UPDATE	LeadsTracker  SET		");
			updQry.append("		ltBatchName		= ? ,       ");
			updQry.append("		ltBatchDesc			= ? ,		");
			updQry.append("		assignTo		= ? ,       ");
			updQry.append("		startDate			= ? ,       ");
			updQry.append("		isActive			= ? ,       ");
			updQry.append("		status			= ? ,       ");
			updQry.append("		updatedDate			= " + currentdatetime + ", ");
			updQry.append("		updatedBy			= ?        ");
			updQry.append(" WHERE	ltId		= ?         ");
			updQry.append(" AND	    groupId		= ?         ");

			params.add((String)leadsData.get(0));
			paramTypes.add(0);
			params.add((String)leadsData.get(1));
			paramTypes.add(0);
			params.add((String)leadsData.get(2));
			paramTypes.add(0);
			params.add((String)leadsData.get(3));
			paramTypes.add(0);
			params.add((String)leadsData.get(4));
			paramTypes.add(0);
			params.add((String)leadsData.get(5));
			paramTypes.add(0);
			params.add((String)leadsData.get(6));
			paramTypes.add(0);
			params.add((String)leadsData.get(7));
			paramTypes.add(0);
			params.add((String)leadsData.get(8));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)leadsData.get(8));
			}
			catch(Throwable t)
			{
				Logger.log("Error in modifyLeadsDetails", "modifyLeadsAction.java", "modifyLeadsAction", t, Logger.CRITICAL, (String)leadsData.get(8));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyLeadsDetails", "modifyLeadsAction.java", "modifyLeadsAction", t, Logger.CRITICAL, (String)leadsData.get(8));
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
	
	public int updateLeadsTrackerDtlstComments(ArrayList addComments)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int result 						= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)addComments.get(6));
		
		updQry.append("	UPDATE LeadsTrackerDtls SET		");
		updQry.append("			statusId = ?,			");
		updQry.append("			comments = ?,			");
		updQry.append("			updatedBy = ?,			");
		updQry.append("			updatedDate = " + currentdatetime + ",");
		updQry.append("			followUpDate = " + rgUtil.convertDateFormat("CONVERT(date,?,104)", (String)addComments.get(6)) + ",	");
		updQry.append("			followUpTime = ?		");
		updQry.append("	WHERE 							");
		updQry.append("			ltdId = ?				");		
		
		params.add((String)addComments.get(2));//statusId
		paramTypes.add(0);
		params.add((String)addComments.get(3));//comments
		paramTypes.add(0);
		params.add((String)addComments.get(0));//updatedBy
		paramTypes.add(0);
		params.add((String)addComments.get(4));//followupDate
		paramTypes.add(0);
		params.add((String)addComments.get(5));//followupTime
		paramTypes.add(0);
		params.add((String)addComments.get(1));//ltdId
		paramTypes.add(0);
		
		try
		{
			result = repository.executeQuery(updQry, params, paramTypes, (String)addComments.get(6));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateLeadsTrackerDtlstComments", "Leads.java", "Leads", t, Logger.CRITICAL, (String)addComments.get(6));
			result = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry      = null;
		}

		return result;
	}
	
	public ArrayList getCallingLeadsDetails(ArrayList leadsData, String strSummaryReport)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String groupId = (String)leadsData.get(0);
		
		if(strSummaryReport.equals("LEADS_SUMMARY_REPORT"))
		{
			query.append("SELECT																");
			query.append("	DATENAME(MM,createdDate) AS Month_Name,								");
			query.append("	firstName + ' '+ lastName AS Name,									");
			query.append("	a.emailId,															");
			query.append("	telNo,																");
			query.append("	mobile,																");
			query.append("	ipAddress,															");
			query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar,createdDate,113)",groupId) + " Leads_Date,						");
			query.append("	CASE WHEN registrationFlag = 'R' THEN 'Yes'ELSE 'No'END Registered,	");
			query.append("	CASE WHEN (SELECT COUNT(sendUserId) FROM Transactions b WHERE b.sendLoginId=a.emailId) >= 1 THEN 'Yes' Else 'No' END Transacted,");
			query.append("	b.leadCount Lead_Count,												");
			query.append("	lpId,																");
			query.append("	referer AS Page_Referrer,											");
			query.append("	a.regId																");
			query.append("FROM																	");
			query.append("	Leads_Registration a,												");
			query.append("	(SELECT COUNT(emailId) leadCount, emailId FROM Leads_Registration	");
			query.append("	 WHERE (lpId + '_' + registrationFlag) <>  'Registration_Page_R' GROUP BY emailId) b	");
			query.append("WHERE a.groupId = ?													");
			query.append("AND   a.country = ?													");
			query.append("AND   a.emailId = b.emailId											");
			query.append("AND   a.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	");
			query.append("AND   (lpId + '_' + registrationFlag) <> 'Registration_Page_R'		");
			query.append("AND   UPPER(a.emailId) NOT LIKE 'rg^_%' ESCAPE '^'					");
			query.append("AND   UPPER(a.emailId) NOT LIKE '%@remit.in'							");
			query.append("AND   UPPER(a.emailId) NOT LIKE '%@remitguru.com'						");
			query.append("AND   ipAddress NOT IN ('175.100.145.74','27.106.72.217','45.117.221.162','183.87.208.154','175.100.145.89')	");

			if(!((String)leadsData.get(4)).equals(""))
				query.append("AND   a.emailId IN (" + (String)leadsData.get(4) + ")		");

			query.append("ORDER BY a.createdDate ASC											");
		}
		else if(strSummaryReport.equals("LEADS_SUMMARY_REPORT_EU"))
		{
			String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");

			query.append("SELECT																");
			query.append("	DATENAME(MM,createdDate) AS Month_Name,								");
			query.append("	firstName + ' '+ lastName AS Name,									");
			query.append("	a.emailId,															");
			query.append("	telNo,																");
			query.append("	mobile,																");
			query.append("	ipAddress,															");
			query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar,createdDate,113)",groupId) + " Leads_Date,						");
			query.append("	CASE WHEN registrationFlag = 'R' THEN 'Yes'ELSE 'No'END Registered,	");
			query.append("	CASE WHEN (SELECT COUNT(sendUserId) FROM Transactions b WHERE b.sendLoginId=a.emailId) >= 1 THEN 'Yes' Else 'No' END Transacted,");
			query.append("	b.leadCount Lead_Count,												");
			query.append("	lpId,																");
			query.append("	referer AS Page_Referrer,											");
			query.append("	a.regId																");
			query.append("FROM																	");
			query.append("	Leads_Registration a,												");
			query.append("	(SELECT COUNT(emailId) leadCount, emailId FROM Leads_Registration	");
			query.append("	 WHERE (lpId + '_' + registrationFlag) <>  'Registration_Page_R' GROUP BY emailId) b	");
			query.append("WHERE a.groupId = ?													");
			query.append("AND   a.country IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	");
			query.append("AND   a.emailId = b.emailId											");
			query.append("AND   a.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
			query.append("AND   (lpId + '_' + registrationFlag) <> 'Registration_Page_R'		");
			query.append("AND   UPPER(a.emailId) NOT LIKE 'rg^_%' ESCAPE '^'					");
			query.append("AND   UPPER(a.emailId) NOT LIKE '%@remit.in'							");
			query.append("AND   UPPER(a.emailId) NOT LIKE '%@remitguru.com'						");
			query.append("AND   ipAddress NOT IN ('175.100.145.74','27.106.72.217','45.117.221.162','183.87.208.154','175.100.145.89')	");

			if(!((String)leadsData.get(3)).equals(""))
				query.append("AND   a.emailId IN (" + (String)leadsData.get(3) + ")		");

			query.append("ORDER BY a.createdDate ASC											");
		}
		else if(strSummaryReport.equals("REG_SUM_REP"))
		{
			query.append("SELECT						");
			query.append("	DATENAME(MM,a.registrationDate) AS Month_Name,  ");
			query.append("	a.firstName + ' '+ a.lastName AS Name,		");
			query.append("	a.emailId,					");
			query.append("	a.telNo,					");
			query.append("	a.mobile,					");
			query.append("	marketingRef,					");
			query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar,a.registrationDate,113)",groupId) + " AS Reg_Date,");
			query.append("	(SELECT COUNT(sendUserId) FROM Transactions b WHERE b.sendUserId = a.userId) AS TxnCount,");
			query.append("	(SELECT SUM(sendAmount) FROM Transactions c WHERE c.sendUserId = a.userId) AS TxnAmount,");
			query.append("	(SELECT COUNT(sendUserId) FROM Transactions b1, TransactionStatusDetails b2			");
			query.append("	 WHERE b1.rgtn = b2.rgtn and b1.sendUserId = a.userId and b2.recordStatus = 'A' and b2.statusCode = 203 ) AS Processed,	");
			query.append("	(SELECT SUM(sendAmount) FROM Transactions c1, TransactionStatusDetails c2			");
			query.append("	 WHERE c1.rgtn = c2.rgtn and c1.sendUserId = a.userId  and c2.recordStatus = 'A' and c2.statusCode = 203 ) AS Amount,	");
			query.append("	pageReferer AS Page_Referrer,			");
			query.append("	a.userId,					");
			query.append("	a.periodicUpdatesFlag				");
			query.append("FROM						");
			query.append("	Sender a,					");
			query.append("	UserMaster b					");
			query.append("WHERE						");
			query.append("	a.userId = b.userId				");
			//query.append("	AND a.loginId = b.loginId			");
			query.append("	AND a.groupId = b.groupId			");
			query.append("	AND a.groupId = ?				");
			query.append("	AND a.countryCode = ?				");
			query.append("	AND a.registrationDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "");
			query.append("	AND UPPER(a.emailId) NOT LIKE 'rg^_%' ESCAPE '^'");
			query.append("	AND UPPER(a.emailId) NOT LIKE '%@remit.in'	");
			query.append("	AND UPPER(a.emailId) NOT LIKE '%@remitguru.com'");
			query.append("	AND b.ipAddress NOT IN ('175.100.145.74','27.106.72.217','45.117.221.162','183.87.208.154','175.100.145.89')");

			if(!((String)leadsData.get(4)).equals(""))
				query.append("AND   a.emailId IN (" + (String)leadsData.get(4) + ")		");

			query.append("ORDER BY a.registrationDate asc				");
		}
		else if(strSummaryReport.equals("ROR_NOT_REG") || strSummaryReport.equals("ROR_REG_NOT_TRANSACTED"))
		{
			query.append("	SELECT DATENAME(MM,referralDate) AS Month_Name,referrerLoginId AS Referrer_LoginId,referralEmailId AS ReferralEmail,referralDate ");
			query.append("	AS Referral_Date,referralFirstName + ' ' + referralLastName AS ReferralName,referralMobile AS ReferralMobileNo,referralId ");
			query.append("	FROM ReferralDetails  ");
			
			if(strSummaryReport.equals("ROR_NOT_REG"))
				query.append("	WHERE status='P' ");
			else
				query.append("	WHERE status='R' ");

			query.append("	AND referrerGroupId = ?  ");
			query.append("	AND referralCountryCode= ?  ");
			query.append("	AND referralDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "  ");
			query.append("	AND referrerLoginId NOT LIKE 'rg^_%' ESCAPE '^'  AND referrerLoginId NOT LIKE '%@remit.in' AND referrerLoginId NOT LIKE '%@remitguru.com' ");

			if(!((String)leadsData.get(4)).equals(""))
				query.append("AND   referralEmailId IN (" + (String)leadsData.get(4) + ")		");

			query.append("	ORDER BY referralDate desc ");
		}
		else
		{
			query.append("SELECT						");
			query.append("	DATENAME(MM,createdDate) AS Month_Name,		");
			query.append("	firstName + ' '+ lastName AS Name,		");
			query.append("	a.emailId,telNo,mobile,'' AS ipAddress,		");
			query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar,createdDate,113) ",groupId) + "Leads_Date,	");
			query.append("	CASE WHEN registrationFlag = 'R' THEN 'Yes'ELSE 'No'END Registered,	");
			query.append("	CASE WHEN (SELECT COUNT(sendUserId) FROM Transactions b WHERE b.sendLoginId=a.emailId) >= 1 THEN 'Yes' Else 'No' END Transacted,");
			query.append("	b.leadCount Lead_Count,				");
			query.append("	source,						");
			query.append("	referer AS Page_Referrer,			");
			query.append("	a.leadId FROM ExternalLeads a,			");
			query.append("	(SELECT COUNT(emailId) leadCount, emailId FROM ExternalLeads GROUP BY emailId) b ");
			query.append("WHERE a.groupId = ?				");
			query.append("AND   country = ?					");
			query.append("AND   a.emailId = b.emailId			");
			query.append("AND   a.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
			query.append("AND   (source + '_' + registrationFlag) <> 'Registration_Page_R' ");
			query.append("AND   UPPER(a.emailId) NOT LIKE 'rg^_%' ESCAPE '^' ");
			query.append("AND   UPPER(a.emailId) NOT LIKE '%@remit.in'	");
			query.append("AND   UPPER(a.emailId) NOT LIKE '%@remitguru.com'	");

			if(!((String)leadsData.get(4)).equals(""))
				query.append("AND   a.emailId IN (" + (String)leadsData.get(4) + ")		");

			query.append("ORDER BY a.createdDate ASC				");
		}

		params.add((String)leadsData.get(0));
		paramTypes.add(0);

		if(!strSummaryReport.equals("LEADS_SUMMARY_REPORT_EU"))
		{
			params.add((String)leadsData.get(1));
			paramTypes.add(0);
			params.add((String)leadsData.get(2));
			paramTypes.add(0);
			params.add((String)leadsData.get(3));
			paramTypes.add(0);
		}
		else
		{
			params.add((String)leadsData.get(1));
			paramTypes.add(0);
			params.add((String)leadsData.get(2));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItemsWithHeader(query, params, paramTypes,(String)leadsData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCallingLeadsDetails", "Leads.java", "Leads", t, Logger.CRITICAL, (String)leadsData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int removeLeadsDetails(ArrayList leadsData)
	{      
        ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		int deleteResult 				= -1;
		
		String groupId = ""; 
		if(leadsData.size() > 0)
		{
			int index = leadsData.size()-1;
			groupId = (String)leadsData.get(index);
		}
		
		for(int i=0;i<leadsData.size()-1;i++)
		{			
			updQry.append(" DELETE FROM LeadsTrackerDtls ");
			updQry.append(" WHERE						 ");
			updQry.append("		ltdId = ?				 ");
	
			params.add((String)leadsData.get(i));//ltid
			paramTypes.add(0);

			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			updQry		= new StringBuffer();
		}
		
		try
		{
			deleteResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in removeLeadsDetails", "Leads.java", "Leads", t, Logger.CRITICAL, groupId);
		}	
		finally
		{
			params 		= null;
			paramTypes 	= null;	
			updQry 		= null;
			quries 		= null;
			paramsList 	= null;
			paramTypesList = null;
		}

		return deleteResult;
	}
	
	public ArrayList getLeadsSummaryReportDtls(ArrayList dtls)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();
		String groupId = (String)dtls.get(7);

		query.append(" SELECT															");
		query.append(" 		a.ltdId,													");//0
		query.append(" 		a.userId,													");
		query.append("		a.emailId,													");
		query.append(" 		a.leadsFlag,												");
		query.append(" 		c.description,												");
		query.append(" 		a.comments,													");//5
		query.append(" 		b.firstName+' '+b.lastName,									");
		query.append(" 		b.groupLoginId,												");
		query.append(" 		a.createdDate,												");
		query.append(" 		a.createdBy,												");
		query.append(" 		a.updatedDate,												");//10
		query.append(" 		a.updatedBy,												");
		query.append(" 		d.ltBatchName												");//12
		query.append(" FROM																");
		query.append(" 		LeadsTrackerDtls a LEFT JOIN								");
		query.append(" 		Intg_UserMaster b											");
		query.append(" 			ON a.assignTo = b.userId,								");
		query.append(" 		Intg_StatusMaster c,										");
		query.append(" 		LeadsTracker d												");
		query.append(" WHERE															");
		query.append(" 		a.statusId=c.statusCode										");
		query.append(" AND	a.ltid = d.ltId												");
		query.append(" AND	a.updatedDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " ");		
		query.append("		AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	");
		
		params.add((String)dtls.get(0));
		paramTypes.add(0);
		params.add((String)dtls.get(1));
		paramTypes.add(0);

		//change this condtiionally
		if(!((String)dtls.get(2)).equals(""))
		{
			query.append(" AND	a.ltId = ?													");
			params.add((String)dtls.get(2));
			paramTypes.add(0);
		}
		
		if(!((String)dtls.get(3)).equals(""))
		{
			query.append(" AND	a.statusId = ?												");
			params.add((String)dtls.get(3));
			paramTypes.add(0);
		}
		
		if(((String)dtls.get(4)).equals("None"))
		{
			query.append(" AND	a.assignTo = ?												");
			params.add("");
			paramTypes.add(0);
		}
		else if(!((String)dtls.get(4)).equals(""))
		{
			query.append(" AND	a.assignTo = ?												");
			params.add((String)dtls.get(4));
			paramTypes.add(0);
		}

		if(!((String)dtls.get(5)).equals(""))
		{
			query.append(" AND a.ltdId in ( SELECT ltdId FROM LeadsTrackerDtlsHistory WHERE  statusId <> 1000 	");		

			if(((String)dtls.get(4)).equals("None"))
			{
				query.append(" AND	assignTo = ?											");
				params.add("");
				paramTypes.add(0);
			}
			else if(!((String)dtls.get(4)).equals(""))
			{
				query.append(" AND	assignTo = ?											");
				params.add((String)dtls.get(4));
				paramTypes.add(0);
			}

			query.append(" AND	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10), updatedDate,103) =  ?	)",groupId) + "				");
			params.add((String)dtls.get(5));
			paramTypes.add(0);		
		}

		if(((String)dtls.get(6)).equals("LEADS_COUNT_assignTo_updatedDate"))
		{
			query.append(" AND	a.statusId <> 1000											");
		}
		
		query.append(" ORDER BY a.emailId, a.updatedDate									");

		try
		{
		//	Logger.log("getLeadsSummaryReportDtls"+query + "\n params : " + params, "leadsSummaryReportDtls.jsp", "leadsSummaryReportDtls", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)dtls.get(7));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadsSummaryReportDtls", "Leads.java", "Leads", t, Logger.CRITICAL,(String)dtls.get(7));
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	public ArrayList getIntgUserDtls(String groupId, String productId, String groupLoginId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		userId,				");
		query.append("		groupUserId,		");
		query.append("		groupLoginId,		");
		query.append("		reportsTo,			");
		query.append("		emailId,			");
		query.append("		firstName,			");
		query.append("		lastName			");
		query.append(" FROM						");
		query.append("		Intg_UserMaster		");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		query.append(" AND  groupId = ?			");
		query.append(" AND  intgProductId = ?	");
		query.append(" AND  groupLoginId  = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(productId);
		paramTypes.add(0);
		params.add(groupLoginId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIntgUserDtls", "Leads.java", "Leads", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getChatDetails(ArrayList chatListData)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String groupId = (String)chatListData.get(9);

		query.append("  SELECT				");		
		query.append("	a.userChatId,		");	//0	
		query.append("	a.email,			");
		query.append("	a.Subject,			");
		query.append("	a.sender,			");
		query.append("	a.recipient,		");
		query.append("	a.SentDate,			");		//5
		query.append("	a.ReceivedDate, 	");
		query.append("	a.Visitor, 			");
		query.append("	a.Operator,			");
		query.append("	a.Company,			");
		query.append("	a.conversationStarted ,		");//10
		query.append("	a.conversationFinished ,	");
		query.append("	a.Name,				");
		query.append("	a.mobile,			");
		query.append("	a.country,			");
		query.append("	a.Question,			");//15
		query.append("	a.ipAddress,		");
		query.append("	a.Referrer,			");
		query.append("	a.Browser,			");
		query.append("	a.UserChatDetails,	");
		query.append("	a.createdBy,		");//20
		query.append("	a.createdDate,		");//21
		query.append("	a.registrationFlag,	");
		query.append("	b.userId,			");//23
		query.append("	b.groupId,			");//24
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(8),(a.conversationFinished - a.conversationStarted),108)",groupId) + " AS 'DIFF IN HH:MM:SS' ,	");//25
		query.append("	a.iType	 			");//26
		query.append("  FROM					");
		query.append("		UserChatHistory	 a	");				
		query.append("		LEFT JOIN	Sender b on a.email = b.emailId	");				
		query.append("	WHERE				 	");	
		query.append("		conversationStarted BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime,? + '  23:59',104)",groupId) + " ");

		if (!((String)chatListData.get(2)).equals(""))	
		{
			query.append("  AND email = ?	  ");
		}
		
		if (((String)chatListData.get(3)).equals("M"))	
		{
			query.append("  AND Operator = ?	  ");
		}
		else if (!((String)chatListData.get(3)).equals(""))	
		{
			query.append("  AND registrationFlag = ?	  ");
		}

		if (!((String)chatListData.get(4)).equals(""))	
		{
			query.append("  AND Operator = ?	  ");
		}

		if (!((String)chatListData.get(5)).equals(""))	
		{
			query.append("  AND Country = ?	  ");
		}
		
		if (!((String)chatListData.get(7)).equals(""))	
		{
			query.append("  AND iType = ?	  ");
		}

		if (((String)chatListData.get(8)).equals("1"))	
		{
			query.append("  AND (Question like '%" +  ((String)chatListData.get(6))+ "%' OR UserChatDetails like '%" +  ((String)chatListData.get(6))+ "%' OR Subject like '%" +  ((String)chatListData.get(6))+ "%' )" );
		}
		else if (((String)chatListData.get(8)).equals("2"))	
		{
			query.append("  AND Question like '%" +  ((String)chatListData.get(6))+ "%' " );
		}
		else if (((String)chatListData.get(8)).equals("3"))	
		{
			query.append("  AND UserChatDetails like '%" +  ((String)chatListData.get(6))+ "%' " );
		}
		else if (((String)chatListData.get(8)).equals("4"))	
		{
			query.append("  AND Subject like '%" +  ((String)chatListData.get(6))+ "%' " );
		}
		else if (((String)chatListData.get(8)).equals("5"))	
		{
			query.append("  AND (Question like '%" +  ((String)chatListData.get(6))+ "%' OR UserChatDetails like '%" +  ((String)chatListData.get(6))+ "%' )" );
		}
		else if (((String)chatListData.get(8)).equals("6"))	
		{
			query.append("  AND (Question like '%" +  ((String)chatListData.get(6))+ "%' OR Subject like '%" +  ((String)chatListData.get(6))+ "%' )" );
		}
		else if (((String)chatListData.get(8)).equals("7"))	
		{
			query.append("  AND (Subject like '%" +  ((String)chatListData.get(6))+ "%' OR UserChatDetails like '%" +  ((String)chatListData.get(6))+ "%' )" );
		}
		query.append("	ORDER BY conversationStarted desc");
		
		params.add((String)chatListData.get(0)); 
		paramTypes.add(0);	
		params.add((String)chatListData.get(1)); 
		paramTypes.add(0);	

		if (!((String)chatListData.get(2)).equals(""))	
		{
			params.add((String)chatListData.get(2)); 
			paramTypes.add(0);	
		}
		
		if (((String)chatListData.get(3)).equals("M"))	
		{
			params.add(""); 
			paramTypes.add(0);	
		}
		else if (!((String)chatListData.get(3)).equals(""))	
		{
			params.add((String)chatListData.get(3)); 
			paramTypes.add(0);	
		}

		if (!((String)chatListData.get(4)).equals(""))	 
		{
			params.add((String)chatListData.get(4)); 
			paramTypes.add(0);	
		}

		if (!((String)chatListData.get(5)).equals(""))	
		{
			params.add((String)chatListData.get(5)); 
			paramTypes.add(0);	
		}

		if (!((String)chatListData.get(7)).equals(""))	
		{
			params.add((String)chatListData.get(7)); 
			paramTypes.add(0);	
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)chatListData.get(9));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getChatDetails", "Leads.java", "Leads", t, Logger.CRITICAL, (String)chatListData.get(9));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
			
		}

		return result;
	}
	
	public ArrayList getChatOperatorDetails(String group)
	{
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();

		query.append("  SELECT					");	
		query.append("  DISTINCT Operator 		");	
		query.append("  FROM					");	
		query.append("		UserChatHistory		");	
		query.append("  WHERE					");	
		query.append("		Operator <> ''		");	
		query.append("	ORDER BY Operator		");
		
		try
		{
			result = repository.getRepositoryItems(query, group);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getChatOperatorDetails", "Leads.java", "Leads", t, Logger.CRITICAL, group);
		}
		finally
		{
			query      = null;
		}

		return result;
	}
	
	public ArrayList getChatCountryDetails(String groupId)
	{
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();

		query.append("  SELECT					");	
		query.append("  DISTINCT Country 		");	
		query.append("  FROM					");	
		query.append("		UserChatHistory		");	
		query.append("  WHERE					");	
		query.append("		Country <> ''		");	
		query.append("	ORDER BY Country		");
		
		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getChatCountryDetails", "Leads.java", "Leads", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
		}

		return result;
	}
}
