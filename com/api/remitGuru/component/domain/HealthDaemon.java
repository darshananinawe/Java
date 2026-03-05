package com.api.remitGuru.component.domain;

/*
 * @(#)Group.java	02-Apr-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

import java.io.Serializable;
import java.util.ArrayList;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			Group

*  Class Description:	This class use to manage Group details.

*  Methods List:         

    public ArrayList getGroupList();
    
    *  Version:				1.00, 02-Apr-2012

*  Author:				Shankar
*/
    
public class HealthDaemon implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public HealthDaemon(){

		repository = new SQLRepository();
	}
	
	public ArrayList getHealthQueriesList(String groupId)
	{
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query		= new StringBuffer();
		ArrayList result		= new ArrayList();
		
		query.append(" SELECT 						");
		query.append(" 	daemonId,        			");//00
		query.append(" 	daemonName,           		");//01
		query.append(" 	daemonDisplayName,          ");//02
		query.append(" 	daemonDescription,         	");//03
		query.append(" 	daemonTime,       			");//04
		query.append(" 	conditionOperator,          ");//05
		query.append(" 	conditionValue1,            ");//06
		query.append(" 	conditionValue2,            ");//07
		query.append(" 	eventType,             		");//08
		query.append(" 	serverName,             	");//09
		query.append(" 	query,             			");//10
		query.append(" 	lastDaemonRunDate, 			");//11
		query.append(" 	failCount,  				");//12
		query.append(" 	lastMailSendDate,  			");//13
		query.append(" 	groupId			  			");//14
		query.append(" FROM                 		");
		query.append(" 	HealthDaemons       		");
		query.append(" WHERE                		");
		query.append(" 	isActive =  'Y' 		");
		
		//params.add(groupId);
		//paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);		
			//Logger.log("Query getHealthQueriesList query : " + query + "\n params : " + params + "\n result : " + result.size(),"HealthDaemons.java", "HealthDaemons", null, Logger.INFO);	
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHealthQueriesList", "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int getQueryDataList(String groupId, String strQuery)
	{
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query		= new StringBuffer();
		ArrayList result		= new ArrayList();
		int count = 0;
		

		query.append(strQuery);

		try
		{
			result = repository.getRepositoryItems(query, groupId);
			
			//Logger.log("Query getQueryDataList query : " + query + "\n params : " + params + "\n result : " + result.size(),"HealthDaemons.java", "HealthDaemons", null, Logger.INFO);
			
			if (result != null && result.size() > 0)
			{
				for (int i=0;i<result.size();i++)
				{
					String[] temp = (String[]) result.get(i);

					count = Integer.parseInt(temp[0]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHealthQueriesList", "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return count;
	}

	public int updateDaemonLastRunDate(String daemonId, int mailSendCount, String groupId)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	HealthDaemons  SET				");
			updQry.append("		lastDaemonRunDate	= GETDATE(),	"); 
			
			if(mailSendCount == 0)
			{
				updQry.append("	lastMailSendDate	= GETDATE(),	");
				updQry.append("	failCount			= 1				");
			}
			else if(mailSendCount == -1)
				updQry.append("		failCount	= 0					");
			else
				updQry.append("		failCount	= failCount + 1		");


			updQry.append(" WHERE	daemonId = ?					"); 

			
			params.add(daemonId);
			paramTypes.add(0);	

			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);					
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDaemonLastRunDate()", "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL);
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
}
