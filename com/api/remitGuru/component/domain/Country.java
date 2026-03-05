/*
 * @(#)Country.java	30-Mar-2012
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
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			Country

*  Class Description:	This class use to manage Country details.

*  Methods List:        


    public int addCountry(ArrayList countryInfo);
	
	public int checkCountryExists(String countryCode);
	
	public ArrayList getCountryList();
	
	public ArrayList getCountryDetails(String countryCode);
	
	public int modifyCountry(ArrayList formData);
	
	public int addCountryCurrency(ArrayList countryInfo);
	
	public int checkCountryCurrencyExists(String countryCode, String currencyCode);
	
	public ArrayList getCountryCurrencyList();
	
	public ArrayList getActiveStateList(String countryCode);
	
	public ArrayList getActiveCountriesList();
	
	public ArrayList getActiveCityList(String countryCode, String state);
	
	public int addState(ArrayList stateInfo);
	
	public int checkStateExists(String countryCode);
	
	public ArrayList getCountryPhoneCode();
	
	public ArrayList getNationalityList(String groupId);
	
	public ArrayList getCitizenshipList(String groupId, String keyword);
	
	public ArrayList getCountryCurrency(String groupId);
	
	public ArrayList getRecvCountryCurrency(String groupId);
	
	public ArrayList getStateDetails(String countryCode);
	
	public int modifyState(ArrayList formData);
	
	public ArrayList getActiveStateDetails(String countryCode);
	
	public ArrayList getStateCityDetails(String countryCode,String state);
	
	public ArrayList getIndustryList(String groupId,String keyword);
	
	public ArrayList getProfessionList(String groupId,String keyword);
	
	public ArrayList getDesignation(String groupId, String keyword);
	
	public ArrayList getIncomeList(String groupId);
	
	public ArrayList getStateDetails(ArrayList stateData);

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addCountryAction.jsp

*  Version:				1.00, 30-Mar-2012

*  Author:				Shankar
*/


public class Country implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Country(){

