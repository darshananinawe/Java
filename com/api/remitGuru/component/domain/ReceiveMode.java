/*
 * @(#)ReceiveMode.java	29-Mar-2012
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
*  Class Name:			ReceiveMode

*  Class Description:	This class use to manage ReceiveMode details.

*  Methods List:         
 
    public int addReceiveMode(ArrayList receiveModeInfo);
	
	public int checkReceiveModeExists(String receiveModeCode);
	
	public ArrayList getReceiveModeDetails(String receiveModeCode);
	
	public int modifyReceiveMode(ArrayList formData);
	
	public ArrayList getReceiveModeList();
	
	public int addCountryCurrencyReceiveMode(ArrayList countryCurrencyInfo);
	
	public int checkCountryCurrencyReceiveModeExists(String countryCode, String currencyCode, String receiveModeCode);
	
	public ArrayList getCountryCurrencyReceiveModeList();
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId);
	
	public int mapGroupCountryCurrencyReceiveMode(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencyReceiveModeExists(String groupId, String countryCode, String currencyCode,String receiveModeCode);
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode);
	
	public ArrayList getGroupCountryCurrencyReceiveModeDtl(String groupId ,String countryCode ,String currencyCode ,String receiveModeCode);
	
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addReceiveModeAction.jsp

*  Version:				1.00, 29-Mar-2012

*  Author:				Shankar
*/

public class ReceiveMode implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public ReceiveMode(){

