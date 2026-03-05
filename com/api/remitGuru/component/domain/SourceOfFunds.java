package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class SourceOfFunds implements Serializable {

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public SourceOfFunds(){

		repository = new SQLRepository();
	}
	
	/*	Get Group wise source of funds list
	 * 
	 */
	public ArrayList getSourceOfFundsList(String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		srcFundId,			");
		query.append("		srcFundDesc			");
		query.append(" FROM						");
		query.append("		SourceOfFunds	 	");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	isActive	= 'Y' 	");
		query.append(" ORDER BY					");
		query.append("		displayorder asc	");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("query :"+query + "\n params :" +params, "SourceOfFunds.java", "SourceOfFunds", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSourceOfFundsList", "SourceOfFunds.java", "SourceOfFunds", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getGroupSourceOfFundsList(String groupId, String keyword)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		sourceOfFund,		");
		query.append("		displayName,		");
		query.append("		sofid,				");
		query.append("		sourceOfFund1		");
		query.append(" FROM						");
		query.append("		GroupSourceOfFund 	");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	isActive	= 'Y' 	");
		
		if(!"".equals(keyword))
		{
			query.append("	AND	displayName like ? 			");
		}
		query.append(" ORDER BY					");
		query.append("		displayorder asc	");
		
		params.add(groupId);
		paramTypes.add(0);
		
		if(!"".equals(keyword))
		{	
			params.add((keyword).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			Logger.log("query :"+query + "\n params :" +params, "SourceOfFunds.java", "SourceOfFunds", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSourceOfFundsList", "SourceOfFunds.java", "SourceOfFunds", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addSourceOfFunds(ArrayList srcFundsData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)srcFundsData.get(0));
		
		try
		{
			int result = checkSourceOfFundsExists(srcFundsData);

			if (result != -9)
			{
				try 
				{
					insQry.append(" INSERT INTO SourceOfFunds (		");
					insQry.append("		groupid,					");
					insQry.append("		srcFundId,					");
					insQry.append("		srcFundDesc,				");
					insQry.append("		isActive,					");
					insQry.append("		displayorder,				");
					insQry.append("		createdBy,					");
					insQry.append("		createdDate 				");
					insQry.append("		) VALUES (					");
					insQry.append("		?, ?, ? , ? , ? , ? ,		");
					insQry.append("	  "+currentdatetime+" ");
					insQry.append("		)							");

					params.add((String)srcFundsData.get(0));//groupid
					paramTypes.add(0);
					params.add((String)srcFundsData.get(1));//srcFundId
					paramTypes.add(0);
					params.add((String)srcFundsData.get(2));//srcFundDesc
					paramTypes.add(0);
					params.add((String)srcFundsData.get(3));//isActive
					paramTypes.add(0);
					params.add((String)srcFundsData.get(4));//displayorder
					paramTypes.add(0);
					params.add((String)srcFundsData.get(5));//createdBy
					paramTypes.add(0);
					
					//Logger.log("addSourceOfFunds : "+ insQry.toString() + "\n params :" + params, "SourceOfFunds.java", "SourceOfFunds", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)srcFundsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in inner addSourceOfFunds", "SourceOfFunds.java", "SourceOfFunds", t, Logger.CRITICAL, (String)srcFundsData.get(0));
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
			Logger.log("Error in addSourceOfFunds", "SourceOfFunds.java", "SourceOfFunds", t, Logger.CRITICAL, (String)srcFundsData.get(0));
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
	
	public int modifySourceOfFunds(ArrayList srcFundsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)srcFundsData.get(0));
		
		try
		{
			updQry.append(" UPDATE SourceOfFunds SET  	");
			updQry.append("		srcFundDesc		= ?,    ");	
			updQry.append("		isActive	    = ?,    ");	
			updQry.append("		displayorder    = ?,    ");	
			updQry.append("		updatedBy	    = ?,	");
			updQry.append("		updatedDate	    = "+currentdatetime+"   ");
			updQry.append(" WHERE						");
			updQry.append("		groupid	        = ?     ");
			updQry.append("	AND	srcFundId       = ?     ");
			
			params.add((String)srcFundsData.get(2));//srcFundDesc
			paramTypes.add(0);
			params.add((String)srcFundsData.get(3));//isActive
			paramTypes.add(0);
			params.add((String)srcFundsData.get(4));//displayorder
			paramTypes.add(0);
			params.add((String)srcFundsData.get(5));//updatedBy
			paramTypes.add(0);
			params.add((String)srcFundsData.get(0));//groupid
			paramTypes.add(0);
			params.add((String)srcFundsData.get(1));//srcFundId
			paramTypes.add(0);
			
			//Logger.log("modifySourceOfFunds: "+updQry.toString(), "SourceOfFunds.java", "SourceOfFunds", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)srcFundsData.get(0));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySourceOfFunds", "SourceOfFunds.java", "SourceOfFunds", t, Logger.CRITICAL, (String)srcFundsData.get(0));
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
	
	public int checkSourceOfFundsExists(ArrayList srcFundsData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT srcFundId , srcFundDesc FROM SourceOfFunds WHERE groupId = ? AND srcFundId =?  ");

		params.add((String)srcFundsData.get(0));//groupid
		paramTypes.add(0);
		params.add((String)srcFundsData.get(1));//srcFundId
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)srcFundsData.get(0));
		
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkSourceOfFundsExists", "SourceOfFunds.java", "SourceOfFunds", t, Logger.CRITICAL, (String)srcFundsData.get(0));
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
}
