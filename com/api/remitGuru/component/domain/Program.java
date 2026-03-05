/*
 * @(#)Program.java	22-May-2012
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
*  Class Name:			Program

*  Class Description:	This class use to manage Program details.

*  Methods List: 
 
    public int addProgram(ArrayList programInfo);
	
	public int checkProgramExists(String programCode);
	
	public ArrayList getProgramList();
	
	public ArrayList getProgramDetails(String programCode);
	
	public int modifyProgram(ArrayList formData);
	
	public int addCountryCurrencySendModeProgram(ArrayList countryCurrencyInfo);
	
	public int checkCountryCurrencySendModeProgramExists(String countryCode, String currencyCode, String sendModeCode, String programCode);
	
	public ArrayList getCountryCurrencySendModeProgramList();
	
	public int mapGroupCountryCurrencySendModeProgram(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencySendModeProgramExists(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode);
	
	public int modifyGroupCountryCurrencySendModeProgram(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId);
	
	       					
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addProgramAction.jsp

*  Version:				1.00, 22-May-2012

*  Author:				Shankar
*/

public class Program implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Program(){

		repository = new SQLRepository();
	}
	
	public int addProgram(ArrayList programInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int insertResult		        = -1;
		StringBuffer insQry		        = new StringBuffer();

		String currentdatetime = SQLRepository.getCurrentDatetime((String)programInfo.get(2));
		
		try
		{
			int result = checkProgramExists((String)programInfo.get(0), (String)programInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO Program (					");
				insQry.append("		programCode,						");
				insQry.append("		programDesc,                     ");				
				insQry.append("		createdBy,							");
				insQry.append("		createdUlId,							");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ?, ?," + currentdatetime + " )");

				params.add(((String)programInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)programInfo.get(1));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addProgram : "+insQry.toString(), "Program.java", "Program", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)programInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addProgram", "Program.java", "Program", t, Logger.CRITICAL,(String)programInfo.get(2));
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
			Logger.log("Error in addProgram", "Program.java", "Program", t, Logger.CRITICAL,(String)programInfo.get(2));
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

	public int checkProgramExists(String programCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT programCode FROM Program WHERE upper(programCode) = upper( ? )");

		params.add(programCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkProgramExists : "+selectRecordQry.toString(), "Program.java", "Program", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkProgramExists", "Program.java", "Program", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;	
		}

		return result;
	}
	
	public ArrayList getProgramList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		programCode,	");
		query.append("		programDesc		");
		query.append(" FROM					");
		query.append("		Program		 	");
		query.append(" ORDER BY				");
		query.append("		programCode		");

		try
		{
			//Logger.log("getProgramList"+query, "Program.java", "Program", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProgramList", "Program.java", "Program", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getProgramDetails(String programCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT                       ");
		query.append("		programCode,			");
		query.append("		programDesc		        ");
		query.append(" FROM							");
		query.append("		Program			        ");
		query.append(" WHERE					    ");
		query.append("		programCode = ?	    ");

		params.add(programCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getProgramDetails"+query, "Program.java", "Program", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProgramDetails", "Program.java", "Program", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;	
			
		}

		return result;
	}
	
	public int modifyProgram(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult                = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(2));
		 
		try
		{
			updQry.append(" UPDATE	Program  SET		");
			updQry.append("		programDesc		  = ?,	    ");				
			updQry.append("		updatedBy	= ?,	          	");
			updQry.append("		updatedUlId	= ?,		        ");
			updQry.append("		updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE							   ");
			updQry.append("		programCode	      = ?	   ");
			
			params.add((String)formData.get(1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add(((String)formData.get(0)).toUpperCase());
			paramTypes.add(0);
			
		
			//Logger.log("modifyProgram: "+updQry.toString(), "Program.java", "Program", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(2));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyProgram", "Program.java", "Program", t, Logger.CRITICAL, (String)formData.get(2));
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
	
	public int addCountryCurrencySendModeProgram(ArrayList countryCurrencyInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
	    int insertResult		        = -1;
	    String currentdatetime = SQLRepository.getCurrentDatetime((String)countryCurrencyInfo.get(4));
	    
		try
		{
		int result = checkCountryCurrencySendModeProgramExists((String)countryCurrencyInfo.get(0), (String)countryCurrencyInfo.get(1),(String)countryCurrencyInfo.get(2),(String)countryCurrencyInfo.get(3), (String)countryCurrencyInfo.get(4));

			if (result != -9)
			{
				insQry.append(" INSERT INTO CountryCurrencySendModeProgram(   ");
				insQry.append("		countryCode,				              ");
				insQry.append("		currencyCode,				              ");	
				insQry.append("		sendModeCode,				              ");
				insQry.append("		programCode,				              ");
				insQry.append("		createdBy,								  ");
				insQry.append("		createdUlId,							  ");
				insQry.append("		createdDate	)							  ");
				insQry.append("		VALUES (?, ?, ?, ? ,?, ?, " + currentdatetime + " )");

				params.add((String)countryCurrencyInfo.get(0));
				paramTypes.add(0);
				params.add((String)countryCurrencyInfo.get(1));
				paramTypes.add(0);
				params.add((String)countryCurrencyInfo.get(2));
				paramTypes.add(0);
				params.add((String)countryCurrencyInfo.get(3));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);
				try 
				{
					//Logger.log("checkCountryCurrencySendModeProgramExists : "+insQry.toString(), "CountryCurrencySendMode.java", "CountryCurrencySendMode", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)countryCurrencyInfo.get(4));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in checkCountryCurrencySendModeProgramExists", "Program.java", "Program", t, Logger.CRITICAL, (String)countryCurrencyInfo.get(4));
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
			Logger.log("Error in addCountryCurrencySendModeProgram", "Program.java", "Program", t, Logger.CRITICAL, (String)countryCurrencyInfo.get(4));
			insertResult = -1;
		}
		finally{
			
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	} 

	public int checkCountryCurrencySendModeProgramExists(String countryCode, String currencyCode, String sendModeCode, String programCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM CountryCurrencySendModeProgram WHERE upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(sendModeCode) = upper( ? )and upper(programCode) = upper( ? )");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCountryCurrencySendModeProgramExists : "+selectRecordQry.toString(), "CountryCurrencySendModeProgram.java", "CountryCurrencySendModeProgram", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);	
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountryCurrencySendModeProgramExists", "Program.java", "Program", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getCountryCurrencySendModeProgramList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT									");
		query.append(" 		a.countryCode,						");
		query.append(" 		b.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		c.currency, 						");
		query.append("		a.sendModeCode, 					");
		query.append(" 		d.sendModeDesc, 					");
		query.append("		a.programCode, 					    ");
		query.append("		e.programDesc 					    ");
		query.append(" FROM 									");
		query.append(" 		CountryCurrencySendModeProgram a, 	");
		query.append(" 		Country  b, 						");
		query.append(" 		Currency c, 						");
		query.append(" 		SendMode d,							");
		query.append(" 		Program e							");
		query.append(" WHERE 									");
		query.append(" 		a.countryCode  = b.countryCode		");
		query.append(" AND	a.currencyCode = c.currencyCode		");
		query.append(" AND	a.programCode  = e.programCode		");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");

		try
		{
			//Logger.log("getCountryCurrencySendModeProgramList"+query, "CountryCurrencySendMode.java", "CountryCurrencySendMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrencySendModeProgramList", "Program.java", "Program", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int mapGroupCountryCurrencySendModeProgram(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCntCurData.get(1));
		
		try
		{
			int result = checkGroupCountryCurrencySendModeProgramExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3), (String)grpCntCurData.get(4),(String)grpCntCurData.get(5));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GrpCntCurSendModeProgram(   		   ");
				insQry.append("		groupId,								       ");
				insQry.append("		countryCode,							       ");	
				insQry.append("		currencyCode,							       ");	
				insQry.append("		sendModeCode,							       ");	
				insQry.append("		programCode,							       ");				
				insQry.append("		dueDay,							       		   ");
				insQry.append("		dueHour,							       	   ");				
				insQry.append("		isActive,								       ");
				insQry.append("		updatedBy,								       ");
				insQry.append("		updatedUlId,								   ");
				insQry.append("		updatedDate,							       ");
				insQry.append("		programName,							       ");
				insQry.append("		displayOrder,							       ");
				insQry.append("		channelId)							       	   ");
				insQry.append("		VALUES (?, ?, ?, ?, ?, '0','0', 'Y',?, ?, " + currentdatetime + ",?,?,?)  ");

				params.add((String)grpCntCurData.get(1));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(2));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(3));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(4));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(5));
				paramTypes.add(0);
				//params.add((String)grpCntCurData.get(0));
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(6));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(7));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(8));
				paramTypes.add(0);
	
				try 
				{
					//Logger.log("mapGroupCountryCurrencySendModeProgram : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupCountryCurrencySendModeProgram", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL,(String)grpCntCurData.get(1));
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
			Logger.log("Error in addGroupCountryCurrency", "Program.java", "Program", t, Logger.CRITICAL, (String)grpCntCurData.get(1));
			insertResult = -1;
		}
		finally{
			
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	} 

	public int checkGroupCountryCurrencySendModeProgramExists(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT programCode FROM GrpCntCurSendModeProgram WHERE upper(groupId) = upper( ? ) and  upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(sendModeCode) = upper( ? )and upper(programCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkGroupCountryCurrencySendModeProgramExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupCountryCurrencySendModeProgramExists", "Program.java", "Program", t, Logger.CRITICAL, groupId);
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
	
	public int modifyGroupCountryCurrencySendModeProgram(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                          = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              = null;
		ArrayList<Integer> paramTypes	              = null;
		StringBuffer updQry		                      = new StringBuffer();
		int insertResult		                      = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)grpCtryCurrencyInfo.get(1));
		
		try
		{
	 		for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+9)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GrpCntCurSendModeProgram SET				");
				updQry.append("		programName		= ? ,						    ");//6
				updQry.append("		displayOrder	= ? ,						    ");//7
				updQry.append("		isActive		= ? ,						    ");//
	 			updQry.append("		channelId 		= ? ,						    ");//
				updQry.append("		updatedBy		= ? ,						    ");
				updQry.append("		updatedUlId		= ? ,						    ");
				updQry.append("		updatedDate		= " + currentdatetime + "					    ");	
				updQry.append("	WHERE 											    ");
				updQry.append("		groupId			= ?							    ");//0
				updQry.append("	AND	countryCode		= ?							    ");//1
				updQry.append("	AND	currencyCode	= ?							    ");//2
				updQry.append("	AND	sendModeCode	= ?							    ");//3
				updQry.append("	AND	programCode  	= ?							    ");//4
				
			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)grpCtryCurrencyInfo.get(x+5));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+6));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+7));
				paramTypes.add(0);
	 			params.add((String)grpCtryCurrencyInfo.get(x+8));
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
				params.add((String)grpCtryCurrencyInfo.get(x+4));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupCountryCurrencySendModeProgram : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCountryCurrencySendModeProgram", "Program.java", "Program", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryCurrencySendModeProgram", "Program.java", "Program", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	
	public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId)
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
		query.append(" 		a.programCode, 					        ");//8
		query.append(" 		a.programName, 					        ");//9
		query.append("		a.isActive							    ");
		query.append("   FROM 									    ");
		query.append(" 		GrpCntCurSendModeProgram a,				");
		query.append(" 		GroupMaster b, 						    ");
		query.append(" 		Country c,							    ");
		query.append(" 		Currency d,							    ");
		query.append(" 		SendMode e,							    ");
		query.append(" 		Program f							    ");
		query.append(" WHERE 									    ");
		query.append(" 		 a.groupId      = b.groupId  		    ");
		query.append(" AND	a.isActive		= 'Y'		            ");
		query.append(" AND	a.countryCode   = c.countryCode		    ");
		query.append(" AND	a.currencyCode  = d.currencyCode	    ");
		query.append(" AND	a.sendModeCode  = e.sendModeCode	    ");
		query.append(" AND	a.programCode   = f.programCode		    ");
		query.append(" AND  a.groupId = ?						    ");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeProgramList", "Program.java", "Program", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencySendModeProgram(String groupId, String countryCode)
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
		query.append("		a.displayOrder,						    ");//12
		query.append("		a.channelId							    ");//13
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
		query.append(" AND  a.groupId 		= ?					    ");

		params.add(groupId);
		paramTypes.add(0);
		
		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}

		query.append(" ORDER BY a.displayOrder 						");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeProgram", "Program.java", "Program", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId, String countryCode)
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

		params.add(groupId);
		paramTypes.add(0);
		
		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}

		query.append(" ORDER BY a.displayOrder 						");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeProgramList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	
	public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId, String countryCode, String channelId)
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
		query.append("		a.displayOrder,						    ");//13
		query.append("		a.uniqueIdentifierType,					");//14
		query.append("		a.uniqueIdentifierVal					");//15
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

		params.add(groupId);
		paramTypes.add(0);
		
		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}
		
		if(channelId.equals("BRANCH"))
		{
			query.append(" AND	a.channelId		= ?					");

			params.add(channelId);
			paramTypes.add(0);
		}
		else if(channelId.equals(""))
		{
			query.append(" AND (a.channelId IS NULL OR a.channelId = '')	");
		}
		else
		{
			query.append(" AND (a.channelId = ? OR	(a.channelId IS NULL OR a.channelId = '')  )		");
		
			params.add(channelId);
			paramTypes.add(0);
		}

		query.append(" ORDER BY a.displayOrder 						");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeProgramList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	

	public ArrayList getGroupCountryCurrencySendModeProgramChannelList(String groupId, String countryCode, String channelId)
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
		query.append("		a.displayOrder,						    ");//12
		query.append("		a.channelId							    ");//13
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
		query.append(" AND  a.groupId 		= ?					    ");

		params.add(groupId);
		paramTypes.add(0);
		
		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}
		
		if (!channelId.equals(""))	
		{
			query.append(" AND	a.channelId	= ?					");

			params.add(channelId);
			paramTypes.add(0);
		}
		
		query.append(" ORDER BY a.displayOrder 						");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencySendModeProgramChannelList", "Program.java", "Program", t, Logger.CRITICAL, groupId);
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