		repository = new SQLRepository();
	}
	
	public int addReceiveMode(ArrayList receiveModeInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)receiveModeInfo.get(2));
		
		try
		{
			int result = checkReceiveModeExists((String)receiveModeInfo.get(0),(String)receiveModeInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO ReceiveMode (		");
				insQry.append("		receiveModeCode,			");
				insQry.append("		receiveModeDesc,			");  
				insQry.append("		createdBy,						");
				insQry.append("		createdUlId,						");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ? ,? ,? ," + currentdatetime + " )");
				
				params.add(((String)receiveModeInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)receiveModeInfo.get(1));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addReceiveMode: "+insQry.toString(), "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)receiveModeInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addReceiveMode", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL, (String)receiveModeInfo.get(2));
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
			Logger.log("Error in addReceiveMode", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL, (String)receiveModeInfo.get(2));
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
	
	public int checkReceiveModeExists(String receiveModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT receiveModeCode FROM ReceiveMode WHERE upper(receiveModeCode) = upper( ? )");

		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkReceiveModeExists : "+selectRecordQry.toString(), "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkReceiveModeExists", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getReceiveModeDetails(String receiveModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                     ");
		query.append("		receiveModeCode,      ");
		query.append("		receiveModeDesc		  ");
		query.append(" FROM						  ");
		query.append("		ReceiveMode			  ");
		query.append(" WHERE					  ");
		query.append("		receiveModeCode = ?	  ");

		params.add(receiveModeCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getReceiveModeDetails"+query, "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiveModeDetails", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;
		}

		return result;
	}
	
	public int modifyReceiveMode(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult                = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(2));
		
		try
		{
			updQry.append(" UPDATE	ReceiveMode  SET	");
			updQry.append("		receiveModeDesc	= ?,		");	
			updQry.append("		updatedBy	= ?,					");
			updQry.append("		updatedUlId	= ?,					");
			updQry.append("		updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE									");
			updQry.append("		receiveModeCode	= ?		");
			
			params.add((String)formData.get(1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add(((String)formData.get(0)).toUpperCase());
			paramTypes.add(0);

			//Logger.log("modifyReceiveMode: "+updQry.toString(), "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(2));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyReceiveMode", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL, (String)formData.get(2));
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

	public ArrayList getReceiveModeList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		receiveModeCode,	");
		query.append("		receiveModeDesc		");
		query.append(" FROM						");
		query.append("		ReceiveMode	 		");
		query.append(" ORDER BY					");
		query.append("		receiveModeDesc		");

		try
		{
			//Logger.log("getReceiveModeList"+query, "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiveModeList", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{			
			query=null;
		}

		return result;
	}

	public int addCountryCurrencyReceiveMode(ArrayList countryCurrencyInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)countryCurrencyInfo.get(3));
		
		try
		{
			int result = checkCountryCurrencyReceiveModeExists((String)countryCurrencyInfo.get(0), (String)countryCurrencyInfo.get(1),(String)countryCurrencyInfo.get(2), (String)countryCurrencyInfo.get(3) );

			if (result != -9)
			{
				insQry.append(" INSERT INTO CountryCurrencyReceiveMode(  ");
				insQry.append("		countryCode,				         ");
				insQry.append("		currencyCode,				         ");	
				insQry.append("		receiveModeCode,				     ");
				insQry.append("		createdBy,							 ");
				insQry.append("		createdUlId,						 ");
				insQry.append("		createdDate )  						 ");
				insQry.append("	VALUES (?, ?, ?, ?, ?, " + currentdatetime + " )");
				
				
				params.add((String)countryCurrencyInfo.get(0));
				paramTypes.add(0);
				params.add((String)countryCurrencyInfo.get(1));
				paramTypes.add(0);
				params.add((String)countryCurrencyInfo.get(2));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("checkCountryCurrencyReceiveModeExists : "+insQry.toString(), "checkCountryCurrencyReceive.java", "checkCountryCurrencyReceive", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)countryCurrencyInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addCountryCurrencyReceiveMode", "checkCountryCurrencyReceive.java", "checkCountryCurrencyReceive", t, Logger.CRITICAL, (String)countryCurrencyInfo.get(3));
					insertResult = -1;
				}
				finally
				{
					insQry     = null;
					paramTypes = null;
					params	   = null;					
				}
			}
			else
			{
			
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addCountryCurrencyReceiveMode", "addCountryCurrencyReceiveMode.java", "addCountryCurrencyReceiveMode", t, Logger.CRITICAL, (String)countryCurrencyInfo.get(3));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	} 
	
	public int checkCountryCurrencyReceiveModeExists(String countryCode, String currencyCode, String receiveModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM CountryCurrencyReceiveMode WHERE upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(receiveModeCode) = upper( ? )");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCountryCurrencyReceiveModeExists : "+selectRecordQry.toString(), "CountryCurrencyReceiveMode.java", "CountryCurrencyReceiveMode", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountryCurrencyReceiveModeExists", "CountryCurrencyReceiveMode.java", "CountryCurrencyReceiveMode", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{			
			recordData = null;
			paramTypes = null;
			params     = null;
		}	

		return result;
	}
	
	public ArrayList getCountryCurrencyReceiveModeList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT									   ");
		query.append(" 		a.countryCode,						   ");
		query.append(" 		b.country,							   ");
		query.append(" 		a.currencyCode, 					   ");
		query.append(" 		c.currency, 						   ");
		query.append("		a.receiveModeCode, 					   ");
		query.append(" 		d.receiveModeDesc 					   ");
		query.append(" FROM 									   ");
		query.append(" 		CountryCurrencyReceiveMode a, 		   ");
		query.append(" 		Country  b, 						   ");
		query.append(" 		Currency c, 						   ");
		query.append(" 		ReceiveMode d					       ");
		query.append(" WHERE 									   ");
		query.append(" 		a.countryCode = b.countryCode		   ");
		query.append(" AND	a.currencyCode = c.currencyCode		   ");
		query.append(" AND	a.receiveModeCode = d.receiveModeCode  ");

		try
		{
			//Logger.log("getCountryCurrencyReceiveModeList"+query, "CountryCurrencyReceiveMode.java", "CountryCurrencyReceiveMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrencyReceiveModeList", "CountryCurrencyReceiveMode.java", "CountryCurrencyReceiveMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");
		query.append(" 		b.groupName,							");
		query.append(" 		a.countryCode,							");
		query.append(" 		c.country, 								");
		query.append(" 		a.currencyCode, 						");
		query.append(" 		d.currency, 							");
		query.append(" 		e.receiveModeCode, 						");
		query.append(" 		e.receiveModeDesc, 						");
		query.append("		a.isActive								");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyRecvMode a, 		");
		query.append(" 		GroupMaster b, 							");
		query.append(" 		Country c,								");
		query.append(" 		Currency d,								");
		query.append(" 		ReceiveMode e							");
		query.append(" WHERE 										");
		query.append(" 		a.groupId = b.groupId 					");
		query.append(" AND	a.countryCode = c.countryCode			");
		query.append(" AND	a.currencyCode = d.currencyCode			");
		query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
		query.append(" AND	a.isActive	= 'Y'						");
		query.append(" AND	a.groupId	= ?							");
	
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int mapGroupCountryCurrencyReceiveMode(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCntCurData.get(1));
		
		try
		{
			int result = checkGroupCountryCurrencyReceiveModeExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3),(String)grpCntCurData.get(4));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupCountryCurrencyRecvMode(			");
				insQry.append("		groupId,										");
				insQry.append("		countryCode,									");	
				insQry.append("		currencyCode,									");	
				insQry.append("		receiveModeCode,								");	
				insQry.append("		isActive,										");
				insQry.append("		updatedBy,										");
				insQry.append("		updatedUlId,									");
				insQry.append("		updatedDate)									");
				insQry.append("		VALUES (?, ?, ?, ?, 'Y',?,?, " + currentdatetime + ")");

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
	
				try 
				{
					//Logger.log("mapGroupCountryCurrencyReceiveMode : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupCountryCurrencyReceiveMode", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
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
			insQry = null;
			params=null;
			paramTypes=null;
		}

		return insertResult;
	} 

	public int checkGroupCountryCurrencyReceiveModeExists(String groupId, String countryCode, String currencyCode,String receiveModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM GroupCountryCurrencyRecvMode WHERE upper(groupId) = upper( ? ) and  upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(receiveModeCode) = upper( ? ) ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkGroupCountryCurrencyReceiveModeExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupCountryCurrencyReceiveModeExists", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params      = null;
			paramTypes  = null; 
			recordData  = null;
		}

		return result;
	}
	
	/**
	 * This method provides functionality to get Receive Mode Code DropDown data 
	 * 
	 */
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");
		query.append(" 		b.groupName,							");
		query.append(" 		a.countryCode,							");
		query.append(" 		c.country, 								");
		query.append(" 		a.currencyCode, 						");
		query.append(" 		d.currency, 							");
		query.append(" 		e.receiveModeCode, 						");
		query.append(" 		e.receiveModeDesc, 						");
		query.append("		a.isActive								");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyRecvMode a, 		");
		query.append(" 		GroupMaster b, 							");
		query.append(" 		Country c,								");
		query.append(" 		Currency d,								");
		query.append(" 		ReceiveMode e							");
		query.append(" WHERE 										");
		query.append(" 		a.groupId = b.groupId 					");
		query.append(" AND	a.countryCode = c.countryCode			");
		query.append(" AND	a.currencyCode = d.currencyCode			");
		query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
		query.append(" AND	a.isActive	= 'Y'						");
		query.append(" AND	a.groupId	= ?							");
		query.append(" AND	c.countryCode	= ?						");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(ArrayList countryData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		if("".equals((String)countryData.get(1)) && "ALN".equals((String)countryData.get(0)))
		{
			 query.append("Select distinct									");
			 query.append("			a.receiveModeCode,  					");
			 query.append("			e.receiveModeDesc   					");
			 query.append(" FROM 											");	
			 query.append(" 		GroupCountryCurrencyRecvMode a, 		");									
			 query.append(" 		ReceiveMode e							");		
			 query.append(" WHERE 											");
			 query.append(" 	  	a.receiveModeCode  = e.receiveModeCode	");	
			 query.append(" 	AND	a.isActive	= 'Y'						");					
			 query.append(" 	AND	a.groupId	= ?							");
			 
			 params.add((String)countryData.get(0));
			 paramTypes.add(0);
		}
		else if ("FAB".equals((String)countryData.get(0))) 
		{
		    
		    query.append(" WITH base_data AS ( 										");
		    
		    query.append(" SELECT a.groupId, 										");
		    query.append("        b.groupName, 										");
		    query.append("        a.recvCountryCode, 								");
		    query.append("        c.country, 										");
		    query.append("        a.recvCurrencyCode, 								");
		    query.append("        d.currency, 										");
		    query.append("        a.RECVMODE AS receiveModeCode, 					");
		    query.append("        e.receiveModeDesc, 								");
		    query.append("        a.isActive, 										");
		    query.append("        1 AS priority 									");
		    query.append(" FROM GroupCurrencyRate_CIF a 							");
		    query.append(" JOIN GroupMaster b ON a.groupId = b.groupId 				");
		    query.append(" JOIN Country c ON a.recvCountryCode = c.countryCode 		");
		    query.append(" JOIN Currency d ON a.recvCurrencyCode = d.currencyCode 	");
		    query.append(" JOIN ReceiveMode e ON a.RECVMODE = e.receiveModeCode 	");
		    query.append(" WHERE a.isActive = 'Y' 									");
		    query.append(" AND c.isActive = 'Y' 									");
		    query.append(" AND a.groupId = ? 										");
		    query.append(" AND a.sendCountryCode = ? 								");
		    if(countryData.get(2) != null && !countryData.get(2).equals("")) 
		    {
		    	query.append(" AND a.sendCurrencyCode = ? 							");
		    }
		    query.append(" AND a.recvCountryCode = ? 								");
		    query.append(" AND a.custgcifId = ? 									");
		    query.append(" AND a.custcifId = ? 										");
		    
		    query.append(" UNION  													");
		    
		    query.append(" SELECT a.groupId, 										");
		    query.append("        b.groupName, 										");
		    query.append("        a.recvCountryCode, 								");
		    query.append("        c.country, 										");
		    query.append("        a.recvCurrencyCode, 								");
		    query.append("        d.currency, 										");
		    query.append("        a.RECVMODE AS receiveModeCode, 					");
		    query.append("        e.receiveModeDesc, 								");
		    query.append("        a.isActive, 										");
		    query.append("        2 AS priority 									");
		    query.append(" FROM GroupCurrencyRate_GCIF a 							");
		    query.append(" JOIN GroupMaster b ON a.groupId = b.groupId 				");
		    query.append(" JOIN Country c ON a.recvCountryCode = c.countryCode 		");
		    query.append(" JOIN Currency d ON a.recvCurrencyCode = d.currencyCode 	");
		    query.append(" JOIN ReceiveMode e ON a.RECVMODE = e.receiveModeCode 	");
		    query.append(" WHERE a.isActive = 'Y' 									");
		    query.append(" AND c.isActive = 'Y' 									");
		    query.append(" AND a.groupId = ? 										");
		    query.append(" AND a.sendCountryCode = ? 								");
		    if(countryData.get(2) != null && !countryData.get(2).equals("")) 
		    {
		    	query.append(" AND a.sendCurrencyCode = ? 							");
		    }
		    query.append(" AND a.recvCountryCode = ? 								");
		    query.append(" AND a.custgcifId = ? 									");
		    
		    query.append(" UNION  													");
		    
		    query.append(" SELECT a.groupId, 										");
		    query.append("        b.groupName, 										");
		    query.append("        a.recvCountryCode, 								");
		    query.append("        c.country, 										");
		    query.append("        a.recvCurrencyCode, 								");
		    query.append("        d.currency, 										");
		    query.append("        a.RECVMODE AS receiveModeCode, 					");
		    query.append("        e.receiveModeDesc, 								");
		    query.append("        a.isActive, 										");
		    query.append("        3 AS priority 									");
		    query.append(" FROM GroupCurrencyRate a 								");
		    query.append(" JOIN GroupMaster b ON a.groupId = b.groupId 				");
		    query.append(" JOIN Country c ON a.recvCountryCode = c.countryCode 		");
		    query.append(" JOIN Currency d ON a.recvCurrencyCode = d.currencyCode 	");
		    query.append(" JOIN ReceiveMode e ON a.RECVMODE = e.receiveModeCode 	");
		    query.append(" WHERE a.isActive = 'Y' 									");
		    query.append(" AND c.isActive = 'Y' 									");
		    query.append(" AND a.groupId = ? 										");
		    query.append(" AND a.sendCountryCode = ? 								");
		    if(countryData.get(2) != null && !countryData.get(2).equals("")) 
		    {
		    	query.append(" AND a.sendCurrencyCode = ? 							");
		    }
		    query.append(" AND a.recvCountryCode = ? 								");
		
		    query.append(" ) 														");
		    
		    query.append(" SELECT groupId, groupName, recvCountryCode AS countryCode, country, ");
		    query.append("        recvCurrencyCode AS currencyCode, currency, 		");
		    query.append("        receiveModeCode, receiveModeDesc, isActive, priority ");
		    query.append("     FROM base_data 										");		  
		    query.append(" WHERE priority = (SELECT MIN(priority) FROM base_data) 	");
		    query.append(" ORDER BY receiveModeDesc 								");
		    
		    
		    params.add(countryData.get(0)); // groupId
			paramTypes.add(0);
		    params.add(countryData.get(1)); // sendCountry
			paramTypes.add(0);
			if(countryData.get(2) != null && !countryData.get(2).equals("")) 
			{
			    params.add(countryData.get(2)); // sendCurrency
			    paramTypes.add(0);
			}
		    params.add(countryData.get(5)); // recvCountry
			paramTypes.add(0);
		    params.add(countryData.get(3)); // gCifId
			paramTypes.add(0);
		    params.add(countryData.get(4)); // cifId
			paramTypes.add(0);
		    
		    params.add(countryData.get(0));
			paramTypes.add(0);
		    params.add(countryData.get(1));
			paramTypes.add(0);
			if(countryData.get(2) != null && !countryData.get(2).equals("")) 
			{
			    params.add(countryData.get(2)); // sendCurrency
			    paramTypes.add(0);
			}
		    params.add(countryData.get(5));
			paramTypes.add(0);
		    params.add(countryData.get(3));
			paramTypes.add(0);
		    
		    params.add(countryData.get(0));
			paramTypes.add(0);
		    params.add(countryData.get(1));
			paramTypes.add(0);
			if(countryData.get(2) != null && !countryData.get(2).equals("")) 
			{
			    params.add(countryData.get(2)); // sendCurrency
			    paramTypes.add(0);
			}
		    params.add(countryData.get(5));
			paramTypes.add(0);
		}	
		else
		{
			query.append(" SELECT										");
			query.append(" 		a.groupId,								");
			query.append(" 		b.groupName,							");
			query.append(" 		a.countryCode,							");
			query.append(" 		c.country, 								");
			query.append(" 		a.currencyCode, 						");
			query.append(" 		d.currency, 							");
			query.append(" 		e.receiveModeCode, 						");
			query.append(" 		e.receiveModeDesc, 						");
			query.append("		a.isActive								");
			query.append(" FROM 										");
			query.append(" 		GroupCountryCurrencyRecvMode a, 		");
			query.append(" 		GroupMaster b, 							");
			query.append(" 		Country c,								");
			query.append(" 		Currency d,								");
			query.append(" 		ReceiveMode e							");
			query.append(" WHERE 										");
			query.append(" 		a.groupId = b.groupId 					");
			query.append(" AND	a.countryCode = c.countryCode			");
			query.append(" AND	a.currencyCode = d.currencyCode			");
			query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
			query.append(" AND	a.isActive	= 'Y'						");
			query.append(" AND	a.groupId	= ?							");
	
			if(!"".equals((String)countryData.get(1)))
			{
				query.append(" AND	c.countryCode	= ?						");	
			}
		
			if(!"".equals((String)countryData.get(2)))
			{
				query.append(" AND	d.currencyCode	= ?					");	
			}
	
			params.add((String)countryData.get(0));
			paramTypes.add(0);
	
			if(!"".equals((String)countryData.get(1)))
			{
				params.add((String)countryData.get(1));
				paramTypes.add(0);
			}
			
			if(!"".equals((String)countryData.get(2)))
			{
				params.add((String)countryData.get(2));
				paramTypes.add(0);
			}

			if ("ALN".equals((String) countryData.get(0))) {
				if (countryData.size() > 3) {
					String receiveModeCode = (String) countryData.get(3);
					if (receiveModeCode != null && !receiveModeCode.isEmpty()) {
						query.append(" AND e.receiveModeCode = ? ");
						params.add(receiveModeCode);
						paramTypes.add(0);
					}
				}
			}

		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)countryData.get(0));
			 Logger.log("getGroupCountryCurrencyReceiveModeList"+query, "ReceivedMode.java", "ReceivedMode", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "ReceivedMode.java", "ReceivedMode", t, Logger.CRITICAL, (String)countryData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getWalletMasterDataList(ArrayList countryData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

			query.append(" SELECT										");
			query.append(" 		wid,									");	//0
			query.append(" 		walletName,								");	//1
			query.append(" 		walletServiceCode1,						");
			query.append(" 		walletServiceCode2,						");
			query.append(" 		countryCode, 							");
			query.append(" 		countryCurrency, 						");
			query.append(" 		disburseIntId 							"); //6
			query.append(" FROM 										");
			query.append(" 		WalletMaster 							");			
			query.append(" WHERE 										");
			query.append(" 		isActive	= 'Y'						");
			query.append(" AND	groupId	= ?								");
	
			params.add((String)countryData.get(0));
			paramTypes.add(0);
			
			if(!"".equals((String)countryData.get(1)))
			{
				query.append(" AND	countryCode	= ?						");	
				params.add((String)countryData.get(1));
				paramTypes.add(0);
			}
		
			if(!"".equals((String)countryData.get(2)))
			{
				query.append(" AND	countryCurrency	= ?					");	
				params.add((String)countryData.get(2));
				paramTypes.add(0);
			}
			
			query.append(" ORDER BY walletName 							");
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)countryData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWalletMasterDataList ", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL, (String)countryData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupCountryCurrencyReceiveMode(ArrayList grpCtryCurrencyInfo)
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
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+5)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupCountryCurrencyRecvMode SET		");
				updQry.append("		isActive		= ? ,						");
				updQry.append("		updatedBy		= ? ,						");
				updQry.append("		updatedUlId		= ? ,						");
				updQry.append("		updatedDate		= " + currentdatetime + "					");	
				updQry.append("	WHERE 											");
				updQry.append("		groupId			= ?							");
				updQry.append("	AND	countryCode		= ?							");
				updQry.append("	AND	currencyCode	= ?							");
				updQry.append("	AND	receiveModeCode	= ?							");
			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpCtryCurrencyInfo.get(x+4));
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
				Logger.log("Error in modifyGroupCountryCurrencyReceiveMode", "Group.java", "Group", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryCurrencyReceiveMode", "Group.java", "Group", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry 			= null;
			quries			= null;
			params    		= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
		}

		return insertResult;
	} 
	
	public ArrayList getGroupCountryCurrencyReceiveMode(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");
		query.append(" 		b.groupName,							");
		query.append(" 		a.countryCode,							");
		query.append(" 		c.country, 								");
		query.append(" 		a.currencyCode, 						");
		query.append(" 		d.currency, 							");
		query.append(" 		e.receiveModeCode, 						");
		query.append(" 		e.receiveModeDesc, 						");
		query.append("		a.isActive								");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyRecvMode a, 		");
		query.append(" 		GroupMaster b, 							");
		query.append(" 		Country c,								");
		query.append(" 		Currency d,								");
		query.append(" 		ReceiveMode e							");
		query.append(" WHERE 										");
		query.append(" 		a.groupId = b.groupId 					");
		query.append(" AND	a.countryCode = c.countryCode			");
		query.append(" AND	a.currencyCode = d.currencyCode			");
		query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
		query.append(" AND	a.groupId	= ?							");
	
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
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeDtl(String groupId ,String countryCode ,String currencyCode ,String receiveModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.receiveModeCode,						");
		query.append(" 		b.receiveModeDesc						");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyRecvMode a, 		");
		query.append(" 		ReceiveMode b							");
		query.append(" WHERE 										");
		query.append(" 		a.receiveModeCode = b.receiveModeCode	");
		query.append(" AND	a.isActive			= 'Y'				");
		query.append(" AND	a.groupId			= ?					");
		query.append(" AND	a.countryCode		= ?					");
		query.append(" AND	a.currencyCode		= ?					");
		query.append(" AND	a.receiveModeCode	= ?					");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceiveModeDtl", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	//getTransactionType
	public ArrayList getGroupCountryCurrencyTransactionType(ArrayList countryData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" Select 										");
		query.append("			txnType     						");
		query.append(" FROM 										");	
		query.append(" 		GrpConCurRecvModeTxnType  		 		");										
		query.append(" WHERE 										");
		query.append(" 		groupId				= ?					");
		query.append(" 	AND	recvcountrycode		= ?				    ");
		query.append(" 	AND	recvcurrencycode	= ?				    ");
		query.append(" 	AND	recvModeCode		= ?				    ");
		query.append(" 	AND	isActive			= 'Y'			 	");	
		 
		params.add((String)countryData.get(0));
		paramTypes.add(0);
		params.add((String)countryData.get(1));
		paramTypes.add(0);
		params.add((String)countryData.get(2));
		paramTypes.add(0);
		params.add((String)countryData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)countryData.get(0));
			 Logger.log("getGroupCountryCurrencyTransactionType"+query, "ReceivedMode.java", "ReceivedMode", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyTransactionType", "ReceivedMode.java", "ReceivedMode", t, Logger.CRITICAL, (String)countryData.get(0));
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