		repository = new SQLRepository();
	}
	
	public int addCountry(ArrayList countryInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
	    int insertResult		            = -1;
	    String currentdatetime = SQLRepository.getCurrentDatetime((String)countryInfo.get(9));
	   
		try
		{
			int result = checkCountryExists((String)countryInfo.get(0),(String)countryInfo.get(9));

			if (result != -9)
			{
				insQry.append(" INSERT INTO Country (					");
				insQry.append("		countryCode,						");
				insQry.append("		country,							");
				insQry.append("		isoCountryCode,						");
				insQry.append("		countryPhoneCode,					");
				insQry.append("		numericCode,						");
				insQry.append("		displayOrder,						");
				insQry.append("		timeZone,							");
				insQry.append("		isNegativeCountry,					");
				insQry.append("		isActive ,				   			");
				insQry.append("		createdBy,							");
				insQry.append("		createdUlId,						");
				insQry.append("		createdDate ) VALUES (				");
				insQry.append("		? , ? , ? , ? , ? ,?, ?, ?, ?, ?,?, " + currentdatetime + ")	    ");

				

				params.add(((String)countryInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)countryInfo.get(1));
				paramTypes.add(0);
				params.add(((String)countryInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				params.add((String)countryInfo.get(3));
				paramTypes.add(0);
				params.add((String)countryInfo.get(4));
				paramTypes.add(0);
				params.add((String)countryInfo.get(5));
				paramTypes.add(0);
				params.add((String)countryInfo.get(6));
				paramTypes.add(0);
				params.add((String)countryInfo.get(7));
				paramTypes.add(0);
				params.add((String)countryInfo.get(8));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("addCountry : "+insQry.toString(), "addCountry.java", "addCountry", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)countryInfo.get(9));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addCountry while inseting record", "Country.java", "Country", t, Logger.CRITICAL, (String)countryInfo.get(9));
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
			Logger.log("Error in addCountry", "Country.java", "Country", t, Logger.CRITICAL, (String)countryInfo.get(9));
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
	
	public int checkCountryExists(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;
		StringBuffer selectRecordQry = new StringBuffer();
		
		selectRecordQry.append("SELECT countryCode FROM Country WHERE countryCode = ? ");

		if("IFR".equalsIgnoreCase(groupId) || "RRR".equalsIgnoreCase(groupId))
			selectRecordQry.append("AND isActive = 'Y' AND isNegativeCountry='N' ");
					
		params.add(countryCode.toUpperCase());
		paramTypes.add(0);

		ArrayList recordData  = new ArrayList();
		try
		{
			//Logger.log("checkCountryExists : "+selectRecordQry.toString(), "Country.java", "Country", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountryExists", "Country.java", "Country", t, Logger.CRITICAL,groupId);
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
	
	public ArrayList getCountryList(String groupId)
	{
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		countryCode,		");
		query.append("		country,	        ");
		query.append("		isoCountryCode,		");
		query.append("		countryPhoneCode,	");
		query.append("		numericCode,		");
		query.append("		displayOrder,		");
		query.append("		isNegativeCountry,	");
		query.append("		isActive	        ");
		query.append(" FROM						");
		query.append("		Country		 	    ");
		query.append(" ORDER BY					");
		query.append("		countryCode		    ");

		try
		{
			//Logger.log("getCountryList"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryList", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getCountryDetails(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT                        ");
		query.append("		countryCode,			 ");//0
		query.append("		country,		         ");//1
		query.append("		isoCountryCode,		     ");//2
		query.append("		countryPhoneCode,	     ");//3
		query.append("		numericCode,	         ");//4
		query.append("		displayOrder,		     ");//5
		query.append("		timeZone,				 ");//6
		query.append("		isNegativeCountry,		 ");//7
		query.append("		isActive,		         ");//8
		query.append("		timeZone_tz,		        ");//9
		query.append(" 		minMobileNo,				");//10
		query.append(" 		maxMobileNo,				");//11
		query.append(" 		minSizeAreaCode,			");//12
		query.append(" 		maxSizeAreaCode,			");//13
		query.append(" 		minSizePhoneNo,				");//14
		query.append(" 		maxSizePhoneNo,				");//15
		query.append(" 		minSizePostCode,			");//16
		query.append(" 		maxSizePostCode	,			");//17
		query.append(" 		postCodeConditon,			");//18
		query.append(" 		NATIONALITY					");//19
		query.append(" FROM							 ");
		query.append("		Country			         ");
		query.append(" WHERE					     ");
		query.append("		countryCode = ?	         ");

		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryDetails", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getValidWalletDtls(String walletName, String countryCode, String currencyCode ,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" Select walletName 	 	     ");
		query.append("	from			 			 ");
		query.append("	WalletMaster		         ");
		query.append("	where groupId= ?		     ");
		query.append("	AND countryCode  = ? 	     ");
		query.append("	AND  countryCurrency = ?	 ");
		query.append("  AND walletName = ?		     ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(walletName);
		paramTypes.add(0);

		try
		{
			Logger.log("getValidWalletDtls :"+ query + "\n Params: "+params , "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryDetails", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyCountry(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(9));
		 
		try
		{
			updQry.append(" UPDATE	Country  SET              ");
			updQry.append("		country		        = ?,      ");	
			updQry.append("		isoCountryCode	    = ?,      ");	
			updQry.append("		countryPhoneCode    = ?,      ");	
			updQry.append("		numericCode		    = ?,      ");	
			updQry.append("		displayOrder	    = ?,	  ");
            updQry.append("		isNegativeCountry	= ?,      ");
			updQry.append("		isActive	        = ?,	  ");
			updQry.append("		timeZone	        = ?,	  ");
			updQry.append("		updatedBy			= ?,	  ");
			updQry.append("		updatedUlId			= ?,	  ");
			updQry.append("		updatedDate	= "+currentdatetime+" ");			
			updQry.append(" WHERE							  ");
			updQry.append("		countryCode	        = ?       ");
			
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
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add((String)formData.get(0));
			paramTypes.add(0);
			
			//Logger.log("modifyCountry: "+updQry.toString(), "Country.java", "Country", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(9));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCountry", "Country.java", "Country", t, Logger.CRITICAL, (String)formData.get(9));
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

	public int addCountryCurrency(ArrayList countryInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)countryInfo.get(2));
		
		try
		{
			int result = checkCountryCurrencyExists((String)countryInfo.get(0), (String)countryInfo.get(1), (String)countryInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO CountryCurrency(	");
				insQry.append("		countryCode,				");
				insQry.append("		currencyCode,				");
				insQry.append("		createdBy,					");
				insQry.append("		createdUlId,				");
				insQry.append("		createdDate )				");
				insQry.append("		VALUES (?, ?, ?, ?," + currentdatetime + " ) ");

				params.add((String)countryInfo.get(0));
				paramTypes.add(0);
				params.add((String)countryInfo.get(1));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);
				try 
				{
					//Logger.log("checkCountryCurrencyExists : "+insQry.toString(), "CountryCurrency.java", "CountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)countryInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in checkCountryCurrencyExists", "CountryCurrency.java", "CountryCurrency", t, Logger.CRITICAL,(String)countryInfo.get(2));
					insertResult = -1;
				}
				finally
				{
					insQry 		= null;
					params 		= null;
					paramTypes 	= null;					
				}
			}
			else
			{
			
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addCountryCurrency", "CountryCurrency.java", "CountryCurrency", t, Logger.CRITICAL,(String)countryInfo.get(2));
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
	
	public int checkCountryCurrencyExists(String countryCode, String currencyCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM CountryCurrency WHERE countryCode = ? and upper(currencyCode) = upper( ? )");

		params.add(countryCode.toUpperCase());
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCountryCurrencyExists : "+selectRecordQry.toString(), "CountryCurrency.java", "CountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountryCurrencyExists", "CountryCurrency.java", "CountryCurrency", t, Logger.CRITICAL,groupId);
			recordData = null;
		}
		finally
		{		
			recordData = null;
			params     = null;
			paramTypes = null;
		}	

		return result;
	}

	public ArrayList getCountryCurrencyList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency 						");
		query.append(" FROM 								");
		query.append(" 		CountryCurrency a, 				");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");

		try
		{
			//Logger.log("getCountryCurrencyList"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrencyList", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getSendingCountryList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		
		
		String sendingCountry = EnvProperties.getPropertyValue("SENDING_COUNTRY_LIST") == null ? "" : EnvProperties.getPropertyValue("SENDING_COUNTRY_LIST");
		
		query.append(" SELECT									");
		query.append(" 		c.countryCode,						");
		query.append(" 		c.country, 							");		
		query.append("		c.isActive,							");
		query.append("		c.timeZone,							");
		query.append("		c.countryrefcode					");
		query.append(" FROM 									");
		query.append(" 		Country c 							");
		query.append(" WHERE 									");
		query.append("  	c.isActive = 'Y'					");
		query.append(" AND	c.countryCode  in ('" + sendingCountry.replaceAll(",", "','") + "') 	");
		query.append(" ORDER BY c.displayOrder 					");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSendingCountryList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getAllCountryList(String groupId, String keyword)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		
		
		query.append(" SELECT									");
		query.append(" 		c.countryCode,						");
		query.append(" 		c.country, 							");		
		query.append("		c.isActive,							");
		query.append("		c.timeZone,							");
		query.append("		c.countryrefcode,					");
		query.append("		c.countryPhoneCode,					");
		query.append("		c.isoCountryCode					");
		query.append(" FROM 									");
		query.append(" 		Country c 							");
		query.append(" WHERE 									");
		query.append("  	c.isActive = 'Y'					");
		
		if(null != keyword && !"".equals(keyword))
		{
			query.append(" AND 	c.country like 	?		");
			
			params.add((keyword).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		query.append(" ORDER BY c.country 						");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAllCountryList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getActiveStateList(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		state,			");
		query.append("		stateCode		");
		query.append(" FROM					");
		query.append("		State	 		");
		query.append(" WHERE		 		");
		query.append("		isActive = 'Y'	");
		query.append(" AND	countryCode = ?	");
		query.append(" ORDER BY				");
		query.append("		state			");

		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActiveStateList"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveStateList", "Country.java", "State", t, Logger.CRITICAL,groupId);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getActiveCountriesList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		

		query.append(" SELECT					");
		query.append("		countryCode,		");
		query.append("		country,	        ");
		query.append("		isoCountryCode,		");
		query.append("		countryPhoneCode,	");
		query.append("		numericCode,		");
		query.append("		displayOrder,		");
		query.append("		isNegativeCountry,	");
		query.append("		isActive	        ");
		query.append(" FROM						");
		query.append("		Country	 			");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		country				");

		try
		{
			//Logger.log("getActiveCountriesList"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCountriesList", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}

		return result;
	}
	
	public ArrayList getActiveCityList(String countryCode, String state,String groupId, String keyword)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		city,			");
		query.append("		cityCode	,	");
		query.append("		cityCode2		");
		query.append(" FROM					");
		query.append("		City	 		");
		query.append(" WHERE		 		");
		query.append("		isActive = 'Y'	");
		query.append(" AND	countryCode = ?	");
		
		if(state != null && !state.equals(""))
			query.append(" AND	(state	= ? or stateCode = ? )	");
		
		if(keyword != null && !keyword.equals(""))
			query.append("	AND	City LIKE  ? 	");
		
		query.append(" ORDER BY	City		");

		params.add(countryCode);
		paramTypes.add(0);
		
		if(state != null && !state.equals(""))
		{
			params.add(state);
			paramTypes.add(0);
			params.add(state);
			paramTypes.add(0);
		}
		
		if(keyword != null && !keyword.equals(""))
		{
			params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			//Logger.log("getActiveCityList"+query, "City.java", "City", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCityList", "Country.java", "City", t, Logger.CRITICAL,groupId);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getCityDetails(String countryCode, String stateCode, String cityCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		city			");	//0
		query.append("		,cityCode		");	//1
		query.append("		,cityCode1		");	//2
		query.append("		,cityCode2		");	//3
		query.append(" FROM					");
		query.append("		City	 		");
		query.append(" WHERE		 		");
		query.append("		isActive = 'Y'	");
		query.append(" AND	countryCode = ?	");
		
		//if(stateCode != null && !stateCode.equals(""))
			query.append(" AND	(state	= ? or stateCode = ? )	");
		
		//if(cityCode != null && !cityCode.equals(""))
			query.append(" AND	(cityCode	= ? or cityCode = ? )	");
		
		query.append(" ORDER BY	City		");

		params.add(countryCode);
		paramTypes.add(0);
		
		if(stateCode != null && !stateCode.equals(""))
		{
			params.add(stateCode);
			paramTypes.add(0);
			params.add(stateCode);
			paramTypes.add(0);
		}
		
		if(cityCode != null && !cityCode.equals(""))
		{
			params.add(cityCode);
			paramTypes.add(0);
			params.add(cityCode);
			paramTypes.add(0);
		}
		 
		
		try
		{			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 807 getCityDetails:: query : "+query + " params :" + params + " result :" + result.size(), "City.java", "City", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCityList", "Country.java", "City", t, Logger.CRITICAL,groupId);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getActiveTownsList(String countryCode, String state,String groupId, String city,String keyword)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		town,			");
		query.append("		townCode		");
		query.append(" FROM					");
		query.append("		Town	 		");
		query.append(" WHERE		 		");
		query.append("		isActive = 'Y'	");
		query.append(" AND	countryCode = ?	");
		
		if(state != null && !state.equals(""))
			query.append(" AND	(state	= ? or stateCode = ? )	");
		
		if(city != null && !city.equals(""))
			query.append(" AND	(city	= ? or cityCode = ? )	");
		
		if(keyword != null && !keyword.equals(""))
			query.append("	AND	town LIKE  ? 	");
		
		query.append(" ORDER BY	town		");

		params.add(countryCode);
		paramTypes.add(0);
		
		if(state != null && !state.equals(""))
		{
			params.add(state);
			paramTypes.add(0);
			params.add(state);
			paramTypes.add(0);
		}
		if(city != null && !city.equals(""))
		{
			params.add(city);
			paramTypes.add(0);
			params.add(city);
			paramTypes.add(0);
		}
		
		if(keyword != null && !keyword.equals(""))
		{
			params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			//Logger.log("getActiveCityList"+query, "City.java", "City", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCityList", "Country.java", "Town", t, Logger.CRITICAL,groupId);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addState(ArrayList stateInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)stateInfo.get(3));
		
		try
		{
			int result = checkStateExists((String)stateInfo.get(0), (String)stateInfo.get(2), (String)stateInfo.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO State(			");
				insQry.append("		countryCode,			");
				insQry.append("		state,					");
				insQry.append("		stateCode,				");
				insQry.append("		isActive ,				    ");
				insQry.append("		createdBy,				");
				insQry.append("		createdUlId,			    ");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ?, ?, ?, ?, ?," + currentdatetime + " )");

				params.add(((String)stateInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)stateInfo.get(1));
				paramTypes.add(0);
				params.add(((String)stateInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addState : "+insQry.toString(), "State.java", "State", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)stateInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addState", "Country.java", "State", t, Logger.CRITICAL,(String)stateInfo.get(3));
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
			Logger.log("Error in addState", "Country.java", "State", t, Logger.CRITICAL,(String)stateInfo.get(3));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public ArrayList getStateDtls(String recvCountryCode, String groupId, String stateCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {

		    query.append(" SELECT						        ");
		    query.append(" 		statecode					");
		    query.append(" FROM 								");
		    query.append(" 		state a 		");		 
		    query.append(" WHERE 								");
		    query.append(" ( a.statecode1 = ? OR a.statecode = ? )	");
		    query.append(" AND 	a.isActive = 'Y'				");
		    query.append(" AND 	a.countrycode = ?				");
		    query.append(" LIMIT 1							");

		}
		else {

		    query.append(" SELECT						        ");
		    query.append(" 		top 1 statecode					");
		    query.append(" FROM 								");
		    query.append(" 		state a 		");		 
		    query.append(" WHERE 								");
		    query.append(" ( a.statecode1 = ? OR a.statecode = ? )	");
		    query.append(" AND 	a.isActive = 'Y'				");
		    query.append(" AND 	a.countrycode = ?				");

		}
 

		params.add(stateCode);
		paramTypes.add(0);

		params.add(stateCode);
		paramTypes.add(0);
		
		params.add(recvCountryCode);
		paramTypes.add(0);

		try
		{
			Logger.log("getStateDtls : "+query, "Country.java", "Country", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDtlsALN", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	public ArrayList getCityDtls(String groupId, String cityCode, String stateCode, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {

		    query.append(" Select citycode					");
 			query.append(" FROM 								");
			query.append(" 		city a 		");		 
			query.append(" WHERE 								");
			query.append(" ( a.citycode1 = ? OR a.citycode = ? )");
			query.append(" AND 	a.isActive = 'Y'				");
			query.append(" AND 	a.statecode = ? and a.countrycode = ?				");
			query.append(" LIMIT 1							");

		}
		else {

			query.append(" SELECT						        ");
			query.append(" 		top 1 citycode					");
	 		query.append(" FROM 								");
			query.append(" 		city a 		");		 
			query.append(" WHERE 								");
			query.append(" ( a.citycode1 = ? OR a.citycode = ? )");
			query.append(" AND 	a.isActive = 'Y'				");
			query.append(" AND 	a.statecode = ? and a.countrycode = ?				");

		}

		params.add(cityCode);
		paramTypes.add(0);

		params.add(cityCode);
		paramTypes.add(0);

		params.add(stateCode);
		paramTypes.add(0);

		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			Logger.log("getCityDtls"+query, "Country.java", "Country", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCityDtlsALN", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	public int checkStateExists(String countryCode, String stateCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM State WHERE upper(countryCode) = upper( ? ) and upper(stateCode ) = upper( ? ) ");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkStateExists : "+selectRecordQry.toString(), "State.java", "State", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkStateExists", "State.java", "State", t, Logger.CRITICAL,groupId);
			recordData = null;
		}
		finally
		{	
			recordData 		= null;
			selectRecordQry = null;
			params     		= null;
			paramTypes 		= null;
		}		

		return result;
	}	

	/**
	 * This method provides functionality to get Country Code DropDown data for Mobile No co
	 * 
	 */
	public ArrayList getCountryPhoneCode(String groupId, String keyword)
	{     
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		try
		{
			selectQry.append("	SELECT 						");      
			selectQry.append("		  countryPhoneCode,		");//0 
			selectQry.append("		  country,				"); //1
			selectQry.append("		  countryCode,			"); //2
			selectQry.append("		  timeZone,				"); //3
			selectQry.append("		  isoCountryCode,		"); //4
			selectQry.append("		  numericCode,			"); //5
			selectQry.append("		  displayOrder,			"); //6
			selectQry.append("		  showPhoneCode,		"); //7
			selectQry.append("		  minMobileNo,			"); //8
			selectQry.append("		  maxMobileNo,			"); //9
			selectQry.append("		  minSizePhoneNo,		"); //10
			selectQry.append("		  maxSizePhoneNo,		"); //11
			selectQry.append("		  minSizePostCode,		"); //12
			selectQry.append("		  maxSizePostCode,		"); //13
			selectQry.append("		  postCodeConditon		"); //14
			selectQry.append("	FROM						"); 
			selectQry.append("		  Country				"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  isNegativeCountry='N'	"); 
			selectQry.append("	AND	  isActive='Y'		    "); 
			
			
			if(keyword != null && !keyword.equals(""))
			{
				if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				{
					selectQry.append("	AND	countryPhoneCode 	 =  ?		");	
				}
				else
				{
					selectQry.append("	AND	countryPhoneCode 	 LIKE  ?	");	
				}
			}
			
			selectQry.append("	ORDER BY displayOrder,country asc    ");
			
			if(keyword != null && !keyword.equals(""))
			{
				if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				{
					params.add(keyword.toUpperCase().replace("_","[_]"));
					paramTypes.add(0);
				}
				else
				{
					params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
					paramTypes.add(0);
				}
			}
		
			try 
			{
				result = repository.getRepositoryItems(selectQry,params,paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getCountryPhoneCode() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryPhoneCode() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getCountryDetail(String groupId, String countryCode)
	{     
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		try
		{
			selectQry.append("	SELECT 						");      
			selectQry.append("		  countryPhoneCode,		");//0 
			selectQry.append("		  country,				"); //1
			selectQry.append("		  countryCode,			"); //2
			selectQry.append("		  timeZone,				"); //3
			selectQry.append("		  isoCountryCode,		"); //4
			selectQry.append("		  numericCode,			"); //5
			selectQry.append("		  displayOrder,			"); //6
			selectQry.append("		  showPhoneCode,		"); //7
			selectQry.append("		  minMobileNo,			"); //8
			selectQry.append("		  maxMobileNo,			"); //9
			selectQry.append("		  minSizePhoneNo,		"); //10
			selectQry.append("		  maxSizePhoneNo,		"); //11
			selectQry.append("		  minSizePostCode,		"); //12
			selectQry.append("		  maxSizePostCode,		"); //13
			selectQry.append("		  postCodeConditon		"); //14
			selectQry.append("	FROM						"); 
			selectQry.append("		  Country				"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  isNegativeCountry='N'	"); 
			selectQry.append("	AND	  isActive='Y'		    "); 
			
			
			if(countryCode != null && !countryCode.equals(""))
			{
				selectQry.append("	AND	countryCode 	 =  ?	");	
			}
			
			selectQry.append("	ORDER BY displayOrder,country asc   ");
			
			if(countryCode != null && !countryCode.equals(""))
			{
				params.add(countryCode.toUpperCase());
				paramTypes.add(0);
			}
		
			try 
			{
				result = repository.getRepositoryItems(selectQry,params,paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getCountryDetail() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryDetail() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getNationalityList(String groupId , String keyword)
	{     
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			selectQry.append("	SELECT 	DISTINCT			");  
			selectQry.append("		  country,				"); //0
			selectQry.append("		  countryCode,			"); //1
			selectQry.append("		  nationality,			"); //2
			selectQry.append("		  isoCountryCode,		"); //3
			selectQry.append("		  numericCode,			"); //4
			selectQry.append("		  displayOrder,			"); //5
			selectQry.append("		  postCodeConditon,		"); //6
			selectQry.append("		  minSizePostCode,		"); //7
			selectQry.append("		  maxSizePostCode		"); //8
			selectQry.append("	FROM						"); 
			selectQry.append("		  Country				"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  isNegativeCountry='N'	"); 
			selectQry.append("	AND	  isActive='Y'		    "); 
			if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
				selectQry.append("	AND	  nationality   != ''  AND  nationality is not  null  "); 
			} else {
				selectQry.append("	AND TRIM (nationality) IS NOT NULL  "); 
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	nationality 	 LIKE  ?				");	
			}
			
			if ("HDFC".equals(groupId) || "SCB".equals(groupId)) {
				selectQry.append("	ORDER BY nationality	    ");
			} else {
				selectQry.append("	ORDER BY displayOrder	    ");
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getNationalityList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNationalityList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}	
	
	public ArrayList getCitizenshipList(String groupId, String keyword)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectQry          = new StringBuffer();

		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  country,				"); //1
			selectQry.append("		  countryCode,			"); //2
			selectQry.append("		  citizenship,			"); //3
			selectQry.append("		  isoCountryCode,		"); //4
			selectQry.append("		  numericCode,			"); //5
			selectQry.append("		  displayOrder			"); //6
			selectQry.append("	FROM						"); 
			selectQry.append("		  Country				"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  isNegativeCountry='N'	"); 
			selectQry.append("	AND	  isActive='Y'		    "); 
			if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
				selectQry.append("	AND	  citizenship != ''  AND citizenship is not  null  "); 
			} else {
				selectQry.append("	AND TRIM (citizenship) IS NOT NULL  "); 
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	citizenship 	 LIKE  ?				");	
			}
			
			
			selectQry.append("	ORDER BY displayOrder	    ");
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			try
			{
				//Logger.log("getCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getCitizenshipList", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
			finally
			{
				params		= null;
				paramTypes	= null;
				selectQry	= null;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCitizenshipList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}

	public ArrayList getCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency 						");
		query.append(" FROM 								");
		query.append(" 		GroupCountryCurrency a,			");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");
		query.append(" AND	a.groupId	 = ?				");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrency", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrency(String groupId, String keyword)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		b.isActive,							");
		query.append("		b.timeZone,							");
		query.append("		b.countryrefcode,					");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency ,						");
		query.append(" 		a.displayOrder					");
		query.append(" FROM 								");
		query.append(" 		GroupCountryCurrency a,			");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");
		query.append(" AND	a.groupId	 = ?				");
		query.append(" AND 	b.isActive = 'Y'				");
		query.append(" AND 	a.isActive = 'Y'				");
		
		if(null != keyword && !"".equals(keyword))
		{
			query.append(" AND 	b.country like 	?		");
		}
		
		query.append(" ORDER BY a.displayOrder					");

		params.add(groupId);
		paramTypes.add(0);
		
		if(null != keyword && !"".equals(keyword))
		{
			params.add((keyword).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrency", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	public ArrayList getCountryLocationData(String groupId, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.vlocation						");
 		query.append(" FROM 								");
		query.append(" 		CountryLocationMapping a 		");		 
		query.append(" WHERE 								");
 		query.append("  	a.groupId	 = ?				");
		query.append(" AND 	a.countryCode = ?				");
		query.append(" AND 	a.isActive = 'Y'				");
 

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLocationDataALN", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	public ArrayList getRecvCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency 						");
		query.append(" FROM 								");
		query.append(" 		GroupRecvCountryCurrency a, 	");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");
		query.append(" AND	a.groupId	 = ?				");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			Logger.log("getRecvCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvCountryCurrency", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getStateDetails(ArrayList stateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		countryCode,			"); 
		query.append("		state,					"); 
		query.append("		stateCode,				");  
		query.append("		isActive,				"); 
		query.append("		stateCode1,				"); 
		query.append("		stateCode2				"); 
		query.append(" FROM							");
		query.append("		State					");
		query.append(" WHERE					    ");
		query.append("		countryCode = ?			");
		query.append("	AND	isActive 	= 'Y'		");

		params.add((String)stateData.get(1));
		paramTypes.add(0);

		if((String)stateData.get(2) != null && !((String)stateData.get(2)).equals(""))
		{
			query.append("	AND	state 	 LIKE  ? ");	
		}
		
		if((String)stateData.get(2) != null && !((String)stateData.get(2)).equals(""))
		{
			params.add("%" + ((String)stateData.get(2)).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			//Logger.log("getStateDetails"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)stateData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDetails", "State.java", "State", t, Logger.CRITICAL,(String)stateData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getStateDetails(String countryCode, String state,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		countryCode,			"); 
		query.append("		state,					"); 
		query.append("		stateCode,				");  
		query.append("		isActive,				"); 
		query.append("		stateCode2	,			"); 
		query.append("		stateCode1	,			"); 
		query.append("		stateCode5				");//6 
		query.append(" FROM							");
		query.append("		State					");
		query.append(" WHERE					    ");
		query.append("		countryCode = ?			");
		query.append(" AND	state = ?				");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(state);
		paramTypes.add(0);

		try
		{
			//Logger.log("getStateDetails2"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDetails2", "State.java", "State", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public int modifyState(ArrayList formData)
	{    		 

		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult								= -1;		

		String groupId = ""; 
		if(formData.size() > 0)
		{
			int index = formData.size()-1;
			groupId = (String)formData.get(index);
		}
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{
			for(int x=1; x < formData.size()-1; x = x+3)
			{

				updQry		= new StringBuffer();

				updQry.append(" UPDATE	State  SET			");
				updQry.append("			isActive	= ?,				");	
				updQry.append("		updatedBy	= ?,				");
				updQry.append("		updatedUlId	= ?,				");
				updQry.append("		updatedDate	= "+currentdatetime+" ");
				updQry.append(" WHERE	countryCode	= ?		");
				updQry.append(" AND		state		= ?		");
		
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

			
				params.add((String)formData.get(x+1));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(x));
				paramTypes.add(0);
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyStateAction: "+updQry.toString(), "State.java", "State", null, Logger.INFO);
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyStateAction", "State.java", "State", t, Logger.CRITICAL,groupId);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyStateAction", "State.java", "State", t, Logger.CRITICAL,groupId);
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
	
	public ArrayList getActiveStateDetails(String countryCode,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append("	  SELECT												");  
			selectQry.append("			s.state,										");  
			selectQry.append("			s.stateCode										");  
			selectQry.append("	  FROM													");  
			selectQry.append("			Country	c, State s								");  
			selectQry.append("	  WHERE													");  
			selectQry.append("			c.countryCode 		= s.countryCode				");  
			selectQry.append("	  AND	c.countryCode 		= ?							");  
			selectQry.append("	  AND	c.isNegativeCountry	='N'						");  
			selectQry.append("	  AND	c.isActive			='Y'						");  
			selectQry.append("	  AND	s.isActive			='Y'						");  
			
			if(countryCode.equals("IN"))			
			{
				selectQry.append("	  ORDER BY (CASE 										");  
				selectQry.append("	 		   WHEN s.stateCode = 'Maharashtra'	THEN 0		");  
				selectQry.append("			   WHEN s.stateCode = 'Delhi'		THEN 1		");  
				selectQry.append("			   WHEN s.stateCode = 'Andhra Pradesh'	THEN 2	");  
				selectQry.append("			   WHEN s.stateCode = 'Tamil Nadu'	THEN 3		");  
				selectQry.append("			   WHEN s.stateCode = 'Karnataka'	THEN 4		");  
				selectQry.append("			   WHEN s.stateCode = 'Punjab'		THEN 5		");  
				selectQry.append("			   WHEN s.stateCode = 'Gujarat'		THEN 6 		");  
				selectQry.append("			   ELSE 7										");  
				selectQry.append("			   END),s.stateCode								"); 
			}
			else
			{
				selectQry.append("	  ORDER BY s.stateCode 									");
			}
				
			params.add(countryCode);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getActiveStateDetails() ", "receiverAddAction.java", "receiverAdd", t, Logger.CRITICAL,groupId);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveStateDetails() ", "receiverAdd.jsp", "receiverAdd", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public ArrayList getStateCityList(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		state,			");
		query.append("		stateCode,		"); 
		query.append("		city,			"); 
		query.append("		cityCode		"); 
		query.append(" FROM					");
		query.append("		City	 		");
		query.append(" WHERE			    ");
		query.append("		countryCode = ? ");
		
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActiveStateCityList"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveStateCityList", "State.java", "State", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query  		= null;
			params  	= null;
			paramTypes 	= null;
		}

		return result;
	}
	
	public ArrayList getStateCityDetails(String countryCode,String state,String groupId)
	{     
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry		= new StringBuffer();
		ArrayList result		= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT			"); 
			selectQry.append("  	city,		"); 
			selectQry.append("  	cityCode	"); 
			selectQry.append(" FROM				");
			selectQry.append("  	City		");
			selectQry.append(" WHERE			");
			selectQry.append("  	countryCode = ? ");
			selectQry.append("  AND	state = ?		");
			
			params.add(countryCode); 
			paramTypes.add(0);
			params.add(state); 
			paramTypes.add(0);

						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getStateCityDetails", "getStateCityDetails.java", "getStateCityDetails", t, Logger.CRITICAL,groupId);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateCityDetails", "getStateCityDetails.java", "getStateCityDetails", t, Logger.CRITICAL,groupId);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	
	public ArrayList getCurrencyDetails(String groupId,String countryCode,String sendRecvFlag)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.groupId,						");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency,						");
		query.append(" 		a.isActive						");
		query.append(" FROM 								");
		if(sendRecvFlag.equalsIgnoreCase("RECV"))
			query.append(" 		GroupRecvCountryCurrency a,	");
		else
			query.append(" 		GroupCountryCurrency a,		");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");
		query.append(" AND	a.groupId	 	 = ?			");
		query.append(" AND	a.countryCode	 = ?			");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrencyDetails", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}

	public ArrayList getMobileCountryCode(String sendCountryCode,String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{	  
			selectQry.append("SELECT									");
			selectQry.append("		countryPhoneCode					");//0
			selectQry.append("FROM	Country								");
			selectQry.append("WHERE	countryCode = ?						");

			params.add(sendCountryCode);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getMobileCountryCode() execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMobileCountryCode() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public ArrayList getIndustryList(String groupId,String keyword,String professionId)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  a.industryName,		"); //0
			selectQry.append("		  a.industryDesc,		"); //1
			selectQry.append("		  a.idtId,				"); //2
			selectQry.append("		  a.industryCode,		"); //3
			selectQry.append("		  a.industryRefRecCode	"); //4
			selectQry.append("	FROM						"); 
			selectQry.append("		  Industry a 			"); 
			
			if(!"".equals(professionId))
			{
				selectQry.append("		  LEFT JOIN ProfessionIndustryMap b on a.idtId = b.idtId	"); 
			}
			
			selectQry.append("	WHERE						"); 
			selectQry.append("		  a.groupId  =  ?		"); 
			selectQry.append("	AND	  a.isActive = 'Y'		");
			//selectQry.append("	AND recordStatus = 'A'		");
			
			params.add(groupId);
			paramTypes.add(0);
			
			if(!"".equals(professionId))
			{
				selectQry.append("	AND	  b.prfId 	 = ?		");
				
				params.add(professionId);
				paramTypes.add(0);
			}
		
			if(!"".equals(keyword))
			{
				selectQry.append("	AND	a.industryName like ? 	");

				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append(" ORDER BY					");
			selectQry.append("		a.industryName asc	");
		
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getIndustryList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIndustryList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getProfessionList(String groupId,String keyword)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  professionName,		"); //0
			selectQry.append("		  professionDesc,		"); //1
			selectQry.append("		  prfId	,				"); //2
			selectQry.append("		  extraInfoRequire		"); //3
			selectQry.append("	FROM						"); 
			selectQry.append("		  Profession			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId  =  ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		");
			//selectQry.append("	AND recordStatus = 'A'		");
		
			params.add(groupId);
			paramTypes.add(0);
			
			if(!"".equals(keyword))
			{
				selectQry.append("	AND	professionName like ? 	");

				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append(" ORDER BY					");
			selectQry.append("		professionName asc	");
			
			
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getProfessionList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProfessionList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	
	public ArrayList getPepList(String groupId) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{	  
			selectQry.append("SELECT					");
			selectQry.append("		pepName,			");//0 
			selectQry.append("		pepDesc,			");//1
			selectQry.append("		pepId				");//2
			selectQry.append("FROM						");
			selectQry.append("		pep					");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	isActive 	 = 'Y'	");
			selectQry.append("AND	recordStatus = 'A'	");

			params.add(groupId);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPepList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPepList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}

	public ArrayList getBusinessList(ArrayList businessData) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		int idtid = Integer.valueOf((String)businessData.get(1));
		
		try
		{	  
			selectQry.append("SELECT					");
			selectQry.append("		busiName,			");//0 
			selectQry.append("		busiDesc,			");//1
			selectQry.append("		busId				");//2
			selectQry.append("FROM						");
			selectQry.append("		Business			");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	idtid	 	 = ?	");
			selectQry.append("AND	isActive 	 = 'Y'	");

			params.add((String)businessData.get(0));
			paramTypes.add(0);
			params.add(idtid);
			paramTypes.add(1);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)businessData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getBusinessList execute query", "Country.java", "Country", t, Logger.CRITICAL,(String)businessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBusinessList ", "Country.java", "Country", t, Logger.CRITICAL,(String)businessData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getDesignation(String groupId, String keyword)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectQry          = new StringBuffer();

		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  desgId,				"); //0
			selectQry.append("		  desgName,				"); //1
			selectQry.append("		  desgDesc				"); //2
			selectQry.append("	FROM						"); 
			selectQry.append("		  Designation			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId = ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		"); 
			selectQry.append("	AND	  recordStatus = 'A'	");
			
			params.add(groupId);
			paramTypes.add(0);
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	desgName 	 LIKE  ? ");	
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append("	order by desgName asc		"); 
			
			try
			{
				//Logger.log("getDesignation"+query, "Country.java", "Country", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getDesignation", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
			finally
			{
				params		= null;
				paramTypes	= null;
				selectQry	= null;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDesignation() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}

	public ArrayList getOccupationList(String groupId,String keyword) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			selectQry.append("SELECT					");
			selectQry.append("		occupationName,		");//0 
			selectQry.append("		occupationDesc,		");//1
			selectQry.append("		occId,				");//2
			selectQry.append("		occupationCode,		");//3
			selectQry.append("		complianceScore		");//4
			selectQry.append("FROM						");
			selectQry.append("		Occupation			");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	recordStatus = 'A'	");
			selectQry.append("AND	isActive 	 = 'Y'	");

			params.add(groupId);
			paramTypes.add(0);
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	occupationName 	 LIKE  ? ");	
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			if("SCB".equalsIgnoreCase(groupId))
				selectQry.append("	order by occupationName asc	");
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getOccupationList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getOccupationList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}

	public ArrayList getIncomeList(String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			selectQry.append("SELECT					");
			selectQry.append("		incomeName,			");//0 
			selectQry.append("		incomeDesc,			");//1
			selectQry.append("		incId,				");//2
			selectQry.append("		displayorder		");//3
			selectQry.append("FROM						");
			selectQry.append("		Income				");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	isActive 	 = 'Y'	");
			selectQry.append(" order by displayorder	");

			params.add(groupId);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getIncomeList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIncomeList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getCountriesList(String groupId, String keyword)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		countryCode,		");
		query.append("		country,	        ");
		query.append("		isoCountryCode,		");
		query.append("		countryPhoneCode,	");
		query.append("		numericCode,		");
		query.append("		displayOrder,		");
		query.append("		isNegativeCountry,	");
		query.append("		isActive	        ");
		query.append(" FROM						");
		query.append("		Country	 			");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		
		
		if(keyword != null && !keyword.equals(""))
		{
			query.append("	AND	country 	 LIKE  ?				");	
		}
		
		query.append(" ORDER BY					");
		query.append("		country				");
		
		if(keyword != null && !keyword.equals(""))
		{
			params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getActiveCountriesList"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes ,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCountriesList", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}

		return result;
	}
	
	public ArrayList checkIndustryBusinessMap(ArrayList businessData) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		int idtId = Integer.valueOf((String)businessData.get(1));
		int busId = Integer.valueOf((String)businessData.get(2));
		
		try
		{
			selectQry.append("SELECT					");
			selectQry.append("		busId				");//0
			selectQry.append("FROM						");
			selectQry.append("		Business			");
			selectQry.append("WHERE						");
			selectQry.append("		busId 	 	 = ?	");
			selectQry.append("AND	idtid	 	 = ?	");

			params.add(busId);
			paramTypes.add(1);
			params.add(idtId);
			paramTypes.add(1);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)businessData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in checkIndustryBusinessMap execute query", "Country.java", "Country", t, Logger.CRITICAL,(String)businessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIndustryBusinessMap ", "Country.java", "Country", t, Logger.CRITICAL,(String)businessData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getPep(String groupId,String pepCode) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{	  
			selectQry.append("SELECT					");
			selectQry.append("		pepId				");//2
			selectQry.append("FROM						");
			selectQry.append("		pep					");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	(pepCode = ? OR pepName = ?) ");
			selectQry.append("AND	isActive 	 = 'Y'	");
			selectQry.append("AND	recordStatus = 'A'	");

			params.add(groupId);
			paramTypes.add(0);
			params.add(pepCode);
			paramTypes.add(0);
			params.add(pepCode);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPep execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPep ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getPEPCode(String groupId,String pepId)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						"); 
			selectQry.append("		  pepCode				"); //0
			selectQry.append("	FROM						"); 
			selectQry.append("		  PEP					"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId  =  ?			"); 
			selectQry.append("	AND	  pepId    =  ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		");
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(pepId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getPEPCode() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPEPCode() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getProfession(String groupId,String professionCode)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						"); 
			selectQry.append("		  prfId					"); //0
			selectQry.append("	FROM						"); 
			selectQry.append("		  Profession			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId  =  ?			"); 
			selectQry.append("	AND	  (professionCode = ? OR professionName = ?)"); 
			selectQry.append("	AND	  isActive = 'Y'		");
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(professionCode);
			paramTypes.add(0);
			params.add(professionCode);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getProfessionList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProfessionList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getBusiness(String groupId, String busCode) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{	  
			selectQry.append("SELECT					");
			selectQry.append("		busId				");//2
			selectQry.append("FROM						");
			selectQry.append("		Business			");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	(BusinessCode = ? OR busiName = ?) 	");
			//selectQry.append("AND	isActive 	 = 'Y'	");
			selectQry.append("order by createdDate desc	 	");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(busCode);
			paramTypes.add(0);
			params.add(busCode);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getBusinessList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBusinessList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getIndustry(String groupId,String industryCode)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  a.idtId				"); //2
			selectQry.append("	FROM						"); 
			selectQry.append("		  Industry a 			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  a.groupId      =  ?	"); 
			selectQry.append("	AND	 (a.industryCode = ? OR a.industryName = ?)	"); 
			selectQry.append("	AND	  a.isActive = 'Y'		");
			selectQry.append("	order by a.createdDate desc	"); 
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(industryCode);
			paramTypes.add(0);
			params.add(industryCode);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getIndustry ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIndustry ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public String getCountryCount(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String result = "False";


		StringBuffer selectRecordQry = new StringBuffer("select count(countryCode) from Country");
		//params.add(countryCode.toUpperCase());
	//	paramTypes.add(0);

		ArrayList recordData  = new ArrayList();
		try
		{
		
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			if(recordData != null && recordData.size() > 0)
			{	
				result = "True";
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCount", "Country.java", "Country", t, Logger.CRITICAL,groupId);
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
	
	public ArrayList getDesignationCode(String groupId, String desgId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectQry          = new StringBuffer();

		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  desgCode	,			"); //0
			selectQry.append("		  desgName				"); //1
			selectQry.append("	FROM						"); 
			selectQry.append("		  Designation			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId = ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		"); 
			selectQry.append("	AND	  recordStatus = 'A'	"); 
			selectQry.append("	AND	  desgId = ?			"); 
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(desgId);
			paramTypes.add(0);
			
			try
			{
				//Logger.log("getDesignation"+query, "Country.java", "Country", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getDesignation", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
			finally
			{
				params		= null;
				paramTypes	= null;
				selectQry	= null;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDesignation() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getBusinessCode(String groupId, String busId) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{	  
			selectQry.append("SELECT					");
			selectQry.append("	    BusinessCode		");//0
			selectQry.append("FROM						");
			selectQry.append("		Business			");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	busId 		 = ?	");
			selectQry.append("AND	isActive 	 = 'Y'	");

			params.add(groupId);
			paramTypes.add(0);
			params.add(busId);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getBusinessList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBusinessList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getIndustryCode(String groupId,String idtId)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  a.industryCode		"); //2
			selectQry.append("	FROM						"); 
			selectQry.append("		  Industry a 			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  a.groupId      =  ?	"); 
			selectQry.append("	AND	  a.idtId		 =  ?	"); 
			selectQry.append("	AND	  a.isActive = 'Y'		");
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(idtId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getIndustryList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIndustryList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getProfessionCode(String groupId,String prfId)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						"); 
			selectQry.append("		  professionCode		"); //0
			selectQry.append("	FROM						"); 
			selectQry.append("		  Profession			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId  =  ?			"); 
			selectQry.append("	AND	  prfId    =  ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		");
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(prfId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getProfessionList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProfessionList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getProfessionById(String groupId,String prfId)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						"); 
			selectQry.append("		  professionDesc		"); //0
			selectQry.append("	FROM						"); 
			selectQry.append("		  Profession			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId  =  ?			"); 
			selectQry.append("	AND	  prfId    =  ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		");
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(prfId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				 Logger.log("getProfessionById"+selectQry+"\n params "+params, "State.java", "State", null, Logger.INFO);

			}
			catch (Throwable t) 
			{
				Logger.log("Error in getProfessionById() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProfessionById() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getStateCodeDetails(String countryCode, String stateCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		countryCode,			"); 
		query.append("		state,					"); 
		query.append("		stateCode,				");  
		query.append("		isActive,				"); 
		query.append("		stateCode2	,			"); 
		query.append("		stateCode1				"); 
		query.append(" FROM							");
		query.append("		State					");
		query.append(" WHERE					    ");
		query.append("		countryCode = ?			");
		query.append(" AND	(stateCode1 = ? OR state = ? OR stateCode = ? )		");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getStateDetails2"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDetails2", "State.java", "State", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	

	public ArrayList getStateCodeDetailsFRM(String countryCode, String stateCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
 
		query.append(" SELECT                          ");
		query.append("     countryCode,                ");
		query.append("     state,                      ");
		query.append("     stateCode,                  ");  
		query.append("     isActive,                   "); 
		query.append("     stateCode2,                 "); 
		query.append("     stateCode1                  "); 
		query.append(" FROM                            ");
		query.append("     State                       ");
		query.append(" WHERE                           ");
		query.append("     UPPER(countryCode) = ?      ");
		query.append(" AND (                           ");
		query.append("     UPPER(stateCode1) = ?       ");
		query.append("     OR UPPER(state) = ?         ");
		query.append("     OR UPPER(stateCode) = ?     ");
		query.append(" )                               ");
		 
		params.add(countryCode.toUpperCase());
		paramTypes.add(0);
		params.add(stateCode.toUpperCase());
		paramTypes.add(0);
		params.add(stateCode.toUpperCase());
		paramTypes.add(0);
		params.add(stateCode.toUpperCase());
		paramTypes.add(0);
		
		try
		{
			 Logger.log("getStateCodeDetailsFRM"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDetails2", "State.java", "State", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getDesignationId(String groupId, String keyword)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectQry          = new StringBuffer();

		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  desgId,				"); //0
			selectQry.append("		  desgName,				"); //1
			selectQry.append("		  desgDesc				"); //2
			selectQry.append("	FROM						"); 
			selectQry.append("		  Designation			"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId = ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		"); 
			selectQry.append("	AND	  recordStatus = 'A'	"); 
			selectQry.append("  AND (desgName = ? OR desgCode = ? )  ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(keyword);
			paramTypes.add(0);
			params.add(keyword);
			paramTypes.add(0);
			
			try
			{
				//Logger.log("getDesignation"+query, "Country.java", "Country", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getDesignation", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
			finally
			{
				params		= null;
				paramTypes	= null;
				selectQry	= null;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDesignation() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}
	
	public int addOccupation(ArrayList insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		ArrayList isExistBlackListedData	= new ArrayList();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;

		try
		{	
			insQry.append(" INSERT INTO Occupation	 (			");
			insQry.append("		groupId     ,					"); //0
			insQry.append("		occupationName ,				"); //1
			insQry.append("		occupationDesc ,				"); //2
			insQry.append("		isActive ,						"); //3
			insQry.append("		occupationCode ,				"); //4
			insQry.append("		complianceScore ,				"); //5
			insQry.append("		recordStatus ,					"); 
			insQry.append("		createdDate  ,					"); 
			insQry.append("		createdBy  ,					"); //6
			insQry.append("		createdUlId						"); //7
			insQry.append("		) VALUES (						");
			insQry.append("		? , 							"); //0
			insQry.append("		? , 							"); //1
			insQry.append("		? , 							"); //2
			insQry.append("		? , 							"); //3
			insQry.append("		? , 							"); //4
			insQry.append("		? , 							"); //5
			insQry.append("		'A' ,							"); 
			insQry.append("		GETDATE() ,						");
			insQry.append("		? ,								"); //6
			insQry.append("		? )								"); //7
			
			params.add((String)insData.get(0));
			paramTypes.add(0);
			params.add((String)insData.get(1));
			paramTypes.add(0);
			params.add((String)insData.get(2));
			paramTypes.add(0);
			params.add((String)insData.get(3));
			paramTypes.add(0);
			params.add((String)insData.get(4));
			paramTypes.add(0);
			params.add((String)insData.get(5));
			paramTypes.add(0);
			params.add((String)insData.get(6));
			paramTypes.add(0);
			params.add((String)insData.get(7));
			paramTypes.add(0);
			
			try
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "occId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "occid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)insData.get(0));
				
				Logger.log(" addOccupationDtls insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "addOccupationAction.jsp", "addOccupationAction", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addOccupationDtls inner ", "addOccupationAction.jsp", "addOccupationAction", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addOccupationDtls outer", "addOccupationAction.jsp", "addOccupationAction", t, Logger.CRITICAL);
			insertResult = -1;
		}
		return insertResult;
	}
	
	public ArrayList getOccupationId(String groupId,String keyword) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			selectQry.append("SELECT *  							");
			selectQry.append("	FROM								");
			selectQry.append("	(									");
			selectQry.append("	 select 1 as sortorder,				");
			selectQry.append("		occId							");
			selectQry.append("		FROM							");
			selectQry.append("			occupation  				");
			selectQry.append("		WHERE							");
			selectQry.append("			groupId =	?				");
			selectQry.append("			AND occupationName =?		");
			selectQry.append("		UNION							");
			selectQry.append("	 select 2 as sortorder,				");
			selectQry.append("		occId							");
			selectQry.append("		FROM							");
			selectQry.append("			occupation					");
			selectQry.append("		WHERE							");
			selectQry.append("			groupId =	?				");
			selectQry.append("			AND occupationName like ?	");
			selectQry.append("	) t1								");
			selectQry.append("	ORDER BY sortorder					");
			

			params.add(groupId);
			paramTypes.add(0);
			params.add(keyword.replaceAll("'",""));
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add("%"+keyword.replaceAll("'","")+"%");
			paramTypes.add(0);
						
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getMgOccupation execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMgOccupation ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		if(null == result || result.isEmpty())
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			selectQry 		= new StringBuffer();
			result 		= new ArrayList();
			
			selectQry.append(" Select 1 as sortorder,					");
			selectQry.append("		occId								"); //1
			selectQry.append(" FROM 									"); 
			selectQry.append(" 		Occupation							");
			selectQry.append(" WHERE 									"); 
			selectQry.append("		groupId							= ?	"); 
			selectQry.append(" AND	occupationName		= 'No Occupation'");
			
				
			params.add(groupId);
			paramTypes.add(0);
			
			try
			{			
				Logger.log("getSenderOccLimitData1 getOccupationId query : " + selectQry +  "  \n params:  " + params, "RGRiskLimitRules.java", "OccRiskLimitRules", null, Logger.INFO,groupId);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getSenderOccLimitData1 GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "OccRiskLimitRules", t, Logger.CRITICAL,groupId);
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				selectQry 	= null;
			}
		}
		
		return result;
	}
	
	public ArrayList getIndustrySubTypeList(String groupId,String keyword,String industryTypeId)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  istId,				"); //0
			selectQry.append("		  industrySubTypeName	"); //1			
			selectQry.append("	FROM						"); 
			selectQry.append("		  IndustrySubTypeMaster ");
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId  =  ?		"); 
			selectQry.append("	AND	  isActive = 'Y'		");
			
			params.add(groupId);
			paramTypes.add(0);
			
			if(!"".equals(industryTypeId))
			{
				selectQry.append("	AND	  itId 	 = ?		");
				
				params.add(industryTypeId);
				paramTypes.add(0);
			}
		
			if(!"".equals(keyword))
			{
				selectQry.append("	AND	a.industrySubTypeName like ? 	");

				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append(" ORDER BY					");
			selectQry.append("		industrySubTypeName asc	");
		
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getIndustrySubTypeList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIndustrySubTypeList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getCompanyDocumentUploadList(String groupId,String keyword,String companyTypeId)
	{    
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  b.comDocid,			"); //0
			selectQry.append("		  a.docName,			"); //1
			selectQry.append("		  a.docType				"); //2
			selectQry.append("	FROM						"); 
			selectQry.append("		  documentMaster a, 	");
			selectQry.append("		  companyDocUploadDetails b ");
			selectQry.append("	WHERE						"); 
			selectQry.append("		  a.docId = b.docId		"); 
			selectQry.append("	AND	  a.isActive ='Y'		"); 
			selectQry.append("	AND	  b.groupId  = ?		"); 
			selectQry.append("	AND	  b.isActive ='Y'		");
			
			params.add(groupId);
			paramTypes.add(0);
			
			if(!"".equals(companyTypeId))
			{
				selectQry.append("	AND	  ctId 	 = ?		");
				
				params.add(companyTypeId);
				paramTypes.add(0);
			}
		
			if(!"".equals(keyword))
			{
				selectQry.append("	AND	a.docName like ? 	");

				params.add((keyword).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append(" ORDER BY					");
			selectQry.append("		a.docName asc	");
		
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getCompanyDocumentUploadList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCompanyDocumentUploadList() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry  = null;
			params	   = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	/*	Get Group wise source of funds list
	 * 
	 */
	public ArrayList getAnnualTurnOverList(String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		atId,				");
		query.append("		annualTurnOverName	");
		query.append(" FROM						");
		query.append("		bzAnnualTurnOver	");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	isActive	= 'Y' 	");		
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("query :"+query + "\n params :" +params, "Country.java", "Country", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAnnualTurnOverList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getGroupAnnualTurnOverList(String groupId, String keyword)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		atId,				");
		query.append("		annualTurnOverName	");
		query.append(" FROM						");
		query.append("		bzAnnualTurnOver 	");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	isActive	= 'Y' 	");
		
		if(!"".equals(keyword))
		{
			query.append("	AND	annualTurnOverName like ? 	");
		}
		
		
		params.add(groupId);
		paramTypes.add(0);
		
		if(!"".equals(keyword))
		{	
			params.add((keyword).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			Logger.log("query :"+query + "\n params :" +params, "Country.java", "Country", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupAnnualTurnOverList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	/*	Get Group wise source of funds list
	 * 
	 */
	
	public ArrayList getSourceOfWealthList(String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		swId,				");
		query.append("		SourceOfWealthName			");
		query.append(" FROM						");
		query.append("		SourceOfWealth	 	");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	isActive	= 'Y' 	");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("query :"+query + "\n params :" +params, "Country.java", "Country", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSourceOfWealthList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getGroupSourceOfWealthList(String groupId, String keyword)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		swId,				");
		query.append("		SourceOfWealthName			");
		query.append(" FROM						");
		query.append("		SourceOfWealth 	");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	isActive	= 'Y' 	");
		
		if(!"".equals(keyword))
		{
			query.append("	AND	SourceOfWealthName like ? 			");
		}
		
		params.add(groupId);
		paramTypes.add(0);
		
		if(!"".equals(keyword))
		{	
			params.add((keyword).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			Logger.log("query :"+query + "\n params :" +params, "Country.java", "Country", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupSourceOfWealthList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	/*	Get Group wise source of funds list
	 * 
	 */
	public ArrayList getCompanyTypeList(String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		ctId,				");
		query.append("		companyType			");
		query.append(" FROM						");
		query.append("		CompanyType	 	");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	isActive	= 'Y' 	");		
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("query :"+query + "\n params :" +params, "Country.java", "Country", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCompanyTypeList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getGroupCompanyTypeList(String groupId, String keyword)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		ctId,				");
		query.append("		companyType			");
		query.append(" FROM						");
		query.append("		CompanyType 		");
		query.append(" WHERE			 		");
		query.append("		groupId		= ? 	");
		query.append("	AND	isActive	= 'Y' 	");
		
		if(!"".equals(keyword))
		{
			query.append("	AND	companyType like ? 			");
		}
		
		
		params.add(groupId);
		paramTypes.add(0);
		
		if(!"".equals(keyword))
		{	
			params.add((keyword).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			Logger.log("query :"+query + "\n params :" +params, "Country.java", "Country", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCompanyTypeList", "Country.java", "Country", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryBankMappingList(ArrayList stateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		label,					"); 
		query.append("		columnName,				"); 
		query.append("		isMandatory,			");  
		query.append("		validation,				");  
		query.append("		minLength,				");  
		query.append("		maxLength,				");  
		query.append("		defaultValue,			");  
		query.append("		displayOrder,			"); 
		query.append("		apiName,				"); 
		query.append("		validationExp			"); 
		query.append(" FROM							");
		query.append("		GroupCountryBankMap		");
		query.append(" WHERE					    ");
		query.append("		groupId = ?				");
		query.append("	AND	countryCode = ?			");
		
		if("AU".equals((String)stateData.get(0) == null ? "" : (String)stateData.get(0)) || "IAU".equals((String)stateData.get(0) == null ? "" : (String)stateData.get(0)))
			query.append("	AND	isActive = 'Y'		");

		params.add((String)stateData.get(0));
		paramTypes.add(0);
		params.add((String)stateData.get(1));
		paramTypes.add(0);
		
		if((String)stateData.get(2) != null && !((String)stateData.get(2)).equals(""))
		{
			query.append("	AND	columnName 	 LIKE  ? ");	
		}
		
		if((String)stateData.get(2) != null && !((String)stateData.get(2)).equals(""))
		{
			params.add("%" + ((String)stateData.get(2)).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			//Logger.log("getGroupCountryBankMappingList +:"+query, "Country.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)stateData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryBankMappingList() ", "Country.java", "Country", t, Logger.CRITICAL,(String)stateData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getGroupCountry(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" SELECT							");
		else
			query.append(" SELECT TOP 1						");		
		
		query.append(" 		countryCode						");
		query.append(" FROM 								");
		query.append(" 		GroupCountryCurrency 			");
		query.append(" WHERE 								");
		query.append(" 		groupId	 = ?				 	");
		query.append(" 	ORDER BY DISPLAYORDER ASC			");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  FETCH FIRST 1 rows only   	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  LIMIT 1   	");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			Logger.log("getGroupCountry"+query, "Country.java", "Country", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountry", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getRaceCodeList(String groupId,String keyword) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			selectQry.append("SELECT					");
			selectQry.append("		raceCode,			");//0 
			selectQry.append("		raceCodeDesc,		");//1
			selectQry.append("		raceId,				");//2
			selectQry.append("		classification		");//3
			selectQry.append("FROM						");
			selectQry.append("		raceCode			");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	isActive 	 = 'Y'	");

			params.add(groupId);
			paramTypes.add(0);
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	raceCode 	 LIKE  ? ");	
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getRaceCodeList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRaceCodeList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getSourceOfFundDtlsList(String groupId,String keyword) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			selectQry.append("SELECT					");
			selectQry.append("		sourceOfFund,		");//0 
			selectQry.append("		sofDtlsId,			");//1
			selectQry.append("		sourceOfFundDesc,	");//2
			selectQry.append("		isActive			");//3
			selectQry.append("FROM						");
			selectQry.append("		sourceOfFundDtls	");
			selectQry.append("WHERE						");
			selectQry.append("		isActive 	 = 'Y'	");

			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	sourceOfFund 	 LIKE  ? ");	
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getSourceOfFundDtlsList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSourceOfFundDtlsList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}

	public ArrayList getResidenceTypeList(String groupId,String keyword) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			selectQry.append("SELECT					");
			selectQry.append("		residenceCode,		");//0 
			selectQry.append("		resTypeId,			");//1
			selectQry.append("		residenceDesc		");//2
			selectQry.append("FROM						");
			selectQry.append("		residencyType		");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	isActive 	 = 'Y'	");

			params.add(groupId);
			paramTypes.add(0);
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	residenceCode 	 LIKE  ? ");	
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getResidenceTypeList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getResidenceTypeList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getGenderList(String groupId,String keyword) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			selectQry.append("SELECT					");
			selectQry.append("		gender,				");//0 
			selectQry.append("		genderCode,			");//1
			selectQry.append("		genderDesc,			");//2
			selectQry.append("		genderId			");//3
			selectQry.append("FROM						");
			selectQry.append("		gender				");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	isActive 	 = 'Y'	");

			params.add(groupId);
			paramTypes.add(0);
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	gender 	 LIKE  ? ");	
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getGenderList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGenderList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getWorkExperienceList(String groupId,String keyword) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			selectQry.append("SELECT					");
			selectQry.append("		workExperience,		");//0 
			selectQry.append("		workExperienceDesc,	");//1
			selectQry.append("		workExpId			");//2
			selectQry.append("FROM						");
			selectQry.append("		workExperience		");
			selectQry.append("WHERE						");
			selectQry.append("		groupId 	 = ?	");
			selectQry.append("AND	isActive 	 = 'Y'	");

			params.add(groupId);
			paramTypes.add(0);
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	workExperience 	 LIKE  ? ");	
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getWorkExperienceList execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWorkExperienceList ", "Country.java", "Country", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public String getCountrySqlDate(String groupId) 
	{
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer selQry = new StringBuffer();
	    ArrayList result = new ArrayList();
	    
	    String strDate = "",  zoneAbbreviation = "",timeZoneStr= "";
	   
	    try
	    {
	        // SQL query to get current time and check if it's EDT or EST
	        selQry.append("SELECT GETDATE() AS CurrentTime, ");
	        selQry.append("timeZone_tz AS TimeZone, ");
	        selQry.append("CASE ");
	        selQry.append("WHEN DATEPART(TZOFFSET, GETDATE() AT TIME ZONE timeZone_tz) = -240 THEN 'EDT' ");
	        selQry.append("WHEN DATEPART(TZOFFSET, GETDATE() AT TIME ZONE timeZone_tz) = -300 THEN 'EST' ");
	        selQry.append("ELSE 'UNKNOWN' ");
	        selQry.append("END AS TimeZoneAbbreviation ");
	        selQry.append("FROM country ");
	        selQry.append("WHERE countryCode = 'CA';");

	        try
	        {
	        	result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
	    	}
			catch (Throwable t)
			{
				Logger.log("Error in getCountrySqlDate execute query", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
	        
	        if (result != null && result.size() > 0) 
	        {
	            String[] temp = (String[]) result.get(0);
	            strDate = temp[0] == null ? "" : temp[0];  // Current time
	            timeZoneStr = temp[1] == null ? "" : temp[1]; // timeZone_tz value
	            zoneAbbreviation = temp[2] == null ? "" : temp[2];// EDT/EST
	        }

	    } catch (Exception e) {
	        Logger.log("Error in getCountrySqlDate outer ", "Group.java", "Group", e, Logger.CRITICAL);
	    }

	    return strDate + " " +zoneAbbreviation;
	}
	
	public ArrayList getStateByCode(String stateCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		countryCode,			"); 
		query.append("		state,					"); 
		query.append("		stateCode,				");  
		query.append("		isActive,				"); 
		query.append("		stateCode2	,			"); 
		query.append("		stateCode1				"); 
		query.append(" FROM							");
		query.append("		State					");
		query.append(" WHERE					    ");
 		query.append(" 	stateCode = ?				");
 
		params.add(stateCode);
		paramTypes.add(0);
		 
		
		try
		{
			 Logger.log("getStateByCode"+query+"\n params"+params, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDetails2", "State.java", "State", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	public ArrayList getValidStateDetails(String countryCode, String stateCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		countryCode,			"); 
		query.append("		state,					"); 
		query.append("		stateCode,				");  
		query.append("		isActive,				"); 
		query.append("		stateCode2	,			"); 
		query.append("		stateCode1	,			"); 
		query.append("		stateCode5				");//6 
		query.append(" FROM							");
		query.append("		State					");
		query.append(" WHERE					    ");
		query.append("		countryCode = ?			");
		query.append(" AND	stateCode = ?				");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);

		try
		{
			 Logger.log("getStateDetails2"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDetails2", "State.java", "State", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	public ArrayList getValidCityDetails(String countryCode, String stateCode, String cityCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		city			");	//0
		query.append("		,cityCode		");	//1
		query.append("		,cityCode1		");	//2
		query.append("		,cityCode2		");	//3
		query.append(" FROM					");
		query.append("		City	 		");
		query.append(" WHERE		 		");
		query.append("		isActive = 'Y'	");
		query.append(" AND	countryCode = ?	");		
		query.append(" AND	(state	= ? or stateCode = ? )	");		
		query.append(" AND	(cityCode	= ? or cityCode = ? )	");
		
		query.append(" ORDER BY	City		");

		params.add(countryCode);
		paramTypes.add(0);
		
		if(stateCode != null && !stateCode.equals(""))
		{
			params.add(stateCode);
			paramTypes.add(0);
			params.add(stateCode);
			paramTypes.add(0);
		}
		
		if(cityCode != null && !cityCode.equals(""))
		{
			params.add(cityCode);
			paramTypes.add(0);
			params.add(cityCode);
			paramTypes.add(0);
		}
		 
		
		try
		{			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 807 getCityDetails:: query : "+query + " params :" + params + " result :" + result.size(), "City.java", "City", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCityList", "Country.java", "City", t, Logger.CRITICAL,groupId);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	public ArrayList getCityByCode(String cityCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		city			");	//0
		query.append("		,cityCode		");	//1
		query.append("		,cityCode1		");	//2
		query.append("		,cityCode2		");	//3
		query.append(" FROM					");
		query.append("		City	 		");
		query.append(" WHERE		 		");
		query.append("		isActive = 'Y'	");
 		query.append(" AND	cityCode	= ? ");		
		query.append(" ORDER BY	City		");
		
		params.add(cityCode);
		paramTypes.add(0);
		 
		
		try
		{			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 807 getCityByCode:: query : "+query + " params :" + params + " result :" + result.size(), "City.java", "City", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCityList", "Country.java", "City", t, Logger.CRITICAL,groupId);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getIncomeId(String groupId, String incomeName)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectQry          = new StringBuffer();

		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  incId					"); //0
			selectQry.append("	FROM						"); 
			selectQry.append("		  income				"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId = ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		"); 
			selectQry.append("	AND	  incomeName = ?		"); 
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(incomeName);
			paramTypes.add(0);
			
			try
			{
				//Logger.log("getDesignation"+query, "Country.java", "Country", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getIncomeId", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
			finally
			{
				params		= null;
				paramTypes	= null;
				selectQry	= null;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIncomeId() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getCorporate(String groupId, String keyword)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectQry          = new StringBuffer();

		try
		{
			selectQry.append("	SELECT 						");  
			selectQry.append("		  ctId,					"); //0
			selectQry.append("		  corpType,				"); //1
			selectQry.append("		  corpName,				"); //2
			selectQry.append("		  displayOrder			"); //3
			selectQry.append("	FROM						"); 
			selectQry.append("		  CorpTypeMaster		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  groupId = ?			"); 
			selectQry.append("	AND	  isActive = 'Y'		"); 
			
			params.add(groupId);
			paramTypes.add(0);
			
			if(keyword != null && !keyword.equals(""))
			{
				selectQry.append("	AND	corpName 	 LIKE  ? ");	
			}
			
			if(keyword != null && !keyword.equals(""))
			{
				params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			selectQry.append("	order by corpName asc		"); 
			
			try
			{
				Logger.log("getCorporate"+selectQry, "Country.java", "Country", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getCorporate", "Country.java", "Country", t, Logger.CRITICAL,groupId);
			}
			finally
			{
				params		= null;
				paramTypes	= null;
				selectQry	= null;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCorporate() ", "Country.java", "Country", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}
}
