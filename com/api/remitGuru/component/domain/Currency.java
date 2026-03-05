/*
 * @(#)Currency.java	29-Mar-2012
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
*  Class Name:			Currency

*  Class Description:	This class use to manage Currency details.

*  Methods List: 
*         
 
    public int addCurrency(ArrayList currencyInfo);
	
	public int checkCurrencyExists(String currencyCode,String groupId);
	
	public ArrayList getActiveCurrencyList();
	
	public ArrayList getCurrencyDetails(String currencyCode);
	
	public int modifyCurrency(ArrayList formData);
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addCurrencyAction.jsp

*  Version:				1.00, 29-Mar-2012

*  Author:				Shankar
*/

public class Currency implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Currency(){

		repository = new SQLRepository();
	}
	
	public int addCurrency(ArrayList currencyInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)currencyInfo.get(2));
		
		try
		{
			int result = checkCurrencyExists((String)currencyInfo.get(0), (String)currencyInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO Currency (	");
				insQry.append("		currencyCode,		");
				insQry.append("		currency,			");
				insQry.append("		createdBy,			");
				insQry.append("		createdUlId,		");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ? ,? ,? ," + currentdatetime + ")");

				params.add(((String)currencyInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)currencyInfo.get(1));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addCurrency : "+insQry.toString(), "Currency.java", "Currency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)currencyInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addCurrency", "Currency.java", "Currency", t, Logger.CRITICAL,(String)currencyInfo.get(2));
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
			Logger.log("Error in addCurrency", "Currency.java", "Currency", t, Logger.CRITICAL, (String)currencyInfo.get(2));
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

	public int checkCurrencyExists(String currencyCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;
	
		StringBuffer selectRecordQry = new StringBuffer("SELECT currencyCode FROM Currency WHERE upper(currencyCode) = upper( ? )");

		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCurrencyExists : "+selectRecordQry.toString(), "Currency.java", "Currency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCurrencyExists", "Currency.java", "Currency", t, Logger.CRITICAL,groupId);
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
	
	public ArrayList getActiveCurrencyList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT				");
		query.append("		currencyCode,	");
		query.append("		currency		");
		query.append(" FROM					");
		query.append("		Currency		");
		query.append(" ORDER BY				");
		query.append("		currencyCode	");

		try
		{
			//Logger.log("getActiveCurrencyList"+query, "Currency.java", "Currency", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCurrencyList", "Currency.java", "Currency", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getCurrencyDetails(String currencyCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT               ");
		query.append("		currencyCode,	");
		query.append("		currency		");
		query.append(" FROM					");
		query.append("		Currency		");
		query.append(" WHERE				");
		query.append("		currencyCode = ?");

		params.add(currencyCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getCurrencyDetails"+query, "Currency.java", "Currency", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrencyDetails", "Currency.java", "Currency", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;	
			query 		= null;
		}

		return result;
	}
	
	public int modifyCurrency(ArrayList formData)
	{   
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(2));
		
		try
		{
			updQry.append(" UPDATE	Currency  SET   ");
			updQry.append("		currency		= ?,");
			updQry.append("		updatedBy		= ?,");
			updQry.append("		updatedUlId		= ?,");
			updQry.append("		updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE					");
			updQry.append("		currencyCode	= ?	");
			
			params.add((String)formData.get(1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add(((String)formData.get(0)).toUpperCase());
			paramTypes.add(0);

			//Logger.log("modifyCurrency: "+updQry.toString(), "Currency.java", "Currency", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes,(String)formData.get(2));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrency", "Currency.java", "Currency", t, Logger.CRITICAL,(String)formData.get(2));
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
	
}
