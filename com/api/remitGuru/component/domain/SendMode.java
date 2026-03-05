/*
 * @(#)SendMode.java	29-Mar-2012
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
*  Class Name:			SendMode

*  Class Description:	This class use to manage SendMode details.

*  Methods List:        
 
    public int addSendMode(ArrayList sendModeInfo);
	
	public int checkSendModeExists(String sendModeCode);
	
	public ArrayList getActiveSendModeList();
	
	public ArrayList getSendModeDetails(String sendModeCode);
	
	public int modifySendMode(ArrayList formData);
	
	public int addCountryCurrencySendMode(ArrayList countryCurrencyInfo);
	
	public int checkCountryCurrencySendModeExists(String countryCode, String currencyCode, String sendModeCode);
	
	public ArrayList getCountryCurrencySendModeList();
	
	public ArrayList getCountryCurrencySendMode();
	
	public int modifyGroupCountryCurrencySendMode(ArrayList grpCtryCurrencyInfo);
	
	public int mapGroupCountryCurrencySendMode(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencySendModeExists(String groupId, String countryCode, String currencyCode, String sendModeCode);
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId);
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId, String countryCode);
	
	public ArrayList getGroupCountryCurrencySendModeDtl(String groupId, String countryCode, String currencyCode, String sendModeCode);
	
	public ArrayList getCorrBankGroupCountryCurrencySendModeList(String groupId,String bankId);
	
	public ArrayList getGroupSendModeProgramNameList(String groupId, String countryCode,String sendModeCode,String programCode);


*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addSendModeAction.jsp

*  Version:				1.00, 29-Mar-2012

*  Author:				Shankar
*/

public class SendMode implements Serializable{

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public SendMode(){

		repository = new SQLRepository();
	}
	
	public int addSendMode(ArrayList sendModeInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)sendModeInfo.get(2));
		
		try
		{
			int result = checkSendModeExists((String)sendModeInfo.get(0), (String)sendModeInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO SendMode (			");
				insQry.append("		sendModeCode,				");
				insQry.append("		sendModeDesc,				");
				insQry.append("		pullFlag, 							");
				insQry.append("		createdBy,						");
				insQry.append("		createdUlId,						");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ?, ?, ?, ?, " + currentdatetime + " )");
			
				params.add(((String)sendModeInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)sendModeInfo.get(1));
				paramTypes.add(0);
				params.add((String)sendModeInfo.get(3));//pullFlag
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addSendMode : "+insQry.toString(), "SendMode.java", "SendMode", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)sendModeInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addSendMode", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)sendModeInfo.get(2));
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
			Logger.log("Error in addSendMode", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)sendModeInfo.get(2));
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

	public int checkSendModeExists(String sendModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT sendModeCode FROM SendMode WHERE upper(sendModeCode) = upper( ? )");

		params.add(sendModeCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkSendModeCodeExists : "+selectRecordQry.toString(), "SendMode.java", "SendMode", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkSendModeExists", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getActiveSendModeList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT				");
		query.append("		sendModeCode,	");
		query.append("		sendModeDesc	");
		query.append(" FROM					");
		query.append("		SendMode		");
		query.append(" ORDER BY				");
		query.append("		sendModeCode	");

		try
		{
			//Logger.log("getActiveSendModeList"+query, "SendMode.java", "SendMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveSendModeList", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getSendModeDetails(String sendModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		

		query.append(" SELECT                  ");
		query.append("		sendModeCode,	   ");
		query.append("		sendModeDesc,	   ");
		query.append("		pullFlag		   ");
		query.append(" FROM					   ");
		query.append("		SendMode		   ");
		query.append(" WHERE				   ");
		query.append("		sendModeCode = ?   ");

		params.add(sendModeCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getSendModeDetails"+query, "SendMode.java", "SendMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSendModeDetails", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;
		}

		return result;
	}
	
	public int modifySendMode(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(3));
		
		try
		{
			updQry.append(" UPDATE	SendMode  SET	  ");
			updQry.append("		sendModeDesc	= ?,  ");
			updQry.append("		pullFlag		= ?,	  ");
			updQry.append("		updatedBy	= ?,		");
			updQry.append("		updatedUlId	= ?,		");
			updQry.append("		updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE					  ");
			updQry.append("		sendModeCode	= ?   ");
			
			params.add((String)formData.get(1));
			paramTypes.add(0);
			params.add((String)formData.get(2));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add(((String)formData.get(0)).toUpperCase());
			paramTypes.add(0);			
		
			//Logger.log("modifySendMode: "+updQry.toString(), "SendMode.java", "SendMode", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(3));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySendMode", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)formData.get(3));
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

	public int addCountryCurrencySendMode(ArrayList countryCurrencyInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult			    = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)countryCurrencyInfo.get(3));
		
		try
		{
			int result = checkCountryCurrencySendModeExists((String)countryCurrencyInfo.get(0), (String)countryCurrencyInfo.get(1),(String)countryCurrencyInfo.get(2), (String)countryCurrencyInfo.get(3) );

			if (result != -9)
			{
				insQry.append(" INSERT INTO CountryCurrencySendMode(  ");
				insQry.append("		countryCode,				      ");
				insQry.append("		currencyCode,				      ");	
				insQry.append("		sendModeCode,				      ");
				insQry.append("		createdBy,						  ");
				insQry.append("		createdUlId,					  ");
				insQry.append("		createdDate )					  ");
				insQry.append("		VALUES (?, ?, ? , ?, ?, " + currentdatetime + " )");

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
					//Logger.log("checkCountryCurrencySendModeExists : "+insQry.toString(), "SendMode.java", "SendMode", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)countryCurrencyInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in checkCountryCurrencySendModeExists", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)countryCurrencyInfo.get(3));
					insertResult = -1;
				}
				finally
				{
					paramTypes = null;
					params     = null;
					insQry     = null;
				}				
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addCountryCurrencySendMode", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)countryCurrencyInfo.get(3));
			insertResult = -1;
		}
		finally
		{
			paramTypes = null;
			params     = null;
		}

		return insertResult;
	} 
	
	public int checkCountryCurrencySendModeExists(String countryCode, String currencyCode, String sendModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM CountryCurrencySendMode WHERE upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(sendModeCode) = upper( ? )");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCountryCurrencySendModeExists : "+selectRecordQry.toString(), "SendMode.java", "SendMode", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountryCurrencySendModeExists", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{			
			recordData		= null;
			selectRecordQry = null;
			paramTypes      = null;
			params          = null;
		}
		
		return result;
	}
	
	public ArrayList getCountryCurrencySendModeList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT									");
		query.append(" 		a.countryCode,						");
		query.append(" 		b.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		c.currency, 						");
		query.append("		a.sendModeCode, 					");
		query.append(" 		d.sendModeDesc 						");
		query.append(" FROM 									");
		query.append(" 		CountryCurrencySendMode a, 			");
		query.append(" 		Country  b, 						");
		query.append(" 		Currency c, 						");
		query.append(" 		SendMode d							");
		query.append(" WHERE 									");
		query.append(" 		a.countryCode = b.countryCode		");
		query.append(" AND	a.currencyCode = c.currencyCode		");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");

		try
		{
			//Logger.log("getCountryCurrencySendModeList"+query, "SendMode.java", "SendMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrencySendModeList", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getCountryCurrencySendMode(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency,						");
		query.append(" 		a.sendModeCode 					");
		query.append(" FROM 								");
		query.append(" 		CountryCurrencySendMode a, 		");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");

		try
		{
			//Logger.log("getCountryCurrencyList"+query, "SendMode.java", "SendMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrencySendMode", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int modifyGroupCountryCurrencySendMode(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int insertResult		                     = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+5)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupCountryCurrencySendMode SET		");
				updQry.append("		isActive		= ? ,						");
				updQry.append("		updatedBy		= ? ,						");
				updQry.append("		updatedUlId		= ? ,						");
				updQry.append("		updatedDate		= " + currentdatetime + "					");	
				updQry.append("	WHERE 											");
				updQry.append("		groupId			= ?							");
				updQry.append("	AND	countryCode		= ?							");
				updQry.append("	AND	currencyCode	= ?							");
				updQry.append("	AND	sendModeCode	= ?							");
			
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
				//Logger.log("modifyGroupCountryCurrencySendMode : "+updQry.toString(), "SendMode.java", "SendMode", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCountryCurrencySendMode", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryCurrencySendMode", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	
	public int mapGroupCountryCurrencySendMode(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCntCurData.get(1));

		try
		{
			int result = checkGroupCountryCurrencySendModeExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3), (String)grpCntCurData.get(4));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupCountryCurrencySendMode(	");
				insQry.append("		groupId,								");
				insQry.append("		countryCode,							");	
				insQry.append("		currencyCode,							");	
				insQry.append("		sendModeCode,							");	
				insQry.append("		isActive,								");
				insQry.append("		createdBy,								");
				insQry.append("		createdUlId,							");
				insQry.append("		createdDate)							");
				insQry.append("		VALUES (?, ?, ?, ?, 'Y',?, ?, " + currentdatetime + ")	");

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
					//Logger.log("mapGroupCountryCurrency : "+insQry.toString(), "SendMode.java", "SendMode", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupCountryCurrency", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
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
			Logger.log("Error in addGroupCountryCurrency", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
			insertResult = -1;
		}
		finally{
			insQry      = null;
			params      = null;
			paramTypes  = null;
		}

		return insertResult;
	} 
	
	public int checkGroupCountryCurrencySendModeExists(String groupId, String countryCode, String currencyCode, String sendModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM GroupCountryCurrencySendMode WHERE upper(groupId) = upper( ? ) and  upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(sendModeCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkGroupCountryCurrencyExists : "+selectRecordQry.toString(), "SendMode.java", "SendMode", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupCountryCurrencyExists", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append(" 		e.sendModeCode, 					");
		query.append(" 		e.sendModeDesc, 					");
		query.append("		a.isActive							");
		query.append("   FROM 									");
		query.append(" 		GroupCountryCurrencySendMode a, 	");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d,							");
		query.append(" 		SendMode e							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.sendModeCode  = e.sendModeCode	");
		query.append(" AND	a.groupId = ?						");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeList", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencySendMode(String groupId, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append(" 		e.sendModeCode, 					");
		query.append(" 		e.sendModeDesc, 					");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrencySendMode a, 	");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d,							");
		query.append(" 		SendMode e							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append("  AND	a.currencyCode = d.currencyCode		");
		query.append("  AND	a.sendModeCode  = e.sendModeCode	");
		query.append(" AND	a.groupId		= ?					");
		
		params.add(groupId);
		paramTypes.add(0);
		
		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?				");

			params.add(countryCode);
			paramTypes.add(0);
		}		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeList", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencySendModeDtl(String groupId, String countryCode, String currencyCode, String sendModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append(" 		e.sendModeCode, 					");
		query.append(" 		e.sendModeDesc, 					");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrencySendMode a, 	");
		query.append(" 		GroupCountryCurrency f, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d,							");
		query.append(" 		SendMode e							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.sendModeCode  = e.sendModeCode	");
		query.append(" AND	a.groupId = f.groupId 				");
		query.append(" AND	a.countryCode = f.countryCode		");
		query.append(" AND	a.currencyCode = f.currencyCode		");
		query.append(" AND	a.isActive		= 'Y'				");
		query.append(" AND	f.isActive		= 'Y'				");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.countryCode	= ?					");
		query.append(" AND	a.currencyCode	= ?					");
		query.append(" AND	a.sendModeCode	= ?					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeDtl", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append(" 		e.sendModeCode, 					");
		query.append(" 		e.sendModeDesc, 					");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrencySendMode a, 	");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d,							");
		query.append(" 		SendMode e							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append("  AND	a.currencyCode = d.currencyCode		");
		query.append("  AND	a.sendModeCode  = e.sendModeCode	");
		query.append(" AND	a.isActive		= 'Y'				");
		query.append(" AND	a.groupId		= ?					");
		
		params.add(groupId);
		paramTypes.add(0);
		
		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?				");

			params.add(countryCode);
			paramTypes.add(0);
		}		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeList", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getCorrBankGroupCountryCurrencySendModeList(String groupId,String bankId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append(" 		e.sendModeCode, 					");
		query.append(" 		e.sendModeDesc	 					");		
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrencySendMode a, 	");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d,							");
		query.append(" 		SendMode e,							");
		query.append(" 		GroupCorrBankAccDetails f			");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.sendModeCode  = e.sendModeCode	");
		query.append(" AND	a.groupId = f.groupId				");
		query.append(" AND	a.countryCode = f.countryCode		");
		query.append(" AND	a.currencyCode = f.currencyCode		");
		query.append(" AND	a.sendModeCode = f.sendModeCode		");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND  f.bankId = ?						");
		query.append(" AND  f.status = 'Y'						");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	b.isActive = 'Y'					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(bankId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCorrBankGroupCountryCurrencySendModeList", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupSendModeProgramNameList(String groupId, String countryCode,String sendModeCode,String programCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    ");//
		query.append(" 		a.groupId,							    ");//0
		query.append(" 		b.groupName,						    ");//1
		query.append(" 		a.countryCode,						    ");//2
		query.append(" 		c.country, 							    ");//3
		query.append(" 		a.currencyCode, 					    ");//4
		query.append(" 		d.currency,  						    ");//5
		query.append(" 		e.sendModeCode, 					    ");//6
		query.append(" 		e.sendModeDesc, 					    ");//7
		query.append(" 		f.programCode, 					        ");//8
		query.append(" 		f.programDesc, 					        ");//9
		query.append("		a.isActive,							    ");//10
		query.append("		a.programName,						    ");//11
		query.append("		a.displayOrder						    ");//12
		query.append("   FROM 									    ");
		query.append(" 		GrpCntCurSendModeProgram a,				");
		query.append(" 		GroupMaster b, 						    ");
		query.append(" 		Country c,							    ");
		query.append(" 		Currency d,							    ");
		query.append(" 		SendMode e,							    ");
		query.append(" 		Program f							    ");
		query.append(" WHERE 									    ");
		query.append(" 		 a.groupId      = b.groupId  		    ");		
		query.append(" AND	a.countryCode   = c.countryCode		    ");
		query.append(" AND	a.currencyCode  = d.currencyCode	    ");
		query.append(" AND	a.sendModeCode  = e.sendModeCode	    ");
		query.append(" AND	a.programCode   = f.programCode		    ");
		query.append(" AND	a.isActive		= 'Y'		            ");
		query.append(" AND  a.groupId 		= ?					    ");
		query.append(" AND	a.countryCode	= ?						");
		query.append(" AND	a.sendModeCode	= ?						");
		query.append(" AND	a.programCode	= ?						");
		query.append(" ORDER BY a.displayOrder 						");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeProgramList", "SendMode.java", "SendMode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getSendModeProgramCodeList(ArrayList sendData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
			
		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		a.sendModeCode,						");
		query.append(" 		a.programCode,						");
		query.append(" 		a.minTxnLimit,						");
		query.append(" 		a.maxTxnLimit, 						");
		query.append(" 		b.programName 						");	
		query.append(" FROM 									");
		query.append(" 		GroupRiskLimitRules	a,			 	");
		query.append(" 		GrpCntCurSendModeProgram	b						 	");
		query.append(" WHERE 									");
		query.append(" 		a.groupId 	  = ?		 			");
		query.append(" AND	? between a.minTxnLimit and a.maxTxnLimit");
		query.append(" AND a.recordStatus = 'A'					");
		query.append(" AND a.programCode = b.programCode 	    ");
		query.append(" AND a.groupId = b.groupId 	    ");
		query.append(" AND a.sendModeCode =b.sendModeCode 	    ");
		query.append(" AND a.sendCountryCode = b.countryCode    ");
		query.append(" AND a.sendCurrencyCode = b.currencyCode 	 ");
		
		params.add((String)sendData.get(0));
		paramTypes.add(0);
		params.add((String)sendData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)sendData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSendModeProgramCodeList", "SendMode.java", "SendMode", t, Logger.CRITICAL, (String)sendData.get(0));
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
